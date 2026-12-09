// Khai báo package để NetBeans xác định lớp này thuộc tầng nào.
package com.grandhaven.spa.support.dao;

// Nạp kiểu BigDecimal để dùng trong lớp này.
import java.math.BigDecimal;
// Nạp kiểu Connection để dùng trong lớp này.
import java.sql.Connection;
// Nạp kiểu PreparedStatement để dùng trong lớp này.
import java.sql.PreparedStatement;
// Nạp kiểu ResultSet để dùng trong lớp này.
import java.sql.ResultSet;
// Nạp kiểu SQLException để dùng trong lớp này.
import java.sql.SQLException;
// Nạp kiểu Statement để dùng trong lớp này.
import java.sql.Statement;
// Nạp kiểu Timestamp để dùng trong lớp này.
import java.sql.Timestamp;
// Nạp kiểu LocalDateTime để dùng trong lớp này.
import java.time.LocalDateTime;

/**
 * FolioLineItemDaoImpl — bản TẠM của {@code FolioLineItemDao} (Module 5), câu Q-CHARGE — chỉ INSERT.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine → [FolioLineItemDaoImpl].insertCharge() → DB (folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class FolioLineItemDaoImpl implements FolioLineItemDao {

    private static final String SQL_INSERT =
            // Thêm phần đọc, ghi hoặc tổng hợp sau vào câu SQL đang chuẩn bị: INSERT INTO folio_line_item (folio_id, charge_type, description, amount, charge_date, source_module).
            "INSERT INTO folio_line_item (folio_id, charge_type, description, amount, charge_date, source_module) "
            // Nối phần VALUES (?, ?, ?, ?, ?, ?) vào cùng câu SQL để DAO gửi xuống cơ sở dữ liệu.
            + "VALUES (?, ?, ?, ?, ?, ?)";

    @Override
    public int insertCharge(Connection conn, int folioId, String chargeType, String description, BigDecimal amount,
            // Khai báo biến chargeDate để giữ dữ liệu trung gian của bước này.
            LocalDateTime chargeDate, String sourceModule) throws SQLException {
        // BR-07: ghi phí vào folio của room_booking trên connection của transaction gọi tới (chỉ INSERT)
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            // Gán tham số SQL thứ 1 bằng mã folio dùng để xác định nhóm phí và khoản thu. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setInt(1, folioId);
            // Gán tham số SQL thứ 2 bằng chargeType. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setString(2, chargeType);
            // Gán tham số SQL thứ 3 bằng description. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setString(3, description);
            // Gán tham số SQL thứ 4 bằng số tiền giao dịch. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setBigDecimal(4, amount);
            // Gán tham số SQL thứ 5 bằng Timestamp.valueOf(chargeDate). Số thứ tự tính từ dấu ? đầu tiên.
            ps.setTimestamp(5, Timestamp.valueOf(chargeDate));
            // Gán tham số SQL thứ 6 bằng sourceModule. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setString(6, sourceModule);
            // Chạy lệnh ghi dữ liệu. Số trả về cho biết có bao nhiêu dòng bị tác động.
            ps.executeUpdate();
            // Đọc khóa được SQL Server sinh cho bản ghi vừa INSERT.
            try (ResultSet keys = ps.getGeneratedKeys()) {
                // Kiểm tra (!keys.next()) {. Chỉ chạy câu lệnh hoặc khối phía dưới khi biểu thức này đúng.
                if (!keys.next()) {
                    // Dừng luồng hiện tại và báo ngoại lệ với nội dung “No generated key for folio_line_item”.
                    throw new SQLException("No generated key for folio_line_item");
                }
                // Trả keys.getInt(1) về tầng gọi rồi kết thúc hàm ở nhánh này.
                return keys.getInt(1);
            }
        }
    }
}
