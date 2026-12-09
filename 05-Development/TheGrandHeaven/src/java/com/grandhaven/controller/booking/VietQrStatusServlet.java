package com.grandhaven.controller.booking;

import com.google.gson.Gson;
import com.grandhaven.service.SepayPaymentService;
import com.grandhaven.service.impl.SepayPaymentServiceImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * Cung cấp trạng thái VietQR cho trang thanh toán của khách mà không để trình duyệt tự đánh dấu đã thanh toán.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03, Data BR #14
 *
 * @author TheGrandHaven Team
 */
@WebServlet("/my-bookings/vietqr-status")
public class VietQrStatusServlet extends HttpServlet {
    private final SepayPaymentService service = new SepayPaymentServiceImpl();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        // Không cache trạng thái giao dịch và chỉ cho Guest đang đăng nhập tra cứu.
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        var session = req.getSession(false);
        // BR-03: AuthFilter bảo vệ URL; kiểm tra session tại đây để endpoint cũng từ chối trực tiếp khi thiếu quyền.
        if (session == null || !(session.getAttribute("accountId") instanceof Integer)
                || !"guest".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            res.setStatus(401); res.getWriter().write("{}"); return;
        }
        try {
            // Reference phải thuộc account hiện tại; Service tra payment và trạng thái server-side, không tin trình duyệt.
            var result = service.status((Integer) session.getAttribute("accountId"), req.getParameter("reference"));
            res.getWriter().write(new Gson().toJson(Map.of("status", result.successful() ? "completed" : "pending",
                    "bookingIds", result.bookingIds())));
        } catch (IllegalArgumentException ex) { res.setStatus(404); res.getWriter().write("{}"); }
        catch (IllegalStateException ex) { res.setStatus(503); res.getWriter().write("{}"); }
    }
}
