package com.grandhaven.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * SpaAuditJson — tạo {@code audit_log.details} dạng JSON (TS §7.3). CẤM đưa {@code condition_name},
 * {@code severity}, {@code notes} vào đây.
 *
 * <p>Layer:   Utility (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03 (không ghi dữ liệu sức khoẻ vào nhật ký)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine / TherapistSessionServiceImpl → [SpaAuditJson] → AuditLogDao.insert() → DB (audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class SpaAuditJson {

    private SpaAuditJson() {
    }

    /**
     * Ghép JSON {@code {event, version, occurredAt, correlationId, payload}} cho một dòng audit.
     *
     * @param event         tên sự kiện (vd {@code SpaSessionScheduled})
     * @param correlationId mã tương quan của request
     * @param occurredAt    thời điểm xảy ra (bỏ phần nano)
     * @param payload       các cặp khoá – giá trị KHÔNG chứa dữ liệu sức khoẻ
     * @return chuỗi JSON
     */
    static String of(String event, String correlationId, LocalDateTime occurredAt, Map<String, ?> payload) {
        // BR-03: payload do nơi gọi dựng, không được chứa dữ liệu sức khoẻ (condition_name, severity, notes)
        StringBuilder sb = new StringBuilder(160);
        sb.append("{\"event\":").append(quote(event))
                .append(",\"version\":\"2.0\"")
                .append(",\"occurredAt\":").append(quote(occurredAt.withNano(0).toString()))
                .append(",\"correlationId\":").append(quote(correlationId))
                .append(",\"payload\":{");
        boolean isFirst = true;
        for (Map.Entry<String, ?> entry : payload.entrySet()) {
            if (!isFirst) {
                sb.append(',');
            }
            isFirst = false;
            sb.append(quote(entry.getKey())).append(':').append(value(entry.getValue()));
        }
        return sb.append("}}").toString();
    }

    private static String value(Object payloadValue) {
        if (payloadValue == null) {
            return "null";
        }
        if (payloadValue instanceof Number && !(payloadValue instanceof BigDecimal)) {
            return payloadValue.toString();
        }
        if (payloadValue instanceof Boolean) {
            return payloadValue.toString();
        }
        if (payloadValue instanceof BigDecimal) {
            return quote(((BigDecimal) payloadValue).toPlainString());
        }
        return quote(payloadValue.toString());
    }

    /**
     * Đặt chuỗi trong dấu nháy kép và escape ký tự đặc biệt theo JSON.
     *
     * @param text chuỗi gốc (không {@code null})
     * @return chuỗi JSON đã escape
     */
    static String quote(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 2).append('"');
        for (char ch : text.toCharArray()) {
            switch (ch) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.append('"').toString();
    }
}
