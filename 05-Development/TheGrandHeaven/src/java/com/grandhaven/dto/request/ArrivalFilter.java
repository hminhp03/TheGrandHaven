package com.grandhaven.dto.request;

import com.grandhaven.constant.ArrivalReadiness;

/**
 * Điều kiện tìm kiếm và lọc danh sách khách dự kiến đến.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public class ArrivalFilter {
    private String query;
    private ArrivalReadiness readiness;
    private Integer categoryId;
    private String group;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public ArrivalReadiness getReadiness() { return readiness; }
    public void setReadiness(ArrivalReadiness readiness) { this.readiness = readiness; }
    /** Tab danh sách đến: {@code waiting}, {@code checked} (đã nhận phòng) hoặc {@code payment} (còn thiếu cọc). */
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public boolean isFiltered() {
        return (query != null && !query.isBlank()) || readiness != null || categoryId != null
                || (group != null && !group.isBlank());
    }
}
