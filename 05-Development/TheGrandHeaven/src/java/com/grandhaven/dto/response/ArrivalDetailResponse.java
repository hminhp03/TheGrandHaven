package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Chi tiết khách đến UC08: thông tin booking, tờ khai từng người, villa có thể gán và các điều kiện check-in còn thiếu.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06, BR-11
 *
 * @author Phan Hải Minh
 */
public class ArrivalDetailResponse {
    private ArrivalRowResponse row;
    private List<DeclarationDto> declarations = new ArrayList<>();
    private List<EligibleVillaResponse> eligibleVillas = new ArrayList<>();
    private List<String> blockers = new ArrayList<>();
    private List<EligibleVillaResponse> villaChoices = new ArrayList<>();
    private List<PaymentLineDto> payments = new ArrayList<>();
    private List<GuestSlotDto> guestSlots = new ArrayList<>();
    private String bookerPhone;
    private String bookerCountry;

    public ArrivalRowResponse getRow() { return row; }
    public void setRow(ArrivalRowResponse row) { this.row = row; }
    public List<DeclarationDto> getDeclarations() { return declarations; }
    public void setDeclarations(List<DeclarationDto> declarations) { this.declarations = declarations; }
    public List<EligibleVillaResponse> getEligibleVillas() { return eligibleVillas; }
    public void setEligibleVillas(List<EligibleVillaResponse> eligibleVillas) { this.eligibleVillas = eligibleVillas; }
    public List<String> getBlockers() { return blockers; }
    public void setBlockers(List<String> blockers) { this.blockers = blockers; }
    /** Mọi villa thuộc loại đã đặt, kèm trạng thái đủ điều kiện và lý do bị chặn nếu có. */
    public List<EligibleVillaResponse> getVillaChoices() { return villaChoices; }
    public void setVillaChoices(List<EligibleVillaResponse> villaChoices) { this.villaChoices = villaChoices; }
    public List<PaymentLineDto> getPayments() { return payments; }
    public void setPayments(List<PaymentLineDto> payments) { this.payments = payments; }
    /** Mỗi khách lưu trú theo thứ tự booking, kèm tờ khai nếu đã được ghi nhận. */
    public List<GuestSlotDto> getGuestSlots() { return guestSlots; }
    public void setGuestSlots(List<GuestSlotDto> guestSlots) { this.guestSlots = guestSlots; }
    public String getBookerPhone() { return bookerPhone; }
    public void setBookerPhone(String bookerPhone) { this.bookerPhone = bookerPhone; }
    public String getBookerCountry() { return bookerCountry; }
    public void setBookerCountry(String bookerCountry) { this.bookerCountry = bookerCountry; }
    /** Khách đầu tiên còn thiếu tờ khai; null khi tất cả khách đã khai báo. */
    public GuestSlotDto getNextUndeclared() {
        for (GuestSlotDto slot : guestSlots) {
            if (!slot.isDeclared()) {
                return slot;
            }
        }
        return null;
    }
    public boolean isReadyToCheckIn() { return blockers.isEmpty(); }
}
