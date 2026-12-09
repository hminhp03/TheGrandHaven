package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * KitchenOrderCard — Một đơn trên hàng đợi bếp và màn hình chi tiết (Figma 37, 38).
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC18, UC20
 * <p>BR:      BR-03
 * <p>Actor:   Chef
 *
 * <p>KHÔNG có {@code fullName}, {@code email}, {@code phone}, {@code guestProfileId} (ADR-M4-008).
 * Bếp nhận diện đơn bằng {@code orderCode} và {@code villaNumber}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class KitchenOrderCard {

    private final String orderCode;
    private final String villaNumber;
    private final String serviceLabel;
    private final String timeLabel;
    private final String status;
    private final boolean isPackageIncluded;
    private final int servings;
    private final List<OrderLineDto> lines;
    private final List<String> foodAllergies;
    private final List<String> dietaryPreferences;
    private final String specialInstructions;
    private final String nextStatus;
    private final String nextActionLabel;
    private final List<StatusStep> steps;
    private final LocalDate serviceDate;

    public KitchenOrderCard(String orderCode, String villaNumber, String serviceLabel, String timeLabel,
                            String status, boolean packageIncluded, int servings,
                            List<OrderLineDto> lines, List<String> foodAllergies,
                            List<String> dietaryPreferences, String specialInstructions,
                            String nextStatus, String nextActionLabel, List<StatusStep> steps,
                            LocalDate serviceDate) {
        this.orderCode = orderCode;
        this.villaNumber = villaNumber;
        this.serviceLabel = serviceLabel;
        this.timeLabel = timeLabel;
        this.status = status;
        this.isPackageIncluded = packageIncluded;
        this.servings = servings;
        this.lines = List.copyOf(lines);
        this.foodAllergies = List.copyOf(foodAllergies);
        this.dietaryPreferences = List.copyOf(dietaryPreferences);
        this.specialInstructions = specialInstructions;
        this.nextStatus = nextStatus;
        this.nextActionLabel = nextActionLabel;
        this.steps = List.copyOf(steps);
        this.serviceDate = serviceDate;
    }

    public String getOrderCode() { return orderCode; }
    public String getVillaNumber() { return villaNumber; }
    public String getServiceLabel() { return serviceLabel; }
    public String getTimeLabel() { return timeLabel; }
    public String getStatus() { return status; }
    public String getStatusKey() { return status.toLowerCase().replace(' ', '-'); }
    public boolean isPackageIncluded() { return isPackageIncluded; }
    public int getServings() { return servings; }
    public List<OrderLineDto> getLines() { return lines; }
    public List<String> getFoodAllergies() { return foodAllergies; }
    public List<String> getDietaryPreferences() { return dietaryPreferences; }
    public boolean isHasAllergy() { return !foodAllergies.isEmpty(); }
    public String getSpecialInstructions() { return specialInstructions; }
    public String getNextStatus() { return nextStatus; }
    public String getNextActionLabel() { return nextActionLabel; }
    public List<StatusStep> getSteps() { return steps; }

    /**
     * Ngày phục vụ dạng {@code yyyy-MM-dd} cho link quay lại bảng bếp đúng ngày.
     *
     * @return chuỗi ISO, rỗng nếu không biết
     */
    public String getIsoDate() { return serviceDate == null ? "" : serviceDate.toString(); }
}
