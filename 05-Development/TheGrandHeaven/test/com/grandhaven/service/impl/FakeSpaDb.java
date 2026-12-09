package com.grandhaven.service.impl;

import com.grandhaven.dao.SpaResourceLockDao;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.SpaBookedBy;
import com.grandhaven.dto.response.SpaCancelInfo;
import com.grandhaven.dto.response.LockedStay;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.dto.response.OverdueSessionRow;
import com.grandhaven.dto.response.SpaOutcome;
import com.grandhaven.dto.response.StaySessionRow;
import com.grandhaven.dto.response.TherapistSessionRow;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.SpaSession;
import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.spa.support.SpaCrypto;
import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.spa.support.dao.ActiveStay;
import com.grandhaven.spa.support.dao.DeclaredGuest;
import com.grandhaven.spa.support.dao.AuditLogDao;
import com.grandhaven.spa.support.dao.FolioDao;
import com.grandhaven.spa.support.dao.FolioLineItemDao;
import com.grandhaven.spa.support.dao.HealthProfileDao;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.spa.support.dao.StayMember;
import com.grandhaven.spa.support.dao.StaySearchRow;
import com.grandhaven.spa.support.dao.TreatmentRoomDao;
import com.grandhaven.util.SpaConnectionProvider;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Cơ sở dữ liệu GIẢ trong bộ nhớ cho unit test Module 3 (không dùng Mockito, không cần SQL Server).
 * Dữ liệu theo fixture FX-001…FX-005 của GRANDHAVEN-M3-TDD-002 §3. Mọi lời gọi DAO được ghi vào {@link #calls}
 * để kiểm tra thứ tự khoá (ADR-M3-001) và việc có / không gọi DAO.
 *
 * <p>Mỗi test tạo {@code FakeSpaDb.fixture()} MỚI (Props Isolation — không dùng chung trạng thái).
 */
public final class FakeSpaDb {

    public static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    // ---------------------------------------------------------------- data
    public final Map<Integer, ActiveStay> stays = new LinkedHashMap<>();
    public final Map<Integer, List<Integer>> members = new HashMap<>();
    /** Khách chỉ có bản khai lưu trú (không tài khoản) theo phòng — residence_declaration. */
    public final Map<Integer, List<DeclaredGuest>> declared = new HashMap<>();
    /** Số người của phòng (room_booking.guest_count) khi khoá; không có → 1. */
    public final Map<Integer, Integer> guestCounts = new HashMap<>();
    public final Map<Integer, Integer> packageIncluded = new HashMap<>();
    public final Map<Integer, List<SpaInclusion>> inclusions = new HashMap<>();
    public final Map<Integer, SpaService> services = new LinkedHashMap<>();
    public final List<TreatmentRoom> rooms = new ArrayList<>();
    public final List<Object[]> shifts = new ArrayList<>();   // {therapistId, start, end, available}
    public final Set<Integer> validTherapists = new HashSet<>();
    public final Map<Integer, String> accountNames = new HashMap<>();
    public final Map<Integer, Integer> gpAccount = new HashMap<>();
    public final Map<Integer, SpaSession> sessions = new LinkedHashMap<>();
    public final Map<Integer, Object[]> folios = new HashMap<>();   // rb → {folioId, status}
    public final List<Object[]> lineItems = new ArrayList<>();      // {id, folioId, type, desc, amount, date, module}
    public final List<AuditLog> audits = new ArrayList<>();
    public final List<Object[]> health = new ArrayList<>();         // {gp, category, name, severity, notesEnc, consent, deleted}

    /** Nhật ký lời gọi: "lockRoomBooking:17", "insert", "commit"… */
    public final List<String> calls = new ArrayList<>();
    /** Tên method DAO → lỗi SQL sẽ ném khi được gọi. */
    public final Map<String, SQLException> failOn = new HashMap<>();
    /** Connection giả đã cấp (để kiểm tra cùng một connection). */
    public final List<Connection> issuedConnections = new ArrayList<>();

    private int nextSessionId = 900;
    private int nextLineId = 500;

    // ---------------------------------------------------------------- fixture
    public static FakeSpaDb fixture() {
        SpaCrypto.initForTest(new byte[32]);
        FakeSpaDb db = new FakeSpaDb();
        db.guest(101, 1001, "Peter Booker");
        db.guest(102, 1002, "Mai Member");
        db.guest(103, 1003, "Nam NoProfile");
        db.guest(104, 1004, "Xena Other");
        db.guest(105, 1005, "Yuri NotIn");
        db.therapist(21, "Maya Chen", true);
        db.therapist(22, "Sofia Mendes", true);
        db.therapist(25, "Lan Tran", true);
        db.therapist(23, "Old Therapist", false);   // inactive
        db.therapist(24, "Desk Clerk", false);      // khong co role Spa Therapist

        db.service(11, "Deep Rest Massage", 60, "120.00", "Massage", true);
        db.service(12, "Grounding Massage", 60, "110.00", "Massage", true);
        db.service(13, "Botanical Facial", 75, "95.00", "Facial", true);
        db.service(14, "Hot Stone Ritual", 90, "85.00", "Massage", true);
        db.service(15, "Hydro Circuit", 45, "60.00", "Hydrotherapy", true);
        db.service(16, "Retired Wrap", 60, "50.00", "Massage", false);

        db.rooms.add(new TreatmentRoom(31, "Stillwater 1", "Massage", "Available"));
        db.rooms.add(new TreatmentRoom(32, "Stillwater 2", "massage", "Available"));
        db.rooms.add(new TreatmentRoom(33, "Garden Room", "Facial", "Available"));
        db.rooms.add(new TreatmentRoom(34, "Stillwater 3", "Massage", "Maintenance"));

        db.packageIncluded.put(11, 3);
        db.inclusions.put(11, List.of(
                new SpaInclusion(11, 2, "Deep Rest Massage", 60, new BigDecimal("120.00"), "Massage"),
                new SpaInclusion(13, 1, "Botanical Facial", 75, new BigDecimal("95.00"), "Facial")));

        db.stays.put(17, new ActiveStay(17, 11, 11, "V-102", "GH-TEST0011", LocalDate.of(2026, 10, 20),
                LocalDate.of(2026, 10, 24), 1001));
        db.members.put(17, new ArrayList<>(List.of(1002, 1003)));
        db.folios.put(17, new Object[] {12, "Open"});
        db.stays.put(18, new ActiveStay(18, 12, 11, "V-201", "GH-TEST0012", LocalDate.of(2026, 10, 19),
                LocalDate.of(2026, 10, 22), 1004));
        db.members.put(18, new ArrayList<>());
        db.folios.put(18, new Object[] {13, "Finalized"});

        // FX-004 (Q11)
        db.shift(21, "2026-10-21T08:00", "2026-10-21T13:00", true);
        db.shift(22, "2026-10-21T12:30", "2026-10-21T17:30", true);
        db.shift(25, "2026-10-21T17:00", "2026-10-21T22:00", true);
        db.shift(23, "2026-10-21T08:00", "2026-10-21T13:00", true);
        db.shift(24, "2026-10-21T08:00", "2026-10-21T13:00", true);
        db.shift(22, "2026-10-22T08:00", "2026-10-22T13:00", true);
        db.shift(25, "2026-10-22T12:30", "2026-10-22T17:30", true);
        db.shift(21, "2026-10-22T17:00", "2026-10-22T22:00", false);
        db.shift(21, "2026-10-24T08:00", "2026-10-24T13:00", true);

        // FX-005
        db.health(1002, "PHYSICAL_CONDITION", "Lower-back sensitivity", "Moderate", "Prefers light pressure", true, false);
        db.health(1002, "PHYSICAL_CONDITION", "Knee injury", "Mild", "Avoid knees", false, false);
        db.health(1002, "PHYSICAL_CONDITION", "Old shoulder strain", "Mild", "Old", true, true);
        db.health(1002, "FOOD_ALLERGY", "Peanut", "Severe", "Peanut", true, false);
        db.health(1002, "DIETARY_PREFERENCE", "Vegan", null, "Vegan", true, false);
        db.health(1001, "PHYSICAL_CONDITION", "Neck stiffness", "Mild", "Neck", true, false);
        db.health(1004, "PHYSICAL_CONDITION", "Ankle sprain", "Mild", "Ankle", false, false);
        return db;
    }

    public static Clock clockAt(String isoLocal) {
        return Clock.fixed(LocalDateTime.parse(isoLocal).atZone(VN).toInstant(), VN);
    }

    /** FX-006: 20/10/2026 08:00 giờ VN. */
    public static Clock clockBase() {
        return Clock.fixed(Instant.parse("2026-10-20T01:00:00Z"), VN);
    }

    public void guest(int accountId, int gp, String name) {
        accountNames.put(accountId, name);
        gpAccount.put(gp, accountId);
    }

    public void therapist(int accountId, String name, boolean valid) {
        accountNames.put(accountId, name);
        if (valid) {
            validTherapists.add(accountId);
        }
    }

    public void service(int id, String name, int minutes, String price, String category, boolean active) {
        services.put(id, new SpaService(id, name, name + " description", minutes, new BigDecimal(price), category,
                active));
    }

    public void shift(int therapistId, String from, String to, boolean available) {
        shifts.add(new Object[] {therapistId, LocalDateTime.parse(from), LocalDateTime.parse(to), available});
    }

    public void health(int gp, String category, String name, String severity, String note, boolean consent,
            boolean deleted) {
        health.add(new Object[] {gp, category, name, severity, SpaCrypto.encrypt(note), consent, deleted});
    }

    /** Thêm một phiên (mặc định Scheduled). */
    public SpaSession session(int id, int rb, int recipient, int service, int therapist, int room, String start,
            boolean extra) {
        SpaService sv = services.get(service);
        SpaSession s = new SpaSession();
        s.setSessionId(id);
        s.setRoomBookingId(rb);
        // recipient là KHOÁ người nhận: dương = tài khoản, âm = khách chỉ có bản khai lưu trú
        s.setRecipientGuestProfileId(RecipientKey.profileId(recipient));
        s.setRecipientDeclarationId(RecipientKey.declarationId(recipient));
        s.setSpaServiceId(service);
        s.setTherapistAccountId(therapist);
        s.setTreatmentRoomId(room);
        s.setStartTime(LocalDateTime.parse(start));
        s.setEndTime(s.getStartTime().plusMinutes(sv.getDurationMinutes()));
        s.setSessionDate(s.getStartTime().toLocalDate());
        s.setSessionStatus("Scheduled");
        s.setExtra(extra);
        if (extra) {
            s.setPaymentMode("ROOM");
            s.setChargeAmount(sv.getPrice());
        }
        sessions.put(id, s);
        nextSessionId = Math.max(nextSessionId, id + 1);
        return s;
    }

    // Phien mau cua TDD-002 §4
    public SpaSession s801() { return session(801, 17, 1002, 11, 21, 31, "2026-10-21T10:00", false); }
    public SpaSession s802() {
        SpaSession s = session(802, 17, 1002, 14, 22, 31, "2026-10-22T10:00", true);
        lineItems.add(new Object[] {nextLineId++, 12, "Extra Spa Session", "Spa: Hot Stone Ritual - session #802",
            new BigDecimal("85.00"), LocalDateTime.parse("2026-10-20T08:00"), "M3"});
        return s;
    }
    public SpaSession s803() { return session(803, 17, 1003, 13, 21, 33, "2026-10-21T11:00", false); }
    public SpaSession s804() { return session(804, 18, 1004, 11, 21, 32, "2026-10-21T08:00", false); }
    public SpaSession s805() { return session(805, 17, 1002, 11, 22, 32, "2026-10-22T12:00", false); }

    /** Dùng hết 3 buổi trong gói của phòng (3 phiên Completed ngày 20/10). */
    public void exhaustCredits(int rb, int recipient) {
        for (int i = 0; i < 3; i++) {
            SpaSession s = session(700 + rb * 3 + i, rb, recipient, i == 2 ? 13 : 11, 21, i == 2 ? 33 : 31,
                    String.format("2026-10-20T%02d:00", 8 + i), false);
            s.setSessionStatus("Completed");
            s.setCompletedAt(s.getEndTime());
        }
    }

    public int countCalls(String prefix) {
        int n = 0;
        for (String c : calls) {
            if (c.startsWith(prefix)) {
                n++;
            }
        }
        return n;
    }

    public int indexOfCall(String prefix) {
        for (int i = 0; i < calls.size(); i++) {
            if (calls.get(i).startsWith(prefix)) {
                return i;
            }
        }
        return -1;
    }

    private void hit(String call) throws SQLException {
        calls.add(call);
        String key = call.contains(":") ? call.substring(0, call.indexOf(':')) : call;
        SQLException e = failOn.get(key);
        if (e != null) {
            throw e;
        }
    }

    // ---------------------------------------------------------------- wiring
    public SpaServiceFactory.Daos daos() {
        return new SpaServiceFactory.Daos(new Sessions(), new Locks(), new Schedules(), new Services(), new Rooms(),
                new Packages(), new RoomBookings(), new Folios(), new LineItems(), new Health(), new Audits());
    }

    public SpaConnectionProvider connections() {
        return () -> {
            Connection c = fakeConnection();
            issuedConnections.add(c);
            return c;
        };
    }

    public SpaServiceFactory.Services services(Clock clock) {
        return SpaServiceFactory.create(daos(), SpaSchedulingPolicy.defaults(), connections(), clock);
    }

    /** Connection giả: ghi commit / rollback / close / câu lệnh Statement vào {@link #calls}. */
    public Connection fakeConnection() {
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commit":
                        case "rollback":
                        case "close":
                            calls.add(method.getName());
                            return null;
                        case "setAutoCommit":
                            calls.add("autoCommit:" + args[0]);
                            return null;
                        case "createStatement":
                            return Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Statement.class},
                                    (p2, m2, a2) -> {
                                        if ("execute".equals(m2.getName())) {
                                            calls.add("sql:" + a2[0]);
                                            return false;
                                        }
                                        return null;
                                    });
                        case "isClosed":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "FakeConnection@" + System.identityHashCode(proxy);
                        default:
                            return null;
                    }
                });
    }

    // ---------------------------------------------------------------- helpers
    private static boolean overlaps(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    private boolean isMember(int rb, int gp) {
        ActiveStay st = stays.get(rb);
        return st != null && (st.bookerGuestProfileId() == gp || members.getOrDefault(rb, List.of()).contains(gp));
    }

    private GuestSessionRow guestRow(SpaSession s) {
        return new GuestSessionRow(s.getSessionId(), s.getRoomBookingId(), s.getRecipientGuestProfileId(),
                s.getSpaServiceId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), s.getSessionStatus(),
                s.isExtra(), s.getPaymentMode(), s.getChargeAmount(), services.get(s.getSpaServiceId()).getServiceName(),
                roomName(s.getTreatmentRoomId()), accountNames.get(s.getTherapistAccountId()), s.getTherapistAccountId(),
                s.getRecipientDeclarationId(), bookedBy(s), cancelInfo(s));
    }

    /** Gói B: vai trò huỷ "phía spa" — buổi huỷ bởi các vai trò này vẫn hiện trong lịch trình phòng. */
    private static final java.util.Set<String> SPA_SIDE_ROLES = java.util.Set.of("THERAPIST", "RECEPTION", "ADMIN");

    /** Gói B: người huỷ + lý do như SpaSessionDaoImpl đọc (KHÔNG có ghi chú riêng của therapist). */
    SpaCancelInfo cancelInfo(SpaSession s) {
        if (!"Cancelled".equals(s.getSessionStatus()) || s.getCancelledByRole() == null) {
            return SpaCancelInfo.none();
        }
        return SpaCancelInfo.of(s.getCancelledByRole(), s.getCancelReasonCode(), s.getCancelReasonText(),
                s.getCancelledByAccountId() > 0 ? accountNames.get(s.getCancelledByAccountId()) : null,
                s.getCancelledAt());
    }

    /**
     * Q25 — người đặt lịch như {@code SpaSessionDaoImpl} đọc: tên người ở phòng (tài khoản / khách chỉ có tên), tên
     * tài khoản đã bấm đặt; tài khoản không gắn hồ sơ khách nào coi là nhân viên (lễ tân).
     */
    SpaBookedBy bookedBy(SpaSession s) {
        String person = null;
        Integer personAccount = null;
        if (s.getBookedByGuestProfileId() > 0) {
            personAccount = gpAccount.get(s.getBookedByGuestProfileId());
            person = accountNames.get(personAccount);
        } else if (s.getBookedByDeclarationId() > 0) {
            for (DeclaredGuest g : declared.getOrDefault(s.getRoomBookingId(), List.of())) {
                if (g.declarationId() == s.getBookedByDeclarationId()) {
                    person = g.guestName();
                }
            }
        }
        int account = s.getBookedByAccountId();
        boolean staff = account > 0 && !gpAccount.containsValue(account);
        boolean via = account > 0 && (personAccount == null || personAccount != account);
        return SpaBookedBy.of(person, account > 0 ? accountNames.get(account) : null, staff, via);
    }

    /** Gói A: ghi kết quả buổi như các câu UPDATE của SpaSessionDaoImpl (trạng thái + người đóng). */
    private static void close(SpaSession cur, String status, LocalDateTime done, LocalDateTime recordedAt, int by,
            String source, String reason) {
        cur.setSessionStatus(status);
        cur.setCompletedAt(done);
        cur.setOutcomeRecordedAt(recordedAt);
        cur.setOutcomeByAccountId(by);
        cur.setOutcomeSource(source);
        cur.setOutcomeCorrectionReason(reason);
    }

    /** Gói A: người đã đóng buổi như SpaSessionDaoImpl đọc (tên tài khoản đã đóng). */
    SpaOutcome outcome(SpaSession s) {
        return SpaOutcome.of(s.getOutcomeSource(),
                s.getOutcomeByAccountId() > 0 ? accountNames.get(s.getOutcomeByAccountId()) : null,
                s.getOutcomeRecordedAt(), s.getOutcomeCorrectionReason());
    }

    /** Tên người nhận: tài khoản hoặc khách chỉ có bản khai. */
    private String recipientName(SpaSession s) {
        if (s.getRecipientDeclarationId() > 0) {
            for (DeclaredGuest g : declared.getOrDefault(s.getRoomBookingId(), List.of())) {
                if (g.declarationId() == s.getRecipientDeclarationId()) {
                    return g.guestName();
                }
            }
            return null;
        }
        return accountNames.get(gpAccount.get(s.getRecipientGuestProfileId()));
    }

    private String roomName(int id) {
        for (TreatmentRoom r : rooms) {
            if (r.getTreatmentRoomId() == id) {
                return r.getRoomName();
            }
        }
        return "?";
    }

    private TherapistSessionRow therapistRow(SpaSession s) {
        return new TherapistSessionRow(s.getSessionId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(),
                s.getSessionStatus(), s.isExtra(), recipientName(s), accountNames.get(s.getTherapistAccountId()),
                services.get(s.getSpaServiceId()).getServiceName(), roomName(s.getTreatmentRoomId()),
                stays.containsKey(s.getRoomBookingId()) ? stays.get(s.getRoomBookingId()).villaNumber() : null,
                s.getNotes(), bookedBy(s), outcome(s));
    }

    /** Hàng cho Admin: giống hàng của therapist nhưng không bao giờ mang ghi chú trong danh sách ngày (BR-03). */
    private TherapistSessionRow adminRow(SpaSession s, boolean withNotes) {
        TherapistSessionRow r = therapistRow(s);
        return withNotes ? r : new TherapistSessionRow(r.sessionId(), r.sessionDate(), r.startTime(), r.endTime(),
                r.sessionStatus(), r.extra(), r.guestName(), r.therapistName(), r.serviceName(), r.roomName(),
                r.villaNumber(), null, r.bookedBy(), r.outcome());
    }

    private static boolean visibleToAdmin(SpaSession s) {
        String st = s.getSessionStatus();
        return "Scheduled".equals(st) || "Completed".equals(st) || "No-Show".equals(st);
    }

    private static SpaSession copy(SpaSession s) {
        SpaSession c = new SpaSession();
        c.setSessionId(s.getSessionId());
        c.setRoomBookingId(s.getRoomBookingId());
        c.setRecipientGuestProfileId(s.getRecipientGuestProfileId());
        c.setRecipientDeclarationId(s.getRecipientDeclarationId());
        c.setSpaServiceId(s.getSpaServiceId());
        c.setTherapistAccountId(s.getTherapistAccountId());
        c.setTreatmentRoomId(s.getTreatmentRoomId());
        c.setSessionDate(s.getSessionDate());
        c.setStartTime(s.getStartTime());
        c.setEndTime(s.getEndTime());
        c.setSessionStatus(s.getSessionStatus());
        c.setExtra(s.isExtra());
        c.setPaymentMode(s.getPaymentMode());
        c.setChargeAmount(s.getChargeAmount());
        c.setNotes(s.getNotes());
        c.setCompletedAt(s.getCompletedAt());
        c.setBookedByGuestProfileId(s.getBookedByGuestProfileId());
        c.setBookedByDeclarationId(s.getBookedByDeclarationId());
        c.setBookedByAccountId(s.getBookedByAccountId());
        c.setCancelledAt(s.getCancelledAt());
        c.setCancelledByAccountId(s.getCancelledByAccountId());
        c.setCancelledByRole(s.getCancelledByRole());
        c.setCancelReasonCode(s.getCancelReasonCode());
        c.setCancelReasonText(s.getCancelReasonText());
        c.setCancelNote(s.getCancelNote());
        c.setCoupleGroupId(s.getCoupleGroupId());
        return c;
    }

    // ---------------------------------------------------------------- DAO fakes
    final class Sessions implements SpaSessionDao {
        @Override
        public void requireAdminAccess(Connection conn, int accountId) throws SQLException {
            hit("requireAdminAccess:" + accountId);
            if (accountId != 99) {
                throw new com.grandhaven.spa.support.BusinessException("M3-004");
            }
        }

        private boolean overlap(java.util.function.Predicate<SpaSession> who, LocalDateTime start, LocalDateTime end,
                Integer exclude) {
            for (SpaSession s : sessions.values()) {
                if (who.test(s) && "Scheduled".equals(s.getSessionStatus())
                        && (exclude == null || s.getSessionId() != exclude)
                        && overlaps(s.getStartTime(), s.getEndTime(), start, end)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean existsOverlapForTherapist(Connection c, int id, LocalDateTime s, LocalDateTime e, Integer ex)
                throws SQLException {
            hit("existsOverlapForTherapist:" + id + ":" + ex);
            return overlap(x -> x.getTherapistAccountId() == id, s, e, ex);
        }

        @Override
        public boolean existsOverlapForRoom(Connection c, int id, LocalDateTime s, LocalDateTime e, Integer ex)
                throws SQLException {
            hit("existsOverlapForRoom:" + id + ":" + ex);
            return overlap(x -> x.getTreatmentRoomId() == id, s, e, ex);
        }

        @Override
        public boolean existsOverlapForRecipient(Connection c, int id, LocalDateTime s, LocalDateTime e, Integer ex)
                throws SQLException {
            hit("existsOverlapForRecipient:" + id + ":" + ex);
            return overlap(x -> x.getRecipientGuestProfileId() == id, s, e, ex);
        }

        @Override
        public boolean existsOverlapForDeclaration(Connection c, int id, LocalDateTime s, LocalDateTime e, Integer ex)
                throws SQLException {
            hit("existsOverlapForDeclaration:" + id + ":" + ex);
            return overlap(x -> x.getRecipientDeclarationId() == id, s, e, ex);
        }

        @Override
        public List<OccupiedInterval> findOccupyingByDate(LocalDate date, Integer exclude) throws SQLException {
            hit("findOccupyingByDate:" + date + ":" + exclude);
            List<OccupiedInterval> out = new ArrayList<>();
            for (SpaSession s : sessions.values()) {
                if (s.getSessionDate().equals(date) && "Scheduled".equals(s.getSessionStatus())
                        && (exclude == null || s.getSessionId() != exclude)) {
                    out.add(new OccupiedInterval(s.getSessionId(),
                            RecipientKey.of(s.getRecipientGuestProfileId(), s.getRecipientDeclarationId()),
                            s.getTherapistAccountId(), s.getTreatmentRoomId(), s.getStartTime(), s.getEndTime()));
                }
            }
            return out;
        }

        @Override
        public int countRecipientSessionsOnDate(Connection c, int key, LocalDate date, Integer ex)
                throws SQLException {
            hit("countRecipientSessionsOnDate:" + key + ":" + date + ":" + ex);
            int n = 0;
            for (SpaSession s : sessions.values()) {
                if (RecipientKey.of(s.getRecipientGuestProfileId(), s.getRecipientDeclarationId()) == key
                        && s.getSessionDate().equals(date) && !"Cancelled".equals(s.getSessionStatus())
                        && (ex == null || s.getSessionId() != ex)) {
                    n++;
                }
            }
            return n;
        }

        @Override
        public int countGuestCancelsBetween(Connection c, int rb, LocalDateTime from, LocalDateTime to)
                throws SQLException {
            hit("countGuestCancelsBetween:" + rb + ":" + from.toLocalDate());
            // SYNC [S23]: huỷ một cặp liệu trình đôi tính là MỘT lần huỷ
            Set<Integer> cancels = new HashSet<>();
            for (SpaSession s : sessions.values()) {
                if (s.getRoomBookingId() == rb && "Cancelled".equals(s.getSessionStatus())
                        && "GUEST".equals(s.getCancelledByRole()) && s.getCancelledAt() != null
                        && !s.getCancelledAt().isBefore(from) && s.getCancelledAt().isBefore(to)) {
                    cancels.add(s.getCoupleGroupId() > 0 ? s.getCoupleGroupId() : -s.getSessionId());
                }
            }
            return cancels.size();
        }

        @Override
        public int countIncludedUsed(Connection c, int rb) throws SQLException {
            hit("countIncludedUsed:" + rb);
            int n = 0;
            for (SpaSession s : sessions.values()) {
                if (s.getRoomBookingId() == rb && !s.isExtra() && !"Cancelled".equals(s.getSessionStatus())) {
                    n++;
                }
            }
            return n;
        }

        @Override
        public int countIncludedUsedByService(Connection c, int rb, int svc) throws SQLException {
            hit("countIncludedUsedByService:" + rb + ":" + svc);
            int n = 0;
            for (SpaSession s : sessions.values()) {
                if (s.getRoomBookingId() == rb && !s.isExtra() && !"Cancelled".equals(s.getSessionStatus())
                        && s.getSpaServiceId() == svc) {
                    n++;
                }
            }
            return n;
        }

        @Override
        public int insert(Connection c, SpaSession s) throws SQLException {
            hit("insert");
            SpaSession saved = copy(s);
            saved.setSessionId(nextSessionId++);
            sessions.put(saved.getSessionId(), saved);
            return saved.getSessionId();
        }

        @Override
        public int setCoupleGroup(Connection c, int id, int group) throws SQLException {
            hit("setCoupleGroup:" + id + ":" + group);
            SpaSession cur = sessions.get(id);
            if (cur == null) {
                return 0;
            }
            cur.setCoupleGroupId(group);
            return 1;
        }

        @Override
        public Integer findCouplePartnerId(Connection c, int id) throws SQLException {
            hit("findCouplePartnerId:" + id);
            SpaSession cur = sessions.get(id);
            if (cur == null || cur.getCoupleGroupId() <= 0) {
                return null;
            }
            for (SpaSession s : sessions.values()) {
                if (s.getSessionId() != id && s.getCoupleGroupId() == cur.getCoupleGroupId()) {
                    return s.getSessionId();
                }
            }
            return null;
        }

        @Override
        public List<Integer> findRoomOverlapSessionIds(Connection c, int room, LocalDateTime start,
                LocalDateTime end) throws SQLException {
            hit("findRoomOverlapSessionIds:" + room);
            List<Integer> out = new ArrayList<>();
            for (SpaSession s : sessions.values()) {
                if (s.getTreatmentRoomId() == room && "Scheduled".equals(s.getSessionStatus())
                        && overlaps(s.getStartTime(), s.getEndTime(), start, end)) {
                    out.add(s.getSessionId());
                }
            }
            return out;
        }

        @Override
        public int updateSchedule(Connection c, SpaSession s) throws SQLException {
            hit("updateSchedule:" + s.getSessionId());
            SpaSession cur = sessions.get(s.getSessionId());
            if (cur == null || !"Scheduled".equals(cur.getSessionStatus())) {
                return 0;
            }
            cur.setTherapistAccountId(s.getTherapistAccountId());
            cur.setTreatmentRoomId(s.getTreatmentRoomId());
            cur.setSessionDate(s.getSessionDate());
            cur.setStartTime(s.getStartTime());
            cur.setEndTime(s.getEndTime());
            return 1;
        }

        @Override
        public int updateStatusByTherapist(Connection c, int id, int therapist, String status, LocalDateTime done,
                LocalDateTime recordedAt) throws SQLException {
            hit("updateStatusByTherapist:" + id + ":" + status + ":" + done);
            SpaSession cur = sessions.get(id);
            if (cur == null || cur.getTherapistAccountId() != therapist || !"Scheduled".equals(cur.getSessionStatus())) {
                return 0;
            }
            close(cur, status, done, recordedAt, therapist, "THERAPIST", null);
            return 1;
        }

        @Override
        public int closeScheduledByStaff(Connection c, int id, String status, LocalDateTime done,
                LocalDateTime recordedAt, int by, String source) throws SQLException {
            hit("closeScheduledByStaff:" + id + ":" + status + ":" + source);
            SpaSession cur = sessions.get(id);
            if (cur == null || !"Scheduled".equals(cur.getSessionStatus())) {
                return 0;
            }
            close(cur, status, done, recordedAt, by, source, null);
            return 1;
        }

        @Override
        public int correctClosedOutcome(Connection c, int id, String from, String to, LocalDateTime done,
                LocalDateTime recordedAt, int admin, String reason) throws SQLException {
            hit("correctClosedOutcome:" + id + ":" + from + ">" + to);
            SpaSession cur = sessions.get(id);
            if (cur == null || !from.equals(cur.getSessionStatus())) {
                return 0;
            }
            close(cur, to, done, recordedAt, admin, "ADMIN", reason);
            return 1;
        }

        @Override
        public int cancelClosedByAdmin(Connection c, int id, String from, LocalDateTime cancelledAt, int admin,
                String reason) throws SQLException {
            hit("cancelClosedByAdmin:" + id + ":" + from);
            SpaSession cur = sessions.get(id);
            if (cur == null || !from.equals(cur.getSessionStatus())) {
                return 0;
            }
            cur.setSessionStatus("Cancelled");
            cur.setCompletedAt(null);
            cur.setOutcomeRecordedAt(null);
            cur.setOutcomeByAccountId(0);
            cur.setOutcomeSource(null);
            cur.setOutcomeCorrectionReason(null);
            cur.setCancelledAt(cancelledAt);
            cur.setCancelledByAccountId(admin);
            cur.setCancelledByRole("ADMIN");
            cur.setCancelReasonCode("OUTCOME_CORRECTION");
            cur.setCancelReasonText(reason);
            return 1;
        }

        @Override
        public List<OverdueSessionRow> findOverdueScheduled(LocalDateTime endedAtOrBefore) throws SQLException {
            hit("findOverdueScheduled:" + endedAtOrBefore);
            List<OverdueSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> "Scheduled".equals(s.getSessionStatus()) && !s.getEndTime().isAfter(endedAtOrBefore))
                    .sorted(Comparator.comparing(SpaSession::getEndTime).thenComparingInt(SpaSession::getSessionId))
                    .forEach(s -> out.add(new OverdueSessionRow(s.getSessionId(), s.getRoomBookingId(),
                            stays.containsKey(s.getRoomBookingId()) ? stays.get(s.getRoomBookingId()).villaNumber()
                                    : null, s.getStartTime(), s.getEndTime(), recipientName(s),
                            accountNames.get(s.getTherapistAccountId()),
                            services.get(s.getSpaServiceId()).getServiceName())));
            return out;
        }

        @Override
        public List<StaySessionRow> findStartedByRoomBooking(int rb, LocalDateTime now) throws SQLException {
            hit("findStartedByRoomBooking:" + rb);
            List<StaySessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getRoomBookingId() == rb && visibleToAdmin(s) && !s.getStartTime().isAfter(now))
                    .sorted(Comparator.comparing(SpaSession::getStartTime).reversed()
                            .thenComparing(Comparator.comparingInt(SpaSession::getSessionId).reversed()))
                    .forEach(s -> out.add(new StaySessionRow(s.getSessionId(), s.getStartTime(), s.getEndTime(),
                            s.isExtra(), s.getPaymentMode(), s.getChargeAmount(),
                            services.get(s.getSpaServiceId()).getServiceName(), roomName(s.getTreatmentRoomId()),
                            recipientName(s), accountNames.get(s.getTherapistAccountId()), bookedBy(s),
                            s.getSessionStatus(), outcome(s))));
            return out;
        }

        @Override
        public int cancelScheduled(Connection c, int id, LocalDateTime at, int by, String role, String code,
                String text, String note) throws SQLException {
            hit("cancelScheduled:" + id + ":" + role + ":" + code);
            SpaSession cur = sessions.get(id);
            if (cur == null || !"Scheduled".equals(cur.getSessionStatus())) {
                return 0;
            }
            cur.setSessionStatus("Cancelled");
            cur.setCancelledAt(at);
            cur.setCancelledByAccountId(by);
            cur.setCancelledByRole(role);
            cur.setCancelReasonCode(code);
            cur.setCancelReasonText(text);
            cur.setCancelNote(note);
            return 1;
        }

        @Override
        public int updateTherapist(Connection c, int id, int from, int to) throws SQLException {
            hit("updateTherapist:" + id + ":" + from + ">" + to);
            SpaSession cur = sessions.get(id);
            if (cur == null || !"Scheduled".equals(cur.getSessionStatus()) || cur.getTherapistAccountId() != from) {
                return 0;
            }
            cur.setTherapistAccountId(to);
            return 1;
        }

        @Override
        public List<TherapistSessionRow> findUpcomingForTherapist(int therapist, LocalDateTime now)
                throws SQLException {
            hit("findUpcomingForTherapist:" + therapist);
            List<TherapistSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getTherapistAccountId() == therapist && "Scheduled".equals(s.getSessionStatus())
                            && s.getEndTime().isAfter(now))
                    .sorted(Comparator.comparing(SpaSession::getStartTime).thenComparingInt(SpaSession::getSessionId))
                    .forEach(s -> out.add(therapistRow(s)));
            return out;
        }

        @Override
        public SpaSession findSessionById(Connection c, int id) throws SQLException {
            hit("findSessionById:" + id);
            SpaSession s = sessions.get(id);
            return s == null ? null : copy(s);
        }

        @Override
        public List<TherapistSessionRow> findDailyForTherapist(int therapist, LocalDate date) throws SQLException {
            hit("findDailyForTherapist:" + therapist + ":" + date);
            List<TherapistSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getTherapistAccountId() == therapist && s.getSessionDate().equals(date)
                            && !"Cancelled".equals(s.getSessionStatus()))
                    .sorted(Comparator.comparing(SpaSession::getStartTime))
                    .forEach(s -> out.add(therapistRow(s)));
            return out;
        }

        @Override
        public TherapistSessionRow findByIdAndTherapist(int id, int therapist) throws SQLException {
            hit("findByIdAndTherapist:" + id + ":" + therapist);
            SpaSession s = sessions.get(id);
            if (s == null || s.getTherapistAccountId() != therapist || "Cancelled".equals(s.getSessionStatus())) {
                return null;
            }
            return therapistRow(s);
        }

        @Override
        public List<TherapistSessionRow> findDailyForAdmin(LocalDate date) throws SQLException {
            hit("findDailyForAdmin:" + date);
            List<TherapistSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getSessionDate().equals(date) && visibleToAdmin(s))
                    .sorted(Comparator.comparing(SpaSession::getStartTime).thenComparing(SpaSession::getSessionId))
                    .forEach(s -> out.add(adminRow(s, false)));
            return out;
        }

        @Override
        public TherapistSessionRow findByIdForAdmin(int id) throws SQLException {
            hit("findByIdForAdmin:" + id);
            SpaSession s = sessions.get(id);
            return s == null || !visibleToAdmin(s) ? null : adminRow(s, true);
        }

        @Override
        public List<GuestSessionRow> findUpcomingByRecipient(int gp, LocalDateTime now) throws SQLException {
            hit("findUpcomingByRecipient:" + gp);
            List<GuestSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getRecipientGuestProfileId() == gp && s.getEndTime().isAfter(now)
                            && "Scheduled".equals(s.getSessionStatus()))
                    .sorted(Comparator.comparing(SpaSession::getStartTime))
                    .forEach(s -> out.add(guestRow(s)));
            return out;
        }

        @Override
        public List<GuestSessionRow> findUpcomingByDeclaration(int declarationId, LocalDateTime now)
                throws SQLException {
            hit("findUpcomingByDeclaration:" + declarationId);
            List<GuestSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getRecipientDeclarationId() == declarationId && s.getEndTime().isAfter(now)
                            && "Scheduled".equals(s.getSessionStatus()))
                    .sorted(Comparator.comparing(SpaSession::getStartTime))
                    .forEach(s -> out.add(guestRow(s)));
            return out;
        }

        @Override
        public List<GuestSessionRow> findByRoomBooking(int rb) throws SQLException {
            hit("findByRoomBooking:" + rb);
            List<GuestSessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getRoomBookingId() == rb && (!"Cancelled".equals(s.getSessionStatus())
                            || SPA_SIDE_ROLES.contains(String.valueOf(s.getCancelledByRole()))))
                    .sorted(Comparator.comparing(SpaSession::getStartTime).thenComparingInt(SpaSession::getSessionId))
                    .forEach(s -> out.add(guestRow(s)));
            return out;
        }

        @Override
        public GuestSessionRow findByIdForRecipient(int id, int gp) throws SQLException {
            hit("findByIdForRecipient:" + id + ":" + gp);
            SpaSession s = sessions.get(id);
            return s == null || s.getRecipientGuestProfileId() != gp ? null : guestRow(s);
        }

        @Override
        public GuestSessionRow findRowById(int id) throws SQLException {
            hit("findRowById:" + id);
            SpaSession s = sessions.get(id);
            return s == null ? null : guestRow(s);
        }

        @Override
        public List<StaySessionRow> findUpcomingByRoomBooking(int rb, LocalDateTime now) throws SQLException {
            hit("findUpcomingByRoomBooking:" + rb);
            List<StaySessionRow> out = new ArrayList<>();
            sessions.values().stream()
                    .filter(s -> s.getRoomBookingId() == rb && "Scheduled".equals(s.getSessionStatus())
                            && s.getStartTime().isAfter(now))
                    .sorted(Comparator.comparing(SpaSession::getStartTime))
                    .forEach(s -> out.add(new StaySessionRow(s.getSessionId(), s.getStartTime(), s.getEndTime(),
                            s.isExtra(), s.getPaymentMode(), s.getChargeAmount(),
                            services.get(s.getSpaServiceId()).getServiceName(), roomName(s.getTreatmentRoomId()),
                            recipientName(s),
                            accountNames.get(s.getTherapistAccountId()), bookedBy(s), null, null,
                            s.getTherapistAccountId())));
            return out;
        }

        @Override
        public int countUnfinishedByRoomBooking(Connection c, int rb) throws SQLException {
            hit("countUnfinishedByRoomBooking:" + rb);
            return (int) sessions.values().stream()
                    .filter(s -> s.getRoomBookingId() == rb && "Scheduled".equals(s.getSessionStatus())).count();
        }
    }

    final class Locks implements SpaResourceLockDao {
        @Override
        public LockedStay lockRoomBooking(Connection c, int rb) throws SQLException {
            hit("lockRoomBooking:" + rb);
            ActiveStay s = stays.get(rb);
            return s == null ? null
                    : new LockedStay(s.roomBookingId(), s.bookingId(), s.packageId(), s.checkInDate(), s.checkOutDate(),
                            guestCounts.getOrDefault(rb, 1));
        }

        @Override
        public SpaSession lockSession(Connection c, int id) throws SQLException {
            hit("lockSession:" + id);
            SpaSession s = sessions.get(id);
            return s == null ? null : copy(s);
        }

        @Override
        public Integer lockGuestProfile(Connection c, int gp) throws SQLException {
            hit("lockGuestProfile:" + gp);
            return gpAccount.get(gp);
        }

        @Override
        public boolean lockTherapist(Connection c, int id, String role) throws SQLException {
            hit("lockTherapist:" + id);
            return "Spa Therapist".equals(role) && validTherapists.contains(id);
        }

        @Override
        public boolean lockTreatmentRoom(Connection c, int id) throws SQLException {
            hit("lockTreatmentRoom:" + id);
            for (TreatmentRoom r : rooms) {
                if (r.getTreatmentRoomId() == id) {
                    return !"Maintenance".equals(r.getStatus());
                }
            }
            return false;
        }
    }

    final class Schedules implements TherapistScheduleDao {
        @Override
        public List<TherapistShift> findAvailableShiftsByDate(LocalDate date, String role) throws SQLException {
            hit("findAvailableShiftsByDate:" + date + ":" + role);
            List<TherapistShift> out = new ArrayList<>();
            for (Object[] s : shifts) {
                int t = (Integer) s[0];
                LocalDateTime st = (LocalDateTime) s[1];
                if (st.toLocalDate().equals(date) && (Boolean) s[3] && validTherapists.contains(t)
                        && "Spa Therapist".equals(role)) {
                    out.add(new TherapistShift(t, accountNames.get(t), st, (LocalDateTime) s[2]));
                }
            }
            out.sort(Comparator.comparingInt(TherapistShift::therapistAccountId));
            return out;
        }

        @Override
        public boolean existsShiftCovering(Connection c, int t, LocalDate date, LocalDateTime start, LocalDateTime end)
                throws SQLException {
            hit("existsShiftCovering:" + t);
            for (Object[] s : shifts) {
                if ((Integer) s[0] == t && ((LocalDateTime) s[1]).toLocalDate().equals(date) && (Boolean) s[3]
                        && !((LocalDateTime) s[1]).isAfter(start) && !end.isAfter((LocalDateTime) s[2])) {
                    return true;
                }
            }
            return false;
        }
    }

    final class Services implements SpaServiceDao {
        @Override
        public SpaService findActiveById(Connection c, int id) throws SQLException {
            return findActiveById(id);
        }

        @Override
        public SpaService findActiveById(int id) throws SQLException {
            hit("findActiveById:" + id);
            SpaService s = services.get(id);
            return s != null && s.isActive() ? s : null;
        }

        @Override
        public SpaService findById(Connection c, int id) throws SQLException {
            hit("findServiceById:" + id);
            return services.get(id);
        }

        @Override
        public List<SpaService> findAllActive() throws SQLException {
            hit("findAllActive");
            List<SpaService> out = new ArrayList<>();
            for (SpaService s : services.values()) {
                if (s.isActive()) {
                    out.add(s);
                }
            }
            return out;
        }
    }

    final class Rooms implements TreatmentRoomDao {
        @Override
        public List<TreatmentRoom> findSuitableByCategory(String category) throws SQLException {
            hit("findSuitableByCategory:" + category);
            List<TreatmentRoom> out = new ArrayList<>();
            for (TreatmentRoom r : rooms) {
                if (r.getRoomType().equalsIgnoreCase(category) && !"Maintenance".equals(r.getStatus())) {
                    out.add(r);
                }
            }
            out.sort(Comparator.comparingInt(TreatmentRoom::getTreatmentRoomId));
            return out;
        }
    }

    final class Packages implements RetreatPackageDao {
        @Override
        public int findIncludedSpaSessions(int packageId) throws SQLException {
            hit("findIncludedSpaSessions:" + packageId);
            return packageIncluded.getOrDefault(packageId, 0);
        }

        @Override
        public List<SpaInclusion> findSpaInclusions(int packageId) throws SQLException {
            hit("findSpaInclusions:" + packageId);
            return inclusions.getOrDefault(packageId, List.of());
        }

        @Override
        public String findPackageName(int packageId) throws SQLException {
            hit("findPackageName:" + packageId);
            return packageId == 11 ? "Wellness Retreat" : null;
        }
    }

    final class RoomBookings implements RoomBookingDao {
        @Override
        public ActiveStay findActiveStayForGuest(int gp) throws SQLException {
            hit("findActiveStayForGuest:" + gp);
            for (ActiveStay s : stays.values()) {
                if (isMember(s.roomBookingId(), gp)) {
                    return s;
                }
            }
            return null;
        }

        @Override
        public List<ActiveStay> findActiveStaysForGuest(int gp) throws SQLException {
            hit("findActiveStaysForGuest:" + gp);
            List<ActiveStay> out = new ArrayList<>();
            for (ActiveStay s : stays.values()) {
                if (isMember(s.roomBookingId(), gp)) {
                    out.add(s);
                }
            }
            return out;
        }

        @Override
        public ActiveStay findActiveStayById(int rb) throws SQLException {
            hit("findActiveStayById:" + rb);
            return stays.get(rb);
        }

        @Override
        public List<StayMember> findMembers(int rb) throws SQLException {
            hit("findMembers:" + rb);
            List<StayMember> out = new ArrayList<>();
            ActiveStay s = stays.get(rb);
            if (s == null) {
                return out;
            }
            out.add(new StayMember(s.bookerGuestProfileId(), gpAccount.get(s.bookerGuestProfileId()),
                    accountNames.get(gpAccount.get(s.bookerGuestProfileId())), true));
            for (int gp : members.getOrDefault(rb, List.of())) {
                out.add(new StayMember(gp, gpAccount.get(gp), accountNames.get(gpAccount.get(gp)), false));
            }
            return out;
        }

        @Override
        public List<DeclaredGuest> findDeclaredGuests(int rb) throws SQLException {
            hit("findDeclaredGuests:" + rb);
            return new ArrayList<>(declared.getOrDefault(rb, List.of()));
        }

        @Override
        public boolean isMemberOfStay(int rb, int gp) throws SQLException {
            hit("isMemberOfStay:" + rb + ":" + gp);
            return isMember(rb, gp);
        }

        @Override
        public List<StaySearchRow> searchActiveStays(String keyword) throws SQLException {
            hit("searchActiveStays:" + keyword);
            List<StaySearchRow> out = new ArrayList<>();
            String k = keyword == null ? "" : keyword.trim().toLowerCase();
            for (ActiveStay s : stays.values()) {
                String booker = accountNames.get(gpAccount.get(s.bookerGuestProfileId()));
                if (k.isEmpty() || s.villaNumber().toLowerCase().contains(k) || s.bookingCode().toLowerCase().contains(k)
                        || booker.toLowerCase().contains(k)) {
                    out.add(new StaySearchRow(s.roomBookingId(), s.villaNumber(), s.bookingCode(), booker,
                            1 + members.getOrDefault(s.roomBookingId(), List.of()).size(), s.checkOutDate()));
                }
            }
            return out;
        }
    }

    final class Folios implements FolioDao {
        @Override
        public Integer findOpenByRoomBookingForUpdate(Connection c, int rb) throws SQLException {
            hit("findOpenByRoomBookingForUpdate:" + rb);
            Object[] f = folios.get(rb);
            return f != null && "Open".equals(f[1]) ? (Integer) f[0] : null;
        }

        @Override
        public Integer findOpenByRoomBooking(int rb) throws SQLException {
            hit("findOpenByRoomBooking:" + rb);
            Object[] f = folios.get(rb);
            return f != null && "Open".equals(f[1]) ? (Integer) f[0] : null;
        }
    }

    final class LineItems implements FolioLineItemDao {
        @Override
        public int insertCharge(Connection c, int folioId, String type, String desc, BigDecimal amount,
                LocalDateTime date, String module) throws SQLException {
            hit("insertCharge:" + folioId + ":" + type + ":" + desc + ":" + amount.toPlainString() + ":" + module);
            int id = nextLineId++;
            lineItems.add(new Object[] {id, folioId, type, desc, amount, date, module});
            return id;
        }
    }

    final class Health implements HealthProfileDao {
        private SpaSession eligible(int sessionId, int therapist, LocalDate today) {
            SpaSession s = sessions.get(sessionId);
            if (s == null || s.getTherapistAccountId() != therapist || !s.getSessionDate().equals(today)
                    || "Cancelled".equals(s.getSessionStatus())) {
                return null;
            }
            return s;
        }

        @Override
        public List<HealthProfile> findPhysicalForTherapist(Connection c, int sessionId, int therapist, LocalDate today)
                throws SQLException {
            hit("findPhysicalForTherapist:" + sessionId + ":" + therapist + ":" + System.identityHashCode(c));
            List<HealthProfile> out = new ArrayList<>();
            SpaSession s = eligible(sessionId, therapist, today);
            if (s == null) {
                return out;
            }
            for (Object[] h : health) {
                if ((Integer) h[0] == s.getRecipientGuestProfileId() && "PHYSICAL_CONDITION".equals(h[1])
                        && (Boolean) h[5] && !(Boolean) h[6]) {
                    HealthProfile hp = new HealthProfile();
                    hp.setConditionName((String) h[2]);
                    hp.setSeverity((String) h[3]);
                    hp.setNotesEncrypted((String) h[4]);
                    out.add(hp);
                }
            }
            return out;
        }

        @Override
        public int countSharedPhysical(Connection c, int guestProfileId) throws SQLException {
            hit("countSharedPhysical:" + guestProfileId);
            int n = 0;
            for (Object[] h : health) {
                if ((Integer) h[0] == guestProfileId && "PHYSICAL_CONDITION".equals(h[1]) && (Boolean) h[5]
                        && !(Boolean) h[6]) {
                    n++;
                }
            }
            return n;
        }

        @Override
        public List<HealthProfile> findPhysicalForAdmin(Connection c, int sessionId, LocalDate today)
                throws SQLException {
            hit("findPhysicalForAdmin:" + sessionId + ":" + System.identityHashCode(c));
            List<HealthProfile> out = new ArrayList<>();
            SpaSession s = sessions.get(sessionId);
            if (s == null || !s.getSessionDate().equals(today) || !visibleToAdmin(s)) {
                return out;
            }
            for (Object[] h : health) {
                if ((Integer) h[0] == s.getRecipientGuestProfileId() && "PHYSICAL_CONDITION".equals(h[1])
                        && (Boolean) h[5] && !(Boolean) h[6]) {
                    HealthProfile hp = new HealthProfile();
                    hp.setConditionName((String) h[2]);
                    hp.setSeverity((String) h[3]);
                    hp.setNotesEncrypted((String) h[4]);
                    out.add(hp);
                }
            }
            return out;
        }

        @Override
        public int countUnconsentedPhysicalForAdmin(Connection c, int sessionId, LocalDate today) throws SQLException {
            hit("countUnconsentedPhysicalForAdmin:" + sessionId);
            SpaSession s = sessions.get(sessionId);
            if (s == null || !s.getSessionDate().equals(today)) {
                return 0;
            }
            int n = 0;
            for (Object[] h : health) {
                if ((Integer) h[0] == s.getRecipientGuestProfileId() && "PHYSICAL_CONDITION".equals(h[1])
                        && !(Boolean) h[5] && !(Boolean) h[6]) {
                    n++;
                }
            }
            return n;
        }

        @Override
        public int countUnconsentedPhysicalForTherapist(Connection c, int sessionId, int therapist, LocalDate today)
                throws SQLException {
            hit("countUnconsentedPhysicalForTherapist:" + sessionId);
            SpaSession s = eligible(sessionId, therapist, today);
            if (s == null) {
                return 0;
            }
            int n = 0;
            for (Object[] h : health) {
                if ((Integer) h[0] == s.getRecipientGuestProfileId() && "PHYSICAL_CONDITION".equals(h[1])
                        && !(Boolean) h[5] && !(Boolean) h[6]) {
                    n++;
                }
            }
            return n;
        }
    }

    final class Audits implements AuditLogDao {
        @Override
        public int insert(Connection c, AuditLog log) throws SQLException {
            hit("audit:" + log.getAction() + ":" + log.getEntityAffected() + ":" + System.identityHashCode(c));
            audits.add(log);
            return audits.size();
        }
    }
}
