package com.grandhaven.model;

import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================================
 * LỚP THỰC THỂ (ENTITY MODEL) - PHIẾU YÊU CẦU DỊCH VỤ GIẶT LÀ
 * ============================================================================
 * Layer   : Model (Entity) - Ánh xạ bảng CSDL
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tiếp nhận và giao trả dịch vụ giặt ủi đồ cho khách)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-07 (Đẩy chi phí vào Folio khách),
 *           BR-10 (Chống sửa giá tiền)
 * Bảng DB : laundry_request
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ phiếu yêu cầu giặt là của khách tại villa: tổng số lượng trang phục, tổng tiền nợ,
 *   hình thức giặt, thời gian trả (Standard/Express), trạng thái (Processing/Delivered)
 *   và khóa ngoại folio_line_item_id liên kết với giao dịch thanh toán tại Lễ tân (Module 5).
 * ============================================================================
 */
public class LaundryRequest {
    private int laundryId;
    private int roomBookingId;
    private int itemCount;
    private BigDecimal totalCharge;
    private LaundryServiceType serviceType;
    private LaundryTurnaround turnaround;
    private LocalDateTime requestedAt;
    private LaundryStatus status;
    private int recordedByAccountId;
    private LocalDateTime deliveredAt;
    private Integer deliveredByAccountId;
    private UUID submissionId;
    private String billingStatus;
    private Integer folioLineItemId;

    public int getLaundryId() { return laundryId; }
    public void setLaundryId(int value) { laundryId = value; }
    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int value) { roomBookingId = value; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int value) { itemCount = value; }
    public BigDecimal getTotalCharge() { return totalCharge; }
    public void setTotalCharge(BigDecimal value) { totalCharge = value; }
    public LaundryServiceType getServiceType() { return serviceType; }
    public void setServiceType(LaundryServiceType value) { serviceType = value; }
    public LaundryTurnaround getTurnaround() { return turnaround; }
    public void setTurnaround(LaundryTurnaround value) { turnaround = value; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime value) { requestedAt = value; }
    public LaundryStatus getStatus() { return status; }
    public void setStatus(LaundryStatus value) { status = value; }
    public int getRecordedByAccountId() { return recordedByAccountId; }
    public void setRecordedByAccountId(int value) { recordedByAccountId = value; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime value) { deliveredAt = value; }
    public Integer getDeliveredByAccountId() { return deliveredByAccountId; }
    public void setDeliveredByAccountId(Integer value) { deliveredByAccountId = value; }
    public UUID getSubmissionId() { return submissionId; }
    public void setSubmissionId(UUID value) { submissionId = value; }
    public String getBillingStatus() { return billingStatus; }
    public void setBillingStatus(String value) { billingStatus = value; }
    public Integer getFolioLineItemId() { return folioLineItemId; }
    public void setFolioLineItemId(Integer value) { folioLineItemId = value; }
}
