package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CompanionHealthDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.CompanionHealthDaoImpl;
import com.grandhaven.dto.request.CompanionHealthForm;
import com.grandhaven.dto.response.CompanionHealthResponse;
import com.grandhaven.dto.response.CompanionHealthResponse.DeletableStay;
import com.grandhaven.dto.response.CompanionHealthResponse.Person;
import com.grandhaven.dto.response.CompanionHealthResponse.Room;
import com.grandhaven.dto.response.CompanionDeleteTarget;
import com.grandhaven.dto.response.CompanionHealthSummary;
import com.grandhaven.dto.response.HealthProfileResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaStayChoice;
import com.grandhaven.model.Account;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.service.CompanionHealthService;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.StayService;
import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.EncryptionUtil;
import com.grandhaven.util.HealthOptions;
import com.grandhaven.util.PasswordHasher;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Hồ sơ sức khỏe nhập hộ cho khách đi cùng. Người đặt phòng chọn gói (đã check-in) → chọn khách → nhập; khách có tài khoản
 * riêng tự khai trong tài khoản của họ nên chỉ hiển thị. Danh sách người trong phòng lấy từ Module 3 (cùng nguồn với màn
 * chọn người dùng liệu trình), không tự suy diễn lại.
 *
 * <p>Layer: Service
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04 (xác nhận hộ của người đặt được ghi cùng thời điểm và IP), Decree 356/2025
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   CompanionHealthServlet → [CompanionHealthServiceImpl] → StayService / SpaSessionService (danh sách gói, người trong phòng)
 *                                                        → CompanionHealthDao → DB (health_profile, consent_record)
 * </pre>
 *
 * @author TheGrandHaven Team
 */
public class CompanionHealthServiceImpl implements CompanionHealthService {

    static final String CONSENT_TYPE = "HEALTH_AND_DIETARY_PROFILE";
    static final String WITHDRAW_TYPE = "HEALTH_DATA_DELETION";
    private static final int MAX_NAME = 255;
    private static final int MAX_NOTES = 1000;

    private final StayService stayService;
    private final SpaSessionService spaService;
    private final CompanionHealthDao dao;
    private final AccountDao accountDao;
    private final AuditLogDao auditLogDao;
    private final ConnectionSource connections;

    public CompanionHealthServiceImpl(SpaSessionService spaService) {
        this(new StayServiceImpl(), spaService, new CompanionHealthDaoImpl(), new AccountDaoImpl(),
                new AuditLogDaoImpl(), DbContext::getConnection);
    }

    CompanionHealthServiceImpl(StayService stayService, SpaSessionService spaService, CompanionHealthDao dao,
            AccountDao accountDao, AuditLogDao auditLogDao, ConnectionSource connections) {
        this.stayService = stayService;
        this.spaService = spaService;
        this.dao = dao;
        this.accountDao = accountDao;
        this.auditLogDao = auditLogDao;
        this.connections = connections;
    }



    @Override
    public CompanionHealthResponse view(int accountId, int guestProfileId, Integer bookingId, Integer declarationId)
            throws Exception {
        CompanionHealthResponse response = new CompanionHealthResponse();
        // Gói đã check-in mà người này vào được: người đặt (kể cả khi không ở lại) hoặc thành viên của phòng
        List<MyBookingCardDto> stays = accessibleStays(guestProfileId);
        response.setStays(stays);
        try {
            response.setDeletable(deletableStays(stayService.getMyBookings(accountId).getPast()));
        } catch (Exception e) {
            // Phần "xoá theo gói" là phụ: lỗi ở đây (vd. chưa chạy SYNC [S20]) không được làm mất ô chọn gói / khách
            java.util.logging.Logger.getLogger(CompanionHealthServiceImpl.class.getName())
                    .log(java.util.logging.Level.WARNING, "Companion health: cannot list deletable stays", e);
            response.setDeletable(new ArrayList<>());
        }
        MyBookingCardDto stay = pick(stays, bookingId);
        if (stay == null) {
            return response;
        }
        response.setStay(stay);
        RoomList found = rooms(guestProfileId, stay);
        response.setRooms(found.rooms());
        response.setBooker(found.booker());
        if (declarationId != null && response.isBooker()) {
            for (Room room : found.rooms()) {
                for (Person person : room.getPeople()) {
                    if (person.isEditable() && person.getDeclarationId() == declarationId) {
                        response.setSelected(person);
                        response.setRecords(records(person.getDeclarationId()));
                    }
                }
            }
        }
        return response;
    }

    @Override
    public List<CompanionHealthSummary> declaredProfiles(int accountId, int guestProfileId) throws Exception {
        List<CompanionHealthSummary> out = new ArrayList<>();
        for (MyBookingCardDto stay : accessibleStays(guestProfileId)) {
            for (Room room : rooms(guestProfileId, stay).rooms()) {
                for (Person person : room.getPeople()) {
                    if (!person.isEditable() || person.getSavedCount() <= 0) {
                        continue;
                    }
                    CompanionHealthSummary summary = new CompanionHealthSummary(person.getDeclarationId(),
                            person.getName(), stay, room.getVillaNumber());
                    for (HealthProfileResponse record : records(person.getDeclarationId())) {
                        String category = record.getDataCategory();
                        if ("PHYSICAL_CONDITION".equals(category)) {
                            summary.getPhysical().add(record);
                        } else if ("DIETARY_PREFERENCE".equals(category)) {
                            summary.getDietary().add(record);
                        } else if ("FOOD_ALLERGY".equals(category)) {
                            summary.getAllergy().add(record);
                        }
                    }
                    out.add(summary);
                }
            }
        }
        return out;
    }

    @Override
    public List<CompanionDeleteTarget> deleteTargets(int accountId, int guestProfileId) throws Exception {
        List<CompanionDeleteTarget> out = new ArrayList<>();
        // Gói đang lưu trú: hiện để người dùng thấy ai có dữ liệu, nhưng chưa xoá được cho tới khi kết thúc kỳ lưu trú
        for (CompanionHealthSummary summary : declaredProfiles(accountId, guestProfileId)) {
            MyBookingCardDto stay = summary.getStay();
            out.add(new CompanionDeleteTarget(summary.getName(), stay.getBookingId(), summary.getDeclarationId(),
                    stay.getPackageName(), stay.getBookingCode(), summary.getVillaNumber(),
                    summary.getPhysical().size() + summary.getDietary().size() + summary.getAllergy().size(), false));
        }
        // Gói đã kết thúc (cùng cách phân loại với My Bookings): xoá được từng khách
        Map<Integer, MyBookingCardDto> past = new LinkedHashMap<>();
        for (MyBookingCardDto stay : stayService.getMyBookings(accountId).getPast()) {
            past.put(stay.getBookingId(), stay);
        }
        for (CompanionHealthDao.DataHolder holder : dao.findDataHolders(past.keySet())) {
            MyBookingCardDto stay = past.get(holder.bookingId());
            out.add(new CompanionDeleteTarget(holder.guestName(), holder.bookingId(), holder.declarationId(),
                    stay.getPackageName(), stay.getBookingCode(), stay.getVillaNumber(), holder.rows(), true));
        }
        return out;
    }

    @Override
    public List<MyBookingCardDto> selfStays(int guestProfileId) throws Exception {
        List<MyBookingCardDto> out = new ArrayList<>();
        for (MyBookingCardDto stay : accessibleStays(guestProfileId)) {
            List<String> villas = new ArrayList<>();
            boolean inside = false;
            for (Room room : rooms(guestProfileId, stay).rooms()) {
                for (Person person : room.getPeople()) {
                    if (person.isSelf()) {
                        inside = true;
                        if (room.getVillaNumber() != null && !villas.contains(room.getVillaNumber())) {
                            villas.add(room.getVillaNumber());
                        }
                    }
                }
            }
            // Chỉ gói mà chủ tài khoản thật sự ở trong phòng; gói chỉ đặt hộ người khác thì không ghi
            if (inside) {
                MyBookingCardDto card = new MyBookingCardDto();
                card.setBookingId(stay.getBookingId());
                card.setBookingCode(stay.getBookingCode());
                card.setPackageName(stay.getPackageName());
                card.setCheckIn(stay.getCheckIn());
                card.setCheckOut(stay.getCheckOut());
                card.setVillaNumber(String.join(", ", villas));
                out.add(card);
            }
        }
        return out;
    }

    @Override
    public boolean selfStayInProgress(int accountId) throws Exception {
        return !stayService.getMyBookings(accountId).getActive().isEmpty();
    }

    @Override
    public void verifyPassword(int accountId, String confirmedPassword) throws Exception {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("hc.err.account");
        }
        if (account.getPasswordHash() != null && !account.getPasswordHash().isEmpty()
                && (confirmedPassword == null || !PasswordHasher.verify(confirmedPassword, account.getPasswordHash()))) {
            throw new IllegalArgumentException("hc.err.password");
        }
    }

    private List<MyBookingCardDto> accessibleStays(int guestProfileId) throws SQLException {
        List<SpaStayChoice> rooms;
        try {
            rooms = spaService.listStays(guestProfileId);
        } catch (com.grandhaven.spa.support.BusinessException e) {
            // UC02: Khi chưa có kỳ lưu trú nhận phòng, hiển thị danh sách người đi cùng rỗng.
            if (guestProfileId > 0 && "M3-002".equals(e.getCode())) { return List.of(); }
            throw e;
        }
        List<Integer> roomIds = new ArrayList<>();
        for (SpaStayChoice room : rooms) {
            roomIds.add(room.getRoomBookingId());
        }
        Map<Integer, Integer> bookingIds = dao.bookingIdsByRoom(roomIds);
        Map<String, MyBookingCardDto> byCode = new LinkedHashMap<>();
        for (SpaStayChoice room : rooms) {
            Integer bookingId = bookingIds.get(room.getRoomBookingId());
            if (bookingId == null || room.getBookingCode() == null) {
                continue;
            }
            MyBookingCardDto card = byCode.get(room.getBookingCode());
            if (card == null) {
                card = new MyBookingCardDto();
                card.setBookingId(bookingId);
                card.setBookingCode(room.getBookingCode());
                card.setPackageName(room.getPackageName());
                card.setVillaNumber(room.getVillaNumber());
                card.setCheckIn(room.getCheckInDate());
                card.setCheckOut(room.getCheckOutDate());
                byCode.put(room.getBookingCode(), card);
            } else if (room.getVillaNumber() != null && card.getVillaNumber() != null
                    && !card.getVillaNumber().contains(room.getVillaNumber())) {
                card.setVillaNumber(card.getVillaNumber() + ", " + room.getVillaNumber());
            }
        }
        return new ArrayList<>(byCode.values());
    }

    private static MyBookingCardDto pick(List<MyBookingCardDto> stays, Integer bookingId) {
        if (bookingId != null) {
            for (MyBookingCardDto stay : stays) {
                if (stay.getBookingId() == bookingId) {
                    return stay;
                }
            }
        }
        return stays.isEmpty() ? null : stays.get(0);
    }

    private record RoomList(List<Room> rooms, boolean booker) {
    }

    private RoomList rooms(int guestProfileId, MyBookingCardDto stay) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        boolean booker = true;
        List<Integer> roomIds = new ArrayList<>();
        List<String> villas = new ArrayList<>();
        for (SpaStayChoice room : spaService.listStays(guestProfileId)) {
            if (stay.getBookingCode() != null && stay.getBookingCode().equals(room.getBookingCode())) {
                roomIds.add(room.getRoomBookingId());
                villas.add(room.getVillaNumber());
            }
        }
        List<List<SpaMemberChoice>> perRoom = new ArrayList<>();
        List<Integer> declared = new ArrayList<>();
        for (int roomBookingId : roomIds) {
            List<SpaMemberChoice> people = spaService.listMembers(guestProfileId, roomBookingId);
            perRoom.add(people);
            for (SpaMemberChoice choice : people) {
                if (!choice.isAccount()) {
                    declared.add(RecipientKey.declarationId(choice.getKey()));
                }
            }
        }
        Map<Integer, Integer> counts = dao.countByDeclarations(declared);
        for (int i = 0; i < roomIds.size(); i++) {
            List<Person> people = new ArrayList<>();
            for (SpaMemberChoice choice : perRoom.get(i)) {
                if (choice.isAccount()) {
                    people.add(new Person(0, choice.getFullName(), false, choice.isSelf(), 0));
                } else {
                    int declarationId = RecipientKey.declarationId(choice.getKey());
                    people.add(new Person(declarationId, choice.getFullName(), true, false,
                            counts.getOrDefault(declarationId, 0)));
                }
            }
            rooms.add(new Room(roomIds.get(i), villas.get(i), people));
        }
        // Không có phòng nào đã check-in → không ai khai hộ được
        return new RoomList(rooms, booker && !rooms.isEmpty());
    }

    private List<HealthProfileResponse> records(int declarationId) throws SQLException {
        List<HealthProfileResponse> out = new ArrayList<>();
        for (HealthProfile hp : dao.findByDeclaration(declarationId)) {
            HealthProfileResponse r = new HealthProfileResponse();
            r.setHealthProfileId(hp.getHealthProfileId());
            r.setDataCategory(hp.getDataCategory());
            r.setConditionName(hp.getConditionName());
            r.setSeverity(hp.getSeverity());
            r.setConditionNotes(decryptQuietly(hp.getNotesEncrypted()));
            r.setSharedWithSpa(hp.isConsentGiven());
            out.add(r);
        }
        return out;
    }

    private static String decryptQuietly(String encrypted) {
        try {
            String plain = EncryptionUtil.decrypt(encrypted);
            return plain == null ? "" : plain;
        } catch (Exception e) {
            return "";
        }
    }

    private List<DeletableStay> deletableStays(List<MyBookingCardDto> past) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        for (MyBookingCardDto stay : past) {
            ids.add(stay.getBookingId());
        }
        Map<Integer, CompanionHealthDao.DataSummary> summary = dao.summarizeByBooking(ids);
        List<DeletableStay> out = new ArrayList<>();
        for (MyBookingCardDto stay : past) {
            CompanionHealthDao.DataSummary data = summary.get(stay.getBookingId());
            if (data != null && data.rows() > 0) {
                out.add(new DeletableStay(stay, data.rows(), data.guests()));
            }
        }
        return out;
    }



    @Override
    public void save(int accountId, int guestProfileId, int bookingId, int declarationId, CompanionHealthForm form)
            throws Exception {
        // BR-04: không có xác nhận của người đặt thì không lưu gì cả
        if (form == null || !form.isConfirmed()) {
            throw new IllegalArgumentException("hc.err.confirm");
        }
        requireAccess(accountId, guestProfileId, bookingId, declarationId);
        List<HealthProfile> existing = dao.findByDeclaration(declarationId);
        List<HealthProfile> rows = toRows(form, declarationId, accountId, existing);
        // Chỉ tick "dùng cho spa" (không thêm dòng mới) vẫn hợp lệ nếu còn dòng thể chất chưa chia sẻ
        boolean grantOnly = form.isShareWithSpa() && existing.stream()
                .anyMatch(hp -> "PHYSICAL_CONDITION".equals(hp.getDataCategory()) && !hp.isConsentGiven());
        if (rows.isEmpty() && !grantOnly) {
            throw new IllegalArgumentException("hc.err.nothingToSave");
        }
        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = connections.open()) {
            conn.setAutoCommit(false);
            try {
                // Giống HealthProfileServiceImpl.saveBatchProfiles (chủ tài khoản): danh mục nào gửi lên thì thay cả
                // danh mục đó — kể cả tình trạng thể chất: nhập mới thì xoá dòng cũ rồi ghi dòng mới (không cộng dồn).
                Set<String> replaced = new LinkedHashSet<>();
                for (HealthProfile row : rows) {
                    replaced.add(row.getDataCategory());
                }
                for (String category : replaced) {
                    dao.deleteByDeclarationAndCategory(conn, declarationId, category);
                }
                for (HealthProfile row : rows) {
                    row.setConsentTimestamp(now);
                    dao.insert(conn, row);
                }
                if (form.isShareWithSpa()) {
                    // BR-03: khách đồng ý → mọi dòng thể chất của khách (cũ lẫn mới) therapist đọc được
                    dao.updatePhysicalConsent(conn, declarationId, true, now);
                }
                dao.insertConsent(conn, declarationId, accountId, CONSENT_TYPE, true, now, form.getIpAddress());
                // Người khai có thể không phải người đặt (nhập tay trên màn hình): ghi lại tên để đối chiếu
                String declarant = clean(form.getDeclarantName(), MAX_NAME);
                audit(conn, accountId, "UPDATE", "{\"event\":\"CompanionHealthSaved\",\"declarationId\":" + declarationId
                        + ",\"rows\":" + rows.size()
                        + (form.isShareWithSpa() ? ",\"sharedWithSpa\":true" : "")
                        + (declarant.isEmpty() ? "" : ",\"declarant\":\"" + jsonEscape(declarant) + "\"") + "}");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void deleteItem(int accountId, int guestProfileId, int bookingId, int declarationId, int healthProfileId)
            throws Exception {
        requireAccess(accountId, guestProfileId, bookingId, declarationId);
        try (Connection conn = connections.open()) {
            conn.setAutoCommit(false);
            try {
                if (dao.deleteItem(conn, declarationId, healthProfileId) == 0) {
                    throw new IllegalArgumentException("hc.err.notAllowed");
                }
                audit(conn, accountId, "DELETE", "{\"event\":\"CompanionHealthItemDeleted\",\"declarationId\":"
                        + declarationId + ",\"itemId\":" + healthProfileId + "}");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void requireAccess(int accountId, int guestProfileId, int bookingId, int declarationId) throws Exception {
        CompanionHealthResponse context = view(accountId, guestProfileId, bookingId, declarationId);
        // view() quay về gói đầu tiên khi bookingId lạ → ở đây phải đúng gói được yêu cầu
        if (context.getStay() == null || context.getStay().getBookingId() != bookingId || context.getSelected() == null
                || !context.isBooker()) {
            throw new IllegalArgumentException("hc.err.notAllowed");
        }
    }

    /** Chuẩn hoá form thành các dòng {@code health_profile}; chỉ nhận giá trị nằm trong danh mục (BR-03). */
    private List<HealthProfile> toRows(CompanionHealthForm form, int declarationId, int accountId,
            List<HealthProfile> existing) throws Exception {
        List<HealthProfile> rows = new ArrayList<>();
        String condition = clean(form.getPhysicalCondition(), MAX_NAME);
        if (!condition.isEmpty()) {
            HealthProfile physical = row(declarationId, accountId, "PHYSICAL_CONDITION", condition,
                    severity(form.getPhysicalSeverity(), HealthOptions.PHYSICAL_SEVERITIES), form.getPhysicalNotes());
            // BR-03: chỉ khi khách đồng ý chia sẻ cho spa thì therapist mới đọc được dòng thể chất này
            physical.setConsentGiven(form.isShareWithSpa());
            rows.add(physical);
        }
        Set<String> diets = new LinkedHashSet<>();
        for (String diet : nullSafe(form.getDiets())) {
            if (HealthOptions.DIETS.contains(diet)) {
                diets.add(diet);
            }
        }
        String dietNotes = notesOrExisting(form.getDietNotes(), existing, "DIETARY_PREFERENCE");
        for (String diet : diets) {
            rows.add(row(declarationId, accountId, "DIETARY_PREFERENCE", diet, null, dietNotes));
        }
        if (diets.isEmpty() && !clean(form.getDietNotes(), MAX_NOTES).isEmpty()) {
            rows.add(row(declarationId, accountId, "DIETARY_PREFERENCE", "Dietary Preference", null, form.getDietNotes()));
        }
        Set<String> seenAllergens = new LinkedHashSet<>();
        List<String[]> allergies = new ArrayList<>();
        for (String entry : nullSafe(form.getAllergies())) {
            int cut = entry.lastIndexOf(':');
            String name = (cut < 0 ? entry : entry.substring(0, cut)).trim();
            String level = cut < 0 ? "Moderate" : entry.substring(cut + 1).trim();
            if (HealthOptions.ALLERGENS.contains(name) && seenAllergens.add(name)) {
                allergies.add(new String[] {name, severity(level, HealthOptions.SEVERITIES)});
            }
        }
        String allergyNotes = notesOrExisting(form.getAllergyNotes(), existing, "FOOD_ALLERGY");
        for (String[] allergy : allergies) {
            rows.add(row(declarationId, accountId, "FOOD_ALLERGY", allergy[0], allergy[1], allergyNotes));
        }
        if (allergies.isEmpty() && !clean(form.getAllergyNotes(), MAX_NOTES).isEmpty()) {
            rows.add(row(declarationId, accountId, "FOOD_ALLERGY", "Food Allergy",
                    severity(form.getAllergySeverity(), HealthOptions.SEVERITIES), form.getAllergyNotes()));
        }
        return rows;
    }

    private static String notesOrExisting(String typed, List<HealthProfile> existing, String category) {
        if (!clean(typed, MAX_NOTES).isEmpty()) {
            return typed;
        }
        for (HealthProfile hp : existing) {
            if (category.equals(hp.getDataCategory())) {
                String plain = decryptQuietly(hp.getNotesEncrypted());
                if (!plain.isBlank()) {
                    return plain;
                }
            }
        }
        return "";
    }

    private static HealthProfile row(int declarationId, int accountId, String category, String name, String severity,
            String notes) throws Exception {
        HealthProfile hp = new HealthProfile();
        hp.setDeclarationId(declarationId);
        hp.setEnteredByAccountId(accountId);
        hp.setDataCategory(category);
        hp.setConditionName(name);
        hp.setSeverity(severity);
        // SECURITY: ghi chú sức khỏe luôn được mã hoá khi lưu
        hp.setNotesEncrypted(EncryptionUtil.encrypt(clean(notes, MAX_NOTES)));
        hp.setConsentGiven(true);
        hp.setDeleted(false);
        return hp;
    }

    private static String severity(String value, List<String> allowed) {
        return value != null && allowed.contains(value.trim()) ? value.trim() : "Moderate";
    }

    private static String clean(String value, int max) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }

    private static <T> List<T> nullSafe(List<T> list) {
        return list == null ? List.of() : list;
    }



    @Override
    public int deleteBookingData(int accountId, int bookingId, String confirmedPassword, String ipAddress)
            throws Exception {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("hc.err.account");
        }
        // Giống UC05: xác nhận danh tính bằng mật khẩu (tài khoản cũ chưa có mật khẩu thì bỏ qua)
        if (account.getPasswordHash() != null && !account.getPasswordHash().isEmpty()
                && (confirmedPassword == null || !PasswordHasher.verify(confirmedPassword, account.getPasswordHash()))) {
            throw new IllegalArgumentException("hc.err.password");
        }
        // Chỉ gói ĐÃ KẾT THÚC của chính tài khoản này (cùng cách phân loại với màn My Bookings)
        boolean ended = false;
        for (MyBookingCardDto past : stayService.getMyBookings(accountId).getPast()) {
            if (past.getBookingId() == bookingId) {
                ended = true;
            }
        }
        if (!ended) {
            throw new IllegalStateException("hc.err.notEnded");
        }
        int deleted;
        try (Connection conn = connections.open()) {
            conn.setAutoCommit(false);
            try {
                List<Integer> declarationIds = dao.findDeclarationIdsByBooking(conn, bookingId);
                Map<Integer, Integer> counts = dao.countByDeclarations(declarationIds);
                deleted = dao.deleteByDeclarations(conn, declarationIds);
                if (deleted == 0) {
                    throw new IllegalStateException("hc.err.nothing");
                }
                LocalDateTime now = LocalDateTime.now();
                // Decree 356/2025 Art.6: ghi nhận việc rút đồng ý của từng khách có dữ liệu bị xoá
                for (int declarationId : declarationIds) {
                    if (counts.getOrDefault(declarationId, 0) > 0) {
                        dao.insertConsent(conn, declarationId, accountId, WITHDRAW_TYPE, false, now, ipAddress);
                    }
                }
                audit(conn, accountId, "DELETE", "{\"event\":\"CompanionHealthPurged\",\"bookingId\":" + bookingId
                        + ",\"rowsDeleted\":" + deleted + ",\"law\":\"Decree_356_2025\"}");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return deleted;
    }

    @Override
    public int deleteGuestData(int accountId, int guestProfileId, int bookingId, int declarationId,
            String confirmedPassword, String ipAddress) throws Exception {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("hc.err.account");
        }
        // Giống UC05: xác nhận danh tính bằng mật khẩu (tài khoản cũ chưa có mật khẩu thì bỏ qua)
        if (account.getPasswordHash() != null && !account.getPasswordHash().isEmpty()
                && (confirmedPassword == null || !PasswordHasher.verify(confirmedPassword, account.getPasswordHash()))) {
            throw new IllegalArgumentException("hc.err.password");
        }
        // Chỉ xoá khi kỳ lưu trú ĐÃ KẾT THÚC (cùng cách phân loại với màn My Bookings và với xoá theo gói)
        boolean ended = false;
        for (MyBookingCardDto past : stayService.getMyBookings(accountId).getPast()) {
            if (past.getBookingId() == bookingId) {
                ended = true;
            }
        }
        if (!ended) {
            throw new IllegalStateException("hc.err.notEnded");
        }
        int deleted;
        try (Connection conn = connections.open()) {
            conn.setAutoCommit(false);
            try {
                // Khách phải thuộc đúng gói đã kết thúc này (bản khai của một phòng trong gói)
                if (!dao.findDeclarationIdsByBooking(conn, bookingId).contains(declarationId)) {
                    throw new IllegalArgumentException("hc.err.notAllowed");
                }
                deleted = dao.deleteByDeclarations(conn, List.of(declarationId));
                if (deleted == 0) {
                    throw new IllegalStateException("hc.err.nothing");
                }
                // Decree 356/2025 Art.6: ghi nhận việc rút đồng ý của khách có dữ liệu bị xoá
                dao.insertConsent(conn, declarationId, accountId, WITHDRAW_TYPE, false, LocalDateTime.now(), ipAddress);
                audit(conn, accountId, "DELETE", "{\"event\":\"CompanionHealthGuestPurged\",\"declarationId\":"
                        + declarationId + ",\"rowsDeleted\":" + deleted + ",\"law\":\"Decree_356_2025\"}");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return deleted;
    }

    private static String jsonEscape(String value) {
        StringBuilder out = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') {
                out.append('\\').append(c);
            } else if (c < 0x20) {
                out.append(' ');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private void audit(Connection conn, int accountId, String action, String details) throws SQLException {
        AuditLog log = new AuditLog();
        log.setAccountId(accountId);
        log.setAction(action);
        log.setEntityAffected("health_profile");
        log.setTimestamp(LocalDateTime.now());
        log.setDetails(details);
        auditLogDao.insert(conn, log);
    }
}
