package com.grandhaven.dto.request;

import java.time.LocalDate;

/**
 * Điều kiện tìm kiếm và lọc sổ booking tại quầy lễ tân.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class BookingSearchRequest {
    public static final int PAGE_SIZE = 10;

    private String query;
    /** Trạng thái booking; null nghĩa là lấy mọi trạng thái. */
    private String status;
    private Integer categoryId;
    /** Kỳ lưu trú giao với khoảng [from, to]; mỗi mốc có thể để null. */
    private LocalDate from;
    private LocalDate to;
    private int page = 1;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public LocalDate getFrom() { return from; }
    public void setFrom(LocalDate from) { this.from = from; }
    public LocalDate getTo() { return to; }
    public void setTo(LocalDate to) { this.to = to; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = Math.max(1, page); }

    public boolean isFiltered() {
        return (query != null && !query.isBlank()) || (status != null && !status.isBlank())
                || categoryId != null || from != null || to != null;
    }
}
