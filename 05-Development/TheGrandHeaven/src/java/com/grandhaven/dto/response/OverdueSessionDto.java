package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import java.time.LocalDateTime;

/**
 * OverdueSessionDto — dòng "buổi quá giờ chưa đóng" trên trang tìm phòng của lễ tân (gói A). Không có tự đóng: buổi
 * chưa đóng chặn check-out của phòng (BR-02) nên lễ tân xác nhận với trị liệu viên rồi mở phòng để đóng.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14, UC15
 * <p>BR:      BR-02 (buổi chưa đóng chặn check-out), BR-03 (không có dữ liệu sức khoẻ)
 * <p>Actor:   Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ReceptionSpaServiceImpl.findOverdueSessions() → SpaMapper.toOverdue() → [OverdueSessionDto] → reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class OverdueSessionDto {

    private final int sessionId;
    private final int roomBookingId;
    private final String villaNumber;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String guestName;
    private final String therapistName;
    private final String serviceName;

    public OverdueSessionDto(int sessionId, int roomBookingId, String villaNumber, LocalDateTime startTime,
            LocalDateTime endTime, String guestName, String therapistName, String serviceName) {
        this.sessionId = sessionId;
        this.roomBookingId = roomBookingId;
        this.villaNumber = villaNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.guestName = guestName;
        this.therapistName = therapistName;
        this.serviceName = serviceName;
    }

    public int getSessionId() { return sessionId; }
    public int getRoomBookingId() { return roomBookingId; }
    public String getVillaNumber() { return villaNumber; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getGuestName() { return guestName; }
    public String getTherapistName() { return therapistName; }
    public String getServiceName() { return serviceName; }

    /** Ngày của buổi, nhãn ngắn. */
    public String getDateLabel() { return SpaFormat.date(startTime.toLocalDate()); }
    /** Khoảng giờ, vd "10:00 – 11:00". */
    public String getRangeLabel() { return SpaFormat.range(startTime, endTime); }
    /** Giờ kết thúc (quá giờ từ lúc này), vd "11:00". */
    public String getEndLabel() { return SpaFormat.time(endTime); }
}
