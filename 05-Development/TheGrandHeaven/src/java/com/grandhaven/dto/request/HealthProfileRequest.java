package com.grandhaven.dto.request;

/**
 * Dữ liệu gửi cho một mục sức khỏe hoặc chế độ ăn, gồm xác nhận đồng ý.
 *
 * Layer: DTO Request
 * Module: 1
 * UC: UC02
 * BR: BR-04
 * @author TheGrandHaven Team
 */
public class HealthProfileRequest {
    private int guestProfileId;
    private String dataCategory;
    private String conditionName;
    private String severity;
    private String conditionNotes;
    private boolean consentGiven;
    private String ipAddress;

    public HealthProfileRequest() {}

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }

    public String getConditionName() { return conditionName; }
    public void setConditionName(String conditionName) { this.conditionName = conditionName; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getConditionNotes() { return conditionNotes; }
    public void setConditionNotes(String conditionNotes) { this.conditionNotes = conditionNotes; }

    public boolean isConsentGiven() { return consentGiven; }
    public void setConsentGiven(boolean consentGiven) { this.consentGiven = consentGiven; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}
