<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC07, bước 4: paymentPage là DTO từ PaymentService, tổng hợp booking và booking_payment thuộc tài khoản hiện tại.
     Khách chọn Deposit/Full và cổng; Servlet tạo giao dịch qua Service, còn DAO ghi attempt vào booking_payment.
     Countdown biểu thị thời gian Pending còn giữ tồn kho; hết hạn thì booking bị hủy và suất villa được trả lại. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Payment - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>
    <main class="bk-main">
        <div class="booking-summary-bar">
            <span class="hold-countdown" role="timer" aria-live="off" data-hold-seconds="${paymentPage.secondsLeft}"><strong>Your villas are held for <span class="hold-countdown-time" data-hold-text><c:out value="${paymentPage.minutesLeft}"/> min</span></strong> &middot; pay before the timer ends or the booking is cancelled automatically</span>
            <span><c:out value="${fn:length(paymentPage.bookings)}"/>&#32;<c:out value="${fn:length(paymentPage.bookings) == 1 ? 'villa' : 'villas'}"/></span>
        </div>

        <c:if test="${not empty error}">
            <div class="bk-alert" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <div class="booking-review-layout bkp-layout">
            <form id="paymentForm" class="booking-details bkp-form" action="${pageContext.request.contextPath}/booking/payment" method="post"
                  autocomplete="off" data-total="${paymentPage.total}" data-deposit="${paymentPage.depositAmount}">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="ids" value="<c:out value='${ids}'/>">

                <h2>Payment</h2>
                <p class="bkp-demo">Credit card payments are redirected to VNPay Sandbox. No card data is collected or stored by The Grand Haven.</p>

                <fieldset class="bkp-group">
                    <legend>Amount to pay now</legend>
                    <label class="bkp-choice">
                        <input type="radio" name="option" value="DEPOSIT" ${selectedOption != 'FULL' ? 'checked' : ''}>
                        <span class="bkp-choice-body">
                            <strong>Pay 50% now</strong>
                            <em><fmt:formatNumber value="${paymentPage.depositAmount}" pattern="#,##0"/> VNĐ</em>
                            <small>The remaining <fmt:formatNumber value="${paymentPage.balanceAfterDeposit}" pattern="#,##0"/> VNĐ is paid at check-in.</small>
                        </span>
                    </label>
                    <label class="bkp-choice">
                        <input type="radio" name="option" value="FULL" ${selectedOption == 'FULL' ? 'checked' : ''}>
                        <span class="bkp-choice-body">
                            <strong>Pay in full</strong>
                            <em><fmt:formatNumber value="${paymentPage.total}" pattern="#,##0"/> VNĐ</em>
                            <small>Nothing is left to pay for your stay.</small>
                        </span>
                    </label>
                </fieldset>

                <fieldset class="bkp-group">
                    <legend>Payment method</legend>
                    <div class="bkp-tabs">
                        <label class="bkp-tab">
                            <input type="radio" name="method" value="CREDIT_CARD" ${selectedMethod != 'BANK_TRANSFER' ? 'checked' : ''}>
                            <span>Credit card · VNPay Sandbox</span>
                        </label>
                        <label class="bkp-tab">
                            <input type="radio" name="method" value="BANK_TRANSFER" ${selectedMethod == 'BANK_TRANSFER' ? 'checked' : ''}>
                            <span>QR Code · VietQR</span>
                        </label>
                    </div>

                    <div class="bkp-panel" data-panel="CREDIT_CARD">
                        <p class="booking-supporting">You will be redirected to the VNPay Sandbox payment page. Choose an enabled test card there; card information never passes through this website.</p>
                    </div>

                    <div class="bkp-panel" data-panel="BANK_TRANSFER" hidden>
                        <p class="booking-supporting">A VietQR code for the exact amount will appear after you continue. The booking remains pending until reception verifies that the transfer arrived.</p>
                        <p class="booking-supporting">After the QR code appears, transfer the exact amount and keep the generated transfer content. Reception must verify the incoming transfer before the booking is confirmed.</p>
                    </div>
                </fieldset>

                <p class="bkp-due">Pay now: <strong id="payNow"><fmt:formatNumber value="${selectedOption == 'FULL' ? paymentPage.total : paymentPage.depositAmount}" pattern="#,##0"/> VNĐ</strong></p>
                <button class="booking-button booking-button-primary booking-button-wide" type="submit" id="payButton">CONTINUE TO VNPAY</button>
                <p class="booking-supporting">By continuing, you accept the booking terms agreed to in the previous step. Tax and service charge are included.</p>
            </form>

            <c:set var="summaryBookings" value="${paymentPage.bookings}"/>
            <c:set var="summarySubtotal" value="${paymentPage.subtotal}"/>
            <c:set var="summaryTax" value="${paymentPage.taxAmount}"/>
            <c:set var="summaryService" value="${paymentPage.serviceChargeAmount}"/>
            <c:set var="summaryTotal" value="${paymentPage.total}"/>
            <c:set var="summaryTaxLabel" value="${paymentPage.taxLabel}"/>
            <c:set var="summaryServiceLabel" value="${paymentPage.serviceChargeLabel}"/>
            <c:set var="summaryPaidLabel" value="Pay now"/>
            <c:set var="summaryPaid" value="${selectedOption == 'FULL' ? paymentPage.total : paymentPage.depositAmount}"/>
            <c:set var="summaryBalance" value="${selectedOption == 'FULL' ? 0 : paymentPage.balanceAfterDeposit}"/>
            <%@ include file="fragments/booking-summary-panel.jspf" %>
        </div>
    </main>
    <%@ include file="fragments/booking-bottom.jspf" %>
    <script src="${pageContext.request.contextPath}/assets/js/booking-payment.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/hold-countdown.js"></script>
</body>
</html>
