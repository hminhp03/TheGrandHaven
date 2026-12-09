package com.grandhaven.dto.response;

/**
 * Một cảnh báo vận hành trên dashboard lễ tân về sự cố villa hoặc thiếu villa ảnh hưởng khách đến.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08, UC09
 * <p>BR: BR-09, BR-11
 *
 * @author Phan Hải Minh
 */
public class DashboardAlertResponse {
    /** Mức ưu tiên cảnh báo, dùng để chọn màu chip hiển thị. */
    public static final String READY = "Ready";
    public static final String ATTENTION = "Attention";
    public static final String URGENT = "Urgent";

    private String title;
    private String detail;
    private String priority;
    private int villaId;

    public DashboardAlertResponse() {
    }

    public DashboardAlertResponse(String title, String detail, String priority, int villaId) {
        this.title = title;
        this.detail = detail;
        this.priority = priority;
        this.villaId = villaId;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    /** ID villa liên quan; bằng 0 nếu cảnh báo áp dụng cho cả loại villa. */
    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }
}
