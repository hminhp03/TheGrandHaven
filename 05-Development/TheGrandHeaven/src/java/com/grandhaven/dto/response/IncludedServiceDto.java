package com.grandhaven.dto.response;

/**
 * Included spa service detail within a retreat package.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC06
 * BR: Không có
 * @author Phan Hải Minh
 */
public class IncludedServiceDto {
    private String serviceName;
    private int durationMinutes;
    private int quantity;

    public IncludedServiceDto() {}

    public IncludedServiceDto(String serviceName, int durationMinutes, int quantity) {
        this.serviceName = serviceName;
        this.durationMinutes = durationMinutes;
        this.quantity = quantity;
    }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
