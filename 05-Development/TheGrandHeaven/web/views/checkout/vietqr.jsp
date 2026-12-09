<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/vietqr.jsp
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
    FILE       : web/views/checkout/vietqr.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm Lễ tân xác nhận đã nhận đủ tiền.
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
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Nạp thư viện JSTL fmt để định dạng tiền và tỷ lệ khi hiển thị. JSP dùng các tag này đọc dữ liệu
    do Servlet truyền, thay cho viết Java/SQL trực tiếp trong trang.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Nạp thư viện JSTL fmt để định dạng tiền và tỷ lệ khi hiển thị. JSP dùng các tag này đọc dữ liệu
    do Servlet truyền, thay cho viết Java/SQL trực tiếp trong trang.
--%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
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
    khi dựng HTML. ProcessPaymentServlet gắn transfer khi chọn BANK_TRANSFER_QR.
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
    <title>QR chuyển khoản ngân hàng — The Grand Haven</title>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/styles.css để trình duyệt áp dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/checkout-vietqr.css để trình duyệt áp dụng kiểu chữ
        hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout-vietqr.css">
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

    Gán biến JSP rcCrumb bằng Bank transfer. Các tag và phần bố cục phía sau dùng biến này trong
    lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="rcCrumb" value="Bank transfer"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/reception/fragments/rc-top.jspf vào trang khi JSP được biên dịch.
    Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/reception/fragments/rc-top.jspf" %>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Mở nhóm bố cục của màn hình class='checkout-workspace vietqr-page'. Các biểu thức EL/JSTL bên
    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
    tìm để xử lý giao diện.
--%>
<div class="checkout-workspace vietqr-page">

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
            <h1>Bank transfer</h1>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='rc-lede'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <p class="rc-lede">Verify the transfer details and confirm only after the funds arrive.</p>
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
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                [M5 3 - GIẢI THÍCH CODE]

                Liên kết đưa trình duyệt tới
                ${pageContext.request.contextPath}/checkout/invoice?roomBookingId=${roomBookingId}.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : vietqr.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/checkout/invoice?roomBookingId=${roomBookingId}">Xem lại hóa đơn</a>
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

        Mở phần chức năng trên trang class='card checkout-qr-card'. Các biểu thức EL/JSTL bên trong
        sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
        tìm để xử lý giao diện.
    --%>
    <section class="card checkout-qr-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='checkout-qr-code'. Các biểu thức EL/JSTL bên trong
            sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <div class="checkout-qr-code">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dòng 1 của khối code: Xuất value bằng c:out để dữ liệu được escape HTML theo cấu
                hình của tag. Dòng 2 của khối code: Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ
                đang mở tại vị trí này của trang. UC22: QR lấy số dư đã được kiểm tra trên hóa đơn
                chốt và mã chuyển khoản do Service tạo.
            --%>
            <img class="vietqr-image" src="<c:out value='${transfer.imageUrl}'/>"
                 alt="Mã QR chuyển khoản" width="360" height="360">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='checkout-qr-note'. Các biểu thức EL/JSTL
                bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                được JavaScript tìm để xử lý giao diện.
            --%>
            <p class="checkout-qr-note">Scan to transfer</p>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='checkout-qr-info'. Các biểu thức EL/JSTL bên trong
            sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <div class="checkout-qr-info">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h2. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h2>Transfer details</h2>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='checkout-qr-note'. Các biểu thức EL/JSTL
                bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                được JavaScript tìm để xử lý giao diện.
            --%>
            <p class="checkout-qr-note">Quét mã bằng ứng dụng ngân hàng và giữ nguyên nội dung chuyển khoản để lễ tân đối chiếu.</p>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử dl. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này. Mở danh sách nhãn và giá trị với lớp CSS transfer-details.
            --%>
            <dl class="transfer-details">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử dt. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này. Mở nhãn của một mục.
                --%>
                <dt>Ngân hàng</dt>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị transfer.bankCode trong dữ liệu trang bằng c:out để escape ký tự
                    HTML.
                --%>
                <dd><c:out value="${transfer.bankCode}"/></dd>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử dt. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này. Mở nhãn của một mục.
                --%>
                <dt>Số tài khoản</dt>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị transfer.accountNumber trong dữ liệu trang bằng c:out để escape ký
                    tự HTML.
                --%>
                <dd><c:out value="${transfer.accountNumber}"/></dd>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử dt. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này. Mở nhãn của một mục.
                --%>
                <dt>Chủ tài khoản</dt>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị transfer.accountName trong dữ liệu trang bằng c:out để escape ký tự
                    HTML.
                --%>
                <dd><c:out value="${transfer.accountName}"/></dd>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử dt. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này. Mở nhãn của một mục.
                --%>
                <dt>Số tiền</dt>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Định dạng số tiền hoặc tỷ lệ đã có trong dữ liệu server theo pattern và thuộc
                    tính của tag. UC22: transfer.amount là số tiền Service đã kiểm tra trước khi
                    tạo QR. fmt định dạng số để khách đối chiếu.
                --%>
                <dd><%--
                    --------------------------------------------------------------------------
                    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                    --------------------------------------------------------------------------

                    [M5 3 - GIẢI THÍCH CODE]

                    ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Số tiền trên QR
                    startVietQrTransfer tạo VietQrTransferResponse -> ProcessPaymentServlet đặt transfer vào request ->
                    forward vietqr.jsp. EL transfer.amount đọc getter; hiển thị này chưa phải Payment Completed.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                    các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                    --------------------------------------------------------------------------
                --%>
                <fmt:formatNumber value="${transfer.amount}" pattern="#,##0"/> VNĐ</dd>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử dt. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                    dựng tại vị trí này. Mở nhãn của một mục.
                --%>
                <dt>Nội dung chuyển khoản</dt>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị mã tham chiếu duy nhất của lần VietQR bằng c:out để escape ký tự HTML.
                --%>
                <dd><c:out value="${transfer.reference}"/></dd>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ hoặc khối dl đã mở, kết thúc phạm vi nội dung tương ứng.
            --%>
            </dl>

            <%--
                --------------------------------------------------------------------------
                [M5 3 - GIẢI THÍCH CODE]

                Form này gom các trường có name và gửi bằng POST tới
                ${pageContext.request.contextPath}/checkout/vietqr/confirm. Nút type=submit trong
                form mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên
                tham số rồi kiểm tra lại trước khi gọi Service.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : vietqr.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
                TÌM HÀM    : doPost
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <form method="post" action="${pageContext.request.contextPath}/checkout/vietqr/confirm">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá trị ban
                    đầu là sessionScope.checkoutCsrf. Người dùng không nhập trực tiếp, nhưng
                    backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                --%>
                <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Khai báo trường ẩn roomBookingId để gửi mã của từng phòng đặt trong form. Giá
                    trị ban đầu là <c:out value='${roomBookingId}'/>. Người dùng không nhập trực
                    tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                --%>
                <input type="hidden" name="roomBookingId" value="<c:out value='${roomBookingId}'/>">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Khai báo trường ẩn reference để gửi mã tham chiếu cần đối chiếu trong form. Giá
                    trị ban đầu là <c:out value='${transfer.reference}'/>. Người dùng không nhập
                    trực tiếp, nhưng backend vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
                --%>
                <input type="hidden" name="reference" value="<c:out value='${transfer.reference}'/>">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhãn cho ô nhập bankReference. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <label for="bankReference">Mã giao dịch ngân hàng</label>
                <%--
                    [M5 2 - LUỒNG PHỤ]

                    UC22: Validate — required yêu cầu nhập mã ngân hàng; minlength=6 và
                    maxlength=160 giới hạn độ dài trên trình duyệt.
                    CheckoutServiceImpl.confirmVietQrTransfer còn kiểm định dạng mã, tham chiếu,
                    đúng phòng, trạng thái Pending và số tiền. Mở tiếp
                    ConfirmVietQrTransferServlet.doPost rồi hàm Service tương ứng.

                    [M5 3 - GIẢI THÍCH CODE]

                    Khai báo ô nhập/lựa chọn bankReference để gửi mã giao dịch ngân hàng để truy vết
                    khoản chuyển khoản trong form. Trình duyệt kiểm bắt buộc nhập, minlength=6,
                    maxlength=160 trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                --%>
                <input id="bankReference" name="bankReference" required minlength="6" maxlength="160" autocomplete="off">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn thông tin hoặc hướng dẫn class='checkout-qr-note'. Các biểu thức
                    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS,
                    còn id có thể được JavaScript tìm để xử lý giao diện.
                --%>
                <p class="checkout-qr-note">Chỉ xác nhận sau khi đã kiểm tra tài khoản ngân hàng nhận đủ tiền.</p>
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Nút demo Lễ tân xác nhận đã nhận đủ tiền. Sau khi đối chiếu tiền thực nhận, lễ
                    tân xác nhận đủ tiền bằng mã ngân hàng. Hệ thống kiểm tra đúng lần chuyển khoản
                    rồi cập nhật trả phòng và mở biên nhận.

                    [M5 2 - LUỒNG PHỤ]

                    Mã không đúng phòng, giao dịch đã xử lý hoặc số dư/điều kiện thay đổi thì
                    Servlet đưa lỗi về hóa đơn; Service kiểm tra trước cập nhật.

                    [M5 3 - GIẢI THÍCH CODE]

                    Bấm nút gửi POST tới ${pageContext.request.contextPath}/checkout/vietqr/confirm,
                    kèm csrfToken, roomBookingId, reference, bankReference.
                    ConfirmVietQrTransferServlet gọi confirmVietQrTransfer với mã lần thu và
                    bankReference. Đạt điều kiện mới ghi nhận thanh toán, checkout và redirect sang
                    summary; lỗi quay về hóa đơn với checkoutError.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : vietqr.jsp / nút Lễ tân xác nhận đã nhận đủ tiền
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
                    TÌM HÀM    : doPost
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <%--
                    --------------------------------------------------------------------------
                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    NÚT DEMO  : Lễ tân xác nhận đã nhận đủ tiền
                    ĐANG XEM  : web/views/checkout/vietqr.jsp
                    REQUEST   : POST ${pageContext.request.contextPath}/checkout/vietqr/confirm
                    SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
                    TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                    SERVICE / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
                    TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
                    SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
                    TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
                    DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                    TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                    TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
                    DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                    TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                    TÌM HÀM   : updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
                    DAO / MỞ FILE: src/java/com/grandhaven/dao/FolioDao.java
                    TÌM HÀM   : update(Connection conn,Folio folio)
                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
                    TÌM HÀM   : update(Connection conn,Folio folio)
                    DAO / MỞ FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
                    TÌM HÀM   : updateCheckOutActual(Connection conn,int roomBookingId)
                    SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
                    TÌM HÀM   : updateCheckOutActual(Connection conn,int roomBookingId)
                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
                    TÌM HÀM   : getRoomBookingId()
                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
                    TÌM HÀM   : getAmount()
                    MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Folio.java
                    TÌM HÀM   : getFolioStatus()
                    KẾT QUẢ   : kiểm đúng phòng, Pending, tiền → complete() → CheckoutSummaryServlet.doGet → summary.jsp
                    CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                    --------------------------------------------------------------------------
                --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Lễ tân xác nhận đã nhận đủ tiền

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/vietqr/confirm. Các name gửi đi
    trước nút: csrfToken, roomBookingId, reference, bankReference.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: kiểm đúng phòng, Pending, tiền → complete() → CheckoutSummaryServlet.doGet →
    summary.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: CheckoutService.confirmVietQrTransfer -> CheckoutServiceImpl.confirmVietQrTransfer.
    Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có
    đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Lễ tân xác nhận đã nhận đủ tiền</button>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các thẻ mở
                bên trên xác định phạm vi dữ liệu và bố cục của phần này.
            --%>
            </form>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ section, kết thúc phần nội dung của màn hình. Các thẻ mở bên trên xác định phạm vi
        dữ liệu và bố cục của phần này.
    --%>
    </section>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
    liệu và bố cục của phần này.
--%>
</div>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Tải JavaScript từ ${pageContext.request.contextPath}/assets/js/checkout-reception.js?v=20261103
    để xử lý thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS
    ở đường dẫn này.
--%>
<script src="${pageContext.request.contextPath}/assets/js/checkout-reception.js?v=20261103"></script>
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
