<%-- Screen Flow: Spa Service (nhánh Public). Module 3. Dữ liệu: services (List<PaidServiceDto>), includedServiceIds (Set<Integer> — liệu trình còn buổi trong gói của phòng, rỗng nếu chưa đăng nhập / chưa check-in), spaCredit (SpaBookingPageResponse của khách đang lưu trú, null nếu chưa đăng nhập / chưa check-in — hiện thẻ "Buổi trong gói của phòng"). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<c:set var="navActive" value="services"/>
<%-- Admin nhúng danh mục thật vào Staff Management; giữ dữ liệu, bỏ khung Therapist lồng bên trong. --%>
<c:set var="adminEmbed" value="${param.embed eq 'admin'}"/>
<%-- Trị liệu viên (spaUser.therapist) xem trang này ngay trong khung sidebar của Therapist (staff-top/bottom.jspf), không sang giao diện khách. --%>
<c:set var="staffMode" value="${not empty spaUser and spaUser.therapist}"/>
<c:set var="staffCrumb" value="${L['nav.services']}"/>
<%-- ctx phải được khai báo sớm — header.jspf và staff-top.jspf (nơi thường set biến này) bị bỏ qua khi adminEmbed. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${spaLang}"${adminEmbed ? ' class="spa-admin-embed-root"' : ''}>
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
      /* This page runs inside the Admin iframe. Let its natural document
         height include every treatment card so the outer Admin page can
         resize the frame and use one reliable scrollbar on Windows/macOS. */
      html.spa-admin-embed-root,
      body.spa-admin-embed {
        height: auto !important;
        min-height: 100% !important;
        overflow: visible !important;
      }
      .spa-admin-embed .gh-main {
        min-height: 0 !important;
        overflow: visible !important;
        padding-bottom: 72px;
      }
      .spa-admin-embed .gh-container {
        width: 100%;
        max-width: none;
      }
    </style>
  </c:if>
  <title>${L['services.title']} · The Grand Haven</title>
  <meta name="description" content="${L['services.metaDesc']}">
</head>
<body data-lang="${spaLang}" class="gh-spa${staffMode ? ' gh-staff' : ''}${adminEmbed ? ' spa-admin-embed' : ''}">
<c:choose>
  <c:when test="${adminEmbed}">
    <%-- Khi nhúng vào Admin Staff Management: không hiển thị header ngoài / navigation public --%>
  </c:when>
  <c:when test="${staffMode}"><%@ include file="/views/spa/includes/staff-top.jspf" %></c:when>
  <c:otherwise><%@ include file="/views/spa/includes/header.jspf" %></c:otherwise>
</c:choose>

<section class="gh-hero${staffMode ? ' gh-hero--plain' : ''}" aria-labelledby="page-title">
  <c:if test="${!staffMode}"><div class="gh-hero__media"><img src="${ctx}/images/therapy-image-2439.png" alt="${L['services.heroAlt']}" fetchpriority="high"></div></c:if>
  <c:set var="stayQ1" value="${empty spaStayId ? '' : '&amp;stay='}${empty spaStayId ? '' : spaStayId}"/>
  <c:set var="detailQ1" value="${adminEmbed ? '&amp;embed=admin' : stayQ1}"/>
  <c:set var="showCredit" value="${not empty spaCredit and spaCredit.includedTotal > 0}"/>
  <div class="gh-container gh-hero__inner"${showCredit ? '' : ' style="grid-template-columns:minmax(0,1fr)"'}>
    <div>
      <p class="gh-eyebrow">Spa &amp; Therapy</p>
      <h1 class="gh-h1" id="page-title">${L['services.heading']}</h1>
      <p class="gh-lead">${catalogLocked ? L['services.locked.lead'] : L['services.lead']}</p>
    </div>
    <c:if test="${showCredit}">
      <%-- Cùng thẻ với trang đặt lịch: số buổi trong gói còn lại của cả phòng, để khách theo dõi khi chọn liệu trình --%>
      <aside class="gh-credit" aria-label="${L['booking.creditLabel']}">
        <p class="gh-credit__label">${L['booking.creditLabel']}</p>
        <div class="gh-credit__num">${spaCredit.remainingTotal}<small> ${L.f('booking.creditOf', spaCredit.includedTotal)}</small></div>
        <div class="gh-dots" aria-hidden="true">
          <c:forEach begin="1" end="${spaCredit.includedTotal}" var="i">
            <span class="gh-dot ${i > spaCredit.remainingTotal ? 'gh-dot--used' : ''}"></span>
          </c:forEach>
        </div>
        <p class="gh-credit__meta">${L['common.stay']} <strong><c:out value="${spaCredit.stayLabel}"/></strong></p>
      </aside>
    </c:if>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%-- Nhiều phòng Checked-In: nhắc đang xem theo phòng nào + nút "Đổi gói" --%>
    <c:set var="barStay" value="${spaCredit}"/>
    <c:set var="barTo" value="services"/>
    <%@ include file="/views/spa/includes/stay-bar.jspf" %>
    <c:choose>
    <c:when test="${catalogLocked}">
      <%-- Chưa đăng nhập / chưa check-in: không hiện liệu trình nào, chỉ thông báo và lối đi tiếp --%>
      <section class="gh-section" aria-labelledby="locked-title">
        <div class="gh-empty" role="status">
          <p class="gh-eyebrow">${L['services.locked.eyebrow']}</p>
          <h2 class="gh-h2" id="locked-title">${L['services.locked.heading']}</h2>
          <p class="gh-muted">${empty spaUser ? L['services.locked.bodyAnon'] : L['services.locked.bodyGuest']}</p>
          <div class="gh-suggest">
            <c:choose>
              <c:when test="${empty spaUser}"><a class="gh-btn" href="${ctx}${spaLoginUrl}">${L['header.login']}</a></c:when>
              <c:otherwise><a class="gh-btn" href="${ctx}/my-bookings">${L['services.locked.ctaBookings']}</a></c:otherwise>
            </c:choose>
          </div>
        </div>
      </section>
    </c:when>
    <c:otherwise>
    <section class="gh-section" aria-labelledby="list-title">
      <div class="gh-section__head">
        <div>
          <p class="gh-eyebrow">${L['services.listEyebrow']}</p>
          <h2 class="gh-h2" id="list-title">${L['services.listHeading']}</h2>
        </div>
        <p class="gh-muted gh-small">${L['services.listNote']}</p>
      </div>
      <c:choose>
        <c:when test="${empty services}"><div class="gh-empty"><p class="gh-muted">${L['services.empty']}</p></div></c:when>
        <c:otherwise>
          <%-- Thanh lọc theo hạng mục: JS thêm nút từng hạng mục và chỉ hiện khi có từ 2 hạng mục --%>
          <div class="gh-filter" role="group" aria-label="${L['filter.aria']}"
               data-filter-for="serviceGrid" hidden>
            <button class="gh-filter__btn" type="button" data-filter-value="" aria-pressed="true">
              ${L['filter.all']}</button>
          </div>
          <div class="gh-grid" id="serviceGrid">
            <c:forEach items="${services}" var="s">
              <article class="gh-card" data-category="<c:out value='${s.category}'/>" data-category-label="<spa:label prefix='cat' value='${s.category}'/>">
                <a class="gh-card__media" href="${ctx}/spa-services/detail?id=${s.spaServiceId}${detailQ1}" tabindex="-1" aria-hidden="true">
                  <img src="${ctx}/images/${s.image}" alt="" loading="lazy"></a>
                <div class="gh-card__body">
                  <span class="gh-badge"><spa:label prefix="cat" value="${s.category}"/></span>
                  <h3 class="gh-h3"><a href="${ctx}/spa-services/detail?id=${s.spaServiceId}${detailQ1}" style="color:inherit;text-decoration:none"><spa:label prefix="svc" value="${s.serviceName}"/></a></h3>
                  <p class="gh-muted gh-small" style="margin:0"><c:out value="${s.description}"/></p>
                  <c:if test="${includedServiceIds.contains(s.spaServiceId)}">
                    <p class="gh-small gh-included-note">${L['services.includedRecommend']}</p>
                  </c:if>
                  <div class="gh-card__foot gh-card__foot--stack">
                    <span><span class="gh-price"><c:out value="${s.priceLabel}"/><c:if test="${s.couples}"> <small class="gh-muted">${L['couple.forBoth']}</small></c:if></span> <span class="gh-muted gh-small">/ <c:out value="${s.durationLabel}"/></span></span>
                    <a class="gh-link" href="${ctx}/spa-services/detail?id=${s.spaServiceId}${detailQ1}">${L['common.details']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
                  </div>
                </div>
              </article>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
    </c:otherwise>
    </c:choose>
  </div>
</main>

<c:choose>
  <c:when test="${adminEmbed}">
    <%-- Khi nhúng vào Admin Staff Management: không hiển thị footer --%>
  </c:when>
  <c:when test="${staffMode}"><%@ include file="/views/spa/includes/staff-bottom.jspf" %></c:when>
  <c:otherwise><%@ include file="/views/spa/includes/footer.jspf" %></c:otherwise>
</c:choose>
</body>
</html>
