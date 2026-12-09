package com.grandhaven.service.impl;

import com.grandhaven.constant.HealthInfoStatus;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dto.request.OutcomeCorrectionRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.request.StaffCancelRequest;
import com.grandhaven.dto.response.PhysicalNoteDto;
import com.grandhaven.dto.response.SessionDetailResponse;
import com.grandhaven.dto.response.SpaCancelInfo;
import com.grandhaven.dto.response.SpaOutcome;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.dto.response.TherapistSessionRow;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.service.TherapistSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCrypto;
import com.grandhaven.spa.support.dao.AuditLogDao;
import com.grandhaven.spa.support.dao.HealthProfileDao;
import com.grandhaven.util.SpaDemoConfig;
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
 * TherapistSessionServiceImpl — UC13 (lịch trong ngày, Session Details) và UC14 (Completed / No-Show).
 *
 * <p>BR-03 tầng 2: kiểm tra "phiên của therapist, hôm nay" TRƯỚC khi chạm {@code health_profile}; tầng 3 là câu
 * Q-HEALTH. Đọc hồ sơ và ghi audit READ trên CÙNG connection, rồi mới commit (ADR-001 quy tắc 9). Audit chỉ có
 * {@code sessionId} và số bản ghi — không có tên bệnh.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13 (EF13-1), UC14
 * <p>BR:      BR-03, Data BR #2, #3, #4, #5, #9
 * <p>Actor:   Spa Therapist
 *
 * <p>ADR: ADR-M3-003, ADR-M3-005
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → TherapistScheduleServlet / SessionDetailServlet / MarkSessionStatusServlet
 *       → [TherapistSessionServiceImpl] → SpaSessionDao / HealthProfileDao / AuditLogDao
 *       → DB (spa_session, health_profile, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class TherapistSessionServiceImpl implements TherapistSessionService {

    private final SpaSessionDao spaSessionDao;
    private final HealthProfileDao healthDao;
    private final AuditLogDao auditDao;
    private final SpaTransaction tx;
    private final Clock clock;
    /** Gói A: Admin chuyển buổi đã đóng thành huỷ (khoá + dòng phí âm) đi qua cùng engine với mọi thao tác ghi. */
    private final SpaBookingEngine engine;
    private final int correctionReasonMaxLength;

    TherapistSessionServiceImpl(SpaSessionDao spaSessionDao, HealthProfileDao healthDao, AuditLogDao auditDao,
            SpaTransaction tx, Clock clock) {
        this(spaSessionDao, healthDao, auditDao, tx, clock, null, 500);
    }

    TherapistSessionServiceImpl(SpaSessionDao spaSessionDao, HealthProfileDao healthDao, AuditLogDao auditDao,
            SpaTransaction tx, Clock clock, SpaBookingEngine engine, int correctionReasonMaxLength) {
        this.spaSessionDao = spaSessionDao;
        this.healthDao = healthDao;
        this.auditDao = auditDao;
        this.tx = tx;
        this.clock = clock;
        this.engine = engine;
        this.correctionReasonMaxLength = correctionReasonMaxLength;
    }

    @Override
    public List<TherapistSessionResponse> getDailySchedule(int therapistAccountId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate day = date == null ? now.toLocalDate() : date;
        try {
            // BR-03: chỉ lấy lịch của chính therapist đang đăng nhập (lọc trong SQL)
            List<TherapistSessionResponse> sessions = new ArrayList<>();
            for (TherapistSessionRow row : spaSessionDao.findDailyForTherapist(therapistAccountId, day)) {
                sessions.add(SpaMapper.toTherapist(row, now));
            }
            return sessions;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public List<TherapistSessionResponse> getDailyScheduleForAdmin(int adminAccountId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate day = date == null ? now.toLocalDate() : date;
        return tx.execute(UUID.randomUUID().toString(), conn -> {
            // BR-03: Verify administrative identity before returning all therapists' schedules.
            spaSessionDao.requireAdminAccess(conn, adminAccountId);
            List<TherapistSessionResponse> sessions = new ArrayList<>();
            for (TherapistSessionRow row : spaSessionDao.findDailyForAdmin(day)) {
                sessions.add(SpaMapper.toTherapist(row, now));
            }
            return sessions;
        });
    }

    @Override
    public SessionDetailResponse getSessionDetail(int therapistAccountId, int sessionId) {
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        TherapistSessionRow row;
        try {
            row = spaSessionDao.findByIdAndTherapist(sessionId, therapistAccountId);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        // BR-03: tầng 2 — chỉ phiên của chính therapist; chặn TRƯỚC khi chạm hồ sơ, không tiết lộ phiên có tồn tại.
        // Không còn giới hạn "chỉ hôm nay": therapist xem được đầy đủ thông tin (kể cả sức khỏe) của mọi buổi được phân công.
        if (row == null) {
            throw new BusinessException("M3-003");
        }
        LocalDate day = row.sessionDate();
        return tx.execute(correlationId, conn -> {
            // BR-03: chỉ đọc PHYSICAL_CONDITION đã đồng ý của người nhận buổi này (Q-HEALTH lọc trong SQL theo ngày của buổi)
            List<HealthProfile> records = healthDao.findPhysicalForTherapist(conn, sessionId, therapistAccountId,
                    day);
            int unconsented = healthDao.countUnconsentedPhysicalForTherapist(conn, sessionId, therapistAccountId,
                    day);
            List<PhysicalNoteDto> notes = new ArrayList<>();
            for (HealthProfile healthProfile : records) {
                notes.add(new PhysicalNoteDto(healthProfile.getConditionName(), healthProfile.getSeverity(),
                        decryptOrNull(healthProfile.getNotesEncrypted())));
            }
            // UC13 / EF13-1: phân biệt có hồ sơ / chưa đồng ý / chưa khai báo
            HealthInfoStatus status = !records.isEmpty() ? HealthInfoStatus.PROVIDED
                    : (unconsented > 0 ? HealthInfoStatus.NOT_CONSENTED : HealthInfoStatus.NONE);
            String guestNote = decryptOrNull(row.notes());

            // Data BR #9: audit READ ghi trên CÙNG connection trước khi commit — không ghi tên bệnh
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", sessionId);
            payload.put("records", records.size());
            payload.put("healthStatus", status.name());
            AuditLog log = new AuditLog();
            log.setAccountId(therapistAccountId);
            log.setAction("READ");
            log.setEntityAffected("health_profile");
            log.setDetails(SpaAuditJson.of("TherapistHealthDataAccessed", correlationId, now, payload));
            auditDao.insert(conn, log);
            return new SessionDetailResponse(SpaMapper.toTherapist(row, now), status, notes, guestNote);
        });
    }

    @Override
    public SessionDetailResponse getSessionDetailForAdmin(int adminAccountId, int sessionId) {
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        TherapistSessionRow row;
        try {
            row = spaSessionDao.findByIdForAdmin(sessionId);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        if (row == null) {
            throw new BusinessException("M3-003");
        }
        LocalDate day = row.sessionDate();
        return tx.execute(correlationId, conn -> {
            // BR-03: Recheck Admin in SQL; read only consented physical records.
            spaSessionDao.requireAdminAccess(conn, adminAccountId);
            List<HealthProfile> records = healthDao.findPhysicalForAdmin(conn, sessionId, day);
            int unconsented = healthDao.countUnconsentedPhysicalForAdmin(conn, sessionId, day);
            List<PhysicalNoteDto> notes = new ArrayList<>();
            for (HealthProfile healthProfile : records) {
                notes.add(new PhysicalNoteDto(healthProfile.getConditionName(), healthProfile.getSeverity(),
                        decryptOrNull(healthProfile.getNotesEncrypted())));
            }
            HealthInfoStatus status = !records.isEmpty() ? HealthInfoStatus.PROVIDED
                    : (unconsented > 0 ? HealthInfoStatus.NOT_CONSENTED : HealthInfoStatus.NONE);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", sessionId);
            payload.put("access", "adminTherapistWorkspace");
            payload.put("records", records.size());
            AuditLog log = new AuditLog();
            log.setAccountId(adminAccountId);
            log.setAction("READ");
            log.setEntityAffected("spa_session#" + sessionId);
            log.setDetails(SpaAuditJson.of("AdminSpaSessionAccessed", correlationId, now, payload));
            auditDao.insert(conn, log);
            return new SessionDetailResponse(SpaMapper.toTherapist(row, now), status, notes,
                    decryptOrNull(row.notes()));
        });
    }

    // [GIẢI THÍCH] Therapist đóng buổi: chỉ buổi của mình (M3-003); từ giờ bắt đầu (M3-009); Completed phải quá 50% thời lượng (M3-023).
    // UPDATE có điều kiện session_status = Scheduled: ai đóng trước thì người sau cập nhật 0 dòng -> M3-009.
    // [GIẢI THÍCH] NÓI GỌN: kiểm 3 điều rồi mới ghi: (1) đúng buổi của therapist này, (2) đã tới giờ bắt đầu, (3) nếu Completed thì đã quá
    // 50% thời lượng. Ghi bằng UPDATE có điều kiện "còn Scheduled" + audit trong cùng transaction: hai người bấm cùng lúc thì
    // chỉ một người thành công, người kia nhận M3-009.
    @Override
    public TherapistSessionResponse markSessionStatus(int therapistAccountId, SessionStatusRequest request) {
        if (request == null || request.newStatus() == null
                || (request.newStatus() != SpaSessionStatus.COMPLETED
                && request.newStatus() != SpaSessionStatus.NO_SHOW)) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        TherapistSessionRow row;
        try {
            // BR-03: tầng 2 — chỉ phiên mà mình là therapist
            // [GIẢI THÍCH] SQL có điều kiện therapist_account_id = người đang đăng nhập -> buổi của therapist khác trả null -> M3-003.
            row = spaSessionDao.findByIdAndTherapist(request.sessionId(), therapistAccountId);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        if (row == null) {
            throw new BusinessException("M3-003");
        }
        if (!SpaDemoConfig.canRecordOutcome(now, row.startTime())) {
            throw new BusinessException("M3-009");   // UC14: điều kiện trước — chỉ từ giờ bắt đầu
        }
        if (request.newStatus() == SpaSessionStatus.COMPLETED
                && !SpaDemoConfig.canComplete(now, row.startTime(), row.endTime())) {
            throw new BusinessException("M3-023");   // Q30: "Hoàn thành" chỉ khi buổi đã qua 50% thời lượng
        }
        LocalDateTime completedAt = request.newStatus() == SpaSessionStatus.COMPLETED ? now : null;
        tx.execute(correlationId, conn -> {
            // UC14: CAS Scheduled → Completed / No-Show; gói A: ghi người đóng = therapist
            // [GIẢI THÍCH] CAS (compare-and-set): UPDATE ... WHERE session_status = Scheduled. Hai người bấm cùng lúc thì người sau
            // cập nhật 0 dòng -> M3-009, không ai ghi đè kết quả của ai.
            int updatedRows = spaSessionDao.updateStatusByTherapist(conn, request.sessionId(), therapistAccountId,
                    request.newStatus().toDbValue(), completedAt, now);
            if (updatedRows != 1) {
                throw new BusinessException("M3-009");   // CAS: đã chuyển trước
            }
            // Data BR #9: audit cùng transaction
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", request.sessionId());
            payload.put("newStatus", request.newStatus().toDbValue());
            // Q30: ghi sớm = dùng ngoại lệ demo (Completed: chưa quá 50% thời lượng; No-Show: chưa tới giờ bắt đầu)
            payload.put("demoEarlyOutcome", request.newStatus() == SpaSessionStatus.COMPLETED
                    ? !SpaDemoConfig.isHalfElapsed(now, row.startTime(), row.endTime())
                    : now.isBefore(row.startTime()));
            AuditLog log = new AuditLog();
            log.setAccountId(therapistAccountId);
            log.setAction("UPDATE");
            log.setEntityAffected("spa_session#" + request.sessionId());
            log.setDetails(SpaAuditJson.of(request.newStatus() == SpaSessionStatus.COMPLETED
                    ? "SpaSessionCompleted" : "SpaSessionNoShow", correlationId, now, payload));
            // [GIẢI THÍCH] Ghi audit_log trong CÙNG transaction: UPDATE lỗi thì audit cũng rollback, không có nhật ký "ma".
            auditDao.insert(conn, log);
            return null;
        });
        return SpaMapper.toTherapist(row.withOutcome(request.newStatus().toDbValue(),
                SpaOutcome.of(SpaOutcome.THERAPIST, row.therapistName(), now, null)), now);
    }

    @Override
    public TherapistSessionResponse markSessionStatusForAdmin(int adminAccountId, SessionStatusRequest request) {
        if (request == null || request.newStatus() == null
                || (request.newStatus() != SpaSessionStatus.COMPLETED
                && request.newStatus() != SpaSessionStatus.NO_SHOW)) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        TherapistSessionRow row;
        try {
            row = spaSessionDao.findByIdForAdmin(request.sessionId());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        if (row == null) {
            throw new BusinessException("M3-003");
        }
        if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(row.sessionStatus())) {
            throw new BusinessException("M3-009");   // đã đóng — dùng hiệu chỉnh kết quả
        }
        if (!SpaDemoConfig.canStaffClose(now, row.startTime(), row.endTime())) {
            throw new BusinessException("M3-021");   // gói A: Admin chỉ đóng từ giờ kết thúc
        }
        LocalDateTime completedAt = request.newStatus() == SpaSessionStatus.COMPLETED ? now : null;
        tx.execute(correlationId, conn -> {
            // BR-03: kiểm tra lại quyền Admin thật trước khi đổi buổi của therapist khác
            spaSessionDao.requireAdminAccess(conn, adminAccountId);
            // UC14 / gói A: CAS Scheduled → Completed / No-Show do Admin; ghi người đóng = ADMIN
            int updatedRows = spaSessionDao.closeScheduledByStaff(conn, request.sessionId(),
                    request.newStatus().toDbValue(), completedAt, now, adminAccountId, SpaOutcome.ADMIN);
            if (updatedRows != 1) {
                throw new BusinessException("M3-009");
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", request.sessionId());
            payload.put("newStatus", request.newStatus().toDbValue());
            payload.put("demoEarlyOutcome", now.isBefore(row.startTime()));
            payload.put("access", "adminTherapistWorkspace");
            AuditLog log = new AuditLog();
            log.setAccountId(adminAccountId);
            log.setAction("UPDATE");
            log.setEntityAffected("spa_session#" + request.sessionId());
            log.setDetails(SpaAuditJson.of(request.newStatus() == SpaSessionStatus.COMPLETED
                    ? "AdminSpaSessionCompleted" : "AdminSpaSessionNoShow", correlationId, now, payload));
            auditDao.insert(conn, log);
            return null;
        });
        return SpaMapper.toTherapist(row.withOutcome(request.newStatus().toDbValue(),
                SpaOutcome.of(SpaOutcome.ADMIN, null, now, null)), now);
    }

    @Override
    public TherapistSessionResponse correctOutcomeForAdmin(int adminAccountId, OutcomeCorrectionRequest request) {
        if (request == null || request.newStatus() == null) {
            throw new BusinessException("M3-001");
        }
        // Gói A: lý do bắt buộc (Admin nhập — hướng dẫn trên màn hình: không ghi dữ liệu sức khoẻ)
        String reason = request.reason() == null ? "" : request.reason().trim();
        if (reason.isEmpty() || reason.length() > correctionReasonMaxLength) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        TherapistSessionRow row;
        try {
            row = spaSessionDao.findByIdForAdmin(request.sessionId());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        if (row == null) {
            throw new BusinessException("M3-003");
        }
        SpaSessionStatus from = SpaSessionStatus.fromDbValue(row.sessionStatus());
        if (!from.canCorrectTo(request.newStatus())) {
            // Buổi chưa đóng (Scheduled) / đã huỷ, hoặc trạng thái đích trùng trạng thái hiện tại
            throw new BusinessException(from == SpaSessionStatus.COMPLETED || from == SpaSessionStatus.NO_SHOW
                    ? "M3-001" : "M3-009");
        }
        if (request.newStatus() == SpaSessionStatus.CANCELLED) {
            if (engine == null) {
                throw new BusinessException("M3-017");
            }
            // Khoá room_booking → spa_session → CAS → dòng phí âm (buổi trả phí) + audit, trong MỘT transaction
            tx.execute(correlationId, conn -> {
                // BR-03: kiểm tra lại quyền Admin trong SQL trước khi huỷ buổi đã đóng
                spaSessionDao.requireAdminAccess(conn, adminAccountId);
                return engine.cancelClosedSession(conn, request.sessionId(), adminAccountId, reason, now,
                        correlationId);
            });
            return SpaMapper.toTherapist(row.withOutcome(SpaSessionStatus.CANCELLED.toDbValue(), SpaOutcome.none()),
                    now);
        }
        // Completed ↔ No-Show: không đổi phí / credit (L6 — No-Show vẫn tính là đã dùng, buổi trả phí giữ dòng phí)
        LocalDateTime completedAt = request.newStatus() == SpaSessionStatus.COMPLETED ? now : null;
        tx.execute(correlationId, conn -> {
            // BR-03: kiểm tra lại quyền Admin trong SQL trước khi hiệu chỉnh kết quả
            spaSessionDao.requireAdminAccess(conn, adminAccountId);
            int updatedRows = spaSessionDao.correctClosedOutcome(conn, request.sessionId(), from.toDbValue(),
                    request.newStatus().toDbValue(), completedAt, now, adminAccountId, reason);
            if (updatedRows != 1) {
                throw new BusinessException("M3-009");   // CAS: đã đổi trước
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sessionId", request.sessionId());
            payload.put("fromStatus", from.toDbValue());
            payload.put("toStatus", request.newStatus().toDbValue());
            payload.put("reason", reason);
            AuditLog log = new AuditLog();
            log.setAccountId(adminAccountId);
            log.setAction("UPDATE");
            log.setEntityAffected("spa_session#" + request.sessionId());
            log.setDetails(SpaAuditJson.of("AdminSpaOutcomeCorrected", correlationId, now, payload));
            auditDao.insert(conn, log);
            return null;
        });
        return SpaMapper.toTherapist(row.withOutcome(request.newStatus().toDbValue(),
                SpaOutcome.of(SpaOutcome.ADMIN, null, now, reason)), now);
    }

    @Override
    public void cancelByTherapist(int therapistAccountId, StaffCancelRequest request) {
        if (request == null || request.sessionId() <= 0 || request.reasonCode() == null
                || !SpaCancelInfo.THERAPIST_CODES.contains(request.reasonCode())) {
            throw new BusinessException("M3-001");
        }
        String note = request.note() == null ? "" : request.note().trim();
        if (note.length() > correctionReasonMaxLength) {
            throw new BusinessException("M3-001");
        }
        // BR-03: ghi chú riêng của therapist có thể chứa thông tin sức khoẻ → MÃ HOÁ như notes, chỉ therapist / Admin xem
        String noteEncrypted = note.isEmpty() ? null : SpaCrypto.encrypt(note);
        cancel(new CancelCommand(request.sessionId(), CancelCommand.Canceller.THERAPIST, null, therapistAccountId,
                request.reasonCode(), null, noteEncrypted, LocalDateTime.now(clock), UUID.randomUUID().toString()),
                false);
    }

    @Override
    public void cancelForAdmin(int adminAccountId, StaffCancelRequest request) {
        if (request == null || request.sessionId() <= 0 || request.reasonCode() == null
                || !SpaCancelInfo.STAFF_CODES.contains(request.reasonCode())) {
            throw new BusinessException("M3-001");
        }
        String reason = request.note() == null ? "" : request.note().trim();
        if (reason.isEmpty() || reason.length() > correctionReasonMaxLength) {
            throw new BusinessException("M3-001");
        }
        try {
            // Buổi phải hiện trong workspace Admin (Scheduled / Completed / No-Show); buổi đã huỷ → M3-003
            if (spaSessionDao.findByIdForAdmin(request.sessionId()) == null) {
                throw new BusinessException("M3-003");
            }
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
        cancel(new CancelCommand(request.sessionId(), CancelCommand.Canceller.ADMIN, null, adminAccountId,
                request.reasonCode(), reason, null, LocalDateTime.now(clock), UUID.randomUUID().toString()),
                true);
    }

    /**
     * Huỷ qua engine (khoá room_booking → spa_session → folio, dòng phí âm, audit) trong MỘT transaction.
     * {@code recheckAdmin}: Admin huỷ → kiểm tra lại quyền Admin trong SQL ngay đầu transaction (BR-03).
     */
    private void cancel(CancelCommand cmd, boolean recheckAdmin) {
        if (engine == null) {
            throw new BusinessException("M3-017");
        }
        tx.execute(cmd.correlationId(), conn -> {
            if (recheckAdmin) {
                spaSessionDao.requireAdminAccess(conn, cmd.actorAccountId());
            }
            return engine.cancel(conn, cmd);
        });
    }

    @Override
    public List<TherapistSessionResponse> findUpcomingForTherapist(int therapistAccountId) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<TherapistSessionResponse> out = new ArrayList<>();
        try {
            for (TherapistSessionRow row : spaSessionDao.findUpcomingForTherapist(therapistAccountId, now)) {
                out.add(SpaMapper.toTherapist(row, now));
            }
        } catch (SQLException e) {
            out.clear();
        }
        return out;
    }

    /** L24: {@code NULL} hoặc {@code ''} → không có ghi chú, không gọi decrypt. */
    private static String decryptOrNull(String cipher) {
        if (cipher == null || cipher.isEmpty()) {
            return null;
        }
        // [GIẢI THÍCH] Sửa lỗi M3-017 ở trang chi tiết buổi: dữ liệu mẫu trong resort.sql lưu ghi chú sức khoẻ dạng giả
        // 'ENC_NOTES_...' (không phải bản mã thật) nên giải mã ném lỗi và cả trang báo lỗi hệ thống. Giờ một ghi chú
        // không giải mã được chỉ bị ẨN (trả null): therapist vẫn thấy tên bệnh + mức độ, phần còn lại của trang chạy bình
        // thường. Không bao giờ hiện bản mã hay đoán nội dung; chỉ ghi cảnh báo vào log, không ghi dữ liệu khách.
        try {
            return SpaCrypto.decrypt(cipher);
        } catch (com.grandhaven.spa.support.SpaCryptoException e) {
            java.util.logging.Logger.getLogger(TherapistSessionServiceImpl.class.getName())
                    .warning("M3: a stored note could not be decrypted and is hidden");
            return null;
        }
    }
}
