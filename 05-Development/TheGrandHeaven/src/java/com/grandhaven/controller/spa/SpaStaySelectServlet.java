package com.grandhaven.controller.spa;

import com.grandhaven.dto.response.SpaStayChoice;
import com.grandhaven.spa.support.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * SpaStaySelectServlet — màn "Chọn phòng để đặt spa" khi một tài khoản có từ hai phòng Checked-In trở lên.
 *
 * <p>Mỗi thẻ là một phòng ({@code room_booking}) kèm gói, villa, mã booking, kỳ lưu trú, số khách, số buổi trong gói
 * còn lại của riêng phòng đó và các liệu trình còn đặt được, để khách so sánh và không nhầm phòng. Chọn một thẻ thì mọi
 * bước sau (xem liệu trình, chọn giờ, đặt, đổi, huỷ) đều chạy trên phòng đó qua tham số {@code stay}; dữ liệu của các
 * phòng độc lập, không chồng chéo (ADR-M3-007).
 *
 * <p>Chỉ có một phòng → chuyển thẳng tới đích, không hiện màn này. Không có phòng → về trang đặt lịch (trang đó hiện
 * lý do M3-002). Nơi quay lại sau khi chọn lấy từ tham số {@code to} theo danh sách cố định (không nhận URL tuỳ ý).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      BR-03
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaStaySelectServlet] → SpaSessionService.listStays() → RoomBookingDao.findActiveStaysForGuest()
 *           → DB (room_booking, booking, room_booking_member, spa_session) → spa-stays.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] S4 chọn phòng: chỉ hiện khi tài khoản ở từ 2 phòng trở lên (M3-019). Tham số "to" nhớ trang định đến.
@WebServlet("/spa/stays")
public class SpaStaySelectServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: màn chọn phòng chỉ xuất hiện khi CẦN: lấy các phòng Checked-In của tài khoản; 1 phòng thì redirect thẳng tới trang đích
    // kèm stay=<id>; từ 2 phòng thì hiện danh sách; không có phòng thì về trang đặt lịch để hiện M3-002.
    // Tham số "to" nhớ khách định đi đâu (danh sách, chi tiết, Book now) để chọn xong quay về đúng chỗ.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        String ctx = req.getContextPath();
        String to = req.getParameter("to");
        Integer id = SpaServletSupport.intParam(req, "id");
        // [GIẢI THÍCH] targetPath: đổi tham số "to" (services / detail / start / schedule) thành URL đích sau khi chọn phòng.
        String target = targetPath(to, id);
        try {
            // [GIẢI THÍCH] Lấy các phòng Checked-In của tài khoản. Không có phòng nào -> Service ném M3-002 (xuống catch).
            List<SpaStayChoice> stays = components.guest().listStays(SpaServletSupport.guestProfileId(req));
            // [GIẢI THÍCH] Chỉ 1 phòng -> không cần chọn: redirect thẳng tới trang đích kèm stay=<id phòng>.
            if (stays.size() == 1) {
                // Một phòng: không cần chọn — đi thẳng tới đích trên phòng đó
                resp.sendRedirect(ctx + target + separator(target) + "stay=" + stays.get(0).getRoomBookingId());
                return;
            }
            SpaServletSupport.consumeFlash(req);
            req.setAttribute("stays", stays);
            req.setAttribute("stayTarget", target);
            req.setAttribute("stayTargetSep", separator(target));
            // [GIẢI THÍCH] Từ 2 phòng trở lên: hiện trang chọn; mỗi thẻ phòng là link GET tới đích kèm stay=<id>.
            req.getRequestDispatcher("/views/spa/spa-stays.jsp").forward(req, resp);
        } catch (BusinessException e) {
            // Không có phòng Checked-In (M3-002) hoặc lỗi dữ liệu: trang đặt lịch hiện đúng lý do
            SpaServletSupport.flashError(req, e.getCode());
            resp.sendRedirect(ctx + "/spa/schedule");
        }
    }

    /**
     * Đích sau khi chọn phòng — chỉ nhận các giá trị cố định, mã dịch vụ ép về số nguyên (không nhận URL từ request,
     * tránh open redirect).
     *
     * @param to {@code services}, {@code detail}, {@code start}; khác / thiếu → trang đặt lịch
     * @param id mã dịch vụ khi {@code detail} / {@code start}
     * @return đường dẫn không kèm context path
     */
    static String targetPath(String to, Integer id) {
        if ("services".equals(to)) {
            return "/spa-services";
        }
        if ("detail".equals(to) && id != null && id > 0) {
            return "/spa-services/detail?id=" + id;
        }
        if ("start".equals(to) && id != null && id > 0) {
            return "/spa/schedule/start?spaServiceId=" + id;
        }
        return "/spa/schedule";
    }

    /** Ký tự nối tham số {@code stay} vào đường dẫn đích. */
    static String separator(String path) {
        return path.indexOf('?') >= 0 ? "&" : "?";
    }
}
