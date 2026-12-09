package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Chi tiết booking dùng tại quầy gồm kỳ lưu trú, thanh toán, tờ khai đã che và booking khác của người đặt.
 * Không bao gồm thông tin chế độ ăn hoặc điều trị theo BR-03.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03, BR-06
 *
 * @author Phan Hải Minh
 */
public class BookingDetailResponse {
    private ArrivalDetailResponse arrival;
    private List<ArrivalRowResponse> history = new ArrayList<>();
    private String villaImagePath;
    private String bedConfiguration;
    private String viewType;
    private int areaSqm;
    private int bedroomCount;
    private int bathroomCount;
    private int maxOccupancy;

    public ArrivalDetailResponse getArrival() { return arrival; }
    public void setArrival(ArrivalDetailResponse arrival) { this.arrival = arrival; }
    public ArrivalRowResponse getRow() { return arrival.getRow(); }
    public List<ArrivalRowResponse> getHistory() { return history; }
    public void setHistory(List<ArrivalRowResponse> history) { this.history = history; }

    public String getVillaImagePath() { return villaImagePath; }
    public void setVillaImagePath(String villaImagePath) { this.villaImagePath = villaImagePath; }
    public String getBedConfiguration() { return bedConfiguration; }
    public void setBedConfiguration(String bedConfiguration) { this.bedConfiguration = bedConfiguration; }
    public String getViewType() { return viewType; }
    public void setViewType(String viewType) { this.viewType = viewType; }
    public int getAreaSqm() { return areaSqm; }
    public void setAreaSqm(int areaSqm) { this.areaSqm = areaSqm; }
    public int getBedroomCount() { return bedroomCount; }
    public void setBedroomCount(int bedroomCount) { this.bedroomCount = bedroomCount; }
    public int getBathroomCount() { return bathroomCount; }
    public void setBathroomCount(int bathroomCount) { this.bathroomCount = bathroomCount; }
    public int getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(int maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    /** True khi còn việc check-in cần hoàn tất tại quầy: thanh toán, khai báo khách hoặc gán villa. */
    public boolean isActionable() {
        String status = arrival.getRow().getStatus();
        return "Pending".equals(status) || "Confirmed".equals(status) || "Checked-In".equals(status);
    }
}
