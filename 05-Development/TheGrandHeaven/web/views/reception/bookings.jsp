<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC08: sổ lễ tân là dữ liệu tổng hợp booking, người đặt, package, room_booking và villa_category.
     Bộ lọc ngày áp dụng ở DAO; từ khóa/trạng thái/phân trang được Service xử lý trước khi forward.
     Đây là màn hình tra cứu; thay đổi trạng thái được thực hiện qua workspace/Service riêng. --%>
<!DOCTYPE html>
<html lang="${empty sessionScope.lang ? 'en' : sessionScope.lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bookings - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body class="reception-experience reception-bookings" data-screen="33">
<c:set var="rcActive" value="bookings"/>
<c:set var="rcCrumb" value="Bookings"/>
<%@ include file="fragments/rc-top.jspf" %>
    <%-- Giữ tìm kiếm, loại villa và khoảng ngày; từng liên kết bổ sung trạng thái hoặc số trang tương ứng. --%>
    <c:url var="scopeUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:if test="${not empty filter.from}"><c:param name="from" value="${filter.from}"/></c:if>
        <c:if test="${not empty filter.to}"><c:param name="to" value="${filter.to}"/></c:if>
    </c:url>
    <c:set var="sep" value="${fn:contains(scopeUrl, '?') ? '&amp;' : '?'}"/>
    <c:url var="statusUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:if test="${not empty filter.from}"><c:param name="from" value="${filter.from}"/></c:if>
        <c:if test="${not empty filter.to}"><c:param name="to" value="${filter.to}"/></c:if>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
    </c:url>
    <c:set var="psep" value="${fn:contains(statusUrl, '?') ? '&amp;' : '?'}"/>
    <c:url var="selectionUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:if test="${not empty filter.from}"><c:param name="from" value="${filter.from}"/></c:if>
        <c:if test="${not empty filter.to}"><c:param name="to" value="${filter.to}"/></c:if>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
        <c:if test="${filter.page > 1}"><c:param name="page" value="${filter.page}"/></c:if>
    </c:url>
    <c:set var="selectionSep" value="${fn:contains(selectionUrl, '?') ? '&amp;' : '?'}"/>
    <c:set var="ctx" value="${pageContext.request.contextPath}/reception/bookings"/>
    <c:set var="monthStart" value="${today.withDayOfMonth(1)}"/>
    <c:set var="monthEnd" value="${today.withDayOfMonth(today.lengthOfMonth())}"/>
    <c:url var="todayUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:param name="from" value="${today}"/><c:param name="to" value="${today}"/>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
    </c:url>
    <c:url var="nextWeekUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:param name="from" value="${today}"/><c:param name="to" value="${today.plusDays(6)}"/>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
    </c:url>
    <c:url var="monthUrl" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:param name="from" value="${monthStart}"/><c:param name="to" value="${monthEnd}"/>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
    </c:url>
    <c:url var="last30Url" value="/reception/bookings">
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
        <c:param name="from" value="${today.minusDays(29)}"/><c:param name="to" value="${today}"/>
        <c:if test="${not empty filter.status}"><c:param name="status" value="${filter.status}"/></c:if>
    </c:url>

    <div class="rc-head">
        <div>
            <p class="rc-eyebrow">Reception operations</p>
            <h1>Bookings <span class="rc-count"><c:out value="${result.all}"/></span></h1>
            <p class="rc-lede">Every reservation of the resort. Filter by stay dates, status, villa or guest, then open one to see the full picture.</p>
        </div>
        <div class="rc-head-tools">
            <a class="rc-btn rc-btn-dark" href="${pageContext.request.contextPath}/reception/arrivals?walkin=1">+ Walk-in guest</a>
        </div>
    </div>

    <nav class="rc-tabs" role="tablist" aria-label="Booking status">
        <a role="tab" aria-selected="${empty filter.status}" class="${empty filter.status ? 'is-active' : ''}" href="${scopeUrl}">All <small><c:out value="${result.all}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'Pending'}" class="${filter.status == 'Pending' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=Pending">Pending <small><c:out value="${result.pending}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'Confirmed'}" class="${filter.status == 'Confirmed' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=Confirmed">Confirmed <small><c:out value="${result.confirmed}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'Checked-In'}" class="${filter.status == 'Checked-In' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=Checked-In">In house <small><c:out value="${result.checkedIn}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'Checked-Out'}" class="${filter.status == 'Checked-Out' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=Checked-Out">Departed <small><c:out value="${result.checkedOut}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'Cancelled'}" class="${filter.status == 'Cancelled' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=Cancelled">Cancelled <small><c:out value="${result.cancelled}"/></small></a>
        <a role="tab" aria-selected="${filter.status == 'No-Show'}" class="${filter.status == 'No-Show' ? 'is-active' : ''}" href="${scopeUrl}${sep}status=No-Show">No-show <small><c:out value="${result.noShow}"/></small></a>
    </nav>

    <c:if test="${not empty result.arrivingToday}">
    <section class="rc-card" aria-labelledby="waitTitle">
        <div class="rc-card-head">
            <h2 id="waitTitle">Waiting for check-in today</h2>
            <span class="rc-muted"><c:out value="${fn:length(result.arrivingToday)}"/> guest(s)</span>
        </div>
        <div class="rc-cards">
            <c:forEach var="a" items="${result.arrivingToday}">
                <a class="rc-guestcard" href="${selectionUrl}${selectionSep}id=${a.bookingId}">
                    <span class="rc-guestcard-top"><strong><c:out value="${a.bookerName}"/></strong>
                        <span class="rc-chip is-${a.readiness.tone}"><c:out value="${a.readiness.label}"/></span></span>
                    <span class="rc-guestcard-row"><small>Booking</small><span><c:out value="${a.bookingCode}"/></span></span>
                    <span class="rc-guestcard-row"><small>Villa</small><span><c:out value="${a.categoryName}"/></span></span>
                    <span class="rc-guestcard-row"><small>Stay</small><span><c:out value="${a.nights}"/> night<c:if test="${a.nights != 1}">s</c:if> &middot; <c:out value="${a.guestCount}"/> guest<c:if test="${a.guestCount != 1}">s</c:if></span></span>
                </a>
            </c:forEach>
        </div>
    </section>
    </c:if>

    <form class="rc-filters" action="${ctx}" method="get" aria-label="Find a booking">
        <c:if test="${not empty filter.status}"><input type="hidden" name="status" value="${filter.status}"></c:if>
        <label class="rc-grow">Search guest, booking code, villa or package
            <input type="search" name="q" maxlength="60" value="<c:out value='${filter.query}'/>" placeholder="e.g. GH-000012 or Amelia">
        </label>
        <label>Villa category
            <select name="categoryId">
                <option value="">All categories</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.villaCategoryId}" ${filter.categoryId == cat.villaCategoryId ? 'selected' : ''}><c:out value="${cat.categoryName}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Stay from
            <input type="date" name="from" value="<c:out value='${filter.from}'/>">
        </label>
        <label>Stay to
            <input type="date" name="to" value="<c:out value='${filter.to}'/>">
        </label>
        <button class="rc-btn rc-btn-dark" type="submit">Filter</button>
        <c:if test="${filter.filtered}"><a class="rc-btn" href="${ctx}">Clear</a></c:if>
    </form>
    <div class="rc-presets" aria-label="Quick date ranges">
        <span class="rc-presets-label">Quick range</span>
        <a class="${filter.from == today and filter.to == today ? 'is-active' : ''}" href="${todayUrl}">Today</a>
        <a class="${filter.from == today and filter.to == today.plusDays(6) ? 'is-active' : ''}" href="${nextWeekUrl}">Next 7 days</a>
        <a class="${filter.from == monthStart and filter.to == monthEnd ? 'is-active' : ''}" href="${monthUrl}">This month</a>
        <a class="${filter.from == today.minusDays(29) and filter.to == today ? 'is-active' : ''}" href="${last30Url}">Last 30 days</a>
    </div>

    <div class="rc-booking-layout">
        <section class="rc-card rc-booking-list-panel" aria-labelledby="recordsTitle">
            <div class="rc-card-head">
                <h2 id="recordsTitle">Booking records</h2>
                <span class="rc-muted"><c:out value="${result.total}"/> booking(s) &middot; newest stay first</span>
            </div>
            <c:choose>
                <c:when test="${empty result.rows}"><p class="rc-empty">No booking matches these filters.</p></c:when>
                <c:otherwise>
                    <div class="rc-table-wrap">
                    <table class="rc-table">
                        <thead><tr><th>Booking</th><th>Guest</th><th>Stay</th><th>Villa</th><th>Status</th><th>Payment</th><th>Total</th><th>Action</th></tr></thead>
                        <tbody>
                        <c:forEach var="b" items="${result.rows}">
                            <tr class="${b.bookingId == selectedId ? 'is-selected' : ''}">
                                <td><strong><c:out value="${b.bookingCode}"/></strong><small>Booked <c:out value="${b.createdLabel}"/></small></td>
                                <td><strong><c:out value="${b.bookerName}"/></strong><small><c:out value="${b.guestCount}"/> guest<c:if test="${b.guestCount != 1}">s</c:if> &middot; <c:out value="${b.bookerEmail}"/></small></td>
                                <td><c:out value="${b.checkInLabel}"/> &rarr; <c:out value="${b.checkOutLabel}"/><small><c:out value="${b.nights}"/> night<c:if test="${b.nights != 1}">s</c:if></small></td>
                                <td><strong><c:choose><c:when test="${not empty b.villaNumber}"><c:out value="${b.villaNumber}"/></c:when><c:otherwise>Not assigned</c:otherwise></c:choose></strong>
                                    <small><c:out value="${b.categoryName}"/></small></td>
                                <td><span class="rc-chip is-${b.statusTone}"><c:out value="${b.statusLabel}"/></span></td>
                                <td><span class="rc-chip is-${b.paymentTone}"><c:out value="${b.paymentLabel}"/></span></td>
                                <td><fmt:formatNumber value="${b.totalCost}" pattern="#,##0"/> VNĐ</td>
                                <td><a class="rc-btn rc-btn-small" href="${selectionUrl}${selectionSep}id=${b.bookingId}" aria-current="${b.bookingId == selectedId ? 'true' : 'false'}">Review</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                    </div>
                    <div class="rc-pager">
                        <span>Showing <strong><c:out value="${result.firstIndex}"/></strong>&ndash;<strong><c:out value="${result.lastIndex}"/></strong> of <strong><c:out value="${result.total}"/></strong> booking(s)</span>
                        <span class="rc-pager-nav">
                            <c:choose>
                                <c:when test="${result.hasPrevious}"><a class="rc-btn rc-btn-small" href="${statusUrl}${psep}page=${result.page - 1}">&lsaquo; Previous</a></c:when>
                                <c:otherwise><span class="rc-btn rc-btn-small is-disabled">&lsaquo; Previous</span></c:otherwise>
                            </c:choose>
                            <span>Page <c:out value="${result.page}"/> / <c:out value="${result.pageCount}"/></span>
                            <c:choose>
                                <c:when test="${result.hasNext}"><a class="rc-btn rc-btn-small" href="${statusUrl}${psep}page=${result.page + 1}">Next &rsaquo;</a></c:when>
                                <c:otherwise><span class="rc-btn rc-btn-small is-disabled">Next &rsaquo;</span></c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <c:choose>
            <c:when test="${empty booking}">
                <section class="rc-card rc-booking-detail" aria-labelledby="detailTitle">
                    <h2 id="detailTitle">Booking details</h2>
                    <p class="rc-empty">Select a booking to see its details.</p>
                </section>
            </c:when>
            <c:otherwise>
                <c:set var="row" value="${booking.row}"/>
                <c:set var="detail" value="${booking.arrival}"/>
                <c:set var="declared" value="${fn:length(detail.declarations)}"/>
                <section class="rc-card rc-booking-detail" aria-labelledby="detailTitle">
                    <div class="rc-card-head rc-booking-detail-head">
                        <div>
                            <p class="rc-eyebrow">Selected reservation</p>
                            <h2 id="detailTitle"><c:out value="${row.bookingCode}"/></h2>
                            <p class="rc-muted">Made <c:out value="${row.createdLabel}"/> &middot; <c:out value="${row.packageName}"/></p>
                        </div>
                        <span class="rc-chip is-${row.statusTone}"><c:out value="${row.statusLabel}"/></span>
                    </div>
                    <c:if test="${row.noShowConfirmable}">
                        <c:set var="noShowId" value="${row.bookingId}"/><c:set var="noShowFrom" value="bookings"/><c:set var="noShowSmall" value="${false}"/><c:set var="noShowDark" value="${false}"/>
                        <%@ include file="fragments/rc-noshow-form.jspf" %>
                    </c:if>
                    <c:if test="${booking.actionable}">
                        <a class="rc-btn rc-btn-dark rc-booking-checkin" href="${pageContext.request.contextPath}/reception/arrivals?date=${row.checkIn}&amp;open=${row.bookingId}#checkin">
                            <c:choose><c:when test="${row.status == 'Checked-In'}">View stay</c:when><c:otherwise>Open check-in</c:otherwise></c:choose>
                        </a>
                    </c:if>

                    <div class="rc-booking-detail-section">
                        <h3>Customer</h3>
                        <div class="rc-profile">
                            <span class="rc-avatar rc-avatar-lg" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(row.bookerName, 0, 1))}"/></span>
                            <div><strong><c:out value="${row.bookerName}"/></strong><small>Booked by</small></div>
                        </div>
                        <dl class="rc-dl rc-dl-2">
                            <div><dt>E-mail</dt><dd><c:out value="${row.bookerEmail}"/></dd></div>
                            <div><dt>Mobile</dt><dd><c:out value="${empty detail.bookerPhone ? '—' : detail.bookerPhone}"/></dd></div>
                            <div><dt>Country</dt><dd><c:out value="${empty detail.bookerCountry ? '—' : detail.bookerCountry}"/></dd></div>
                            <div><dt>Residence declarations</dt><dd><c:out value="${declared}"/> / <c:out value="${row.guestCount}"/> guests</dd></div>
                        </dl>
                        <h3 class="rc-subhead">Staying guests</h3>
                        <div class="rc-table-wrap">
                            <table class="rc-table">
                                <thead><tr><th>#</th><th>Guest</th><th>Residence declaration</th></tr></thead>
                                <tbody>
                                <c:forEach var="slot" items="${detail.guestSlots}">
                                    <tr>
                                        <td><c:out value="${slot.number}"/></td>
                                        <td><strong><c:choose>
                                            <c:when test="${slot.declared}"><c:out value="${slot.declaration.guestName}"/></c:when>
                                            <c:when test="${not empty slot.expectedName}"><c:out value="${slot.expectedName}"/></c:when>
                                            <c:otherwise>Guest <c:out value="${slot.number}"/></c:otherwise>
                                        </c:choose></strong><c:if test="${slot.child}"><small>Child</small></c:if></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${slot.declared}">
                                                    <span class="rc-chip is-ok">Declared</span>
                                                    <small><c:out value="${slot.declaration.idType}"/> &middot; <c:out value="${slot.declaration.idNumberMasked}"/> &middot; <c:out value="${slot.declaration.nationality}"/></small>
                                                </c:when>
                                                <c:otherwise><span class="rc-chip is-warn">Pending</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="rc-booking-detail-section">
                        <h3>Stay</h3>
                        <c:if test="${not empty booking.villaImagePath}">
                            <img class="rc-villa-photo" src="${pageContext.request.contextPath}/${booking.villaImagePath}" alt="<c:out value='${row.categoryName}'/>">
                        </c:if>
                        <p class="rc-booking-villa"><strong><c:out value="${row.categoryName}"/></strong>
                            <span><c:choose><c:when test="${not empty row.villaNumber}">Villa <c:out value="${row.villaNumber}"/></c:when><c:otherwise>Villa assigned at check-in</c:otherwise></c:choose></span>
                        </p>
                        <ul class="rc-tags">
                            <c:if test="${booking.areaSqm > 0}"><li><c:out value="${booking.areaSqm}"/> m&sup2;</li></c:if>
                            <c:if test="${not empty booking.bedConfiguration}"><li><c:out value="${booking.bedConfiguration}"/></li></c:if>
                            <c:if test="${booking.bedroomCount > 0}"><li><c:out value="${booking.bedroomCount}"/> bedroom<c:if test="${booking.bedroomCount != 1}">s</c:if></li></c:if>
                            <c:if test="${booking.bathroomCount > 0}"><li><c:out value="${booking.bathroomCount}"/> bathroom<c:if test="${booking.bathroomCount != 1}">s</c:if></li></c:if>
                            <li>Up to <c:out value="${booking.maxOccupancy}"/> guests</li>
                        </ul>
                        <dl class="rc-dl rc-dl-2">
                            <div><dt>Check in</dt><dd><c:out value="${row.checkInFull}"/></dd></div>
                            <div><dt>Check out</dt><dd><c:out value="${row.checkOutFull}"/></dd></div>
                            <div><dt>Duration</dt><dd><c:out value="${row.nights}"/> night<c:if test="${row.nights != 1}">s</c:if></dd></div>
                            <div><dt>Guests</dt><dd><c:out value="${row.guestCount}"/></dd></div>
                            <div><dt>Package</dt><dd><c:out value="${row.packageName}"/></dd></div>
                        </dl>
                    </div>

                    <div class="rc-booking-detail-section">
                        <div class="rc-card-head">
                            <h3>Payment history</h3>
                            <span class="rc-chip is-${row.paymentTone}"><c:out value="${row.paymentLabel}"/></span>
                        </div>
                        <dl class="rc-dl rc-dl-money">
                            <div><dt>Stay total</dt><dd><fmt:formatNumber value="${row.totalCost}" pattern="#,##0"/> VNĐ</dd></div>
                            <div><dt>Paid</dt><dd><fmt:formatNumber value="${row.paidAmount}" pattern="#,##0"/> VNĐ</dd></div>
                            <div class="is-total"><dt>Still to collect</dt><dd><fmt:formatNumber value="${row.balanceDue}" pattern="#,##0"/> VNĐ</dd></div>
                        </dl>
                        <c:choose>
                            <c:when test="${empty detail.payments}"><p class="rc-muted">No payment has been received yet.</p></c:when>
                            <c:otherwise>
                                <ul class="rc-paylist">
                                    <c:forEach var="payment" items="${detail.payments}">
                                        <li><strong><c:out value="${payment.paidLabel}"/> &middot; <fmt:formatNumber value="${payment.amount}" pattern="#,##0"/> VNĐ</strong>
                                            <small><c:out value="${payment.option}"/> payment &middot; <c:out value="${payment.method}"/><c:if test="${not empty payment.reference}"> &middot; <c:out value="${payment.reference}"/></c:if></small></li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                        <c:if test="${row.status == 'Cancelled'}"><p class="rc-note">This booking was cancelled. Deposits are not refunded.</p></c:if>
                        <c:if test="${row.status == 'No-Show'}"><p class="rc-note">The guest did not arrive and a receptionist confirmed the no-show. The villa was released and the deposit is kept (not refunded).</p></c:if>
                    </div>

                    <div class="rc-booking-detail-section">
                        <div class="rc-card-head">
                            <h3>Booking history</h3>
                            <span class="rc-muted"><c:out value="${fn:length(booking.history)}"/> other booking(s)</span>
                        </div>
                        <c:choose>
                            <c:when test="${empty booking.history}"><p class="rc-empty">This is the booker's only booking.</p></c:when>
                            <c:otherwise>
                                <ul class="rc-paylist rc-booking-history">
                                    <c:forEach var="history" items="${booking.history}">
                                        <li>
                                            <a href="${pageContext.request.contextPath}/reception/bookings?id=${history.bookingId}">
                                                <strong><c:out value="${history.bookingCode}"/> &middot; <fmt:formatNumber value="${history.totalCost}" pattern="#,##0"/> VNĐ</strong>
                                                <small><c:out value="${history.createdLabel}"/> &middot; <c:out value="${history.checkInLabel}"/> &rarr; <c:out value="${history.checkOutLabel}"/></small>
                                                <span><c:choose><c:when test="${not empty history.villaNumber}">Villa <c:out value="${history.villaNumber}"/></c:when><c:otherwise><c:out value="${history.categoryName}"/></c:otherwise></c:choose>
                                                    &middot; <c:out value="${history.guestCount}"/> guest(s)
                                                    <span class="rc-chip is-${history.statusTone}"><c:out value="${history.statusLabel}"/></span></span>
                                            </a>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <p class="rc-booking-privacy">Residence document values are not displayed here. Reception does not display health or treatment data.</p>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
<%@ include file="fragments/rc-bottom.jspf" %>
</body>
</html>
