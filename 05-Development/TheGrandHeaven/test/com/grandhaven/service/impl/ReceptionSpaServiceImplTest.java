package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StayMemberDto;
import com.grandhaven.dto.response.StaySearchResponse;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.service.ReceptionSpaService;
import com.grandhaven.spa.support.BusinessException;
import java.lang.reflect.Field;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-016, TC-UNIT-019 — {@link ReceptionSpaServiceImpl} và quyền riêng tư của DTO. */
class ReceptionSpaServiceImplTest {

    private static ReceptionSpaService svc(FakeSpaDb db, Clock clock) {
        return db.services(clock).reception();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    // ---------------------------------------------------------------- TC-UNIT-016
    @Test
    @DisplayName("TC-UNIT-016 Lý do trống / 201 ký tự → M3-001 không mở transaction; 200 ký tự được")
    void reasonValidation() {
        for (String bad : new String[] {null, "", "   ", "x".repeat(201)}) {
            FakeSpaDb db = FakeSpaDb.fixture();
            db.s801();
            assertEquals("M3-001", code(() -> svc(db, FakeSpaDb.clockAt("2026-10-21T08:00")).cancelSession(301,
                    new ReceptionCancelRequest(801, bad))));
            assertTrue(db.issuedConnections.isEmpty());
        }
        FakeSpaDb ok = FakeSpaDb.fixture();
        ok.s801();
        assertEquals("Cancelled", svc(ok, FakeSpaDb.clockAt("2026-10-21T08:00")).cancelSession(301,
                new ReceptionCancelRequest(801, "x".repeat(200))).getStatus());
    }

    @Test
    @DisplayName("TC-UNIT-016 Không áp 24 giờ: còn 2 giờ / 1 phút vẫn huỷ; đúng giờ bắt đầu → M3-009; buổi trả phí → dòng âm")
    void receptionCancelTiming() {
        for (String now : new String[] {"2026-10-21T08:00", "2026-10-21T09:59"}) {
            FakeSpaDb db = FakeSpaDb.fixture();
            db.s801();
            svc(db, FakeSpaDb.clockAt(now)).cancelSession(301, new ReceptionCancelRequest(801, "Therapist nghi om"));
            String audit = db.audits.get(db.audits.size() - 1).getDetails();
            assertTrue(audit.contains("\"cancelledBy\":\"RECEPTIONIST\"") && audit.contains("Therapist nghi om"));
            assertEquals(301, db.audits.get(db.audits.size() - 1).getAccountId());
        }
        FakeSpaDb started = FakeSpaDb.fixture();
        started.s801();
        assertEquals("M3-009", code(() -> svc(started, FakeSpaDb.clockAt("2026-10-21T10:00")).cancelSession(301,
                new ReceptionCancelRequest(801, "Khach nho"))));

        FakeSpaDb paid = FakeSpaDb.fixture();
        paid.s802();
        svc(paid, FakeSpaDb.clockBase()).cancelSession(301, new ReceptionCancelRequest(802, "Khach nho tai quay"));
        assertTrue(paid.calls.contains("insertCharge:12:Extra Spa Session:Huỷ spa: Hot Stone Ritual - session #802:-85.00:M3"));

        assertEquals("M3-003", code(() -> svc(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).cancelSession(301,
                new ReceptionCancelRequest(999999, "Khach nho"))));
    }

    // ---------------------------------------------------------------- TC-UNIT-019
    @Test
    @DisplayName("TC-UNIT-019 Người nhận không thuộc phòng → M3-014 trước khi mở transaction")
    void recipientMustBeLinked() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.exhaustCredits(17, 1001);
        assertEquals("M3-014", code(() -> svc(db, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, 1004, 14, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.ROOM))));
        assertTrue(db.issuedConnections.isEmpty());
    }

    @Test
    @DisplayName("UC15 Người nhận = người đang ở phòng (kể cả khách đi cùng không tài khoản, giống phía khách); đặt trả phí cho khách đó; người phòng khác → M3-014; ô gói có phòng đang xem")
    void recipientsIncludeDeclaredGuests() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.exhaustCredits(17, 1001);
        db.declared.put(17, new java.util.ArrayList<>(java.util.List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(501, "Caseoh Mr"))));
        db.declared.put(18, new java.util.ArrayList<>(java.util.List.of(
                new com.grandhaven.spa.support.dao.DeclaredGuest(601, "Other Room Guest"))));
        ReceptionStayPageResponse p = svc(db, FakeSpaDb.clockBase()).getStayPage(17);
        java.util.List<Integer> keys = p.getRecipients().stream().map(StayMemberDto::getGuestProfileId).toList();
        assertTrue(keys.contains(-501), keys.toString());
        assertFalse(keys.contains(-601), "khách phòng khác không được chọn");
        assertEquals(17, p.getStayChoices().get(0).getRoomBookingId());
        assertTrue(p.getStayChoices().stream().noneMatch(c -> c.getRoomBookingId() == 18), "phòng 18 khác người đặt");

        SpaSessionResponse r = svc(db, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, -501, 14, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.ROOM));
        assertEquals(501, db.sessions.get(r.getSessionId()).getRecipientDeclarationId());
        assertEquals(1, db.countCalls("insertCharge"));
        assertEquals("M3-014", code(() -> svc(db, FakeSpaDb.clockBase()).findExtraSlots(17, -601, 14,
                java.time.LocalDate.parse("2026-10-22"))));
        assertEquals("M3-014", code(() -> svc(db, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, -601, 14, LocalDateTime.parse("2026-10-22T15:00"), 25, PaymentMode.ROOM))));
    }

    @Test
    @DisplayName("TC-UNIT-019 Trang phòng: includedAvailable theo dịch vụ (Q6); folio; phòng chưa check-in → M3-002")
    void stayPage() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.session(701, 17, 1001, 11, 21, 31, "2026-10-23T09:00", false);
        db.session(702, 17, 1001, 13, 21, 33, "2026-10-23T11:00", false);
        ReceptionStayPageResponse p = svc(db, FakeSpaDb.clockBase()).getStayPage(17);
        assertEquals(1, p.getRemainingTotal());
        java.util.Map<Integer, Boolean> avail = new java.util.HashMap<>();
        p.getServices().forEach(s -> avail.put(s.getSpaServiceId(), s.isIncludedAvailable()));
        assertTrue(avail.get(11));    // dung 1/2, phong con buoi
        assertFalse(avail.get(13));   // het quota
        assertFalse(avail.get(14));   // khong thuoc goi
        assertTrue(p.isCanBook());
        assertEquals(3, p.getMembers().size());
        assertTrue(p.getMembers().get(0).isBooker());

        FakeSpaDb full = FakeSpaDb.fixture();
        full.exhaustCredits(17, 1001);
        ReceptionStayPageResponse p2 = svc(full, FakeSpaDb.clockBase()).getStayPage(17);
        assertTrue(p2.getServices().stream().noneMatch(s -> s.isIncludedAvailable()));
        assertTrue(p2.isFolioOpen());
        assertEquals(5, p2.getServices().size());
        assertFalse(svc(full, FakeSpaDb.clockBase()).getStayPage(18).isFolioOpen());
        assertEquals("M3-002", code(() -> svc(full, FakeSpaDb.clockBase()).getStayPage(19)));
    }

    @Test
    @DisplayName("TC-UNIT-019 Đặt PAY_AT_USE: 1 dòng phí 85.00; dịch vụ còn trong gói dưới khoá → M3-018; ngoài gói đặt được")
    void bookExtra() {
        FakeSpaDb db = FakeSpaDb.fixture();
        db.exhaustCredits(17, 1001);
        SpaSessionResponse r = svc(db, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, 1003, 14, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.PAY_AT_USE));
        assertEquals(1, db.countCalls("insertCharge"));
        assertEquals(1003, db.sessions.get(r.getSessionId()).getRecipientGuestProfileId());
        assertEquals("PAY_AT_USE", db.sessions.get(r.getSessionId()).getPaymentMode());

        FakeSpaDb left = FakeSpaDb.fixture();
        left.session(701, 17, 1001, 11, 21, 31, "2026-10-23T09:00", false);
        assertEquals("M3-018", code(() -> svc(left, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, 1003, 11, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.ROOM))));
        assertEquals(0, left.countCalls("insert"));
        // Gói C (2026-11-02): dịch vụ còn trong gói không bị chặn khi tìm slot nữa — lễ tân đặt nó VÀO GÓI
        // (xem SpaReceptionIncludedTest)
        assertFalse(svc(left, FakeSpaDb.clockBase()).findExtraSlots(17, 1003, 11,
                java.time.LocalDate.parse("2026-10-22")).isNoSlots());
        // Q6 (sua 2026-10-14): dich vu 14 ngoai goi → le tan dat duoc du phong con buoi (#7b)
        svc(left, FakeSpaDb.clockBase()).bookExtraSession(301,
                new ExtraSpaBookingRequest(17, 1003, 14, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.ROOM));
        assertEquals(1, left.countCalls("insertCharge"));
    }

    @Test
    @DisplayName("TC-UNIT-019 DTO lễ tân / therapist không có trường sức khoẻ; request không có giá / notes")
    void dtoPrivacy() {
        for (Class<?> c : new Class<?>[] {StaySearchResponse.class, ReceptionStayPageResponse.class,
            StayMemberDto.class, StaySessionDto.class, TherapistSessionResponse.class, SpaSessionResponse.class}) {
            for (Field f : c.getDeclaredFields()) {
                String n = f.getName().toLowerCase(Locale.ROOT);
                for (String banned : new String[] {"health", "condition", "allerg", "notes", "severity"}) {
                    assertFalse(n.contains(banned), c.getSimpleName() + "." + f.getName());   // Oracle: BR-03
                }
            }
        }
        for (Field f : ExtraSpaBookingRequest.class.getDeclaredFields()) {
            String n = f.getName().toLowerCase(Locale.ROOT);
            assertFalse(n.contains("price") || n.contains("amount") || n.contains("notes"), f.getName());
        }
    }

    @Test
    @DisplayName("Tìm phòng: từ khoá quá 100 ký tự → M3-001; tìm theo số villa")
    void search() {
        assertEquals("M3-001", code(() -> svc(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).searchStays("x".repeat(101))));
        assertEquals(1, svc(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).searchStays("V-102").size());
        assertEquals(2, svc(FakeSpaDb.fixture(), FakeSpaDb.clockBase()).searchStays("").size());
    }
}
