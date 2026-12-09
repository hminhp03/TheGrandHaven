package com.grandhaven.constant;

/**
 * ============================================================================
 * CÁC LÀN TRÊN BẢNG ĐIỀU KHIỂN KANBAN (DOMAIN VIEW ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban Buồng phòng)
 * BR      : BR-08 (Giao diện trực quan hóa trạng thái dọn phòng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa 4 cột hiển thị: MY_TASKS (Của tôi), QUEUE (Hàng đợi chờ nhận), WAITING_CHECKOUT (Chờ khách trả phòng), LOCKED (Bị khóa bảo trì).
 * - Giúp người giám sát và nhân viên có cái nhìn toàn cảnh trực quan về tình hình vận hành của resort.
 * ============================================================================
 */
public enum DashboardLane {
    MY_TASKS,
    QUEUE,
    WAITING_CHECKOUT,
    LOCKED
}
