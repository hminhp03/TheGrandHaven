package com.grandhaven.dto.request;

/**
 * Gói dữ liệu yêu cầu đổi trạng thái lễ tân hoặc trạng thái buồng phòng của villa.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC09
 * BR: ADR-M2-006
 * @author Phan Hải Minh
 */
public class VillaStatusChangeRequest {
    private int villaId;
    private String axis; // "FRONT_DESK" or "HOUSEKEEPING"
    private String toDbValue;

    public VillaStatusChangeRequest() {}

    public VillaStatusChangeRequest(int villaId, String axis, String toDbValue) {
        this.villaId = villaId;
        this.axis = axis;
        this.toDbValue = toDbValue;
    }

    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }

    public String getAxis() { return axis; }
    public void setAxis(String axis) { this.axis = axis; }

    public String getToDbValue() { return toDbValue; }
    public void setToDbValue(String toDbValue) { this.toDbValue = toDbValue; }
}
