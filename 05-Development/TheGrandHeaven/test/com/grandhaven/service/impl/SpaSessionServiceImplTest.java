package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.dto.request.GuestSlotRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCrypto;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-011 … 015, 020, 022 — {@link SpaSessionServiceImpl} với DAO giả ({@link FakeSpaDb}). */
class SpaSessionServiceImplTest {

    private static SpaSessionService guest(FakeSpaDb db, Clock clock) {
        return db.services(clock).guest();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    // ---------------------------------------------------------------- TC-UNIT-011
    @Test
    @DisplayName("TC-UNIT-011 Đổi lịch: còn 24h01′ được, đúng 24h là M3-008; giữ giá, không chạm dòng phí")
    void rescheduleBoundary() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s802();
        SpaSessionResponse r = guest(db, FakeSpaDb.clockAt("2026-10-21T09:59")).rescheduleSession(1002, 102,
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T10:30"), 22));
        assertEquals(LocalDateTime.parse("2026-10-22T10:30"), r.getStartTime());
        assertEquals(0, new BigDecimal("85.00").compareTo(db.sessions.get(802).getChargeAmount()));
        assertEquals(1, db.countCalls("updateSchedule"));
        assertEquals(0, db.countCalls("insertCharge"));          // Oracle: L3
        assertTrue(db.calls.contains("existsOverlapForTherapist:22:802"));   // L22

        FakeSpaDb db2 = FakeSpaDb.fixture();
        db2.s802();
        assertEquals("M3-008", code(() -> guest(db2, FakeSpaDb.clockAt("2026-10-21T10:00")).rescheduleSession(1002,
                102, new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T10:30"), 22))));
        assertEquals(0, db2.countCalls("updateSchedule"));
        assertEquals("M3-008", code(() -> guest(db2, FakeSpaDb.clockAt("2026-10-21T10:01")).rescheduleSession(1002,
                102, new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T10:30"), 22))));
    }

    @Test
    @DisplayName("TC-UNIT-011 Đổi lịch: lệch lưới / trước lead time → M3-010; người ngoài phòng → M3-003")
    void rescheduleValidation() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s802();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-010", code(() -> g.rescheduleSession(1002, 102,
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-20T08:30"), 22))));
        assertEquals("M3-010", code(() -> g.rescheduleSession(1002, 102,
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T10:15"), 22))));
        assertEquals("M3-003", code(() -> g.rescheduleSession(1004, 104,   // 1004 ở phòng khác: không đổi được
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T10:30"), 22))));
        // vuot ca 1 cua T2 (08:00–13:00) → M3-010 duoi khoa (Q-SHIFT-COVER)
        assertEquals("M3-010", code(() -> g.rescheduleSession(1002, 102,
                new SpaRescheduleRequest(802, LocalDateTime.parse("2026-10-22T12:00"), 22))));
        assertTrue(db.calls.contains("rollback"));
    }

    // ---------------------------------------------------------------- TC-UNIT-012
    @Test
    @DisplayName("TC-UNIT-012 Hết buổi trong gói dưới khoá → M3-005, không insert, rollback; đếm SAU khi khoá")
    void creditExhaustedUnderLock() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.exhaustCredits(17, 1001);
        assertEquals("M3-005", code(() -> guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null))));
        assertEquals(0, db.countCalls("insert"));
        assertTrue(db.calls.contains("rollback"));
        assertFalse(db.calls.contains("commit"));
        assertTrue(db.indexOfCall("lockRoomBooking:17") < db.indexOfCall("countIncludedUsed:17"));   // Oracle: D3

        SpaBookingPageResponse page = guest(db, FakeSpaDb.clockBase()).getBookingPage(1002);
        assertEquals(0, page.getRemainingTotal());
        assertEquals(5, page.getPaidServices().size());          // khong co dich vu 16 (is_active = 0)
        assertTrue(page.getPaidServices().stream().noneMatch(p -> p.isIncludedAvailable()));   // phong het buoi
    }

    @Test
    @DisplayName("TC-UNIT-012 biến thể: dịch vụ hết quota nhưng phòng còn buổi → M3-006")
    void serviceQuotaExhausted() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.session(701, 17, 1001, 11, 21, 31, "2026-10-20T09:00", false).setSessionStatus("Completed");
        db.sessions.get(701).setCompletedAt(LocalDateTime.parse("2026-10-20T10:00"));
        db.session(702, 17, 1003, 11, 21, 31, "2026-10-23T09:00", false);
        assertEquals("M3-006", code(() -> guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null))));
        assertEquals(0, db.countCalls("insert"));
    }

    @Test
    @DisplayName("Đặt buổi trong gói thành công: khoá đúng thứ tự, phòng id nhỏ nhất, không ghi dòng phí")
    void bookIncludedHappyPath() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, "  "));
        assertEquals("Scheduled", r.getStatus());
        assertEquals("Stillwater 1", r.getRoomName());
        assertFalse(r.isExtra());
        assertEquals(0, db.countCalls("insertCharge"));          // Oracle: L8
        assertTrue(db.indexOfCall("lockRoomBooking") < db.indexOfCall("lockGuestProfile"));
        assertTrue(db.indexOfCall("lockGuestProfile") < db.indexOfCall("lockTherapist"));
        assertTrue(db.indexOfCall("lockTherapist") < db.indexOfCall("lockTreatmentRoom"));   // Oracle: ADR-M3-001
        assertTrue(db.calls.contains("commit"));
        assertTrue(db.calls.contains("sql:SET LOCK_TIMEOUT 5000"));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertNull(saved.getNotes());                             // "   " → NULL
        assertEquals(1, db.audits.size());
        assertTrue(db.audits.get(0).getDetails().contains("SpaSessionScheduled"));
    }

    // ---------------------------------------------------------------- TC-UNIT-013
    @Test
    @DisplayName("TC-UNIT-013 Ghi chú mã hoá trước khi xuống DAO; 500 được, 501 → M3-001; log không lộ nội dung")
    void notesEncrypted() {
        FakeSpaDb db = FakeSpaDb.fixture();
        StringBuilder log = new StringBuilder();
        Handler h = new Handler() {
            @Override public void publish(LogRecord r) { log.append(r.getMessage()); }
            @Override public void flush() { }
            @Override public void close() { }
        };
        Logger.getLogger("com.grandhaven").addHandler(h);
        try {
            SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                    new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21,
                            "Prefer gentle pressure around lower back"));
            String stored = db.sessions.get(r.getSessionId()).getNotes();
            assertTrue(stored.startsWith("v1:"));
            assertNotEquals("Prefer gentle pressure around lower back", stored);
            assertEquals("Prefer gentle pressure around lower back", SpaCrypto.decrypt(stored));   // Data BR #5
            assertFalse(log.toString().contains("lower back"));
        } finally {
            Logger.getLogger("com.grandhaven").removeHandler(h);
        }
        FakeSpaDb db2 = FakeSpaDb.fixture();
        guest(db2, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, "x".repeat(500)));
        FakeSpaDb db3 = FakeSpaDb.fixture();
        assertEquals("M3-001", code(() -> guest(db3, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, "x".repeat(501)))));
        assertTrue(db3.issuedConnections.isEmpty());
        assertEquals(0, db3.countCalls("lockRoomBooking"));
    }

    // ---------------------------------------------------------------- TC-UNIT-014
    @Test
    @DisplayName("TC-UNIT-014 Buổi trả phí: giá từ DB, đúng 1 dòng phí 'Extra Spa Session', ROOM và PAY_AT_USE")
    void paidSession() {
        for (PaymentMode mode : PaymentMode.values()) {
            FakeSpaDb db = FakeSpaDb.fixture();
            db.exhaustCredits(17, 1001);
            SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                    new PaidSpaBookingRequest(14, LocalDateTime.parse("2026-10-22T13:00"), 25, null, mode));
            SpaSession s = db.sessions.get(r.getSessionId());
            assertTrue(s.isExtra());
            assertEquals(mode.name(), s.getPaymentMode());
            assertEquals(0, new BigDecimal("85.00").compareTo(s.getChargeAmount()));   // Oracle: ADR-M3-006
            assertEquals(1, db.countCalls("insertCharge"));
            assertTrue(db.calls.contains("insertCharge:12:Extra Spa Session:Spa: Hot Stone Ritual - session #"
                    + r.getSessionId() + ":85.00:M3"));
            assertTrue(db.indexOfCall("insert") < db.indexOfCall("findOpenByRoomBookingForUpdate"));
            assertTrue(db.indexOfCall("findOpenByRoomBookingForUpdate") < db.indexOfCall("insertCharge"));
            assertEquals(1, db.countCalls("commit"));
        }
    }

    @Test
    @DisplayName("TC-UNIT-014 Dịch vụ còn đặt được trong gói → M3-018; dịch vụ ngoài gói / hết quota đặt được; không có folio → M3-011; ngừng bán → M3-006")
    void paidSessionErrors() {
        // phong con 1 buoi: dich vu 11 dung 1/2 (con), dich vu 13 dung 1/1 (het)
        FakeSpaDb db = FakeSpaDb.fixture();
        db.session(701, 17, 1001, 11, 21, 31, "2026-10-23T09:00", false);
        db.session(702, 17, 1001, 13, 21, 33, "2026-10-23T11:00", false);
        assertEquals("M3-018", code(() -> guest(db, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(11, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM))));
        assertEquals(0, db.countCalls("insert"));
        assertEquals(0, db.countCalls("insertCharge"));
        assertTrue(db.indexOfCall("lockRoomBooking:17") < db.indexOfCall("countIncludedUsed:17"));   // dem SAU khoa

        // Q6 (sua 2026-10-14): dich vu 14 khong thuoc goi → dat tra phi duoc du phong con buoi (#3a)
        SpaSessionResponse r14 = guest(db, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(14, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM));
        assertTrue(r14.isExtra());
        assertEquals(1, db.countCalls("insertCharge"));

        // dich vu 13 da het quota, phong con buoi → dat tra phi duoc (#3c)
        FakeSpaDb dbq = FakeSpaDb.fixture();
        dbq.session(701, 17, 1001, 11, 21, 31, "2026-10-23T09:00", false);
        dbq.session(702, 17, 1001, 13, 21, 33, "2026-10-23T11:00", false);
        assertTrue(guest(dbq, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(13, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM)).isExtra());

        FakeSpaDb db2 = FakeSpaDb.fixture();
        db2.exhaustCredits(17, 1001);
        db2.folios.put(17, new Object[] {12, "Finalized"});
        assertEquals("M3-011", code(() -> guest(db2, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(14, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM))));
        assertTrue(db2.calls.contains("rollback"));
        assertFalse(db2.calls.contains("commit"));

        FakeSpaDb db3 = FakeSpaDb.fixture();
        db3.exhaustCredits(17, 1001);
        assertEquals("M3-006", code(() -> guest(db3, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(16, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM))));
    }

    @Test
    @DisplayName("TC-UNIT-014 Không có dependency nào về thanh toán; request không có trường giá")
    void noPaymentDependencies() throws Exception {
        for (Class<?> c : new Class<?>[] {SpaSessionServiceImpl.class, SpaBookingEngine.class}) {
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                for (Class<?> p : k.getParameterTypes()) {
                    assertFalse(p.getSimpleName().contains("Payment") && p != PaymentMode.class, p.getName());
                }
            }
        }
        for (Field f : PaidSpaBookingRequest.class.getDeclaredFields()) {
            assertFalse(f.getName().toLowerCase().contains("price") || f.getName().toLowerCase().contains("amount"));
        }
    }

    // ---------------------------------------------------------------- TC-UNIT-015
    @Test
    @DisplayName("TC-UNIT-015 Khách huỷ buổi trong gói: không chạm folio; biên 24 giờ")
    void guestCancelIncluded() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s805();
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).cancelSession(1002, 102, 805);
        assertEquals("Cancelled", r.getStatus());
        assertFalse(r.isCancellable());
        assertEquals(0, db.countCalls("findOpenByRoomBookingForUpdate"));
        assertEquals(0, db.countCalls("insertCharge"));
        assertEquals(0, db.countCalls("lockTherapist"));
        assertTrue(db.indexOfCall("lockRoomBooking:17") < db.indexOfCall("lockSession:805"));
        assertTrue(db.audits.get(db.audits.size() - 1).getDetails().contains("\"cancelledBy\":\"GUEST\""));

        FakeSpaDb ok = FakeSpaDb.fixture();
        ok.s805();
        guest(ok, FakeSpaDb.clockAt("2026-10-21T11:59")).cancelSession(1002, 102, 805);
        FakeSpaDb late = FakeSpaDb.fixture();
        late.s805();
        assertEquals("M3-008", code(() -> guest(late, FakeSpaDb.clockAt("2026-10-21T12:00")).cancelSession(1002, 102, 805)));
        assertEquals(0, late.countCalls("cancelScheduled"));
    }

    @Test
    @DisplayName("TC-UNIT-015 Huỷ buổi trả phí → dòng phí ÂM; không có folio → M3-011; người ngoài phòng → M3-003")
    void guestCancelPaid() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s802();
        guest(db, FakeSpaDb.clockBase()).cancelSession(1002, 102, 802);
        assertTrue(db.calls.contains("insertCharge:12:Extra Spa Session:Huỷ spa: Hot Stone Ritual - session #802:-85.00:M3"));
        BigDecimal sum = BigDecimal.ZERO;
        for (Object[] li : db.lineItems) {
            if (((String) li[3]).endsWith("session #802")) {
                sum = sum.add((BigDecimal) li[4]);
            }
        }
        assertEquals(0, sum.signum());                            // Oracle: I7

        FakeSpaDb noFolio = FakeSpaDb.fixture();
        noFolio.s802();
        noFolio.folios.put(17, new Object[] {12, "Finalized"});
        assertEquals("M3-011", code(() -> guest(noFolio, FakeSpaDb.clockBase()).cancelSession(1002, 102, 802)));
        assertTrue(noFolio.calls.contains("rollback"));

        FakeSpaDb other = FakeSpaDb.fixture();
        other.s805();
        assertEquals("M3-003", code(() -> guest(other, FakeSpaDb.clockBase()).cancelSession(1004, 104, 805)));
        other.sessions.get(805).setSessionStatus("Completed");
        assertEquals("M3-009", code(() -> guest(other, FakeSpaDb.clockBase()).cancelSession(1002, 102, 805)));
    }

    // ---------------------------------------------------------------- TC-UNIT-020
    @Test
    @DisplayName("TC-UNIT-020 Tìm slot: chưa check-in M3-002, ngoài kỳ M3-002, không thuộc gói M3-006, PAID dịch vụ còn trong gói M3-018")
    void findSlotsChecks() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-002", code(() -> g.findSlots(1005, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null))));
        assertEquals("M3-002", code(() -> g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-25"),
                SpaBookingMode.INCLUDED, null, null))));
        assertEquals("M3-006", code(() -> g.findSlots(1002, new GuestSlotRequest(12, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null))));
        assertEquals("M3-018", code(() -> g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.PAID, null, null))));   // dich vu 11 con dat duoc trong goi (Q6)
        g.findSlots(1002, new GuestSlotRequest(14, LocalDate.parse("2026-10-21"), SpaBookingMode.PAID, null, null));   // ngoai goi: khong loi
    }

    @Test
    @DisplayName("TC-UNIT-020 Đổi lịch: buổi của phòng khác M3-003, còn 24h M3-008, bỏ qua quota và loại chính buổi")
    void findSlotsReschedule() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s803();
        db.s805();
        db.exhaustCredits(17, 1001);
        assertEquals("M3-003", code(() -> guest(db, FakeSpaDb.clockBase()).findSlots(1004,   // 1004 ở phòng khác
                new GuestSlotRequest(13, LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, 803))));
        assertEquals("M3-008", code(() -> guest(db, FakeSpaDb.clockAt("2026-10-21T12:00")).findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-22"), SpaBookingMode.INCLUDED, null, 805))));
        SlotSearchResponse r = guest(db, FakeSpaDb.clockBase()).findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-22"), SpaBookingMode.INCLUDED, null, 805));
        assertFalse(r.isNoSlots());
        assertTrue(db.calls.contains("findOccupyingByDate:2026-10-22:805"));

        SlotSearchResponse none = guest(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-23"), SpaBookingMode.INCLUDED, null, null));
        assertEquals(SlotEmptyReason.NO_THERAPIST, none.getEmptyReason());
        // Ngày check-out (24/10) không còn đặt được → hết ngày để gợi ý
        assertEquals(List.of(), none.getSuggestedDates());
    }

    @Test
    @DisplayName("Ngày check-out không đặt được spa (M3-002); ngày trước đó vẫn đặt được")
    void checkOutDayIsNotBookable() {
        FakeSpaDb db = FakeSpaDb.fixture();
        assertEquals("M3-002", code(() -> guest(db, FakeSpaDb.clockBase()).findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-24"), SpaBookingMode.INCLUDED, null, null))));
        SlotSearchResponse lastDay = guest(db, FakeSpaDb.clockBase()).findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-23"), SpaBookingMode.INCLUDED, null, null));
        assertTrue(lastDay.getSuggestedDates().isEmpty());
    }

    // ---------------------------------------------------------------- TC-UNIT-022
    @Test
    @DisplayName("TC-UNIT-022 Trang xác nhận chỉ cho người trong phòng; buổi đã huỷ vẫn xem được")
    void ownerOnly() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s803();
        db.s805().setSessionStatus("Cancelled");
        db.s802();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-003", code(() -> g.getSessionForOwner(1004, 803)));   // người ngoài phòng
        SpaSessionResponse c = g.getSessionForOwner(1002, 805);
        assertEquals("Cancelled", c.getStatus());
        assertFalse(c.isCancellable());
        assertFalse(c.isReschedulable());
        SpaSessionResponse p = g.getSessionForOwner(1002, 802);
        assertTrue(p.isExtra());
        assertEquals(PaymentMode.ROOM, p.getPaymentMode());
        assertTrue(p.isCancellable());
        assertFalse(guest(db, FakeSpaDb.clockAt("2026-10-21T10:00")).getSessionForOwner(1002, 802).isCancellable());
    }

    @Test
    @DisplayName("Q12 dưới khoá: cùng therapist, bắt đầu ngay khi buổi trước kết thúc → M3-007; nghỉ đủ (ô lưới kế tiếp) → được")
    void therapistBreakUnderLock() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.s804();   // T21 08:00–09:00 cua khach phong khac
        assertEquals("M3-007", code(() -> guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T09:00"), 21, null))));
        assertEquals(0, db.countCalls("insert"));
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T09:30"), 21, null));   // luoi mac dinh 30'
        assertEquals("Scheduled", r.getStatus());
    }

    // ------------------------------------------- Nhiều phòng Checked-In trên một tài khoản (M3-019, ADR-M3-007)
    /** Tài khoản 1002 là thành viên của cả phòng 17 (V-102) lẫn phòng 18 (V-201). */
    private static FakeSpaDb twoStays() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.members.get(18).add(1002);
        return db;
    }

    @Test
    @DisplayName("Nhiều phòng mà chưa chọn: mọi bước ném M3-019; chỉ một phòng thì tự lấy như cũ")
    void multiStayRequiresChoice() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-019", code(() -> g.getBookingPage(1002)));
        assertEquals("M3-019", code(() -> g.findSlots(1002,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, null))));
        assertEquals("M3-019", code(() -> g.bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null))));
        assertEquals("M3-019", code(() -> g.bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(14, LocalDateTime.parse("2026-10-22T13:00"), 25, null, PaymentMode.ROOM))));
        assertEquals(0, db.countCalls("insert"));
        // Tài khoản chỉ có một phòng (1003 chỉ thuộc phòng 17): không cần chọn
        assertEquals(17, guest(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).getBookingPage(1003).getRoomBookingId());
    }

    @Test
    @DisplayName("Chọn phòng: trang đặt lịch, hạn mức và lịch sắp tới tính riêng từng phòng, không chồng chéo")
    void multiStayPagesAreIndependent() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        SpaBookingPageResponse before17 = g.getBookingPage(1002, 17);
        SpaBookingPageResponse before18 = g.getBookingPage(1002, 18);
        assertEquals("V-102", before17.getVillaNumber());
        assertEquals("V-201", before18.getVillaNumber());
        assertEquals(17, before17.getRoomBookingId());
        assertEquals(18, before18.getRoomBookingId());
        assertEquals("GH-TEST0011", before17.getBookingCode());
        assertEquals("Wellness Retreat", before17.getPackageName());
        assertEquals(2, before17.getStayCount());
        assertTrue(before17.isMultiStay());

        // Đặt một buổi trong gói cho phòng 17: phòng 18 giữ nguyên số buổi và không thấy lịch của phòng 17
        SpaSessionResponse booked = g.bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null, 17));
        assertEquals(17, booked.getRoomBookingId());
        assertEquals(17, db.sessions.get(booked.getSessionId()).getRoomBookingId());
        SpaBookingPageResponse after17 = g.getBookingPage(1002, 17);
        SpaBookingPageResponse after18 = g.getBookingPage(1002, 18);
        assertEquals(before17.getRemainingTotal() - 1, after17.getRemainingTotal());
        assertEquals(before18.getRemainingTotal(), after18.getRemainingTotal());
        assertEquals(1, after17.getMySessions().size());
        assertEquals(0, after18.getMySessions().size());
    }

    @Test
    @DisplayName("Chống đặt nhầm phòng của người khác (IDOR): phòng không phải của khách hoặc không tồn tại → M3-002")
    void chosenStayMustBelongToGuest() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        // 1004 là người đặt phòng 18 nhưng KHÔNG thuộc phòng 17
        assertEquals("M3-002", code(() -> g.getBookingPage(1004, 17)));
        assertEquals("M3-002", code(() -> g.getBookingPage(1002, 999)));
        assertEquals("M3-002", code(() -> g.bookIncludedSession(1004, 104,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null, 17))));
        assertEquals("M3-002", code(() -> g.findSlots(1004,
                new GuestSlotRequest(11, LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, null, 17))));
        assertEquals(0, db.sessions.size());
    }

    @Test
    @DisplayName("Màn chọn phòng: liệt kê đủ các phòng của khách kèm gói, số buổi còn lại riêng từng phòng")
    void listStays() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        List<com.grandhaven.dto.response.SpaStayChoice> stays = g.listStays(1002);
        assertEquals(2, stays.size());
        assertEquals(17, stays.get(0).getRoomBookingId());
        assertEquals("V-102", stays.get(0).getVillaNumber());
        assertEquals("GH-TEST0011", stays.get(0).getBookingCode());
        assertEquals("Wellness Retreat", stays.get(0).getPackageName());
        assertEquals(18, stays.get(1).getRoomBookingId());
        assertTrue(stays.get(0).getIncludedTotal() > 0);
        assertEquals(stays.get(0).getIncludedTotal(), stays.get(0).getRemainingTotal() + stays.get(0).getUsedTotal());
        assertFalse(stays.get(0).getIncludedServices().isEmpty());
        assertTrue(stays.get(0).isStayOpen());
        // Tài khoản không có phòng Checked-In nào → M3-002
        assertEquals("M3-002", code(() -> g.listStays(1005)));
        assertEquals("M3-002", code(() -> g.listStays(0)));
    }

    @Test
    @DisplayName("Lịch trình theo gói: chỉ buổi của phòng thuộc gói đó (kể cả đã xong), không có buổi đã huỷ; người lạ / gói khác rỗng")
    void staySessionsPerBooking() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        SpaSessionResponse booked = g.bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null, 17));
        // Gói 11 = phòng 17: thấy buổi vừa đặt, còn đổi giờ / huỷ được; gói 12 = phòng 18 chưa có buổi nào
        List<SpaSessionResponse> ofBooking11 = g.getStaySessions(1002, 11);
        assertEquals(1, ofBooking11.size());
        assertEquals(booked.getSessionId(), ofBooking11.get(0).getSessionId());
        assertTrue(ofBooking11.get(0).isCancellable());
        assertTrue(g.getStaySessions(1002, 12).isEmpty());
        // Người không thuộc phòng, hồ sơ không hợp lệ, gói không tồn tại → rỗng, không lỗi
        assertTrue(g.getStaySessions(1005, 11).isEmpty());
        assertTrue(g.getStaySessions(0, 11).isEmpty());
        assertTrue(g.getStaySessions(1002, 99).isEmpty());
        // Thành viên khác của phòng (1003) cũng thấy lịch của cả phòng
        assertEquals(1, g.getStaySessions(1003, 11).size());
        // Buổi đã xong vẫn hiện nhưng không còn đổi giờ / huỷ; buổi đã huỷ không hiện
        db.sessions.get(booked.getSessionId()).setSessionStatus("Completed");
        List<SpaSessionResponse> done = g.getStaySessions(1002, 11);
        assertEquals(1, done.size());
        assertFalse(done.get(0).isCancellable());
        db.sessions.get(booked.getSessionId()).setSessionStatus("Cancelled");
        assertTrue(g.getStaySessions(1002, 11).isEmpty());
    }

    @Test
    @DisplayName("Đổi lịch lấy phòng từ chính buổi: tài khoản nhiều phòng không cần chọn lại và buổi ở lại đúng phòng")
    void rescheduleUsesSessionRoom() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        SpaSessionResponse booked = g.bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null, 18));
        assertEquals(18, booked.getRoomBookingId());
        SpaSessionResponse moved = g.rescheduleSession(1002, 102,
                new SpaRescheduleRequest(booked.getSessionId(), LocalDateTime.parse("2026-10-21T11:30"), 21));
        assertEquals(LocalDateTime.parse("2026-10-21T11:30"), moved.getStartTime());
        assertEquals(18, db.sessions.get(booked.getSessionId()).getRoomBookingId());
        // Đổi lịch ở màn chọn giờ của phòng KHÁC (17) không được lấy buổi của phòng 18
        assertEquals("M3-003", code(() -> g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, booked.getSessionId(), 17))));
    }

    @Test
    @DisplayName("Danh sách buổi sắp tới của trang đặt lịch chỉ gồm phòng đang chọn")
    void bookingPageListsOnlyChosenStaySessions() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.bookIncludedSession(1002, 102, new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21, null, 17));
        g.bookIncludedSession(1002, 102, new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T14:00"), 22, null, 18));
        assertEquals(2, g.getMySessions(1002).size());              // getMySessions vẫn trả mọi buổi của người nhận
        assertEquals(1, g.getBookingPage(1002, 17).getMySessions().size());
        assertEquals(1, g.getBookingPage(1002, 18).getMySessions().size());
        assertEquals(17, g.getBookingPage(1002, 17).getMySessions().get(0).getRoomBookingId());
        assertEquals(18, g.getBookingPage(1002, 18).getMySessions().get(0).getRoomBookingId());
    }

    // ---------------------------------------------------------------- người dùng liệu trình (đặt hộ trong phòng)

    private static SpaBookingRequest bookFor(String start, int therapist, Integer stay, Integer recipient) {
        return new SpaBookingRequest(11, LocalDateTime.parse(start), therapist, null, stay, recipient);
    }

    @Test
    @DisplayName("Đặt hộ: thành viên đặt cho người khác trong phòng → người nhận là người đó, người thao tác vẫn là người đặt")
    void bookForOtherMember() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        SpaSessionResponse r = g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, null, 1003));
        assertEquals(1003, db.sessions.get(r.getSessionId()).getRecipientGuestProfileId());
        assertEquals(1003, r.getRecipientGuestProfileId());
        assertEquals("Nam NoProfile", r.getRecipientName());
        assertTrue(db.audits.stream().anyMatch(a -> a.getAccountId() == 102));   // người thao tác = tài khoản đăng nhập
        // Không chọn → người nhận là chính khách
        SpaSessionResponse self = g.bookIncludedSession(1002, 102, bookFor("2026-10-21T11:30", 21, null, null));
        assertEquals(1002, self.getRecipientGuestProfileId());
        // Chọn chính mình (phòng khác dùng quỹ riêng của fixture mới) → vẫn là chính khách
        SpaSessionResponse self2 = guest(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                bookFor("2026-10-21T08:30", 21, null, 1002));
        assertEquals(1002, self2.getRecipientGuestProfileId());
        // Người đặt phòng cũng đặt hộ được thành viên
        FakeSpaDb db3 = FakeSpaDb.fixture();
        SpaSessionResponse byBooker = guest(db3, FakeSpaDb.clockBase()).bookIncludedSession(1001, 101,
                bookFor("2026-10-21T13:00", 22, null, 1002));
        assertEquals(1002, byBooker.getRecipientGuestProfileId());
        assertEquals(1002, db3.sessions.get(byBooker.getSessionId()).getRecipientGuestProfileId());
    }

    @Test
    @DisplayName("Người nhận ngoài phòng (kể cả thành viên của phòng khác) → M3-014, không tìm slot, không ghi gì")
    void recipientMustBelongToRoom() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, 1005))));
        // 1004 là người đặt phòng 18, không thuộc phòng 17
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, 1004))));
        assertEquals("M3-014", code(() -> g.bookPaidSession(1002, 102, new PaidSpaBookingRequest(14,
                LocalDateTime.parse("2026-10-22T13:00"), 22, null, PaymentMode.ROOM, 17, 1005))));
        assertEquals("M3-014", code(() -> g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null, 17, 1005))));
        assertEquals("M3-014", code(() -> g.getDayAvailability(1002, new GuestSlotRequest(11,
                LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, null, 17, 1005),
                List.of(LocalDate.parse("2026-10-21")))));
        assertEquals(0, db.countCalls("insert"));
    }

    @Test
    @DisplayName("Quỹ buổi trong gói dùng chung cả phòng: đặt cho ai cũng trừ vào cùng một quỹ")
    void creditIsSharedAcrossMembers() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        int before = g.getBookingPage(1002).getRemainingTotal();
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, null, 1003));
        assertEquals(before - 1, g.getBookingPage(1002).getRemainingTotal());
        g.bookIncludedSession(1003, 103, bookFor("2026-10-21T11:30", 21, null, 1001));
        assertEquals(before - 2, g.getBookingPage(1003).getRemainingTotal());
        assertEquals(before - 2, g.getBookingPage(1001).getRemainingTotal());
    }

    @Test
    @DisplayName("Trùng giờ tính theo NGƯỜI NHẬN: cùng một người không đặt hai buổi chồng giờ, hai người khác nhau thì được")
    void overlapIsPerRecipient() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.shift(25, "2026-10-21T08:00", "2026-10-21T13:00", true);
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, null, 1003));
        // Cùng người nhận (1003), therapist khác, cùng giờ → M3-007 dù người đặt khác nhau
        assertEquals("M3-007", code(() -> g.bookIncludedSession(1001, 101, bookFor("2026-10-21T10:00", 25, null, 1003))));
        // Người nhận khác (1002) cùng giờ, therapist + phòng điều trị khác → được
        SpaSessionResponse other = g.bookIncludedSession(1001, 101, bookFor("2026-10-21T10:00", 25, null, 1002));
        assertEquals(1002, other.getRecipientGuestProfileId());
    }

    @Test
    @DisplayName("Thành viên cùng phòng đổi / huỷ / xem được buổi của nhau; người ngoài phòng nhận M3-003")
    void membersManageEachOthersSessions() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        int id = g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, null, 1003)).getSessionId();
        assertEquals("Nam NoProfile", g.getSessionForOwner(1001, id).getRecipientName());
        assertEquals(id, g.getSessionForOwner(1003, id).getSessionId());
        // Người ngoài phòng: không xem, không đổi, không huỷ, không tìm slot đổi lịch
        assertEquals("M3-003", code(() -> g.getSessionForOwner(1004, id)));
        assertEquals("M3-003", code(() -> g.rescheduleSession(1004, 104,
                new SpaRescheduleRequest(id, LocalDateTime.parse("2026-10-21T11:30"), 21))));
        assertEquals("M3-003", code(() -> g.cancelSession(1004, 104, id)));
        // Người đặt phòng đổi giờ hộ: người nhận KHÔNG đổi
        SpaSessionResponse moved = g.rescheduleSession(1001, 101,
                new SpaRescheduleRequest(id, LocalDateTime.parse("2026-10-21T11:30"), 21));
        assertEquals(LocalDateTime.parse("2026-10-21T11:30"), moved.getStartTime());
        assertEquals(1003, db.sessions.get(id).getRecipientGuestProfileId());
        // Tìm slot đổi lịch chạy cho đúng người nhận của buổi (1003), không phải người đang đăng nhập
        g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, id));
        assertTrue(db.calls.contains("findOccupyingByDate:2026-10-21:" + id));
        // Một thành viên khác huỷ hộ
        SpaSessionResponse cancelled = g.cancelSession(1002, 102, id);
        assertEquals("Cancelled", cancelled.getStatus());
        assertEquals("Cancelled", db.sessions.get(id).getSessionStatus());
    }

    @Test
    @DisplayName("Trang đặt lịch liệt kê lịch của CẢ PHÒNG, mỗi buổi kèm tên người dùng liệu trình; phòng một người không có bước chọn")
    void bookingPageListsWholeRoom() {
        FakeSpaDb db = twoStays();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, 1003));
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T14:00", 22, 17, null));
        SpaBookingPageResponse page = g.getBookingPage(1001, 17);
        assertEquals(2, page.getMySessions().size());
        assertEquals(3, page.getMemberCount());
        assertTrue(page.isMultiMember());
        assertEquals("Nam NoProfile", page.getMySessions().get(0).getRecipientName());
        assertEquals("Mai Member", page.getMySessions().get(1).getRecipientName());
        // Phòng 18 chỉ có người đặt phòng: không nhiều người, và lịch phòng 17 không lẫn vào
        SpaBookingPageResponse solo = guest(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).getBookingPage(1004);
        assertEquals(1, solo.getMemberCount());
        assertFalse(solo.isMultiMember());
        assertEquals(0, solo.getMySessions().size());
        // Màn chọn phòng đếm buổi sắp tới của cả phòng
        assertEquals(2, g.listStays(1002).stream().filter(s -> s.getRoomBookingId() == 17).findFirst().get()
                .getUpcomingSessions());
    }

    @Test
    @DisplayName("Danh sách người dùng liệu trình: mình đứng đầu rồi tới người đặt phòng; cờ thiếu hồ sơ chỉ đếm hồ sơ đã chia sẻ")
    void listMembers() {
        FakeSpaDb db = FakeSpaDb.fixture();
        // Fixture: 1002 và 1001 đã có hồ sơ thể chất chia sẻ; 1003 chưa có gì. Thêm toàn dòng KHÔNG tính: chưa đồng ý,
        // đã xoá, hoặc không phải thể chất → 1003 vẫn bị coi là thiếu hồ sơ
        db.health(1003, "PHYSICAL_CONDITION", "Old injury", "Mild", "x", false, false);
        db.health(1003, "PHYSICAL_CONDITION", "Deleted", "Mild", "x", true, true);
        db.health(1003, "FOOD_ALLERGY", "Peanut", "High", "x", true, false);
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, null, 1003));
        List<SpaMemberChoice> members = g.listMembers(1002, null);
        assertEquals(3, members.size());
        assertEquals(1002, members.get(0).getKey());
        assertTrue(members.get(0).isSelf());
        assertEquals(1001, members.get(1).getKey());
        assertTrue(members.get(1).isBooker());
        assertEquals(1003, members.get(2).getKey());
        assertFalse(members.get(0).isHealthProfileMissing());   // 1002 có hồ sơ thể chất đã chia sẻ
        assertFalse(members.get(1).isHealthProfileMissing());   // 1001 cũng có
        assertTrue(members.get(2).isHealthProfileMissing());    // 1003: chưa đồng ý / đã xoá / dị ứng → therapist không thấy gì
        assertEquals(0, members.get(0).getUpcomingCount());
        assertEquals(1, members.get(2).getUpcomingCount());
        // Người ngoài phòng không xem được danh sách; nhiều phòng mà chưa chọn → M3-019
        assertEquals("M3-002", code(() -> g.listMembers(1004, 17)));
        FakeSpaDb multi = twoStays();
        assertEquals("M3-019", code(() -> guest(multi, FakeSpaDb.clockBase()).listMembers(1002, null)));
        assertEquals(3, guest(multi, FakeSpaDb.clockBase()).listMembers(1002, 17).size());
        assertEquals(2, guest(multi, FakeSpaDb.clockBase()).listMembers(1002, 18).size());
    }

    // ------------------------------------------------ khách chỉ có bản khai lưu trú (không tài khoản)

    /** Phòng 17 + hai khách khai lưu trú không tài khoản (khoá âm), một dòng khai trùng tên tài khoản 1003. */
    private static FakeSpaDb withDeclaredGuests() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.declared.put(17, new java.util.ArrayList<>(List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(501, "Caseoh Mr"),
                new com.grandhaven.spa.support.dao.DeclaredGuest(502, "John Cena"),
                new com.grandhaven.spa.support.dao.DeclaredGuest(503, "Mr. Nam NoProfile"),   // = tài khoản 1003
                new com.grandhaven.spa.support.dao.DeclaredGuest(504, "Peter Booker"))));      // = người đặt 1001
        db.declared.put(18, new java.util.ArrayList<>(List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(601, "Other Room Guest"))));
        return db;
    }

    @Test
    @DisplayName("Danh sách người dùng gồm cả khách chỉ có bản khai: cờ không tài khoản, luôn thiếu hồ sơ sức khoẻ, trùng tên tài khoản bị bỏ")
    void listMembersIncludesDeclaredGuests() {
        FakeSpaDb db = withDeclaredGuests();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        List<SpaMemberChoice> people = g.listMembers(1002, 17);
        // 1002 (mình), 1001 (người đặt), 1003, rồi hai khách khai báo; "Mr. Nam NoProfile" trùng 1003 nên không lặp
        assertEquals(5, people.size());
        assertEquals(List.of(1002, 1001, 1003, -501, -502),
                people.stream().map(SpaMemberChoice::getKey).collect(java.util.stream.Collectors.toList()));
        SpaMemberChoice guestRow = people.get(3);
        assertEquals("Caseoh Mr", guestRow.getFullName());
        assertFalse(guestRow.isAccount());
        assertFalse(guestRow.isSelf());
        assertFalse(guestRow.isBooker());
        assertTrue(guestRow.isHealthProfileMissing());   // không tài khoản → không có hồ sơ sức khoẻ
        assertTrue(people.get(0).isAccount());
        assertEquals(5, g.getBookingPage(1002, 17).getMemberCount());
        // Khách của phòng 18 không lẫn sang phòng 17
        assertTrue(people.stream().noneMatch(p -> p.getFullName().equals("Other Room Guest")));
    }

    @Test
    @DisplayName("Đặt cho khách không tài khoản: người nhận ghi bằng bản khai, người thao tác vẫn là tài khoản, quỹ gói vẫn dùng chung")
    void bookForGuestWithoutAccount() {
        FakeSpaDb db = withDeclaredGuests();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        int before = g.getBookingPage(1002, 17).getRemainingTotal();
        SpaSessionResponse r = g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, -501));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(0, saved.getRecipientGuestProfileId());
        assertEquals(501, saved.getRecipientDeclarationId());
        assertEquals("Caseoh Mr", r.getRecipientName());
        assertTrue(db.audits.stream().anyMatch(a -> a.getAccountId() == 102));
        assertEquals(before - 1, g.getBookingPage(1002, 17).getRemainingTotal());
        // Không có hồ sơ khách để khoá; phòng đã khoá ở bước 1 nên vẫn tuần tự
        assertTrue(db.calls.stream().noneMatch(c -> c.startsWith("lockGuestProfile:-") || c.equals("lockGuestProfile:0")));
        assertTrue(db.calls.contains("existsOverlapForDeclaration:501:null"));
        // Buổi hiện trong lịch cả phòng kèm tên khách
        SpaBookingPageResponse page = g.getBookingPage(1001, 17);
        assertEquals(1, page.getMySessions().size());
        assertEquals("Caseoh Mr", page.getMySessions().get(0).getRecipientName());
    }

    @Test
    @DisplayName("Khách không tài khoản phải thuộc đúng phòng đang đặt: id lạ hoặc của phòng khác → M3-014, không ghi gì")
    void declaredGuestMustBelongToRoom() {
        FakeSpaDb db = withDeclaredGuests();
        db.members.get(18).add(1002);   // 1002 ở cả hai phòng
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, -999))));
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, -601))));
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 18, -501))));
        assertEquals("M3-014", code(() -> g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null, 17, -601))));
        assertEquals(0, db.countCalls("insert"));
        // Đúng phòng thì được (-601 thuộc phòng 18)
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 18, -601));
        assertEquals(1, db.countCalls("insert"));
    }

    @Test
    @DisplayName("Trùng giờ tính riêng từng khách không tài khoản; không ảnh hưởng lịch tài khoản và người khác trong phòng")
    void overlapIsPerDeclaredGuest() {
        FakeSpaDb db = withDeclaredGuests();
        db.shift(25, "2026-10-21T08:00", "2026-10-21T13:00", true);
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, -501));
        // Buổi của khách -501 làm bận khung giờ ĐÚNG người đó, không phải mọi người (tìm trước khi hết quỹ dịch vụ)
        SlotSearchResponse forGuest = g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null, 17, -501));
        assertTrue(forGuest.getSlots().stream().noneMatch(sl -> sl.getStartTime().equals(LocalDateTime.parse("2026-10-21T10:00"))));
        SlotSearchResponse forSelf = g.findSlots(1002, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"),
                SpaBookingMode.INCLUDED, null, null, 17, 1002));
        assertTrue(forSelf.getSlots().stream().anyMatch(sl -> sl.getStartTime().equals(LocalDateTime.parse("2026-10-21T10:00"))));
        // Cùng khách, therapist khác, cùng giờ → M3-007
        assertEquals("M3-007", code(() -> g.bookIncludedSession(1001, 101, bookFor("2026-10-21T10:00", 25, 17, -501))));
        // Khách khác cùng phòng cùng giờ → được (therapist + phòng điều trị khác)
        assertEquals(502, db.sessions.get(g.bookIncludedSession(1001, 101,
                bookFor("2026-10-21T10:00", 25, 17, -502)).getSessionId()).getRecipientDeclarationId());
    }

    @Test
    @DisplayName("Thành viên cùng phòng đổi lịch / huỷ được buổi của khách không tài khoản; người ngoài phòng nhận M3-003")
    void membersManageDeclaredGuestSessions() {
        FakeSpaDb db = withDeclaredGuests();
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        int id = g.bookIncludedSession(1002, 102, bookFor("2026-10-21T10:00", 21, 17, -501)).getSessionId();
        assertEquals("Caseoh Mr", g.getSessionForOwner(1003, id).getRecipientName());
        assertEquals("M3-003", code(() -> g.getSessionForOwner(1004, id)));
        assertEquals("M3-003", code(() -> g.cancelSession(1004, 104, id)));
        SpaSessionResponse moved = g.rescheduleSession(1001, 101,
                new SpaRescheduleRequest(id, LocalDateTime.parse("2026-10-21T11:30"), 21));
        assertEquals(LocalDateTime.parse("2026-10-21T11:30"), moved.getStartTime());
        assertEquals(501, db.sessions.get(id).getRecipientDeclarationId());   // người dùng liệu trình giữ nguyên
        // Tìm slot đổi lịch chạy cho đúng khách của buổi đó
        g.findSlots(1003, new GuestSlotRequest(11, LocalDate.parse("2026-10-21"), SpaBookingMode.INCLUDED, null, id));
        assertTrue(db.calls.contains("findOccupyingByDate:2026-10-21:" + id));
        assertEquals("Cancelled", g.cancelSession(1003, 103, id).getStatus());
        assertEquals("Cancelled", db.sessions.get(id).getSessionStatus());
    }

    @Test
    @DisplayName("Phòng chỉ có người đặt nhưng đã khai thêm khách → vẫn là phòng nhiều người, có bước chọn")
    void declaredGuestsMakeSoloRoomMultiMember() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.declared.put(18, new java.util.ArrayList<>(List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(600, "Xena Other"),   // = người đặt 1004
                new com.grandhaven.spa.support.dao.DeclaredGuest(601, "Other Room Guest"))));
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals(2, g.getBookingPage(1004).getMemberCount());
        assertTrue(g.getBookingPage(1004).isMultiMember());
        assertEquals(2, g.listMembers(1004, null).size());
    }

    @Test
    @DisplayName("Người đặt phòng không có trong bản khai lưu trú (đặt hộ, không ở) → không là người dùng liệu trình, không tự đặt cho mình")
    void bookerNotDeclaredIsNotAResident() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.declared.put(18, new java.util.ArrayList<>(List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(601, "Guest One"),
                new com.grandhaven.spa.support.dao.DeclaredGuest(602, "Guest Two"))));
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        List<SpaMemberChoice> people = g.listMembers(1004, null);
        assertEquals(List.of(-601, -602),
                people.stream().map(SpaMemberChoice::getKey).collect(java.util.stream.Collectors.toList()));
        assertTrue(people.stream().noneMatch(SpaMemberChoice::isSelf));
        assertEquals(2, g.getBookingPage(1004).getMemberCount());
        // Không chọn ai (mặc định = chính mình) hoặc chọn người đặt → M3-014; đặt cho khách đã khai vẫn được
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1004, 104, bookFor("2026-10-21T10:00", 21, 18, null))));
        assertEquals("M3-014", code(() -> g.bookIncludedSession(1004, 104, bookFor("2026-10-21T10:00", 21, 18, 1004))));
        SpaSessionResponse r = g.bookIncludedSession(1004, 104, bookFor("2026-10-21T10:00", 21, 18, -601));
        assertEquals("Guest One", r.getRecipientName());
    }
}
