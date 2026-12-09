package com.grandhaven.controller.spa;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * SpaMemberSelectServlet — đường dẫn cũ {@code /spa/members} của bước "Ai sẽ dùng liệu trình này?".
 *
 * <p>Việc chọn người dùng liệu trình nay nằm NGAY TRÊN trang chọn giờ ({@code /spa/schedule/slots}, một hàng thẻ
 * người ở đầu trang) nên không còn trang riêng. Servlet này chỉ còn để các liên kết / dấu trang cũ không bị 404: mọi
 * yêu cầu được chuyển sang trang chọn giờ của đúng dịch vụ, chế độ và phòng, giữ {@code member} nếu có. Service vẫn
 * là nơi kiểm tra người đó thuộc phòng (M3-014).
 *
 * <p>Đích chuyển hướng là cố định (mã dịch vụ ép về số nguyên, chế độ chỉ {@code INCLUDED} / {@code PAID}) — không nhận
 * URL từ request (tránh open redirect).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   liên kết cũ /spa/members → [SpaMemberSelectServlet] → /spa/schedule/slots?...&member=N
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
@WebServlet("/spa/members")
public class SpaMemberSelectServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
        if (serviceId <= 0) {
            resp.sendRedirect(req.getContextPath() + SpaServletSupport.bookingPath(SpaServletSupport.stayParam(req)));
            return;
        }
        String url = SpaServletSupport.slotsUrl(req, SpaServletSupport.stayParam(req), serviceId,
                req.getParameter("mode"));
        Integer member = SpaServletSupport.memberParam(req);
        resp.sendRedirect(member == null ? url : url + "&member=" + member);
    }
}
