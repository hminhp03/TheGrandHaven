/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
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
 * FILE       : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
 * VAI TRÒ    : ServiceImpl xử lý nghiệp vụ, kiểm tra điều kiện và điều phối DAO.
 * BẮT ĐẦU    : Ctrl+F tìm getFolios.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.service.impl;

import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.CheckoutDao;
import com.grandhaven.dao.FolioDao;
import com.grandhaven.dao.FolioLineItemDao;
import com.grandhaven.dao.GuestFolioDao;
import com.grandhaven.dao.PaymentDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.CheckoutDaoImpl;
import com.grandhaven.dao.impl.FolioDaoImpl;
import com.grandhaven.dao.impl.FolioLineItemDaoImpl;
import com.grandhaven.dao.impl.GuestFolioDaoImpl;
import com.grandhaven.dao.impl.PaymentDaoImpl;
import com.grandhaven.dao.impl.RoomBookingDaoImpl;
import com.grandhaven.dto.response.FolioSummaryResponse;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.Booking;
import com.grandhaven.model.Folio;
import com.grandhaven.model.RoomBooking;
import com.grandhaven.service.GuestFolioService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.FolioCalculator;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Layer: Service. Module: 5. UC: UC21 (guest read-only folio). BR: BR-03, BR-07.
 *
 * @author Module 5 Team
 */
public class GuestFolioServiceImpl implements GuestFolioService {
  private final GuestFolioDao guestFolios = new GuestFolioDaoImpl();
  private final CheckoutDao access = new CheckoutDaoImpl();
  private final FolioDao folios = new FolioDaoImpl();
  private final FolioLineItemDao lines = new FolioLineItemDaoImpl();
  private final PaymentDao payments = new PaymentDaoImpl();
  private final RoomBookingDao rooms = new RoomBookingDaoImpl();
  private final BookingDao bookings = new BookingDaoImpl();
  private final AuditLogDao auditLogs = new AuditLogDaoImpl();

  /** {@inheritDoc} */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // HÀM HIỆN TẠI: getFolios(int accountId,Integer roomBookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/GuestFolioDao.java
  // TÌM HÀM   : findOwnedRoomIds(Connection connection,int accountId)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
  // TÌM HÀM   : findById(Connection conn,int roomBookingId)
  //
  // BƯỚC 4 / MỞ FILE: src/java/com/grandhaven/dao/BookingDao.java
  // TÌM HÀM   : findById(Connection conn,int bookingId)
  //
  // BƯỚC 5 / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
  // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
  //
  // BƯỚC 6 / MỞ FILE: src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  //
  // BƯỚC 7 / MỞ FILE: src/java/com/grandhaven/dao/FolioLineItemDao.java
  // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
  //
  // BƯỚC 8 / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
  // TÌM HÀM   : findByFolioId(java.sql.Connection conn,int folioId)
  //
  // BƯỚC 9 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public List<FolioSummaryResponse> getFolios(int accountId, Integer roomBookingId)
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Đọc folio theo Guest hiện tại.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không dùng quyền Receptionist để thay Guest.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Theo DAO thật trong hàm để thấy kiểm Guest/sở hữu và lấy đúng dữ liệu;
    // chuyển kết quả thành DTO theo code.
    // DỮ LIỆU RA / MÀN HÌNH: List DTO -> GuestFolioServlet.setAttribute folios -> JSP Guest folio;
    // không gửi toàn bộ folio rồi mới lọc frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java — getFolios(int accountId,Integer roomBookingId)
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : GuestFolioServiceImpl.java / getFolios()
    // MỞ FILE    : src/java/com/grandhaven/dao/GuestFolioDao.java
    // TÌM HÀM    : findOwnedRoomIds
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    if (roomBookingId != null && roomBookingId <= 0) {
      throw new IllegalArgumentException("Mã phòng đặt phải là số nguyên dương.");
    }
    try (Connection connection = DbContext.getConnection()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mức cô lập transaction theo hằng được truyền vào. SERIALIZABLE
      //   dùng cho thao tác cần kiểm soát đồng thời chặt; REPEATABLE_READ dùng cho bước đọc báo
      //   cáo. Cấu hình áp dụng cho Connection hiện tại trước khi chạy nhóm DAO.
      connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
      connection.setAutoCommit(false);
      try {
        // [M5 3 - GIẢI THÍCH CODE] BR-03: Recheck role and select only owned folios before reading
        //   any ledger data.
        access.requireRole(connection, accountId, "Guest");
        // [M5 3 - GIẢI THÍCH CODE] BR-03: Lấy danh sách phòng của tài khoản từ SQL trước khi tải
        //   bất kỳ chi tiết chi phí nào.
        List<Integer> ownedIds = guestFolios.findOwnedRoomIds(connection, accountId);
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã của từng phòng đặt (roomBookingId) đã có dữ liệu
        //   (khác null) và không thỏa điều kiện ownedIds.contains(roomBookingId). Nếu đúng, dừng
        //   nhánh bằng SecurityException với thông báo "Không có quyền xem folio này.". Nếu sai, bỏ
        //   qua nhánh này và tiếp tục theo code bên dưới.
        if (roomBookingId != null && !ownedIds.contains(roomBookingId)) {
          throw new SecurityException("Không có quyền xem folio này.");
        }
        List<FolioSummaryResponse> result = new ArrayList<>();
        // [M5 3 - GIẢI THÍCH CODE] Duyệt danh sách phòng đã được truy vấn theo chủ booking.
        for (int roomId : ownedIds) {
          // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã của từng phòng đặt (roomBookingId) đã có dữ liệu
          //   (khác null) và mã của từng phòng đặt (roomBookingId) khác mã phòng đang xử lý
          //   (roomId).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
          if (roomBookingId != null && roomBookingId != roomId) {
            continue;
          }
          // [M5 3 - GIẢI THÍCH CODE] Đọc thông tin villa đã gán và khóa liên kết đến booking tổng.
          RoomBooking room = rooms.findById(connection, roomId);
          // [M5 3 - GIẢI THÍCH CODE] Lấy ngày nhận và trả phòng dùng để hiển thị thông tin kỳ nghỉ.
          Booking booking = bookings.findById(connection, room.getBookingId());
          // [M5 3 - GIẢI THÍCH CODE] Tìm folio của đúng phòng đã xác thực quyền xem.
          Folio folio = folios.findByRoomBookingId(connection, roomId);
          // [M5 3 - GIẢI THÍCH CODE] Gọi bộ tính hóa đơn với Folio, danh sách dòng phí và Payment
          //   cùng hồ sơ. Kết quả là FolioSummaryResponse chứa các tổng và Balance Due; bản thân
          //   lời gọi tính trong Java, các DAO trước đó mới là nơi lấy dữ liệu SQL.
          FolioSummaryResponse summary = FolioCalculator.calculate(folio,
              // [M5 3 - GIẢI THÍCH CODE] Lấy từng khoản phí theo folio để bộ tính tổng hợp.
              lines.findByFolioId(connection, folio.getFolioId()),
              // [M5 3 - GIẢI THÍCH CODE] Lấy lịch sử thanh toán của chính folio đó để khấu trừ và
              //   hiển thị.
              payments.findByFolioId(connection, folio.getFolioId()));
          summary.setBookingId(room.getBookingId());
          summary.setVillaNumber(room.getAssignedVillaNumber());
          summary.setCheckInDate(booking.getCheckInDate());
          summary.setCheckOutDate(booking.getCheckOutDate());
          // [M5 3 - GIẢI THÍCH CODE] Thêm kết quả của phòng vào danh sách trả cho giao diện khách.
          result.add(summary);
          AuditLog log = new AuditLog();
          log.setAccountId(accountId);
          log.setAction("READ");
          log.setEntityAffected("folio");
          log.setTimestamp(LocalDateTime.now());
          log.setDetails("Guest folio; record=" + folio.getFolioId());
          // [M5 3 - GIẢI THÍCH CODE] Ghi nhận lượt đọc folio theo tài khoản hiện tại.
          auditLogs.insert(connection, log);
        }
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        connection.commit();
        return result;
      } catch (SQLException | RuntimeException exception) {
        connection.rollback();
        throw exception;
      }
    }
  }
}
