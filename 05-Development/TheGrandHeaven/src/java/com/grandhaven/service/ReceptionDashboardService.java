package com.grandhaven.service;

import com.grandhaven.dto.response.ReceptionCalendarResponse;
import com.grandhaven.dto.response.ReceptionDashboardResponse;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Hợp đồng Service cho dashboard lễ tân: chỉ số trong ngày, hàng đợi khách đến, cảnh báo villa và khoản phải thu.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08, UC09
 * <p>BR: BR-03, BR-11
 *
 * @author Phan Hải Minh
 */
public interface ReceptionDashboardService {

    /** Tổng hợp dashboard của một ngày vận hành; không đưa dữ liệu sức khỏe/chế độ ăn vào (BR-03). */
    ReceptionDashboardResponse getDashboard(LocalDate date) throws SQLException;

    /**
     * Lịch nhận/trả phòng theo tháng ({@code view = month}) hoặc tuần ({@code view = week}),
     * lấy ngày {@code anchor} làm mốc và hiển thị khách của {@code selected} (mặc định hôm nay).
     */
    ReceptionCalendarResponse getCalendar(String view, LocalDate anchor, LocalDate selected) throws SQLException;
}
