package com.grandhaven.dto.request;

/**
 * Gói tham số truy vấn để tìm kiếm các gói nghỉ dưỡng.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC06
 * BR: Không có
 * @author Phan Hải Minh
 */
public class PackageSearchQuery {
    private String goal;
    private String keyword;

    public PackageSearchQuery() {}

    public PackageSearchQuery(String goal, String keyword) {
        this.goal = goal;
        this.keyword = keyword;
    }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
