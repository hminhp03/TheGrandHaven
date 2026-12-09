package com.grandhaven.dto.response;

/**
 * PhysicalNoteDto — một ghi nhận thể chất ĐÃ ĐỒNG Ý của người nhận (chỉ {@code PHYSICAL_CONDITION} — BR-03).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13
 * <p>BR:      BR-03, Data BR #5 (ghi chú đã giải mã trước khi đưa vào DTO)
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   TherapistSessionServiceImpl.getSessionDetail() → [PhysicalNoteDto] → SessionDetailResponse → session-detail.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class PhysicalNoteDto {

    private final String conditionName;
    private final String severity;
    private final String note;

    public PhysicalNoteDto(String conditionName, String severity, String note) {
        this.conditionName = conditionName;
        this.severity = severity;
        this.note = note;
    }

    public String getConditionName() { return conditionName; }
    public String getSeverity() { return severity; }
    public String getNote() { return note; }
    /** Khoá CSS theo mức độ (chữ thường); {@code null} → "". */
    public String getSeverityKey() { return severity == null ? "" : severity.toLowerCase(); }
}
