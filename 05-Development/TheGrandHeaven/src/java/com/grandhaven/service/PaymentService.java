package com.grandhaven.service;

import com.grandhaven.dto.request.PaymentRequest;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.BookingVnpayResult;
import com.grandhaven.dto.response.PaymentPageResponse;
import com.grandhaven.dto.response.VietQrTransferResponse;

import java.util.List;
import java.util.Map;

/**
 * Hợp đồng Service cho bước thanh toán booking (đặt cọc 50% hoặc thanh toán toàn bộ).
 * Thanh toán thẻ chuyển qua VNPay; VietQR cung cấp thông tin chuyển khoản để lễ tân xác minh.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14 — booking chưa thanh toán chỉ giữ suất trong thời hạn quy định
 *
 * @author TheGrandHaven Team
 */
public interface PaymentService {

    /**
     * UC07 — Tải các booking đang chờ thanh toán sau khi giải phóng booking đã quá hạn giữ chỗ.
     *
     * @param accountId tài khoản khách; booking của người khác không được trả về
     * @param bookingIds các booking được tạo trong cùng một lần đặt
     * @return dữ liệu trang thanh toán hoặc {@code null} nếu không còn khoản phải trả
     * @throws com.grandhaven.exception.BusinessException khi booking không tồn tại, đã hết hạn hoặc có lỗi dữ liệu
     */
    PaymentPageResponse getPaymentPage(int accountId, List<Integer> bookingIds);

    /**
     * UC07 — Ghi nhận kết quả thanh toán trực tiếp và trả về các booking đã xác nhận.
     *
     * @param accountId tài khoản khách đang thực hiện thanh toán
     * @param request lựa chọn số tiền, phương thức và dữ liệu thanh toán cần thiết
     * @return danh sách booking đã xác nhận cùng số tiền đã trả
     * @throws com.grandhaven.exception.BusinessException when the input is invalid, the payment is declined,
     *                                                    the hold time is over or the database is unavailable
     */
    List<BookingConfirmationResponse> pay(int accountId, PaymentRequest request);

    /**
     * UC07 — Tạo giao dịch VNPay Pending và trả URL chuyển hướng đã ký cho trình duyệt.
     *
     * @param accountId tài khoản Guest đã đăng nhập
     * @param request lựa chọn thanh toán cho các booking
     * @param clientIp địa chỉ IP gửi đến VNPay theo hợp đồng cổng thanh toán
     * @return URL VNPay dùng để chuyển trình duyệt sang thanh toán
     */
    String startVnpayPayment(int accountId, PaymentRequest request, String clientIp);

    /**
     * UC07 — Tạo giao dịch chuyển khoản Pending và trả dữ liệu VietQR cho khách.
     *
     * <p>BR-03: chỉ Guest sở hữu toàn bộ booking mới được yêu cầu QR.
     * Booking giữ trạng thái Pending đến khi nhân viên xác minh đã nhận tiền.
     *
     * @param accountId tài khoản Guest đã đăng nhập
     * @param request lựa chọn thanh toán cho các booking
     * @return dữ liệu VietQR đúng số tiền cần chuyển
     */
    VietQrTransferResponse startVietQrPayment(int accountId, PaymentRequest request);

    /**
     * UC07 — Xác minh callback VNPay và áp dụng kết quả giao dịch theo cách an toàn khi callback lặp.
     *
     * @param parameters các tham số VNPay trả về
     * @return kết quả xử lý callback trình duyệt hoặc xác nhận IPN
     */
    BookingVnpayResult handleVnpayCallback(Map<String, String> parameters);

    /**
     * UC07 — Xác minh kết quả trình duyệt và đối chiếu với Guest đang đăng nhập.
     *
     * @param parameters các tham số VNPay trả về
     * @param expectedAccountId tài khoản Guest lấy từ session hiện tại
     * @return kết quả xử lý callback trình duyệt
     */
    BookingVnpayResult handleVnpayCallback(Map<String, String> parameters, int expectedAccountId);
}
