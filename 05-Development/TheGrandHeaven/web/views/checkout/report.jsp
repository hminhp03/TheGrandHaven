<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/views/checkout/report.jsp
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
    FILE       : web/views/checkout/report.jsp
    VAI TRÒ    : JSP hiển thị giao diện và gửi yêu cầu từ nút hoặc form.
    BẮT ĐẦU    : Ctrl+F tìm Xem báo cáo; Xuất file Excel.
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
    <title>Báo Cáo Công Suất & Hiệu Suất — The Grand Haven</title>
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

        Dựng phần tử link. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại
        vị trí này. Nạp tài nguyên /assets/css/reception-shell.css?v=20261030-2 để trình duyệt áp
        dụng kiểu chữ hoặc CSS.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/reception-shell.css?v=20261030-2">
    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Tải JavaScript từ
        ${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261103-shell-3 để xử lý
        thao tác giao diện hoặc vẽ biểu đồ. Khi cần chứng minh hàm onclick nằm đâu, mở file JS ở
        đường dẫn này.
    --%>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261103-shell-3"></script>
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

    Gán biến JSP adminAnalyticsActive bằng report. Các tag và phần bố cục phía sau dùng biến này
    trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="adminAnalyticsActive" value="report"/>
<%--
    [M5 3 - GIẢI THÍCH CODE]

    Gán biến JSP analyticsCrumb bằng Monthly reports & Excel. Các tag và phần bố cục phía sau dùng
    biến này trong lần dựng trang, chẳng hạn chọn mục menu hoặc nhãn hiển thị.
--%>
<c:set var="analyticsCrumb" value="Monthly reports &amp; Excel"/>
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
            <h1>Monthly reports &amp; Excel</h1>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                lý giao diện.
            --%>
            <p>Theo dõi công suất Villa và hiệu suất chuyên viên; xuất báo cáo theo tháng.</p>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='nav-actions'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="nav-actions">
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

                    ĐANG XEM   : report.jsp
                    MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
                    TÌM HÀM    : doGet
                    CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                    CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở
                    nhánh đang demo
                    SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                    --------------------------------------------------------------------------
                --%>
                <a href="${pageContext.request.contextPath}/checkout/invoice" class="btn btn-secondary">Hóa đơn trả phòng</a>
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
                ${pageContext.request.contextPath}/admin/revenue-dashboard?start=${revenueStart}&end=${revenueEnd}.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : report.jsp
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh
                đang demo
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <a href="${pageContext.request.contextPath}/admin/revenue-dashboard?start=${revenueStart}&amp;end=${revenueEnd}" class="btn btn-secondary">&larr; Doanh thu cùng tháng</a>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                JSTL xét điều kiện: report đã có dữ liệu. Đúng thì server dựng nội dung trong khối;
                sai thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại
                khi nhận request.
            --%>
            <c:if test="${not empty report}">
            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Nút demo Xuất file Excel. Admin bấm xuất Excel theo kỳ đang chọn. Hệ thống lấy dữ
                liệu báo cáo, tạo workbook rồi gửi tệp xuống trình duyệt.

                [M5 2 - LUỒNG PHỤ]

                Kỳ hoặc quyền sai bị chặn trước khi xuất. Lỗi tạo workbook đi catch của
                ExportReportServlet.doGet để phản hồi.

                [M5 3 - GIẢI THÍCH CODE]

                Liên kết đưa trình duyệt tới
                ${pageContext.request.contextPath}/admin/export-report?year=${selectedYear}&month=${selectedMonth}&format=xlsx.
                Các giá trị trong query string xác định phòng, kỳ nghỉ hoặc kỳ báo cáo cần mở;
                request mới được Servlet của URL đó xử lý.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : report.jsp / nút Xuất file Excel
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <%--
                --------------------------------------------------------------------------
                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                NÚT DEMO  : format=xlsx" class="btn btn-gold"
                ĐANG XEM  : web/views/checkout/report.jsp
                SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
                TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
                SERVICE / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
                TÌM HÀM   : exportReportToXlsx(OccupancyReportResponse report)
                SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
                TÌM HÀM   : exportReportToXlsx(OccupancyReportResponse report)
                DAO / MỞ FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
                TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
                TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
                TÌM HÀM   : getVillaOccupancyList()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
                TÌM HÀM   : getTherapistUtilizationList()
                KẾT QUẢ   : getMonthlyOccupancyAndUtilizationReport() → exportReportToXlsx(report) → ReportWorkbook.create() → Content-Disposition và OutputStream.write để tải Excel
                CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                --------------------------------------------------------------------------
            --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: format=xlsx" class="btn btn-gold"

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: liên kết điều hướng theo href. Phần sau dấu # chỉ cuộn trang; query string mới là
    tham số gửi tới server.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: getMonthlyOccupancyAndUtilizationReport() → exportReportToXlsx(report) →
    ReportWorkbook.create() → Content-Disposition và OutputStream.write để tải Excel
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    TÌM HÀM : doGet
    NHÁNH ĐANG DEMO: AnalyticsService.exportReportToXlsx -> AnalyticsServiceImpl.exportReportToXlsx. Tìm
    ĐIỂM TRÌNH BÀY VIEW trong hàm để đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường
    đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<a href="${pageContext.request.contextPath}/admin/export-report?year=${selectedYear}&month=${selectedMonth}&format=xlsx" class="btn btn-gold">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
                    UC25: Nút Xuất file Excel. Link ngay phía trên gửi kỳ đang hiển thị cùng
                    format=xlsx. Xem Content-Disposition trong ExportReportServlet để chứng minh
                    browser tải tệp.
                --%>
                ⬇ Xuất file Excel / Excel (.xlsx)
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ a, kết thúc nội dung liên kết có href ở thẻ mở. Các thẻ mở bên trên xác
                định phạm vi dữ liệu và bố cục của phần này.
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

                    ĐANG XEM   : report.jsp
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

                    Link chuyển sang trang quản trị tổng qua HTTP GET, không cập nhật dữ liệu công suất.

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

                ĐANG XEM   : report.jsp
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
    <!-- Filter Form -->

    <div class="filter-card">
        <%--
            --------------------------------------------------------------------------
            [M5 3 - GIẢI THÍCH CODE]

            Form này gom các trường có name và gửi bằng GET tới
            ${pageContext.request.contextPath}/admin/report#report-results. Nút type=submit trong
            form mới gửi yêu cầu. Các input hidden cũng được gửi; Servlet nhận theo đúng tên tham số
            rồi kiểm tra lại trước khi gọi Service.

            [M5 4 - FILE VÀ HÀM MỞ TIẾP]

            ĐANG XEM   : report.jsp
            MỞ FILE    : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
            TÌM HÀM    : doGet
            CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang
            demo
            SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

            --------------------------------------------------------------------------
        --%>
        <form action="${pageContext.request.contextPath}/admin/report#report-results" method="GET" class="filter-form">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhãn cho ô nhập month. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <label for="month">Tháng:</label>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Khai báo ô nhập/lựa chọn month để gửi tháng báo cáo trong form.
            --%>
            <select name="month" id="month">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Lấy danh sách  rồi lần lượt gán mỗi phần tử vào biến m. Các biểu thức ở phần
                    thân đọc phần tử hiện tại để tạo hàng phí, payment hoặc số liệu báo cáo; vòng
                    lặp không tự chạy SQL.
                --%>
                <c:forEach begin="1" end="12" var="m">
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Hiển thị lựa chọn có giá trị gửi lên là '${m}'. Người dùng thấy nhãn ở bên
                        trong thẻ, còn Servlet nhận value của option được chọn qua name của select.
                    --%>
                    <option value="${m}" ${m eq selectedMonth ? 'selected' : ''}>Tháng ${m}</option>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần
                    tử còn lại, tạo các hàng HTML trước khi gửi về trình duyệt.
                --%>
                </c:forEach>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ select, kết thúc danh sách lựa chọn của một tham số form. Các thẻ mở bên
                trên xác định phạm vi dữ liệu và bố cục của phần này.
            --%>
            </select>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhãn cho ô nhập year. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server
                dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                diện.
            --%>
            <label for="year">Năm:</label>
            <%--
                [M5 2 - LUỒNG PHỤ]

                UC25: Validate — Năm phải được nhập và nằm trong 2000 đến 2100 trên form.
                ExportReportServlet.doGet kiểm lại cả năm và tháng; Service tiếp tục kiểm kỳ báo
                cáo. Dữ liệu sai được Servlet trả HTTP 400 cùng thông báo ở report.jsp.

                [M5 3 - GIẢI THÍCH CODE]

                Khai báo ô nhập/lựa chọn year để gửi năm báo cáo trong form. Giá trị ban đầu là năm
                đang chọn trên form báo cáo (selectedYear). Trình duyệt kiểm bắt buộc nhập,
                min=2000, max=2100 trước khi gửi; Service là nơi kiểm nghiệp vụ lần cuối.
            --%>
            <input type="number" name="year" id="year" min="2000" max="2100" value="${selectedYear}" required>

            <%--
                --------------------------------------------------------------------------
                [M5 1 - LUỒNG CHÍNH]

                Nút demo Xem báo cáo. Admin chọn tháng năm và xem báo cáo. DAO lấy số đêm villa và
                số phút chuyên viên; Service tính tỷ lệ rồi JSP hiển thị kết quả.

                [M5 2 - LUỒNG PHỤ]

                Tháng/năm sai thì Servlet trả 400 kèm thông báo; thiếu quyền trả 403. Tỷ lệ bằng 0
                được giải thích từ tử và mẫu thực tế.

                [M5 3 - GIẢI THÍCH CODE]

                Bấm nút gửi GET tới ${pageContext.request.contextPath}/admin/report#report-results,
                kèm month, year. ExportReportServlet.doGet kiểm month/year. Xem thường thì đặt
                report để dựng report.jsp; có format=xlsx thì trả workbook tải xuống thay cho trang
                HTML.

                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                ĐANG XEM   : report.jsp / nút Xem báo cáo
                MỞ FILE    : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
                TÌM HÀM    : doGet
                CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
                CẦN CHỈ    : nhánh xử lý nút này: đọc tham số, gọi Service và xem kết quả trả về
                SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước

                --------------------------------------------------------------------------
            --%>
            <%--
                --------------------------------------------------------------------------
                [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                NÚT DEMO  : Xem báo cáo
                ĐANG XEM  : web/views/checkout/report.jsp
                REQUEST   : GET ${pageContext.request.contextPath}/admin/report#report-results
                SERVLET / MỞ FILE: src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
                TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
                SERVICE / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
                TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
                SERVICEIMPL / MỞ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
                TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
                DAO / MỞ FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
                TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
                SQL / MỞ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
                TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
                TÌM HÀM   : getOverallOccupancyRate()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
                TÌM HÀM   : getVillaOccupancyList()
                MODEL/DTO / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
                TÌM HÀM   : getTherapistUtilizationList()
                KẾT QUẢ   : kiểm tháng/năm và Admin → số đêm/phút → percentage() → report.jsp
                CÁCH ĐỌC  : Chỉ nút/form thật bên dưới, mở Servlet đúng nhánh; sau đó theo nhãn M5 4 tại từng hàm. Interface và Model không tự chuyển trang.

                --------------------------------------------------------------------------
            --%>
<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — NÚT DEMO: Xem báo cáo

    [M5 3 - GIẢI THÍCH CODE]

    REQUEST THỰC TẾ: GET ${pageContext.request.contextPath}/admin/report#report-results. Các name gửi đi
    trước nút: month, year.
    CÁCH GIẢI THÍCH: Trình duyệt gửi cặp name=value; ${pageContext.request.contextPath} thêm đường dẫn
    gốc ứng dụng. Servlet đọc bằng getParameter và lấy accountId từ session, gọi Service; ServiceImpl
    kiểm nghiệp vụ rồi DAO thực thi SQL. Interface chưa tự chạy SQL.
    KẾT QUẢ CỦA NHÁNH: kiểm tháng/năm và Admin → số đêm/phút → percentage() → report.jsp
    CHIỀU QUAY VỀ: nếu forward, DTO đặt trong request được JSP đọc bằng EL; nếu redirect, browser GET
    mới để đọc dữ liệu đã cập nhật. Excel là byte[] tải xuống, VNPay là URL chuyển sang cổng, không phải
    mọi nhánh đều trả JSP.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    MỞ FILE : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    TÌM HÀM : doGet
    NHÁNH ĐANG DEMO: AnalyticsService.getMonthlyOccupancyAndUtilizationReport ->
    AnalyticsServiceImpl.getMonthlyOccupancyAndUtilizationReport. Tìm ĐIỂM TRÌNH BÀY VIEW trong hàm để
    đọc lời giải thích đầu vào/xử lý/kết quả; M5 4 cũ cạnh nút có đường đi tiếp đến DAO/Model.

    --------------------------------------------------------------------------
--%>
<button type="submit" class="btn btn-secondary">Xem báo cáo</button>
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
        <p style="font-size:13px;color:var(--text-muted);">Bấm Xem báo cáo để cập nhật các bảng bên dưới. Bấm Xuất file Excel để tải báo cáo về máy.</p>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi server
            dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
        --%>
        <div style="font-size: 13px; color: var(--text-muted);">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đọc giá trị biểu thức EL từ dữ liệu trang để dựng nội dung tại vị trí này; tên
                thuộc tính nối với dữ liệu Servlet đã đặt. JSP lấy giá trị selectedMonth trong dữ
                liệu trang khi dựng HTML. ExportReportServlet gắn report của tháng và năm đã chọn.
            --%>
            Kỳ báo cáo: <strong>Tháng ${selectedMonth}/${selectedYear}</strong>

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử
                lý giao diện.
            --%>
            <p>Công suất tính theo đêm lưu trú thực tế; check-in và checkout cùng ngày có thể bằng 0 đêm.
                Hiệu suất therapist = phút ca Completed / phút lịch làm việc khả dụng trong tháng.</p>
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

        Mở nhóm bố cục của màn hình id='report-results'. Các biểu thức EL/JSTL bên trong sẽ điền dữ
        liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
        giao diện.
    --%>
    <div id="report-results" style="scroll-margin-top:24px;">
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            JSTL xét điều kiện: thông báo lỗi hiển thị trên trang (errorMessage) đã có dữ liệu.
            Đúng thì server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều
            kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
        --%>
        <c:if test="${not empty errorMessage}">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <div role="alert" style="padding:18px;margin-bottom:24px;border:1px solid #e5b8b8;border-radius:12px;background:#fff3f3;color:#9e2424;">

                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Dựng phần tử strong. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ
                    được dựng tại vị trí này.
                --%>
                <strong>Chưa tải được báo cáo.</strong>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Mở đoạn thông tin hoặc hướng dẫn. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                    liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                    tìm để xử lý giao diện.
                --%>
                <p><c:out value="${errorMessage}"/></p>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
            tiếp tục được dựng theo những điều kiện riêng của nó.
        --%>
        </c:if>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            JSTL xét điều kiện: report đã có dữ liệu. Đúng thì server dựng nội dung trong khối; sai
            thì bỏ khối này khỏi HTML. Đây là điều kiện hiển thị; backend vẫn kiểm tra lại khi nhận
            request.
        --%>
        <c:if test="${not empty report}">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu khi
                server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để xử lý
                giao diện.
            --%>
            <div role="status" style="padding:16px;margin-bottom:24px;border:1px solid #d5dfcd;border-radius:12px;background:#f0f5ec;color:#343b2f;">
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị selectedMonth trong dữ liệu trang bằng c:out để escape ký tự HTML.
                --%>
                Đã tải báo cáo tháng <strong><c:out value="${selectedMonth}"/>/<c:out value="${selectedYear}"/></strong>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Xuất value bằng c:out để dữ liệu được escape HTML theo cấu hình của tag. Hiển
                    thị giá trị reportGeneratedAt trong dữ liệu trang bằng c:out để escape ký tự
                    HTML.
                --%>
                · Cập nhật lúc <c:out value="${reportGeneratedAt}"/>.
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
                --%>
                Bạn có thể xem các bảng bên dưới hoặc bấm <strong>Xuất file Excel</strong> phía trên.
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định
                phạm vi dữ liệu và bố cục của phần này.
            --%>
            </div>

    <%--
        [M5 3 - GIẢI THÍCH CODE]

        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <!-- Summary Stats -->

    <div class="stats-summary">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-item'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-item">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-label'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-label">Tổng số căn Villa</div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-num'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-num"><c:out value="${not empty report ? report.totalVillas : 0}"/> căn</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-item'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-item">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-label'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-label">Công suất phòng trung bình</div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-num'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-num" style="color: var(--gold-accent);"><c:out value="${not empty report ? report.overallOccupancyRate : 0.0}"/>%</div>
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='stat-item'. Các biểu thức EL/JSTL bên trong sẽ điền
            dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript tìm để
            xử lý giao diện.
        --%>
        <div class="stat-item">

            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-label'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-label">Số chuyên viên trị liệu</div>
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Mở nhóm bố cục của màn hình class='stat-num'. Các biểu thức EL/JSTL bên trong sẽ
                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                JavaScript tìm để xử lý giao diện.
            --%>
            <div class="stat-num"><c:out value="${not empty report && not empty report.therapistUtilizationList ? report.therapistUtilizationList.size() : 0}"/> người</div>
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
    <!-- Villa Occupancy Table -->

    <div class="card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='card-header'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="card-header">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
            --%>
            1. Báo cáo tỷ lệ lấp đầy Villa (Occupancy Rate)
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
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
                    <th>Mã Villa</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Số Villa</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Số ngày có khách</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Số đêm khả dụng</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th style="width: 220px;">Tỷ lệ lấp đầy (%)</th>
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

                    Lấy danh sách danh sách số đêm sử dụng và khả dụng của villa
                    (report.villaOccupancyList) rồi lần lượt gán mỗi phần tử vào biến v. Các biểu
                    thức ở phần thân đọc phần tử hiện tại để tạo hàng phí, payment hoặc số liệu báo
                    cáo; vòng lặp không tự chạy SQL.
                --%>
                <%--
                    --------------------------------------------------------------------------
                    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                    --------------------------------------------------------------------------

                    [M5 3 - GIẢI THÍCH CODE]

                    ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Bảng Occupancy
                    AnalyticsDaoImpl.findMonthlyMetrics lấy số đêm -> AnalyticsServiceImpl tính percentage ->
                    OccupancyReportResponse -> ExportReportServlet setAttribute report -> report.jsp lặp
                    villaOccupancyList.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                    các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                    --------------------------------------------------------------------------
                --%>
                <c:forEach items="${report.villaOccupancyList}" var="v">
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
                        <td>#<c:out value="${v.villaId}"/></td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><strong><c:out value="${v.villaNumber}"/></strong></td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><c:out value="${v.occupiedDays}"/> đêm</td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><c:out value="${v.totalDays}"/> đêm</td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ
                                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                                thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div style="font-weight: 600;"><c:out value="${v.occupancyRate}"/>%</div>

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='rate-bar-container'. Các biểu
                                thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class
                                dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="rate-bar-container">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở nhóm bố cục của màn hình class='rate-bar'. Các biểu thức
                                    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class
                                    dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                                    diện.
                                --%>
                                <div class="rate-bar" style="width: <c:out value="${v.occupancyRate}"/>%;"></div>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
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

                    Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần
                    tử còn lại, tạo các hàng HTML trước khi gửi về trình duyệt.
                --%>
                </c:forEach>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: danh sách số đêm sử dụng và khả dụng của villa
                    (report.villaOccupancyList) chưa có dữ liệu hoặc danh sách rỗng. Đúng thì
                    server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều
                    kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                --%>
                <c:if test="${empty report.villaOccupancyList}">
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
                        <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 20px;">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí
                                này của trang.
                            --%>
                            Không có dữ liệu Villa cho kỳ này.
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

        Dựng phần tử div. class/id nối với CSS hoặc JavaScript; nội dung trong thẻ được dựng tại vị
        trí này.
    --%>
    <!-- Therapist Utilization Table -->

    <div class="card">

        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Mở nhóm bố cục của màn hình class='card-header'. Các biểu thức EL/JSTL bên trong sẽ
            điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
            tìm để xử lý giao diện.
        --%>
        <div class="card-header">
            <%--
                [M5 3 - GIẢI THÍCH CODE]

                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí này của trang.
            --%>
            2. Hiệu suất chuyên viên trị liệu Spa (Therapist Utilization)
        <%--
            [M5 3 - GIẢI THÍCH CODE]

            Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm
            vi dữ liệu và bố cục của phần này.
        --%>
        </div>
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
                    <th>Mã nhân viên</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Họ và tên chuyên viên</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Thời lượng hoàn tất (phút)</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th>Giờ lịch làm việc (phút)</th>
                    <%--
                        [M5 3 - GIẢI THÍCH CODE]

                        Mở tiêu đề cột của bảng. Các biểu thức EL/JSTL bên trong sẽ điền dữ liệu
                        khi server dựng trang; class dùng cho CSS, còn id có thể được JavaScript
                        tìm để xử lý giao diện.
                    --%>
                    <th style="width: 220px;">Hiệu suất đạt được (%)</th>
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

                    Lấy danh sách danh sách số phút sử dụng và khả dụng của chuyên viên
                    (report.therapistUtilizationList) rồi lần lượt gán mỗi phần tử vào biến t. Các
                    biểu thức ở phần thân đọc phần tử hiện tại để tạo hàng phí, payment hoặc số
                    liệu báo cáo; vòng lặp không tự chạy SQL.
                --%>
                <%--
                    --------------------------------------------------------------------------
                    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
                    --------------------------------------------------------------------------

                    [M5 3 - GIẢI THÍCH CODE]

                    ĐIỂM TRÌNH BÀY VIEW ↔ DB — CHỨNG MINH KẾT QUẢ: Bảng Utilization
                    DAO lấy completedMinutes/availableMinutes -> Service tính tỷ lệ -> DTO -> request report ->
                    c:forEach hiển thị từng therapist. Không tính bằng số ca nếu công thức đang dùng phút.

                    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

                    SAU KHI CHỈ EL: quay hàm Servlet setAttribute để chỉ tên request attribute; quay Service/DAO theo
                    các nhãn M5 4 trong code để chứng minh dữ liệu nguồn.

                    --------------------------------------------------------------------------
                --%>
                <c:forEach items="${report.therapistUtilizationList}" var="t">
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
                        <td>NV-<c:out value="${t.therapistAccountId}"/></td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><strong><c:out value="${t.therapistName}"/></strong></td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><c:out value="${t.completedMinutes}"/> phút</td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td><c:out value="${t.availableMinutes}"/> phút</td>
                        <%--
                            [M5 3 - GIẢI THÍCH CODE]

                            Mở ô dữ liệu của một hàng. Các biểu thức EL/JSTL bên trong sẽ điền dữ
                            liệu khi server dựng trang; class dùng cho CSS, còn id có thể được
                            JavaScript tìm để xử lý giao diện.
                        --%>
                        <td>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình. Các biểu thức EL/JSTL bên trong sẽ
                                điền dữ liệu khi server dựng trang; class dùng cho CSS, còn id có
                                thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div style="font-weight: 600;"><c:out value="${t.utilizationRate}"/>%</div>

                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Mở nhóm bố cục của màn hình class='rate-bar-container'. Các biểu
                                thức EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class
                                dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao diện.
                            --%>
                            <div class="rate-bar-container">
                                <%--
                                    [M5 3 - GIẢI THÍCH CODE]

                                    Mở nhóm bố cục của màn hình class='rate-bar'. Các biểu thức
                                    EL/JSTL bên trong sẽ điền dữ liệu khi server dựng trang; class
                                    dùng cho CSS, còn id có thể được JavaScript tìm để xử lý giao
                                    diện.
                                --%>
                                <div class="rate-bar" style="width: <c:out value="${t.utilizationRate}"/>%; background-color: var(--brand-green);"></div>
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên
                                trên xác định phạm vi dữ liệu và bố cục của phần này.
                            --%>
                            </div>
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

                    Kết thúc một mẫu hiển thị trong vòng lặp JSTL. Server lặp mẫu này cho từng phần
                    tử còn lại, tạo các hàng HTML trước khi gửi về trình duyệt.
                --%>
                </c:forEach>
                <%--
                    [M5 3 - GIẢI THÍCH CODE]

                    JSTL xét điều kiện: danh sách số phút sử dụng và khả dụng của chuyên viên
                    (report.therapistUtilizationList) chưa có dữ liệu hoặc danh sách rỗng. Đúng thì
                    server dựng nội dung trong khối; sai thì bỏ khối này khỏi HTML. Đây là điều
                    kiện hiển thị; backend vẫn kiểm tra lại khi nhận request.
                --%>
                <c:if test="${empty report.therapistUtilizationList}">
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
                        <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 20px;">
                            <%--
                                [M5 3 - GIẢI THÍCH CODE]

                                Hiển thị văn bản hoặc hoàn thiện cấu trúc thẻ đang mở tại vị trí
                                này của trang.
                            --%>
                            Chưa có dữ liệu Therapist ghi nhận trong kỳ.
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

            Kết thúc vùng chỉ hiển thị khi điều kiện c:if tương ứng đúng. Nội dung sau thẻ đóng
            tiếp tục được dựng theo những điều kiện riêng của nó.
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

    Đóng thẻ div, kết thúc nhóm nội dung/bố cục vừa mở. Các thẻ mở bên trên xác định phạm vi dữ
    liệu và bố cục của phần này.
--%>
</div>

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
