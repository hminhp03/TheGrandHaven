/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/FolioLineItem.java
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
 * FILE       : src/java/com/grandhaven/model/FolioLineItem.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getLineItemId; setLineItemId; getFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt FolioLineItem vào com.grandhaven.model, để Java nhận diện đúng tên
//   đầy đủ và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * FolioLineItem ánh xạ dữ liệu nghiệp vụ giữa DAO và Service.
 *
 * <p>Layer: Model
 *
 * <p>Module: 6
 *
 * <p>UC: UC28, UC30
 *
 * <p>BR: BR-02, BR-07, BR-10
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : FolioLineItem.java
 * MỞ FILE    : src/java/com/grandhaven/util/FolioCalculator.java
 * TÌM HÀM    : calculate
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author The Grand Haven Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp FolioLineItem ánh xạ dữ liệu bảng folio_line_item; các
//   field/getter/setter chưa tự ghi SQL.
public class FolioLineItem {
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioLineItem.java
    // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : summary
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private lineItemId kiểu int để giữ mã dòng phí. DAO
    // dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    //
    // --------------------------------------------------------------------------
    private int lineItemId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private folioId kiểu int để giữ mã hồ sơ chi phí
    //   (folio). DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int folioId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private chargeType kiểu String để giữ loại khoản
    //   phí. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String chargeType;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private description kiểu String để giữ nội dung mô
    //   tả khoản phí. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String description;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private amount kiểu BigDecimal để giữ số tiền. DAO
    //   dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private BigDecimal amount;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private chargeDate kiểu LocalDateTime để giữ thời
    //   điểm phát sinh khoản phí. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ
    //   hay lưu database.
    private LocalDateTime chargeDate;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private sourceModule kiểu String để giữ module phát
    //   sinh khoản phí. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String sourceModule;

    /**
     * Đọc trường lineItemId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường lineItemId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return lineItemId của đối tượng hiện tại
     */
    // [M5 3 - GIẢI THÍCH CODE] Getter getLineItemId trả mã dòng phí đang có trong đối tượng. Nó
    //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    public int getLineItemId() {
        // [M5 3 - GIẢI THÍCH CODE] Trả mã dòng phí đang giữ trong lineItemId cho bên gọi. Khi đây
        //   là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
        //   về để dựng phản hồi.
        return lineItemId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getLineItemId. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Gán trường lineItemId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường lineItemId của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param lineItemId mã dòng phí cần điều chỉnh
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setLineItemId nhận tham số lineItemId rồi gán vào trường
    // this.lineItemId (mã dòng phí). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
    // truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setLineItemId(int lineItemId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setLineItemId(int lineItemId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setLineItemId(int lineItemId) là setter cho lineItemId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setLineItemId và biến nhận/cấp giá trị lineItemId.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã dòng phí (lineItemId) vào trường this.lineItemId của đối
      // tượng hiện tại (mã dòng phí). this phân biệt field với tham số trùng tên.
      // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
        this.lineItemId = lineItemId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setLineItemId. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Trả về mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường folioId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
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
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getFolioId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getFolioId() {
        // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ chi phí (folio) đang giữ trong folioId cho bên gọi.
        //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
        //   liệu trả về để dựng phản hồi.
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
    // [M5 3 - GIẢI THÍCH CODE] Setter setFolioId nhận tham số folioId rồi gán vào trường
    // this.folioId (mã hồ sơ chi phí (folio)). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
    // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setFolioId(int folioId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ chi phí (folio) (folioId) vào trường this.folioId
      // của đối tượng hiện tại (mã hồ sơ chi phí (folio)). this phân biệt field với tham số
      // trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
        this.folioId = folioId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc trường chargeType của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường chargeType để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return chargeType của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getChargeType trả loại khoản phí đang có trong đối tượng. Nó
    // không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getChargeType()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getChargeType() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getChargeType() là getter cho chargeType.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
      // TÌM HÀM : calculate
      // CẦN CHỈ: câu gọi getChargeType và biến nhận/cấp giá trị chargeType.
      //
      // [M5 3 - GIẢI THÍCH CODE] Trả loại khoản phí đang giữ trong chargeType cho bên gọi. Khi
      // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
      // trả về để dựng phản hồi.
      //
      // --------------------------------------------------------------------------
        return chargeType;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getChargeType. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Gán trường chargeType của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường chargeType của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param chargeType dữ liệu chargeType dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setChargeType nhận tham số chargeType rồi gán vào trường
    // this.chargeType (loại khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
    // phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setChargeType(String chargeType)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setChargeType(String chargeType) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setChargeType(String chargeType) là setter cho chargeType.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setChargeType và biến nhận/cấp giá trị chargeType.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa loại khoản phí (chargeType) vào trường this.chargeType của
      // đối tượng hiện tại (loại khoản phí). this phân biệt field với tham số trùng tên.
      // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
        this.chargeType = chargeType;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setChargeType. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc trường description của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường description để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return description của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getDescription trả nội dung mô tả khoản phí đang có trong đối
    // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
    // đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getDescription()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getDescription() {
        // [M5 3 - GIẢI THÍCH CODE] Trả nội dung mô tả khoản phí đang giữ trong description cho bên
        //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
        //   dùng dữ liệu trả về để dựng phản hồi.
        return description;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getDescription. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Gán trường description của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường description của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param description dữ liệu description dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setDescription nhận tham số description rồi gán vào trường
    // this.description (nội dung mô tả khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần
    // lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setDescription(String description)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setDescription(String description) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setDescription(String description) là setter cho description.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setDescription và biến nhận/cấp giá trị description.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa nội dung mô tả khoản phí (description) vào trường
      // this.description của đối tượng hiện tại (nội dung mô tả khoản phí). this phân biệt
      // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      // database.
      //
      // --------------------------------------------------------------------------
        this.description = description;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setDescription. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Trả về số tiền của thao tác hoặc giao dịch đang xử lý.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường amount để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return số tiền của thao tác hoặc giao dịch đang xử lý
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getAmount trả số tiền đang có trong đối tượng. Nó không tự
    // SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getAmount()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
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
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
      // TÌM HÀM : calculate
      // CẦN CHỈ: câu gọi getAmount và biến nhận/cấp giá trị amount.
      //
      // [M5 3 - GIẢI THÍCH CODE] Trả số tiền đang giữ trong amount cho bên gọi. Khi đây là getter
      // Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
      // dựng phản hồi.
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
    // (số tiền). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng
    // đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setAmount(BigDecimal amount)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa số tiền (amount) vào trường this.amount của đối tượng hiện
      // tại (số tiền). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi
      // bộ nhớ Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
        this.amount = amount;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAmount. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc trường chargeDate của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường chargeDate để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return chargeDate của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getChargeDate trả thời điểm phát sinh khoản phí đang có trong
    // đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
    // trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getChargeDate()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDateTime getChargeDate() {
        // [M5 3 - GIẢI THÍCH CODE] Trả thời điểm phát sinh khoản phí đang giữ trong chargeDate cho
        //   bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
        //   dùng dữ liệu trả về để dựng phản hồi.
        return chargeDate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getChargeDate. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Gán trường chargeDate của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường chargeDate của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param chargeDate dữ liệu chargeDate dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setChargeDate nhận tham số chargeDate rồi gán vào trường
    // this.chargeDate (thời điểm phát sinh khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần
    // lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setChargeDate(LocalDateTime chargeDate)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setChargeDate(LocalDateTime chargeDate) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setChargeDate(LocalDateTime chargeDate) là setter cho chargeDate.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setChargeDate và biến nhận/cấp giá trị chargeDate.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa thời điểm phát sinh khoản phí (chargeDate) vào trường
      // this.chargeDate của đối tượng hiện tại (thời điểm phát sinh khoản phí). this phân biệt
      // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      // database.
      //
      // --------------------------------------------------------------------------
        this.chargeDate = chargeDate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setChargeDate. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc trường sourceModule của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường sourceModule để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return sourceModule của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getSourceModule trả module phát sinh khoản phí đang có trong
    // đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
    // trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: getSourceModule()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getSourceModule() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getSourceModule() là getter cho sourceModule.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
      // TÌM HÀM : calculate
      // CẦN CHỈ: câu gọi getSourceModule và biến nhận/cấp giá trị sourceModule.
      //
      // [M5 3 - GIẢI THÍCH CODE] Trả module phát sinh khoản phí đang giữ trong sourceModule cho
      // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
      // dùng dữ liệu trả về để dựng phản hồi.
      //
      // --------------------------------------------------------------------------
        return sourceModule;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getSourceModule. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Gán trường sourceModule của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường sourceModule của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param sourceModule dữ liệu sourceModule dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setSourceModule nhận tham số sourceModule rồi gán vào trường
    // this.sourceModule (module phát sinh khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần
    // lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/FolioLineItem.java
    // HÀM HIỆN TẠI: setSourceModule(String sourceModule)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : findByFolioId(Connection connection,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setSourceModule(String sourceModule) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setSourceModule(String sourceModule) là setter cho sourceModule.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
      // TÌM HÀM : findByFolioId
      // CẦN CHỈ: câu gọi setSourceModule và biến nhận/cấp giá trị sourceModule.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa module phát sinh khoản phí (sourceModule) vào trường
      // this.sourceModule của đối tượng hiện tại (module phát sinh khoản phí). this phân biệt
      // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      // database.
      //
      // --------------------------------------------------------------------------
        this.sourceModule = sourceModule;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setSourceModule. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp FolioLineItem.
}
