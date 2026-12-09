package com.grandhaven.dto.request;

import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryTurnaround;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * LỚP ĐỐI TƯỢNG TRUYỀN TẢI DỮ LIỆU (DTO) - YÊU CẦU TẠO PHIẾU GIẶT LÀ MỚI
 * ============================================================================
 * Layer   : DTO (Data Transfer Object) - Tầng truyền dữ liệu
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tiếp nhận đồ giặt là)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-07 (Đẩy phí vào Folio), BR-10 (Chống sửa giá)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Thu thập danh sách số lượng trang phục, gói dịch vụ và thời gian xử lý từ form Web.
 * - Áp dụng nguyên tắc Bất biến (Immutable) bảo vệ dữ liệu trong suốt luồng xử lý Service.
 * ============================================================================
 */
public final class LaundryRecordRequest {
    private final UUID submissionId;
    private final int villaId;
    private final LaundryServiceType serviceType;
    private final LaundryTurnaround turnaround;
    private final List<LaundryLineRequest> lines;

    public LaundryRecordRequest(UUID submissionId, int villaId,
            LaundryServiceType serviceType, LaundryTurnaround turnaround,
            List<LaundryLineRequest> lines) {
        this.submissionId = submissionId;
        this.villaId = villaId;
        this.serviceType = serviceType;
        this.turnaround = turnaround;
        this.lines = lines == null ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(lines));
    }

    public UUID getSubmissionId() { return submissionId; }
    public int getVillaId() { return villaId; }
    public LaundryServiceType getServiceType() { return serviceType; }
    public LaundryTurnaround getTurnaround() { return turnaround; }
    public List<LaundryLineRequest> getLines() { return lines; }
}
