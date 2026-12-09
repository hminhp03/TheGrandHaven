<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC07, bước 3: hiển thị tóm tắt villa/gói/ngày và thu thông tin liên hệ, khách lưu trú.
     POST gửi form tới CreateBookingServlet; Service mới xác thực sức chứa, giá, tồn kho và tạo booking + room_booking.
     Các trường guest_details/special_request gắn booking; khai báo giấy tờ chính thức được nhập riêng lúc check-in. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Guest details - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>
    <main class="bk-main">
        <div class="booking-summary-bar">
            <span><strong><c:out value="${checkInText}"/></strong> &rarr; <strong><c:out value="${checkOutText}"/></strong>
                &middot; <c:out value="${nights}"/>&#32;<c:out value="${nights == 1 ? 'night' : 'nights'}"/></span>
            <span><c:out value="${fn:length(selections)}"/>&#32;<c:out value="${fn:length(selections) == 1 ? 'villa' : 'villas'}"/></span>
        </div>

        <c:if test="${not empty error}">
            <div class="bk-alert" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <div class="booking-review-layout">
            <form id="confirmForm" class="booking-details" action="${pageContext.request.contextPath}/booking/pay" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="checkIn" value="<c:out value='${checkIn}'/>">
                <input type="hidden" name="checkOut" value="<c:out value='${checkOut}'/>">
                <c:forEach var="sel" items="${selections}">
                    <input type="hidden" name="room" value="<c:out value='${sel.token}'/>">
                </c:forEach>

                <div class="booking-details-top">
                    <h2>Guest information</h2>
                    <c:if test="${canAddRoom}">
                        <c:url var="addRoomUrl" value="/booking/rooms">
                            <c:param name="checkIn" value="${checkIn}"/>
                            <c:param name="checkOut" value="${checkOut}"/>
                            <c:forEach var="sel" items="${selections}">
                                <c:param name="room" value="${sel.token}"/>
                                <c:param name="roomGuests" value="${sel.guestCount}"/>
                                <c:param name="roomChildren" value="${sel.childCount}"/>
                            </c:forEach>
                            <c:param name="roomGuests" value="2"/>
                            <c:param name="roomChildren" value="0"/>
                        </c:url>
                        <a class="booking-button booking-button-secondary" href="${addRoomUrl}">Add room +</a>
                    </c:if>
                </div>
                <p class="booking-supporting">Fields marked with an * are mandatory</p>

                <div class="booking-form-grid booking-form-grid-3">
                    <label class="booking-field">
                        <span class="booking-field-label">Title*</span>
                        <select name="title" required>
                            <option value="">Select</option>
                            <c:forEach var="t" items="${titles}">
                                <option value="${t}" ${param.title == t ? 'selected' : ''}><c:out value="${t}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="booking-field">
                        <span class="booking-field-label">First name*</span>
                        <input type="text" name="firstName" maxlength="60" required
                               value="<c:out value='${not empty param.firstName ? param.firstName : prefillFirstName}'/>">
                    </label>
                    <label class="booking-field">
                        <span class="booking-field-label">Surname*</span>
                        <input type="text" name="surname" maxlength="60" required
                               value="<c:out value='${not empty param.surname ? param.surname : prefillSurname}'/>">
                    </label>
                </div>
                <div class="booking-form-grid booking-form-grid-phone">
                    <label class="booking-field">
                        <span class="booking-field-label">International code*</span>
                        <select name="phoneCode" required>
                            <option value="">Select a code</option>
                            <c:forEach var="code" items="${phoneCodes}">
                                <option value="${code}" ${(empty param.phoneCode ? '+84' : param.phoneCode) == code ? 'selected' : ''}><c:out value="${code}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="booking-field">
                        <span class="booking-field-label">Telephone number*</span>
                        <input type="tel" name="phone" maxlength="20" required
                               value="<c:out value='${not empty param.phone ? param.phone : prefillPhone}'/>">
                    </label>
                </div>
                <label class="booking-field">
                    <span class="booking-field-label">E-mail address*</span>
                    <input type="email" name="email" maxlength="120" required
                           value="<c:out value='${not empty param.email ? param.email : prefillEmail}'/>">
                </label>
                <label class="booking-field booking-field-short">
                    <span class="booking-field-label">Country/Region of residence*</span>
                    <select name="country" required>
                        <c:forEach var="country" items="${countries}">
                            <option value="${country}" ${(empty param.country ? 'Vietnam' : param.country) == country ? 'selected' : ''}><c:out value="${country}"/></option>
                        </c:forEach>
                    </select>
                </label>

                <h2>Prepare your stay</h2>
                <c:forEach var="sel" items="${selections}" varStatus="roomStatus">
                    <div class="booking-room-guests">
                        <h3>Room <c:out value="${roomStatus.count}"/>: <c:out value="${sel.categoryName}"/></h3>
                        <p class="booking-supporting"><c:out value="${sel.adultCount}"/>&#32;<c:out value="${sel.adultCount == 1 ? 'adult' : 'adults'}"/><c:if test="${sel.childCount > 0}">, <c:out value="${sel.childCount}"/>&#32;<c:out value="${sel.childCount == 1 ? 'child' : 'children'}"/></c:if>
                            &middot; <c:out value="${sel.packageName}"/></p>
                        <c:forEach begin="0" end="${sel.guestCount - 1}" var="j">
                            <c:set var="k" value="${roomStatus.index}_${j}"/>
                            <div class="booking-guest-row">
                                <label class="booking-field">
                                    <span class="booking-field-label">Title*</span>
                                    <select name="guestTitle_${k}" required>
                                        <option value="">Select</option>
                                        <c:forEach var="t" items="${titles}">
                                            <option value="${t}" ${param['guestTitle_'.concat(k)] == t ? 'selected' : ''}><c:out value="${t}"/></option>
                                        </c:forEach>
                                    </select>
                                </label>
                                <label class="booking-field">
                                    <span class="booking-field-label">First name*</span>
                                    <input type="text" name="guestFirst_${k}" maxlength="60" required
                                           value="<c:out value="${param['guestFirst_'.concat(k)]}"/>">
                                </label>
                                <label class="booking-field">
                                    <span class="booking-field-label">Surname*</span>
                                    <input type="text" name="guestSurname_${k}" maxlength="60" required
                                           value="<c:out value="${param['guestSurname_'.concat(k)]}"/>">
                                </label>
                                <label class="booking-field">
                                    <span class="booking-field-label">Traveler type*</span>
                                    <select name="guestType_${k}" required>
                                        <c:set var="defaultType" value="${j < sel.adultCount ? 'adult' : 'child'}"/>
                                        <c:forEach var="type" items="${travelerTypes}">
                                            <option value="${type}" ${(empty param['guestType_'.concat(k)] ? defaultType : param['guestType_'.concat(k)]) == type ? 'selected' : ''}><c:out value="${type}"/></option>
                                        </c:forEach>
                                    </select>
                                </label>
                            </div>
                        </c:forEach>
                    </div>
                </c:forEach>

                <label class="booking-field">
                    <span class="booking-field-label">Special request</span>
                    <textarea name="specialRequest" rows="3" maxlength="1000"><c:out value="${param.specialRequest}"/></textarea>
                </label>
                <p class="booking-supporting">
                    You may include any special requests. Special requests cannot be guaranteed, but we will do our best to meet your requirements.
                </p>

                <h2>Rate sale conditions</h2>
                <p class="booking-condition"><strong>Full payment:</strong> <fmt:formatNumber value="${grandTotal}" pattern="#,##0"/> VNĐ
                    (100% of the total, tax and service charge included, is charged when the booking is made).</p>
                <p class="booking-condition"><strong>Deposit:</strong> <fmt:formatNumber value="${grandDeposit}" pattern="#,##0"/> VNĐ
                    (50% of the total, tax and service charge included, is charged when the booking is made).</p>
                <p class="booking-condition"><strong>Balance:</strong> After a deposit, the balance of <fmt:formatNumber value="${grandDepositBalance}" pattern="#,##0"/> VNĐ
                    must be paid directly at check-in. Nothing is left to pay if you pay in full.</p>
                <p class="booking-condition"><strong>Cancellation terms and conditions:</strong>
                    <c:forEach var="sel" items="${selections}" varStatus="cs">
                        <c:if test="${fn:length(selections) > 1}"><br><em><c:out value="${sel.categoryName}"/> &middot; <c:out value="${sel.packageName}"/>:</em></c:if>
                        <c:choose>
                            <c:when test="${not empty sel.cancellationPolicy}"><c:out value="${sel.cancellationPolicy}"/></c:when>
                            <c:otherwise>This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.</c:otherwise>
                        </c:choose>
                    </c:forEach>
                    Deposits are non-refundable.
                </p>
                <p class="booking-condition">Your villa is held for 30 minutes while you pay. Payment is made by credit card or bank transfer.</p>

                <label class="booking-check">
                    <input type="checkbox" name="acceptTerms" value="on" required>
                    <span>* I have read the <a href="#salesConditions" data-open-dialog>Sales conditions of rate</a> and confirm that I agree and understand them.</span>
                </label>
                <p class="booking-supporting">
                    The Grand Haven collects data to manage your booking. See our privacy policy for how your
                    personal data is managed and how to exercise your rights.
                </p>
                <button class="booking-button booking-button-primary booking-button-wide" type="submit">CONFIRM AND CONTINUE TO PAYMENT</button>
            </form>

            <aside class="booking-your-stay">
                <h2>Your stay</h2>
                <p class="booking-supporting">Total stay: <c:out value="${nights}"/>&#32;<c:out value="${nights == 1 ? 'night' : 'nights'}"/></p>
                <div class="booking-stay-dates">
                    <div><strong><c:out value="${checkInText}"/></strong><span>Check-in 3:00 PM</span></div>
                    <span aria-hidden="true">&rarr;</span>
                    <div><strong><c:out value="${checkOutText}"/></strong><span>Check-out 12:00 PM</span></div>
                </div>
                <h3>Rooms</h3>
                <c:forEach var="sel" items="${selections}" varStatus="roomStatus">
                    <div class="booking-stay-room">
                        <div class="booking-stay-room-head">
                            <strong>1 x <c:out value="${sel.categoryName}"/></strong>
                            <span><fmt:formatNumber value="${sel.total}" pattern="#,##0"/> VNĐ</span>
                        </div>
                        <span class="booking-room-fees">Includes taxes &amp; fees: <fmt:formatNumber value="${sel.taxesAndFees}" pattern="#,##0"/> VNĐ</span>
                        <span><c:out value="${sel.guestCount}"/>&#32;<c:out value="${sel.guestCount == 1 ? 'guest' : 'guests'}"/></span>
                        <span><c:out value="${sel.packageName}"/></span>
                        <c:choose>
                            <c:when test="${fn:length(selections) > 1}">
                                <c:url var="deleteUrl" value="/booking/summary">
                                    <c:param name="checkIn" value="${checkIn}"/>
                                    <c:param name="checkOut" value="${checkOut}"/>
                                    <c:forEach var="other" items="${selections}" varStatus="otherStatus">
                                        <c:if test="${otherStatus.index != roomStatus.index}">
                                            <c:param name="room" value="${other.token}"/>
                                        </c:if>
                                    </c:forEach>
                                </c:url>
                            </c:when>
                            <c:otherwise>
                                <c:url var="deleteUrl" value="/booking/rooms">
                                    <c:param name="checkIn" value="${checkIn}"/>
                                    <c:param name="checkOut" value="${checkOut}"/>
                                    <c:param name="roomGuests" value="${sel.guestCount}"/>
                                    <c:param name="roomChildren" value="${sel.childCount}"/>
                                </c:url>
                            </c:otherwise>
                        </c:choose>
                        <a class="text-link" href="${deleteUrl}">Delete</a>
                    </div>
                </c:forEach>
                <dl class="booking-facts">
                    <div><dt>Stay price</dt><dd><fmt:formatNumber value="${grandSubtotal}" pattern="#,##0"/> VNĐ</dd></div>
                    <div><dt>Tax (<c:out value="${taxPercent}"/>%)</dt><dd><fmt:formatNumber value="${grandTax}" pattern="#,##0"/> VNĐ</dd></div>
                    <div><dt>Service charge (<c:out value="${servicePercent}"/>%)</dt><dd><fmt:formatNumber value="${grandService}" pattern="#,##0"/> VNĐ</dd></div>
                    <div class="booking-total"><dt>Total</dt><dd><fmt:formatNumber value="${grandTotal}" pattern="#,##0"/> VNĐ</dd></div>
                </dl>
            </aside>
        </div>

    <dialog id="salesConditions" class="booking-dialog" aria-labelledby="salesConditionsTitle">
        <div class="booking-dialog-head">
            <h2 id="salesConditionsTitle">Sales conditions of rate</h2>
            <button type="button" class="booking-dialog-close" data-close-dialog aria-label="Close">&times;</button>
        </div>
        <div class="booking-dialog-body">
            <section>
                <h3>Cancellation terms and conditions</h3>
                <c:forEach var="sel" items="${selections}">
                    <c:if test="${fn:length(selections) > 1}"><p class="booking-dialog-room"><c:out value="${sel.categoryName}"/> &middot; <c:out value="${sel.packageName}"/></p></c:if>
                    <p>
                        <c:choose>
                            <c:when test="${not empty sel.cancellationPolicy}"><c:out value="${sel.cancellationPolicy}"/></c:when>
                            <c:otherwise>This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.</c:otherwise>
                        </c:choose>
                    </p>
                </c:forEach>
                <p>Deposits are non-refundable.</p>
            </section>
            <section>
                <h3>Payment and billing currency</h3>
                <p>The full amount, or a 50% deposit with the remaining 50% paid at check-in, including extras, is charged when the booking is made.</p>
                <p>Your account will be debited in VND .</p>
            </section>
            <section>
                <h3>Hours</h3>
                <p>Check-in time from: 3:00 PM<br>Latest check-out time: 12:00 PM</p>
            </section>
            <section>
                <h3>Credit cards accepted</h3>
                <p class="booking-cards" aria-label="Visa and Mastercard">
                    <span class="booking-card-visa">VISA</span>
                    <span class="booking-card-mastercard" aria-hidden="true"><i></i><i></i></span>
                </p>
                <p>Bank transfer is also accepted.</p>
            </section>
        </div>
        <div class="booking-dialog-foot">
            <button type="button" class="booking-button booking-button-primary" data-close-dialog>OK</button>
        </div>
    </dialog>
    </main>
    <%@ include file="fragments/booking-bottom.jspf" %>
    <script src="${pageContext.request.contextPath}/assets/js/booking-summary.js"></script>
</body>
</html>
