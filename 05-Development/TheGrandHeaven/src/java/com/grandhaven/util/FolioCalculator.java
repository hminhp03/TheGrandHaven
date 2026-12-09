/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/util/FolioCalculator.java
 * VAI TRÒ: Thành phần dùng chung; chỉ giải thích đúng hàm mà Module 5 gọi.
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
 * FILE       : src/java/com/grandhaven/util/FolioCalculator.java
 * VAI TRÒ    : Công cụ hỗ trợ tính tiền, cổng thanh toán hoặc báo cáo của Module 5.
 * BẮT ĐẦU    : Ctrl+F tìm calculate.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.util để Java và NetBeans xác định tên
//   đầy đủ của lớp.
package com.grandhaven.util;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.FolioStatus để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.FolioStatus;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.PaymentStatus để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.constant.PaymentStatus;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.PaymentType để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.PaymentType;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.FolioSummaryResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.FolioSummaryResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Folio để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Folio;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.FolioLineItem để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.model.FolioLineItem;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Payment để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Payment;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.List để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.List;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp FolioCalculator. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * FolioCalculator hỗ trợ tính toán, xuất báo cáo hoặc tích hợp thanh toán của Module 5.
 *
 * <p>Layer: Utility
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-07
 *
 * @author Module 5 Team
 */
public final class FolioCalculator {
  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo FolioCalculator. Các tham số trong chữ ký
  //   là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo FolioCalculator với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/FolioCalculator.java
  // HÀM HIỆN TẠI: FolioCalculator()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private FolioCalculator() {}

  // [M5 3 - GIẢI THÍCH CODE] Hàm tạo DTO hóa đơn, phân nhóm dòng phí M2/M3/M4/M6 và dùng snapshot
  //   khi folio không còn Open. Chỉ payment Completed được tính vào tiền đã trả; Refund được trừ.
  //   Cuối cùng Balance Due bằng tổng các nhóm phí trừ tiền thu ròng, để Servlet/JSP hiển thị.
  /**
   * UC21 — Tính phí, số tiền đã trả và số dư từ dữ liệu của folio.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-07: One ledger source per charge and all completed payments, including refunds.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Calculate.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em tính hóa đơn từ Folio, danh sách dòng phí và danh sách Payment mà Service đã đọc. Các khoản
   * phí được tổng hợp theo nhóm. Với Payment, chỉ giao dịch Completed được tính vào tiền đã trả;
   * giao dịch hoàn tiền làm giảm số đã trả. Cuối hàm, tổng phí trừ tổng đã trả tạo ra balanceDue
   * trong FolioSummaryResponse. Servlet chuyển DTO về invoice.jsp để hiển thị. Ví dụ tổng phí
   * 3.500.000 và đã trả 1.000.000 thì còn 2.500.000. Em tìm setBalanceDue phía dưới để chỉ đúng
   * phép trừ.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : FolioCalculator.java / calculate()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : summary
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param folio dữ liệu folio dùng trong bước xử lý này
   * @param items dữ liệu items dùng trong bước xử lý này
   * @param payments danh sách giao dịch gắn với hồ sơ
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  public static FolioSummaryResponse calculate(

      Folio folio, List<FolioLineItem> items, List<Payment> payments) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Giải thích vì sao trên hóa đơn ra số tiền Balance Due.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Pending chưa trừ nợ; zero đổi null tiền thành 0; BigDecimal cộng trừ tiền.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Nhóm phí M2/M3/M4/M6; M6 tách giặt là/minibar. Không có dòng M2 thì dùng
    // giá gói Folio. Folio không Open dùng số nhóm phí đã lưu. Chỉ Payment Completed cộng vào paid
    // ròng; Refund Completed trừ khỏi paid.
    // DỮ LIỆU RA / MÀN HÌNH: totalCharges là tổng 5 nhóm; balanceDue = totalCharges - paid. Setter
    // gán FolioSummaryResponse, không UPDATE DB. return summary -> Service.summary -> Servlet ->
    // request invoice -> JSP invoice.balanceDue.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/util/FolioCalculator.java — calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    // MỞ FILE : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
    // TÌM HÀM : getBalanceDue
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getBalanceDue()
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // [M5 3 - GIẢI THÍCH CODE] BR-07: UC21 — Tính phí, số tiền đã trả và số dư từ dữ liệu của
    // folio. Em tạo đối tượng FolioSummaryResponse và giữ ở biến summary. Các lệnh ngay sau điền
    // dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioCalculator.java / calculate()
    // MỞ FILE    : src/java/com/grandhaven/model/Folio.java
    // TÌM HÀM    : getFolioId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    FolioSummaryResponse summary = new FolioSummaryResponse();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc từ folio bằng getFolioId() vào mã
    //   hồ sơ chi phí (folio) của đối tượng summary qua setFolioId. Giá trị này được các bước sau
    //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setFolioId(folio.getFolioId());
    // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt đọc từ folio bằng getRoomBookingId() vào
    //   mã của từng phòng đặt của đối tượng summary qua setRoomBookingId. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setRoomBookingId(folio.getRoomBookingId());
    // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái hồ sơ chi phí đọc từ folio bằng getFolioStatus() vào
    //   trạng thái hồ sơ chi phí của đối tượng summary qua setFolioStatus. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setFolioStatus(folio.getFolioStatus());
    // [M5 3 - GIẢI THÍCH CODE] Gán items vào danh sách các dòng phí thuộc hồ sơ của đối tượng
    //   summary qua setLineItems. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
    //   lưu SQL hay chuyển trang.
    summary.setLineItems(items);
    // [M5 3 - GIẢI THÍCH CODE] Gán danh sách giao dịch gắn với hồ sơ (payments) vào danh sách giao
    //   dịch gắn với hồ sơ của đối tượng summary qua setPayments. Giá trị này được các bước sau đọc
    //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setPayments(payments);
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến frozen kiểu boolean rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị frozen. BR-07: Folio Open tính theo từng dòng phí. Folio Finalized
    //   hoặc Paid hiển thị các tổng đã lưu lúc chốt. frozen chọn cách đọc số liệu đã chốt. posted
    //   theo dõi xem đã có dòng phí gói từ M2 hay chưa.
    boolean frozen = !FolioStatus.OPEN.equals(folio.getFolioStatus()), posted = false;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến packageCharges kiểu BigDecimal rồi nhận giá trị từ
    //   biểu thức bên phải. Biến giữ giá trị packageCharges. Các nhóm phí bắt đầu từ 0. BigDecimal
    //   giữ độ chính xác khi cộng trừ tiền.
    BigDecimal packageCharges = BigDecimal.ZERO,
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật spaCharges bằng giá trị hoặc biểu thức bên phải để dùng
        //   ở bước sau.
        spaCharges = BigDecimal.ZERO,
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật foodCharges bằng giá trị hoặc biểu thức bên phải để
        //   dùng ở bước sau.
        foodCharges = BigDecimal.ZERO,
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật minibar bằng giá trị hoặc biểu thức bên phải để dùng ở
        //   bước sau.
        minibar = BigDecimal.ZERO,
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật laundry bằng giá trị hoặc biểu thức bên phải để dùng ở
        //   bước sau.
        laundry = BigDecimal.ZERO;
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt từng dòng phí của folio để cộng vào
    //   đúng nhóm. UC21: Duyệt các dòng phí đã đọc từ folio_line_item để cộng theo nguồn.
    for (FolioLineItem item : items) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi getSourceModule() trên item với các đối số của dòng này; kết
      //   quả hoặc tác động được dùng theo câu lệnh bao quanh. UC21: Tách phí theo module tạo dữ
      //   liệu để lễ tân và khách có thể đối chiếu từng nhóm trên hóa đơn.
      switch (item.getSourceModule()) {
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. Bắt đầu nhánh "M2".
        case "M2":
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật packageCharges bằng giá trị hoặc biểu thức bên phải
          //   để dùng ở bước sau. Cộng số tiền của dòng thuộc gói lưu trú M2.
          packageCharges = packageCharges.add(item.getAmount());
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật posted bằng giá trị hoặc biểu thức bên phải để dùng ở
          //   bước sau. Đánh dấu đã có dòng M2 để tránh cộng lại tiền gói từ cột dự phòng trên
          //   folio.
          posted = true;
          // [M5 3 - GIẢI THÍCH CODE] Thoát vòng lặp hoặc switch hiện tại để tiếp tục sau khối đó.
          //   Kết thúc case hoặc vòng lặp hiện tại.
          break;
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. Bắt đầu nhánh "M3".
        case "M3":
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật spaCharges bằng giá trị hoặc biểu thức bên phải để
          //   dùng ở bước sau. Cộng khoản Spa đã ghi vào folio, do Module 3 cung cấp.
          spaCharges = spaCharges.add(item.getAmount());
          // [M5 3 - GIẢI THÍCH CODE] Thoát vòng lặp hoặc switch hiện tại để tiếp tục sau khối đó.
          //   Kết thúc case hoặc vòng lặp hiện tại.
          break;
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. Bắt đầu nhánh "M4".
        case "M4":
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật foodCharges bằng giá trị hoặc biểu thức bên phải để
          //   dùng ở bước sau. Cộng khoản ăn uống đã ghi vào folio, do Module 4 cung cấp.
          foodCharges = foodCharges.add(item.getAmount());
          // [M5 3 - GIẢI THÍCH CODE] Thoát vòng lặp hoặc switch hiện tại để tiếp tục sau khối đó.
          //   Kết thúc case hoặc vòng lặp hiện tại.
          break;
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. Bắt đầu nhánh "M6".
        case "M6":
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra
          //   item.getChargeType().toLowerCase(java.util.Locale.ROOT).contains("laundry").  Nếu
          //   sai, chạy nhánh else: minibar = minibar.add(item.getAmount());.
          if (item.getChargeType().toLowerCase(java.util.Locale.ROOT).contains("laundry"))
            // [M5 3 - GIẢI THÍCH CODE] Cập nhật laundry bằng giá trị hoặc biểu thức bên phải để
            //   dùng ở bước sau. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều kiện lọc trên
            //   tập kết quả.
            laundry = laundry.add(item.getAmount());
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến minibar kiểu else rồi nhận giá trị từ biểu thức
          //   bên phải. Biến giữ giá trị minibar. Đưa giá trị vào kết quả đang dựng hoặc áp dụng
          //   điều kiện lọc trên tập kết quả.
          else minibar = minibar.add(item.getAmount());
          // [M5 3 - GIẢI THÍCH CODE] Thoát vòng lặp hoặc switch hiện tại để tiếp tục sau khối đó.
          //   Kết thúc case hoặc vòng lặp hiện tại.
          break;
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        default:
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Nguồn phí
          //   không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh
          //   này không chạy.
          throw new IllegalStateException("Nguồn phí không hợp lệ.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện cờ đã có dòng phí gói M2 (posted).
    //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (!posted) packageCharges = zero(folio.getTotalPackageCost());
    // [M5 3 - GIẢI THÍCH CODE] Gán frozen ? zero(folio.getTotalPackageCost()) : packageCharges vào
    //   tổng chi phí gói nghỉ dưỡng của đối tượng summary qua setTotalPackageCost. Giá trị này được
    //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setTotalPackageCost(frozen ? zero(folio.getTotalPackageCost()) : packageCharges);
    // [M5 3 - GIẢI THÍCH CODE] Gán frozen ? zero(folio.getTotalExtraSpa()) : spaCharges vào tổng
    //   phí Spa phát sinh của đối tượng summary qua setTotalExtraSpa. Giá trị này được các bước sau
    //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setTotalExtraSpa(frozen ? zero(folio.getTotalExtraSpa()) : spaCharges);
    // [M5 3 - GIẢI THÍCH CODE] Gán frozen ? zero(folio.getTotalExtraFb()) : foodCharges vào tổng
    //   phí ăn uống phát sinh của đối tượng summary qua setTotalExtraFb. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setTotalExtraFb(frozen ? zero(folio.getTotalExtraFb()) : foodCharges);
    // [M5 3 - GIẢI THÍCH CODE] Gán frozen ? zero(folio.getTotalMinibar()) : minibar vào tổng phí
    //   minibar của đối tượng summary qua setTotalMinibar. Giá trị này được các bước sau đọc lại
    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setTotalMinibar(frozen ? zero(folio.getTotalMinibar()) : minibar);
    // [M5 3 - GIẢI THÍCH CODE] Gán frozen ? zero(folio.getTotalLaundry()) : laundry vào tổng phí
    //   giặt ủi của đối tượng summary qua setTotalLaundry. Giá trị này được các bước sau đọc lại
    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setTotalLaundry(frozen ? zero(folio.getTotalLaundry()) : laundry);
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến deposit kiểu BigDecimal rồi nhận giá trị từ biểu thức
    //   bên phải. Biến giữ giá trị deposit. Tách tiền cọc và tiền trả tại điểm dịch vụ để trình bày
    //   từng phần đã thanh toán.
    BigDecimal deposit = BigDecimal.ZERO, pointOfUsePaid = BigDecimal.ZERO, paid = BigDecimal.ZERO;
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. UC21: Chỉ tính khoản Completed. Khoản hoàn
    //   tiền làm giảm tổng đã trả và được tính ngược dấu. UC21: Duyệt các khoản thanh toán của
    //   folio. Điều kiện ngay dưới quyết định dòng nào được tính vào tiền đã trả.
    for (Payment payment : payments) {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái giao dịch đọc từ payment
      //   bằng getPaymentStatus() bằng PaymentStatus.COMPLETED. Nếu đúng, bỏ qua phần còn lại của
      //   lượt lặp và đọc phần tử kế tiếp. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
      //   dưới.
      if (!PaymentStatus.COMPLETED.equals(payment.getPaymentStatus())) continue;
      // [M5 3 - GIẢI THÍCH CODE] Cập nhật paid bằng giá trị hoặc biểu thức bên phải để dùng ở bước
      //   sau. Cộng tiền khách đã trả. Giao dịch Refund đã hoàn tất được trừ khỏi tổng này.
      paid =
          // [M5 3 - GIẢI THÍCH CODE] Gọi equals() trên REFUND với các đối số của dòng này; kết quả
          //   hoặc tác động được dùng theo câu lệnh bao quanh.
          PaymentType.REFUND.equals(payment.getPaymentType())
              // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu thức
              //   ba ngôi phía trước đúng.
              ? paid.subtract(payment.getAmount())
              // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của biểu
              //   thức ba ngôi phía trước không đúng. Đưa giá trị vào kết quả đang dựng hoặc áp
              //   dụng điều kiện lọc trên tập kết quả.
              : paid.add(payment.getAmount());
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền
      //   đọc từ payment bằng getPaymentType() bằng PaymentType.DEPOSIT.  Nếu sai, bỏ qua nhánh này
      //   và tiếp tục theo code bên dưới.
      if (PaymentType.DEPOSIT.equals(payment.getPaymentType()))
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật deposit bằng giá trị hoặc biểu thức bên phải để dùng ở
        //   bước sau. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều kiện lọc trên tập kết
        //   quả.
        deposit = deposit.add(payment.getAmount());
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền
      //   đọc từ payment bằng getPaymentType() bằng PaymentType.POINT_OF_USE.  Nếu sai, bỏ qua
      //   nhánh này và tiếp tục theo code bên dưới.
      if (PaymentType.POINT_OF_USE.equals(payment.getPaymentType()))
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật pointOfUsePaid bằng giá trị hoặc biểu thức bên phải để
        //   dùng ở bước sau. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều kiện lọc trên tập
        //   kết quả.
        pointOfUsePaid = pointOfUsePaid.add(payment.getAmount());
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán tổng tiền đặt trước Completed (deposit) vào tiền trả trước đang
    //   lưu trong hồ sơ của đối tượng summary qua setDepositPaid. Giá trị này được các bước sau đọc
    //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setDepositPaid(deposit);
    // [M5 3 - GIẢI THÍCH CODE] Gán tổng tiền đã trả tại nơi sử dụng dịch vụ (pointOfUsePaid) vào
    //   tổng tiền đã trả tại nơi sử dụng dịch vụ của đối tượng summary qua setPointOfUsePaid. Giá
    //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    summary.setPointOfUsePaid(pointOfUsePaid);
    // [M5 3 - GIẢI THÍCH CODE] Gán tổng tiền thu ròng của các giao dịch Completed (paid) vào tổng
    //   tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch của đối tượng summary qua
    //   setTotalPaid. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    summary.setTotalPaid(paid);
    // [M5 3 - GIẢI THÍCH CODE] Cộng năm nhóm chi phí của DTO: gói/phòng, Spa, ăn uống, minibar và
    //   giặt ủi, rồi gán vào totalCharges. Tiền đã trả chưa bị trừ ở bước này; dòng setBalanceDue
    //   phía sau mới lấy totalCharges trừ paid để ra số còn phải quyết toán.
    summary.setTotalCharges(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        summary
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng getTotalPackageCost() trên
            //   kết quả phần biểu thức phía trước.
            .getTotalPackageCost()
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm tổng phí Spa phát sinh đọc từ summary bằng
            //   getTotalExtraSpa() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị
            //   mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(summary.getTotalExtraSpa())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm tổng phí ăn uống phát sinh đọc từ summary bằng
            //   getTotalExtraFb() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị mới;
            //   kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(summary.getTotalExtraFb())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm tổng phí minibar đọc từ summary bằng
            //   getTotalMinibar() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị mới;
            //   kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(summary.getTotalMinibar())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm tổng phí giặt ủi đọc từ summary bằng
            //   getTotalLaundry() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị mới;
            //   kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(summary.getTotalLaundry()));
    // [M5 3 - GIẢI THÍCH CODE] Tính Balance Due bằng tổng chi phí trừ tiền thu ròng đã ghi nhận rồi
    //   gán vào DTO. paid chỉ gồm Payment Completed và đã trừ Refund. Ví dụ tổng phí 3.500.000,
    //   tiền đã trả 1.000.000 thì số dư là 2.500.000; JSP đọc kết quả này để hiển thị.
    summary.setBalanceDue(summary.getTotalCharges().subtract(paid));
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm. Trả một kết quả chứa cả tổng tiền, số dư, từng dòng phí và
    //   giao dịch.
    return summary;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm calculate. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm zero với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước zero của FolioCalculator.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Zero.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/FolioCalculator.java
  // HÀM HIỆN TẠI: zero(BigDecimal value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static BigDecimal zero(BigDecimal value) {
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến value kiểu return rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị value. Xem giá trị chưa có trong dữ liệu cũ là 0 khi đọc tổng tiền.
    return value == null ? BigDecimal.ZERO : value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm zero. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
