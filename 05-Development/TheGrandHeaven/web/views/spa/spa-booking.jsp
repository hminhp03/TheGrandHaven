<%-- Screen Flow: Spa Booking (UC11 bước 1). Module 3. Dữ liệu: page (SpaBookingPageResponse) hoặc pageError. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="navActive" value="booking"/>
<c:set var="barStay" value="${page}"/>
<c:set var="barTo" value="schedule"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['booking.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa">
<%@ include file="/views/spa/includes/header.jspf" %>

<section class="gh-hero" aria-labelledby="page-title">
  <div class="gh-hero__media"><img src="${ctx}/images/therapy-image-2439.png" alt="" fetchpriority="high"></div>
  <div class="gh-container gh-hero__inner">
    <div>
      <p class="gh-eyebrow">Spa &amp; Therapy<c:if test="${not empty page}"> · Villa <c:out value="${page.villaNumber}"/></c:if></p>
      <h1 class="gh-h1" id="page-title">${L['booking.heading']}</h1>
      <p class="gh-lead">${L['booking.lead']}</p>
    </div>
    <c:if test="${not empty page}">
      <aside class="gh-credit" aria-label="${L['booking.creditLabel']}">
        <p class="gh-credit__label">${L['booking.creditLabel']}</p>
        <div class="gh-credit__num">${page.remainingTotal}<small> ${L.f('booking.creditOf', page.includedTotal)}</small></div>
        <div class="gh-dots" aria-hidden="true">
          <c:forEach begin="1" end="${page.includedTotal}" var="i">
            <span class="gh-dot ${i > page.remainingTotal ? 'gh-dot--used' : ''}"></span>
          </c:forEach>
        </div>
        <p class="gh-credit__meta">${L['common.stay']} <strong><c:out value="${page.stayLabel}"/></strong></p>
      </aside>
    </c:if>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/stay-bar.jspf" %>
    <%@ include file="/views/spa/includes/flash.jspf" %>

    <c:choose>
      <c:when test="${empty page}">
        <section class="gh-section">
          <div class="gh-empty">
            <h2 class="gh-h3">${L['booking.noPageHeading']}</h2>
            <p class="gh-muted"><c:out value="${pageError}"/></p>
            <c:if test="${pageErrorCode == 'M3-002'}">
              <p class="gh-muted gh-small">${L['booking.linkHint']}</p>
            </c:if>
            <div class="gh-suggest"><a class="gh-btn gh-btn--outline" href="${ctx}/spa-services">${L['booking.viewTreatments']}</a></div>
          </div>
        </section>
      </c:when>
      <c:otherwise>
        <c:if test="${!page.stayOpen}">
          <div class="gh-alert gh-alert--warn" role="status"><span class="gh-alert__icon" aria-hidden="true">!</span>
            <p>${L['booking.stayEnded']}</p></div>
        </c:if>

        <section class="gh-section" aria-labelledby="included-title">
          <div class="gh-section__head">
            <div>
              <p class="gh-eyebrow">${L['booking.step1']}</p>
              <h2 class="gh-h2" id="included-title">${L['booking.includedHeading']}</h2>
            </div>
            <p class="gh-muted gh-small">${L.f('booking.usedOf', page.usedTotal, page.includedTotal)}</p>
          </div>
          <c:choose>
            <c:when test="${empty page.includedServices}">
              <div class="gh-empty"><p class="gh-muted">${L['booking.noIncluded']}</p></div>
            </c:when>
            <c:otherwise>
              <div class="gh-grid">
                <c:forEach items="${page.includedServices}" var="s">
                  <c:set var="canBook" value="${s.bookable && page.remainingTotal > 0 && page.stayOpen}"/>
                  <article class="gh-card ${canBook ? '' : 'gh-card--muted'}">
                    <div class="gh-card__body">
                      <span class="gh-badge gh-badge--included">${L['common.included']}</span>
                      <h3 class="gh-h3"><spa:label prefix="svc" value="${s.serviceName}"/></h3>
                      <div class="gh-card__meta">
                        <span><c:out value="${s.durationLabel}"/></span>
                        <span>${L.f('booking.serviceLeft', s.remainingForService, s.quantity)}</span>
                      </div>
                      <div class="gh-card__foot">
                        <c:choose>
                          <c:when test="${canBook}">
                            <a class="gh-btn gh-btn--sm" href="${ctx}/spa/schedule/slots?spaServiceId=${s.spaServiceId}&amp;mode=INCLUDED&amp;stay=${page.roomBookingId}">${L['common.chooseTime']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
                          </c:when>
                          <c:otherwise>
                            <span class="gh-muted gh-small">${s.bookable ? L['booking.roomOut'] : L['booking.serviceOut']}</span>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </div>
                  </article>
                </c:forEach>
              </div>
            </c:otherwise>
          </c:choose>
        </section>

        <section class="gh-section" aria-labelledby="paid-title">
          <div class="gh-section__head">
            <div>
              <p class="gh-eyebrow">${L['booking.paidEyebrow']}</p>
              <h2 class="gh-h2" id="paid-title">${L['booking.paidHeading']}</h2>
            </div>
          </div>
          <%-- Q6 (sua 2026-10-14): nhom tra phi luon hien; lieu trinh con buoi trong goi thi goi y dat trong goi --%>
          <div class="gh-alert" role="note"><span class="gh-alert__icon" aria-hidden="true">i</span>
            <p>${L['booking.paidInfo']}</p></div>
          <div class="gh-filter" style="margin-top:18px" role="group" aria-label="${L['filter.aria']}"
               data-filter-for="paidGrid" hidden>
            <button class="gh-filter__btn" type="button" data-filter-value="" aria-pressed="true">
              ${L['filter.all']}</button>
          </div>
          <div class="gh-grid" id="paidGrid" style="margin-top:18px">
            <c:forEach items="${page.paidServices}" var="s">
              <article class="gh-card" data-category="<c:out value='${s.category}'/>" data-category-label="<spa:label prefix='cat' value='${s.category}'/>">
                <div class="gh-card__media"><img src="${ctx}/images/${s.image}" alt="" loading="lazy"></div>
                <div class="gh-card__body">
                  <span class="gh-badge gh-badge--paid"><spa:label prefix="cat" value="${s.category}"/></span>
                  <h3 class="gh-h3"><spa:label prefix="svc" value="${s.serviceName}"/></h3>
                  <div class="gh-card__meta"><span><c:out value="${s.durationLabel}"/></span></div>
                  <c:if test="${s.includedAvailable}">
                    <p class="gh-small gh-included-note">${L['booking.includedAvailable']}</p>
                  </c:if>
                  <div class="gh-card__foot">
                    <span class="gh-price"><c:out value="${s.priceLabel}"/><c:if test="${s.couples}"> <small class="gh-muted">${L['couple.forBoth']}</small></c:if></span>
                    <c:if test="${page.stayOpen}">
                      <c:choose>
                        <c:when test="${s.includedAvailable}">
                          <a class="gh-btn gh-btn--outline gh-btn--sm" href="${ctx}/spa/schedule/slots?spaServiceId=${s.spaServiceId}&amp;mode=INCLUDED&amp;stay=${page.roomBookingId}">${L['booking.bookIncluded']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
                        </c:when>
                        <c:otherwise>
                          <a class="gh-btn gh-btn--sm" href="${ctx}/spa/schedule/slots?spaServiceId=${s.spaServiceId}&amp;mode=PAID&amp;stay=${page.roomBookingId}">${L['common.chooseTime']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                  </div>
                </div>
              </article>
            </c:forEach>
          </div>
        </section>

        <section class="gh-section" id="my-sessions" aria-labelledby="mine-title">
          <div class="gh-section__head">
            <div>
              <p class="gh-eyebrow">${L['booking.mineEyebrow']}</p>
              <h2 class="gh-h2" id="mine-title">${L['booking.mineHeading']}</h2>
            </div>
            <a class="gh-btn gh-btn--outline gh-btn--sm" href="${ctx}/itinerary?stay=${page.roomBookingId}">${L['booking.mineOpen']} <span class="gh-arrow" aria-hidden="true">&rarr;</span></a>
          </div>
          <p class="gh-muted">${L['booking.mineMoved']}</p>
        </section>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
