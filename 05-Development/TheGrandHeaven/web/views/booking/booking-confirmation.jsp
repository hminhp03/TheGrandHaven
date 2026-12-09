<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC07, bước 5: booking confirmation được truy vấn theo booking_id và account sở hữu qua guest_profile.account_id.
     DTO ghép booking, room_booking, villa_category, retreat_package và tổng các booking_payment Completed.
     Villa vật lý có thể chưa xuất hiện vì room_booking.villa_id chỉ được gán khi lễ tân check-in. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Booking confirmed - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>
    <main class="bk-main">
        <div class="booking-review-layout bkp-layout">
            <section class="booking-details bkp-form bkc-complete" aria-labelledby="completeTitle">
                <p class="bkc-badge" aria-hidden="true">&#10003;</p>
                <h2 id="completeTitle">Reservation complete</h2>
                <p class="bkc-lead">
                    <span>Thank you, <c:out value="${confirmations[0].guestName}"/>. Your booking has been confirmed successfully.</span>
                    <c:choose>
                        <c:when test="${fn:length(confirmations) == 1}">
                            Your booking reference is <strong><c:out value="${confirmations[0].bookingCode}"/></strong>.
                        </c:when>
                        <c:otherwise>
                            You booked <strong><c:out value="${fn:length(confirmations)}"/> villas</strong>; each has its own booking reference.
                        </c:otherwise>
                    </c:choose>
                </p>

                <c:forEach var="booking" items="${confirmations}">
                    <dl class="bkc-facts">
                        <dt>Booking</dt><dd><strong><c:out value="${booking.bookingCode}"/></strong> &middot; <span><c:out value="${booking.categoryName}"/></span>
                            <c:choose><c:when test="${not empty booking.villaNumber}">(<span><c:out value="${booking.villaNumber}"/></span>)</c:when><c:otherwise><em>(your villa is assigned at check-in)</em></c:otherwise></c:choose></dd>
                        <dt>Status</dt><dd><c:out value="${booking.status}"/></dd>
                        <dt>Paid</dt>
                        <dd><fmt:formatNumber value="${booking.paidAmount}" pattern="#,##0"/> VNĐ
                            <c:if test="${booking.paid}"><span>(<c:out value="${booking.paymentOption == 'Deposit' ? '50% deposit' : 'paid in full'}"/> by <c:out value="${fn:toLowerCase(booking.paymentMethod)}"/>)</span></c:if></dd>
                        <dt>Pay at check-in</dt><dd><fmt:formatNumber value="${booking.balanceDue}" pattern="#,##0"/> VNĐ</dd>
                        <c:if test="${not empty booking.paymentReference}">
                            <dt>Payment reference</dt><dd><c:out value="${booking.paymentReference}"/></dd>
                        </c:if>
                    </dl>
                </c:forEach>

                <p class="booking-supporting">
                    <span>Check-in from 3:00 PM &middot; Check-out by 12:00 PM. The total includes tax and service charge. Every package is non-refundable;</span>
                    <c:if test="${grandBalance.signum() > 0}"><span>the balance of <fmt:formatNumber value="${grandBalance}" pattern="#,##0"/> VNĐ is paid at check-in.</span></c:if>
                    <c:if test="${grandBalance.signum() == 0}"><span>nothing is left to pay for your stay.</span></c:if>
                    <span>You can review your booking and your day-by-day itinerary at any time in My bookings.</span>
                </p>
                <a class="booking-button booking-button-primary booking-button-wide bkc-action" href="${pageContext.request.contextPath}/my-bookings">VIEW MY BOOKINGS</a>
            </section>

            <c:set var="summaryBookings" value="${confirmations}"/>
            <c:set var="summarySubtotal" value="${grandSubtotal}"/>
            <c:set var="summaryTax" value="${grandTax}"/>
            <c:set var="summaryService" value="${grandService}"/>
            <c:set var="summaryTotal" value="${grandTotal}"/>
            <c:set var="summaryTaxLabel" value="${taxPercent}"/>
            <c:set var="summaryServiceLabel" value="${servicePercent}"/>
            <c:set var="summaryPaidLabel" value="Paid"/>
            <c:set var="summaryPaid" value="${grandPaid}"/>
            <c:set var="summaryBalance" value="${grandBalance}"/>
            <%@ include file="fragments/booking-summary-panel.jspf" %>
        </div>
    </main>
    <%@ include file="fragments/booking-bottom.jspf" %>
</body>
</html>
