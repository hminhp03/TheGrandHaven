<%-- Screen Flow: Spa Booking Confirmation (UC11 bước 7). Module 3. Dữ liệu: booked (SpaSessionResponse), rescheduled, deadlineLabel. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<c:set var="navActive" value="booking"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['confirm.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa">
<%@ include file="/views/spa/includes/header.jspf" %>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <section class="gh-confirm" aria-labelledby="page-title">
      <c:choose>
        <c:when test="${booked.scheduled}">
          <div class="gh-confirm__icon" aria-hidden="true">
            <svg class="gh-confirm__check" viewBox="0 0 52 52" width="64" height="64" focusable="false" fill="none"
                 stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <circle class="gh-confirm__ring" cx="26" cy="26" r="24"/>
              <path class="gh-confirm__tick" d="M15 27l7 7 15-16"/>
            </svg>
          </div>
          <ol class="gh-steps" aria-label="${L['steps.aria']}" style="justify-content:center">
            <li class="is-done"><b>&#10003;</b> ${L['steps.treatment']}</li>
            <li class="is-done"><b>&#10003;</b> ${L['steps.time']}</li>
            <li class="is-current"><b>3</b> ${L['steps.confirm']}</li>
          </ol>
          <h1 class="gh-h1" id="page-title" style="margin-top:14px">${rescheduled ? L['confirm.headingRescheduled'] : L['confirm.headingBooked']}</h1>
          <p class="gh-lead gh-muted" style="margin:0 auto">${L['confirm.lead']}</p>
        </c:when>
        <c:otherwise>
          <h1 class="gh-h1" id="page-title">${L.f('confirm.sessionHeading', booked.sessionId)}</h1>
          <p class="gh-lead gh-muted" style="margin:0 auto">${L['confirm.currentStatus']} <c:out value="${booked.statusLabel}"/></p>
        </c:otherwise>
      </c:choose>

      <article class="gh-ticket" aria-label="${L['confirm.ticketAria']}">
        <div class="gh-ticket__head">
          <div>
            <p class="gh-panel__title gh-ticket__code" style="margin:0">${L.f('confirm.code', booked.sessionId)}</p>
            <h2 class="gh-h3"><spa:label prefix="svc" value="${booked.serviceName}"/></h2>
          </div>
          <span class="gh-badge gh-badge--${booked.statusKey}"><c:out value="${booked.statusLabel}"/></span>
        </div>
        <dl class="gh-ticket__body">
          <div><dt>${L['common.date']}</dt><dd><c:out value="${booked.dateLabel}"/></dd></div>
          <div><dt>${L['common.time']}</dt><dd><c:out value="${booked.rangeLabel}"/> (<c:out value="${booked.durationLabel}"/>)</dd></div>
          <c:if test="${not empty booked.recipientName}">
            <div><dt>${L['members.current']}</dt><dd><c:out value="${booked.recipientName}"/></dd></div>
          </c:if>
          <%-- Q25: người đặt lịch --%>
          <div><dt>${L['bookedBy.label']}</dt><dd><c:out value="${booked.bookedBy.label}"/></dd></div>
          <div><dt>${L['common.therapist']}</dt><dd><c:out value="${booked.therapistName}"/></dd></div>
          <div><dt>${L['common.room']}</dt><dd><c:out value="${booked.roomName}"/></dd></div>
          <div><dt>${L['common.sessionType']}</dt><dd>${booked.extra ? L['common.paid'] : L['slots.includedRoom']}</dd></div>
          <c:if test="${booked.extra}">
            <div><dt>${L['confirm.cost']}</dt><dd><c:out value="${booked.chargeLabel}"/> · <c:out value="${booked.paymentModeLabel}"/></dd></div>
          </c:if>
        </dl>
      </article>

      <c:if test="${booked.scheduled}">
        <div class="gh-alert" role="note" style="text-align:left"><span class="gh-alert__icon" aria-hidden="true">i</span>
          <p>
            <c:choose>
              <c:when test="${booked.cancellable}">${L.f('confirm.changeUntil', deadlineLabel)}</c:when>
              <c:otherwise>${L['confirm.locked']}</c:otherwise>
            </c:choose>
            <c:if test="${booked.extra && booked.paymentMode == 'PAY_AT_USE'}"> ${L['confirm.payAtDesk']}</c:if>
          </p>
        </div>
      </c:if>

      <div class="gh-actions">
        <a class="gh-btn" href="${ctx}/itinerary?stay=${stayId}">${L['confirm.viewMine']}</a>
        <a class="gh-btn gh-btn--outline" href="${ctx}/spa/schedule?stay=${stayId}">${L['confirm.bookMore']}</a>
      </div>
    </section>
  </div>
</main>

<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
