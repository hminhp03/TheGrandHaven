package com.grandhaven.dto.request;

import com.grandhaven.constant.LaundryStatus;

/**
 * ============================================================================
 * DTO BỘ LỌC DANH SÁCH PHIẾU GIẶT ỦI (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07 (Theo dõi trạng thái đơn hàng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Hỗ trợ phân trang và lọc phiếu giặt là theo trạng thái (Processing/Delivered) hoặc số phòng.
 * ============================================================================
 */
public final class LaundryTicketFilter {
    private final Integer villaId;
    private final LaundryStatus status;

    public LaundryTicketFilter(Integer villaId, LaundryStatus status) {
        if (villaId != null && villaId <= 0) {
            throw new IllegalArgumentException("Villa id must be positive");
        }
        this.villaId = villaId;
        this.status = status;
    }

    public Integer getVillaId() { return villaId; }
    public LaundryStatus getStatus() { return status; }
}
