package com.grandhaven.dto.response;

import java.time.LocalDateTime;

/**
 * OverdueSessionRow — một buổi {@code Scheduled} đã qua giờ kết thúc mà chưa ai đóng (Q-OVERDUE, gói A).
 *
 * <p>Dùng cho danh sách "buổi quá giờ chưa đóng" của lễ tân (nhắc đóng — buổi chưa đóng chặn check-out). Không có ghi
 * chú / dữ liệu sức khoẻ (BR-03).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14, UC15
 * <p>BR:      BR-02, BR-03
 * <p>Actor:   Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session) → SpaSessionDaoImpl.findOverdueScheduled() → [OverdueSessionRow]
 *     → ReceptionSpaServiceImpl → SpaMapper.toOverdue()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record OverdueSessionRow(int sessionId, int roomBookingId, String villaNumber, LocalDateTime startTime,
        LocalDateTime endTime, String guestName, String therapistName, String serviceName) {
}
