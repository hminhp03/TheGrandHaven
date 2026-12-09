package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.request.OutcomeCorrectionRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.response.OverdueSessionDto;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SpaOutcome;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.SpaSession;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC-UNIT-041…046 — gói A (2026-11-02): đóng buổi và hiệu chỉnh kết quả.
 *
 * <ul>
 *   <li>Therapist đóng từ giờ bắt đầu; lễ tân / Admin đóng từ giờ kết thúc (M3-021 nếu sớm hơn).</li>
 *   <li>Không có tự đóng (bỏ 2026-11-03): buổi quá giờ chưa đóng giữ Scheduled, chặn check-out (BR-02) và hiện lời
 *       nhắc ở trang lễ tân / therapist / Admin cho tới khi có người đóng.</li>
 *   <li>Admin hiệu chỉnh kết quả đã đóng (Completed ↔ No-Show, hoặc → Cancelled kèm dòng phí âm), bắt buộc lý do.</li>
 *   <li>Mọi lần đóng ghi người đóng (outcome_*) + audit.</li>
 * </ul>
 * Buổi mẫu: 801 = 21/10 10:00–11:00 (trong gói, therapist 21, phòng 17); 803 = 21/10 11:00–12:15; 802 = 22/10
 * 10:00–11:30 buổi trả phí $85 (folio 12 đang mở).
 */
class SpaSessionCloseTest {

    private static final int ADMIN = 99;
    private static final int RECEPTION = 301;

    @BeforeEach
    @AfterEach
    void noDemoMode() {
        System.clearProperty("gh.spa.demoMode");
        SpaI18n.clear();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    private static FakeSpaDb db() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.accountNames.put(ADMIN, "Admin Boss");
        db.accountNames.put(RECEPTION, "Rita Reception");
        return db;
    }

    private static AuditLog lastAudit(FakeSpaDb db) {
        return db.audits.get(db.audits.size() - 1);
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-041
    @Test
    @DisplayName("TC-UNIT-041 Therapist đóng buổi (quá 50% thời lượng): ghi người đóng THERAPIST + giờ đóng; dòng 'Đóng bởi' hiện tên")
    void therapistCloseRecordsOutcome() {
        SpaI18n.set(SpaI18n.VI);
        FakeSpaDb db = db();
        db.s801();
        Clock at = FakeSpaDb.clockAt("2026-10-21T10:31");   // S801 60 phút: quá 50% từ sau 10:30 (Q30)
        TherapistSessionResponse r = db.services(at).therapist().markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        SpaSession s = db.sessions.get(801);
        assertEquals("Completed", s.getSessionStatus());
        assertEquals("THERAPIST", s.getOutcomeSource());
        assertEquals(21, s.getOutcomeByAccountId());
        assertEquals(LocalDateTime.parse("2026-10-21T10:31"), s.getOutcomeRecordedAt());
        assertEquals("Trị liệu viên Maya Chen", r.getOutcome().getLabel());
        // Trang chi tiết đọc lại người đóng từ DB
        assertEquals("Trị liệu viên Maya Chen", db.services(at).therapist().getSessionDetail(21, 801).getSession()
                .getOutcome().getLabel());
    }

    @Test
    @DisplayName("TC-UNIT-041 Admin chỉ đóng từ giờ kết thúc (M3-021 trước đó); đóng xong ghi người đóng ADMIN")
    void adminClosesOnlyAfterEnd() {
        FakeSpaDb db = db();
        db.s801();
        assertEquals("M3-021", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T10:59")).therapist()
                .markSessionStatusForAdmin(ADMIN, new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW))));
        assertEquals("Scheduled", db.sessions.get(801).getSessionStatus());
        assertFalse(db.services(FakeSpaDb.clockAt("2026-10-21T10:30")).therapist().getSessionDetailForAdmin(ADMIN, 801)
                .getSession().isCanStaffClose(), "trang Admin không hiện nút đóng trước giờ kết thúc");
        // Chạm đúng giờ kết thúc là được đóng
        db.services(FakeSpaDb.clockAt("2026-10-21T11:00")).therapist().markSessionStatusForAdmin(ADMIN,
                new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW));
        SpaSession s = db.sessions.get(801);
        assertEquals("No-Show", s.getSessionStatus());
        assertNull(s.getCompletedAt());
        assertEquals("ADMIN", s.getOutcomeSource());
        assertEquals(ADMIN, s.getOutcomeByAccountId());
        assertEquals(ADMIN, lastAudit(db).getAccountId());
        assertTrue(lastAudit(db).getDetails().contains("\"event\":\"AdminSpaSessionNoShow\""));
        // Đã đóng → Admin dùng hiệu chỉnh, không đóng lại được
        assertEquals("M3-009", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:05")).therapist()
                .markSessionStatusForAdmin(ADMIN, new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-042
    @Test
    @DisplayName("TC-UNIT-042 Lễ tân đóng buổi: chỉ từ giờ kết thúc, đúng phòng đang xem; ghi RECEPTION + audit")
    void receptionClose() {
        FakeSpaDb db = db();
        db.s801();
        SessionStatusRequest done = new SessionStatusRequest(801, SpaSessionStatus.COMPLETED);
        assertEquals("M3-021", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T10:59")).reception()
                .closeSession(RECEPTION, 17, done)));
        assertEquals("M3-003", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:10")).reception()
                .closeSession(RECEPTION, 18, done)), "buổi của phòng khác");
        assertEquals("M3-001", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:10")).reception()
                .closeSession(RECEPTION, 17, new SessionStatusRequest(801, SpaSessionStatus.CANCELLED))));
        assertEquals("M3-001", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:10")).reception()
                .closeSession(RECEPTION, 17, new SessionStatusRequest(801, null))));
        assertEquals("Scheduled", db.sessions.get(801).getSessionStatus());

        db.services(FakeSpaDb.clockAt("2026-10-21T11:10")).reception().closeSession(RECEPTION, 17, done);
        SpaSession s = db.sessions.get(801);
        assertEquals("Completed", s.getSessionStatus());
        assertEquals(LocalDateTime.parse("2026-10-21T11:10"), s.getCompletedAt());
        assertEquals("RECEPTION", s.getOutcomeSource());
        assertEquals(RECEPTION, s.getOutcomeByAccountId());
        assertEquals(RECEPTION, lastAudit(db).getAccountId());
        assertTrue(lastAudit(db).getDetails().contains("\"event\":\"ReceptionSpaSessionCompleted\""));
        // Đóng lại lần nữa → đã chuyển trước
        assertEquals("M3-009", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:12")).reception()
                .closeSession(RECEPTION, 17, done)));
    }

    @Test
    @DisplayName("TC-UNIT-042 Trang lễ tân: buổi đã bắt đầu (quá giờ chưa đóng / đang diễn ra) và danh sách quá giờ toàn spa")
    void receptionSeesStartedAndOverdue() {
        FakeSpaDb db = db();
        db.s801();   // 10:00–11:00 → quá giờ lúc 11:10
        db.s803();   // 11:00–12:15 → đang diễn ra lúc 11:10
        db.s805();   // 22/10 — chưa bắt đầu
        Clock at = FakeSpaDb.clockAt("2026-10-21T11:10");
        ReceptionStayPageResponse page = db.services(at).reception().getStayPage(17);
        List<StaySessionDto> started = page.getStartedSessions();
        assertEquals(List.of(803, 801), started.stream().map(StaySessionDto::getSessionId).toList(),
                "chỉ buổi đã bắt đầu, mới nhất trước");
        StaySessionDto overdue = started.get(1);
        assertTrue(overdue.isCanClose());
        assertEquals("11:00", overdue.getEndLabel());
        assertFalse(started.get(0).isCanClose(), "đang diễn ra — chưa đóng được");
        assertEquals("12:15", started.get(0).getEndLabel(), "đóng được từ giờ kết thúc");
        assertTrue(started.get(0).isScheduled());
        assertEquals(1, page.getUnclosedCount());

        List<OverdueSessionDto> all = db.services(at).reception().findOverdueSessions();
        assertEquals(1, all.size());
        assertEquals(801, all.get(0).getSessionId());
        assertEquals(17, all.get(0).getRoomBookingId());
        assertEquals("V-102", all.get(0).getVillaNumber());
        assertEquals("11:00", all.get(0).getEndLabel(), "quá giờ từ giờ kết thúc");
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-043
    @Test
    @DisplayName("TC-UNIT-043 Không tự đóng: buổi quá giờ vẫn Scheduled, không ai ghi thay; lễ tân / therapist / Admin đều thấy nhắc")
    void overdueStaysOpenUntilSomeoneCloses() {
        FakeSpaDb db = db();
        db.s801();   // kết thúc 11:00
        Clock muchLater = FakeSpaDb.clockAt("2026-10-21T18:00");   // 7 giờ sau giờ kết thúc
        // Không có tác vụ nền: đọc các trang không làm đổi trạng thái, không sinh audit
        StaySessionDto forReception = db.services(muchLater).reception().getStayPage(17).getStartedSessions().get(0);
        TherapistSessionResponse forTherapist = db.services(muchLater).therapist().getSessionDetail(21, 801).getSession();
        TherapistSessionResponse forAdmin = db.services(muchLater).therapist()
                .getDailyScheduleForAdmin(ADMIN, LocalDateTime.parse("2026-10-21T00:00").toLocalDate()).get(0);
        SpaSession s = db.sessions.get(801);
        assertEquals("Scheduled", s.getSessionStatus());
        assertNull(s.getOutcomeSource());
        assertTrue(db.audits.stream().noneMatch(a -> a.getDetails().contains("SpaSessionCompleted")));
        // Lễ tân: dòng "Đang chặn check-out" + nút đóng; danh sách nhắc toàn spa; đếm buổi chưa đóng của phòng
        assertTrue(forReception.isCanClose());
        assertFalse(forReception.getOutcome().isKnown());
        assertEquals(1, db.services(muchLater).reception().getStayPage(17).getUnclosedCount());
        assertEquals(List.of(801), db.services(muchLater).reception().findOverdueSessions().stream()
                .map(OverdueSessionDto::getSessionId).toList());
        // Therapist và Admin: nhãn "Quá giờ, chưa đóng" + lời nhắc trong trang chi tiết (canStaffClose = đã qua giờ kết thúc)
        assertTrue(forTherapist.isScheduled() && forTherapist.isCanStaffClose());
        assertTrue(forTherapist.isCanMarkStatus(), "therapist vẫn đóng được");
        assertTrue(forAdmin.isScheduled() && forAdmin.isCanStaffClose());
        // Chỉ khi có người đóng thì hết nhắc
        db.services(muchLater).reception().closeSession(RECEPTION, 17,
                new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW));
        assertEquals("RECEPTION", db.sessions.get(801).getOutcomeSource());
        assertEquals(0, db.services(muchLater).reception().getStayPage(17).getUnclosedCount());
        assertTrue(db.services(muchLater).reception().findOverdueSessions().isEmpty());
    }

    @Test
    @DisplayName("TC-UNIT-043 Câu nhắc VI/EN: buổi chưa đóng chặn check-out, hệ thống không tự đóng; giờ kết thúc trên danh sách")
    void reminderTexts() {
        SpaI18n.set(SpaI18n.VI);
        assertTrue(SpaI18n.t("sd.overdueWarn").contains("không tự đóng"));
        assertTrue(SpaI18n.t("sd.overdueWarn").contains("chặn check-out"));
        assertTrue(SpaI18n.t("rec.overdueHint").contains("không check-out được"));
        assertEquals("Quá giờ từ 11:00", SpaI18n.t("rec.overdueSince", "11:00"));
        assertEquals("Đóng được từ 12:15", SpaI18n.t("rec.closableFrom", "12:15"));
        SpaI18n.set(SpaI18n.EN);
        assertTrue(SpaI18n.t("sd.overdueWarn").contains("never closed automatically"));
        assertEquals("Blocking the room's check-out", SpaI18n.t("rec.blocksCheckout"));
        assertEquals("Overdue since 11:00", SpaI18n.t("rec.overdueSince", "11:00"));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-044
    @Test
    @DisplayName("TC-UNIT-044 Admin hiệu chỉnh Completed → No-Show: bắt buộc lý do, ghi ADMIN + lý do + audit, phí giữ nguyên")
    void adminCorrectsCompletedToNoShow() {
        SpaI18n.set(SpaI18n.VI);
        FakeSpaDb db = db();
        db.s801();
        db.services(FakeSpaDb.clockAt("2026-10-21T11:45")).reception().closeSession(RECEPTION, 17,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        assertEquals("M3-001", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.NO_SHOW, "   "))), "thiếu lý do");
        assertEquals("M3-001", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.COMPLETED, "trùng"))), "trùng trạng thái hiện tại");
        assertEquals("M3-001", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.NO_SHOW, "x".repeat(501)))));
        // BR-03: tài khoản không phải Admin → M3-004 cho cả hiệu chỉnh lẫn chuyển thành huỷ; buổi giữ nguyên
        assertEquals("M3-004", code(() -> db.services(at).therapist().correctOutcomeForAdmin(22,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.NO_SHOW, "lý do hợp lệ"))));
        assertEquals("M3-004", code(() -> db.services(at).therapist().correctOutcomeForAdmin(22,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.CANCELLED, "lý do hợp lệ"))));
        assertEquals("Completed", db.sessions.get(801).getSessionStatus());

        TherapistSessionResponse r = db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.NO_SHOW, "Khách báo không tới, lễ tân bấm nhầm Hoàn thành"));
        assertTrue(db.calls.contains("requireAdminAccess:" + ADMIN));
        SpaSession s = db.sessions.get(801);
        assertEquals("No-Show", s.getSessionStatus());
        assertNull(s.getCompletedAt());
        assertEquals("ADMIN", s.getOutcomeSource());
        assertEquals(ADMIN, s.getOutcomeByAccountId());
        assertEquals("Khách báo không tới, lễ tân bấm nhầm Hoàn thành", s.getOutcomeCorrectionReason());
        assertTrue(r.getOutcome().isCorrected());
        assertEquals("Admin đã hiệu chỉnh kết quả. Lý do: Khách báo không tới, lễ tân bấm nhầm Hoàn thành",
                r.getOutcome().getNotice());
        assertTrue(lastAudit(db).getDetails().contains("\"event\":\"AdminSpaOutcomeCorrected\""));
        assertTrue(lastAudit(db).getDetails().contains("\"fromStatus\":\"Completed\""));
        assertTrue(db.lineItems.isEmpty(), "Completed ↔ No-Show không sinh dòng phí");
    }

    @Test
    @DisplayName("TC-UNIT-044 Không hiệu chỉnh được buổi chưa đóng (Scheduled) hoặc đã huỷ")
    void correctionOnlyForClosed() {
        FakeSpaDb db = db();
        db.s801();
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        assertEquals("M3-009", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.COMPLETED, "lý do"))));
        db.sessions.get(801).setSessionStatus("Cancelled");
        assertEquals("M3-003", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.COMPLETED, "lý do"))),
                "buổi đã huỷ không hiện trong workspace Admin");
        assertEquals("M3-001", code(() -> db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, null, "lý do"))));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-045
    @Test
    @DisplayName("TC-UNIT-045 Hiệu chỉnh buổi trả phí đã đóng → Cancelled: dòng phí âm, ghi người huỷ ADMIN, xoá người đóng")
    void correctPaidToCancelled() {
        FakeSpaDb db = db();
        db.s802();   // 22/10 10:00–11:30, $85, folio 12
        db.services(FakeSpaDb.clockAt("2026-10-22T10:50")).therapist().markSessionStatus(22,   // 90 phút: quá 50% từ sau 10:45 (Q30)
                new SessionStatusRequest(802, SpaSessionStatus.COMPLETED));
        db.services(FakeSpaDb.clockAt("2026-10-22T14:00")).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(802, SpaSessionStatus.CANCELLED, "Spa không thực hiện được buổi"));
        SpaSession s = db.sessions.get(802);
        assertEquals("Cancelled", s.getSessionStatus());
        assertNull(s.getCompletedAt());
        assertNull(s.getOutcomeSource());
        assertEquals(0, s.getOutcomeByAccountId());
        assertEquals("ADMIN", s.getCancelledByRole());
        assertEquals(ADMIN, s.getCancelledByAccountId());
        assertEquals("OUTCOME_CORRECTION", s.getCancelReasonCode());
        assertEquals("Spa không thực hiện được buổi", s.getCancelReasonText());
        Object[] last = db.lineItems.get(db.lineItems.size() - 1);
        assertEquals(12, last[1]);
        assertEquals(0, new BigDecimal("-85.00").compareTo((BigDecimal) last[4]), "dòng phí âm triệt tiêu $85");
        assertTrue(db.audits.stream().anyMatch(a -> a.getDetails().contains("\"event\":\"SpaChargeReversed\"")));
        assertTrue(lastAudit(db).getDetails().contains("\"toStatus\":\"Cancelled\""));
    }

    @Test
    @DisplayName("TC-UNIT-045 Hiệu chỉnh buổi trong gói → Cancelled: trả lại credit của phòng, không có dòng phí")
    void correctIncludedToCancelledReturnsCredit() {
        FakeSpaDb db = db();
        db.s801();
        db.services(FakeSpaDb.clockAt("2026-10-21T11:45")).reception().closeSession(RECEPTION, 17,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        int before = db.services(at).reception().getStayPage(17).getRemainingTotal();
        db.services(at).therapist().correctOutcomeForAdmin(ADMIN,
                new OutcomeCorrectionRequest(801, SpaSessionStatus.CANCELLED, "Trị liệu viên nghỉ đột xuất"));
        assertEquals(before + 1, db.services(at).reception().getStayPage(17).getRemainingTotal());
        assertTrue(db.lineItems.isEmpty());
    }

    @Test
    @DisplayName("TC-UNIT-045 Folio đã đóng → M3-011, buổi trả phí giữ nguyên trạng thái đã đóng")
    void correctToCancelledNeedsOpenFolio() {
        FakeSpaDb db = db();
        db.session(810, 18, 1004, 15, 22, 32, "2026-10-21T13:00", true);   // phòng 18: folio Finalized
        db.services(FakeSpaDb.clockAt("2026-10-21T13:25")).therapist().markSessionStatus(22,   // 45 phút: quá 50% từ sau 13:22:30 (Q30)
                new SessionStatusRequest(810, SpaSessionStatus.COMPLETED));
        assertEquals("M3-011", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T15:00")).therapist()
                .correctOutcomeForAdmin(ADMIN, new OutcomeCorrectionRequest(810, SpaSessionStatus.CANCELLED,
                        "lý do"))));
        assertEquals("Completed", db.sessions.get(810).getSessionStatus());
        assertEquals("THERAPIST", db.sessions.get(810).getOutcomeSource());
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-046
    @Test
    @DisplayName("TC-UNIT-046 Bảng hiệu chỉnh: chỉ Completed / No-Show đi được sang trạng thái khác (gồm Cancelled)")
    void correctionMatrix() {
        assertTrue(SpaSessionStatus.COMPLETED.canCorrectTo(SpaSessionStatus.NO_SHOW));
        assertTrue(SpaSessionStatus.COMPLETED.canCorrectTo(SpaSessionStatus.CANCELLED));
        assertTrue(SpaSessionStatus.NO_SHOW.canCorrectTo(SpaSessionStatus.COMPLETED));
        assertFalse(SpaSessionStatus.COMPLETED.canCorrectTo(SpaSessionStatus.COMPLETED));
        assertFalse(SpaSessionStatus.COMPLETED.canCorrectTo(SpaSessionStatus.SCHEDULED));
        assertFalse(SpaSessionStatus.SCHEDULED.canCorrectTo(SpaSessionStatus.COMPLETED));
        assertFalse(SpaSessionStatus.CANCELLED.canCorrectTo(SpaSessionStatus.COMPLETED));
        assertFalse(SpaSessionStatus.COMPLETED.canCorrectTo(null));
        // Bảng chuyển tiếp thường không đổi: trạng thái kết thúc vẫn kết thúc
        assertFalse(SpaSessionStatus.COMPLETED.canTransitionTo(SpaSessionStatus.NO_SHOW));
    }

    @Test
    @DisplayName("TC-UNIT-046 Nhãn \"Đóng bởi\" (SpaOutcome) VI/EN; chỉ ba nguồn đóng là người, không có nguồn hệ thống")
    void outcomeLabels() {
        SpaI18n.set(SpaI18n.VI);
        assertEquals("Lễ tân Rita", SpaOutcome.of("RECEPTION", "Rita", null, null).getLabel());
        assertEquals("Admin · Boss", SpaOutcome.of("ADMIN", "Boss", null, null).getLabel());
        assertEquals("", SpaOutcome.none().getLabel());
        assertFalse(SpaOutcome.of(" ", "Rita", null, null).isKnown());
        assertEquals("", SpaOutcome.of("ADMIN", "Boss", null, null).getNotice(), "Admin đóng thường: không có thông báo");
        SpaI18n.set(SpaI18n.EN);
        assertEquals("Front desk · Rita", SpaOutcome.of("RECEPTION", "Rita", null, null).getLabel());
        assertEquals("Therapist Maya", SpaOutcome.of("THERAPIST", "Maya", null, null).getLabel());
    }
}
