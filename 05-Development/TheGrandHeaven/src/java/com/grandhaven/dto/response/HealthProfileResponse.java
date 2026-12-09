package com.grandhaven.dto.response;

/**
 * Mục sức khỏe hoặc chế độ ăn dùng cho vai trò có quyền đọc.
 *
 * Layer: DTO Response
 * Module: 1
 * UC: UC02
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public class HealthProfileResponse {
    private int healthProfileId;
    private String dataCategory;
    private String conditionName;
    private String severity;
    private String conditionNotes;
    /** Dòng thể chất đã được đồng ý cho spa đọc (health_profile.consent_given); mặc định true cho hồ sơ của chính khách. */
    private boolean sharedWithSpa = true;

    public HealthProfileResponse() {}

    public int getHealthProfileId() { return healthProfileId; }
    public void setHealthProfileId(int healthProfileId) { this.healthProfileId = healthProfileId; }

    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }

    public String getConditionName() { return conditionName; }
    public void setConditionName(String conditionName) { this.conditionName = conditionName; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getConditionNotes() { return conditionNotes; }
    public void setConditionNotes(String conditionNotes) { this.conditionNotes = conditionNotes; }

    public boolean isSharedWithSpa() { return sharedWithSpa; }
    public void setSharedWithSpa(boolean sharedWithSpa) { this.sharedWithSpa = sharedWithSpa; }
}
