package com.grandhaven.dto.response;

/**
 * TherapistChoiceDto — một therapist lễ tân / Admin chọn được để đổi người cho buổi (gói B): đang trong ca phủ trọn
 * buổi và rảnh (kể cả khoảng nghỉ giữa hai buổi — Q12). Chỉ tên, không có dữ liệu khác.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-01
 * <p>Actor:   Receptionist, Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ReceptionSpaServiceImpl.getStayPage() → [TherapistChoiceDto] → StaySessionDto.reassignOptions → reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class TherapistChoiceDto {

    private final int accountId;
    private final String name;

    public TherapistChoiceDto(int accountId, String name) {
        this.accountId = accountId;
        this.name = name;
    }

    public int getAccountId() { return accountId; }
    public String getName() { return name; }
}
