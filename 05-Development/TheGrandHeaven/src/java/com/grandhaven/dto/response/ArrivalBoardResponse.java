package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Danh sách khách dự kiến đến trong ngày cùng thống kê mức độ sẵn sàng tính trên toàn bộ lượt đến.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public class ArrivalBoardResponse {
    private LocalDate date;
    private List<ArrivalRowResponse> rows = new ArrayList<>();
    private int total;
    private int ready;
    private int inReview;
    private int depositDue;
    private int balanceDue;
    private int villaHold;
    private int checkedIn;
    private int waitlisted;

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public List<ArrivalRowResponse> getRows() { return rows; }
    public void setRows(List<ArrivalRowResponse> rows) { this.rows = rows; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public int getReady() { return ready; }
    public void setReady(int ready) { this.ready = ready; }
    public int getInReview() { return inReview; }
    public void setInReview(int inReview) { this.inReview = inReview; }
    public int getDepositDue() { return depositDue; }
    public void setDepositDue(int depositDue) { this.depositDue = depositDue; }
    public int getBalanceDue() { return balanceDue; }
    public void setBalanceDue(int balanceDue) { this.balanceDue = balanceDue; }
    public int getVillaHold() { return villaHold; }
    public void setVillaHold(int villaHold) { this.villaHold = villaHold; }
    public int getCheckedIn() { return checkedIn; }
    public void setCheckedIn(int checkedIn) { this.checkedIn = checkedIn; }
    public int getWaitlisted() { return waitlisted; }
    public void setWaitlisted(int waitlisted) { this.waitlisted = waitlisted; }

    /** Khách chưa check-in đã đóng cọc, gồm trạng thái sẵn sàng, đang rà soát, còn nợ hoặc chờ villa. */
    public int getWaiting() { return total - checkedIn - depositDue; }
}
