<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/invoice.jsp
    VAI TRÒ: View gửi form, nhận request attribute và render HTML.

    [M5 3 - GIẢI THÍCH CODE]

    CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
    BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
    dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.

    --------------------------------------------------------------------------
--%>
<%--
    [M5 - HƯỚNG DẪN TÌM CODE KHI BẢO VỆ]
    FILE       : web/views/checkout/invoice.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm Look up invoice; Xác nhận hóa đơn với khách; openPaymentModal.
    M5 1       : Đọc để nói luồng chính.
    M5 2       : Đọc để nói luồng phụ và validate.
    M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
    M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
    CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
--%>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Cấu hình JSP trả nội dung HTML với UTF-8 để tên khách, nhận xét và thông báo tiếng Việt hiển
    thị đúng. Đây là cấu hình khi server biên dịch/dựng trang, không phải nút thao tác nghiệp vụ.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Nạp thư viện JSTL fmt để định dạng tiền và tỷ lệ khi hiển thị. JSP dùng các tag này đọc dữ liệu
    do Servlet truyền, thay cho viết Java/SQL trực tiếp trong trang.
--%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Nạp thư viện JSTL fmt để định dạng tiền và tỷ lệ khi hiển thị. JSP dùng các tag này đọc dữ liệu
    do Servlet truyền, thay cho viết Java/SQL trực tiếp trong trang.
--%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử HTML. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Khai báo HTML5 để trình duyệt hiển thị theo chế độ chuẩn.
--%>
<!DOCTYPE html>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử html. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. JSP lấy giá trị empty sessionScope.lang ? 'en' : sessionScope.lang trong dữ liệu trang
    khi dựng HTML. GenerateInvoiceServlet gắn invoice sau khi tra folio.
--%>
<html lang="${empty sessionScope.lang ? 'en' : sessionScope.lang}">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử head. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Mở phần khai báo tài nguyên.
--%>
<head>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử meta. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Đặt UTF-8 cho HTML.
    --%>
    <meta charset="UTF-8">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử meta. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Thiết lập vùng nhìn theo chiều rộng thiết bị để giao diện co giãn.
    --%>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử title. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này.
    --%>
    <title>Hóa Đơn Tổng Hợp Trả Phòng — The Grand Haven</title>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/styles.css để trình duyệt áp dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/checkout-reception.css?v=20261103 để trình duyệt áp
        dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout-reception.css?v=20261103">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ head, kết thúc phần cấu hình và tài nguyên HTML. Các thẻ mở bên trên xác định phạm vi
    dữ liệu và bố cục của phần này.
--%>
</head>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử body. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Mở phần nội dung người dùng thấy với lớp CSS reception-experience checkout-page.
--%>
<body class="reception-experience checkout-page">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP rcActive bằng checkout. Các tag và phần bố cục phía sau dùng biến này trong lần
    dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="rcActive" value="checkout"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP rcCrumb bằng Checkout & Invoice. Các tag và phần bố cục phía sau dùng biến này
    trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="rcCrumb" value="Checkout & Invoice"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/reception/fragments/rc-top.jspf vào trang khi JSP được biên dịch.
    Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/reception/fragments/rc-top.jspf" %>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Mở nhóm bố cục của màn hình class='checkout-workspace'. Các biểu thức EL/JSTL bên trong sẽ điền
    dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
    giao diện.
--%>
<div class="checkout-workspace">

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở nhóm bố cục của màn hình class='rc-head checkout-heading'. Các biểu thức EL/JSTL bên
        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
        JavaScript tìm để xử lý giao diện.
    --%>
    <div class="rc-head checkout-heading">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server
            dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
        --%>
        <div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='rc-eyebrow'. Các biểu thức EL/JSTL bên
                trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <p class="rc-eyebrow">Reception operations</p>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h1. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h1>Checkout &amp; Invoice</h1>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='rc-lede'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <p class="rc-lede">Review charges, confirm the balance and complete the guest departure.</p>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='rc-head-tools'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="rc-head-tools">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: hóa đơn tổng hợp của phòng (invoice) đã có dữ liệu. Đúng thì
                server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện
                hiển thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${not empty invoice}">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng class='checkout-folio-chip'. Các biểu thức
                    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                    còn id có thể được JavaScript tìm để xử lý giao diện.
                --%>
                <span class="checkout-folio-chip">Folio <strong>#<c:out value="${invoice.folioId}"/></strong></span>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
                tiếp tục được dựng theo những điều kiện riêng của nó.
            --%>
            </c:if>
            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                [M5 3 - GIẢI THÍCH CODE]

                Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/reception/dashboard.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : invoice.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/booking/ReceptionDashboardServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/reception/dashboard">Reception dashboard &rarr;</a>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
        liệu và bố cục của phần này.
    --%>
    </div>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở phần chức năng trên trang class='card checkout-lookup'. Các biểu thức EL/JSTL bên trong
        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
        tìm để xử lý giao diện.
    --%>
    <section class="card checkout-lookup" aria-label="Invoice lookup">
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Form này gom các trường có name và gửi bằng GET tới
            ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit trong form mới gửi
            yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham số rồi kiểm
            tra lại trước khi gọi Service.
        --%>
        <form action="${pageContext.request.contextPath}/checkout/invoice" method="GET" class="checkout-lookup-form">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='checkout-lookup-field'. Các biểu thức EL/JSTL
                bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                được JavaScript tìm để xử lý giao diện.
            --%>
            <div class="checkout-lookup-field">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhãn cho ô nhập roomBookingId. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <label for="roomBookingId">Room booking ID</label>
                <%--
                    [M5 2 - LUỒNG PHỤ]

                    UC21: Validate — type=number, required và min=1 yêu cầu trình duyệt nhận mã
                    phòng dạng số, có nhập và từ 1 trở lên. Khi form được gửi,
                    GenerateInvoiceServlet.doGet chuyển chuỗi sang số; CheckoutServiceImpl.summary
                    kiểm tra phòng và folio tồn tại. Mở tiếp hai hàm này để giải thích kiểm tra
                    backend.

                    [M5 3 - GIẢI THÍCH CODE]

                    Khai báo ô nhập/lựa chọn roomBookingId để gửi mã của từng phòng đặt trong form.
                    Giá trị ban đầu là <c:out value='${invoice.roomBookingId}'/>. Trình duyệt kiểm
                    bắt buộc nhập, min=1 trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                --%>
                <input type="number" id="roomBookingId" name="roomBookingId" class="form-control"
                       value="<c:out value='${invoice.roomBookingId}'/>" required min="1" inputmode="numeric"
                       aria-describedby="checkoutLookupHint" placeholder="e.g. 14"/>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Nút demo Look up invoice. Em bấm Look up invoice để tra hồ sơ theo roomBookingId. Hệ
                thống đọc folio, các dòng phí và Payment, tính tổng phí trừ tiền đã trả, rồi hiện
                hóa đơn cùng Balance Due.

                [M5 2 - LUỒNG PHỤ]

                Mã phòng không chuyển thành số hoặc không có phòng/folio thì doGet hiện
                errorMessage. Dịch vụ đang vướng tạo cảnh báo và điều kiện chặn trên hóa đơn.

                [M5 3 - GIẢI THÍCH CODE]

                Bấm nút gửi GET tới ${pageContext.request.contextPath}/checkout/invoice, kèm
                roomBookingId. GenerateInvoiceServlet.doGet đọc roomBookingId, gọi Service và
                forward về invoice.jsp với dữ liệu invoice; vì vậy trang hóa đơn được tải lại đúng
                phòng vừa tra.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : invoice.jsp / nút Look up invoice
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <%--
                --------------------------------------------------------------------------
                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                NÚT DEMO  : Look up invoice
                ĐANG XEM  : web/views/checkout/invoice.jsp
                REQUEST   : GET ${pageContext.request.contextPath}/checkout/invoice
                SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
                SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
                SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
                DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                TÌM HÀM   : findByRoomBookingId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByRoomBookingId(int roomBookingId)
                - findByRoomBookingId(Connection conn,int roomBookingId)
                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                TÌM HÀM   : findByRoomBookingId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByRoomBookingId(int roomBookingId)
                - findByRoomBookingId(Connection conn,int roomBookingId)
                DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioLineItemDao.java
                TÌM HÀM   : findByFolioId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByFolioId(Connection connection,int folioId)
                - findByFolioId(int folioId)
                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
                TÌM HÀM   : findByFolioId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByFolioId(int folioId)
                - findByFolioId(Connection connection,int folioId)
                DAO / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
                TÌM HÀM   : findByFolioId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByFolioId(int folioId)
                - findByFolioId(java.sql.Connection conn,int folioId)
                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
                TÌM HÀM   : findByFolioId
                CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                - findByFolioId(int folioId)
                - findByFolioId(java.sql.Connection conn,int folioId)
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Folio.java
                TÌM HÀM   : getFolioId()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/FolioLineItem.java
                TÌM HÀM   : getAmount()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Payment.java
                TÌM HÀM   : getPaymentStatus()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
                TÌM HÀM   : getBalanceDue()
                KẾT QUẢ   : summary() → FolioCalculator.calculate() → GenerateInvoiceServlet.doGet → invoice.jsp, tìm invoice.balanceDue
                CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                --------------------------------------------------------------------------
            --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Look up invoice

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: GET ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước nút:
    roomBookingId.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: summary() → FolioCalculator.calculate() → GenerateInvoiceServlet.doGet →
    invoice.jsp, tìm invoice.balanceDue
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doGet
    NHÁNH ĐANG DEMO: CheckoutService.generateConsolidatedInvoice ->
    CheckoutServiceImpl.generateConsolidatedInvoice. Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải
    thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Look up invoice <span aria-hidden="true">&rarr;</span></button>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các thẻ mở bên
            trên xác định phạm vi dữ liệu và bố cục của phần này.
        --%>
        </form>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn id='checkoutLookupHint' class='checkout-lookup-hint'.
            Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
            CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
        --%>
        <p id="checkoutLookupHint" class="checkout-lookup-hint">Use the room booking ID from the guest stay, not the GH booking code.</p>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ section, kết thúc phần nội dung của màn hình. Các thẻ mở bên trên xác định phạm vi
        dữ liệu và bố cục của phần này.
    --%>
    </section>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL đánh giá test ở server và chỉ dựng nội dung khối khi điều kiện đúng.
    --%>
    <!-- Thông báo kết quả / lỗi -->
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: thông báo lỗi hiển thị trên trang (errorMessage) đã có dữ liệu. Đúng
        thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển
        thị; backend vẫn kiểm tra lại khi nhận request.
    --%>
    <c:if test="${not empty errorMessage}">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='alert alert-danger'. Các biểu thức EL/JSTL bên trong
            sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <div class="alert alert-danger">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển thị
                thông báo lỗi từ Servlet bằng c:out để escape ký tự HTML.
            --%>
            <strong>Lưu ý:</strong> <c:out value="${errorMessage}"/>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: thông báo thao tác thành công (successMessage) đã có dữ liệu. Đúng thì
        server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị;
        backend vẫn kiểm tra lại khi nhận request.
    --%>
    <c:if test="${not empty successMessage}">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='alert alert-success'. Các biểu thức EL/JSTL bên
            trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <div class="alert alert-success">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển thị
                thông báo thành công từ Servlet bằng c:out để escape ký tự HTML.
            --%>
            <strong>Thành công:</strong> <c:out value="${successMessage}"/>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: (hóa đơn tổng hợp của phòng (invoice) chưa có dữ liệu hoặc danh sách
        rỗng) và (thông báo lỗi hiển thị trên trang (errorMessage) chưa có dữ liệu hoặc danh sách
        rỗng). Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều
        kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
    --%>
    <c:if test="${empty invoice and empty errorMessage}">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở phần chức năng trên trang class='card checkout-empty'. Các biểu thức EL/JSTL bên
            trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <section class="card checkout-empty">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='checkout-empty-icon'. Các biểu thức EL/JSTL bên
                trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="checkout-empty-icon" aria-hidden="true">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử svg. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này.
                --%>
                <svg viewBox="0 0 32 32"><path d="M9 4h11l5 5v19H7V4h2zM20 4v6h5M11 15h10M11 20h10M11 25h6"/></svg>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h2. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h2>Your next checkout starts here</h2>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                lý giao diện.
            --%>
            <p>Enter a room booking ID above to review the folio and prepare the final invoice.</p>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='checkout-steps'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="checkout-steps">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='checkout-step'. Các biểu thức EL/JSTL bên
                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                    được JavaScript tìm để xử lý giao diện.
                --%>
                <div class="checkout-step"><span class="checkout-step-number">1</span><div><strong>Review the folio</strong><p>Check the stay, extra services and payments already received.</p></div></div>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='checkout-step'. Các biểu thức EL/JSTL bên
                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                    được JavaScript tìm để xử lý giao diện.
                --%>
                <div class="checkout-step"><span class="checkout-step-number">2</span><div><strong>Confirm the balance</strong><p>Complete outstanding services, then confirm the invoice with the guest.</p></div></div>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='checkout-step'. Các biểu thức EL/JSTL bên
                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                    được JavaScript tìm để xử lý giao diện.
                --%>
                <div class="checkout-step"><span class="checkout-step-number">3</span><div><strong>Complete departure</strong><p>Settle the remaining balance and hand the villa over to housekeeping.</p></div></div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ section, kết thúc phần nội dung của màn hình. Các thẻ mở bên trên xác định
            phạm vi dữ liệu và bố cục của phần này.
        --%>
        </section>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL đánh giá test ở server và chỉ dựng nội dung khối khi điều kiện đúng.
    --%>
    <!-- BR-02 Warning -->
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: (hóa đơn tổng hợp của phòng (invoice) đã có dữ liệu) và (kết quả kiểm
        tra trạng thái phòng và dịch vụ để xác định có thể trả phòng (invoice.canCheckout) là
        false). Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là
        điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
    --%>
    <c:if test="${not empty invoice and not invoice.canCheckout}">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='alert alert-danger'. Các biểu thức EL/JSTL bên trong
            sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <div class="alert alert-danger">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dòng 1 của khối code: Dựng phần tử strong. class/id nối với CSS hoặc JavaScript;
                nội dung trong thẻ được dựng tại vị trí này. Dòng 2 của khối code: JSTL đánh giá
                test ở server và chỉ dựng nội dung khối khi điều kiện đúng.
            --%>
            <strong>Ràng buộc BR-02:</strong> Không thể hoàn tất trả phòng vì vẫn còn
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: cờ báo dịch vụ Spa còn vướng điều kiện trả phòng
                (invoice.hasPendingSpa) thỏa điều kiện trong test. Đúng thì server dựng nội dung
                trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn
                kiểm tra lại khi nhận request.
            --%>
            <c:if test="${invoice.hasPendingSpa}">ca Spa chưa hoàn tất</c:if>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: (cờ báo dịch vụ Spa còn vướng điều kiện trả phòng
                (invoice.hasPendingSpa) thỏa điều kiện trong test) và (cờ báo đơn ăn uống còn vướng
                điều kiện trả phòng (invoice.hasPendingFb) thỏa điều kiện trong test). Đúng thì
                server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện
                hiển thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${invoice.hasPendingSpa and invoice.hasPendingFb}"> và </c:if>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: cờ báo đơn ăn uống còn vướng điều kiện trả phòng
                (invoice.hasPendingFb) thỏa điều kiện trong test. Đúng thì server dựng nội dung
                trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn
                kiểm tra lại khi nhận request.
            --%>
            <c:if test="${invoice.hasPendingFb}">đơn F&B chưa giao xong hoặc chưa thanh toán</c:if>.
            Vui lòng kiểm tra và hoàn tất các đơn dịch vụ trước khi quyết toán.
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: (cờ báo dịch vụ Spa còn vướng điều kiện trả phòng
                (invoice.hasPendingSpa) thỏa điều kiện trong test) và (vai trò cần kiểm tra
                (sessionScope.role) bằng 'Receptionist'). Đúng thì server dựng nội dung trong khối;
                sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại
                khi nhận request.
            --%>
            <c:if test="${invoice.hasPendingSpa and sessionScope.role eq 'Receptionist'}">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới
                    ${pageContext.request.contextPath}/spa/reception/stay?roomBookingId=${invoice.roomBookingId}.
                    Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                    request mới được Servlet của URL đó xử lý.
                --%>
                <a href="${pageContext.request.contextPath}/spa/reception/stay?roomBookingId=${invoice.roomBookingId}"
                   style="font-weight: 700; text-decoration: underline;">Xem các ca Spa của phòng này &rarr;</a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
                tiếp tục được dựng theo những điều kiện riêng của nó.
            --%>
            </c:if>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: hóa đơn tổng hợp của phòng (invoice) đã có dữ liệu. Đúng thì server
        dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend
        vẫn kiểm tra lại khi nhận request.
    --%>
    <c:if test="${not empty invoice}">
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
            tại vị trí này.
        --%>
        <!-- Thông tin kỳ lưu trú -->

        <div class="card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='card-header'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="card-header">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span>Thông tin lưu trú & Villa</span>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng
                    đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết
                    định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                --%>
                <c:choose>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện: trạng thái hồ sơ chi phí (invoice.folioStatus) bằng
                        'Paid'. Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi
                        HTML. Trong c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là điều
                        kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                    --%>
                    <c:when test="${invoice.folioStatus.dbValue eq 'Paid'}">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở đoạn nội dung ngắn trong dòng class='badge badge-status-paid'. Các
                            biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang;
                            class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                            diện.
                        --%>
                        <span class="badge badge-status-paid">ĐÃ THANH TOÁN (PAID)</span>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội
                        dung trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh
                        when đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm
                        tra lại khi nhận request.
                    --%>
                    </c:when>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện: trạng thái hồ sơ chi phí (invoice.folioStatus) bằng
                        'Finalized'. Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này
                        khỏi HTML. Trong c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là
                        điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                    --%>
                    <c:when test="${invoice.folioStatus.dbValue eq 'Finalized'}">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở đoạn nội dung ngắn trong dòng class='badge badge-status-finalized'.
                            Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang;
                            class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                            diện.
                        --%>
                        <span class="badge badge-status-finalized">ĐÃ CHỐT SỔ (FINALIZED)</span>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội
                        dung trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh
                        when đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm
                        tra lại khi nhận request.
                    --%>
                    </c:when>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                        phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                    --%>
                    <c:otherwise>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở đoạn nội dung ngắn trong dòng class='badge badge-status-open'. Các
                            biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang;
                            class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                            diện.
                        --%>
                        <span class="badge badge-status-open">ĐANG MỞ (OPEN)</span>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                        phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                    --%>
                    </c:otherwise>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng
                    đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết
                    định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                --%>
                </c:choose>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='card-body'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="card-body">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='meta-grid'. Các biểu thức EL/JSTL bên trong
                    sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                    JavaScript tìm để xử lý giao diện.
                --%>
                <div class="meta-grid">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='meta-item'. Các biểu thức EL/JSTL bên
                        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                        thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="meta-item">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Số Villa</label>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị số villa đã gán cho phòng đặt bằng c:out để escape ký tự
                            HTML.
                        --%>
                        <strong><c:out value="${invoice.villaNumber}"/></strong>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='meta-item'. Các biểu thức EL/JSTL bên
                        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                        thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="meta-item">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Mã Đặt Phòng (Booking)</label>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị giá trị invoice.bookingId trong dữ liệu trang bằng c:out
                            để escape ký tự HTML.
                        --%>
                        <strong>#<c:out value="${invoice.bookingId}"/></strong>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='meta-item'. Các biểu thức EL/JSTL bên
                        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                        thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="meta-item">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Ngày Check-in</label>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị ngày nhận phòng lấy từ dữ liệu kỳ lưu trú bằng c:out để
                            escape ký tự HTML.
                        --%>
                        <strong><c:out value="${invoice.checkInDate}"/></strong>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='meta-item'. Các biểu thức EL/JSTL bên
                        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                        thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="meta-item">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Ngày Check-out</label>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị ngày trả phòng theo dữ liệu kỳ lưu trú bằng c:out để
                            escape ký tự HTML.
                        --%>
                        <strong><c:out value="${invoice.checkOutDate}"/></strong>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
            tại vị trí này.
        --%>
        <!-- Chi tiết các dòng chi phí (Folio Line Items) -->

        <div class="card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='card-header'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="card-header">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span>Chi tiết dịch vụ phát sinh (Folio Line Items)</span>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='card-body'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="card-body" style="padding: 0;">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='table-responsive'. Các biểu thức EL/JSTL bên
                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                    được JavaScript tìm để xử lý giao diện.
                --%>
                <div class="table-responsive">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở bảng thông tin hóa đơn hoặc báo cáo. Các biểu thức EL/JSTL bên trong sẽ
                        điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <table>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Dựng phần tử thead. class/id nối với CSS hoặc JavaScript; nội dung
                            trong thẻ được dựng tại vị trí này. Nhóm dòng tên các cột ở đầu bảng.
                        --%>
                        <thead>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                                liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                                JavaScript tìm để xử lý giao diện.
                            --%>
                            <tr>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ
                                    điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                    có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <th>#</th>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ
                                    điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                    có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <th>Hạng mục</th>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ
                                    điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                    có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <th>Mô tả chi tiết</th>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ
                                    điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                    có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <th>Nguồn</th>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở tiêu đề cột của bảng class='amount-col'. Các biểu thức
                                    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class
                                    dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                                    diện.
                                --%>
                                <th class="amount-col">Số tiền (VND)</th>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên xác
                                định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </tr>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ hoặc khối thead đã mở, kết thúc phạm vi nội dung tương ứng.
                        --%>
                        </thead>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Dựng phần tử tbody. class/id nối với CSS hoặc JavaScript; nội dung
                            trong thẻ được dựng tại vị trí này. Nhóm thân bảng chứa các dòng lấy từ
                            dữ liệu trả về.
                        --%>
                        <tbody>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Lấy danh sách danh sách các dòng phí thuộc hồ sơ
                                (invoice.lineItems) rồi lần lượt gán mỗi phần tử vào biến item. Các
                                biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng phí, payment
                                hoặc số liệu báo cáo; vòng lặp không tự chạy SQL.
                            --%>
                            <%--
                                --------------------------------------------------------------------
                                ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                                --------------------------------------------------------------------

                                [M5 3 - GIẢI THÍCH CODE]

                                ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Danh sách dòng phí
                                FolioLineItemDaoImpl.findByFolioId trả List Model -> DTO invoice.lineItems. c:forEach duyệt từng
                                item; EL getter lấy type/description/amount để tạo HTML. JSP không SELECT database.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                                các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                                --------------------------------------------------------------------
                            --%>
                            <c:forEach items="${invoice.lineItems}" var="item" varStatus="loop">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền
                                    dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                                    thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <tr>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong
                                        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                                        còn id có thể được JavaScript tìm để xử lý giao diện.
                                    --%>
                                    <td><c:out value="${loop.index + 1}"/></td>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong
                                        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                                        còn id có thể được JavaScript tìm để xử lý giao diện.
                                    --%>
                                    <td><strong><c:out value="${item.chargeType}"/></strong></td>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong
                                        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                                        còn id có thể được JavaScript tìm để xử lý giao diện.
                                    --%>
                                    <td><c:out value="${item.description}"/></td>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong
                                        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                                        còn id có thể được JavaScript tìm để xử lý giao diện.
                                    --%>
                                    <td><span class="badge badge-module"><c:out value="${item.sourceModule}"/></span></td>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng class='amount-col'. Các biểu thức
                                        EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang;
                                        class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                                        lý giao diện.
                                    --%>
                                    <td class="amount-col">
                                        <%--
                                            [M5 3 - GIẢI THÍCH CODE]

                                            Đọc số tiền (item.amount) và định dạng theo '#,##0'.
                                            Đây là bước trình bày số tiền hoặc tỷ lệ; giá trị
                                            nghiệp vụ đã được Java tính trước và tag này không cập
                                            nhật database.
                                        --%>
                                        <fmt:formatNumber value="${item.amount}" pattern="#,##0"/> VNĐ
                                    </td>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên
                                    xác định phạm vi dữ liệu và bố cục của phần này.
                                --%>
                                </tr>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này
                                cho từng phần tử còn lại, tạo các hàng HTML trước khi gửi về trình
                                duyệt.
                            --%>
                            </c:forEach>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                JSTL xét điều kiện: danh sách các dòng phí thuộc hồ sơ
                                (invoice.lineItems) chưa có dữ liệu hoặc danh sách rỗng. Đúng thì
                                server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây
                                là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                            --%>
                            <c:if test="${empty invoice.lineItems}">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền
                                    dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                                    thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <tr>
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong
                                        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                                        còn id có thể được JavaScript tìm để xử lý giao diện.
                                    --%>
                                    <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 20px;">
                                        <%--
                                            [M5 3 - GIẢI THÍCH CODE]

                                            Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở
                                            tại vị trí này của trang.
                                        --%>
                                        Gói lưu trú chuẩn (chưa có phát sinh ngoài gói).
                                    <%--
                                        [M5 3 - GIẢI THÍCH CODE]

                                        Đóng thẻ td, kết thúc một ô dữ liệu. Các thẻ mở bên trên
                                        xác định phạm vi dữ liệu và bố cục của phần này.
                                    --%>
                                    </td>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên
                                    xác định phạm vi dữ liệu và bố cục của phần này.
                                --%>
                                </tr>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội
                                dung sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của
                                nó.
                            --%>
                            </c:if>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ hoặc khối tbody đã mở, kết thúc phạm vi nội dung tương ứng.
                        --%>
                        </tbody>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ table, kết thúc bảng kết quả hiển thị. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </table>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                    khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
                    xử lý giao diện.
                --%>
                <div style="padding: 24px;">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='summary-box'. Các biểu thức EL/JSTL bên
                        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                        thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="summary-box">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức EL/JSTL
                            bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                            còn id có thể được JavaScript tìm để xử lý giao diện.
                        --%>
                        <div class="summary-row">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span>Chi phí gói nghỉ dưỡng (M2):</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span><fmt:formatNumber value="${invoice.totalPackageCost}" pattern="#,##0"/> VNĐ</span>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên
                            xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: tổng phí Spa phát sinh (invoice.totalExtraSpa) lớn
                            hơn 0. Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này
                            khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận
                            request.
                        --%>
                        <c:if test="${invoice.totalExtraSpa > 0}">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức
                                EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                                cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="summary-row">

                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>Phát sinh dịch vụ Spa (M3):</span>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span><fmt:formatNumber value="${invoice.totalExtraSpa}" pattern="#,##0"/> VNĐ</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung
                            sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                        --%>
                        </c:if>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: tổng phí ăn uống phát sinh (invoice.totalExtraFb)
                            lớn hơn 0. Đúng thì server dựng nội dung trong khối; sai thì bỏ khối
                            này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                            nhận request.
                        --%>
                        <c:if test="${invoice.totalExtraFb > 0}">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức
                                EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                                cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="summary-row">

                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>Phát sinh dịch vụ ẩm thực F&B (M4):</span>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span><fmt:formatNumber value="${invoice.totalExtraFb}" pattern="#,##0"/> VNĐ</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung
                            sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                        --%>
                        </c:if>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: tổng phí minibar (invoice.totalMinibar) lớn hơn 0.
                            Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi
                            HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận
                            request.
                        --%>
                        <c:if test="${invoice.totalMinibar > 0}">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức
                                EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                                cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="summary-row">

                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>Tiêu dùng Minibar (M6):</span>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span><fmt:formatNumber value="${invoice.totalMinibar}" pattern="#,##0"/> VNĐ</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung
                            sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                        --%>
                        </c:if>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: tổng phí giặt ủi (invoice.totalLaundry) lớn hơn 0.
                            Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi
                            HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận
                            request.
                        --%>
                        <c:if test="${invoice.totalLaundry > 0}">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức
                                EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                                cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="summary-row">

                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>Dịch vụ giặt ủi (M6):</span>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span><fmt:formatNumber value="${invoice.totalLaundry}" pattern="#,##0"/> VNĐ</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung
                            sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                        --%>
                        </c:if>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhóm bố cục của màn hình class='summary-row total'. Các biểu thức
                            EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                            CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                        --%>
                        <div class="summary-row total">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span>Tổng chi phí (Total Charges):</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span><fmt:formatNumber value="${invoice.totalCharges}" pattern="#,##0"/> VNĐ</span>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên
                            xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </div>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức EL/JSTL
                            bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                            còn id có thể được JavaScript tìm để xử lý giao diện.
                        --%>
                        <div class="summary-row">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span>Tiền đặt cọc đã thanh toán (Deposit):</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span>- <fmt:formatNumber value="${invoice.depositPaid}" pattern="#,##0"/> VNĐ</span>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên
                            xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: tổng tiền đã trả tại nơi sử dụng dịch vụ
                            (invoice.pointOfUsePaid) lớn hơn 0. Đúng thì server dựng nội dung trong
                            khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend
                            vẫn kiểm tra lại khi nhận request.
                        --%>
                        <c:if test="${invoice.pointOfUsePaid > 0}">

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='summary-row'. Các biểu thức
                                EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                                cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="summary-row">

                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>Đã thanh toán tại chỗ (Point of Use):</span>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên
                                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                                    CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                                --%>
                                <span>- <fmt:formatNumber value="${invoice.pointOfUsePaid}" pattern="#,##0"/> VNĐ</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung
                            sau thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                        --%>
                        </c:if>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhóm bố cục của màn hình class='summary-row balance'. Các biểu thức
                            EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                            CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                        --%>
                        <div class="summary-row balance">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span>SỐ DƯ CẦN THANH TOÁN (BALANCE DUE):</span>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong
                                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                                có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <span><%--
                                --------------------------------------------------------------------
                                ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                                --------------------------------------------------------------------

                                [M5 3 - GIẢI THÍCH CODE]

                                ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Balance Due hiển thị
                                CheckoutDao/DAOImpl đọc folio, line items, payments -> FolioCalculator.calculate
                                setBalanceDue(totalCharges-paid) -> FolioSummaryResponse -> GenerateInvoiceServlet.doGet
                                setAttribute invoice -> forward invoice.jsp. EL invoice.balanceDue đọc getBalanceDue,
                                fmt:formatNumber chỉ định dạng số, không tính/ghi tiền.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                                các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                                --------------------------------------------------------------------
                            --%>
                            <fmt:formatNumber value="${invoice.balanceDue}" pattern="#,##0"/> VNĐ</span>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên
                            xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </div>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
            tại vị trí này.
        --%>
        <!-- Hành động Check-Out & Quyết toán -->

        <div class="actions-panel">
            <%--
                --------------------------------------------------------------------------
                [M5 3 - GIẢI THÍCH CODE]

                Bấm nút gọi window.print của trình duyệt để mở hộp in hóa đơn đang hiển thị. Đây là
                thao tác phía trình duyệt, không gọi Service thu tiền.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : invoice.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <%--
                --------------------------------------------------------------------------
                ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                --------------------------------------------------------------------------

                [M5 1 - LUỒNG CHÍNH]

                ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: In hóa đơn

                [M5 3 - GIẢI THÍCH CODE]

                window.print() mở hộp in của trình duyệt cho trang hiện tại. Không gọi Servlet/Service/DAO mới và
                không thay đổi hóa đơn.

                --------------------------------------------------------------------------
            --%>
            <button class="btn btn-secondary" onclick="window.print();">In hóa đơn</button>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng đầu
                tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết định
                hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
            --%>
            <c:choose>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: trạng thái hồ sơ chi phí (invoice.folioStatus) bằng 'Paid'.
                    Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Trong
                    c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là điều kiện hiển thị;
                    backend vẫn kiểm tra lại khi nhận request.
                --%>
                <c:when test="${invoice.folioStatus.dbValue eq 'Paid'}">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở đoạn nội dung ngắn trong dòng class='badge badge-status-paid'. Các biểu
                        thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng
                        cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <span class="badge badge-status-paid" style="font-size: 14px; padding: 12px 20px;">Đã hoàn tất trả phòng & quyết toán</span>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện: (mã tài khoản (sessionScope.accountId) đã có dữ liệu)
                        và (vai trò cần kiểm tra (sessionScope.role) bằng 'Guest'). Đúng thì server
                        dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện
                        hiển thị; backend vẫn kiểm tra lại khi nhận request.
                    --%>
                    <c:if test="${not empty sessionScope.accountId and sessionScope.role eq 'Guest'}">
                        <%--
                            ------------------------------------------------------------------------
                            [M5 1 - LUỒNG CHÍNH]

                            Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                            [M5 3 - GIẢI THÍCH CODE]

                            Liên kết đưa trình duyệt tới
                            ${pageContext.request.contextPath}/checkout/review?bookingId=${invoice.bookingId}.
                            Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo
                            cần mở; request mới được Servlet của URL đó xử lý.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                            TÌM HÀM    : doGet
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                            forward/redirect ở nhánh đang demo
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <a href="${pageContext.request.contextPath}/checkout/review?bookingId=${invoice.bookingId}" class="btn btn-gold">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí
                                này của trang.
                            --%>
                            Đánh giá kỳ nghỉ
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên
                            trên xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </a>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau
                        thẻ đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                    --%>
                    </c:if>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội dung
                    trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu
                    tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                    nhận request.
                --%>
                </c:when>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát
                    (invoice.gatewayPending) thỏa điều kiện trong test. Đúng thì server dựng nội
                    dung trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when
                    đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại
                    khi nhận request.
                --%>
                <c:when test="${invoice.gatewayPending}">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='alert alert-danger'. Các biểu thức
                        EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho
                        CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="alert alert-danger">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ
                            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                            được JavaScript tìm để xử lý giao diện.
                        --%>
                        <p>Đang có giao dịch chờ xác nhận. Nếu chưa thanh toán, xem mục Thanh toán lại bên dưới.</p>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 1 - LUỒNG CHÍNH]

                            Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                            [M5 3 - GIẢI THÍCH CODE]

                            Liên kết đưa trình duyệt tới #checkout-payment-retry. Các giá trị trong
                            query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở; request mới
                            được Servlet của URL đó xử lý.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                            forward/redirect ở nhánh đang demo
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <a href="#checkout-payment-retry" class="btn btn-secondary">Kiểm tra và thanh toán lại</a>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội dung
                    trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu
                    tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                    nhận request.
                --%>
                </c:when>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có
                    thể trả phòng (invoice.canCheckout) là false. Đúng thì server dựng nội dung
                    trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu
                    tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                    nhận request.
                --%>
                <c:when test="${not invoice.canCheckout}">
                    <%--
                        --------------------------------------------------------------------------
                        [M5 3 - GIẢI THÍCH CODE]

                        Nút submit gửi các trường của form bao quanh đến action và method của form.
                        Servlet chọn nhánh theo URL và tham số action nếu có; kết quả chỉ được hiển
                        thị sau khi server kiểm tra và phản hồi.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : invoice.jsp
                        MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                        TÌM HÀM    : summary
                        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                        CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các
                        câu lệnh dưới M5 3
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <button class="btn btn-disabled" disabled title="Bị chặn bởi quy tắc BR-02">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này
                            của trang.
                        --%>
                        Bị chặn bởi đơn chưa hoàn tất
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ button, kết thúc nhãn và nội dung của nút thao tác. Các thẻ mở bên
                        trên xác định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </button>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội dung
                    trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu
                    tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                    nhận request.
                --%>
                </c:when>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: trạng thái hồ sơ chi phí (invoice.folioStatus) bằng 'Open'.
                    Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Trong
                    c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là điều kiện hiển thị;
                    backend vẫn kiểm tra lại khi nhận request.
                --%>
                <c:when test="${invoice.folioStatus.dbValue eq 'Open'}">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Form này gom các trường có name và gửi bằng POST tới
                        ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit trong
                        form mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo
                        đúng tên tham số rồi kiểm tra lại trước khi gọi Service.
                    --%>
                    <form action="${pageContext.request.contextPath}/checkout/invoice" method="POST">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá
                            trị ban đầu là sessionScope.checkoutCsrf. Người dùng không nhập trực
                            tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong
                            form. Giá trị ban đầu là mã của từng phòng đặt (invoice.roomBookingId).
                            Người dùng không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ
                            liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 1 - LUỒNG CHÍNH]

                            Khi em bấm xác nhận hóa đơn và chốt số dư, form POST gửi mã phòng và
                            action=finalize. GenerateInvoiceServlet.doPost gọi
                            CheckoutServiceImpl.finalizeInvoice để kiểm tra điều kiện và lưu trạng
                            thái Finalized. Sau đó Servlet redirect để đọc lại hóa đơn. Trạng thái
                            mới quyết định bước thanh toán được hiển thị trên trang.

                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn action để gửi loại thao tác trong nhật ký trong form.
                            Giá trị ban đầu là finalize. Người dùng không nhập trực tiếp, nhưng
                            backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                            forward/redirect ở nhánh đang demo
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <input type="hidden" name="action" value="finalize"/>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 1 - LUỒNG CHÍNH]

                            Nút demo Xác nhận hóa đơn với khách & chốt số dư (Confirm invoice with
                            guest & finalize balance). Em đối chiếu chi phí với khách và bấm xác
                            nhận hóa đơn để chốt số dư. Hệ thống kiểm tra điều kiện rồi lưu Folio
                            Finalized. Trang tải lại để hiện trạng thái và bước quyết toán.

                            [M5 2 - LUỒNG PHỤ]

                            Chưa đủ điều kiện phòng/dịch vụ, folio đã chốt hoặc còn giao dịch vướng
                            thì Service báo lỗi. doPost đưa checkoutError về invoice.jsp để lễ tân
                            kiểm tra.

                            [M5 3 - GIẢI THÍCH CODE]

                            Bấm nút gửi POST tới
                            ${pageContext.request.contextPath}/checkout/invoice, kèm csrfToken,
                            roomBookingId, action. GenerateInvoiceServlet.doPost đọc action=finalize
                            chọn finalizeInvoice để chốt snapshot và số dư. Hợp lệ thì folio thành
                            Finalized, redirect về hóa đơn; chưa phải đã thu tiền.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp / nút Xác nhận hóa đơn với khách & chốt số dư
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết
                            quả trả về
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            NÚT DEMO  : Xác nhận hóa đơn với khách &amp; chốt số dư
                            ĐANG XEM  : web/views/checkout/invoice.jsp
                            REQUEST   : POST ${pageContext.request.contextPath}/checkout/invoice
                            SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                            SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                            TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
                            SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                            TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                            TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                            TÌM HÀM   : lockRoom(Connection conn,int roomBookingId)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                            TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                            TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                            TÌM HÀM   : update(Connection conn,Folio folio)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                            TÌM HÀM   : update(Connection conn,Folio folio)
                            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Folio.java
                            TÌM HÀM   : setFolioStatus(FolioStatus folioStatus)
                            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
                            TÌM HÀM   : isCanCheckout()
                            KẾT QUẢ   : action=finalize → kiểm readiness → Finalized → redirect GET lại GenerateInvoiceServlet.doGet → invoice.jsp
                            CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                            ------------------------------------------------------------------------
                        --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Xác nhận hóa đơn với khách & chốt số dư

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước
    nút: csrfToken, roomBookingId, action.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: action=finalize → kiểm readiness → Finalized → redirect GET lại
    GenerateInvoiceServlet.doGet → invoice.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.finalizeInvoice -> CheckoutServiceImpl.finalizeInvoice. Tìm ĐIỂM
    TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi
    tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Xác nhận hóa đơn với khách &amp; chốt số dư</button>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit.
                        Các thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </form>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội dung
                    trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu
                    tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi
                    nhận request.
                --%>
                </c:when>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                    phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                --%>
                <c:otherwise>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh
                        đúng đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có
                        thể quyết định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                    --%>
                    <c:choose>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện: invoice.balanceSettled thỏa điều kiện trong test.
                            Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi
                            HTML. Trong c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là
                            điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                        --%>
                        <c:when test="${invoice.balanceSettled}">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Form này gom các trường có name và gửi bằng POST tới
                                ${pageContext.request.contextPath}/checkout/payment. Nút
                                type=submit trong form mới gửi yêu cầu. Các input hidden cũng được
                                gửi; Servlet nhận theo đúng tên tham số rồi kiểm tra lại trước khi
                                gọi Service.
                            --%>
                            <form action="${pageContext.request.contextPath}/checkout/payment" method="POST">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong
                                    form. Giá trị ban đầu là sessionScope.checkoutCsrf. Người dùng
                                    không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ
                                    liệu HTTP có thể bị sửa.
                                --%>
                                <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Khai báo trường ẩn folioId để gửi mã hồ sơ chi phí (folio)
                                    trong form. Giá trị ban đầu là mã hồ sơ chi phí (folio)
                                    (invoice.folioId). Người dùng không nhập trực tiếp, nhưng
                                    backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                                --%>
                                <input type="hidden" name="folioId" value="${invoice.folioId}"/>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt
                                    trong form. Giá trị ban đầu là mã của từng phòng đặt
                                    (invoice.roomBookingId). Người dùng không nhập trực tiếp, nhưng
                                    backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                                --%>
                                <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Khai báo trường ẩn amount để gửi số tiền trong form. Giá trị
                                    ban đầu là 0. Người dùng không nhập trực tiếp, nhưng backend
                                    vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                                --%>
                                <input type="hidden" name="amount" value="0"/>
                                <%--
                                    ----------------------------------------------------------------
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Khai báo trường ẩn paymentMethod để gửi phương thức thanh toán
                                    trong form. Giá trị ban đầu là NO_PAYMENT_REQUIRED. Người dùng
                                    không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ
                                    liệu HTTP có thể bị sửa.

                                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                    ĐANG XEM   : invoice.jsp
                                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                                    TÌM HÀM    : doPost
                                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                                    forward/redirect ở nhánh đang demo
                                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                    ----------------------------------------------------------------
                                --%>
                                <input type="hidden" name="paymentMethod" value="NO_PAYMENT_REQUIRED"/>
                                <%--
                                    ----------------------------------------------------------------
                                    [M5 1 - LUỒNG CHÍNH]

                                    Nút demo Hoàn tất trả phòng — đã thanh toán đủ. Khách đã đủ tiền
                                    nên em bấm hoàn tất trả phòng. Hệ thống đọc lại số dư bằng 0 rồi
                                    cập nhật folio Paid, phòng Checked-Out và mở Departure complete.

                                    [M5 2 - LUỒNG PHỤ]

                                    Chưa Finalized hoặc số dư thực tế khác 0 thì Service từ chối
                                    hoàn tất. Servlet quay về hóa đơn cùng thông báo.

                                    [M5 3 - GIẢI THÍCH CODE]

                                    Bấm nút gửi POST tới
                                    ${pageContext.request.contextPath}/checkout/payment, kèm
                                    csrfToken, folioId, roomBookingId, amount, paymentMethod. Phương
                                    thức ẩn NO_PAYMENT_REQUIRED đi vào completeZeroBalanceCheckout.
                                    Backend vẫn đọc lại số dư đúng bằng 0 và kiểm trạng thái; đạt
                                    thì chuyển sang /checkout/summary.

                                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                    ĐANG XEM   : invoice.jsp / nút Hoàn tất trả phòng — đã thanh
                                    toán đủ
                                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                                    TÌM HÀM    : doPost
                                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                    CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và
                                    xem kết quả trả về
                                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                    ----------------------------------------------------------------
                                --%>
                                <%--
                                    ----------------------------------------------------------------
                                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                    NÚT DEMO  : Hoàn tất trả phòng &mdash; đã thanh toán đủ
                                    ĐANG XEM  : web/views/checkout/invoice.jsp
                                    REQUEST   : POST ${pageContext.request.contextPath}/checkout/payment
                                    SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                                    TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                                    SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                                    TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
                                    SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                                    TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
                                    DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                                    TÌM HÀM   : update(Connection conn,Folio folio)
                                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                                    TÌM HÀM   : update(Connection conn,Folio folio)
                                    DAO / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
                                    TÌM HÀM   : updateStatus(Connection conn,int roomBookingId,String status)
                                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
                                    TÌM HÀM   : updateStatus(Connection conn,int roomBookingId,String status)
                                    DAO / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
                                    TÌM HÀM   : updateCheckOutActual(Connection conn,int roomBookingId)
                                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
                                    TÌM HÀM   : updateCheckOutActual(Connection conn,int roomBookingId)
                                    DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                                    TÌM HÀM   : finishBooking(Connection conn,int bookingId)
                                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                                    TÌM HÀM   : finishBooking(Connection conn,int bookingId)
                                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Folio.java
                                    TÌM HÀM   : setFolioStatus(FolioStatus folioStatus)
                                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/RoomBooking.java
                                    TÌM HÀM   : getStatus()
                                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
                                    TÌM HÀM   : getBalanceDue()
                                    KẾT QUẢ   : kiểm số dư 0 và Finalized → complete() → CheckoutSummaryServlet.doGet → summary.jsp
                                    CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                                    ----------------------------------------------------------------
                                --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Hoàn tất trả phòng — đã thanh toán đủ

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/payment. Các name gửi đi trước
    nút: csrfToken, folioId, roomBookingId, amount, paymentMethod.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: kiểm số dư 0 và Finalized → complete() → CheckoutSummaryServlet.doGet →
    summary.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.completeZeroBalanceCheckout ->
    CheckoutServiceImpl.completeZeroBalanceCheckout. Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải
    thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Hoàn tất trả phòng &mdash; đã thanh toán đủ</button>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần
                                submit. Các thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của
                                phần này.
                            --%>
                            </form>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng
                            nội dung trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ
                            nhánh when đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend
                            vẫn kiểm tra lại khi nhận request.
                        --%>
                        </c:when>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when
                            nào phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh
                            when.
                        --%>
                        <c:otherwise>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Em mở hộp chọn phương thức từ hóa đơn. Khi xác nhận trong hộp, luồng
                                quyết toán được gửi lên server.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm nút gọi openPaymentModal trong assets/js/checkout-reception.js
                                để mở hộp quyết toán ngay trên trang hóa đơn. Bước này chỉ mở giao
                                diện chọn phương thức; nút xác nhận submit trong hộp mới gửi yêu cầu
                                thanh toán.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : invoice.jsp
                                MỞ FILE    : web/assets/js/checkout-reception.js
                                TÌM HÀM    : window.openPaymentModal = function để đến đúng chỗ định
                                nghĩa
                                LƯU Ý      : .
                                CẦN CHỈ    : câu lệnh thay đổi trạng thái hiển thị của modal
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <%--
                                --------------------------------------------------------------------
                                ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                                --------------------------------------------------------------------

                                [M5 1 - LUỒNG CHÍNH]

                                ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Mở hộp quyết toán

                                [M5 3 - GIẢI THÍCH CODE]

                                openPaymentModal ở web/assets/js/checkout-reception.js chỉ mở modal. Chưa gửi HTTP, chưa thu tiền;
                                chọn phương thức và bấm xác nhận submit mới đến ProcessPaymentServlet.doPost.

                                --------------------------------------------------------------------
                            --%>
                            <button class="btn btn-gold" onclick="openPaymentModal();">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị
                                    trí này của trang.
                                --%>
                                Quyết toán &amp; Trả phòng
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ button, kết thúc nhãn và nội dung của nút thao tác. Các
                                thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </button>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when
                            nào phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh
                            when.
                        --%>
                        </c:otherwise>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh
                        đúng đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có
                        thể quyết định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                    --%>
                    </c:choose>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                    phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                --%>
                </c:otherwise>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng đầu
                tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết định
                hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
            --%>
            </c:choose>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
    liệu và bố cục của phần này.
--%>
</div>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    JSTL xét điều kiện: (hóa đơn tổng hợp của phòng (invoice) đã có dữ liệu) và (trạng thái hồ sơ
    chi phí (invoice.folioStatus) khác 'Paid'). Đúng thì server dựng nội dung trong khối; sai thì
    bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
--%>
<c:if test="${not empty invoice and invoice.folioStatus.dbValue ne 'Paid'}">

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Mở nhóm bố cục của màn hình class='checkout-workspace card checkout-adjustment'. Các biểu thức
    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
    JavaScript tìm để xử lý giao diện.
--%>
<div class="checkout-workspace card checkout-adjustment">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        JSTL xét điều kiện: cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát
        (invoice.gatewayPending) thỏa điều kiện trong test. Đúng thì server dựng nội dung trong
        khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại
        khi nhận request.
    --%>
    <c:if test="${invoice.gatewayPending}">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h3 id="checkout-payment-retry">Thanh toán lại hoặc tra soát giao dịch</h3>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <p>Với VNPay Sandbox còn Pending, tích xác nhận chưa thanh toán và bấm Mở lại thanh toán Sandbox. Sau đó chốt lại hóa đơn để thanh toán lần mới.</p>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <p>Với giao dịch cần đối soát hoặc QR chuyển khoản, kiểm tra kết quả cuối cùng với ngân hàng trước khi xác nhận chưa thu tiền.</p>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Lấy danh sách danh sách giao dịch gắn với hồ sơ (invoice.payments) rồi lần lượt gán mỗi
            phần tử vào biến payment. Các biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng
            phí, payment hoặc số liệu báo cáo; vòng lặp không tự chạy SQL.
        --%>
        <c:forEach var="payment" items="${invoice.payments}">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: (loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền
                (payment.paymentType) bằng 'Final Settlement') và ((trạng thái giao dịch
                (payment.paymentStatus) bằng 'Pending') hoặc (trạng thái giao dịch
                (payment.paymentStatus) bằng 'Pending Reconciliation')). Đúng thì server dựng nội
                dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend
                vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${payment.paymentType.dbValue eq 'Final Settlement' and (payment.paymentStatus.dbValue eq 'Pending' or payment.paymentStatus.dbValue eq 'Pending Reconciliation')}">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng
                    đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết
                    định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                --%>
                <c:choose>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện: (cờ bật chức năng thử lại ở Sandbox
                        (sandboxPaymentRetryEnabled) thỏa điều kiện trong test) và
                        (payment.paymentMethod.toDbValue() bằng 'VNPay') và (trạng thái giao dịch
                        (payment.paymentStatus) bằng 'Pending'). Đúng thì server dựng nội dung
                        trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when
                        đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra
                        lại khi nhận request.
                    --%>
                    <c:when test="${sandboxPaymentRetryEnabled and payment.paymentMethod.toDbValue() eq 'VNPay' and payment.paymentStatus.dbValue eq 'Pending'}">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ
                            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                            được JavaScript tìm để xử lý giao diện.
                        --%>
                        <p>VNPay Sandbox đang chờ ở lần thử trước. Bạn có thể mở lại thanh toán sau khi xác nhận chưa hoàn tất lần đó.</p>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Form này gom các trường có name và gửi bằng POST tới
                            ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit
                            trong form mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet
                            nhận theo đúng tên tham số rồi kiểm tra lại trước khi gọi Service.
                        --%>
                        <form method="post" action="${pageContext.request.contextPath}/checkout/invoice" style="margin-bottom:20px">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form.
                                Giá trị ban đầu là sessionScope.checkoutCsrf. Người dùng không nhập
                                trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể
                                bị sửa.
                            --%>
                            <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
                            <%--
                                --------------------------------------------------------------------
                                [M5 2 - LUỒNG PHỤ]

                                Luồng phụ nút mở lại Sandbox. Form gửi action=retrySandbox cùng mã
                                phòng, gatewayReference và confirmedUnpaid. Checkbox phải được xác
                                nhận trước khi gửi. Servlet gọi retryUnpaidSandboxPayment, Service
                                kiểm tra điều kiện Sandbox và kết quả lần thu trước. Lễ tân quay lại
                                hóa đơn để kiểm tra số dư

                                [M5 3 - GIẢI THÍCH CODE]

                                Khai báo trường ẩn action để gửi loại thao tác trong nhật ký trong
                                form. Giá trị ban đầu là retrySandbox. Người dùng không nhập trực
                                tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị
                                sửa.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : invoice.jsp
                                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                                TÌM HÀM    : doPost
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                                forward/redirect ở nhánh đang demo
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <input type="hidden" name="action" value="retrySandbox"/>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong
                                form. Giá trị ban đầu là mã của từng phòng đặt
                                (invoice.roomBookingId). Người dùng không nhập trực tiếp, nhưng
                                backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                            --%>
                            <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Khai báo trường ẩn gatewayReference để gửi mã tham chiếu của lần
                                thanh toán đang kiểm tra trong form. Giá trị ban đầu là <c:out
                                value='${payment.gatewayRef}'/>. Người dùng không nhập trực tiếp,
                                nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                            --%>
                            <input type="hidden" name="gatewayReference" value="<c:out value='${payment.gatewayRef}'/>"/>

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ
                                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                                thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <label><input name="confirmedUnpaid" type="checkbox" required/> Tôi chưa thanh toán ở lần thử Sandbox trước.</label>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Nút demo Mở lại thanh toán Sandbox. Em xác nhận lần thử Sandbox
                                trước chưa thu tiền rồi mở lại hồ sơ theo điều kiện cho phép. Sau xử
                                lý, em kiểm tra hóa đơn và chốt lại trước khi tạo lần thu mới.

                                [M5 2 - LUỒNG PHỤ]

                                Chưa xác nhận chưa thu, mã sai hoặc giao dịch Pending_Reconciliation
                                thì Service chặn mở lại nhanh để kiểm tra kết quả trước.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm nút gửi POST tới
                                ${pageContext.request.contextPath}/checkout/invoice, kèm csrfToken,
                                action, roomBookingId, gatewayReference, confirmedUnpaid.
                                GenerateInvoiceServlet.doPost đọc action=retrySandbox chọn
                                retryUnpaidSandboxPayment. Phải là Sandbox, đúng mã tham chiếu và đã
                                xác nhận chưa thu; Service kiểm trạng thái trước khi mở lại hóa đơn.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : invoice.jsp / nút Mở lại thanh toán Sandbox
                                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                                TÌM HÀM    : doPost
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem
                                kết quả trả về
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <%--
                                --------------------------------------------------------------------
                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                NÚT DEMO  : Mở lại thanh toán Sandbox
                                ĐANG XEM  : web/views/checkout/invoice.jsp
                                REQUEST   : POST ${pageContext.request.contextPath}/checkout/invoice
                                SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                                TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                                SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                                TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
                                SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                                TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
                                DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                                TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                                TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                                DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                                TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                                TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                                DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                                TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                                TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                                TÌM HÀM   : getOutcome()
                                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                                TÌM HÀM   : getConfirmedAmount()
                                KẾT QUẢ   : retrySandbox → kiểm Sandbox và confirmedUnpaid → reconcilePayment(request,true) → folio Open → invoice.jsp để kiểm tra và chốt lại
                                CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                                --------------------------------------------------------------------
                            --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Mở lại thanh toán Sandbox

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước
    nút: csrfToken, action, roomBookingId, gatewayReference, confirmedUnpaid.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: retrySandbox → kiểm Sandbox và confirmedUnpaid → reconcilePayment(request,true) →
    folio Open → invoice.jsp để kiểm tra và chốt lại
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.retryUnpaidSandboxPayment ->
    CheckoutServiceImpl.retryUnpaidSandboxPayment. Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải
    thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Mở lại thanh toán Sandbox</button>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần
                            submit. Các thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần
                            này.
                        --%>
                        </form>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội
                        dung trong khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh
                        when đầu tiên đúng được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm
                        tra lại khi nhận request.
                    --%>
                    </c:when>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                        phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                    --%>
                    <c:otherwise>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Form này gom các trường có name và gửi bằng POST tới
                    ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit trong form
                    mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên
                    tham số rồi kiểm tra lại trước khi gọi Service.
                --%>
                <form method="post" action="${pageContext.request.contextPath}/checkout/invoice" style="margin-bottom:20px">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá trị
                        ban đầu là sessionScope.checkoutCsrf. Người dùng không nhập trực tiếp,
                        nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                    --%>
                    <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 3 - GIẢI THÍCH CODE]

                        Khai báo trường ẩn action để gửi loại thao tác trong nhật ký trong form. Giá
                        trị ban đầu là reconcile. Người dùng không nhập trực tiếp, nhưng backend vẫn
                        phải đối chiếu vì dữ liệu HTTP có thể bị sửa.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : invoice.jsp
                        MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                        TÌM HÀM    : doPost
                        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                        CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                        nhánh đang demo
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <input type="hidden" name="action" value="reconcile"/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong form.
                        Giá trị ban đầu là mã của từng phòng đặt (invoice.roomBookingId). Người
                        dùng không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP
                        có thể bị sửa.
                    --%>
                    <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Khai báo trường ẩn gatewayReference để gửi mã tham chiếu của lần thanh toán
                        đang kiểm tra trong form. Giá trị ban đầu là <c:out
                        value='${payment.gatewayRef}'/>. Người dùng không nhập trực tiếp, nhưng
                        backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                    --%>
                    <input type="hidden" name="gatewayReference" value="<c:out value='${payment.gatewayRef}'/>"/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền
                        dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <p>Mã giao dịch: <c:out value="${payment.gatewayRef}"/> — Số tiền: <fmt:formatNumber value="${payment.amount}" pattern="#,##0"/> VNĐ</p>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label>Kết quả ngân hàng đã xác minh
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo ô nhập/lựa chọn outcome để gửi kết quả đã xác minh của lần tra
                            soát trong form. Trình duyệt kiểm bắt buộc nhập trước khi gửi; Service
                            là nơi kiểm nghiệp vụ lần cuối.
                        --%>
                        <select name="outcome" required>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị lựa chọn có giá trị gửi lên là ''. Người dùng thấy nhãn ở
                                bên trong thẻ, còn Servlet nhận value của option được chọn qua name
                                của select.
                            --%>
                            <option value="">Chọn kết quả</option>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị lựa chọn có giá trị gửi lên là 'RECEIVED'. Người dùng thấy
                                nhãn ở bên trong thẻ, còn Servlet nhận value của option được chọn
                                qua name của select.
                            --%>
                            <option value="RECEIVED">Đã thu đủ số tiền giao dịch</option>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị lựa chọn có giá trị gửi lên là 'NOT_RECEIVED'. Người dùng
                                thấy nhãn ở bên trong thẻ, còn Servlet nhận value của option được
                                chọn qua name của select.
                            --%>
                            <option value="NOT_RECEIVED">Xác nhận cuối cùng không thu tiền</option>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ select, kết thúc danh sách lựa chọn của một tham số form. Các
                            thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </select>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    </label>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label>Số tiền ngân hàng xác nhận (0 nếu không thu)
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo ô nhập/lựa chọn confirmedAmount để gửi số tiền lễ tân đã xác
                            minh trong bước tra soát trong form. Trình duyệt kiểm bắt buộc nhập,
                            min=0, step=0.01 trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                        --%>
                        <input name="confirmedAmount" type="number" min="0" step="0.01" required/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    </label>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label>Mã chứng từ/ticket tra soát (không nhập thông tin thẻ/tài khoản)
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo ô nhập/lựa chọn evidenceReference để gửi mã chứng từ phục vụ
                            truy vết kết quả tra soát trong form. Trình duyệt kiểm bắt buộc nhập,
                            minlength=6, maxlength=160 trước khi gửi; Service là nơi kiểm nghiệp vụ
                            lần cuối.
                        --%>
                        <input name="evidenceReference" minlength="6" maxlength="160" required/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    </label>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label><input name="bankVerified" type="checkbox" required/> Tôi đã xác minh kết quả cuối cùng với ngân hàng/VNPay.</label>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 1 - LUỒNG CHÍNH]

                        Nút demo Lưu kết quả tra soát. Em nhập kết quả đã xác minh, số tiền và mã
                        chứng từ để tra soát lần thu. Hệ thống cập nhật giao dịch rồi mở folio Open,
                        cho lễ tân kiểm tra số dư và chốt lại.

                        [M5 2 - LUỒNG PHỤ]

                        Thiếu xác minh/chứng từ hoặc tiền không khớp thì từ chối. RECEIVED yêu cầu
                        đúng tiền giao dịch; NOT_RECEIVED yêu cầu 0. Lỗi trong transaction dẫn tới
                        rollback.

                        [M5 3 - GIẢI THÍCH CODE]

                        Bấm nút gửi POST tới ${pageContext.request.contextPath}/checkout/invoice,
                        kèm csrfToken, action, roomBookingId, gatewayReference, outcome,
                        confirmedAmount, evidenceReference, bankVerified.
                        GenerateInvoiceServlet.doPost đọc action=reconcile tạo
                        ReconcilePaymentRequest từ kết quả xác minh. Service so tiền/chứng từ rồi
                        cập nhật lần thu và đưa folio về Open để kiểm tra lại.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : invoice.jsp / nút Lưu kết quả tra soát
                        MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                        TÌM HÀM    : doPost
                        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                        CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả
                        trả về
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        NÚT DEMO  : Lưu kết quả tra soát
                        ĐANG XEM  : web/views/checkout/invoice.jsp
                        REQUEST   : POST ${pageContext.request.contextPath}/checkout/invoice
                        SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                        TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                        SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                        TÌM HÀM   : reconcilePayment(com.grandhaven.dto.request.ReconcilePaymentRequest request)
                        SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                        TÌM HÀM   : reconcilePayment
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - reconcilePayment(ReconcilePaymentRequest request)
                        - reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                        TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                        TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                        TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                        TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                        TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                        TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                        TÌM HÀM   : getOutcome()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                        TÌM HÀM   : getConfirmedAmount()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                        TÌM HÀM   : isBankVerified()
                        KẾT QUẢ   : action=reconcile → overload private reconcilePayment(request,sandboxRetry) → cập nhật lần thu → folio Open → invoice.jsp
                        CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                        --------------------------------------------------------------------------
                    --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Lưu kết quả tra soát

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước
    nút: csrfToken, action, roomBookingId, gatewayReference, outcome, confirmedAmount,
    evidenceReference, bankVerified.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: action=reconcile → overload private reconcilePayment(request,sandboxRetry) → cập
    nhật lần thu → folio Open → invoice.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.reconcilePayment -> CheckoutServiceImpl.reconcilePayment. Tìm ĐIỂM
    TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi
    tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Lưu kết quả tra soát</button>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các
                    thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </form>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử details. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ
                    được dựng tại vị trí này. Mở khối có thể mở rộng.
                --%>
                <details style="margin-bottom:20px">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Dựng phần tử summary. class/id nối với CSS hoặc JavaScript; nội dung trong
                        thẻ được dựng tại vị trí này. Mở tiêu đề để bấm mở khối.
                    --%>
                    <summary>Chưa thu tiền — cho phép thanh toán lại</summary>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền
                        dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <p>Chỉ xác nhận sau khi kiểm tra giao dịch cũ đã hủy, thất bại hoặc không thu tiền. Với VNPay Sandbox, đối chiếu kết quả thử nghiệm trước khi tạo lần mới.</p>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Form này gom các trường có name và gửi bằng POST tới
                        ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit trong
                        form mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo
                        đúng tên tham số rồi kiểm tra lại trước khi gọi Service.
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/checkout/invoice">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá
                            trị ban đầu là sessionScope.checkoutCsrf. Người dùng không nhập trực
                            tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn action để gửi loại thao tác trong nhật ký trong
                            form. Giá trị ban đầu là reconcile. Người dùng không nhập trực tiếp,
                            nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="action" value="reconcile"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong
                            form. Giá trị ban đầu là mã của từng phòng đặt (invoice.roomBookingId).
                            Người dùng không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ
                            liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn gatewayReference để gửi mã tham chiếu của lần thanh
                            toán đang kiểm tra trong form. Giá trị ban đầu là <c:out
                            value='${payment.gatewayRef}'/>. Người dùng không nhập trực tiếp, nhưng
                            backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="gatewayReference" value="<c:out value='${payment.gatewayRef}'/>"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn outcome để gửi kết quả đã xác minh của lần tra soát
                            trong form. Giá trị ban đầu là NOT_RECEIVED. Người dùng không nhập trực
                            tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                        --%>
                        <input type="hidden" name="outcome" value="NOT_RECEIVED"/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn confirmedAmount để gửi số tiền lễ tân đã xác minh
                            trong bước tra soát trong form. Giá trị ban đầu là 0. Người dùng không
                            nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể
                            bị sửa.
                        --%>
                        <input type="hidden" name="confirmedAmount" value="0"/>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Mã chứng từ hoặc ghi nhận kiểm tra
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Khai báo ô nhập/lựa chọn evidenceReference để gửi mã chứng từ phục
                                vụ truy vết kết quả tra soát trong form. Trình duyệt kiểm bắt buộc
                                nhập, minlength=6, maxlength=160 trước khi gửi; Service là nơi kiểm
                                nghiệp vụ lần cuối.
                            --%>
                            <input name="evidenceReference" minlength="6" maxlength="160" required/>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        </label>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label><input name="bankVerified" type="checkbox" required/> Tôi đã kiểm tra kết quả cuối cùng và xác nhận giao dịch này chưa thu tiền.</label>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 1 - LUỒNG CHÍNH]

                            Nút demo Xác nhận chưa thu tiền và mở lại hóa đơn. Em nhập kết quả đã
                            xác minh, số tiền và mã chứng từ để tra soát lần thu. Hệ thống cập nhật
                            giao dịch rồi mở folio Open, cho lễ tân kiểm tra số dư và chốt lại.

                            [M5 2 - LUỒNG PHỤ]

                            Thiếu xác minh/chứng từ hoặc tiền không khớp thì từ chối. RECEIVED yêu
                            cầu đúng tiền giao dịch; NOT_RECEIVED yêu cầu 0. Lỗi trong transaction
                            dẫn tới rollback.

                            [M5 3 - GIẢI THÍCH CODE]

                            Bấm nút gửi POST tới
                            ${pageContext.request.contextPath}/checkout/invoice, kèm csrfToken,
                            action, roomBookingId, gatewayReference, outcome, confirmedAmount,
                            evidenceReference, bankVerified. GenerateInvoiceServlet.doPost đọc
                            action=reconcile tạo ReconcilePaymentRequest từ kết quả xác minh.
                            Service so tiền/chứng từ rồi cập nhật lần thu và đưa folio về Open để
                            kiểm tra lại.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp / nút Xác nhận chưa thu tiền và mở lại hóa đơn
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết
                            quả trả về
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            NÚT DEMO  : Xác nhận chưa thu tiền và mở lại hóa đơn
                            ĐANG XEM  : web/views/checkout/invoice.jsp
                            REQUEST   : POST ${pageContext.request.contextPath}/checkout/invoice
                            SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                            TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                            SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                            TÌM HÀM   : reconcilePayment(com.grandhaven.dto.request.ReconcilePaymentRequest request)
                            SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                            TÌM HÀM   : reconcilePayment
                            CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                            - reconcilePayment(ReconcilePaymentRequest request)
                            - reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                            TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                            TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                            TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                            TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                            DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                            TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                            TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
                            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                            TÌM HÀM   : getOutcome()
                            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
                            TÌM HÀM   : getEvidenceReference()
                            KẾT QUẢ   : NOT_RECEIVED và confirmedAmount=0 → cập nhật kết quả → folio Open → GET lại hóa đơn
                            CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                            ------------------------------------------------------------------------
                        --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Xác nhận chưa thu tiền và mở lại hóa đơn

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước
    nút: csrfToken, action, roomBookingId, gatewayReference, outcome, confirmedAmount,
    evidenceReference, bankVerified.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: NOT_RECEIVED và confirmedAmount=0 → cập nhật kết quả → folio Open → GET lại hóa
    đơn
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.reconcilePayment -> CheckoutServiceImpl.reconcilePayment. Tìm ĐIỂM
    TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi
    tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Xác nhận chưa thu tiền và mở lại hóa đơn</button>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit.
                        Các thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </form>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ hoặc khối details đã mở, kết thúc phạm vi nội dung tương ứng.
                --%>
                </details>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào
                        phía trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
                    --%>
                    </c:otherwise>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng
                    đầu tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết
                    định hiện nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
                --%>
                </c:choose>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
                tiếp tục được dựng theo những điều kiện riêng của nó.
            --%>
            </c:if>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần tử còn
            lại, tạo các hàng HTML trước khi gửi về trình duyệt.
        --%>
        </c:forEach>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <p>Sau tra soát, kiểm tra lại chi phí, chốt hóa đơn và chỉ thu/hoàn phần số dư còn lại.</p>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp
        tục được dựng theo những điều kiện riêng của nó.
    --%>
    </c:if>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <h3>Điều chỉnh phí khi khách khiếu nại</h3>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
        server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
        diện.
    --%>
    <p>Nhập số tiền mới; nhập 0 để miễn dòng phí. Sau điều chỉnh phải xác nhận hóa đơn lại.</p>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Form này gom các trường có name và gửi bằng POST tới
        ${pageContext.request.contextPath}/checkout/invoice. Nút type=submit trong form mới gửi yêu
        cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham số rồi kiểm tra lại
        trước khi gọi Service.
    --%>
    <form action="${pageContext.request.contextPath}/checkout/invoice" method="POST">
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá trị ban đầu là
            sessionScope.checkoutCsrf. Người dùng không nhập trực tiếp, nhưng backend vẫn phải đối
            chiếu vì dữ liệu HTTP có thể bị sửa.
        --%>
        <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong form. Giá trị ban
            đầu là mã của từng phòng đặt (invoice.roomBookingId). Người dùng không nhập trực tiếp,
            nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
        --%>
        <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
        <%--
            --------------------------------------------------------------------------
            [M5 2 - LUỒNG PHỤ]

            Luồng phụ nút Lưu điều chỉnh. Form gửi POST cùng action=adjust, roomBookingId,
            lineItemId và adjustedAmount. GenerateInvoiceServlet.doPost đọc các tham số và gọi
            adjustLineItem. Khi đọc code để trình bày, em theo nhánh action=adjust rồi tới
            CheckoutServiceImpl.adjustLineItem.

            [M5 3 - GIẢI THÍCH CODE]

            Khai báo trường ẩn action để gửi loại thao tác trong nhật ký trong form. Giá trị ban đầu
            là adjust. Người dùng không nhập trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu
            HTTP có thể bị sửa.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            ĐANG XEM   : invoice.jsp
            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
            TÌM HÀM    : doPost
            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang
            demo
            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

            --------------------------------------------------------------------------
        --%>
        <input type="hidden" name="action" value="adjust"/>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo ô nhập/lựa chọn lineItemId để gửi mã dòng phí trong form. Trình duyệt kiểm bắt
            buộc nhập trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
        --%>
        <select name="lineItemId" required><c:forEach items="${invoice.lineItems}" var="line">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là '${line.lineItemId}'. Người dùng thấy nhãn
                ở bên trong thẻ, còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="${line.lineItemId}"><c:out value="${line.description}"/> — <fmt:formatNumber value="${line.amount}"/></option>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần tử còn
            lại, tạo các hàng HTML trước khi gửi về trình duyệt.
        --%>
        </c:forEach></select>
        <%--
            [M5 2 - LUỒNG PHỤ]

            UC21: Validate — required yêu cầu nhập số tiền mới, min=0 chặn số âm và step=0.01 quy
            định bước phần trăm đơn vị tiền trên form. CheckoutServiceImpl.adjustLineItem kiểm lại
            amount, signum và scale trước khi CheckoutDaoImpl.updateLineItem ghi SQL. Lỗi được đưa
            về hóa đơn để sửa.

            [M5 3 - GIẢI THÍCH CODE]

            Khai báo ô nhập/lựa chọn adjustedAmount để gửi giá trị adjustedAmount trong form. Trình
            duyệt kiểm bắt buộc nhập, min=0, step=0.01 trước khi gửi; Service là nơi kiểm nghiệp vụ
            lần cuối.
        --%>
        <input type="number" name="adjustedAmount" min="0" step="0.01" required aria-label="Số tiền mới"/>
        <%--
            --------------------------------------------------------------------------
            [M5 1 - LUỒNG CHÍNH]

            Nút demo Lưu điều chỉnh. Khi khách cần điều chỉnh phí, em chọn dòng và nhập số tiền mới
            của cả dòng rồi lưu. Hệ thống cập nhật đúng dòng thuộc folio và mở hồ sơ Open để kiểm
            tra, chốt lại.

            [M5 2 - LUỒNG PHỤ]

            Số tiền âm, quá hai chữ số thập phân, folio Paid hoặc giao dịch đang vướng thì yêu cầu
            bị chặn và thông báo trở về hóa đơn.

            [M5 3 - GIẢI THÍCH CODE]

            Bấm nút gửi POST tới ${pageContext.request.contextPath}/checkout/invoice, kèm csrfToken,
            roomBookingId, action, lineItemId, adjustedAmount. GenerateInvoiceServlet.doPost đọc
            action=adjust chọn adjustLineItem. adjustedAmount là tiền mới của cả dòng, không phải
            phần chênh lệch; sau sửa folio về Open và cần chốt lại.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            ĐANG XEM   : invoice.jsp / nút Lưu điều chỉnh
            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
            TÌM HÀM    : doPost
            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

            --------------------------------------------------------------------------
        --%>
        <%--
            --------------------------------------------------------------------------
            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            NÚT DEMO  : Lưu điều chỉnh
            ĐANG XEM  : web/views/checkout/invoice.jsp
            REQUEST   : POST ${pageContext.request.contextPath}/checkout/invoice
            SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
            TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
            SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
            TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
            SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
            TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
            DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
            TÌM HÀM   : updateLineItem(Connection conn,int folioId,int lineItemId,java.math.BigDecimal amount)
            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
            TÌM HÀM   : updateLineItem(Connection conn,int folioId,int lineItemId,BigDecimal amount)
            DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
            TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
            TÌM HÀM   : updateStatus(Connection conn,int folioId,String newStatus)
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/FolioLineItem.java
            TÌM HÀM   : getLineItemId()
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/FolioLineItem.java
            TÌM HÀM   : getAmount()
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Folio.java
            TÌM HÀM   : getFolioStatus()
            KẾT QUẢ   : action=adjust → kiểm tiền và trạng thái → UPDATE theo folioId và lineItemId → folio Open → GET lại invoice.jsp để chốt lại
            CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

            --------------------------------------------------------------------------
        --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Lưu điều chỉnh

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/invoice. Các name gửi đi trước
    nút: csrfToken, roomBookingId, action, lineItemId, adjustedAmount.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: action=adjust → kiểm tiền và trạng thái → UPDATE theo folioId và lineItemId →
    folio Open → GET lại invoice.jsp để chốt lại
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.adjustLineItem -> CheckoutServiceImpl.adjustLineItem. Tìm ĐIỂM
    TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi
    tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-secondary">Lưu điều chỉnh</button>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các thẻ mở bên
        trên xác định phạm vi dữ liệu và bố cục của phần này.
    --%>
    </form>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
        server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
        diện.
    --%>
    <p>Số dư âm là khoản cần hoàn cho khách. Chỉ xác nhận sau khi đã hoàn tiền; VNPay chỉ hỗ trợ thu tiền.</p>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
    liệu và bố cục của phần này.
--%>
</div>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng tiếp tục
    được dựng theo những điều kiện riêng của nó.
--%>
</c:if>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị trí
    này.
--%>
<!-- Modal Quyết toán cuối kỳ -->

<div id="paymentModal" class="payment-modal" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="paymentModalTitle">

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở nhóm bố cục của màn hình class='modal-card'. Các biểu thức EL/JSTL bên trong sẽ điền dữ
        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
        giao diện.
    --%>
    <div class="modal-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='modal-header'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="modal-header">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn nội dung ngắn trong dòng id='paymentModalTitle'. Các biểu thức EL/JSTL bên
                trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <span id="paymentModalTitle">Xác nhận thanh toán quyết toán (Final Settlement)</span>
            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Em bấm nút đóng hoặc Hủy để đóng hộp chọn phương thức; giao diện tiếp tục ở hóa đơn.

                [M5 3 - GIẢI THÍCH CODE]

                Bấm nút gọi closePaymentModal để đóng hộp quyết toán trên giao diện. Thao tác đóng
                hộp không tự ghi nhận thanh toán hay checkout.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : invoice.jsp
                MỞ FILE    : web/assets/js/checkout-reception.js
                TÌM HÀM    : window.closePaymentModal = function để đến đúng chỗ định nghĩa
                LƯU Ý      : .
                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3 ngay cạnh đoạn vừa
                tìm
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <button type="button" class="close-btn" aria-label="Close payment dialog" onclick="closePaymentModal();">&times;</button>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Form này gom các trường có name và gửi bằng POST tới
            ${pageContext.request.contextPath}/checkout/payment. Nút type=submit trong form mới gửi
            yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham số rồi kiểm
            tra lại trước khi gọi Service.
        --%>
        <form action="${pageContext.request.contextPath}/checkout/payment" method="POST" target="_top">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá trị ban đầu
                là sessionScope.checkoutCsrf. Người dùng không nhập trực tiếp, nhưng backend vẫn
                phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
            --%>
            <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo trường ẩn folioId để gửi mã hồ sơ chi phí (folio) trong form. Giá trị ban
                đầu là mã hồ sơ chi phí (folio) (invoice.folioId). Người dùng không nhập trực tiếp,
                nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
            --%>
            <input type="hidden" name="folioId" value="${invoice.folioId}"/>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong form. Giá trị
                ban đầu là mã của từng phòng đặt (invoice.roomBookingId). Người dùng không nhập
                trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
            --%>
            <input type="hidden" name="roomBookingId" value="${invoice.roomBookingId}"/>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo trường ẩn amount để gửi số tiền trong form. Giá trị ban đầu là số dư còn
                phải quyết toán (invoice.balanceDue lt 0 ? -invoice.balanceDue :
                invoice.balanceDue). Người dùng không nhập trực tiếp, nhưng backend vẫn phải đối
                chiếu vì dữ liệu HTTP có thể bị sửa.
            --%>
            <input type="hidden" name="amount" value="${invoice.balanceDue lt 0 ? -invoice.balanceDue : invoice.balanceDue}"/>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='modal-body'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="modal-body">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='form-group'. Các biểu thức EL/JSTL bên trong
                    sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                    JavaScript tìm để xử lý giao diện.
                --%>
                <div class="form-group">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label>Số tiền cần thanh toán:</label>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <div style="font-size: 22px; font-weight: 700; color: #C0392B;">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đọc số dư còn phải quyết toán (invoice.balanceDue) và định dạng theo
                            '#,##0'. Đây là bước trình bày số tiền hoặc tỷ lệ; giá trị nghiệp vụ đã
                            được Java tính trước và tag này không cập nhật database.
                        --%>
                        <fmt:formatNumber value="${invoice.balanceDue}" pattern="#,##0"/> VNĐ
                    </div>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='form-group'. Các biểu thức EL/JSTL bên trong
                    sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                    JavaScript tìm để xử lý giao diện.
                --%>
                <div class="form-group">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhãn cho ô nhập paymentMethod. Các biểu thức EL/JSTL bên trong sẽ điền
                        dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <label for="paymentMethod">Phương thức thanh toán:</label>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Khai báo ô nhập/lựa chọn paymentMethod để gửi phương thức thanh toán trong
                        form. Trình duyệt kiểm bắt buộc nhập trước khi gửi; Service là nơi kiểm
                        nghiệp vụ lần cuối.
                    --%>
                    <select id="paymentMethod" name="paymentMethod" class="form-control" required>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 3 - GIẢI THÍCH CODE]

                            Hiển thị lựa chọn có giá trị gửi lên là 'CREDIT_CARD'. Người dùng thấy
                            nhãn ở bên trong thẻ, còn Servlet nhận value của option được chọn qua
                            name của select.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                            forward/redirect ở nhánh đang demo
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <option value="CREDIT_CARD">Credit Card / ATM (VNPAY)</option>
                        <%--
                            ------------------------------------------------------------------------
                            [M5 3 - GIẢI THÍCH CODE]

                            Hiển thị lựa chọn có giá trị gửi lên là 'BANK_TRANSFER_QR'. Người dùng
                            thấy nhãn ở bên trong thẻ, còn Servlet nhận value của option được chọn
                            qua name của select.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            ĐANG XEM   : invoice.jsp
                            MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                            TÌM HÀM    : doPost
                            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh
                            forward/redirect ở nhánh đang demo
                            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                            ------------------------------------------------------------------------
                        --%>
                        <option value="BANK_TRANSFER_QR">QR Code (chuyển khoản ngân hàng)</option>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ select, kết thúc danh sách lựa chọn của một tham số form. Các thẻ
                        mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </select>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <p style="font-size: 12px; color: var(--text-muted); margin-bottom: 20px;">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của
                        trang.
                    --%>
                    * Lưu ý (BR-13): Sau khi xác nhận, căn Villa sẽ tự động chuyển sang trạng thái <strong>Vacant</strong> và bàn giao dọn dẹp (<strong>Dirty</strong>) cho Module 6.
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                </p>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                    khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
                    xử lý giao diện.
                --%>
                <div style="display: flex; justify-content: flex-end; gap: 10px;">
                    <%--
                        --------------------------------------------------------------------------
                        [M5 1 - LUỒNG CHÍNH]

                        Em bấm nút đóng hoặc Hủy để đóng hộp chọn phương thức; giao diện tiếp tục ở
                        hóa đơn.

                        [M5 3 - GIẢI THÍCH CODE]

                        Bấm nút gọi closePaymentModal để đóng hộp quyết toán trên giao diện. Thao
                        tác đóng hộp không tự ghi nhận thanh toán hay checkout.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : invoice.jsp
                        MỞ FILE    : web/assets/js/checkout-reception.js
                        TÌM HÀM    : window.closePaymentModal = function để đến đúng chỗ định nghĩa
                        LƯU Ý      : .
                        CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3 ngay cạnh
                        đoạn vừa tìm
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <button type="button" class="btn btn-secondary" onclick="closePaymentModal();">Hủy</button>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 1 - LUỒNG CHÍNH]

                        Nút demo Xác nhận thu tiền / chuyển VNPay. Em xác nhận phương thức trong hộp
                        thanh toán. Với thẻ, hệ thống kiểm tra hóa đơn, tạo giao dịch Pending và URL
                        có chữ ký, rồi chuyển trình duyệt sang VNPay. Với QR, hệ thống chuyển sang
                        trang VietQR.

                        [M5 2 - LUỒNG PHỤ]

                        Dữ liệu thiếu, tiền không khớp, phí thay đổi sau chốt hoặc phương thức sai
                        thì doPost đưa lỗi về hóa đơn. Kết quả thanh toán cần được xử lý tại
                        VnpayReturnServlet/VnpayNotificationServlet.

                        [M5 3 - GIẢI THÍCH CODE]

                        Bấm nút gửi POST tới ${pageContext.request.contextPath}/checkout/payment,
                        kèm csrfToken, folioId, roomBookingId, amount, paymentMethod.
                        ProcessPaymentServlet.doPost tạo PaymentRequest và phân nhánh theo
                        paymentMethod. VNPay chuyển sang URL Sandbox; BANK_TRANSFER_QR forward tới
                        vietqr.jsp. Backend đối chiếu tiền và hóa đơn trước khi tạo lần thu.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : invoice.jsp / nút Xác nhận thu tiền / chuyển VNPay
                        MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                        TÌM HÀM    : doPost
                        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                        CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả
                        trả về
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        NÚT DEMO  : : 'Xác nhận thu tiền / chuyển VNPay'}
                        ĐANG XEM  : web/views/checkout/invoice.jsp
                        REQUEST   : POST ${pageContext.request.contextPath}/checkout/payment
                        SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
                        TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                        SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                        TÌM HÀM   : startVnpayPayment
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp)
                        - startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
                        SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                        TÌM HÀM   : startVnpayPayment
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp)
                        - startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
                        NHÁNH QR / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                        TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
                        NHÁNH QR / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                        TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/PaymentDao.java
                        TÌM HÀM   : insert(Connection conn,Payment payment)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
                        TÌM HÀM   : insert(Connection conn,Payment payment)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                        TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                        TÌM HÀM   : requireNoGatewayPayment(Connection conn,int folioId)
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
                        TÌM HÀM   : getAmount()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
                        TÌM HÀM   : getPaymentMethod()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Payment.java
                        TÌM HÀM   : getPaymentStatus()
                        KẾT QUẢ   : CREDIT_CARD → validateSettlement() → VnpayGateway.createPaymentUrl → redirect VNPay; BANK_TRANSFER_QR → CheckoutService.startVietQrTransfer → CheckoutServiceImpl.startVietQrTransfer → vietqr.jsp
                        CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                        --------------------------------------------------------------------------
                    --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: : 'Xác nhận thu tiền / chuyển VNPay'}

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/payment. Các name gửi đi trước
    nút: csrfToken, folioId, roomBookingId, amount, paymentMethod.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: CREDIT_CARD → validateSettlement() → VnpayGateway.createPaymentUrl → redirect
    VNPay; BANK_TRANSFER_QR → CheckoutService.startVietQrTransfer →
    CheckoutServiceImpl.startVietQrTransfer → vietqr.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.startVnpayPayment -> CheckoutServiceImpl.startVnpayPayment. Tìm
    ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường
    đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">${invoice.balanceDue lt 0 ? 'Xác nhận đã hoàn tiền thừa' : 'Xác nhận thu tiền / chuyển VNPay'}</button>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các thẻ mở bên
            trên xác định phạm vi dữ liệu và bố cục của phần này.
        --%>
        </form>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
        liệu và bố cục của phần này.
    --%>
    </div>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
    liệu và bố cục của phần này.
--%>
</div>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Tải JavaScript từ ${pageContext.request.contextPath}/assets/js/checkout-reception.js?v=20261109
    để xử lý thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS
    ở đường dẫn này.
--%>
<script src="${pageContext.request.contextPath}/assets/js/checkout-reception.js?v=20261109"></script>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/reception/fragments/rc-bottom.jspf vào trang khi JSP được biên
    dịch. Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/reception/fragments/rc-bottom.jspf" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ body, kết thúc phần giao diện trang. Các thẻ mở bên trên xác định phạm vi dữ liệu và
    bố cục của phần này.
--%>
</body>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ html, kết thúc toàn bộ tài liệu HTML. Các thẻ mở bên trên xác định phạm vi dữ liệu và
    bố cục của phần này.
--%>
</html>
