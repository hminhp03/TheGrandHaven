package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;

/**
 * SpaIncludedServiceDto — dịch vụ trong gói và số buổi còn lại của dịch vụ đó.
 *
 * <p>Đổi tên từ {@code IncludedServiceDto} của bản 001.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl.getBookingPage() → [SpaIncludedServiceDto] → SpaBookingPageResponse → spa-booking.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaIncludedServiceDto {

    private final int spaServiceId;
    private final String serviceName;
    private final int durationMinutes;
    private final int quantity;
    private final int remainingForService;

    public SpaIncludedServiceDto(int spaServiceId, String serviceName, int durationMinutes, int quantity,
            int remainingForService) {
        this.spaServiceId = spaServiceId;
        this.serviceName = serviceName;
        this.durationMinutes = durationMinutes;
        this.quantity = quantity;
        this.remainingForService = remainingForService;
    }

    public int getSpaServiceId() { return spaServiceId; }
    public String getServiceName() { return serviceName; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getQuantity() { return quantity; }
    public int getRemainingForService() { return remainingForService; }
    /** Thời lượng đã định dạng, vd "60 phút". */
    public String getDurationLabel() { return SpaFormat.duration(durationMinutes); }
    /** Còn buổi trong gói cho dịch vụ này hay không. */
    public boolean isBookable() { return remainingForService > 0; }
}
