package com.grandhaven.controller.fnb;

// DTO KitchenOrderRef: mã đơn bếp dạng "MO-12" (bữa trong gói) hoặc "EX-3" (gọi thêm).
import com.grandhaven.dto.request.KitchenOrderRef;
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
 * MealOrderDetailServlet — Chi tiết 1 đơn cho bếp (Figma 38 "Meal Order Details").
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC18, UC20
 * <p>BR:      BR-03 (ADR-M4-008: chỉ mã đơn + số villa, không tên khách)
 * <p>Actor:   Chef
 *
 * <p>URL: {@code GET /fnb/chef/order?ref=MO-57} → {@code views/fnb/meal-order-detail.jsp}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Servlet của URL /fnb/chef/order — chi tiết 1 đơn cho bếp.
// BamPhieu-2 ChiTiet-2 LamMoiChiTiet-2 TrangThaiChiTiet-12 → dòng 60
// Dòng này: báo Tomcat servlet này nhận địa chỉ /fnb/chef/order (trang chi tiết đơn)
@WebServlet("/fnb/chef/order")
public class MealOrderDetailServlet extends HttpServlet {

    // Service bữa ăn.
    private MealOrderService mealOrderService;

    /**
     * Tạo MealOrderService một lần cho Servlet, giờ phục vụ / giờ chốt đọc từ web.xml (ADR-M4-003).
     *
     * @throws IllegalStateException nếu giờ phục vụ trong web.xml sai định dạng HH:mm (KitchenCutoffUtil)
     */
    @Override
    // Tomcat gọi 1 lần.
    public void init() throws ServletException {
        // Tạo MealOrderServiceImpl với giờ chốt từ web.xml.
        mealOrderService = new MealOrderServiceImpl(FnbGuard.cutoffFrom(getServletContext()));
    }

    @Override
    // GET: hiện chi tiết đơn ?ref=MO-…/EX-….
// BamPhieu-3 ChiTiet-3 LamMoiChiTiet-3 TrangThaiChiTiet-13 → dòng 78
// Hàm doGet: mở trang chi tiết một phiếu cho Chef / F&B Staff
    // [DB] Hàm này (qua Service) đọc: daily_meal_order, meal_order_item, menu_item (M1 Admin), room_booking (M2),
    //   extra_fb_order, extra_fb_order_item, health_profile (M1) · ghi: audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 *
    //   FROM meal_order_item; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP 20 * FROM health_profile;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra là nhân viên bếp, lấy access (accountId, role).
        FnbGuard.KitchenAccess access = FnbGuard.requireKitchen(request, response);   // chỉ nhân viên bếp được vào
        // Không qua →
        if (access == null) {
            // dừng.
            return;
        }
        // Chuyển lời nhắn flash sang request.
        FnbGuard.moveFlash(request);   // chuyển lời nhắn sang trang
        try {
            // BR-03: F&B Staff không đọc health_profile
            // Đặt attribute "order" = Service.getKitchenOrderDetail(mã đơn đã parse, accountId để audit, role có xem
            //   dị ứng không).
            // → Đi tới MealOrderServiceImpl.getKitchenOrderDetail(): dựng thẻ chi tiết 1 đơn cho màn bếp.
// BamPhieu-4 ChiTiet-4 LamMoiChiTiet-4 TrangThaiChiTiet-14 → MealOrderServiceImpl.java dòng 713
// Dòng này: gọi Service lấy chi tiết phiếu (dị ứng chỉ khi là Chef) rồi gửi sang JSP tên order
            request.setAttribute("order", mealOrderService.getKitchenOrderDetail(   // lấy chi tiết đơn cho JSP
                    KitchenOrderRef.parse(request.getParameter("ref")), access.accountId(), access.role().seesHealth()));
        // Lỗi (mã đơn sai, không tìm thấy…) →
        } catch (BusinessException e) {
            // trả HTTP status của lỗi,
            response.setStatus(e.getHttpStatusCode());   // trả mã lỗi HTTP
            // Màn bếp chỉ dùng tiếng Việt
            // đặt câu lỗi tiếng Việt vào "blockingError".
            request.setAttribute("blockingError", FnbI18nUtil.error(FnbI18nUtil.VI, e.getErrorCode(), e.getMessage()));
        }
        // Chuyển sang JSP meal-order-detail.
        // → Đi tới JSP /views/fnb/meal-order-detail.jsp: JSP đọc các request attribute vừa đặt ở trên để hiển thị.
// BamPhieu-6 ChiTiet-6 LamMoiChiTiet-6 TrangThaiChiTiet-16 → meal-order-detail.jsp
// Dòng này: chuyển sang meal-order-detail.jsp để hiện trang chi tiết
        request.getRequestDispatcher("/views/fnb/meal-order-detail.jsp").forward(request, response);   // hiện trang chi tiết
    }
}
