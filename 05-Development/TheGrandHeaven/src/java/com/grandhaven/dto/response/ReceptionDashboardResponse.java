package com.grandhaven.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu dashboard lễ tân trong ngày gồm chỉ số, hàng khách đến, cảnh báo villa và công cụ thu tiền.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08, UC09
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class ReceptionDashboardResponse {
    private LocalDate date;
    private int arrivalCount;
    private int readyCount;
    private int departureCount;
    private int balanceCount;
    private BigDecimal balanceAmount = BigDecimal.ZERO;
    private int occupiedVillas;
    private int totalVillas;
    private int attentionCount;
    private int urgentCount;
    private int waitlistCount;
    private int inHouseGuests;
    private int freeVillas;
    private int dirtyVillas;
    private int outOfServiceVillas;
    private int pendingBookings;
    private int waitingArrivals;
    private List<CalendarDayResponse> outlook = new ArrayList<>();
    private List<ArrivalRowResponse> arrivals = new ArrayList<>();
    private List<DashboardAlertResponse> alerts = new ArrayList<>();
    private List<ArrivalRowResponse> balances = new ArrayList<>();

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public int getArrivalCount() { return arrivalCount; }
    public void setArrivalCount(int arrivalCount) { this.arrivalCount = arrivalCount; }
    public int getReadyCount() { return readyCount; }
    public void setReadyCount(int readyCount) { this.readyCount = readyCount; }
    public int getDepartureCount() { return departureCount; }
    public void setDepartureCount(int departureCount) { this.departureCount = departureCount; }
    public int getBalanceCount() { return balanceCount; }
    public void setBalanceCount(int balanceCount) { this.balanceCount = balanceCount; }
    public BigDecimal getBalanceAmount() { return balanceAmount; }
    public void setBalanceAmount(BigDecimal balanceAmount) { this.balanceAmount = balanceAmount; }
    public int getOccupiedVillas() { return occupiedVillas; }
    public void setOccupiedVillas(int occupiedVillas) { this.occupiedVillas = occupiedVillas; }
    public int getTotalVillas() { return totalVillas; }
    public void setTotalVillas(int totalVillas) { this.totalVillas = totalVillas; }
    public int getAttentionCount() { return attentionCount; }
    public void setAttentionCount(int attentionCount) { this.attentionCount = attentionCount; }
    public int getUrgentCount() { return urgentCount; }
    public void setUrgentCount(int urgentCount) { this.urgentCount = urgentCount; }
    public int getWaitlistCount() { return waitlistCount; }
    public void setWaitlistCount(int waitlistCount) { this.waitlistCount = waitlistCount; }
    public List<ArrivalRowResponse> getArrivals() { return arrivals; }
    public void setArrivals(List<ArrivalRowResponse> arrivals) { this.arrivals = arrivals; }
    public List<DashboardAlertResponse> getAlerts() { return alerts; }
    public void setAlerts(List<DashboardAlertResponse> alerts) { this.alerts = alerts; }
    public List<ArrivalRowResponse> getBalances() { return balances; }
    public void setBalances(List<ArrivalRowResponse> balances) { this.balances = balances; }

    /** Phần trăm villa đang vận hành có khách, làm tròn về số nguyên. */
    public int getOccupancyPercent() {
        return totalVillas == 0 ? 0 : Math.round(occupiedVillas * 100f / totalVillas);
    }

    /** Số khách hiện đang lưu trú tại resort. */
    public int getInHouseGuests() { return inHouseGuests; }
    public void setInHouseGuests(int inHouseGuests) { this.inHouseGuests = inHouseGuests; }
    /** Số villa Vacant và Clean, sẵn sàng giao cho khách. */
    public int getFreeVillas() { return freeVillas; }
    public void setFreeVillas(int freeVillas) { this.freeVillas = freeVillas; }
    public int getDirtyVillas() { return dirtyVillas; }
    public void setDirtyVillas(int dirtyVillas) { this.dirtyVillas = dirtyVillas; }
    public int getOutOfServiceVillas() { return outOfServiceVillas; }
    public void setOutOfServiceVillas(int outOfServiceVillas) { this.outOfServiceVillas = outOfServiceVillas; }
    /** Số booking vẫn đang chờ thanh toán. */
    public int getPendingBookings() { return pendingBookings; }
    public void setPendingBookings(int pendingBookings) { this.pendingBookings = pendingBookings; }
    /** Số khách dự kiến đến hôm nay nhưng chưa check-in. */
    public int getWaitingArrivals() { return waitingArrivals; }
    public void setWaitingArrivals(int waitingArrivals) { this.waitingArrivals = waitingArrivals; }
    /** Tỷ lệ lấp đầy của bảy đêm tiếp theo. */
    public List<CalendarDayResponse> getOutlook() { return outlook; }
    public void setOutlook(List<CalendarDayResponse> outlook) { this.outlook = outlook; }
}
