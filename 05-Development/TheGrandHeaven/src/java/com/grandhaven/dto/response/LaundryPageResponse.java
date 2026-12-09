package com.grandhaven.dto.response;

import com.grandhaven.constant.GarmentCategory;
import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryTurnaround;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * DTO DỮ LIỆU TRANG QUẢN TRỊ DỊCH VỤ GIẶT ỦI (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07 (Bảng giá và lịch lưu trú đang hoạt động)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Gom nhóm danh sách phòng đang có khách ở, bảng giá giặt là và các phiếu giặt gần đây để render trang JSP.
 * ============================================================================
 */
public final class LaundryPageResponse {
    private final VillaStayView stay;
    private final List<GarmentCategory> categories;
    private final List<LaundryServiceType> serviceTypes;
    private final List<LaundryTurnaround> turnarounds;
    private final UUID submissionId;

    public LaundryPageResponse(VillaStayView stay, List<GarmentCategory> categories,
            List<LaundryServiceType> serviceTypes, List<LaundryTurnaround> turnarounds,
            UUID submissionId) {
        this.stay = stay;
        this.categories = categories;
        this.serviceTypes = serviceTypes;
        this.turnarounds = turnarounds;
        this.submissionId = submissionId;
    }

    public VillaStayView getStay() { return stay; }
    public List<GarmentCategory> getCategories() { return categories; }
    public List<LaundryServiceType> getServiceTypes() { return serviceTypes; }
    public List<LaundryTurnaround> getTurnarounds() { return turnarounds; }
    public UUID getSubmissionId() { return submissionId; }
}
