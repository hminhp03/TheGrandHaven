package com.grandhaven.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * ============================================================================
 * GIAO DIỆN BẢNG GIÁ VÀ ĐỊNH MỨC GIẶT LÀ (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Ghi nhận dịch vụ giặt ủi)
 * BR      : BR-07 (Tự động hạch toán Folio), Data BR #14 (Chống giả mạo đơn giá)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Truy xuất bảng giá niêm yết từ cơ sở dữ liệu làm Nguồn chuẩn duy nhất (Single Source of Truth).
 * - Tuyệt đối không tin cậy đơn giá do client gửi lên, phòng chống Parameter Tampering.
 * ============================================================================
 */
public interface LaundryPricingDao {
    BigDecimal getUnitPrice(Connection connection, String serviceType, String turnaround) throws SQLException;
}
