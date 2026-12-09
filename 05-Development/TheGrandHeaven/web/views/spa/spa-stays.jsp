<%-- Screen Flow: Chọn phòng để đặt spa (UC11, trước "Spa Booking"). Module 3. Chỉ hiện khi tài khoản có từ 2 phòng
     Checked-In trở lên. Dữ liệu: stays (List<SpaStayChoice>), stayTarget (đích sau khi chọn, vd /spa/schedule),
     stayTargetSep (? hoặc &). Mỗi thẻ là một phòng (room_booking); chọn xong mọi bước chạy trên phòng đó (tham số stay). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<c:set var="navActive" value="booking"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['stays.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa">
<%@ include file="/views/spa/includes/header.jspf" %>

<section class="gh-hero" aria-labelledby="page-title">
  <div class="gh-hero__media"><img src="${ctx}/images/therapy-image-2439.png" alt="" fetchpriority="high"></div>
  <div class="gh-container gh-hero__inner" style="grid-template-columns:minmax(0,1fr)">
    <div>
      <p class="gh-eyebrow">${L['stays.eyebrow']}</p>
      <h1 class="gh-h1" id="page-title">${L['stays.heading']}</h1>
      <p class="gh-lead">${L.f('stays.lead', stays.size())}</p>
    </div>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <div class="gh-alert" role="note"><span class="gh-alert__icon" aria-hidden="true">i</span>
      <p>${L['stays.note']}</p></div>

    <ul class="gh-stays" aria-label="${L['stays.listAria']}">
      <c:forEach items="${stays}" var="s">
        <li class="gh-stay ${s.stayOpen ? '' : 'gh-stay--ended'}">
          <header class="gh-stay__head">
            <div>
              <p class="gh-stay__package"><c:out value="${empty s.packageName ? L['stays.packageUnknown'] : s.packageName}"/></p>
              <h2 class="gh-h3 gh-stay__villa">${L['stays.villaLabel']} <c:out value="${s.villaNumber}"/></h2>
            </div>
          </header>

          <dl class="gh-stay__facts">
            <div><dt>${L['stays.bookingCode']}</dt><dd><c:out value="${s.bookingCode}"/></dd></div>
            <div><dt>${L['common.stay']}</dt><dd><c:out value="${s.stayLabel}"/> · ${L.f('stays.nights', s.nights)}</dd></div>
            <div><dt>${L['stays.guestsLabel']}</dt><dd>${L.f('stays.guests', s.guestCount)}</dd></div>
            <div><dt>${L['stays.upcoming']}</dt>
              <dd>${s.upcomingSessions > 0 ? L.f('stays.upcomingCount', s.upcomingSessions) : L['stays.upcomingNone']}</dd></div>
          </dl>

          <div class="gh-stay__credit">
            <p class="gh-credit__label">${L['stays.credit']}</p>
            <div class="gh-credit__num">${s.remainingTotal}<small> ${L.f('booking.creditOf', s.includedTotal)}</small></div>
            <div class="gh-dots" aria-hidden="true">
              <c:forEach begin="1" end="${s.includedTotal}" var="i">
                <span class="gh-dot ${i > s.remainingTotal ? 'gh-dot--used' : ''}"></span>
              </c:forEach>
            </div>
          </div>

          <div class="gh-stay__services">
            <p class="gh-stay__subhead">${L['stays.includedHeading']}</p>
            <c:choose>
              <c:when test="${empty s.includedServices}"><p class="gh-muted gh-small">${L['stays.noIncluded']}</p></c:when>
              <c:otherwise>
                <ul>
                  <c:forEach items="${s.includedServices}" var="svc">
                    <li class="${svc.bookable ? '' : 'is-out'}">
                      <span><spa:label prefix="svc" value="${svc.serviceName}"/></span>
                      <span class="gh-muted gh-small">${L.f('stays.serviceLeft', svc.remainingForService, svc.quantity)}</span>
                    </li>
                  </c:forEach>
                </ul>
              </c:otherwise>
            </c:choose>
          </div>

          <div class="gh-stay__foot">
            <c:choose>
              <c:when test="${s.stayOpen}">
                <a class="gh-btn gh-btn--block" href="${ctx}${stayTarget}${stayTargetSep}stay=${s.roomBookingId}">${L['stays.choose']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
              </c:when>
              <c:otherwise>
                <p class="gh-muted gh-small">${L['stays.ended']}</p>
              </c:otherwise>
            </c:choose>
          </div>
        </li>
      </c:forEach>
    </ul>
  </div>
</main>

<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
