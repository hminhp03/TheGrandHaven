<%-- Screen Flow: Therapist Dashboard (UC13 bước 1). Module 3. Khung sidebar: includes/staff-top.jspf + staff-bottom.jspf. Dữ liệu: sessions, day, isToday, prevDate, nextDate, todayIso. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="navActive" value="therapist"/>
<c:set var="adminEmbed" value="${adminEmbed eq true}"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <%@ include file="/views/spa/includes/staff-head.jspf" %>
  <c:if test="${adminEmbed}">
    <style>
      /* Admin already renders its own navigation and topbar around this workspace. */
      .therapist-admin-embed .gh-staff-side,
      .therapist-admin-embed .gh-staff-top,
      .therapist-admin-embed .gh-devbar { display: none !important; }
      .therapist-admin-embed .gh-staff-shell,
      .therapist-admin-embed .gh-staff-main,
      .therapist-admin-embed .gh-staff-body { min-height: 0; width: 100%; max-width: none; }
      .therapist-admin-embed .gh-staff-main { margin: 0; }
      .therapist-admin-embed .gh-staff-body { padding-top: 0; }
    </style>
  </c:if>
  <title>${L['ther.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa gh-staff ${adminEmbed ? 'therapist-admin-embed' : ''}">
<c:set var="staffCrumb" value="${L['ther.title']}"/>
<%@ include file="/views/spa/includes/staff-top.jspf" %>

<section class="gh-hero gh-hero--plain" aria-labelledby="page-title">
  <div class="gh-container gh-hero__inner">
    <div>
      <p class="gh-eyebrow">${L['ther.eyebrow']}</p>
      <h1 class="gh-h1" id="page-title">${isToday ? L['ther.headingToday'] : L['ther.headingDay']}</h1>
      <p class="gh-lead"><c:out value="${day.label}"/></p>
    </div>
    <nav class="gh-daynav" aria-label="${L['slots.dateAria']}">
      <a class="gh-btn gh-btn--outline gh-btn--sm" href="${ctx}/spa/therapist/schedule?date=${prevDate}<c:if test='${adminEmbed}'>&amp;embed=admin</c:if>">&larr; ${L['ther.prev']}</a>
      <c:if test="${!isToday}"><a class="gh-btn gh-btn--sm" href="${ctx}/spa/therapist/schedule?date=${todayIso}<c:if test='${adminEmbed}'>&amp;embed=admin</c:if>">${L['ther.today']}</a></c:if>
      <a class="gh-btn gh-btn--outline gh-btn--sm" href="${ctx}/spa/therapist/schedule?date=${nextDate}<c:if test='${adminEmbed}'>&amp;embed=admin</c:if>">${L['ther.next']} &rarr;</a>
    </nav>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <c:if test="${not empty pageError}">
      <div class="gh-alert gh-alert--error" role="alert"><span class="gh-alert__icon" aria-hidden="true">!</span><p><c:out value="${pageError}"/></p></div>
    </c:if>

    <div class="gh-stats" role="list">
      <div class="gh-stat" role="listitem"><div class="gh-stat__num">${fn:length(sessions)}</div><div class="gh-stat__label">${L['ther.statTotal']}</div></div>
      <div class="gh-stat" role="listitem"><div class="gh-stat__num">${empty scheduledCount ? 0 : scheduledCount}</div><div class="gh-stat__label">${L['ther.statPending']}</div></div>
      <div class="gh-stat" role="listitem"><div class="gh-stat__num">${empty doneCount ? 0 : doneCount}</div><div class="gh-stat__label">${L['ther.statDone']}</div></div>
    </div>

    <section class="gh-section" aria-labelledby="list-title">
      <h2 class="gh-h2" id="list-title" style="margin-bottom:16px">${L['ther.listHeading']}</h2>
      <c:choose>
        <c:when test="${empty sessions}">
          <div class="gh-empty"><p class="gh-muted">${L['ther.empty']}</p></div>
        </c:when>
        <c:otherwise>
          <ol class="gh-timeline">
            <c:forEach items="${sessions}" var="s">
              <li class="gh-tl ${s.scheduled ? '' : 'gh-tl--done'}">
                <span class="gh-tl__time">${s.startLabel}</span>
                <span class="gh-tl__dot" aria-hidden="true"></span>
                <div class="gh-tl__card">
                  <div>
                    <h3><c:out value="${s.guestName}"/> · <spa:label prefix="svc" value="${s.serviceName}"/></h3>
                    <div class="gh-card__meta">
                      <span><c:out value="${s.rangeLabel}"/> (<c:out value="${s.durationLabel}"/>)</span>
                      <span>${L['bookedBy.label']}: <c:out value="${s.bookedBy.label}"/></span>
                      <c:if test="${adminAccess}"><span>${L['ther.therapist']}: <c:out value="${s.therapistName}"/></span></c:if>
                      <span><c:out value="${s.roomName}"/></span>
                      <c:if test="${not empty s.villaNumber}"><span>Villa <c:out value="${s.villaNumber}"/></span></c:if>
                      <%-- Gói A: người đã đóng buổi --%>
                      <c:if test="${s.outcome.known}"><span>${L['outcome.label']}: <c:out value="${s.outcome.label}"/></span></c:if>
                    </div>
                  </div>
                  <div class="gh-session__actions">
                    <span class="gh-badge gh-badge--${s.statusKey}"><c:out value="${s.statusLabel}"/></span>
                    <%-- Gói A: nhắc đóng buổi đã qua giờ kết thúc (chưa đóng thì chặn check-out của phòng) --%>
                    <c:if test="${s.scheduled && s.canStaffClose}"><span class="gh-badge gh-badge--overdue">${L['rec.overdue']}</span></c:if>
                    <c:if test="${s.outcome.corrected}"><span class="gh-badge gh-badge--corrected">${L['outcome.correctedBadge']}</span></c:if>
                    <%-- Mọi buổi được phân công đều mở được chi tiết (kể cả hồ sơ sức khỏe), không chỉ buổi hôm nay --%>
                    <a class="gh-btn gh-btn--sm" href="${ctx}/spa/therapist/session?id=${s.sessionId}<c:if test='${adminEmbed}'>&amp;embed=admin</c:if>">${L['common.details']}</a>
                  </div>
                </div>
              </li>
            </c:forEach>
          </ol>
        </c:otherwise>
      </c:choose>
      <p class="gh-privacy"><span aria-hidden="true">&#128274;</span>
        <span>${adminAccess ? 'Admin workspace: operational session details and status actions are available.' : L['ther.privacy']}</span></p>
    </section>
  </div>
</main>

<%@ include file="/views/spa/includes/staff-bottom.jspf" %>
</body>
</html>
