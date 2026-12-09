package com.grandhaven.model;

import java.time.LocalDateTime;

/**
 * Entity mapping bảng [consent_record] trong resort.sql.
 * Layer: Model
 * Module: 1
 * UC: UC02
 * BR: BR-04
 *
 * @author TheGrandHaven Team
 */
public class ConsentRecord {
    private int consentId;
    private int guestProfileId;
    private String consentType;
    private boolean isConsented;
    private LocalDateTime consentTimestamp;
    private String ipAddress;

    public ConsentRecord() {}

    public int getConsentId() { return consentId; }
    public void setConsentId(int consentId) { this.consentId = consentId; }

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public String getConsentType() { return consentType; }
    public void setConsentType(String consentType) { this.consentType = consentType; }

    public boolean isConsented() { return isConsented; }
    public void setConsented(boolean consented) { isConsented = consented; }

    public LocalDateTime getConsentTimestamp() { return consentTimestamp; }
    public void setConsentTimestamp(LocalDateTime consentTimestamp) { this.consentTimestamp = consentTimestamp; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}
