package com.grandhaven.controller.housekeeping;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * ============================================================================
 * SERVLET KHÓA THỰC THI THỦ CÔNG NIGHT AUDIT (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : Data BR #12 (Chu trình kiểm toán ca đêm tự động)
 * BR      : Data BR #12 (Chặn kích hoạt thủ công ngoài giờ quy định)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Bảo vệ tính toàn vẹn của chu trình Night Audit: Nghiêm cấm mọi hành vi gọi thủ công
 *   qua HTTP request để kích hoạt kiểm toán đêm.
 * - Chu trình Night Audit duy nhất trong ngày chỉ được phép chạy tự động bởi Background
 *   Scheduled Job vào đúng 00:00 hàng ngày, bảo đảm an toàn dữ liệu doanh thu và tồn kho.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
@WebServlet(urlPatterns = {"/housekeeping/night-audit"})
public class NightAuditServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Night Audit is scheduled to run once at 00:00.");
    }
}
