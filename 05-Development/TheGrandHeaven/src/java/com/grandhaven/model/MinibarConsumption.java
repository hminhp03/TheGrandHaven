package com.grandhaven.model;

import com.grandhaven.constant.AncillaryCategory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================================
 * LỚP THỰC THỂ (ENTITY MODEL) - BẢN GHI TIÊU THỤ MINIBAR & TIỆN ÍCH PHÒNG
 * ============================================================================
 * Layer   : Model (Entity) - Ánh xạ bảng CSDL
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích phòng tiêu hao)
 * BR      : BR-02 (Đơn giá niêm yết DB), BR-07 (Đẩy chi phí vào Folio khách),
 *           BR-10 (Chống sửa giá - chỉ nhập số lượng)
 * Bảng DB : consumption_record / minibar_consumption
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ từng đợt tiêu thụ đồ minibar hoặc tiện ích: mã hàng, số lượng, thời điểm kiểm kê,
 *   UUID đợt kiểm kê (submissionId) và liên kết dòng hóa đơn tại Lễ tân (folio_line_item_id).
 * ============================================================================
 */
public class MinibarConsumption {
    private int consumptionId;
    private int roomBookingId;
    private String itemCode;
    private String itemName;
    private AncillaryCategory itemCategory;
    private int quantity;
    private BigDecimal unitPrice;
    private LocalDateTime recordedAt;
    private int recordedByAccountId;
    private UUID submissionId;
    private String billingStatus;
    private Integer folioLineItemId;

    public int getConsumptionId() { return consumptionId; }
    public void setConsumptionId(int value) { consumptionId = value; }
    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int value) { roomBookingId = value; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String value) { itemCode = value; }
    public String getItemName() { return itemName; }
    public void setItemName(String value) { itemName = value; }
    public AncillaryCategory getItemCategory() { return itemCategory; }
    public void setItemCategory(AncillaryCategory value) { itemCategory = value; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int value) { quantity = value; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal value) { unitPrice = value; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime value) { recordedAt = value; }
    public int getRecordedByAccountId() { return recordedByAccountId; }
    public void setRecordedByAccountId(int value) { recordedByAccountId = value; }
    public UUID getSubmissionId() { return submissionId; }
    public void setSubmissionId(UUID value) { submissionId = value; }
    public String getBillingStatus() { return billingStatus; }
    public void setBillingStatus(String value) { billingStatus = value; }
    public Integer getFolioLineItemId() { return folioLineItemId; }
    public void setFolioLineItemId(Integer value) { folioLineItemId = value; }
}
