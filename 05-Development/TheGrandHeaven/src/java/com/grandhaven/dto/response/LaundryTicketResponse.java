package com.grandhaven.dto.response;

import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================================================
 * DTO CHI TIẾT PHIẾU GIẶT ỦI HOÀN CHỈNH (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07, BR-02 (Thông tin phiếu giặt và chi phí tính tiền)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đại diện cho phiếu giặt đã ghi nhận: Mã phiếu, số phòng, danh sách đồ, tổng tiền, trạng thái bàn giao.
 * ============================================================================
 */
public final class LaundryTicketResponse {
    private int laundryId;
    private String ticketCode;
    private String villaNumber;
    private int itemCount;
    private BigDecimal totalCharge;
    private String billingStatus;
    private Integer folioLineItemId;
    private List<GarmentLine> items;
    private LaundryServiceType serviceType;
    private LaundryTurnaround turnaround;
    private LaundryStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime deliveredAt;
    private String recorderName;
    private String delivererName;
    private boolean replayed;

    public int getLaundryId() { return laundryId; }
    public void setLaundryId(int value) { laundryId = value; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String value) { ticketCode = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int value) { itemCount = value; }
    public BigDecimal getTotalCharge() { return totalCharge != null ? totalCharge : BigDecimal.ZERO; }
    public void setTotalCharge(BigDecimal value) { totalCharge = value; }
    public String getBillingStatus() { return billingStatus; }
    public void setBillingStatus(String value) { billingStatus = value; }
    public Integer getFolioLineItemId() { return folioLineItemId; }
    public void setFolioLineItemId(Integer value) { folioLineItemId = value; }
    public List<GarmentLine> getItems() { return items; }
    public void setItems(List<GarmentLine> value) { items = value; }
    public LaundryServiceType getServiceType() { return serviceType; }
    public void setServiceType(LaundryServiceType value) { serviceType = value; }
    public LaundryTurnaround getTurnaround() { return turnaround; }
    public void setTurnaround(LaundryTurnaround value) { turnaround = value; }
    public LaundryStatus getStatus() { return status; }
    public void setStatus(LaundryStatus value) { status = value; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime value) { requestedAt = value; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime value) { deliveredAt = value; }
    public String getRecorderName() { return recorderName; }
    public void setRecorderName(String value) { recorderName = value; }
    public String getDelivererName() { return delivererName; }
    public void setDelivererName(String value) { delivererName = value; }
    public boolean isReplayed() { return replayed; }
    public void setReplayed(boolean value) { replayed = value; }
}
