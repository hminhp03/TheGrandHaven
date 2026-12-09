package com.grandhaven.dto.response;

import java.math.BigDecimal;
import com.grandhaven.constant.MealTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ExtraFbOrderResponse — Đơn gọi thêm (UC19) hiển thị cho khách.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      BR-07
 * <p>Actor:   Guest
 *
 * <p>Luôn cộng vào phòng (folio) theo UC19.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class ExtraFbOrderResponse {

    private final int extraFbOrderId;
    private final LocalDate serviceDate;
    private final String serviceLabel;
    private final String status;
    private final BigDecimal totalAmount;
    private final String totalLabel;
    private final List<OrderLineDto> lines;
    private final LocalDateTime serveAt;
    private final MealTime serveWith;

    public ExtraFbOrderResponse(int extraFbOrderId, LocalDate serviceDate, String serviceLabel,
                                String status, BigDecimal totalAmount, String totalLabel,
                                List<OrderLineDto> lines, LocalDateTime serveAt, MealTime serveWith) {
        this.extraFbOrderId = extraFbOrderId;
        this.serviceDate = serviceDate;
        this.serviceLabel = serviceLabel;
        this.status = status;
        this.totalAmount = totalAmount;
        this.totalLabel = totalLabel;
        this.lines = List.copyOf(lines);
        this.serveAt = serveAt;
        this.serveWith = serveWith;
    }

    public int getExtraFbOrderId() { return extraFbOrderId; }
    public String getOrderCode() { return "EX-" + extraFbOrderId; }
    public LocalDate getServiceDate() { return serviceDate; }
    public String getServiceLabel() { return serviceLabel; }
    public String getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getTotalLabel() { return totalLabel; }
    public List<OrderLineDto> getLines() { return lines; }
    /** Giờ phục vụ gốc — View tự định dạng theo ngôn ngữ (EN/VI). */
    public LocalDateTime getServeAt() { return serveAt; }
    /** Bữa đi kèm ({@code BREAKFAST}/{@code LUNCH}/{@code DINNER}); {@code null} nếu giờ không trùng bữa nào. */
    public String getServeWithKey() { return serveWith == null ? null : serveWith.name(); }
}
