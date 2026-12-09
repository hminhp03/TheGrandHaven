package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.ReceptionSpaService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC-UNIT-053…055 — gói C (2026-11-02): lễ tân đặt buổi TRONG GÓI.
 *
 * <ul>
 *   <li>Dịch vụ còn đặt được trong gói: lễ tân tìm slot và đặt vào gói — không có dòng phí, trừ hạn mức phòng, người
 *       đặt "Lễ tân X" (Q25).</li>
 *   <li>Hạn mức vừa hết (người khác vừa đặt) → M3-005 / M3-006, KHÔNG tự chuyển sang tính phí.</li>
 *   <li>Đặt trả phí cho dịch vụ còn trong gói vẫn bị M3-018 (Q6); buổi trả phí phải có cách thanh toán.</li>
 * </ul>
 * Phòng 17 (gói 11): hạn mức 3 buổi — Deep Rest Massage (11) tối đa 2, Botanical Facial (13) tối đa 1. Đồng hồ 20/10
 * 08:00; therapist 25 có ca 22/10 12:30–17:30.
 */
class SpaReceptionIncludedTest {

    private static final int RECEPTION = 301;
    private static final LocalDateTime AT_1300 = LocalDateTime.parse("2026-10-22T13:00");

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
        db.accountNames.put(RECEPTION, "Rita Reception");
        return db;
    }

    private static ReceptionSpaService reception(FakeSpaDb db) {
        return db.services(FakeSpaDb.clockBase()).reception();
    }

    private static ExtraSpaBookingRequest included(int recipient, int service, LocalDateTime start, int therapist) {
        return new ExtraSpaBookingRequest(17, recipient, service, start, therapist, null, SpaBookingMode.INCLUDED);
    }

    private static boolean includedAvailable(ReceptionStayPageResponse page, int serviceId) {
        return page.getServices().stream().filter(s -> s.getSpaServiceId() == serviceId)
                .anyMatch(PaidServiceDto::isIncludedAvailable);
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-053
    @Test
    @DisplayName("TC-UNIT-053 Lễ tân đặt buổi trong gói: không ghi phí, trừ hạn mức phòng, người đặt là lễ tân, có audit")
    void receptionBooksIncludedSession() {
        SpaI18n.set(SpaI18n.VI);
        FakeSpaDb db = db();
        ReceptionStayPageResponse before = reception(db).getStayPage(17);
        assertEquals(3, before.getRemainingTotal());
        assertTrue(includedAvailable(before, 11));
        assertFalse(reception(db).findExtraSlots(17, 1003, 11, LocalDate.parse("2026-10-22")).isNoSlots(),
                "dịch vụ còn trong gói tìm slot được (trước gói C: M3-018)");

        SpaSessionResponse r = reception(db).bookExtraSession(RECEPTION, included(1003, 11, AT_1300, 25));
        SpaSession s = db.sessions.get(r.getSessionId());
        assertFalse(s.isExtra());
        assertNull(s.getPaymentMode());
        assertNull(s.getChargeAmount());
        assertEquals(0, db.countCalls("insertCharge"), "buổi trong gói không có dòng phí");
        assertEquals(1003, s.getRecipientGuestProfileId());
        assertEquals(RECEPTION, s.getBookedByAccountId());
        assertEquals(0, s.getBookedByGuestProfileId());
        assertEquals(25, s.getTherapistAccountId());
        assertEquals("Lễ tân Rita Reception", r.getBookedBy().getLabel());
        assertFalse(r.isExtra());

        ReceptionStayPageResponse after = reception(db).getStayPage(17);
        assertEquals(2, after.getRemainingTotal(), "trừ một buổi trong hạn mức phòng");
        assertTrue(includedAvailable(after, 11), "Deep Rest còn 1 buổi trong gói");
        assertEquals(1, after.getUpcomingSessions().size());
        AuditLog audit = db.audits.get(db.audits.size() - 1);
        assertEquals(RECEPTION, audit.getAccountId());
        assertTrue(audit.getDetails().contains("\"event\":\"SpaSessionScheduled\""));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-054
    @Test
    @DisplayName("TC-UNIT-054 Hạn mức vừa hết → M3-006 / M3-005, không tự chuyển sang tính phí; dịch vụ ngoài gói → M3-006")
    void includedLimitsAreRechecked() {
        FakeSpaDb db = db();
        // Botanical Facial tối đa 1 buổi: màn hình vừa hiện "trong gói", nhưng khách đã đặt trước một nhịp
        reception(db).bookExtraSession(RECEPTION, included(1002, 13, LocalDateTime.parse("2026-10-21T09:00"), 21));
        assertEquals("M3-006", code(() -> reception(db).bookExtraSession(RECEPTION,
                included(1003, 13, LocalDateTime.parse("2026-10-21T10:30"), 21))));
        assertEquals(0, db.countCalls("insertCharge"), "không lén ghi phí khi hết buổi trong gói");
        assertFalse(includedAvailable(reception(db).getStayPage(17), 13), "trang phòng chuyển dịch vụ sang trả phí");
        // Khi đó lễ tân đặt trả phí như cũ
        reception(db).bookExtraSession(RECEPTION, new ExtraSpaBookingRequest(17, 1003, 13,
                LocalDateTime.parse("2026-10-21T10:30"), 21, PaymentMode.ROOM, SpaBookingMode.PAID));
        assertEquals(1, db.countCalls("insertCharge"));

        // Hết toàn bộ hạn mức phòng → M3-005
        FakeSpaDb full = db();
        full.exhaustCredits(17, 1001);
        assertEquals("M3-005", code(() -> reception(full).bookExtraSession(RECEPTION, included(1003, 11, AT_1300, 25))));
        assertEquals(0, full.countCalls("insert"));

        // Dịch vụ không có trong gói không đặt "trong gói" được
        assertEquals("M3-006", code(() -> reception(db()).bookExtraSession(RECEPTION, included(1003, 14, AT_1300, 25))));
    }

    // ------------------------------------------------------------------------------------------- TC-UNIT-055
    @Test
    @DisplayName("TC-UNIT-055 Giữ quy tắc cũ: trả phí cho dịch vụ còn trong gói → M3-018; trả phí thiếu cách thanh toán → M3-001; người ngoài phòng → M3-014")
    void paidRulesUnchanged() {
        FakeSpaDb db = db();
        assertEquals("M3-018", code(() -> reception(db).bookExtraSession(RECEPTION, new ExtraSpaBookingRequest(17,
                1003, 11, AT_1300, 25, PaymentMode.ROOM, SpaBookingMode.PAID))));
        assertEquals("M3-001", code(() -> reception(db).bookExtraSession(RECEPTION, new ExtraSpaBookingRequest(17,
                1003, 14, AT_1300, 25, null, SpaBookingMode.PAID))));
        assertEquals("M3-001", code(() -> reception(db).bookExtraSession(RECEPTION, new ExtraSpaBookingRequest(17,
                1003, 14, AT_1300, 25, null))), "form cũ không gửi loại buổi → coi là trả phí");
        assertEquals("M3-014", code(() -> reception(db).bookExtraSession(RECEPTION, included(1005, 11, AT_1300, 25))));
        assertEquals(0, db.countCalls("insert"));
        // Buổi trong gói bỏ qua cách thanh toán nếu form vẫn gửi lên
        SpaSessionResponse r = reception(db).bookExtraSession(RECEPTION, new ExtraSpaBookingRequest(17, 1003, 11,
                AT_1300, 25, PaymentMode.PAY_AT_USE, SpaBookingMode.INCLUDED));
        assertNull(db.sessions.get(r.getSessionId()).getPaymentMode());
        assertEquals(0, db.countCalls("insertCharge"));
    }
}
