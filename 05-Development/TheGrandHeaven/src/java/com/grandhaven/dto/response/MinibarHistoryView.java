package com.grandhaven.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================================
 * DTO TOÀN CẢNH LỊCH SỬ GHI NHẬN MINIBAR (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng gói toàn bộ danh sách lịch sử phục vụ việc tra cứu và đối chiếu số liệu của kế toán và lễ tân.
 * ============================================================================
 */
public final class MinibarHistoryView {
    private final String itemName;
    private final String category;
    private final int quantity;
    private final LocalDateTime recordedAt;
    private final String billingStatus;
    private final String villaNumber;
    private final UUID submissionId;

    public MinibarHistoryView(String itemName, String category, int quantity,
            LocalDateTime recordedAt, String billingStatus, String villaNumber, UUID submissionId) {
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.recordedAt = recordedAt;
        this.billingStatus = billingStatus;
        this.villaNumber = villaNumber;
        this.submissionId = submissionId;
    }

    public MinibarHistoryView(String itemName, String category, int quantity,
            LocalDateTime recordedAt, String billingStatus, String villaNumber) {
        this(itemName, category, quantity, recordedAt, billingStatus, villaNumber, null);
    }

    public MinibarHistoryView(String itemName, String category, int quantity,
            LocalDateTime recordedAt, String billingStatus) {
        this(itemName, category, quantity, recordedAt, billingStatus, null, null);
    }

    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public String getBillingStatus() { return billingStatus; }
    public String getVillaNumber() { return villaNumber; }
    public UUID getSubmissionId() { return submissionId; }

    public String getFormattedDate() {
        if (recordedAt == null) return "";
        return recordedAt.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getFormattedTime() {
        if (recordedAt == null) return "";
        return recordedAt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getFormattedRecordedAt() {
        if (recordedAt == null) return "";
        return recordedAt.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
