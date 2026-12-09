package com.grandhaven.dto.response;

import com.grandhaven.constant.HealthInfoStatus;
import java.util.List;

/**
 * SessionDetailResponse — dữ liệu màn hình Session Details (UC13 bước 2–5).
 *
 * <p>{@code guestRequestNote} = {@code spa_session.notes} đã giải mã.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13 (EF13-1), UC14
 * <p>BR:      BR-03, Data BR #5
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   TherapistSessionServiceImpl.getSessionDetail() → [SessionDetailResponse] → SessionDetailServlet
 *     → session-detail.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SessionDetailResponse {

    private final TherapistSessionResponse session;
    private final HealthInfoStatus healthStatus;
    private final List<PhysicalNoteDto> physicalNotes;
    private final String guestRequestNote;

    public SessionDetailResponse(TherapistSessionResponse session, HealthInfoStatus healthStatus,
            List<PhysicalNoteDto> physicalNotes, String guestRequestNote) {
        this.session = session;
        this.healthStatus = healthStatus;
        this.physicalNotes = List.copyOf(physicalNotes);
        this.guestRequestNote = guestRequestNote;
    }

    public TherapistSessionResponse getSession() { return session; }
    public HealthInfoStatus getHealthStatus() { return healthStatus; }
    public List<PhysicalNoteDto> getPhysicalNotes() { return physicalNotes; }
    public String getGuestRequestNote() { return guestRequestNote; }
}
