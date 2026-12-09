package com.grandhaven.dao;

import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.dto.response.LaundryTicketResponse;
import com.grandhaven.model.LaundryRequest;
import com.grandhaven.model.LaundryRequestItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * GIAO DIỆN QUẢN LÝ PHIẾU YÊU CẦU GIẶT LÀ (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Ghi nhận và bàn giao giặt ủi)
 * BR      : BR-07 (Hạch toán Folio), BR-02 (Tính bất biến của hóa đơn), BR-03 (Phân quyền)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa các phương thức thao tác bảng 'laundry_request' và 'laundry_request_item'.
 * - Quản lý vòng đời dịch vụ: Tiếp nhận (Processing) -> Bàn giao (Delivered).
 * - Sử dụng khóa tự sinh (Generated Keys) và Batch Insert nhằm tối ưu hiệu năng I/O.
 * ============================================================================
 */
public interface LaundryRequestDao {
    LaundryRequest findBySubmission(Connection connection, UUID submissionId) throws SQLException;
    LaundryRequest findBySubmission(UUID submissionId) throws SQLException;
    int insertQuantities(Connection connection, LaundryRequest request,
            List<LaundryRequestItem> items) throws SQLException;
    List<LaundryRequestItem> findItems(int laundryId) throws SQLException;
    List<LaundryRequestItem> findItems(Connection connection, int laundryId) throws SQLException;
    List<LaundryTicketResponse> findTickets(Integer villaId, LaundryStatus status)
            throws SQLException;
    LaundryTicketResponse findTicketById(int laundryId) throws SQLException;
    LaundryTicketResponse findTicketById(Connection connection, int laundryId) throws SQLException;
    int markDelivered(Connection connection, int laundryId, int accountId, LocalDateTime at)
            throws SQLException;
}
