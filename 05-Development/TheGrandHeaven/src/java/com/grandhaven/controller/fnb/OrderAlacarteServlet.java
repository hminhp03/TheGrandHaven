package com.grandhaven.controller.fnb;

import com.grandhaven.constant.MealTime;
import com.grandhaven.constant.RoleName;
// DTO ExtraFbOrderRequest: đơn gọi thêm (ngày, bữa phục vụ cùng, các món) → truyền vào ExtraFbService.placeOrder().
import com.grandhaven.dto.request.ExtraFbOrderRequest;
// DTO OrderItemLine: 1 dòng món (menuItemId, quantity).
import com.grandhaven.dto.request.OrderItemLine;
// DTO ActiveStay: 1 kỳ lưu trú đang ở.
import com.grandhaven.dto.response.ActiveStay;
// DTO DayPlanResponse: dùng lại để biết phòng, ngày, kỳ lưu trú cho trang gọi thêm.
import com.grandhaven.dto.response.DayPlanResponse;
// DTO ExtraFbOrderResponse: đơn vừa tạo (mã EX-…, tổng tiền) để hiện lời nhắn.
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.exception.BusinessException;
// Interface ExtraFbService: nghiệp vụ gọi thêm món (BR-07 tính phí vào folio).
import com.grandhaven.service.ExtraFbService;
import com.grandhaven.service.MealOrderService;
// Lớp cài đặt ExtraFbServiceImpl.
import com.grandhaven.service.impl.ExtraFbServiceImpl;
import com.grandhaven.service.impl.MealOrderServiceImpl;
import com.grandhaven.util.FnbI18nUtil;
// KitchenCutoffUtil: giờ phục vụ từng bữa (dùng để chỉ cho gọi thêm bữa chưa tới giờ).
import com.grandhaven.util.KitchenCutoffUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * OrderAlacarteServlet — Khách gọi thêm món / đồ uống ngoài gói, cộng vào phòng (Figma 26).
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      BR-03 (chỉ Guest), BR-07
 * <p>Actor:   Guest
 *
 * <p>URL: {@code GET /fnb/alacarte?date=&serveWith=} → {@code views/fnb/alacarte-selection.jsp};
 * {@code POST /fnb/alacarte} ({@code date}, {@code serveWith}, {@code qty_<menuItemId>}) → redirect
 * {@code /fnb/meals/confirmation?date=}. Không có tham số giá, tổng tiền hay chế độ thanh toán.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// servlet nhận địa chỉ /fnb/alacarte
// LUỒNG GET /fnb/alacarte · 2 → 3: dòng 101 (GET: mở trang gọi thêm)
// LUỒNG POST /fnb/alacarte · 3 → 4: dòng 131 (POST: nhận form gọi thêm)
// BuocGoiThem-5 GoiThemMon-5 BannerGoiThem-5 → dòng 101 · GoiThemTinhTien-5 → dòng 131
// Dòng này: báo Tomcat servlet này nhận địa chỉ /fnb/alacarte (gọi thêm món)
@WebServlet("/fnb/alacarte")
public class OrderAlacarteServlet extends HttpServlet {

    // Đường dẫn JSP trang gọi thêm.
    private static final String VIEW = "/views/fnb/alacarte-selection.jsp";

    // Service bữa trong gói (dùng để lấy phòng, kỳ lưu trú, guestProfileId).
    private MealOrderService mealOrderService;
    // Service gọi thêm món.
    private ExtraFbService extraFbService;
    // Chính sách giờ phục vụ / giờ chốt.
    private KitchenCutoffUtil cutoff;

    /**
     * Tạo MealOrderService và ExtraFbService một lần cho Servlet, giờ phục vụ / giờ chốt đọc từ web.xml (ADR-M4-003).
     *
     * @throws IllegalStateException nếu giờ phục vụ trong web.xml sai định dạng HH:mm (KitchenCutoffUtil)
     */
    @Override
    // Tomcat gọi init() 1 lần.
    public void init() throws ServletException {
        // Đọc giờ phục vụ từ web.xml vào biến cutoff.
        cutoff = FnbGuard.cutoffFrom(getServletContext());   // đọc cấu hình giờ chốt
        // Tạo MealOrderServiceImpl với cutoff.
        mealOrderService = new MealOrderServiceImpl(cutoff);
        // Tạo ExtraFbServiceImpl với cùng cutoff.
        extraFbService = new ExtraFbServiceImpl(cutoff);
    }

    @Override
    // GET: mở trang gọi thêm
    // LUỒNG GET /fnb/alacarte · 3 → 4: dòng 104 (kiểm tra đăng nhập khách)
// BuocGoiThem-6 GoiThemMon-6 BannerGoiThem-6 → dòng 115
// Hàm doGet: mở trang gọi thêm món
    // [DB] Hàm này (qua Service) đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member
    //   (M2), health_profile (M1), residence_declaration (M2), daily_meal_order, menu_item (M1 Admin), meal_order_item,
    //   extra_fb_order, extra_fb_order_item
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM health_profile; SELECT TOP 20 *
    //   FROM residence_declaration; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM menu_item; SELECT TOP
    //   20 * FROM meal_order_item; SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // LUỒNG GET /fnb/alacarte · 4 → 5: dòng 115 (dựng trang gọi thêm)
        Integer accountId = FnbGuard.requireRole(request, response, RoleName.GUEST);   // kiểm tra đăng nhập khách
        // Không qua →
        if (accountId == null) {
            // dừng.
            return;
        }
        // Chuyển lời nhắn flash từ session sang request.
        FnbGuard.moveFlash(request);   // chuyển lời nhắn sang trang
        // LUỒNG GET /fnb/alacarte · 5 → 6: dòng 195 (chuẩn bị dữ liệu rồi hiện alacarte-selection.jsp)
// BuocGoiThem-7 GoiThemMon-7 BannerGoiThem-7 → dòng 215
// Dòng này: gọi hàm render để chuẩn bị dữ liệu trang gọi thêm
        render(request, response, accountId, FnbGuard.parseDate(request.getParameter("date")),   // dựng trang gọi thêm
                parseMeal(request.getParameter("serveWith")));   // bữa phục vụ cùng (?serveWith=)
    }

    @Override
    // POST: nhận form gọi thêm
    // LUỒNG POST /fnb/alacarte · 4 → 5: dòng 136 (kiểm tra đăng nhập khách)
// GoiThemTinhTien-6 → dòng 171
// Hàm doPost: nhận form gọi thêm, lưu đơn, thành công thì sang trang xác nhận
    // [DB] Hàm này (qua Service) đọc: menu_item (M1 Admin), folio (M5), room_booking (M2), booking (M2),
    //   retreat_package (M2), room_booking_member (M2) · ghi: extra_fb_order, extra_fb_order_item, folio_line_item
    //   (M5), audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP
    //   20 * FROM folio_line_item; SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM
    //   folio; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM retreat_package;
    //   SELECT TOP 20 * FROM room_booking_member;
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đọc form theo UTF-8.
        request.setCharacterEncoding("UTF-8");   // đọc form tiếng Việt không lỗi
        // LUỒNG POST /fnb/alacarte · 5 → 6: dòng 143 (chống form giả mạo)
        Integer accountId = FnbGuard.requireRole(request, response, RoleName.GUEST);   // kiểm tra đăng nhập khách
        // Không qua →
        if (accountId == null) {
            // dừng.
            return;
        }
        // LUỒNG POST /fnb/alacarte · 6 → 7: dòng 149 (ngày giao món)
        if (!FnbGuard.validCsrf(request)) {   // chống form giả mạo
            // Sai → 403.
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token");   // sai mã → lỗi 403
            return;
        }
        // LUỒNG POST /fnb/alacarte · 7 → 8: dòng 155 (duyệt mọi ô của form)
        LocalDate date = FnbGuard.parseDate(request.getParameter("date"));   // ngày giao món
        // serveWith = bữa phục vụ cùng (input "serveWith", vd DINNER).
        MealTime serveWith = parseMeal(request.getParameter("serveWith"));   // bữa phục vụ cùng
        // items: các dòng món đọc từ form.
        List<OrderItemLine> items = new ArrayList<>();
        // LUỒNG POST /fnb/alacarte · 8 → 9: dòng 165 (đổi accountId → guestProfileId)
        for (Map.Entry<String, String[]> param : request.getParameterMap().entrySet()) {   // duyệt mọi ô của form
            // Tham số tên "qty_<menuItemId>" là ô số lượng →
            if (param.getKey().startsWith("qty_")) {
                // thêm dòng (menuItemId = phần sau "qty_", quantity = giá trị ô).
                items.add(new OrderItemLine(FnbGuard.parseQuantity(param.getKey().substring(4)),   // thêm món (mã, số lượng)
                        FnbGuard.parseQuantity(param.getValue()[0])));
            }
        }
        try {
            // LUỒNG POST /fnb/alacarte · 9 → 10: dòng 167 (chọn villa tính tiền)
            int guestProfileId = FnbGuard.guestProfileId(request, mealOrderService, accountId); // đổi accountId → guestProfileId
            // LUỒNG POST /fnb/alacarte · 10 → 11: dòng 171 (lưu đơn gọi thêm)
            Integer stayId = FnbGuard.selectedStay(request, mealOrderService.listStays(guestProfileId));   // chọn villa tính tiền
            // LUỒNG POST /fnb/alacarte · 11 → 12: dòng 180 (sang trang xác nhận); lỗi → dòng 182
// GoiThemTinhTien-7 → ExtraFbServiceImpl.java dòng 196
// Dòng này: gọi Service lưu đơn gọi thêm và tính tiền vào hoá đơn villa
            ExtraFbOrderResponse order = extraFbService.placeOrder(guestProfileId, stayId, accountId,   // lưu đơn gọi thêm
                    new ExtraFbOrderRequest(date, serveWith, items));
            // Lời nhắn "đã thêm đơn EX-… tổng …" vào session.
            FnbGuard.flash(request, FnbGuard.FLASH_MESSAGE, FnbI18nUtil.text(FnbGuard.lang(request), "flash.extrasAdded",
                    order.getOrderCode(), order.getTotalLabel()));
            // LUỒNG POST /fnb/alacarte · 12 → hết: trình duyệt gửi GET /fnb/meals/confirmation (LUỒNG GET /fnb/meals
            //   · 2)
// GoiThemTinhTien-10 → PreselectMealServlet.java dòng 108
// Dòng này: lưu xong thì bảo trình duyệt mở trang xác nhận (Post/Redirect/Get)
            response.sendRedirect(request.getContextPath() + "/fnb/meals/confirmation?date=" + date);   // sang trang xác nhận
        // Lỗi nghiệp vụ →
        } catch (BusinessException e) {
            // đặt câu lỗi + mã vào FLASH_ERROR,
            request.setAttribute(FnbGuard.FLASH_ERROR,   // gửi câu lỗi sang JSP
                    FnbI18nUtil.error(FnbGuard.lang(request), e.getErrorCode(), e.getMessage()) + " (" + e.getErrorCode() + ")");
            // trả HTTP status của lỗi,
            response.setStatus(e.getHttpStatusCode());   // trả mã lỗi HTTP
            // hiện lại trang gọi thêm.
            render(request, response, accountId, date, serveWith);
        }
    }

    // chuẩn bị dữ liệu rồi hiện alacarte-selection.jsp
    // LUỒNG GET /fnb/alacarte · 6 → 7: dòng 201 (các villa khách đang ở)
    private void render(HttpServletRequest request, HttpServletResponse response, int accountId, LocalDate date,
                        MealTime serveWith) throws ServletException, IOException {
        try {
            // Đổi accountId → guestProfileId.
            int guestProfileId = FnbGuard.guestProfileId(request, mealOrderService, accountId); // đổi accountId → guestProfileId
            // LUỒNG GET /fnb/alacarte · 7 → 8: dòng 203 (villa đang xem)
            List<ActiveStay> stays = mealOrderService.listStays(guestProfileId);   // các villa khách đang ở
            // LUỒNG GET /fnb/alacarte · 8 → 9: dòng 215 (lấy dữ liệu ngày)
            Integer stayId = FnbGuard.selectedStay(request, stays);   // villa đang xem
            // Nhiều phòng mà chưa chọn →
            if (stays.size() > 1 && stayId == null) {
                // chuyển sang trang Chọn phòng.
                response.sendRedirect(FnbGuard.staysUrl(request, "alacarte", date));   // nhiều villa → trang chọn villa
                return;
            }
            // Số phòng cho JSP.
            request.setAttribute("fnbStayCount", stays.size());   // JSP biết có mấy villa
            // LUỒNG GET /fnb/alacarte · 9 → 10: dòng 245 (thực đơn gọi thêm)
// BuocGoiThem-8 GoiThemMon-8 BannerGoiThem-8 → MealOrderServiceImpl.java dòng 251
// Dòng này: lấy dữ liệu ngày (villa, giờ phục vụ) cho trang gọi thêm
            DayPlanResponse plan = mealOrderService.getDayPlan(guestProfileId, stayId, date, null);   // lấy dữ liệu ngày
            // Gọi thêm: chỉ từ hôm nay tới ngày cuối của kỳ lưu trú, và chỉ những bữa chưa tới giờ phục vụ
            // acDates = các ngày còn gọi thêm được → chuỗi bữa còn kịp (vd {"2026-11-10":"DINNER"}).
            Map<String, String> acDates = availableDates(plan.getStay(), LocalDateTime.now());
            // Ngày đang xem không còn bữa nào gọi được →
            if (!acDates.isEmpty() && !acDates.containsKey(plan.getIsoDate())) {
                // Ngày đang xem đã qua (hoặc hết bữa trong ngày) → chuyển sang ngày gần nhất còn gọi thêm được
                // lấy lại plan cho ngày gần nhất còn gọi được.
                // → Đi tới MealOrderServiceImpl.getDayPlan(): dựng thực đơn 3 bữa của ngày (giờ chốt, gói ăn, lọc món
                //   an toàn).
                plan = mealOrderService.getDayPlan(guestProfileId, stayId,   // lấy lại theo ngày hợp lệ
                        LocalDate.parse(acDates.keySet().iterator().next()), null);
            }
            // acMeals = các bữa còn gọi được của ngày đang xem (vd "LUNCH,DINNER").
            String acMeals = acDates.getOrDefault(plan.getIsoDate(), "");
            // Chưa chọn bữa hoặc bữa đã chọn không còn kịp →
            if (serveWith == null || !acMeals.contains(serveWith.name())) {
                // Mặc định: bữa gần nhất còn phục vụ được trong ngày đã chọn
                // chọn bữa đầu tiên còn kịp (hoặc null nếu hết).
                serveWith = acMeals.isEmpty() ? null : MealTime.valueOf(acMeals.split(",")[0]);
            }
            // Đặt plan cho JSP.
            request.setAttribute("plan", plan);   // gửi dữ liệu sang JSP
            // Đặt danh sách ngày gọi được cho JSP (thanh chọn ngày).
            request.setAttribute("acDates", acDates);   // các ngày còn đặt được
            // Đặt các bữa gọi được của ngày cho JSP.
            request.setAttribute("acMeals", acMeals);   // các bữa còn mở
            // LUỒNG GET /fnb/alacarte · 10 → 11: dòng 266 (hiện trang gọi thêm)
// BuocGoiThem-10 GoiThemMon-10 BannerGoiThem-10 → ExtraFbServiceImpl.java dòng 139
// Dòng này: lấy thực đơn gọi thêm rồi gửi sang JSP tên menu
            request.setAttribute("menu", extraFbService.getAlacarteMenu(guestProfileId, stayId));   // thực đơn gọi thêm
        // Lỗi (không có phòng…) →
        } catch (BusinessException e) {
            // đặt câu lỗi vào "blockingError".
            request.setAttribute("blockingError", FnbI18nUtil.error(FnbGuard.lang(request), e.getErrorCode(), e.getMessage()));
        }
        // Đặt bữa đang chọn (chuỗi) cho JSP.
        request.setAttribute("serveWith", serveWith == null ? "" : serveWith.name());   // bữa đang chọn
        // JSP tự ghi tên bữa + giờ theo EN/VI (gh:meal, gh:time)
        // serveOptions: map tên bữa → giờ phục vụ để JSP hiện nút chọn bữa.
        Map<String, LocalTime> serveOptions = new LinkedHashMap<>();
        // Duyệt 3 bữa,
        for (MealTime mealTime : MealTime.values()) {
            // thêm (tên bữa, giờ phục vụ) vào map.
            serveOptions.put(mealTime.name(), cutoff.serveTime(mealTime));
        }
        // Đặt serveOptions cho JSP.
        request.setAttribute("serveOptions", serveOptions);   // danh sách bữa để chọn
        // LUỒNG GET /fnb/alacarte · 11 → hết: hiện alacarte-selection.jsp
// BuocGoiThem-12 GoiThemMon-12 BannerGoiThem-12 → alacarte-selection.jsp
// Dòng này: chuyển sang alacarte-selection.jsp để hiện trang gọi thêm
        request.getRequestDispatcher(VIEW).forward(request, response);   // hiện trang gọi thêm
    }

    /**
     * Các ngày còn gọi thêm được: từ hôm nay (không sớm hơn ngày check-in) tới ngày cuối kỳ lưu trú,
     * mỗi ngày kèm danh sách bữa chưa tới giờ phục vụ. Ngày không còn bữa nào thì bỏ.
     * Server vẫn chặn lại trong ExtraFbServiceImpl.placeOrder (M4-002 nếu giờ phục vụ đã qua, M4-003 nếu ngoài kỳ).
     *
     * @param stay kỳ lưu trú đang xem
     * @param now  thời điểm hiện tại
     * @return ngày ISO → "BREAKFAST,LUNCH,DINNER" (theo thứ tự giờ phục vụ), giữ thứ tự ngày tăng dần
     */
    // Tính các ngày (từ hôm nay tới ngày cuối kỳ ở) còn bữa chưa tới giờ phục vụ.
    private Map<String, String> availableDates(ActiveStay stay, LocalDateTime now) {
        // result: ngày (yyyy-MM-dd) → chuỗi bữa còn kịp.
        Map<String, String> result = new LinkedHashMap<>();
        // day = ngày bắt đầu: ngày check-in nếu chưa tới, ngược lại hôm nay.
        LocalDate day = stay.getCheckInDate().isAfter(now.toLocalDate()) ? stay.getCheckInDate() : now.toLocalDate();
        // Lặp từng ngày tới ngày có bữa cuối cùng của kỳ ở.
        for (; !day.isAfter(stay.getLastMealDate()); day = day.plusDays(1)) {
            // meals: chuỗi các bữa còn kịp trong ngày day.
            StringBuilder meals = new StringBuilder();
            // Duyệt 3 bữa,
            for (MealTime mealTime : MealTime.values()) {
                // giờ phục vụ của bữa còn ở sau thời điểm now →
                if (day.atTime(cutoff.serveTime(mealTime)).isAfter(now)) {
                    // nối tên bữa vào chuỗi (phân cách bằng dấu phẩy).
                    meals.append(meals.length() == 0 ? "" : ",").append(mealTime.name());
                }
            }
            // Ngày có ít nhất 1 bữa →
            if (meals.length() > 0) {
                // đưa vào result.
                result.put(day.toString(), meals.toString());
            }
        }
        // Trả map ngày → bữa.
        return result;
    }

    // Đổi chuỗi tham số thành MealTime; sai hoặc thiếu → null.
    private static MealTime parseMeal(String value) {
        // Thiếu →
        if (value == null) {
            // null.
            return null;
        }
        try {
            // Đổi chuỗi "DINNER" → MealTime.DINNER.
            return MealTime.valueOf(value);
        // Chuỗi lạ →
        } catch (IllegalArgumentException e) {
            // null.
            return null;
        }
    }
}
