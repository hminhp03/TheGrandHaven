/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/Folio.java
 * VAI TRÒ: Model/DTO giữ dữ liệu trong RAM; getter/setter không tự SELECT/UPDATE.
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
 * FILE       : src/java/com/grandhaven/model/Folio.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getBalanceDue; setBalanceDue.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt Folio vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ và
//   tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.FolioStatus để dùng enum trạng thái/loại
//   giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.FolioStatus;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Folio ánh xạ dữ liệu nghiệp vụ giữa DAO và Service.
 *
 * <p>Layer: Model
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02, BR-07
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Mỗi field tương ứng 1 cột trong bảng.
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Tên cột snake_case (SQL) → field camelCase (Java).
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Em dùng model Folio để mang các cột của hồ sơ chi phí giữa DAO và Service. roomBookingId nối hồ
 * sơ với một phòng đặt, folioId nối với dòng phí và giao dịch. Setter đổi giá trị trong đối tượng
 * Java; lệnh DAO update mới ghi xuống SQL Server. Khi cần hiển thị hóa đơn tổng hợp, Service tạo
 * FolioSummaryResponse từ các dữ liệu liên quan.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : Folio.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : summary
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp Folio ánh xạ dữ liệu bảng folio; các field/getter/setter
//   chưa tự ghi SQL.
public class Folio {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : Folio.java
  // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM    : summary
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private folioId kiểu int để giữ mã hồ sơ chi phí
  // (folio). DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  //
  // --------------------------------------------------------------------------
  private int folioId; // ← folio_id (PK)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private roomBookingId kiểu int để giữ mã của từng
  //   phòng đặt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private int roomBookingId; // ← room_booking_id (FK → room_booking)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalPackageCost kiểu BigDecimal để giữ tổng
  //   chi phí gói nghỉ dưỡng. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay
  //   lưu database.
  private BigDecimal totalPackageCost; // ← total_package_cost
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalExtraSpa kiểu BigDecimal để giữ tổng phí
  //   Spa phát sinh. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private BigDecimal totalExtraSpa; // ← total_extra_spa
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalExtraFb kiểu BigDecimal để giữ tổng phí
  //   ăn uống phát sinh. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private BigDecimal totalExtraFb; // ← total_extra_fb
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalMinibar kiểu BigDecimal để giữ tổng phí
  //   minibar. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private BigDecimal totalMinibar; // ← total_minibar
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalLaundry kiểu BigDecimal để giữ tổng phí
  //   giặt ủi. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private BigDecimal totalLaundry; // ← total_laundry
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private depositPaid kiểu BigDecimal để giữ tiền trả
  //   trước đang lưu trong hồ sơ. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ
  //   hay lưu database.
  private BigDecimal depositPaid; // ← deposit_paid
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private balanceDue kiểu BigDecimal để giữ số dư còn
  //   phải quyết toán. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private BigDecimal balanceDue; // ← balance_due
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private folioStatus kiểu FolioStatus để giữ trạng thái
  //   hồ sơ chi phí. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private FolioStatus folioStatus; // ← folio_status: Open | Finalized | Paid
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private generatedAt kiểu LocalDateTime để giữ thời
  //   điểm lập hồ sơ. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private LocalDateTime generatedAt;

  /**
   * Khởi tạo Folio với cấu hình hoặc các thành phần được truyền vào.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * ← generated_at
   */
  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng Folio để các bước sau điền dữ liệu. Nếu
  //   thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định hoặc giá
  //   trị khởi tạo đã khai báo.
  public Folio() {}

  /**
   * Trả về mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường folioId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getFolioId trả mã hồ sơ chi phí (folio) đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getFolioId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getFolioId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFolioId() là getter cho folioId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ chi phí (folio) đang giữ trong folioId cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return folioId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường folioId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setFolioId nhận tham số folioId rồi gán vào trường this.folioId
  // (mã hồ sơ chi phí (folio)). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  // truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setFolioId(int folioId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFolioId(int folioId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setFolioId(int folioId) là setter cho folioId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ chi phí (folio) (folioId) vào trường this.folioId của
    // đối tượng hiện tại (mã hồ sơ chi phí (folio)). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.folioId = folioId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường roomBookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getRoomBookingId trả mã của từng phòng đặt đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getRoomBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getRoomBookingId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getRoomBookingId() là getter cho roomBookingId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getRoomBookingId và biến nhận/cấp giá trị roomBookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã của từng phòng đặt đang giữ trong roomBookingId cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường roomBookingId của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setRoomBookingId nhận tham số roomBookingId rồi gán vào trường
  // this.roomBookingId (mã của từng phòng đặt). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setRoomBookingId(int roomBookingId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setRoomBookingId(int roomBookingId) là setter cho roomBookingId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã của từng phòng đặt (roomBookingId) vào trường
    // this.roomBookingId của đối tượng hiện tại (mã của từng phòng đặt). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.roomBookingId = roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về chi phí gói nghỉ dưỡng của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalPackageCost để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return chi phí gói nghỉ dưỡng của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalPackageCost trả tổng chi phí gói nghỉ dưỡng đang có
  // trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  // liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getTotalPackageCost()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalPackageCost() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalPackageCost() là getter cho totalPackageCost.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng chi phí gói nghỉ dưỡng đang giữ trong totalPackageCost cho
    // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalPackageCost;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalPackageCost. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán chi phí gói nghỉ dưỡng của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalPackageCost của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalPackageCost chi phí gói nghỉ dưỡng của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalPackageCost nhận tham số totalPackageCost rồi gán vào
  // trường this.totalPackageCost (tổng chi phí gói nghỉ dưỡng). Đây là đổi đối tượng trong bộ
  // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setTotalPackageCost(BigDecimal totalPackageCost)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalPackageCost(BigDecimal totalPackageCost) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalPackageCost(BigDecimal totalPackageCost) là setter cho
    // totalPackageCost.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng chi phí gói nghỉ dưỡng (totalPackageCost) vào trường
    // this.totalPackageCost của đối tượng hiện tại (tổng chi phí gói nghỉ dưỡng). this phân biệt
    // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.totalPackageCost = totalPackageCost;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalPackageCost. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về tổng phí Spa phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalExtraSpa để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí Spa phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalExtraSpa trả tổng phí Spa phát sinh đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getTotalExtraSpa()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalExtraSpa() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalExtraSpa() là getter cho totalExtraSpa.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí Spa phát sinh đang giữ trong totalExtraSpa cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalExtraSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalExtraSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán tổng phí Spa phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalExtraSpa của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalExtraSpa tổng phí Spa phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalExtraSpa nhận tham số totalExtraSpa rồi gán vào trường
  // this.totalExtraSpa (tổng phí Spa phát sinh). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setTotalExtraSpa(BigDecimal totalExtraSpa)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalExtraSpa(BigDecimal totalExtraSpa) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalExtraSpa(BigDecimal totalExtraSpa) là setter cho
    // totalExtraSpa.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí Spa phát sinh (totalExtraSpa) vào trường
    // this.totalExtraSpa của đối tượng hiện tại (tổng phí Spa phát sinh). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalExtraSpa = totalExtraSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalExtraSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về tổng phí ăn uống phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalExtraFb để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí ăn uống phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalExtraFb trả tổng phí ăn uống phát sinh đang có trong
  // đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  // trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getTotalExtraFb()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalExtraFb() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalExtraFb() là getter cho totalExtraFb.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí ăn uống phát sinh đang giữ trong totalExtraFb cho bên
    // gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    // liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalExtraFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalExtraFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán tổng phí ăn uống phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalExtraFb của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalExtraFb tổng phí ăn uống phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalExtraFb nhận tham số totalExtraFb rồi gán vào trường
  // this.totalExtraFb (tổng phí ăn uống phát sinh). Đây là đổi đối tượng trong bộ nhớ; khi cần
  // lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setTotalExtraFb(BigDecimal totalExtraFb)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalExtraFb(BigDecimal totalExtraFb) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalExtraFb(BigDecimal totalExtraFb) là setter cho
    // totalExtraFb.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí ăn uống phát sinh (totalExtraFb) vào trường
    // this.totalExtraFb của đối tượng hiện tại (tổng phí ăn uống phát sinh). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalExtraFb = totalExtraFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalExtraFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về tổng phí minibar.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalMinibar để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí minibar
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalMinibar trả tổng phí minibar đang có trong đối tượng.
  // Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getTotalMinibar()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalMinibar() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalMinibar() là getter cho totalMinibar.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí minibar đang giữ trong totalMinibar cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalMinibar;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalMinibar. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán tổng phí minibar.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalMinibar của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalMinibar tổng phí minibar
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalMinibar nhận tham số totalMinibar rồi gán vào trường
  // this.totalMinibar (tổng phí minibar). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  // phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setTotalMinibar(BigDecimal totalMinibar)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalMinibar(BigDecimal totalMinibar) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalMinibar(BigDecimal totalMinibar) là setter cho
    // totalMinibar.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí minibar (totalMinibar) vào trường this.totalMinibar của
    // đối tượng hiện tại (tổng phí minibar). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalMinibar = totalMinibar;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalMinibar. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về tổng phí giặt ủi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalLaundry để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí giặt ủi
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalLaundry trả tổng phí giặt ủi đang có trong đối tượng.
  // Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getTotalLaundry()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalLaundry() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalLaundry() là getter cho totalLaundry.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí giặt ủi đang giữ trong totalLaundry cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalLaundry;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalLaundry. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán tổng phí giặt ủi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalLaundry của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalLaundry tổng phí giặt ủi
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalLaundry nhận tham số totalLaundry rồi gán vào trường
  // this.totalLaundry (tổng phí giặt ủi). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  // phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setTotalLaundry(BigDecimal totalLaundry)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalLaundry(BigDecimal totalLaundry) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalLaundry(BigDecimal totalLaundry) là setter cho
    // totalLaundry.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí giặt ủi (totalLaundry) vào trường this.totalLaundry của
    // đối tượng hiện tại (tổng phí giặt ủi). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalLaundry = totalLaundry;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalLaundry. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về phần tiền đặt trước.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường depositPaid để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return phần tiền đặt trước
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getDepositPaid trả tiền trả trước đang lưu trong hồ sơ đang có
  // trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  // liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getDepositPaid()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getDepositPaid() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getDepositPaid() là getter cho depositPaid.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getDepositPaid và biến nhận/cấp giá trị depositPaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tiền trả trước đang lưu trong hồ sơ đang giữ trong depositPaid
    // cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return depositPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getDepositPaid. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán phần tiền đặt trước.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường depositPaid của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param depositPaid phần tiền đặt trước
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setDepositPaid nhận tham số depositPaid rồi gán vào trường
  // this.depositPaid (tiền trả trước đang lưu trong hồ sơ). Đây là đổi đối tượng trong bộ nhớ;
  // khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setDepositPaid(BigDecimal depositPaid)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setDepositPaid(BigDecimal depositPaid) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setDepositPaid(BigDecimal depositPaid) là setter cho depositPaid.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setDepositPaid và biến nhận/cấp giá trị depositPaid.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi setDepositPaid và biến nhận/cấp giá trị depositPaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tiền trả trước đang lưu trong hồ sơ (depositPaid) vào trường
    // this.depositPaid của đối tượng hiện tại (tiền trả trước đang lưu trong hồ sơ). this phân
    // biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.depositPaid = depositPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setDepositPaid. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường balanceDue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp
   * hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getBalanceDue trả số dư còn phải quyết toán đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó. Phép tính số dư nằm ở FolioCalculator.calculate, còn getter chỉ lấy kết quả để tầng gọi
  // sử dụng.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getBalanceDue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getBalanceDue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getBalanceDue() là getter cho balanceDue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả số dư còn phải quyết toán đang giữ trong balanceDue cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return balanceDue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getBalanceDue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường balanceDue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param balanceDue số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính
   * tổng hợp hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setBalanceDue nhận tham số balanceDue rồi gán vào trường
  // this.balanceDue (số dư còn phải quyết toán). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setBalanceDue(BigDecimal balanceDue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBalanceDue(BigDecimal balanceDue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBalanceDue(BigDecimal balanceDue) là setter cho balanceDue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CẦN CHỈ: câu gọi setBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số dư còn phải quyết toán (balanceDue) vào trường
    // this.balanceDue của đối tượng hiện tại (số dư còn phải quyết toán). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.balanceDue = balanceDue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBalanceDue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về trạng thái Open, Finalized hoặc Paid của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường folioStatus để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return trạng thái Open, Finalized hoặc Paid của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getFolioStatus trả trạng thái hồ sơ chi phí đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getFolioStatus()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public FolioStatus getFolioStatus() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFolioStatus() là getter cho folioStatus.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CẦN CHỈ: câu gọi getFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả trạng thái hồ sơ chi phí đang giữ trong folioStatus cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return folioStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getFolioStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trạng thái Open, Finalized hoặc Paid của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường folioStatus của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param folioStatus trạng thái Open, Finalized hoặc Paid của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setFolioStatus nhận tham số folioStatus rồi gán vào trường
  // this.folioStatus (trạng thái hồ sơ chi phí). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setFolioStatus(FolioStatus folioStatus)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFolioStatus(FolioStatus folioStatus) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setFolioStatus(FolioStatus folioStatus) là setter cho folioStatus.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CẦN CHỈ: câu gọi setFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa trạng thái hồ sơ chi phí (folioStatus) vào trường
    // this.folioStatus của đối tượng hiện tại (trạng thái hồ sơ chi phí). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.folioStatus = folioStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc trường generatedAt của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường generatedAt để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return generatedAt của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getGeneratedAt trả thời điểm lập hồ sơ đang có trong đối tượng.
  // Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: getGeneratedAt()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public LocalDateTime getGeneratedAt() {
    // [M5 3 - GIẢI THÍCH CODE] Trả thời điểm lập hồ sơ đang giữ trong generatedAt cho bên gọi. Khi
    //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    //   về để dựng phản hồi.
    return generatedAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGeneratedAt. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trường generatedAt của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường generatedAt của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param generatedAt dữ liệu generatedAt dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setGeneratedAt nhận tham số generatedAt rồi gán vào trường
  // this.generatedAt (thời điểm lập hồ sơ). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Folio.java
  // HÀM HIỆN TẠI: setGeneratedAt(LocalDateTime generatedAt)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
  // TÌM HÀM   : mapRow(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGeneratedAt(LocalDateTime generatedAt) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGeneratedAt(LocalDateTime generatedAt) là setter cho
    // generatedAt.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : mapRow
    // CẦN CHỈ: câu gọi setGeneratedAt và biến nhận/cấp giá trị generatedAt.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa thời điểm lập hồ sơ (generatedAt) vào trường this.generatedAt
    // của đối tượng hiện tại (thời điểm lập hồ sơ). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.generatedAt = generatedAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGeneratedAt. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp Folio.
}
