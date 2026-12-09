<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC06: danh sách được VillaService dựng từ villa_category đang active, kèm ảnh/tiện nghi quan hệ.
     Đây là catalog giới thiệu, không giữ tồn kho theo ngày; tình trạng còn suất chỉ được tính trong wizard UC07.
     Liên kết chi tiết dùng villa_category_id, không phải villa_id của từng phòng vật lý. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Villa collection - The Grand Haven</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%@ include file="/views/fragments/site-chrome-style.jspf" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/catalog-intro.css?v=20261103-1">
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<div class="site-page">
    <%@ include file="/views/fragments/site-header.jspf" %>

    <main class="vl-main">
        <section class="vl-banner">
            <img src="${pageContext.request.contextPath}/images/hero-image-7515.png" alt="Private villas among tropical greenery">
        </section>

        <section class="vl-intro">
            <p class="vl-eyebrow">Accommodation</p>
            <h1>A private tropical sanctuary of timeless luxury</h1>
            <p>Discover a world of refined comfort at The Grand Haven, where six distinctive villa collections bring together tropical beauty, classical elegance, and exceptional privacy. From intimate garden hideaways and private pool wellness villas to spacious oceanfront residences and our exclusive Presidential Royal Villa, each retreat is thoughtfully designed to create a memorable stay for couples, families, and distinguished guests.</p>
            <p>Surrounded by lush tropical gardens or overlooking breathtaking ocean views, our villas feature elegant bedrooms, private swimming pools, inviting indoor and outdoor living spaces, and carefully curated amenities. Whether you seek a peaceful wellness escape, a luxurious family retreat, or an extraordinary private estate with personalized butler and concierge services, The Grand Haven offers an accommodation experience tailored to your style of travel.</p>
            <p>Unwind beside your private pool, enjoy the serenity of your own garden, or take in the ocean breeze from a sunlit terrace. With signature dining, spa and wellness experiences, and personalized services available throughout the resort, every stay invites you to slow down, reconnect, and experience tropical luxury at its finest.</p>
        </section>

        <section class="vl-list" id="villaCollection" aria-label="Villas">
            <c:if test="${not empty error}">
                <p class="vc-note" role="alert"><c:out value="${error}"/></p>
            </c:if>

            <c:forEach var="category" items="${categories}" varStatus="status">
                <c:set var="cardImage" value="${empty category.imagePath ? 'images/villa-image-7534.png' : category.imagePath}"/>
                <c:set var="freeVillas" value="${catalog.availability[category.villaCategoryId]}"/>
                <c:url var="villaDetailUrl" value="/villas/detail">
                    <c:param name="id" value="${category.villaCategoryId}"/>
                </c:url>
                <c:url var="bookingUrl" value="/booking/new">
                    <c:param name="villaCategoryId" value="${category.villaCategoryId}"/>
                    <c:if test="${not empty checkIn}">
                        <c:param name="checkIn" value="${checkIn}"/>
                        <c:param name="checkOut" value="${checkOut}"/>
                    </c:if>
                </c:url>
                <article class="vl-card">
                    <a class="vl-photo" href="${villaDetailUrl}" tabindex="-1" aria-hidden="true">
                        <img src="${pageContext.request.contextPath}/${cardImage}" alt="<c:out value='${category.categoryName}'/>" loading="lazy">
                    </a>
                    <div class="vl-body">
                        <h2><a href="${villaDetailUrl}"><c:out value="${category.categoryName}"/></a></h2>
                        <ul class="vl-facts">
                            <li><c:out value="${category.areaSqm}"/> m&sup2;</li>
                            <li><c:out value="${category.bedroomCount} ${category.bedroomCount == 1 ? 'bedroom' : 'bedrooms'}"/></li>
                            <li><c:out value="Max ${category.maxOccupancy} ${category.maxOccupancy == 1 ? 'guest' : 'guests'}"/></li>
                        </ul>
                        <p class="vl-desc"><c:out value="${category.description}"/></p>
                        <p class="vl-price">From <strong><fmt:formatNumber value="${category.grossPricePerNight}" pattern="#,##0"/> VNĐ</strong> / night <small>incl. taxes &amp; fees</small></p>
                        <c:if test="${catalog.availabilityKnown}">
                            <p class="vl-stock">
                                <c:choose>
                                    <c:when test="${not empty freeVillas and freeVillas > 0}">
                                        <span class="vc-badge is-free"><c:out value="${freeVillas}"/> of <c:out value="${catalog.villaCounts[category.villaCategoryId]}"/> villas free for your dates</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="vc-badge is-full">Fully booked for your dates</span>
                                    </c:otherwise>
                                </c:choose>
                            </p>
                        </c:if>
                        <div class="vl-actions">
                            <a class="vl-btn vl-btn-primary" href="${bookingUrl}"><c:out value="${empty checkIn ? 'Check availability' : 'Book now'}"/></a>
                            <a class="vl-btn" href="${villaDetailUrl}">View details</a>
                        </div>
                    </div>
                </article>
            </c:forEach>

            <c:if test="${empty categories and empty error}">
                <div class="vc-empty">
                    <c:choose>
                        <c:when test="${criteria.filtered or onlyAvailable}">
                            <p>No villa matches these filters.</p>
                            <p><a class="vc-clear" href="${pageContext.request.contextPath}/villas#villaCollection">Clear all filters</a></p>
                        </c:when>
                        <c:otherwise>
                            <p>No villa categories are currently available. Please check back soon or contact our stay team.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </section>
    </main>

    <%@ include file="/views/fragments/site-footer.jspf" %>
</div>
<%@ include file="/views/fragments/i18n-public-packs.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
