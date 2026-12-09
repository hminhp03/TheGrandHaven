<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/dashboard.jsp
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
    FILE       : web/views/checkout/dashboard.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm Lọc doanh thu / xem chi tiết.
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
    <title>Bảng Điều Khiển Doanh Thu (Revenue Dashboard) — The Grand Haven</title>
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

        Tải JavaScript từ ${pageContext.request.contextPath}/assets/js/revenue-charts.js?v=1 để xử
        lý thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở
        đường dẫn này.
    --%>
    <script src="${pageContext.request.contextPath}/assets/js/revenue-charts.js?v=1"></script>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/reception-shell.css?v=20261030-2 để trình duyệt áp
        dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/reception-shell.css?v=20261030-2">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Tải JavaScript từ
        ${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261112-shell-4 để xử lý
        thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở
        đường dẫn này.
    --%>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261112-shell-4"></script>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ head, kết thúc phần cấu hình và tài nguyên HTML. Các thẻ mở bên trên xác định phạm vi
    dữ liệu và bố cục của phần này.
--%>
</head>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Dựng phần tử body. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
    trí này. Mở phần nội dung người dùng thấy với lớp CSS reception-experience checkout-page
    checkout-analytics-page.
--%>
<body class="reception-experience checkout-page checkout-analytics-page">
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP adminAnalyticsActive bằng revenue. Các tag và phần bố cục phía sau dùng biến này
    trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="adminAnalyticsActive" value="revenue"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP analyticsCrumb bằng Revenue dashboard. Các tag và phần bố cục phía sau dùng biến
    này trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="analyticsCrumb" value="Revenue dashboard"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/admin/fragments/analytics-top.jspf vào trang khi JSP được biên
    dịch. Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/admin/fragments/analytics-top.jspf" %>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Mở nhóm bố cục của màn hình class='checkout-workspace'. Các biểu thức EL/JSTL bên trong sẽ điền
    dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
    giao diện.
--%>
<div class="checkout-workspace">

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở nhóm bố cục của màn hình class='header-bar'. Các biểu thức EL/JSTL bên trong sẽ điền dữ
        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
        giao diện.
    --%>
    <div class="header-bar">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='header-title'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="header-title">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='rc-eyebrow'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="rc-eyebrow">Admin Operations</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h1. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h1>Revenue dashboard</h1>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                lý giao diện.
            --%>
            <p>Theo dõi doanh thu đã quyết toán, cơ cấu dịch vụ và phản hồi của khách.</p>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='quick-nav'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="quick-nav">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: (mã tài khoản (sessionScope.accountId) đã có dữ liệu) và (vai
                trò cần kiểm tra (sessionScope.role) bằng 'Receptionist'). Đúng thì server dựng nội
                dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend
                vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${not empty sessionScope.accountId and sessionScope.role eq 'Receptionist'}">
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới
                    ${pageContext.request.contextPath}/checkout/invoice. Các giá trị trong query
                    string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở; request mới được Servlet
                    của URL đó xử lý.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : dashboard.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/checkout/invoice" class="btn btn-secondary">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của
                        trang.
                    --%>
                    Hóa đơn trả phòng (UC21)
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

                Liên kết đưa trình duyệt tới
                ${pageContext.request.contextPath}/admin/report?year=${reportYear}&month=${reportMonth}.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : dashboard.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a href="${pageContext.request.contextPath}/admin/report?year=${reportYear}&amp;month=${reportMonth}" class="btn btn-gold">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn nội dung ngắn trong dòng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <span>Báo cáo công suất</span> &rarr;
            </a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: vai trò cần kiểm tra (sessionScope.role) bằng 'Admin'. Đúng thì
                server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều kiện
                hiển thị; backend vẫn kiểm tra lại khi nhận request.
            --%>
            <c:if test="${sessionScope.role eq 'Admin'}">
                <%--
                    --------------------------------------------------------------------------
                    [M5 1 - LUỒNG CHÍNH]

                    Em bấm liên kết để mở trang hoặc vị trí đích ghi tại href.

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa trình duyệt tới ${pageContext.request.contextPath}/admin/dashboard.
                    Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                    request mới được Servlet của URL đó xử lý.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    ĐANG XEM   : dashboard.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/admin/AdminDashboardServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <%--
                    --------------------------------------------------------------------------
                    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                    --------------------------------------------------------------------------

                    [M5 1 - LUỒNG CHÍNH]

                    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Về Trang quản trị

                    [M5 3 - GIẢI THÍCH CODE]

                    Liên kết đưa browser GET sang /admin/dashboard. Đây là điều hướng tới trang quản trị tổng, không
                    phải nút tính lại doanh thu.

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">&larr; Trang quản trị</a>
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

                ĐANG XEM   : dashboard.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-secondary">Trang chủ</a>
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

        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <!-- Stat Cards -->

    <div class="stats-grid">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-title'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-title">Tổng Doanh Thu Quyết Toán</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-value'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-value" style="color: var(--brand-green);">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đọc tổng doanh thu các nhóm (dashboard.totalRevenue) và định dạng theo '#,##0'.
                    Đây là bước trình bày số tiền hoặc tỷ lệ; giá trị nghiệp vụ đã được Java tính
                    trước và tag này không cập nhật database.
                --%>
                <fmt:formatNumber value="${dashboard.totalRevenue}" pattern="#,##0"/> VNĐ
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-subtitle'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-subtitle">Đã hoàn tất thanh toán</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-title'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-title">Doanh Thu Gói Nghỉ Dưỡng</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-value'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-value">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đọc doanh thu phòng và gói nghỉ dưỡng (dashboard.packageRevenue) và định dạng
                    theo '#,##0'. Đây là bước trình bày số tiền hoặc tỷ lệ; giá trị nghiệp vụ đã
                    được Java tính trước và tag này không cập nhật database.
                --%>
                <fmt:formatNumber value="${dashboard.packageRevenue}" pattern="#,##0"/> VNĐ
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-subtitle'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-subtitle">Retreat Packages</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-title'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-title">Doanh Thu Dịch Vụ Spa</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-value'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-value">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đọc doanh thu Spa (dashboard.spaRevenue) và định dạng theo '#,##0'. Đây là bước
                    trình bày số tiền hoặc tỷ lệ; giá trị nghiệp vụ đã được Java tính trước và tag
                    này không cập nhật database.
                --%>
                <fmt:formatNumber value="${dashboard.spaRevenue}" pattern="#,##0"/> VNĐ
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-subtitle'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-subtitle">Extra Spa Therapies</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-title'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-title">Doanh Thu Ẩm Thực F&B</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-value'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-value">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đọc doanh thu ăn uống (dashboard.fbRevenue) và định dạng theo '#,##0'. Đây là
                    bước trình bày số tiền hoặc tỷ lệ; giá trị nghiệp vụ đã được Java tính trước và
                    tag này không cập nhật database.
                --%>
                <fmt:formatNumber value="${dashboard.fbRevenue}" pattern="#,##0"/> VNĐ
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-subtitle'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-subtitle">A-la-carte Meals & Drinks</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-title'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-title">Đánh Giá Trung Bình (Review)</div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-value'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-value" style="color: #F59E0B;">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Định dạng số tiền hoặc tỷ lệ đã có trong dữ liệu server theo pattern và thuộc
                    tính của tag. Định dạng điểm sao trung bình được truy vấn từ review trong kỳ để
                    hiển thị. Phép tính nghiệp vụ thực hiện ở Java.
                --%>
                ★ <fmt:formatNumber value="${dashboard.averageRating}" pattern="0.0"/> / 5.0
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-subtitle'. Các biểu thức EL/JSTL bên trong
                sẽ điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-subtitle">Phản hồi khách hàng (UC23)</div>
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
        --------------------------------------------------------------------------
        [M5 3 - GIẢI THÍCH CODE]

        Form này gom các trường có name và gửi bằng GET tới
        ${pageContext.request.contextPath}/admin/analytics/revenue. Nút type=submit trong form mới
        gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham số rồi kiểm tra
        lại trước khi gọi Service.

        [M5 4 - FILE VÀ HÀM MỞ TIẾP]

        ĐANG XEM   : dashboard.jsp
        MỞ FILE    : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
        TÌM HÀM    : doGet
        CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
        SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

        --------------------------------------------------------------------------
    --%>
    <form method="GET" action="${pageContext.request.contextPath}/admin/analytics/revenue" class="table-card revenue-filter">
        <%--
            [M5 2 - LUỒNG PHỤ]

            UC24: Validate — Hai trường ngày dùng type=date và required để có dữ liệu đầu vào trên
            form. Quan hệ giữa hai ngày được RevenueDashboardServlet.doGet và
            AnalyticsServiceImpl.getRevenueDashboardData kiểm lại: ngày cuối không trước ngày đầu và
            tối đa 5 năm.

            [M5 3 - GIẢI THÍCH CODE]

            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server
            dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
        --%>
        <label>Từ ngày <input type="date" name="start" value="${startDate}" required/></label>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <label>Đến ngày <input type="date" name="end" value="${endDate}" required/></label>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhãn cho ô nhập tương ứng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <label>Chi tiết bộ phận <select name="category">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là ''. Người dùng thấy nhãn ở bên trong thẻ,
                còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="">Tất cả</option>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là 'M2'. Người dùng thấy nhãn ở bên trong thẻ,
                còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="M2" ${category eq 'M2' ? 'selected' : ''}>Rooms / Packages</option>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là 'M3'. Người dùng thấy nhãn ở bên trong thẻ,
                còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="M3" ${category eq 'M3' ? 'selected' : ''}>Spa</option>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là 'M4'. Người dùng thấy nhãn ở bên trong thẻ,
                còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="M4" ${category eq 'M4' ? 'selected' : ''}>F&amp;B</option>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị lựa chọn có giá trị gửi lên là 'M6'. Người dùng thấy nhãn ở bên trong thẻ,
                còn Servlet nhận value của option được chọn qua name của select.
            --%>
            <option value="M6" ${category eq 'M6' ? 'selected' : ''}>Minibar / Laundry</option>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ select, kết thúc danh sách lựa chọn của một tham số form. Các thẻ mở bên trên
            xác định phạm vi dữ liệu và bố cục của phần này.
        --%>
        </select></label>
        <%--
            --------------------------------------------------------------------------
            [M5 1 - LUỒNG CHÍNH]

            Nút demo Lọc doanh thu / xem chi tiết. Admin chọn khoảng ngày và nhóm chi tiết rồi bấm
            lọc. Hệ thống tổng hợp folio Paid theo checkout thực tế; Servlet lọc bảng entries theo
            nhóm và hiển thị Dashboard.

            [M5 2 - LUỒNG PHỤ]

            Khoảng ngày thiếu, ngày cuối trước ngày đầu hoặc quá 5 năm thì báo lỗi. Quyền truy cập
            được kiểm trước truy vấn; kỳ không có dữ liệu có thể hiện tổng 0.

            [M5 3 - GIẢI THÍCH CODE]

            Bấm nút gửi GET tới ${pageContext.request.contextPath}/admin/analytics/revenue, kèm
            start, end, category. RevenueDashboardServlet.doGet lấy kỳ ngày, gọi báo cáo rồi lọc
            entries nếu có category. dashboard.jsp được dựng lại; lựa chọn nhóm thu hẹp bảng chi
            tiết, không tự tính lại các tổng theo nhóm đang chọn.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            ĐANG XEM   : dashboard.jsp / nút Lọc doanh thu / xem chi tiết
            MỞ FILE    : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
            TÌM HÀM    : doGet
            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

            --------------------------------------------------------------------------
        --%>
        <%--
            --------------------------------------------------------------------------
            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            NÚT DEMO  : Lọc doanh thu / xem chi tiết
            ĐANG XEM  : web/views/checkout/dashboard.jsp
            REQUEST   : GET ${pageContext.request.contextPath}/admin/analytics/revenue
            SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
            TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
            SERVICE / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
            TÌM HÀM   : getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
            SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
            TÌM HÀM   : getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
            DAO / MỞ FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
            TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
            SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
            TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
            TÌM HÀM   : getTotalRevenue()
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
            TÌM HÀM   : getEntries()
            MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
            TÌM HÀM   : getSourceModule()
            KẾT QUẢ   : kiểm ngày và Admin → SQL folio Paid/check_out_actual → Servlet lọc entries theo category → dashboard.jsp
            CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

            --------------------------------------------------------------------------
        --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Lọc doanh thu / xem chi tiết

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: GET ${pageContext.request.contextPath}/admin/analytics/revenue. Các name gửi đi
    trước nút: start, end, category.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: kiểm ngày và Admin → SQL folio Paid/check_out_actual → Servlet lọc entries theo
    category → dashboard.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
    TÌM HÀM : doGet
    NHÁNH ĐANG DEMO: AnalyticsService.getRevenueDashboardData ->
    AnalyticsServiceImpl.getRevenueDashboardData. Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải
    thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button class="btn btn-gold" type="submit">Lọc doanh thu / xem chi tiết</button>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
            server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
            diện.
        --%>
        <p>Đơn vị VND. Chỉ ghi nhận folio Paid, theo ngày trả phòng. Bộ lọc bộ phận áp dụng cho bảng chi tiết.
            Nút báo cáo công suất mở tháng của ngày kết thúc đang chọn.</p>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ form, kết thúc nhóm các trường sẽ được gửi cùng một lần submit. Các thẻ mở bên
        trên xác định phạm vi dữ liệu và bố cục của phần này.
    --%>
    </form>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Mở nhóm bố cục của màn hình class='table-card'. Các biểu thức EL/JSTL bên trong sẽ điền dữ
        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
        giao diện.
    --%>
    <div class="table-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h3>Chi tiết doanh thu theo bộ phận</h3>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở bảng thông tin hóa đơn hoặc báo cáo. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
            khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
            giao diện.
        --%>
        <table><thead><tr><th>Folio</th><th>Villa</th><th>Bộ phận</th><th>Khoản phí</th><th>VND</th></tr></thead><tbody>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Lấy danh sách danh sách các dòng chi tiết doanh thu (dashboard.entries) rồi lần lượt
            gán mỗi phần tử vào biến entry. Các biểu thức ở phần thân đọc phần tử hiện tại để tạo
            hàng phí, payment hoặc số liệu báo cáo; vòng lặp không tự chạy SQL.
        --%>
        <%--
            --------------------------------------------------------------------------
            ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
            --------------------------------------------------------------------------

            [M5 3 - GIẢI THÍCH CODE]

            ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Chi tiết doanh thu
            AnalyticsDaoImpl.findRevenue -> RevenueDashboardResponse -> Service -> RevenueDashboardServlet.
            Servlet lọc entries theo category rồi setAttribute dashboard -> JSP lặp entries; tổng và biểu đồ của
            kỳ không bị phép lọc entries này thay đổi.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
            các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

            --------------------------------------------------------------------------
        --%>
        <c:forEach items="${dashboard.entries}" var="entry"><tr>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <td><c:out value="${entry.folioId}"/></td><td><c:out value="${entry.villaNumber}"/></td>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <td><c:out value="${entry.sourceModule}"/></td><td><c:out value="${entry.description}"/></td>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <td><fmt:formatNumber value="${entry.amount}" pattern="#,##0"/></td>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên xác định phạm vi dữ liệu
            và bố cục của phần này.
        --%>
        </tr></c:forEach>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            JSTL xét điều kiện: (danh sách các dòng chi tiết doanh thu (dashboard.entries) chưa có
            dữ liệu hoặc danh sách rỗng) và (thông báo lỗi hiển thị trên trang (errorMessage) chưa
            có dữ liệu hoặc danh sách rỗng). Đúng thì server dựng nội dung trong khối; sai thì bỏ
            khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận
            request.
        --%>
        <c:if test="${empty dashboard.entries and empty errorMessage}"><tr><td colspan="5">Chưa có doanh thu phù hợp. Hãy kiểm tra ngày checkout, folio Paid và bộ phận đã chọn.</td></tr></c:if>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ hoặc khối tbody đã mở, kết thúc phạm vi nội dung tương ứng.
        --%>
        </tbody></table>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
        liệu và bố cục của phần này.
    --%>
    </div>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <!-- Charts -->

    <div class="charts-grid">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='chart-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="chart-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h3>Cơ cấu Doanh thu theo Nguồn Dịch vụ</h3>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tạo vùng vẽ biểu đồ có id='categoryChart'. JavaScript/Chart.js tìm đúng id để dựng
                biểu đồ từ dữ liệu dashboard; canvas tự nó chưa truy vấn hay tổng hợp doanh thu.
            --%>
            <canvas id="categoryChart" height="260"></canvas>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='chart-card'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="chart-card">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng
                tại vị trí này.
            --%>
            <h3>Xu hướng doanh thu theo tháng</h3>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tạo vùng vẽ biểu đồ có id='paymentMethodChart'. JavaScript/Chart.js tìm đúng id để
                dựng biểu đồ từ dữ liệu dashboard; canvas tự nó chưa truy vấn hay tổng hợp doanh
                thu.
            --%>
            <canvas id="paymentMethodChart" height="260"></canvas>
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

        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <!-- Payment Methods Detail Table -->

    <div class="table-card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Dựng phần tử h3. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
            vị trí này.
        --%>
        <h3 style="font-size: 16px; margin-bottom: 15px;">Chi tiết thanh toán theo phương thức</h3>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở bảng thông tin hóa đơn hoặc báo cáo. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
            khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
            giao diện.
        --%>
        <table>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử thead. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                dựng tại vị trí này. Nhóm dòng tên các cột ở đầu bảng.
            --%>
            <thead>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                    server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                    lý giao diện.
                --%>
                <tr>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Phương thức</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th style="text-align: right;">Tổng số tiền (VND)</th>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên xác định phạm vi
                    dữ liệu và bố cục của phần này.
                --%>
                </tr>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ hoặc khối thead đã mở, kết thúc phạm vi nội dung tương ứng.
            --%>
            </thead>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Dựng phần tử tbody. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được
                dựng tại vị trí này. Nhóm thân bảng chứa các dòng lấy từ dữ liệu trả về.
            --%>
            <tbody>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Lấy danh sách doanh thu nhóm theo phương thức thanh toán
                    (dashboard.revenueByMethod) rồi lần lượt gán mỗi phần tử vào biến entry. Các
                    biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng phí, payment hoặc số
                    liệu báo cáo; vòng lặp không tự chạy SQL.
                --%>
                <c:forEach items="${dashboard.revenueByMethod}" var="entry">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                        server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
                        xử lý giao diện.
                    --%>
                    <tr>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><strong><c:out value="${entry.key}"/></strong></td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td style="text-align: right; font-weight: 600;">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đọc entry.value và định dạng theo '#,##0'. Đây là bước trình bày số
                                tiền hoặc tỷ lệ; giá trị nghiệp vụ đã được Java tính trước và tag
                                này không cập nhật database.
                            --%>
                            <fmt:formatNumber value="${entry.value}" pattern="#,##0"/> VNĐ
                        </td>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên xác định phạm
                        vi dữ liệu và bố cục của phần này.
                    --%>
                    </tr>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần
                    tử còn lại, tạo các hàng HTML trước khi gửi về trình duyệt.
                --%>
                </c:forEach>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: doanh thu nhóm theo phương thức thanh toán
                    (dashboard.revenueByMethod) chưa có dữ liệu hoặc danh sách rỗng. Đúng thì
                    server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều
                    kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                --%>
                <c:if test="${empty dashboard.revenueByMethod}">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở một hàng trong bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                        server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
                        xử lý giao diện.
                    --%>
                    <tr>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td colspan="2" style="text-align: center; color: var(--text-muted); padding: 16px;">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí
                                này của trang.
                            --%>
                            Chưa có giao dịch quyết toán.
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Đóng thẻ td, kết thúc một ô dữ liệu. Các thẻ mở bên trên xác định phạm
                            vi dữ liệu và bố cục của phần này.
                        --%>
                        </td>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đóng thẻ tr, kết thúc một hàng của bảng. Các thẻ mở bên trên xác định phạm
                        vi dữ liệu và bố cục của phần này.
                    --%>
                    </tr>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ
                    đóng tiếp tục được dựng theo những điều kiện riêng của nó.
                --%>
                </c:if>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ hoặc khối tbody đã mở, kết thúc phạm vi nội dung tương ứng.
            --%>
            </tbody>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ table, kết thúc bảng kết quả hiển thị. Các thẻ mở bên trên xác định phạm vi dữ
            liệu và bố cục của phần này.
        --%>
        </table>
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

    Nạp JavaScript từ src hoặc mở vùng xử lý sự kiện ở trình duyệt. Bắt đầu đoạn JavaScript xử lý
    giao diện sau khi JSP đã dựng HTML.
--%>
<script>
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Đăng ký callback cho sự kiện được truyền vào, chẳng hạn trang tải xong hoặc bấm nút. Chạy
        phần khởi tạo khi trình duyệt đã tạo xong HTML để có thể tìm các phần tử bên dưới.
    --%>
    document.addEventListener('DOMContentLoaded', function () {
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với lời
            gọi hoặc cấu hình bao quanh.
        --%>
        // Data for Category Pie Chart
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo biến JavaScript catLabels và nhận dữ liệu từ biểu thức bên phải để xử lý giao
            diện. Danh sách nhãn nhóm M2, M3, M4 và M6 khớp thứ tự các số tiền trong catData.
        --%>
        const catLabels = ['Gói Nghỉ Dưỡng (M2)', 'Liệu trình Spa (M3)', 'Ẩm thực F&B (M4)', 'Minibar + Laundry (M6)'];
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo biến JavaScript catData và nhận dữ liệu từ biểu thức bên phải để xử lý giao
            diện. Tạo mảng doanh thu đã tính ở server cho từng lát của biểu đồ cơ cấu.
        --%>
        const catData = [
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đưa dữ liệu server not empty dashboard and dashboard.packageRevenue != null ?
                dashboard.packageRevenue : 0 vào cấu hình hoặc biểu thức JavaScript để dựng kết quả
                từ dữ liệu trang. JSP thay biểu thức bằng giá trị not empty dashboard and
                dashboard.packageRevenue != null ? dashboard.packageRevenue : 0 trong dữ liệu trang
                trước khi trình duyệt chạy JavaScript.
            --%>
            ${not empty dashboard and dashboard.packageRevenue != null ? dashboard.packageRevenue : 0},
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đưa dữ liệu server not empty dashboard and dashboard.spaRevenue != null ?
                dashboard.spaRevenue : 0 vào cấu hình hoặc biểu thức JavaScript để dựng kết quả từ
                dữ liệu trang. JSP thay biểu thức bằng giá trị not empty dashboard and
                dashboard.spaRevenue != null ? dashboard.spaRevenue : 0 trong dữ liệu trang trước
                khi trình duyệt chạy JavaScript.
            --%>
            ${not empty dashboard and dashboard.spaRevenue != null ? dashboard.spaRevenue : 0},
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đưa dữ liệu server not empty dashboard and dashboard.fbRevenue != null ?
                dashboard.fbRevenue : 0 vào cấu hình hoặc biểu thức JavaScript để dựng kết quả từ
                dữ liệu trang. JSP thay biểu thức bằng giá trị not empty dashboard and
                dashboard.fbRevenue != null ? dashboard.fbRevenue : 0 trong dữ liệu trang trước khi
                trình duyệt chạy JavaScript.
            --%>
            ${not empty dashboard and dashboard.fbRevenue != null ? dashboard.fbRevenue : 0},
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đưa dữ liệu server not empty dashboard ? dashboard.minibarRevenue +
                dashboard.laundryRevenue : 0 vào cấu hình hoặc biểu thức JavaScript để dựng kết quả
                từ dữ liệu trang. JSP thay biểu thức bằng giá trị not empty dashboard ?
                dashboard.minibarRevenue + dashboard.laundryRevenue : 0 trong dữ liệu trang trước
                khi trình duyệt chạy JavaScript.
            --%>
            ${not empty dashboard ? dashboard.minibarRevenue + dashboard.laundryRevenue : 0}
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với lời
            gọi hoặc cấu hình bao quanh.
        --%>
        ];

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Tìm phần tử theo id rồi đọc hoặc cập nhật giá trị/trạng thái của phần tử theo lời gọi.
            Tìm canvas theo ID rồi gọi hàm vẽ biểu đồ với cấu hình và dữ liệu bên dưới.
        --%>
        renderRevenueChart(document.getElementById('categoryChart'), {
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tiếp tục thuộc tính của thẻ. value là giá trị dữ liệu, name là tên tham số; thuộc
                tính ràng buộc kiểm tra đầu vào và thuộc tính giao diện điều khiển hiển thị theo
                cấu hình. Khai báo dạng biểu đồ để hàm vẽ chọn đúng cách trình bày.
            --%>
            type: 'doughnut',
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đặt thuộc tính data trong đối tượng cấu hình JavaScript bằng giá trị ở bên phải.
                Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Gắn dữ liệu từ
                mảng đã dựng vào biểu đồ.
            --%>
            data: {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính labels trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Gắn
                    nhãn tương ứng với các phần tử số liệu.
                --%>
                labels: catLabels,
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính datasets trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Bắt
                    đầu phần khai báo tập số liệu và cách hiển thị của biểu đồ.
                --%>
                datasets: [{
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính data trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                        phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                        Gắn dữ liệu từ mảng đã dựng vào biểu đồ.
                    --%>
                    data: catData,
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính backgroundColor trong đối tượng cấu hình JavaScript bằng giá
                        trị ở bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện
                        bao quanh. Thiết lập màu biểu đồ cho dữ liệu đang hiển thị.
                    --%>
                    backgroundColor: ['#2C4A3E', '#C5A880', '#D97706', '#64748B']
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối
                    với lời gọi hoặc cấu hình bao quanh.
                --%>
                }]
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với
                lời gọi hoặc cấu hình bao quanh.
            --%>
            },
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đặt thuộc tính options trong đối tượng cấu hình JavaScript bằng giá trị ở bên phải.
                Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Mở nhóm cấu
                hình cho hành vi hiển thị của biểu đồ.
            --%>
            options: {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính responsive trong đối tượng cấu hình JavaScript bằng giá trị ở
                    bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                    Cho phép biểu đồ đổi kích thước theo vùng hiển thị.
                --%>
                responsive: true,
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính plugins trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Mở
                    nhóm cấu hình cho hành vi hiển thị của biểu đồ.
                --%>
                plugins: {
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính legend trong đối tượng cấu hình JavaScript bằng giá trị ở
                        bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao
                        quanh. Cấu hình việc hiển thị và vị trí chú giải.
                    --%>
                    legend: { position: 'bottom' }
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
                --%>
                }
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

            Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với lời
            gọi hoặc cấu hình bao quanh.
        --%>
        // Data for Payment Method Bar Chart
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo biến JavaScript methodLabels và nhận dữ liệu từ biểu thức bên phải để xử lý
            giao diện. Khởi tạo mảng nhãn tháng, được bổ sung từ dashboard.monthlyRevenue.
        --%>
        const methodLabels = [];
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Khai báo biến JavaScript methodData và nhận dữ liệu từ biểu thức bên phải để xử lý giao
            diện. Khởi tạo mảng doanh thu từng tháng, cùng thứ tự với nhãn tháng.
        --%>
        const methodData = [];
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Lấy danh sách doanh thu nhóm theo tháng (dashboard.monthlyRevenue) rồi lần lượt gán mỗi
            phần tử vào biến entry. Các biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng phí,
            payment hoặc số liệu báo cáo; vòng lặp không tự chạy SQL.
        --%>
        <c:forEach items="${dashboard.monthlyRevenue}" var="entry">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tiếp tục thuộc tính của thẻ. value là giá trị dữ liệu, name là tên tham số; thuộc
                tính ràng buộc kiểm tra đầu vào và thuộc tính giao diện điều khiển hiển thị theo
                cấu hình. Lấy khóa tháng của entry từ JSP và thêm vào danh sách nhãn trục ngang.
            --%>
            methodLabels.push('${entry.key}');
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tiếp tục thuộc tính của thẻ. value là giá trị dữ liệu, name là tên tham số; thuộc
                tính ràng buộc kiểm tra đầu vào và thuộc tính giao diện điều khiển hiển thị theo
                cấu hình. Lấy doanh thu của tháng hiện tại và ghép đúng vị trí với nhãn tháng.
            --%>
            methodData.push(${entry.value});
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần tử còn
            lại, tạo các hàng HTML trước khi gửi về trình duyệt.
        --%>
        </c:forEach>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Tìm phần tử theo id rồi đọc hoặc cập nhật giá trị/trạng thái của phần tử theo lời gọi.
            Tìm canvas theo ID rồi gọi hàm vẽ biểu đồ với cấu hình và dữ liệu bên dưới.
        --%>
        renderRevenueChart(document.getElementById('paymentMethodChart'), {
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Tiếp tục thuộc tính của thẻ. value là giá trị dữ liệu, name là tên tham số; thuộc
                tính ràng buộc kiểm tra đầu vào và thuộc tính giao diện điều khiển hiển thị theo
                cấu hình. Khai báo dạng biểu đồ để hàm vẽ chọn đúng cách trình bày.
            --%>
            type: 'bar',
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đặt thuộc tính data trong đối tượng cấu hình JavaScript bằng giá trị ở bên phải.
                Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Gắn dữ liệu từ
                mảng đã dựng vào biểu đồ.
            --%>
            data: {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính labels trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Gắn
                    nhãn tương ứng với các phần tử số liệu.
                --%>
                labels: methodLabels.length > 0 ? methodLabels : ['Chưa có'],
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính datasets trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Bắt
                    đầu phần khai báo tập số liệu và cách hiển thị của biểu đồ.
                --%>
                datasets: [{
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính label trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                        phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                        Đặt tên cho dãy dữ liệu để biểu đồ hiển thị đơn vị doanh thu.
                    --%>
                    label: 'Doanh thu (VND)',
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính data trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                        phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                        Gắn dữ liệu từ mảng đã dựng vào biểu đồ.
                    --%>
                    data: methodData.length > 0 ? methodData : [0],
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính backgroundColor trong đối tượng cấu hình JavaScript bằng giá
                        trị ở bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện
                        bao quanh. Thiết lập màu biểu đồ cho dữ liệu đang hiển thị.
                    --%>
                    backgroundColor: '#C5A880'
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối
                    với lời gọi hoặc cấu hình bao quanh.
                --%>
                }]
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối với
                lời gọi hoặc cấu hình bao quanh.
            --%>
            },
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đặt thuộc tính options trong đối tượng cấu hình JavaScript bằng giá trị ở bên phải.
                Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Mở nhóm cấu
                hình cho hành vi hiển thị của biểu đồ.
            --%>
            options: {
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính responsive trong đối tượng cấu hình JavaScript bằng giá trị ở
                    bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                    Cho phép biểu đồ đổi kích thước theo vùng hiển thị.
                --%>
                responsive: true,
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính plugins trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Mở
                    nhóm cấu hình cho hành vi hiển thị của biểu đồ.
                --%>
                plugins: {
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính legend trong đối tượng cấu hình JavaScript bằng giá trị ở
                        bên phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao
                        quanh. Cấu hình việc hiển thị và vị trí chú giải.
                    --%>
                    legend: { display: false }
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hoàn thiện biểu thức JavaScript bằng giá trị, dấu phẩy hoặc dấu ngoặc để nối
                    với lời gọi hoặc cấu hình bao quanh.
                --%>
                },
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đặt thuộc tính scales trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                    phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh. Mở
                    nhóm cấu hình cho hành vi hiển thị của biểu đồ.
                --%>
                scales: {
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Đặt thuộc tính y trong đối tượng cấu hình JavaScript bằng giá trị ở bên
                        phải. Đối tượng được truyền cho phần khởi tạo hoặc vẽ giao diện bao quanh.
                        Đặt mốc 0 cho trục tung để chiều cao cột phản ánh doanh thu.
                    --%>
                    y: { beginAtZero: true }
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Đóng khối hoặc lời gọi đang mở trong vùng script theo dấu ngoặc của dòng.
                --%>
                }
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
    });
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Đóng thẻ hoặc khối script đã mở, kết thúc phạm vi nội dung tương ứng.
--%>
</script>

<%--
    [M5 3 - GIẢI THÍCH CODE]

    Ghép nội dung fragment /views/admin/fragments/analytics-bottom.jspf vào trang khi JSP được biên
    dịch. Phần này tạo bố cục dùng chung; đường dẫn include không phải URL mà nút submit gửi đến.
--%>
<%@ include file="/views/admin/fragments/analytics-bottom.jspf" %>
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
