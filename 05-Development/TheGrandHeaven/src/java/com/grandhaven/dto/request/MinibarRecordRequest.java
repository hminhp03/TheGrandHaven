package com.grandhaven.dto.request;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * LỚP ĐỐI TƯỢNG TRUYỀN TẢI DỮ LIỆU (DTO) - YÊU CẦU GHI NHẬN KIỂM KÊ TIÊU THỤ MINIBAR
 * ============================================================================
 * Layer   : DTO (Data Transfer Object) - Tầng truyền dữ liệu
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích phòng tiêu hao)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-07 (Đẩy phí vào Folio), BR-10 (Chống sửa giá)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa mã UUID submissionId (Idempotency Key) và danh sách số lượng tiêu thụ từng món.
 * - Nghiêm cấm chứa trường giá tiền để phòng chống tấn công Parameter Tampering.
 * ============================================================================
 */
public final class MinibarRecordRequest {
    private final UUID submissionId;
    private final int villaId;
    private final List<MinibarLineRequest> lines;

    public MinibarRecordRequest(UUID submissionId, int villaId, List<MinibarLineRequest> lines) {
        this.submissionId = submissionId;
        this.villaId = villaId;
        this.lines = lines == null ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(lines));
    }

    public UUID getSubmissionId() { return submissionId; }
    public int getVillaId() { return villaId; }
    public List<MinibarLineRequest> getLines() { return lines; }
}
