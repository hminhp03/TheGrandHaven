package com.grandhaven.controller.fnb;

// Enum MealTime: đổi chuỗi "BREAKFAST"/"LUNCH"/"DINNER" từ form thành enum (readDay()).
import com.grandhaven.constant.MealTime;
// Enum RoleName: vai trò tài khoản; trang này chỉ cho GUEST.
import com.grandhaven.constant.RoleName;
// DTO DaySelectionRequest: gói mọi bữa khách chọn trong 1 ngày → truyền vào Service.saveDaySelections().
import com.grandhaven.dto.request.DaySelectionRequest;
// DTO MealSelectionRequest: 1 bữa (ngày, bữa, danh sách món, ghi chú).
import com.grandhaven.dto.request.MealSelectionRequest;
// DTO OrderItemLine: 1 dòng món (menuItemId, quantity).
import com.grandhaven.dto.request.OrderItemLine;
// DTO ActiveStay: 1 kỳ lưu trú đang ở (phòng, villa, ngày ở, gói bữa).
import com.grandhaven.dto.response.ActiveStay;
// DTO DayPlanResponse: dữ liệu cả trang Chọn món (các bữa, thực đơn, đơn đã đặt) → đặt vào request attribute "plan"
//   cho JSP.
import com.grandhaven.dto.response.DayPlanResponse;
// BusinessException: lỗi nghiệp vụ có mã M4-xxx và HTTP status, Service ném ra.
import com.grandhaven.exception.BusinessException;
// Interface MealOrderService (tầng Service) — Servlet chỉ gọi qua interface.
import com.grandhaven.service.MealOrderService;
// Lớp cài đặt MealOrderServiceImpl — tạo 1 lần trong init().
import com.grandhaven.service.impl.MealOrderServiceImpl;
// FnbI18nUtil: lấy câu chữ VI/EN theo khoá (flash.confirmed, error.M4-xxx…).
import com.grandhaven.util.FnbI18nUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PreselectMealServlet — Khách chọn món theo bữa (Figma 24) và xem xác nhận (Figma 25).
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16 (AF16-1, EF16-1, EF16-2)
 * <p>BR:      BR-03 (chỉ Guest; id khách lấy từ session)
 * <p>Actor:   Guest
 *
 * <p>URL:
 * <ul>
 *   <li>{@code GET  /fnb/meals?date=} → {@code views/fnb/meal-selection.jsp}
 *   <li>{@code POST /fnb/meals} → lưu cả ngày → redirect {@code /fnb/meals/confirmation?date=}
 *   <li>{@code POST /fnb/meals/cancel} → huỷ 1 đơn trước cutoff → redirect {@code /fnb/meals?date=}
 *   <li>{@code GET  /fnb/meals/confirmation?date=} → {@code views/fnb/meal-order-confirmation.jsp}
 * </ul>
 * Form gửi {@code meals=BREAKFAST&meals=DINNER} (các bữa còn mở), {@code qty_DINNER_12=1},
 * {@code note_DINNER=...}. KHÔNG nhận giá hay id khách từ form.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// servlet nhận /fnb/meals, /fnb/meals/cancel, /fnb/meals/confirmation
// LUỒNG Xác nhận món · 3 → 4: dòng 156 (POST: nhận form chọn món (hoặc huỷ bữa))
// LUỒNG GET /fnb/meals · 2 → 3: dòng 108 (GET: mở trang chọn món hoặc trang xác nhận)
// ChinhSuaMon-5 TuanNay-7 TuanTruoc-7 TuanSau-7 ONgay-7 VeTuanKyNghi-7 TabAmThuc-5 BuocChonMon-5 BuocXacNhan-5
//   QuayLaiChonMon-5 ChonMon-5 SuaMon-5 QuayLaiAmThuc-5 XemBuaDaXacNhan-5 DatMonBietThu-5 DatNgayDauTrang-2
//   DatNgayCanhThucDon-2 DatNgayHoSo-2 DatNgayKhoi1-2 DatNgayKhoi2-2 DatNgayTrongSo-2 DatNgayDongHo-2 DatBuaSang-2
//   DatBuaTrua-2 DatBuaToi-2 → dòng 108 · XacNhanMon-5 → dòng 156
// Dòng này: báo Tomcat servlet này nhận /fnb/meals, /fnb/meals/cancel, /fnb/meals/confirmation
@WebServlet(urlPatterns = {"/fnb/meals", "/fnb/meals/cancel", "/fnb/meals/confirmation"})
// Kế thừa HttpServlet: Tomcat gọi doGet() / doPost() theo phương thức HTTP.
public class PreselectMealServlet extends HttpServlet {

    // Đường dẫn JSP trang chọn món.
    private static final String VIEW_SELECTION = "/views/fnb/meal-selection.jsp";
    // Đường dẫn JSP trang đã xác nhận.
    private static final String VIEW_CONFIRMATION = "/views/fnb/meal-order-confirmation.jsp";

    // Biến thành viên mealOrderService: Service dùng chung cho mọi request của servlet.
    private MealOrderService mealOrderService;

    /**
     * Tạo MealOrderService một lần cho Servlet, giờ phục vụ / giờ chốt đọc từ web.xml (ADR-M4-003).
     *
     * @throws IllegalStateException nếu giờ phục vụ trong web.xml sai định dạng HH:mm (KitchenCutoffUtil)
     */
    @Override
    // Tomcat gọi init() 1 lần khi nạp servlet.
    public void init() throws ServletException {
        // Tạo MealOrderServiceImpl, truyền chính sách giờ chốt đọc từ web.xml (FnbGuard.cutoffFrom).
        mealOrderService = new MealOrderServiceImpl(FnbGuard.cutoffFrom(getServletContext()));   // tạo Service khi khởi động
    }

    @Override
    // GET: mở trang chọn món hoặc trang xác nhận
    // LUỒNG Xác nhận món · 10 → 11: dòng 297 (lấy dữ liệu 3 bữa của ngày)
    // LUỒNG GET /fnb/meals · 3 → 4: dòng 111 (kiểm tra đăng nhập khách)
// ChinhSuaMon-6 BuocChonMon-6 ChonMon-6 SuaMon-6 QuayLaiAmThuc-6 → dòng 132 · TuanNay-8 TuanTruoc-8 TuanSau-8 ONgay-8
//   VeTuanKyNghi-8 TabAmThuc-6 QuayLaiChonMon-6 DatMonBietThu-6 DatNgayDauTrang-3 DatNgayCanhThucDon-3 DatNgayHoSo-3
//   DatNgayKhoi1-3 DatNgayKhoi2-3 DatNgayTrongSo-3 DatNgayDongHo-3 DatBuaSang-3 DatBuaTrua-3 DatBuaToi-3 → dòng 140 ·
//   BuocXacNhan-6 GoiThemTinhTien-11 XacNhanMon-11 XemBuaDaXacNhan-6 → dòng 128
// Hàm doGet: mở trang chọn món hoặc trang xác nhận (kiểm tra đăng nhập khách trước)
    // [DB] Hàm này (qua Service) đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member
    //   (M2), health_profile (M1), residence_declaration (M2), daily_meal_order, menu_item (M1 Admin), meal_order_item,
    //   extra_fb_order, extra_fb_order_item, guest_profile (M1)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM health_profile; SELECT TOP 20 *
    //   FROM residence_declaration; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM menu_item; SELECT TOP
    //   20 * FROM meal_order_item; SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item;
    //   SELECT TOP 20 * FROM guest_profile;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // LUỒNG GET /fnb/meals · 4 → 5: dòng 128 (có phải trang xác nhận không)
        Integer accountId = FnbGuard.requireRole(request, response, RoleName.GUEST);   // kiểm tra đăng nhập khách
        // Không qua kiểm tra →
        if (accountId == null) {
            // dừng (FnbGuard đã gửi phản hồi).
            return;
        }
        // Huỷ đơn chỉ được làm bằng POST →
        if ("/fnb/meals/cancel".equals(request.getServletPath())) {   // huỷ bữa phải dùng POST
            // GET vào /cancel trả 405.
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // GET vào /cancel → lỗi 405
            return;
        }
        // Chuyển lời nhắn flash từ session sang request (để JSP hiện 1 lần rồi mất).
        FnbGuard.moveFlash(request);   // chuyển lời nhắn sang trang
        // LUỒNG GET /fnb/meals · 5 → 6: dòng 132 (edit=1 thì mở trang sửa)
// BuocXacNhan-7 GoiThemTinhTien-12 XacNhanMon-12 XemBuaDaXacNhan-7 → dòng 140
// Dòng này: xem địa chỉ có phải /fnb/meals/confirmation không (trang xác nhận)
        boolean confirmation = "/fnb/meals/confirmation".equals(request.getServletPath());   // có phải trang xác nhận không
        // LUỒNG GET /fnb/meals · 6 → 7: dòng 140 (dựng trang)
// ChinhSuaMon-7 BuocChonMon-7 ChonMon-7 SuaMon-7 QuayLaiAmThuc-7 → dòng 140
// Dòng này: có edit=1 trên địa chỉ thì mở trang sửa, không tự chuyển sang trang xác nhận
        boolean preferSummary = !confirmation && !"1".equals(request.getParameter("edit"));   // edit=1 thì mở trang sửa
        // LUỒNG Xác nhận món · 10 → 11: dòng 297 (lấy dữ liệu 3 bữa của ngày)
        // LUỒNG GET /fnb/meals · 7 → 8: dòng 277 (các villa khách đang ở)
// ChinhSuaMon-8 TuanNay-9 TuanTruoc-9 TuanSau-9 ONgay-9 VeTuanKyNghi-9 TabAmThuc-7 BuocChonMon-8 BuocXacNhan-8
//   GoiThemTinhTien-13 QuayLaiChonMon-7 ChonMon-8 SuaMon-8 QuayLaiAmThuc-8 XacNhanMon-13 XemBuaDaXacNhan-8
//   DatNgayDauTrang-4 DatNgayCanhThucDon-4 DatNgayHoSo-4 DatNgayKhoi1-4 DatNgayKhoi2-4 DatNgayTrongSo-4 DatNgayDongHo-4
//   DatBuaSang-4 DatBuaTrua-4 DatBuaToi-4 → dòng 297 · DatMonBietThu-7 → dòng 281
// Dòng này: gọi hàm render để lấy dữ liệu và hiện trang
        render(request, response, accountId, FnbGuard.parseDate(request.getParameter("date")),   // dựng trang
                confirmation ? VIEW_CONFIRMATION : VIEW_SELECTION, preferSummary);
    }

    @Override
    // POST: nhận form chọn món (hoặc huỷ bữa)
    // LUỒNG Xác nhận món · 4 → 4a: dòng 161 (kiểm tra đăng nhập khách)
// XacNhanMon-6 → dòng 200
// Hàm doPost: nhận form chọn món (kiểm tra đăng nhập, mã _csrf), lưu, rồi chuyển sang trang xác nhận
    // [DB] Hàm này (qua Service) đọc: health_profile (M1), daily_meal_order, room_booking (M2), booking (M2),
    //   retreat_package (M2), room_booking_member (M2), menu_item (M1 Admin), guest_profile (M1) · ghi:
    //   daily_meal_order, meal_order_item, audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM meal_order_item; SELECT TOP 20
    //   * FROM audit_log; SELECT TOP 20 * FROM health_profile; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   booking; SELECT TOP 20 * FROM retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM
    //   menu_item; SELECT TOP 20 * FROM guest_profile;
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đọc form theo UTF-8 (ghi chú tiếng Việt không lỗi font).
        request.setCharacterEncoding("UTF-8");   // đọc form tiếng Việt không lỗi
        // LUỒNG Xác nhận món · 4a → 4b: dòng 168 (chống form giả mạo)
        Integer accountId = FnbGuard.requireRole(request, response, RoleName.GUEST);   // kiểm tra đăng nhập khách
        // Không qua →
        if (accountId == null) {
            // dừng.
            return;
        }
        // LUỒNG Xác nhận món · 4b → 4c: dòng 174 (ngày đặt món)
        if (!FnbGuard.validCsrf(request)) {   // chống form giả mạo
            // Sai mã → 403.
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token");   // sai mã → lỗi 403
            return;
        }
        // LUỒNG Xác nhận món · 4c → 4d: dòng 179 (đổi accountId → guestProfileId)
        LocalDate date = FnbGuard.parseDate(request.getParameter("date"));   // ngày đặt món
        // back = URL quay lại trang chọn món (chế độ sửa) của đúng ngày đó.
        String back = request.getContextPath() + "/fnb/meals?edit=1" + (date == null ? "" : "&date=" + date);
        try {
            // LUỒNG Xác nhận món · 4d → 4e: dòng 195 (chọn đúng villa)
            int guestProfileId = FnbGuard.guestProfileId(request, mealOrderService, accountId); // đổi accountId → guestProfileId
            // Nếu URL là /fnb/meals/cancel →
            if ("/fnb/meals/cancel".equals(request.getServletPath())) {   // đang huỷ bữa?
                // mealOrderId = id đơn cần huỷ (input ẩn "mealOrderId").
                int mealOrderId = FnbGuard.parseQuantity(request.getParameter("mealOrderId"));   // mã đơn cần huỷ
                // Gọi Service huỷ đơn: truyền guestProfileId (chủ đơn), accountId (ghi audit), mealOrderId.
                // → Đi tới MealOrderServiceImpl.cancelSelection(): kiểm tra chủ đơn và giờ chốt rồi huỷ bữa.
                mealOrderService.cancelSelection(guestProfileId, accountId, mealOrderId);   // huỷ bữa
                // Đặt lời nhắn "đã huỷ" vào session (flash) theo ngôn ngữ hiện tại.
                FnbGuard.flash(request, FnbGuard.FLASH_MESSAGE,   // lời nhắn đã huỷ
                        FnbI18nUtil.text(FnbGuard.lang(request), "flash.cancelled"));
                // Chuyển hướng về trang chọn món (mẫu Post/Redirect/Get, F5 không gửi lại form).
                response.sendRedirect(back);   // quay lại trang sửa
                return;
            }
            // LUỒNG Xác nhận món · 4e → 4f: dòng 200 (lưu các món vào DB)
            Integer stayId = FnbGuard.selectedStay(request, mealOrderService.listStays(guestProfileId));   // chọn đúng villa
            // LUỒNG Xác nhận món · 4f → 5: MealOrderServiceImpl.java dòng 408 (kiểm tra luật rồi lưu các bữa của một
            //   ngày)
// XacNhanMon-7 → MealOrderServiceImpl.java dòng 408
// Dòng này: gọi Service kiểm tra luật và lưu các món của ngày vào database
            mealOrderService.saveDaySelections(guestProfileId, stayId, accountId, readDay(request, date));   // lưu các món vào DB
            // lưu lời nhắn "Đã xác nhận món" cho trang sau
            // LUỒNG Xác nhận món · 9 → 10: dòng 108 (GET: mở trang chọn món hoặc trang xác nhận), trình duyệt gửi GET
            //   mới
            FnbGuard.flash(request, FnbGuard.FLASH_MESSAGE, FnbI18nUtil.text(FnbGuard.lang(request), "flash.confirmed"));
            // LUỒNG Xác nhận món · 9 → 10: dòng 108 (GET: mở trang chọn món hoặc trang xác nhận), trình duyệt gửi GET
            //   mới
// XacNhanMon-10 → dòng 108
// Dòng này: lưu xong thì bảo trình duyệt mở trang xác nhận (Post/Redirect/Get, F5 không gửi lại form)
            response.sendRedirect(request.getContextPath() + "/fnb/meals/confirmation?date=" + date);   // sang trang xác nhận
        // lỗi nghiệp vụ (M4-0xx): hiện lại trang chọn món kèm lỗi
        // LUỒNG Xác nhận món · lỗi → dòng 219 (hiện lại trang chọn món kèm lỗi)
        } catch (BusinessException e) {
            // đặt câu lỗi + mã lỗi vào request attribute FLASH_ERROR cho JSP.
            request.setAttribute(FnbGuard.FLASH_ERROR,   // gửi câu lỗi sang JSP
                    FnbI18nUtil.error(FnbGuard.lang(request), e.getErrorCode(), e.getMessage()) + " (" + e.getErrorCode() + ")");
            // Trả HTTP status của lỗi (409, 400, …).
            response.setStatus(e.getHttpStatusCode());   // trả mã lỗi HTTP
            // Hiện lại trang chọn món kèm lỗi (không chuyển hướng để giữ lỗi).
            render(request, response, accountId, date, VIEW_SELECTION, false);
        }
    }

    // đọc ô meals, qty_<bữa>_<món>, note_<bữa> thành DaySelectionRequest
    // LUỒNG Xác nhận món · 4f → 5: MealOrderServiceImpl.java dòng 408 (kiểm tra luật rồi lưu các bữa của một ngày)
    private DaySelectionRequest readDay(HttpServletRequest request, LocalDate date) {
        // meals: danh sách các bữa đọc được.
        List<MealSelectionRequest> meals = new ArrayList<>();
        // mealKeys = các giá trị input "meals" (vd ["LUNCH","DINNER"]) — bữa nào có trên form.
        String[] mealKeys = request.getParameterValues("meals");   // các bữa có trong form
        // Có bữa nào thì mới đọc tiếp.
        if (mealKeys != null) {
            // params = toàn bộ tham số của form (tên → mảng giá trị).
            Map<String, String[]> params = request.getParameterMap();   // tất cả ô của form
            // Duyệt từng bữa key.
            for (String key : mealKeys) {
                // Biến mealTime: bữa dạng enum.
                MealTime mealTime;
                try {
                    // Đổi chuỗi key thành enum MealTime.
                    mealTime = MealTime.valueOf(key);
                // Chuỗi lạ (form bị sửa) →
                } catch (IllegalArgumentException e) {
                    // để null, Service sẽ trả M4-001.
                    mealTime = null; // Service trả M4-001
                }
                // prefix = tiền tố tên ô số suất của bữa này, vd "qty_LUNCH_".
                String prefix = "qty_" + key + "_";
                // items: các dòng món của bữa.
                List<OrderItemLine> items = new ArrayList<>();
                // Duyệt mọi tham số của form.
                for (Map.Entry<String, String[]> param : params.entrySet()) {
                    // Tên tham số bắt đầu bằng prefix (vd "qty_LUNCH_112") →
                    if (param.getKey().startsWith(prefix)) {
                        // menuItemId = phần số sau prefix (112).
                        int menuItemId = FnbGuard.parseQuantity(param.getKey().substring(prefix.length()));   // mã món từ tên ô
                        // quantity = giá trị ô số suất.
                        int quantity = FnbGuard.parseQuantity(param.getValue()[0]);   // số suất
                        // Thêm dòng món (menuItemId, quantity) vào items.
                        items.add(new OrderItemLine(menuItemId, quantity));
                    }
                }
                // Thêm 1 bữa: ngày, bữa, items, ghi chú lấy từ ô "note_<bữa>".
                meals.add(new MealSelectionRequest(date, mealTime, items, request.getParameter("note_" + key)));
            }
        }
        // Trả DaySelectionRequest(date, meals) cho doPost().
        return new DaySelectionRequest(date, meals);
    }

    // Nạp dữ liệu và chuyển tới JSP (view).
    private void render(HttpServletRequest request, HttpServletResponse response, int accountId, LocalDate date,
                        String view, boolean preferSummary) throws ServletException, IOException {
        try {
            // Đổi accountId → guestProfileId.
            int guestProfileId = FnbGuard.guestProfileId(request, mealOrderService, accountId); // đổi accountId → guestProfileId
            // LUỒNG GET /fnb/meals · 8 → 9: dòng 281 (villa đang xem)
            List<ActiveStay> stays = mealOrderService.listStays(guestProfileId);   // các villa khách đang ở
            // LUỒNG GET /fnb/meals · 9 → 10: dòng 297 (lấy dữ liệu 3 bữa của ngày)
// DatMonBietThu-8 → dòng 297
// Dòng này: chọn villa đang đặt món (theo ?stay=, theo session hoặc villa duy nhất)
            Integer stayId = FnbGuard.selectedStay(request, stays);   // villa đang xem
            // Khách ở nhiều phòng mà chưa chọn →
            if (stays.size() > 1 && stayId == null) {
                // chuyển sang trang Chọn phòng (/fnb/stays).
                response.sendRedirect(FnbGuard.staysUrl(request, "meals", date));   // nhiều villa → trang chọn villa
                return;
            }
            // Đặt số phòng vào attribute fnbStayCount (JSP hiện nút đổi phòng khi > 1).
            request.setAttribute("fnbStayCount", stays.size());   // JSP biết có mấy villa
            // LUỒNG Xác nhận món · 11 → 12: dòng 348 (hiện trang JSP)
            // LUỒNG GET /fnb/meals · 10 → 11: dòng 305 (ngày đã đặt món mà không có edit=1 → sang trang xác nhận)
// ChinhSuaMon-9 TuanNay-10 TuanTruoc-10 TuanSau-10 ONgay-10 VeTuanKyNghi-10 TabAmThuc-8 BuocChonMon-9 BuocXacNhan-9
//   GoiThemTinhTien-14 QuayLaiChonMon-8 ChonMon-9 SuaMon-9 QuayLaiAmThuc-9 XacNhanMon-14 XemBuaDaXacNhan-9
//   DatMonBietThu-9 DatNgayDauTrang-5 DatNgayCanhThucDon-5 DatNgayHoSo-5 DatNgayKhoi1-5 DatNgayKhoi2-5 DatNgayTrongSo-5
//   DatNgayDongHo-5 DatBuaSang-5 DatBuaTrua-5 DatBuaToi-5 → MealOrderServiceImpl.java dòng 251
// Dòng này: gọi Service lấy dữ liệu 3 bữa của ngày
            DayPlanResponse plan = mealOrderService.getDayPlan(guestProfileId, stayId, date,   // lấy dữ liệu 3 bữa của ngày
                    FnbGuard.parseDate(request.getParameter("week")));   // tuần đang xem (?week=)
            // ngày đã đặt món mà không có edit=1 → sang trang xác nhận
            // LUỒNG GET /fnb/meals · 11 → 12: dòng 330 (gửi dữ liệu sang JSP tên "plan"); đã đặt mà không có edit=1 →
            //   dòng 322 sang trang xác nhận
// TabAmThuc-10 QuayLaiChonMon-10 DatNgayDauTrang-7 DatNgayCanhThucDon-7 DatNgayHoSo-7 DatNgayKhoi1-7 DatNgayKhoi2-7
//   DatNgayTrongSo-7 DatNgayDongHo-7 DatBuaSang-7 DatBuaTrua-7 DatBuaToi-7 → dòng 348
// Dòng này: ngày đã đặt món mà không có edit=1 thì chuyển sang trang xác nhận
            if (preferSummary && plan.getPackageServings() > 0) {
                // Giữ lời nhắn (nếu có) cho trang sau khi chuyển hướng
                // giữ lời nhắn hiện có bằng cách chuyển vào session (flash),
                for (String key : new String[] {FnbGuard.FLASH_MESSAGE, FnbGuard.FLASH_ERROR}) { // giữ lời nhắn khi chuyển trang
                    // kept = lời nhắn trong request (nếu có),
                    Object kept = request.getAttribute(key);
                    // có thì
                    if (kept != null) {
                        // lưu vào session.
                        FnbGuard.flash(request, key, kept.toString());   // lưu lại lời nhắn
                    }
                }
                // lang = ngôn ngữ trên URL (nếu có).
                String lang = request.getParameter("lang");   // ngôn ngữ trên URL
                // week = tuần đang xem trên URL (nếu có).
                LocalDate week = FnbGuard.parseDate(request.getParameter("week"));   // tuần đang xem
                // Chuyển sang trang xác nhận của ngày plan, giữ tuần và ngôn ngữ.
                response.sendRedirect(request.getContextPath() + "/fnb/meals/confirmation?date=" + plan.getIsoDate()
                        + (week == null ? "" : "&week=" + week)
                        + (lang == null ? "" : "&lang=" + FnbI18nUtil.normalize(lang)));
                // Dừng ở đây.
                return;
            }
            // LUỒNG Xác nhận món · 11 → 12: dòng 348 (hiện trang JSP)
            // LUỒNG GET /fnb/meals · 12 → 13: dòng 348 (hiện trang JSP)
            request.setAttribute("plan", plan);   // gửi dữ liệu sang JSP tên "plan"
            // fnb-lock.js: giờ server để bù lệch đồng hồ máy khách khi làm mờ nút "Chỉnh sửa món" đúng phút thứ 5
            // Đặt giờ server (ms) để fnb-lock.js tính đúng mốc khoá 5 phút.
            request.setAttribute("fnbServerNow", System.currentTimeMillis());   // giờ server cho đồng hồ khoá
        // Không có phòng đang ở / không có hồ sơ khách →
        } catch (BusinessException e) {
            // Không có phòng đang ở (M4-003) hoặc không có hồ sơ khách: JSP hiện thông báo thay cho thực đơn
            // đặt câu báo lỗi vào attribute "blockingError" (JSP hiện thông báo thay thực đơn).
            request.setAttribute("blockingError", FnbI18nUtil.error(FnbGuard.lang(request), e.getErrorCode(), e.getMessage()));
        }
        // LUỒNG Xác nhận món · 12 → hết: hiện meal-order-confirmation.jsp
        // LUỒNG GET /fnb/meals · 13 → hết: hiện meal-order-confirmation.jsp (/confirmation) hoặc meal-selection.jsp
// ChinhSuaMon-11 TuanNay-12 TuanTruoc-12 TuanSau-12 VeTuanKyNghi-12 TabAmThuc-11 BuocChonMon-11 QuayLaiChonMon-11
//   ChonMon-11 SuaMon-11 QuayLaiAmThuc-11 DatMonBietThu-11 DatNgayDauTrang-8 DatNgayCanhThucDon-8 DatNgayHoSo-8
//   DatNgayKhoi1-8 DatNgayKhoi2-8 DatNgayTrongSo-8 DatNgayDongHo-8 DatBuaSang-8 DatBuaTrua-8 DatBuaToi-8 →
//   meal-selection.jsp · ONgay-12 → meal-selection.jsp / meal-order-confirmation.jsp · BuocXacNhan-11
//   GoiThemTinhTien-16 XacNhanMon-16 XemBuaDaXacNhan-11 → meal-order-confirmation.jsp
// Dòng này: chuyển sang trang JSP (trang chọn món hoặc trang xác nhận) để hiện ra
        request.getRequestDispatcher(view).forward(request, response);   // hiện trang JSP
    }
}
