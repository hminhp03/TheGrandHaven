package com.grandhaven.controller.fnb;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.response.ActiveStay;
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
import java.time.LocalDate;
import java.util.List;

/**
 * StaySelectServlet — Màn "Chọn phòng để đặt món" khi một tài khoản đang ở từ hai villa trở lên.
 *
 * <p>Module 2 tạo mỗi villa là một booking riêng với gói riêng, và khách còn có thể là thành viên villa của người
 * khác, nên một tài khoản có thể có nhiều phòng Checked-In cùng lúc. Mỗi thẻ ghi villa, gói, các bữa trong gói,
 * kỳ lưu trú và số khách. Chọn một thẻ → {@code /fnb/meals?stay=} (hoặc {@code /fnb/alacarte?stay=}); từ đó mọi
 * trang M4 chạy trên phòng đó (FnbGuard.selectedStay). Chỉ một phòng → chuyển thẳng, không hiện màn này.
 *
 * <p>Layer:   Controller
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      BR-03 (chỉ Guest; chỉ phòng của chính khách)
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [StaySelectServlet] → MealOrderService.listStays()
 *           → RoomBookingDao.findActiveStayDetailsForGuest() → DB (room_booking, booking, retreat_package,
 *             room_booking_member) → views/fnb/stay-selection.jsp
 * </pre>
 *
 * <p>Nơi quay lại lấy từ {@code ?to=} theo danh sách cố định ({@code meals} | {@code alacarte}), không nhận URL tuỳ ý.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Servlet của URL /fnb/stays — trang Chọn phòng khi khách ở nhiều villa cùng lúc.
// DoiBietThu-2 → dòng 76
// Dòng này: báo Tomcat servlet này nhận địa chỉ /fnb/stays (chọn villa)
@WebServlet("/fnb/stays")
public class StaySelectServlet extends HttpServlet {

    // Đường dẫn JSP trang chọn phòng.
    private static final String VIEW = "/views/fnb/stay-selection.jsp";

    // Service bữa ăn (để lấy danh sách phòng).
    private MealOrderService mealOrderService;

    /**
     * Tạo MealOrderService một lần cho Servlet, giờ phục vụ / giờ chốt đọc từ web.xml (ADR-M4-003).
     *
     * @throws ServletException không ném; giữ chữ ký của HttpServlet
     */
    @Override
    // Tomcat gọi 1 lần: tạo Service với giờ chốt đọc từ web.xml.
    public void init() throws ServletException {
        // Gán vào biến thành viên mealOrderService.
        mealOrderService = new MealOrderServiceImpl(FnbGuard.cutoffFrom(getServletContext()));   // tạo Service khi khởi động
    }

    @Override
    // GET: hiện danh sách phòng để chọn.
// DoiBietThu-3 → dòng 99
// Hàm doGet: mở trang chọn villa; chỉ có một villa thì đi thẳng tới trang đặt món
    // [DB] Hàm này (qua Service) đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member
    //   (M2), guest_profile (M1)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM guest_profile;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // BR-03: chỉ khách đã đăng nhập
        // Kiểm tra đăng nhập + vai trò GUEST, lấy accountId.
        Integer accountId = FnbGuard.requireRole(request, response, RoleName.GUEST);   // kiểm tra đăng nhập khách
        // Không qua →
        if (accountId == null) {
            // dừng.
            return;
        }
        // to = trang đích sau khi chọn phòng: "alacarte" hoặc "meals" (tham số ?to=).
        String to = "alacarte".equals(request.getParameter("to")) ? "alacarte" : "meals";   // đi tiếp: đặt món hay gọi thêm
        // date = ngày đang xem (?date=) để giữ khi quay lại.
        LocalDate date = FnbGuard.parseDate(request.getParameter("date"));   // ngày đang xem
        // target = URL trang đích, vd /TheGrandHaven/fnb/meals?date=2026-11-10.
        String target = request.getContextPath() + "/fnb/" + to + (date == null ? "" : "?date=" + date);
        try {
            // Đổi accountId → guestProfileId.
            int guestProfileId = FnbGuard.guestProfileId(request, mealOrderService, accountId); // đổi accountId → guestProfileId
            // stays = các phòng Checked-In của khách.
            // → Đi tới MealOrderServiceImpl.listStays(): lấy danh sách villa khách đang ở (Checked-In).
// DoiBietThu-4 → MealOrderServiceImpl.java dòng 929
// Dòng này: lấy danh sách villa khách đang ở
            List<ActiveStay> stays = mealOrderService.listStays(guestProfileId);   // các villa khách đang ở
            // 0 hoặc 1 phòng →
            if (stays.size() <= 1) {
                // Không có hoặc chỉ một phòng: không cần chọn — trang đích tự xử lý (hoặc báo M4-003)
                // không cần chọn, chuyển thẳng sang trang đích.
                response.sendRedirect(target);   // chỉ 1 villa → đi thẳng
                // Dừng.
                return;
            }
            // Đặt danh sách phòng cho JSP.
            request.setAttribute("stays", stays);   // danh sách villa cho JSP
            // Đặt phòng đã chọn lần trước (lưu trong session FnbGuard.STAY_SESSION) để đánh dấu.
            request.setAttribute("selectedStayId", request.getSession().getAttribute(FnbGuard.STAY_SESSION));   // villa đã chọn
            // Đặt trang đích cho JSP (nút chọn sẽ dẫn tới đó).
            request.setAttribute("stayTarget", to);   // trang sẽ mở tiếp
            // Đặt ngày đang xem cho JSP (chuỗi rỗng nếu không có).
            request.setAttribute("stayDate", date == null ? "" : date.toString());   // ngày giữ lại
        // Lỗi nghiệp vụ (không có hồ sơ khách…) →
        } catch (BusinessException e) {
            // đặt câu lỗi vào "blockingError".
            request.setAttribute("blockingError", FnbI18nUtil.error(FnbGuard.lang(request), e.getErrorCode(), e.getMessage()));
        }
        // Chuyển sang JSP chọn phòng.
        // → Đi tới JSP /views/fnb/stay-selection.jsp: JSP đọc các request attribute vừa đặt ở trên để hiển thị.
// DoiBietThu-6 → stay-selection.jsp
// Dòng này: chuyển sang stay-selection.jsp để hiện trang chọn villa
        request.getRequestDispatcher(VIEW).forward(request, response);   // hiện trang chọn villa
    }
}
