<%--
    --------------------------------------------------------------------------
    ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    --------------------------------------------------------------------------

    [M5 1 - LUỒNG CHÍNH]

    ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
    FILE: web/WEB-INF/views/guest/folio.jsp
    VAI TRÒ: View gửi form, nhận request attribute và render HTML.

    [M5 3 - GIẢI THÍCH CODE]

    CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
    BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.

    [M5 4 - FILE VÀ HÀM MỞ TIẾP]

    CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
    dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.

    --------------------------------------------------------------------------
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Folio — The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest-folio.css?v=2">
</head>
<body class="pt-body folio-page">
<%@ include file="/views/fragments/portal-header.jspf" %>
<main class="guest-folio">
    <header class="folio-heading">
        <div>
            <p class="folio-eyebrow">THE GRAND HAVEN · GUEST PORTAL</p>
            <h1>Hồ sơ chi phí của tôi</h1>
            <p class="folio-intro">Mọi chi phí trong kỳ nghỉ, được tổng hợp tại một nơi.</p>
        </div>
        <a class="folio-button folio-button-secondary" href="${pageContext.request.contextPath}/my-bookings">My Bookings <span aria-hidden="true">↗</span></a>
    </header>
    <div class="folio-toolbar">
        <span class="folio-section-label">MY FOLIO <span class="folio-count"><c:out value="${empty folios ? 0 : folios.size()}"/></span></span>
        <a href="${pageContext.request.contextPath}/guest/folio">Xem tất cả hồ sơ <span aria-hidden="true">↻</span></a>
    </div>
    <c:choose>
        <c:when test="${not empty errorMessage}">
            <p class="folio-notice" role="alert"><c:out value="${errorMessage}"/></p>
        </c:when>
        <c:when test="${empty folios}">
            <section class="folio-card folio-empty">
                <div class="folio-empty-icon" aria-hidden="true">
                    <svg width="36" height="36" viewBox="0 0 36 36" fill="none"><path d="M10 5h16v26l-4-2-4 2-4-2-4 2V5Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/><path d="M14 12h8m-8 5h8m-8 5h5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
                </div>
                <p class="folio-eyebrow">KỲ NGHỈ CỦA BẠN</p>
                <h2>Chưa có hồ sơ chi phí</h2>
                <p class="folio-empty-description">Hồ sơ sẽ được mở sau khi bạn hoàn tất check-in.<br>Trong lúc chờ, bạn có thể xem thông tin đặt phòng tại My Bookings.</p>
                <a class="folio-button folio-button-primary" href="${pageContext.request.contextPath}/my-bookings">Xem đặt phòng của tôi <span aria-hidden="true">→</span></a>
                <div class="folio-steps" aria-label="Các bước mở hồ sơ chi phí">
                    <span><b>01</b> Đặt phòng</span><span class="folio-step-line" aria-hidden="true"></span>
                    <span><b>02</b> Check-in</span><span class="folio-step-line" aria-hidden="true"></span>
                    <span><b>03</b> Theo dõi chi phí</span>
                </div>
            </section>
        </c:when>
        <c:otherwise>
            <%-- BR-07: Hiển thị các folio mà service đã lọc theo tài khoản khách. --%>
            <c:forEach var="folio" items="${folios}">
                <article class="folio-card">
                    <div class="folio-stay-heading"><div><p class="folio-eyebrow">YOUR STAY</p><h2>Booking #<c:out value="${folio.bookingId}"/> · Villa <c:out value="${folio.villaNumber}"/></h2></div><span class="folio-status"><c:out value="${folio.folioStatus.dbValue}"/></span></div>
                    <p>Folio #<c:out value="${folio.folioId}"/> · Room booking #<c:out value="${folio.roomBookingId}"/>
                        · <c:out value="${folio.checkInDate}"/> → <c:out value="${folio.checkOutDate}"/>
                        · <c:out value="${folio.folioStatus.dbValue}"/></p>
                    <p>Đơn vị: VND.</p>
                    <div class="folio-table-wrap">
                        <table>
                            <caption>Chi tiết chi phí phát sinh</caption>
                            <thead><tr><th scope="col">Nguồn</th><th scope="col">Mô tả</th><th scope="col">Số tiền (VND)</th></tr></thead>
                            <tbody>
                            <c:forEach var="line" items="${folio.lineItems}">
                                <tr><td><c:out value="${line.sourceModule}"/></td><td><c:out value="${line.description}"/></td>
                                    <td><fmt:formatNumber value="${line.amount}" pattern="#,##0"/></td></tr>
                            </c:forEach>
                            <c:if test="${empty folio.lineItems}"><tr><td colspan="3">Chưa có dòng phí phát sinh; chi phí gói nằm trong tổng hợp bên dưới.</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                    <dl class="folio-totals">
                        <dt>Gói lưu trú</dt><dd><fmt:formatNumber value="${folio.totalPackageCost}" pattern="#,##0"/> VNĐ</dd>
                        <dt>Spa ngoài gói</dt><dd><fmt:formatNumber value="${folio.totalExtraSpa}" pattern="#,##0"/> VNĐ</dd>
                        <dt>F&amp;B ngoài gói</dt><dd><fmt:formatNumber value="${folio.totalExtraFb}" pattern="#,##0"/> VNĐ</dd>
                        <dt>Minibar</dt><dd><fmt:formatNumber value="${folio.totalMinibar}" pattern="#,##0"/> VNĐ</dd>
                        <dt>Giặt là</dt><dd><fmt:formatNumber value="${folio.totalLaundry}" pattern="#,##0"/> VNĐ</dd>
                        <dt>Tổng chi phí</dt><dd><strong><fmt:formatNumber value="${folio.totalCharges}" pattern="#,##0"/> VNĐ</strong></dd>
                        <dt>Đã thanh toán (sau hoàn tiền)</dt><dd><fmt:formatNumber value="${folio.totalPaid}" pattern="#,##0"/> VNĐ</dd>
                        <dt>Số dư (âm: cần hoàn tiền)</dt><dd><strong><fmt:formatNumber value="${folio.balanceDue}" pattern="#,##0"/> VNĐ</strong></dd>
                    </dl>
                    <div class="folio-table-wrap">
                        <table>
                            <caption>Lịch sử thanh toán</caption>
                            <thead><tr><th scope="col">Loại</th><th scope="col">Phương thức</th><th scope="col">Trạng thái</th><th scope="col">Số tiền (VND)</th></tr></thead>
                            <tbody>
                            <c:forEach var="payment" items="${folio.payments}">
                                <tr><td><c:out value="${payment.paymentType.dbValue}"/></td>
                                    <td><c:out value="${payment.paymentMethod.toDbValue()}"/></td>
                                    <td><c:out value="${payment.paymentStatus.dbValue}"/></td>
                                    <td><fmt:formatNumber value="${payment.amount}" pattern="#,##0"/></td></tr>
                            </c:forEach>
                            <c:if test="${empty folio.payments}"><tr><td colspan="4">Chưa có giao dịch được ghi nhận.</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                    <p>Chỉ giao dịch Completed được tính vào số tiền đã thanh toán. Chi phí có thể tiếp tục cập nhật khi folio còn Open.</p>
                </article>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/views/fragments/profile-footer.jspf" %>
</body>
</html>
