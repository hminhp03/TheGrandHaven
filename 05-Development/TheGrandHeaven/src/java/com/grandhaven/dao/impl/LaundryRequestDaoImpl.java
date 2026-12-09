package com.grandhaven.dao.impl;

import com.grandhaven.constant.GarmentCategory;
import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import com.grandhaven.dao.LaundryPricingDao;
import com.grandhaven.dao.LaundryRequestDao;
import java.math.BigDecimal;
import com.grandhaven.dto.response.GarmentLine;
import com.grandhaven.dto.response.LaundryTicketResponse;
import com.grandhaven.model.LaundryRequest;
import com.grandhaven.model.LaundryRequestItem;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ============================================================================
 * LỚP THỰC THI TRUY XUẤT DỮ LIỆU DỊCH VỤ GIẶT LÀ (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tiếp nhận và lưu trữ phiếu giặt là, kết nối Folio thanh toán)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-07 (Đẩy tự động chi phí vào Folio Module 5),
 *           BR-10 (Chống gian lận sửa giá tiền)
 * Bảng DB : laundry_request, laundry_request_item, folio_line_item
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Thực hiện các câu lệnh PreparedStatement thuần túy (TUYỆT ĐỐI KHÔNG NỐI CHUỖI):
 *   1. insertQuantities: Lưu phiếu cha laundry_request và danh sách con laundry_request_item
 *      trong cùng Transaction Connection.
 *   2. findBySubmission: Tra cứu theo UUID submissionId phục vụ kiểm tra chống trùng lặp (Idempotency).
 *   3. findTicketById: Truy vấn JOIN giữa laundry_request và laundry_request_item để hiển thị phiếu đầy đủ.
 *   4. updateStatus: Cập nhật trạng thái DELIVERED khi nhân viên đã giao trả đồ sạch cho khách.
 * ============================================================================
 */
public class LaundryRequestDaoImpl implements LaundryRequestDao {

    private static final Logger LOGGER = Logger.getLogger(LaundryRequestDaoImpl.class.getName());
    @Override
    public LaundryRequest findBySubmission(Connection connection, UUID submissionId)
            throws SQLException {
        String sql = "SELECT laundry_id, room_booking_id, item_count, total_charge, service_type, turnaround, "
                + "requested_at, status, recorded_by_account_id, delivered_at, "
                + "delivered_by_account_id, submission_id, billing_status, folio_line_item_id "
                + "FROM laundry_request WITH (UPDLOCK, HOLDLOCK) WHERE submission_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, submissionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRequest(result) : null;
            }
        }
    }

    @Override
    public LaundryRequest findBySubmission(UUID submissionId) throws SQLException {
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT laundry_id, room_booking_id, item_count, total_charge, service_type, turnaround, "
                        + "requested_at, status, recorded_by_account_id, delivered_at, "
                        + "delivered_by_account_id, submission_id, billing_status, folio_line_item_id "
                        + "FROM laundry_request WHERE submission_id = ?")) {
            statement.setObject(1, submissionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRequest(result) : null;
            }
        }
    }

    @Override
    // BR-07: Lưu trữ yêu cầu giặt là (Header) và chi tiết trang phục (Items) vào cơ sở dữ liệu trong cùng Connection transaction
    public int insertQuantities(
            Connection connection, LaundryRequest request, List<LaundryRequestItem> items)
            throws SQLException {
        // Bước 1: Chuẩn bị câu lệnh chèn bản ghi cha (laundry_request header) với RETURN_GENERATED_KEYS để lấy ID tự sinh
        String parentSql = "INSERT INTO laundry_request "
                + "(room_booking_id, item_count, total_charge, service_type, turnaround, requested_at, status, "
                + "recorded_by_account_id, submission_id, billing_status, folio_line_item_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, N'Processing', ?, ?, ?, ?)";
        int laundryId;
        try (PreparedStatement statement = connection.prepareStatement(
                parentSql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, request.getRoomBookingId());
            statement.setInt(2, request.getItemCount());
            if (request.getTotalCharge() != null) {
                statement.setBigDecimal(3, request.getTotalCharge());
            } else {
                statement.setNull(3, Types.DECIMAL);
            }
            statement.setString(4, request.getServiceType().toDbValue());
            statement.setString(5, request.getTurnaround().toDbValue());
            statement.setTimestamp(6, Timestamp.valueOf(request.getRequestedAt()));
            statement.setInt(7, request.getRecordedByAccountId());
            statement.setObject(8, request.getSubmissionId());
            statement.setString(9, request.getBillingStatus() != null ? request.getBillingStatus() : "Billed");
            if (request.getFolioLineItemId() != null && request.getFolioLineItemId() > 0) {
                statement.setInt(10, request.getFolioLineItemId());
            } else {
                statement.setNull(10, Types.INTEGER);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Laundry insert returned no identity");
                }
                laundryId = keys.getInt(1);
            }
        }
        // Bước 2: Chèn danh sách chi tiết các mặt hàng giặt ủi (laundry_request_item) sử dụng JDBC Batch Insert
        // Tối ưu hóa hiệu năng I/O mạng bằng cách gộp tất cả các dòng vào 1 round-trip gửi đến SQL Server
        String lineSql = "INSERT INTO laundry_request_item (laundry_id, garment_category, quantity) "
                + "VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(lineSql)) {
            for (LaundryRequestItem item : items) {
                statement.setInt(1, laundryId);
                statement.setString(2, item.getGarmentCategory().toDbValue());
                statement.setInt(3, item.getQuantity());
                statement.addBatch();
            }
            statement.executeBatch(); // Thực thi toàn bộ batch trong transaction
        }
        return laundryId;
    }

    @Override
    public List<LaundryRequestItem> findItems(int laundryId) throws SQLException {
        try (Connection connection = DbContext.getConnection()) {
            return findItems(connection, laundryId);
        }
    }

    @Override
    public List<LaundryRequestItem> findItems(Connection connection, int laundryId)
            throws SQLException {
        String sql = "SELECT laundry_item_id, laundry_id, garment_category, quantity "
                + "FROM laundry_request_item WHERE laundry_id = ? ORDER BY garment_category";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, laundryId);
            try (ResultSet result = statement.executeQuery()) {
                List<LaundryRequestItem> items = new ArrayList<>();
                while (result.next()) {
                    LaundryRequestItem item = new LaundryRequestItem();
                    item.setLaundryItemId(result.getInt("laundry_item_id"));
                    item.setLaundryId(result.getInt("laundry_id"));
                    item.setGarmentCategory(
                            GarmentCategory.fromDbValue(result.getString("garment_category")));
                    item.setQuantity(result.getInt("quantity"));
                    items.add(item);
                }
                return Collections.unmodifiableList(items);
            }
        }
    }

    @Override
    public List<LaundryTicketResponse> findTickets(Integer villaId, LaundryStatus status)
            throws SQLException {
        StringBuilder sql = new StringBuilder(ticketSelect()).append("WHERE 1 = 1 ");
        if (villaId != null) {
            sql.append("AND rb.villa_id = ? ");
        }
        if (status != null) {
            sql.append("AND lr.status = ? ");
        }
        sql.append("ORDER BY CASE lr.status WHEN N'Processing' THEN 0 ELSE 1 END, lr.requested_at");
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (villaId != null) {
                statement.setInt(parameter++, villaId);
            }
            if (status != null) {
                statement.setString(parameter, status.toDbValue());
            }
            List<LaundryTicketResponse> tickets = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tickets.add(mapTicket(result));
                }
            }
            for (LaundryTicketResponse ticket : tickets) {
                attachItems(connection, ticket);
            }
            return Collections.unmodifiableList(tickets);
        }
    }

    @Override
    public LaundryTicketResponse findTicketById(int laundryId) throws SQLException {
        try (Connection connection = DbContext.getConnection()) {
            return findTicketById(connection, laundryId);
        }
    }

    @Override
    public LaundryTicketResponse findTicketById(Connection connection, int laundryId)
            throws SQLException {
        String sql = ticketSelect() + "WHERE lr.laundry_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, laundryId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                LaundryTicketResponse ticket = mapTicket(result);
                attachItems(connection, ticket);
                return ticket;
            }
        }
    }

    @Override
    public int markDelivered(
            Connection connection, int laundryId, int accountId, java.time.LocalDateTime at)
            throws SQLException {
        String sql = "UPDATE laundry_request SET status = N'Delivered', delivered_at = ?, "
                + "delivered_by_account_id = ? WHERE laundry_id = ? AND status = N'Processing'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(at));
            statement.setInt(2, accountId);
            statement.setInt(3, laundryId);
            return statement.executeUpdate();
        }
    }

    private String ticketSelect() {
        return "SELECT lr.laundry_id, lr.room_booking_id, v.villa_number, lr.item_count, "
                + "lr.total_charge, lr.billing_status, lr.folio_line_item_id, "
                + "lr.service_type, lr.turnaround, lr.status, lr.requested_at, lr.delivered_at, "
                + "rec.full_name AS recorder_name, dlv.full_name AS deliverer_name "
                + "FROM laundry_request lr JOIN room_booking rb "
                + "ON rb.room_booking_id = lr.room_booking_id "
                + "JOIN villa v ON v.villa_id = rb.villa_id "
                + "JOIN account rec ON rec.account_id = lr.recorded_by_account_id "
                + "LEFT JOIN account dlv ON dlv.account_id = lr.delivered_by_account_id ";
    }

    private LaundryRequest mapRequest(ResultSet result) throws SQLException {
        LaundryRequest request = new LaundryRequest();
        request.setLaundryId(result.getInt("laundry_id"));
        request.setRoomBookingId(result.getInt("room_booking_id"));
        request.setItemCount(result.getInt("item_count"));
        request.setTotalCharge(result.getBigDecimal("total_charge"));
        request.setServiceType(LaundryServiceType.fromDbValue(result.getString("service_type")));
        request.setTurnaround(LaundryTurnaround.fromDbValue(result.getString("turnaround")));
        Timestamp requested = result.getTimestamp("requested_at");
        request.setRequestedAt(requested == null ? null : requested.toLocalDateTime());
        request.setStatus(LaundryStatus.fromDbValue(result.getString("status")));
        request.setRecordedByAccountId(result.getInt("recorded_by_account_id"));
        Timestamp delivered = result.getTimestamp("delivered_at");
        request.setDeliveredAt(delivered == null ? null : delivered.toLocalDateTime());
        int deliveredBy = result.getInt("delivered_by_account_id");
        request.setDeliveredByAccountId(result.wasNull() ? null : deliveredBy);
        Object submission = result.getObject("submission_id");
        request.setSubmissionId(submission instanceof UUID ? (UUID) submission
                : submission == null ? null : UUID.fromString(submission.toString()));
        request.setBillingStatus(result.getString("billing_status"));
        int folioLineItemId = result.getInt("folio_line_item_id");
        request.setFolioLineItemId(result.wasNull() ? null : folioLineItemId);
        return request;
    }

    private LaundryTicketResponse mapTicket(ResultSet result) throws SQLException {
        LaundryTicketResponse ticket = new LaundryTicketResponse();
        int laundryId = result.getInt("laundry_id");
        ticket.setLaundryId(laundryId);
        ticket.setTicketCode(String.format(java.util.Locale.ROOT, "LR-%06d", laundryId));
        ticket.setVillaNumber(result.getString("villa_number"));
        ticket.setItemCount(result.getInt("item_count"));
        ticket.setTotalCharge(result.getBigDecimal("total_charge"));
        ticket.setBillingStatus(result.getString("billing_status"));
        int folioLineItemId = result.getInt("folio_line_item_id");
        ticket.setFolioLineItemId(result.wasNull() ? null : folioLineItemId);
        ticket.setServiceType(LaundryServiceType.fromDbValue(result.getString("service_type")));
        ticket.setTurnaround(LaundryTurnaround.fromDbValue(result.getString("turnaround")));
        ticket.setStatus(LaundryStatus.fromDbValue(result.getString("status")));
        Timestamp requested = result.getTimestamp("requested_at");
        ticket.setRequestedAt(requested == null ? null : requested.toLocalDateTime());
        Timestamp delivered = result.getTimestamp("delivered_at");
        ticket.setDeliveredAt(delivered == null ? null : delivered.toLocalDateTime());
        ticket.setRecorderName(result.getString("recorder_name"));
        ticket.setDelivererName(result.getString("deliverer_name"));
        return ticket;
    }

    private void attachItems(Connection connection, LaundryTicketResponse ticket)
            throws SQLException {
        BigDecimal baseTariff = null;
        try {
            LaundryPricingDao pricingDao = new LaundryPricingDaoImpl();
            baseTariff = pricingDao.getUnitPrice(connection,
                    ticket.getServiceType() != null ? ticket.getServiceType().toDbValue() : "Wash & Fold",
                    ticket.getTurnaround() != null ? ticket.getTurnaround().toDbValue() : "Standard");
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "M6: could not read the laundry turnaround", ex);
        }
        List<GarmentLine> items = new ArrayList<>();
        for (LaundryRequestItem item : findItems(connection, ticket.getLaundryId())) {
            BigDecimal unitPrice = baseTariff != null
                    ? baseTariff.multiply(item.getGarmentCategory().getPriceMultiplier())
                    : null;
            BigDecimal subtotal = unitPrice != null
                    ? unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                    : null;
            items.add(new GarmentLine(item.getGarmentCategory(), item.getQuantity(), unitPrice, subtotal));
        }
        ticket.setItems(Collections.unmodifiableList(items));
    }
}
