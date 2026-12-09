/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/ReviewService.java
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
 * FILE       : src/java/com/grandhaven/service/ReviewService.java
 * VAI TRÒ    : Service interface khai báo chức năng; xem lớp Impl để đọc xử lý thật.
 * BẮT ĐẦU    : Ctrl+F tìm submitReview.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Khai báo package để NetBeans xác định lớp này thuộc tầng nào.
package com.grandhaven.service;

// [M5 3 - GIẢI THÍCH CODE] Nạp kiểu ReviewRequest để dùng trong lớp này.
import com.grandhaven.dto.request.ReviewRequest;
// [M5 3 - GIẢI THÍCH CODE] Nạp kiểu ReviewResponse để dùng trong lớp này.
import com.grandhaven.dto.response.ReviewResponse;
// [M5 3 - GIẢI THÍCH CODE] Nạp kiểu SQLException để dùng trong lớp này.
import java.sql.SQLException;

/**
 * Layer: Service. Module: 5. UC: UC23. BR: BR-03.
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface ReviewService là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   submitReview, getReviewByBookingId. Nó quy định dữ liệu nhận vào và kết quả trả ra, chưa thực
//   hiện nghiệp vụ hoặc SQL. Lớp ReviewServiceImpl triển khai các hàm cùng tên; vì vậy cần mở Impl
//   để giải thích kết quả được tạo thế nào.
public interface ReviewService {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewService.java / submitReview()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM    : submitReview
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Submit review.
   *
   * @param request request
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng submitReview khai báo tên chức năng, dữ liệu đầu vào và kiểu
  // kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở ReviewServiceImpl.java và tìm
  // đúng hàm submitReview để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
  // transaction của Service.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: submitReview(ReviewRequest request) là hợp đồng nhận ReviewRequest
  // request và trả boolean. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi
  // khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM : submitReview
  // CHỌN ĐÚNG THAM SỐ: submitReview(ReviewRequest request)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  boolean submitReview(ReviewRequest request) throws SQLException;

  /**
   * Returns review by booking id.
   *
   * @param bookingId booking id
   * @param accountId account id
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng getReviewByBookingId khai báo tên chức năng, dữ liệu đầu vào
  // và kiểu kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở
  // ReviewServiceImpl.java và tìm đúng hàm getReviewByBookingId để chứng minh cách thực hiện.
  // Connection nếu có giúp các DAO dùng chung transaction của Service.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/ReviewService.java
  // HÀM HIỆN TẠI: getReviewByBookingId(int bookingId,int accountId)
  // MỞ FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
  // SQL/nghiệp vụ.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getReviewByBookingId(int bookingId,int accountId) là hợp đồng nhận
  // int bookingId,int accountId và trả ReviewResponse. Interface chưa chạy nghiệp vụ/SQL; đối tượng
  // Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM : getReviewByBookingId
  // CHỌN ĐÚNG THAM SỐ: getReviewByBookingId(int bookingId,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  ReviewResponse getReviewByBookingId(int bookingId, int accountId) throws SQLException;
}
