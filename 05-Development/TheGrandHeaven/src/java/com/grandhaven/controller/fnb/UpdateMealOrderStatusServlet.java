package com.grandhaven.controller.fnb;

// Enum MealOrderStatus: Ordered → Preparing → Ready for Delivery → Delivered (và Cancelled, Returned).
import com.grandhaven.constant.MealOrderStatus;
// DTO KitchenOrderRef: mã đơn MO-…/EX-….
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
import java.util.Locale;

/**
 * UpdateMealOrderStatusServlet — Bếp chuyển trạng thái đơn: Ordered → Preparing → Ready for Delivery → Delivered.
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC18
 * <p>BR:      BR-03
 * <p>Actor:   Chef (Preparing, Ready for Delivery), F&amp;B Staff (Delivered)
 *
 * <p>URL: {@code POST /fnb/chef/order-status} ({@code ref=MO-57}, {@code next=Preparing},
 * {@code returnTo=dashboard|detail}) → redirect (Post/Redirect/Get).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// servlet nhận lệnh đổi trạng thái của bếp
// LUỒNG POST /fnb/chef/order-status · 3 → 4: dòng 72 (POST: đổi trạng thái phiếu)
// TrangThaiBep-7 KhachTraLai-7 TrangThaiChiTiet-7 XacNhanHop-5 → dòng 72
// Dòng này: báo Tomcat servlet này nhận địa chỉ /fnb/chef/order-status (đổi trạng thái phiếu)
@WebServlet("/fnb/chef/order-status")
public class UpdateMealOrderStatusServlet extends HttpServlet {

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
        mealOrderService = new MealOrderServiceImpl(FnbGuard.cutoffFrom(getServletContext()));   // tạo Service khi khởi động
    }

    @Override
    // GET không được phép (đổi trạng thái phải dùng POST).
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Trả 405.
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // GET → lỗi 405
    }

    @Override
    // POST: đổi trạng thái phiếu
    // LUỒNG POST /fnb/chef/order-status · 4 → 5: dòng 84 (chống form giả mạo)
// TrangThaiBep-8 KhachTraLai-8 TrangThaiChiTiet-8 XacNhanHop-6 → dòng 104
// Hàm doPost: nhận lệnh đổi trạng thái từ bảng bếp (kiểm tra vai trò, mã _csrf)
    // [DB] Hàm này (qua Service) đọc: daily_meal_order, extra_fb_order · ghi: daily_meal_order, extra_fb_order,
    //   audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20
    //   * FROM audit_log;
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Chef: bắt đầu nấu / nấu xong; F&B Staff: đã mang tới villa / khách trả lại; Admin: được làm cả 4 bước
        //   (KitchenRole.mayMoveTo)
        // Kiểm tra là nhân viên bếp, lấy access (accountId, role).
        FnbGuard.KitchenAccess access = FnbGuard.requireKitchen(request, response);   // chỉ nhân viên bếp
        // Không qua →
        if (access == null) {
            // dừng.
            return;
        }
        // LUỒNG POST /fnb/chef/order-status · 5 → 6: dòng 90 (mã phiếu)
        if (!FnbGuard.validCsrf(request)) {   // chống form giả mạo
            // Sai → 403.
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token");   // sai mã → lỗi 403
            return;
        }
        // LUỒNG POST /fnb/chef/order-status · 6 → 7: dòng 99 (trạng thái mới)
        KitchenOrderRef ref = KitchenOrderRef.parse(request.getParameter("ref"));   // mã phiếu
        // date = ngày đang xem trên dashboard (để quay lại đúng ngày).
        String date = request.getParameter("date");   // ngày đang xem
        // target = trang quay về: dashboard (nếu returnTo=dashboard hoặc ref sai) hoặc trang chi tiết đơn.
        String target = "dashboard".equals(request.getParameter("returnTo")) || ref == null   // quay về bảng hay chi tiết
                ? "/fnb/chef/dashboard" + (FnbGuard.parseDate(date) == null ? "" : "?date=" + FnbGuard.parseDate(date))
                : "/fnb/chef/order?ref=" + ref.code();
        try {
            // LUỒNG POST /fnb/chef/order-status · 7 → 8: dòng 104 (Service kiểm tra quyền rồi đổi trạng thái trong DB)
            MealOrderStatus next = MealOrderStatus.fromDbValue(request.getParameter("next"));   // trạng thái mới
            // Service kiểm tra quyền rồi đổi trạng thái trong DB
            // LUỒNG POST /fnb/chef/order-status · 8 → 9: dòng 126 (quay về trang trước); lỗi → dòng None
// TrangThaiBep-9 KhachTraLai-9 TrangThaiChiTiet-9 XacNhanHop-7 → MealOrderServiceImpl.java dòng 804
// Dòng này: gọi Service kiểm tra quyền và đổi trạng thái phiếu trong database
            mealOrderService.updateStatus(ref, next, access.accountId(), access.role(), request.getParameter("reason"));
            // Màn bếp chỉ dùng tiếng Việt: câu thông báo lấy từ fnb_vi.properties (chef.flash.status, chef.step.*)
            // stepKey = khoá câu chữ của bước, vd "chef.step.ready-for-delivery".
            String stepKey = "chef.step." + next.toDbValue().toLowerCase(Locale.ROOT).replace(' ', '-');
            // Lời nhắn "Đơn MO-… đã chuyển sang …" vào session.
            FnbGuard.flash(request, FnbGuard.FLASH_MESSAGE, FnbI18nUtil.text(FnbI18nUtil.VI, "chef.flash.status",
                    ref.code(), FnbI18nUtil.text(FnbI18nUtil.VI, stepKey)));
        // Chuỗi trạng thái lạ →
        } catch (IllegalArgumentException e) {
            // báo lỗi M4-007 (không đổi được theo cách đó).
            FnbGuard.flash(request, FnbGuard.FLASH_ERROR, FnbI18nUtil.error(FnbI18nUtil.VI, "M4-007",   // lời nhắn lỗi
                    "This order can no longer be changed that way.") + " (M4-007)");
        // Lỗi nghiệp vụ (sai thứ tự, không đủ quyền…) →
        } catch (BusinessException e) {
            // đặt câu lỗi + mã vào flash.
            FnbGuard.flash(request, FnbGuard.FLASH_ERROR,   // lời nhắn lỗi
                    FnbI18nUtil.error(FnbI18nUtil.VI, e.getErrorCode(), e.getMessage()) + " (" + e.getErrorCode() + ")");
        }
        // LUỒNG POST /fnb/chef/order-status · 9 → hết: về bảng bếp hoặc trang chi tiết
// TrangThaiBep-11 KhachTraLai-11 XacNhanHop-9 → MealPrepDashboardServlet.java dòng 32 · TrangThaiChiTiet-11 →
//   MealOrderDetailServlet.java dòng 33
// Dòng này: đổi xong thì bảo trình duyệt quay về bảng bếp hoặc trang chi tiết
        response.sendRedirect(request.getContextPath() + target);   // quay về trang trước
    }
}
