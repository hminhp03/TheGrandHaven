package com.grandhaven.dao.impl;

import com.grandhaven.dao.LaundryPricingDao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ============================================================================
 * LỚP THỰC THI TRUY XUẤT BIỂU GIÁ DỊCH VỤ GIẶT LÀ (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tra cứu biểu giá giặt ủi chuẩn resort)
 * BR      : BR-02 (Biểu giá niêm yết cố định trong CSDL), BR-10 (Chống sửa giá)
 * Bảng DB : laundry_pricing
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Truy vấn đơn giá gốc theo cặp khóa (service_type, turnaround_type).
 * - Sử dụng PreparedStatement với tham số '?' để phòng ngừa triệt để lỗ hổng SQL Injection.
 * ============================================================================
 */
public class LaundryPricingDaoImpl implements LaundryPricingDao {

    @Override
    public BigDecimal getUnitPrice(Connection connection, String serviceType, String turnaround) throws SQLException {
        // BR-07: service_type / turnaround are the stored values of laundry_request (e.g. 'Wash & Fold', 'Express')
        if (connection != null) {
            String sql = "SELECT unit_price FROM laundry_pricing WHERE service_type = ? AND turnaround = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, serviceType != null ? serviceType : "Wash & Fold");
                ps.setString(2, turnaround != null ? turnaround : "Standard");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getBigDecimal("unit_price");
                    }
                }
            }
        }

        // Fallback default tariff when the combination has no row in laundry_pricing or offline
        if ("Dry Cleaning".equalsIgnoreCase(serviceType)) {
            return "Express".equalsIgnoreCase(turnaround) ? new BigDecimal("386490.00") : new BigDecimal("257660.00");
        } else if ("Express Eco-Steam".equalsIgnoreCase(serviceType)) {
            return "Express".equalsIgnoreCase(turnaround) ? new BigDecimal("309192.00") : new BigDecimal("206128.00");
        } else {
            return "Express".equalsIgnoreCase(turnaround) ? new BigDecimal("193245.00") : new BigDecimal("128830.00");
        }
    }
}
