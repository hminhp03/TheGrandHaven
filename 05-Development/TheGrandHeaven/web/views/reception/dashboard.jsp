<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC08/UC09: tổng quan lượt đến/đi, công suất villa, khoản phải thu và cảnh báo việc cần xử lý. --%>
<!DOCTYPE html>
<html lang="${empty sessionScope.lang ? 'en' : sessionScope.lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reception dashboard - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body class="reception-experience rc-dashboard-page" data-screen="29">
<c:set var="rcActive" value="dashboard"/>
<%@ include file="fragments/rc-top.jspf" %>
    <c:set var="cal" value="${calendar}"/>
    <c:url var="calBase" value="/reception/dashboard"><c:param name="view" value="${cal.view}"/></c:url>

    <div class="rc-head">
        <div>
            <p class="rc-eyebrow">Front desk overview</p>
            <h1>Reception dashboard</h1>
            <p class="rc-lede"><span data-today></span> &middot; Daily arrivals, departures and villa operations</p>
        </div>
        <div class="rc-head-tools">
            <a class="rc-btn rc-btn-dark" href="${pageContext.request.contextPath}/reception/arrivals?walkin=1">+ Create booking</a>
            <a class="rc-btn" href="${pageContext.request.contextPath}/reception/dashboard">Refresh</a>
        </div>
    </div>

    <c:if test="${not empty flashMessage}">
        <p class="rc-flash ${flashKind == 'ok' ? '' : 'is-error'}" role="status"><c:out value="${flashMessage}"/></p>
    </c:if>

    <section class="rc-card rc-dashboard-overview-panel" aria-labelledby="overviewTitle">
        <div class="rc-card-head"><h2 class="rc-title-bar" id="overviewTitle">Overview</h2></div>
        <div class="rc-stats rc-dashboard-overview">
            <a class="rc-stat" href="${pageContext.request.contextPath}/reception/arrivals">
                <span class="rc-stat-label">Arrivals today</span>
                <strong><c:out value="${dashboard.arrivalCount}"/></strong>
                <small><c:out value="${dashboard.waitingArrivals}"/> waiting to check in</small>
            </a>
            <a class="rc-stat" href="${pageContext.request.contextPath}/reception/dashboard?tab=departures">
                <span class="rc-stat-label">Departures today</span>
                <strong><c:out value="${dashboard.departureCount}"/></strong>
                <small>bookings due to check out</small>
            </a>
            <a class="rc-stat" href="${pageContext.request.contextPath}/reception/dashboard?tab=staying">
                <span class="rc-stat-label">Guests in house</span>
                <strong><c:out value="${dashboard.inHouseGuests}"/></strong>
                <small>currently staying at the resort</small>
            </a>
            <a class="rc-stat" href="${pageContext.request.contextPath}/reception/villas">
                <span class="rc-stat-label">Villas ready</span>
                <strong><c:out value="${dashboard.freeVillas}"/></strong>
                <small>clean and available for arrival</small>
            </a>
            <a class="rc-stat" href="${pageContext.request.contextPath}/reception/villas">
                <span class="rc-stat-label">Villas occupied</span>
                <strong><c:out value="${dashboard.occupiedVillas}"/></strong>
                <small>of <c:out value="${dashboard.totalVillas}"/> active villas</small>
            </a>
        </div>
    </section>

    <div class="rc-columns rc-dashboard-insights">
        <section class="rc-card rc-dashboard-room-card" aria-labelledby="roomStatusTitle">
            <div class="rc-card-head">
                <div>
                    <h2 class="rc-title-bar" id="roomStatusTitle">Villa status</h2>
                    <p class="rc-muted">Current operational snapshot</p>
                </div>
                <a class="rc-btn rc-btn-small" href="${pageContext.request.contextPath}/reception/villas">Villa board</a>
            </div>
            <div class="rc-occupancy-summary">
                <span>Occupied / departing</span>
                <strong><c:out value="${dashboard.occupiedVillas}"/> <small>/ <c:out value="${dashboard.totalVillas}"/></small></strong>
            </div>
            <div class="rc-occupancy-track" role="meter" aria-label="Current villa occupancy"
                 aria-valuemin="0" aria-valuemax="100" aria-valuenow="${dashboard.occupancyPercent}">
                <i style="width:${dashboard.occupancyPercent}%"></i>
            </div>
            <p class="rc-occupancy-caption"><c:out value="${dashboard.occupancyPercent}"/>% current occupancy</p>
            <ul class="rc-room-status-list">
                <li class="rc-room-status-item">
                    <span class="rc-room-status-name"><i class="is-occupied"></i>Occupied / departing</span>
                    <strong><c:out value="${dashboard.occupiedVillas}"/></strong>
                </li>
                <li class="rc-room-status-item">
                    <span class="rc-room-status-name"><i class="is-ready"></i>Ready for arrival</span>
                    <strong><c:out value="${dashboard.freeVillas}"/></strong>
                </li>
                <li class="rc-room-status-item">
                    <span class="rc-room-status-name"><i class="is-dirty"></i>Needs cleaning</span>
                    <strong><c:out value="${dashboard.dirtyVillas}"/></strong>
                </li>
                <li class="rc-room-status-item">
                    <span class="rc-room-status-name"><i class="is-unavailable"></i>Out of order / service</span>
                    <strong><c:out value="${dashboard.outOfServiceVillas}"/></strong>
                </li>
            </ul>
        </section>

        <section class="rc-card" aria-labelledby="outlookTitle">
            <div class="rc-card-head">
                <div>
                    <h2 class="rc-title-bar" id="outlookTitle">Occupancy statistics</h2>
                    <p class="rc-muted">Villa occupancy over the next 7 nights</p>
                </div>
            </div>
            <div class="rc-chart" role="img" aria-label="Occupancy of the next seven nights">
                <c:forEach var="d" items="${dashboard.outlook}">
                    <div class="rc-chart-col">
                        <span class="rc-chart-value"><c:out value="${d.percent}"/>%</span>
                        <span class="rc-chart-bar"><i style="height:${d.percent < 4 ? 4 : d.percent}%"></i></span>
                        <span class="rc-chart-label"><c:out value="${d.weekday}"/><br><small><c:out value="${d.day}"/></small></span>
                    </div>
                </c:forEach>
            </div>
        </section>
    </div>

    <div class="rc-columns rc-columns-calendar rc-dashboard-calendar${cal.week ? ' is-week' : ''}">
        <section class="rc-card rc-panel" aria-labelledby="calTitle">
            <div class="rc-card-head">
                <h2 class="rc-title-bar" id="calTitle">Check-in &amp; check-out calendar</h2>
                <div class="rc-cal-tools">
                    <div class="rc-toggle" role="group" aria-label="Calendar view">
                        <a class="${cal.week ? '' : 'is-active'}" href="${pageContext.request.contextPath}/reception/dashboard?view=month&amp;date=${cal.selectedDay}&amp;day=${cal.selectedDay}&amp;tab=${tab}">Month</a>
                        <a class="${cal.week ? 'is-active' : ''}" href="${pageContext.request.contextPath}/reception/dashboard?view=week&amp;date=${cal.selectedDay}&amp;day=${cal.selectedDay}&amp;tab=${tab}">Week</a>
                    </div>
                </div>
            </div>
            <div class="rc-cal-nav">
                <a class="rc-btn rc-btn-small" href="${calBase}&amp;date=${cal.previous}&amp;tab=${tab}" aria-label="Previous">&lsaquo;</a>
                <strong><c:out value="${cal.title}"/></strong>
                <a class="rc-btn rc-btn-small" href="${calBase}&amp;date=${cal.next}&amp;tab=${tab}" aria-label="Next">&rsaquo;</a>
                <a class="rc-link" href="${pageContext.request.contextPath}/reception/dashboard?view=${cal.view}&amp;tab=${tab}">Today</a>
                <span class="rc-legend rc-legend-inline" aria-hidden="true">
                    <span style="--swatch:#3d6b34">Check-in</span>
                    <span style="--swatch:#c0692b">Check-out</span>
                    <span style="--swatch:#cfd7c5">Occupancy</span>
                </span>
            </div>

            <c:choose>
                <c:when test="${not cal.week}">
                    <div class="rc-cal">
                        <c:forEach var="wd" items="${['Mon','Tue','Wed','Thu','Fri','Sat','Sun']}"><div class="rc-cal-wd"><c:out value="${wd}"/></div></c:forEach>
                        <c:forEach var="week" items="${cal.weeks}">
                            <c:forEach var="d" items="${week}">
                                <a class="rc-cal-day${d.inMonth ? '' : ' is-out'}${d.today ? ' is-today' : ''}${d.selected ? ' is-selected' : ''}"
                                   href="${calBase}&amp;date=${cal.anchor}&amp;day=${d.date}&amp;tab=${tab}"
                                   aria-label="${d.date}: ${d.arrivals} check-ins, ${d.departures} check-outs">
                                    <span class="rc-cal-num"><c:out value="${d.day}"/></span>
                                    <span class="rc-cal-marks">
                                        <c:if test="${d.arrivals > 0}"><span class="rc-mark is-in"><c:out value="${d.arrivals}"/> in</span></c:if>
                                        <c:if test="${d.departures > 0}"><span class="rc-mark is-out"><c:out value="${d.departures}"/> out</span></c:if>
                                    </span>
                                    <span class="rc-cal-occ" aria-hidden="true"><i style="width:${d.percent}%"></i></span>
                                </a>
                            </c:forEach>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="rc-week">
                        <c:forEach var="d" items="${cal.weeks[0]}">
                            <div class="rc-week-col${d.today ? ' is-today' : ''}${d.selected ? ' is-selected' : ''}">
                                <a class="rc-week-head" href="${calBase}&amp;date=${cal.anchor}&amp;day=${d.date}&amp;tab=${tab}">
                                    <c:out value="${d.day < 10 ? '0' : ''}${d.day}"/> <c:out value="${fn:toUpperCase(d.weekday)}"/>
                                    <small><c:out value="${d.percent}"/>% full</small>
                                </a>
                                <c:forEach var="e" items="${d.events}">
                                    <a class="rc-event ${e.arrival ? 'is-in' : 'is-out'}" href="${pageContext.request.contextPath}/reception/arrivals?open=${e.bookingId}">
                                        <strong><c:out value="${e.arrival ? 'Check-in' : 'Check-out'}"/></strong>
                                        <span><c:out value="${e.guestName}"/></span>
                                        <small><c:out value="${e.categoryName}"/><c:if test="${not empty e.villaNumber}"> &middot; <c:out value="${e.villaNumber}"/></c:if></small>
                                    </a>
                                </c:forEach>
                                <c:if test="${empty d.events}"><span class="rc-week-empty">No movement</span></c:if>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

    </div>

<%@ include file="fragments/rc-bottom.jspf" %>
</body>
</html>
