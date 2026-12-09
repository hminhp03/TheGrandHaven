/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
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
 * FILE       : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
 * VAI TRÒ    : ServiceImpl xử lý nghiệp vụ, kiểm tra điều kiện và điều phối DAO.
 * BẮT ĐẦU    : Ctrl+F tìm submitReview.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.service.impl để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.service.impl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.AuditLogDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.AuditLogDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.CheckoutDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.CheckoutDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.ReviewDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.ReviewDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.AuditLogDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.AuditLogDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.CheckoutDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.CheckoutDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.ReviewDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.ReviewDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.ReviewRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dto.request.ReviewRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.ReviewResponse để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.ReviewResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.AuditLog để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.AuditLog;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Review để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Review;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.ReviewService để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.service.ReviewService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.DbContext để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.util.DbContext;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.JdbcConnectionProvider để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.util.JdbcConnectionProvider;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.Connection để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.sql.Connection;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.SQLException để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDateTime để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.time.LocalDateTime;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.ZoneId để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.ZoneId;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReviewServiceImpl. extends hoặc implements, nếu có, xác
//   định lớp cha và hợp đồng của thành phần.
/**
 * ReviewServiceImpl kiểm tra nghiệp vụ và điều phối truy cập dữ liệu.
 *
 * <p>Layer: Service
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: BR-03
 *
 * @author Module 5 Team
 */
public class ReviewServiceImpl implements ReviewService {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC23: Luồng ghi bắt đầu ở submitReview rồi validateContent. Sau khi kiểm
  //   tra dữ liệu form, Service đối chiếu khách sở hữu booking, mốc trả hết phòng, hạn 30 ngày và
  //   đánh giá trùng. Chỉ insert rồi commit để nối với redirect của Servlet. Luồng đọc sau redirect
  //   dùng getReviewByBookingId để trả sao và nhận xét cho JSP.
  private final AuditLogDao auditLogDao;

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm audit với phạm vi truy cập và kiểu
  //   trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của
  //   khối code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Thực hiện bước audit của ReviewServiceImpl.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param action dữ liệu action dùng trong bước xử lý này
   * @param entity dữ liệu entity dùng trong bước xử lý này
   * @param id mã bản ghi được xử lý
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: audit(Connection conn,int accountId,String action,String entity,int id)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void audit(Connection conn, int accountId, String action, String entity, int id)
      throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau điền
    //   dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    AuditLog log = new AuditLog();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào mã tài khoản của đối tượng log qua
    //   setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    log.setAccountId(accountId);
    // [M5 3 - GIẢI THÍCH CODE] Gán loại thao tác trong nhật ký (action) vào loại thao tác trong
    //   nhật ký của đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    log.setAction(action);
    // [M5 3 - GIẢI THÍCH CODE] Gán entity vào đối tượng dữ liệu chịu tác động của đối tượng log qua
    //   setEntityAffected. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setEntityAffected(entity);
    // [M5 3 - GIẢI THÍCH CODE] Gán java.time.LocalDateTime.now() vào thời điểm ghi nhật ký của đối
    //   tượng log qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter chưa
    //   tự lưu SQL hay chuyển trang.
    log.setTimestamp(java.time.LocalDateTime.now());
    // [M5 3 - GIẢI THÍCH CODE] Gán "Module 5; record=" + id vào chi tiết thao tác của đối tượng log
    //   qua setDetails. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setDetails("Module 5; record=" + id);
    // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    auditLogDao.insert(conn, log);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm audit. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final ReviewDao reviewDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final CheckoutDao checkoutDao;
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final JdbcConnectionProvider connections;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ReviewServiceImpl. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ReviewServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: ReviewServiceImpl()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ReviewServiceImpl() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm ReviewDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new ReviewDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm CheckoutDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new CheckoutDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm AuditLogDaoImpl bằng các đối số đang truyền. Xem chữ ký
        //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
        new AuditLogDaoImpl(),
        // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
        //   ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
        DbContext::getConnection);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo constructor để tạo ReviewServiceImpl.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của khối code: Hoàn thiện chữ
  //   ký hàm hoặc cấu hình annotation; dòng này đi cùng phần khai báo phía trên.
  /**
   * Khởi tạo ReviewServiceImpl với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param reviews dữ liệu reviews dùng trong bước xử lý này
   * @param access dữ liệu access dùng trong bước xử lý này
   * @param audit dữ liệu audit dùng trong bước xử lý này
   * @param provider dữ liệu provider dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: ReviewServiceImpl(ReviewDao reviews,CheckoutDao access,AuditLogDao audit,JdbcConnectionProvider provider)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ReviewServiceImpl(
      ReviewDao reviews, CheckoutDao access, AuditLogDao audit, JdbcConnectionProvider provider) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật reviewDao bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    reviewDao = reviews;
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật checkoutDao bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    checkoutDao = access;
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật auditLogDao bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    auditLogDao = audit;
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật connections bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    connections = provider;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm kiểm số sao từ 1 đến 5, nhận xét sau strip dài từ 10 đến 5000 ký
  //   tự và từ ngữ bị chặn. Chưa có thao tác INSERT tại đây; dữ liệu sai bị ném
  //   IllegalArgumentException để Servlet hiện thông báo.
  /**
   * UC23 — Kiểm tra số sao, độ dài nhận xét và nội dung bị chặn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Content validation is enforced on the server, not only the HTML form.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Validate content.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Kiểm tra khoảng điểm, giới hạn độ dài sau khi làm sạch khoảng trắng và nội dung bị chặn
   * trước khi ghi review.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ kiểm tra đánh giá. Em kiểm tra số sao 1 đến 5 và nội dung sau strip dài từ 10 đến
   * 5000 ký tự. Danh sách từ chặn lấy từ GH_REVIEW_BLOCKED_WORDS hoặc giá trị mặc định. Nội dung
   * được đổi về chữ thường để so khớp. Vi phạm thì ném lỗi trước khi Service tạo model và gọi
   * INSERT. Các điều kiện quyền, checkout, hạn 30 ngày và trùng booking nằm trong submitReview.
   *
   * @param stars số sao được chọn, trong khoảng 1 đến 5
   * @param text nội dung cần kiểm tra hoặc ký theo chức năng của hàm
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: validateContent(int stars,String text)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static void validateContent(int stars, String text) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Kiểm nội dung trước INSERT review.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Kiểm backend, không chỉ dựa vào input JSP.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Sao 1-5; nội dung sau strip 10-5000 ký tự; kiểm các từ bị chặn trong cấu
    // hình.
    // DỮ LIỆU RA / MÀN HÌNH: Không SQL. Hợp lệ quay submitReview; không hợp lệ throw để form báo
    // lỗi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java — validateContent(int stars,String text)
    // MỞ FILE : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: submitReview(ReviewRequest request)
    //
    // [M5 3 - GIẢI THÍCH CODE] Số sao nhỏ hơn 1 hoặc lớn hơn 5 đều không hợp lệ. Hàm ném
    // IllegalArgumentException; chỉ giá trị trong khoảng 1–5 mới được đi tiếp kiểm nhận xét.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewServiceImpl.java / validateContent()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM    : submitReview
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em kiểm tra số sao nằm trong
    // khoảng 1 đến 5, kể cả khi người dùng tự sửa request. Ví dụ 0 hoặc 6 bị từ chối trước khi
    // ghi đánh giá. SubmitReviewServlet.doPost bắt lỗi và forward review.jsp với errorMessage.
    // Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp
    // tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh
    // bị chặn; xem throw/return/rollback ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Sao 5
    // hợp lệ; sao 0 hoặc 6 bị chặn ngay.
    //
    // --------------------------------------------------------------------------
    if (stars < 1 || stars > 5) throw new IllegalArgumentException("Số sao phải từ 1 đến 5.");
    // [M5 3 - GIẢI THÍCH CODE] Nhận xét phải có dữ liệu và dài 10–5000 ký tự sau khi bỏ khoảng
    //   trắng hai đầu. Điều kiện sai sẽ ném lỗi; dữ liệu đạt mới được kiểm từ ngữ và sau đó mới
    //   lưu.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Nội dung phải tồn tại và có
    //   từ 10 đến 5000 ký tự sau khi strip bỏ khoảng trắng hai đầu. Chỉ nhập dấu cách không đủ điều
    //   kiện; nội dung quá ngắn hoặc quá dài bị báo lỗi. Mở tiếp SubmitReviewServlet.doPost để chỉ
    //   thông báo quay lại form. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh
    //   báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới
    //   đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích
    //   phản hồi. Ví dụ cụ thể: Nhận xét chỉ có khoảng trắng hoặc ngắn hơn 10 ký tự sau strip thì
    //   bị chặn.
    if (text == null || text.strip().length() < 10 || text.strip().length() > 5000)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Nội dung
      //   đánh giá phải từ 10 đến 5000 ký tự.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau
      //   throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Nội dung đánh giá phải từ 10 đến 5000 ký tự.");
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến banned kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị banned. UC23: Danh sách từ bị chặn lấy từ cấu hình. Khi cấu hình
    //   trống, service dùng danh sách mặc định.
    String banned = System.getenv("GH_REVIEW_BLOCKED_WORDS");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra banned chưa có dữ liệu (null) hoặc banned rỗng hoặc chỉ có
    //   khoảng trắng.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (banned == null || banned.isBlank()) banned = "fuck,shit,địt,đụ má";
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra banned đã có dữ liệu (khác null). Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Nội dung đánh giá có từ ngữ không phù hợp.". Nếu
    //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (banned != null) {
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến normalized kiểu String rồi nhận giá trị từ biểu thức
      //   bên phải. Biến giữ giá trị normalized. So từ bị chặn không phân biệt chữ hoa chữ thường.
      String normalized = text.toLowerCase(java.util.Locale.ROOT);
      // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến
      //   vòng lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp.
      //   Thân vòng lặp xử lý từng phần tử hoặc dòng.
      for (String word : banned.split(",")) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện word rỗng hoặc chỉ có khoảng trắng
        //   và normalized.contains(word.strip().toLowerCase(java.util.Locale.ROOT)). Nếu đúng, dừng
        //   nhánh bằng IllegalArgumentException với thông báo "Nội dung đánh giá có từ ngữ không
        //   phù hợp.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        // [M5 2 - LUỒNG PHỤ]
        //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Mỗi từ chặn được bỏ
        //   khoảng trắng và đổi chữ thường để so với nội dung đã chuẩn hóa chữ thường. Có chứa
        //   chuỗi bị chặn thì ném lỗi trước INSERT. Danh sách lấy từ GH_REVIEW_BLOCKED_WORDS hoặc
        //   cấu hình mặc định trong validateContent. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu
        //   hợp lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn:
        //   Khi điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback
        //   ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Nhận xét chứa chuỗi bị chặn bị từ
        //   chối dù đã đủ độ dài.
        if (!word.isBlank() && normalized.contains(word.strip().toLowerCase(java.util.Locale.ROOT)))
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Nội
          //   dung đánh giá có từ ngữ không phù hợp.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
          //   lệnh sau throw trong nhánh này không chạy.
          throw new IllegalArgumentException("Nội dung đánh giá có từ ngữ không phù hợp.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm validateContent. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Sau kiểm nội dung, transaction yêu cầu tài khoản Guest sở hữu booking,
  //   tất cả phòng đã checkout, còn trong 30 ngày và chưa có review. Hàm tạo Review, lưu review
  //   cùng audit rồi commit. Nếu bước nào lỗi, rollback; nhờ đó không lưu một phần đánh giá.
  /**
   * UC23 — Kiểm tra điều kiện và lưu đánh giá của kỳ nghỉ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: SubmitReviewServlet chuyển DTO vào đây. Service kiểm tra quyền và điều kiện đánh giá, rồi
   * lưu trước khi Servlet trả kết quả.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em kiểm tra ReviewRequest, tài khoản Guest và quyền với booking. Tiếp theo em kiểm tra điều
   * kiện checkout, nội dung và việc booking đã có đánh giá hay chưa. Khi hợp lệ, em đưa dữ liệu vào
   * model Review rồi gọi reviewDao.insert. Audit và thao tác lưu nằm trong transaction; commit
   * thành công thì Servlet mở lại trang đánh giá để đọc dữ liệu vừa ghi.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: submitReview(ReviewRequest request)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : validateContent(int stars,String text)
  // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  // TÌM HÀM   : findGuestProfile(Connection conn,int accountId,int bookingId)
  // TÌM HÀM   : findCheckoutTime(Connection conn,int bookingId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/ReviewDao.java
  // TÌM HÀM   : existsByBookingId(java.sql.Connection conn,int bookingId)
  // TÌM HÀM   : insert(java.sql.Connection conn,Review review)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public boolean submitReview(ReviewRequest request) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Guest đúng booking, đã checkout hết, trong hạn, chưa đánh giá.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Lỗi rollback. Một booking một đánh giá; AVG/COUNT được tính khi đọc báo cáo.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: validateContent; transaction; requireRole Guest; tìm guest đúng booking;
    // checkout cuối không tương lai, trong 30 ngày; kiểm trùng. Dựng Review, reviewDao.insert,
    // audit và commit.
    // DỮ LIỆU RA / MÀN HÌNH: true -> Servlet redirect GET -> getReviewByBookingId -> ReviewResponse
    // -> request -> review.jsp. Không UPDATE điểm trung bình riêng ở đây.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java — submitReview(ReviewRequest request)
    // MỞ FILE : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : validateContent
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: validateContent(int stars,String text)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findGuestProfile
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findGuestProfile(Connection conn,int accountId,int bookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM : findCheckoutTime
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findCheckoutTime(Connection conn,int bookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM : existsByBookingId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: existsByBookingId(int bookingId)
    // KHAI BÁO THẬT: existsByBookingId(java.sql.Connection conn,int bookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM : insert
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: insert(Review review)
    // KHAI BÁO THẬT: insert(java.sql.Connection conn,Review review)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong SubmitReviewServlet.java → doPost()
    // để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra request chưa có dữ liệu (null). Nếu đúng, dừng nhánh bằng
    // IllegalArgumentException với thông báo "Thiếu đánh giá.". Nếu sai, bỏ qua nhánh này và tiếp
    // tục theo code bên dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
    // GIỮ FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM    : validateContent
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : sao, độ dài và từ chặn. Quay submitReview để giải thích checkout, 30 ngày và
    // kiểm trùng
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    if (request == null) throw new IllegalArgumentException("Thiếu đánh giá.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm số sao 1–5, độ dài nhận xét 10–5000 sau strip và các từ bị
    //   chặn. Sai thì ném lỗi ngay trước khi mở bước ghi đánh giá. Các đối số trong lời gọi bên
    //   dưới phải khớp thứ tự tham số của hàm.
    validateContent(request.getStarRating(), request.getReviewText());
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Mở tài nguyên cho bước hiện tại.
    //   Java tự đóng tài nguyên khi rời khối try.
    try (Connection conn = connections.open()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mức cô lập transaction theo hằng được truyền vào. SERIALIZABLE
      //   dùng cho thao tác cần kiểm soát đồng thời chặt; REPEATABLE_READ dùng cho bước đọc báo
      //   cáo. Cấu hình áp dụng cho Connection hiện tại trước khi chạy nhóm DAO.
      conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      // [M5 3 - GIẢI THÍCH CODE] Tắt chế độ tự commit trên kết nối. Các INSERT/UPDATE tiếp theo
      //   trên Connection này chờ commit chung; nếu có lỗi, rollback có thể hủy toàn bộ phần chưa
      //   commit.
      conn.setAutoCommit(false);
      // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm submitReview. Nếu một lệnh trong nhóm ném
      //   ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới;
      //   thành công thì đi tiếp sau try/catch.
      try {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép.
        // Không đạt điều kiện thì luồng dừng bằng lỗi quyền.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : requireRole
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutDao.requireRole(conn, request.getAccountId(), "Guest");
        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến guestId kiểu int để giữ giá trị guestId. Dấu = bắt
        //   đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm phẩy
        //   mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả về.
        int guestId =
            // --------------------------------------------------------------------------
            // [M5 3 - GIẢI THÍCH CODE] Em gọi findGuestProfile. Kiểm tra quyền của tài khoản đối
            // với booking và lấy mã hồ sơ khách tương ứng.
            //
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
            // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
            // TÌM HÀM    : findGuestProfile
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // --------------------------------------------------------------------------
            checkoutDao.findGuestProfile(conn, request.getAccountId(), request.getBookingId());
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi findCheckoutTime. Đọc thời điểm checkout của booking để
        // kiểm tra điều kiện gửi đánh giá. UC23: Mốc tính hạn 30 ngày là thời điểm phòng cuối của
        // booking đã checkout. Service kiểm tra vai trò và quyền sở hữu trước. Sau đó lấy thời
        // điểm checkout để đánh giá điều kiện của booking. Cuộn tiếp xuống validateContent và
        // existsByBookingId để chỉ ràng buộc nội dung và ngăn gửi trùng.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : findCheckoutTime
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        LocalDateTime checkout = checkoutDao.findCheckoutTime(conn, request.getBookingId());

        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến now kiểu LocalDateTime rồi nhận giá trị từ biểu
        //   thức bên phải. Biến giữ thời điểm hiện tại theo múi giờ được cấu hình.
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra checkout chưa có dữ liệu (null) hoặc checkout sau now.
        //   Nếu đúng, dừng nhánh bằng IllegalStateException với thông báo "Chỉ được đánh giá sau
        //   khi đã trả hết các phòng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        // [M5 2 - LUỒNG PHỤ]
        //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Chỉ cho đánh giá sau khi
        //   booking đã có thời điểm trả hết phòng hợp lệ. Chưa có thời điểm hoặc thời điểm ở tương
        //   lai thì dừng. Mở tiếp CheckoutDaoImpl.findCheckoutTime để chứng minh điều kiện toàn bộ
        //   phòng; Servlet đưa lỗi về review.jsp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp
        //   lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi
        //   điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback
        //   ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Booking còn phòng chưa trả thì khách
        //   chưa đủ điều kiện đánh giá.
        if (checkout == null || checkout.isAfter(now))
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Chỉ được
          //   đánh giá sau khi đã trả hết các phòng.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
          //   lệnh sau throw trong nhánh này không chạy.
          throw new IllegalStateException("Chỉ được đánh giá sau khi đã trả hết các phòng.");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra now sau checkout.plusDays(30). Nếu đúng, dừng nhánh
        //   bằng IllegalStateException với thông báo "Đã quá thời hạn đánh giá 30 ngày sau trả
        //   phòng.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        // [M5 2 - LUỒNG PHỤ]
        //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Em giới hạn thời điểm gửi
        //   đến 30 ngày sau checkout. isAfter chỉ từ chối khi hiện tại vượt mốc checkout cộng 30
        //   ngày. Sai điều kiện thì chưa gọi ReviewDaoImpl.insert; khách thấy thông báo quá hạn
        //   trên form. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo lỗi của
        //   if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới đúng,
        //   yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích phản
        //   hồi. Ví dụ cụ thể: Gửi ở ngày thứ 31 sau checkout vượt hạn kiểm tra; hàm báo quá 30
        //   ngày.
        if (now.isAfter(checkout.plusDays(30)))
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Đã quá
          //   thời hạn đánh giá 30 ngày sau trả phòng.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
          //   lệnh sau throw trong nhánh này không chạy.
          throw new IllegalStateException("Đã quá thời hạn đánh giá 30 ngày sau trả phòng.");
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra reviewDao.existsByBookingId(conn,
        // request.getBookingId()). Nếu đúng, dừng nhánh bằng IllegalStateException với thông báo
        // "Đơn đặt phòng đã được đánh giá.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
        // dưới.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
        // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
        // TÌM HÀM    : existsByBookingId
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // [M5 2 - LUỒNG PHỤ]
        //
        // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Một booking đã có đánh
        // giá bị chặn gửi lại ở bước này. Kiểm tra dùng bookingId của kỳ nghỉ và nằm trong
        // transaction cùng phần lưu. Mở tiếp ReviewDaoImpl.existsByBookingId để chỉ truy vấn kiểm
        // tra; hợp lệ mới tạo Review và INSERT. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp
        // lệ, bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi
        // điều kiện if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback
        // ngay sau if để giải thích phản hồi. Ví dụ cụ thể: Booking đã có một đánh giá thì yêu
        // cầu gửi thêm bị chặn.
        //
        // --------------------------------------------------------------------------
        if (reviewDao.existsByBookingId(conn, request.getBookingId()))
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Đơn đặt
          // phòng đã được đánh giá.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
          // trong nhánh này không chạy.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
          // HÀM HIỆN TẠI: submitReview(ReviewRequest request)
          // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
          // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
          // TÌM HÀM   : validateContent(int stars,String text)
          // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
          //
          // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
          // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
          // TÌM HÀM   : findGuestProfile(Connection conn,int accountId,int bookingId)
          // TÌM HÀM   : findCheckoutTime(Connection conn,int bookingId)
          //
          // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/ReviewDao.java
          // TÌM HÀM   : existsByBookingId(java.sql.Connection conn,int bookingId)
          // TÌM HÀM   : insert(java.sql.Connection conn,Review review)
          // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
          // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh khác.
          // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
          //
          // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
          // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
          // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
          //
          // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
          //
          // --------------------------------------------------------------------------
          throw new IllegalStateException("Đơn đặt phòng đã được đánh giá.");
        // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng Review và giữ ở biến review. Các lệnh ngay sau
        //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
        Review review = new Review();
        // [M5 3 - GIẢI THÍCH CODE] Gán guestId vào mã hồ sơ khách của đối tượng review qua
        //   setGuestProfileId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        review.setGuestProfileId(guestId);
        // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng đọc từ request bằng getBookingId() vào mã
        //   lượt đặt tổng của đối tượng review qua setBookingId. Giá trị này được các bước sau đọc
        //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        review.setBookingId(request.getBookingId());
        // [M5 3 - GIẢI THÍCH CODE] Gán điểm sao khách chọn đọc từ request bằng getStarRating() vào
        //   điểm sao khách chọn của đối tượng review qua setStarRating. Giá trị này được các bước
        //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        review.setStarRating(request.getStarRating());
        // [M5 3 - GIẢI THÍCH CODE] Gán nội dung nhận xét của khách đọc từ request bằng
        //   getReviewText() sau khi bỏ khoảng trắng ở hai đầu vào nội dung nhận xét của khách của
        //   đối tượng review qua setReviewText. Giá trị này được các bước sau đọc lại qua getter;
        //   setter chưa tự lưu SQL hay chuyển trang.
        review.setReviewText(request.getReviewText().strip());
        // [M5 3 - GIẢI THÍCH CODE] Gán now vào thời điểm gửi đánh giá của đối tượng review qua
        //   setSubmittedAt. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        review.setSubmittedAt(now);
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên reviewDao với các đối số của dòng này; kết quả
        // hoặc tác động được dùng theo câu lệnh bao quanh. Lưu đánh giá và ghi audit ngay sau đó
        // trước khi commit. UC23: Ghi sao và nhận xét qua DAO dùng cùng Connection. Sau commit,
        // Servlet mới redirect để GET lại đánh giá.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ReviewServiceImpl.java / submitReview()
        // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
        // TÌM HÀM    : insert
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        reviewDao.insert(conn, review);
        // [M5 3 - GIẢI THÍCH CODE] Gọi getAccountId() trên request với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        audit(conn, request.getAccountId(), "CREATE", "review", request.getBookingId());
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        conn.commit();
        // [M5 3 - GIẢI THÍCH CODE] Em trả true cho tầng gọi để báo kết quả kiểm tra hoặc thao tác
        //   theo nhánh hiện tại.
        return true;
      // [M5 2 - LUỒNG PHỤ]
      //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (SQLException |
      //   RuntimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
      //   thông báo ra màn hình.
      } catch (SQLException | RuntimeException e) {
        // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
        //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là hoàn
        //   tất.
        conn.rollback();
        // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw e;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm submitReview. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm getReviewByBookingId với phạm vi truy
  //   cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * UC23 — Đọc đánh giá của booking sau khi đối chiếu quyền khách.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param accountId mã tài khoản thực hiện thao tác
   * @return UC23 — Đọc đánh giá của booking sau khi đối chiếu quyền khách
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // HÀM HIỆN TẠI: getReviewByBookingId(int bookingId,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  // TÌM HÀM   : findGuestProfile(Connection conn,int accountId,int bookingId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/ReviewDao.java
  // TÌM HÀM   : findByBookingId(java.sql.Connection conn,int bookingId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public ReviewResponse getReviewByBookingId(int bookingId, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Đọc dữ liệu để hiển thị form hoặc review cũ.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không cho đọc booking không sở hữu.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm Guest và quyền sở hữu; DAO đọc theo booking; chuyển sang
    // ReviewResponse theo code.
    // DỮ LIỆU RA / MÀN HÌNH: DTO/null theo nhánh return -> SubmitReviewServlet.doGet -> request ->
    // review.jsp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java — getReviewByBookingId(int bookingId,int accountId)
    // MỞ FILE : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM : findByBookingId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findByBookingId(int bookingId)
    // KHAI BÁO THẬT: findByBookingId(java.sql.Connection conn,int bookingId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    // được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. BR-03: Both reading an existing
    // review and posting require booking ownership.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewServiceImpl.java / getReviewByBookingId()
    // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM    : findByBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    try (Connection conn = connections.open()) {
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép. Không
      // đạt điều kiện thì luồng dừng bằng lỗi quyền.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : ReviewServiceImpl.java / getReviewByBookingId()
      // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM    : requireRole
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      checkoutDao.requireRole(conn, accountId, "Guest");
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Em gọi findGuestProfile. Kiểm tra quyền của tài khoản đối với
      // booking và lấy mã hồ sơ khách tương ứng.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : ReviewServiceImpl.java / getReviewByBookingId()
      // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM    : findGuestProfile
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      checkoutDao.findGuestProfile(conn, accountId, bookingId);
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến review kiểu Review rồi nhận giá trị từ biểu thức bên
      // phải. Biến giữ giá trị review.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : ReviewServiceImpl.java / getReviewByBookingId()
      // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
      // TÌM HÀM    : findByBookingId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      Review review = reviewDao.findByBookingId(conn, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra đối tượng đánh giá (review) chưa có dữ liệu (null). Nếu
      //   đúng, trả null, tức chưa có dữ liệu rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if (review == null) return null;
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ReviewResponse và giữ ở biến response. Các lệnh
      //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      ReviewResponse response = new ReviewResponse();
      // [M5 3 - GIẢI THÍCH CODE] Gán điểm sao khách chọn đọc từ review bằng getStarRating() vào
      //   điểm sao khách chọn của đối tượng response qua setStarRating. Giá trị này được các bước
      //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      response.setStarRating(review.getStarRating());
      // [M5 3 - GIẢI THÍCH CODE] Gán nội dung nhận xét của khách đọc từ review bằng getReviewText()
      //   vào nội dung nhận xét của khách của đối tượng response qua setReviewText. Giá trị này
      //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      response.setReviewText(review.getReviewText());
      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
      //   khớp thứ tự tham số trong chữ ký hàm. Trả response về tầng gọi rồi kết thúc hàm ở nhánh
      //   này.
      return response;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getReviewByBookingId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
