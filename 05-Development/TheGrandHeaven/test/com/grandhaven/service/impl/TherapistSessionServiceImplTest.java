package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.HealthInfoStatus;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.response.SessionDetailResponse;
import com.grandhaven.service.TherapistSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCrypto;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-017, TC-UNIT-018 — {@link TherapistSessionServiceImpl}. */
class TherapistSessionServiceImplTest {

    @Test
    void adminCanCompleteAnotherTherapistsSessionWithOwnAuditIdentity() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        TherapistSessionService service = svc(db, FakeSpaDb.clockAt("2026-10-21T15:00"));
        service.markSessionStatusForAdmin(99, new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        assertTrue(db.calls.contains("requireAdminAccess:99"));
        assertTrue(db.calls.stream().anyMatch(call -> call.startsWith("closeScheduledByStaff:801:Completed")));
        assertTrue(db.audits.stream().anyMatch(a -> a.getAccountId() == 99 && "UPDATE".equals(a.getAction())));
    }

    @Test
    void ordinaryStaffCannotUseAdminServiceToChangeAnotherTherapistsSession() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        TherapistSessionService service = svc(db, FakeSpaDb.clockAt("2026-10-21T15:00"));
        assertEquals("M3-004", code(() -> service.markSessionStatusForAdmin(22,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
        assertFalse(db.calls.stream().anyMatch(call -> call.startsWith("closeScheduledByStaff:")));
        assertTrue(db.audits.isEmpty());
    }

    private static TherapistSessionService svc(FakeSpaDb db, Clock clock) {
        return db.services(clock).therapist();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    // ---------------------------------------------------------------- TC-UNIT-017
    @Test
    @DisplayName("Demo: hoàn tất sớm trong ngày, giữ quyền therapist và không mở phiên ngày mai")
    void demoEarlyOutcome() {
        String original = System.getProperty("gh.spa.demoMode");
        try {
            System.setProperty("gh.spa.demoMode", "true");
            FakeSpaDb db = FakeSpaDb.fixture();
            db.s801();
            Clock beforeStart = FakeSpaDb.clockAt("2026-10-21T09:00");
            assertTrue(svc(db, beforeStart).getSessionDetail(21, 801).getSession().isCanMarkStatus());
            assertTrue(svc(db, beforeStart).getSessionDetail(21, 801).getSession().isCanComplete(), "demo bỏ qua quy tắc 50%");
            assertEquals("M3-003", code(() -> svc(db, beforeStart).markSessionStatus(22,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
            assertEquals("M3-009", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-20T09:00"))
                    .markSessionStatus(21, new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
            svc(db, beforeStart).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
            assertTrue(db.calls.contains("updateStatusByTherapist:801:Completed:2026-10-21T09:00"));
            assertTrue(db.audits.stream().anyMatch(a -> a.getDetails().contains("\"demoEarlyOutcome\":true")));
            assertFalse(svc(db, beforeStart).getSessionDetail(21, 801).getSession().isCanMarkStatus());
            assertEquals("M3-009", code(() -> svc(db, beforeStart).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
            System.setProperty("gh.spa.demoMode", "false");
            FakeSpaDb normalDb = FakeSpaDb.fixture();
            normalDb.s801();
            assertFalse(svc(normalDb, beforeStart).getSessionDetail(21, 801).getSession().isCanMarkStatus());
            assertEquals("M3-009", code(() -> svc(normalDb, beforeStart).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
        } finally {
            if (original == null) {
                System.clearProperty("gh.spa.demoMode");
            } else {
                System.setProperty("gh.spa.demoMode", original);
            }
        }
    }

    @Test
    @DisplayName("TC-UNIT-017 Chưa tới giờ → M3-009; từ giờ bắt đầu được; COMPLETED có completedAt, NO_SHOW không")
    void markStatus() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        assertEquals("M3-009", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-21T09:59")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
        assertEquals(0, db.countCalls("updateStatusByTherapist"));
        svc(db, FakeSpaDb.clockAt("2026-10-21T11:40")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        assertTrue(db.calls.contains("updateStatusByTherapist:801:Completed:2026-10-21T11:40"));

        FakeSpaDb db2 = FakeSpaDb.fixture();
        db2.s801();
        svc(db2, FakeSpaDb.clockAt("2026-10-21T10:00")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW));
        assertTrue(db2.calls.contains("updateStatusByTherapist:801:No-Show:null"));
    }

    @Test
    @DisplayName("TC-UNIT-017 CAS 0 dòng → M3-009; SCHEDULED/CANCELLED → M3-001; phiên của người khác → M3-003")
    void markStatusErrors() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        TherapistSessionService t = svc(db, FakeSpaDb.clockAt("2026-10-21T11:40"));
        t.markSessionStatus(21, new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW));
        // lan hai: phien khong con Scheduled → CAS cap nhat 0 dong
        assertEquals("M3-009", code(() -> t.markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
        assertEquals("M3-001", code(() -> t.markSessionStatus(21, new SessionStatusRequest(801, SpaSessionStatus.SCHEDULED))));
        assertEquals("M3-001", code(() -> t.markSessionStatus(21, new SessionStatusRequest(801, SpaSessionStatus.CANCELLED))));
        assertEquals("M3-003", code(() -> t.markSessionStatus(22, new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
    }

    // ---------------------------------------------------------------- TC-UNIT-018
    @Test
    @DisplayName("TC-UNIT-018 Không phải phiên của mình → M3-003, KHÔNG chạm hồ sơ, không audit")
    void blockedBeforeHealthAccess() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        assertEquals("M3-003", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-21T09:00")).getSessionDetail(22, 801)));
        assertEquals(0, db.countCalls("findPhysicalForTherapist"));   // Oracle: BR-03
        assertEquals(0, db.countCalls("countUnconsented"));
        assertEquals(0, db.audits.size());
    }

    @Test
    @DisplayName("Chi tiết buổi mở được trước ngày diễn ra: therapist thấy ngay hồ sơ sức khỏe đã đồng ý của khách")
    void detailOpensBeforeTheDay() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        SessionDetailResponse m = svc(db, FakeSpaDb.clockAt("2026-10-20T09:00")).getSessionDetail(21, 801);
        assertEquals(HealthInfoStatus.PROVIDED, m.getHealthStatus());
        assertEquals("Lower-back sensitivity", m.getPhysicalNotes().get(0).getConditionName());
        assertEquals("READ", db.audits.get(db.audits.size() - 1).getAction(), "vẫn ghi nhật ký truy cập");
    }

    @Test
    @DisplayName("TC-UNIT-018 healthStatus PROVIDED / NOT_CONSENTED / NONE; audit READ cùng connection, không lộ tên bệnh")
    void healthStatuses() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        db.s803();
        db.s804();
        Clock c = FakeSpaDb.clockAt("2026-10-21T09:00");
        SessionDetailResponse m = svc(db, c).getSessionDetail(21, 801);
        assertEquals(HealthInfoStatus.PROVIDED, m.getHealthStatus());
        assertEquals(1, m.getPhysicalNotes().size());
        assertEquals("Lower-back sensitivity", m.getPhysicalNotes().get(0).getConditionName());
        assertEquals("Prefers light pressure", m.getPhysicalNotes().get(0).getNote());
        String audit = db.audits.get(db.audits.size() - 1).getDetails();
        assertTrue(audit.contains("\"sessionId\":801") && audit.contains("\"records\":1"));
        assertFalse(audit.contains("Lower-back"));
        assertEquals("READ", db.audits.get(db.audits.size() - 1).getAction());
        // cung connection: hashCode connection o hai loi goi phai trung nhau
        String read = db.calls.get(db.indexOfCall("findPhysicalForTherapist:801"));
        String write = db.calls.get(db.indexOfCall("audit:READ"));
        assertEquals(read.substring(read.lastIndexOf(':')), write.substring(write.lastIndexOf(':')));
        assertTrue(db.indexOfCall("audit:READ") < db.calls.lastIndexOf("commit"));

        assertEquals(HealthInfoStatus.NOT_CONSENTED, svc(db, c).getSessionDetail(21, 804).getHealthStatus());
        SessionDetailResponse n = svc(db, c).getSessionDetail(21, 803);
        assertEquals(HealthInfoStatus.NONE, n.getHealthStatus());
        assertTrue(n.getPhysicalNotes().isEmpty());
        assertNull(n.getGuestRequestNote());                       // notes NULL → khong giai ma (L24)
    }

    @Test
    @DisplayName("TC-UNIT-018 Ghi chú của khách được giải mã; lỗi giải mã hoặc lỗi audit → M3-017 + rollback")
    void decryptAndFailures() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801().setNotes(SpaCrypto.encrypt("Please avoid peppermint oil"));
        Clock c = FakeSpaDb.clockAt("2026-10-21T09:00");
        assertEquals("Please avoid peppermint oil", svc(db, c).getSessionDetail(21, 801).getGuestRequestNote());

        db.sessions.get(801).setNotes("v1:not-valid-ciphertext");
        assertEquals("M3-017", code(() -> svc(db, c).getSessionDetail(21, 801)));
        assertTrue(db.calls.contains("rollback"));

        FakeSpaDb db2 = FakeSpaDb.fixture();
        db2.s801();
        db2.failOn.put("audit", new SQLException("FK", "23000", 547));
        assertEquals("M3-017", code(() -> svc(db2, c).getSessionDetail(21, 801)));
        assertTrue(db2.calls.contains("rollback"));
        assertFalse(db2.calls.contains("commit"));
    }

    @Test
    @DisplayName("UC13 bước 1: lịch trong ngày; nút đánh dấu chỉ bật từ giờ bắt đầu")
    void dailySchedule() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();
        db.s803();
        var list = svc(db, FakeSpaDb.clockAt("2026-10-21T10:30")).getDailySchedule(21,
                LocalDateTime.parse("2026-10-21T00:00").toLocalDate());
        assertEquals(2, list.size());
        assertTrue(list.get(0).isCanMarkStatus());
        assertFalse(list.get(1).isCanMarkStatus());
        // Q30: đúng 50% (10:30) nút "Khách không đến" bật nhưng "Hoàn thành" chưa
        assertFalse(list.get(0).isCanComplete());
        assertEquals("10:30", list.get(0).getCompleteAfterLabel());
        var later = svc(db, FakeSpaDb.clockAt("2026-10-21T10:31")).getDailySchedule(21,
                LocalDateTime.parse("2026-10-21T00:00").toLocalDate());
        assertTrue(later.get(0).isCanMarkStatus() && later.get(0).isCanComplete());
    }

    @Test
    @DisplayName("TC-UNIT-017 Q30: Hoàn thành chỉ khi quá 50% thời lượng (M3-023); Khách không đến từ giờ bắt đầu")
    void completeNeedsMoreThanHalf() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s801();   // 21/10 10:00-11:00 → mốc 10:30
        assertEquals("M3-009", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-21T09:59")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))), "trước giờ bắt đầu vẫn M3-009");
        for (String at : new String[] {"2026-10-21T10:00", "2026-10-21T10:29", "2026-10-21T10:30"}) {
            assertEquals("M3-023", code(() -> svc(db, FakeSpaDb.clockAt(at)).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))), at);
        }
        assertEquals(0, db.countCalls("updateStatusByTherapist"));
        assertEquals("M3-023", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-21T10:30:00")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))), "đúng 50% chưa đủ");
        svc(db, FakeSpaDb.clockAt("2026-10-21T10:30:01")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
        assertTrue(db.calls.contains("updateStatusByTherapist:801:Completed:2026-10-21T10:30:01"));
        assertTrue(db.audits.stream().anyMatch(a -> a.getDetails().contains("\"demoEarlyOutcome\":false")));

        // Buổi 90 phút (S802, therapist 22): mốc 10:45
        FakeSpaDb db2 = FakeSpaDb.fixture();
        db2.s802();
        assertEquals("M3-023", code(() -> svc(db2, FakeSpaDb.clockAt("2026-10-22T10:45")).markSessionStatus(22,
                new SessionStatusRequest(802, SpaSessionStatus.COMPLETED))));
        svc(db2, FakeSpaDb.clockAt("2026-10-22T10:46")).markSessionStatus(22,
                new SessionStatusRequest(802, SpaSessionStatus.COMPLETED));

        // Khách không đến: vẫn ghi được ngay từ giờ bắt đầu
        FakeSpaDb db3 = FakeSpaDb.fixture();
        db3.s801();
        svc(db3, FakeSpaDb.clockAt("2026-10-21T10:00")).markSessionStatus(21,
                new SessionStatusRequest(801, SpaSessionStatus.NO_SHOW));
        assertTrue(db3.calls.contains("updateStatusByTherapist:801:No-Show:null"));
    }

    @Test
    @DisplayName("Q30 Demo mode: Hoàn thành được ngay sau giờ bắt đầu (chưa quá 50%), audit ghi demoEarlyOutcome")
    void demoBypassesHalfRule() {
        String original = System.getProperty("gh.spa.demoMode");
        try {
            System.setProperty("gh.spa.demoMode", "true");
            FakeSpaDb db = FakeSpaDb.fixture();
            db.s801();
            svc(db, FakeSpaDb.clockAt("2026-10-21T10:10")).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED));
            assertTrue(db.audits.stream().anyMatch(a -> a.getDetails().contains("\"demoEarlyOutcome\":true")));
            System.setProperty("gh.spa.demoMode", "false");
            FakeSpaDb off = FakeSpaDb.fixture();
            off.s801();
            assertEquals("M3-023", code(() -> svc(off, FakeSpaDb.clockAt("2026-10-21T10:10")).markSessionStatus(21,
                    new SessionStatusRequest(801, SpaSessionStatus.COMPLETED))));
        } finally {
            if (original == null) {
                System.clearProperty("gh.spa.demoMode");
            } else {
                System.setProperty("gh.spa.demoMode", original);
            }
        }
    }
}
