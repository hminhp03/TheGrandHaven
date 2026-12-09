package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Hồ sơ sức khỏe đã khai của một khách đi cùng, cho trang tổng quan hồ sơ sức khỏe: tên, gói lưu trú và dữ liệu
 * chia theo ba nhóm của màn hình hồ sơ (chỉ nhóm nào có dữ liệu mới có phần tử).
 *
 * <p>Layer: DTO
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public class CompanionHealthSummary {

    private final int declarationId;
    private final String name;
    private final MyBookingCardDto stay;
    private final String villaNumber;
    private final List<HealthProfileResponse> physical = new ArrayList<>();
    private final List<HealthProfileResponse> dietary = new ArrayList<>();
    private final List<HealthProfileResponse> allergy = new ArrayList<>();

    public CompanionHealthSummary(int declarationId, String name, MyBookingCardDto stay, String villaNumber) {
        this.declarationId = declarationId;
        this.name = name;
        this.stay = stay;
        this.villaNumber = villaNumber;
    }

    public int getDeclarationId() { return declarationId; }
    public String getName() { return name; }
    public MyBookingCardDto getStay() { return stay; }
    public String getVillaNumber() { return villaNumber; }
    public List<HealthProfileResponse> getPhysical() { return physical; }
    public List<HealthProfileResponse> getDietary() { return dietary; }
    public List<HealthProfileResponse> getAllergy() { return allergy; }
}
