<%-- Screen Flow: Spa Service Details (nhánh Public) → Login. Module 3. Dữ liệu: item (PaidServiceDto), others, includedServiceIds (Set<Integer> — liệu trình còn buổi trong gói của phòng, rỗng nếu chưa đăng nhập / chưa check-in). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="navActive" value="services"/>
<c:set var="adminEmbed" value="${param.embed eq 'admin'}"/>
<%-- Trị liệu viên (spaUser.therapist) xem trang này ngay trong khung sidebar của Therapist (staff-top/bottom.jspf), không sang giao diện khách. --%>
<c:set var="staffMode" value="${not empty spaUser and spaUser.therapist}"/>
<c:set var="staffCrumbParent" value="${L['nav.services']}"/>
<c:set var="staffCrumbParentHref" value="/spa-services"/>
<c:set var="staffCrumb"><spa:label prefix="svc" value="${item.serviceName}"/></c:set>
<%-- ctx phải được khai báo sớm — header.jspf và staff-top.jspf (nơi thường set biến này) bị bỏ qua khi adminEmbed. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <c:if test="${staffMode}"><%@ include file="/views/spa/includes/staff-head.jspf" %></c:if>
  <c:if test="${adminEmbed}">
    <style>
      .spa-admin-embed .gh-staff-side,
      .spa-admin-embed .gh-staff-top,
      .spa-admin-embed .gh-devbar,
      .spa-admin-embed .site-public-header,
      .spa-admin-embed .pt-top,
      .spa-admin-embed .pt-sub,
      .spa-admin-embed .gh-header,
      .spa-admin-embed .gh-subnav,
      .spa-admin-embed .gh-footer,
      .spa-admin-embed .gh-skip,
      .spa-admin-embed header,
      .spa-admin-embed footer { display: none !important; }
      .spa-admin-embed .gh-staff-shell,
      .spa-admin-embed .gh-staff-main,
      .spa-admin-embed .gh-staff-body { min-height: 0; width: 100%; max-width: none; }
      .spa-admin-embed .gh-staff-main { margin: 0; }
      .spa-admin-embed .gh-staff-body { padding-top: 0; }
    </style>
  </c:if>
  <title><spa:label prefix="svc" value="${item.serviceName}"/> · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa${staffMode ? ' gh-staff' : ''}${adminEmbed ? ' spa-admin-embed' : ''}">
<c:choose>
  <c:when test="${adminEmbed}">
    <%-- Khi nhúng vào Admin: ẩn header ngoài / navigation public --%>
  </c:when>
  <c:when test="${staffMode}"><%@ include file="/views/spa/includes/staff-top.jspf" %></c:when>
  <%-- The treatment detail intentionally omits the public top navigation. --%>
</c:choose>

<c:set var="stayQ" value="${empty spaStayId ? '' : '&amp;stay='}${empty spaStayId ? '' : spaStayId}"/>
<c:set var="stayQ1" value="${empty spaStayId ? '' : '?stay='}${empty spaStayId ? '' : spaStayId}"/>
<main class="gh-main" id="main">
  <div class="gh-container">
    <%-- Nhiều phòng Checked-In: nhắc đang xem theo phòng nào + nút "Đổi gói" (quay lại đúng liệu trình này) --%>
    <c:set var="barStay" value="${spaCredit}"/>
    <c:set var="barTo" value="detail&amp;id=${item.spaServiceId}"/>
    <%@ include file="/views/spa/includes/stay-bar.jspf" %>
    <section class="gh-section gh-detail" aria-labelledby="page-title" style="grid-template-columns:minmax(0,1.1fr) minmax(0,1fr);align-items:center">
      <div class="gh-card" style="box-shadow:var(--gh-shadow-float)">
        <div class="gh-card__media" style="aspect-ratio:4/3"><img src="${ctx}/images/${item.image}" alt="" fetchpriority="high"></div>
      </div>
      <div>
        <a class="gh-link" href="${ctx}/spa-services<c:choose><c:when test='${adminEmbed}'>?embed=admin</c:when><c:otherwise>${stayQ1}</c:otherwise></c:choose>">&larr; ${L['detail.allTreatments']}</a>
        <p class="gh-eyebrow gh-eyebrow--plain" style="margin-top:20px"><spa:label prefix="cat" value="${item.category}"/></p>
        <h1 class="gh-h1" id="page-title"><spa:label prefix="svc" value="${item.serviceName}"/></h1>
        <p class="gh-lead gh-muted"><c:out value="${item.description}"/></p>
        <div class="gh-panel" style="margin-top:22px">
          <div class="gh-summary"><dl>
            <dt>${L['common.duration']}</dt><dd><c:out value="${item.durationLabel}"/></dd>
            <dt>${L['detail.paidPrice']}</dt><dd><c:out value="${item.priceLabel}"/><c:if test="${includedServiceIds.contains(item.spaServiceId)}"> <span class="gh-small gh-included-note">${L['detail.includedNoPay']}</span></c:if></dd>
            <dt>${L['detail.hours']}</dt><dd>${L.f('detail.hoursValue', spaOpenLabel, spaCloseLabel)}</dd>
          </dl></div>
          <hr style="border:0;border-top:1px solid var(--gh-sand-soft);margin:16px 0">
          <c:choose>
            <c:when test="${spaUser.guest}"><a class="gh-btn gh-btn--block" href="${ctx}/spa/schedule/start?spaServiceId=${item.spaServiceId}${stayQ}">${L['detail.book']}</a></c:when>
            <c:when test="${empty spaUser}"><a class="gh-btn gh-btn--block" href="${ctx}${spaDevLogin ? '/spa-dev/login' : '/auth/login'}">${L['detail.loginToBook']}</a></c:when>
          </c:choose>
          <p class="gh-small gh-muted" style="margin:12px 0 0">${L['detail.note']}</p>
        </div>
      </div>
    </section>

    <c:if test="${fn:length(others) > 1}">
      <section class="gh-section" aria-labelledby="more-title">
        <h2 class="gh-h2" id="more-title" style="margin-bottom:16px">${L['detail.others']}</h2>
        <div class="gh-grid">
          <c:forEach items="${others}" var="s">
            <c:if test="${s.spaServiceId != item.spaServiceId}">
              <article class="gh-card">
                <div class="gh-card__body">
                  <span class="gh-badge"><spa:label prefix="cat" value="${s.category}"/></span>
                  <h3 class="gh-h3"><spa:label prefix="svc" value="${s.serviceName}"/></h3>
                  <div class="gh-card__foot"><span class="gh-muted gh-small"><c:out value="${s.durationLabel}"/> · <span class="gh-price gh-price--inline"><c:out value="${s.priceLabel}"/></span></span>
                    <a class="gh-link" href="${ctx}/spa-services/detail?id=${s.spaServiceId}${stayQ}">${L['common.details']}</a></div>
                </div>
              </article>
            </c:if>
          </c:forEach>
        </div>
      </section>
    </c:if>
  </div>
</main>

<c:choose>
  <c:when test="${adminEmbed}">
    <%-- Khi nhúng vào Admin: ẩn footer --%>
  </c:when>
  <c:when test="${staffMode}"><%@ include file="/views/spa/includes/staff-bottom.jspf" %></c:when>
  <c:otherwise><%@ include file="/views/spa/includes/footer.jspf" %></c:otherwise>
</c:choose>
</body>
</html>
