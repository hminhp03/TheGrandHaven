<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- UC06: nội dung cơ bản map villa_category; ảnh lấy từ villa_category_image và tiện nghi từ quan hệ amenity.
     ID loại villa được chuyển sang wizard UC07; gán villa vật lý chỉ xảy ra khi lễ tân check-in.
     Giá catalog là giá gốc/giá đã áp dụng policy tùy DTO, giá booking được quote lại từ Service. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${villaCategory.categoryName}"/> villa - The Grand Haven</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%@ include file="/views/fragments/site-chrome-style.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<c:url var="bookingUrl" value="/booking/new">
    <c:param name="villaCategoryId" value="${villaCategory.villaCategoryId}"/>
</c:url>
<div class="site-page">
    <%@ include file="/views/fragments/site-header.jspf" %>

    <main class="vd-main">
        <c:set var="heroImage" value="${empty villaCategory.imagePath ? 'images/hero-image-6437.png' : villaCategory.imagePath}"/>

        <%-- Ảnh đại diện và tên loại villa tạo phần mở đầu trang giới thiệu. --%>
        <section class="vd-hero" style="background-image:url('${pageContext.request.contextPath}/${heroImage}')">
            <div class="vd-hero-copy">
                <span class="vd-hero-eyebrow">Accommodation</span>
                <h1><c:out value="${villaCategory.categoryName}"/></h1>
            </div>
        </section>

        <%-- Mô tả trải nghiệm và các thông tin chính như loại view, giường, diện tích, sức chứa. --%>
        <section class="vd-story">
            <c:if test="${not empty villaCategory.tagline}">
                <p class="vd-tagline">The Grand Haven &mdash; <c:out value="${villaCategory.tagline}"/></p>
            </c:if>
            <div class="vd-story-text">
                <c:forEach var="paragraph" items="${overviewParagraphs}">
                    <p><c:out value="${paragraph}"/></p>
                </c:forEach>
            </div>

            <ul class="vd-facts" aria-label="Key facts">
                <c:if test="${not empty viewFact}">
                    <li class="vd-fact">
                        <svg viewBox="0 0 48 48" aria-hidden="true"><circle cx="24" cy="18" r="7"/><path d="M4 32c5-4 9-4 14 0s9 4 14 0 9-4 12-1M4 40c5-4 9-4 14 0s9 4 14 0 9-4 12-1"/></svg>
                        <span><c:out value="${viewFact}"/></span>
                    </li>
                </c:if>
                <li class="vd-fact">
                    <svg viewBox="0 0 48 48" aria-hidden="true"><path d="M6 36V14M6 28h36v8M42 28v-6a5 5 0 0 0-5-5H20v11M12 24a3 3 0 1 0 0-.1"/></svg>
                    <span><c:out value="${sleepingFact}"/></span>
                </li>
                <li class="vd-fact">
                    <svg viewBox="0 0 48 48" aria-hidden="true"><path d="M8 8h32v32H8zM8 8l9 9M40 8l-9 9M8 40l9-9M40 40l-9-9"/></svg>
                    <span><c:out value="${areaFact}"/></span>
                </li>
                <li class="vd-fact">
                    <svg viewBox="0 0 48 48" aria-hidden="true"><circle cx="17" cy="16" r="6"/><circle cx="33" cy="18" r="5"/><path d="M5 38c0-7 5-12 12-12s12 5 12 12M30 28c7-1 13 3 13 10"/></svg>
                    <span><c:out value="${guestsFact}"/></span>
                </li>
            </ul>

            <a class="vd-book" href="${bookingUrl}">Book now</a>
        </section>

        <%-- Bộ sưu tập ảnh villa cho phép khách lần lượt xem các ảnh chi tiết. --%>
        <c:if test="${not empty carouselImages}">
            <section class="vd-carousel" id="villaCarousel" aria-roledescription="carousel"
                     aria-label="<c:out value='${villaCategory.categoryName}'/> photographs">
                <div class="vd-carousel-track">
                    <c:forEach var="image" items="${carouselImages}" varStatus="st">
                        <figure class="vd-carousel-slide${st.first ? ' is-active' : ''}">
                            <img src="${pageContext.request.contextPath}/${image}" alt="<c:out value='${villaCategory.categoryName}'/>"
                                 loading="${st.first ? 'eager' : 'lazy'}">
                        </figure>
                    </c:forEach>
                </div>
                <c:if test="${fn:length(carouselImages) > 1}">
                    <button type="button" class="vd-arrow vd-arrow-prev" data-dir="-1" aria-label="Previous photo">&#8249;</button>
                    <button type="button" class="vd-arrow vd-arrow-next" data-dir="1" aria-label="Next photo">&#8250;</button>
                    <p class="vd-counter" aria-live="polite"><span id="vdCurrent">1</span> / <c:out value="${fn:length(carouselImages)}"/></p>
                </c:if>
            </section>
        </c:if>

        <%-- Danh sách tiện ích/trang bị đặc trưng của phòng. --%>
        <section class="vd-block">
            <h2>Room Features</h2>
            <ul class="vd-features">
                <c:forEach var="line" items="${featureLines}"><li><c:out value="${line}"/></li></c:forEach>
            </ul>
        </section>

        <%-- Các quyền lợi và ưu đãi đi kèm loại villa. --%>
        <section class="vd-block vd-perks">
            <h2>Perks &amp; Benefits</h2>
            <c:forEach var="line" items="${perkLines}"><p><c:out value="${line}"/></p></c:forEach>
        </section>

        <%-- Gợi ý các loại villa khác để khách tiếp tục khám phá. --%>
        <c:if test="${not empty otherVillas}">
            <section class="vd-others" aria-label="Other villas">
                <div class="vd-others-head">
                    <h2>Other villas</h2>
                    <a class="vd-btn-outline" href="${pageContext.request.contextPath}/villas">See all villas</a>
                </div>
                <div class="vd-others-viewport">
                    <div class="vd-others-track" id="vdOthers">
                        <c:forEach var="other" items="${otherVillas}">
                            <c:url var="otherUrl" value="/villas/detail">
                                <c:param name="id" value="${other.villaCategoryId}"/>
                            </c:url>
                            <c:url var="otherBookUrl" value="/booking/new">
                                <c:param name="villaCategoryId" value="${other.villaCategoryId}"/>
                            </c:url>
                            <c:choose>
                                <c:when test="${not empty other.bedConfiguration and fn:length(other.bedConfiguration) le 20}">
                                    <c:set var="otherBed" value="${other.bedConfiguration}"/>
                                </c:when>
                                <c:otherwise>
                                    <c:set var="otherBed" value="${other.bedroomCount} ${other.bedroomCount == 1 ? 'Bedroom' : 'Bedrooms'}"/>
                                </c:otherwise>
                            </c:choose>
                            <article class="vd-other">
                                <a class="vd-other-photo" href="${otherUrl}" tabindex="-1" aria-hidden="true">
                                    <img src="${pageContext.request.contextPath}/${empty other.imagePath ? 'images/villa-image-7534.png' : other.imagePath}" alt="" loading="lazy">
                                </a>
                                <div class="vd-other-body">
                                    <h3><a href="${otherUrl}"><c:out value="${other.categoryName}"/></a></h3>
                                    <ul class="vd-other-meta">
                                        <c:if test="${not empty other.viewType}"><li><c:out value="${other.viewType}"/></li></c:if>
                                        <li><c:out value="${otherBed}"/></li>
                                        <li><c:out value="${other.areaSqm}"/> m&sup2;</li>
                                    </ul>
                                    <p><c:out value="${fn:split(other.description, newLine)[0]}"/></p>
                                    <div class="vd-other-actions">
                                        <a class="vd-btn-solid" href="${otherBookUrl}">Check availability</a>
                                        <a class="vd-btn-outline" href="${otherUrl}">Read more</a>
                                    </div>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                    <c:if test="${fn:length(otherVillas) > 2}">
                        <button type="button" class="vd-arrow vd-arrow-prev" id="vdOthersPrev" aria-label="Previous villas">&#8249;</button>
                        <button type="button" class="vd-arrow vd-arrow-next" id="vdOthersNext" aria-label="Next villas">&#8250;</button>
                    </c:if>
                </div>
            </section>
        </c:if>
    </main>

    <script>
        (function () {
            // ---- Băng chuyền ảnh: hiển thị từng ảnh, nút điều hướng, bộ đếm và tự chuyển ảnh.
            var box = document.getElementById('villaCarousel');
            if (box) {
                var slides = box.querySelectorAll('.vd-carousel-slide');
                var counter = document.getElementById('vdCurrent');
                var at = 0;
                var timer = null;
                function show(i) {
                    at = (i + slides.length) % slides.length;
                    slides.forEach(function (el, n) { el.classList.toggle('is-active', n === at); });
                    if (counter) { counter.textContent = String(at + 1); }
                }
                function play() {
                    stop();
                    if (slides.length > 1) { timer = setInterval(function () { show(at + 1); }, 5000); }
                }
                function stop() { if (timer) { clearInterval(timer); timer = null; } }
                box.querySelectorAll('.vd-arrow').forEach(function (btn) {
                    btn.addEventListener('click', function () { show(at + Number(btn.dataset.dir)); play(); });
                });
                box.addEventListener('mouseenter', stop);
                box.addEventListener('mouseleave', play);
                play();
            }
        })();

        (function () {
            // ---- Danh mục gợi ý: hiển thị hai thẻ và cuộn từng thẻ bằng nút điều hướng.
            var track = document.getElementById('vdOthers');
            var prev = document.getElementById('vdOthersPrev');
            var next = document.getElementById('vdOthersNext');
            if (!track || !prev || !next) { return; }
            function step() {
                var card = track.querySelector('.vd-other');
                var gap = parseFloat(getComputedStyle(track).columnGap) || 0;
                return card ? card.getBoundingClientRect().width + gap : track.clientWidth;
            }
            prev.addEventListener('click', function () { track.scrollBy({ left: -step(), behavior: 'smooth' }); });
            next.addEventListener('click', function () { track.scrollBy({ left: step(), behavior: 'smooth' }); });
        })();
    </script>

    <%@ include file="/views/fragments/site-footer.jspf" %>
</div>
<%@ include file="/views/fragments/i18n-public-packs.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
