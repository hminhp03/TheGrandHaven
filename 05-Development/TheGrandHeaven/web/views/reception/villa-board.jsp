<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- UC09: board hiển thị villa vật lý (bảng villa) cùng villa_category và trạng thái front desk/housekeeping.
     Các lựa chọn trạng thái được Service kiểm tra theo policy, tình trạng booking đang ở và phiếu bảo trì.
     Việc gán phòng khi check-in đi qua UC08; board không tự gán villa cho booking. --%>
<!DOCTYPE html>
<html lang="${empty sessionScope.lang ? 'en' : sessionScope.lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Villa status - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body class="reception-experience" data-screen="33">
<c:set var="rcActive" value="villas"/>
<c:set var="rcCrumb" value="Villa status"/>
<%@ include file="fragments/rc-top.jspf" %>
    <p class="rc-eyebrow">Reception operations</p>
    <h1>Villa Status Board</h1>
    <p class="rc-lede">Monitor and update the physical villas. Front-desk and housekeeping statuses are kept as two separate axes.</p>

    <section class="rc-card" aria-labelledby="nightAuditTitle">
        <div class="rc-card-head">
            <div>
                <h2 id="nightAuditTitle">Housekeeping handoff</h2>
                <p class="rc-muted">Run Night Audit after the guest has stayed overnight. Occupied, clean villas become Dirty and eligible tasks appear in the Housekeeping dashboard. It can run once per business date.</p>
            </div>
            <form class="rc-night-audit" action="${pageContext.request.contextPath}/reception/night-audit" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <c:if test="${param.embed eq 'admin'}">
                    <input type="hidden" name="embed" value="admin" />
                </c:if>
                <button class="rc-btn rc-btn-dark" type="submit">Run Night Audit</button>
            </form>
        </div>
    </section>

    <c:if test="${not empty flashMessage}">
        <p class="rc-flash ${flashKind == 'ok' ? '' : 'is-error'}" role="status"><c:out value="${flashMessage}"/></p>
    </c:if>

    <c:set var="selectedId" value="${empty selectedVilla ? 0 : selectedVilla.tile.villaId}"/>
    <div class="rc-kpis is-compact">
        <c:forEach var="entry" items="${board.countsByFrontDesk}">
            <c:url var="statusFilterUrl" value="/reception/villas">
                <c:param name="fd" value="${entry.key}"/>
                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                <c:if test="${not empty filter.housekeepingStatus}"><c:param name="hk" value="${filter.housekeepingStatus}"/></c:if>
            </c:url>
            <a class="rc-kpi" href="${statusFilterUrl}">
                <strong><c:out value="${entry.value}"/> <c:out value="${entry.key}"/></strong>
                <span><c:choose>
                    <c:when test="${entry.key == 'Vacant'}">Ready for assignment</c:when>
                    <c:when test="${entry.key == 'Occupied'}">Stayover</c:when>
                    <c:when test="${entry.key == 'Departure'}">Priority clean</c:when>
                    <c:when test="${entry.key == 'Out of Order' or entry.key == 'Out of Service'}">Not assignable</c:when>
                    <c:otherwise>Clean and ready</c:otherwise></c:choose></span>
            </a>
        </c:forEach>
    </div>

    <section class="rc-card" aria-labelledby="mapTitle">
        <div class="rc-card-head"><h2 id="mapTitle">Villa map</h2></div>
        <div class="rc-legend" aria-hidden="true">
            <span style="--swatch:#cfe5c9">Vacant</span>
            <span style="--swatch:#cfdcf0">Expected arrival</span>
            <span style="--swatch:#f0d9a8">Occupied</span>
            <span style="--swatch:#f4c7b8">Departure</span>
            <span style="--swatch:#cfc9c4">Out of order / service</span>
        </div>
        <div class="rc-map">
            <c:forEach var="tile" items="${board.tiles}">
                <c:url var="tileUrl" value="/reception/villas">
                    <c:param name="villa" value="${tile.villaId}"/>
                    <c:if test="${not empty filter.keyword}"><c:param name="q" value="${filter.keyword}"/></c:if>
                    <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                    <c:if test="${not empty filter.frontDeskStatus}"><c:param name="fd" value="${filter.frontDeskStatus}"/></c:if>
                    <c:if test="${not empty filter.housekeepingStatus}"><c:param name="hk" value="${filter.housekeepingStatus}"/></c:if>
                </c:url>
                <a class="rc-map-cell rc-fd-${fn:replace(fn:toLowerCase(tile.frontDeskStatus), ' ', '-')}${tile.villaId == selectedId ? ' is-selected' : ''}"
                   href="${tileUrl}#villaDetail" title="${fn:escapeXml(tile.categoryName)} - ${fn:escapeXml(tile.frontDeskStatus)} / ${fn:escapeXml(tile.housekeepingStatus)}">
                    <strong><c:out value="${tile.villaNumber}"/></strong>
                    <small><c:out value="${tile.housekeepingStatus}"/></small>
                </a>
            </c:forEach>
        </div>
    </section>

    <c:if test="${not empty selectedVilla}">
    <c:set var="tile" value="${selectedVilla.tile}"/>
    <section class="rc-card" id="villaDetail" aria-labelledby="detailTitle">
        <div class="rc-card-head">
            <h2 id="detailTitle">Selected villa &middot; <c:out value="${tile.villaNumber}"/></h2>
            <span>
                <span class="rc-chip"><c:out value="${tile.frontDeskStatus}"/></span>
                <span class="rc-chip ${tile.housekeepingStatus == 'Clean' ? 'is-ok' : 'is-warn'}"><c:out value="${tile.housekeepingStatus}"/></span>
                <span class="rc-chip ${tile.assignableToday ? 'is-ok' : 'is-urgent'}"><c:out value="${tile.eligibility}"/></span>
            </span>
        </div>
        <p class="rc-muted"><c:out value="${tile.categoryName}"/><c:if test="${not empty selectedVilla.notes}"> &middot; <c:out value="${selectedVilla.notes}"/></c:if>
            <c:if test="${not empty tile.issue}"> &middot; Issue: <c:out value="${tile.issue}"/></c:if></p>

        <div class="rc-detail">
            <section>
                <h3>Current guest</h3>
                <c:choose>
                    <c:when test="${not empty selectedVilla.currentStay}">
                        <p><strong><c:out value="${selectedVilla.currentStay.guestName}"/></strong><br>
                            <span class="rc-muted"><c:out value="${selectedVilla.currentStay.bookingCode}"/> &middot;
                                <c:out value="${selectedVilla.currentStay.checkIn}"/> &rarr; <c:out value="${selectedVilla.currentStay.checkOut}"/></span></p>
                        <p class="rc-muted">The villa becomes vacant when the guest checks out.</p>
                    </c:when>
                    <c:otherwise><p class="rc-muted">Nobody is checked in to this villa.</p></c:otherwise>
                </c:choose>
            </section>

            <section>
                <h3>Update status</h3>
                <form class="rc-form" action="${pageContext.request.contextPath}/reception/villas/update" method="post">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <input type="hidden" name="villaId" value="${tile.villaId}">
                    <input type="hidden" name="villa" value="${tile.villaId}">
                    <input type="hidden" name="currentHousekeeping" value="<c:out value='${tile.housekeepingStatus}'/>">
                    <c:if test="${not empty filter.keyword}"><input type="hidden" name="q" value="<c:out value='${filter.keyword}'/>"></c:if>
                    <c:if test="${not empty filter.categoryId}"><input type="hidden" name="categoryId" value="<c:out value='${filter.categoryId}'/>"></c:if>
                    <c:if test="${not empty filter.frontDeskStatus}"><input type="hidden" name="fd" value="<c:out value='${filter.frontDeskStatus}'/>"></c:if>
                    <c:if test="${not empty filter.housekeepingStatus}"><input type="hidden" name="hk" value="<c:out value='${filter.housekeepingStatus}'/>"></c:if>
                    <label>Housekeeping
                        <select name="housekeeping">
                            <option value="Clean" ${tile.housekeepingStatus == 'Clean' ? 'selected' : ''}>Clean</option>
                            <option value="Dirty" ${tile.housekeepingStatus == 'Dirty' ? 'selected' : ''}>Dirty</option>
                        </select>
                    </label>
                    <label>Front desk
                        <select name="frontDesk">
                            <option value=""><c:out value="${tile.frontDeskStatus}"/> (no change)</option>
                            <c:forEach var="target" items="${tile.allowedTargets}">
                                <c:if test="${fn:startsWith(target, 'FRONT_DESK:')}">
                                    <c:set var="targetName" value="${fn:substringAfter(target, 'FRONT_DESK:')}"/>
                                    <option value="<c:out value='${targetName}'/>"><c:out value="${targetName}"/></option>
                                </c:if>
                            </c:forEach>
                        </select>
                    </label>
                    <c:if test="${not empty tile.occupantName}">
                        <p class="rc-muted rc-wide">Guest <c:out value="${tile.occupantName}"/> is still checked in: the villa is released at check-out. While a guest is inside, only Occupied and Departure can be switched.</p>
                    </c:if>
                    <c:if test="${empty tile.occupantName and (tile.frontDeskStatus == 'Out of Order' or tile.frontDeskStatus == 'Out of Service') and fn:length(tile.allowedTargets) < 2}">
                        <p class="rc-muted rc-wide">This villa still has an unresolved maintenance report; it stays out of the inventory until the report is resolved.</p>
                    </c:if>
                    <div class="rc-form-actions">
                        <button class="rc-btn rc-btn-dark" type="submit">Save status update</button>
                        <a class="rc-btn" href="${pageContext.request.contextPath}/reception/villas">Discard</a>
                    </div>
                </form>
            </section>
        </div>

        <h3>Booking history</h3>
        <c:choose>
            <c:when test="${empty selectedVilla.history}"><p class="rc-muted">This villa has not hosted a guest yet.</p></c:when>
            <c:otherwise>
                <div class="rc-table-wrap">
                <table class="rc-table">
                    <thead><tr><th>Booking</th><th>Guest</th><th>Stay</th><th>Checked in</th><th>Checked out</th><th>Status</th></tr></thead>
                    <tbody>
                    <c:forEach var="h" items="${selectedVilla.history}">
                        <tr>
                            <td><c:out value="${h.bookingCode}"/></td>
                            <td><c:out value="${h.guestName}"/></td>
                            <td><c:out value="${h.checkIn}"/> &rarr; <c:out value="${h.checkOut}"/></td>
                            <td><c:out value="${empty h.checkedInAt ? '-' : fn:replace(h.checkedInAt, 'T', ' ')}"/></td>
                            <td><c:out value="${empty h.checkedOutAt ? '-' : fn:replace(h.checkedOutAt, 'T', ' ')}"/></td>
                            <td><span class="rc-chip ${h.status == 'Checked-In' ? 'is-info' : 'is-done'}"><c:out value="${h.status}"/></span></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    </c:if>
    <form class="rc-filters" action="${pageContext.request.contextPath}/reception/villas" method="get" aria-label="Find a villa">
        <label class="rc-grow">Search villa, guest, or status
            <input type="search" name="q" maxlength="50" value="<c:out value='${filter.keyword}'/>" placeholder="Number, guest or status">
        </label>
        <label>Category
            <select name="categoryId">
                <option value="">All categories</option>
                <c:forEach var="cat" items="${categoryOptions}">
                    <option value="${cat.villaCategoryId}" ${filter.categoryId == cat.villaCategoryId ? 'selected' : ''}><c:out value="${cat.categoryName}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Front desk
            <select name="fd">
                <option value="">All statuses</option>
                <c:forEach var="st" items="${['Vacant','Expected Arrival','Occupied','Departure','Out of Service','Out of Order']}">
                    <option value="<c:out value='${st}'/>" ${filter.frontDeskStatus == st ? 'selected' : ''}><c:out value="${st}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Housekeeping
            <select name="hk">
                <option value="">All</option>
                <option value="Clean" ${filter.housekeepingStatus == 'Clean' ? 'selected' : ''}>Clean</option>
                <option value="Dirty" ${filter.housekeepingStatus == 'Dirty' ? 'selected' : ''}>Dirty</option>
            </select>
        </label>
        <button class="rc-btn rc-btn-dark" type="submit">Filter</button>
        <c:if test="${filter.filtered}"><a class="rc-btn" href="${pageContext.request.contextPath}/reception/villas">Clear</a></c:if>
    </form>

    <form action="${pageContext.request.contextPath}/reception/villas/bulk-available" method="post">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${not empty filter.keyword}"><input type="hidden" name="q" value="<c:out value='${filter.keyword}'/>"></c:if>
        <c:if test="${not empty filter.categoryId}"><input type="hidden" name="categoryId" value="<c:out value='${filter.categoryId}'/>"></c:if>
        <c:if test="${not empty filter.frontDeskStatus}"><input type="hidden" name="fd" value="<c:out value='${filter.frontDeskStatus}'/>"></c:if>
        <c:if test="${not empty filter.housekeepingStatus}"><input type="hidden" name="hk" value="<c:out value='${filter.housekeepingStatus}'/>"></c:if>
        <c:if test="${selectedId > 0}"><input type="hidden" name="villa" value="${selectedId}"></c:if>
        <section class="rc-card" aria-labelledby="recordsTitle">
            <div class="rc-card-head">
                <h2 id="recordsTitle">Villa operational records</h2>
                <span class="rc-muted"><c:out value="${fn:length(board.tiles)}"/> villa(s) &middot; independent front-desk and housekeeping statuses</span>
            </div>
            <c:choose>
                <c:when test="${empty board.tiles}"><p class="rc-empty">No villa matches this filter.</p></c:when>
                <c:otherwise>
                    <div class="rc-table-wrap">
                    <table class="rc-table">
                        <thead><tr><th><span class="sr-only">Select</span></th><th>Villa</th><th>Front desk</th><th>Housekeeping</th><th>Issue / reason</th><th>Eligible</th><th>Action</th></tr></thead>
                        <tbody>
                        <c:forEach var="tile" items="${board.tiles}">
                            <c:url var="tileUrl" value="/reception/villas">
                                <c:param name="villa" value="${tile.villaId}"/>
                                <c:if test="${not empty filter.keyword}"><c:param name="q" value="${filter.keyword}"/></c:if>
                                <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${not empty filter.frontDeskStatus}"><c:param name="fd" value="${filter.frontDeskStatus}"/></c:if>
                                <c:if test="${not empty filter.housekeepingStatus}"><c:param name="hk" value="${filter.housekeepingStatus}"/></c:if>
                            </c:url>
                            <tr class="${tile.villaId == selectedId ? 'is-selected' : ''}">
                                <td><input type="checkbox" name="villaId" value="${tile.villaId}" aria-label="Select villa ${fn:escapeXml(tile.villaNumber)}"></td>
                                <td><strong><c:out value="${tile.villaNumber}"/></strong><small><c:out value="${tile.categoryName}"/></small></td>
                                <td><span class="rc-chip <c:choose><c:when test="${tile.frontDeskStatus == 'Out of Order' or tile.frontDeskStatus == 'Out of Service'}">is-urgent</c:when><c:when test="${tile.frontDeskStatus == 'Vacant'}">is-ok</c:when><c:when test="${tile.frontDeskStatus == 'Departure'}">is-warn</c:when><c:otherwise>is-info</c:otherwise></c:choose>"><c:out value="${tile.frontDeskStatus}"/></span>
                                    <c:if test="${not empty tile.occupantName}"><small><c:out value="${tile.occupantName}"/></small></c:if></td>
                                <td><span class="rc-chip ${tile.housekeepingStatus == 'Clean' ? 'is-ok' : 'is-warn'}"><c:out value="${tile.housekeepingStatus}"/></span></td>
                                <td><c:out value="${empty tile.issue ? 'None' : tile.issue}"/></td>
                                <td><c:out value="${tile.eligibility}"/></td>
                                <td>
                                    <a class="rc-btn rc-btn-small" href="${tileUrl}#villaDetail">Review</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                    </div>
                    <div class="rc-bulk">
                        <button class="rc-btn rc-btn-dark" type="submit">Set selected villas to Available</button>
                        <button class="rc-btn" type="submit" formaction="${pageContext.request.contextPath}/reception/villas/bulk-clean">Mark selected clean only</button>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </form>

<%@ include file="fragments/rc-bottom.jspf" %>
</body>
</html>
