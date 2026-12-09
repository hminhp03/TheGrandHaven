package com.grandhaven.controller.spa;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.dto.request.GuestSlotRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.response.DateOptionDto;
import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaFormat;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ScheduleSpaSessionServlet — UC11: khách đặt buổi spa: Spa Booking → Time Slot Selection → Spa Booking
 * Confirmation (Screen Flow).
 *
 * <p>Đổi lịch (AF11-2) dùng lại màn hình chọn giờ với {@code excludeSessionId}. Mở rộng UC11: buổi trả phí đặt được
 * bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (M3-018).
 *
 * <p>KHÔNG đọc {@code guestProfileId}, giá từ request — Service tự lấy (ADR-M3-006, -007). Tham số {@code stay} (phòng
 * khách chọn ở màn chọn phòng) chỉ là LỰA CHỌN: Service kiểm tra khách là người đặt hoặc thành viên của phòng. Tài khoản
 * có nhiều phòng mà thiếu {@code stay} (M3-019) → chuyển sang màn chọn phòng.
 *
 * <p>Phòng có từ hai người trở lên: trước khi chọn giờ khách phải chọn ai sẽ dùng liệu trình
 * ({@link SpaMemberSelectServlet}); tham số {@code member} đi theo trang chọn giờ và form đặt, và cũng chỉ là LỰA
 * CHỌN — Service kiểm tra người đó thuộc đúng phòng (M3-014). Đổi giờ giữ nguyên người dùng liệu trình của buổi.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (+ mở rộng buổi trả phí, AF11-2), UC12
 * <p>BR:      BR-01, BR-07
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [ScheduleSpaSessionServlet] → SpaSessionService.getBookingPage() / findSlots() → SpaAvailabilityService
 *           → SpaSessionService.bookIncludedSession() / bookPaidSession() → SpaBookingEngine
 *           → SpaSessionDao.insert() + FolioLineItemDao.insertCharge() → DB (spa_session, folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Servlet chính của màn đặt lịch phía khách: một servlet nhận 5 URL.
// GET  /spa/schedule        -> showBookingPage()  -> forward spa-booking.jsp (S5)
// GET  /spa/schedule/start  -> startFromService() -> redirect sang /slots (nút "Book now", S3)
// GET  /spa/schedule/slots  -> showSlots()        -> forward spa-time-slot.jsp (S6)
// POST /spa/schedule, /paid -> doPost()           -> đặt buổi rồi redirect /itinerary (PRG)
// Mọi URL /spa/* đi qua SpaAccessFilter trước (đăng nhập, vai trò, CSRF).
@WebServlet(urlPatterns = {"/spa/schedule", "/spa/schedule/start", "/spa/schedule/slots", "/spa/schedule/paid",
    "/spa/schedule/confirmation"})
public class ScheduleSpaSessionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int DATE_STRIP_DAYS = 7;

    // [GIẢI THÍCH] Tomcat tự gọi doGet khi request là GET (bấm link, đổi ngày...). GET chỉ để XEM, không ghi DB.
    // [GIẢI THÍCH] NÓI GỌN: mọi nút "xem" của luồng đặt lịch (link, ô ngày, "See times") đều là GET vào servlet này.
    // doGet không tự xử lý gì, chỉ nhìn URL rồi giao cho đúng hàm: /start -> chọn chế độ rồi redirect, /slots -> trang chọn giờ,
    // /confirmation -> trang xác nhận, /spa/schedule -> trang tổng. Các hàm này chỉ ĐỌC dữ liệu nên an toàn khi F5.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // UC11: mỗi URL là một màn hình của Screen Flow đặt lịch
        // [GIẢI THÍCH] getServletPath() cho biết đang gọi URL nào -> rẽ nhánh: một servlet, nhiều màn hình.
        switch (req.getServletPath()) {
            // [GIẢI THÍCH] "/start": bấm "Book now" ở trang chi tiết liệu trình -> không vẽ trang, chỉ quyết định rồi redirect.
            case "/spa/schedule/start":
                startFromService(req, resp);
                break;
            // [GIẢI THÍCH] "/slots": trang chọn giờ. Tham số errorCode = null vì đây là lần mở bình thường (không có lỗi).
            case "/spa/schedule/slots":
                showSlots(req, resp, null);
                break;
            // [GIẢI THÍCH] "/confirmation": trang xác nhận sau khi đặt (xem lại buổi vừa đặt + hạn đổi / huỷ).
            case "/spa/schedule/confirmation":
                showConfirmation(req, resp);
                break;
            // [GIẢI THÍCH] "/spa/schedule": trang tổng "Book a treatment" (hạn mức gói, dịch vụ, buổi sắp tới).
            case "/spa/schedule":
                showBookingPage(req, resp);
                break;
            default:
                // [GIẢI THÍCH] URL không thuộc 4 trường hợp trên -> trả lỗi 405 (Method Not Allowed).
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // [GIẢI THÍCH] Nút "Confirm booking" (form method="post") vào đây. Dùng POST vì TẠO dữ liệu mới; form có _csrf.
    // Luồng: đọc tham số -> gọi Service đặt buổi (Service khoá + kiểm tra lại mọi luật trong 1 transaction)
    // -> thành công: flash thông báo + redirect /itinerary (PRG, F5 không đặt trùng)
    // -> lỗi: đọc mã M3-xxx để đưa khách về đúng trang (chọn phòng / chọn giờ / trang đặt lịch).
    // [GIẢI THÍCH] NÓI GỌN: đây là lúc thật sự TẠO buổi spa. Servlet chỉ đọc form và gọi Service; mọi luật (hạn mức gói, ca làm, trùng lịch,
    // 3 buổi/ngày) do Service kiểm lại trong MỘT transaction có khoá, vì giờ trên màn có thể đã bị người khác lấy mất.
    // Thành công -> flash + redirect /itinerary (PRG). Thất bại -> đọc mã M3-xxx: lỗi chọn người thì về trang chọn giờ,
    // lỗi không sửa được bằng đổi giờ thì về trang tổng, còn lại vẽ lại trang chọn giờ kèm thông báo và ghi chú cũ.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        // [GIẢI THÍCH] Chỉ 2 URL được POST: /spa/schedule (trong gói) và /spa/schedule/paid (trả phí). URL khác POST vào -> 405.
        if (!"/spa/schedule".equals(path) && !"/spa/schedule/paid".equals(path)) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        SpaComponents components = SpaComponents.get(getServletContext());
        int guestProfileId = SpaServletSupport.guestProfileId(req);
        // [GIẢI THÍCH] Lấy người đang đăng nhập TỪ SESSION (không tin id gửi từ form): guestProfileId = hồ sơ khách,
        // actorAccountId = tài khoản bấm nút (ghi vào DB là "ai đã đặt").
        int actorAccountId = SpaServletSupport.user(req).getAccountId();
        int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
        // [GIẢI THÍCH] Đọc các ô ẩn / ô chọn của form: dịch vụ (spaServiceId), therapist + giờ (nằm trong value của radio "slot"),
        // ghi chú, phòng đang ở (stay), người dùng liệu trình (member). requiredInt thiếu / sai số -> báo lỗi M3-001.
        int therapistId = SpaServletSupport.therapistParam(req);
        String notes = req.getParameter("notes");
        Integer stayId = SpaServletSupport.stayParam(req);
        Integer memberId = SpaServletSupport.memberParam(req);
        // Q14: liệu trình đôi — người thứ hai + therapist của người đó (bỏ qua với dịch vụ khác)
        Integer partnerId = SpaServletSupport.partnerParam(req);
        int partnerTherapistId = SpaServletSupport.partnerTherapistParam(req);
        try {
            SpaSessionResponse bookedSession;
            if ("/spa/schedule/paid".equals(path)) {
                // UC11 mở rộng: buổi trả phí — đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được
                // trong gói (M3-018); Service ghi phí vào folio của phòng (BR-07)
                // [GIẢI THÍCH] URL /paid -> buổi TRẢ PHÍ: Service ghi thêm 1 dòng phí vào folio của phòng (BR-07).
                // [GIẢI THÍCH] paymentMode = ROOM (ghi vào hoá đơn phòng) hoặc PAY_AT_USE (trả tại quầy) — khách chọn ở radio "Payment method".
                bookedSession = components.guest().bookPaidSession(guestProfileId, actorAccountId,
                        new PaidSpaBookingRequest(serviceId,
                                SpaServletSupport.startParam(req), therapistId, notes,
                                PaymentMode.parse(req.getParameter("paymentMode")), stayId, memberId, null,
                                partnerId, partnerTherapistId));
            } else {
                // UC11: buổi trong gói; Service khoá therapist + phòng cùng transaction (BR-01)
                // [GIẢI THÍCH] URL /spa/schedule -> buổi TRONG GÓI (miễn phí, trừ hạn mức gói). Servlet KHÔNG tự kiểm luật, Service kiểm.
                bookedSession = components.guest().bookIncludedSession(guestProfileId, actorAccountId,
                        new SpaBookingRequest(serviceId,
                                SpaServletSupport.startParam(req), therapistId, notes, stayId, memberId, null,
                                partnerId, partnerTherapistId));
            }
            // Đặt xong → về lịch trình của đúng gói; thông báo nêu giờ hẹn và hạn đổi / huỷ (giờ hẹn − 24 giờ, Q10)
            // [GIẢI THÍCH] Hạn đổi / huỷ = giờ bắt đầu - 24 giờ (changeMinHours = 24). Đưa vào thông báo để khách biết đến lúc nào còn đổi được.
            LocalDateTime changeDeadline = bookedSession.getStartTime().minusHours(components.policy().changeMinHours());
            // [GIẢI THÍCH] flash = cất thông báo vào session; trang sau lấy ra hiện MỘT lần rồi xoá (vì redirect làm mất request attribute).
            SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.booked", bookedSession.getServiceName(),
                    bookedSession.getDateLabel(), bookedSession.getRangeLabel(), SpaFormat.deadline(changeDeadline)));
            // [GIẢI THÍCH] PRG (Post/Redirect/Get): sau POST luôn redirect -> trình duyệt GET /itinerary; F5 chỉ tải lại lịch trình.
            resp.sendRedirect(req.getContextPath() + SpaServletSupport.itineraryPath(bookedSession.getRoomBookingId()));
        } catch (BusinessException e) {
            // [GIẢI THÍCH] Service ném BusinessException("M3-xxx") khi sai luật; servlet dựa vào mã để chọn trang quay về.
            String code = e.getCode();
            // Nhiều phòng mà chưa chọn phòng → màn chọn phòng
            // [GIẢI THÍCH] M3-019: tài khoản đang ở nhiều phòng mà chưa chọn phòng -> sang trang chọn phòng /spa/stays.
            if ("M3-019".equals(code)) {
                resp.sendRedirect(SpaServletSupport.stayChoiceUrl(req, "schedule", null));
                return;
            }
            // Người dùng liệu trình (M3-014) hoặc người đặt lịch (M3-020) không thuộc phòng → về trang chọn giờ, chọn
            // lại người ngay trên trang đó
            // [GIẢI THÍCH] M3-014 người dùng liệu trình không ở phòng / M3-020 người đặt không ở phòng / M3-026 liệu trình đôi thiếu người thứ hai
            // -> flashError rồi redirect lại trang chọn giờ để khách chọn lại người.
            if ("M3-014".equals(code) || "M3-020".equals(code) || "M3-026".equals(code)) {
                SpaServletSupport.flashError(req, code);
                resp.sendRedirect(SpaServletSupport.slotsUrl(req, stayId, serviceId,
                        "/spa/schedule/paid".equals(path) ? "PAID" : req.getParameter("mode")));
                return;
            }
            // UC11: lỗi không sửa được bằng cách chọn giờ khác → về trang đặt lịch (đúng phòng đang chọn)
            // [GIẢI THÍCH] M3-002 chưa check-in / M3-005 hết buổi trong gói / M3-018 dịch vụ còn trong gói mà bấm trả phí:
            // đổi giờ khác cũng không hết lỗi -> về trang đặt lịch tổng.
            if ("M3-002".equals(code) || "M3-005".equals(code) || "M3-018".equals(code)) {
                SpaServletSupport.flashError(req, code);
                resp.sendRedirect(req.getContextPath() + SpaServletSupport.bookingPath(stayId));
                return;
            }
            // M3-007 / M3-010 / M3-001…: quay lại màn hình chọn giờ, tải lại danh sách slot, giữ ghi chú
            // [GIẢI THÍCH] Còn lại (M3-007 slot vừa bị người khác đặt, M3-010 ngoài ca, M3-001...): KHÔNG redirect mà gọi thẳng showSlots()
            // để vẽ lại trang chọn giờ ngay trong request này, giữ ghi chú khách đã gõ và hiện lỗi (errorCode).
            req.setAttribute("notesValue", notes);
            showSlots(req, resp, code);
        }
    }

    // [GIẢI THÍCH] S5 "Book a treatment": GET /spa/schedule -> lấy dữ liệu gói của phòng -> forward spa-booking.jsp.
    // Chưa check-in -> hiện M3-002; ở nhiều phòng -> M3-019 -> redirect /spa/stays để chọn phòng.
    // [GIẢI THÍCH] NÓI GỌN: trang tổng hiển thị 3 thứ của ĐÚNG phòng đang ở: còn bao nhiêu buổi trong gói, danh sách liệu trình (trong gói / trả phí),
    // và các buổi sắp tới. Service tự tìm phòng Checked-In của khách; khách ở nhiều phòng mà chưa chọn -> sang /spa/stays (M3-019);
    // chưa check-in -> vẫn mở trang nhưng hiện lỗi M3-002 thay cho nội dung.
    private void showBookingPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        SpaServletSupport.consumeFlash(req);
        // [GIẢI THÍCH] consumeFlash ở dòng trên: lấy thông báo một-lần từ session ra request (nếu có) rồi xoá khỏi session.
        Integer cancelled = SpaServletSupport.intParam(req, "cancelled");
        if (cancelled != null) {
            req.setAttribute(SpaServletSupport.FLASH_SUCCESS, SpaI18n.t("flash.cancelled", cancelled));
        }
        Integer stayId = SpaServletSupport.stayParam(req);
        try {
            // UC11: trang Spa Booking — hạn mức gói của phòng, dịch vụ trả phí, buổi sắp tới của chính phòng đã chọn
            // [GIẢI THÍCH] setAttribute = gửi dữ liệu sang JSP; trong JSP đọc lại bằng ${page.xxx}.
            req.setAttribute("page", components.guest().getBookingPage(SpaServletSupport.guestProfileId(req), stayId));
        } catch (BusinessException e) {
            // Nhiều phòng mà chưa chọn (M3-019), hoặc phòng trong liên kết không còn hợp lệ → để khách chọn lại
            // [GIẢI THÍCH] Lỗi ở trang tổng: nhiều phòng chưa chọn, hoặc link trỏ tới phòng không còn hợp lệ -> cho chọn phòng lại.
            if ("M3-019".equals(e.getCode()) || (stayId != null && "M3-002".equals(e.getCode()))) {
                resp.sendRedirect(SpaServletSupport.stayChoiceUrl(req, "schedule", null));
                return;
            }
            req.setAttribute("pageError", SpaMessages.message(e.getCode()));
            // [GIẢI THÍCH] Lỗi khác (vd M3-002 chưa check-in): vẫn forward JSP, JSP thấy ${pageError} thì hiện hộp thông báo thay nội dung.
            req.setAttribute("pageErrorCode", e.getCode());
        }
        // [GIẢI THÍCH] forward = chuyển nội bộ sang JSP để vẽ trang; URL trên trình duyệt vẫn là /spa/schedule.
        req.getRequestDispatcher("/views/spa/spa-booking.jsp").forward(req, resp);
    }

    /**
     * Nút "Đặt lịch" ở trang chi tiết dịch vụ: đi thẳng tới trang chọn giờ của dịch vụ đó. Tự chọn chế độ —
     * dịch vụ còn đặt được trong gói → INCLUDED (miễn phí), còn lại → PAID (Q6, M3-018). Không có phòng đang lưu
     * trú, hết kỳ lưu trú hoặc dịch vụ ngừng bán → về trang đặt lịch (trang đó hiện lý do).
     */
    // [GIẢI THÍCH] Nút "Book now" (S3) là link GET /spa/schedule/start. Hàm này KHÔNG có JSP:
    // hỏi Service dịch vụ còn buổi trong gói không -> chọn INCLUDED (miễn phí) hay PAID -> redirect 302 sang /slots.
    // Vì vậy tab Network thấy 2 request: /start (302) rồi /slots (200).
    // [GIẢI THÍCH] NÓI GỌN: hàm "quyết định giùm khách" trước khi chọn giờ. Đọc trang tổng của phòng, tìm liệu trình khách vừa bấm:
    // không còn bán -> M3-006; hết kỳ lưu trú -> về trang tổng; còn buổi trong gói -> mode=INCLUDED, hết -> mode=PAID.
    // Không có JSP: chỉ redirect 302 sang /slots, nên khách không thể tự chọn "trả phí" cho dịch vụ đang được miễn phí.
    private void startFromService(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
        Integer stayId = SpaServletSupport.stayParam(req);
        String bookingUrl = req.getContextPath() + "/spa/schedule";
        try {
            // [GIẢI THÍCH] Bước 1: đọc dữ liệu trang đặt lịch của phòng (gói, hạn mức, danh sách dịch vụ). Chưa check-in -> ném M3-002.
            SpaBookingPageResponse page = components.guest().getBookingPage(SpaServletSupport.guestProfileId(req),
                    stayId);
            // Từ đây mọi bước chạy trên đúng phòng của trang vừa đọc
            String stayQuery = "stay=" + page.getRoomBookingId();
            PaidServiceDto selectedService = null;
            // [GIẢI THÍCH] Bước 2: tìm dịch vụ khách vừa bấm trong danh sách dịch vụ đang bán. Không thấy (ngừng bán) -> M3-006.
            for (PaidServiceDto candidate : page.getPaidServices()) {
                if (candidate.getSpaServiceId() == serviceId) {
                    selectedService = candidate;
                }
            }
            if (selectedService == null) {
                SpaServletSupport.flashError(req, "M3-006");
                resp.sendRedirect(bookingUrl + "?" + stayQuery);
                return;
            }
            // [GIẢI THÍCH] Bước 3: kỳ lưu trú đã hết ngày đặt được -> về trang tổng (trang đó tự hiện lý do).
            if (!page.isStayOpen()) {
                resp.sendRedirect(bookingUrl + "?" + stayQuery);
                return;
            }
            // UC11: còn đặt được trong gói → INCLUDED; ngược lại → PAID (buổi trả phí mở suốt kỳ lưu trú)
            // [GIẢI THÍCH] Server tự quyết định trong gói hay trả phí, người dùng không chọn được (Q6, M3-018).
            String mode = selectedService.isIncludedAvailable()
                    ? SpaBookingMode.INCLUDED.name() : SpaBookingMode.PAID.name();
            // [GIẢI THÍCH] Bước 4: redirect 302 sang /spa/schedule/slots?spaServiceId=..&mode=INCLUDED|PAID&stay=.. -> trình duyệt tự gọi GET.
            resp.sendRedirect(bookingUrl + "/slots?spaServiceId=" + serviceId + "&mode=" + mode + "&" + stayQuery);
        } catch (BusinessException e) {
            if ("M3-019".equals(e.getCode())) {
                // Nhiều phòng mà chưa chọn: chọn phòng xong quay lại đúng nút "Đặt lịch" của dịch vụ này
                resp.sendRedirect(SpaServletSupport.stayChoiceUrl(req, "start", serviceId));
                return;
            }
            SpaServletSupport.flashError(req, e.getCode());
            resp.sendRedirect(bookingUrl + (stayId == null ? "" : "?stay=" + stayId));
        }
    }

    // [GIẢI THÍCH] S6 "See times" / bấm ô ngày / chọn người: đều là GET /spa/schedule/slots với tham số khác nhau.
    // Gọi Service: thông tin phòng, người trong phòng, tìm cặp therapist + phòng trống, số buổi còn đặt được trong ngày
    // -> forward spa-time-slot.jsp. Chỉ ĐỌC, chưa giữ chỗ: giờ hiện ra là gợi ý, lúc Confirm server mới kiểm tra lại.
    // Có excludeSessionId -> đang ĐỔI GIỜ (nút Reschedule ở Itinerary): bỏ qua chính buổi đó khi tìm giờ.
    // [GIẢI THÍCH] NÓI GỌN: dựng trang chọn giờ cho MỘT dịch vụ, MỘT ngày, MỘT người dùng. Thứ tự: đọc tham số URL -> lấy trang tổng của phòng
    // (biết kỳ lưu trú, ai ở phòng) -> chọn người dùng liệu trình -> tạo dải 7 ngày -> findSlots tìm cặp therapist + phòng trống
    // -> tính số buổi còn đặt được trong ngày -> tô màu từng ô ngày -> forward JSP. Chỉ đọc, chưa giữ chỗ.
    // Có excludeSessionId thì đây là ĐỔI GIỜ: bỏ qua chính buổi cũ khi tìm giờ, và form sẽ gửi tới /reschedule.
    private void showSlots(HttpServletRequest req, HttpServletResponse resp, String errorCode)
            throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        int guestProfileId = SpaServletSupport.guestProfileId(req);
        int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
        // [GIẢI THÍCH] Đọc tham số trên URL (GET): dịch vụ, chế độ (mode), ngày (date), người dùng (member), buổi đang đổi (excludeSessionId).
        Integer excludeSessionId = SpaServletSupport.intParam(req, "excludeSessionId");
        Integer preferredTherapistId = SpaServletSupport.intParam(req, "preferredTherapistId");
        // [GIẢI THÍCH] mode trên URL chỉ để hiển thị; lúc Confirm, Service kiểm lại (bấm trả phí cho dịch vụ còn trong gói -> M3-018).
        SpaBookingMode mode = "PAID".equals(req.getParameter("mode")) ? SpaBookingMode.PAID : SpaBookingMode.INCLUDED;
        Integer stayId = SpaServletSupport.stayParam(req);
        Integer memberId = SpaServletSupport.memberParam(req);
        Integer partnerId = SpaServletSupport.partnerParam(req);
        LocalDate date = SpaServletSupport.dateParam(req, "date");
        if (date == null) {
            LocalDateTime start = SpaServletSupport.startParam(req);
            date = start != null ? start.toLocalDate() : null;
        }
        if (errorCode != null) {
            req.setAttribute("formError", SpaMessages.message(errorCode));
        }
        SpaServletSupport.consumeFlash(req);
        // [GIẢI THÍCH] Giới hạn độ dài ghi chú (500 ký tự) gửi sang JSP để đặt maxlength cho ô textarea.
        req.setAttribute("spaNotesMax", components.policy().notesMaxLength());
        try {
            SpaBookingPageResponse page = components.guest().getBookingPage(guestProfileId, stayId);
            // Các bước sau (findSlots, dải ngày, đổi lịch) chạy đúng trên phòng của trang này
            stayId = page.getRoomBookingId();
            if (date == null) {
                // [GIẢI THÍCH] Chưa chọn ngày -> mặc định ngày đầu tiên còn đặt được trong kỳ lưu trú.
                date = page.getFirstBookableDate();
            }
            PaidServiceDto service = components.catalog().getService(serviceId);
            // Q14: liệu trình đôi đặt theo cặp — chọn thêm người thứ hai ngay trên trang này
            // [GIẢI THÍCH] Liệu trình đôi (Couples Massage): trang hiện thêm ô chọn người thứ hai, mỗi slot gồm 2 therapist.
            boolean isCouples = service != null && service.isCouples();
            req.setAttribute("isCouples", isCouples);
            // [GIẢI THÍCH] Phòng có nhiều người và đang đặt MỚI: hiện danh sách người trong phòng để chọn ai dùng liệu trình.
            if (excludeSessionId == null && page.isMultiMember()) {
                // Phòng nhiều người: người dùng liệu trình chọn ngay trên trang này. Chưa chọn thì mặc định là chính khách
                // (đang được tô đậm, đổi bằng một cú bấm); người trong liên kết không thuộc phòng → báo M3-014, quay về mặc định
                List<SpaMemberChoice> members = components.guest().listMembers(guestProfileId, stayId);
                SpaMemberChoice recipient = resolveRecipient(members, memberId);
                if (memberId != null && chosenMember(members, memberId) == null && errorCode == null) {
                    req.setAttribute("formError", SpaMessages.message("M3-014"));
                }
                memberId = recipient.getKey();
                req.setAttribute("members", members);
                req.setAttribute("recipient", recipient);
                req.setAttribute("memberId", memberId);
                if (isCouples) {
                    // Người thứ hai: người khách đã chọn (khác người dùng liệu trình), mặc định là người kế tiếp
                    SpaMemberChoice partner = resolvePartner(members, partnerId, memberId);
                    partnerId = partner == null ? null : partner.getKey();
                    req.setAttribute("partner", partner);
                    req.setAttribute("partnerId", partnerId);
                }
                // Q25: người đặt lịch = chính khách đang đăng nhập nếu họ ở phòng (chỉ để hiển thị ở tóm tắt)
                SpaMemberChoice bookedBy = defaultBooker(members);
                if (bookedBy != null) {
                    req.setAttribute("bookedBy", bookedBy);
                }
            }
            req.setAttribute("page", page);
            req.setAttribute("service", service);
            req.setAttribute("mode", mode.name());
            req.setAttribute("date", date.toString());
            // [GIẢI THÍCH] Dải 7 ô ngày phía trên (DATE_STRIP_DAYS = 7), giới hạn trong khoảng ngày lưu trú.
            List<DateOptionDto> dateOptions = dateStrip(page.getFirstBookableDate(), page.getLastBookableDate(), date);
            req.setAttribute("dateOptions", dateOptions);
            if (excludeSessionId != null) {
                // UC11 (AF11-2): đang đổi lịch — hiện buổi cũ, bỏ qua chính buổi đó khi tìm slot
                req.setAttribute("rescheduling",
                        components.guest().getSessionForOwner(guestProfileId, excludeSessionId));
                if (isCouples) {
                    // Q14: đổi lịch một buổi đôi là đổi CẢ CẶP — hiện tên người thứ hai
                    req.setAttribute("reschedulingPartner",
                            components.guest().getCouplePartner(guestProfileId, excludeSessionId));
                }
            }
            // UC12: hệ thống tìm cặp therapist + phòng còn trống trong ngày đã chọn
            GuestSlotRequest slotRequest = new GuestSlotRequest(serviceId, date, mode, preferredTherapistId,
                    excludeSessionId, stayId, memberId, isCouples ? partnerId : null);
            // [GIẢI THÍCH] findSlots: Service lấy ca làm therapist, buổi đã đặt, phòng trị liệu -> trả danh sách giờ chia sáng / chiều / tối.
            req.setAttribute("result", components.guest().findSlots(guestProfileId, slotRequest));
            // [GIẢI THÍCH] Giới hạn 3 buổi / người / ngày: tính số buổi còn đặt được (dayLeft) để JSP hiện hộp xác nhận / ẩn nút Confirm khi = 0.
            if (excludeSessionId == null && components.policy().maxSessionsPerDay() > 0) {
                // RR-LH-1: số buổi người dùng liệu trình còn tự đặt được trong ngày này → hộp xác nhận trước khi đặt
                int recipientKey = page.isMultiMember() && memberId != null ? memberId : guestProfileId;
                req.setAttribute("dayMax", components.policy().maxSessionsPerDay());
                req.setAttribute("dayLeft",
                        components.guest().guestSessionsLeftOnDate(guestProfileId, stayId, recipientKey, date));
            }
            // Q13: chấm màu còn nhiều / ít / hết chỗ trên từng ô ngày
            // [GIẢI THÍCH] Chấm màu trên từng ô ngày: còn nhiều chỗ / còn ít / hết chỗ (Q13).
            req.setAttribute("dateOptions", withAvailability(dateOptions,
                    components.guest().getDayAvailability(guestProfileId, slotRequest, datesOf(dateOptions))));
        } catch (BusinessException e) {
            if ("M3-019".equals(e.getCode())) {
                resp.sendRedirect(SpaServletSupport.stayChoiceUrl(req, "schedule", null));
                return;
            }
            if (errorCode == null) {
                req.setAttribute("formError", SpaMessages.message(e.getCode()));
            }
            // [GIẢI THÍCH] Lỗi khi tìm giờ: vẫn forward JSP, JSP hiện ${formError} phía trên.
            req.setAttribute("slotErrorCode", e.getCode());
        }
        // [GIẢI THÍCH] forward sang trang chọn giờ; JSP đọc ${result}, ${dateOptions}, ${members}... mà servlet vừa setAttribute.
        req.getRequestDispatcher("/views/spa/spa-time-slot.jsp").forward(req, resp);
    }

    // [GIẢI THÍCH] NÓI GỌN: trang xem lại một buổi đã đặt. Service chỉ trả buổi thuộc phòng của chính khách (sửa id trên URL -> M3-003);
    // servlet tính thêm hạn đổi / huỷ = giờ bắt đầu - 24h để hiện cho khách.
    private void showConfirmation(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        SpaServletSupport.consumeFlash(req);
        try {
            // UC11: Spa Booking Confirmation — chỉ buổi của chính khách; hạn đổi / huỷ = giờ hẹn − 24 giờ (Q10)
            // [GIẢI THÍCH] getSessionForOwner: chỉ lấy được buổi của chính phòng mình; đổi id trên URL sang buổi người khác -> M3-003.
            SpaSessionResponse booked = components.guest().getSessionForOwner(SpaServletSupport.guestProfileId(req),
                    SpaServletSupport.requiredInt(req, "id"));
            LocalDateTime deadline = booked.getStartTime().minusHours(components.policy().changeMinHours());
            req.setAttribute("booked", booked);
            req.setAttribute("stayId", booked.getRoomBookingId());   // nút "Đặt thêm" / "Lịch của tôi" giữ đúng phòng
            req.setAttribute("deadlineLabel", SpaFormat.deadline(deadline));
            req.setAttribute("rescheduled", req.getParameter("rescheduled") != null);
            req.getRequestDispatcher("/views/spa/spa-booking-confirmation.jsp").forward(req, resp);
        } catch (BusinessException e) {
            SpaMessages.forwardError(req, resp, SpaMessages.httpStatus(e.getCode()), e.getCode());
        }
    }

    /**
     * Người dùng liệu trình khách đã chọn trong danh sách thành viên của phòng; {@code memberId} thiếu hoặc không có
     * trong danh sách → {@code null} (khách phải chọn lại — không tự gán cho người đang đăng nhập).
     */
    static SpaMemberChoice chosenMember(List<SpaMemberChoice> members, Integer memberId) {
        if (memberId == null) {
            return null;
        }
        for (SpaMemberChoice member : members) {
            if (member.getKey() == memberId) {
                return member;
            }
        }
        return null;
    }

    /**
     * Người dùng liệu trình dùng cho trang chọn giờ: người khách chọn nếu có trong phòng, nếu không thì chính khách
     * đang đăng nhập nếu họ ở trong phòng, cuối cùng là người đầu tiên (người đặt phòng không ở lại thì không có mặt).
     */
    static SpaMemberChoice resolveRecipient(List<SpaMemberChoice> members, Integer memberId) {
        SpaMemberChoice chosen = chosenMember(members, memberId);
        if (chosen != null) {
            return chosen;
        }
        for (SpaMemberChoice member : members) {
            if (member.isSelf()) {
                return member;
            }
        }
        return members.get(0);
    }

    /**
     * Q14 — người thứ hai của cặp liệu trình đôi: người khách đã chọn nếu có trong phòng và khác người dùng liệu
     * trình; còn lại là người đầu tiên trong danh sách khác người dùng liệu trình. Phòng chỉ có một người → {@code null}
     * (Service báo M3-026).
     */
    static SpaMemberChoice resolvePartner(List<SpaMemberChoice> members, Integer partnerId, Integer recipientKey) {
        SpaMemberChoice chosen = chosenMember(members, partnerId);
        if (chosen != null && (recipientKey == null || chosen.getKey() != recipientKey)) {
            return chosen;
        }
        for (SpaMemberChoice member : members) {
            if (recipientKey == null || member.getKey() != recipientKey) {
                return member;
            }
        }
        return null;
    }

    /**
     * Q25 — người đặt lịch hiển thị ở phần tóm tắt: chính khách đang đăng nhập nếu họ ở trong phòng; còn lại
     * {@code null} (người đặt phòng không ở lại — chỉ ghi tài khoản đã bấm đặt, không gắn người nào). Không còn bước
     * khách chọn người đặt, và không bao giờ tự gán cho người khác.
     */
    static SpaMemberChoice defaultBooker(List<SpaMemberChoice> members) {
        for (SpaMemberChoice member : members) {
            if (member.isSelf()) {
                return member;
            }
        }
        return null;
    }

    /** Ngày của các ô trên dải chọn ngày. */
    private static List<LocalDate> datesOf(List<DateOptionDto> options) {
        List<LocalDate> dates = new ArrayList<>();
        for (DateOptionDto option : options) {
            dates.add(option.getDate());
        }
        return dates;
    }

    /** Gắn mức còn chỗ vào từng ô ngày (ngày thiếu trong {@code levels} giữ nguyên không chấm). */
    private static List<DateOptionDto> withAvailability(List<DateOptionDto> options,
            Map<LocalDate, DayAvailability> levels) {
        List<DateOptionDto> marked = new ArrayList<>();
        for (DateOptionDto option : options) {
            marked.add(option.withAvailability(levels.get(option.getDate())));
        }
        return marked;
    }

    /** Dải ngày chọn nhanh: từ ngày đầu còn đặt được tới check-out (tối đa 7 ngày, luôn chứa ngày đang xem). */
    static List<DateOptionDto> dateStrip(LocalDate first, LocalDate last, LocalDate selected) {
        List<DateOptionDto> options = new ArrayList<>();
        if (first == null || last == null || first.isAfter(last)) {
            return options;
        }
        LocalDate from = first;
        if (selected != null && selected.isAfter(first.plusDays(DATE_STRIP_DAYS - 1L))) {
            from = selected.minusDays(DATE_STRIP_DAYS - 1L);
        }
        for (LocalDate day = from; !day.isAfter(last) && options.size() < DATE_STRIP_DAYS; day = day.plusDays(1)) {
            options.add(new DateOptionDto(day));
        }
        return options;
    }
}
