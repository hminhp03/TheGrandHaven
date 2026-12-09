/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/CheckoutService.java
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
 * FILE       : src/java/com/grandhaven/service/CheckoutService.java
 * VAI TRÒ    : Service interface khai báo chức năng; xem lớp Impl để đọc xử lý thật.
 * BẮT ĐẦU    : Ctrl+F tìm generateConsolidatedInvoice; finalizeInvoice.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.service để Java và NetBeans xác định
//   tên đầy đủ của lớp.
package com.grandhaven.service;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.PaymentRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dto.request.PaymentRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.FolioSummaryResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.FolioSummaryResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.VietQrTransferResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.VietQrTransferResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.SQLException để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Interface CheckoutService là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   reconcilePayment, retryUnpaidSandboxPayment, generateConsolidatedInvoice, finalizeInvoice,
//   adjustLineItem, processFinalPaymentAndCheckout. Nó quy định dữ liệu nhận vào và kết quả trả ra,
//   chưa thực hiện nghiệp vụ hoặc SQL. Lớp CheckoutServiceImpl triển khai các hàm cùng tên; vì vậy
//   cần mở Impl để giải thích kết quả được tạo thế nào.
/**
 * CheckoutService khai báo các thao tác nghiệp vụ mà Servlet sử dụng.
 *
 * <p>Layer: Service
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02, BR-03, BR-07
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Đây là hợp đồng giữa Servlet và phần xử lý checkout. Em gọi generateConsolidatedInvoice để tra,
 * finalizeInvoice để chốt, completeZeroBalanceCheckout để hoàn tất khi đủ tiền và các hàm start
 * hoặc confirm cho quyết toán. Chữ ký cho biết dữ liệu đầu vào và kiểu trả về. Phần kiểm tra điều
 * kiện và transaction nằm trong CheckoutServiceImpl với cùng tên hàm.
 *
 * @author Module 5 Team
 */
public interface CheckoutService {

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm reconcilePayment dùng để Đối chiếu chứng từ, mã lần thu và số tiền
  // đã xác minh để cập nhật trạng thái giao dịch. Đọc các tham số để xác định dữ liệu đầu vào;
  // các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / reconcilePayment()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : reconcilePayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Đối chiếu kết quả ngân hàng và cập nhật lần thanh toán đang vướng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21/UC22 — Đây là hợp đồng mà Servlet gọi. Ctrl+bấm có thể dừng ở khai báo hàm. Mở
   * CheckoutServiceImpl rồi tìm đúng tên hàm. generateConsolidatedInvoice tra dữ liệu,
   * finalizeInvoice chốt, các hàm start hoặc confirm xử lý quyết toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Resolves a pending gateway attempt using an explicitly verified bank outcome and audit
   * evidence.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Dùng kết quả đã xác minh của ngân hàng để xử lý attempt chờ và mở lại hóa đơn khi cần.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi reconcilePayment. Đối chiếu chứng từ, mã lần thu và số tiền đã xác minh để cập nhật
   * trạng thái giao dịch.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / reconcilePayment()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : reconcilePayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: reconcilePayment(com.grandhaven.dto.request.ReconcilePaymentRequest
  // request) là hợp đồng nhận com.grandhaven.dto.request.ReconcilePaymentRequest request và trả
  // void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency
  // mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : reconcilePayment
  // CHỌN ĐÚNG THAM SỐ: reconcilePayment(ReconcilePaymentRequest request)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void reconcilePayment(com.grandhaven.dto.request.ReconcilePaymentRequest request)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm retryUnpaidSandboxPayment dùng để Kiểm tra lần Sandbox được khai
  // báo chưa thu tiền trước khi mở lại hồ sơ để thử thanh toán. Đọc các tham số để xác định dữ
  // liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống
  // database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / retryUnpaidSandboxPayment()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : retryUnpaidSandboxPayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Mở lại lần thử Sandbox đã xác nhận chưa thu tiền.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Reopens an unpaid VNPay Sandbox attempt after the operator confirms it was not paid.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22. Real transfers and attempts awaiting reconciliation require verified evidence.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi retryUnpaidSandboxPayment. Kiểm tra lần Sandbox được khai báo chưa thu tiền trước khi mở
   * lại hồ sơ để thử thanh toán.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / retryUnpaidSandboxPayment()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : retryUnpaidSandboxPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param reference mã tham chiếu của giao dịch
   * @param accountId mã tài khoản thực hiện thao tác
   * @param confirmedUnpaid xác nhận lần thử trước chưa thu tiền
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: retryUnpaidSandboxPayment(int roomBookingId,String reference,int
  // accountId,boolean confirmedUnpaid) là hợp đồng nhận int roomBookingId,String reference,int
  // accountId,boolean confirmedUnpaid và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng
  // Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : retryUnpaidSandboxPayment
  // CHỌN ĐÚNG THAM SỐ: retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void retryUnpaidSandboxPayment(int roomBookingId, String reference, int accountId,

      boolean confirmedUnpaid) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm generateConsolidatedInvoice dùng để Tra và tổng hợp hóa đơn của
  // phòng, trả DTO chứa phí, số dư và các điều kiện xử lý cho màn hình. Đọc các tham số để xác
  // định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống
  // database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / generateConsolidatedInvoice()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : generateConsolidatedInvoice
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC21 — Tổng hợp hóa đơn cho từng phòng đặt.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Reads the current invoice summary without finalizing or settling it.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Hợp đồng đọc hóa đơn bằng mã phòng và mã người thao tác. Mở CheckoutServiceImpl để xem
   * phần truy vấn và tính số dư.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Servlet truyền mã phòng đặt và tài khoản thao tác. Implementation gom hồ sơ, dòng phí và giao
   * dịch thành DTO cho JSP.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi generateConsolidatedInvoice. Tra và tổng hợp hóa đơn của phòng, trả DTO chứa phí, số dư
   * và các điều kiện xử lý cho màn hình.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / generateConsolidatedInvoice()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : generateConsolidatedInvoice
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: generateConsolidatedInvoice(int roomBookingId,int accountId) là hợp
  // đồng nhận int roomBookingId,int accountId và trả FolioSummaryResponse. Interface chưa chạy
  // nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : generateConsolidatedInvoice
  // CHỌN ĐÚNG THAM SỐ: generateConsolidatedInvoice(int roomBookingId,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  FolioSummaryResponse generateConsolidatedInvoice(int roomBookingId, int accountId)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm finalizeInvoice dùng để Kiểm tra rồi chốt số dư, cập nhật folio
  // Finalized để chuẩn bị quyết toán. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / finalizeInvoice()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : finalizeInvoice
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC21 — Kiểm tra và chốt hóa đơn sau khi đối chiếu với khách.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Confirms the invoice snapshot after checking pending services and the actor's role.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Hợp đồng chốt folio. roomBookingId chọn phòng cần chốt, accountId dùng để kiểm tra quyền
   * và ghi audit.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Thao tác chốt chuyển Folio sang Finalized khi đủ điều kiện. Servlet đọc lại hóa đơn sau khi
   * thao tác kết thúc.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi finalizeInvoice. Kiểm tra rồi chốt số dư, cập nhật folio Finalized để chuẩn bị quyết
   * toán.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / finalizeInvoice()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : finalizeInvoice
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: finalizeInvoice(int roomBookingId,int accountId) là hợp đồng nhận int
  // roomBookingId,int accountId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được
  // khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : finalizeInvoice
  // CHỌN ĐÚNG THAM SỐ: finalizeInvoice(int roomBookingId,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void finalizeInvoice(int roomBookingId, int accountId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm adjustLineItem dùng để Kiểm tra quyền sửa và cập nhật dòng phí
  // thuộc đúng folio; hồ sơ cần được kiểm tra và chốt lại. Đọc các tham số để xác định dữ liệu
  // đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / adjustLineItem()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : adjustLineItem
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC21 — Điều chỉnh số tiền của một dòng phí rồi mở lại hồ sơ để chốt.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Adjusts an eligible charge and invalidates the previous invoice confirmation.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Hợp đồng sửa một dòng phí. lineItemId chọn dòng, BigDecimal mang số tiền mới chính xác.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi adjustLineItem. Kiểm tra quyền sửa và cập nhật dòng phí thuộc đúng folio; hồ sơ cần được
   * kiểm tra và chốt lại.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / adjustLineItem()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : adjustLineItem
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param lineItemId mã dòng phí cần điều chỉnh
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int
  // accountId) là hợp đồng nhận int roomBookingId,int lineItemId,BigDecimal amount,int accountId và
  // trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo
  // dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : adjustLineItem
  // CHỌN ĐÚNG THAM SỐ: adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void adjustLineItem(int roomBookingId, int lineItemId, BigDecimal amount, int accountId)
      throws SQLException;

  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng processFinalPaymentAndCheckout khai báo tên chức năng, dữ
  //   liệu đầu vào và kiểu kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở
  //   CheckoutServiceImpl.java và tìm đúng hàm processFinalPaymentAndCheckout để chứng minh cách
  //   thực hiện. Connection nếu có giúp các DAO dùng chung transaction của Service.
  /**
   * UC22 — Ghi nhận quyết toán đã xác nhận và hoàn tất trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Records the final settlement and closes the stay in one transaction.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / processFinalPaymentAndCheckout()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : processFinalPaymentAndCheckout
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  boolean processFinalPaymentAndCheckout(PaymentRequest request, int roomBookingId)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm completeZeroBalanceCheckout dùng để Đọc lại số dư; chỉ hoàn tất
  // trả phòng khi số dư thực tế bằng 0. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / completeZeroBalanceCheckout()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : completeZeroBalanceCheckout
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Hoàn tất trả phòng khi số dư thực tế bằng không.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Completes checkout when the finalized folio has no outstanding balance.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: A fully prepaid stay must not create a zero-value payment or call an external gateway.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Hợp đồng hoàn tất cho phòng đã trả đủ. Implementation kiểm tra folio Finalized và số dư
   * 0.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Thao tác dành cho số dư bằng 0. Implementation tra lại số dư từ dữ liệu hệ thống rồi hoàn tất
   * trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi completeZeroBalanceCheckout. Đọc lại số dư; chỉ hoàn tất trả phòng khi số dư thực tế
   * bằng 0.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / completeZeroBalanceCheckout()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : completeZeroBalanceCheckout
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: completeZeroBalanceCheckout(int roomBookingId,int accountId) là hợp
  // đồng nhận int roomBookingId,int accountId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối
  // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : completeZeroBalanceCheckout
  // CHỌN ĐÚNG THAM SỐ: completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void completeZeroBalanceCheckout(int roomBookingId, int accountId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm startVnpayPayment dùng để Kiểm tra yêu cầu, tạo lần quyết toán
  // Pending và trả URL có chữ ký cho trình duyệt mở VNPay. Đọc các tham số để xác định dữ liệu
  // đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / startVnpayPayment()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : startVnpayPayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Khởi tạo lần thanh toán và trả URL VNPay có chữ ký.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Hợp đồng tạo URL để Servlet chuyển trình duyệt sang VNPay. DTO mang mã hóa đơn, người
   * thao tác và số tiền.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Thao tác nhận thông tin quyết toán và trả URL để Servlet redirect sang VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi startVnpayPayment. Kiểm tra yêu cầu, tạo lần quyết toán Pending và trả URL có chữ ký cho
   * trình duyệt mở VNPay.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / startVnpayPayment()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : startVnpayPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param clientIp địa chỉ IP phía gửi yêu cầu
   * @return URL thanh toán VNPay đã được tạo và ký
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  String startVnpayPayment(PaymentRequest request, int roomBookingId, String clientIp)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm startVnpayPayment dùng để Kiểm tra yêu cầu, tạo lần quyết toán
  // Pending và trả URL có chữ ký cho trình duyệt mở VNPay. Đọc các tham số để xác định dữ liệu
  // đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / startVnpayPayment()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : startVnpayPayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Khởi tạo lần thanh toán và trả URL VNPay có chữ ký.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi startVnpayPayment. Kiểm tra yêu cầu, tạo lần quyết toán Pending và trả URL có chữ ký cho
   * trình duyệt mở VNPay.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param clientIp địa chỉ IP phía gửi yêu cầu
   * @param bankCode mã kênh ngân hàng của VNPay
   * @return URL thanh toán VNPay đã được tạo và ký
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: startVnpayPayment(PaymentRequest request,int roomBookingId,String
  // clientIp,String bankCode) là hợp đồng nhận PaymentRequest request,int roomBookingId,String
  // clientIp,String bankCode và trả String. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được
  // khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : startVnpayPayment
  // CHỌN ĐÚNG THAM SỐ: startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  String startVnpayPayment(
      PaymentRequest request, int roomBookingId, String clientIp, String bankCode) throws SQLException;

  // [M5 3 - GIẢI THÍCH CODE] Hàm startVietQrTransfer dùng để Tạo lần chuyển khoản sau khi kiểm tra
  //   hóa đơn rồi trả thông tin QR cho Servlet. Đọc các tham số để xác định dữ liệu đầu vào; các
  //   dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  /**
   * UC22 — Khởi tạo lần chuyển khoản và dữ liệu hiển thị VietQR.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Creates a pending personal-bank transfer and returns QR details for the exact invoice
   * balance.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-02: the invoice must be finalized before a settlement can be created. BR-07: the pending
   * payment is recorded in the same service transaction.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Trả dữ liệu hiển thị QR, mã lần chuyển khoản và số tiền cho ProcessPaymentServlet.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Thao tác trả số tiền, mã lần thu và ảnh QR để Servlet forward sang vietqr.jsp.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi startVietQrTransfer. Tạo lần chuyển khoản sau khi kiểm tra hóa đơn rồi trả thông tin QR
   * cho Servlet.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / startVietQrTransfer()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : startVietQrTransfer
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: startVietQrTransfer(PaymentRequest request,int roomBookingId) là hợp
  // đồng nhận PaymentRequest request,int roomBookingId và trả VietQrTransferResponse. Interface
  // chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : startVietQrTransfer
  // CHỌN ĐÚNG THAM SỐ: startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  VietQrTransferResponse startVietQrTransfer(PaymentRequest request, int roomBookingId)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm confirmVietQrTransfer dùng để Đối chiếu lần chuyển khoản và cập
  // nhật trả phòng khi xác nhận hợp lệ. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutService.java / confirmVietQrTransfer()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : confirmVietQrTransfer
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC22 — Xác nhận lần chuyển khoản đã được lễ tân đối chiếu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Completes checkout only after the receptionist verifies that the bank credit arrived.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-03: the actor must be an authorized receptionist. BR-07: payment, folio, booking and villa
   * state transition in one transaction.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Nhận reference của lần chuyển khoản và bankReference lễ tân đã đối chiếu. Service xác
   * nhận trước khi hoàn tất.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi confirmVietQrTransfer. Đối chiếu lần chuyển khoản và cập nhật trả phòng khi xác nhận hợp
   * lệ.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / confirmVietQrTransfer()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : confirmVietQrTransfer
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param reference mã tham chiếu của giao dịch
   * @param bankReference mã giao dịch ngân hàng để truy vết khoản chuyển khoản
   * @param accountId mã tài khoản thực hiện thao tác
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: confirmVietQrTransfer(int roomBookingId,String reference,String
  // bankReference,int accountId) là hợp đồng nhận int roomBookingId,String reference,String
  // bankReference,int accountId và trả boolean. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl
  // được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : confirmVietQrTransfer
  // CHỌN ĐÚNG THAM SỐ: confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  boolean confirmVietQrTransfer(

      int roomBookingId, String reference, String bankReference, int accountId) throws SQLException;

  // [M5 3 - GIẢI THÍCH CODE] Hàm handleVnpayNotification dùng để Kiểm tra kết quả có chữ ký và đối
  //   chiếu giao dịch trước khi cập nhật thanh toán. Đọc các tham số để xác định dữ liệu đầu vào;
  //   các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  /**
   * UC22 — Xác minh callback và cập nhật kết quả giao dịch VNPay.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Validates the signed gateway notification and applies it idempotently.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Hợp đồng xử lý IPN. Giá trị trả về là mã phản hồi VNPay, Servlet dùng để dựng JSON.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi handleVnpayNotification. Kiểm tra kết quả có chữ ký và đối chiếu giao dịch trước khi cập
   * nhật thanh toán.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / handleVnpayNotification()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : handleVnpayNotification
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param parameters các tham số cần ký hoặc xác minh
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: handleVnpayNotification(Map<String, String> parameters) là hợp đồng
  // nhận Map<String, String> parameters và trả String. Interface chưa chạy nghiệp vụ/SQL; đối tượng
  // Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : handleVnpayNotification
  // CHỌN ĐÚNG THAM SỐ: handleVnpayNotification(Map<String, String> params)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  String handleVnpayNotification(Map<String, String> parameters) throws SQLException;

  // [M5 3 - GIẢI THÍCH CODE] Hàm handleVnpaySandboxReturn dùng để Kiểm tra kết quả và phiên thao
  //   tác khi trình duyệt quay về từ Sandbox. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
  //   bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  /**
   * UC22 — Xác minh kết quả khi trình duyệt quay về từ Sandbox.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Verifies a Sandbox browser return for the signed-in checkout operator, then reads its receipt.
   * Production payments still require IPN; repeated returns must not collect funds twice.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi handleVnpaySandboxReturn. Kiểm tra kết quả và phiên thao tác khi trình duyệt quay về từ
   * Sandbox.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutService.java / handleVnpaySandboxReturn()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : handleVnpaySandboxReturn
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param parameters các tham số cần ký hoặc xác minh
   * @param accountId mã tài khoản thực hiện thao tác
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: handleVnpaySandboxReturn(Map<String, String> parameters,int
  // accountId) là hợp đồng nhận Map<String, String> parameters,int accountId và trả
  // FolioSummaryResponse. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi
  // khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM : handleVnpaySandboxReturn
  // CHỌN ĐÚNG THAM SỐ: handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  FolioSummaryResponse handleVnpaySandboxReturn(Map<String, String> parameters, int accountId)
      throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
