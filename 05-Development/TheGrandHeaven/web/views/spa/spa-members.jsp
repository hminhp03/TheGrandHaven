<%-- Screen Flow: Ai sẽ dùng liệu trình này? (UC11, giữa chọn liệu trình và chọn giờ). Module 3. Chỉ hiện khi phòng có từ
     2 người trở lên. Dữ liệu: page (phòng đang đặt), members (List<SpaMemberChoice>), service, mode, memberTarget
     (địa chỉ trang chọn giờ, ghép khoá người dùng ở cuối: dương = tài khoản, âm = khách chỉ có bản khai lưu trú). Quỹ buổi trong gói dùng chung cả phòng; người dùng liệu trình
     chỉ là người nhận buổi (hồ sơ sức khoẻ, trùng giờ). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<c:set var="navActive" value="booking"/>
<c:set var="barStay" value="${page}"/>
<c:set var="barTo" value="schedule"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['members.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa">
<%@ include file="/views/spa/includes/header.jspf" %>

<section class="gh-hero gh-hero--plain" aria-labelledby="page-title">
  <div class="gh-container gh-hero__inner">
    <div>
      <ol class="gh-steps" aria-label="${L['steps.aria']}">
        <li class="is-done"><b>&#10003;</b> ${L['steps.treatment']}</li>
        <li class="is-current"><b>2</b> ${L['steps.who']}</li>
        <li><b>3</b> ${L['steps.time']}</li>
        <li><b>4</b> ${L['steps.confirm']}</li>
      </ol>
      <p class="gh-eyebrow" style="margin-top:14px">${L['members.eyebrow']} · <spa:label prefix="svc" value="${service.serviceName}"/></p>
      <h1 class="gh-h1" id="page-title">${L['members.heading']}</h1>
      <p class="gh-lead">${L['members.lead']}</p>
    </div>
    <a class="gh-link" href="${ctx}/spa/schedule?stay=${page.roomBookingId}">&larr; ${L['slots.otherTreatment']}</a>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/stay-bar.jspf" %>
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <div class="gh-alert" role="note"><span class="gh-alert__icon" aria-hidden="true">i</span>
      <p>${L['members.note']}</p></div>

    <ul class="gh-stays gh-people" aria-label="${L['members.listAria']}">
      <c:forEach items="${members}" var="m">
        <li class="gh-stay gh-person">
          <header class="gh-stay__head">
            <div>
              <p class="gh-stay__package">
                <c:choose>
                  <c:when test="${m.self}">${L['members.you']}</c:when>
                  <c:when test="${not m.account}">${L['members.guestTag']}</c:when>
                  <c:otherwise>${L['members.companion']}</c:otherwise>
                </c:choose>
                <c:if test="${m.booker}"> · ${L['members.booker']}</c:if>
              </p>
              <h2 class="gh-h3 gh-stay__villa"><c:out value="${m.fullName}"/></h2>
            </div>
          </header>

          <dl class="gh-stay__facts">
            <div><dt>${L['members.upcoming']}</dt>
              <dd>${m.upcomingCount > 0 ? L.f('members.upcomingCount', m.upcomingCount) : L['members.upcomingNone']}</dd></div>
          </dl>

          <c:if test="${m.healthProfileMissing}">
            <div class="gh-alert gh-alert--warn" role="note"><span class="gh-alert__icon" aria-hidden="true">!</span>
              <p>
                <c:choose>
                  <c:when test="${m.self}">${L['members.noHealthSelf']}</c:when>
                  <c:when test="${not m.account}">${L['members.noHealthGuest']}</c:when>
                  <c:otherwise>${L['members.noHealthOther']}</c:otherwise>
                </c:choose>
              </p></div>
          </c:if>

          <div class="gh-stay__foot">
            <a class="gh-btn gh-btn--block" href="${memberTarget}${m.key}">
              <c:choose>
                <c:when test="${m.self}">${L['members.chooseSelf']}</c:when>
                <c:otherwise>${L['members.chooseOther']}</c:otherwise>
              </c:choose>
              <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
          </div>
        </li>
      </c:forEach>
    </ul>
  </div>
</main>

<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
