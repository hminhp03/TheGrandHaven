package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.BookingPaymentDao;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.BookingPaymentDaoImpl;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.dto.response.PaymentLineDto;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.Account;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.service.StayService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.MoneyUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai StayService (UC10): chỉ người đặt thấy booking, giá và chi tiết của mình.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Data BR #14 (booking chưa thanh toán chỉ giữ villa có thời hạn)
 *
 * @author Phan Hải Minh
 */
public class StayServiceImpl implements StayService {

    private final BookingDao bookingDao = new BookingDaoImpl();
    private final GuestProfileDao guestProfileDao = new GuestProfileDaoImpl();
    private final BookingPaymentDao paymentDao = new BookingPaymentDaoImpl();
    private final AccountDao accountDao = new AccountDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();

    private static final Logger LOGGER = Logger.getLogger(StayServiceImpl.class.getName());

    @Override
    public MyBookingsResponse getMyBookings(int accountId) throws SQLException {
        // Tài khoản đăng nhập được ánh xạ qua guest_profile trước; booking không được truy vấn bằng ID do người dùng tự chọn.
        MyBookingsResponse result = new MyBookingsResponse();
        int guestProfileId = findGuestProfile(accountId);
        if (guestProfileId < 0) {
            return result;
        }
        // Trả lại suất của booking Pending quá hạn trước khi lập danh sách booking của khách.
        bookingDao.cancelExpiredPending(BookingServiceImpl.PAYMENT_HOLD_MINUTES);
        // DAO lọc booking theo guest_profile_id; mỗi thẻ được bổ sung các dòng booking_payment đã hoàn tất.
        for (MyBookingCardDto card : bookingDao.findMyBookings(guestProfileId)) {
            decorate(card);
            switch (card.getGroup()) {
                case "staying" -> result.getActive().add(card);
                case "pending" -> result.getPending().add(card);
                case "upcoming" -> result.getUpcoming().add(card);
                case "cancelled" -> result.getCancelled().add(card);
                default -> result.getPast().add(card);
            }
        }
        // Sắp xếp các kỳ lưu trú sắp tới theo ngày nhận phòng gần nhất.
        result.getUpcoming().sort(java.util.Comparator.comparing(MyBookingCardDto::getCheckIn));
        return result;
    }

    @Override
    public void cancelBooking(int accountId, int bookingId, String confirmEmail, boolean acknowledged)
            throws SQLException {
        // Tìm booking trong phạm vi guest_profile của tài khoản; booking của người khác được xem như không tồn tại.
        int guestProfileId = findGuestProfile(accountId);
        MyBookingCardDto card = guestProfileId < 0 ? null : bookingDao.findMyBooking(guestProfileId, bookingId);
        if (card == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        if (!card.isCancellable()) {
            throw new BusinessException("M2-024", "This booking can no longer be cancelled.", 409);
        }
        // Yêu cầu khách xác nhận rõ chính sách không hoàn tiền trước khi hủy booking.
        if (!acknowledged) {
            throw new BusinessException("M2-025",
                    "Please confirm that you understand your payment is not refunded.", 400);
        }
        Account account = accountDao.findById(accountId);
        // Email nhập lại là bước xác nhận chủ tài khoản, so sánh không phân biệt chữ hoa/thường.
        String typed = confirmEmail == null ? "" : confirmEmail.trim().toLowerCase(Locale.ROOT);
        if (account == null || account.getEmail() == null
                || !typed.equals(account.getEmail().trim().toLowerCase(Locale.ROOT))) {
            throw new BusinessException("M2-023", "The e-mail address does not match your account.", 400);
        }
        // Cập nhật có điều kiện để không ghi đè trạng thái nếu booking vừa được xử lý đồng thời ở nơi khác.
        try (Connection conn = DbContext.getConnection()) {
            // CAS tránh ghi đè nếu trạng thái booking thay đổi giữa lúc đọc điều kiện và lúc khách xác nhận hủy.
            int changed = bookingDao.compareAndSetStatus(conn, bookingId, card.getStatus(), "Cancelled");
            if (changed == 0) {
                throw new BusinessException("M2-024", "This booking can no longer be cancelled.", 409);
            }
        }
        try {
            // Ghi audit sau khi cập nhật thành công; bản ghi ghi nhận hành động, không chứa dữ liệu giấy tờ hay sức khỏe.
            AuditLog log = new AuditLog();
            log.setAccountId(accountId);
            log.setAction("UPDATE");
            log.setEntityAffected("booking#" + bookingId);
            log.setTimestamp(LocalDateTime.now());
            log.setDetails("Cancelled by the guest; paid amount " + MoneyUtil.format(card.getPaidAmount()) + " is not refunded");
            auditLogDao.insert(log);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC10: could not write audit log", e);
        }
    }

    /** Bổ sung các khoản đã trả và thời gian còn giữ suất đối với booking chưa thanh toán. */
    private void decorate(MyBookingCardDto card) throws SQLException {
        // Chuyển booking_payment đã hoàn tất thành các dòng lịch sử thanh toán hiển thị trong thẻ booking.
        for (BookingPayment p : paymentDao.findCompletedByBookingId(card.getBookingId())) {
            PaymentLineDto line = new PaymentLineDto();
            line.setOption(p.getPaymentOption());
            line.setMethod(p.getPaymentMethod());
            line.setAmount(p.getAmount());
            line.setReference(p.getTransactionRef());
            line.setPaidAt(p.getPaidAt());
            card.getPayments().add(line);
        }
        if ("Pending".equals(card.getStatus())) {
            // Tính đồng hồ giữ chỗ dựa trên thời điểm tạo ở DB, đồng bộ với tiến trình giải phóng tồn kho.
            long left = Math.max(0, BookingServiceImpl.PAYMENT_HOLD_MINUTES * 60L - card.getAgeSeconds());
            card.setHoldSecondsLeft(left);
            card.setHoldMinutesLeft((int) ((left + 59) / 60));
        }
    }

    private int findGuestProfile(int accountId) throws SQLException {
        // guest_profile.account_id là cầu nối giữa account đăng nhập và các booking thuộc khách đó.
        try (Connection conn = DbContext.getConnection()) {
            return guestProfileDao.findIdByAccountId(conn, accountId);
        }
    }
}
