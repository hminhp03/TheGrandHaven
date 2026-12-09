package com.grandhaven.controller.booking;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.PaymentRequest;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.PaymentPageResponse;
import com.grandhaven.dto.response.VietQrTransferResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.PaymentService;
import com.grandhaven.service.impl.PaymentServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC07 — Điều phối bước thanh toán: khách chọn thanh toán cọc 50% hoặc toàn bộ bằng VNPay/VietQR,
 * sau đó được chuyển tới cổng thanh toán hoặc trang hướng dẫn chuyển khoản.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14 — booking chưa thanh toán chỉ giữ suất trong thời hạn quy định
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Trình duyệt → Servlet → PaymentService → DAO → bảng booking/booking_payment
 *   Trình duyệt ← trang thanh toán hoặc chuyển hướng sang cổng; callback xác nhận kết quả ở Service
 * </pre>
 *
 * @author TheGrandHaven Team
 */
@WebServlet("/booking/payment")
public class BookingPaymentServlet extends HttpServlet {

    private static final String VIEW = "/views/booking/booking-payment.jsp";
    private static final String VIET_QR_VIEW = "/views/booking/booking-vietqr.jsp";

    private final PaymentService paymentService = new PaymentServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET chỉ đọc payment page; không tạo giao dịch hay thay đổi trạng thái booking.
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đặt UTF-8 trước khi đọc dữ liệu biểu mẫu, sau đó chuyển thao tác thanh toán đến cùng bộ điều phối.
        request.setCharacterEncoding("UTF-8");
        handle(request, response, true);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, boolean post)
            throws ServletException, IOException {
        // Chỉ Guest đã đăng nhập mới được xem hoặc thanh toán booking; Service tiếp tục kiểm tra quyền sở hữu.
        if (!requireGuest(request, response)) {
            return;
        }
        try {
            // ids là booking_id; PaymentService sẽ lọc tiếp theo account_id để người dùng chỉ thao tác booking của mình.
            List<Integer> ids = parseIds(request.getParameter("ids"));
            int accountId = (int) request.getSession(false).getAttribute("accountId");
            if (post) {
                processPayment(request, response, accountId, ids);
            } else {
                showPage(request, response, accountId, ids, request.getParameter("error"));
            }
        } catch (BusinessException e) {
            response.setStatus(e.getHttpStatusCode());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/booking/booking-error.jsp").forward(request, response);
        }
    }

    /** Nạp thông tin và số tiền còn phải trả, rồi chuyển dữ liệu cần thiết sang giao diện thanh toán. */
    private void showPage(HttpServletRequest request, HttpServletResponse response, int accountId,
                          List<Integer> ids, String error)
            throws ServletException, IOException {
        // PaymentService tổng hợp booking cùng booking_payment để tính số đã trả/còn nợ trước khi hiển thị form.
        PaymentPageResponse page = paymentService.getPaymentPage(accountId, ids);
        if (page == null) {
            response.sendRedirect(confirmationUrl(request, ids));
            return;
        }
        // Đưa DTO và lựa chọn hiện tại sang JSP; JSP không truy vấn trực tiếp các bảng thanh toán.
        request.setAttribute("paymentPage", page);
        request.setAttribute("ids", idsText(ids));
        request.setAttribute("selectedOption", valueOr(request.getParameter("option"), "DEPOSIT"));
        request.setAttribute("selectedMethod", valueOr(request.getParameter("method"), "CREDIT_CARD"));
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.setAttribute("bookingStep", 4);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    /**
     * Tạo DTO từ form và chọn luồng VNPay, VietQR hoặc phương thức thanh toán còn lại.
     * Với thanh toán hoàn tất trực tiếp, dùng Post/Redirect/Get để tránh gửi lại yêu cầu khi tải lại trang.
     */
    private void processPayment(HttpServletRequest request, HttpServletResponse response, int accountId,
                                List<Integer> ids) throws ServletException, IOException {
        PaymentRequest payment = new PaymentRequest();
        // Ánh xạ các trường form sang DTO; Service kiểm tra giá trị, quyền sở hữu và số tiền dựa trên DB.
        // bookingIds là các khóa booking_id; accountId được truyền riêng để Service/DAO ràng buộc quyền sở hữu.
        payment.setBookingIds(ids);
        // Context path chỉ dùng tạo callback URL; nó không tham gia tính giá hoặc xác định chủ booking.
        payment.setApplicationContextPath(request.getContextPath());
        // Option chọn Deposit/Full; method chọn gateway, cả hai được đối chiếu lại với enum hợp lệ ở Service.
        payment.setOption(request.getParameter("option"));
        payment.setMethod(request.getParameter("method"));
        // Thông tin thẻ chỉ chuyển tiếp đến gateway xử lý, không được đưa vào booking_payment hay audit log.
        payment.setCardHolder(request.getParameter("cardHolder"));
        payment.setCardNumber(request.getParameter("cardNumber"));
        payment.setCardExpiry(request.getParameter("cardExpiry"));
        payment.setCardCvv(request.getParameter("cardCvv"));
        try {
            // Thẻ đi qua VNPay: Service tạo URL ký số, còn kết quả cuối chỉ được chấp nhận ở callback.
            if ("CREDIT_CARD".equals(payment.getMethod())) {
                response.sendRedirect(paymentService.startVnpayPayment(accountId, payment,
                        request.getRemoteAddr()));
                return;
            }
            // Chuyển khoản đi qua VietQR: Service chuẩn bị thông tin chuyển, Servlet chỉ hiển thị cho khách.
            if ("BANK_TRANSFER".equals(payment.getMethod())) {
                VietQrTransferResponse transfer = paymentService.startVietQrPayment(accountId, payment);
                request.setAttribute("transfer", transfer);
                request.setAttribute("ids", idsText(ids));
                request.setAttribute("bookingStep", 4);
                request.getRequestDispatcher(VIET_QR_VIEW).forward(request, response);
                return;
            }
            // Các phương thức xử lý đồng bộ trả về booking đã xác nhận để chuyển tiếp tới màn hình confirmation.
            List<BookingConfirmationResponse> confirmed = paymentService.pay(accountId, payment);
            // Post/Redirect/Get: tải lại trang xác nhận không gửi lại yêu cầu thu tiền.
            response.sendRedirect(confirmationUrl(request, confirmed.stream()
                    .map(BookingConfirmationResponse::getBookingId).collect(Collectors.toList())));
        } catch (BusinessException e) {
            if ("M2-020".equals(e.getErrorCode()) || "M2-021".equals(e.getErrorCode())) {
                // Lỗi nhập liệu/khởi tạo thanh toán có thể khắc phục được nên giữ lại form để khách thử lại.
                response.setStatus(e.getHttpStatusCode() == 402 ? HttpServletResponse.SC_OK : e.getHttpStatusCode());
                showPage(request, response, accountId, ids, e.getMessage());
                return;
            }
            throw e;
        }
    }

    // ===== Helpers =====

    private static List<Integer> parseIds(String raw) {
        // Từ chối thiếu danh sách booking trước khi gọi Service để tránh truy vấn không có khóa mục tiêu.
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("M2-001", "Missing booking.", 400);
        }
        List<Integer> ids = new ArrayList<>();
        try {
            for (String part : raw.split(",")) {
                int id = Integer.parseInt(part.trim());
                if (id < 1) {
                    throw new NumberFormatException();
                }
                ids.add(id);
            }
        } catch (NumberFormatException e) {
            throw new BusinessException("M2-001", "Invalid booking.", 400);
        }
        return ids;
    }

    private static String idsText(List<Integer> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static String confirmationUrl(HttpServletRequest request, List<Integer> ids) {
        // Dùng cùng tập booking_id đã xử lý để màn hình xác nhận tải đúng các booking vừa thanh toán.
        return request.getContextPath() + "/booking/confirmation?ids=" + idsText(ids);
    }

    private static String valueOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private boolean requireGuest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Kiểm tra phiên và vai trò ở Controller; PaymentService vẫn xác nhận quyền sở hữu tại tầng nghiệp vụ/DAO.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null
                || !(session.getAttribute("accountId") instanceof Integer)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return false;
        }
        RoleName role = RoleName.fromString(String.valueOf(session.getAttribute("role")));
        if (role != RoleName.GUEST) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only guest accounts can pay for a booking.");
            return false;
        }
        return true;
    }
}
