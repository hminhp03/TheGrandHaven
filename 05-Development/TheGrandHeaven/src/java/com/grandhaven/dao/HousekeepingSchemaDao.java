package com.grandhaven.dao;

import com.grandhaven.util.HousekeepingCapabilities;
import java.sql.SQLException;

/**
 * ============================================================================
 * GIAO DIỆN THĂM DÒ NĂNG LỰC VÀ SCHEMA DỮ LIỆU (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27, UC28, UC29, UC30
 * BR      : Data BR #11, Data BR #14 (Kiểm thử tương thích Schema)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Thăm dò cấu trúc cơ sở dữ liệu khi khởi động nhằm xác định các tính năng được hỗ trợ.
 * - Đảm bảo hệ thống vận hành an toàn và tương thích ngược với các phiên bản cơ sở dữ liệu khác nhau.
 * ============================================================================
 */
public interface HousekeepingSchemaDao {
    HousekeepingCapabilities probe() throws SQLException;
}
