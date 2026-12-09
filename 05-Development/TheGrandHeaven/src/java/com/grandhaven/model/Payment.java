/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/Payment.java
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
 * FILE       : src/java/com/grandhaven/model/Payment.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getPaymentId; setPaymentId; getFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt Payment vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentMethod để dùng enum trạng
//   thái/loại giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentMethod;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentStatus để dùng enum trạng
//   thái/loại giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentStatus;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentType để dùng enum trạng thái/loại
//   giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentType;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Payment ánh xạ dữ liệu nghiệp vụ giữa DAO và Service.
 *
 * <p>Layer: Model
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Em dùng Payment để biểu diễn một giao dịch gắn với folio, gồm số tiền, phương thức, loại và trạng
 * thái. DAO ánh xạ dòng SQL vào model khi đọc, hoặc lấy giá trị từ model để INSERT. FolioCalculator
 * chỉ tính giao dịch Completed vào số tiền đã trả và xử lý hoàn tiền theo loại giao dịch. Vì vậy
 * giao dịch Pending vẫn cần bước xác nhận kết quả.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : Payment.java
 * MỞ FILE    : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
 * TÌM HÀM    : mapResultSetToPayment
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : Payment.java
 * MỞ FILE    : src/java/com/grandhaven/util/FolioCalculator.java
 * TÌM HÀM    : calculate
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp Payment ánh xạ dữ liệu bảng payment; các
//   field/getter/setter chưa tự ghi SQL.
public class Payment {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : Payment.java
  // GIỮ FILE   : src/java/com/grandhaven/model/Payment.java
  // TÌM HÀM    : getPaymentStatus
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private paymentId kiểu int để giữ mã giao dịch thanh
  // toán. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  //
  // --------------------------------------------------------------------------
  private int paymentId; // ← payment_id (PK)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private folioId kiểu int để giữ mã hồ sơ chi phí
  //   (folio). DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private int folioId; // ← folio_id (FK → folio)
  // [M5 3 - GIẢI THÍCH CODE] Bắt đầu khai báo trường private kiểu PaymentType. Tên trường ở dòng
  //   tiếp theo; hai dòng là một khai báo.
  private PaymentType
      // [M5 3 - GIẢI THÍCH CODE] Tên trường paymentType giữ loại giao dịch như đặt trước, quyết
      //   toán hoặc hoàn tiền, dùng kiểu enum đã khai báo ở dòng trên.
      paymentType; // ← payment_type: Deposit | Final Settlement | Point of Use | Refund
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private amount kiểu BigDecimal để giữ số tiền. DAO
  //   dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private BigDecimal amount; // ← amount (DECIMAL(18,2))
  // [M5 3 - GIẢI THÍCH CODE] Bắt đầu khai báo trường private kiểu PaymentMethod. Tên trường ở dòng
  //   tiếp theo; hai dòng là một khai báo.
  private PaymentMethod
      // [M5 3 - GIẢI THÍCH CODE] Tên trường paymentMethod giữ phương thức thanh toán, dùng kiểu
      //   enum đã khai báo ở dòng trên.
      paymentMethod; // ← payment_method: Cash | Credit Card | VNPay | Bank Transfer
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private gatewayRef kiểu String để giữ mã tham chiếu
  //   giao dịch. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private String gatewayRef; // ← gateway_ref (nullable)
  // [M5 3 - GIẢI THÍCH CODE] Bắt đầu khai báo trường private kiểu PaymentStatus. Tên trường ở dòng
  //   tiếp theo; hai dòng là một khai báo.
  private PaymentStatus
      // [M5 3 - GIẢI THÍCH CODE] Tên trường paymentStatus giữ trạng thái giao dịch, dùng kiểu enum
      //   đã khai báo ở dòng trên.
      paymentStatus; // ← payment_status: Pending | Completed | Pending Reconciliation | Failed
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private paidAt kiểu LocalDateTime để giữ thời điểm
  //   thanh toán. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private LocalDateTime paidAt;

  /**
   * Khởi tạo Payment với cấu hình hoặc các thành phần được truyền vào.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * ← paid_at (nullable)
   */
  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng Payment để các bước sau điền dữ liệu.
  //   Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định hoặc
  //   giá trị khởi tạo đã khai báo.
  public Payment() {}

  /**
   * Đọc trường paymentId của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường paymentId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return paymentId của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentId trả mã giao dịch thanh toán đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getPaymentId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getPaymentId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentId() là getter cho paymentId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : startVnpayPayment
    // CẦN CHỈ: câu gọi getPaymentId và biến nhận/cấp giá trị paymentId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : startVietQrTransfer
    // CẦN CHỈ: câu gọi getPaymentId và biến nhận/cấp giá trị paymentId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã giao dịch thanh toán đang giữ trong paymentId cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return paymentId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPaymentId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trường paymentId của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường paymentId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param paymentId dữ liệu paymentId dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentId nhận tham số paymentId rồi gán vào trường
  // this.paymentId (mã giao dịch thanh toán). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setPaymentId(int paymentId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPaymentId(int paymentId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentId(int paymentId) là setter cho paymentId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setPaymentId và biến nhận/cấp giá trị paymentId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi setPaymentId và biến nhận/cấp giá trị paymentId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã giao dịch thanh toán (paymentId) vào trường this.paymentId
    // của đối tượng hiện tại (mã giao dịch thanh toán). this phân biệt field với tham số trùng
    // tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.paymentId = paymentId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPaymentId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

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
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getFolioId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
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
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setFolioId(int folioId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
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
   * Trả về loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường paymentType để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentType trả loại giao dịch như đặt trước, quyết toán
  // hoặc hoàn tiền đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  // DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getPaymentType()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public PaymentType getPaymentType() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentType() là getter cho paymentType.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getPaymentType và biến nhận/cấp giá trị paymentType.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getPaymentType và biến nhận/cấp giá trị paymentType.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền đang giữ
    // trong paymentType cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return paymentType;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPaymentType. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường paymentType của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param paymentType loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentType nhận tham số paymentType rồi gán vào trường
  // this.paymentType (loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền). Đây là đổi đối
  // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setPaymentType(PaymentType paymentType)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPaymentType(PaymentType paymentType) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentType(PaymentType paymentType) là setter cho paymentType.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setPaymentType và biến nhận/cấp giá trị paymentType.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setPaymentType và biến nhận/cấp giá trị paymentType.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền
    // (paymentType) vào trường this.paymentType của đối tượng hiện tại (loại giao dịch như đặt
    // trước, quyết toán hoặc hoàn tiền). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.paymentType = paymentType;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPaymentType. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về số tiền của thao tác hoặc giao dịch đang xử lý.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường amount để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return số tiền của thao tác hoặc giao dịch đang xử lý
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getAmount trả số tiền đang có trong đối tượng. Nó không tự
  // SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getAmount()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getAmount() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAmount() là getter cho amount.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getAmount và biến nhận/cấp giá trị amount.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getAmount và biến nhận/cấp giá trị amount.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả số tiền đang giữ trong amount cho bên gọi. Khi đây là getter
    // Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng
    // phản hồi.
    //
    // --------------------------------------------------------------------------
    return amount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAmount. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán số tiền của thao tác hoặc giao dịch đang xử lý.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường amount của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setAmount nhận tham số amount rồi gán vào trường this.amount
  // (số tiền). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến
  // DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setAmount(BigDecimal amount)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAmount(BigDecimal amount) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAmount(BigDecimal amount) là setter cho amount.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số tiền (amount) vào trường this.amount của đối tượng hiện tại
    // (số tiền). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    // Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.amount = amount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAmount. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về phương thức thu tiền của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường paymentMethod để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return phương thức thu tiền của lần giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentMethod trả phương thức thanh toán đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getPaymentMethod()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public PaymentMethod getPaymentMethod() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentMethod() là getter cho paymentMethod.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getPaymentMethod và biến nhận/cấp giá trị paymentMethod.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả phương thức thanh toán đang giữ trong paymentMethod cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return paymentMethod;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPaymentMethod. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán phương thức thu tiền của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường paymentMethod của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentMethod nhận tham số paymentMethod rồi gán vào trường
  // this.paymentMethod (phương thức thanh toán). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setPaymentMethod(PaymentMethod paymentMethod)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPaymentMethod(PaymentMethod paymentMethod) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentMethod(PaymentMethod paymentMethod) là setter cho
    // paymentMethod.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setPaymentMethod và biến nhận/cấp giá trị paymentMethod.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setPaymentMethod và biến nhận/cấp giá trị paymentMethod.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa phương thức thanh toán (paymentMethod) vào trường
    // this.paymentMethod của đối tượng hiện tại (phương thức thanh toán). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.paymentMethod = paymentMethod;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPaymentMethod. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về mã tham chiếu để đối chiếu kết quả thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường gatewayRef để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã tham chiếu để đối chiếu kết quả thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getGatewayRef trả mã tham chiếu giao dịch đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getGatewayRef()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getGatewayRef() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getGatewayRef() là getter cho gatewayRef.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getGatewayRef và biến nhận/cấp giá trị gatewayRef.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã tham chiếu giao dịch đang giữ trong gatewayRef cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return gatewayRef;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGatewayRef. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán mã tham chiếu để đối chiếu kết quả thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường gatewayRef của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param gatewayRef mã tham chiếu để đối chiếu kết quả thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setGatewayRef nhận tham số gatewayRef rồi gán vào trường
  // this.gatewayRef (mã tham chiếu giao dịch). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setGatewayRef(String gatewayRef)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGatewayRef(String gatewayRef) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGatewayRef(String gatewayRef) là setter cho gatewayRef.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setGatewayRef và biến nhận/cấp giá trị gatewayRef.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setGatewayRef và biến nhận/cấp giá trị gatewayRef.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã tham chiếu giao dịch (gatewayRef) vào trường this.gatewayRef
    // của đối tượng hiện tại (mã tham chiếu giao dịch). this phân biệt field với tham số trùng
    // tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.gatewayRef = gatewayRef;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGatewayRef. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về trạng thái của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường paymentStatus để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return trạng thái của lần giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentStatus trả trạng thái giao dịch đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getPaymentStatus()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public PaymentStatus getPaymentStatus() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentStatus() là getter cho paymentStatus.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getPaymentStatus và biến nhận/cấp giá trị paymentStatus.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getPaymentStatus và biến nhận/cấp giá trị paymentStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả trạng thái giao dịch đang giữ trong paymentStatus cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return paymentStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPaymentStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trạng thái của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường paymentStatus của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param paymentStatus trạng thái của lần giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentStatus nhận tham số paymentStatus rồi gán vào trường
  // this.paymentStatus (trạng thái giao dịch). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setPaymentStatus(PaymentStatus paymentStatus)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPaymentStatus(PaymentStatus paymentStatus) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentStatus(PaymentStatus paymentStatus) là setter cho
    // paymentStatus.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setPaymentStatus và biến nhận/cấp giá trị paymentStatus.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setPaymentStatus và biến nhận/cấp giá trị paymentStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa trạng thái giao dịch (paymentStatus) vào trường
    // this.paymentStatus của đối tượng hiện tại (trạng thái giao dịch). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.paymentStatus = paymentStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPaymentStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc trường paidAt của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường paidAt để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return paidAt của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getPaidAt trả thời điểm thanh toán đang có trong đối tượng. Nó
  // không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: getPaidAt()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public LocalDateTime getPaidAt() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaidAt() là getter cho paidAt.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getPaidAt và biến nhận/cấp giá trị paidAt.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả thời điểm thanh toán đang giữ trong paidAt cho bên gọi. Khi đây
    // là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về
    // để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return paidAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPaidAt. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trường paidAt của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường paidAt của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param paidAt dữ liệu paidAt dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setPaidAt nhận tham số paidAt rồi gán vào trường this.paidAt
  // (thời điểm thanh toán). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền
  // đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Payment.java
  // HÀM HIỆN TẠI: setPaidAt(LocalDateTime paidAt)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPaidAt(LocalDateTime paidAt) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaidAt(LocalDateTime paidAt) là setter cho paidAt.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CẦN CHỈ: câu gọi setPaidAt và biến nhận/cấp giá trị paidAt.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : payment
    // CẦN CHỈ: câu gọi setPaidAt và biến nhận/cấp giá trị paidAt.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa thời điểm thanh toán (paidAt) vào trường this.paidAt của đối
    // tượng hiện tại (thời điểm thanh toán). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.paidAt = paidAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPaidAt. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp Payment.
}
