package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.response.DashboardItem;
import java.util.List;

/**
 * ============================================================================
 * ĐỐI TƯỢNG TRÌNH DIỄN LÀN CÔNG VIỆC TRÊN BẢNG KANBAN (VIEW HELPER DTO)
 * ============================================================================
 * Layer   : View Helper DTO
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban Buồng phòng)
 * BR      : BR-08 (Hiển thị phân làn trực quan)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Gom nhóm và định dạng danh sách công việc theo từng làn (My Tasks, Queue, Waiting Checkout, Locked).
 * - Truyền tải dữ liệu an toàn từ Controller sang View JSP qua request attribute.
 * ============================================================================
 */
public final class DashboardLaneView {
    private final String title;
    private final List<DashboardItem> items;

    public DashboardLaneView(String title, List<DashboardItem> items) {
        this.title = title;
        this.items = items;
    }

    public String getTitle() { return title; }
    public List<DashboardItem> getItems() { return items; }
}
