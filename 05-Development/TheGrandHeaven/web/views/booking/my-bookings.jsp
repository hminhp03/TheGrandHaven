<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- my-bookings.jsp — Module 2 · UC10 (liên kết đánh giá UC23) · Actor: Guest
     Dữ liệu: bookings (danh sách do ViewBookingServlet truyền sang), accountEmail.
     UC10: booking chỉ thuộc guest_profile của account đang đăng nhập; mỗi thẻ hiển thị lịch sử thanh toán.
     Hủy booking gửi bookingId về ViewBookingServlet để Service kiểm tra quyền sở hữu và điều kiện hủy. --%>

<!DOCTYPE html>

<html lang="${empty currentLang ? 'en' : currentLang}">

<head>

    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>My bookings - The Grand Haven</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">

    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>

    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/portal.css?v=20261112-btn-1">

    <%@ include file="/views/fragments/site-chrome-style.jspf" %>

</head>

<body class="pt-body" data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">

<c:set var="portalActive" value="bookings"/>

<%@ include file="/views/fragments/portal-header.jspf" %>

<c:set var="accountEmail" value="${sessionScope.user.email}"/>

<c:set var="emailHint" value="${fn:substring(accountEmail, 0, 1)}***${fn:substring(accountEmail, fn:indexOf(accountEmail, '@'), fn:length(accountEmail))}"/>

<main class="mb-main">

    <p class="mb-eyebrow">Your island stays</p>

    <h1 class="mb-title">My bookings</h1>

    <p class="mb-lede">See your current, upcoming and past stays, check what you have paid, and manage a booking.</p>

<c:if test="${not empty flashMessage}">

        <p class="mb-flash ${flashKind == 'ok' ? '' : 'is-error'}" role="status"><c:out value="${flashMessage}"/></p>

    </c:if>

<div class="mb-toolbar">

        <div class="mb-tabs" role="tablist" aria-label="Booking status">

            <button type="button" class="mb-tab is-active" role="tab" data-tab="all">All<small><c:out value="${fn:length(bookings.all)}"/></small></button>

            <button type="button" class="mb-tab" role="tab" data-tab="upcoming">Upcoming<small><c:out value="${fn:length(bookings.upcoming)}"/></small></button>

            <button type="button" class="mb-tab" role="tab" data-tab="staying">Staying now<small><c:out value="${fn:length(bookings.active)}"/></small></button>

            <button type="button" class="mb-tab" role="tab" data-tab="pending">Awaiting payment<small><c:out value="${fn:length(bookings.pending)}"/></small></button>

            <button type="button" class="mb-tab" role="tab" data-tab="past">Past<small><c:out value="${fn:length(bookings.past)}"/></small></button>

            <button type="button" class="mb-tab" role="tab" data-tab="cancelled">Cancelled / no-show<small><c:out value="${fn:length(bookings.cancelled)}"/></small></button>

        </div>

        <div class="mb-tools">

            <label class="mb-search">

                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#8c897f" stroke-width="2" stroke-linecap="round" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>

                <input type="search" id="mbSearch" placeholder="Search code, villa or package" aria-label="Search bookings" autocomplete="off">

            </label>

            <div class="mb-filter">

                <button type="button" class="mb-btn" id="mbFilterButton" aria-haspopup="true" aria-expanded="false">

                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M3 5h18M6 12h12M10 19h4"/></svg>Filter
                </button>

                <div class="mb-popover" id="mbFilterPanel" hidden>

                    <fieldset>

                        <legend>Payment</legend>

                        <label><input type="radio" name="mbPay" value="" checked> Any</label>

                        <label><input type="radio" name="mbPay" value="due"> Balance still due</label>

                        <label><input type="radio" name="mbPay" value="paid"> Paid in full</label>

                    </fieldset>

                    <fieldset>

                        <legend>Sort by check-in</legend>

                        <label><input type="radio" name="mbSort" value="" checked> Default order</label>

                        <label><input type="radio" name="mbSort" value="asc"> Nearest first</label>

                        <label><input type="radio" name="mbSort" value="desc"> Latest first</label>

                    </fieldset>

                    <button type="button" class="mb-btn" id="mbFilterReset">Reset filters</button>

                </div>

            </div>

        </div>

    </div>

<c:choose>

        <c:when test="${empty bookings.all}">

            <section class="mb-list"><div class="mb-empty">

                <p>You have no bookings yet.</p>

                <a href="${pageContext.request.contextPath}/booking/new">Book a stay</a>

            </div></section>

        </c:when>

        <c:otherwise>

        <section class="mb-list" id="mbList" aria-live="polite">

            <c:forEach var="b" items="${bookings.all}" varStatus="st">

                <c:set var="paidInFull" value="${not b.released and b.paidAmount.signum() > 0 and b.balanceDue.signum() == 0}"/>

                <article class="mb-row ${b.released ? 'is-cancelled' : ''}" data-group="${b.group}" data-order="${st.index}"
                         data-checkin="${b.checkIn}" data-balance="${b.balanceDue.signum() > 0 and b.status != 'Pending' ? 'due' : (paidInFull ? 'paid' : '')}"
                         data-search="<c:out value='${fn:toLowerCase(b.bookingCode)} ${fn:toLowerCase(b.categoryName)} ${fn:toLowerCase(b.packageName)} ${fn:toLowerCase(b.villaNumber)}'/>">

                    <div class="mb-row-top">

                        <div class="mb-date">

                            <span><c:out value="${b.checkInWeekday}"/></span>

                            <strong><c:out value="${b.checkInDayMonth}"/></strong>

                            <small><c:out value="${b.checkInYear}"/></small>

                        </div>

                        <span class="mb-divider" aria-hidden="true"></span>

                        <div class="mb-when">

                            <div>

                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#6b685d" stroke-width="1.8" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>

                                <span>Check-in 3:00 PM<br>Check-out <c:out value="${b.checkOutDayMonth}"/>, 12:00 PM</span>

                            </div>

                            <div>

                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#6b685d" stroke-width="1.8" stroke-linecap="round" aria-hidden="true"><path d="M12 21s7-6.2 7-11a7 7 0 0 0-14 0c0 4.8 7 11 7 11Z"/><circle cx="12" cy="10" r="2.5"/></svg>

                                <span><c:out value="${b.categoryName}"/><br>

                                    <c:choose><c:when test="${not empty b.villaNumber}">Villa <c:out value="${b.villaNumber}"/></c:when><c:otherwise>Villa assigned at check-in</c:otherwise></c:choose></span>

                            </div>

                        </div>

                        <div class="mb-info mb-main-info">

                            <h2><c:out value="${b.packageName}"/></h2>

                            <p class="mb-quote"><c:out value="${b.bookingCode}"/> &middot; <c:out value="${b.nights}"/>&#32;<c:out value="${b.nights == 1 ? 'night' : 'nights'}"/> &middot;
                                <c:out value="${b.checkInDayMonth}"/> &rarr; <c:out value="${b.checkOutDayMonth}"/></p>

                            <div class="mb-people">

                                <span class="mb-avatars" aria-hidden="true">

                                    <c:forEach var="name" items="${b.guestNames}" end="2"><span class="mb-avatar"><c:out value="${fn:toUpperCase(fn:substring(name, 0, 1))}"/></span></c:forEach>

                                    <c:if test="${empty b.guestNames}"><span class="mb-avatar">&bull;</span></c:if>

                                </span>

                                <span><c:choose>

                                    <c:when test="${not empty b.guestNames}"><c:forEach var="name" items="${b.guestNames}" end="1" varStatus="gs"><c:out value="${name}"/><c:if test="${not gs.last}">, </c:if></c:forEach><c:if test="${fn:length(b.guestNames) > 2}"> +<c:out value="${fn:length(b.guestNames) - 2}"/></c:if></c:when>

                                    <c:otherwise><c:out value="${b.guestCount}"/>&#32;<c:out value="${b.guestCount == 1 ? 'guest' : 'guests'}"/></c:otherwise></c:choose></span>

                            </div>

                        </div>

                        <div class="mb-actions">

                            <span class="mb-chip ${b.status == 'Confirmed' ? 'is-ok' : (b.status == 'Pending' ? 'is-warn' : (b.status == 'Checked-In' ? 'is-info' : (b.released ? 'is-off' : '')))}"><c:choose>

                                <c:when test="${b.status == 'Pending'}">Awaiting payment<c:if test="${b.holdSecondsLeft > 0}"> &middot; <span class="hold-countdown" role="timer" aria-live="off" data-hold-seconds="${b.holdSecondsLeft}"><span class="hold-countdown-time" data-hold-text><c:out value="${b.holdMinutesLeft}"/> min</span><span class="hold-countdown-suffix"> left</span></span></c:if></c:when>

                                <c:when test="${b.status == 'Checked-In'}">Staying now</c:when>

                                <c:when test="${b.status == 'Checked-Out'}">Completed</c:when>

                                <c:otherwise><c:out value="${b.status}"/></c:otherwise></c:choose></span>

                            <div class="mb-price"><fmt:formatNumber value="${b.total}" pattern="#,##0"/> VNĐ
                                <small><c:choose>

                                    <c:when test="${b.released}"><c:out value="${b.paymentState}"/></c:when>

                                    <c:when test="${b.status == 'Pending'}">Not paid yet</c:when>

                                    <c:when test="${paidInFull}">Paid in full</c:when>

                                    <c:otherwise>Balance <fmt:formatNumber value="${b.balanceDue}" pattern="#,##0"/> VNĐ at check-in</c:otherwise></c:choose></small></div>

                            <div class="mb-actions-line">

                                <c:if test="${b.status == 'Pending'}">

                                    <%-- [ĐIỀU HƯỚNG] LINK "Pay now" — chỉ hiện khi booking đang Pending
                                         → Đích            : GET /booking/payment?ids=<bookingId>
                                         → Servlet xử lý   : BookingPaymentServlet
                                         → Chứng minh      : F12 > Network thấy GET /booking/payment?ids=... Status 200. --%>
                                    <a class="mb-btn mb-btn-primary" href="${pageContext.request.contextPath}/booking/payment?ids=${b.bookingId}">Pay now</a>

                                </c:if>

                                <c:if test="${b.status == 'Checked-Out'}">

                                    <%-- [ĐIỀU HƯỚNG] LINK "Review stay" — chỉ hiện với booking đã Checked-Out
                                         → Đích            : GET /guest/reviews/new?bookingId=<bookingId>
                                         → Servlet xử lý   : SubmitReviewServlet.doGet() → review.jsp
                                         → Chứng minh      : F12 > Network thấy GET /guest/reviews/new?bookingId=... Status 200. --%>
                                    <a class="mb-btn" href="${pageContext.request.contextPath}/guest/reviews/new?bookingId=${b.bookingId}">Review stay</a>

                                </c:if>

                                <c:if test="${b.cancellable}">

                                    <button type="button" class="mb-btn" data-cancel
                                            data-id="${b.bookingId}" data-code="<c:out value='${b.bookingCode}'/>"
                                            data-title="<c:out value='${b.categoryName}'/> &middot; <c:out value='${b.packageName}'/>"
                                            data-dates="<c:out value='${b.checkInDayMonth}'/> &rarr; <c:out value='${b.checkOutDayMonth}'/>&#32;<c:out value='${b.checkInYear}'/>"
                                            data-paid="<fmt:formatNumber value='${b.paidAmount}' pattern='#,##0'/>" data-paid-amount="${b.paidAmount}">Cancel booking</button>

                                </c:if>

                                <div class="mb-menu">

                                    <button type="button" class="mb-btn mb-btn-icon" data-menu aria-haspopup="true" aria-expanded="false" aria-label="More actions for ${fn:escapeXml(b.bookingCode)}">

                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1Z"/></svg>

                                    </button>

                                    <div class="mb-menu-list" hidden>

                                        <button type="button" data-toggle-detail>Payment &amp; booking details</button>

                                        <c:if test="${b.group == 'staying' || b.group == 'upcoming'}">

                                            <a href="${pageContext.request.contextPath}/itinerary?bookingId=${b.bookingId}">View itinerary</a>

                                        </c:if>

                                        <a href="${pageContext.request.contextPath}/booking/new">Book another stay</a>

                                        <c:if test="${b.cancellable}">

                                            <button type="button" class="is-danger" data-cancel
                                                    data-id="${b.bookingId}" data-code="<c:out value='${b.bookingCode}'/>"
                                                    data-title="<c:out value='${b.categoryName}'/> &middot; <c:out value='${b.packageName}'/>"
                                                    data-dates="<c:out value='${b.checkInDayMonth}'/> &rarr; <c:out value='${b.checkOutDayMonth}'/>&#32;<c:out value='${b.checkInYear}'/>"
                                                    data-paid="<fmt:formatNumber value='${b.paidAmount}' pattern='#,##0'/>" data-paid-amount="${b.paidAmount}">Request cancellation</button>

                                        </c:if>

                                    </div>

                                </div>

                            </div>

                        </div>

                    </div>

<div class="mb-detail" hidden>

                        <section>

                            <h3>Payment</h3>

                            <dl>

                                <div><dt>Total (tax &amp; service included)</dt><dd><fmt:formatNumber value="${b.total}" pattern="#,##0"/> VNĐ</dd></div>

                                <div><dt>Paid so far</dt><dd><fmt:formatNumber value="${b.paidAmount}" pattern="#,##0"/> VNĐ</dd></div>

                                <div><dt><c:out value="${b.released ? 'Refund' : 'Balance due at check-in'}"/></dt>

                                    <dd><c:choose><c:when test="${b.released}">None &middot; non-refundable</c:when><c:otherwise><fmt:formatNumber value="${b.balanceDue}" pattern="#,##0"/> VNĐ</c:otherwise></c:choose></dd></div>

                                <div><dt>Payment status</dt><dd><c:out value="${b.paymentState}"/></dd></div>

                            </dl>

                            <c:if test="${not empty b.payments}">

                                <ul class="mb-pay">

                                    <c:forEach var="p" items="${b.payments}">

                                        <li><strong><c:out value="${p.option == 'Deposit' ? '50% deposit' : (p.option == 'Full' ? 'Paid in full' : 'Balance')}"/> &middot; <fmt:formatNumber value="${p.amount}" pattern="#,##0"/> VNĐ</strong>

                                            <small><c:out value="${p.method}"/> &middot; ref <c:out value="${p.reference}"/><c:if test="${not empty p.paidAt}"> &middot; <c:out value="${fn:replace(fn:substring(p.paidAt, 0, 16), 'T', ' ')}"/></c:if></small></li>

                                    </c:forEach>

                                </ul>

                            </c:if>

                            <p>Every package is non-refundable, and a deposit is not refunded either.<c:if test="${b.status == 'Confirmed' and b.balanceDue.signum() > 0}"> The balance is paid at check-in.</c:if></p>

                        </section>

                        <section>

                            <h3>Booking information</h3>

                            <dl>

                                <div><dt>Booking code</dt><dd><c:out value="${b.bookingCode}"/></dd></div>

                                <div><dt>Stay</dt><dd><c:out value="${b.checkIn}"/> &rarr; <c:out value="${b.checkOut}"/></dd></div>

                                <div><dt>Villa</dt><dd><c:out value="${b.categoryName}"/><c:if test="${not empty b.villaNumber}"> &middot; <c:out value="${b.villaNumber}"/></c:if></dd></div>

                                <div><dt>Package</dt><dd><c:out value="${b.packageName}"/></dd></div>

                                <c:if test="${not empty b.createdAt}"><div><dt>Booked on</dt><dd><c:out value="${fn:substring(b.createdAt, 0, 10)}"/></dd></div></c:if>

                            </dl>

                            <c:if test="${not empty b.bookerLine}"><p><strong>Booked by:</strong> <c:out value="${b.bookerLine}"/></p></c:if>

                            <c:if test="${not empty b.guestNames}"><p><strong>Guests:</strong> <c:forEach var="name" items="${b.guestNames}" varStatus="gs"><c:out value="${name}"/><c:if test="${not gs.last}">, </c:if></c:forEach></p></c:if>

                            <c:if test="${not empty b.specialRequest}"><p><strong>Special request:</strong> <c:out value="${b.specialRequest}"/></p></c:if>

                        </section>

                    </div>

                </article>

            </c:forEach>

            <div class="mb-empty" id="mbNone" hidden>No booking matches your search or filters.</div>

        </section>

        </c:otherwise>

    </c:choose>

</main>

<dialog class="mb-dialog" id="mbCancelDialog" aria-labelledby="mbCancelTitle" data-email="<c:out value='${fn:toLowerCase(accountEmail)}'/>">

    <%-- [ĐIỀU HƯỚNG] FORM xác nhận hủy — checkbox không chọn sẵn; email phải khớp tài khoản trước khi gửi
         → Đích            : POST /my-bookings/cancel (bookingId, acknowledge, confirmEmail, _csrf)
         → Servlet xử lý   : ViewBookingServlet.doPost() → StayService.cancelBooking()
         → Sau khi đổi      : redirect về /my-bookings
         → Chứng minh      : F12 > Network (Preserve log) thấy POST Status 302 rồi GET /my-bookings Status 200. --%>
    <form method="post" action="${pageContext.request.contextPath}/my-bookings/cancel" id="mbCancelForm" autocomplete="off">

        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

        <input type="hidden" name="bookingId" id="mbCancelId">

        <h2 id="mbCancelTitle">Cancel booking <span id="mbCancelCode"></span>?</h2>

        <p><strong id="mbCancelStay"></strong><br><span id="mbCancelDates"></span></p>

        <div class="mb-warning" role="alert">

            <strong>This cannot be refunded.</strong>

            <span id="mbCancelPaidText"></span>

        </div>

        <label class="mb-check">

            <input type="checkbox" name="acknowledge" id="mbCancelAck">

            <span>I understand that every package is non-refundable and that the amount I have paid, including any deposit, will not be returned.</span>

        </label>

        <label class="mb-field" for="mbCancelEmail">Type your account e-mail to confirm
            <input type="email" id="mbCancelEmail" name="confirmEmail" placeholder="<c:out value='${emailHint}'/>" required>

            <small>It must match the e-mail of this account (<c:out value="${emailHint}"/>).</small>

        </label>

        <div class="mb-dialog-actions">

            <button type="button" class="mb-btn" id="mbCancelClose">Keep my booking</button>

            <button type="submit" class="mb-btn mb-btn-danger" id="mbCancelSubmit" disabled>Cancel booking</button>

        </div>

    </form>

</dialog>

<script>
    <%-- [HÀNH VI JS] Tab, bộ lọc và hộp xác nhận chỉ đổi giao diện; hủy booking gửi form POST ở trên. --%>

    (function () {

        var rows = Array.prototype.slice.call(document.querySelectorAll('.mb-row'));

        var list = document.getElementById('mbList');

        var none = document.getElementById('mbNone');

        var state = {tab: 'all', q: '', pay: '', sort: ''};

function apply() {

            var visible = 0;

            var ordered = rows.slice();

            if (state.sort) {

                ordered.sort(function (a, b) {

                    var d = a.dataset.checkin.localeCompare(b.dataset.checkin);

                    return state.sort === 'asc' ? d : -d;

                });

            } else {

                ordered.sort(function (a, b) { return a.dataset.order - b.dataset.order; });

            }

            ordered.forEach(function (row) {

                if (list) { list.insertBefore(row, none); }

                var show = (state.tab === 'all' || row.dataset.group === state.tab)

                        && (!state.q || row.dataset.search.indexOf(state.q) !== -1)

                        && (!state.pay || row.dataset.balance === state.pay);

                row.hidden = !show;

                if (show) { visible++; }

            });

            if (none) { none.hidden = visible !== 0; }

        }

document.querySelectorAll('.mb-tab').forEach(function (tab) {

            tab.addEventListener('click', function () {

                document.querySelectorAll('.mb-tab').forEach(function (t) { t.classList.toggle('is-active', t === tab); });

                state.tab = tab.dataset.tab;

                apply();

            });

        });

        var search = document.getElementById('mbSearch');

        if (search) { search.addEventListener('input', function () { state.q = search.value.trim().toLowerCase(); apply(); }); }

// Mở/đóng bảng chọn bộ lọc và cập nhật trạng thái hiển thị của danh sách booking.

        var fButton = document.getElementById('mbFilterButton');

        var fPanel = document.getElementById('mbFilterPanel');

        fButton.addEventListener('click', function (e) {

            e.stopPropagation();

            fPanel.hidden = !fPanel.hidden;

            fButton.setAttribute('aria-expanded', String(!fPanel.hidden));

        });

        fPanel.addEventListener('click', function (e) { e.stopPropagation(); });

        fPanel.querySelectorAll('input').forEach(function (input) {

            input.addEventListener('change', function () {

                state.pay = fPanel.querySelector('input[name="mbPay"]:checked').value;

                state.sort = fPanel.querySelector('input[name="mbSort"]:checked').value;

                apply();

            });

        });

        document.getElementById('mbFilterReset').addEventListener('click', function () {

            fPanel.querySelectorAll('input[value=""]').forEach(function (input) { input.checked = true; });

            state.pay = ''; state.sort = ''; apply();

        });

// Điều khiển menu thao tác và phần thông tin chi tiết của từng booking.

        function closeMenus() {

            document.querySelectorAll('.mb-menu-list').forEach(function (m) { m.hidden = true; });

            document.querySelectorAll('[data-menu]').forEach(function (b) { b.setAttribute('aria-expanded', 'false'); });

            fPanel.hidden = true;

            fButton.setAttribute('aria-expanded', 'false');

        }

        document.addEventListener('click', closeMenus);

        document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { closeMenus(); } });

        document.querySelectorAll('[data-menu]').forEach(function (button) {

            button.addEventListener('click', function (e) {

                e.stopPropagation();

                var menu = button.parentNode.querySelector('.mb-menu-list');

                var open = menu.hidden;

                closeMenus();

                menu.hidden = !open;

                button.setAttribute('aria-expanded', String(open));

            });

        });

        document.querySelectorAll('[data-toggle-detail]').forEach(function (button) {

            button.addEventListener('click', function () {

                var detail = button.closest('.mb-row').querySelector('.mb-detail');

                detail.hidden = !detail.hidden;

            });

        });

        document.querySelectorAll('.mb-row-top .mb-info').forEach(function (info) {

            info.style.cursor = 'pointer';

            info.addEventListener('click', function () {

                var detail = info.closest('.mb-row').querySelector('.mb-detail');

                detail.hidden = !detail.hidden;

            });

        });

// Chỉ gửi yêu cầu hủy sau khi khách xác nhận không hoàn tiền và nhập lại email tài khoản.

        var dialog = document.getElementById('mbCancelDialog');

        var ack = document.getElementById('mbCancelAck');

        var email = document.getElementById('mbCancelEmail');

        var submit = document.getElementById('mbCancelSubmit');

        var accountEmail = (dialog.dataset.email || '').trim();

        function ready() {

            var matches = accountEmail !== '' && email.value.trim().toLowerCase() === accountEmail;

            email.classList.toggle('is-ok', matches);

            submit.disabled = !(ack.checked && matches);

        }

        ack.addEventListener('change', ready);

        email.addEventListener('input', ready);

        document.querySelectorAll('[data-cancel]').forEach(function (button) {

            button.addEventListener('click', function () {

                closeMenus();

                document.getElementById('mbCancelId').value = button.dataset.id;

                document.getElementById('mbCancelCode').textContent = button.dataset.code;

                document.getElementById('mbCancelStay').textContent = button.dataset.title;

                document.getElementById('mbCancelDates').textContent = button.dataset.dates;

                var paid = parseFloat(button.dataset.paidAmount || '0');

                document.getElementById('mbCancelPaidText').textContent = paid > 0

                    ? ' The ' + button.dataset.paid + ' VNĐ you have paid will not be refunded, and the booking will be released immediately.'

                    : ' You have not paid anything yet. The booking will be released immediately and cannot be restored.';

                ack.checked = false; email.value = ''; ready();

                if (typeof dialog.showModal === 'function') { dialog.showModal(); } else { dialog.setAttribute('open', ''); }

                email.focus();

            });

        });

        document.getElementById('mbCancelClose').addEventListener('click', function () { dialog.close(); });

        apply();

    })();

</script>

<%@ include file="/views/fragments/site-footer.jspf" %>

<script src="${pageContext.request.contextPath}/assets/js/i18n-booking.js?v=20261112-i18n-2"></script>

<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>

<script src="${pageContext.request.contextPath}/assets/js/hold-countdown.js"></script>

</body>

</html>
