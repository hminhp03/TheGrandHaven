package com.grandhaven.controller.booking;

import com.grandhaven.dto.response.BookingVnpayResult;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Quyết định trang tiếp theo sau khi VNPay trả trình duyệt về.
 * Callback đã ký được Service xử lý trước đó; lớp này chỉ định tuyến và không cập nhật trạng thái.
 *
 * <p>Layer: Controller support
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14, BR-03
 *
 * @author TheGrandHaven Team
 */
public final class BookingVnpayReturnRouter {

    /** Kết quả điều hướng: chuyển tới {@code redirectUrl} hoặc trả 403 với {@code forbiddenMessage}. */
    public record Route(String redirectUrl, String forbiddenMessage) {
        public boolean isForbidden() {
            // Không có redirect đồng nghĩa callback đã xác định đây là phiên không được xem booking.
            return forbiddenMessage != null;
        }
    }

    private BookingVnpayReturnRouter() {
    }

    /**
     * Chọn trang đích theo việc session còn tồn tại, đúng vai trò Guest và cùng chủ tài khoản với giao dịch.
     *
     * @param contextPath đường dẫn ngữ cảnh ứng dụng, ví dụ {@code /TheGrandHaven}
     * @param sessionAccountId tài khoản trong session hiện tại hoặc {@code null} nếu session đã mất
     * @param sessionIsGuest true nếu session hiện tại thuộc Guest
     * @param result kết quả callback VNPay đã được xác minh và áp dụng
     * @return thông tin chuyển hướng hoặc thông báo 403
     */
    public static Route route(String contextPath, Integer sessionAccountId, boolean sessionIsGuest,
                              BookingVnpayResult result) {
        // Callback Service đã xác thực chữ ký và cập nhật booking_payment; Controller chỉ quyết định trang đích.
        String ids = idsText(result.bookingIds());
        if (sessionAccountId == null) {
            // Nếu session mất khi đi qua VNPay, yêu cầu đăng nhập lại rồi quay về trang phù hợp với kết quả.
            String continueTo = result.successful() ? "/booking/confirmation?ids=" + ids : "/my-bookings";
            // Tham số payment giúp trang đăng nhập giải thích kết quả giao dịch đã ghi nhận.
            return new Route(contextPath + "/auth/login?continue="
                    + URLEncoder.encode(continueTo, StandardCharsets.UTF_8)
                    + "&payment=" + (result.successful() ? "success" : "failed"), null);
        }
        if (!sessionIsGuest) {
            // Từ chối vai trò khác Guest dù VNPay đã trả kết quả, không làm thay đổi kết quả đã lưu.
            return new Route(null, "Only the Guest who created the booking can view this payment. "
                    + "The VNPay result has been recorded.");
        }
        if (sessionAccountId != result.accountId()) {
            // Chặn Guest khác chủ tài khoản theo BR-03; payment vẫn thuộc account_id gắn với giao dịch.
            return new Route(null, "Your current Guest session does not match this VNPay booking payment. "
                    + "The payment has been recorded for the account that created the booking; "
                    + "please sign in with that account.");
        }
        if (result.successful()) {
            // Thanh toán thành công dẫn đến trang xác nhận; trang này nạp booking theo các ID vừa trả về.
            return new Route(contextPath + "/booking/confirmation?ids=" + ids, null);
        }
        // Thanh toán thất bại quay về form thanh toán cùng mã lỗi đã encode để an toàn khi truyền trên URL.
        return new Route(contextPath + "/booking/payment?ids=" + ids + "&error="
                + URLEncoder.encode(result.message(), StandardCharsets.UTF_8), null);
    }

    private static String idsText(List<Integer> ids) {
        // Ghép các khóa booking_id thành định dạng query mà servlet thanh toán/confirmation có thể đọc lại.
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
