/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * VAI TRÒ: ServiceImpl: kiểm nghiệp vụ, transaction và phối hợp DAO, trả kết quả.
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
 * FILE       : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * VAI TRÒ    : ServiceImpl xử lý nghiệp vụ, kiểm tra điều kiện và điều phối DAO.
 * BẮT ĐẦU    : Ctrl+F tìm generateConsolidatedInvoice; summary; finalizeInvoice.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.service.impl để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.service.impl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.FolioStatus để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.FolioStatus;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.PaymentStatus để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.constant.PaymentStatus;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.PaymentType để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.PaymentType;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.ReconciliationOutcome để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.constant.ReconciliationOutcome;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.AuditLogDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.AuditLogDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.BookingDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.BookingDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.CheckoutDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.CheckoutDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.FolioDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.FolioDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.FolioLineItemDao để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.dao.FolioLineItemDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.PaymentDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.PaymentDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.RoomBookingDao để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.dao.RoomBookingDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.VillaDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.VillaDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.AuditLogDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.AuditLogDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.BookingDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.BookingDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.CheckoutDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.CheckoutDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.FolioDaoImpl để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.dao.impl.FolioDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.FolioLineItemDaoImpl để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.FolioLineItemDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.PaymentDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.PaymentDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.RoomBookingDaoImpl để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.RoomBookingDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.VillaDaoImpl để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.dao.impl.VillaDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.PaymentRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dto.request.PaymentRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.ReconcilePaymentRequest để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.request.ReconcilePaymentRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.FolioSummaryResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.FolioSummaryResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.VietQrTransferResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.VietQrTransferResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.AuditLog để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.AuditLog;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Booking để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Booking;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Folio để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Folio;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Payment để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Payment;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.RoomBooking để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.model.RoomBooking;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.CheckoutService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.CheckoutService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.DbContext để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.util.DbContext;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.EmailUtil để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.util.EmailUtil;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.FolioCalculator để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.util.FolioCalculator;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.JdbcConnectionProvider để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.util.JdbcConnectionProvider;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.VnpayGateway để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.util.VnpayGateway;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.VietQrGateway để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.util.VietQrGateway;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.Connection để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.sql.Connection;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.SQLException để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDateTime để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.time.LocalDateTime;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.UUID để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.UUID;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp CheckoutServiceImpl. extends hoặc implements, nếu có, xác
//   định lớp cha và hợp đồng của thành phần.
/**
 * CheckoutServiceImpl kiểm tra nghiệp vụ và điều phối truy cập dữ liệu.
 *
 * <p>Layer: Service
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02, BR-03, BR-07
 *
 * @author Module 5 Team
 */
public class CheckoutServiceImpl implements CheckoutService {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC21: Bắt đầu từ generateConsolidatedInvoice, vào summary để thấy cách
  //   dùng Room Booking ID tra folio rồi dùng Folio ID lấy dòng phí và payment. FolioCalculator
  //   tính số dư. adjustLineItem mở lại folio sau khi sửa phí, còn finalizeInvoice ghi dữ liệu đã
  //   đối chiếu và đặt Finalized. UC22: Sau khi chọn phương thức, mở validateSettlement để chỉ các
  //   bước so mã và số tiền. Mở complete để chỉ nơi folio, phòng, booking và villa được cập nhật
  //   trong transaction.
  private final FolioDao folioDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final FolioLineItemDao lineDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final PaymentDao paymentDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final BookingDao bookingDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final RoomBookingDao roomDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final VillaDao villaDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final CheckoutDao checkoutDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final JdbcConnectionProvider connections;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final AuditLogDao auditLogDao;
  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm configuredLoyaltyPoints với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  private final int loyaltyPointsPerStay = configuredLoyaltyPoints();

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm configuredLoyaltyPoints với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước configuredLoyaltyPoints của CheckoutServiceImpl.
   *
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: configuredLoyaltyPoints()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static int configuredLoyaltyPoints() {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến configured kiểu String rồi nhận giá trị từ biểu thức
    //   bên phải. Biến giữ giá trị configured.
    String configured = System.getenv("GH_LOYALTY_POINTS_PER_STAY");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra configured chưa có dữ liệu (null) hoặc configured rỗng hoặc
    //   chỉ có khoảng trắng. Nếu đúng, trả 0 rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp
    //   tục theo code bên dưới.
    if (configured == null || configured.isBlank()) return 0;
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm configuredLoyaltyPoints. Nếu một lệnh trong
    //   nhóm ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía
    //   dưới; thành công thì đi tiếp sau try/catch.
    try {

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int points = Integer.parseInt(configured);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số điểm thành viên cần cộng (points) ít nhất 0 và số điểm
      //   thành viên cần cộng (points) không vượt quá 1000000. Nếu đúng, trả số điểm thành viên cần
      //   cộng (points) rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      if (points >= 0 && points <= 1000000) return points;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi chuyển chuỗi đầu vào sang số tại catch (NumberFormatException exception).
    //   Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (NumberFormatException exception) {
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo
      //   "GH_LOYALTY_POINTS_PER_STAY must be an integer.". Tầng gọi bắt ngoại lệ để trả lỗi; các
      //   câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalStateException("GH_LOYALTY_POINTS_PER_STAY must be an integer.", exception);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo
    //   "GH_LOYALTY_POINTS_PER_STAY must be between 0 and 1000000.". Tầng gọi bắt ngoại lệ để trả
    //   lỗi; các câu lệnh sau throw trong nhánh này không chạy.
    throw new IllegalStateException("GH_LOYALTY_POINTS_PER_STAY must be between 0 and 1000000.");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm configuredLoyaltyPoints. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm tra soát đối chiếu xác nhận ngân hàng, tham chiếu, chứng từ và số
  //   tiền. RECEIVED phải khớp tiền giao dịch; NOT_RECEIVED phải bằng 0. Lần thu còn chờ mới được
  //   cập nhật, sau đó folio về Open để kiểm tra và chốt lại; tra soát không mặc nhiên checkout.
  /**
   * UC22 — Đối chiếu kết quả ngân hàng và cập nhật lần thanh toán đang vướng.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: reconcilePayment(ReconcilePaymentRequest request)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public void reconcilePayment(ReconcilePaymentRequest request) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Luồng phụ: lễ tân lưu kết quả tra soát.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Quick Sandbox không xử lý Pending Reconciliation; attempt đã giải quyết không được
    // tra soát lần hai.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Overload public chuyển private với sandboxRetry=false. Kiểm bằng
    // chứng/ngân hàng; lock; attempt đúng phòng, trạng thái chờ và folio chưa Paid. RECEIVED phải
    // bằng số tiền attempt; NOT_RECEIVED phải 0. Đổi Completed/Failed và folio Open, audit trong
    // transaction.
    // DỮ LIỆU RA / MÀN HÌNH: GenerateInvoiceServlet.doPost redirect GET invoice; số dư tính lại từ
    // Payment. Không tự gọi complete, cần xem và chốt lại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — reconcilePayment(ReconcilePaymentRequest request)
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findFinalPayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findFinalPayment(Connection conn,String reference,String paymentMethod)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : updateFinalPaymentStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateFinalPaymentStatus(Connection conn,String reference,String
    // paymentMethod,String status)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : updateStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateStatus(Connection conn,int folioId,String newStatus)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong GenerateInvoiceServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Em gọi reconcilePayment. Đối chiếu chứng từ, mã lần thu và số tiền
    // đã xác minh để cập nhật trạng thái giao dịch.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findFinalPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : hợp đồng tìm giao dịch. Sau DAOImpl, quay reconcilePayment để xem so tiền và
    // cập nhật trạng thái
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    reconcilePayment(request, false);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm reconcilePayment. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm retryUnpaidSandboxPayment dùng để Kiểm tra lần Sandbox được khai
  //   báo chưa thu tiền trước khi mở lại hồ sơ để thử thanh toán. Đọc các tham số để xác định dữ
  //   liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống
  //   database.
  /**
   * UC22 — Mở lại lần thử Sandbox đã xác nhận chưa thu tiền.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ mở lại Sandbox. Em chỉ cho thao tác này chạy khi endpoint là Sandbox, đã xác nhận
   * chưa trả tiền và mã tham chiếu đúng cấu trúc GH...R...X.... Em tạo ReconcilePaymentRequest với
   * NOT_RECEIVED, số tiền xác minh 0 và chứng từ thử nghiệm, sau đó gọi reconcilePayment với
   * sandboxRetry=true. Nếu giao dịch đã cần đối soát, Service yêu cầu kiểm tra kết quả trước. Thành
   * công thì lễ tân quay lại hóa đơn, kiểm tra và chốt lại để thanh toán lần mới. Khai báo biến
   * confirmedUnpaid để giữ dữ liệu trung gian của bước này.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param reference mã tham chiếu của giao dịch
   * @param accountId mã tài khoản thực hiện thao tác
   * @param confirmedUnpaid xác nhận lần thử trước chưa thu tiền
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : isSandboxEndpoint()
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public void retryUnpaidSandboxPayment(int roomBookingId, String reference, int accountId,

      boolean confirmedUnpaid) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Luồng phụ Sandbox: xác nhận lần trước chưa nhận tiền.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Đây không phải bằng chứng ngân hàng đã nhận tiền.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm Sandbox, confirmedUnpaid, GH reference; dựng yêu cầu NOT_RECEIVED
    // và số tiền 0 rồi reconcilePayment(...,true).
    // DỮ LIỆU RA / MÀN HÌNH: Payment và folio cập nhật theo tra soát; GET lại invoice Open để kiểm
    // tra/chốt tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: reconcilePayment(ReconcilePaymentRequest request)
    // KHAI BÁO THẬT: reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong GenerateInvoiceServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện giá trị sandboxEndpoint đọc từ
    // VnpayGateway bằng isSandboxEndpoint(). Nếu đúng, dừng nhánh bằng IllegalStateException với
    // thông báo "Mở lại nhanh chỉ áp dụng cho VNPay Sandbox.". Nếu sai, bỏ qua nhánh này và tiếp
    // tục theo code bên dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / retryUnpaidSandboxPayment()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : reconcilePayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Mở overload private có sandboxRetry; chỉ NOT_RECEIVED và số tiền 0 từ yêu cầu
    // thử lại
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    if (!VnpayGateway.isSandboxEndpoint())
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Mở lại nhanh
      //   chỉ áp dụng cho VNPay Sandbox.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      //   trong nhánh này không chạy.
      throw new IllegalStateException("Mở lại nhanh chỉ áp dụng cho VNPay Sandbox.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện xác nhận lần Sandbox trước chưa thu
    //   tiền (confirmedUnpaid). Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
    //   "Hãy xác nhận bạn chưa thanh toán ở lần thử trước.". Nếu sai, bỏ qua nhánh này và tiếp tục
    //   theo code bên dưới.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Người thao tác phải xác nhận
    //   lần thử Sandbox trước chưa thu tiền. Nếu checkbox không được xác nhận, Service từ chối mở
    //   lại nhanh. confirmedUnpaid lấy tại GenerateInvoiceServlet.doPost từ tham số
    //   confirmedUnpaid=on của invoice.jsp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ
    //   qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if
    //   bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải
    //   thích phản hồi. Ví dụ cụ thể: Bỏ trống checkbox chưa thanh toán khiến thao tác mở lại nhanh
    //   bị chặn.
    if (!confirmedUnpaid)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Hãy xác
      //   nhận bạn chưa thanh toán ở lần thử trước.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
      //   lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Hãy xác nhận bạn chưa thanh toán ở lần thử trước.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã tham chiếu cần đối chiếu (reference) chưa có dữ liệu
    //   (null) hoặc không thỏa điều kiện mã tham chiếu cần đối chiếu (reference) khớp mẫu định dạng
    //   được ghi trong matches. Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
    //   "Chức năng này chỉ dùng cho giao dịch VNPay Sandbox.". Nếu sai, bỏ qua nhánh này và tiếp
    //   tục theo code bên dưới.
    if (reference == null || !reference.matches("GH[0-9]+R[0-9]+X[a-f0-9]{32}"))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Chức năng
      //   này chỉ dùng cho giao dịch VNPay Sandbox.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
      //   lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Chức năng này chỉ dùng cho giao dịch VNPay Sandbox.");
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ReconcilePaymentRequest và giữ ở biến request. Các
    //   lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    ReconcilePaymentRequest request = new ReconcilePaymentRequest();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào mã của từng phòng đặt
    //   của đối tượng request qua setRoomBookingId. Giá trị này được các bước sau đọc lại qua
    //   getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setRoomBookingId(roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào mã tài khoản của đối tượng request
    //   qua setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    request.setAccountId(accountId);
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào mã tham chiếu của
    //   lần thanh toán đang kiểm tra của đối tượng request qua setGatewayReference. Giá trị này
    //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setGatewayReference(reference);
    // [M5 3 - GIẢI THÍCH CODE] Gán ReconciliationOutcome.NOT_RECEIVED vào kết quả đã xác minh của
    //   lần tra soát của đối tượng request qua setOutcome. Giá trị này được các bước sau đọc lại
    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setOutcome(ReconciliationOutcome.NOT_RECEIVED);
    // [M5 3 - GIẢI THÍCH CODE] Gán số tiền 0 kiểu BigDecimal vào số tiền lễ tân đã xác minh trong
    //   bước tra soát của đối tượng request qua setConfirmedAmount. Giá trị này được các bước sau
    //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setConfirmedAmount(BigDecimal.ZERO);
    // [M5 3 - GIẢI THÍCH CODE] Gán "SANDBOX-DECLARED-UNPAID-" + UUID.randomUUID().toString() vào mã
    //   chứng từ phục vụ truy vết kết quả tra soát của đối tượng request qua setEvidenceReference.
    //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setEvidenceReference("SANDBOX-DECLARED-UNPAID-" + UUID.randomUUID().toString());
    // [M5 3 - GIẢI THÍCH CODE] Gán true, tức điều kiện đúng vào xác nhận đã kiểm tra kết quả với
    //   ngân hàng của đối tượng request qua setBankVerified. Giá trị này được các bước sau đọc lại
    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
    request.setBankVerified(true);
    // [M5 3 - GIẢI THÍCH CODE] Em gọi reconcilePayment. Đối chiếu chứng từ, mã lần thu và số tiền
    //   đã xác minh để cập nhật trạng thái giao dịch.
    reconcilePayment(request, true);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm retryUnpaidSandboxPayment. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm tra soát đối chiếu xác nhận ngân hàng, tham chiếu, chứng từ và số
  //   tiền. RECEIVED phải khớp tiền giao dịch; NOT_RECEIVED phải bằng 0. Lần thu còn chờ mới được
  //   cập nhật, sau đó folio về Open để kiểm tra và chốt lại; tra soát không mặc nhiên checkout.
  /**
   * UC22 — Đối chiếu kết quả ngân hàng và cập nhật lần thanh toán đang vướng.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ tra soát. Em kiểm tra cờ đã xác minh ngân hàng, mã giao dịch, mã chứng từ và số tiền.
   * Trong transaction em khóa phòng, tìm lần thu đúng phương thức và phòng, chỉ xử lý Pending hoặc
   * Pending_Reconciliation và ngăn sửa folio Paid. Nếu kết quả là RECEIVED thì confirmedAmount phải
   * bằng tiền giao dịch; nếu NOT_RECEIVED thì phải bằng 0. Sau đó giao dịch đổi Completed hoặc
   * Failed và folio được mở lại Open. Lễ tân đọc lại số dư, chốt và đi bước phù hợp. Tra soát thành
   * công chưa tự gọi complete tại hàm này.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param sandboxRetry cờ xác định thao tác mở lại nhanh tại Sandbox
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
  // TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  // TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void reconcilePayment(ReconcilePaymentRequest request, boolean sandboxRetry)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Luồng phụ: lễ tân lưu kết quả tra soát.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Quick Sandbox không xử lý Pending Reconciliation; attempt đã giải quyết không được
    // tra soát lần hai.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Overload public chuyển private với sandboxRetry=false. Kiểm bằng
    // chứng/ngân hàng; lock; attempt đúng phòng, trạng thái chờ và folio chưa Paid. RECEIVED phải
    // bằng số tiền attempt; NOT_RECEIVED phải 0. Đổi Completed/Failed và folio Open, audit trong
    // transaction.
    // DỮ LIỆU RA / MÀN HÌNH: GenerateInvoiceServlet.doPost redirect GET invoice; số dư tính lại từ
    // Payment. Không tự gọi complete, cần xem và chốt lại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findFinalPayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findFinalPayment(Connection conn,String reference,String paymentMethod)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : updateFinalPaymentStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateFinalPaymentStatus(Connection conn,String reference,String
    // paymentMethod,String status)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : updateStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateStatus(Connection conn,int folioId,String newStatus)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra request chưa có dữ liệu (null) hoặc không thỏa điều kiện
    // xác nhận đã kiểm tra kết quả với ngân hàng đọc từ request bằng isBankVerified() hoặc kết
    // quả đã xác minh của lần tra soát đọc từ request bằng getOutcome() chưa có dữ liệu (null).
    // Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo "Cần xác nhận đã tra soát
    // kết quả cuối cùng với ngân hàng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
    // dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findFinalPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : hợp đồng tìm giao dịch. Sau DAOImpl, quay reconcilePayment để xem so tiền và
    // cập nhật trạng thái
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Tra soát cần đủ DTO, xác nhận
    // đã đối chiếu ngân hàng và kết quả RECEIVED hoặc NOT_RECEIVED. Thiếu một điều kiện thì dừng
    // trước khi mở transaction cập nhật. Các trường được GenerateInvoiceServlet.doPost đưa vào
    // ReconcilePaymentRequest từ form tra soát. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp
    // lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều
    // kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if
    // để giải thích phản hồi. Ví dụ cụ thể: Chưa xác nhận đã đối chiếu ngân hàng thì chưa được
    // lưu tra soát.
    //
    // --------------------------------------------------------------------------
    if (request == null || !request.isBankVerified() || request.getOutcome() == null)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Cần xác
      //   nhận đã tra soát kết quả cuối cùng với ngân hàng.". Tầng gọi bắt ngoại lệ để trả lỗi; các
      //   câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "Cần xác nhận đã tra soát kết quả cuối cùng với ngân hàng.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra đủ tham chiếu giao dịch, chứng từ tra soát dài 6–160 ký tự
    //   theo mẫu cho phép và số tiền xác minh không âm, tối đa 2 chữ số thập phân. Thiếu hoặc sai
    //   một điều kiện thì ném lỗi; chỉ dữ liệu hợp lệ mới được đem đối chiếu với payment đã lưu.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em yêu cầu mã giao dịch có
    //   nội dung, chứng từ có định dạng và độ dài theo regex trong khối, cùng số tiền xác minh
    //   không âm, tối đa hai chữ số thập phân. Chỉ khi tất cả vế OR đều false mới tiếp tục. Sai dữ
    //   liệu gây lỗi để lễ tân sửa form tra soát trên invoice.jsp. Trường hợp hợp lệ: Khi dữ liệu
    //   thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp
    //   bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
    //   throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Thiếu chứng từ hoặc
    //   confirmedAmount âm thì yêu cầu tra soát bị từ chối.
    if (request.getGatewayReference() == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getGatewayReference().isBlank()

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getEvidenceReference() == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || !request.getEvidenceReference().matches("[\\p{L}\\p{N} ._:/-]{6,160}")

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getConfirmedAmount() == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getConfirmedAmount().signum() < 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getConfirmedAmount().scale() > 2)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Cần mã
      //   giao dịch, mã chứng từ tra soát và số tiền hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi;
      //   các câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "Cần mã giao dịch, mã chứng từ tra soát và số tiền hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    //   thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    //   công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    //   chạy, không phải tạo một request HTTP khác.
    transaction(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        request.getAccountId(),
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong
          // Connection đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi
          // của transaction không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải
          // khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : lockRoom
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.lockRoom(connection, request.getRoomBookingId());
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến paymentMethod kiểu String rồi nhận giá trị từ
          //   biểu thức bên phải. Biến giữ phương thức thu tiền của lần giao dịch. UC22: Tra soát
          //   các phương thức quyết toán được cung cấp trên giao diện hóa đơn. UC22: Nhận diện loại
          //   thanh toán từ mã giao dịch để tra đúng khoản quyết toán của phòng.
          String paymentMethod = request.getGatewayReference().startsWith("VQR")
              // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu thức
              //   ba ngôi phía trước đúng.
              ? "Bank Transfer" : "VNPay";
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến payment kiểu PaymentRequest rồi nhận giá trị từ
          // biểu thức bên phải. Biến giữ giá trị payment.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : findFinalPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          PaymentRequest payment = checkoutDao.findFinalPayment(
              // [M5 3 - GIẢI THÍCH CODE] Gọi getGatewayReference() trên request với các đối số của
              //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              connection, request.getGatewayReference(), paymentMethod);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra đối tượng giao dịch thanh toán (payment) chưa có dữ
          //   liệu (null) hoặc mã của từng phòng đặt đọc từ payment bằng getRoomBookingId() khác mã
          //   của từng phòng đặt đọc từ request bằng getRoomBookingId(). Nếu đúng, dừng nhánh bằng
          //   IllegalArgumentException với thông báo "Giao dịch không thuộc phòng đặt này.". Nếu
          //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          if (payment == null || payment.getRoomBookingId() != request.getRoomBookingId())
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Giao
            //   dịch không thuộc phòng đặt này.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
            //   sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException("Giao dịch không thuộc phòng đặt này.");
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến status kiểu PaymentStatus rồi nhận giá trị từ
          //   biểu thức bên phải. Biến giữ trạng thái hiện tại dùng kiểm tra lần giao dịch.
          PaymentStatus status = PaymentStatus.fromDbValue(payment.getPaymentStatus());
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra sandboxRetry và trạng thái đang xử lý (status) bằng
          //   PaymentStatus.PENDING_RECONCILIATION. Nếu đúng, dừng nhánh bằng IllegalStateException
          //   với thông báo "Giao dịch cần đối soát; hãy kiểm tra kết quả trước khi thanh toán
          //   lại.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Nếu là thao tác mở lại
          //   nhanh Sandbox mà giao dịch đã cần đối soát, em chặn yêu cầu. Trạng thái này cần kiểm
          //   tra kết quả trước khi thu tiếp để kiểm soát lần thanh toán đang vướng. Quay về mục
          //   tra soát trên invoice.jsp thay vì tạo lần thu mới. Trường hợp hợp lệ: Khi dữ liệu
          //   thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường
          //   hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
          //   throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Giao dịch cần
          //   đối soát phải được xác minh trước khi thử thu lại.
          if (sandboxRetry && status == PaymentStatus.PENDING_RECONCILIATION)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Giao
            //   dịch cần đối soát; hãy kiểm tra kết quả trước khi thanh toán lại.". Tầng gọi bắt
            //   ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalStateException(
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                "Giao dịch cần đối soát; hãy kiểm tra kết quả trước khi thanh toán lại.");
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra trạng thái đang xử lý (status) khác
          //   PaymentStatus.PENDING và trạng thái đang xử lý (status) khác
          //   PaymentStatus.PENDING_RECONCILIATION. Nếu đúng, dừng nhánh bằng IllegalStateException
          //   với thông báo "Giao dịch đã được xử lý; không thể đối soát lần hai.". Nếu sai, bỏ qua
          //   nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Tra soát chỉ nhận giao
          //   dịch đang chờ hoặc đang cần đối soát. Giao dịch ở trạng thái khác được coi đã xử lý
          //   và bị từ chối để tránh ghi lại kết quả lần hai. Mở tiếp
          //   CheckoutDaoImpl.findFinalPayment để chỉ nguồn trạng thái. Trường hợp hợp lệ: Khi dữ
          //   liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó.
          //   Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
          //   throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Giao dịch đã
          //   Completed không đi lại nhánh xử lý Pending/Pending_Reconciliation.
          if (status != PaymentStatus.PENDING && status != PaymentStatus.PENDING_RECONCILIATION)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Giao
            //   dịch đã được xử lý; không thể đối soát lần hai.". Tầng gọi bắt ngoại lệ để trả lỗi;
            //   các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalStateException("Giao dịch đã được xử lý; không thể đối soát lần hai.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến folio kiểu Folio rồi nhận giá trị từ biểu thức
          // bên phải. Biến giữ hồ sơ chi phí của phòng. Em đang tra soát lần quyết toán của phòng
          // được gửi trong request. Sau khi tìm folio, nhánh này kiểm tra Paid và đối chiếu kết
          // quả xác minh để xử lý giao dịch. Luồng tổng hợp hóa đơn được giải thích tại hàm
          // summary phía dưới.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : findByRoomBookingId
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          Folio folio = folioDao.findByRoomBookingId(connection, request.getRoomBookingId());
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra trạng thái hồ sơ chi phí đọc từ folio bằng
          //   getFolioStatus() bằng FolioStatus.PAID. Nếu đúng, dừng nhánh bằng
          //   IllegalStateException với thông báo "Không thể mở lại folio đã thanh toán.". Nếu sai,
          //   bỏ qua nhánh này và tiếp tục theo code bên dưới.
          if (folio.getFolioStatus() == FolioStatus.PAID)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Không
            //   thể mở lại folio đã thanh toán.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
            //   sau throw trong nhánh này không chạy.
            throw new IllegalStateException("Không thể mở lại folio đã thanh toán.");
          // [M5 3 - GIẢI THÍCH CODE] Em đổi kết quả tra soát thành cờ received để nhánh sau chọn số
          //   tiền kỳ vọng và trạng thái Completed hoặc Failed. UC22: Tiền đã nhận phải khớp giao
          //   dịch gốc. Nếu kết quả xác minh là chưa nhận, số tiền xác nhận phải bằng 0.
          boolean received = request.getOutcome() == ReconciliationOutcome.RECEIVED;

          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến expected kiểu BigDecimal rồi nhận giá trị từ
          //   biểu thức bên phải. Biến giữ số tiền kỳ vọng để so với kết quả đã xác minh.
          BigDecimal expected = received ? payment.getAmount() : BigDecimal.ZERO;
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số tiền lễ tân đã xác minh trong bước tra soát đọc từ
          //   request bằng getConfirmedAmount() khác số tiền phải khớp trong lần đối soát
          //   (expected). Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo "Số tiền
          //   xác minh không khớp giao dịch. Cần tra soát thêm.". Nếu sai, bỏ qua nhánh này và tiếp
          //   tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: expected bằng tiền giao
          //   dịch khi outcome là RECEIVED, hoặc bằng 0 khi NOT_RECEIVED. confirmedAmount phải khớp
          //   chính xác; số tiền nhận một phần không đạt điều kiện nhánh này. Không khớp thì báo
          //   cần tra soát thêm, không đi tới cập nhật Completed hoặc Failed. Trường hợp hợp lệ:
          //   Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý
          //   sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị
          //   chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể:
          //   RECEIVED cho lần thu 2500000 yêu cầu xác minh 2500000; NOT_RECEIVED yêu cầu 0.
          if (request.getConfirmedAmount().compareTo(expected) != 0)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Số
            //   tiền xác minh không khớp giao dịch. Cần tra soát thêm.". Tầng gọi bắt ngoại lệ để
            //   trả lỗi; các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException(
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                "Số tiền xác minh không khớp giao dịch. Cần tra soát thêm.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateFinalPaymentStatus() trên checkoutDao với các đối số
          // của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : updateFinalPaymentStatus
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.updateFinalPaymentStatus(
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. connection mang
              //   kết nối dùng chung với transaction hiện tại. Vị trí từng đối số phải khớp thứ tự
              //   tham số trong chữ ký hàm.
              connection,
              // [M5 3 - GIẢI THÍCH CODE] Gọi getGatewayReference() trên request với các đối số của
              //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              request.getGatewayReference(),
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. paymentMethod mang
              //   phương thức thu tiền của lần giao dịch. Vị trí từng đối số phải khớp thứ tự tham
              //   số trong chữ ký hàm.
              paymentMethod,
              // [M5 3 - GIẢI THÍCH CODE] Gọi hàm getDbValue bằng các đối số đang truyền. Xem chữ ký
              //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
              (received ? PaymentStatus.COMPLETED : PaymentStatus.FAILED).getDbValue());
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateStatus() trên folioDao với các đối số của dòng này;
          // kết quả hoặc tác động được dùng theo câu lệnh bao quanh. BR-07: Recognize captured
          // funds before recomputing the live invoice and any difference. Đưa folio về Open. Hệ
          // thống có thể tính lại số dư và lễ tân cần chốt lại sau thao tác này.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / reconcilePayment()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : updateStatus
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          folioDao.updateStatus(connection, folio.getFolioId(), FolioStatus.OPEN.getDbValue());
          // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau
          //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
          AuditLog log = new AuditLog();
          // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản đọc từ request bằng getAccountId() vào mã tài
          //   khoản của đối tượng log qua setAccountId. Giá trị này được các bước sau đọc lại qua
          //   getter; setter chưa tự lưu SQL hay chuyển trang.
          log.setAccountId(request.getAccountId());
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "UPDATE" vào loại thao tác trong nhật ký
          //   của đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          log.setAction("UPDATE");
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "payment" vào đối tượng dữ liệu chịu tác
          //   động của đối tượng log qua setEntityAffected. Giá trị này được các bước sau đọc lại
          //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
          log.setEntityAffected("payment");
          // [M5 3 - GIẢI THÍCH CODE] Gán LocalDateTime.now() vào thời điểm ghi nhật ký của đối
          //   tượng log qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter
          //   chưa tự lưu SQL hay chuyển trang.
          log.setTimestamp(LocalDateTime.now());
          // [M5 3 - GIẢI THÍCH CODE] Gán "UC22 reconciliation; gateway=" +
          //   request.getGatewayReference() + "; outcome=" + request.getOutcome().name() + ";
          //   amount=" + expected.toPlainString() + "; evidence=" + request.getEvidenceReference()
          //   vào chi tiết thao tác của đối tượng log qua setDetails. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          log.setDetails(
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "UC22 reconciliation; gateway="
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getGatewayReference() trên request với các đối số
                  //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + request.getGatewayReference()
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  + "; outcome="
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getOutcome() trên request với các đối số của dòng
                  //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + request.getOutcome().name()
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  + "; amount="
                  // [M5 3 - GIẢI THÍCH CODE] Gọi toPlainString() trên expected với các đối số của
                  //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + expected.toPlainString()
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  + "; evidence="
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getEvidenceReference() trên request với các đối số
                  //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + request.getEvidenceReference());
          // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết
          //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
          auditLogDao.insert(connection, log);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          audit(connection, request.getAccountId(), "UPDATE", "folio", folio.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc nhánh với kết quả null. Hàm gọi phải dựa vào hợp
          //   đồng của thao tác để xử lý trường hợp chưa có dữ liệu hoặc hàm transaction không trả
          //   đối tượng.
          return null;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm reconcilePayment. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo CheckoutServiceImpl. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo CheckoutServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: CheckoutServiceImpl()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutServiceImpl() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm FolioDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new FolioDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm FolioLineItemDaoImpl bằng các đối số đang truyền. Xem
        //   chữ ký cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new FolioLineItemDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm PaymentDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new PaymentDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm BookingDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new BookingDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm RoomBookingDaoImpl bằng các đối số đang truyền. Xem chữ
        //   ký cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new RoomBookingDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm VillaDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new VillaDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm CheckoutDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new CheckoutDaoImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo constructor để tạo CheckoutServiceImpl.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của khối code: Hoàn thiện chữ
  //   ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 3 của khối
  //   code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía
  //   trên. Dòng 4 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng
  //   phần khai báo phía trên. Dòng 5 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình
  //   annotation; dòng này đi cùng phần khai báo phía trên. Dòng 6 của khối code: Hoàn thiện chữ ký
  //   hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 7 của khối code:
  //   Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  /**
   * Khởi tạo CheckoutServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param folioDao dữ liệu folioDao dùng trong bước xử lý này
   * @param lineDao dữ liệu lineDao dùng trong bước xử lý này
   * @param paymentDao dữ liệu paymentDao dùng trong bước xử lý này
   * @param bookingDao dữ liệu bookingDao dùng trong bước xử lý này
   * @param roomDao dữ liệu roomDao dùng trong bước xử lý này
   * @param villaDao dữ liệu villaDao dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: CheckoutServiceImpl(FolioDao folioDao,FolioLineItemDao lineDao,PaymentDao paymentDao,BookingDao bookingDao,RoomBookingDao roomDao,VillaDao villaDao)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutServiceImpl(
      FolioDao folioDao,
      FolioLineItemDao lineDao,
      PaymentDao paymentDao,
      BookingDao bookingDao,
      RoomBookingDao roomDao,
      VillaDao villaDao) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(folioDao, lineDao, paymentDao, bookingDao, roomDao, villaDao, new CheckoutDaoImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo constructor để tạo CheckoutServiceImpl.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của khối code: Hoàn thiện chữ
  //   ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 3 của khối
  //   code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía
  //   trên. Dòng 4 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng
  //   phần khai báo phía trên. Dòng 5 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình
  //   annotation; dòng này đi cùng phần khai báo phía trên. Dòng 6 của khối code: Hoàn thiện chữ ký
  //   hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 7 của khối code:
  //   Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  //   Dòng 8 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  /**
   * Khởi tạo CheckoutServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param folioDao dữ liệu folioDao dùng trong bước xử lý này
   * @param lineDao dữ liệu lineDao dùng trong bước xử lý này
   * @param paymentDao dữ liệu paymentDao dùng trong bước xử lý này
   * @param bookingDao dữ liệu bookingDao dùng trong bước xử lý này
   * @param roomDao dữ liệu roomDao dùng trong bước xử lý này
   * @param villaDao dữ liệu villaDao dùng trong bước xử lý này
   * @param checkoutDao dữ liệu checkoutDao dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: CheckoutServiceImpl(FolioDao folioDao,FolioLineItemDao lineDao,PaymentDao paymentDao,BookingDao bookingDao,RoomBookingDao roomDao,VillaDao villaDao,CheckoutDao checkoutDao)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutServiceImpl(
      FolioDao folioDao,
      FolioLineItemDao lineDao,
      PaymentDao paymentDao,
      BookingDao bookingDao,
      RoomBookingDao roomDao,
      VillaDao villaDao,
      CheckoutDao checkoutDao) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        folioDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        lineDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        paymentDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        bookingDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        roomDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        villaDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        checkoutDao,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        DbContext::getConnection);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo constructor để tạo CheckoutServiceImpl.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của khối code: Hoàn thiện chữ
  //   ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 3 của khối
  //   code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía
  //   trên. Dòng 4 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng
  //   phần khai báo phía trên. Dòng 5 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình
  //   annotation; dòng này đi cùng phần khai báo phía trên. Dòng 6 của khối code: Hoàn thiện chữ ký
  //   hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 7 của khối code:
  //   Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  //   Dòng 8 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. Dòng 9 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation;
  //   dòng này đi cùng phần khai báo phía trên.
  /**
   * Khởi tạo CheckoutServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param folioDao dữ liệu folioDao dùng trong bước xử lý này
   * @param lineDao dữ liệu lineDao dùng trong bước xử lý này
   * @param paymentDao dữ liệu paymentDao dùng trong bước xử lý này
   * @param bookingDao dữ liệu bookingDao dùng trong bước xử lý này
   * @param roomDao dữ liệu roomDao dùng trong bước xử lý này
   * @param villaDao dữ liệu villaDao dùng trong bước xử lý này
   * @param checkoutDao dữ liệu checkoutDao dùng trong bước xử lý này
   * @param connectionProvider dữ liệu connectionProvider dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: CheckoutServiceImpl(FolioDao folioDao,FolioLineItemDao lineDao,PaymentDao paymentDao,BookingDao bookingDao,RoomBookingDao roomDao,VillaDao villaDao,CheckoutDao checkoutDao,JdbcConnectionProvider connectionProvider)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutServiceImpl(
      FolioDao folioDao,
      FolioLineItemDao lineDao,
      PaymentDao paymentDao,
      BookingDao bookingDao,
      RoomBookingDao roomDao,
      VillaDao villaDao,
      CheckoutDao checkoutDao,
      JdbcConnectionProvider connectionProvider) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        folioDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        lineDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        paymentDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        bookingDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        roomDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        villaDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        checkoutDao,
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm.
        connectionProvider,
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm AuditLogDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new AuditLogDaoImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo constructor để tạo CheckoutServiceImpl.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của khối code: Hoàn thiện chữ
  //   ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 3 của khối
  //   code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía
  //   trên. Dòng 4 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng
  //   phần khai báo phía trên. Dòng 5 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình
  //   annotation; dòng này đi cùng phần khai báo phía trên. Dòng 6 của khối code: Hoàn thiện chữ ký
  //   hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên. Dòng 7 của khối code:
  //   Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  //   Dòng 8 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. Dòng 9 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation;
  //   dòng này đi cùng phần khai báo phía trên. Dòng 10 của khối code: Hoàn thiện chữ ký hàm hoặc
  //   cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  /**
   * Khởi tạo CheckoutServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param folioDao dữ liệu folioDao dùng trong bước xử lý này
   * @param lineDao dữ liệu lineDao dùng trong bước xử lý này
   * @param paymentDao dữ liệu paymentDao dùng trong bước xử lý này
   * @param bookingDao dữ liệu bookingDao dùng trong bước xử lý này
   * @param roomDao dữ liệu roomDao dùng trong bước xử lý này
   * @param villaDao dữ liệu villaDao dùng trong bước xử lý này
   * @param checkoutDao dữ liệu checkoutDao dùng trong bước xử lý này
   * @param connectionProvider dữ liệu connectionProvider dùng trong bước xử lý này
   * @param auditLogDao dữ liệu auditLogDao dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: CheckoutServiceImpl(FolioDao folioDao,FolioLineItemDao lineDao,PaymentDao paymentDao,BookingDao bookingDao,RoomBookingDao roomDao,VillaDao villaDao,CheckoutDao checkoutDao,JdbcConnectionProvider connectionProvider,AuditLogDao auditLogDao)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutServiceImpl(
      FolioDao folioDao,
      FolioLineItemDao lineDao,
      PaymentDao paymentDao,
      BookingDao bookingDao,
      RoomBookingDao roomDao,
      VillaDao villaDao,
      CheckoutDao checkoutDao,
      JdbcConnectionProvider connectionProvider,
      AuditLogDao auditLogDao) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa auditLogDao vào trường this.auditLogDao của đối tượng hiện tại
    //   (giá trị auditLogDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    //   đổi bộ nhớ Java; cần DAO mới ghi database.
    this.auditLogDao = auditLogDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa folioDao vào trường this.folioDao của đối tượng hiện tại (giá
    //   trị folioDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    //   nhớ Java; cần DAO mới ghi database.
    this.folioDao = folioDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa lineDao vào trường this.lineDao của đối tượng hiện tại (giá trị
    //   lineDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    //   Java; cần DAO mới ghi database.
    this.lineDao = lineDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa paymentDao vào trường this.paymentDao của đối tượng hiện tại
    //   (giá trị paymentDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    //   đổi bộ nhớ Java; cần DAO mới ghi database.
    this.paymentDao = paymentDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa bookingDao vào trường this.bookingDao của đối tượng hiện tại
    //   (giá trị bookingDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    //   đổi bộ nhớ Java; cần DAO mới ghi database.
    this.bookingDao = bookingDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa roomDao vào trường this.roomDao của đối tượng hiện tại (giá trị
    //   roomDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    //   Java; cần DAO mới ghi database.
    this.roomDao = roomDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa villaDao vào trường this.villaDao của đối tượng hiện tại (giá
    //   trị villaDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    //   nhớ Java; cần DAO mới ghi database.
    this.villaDao = villaDao;
    // [M5 3 - GIẢI THÍCH CODE] Đưa checkoutDao vào trường this.checkoutDao của đối tượng hiện tại
    //   (giá trị checkoutDao). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    //   đổi bộ nhớ Java; cần DAO mới ghi database.
    this.checkoutDao = checkoutDao;
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật connections bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    connections = connectionProvider;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Hoàn thiện chữ ký hàm hoặc cấu hình annotation;
  //   dòng này đi cùng phần khai báo phía trên. Dòng 2 của khối code: Khai báo hợp đồng Work.
  //   extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành phần.
  /**
   * CheckoutServiceImpl kiểm tra nghiệp vụ và điều phối truy cập dữ liệu.
   *
   * <p>Layer: Service
   *
   * <p>Module: 5
   *
   * <p>UC: Không có
   *
   * <p>BR: Không có
   *
   * @author Module 5 Team
   */
  @FunctionalInterface
  private interface Work<T> {

    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: connection mang kết nối dùng chung với
    //   transaction hiện tại. Thứ tự này phải khớp lời gọi.
    /**
     * Thực hiện bước run của CheckoutServiceImpl.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Run.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // HÀM HIỆN TẠI: run(Connection connection)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : transaction(int accountId,Work<T> work)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    T run(Connection connection) throws SQLException;
  // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
  //   bên ngoài khối vừa kết thúc.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm mở kết nối và tắt autoCommit, kiểm tra quyền rồi chạy nhóm thao
  //   tác work trên cùng Connection. Thành công mới commit; SQLException hoặc RuntimeException thì
  //   rollback và ném lại lỗi. Vì vậy các DAO trong một lần gọi cùng thành công hoặc cùng bị hủy.
  /**
   * Quản lý Connection, quyền truy cập, commit và rollback cho một thao tác.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-03: Kiểm tra quyền trên database trong cùng transaction với nghiệp vụ. Nếu lỗi, rollback cả
   * dữ liệu và audit ghi trong transaction đó.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21/UC22 — Mở Connection, kiểm tra quyền và chạy thao tác trong transaction. Commit khi xử lý
   * xong, rollback khi phát sinh lỗi.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ bảo đảm nhất quán dữ liệu. Em mở Connection, chọn mức cô lập và tắt auto commit trước
   * khi kiểm tra quyền Receptionist và thực hiện work. Nếu toàn bộ work thành công thì commit; khi
   * SQLException hoặc RuntimeException phát sinh thì rollback và chuyển lỗi ra ngoài. Vì các DAO
   * được truyền cùng Connection, các bước ghi folio, payment và phòng được gom trong transaction
   * này.
   *
   * @param accountId mã tài khoản thực hiện thao tác
   * @param work dữ liệu work dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: transaction(int accountId,Work<T> work)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : run(Connection connection)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private <T> T transaction(int accountId, Work<T> work) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Khung transaction của các nghiệp vụ Receptionist M5.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Callback chứa các bước nghiệp vụ; transaction không phải một câu SELECT duy nhất.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: connections.open cấp Connection; SERIALIZABLE và setAutoCommit(false).
    // checkoutDao.requireRole kiểm Receptionist, work.run(connection) chạy callback nghiệp vụ.
    // DỮ LIỆU RA / MÀN HÌNH: Thành công commit và return result; SQLException/RuntimeException thì
    // rollback rồi throw; try-with-resources đóng/trả kết nối về pool.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — transaction(int accountId,Work<T> work)
    // MỞ FILE : src/java/com/grandhaven/util/JdbcConnectionProvider.java
    // TÌM HÀM : open
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: open()
    //
    // MỞ FILE : src/java/com/grandhaven/util/DbContext.java
    // TÌM HÀM : getConnection
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getConnection()
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : requireRole
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: requireRole(Connection conn,int accountId,String role)
    //
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    // được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. BR-03: Quản lý Connection, quyền
    // truy cập, commit và rollback cho một thao tác. Mở tài nguyên cho bước hiện tại. Java tự
    // đóng tài nguyên khi rời khối try.
    //
    // --------------------------------------------------------------------------
    try (Connection connection = connections.open()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mức cô lập transaction theo hằng được truyền vào. SERIALIZABLE
      //   dùng cho thao tác cần kiểm soát đồng thời chặt; REPEATABLE_READ dùng cho bước đọc báo
      //   cáo. Cấu hình áp dụng cho Connection hiện tại trước khi chạy nhóm DAO.
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      // [M5 3 - GIẢI THÍCH CODE] Tắt chế độ tự commit trên kết nối. Các INSERT/UPDATE tiếp theo
      //   trên Connection này chờ commit chung; nếu có lỗi, rollback có thể hủy toàn bộ phần chưa
      //   commit.
      connection.setAutoCommit(false);
      // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm transaction. Nếu một lệnh trong nhóm ném
      //   ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới;
      //   thành công thì đi tiếp sau try/catch.
      try {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép.
        // Không đạt điều kiện thì luồng dừng bằng lỗi quyền. BR-03: Xác minh tài khoản thao tác
        // có quyền tại database trước khi thực hiện nghiệp vụ.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : requireRole
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutDao.requireRole(connection, accountId, "Receptionist");
        // [M5 3 - GIẢI THÍCH CODE] Chạy nhóm lệnh nghiệp vụ work trên chính Connection của
        //   transaction. Kết quả được giữ lại để chỉ trả cho bên gọi sau commit; nếu callback ném
        //   lỗi thì nhánh catch rollback toàn bộ phần chưa commit.
        T result = work.run(connection);
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        connection.commit();
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm. Trả result về tầng gọi rồi kết thúc hàm ở nhánh
        //   này.
        return result;
      // [M5 2 - LUỒNG PHỤ]
      //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (SQLException |
      //   RuntimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
      //   thông báo ra màn hình.
      } catch (SQLException | RuntimeException e) {
        // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
        //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là hoàn
        //   tất.
        connection.rollback();
        // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw e;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm transaction. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm generateConsolidatedInvoice dùng để Tra và tổng hợp hóa đơn của
  //   phòng, trả DTO chứa phí, số dư và các điều kiện xử lý cho màn hình. Đọc các tham số để xác
  //   định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống
  //   database.
  /**
   * UC21 — Tổng hợp hóa đơn cho từng phòng đặt.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Reading does not finalize or rewrite an invoice.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: generateConsolidatedInvoice(int roomBookingId,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public FolioSummaryResponse generateConsolidatedInvoice(int roomBookingId, int accountId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC21 happy: mã phòng hợp lệ, tài khoản Receptionist.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Lỗi rollback và ném về Servlet; không tự tạo dữ liệu giả.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: transaction mở Connection, kiểm quyền, lockRoom rồi summary(connection,
    // roomBookingId); audit ghi lần đọc.
    // DỮ LIỆU RA / MÀN HÌNH: summary -> FolioSummaryResponse -> transaction commit -> return DTO về
    // GenerateInvoiceServlet.doGet -> attribute invoice -> invoice.jsp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — generateConsolidatedInvoice(int roomBookingId,int accountId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : transaction
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: transaction(int accountId,Work<T> work)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong GenerateInvoiceServlet.java →
    // doGet() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    // thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    // công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    // chạy, không phải tạo một request HTTP khác.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / generateConsolidatedInvoice()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : summary
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : nơi lấy folio, phí và Payment. Cuối summary, quay về
    // generateConsolidatedInvoice rồi Servlet
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return transaction(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. accountId mang mã tài
        //   khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        accountId,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong
          // Connection đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi
          // của transaction không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải
          // khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : lockRoom
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.lockRoom(connection, roomBookingId);

          // [M5 3 - GIẢI THÍCH CODE] Đọc phòng, folio, các dòng phí và payment hiện tại rồi tạo DTO
          //   hóa đơn. Hàm còn gắn thông tin booking cùng cờ dịch vụ/giao dịch đang vướng để bước
          //   chốt hoặc quyết toán kiểm tra lại. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          FolioSummaryResponse result = summary(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getFolioId() trên result với các đối số của dòng này; kết
          //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
          audit(connection, accountId, "READ", "folio", result.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số
          //   phải khớp thứ tự tham số trong chữ ký hàm. Trả result về tầng gọi rồi kết thúc hàm ở
          //   nhánh này.
          return result;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm generateConsolidatedInvoice. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Đầu vào roomBookingId xác định từng phòng đặt. Hàm lấy RoomBooking và
  //   Folio, dùng folioId đọc dòng phí cùng Payment rồi gọi FolioCalculator. Sau đó gắn thông tin
  //   kỳ nghỉ, kiểm tra Spa/F&B và cờ đang chờ giao dịch để JSP hiển thị số dư cùng nút được phép
  //   thao tác.
  /**
   * UC21 — Ghép hồ sơ, dòng phí, giao dịch và điều kiện trả phòng thành dữ liệu hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Đọc folio, dòng phí và lịch sử thanh toán theo phòng đặt. FolioCalculator tính số dư.
   * Service bổ sung các cờ để JSP hiển thị hành động phù hợp.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em dựng dữ liệu hóa đơn trong hàm summary. Đầu tiên mã roomBookingId được dùng để đọc
   * RoomBooking và Folio. Nếu thiếu phòng hoặc hồ sơ, luồng dừng bằng lỗi. Với folio tìm được, em
   * lấy dòng phí và Payment theo folioId rồi truyền vào FolioCalculator.calculate. Sau khi tính, em
   * bổ sung bookingId, villa, ngày ở và các cờ dịch vụ đang vướng. DTO quay về Servlet và
   * invoice.jsp hiển thị các trường này.
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: summary(Connection connection,int roomBookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
  // TÌM HÀM   : findById(Connection conn,int roomBookingId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  // TÌM HÀM   : hasPendingSpaOrders(Connection conn,int roomBookingId)
  // TÌM HÀM   : hasPendingFbOrders(Connection conn,int roomBookingId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/BookingDao.java
  // TÌM HÀM   : findById(Connection conn,int bookingId)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  //
  // BƯỚC 5 / MỞ FILE: src/java/com/grandhaven/dao/FolioLineItemDao.java
  // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
  //
  // BƯỚC 6 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : findByFolioId(java.sql.Connection conn,int folioId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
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
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private FolioSummaryResponse summary(Connection connection, int roomBookingId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Điểm gom dữ liệu database cho màn hình hóa đơn.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không có room/folio thì báo lỗi. Cảnh báo dịch vụ chưa hoàn tất vẫn được hiển thị;
    // requireReady mới dùng canCheckout để chặn chốt/checkout.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc RoomBooking và Folio theo roomBookingId; lấy Booking qua bookingId;
    // đọc FolioLineItem và Payment theo folioId. FolioCalculator.calculate tổng hợp tiền. Gán thêm
    // thông tin phòng/ngày, cờ Spa/F&B đang chờ, gatewayPending và canCheckout.
    // DỮ LIỆU RA / MÀN HÌNH: DAO trả Model/List -> Calculator/Service tạo FolioSummaryResponse ->
    // return invoiceSummary. Quay generateConsolidatedInvoice, rồi Servlet mới setAttribute và
    // forward sang JSP.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — summary(Connection connection,int roomBookingId)
    // MỞ FILE : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM : findById
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findById(Connection conn,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : findByRoomBookingId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findByRoomBookingId(int roomBookingId)
    // KHAI BÁO THẬT: findByRoomBookingId(Connection conn,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // TÌM HÀM : findByFolioId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findByFolioId(Connection connection,int folioId)
    // KHAI BÁO THẬT: findByFolioId(int folioId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM : findByFolioId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findByFolioId(int folioId)
    // KHAI BÁO THẬT: findByFolioId(java.sql.Connection conn,int folioId)
    //
    // MỞ FILE : src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến room kiểu RoomBooking rồi nhận giá trị từ biểu thức
    // bên phải. Biến giữ thông tin phòng đặt đọc từ database. Đọc phòng theo mã lượt lưu trú để
    // nối với booking tổng và villa thực tế.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / summary()
    // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM    : findById
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    RoomBooking room = roomDao.findById(connection, roomBookingId);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến folio kiểu Folio rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ hồ sơ chi phí của phòng. Tìm sổ chi phí theo mã phòng thay vì dùng mã
    // booking tổng.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / summary()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    Folio folio = folioDao.findByRoomBookingId(connection, roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra room chưa có dữ liệu (null) hoặc đối tượng hồ sơ chi phí
    //   (folio) chưa có dữ liệu (null). Nếu đúng, dừng nhánh bằng IllegalArgumentException với
    //   thông báo "Không tìm thấy phòng hoặc folio.". Nếu sai, bỏ qua nhánh này và tiếp tục theo
    //   code bên dưới.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em kiểm tra mã phòng vừa tra
    //   có đọc được cả RoomBooking và Folio hay chưa. Thiếu một đối tượng thì dừng với lỗi không
    //   tìm thấy để tránh tính hóa đơn từ dữ liệu thiếu. GenerateInvoiceServlet.doGet bắt lỗi và
    //   đưa errorMessage về invoice.jsp. Mở tiếp FolioDaoImpl.findByRoomBookingId để chỉ điều kiện
    //   SQL tìm hồ sơ. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của
    //   if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu
    //   cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví
    //   dụ cụ thể: Nhập mã phòng chưa có folio thì dừng với lỗi không tìm thấy phòng hoặc hồ sơ.
    if (room == null || folio == null)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Không tìm
      //   thấy phòng hoặc folio.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      //   nhánh này không chạy.
      throw new IllegalArgumentException("Không tìm thấy phòng hoặc folio.");
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến booking kiểu Booking rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ kỳ nghỉ tổng liên quan tới phòng.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / summary()
    // MỞ FILE    : src/java/com/grandhaven/dao/BookingDao.java
    // TÌM HÀM    : findById
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    Booking booking = bookingDao.findById(connection, room.getBookingId());
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến invoiceSummary kiểu FolioSummaryResponse để giữ kết
    //   quả tổng hợp hóa đơn. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng
    //   dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm
    //   sau khi lời gọi trả về.
    FolioSummaryResponse invoiceSummary =
        // [M5 3 - GIẢI THÍCH CODE] Gọi bộ tính hóa đơn với Folio, danh sách dòng phí và Payment
        //   cùng hồ sơ. Kết quả là FolioSummaryResponse chứa các tổng và Balance Due; bản thân lời
        //   gọi tính trong Java, các DAO trước đó mới là nơi lấy dữ liệu SQL.
        FolioCalculator.calculate(
            // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. folio mang hồ sơ chi
            //   phí của phòng. Vị trí từng đối số phải khớp thứ tự tham số trong chữ ký hàm.
            folio,
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId() trên lineDao với các đối số của dòng
            // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : CheckoutServiceImpl.java / summary()
            // MỞ FILE    : src/java/com/grandhaven/dao/FolioLineItemDao.java
            // TÌM HÀM    : findByFolioId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            lineDao.findByFolioId(connection, folio.getFolioId()),
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId() trên paymentDao với các đối số của dòng
            // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : CheckoutServiceImpl.java / summary()
            // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
            // TÌM HÀM    : findByFolioId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            paymentDao.findByFolioId(connection, folio.getFolioId()));
    // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng đọc từ room bằng getBookingId() vào mã lượt đặt
    //   tổng của đối tượng invoiceSummary qua setBookingId. Giá trị này được các bước sau đọc lại
    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
    invoiceSummary.setBookingId(room.getBookingId());
    // [M5 3 - GIẢI THÍCH CODE] Gán số villa đã phân cho phòng đặt đọc từ room bằng
    //   getAssignedVillaNumber() vào số villa hiển thị của đối tượng invoiceSummary qua
    //   setVillaNumber. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    invoiceSummary.setVillaNumber(room.getAssignedVillaNumber());
    // [M5 3 - GIẢI THÍCH CODE] Gán ngày nhận phòng dự kiến đọc từ booking bằng getCheckInDate() vào
    //   ngày nhận phòng dự kiến của đối tượng invoiceSummary qua setCheckInDate. Giá trị này được
    //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    invoiceSummary.setCheckInDate(booking.getCheckInDate());
    // [M5 3 - GIẢI THÍCH CODE] Gán ngày trả phòng dự kiến đọc từ booking bằng getCheckOutDate() vào
    //   ngày trả phòng dự kiến của đối tượng invoiceSummary qua setCheckOutDate. Giá trị này được
    //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    invoiceSummary.setCheckOutDate(booking.getCheckOutDate());
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gán folioDao.hasPendingSpaOrders(connection, roomBookingId) vào cờ
    // báo dịch vụ Spa còn vướng điều kiện trả phòng của đối tượng invoiceSummary qua
    // setHasPendingSpa. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    // hay chuyển trang.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / summary()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : hasPendingSpaOrders
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    invoiceSummary.setHasPendingSpa(folioDao.hasPendingSpaOrders(connection, roomBookingId));
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gán folioDao.hasPendingFbOrders(connection, roomBookingId) vào cờ
    // báo đơn ăn uống còn vướng điều kiện trả phòng của đối tượng invoiceSummary qua
    // setHasPendingFb. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    // hay chuyển trang.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / summary()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : hasPendingFbOrders
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    invoiceSummary.setHasPendingFb(folioDao.hasPendingFbOrders(connection, roomBookingId));
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các Payment để tìm lần Final Settlement đang Pending hoặc
    //   Pending Reconciliation. Chỉ cần có một lần như vậy thì gatewayPending=true, nhằm nhận diện
    //   khoản thu cần xác nhận/tra soát trước khi tạo hoặc sửa lần thu khác.
    invoiceSummary.setGatewayPending(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getPayments() trên invoiceSummary với các đối số của dòng
        //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        invoiceSummary.getPayments().stream()
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng anyMatch() trên kết quả phần
            //   biểu thức phía trước.
            .anyMatch(
                // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối
                //   số và dấu ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
                paymentData ->
                    // [M5 3 - GIẢI THÍCH CODE] Gọi equals() trên FINAL_SETTLEMENT với các đối số
                    //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                    PaymentType.FINAL_SETTLEMENT.equals(paymentData.getPaymentType())

                        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên
                        //   quan phải cùng đúng; nếu một vế sai thì nhóm AND không đạt.
                        && java.util.Set.of(
                                // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở.
                                //   Vị trí từng đối số phải khớp thứ tự tham số trong chữ ký hàm.
                                PaymentStatus.PENDING, PaymentStatus.PENDING_RECONCILIATION)
                            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng contains()
                            //   trên kết quả phần biểu thức phía trước.
                            .contains(paymentData.getPaymentStatus())));
    // [M5 3 - GIẢI THÍCH CODE] Tạo cờ cho phép checkout bằng cách yêu cầu đồng thời: không có Spa
    //   vướng, không có F&B vướng, phòng đang Checked-In và folio chưa Paid. JSP dùng cờ để hiển
    //   thị/chặn thao tác; Service vẫn kiểm tra lại trước cập nhật.
    invoiceSummary.setCanCheckout(
        // [M5 3 - GIẢI THÍCH CODE] Gọi isHasPendingSpa() trên invoiceSummary với các đối số của
        //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        !invoiceSummary.isHasPendingSpa()

            // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
            //   đúng; nếu một vế sai thì nhóm AND không đạt.
            && !invoiceSummary.isHasPendingFb()

            // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
            //   đúng; nếu một vế sai thì nhóm AND không đạt.
            && com.grandhaven.constant.RoomBookingStatus.CHECKED_IN
                // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng toDbValue() trên kết quả
                //   phần biểu thức phía trước.
                .toDbValue()
                // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng equals() trên kết quả
                //   phần biểu thức phía trước.
                .equals(room.getStatus())

            // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
            //   đúng; nếu một vế sai thì nhóm AND không đạt.
            && !FolioStatus.PAID.equals(folio.getFolioStatus()));
    // [M5 3 - GIẢI THÍCH CODE] Trả kết quả tổng hợp hóa đơn đang giữ trong invoiceSummary cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return invoiceSummary;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm summary. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm dùng cờ canCheckout của hóa đơn. Cờ sai nghĩa là phòng không còn
  //   Checked-In, folio đã Paid hoặc dịch vụ Spa/F&B còn vướng; khi đó ném lỗi để không thực hiện
  //   bước quyết toán tiếp theo.
  /**
   * UC21, UC22 — Kiểm tra trạng thái phòng và dịch vụ trước khi tiếp tục trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-02: Kiểm tra điều kiện trong cùng transaction SERIALIZABLE với quyết toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21/UC22 — Dùng cờ đã kiểm tra trạng thái phòng và đơn dịch vụ. Nếu không thể checkout, ném
   * lỗi để dừng trước khi ghi trạng thái.
   *
   * @param invoiceSummary dữ liệu invoiceSummary dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: requireReady(FolioSummaryResponse invoiceSummary)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // TÌM HÀM   : isCanCheckout()
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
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
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void requireReady(FolioSummaryResponse invoiceSummary) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Kiểm điều kiện chốt/quyết toán khi nhánh gọi dùng helper này.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Có thể bị chặn vì không Checked-In, folio Paid hoặc dịch vụ chưa hoàn tất.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc isCanCheckout từ DTO do summary tạo. false thì throw
    // IllegalStateException; không có SQL trong helper.
    // DỮ LIỆU RA / MÀN HÌNH: Hợp lệ thì quay đúng hàm đang gọi requireReady và làm câu lệnh tiếp
    // theo; không tự gửi request hoặc tự gọi complete.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — requireReady(FolioSummaryResponse invoiceSummary)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện kết quả kiểm tra trạng thái phòng và
    // dịch vụ để xác định có thể trả phòng đọc từ invoiceSummary bằng isCanCheckout(). Nếu đúng,
    // dừng nhánh bằng IllegalStateException với thông báo "Không thể trả phòng: phòng không đang
    // lưu trú, folio đã Paid hoặc còn đơn Spa/F&B chưa hoàn tất.". Nếu sai, bỏ qua nhánh này và
    // tiếp tục theo code bên dưới.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em dùng cờ canCheckout đã
    // tổng hợp trong summary: phòng phải Checked-In, folio chưa Paid và Spa/F&B không còn vướng.
    // Khi cờ false, requireReady ném lỗi trước thao tác tiếp theo. Mở tiếp
    // CheckoutServiceImpl.summary, tìm setCanCheckout; nguồn kiểm tra dịch vụ ở
    // FolioDaoImpl.hasPendingSpaOrders và hasPendingFbOrders. Trường hợp hợp lệ: Khi dữ liệu thỏa
    // yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị
    // chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
    // throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Phòng vẫn
    // Checked-In nhưng Spa còn Scheduled thì điều kiện trả phòng chưa đạt.
    //
    // --------------------------------------------------------------------------
    if (!invoiceSummary.isCanCheckout())
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Không thể trả
      //   phòng: phòng không đang lưu trú, folio đã Paid hoặc còn đơn Spa/F&B chưa hoàn tất.". Tầng
      //   gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalStateException(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "Không thể trả phòng: phòng không đang lưu trú, folio đã Paid hoặc còn đơn Spa/F&B chưa"
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              + " hoàn tất.");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm requireReady. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Đây là xử lý nút chốt hóa đơn. Trong transaction, hàm khóa phòng, tính
  //   lại hóa đơn, kiểm tra sẵn sàng và không có giao dịch đang chờ. Chỉ folio Open được chốt; các
  //   tổng và số dư được chụp vào Folio, đổi thành Finalized rồi DAO.update mới ghi SQL.
  /**
   * UC21 — Kiểm tra và chốt hóa đơn sau khi đối chiếu với khách.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Chốt hóa đơn sau khi lễ tân xác nhận rõ ràng với khách.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Đây là logic khi lễ tân bấm chốt số dư. Trong transaction, em khóa phòng, đọc lại hóa đơn, kiểm
   * tra readiness và giao dịch còn vướng. Sau các bước hợp lệ, em ghi các giá trị hóa đơn và trạng
   * thái Finalized qua folioDao.update. Servlet tải lại hóa đơn để người dùng thấy trạng thái vừa
   * chốt và thao tác quyết toán phù hợp.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: finalizeInvoice(int roomBookingId,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // TÌM HÀM   : requireReady(FolioSummaryResponse invoiceSummary)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  // TÌM HÀM   : update(Connection conn,Folio folio)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public void finalizeInvoice(int roomBookingId, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC21: bấm Xác nhận hóa đơn với khách & chốt số dư.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không đạt thì rollback/throw. Hóa đơn vẫn có thể tải lại để xem và xử lý.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Lock, đọc summary, requireReady, không có gateway đang chờ và folio
    // Open. Copy nhóm phí, deposit, balance sang Folio; set Finalized; folioDao.update và audit.
    // DỮ LIỆU RA / MÀN HÌNH: Setter đổi Model trong RAM; DAO update mới ghi DB. Commit -> Servlet
    // doPost redirect -> GET đọc lại -> JSP hiện Finalized. Đây chưa phải Paid/Checked-Out.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — finalizeInvoice(int roomBookingId,int accountId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : requireReady
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: requireReady(FolioSummaryResponse invoiceSummary)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : update
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: update(Connection conn,Folio folio)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong GenerateInvoiceServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    // thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    // công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    // chạy, không phải tạo một request HTTP khác.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / finalizeInvoice()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : summary
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : dữ liệu hóa đơn đọc lại; quay về finalizeInvoice và chỉ requireReady cùng
    // setFolioStatus(FINALIZED)
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    transaction(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. accountId mang mã tài
        //   khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        accountId,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong
          // Connection đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi
          // của transaction không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải
          // khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / finalizeInvoice()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : lockRoom
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.lockRoom(connection, roomBookingId);

          // [M5 3 - GIẢI THÍCH CODE] Đọc phòng, folio, các dòng phí và payment hiện tại rồi tạo DTO
          //   hóa đơn. Hàm còn gắn thông tin booking cùng cờ dịch vụ/giao dịch đang vướng để bước
          //   chốt hoặc quyết toán kiểm tra lại. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          FolioSummaryResponse invoiceSummary = summary(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Yêu cầu canCheckout=true trước khi tiếp tục. Cờ sai sẽ ném lỗi
          //   vì phòng không đúng trạng thái, folio đã Paid hoặc còn Spa/F&B chưa xử lý; các cập
          //   nhật quyết toán sau đó không chạy. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          requireReady(invoiceSummary);
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] SQL tìm và khóa lần Final Settlement còn Pending/Pending
          // Reconciliation. Có lần thu như vậy thì ném lỗi để chặn thu tiền lần hai hoặc sửa hóa
          // đơn khi giao dịch chưa rõ kết quả. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          // tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / finalizeInvoice()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : requireNoGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.requireNoGatewayPayment(connection, invoiceSummary.getFolioId());
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến folio kiểu Folio rồi nhận giá trị từ biểu thức
          // bên phải. Biến giữ hồ sơ chi phí của phòng.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / finalizeInvoice()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : findByRoomBookingId
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          Folio folio = folioDao.findByRoomBookingId(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái hồ sơ chi phí đọc từ
          //   folio bằng getFolioStatus() bằng FolioStatus.OPEN. Nếu đúng, dừng nhánh bằng
          //   IllegalStateException với thông báo "Hóa đơn đã được chốt.". Nếu sai, bỏ qua nhánh
          //   này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Chỉ hóa đơn Open mới đi
          //   tiếp nhánh chốt này. Folio đã ở trạng thái khác làm yêu cầu chốt dừng, tránh chốt lặp
          //   hồ sơ. GenerateInvoiceServlet.doPost đưa thông báo về hóa đơn; lễ tân xem trạng thái
          //   hiện tại trước khi thao tác tiếp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ,
          //   bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi
          //   điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback
          //   ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Folio đã Finalized thì yêu cầu chốt
          //   lại theo nhánh Open hiện tại bị từ chối.
          if (!FolioStatus.OPEN.equals(folio.getFolioStatus()))
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Hóa đơn
            //   đã được chốt.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
            //   nhánh này không chạy.
            throw new IllegalStateException("Hóa đơn đã được chốt.");
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng chi phí gói nghỉ dưỡng đọc từ invoiceSummary bằng
          //   getTotalPackageCost() vào tổng chi phí gói nghỉ dưỡng của đối tượng folio qua
          //   setTotalPackageCost. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
          //   lưu SQL hay chuyển trang.
          folio.setTotalPackageCost(invoiceSummary.getTotalPackageCost());
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí Spa phát sinh đọc từ invoiceSummary bằng
          //   getTotalExtraSpa() vào tổng phí Spa phát sinh của đối tượng folio qua
          //   setTotalExtraSpa. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
          //   lưu SQL hay chuyển trang.
          folio.setTotalExtraSpa(invoiceSummary.getTotalExtraSpa());
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí ăn uống phát sinh đọc từ invoiceSummary bằng
          //   getTotalExtraFb() vào tổng phí ăn uống phát sinh của đối tượng folio qua
          //   setTotalExtraFb. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
          //   SQL hay chuyển trang.
          folio.setTotalExtraFb(invoiceSummary.getTotalExtraFb());
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí minibar đọc từ invoiceSummary bằng
          //   getTotalMinibar() vào tổng phí minibar của đối tượng folio qua setTotalMinibar. Giá
          //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
          //   trang.
          folio.setTotalMinibar(invoiceSummary.getTotalMinibar());
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí giặt ủi đọc từ invoiceSummary bằng
          //   getTotalLaundry() vào tổng phí giặt ủi của đối tượng folio qua setTotalLaundry. Giá
          //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
          //   trang.
          folio.setTotalLaundry(invoiceSummary.getTotalLaundry());
          // [M5 3 - GIẢI THÍCH CODE] Gán tiền trả trước đang lưu trong hồ sơ đọc từ invoiceSummary
          //   bằng getDepositPaid() vào tiền trả trước đang lưu trong hồ sơ của đối tượng folio qua
          //   setDepositPaid. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
          //   SQL hay chuyển trang.
          folio.setDepositPaid(invoiceSummary.getDepositPaid());
          // [M5 3 - GIẢI THÍCH CODE] Gán số dư còn phải quyết toán đọc từ invoiceSummary bằng
          //   getBalanceDue() vào số dư còn phải quyết toán của đối tượng folio qua setBalanceDue.
          //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
          //   trang.
          folio.setBalanceDue(invoiceSummary.getBalanceDue());
          // [M5 3 - GIẢI THÍCH CODE] Gán FolioStatus.FINALIZED vào trạng thái hồ sơ chi phí của đối
          //   tượng folio qua setFolioStatus. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          folio.setFolioStatus(FolioStatus.FINALIZED);
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi update() trên folioDao với các đối số của dòng này; kết
          // quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / finalizeInvoice()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : update
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          folioDao.update(connection, folio);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getFolioId() trên folio với các đối số của dòng này; kết
          //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
          audit(connection, accountId, "UPDATE", "folio", folio.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc nhánh với kết quả null. Hàm gọi phải dựa vào hợp
          //   đồng của thao tác để xử lý trường hợp chưa có dữ liệu hoặc hàm transaction không trả
          //   đối tượng.
          return null;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm finalizeInvoice. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Đây là xử lý Lưu điều chỉnh. amount là giá trị mới của cả dòng phí.
  //   Hàm từ chối tiền âm hoặc quá 2 chữ số thập phân, folio Paid và giao dịch còn chờ. DAO sửa
  //   đúng dòng của folio rồi đưa hóa đơn về Open để đối chiếu và chốt lại.
  /**
   * UC21 — Điều chỉnh số tiền của một dòng phí rồi mở lại hồ sơ để chốt.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21 AF21-1: A disputed charge reopens the invoice for a new confirmation.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ điều chỉnh phí. Em nhận lineItemId và adjustedAmount, tức số tiền mới của cả dòng
   * phí. Ví dụ dòng 500.000 đổi thành 400.000 thì nhập 400000. Em kiểm tra tiền không âm và tối đa
   * hai chữ số thập phân, khóa phòng rồi chặn sửa folio Paid hoặc hồ sơ còn lần thu vướng. DAO dùng
   * cả folioId và lineItemId để sửa đúng dòng. Sau cập nhật, folio về Open để lễ tân kiểm tra và
   * chốt lại số dư.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param lineItemId mã dòng phí cần điều chỉnh
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
  // TÌM HÀM   : updateLineItem(Connection conn,int folioId,int lineItemId,java.math.BigDecimal amount)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  // TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public void adjustLineItem(int roomBookingId, int lineItemId, BigDecimal amount, int accountId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Luồng làm thêm: nhập số tiền mới của cả dòng, bấm Lưu điều chỉnh.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Nhập giá trị mới của dòng, không nhập phần giảm âm. Đây không phải hoàn tiền.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: amount không âm, tối đa 2 số thập phân; lock phòng; từ chối Paid/gateway
    // đang chờ. updateLineItem theo đúng folioId+lineItemId; folio Open, audit và commit.
    // DỮ LIỆU RA / MÀN HÌNH: Servlet redirect GET; DAO đọc dòng phí mới; FolioCalculator tính lại
    // Balance Due. Sau đó cần chốt lại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : updateLineItem
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateLineItem(Connection conn,int folioId,int lineItemId,java.math.BigDecimal
    // amount)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : updateStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateStatus(Connection conn,int folioId,String newStatus)
    //
    // MỞ FILE : src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số tiền (amount) chưa có dữ liệu (null) hoặc dấu của số
    // tiền (amount) (-1 âm, 0 bằng 0, 1 dương) nhỏ hơn 0 hoặc số chữ số sau dấu thập phân của số
    // tiền (amount) lớn hơn 2. Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
    // "Số tiền điều chỉnh không hợp lệ.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
    // dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : updateLineItem
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : tham số folioId và lineItemId. Sau DAOImpl, quay lại adjustLineItem để chỉ
    // folio về Open
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em kiểm tra số tiền mới của
    // cả dòng phí: phải có giá trị, không âm và tối đa hai chữ số thập phân. signum nhỏ hơn 0 xác
    // định số âm; scale lớn hơn 2 xác định phần thập phân vượt giới hạn. Ví dụ thay dòng 500000
    // thành 400000 thì gửi 400000. Sai điều kiện dừng trước UPDATE; Servlet đưa lỗi về
    // invoice.jsp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của
    // if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu
    // cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví
    // dụ cụ thể: 500000.00 có hai số lẻ; 500000.000 có scale=3 nên bị chặn theo kiểm tra này.
    //
    // --------------------------------------------------------------------------
    if (amount == null || amount.signum() < 0 || amount.scale() > 2)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Số tiền
      //   điều chỉnh không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      //   nhánh này không chạy.
      throw new IllegalArgumentException("Số tiền điều chỉnh không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    //   thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    //   công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    //   chạy, không phải tạo một request HTTP khác.
    transaction(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. accountId mang mã tài
        //   khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        accountId,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong
          // Connection đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi
          // của transaction không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải
          // khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : lockRoom
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.lockRoom(connection, roomBookingId);
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến folio kiểu Folio rồi nhận giá trị từ biểu thức
          // bên phải. Biến giữ hồ sơ chi phí của phòng.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : findByRoomBookingId
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          Folio folio = folioDao.findByRoomBookingId(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra trạng thái hồ sơ chi phí đọc từ folio bằng
          //   getFolioStatus() bằng FolioStatus.PAID. Nếu đúng, dừng nhánh bằng
          //   IllegalStateException với thông báo "Không thể sửa hóa đơn đã thanh toán.". Nếu sai,
          //   bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em chặn điều chỉnh một
          //   hồ sơ đã quyết toán Paid để bảo vệ dữ liệu hóa đơn đã hoàn tất. Lỗi đi ra khỏi
          //   transaction và được Servlet hiển thị. Với hồ sơ hợp lệ, bước tiếp theo kiểm tra giao
          //   dịch đang vướng rồi CheckoutDaoImpl.updateLineItem sửa đúng dòng phí. Trường hợp hợp
          //   lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử
          //   lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh
          //   bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể:
          //   Một hóa đơn đã Paid không được sửa phí hoặc mở lại theo nhánh đang kiểm tra.
          if (FolioStatus.PAID.equals(folio.getFolioStatus()))
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Không
            //   thể sửa hóa đơn đã thanh toán.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau
            //   throw trong nhánh này không chạy.
            throw new IllegalStateException("Không thể sửa hóa đơn đã thanh toán.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] SQL tìm và khóa lần Final Settlement còn Pending/Pending
          // Reconciliation. Có lần thu như vậy thì ném lỗi để chặn thu tiền lần hai hoặc sửa hóa
          // đơn khi giao dịch chưa rõ kết quả. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          // tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : requireNoGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.requireNoGatewayPayment(connection, folio.getFolioId());
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateLineItem() trên checkoutDao với các đối số của dòng
          // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh. UC21: Điều chỉnh đúng
          // dòng phí của folio rồi mở lại hóa đơn để lễ tân chốt lại trước khi thu.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : updateLineItem
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.updateLineItem(connection, folio.getFolioId(), lineItemId, amount);
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateStatus() trên folioDao với các đối số của dòng này;
          // kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / adjustLineItem()
          // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
          // TÌM HÀM    : updateStatus
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          folioDao.updateStatus(connection, folio.getFolioId(), FolioStatus.OPEN.getDbValue());
          // [M5 3 - GIẢI THÍCH CODE] Gọi hàm audit bằng các đối số đang truyền. Xem chữ ký cùng tên
          //   và phần truy vết hiện có để nối kết quả với bên gọi.
          audit(connection, accountId, "UPDATE", "folio_line_item", lineItemId);
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc nhánh với kết quả null. Hàm gọi phải dựa vào hợp
          //   đồng của thao tác để xử lý trường hợp chưa có dữ liệu hoặc hàm transaction không trả
          //   đối tượng.
          return null;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm adjustLineItem. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm kiểm tra lại phía server ngay trước quyết toán: folio phải thuộc
  //   phòng, đã Finalized, số tiền phải bằng trị tuyệt đối Balance Due và có tối đa 2 chữ số thập
  //   phân. Hàm còn tính hóa đơn live rồi so từng nhóm phí với bản chốt để phát hiện phí mới, tránh
  //   thu theo dữ liệu cũ.
  /**
   * UC22 — Đối chiếu hồ sơ đã chốt, số tiền và các khoản phí trước khi quyết toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Khóa phòng rồi đọc lại folio và số dư trên server trước khi dùng dữ liệu gửi từ form
   * thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Đối chiếu Folio ID và số tiền gửi từ form với hóa đơn đọc lại ở server. Kiểm tra số liệu
   * đã chốt với phí hiện tại trước khi tạo lần thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Trước khi ghi nhận quyết toán, em khóa phòng và đọc lại hóa đơn để kiểm tra hồ sơ, trạng thái,
   * phương thức và số tiền yêu cầu. compareTo kiểm tra số tiền với số dư bằng BigDecimal. Em còn
   * tính lại các nhóm phí để phát hiện thay đổi sau khi chốt. Khi dữ liệu không khớp, hàm ném lỗi;
   * khi khớp, DTO được trả về để nhánh thanh toán tiếp tục.
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // TÌM HÀM   : requireReady(FolioSummaryResponse invoiceSummary)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  //
  // BƯỚC 5 / MỞ FILE: src/java/com/grandhaven/dao/FolioLineItemDao.java
  // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
  //
  // BƯỚC 6 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : findByFolioId(java.sql.Connection conn,int folioId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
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
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private FolioSummaryResponse validateSettlement(
      Connection connection, PaymentRequest request, int roomBookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: đối chiếu yêu cầu thanh toán với dữ liệu thật ở các nhánh gọi
    // helper.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Phí thay đổi/sai tiền/sai folio thì throw và cần kiểm tra lại. QR confirm có kiểm
    // tra riêng, không khẳng định nó gọi helper này.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Lock, summary, requireReady; folio đúng phòng; Finalized; amount đúng
    // abs(balance), tối đa 2 phần thập phân. Đọc folio rồi đổi Open tạm trong RAM để tính live
    // charges và so với snapshot từng nhóm.
    // DỮ LIỆU RA / MÀN HÌNH: Trả DTO hợp lệ về hàm gọi. current.setFolioStatus(Open) ở đây chưa ghi
    // Open xuống DB: đó là thay đổi tạm để tính toán.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    //
    // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong Connection
    // đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi của transaction
    // không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của
    // hàm.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / validateSettlement()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : lockRoom
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    checkoutDao.lockRoom(connection, roomBookingId);

    // [M5 3 - GIẢI THÍCH CODE] Đọc phòng, folio, các dòng phí và payment hiện tại rồi tạo DTO hóa
    //   đơn. Hàm còn gắn thông tin booking cùng cờ dịch vụ/giao dịch đang vướng để bước chốt hoặc
    //   quyết toán kiểm tra lại. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của
    //   hàm.
    FolioSummaryResponse invoiceSummary = summary(connection, roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Yêu cầu canCheckout=true trước khi tiếp tục. Cờ sai sẽ ném lỗi vì
    //   phòng không đúng trạng thái, folio đã Paid hoặc còn Spa/F&B chưa xử lý; các cập nhật quyết
    //   toán sau đó không chạy. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
    requireReady(invoiceSummary);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã hồ sơ chi phí (folio) đọc từ invoiceSummary bằng
    // getFolioId() khác mã hồ sơ chi phí (folio) đọc từ request bằng getFolioId(). Nếu đúng, dừng
    // nhánh bằng IllegalArgumentException với thông báo "Folio không thuộc phòng đặt này.". Nếu
    // sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / validateSettlement()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em so folioId gửi từ form với
    // folio thực tế đọc theo roomBookingId. Khác nhau thì hồ sơ không thuộc phòng đang quyết
    // toán, yêu cầu bị từ chối trước khi tạo giao dịch. Mở tiếp FolioDaoImpl.findByRoomBookingId
    // để chứng minh nguồn folioId thực tế. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ
    // qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if
    // bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải
    // thích phản hồi. Ví dụ cụ thể: Form gửi folio của phòng khác thì bị chặn dù số tiền tình cờ
    // đúng.
    //
    // --------------------------------------------------------------------------
    if (invoiceSummary.getFolioId() != request.getFolioId())
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Folio
      //   không thuộc phòng đặt này.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      //   trong nhánh này không chạy.
      throw new IllegalArgumentException("Folio không thuộc phòng đặt này.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái hồ sơ chi phí đọc từ
    //   invoiceSummary bằng getFolioStatus() bằng FolioStatus.FINALIZED. Nếu đúng, dừng nhánh bằng
    //   IllegalStateException với thông báo "Cần xác nhận và chốt hóa đơn trước khi thanh toán.".
    //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Hóa đơn phải Finalized, tức
    //   đã được lễ tân xác nhận và chốt số dư, trước khi đi qua validateSettlement. Nếu chưa chốt,
    //   Service ném lỗi yêu cầu chốt hóa đơn. Quay về invoice.jsp và nút xác nhận hóa đơn; nút đó
    //   gọi GenerateInvoiceServlet.doPost rồi finalizeInvoice. Trường hợp hợp lệ: Khi dữ liệu thỏa
    //   yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị
    //   chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
    //   throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Folio còn Open phải
    //   đi nút chốt trước bước quyết toán/hoàn tất.
    if (!FolioStatus.FINALIZED.equals(invoiceSummary.getFolioStatus()))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Cần xác nhận
      //   và chốt hóa đơn trước khi thanh toán.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
      //   sau throw trong nhánh này không chạy.
      throw new IllegalStateException("Cần xác nhận và chốt hóa đơn trước khi thanh toán.");
    // [M5 3 - GIẢI THÍCH CODE] Đối chiếu số tiền hiện tại với số tiền của yêu cầu hoặc giao dịch
    //   bằng BigDecimal.compareTo. Kết quả khác 0 là không bằng nhau; nhánh lỗi ngăn xác nhận trên
    //   hóa đơn đã đổi tiền. Đọc thông báo throw ngay dưới để biết điều kiện cần xử lý lại.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em kiểm tra số tiền từ form
    //   có tồn tại, tối đa hai chữ số thập phân và bằng trị tuyệt đối của số dư hiện tại.
    //   BigDecimal.compareTo trả 0 khi bằng tiền; abs dùng để đối chiếu độ lớn của khoản quyết
    //   toán. Ví dụ còn 2500000 mà gửi 2000000 thì yêu cầu dừng. ProcessPaymentServlet.doPost bắt
    //   lỗi và quay về invoice.jsp để kiểm tra lại. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp
    //   lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều
    //   kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if
    //   để giải thích phản hồi. Ví dụ cụ thể: Số dư thật 2500000 mà form gửi 2000000 thì bị chặn
    //   trước khi tạo lần thu.
    if (request.getAmount() == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getAmount().scale() > 2

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || request.getAmount().compareTo(invoiceSummary.getBalanceDue().abs()) != 0)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Số tiền đã
      //   thay đổi. Vui lòng tải lại và kiểm tra hóa đơn.". Tầng gọi bắt ngoại lệ để trả lỗi; các
      //   câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "Số tiền đã thay đổi. Vui lòng tải lại và kiểm tra hóa đơn.");
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến current kiểu Folio rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ hồ sơ đang được đọc lại để đối chiếu. BR-07: Reject charges appended after
    // the confirmed snapshot. BR-07: Tính lại từ các dòng phí hiện tại và so từng nhóm với bản đã
    // chốt để phát hiện khoản phát sinh muộn.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / validateSettlement()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    Folio current = folioDao.findByRoomBookingId(connection, roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Gán FolioStatus.OPEN vào trạng thái hồ sơ chi phí của đối tượng
    //   current qua setFolioStatus. Giá trị này được các bước sau đọc lại qua getter; setter chưa
    //   tự lưu SQL hay chuyển trang.
    current.setFolioStatus(FolioStatus.OPEN);

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến live kiểu FolioSummaryResponse để giữ hóa đơn tính lại
    //   từ phí và payment hiện hành. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các
    //   dòng dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong
    //   hàm sau khi lời gọi trả về.
    FolioSummaryResponse live =
        // [M5 3 - GIẢI THÍCH CODE] Gọi bộ tính hóa đơn với Folio, danh sách dòng phí và Payment
        //   cùng hồ sơ. Kết quả là FolioSummaryResponse chứa các tổng và Balance Due; bản thân lời
        //   gọi tính trong Java, các DAO trước đó mới là nơi lấy dữ liệu SQL.
        FolioCalculator.calculate(
            // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. current mang hồ sơ
            //   đang được đọc lại để đối chiếu. Vị trí từng đối số phải khớp thứ tự tham số trong
            //   chữ ký hàm.
            current,
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId() trên lineDao với các đối số của dòng
            // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : CheckoutServiceImpl.java / validateSettlement()
            // MỞ FILE    : src/java/com/grandhaven/dao/FolioLineItemDao.java
            // TÌM HÀM    : findByFolioId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            lineDao.findByFolioId(connection, invoiceSummary.getFolioId()),
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId() trên paymentDao với các đối số của dòng
            // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : CheckoutServiceImpl.java / validateSettlement()
            // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
            // TÌM HÀM    : findByFolioId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            paymentDao.findByFolioId(connection, invoiceSummary.getFolioId()));
    // [M5 3 - GIẢI THÍCH CODE] So hóa đơn live vừa tính lại với snapshot đã chốt, gồm tổng phí và
    //   từng nhóm phòng, Spa, F&B, minibar, giặt ủi. Chỉ cần một nhóm khác là coi như có thay đổi
    //   sau chốt; hàm ném lỗi yêu cầu kiểm tra và xác nhận lại, thay vì tiếp tục thu theo số cũ.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em tính lại dữ liệu đang sống
    //   rồi so cả tổng phí và từng nhóm phí với bản đã chốt. Kiểm từng nhóm giúp phát hiện thay đổi
    //   cơ cấu ngay cả khi tổng tiền tình cờ không đổi. Có chênh lệch thì dừng và yêu cầu chốt lại.
    //   Mở tiếp FolioCalculator.calculate cùng FolioLineItemDaoImpl.findByFolioId để chứng minh
    //   nguồn phép so. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của
    //   if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu
    //   cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví
    //   dụ cụ thể: Chốt 3500000, sau đó phí phát sinh làm tổng thành 3600000 thì phải kiểm tra và
    //   chốt lại.
    if (live.getTotalCharges().compareTo(invoiceSummary.getTotalCharges()) != 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || live.getTotalPackageCost().compareTo(invoiceSummary.getTotalPackageCost()) != 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || live.getTotalExtraSpa().compareTo(invoiceSummary.getTotalExtraSpa()) != 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || live.getTotalExtraFb().compareTo(invoiceSummary.getTotalExtraFb()) != 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || live.getTotalMinibar().compareTo(invoiceSummary.getTotalMinibar()) != 0

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || live.getTotalLaundry().compareTo(invoiceSummary.getTotalLaundry()) != 0)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Có phí phát
      //   sinh sau khi chốt. Cần điều chỉnh và xác nhận lại hóa đơn.". Tầng gọi bắt ngoại lệ để trả
      //   lỗi; các câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalStateException(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "Có phí phát sinh sau khi chốt. Cần điều chỉnh và xác nhận lại hóa đơn.");
    // [M5 3 - GIẢI THÍCH CODE] Trả kết quả tổng hợp hóa đơn đang giữ trong invoiceSummary cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return invoiceSummary;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm validateSettlement. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm processFinalPaymentAndCheckout với phạm
  //   vi truy cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền
  //   vào. Dòng 3 của khối code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * UC22 — Ghi nhận quyết toán đã xác nhận và hoàn tất trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Các khoản thu tiền mặt, POS hoặc chuyển khoản được lễ tân có quyền xác nhận.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Luồng hỗ trợ quyết toán đã xác nhận. Hàm này hỗ trợ ghi nhận giao dịch đã xác nhận theo
   * request. Số dư âm chọn loại Refund, số dư dương chọn Final_Settlement và giao dịch được lưu
   * Completed trước khi complete trả phòng. Khi giải thích nút trên web, em cần chỉ đúng lời gọi
   * tại Servlet: ProcessPaymentServlet hiện dùng nhánh không cần thu, VietQR hoặc khởi tạo VNPay.
   * Luồng gọi hàm hỗ trợ được xác định bằng nơi tham chiếu tên processFinalPaymentAndCheckout trong
   * source.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  public boolean processFinalPaymentAndCheckout(PaymentRequest request, int roomBookingId)
      throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra request chưa có dữ liệu (null). Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Thiếu thông tin thanh toán.". Nếu sai, bỏ qua nhánh
    //   này và tiếp tục theo code bên dưới.
    if (request == null) throw new IllegalArgumentException("Thiếu thông tin thanh toán.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phương thức thanh toán đọc từ request bằng
    //   getPaymentMethod() chưa có dữ liệu (null) hoặc không thỏa điều kiện
    //   java.util.Set.of("Cash", "Credit Card", "Bank
    //   Transfer").contains(request.getPaymentMethod()). Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Phương thức thanh toán không hợp lệ.". Nếu sai, bỏ
    //   qua nhánh này và tiếp tục theo code bên dưới.
    if (request.getPaymentMethod() == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || !java.util.Set.of("Cash", "Credit Card", "Bank Transfer")
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng contains() trên kết quả phần
            //   biểu thức phía trước.
            .contains(request.getPaymentMethod()))
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Phương
      // thức thanh toán không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      // trong nhánh này không chạy.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // HÀM HIỆN TẠI: processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
      // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
      // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM   : transaction(int accountId,Work<T> work)
      // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
      // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
      // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
      // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
      // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
      //
      // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
      //
      // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
      // TÌM HÀM   : insert(Connection conn,Payment payment)
      // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
      // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh khác.
      //
      // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
      //
      // --------------------------------------------------------------------------
      throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện phương thức thanh toán đọc từ request
    //   bằng getPaymentMethod() bằng giá trị cố định "Cash" và mã tham chiếu giao dịch đọc từ
    //   request bằng getGatewayRef() chưa có dữ liệu (null) hoặc mã tham chiếu giao dịch đọc từ
    //   request bằng getGatewayRef() rỗng hoặc chỉ có khoảng trắng. Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Cần mã giao dịch đã được xác nhận từ POS/ngân
    //   hàng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (!"Cash".equals(request.getPaymentMethod())

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && (request.getGatewayRef() == null || request.getGatewayRef().isBlank()))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Cần mã
      //   giao dịch đã được xác nhận từ POS/ngân hàng.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
      //   lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Cần mã giao dịch đã được xác nhận từ POS/ngân hàng.");

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến bookingId kiểu int để giữ mã lượt đặt tổng. Dấu = bắt
    //   đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm phẩy mới
    //   đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả về.
    int bookingId =
        // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản
        //   đang thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback;
        //   callback thành công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... }
        //   là công việc cần chạy, không phải tạo một request HTTP khác.
        transaction(
            // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này;
            //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            request.getAccountId(),
            // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và
            //   dấu ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
            connection -> {

              // [M5 3 - GIẢI THÍCH CODE] Khai báo biến invoiceSummary kiểu FolioSummaryResponse để
              //   giữ kết quả tổng hợp hóa đơn. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi
              //   trải ở các dòng dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ
              //   được dùng tiếp trong hàm sau khi lời gọi trả về.
              FolioSummaryResponse invoiceSummary =
                  // [M5 3 - GIẢI THÍCH CODE] Đối chiếu folio của phòng với yêu cầu thanh toán: đã
                  //   Finalized, đúng tiền và các nhóm phí chưa đổi sau chốt. Kết quả hợp lệ trả
                  //   hóa đơn để dùng tiếp; sai thì ném lỗi và dừng quyết toán. Các đối số trong
                  //   lời gọi bên dưới phải khớp thứ tự tham số của hàm.
                  validateSettlement(connection, request, roomBookingId);
              // --------------------------------------------------------------------------
              // [M5 3 - GIẢI THÍCH CODE] SQL tìm và khóa lần Final Settlement còn Pending/Pending
              // Reconciliation. Có lần thu như vậy thì ném lỗi để chặn thu tiền lần hai hoặc sửa
              // hóa đơn khi giao dịch chưa rõ kết quả. Các đối số trong lời gọi bên dưới phải
              // khớp thứ tự tham số của hàm.
              //
              // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
              //
              // ĐANG XEM   : CheckoutServiceImpl.java / processFinalPaymentAndCheckout()
              // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
              // TÌM HÀM    : requireNoGatewayPayment
              // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
              // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
              // hàm
              // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
              //
              // --------------------------------------------------------------------------
              checkoutDao.requireNoGatewayPayment(connection, invoiceSummary.getFolioId());

              // [M5 3 - GIẢI THÍCH CODE] Khai báo biến recorded kiểu Payment để giữ giá trị
              //   recorded. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới;
              //   cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong
              //   hàm sau khi lời gọi trả về.
              Payment recorded =
                  // [M5 3 - GIẢI THÍCH CODE] Gọi hàm payment bằng các đối số đang truyền. Xem chữ
                  //   ký cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
                  payment(
                      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí
                      //   từng đối số phải khớp thứ tự tham số trong chữ ký hàm.
                      request,
                      // [M5 3 - GIẢI THÍCH CODE] Gọi getBalanceDue() trên invoiceSummary với các
                      //   đối số của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao
                      //   quanh. UC22: Nếu khách trả dư, ghi giao dịch loại Refund. Trường hợp còn
                      //   phải thu ghi Final Settlement.
                      invoiceSummary.getBalanceDue().signum() < 0
                          // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện
                          //   của biểu thức ba ngôi phía trước đúng.
                          ? PaymentType.REFUND.getDbValue()
                          // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều
                          //   kiện của biểu thức ba ngôi phía trước không đúng.
                          : PaymentType.FINAL_SETTLEMENT.getDbValue(),
                      // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên COMPLETED với các đối số của
                      //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                      PaymentStatus.COMPLETED.getDbValue());
              // --------------------------------------------------------------------------
              // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên paymentDao với các đối số của dòng này;
              // kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              //
              // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
              //
              // ĐANG XEM   : CheckoutServiceImpl.java / processFinalPaymentAndCheckout()
              // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
              // TÌM HÀM    : insert
              // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
              // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
              // hàm
              // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
              //
              // --------------------------------------------------------------------------
              paymentDao.insert(connection, recorded);
              // [M5 3 - GIẢI THÍCH CODE] Gọi hàm audit bằng các đối số đang truyền. Xem chữ ký cùng
              //   tên và phần truy vết hiện có để nối kết quả với bên gọi.
              audit(
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của
                  //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  connection, request.getAccountId(), "CREATE", "payment", recorded.getPaymentId());
              // [M5 3 - GIẢI THÍCH CODE] Cập nhật folio Paid, phòng Checked-Out, check_out_actual
              //   và villa Vacant/Dirty, cùng nhật ký. Hàm dùng transaction bên gọi; chỉ commit
              //   thành công mới chốt toàn bộ nhóm cập nhật này. Các đối số trong lời gọi bên dưới
              //   phải khớp thứ tự tham số của hàm.
              complete(
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getFolioId() trên invoiceSummary với các đối số
                  //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  connection, roomBookingId, invoiceSummary.getFolioId(), request.getAccountId());
              // [M5 3 - GIẢI THÍCH CODE] Em trả kết quả đọc từ getBookingId cho tầng gọi. Đây là
              //   bước lấy dữ liệu từ đối tượng hiện tại để tiếp tục xử lý ở ngoài hàm.
              return invoiceSummary.getBookingId();
            // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc
            //   câu lệnh.
            });
    // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    notifyGuest(bookingId, request.getAccountId());
    // [M5 3 - GIẢI THÍCH CODE] Em trả true cho tầng gọi để báo kết quả kiểm tra hoặc thao tác theo
    //   nhánh hiện tại.
    return true;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm processFinalPaymentAndCheckout. Kết quả hoặc ngoại
  //   lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nhánh này dùng cho nút đã thanh toán đủ. Server đọc lại hóa đơn, yêu
  //   cầu đủ điều kiện, trạng thái Finalized và Balance Due đúng bằng 0. Sau đó gọi complete để trả
  //   phòng mà không tạo thêm giao dịch thu tiền.
  /**
   * UC22 — Hoàn tất trả phòng khi số dư thực tế bằng không.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: A fully prepaid folio skips payment-gateway processing and closes in one transaction.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Ở nhánh khách đã thanh toán đủ, em đọc lại hóa đơn trong transaction và kiểm tra điều kiện trả
   * phòng. compareTo(BigDecimal.ZERO) phải bằng 0 thì mới tiếp tục. Nếu còn số dư, hàm báo lỗi để
   * ngăn hoàn tất. Khi hợp lệ, complete cập nhật hồ sơ và phòng; Servlet sau đó redirect sang trang
   * biên nhận.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // TÌM HÀM   : requireReady(FolioSummaryResponse invoiceSummary)
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public void completeZeroBalanceCheckout(int roomBookingId, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22 happy khi Balance Due đúng bằng 0.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không dùng khi còn số dư dương/âm. Hàm này không gọi notifyGuest.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc summary; requireReady; bắt buộc Finalized và compareTo(ZERO)==0; gọi
    // complete trong transaction.
    // DỮ LIỆU RA / MÀN HÌNH: Không tạo khoản thu mới. complete ghi Paid/Checked-Out/Vacant/Dirty;
    // commit rồi Servlet redirect Summary; GET mới đọc kết quả.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — completeZeroBalanceCheckout(int roomBookingId,int accountId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: summary(Connection connection,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: complete(Connection connection,int roomBookingId,int folioId,int accountId)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong ProcessPaymentServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    // thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    // công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    // chạy, không phải tạo một request HTTP khác.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / completeZeroBalanceCheckout()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : summary
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : số dư thực tế; quay về completeZeroBalanceCheckout, chỉ compareTo(0) và
    // complete()
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    transaction(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. accountId mang mã tài
        //   khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        accountId,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {

          // [M5 3 - GIẢI THÍCH CODE] Đọc phòng, folio, các dòng phí và payment hiện tại rồi tạo DTO
          //   hóa đơn. Hàm còn gắn thông tin booking cùng cờ dịch vụ/giao dịch đang vướng để bước
          //   chốt hoặc quyết toán kiểm tra lại. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          FolioSummaryResponse invoiceSummary = summary(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Yêu cầu canCheckout=true trước khi tiếp tục. Cờ sai sẽ ném lỗi
          //   vì phòng không đúng trạng thái, folio đã Paid hoặc còn Spa/F&B chưa xử lý; các cập
          //   nhật quyết toán sau đó không chạy. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          requireReady(invoiceSummary);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái hồ sơ chi phí đọc từ
          //   invoiceSummary bằng getFolioStatus() bằng FolioStatus.FINALIZED. Nếu đúng, dừng nhánh
          //   bằng IllegalStateException với thông báo "Cần chốt hóa đơn trước khi hoàn tất trả
          //   phòng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Nhánh hoàn tất đủ tiền
          //   cũng yêu cầu hóa đơn đã chốt. Nếu folio chưa Finalized, hàm báo lỗi trước khi gọi
          //   complete. Lễ tân quay về hóa đơn, xác nhận chi phí và chốt số dư bằng finalizeInvoice
          //   rồi mới hoàn tất. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh
          //   báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên
          //   dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để
          //   giải thích phản hồi. Ví dụ cụ thể: Folio còn Open phải đi nút chốt trước bước quyết
          //   toán/hoàn tất.
          if (!FolioStatus.FINALIZED.equals(invoiceSummary.getFolioStatus())) {
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Cần
            //   chốt hóa đơn trước khi hoàn tất trả phòng.". Tầng gọi bắt ngoại lệ để trả lỗi; các
            //   câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalStateException("Cần chốt hóa đơn trước khi hoàn tất trả phòng.");
          // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo
          //   phạm vi bên ngoài khối vừa kết thúc.
          }
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số dư còn phải quyết toán đọc từ invoiceSummary bằng
          //   getBalanceDue() khác số tiền 0 kiểu BigDecimal. Nếu đúng, dừng nhánh bằng
          //   IllegalStateException với thông báo "Hóa đơn vẫn còn số dư; cần thanh toán trước khi
          //   trả phòng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em kiểm tra số dư đọc
          //   lại từ server thật sự bằng 0 trước khi hoàn tất nhánh đã thanh toán đủ. Khác 0 thì
          //   báo còn số dư; amount=0 gửi từ form không thay thế phép kiểm tra này. Ví dụ còn
          //   500000 thì phải quyết toán qua luồng phù hợp trước. Mở tiếp
          //   ProcessPaymentServlet.doPost để chỉ nơi bắt lỗi, hoặc complete khi kiểm tra thành
          //   công. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if
          //   này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu
          //   cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản
          //   hồi. Ví dụ cụ thể: Còn 500000 thì nhánh đã thanh toán đủ bị chặn; bằng đúng 0 mới đi
          //   complete.
          if (invoiceSummary.getBalanceDue().compareTo(BigDecimal.ZERO) != 0) {
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Hóa đơn
            //   vẫn còn số dư; cần thanh toán trước khi trả phòng.". Tầng gọi bắt ngoại lệ để trả
            //   lỗi; các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalStateException("Hóa đơn vẫn còn số dư; cần thanh toán trước khi trả phòng.");
          // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo
          //   phạm vi bên ngoài khối vừa kết thúc.
          }
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật folio Paid, phòng Checked-Out, check_out_actual và
          //   villa Vacant/Dirty, cùng nhật ký. Hàm dùng transaction bên gọi; chỉ commit thành công
          //   mới chốt toàn bộ nhóm cập nhật này. Các đối số trong lời gọi bên dưới phải khớp thứ
          //   tự tham số của hàm.
          complete(connection, roomBookingId, invoiceSummary.getFolioId(), accountId);
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc nhánh với kết quả null. Hàm gọi phải dựa vào hợp
          //   đồng của thao tác để xử lý trường hợp chưa có dữ liệu hoặc hàm transaction không trả
          //   đối tượng.
          return null;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm completeZeroBalanceCheckout. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm payment với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước payment của CheckoutServiceImpl.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param type dữ liệu type dùng trong bước xử lý này
   * @param status dữ liệu status dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: payment(PaymentRequest request,String type,String status)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Payment.java
  // TÌM HÀM   : setFolioId(int folioId)
  // TÌM HÀM   : setAmount(BigDecimal amount)
  // TÌM HÀM   : setPaymentType(PaymentType paymentType)
  // TÌM HÀM   : setPaymentMethod(PaymentMethod paymentMethod)
  // TÌM HÀM   : setGatewayRef(String gatewayRef)
  // TÌM HÀM   : setPaymentStatus(PaymentStatus paymentStatus)
  // TÌM HÀM   : setPaidAt(LocalDateTime paidAt)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
  // TÌM HÀM   : getFolioId()
  // TÌM HÀM   : getAmount()
  // TÌM HÀM   : getPaymentMethod()
  // TÌM HÀM   : getGatewayRef()
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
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
  private Payment payment(PaymentRequest request, String type, String status) {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng Payment và giữ ở biến paymentData. Các lệnh ngay
    //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    Payment paymentData = new Payment();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc từ request bằng getFolioId() vào mã
    //   hồ sơ chi phí (folio) của đối tượng paymentData qua setFolioId. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    paymentData.setFolioId(request.getFolioId());
    // [M5 3 - GIẢI THÍCH CODE] Gán số tiền đọc từ request bằng getAmount() vào số tiền của đối
    //   tượng paymentData qua setAmount. Giá trị này được các bước sau đọc lại qua getter; setter
    //   chưa tự lưu SQL hay chuyển trang.
    paymentData.setAmount(request.getAmount());
    // [M5 3 - GIẢI THÍCH CODE] Gán enum PaymentType chuyển từ type để Java so sánh bằng trạng thái
    //   chuẩn vào loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền của đối tượng paymentData
    //   qua setPaymentType. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
    //   SQL hay chuyển trang.
    paymentData.setPaymentType(PaymentType.fromDbValue(type));
    // [M5 3 - GIẢI THÍCH CODE] Gán
    //   com.grandhaven.constant.PaymentMethod.fromDbValue(request.getPaymentMethod()) vào phương
    //   thức thanh toán của đối tượng paymentData qua setPaymentMethod. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    paymentData.setPaymentMethod(
        // [M5 3 - GIẢI THÍCH CODE] Gọi fromDbValue() trên PaymentMethod với các đối số của dòng
        //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        com.grandhaven.constant.PaymentMethod.fromDbValue(request.getPaymentMethod()));
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu giao dịch đọc từ request bằng getGatewayRef() vào
    //   mã tham chiếu giao dịch của đối tượng paymentData qua setGatewayRef. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    paymentData.setGatewayRef(request.getGatewayRef());
    // [M5 3 - GIẢI THÍCH CODE] Gán enum PaymentStatus chuyển từ trạng thái đang xử lý (status) để
    //   Java so sánh bằng trạng thái chuẩn vào trạng thái giao dịch của đối tượng paymentData qua
    //   setPaymentStatus. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    paymentData.setPaymentStatus(PaymentStatus.fromDbValue(status));
    // [M5 3 - GIẢI THÍCH CODE] Gán PaymentStatus.COMPLETED.getDbValue().equals(status) ?
    //   LocalDateTime.now() : null vào thời điểm thanh toán của đối tượng paymentData qua
    //   setPaidAt. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    paymentData.setPaidAt(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên COMPLETED với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        PaymentStatus.COMPLETED.getDbValue().equals(status) ? LocalDateTime.now() : null);
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm. Trả paymentData về tầng gọi rồi kết thúc hàm ở nhánh này.
    return paymentData;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm payment. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Đây là nhóm cập nhật sau khi quyết toán hợp lệ. Hàm ghi folio Paid và
  //   số dư 0, chuyển phòng đặt Checked-Out, lưu check_out_actual và kiểm tra booking nhiều phòng.
  //   Villa được đổi Vacant/Dirty và các thay đổi có audit; mọi lệnh dùng Connection của
  //   transaction đang chạy.
  /**
   * UC22 — Cập nhật hồ sơ Paid, trạng thái phòng và thời điểm trả phòng thực tế.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Chốt folio Paid, cập nhật phòng và villa trong cùng transaction. Booking chỉ kết thúc khi
   * phòng cuối cùng đã trả.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Các trạng thái lưu tại đây là dữ liệu để CheckoutSummaryServlet kiểm tra folio Paid và
   * hiển thị biên nhận.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gom cập nhật trả phòng vào hàm complete. Folio được chuyển Paid, phòng được chuyển
   * Checked-Out và ghi check_out_actual. Hàm còn kiểm tra việc hoàn tất booking tổng để xử lý các
   * bước liên quan theo điều kiện trong code. Các thay đổi chạy cùng Connection của transaction
   * ngoài. Thời điểm checkout vừa ghi được dùng khi DAO lọc doanh thu.
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @param accountId mã tài khoản thực hiện thao tác
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
  // TÌM HÀM   : findById(Connection conn,int roomBookingId)
  // TÌM HÀM   : updateStatus(Connection conn,int roomBookingId,String status)
  // TÌM HÀM   : updateCheckOutActual(Connection conn,int roomBookingId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  // TÌM HÀM   : update(Connection conn,Folio folio)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : finishBooking(Connection conn,int bookingId)
  // TÌM HÀM   : awardLoyalty(Connection connection,int bookingId,int points)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  //
  // BƯỚC 5 / MỞ FILE: src/java/com/grandhaven/dao/VillaDao.java
  // TÌM HÀM   : updateStatusForCheckout(Connection conn,int villaId)
  //
  // BƯỚC 6 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void complete(Connection connection, int roomBookingId, int folioId, int accountId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Điểm ghi trạng thái cuối sau khi nhánh gọi chấp nhận quyết toán.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không gọi complete chỉ vì đã hiện QR hay VNPay vẫn Pending.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Lấy RoomBooking/Folio; balance 0, Paid -> folioDao.update; updateStatus
    // Checked-Out, updateCheckOutActual. finishBooking chỉ kết thúc booking tổng khi mọi phòng đã
    // ra. Loyalty có điều kiện; updateStatusForCheckout đặt Vacant/Dirty; audit.
    // DỮ LIỆU RA / MÀN HÌNH: Setter đổi RAM; DAO ghi DB. complete dùng Connection bên ngoài và
    // không tự commit. Commit xong Summary Servlet mới đọc/hiển thị kết quả.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // MỞ FILE : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM : update
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: update(Connection conn,Folio folio)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM : updateStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateStatus(Connection conn,int roomBookingId,String status)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM : updateCheckOutActual
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateCheckOutActual(Connection conn,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : finishBooking
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: finishBooking(Connection conn,int bookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/VillaDao.java
    // TÌM HÀM : updateStatusForCheckout
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateStatusForCheckout(Connection conn,int villaId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến room kiểu RoomBooking rồi nhận giá trị từ biểu thức
    // bên phải. Biến giữ thông tin phòng đặt đọc từ database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM    : findById
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    RoomBooking room = roomDao.findById(connection, roomBookingId);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến folio kiểu Folio rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ hồ sơ chi phí của phòng.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    Folio folio = folioDao.findByRoomBookingId(connection, roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Gán số dư trong đối tượng Folio về 0 ở bước hoàn tất quyết toán. Đây
    //   mới là thay đổi trong bộ nhớ; lệnh folioDao.update bên dưới mới lưu số dư cùng trạng thái
    //   xuống SQL trong transaction.
    folio.setBalanceDue(BigDecimal.ZERO);
    // [M5 3 - GIẢI THÍCH CODE] Gán FolioStatus.PAID vào trạng thái hồ sơ chi phí của đối tượng
    //   folio qua setFolioStatus. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
    //   lưu SQL hay chuyển trang.
    folio.setFolioStatus(FolioStatus.PAID);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi update() trên folioDao với các đối số của dòng này; kết quả hoặc
    // tác động được dùng theo câu lệnh bao quanh.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : update
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    folioDao.update(connection, folio);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi updateStatus() trên roomDao với các đối số của dòng này; kết quả
    // hoặc tác động được dùng theo câu lệnh bao quanh. UC22: Kết thúc lượt lưu trú của đúng phòng
    // đang được xử lý.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM    : updateStatus
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    roomDao.updateStatus(connection, roomBookingId, "Checked-Out");
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Em gọi updateCheckOutActual. Lưu thời điểm trả phòng thực tế, được
    // dùng khi lọc doanh thu. UC24: Ghi giờ trả phòng thực tế để báo cáo doanh thu có mốc truy
    // vấn đúng. UC24: Thời điểm trả thực tế ghi vào room_booking là mốc mà
    // AnalyticsDaoImpl.findRevenue() dùng để lọc doanh thu. Trong complete, chỉ folioDao.update,
    // roomDao.updateStatus và dòng này. Folio thành Paid, phòng thành Checked-Out và có thời điểm
    // trả phòng thực tế. Thời điểm này được dùng lại khi lọc doanh thu.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM    : updateCheckOutActual
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    roomDao.updateCheckOutActual(connection, roomBookingId);
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Em gọi finishBooking. Kiểm tra và xử lý hoàn tất booking tổng sau
    // bước trả phòng.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : finishBooking
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    boolean stayCompleted = checkoutDao.finishBooking(connection, room.getBookingId());
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra stayCompleted và điểm thưởng cấu hình cho kỳ nghỉ hoàn tất
    //   (loyaltyPointsPerStay) lớn hơn 0.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
    //   dưới.
    if (stayCompleted && loyaltyPointsPerStay > 0) {
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Em gọi awardLoyalty. Ghi nhận điểm theo điều kiện hoàn tất kỳ nghỉ
      // trong transaction.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : CheckoutServiceImpl.java / complete()
      // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM    : awardLoyalty
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      checkoutDao.awardLoyalty(connection, room.getBookingId(), loyaltyPointsPerStay);
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến loyaltyLog. Các lệnh ngay
      //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      AuditLog loyaltyLog = new AuditLog();
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào mã tài khoản của đối tượng
      //   loyaltyLog qua setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter
      //   chưa tự lưu SQL hay chuyển trang.
      loyaltyLog.setAccountId(accountId);
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "UPDATE" vào loại thao tác trong nhật ký của
      //   đối tượng loyaltyLog qua setAction. Giá trị này được các bước sau đọc lại qua getter;
      //   setter chưa tự lưu SQL hay chuyển trang.
      loyaltyLog.setAction("UPDATE");
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "guest_profile" vào đối tượng dữ liệu chịu tác
      //   động của đối tượng loyaltyLog qua setEntityAffected. Giá trị này được các bước sau đọc
      //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      loyaltyLog.setEntityAffected("guest_profile");
      // [M5 3 - GIẢI THÍCH CODE] Gán LocalDateTime.now() vào thời điểm ghi nhật ký của đối tượng
      //   loyaltyLog qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter
      //   chưa tự lưu SQL hay chuyển trang.
      loyaltyLog.setTimestamp(LocalDateTime.now());
      // [M5 3 - GIẢI THÍCH CODE] Gán "UC22 loyalty; booking=" + room.getBookingId() + "; points=" +
      //   loyaltyPointsPerStay vào chi tiết thao tác của đối tượng loyaltyLog qua setDetails. Giá
      //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      loyaltyLog.setDetails(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "UC22 loyalty; booking=" + room.getBookingId() + "; points=" + loyaltyPointsPerStay);
      // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh.
      auditLogDao.insert(connection, loyaltyLog);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi updateStatusForCheckout() trên villaDao với các đối số của dòng
    // này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh. UC22: Cập nhật villa Vacant
    // và Dirty trong cùng transaction trả phòng. UC22: Đặt villa về Vacant ở lễ tân và Dirty ở
    // housekeeping để chuẩn bị cho lần sử dụng tiếp theo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / complete()
    // MỞ FILE    : src/java/com/grandhaven/dao/VillaDao.java
    // TÌM HÀM    : updateStatusForCheckout
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    villaDao.updateStatusForCheckout(connection, room.getVillaId());
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm audit bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    audit(connection, accountId, "UPDATE", "folio", folioId);
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm audit bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    audit(connection, accountId, "UPDATE", "room_booking", roomBookingId);
    // [M5 3 - GIẢI THÍCH CODE] Gọi getBookingId() trên room với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    audit(connection, accountId, "UPDATE", "booking", room.getBookingId());
    // [M5 3 - GIẢI THÍCH CODE] Gọi getVillaId() trên room với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh.
    audit(connection, accountId, "UPDATE", "villa", room.getVillaId());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm complete. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm đọc lại và kiểm tra hóa đơn, chỉ nhận số dư dương và chặn lần thu
  //   đang chờ. Sau đó tạo mã tham chiếu riêng, URL VNPay có chữ ký và payment Pending. URL chỉ để
  //   khởi tạo giao dịch; bước này chưa xác nhận thu tiền và chưa checkout.
  /**
   * UC22 — Khởi tạo lần thanh toán và trả URL VNPay có chữ ký.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Lưu giao dịch Pending trước khi chuyển sang VNPay. Kết quả có chữ ký được xử lý qua IPN
   * hoặc qua trang quay về khi dùng Sandbox.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param clientIp địa chỉ IP phía gửi yêu cầu
   * @return URL thanh toán VNPay đã được tạo và ký
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public String startVnpayPayment(PaymentRequest request, int roomBookingId, String clientIp)
      throws SQLException {
    // --------------------------------------------------------------------------
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong ProcessPaymentServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Service kiểm hóa đơn rồi tạo giao dịch Pending và URL có chữ ký của
    // VNPay. URL được redirect cho khách chọn/thực hiện thanh toán; chỉ tạo URL chưa làm phòng
    // Checked-Out. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / startVnpayPayment()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : validateSettlement
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : kiểm mã folio, Finalized, số tiền và phí thay đổi. Quay về overload
    // startVnpayPayment có bankCode
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return startVnpayPayment(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. roomBookingId mang mã
        //   của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        request, roomBookingId, clientIp, VnpayGateway.GATEWAY_SELECTION_BANK_CODE);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm startVnpayPayment. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm đọc lại và kiểm tra hóa đơn, chỉ nhận số dư dương và chặn lần thu
  //   đang chờ. Sau đó tạo mã tham chiếu riêng, URL VNPay có chữ ký và payment Pending. URL chỉ để
  //   khởi tạo giao dịch; bước này chưa xác nhận thu tiền và chưa checkout.
  /**
   * UC22 — Khởi tạo lần thanh toán và trả URL VNPay có chữ ký.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Credit card may be forced; an empty code delegates method selection to VNPay.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param clientIp địa chỉ IP phía gửi yêu cầu
   * @param bankCode mã kênh ngân hàng của VNPay
   * @return URL thanh toán VNPay đã được tạo và ký
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public String startVnpayPayment(
      PaymentRequest request, int roomBookingId, String clientIp, String bankCode) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: chọn VNPay để thu số dư dương.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Muốn chứng minh hoàn tất phải đi tiếp IPN hoặc nhánh Sandbox được phép, không dừng
    // ở URL.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Overload ngắn chuyển sang overload có bankCode. Nhánh thực hiện kiểm
    // settlement, tiền dương, không có pending; tạo GH reference, URL ký và Payment Final
    // Settlement Pending.
    // DỮ LIỆU RA / MÀN HÌNH: Commit attempt/audit rồi trả URL -> ProcessPaymentServlet.sendRedirect
    // -> browser mở VNPay. Pending chưa phải đã nhận tiền và chưa checkout.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: validateSettlement(Connection connection,PaymentRequest request,int
    // roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/util/VnpayGateway.java
    // TÌM HÀM : createPaymentUrl
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: createPaymentUrl(String reference,BigDecimal amount,String ip)
    // KHAI BÁO THẬT: createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode)
    // KHAI BÁO THẬT: createPaymentUrl(String reference,BigDecimal amount,String ip,String
    // bankCode,String orderInfo)
    // KHAI BÁO THẬT: createPaymentUrl(String reference,BigDecimal amount,String ip,String
    // bankCode,String orderInfo,String contextPath)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM : insert
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: insert(Connection conn,Payment payment)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : handleVnpayNotification
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: handleVnpayNotification(Map<String, String> params)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong ProcessPaymentServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Nếu có bankCode không rỗng, nó phải trùng một trong các kênh VNPay
    // mà code cho phép. Mã lạ bị ném lỗi trước khi tạo giao dịch. Giá trị null/rỗng được để cho
    // cơ chế chọn kênh mặc định của cổng xử lý theo hàm tạo URL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / startVnpayPayment()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : validateSettlement
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : kiểm mã folio, Finalized, số tiền và phí thay đổi. Quay về overload
    // startVnpayPayment có bankCode
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    if (bankCode != null

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && !bankCode.isBlank()

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && !VnpayGateway.CREDIT_CARD_BANK_CODE.equals(bankCode)

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && !VnpayGateway.QR_CODE_BANK_CODE.equals(bankCode))
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Kênh thanh
      // toán VNPay không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      // nhánh này không chạy.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // HÀM HIỆN TẠI: startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
      // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
      // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM   : transaction(int accountId,Work<T> work)
      // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
      // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
      // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
      //
      // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
      //
      // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
      // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
      //
      // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
      // TÌM HÀM   : insert(Connection conn,Payment payment)
      // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
      // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh khác.
      // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
      //
      // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
      // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
      //
      // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
      //
      // --------------------------------------------------------------------------
      throw new IllegalArgumentException("Kênh thanh toán VNPay không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    //   thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    //   công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    //   chạy, không phải tạo một request HTTP khác.
    return transaction(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        request.getAccountId(),
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {

          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến invoiceSummary kiểu FolioSummaryResponse để giữ
          //   kết quả tổng hợp hóa đơn. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các
          //   dòng dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp
          //   trong hàm sau khi lời gọi trả về.
          FolioSummaryResponse invoiceSummary =
              // [M5 3 - GIẢI THÍCH CODE] Đối chiếu folio của phòng với yêu cầu thanh toán: đã
              //   Finalized, đúng tiền và các nhóm phí chưa đổi sau chốt. Kết quả hợp lệ trả hóa
              //   đơn để dùng tiếp; sai thì ném lỗi và dừng quyết toán. Các đối số trong lời gọi
              //   bên dưới phải khớp thứ tự tham số của hàm.
              validateSettlement(connection, request, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra dấu của số dư còn phải quyết toán đọc từ
          //   invoiceSummary bằng getBalanceDue() (-1 âm, 0 bằng 0, 1 dương) không vượt quá 0. Nếu
          //   đúng, dừng nhánh bằng IllegalArgumentException với thông báo "VNPay chỉ dùng cho
          //   khoản phải thu lớn hơn 0.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: VNPay chỉ dùng khi hóa
          //   đơn còn khoản phải thu lớn hơn 0. signum bằng 0 hoặc âm làm yêu cầu khởi tạo bị từ
          //   chối. Số dư 0 đi qua completeZeroBalanceCheckout trên giao diện. Mở tiếp
          //   ProcessPaymentServlet.doPost để chỉ nhánh phương thức và cách chuyển lỗi về hóa đơn.
          //   Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này
          //   và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu
          //   đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi.
          //   Ví dụ cụ thể: Số dư 0 dùng nút hoàn tất đủ tiền; VNPay/VietQR trong hàm này yêu cầu
          //   khoản phải thu dương.
          if (invoiceSummary.getBalanceDue().signum() <= 0)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo
            //   "VNPay chỉ dùng cho khoản phải thu lớn hơn 0.". Tầng gọi bắt ngoại lệ để trả lỗi;
            //   các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException("VNPay chỉ dùng cho khoản phải thu lớn hơn 0.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] SQL tìm và khóa lần Final Settlement còn Pending/Pending
          // Reconciliation. Có lần thu như vậy thì ném lỗi để chặn thu tiền lần hai hoặc sửa hóa
          // đơn khi giao dịch chưa rõ kết quả. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          // tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : requireNoGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.requireNoGatewayPayment(connection, invoiceSummary.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Gán "GH" + request.getAccountId() + "R" + roomBookingId + "X"
          //   + UUID.randomUUID().toString().replace("-", "") vào mã tham chiếu giao dịch của đối
          //   tượng request qua setGatewayRef. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          request.setGatewayRef(
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "GH"
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của
                  //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + request.getAccountId()
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  + "R"
                  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối
                  //   số và dấu ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
                  + roomBookingId
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  + "X"
                  // [M5 3 - GIẢI THÍCH CODE] Gọi randomUUID() trên UUID với các đối số của dòng
                  //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + UUID.randomUUID().toString().replace("-", ""));
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "VNPay" vào phương thức thanh toán của đối
          //   tượng request qua setPaymentMethod. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          request.setPaymentMethod("VNPay");
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến url kiểu String để giữ giá trị url. Dấu = bắt
          //   đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm
          //   phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả
          //   về.
          String url =
              // [M5 3 - GIẢI THÍCH CODE] Gọi createPaymentUrl() trên VnpayGateway với các đối số
              //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              VnpayGateway.createPaymentUrl(
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getGatewayRef() trên request với các đối số của
                  //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  request.getGatewayRef(), request.getAmount(), clientIp, bankCode,
                  // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                  //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                  "Checkout folio " + request.getGatewayRef(), request.getApplicationContextPath());

          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến recorded kiểu Payment để giữ giá trị recorded.
          //   Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến
          //   dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời
          //   gọi trả về.
          Payment recorded =
              // [M5 3 - GIẢI THÍCH CODE] Gọi hàm payment bằng các đối số đang truyền. Xem chữ ký
              //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
              payment(
                  // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng
                  //   đối số phải khớp thứ tự tham số trong chữ ký hàm.
                  request,
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên FINAL_SETTLEMENT với các đối số
                  //   của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  PaymentType.FINAL_SETTLEMENT.getDbValue(),
                  // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên PENDING với các đối số của dòng
                  //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  PaymentStatus.PENDING.getDbValue());
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên paymentDao với các đối số của dòng này; kết
          // quả hoặc tác động được dùng theo câu lệnh bao quanh. Trong startVnpayPayment,
          // validateSettlement đối chiếu hồ sơ, trạng thái và số tiền. Service tạo URL có chữ ký
          // và lưu Payment Pending trước khi trả URL cho Servlet. Mã tham chiếu dùng để đối chiếu
          // khi VNPay trả kết quả.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
          // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
          // TÌM HÀM    : insert
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          paymentDao.insert(connection, recorded);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          audit(connection, request.getAccountId(), "CREATE", "payment", recorded.getPaymentId());
          // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số
          //   phải khớp thứ tự tham số trong chữ ký hàm. Chuyển URL cho servlet redirect trình
          //   duyệt sau khi transaction lưu payment Pending đã commit.
          return url;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm startVnpayPayment. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm kiểm tra quyết toán và số dư dương, tạo mã VQR, lưu payment
  //   Pending theo phương thức Bank Transfer rồi trả dữ liệu QR. Chỉ tạo QR chưa chứng minh tiền đã
  //   về; lễ tân phải xác nhận ở bước sau.
  /**
   * UC22 — Khởi tạo lần chuyển khoản và dữ liệu hiển thị VietQR.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Tạo giao dịch chuyển khoản Pending trước khi hiển thị ảnh QR ngân hàng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em kiểm tra yêu cầu quyết toán và ngăn tạo lần thu mới khi còn giao dịch đang vướng. Service
   * tạo mã tham chiếu, ghi Payment Pending cho chuyển khoản rồi trả VietQrTransferResponse gồm
   * thông tin để hiển thị QR. Servlet đặt DTO vào request transfer và mở vietqr.jsp. Khi khách
   * chuyển xong, lễ tân đi qua confirmVietQrTransfer để xác nhận lần thu này.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : insert(Connection conn,Payment payment)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public VietQrTransferResponse startVietQrTransfer(PaymentRequest request, int roomBookingId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: chọn Bank transfer QR.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không có tự đối chiếu ngân hàng ở bước hiển thị; lễ tân kiểm thực nhận rồi confirm.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Validate settlement; tiền dương; không có pending; tạo VQR reference,
    // lưu Bank Transfer Pending và dữ liệu VietQrTransferResponse.
    // DỮ LIỆU RA / MÀN HÌNH: DTO transfer -> ProcessPaymentServlet.setAttribute -> vietqr.jsp đọc
    // ảnh QR, tài khoản và số tiền. Hiện QR chưa chứng minh nhận tiền.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — startVietQrTransfer(PaymentRequest request,int roomBookingId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: validateSettlement(Connection connection,PaymentRequest request,int
    // roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM : insert
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: insert(Connection conn,Payment payment)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: confirmVietQrTransfer(int roomBookingId,String reference,String
    // bankReference,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    // thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    // công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    // chạy, không phải tạo một request HTTP khác.
    //
    // --------------------------------------------------------------------------
    return transaction(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        request.getAccountId(),
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // [M5 3 - GIẢI THÍCH CODE] Đối chiếu folio của phòng với yêu cầu thanh toán: đã
          //   Finalized, đúng tiền và các nhóm phí chưa đổi sau chốt. Kết quả hợp lệ trả hóa đơn để
          //   dùng tiếp; sai thì ném lỗi và dừng quyết toán. Các đối số trong lời gọi bên dưới phải
          //   khớp thứ tự tham số của hàm.
          FolioSummaryResponse invoice = validateSettlement(connection, request, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra dấu của số dư còn phải quyết toán đọc từ invoice bằng
          //   getBalanceDue() (-1 âm, 0 bằng 0, 1 dương) không vượt quá 0. Nếu đúng, dừng nhánh
          //   bằng IllegalArgumentException với thông báo "QR chuyển khoản chỉ dùng cho khoản phải
          //   thu lớn hơn 0.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: VietQR chỉ khởi tạo cho
          //   khoản phải thu dương. Số dư 0 hoặc âm không đủ điều kiện tạo lần chuyển khoản ở hàm
          //   này. Lỗi được ProcessPaymentServlet đưa về invoice.jsp; khi số dư 0 dùng nút Hoàn tất
          //   trả phòng đã thanh toán đủ. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ
          //   qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều
          //   kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay
          //   sau if để giải thích phản hồi. Ví dụ cụ thể: Số dư 0 dùng nút hoàn tất đủ tiền;
          //   VNPay/VietQR trong hàm này yêu cầu khoản phải thu dương.
          if (invoice.getBalanceDue().signum() <= 0)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "QR
            //   chuyển khoản chỉ dùng cho khoản phải thu lớn hơn 0.". Tầng gọi bắt ngoại lệ để trả
            //   lỗi; các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException("QR chuyển khoản chỉ dùng cho khoản phải thu lớn hơn 0.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] SQL tìm và khóa lần Final Settlement còn Pending/Pending
          // Reconciliation. Có lần thu như vậy thì ném lỗi để chặn thu tiền lần hai hoặc sửa hóa
          // đơn khi giao dịch chưa rõ kết quả. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          // tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : requireNoGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.requireNoGatewayPayment(connection, invoice.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Gán "VQR" + request.getAccountId() + "R" + roomBookingId + "X"
          //   + UUID.randomUUID().toString().replace("-", "") vào mã tham chiếu giao dịch của đối
          //   tượng request qua setGatewayRef. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          request.setGatewayRef(
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "VQR" + request.getAccountId() + "R" + roomBookingId + "X"
                  // [M5 3 - GIẢI THÍCH CODE] Gọi randomUUID() trên UUID với các đối số của dòng
                  //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                  + UUID.randomUUID().toString().replace("-", ""));
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "Bank Transfer" vào phương thức thanh toán
          //   của đối tượng request qua setPaymentMethod. Giá trị này được các bước sau đọc lại qua
          //   getter; setter chưa tự lưu SQL hay chuyển trang.
          request.setPaymentMethod("Bank Transfer");
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến payment kiểu Payment để giữ đối tượng giao dịch
          //   thanh toán. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới;
          //   cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm
          //   sau khi lời gọi trả về.
          Payment payment =
              // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên FINAL_SETTLEMENT với các đối số của
              //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              payment(request, PaymentType.FINAL_SETTLEMENT.getDbValue(), PaymentStatus.PENDING.getDbValue());
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên paymentDao với các đối số của dòng này; kết
          // quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / transaction()
          // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
          // TÌM HÀM    : insert
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          paymentDao.insert(connection, payment);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          audit(connection, request.getAccountId(), "CREATE", "payment", payment.getPaymentId());
          // [M5 3 - GIẢI THÍCH CODE] Em trả kết quả đọc từ getGatewayRef cho tầng gọi. Đây là bước
          //   lấy dữ liệu từ đối tượng hiện tại để tiếp tục xử lý ở ngoài hàm.
          return VietQrGateway.create(request.getGatewayRef(), request.getAmount());
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm startVietQrTransfer. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Đây là bước lễ tân xác nhận tiền chuyển khoản. Hàm kiểm mã VQR/chứng
  //   từ, đúng phòng, trạng thái Pending, số tiền và khả năng checkout. Khi hợp lệ mới cập nhật
  //   payment Completed, gọi complete và lưu audit chứng từ.
  /**
   * UC22 — Xác nhận lần chuyển khoản đã được lễ tân đối chiếu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: The receptionist's bank-app verification is required before state transition.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em dùng reference để tìm đúng giao dịch Bank Transfer và kiểm tra mã phòng, trạng thái giao
   * dịch, số tiền và điều kiện trả phòng. Mã ngân hàng đi cùng bước xác nhận để truy vết. Nếu dữ
   * liệu còn khớp, DAO cập nhật kết quả lần thu rồi complete cập nhật trả phòng trong cùng
   * transaction. Vì vậy biên nhận chỉ được mở sau khi thao tác xác nhận xử lý thành công. Khai báo
   * biến roomBookingId để giữ mã phòng đặt để tìm folio.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @param reference mã tham chiếu của giao dịch
   * @param bankReference mã giao dịch ngân hàng để truy vết khoản chuyển khoản
   * @param accountId mã tài khoản thực hiện thao tác
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : transaction(int accountId,Work<T> work)
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
  // TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public boolean confirmVietQrTransfer(

      int roomBookingId, String reference, String bankReference, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22 xác nhận khoản QR sau khi đối chiếu ngân hàng.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Sai phòng/mã/tiền, đã xử lý hoặc readiness đổi thì bị từ chối. Hàm không tự gọi API
    // xác minh tài khoản ngân hàng.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm định dạng reference/bankReference; lock; attempt Bank Transfer đúng
    // phòng và Pending; summary có balance bằng attempt.amount, canCheckout. Đổi Payment Completed,
    // complete, audit bankReference và commit.
    // DỮ LIỆU RA / MÀN HÌNH: notifyGuest sau transaction; Servlet redirect Summary. Payment
    // Pending/Completed khác trạng thái Folio Finalized/Paid.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findFinalPayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findFinalPayment(Connection conn,String reference,String paymentMethod)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : updateFinalPaymentStatus
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: updateFinalPaymentStatus(Connection conn,String reference,String
    // paymentMethod,String status)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: complete(Connection connection,int roomBookingId,int folioId,int accountId)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong ConfirmVietQrTransferServlet.java →
    // doPost() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm định dạng mã VQR của lần chuyển khoản và mã chứng từ ngân hàng.
    // bankReference phải có 6–160 ký tự theo mẫu. Không đạt thì chưa truy vấn/xác nhận lần thu;
    // đạt mới vào transaction để kiểm đúng phòng, tiền và trạng thái.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / confirmVietQrTransfer()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findFinalPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : hợp đồng tìm lần chuyển khoản. DAOImpl cùng hàm kiểm dữ liệu; quay về
    // confirmVietQrTransfer để xem kiểm Pending và tiền
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    if (reference == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || !reference.matches("VQR[0-9]+R[0-9]+X[a-f0-9]{32}")

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || bankReference == null

        // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
        //   đúng; nhánh if phía trên xử lý kết quả đó.
        || !bankReference.matches("[\\p{L}\\p{N} ._:/-]{6,160}"))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Cần mã
      //   giao dịch ngân hàng hợp lệ để xác nhận chuyển khoản.". Tầng gọi bắt ngoại lệ để trả lỗi;
      //   các câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Cần mã giao dịch ngân hàng hợp lệ để xác nhận chuyển khoản.");
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến bookingId kiểu int[] rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking.
    int[] bookingId = {0};
    // [M5 3 - GIẢI THÍCH CODE] Chuyển nhóm nghiệp vụ bên dưới vào transaction với mã tài khoản đang
    //   thao tác. transaction kiểm quyền và cung cấp cùng Connection cho callback; callback thành
    //   công mới commit, lỗi thì rollback. Các lệnh trong connection -> { ... } là công việc cần
    //   chạy, không phải tạo một request HTTP khác.
    transaction(
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. accountId mang mã tài
        //   khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        accountId,
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        connection -> {
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong
          // Connection đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi
          // của transaction không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải
          // khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / confirmVietQrTransfer()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : lockRoom
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.lockRoom(connection, roomBookingId);
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến payment kiểu PaymentRequest rồi nhận giá trị từ
          // biểu thức bên phải. Biến giữ giá trị payment. DAO tìm lần quyết toán bằng mã tham
          // chiếu đúng loại chuyển khoản. Service kiểm tra giao dịch và so số tiền đã lưu với số
          // dư hiện tại trước khi xác nhận.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / confirmVietQrTransfer()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : findFinalPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          PaymentRequest payment = checkoutDao.findFinalPayment(connection, reference, "Bank Transfer");
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra đối tượng giao dịch thanh toán (payment) chưa có dữ
          //   liệu (null) hoặc mã của từng phòng đặt đọc từ payment bằng getRoomBookingId() khác mã
          //   của từng phòng đặt (roomBookingId). Nếu đúng, dừng nhánh bằng
          //   IllegalArgumentException với thông báo "Giao dịch QR không thuộc phòng đặt này.". Nếu
          //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em xác minh mã QR tìm
          //   được tồn tại và thuộc đúng phòng đang xác nhận. Mã không tồn tại hoặc của phòng khác
          //   bị từ chối trước cập nhật giao dịch. Mở tiếp CheckoutDaoImpl.findFinalPayment để chỉ
          //   tìm theo reference và phương thức Bank Transfer; ConfirmVietQrTransferServlet đưa
          //   thông báo về hóa đơn. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua
          //   nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện
          //   if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if
          //   để giải thích phản hồi. Ví dụ cụ thể: Mã chuyển khoản không tồn tại hoặc thuộc phòng
          //   khác thì bị từ chối.
          if (payment == null || payment.getRoomBookingId() != roomBookingId)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Giao
            //   dịch QR không thuộc phòng đặt này.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
            //   sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException("Giao dịch QR không thuộc phòng đặt này.");
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra enum PaymentStatus chuyển từ trạng thái giao dịch đọc
          //   từ payment bằng getPaymentStatus() để Java so sánh bằng trạng thái chuẩn khác
          //   PaymentStatus.PENDING. Nếu đúng, dừng nhánh bằng IllegalStateException với thông báo
          //   "Giao dịch QR đã được xử lý.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
          //   dưới.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Lần chuyển khoản phải
          //   còn Pending mới được xác nhận ở nhánh này. Trạng thái đã xử lý làm yêu cầu dừng,
          //   tránh xác nhận lần nữa. Mở tiếp CheckoutDaoImpl.updateFinalPaymentStatus để chỉ bước
          //   đổi trạng thái sau khi tất cả điều kiện hợp lệ. Trường hợp hợp lệ: Khi dữ liệu thỏa
          //   yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp
          //   bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem
          //   throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Một lần QR đã
          //   xử lý không được xác nhận lại qua nhánh Pending.
          if (PaymentStatus.fromDbValue(payment.getPaymentStatus()) != PaymentStatus.PENDING)
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Giao
            //   dịch QR đã được xử lý.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
            //   trong nhánh này không chạy.
            throw new IllegalStateException("Giao dịch QR đã được xử lý.");

          // [M5 3 - GIẢI THÍCH CODE] Đọc phòng, folio, các dòng phí và payment hiện tại rồi tạo DTO
          //   hóa đơn. Hàm còn gắn thông tin booking cùng cờ dịch vụ/giao dịch đang vướng để bước
          //   chốt hoặc quyết toán kiểm tra lại. Các đối số trong lời gọi bên dưới phải khớp thứ tự
          //   tham số của hàm.
          FolioSummaryResponse invoice = summary(connection, roomBookingId);
          // [M5 3 - GIẢI THÍCH CODE] Đối chiếu số tiền hiện tại với số tiền của yêu cầu hoặc giao
          //   dịch bằng BigDecimal.compareTo. Kết quả khác 0 là không bằng nhau; nhánh lỗi ngăn xác
          //   nhận trên hóa đơn đã đổi tiền. Đọc thông báo throw ngay dưới để biết điều kiện cần xử
          //   lý lại.
          // [M5 2 - LUỒNG PHỤ]
          //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em so số dư hiện tại
          //   với tiền của lần chuyển khoản và kiểm lại điều kiện trả phòng. Tiền chênh lệch hoặc
          //   canCheckout false thì dừng, yêu cầu kiểm tra và chốt lại hồ sơ. Hợp lệ mới cập nhật
          //   Completed và gọi complete; nguồn dữ liệu là summary và
          //   CheckoutDaoImpl.findFinalPayment. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ,
          //   bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi
          //   điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback
          //   ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Phòng vẫn Checked-In nhưng Spa còn
          //   Scheduled thì điều kiện trả phòng chưa đạt.
          if (invoice.getBalanceDue().compareTo(payment.getAmount()) != 0 || !invoice.isCanCheckout())
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Số dư
            //   hóa đơn đã thay đổi; cần chốt lại trước khi xác nhận.". Tầng gọi bắt ngoại lệ để
            //   trả lỗi; các câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalStateException("Số dư hóa đơn đã thay đổi; cần chốt lại trước khi xác nhận.");
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateFinalPaymentStatus() trên checkoutDao với các đối số
          // của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / confirmVietQrTransfer()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : updateFinalPaymentStatus
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.updateFinalPaymentStatus(
              // [M5 3 - GIẢI THÍCH CODE] Gọi getDbValue() trên COMPLETED với các đối số của dòng
              //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
              connection, reference, "Bank Transfer", PaymentStatus.COMPLETED.getDbValue());
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật folio Paid, phòng Checked-Out, check_out_actual và
          //   villa Vacant/Dirty, cùng nhật ký. Hàm dùng transaction bên gọi; chỉ commit thành công
          //   mới chốt toàn bộ nhóm cập nhật này. Các đối số trong lời gọi bên dưới phải khớp thứ
          //   tự tham số của hàm.
          complete(connection, roomBookingId, payment.getFolioId(), accountId);
          // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau
          //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
          AuditLog log = new AuditLog();
          // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào mã tài khoản của đối tượng
          //   log qua setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter chưa
          //   tự lưu SQL hay chuyển trang.
          log.setAccountId(accountId);
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "UPDATE" vào loại thao tác trong nhật ký
          //   của đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter;
          //   setter chưa tự lưu SQL hay chuyển trang.
          log.setAction("UPDATE");
          // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "payment" vào đối tượng dữ liệu chịu tác
          //   động của đối tượng log qua setEntityAffected. Giá trị này được các bước sau đọc lại
          //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
          log.setEntityAffected("payment");
          // [M5 3 - GIẢI THÍCH CODE] Gán LocalDateTime.now() vào thời điểm ghi nhật ký của đối
          //   tượng log qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter
          //   chưa tự lưu SQL hay chuyển trang.
          log.setTimestamp(LocalDateTime.now());
          // [M5 3 - GIẢI THÍCH CODE] Gán "UC22 verified VietQR; payment=" + reference + "; bank=" +
          //   bankReference vào chi tiết thao tác của đối tượng log qua setDetails. Giá trị này
          //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          log.setDetails("UC22 verified VietQR; payment=" + reference + "; bank=" + bankReference);
          // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết
          //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
          auditLogDao.insert(connection, log);
          // [M5 3 - GIẢI THÍCH CODE] Gọi getBookingId() trên invoice với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          bookingId[0] = invoice.getBookingId();
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc nhánh với kết quả null. Hàm gọi phải dựa vào hợp
          //   đồng của thao tác để xử lý trường hợp chưa có dữ liệu hoặc hàm transaction không trả
          //   đối tượng.
          return null;
        // [M5 3 - GIẢI THÍCH CODE] Đóng callback và lời gọi bao quanh. Dấu chấm phẩy kết thúc câu
        //   lệnh.
        });
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm notifyGuest bằng các đối số đang truyền. Xem chữ ký cùng tên
    //   và phần truy vết hiện có để nối kết quả với bên gọi.
    notifyGuest(bookingId[0], accountId);
    // [M5 3 - GIẢI THÍCH CODE] Em trả true cho tầng gọi để báo kết quả kiểm tra hoặc thao tác theo
    //   nhánh hiện tại.
    return true;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm confirmVietQrTransfer. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm handleVnpaySandboxReturn dùng để Kiểm tra kết quả và phiên thao
  //   tác khi trình duyệt quay về từ Sandbox. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
  //   bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  /**
   * UC22 — Xác minh kết quả khi trình duyệt quay về từ Sandbox.
   *
   * @param params các tham số nhận từ cổng thanh toán
   * @param accountId mã tài khoản thực hiện thao tác
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : isSandboxEndpoint()
  // TÌM HÀM   : verify(Map<String, String> parameters)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // TÌM HÀM   : handleSandboxReturn(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public FolioSummaryResponse handleVnpaySandboxReturn(Map<String, String> params, int accountId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Demo Sandbox: browser về với GH reference của lần thu cuối.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không nói mọi return production đều checkout.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm Sandbox, chữ ký, tham chiếu và phiên sở hữu; xử lý notification
    // theo đường được cho phép rồi đọc lại hóa đơn.
    // DỮ LIỆU RA / MÀN HÌNH: DTO về VnpayReturnServlet.handleSandboxReturn: Paid -> Summary; chưa
    // Paid -> invoice và thông báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — handleVnpaySandboxReturn(Map<String, String> params,int accountId)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : handleVnpayNotification
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: handleVnpayNotification(Map<String, String> params)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : generateConsolidatedInvoice
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: generateConsolidatedInvoice(int roomBookingId,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện giá trị sandboxEndpoint đọc từ
    // VnpayGateway bằng isSandboxEndpoint(). Nếu đúng, dừng nhánh bằng IllegalStateException với
    // thông báo "Browser confirmation is available only in VNPay Sandbox.". Nếu sai, bỏ qua nhánh
    // này và tiếp tục theo code bên dưới.
    //
    // --------------------------------------------------------------------------
    if (!VnpayGateway.isSandboxEndpoint())
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Browser
      //   confirmation is available only in VNPay Sandbox.". Tầng gọi bắt ngoại lệ để trả lỗi; các
      //   câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalStateException("Browser confirmation is available only in VNPay Sandbox.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện VnpayGateway.verify(params). Nếu đúng,
    //   dừng nhánh bằng IllegalArgumentException với thông báo "Chữ ký kết quả VNPay không hợp
    //   lệ.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (!VnpayGateway.verify(params))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Chữ ký kết
      //   quả VNPay không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      //   nhánh này không chạy.
      throw new IllegalArgumentException("Chữ ký kết quả VNPay không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến reference kiểu java.util.regex.Matcher rồi nhận giá
    //   trị từ biểu thức bên phải. Biến giữ mã tham chiếu của lần giao dịch.
    java.util.regex.Matcher reference = java.util.regex.Pattern
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng compile() trên kết quả phần biểu
        //   thức phía trước.
        .compile("GH(\\d+)R(\\d+)X[a-f0-9]{32}")
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng matcher() trên kết quả phần biểu
        //   thức phía trước.
        .matcher(params.getOrDefault("vnp_TxnRef", ""));
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện mã tham chiếu cần đối chiếu
    //   (reference) khớp mẫu định dạng được ghi trong matches. Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Mã giao dịch VNPay không hợp lệ.". Nếu sai, bỏ qua
    //   nhánh này và tiếp tục theo code bên dưới.
    if (!reference.matches()) throw new IllegalArgumentException("Mã giao dịch VNPay không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số nguyên chuyển từ reference.group(1) khác mã tài khoản
    //   (accountId). Nếu đúng, dừng nhánh bằng SecurityException với thông báo "Giao dịch không
    //   thuộc phiên lễ tân hiện tại.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Ở đường trình duyệt quay về
    //   Sandbox, mã tài khoản nằm trong tham chiếu phải trùng tài khoản session. Không khớp gây
    //   SecurityException để ngăn phiên khác xác nhận giao dịch này. Mở tiếp
    //   VnpayReturnServlet.handleSandboxReturn để xem nơi lấy accountId và xử lý kết quả. Trường
    //   hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử
    //   lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị
    //   chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Tham
    //   chiếu thuộc tài khoản lễ tân khác với session hiện tại thì bị từ chối.
    if (Integer.parseInt(reference.group(1)) != accountId)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SecurityException với thông báo "Giao dịch không
      //   thuộc phiên lễ tân hiện tại.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      //   trong nhánh này không chạy.
      throw new SecurityException("Giao dịch không thuộc phiên lễ tân hiện tại.");
    // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
    //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int gây
    //   NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
    int roomId = Integer.parseInt(reference.group(2));
    // [M5 3 - GIẢI THÍCH CODE] Nhận mã phòng và tài khoản để đọc lại hóa đơn qua
    //   CheckoutServiceImpl. Kết quả DTO gồm phí, tiền đã ghi nhận, Balance Due và cờ điều kiện
    //   checkout; Servlet gắn kết quả vào request tên invoice. Các đối số trong lời gọi bên dưới
    //   phải khớp thứ tự tham số của hàm.
    generateConsolidatedInvoice(roomId, accountId);
    // [M5 3 - GIẢI THÍCH CODE] Em gọi handleVnpayNotification. Kiểm tra kết quả có chữ ký và đối
    //   chiếu giao dịch trước khi cập nhật thanh toán. BR-02, BR-07: reuse the amount checks,
    //   locks, idempotency and atomic settlement used by IPN. Dùng chung xử lý IPN để nhánh Sandbox
    //   cũng phải kiểm tra số tiền, trạng thái và giao dịch trùng.
    String result = handleVnpayNotification(params);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện result bằng giá trị cố định "00" và
    //   không thỏa điều kiện result bằng giá trị cố định "02". Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Không thể xác minh giao dịch VNPay. Mã kiểm tra: ".
    //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (!"00".equals(result) && !"02".equals(result))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Không thể
      //   xác minh giao dịch VNPay. Mã kiểm tra: ". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
      //   sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Không thể xác minh giao dịch VNPay. Mã kiểm tra: " + result);
    // --------------------------------------------------------------------------
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong GenerateInvoiceServlet.java →
    // doGet() để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Nhận mã phòng và tài khoản để đọc lại hóa đơn qua
    // CheckoutServiceImpl. Kết quả DTO gồm phí, tiền đã ghi nhận, Balance Due và cờ điều kiện
    // checkout; Servlet gắn kết quả vào request tên invoice. Các đối số trong lời gọi bên dưới
    // phải khớp thứ tự tham số của hàm.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpaySandboxReturn()
    // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return generateConsolidatedInvoice(roomId, accountId);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm handleVnpaySandboxReturn. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm xử lý kết quả VNPay: kiểm chữ ký, tham chiếu, đúng phòng, số tiền
  //   và trạng thái giao dịch. Hai mã phản hồi đều 00 mới là kết quả thành công; hệ thống vẫn kiểm
  //   điều kiện quyết toán trước khi complete. Kết quả cần xử lý thêm có thể chuyển Pending
  //   Reconciliation.
  /**
   * UC22 — Xác minh callback và cập nhật kết quả giao dịch VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22 EF22-1: Validate signed gateway response, merchant, reference, and amount.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: IPN và Sandbox return dùng chung đoạn xử lý. Lần theo thứ tự xác minh chữ ký, đối chiếu
   * reference và số tiền, rồi cập nhật attempt.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ xử lý kết quả VNPay. Em kiểm chữ ký trước, sai chữ ký trả mã 97. Tham chiếu không
   * đúng hoặc không tìm thấy giao dịch trả 01. Số tiền phải đổi từ đơn vị VNPay về tiền hệ thống và
   * khớp tiền đã lưu, sai thì rollback và trả 04. Giao dịch đã xử lý trả 02. Khi kết quả thành
   * công, em kiểm tra lại readiness: đủ điều kiện thì Completed và complete; dữ liệu đã đổi thì
   * Pending_Reconciliation. Trường hợp thất bại cập nhật trạng thái theo mã phản hồi, rồi commit và
   * phản hồi cho VNPay.
   *
   * @param params các tham số nhận từ cổng thanh toán
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: handleVnpayNotification(Map<String, String> params)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : verify(Map<String, String> parameters)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
  // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
  // TÌM HÀM   : updateGatewayPayment(Connection conn,String reference,String status)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // TÌM HÀM   : audit(Connection connection,int actor,String action,String entity,int id)
  // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
  // TÌM HÀM   : findById(Connection conn,int roomBookingId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayNotificationServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public String handleVnpayNotification(Map<String, String> params) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Xử lý thông báo thanh toán được xác thực.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không xử lý callback lặp như giao dịch mới. Đã nhận nhưng không thể checkout phải
    // tra soát.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm chữ ký/reference; lock và tìm đúng room/amount/attempt đang chờ.
    // Chỉ responseCode=00 cùng transactionStatus=00 và settlement còn hợp lệ mới Completed và
    // complete. Nhánh khác Failed/Pending Reconciliation theo code.
    // DỮ LIỆU RA / MÀN HÌNH: Audit/commit rồi mới thử email theo điều kiện; trả mã phản hồi cho
    // IPN. Web cần đọc lại invoice/Summary để thấy kết quả, không có Model tự đẩy vào tab đang mở.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — handleVnpayNotification(Map<String, String> params)
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findFinalPayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findFinalPayment(Connection conn,String reference,String paymentMethod)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: validateSettlement(Connection connection,PaymentRequest request,int
    // roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: complete(Connection connection,int roomBookingId,int folioId,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện VnpayGateway.verify(params). Nếu đúng,
    // trả giá trị cố định "97" rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo code
    // bên dưới.
    //
    // --------------------------------------------------------------------------
    if (!VnpayGateway.verify(params)) return "97";

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến gatewayReference kiểu String rồi nhận giá trị từ biểu
    //   thức bên phải. Biến giữ mã tham chiếu dùng nối callback với lần thanh toán đã lưu.
    String gatewayReference = params.get("vnp_TxnRef");
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến referenceMatcher kiểu java.util.regex.Matcher để giữ
    //   giá trị referenceMatcher. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng
    //   dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm
    //   sau khi lời gọi trả về.
    java.util.regex.Matcher referenceMatcher =
        // [M5 3 - GIẢI THÍCH CODE] Gọi compile() trên Pattern với các đối số của dòng này; kết quả
        //   hoặc tác động được dùng theo câu lệnh bao quanh.
        java.util.regex.Pattern.compile("GH(\\d+)R(\\d+)X[a-f0-9]{32}")
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng matcher() trên kết quả phần
            //   biểu thức phía trước.
            .matcher(gatewayReference == null ? "" : gatewayReference);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện referenceMatcher khớp mẫu định dạng
    //   được ghi trong matches. Nếu đúng, trả giá trị cố định "01" rồi kết thúc hàm. Nếu sai, bỏ
    //   qua nhánh này và tiếp tục theo code bên dưới.
    if (!referenceMatcher.matches()) return "01";

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến actor kiểu int rồi nhận giá trị từ biểu thức bên phải.
    //   Biến giữ mã tài khoản thực hiện thao tác.
    int actor = Integer.parseInt(referenceMatcher.group(1)),
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật roomId bằng giá trị hoặc biểu thức bên phải để dùng ở
        //   bước sau.
        roomId = Integer.parseInt(referenceMatcher.group(2)),
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật notifyBooking bằng giá trị hoặc biểu thức bên phải để
        //   dùng ở bước sau.
        notifyBooking = 0;
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Mở tài nguyên cho bước hiện tại.
    //   Java tự đóng tài nguyên khi rời khối try.
    try (Connection connection = connections.open()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mức cô lập transaction theo hằng được truyền vào. SERIALIZABLE
      //   dùng cho thao tác cần kiểm soát đồng thời chặt; REPEATABLE_READ dùng cho bước đọc báo
      //   cáo. Cấu hình áp dụng cho Connection hiện tại trước khi chạy nhóm DAO.
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      // [M5 3 - GIẢI THÍCH CODE] Tắt chế độ tự commit trên kết nối. Các INSERT/UPDATE tiếp theo
      //   trên Connection này chờ commit chung; nếu có lỗi, rollback có thể hủy toàn bộ phần chưa
      //   commit.
      connection.setAutoCommit(false);
      // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm handleVnpayNotification. Nếu một lệnh trong
      //   nhóm ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía
      //   dưới; thành công thì đi tiếp sau try/catch.
      try {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] DAO đọc kèm khóa booking, room_booking và folio trong Connection
        // đang dùng. Khóa phối hợp các yêu cầu cùng phòng để bước kiểm tra và ghi của transaction
        // không chạy chồng tùy tiện. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số
        // của hàm.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpayNotification()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : lockRoom
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutDao.lockRoom(connection, roomId);
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến paymentData kiểu PaymentRequest rồi nhận giá trị
        // từ biểu thức bên phải. Biến giữ giá trị paymentData. Tìm giao dịch đã ghi khi chuyển
        // khách đi thanh toán và khóa để tránh hai callback xử lý cùng lúc.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpayNotification()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : findGatewayPayment
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        PaymentRequest paymentData = checkoutDao.findGatewayPayment(connection, gatewayReference);
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra paymentData chưa có dữ liệu (null) hoặc mã của từng
        //   phòng đặt đọc từ paymentData bằng getRoomBookingId() khác mã phòng đang xử lý (roomId).
        //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (paymentData == null || paymentData.getRoomBookingId() != roomId) {
          // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
          //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là
          //   hoàn tất.
          connection.rollback();
          // [M5 3 - GIẢI THÍCH CODE] Em trả mã "01" của nhánh xử lý kết quả cổng thanh toán.
          //   Servlet chuyển mã này vào phản hồi hoặc dùng để quyết định thông báo.
          return "01";
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }

        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. received mang số tiền
        //   hoặc cờ đã nhận theo kiểu dữ liệu của nhánh đang xử lý. Vị trí từng đối số phải khớp
        //   thứ tự tham số trong chữ ký hàm.
        BigDecimal received;
        // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm handleVnpayNotification. Nếu một lệnh
        //   trong nhóm ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù
        //   hợp phía dưới; thành công thì đi tiếp sau try/catch.
        try {
          // [M5 3 - GIẢI THÍCH CODE] Chuyển số tiền từ chuỗi sang BigDecimal để tính bằng số thập
          //   phân. Bước này mới kiểm được cách biểu diễn số; Service còn kiểm dấu, tối đa 2 chữ số
          //   thập phân và so tiền với Balance Due trước khi quyết toán.
          received = new BigDecimal(params.get("vnp_Amount")).movePointLeft(2);
        // [M5 2 - LUỒNG PHỤ]
        //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (RuntimeException e).
        //   Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn
        //   hình.
        } catch (RuntimeException e) {
          // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
          //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là
          //   hoàn tất.
          connection.rollback();
          // [M5 3 - GIẢI THÍCH CODE] Em trả mã "04" của nhánh xử lý kết quả cổng thanh toán.
          //   Servlet chuyển mã này vào phản hồi hoặc dùng để quyết định thông báo.
          return "04";
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra kết quả hoặc số tiền thực nhận theo nhánh đang xử lý
        //   (received) khác số tiền đọc từ paymentData bằng getAmount().  Nếu sai, bỏ qua nhánh này
        //   và tiếp tục theo code bên dưới.
        // [M5 2 - LUỒNG PHỤ]
        //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Tiền VNPay đã được đổi về
        //   đơn vị tiền hệ thống bằng movePointLeft(2), rồi so với tiền đã lưu của lần thu. Sai
        //   tiền thì rollback và trả mã 04. Mở tiếp VnpayNotificationServlet.doGet để chỉ JSON phản
        //   hồi IPN; dữ liệu lần thu đọc từ CheckoutDaoImpl.findGatewayPayment. Trường hợp hợp lệ:
        //   Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau
        //   đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn;
        //   xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: VNPay gửi
        //   tiền không khớp lần thu đã lưu thì rollback và phản hồi mã 04.
        if (received.compareTo(paymentData.getAmount()) != 0) {
          // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
          //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là
          //   hoàn tất.
          connection.rollback();
          // [M5 3 - GIẢI THÍCH CODE] Em trả mã "04" của nhánh xử lý kết quả cổng thanh toán.
          //   Servlet chuyển mã này vào phản hồi hoặc dùng để quyết định thông báo.
          return "04";
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện
        //   java.util.Set.of(PaymentStatus.PENDING,
        //   PaymentStatus.PENDING_RECONCILIATION).contains(PaymentStatus.fromDbValue(paymentData.getPaymentStatus())).
        //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (!java.util.Set.of(PaymentStatus.PENDING, PaymentStatus.PENDING_RECONCILIATION)
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng contains() trên kết quả phần
            //   biểu thức phía trước.
            .contains(PaymentStatus.fromDbValue(paymentData.getPaymentStatus()))) {
          // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
          //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là
          //   hoàn tất.
          connection.rollback();
          // [M5 3 - GIẢI THÍCH CODE] Em trả mã "02" của nhánh xử lý kết quả cổng thanh toán.
          //   Servlet chuyển mã này vào phản hồi hoặc dùng để quyết định thông báo.
          return "02";
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến success kiểu boolean để giữ giá trị success. Dấu =
        //   bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm
        //   phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả về.
        boolean success =
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            "00".equals(params.get("vnp_ResponseCode"))

                // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải
                //   cùng đúng; nếu một vế sai thì nhóm AND không đạt.
                && "00".equals(params.get("vnp_TransactionStatus"));
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện success.  Nếu sai, bỏ qua nhánh
        //   này và tiếp tục theo code bên dưới.
        if (!success)
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateGatewayPayment() trên checkoutDao với các đối số của
          // dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpayNotification()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : updateGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.updateGatewayPayment(
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. connection mang
              //   kết nối dùng chung với transaction hiện tại. Vị trí từng đối số phải khớp thứ tự
              //   tham số trong chữ ký hàm.
              connection,
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. gatewayReference
              //   mang mã tham chiếu dùng nối callback với lần thanh toán đã lưu. Vị trí từng đối
              //   số phải khớp thứ tự tham số trong chữ ký hàm.
              gatewayReference,
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "00".equals(params.get("vnp_ResponseCode"))
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu
                  //   thức ba ngôi phía trước đúng.
                  ? PaymentStatus.PENDING_RECONCILIATION.getDbValue()
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của
                  //   biểu thức ba ngôi phía trước không đúng.
                  : PaymentStatus.FAILED.getDbValue());
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. Chạy nhánh này nếu
        //   điều kiện ngay trước đó không thỏa.
        else {
          // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản đang thực hiện thao tác (actor) vào mã tài
          //   khoản của đối tượng paymentData qua setAccountId. Giá trị này được các bước sau đọc
          //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          paymentData.setAccountId(actor);
          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến ready kiểu boolean rồi nhận giá trị từ biểu thức
          //   bên phải. Biến giữ cờ xác định hồ sơ đủ điều kiện để hoàn tất bước trả phòng. BR-02:
          //   Cổng báo đã thu tiền nhưng hóa đơn vẫn có thể mất điều kiện checkout. Khi đó giữ giao
          //   dịch để đối soát.
          boolean ready = true;
          // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm handleVnpayNotification. Nếu một lệnh
          //   trong nhóm ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù
          //   hợp phía dưới; thành công thì đi tiếp sau try/catch.
          try {
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra dấu của validateSettlement(connection, paymentData,
            //   roomId).getBalanceDue() (-1 âm, 0 bằng 0, 1 dương) không vượt quá 0.  Nếu sai, bỏ
            //   qua nhánh này và tiếp tục theo code bên dưới.
            if (validateSettlement(connection, paymentData, roomId).getBalanceDue().signum() <= 0)
              // [M5 3 - GIẢI THÍCH CODE] Cập nhật ready bằng giá trị hoặc biểu thức bên phải để
              //   dùng ở bước sau.
              ready = false;
          // [M5 2 - LUỒNG PHỤ]
          //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch
          //   (IllegalArgumentException | IllegalStateException e). Các lệnh trong khối này quyết
          //   định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
          } catch (IllegalArgumentException | IllegalStateException e) {
            // [M5 3 - GIẢI THÍCH CODE] Cập nhật ready bằng giá trị hoặc biểu thức bên phải để dùng
            //   ở bước sau.
            ready = false;
          // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo
          //   phạm vi bên ngoài khối vừa kết thúc.
          }
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Gọi updateGatewayPayment() trên checkoutDao với các đối số của
          // dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpayNotification()
          // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM    : updateGatewayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutDao.updateGatewayPayment(
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. connection mang
              //   kết nối dùng chung với transaction hiện tại. Vị trí từng đối số phải khớp thứ tự
              //   tham số trong chữ ký hàm.
              connection,
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. gatewayReference
              //   mang mã tham chiếu dùng nối callback với lần thanh toán đã lưu. Vị trí từng đối
              //   số phải khớp thứ tự tham số trong chữ ký hàm.
              gatewayReference,
              // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. ready mang cờ xác
              //   định hồ sơ đủ điều kiện để hoàn tất bước trả phòng. Vị trí từng đối số phải khớp
              //   thứ tự tham số trong chữ ký hàm.
              ready
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu
                  //   thức ba ngôi phía trước đúng.
                  ? PaymentStatus.COMPLETED.getDbValue()
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của
                  //   biểu thức ba ngôi phía trước không đúng.
                  : PaymentStatus.PENDING_RECONCILIATION.getDbValue());
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ready.  Nếu sai, bỏ qua nhánh này và tiếp tục theo
          //   code bên dưới.
          if (ready) {
            // [M5 3 - GIẢI THÍCH CODE] Cập nhật folio Paid, phòng Checked-Out, check_out_actual và
            //   villa Vacant/Dirty, cùng nhật ký. Hàm dùng transaction bên gọi; chỉ commit thành
            //   công mới chốt toàn bộ nhóm cập nhật này. Các đối số trong lời gọi bên dưới phải
            //   khớp thứ tự tham số của hàm.
            complete(connection, roomId, paymentData.getFolioId(), actor);
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Cập nhật notifyBooking bằng giá trị hoặc biểu thức bên phải
            // để dùng ở bước sau.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : CheckoutServiceImpl.java / handleVnpayNotification()
            // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
            // TÌM HÀM    : findById
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            notifyBooking = roomDao.findById(connection, roomId).getBookingId();
          // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo
          //   phạm vi bên ngoài khối vừa kết thúc.
          }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Gọi getFolioId() trên paymentData với các đối số của dòng này;
        //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        audit(connection, actor, "UPDATE", "payment", paymentData.getFolioId());
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        connection.commit();
      // [M5 2 - LUỒNG PHỤ]
      //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (SQLException |
      //   RuntimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
      //   thông báo ra màn hình.
      } catch (SQLException | RuntimeException e) {
        // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
        //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là hoàn
        //   tất.
        connection.rollback();
        // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw e;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra notifyBooking lớn hơn 0.  Nếu sai, bỏ qua nhánh này và tiếp
    //   tục theo code bên dưới.
    if (notifyBooking > 0) notifyGuest(notifyBooking, actor);
    // [M5 3 - GIẢI THÍCH CODE] Em trả mã "00" của nhánh xử lý kết quả cổng thanh toán. Servlet
    //   chuyển mã này vào phản hồi hoặc dùng để quyết định thông báo.
    return "00";
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm handleVnpayNotification. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm audit với phạm vi truy cập và kiểu
  //   trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của
  //   khối code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Thực hiện bước audit của CheckoutServiceImpl.
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param actor mã tài khoản thực hiện thao tác
   * @param action dữ liệu action dùng trong bước xử lý này
   * @param entity dữ liệu entity dùng trong bước xử lý này
   * @param id mã bản ghi được xử lý
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: audit(Connection connection,int actor,String action,String entity,int id)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void audit(Connection connection, int actor, String action, String entity, int id)
      throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau điền
    //   dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    AuditLog log = new AuditLog();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản đang thực hiện thao tác (actor) vào mã tài khoản
    //   của đối tượng log qua setAccountId. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    log.setAccountId(actor);
    // [M5 3 - GIẢI THÍCH CODE] Gán loại thao tác trong nhật ký (action) vào loại thao tác trong
    //   nhật ký của đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    log.setAction(action);
    // [M5 3 - GIẢI THÍCH CODE] Gán entity vào đối tượng dữ liệu chịu tác động của đối tượng log qua
    //   setEntityAffected. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setEntityAffected(entity);
    // [M5 3 - GIẢI THÍCH CODE] Gán LocalDateTime.now() vào thời điểm ghi nhật ký của đối tượng log
    //   qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setTimestamp(LocalDateTime.now());
    // [M5 3 - GIẢI THÍCH CODE] Gán "Module 5; record=" + id vào chi tiết thao tác của đối tượng log
    //   qua setDetails. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setDetails("Module 5; record=" + id);
    // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    auditLogDao.insert(connection, log);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm audit. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm notifyGuest với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước notifyGuest của CheckoutServiceImpl.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param actorId dữ liệu actorId dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // HÀM HIỆN TẠI: notifyGuest(int bookingId,int actorId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  // TÌM HÀM   : findCheckoutTime(Connection conn,int bookingId)
  // TÌM HÀM   : findGuestEmail(Connection conn,int bookingId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void notifyGuest(int bookingId, int actorId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Bổ trợ sau checkout trong nhánh có lời gọi này.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Zero-balance hiện không gọi helper; không nói mọi checkout luôn gửi email.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm public base URL, cấu hình mail, booking đã trả hết phòng và email
    // Guest; tạo nội dung/link, gọi EmailUtil.
    // DỮ LIỆU RA / MÀN HÌNH: Tác động gửi mail ngoài DB diễn ra sau commit ở nhánh gọi; lỗi mail
    // log, không rollback checkout đã commit.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java — notifyGuest(int bookingId,int actorId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến base kiểu String rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ giá trị base.
    //
    // --------------------------------------------------------------------------
    String base = System.getenv("GH_PUBLIC_BASE_URL");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra base chưa có dữ liệu (null) hoặc base rỗng hoặc chỉ có
    //   khoảng trắng hoặc System.getenv("SMTP_USERNAME") chưa có dữ liệu (null).  Nếu sai, bỏ qua
    //   nhánh này và tiếp tục theo code bên dưới.
    if (base == null || base.isBlank() || System.getenv("SMTP_USERNAME") == null) return;
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Mở tài nguyên cho bước hiện tại.
    //   Java tự đóng tài nguyên khi rời khối try.
    try (Connection connection = connections.open()) {
      // [M5 3 - GIẢI THÍCH CODE] Tắt chế độ tự commit trên kết nối. Các INSERT/UPDATE tiếp theo
      //   trên Connection này chờ commit chung; nếu có lỗi, rollback có thể hủy toàn bộ phần chưa
      //   commit.
      connection.setAutoCommit(false);

      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
      //   khớp thứ tự tham số trong chữ ký hàm.
      String email;
      // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm notifyGuest. Nếu một lệnh trong nhóm ném
      //   ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới;
      //   thành công thì đi tiếp sau try/catch.
      try {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép.
        // Không đạt điều kiện thì luồng dừng bằng lỗi quyền.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / notifyGuest()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : requireRole
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutDao.requireRole(connection, actorId, "Receptionist");
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra checkoutDao.findCheckoutTime(connection, bookingId)
        // chưa có dữ liệu (null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / notifyGuest()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : findCheckoutTime
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        if (checkoutDao.findCheckoutTime(connection, bookingId) == null) {
          // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
          //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là
          //   hoàn tất.
          connection.rollback();
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
          //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
          return;
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật email bằng giá trị hoặc biểu thức bên phải để dùng ở
        // bước sau.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : CheckoutServiceImpl.java / notifyGuest()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : findGuestEmail
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        email = checkoutDao.findGuestEmail(connection, bookingId);
        // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau
        //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
        AuditLog log = new AuditLog();
        // [M5 3 - GIẢI THÍCH CODE] Gán actorId vào mã tài khoản của đối tượng log qua setAccountId.
        //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
        //   trang.
        log.setAccountId(actorId);
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "READ" vào loại thao tác trong nhật ký của
        //   đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter; setter
        //   chưa tự lưu SQL hay chuyển trang.
        log.setAction("READ");
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "guest_profile" vào đối tượng dữ liệu chịu
        //   tác động của đối tượng log qua setEntityAffected. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        log.setEntityAffected("guest_profile");
        // [M5 3 - GIẢI THÍCH CODE] Gán LocalDateTime.now() vào thời điểm ghi nhật ký của đối tượng
        //   log qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
        //   lưu SQL hay chuyển trang.
        log.setTimestamp(LocalDateTime.now());
        // [M5 3 - GIẢI THÍCH CODE] Gán "UC22 checkout notification; booking=" + bookingId vào chi
        //   tiết thao tác của đối tượng log qua setDetails. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        log.setDetails("UC22 checkout notification; booking=" + bookingId);
        // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        auditLogDao.insert(connection, log);
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        connection.commit();
      // [M5 2 - LUỒNG PHỤ]
      //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (SQLException |
      //   RuntimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
      //   thông báo ra màn hình.
      } catch (SQLException | RuntimeException e) {
        // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
        //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là hoàn
        //   tất.
        connection.rollback();
        // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw e;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra email đã có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh
      //   này và tiếp tục theo code bên dưới.
      if (email != null) EmailUtil.sendCheckoutEmail(email, bookingId, base);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi getLogger() trên Logger với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh.
      java.util.logging.Logger.getLogger(getClass().getName())
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng warning() trên kết quả phần
          //   biểu thức phía trước.
          .warning("Checkout email could not be delivered.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm notifyGuest. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
