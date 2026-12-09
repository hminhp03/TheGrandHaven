/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
 * VAI TRÒ: DAOImpl: JDBC/SQL trả ResultSet -> Model/DTO hoặc kết quả ghi về Service.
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
 * FILE       : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findByFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt FolioLineItemDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện
//   đúng tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.FolioLineItemDao để dùng kiểu dữ liệu hoặc hợp
//   đồng FolioLineItemDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.FolioLineItemDao;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.FolioLineItem để dùng kiểu dữ liệu hoặc hợp
//   đồng FolioLineItem trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.FolioLineItem;
// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.PreparedStatement để chuẩn bị SQL và gán dữ liệu vào dấu
//   hỏi.
import java.sql.PreparedStatement;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.ResultSet để đọc các dòng kết quả truy vấn.
import java.sql.ResultSet;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Statement để dùng hằng RETURN_GENERATED_KEYS để lấy mã
//   tự tăng.
import java.sql.Statement;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Timestamp để chuyển thời điểm giữa JDBC và java.time.
import java.sql.Timestamp;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.ArrayList để tạo danh sách kết quả.
import java.util.ArrayList;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.HashMap để lưu tổng tiền theo khóa nhóm.
import java.util.HashMap;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.Map để khai báo ánh xạ khóa và giá trị.
import java.util.Map;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.util.DbContext để lấy kết nối database ở overload
//   tự mở kết nối.
import com.grandhaven.util.DbContext;

/**
 * FolioLineItemDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 6
 *
 * <p>UC: UC28, UC30
 *
 * <p>BR: BR-02, BR-07, BR-10
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * PreparedStatement-only DAO for folio_line_item and folio aggregate updates. Layer: DAO Module: 6
 * (Integration with Module 5 Folio) UC: UC28, UC30 BR: BR-02, BR-07, BR-10
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : FolioLineItemDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : summary
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author The Grand Haven Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp FolioLineItemDaoImpl triển khai các thao tác DAO; Service
//   gọi qua interface tương ứng.
public class FolioLineItemDaoImpl implements FolioLineItemDao {

    /**
     * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * UC21: findByFolioId đọc các dòng phí sau khi đã xác định folio. Chỉ WHERE theo Folio ID và
     * phần tạo model FolioLineItem. Các dòng này là đầu vào của FolioCalculator và bảng phí trong
     * invoice.jsp.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @param item dữ liệu item dùng trong bước xử lý này
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    //   dịch kiểm tra đúng chữ ký.
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi folio_line_item vào database bằng dữ liệu đối
    //   tượng truyền vào. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện tại; item là
    //   đối tượng dòng phí. Chữ ký khai báo kết quả kiểu int.
    public int insert(Connection connection, FolioLineItem item) throws SQLException {
// = THÊM 1 dòng vào khoản phí hoá đơn villa(folio_line_item)
// = (mã hoá đơn villa, loại phí, mô tả, số tiền, ngày tính phí, module nguồn)
// = với giá trị (?, ?, ?, ?, ?, ?)
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO folio_line_item'; xác định bảng và thao
        //   tác ghi dữ liệu.
        String sql = "INSERT INTO folio_line_item "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL '(folio_id, charge_type, description, amount,
                //   charge_date, source_module)'; các cột/alias: folio_id là mã hồ sơ chi phí
                //   (folio); charge_type là loại khoản phí; charge_date là thời điểm phát sinh
                //   khoản phí; source_module là module phát sinh khoản phí.
                + "(folio_id, charge_type, description, amount, charge_date, source_module) "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'VALUES (?, ?, ?, ?, ?, ?)'; các dấu ? nhận dữ
                //   liệu qua PreparedStatement theo đúng thứ tự cột.
                + "VALUES (?, ?, ?, ?, ?, ?)";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. Yêu cầu JDBC trả
        //   mã tự tăng sau INSERT. try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc qua item.getFolioId() vào
            //   tham số ? thứ 1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
            //   bị.
            ps.setInt(1, item.getFolioId());
            // [M5 3 - GIẢI THÍCH CODE] Gán loại khoản phí đọc qua item.getChargeType() vào tham số
            //   ? thứ 2 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(2, item.getChargeType());
            // [M5 3 - GIẢI THÍCH CODE] Gán nội dung mô tả khoản phí đọc qua item.getDescription()
            //   vào tham số ? thứ 3 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setString(3, item.getDescription());
            // [M5 3 - GIẢI THÍCH CODE] Gán số tiền đọc qua item.getAmount() vào tham số ? thứ 4
            //   bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(4, item.getAmount());
            // [M5 3 - GIẢI THÍCH CODE] Gán tham số thời gian cho dòng phí; toán tử điều kiện chọn
            //   thời điểm của item nếu có, hoặc thời điểm hiện tại khi thiếu.
            ps.setTimestamp(5, item.getChargeDate() != null ? Timestamp.valueOf(item.getChargeDate())
                    // [M5 3 - GIẢI THÍCH CODE] Nhánh của toán tử điều kiện: chuyển thời điểm được
                    //   chọn sang Timestamp JDBC để gán tham số ngày phát sinh phí.
                    : Timestamp.valueOf(java.time.LocalDateTime.now()));
            // [M5 3 - GIẢI THÍCH CODE] Gán module phát sinh khoản phí đọc qua
            //   item.getSourceModule() vào tham số ? thứ 6 bằng ps.setString. Thứ tự phải khớp các
            //   dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(6, item.getSourceModule());
            // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số
            //   vừa gán. Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection
            //   và transaction của tầng gọi.
            ps.executeUpdate();
            // [M5 3 - GIẢI THÍCH CODE] Đọc ResultSet chứa khóa tự tăng của lệnh INSERT vừa chạy;
            //   try-with-resources đóng ResultSet sau khi đọc xong.
            try (ResultSet rs = ps.getGeneratedKeys()) {
                // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp
                //   tục theo code bên dưới.
                if (rs.next()) {
                    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột 1 trong dòng ResultSet hiện tại đọc
                    //   bằng getInt vào biến id (mã bản ghi vừa tạo). Giá trị được dùng bởi các
                    //   dòng xử lý tiếp theo.
                    int id = rs.getInt(1);
                    // [M5 3 - GIẢI THÍCH CODE] Gán mã bản ghi vừa tạo (id) vào mã dòng phí của đối
                    //   tượng item qua setLineItemId. Giá trị này được các bước sau đọc lại qua
                    //   getter; setter chưa tự lưu SQL hay chuyển trang.
                    item.setLineItemId(id);
                    // [M5 3 - GIẢI THÍCH CODE] Trả mã bản ghi vừa tạo đang giữ trong id cho bên
                    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service,
                    //   Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
                    return id;
                // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                }
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
        // [M5 3 - GIẢI THÍCH CODE] Trả giá trị 0 cho hàm gọi. Không có câu SQL mới được thực thi
        //   bởi return này.
        return 0;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước insertM4Charge của FolioLineItemDaoImpl.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @param item dữ liệu item dùng trong bước xử lý này
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm insertM4Charge dùng để ghi dòng phí có nguồn M4 và nhận lại mã
    // dòng phí vừa tạo. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
    // kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: insertM4Charge(Connection connection,FolioLineItem item)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/FolioLineItem.java
    // TÌM HÀM   : getFolioId()
    // TÌM HÀM   : getChargeType()
    // TÌM HÀM   : getDescription()
    // TÌM HÀM   : getAmount()
    // TÌM HÀM   : getChargeDate()
    // TÌM HÀM   : setLineItemId(int lineItemId)
    // TÌM HÀM   : setSourceModule(String sourceModule)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm insertM4Charge dùng để ghi dòng phí có nguồn M4 và nhận lại mã
    //   dòng phí vừa tạo. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện tại; item là
    //   đối tượng dòng phí. Chữ ký khai báo kết quả kiểu int.
    public int insertM4Charge(Connection connection, FolioLineItem item) throws SQLException {
// BR-07: Keep the Module 4 source marker fixed for folio aggregation and reporting.
// [DỊCH SQL → TIẾNG VIỆT] GHI KHOẢN PHÍ M4 vào hoá đơn villa: INSERT INTO folio_line_item (mã hoá đơn, loại phí, mô tả, số tiền, ngày tính phí, nguồn);
// NÚT BẤM / TRANG: Nút "Gọi thêm · Tính vào biệt thự": tiền đơn gọi thêm được cộng vào hoá đơn villa.
//   cột nguồn luôn là N'M4' (viết cứng trong SQL) để hoá đơn / báo cáo biết khoản này đến từ Module 4 (đơn gọi thêm tính vào hoá đơn villa) — BR-07.
// = THÊM 1 dòng vào khoản phí hoá đơn villa(folio_line_item)
// = (mã hoá đơn villa, loại phí, mô tả, số tiền, ngày tính phí, module nguồn)
// = với giá trị (?, ?, ?, ?, ?, 'M4')
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO folio_line_item'; xác định bảng và thao
        //   tác ghi dữ liệu.
        String sql = "INSERT INTO folio_line_item "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL '(folio_id, charge_type, description, amount,
                //   charge_date, source_module)'; các cột/alias: folio_id là mã hồ sơ chi phí
                //   (folio); charge_type là loại khoản phí; charge_date là thời điểm phát sinh
                //   khoản phí; source_module là module phát sinh khoản phí.
                + "(folio_id, charge_type, description, amount, charge_date, source_module) "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "VALUES (?, ?, ?, ?, ?, N'M4')"; các dấu ? nhận
                //   dữ liệu qua PreparedStatement theo đúng thứ tự cột.
                + "VALUES (?, ?, ?, ?, ?, N'M4')";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. Yêu cầu JDBC trả
        //   mã tự tăng sau INSERT. try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc qua item.getFolioId() vào
            //   tham số ? thứ 1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
            //   bị.
            ps.setInt(1, item.getFolioId());
            // [M5 3 - GIẢI THÍCH CODE] Gán loại khoản phí đọc qua item.getChargeType() vào tham số
            //   ? thứ 2 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(2, item.getChargeType());
            // [M5 3 - GIẢI THÍCH CODE] Gán nội dung mô tả khoản phí đọc qua item.getDescription()
            //   vào tham số ? thứ 3 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setString(3, item.getDescription());
            // [M5 3 - GIẢI THÍCH CODE] Gán số tiền đọc qua item.getAmount() vào tham số ? thứ 4
            //   bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(4, item.getAmount());
            // [M5 3 - GIẢI THÍCH CODE] Gán tham số thời gian cho dòng phí; toán tử điều kiện chọn
            //   thời điểm của item nếu có, hoặc thời điểm hiện tại khi thiếu.
            ps.setTimestamp(5, item.getChargeDate() == null
                    // [M5 3 - GIẢI THÍCH CODE] Nhánh của toán tử điều kiện: chuyển thời điểm được
                    //   chọn sang Timestamp JDBC để gán tham số ngày phát sinh phí.
                    ? Timestamp.valueOf(java.time.LocalDateTime.now())
                    // [M5 3 - GIẢI THÍCH CODE] Nhánh của toán tử điều kiện: chuyển thời điểm được
                    //   chọn sang Timestamp JDBC để gán tham số ngày phát sinh phí.
                    : Timestamp.valueOf(item.getChargeDate()));
            // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số
            //   vừa gán. Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection
            //   và transaction của tầng gọi.
            ps.executeUpdate();
            // [M5 3 - GIẢI THÍCH CODE] Đọc ResultSet chứa khóa tự tăng của lệnh INSERT vừa chạy;
            //   try-with-resources đóng ResultSet sau khi đọc xong.
            try (ResultSet rs = ps.getGeneratedKeys()) {
                // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, dừng
                //   nhánh bằng SQLException với thông báo "No generated key for folio_line_item.".
                //   Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
                if (!rs.next()) {
                    // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "No
                    //   generated key for folio_line_item.". Tầng gọi bắt ngoại lệ để trả lỗi; các
                    //   câu lệnh sau throw trong nhánh này không chạy.
                    throw new SQLException("No generated key for folio_line_item.");
                // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                }
                // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột 1 trong dòng ResultSet hiện tại đọc bằng
                //   getInt vào biến id (mã bản ghi vừa tạo). Giá trị được dùng bởi các dòng xử lý
                //   tiếp theo.
                int id = rs.getInt(1);
                // [M5 3 - GIẢI THÍCH CODE] Gán mã bản ghi vừa tạo (id) vào mã dòng phí của đối
                //   tượng item qua setLineItemId. Giá trị này được các bước sau đọc lại qua getter;
                //   setter chưa tự lưu SQL hay chuyển trang.
                item.setLineItemId(id);
                // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "M4" vào module phát sinh khoản phí
                //   của đối tượng item qua setSourceModule. Giá trị này được các bước sau đọc lại
                //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
                item.setSourceModule("M4");
                // [M5 3 - GIẢI THÍCH CODE] Trả mã bản ghi vừa tạo đang giữ trong id cho bên gọi.
                //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
                //   dùng dữ liệu trả về để dựng phản hồi.
                return id;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insertM4Charge. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc các bản ghi thuộc đúng hồ sơ chi phí.
     *
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    // hợp hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: findByFolioId(int folioId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    //   hợp hoặc hiển thị hóa đơn. Đầu vào: folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo
    //   kết quả kiểu List<FolioLineItem>.
    public List<FolioLineItem> findByFolioId(int folioId) throws SQLException {
        // --------------------------------------------------------------------------
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : FolioLineItemDaoImpl.java / findByFolioId()
        // MỞ FILE    : src/java/com/grandhaven/dao/FolioLineItemDao.java
        // TÌM HÀM    : findByFolioId
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        // try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        // bên gọi truyền vào.
        //
        // --------------------------------------------------------------------------
        try (Connection connection = DbContext.getConnection()) {
            // --------------------------------------------------------------------------
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : FolioLineItemDaoImpl.java / findByFolioId()
            // MỞ FILE    : src/java/com/grandhaven/dao/FolioLineItemDao.java
            // TÌM HÀM    : findByFolioId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId(connection, folioId) và trả kết quả về bên
            // gọi. Đây là chuyển sang overload dùng Connection để tái sử dụng phần SQL.
            //
            // --------------------------------------------------------------------------
            return findByFolioId(connection, folioId);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByFolioId. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc các bản ghi thuộc đúng hồ sơ chi phí.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * UC21: Sau khi biết folioId, đọc chi tiết phí để hiển thị từng dòng và tính tổng trên hóa đơn.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em đọc các dòng phí theo đúng folioId mà Service vừa tìm được. SQL dùng tham số mã hồ sơ để
     * chọn dữ liệu; mỗi dòng được ánh xạ thành FolioLineItem. Danh sách quay về Service, đi vào bộ
     * tính tiền và DTO hóa đơn. invoice.jsp lặp danh sách để hiển thị chi tiết từng khoản phí.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    // hợp hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: findByFolioId(Connection connection,int folioId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/FolioLineItem.java
    // TÌM HÀM   : setLineItemId(int lineItemId)
    // TÌM HÀM   : setFolioId(int folioId)
    // TÌM HÀM   : setChargeType(String chargeType)
    // TÌM HÀM   : setDescription(String description)
    // TÌM HÀM   : setAmount(BigDecimal amount)
    // TÌM HÀM   : setChargeDate(LocalDateTime chargeDate)
    // TÌM HÀM   : setSourceModule(String sourceModule)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    //   hợp hoặc hiển thị hóa đơn. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện
    //   tại; folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo kết quả kiểu List<FolioLineItem>.
    public List<FolioLineItem> findByFolioId(Connection connection, int folioId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByFolioId(Connection connection,int folioId)
      // ĐẦU VÀO: Connection connection,int folioId.
      // DATABASE: folio_line_item. executeQuery trả ResultSet. rs.next() xác định có dòng; getter
      // JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên
      // dưới; kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      // KẾT QUẢ TRONG RAM: FolioLineItem. Getter/setter nối cột SQL với trường Java; chưa phải
      // frontend.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : validateSettlement
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // = lấy line_item_id, mã hoá đơn villa, loại phí, mô tả, số tiền,
      // = ngày tính phí, module nguồn từ khoản phí hoá đơn villa(folio_line_item) ĐIỀU KIỆN: mã hoá đơn villa = ?
      // = sắp theo ngày tính phí, line_item_id
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : FolioLineItemDaoImpl.java / findByFolioId()
      // MỞ FILE    : src/java/com/grandhaven/dao/FolioLineItemDao.java
      // TÌM HÀM    : findByFolioId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT line_item_id, folio_id, charge_type,
      // description, amount,'; các cột/alias: line_item_id là mã dòng phí; folio_id là mã hồ sơ
      // chi phí (folio); charge_type là loại khoản phí.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT line_item_id, folio_id, charge_type, description, amount, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'charge_date, source_module FROM
                //   folio_line_item WHERE folio_id = ?'; các cột/alias: charge_date là thời điểm
                //   phát sinh khoản phí; source_module là module phát sinh khoản phí; folio_id là
                //   mã hồ sơ chi phí (folio).
                + "charge_date, source_module FROM folio_line_item WHERE folio_id = ? "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'ORDER BY charge_date, line_item_id'; các
                //   cột/alias: charge_date là thời điểm phát sinh khoản phí; line_item_id là mã
                //   dòng phí.
                + "ORDER BY charge_date, line_item_id";
        // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<> mới và giữ trong biến items. Danh sách/map ban
        //   đầu rỗng, sẽ được điền từ các dòng SQL.
        List<FolioLineItem> items = new ArrayList<>();
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1
            //   bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, folioId);
            // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng
            //   dữ liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next()
                //   thành công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
                while (rs.next()) {
                    // [M5 3 - GIẢI THÍCH CODE] Tạo FolioLineItem mới và giữ trong biến item. Đối
                    //   tượng ban đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền
                    //   giá trị.
                    FolioLineItem item = new FolioLineItem();
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "line_item_id" của dòng SQL hiện tại (mã
                    //   dòng phí) đọc bằng getInt vào mã dòng phí của đối tượng item qua
                    //   setLineItemId. Giá trị này được các bước sau đọc lại qua getter; setter
                    //   chưa tự lưu SQL hay chuyển trang.
                    item.setLineItemId(rs.getInt("line_item_id"));
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "folio_id" của dòng SQL hiện tại (mã hồ sơ
                    //   chi phí (folio)) đọc bằng getInt vào mã hồ sơ chi phí (folio) của đối tượng
                    //   item qua setFolioId. Giá trị này được các bước sau đọc lại qua getter;
                    //   setter chưa tự lưu SQL hay chuyển trang.
                    item.setFolioId(rs.getInt("folio_id"));
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "charge_type" của dòng SQL hiện tại (loại
                    //   khoản phí) đọc bằng getString vào loại khoản phí của đối tượng item qua
                    //   setChargeType. Giá trị này được các bước sau đọc lại qua getter; setter
                    //   chưa tự lưu SQL hay chuyển trang.
                    item.setChargeType(rs.getString("charge_type"));
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "description" của dòng SQL hiện tại (nội
                    //   dung mô tả khoản phí) đọc bằng getString vào nội dung mô tả khoản phí của
                    //   đối tượng item qua setDescription. Giá trị này được các bước sau đọc lại
                    //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
                    item.setDescription(rs.getString("description"));
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "amount" của dòng SQL hiện tại (số tiền) đọc
                    //   bằng getBigDecimal vào số tiền của đối tượng item qua setAmount. Giá trị
                    //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
                    //   trang.
                    item.setAmount(rs.getBigDecimal("amount"));
                    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "charge_date" trong dòng ResultSet
                    //   hiện tại (thời điểm phát sinh khoản phí) đọc bằng getTimestamp vào biến
                    //   chargeDate (thời điểm phát sinh khoản phí). Giá trị được dùng bởi các dòng
                    //   xử lý tiếp theo.
                    Timestamp chargeDate = rs.getTimestamp("charge_date");
                    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra thời điểm phát sinh khoản phí (chargeDate)
                    //   đã có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code
                    //   bên dưới.
                    if (chargeDate != null) {
                        // [M5 3 - GIẢI THÍCH CODE] Gán chargeDate.toLocalDateTime() vào thời điểm
                        //   phát sinh khoản phí của đối tượng item qua setChargeDate. Giá trị này
                        //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
                        //   trang.
                        item.setChargeDate(chargeDate.toLocalDateTime());
                    // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                    }
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột "source_module" của dòng SQL hiện tại
                    //   (module phát sinh khoản phí) đọc bằng getString vào module phát sinh khoản
                    //   phí của đối tượng item qua setSourceModule. Giá trị này được các bước sau
                    //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
                    item.setSourceModule(rs.getString("source_module"));
                    // [M5 3 - GIẢI THÍCH CODE] Thêm đối tượng dòng phí (item) vào danh sách items.
                    //   Mỗi lần lặp đóng góp một phần tử để trả về Service.
                    items.add(item);
                // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở
                //   lượt tiếp theo.
                }
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
        // [M5 3 - GIẢI THÍCH CODE] Trả danh sách các dòng phí đã đọc cho hàm gọi. Không có câu SQL
        //   mới được thực thi bởi return này.
        return items;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByFolioId. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước delete của FolioLineItemDaoImpl.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @param lineItemId mã dòng phí cần điều chỉnh
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm delete dùng để xóa đúng dòng phí theo mã truyền vào. Đọc các
    // tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ
    // DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: delete(Connection connection,int lineItemId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm delete dùng để xóa đúng dòng phí theo mã truyền vào. Đầu vào:
    //   connection là kết nối JDBC dùng trong thao tác hiện tại; lineItemId là mã dòng phí. Chữ ký
    //   khai báo kết quả kiểu void.
    public void delete(Connection connection, int lineItemId) throws SQLException {
// = XOÁ khỏi khoản phí hoá đơn villa(folio_line_item) ĐIỀU KIỆN: line_item_id = ?
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'DELETE FROM folio_line_item WHERE line_item_id = ?';
        //   các cột/alias: line_item_id là mã dòng phí.
        String sql = "DELETE FROM folio_line_item WHERE line_item_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã dòng phí (lineItemId) vào tham số ? thứ 1 bằng
            //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, lineItemId);
            // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số
            //   vừa gán. Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection
            //   và transaction của tầng gọi.
            ps.executeUpdate();
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm delete. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước sumAmountByFolioIdAndModule của FolioLineItemDaoImpl.
     *
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @param sourceModule dữ liệu sourceModule dùng trong bước xử lý này
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm sumAmountByFolioIdAndModule dùng để cộng tiền các dòng phí theo
    // folio và module phát sinh. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: sumAmountByFolioIdAndModule(int folioId,String sourceModule)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm sumAmountByFolioIdAndModule dùng để cộng tiền các dòng phí theo
    //   folio và module phát sinh. Đầu vào: folioId là mã hồ sơ chi phí (folio); sourceModule là
    //   module phát sinh khoản phí. Chữ ký khai báo kết quả kiểu BigDecimal.
    public BigDecimal sumAmountByFolioIdAndModule(int folioId, String sourceModule) throws SQLException {
// = lấy COALESCE(tổng(số tiền), 0) từ khoản phí hoá đơn villa(folio_line_item)
// = ĐIỀU KIỆN: mã hoá đơn villa = ? VÀ module nguồn = ?
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COALESCE(SUM(amount), 0) FROM folio_line_item';
        //   SUM cộng các giá trị hoặc các cờ 0/1 trong nhóm. COALESCE dùng giá trị dự phòng khi dữ
        //   liệu NULL.
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM folio_line_item "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHERE folio_id = ? AND source_module = ?'; các
                //   cột/alias: folio_id là mã hồ sơ chi phí (folio); source_module là module phát
                //   sinh khoản phí.
                + "WHERE folio_id = ? AND source_module = ?";
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection();
             // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ
             //   liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
             PreparedStatement ps = connection.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1
            //   bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, folioId);
            // [M5 3 - GIẢI THÍCH CODE] Gán module phát sinh khoản phí (sourceModule) vào tham số ?
            //   thứ 2 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(2, sourceModule);
            // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng
            //   dữ liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // [M5 3 - GIẢI THÍCH CODE] Đọc dòng đầu: có dữ liệu thì trả rs.getBigDecimal(1),
                //   không có thì trả BigDecimal.ZERO. Dấu ? : là toán tử chọn một trong hai kết
                //   quả.
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm sumAmountByFolioIdAndModule. Kết quả hoặc ngoại
    //   lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc trường revenueBreakdownByModule của đối tượng hiện tại.
     *
     * @return revenueBreakdownByModule của đối tượng hiện tại
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByModule dùng để tổng hợp phí theo module từ
    // folio đã Paid. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết
    // quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: getRevenueBreakdownByModule()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByModule dùng để tổng hợp phí theo module từ
    //   folio đã Paid. Chữ ký khai báo kết quả kiểu Map<String, BigDecimal>.
    public Map<String, BigDecimal> getRevenueBreakdownByModule() throws SQLException {
// = lấy li.module nguồn, COALESCE(tổng(li.số tiền), 0) gọi là total_revenue
// = từ khoản phí hoá đơn villa(folio_line_item) li nối với folio f khi f.mã hoá đơn villa = li.mã hoá đơn villa
// = ĐIỀU KIỆN: f.folio_status = N'Paid' GROUP BY li.module nguồn
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT li.source_module, COALESCE(SUM(li.amount), 0)
        //   AS total_revenue'; SUM cộng các giá trị hoặc các cờ 0/1 trong nhóm. COALESCE dùng giá
        //   trị dự phòng khi dữ liệu NULL. các cột/alias: source_module là module phát sinh khoản
        //   phí; total_revenue là tổng doanh thu.
        String sql = "SELECT li.source_module, COALESCE(SUM(li.amount), 0) AS total_revenue "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'FROM folio_line_item li JOIN folio f ON
                //   f.folio_id = li.folio_id'; các cột/alias: folio_id là mã hồ sơ chi phí (folio).
                + "FROM folio_line_item li JOIN folio f ON f.folio_id = li.folio_id "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE f.folio_status = N'Paid' GROUP BY
                //   li.source_module"; chỉ lấy folio đã Paid. các cột/alias: folio_status là trạng
                //   thái hồ sơ chi phí; source_module là module phát sinh khoản phí.
                + "WHERE f.folio_status = N'Paid' GROUP BY li.source_module";
        // [M5 3 - GIẢI THÍCH CODE] Tạo HashMap<> mới và giữ trong biến revenue. Danh sách/map ban
        //   đầu rỗng, sẽ được điền từ các dòng SQL.
        Map<String, BigDecimal> revenue = new HashMap<>();
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection();
             // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ
             //   liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
             PreparedStatement ps = connection.prepareStatement(sql);
             // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng
             //   dữ liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
             ResultSet rs = ps.executeQuery()) {
            // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next()
            //   thành công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
            while (rs.next()) {
                // [M5 3 - GIẢI THÍCH CODE] Ghi vào map revenue: khóa là giá trị cột "source_module"
                //   trong dòng ResultSet hiện tại (module phát sinh khoản phí) đọc bằng getString,
                //   giá trị là giá trị cột "total_revenue" trong dòng ResultSet hiện tại (tổng
                //   doanh thu) đọc bằng getBigDecimal.
                revenue.put(rs.getString("source_module"), rs.getBigDecimal("total_revenue"));
            // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở
            //   lượt tiếp theo.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
        // [M5 3 - GIẢI THÍCH CODE] Trả bảng tổng doanh thu theo module cho hàm gọi. Không có câu
        //   SQL mới được thực thi bởi return này.
        return revenue;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRevenueBreakdownByModule. Kết quả hoặc ngoại
    //   lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước updateFolioTotals của FolioLineItemDaoImpl.
     *
     * @param connection kết nối dùng chung với transaction hiện tại
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @param minibarDelta dữ liệu minibarDelta dùng trong bước xử lý này
     * @param laundryDelta dữ liệu laundryDelta dùng trong bước xử lý này
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateFolioTotals dùng để cộng khoản minibar và giặt ủi vào tổng
    // phí cùng số dư lưu ở folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // HÀM HIỆN TẠI: updateFolioTotals(Connection connection,int folioId,BigDecimal minibarDelta,BigDecimal laundryDelta)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateFolioTotals dùng để cộng khoản minibar và giặt ủi vào tổng
    //   phí cùng số dư lưu ở folio. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện
    //   tại; folioId là mã hồ sơ chi phí (folio); minibarDelta là phần tiền minibar cần cộng thêm;
    //   laundryDelta là phần tiền giặt ủi cần cộng thêm. Chữ ký khai báo kết quả kiểu void.
    public void updateFolioTotals(Connection connection, int folioId, BigDecimal minibarDelta, BigDecimal laundryDelta) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE folio SET balance_due = COALESCE(balance_due,
        //   0) + ?'; COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: balance_due là
        //   số dư còn phải quyết toán.
        StringBuilder sql = new StringBuilder("UPDATE folio SET balance_due = COALESCE(balance_due, 0) + ? ");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền minibar cần cộng thêm (minibarDelta) đã có dữ
        //   liệu (khác null) và phần tiền minibar cần cộng thêm (minibarDelta) lớn hơn số tiền 0
        //   kiểu BigDecimal.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (minibarDelta != null && minibarDelta.compareTo(BigDecimal.ZERO) > 0) {
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL ', total_minibar = COALESCE(total_minibar, 0) + ?';
            //   COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: total_minibar là
            //   tổng phí minibar.
            sql.append(", total_minibar = COALESCE(total_minibar, 0) + ? ");
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền giặt ủi cần cộng thêm (laundryDelta) đã có dữ
        //   liệu (khác null) và phần tiền giặt ủi cần cộng thêm (laundryDelta) lớn hơn số tiền 0
        //   kiểu BigDecimal.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (laundryDelta != null && laundryDelta.compareTo(BigDecimal.ZERO) > 0) {
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL ', total_laundry = COALESCE(total_laundry, 0) + ?';
            //   COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: total_laundry là
            //   tổng phí giặt ủi.
            sql.append(", total_laundry = COALESCE(total_laundry, 0) + ? ");
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHERE folio_id = ?'; các cột/alias: folio_id là mã hồ
        //   sơ chi phí (folio).
        sql.append("WHERE folio_id = ?");

        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql.toString() trên kết nối hiện
        //   tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            // [M5 3 - GIẢI THÍCH CODE] Gán giá trị 1 vào biến idx (vị trí dấu hỏi hiện tại trong
            //   PreparedStatement). Giá trị được dùng bởi các dòng xử lý tiếp theo.
            int idx = 1;
            // [M5 3 - GIẢI THÍCH CODE] Gán số tiền 0 dưới dạng BigDecimal vào biến totalDelta (tổng
            //   khoản tiền cần cộng thêm). Giá trị được dùng bởi các dòng xử lý tiếp theo.
            BigDecimal totalDelta = BigDecimal.ZERO;
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền minibar cần cộng thêm (minibarDelta) đã
            //   có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (minibarDelta != null) {
                // [M5 3 - GIẢI THÍCH CODE] Gán kết quả cộng tổng khoản tiền cần cộng thêm
                //   (totalDelta) với phần tiền minibar cần cộng thêm (minibarDelta) bằng
                //   BigDecimal.add vào biến totalDelta (tổng khoản tiền cần cộng thêm). Giá trị
                //   được dùng bởi các dòng xử lý tiếp theo.
                totalDelta = totalDelta.add(minibarDelta);
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền giặt ủi cần cộng thêm (laundryDelta) đã
            //   có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (laundryDelta != null) {
                // [M5 3 - GIẢI THÍCH CODE] Gán kết quả cộng tổng khoản tiền cần cộng thêm
                //   (totalDelta) với phần tiền giặt ủi cần cộng thêm (laundryDelta) bằng
                //   BigDecimal.add vào biến totalDelta (tổng khoản tiền cần cộng thêm). Giá trị
                //   được dùng bởi các dòng xử lý tiếp theo.
                totalDelta = totalDelta.add(laundryDelta);
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng khoản tiền cần cộng thêm (totalDelta) vào tham số ?
            //   thứ idx++ bằng ps.setBigDecimal. idx++ dùng vị trí hiện tại rồi tăng lên 1 cho tham
            //   số sau. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(idx++, totalDelta);
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền minibar cần cộng thêm (minibarDelta) đã
            //   có dữ liệu (khác null) và phần tiền minibar cần cộng thêm (minibarDelta) lớn hơn số
            //   tiền 0 kiểu BigDecimal.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (minibarDelta != null && minibarDelta.compareTo(BigDecimal.ZERO) > 0) {
                // [M5 3 - GIẢI THÍCH CODE] Gán phần tiền minibar cần cộng thêm (minibarDelta) vào
                //   tham số ? thứ idx++ bằng ps.setBigDecimal. idx++ dùng vị trí hiện tại rồi tăng
                //   lên 1 cho tham số sau. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
                ps.setBigDecimal(idx++, minibarDelta);
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phần tiền giặt ủi cần cộng thêm (laundryDelta) đã
            //   có dữ liệu (khác null) và phần tiền giặt ủi cần cộng thêm (laundryDelta) lớn hơn số
            //   tiền 0 kiểu BigDecimal.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (laundryDelta != null && laundryDelta.compareTo(BigDecimal.ZERO) > 0) {
                // [M5 3 - GIẢI THÍCH CODE] Gán phần tiền giặt ủi cần cộng thêm (laundryDelta) vào
                //   tham số ? thứ idx++ bằng ps.setBigDecimal. idx++ dùng vị trí hiện tại rồi tăng
                //   lên 1 cho tham số sau. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
                ps.setBigDecimal(idx++, laundryDelta);
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ idx
            //   bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(idx, folioId);
            // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số
            //   vừa gán. Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection
            //   và transaction của tầng gọi.
            ps.executeUpdate();
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateFolioTotals. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp FolioLineItemDaoImpl.
}
