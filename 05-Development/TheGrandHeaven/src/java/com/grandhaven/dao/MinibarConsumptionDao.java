package com.grandhaven.dao;

import com.grandhaven.dto.response.MinibarHistoryView;
import com.grandhaven.model.MinibarConsumption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * GIAO DIỆN QUẢN LÝ TIÊU DÙNG MINIBAR (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Kiểm tra và ghi nhận tiêu dùng Minibar)
 * BR      : BR-07 (Tự động ghi nhận Folio), BR-02 (Không ghi đè dữ liệu tài chính)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý lịch sử tiêu dùng Minibar trong bảng 'minibar_consumption'.
 * - Kiểm tra trùng lặp thông qua khóa lũy nghiệm UUID 'submission_id' (Idempotency Key).
 * - Liên kết trực tiếp dòng hóa đơn phụ thu (folio_line_item_id) theo thời gian thực.
 * ============================================================================
 */
public interface MinibarConsumptionDao {
    List<MinibarConsumption> findBySubmission(Connection connection, UUID submissionId)
            throws SQLException;
    List<MinibarConsumption> findBySubmission(UUID submissionId) throws SQLException;
    List<MinibarConsumption> findByRoomBookingId(int roomBookingId) throws SQLException;
    List<MinibarHistoryView> findRecentConsumptions(int limit) throws SQLException;
    int[] insertQuantities(Connection connection, List<MinibarConsumption> rows)
            throws SQLException;
}
