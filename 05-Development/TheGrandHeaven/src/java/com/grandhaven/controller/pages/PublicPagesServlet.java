package com.grandhaven.controller.pages;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Public Landing Page Controller: Dining, Spa, Experiences
 * Layer: Controller
 * Module: 1
 * UC: Public Landing Pages
 * BR: Không có
 * @author TheGrandHaven Team
 */
// "/spa" is served by Module 3 (SpaIntroServlet); do not map it here (duplicate URL = Tomcat deploy failure).
@WebServlet(urlPatterns = {"/dining", "/privacy-policy"})
public class PublicPagesServlet extends HttpServlet {

    @Override
    // Đọc hiểu: Chọn JSP theo URL; /privacy-policy hiển thị chính sách bảo vệ dữ liệu cá nhân.
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String servletPath = request.getServletPath();

        switch (servletPath) {
            case "/privacy-policy":
                request.getRequestDispatcher("/views/pages/personal-data-policy.jsp").forward(request, response);
                break;
            case "/dining":
                request.getRequestDispatcher("/views/pages/dining.jsp").forward(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/");
                break;
        }
    }
}