package com.grandhaven.controller.booking;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.grandhaven.dto.request.SepayTransferRequest;
import com.grandhaven.service.SepayPaymentService;
import com.grandhaven.service.impl.SepayPaymentServiceImpl;
import com.grandhaven.util.SepayWebhookAuth;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Nhận webhook chuyển khoản SePay, xác thực chữ ký máy-chủ-tới-máy-chủ và chuyển DTO sang Service.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03, Data BR #14
 *
 * @author TheGrandHaven Team
 */
@WebServlet("/payments/sepay/webhook")
public class SepayWebhookServlet extends HttpServlet {
    private final SepayPaymentService service = new SepayPaymentServiceImpl();
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        // Giới hạn kích thước body trước khi đọc/parse để webhook không nhận payload quá lớn.
        res.setContentType("application/json;charset=UTF-8");
        byte[] body = req.getInputStream().readNBytes(65537);
        if (body.length > 65536) { reply(res, 413, false); return; }
        // BR-03: xác thực webhook bằng thông tin ký server-to-server; endpoint này không dùng session trình duyệt.
        if (!SepayWebhookAuth.verify(body, req.getHeader("Authorization"),
                req.getHeader("X-SePay-Timestamp"), req.getHeader("X-SePay-Signature"))) {
            reply(res, 401, false); return;
        }
        try {
            // Chỉ chuyển payload đã xác thực thành DTO; Service chịu trách nhiệm đối chiếu giao dịch/booking.
            // DTO chưa được xem là thanh toán thành công cho tới khi Service khớp reference, số tiền và trạng thái booking.
            SepayTransferRequest transfer = new Gson().fromJson(new String(body, StandardCharsets.UTF_8), SepayTransferRequest.class);
            if (transfer == null) { reply(res, 400, false); return; }
            service.receive(transfer);
            reply(res, 201, true);
        } catch (JsonParseException | IllegalArgumentException ex) { reply(res, 400, false); }
        catch (IllegalStateException ex) { reply(res, 503, false); }
    }
    private static void reply(HttpServletResponse res, int status, boolean success) throws IOException {
        // Trả mã HTTP và JSON tối giản để SePay biết webhook đã được chấp nhận hay cần gửi lại.
        // 5xx cho phép gateway retry; 4xx báo payload hoặc thông tin xác thực không hợp lệ.
        res.setStatus(status); res.getWriter().write("{\"success\":" + success + "}");
    }
}
