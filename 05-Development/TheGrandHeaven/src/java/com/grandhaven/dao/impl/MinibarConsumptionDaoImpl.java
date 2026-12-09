package com.grandhaven.dao.impl;

import com.grandhaven.constant.AncillaryCategory;
import com.grandhaven.dao.MinibarConsumptionDao;
import com.grandhaven.dto.response.MinibarHistoryView;
import com.grandhaven.model.MinibarConsumption;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * LỚP THỰC THI TRUY XUẤT DỮ LIỆU TIÊU THỤ MINIBAR (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích phòng tiêu hao)
 * BR      : BR-02 (Bảng giá chuẩn DB), BR-07 (Đẩy phí vào Folio), BR-10 (Kiểm kê định kỳ & Check-out)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chịu trách nhiệm lưu trữ và truy vấn các dòng tiêu thụ thực tế của khách vào bảng `minibar_consumption`.
 * - Tương tác an toàn với SQL Server qua 100% PreparedStatement và Batch Execution (xử lý theo lô).
 * - Sử dụng khóa bi quan `WITH (UPDLOCK, HOLDLOCK)` khi tìm kiếm theo `submission_id`
 *   để ngăn ngừa hoàn toàn tình trạng nộp trùng lặp (Double Submit / Idempotency Guard).
 * - Lưu vết liên kết trực tiếp với dòng hóa đơn `folio_line_item_id` của Lễ tân để đối soát tài chính.
 * ============================================================================
 */
public class MinibarConsumptionDaoImpl implements MinibarConsumptionDao {
    /**
     * Câu lệnh SQL tìm kiếm các bản ghi tiêu thụ theo mã nộp duy nhất (submissionId).
     * Áp dụng khóa bi quan UPDLOCK và HOLDLOCK để bảo đảm tính tuần tự (Serializability) trong Transaction.
     */
    private static final String SELECT_BY_SUBMISSION =
            "SELECT consumption_id, room_booking_id, item_code, item_name, item_category, "
                    + "quantity, unit_price, recorded_at, recorded_by_account_id, submission_id, billing_status, folio_line_item_id "
                    + "FROM minibar_consumption WITH (UPDLOCK, HOLDLOCK) "
                    + "WHERE submission_id = ? ORDER BY consumption_id";

    /**
     * Tìm kiếm bản ghi kiểm kê minibar theo mã submissionId trong ngữ cảnh Transaction hiện tại
     */
    @Override
    public List<MinibarConsumption> findBySubmission(
            Connection connection, UUID submissionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_SUBMISSION)) {
            statement.setObject(1, submissionId);
            try (ResultSet result = statement.executeQuery()) {
                return mapRows(result);
            }
        }
    }

    /**
     * Tìm kiếm bản ghi kiểm kê theo submissionId độc lập (tự lấy connection từ Pool)
     */
    @Override
    public List<MinibarConsumption> findBySubmission(UUID submissionId) throws SQLException {
        try (Connection connection = DbContext.getConnection()) {
            return findBySubmission(connection, submissionId);
        }
    }

    /**
     * Lấy toàn bộ lịch sử các lần tiêu thụ minibar trong suốt đợt lưu trú của khách (theo roomBookingId)
     */
    @Override
    public List<MinibarConsumption> findByRoomBookingId(int roomBookingId) throws SQLException {
        String sql = "SELECT consumption_id, room_booking_id, item_code, item_name, "
                + "item_category, quantity, unit_price, recorded_at, recorded_by_account_id, submission_id, "
                + "billing_status, folio_line_item_id FROM minibar_consumption WHERE room_booking_id = ? "
                + "ORDER BY recorded_at DESC, consumption_id DESC";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomBookingId);
            try (ResultSet result = statement.executeQuery()) {
                return mapRows(result);
            }
        }
    }

    /**
     * Lấy danh sách các lượt kiểm kê tiêu thụ minibar gần đây trên toàn resort (hiển thị trên màn hình buồng phòng)
     */
    @Override
    public List<MinibarHistoryView> findRecentConsumptions(int limit) throws SQLException {
        int safeLimit = limit <= 0 ? 20 : Math.min(limit, 100);
        String sql = "SELECT TOP (?) mc.item_name, mc.item_category, mc.quantity, mc.recorded_at, "
                + "mc.billing_status, v.villa_number, mc.submission_id "
                + "FROM minibar_consumption mc "
                + "LEFT JOIN room_booking rb ON rb.room_booking_id = mc.room_booking_id "
                + "LEFT JOIN villa v ON v.villa_id = rb.villa_id "
                + "ORDER BY mc.recorded_at DESC, mc.consumption_id DESC";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, safeLimit);
            try (ResultSet result = statement.executeQuery()) {
                List<MinibarHistoryView> list = new ArrayList<>();
                while (result.next()) {
                    Timestamp recordedAt = result.getTimestamp("recorded_at");
                    Object subObj = result.getObject("submission_id");
                    UUID submissionId = subObj instanceof UUID ? (UUID) subObj
                            : subObj == null ? null : UUID.fromString(subObj.toString());
                    list.add(new MinibarHistoryView(
                            result.getString("item_name"),
                            result.getString("item_category"),
                            result.getInt("quantity"),
                            recordedAt == null ? null : recordedAt.toLocalDateTime(),
                            result.getString("billing_status"),
                            result.getString("villa_number"),
                            submissionId));
                }
                return list;
            }
        }
    }

    /**
     * Thêm hàng loạt (Batch Insert) các dòng tiêu thụ minibar vào bảng minibar_consumption trong một lần giao tiếp CSDL.
     * Tối ưu hóa hiệu năng mạng (Network Round-Trip) thay vì gọi từng lệnh INSERT riêng lẻ.
     */
    @Override
    public int[] insertQuantities(Connection connection, List<MinibarConsumption> rows)
            throws SQLException {
        String sql = "INSERT INTO minibar_consumption "
                + "(room_booking_id, item_code, item_name, item_category, quantity, unit_price, recorded_at, "
                + "recorded_by_account_id, submission_id, billing_status, folio_line_item_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (MinibarConsumption row : rows) {
                statement.setInt(1, row.getRoomBookingId());
                statement.setString(2, row.getItemCode());
                statement.setString(3, row.getItemName());
                statement.setString(4, row.getItemCategory().toDbValue());
                statement.setInt(5, row.getQuantity());
                // Sử dụng kiểu DECIMAL chuẩn cho tiền tệ trong SQL Server
                if (row.getUnitPrice() != null) {
                    statement.setBigDecimal(6, row.getUnitPrice());
                } else {
                    statement.setNull(6, Types.DECIMAL);
                }
                statement.setTimestamp(7, Timestamp.valueOf(row.getRecordedAt()));
                statement.setInt(8, row.getRecordedByAccountId());
                statement.setObject(9, row.getSubmissionId());
                statement.setString(10, row.getBillingStatus() != null ? row.getBillingStatus() : "Billed");
                // Khóa ngoại liên kết trực tiếp với dòng chi phí trên hóa đơn Folio
                if (row.getFolioLineItemId() != null && row.getFolioLineItemId() > 0) {
                    statement.setInt(11, row.getFolioLineItemId());
                } else {
                    statement.setNull(11, Types.INTEGER);
                }
                // Thêm vào hàng đợi thực thi theo lô
                statement.addBatch();
            }
            // Thực thi toàn bộ danh sách bản ghi cùng một lúc
            return statement.executeBatch();
        }
    }

    /**
     * Tiện ích chuyển đổi (Object-Relational Mapping thủ công) từ con trỏ ResultSet sang danh sách Model MinibarConsumption
     */
    private List<MinibarConsumption> mapRows(ResultSet result) throws SQLException {
        List<MinibarConsumption> rows = new ArrayList<>();
        while (result.next()) {
            MinibarConsumption row = new MinibarConsumption();
            row.setConsumptionId(result.getInt("consumption_id"));
            row.setRoomBookingId(result.getInt("room_booking_id"));
            row.setItemCode(result.getString("item_code"));
            row.setItemName(result.getString("item_name"));
            row.setItemCategory(AncillaryCategory.fromDbValue(result.getString("item_category")));
            row.setQuantity(result.getInt("quantity"));
            row.setUnitPrice(result.getBigDecimal("unit_price"));
            Timestamp recordedAt = result.getTimestamp("recorded_at");
            row.setRecordedAt(recordedAt == null ? null : recordedAt.toLocalDateTime());
            row.setRecordedByAccountId(result.getInt("recorded_by_account_id"));
            Object submission = result.getObject("submission_id");
            row.setSubmissionId(submission instanceof UUID ? (UUID) submission
                    : submission == null ? null : UUID.fromString(submission.toString()));
            row.setBillingStatus(result.getString("billing_status"));
            int folioLineItemId = result.getInt("folio_line_item_id");
            row.setFolioLineItemId(result.wasNull() ? null : folioLineItemId);
            rows.add(row);
        }
        return rows;
    }
}
