// Khai báo package để NetBeans xác định lớp này thuộc tầng nào.
package com.grandhaven.spa.support.dao;

// Nạp kiểu DbContext để dùng trong lớp này.
import com.grandhaven.util.DbContext;
// Nạp kiểu Connection để dùng trong lớp này.
import java.sql.Connection;
// Nạp kiểu PreparedStatement để dùng trong lớp này.
import java.sql.PreparedStatement;
// Nạp kiểu ResultSet để dùng trong lớp này.
import java.sql.ResultSet;
// Nạp kiểu SQLException để dùng trong lớp này.
import java.sql.SQLException;

/**
 * FolioDaoImpl — bản TẠM của {@code FolioDao} (Module 5), câu Q-FOLIO.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine → [FolioDaoImpl].findOpenByRoomBookingForUpdate() → DB (folio, UPDLOCK)
 *   ReceptionSpaServiceImpl → [FolioDaoImpl].findOpenByRoomBooking() → DB (folio)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class FolioDaoImpl implements FolioDao {

    private static final String SQL_FOLIO_LOCK =
            // Thêm phần đọc, ghi hoặc tổng hợp sau vào câu SQL đang chuẩn bị: SELECT f.folio_id FROM folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK).
            "SELECT f.folio_id FROM folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            // Giới hạn dữ liệu theo đoạn điều kiện SQL WHERE f.room_booking_id = ? AND f.folio_status = N'Open'.
            + "WHERE f.room_booking_id = ? AND f.folio_status = N'Open'";

    private static final String SQL_FOLIO =
            // Giới hạn dữ liệu theo đoạn điều kiện SQL SELECT f.folio_id FROM folio f WHERE f.room_booking_id = ? AND f.folio_status = N'Open'.
            "SELECT f.folio_id FROM folio f WHERE f.room_booking_id = ? AND f.folio_status = N'Open'";

    @Override
    public Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException {
        // BR-07: khoá UPDLOCK folio Open của room_booking trong cùng transaction trước khi ghi phí
        try (PreparedStatement ps = conn.prepareStatement(SQL_FOLIO_LOCK)) {
            // Gán tham số SQL thứ 1 bằng mã phòng đặt để tìm folio. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setInt(1, roomBookingId);
            // Gửi SELECT xuống SQL Server. Các dòng trả về nằm trong ResultSet để DAO đọc.
            try (ResultSet rs = ps.executeQuery()) {
                // Di chuyển đến dòng kết quả tiếp theo. False nghĩa là truy vấn không còn dòng để đọc.
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    @Override
    public Integer findOpenByRoomBooking(int roomBookingId) throws SQLException {
        // BR-07: chỉ đọc để hiển thị trạng thái folio, không khoá
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FOLIO)) {
            // Gán tham số SQL thứ 1 bằng mã phòng đặt để tìm folio. Số thứ tự tính từ dấu ? đầu tiên.
            ps.setInt(1, roomBookingId);
            // Gửi SELECT xuống SQL Server. Các dòng trả về nằm trong ResultSet để DAO đọc.
            try (ResultSet rs = ps.executeQuery()) {
                // Di chuyển đến dòng kết quả tiếp theo. False nghĩa là truy vấn không còn dòng để đọc.
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
}
