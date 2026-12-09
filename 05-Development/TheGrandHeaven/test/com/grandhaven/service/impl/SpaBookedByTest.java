package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.dto.response.SpaBookedBy;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.dao.DeclaredGuest;
import com.grandhaven.util.SpaI18n;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC-UNIT-040 — Q25: người đặt lịch của buổi spa. Giao diện không còn bước chọn người đặt (mặc định là chính khách
 * đang đăng nhập, hoặc chỉ ghi tài khoản bấm đặt khi họ không ở phòng); Service vẫn kiểm tra khóa người đặt nếu một yêu
 * cầu gửi lên: chỉ người ở CHÍNH phòng / gói đó (kể cả khách đi cùng chỉ có tên), còn người ở phòng / gói khác — kể cả
 * cùng một tài khoản — và người không thuộc phòng nào bị từ chối (M3-020); lễ tân đặt → "Lễ tân &lt;tên&gt;"; mọi màn
 * hình có chi tiết buổi đọc được người đặt.
 */
class SpaBookedByTest {

    private static final LocalDateTime AT_10 = LocalDateTime.parse("2026-10-21T10:00");

    private static SpaSessionService guest(FakeSpaDb db, Clock clock) {
        return db.services(clock).guest();
    }

    private static String code(Runnable r) {
        return assertThrows(BusinessException.class, r::run).getCode();
    }

    /** Phòng 17: tài khoản 1001 (người đặt phòng), 1002, 1003 + khách chỉ có tên 501, 502; phòng 18: khách 601. */
    private static FakeSpaDb withDeclaredGuests(boolean bookerStays) {
        FakeSpaDb db = FakeSpaDb.fixture();
        List<DeclaredGuest> room17 = new ArrayList<>(List.of(new DeclaredGuest(501, "Caseoh Mr"),
                new DeclaredGuest(502, "John Cena"), new DeclaredGuest(503, "Mr. Nam NoProfile")));
        if (bookerStays) {
            room17.add(new DeclaredGuest(504, "Peter Booker"));
        }
        db.declared.put(17, room17);
        db.declared.put(18, new ArrayList<>(List.of(new DeclaredGuest(601, "Other Room Guest"))));
        return db;
    }

    private static SpaBookingRequest request(Integer recipient, Integer bookedBy) {
        return new SpaBookingRequest(11, AT_10, 21, null, 17, recipient, bookedBy);
    }

    @Test
    @DisplayName("TC-UNIT-040 Không chọn người đặt → chính khách đang đăng nhập; lưu tài khoản bấm đặt; hiện đúng tên")
    void defaultBookerIsSelf() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(true);
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102, request(1003, null));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(1002, saved.getBookedByGuestProfileId());
        assertEquals(0, saved.getBookedByDeclarationId());
        assertEquals(102, saved.getBookedByAccountId());
        assertEquals(1003, saved.getRecipientGuestProfileId());          // người dùng liệu trình vẫn là người được đặt hộ
        assertEquals("Mai Member", r.getBookedBy().getLabel());
        assertFalse(r.getBookedBy().isViaOtherAccount());
    }

    @Test
    @DisplayName("TC-UNIT-040 Khách đi cùng chỉ có tên làm người đặt (máy người đó trục trặc) → ghi declaration + tài khoản đã bấm")
    void declaredGuestCanBeBooker() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(true);
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102, request(-501, -501));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(0, saved.getBookedByGuestProfileId());
        assertEquals(501, saved.getBookedByDeclarationId());
        assertEquals(102, saved.getBookedByAccountId());
        assertTrue(r.getBookedBy().isViaOtherAccount());
        assertEquals("Caseoh Mr (qua tài khoản Mai Member)", r.getBookedBy().getLabel());
        // Thành viên có tài khoản khác cũng chọn được làm người đặt
        SpaSessionResponse r2 = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T11:30"), 21, null, 17, 1002, 1001));
        assertEquals(1001, db.sessions.get(r2.getSessionId()).getBookedByGuestProfileId());
        assertEquals("Peter Booker (qua tài khoản Mai Member)", r2.getBookedBy().getLabel());
    }

    @Test
    @DisplayName("TC-UNIT-040 Người đặt không thuộc phòng nào của tài khoản (hoặc không ở đâu) → M3-020, không ghi gì")
    void bookerFromOtherRoomRejected() {
        for (int outsider : new int[] {-601, 1004, 1005}) {
            FakeSpaDb db = withDeclaredGuests(true);
            assertEquals("M3-020", code(() -> guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102,
                    request(1002, outsider))));
            assertEquals(0, db.countCalls("insert"), "không được ghi buổi khi người đặt sai phòng: " + outsider);
            assertTrue(db.issuedConnections.isEmpty(), "từ chối trước khi mở transaction");
        }
        // Buổi trả phí: cùng quy tắc
        FakeSpaDb paid = withDeclaredGuests(true);
        assertEquals("M3-020", code(() -> guest(paid, FakeSpaDb.clockBase()).bookPaidSession(1002, 102,
                new PaidSpaBookingRequest(15, AT_10, 21, null, PaymentMode.ROOM, 17, 1002, -601))));
        assertEquals(0, paid.countCalls("insert"));
    }

    @Test
    @DisplayName("TC-UNIT-040 Người ở phòng / gói khác — kể cả khi cùng một tài khoản — KHÔNG chọn được làm người đặt → M3-020, không ghi gì")
    void companionInOtherStayCannotBeBooker() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(true);
        db.declared.put(18, new ArrayList<>(List.of(new DeclaredGuest(601, "Other Room Guest"),
                new DeclaredGuest(602, "Xena Other"))));
        db.members.get(18).add(1002);   // 1002 ở cả phòng 17 lẫn phòng 18 (hai gói cùng một tài khoản)
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());

        // Người có tài khoản ở phòng 18 (1004) hoặc khách chỉ có tên ở phòng 18 (-601, -602) không làm người đặt buổi phòng 17
        for (int outsider : new int[] {1004, -601, -602}) {
            assertEquals("M3-020", code(() -> g.bookIncludedSession(1002, 102, request(1003, outsider))),
                    "người ở gói khác không được chọn làm người đặt: " + outsider);
        }
        assertEquals(0, db.countCalls("insert"), "không được ghi buổi khi người đặt ở gói khác");

        // Người đặt trong chính phòng 17 vẫn chọn được; buổi + quỹ buổi thuộc phòng 17
        SpaSessionResponse r = g.bookIncludedSession(1002, 102, request(1003, 1003));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(17, saved.getRoomBookingId());
        assertEquals(1003, saved.getRecipientGuestProfileId());
        assertEquals(1003, saved.getBookedByGuestProfileId());
        assertEquals(102, saved.getBookedByAccountId());
    }

    @Test
    @DisplayName("TC-UNIT-040 Thành viên chỉ ở phòng 17 cũng không chọn được người phòng 18 làm người đặt")
    void memberOfOneStayCannotPickOtherStayBooker() {
        FakeSpaDb db = withDeclaredGuests(true);
        db.declared.put(18, new ArrayList<>(List.of(new DeclaredGuest(601, "Other Room Guest"),
                new DeclaredGuest(602, "Xena Other"))));
        db.members.get(18).add(1002);   // chỉ 1002 thuộc cả hai phòng
        SpaSessionService g = guest(db, FakeSpaDb.clockBase());
        assertEquals("M3-020", code(() -> g.bookIncludedSession(1003, 103, request(1003, 1004))));
        assertEquals("M3-020", code(() -> g.bookIncludedSession(1003, 103, request(1003, -601))));
        assertEquals(0, db.countCalls("insert"), "không được ghi buổi khi người đặt sai gói");
    }

    @Test
    @DisplayName("TC-UNIT-040 Người đặt phòng không ở lại: mặc định không gắn người nào (hiện tên tài khoản), vẫn chọn được người trong phòng")
    void nonResidentBooker() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(false);
        SpaSessionResponse r = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1001, 101, request(1002, null));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(0, saved.getBookedByGuestProfileId());
        assertEquals(0, saved.getBookedByDeclarationId());
        assertEquals(101, saved.getBookedByAccountId());
        assertEquals("Peter Booker", r.getBookedBy().getLabel());
        // Không ở lại thì cũng không tự chọn mình làm người đặt được
        assertEquals("M3-020", code(() -> guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1001, 101,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T11:30"), 21, null, 17, 1002, 1001))));
        SpaSessionResponse r2 = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1001, 101,
                new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T11:30"), 21, null, 17, 1002, -502));
        assertEquals(502, db.sessions.get(r2.getSessionId()).getBookedByDeclarationId());
    }

    @Test
    @DisplayName("TC-UNIT-040 Lễ tân đặt ở màn lễ tân → không gắn người trong phòng, hiện 'Lễ tân <tên>' trên trang lễ tân và therapist")
    void receptionBooking() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(true);
        db.accountNames.put(301, "Robert Desk");
        SpaSessionResponse r = db.services(FakeSpaDb.clockBase()).reception().bookExtraSession(301,
                new ExtraSpaBookingRequest(17, -501, 14, LocalDateTime.parse("2026-10-22T13:00"), 25, PaymentMode.ROOM));
        SpaSession saved = db.sessions.get(r.getSessionId());
        assertEquals(0, saved.getBookedByGuestProfileId());
        assertEquals(0, saved.getBookedByDeclarationId());
        assertEquals(301, saved.getBookedByAccountId());
        StaySessionDto row = db.services(FakeSpaDb.clockBase()).reception().getStayPage(17).getUpcomingSessions()
                .stream().filter(s -> s.getSessionId() == r.getSessionId()).findFirst().orElseThrow();
        assertTrue(row.getBookedBy().isStaff());
        assertEquals("Lễ tân Robert Desk", row.getBookedBy().getLabel());
        assertEquals("Lễ tân Robert Desk", db.services(FakeSpaDb.clockAt("2026-10-22T08:00")).therapist()
                .getSessionDetail(25, r.getSessionId()).getSession().getBookedBy().getLabel());
    }

    @Test
    @DisplayName("TC-UNIT-040 Lịch trình / trang therapist đọc được người đặt; đổi lịch không đổi người đặt")
    void bookerShownEverywhereAndKeptOnReschedule() {
        SpaI18n.clear();
        FakeSpaDb db = withDeclaredGuests(true);
        int id = guest(db, FakeSpaDb.clockBase()).bookIncludedSession(1002, 102, request(1003, -502)).getSessionId();
        String expected = "John Cena (qua tài khoản Mai Member)";
        assertEquals(expected, guest(db, FakeSpaDb.clockBase()).getStaySessions(1001, 11).stream()
                .filter(s -> s.getSessionId() == id).findFirst().orElseThrow().getBookedBy().getLabel());
        assertEquals(expected, db.services(FakeSpaDb.clockAt("2026-10-21T09:00")).therapist()
                .getDailySchedule(21, AT_10.toLocalDate()).stream().filter(s -> s.getSessionId() == id).findFirst()
                .orElseThrow().getBookedBy().getLabel());
        // Người khác trong phòng đổi lịch: người đặt ban đầu giữ nguyên
        guest(db, FakeSpaDb.clockBase()).rescheduleSession(1003, 103,
                new SpaRescheduleRequest(id, LocalDateTime.parse("2026-10-21T11:30"), 21));
        assertEquals(502, db.sessions.get(id).getBookedByDeclarationId());
        assertEquals(102, db.sessions.get(id).getBookedByAccountId());
    }

    @Test
    @DisplayName("TC-UNIT-040 SpaBookedBy: nhãn tiếng Việt / tiếng Anh, buổi cũ 'Không rõ'")
    void labels() {
        try {
            SpaI18n.set(SpaI18n.VI);
            assertEquals("Không rõ", SpaBookedBy.unknown().getLabel());
            assertFalse(SpaBookedBy.of(null, " ", false, false).isKnown());
            assertEquals("Lan", SpaBookedBy.of("Lan", "Lan", false, false).getLabel());
            assertEquals("Lễ tân Robert", SpaBookedBy.of(null, "Robert", true, true).getLabel());
            SpaI18n.set(SpaI18n.EN);
            assertEquals("Unknown", SpaBookedBy.unknown().getLabel());
            assertEquals("Front desk · Robert", SpaBookedBy.of(null, "Robert", true, true).getLabel());
            assertEquals("Lan (via the account of Minh)", SpaBookedBy.of("Lan", "Minh", false, true).getLabel());
        } finally {
            SpaI18n.clear();
        }
    }
}
