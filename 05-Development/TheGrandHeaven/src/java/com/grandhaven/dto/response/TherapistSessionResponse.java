package com.grandhaven.dto.response;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.util.SpaDemoConfig;
import com.grandhaven.util.SpaFormat;
import java.time.LocalDateTime;

/**
 * TherapistSessionResponse — một buổi trên lịch của therapist (UC13 bước 1). Không có dữ liệu sức khoẻ, không có giá.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13, UC14
 * <p>BR:      BR-03 (chỉ buổi của chính therapist)
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   TherapistSessionServiceImpl.getDailySchedule() → SpaMapper.toTherapist() → [TherapistSessionResponse]
 *     → therapist-schedule.jsp / session-detail.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class TherapistSessionResponse {

    private final int sessionId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String guestName;
    private final String therapistName;
    private final String serviceName;
    private final String roomName;
    private final String villaNumber;
    private final String status;
    private final boolean canMarkStatus;
    private final SpaBookedBy bookedBy;
    /** Lễ tân / Admin đóng được buổi này chưa (buổi Scheduled đã qua giờ kết thúc — gói A). */
    private final boolean canStaffClose;
    private final SpaOutcome outcome;
    /** Gói B: therapist (buổi của mình) / Admin huỷ được — buổi Scheduled chưa qua giờ kết thúc. */
    private final boolean canCancel;
    /** Q30: therapist bấm "Hoàn thành" được (đã qua 50% thời lượng); "Khách không đến" chỉ cần canMarkStatus. */
    private final boolean canComplete;

    public TherapistSessionResponse(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String guestName,
            String therapistName, String serviceName, String roomName, String villaNumber, String status, boolean canMarkStatus) {
        this(sessionId, startTime, endTime, guestName, therapistName, serviceName, roomName, villaNumber, status,
                canMarkStatus, SpaBookedBy.unknown());
    }

    /** Kèm người đặt lịch (Q25) — chỉ tên và vai trò, không có dữ liệu sức khoẻ (BR-03). */
    public TherapistSessionResponse(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String guestName,
            String therapistName, String serviceName, String roomName, String villaNumber, String status,
            boolean canMarkStatus, SpaBookedBy bookedBy) {
        this(sessionId, startTime, endTime, guestName, therapistName, serviceName, roomName, villaNumber, status,
                canMarkStatus, bookedBy, false, SpaOutcome.none());
    }

    /** Kèm quyền đóng của lễ tân / Admin và người đã đóng buổi (gói A). */
    public TherapistSessionResponse(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String guestName,
            String therapistName, String serviceName, String roomName, String villaNumber, String status,
            boolean canMarkStatus, SpaBookedBy bookedBy, boolean canStaffClose, SpaOutcome outcome) {
        this(sessionId, startTime, endTime, guestName, therapistName, serviceName, roomName, villaNumber, status,
                canMarkStatus, bookedBy, canStaffClose, outcome, false);
    }

    /** Kèm quyền huỷ của therapist / Admin (gói B: buổi Scheduled chưa qua giờ kết thúc). */
    public TherapistSessionResponse(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String guestName,
            String therapistName, String serviceName, String roomName, String villaNumber, String status,
            boolean canMarkStatus, SpaBookedBy bookedBy, boolean canStaffClose, SpaOutcome outcome,
            boolean canCancel) {
        this(sessionId, startTime, endTime, guestName, therapistName, serviceName, roomName, villaNumber, status,
                canMarkStatus, bookedBy, canStaffClose, outcome, canCancel, canMarkStatus);
    }

    /** Kèm quyền bấm "Hoàn thành" của therapist (Q30: buổi đã qua 50% thời lượng). */
    public TherapistSessionResponse(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String guestName,
            String therapistName, String serviceName, String roomName, String villaNumber, String status,
            boolean canMarkStatus, SpaBookedBy bookedBy, boolean canStaffClose, SpaOutcome outcome,
            boolean canCancel, boolean canComplete) {
        this.canComplete = canComplete;
        this.canCancel = canCancel;
        this.canStaffClose = canStaffClose;
        this.outcome = outcome == null ? SpaOutcome.none() : outcome;
        this.sessionId = sessionId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.guestName = guestName;
        this.therapistName = therapistName;
        this.serviceName = serviceName;
        this.roomName = roomName;
        this.villaNumber = villaNumber;
        this.status = status;
        this.canMarkStatus = canMarkStatus;
        this.bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
    }

    /** Người đặt lịch (Q25). */
    public SpaBookedBy getBookedBy() { return bookedBy; }

    /** Người đã đóng buổi (gói A). */
    public SpaOutcome getOutcome() { return outcome; }

    /** Q30: therapist bấm "Hoàn thành" được (Scheduled và đã qua 50% thời lượng, hoặc chế độ demo). */
    public boolean isCanComplete() { return canComplete; }

    /** Q30: mốc 50% thời lượng, vd "10:30" — bấm "Hoàn thành" được sau mốc này. */
    public String getCompleteAfterLabel() { return SpaFormat.time(SpaDemoConfig.completeAfter(startTime, endTime)); }

    /** Gói B: huỷ được (Scheduled và chưa qua giờ kết thúc). */
    public boolean isCanCancel() { return canCancel; }

    /** Lễ tân / Admin đóng được (Scheduled và đã qua giờ kết thúc). */
    public boolean isCanStaffClose() { return canStaffClose; }

    /** Buổi đã đóng (Completed / No-Show) — Admin hiệu chỉnh được. */
    public boolean isClosed() {
        return SpaSessionStatus.COMPLETED.toDbValue().equals(status)
                || SpaSessionStatus.NO_SHOW.toDbValue().equals(status);
    }

    public int getSessionId() { return sessionId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getGuestName() { return guestName; }
    public String getTherapistName() { return therapistName; }
    public String getServiceName() { return serviceName; }
    public String getRoomName() { return roomName; }
    public String getVillaNumber() { return villaNumber; }
    public String getStatus() { return status; }
    public boolean isCanMarkStatus() { return canMarkStatus; }

    /** Khoảng giờ, vd "10:00 – 11:00". */
    public String getRangeLabel() { return SpaFormat.range(startTime, endTime); }
    /** Giờ bắt đầu, vd "10:00". */
    public String getStartLabel() { return SpaFormat.time(startTime); }
    /** Giờ kết thúc, vd "11:00" (gói A: lễ tân / Admin đóng từ giờ này). */
    public String getEndLabel() { return SpaFormat.time(endTime); }
    /** Ngày của buổi, nhãn dài theo ngôn ngữ đang chọn. */
    public String getDateLabel() { return SpaFormat.longDate(startTime.toLocalDate()); }
    /** Thời lượng đã định dạng, vd "60 phút". */
    public String getDurationLabel() {
        return SpaFormat.duration((int) java.time.Duration.between(startTime, endTime).toMinutes());
    }
    /** Nhãn trạng thái theo ngôn ngữ đang chọn. */
    public String getStatusLabel() { return SpaSessionStatus.fromDbValue(status).getLabel(); }
    /** Khoá CSS: scheduled / completed / no-show / cancelled. */
    public String getStatusKey() { return status.toLowerCase(); }
    /** Buổi đang ở trạng thái {@code Scheduled}. */
    public boolean isScheduled() { return SpaSessionStatus.SCHEDULED.toDbValue().equals(status); }
}
