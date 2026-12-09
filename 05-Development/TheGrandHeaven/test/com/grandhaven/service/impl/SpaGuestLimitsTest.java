package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RR-LH-1 — hai giới hạn chống lạm dụng khi cả đoàn dùng chung một tài khoản (chỉ áp cho khách tự thao tác):
 * <ul>
 *   <li>khách tự đặt tối đa {@code spa.guest.maxSessionsPerDay} buổi / người / ngày (M3-024);</li>
 *   <li>khách tự huỷ tối đa {@code max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay ×
 *       số người)} lần / phòng / ngày, tính theo ngày huỷ (M3-025).</li>
 * </ul>
 * Lễ tân không bị giới hạn.
 */
class SpaGuestLimitsTest {

    private static final int RECEPTION = 301;

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    private static SpaSessionService guest(FakeSpaDb db, Clock clock) {
        return db.services(clock).guest();
    }

    /** Buổi trả phí có sẵn của một người: therapist / phòng không dùng khi đặt mới nên không gây chồng lấn. */
    private static SpaSession existing(FakeSpaDb db, int id, int recipient, String start) {
        return db.session(id, 17, recipient, 14, 23, 34, start, true);
    }

    private static long active(FakeSpaDb db, int recipient, String day) {
        return db.sessions.values().stream()
                .filter(s -> s.getRecipientGuestProfileId() == recipient
                        && s.getSessionDate().toString().equals(day) && !"Cancelled".equals(s.getSessionStatus()))
                .count();
    }

    // ------------------------------------------------------------- giới hạn đặt

    @Test
    @DisplayName("Khách tự đặt: buổi thứ 4 cùng ngày của một người → M3-024; buổi đã huỷ không tính; người khác / ngày khác vẫn đặt")
    void fourthSessionSameDayBlocked() {
        FakeSpaDb db = FakeSpaDb.fixture();
        existing(db, 901, 1002, "2026-10-22T14:00");
        existing(db, 902, 1002, "2026-10-22T15:30");
        existing(db, 903, 1002, "2026-10-22T17:00").setSessionStatus("Cancelled");
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());

        // buổi thứ 3 (buổi đã huỷ không tính) → được
        g.bookIncludedSession(1002, 102, new SpaBookingRequest(11, LocalDateTime.parse("2026-10-22T10:00"), 22, null));
        assertEquals(3, active(db, 1002, "2026-10-22"));
        int inserts = db.countCalls("insert");

        // buổi thứ 4 (trả phí cũng tính) → M3-024, không ghi gì
        assertEquals("M3-024", code(() -> g.bookPaidSession(1002, 102, new PaidSpaBookingRequest(14,
                LocalDateTime.parse("2026-10-22T11:30"), 22, null, PaymentMode.ROOM))));
        assertEquals(inserts, db.countCalls("insert"));
        assertEquals(0, db.countCalls("insertCharge"));
        assertTrue(db.calls.contains("rollback"));
        assertEquals(3, active(db, 1002, "2026-10-22"));
        // đếm SAU khi đã khoá người nhận
        assertTrue(db.indexOfCall("lockGuestProfile:1002") < db.indexOfCall("countRecipientSessionsOnDate:1002"));

        // người khác trong phòng vẫn đặt được cùng ngày
        g.bookIncludedSession(1002, 102, new SpaBookingRequest(13, LocalDateTime.parse("2026-10-22T11:30"), 22, null,
                17, 1003, null));
        assertEquals(1, active(db, 1003, "2026-10-22"));
        // cùng người, ngày khác vẫn đặt được
        g.bookIncludedSession(1002, 102, new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null));
        assertEquals(1, active(db, 1002, "2026-10-21"));
    }

    @Test
    @DisplayName("Khách đổi lịch: đổi giờ trong cùng ngày đã đủ 3 buổi được; đổi sang ngày đã đủ 3 buổi → M3-024")
    void rescheduleRespectsDailyLimit() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s802();                                                   // 1002, 22/10 10:00
        existing(db, 901, 1002, "2026-10-22T14:00");
        existing(db, 902, 1002, "2026-10-22T15:30");
        existing(db, 911, 1002, "2026-10-21T17:00");
        existing(db, 912, 1002, "2026-10-21T18:30");
        existing(db, 913, 1002, "2026-10-21T20:00");
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());

        g.rescheduleSession(1002, 102, new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T11:00"), 22));
        assertEquals(LocalDateTime.parse("2026-10-22T11:00"), db.sessions.get(802).getStartTime());

        assertEquals("M3-024", code(() -> g.rescheduleSession(1002, 102,
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-21T13:00"), 22))));
        assertEquals(LocalDateTime.parse("2026-10-22T11:00"), db.sessions.get(802).getStartTime());
        assertEquals(1, db.countCalls("updateSchedule"));
    }

    @Test
    @DisplayName("Lễ tân đặt buổi thứ 4 trong ngày cho khách → được (lễ tân không bị giới hạn)")
    void receptionNotLimitedOnBooking() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.accountNames.put(RECEPTION, "Robert Desk");
        existing(db, 901, 1002, "2026-10-22T14:00");
        existing(db, 902, 1002, "2026-10-22T15:30");
        existing(db, 903, 1002, "2026-10-22T17:00");
        db.services(FakeSpaDb.clockBase()).reception().bookExtraSession(RECEPTION,
                new ExtraSpaBookingRequest(17, 1002, 14, LocalDateTime.parse("2026-10-22T10:00"), 22, PaymentMode.ROOM));
        assertEquals(4, active(db, 1002, "2026-10-22"));
        assertEquals(0, db.countCalls("countRecipientSessionsOnDate"));
    }

    @Test
    @DisplayName("spa.guest.maxSessionsPerDay = 0 → không giới hạn")
    void dailyLimitCanBeTurnedOff() {
        FakeSpaDb db = FakeSpaDb.fixture();
        existing(db, 901, 1002, "2026-10-22T14:00");
        existing(db, 902, 1002, "2026-10-22T15:30");
        existing(db, 903, 1002, "2026-10-22T17:00");
        SpaSchedulingPolicy off = SpaSchedulingPolicy.fromParams(Map.of("spa.guest.maxSessionsPerDay", "0")::get);
        SpaServiceFactory.create(db.daos(), off, db.connections(), FakeSpaDb.clockBase()).guest()
                .bookIncludedSession(1002, 102,
                        new SpaBookingRequest(11, LocalDateTime.parse("2026-10-22T10:00"), 22, null));
        assertEquals(4, active(db, 1002, "2026-10-22"));
    }

    // ------------------------------------------------------------- giới hạn huỷ

    /** Bốn buổi còn xa (23/10) của phòng 17 và một buổi của phòng 18. */
    private static FakeSpaDb cancelFixture() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.accountNames.put(RECEPTION, "Robert Desk");
        db.session(901, 17, 1002, 11, 21, 31, "2026-10-23T09:00", false);
        db.session(902, 17, 1003, 11, 21, 31, "2026-10-23T10:30", false);
        db.session(903, 17, 1002, 11, 21, 31, "2026-10-23T12:00", false);
        db.session(904, 17, 1002, 11, 21, 31, "2026-10-23T14:00", false);
        db.session(905, 18, 1004, 11, 21, 32, "2026-10-23T09:00", false);
        return db;
    }

    @Test
    @DisplayName("Khách tự huỷ: phòng 1–2 người được 2 lần / ngày (tính cả buổi của người khác cùng phòng); lần 3 → M3-025")
    void guestCancelQuotaPerRoom() {
        FakeSpaDb db = cancelFixture();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.cancelSession(1002, 102, 901);
        g.cancelSession(1002, 102, 902);                             // buổi của 1003, cùng phòng → tính chung
        assertEquals("M3-025", code(() -> g.cancelSession(1002, 102, 903)));
        assertEquals("Scheduled", db.sessions.get(903).getSessionStatus());
        assertTrue(db.calls.contains("rollback"));
        // phòng khác có hạn mức riêng
        guest(db, FakeSpaDb.clockBase()).cancelSession(1004, 104, 905);
        assertEquals("Cancelled", db.sessions.get(905).getSessionStatus());
        // lễ tân vẫn huỷ được
        db.services(FakeSpaDb.clockBase()).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(903, "Khách đổi ý"));
        assertEquals("Cancelled", db.sessions.get(903).getSessionStatus());
    }

    @Test
    @DisplayName("Khách tự huỷ: tính theo ngày huỷ — 23:59 còn bị chặn, 00:00 hôm sau huỷ lại được")
    void guestCancelQuotaResetsAtMidnight() {
        FakeSpaDb db = cancelFixture();
        guest(db, FakeSpaDb.clockAt("2026-10-20T09:00")).cancelSession(1002, 102, 901);
        guest(db, FakeSpaDb.clockAt("2026-10-20T15:00")).cancelSession(1002, 102, 902);
        assertEquals("M3-025", code(() -> guest(db, FakeSpaDb.clockAt("2026-10-20T23:59")).cancelSession(1002, 102, 903)));
        guest(db, FakeSpaDb.clockAt("2026-10-21T00:00")).cancelSession(1002, 102, 903);
        assertEquals("Cancelled", db.sessions.get(903).getSessionStatus());
    }

    @Test
    @DisplayName("Lễ tân huỷ không tính vào lượt tự huỷ của khách")
    void receptionCancelsNotCounted() {
        FakeSpaDb db = cancelFixture();
        db.services(FakeSpaDb.clockBase()).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(901, "Khách đổi ý"));
        db.services(FakeSpaDb.clockBase()).reception().cancelSession(RECEPTION,
                new ReceptionCancelRequest(902, "Khách đổi ý"));
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.cancelSession(1002, 102, 903);
        g.cancelSession(1002, 102, 904);
        assertEquals("Cancelled", db.sessions.get(904).getSessionStatus());
    }

    @Test
    @DisplayName("Phòng 3 người: 1 lần / người → 3 lần / ngày; lần 4 → M3-025")
    void guestCancelQuotaScalesWithGuests() {
        FakeSpaDb db = cancelFixture();
        db.guestCounts.put(17, 3);
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.cancelSession(1002, 102, 901);
        g.cancelSession(1002, 102, 902);
        g.cancelSession(1002, 102, 903);
        assertEquals("M3-025", code(() -> g.cancelSession(1002, 102, 904)));
        assertEquals("Scheduled", db.sessions.get(904).getSessionStatus());
    }

    // ------------------------------------------------------------- số lần còn lại (hộp xác nhận)

    @Test
    @DisplayName("Hộp xác nhận: số buổi còn đặt được theo người + ngày; số lần còn huỷ hôm nay theo phòng")
    void remainingCountsForConfirmDialogs() {
        FakeSpaDb db = cancelFixture();
        existing(db, 921, 1002, "2026-10-22T14:00");
        existing(db, 922, 1002, "2026-10-22T15:30");
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals(1, g.guestSessionsLeftOnDate(1002, 17, 1002, java.time.LocalDate.parse("2026-10-22")));
        assertEquals(3, g.guestSessionsLeftOnDate(1002, 17, 1003, java.time.LocalDate.parse("2026-10-22")));
        assertEquals("M3-002", code(() -> g.guestSessionsLeftOnDate(1004, 17, 1002,
                java.time.LocalDate.parse("2026-10-22"))));   // khách phòng khác không xem được

        assertEquals(Map.of(17, 2, 18, 2), g.guestCancelsLeftToday(java.util.List.of(17, 18, 99)));
        g.cancelSession(1002, 102, 901);
        assertEquals(1, g.guestCancelsLeftToday(java.util.List.of(17)).get(17));
        g.cancelSession(1002, 102, 902);
        assertEquals(0, g.guestCancelsLeftToday(java.util.List.of(17)).get(17));
    }

    // ------------------------------------------------------------- tham số

    @Test
    @DisplayName("Tham số mặc định 3 / 1 / 2; hạn mức huỷ = max(tối thiểu, mỗi người × số người); 0 = tắt; số âm bị từ chối")
    void policyParams() {
        SpaSchedulingPolicy p = SpaSchedulingPolicy.defaults();
        assertEquals(3, p.maxSessionsPerDay());
        assertEquals(1, p.maxCancelsPerPersonPerDay());
        assertEquals(2, p.minCancelsPerRoomPerDay());
        assertEquals(2, p.guestCancelQuota(1));
        assertEquals(2, p.guestCancelQuota(2));
        assertEquals(3, p.guestCancelQuota(3));
        assertEquals(5, p.guestCancelQuota(5));
        assertEquals(Integer.MAX_VALUE, SpaSchedulingPolicy.fromParams(
                Map.of("spa.guest.maxCancelsPerPersonPerDay", "0")::get).guestCancelQuota(4));
        assertThrows(IllegalStateException.class, () -> SpaSchedulingPolicy.fromParams(
                Map.of("spa.guest.maxSessionsPerDay", "-1")::get));
        assertFalse(SpaSchedulingPolicy.fromParams(Map.of("spa.guest.minCancelsPerRoomPerDay", "4")::get)
                .guestCancelQuota(3) < 4);
    }
}
