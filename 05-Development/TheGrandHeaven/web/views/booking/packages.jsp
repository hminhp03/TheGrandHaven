<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- UC06: packages được lấy từ retreat_package đang active; bộ lọc mục tiêu dựa package_goal,
     bộ lọc loại villa dựa package_villa_rate. JSP chỉ hiển thị tên/đặc tính và dẫn sang chi tiết gói.
     Giá áp dụng cụ thể phải đọc theo cặp package_id + villa_category_id, không chỉ từ total_price của gói. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Packages - The Grand Haven</title>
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

    <main class="pk-main">
        <section class="pk-banner">
            <img src="${pageContext.request.contextPath}/images/hero-image-7721.png" alt="The Grand Haven from above">
        </section>

        <section class="pk-intro">
            <p class="pk-eyebrow">Packages</p>
            <h1>A Sanctuary for Wellness &amp; Renewal</h1>
            <p>Discover thoughtfully curated retreats at The Grand Haven, a luxury tropical wellness resort designed for relaxation, reconnection, and holistic well-being. Surrounded by lush gardens and serene ocean views, our private-pool villas offer an intimate escape complemented by rejuvenating spa rituals, mindful yoga, nourishing cuisine, and restorative wellness experiences. From flexible villa stays to immersive wellness journeys, find your perfect escape to slow down, restore balance, and create meaningful moments in paradise.</p>
        </section>

        <c:if test="${not empty error}">
            <p class="vc-note pk-alert" role="alert"><c:out value="${error}"/></p>
        </c:if>

        <section class="pk-filter" aria-label="Filter packages">
            <form action="${pageContext.request.contextPath}/packages" method="get">
                <label>
                    <span>Goal</span>
                    <select name="goal" onchange="this.form.submit()">
                        <option value="">All goals</option>
                        <c:forEach var="goal" items="${goals}">
                            <option value="<c:out value='${goal}'/>" ${selectedGoal eq goal ? 'selected' : ''}><c:out value="${goal}"/></option>
                        </c:forEach>
                    </select>
                </label>
                <label>
                    <span>Villa</span>
                    <select name="villa" onchange="this.form.submit()">
                        <option value="">All villas</option>
                        <c:forEach var="villa" items="${villas}">
                            <option value="${villa.villaCategoryId}" ${selectedVilla == villa.villaCategoryId ? 'selected' : ''}><c:out value="${villa.categoryName}"/></option>
                        </c:forEach>
                    </select>
                </label>
                <label>
                    <span>Search</span>
                    <input type="search" name="keyword" maxlength="100" value="<c:out value='${keyword}'/>" placeholder="Package name">
                </label>
                <button type="submit" class="vl-btn vl-btn-primary">Apply</button>
                <c:if test="${not empty selectedGoal or not empty keyword or not empty selectedVilla}">
                    <a class="pk-clear" href="${pageContext.request.contextPath}/packages">Clear</a>
                </c:if>
            </form>
        </section>

        <c:forEach var="group" items="${['Villa Stay', 'Curated Retreat']}">
            <c:set var="shown" value="0"/>
            <c:forEach var="pkg" items="${packages}"><c:if test="${pkg.packageGroup == group}"><c:set var="shown" value="${shown + 1}"/></c:if></c:forEach>
            <c:if test="${shown > 0}">
                <section class="pk-section" aria-label="<c:out value='${group}'/> packages">
                    <div class="pk-section-head">
                        <h2><c:out value="${group == 'Villa Stay' ? 'Villa stay packages' : 'Villa-specific wellness retreats'}"/></h2>
                        <p><c:out value="${group == 'Villa Stay' ? 'Flexible stays in the villa of your choice.' : 'Three to five days, each designed for one villa.'}"/></p>
                    </div>
                    <div class="pk-grid">
                        <c:forEach var="pkg" items="${packages}">
                            <c:if test="${pkg.packageGroup == group}">
                                <c:url var="detailUrl" value="/packages/detail"><c:param name="id" value="${pkg.packageId}"/></c:url>
                                <c:url var="bookUrl" value="/booking/new"><c:param name="packageId" value="${pkg.packageId}"/></c:url>
                                <article class="pk-card">
                                    <a class="pk-photo" href="${detailUrl}" tabindex="-1" aria-hidden="true">
                                        <img src="${pageContext.request.contextPath}/${empty pkg.imagePath ? 'images/villa-image-7534.png' : pkg.imagePath}" alt="" loading="lazy">
                                    </a>
                                    <div class="pk-body">
                                        <p class="pk-kicker"><c:out value="${pkg.packageType == 'Villa Signature Retreat' ? 'Villa signature retreat' : pkg.wellnessCategory}"/></p>
                                        <h3><a href="${detailUrl}"><c:out value="${pkg.packageName}"/></a></h3>
                                        <p class="pk-meta">
                                            <c:choose>
                                                <c:when test="${pkg.perStay}"><c:out value="${pkg.durationDays + 1}"/> days / <c:out value="${pkg.durationDays}"/> nights</c:when>
                                                <c:otherwise>Flexible stay<c:if test="${pkg.durationDays > 1}"> &middot; minimum <c:out value="${pkg.durationDays}"/> nights</c:if></c:otherwise>
                                            </c:choose>
                                        </p>
                                        <p class="pk-excerpt"><c:out value="${pkg.description}"/></p>
                                        <c:if test="${not empty pkg.spaPrivilege}"><p class="pk-spa"><strong>Spa</strong> &middot; <c:out value="${pkg.spaPrivilege}"/></p></c:if>
                                        <p class="pk-villas">
                                            <c:choose>
                                                <c:when test="${fn:length(packageVillas[pkg.packageId]) > 1}">Available in every villa</c:when>
                                                <c:otherwise>Available in <c:out value="${packageVillas[pkg.packageId][0]}"/></c:otherwise>
                                            </c:choose>
                                        </p>
                                        <div class="pk-actions">
                                            <a class="vl-btn vl-btn-primary" href="${bookUrl}">Book now</a>
                                            <a class="vl-btn" href="${detailUrl}">Read more</a>
                                        </div>
                                    </div>
                                </article>
                            </c:if>
                        </c:forEach>
                    </div>
                </section>
            </c:if>
        </c:forEach>

        <c:if test="${empty packages and empty error}">
            <p class="pk-empty">No package matches your search. <a class="pk-clear" href="${pageContext.request.contextPath}/packages">Show all packages</a></p>
        </c:if>
    </main>

    <%@ include file="/views/fragments/site-footer.jspf" %>
</div>
<%@ include file="/views/fragments/i18n-public-packs.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
