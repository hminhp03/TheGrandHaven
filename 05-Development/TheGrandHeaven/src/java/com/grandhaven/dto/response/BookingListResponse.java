package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Một trang sổ booking tại quầy cùng số lượng từng trạng thái của toàn bộ kết quả lọc.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class BookingListResponse {
    private List<ArrivalRowResponse> rows = new ArrayList<>();
    private int total;
    private List<ArrivalRowResponse> arrivingToday = new ArrayList<>();
    private int page = 1;
    private int pageCount = 1;
    private int pageSize;
    private int all;
    private int pending;
    private int confirmed;
    private int checkedIn;
    private int checkedOut;
    private int cancelled;
    private int noShow;

    public List<ArrivalRowResponse> getRows() { return rows; }
    public void setRows(List<ArrivalRowResponse> rows) { this.rows = rows; }
    /** Khách dự kiến đến hôm nay chưa check-in; không phụ thuộc các điều kiện lọc. */
    public List<ArrivalRowResponse> getArrivingToday() { return arrivingToday; }
    public void setArrivingToday(List<ArrivalRowResponse> arrivingToday) { this.arrivingToday = arrivingToday; }
    /** Các booking khớp tất cả bộ lọc, bao gồm cả trạng thái. */
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    /** Bộ đếm trạng thái bỏ qua bộ lọc trạng thái để các tab vẫn hiển thị số lượng tương ứng. */
    public int getAll() { return all; }
    public void setAll(int all) { this.all = all; }
    public int getPending() { return pending; }
    public void setPending(int pending) { this.pending = pending; }
    public int getConfirmed() { return confirmed; }
    public void setConfirmed(int confirmed) { this.confirmed = confirmed; }
    public int getCheckedIn() { return checkedIn; }
    public void setCheckedIn(int checkedIn) { this.checkedIn = checkedIn; }
    public int getCheckedOut() { return checkedOut; }
    public void setCheckedOut(int checkedOut) { this.checkedOut = checkedOut; }
    public int getCancelled() { return cancelled; }
    public void setCancelled(int cancelled) { this.cancelled = cancelled; }
    public int getNoShow() { return noShow; }
    public void setNoShow(int noShow) { this.noShow = noShow; }

    public int getFirstIndex() { return total == 0 ? 0 : (page - 1) * pageSize + 1; }
    public int getLastIndex() { return (page - 1) * pageSize + rows.size(); }
    public boolean isHasPrevious() { return page > 1; }
    public boolean isHasNext() { return page < pageCount; }
}
