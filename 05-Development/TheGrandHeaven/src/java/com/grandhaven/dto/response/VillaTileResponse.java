package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu một ô villa vật lý trên bảng quản lý trạng thái.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC09
 * BR: ADR-M2-006, Data BR #11, #14
 * @author Phan Hải Minh
 */
public class VillaTileResponse {
    private int villaId;
    private String villaNumber;
    private String categoryName;
    private String frontDeskStatus;
    private String housekeepingStatus;
    private String occupantName;
    private boolean assignableToday;
    private int villaCategoryId;
    private String issue;
    private String eligibility;
    private List<String> allowedTargets = new ArrayList<>();

    public VillaTileResponse() {}

    public VillaTileResponse(int villaId, String villaNumber, String categoryName,
                             String frontDeskStatus, String housekeepingStatus,
                             String occupantName, boolean assignableToday, List<String> allowedTargets) {
        this.villaId = villaId;
        this.villaNumber = villaNumber;
        this.categoryName = categoryName;
        this.frontDeskStatus = frontDeskStatus;
        this.housekeepingStatus = housekeepingStatus;
        this.occupantName = occupantName;
        this.assignableToday = assignableToday;
        this.allowedTargets = allowedTargets != null ? allowedTargets : new ArrayList<>();
    }

    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }

    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getFrontDeskStatus() { return frontDeskStatus; }
    public void setFrontDeskStatus(String frontDeskStatus) { this.frontDeskStatus = frontDeskStatus; }

    public String getHousekeepingStatus() { return housekeepingStatus; }
    public void setHousekeepingStatus(String housekeepingStatus) { this.housekeepingStatus = housekeepingStatus; }

    public String getOccupantName() { return occupantName; }
    public void setOccupantName(String occupantName) { this.occupantName = occupantName; }

    public boolean isAssignableToday() { return assignableToday; }
    public void setAssignableToday(boolean assignableToday) { this.assignableToday = assignableToday; }

    public List<String> getAllowedTargets() { return allowedTargets; }
    public void setAllowedTargets(List<String> allowedTargets) { this.allowedTargets = allowedTargets; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    /** Lý do cần chú ý như báo cáo bảo trì mở, cần dọn hoặc khách đang lưu trú; null nếu không có vấn đề. */
    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }

    /** Trạng thái có thể giao, không thể giao hoặc bị chặn trong ngày, hiển thị ở cột đủ điều kiện. */
    public String getEligibility() { return eligibility; }
    public void setEligibility(String eligibility) { this.eligibility = eligibility; }
}
