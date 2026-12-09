package com.grandhaven.spa.support;

import com.grandhaven.controller.spa.SpaComponents;
import com.grandhaven.controller.spa.SpaMessages;
import com.grandhaven.spa.support.dao.DevAccountRow;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Retired Module 3 development login; redirects every request to the shared login.
 *
 * <p>Mật khẩu seed trong {@code resort.sql} là chuỗi giả, không đăng nhập thật được. Chỉ hoạt động khi
 * All authentication now goes through Module 1, regardless of the legacy dev-login setting.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      Không có
 * <p>BR:      BR-03
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager (chỉ môi trường dev)
 *
 * <p>Khi merge: BẮT BUỘC xoá servlet này và tham số {@code spa.devLogin.enabled} khi merge / deploy.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [DevLoginServlet] → SpaAccountService.getDevLoginAccounts() / getDevLoginAccountById()
 *           → SpaAccountDao → DB (account, account_role, role, guest_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
@WebServlet(urlPatterns = {"/spa-dev/login", "/spa-dev/logout"})
public class DevLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(DevLoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // BR-03: all roles must authenticate through the shared password and lockout service.
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // BR-03: all roles must authenticate through the shared password and lockout service.
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }

    /**
     * Trang đầu tiên theo vai trò.
     *
     * @param role tên role đã chuẩn hoá ({@link SpaRoles})
     * @return đường dẫn (không gồm context path) của trang đầu tiên
     */
    public static String homeFor(String role) {
        if (SpaRoles.THERAPIST.equals(role)) {
            return "/spa/therapist/schedule";
        }
        if (SpaRoles.RECEPTIONIST.equals(role) || SpaRoles.MANAGER.equals(role)) {
            return "/spa/reception";
        }
        return "/spa/schedule";
    }
}
