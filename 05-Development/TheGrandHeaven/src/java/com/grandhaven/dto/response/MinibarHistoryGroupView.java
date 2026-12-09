package com.grandhaven.dto.response;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * DTO GOM NHÓM LỊCH SỬ TIÊU DÙNG MINIBAR THEO PHÒNG (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07, BR-02
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Gom nhóm các lượt tiêu dùng đồ Minibar theo từng Villa và đợt lưu trú để nhân viên dễ theo dõi.
 * ============================================================================
 */
public final class MinibarHistoryGroupView {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FULL_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String recordCode;
    private final UUID submissionId;
    private final LocalDateTime recordedAt;
    private final String villaNumber;
    private final String billingStatus;
    private final String categorySummary;
    private final int totalQuantity;
    private final List<MinibarHistoryItemView> items;

    public MinibarHistoryGroupView(String recordCode, UUID submissionId, LocalDateTime recordedAt,
            String villaNumber, String billingStatus, String categorySummary,
            int totalQuantity, List<MinibarHistoryItemView> items) {
        this.recordCode = recordCode;
        this.submissionId = submissionId;
        this.recordedAt = recordedAt;
        this.villaNumber = villaNumber;
        this.billingStatus = billingStatus;
        this.categorySummary = categorySummary;
        this.totalQuantity = totalQuantity;
        this.items = items == null ? Collections.emptyList() : Collections.unmodifiableList(items);
    }

    public String getRecordCode() { return recordCode; }
    public UUID getSubmissionId() { return submissionId; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public String getVillaNumber() { return villaNumber; }
    public String getBillingStatus() { return billingStatus; }
    public String getCategorySummary() { return categorySummary; }
    public int getTotalQuantity() { return totalQuantity; }
    public List<MinibarHistoryItemView> getItems() { return items; }

    public String getFormattedDate() {
        if (recordedAt == null) return "";
        return recordedAt.format(DATE_FORMATTER);
    }

    public String getFormattedTime() {
        if (recordedAt == null) return "";
        return recordedAt.format(TIME_FORMATTER);
    }

    public String getFormattedRecordedAt() {
        if (recordedAt == null) return "";
        return recordedAt.format(FULL_FORMATTER);
    }
}
