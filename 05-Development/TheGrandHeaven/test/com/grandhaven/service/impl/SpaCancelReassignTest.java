package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.StaffCancelRequest;
import com.grandhaven.dto.response.SpaCancelInfo;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.dto.response.TherapistChoiceDto;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.SpaSession;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCrypto;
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
 * TC-UNIT-047…052 — gói B (2026-11-02): nhân viên huỷ buổi và đổi therapist.
 *
 * <ul>
 *   <li>Therapist huỷ buổi CỦA MÌNH tới hết giờ kết thúc (M3-022 sau đó); lý do từ danh sách cố định; ghi chú riêng
 *       được mã hoá.</li>
 *   <li>Admin huỷ tới hết giờ kết thúc, lý do bắt buộc; lễ tân huỷ trước giờ bắt đầu, có mã lý do.</li>
 *   <li>Hoàn lại toàn bộ: buổi trong gói không còn tính vào hạn mức, buổi trả phí ghi dòng phí âm (kể cả đã làm dở).</li>
 *   <li>Đổi therapist giữ nguyên giờ + phòng: chỉ trước giờ bắt đầu, người mới trong ca và rảnh (kể cả giờ nghỉ).</li>
 *   <li>Lịch trình khách hiện buổi do PHÍA SPA huỷ với nhãn trung tính; không lộ lý do nội bộ / ghi chú.</li>
 * </ul>
 * Buổi mẫu: 801 = 21/10 10:00–11:00 (trong gói, therapist 21, phòng 17); 802 = 22/10 10:00–11:30 trả phí $85
 * (therapist 22, folio 12 mở); 805 = 22/10 12:00–13:00 trong gói (therapist 22).
 */
class SpaCancelReassignTest {

    private static final int ADMIN = 99;
    private static final int RECEPTION = 301;

    @BeforeEach
    @AfterEach
    void reset() {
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

    // ------------------------------------------------------------------------------------------- TC-UNIT-047
    @Test
    @DisplayName("TC-UNIT-047 Therapist huỷ buổi của mình khi đang diễn ra: ghi THERAPIST + mã lý do, ghi chú mã hoá")
    void therapistCancelsOwnSessionUntilEnd() {
        FakeSpaDb db = db();
        db.s801();
        Clock at = FakeSpaDb.clockAt("2026-10-21T10:20");   // đã bắt đầu — phát hiện chống chỉ định khi khách tới
        assertTrue(db.services(at).therapist().getSessionDetail(21, 801).getSession().isCanCancel());
        db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, SpaCancelInfo.UNSAFE_TO_PERFORM, "  Skin rash on the back  "));
        SpaSession s = db.sessions.get(801);
        assertEquals("Cancelled", s.getSessionStatus());
        assertEquals("THERAPIST", s.getCancelledByRole());
        assertEquals(21, s.getCancelledByAccountId());
        assertEquals("UNSAFE_TO_PERFORM", s.getCancelReasonCode());
        assertNull(s.getCancelReasonText(), "therapist không có lý do công khai — chỉ ghi chú riêng");
        assertEquals(LocalDateTime.parse("2026-10-21T10:20"), s.getCancelledAt());
        assertTrue(s.getCancelNote().startsWith("v1:"), "ghi chú riêng được mã hoá như notes");
        assertEquals("Skin rash on the back", SpaCrypto.decrypt(s.getCancelNote()));
        assertTrue(db.lineItems.isEmpty(), "buổi trong gói không có dòng phí");
        AuditLog audit = lastAudit(db);
        assertEquals(21, audit.getAccountId());
        assertTrue(audit.getDetails().contains("\"event\":\"SpaSessionCancelled\""));
        assertTrue(audit.getDetails().contains("\"reasonCode\":\"UNSAFE_TO_PERFORM\""));
        assertFalse(audit.getDetails().contains("Skin rash"), "audit không chứa ghi chú (có thể là dữ liệu sức khoẻ)");
    }

    @Test
    @DisplayName("TC-UNIT-047 Therapist: hết giờ kết thúc → M3-022; buổi của người khác → M3-003; mã / ghi chú sai → M3-001")
    void therapistCancelGuards() {
        FakeSpaDb db = db();
        db.s801();
        StaffCancelRequest ok = new StaffCancelRequest(801, SpaCancelInfo.THERAPIST_UNAVAILABLE, null);
        assertEquals("M3-022", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:00")).therapist()
                .cancelByTherapist(21, ok)), "chạm giờ kết thúc là hết quyền huỷ");
        assertFalse(db.services(FakeSpaDb.clockAt("2026-10-21T11:00")).therapist().getSessionDetail(21, 801)
                .getSession().isCanCancel());
        Clock at = FakeSpaDb.clockAt("2026-10-21T09:00");
        assertEquals("M3-003", code(() -> db.services(at).therapist().cancelByTherapist(22, ok)));
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, SpaCancelInfo.GUEST_REQUEST, null))), "khách yêu cầu → lễ tân huỷ");
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, "FOO", null))));
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, null, null))));
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, SpaCancelInfo.OTHER, "x".repeat(501)))));
        assertEquals("Scheduled", db.sessions.get(801).getSessionStatus());
        assertTrue(db.audits.stream().noneMatch(a -> a.getDetails().contains("SpaSessionCancelled")),
                "bị từ chối thì không ghi audit huỷ (trang chi tiết có ghi audit xem hồ sơ — BR-03)");
        // Không ghi chú → cột cancel_note để NULL
        db.services(at).therapist().cancelByTherapist(21, ok);
        assertNull(db.sessions.get(801).getCancelNote());
    }

    @Test
    @DisplayName("TC-UNIT-048 Buổi trả phí bị huỷ khi đã làm dở: hoàn lại toàn bộ bằng dòng phí âm vào folio")
    void paidSessionFullRefund() {
        FakeSpaDb db = db();
        db.s802();   // 22/10 10:00–11:30, $85, therapist 22
        db.services(FakeSpaDb.clockAt("2026-10-22T10:50")).therapist().cancelByTherapist(22,
                new StaffCancelRequest(802, SpaCancelInfo.OPERATIONAL_ISSUE, null));
        assertEquals("Cancelled", db.sessions.get(802).getSessionStatus());
        assertEquals(2, db.lineItems.size());
        Object[] last = db.lineItems.get(1);
        assertEquals(12, last[1]);
        assertEquals(0, new BigDecimal("-85.00").compareTo((BigDecimal) last[4]));
    }

    @Test
    @DisplayName("TC-UNIT-048 Buổi trong gói bị huỷ: không còn tính vào hạn mức của phòng")
    void includedCreditReturned() throws Exception {
        FakeSpaDb db = db();
        db.s801();
        assertEquals(1, db.daos().spaSessionDao().countIncludedUsed(null, 17));
        db.services(FakeSpaDb.clockAt("2026-10-21T10:10")).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, SpaCancelInfo.THERAPIST_UNAVAILABLE, null));
        assertEquals(0, db.daos().spaSessionDao().countIncludedUsed(null, 17));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-049
    @Test
    @DisplayName("TC-UNIT-049 Admin huỷ (workspace Therapist): lý do bắt buộc, ghi ADMIN; hết giờ kết thúc → M3-022")
    void adminCancel() {
        FakeSpaDb db = db();
        db.s801();
        Clock at = FakeSpaDb.clockAt("2026-10-21T10:30");
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelForAdmin(ADMIN,
                new StaffCancelRequest(801, SpaCancelInfo.GUEST_REQUEST, "   "))));
        assertEquals("M3-001", code(() -> db.services(at).therapist().cancelForAdmin(ADMIN,
                new StaffCancelRequest(801, SpaCancelInfo.OUTCOME_CORRECTION, "x"))), "mã dành cho hiệu chỉnh");
        assertEquals("M3-003", code(() -> db.services(at).therapist().cancelForAdmin(ADMIN,
                new StaffCancelRequest(999, SpaCancelInfo.OTHER, "x"))));
        assertEquals("M3-022", code(() -> db.services(FakeSpaDb.clockAt("2026-10-21T11:00")).therapist()
                .cancelForAdmin(ADMIN, new StaffCancelRequest(801, SpaCancelInfo.OTHER, "late"))));
        assertTrue(db.services(at).therapist().getSessionDetailForAdmin(ADMIN, 801).getSession().isCanCancel());
        // BR-03: tài khoản không phải Admin gọi thẳng luồng Admin → M3-004, buổi giữ nguyên (kiểm tra lại trong SQL)
        assertEquals("M3-004", code(() -> db.services(at).therapist().cancelForAdmin(22,
                new StaffCancelRequest(801, SpaCancelInfo.GUEST_REQUEST, "Khách gọi điện xin huỷ"))));
        assertEquals("Scheduled", db.sessions.get(801).getSessionStatus());
        assertTrue(db.audits.stream().noneMatch(a -> a.getDetails().contains("SpaSessionCancelled")));

        db.services(at).therapist().cancelForAdmin(ADMIN,
                new StaffCancelRequest(801, SpaCancelInfo.GUEST_REQUEST, "Khách gọi điện xin huỷ"));
        assertTrue(db.calls.contains("requireAdminAccess:" + ADMIN));
        SpaSession s = db.sessions.get(801);
        assertEquals("Cancelled", s.getSessionStatus());
        assertEquals("ADMIN", s.getCancelledByRole());
        assertEquals(ADMIN, s.getCancelledByAccountId());
        assertEquals("GUEST_REQUEST", s.getCancelReasonCode());
        assertEquals("Khách gọi điện xin huỷ", s.getCancelReasonText());
        assertNull(s.getCancelNote());
        assertEquals(ADMIN, lastAudit(db).getAccountId());
        // Đã huỷ → không còn trong workspace Admin, huỷ lại báo M3-003
        assertEquals("M3-003", code(() -> db.services(at).therapist().cancelForAdmin(ADMIN,
                new StaffCancelRequest(801, SpaCancelInfo.OTHER, "again"))));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-050
    @Test
    @DisplayName("TC-UNIT-050 Lễ tân huỷ: mã lý do (thiếu → OTHER, sai → M3-001), vai trò RECEPTION; Admin ở màn lễ tân → ADMIN")
    void receptionCancelWithCode() {
        FakeSpaDb db = db();
        db.s805();
        db.session(806, 17, 1003, 11, 21, 31, "2026-10-22T17:00", false);
        db.session(807, 17, 1002, 13, 25, 33, "2026-10-22T14:00", false);
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        assertEquals("M3-001", code(() -> db.services(at).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(805, "x", "FOO", false))));
        assertEquals("M3-001", code(() -> db.services(at).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(805, "x", SpaCancelInfo.OUTCOME_CORRECTION, false))));

        db.services(at).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(805, "Trị liệu viên báo ốm", SpaCancelInfo.THERAPIST_UNAVAILABLE, false));
        assertEquals("RECEPTION", db.sessions.get(805).getCancelledByRole());
        assertEquals("THERAPIST_UNAVAILABLE", db.sessions.get(805).getCancelReasonCode());
        assertEquals("Trị liệu viên báo ốm", db.sessions.get(805).getCancelReasonText());

        db.services(at).reception().cancelSession(RECEPTION, new ReceptionCancelRequest(806, "Khách đổi ý"));
        assertEquals("OTHER", db.sessions.get(806).getCancelReasonCode(), "form cũ không gửi mã → OTHER");

        db.services(at).reception().cancelSession(ADMIN,
                new ReceptionCancelRequest(807, "Admin huỷ hộ", SpaCancelInfo.GUEST_REQUEST, true));
        assertEquals("ADMIN", db.sessions.get(807).getCancelledByRole());
        assertEquals(ADMIN, db.sessions.get(807).getCancelledByAccountId());
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-051
    @Test
    @DisplayName("TC-UNIT-051 Đổi therapist: giữ nguyên giờ + phòng, audit người cũ / mới; danh sách người đổi được")
    void reassignSuccessAndOptions() {
        FakeSpaDb db = db();
        db.s805();   // 22/10 12:00–13:00, therapist 22, phòng 32
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        StaySessionDto before = db.services(at).reception().getStayPage(17).getUpcomingSessions().get(0);
        assertEquals(22, before.getTherapistAccountId());
        assertTrue(before.getReassignOptions().isEmpty(), "22/10 không ai khác trong ca phủ 12:00–13:00");

        db.shift(25, "2026-10-22T11:00", "2026-10-22T16:00", true);   // Lan Tran vào ca phủ buổi
        List<TherapistChoiceDto> options = db.services(at).reception().getStayPage(17).getUpcomingSessions().get(0)
                .getReassignOptions();
        assertEquals(List.of(25), options.stream().map(TherapistChoiceDto::getAccountId).toList());
        assertEquals("Lan Tran", options.get(0).getName());

        db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 25, false);
        SpaSession s = db.sessions.get(805);
        assertEquals(25, s.getTherapistAccountId());
        assertEquals(LocalDateTime.parse("2026-10-22T12:00"), s.getStartTime());
        assertEquals(32, s.getTreatmentRoomId());
        assertEquals("Scheduled", s.getSessionStatus());
        AuditLog audit = lastAudit(db);
        assertEquals(RECEPTION, audit.getAccountId());
        assertTrue(audit.getDetails().contains("\"event\":\"SpaSessionTherapistReassigned\""));
        assertTrue(audit.getDetails().contains("\"oldTherapistAccountId\":22"));
        assertTrue(audit.getDetails().contains("\"newTherapistAccountId\":25"));
        assertTrue(audit.getDetails().contains("\"by\":\"RECEPTION\""));
        // Lịch của therapist mới có buổi, therapist cũ thì không
        assertEquals(List.of(805), db.services(at).therapist().findUpcomingForTherapist(25).stream()
                .map(TherapistSessionResponse::getSessionId).toList());
        assertTrue(db.services(at).therapist().findUpcomingForTherapist(22).isEmpty());
    }

    @Test
    @DisplayName("TC-UNIT-051 Đổi therapist bị từ chối: trùng người, khác phòng, đã bắt đầu, ngoài ca, bận, không hợp lệ")
    void reassignGuards() {
        FakeSpaDb db = db();
        db.s805();
        Clock at = FakeSpaDb.clockAt("2026-10-21T15:00");
        assertEquals("M3-001", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 22, false)));
        assertEquals("M3-001", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 0, false)));
        assertEquals("M3-003", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 18, 805, 25, false)));
        assertEquals("M3-010", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 25, false)),
                "ca 12:30–17:30 không phủ 12:00");
        assertEquals("M3-010", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 21, false)),
                "ca 22/10 của 21 không sẵn sàng");
        assertEquals("M3-007", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 23, false)),
                "tài khoản therapist đã khoá");
        db.shift(25, "2026-10-22T11:00", "2026-10-22T16:00", true);
        db.session(820, 18, 1004, 15, 25, 31, "2026-10-22T13:10", false);   // 25 bận 13:10 — trong 15' nghỉ
        assertEquals("M3-007", code(() -> db.services(at).reception().reassignTherapist(RECEPTION, 17, 805, 25, false)));
        assertTrue(db.services(at).reception().getStayPage(17).getUpcomingSessions().get(0).getReassignOptions()
                .isEmpty(), "người bận (kể cả giờ nghỉ) không có trong danh sách");
        db.sessions.remove(820);
        assertEquals("M3-009", code(() -> db.services(FakeSpaDb.clockAt("2026-10-22T12:00")).reception()
                .reassignTherapist(RECEPTION, 17, 805, 25, false)), "đã tới giờ bắt đầu");
        assertEquals(22, db.sessions.get(805).getTherapistAccountId());
        assertTrue(db.audits.isEmpty());
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-052
    @Test
    @DisplayName("TC-UNIT-052 Lịch trình khách: hiện buổi do spa huỷ với nhãn trung tính; buổi khách tự huỷ thì ẩn")
    void itineraryShowsSpaCancellationNeutrally() {
        SpaI18n.set(SpaI18n.VI);
        FakeSpaDb db = db();
        db.s805();
        SpaSession byGuest = db.session(806, 17, 1002, 11, 21, 31, "2026-10-22T17:00", false);
        byGuest.setSessionStatus("Cancelled");
        byGuest.setCancelledByRole("GUEST");
        byGuest.setCancelReasonCode("GUEST_REQUEST");
        db.s801();
        Clock at = FakeSpaDb.clockAt("2026-10-21T10:15");
        db.services(at).therapist().cancelByTherapist(21,
                new StaffCancelRequest(801, SpaCancelInfo.UNSAFE_TO_PERFORM, "Contraindication: fever"));
        db.services(at).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(805, "Maya nghỉ ốm đột xuất", SpaCancelInfo.THERAPIST_UNAVAILABLE, false));

        List<SpaSessionResponse> rows = db.services(at).guest().getStaySessions(1002, 11);
        assertEquals(List.of(801, 805), rows.stream().map(SpaSessionResponse::getSessionId).toList(),
                "buổi khách tự huỷ (806) không hiện");
        SpaSessionResponse r801 = rows.get(0);
        assertTrue(r801.isCancelledBySpa());
        assertFalse(r801.isCancellable());
        assertEquals("Spa không thể thực hiện liệu trình này cho bạn lúc này", r801.getCancel().getGuestLabel());
        SpaSessionResponse r805 = rows.get(1);
        assertEquals("Chuyên viên không thể phục vụ", r805.getCancel().getGuestLabel());
        // Không lộ chi tiết nội bộ ra phía khách
        for (SpaSessionResponse r : rows) {
            assertNull(r.getCancel().getReasonText());
            assertNull(r.getCancel().getActorName());
        }
        // Phía nhân viên vẫn đọc được lý do tự nhập (không bao giờ có ghi chú riêng của therapist)
        SpaCancelInfo staff = db.cancelInfo(db.sessions.get(805));
        assertEquals("Lễ tân Rita Reception", staff.getByLabel());
        assertEquals("Trị liệu viên không thể phục vụ (ốm, việc đột xuất) — Maya nghỉ ốm đột xuất",
                staff.getStaffLabel());
    }

    @Test
    @DisplayName("TC-UNIT-052 Buổi sắp tới của therapist (dùng cho cảnh báo khi khoá tài khoản): Scheduled, chưa kết thúc")
    void upcomingForTherapist() {
        FakeSpaDb db = db();
        db.s801();   // 21/10 10:00–11:00, therapist 21
        db.s803();   // 21/10 11:00–12:15, therapist 21
        db.session(830, 17, 1002, 11, 21, 31, "2026-10-24T09:00", false);
        db.s805();   // therapist 22
        Clock at = FakeSpaDb.clockAt("2026-10-21T11:00");   // 801 vừa kết thúc
        assertEquals(List.of(803, 830), db.services(at).therapist().findUpcomingForTherapist(21).stream()
                .map(TherapistSessionResponse::getSessionId).toList());
        db.sessions.get(830).setSessionStatus("Cancelled");
        assertEquals(List.of(803), db.services(at).therapist().findUpcomingForTherapist(21).stream()
                .map(TherapistSessionResponse::getSessionId).toList());
        assertTrue(db.services(at).therapist().findUpcomingForTherapist(25).isEmpty());
    }
}
