/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/GuestFolioDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/GuestFolioDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findOwnedRoomIds.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt GuestFolioDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện
//   đúng tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.GuestFolioDao để dùng kiểu dữ liệu hoặc hợp
//   đồng GuestFolioDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.GuestFolioDao;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.PreparedStatement để chuẩn bị SQL và gán dữ liệu vào dấu
//   hỏi.
import java.sql.PreparedStatement;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.ResultSet để đọc các dòng kết quả truy vấn.
import java.sql.ResultSet;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.ArrayList để tạo danh sách kết quả.
import java.util.ArrayList;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;

/**
 * Layer: DAO. Module: 5. UC: UC21 (guest read-only folio). BR: BR-03, BR-07.
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp GuestFolioDaoImpl triển khai các thao tác DAO; Service gọi
//   qua interface tương ứng.
public class GuestFolioDaoImpl implements GuestFolioDao {
  /** {@inheritDoc} */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findOwnedRoomIds dùng để lấy danh sách phòng có folio thuộc tài
  // khoản Guest hiện tại. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
  // kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/GuestFolioDaoImpl.java
  // HÀM HIỆN TẠI: findOwnedRoomIds(Connection connection,int accountId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findOwnedRoomIds dùng để lấy danh sách phòng có folio thuộc tài
  //   khoản Guest hiện tại. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện tại;
  //   accountId là mã tài khoản. Chữ ký khai báo kết quả kiểu List<Integer>.
  public List<Integer> findOwnedRoomIds(Connection connection, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findOwnedRoomIds(Connection connection,int accountId)
    // ĐẦU VÀO: Connection connection,int accountId.
    // DATABASE: room_booking, booking, guest_profile, folio. executeQuery trả ResultSet. rs.next()
    // xác định có dòng; getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng
    // return/null/list của nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM : getFolios
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : GuestFolioDaoImpl.java / findOwnedRoomIds()
    // MỞ FILE    : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM    : getFolios
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT rb.room_booking_id FROM room_booking rb'; các
    // cột/alias: room_booking_id là mã của từng phòng đặt.
    //
    // --------------------------------------------------------------------------
    String sql = "SELECT rb.room_booking_id FROM room_booking rb "
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'JOIN booking b ON b.booking_id=rb.booking_id'; các
        //   cột/alias: booking_id là mã lượt đặt tổng.
        + "JOIN booking b ON b.booking_id=rb.booking_id "
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'JOIN guest_profile gp ON
        //   gp.guest_profile_id=b.guest_profile_id'; các cột/alias: guest_profile_id là mã hồ sơ
        //   khách.
        + "JOIN guest_profile gp ON gp.guest_profile_id=b.guest_profile_id "
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'JOIN folio f ON f.room_booking_id=rb.room_booking_id';
        //   các cột/alias: room_booking_id là mã của từng phòng đặt.
        + "JOIN folio f ON f.room_booking_id=rb.room_booking_id "
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHERE gp.account_id=? ORDER BY b.check_in_date DESC,
        //   rb.room_booking_id DESC'; các cột/alias: account_id là mã tài khoản; check_in_date là
        //   ngày nhận phòng dự kiến; room_booking_id là mã của từng phòng đặt.
        + "WHERE gp.account_id=? ORDER BY b.check_in_date DESC, rb.room_booking_id DESC";
    // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<> mới và giữ trong biến roomIds. Danh sách/map ban đầu
    //   rỗng, sẽ được điền từ các dòng SQL.
    List<Integer> roomIds = new ArrayList<>();
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào tham số ? thứ 1 bằng
      //   statement.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      statement.setInt(1, accountId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rows = statement.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rows.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Thêm giá trị cột "room_booking_id" trong dòng ResultSet hiện
          //   tại (mã của từng phòng đặt) đọc bằng getInt vào danh sách roomIds. Mỗi lần lặp đóng
          //   góp một phần tử để trả về Service.
          roomIds.add(rows.getInt("room_booking_id"));
        // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt
        //   tiếp theo.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách mã phòng thuộc khách cho hàm gọi. Không có câu SQL mới
    //   được thực thi bởi return này.
    return roomIds;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findOwnedRoomIds. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp GuestFolioDaoImpl.
}
