/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/GuestFolioService.java
 * VAI TRÒ: Service interface: hợp đồng nghiệp vụ, Impl thực hiện.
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
 * FILE       : src/java/com/grandhaven/service/GuestFolioService.java
 * VAI TRÒ    : Service interface khai báo chức năng; xem lớp Impl để đọc xử lý thật.
 * BẮT ĐẦU    : Ctrl+F tìm getFolios.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.service;

import com.grandhaven.dto.response.FolioSummaryResponse;
import java.sql.SQLException;
import java.util.List;

/**
 * Layer: Service. Module: 5. UC: UC21 (guest read-only folio). BR: BR-03, BR-07.
 *
 * @author Module 5 Team
 */
public interface GuestFolioService {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : GuestFolioService.java / getFolios()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM    : getFolios
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Đọc folio của tài khoản Guest đang đăng nhập. roomBookingId null yêu cầu lấy danh sách phòng
   * thuộc khách; có mã thì chỉ lấy phòng được chọn sau khi kiểm quyền sở hữu. GuestFolioServiceImpl
   * đọc phí và payment rồi trả danh sách FolioSummaryResponse để trang khách hiển thị.
   *
   * @param accountId mã tài khoản Guest dùng kiểm tra quyền sở hữu
   * @param roomBookingId mã phòng được chọn hoặc null để lấy toàn bộ phòng thuộc khách
   * @return danh sách hóa đơn tổng hợp của các phòng khách được phép xem
   * @throws SQLException nếu thao tác đọc dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFolios(int accountId,Integer roomBookingId) là hợp đồng nhận int
  // accountId,Integer roomBookingId và trả List<FolioSummaryResponse>. Interface chưa chạy nghiệp
  // vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM : getFolios
  // CHỌN ĐÚNG THAM SỐ: getFolios(int accountId,Integer roomBookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  List<FolioSummaryResponse> getFolios(int accountId, Integer roomBookingId) throws SQLException;
}
