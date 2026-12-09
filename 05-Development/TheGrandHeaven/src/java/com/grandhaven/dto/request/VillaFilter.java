package com.grandhaven.dto.request;

/**
 * Điều kiện tìm kiếm, lọc và phân trang villa vật lý trên bảng lễ tân/kho quản trị.
 *
 * <p>Layer: DTO Request
 * <p>Module: 1, 2
 * <p>UC: UC04, UC09
 * <p>BR: ADR-M2-006
 * @author TheGrandHaven Team
 */
public class VillaFilter {
    private String keyword;
    private Integer categoryId;
    private String frontDeskStatus;
    private String housekeepingStatus;
    private Boolean active = Boolean.TRUE;
    private int page = 1;
    private int pageSize = 20;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getFrontDeskStatus() { return frontDeskStatus; }
    public void setFrontDeskStatus(String frontDeskStatus) { this.frontDeskStatus = frontDeskStatus; }

    public String getHousekeepingStatus() { return housekeepingStatus; }
    public void setHousekeepingStatus(String housekeepingStatus) { this.housekeepingStatus = housekeepingStatus; }

    /** TRUE lấy villa đang vận hành; FALSE lấy villa ngừng khai thác; null lấy cả hai. */
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = Math.max(1, page); }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = Math.min(100, Math.max(1, pageSize)); }

    public boolean isFiltered() {
        return (keyword != null && !keyword.isBlank()) || categoryId != null
                || (frontDeskStatus != null && !frontDeskStatus.isBlank())
                || (housekeepingStatus != null && !housekeepingStatus.isBlank());
    }
}
