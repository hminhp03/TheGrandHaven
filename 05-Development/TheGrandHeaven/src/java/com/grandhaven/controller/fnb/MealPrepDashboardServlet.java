package com.grandhaven.controller.fnb;

import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.MealOrderService;
import com.grandhaven.service.impl.MealOrderServiceImpl;
import com.grandhaven.util.FnbI18nUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * MealPrepDashboardServlet — Meal Operations Dashboard của bếp (Figma 37).
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17 (include UC20)
 * <p>BR:      BR-03 (chỉ Chef / Admin; dữ liệu sức khoẻ đã lọc tại SQL; không có tên khách)
 * <p>Actor:   Chef
 *
 * <p>URL: {@code GET /fnb/chef/dashboard?date=} → {@code views/fnb/chef-dashboard.jsp}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Servlet của URL /fnb/chef/dashboard — bảng điều phối bếp (UC17).
// LogoNhanVien-2 TongQuanBep-2 LamMoiBep-4 NgayTruoc-2 XemNgay-3 NgaySau-2 HomNay-2 TrangThaiBep-12 KhachTraLai-12
//   QuayLaiHangDoi-2 XacNhanHop-10 → dòng 60
// Dòng này: báo Tomcat servlet này nhận địa chỉ /fnb/chef/dashboard (bảng bếp)
@WebServlet("/fnb/chef/dashboard")
public class MealPrepDashboardServlet extends HttpServlet {

    // Service bữa ăn.
    private MealOrderService mealOrderService;

    /**
     * Tạo MealOrderService một lần cho Servlet, giờ phục vụ / giờ chốt đọc từ web.xml (ADR-M4-003).
     *
     * @throws IllegalStateException nếu giờ phục vụ trong web.xml sai định dạng HH:mm (KitchenCutoffUtil)
     */
    @Override
    // Tomcat gọi 1 lần khi nạp servlet.
    public void init() throws ServletException {
        // Tạo MealOrderServiceImpl với giờ chốt từ web.xml.
        mealOrderService = new MealOrderServiceImpl(FnbGuard.cutoffFrom(getServletContext()));   // tạo Service khi khởi động
    }

    @Override
    // GET: hiện bảng điều phối của một ngày.
// LogoNhanVien-3 TongQuanBep-3 LamMoiBep-5 NgayTruoc-3 XemNgay-4 NgaySau-3 HomNay-3 TrangThaiBep-13 KhachTraLai-13
//   QuayLaiHangDoi-3 XacNhanHop-11 → dòng 79
// Hàm doGet: mở bảng bếp, chỉ nhân viên bếp được vào
    // [DB] Hàm này (qua Service) đọc: daily_meal_order, meal_order_item, menu_item (M1 Admin), room_booking (M2),
    //   extra_fb_order, extra_fb_order_item, health_profile (M1) · ghi: audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 *
    //   FROM meal_order_item; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP 20 * FROM health_profile;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra là nhân viên bếp (Chef / F&B Staff / Admin); access chứa accountId và role.
        FnbGuard.KitchenAccess access = FnbGuard.requireKitchen(request, response);   // chỉ nhân viên bếp được vào
        // Không qua →
        if (access == null) {
            // dừng.
            return;
        }
        // Chuyển lời nhắn flash từ session sang request.
        FnbGuard.moveFlash(request);   // chuyển lời nhắn sang trang
        try {
            // BR-03: F&B Staff không đọc health_profile (không có cờ dị ứng, không ghi audit READ)
            // Đặt attribute "dashboard" = Service.getPrepDashboard(ngày ?date=, accountId để ghi audit, role có được
            //   xem dị ứng không).
            // → Đi tới MealOrderServiceImpl.getPrepDashboard(): gom đơn của ngày cho bảng bếp.
// LogoNhanVien-4 TongQuanBep-4 LamMoiBep-6 NgayTruoc-4 XemNgay-5 NgaySau-4 HomNay-4 TrangThaiBep-14 KhachTraLai-14
//   QuayLaiHangDoi-4 XacNhanHop-12 → MealOrderServiceImpl.java dòng 596
// Dòng này: gọi Service lấy bảng phiếu của ngày rồi gửi sang JSP tên dashboard
            request.setAttribute("dashboard", mealOrderService.getPrepDashboard(   // lấy bảng phiếu cho JSP
                    FnbGuard.parseDate(request.getParameter("date")), access.accountId(), access.role().seesHealth()));
        // Lỗi nghiệp vụ →
        } catch (BusinessException e) {
            // Màn bếp chỉ dùng tiếng Việt
            // đặt câu lỗi tiếng Việt vào "blockingError".
            request.setAttribute("blockingError", FnbI18nUtil.error(FnbI18nUtil.VI, e.getErrorCode(), e.getMessage()));
        }
        // Chuyển sang JSP chef-dashboard.
        // → Đi tới JSP /views/fnb/chef-dashboard.jsp: JSP đọc các request attribute vừa đặt ở trên để hiển thị.
// LogoNhanVien-6 TongQuanBep-6 LamMoiBep-8 NgayTruoc-6 XemNgay-7 NgaySau-6 HomNay-6 TrangThaiBep-16 KhachTraLai-16
//   QuayLaiHangDoi-6 XacNhanHop-14 → chef-dashboard.jsp
// Dòng này: chuyển sang chef-dashboard.jsp để hiện bảng bếp
        request.getRequestDispatcher("/views/fnb/chef-dashboard.jsp").forward(request, response);   // hiện bảng bếp
    }
}
