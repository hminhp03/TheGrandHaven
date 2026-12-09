package com.grandhaven.service.impl;

import com.grandhaven.constant.BookingStatus;
import com.grandhaven.constant.PaymentMethod;
import com.grandhaven.constant.PaymentOption;
import com.grandhaven.constant.PaymentStatus;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.BookingPaymentDao;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.BookingPaymentDaoImpl;
import com.grandhaven.dto.request.PaymentRequest;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.BookingVnpayResult;
import com.grandhaven.dto.response.PaymentPageResponse;
import com.grandhaven.dto.response.VietQrTransferResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.service.BookingService;
import com.grandhaven.service.PaymentService;
import com.grandhaven.service.VillaService;
import com.grandhaven.util.MoneyUtil;
import com.grandhaven.util.PricingPolicy;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.VnpayGateway;
import com.grandhaven.util.VietQrGateway;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Triển khai {@link PaymentService}: khởi tạo thanh toán VNPay, tạo thông tin VietQR và xử lý callback đã ký.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14 — booking chưa thanh toán chỉ giữ suất trong thời hạn quy định
 *
 * @author TheGrandHaven Team
 */
public class PaymentServiceImpl implements PaymentService {

    // Logger chỉ ghi trạng thái giao dịch tổng quát; dữ liệu thẻ không được ghi vào log.
    private static final Logger LOGGER = Logger.getLogger(PaymentServiceImpl.class.getName());
    // Mẫu reference mang account, kiểu thanh toán và booking IDs để callback đối chiếu với booking_payment.
    private static final Pattern VNPAY_REFERENCE = Pattern.compile(
            "BK(\\d+)O([DF])I([0-9a-z]+(?:-[0-9a-z]+)*)X[a-f0-9]{32}");

    private final BookingService bookingService = new BookingServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();
    private final BookingDao bookingDao = new BookingDaoImpl();
    private final BookingPaymentDao bookingPaymentDao = new BookingPaymentDaoImpl();

    @Override
    public PaymentPageResponse getPaymentPage(int accountId, List<Integer> bookingIds) {
        try {
            // Gom truy vấn, kiểm tra quyền sở hữu và xử lý quá hạn ở hàm dùng chung cho màn hình thanh toán.
            return loadPaymentPage(accountId, bookingIds);
        } catch (SQLException e) {
            throw unavailable(e);
        }
    }

    @Override
    public List<BookingConfirmationResponse> pay(int accountId, PaymentRequest request) {
        try {
            // Thanh toán đồng bộ chỉ trả thành công sau khi payment và trạng thái booking được commit.
            return charge(accountId, request);
        } catch (SQLException e) {
            throw unavailable(e);
        }
    }

    @Override
    public String startVnpayPayment(int accountId, PaymentRequest request, String clientIp) {
        try {
            PaymentPageResponse page = loadPaymentPage(accountId, request.getBookingIds());
            if (page == null) {
                throw new BusinessException("M2-022", "This booking has already been paid.", 409);
            }
            PaymentOption option = PaymentOption.fromParameter(request.getOption());
            if (option == null) {
                throw new BusinessException("M2-020", "Please choose how much you want to pay now.", 400);
            }
            BigDecimal amount = option.amountOf(page.getTotal());
            if (amount.signum() <= 0) {
                throw new BusinessException("M2-020", "The VNPay amount must be greater than zero.", 400);
            }
            String reference = bookingReference(accountId, option, page.getBookings());
            // Tạo URL trước khi mở transaction để lỗi cấu hình VNPay không để lại booking_payment Pending giả.
            // Kiểm tra cấu hình cổng trước khi ghi giao dịch Pending để không tạo bản ghi cho yêu cầu không thể chuyển đi.
            // Không chỉ định ngân hàng để VNPay tự hiển thị các phương thức đang bật trên terminal cho khách lựa chọn.
            String paymentUrl = VnpayGateway.createPaymentUrl(reference, amount, clientIp,
                    VnpayGateway.GATEWAY_SELECTION_BANK_CODE, "Booking payment " + reference,
                    request.getApplicationContextPath());
            try (Connection conn = DbContext.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    for (BookingConfirmationResponse booking : page.getBookings()) {
                        // Mỗi booking có một dòng payment riêng, cùng reference để callback xác nhận cả nhóm nguyên tử.
                        BookingPayment payment = new BookingPayment();
                        payment.setBookingId(booking.getBookingId());
                        payment.setPaymentOption(option.toDbValue());
                        payment.setPaymentMethod(PaymentMethod.VNPAY.toDbValue());
                        payment.setAmount(option.amountOf(booking.getTotal()));
                        payment.setPaymentStatus(PaymentStatus.PENDING.toDbValue());
                        payment.setTransactionRef(reference);
                        bookingPaymentDao.insert(conn, payment);
                    }
                    conn.commit();
                } catch (SQLException | RuntimeException e) {
                    conn.rollback();
                    throw e;
                }
            }
            // Booking chỉ được xác nhận sau khi callback VNPay có chữ ký hợp lệ xác nhận thanh toán thành công.
            return paymentUrl;
        } catch (SQLException e) {
            throw unavailable(e);
        }
    }

    @Override
    public VietQrTransferResponse startVietQrPayment(int accountId, PaymentRequest request) {
        try {
            PaymentPageResponse page = loadPaymentPage(accountId, request.getBookingIds());
            if (page == null) {
                throw new BusinessException("M2-022", "This booking has already been paid.", 409);
            }
            PaymentOption option = PaymentOption.fromParameter(request.getOption());
            if (option == null) {
                throw new BusinessException("M2-020", "Please choose how much you want to pay now.", 400);
            }
            BigDecimal bookingAmount = option.amountOf(page.getTotal());
            if (bookingAmount.signum() <= 0) {
                throw new BusinessException("M2-020", "The VietQR amount must be greater than zero.", 400);
            }
            // Số tiền trong hệ thống đã là VND; QR sử dụng nguyên giá trị, không quy đổi tiền tệ.
            BigDecimal vietQrAmount = MoneyUtil.round(bookingAmount);

            String reference = vietQrReference(accountId, page.getBookings());
            // QR chứa mã đối chiếu; khi chuyển khoản, giao dịch chưa tự động xác nhận vì phải được đối soát tiền vào.
            // Kiểm tra cấu hình VietQR trước khi thêm lần thanh toán Pending vào cơ sở dữ liệu.
            VietQrTransferResponse transfer = VietQrGateway.create(reference, vietQrAmount);
            try (Connection conn = DbContext.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    for (BookingConfirmationResponse booking : page.getBookings()) {
                        // Lưu từng phần tiền theo booking_id để lịch sử thanh toán khớp tổng tiền của mỗi booking.
                        BookingPayment payment = new BookingPayment();
                        payment.setBookingId(booking.getBookingId());
                        payment.setPaymentOption(option.toDbValue());
                        payment.setPaymentMethod(PaymentMethod.BANK_TRANSFER.toDbValue());
                        payment.setAmount(option.amountOf(booking.getTotal()));
                        payment.setPaymentStatus(PaymentStatus.PENDING.toDbValue());
                        payment.setTransactionRef(reference);
                        bookingPaymentDao.insert(conn, payment);
                    }
                    conn.commit();
                } catch (SQLException | RuntimeException exception) {
                    conn.rollback();
                    throw exception;
                }
            }
            // Việc quét QR cá nhân không chứng minh đã nhận tiền; lễ tân cần xác minh tại quầy.
            return transfer;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new BusinessException("M2-020", exception.getMessage(), 400);
        } catch (SQLException exception) {
            throw unavailable(exception);
        }
    }

    @Override
    public BookingVnpayResult handleVnpayCallback(Map<String, String> parameters) {
        return handleVnpayCallback(parameters, null);
    }

    @Override
    public BookingVnpayResult handleVnpayCallback(Map<String, String> parameters, int expectedAccountId) {
        return handleVnpayCallback(parameters, Integer.valueOf(expectedAccountId));
    }

    private BookingVnpayResult handleVnpayCallback(Map<String, String> parameters,
                                                    Integer expectedAccountId) {
        // Xác thực callback trước khi tin bất kỳ mã booking, số tiền hay trạng thái nào do trình duyệt gửi lại.
        if (!VnpayGateway.verify(parameters)) {
            throw new BusinessException("M2-023", "VNPay signature verification failed.", 400);
        }
        Matcher matcher = VNPAY_REFERENCE.matcher(parameters.getOrDefault("vnp_TxnRef", ""));
        if (!matcher.matches()) {
            throw new BusinessException("M2-023", "VNPay transaction reference is invalid.", 400);
        }
        int accountId = Integer.parseInt(matcher.group(1));
        // BR-03: phiên Guest chỉ được áp dụng kết quả thanh toán nếu mã tài khoản khớp chủ booking trong tham chiếu.
        if (expectedAccountId != null && expectedAccountId != accountId) {
            throw new BusinessException("M2-024",
                    "Your current Guest session does not match this VNPay booking payment. "
                    + "Please sign in with the account that created the booking.", 403);
        }
        PaymentOption option = "D".equals(matcher.group(2)) ? PaymentOption.DEPOSIT : PaymentOption.FULL;
        List<Integer> bookingIds = parseReferenceIds(matcher.group(3));
        String reference = parameters.get("vnp_TxnRef");
        // Khóa các dòng booking_payment thuộc reference để ngăn callback lặp đồng thời ghi nhận hai lần.
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<BookingPayment> payments = bookingPaymentDao.findByTransactionReferenceForUpdate(conn, reference);
                if (payments.size() != bookingIds.size() || !matchesReference(payments, bookingIds, option)) {
                    throw new BusinessException("M2-023", "VNPay transaction does not match the booking payment.", 400);
                }
                boolean alreadyCompleted = payments.stream().allMatch(payment ->
                        PaymentStatus.COMPLETED.toDbValue().equals(payment.getPaymentStatus()));
                if (alreadyCompleted) {
                    conn.commit();
                    return new BookingVnpayResult(accountId, bookingIds, true, "VNPay payment completed.");
                }
                BigDecimal expected = payments.stream().map(BookingPayment::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                // VNPay gửi amount theo đơn vị nhỏ hơn 100 lần; chuyển về VND trước khi so với DECIMAL trong DB.
                BigDecimal received = new BigDecimal(parameters.getOrDefault("vnp_Amount", "-1")).movePointLeft(2);
                if (expected.compareTo(received) != 0) {
                    throw new BusinessException("M2-023", "VNPay amount does not match the booking payment.", 400);
                }
                boolean approved = "00".equals(parameters.get("vnp_ResponseCode"))
                        && "00".equals(parameters.get("vnp_TransactionStatus"));
                if (!approved) {
                    // Callback hợp lệ nhưng giao dịch bị từ chối: cập nhật attempt thành Failed, giữ booking Pending.
                    bookingPaymentDao.updatePendingByTransactionReference(conn, reference,
                            PaymentStatus.FAILED.toDbValue(), "VNPay declined or cancelled the transaction.");
                    conn.commit();
                    return new BookingVnpayResult(accountId, bookingIds, false,
                            "VNPay did not complete the payment. You can try again.");
                }
                for (int bookingId : bookingIds) {
                    // Chỉ chuyển Pending -> Confirmed; CAS ngăn xác nhận booking đã hết hạn hoặc bị hủy.
                    int changed = bookingDao.compareAndSetStatus(conn, bookingId,
                            BookingStatus.PENDING.toDbValue(), BookingStatus.CONFIRMED.toDbValue());
                    if (changed != 1) {
                        throw new BusinessException("M2-022", "This booking can no longer be paid.", 409);
                    }
                }
                bookingPaymentDao.updatePendingByTransactionReference(conn, reference,
                        PaymentStatus.COMPLETED.toDbValue(), null);
                // Cùng commit thanh toán Completed và các booking Confirmed để không lệch dữ liệu giữa hai bảng.
                conn.commit();
                return new BookingVnpayResult(accountId, bookingIds, true, "VNPay payment completed.");
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw unavailable(e);
        }
    }

    private static String bookingReference(int accountId, PaymentOption option,
                                           List<BookingConfirmationResponse> bookings) {
        // Mã hóa ID ở base-36 để reference ngắn; UUID phân biệt từng lần thử thanh toán cùng một booking.
        String ids = bookings.stream().map(BookingConfirmationResponse::getBookingId)
                .map(id -> Integer.toString(id, 36)).collect(java.util.stream.Collectors.joining("-"));
        return "BK" + accountId + "O" + (option == PaymentOption.DEPOSIT ? "D" : "F")
                + "I" + ids + "X" + UUID.randomUUID().toString().replace("-", "");
    }

    private static String vietQrReference(int accountId,
                                          List<BookingConfirmationResponse> bookings) {
        // Mã chuyển khoản gắn booking đầu tiên và account; UUID tránh trùng khi khách tạo nhiều yêu cầu QR.
        int firstBookingId = bookings.get(0).getBookingId();
        return "VQR" + firstBookingId + "R" + accountId + "X"
                + UUID.randomUUID().toString().replace("-", "");
    }

    private static List<Integer> parseReferenceIds(String encodedIds) {
        // Đảo phép mã hóa base-36 của bookingReference để callback truy ngược đúng khóa booking_id.
        List<Integer> result = new ArrayList<>();
        for (String value : encodedIds.split("-")) {
            result.add(Integer.parseInt(value, 36));
        }
        return result;
    }

    private static boolean matchesReference(List<BookingPayment> payments, List<Integer> bookingIds,
                                            PaymentOption option) {
        // Kiểm tra từng dòng booking_payment theo đúng thứ tự IDs, kiểu thanh toán và cổng VNPay.
        for (int index = 0; index < payments.size(); index++) {
            BookingPayment payment = payments.get(index);
            if (payment.getBookingId() != bookingIds.get(index)
                    || !option.toDbValue().equals(payment.getPaymentOption())
                    || !PaymentMethod.VNPAY.toDbValue().equals(payment.getPaymentMethod())) {
                return false;
            }
        }
        return true;
    }

    private PaymentPageResponse loadPaymentPage(int accountId, List<Integer> bookingIds) throws SQLException {
        // Data BR #14: trả lại tồn kho cho các booking Pending đã quá thời hạn thanh toán.
        bookingDao.cancelExpiredPending(BookingServiceImpl.PAYMENT_HOLD_MINUTES);
        List<BookingConfirmationResponse> bookings = bookingService.getConfirmations(accountId, bookingIds);
        // findConfirmation lọc gp.account_id nên việc tải trang cũng đồng thời thực thi quyền sở hữu booking.
        if (bookings.isEmpty()) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        List<BookingConfirmationResponse> unpaid = new ArrayList<>();
        for (BookingConfirmationResponse booking : bookings) {
            // Cancelled báo hết thời gian giữ chỗ; Pending còn hạn được giữ để khách tiếp tục thanh toán.
            if (BookingStatus.CANCELLED.toDbValue().equals(booking.getStatus())) {
                throw new BusinessException("M2-022", "The " + BookingServiceImpl.PAYMENT_HOLD_MINUTES
                        + "-minute payment window has ended and the villas were released. "
                        + "Please start a new booking.", 409);
            }
            if (BookingStatus.PENDING.toDbValue().equals(booking.getStatus())) {
                unpaid.add(booking);
            }
        }
        if (unpaid.isEmpty()) {
            return null;
        }
        PricingPolicy policy = villaService.getPricingPolicy();
        return new PaymentPageResponse(unpaid, BookingServiceImpl.PAYMENT_HOLD_MINUTES,
                policy.getTaxLabel(), policy.getServiceChargeLabel());
    }

    private List<BookingConfirmationResponse> charge(int accountId, PaymentRequest request) throws SQLException {
        PaymentPageResponse page = loadPaymentPage(accountId, request.getBookingIds());
        if (page == null) {
            // Yêu cầu lặp (ví dụ khách bấm hai lần) không tạo thêm giao dịch; chỉ trả lại xác nhận hiện có.
            return bookingService.getConfirmations(accountId, request.getBookingIds());
        }
        PaymentOption option = PaymentOption.fromParameter(request.getOption());
        if (option == null) {
            throw new BusinessException("M2-020", "Please choose how much you want to pay now.", 400);
        }
        PaymentMethod method = parseMethod(request.getMethod());

        // Dữ liệu thẻ chỉ được chuyển tới cổng cần thiết; hệ thống không lưu hoặc ghi log thông tin thẻ.
        // Gateway trả kết quả bên ngoài transaction; chỉ khi được duyệt mới mở transaction ghi DB.
        MockPaymentGateway.Result result = method == PaymentMethod.CREDIT_CARD
                ? MockPaymentGateway.chargeCard(request.getCardHolder(), request.getCardNumber(),
                        request.getCardExpiry(), request.getCardCvv())
                : MockPaymentGateway.confirmTransfer();

        if (!result.isApproved()) {
            // Giao dịch thất bại vẫn được lưu trong booking_payment để giữ lịch sử và lý do từ cổng.
            recordAttempts(page, option, method, PaymentStatus.FAILED, null, result.getMessage());
            LOGGER.info("UC07: payment declined for " + page.getBookings().size() + " booking(s)");
            throw new BusinessException("M2-021", result.getMessage(), 402);
        }
        recordAttempts(page, option, method, PaymentStatus.COMPLETED, result.getReference(), null);
        LOGGER.info("UC07: payment completed option=" + option + " method=" + method + " bookings="
                + page.getBookings().size());
        return bookingService.getConfirmations(accountId, request.getBookingIds());
    }

    /** Ghi một dòng thanh toán cho mỗi booking; nếu hoàn tất thì chuyển trạng thái booking trong cùng transaction. */
    private void recordAttempts(PaymentPageResponse page, PaymentOption option, PaymentMethod method,
                                PaymentStatus status, String reference, String failureReason) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (BookingConfirmationResponse booking : page.getBookings()) {
                    if (status == PaymentStatus.COMPLETED) {
                        // Chỉ booking còn Pending mới được phép nhận tiền nhằm tránh thanh toán lặp cho booking đã chốt.
                        int changed = bookingDao.compareAndSetStatus(conn, booking.getBookingId(),
                                BookingStatus.PENDING.toDbValue(), BookingStatus.CONFIRMED.toDbValue());
                        if (changed != 1) {
                            throw new BusinessException("M2-022", "This booking can no longer be paid. "
                                    + "Please start a new booking.", 409);
                        }
                    }
                    // Ghi amount theo từng booking chứ không chỉ tổng nhóm, để đối soát theo FK booking_id.
                    BookingPayment payment = new BookingPayment();
                    payment.setBookingId(booking.getBookingId());
                    payment.setPaymentOption(option.toDbValue());
                    payment.setPaymentMethod(method.toDbValue());
                    payment.setAmount(option.amountOf(booking.getTotal()));
                    payment.setPaymentStatus(status.toDbValue());
                    payment.setTransactionRef(reference);
                    payment.setFailureReason(failureReason);
                    payment.setPaidAt(status == PaymentStatus.COMPLETED ? LocalDateTime.now() : null);
                    bookingPaymentDao.insert(conn, payment);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static BusinessException unavailable(SQLException e) {
        LOGGER.log(Level.SEVERE, "UC07: payment data unavailable", e);
        return new BusinessException("M2-030", "Payment is temporarily unavailable. Nothing was charged.", 500);
    }

    private static PaymentMethod parseMethod(String value) {
        try {
            // Chuyển giá trị form về enum nội bộ và chỉ cho phép phương thức mà gateway hiện hỗ trợ.
            PaymentMethod method = value == null ? null : PaymentMethod.fromDbValue(value.replace('_', ' ').trim());
            if (method != null && MockPaymentGateway.supports(method)) {
                return method;
            }
        } catch (IllegalArgumentException e) {
            // Nếu không có cổng phù hợp thì tiếp tục tới nhánh báo lỗi cấu hình/phương thức bên dưới.
        }
        throw new BusinessException("M2-020", "Please choose a payment method.", 400);
    }
}
