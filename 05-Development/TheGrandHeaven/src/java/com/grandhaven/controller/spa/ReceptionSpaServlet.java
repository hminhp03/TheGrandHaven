package com.grandhaven.controller.spa;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * ReceptionSpaServlet — UC15 + L21: màn hình Spa của lễ tân (từ Receptionist Dashboard).
 *
 * <p>Tìm phòng đang lưu trú → xem thành viên, buổi sắp tới → đặt buổi trả phí cho tài khoản đã gắn phòng (đặt được
 * bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói — M3-018) → huỷ buổi kèm lý do.
 * Không có dữ liệu sức khoẻ (BR-03). Lễ tân không nhập giá.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15, UC12
 * <p>BR:      BR-01, BR-03, BR-07
 * <p>Actor:   Receptionist, Manager
 *
 * <p>Spec: TS §9.1 · GAP-M3-05 (Screen Flow chưa có màn hình này)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [ReceptionSpaServlet] → ReceptionSpaService.searchStays() / getStayPage() / findExtraSlots()
 *           → ReceptionSpaService.bookExtraSession() / cancelSession() → SpaBookingEngine
 *           → SpaSessionDao, FolioLineItemDao → DB (spa_session, folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Màn lễ tân (S10, S11): một servlet nhiều URL, một JSP (reception-spa.jsp) hiện nhiều phần nhờ biến "view".
// GET  /spa/reception (Search), /stay (Open), /slots (Find available times)  -> chỉ xem, forward JSP
// POST /book, /cancel, /close, /reassign -> đổi dữ liệu -> luôn redirect về trang phòng (PRG)
@WebServlet(urlPatterns = {"/spa/reception", "/spa/reception/stay", "/spa/reception/slots", "/spa/reception/book",
    "/spa/reception/cancel", "/spa/reception/close", "/spa/reception/reassign"})
public class ReceptionSpaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: GET của lễ tân chỉ để xem: tìm phòng theo từ khoá (kèm danh sách buổi quá giờ chưa đóng), mở trang một phòng,
    // hoặc trang phòng + danh sách giờ trống. Servlet gán biến view = "search" / "stay" để MỘT JSP hiện đúng phần.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        SpaServletSupport.consumeFlash(req);
        String path = req.getServletPath();
        try {
            if ("/spa/reception".equals(path)) {
                // UC15: tìm phòng đang lưu trú theo từ khoá
                // [GIẢI THÍCH] Nút "Search": form GET gửi ?keyword=... (tên khách / số villa / mã booking). Rỗng -> liệt kê mọi phòng đang ở.
                String keyword = req.getParameter("keyword");
                req.setAttribute("keyword", keyword == null ? "" : keyword);
                req.setAttribute("stays", components.reception().searchStays(keyword));
                req.setAttribute("view", "search");
                // Gói A: buổi quá giờ chưa đóng (toàn spa) — nhắc lễ tân đóng, vì buổi chưa đóng chặn check-out (BR-02)
                // [GIẢI THÍCH] Buổi đã qua giờ mà chưa ai đóng: hiện nhắc lễ tân đóng, vì buổi còn Scheduled sẽ chặn check-out (BR-02).
                req.setAttribute("overdueSessions", components.reception().findOverdueSessions());
            } else if ("/spa/reception/stay".equals(path) || "/spa/reception/slots".equals(path)) {
                // UC15: trang của một phòng — thành viên, hạn mức gói, buổi sắp tới (không có dữ liệu sức khoẻ, BR-03)
                int roomBookingId = SpaServletSupport.requiredInt(req, "roomBookingId");
                // [GIẢI THÍCH] Nút "Open": trang của một phòng — người ở phòng, hạn mức gói, buổi sắp tới. Lễ tân KHÔNG thấy dữ liệu sức khoẻ.
                ReceptionStayPageResponse stay = components.reception().getStayPage(roomBookingId);
                req.setAttribute("stay", stay);
                req.setAttribute("view", "stay");
                LocalDate today = LocalDate.now(components.clock());
                req.setAttribute("selDate", (today.isAfter(stay.getCheckInDate()) ? today : stay.getCheckInDate()).toString());
                announce(req);
                if ("/spa/reception/slots".equals(path)) {
                    // UC12: tìm cặp therapist + phòng trống (buổi trong gói hoặc trả phí — gói C)
                    // [GIẢI THÍCH] "/slots": cùng trang phòng + thêm danh sách giờ trống cho người / dịch vụ / ngày lễ tân đã chọn.
                    showSlots(req, components, stay);
                }
            } else {
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                return;
            }
        } catch (BusinessException e) {
            req.setAttribute("pageError", SpaMessages.message(e.getCode()));
            if (req.getAttribute("view") == null) {
                req.setAttribute("view", "search");
            }
        }
        // [GIẢI THÍCH] Mọi nhánh GET dùng CHUNG một JSP; biến "view" (search / stay) quyết định JSP hiện phần nào.
        req.getRequestDispatcher("/views/spa/reception-spa.jsp").forward(req, resp);
    }

    // [GIẢI THÍCH] NÓI GỌN: 4 thao tác ghi dùng chung một doPost, rẽ nhánh theo URL: /book đặt buổi, /close đóng buổi sau giờ kết thúc,
    // /cancel huỷ có lý do trước giờ bắt đầu, /reassign đổi therapist giữ nguyên giờ + phòng. Mọi luật nằm trong Service;
    // xong luôn redirect về trang phòng (PRG). Khác khách: lễ tân không bị giới hạn 3 buổi/ngày và không nhập giá.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        int actorAccountId = SpaServletSupport.user(req).getAccountId();
        int roomBookingId = SpaServletSupport.requiredInt(req, "roomBookingId");
        String adminEmbedSuffix = "admin".equals(req.getParameter("embed")) ? "&embed=admin" : "";
        // [GIẢI THÍCH] stayUrl = trang của phòng; mọi thao tác POST xong đều redirect về đây (PRG).
        String stayUrl = req.getContextPath() + "/spa/reception/stay?roomBookingId=" + roomBookingId
                + adminEmbedSuffix;
        // [GIẢI THÍCH] Nút "Book session": giá lấy từ DB (lễ tân không nhập giá), KHÔNG giới hạn 3 buổi/người/ngày như khách;
        // Service vẫn khoá + kiểm tra lại (M3-007, M3-010, M3-005/006, M3-018, M3-011...).
        if ("/spa/reception/book".equals(req.getServletPath())) {
            int recipient = recipientParam(req);
            int partner = partnerParam(req);
            int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
            // Gói C: loại buổi màn hình đã hiện (trong gói / trả phí) — Service kiểm lại dưới khoá
            // [GIẢI THÍCH] Trong gói -> không cần cách thanh toán, không ghi phí; trả phí -> paymentMode bắt buộc (M3-001 nếu thiếu).
            boolean isIncluded = "INCLUDED".equals(req.getParameter("mode"));
            try {
                // UC15: đặt buổi trả phí; giá do Service tự lấy (lễ tân không nhập giá), BR-01 + BR-07 trong Service
                SpaSessionResponse bookedSession = components.reception().bookExtraSession(actorAccountId,
                        new ExtraSpaBookingRequest(roomBookingId, recipient,
                                serviceId, SpaServletSupport.startParam(req),
                                SpaServletSupport.therapistParam(req),
                                isIncluded ? null : PaymentMode.parse(req.getParameter("paymentMode")),
                                isIncluded ? SpaBookingMode.INCLUDED : SpaBookingMode.PAID,
                                // Q14: liệu trình đôi — người thứ hai + therapist của người đó (phần thứ ba của slot)
                                partner, SpaServletSupport.partnerTherapistParam(req)));
                // [GIẢI THÍCH] Đặt xong: redirect kèm &booked=<id>; hàm announce() đọc tham số này để hiện thông báo thành công.
                resp.sendRedirect(stayUrl + "&booked=" + bookedSession.getSessionId() + (isIncluded ? "&inc=1" : ""));
            } catch (BusinessException e) {
                // UC15: lỗi (vd M3-007 slot vừa được đặt, M3-018 dịch vụ còn đặt được trong gói) → quay lại chọn giờ
                SpaServletSupport.flashError(req, e.getCode());
                // [GIẢI THÍCH] Lỗi khi đặt: quay lại trang chọn giờ với đúng người / dịch vụ / ngày cũ để lễ tân chọn giờ khác.
                resp.sendRedirect(req.getContextPath() + "/spa/reception/slots?roomBookingId=" + roomBookingId
                        + "&recipientGuestProfileId=" + recipient + "&spaServiceId=" + serviceId
                        + (partner != 0 ? "&partnerGuestProfileId=" + partner : "")
                        + "&date=" + SpaServletSupport.enc(String.valueOf(req.getParameter("date")))
                        + adminEmbedSuffix);
            }
        // [GIẢI THÍCH] Nút "Completed" / "No-show" của lễ tân: chỉ đóng được buổi đã QUA giờ kết thúc (M3-021).
        } else if ("/spa/reception/close".equals(req.getServletPath())) {
            int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
            // Gói A: chỉ hai trạng thái đích; giá trị khác → null, Service trả M3-001
            SpaSessionStatus status = "COMPLETED".equals(req.getParameter("newStatus")) ? SpaSessionStatus.COMPLETED
                    : "NO_SHOW".equals(req.getParameter("newStatus")) ? SpaSessionStatus.NO_SHOW : null;
            try {
                // [GIẢI THÍCH] Service: buổi phải thuộc phòng này, đã QUA giờ kết thúc (M3-021), còn Scheduled; ghi người đóng = lễ tân.
                components.reception().closeSession(actorAccountId, roomBookingId,
                        new SessionStatusRequest(sessionId, status));
                SpaServletSupport.flashSuccess(req, SpaI18n.t(status == SpaSessionStatus.COMPLETED
                        ? "flash.receptionClosedCompleted" : "flash.receptionClosedNoShow", sessionId));
            } catch (BusinessException e) {
                SpaServletSupport.flashError(req, e.getCode());
            }
            resp.sendRedirect(stayUrl);
        // [GIẢI THÍCH] Nút "Confirm cancellation": bắt buộc có lý do; chỉ huỷ trước giờ bắt đầu (M3-009); buổi trả phí -> dòng phí âm.
        } else if ("/spa/reception/cancel".equals(req.getServletPath())) {
            int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
            try {
                // UC15: lễ tân huỷ buổi kèm lý do; buổi trả phí → Service ghi dòng phí âm (BR-07)
                // Gói B: mã lý do từ danh sách cố định; Admin thao tác ở màn lễ tân → ghi vai trò ADMIN
                // [GIẢI THÍCH] isManager() = true khi Admin thao tác ở màn lễ tân -> audit ghi vai trò ADMIN thay vì RECEPTION.
                components.reception().cancelSession(actorAccountId,
                        new ReceptionCancelRequest(sessionId, req.getParameter("reason"),
                                req.getParameter("reasonCode"), SpaServletSupport.user(req).isManager()));
                resp.sendRedirect(stayUrl + "&cancelled=" + sessionId);
            } catch (BusinessException e) {
                SpaServletSupport.flashError(req, e.getCode());
                resp.sendRedirect(stayUrl);
            }
        // [GIẢI THÍCH] Nút "Change": đổi therapist, GIỮ nguyên giờ + phòng; therapist mới phải trong ca và rảnh (M3-010 / M3-007).
        } else if ("/spa/reception/reassign".equals(req.getServletPath())) {
            int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
            Integer therapistId = SpaServletSupport.intParam(req, "therapistAccountId");
            try {
                // Gói B: đổi therapist, GIỮ nguyên giờ + phòng; Service kiểm lại ca / trùng lịch dưới khoá
                // [GIẢI THÍCH] Chỉ đổi therapist_account_id của buổi; therapist mới phải có ca phủ trọn giờ (M3-010) và không trùng buổi (M3-007).
                components.reception().reassignTherapist(actorAccountId, roomBookingId, sessionId,
                        therapistId == null ? 0 : therapistId, SpaServletSupport.user(req).isManager());
                SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.reassigned", sessionId));
            } catch (BusinessException e) {
                SpaServletSupport.flashError(req, e.getCode());
            }
            resp.sendRedirect(stayUrl);
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // [GIẢI THÍCH] Đọc &booked= / &cancelled= trên URL sau redirect để hiện thông báo xanh (cách khác của flash).
    private static void announce(HttpServletRequest req) {
        Integer booked = SpaServletSupport.intParam(req, "booked");
        Integer cancelled = SpaServletSupport.intParam(req, "cancelled");
        if (booked != null) {
            req.setAttribute(SpaServletSupport.FLASH_SUCCESS, SpaI18n.t("1".equals(req.getParameter("inc"))
                    ? "flash.receptionBookedIncluded" : "flash.receptionBooked", booked));
        } else if (cancelled != null) {
            req.setAttribute(SpaServletSupport.FLASH_SUCCESS, SpaI18n.t("flash.cancelled", cancelled));
        }
    }

    /** Người nhận dạng khoá RecipientKey (khách chỉ có tên là số âm) — thiếu / sai → 0 (Service trả M3-001). */
    private static int recipientParam(HttpServletRequest req) {
        Integer recipient = SpaServletSupport.intParam(req, "recipientGuestProfileId");
        return recipient == null ? 0 : recipient;
    }

    /** Q14: người thứ hai của cặp liệu trình đôi (khoá RecipientKey) — thiếu / sai → 0. */
    private static int partnerParam(HttpServletRequest req) {
        Integer partner = SpaServletSupport.intParam(req, "partnerGuestProfileId");
        return partner == null ? 0 : partner;
    }

    // [GIẢI THÍCH] Tìm giờ trống cho lễ tân: giống phía khách nhưng không giới hạn 3 buổi / ngày.
    private static void showSlots(HttpServletRequest req, SpaComponents components, ReceptionStayPageResponse stay) {
        int recipient = recipientParam(req);
        int partner = partnerParam(req);
        int serviceId = SpaServletSupport.requiredInt(req, "spaServiceId");
        LocalDate date = SpaServletSupport.dateParam(req, "date");
        if (date == null) {
            LocalDate today = LocalDate.now(components.clock());
            date = today.isAfter(stay.getCheckInDate()) ? today : stay.getCheckInDate();
        }
        req.setAttribute("selRecipient", recipient);
        req.setAttribute("selPartner", partner);
        req.setAttribute("selService", serviceId);
        req.setAttribute("selDate", date.toString());
        // Gói C: dịch vụ còn đặt được trong gói của phòng → buổi trong gói (không tính phí); còn lại → trả phí
        boolean isIncluded = false;
        for (com.grandhaven.dto.response.PaidServiceDto service : stay.getServices()) {
            if (service.getSpaServiceId() == serviceId && service.isIncludedAvailable()) {
                isIncluded = true;
            }
        }
        // [GIẢI THÍCH] Dịch vụ còn buổi trong gói -> form đặt ở chế độ trong gói; hết -> trả phí (hiện thêm chọn cách thanh toán).
        req.setAttribute("selIncluded", isIncluded);
        try {
            req.setAttribute("result", components.reception().findExtraSlots(stay.getRoomBookingId(), recipient,
                    serviceId, date, partner));
            req.setAttribute("service", components.catalog().getService(serviceId));
        } catch (BusinessException e) {
            req.setAttribute("slotError", SpaMessages.message(e.getCode()));
        }
    }
}
