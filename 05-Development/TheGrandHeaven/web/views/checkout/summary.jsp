<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/summary.jsp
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
    FILE       : web/views/checkout/summary.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm checkout; invoice.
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
    khi dựng HTML. CheckoutSummaryServlet đọc lại folio Paid rồi gắn invoice.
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
    <title>Xác Nhận Trả Phòng Thành Công — The Grand Haven</title>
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
    --------------------------------------------------------------------------
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử body. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị trí
    này. Mở phần nội dung người dùng thấy với lớp CSS reception-experience checkout-page. Luồng xem
    biên nhận. CheckoutSummaryServlet.doGet đọc lại hồ sơ bằng roomBookingId sau thao tác trả phòng.
    JSP nhận invoice trong request và hiển thị dữ liệu của hồ sơ Paid. Liên kết xem lại hóa đơn đi
    về /checkout/invoice với cùng mã phòng. Khi chứng minh nguồn dữ liệu biên nhận, em mở Servlet,
    chỉ generateConsolidatedInvoice và setAttribute invoice trước khi quay lại các biểu thức invoice
    trong

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    ĐANG XEM   : summary.jsp
    MỞ FILE    : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
    TÌM HÀM    : doGet
    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

    --------------------------------------------------------------------------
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

    Gán biến JSP rcCrumb bằng Checkout complete. Các tag và phần bố cục phía sau dùng biến này
    trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="rcCrumb" value="Checkout complete"/>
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
                tại vị trí này. UC22: Đây là giao diện biên nhận. CheckoutSummaryServlet chỉ
                forward đến JSP này sau khi đọc được folio Paid.
            --%>
            <h1>Departure complete</h1>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn class='rc-lede'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <p class="rc-lede">Review the receipt or return to your reception workspace.</p>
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

        Mở nhóm bố cục của màn hình class='card checkout-summary-card'. Các biểu thức EL/JSTL bên
        trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
        JavaScript tìm để xử lý giao diện.
    --%>
    <div class="card checkout-summary-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='success-icon'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="success-icon">✓</div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h2. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h2 class="title">Trả Phòng & Quyết Toán Thành Công!</h2>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn class='subtitle'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <p class="subtitle">Hồ sơ lưu trú đã được hoàn tất và đóng sổ thành công (Folio Paid).</p>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='receipt-box'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="receipt-box">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span style="color: var(--text-muted);">Mã hồ sơ (Folio ID):</span>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị invoice.folioId trong dữ liệu trang bằng c:out để escape ký tự
                    HTML.
                --%>
                <strong>#<c:out value="${invoice.folioId}"/></strong>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span style="color: var(--text-muted);">Căn Villa:</span>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị số villa đã gán cho phòng đặt bằng c:out để escape ký tự HTML.
                --%>
                <strong><c:out value="${invoice.villaNumber}"/></strong>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span style="color: var(--text-muted);">Mã đặt phòng (Booking ID):</span>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị invoice.bookingId trong dữ liệu trang bằng c:out để escape ký tự
                    HTML.
                --%>
                <strong>#<c:out value="${invoice.bookingId}"/></strong>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span style="color: var(--text-muted);">Trạng thái thanh toán:</span>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng class='status-badge'. Các biểu thức EL/JSTL
                    bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                    thể được JavaScript tìm để xử lý giao diện.
                --%>
                <span class="status-badge">ĐÃ THANH TOÁN (PAID)</span>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span style="color: var(--text-muted);">Bàn giao Villa:</span>

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span>Vacant / Đã bàn giao buồng phòng (Dirty)</span>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='receipt-row total'. Các biểu thức EL/JSTL bên
                trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="receipt-row total">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span>Tổng chi phí quyết toán:</span>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span><fmt:formatNumber value="${invoice.totalCharges}" pattern="#,##0"/> VNĐ</span>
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

            Mở nhóm bố cục của màn hình class='btn-group'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="btn-group">
            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                [M5 3 - GIẢI THÍCH CODE]

                Liên kết đưa trình duyệt tới
                ${pageContext.request.contextPath}/checkout/invoice?roomBookingId=${invoice.roomBookingId}.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : summary.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a href="${pageContext.request.contextPath}/checkout/invoice?roomBookingId=${invoice.roomBookingId}" class="btn btn-secondary">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
                --%>
                Xem lại hóa đơn chi tiết
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên trên xác
                định phạm vi dữ liệu và bố cục của phần này.
            --%>
            </a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: (mã tài khoản (sessionScope.accountId) đã có dữ liệu) và (vai
                trò cần kiểm tra (sessionScope.role) bằng 'Guest'). Đúng thì server dựng nội dung
                trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn
                kiểm tra lại khi nhận request.
            --%>
            <c:if test="${not empty sessionScope.accountId and sessionScope.role eq 'Guest'}">
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới
                    ${pageContext.request.contextPath}/checkout/review?bookingId=${invoice.bookingId}.
                    Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                    request mới được Servlet của URL đó xử lý.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : summary.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/checkout/review?bookingId=${invoice.bookingId}" class="btn btn-gold">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của
                        trang.
                    --%>
                    Đánh giá kỳ nghỉ (UC23) &rarr;
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên trên
                    xác định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
                tiếp tục được dựng theo những điều kiện riêng của nó.
            --%>
            </c:if>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: vai trò cần kiểm tra (sessionScope.role) bằng 'Receptionist'.
                Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là
                điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${sessionScope.role eq 'Receptionist'}">
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới
                    ${pageContext.request.contextPath}/reception/dashboard. Các giá trị trong query
                    string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở; request mới được Servlet
                    của URL đó xử lý.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : summary.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/booking/ReceptionDashboardServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/reception/dashboard" class="btn btn-secondary">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của
                        trang.
                    --%>
                    &larr; Về khu lễ tân
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên trên
                    xác định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </a>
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

                Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/index.jsp. Các giá
                trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở; request mới
                được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : summary.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-secondary">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
                --%>
                Trang chủ
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên trên xác
                định phạm vi dữ liệu và bố cục của phần này.
            --%>
            </a>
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
