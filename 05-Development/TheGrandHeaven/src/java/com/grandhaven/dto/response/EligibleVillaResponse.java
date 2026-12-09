package com.grandhaven.dto.response;

/**
 * Thông tin một villa có thể được xét gán cho khách trong bước check-in.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC08 (Step 5)
 * BR: BR-11
 * @author Phan Hải Minh
 */
public class EligibleVillaResponse {
    private int villaId;
    private String villaNumber;
    private String frontDeskStatus;
    private String housekeepingStatus;
    private boolean eligible = true;
    private String blockedReason;
    private String occupantName;

    public EligibleVillaResponse() {}

    public EligibleVillaResponse(int villaId, String villaNumber, String frontDeskStatus,
                                 String housekeepingStatus) {
        this.villaId = villaId;
        this.villaNumber = villaNumber;
        this.frontDeskStatus = frontDeskStatus;
        this.housekeepingStatus = housekeepingStatus;
    }

    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }

    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }

    public String getFrontDeskStatus() { return frontDeskStatus; }
    public void setFrontDeskStatus(String frontDeskStatus) { this.frontDeskStatus = frontDeskStatus; }

    public String getHousekeepingStatus() { return housekeepingStatus; }
    public void setHousekeepingStatus(String housekeepingStatus) { this.housekeepingStatus = housekeepingStatus; }

    /** True nếu villa hiện Vacant, Clean và không có khách nên có thể giao ngay. */
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    /** Lý do không thể gán villa; null khi villa đủ điều kiện. */
    public String getBlockedReason() { return blockedReason; }
    public void setBlockedReason(String blockedReason) { this.blockedReason = blockedReason; }
    public String getOccupantName() { return occupantName; }
    public void setOccupantName(String occupantName) { this.occupantName = occupantName; }
}
