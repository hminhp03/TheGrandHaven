/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/GuestFolioDao.java
 * VAI TRÒ: DAO interface: hợp đồng; mở Impl cùng hàm để thấy SQL.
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
 * FILE       : src/java/com/grandhaven/dao/GuestFolioDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findOwnedRoomIds.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt GuestFolioDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy
//   đủ và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;

/**
 * Layer: DAO. Module: 5. UC: UC21 (guest read-only folio). BR: BR-03, BR-07.
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface GuestFolioDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   findOwnedRoomIds. Nó quy định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện nghiệp vụ hoặc
//   SQL. Lớp GuestFolioDaoImpl triển khai các hàm cùng tên; vì vậy cần mở Impl để giải thích kết
//   quả được tạo thế nào.
public interface GuestFolioDao {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : GuestFolioDao.java / findOwnedRoomIds()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/GuestFolioDaoImpl.java
  // TÌM HÀM    : findOwnedRoomIds
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /** Returns folio room IDs owned by the authenticated booking account, newest first. */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findOwnedRoomIds dùng để lấy danh sách phòng có folio thuộc tài
  // khoản Guest hiện tại. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
  // kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findOwnedRoomIds(Connection connection,int accountId) là hợp đồng
  // nhận Connection connection,int accountId và trả List<Integer>. Interface chưa chạy nghiệp
  // vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/GuestFolioDaoImpl.java
  // TÌM HÀM : findOwnedRoomIds
  // CHỌN ĐÚNG THAM SỐ: findOwnedRoomIds(Connection connection,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  List<Integer> findOwnedRoomIds(Connection connection, int accountId) throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp GuestFolioDao.
}
