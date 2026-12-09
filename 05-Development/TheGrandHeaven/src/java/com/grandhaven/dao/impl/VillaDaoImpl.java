/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
 * VAI TRÒ: DAOImpl: JDBC/SQL trả ResultSet -> Model/DTO hoặc kết quả ghi về Service.
 *
 * [M5 3 - GIẢI THÍCH CODE]
 *
 * CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
 * BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.
 *
 * [M5 4 - FILE VÀ HÀM MỞ TIẾP]
 *
 * CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
 * dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.
 *
 * --------------------------------------------------------------------------
 */
/*
 * [M5 - HƯỚNG DẪN TÌM CODE KHI BẢO VỆ]
 * FILE       : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm updateStatusForCheckout.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao.impl;

import com.grandhaven.dao.VillaDao;
import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.response.EligibleVillaResponse;
import com.grandhaven.dto.response.VillaBoardResponse;
import com.grandhaven.dto.response.VillaHistoryRowResponse;
import com.grandhaven.dto.response.VillaInventoryPage;
import com.grandhaven.dto.response.VillaTileResponse;
import com.grandhaven.model.Villa;
import com.grandhaven.util.DbContext;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * VillaDaoImpl — sở hữu trạng thái front_desk_status và housekeeping_status.
 *
 * <p>Layer: DAO · Module: 2 · UC: UC07, UC08, UC09
 * <p>BR: Data BR #11, #13, #14 · ADR: ADR-M2-002, ADR-M2-006
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public class VillaDaoImpl implements VillaDao {
  // BF-29 · Từ CheckoutServiceImpl.complete tìm updateStatusForCheckout.
  // Câu UPDATE ở đây ghi trạng thái lễ tân Vacant và trạng thái dọn phòng Dirty. Đối chiếu cùng số villa trên Villa status.

    /** Villa được tính vào tồn kho của loại nếu đang vận hành và không bị khóa do bảo trì. */
    private static final String IN_STOCK =
            "v.is_active = 1 AND v.front_desk_status NOT IN ('Out of Order', 'Out of Service')";

    /** Các suất ở đang giữ một chỗ của loại villa; villa vật lý chỉ được gán lúc check-in. */
    private static final String SOLD_STAYS = """
            SELECT rb.villa_category_id, b.check_in_date, b.check_out_date
            FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE b.booking_status IN ('Pending','Confirmed','Checked-In')
              AND b.check_in_date < ? AND b.check_out_date > ?
            """;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countAvailableByCategory(LocalDate checkIn,LocalDate checkOut)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : peakConcurrent(List<LocalDate[]> stays,LocalDate from,LocalDate to)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public Map<Integer, Integer> countAvailableByCategory(LocalDate checkIn, LocalDate checkOut)
            throws SQLException {
        // Q-AVAILABLE-COUNT: số chỗ còn lại = số villa đang vận hành của loại - số chỗ đã bán ở đêm có tải cao nhất.
        Map<Integer, Integer> stock = new LinkedHashMap<>();
        Map<Integer, List<LocalDate[]>> sold = new HashMap<>();
        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT v.villa_category_id, COUNT(*) AS villas FROM villa v WHERE " + IN_STOCK
                            + " GROUP BY v.villa_category_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stock.put(rs.getInt("villa_category_id"), rs.getInt("villas"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SOLD_STAYS)) {
                ps.setDate(1, Date.valueOf(checkOut));
                ps.setDate(2, Date.valueOf(checkIn));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sold.computeIfAbsent(rs.getInt("villa_category_id"), k -> new ArrayList<>())
                                .add(new LocalDate[]{rs.getDate("check_in_date").toLocalDate(),
                                        rs.getDate("check_out_date").toLocalDate()});
                    }
                }
            }
        }
        Map<Integer, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : stock.entrySet()) {
            int peak = peakConcurrent(sold.getOrDefault(entry.getKey(), List.of()), checkIn, checkOut);
            result.put(entry.getKey(), Math.max(0, entry.getValue() - peak));
        }
        return result;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: lockCategory(Connection conn,int categoryId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public void lockCategory(Connection conn, int categoryId) throws SQLException {
        // ADR-M2-002: khóa dòng loại villa để tuần tự hóa việc kiểm tra và giữ tồn kho của cùng loại.
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT villa_category_id FROM villa_category WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                        + "WHERE villa_category_id = ?")) {
            ps.setInt(1, categoryId);
            ps.executeQuery().close();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countFreeSlots(Connection conn,int categoryId,LocalDate checkIn,LocalDate checkOut)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : peakConcurrent(List<LocalDate[]> stays,LocalDate from,LocalDate to)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public int countFreeSlots(Connection conn, int categoryId, LocalDate checkIn, LocalDate checkOut)
            throws SQLException {
        // Đếm theo loại villa trong cùng Connection/transaction với thao tác đặt để kết quả nhất quán khi đang giữ khóa.
        int villas;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM villa v WHERE v.villa_category_id = ? AND " + IN_STOCK)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                villas = rs.next() ? rs.getInt(1) : 0;
            }
        }
        List<LocalDate[]> stays = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SOLD_STAYS + " AND rb.villa_category_id = ?")) {
            ps.setDate(1, Date.valueOf(checkOut));
            ps.setDate(2, Date.valueOf(checkIn));
            ps.setInt(3, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stays.add(new LocalDate[]{rs.getDate("check_in_date").toLocalDate(),
                            rs.getDate("check_out_date").toLocalDate()});
                }
            }
        }
        return Math.max(0, villas - peakConcurrent(stays, checkIn, checkOut));
    }

    /** Tính số suất ở lớn nhất cùng chiếm một đêm trong khoảng [from, to). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: peakConcurrent(List<LocalDate[]> stays,LocalDate from,LocalDate to)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countAvailableByCategory(LocalDate checkIn,LocalDate checkOut)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countFreeSlots(Connection conn,int categoryId,LocalDate checkIn,LocalDate checkOut)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countOpenBookings(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private static int peakConcurrent(List<LocalDate[]> stays, LocalDate from, LocalDate to) {
        int peak = 0;
        for (LocalDate night = from; night.isBefore(to); night = night.plusDays(1)) {
            int count = 0;
            for (LocalDate[] stay : stays) {
                if (!stay[0].isAfter(night) && stay[1].isAfter(night)) {
                    count++;
                }
            }
            peak = Math.max(peak, count);
        }
        return peak;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: hasOverlap(Connection conn,int villaId,LocalDateTime now,LocalDate checkIn,LocalDate checkOut,Integer excludeRoomBookingId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public boolean hasOverlap(Connection conn, int villaId, LocalDateTime now,
                              LocalDate checkIn, LocalDate checkOut,
                              Integer excludeRoomBookingId) throws SQLException {
        // Q-VILLA-OVERLAP
        String sql = """
            SELECT COUNT(1) FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE rb.villa_id = ?
              AND b.booking_status IN ('Pending','Confirmed','Checked-In')
              AND b.check_in_date < ? AND b.check_out_date > ?
              AND (? IS NULL OR rb.room_booking_id <> ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            ps.setDate(2, Date.valueOf(checkOut));
            ps.setDate(3, Date.valueOf(checkIn));
            if (excludeRoomBookingId != null) {
                ps.setInt(4, excludeRoomBookingId);
                ps.setInt(5, excludeRoomBookingId);
            } else {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findEligibleForCheckIn(int categoryId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<EligibleVillaResponse> findEligibleForCheckIn(int categoryId) throws SQLException {
        // Q-CHECKIN-VILLA: villa vật lý thuộc loại đã đặt mà lễ tân có thể gán ngay lúc này.
        String sql = """
            SELECT v.villa_id, v.villa_number, v.front_desk_status, v.housekeeping_status
            FROM villa v
            WHERE v.villa_category_id = ?
              AND v.is_active = 1
              AND v.front_desk_status IN ('Vacant','Expected Arrival')
              AND v.housekeeping_status = 'Clean'
              AND NOT EXISTS (
                  SELECT 1 FROM room_booking rb
                  WHERE rb.villa_id = v.villa_id AND rb.status = 'Checked-In'
              )
            ORDER BY v.villa_number
            """;
        List<EligibleVillaResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EligibleVillaResponse ev = new EligibleVillaResponse();
                    ev.setVillaId(rs.getInt("villa_id"));
                    ev.setVillaNumber(rs.getString("villa_number"));
                    ev.setFrontDeskStatus(rs.getString("front_desk_status"));
                    ev.setHousekeepingStatus(rs.getString("housekeeping_status"));
                    list.add(ev);
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: occupy(Connection conn,int villaId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int occupy(Connection conn, int villaId) throws SQLException {
        // Chỉ chuyển villa sang Occupied nếu nó vẫn đang sạch và trống; số dòng cập nhật là kết quả kiểm tra đồng thời.
        String sql = """
            UPDATE villa SET front_desk_status = 'Occupied'
            WHERE villa_id = ? AND is_active = 1 AND housekeeping_status = 'Clean'
              AND front_desk_status IN ('Vacant','Expected Arrival')
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            return ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: compareAndSetFrontDesk(Connection conn,int villaId,String fromStatus,String toStatus)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int compareAndSetFrontDesk(Connection conn, int villaId,
                                      String fromStatus, String toStatus) throws SQLException {
        // Q-VILLA-FD-CAS
        String sql = """
            UPDATE villa SET front_desk_status = ?
            WHERE villa_id = ? AND front_desk_status = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, toStatus);
            ps.setInt(2, villaId);
            ps.setString(3, fromStatus);
            return ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: compareAndSetHousekeeping(Connection conn,int villaId,String fromStatus,String toStatus)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int compareAndSetHousekeeping(Connection conn, int villaId,
                                         String fromStatus, String toStatus) throws SQLException {
        // Q-HK-CAS
        String sql = """
            UPDATE villa SET housekeeping_status = ?
            WHERE villa_id = ? AND housekeeping_status = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, toStatus);
            ps.setInt(2, villaId);
            ps.setString(3, fromStatus);
            return ps.executeUpdate();
        }
    }

    /**
     * Đưa villa vừa trả về front_desk_status vacant và housekeeping_status dirty.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param villaId mã villa
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatusForCheckout dùng để đưa villa vừa trả về
    // front_desk_status Vacant và housekeeping_status Dirty. Đọc các tham số để xác định dữ liệu
    // đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: updateStatusForCheckout(Connection conn,int villaId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // BF-29 · Hàm này được gọi trong complete(). Chỉ câu UPDATE để chứng minh villa được ghi Vacant
    // và Dirty sau checkout.
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatusForCheckout dùng để đưa villa vừa trả về
    //   front_desk_status Vacant và housekeeping_status Dirty. Đầu vào: conn là kết nối JDBC do
    //   tầng gọi truyền vào; villaId là mã villa. Chữ ký khai báo kết quả kiểu void.
    public void updateStatusForCheckout(Connection conn, int villaId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatusForCheckout(Connection conn,int villaId)
      // ĐẦU VÀO: Connection conn,int villaId.
      // DATABASE: villa. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
      // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
      // Service; DAO không tự commit toàn bộ nghiệp vụ.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // BR-02: giải phóng villa đang Occupied hoặc Departure và chuyển sang trạng thái chờ dọn
      // phòng. Job markDepartures (Q-JOB-DEP) đổi Occupied -> Departure vào ngày check-out, nên
      // trả phòng đúng ngày phải chấp nhận cả Departure, nếu không giao dịch trả phòng bị
      // rollback (HTTP 500).
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL "UPDATE villa SET front_desk_status = N'Vacant',
      // housekeeping_status = N'Dirty'"; các cột/alias: front_desk_status là trạng thái villa ở
      // bộ phận lễ tân; housekeeping_status là trạng thái vệ sinh villa.
      //
      // --------------------------------------------------------------------------
        String sql = "UPDATE villa SET front_desk_status = N'Vacant', housekeeping_status = N'Dirty' "
                // Giới hạn dữ liệu theo đoạn điều kiện SQL WHERE villa_id = ? AND front_desk_status
                // IN (N'Occupied', N'Departure').
                //
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE villa_id = ? AND front_desk_status IN
                //   (N'Occupied', N'Departure')"; các cột/alias: villa_id là mã villa;
                //   front_desk_status là trạng thái villa ở bộ phận lễ tân.
                + "WHERE villa_id = ? AND front_desk_status IN (N'Occupied', N'Departure')";
        // Chuẩn bị SQL với dấu ?. Những dòng set bên dưới gán dữ liệu riêng vào từng vị trí.
        //
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Gán tham số SQL thứ 1 bằng villaId. Số thứ tự tính từ dấu ? đầu tiên.
            //
            // [M5 3 - GIẢI THÍCH CODE] Gán mã villa (villaId) vào tham số ? thứ 1 bằng ps.setInt.
            //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, villaId);
            // Chạy lệnh ghi dữ liệu. Số trả về cho biết có bao nhiêu dòng bị tác động.
            //
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Villa is no longer occupied or departing for this
            //   stay.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // Dừng luồng hiện tại và báo ngoại lệ với nội dung “Villa is no longer occupied or
                // departing for this stay.”.
                //
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Villa is no
                //   longer occupied or departing for this stay.". Tầng gọi bắt ngoại lệ để trả lỗi;
                //   các câu lệnh sau throw trong nhánh này không chạy.
                throw new SQLException("Villa is no longer occupied or departing for this stay.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateStatusForCheckout. Kết quả hoặc ngoại lệ
    //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findBoard(VillaFilter filter)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : appendFilters(StringBuilder sql,List<Object> params,VillaFilter f,boolean withActive)
    // TÌM HÀM   : bind(PreparedStatement ps,List<Object> params)
    // TÌM HÀM   : mapTile(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public VillaBoardResponse findBoard(VillaFilter filter) throws SQLException {
        // Q-BOARD
        StringBuilder sql = new StringBuilder(TILE_SELECT).append(" WHERE v.is_active = 1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filter, false);
        sql.append(" ORDER BY vc.display_order, v.villa_number");

        List<VillaTileResponse> tiles = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tiles.add(mapTile(rs));
                    }
                }
            }
            String countSql = """
                SELECT front_desk_status, COUNT(*) AS villa_count
                FROM villa WHERE is_active = 1
                GROUP BY front_desk_status
                ORDER BY CASE front_desk_status WHEN 'Vacant' THEN 0 WHEN 'Expected Arrival' THEN 1
                         WHEN 'Occupied' THEN 2 WHEN 'Departure' THEN 3 ELSE 4 END
                """;
            try (PreparedStatement ps = conn.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    counts.put(rs.getString("front_desk_status"), rs.getInt("villa_count"));
                }
            }
        }
        VillaBoardResponse board = new VillaBoardResponse();
        board.setTiles(tiles);
        board.setCountsByFrontDesk(counts);
        return board;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: searchInventory(VillaFilter filter)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : appendFilters(StringBuilder sql,List<Object> params,VillaFilter f,boolean withActive)
    // TÌM HÀM   : bind(PreparedStatement ps,List<Object> params)
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public VillaInventoryPage searchInventory(VillaFilter filter) throws SQLException {
        // Q-VILLA-INVENTORY
        String from = """
            FROM villa v
            JOIN villa_category vc ON vc.villa_category_id = v.villa_category_id
            WHERE 1 = 1
            """;
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        appendFilters(where, params, filter, true);

        int total;
        List<VillaInventoryPage.Row> rows = new ArrayList<>();
        int page = filter.getPage();
        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) " + from + where)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
            int pageSize = filter.getPageSize();
            int lastPage = Math.max(1, (total + pageSize - 1) / pageSize);
            page = Math.min(page, lastPage);
            String sql = """
                SELECT v.villa_id, v.villa_category_id, v.villa_number, v.front_desk_status,
                       v.housekeeping_status, v.notes, v.is_active, vc.category_name
                """ + from + where
                    + " ORDER BY vc.display_order, v.villa_number OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int next = bind(ps, params);
                ps.setInt(next++, (page - 1) * pageSize);
                ps.setInt(next, pageSize);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new VillaInventoryPage.Row(mapRow(rs), rs.getString("category_name")));
                    }
                }
            }
        }
        return new VillaInventoryPage(rows, total, page, filter.getPageSize());
    }

    /** Shared WHERE fragments (fixed text, values bound as parameters). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: appendFilters(StringBuilder sql,List<Object> params,VillaFilter f,boolean withActive)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findBoard(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : searchInventory(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private static void appendFilters(StringBuilder sql, List<Object> params, VillaFilter f,
                                      boolean withActive) {
        if (f == null) {
            return;
        }
        if (withActive && f.getActive() != null) {
            sql.append(" AND v.is_active = ?");
            params.add(f.getActive() ? 1 : 0);
        }
        if (f.getKeyword() != null && !f.getKeyword().isBlank()) {
            String like = "%" + f.getKeyword().trim().replace("\\", "\\\\").replace("%", "\\%")
                    .replace("_", "\\_").replace("[", "\\[") + "%";
            sql.append(" AND (v.villa_number LIKE ? ESCAPE '\\' OR v.notes LIKE ? ESCAPE '\\'"
                    + " OR vc.category_name LIKE ? ESCAPE '\\' OR v.front_desk_status LIKE ? ESCAPE '\\'"
                    + " OR EXISTS (SELECT 1 FROM room_booking rbk JOIN booking bk ON bk.booking_id = rbk.booking_id"
                    + " JOIN guest_profile gpk ON gpk.guest_profile_id = bk.guest_profile_id"
                    + " JOIN account ak ON ak.account_id = gpk.account_id"
                    + " WHERE rbk.villa_id = v.villa_id AND rbk.status = 'Checked-In'"
                    + " AND ak.full_name LIKE ? ESCAPE '\\'))");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (f.getCategoryId() != null) {
            sql.append(" AND v.villa_category_id = ?");
            params.add(f.getCategoryId());
        }
        if (f.getFrontDeskStatus() != null && !f.getFrontDeskStatus().isBlank()) {
            sql.append(" AND v.front_desk_status = ?");
            params.add(f.getFrontDeskStatus().trim());
        }
        if (f.getHousekeepingStatus() != null && !f.getHousekeepingStatus().isBlank()) {
            sql.append(" AND v.housekeeping_status = ?");
            params.add(f.getHousekeepingStatus().trim());
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: bind(PreparedStatement ps,List<Object> params)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findBoard(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : searchInventory(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private static int bind(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }
        return index;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: insert(Villa villa)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Villa.java
    // TÌM HÀM   : getVillaCategoryId()
    // TÌM HÀM   : getVillaNumber()
    // TÌM HÀM   : getNotes()
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // Thêm villa thực tế vào bảng villa; không phải thêm một loại/hạng villa.
    public int insert(Villa villa) throws SQLException {
        String sql = """
            INSERT INTO villa (villa_category_id, villa_number, front_desk_status,
                               housekeeping_status, notes, is_active)
            VALUES (?, ?, 'Vacant', 'Clean', ?, 1)
            """;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, villa.getVillaCategoryId());
            ps.setString(2, villa.getVillaNumber().trim());
            ps.setString(3, villa.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: update(Villa villa)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Villa.java
    // TÌM HÀM   : getVillaCategoryId()
    // TÌM HÀM   : getVillaNumber()
    // TÌM HÀM   : getNotes()
    // TÌM HÀM   : getVillaId()
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // Cập nhật villa theo ID; Service đã kiểm tra trùng số và booking đang mở.
    public void update(Villa villa) throws SQLException {
        String sql = """
            UPDATE villa SET villa_category_id = ?, villa_number = ?, notes = ?
            WHERE villa_id = ?
            """;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villa.getVillaCategoryId());
            ps.setString(2, villa.getVillaNumber().trim());
            ps.setString(3, villa.getNotes());
            ps.setInt(4, villa.getVillaId());
            ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: existsByNumber(String villaNumber,int excludeVillaId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // Kiểm tra số villa đã được dùng chưa; khi sửa thì loại ID hiện tại khỏi phép kiểm tra.
    public boolean existsByNumber(String villaNumber, int excludeVillaId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM villa WHERE villa_number = ? AND villa_id <> ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, villaNumber.trim());
            ps.setInt(2, excludeVillaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: setActive(int villaId,boolean active)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : active (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public void setActive(int villaId, boolean active) throws SQLException {
        String sql = "UPDATE villa SET is_active = ? WHERE villa_id = ?";
        if (!active) sql += " AND front_desk_status <> 'Occupied' AND NOT EXISTS ("
                + "SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id=rb.booking_id "
                + "WHERE rb.villa_id=villa.villa_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, villaId);
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countOpenBookings(int villaId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : peakConcurrent(List<LocalDate[]> stays,LocalDate from,LocalDate to)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // Đếm booking chưa kết thúc để Service quyết định có được ngừng khai thác villa không.
    public int countOpenBookings(int villaId) throws SQLException {
        // Tác động khi ngừng khai thác villa: khách đang ở và số booking của loại có thể vượt tồn kho còn lại.
        try (Connection conn = DbContext.getConnection()) {
            int categoryId = -1;
            int remaining = 0;
            try (PreparedStatement ps = conn.prepareStatement("""
                    SELECT v.villa_category_id,
                           (SELECT COUNT(*) FROM villa o WHERE o.villa_category_id = v.villa_category_id
                              AND o.villa_id <> v.villa_id AND o.is_active = 1
                              AND o.front_desk_status NOT IN ('Out of Order', 'Out of Service')) AS others
                    FROM villa v WHERE v.villa_id = ?""")) {
                ps.setInt(1, villaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        categoryId = rs.getInt("villa_category_id");
                        remaining = rs.getInt("others");
                    }
                }
            }
            if (categoryId < 0) {
                return 0;
            }
            int guestsInside;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM room_booking WHERE villa_id = ? AND status = 'Checked-In'")) {
                ps.setInt(1, villaId);
                try (ResultSet rs = ps.executeQuery()) {
                    guestsInside = rs.next() ? rs.getInt(1) : 0;
                }
            }
            List<LocalDate[]> stays = new ArrayList<>();
            LocalDate last = LocalDate.now();
            try (PreparedStatement ps = conn.prepareStatement("""
                    SELECT b.check_in_date, b.check_out_date FROM room_booking rb
                    JOIN booking b ON b.booking_id = rb.booking_id
                    WHERE rb.villa_category_id = ? AND b.booking_status IN ('Pending','Confirmed','Checked-In')
                      AND b.check_out_date > ?""")) {
                ps.setInt(1, categoryId);
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate out = rs.getDate("check_out_date").toLocalDate();
                        stays.add(new LocalDate[]{rs.getDate("check_in_date").toLocalDate(), out});
                        if (out.isAfter(last)) {
                            last = out;
                        }
                    }
                }
            }
            int excess = Math.max(0, peakConcurrent(stays, LocalDate.now(), last) - remaining);
            return guestsInside + excess;
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findCheckedInGuestName(Connection conn,int villaId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public String findCheckedInGuestName(Connection conn, int villaId) throws SQLException {
        // Q-OCCUPANT
        String sql = """
            SELECT TOP 1 a.full_name FROM booking b
            JOIN room_booking rb ON rb.booking_id = b.booking_id
            JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
            JOIN account a ON a.account_id = gp.account_id
            WHERE rb.villa_id = ? AND rb.status = 'Checked-In'
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("full_name") : null;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findCheckedInCheckOut(Connection conn,int villaId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public java.time.LocalDate findCheckedInCheckOut(Connection conn, int villaId) throws SQLException {
        // Q-OCCUPANT-OUT
        String sql = """
            SELECT TOP 1 b.check_out_date FROM booking b
            JOIN room_booking rb ON rb.booking_id = b.booking_id
            WHERE rb.villa_id = ? AND rb.status = 'Checked-In'
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDate(1).toLocalDate() : null;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: markDepartures(Connection conn,LocalDate today)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int markDepartures(Connection conn, LocalDate today) throws SQLException {
        // Q-JOB-DEP: chuyển Occupied sang Departure khi ngày check-out là hôm nay.
        String sql = """
            UPDATE v SET v.front_desk_status = 'Departure'
            FROM villa v
            WHERE v.front_desk_status = 'Occupied'
              AND EXISTS (
                  SELECT 1 FROM room_booking rb
                  JOIN booking b ON b.booking_id = rb.booking_id
                  WHERE rb.villa_id = v.villa_id
                    AND b.check_out_date = ?
                    AND b.booking_status = 'Checked-In'
              )
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            return ps.executeUpdate();
        }
    }

    /** Đếm booking Confirmed còn phải check-in trong ngày, phân nhóm theo loại villa. */
    private static final String ARRIVAL_DEMAND = """
            SELECT rb.villa_category_id, COUNT(*) AS need
            FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE rb.status = 'Reserved' AND b.booking_status = 'Confirmed' AND b.check_in_date = ?
            GROUP BY rb.villa_category_id
            """;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: markExpectedArrivals(Connection conn,LocalDate today)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int markExpectedArrivals(Connection conn, LocalDate today) throws SQLException {
        // Q-JOB-ARR: đánh dấu Expected Arrival theo số booking trong ngày của từng loại villa.
        // Bao gồm villa Dirty để tạo cảnh báo cho housekeeping; các villa Clean được ưu tiên chọn trước.
        String sql = """
            WITH demand AS (""" + ARRIVAL_DEMAND + """
            ), flagged AS (
                SELECT villa_category_id, COUNT(*) AS already
                FROM villa WHERE front_desk_status = 'Expected Arrival' AND is_active = 1
                GROUP BY villa_category_id
            ), candidate AS (
                SELECT v.villa_id, v.villa_category_id,
                       ROW_NUMBER() OVER (PARTITION BY v.villa_category_id
                           ORDER BY CASE v.housekeeping_status WHEN 'Clean' THEN 0 ELSE 1 END, v.villa_number) AS rn
                FROM villa v
                WHERE v.front_desk_status = 'Vacant' AND v.is_active = 1
            )
            UPDATE v SET v.front_desk_status = 'Expected Arrival'
            FROM villa v
            JOIN candidate c ON c.villa_id = v.villa_id
            JOIN demand d ON d.villa_category_id = c.villa_category_id
            LEFT JOIN flagged f ON f.villa_category_id = c.villa_category_id
            WHERE c.rn <= d.need - COALESCE(f.already, 0)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            return ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: releaseExpectedArrivals(Connection conn,LocalDate today)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int releaseExpectedArrivals(Connection conn, LocalDate today) throws SQLException {
        // Q-JOB-ARR-REL: trả các villa Expected Arrival dư so với số booking còn đến trong ngày về Vacant.
        String sql = """
            WITH demand AS (""" + ARRIVAL_DEMAND + """
            ), flagged AS (
                SELECT v.villa_id, v.villa_category_id,
                       ROW_NUMBER() OVER (PARTITION BY v.villa_category_id
                           ORDER BY CASE v.housekeeping_status WHEN 'Clean' THEN 0 ELSE 1 END, v.villa_number) AS rn
                FROM villa v WHERE v.front_desk_status = 'Expected Arrival'
            )
            UPDATE v SET v.front_desk_status = 'Vacant'
            FROM villa v
            JOIN flagged f ON f.villa_id = v.villa_id
            LEFT JOIN demand d ON d.villa_category_id = f.villa_category_id
            WHERE f.rn > COALESCE(d.need, 0)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            return ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findById(int villaId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public Villa findById(int villaId) throws SQLException {
        String sql = "SELECT * FROM villa WHERE villa_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: mapRow(ResultSet rs)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Villa.java
    // TÌM HÀM   : setVillaId(int villaId)
    // TÌM HÀM   : setVillaCategoryId(int villaCategoryId)
    // TÌM HÀM   : setVillaNumber(String villaNumber)
    // TÌM HÀM   : setFrontDeskStatus(String frontDeskStatus)
    // TÌM HÀM   : setHousekeepingStatus(String housekeepingStatus)
    // TÌM HÀM   : setNotes(String notes)
    // TÌM HÀM   : setActive(boolean active)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : searchInventory(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findById(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private Villa mapRow(ResultSet rs) throws SQLException {
        Villa v = new Villa();
        v.setVillaId(rs.getInt("villa_id"));
        v.setVillaCategoryId(rs.getInt("villa_category_id"));
        v.setVillaNumber(rs.getString("villa_number"));
        v.setFrontDeskStatus(rs.getString("front_desk_status"));
        v.setHousekeepingStatus(rs.getString("housekeeping_status"));
        v.setNotes(rs.getString("notes"));
        v.setActive(rs.getBoolean("is_active"));
        return v;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: hasOpenMaintenance(Connection conn,int villaId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public boolean hasOpenMaintenance(Connection conn, int villaId) throws SQLException {
        // Q-OPEN-MAINTENANCE (ADR-M2-006)
        String sql = "SELECT COUNT(1) FROM maintenance_report WHERE villa_id = ? AND status <> 'Resolved'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Danh sách cột cho một ô trên bảng trạng thái; từng truy vấn sẽ nối điều kiện WHERE riêng. */
    private static final String TILE_SELECT = """
            SELECT v.villa_id, v.villa_number, v.front_desk_status, v.housekeeping_status, v.villa_category_id,
                   vc.category_name,
                   (SELECT TOP 1 a.full_name FROM booking b
                    JOIN room_booking rb ON rb.booking_id = b.booking_id
                    JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
                    JOIN account a ON a.account_id = gp.account_id
                    WHERE rb.villa_id = v.villa_id AND rb.status = 'Checked-In') AS occupant_name,
                   (SELECT TOP 1 CAST(mr.issue_description AS NVARCHAR(200)) FROM maintenance_report mr
                    WHERE mr.villa_id = v.villa_id AND mr.status <> 'Resolved'
                    ORDER BY mr.reported_at DESC) AS open_issue
            FROM villa v
            JOIN villa_category vc ON vc.villa_category_id = v.villa_category_id
            """;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: mapTile(ResultSet rs)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findBoard(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findTile(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findAttentionVillas()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findCategoryVillas(int categoryId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private static VillaTileResponse mapTile(ResultSet rs) throws SQLException {
        VillaTileResponse tile = new VillaTileResponse();
        tile.setVillaId(rs.getInt("villa_id"));
        tile.setVillaNumber(rs.getString("villa_number"));
        tile.setVillaCategoryId(rs.getInt("villa_category_id"));
        tile.setCategoryName(rs.getString("category_name"));
        tile.setFrontDeskStatus(rs.getString("front_desk_status"));
        tile.setHousekeepingStatus(rs.getString("housekeeping_status"));
        tile.setOccupantName(rs.getString("occupant_name"));
        tile.setIssue(rs.getString("open_issue"));
        return tile;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findTile(int villaId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapTile(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public VillaTileResponse findTile(int villaId) throws SQLException {
        // Q-TILE
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(TILE_SELECT + " WHERE v.villa_id = ? AND v.is_active = 1")) {
            ps.setInt(1, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTile(rs) : null;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findAttentionVillas()
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapTile(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<VillaTileResponse> findAttentionVillas() throws SQLException {
        // Q-VILLA-ISSUES
        String sql = TILE_SELECT + " WHERE v.is_active = 1 AND (v.front_desk_status IN ('Out of Order','Out of Service',"
                + "'Departure') OR (v.front_desk_status IN ('Vacant','Expected Arrival') "
                + "AND v.housekeeping_status = 'Dirty')) "
                + "ORDER BY CASE WHEN v.front_desk_status IN ('Out of Order','Out of Service') THEN 0 ELSE 1 END, "
                + "vc.display_order, v.villa_number";
        List<VillaTileResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTile(rs));
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countEligibleByCategory()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public Map<Integer, Integer> countEligibleByCategory() throws SQLException {
        // Q-ELIGIBLE-COUNT
        String sql = """
            SELECT v.villa_category_id, COUNT(*) AS villas FROM villa v
            WHERE v.is_active = 1 AND v.front_desk_status IN ('Vacant','Expected Arrival')
              AND v.housekeeping_status = 'Clean'
              AND NOT EXISTS (SELECT 1 FROM room_booking rb WHERE rb.villa_id = v.villa_id AND rb.status = 'Checked-In')
            GROUP BY v.villa_category_id
            """;
        Map<Integer, Integer> counts = new HashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getInt("villa_category_id"), rs.getInt("villas"));
            }
        }
        return counts;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findCategoryVillas(int categoryId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapTile(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<EligibleVillaResponse> findCategoryVillas(int categoryId) throws SQLException {
        // Q-CATEGORY-VILLAS
        String sql = TILE_SELECT + " WHERE v.villa_category_id = ? AND v.is_active = 1 ORDER BY v.villa_number";
        List<EligibleVillaResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VillaTileResponse tile = mapTile(rs);
                    EligibleVillaResponse ev = new EligibleVillaResponse();
                    ev.setVillaId(tile.getVillaId());
                    ev.setVillaNumber(tile.getVillaNumber());
                    ev.setFrontDeskStatus(tile.getFrontDeskStatus());
                    ev.setHousekeepingStatus(tile.getHousekeepingStatus());
                    ev.setOccupantName(tile.getOccupantName());
                    String fd = tile.getFrontDeskStatus();
                    if (tile.getOccupantName() != null || "Occupied".equals(fd) || "Departure".equals(fd)) {
                        ev.setEligible(false);
                        ev.setBlockedReason("Occupied by another guest"
                                + (tile.getOccupantName() != null ? " (" + tile.getOccupantName() + ")" : "")
                                + " · the villa is not free until check-out.");
                    } else if ("Out of Order".equals(fd) || "Out of Service".equals(fd)) {
                        ev.setEligible(false);
                        ev.setBlockedReason("Blocked by operations · " + fd + (tile.getIssue() != null
                                ? " (" + tile.getIssue() + ")" : "") + ".");
                    } else if ("Dirty".equals(tile.getHousekeepingStatus())) {
                        ev.setEligible(false);
                        ev.setBlockedReason("Blocked by housekeeping · must be cleaned before assignment.");
                    }
                    list.add(ev);
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: findHistory(int villaId,int limit)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : codeFor(int bookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<VillaHistoryRowResponse> findHistory(int villaId, int limit) throws SQLException {
        // Q-VILLA-HISTORY: BR-03 — chỉ lấy dữ kiện booking và tên người đặt, tuyệt đối không lấy dữ liệu sức khỏe.
        String sql = """
            SELECT TOP (?) b.booking_id, b.check_in_date, b.check_out_date, rb.status, rb.check_in_actual,
                   rb.check_out_actual, a.full_name
            FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
            JOIN account a ON a.account_id = gp.account_id
            WHERE rb.villa_id = ?
            ORDER BY rb.check_in_actual DESC, rb.room_booking_id DESC
            """;
        List<VillaHistoryRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, villaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VillaHistoryRowResponse row = new VillaHistoryRowResponse();
                    row.setBookingId(rs.getInt("booking_id"));
                    row.setBookingCode(BookingDaoImpl.codeFor(rs.getInt("booking_id")));
                    row.setGuestName(rs.getString("full_name"));
                    row.setCheckIn(rs.getDate("check_in_date").toLocalDate());
                    row.setCheckOut(rs.getDate("check_out_date").toLocalDate());
                    Timestamp in = rs.getTimestamp("check_in_actual");
                    Timestamp out = rs.getTimestamp("check_out_actual");
                    row.setCheckedInAt(in == null ? null : in.toLocalDateTime());
                    row.setCheckedOutAt(out == null ? null : out.toLocalDateTime());
                    row.setStatus(rs.getString("status"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countOccupancy()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int[] countOccupancy() throws SQLException {
        // Q-OCCUPANCY
        String sql = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(CASE WHEN front_desk_status IN ('Occupied','Departure') THEN 1 ELSE 0 END), 0) AS occupied "
                + "FROM villa WHERE is_active = 1";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new int[] {rs.getInt("total"), rs.getInt("occupied")} : new int[] {0, 0};
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // HÀM HIỆN TẠI: countStatusMatrix()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public Map<String, Integer> countStatusMatrix() throws SQLException {
        // Q-STATUS-MATRIX
        String sql = "SELECT front_desk_status, housekeeping_status, COUNT(*) AS villas FROM villa "
                + "WHERE is_active = 1 GROUP BY front_desk_status, housekeeping_status";
        Map<String, Integer> matrix = new HashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                matrix.put(rs.getString("front_desk_status") + "|" + rs.getString("housekeeping_status"),
                        rs.getInt("villas"));
            }
        }
        return matrix;
    }
}
