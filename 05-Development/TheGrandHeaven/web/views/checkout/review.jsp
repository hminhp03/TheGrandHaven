<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/review.jsp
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
    FILE       : web/views/checkout/review.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm selectStar; Gửi đánh giá.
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

    Nạp thư viện JSTL core với tiền tố c để dùng điều kiện, vòng lặp và c:out. JSP dùng các tag này
    đọc dữ liệu do Servlet truyền, thay cho viết Java/SQL trực tiếp trong trang.
--%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử HTML. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Khai báo HTML5 để trình duyệt hiển thị theo chế độ chuẩn.
--%>
<!DOCTYPE html>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử html. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Mở tài liệu HTML.
--%>
<html lang="vi">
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
    <title>Đánh Giá Kỳ Nghỉ — The Grand Haven</title>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Chuẩn bị sẵn kết nối đến máy chủ tài nguyên để tải font nhanh hơn.
    --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Chuẩn bị sẵn kết nối đến máy chủ tài nguyên để tải font nhanh hơn.
    --%>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên
        https://fonts.googleapis.com/css2?family=Playfair+Display:wght@500;600;700&family=Inter:wght@300;400;500;600;700&display=swap
        để trình duyệt áp dụng kiểu chữ hoặc CSS.
    --%>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@500;600;700&family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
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

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/checkout-module.css?v=20261103 để trình duyệt áp
        dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout-module.css?v=20261103">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ head, kết thúc phần cấu hình và tài nguyên HTML. Các thẻ mở bên trên xác định phạm vi
    dữ liệu và bố cục của phần này.
--%>
</head>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử body. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Mở phần nội dung người dùng thấy với lớp CSS pt-body checkout-page
    checkout-review-page.
--%>
<body class="pt-body checkout-page checkout-review-page">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP portalActive bằng đối tượng hồ sơ chi phí (folio). Các tag và phần bố cục phía sau
    dùng biến này trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="portalActive" value="folio"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/fragments/portal-header.jspf vào trang khi JSP được biên dịch.
    Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/fragments/portal-header.jspf" %>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Mở nội dung chính của màn hình class='checkout-guest-content'. Các biểu thức EL/JSTL bên trong
    sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
    xử lý giao diện.
--%>
<main class="checkout-guest-content">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử header. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Mở phần đầu của khu vực với lớp CSS checkout-heading.
    --%>
    <header class="checkout-heading">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='rc-eyebrow'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="rc-eyebrow">The Grand Haven · Guest Portal</div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h1. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h1>Đánh giá kỳ nghỉ</h1>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <p>Chia sẻ trải nghiệm sau khi trả phòng để chúng tôi phục vụ quý khách tốt hơn.</p>
        <%--
            --------------------------------------------------------------------------
            [M5 1 - LUỒNG CHÍNH]

            Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

            [M5 3 - GIẢI THÍCH CODE]

            Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/guest/folio. Các giá trị
            trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở; request mới được
            Servlet của URL đó xử lý.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            ĐANG XEM   : review.jsp
            MỞ FILE    : src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java
            TÌM HÀM    : doGet
            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang
            demo
            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

            --------------------------------------------------------------------------
        --%>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/guest/folio">&larr; Về Folio của tôi</a>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ hoặc khối header đã mở, kết thúc phạm vi nội dung tương ứng.
    --%>
    </header>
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

                Xuất thông báo lỗi hiển thị trên trang (errorMessage) ra HTML. c:out mặc định
                escape ký tự HTML để dữ liệu như mô tả hoặc nhận xét được hiển thị thành chữ, tránh
                bị trình duyệt hiểu là thẻ/script.
            --%>
            <c:out value="${errorMessage}"/>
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

                Xuất thông báo thao tác thành công (successMessage) ra HTML. c:out mặc định escape
                ký tự HTML để dữ liệu như mô tả hoặc nhận xét được hiển thị thành chữ, tránh bị
                trình duyệt hiểu là thẻ/script.
            --%>
            <c:out value="${successMessage}"/>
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

        Mở nhóm bố cục của màn hình class='card review-card'. Các biểu thức EL/JSTL bên trong sẽ
        điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm
        để xử lý giao diện.
    --%>
    <div class="card review-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h2. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h2 class="section-title">Trải nghiệm của quý khách</h2>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn class='section-subtitle'. Các biểu thức EL/JSTL bên
            trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
            JavaScript tìm để xử lý giao diện.
        --%>
        <p class="section-subtitle">Ý kiến đóng góp quý báu giúp chúng tôi nâng tầm chất lượng dịch vụ</p>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng đầu
            tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết định hiện
            nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
        --%>
        <c:choose>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: cờ kỳ nghỉ đã có đánh giá (alreadyReviewed) thỏa điều kiện
                trong test. Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi
                HTML. Trong c:choose chỉ nhánh when đầu tiên đúng được chọn. Đây là điều kiện hiển
                thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            <c:when test="${alreadyReviewed}">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở nhóm bố cục của màn hình class='reviewed-badge'. Các biểu thức EL/JSTL bên
                    trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể
                    được JavaScript tìm để xử lý giao diện.
                --%>
                <div class="reviewed-badge">

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình class='reviewed-stars'. Các biểu thức EL/JSTL
                        bên trong sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id
                        có thể được JavaScript tìm để xử lý giao diện.
                    --%>
                    <div class="reviewed-stars">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Lấy danh sách  rồi lần lượt gán mỗi phần tử vào biến trong var. Các
                            biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng phí, payment
                            hoặc số liệu báo cáo; vòng lặp không tự chạy SQL.
                        --%>
                        <c:forEach begin="1" end="${existingReview.starRating}">★</c:forEach><c:forEach begin="${existingReview.starRating + 1}" end="5">☆</c:forEach>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <div style="font-weight: 600; font-size: 16px;">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị số sao Service đọc từ review đã lưu bằng c:out để escape
                            ký tự HTML.
                        --%>
                        Quý khách đã gửi đánh giá (<c:out value="${existingReview.starRating}"/>/5 sao)
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền
                        dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    <p style="color: var(--text-muted); font-size: 14px; text-align: center; font-style: italic;">
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của
                            tag. Hiển thị nhận xét Service đọc từ review đã lưu bằng c:out để
                            escape ký tự HTML.
                        --%>
                        "<%--
                            ------------------------------------------------------------------------
                            ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                            ------------------------------------------------------------------------

                            [M5 3 - GIẢI THÍCH CODE]

                            ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Đánh giá đã lưu
                            ReviewDaoImpl đọc review -> ReviewServiceImpl.getReviewByBookingId trả ReviewResponse ->
                            SubmitReviewServlet.doGet setAttribute existingReview/alreadyReviewed -> JSP đọc reviewText. Đây là
                            chiều đọc lại sau redirect, không phải nội dung tự lưu ở browser.

                            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                            SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                            các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                            ------------------------------------------------------------------------
                        --%>
                        <c:out value="${existingReview.reviewText}"/>"
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền
                        dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                        JavaScript tìm để xử lý giao diện.
                    --%>
                    </p>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                    định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </div>
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/index.jsp. Các
                    giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                    request mới được Servlet của URL đó xử lý.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : review.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-secondary">Về trang chủ</a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện:  thỏa điều kiện trong test. Đúng thì server dựng nội dung trong
                khối; sai thì bỏ khối này khỏi HTML. Trong c:choose chỉ nhánh when đầu tiên đúng
                được chọn. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            </c:when>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào phía
                trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
            --%>
            <c:otherwise>
                <%--
                    --------------------------------------------------------------------------
                    [M5 3 - GIẢI THÍCH CODE]

                    Form này gom các trường có name và gửi bằng POST tới
                    ${pageContext.request.contextPath}/checkout/review. Nút type=submit trong form
                    mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham
                    số rồi kiểm tra lại trước khi gọi Service.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : review.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                    TÌM HÀM    : doPost
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <form action="${pageContext.request.contextPath}/checkout/review" method="POST">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo trường ẩn csrfToken để gửi giá trị csrfToken trong form. Giá trị ban đầu
                là sessionScope.checkoutCsrf. Người dùng không nhập trực tiếp, nhưng backend vẫn
                phải đối chiếu vì dữ liệu HTTP có thể bị sửa.
            --%>
            <input type="hidden" name="csrfToken" value="${sessionScope.checkoutCsrf}"/>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ
                        được dựng tại vị trí này.
                    --%>
                    <!-- Booking ID -->

                    <div class="form-group">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập bookingId. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label for="bookingId">Mã đơn đặt phòng (Booking ID):</label>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo ô nhập/lựa chọn bookingId để gửi mã lượt đặt tổng trong form.
                            Giá trị ban đầu là <c:out value=. Trình duyệt kiểm bắt buộc nhập, min=1
                            trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                        --%>
                        <input type="number" id="bookingId" name="bookingId" class="form-control"
                               value="<c:out value="${bookingId}"/>" required min="1"/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ
                        được dựng tại vị trí này.
                    --%>
                    <!-- Star selection -->

                    <div class="form-group" style="text-align: center;">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label>Đánh giá số sao:</label>

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhóm bố cục của màn hình id='starContainer'
                            class='star-rating-container'. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <div class="star-rating-container" id="starContainer">
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Khách chọn số sao trước khi gửi đánh giá.

                                [M5 2 - LUỒNG PHỤ]

                                Khi bấm Gửi đánh giá, Service kiểm tra lại số sao và điều kiện lưu.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm sao gọi selectStar(1) để cập nhật điểm đang chọn và trường
                                starRating trên form. Đánh giá chưa được lưu; phải bấm Gửi đánh giá
                                mới gửi POST về Servlet.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : review.jsp
                                GIỮ FILE   : web/views/checkout/review.jsp
                                TÌM HÀM    : selectStar
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3
                                ngay cạnh đoạn vừa tìm
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <button type="button" class="star-label" onclick="selectStar(1)" aria-label="1 sao" aria-pressed="false">★</button>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Khách chọn số sao trước khi gửi đánh giá.

                                [M5 2 - LUỒNG PHỤ]

                                Khi bấm Gửi đánh giá, Service kiểm tra lại số sao và điều kiện lưu.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm sao gọi selectStar(2) để cập nhật điểm đang chọn và trường
                                starRating trên form. Đánh giá chưa được lưu; phải bấm Gửi đánh giá
                                mới gửi POST về Servlet.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : review.jsp
                                GIỮ FILE   : web/views/checkout/review.jsp
                                TÌM HÀM    : selectStar
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3
                                ngay cạnh đoạn vừa tìm
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <button type="button" class="star-label" onclick="selectStar(2)" aria-label="2 sao" aria-pressed="false">★</button>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Khách chọn số sao trước khi gửi đánh giá.

                                [M5 2 - LUỒNG PHỤ]

                                Khi bấm Gửi đánh giá, Service kiểm tra lại số sao và điều kiện lưu.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm sao gọi selectStar(3) để cập nhật điểm đang chọn và trường
                                starRating trên form. Đánh giá chưa được lưu; phải bấm Gửi đánh giá
                                mới gửi POST về Servlet.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : review.jsp
                                GIỮ FILE   : web/views/checkout/review.jsp
                                TÌM HÀM    : selectStar
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3
                                ngay cạnh đoạn vừa tìm
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <button type="button" class="star-label" onclick="selectStar(3)" aria-label="3 sao" aria-pressed="false">★</button>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Khách chọn số sao trước khi gửi đánh giá.

                                [M5 2 - LUỒNG PHỤ]

                                Khi bấm Gửi đánh giá, Service kiểm tra lại số sao và điều kiện lưu.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm sao gọi selectStar(4) để cập nhật điểm đang chọn và trường
                                starRating trên form. Đánh giá chưa được lưu; phải bấm Gửi đánh giá
                                mới gửi POST về Servlet.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : review.jsp
                                GIỮ FILE   : web/views/checkout/review.jsp
                                TÌM HÀM    : selectStar
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3
                                ngay cạnh đoạn vừa tìm
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <button type="button" class="star-label" onclick="selectStar(4)" aria-label="4 sao" aria-pressed="false">★</button>
                            <%--
                                --------------------------------------------------------------------
                                [M5 1 - LUỒNG CHÍNH]

                                Khách chọn số sao trước khi gửi đánh giá.

                                [M5 2 - LUỒNG PHỤ]

                                Khi bấm Gửi đánh giá, Service kiểm tra lại số sao và điều kiện lưu.

                                [M5 3 - GIẢI THÍCH CODE]

                                Bấm sao gọi selectStar(5) để cập nhật điểm đang chọn và trường
                                starRating trên form. Đánh giá chưa được lưu; phải bấm Gửi đánh giá
                                mới gửi POST về Servlet.

                                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                                ĐANG XEM   : review.jsp
                                GIỮ FILE   : web/views/checkout/review.jsp
                                TÌM HÀM    : selectStar
                                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                                CẦN ĐỌC    : Tìm thẻ nút/form hoặc hàm JavaScript; đọc M5 1/M5 3
                                ngay cạnh đoạn vừa tìm
                                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                                --------------------------------------------------------------------
                            --%>
                            <button type="button" class="star-label" onclick="selectStar(5)" aria-label="5 sao" aria-pressed="false">★</button>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên
                            xác định phạm vi dữ liệu và bố cục của phần này.
                        --%>
                        </div>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo trường ẩn starRating để gửi điểm sao khách chọn trong form.
                            Giá trị ban đầu là 5. Người dùng không nhập trực tiếp, nhưng backend
                            vẫn phải đối chiếu vì dữ liệu HTTP có thể bị sửa. Trình duyệt kiểm bắt
                            buộc nhập trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                        --%>
                        <input type="hidden" id="starRating" name="starRating" value="5" required/>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ
                        được dựng tại vị trí này.
                    --%>
                    <!-- Review Text -->

                    <div class="form-group">

                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở nhãn cho ô nhập reviewText. Các biểu thức EL/JSTL bên trong sẽ điền
                            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <label for="reviewText">Cảm nhận chi tiết:</label>
                        <%--
                            [M5 2 - LUỒNG PHỤ]

                            UC23: Validate — Form yêu cầu nhận xét và giới hạn minlength=10,
                            maxlength=5000. Backend validateContent dùng strip rồi kiểm độ dài thực
                            tế và từ chặn. Vì vậy nhận xét chỉ chứa khoảng trắng có thể bị Service
                            từ chối. Mở tiếp ReviewServiceImpl.validateContent và
                            SubmitReviewServlet.doPost để chỉ lỗi trả lại form.

                            [M5 3 - GIẢI THÍCH CODE]

                            Khai báo ô nhập/lựa chọn reviewText để gửi nội dung nhận xét của khách
                            trong form. Trình duyệt kiểm bắt buộc nhập, minlength=10, maxlength=5000
                            trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
                        --%>
                        <textarea id="reviewText" name="reviewText" class="form-control" rows="5"
                                  minlength="10" maxlength="5000" placeholder="Hãy chia sẻ về phòng nghỉ, liệu trình Spa hoặc thực đơn dinh dưỡng..." required></textarea>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác
                        định phạm vi dữ liệu và bố cục của phần này.
                    --%>
                    </div>

                    <%--
                        --------------------------------------------------------------------------
                        [M5 1 - LUỒNG CHÍNH]

                        Nút demo Gửi đánh giá. Khách chọn sao, nhập nhận xét và gửi đánh giá cho
                        booking. Hệ thống kiểm tra nội dung và điều kiện kỳ nghỉ rồi lưu. Trang đọc
                        lại để hiển thị đánh giá đã gửi.

                        [M5 2 - LUỒNG PHỤ]

                        Sao/nội dung sai, không đúng Guest sở hữu, chưa trả hết phòng, quá 30 ngày
                        hoặc đã đánh giá thì bị chặn. doPost hiện thông báo trên review.jsp.

                        [M5 3 - GIẢI THÍCH CODE]

                        Bấm nút gửi POST tới ${pageContext.request.contextPath}/checkout/review, kèm
                        csrfToken, bookingId, starRating, reviewText. SubmitReviewServlet.doPost gắn
                        tài khoản trong session rồi gọi submitReview. Hợp lệ thì redirect để GET đọc
                        lại đánh giá; không hợp lệ thì forward về form cùng errorMessage.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : review.jsp / nút Gửi đánh giá
                        MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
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

                        NÚT DEMO  : Gửi đánh giá
                        ĐANG XEM  : web/views/checkout/review.jsp
                        REQUEST   : POST ${pageContext.request.contextPath}/checkout/review
                        SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                        TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
                        SERVICE / MỞ FILE: src/java/com/grandhaven/service/ReviewService.java
                        TÌM HÀM   : submitReview(ReviewRequest request)
                        SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
                        TÌM HÀM   : submitReview(ReviewRequest request)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                        TÌM HÀM   : findGuestProfile(Connection conn,int accountId,int bookingId)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                        TÌM HÀM   : findGuestProfile(Connection conn,int accountId,int bookingId)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
                        TÌM HÀM   : findCheckoutTime(Connection conn,int bookingId)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
                        TÌM HÀM   : findCheckoutTime(Connection conn,int bookingId)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/ReviewDao.java
                        TÌM HÀM   : existsByBookingId
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - existsByBookingId(int bookingId)
                        - existsByBookingId(java.sql.Connection conn,int bookingId)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
                        TÌM HÀM   : existsByBookingId
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - existsByBookingId(int bookingId)
                        - existsByBookingId(java.sql.Connection conn,int bookingId)
                        DAO / MỞ FILE: src/java/com/grandhaven/dao/ReviewDao.java
                        TÌM HÀM   : insert
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - insert(Review review)
                        - insert(java.sql.Connection conn,Review review)
                        SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
                        TÌM HÀM   : insert
                        CHỌN HÀM  : Khớp tham số với lời gọi vừa chỉ; các khai báo có thật trong file:
                        - insert(Review review)
                        - insert(Connection conn,Review review)
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReviewRequest.java
                        TÌM HÀM   : getBookingId()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/request/ReviewRequest.java
                        TÌM HÀM   : getStarRating()
                        MODEL/DTO / MỞ FILE: src/java/com/grandhaven/model/Review.java
                        TÌM HÀM   : setReviewText(String reviewText)
                        KẾT QUẢ   : validateContent() → kiểm quyền, checkout, thời hạn, trùng → lưu → SubmitReviewServlet.doGet → review.jsp
                        CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                        --------------------------------------------------------------------------
                    --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Gửi đánh giá

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: POST ${pageContext.request.contextPath}/checkout/review. Các name gửi đi trước nút:
    csrfToken, bookingId, starRating, reviewText.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: validateContent() → kiểm quyền, checkout, thời hạn, trùng → lưu →
    SubmitReviewServlet.doGet → review.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
    TÌM HÀM : doPost
    NHÁNH ĐANG DEMO: ReviewService.submitReview -> ReviewServiceImpl.submitReview. Tìm ĐIỂM TRÌNH BÀY
    VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến
    DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-gold">Gửi đánh giá</button>
                    <%--
                        --------------------------------------------------------------------------
                        [M5 1 - LUỒNG CHÍNH]

                        Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                        [M5 3 - GIẢI THÍCH CODE]

                        Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/index.jsp.
                        Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần
                        mở; request mới được Servlet của URL đó xử lý.

                        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                        ĐANG XEM   : review.jsp
                        MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
                        TÌM HÀM    : doGet
                        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                        CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                        nhánh đang demo
                        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                        --------------------------------------------------------------------------
                    --%>
                    <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-secondary">Để sau</a>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các
                    thẻ mở bên trên xác định phạm vi dữ liệu và bố cục của phần này.
                --%>
                </form>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Nhánh hiển thị dự phòng của c:choose. Nó chỉ được dựng khi không c:when nào phía
                trước thỏa điều kiện, nên không chạy đồng thời với các nhánh when.
            --%>
            </c:otherwise>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm lựa chọn giao diện: server xét các c:when theo thứ tự, chọn nhánh đúng đầu
            tiên; nếu không có nhánh đúng thì dùng c:otherwise. Các nhánh có thể quyết định hiện
            nút thanh toán, nhãn trạng thái hoặc nội dung thay thế.
        --%>
        </c:choose>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
        liệu và bố cục của phần này.
    --%>
    </div>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ main, kết thúc nội dung chính. Các thẻ mở bên trên xác định phạm vi dữ liệu và bố cục
    của phần này.
--%>
</main>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Nạp JavaScript từ src hoặc mở vùng xử lý sự kiện ở trình duyệt. Bắt đầu đoạn JavaScript xử lý
    giao diện sau khi JSP đã dựng HTML.
--%>
<script>
    <%--
        [M5 1 - LUỒNG CHÍNH]

        Khi em bấm một ngôi sao, nút gọi hàm này với số sao tương ứng. Hàm cập nhật trường
        starRating và trạng thái hiển thị sao ngay trong trình duyệt. Khi em bấm Gửi đánh giá, form
        mới gửi số sao đã chọn cùng bookingId và reviewText. ReviewServiceImpl kiểm tra dữ liệu lại
        trước khi lưu.

        [M5 3 - GIẢI THÍCH CODE]

        Khai báo hàm JavaScript selectStar để nút hoặc sự kiện của trang gọi khi thao tác. Nhận số
        sao khi khách bấm nút và đồng bộ ô dữ liệu gửi đi với phần hiển thị.
    --%>
    function selectStar(rating) {
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Tìm phần tử theo id rồi đọc hoặc cập nhật giá trị/trạng thái của phần tử theo lời gọi.
            Tìm ô ẩn starRating trong form để ghi lại lựa chọn của khách.
        --%>
        const ratingInput = document.getElementById('starRating');
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Kiểm tra điều kiện JavaScript và thực hiện nhánh gắn với if khi kết quả đúng. Thoát sớm
            nếu trang đang hiện đánh giá đã lưu nên không có form nhập.
        --%>
        if (!ratingInput) { return; }
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với lời
            gọi hoặc cấu hình bao quanh. Gán giá trị cho ô starRating. Nút Gửi đánh giá sẽ gửi giá
            trị này.
        --%>
        ratingInput.value = rating;
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Chọn phần tử DOM theo CSS selector để xử lý các phần tử giao diện phù hợp. Lấy danh
            sách các nút sao trong starContainer để cập nhật từng nút.
        --%>
        const stars = document.querySelectorAll('#starContainer .star-label');
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Duyệt từng phần tử và chạy callback để cập nhật phần tử, ví dụ màu của từng ngôi sao.
            Duyệt từng sao theo thứ tự. index bắt đầu từ 0 nên index nhỏ hơn rating là sao đã chọn.
        --%>
        stars.forEach((star, index) => {
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Gán thuộc tính DOM, chẳng hạn trạng thái chọn sao cho công cụ hỗ trợ truy cập. Đồng
                bộ trạng thái nhấn để công cụ hỗ trợ đọc được sao nào đang được chọn.
            --%>
            star.setAttribute('aria-pressed', String(index < rating));
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Kiểm tra điều kiện JavaScript và thực hiện nhánh gắn với if khi kết quả đúng. Tách
                sao đã chọn và sao chưa chọn để gán màu tương ứng.
            --%>
            if (index < rating) {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Gán thuộc tính style để cập nhật hiển thị của phần tử trong trình duyệt. Đặt
                    màu của sao ngay trên giao diện, giá trị gửi đi nằm ở ô starRating.
                --%>
                star.style.color = 'var(--star-gold)';
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Chạy nhánh còn lại khi điều kiện JavaScript tương ứng không đúng. Nếu sao không
                thuộc phần được chọn thì chuyển sang cách hiển thị còn lại.
            --%>
            } else {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Gán thuộc tính style để cập nhật hiển thị của phần tử trong trình duyệt. Đặt
                    màu của sao ngay trên giao diện, giá trị gửi đi nằm ở ô starRating.
                --%>
                star.style.color = '#D1D5DB';
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
            --%>
            }
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
        --%>
        });
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
    --%>
    }

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với lời gọi
        hoặc cấu hình bao quanh.
    --%>
    // Default 5 stars selected
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đăng ký callback cho sự kiện được truyền vào, chẳng hạn trang tải xong hoặc bấm nút. Chạy
        phần khởi tạo khi trình duyệt đã tạo xong HTML để có thể tìm các phần tử bên dưới.
    --%>
    document.addEventListener('DOMContentLoaded', () => {
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Gọi hàm JavaScript selectStar với các đối số tại đây để thực hiện bước xử lý giao diện
            của khối. Khi mở form lần đầu, hiển thị mặc định 5 sao và đồng bộ ô ẩn.
        --%>
        selectStar(5);
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
    --%>
    });
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ hoặc khối script đã mở, kết thúc phạm vi nội dung tương ứng.
--%>
</script>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Tải JavaScript từ
    ${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1 để xử
    lý thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở
    đường dẫn này.
--%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Tải JavaScript từ
    ${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1 để xử lý
    thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở đường
    dẫn này.
--%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Tải JavaScript từ ${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1 để xử
    lý thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở
    đường dẫn này.
--%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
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
