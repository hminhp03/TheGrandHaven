package com.grandhaven.dto.request;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu một villa trong booking: loại villa, gói nghỉ dưỡng tùy chọn và danh sách khách lưu trú.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 *
 * @author TheGrandHaven Team
 */
public class BookingRoomRequest {
    private int villaCategoryId;
    /** Gói bán kèm villa: Bed and Breakfast hoặc một gói retreat. */
    private int packageId;
    private int guestCount;
    /** Số trẻ em từ 2 đến 12 tuổi trong tổng số guestCount. */
    private int childCount;
    /** Mỗi phần tử mô tả một khách lưu trú, ví dụ "An Nguyen (adult)". */
    private List<String> guestNames = new ArrayList<>();

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }
    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
    public int getChildCount() { return childCount; }
    public void setChildCount(int childCount) { this.childCount = childCount; }
    public List<String> getGuestNames() { return guestNames; }
    public void setGuestNames(List<String> guestNames) { this.guestNames = guestNames; }
}
