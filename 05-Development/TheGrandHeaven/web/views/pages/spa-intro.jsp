<%-- Trang giới thiệu Spa công khai. Module 3. Servlet: SpaIntroServlet (/spa).
     Dữ liệu: services (List<PaidServiceDto>), servicesUnavailable (boolean), spaOpenLabel, spaCloseLabel.
     Chữ cố định đổi EN/VI bằng i18n.js (data-i18n); mô tả liệu pháp có đủ hai ngôn ngữ, CSS chọn theo html[lang]. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="currentLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}" scope="request"/>
<!DOCTYPE html>
<html lang="${currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title data-i18n="spaintro.title">Spa &amp; Wellness - The Grand Haven</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/styles.css">
    <link rel="stylesheet" href="${ctx}/assets/css/spa-intro.css">
    <%@ include file="/views/fragments/site-chrome-style.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${ctx}">
<div class="site-page">
    <%@ include file="/views/fragments/site-header.jspf" %>

    <main class="spa-intro-main">
        <%-- Hero --%>
        <section class="spa-intro-hero" aria-labelledby="spaIntroTitle">
            <img class="spa-intro-hero-img" src="${ctx}/images/therapy-image-2439.png" alt="">
            <div class="spa-intro-hero-veil"></div>
            <div class="spa-intro-container">
                <div class="spa-intro-hero-copy">
                    <p class="spa-intro-eyebrow" data-i18n="spaintro.eyebrow">The Sanctuary Spa</p>
                    <h1 class="spa-intro-hero-title" id="spaIntroTitle" data-i18n="spaintro.hero_title">Ancient wisdom, modern sanctuary.</h1>
                    <p class="spa-intro-hero-desc" data-i18n="spaintro.hero_desc">Unhurried rituals of touch, warmth and botanicals, shaped around how you arrive and how you wish to leave.</p>
                    <div class="spa-intro-actions">
                        <a class="spa-intro-btn spa-intro-btn-primary" href="${ctx}/spa/schedule" data-i18n="spaintro.cta_book">Book a treatment</a>
                        <a class="spa-intro-btn" href="${ctx}/spa-services" data-i18n="spaintro.cta_all">View all treatments</a>
                    </div>
                </div>
            </div>
        </section>

        <%-- Triết lý --%>
        <section class="spa-intro-section" aria-labelledby="spaIntroPillars">
            <div class="spa-intro-container">
                <div class="spa-intro-head">
                    <p class="spa-intro-eyebrow" data-i18n="spaintro.pillars_eyebrow">Our philosophy</p>
                    <h2 class="spa-intro-h2" id="spaIntroPillars" data-i18n="spaintro.pillars_title">Rest, restored slowly</h2>
                </div>
                <div class="spa-intro-pillars">
                    <article class="spa-intro-pillar">
                        <h3 data-i18n="spaintro.p1_title">Rooted in tradition</h3>
                        <p data-i18n="spaintro.p1_text">Warm herbal soaks, volcanic stones and organic essential oils drawn from long-standing island healing practices.</p>
                    </article>
                    <article class="spa-intro-pillar">
                        <h3 data-i18n="spaintro.p2_title">Tailored to you</h3>
                        <p data-i18n="spaintro.p2_text">Pressure, scent and pace are agreed with your therapist before every session, so each ritual fits your body that day.</p>
                    </article>
                    <article class="spa-intro-pillar">
                        <h3 data-i18n="spaintro.p3_title">Quiet by design</h3>
                        <p data-i18n="spaintro.p3_text">Private treatment rooms, soft light and one guest, or one couple, at a time, so the only thing to do is let go.</p>
                    </article>
                </div>
            </div>
        </section>

        <%-- Danh sách liệu pháp (từ database) --%>
        <section class="spa-intro-section spa-intro-section-alt" id="treatments" aria-labelledby="spaIntroList">
            <div class="spa-intro-container">
                <div class="spa-intro-head">
                    <p class="spa-intro-eyebrow" data-i18n="spaintro.list_eyebrow">Treatments</p>
                    <h2 class="spa-intro-h2" id="spaIntroList" data-i18n="spaintro.list_title">Our signature rituals</h2>
                    <p class="spa-intro-lead" data-i18n="spaintro.list_desc">Every treatment is delivered by a trained therapist in a private treatment room.</p>
                </div>
                <c:choose>
                    <c:when test="${servicesUnavailable}">
                        <p class="spa-intro-note" role="alert" data-i18n="spaintro.unavailable">The treatment list cannot be loaded right now. Please try again in a moment.</p>
                    </c:when>
                    <c:when test="${empty services}">
                        <p class="spa-intro-note" data-i18n="spaintro.empty">Our treatment menu is being updated. Please check back soon.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="spa-intro-grid">
                            <c:forEach items="${services}" var="s">
                                <c:set var="catKey" value="spaintro.cat.other"/>
                                <c:set var="catText" value="Wellness"/>
                                <c:set var="catUpper" value="${fn:toUpperCase(s.category)}"/>
                                <c:if test="${fn:contains(catUpper, 'MASSAGE')}"><c:set var="catKey" value="spaintro.cat.massage"/><c:set var="catText" value="Massage"/></c:if>
                                <c:if test="${fn:contains(catUpper, 'BODY')}"><c:set var="catKey" value="spaintro.cat.body"/><c:set var="catText" value="Body treatment"/></c:if>
                                <c:if test="${fn:contains(catUpper, 'FACIAL')}"><c:set var="catKey" value="spaintro.cat.facial"/><c:set var="catText" value="Facial care"/></c:if>
                                <c:if test="${fn:contains(catUpper, 'COUPLES')}"><c:set var="catKey" value="spaintro.cat.couples"/><c:set var="catText" value="Couples therapy"/></c:if>
                                <c:url var="detailUrl" value="/spa-services/detail"><c:param name="id" value="${s.spaServiceId}"/></c:url>
                                <article class="spa-intro-card">
                                    <a class="spa-intro-card-photo" href="${detailUrl}" tabindex="-1" aria-hidden="true">
                                        <img src="${ctx}/images/${s.image}" alt="" loading="lazy">
                                    </a>
                                    <div class="spa-intro-card-body">
                                        <span class="spa-intro-badge" data-i18n="${catKey}"><c:out value="${catText}"/></span>
                                        <h3 class="spa-intro-card-title"><a href="${detailUrl}"><c:out value="${s.serviceName}"/></a></h3>
                                        <p class="spa-intro-card-desc">
                                            <span class="spa-intro-vi"><c:out value="${s.descriptionVi}"/></span>
                                            <span class="spa-intro-en"><c:out value="${s.descriptionEn}"/></span>
                                        </p>
                                        <div class="spa-intro-card-foot">
                                            <span>
                                                <span class="spa-intro-price"><c:out value="${s.priceLabel}"/></span>
                                                <span class="spa-intro-duration">/ <c:out value="${s.durationMinutes}"/> <span data-i18n="spaintro.min">min</span></span>
                                            </span>
                                            <a class="spa-intro-link" href="${detailUrl}" data-i18n="spaintro.details">Details</a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <%-- Thông tin hữu ích --%>
        <section class="spa-intro-section" aria-labelledby="spaIntroInfo">
            <div class="spa-intro-container">
                <div class="spa-intro-head">
                    <p class="spa-intro-eyebrow" id="spaIntroInfo" data-i18n="spaintro.info_eyebrow">Good to know</p>
                </div>
                <div class="spa-intro-info">
                    <div class="spa-intro-info-item">
                        <p class="spa-intro-info-label" data-i18n="spaintro.hours_label">Opening hours</p>
                        <p class="spa-intro-info-value"><c:out value="${spaOpenLabel}"/> &ndash; <c:out value="${spaCloseLabel}"/></p>
                        <p class="spa-intro-info-text" data-i18n="spaintro.hours_note">Daily. Last treatment must finish before closing time.</p>
                    </div>
                    <div class="spa-intro-info-item">
                        <p class="spa-intro-info-label" data-i18n="spaintro.who_label">Who can book</p>
                        <p class="spa-intro-info-text" data-i18n="spaintro.who_text">In-house guests, once checked in. Sign in to see your own times.</p>
                    </div>
                    <div class="spa-intro-info-item">
                        <p class="spa-intro-info-label" data-i18n="spaintro.care_label">Your wellbeing</p>
                        <p class="spa-intro-info-text" data-i18n="spaintro.care_text">Please tell your therapist about allergies, pregnancy or any health condition before your session.</p>
                    </div>
                </div>
            </div>
        </section>

        <%-- Các bước đặt lịch --%>
        <section class="spa-intro-section spa-intro-section-alt" aria-labelledby="spaIntroSteps">
            <div class="spa-intro-container">
                <div class="spa-intro-head">
                    <p class="spa-intro-eyebrow" data-i18n="spaintro.steps_eyebrow">How it works</p>
                    <h2 class="spa-intro-h2" id="spaIntroSteps" data-i18n="spaintro.steps_title">Booking in three steps</h2>
                </div>
                <ol class="spa-intro-steps">
                    <li class="spa-intro-step">
                        <h3 data-i18n="spaintro.s1_title">Sign in</h3>
                        <p data-i18n="spaintro.s1_text">Use the account linked to your stay at The Grand Haven.</p>
                    </li>
                    <li class="spa-intro-step">
                        <h3 data-i18n="spaintro.s2_title">Choose a treatment and time</h3>
                        <p data-i18n="spaintro.s2_text">Browse the menu, pick a therapist-matched time slot that suits you.</p>
                    </li>
                    <li class="spa-intro-step">
                        <h3 data-i18n="spaintro.s3_title">Arrive and unwind</h3>
                        <p data-i18n="spaintro.s3_text">Come to the spa a few minutes early. We take care of the rest.</p>
                    </li>
                </ol>
            </div>
        </section>

        <%-- CTA cuối --%>
        <section class="spa-intro-final">
            <div class="spa-intro-container">
                <h2 class="spa-intro-h2" data-i18n="spaintro.final_title">Ready for a quiet hour?</h2>
                <p class="spa-intro-lead" data-i18n="spaintro.final_desc">Reserve your treatment and let the island slow you down.</p>
                <div class="spa-intro-actions">
                    <a class="spa-intro-btn spa-intro-btn-primary" href="${ctx}/spa/schedule" data-i18n="spaintro.cta_book">Book a treatment</a>
                </div>
            </div>
        </section>
    </main>

    <%@ include file="/views/fragments/site-footer.jspf" %>
</div>
<script src="${ctx}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
