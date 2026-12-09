<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%-- UC07: transfer chứa reference, số tiền và QR do server/gateway tạo từ booking cần thanh toán.
     Trạng thái Pending nằm trong booking_payment; endpoint status hỏi Service/SePay, trình duyệt không tự đổi thành Completed.
     Chỉ webhook/đối soát server-side hợp lệ mới xác nhận khoản tiền và booking. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'vi' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanh toán QR — The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout-vietqr.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<%-- Nội dung gốc của trang là tiếng Việt; i18n.js hiển thị bản tiếng Anh khi khách chọn EN. --%>
<main class="vietqr-page" id="vietQrPayment" data-reference="<c:out value='${transfer.reference}'/>">
    <p style="text-align:right;margin:0 0 8px;">
        <span class="pt-lang" data-lang-toggle data-ctx="${pageContext.request.contextPath}"
              title="Switch language / Đổi ngôn ngữ"
              style="cursor:pointer;user-select:none;font-size:13px;font-weight:700;letter-spacing:.5px;">
            <span data-i18n="nav.lang_toggle">${currentLang == 'vi' ? 'EN' : 'VIE'}</span>
        </span>
    </p>
    <h1>Quét mã QR để thanh toán</h1>
    <p>Quét bằng ứng dụng ngân hàng, chuyển đúng số tiền và giữ nguyên nội dung chuyển khoản.</p>

    <img class="vietqr-image" src="<c:out value='${transfer.imageUrl}'/>"
         alt="Mã VietQR thanh toán booking" width="360" height="360">

    <dl class="transfer-details">
        <dt>Ngân hàng</dt><dd><c:out value="${transfer.bankCode}"/></dd>
        <dt>Số tài khoản</dt><dd><c:out value="${transfer.accountNumber}"/></dd>
        <dt>Chủ tài khoản</dt><dd><c:out value="${transfer.accountName}"/></dd>
        <dt>Số tiền</dt><dd><fmt:formatNumber value="${transfer.amount}" pattern="#,##0"/> VNĐ</dd>
        <dt>Nội dung chuyển khoản</dt><dd><c:out value="${transfer.reference}"/></dd>
    </dl>

    <p id="vietQrStatus" role="status" aria-live="polite">Đang chờ ngân hàng xác nhận giao dịch...</p>
    <p id="vietQrHelp">Không thanh toán lại. Trang sẽ tự cập nhật khi nhận được xác nhận từ ngân hàng.</p>
    <button type="button" id="vietQrCheck">Kiểm tra lại</button>
    <a id="vietQrLogin" href="${pageContext.request.contextPath}/auth/login" hidden>Đăng nhập lại</a>
    <a href="${pageContext.request.contextPath}/my-bookings">Về Đặt phòng của tôi</a>
</main>
<script src="${pageContext.request.contextPath}/assets/js/booking-vietqr.js?v=20261109-sepay-1"></script>
<script src="${pageContext.request.contextPath}/assets/js/i18n-booking.js?v=20261112-i18n-2"></script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
