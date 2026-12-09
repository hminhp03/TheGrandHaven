package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dao.CompanionHealthDao;
import com.grandhaven.dto.request.CompanionHealthForm;
import com.grandhaven.dto.response.CompanionHealthResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaStayChoice;
import com.grandhaven.model.Account;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.StayService;
import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.AccountDao;
import com.grandhaven.util.PasswordHasher;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** UC02 / UC05 — người đặt khai và xoá hồ sơ sức khỏe của khách đi cùng: {@link CompanionHealthServiceImpl}. */
class CompanionHealthServiceImplTest {

    private static final int ACCOUNT = 7;
    private static final int PROFILE = 70;
    private static final int ACTIVE_STAY = 100;
    private static final int PAST_STAY = 50;
    private static final int ROOM = 1000;
    private static final int DECLARED_GUEST = 31;
    private static final String PASSWORD = "Sup3r-secret!";

    /** DAO giả trong bộ nhớ, ghi lại thứ tự thao tác. */
    private static final class FakeDao implements CompanionHealthDao {
        final List<String> calls = new ArrayList<>();
        int sequence = 100;
        final Map<Integer, List<HealthProfile>> rows = new HashMap<>();
        final Map<Integer, List<Integer>> declarationsByBooking = new HashMap<>();

        @Override public List<HealthProfile> findByDeclaration(int id) { return rows.getOrDefault(id, List.of()); }
        @Override public Map<Integer, Integer> countByDeclarations(Collection<Integer> ids) {
            Map<Integer, Integer> out = new HashMap<>();
            for (int id : ids) { if (rows.containsKey(id) && !rows.get(id).isEmpty()) { out.put(id, rows.get(id).size()); } }
            return out;
        }
        @Override public int deleteByDeclaration(Connection c, int id) {
            calls.add("deleteDecl:" + id);
            List<HealthProfile> gone = rows.remove(id);
            return gone == null ? 0 : gone.size();
        }
        @Override public int deleteByDeclarationAndCategory(Connection c, int id, String category) {
            calls.add("deleteCat:" + id + ":" + category);
            List<HealthProfile> list = rows.getOrDefault(id, new ArrayList<>());
            int before = list.size();
            list.removeIf(r -> category.equals(r.getDataCategory()));
            return before - list.size();
        }
        @Override public int deleteItem(Connection c, int declarationId, int itemId) {
            calls.add("deleteItem:" + declarationId + ":" + itemId);
            List<HealthProfile> list = rows.getOrDefault(declarationId, new ArrayList<>());
            int before = list.size();
            list.removeIf(r -> r.getHealthProfileId() == itemId);
            return before - list.size();
        }
        @Override public int updatePhysicalConsent(Connection c, int declarationId, boolean consented, LocalDateTime at) {
            calls.add("physicalConsent:" + declarationId + ":" + consented);
            int n = 0;
            for (HealthProfile r : rows.getOrDefault(declarationId, List.of())) {
                if ("PHYSICAL_CONDITION".equals(r.getDataCategory())) { r.setConsentGiven(consented); n++; }
            }
            return n;
        }
        @Override public void insert(Connection c, HealthProfile p) {
            p.setHealthProfileId(++sequence);
            calls.add("insert:" + p.getDataCategory() + ":" + p.getConditionName() + ":" + p.getSeverity());
            assertEquals(0, p.getGuestProfileId(), "hàng nhập hộ không được gắn guest_profile_id");
            rows.computeIfAbsent(p.getDeclarationId(), k -> new ArrayList<>()).add(p);
        }
        @Override public void insertConsent(Connection c, int declarationId, int by, String type, boolean consented,
                LocalDateTime at, String ip) {
            calls.add("consent:" + declarationId + ":" + type + ":" + consented + ":by" + by);
        }
        @Override public List<Integer> findDeclarationIdsByBooking(Connection c, int bookingId) {
            return declarationsByBooking.getOrDefault(bookingId, List.of());
        }
        @Override public int deleteByDeclarations(Connection c, Collection<Integer> ids) {
            int n = 0;
            for (int id : ids) { List<HealthProfile> gone = rows.remove(id); n += gone == null ? 0 : gone.size(); }
            calls.add("deleteDecls:" + n);
            return n;
        }
        @Override public Map<Integer, Integer> bookingIdsByRoom(Collection<Integer> roomIds) {
            Map<Integer, Integer> out = new HashMap<>();
            for (int r : roomIds) { out.put(r, ACTIVE_STAY); }
            return out;
        }
        @Override public List<DataHolder> findDataHolders(Collection<Integer> bookingIds) {
            List<DataHolder> out = new ArrayList<>();
            for (int b : bookingIds) {
                for (int d : declarationsByBooking.getOrDefault(b, List.of())) {
                    int n = rows.getOrDefault(d, List.of()).size();
                    if (n > 0) { out.add(new DataHolder(b, d, "Guest " + d, n)); }
                }
            }
            return out;
        }
        @Override public Map<Integer, DataSummary> summarizeByBooking(Collection<Integer> bookingIds) {
            Map<Integer, DataSummary> out = new HashMap<>();
            for (int b : bookingIds) {
                int total = 0;
                int guests = 0;
                for (int d : declarationsByBooking.getOrDefault(b, List.of())) {
                    int n = rows.getOrDefault(d, List.of()).size();
                    total += n;
                    guests += n > 0 ? 1 : 0;
                }
                if (total > 0) { out.put(b, new DataSummary(total, guests)); }
            }
            return out;
        }
    }

    private final FakeDao dao = new FakeDao();
    private final List<String> audits = new ArrayList<>();
    private final List<String> auditDetails = new ArrayList<>();
    private final List<String> connCalls = new ArrayList<>();
    private boolean bookerIsMe = true;
    private boolean hasAccess = true;
    private boolean bookerResident = true;
    private boolean holderStaying = true;
    private final Account account = new Account();

    private static MyBookingCardDto card(int id, String code) {
        MyBookingCardDto c = new MyBookingCardDto();
        c.setBookingId(id);
        c.setBookingCode(code);
        c.setPackageName("Retreat");
        return c;
    }

    private CompanionHealthServiceImpl service() {
        account.setPasswordHash(PasswordHasher.hash(PASSWORD));
        StayService stays = (StayService) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {StayService.class},
                (p, m, a) -> new MyBookingsResponse(holderStaying ? List.of(card(ACTIVE_STAY, "GH-ACTIVE")) : List.of(), List.of(),
                        List.of(card(PAST_STAY, "GH-PAST"))));
        SpaSessionService spa = (SpaSessionService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {SpaSessionService.class}, (p, m, a) -> switch (m.getName()) {
                    case "listStays" -> !hasAccess ? List.<SpaStayChoice>of() : List.of(new SpaStayChoice(ROOM, "V1", "GH-ACTIVE", "Retreat", LocalDate.now(),
                            LocalDate.now().plusDays(2), 3, 2, 0, 0, List.of(), 0, true));
                    case "listMembers" -> {
                        List<SpaMemberChoice> people = new ArrayList<>();
                        if (bookerResident) {
                            people.add(new SpaMemberChoice(PROFILE, "Booker", bookerIsMe, true, false, 0));
                        }
                        people.add(new SpaMemberChoice(88, "Has Account", !bookerIsMe, false, false, 0));
                        people.add(new SpaMemberChoice(RecipientKey.ofDeclaration(DECLARED_GUEST), "Declared Guest", false, false, true, 0));
                        yield people;
                    }
                    default -> throw new UnsupportedOperationException(m.getName());
                });
        AccountDao accounts = (AccountDao) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {AccountDao.class},
                (p, m, a) -> "findById".equals(m.getName()) ? account : null);
        AuditLogDao auditDao = (AuditLogDao) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {AuditLogDao.class},
                (p, m, a) -> {
                    if (a != null && a.length == 2) { audits.add(((AuditLog) a[1]).getAction()); auditDetails.add(((AuditLog) a[1]).getDetails()); }
                    return m.getReturnType() == int.class ? 1 : null;
                });
        FakeSpaDb db = FakeSpaDb.fixture();
        return new CompanionHealthServiceImpl(stays, spa, dao, accounts, auditDao, () -> {
            connCalls.add("open");
            return db.fakeConnection();
        });
    }

    private static CompanionHealthForm form(boolean confirmed) {
        CompanionHealthForm f = new CompanionHealthForm();
        f.setPhysicalCondition("Bad back");
        f.setPhysicalSeverity("Severe");
        f.setPhysicalNotes("Avoid deep pressure");
        f.getDiets().add("Halal Diet");
        f.getDiets().add("Not In Catalogue");
        f.getAllergies().add("Peanuts:Fatal");
        f.getAllergies().add("Invented:Mild");
        f.setConfirmed(confirmed);
        f.setIpAddress("10.0.0.1");
        return f;
    }

    @Test
    @DisplayName("view: người có tài khoản chỉ đọc, khách chỉ có bản khai nhập được")
    void viewMarksOnlyDeclaredGuestsEditable() throws Exception {
        CompanionHealthResponse view = service().view(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST);
        assertTrue(view.isBooker());
        var people = view.getRooms().get(0).getPeople();
        assertEquals(3, people.size());
        assertFalse(people.get(0).isEditable());
        assertTrue(people.get(0).isSelf());
        assertFalse(people.get(1).isEditable());
        assertTrue(people.get(2).isEditable());
        assertEquals(DECLARED_GUEST, view.getSelected().getDeclarationId());
    }

    @Test
    @DisplayName("save: không tick xác nhận → không ghi gì")
    void saveRequiresConfirmation() throws Exception {
        var s = service();
        var e = assertThrows(IllegalArgumentException.class, () -> s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(false)));
        assertEquals("hc.err.confirm", e.getMessage());
        assertTrue(dao.calls.isEmpty());
        assertTrue(connCalls.isEmpty());
    }

    @Test
    @DisplayName("declaredProfiles: khách đã có dữ liệu hiện kèm tên + gói + dữ liệu chia theo nhóm; khách chưa khai thì không có")
    void declaredProfilesGroupsByCategory() throws Exception {
        var s = service();
        assertTrue(s.declaredProfiles(ACCOUNT, PROFILE).isEmpty(), "chưa khai gì thì không hiện");
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        var list = s.declaredProfiles(ACCOUNT, PROFILE);
        assertEquals(1, list.size());
        var one = list.get(0);
        assertFalse(one.getName() == null || one.getName().isBlank());
        assertEquals(ACTIVE_STAY, one.getStay().getBookingId());
        assertEquals(List.of("Bad back"), one.getPhysical().stream().map(r -> r.getConditionName()).toList());
        assertEquals(List.of("Halal Diet"), one.getDietary().stream().map(r -> r.getConditionName()).toList());
        assertEquals(List.of("Peanuts"), one.getAllergy().stream().map(r -> r.getConditionName()).toList());
    }

    @Test
    @DisplayName("deleteTargets: khách của gói đang lưu trú hiện nhưng chưa xoá được; khách của gói đã kết thúc xoá được")
    void deleteTargetsSplitsActiveAndEnded() throws Exception {
        var s = service();
        assertTrue(s.deleteTargets(ACCOUNT, PROFILE).isEmpty(), "chưa ai có dữ liệu thì danh sách trống");
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        dao.declarationsByBooking.put(PAST_STAY, List.of(77));
        dao.rows.put(77, new ArrayList<>(List.of(new HealthProfile())));
        var targets = s.deleteTargets(ACCOUNT, PROFILE);
        assertEquals(2, targets.size());
        var active = targets.get(0);
        assertFalse(active.isEnded(), "gói đang lưu trú: chưa xoá được");
        assertEquals(ACTIVE_STAY, active.getBookingId());
        assertEquals(DECLARED_GUEST, active.getDeclarationId());
        assertEquals(3, active.getRows());
        var ended = targets.get(1);
        assertTrue(ended.isEnded(), "gói đã kết thúc: xoá được");
        assertEquals(PAST_STAY, ended.getBookingId());
        assertEquals(77, ended.getDeclarationId());
        assertEquals("GH-PAST", ended.getBookingCode());
    }

    @Test
    @DisplayName("selfStayInProgress: chủ tài khoản đang có gói đang ở thì không được xoá hồ sơ của chính mình; hết kỳ lưu trú thì được")
    void selfStayInProgressFollowsActiveStays() throws Exception {
        assertTrue(service().selfStayInProgress(ACCOUNT), "đang trong kỳ lưu trú: bị khoá");
        holderStaying = false;
        assertFalse(service().selfStayInProgress(ACCOUNT), "không còn gói đang ở: xoá được");
    }

    @Test
    @DisplayName("selfStays: chỉ gói mà chủ tài khoản ở trong phòng (gói + mã + villa của phòng đó); chỉ đặt hộ hoặc không có gói đã check-in thì rỗng")
    void selfStaysListsPackageAndVilla() throws Exception {
        var list = service().selfStays(PROFILE);
        assertEquals(1, list.size());
        assertEquals("Retreat", list.get(0).getPackageName());
        assertEquals("GH-ACTIVE", list.get(0).getBookingCode());
        assertEquals("V1", list.get(0).getVillaNumber());
        bookerResident = false;
        assertTrue(service().selfStays(PROFILE).isEmpty(), "chỉ đặt hộ, không ở phòng nào của gói: không ghi gói này");
        bookerResident = true;
        hasAccess = false;
        assertTrue(service().selfStays(PROFILE).isEmpty(), "không có gói đã check-in");
    }

    @Test
    @DisplayName("verifyPassword: sai / thiếu mật khẩu → hc.err.password (kiểm tra trước khi chặn vì đang lưu trú); đúng thì qua")
    void verifyPasswordBeforeStayLock() throws Exception {
        var s = service();
        assertEquals("hc.err.password", assertThrows(IllegalArgumentException.class,
                () -> s.verifyPassword(ACCOUNT, "wrong")).getMessage());
        assertEquals("hc.err.password", assertThrows(IllegalArgumentException.class,
                () -> s.verifyPassword(ACCOUNT, null)).getMessage());
        s.verifyPassword(ACCOUNT, PASSWORD);
        assertTrue(s.selfStayInProgress(ACCOUNT), "mật khẩu đúng nhưng vẫn đang lưu trú: servlet sẽ chặn bước sau");
    }

    @Test
    @DisplayName("save: ô \"dùng cho spa\" quyết định consent_given của dòng thể chất (therapist chỉ đọc dòng đã đồng ý); chế độ ăn / dị ứng không bị ảnh hưởng")
    void physicalConsentFollowsShareWithSpa() throws Exception {
        var s = service();
        CompanionHealthForm without = form(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, without);
        var rows = dao.rows.get(DECLARED_GUEST);
        assertFalse(rows.stream().filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).findFirst().get().isConsentGiven(),
                "không tick: therapist chưa được đọc");
        assertTrue(rows.stream().filter(r -> !"PHYSICAL_CONDITION".equals(r.getDataCategory())).allMatch(r -> r.isConsentGiven()));

        dao.rows.clear();
        CompanionHealthForm with = form(true);
        with.setShareWithSpa(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, with);
        assertTrue(dao.rows.get(DECLARED_GUEST).stream().allMatch(r -> r.isConsentGiven()), "tick: dùng được cho spa");
    }

    @Test
    @DisplayName("save: chỉ tick \"dùng cho spa\" (không thêm gì mới) → cấp quyền cho dòng thể chất đã lưu trước đó; không tick thì vẫn báo không có gì để lưu")
    void tickingShareAloneGrantsExistingPhysical() throws Exception {
        var s = service();
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        var physical = dao.rows.get(DECLARED_GUEST).stream().filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).findFirst().get();
        assertFalse(physical.isConsentGiven());

        CompanionHealthForm untouched = new CompanionHealthForm();
        untouched.setConfirmed(true);
        assertEquals("hc.err.nothingToSave", assertThrows(IllegalArgumentException.class,
                () -> s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, untouched)).getMessage());
        assertFalse(physical.isConsentGiven(), "không tick: giữ nguyên");

        CompanionHealthForm share = new CompanionHealthForm();
        share.setConfirmed(true);
        share.setShareWithSpa(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, share);
        assertTrue(physical.isConsentGiven(), "tick: therapist đọc được dòng cũ");
        assertTrue(s.view(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST).getRecords().stream()
                .filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).allMatch(r -> r.isSharedWithSpa()));
    }

    @Test
    @DisplayName("save: nhập tình trạng thể chất mới → xoá dòng cũ rồi ghi dòng mới (giống chủ tài khoản), không cộng dồn")
    void physicalReplacesPreviousEntry() throws Exception {
        var s = service();
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        CompanionHealthForm again = new CompanionHealthForm();
        again.setConfirmed(true);
        again.setPhysicalCondition("Neck pain, back pain");
        again.setPhysicalSeverity("Mild");
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, again);
        var physical = dao.rows.get(DECLARED_GUEST).stream().filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).toList();
        assertEquals(1, physical.size(), "chỉ còn một dòng thể chất");
        assertEquals("Neck pain, back pain", physical.get(0).getConditionName());
        assertEquals("Mild", physical.get(0).getSeverity());
        assertTrue(dao.calls.contains("deleteCat:" + DECLARED_GUEST + ":PHYSICAL_CONDITION"));
        assertEquals(1, dao.rows.get(DECLARED_GUEST).stream().filter(r -> "DIETARY_PREFERENCE".equals(r.getDataCategory())).count(),
                "chế độ ăn không gửi lại thì giữ nguyên");
    }

    @Test
    @DisplayName("save: tên người khai (có thể khác người đặt) được ghi vào audit, ký tự đặc biệt được escape")
    void saveRecordsDeclarant() throws Exception {
        CompanionHealthForm f = form(true);
        f.setDeclarantName("Ms \"An\" \\ Nguyen");
        service().save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, f);
        assertTrue(auditDetails.get(0).contains("\"declarant\":\"Ms \\\"An\\\" \\\\ Nguyen\""), auditDetails.get(0));
    }

    @Test
    @DisplayName("save: lưu theo danh mục, bỏ giá trị ngoài danh mục, ghi đồng ý + audit trong một giao dịch")
    void saveWritesRowsConsentAndAudit() throws Exception {
        service().save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        assertEquals(List.of("deleteCat:" + DECLARED_GUEST + ":PHYSICAL_CONDITION",
                "deleteCat:" + DECLARED_GUEST + ":DIETARY_PREFERENCE",
                "deleteCat:" + DECLARED_GUEST + ":FOOD_ALLERGY",
                "insert:PHYSICAL_CONDITION:Bad back:Severe",
                "insert:DIETARY_PREFERENCE:Halal Diet:null",
                "insert:FOOD_ALLERGY:Peanuts:Fatal",
                "consent:" + DECLARED_GUEST + ":HEALTH_AND_DIETARY_PROFILE:true:by" + ACCOUNT), dao.calls);
        assertEquals(List.of("UPDATE"), audits);
        HealthProfile saved = dao.rows.get(DECLARED_GUEST).get(0);
        assertEquals(ACCOUNT, saved.getEnteredByAccountId());
        assertFalse("Avoid deep pressure".equals(saved.getNotesEncrypted()), "ghi chú phải được mã hoá");
    }

    @Test
    @DisplayName("save lần hai: dị ứng gửi lên thay cả danh mục, tình trạng thể chất cũ được giữ")
    void saveReplacesSubmittedCategoriesOnly() throws Exception {
        var s = service();
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        CompanionHealthForm second = new CompanionHealthForm();
        second.getAllergies().add("Eggs:Mild");
        second.setConfirmed(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, second);
        List<HealthProfile> now = dao.rows.get(DECLARED_GUEST);
        assertEquals(List.of("Eggs"), now.stream().filter(r -> "FOOD_ALLERGY".equals(r.getDataCategory()))
                .map(HealthProfile::getConditionName).toList());
        assertEquals(1, now.stream().filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).count());
        assertEquals(1, now.stream().filter(r -> "DIETARY_PREFERENCE".equals(r.getDataCategory())).count());
    }

    @Test
    @DisplayName("save: ghi chú để trống khi chọn lại danh mục thì giữ ghi chú cũ của danh mục đó")
    void blankNotesKeepExistingNotes() throws Exception {
        var s = service();
        CompanionHealthForm first = new CompanionHealthForm();
        first.getAllergies().add("Peanuts:Severe");
        first.setAllergyNotes("Carries an EpiPen");
        first.setConfirmed(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, first);
        CompanionHealthForm second = new CompanionHealthForm();
        second.getAllergies().add("Peanuts:Severe");
        second.getAllergies().add("Fish:Mild");
        second.setConfirmed(true);
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, second);
        var records = s.view(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST).getRecords();
        assertEquals(2, records.size());
        for (var record : records) {
            assertEquals("Carries an EpiPen", record.getConditionNotes());
        }
    }

    @Test
    @DisplayName("save: chỉ có ghi chú dị ứng → một dòng Food Allergy với mức độ đã chọn")
    void allergyNotesOnlyUsesChosenSeverity() throws Exception {
        CompanionHealthForm f = new CompanionHealthForm();
        f.setAllergyNotes("Avoid shellfish");
        f.setAllergySeverity("Severe");
        f.setConfirmed(true);
        service().save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, f);
        assertEquals(List.of("deleteCat:" + DECLARED_GUEST + ":FOOD_ALLERGY",
                "insert:FOOD_ALLERGY:Food Allergy:Severe",
                "consent:" + DECLARED_GUEST + ":HEALTH_AND_DIETARY_PROFILE:true:by" + ACCOUNT), dao.calls);
    }

    @Test
    @DisplayName("view: trả các dòng đã khai của khách đang chọn với ghi chú đã giải mã")
    void viewReturnsDecryptedRecords() throws Exception {
        var s = service();
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        var view = s.view(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST);
        assertEquals(3, view.getRecords().size());
        assertEquals("Bad back", view.getRecords().get(0).getConditionName());
        assertEquals("Avoid deep pressure", view.getRecords().get(0).getConditionNotes());
        assertTrue(s.view(ACCOUNT, PROFILE, ACTIVE_STAY, null).getRecords().isEmpty(), "chưa chọn khách thì chưa có dòng nào");
    }

    @Test
    @DisplayName("deleteItem: xoá đúng một dòng của khách, ghi audit; dòng của người khác / khách có tài khoản bị từ chối")
    void deleteItemRemovesOneRow() throws Exception {
        var s = service();
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        int itemId = dao.rows.get(DECLARED_GUEST).get(0).getHealthProfileId();
        s.deleteItem(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, itemId);
        assertEquals(2, dao.rows.get(DECLARED_GUEST).size());
        assertTrue(audits.contains("DELETE"));
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.deleteItem(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, 99999)).getMessage());      // không thuộc khách này
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.deleteItem(ACCOUNT, PROFILE, ACTIVE_STAY, 999, itemId)).getMessage());                // khách không có trong phòng
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.deleteItem(ACCOUNT, PROFILE, PAST_STAY, DECLARED_GUEST, itemId)).getMessage());       // gói đã kết thúc
        assertEquals(2, dao.rows.get(DECLARED_GUEST).size());
    }

    @Test
    @DisplayName("save: không vào được gói / khách có tài khoản / gói lạ → bị từ chối")
    void saveRejectsNotAllowed() throws Exception {
        var s = service();
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.save(ACCOUNT, PROFILE, ACTIVE_STAY, 999, form(true))).getMessage());       // không có trong phòng
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.save(ACCOUNT, PROFILE, PAST_STAY, DECLARED_GUEST, form(true))).getMessage()); // gói đã kết thúc / lạ
        hasAccess = false;
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true))).getMessage());
        assertTrue(dao.calls.isEmpty());
    }

    @Test
    @DisplayName("save: người ở cùng phòng (không phải người đặt) cũng khai hộ được")
    void companionWithAccountCanDeclare() throws Exception {
        bookerIsMe = false;
        service().save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        assertEquals(1, dao.rows.get(DECLARED_GUEST).stream().filter(r -> "PHYSICAL_CONDITION".equals(r.getDataCategory())).count());
    }

    @Test
    @DisplayName("save: người đặt hộ không ở lại (không có trong danh sách người ở) vẫn khai hộ được")
    void nonResidentBookerCanDeclare() throws Exception {
        bookerResident = false;
        CompanionHealthResponse view = service().view(ACCOUNT, PROFILE, null, DECLARED_GUEST);
        assertEquals(ACTIVE_STAY, view.getStay().getBookingId());
        assertTrue(view.isBooker());
        service().save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        assertFalse(dao.rows.get(DECLARED_GUEST).isEmpty());
    }

    private void seedPastData() {
        dao.declarationsByBooking.put(PAST_STAY, List.of(41, 42, 43));
        dao.rows.put(41, new ArrayList<>(List.of(new HealthProfile(), new HealthProfile())));
        dao.rows.put(42, new ArrayList<>(List.of(new HealthProfile())));
    }

    @Test
    @DisplayName("view: liệt kê gói đã kết thúc còn dữ liệu nhập hộ")
    void viewListsDeletableStays() throws Exception {
        seedPastData();
        var deletable = service().view(ACCOUNT, PROFILE, null, null).getDeletable();
        assertEquals(1, deletable.size());
        assertEquals(PAST_STAY, deletable.get(0).getStay().getBookingId());
        assertEquals(3, deletable.get(0).getRows());
        assertEquals(2, deletable.get(0).getGuests());
    }

    @Test
    @DisplayName("xoá theo gói: đúng mật khẩu, gói đã kết thúc → xoá hàng khách đi cùng, ghi rút đồng ý + audit")
    void deleteByStay() throws Exception {
        seedPastData();
        int deleted = service().deleteBookingData(ACCOUNT, PAST_STAY, PASSWORD, "10.0.0.1");
        assertEquals(3, deleted);
        assertEquals(List.of("deleteDecls:3", "consent:41:HEALTH_DATA_DELETION:false:by" + ACCOUNT,
                "consent:42:HEALTH_DATA_DELETION:false:by" + ACCOUNT), dao.calls);
        assertEquals(List.of("DELETE"), audits);
        assertTrue(dao.rows.isEmpty());
    }

    @Test
    @DisplayName("xoá dữ liệu một khách: chỉ khi gói đã kết thúc; sai mật khẩu / gói đang ở / khách không thuộc gói / chưa có dữ liệu → từ chối")
    void deleteGuestData() throws Exception {
        seedPastData();
        var s = service();
        int guest = dao.declarationsByBooking.get(PAST_STAY).get(0);
        dao.calls.clear();
        audits.clear();
        assertEquals("hc.err.password", assertThrows(IllegalArgumentException.class,
                () -> s.deleteGuestData(ACCOUNT, PROFILE, PAST_STAY, guest, "wrong", "ip")).getMessage());
        assertTrue(dao.rows.containsKey(guest), "sai mật khẩu thì không xoá");
        // Gói còn đang lưu trú: không được xoá, dù là khách của chính gói đó
        s.save(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, form(true));
        assertEquals("hc.err.notEnded", assertThrows(IllegalStateException.class,
                () -> s.deleteGuestData(ACCOUNT, PROFILE, ACTIVE_STAY, DECLARED_GUEST, PASSWORD, "ip")).getMessage());
        assertTrue(dao.rows.containsKey(DECLARED_GUEST), "gói đang ở thì giữ nguyên dữ liệu");
        // Khách của gói khác không xoá được qua bookingId của gói đã kết thúc
        assertEquals("hc.err.notAllowed", assertThrows(IllegalArgumentException.class,
                () -> s.deleteGuestData(ACCOUNT, PROFILE, PAST_STAY, DECLARED_GUEST, PASSWORD, "ip")).getMessage());
        assertTrue(dao.rows.containsKey(DECLARED_GUEST));
        dao.calls.clear();
        audits.clear();
        int rowsBefore = dao.rows.get(guest).size();
        int deleted = s.deleteGuestData(ACCOUNT, PROFILE, PAST_STAY, guest, PASSWORD, "10.0.0.1");
        assertEquals(rowsBefore, deleted);
        assertEquals(List.of("deleteDecls:" + rowsBefore, "consent:" + guest + ":HEALTH_DATA_DELETION:false:by" + ACCOUNT), dao.calls);
        assertEquals(List.of("DELETE"), audits);
        assertFalse(dao.rows.containsKey(guest));
        assertEquals("hc.err.nothing", assertThrows(IllegalStateException.class,
                () -> s.deleteGuestData(ACCOUNT, PROFILE, PAST_STAY, guest, PASSWORD, "ip")).getMessage());
    }

    @Test
    @DisplayName("xoá theo gói: sai mật khẩu / gói chưa kết thúc / không có dữ liệu → từ chối, không xoá")
    void deleteRejections() throws Exception {
        seedPastData();
        var s = service();
        assertEquals("hc.err.password", assertThrows(IllegalArgumentException.class,
                () -> s.deleteBookingData(ACCOUNT, PAST_STAY, "wrong", "ip")).getMessage());
        assertEquals("hc.err.password", assertThrows(IllegalArgumentException.class,
                () -> s.deleteBookingData(ACCOUNT, PAST_STAY, null, "ip")).getMessage());
        assertEquals("hc.err.notEnded", assertThrows(IllegalStateException.class,
                () -> s.deleteBookingData(ACCOUNT, ACTIVE_STAY, PASSWORD, "ip")).getMessage());
        dao.rows.clear();
        assertEquals("hc.err.nothing", assertThrows(IllegalStateException.class,
                () -> s.deleteBookingData(ACCOUNT, PAST_STAY, PASSWORD, "ip")).getMessage());
        assertTrue(audits.isEmpty());
    }
}
