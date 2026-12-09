package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.GuestSlotRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.dto.response.SlotDto;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.model.SpaSession;
import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaCouples;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC-UNIT-059 — Q14 (sửa 2026-11-15) + SYNC [S23]: Massage đôi đặt theo CẶP. Một lần đặt ghi hai buổi (hai người, hai
 * therapist, một phòng đôi, chung {@code couple_group_id}), trừ 2 buổi trong gói; buổi trả phí tính giá cho cả cặp
 * (chia đôi); huỷ / đổi lịch một người là huỷ / đổi cả cặp.
 */
class SpaCoupleBookingTest {

    private static final int COUPLES = 17;
    private static final int SUITE = 41;
    private static final LocalDateTime TEN = LocalDateTime.parse("2026-10-21T10:00");

    /** Phòng 17 (người đặt 1001, thành viên 1002, 1003) + Couples Massage 60′ / $90 cho cả cặp + phòng đôi. */
    private static FakeSpaDb couplesDb(int couplesQuota) {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.service(COUPLES, "Couples Massage", 60, "90.00", SpaCouples.CATEGORY, true);
        db.rooms.add(new TreatmentRoom(SUITE, "Serenity Suite", SpaCouples.CATEGORY, "Available", 2));
        db.shift(25, "2026-10-21T08:00", "2026-10-21T13:00", true);   // therapist thứ hai cho ca sáng 21/10
        db.packageIncluded.put(11, 6);
        List<SpaInclusion> inclusions = new ArrayList<>(db.inclusions.get(11));
        if (couplesQuota > 0) {
            inclusions.add(new SpaInclusion(COUPLES, couplesQuota, "Couples Massage", 60, new BigDecimal("90.00"),
                    SpaCouples.CATEGORY));
        }
        db.inclusions.put(11, inclusions);
        return db;
    }

    private static SpaSessionService guest(FakeSpaDb db) {
        return db.services(FakeSpaDb.clockBase()).guest();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    private static SpaBookingRequest pair(Integer partner, int partnerTherapist) {
        return new SpaBookingRequest(COUPLES, TEN, 21, null, 17, 1002, null, partner, partnerTherapist);
    }

    private static List<SpaSession> couple(FakeSpaDb db) {
        List<SpaSession> out = new ArrayList<>();
        for (SpaSession s : db.sessions.values()) {
            if (s.getSpaServiceId() == COUPLES) {
                out.add(s);
            }
        }
        return out;
    }

    @Test
    @DisplayName("TC-UNIT-059 Đặt cặp trong gói: 2 buổi, 2 người, 2 therapist, chung phòng đôi + couple_group_id")
    void bookIncludedPair() {
        FakeSpaDb db = couplesDb(2);
        SpaSessionResponse r = guest(db).bookIncludedSession(1002, 102, pair(1003, 25));
        List<SpaSession> rows = couple(db);
        assertEquals(2, rows.size());
        SpaSession first = db.sessions.get(r.getSessionId());
        SpaSession second = rows.get(0).getSessionId() == first.getSessionId() ? rows.get(1) : rows.get(0);
        assertEquals(1002, first.getRecipientGuestProfileId());
        assertEquals(1003, second.getRecipientGuestProfileId());
        assertEquals(21, first.getTherapistAccountId());
        assertEquals(25, second.getTherapistAccountId());
        assertEquals(SUITE, first.getTreatmentRoomId());
        assertEquals(SUITE, second.getTreatmentRoomId());
        assertEquals(first.getSessionId(), first.getCoupleGroupId());
        assertEquals(first.getSessionId(), second.getCoupleGroupId());
        assertFalse(first.isExtra());
        assertFalse(second.isExtra());
        assertEquals(0, db.countCalls("insertCharge"));
        // ADR-M3-001: một room_booking, hai hồ sơ theo thứ tự tăng dần, hai therapist, rồi phòng
        assertEquals(1, db.countCalls("lockRoomBooking"));
        assertTrue(db.indexOfCall("lockGuestProfile:1002") < db.indexOfCall("lockGuestProfile:1003"));
        assertTrue(db.indexOfCall("lockTherapist:21") < db.indexOfCall("lockTherapist:25"));
        assertTrue(db.indexOfCall("lockTherapist:25") < db.indexOfCall("lockTreatmentRoom:" + SUITE));
        assertTrue(db.calls.contains("commit"));
    }

    @Test
    @DisplayName("TC-UNIT-059 Massage đôi thiếu người thứ hai / trùng người → M3-026; người ngoài phòng → M3-014")
    void partnerIsRequired() {
        FakeSpaDb db = couplesDb(2);
        SpaSessionService g = guest(db);
        assertEquals("M3-026", code(() -> g.bookIncludedSession(1002, 102,
                new SpaBookingRequest(COUPLES, TEN, 21, null, 17, 1002, null))));
        assertEquals("M3-026", code(() -> g.bookIncludedSession(1002, 102, pair(1002, 25))));
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, pair(1004, 25))));
        assertEquals("M3-007", code(() -> g.bookIncludedSession(1002, 102, pair(1003, 21))));   // cùng therapist
        assertEquals("M3-001", code(() -> g.bookIncludedSession(1002, 102, pair(1003, 0))));    // thiếu therapist 2
        assertTrue(couple(db).isEmpty());
    }

    @Test
    @DisplayName("TC-UNIT-059 Phòng chỉ có một khách → M3-026 (cả khi tìm giờ)")
    void singleGuestRoomCannotBook() {
        FakeSpaDb db = couplesDb(2);
        db.members.put(17, new ArrayList<>());   // chỉ còn người đặt 1001
        SpaSessionService g = guest(db);
        assertEquals("M3-026", code(() -> g.findSlots(1001, new GuestSlotRequest(COUPLES, TEN.toLocalDate(),
                SpaBookingMode.INCLUDED, null, null, 17, 1001))));
        assertEquals("M3-026", code(() -> g.bookIncludedSession(1001, 101,
                new SpaBookingRequest(COUPLES, TEN, 21, null, 17, 1001, null, 1002, 25))));
    }

    @Test
    @DisplayName("TC-UNIT-059 Một lần đặt cặp dùng 2 buổi trong gói: còn 1 buổi cho Massage đôi → M3-006")
    void needsTwoCredits() {
        FakeSpaDb db = couplesDb(1);
        assertEquals("M3-006", code(() -> guest(db).bookIncludedSession(1002, 102, pair(1003, 25))));
        assertTrue(couple(db).isEmpty());
        assertTrue(db.calls.contains("rollback"));

        FakeSpaDb db2 = couplesDb(2);
        guest(db2).bookIncludedSession(1002, 102, pair(1003, 25));
        assertEquals(2, db2.sessions.values().stream().filter(s -> !s.isExtra()).count());
    }

    @Test
    @DisplayName("TC-UNIT-059 Buổi trả phí: $90 cho cả cặp → hai dòng phí $45 + $45, giá đóng băng trên từng buổi")
    void paidPairSplitsPrice() {
        FakeSpaDb db = couplesDb(0);
        guest(db).bookPaidSession(1002, 102, new PaidSpaBookingRequest(COUPLES, TEN, 21, null, PaymentMode.ROOM, 17,
                1002, null, 1003, 25));
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] line : db.lineItems) {
            assertEquals(0, new BigDecimal("45.00").compareTo((BigDecimal) line[4]));
            total = total.add((BigDecimal) line[4]);
        }
        assertEquals(2, db.lineItems.size());
        assertEquals(0, new BigDecimal("90.00").compareTo(total));
        for (SpaSession s : couple(db)) {
            assertTrue(s.isExtra());
            assertEquals(0, new BigDecimal("45.00").compareTo(s.getChargeAmount()));
        }
    }

    @Test
    @DisplayName("TC-UNIT-059 Phòng đôi đang có một buổi lẻ (dữ liệu cũ) → không xếp được cặp: M3-007")
    void suiteMustBeEmpty() {
        FakeSpaDb db = couplesDb(2);
        db.therapist(26, "Extra Therapist", true);
        db.shift(26, "2026-10-21T08:00", "2026-10-21T13:00", true);
        db.session(880, 18, 1004, COUPLES, 26, SUITE, "2026-10-21T10:00", false);
        assertEquals("M3-007", code(() -> guest(db).bookIncludedSession(1002, 102, pair(1003, 25))));
    }

    @Test
    @DisplayName("TC-UNIT-059 Huỷ một người là huỷ cả cặp; buổi trả phí ghi hai dòng phí âm; tính MỘT lần tự huỷ")
    void cancelOneCancelsBoth() throws java.sql.SQLException {
        FakeSpaDb db = couplesDb(0);
        SpaSessionResponse r = guest(db).bookPaidSession(1002, 102, new PaidSpaBookingRequest(COUPLES, TEN, 21, null,
                PaymentMode.ROOM, 17, 1002, null, 1003, 25));
        guest(db).cancelSession(1002, 102, r.getSessionId());
        for (SpaSession s : couple(db)) {
            assertEquals("Cancelled", s.getSessionStatus());
            assertEquals("GUEST", s.getCancelledByRole());
        }
        BigDecimal net = BigDecimal.ZERO;
        for (Object[] line : db.lineItems) {
            net = net.add((BigDecimal) line[4]);
        }
        assertEquals(4, db.lineItems.size());
        assertEquals(0, BigDecimal.ZERO.compareTo(net));
        assertEquals(1, db.daos().spaSessionDao().countGuestCancelsBetween(null, 17,
                LocalDateTime.parse("2026-10-20T00:00"), LocalDateTime.parse("2026-10-21T00:00")));
    }

    @Test
    @DisplayName("TC-UNIT-059 Lễ tân huỷ buổi của người thứ hai → cả cặp bị huỷ")
    void receptionCancelsPair() {
        FakeSpaDb db = couplesDb(2);
        SpaSessionResponse r = guest(db).bookIncludedSession(1002, 102, pair(1003, 25));
        int partnerId = db.sessions.get(r.getSessionId()).getCoupleGroupId() == r.getSessionId()
                ? couple(db).stream().filter(s -> s.getSessionId() != r.getSessionId()).findFirst().get()
                        .getSessionId()
                : -1;
        db.services(FakeSpaDb.clockBase()).reception().cancelSession(301,
                new ReceptionCancelRequest(partnerId, "Khách đổi kế hoạch", "OTHER", false));
        for (SpaSession s : couple(db)) {
            assertEquals("Cancelled", s.getSessionStatus());
            assertEquals("RECEPTION", s.getCancelledByRole());
        }
    }

    @Test
    @DisplayName("TC-UNIT-059 Đổi lịch một người = đổi cả cặp sang cùng giờ, cùng phòng đôi; therapist cũ của người kia được hoán đổi")
    void reschedulePair() {
        FakeSpaDb db = couplesDb(2);
        SpaSessionResponse r = guest(db).bookIncludedSession(1002, 102, pair(1003, 25));
        // Chọn lại 11:00 với therapist theo thứ tự ngược (25 cho người thứ nhất, 21 cho người thứ hai)
        guest(db).rescheduleSession(1002, 102,
                new SpaRescheduleRequest(r.getSessionId(), LocalDateTime.parse("2026-10-21T11:00"), 25, 21));
        List<SpaSession> rows = couple(db);
        assertEquals(2, rows.size());
        for (SpaSession s : rows) {
            assertEquals(LocalDateTime.parse("2026-10-21T11:00"), s.getStartTime());
            assertEquals(SUITE, s.getTreatmentRoomId());
            assertEquals("Scheduled", s.getSessionStatus());
        }
        assertNotEquals(rows.get(0).getTherapistAccountId(), rows.get(1).getTherapistAccountId());
        assertEquals(2, db.countCalls("updateSchedule"));
        assertEquals("M3-001", code(() -> guest(db).rescheduleSession(1002, 102,
                new SpaRescheduleRequest(r.getSessionId(), LocalDateTime.parse("2026-10-21T12:00"), 21))));
    }

    @Test
    @DisplayName("TC-UNIT-059 Tìm giờ cho cặp: khung mang therapist của cả hai người")
    void findSlotsForPair() {
        FakeSpaDb db = couplesDb(2);
        SlotSearchResponse result = guest(db).findSlots(1002, new GuestSlotRequest(COUPLES, LocalDate.of(2026, 10, 21),
                SpaBookingMode.INCLUDED, null, null, 17, 1002, 1003));
        assertFalse(result.getSlots().isEmpty());
        for (SlotDto slot : result.getSlots()) {
            assertTrue(slot.isCouple());
            assertNotEquals(slot.getTherapistAccountId(), slot.getPartnerTherapistAccountId());
        }
    }

    @Test
    @DisplayName("TC-UNIT-059 Lễ tân đặt cặp (trong gói) và tìm giờ thiếu người thứ hai → M3-026")
    void receptionBooksPair() {
        FakeSpaDb db = couplesDb(2);
        var reception = db.services(FakeSpaDb.clockBase()).reception();
        assertEquals("M3-026", code(() -> reception.findExtraSlots(17, 1002, COUPLES, LocalDate.of(2026, 10, 21))));
        assertFalse(reception.findExtraSlots(17, 1002, COUPLES, LocalDate.of(2026, 10, 21), 1003).getSlots()
                .isEmpty());
        reception.bookExtraSession(301, new ExtraSpaBookingRequest(17, 1002, COUPLES, TEN, 21, null,
                SpaBookingMode.INCLUDED, 1003, 25));
        List<SpaSession> rows = couple(db);
        assertEquals(2, rows.size());
        assertEquals(rows.get(0).getCoupleGroupId(), rows.get(1).getCoupleGroupId());
        assertEquals("M3-026", code(() -> reception.bookExtraSession(301, new ExtraSpaBookingRequest(17, 1002,
                COUPLES, LocalDateTime.parse("2026-10-21T12:00"), 21, null, SpaBookingMode.INCLUDED))));
    }

    @Test
    @DisplayName("TC-UNIT-059 Chia giá cả cặp: tổng hai phần luôn bằng đúng giá")
    void splitPrice() {
        BigDecimal[] even = SpaCouples.splitPrice(new BigDecimal("90.00"));
        assertEquals(0, new BigDecimal("45.00").compareTo(even[0]));
        assertEquals(0, new BigDecimal("45.00").compareTo(even[1]));
        BigDecimal[] odd = SpaCouples.splitPrice(new BigDecimal("90.01"));
        assertEquals(0, new BigDecimal("90.01").compareTo(odd[0].add(odd[1])));
        assertEquals(2, SpaCouples.sessionsNeeded("Couples Therapy"));
        assertEquals(1, SpaCouples.sessionsNeeded("Massage Therapy"));
    }

    @SuppressWarnings("unused")
    private static Clock clock() {
        return FakeSpaDb.clockBase();
    }
}
