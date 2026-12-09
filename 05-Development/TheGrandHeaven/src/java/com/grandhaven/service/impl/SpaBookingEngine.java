package com.grandhaven.service.impl;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dao.SpaResourceLockDao;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dto.response.LockedStay;
import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.SpaSession;
import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.spa.support.SpaRoles;
import com.grandhaven.spa.support.dao.AuditLogDao;
import com.grandhaven.spa.support.dao.FolioDao;
import com.grandhaven.spa.support.dao.FolioLineItemDao;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.spa.support.dao.TreatmentRoomDao;
import com.grandhaven.util.SpaCouples;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * SpaBookingEngine — giao thức khoá và ghi lịch của Module 3, đặt ở MỘT nơi duy nhất (ADR-M3-001). Chỉ hai
 * ServiceImpl cùng package ({@code SpaSessionServiceImpl}, {@code ReceptionSpaServiceImpl}) dùng.
 *
 * <pre>
 * BEGIN TRAN; SET LOCK_TIMEOUT
 *   1. room_booking   UPDLOCK   (hạn mức dùng chung D3 + phạm vi folio)
 *   2. spa_session    UPDLOCK   (chỉ khi đổi lịch / huỷ)
 *   3. guest_profile  UPDLOCK   (người nhận — L16)
 *   4. account        UPDLOCK   (therapist + role Spa Therapist — I8)
 *   5. treatment_room UPDLOCK   (thử từng phòng phù hợp theo id TĂNG DẦN)
 *   6. kiểm tra lại dưới khoá: hạn mức / dịch vụ còn trong gói (Q6), ca làm (Q11), chồng lấn therapist (+ nghỉ
 *      giữa buổi Q12) / người nhận / phòng
 *   7. ghi: spa_session → (buổi trả phí) folio UPDLOCK → folio_line_item → audit_log (cùng transaction)
 * COMMIT
 * </pre>
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2), UC15
 * <p>BR:      BR-01, BR-07, Data BR #9 (Q6, Q10, Q12; hạn mức phòng D3)
 * <p>Actor:   System (lớp nội bộ — được Guest / Receptionist gọi gián tiếp)
 *
 * <p>ADR: ADR-M3-001, ADR-M3-006, ADR-M3-007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [SpaBookingEngine]
 *       → SpaResourceLockDao.lockXxx() → SpaSessionDao.insert() / updateSchedule() / cancelScheduled()
 *       → FolioLineItemDao.insertCharge() → AuditLogDao.insert() → DB (spa_session, folio_line_item, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
class SpaBookingEngine {

    static final String CHARGE_TYPE = "Extra Spa Session";   // Q8
    static final String SOURCE_MODULE = "M3";

    private final SpaResourceLockDao lockDao;
    private final SpaSessionDao spaSessionDao;
    private final TherapistScheduleDao scheduleDao;
    private final TreatmentRoomDao roomDao;
    private final RetreatPackageDao packageDao;
    private final SpaServiceDao spaServiceDao;
    private final FolioDao folioDao;
    private final FolioLineItemDao lineItemDao;
    private final AuditLogDao auditDao;
    private final CreditCalculator credit;
    private final SpaSchedulingPolicy policy;

    SpaBookingEngine(SpaResourceLockDao lockDao, SpaSessionDao spaSessionDao, TherapistScheduleDao scheduleDao,
            TreatmentRoomDao roomDao, RetreatPackageDao packageDao, SpaServiceDao spaServiceDao, FolioDao folioDao,
            FolioLineItemDao lineItemDao, AuditLogDao auditDao, CreditCalculator credit, SpaSchedulingPolicy policy) {
        this.lockDao = lockDao;
        this.spaSessionDao = spaSessionDao;
        this.scheduleDao = scheduleDao;
        this.roomDao = roomDao;
        this.packageDao = packageDao;
        this.spaServiceDao = spaServiceDao;
        this.folioDao = folioDao;
        this.lineItemDao = lineItemDao;
        this.auditDao = auditDao;
        this.credit = credit;
        this.policy = policy;
    }

    /**
     * BR-01 — khoá theo đúng thứ tự rồi kiểm tra lại mọi điều kiện (UC11, AF11-2, UC15). Không ghi gì.
     *
     * @throws BusinessException M3-002, M3-003, M3-005, M3-006, M3-007, M3-008, M3-009, M3-010, M3-018
     */
    // [GIẢI THÍCH] Trái tim của BR-01: khoá theo THỨ TỰ CỐ ĐỊNH room_booking -> spa_session -> guest_profile -> therapist -> treatment_room
    // (UPDLOCK) để 2 người không đặt cùng 1 slot và không bị deadlock. Dưới khoá kiểm tra LẠI mọi luật vì danh sách
    // giờ trên màn chỉ là gợi ý. Người đến sau sẽ chờ khoá, tới lượt thì slot đã bị chiếm -> M3-007.
    // [GIẢI THÍCH] NÓI GỌN: vấn đề: 2 khách cùng thấy giờ 10:00 trống và cùng bấm. Cách giải: khoá theo một thứ tự cố định cho mọi luồng
    // (phòng ở -> buổi cũ -> khách -> therapist -> phòng trị liệu). Người đến sau phải CHỜ người trước commit; tới lượt
    // thì kiểm lại thấy giờ đã bị chiếm -> M3-007. Thứ tự cố định còn tránh deadlock (A giữ X chờ Y, B giữ Y chờ X).
    LockedSlot lockAndValidate(Connection conn, BookingCommand cmd) throws SQLException {
        // BR-01: khoá theo thứ tự cố định — 1. room_booking
        // [GIẢI THÍCH] Khoá 1: SELECT ... WITH (UPDLOCK) dòng room_booking. Từ đây mọi lần đặt khác của CÙNG phòng phải chờ
        // transaction này xong -> đếm hạn mức gói không bị sai khi 2 người cùng bấm. Phòng không còn Checked-In -> M3-002.
        LockedStay stay = lockDao.lockRoomBooking(conn, cmd.roomBookingId());
        if (stay == null) {
            throw new BusinessException("M3-002");
        }
        // AF11-2: 2. spa_session (chỉ khi đổi lịch)
        if (cmd.excludeSessionId() != null) {
            // [GIẢI THÍCH] Khoá 2 (chỉ khi đổi giờ): khoá chính buổi cũ, kiểm còn Scheduled và đúng người / đúng phòng.
            requireReschedulable(conn, cmd);
        }
        // BR-01: do not book from a stale screen after the service has been retired.
        // [GIẢI THÍCH] Dịch vụ có thể vừa bị ngừng bán sau khi khách mở trang -> kiểm lại, ngừng bán thì M3-006.
        if (spaServiceDao.findActiveById(conn, cmd.service().getSpaServiceId()) == null) {
            throw new BusinessException("M3-006");
        }
        // Q14 (sửa 2026-11-15): liệu trình đôi chỉ đặt mới theo cặp (lockAndValidatePair). Đổi lịch một buổi đôi cũ
        // không có cặp (đặt trước khi có luật) vẫn đi đường này.
        if (cmd.excludeSessionId() == null && SpaCouples.isCouples(cmd.service())) {
            throw new BusinessException("M3-026");
        }
        // BR-01: 3. guest_profile (người nhận). Khách chỉ có bản khai lưu trú không có hồ sơ để khoá — room_booking đã
        // bị khoá ở bước 1 và mọi buổi của người đó thuộc đúng phòng này nên các lần đặt vẫn tuần tự
        // [GIẢI THÍCH] Khoá 3: hồ sơ người dùng liệu trình (người chỉ có tên trong khai báo lưu trú thì không có hồ sơ để khoá).
        boolean declaredRecipient = RecipientKey.isDeclaration(cmd.recipientGuestProfileId());
        if (!declaredRecipient && lockDao.lockGuestProfile(conn, cmd.recipientGuestProfileId()) == null) {
            throw new BusinessException("M3-014");
        }
        // BR-01: 4. account (therapist) — khách đã thấy tên therapist nên KHÔNG tự đổi người khác
        // [GIẢI THÍCH] Khoá 4: therapist. Không tự đổi sang người khác vì khách đã thấy tên therapist trên slot.
        if (!lockDao.lockTherapist(conn, cmd.therapistAccountId(), SpaRoles.THERAPIST_DB)) {
            throw new BusinessException("M3-007");
        }
        // Q6: 6a. hạn mức — đếm lại DƯỚI khoá (D3). Đổi lịch không kiểm tra hạn mức (L22).
        if (cmd.excludeSessionId() == null) {
            // [GIẢI THÍCH] Đếm lại hạn mức gói DƯỚI khoá: hết tổng -> M3-005, hết riêng dịch vụ này -> M3-006,
            // bấm trả phí cho dịch vụ vẫn còn trong gói -> M3-018. Đổi giờ thì bỏ qua (không tốn thêm buổi).
            checkCredit(conn, cmd, stay);
        }
        // Q11: 6b. ca làm (I12)
        // [GIẢI THÍCH] Giờ đặt phải nằm TRỌN trong ca làm của therapist, nếu không -> M3-010.
        if (!scheduleDao.existsShiftCovering(conn, cmd.therapistAccountId(), cmd.start().toLocalDate(), cmd.start(),
                cmd.end())) {
            throw new BusinessException("M3-010");
        }
        // BR-01: 6c. kiểm tra chồng lấn therapist (+ khoảng nghỉ Q12) + người nhận (I5) dưới khoá
        // Q12: therapist phải nghỉ ít nhất spa.therapist.breakMinutes giữa hai buổi → nới khoảng kiểm tra ra hai đầu
        int breakMinutes = policy.therapistBreakMinutes();
        // [GIẢI THÍCH] Therapist không được trùng buổi khác (nới thêm 15 phút nghỉ hai đầu); người nhận cũng không trùng -> M3-007.
        if (spaSessionDao.existsOverlapForTherapist(conn, cmd.therapistAccountId(),
                cmd.start().minusMinutes(breakMinutes), cmd.end().plusMinutes(breakMinutes), cmd.excludeSessionId())
                || recipientOverlaps(conn, cmd)) {
            throw new BusinessException("M3-007");
        }
        // BR-01: 5. treatment_room — thử từng phòng theo id tăng dần, giữ khoá các phòng đã thử
        // I4: phòng 1 chỗ chỉ hợp lệ khi KHÔNG có phiên nào chồng lấn; phòng đôi nhận thêm buổi cùng giờ, cùng dịch vụ,
        // cùng phòng villa (RoomSharing)
        // [GIẢI THÍCH] Khoá 5: phòng trị liệu. Lấy các phòng hợp loại dịch vụ (massage / facial...), thử lần lượt: khoá được và
        // còn trống trong khung giờ -> chọn phòng đó. Thử hết mà không còn phòng -> M3-007.
        List<TreatmentRoom> rooms = roomDao.findSuitableByCategory(cmd.service().getCategory());
        for (TreatmentRoom room : rooms) {
            if (lockDao.lockTreatmentRoom(conn, room.getTreatmentRoomId())
                    && spaSessionDao.isRoomAvailable(conn, room, cmd.start(), cmd.end(), cmd.excludeSessionId(),
                            cmd.roomBookingId(), cmd.service().getSpaServiceId())) {
                return new LockedSlot(room.getTreatmentRoomId(), cmd.start(), cmd.end());
            }
        }
        throw new BusinessException("M3-007");
    }

    /**
     * Q6: kiểm tra hạn mức buổi trong gói của phòng (D3) — gọi DƯỚI khoá room_booking. Buổi trả phí đặt được bất cứ
     * lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (M3-018).
     */
    // [GIẢI THÍCH] Hạn mức gói = số buổi gói tặng (vd FS-02: 1 buổi / người / đêm) - số buổi trong gói đã đặt (không tính buổi huỷ).
    // [GIẢI THÍCH] NÓI GỌN: tính "phòng này còn bao nhiêu buổi miễn phí": tổng buổi gói tặng (theo số khách x số đêm) trừ số buổi trong gói
    // đã đặt, xét cả tổng lẫn riêng dịch vụ. Đặt trong gói mà không đủ -> M3-005 / M3-006; đặt trả phí mà vẫn còn
    // buổi miễn phí cho dịch vụ đó -> M3-018. Đếm DƯỚI khoá phòng nên hai người cùng phòng không tiêu lố hạn mức.
    private void checkCredit(Connection conn, BookingCommand cmd, LockedStay stay) throws SQLException {
        PackageCredits credits = PackageCredits.load(packageDao, stay.packageId(), stay.guestCount(), stay.nights(),
                stay.coveredGuests());
        int included = credits.total();
        int usedTotal = spaSessionDao.countIncludedUsed(conn, cmd.roomBookingId());
        int quota = 0;
        for (SpaInclusion inclusion : credits.inclusions()) {
            if (inclusion.spaServiceId() == cmd.service().getSpaServiceId()) {
                quota = inclusion.quantity();
            }
        }
        if (cmd.kind() == BookingCommand.Kind.INCLUDED && quota == 0) {
            throw new BusinessException("M3-006");
        }
        int usedForService = quota == 0 ? 0 : spaSessionDao.countIncludedUsedByService(conn, cmd.roomBookingId(),
                cmd.service().getSpaServiceId());
        // Q14: liệu trình đôi đặt theo cặp → một lần đặt tiêu tốn 2 buổi trong gói
        int need = SpaCouples.sessionsNeeded(cmd.service().getCategory());
        CreditStatus status = credit.remaining(included, usedTotal, quota, usedForService, need);
        if (cmd.kind() == BookingCommand.Kind.PAID) {
            if (!status.paidAllowed()) {
                throw new BusinessException("M3-018");   // Q6 (sửa 2026-10-14): dịch vụ còn đặt được trong gói
            }
            return;
        }
        if (status.remainingTotal() < need) {
            throw new BusinessException("M3-005");
        }
        if (status.remainingForService() < need) {
            throw new BusinessException("M3-006");
        }
    }

    /**
     * RR-LH-1 — giới hạn KHÁCH tự đặt: một người nhận có tối đa {@code spa.guest.maxSessionsPerDay} buổi chưa huỷ
     * trong một ngày (tính theo ngày diễn ra buổi, cả buổi trong gói lẫn buổi trả phí, kể cả buổi lễ tân đặt).
     * Đổi lịch sang ngày đã đủ cũng bị chặn; đổi giờ trong cùng ngày thì không (buổi đang đổi được loại trừ).
     *
     * <p>Chỉ luồng khách gọi, SAU {@link #lockAndValidate} trong cùng transaction (đã giữ khoá room_booking và
     * guest_profile của người nhận). Lễ tân không bị giới hạn.
     *
     * @throws BusinessException M3-024 khi người nhận đã đủ số buổi trong ngày
     */
    // [GIẢI THÍCH] Luật 3 buổi/người/ngày (RR-LH-1, M3-024): chỉ luồng KHÁCH gọi, lễ tân không bị giới hạn.
    void requireGuestDailySessionLimit(Connection conn, BookingCommand cmd) throws SQLException {
        int max = policy.maxSessionsPerDay();
        if (max <= 0) {
            return;
        }
        int booked = spaSessionDao.countRecipientSessionsOnDate(conn, cmd.recipientGuestProfileId(),
                cmd.start().toLocalDate(), cmd.excludeSessionId());
        if (booked >= max) {
            throw new BusinessException("M3-024");
        }
    }

    /** AF11-2: buổi đang đổi lịch — khoá, phải đúng người nhận + phòng, còn Scheduled và còn trong hạn đổi. */
    private SpaSession requireReschedulable(Connection conn, BookingCommand cmd) throws SQLException {
        SpaSession current = lockDao.lockSession(conn, cmd.excludeSessionId());
        if (current == null || RecipientKey.of(current.getRecipientGuestProfileId(),
                current.getRecipientDeclarationId()) != cmd.recipientGuestProfileId()
                || current.getRoomBookingId() != cmd.roomBookingId()) {
            throw new BusinessException("M3-003");
        }
        if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(current.getSessionStatus())) {
            throw new BusinessException("M3-009");
        }
        if (!policy.canChange(current.getStartTime(), cmd.now())) {
            throw new BusinessException("M3-008");
        }
        return current;
    }

    /**
     * Q14 (sửa 2026-11-15) — liệu trình đôi: khoá và kiểm tra lại CẢ CẶP dưới khoá, rồi chọn MỘT phòng đôi trống hẳn
     * cho cả hai. Thứ tự khoá giữ như {@link #lockAndValidate}: room_booking → (đổi lịch) hai spa_session → hai
     * guest_profile theo khoá tăng dần → hai therapist theo id tăng dần → phòng đôi theo id tăng dần. Không ghi gì.
     *
     * <p>Hai lệnh phải: cùng phòng villa, cùng dịch vụ đôi, cùng giờ, cùng loại buổi; hai người nhận khác nhau; hai
     * therapist khác nhau. Đặt mới: cả hai {@code excludeSessionId == null}; đổi lịch: mỗi lệnh mang buổi của chính
     * người đó và hai buổi phải là MỘT cặp.
     *
     * @return phòng + hai lệnh đã kiểm tra (đổi lịch: therapist có thể đã hoán đổi giữa hai lệnh)
     * @throws BusinessException M3-001, M3-002, M3-003, M3-005, M3-006, M3-007, M3-008, M3-009, M3-010, M3-014,
     *                           M3-018, M3-026
     */
    LockedPair lockAndValidatePair(Connection conn, BookingCommand first, BookingCommand second)
            throws SQLException {
        // GIẢI THÍCH DỄ HIỂU (massage đôi): đặt 1 buổi đôi = 2 người cùng làm liệu trình trong 1 phòng đôi, mỗi người
        // 1 therapist riêng. Hàm này CHỈ KIỂM TRA, chưa ghi gì vào DB, theo 3 bước:
        //  (1) Khoá các bản ghi liên quan (booking, khách, therapist, phòng) theo thứ tự cố định để 2 lễ tân đặt
        //      cùng lúc không đặt trùng nhau và không bị "chờ nhau" (deadlock).
        //  (2) Kiểm tra từng người: dịch vụ còn bán, đủ lượt trong gói (cặp tốn 2 lượt), therapist có ca làm và rảnh.
        //  (3) Tìm 1 phòng đôi TRỐNG HẲN trong giờ đó. Chỉ cần còn người khác trong phòng là từ chối (M3-007) —
        //      vì vậy khách villa khác không thể "ghép chung" vào phòng đôi đã có người.
        // Nếu mọi thứ hợp lệ mới trả về LockedPair; insertPair() sẽ ghi cả 2 dòng trong CÙNG 1 transaction
        // (hoặc cả 2 thành công, hoặc cả 2 không có gì).
        requirePairShape(first, second);
        boolean isReschedule = first.excludeSessionId() != null;
        // BR-01: 1. room_booking (một lần cho cả cặp — hai người cùng phòng villa)
        LockedStay stay = lockDao.lockRoomBooking(conn, first.roomBookingId());
        if (stay == null) {
            throw new BusinessException("M3-002");
        }
        BookingCommand a = first;
        BookingCommand b = second;
        // AF11-2: 2. hai spa_session của cặp (chỉ khi đổi lịch)
        if (isReschedule) {
            Integer partnerId = spaSessionDao.findCouplePartnerId(conn, a.excludeSessionId());
            if (partnerId == null || !partnerId.equals(b.excludeSessionId())) {
                throw new BusinessException("M3-003");
            }
            SpaSession oldA = requireReschedulable(conn, a);
            SpaSession oldB = requireReschedulable(conn, b);
            // Mỗi buổi không nhận therapist cũ của buổi kia (buổi cũ đó vẫn còn trong DB lúc kiểm tra) → hoán đổi
            if (a.therapistAccountId() == oldB.getTherapistAccountId()
                    || b.therapistAccountId() == oldA.getTherapistAccountId()) {
                int therapistOfA = b.therapistAccountId();
                a = withTherapist(a, therapistOfA);
                b = withTherapist(b, first.therapistAccountId());
            }
        }
        // BR-01: dịch vụ còn bán
        if (spaServiceDao.findActiveById(conn, a.service().getSpaServiceId()) == null) {
            throw new BusinessException("M3-006");
        }
        // BR-01: 3. guest_profile của hai người nhận (khoá tăng dần; khách chỉ có bản khai không có hồ sơ để khoá)
        for (int key : new TreeSet<>(List.of(a.recipientGuestProfileId(), b.recipientGuestProfileId()))) {
            if (!RecipientKey.isDeclaration(key) && lockDao.lockGuestProfile(conn, key) == null) {
                throw new BusinessException("M3-014");
            }
        }
        // BR-01: 4. account của hai therapist (id tăng dần)
        for (int therapistId : new TreeSet<>(List.of(a.therapistAccountId(), b.therapistAccountId()))) {
            if (!lockDao.lockTherapist(conn, therapistId, SpaRoles.THERAPIST_DB)) {
                throw new BusinessException("M3-007");
            }
        }
        // Q6 + Q14: 6a. hạn mức — cả cặp tiêu tốn 2 buổi (đổi lịch không kiểm tra hạn mức, L22)
        if (!isReschedule) {
            checkCredit(conn, a, stay);
        }
        int breakMinutes = policy.therapistBreakMinutes();
        for (BookingCommand cmd : List.of(a, b)) {
            // Q11: 6b. ca làm của từng therapist phủ trọn buổi (I12)
            if (!scheduleDao.existsShiftCovering(conn, cmd.therapistAccountId(), cmd.start().toLocalDate(),
                    cmd.start(), cmd.end())) {
                throw new BusinessException("M3-010");
            }
            // BR-01 + Q12: 6c. therapist (nới khoảng nghỉ) và người nhận (I5) không có buổi chồng lấn
            if (spaSessionDao.existsOverlapForTherapist(conn, cmd.therapistAccountId(),
                    cmd.start().minusMinutes(breakMinutes), cmd.end().plusMinutes(breakMinutes),
                    cmd.excludeSessionId())
                    || recipientOverlaps(conn, cmd)) {
                throw new BusinessException("M3-007");
            }
        }
        // BR-01: 5. phòng đôi (capacity ≥ 2) TRỐNG HẲN trong giờ đó — trừ chính hai buổi cũ của cặp khi đổi lịch
        List<Integer> ownSessions = new ArrayList<>();
        if (isReschedule) {
            ownSessions.add(a.excludeSessionId());
            ownSessions.add(b.excludeSessionId());
        }
        for (TreatmentRoom room : roomDao.findSuitableByCategory(a.service().getCategory())) {
            if (room.getCapacity() < SpaCouples.PARTY_SIZE) {
                continue;
            }
            if (lockDao.lockTreatmentRoom(conn, room.getTreatmentRoomId())
                    && ownSessions.containsAll(spaSessionDao.findRoomOverlapSessionIds(conn,
                            room.getTreatmentRoomId(), a.start(), a.end()))) {
                return new LockedPair(new LockedSlot(room.getTreatmentRoomId(), a.start(), a.end()), a, b);
            }
        }
        throw new BusinessException("M3-007");
    }

    /** Q14: hai lệnh có đúng là MỘT cặp liệu trình đôi hợp lệ không (chưa chạm DB). */
    private static void requirePairShape(BookingCommand a, BookingCommand b) {
        if (a == null || b == null || a.service() == null || b.service() == null) {
            throw new BusinessException("M3-001");
        }
        if (!SpaCouples.isCouples(a.service()) || a.service().getSpaServiceId() != b.service().getSpaServiceId()) {
            throw new BusinessException("M3-001");
        }
        if (a.roomBookingId() != b.roomBookingId() || !a.start().equals(b.start()) || a.kind() != b.kind()
                || (a.excludeSessionId() == null) != (b.excludeSessionId() == null)) {
            throw new BusinessException("M3-001");
        }
        // Hai người khác nhau, hai therapist khác nhau
        if (a.recipientGuestProfileId() == 0 || b.recipientGuestProfileId() == 0
                || a.recipientGuestProfileId() == b.recipientGuestProfileId()) {
            throw new BusinessException("M3-026");
        }
        if (a.therapistAccountId() <= 0 || b.therapistAccountId() <= 0
                || a.therapistAccountId() == b.therapistAccountId()) {
            throw new BusinessException("M3-007");
        }
    }

    private static BookingCommand withTherapist(BookingCommand cmd, int therapistAccountId) {
        return new BookingCommand(cmd.kind(), cmd.roomBookingId(), cmd.recipientGuestProfileId(),
                cmd.actorAccountId(), cmd.bookedByKey(), cmd.service(), cmd.start(), therapistAccountId,
                cmd.excludeSessionId(), cmd.paymentMode(), cmd.notesEncrypted(), cmd.now(), cmd.correlationId());
    }

    /**
     * Q14 + SYNC [S23] — ghi CẢ CẶP (hai dòng {@code spa_session} cùng phòng đôi, cùng {@code couple_group_id} =
     * {@code session_id} của dòng thứ nhất) và — với buổi trả phí — hai dòng phí chia đôi giá của cả cặp (BR-07).
     * Gọi SAU {@link #lockAndValidatePair} trong cùng transaction.
     *
     * @return {@code [session_id người thứ nhất, session_id người thứ hai]}
     */
    int[] insertPair(Connection conn, LockedPair pair) throws SQLException {
        boolean isPaid = pair.first().kind() == BookingCommand.Kind.PAID;
        BigDecimal[] share = isPaid ? SpaCouples.splitPrice(pair.first().service().getPrice())
                : new BigDecimal[] {null, null};
        int firstId = insertSession(conn, pair.slot(), pair.first(), share[0], 0);
        int secondId = insertSession(conn, pair.slot(), pair.second(), share[1], firstId);
        if (spaSessionDao.setCoupleGroup(conn, firstId, firstId) != 1) {
            throw new BusinessException("M3-009");
        }
        if (isPaid) {
            postCharge(conn, firstId, pair.first(), share[0]);
            postCharge(conn, secondId, pair.second(), share[1]);
        }
        return new int[] {firstId, secondId};
    }

    /** AF11-2 + Q14: đổi lịch CẢ CẶP sang cùng giờ, cùng phòng đôi (mỗi dòng giữ session_id, giá, dòng phí). */
    void reschedulePair(Connection conn, LockedPair pair, SpaSession beforeFirst, SpaSession beforeSecond)
            throws SQLException {
        SpaSession beforeOfFirst = pair.first().excludeSessionId().equals(beforeFirst.getSessionId())
                ? beforeFirst : beforeSecond;
        SpaSession beforeOfSecond = beforeOfFirst == beforeFirst ? beforeSecond : beforeFirst;
        reschedule(conn, pair.slot(), pair.first(), beforeOfFirst);
        reschedule(conn, pair.slot(), pair.second(), beforeOfSecond);
    }

    /** BR-01 (I5): người dùng liệu trình đã có buổi chồng lấn chưa — theo tài khoản hoặc theo bản khai lưu trú. */
    // [GIẢI THÍCH] Người dùng liệu trình không được có 2 buổi trùng giờ. Người có tài khoản tra theo guest_profile_id,
    // người chỉ có tên trong khai báo lưu trú tra theo declaration_id (RecipientKey âm).
    private boolean recipientOverlaps(Connection conn, BookingCommand cmd) throws SQLException {
        int key = cmd.recipientGuestProfileId();
        return RecipientKey.isDeclaration(key)
                ? spaSessionDao.existsOverlapForDeclaration(conn, RecipientKey.declarationId(key), cmd.start(),
                        cmd.end(), cmd.excludeSessionId())
                : spaSessionDao.existsOverlapForRecipient(conn, key, cmd.start(), cmd.end(), cmd.excludeSessionId());
    }

    /** UC11 / UC15: ghi {@code spa_session} (Scheduled) + audit. @return session_id */
    int insertSession(Connection conn, LockedSlot slot, BookingCommand cmd) throws SQLException {
        return insertSession(conn, slot, cmd, cmd.service().getPrice(), 0);
    }

    /**
     * Ghi một dòng {@code spa_session} với giá đóng băng cho trước (buổi trả phí) và mã cặp (liệu trình đôi).
     *
     * @param chargeAmount  giá của dòng này (buổi trả phí; bỏ qua với buổi trong gói)
     * @param coupleGroupId mã cặp ({@code 0} = buổi đơn / dòng thứ nhất của cặp, gán sau)
     */
    // [GIẢI THÍCH] NÓI GỌN: chỉ được gọi SAU lockAndValidate. Chép dữ liệu từ lệnh đặt + phòng trị liệu vừa khoá vào một dòng spa_session
    // trạng thái Scheduled; buổi trả phí lưu luôn giá tại thời điểm đặt. Ghi audit "đã đặt" trong cùng transaction.
    private int insertSession(Connection conn, LockedSlot slot, BookingCommand cmd, BigDecimal chargeAmount,
            int coupleGroupId) throws SQLException {
        // [GIẢI THÍCH] Dựng đối tượng SpaSession từ lệnh đặt rồi INSERT. Buổi trả phí: is_extra = 1, lưu cách thanh toán và GIÁ LÚC ĐẶT
        // (đóng băng giá: sau này spa đổi giá cũng không ảnh hưởng buổi đã đặt).
        boolean isPaid = cmd.kind() == BookingCommand.Kind.PAID;
        SpaSession session = new SpaSession();
        session.setRoomBookingId(cmd.roomBookingId());
        session.setRecipientGuestProfileId(RecipientKey.profileId(cmd.recipientGuestProfileId()));
        session.setRecipientDeclarationId(RecipientKey.declarationId(cmd.recipientGuestProfileId()));
        session.setSpaServiceId(cmd.service().getSpaServiceId());
        session.setTherapistAccountId(cmd.therapistAccountId());
        session.setTreatmentRoomId(slot.treatmentRoomId());
        session.setSessionDate(slot.start().toLocalDate());
        session.setStartTime(slot.start());
        session.setEndTime(slot.end());
        session.setSessionStatus(SpaSessionStatus.SCHEDULED.toDbValue());
        session.setExtra(isPaid);
        session.setPaymentMode(isPaid ? cmd.paymentMode().name() : null);
        session.setChargeAmount(isPaid ? chargeAmount : null);   // giá từ DB, đóng băng (ADR-M3-006)
        session.setCoupleGroupId(coupleGroupId);
        session.setNotes(cmd.notesEncrypted());
        // Q25: người đặt lịch (đã được Service kiểm tra thuộc phòng) + tài khoản thực sự bấm đặt
        session.setBookedByGuestProfileId(RecipientKey.profileId(cmd.bookedByKey()));
        session.setBookedByDeclarationId(RecipientKey.declarationId(cmd.bookedByKey()));
        session.setBookedByAccountId(cmd.actorAccountId());
        // BR-01: chỉ ghi sau khi đã khoá và kiểm tra chồng lấn trong cùng transaction
        int sessionId = spaSessionDao.insert(conn, session);

        // Data BR #9: audit ghi trong CÙNG transaction với spa_session
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", sessionId);
        payload.put("roomBookingId", cmd.roomBookingId());
        payload.put("recipientGuestProfileId", RecipientKey.profileId(cmd.recipientGuestProfileId()));
        if (RecipientKey.isDeclaration(cmd.recipientGuestProfileId())) {
            payload.put("recipientDeclarationId", RecipientKey.declarationId(cmd.recipientGuestProfileId()));
        }
        payload.put("therapistAccountId", cmd.therapistAccountId());
        payload.put("treatmentRoomId", slot.treatmentRoomId());
        payload.put("startTime", slot.start().toString());
        payload.put("isExtra", isPaid);
        if (cmd.bookedByKey() != 0) {
            payload.put(RecipientKey.isDeclaration(cmd.bookedByKey()) ? "bookedByDeclarationId" : "bookedByGuestProfileId",
                    RecipientKey.isDeclaration(cmd.bookedByKey()) ? RecipientKey.declarationId(cmd.bookedByKey())
                            : RecipientKey.profileId(cmd.bookedByKey()));
        }
        if (isPaid) {
            payload.put("paymentMode", cmd.paymentMode().name());
            payload.put("chargeAmount", chargeAmount);
        }
        if (coupleGroupId > 0) {
            payload.put("coupleGroupId", coupleGroupId);
        }
        // [GIẢI THÍCH] Ghi audit_log "SpaSessionScheduled" (ai đặt, buổi nào, giờ nào) trong cùng transaction với INSERT.
        audit(conn, cmd.actorAccountId(), "CREATE", "spa_session#" + sessionId,
                SpaAuditJson.of("SpaSessionScheduled", cmd.correlationId(), cmd.now(), payload));
        return sessionId;
    }

    /**
     * BR-07 — buổi trả phí: khoá folio {@code Open} và ghi đúng MỘT dòng phí (ADR-M3-006). Không ghi {@code payment}
     * (Q3).
     *
     * @throws BusinessException M3-011 khi phòng không có folio Open
     */
    int postCharge(Connection conn, int sessionId, BookingCommand cmd) throws SQLException {
        return postCharge(conn, sessionId, cmd, cmd.service().getPrice());
    }

    /**
     * BR-07 — như {@link #postCharge(Connection, int, BookingCommand)} với số tiền cho trước: liệu trình đôi ghi phần
     * giá của từng người (giá cả cặp chia đôi — Q14).
     */
    // [GIẢI THÍCH] NÓI GỌN: Module 3 không thu tiền, chỉ "ghi nợ" vào hoá đơn phòng: khoá folio đang Open, thêm một dòng phí Spa,
    // ghi audit. Tới lúc check-out, Module 5 cộng các dòng này để thu. Không có folio Open -> M3-011.
    private int postCharge(Connection conn, int sessionId, BookingCommand cmd, BigDecimal amount)
            throws SQLException {
        // [GIẢI THÍCH] Khoá folio (hoá đơn) đang Open của phòng. Không có folio Open (đã thanh toán / chưa mở) -> M3-011.
        // Module 3 chỉ GHI dòng phí; việc thu tiền do Module 5 (check-out) làm.
        Integer folioId = folioDao.findOpenByRoomBookingForUpdate(conn, cmd.roomBookingId());
        if (folioId == null) {
            throw new BusinessException("M3-011");
        }
        String suffix = SpaCouples.isCouples(cmd.service()) ? " (couple, 1/2)" : "";
        // BR-07: ghi đúng một dòng phí vào folio của room_booking
        // [GIẢI THÍCH] Thêm đúng MỘT dòng phí vào folio_line_item (source_module = M3). Liệu trình đôi: mỗi người một nửa giá.
        int lineItemId = lineItemDao.insertCharge(conn, folioId, CHARGE_TYPE,
                "Spa: " + cmd.service().getServiceName() + suffix + " - session #" + sessionId, amount, cmd.now(),
                SOURCE_MODULE);
        // Data BR #9: audit dòng phí trong cùng transaction
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", sessionId);
        payload.put("folioId", folioId);
        payload.put("lineItemId", lineItemId);
        payload.put("amount", amount);
        audit(conn, cmd.actorAccountId(), "CREATE", "folio_line_item#" + lineItemId,
                SpaAuditJson.of("SpaChargePosted", cmd.correlationId(), cmd.now(), payload));
        return lineItemId;
    }

    /** AF11-2: cập nhật chính dòng đã khoá (giữ session_id, giá, dòng phí — L3). */
    void reschedule(Connection conn, LockedSlot slot, BookingCommand cmd, SpaSession before) throws SQLException {
        SpaSession session = new SpaSession();
        session.setSessionId(cmd.excludeSessionId());
        session.setTherapistAccountId(cmd.therapistAccountId());
        session.setTreatmentRoomId(slot.treatmentRoomId());
        session.setSessionDate(slot.start().toLocalDate());
        session.setStartTime(slot.start());
        session.setEndTime(slot.end());
        // AF11-2: CAS — chỉ cập nhật khi buổi vẫn Scheduled
        if (spaSessionDao.updateSchedule(conn, session) != 1) {
            throw new BusinessException("M3-009");
        }
        // Data BR #9: audit đổi lịch trong cùng transaction
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", cmd.excludeSessionId());
        payload.put("oldStartTime", before.getStartTime().toString());
        payload.put("newStartTime", slot.start().toString());
        payload.put("oldTherapistAccountId", before.getTherapistAccountId());
        payload.put("newTherapistAccountId", cmd.therapistAccountId());
        payload.put("treatmentRoomId", slot.treatmentRoomId());
        audit(conn, cmd.actorAccountId(), "UPDATE", "spa_session#" + cmd.excludeSessionId(),
                SpaAuditJson.of("SpaSessionRescheduled", cmd.correlationId(), cmd.now(), payload));
    }

    /**
     * AF11-2 / UC15 — huỷ buổi (L21). Khoá room_booking → spa_session → CAS Cancelled → (buổi trả phí) dòng phí ÂM.
     * Khách: phải là người nhận và còn hơn 24 giờ (Q10). Lễ tân: phải trước giờ bắt đầu, không áp 24 giờ.
     *
     * @throws BusinessException M3-002, M3-003, M3-008, M3-009, M3-011, M3-025 (khách hết lượt tự huỷ trong ngày)
     */
    // [GIẢI THÍCH] Huỷ buổi: khoá room_booking -> spa_session; chỉ huỷ buổi còn Scheduled (M3-009).
    // Khách: còn > 24 giờ (M3-008) + phòng còn lượt tự huỷ trong ngày (M3-025). Lễ tân: trước giờ bắt đầu.
    // Therapist / Admin: trước giờ kết thúc (M3-022). Buổi trả phí -> dòng phí ÂM; liệu trình đôi -> huỷ cả cặp.
    // [GIẢI THÍCH] NÓI GỌN: một hàm huỷ cho mọi vai trò, chỉ khác luật thời gian: khách cần còn > 24h + còn lượt tự huỷ; lễ tân trước giờ
    // bắt đầu; therapist / Admin trước giờ kết thúc. Trình tự: khoá phòng -> khoá buổi -> kiểm còn Scheduled -> kiểm luật
    // theo vai trò -> (liệu trình đôi thì huỷ cả cặp) -> UPDATE có điều kiện -> buổi trả phí ghi dòng phí âm -> audit.
    CancelOutcome cancel(Connection conn, CancelCommand cmd) throws SQLException {
        // [GIẢI THÍCH] Đọc thử buổi (chưa khoá) để biết thuộc phòng nào, rồi mới khoá đúng thứ tự room_booking -> spa_session.
        SpaSession peek = spaSessionDao.findSessionById(conn, cmd.sessionId());
        if (peek == null) {
            throw new BusinessException("M3-003");
        }
        // AF11-2: khách chỉ huỷ được buổi mà mình là người nhận
        if (cmd.by() == CancelCommand.Canceller.GUEST
                && RecipientKey.of(peek.getRecipientGuestProfileId(), peek.getRecipientDeclarationId())
                        != cmd.guestProfileId()) {
            throw new BusinessException("M3-003");
        }
        // BR-01: khoá theo thứ tự cố định — 1. room_booking
        LockedStay stay = lockDao.lockRoomBooking(conn, peek.getRoomBookingId());
        if (stay == null) {
            throw new BusinessException("M3-002");
        }
        // BR-01: 2. spa_session
        SpaSession session = lockDao.lockSession(conn, cmd.sessionId());
        if (session == null) {
            throw new BusinessException("M3-003");
        }
        if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(session.getSessionStatus())) {
            throw new BusinessException("M3-009");
        }
        switch (cmd.by()) {
            case GUEST:
                // Q10: khách chỉ huỷ khi còn hơn 24 giờ
                if (!policy.canChange(session.getStartTime(), cmd.now())) {
                    throw new BusinessException("M3-008");
                }
                // [GIẢI THÍCH] Lượt tự huỷ của khách trong ngày: tối đa max(2, 1 x số người trong phòng); hết lượt -> M3-025.
                requireGuestCancelQuota(conn, stay, cmd.now());
                break;
            case RECEPTIONIST:
                if (!cmd.now().isBefore(session.getStartTime())) {
                    throw new BusinessException("M3-009");   // L21: lễ tân — buổi đã bắt đầu
                }
                break;
            case THERAPIST:
                // Gói B: therapist chỉ huỷ buổi của CHÍNH mình (không tiết lộ buổi của người khác)
                if (session.getTherapistAccountId() != cmd.actorAccountId()) {
                    throw new BusinessException("M3-003");
                }
                requireNotEnded(session, cmd.now());
                break;
            default:
                requireNotEnded(session, cmd.now());   // Admin
                break;
        }
        // Q14 + SYNC [S23]: liệu trình đôi — huỷ một người là huỷ CẢ CẶP (buổi kia còn Scheduled thì khoá và huỷ
        // cùng transaction, cùng lý do). Buổi kia đã đóng / đã huỷ thì để nguyên.
        // [GIẢI THÍCH] Liệu trình đôi: huỷ một người là huỷ cả cặp trong cùng transaction.
        Integer partnerId = spaSessionDao.findCouplePartnerId(conn, session.getSessionId());
        SpaSession partner = partnerId == null ? null : lockDao.lockSession(conn, partnerId);
        if (partner != null && !SpaSessionStatus.SCHEDULED.toDbValue().equals(partner.getSessionStatus())) {
            partner = null;
        }
        // BR-01: 3. folio (buổi trả phí) — khoá và kiểm folio còn mở TRƯỚC khi đổi trạng thái
        boolean needsFolio = session.isExtra() || (partner != null && partner.isExtra());
        // [GIẢI THÍCH] Buổi trả phí: folio (hoá đơn phòng) phải còn Open, nếu đã quyết toán -> M3-011.
        Integer folioId = needsFolio ? requireOpenFolio(conn, session.getRoomBookingId()) : null;
        CancelOutcome outcome = cancelOne(conn, cmd, session, folioId, null);
        if (partner != null) {
            cancelOne(conn, cmd, partner, folioId, session.getSessionId());
        }
        return outcome;
    }

    /**
     * L21: CAS Scheduled → Cancelled cho MỘT buổi đã khoá, ghi dòng phí âm (buổi trả phí) và audit.
     *
     * @param pairedWith buổi đã huỷ cùng lúc (huỷ theo cặp liệu trình đôi); {@code null} với buổi được chọn huỷ
     */
    private CancelOutcome cancelOne(Connection conn, CancelCommand cmd, SpaSession session, Integer folioId,
            Integer pairedWith) throws SQLException {
        // [GIẢI THÍCH] UPDATE ... SET session_status = Cancelled WHERE session_id = ? AND session_status = Scheduled.
        // Trả về số dòng cập nhật: khác 1 nghĩa là buổi vừa bị người khác đổi trạng thái -> M3-009.
        if (spaSessionDao.cancelScheduled(conn, session.getSessionId(), cmd.now(), cmd.actorAccountId(),
                cmd.by().dbRole(), cmd.reasonCode(), cmd.reason(), cmd.noteEncrypted()) != 1) {
            throw new BusinessException("M3-009");
        }
        boolean hasCharge = session.isExtra() && session.getChargeAmount() != null
                && session.getChargeAmount().signum() != 0;
        // [GIẢI THÍCH] Không xoá dòng phí cũ: ghi thêm một dòng phí ÂM bằng đúng số tiền (bút toán đảo, BR-07) để giữ lịch sử.
        BigDecimal reversal = hasCharge ? session.getChargeAmount().negate() : null;
        Integer reversalId = hasCharge
                ? reverseCharge(conn, folioId, session, cmd.actorAccountId(), cmd.now(), cmd.correlationId()) : null;
        // Data BR #9: audit huỷ buổi trong cùng transaction
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", session.getSessionId());
        payload.put("roomBookingId", session.getRoomBookingId());
        payload.put("isExtra", session.isExtra());
        payload.put("reversalLineItemId", reversalId);
        payload.put("amount", reversal);
        payload.put("cancelledBy", cmd.by().name());
        payload.put("reasonCode", cmd.reasonCode());
        payload.put("hasTherapistNote", cmd.noteEncrypted() != null);   // không ghi nội dung ghi chú vào audit
        if (cmd.reason() != null) {
            payload.put("reason", cmd.reason());
        }
        if (pairedWith != null) {
            payload.put("cancelledWithCoupleSessionId", pairedWith);
        }
        audit(conn, cmd.actorAccountId(), "UPDATE", "spa_session#" + session.getSessionId(),
                SpaAuditJson.of("SpaSessionCancelled", cmd.correlationId(), cmd.now(), payload));
        return new CancelOutcome(session.getSessionId(), session.getRoomBookingId(), session.isExtra(), reversalId);
    }

    /**
     * RR-LH-1 — giới hạn KHÁCH tự huỷ: mỗi phòng được huỷ {@code max(spa.guest.minCancelsPerRoomPerDay,
     * spa.guest.maxCancelsPerPersonPerDay × số người của phòng)} lần trong một ngày, tính theo ngày huỷ (về lại từ
     * 00:00). Lễ tân / therapist / Admin huỷ không tính và không bị chặn; đổi lịch không tính là huỷ.
     * Gọi DƯỚI khoá room_booking nên hai lần huỷ đồng thời của cùng phòng không vượt hạn mức.
     *
     * @throws BusinessException M3-025 khi phòng đã dùng hết số lần tự huỷ trong ngày
     */
    // [GIẢI THÍCH] NÓI GỌN: chống khách đặt rồi huỷ liên tục để "giữ chỗ". Hạn mức theo PHÒNG trong một ngày = max(2, số người);
    // đếm số lần khách đã tự huỷ từ 00:00 hôm nay, đạt hạn mức thì chặn (M3-025). Nhân viên huỷ không bị tính.
    private void requireGuestCancelQuota(Connection conn, LockedStay stay, LocalDateTime now) throws SQLException {
        // [GIẢI THÍCH] Đếm số lần KHÁCH tự huỷ của phòng trong hôm nay (00:00 tới 00:00 hôm sau); đạt hạn mức -> M3-025.
        // Chỉ tính lần huỷ có cancelled_by_role = GUEST; lễ tân / therapist huỷ không bị tính.
        int quota = policy.guestCancelQuota(stay.guestCount());
        if (quota == Integer.MAX_VALUE) {
            return;
        }
        LocalDateTime dayStart = now.toLocalDate().atStartOfDay();
        int used = spaSessionDao.countGuestCancelsBetween(conn, stay.roomBookingId(), dayStart, dayStart.plusDays(1));
        if (used >= quota) {
            throw new BusinessException("M3-025");
        }
    }

    /** Gói B: therapist / Admin huỷ được đến HẾT giờ kết thúc; sau đó chỉ Admin hiệu chỉnh kết quả (gói A). */
    // [GIẢI THÍCH] Therapist / Admin huỷ được tới trước giờ KẾT THÚC; buổi đã kết thúc thì chỉ còn cách "hiệu chỉnh kết quả".
    private static void requireNotEnded(SpaSession session, LocalDateTime now) {
        if (!now.isBefore(session.getEndTime())) {
            throw new BusinessException("M3-022");
        }
    }

    /**
     * Gói B — đổi therapist của buổi, GIỮ nguyên giờ và phòng (lễ tân / Admin; không áp 24 giờ). Khoá room_booking →
     * spa_session → account therapist mới; kiểm ca làm và chồng lấn (kể cả khoảng nghỉ Q12) dưới khoá.
     *
     * @param newTherapistAccountId therapist mới (khác therapist hiện tại)
     * @param actorRole             {@code RECEPTION} hoặc {@code ADMIN} (ghi vào audit)
     * @throws BusinessException M3-001 (trùng therapist hiện tại), M3-002, M3-003, M3-007 (therapist mới bận /
     *                           không hợp lệ), M3-009 (buổi đã bắt đầu / không còn Scheduled), M3-010 (ngoài ca)
     */
    void reassignTherapist(Connection conn, int roomBookingId, int sessionId, int newTherapistAccountId,
            int actorAccountId, String actorRole, LocalDateTime now, String correlationId) throws SQLException {
        // BR-01: 1. room_booking
        if (lockDao.lockRoomBooking(conn, roomBookingId) == null) {
            throw new BusinessException("M3-002");
        }
        // BR-01: 2. spa_session — phải thuộc đúng phòng đang xem
        SpaSession session = lockDao.lockSession(conn, sessionId);
        if (session == null || session.getRoomBookingId() != roomBookingId) {
            throw new BusinessException("M3-003");
        }
        if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(session.getSessionStatus())
                || !now.isBefore(session.getStartTime())) {
            throw new BusinessException("M3-009");   // chỉ đổi người trước giờ bắt đầu
        }
        int from = session.getTherapistAccountId();
        if (from == newTherapistAccountId) {
            throw new BusinessException("M3-001");
        }
        // BR-01: 4. account (therapist mới) — phải là therapist đang hoạt động
        if (!lockDao.lockTherapist(conn, newTherapistAccountId, SpaRoles.THERAPIST_DB)) {
            throw new BusinessException("M3-007");
        }
        // Q11: ca làm của therapist mới phải phủ trọn buổi
        if (!scheduleDao.existsShiftCovering(conn, newTherapistAccountId, session.getSessionDate(),
                session.getStartTime(), session.getEndTime())) {
            throw new BusinessException("M3-010");
        }
        // BR-01 + Q12: therapist mới không có buổi chồng lấn (nới khoảng nghỉ hai đầu)
        int breakMinutes = policy.therapistBreakMinutes();
        if (spaSessionDao.existsOverlapForTherapist(conn, newTherapistAccountId,
                session.getStartTime().minusMinutes(breakMinutes), session.getEndTime().plusMinutes(breakMinutes),
                sessionId)) {
            throw new BusinessException("M3-007");
        }
        if (spaSessionDao.updateTherapist(conn, sessionId, from, newTherapistAccountId) != 1) {
            throw new BusinessException("M3-009");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", sessionId);
        payload.put("roomBookingId", roomBookingId);
        payload.put("oldTherapistAccountId", from);
        payload.put("newTherapistAccountId", newTherapistAccountId);
        payload.put("by", actorRole);
        audit(conn, actorAccountId, "UPDATE", "spa_session#" + sessionId,
                SpaAuditJson.of("SpaSessionTherapistReassigned", correlationId, now, payload));
    }

    /**
     * Gói A — Admin hiệu chỉnh buổi ĐÃ ĐÓNG ({@code Completed} / {@code No-Show}) thành {@code Cancelled}: khoá
     * room_booking → spa_session → CAS → (buổi trả phí) dòng phí ÂM. Credit trong gói tự trả lại vì buổi huỷ không tính
     * vào hạn mức. Phòng phải còn Checked-In và folio còn mở (để ghi dòng phí âm).
     *
     * @param adminAccountId Admin thực hiện (đã kiểm quyền ở Service)
     * @param reason         lý do hiệu chỉnh (đã kiểm khác rỗng)
     * @throws BusinessException M3-002 (phòng không còn Checked-In), M3-003, M3-009 (không phải buổi đã đóng /
     *                           đổi trước), M3-011 (folio đã đóng)
     */
    CancelOutcome cancelClosedSession(Connection conn, int sessionId, int adminAccountId, String reason,
            LocalDateTime now, String correlationId) throws SQLException {
        SpaSession peek = spaSessionDao.findSessionById(conn, sessionId);
        if (peek == null) {
            throw new BusinessException("M3-003");
        }
        // BR-01: khoá theo thứ tự cố định — 1. room_booking
        if (lockDao.lockRoomBooking(conn, peek.getRoomBookingId()) == null) {
            throw new BusinessException("M3-002");
        }
        // BR-01: 2. spa_session
        SpaSession session = lockDao.lockSession(conn, sessionId);
        if (session == null) {
            throw new BusinessException("M3-003");
        }
        SpaSessionStatus from = SpaSessionStatus.fromDbValue(session.getSessionStatus());
        if (!from.canCorrectTo(SpaSessionStatus.CANCELLED)) {
            throw new BusinessException("M3-009");
        }
        // BR-01: 3. folio (buổi trả phí) — khoá và kiểm folio còn mở TRƯỚC khi đổi trạng thái
        Integer folioId = session.isExtra() ? requireOpenFolio(conn, session.getRoomBookingId()) : null;
        if (spaSessionDao.cancelClosedByAdmin(conn, sessionId, from.toDbValue(), now, adminAccountId, reason) != 1) {
            throw new BusinessException("M3-009");
        }
        BigDecimal reversal = session.isExtra() ? session.getChargeAmount().negate() : null;
        Integer reversalId = session.isExtra()
                ? reverseCharge(conn, folioId, session, adminAccountId, now, correlationId) : null;
        // Data BR #9: audit hiệu chỉnh trong cùng transaction (lý do do Admin nhập — không ghi dữ liệu sức khoẻ)
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", sessionId);
        payload.put("roomBookingId", session.getRoomBookingId());
        payload.put("fromStatus", from.toDbValue());
        payload.put("toStatus", SpaSessionStatus.CANCELLED.toDbValue());
        payload.put("isExtra", session.isExtra());
        payload.put("reversalLineItemId", reversalId);
        payload.put("amount", reversal);
        payload.put("reason", reason);
        audit(conn, adminAccountId, "UPDATE", "spa_session#" + sessionId,
                SpaAuditJson.of("AdminSpaOutcomeCorrected", correlationId, now, payload));
        return new CancelOutcome(sessionId, session.getRoomBookingId(), session.isExtra(), reversalId);
    }

    /**
     * BR-01 bước 3: khoá folio đang mở của room_booking (UPDLOCK).
     *
     * @return {@code folio_id}
     * @throws BusinessException M3-011 khi phòng không có folio đang mở
     */
    private int requireOpenFolio(Connection conn, int roomBookingId) throws SQLException {
        Integer folioId = folioDao.findOpenByRoomBookingForUpdate(conn, roomBookingId);
        if (folioId == null) {
            throw new BusinessException("M3-011");
        }
        return folioId;
    }

    /**
     * BR-07: buổi trả phí bị huỷ → ghi dòng phí ÂM vào folio đã khoá của room_booking (+ audit, cùng transaction).
     *
     * @return {@code line_item_id} của dòng phí âm
     */
    private Integer reverseCharge(Connection conn, int folioId, SpaSession session, int actorAccountId,
            LocalDateTime now, String correlationId) throws SQLException {
        SpaService service = spaServiceDao.findById(conn, session.getSpaServiceId());
        String serviceName = service == null ? "Spa" : service.getServiceName();
        BigDecimal reversal = session.getChargeAmount().negate();
        Integer reversalId = lineItemDao.insertCharge(conn, folioId, CHARGE_TYPE,
                "Huỷ spa: " + serviceName + " - session #" + session.getSessionId(), reversal, now, SOURCE_MODULE);
        // Data BR #9: audit dòng phí âm trong cùng transaction
        Map<String, Object> linePayload = new LinkedHashMap<>();
        linePayload.put("sessionId", session.getSessionId());
        linePayload.put("folioId", folioId);
        linePayload.put("lineItemId", reversalId);
        linePayload.put("amount", reversal);
        audit(conn, actorAccountId, "CREATE", "folio_line_item#" + reversalId,
                SpaAuditJson.of("SpaChargeReversed", correlationId, now, linePayload));
        return reversalId;
    }

    /** Data BR #9: ghi {@code audit_log} trên CÙNG connection (cùng transaction) với thao tác nghiệp vụ. */
    private void audit(Connection conn, int accountId, String action, String entity, String details)
            throws SQLException {
        AuditLog log = new AuditLog();
        log.setAccountId(accountId);
        log.setAction(action);
        log.setEntityAffected(entity);
        log.setDetails(details);
        auditDao.insert(conn, log);
    }
}
