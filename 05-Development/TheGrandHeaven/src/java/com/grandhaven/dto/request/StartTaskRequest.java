package com.grandhaven.dto.request;

/**
 * ============================================================================
 * DTO YÊU CẦU NHẬN VIỆC DỌN PHÒNG (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Nhận phòng dọn dẹp)
 * BR      : BR-03, BR-08 (Kiểm tra điều kiện phòng trước khi nhận)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Truyền tải thông tin villaId mà nhân viên buồng phòng bấm nhận dọn trên giao diện Kanban.
 * ============================================================================
 */
public final class StartTaskRequest {
    private final Integer villaId;
    private final Integer treatmentRoomId;

    public StartTaskRequest(int villaId) {
        if (villaId <= 0) {
            throw new IllegalArgumentException("Villa id must be positive");
        }
        this.villaId = villaId;
        this.treatmentRoomId = null;
    }

    private StartTaskRequest(Integer villaId, Integer treatmentRoomId) {
        this.villaId = villaId;
        this.treatmentRoomId = treatmentRoomId;
    }

    public static StartTaskRequest forTreatmentRoom(int treatmentRoomId) {
        if (treatmentRoomId <= 0) {
            throw new IllegalArgumentException("Treatment room id must be positive");
        }
        return new StartTaskRequest(null, treatmentRoomId);
    }

    public int getVillaId() {
        return villaId == null ? 0 : villaId;
    }

    public Integer getTreatmentRoomId() {
        return treatmentRoomId;
    }

    public boolean isSpaRoom() {
        return treatmentRoomId != null;
    }
}
