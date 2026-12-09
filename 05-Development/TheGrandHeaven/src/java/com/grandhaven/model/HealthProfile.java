package com.grandhaven.model;

import java.time.LocalDateTime;

/**
 * Entity mapping bảng [health_profile] trong resort.sql.
 * Layer: Model
 * Module: 1
 * UC: UC02, UC05
 * BR: BR-03, BR-04, BR-05
 *
 * @author TheGrandHaven Team
 */
public class HealthProfile {
    private int healthProfileId;
    private int guestProfileId;
    private String dataCategory;
    private String conditionName;
    private String severity;
    private String notesEncrypted;
    private boolean consentGiven;
    private LocalDateTime consentTimestamp;
    private boolean isDeleted;
    private LocalDateTime deletedAt;
    /** Hồ sơ nhập hộ cho khách chỉ có tên trong bản khai lưu trú (residence_declaration); 0 = hồ sơ của khách có tài khoản. */
    private int declarationId;
    /** Tài khoản người đặt phòng đã nhập và xác nhận hộ; 0 = khách tự khai. */
    private int enteredByAccountId;

    public HealthProfile() {}

    public int getHealthProfileId() { return healthProfileId; }
    public void setHealthProfileId(int healthProfileId) { this.healthProfileId = healthProfileId; }

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }

    public String getConditionName() { return conditionName; }
    public void setConditionName(String conditionName) { this.conditionName = conditionName; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getNotesEncrypted() { return notesEncrypted; }
    public void setNotesEncrypted(String notesEncrypted) { this.notesEncrypted = notesEncrypted; }

    public boolean isConsentGiven() { return consentGiven; }
    public void setConsentGiven(boolean consentGiven) { this.consentGiven = consentGiven; }

    public LocalDateTime getConsentTimestamp() { return consentTimestamp; }
    public void setConsentTimestamp(LocalDateTime consentTimestamp) { this.consentTimestamp = consentTimestamp; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public int getDeclarationId() { return declarationId; }
    public void setDeclarationId(int declarationId) { this.declarationId = declarationId; }

    public int getEnteredByAccountId() { return enteredByAccountId; }
    public void setEnteredByAccountId(int enteredByAccountId) { this.enteredByAccountId = enteredByAccountId; }
}
