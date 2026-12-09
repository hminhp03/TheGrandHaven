package com.grandhaven.service.impl;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.request.SlotQuery;
import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.OverdueSessionDto;
import com.grandhaven.dto.response.OverdueSessionRow;
import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaCancelInfo;
import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.dto.response.SpaOutcome;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StayChoiceDto;
import com.grandhaven.dto.response.StayMemberDto;
import com.grandhaven.dto.response.StaySearchResponse;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.dto.response.StaySessionRow;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.dto.response.TherapistChoiceDto;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.SpaService;
import com.grandhaven.service.ReceptionSpaService;
import com.grandhaven.service.SpaAvailabilityService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaRoles;
import com.grandhaven.spa.support.dao.ActiveStay;
import com.grandhaven.spa.support.dao.AuditLogDao;
import com.grandhaven.spa.support.dao.FolioDao;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.spa.support.dao.StayMember;
import com.grandhaven.spa.support.dao.StaySearchRow;
import com.grandhaven.util.SpaCouples;
import com.grandhaven.util.SpaDemoConfig;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ReceptionSpaServiceImpl — UC15: lễ tân đặt buổi cho người đang ở phòng và huỷ buổi kèm lý do (L21).
 *
 * <p>Gói C (2026-11-02): lễ tân đặt được cả buổi TRONG GÓI (trừ hạn mức phòng, không tính phí) như khách tự đặt.
 * Buổi trả phí (Q6, sửa 2026-10-14) đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói
 * (M3-018) — dịch vụ đó lễ tân đặt vào gói. Lễ tân KHÔNG thấy dữ liệu sức khoẻ (BR-03), không nhập ghi chú, không nhập
 * giá (ADR-M3-006).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15 (gọi UC12 để tìm slot)
 * <p>BR:      BR-01, BR-02, BR-03, BR-07, Data BR #9 (qua SpaBookingEngine)
 * <p>Actor:   Receptionist
 *
 * <p>ADR: ADR-M3-001, -006, -007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → ReceptionSpaServlet → [ReceptionSpaServiceImpl] → SpaBookingEngine
 *       → SpaSessionDao / SpaResourceLockDao / FolioLineItemDao → DB (spa_session, folio_line_item, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class ReceptionSpaServiceImpl implements ReceptionSpaService {

    private static final int KEYWORD_MAX = 100;

    private final RoomBookingDao roomBookingDao;
    private final RetreatPackageDao packageDao;
    private final SpaServiceDao spaServiceDao;
    private final SpaSessionDao spaSessionDao;
    private final FolioDao folioDao;
    private final SpaAvailabilityService availability;
    private final SpaBookingEngine engine;
    private final SpaSchedulingPolicy policy;
    private final SpaTransaction tx;
    private final Clock clock;
    /** Lớp thuần, không trạng thái — dùng để xét dịch vụ còn đặt được trong gói (Q6). */
    private final CreditCalculator credit = new CreditCalculator();
    /** Gói A: audit khi lễ tân đóng buổi (cùng transaction với câu UPDATE). */
    private final AuditLogDao auditDao;
    /** Gói B: ca làm của therapist để gợi ý người đổi được cho buổi. */
    private final TherapistScheduleDao scheduleDao;

    ReceptionSpaServiceImpl(RoomBookingDao roomBookingDao, RetreatPackageDao packageDao, SpaServiceDao spaServiceDao,
            SpaSessionDao spaSessionDao, FolioDao folioDao, SpaAvailabilityService availability,
            SpaBookingEngine engine, SpaSchedulingPolicy policy, SpaTransaction tx, Clock clock) {
        this(roomBookingDao, packageDao, spaServiceDao, spaSessionDao, folioDao, availability, engine, policy, tx,
                clock, null);
    }

    ReceptionSpaServiceImpl(RoomBookingDao roomBookingDao, RetreatPackageDao packageDao, SpaServiceDao spaServiceDao,
            SpaSessionDao spaSessionDao, FolioDao folioDao, SpaAvailabilityService availability,
            SpaBookingEngine engine, SpaSchedulingPolicy policy, SpaTransaction tx, Clock clock,
            AuditLogDao auditDao) {
        this(roomBookingDao, packageDao, spaServiceDao, spaSessionDao, folioDao, availability, engine, policy, tx,
                clock, auditDao, null);
    }

    ReceptionSpaServiceImpl(RoomBookingDao roomBookingDao, RetreatPackageDao packageDao, SpaServiceDao spaServiceDao,
            SpaSessionDao spaSessionDao, FolioDao folioDao, SpaAvailabilityService availability,
            SpaBookingEngine engine, SpaSchedulingPolicy policy, SpaTransaction tx, Clock clock,
            AuditLogDao auditDao, TherapistScheduleDao scheduleDao) {
        this.scheduleDao = scheduleDao;
        this.auditDao = auditDao;
        this.roomBookingDao = roomBookingDao;
        this.packageDao = packageDao;
        this.spaServiceDao = spaServiceDao;
        this.spaSessionDao = spaSessionDao;
        this.folioDao = folioDao;
        this.availability = availability;
        this.engine = engine;
        this.policy = policy;
        this.tx = tx;
        this.clock = clock;
    }

    @Override
    public List<StaySearchResponse> searchStays(String keyword) {
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        if (trimmedKeyword.length() > KEYWORD_MAX) {
            throw new BusinessException("M3-001");
        }
        try {
            // UC15: chỉ tìm phòng đang Checked-In
            List<StaySearchResponse> stays = new ArrayList<>();
            for (StaySearchRow row : roomBookingDao.searchActiveStays(trimmedKeyword)) {
                stays.add(new StaySearchResponse(row.roomBookingId(), row.villaNumber(), row.bookingCode(),
                        row.bookerName(), row.memberCount(), row.checkOutDate()));
            }
            return stays;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public ReceptionStayPageResponse getStayPage(int roomBookingId) {
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            ActiveStay stay = requireStay(roomBookingId);
            List<StayMemberDto> members = new ArrayList<>();
            for (StayMember member : roomBookingDao.findMembers(roomBookingId)) {
                members.add(new StayMemberDto(member.guestProfileId(), member.fullName(), member.booker()));
            }
            // Hạn mức = gói × số khách × số đêm (PackageCredits); gói không có dòng spa → số cố định cũ
            PackageCredits credits = PackageCredits.load(packageDao, stay.packageId(), stay.guestCount(),
                    stay.nights(), stay.coveredGuests());
            int included = credits.total();
            List<SpaInclusion> inclusions = credits.inclusions();
            java.util.Set<Integer> includedAvailable = new java.util.HashSet<>();
            int used = tx.read(correlationId, conn -> {
                int usedTotal = spaSessionDao.countIncludedUsed(conn, roomBookingId);
                for (SpaInclusion inclusion : inclusions) {
                    int usedForService = spaSessionDao.countIncludedUsedByService(conn, roomBookingId,
                            inclusion.spaServiceId());
                    // Q6 + gói C: dịch vụ còn đặt được trong gói → gắn cờ, lễ tân đặt dịch vụ đó VÀO GÓI (không tính phí)
                    // Q14: liệu trình đôi đặt theo cặp → cần còn ít nhất 2 buổi
                    if (credit.remaining(included, usedTotal, inclusion.quantity(), usedForService,
                            SpaCouples.sessionsNeeded(inclusion.category())).includedBookable()) {
                        includedAvailable.add(inclusion.spaServiceId());
                    }
                }
                return usedTotal;
            });
            int remaining = included - used;
            List<PaidServiceDto> services = new ArrayList<>();
            for (SpaService spaService : spaServiceDao.findAllActive()) {
                services.add(SpaMapper.toPaid(spaService, includedAvailable.contains(spaService.getSpaServiceId())));
            }
            // BR-03: StaySessionDto không chứa dữ liệu sức khoẻ — lễ tân chỉ thấy lịch
            List<StaySessionDto> upcoming = new ArrayList<>();
            for (StaySessionRow row : spaSessionDao.findUpcomingByRoomBooking(roomBookingId, now)) {
                upcoming.add(SpaMapper.toStay(row));
            }
            // Gói B: therapist đổi được cho từng buổi sắp tới (trong ca, rảnh) — chỉ gợi ý, kiểm lại dưới khoá khi đổi
            addReassignOptions(upcoming, correlationId);
            boolean isFolioOpen = folioDao.findOpenByRoomBooking(roomBookingId) != null;
            // UC15: người nhận buổi = người đang ở phòng của gói đã chọn (cùng danh sách với phía khách, ADR-M3-007)
            List<StayMemberDto> recipients = new ArrayList<>();
            for (RoomPeople.Person person : RoomPeople.of(roomBookingDao, roomBookingId)) {
                recipients.add(new StayMemberDto(person.key(), person.name(), person.booker()));
            }
            // Gói A: buổi đã bắt đầu (đang diễn ra / quá giờ chưa đóng / đã đóng) — lễ tân đóng hộ khi therapist vắng
            List<StaySessionDto> started = new ArrayList<>();
            for (StaySessionRow row : spaSessionDao.findStartedByRoomBooking(roomBookingId, now)) {
                started.add(SpaMapper.toStarted(row, now));
            }
            return new ReceptionStayPageResponse(roomBookingId, stay.villaNumber(), stay.bookingCode(),
                    stay.checkInDate(), stay.checkOutDate(), members, included, Math.max(0, remaining),
                    services, upcoming, isFolioOpen, stay.lastSpaDay(), recipients, stayChoices(stay), started);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public SpaSessionResponse closeSession(int actorAccountId, int roomBookingId, SessionStatusRequest request) {
        if (request == null || request.sessionId() <= 0 || request.newStatus() == null
                || (request.newStatus() != SpaSessionStatus.COMPLETED
                && request.newStatus() != SpaSessionStatus.NO_SHOW)) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        GuestSessionRow row;
        try {
            row = spaSessionDao.findRowById(request.sessionId());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        // Chỉ buổi của đúng phòng đang xem (tránh đóng nhầm buổi phòng khác qua URL)
        if (row == null || row.roomBookingId() != roomBookingId) {
            throw new BusinessException("M3-003");
        }
        if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(row.sessionStatus())) {
            throw new BusinessException("M3-009");
        }
        if (!SpaDemoConfig.canStaffClose(now, row.startTime(), row.endTime())) {
            throw new BusinessException("M3-021");   // gói A: lễ tân chỉ đóng từ giờ kết thúc
        }
        if (auditDao == null) {
            throw new BusinessException("M3-017");
        }
        LocalDateTime completedAt = request.newStatus() == SpaSessionStatus.COMPLETED ? now : null;
        tx.execute(correlationId, conn -> {
            // Gói A: CAS Scheduled → Completed / No-Show, ghi người đóng = lễ tân
            if (spaSessionDao.closeScheduledByStaff(conn, request.sessionId(), request.newStatus().toDbValue(),
                    completedAt, now, actorAccountId, SpaOutcome.RECEPTION) != 1) {
                throw new BusinessException("M3-009");   // therapist / hệ thống vừa đóng trước
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", request.sessionId());
            payload.put("roomBookingId", roomBookingId);
            payload.put("newStatus", request.newStatus().toDbValue());
            AuditLog log = new AuditLog();
            log.setAccountId(actorAccountId);
            log.setAction("UPDATE");
            log.setEntityAffected("spa_session#" + request.sessionId());
            log.setDetails(SpaAuditJson.of(request.newStatus() == SpaSessionStatus.COMPLETED
                    ? "ReceptionSpaSessionCompleted" : "ReceptionSpaSessionNoShow", correlationId, now, payload));
            auditDao.insert(conn, log);
            return null;
        });
        return toResponse(request.sessionId(), now);
    }

    @Override
    public void reassignTherapist(int actorAccountId, int roomBookingId, int sessionId, int newTherapistAccountId,
            boolean byAdmin) {
        if (roomBookingId <= 0 || sessionId <= 0 || newTherapistAccountId <= 0) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        tx.execute(correlationId, conn -> {
            engine.reassignTherapist(conn, roomBookingId, sessionId, newTherapistAccountId, actorAccountId,
                    byAdmin ? SpaCancelInfo.ADMIN : SpaCancelInfo.RECEPTION, now, correlationId);
            return null;
        });
    }

    /**
     * Gói B: gắn danh sách therapist đổi được vào từng buổi sắp tới — ca làm phủ trọn buổi và không chồng lấn (kể cả
     * khoảng nghỉ Q12). Lỗi đọc chỉ làm danh sách rỗng, không làm hỏng trang.
     */
    private void addReassignOptions(List<StaySessionDto> upcoming, String correlationId) {
        if (scheduleDao == null || upcoming.isEmpty()) {
            return;
        }
        Map<LocalDate, List<TherapistShift>> shiftsByDay = new java.util.HashMap<>();
        int breakMinutes = policy.therapistBreakMinutes();
        try {
            for (StaySessionDto session : upcoming) {
                LocalDate day = session.getStartTime().toLocalDate();
                if (!shiftsByDay.containsKey(day)) {
                    shiftsByDay.put(day, scheduleDao.findAvailableShiftsByDate(day, SpaRoles.THERAPIST_DB));
                }
                List<TherapistChoiceDto> options = new ArrayList<>();
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                for (TherapistShift shift : shiftsByDay.get(day)) {
                    int therapistId = shift.therapistAccountId();
                    boolean covers = !shift.start().isAfter(session.getStartTime())
                            && !shift.end().isBefore(session.getEndTime());
                    if (!covers || therapistId == session.getTherapistAccountId() || !seen.add(therapistId)) {
                        continue;
                    }
                    boolean busy = tx.read(correlationId, conn -> spaSessionDao.existsOverlapForTherapist(conn,
                            therapistId, session.getStartTime().minusMinutes(breakMinutes),
                            session.getEndTime().plusMinutes(breakMinutes), session.getSessionId()));
                    if (!busy) {
                        options.add(new TherapistChoiceDto(therapistId, shift.therapistName()));
                    }
                }
                session.withReassignOptions(options);
            }
        } catch (SQLException | BusinessException e) {
            for (StaySessionDto session : upcoming) {
                session.withReassignOptions(List.of());
            }
        }
    }

    @Override
    public List<OverdueSessionDto> findOverdueSessions() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<OverdueSessionDto> out = new ArrayList<>();
        try {
            for (OverdueSessionRow row : spaSessionDao.findOverdueScheduled(now)) {
                out.add(SpaMapper.toOverdue(row));
            }
        } catch (SQLException e) {
            out.clear();   // danh sách phụ: lỗi đọc không làm hỏng trang tìm phòng
        }
        return out;
    }

    @Override
    public SlotSearchResponse findExtraSlots(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
            LocalDate date, int partnerGuestProfileId) {
        if (roomBookingId <= 0 || recipientGuestProfileId == 0 || spaServiceId <= 0 || date == null) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            ActiveStay stay = requireStay(roomBookingId);
            // UC15: người nhận phải đang ở phòng — tài khoản hoặc khách chỉ có tên trong bản khai (ADR-M3-007)
            if (!RoomPeople.contains(RoomPeople.of(roomBookingDao, roomBookingId), recipientGuestProfileId)) {
                throw new BusinessException("M3-014");
            }
            if (date.isBefore(stay.checkInDate()) || date.isAfter(stay.lastSpaDay())) {
                throw new BusinessException("M3-002");
            }
            SpaService service = spaServiceDao.findActiveById(spaServiceId);
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            // Gói C: không chặn dịch vụ còn trong gói nữa — lễ tân đặt dịch vụ đó vào gói (loại buổi do màn hình chọn
            // theo cờ "còn trong gói" của trang phòng; kiểm lại dưới khoá khi đặt)
            // UC12: tìm cặp therapist + phòng; AF11-1: gợi ý ngày khác khi hết slot
            SlotQuery query = new SlotQuery(spaServiceId, date, recipientGuestProfileId, null, null, now,
                    stay.roomBookingId());
            if (SpaCouples.isCouples(service)) {
                // Q14: liệu trình đôi — tìm giờ cho CẢ CẶP (2 therapist, 1 phòng đôi trống hẳn)
                query = query.forCouple(partnerOf(roomBookingId, recipientGuestProfileId, partnerGuestProfileId),
                        null);
            }
            SlotSearchResponse slotResponse = availability.findAvailableSlots(query);
            if (!slotResponse.isNoSlots()) {
                return slotResponse;
            }
            return new SlotSearchResponse(date, slotResponse.getSlots(), slotResponse.getEntries(),
                    slotResponse.getEmptyReason(), availability.suggestNextDates(query, stay.lastSpaDay()));
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    // [GIẢI THÍCH] Lễ tân đặt buổi: buổi trả phí bắt buộc chọn cách thanh toán (M3-001); người nhận phải ở phòng (M3-014).
    // Giá lấy từ DB trong engine. Trong gói hết hạn mức -> M3-005/006, KHÔNG tự chuyển sang trả phí.
    // [GIẢI THÍCH] NÓI GỌN: giống khách đặt nhưng do lễ tân thao tác: trả phí thì bắt buộc chọn cách thanh toán; người dùng phải ở phòng;
    // giá lấy từ DB. Engine vẫn khoá + kiểm lại toàn bộ; trong gói mà hết hạn mức thì báo lỗi chứ không tự chuyển sang tính phí.
    // Không áp giới hạn 3 buổi/ngày vì đó là luật chống lạm dụng chỉ dành cho khách tự đặt.
    @Override
    public SpaSessionResponse bookExtraSession(int actorAccountId, ExtraSpaBookingRequest request) {
        if (request == null || request.roomBookingId() <= 0 || request.recipientGuestProfileId() == 0
                || request.spaServiceId() <= 0 || request.startTime() == null || request.therapistAccountId() <= 0
                || (!request.isIncluded() && request.paymentMode() == null)) {
            throw new BusinessException("M3-001");   // buổi trả phí phải chọn cách thanh toán
        }
        // Gói C: buổi trong gói không có cách thanh toán / dòng phí
        boolean isIncluded = request.isIncluded();
        BookingCommand.Kind kind = isIncluded ? BookingCommand.Kind.INCLUDED : BookingCommand.Kind.PAID;
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            ActiveStay stay = requireStay(request.roomBookingId());
            // [GIẢI THÍCH] Phòng phải đang Checked-In (requireStay) và người dùng liệu trình phải ở trong phòng đó (M3-014).
            if (!RoomPeople.contains(RoomPeople.of(roomBookingDao, request.roomBookingId()),
                    request.recipientGuestProfileId())) {
                throw new BusinessException("M3-014");   // ADR-M3-007, Q5: chỉ người đang ở phòng
            }
            SpaService service = spaServiceDao.findActiveById(request.spaServiceId());
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            SpaTimeRules.validate(policy, request.startTime(), service.getDurationMinutes(), stay.checkInDate(),
                    stay.lastSpaDay(), now);
            // UC15: giá lấy từ DB trong SpaBookingEngine — lễ tân không nhập giá (ADR-M3-006)
            BookingCommand cmd = new BookingCommand(kind, request.roomBookingId(),
                    // Q25: lễ tân đặt ở màn lễ tân → không gắn người đặt nào trong phòng; chỉ ghi tài khoản lễ tân
                    request.recipientGuestProfileId(), actorAccountId, 0, service, request.startTime(),
                    request.therapistAccountId(), null, isIncluded ? null : request.paymentMode(), null, now,
                    correlationId);
            if (SpaCouples.isCouples(service)) {
                // Q14: liệu trình đôi — đặt CẢ CẶP trong một transaction (giá trả phí là giá cả cặp, chia đôi)
                int partnerId = partnerOf(request.roomBookingId(), request.recipientGuestProfileId(),
                        request.partnerGuestProfileId());
                if (request.partnerTherapistAccountId() <= 0) {
                    throw new BusinessException("M3-001");
                }
                BookingCommand partnerCmd = new BookingCommand(kind, request.roomBookingId(), partnerId,
                        actorAccountId, 0, service, request.startTime(), request.partnerTherapistAccountId(), null,
                        isIncluded ? null : request.paymentMode(), null, now, correlationId);
                int firstId = tx.execute(correlationId,
                        conn -> engine.insertPair(conn, engine.lockAndValidatePair(conn, cmd, partnerCmd))[0]);
                return toResponse(firstId, now);
            }
            int sessionId = tx.execute(correlationId, conn -> {
                // BR-01: khoá therapist + phòng + hạn mức phòng, kiểm tra chồng lấn dưới khoá. Trong gói: hạn mức vừa
                // hết → M3-005 / M3-006 (KHÔNG tự chuyển sang tính phí); trả phí cho dịch vụ còn trong gói → M3-018
                LockedSlot slot = engine.lockAndValidate(conn, cmd);
                int newSessionId = engine.insertSession(conn, slot, cmd);
                if (!isIncluded) {
                    // [GIẢI THÍCH] Khác luồng khách: lễ tân KHÔNG gọi requireGuestDailySessionLimit (không giới hạn 3 buổi / ngày).
                    engine.postCharge(conn, newSessionId, cmd);   // BR-07: ghi phí vào folio của room_booking
                }
                return newSessionId;
            });
            return toResponse(sessionId, now);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public SpaSessionResponse cancelSession(int actorAccountId, ReceptionCancelRequest request) {
        if (request == null || request.sessionId() <= 0) {
            throw new BusinessException("M3-001");
        }
        // UC15 / L21: lễ tân huỷ buổi BẮT BUỘC kèm lý do
        String reason = request.reason() == null ? "" : request.reason().trim();
        if (reason.isEmpty() || reason.length() > policy.cancelReasonMaxLength()) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        // Gói B: mã lý do chọn từ danh sách cố định (thiếu → OTHER); Admin thao tác ở màn lễ tân ghi vai trò ADMIN
        String code = request.reasonCode() == null || request.reasonCode().isBlank() ? SpaCancelInfo.OTHER
                : request.reasonCode().trim();
        if (!SpaCancelInfo.STAFF_CODES.contains(code)) {
            throw new BusinessException("M3-001");
        }
        CancelCommand.Canceller by = request.byAdmin() ? CancelCommand.Canceller.ADMIN
                : CancelCommand.Canceller.RECEPTIONIST;
        CancelCommand cmd = new CancelCommand(request.sessionId(), by, null, actorAccountId, code, reason, null, now,
                correlationId);
        tx.execute(correlationId, conn -> engine.cancel(conn, cmd));
        return toResponse(request.sessionId(), now);
    }

    // ----------------------------------------------------------------- helpers

    /**
     * Q14: người thứ hai của cặp liệu trình đôi — khác người nhận và đang ở cùng phòng.
     *
     * @throws BusinessException M3-026 (phòng một người / chưa chọn / trùng người nhận), M3-014 (không ở phòng)
     */
    private int partnerOf(int roomBookingId, int recipientKey, int partnerKey) throws SQLException {
        List<RoomPeople.Person> people = RoomPeople.of(roomBookingDao, roomBookingId);
        if (people.size() < SpaCouples.PARTY_SIZE || partnerKey == 0 || partnerKey == recipientKey) {
            throw new BusinessException("M3-026");
        }
        if (!RoomPeople.contains(people, partnerKey)) {
            throw new BusinessException("M3-014");
        }
        return partnerKey;
    }

    /**
     * UC15: các kỳ lưu trú Checked-In cùng người đặt với phòng đang xem (ô "Gói lưu trú"); luôn có phòng đang xem.
     * Lỗi đọc danh sách này không làm hỏng trang — chỉ còn phòng hiện tại.
     */
    private List<StayChoiceDto> stayChoices(ActiveStay current) {
        List<StayChoiceDto> choices = new ArrayList<>();
        try {
            for (ActiveStay other : roomBookingDao.findActiveStaysForGuest(current.bookerGuestProfileId())) {
                if (other.bookerGuestProfileId() == current.bookerGuestProfileId()
                        || other.roomBookingId() == current.roomBookingId()) {
                    choices.add(new StayChoiceDto(other.roomBookingId(), packageDao.findPackageName(other.packageId()),
                            other.bookingCode(), other.villaNumber()));
                }
            }
        } catch (SQLException e) {
            choices.clear();
        }
        boolean hasCurrent = false;
        for (StayChoiceDto choice : choices) {
            hasCurrent |= choice.getRoomBookingId() == current.roomBookingId();
        }
        if (!hasCurrent) {
            String packageName;
            try {
                packageName = packageDao.findPackageName(current.packageId());
            } catch (SQLException e) {
                packageName = null;
            }
            choices.add(0, new StayChoiceDto(current.roomBookingId(), packageName, current.bookingCode(),
                    current.villaNumber()));
        }
        return choices;
    }

    private ActiveStay requireStay(int roomBookingId) throws SQLException {
        ActiveStay stay = roomBookingId <= 0 ? null : roomBookingDao.findActiveStayById(roomBookingId);
        if (stay == null) {
            throw new BusinessException("M3-002");
        }
        return stay;
    }

    /** UC15: đọc lại buổi để trả về màn hình lễ tân (gọi sau khi đã kiểm tra quyền và phạm vi phòng). */
    private SpaSessionResponse toResponse(int sessionId, LocalDateTime now) {
        try {
            GuestSessionRow row = spaSessionDao.findRowById(sessionId);
            if (row == null) {
                throw new BusinessException("M3-003");
            }
            return SpaMapper.toResponse(row, policy, now);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }
}
