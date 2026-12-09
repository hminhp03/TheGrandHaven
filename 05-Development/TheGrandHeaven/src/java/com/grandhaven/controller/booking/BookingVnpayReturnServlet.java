package com.grandhaven.controller.booking;

import com.grandhaven.dto.response.BookingVnpayResult;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.constant.RoleName;
import com.grandhaven.service.PaymentService;
import com.grandhaven.service.impl.PaymentServiceImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Nhận kết quả trình duyệt quay về từ VNPay và áp dụng giao dịch đã ký ngay cả khi phiên đăng nhập bị mất;
 * {@link BookingVnpayReturnRouter} quyết định trang tiếp theo dựa trên kết quả và phiên hiện tại.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14, BR-03
 *
 * @author TheGrandHaven Team
 */
@WebServlet("/booking/vnpay/return")
public class BookingVnpayReturnServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        Map<String, String> parameters = parameters(request);
        // Xử lý callback đã ký trước khi kiểm tra phiên: trình duyệt có thể mất session khi đi qua cổng thanh toán,
        // nhưng chữ ký, mã tham chiếu và số tiền vẫn đủ để Service xác thực kết quả giao dịch.
        BookingVnpayResult result;
        try {
            result = paymentService.handleVnpayCallback(parameters);
        } catch (BusinessException exception) {
            response.sendError(exception.getHttpStatusCode(), describe(exception, parameters));
            return;
        }
        HttpSession session = request.getSession(false);
        Integer sessionAccountId = session != null && session.getAttribute("accountId") instanceof Integer id ? id : null;
        boolean guest = sessionAccountId != null
                && RoleName.fromString(String.valueOf(session.getAttribute("role"))) == RoleName.GUEST;
        BookingVnpayReturnRouter.Route route =
                BookingVnpayReturnRouter.route(request.getContextPath(), sessionAccountId, guest, result);
        if (route.isForbidden()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, route.forbiddenMessage());
        } else {
            response.sendRedirect(route.redirectUrl());
        }
    }

    /** Tạo thông báo cho khách; nếu booking không còn nhận thanh toán thì kèm mã giao dịch VNPay hợp lệ. */
    private static String describe(BusinessException exception, Map<String, String> parameters) {
        String transaction = parameters.getOrDefault("vnp_TransactionNo", "");
        if ("M2-022".equals(exception.getErrorCode()) && transaction.matches("[0-9]{1,20}")) {
            return exception.getMessage() + " If VNPay already charged you, please contact reception and quote VNPay"
                    + " transaction " + transaction + ".";
        }
        return exception.getMessage();
    }

    private static Map<String, String> parameters(HttpServletRequest request) {
        // Chỉ chuyển các tham số VNPay đơn trị cho Service, tránh nhận nhầm dữ liệu khác trên query string.
        Map<String, String> values = new TreeMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            if (entry.getKey().startsWith("vnp_") && entry.getValue().length == 1) {
                values.put(entry.getKey(), entry.getValue()[0]);
            }
        }
        return values;
    }
}
