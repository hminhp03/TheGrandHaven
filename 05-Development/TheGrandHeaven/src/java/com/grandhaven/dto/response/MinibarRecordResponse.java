package com.grandhaven.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * DTO KẾT QUẢ GHI NHẬN TIÊU DÙNG MINIBAR THÀNH CÔNG (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07 (Liên kết dòng Folio phụ thu)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phản hồi kết quả sau khi lưu trữ: ID bản ghi, ID dòng Folio hạch toán và tổng số tiền được ghi nhận.
 * ============================================================================
 */
public final class MinibarRecordResponse {
    private final UUID submissionId;
    private final String villaNumber;
    private final int villaId;
    private final List<RecordedLineView> lines;
    private final int totalUnits;
    private final BigDecimal totalAmount;
    private final String billingStatus;
    private final Integer folioLineItemId;
    private final LocalDateTime recordedAt;
    private final boolean replayed;

    public MinibarRecordResponse(UUID submissionId, String villaNumber, int villaId,
            List<RecordedLineView> lines, int totalUnits,
            LocalDateTime recordedAt, boolean replayed) {
        this(submissionId, villaNumber, villaId, lines, totalUnits, BigDecimal.ZERO, "Billed", null, recordedAt, replayed);
    }

    public MinibarRecordResponse(UUID submissionId, String villaNumber, int villaId,
            List<RecordedLineView> lines, int totalUnits, BigDecimal totalAmount,
            String billingStatus, Integer folioLineItemId,
            LocalDateTime recordedAt, boolean replayed) {
        this.submissionId = submissionId;
        this.villaNumber = villaNumber;
        this.villaId = villaId;
        this.lines = lines;
        this.totalUnits = totalUnits;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.billingStatus = billingStatus != null ? billingStatus : "Billed";
        this.folioLineItemId = folioLineItemId;
        this.recordedAt = recordedAt;
        this.replayed = replayed;
    }

    public UUID getSubmissionId() { return submissionId; }
    public String getVillaNumber() { return villaNumber; }
    public int getVillaId() { return villaId; }
    public List<RecordedLineView> getLines() { return lines; }
    public int getTotalUnits() { return totalUnits; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getBillingStatus() { return billingStatus; }
    public Integer getFolioLineItemId() { return folioLineItemId; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public boolean isReplayed() { return replayed; }
}
