<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC06: detail gồm retreat_package và các dòng package_villa_rate ghép với villa_category/booking info.
     Mỗi dòng thể hiện một loại villa mà gói được bán; giá hiển thị đã được Service áp dụng thuế/phí.
     Nút đặt truyền package_id và villa_category_id vào wizard UC07 để Service kiểm tra lại khi tạo booking. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${retreatPackage.packageName}"/> - The Grand Haven</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%@ include file="/views/fragments/site-chrome-style.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<div class="site-page">
    <%@ include file="/views/fragments/site-header.jspf" %>

    <c:set var="pkg" value="${detail.pkg}"/>
    <c:url var="bookUrl" value="/booking/new"><c:param name="packageId" value="${pkg.packageId}"/></c:url>
    <c:set var="unit" value="${pkg.perStay ? 'per stay' : 'per night'}"/>

    <main class="pk-main">
        <section class="pk-article-head">
            <p class="pk-eyebrow"><a href="${pageContext.request.contextPath}/packages">Packages</a></p>
            <h1><c:out value="${pkg.packageName}"/></h1>
            <p class="pk-article-meta">
                <c:if test="${not empty detail.publishedDateText}"><c:out value="${detail.publishedDateText}"/> &middot; </c:if><c:out value="${pkg.packageType}"/>
                <c:if test="${pkg.perStay}"> &middot; <c:out value="${pkg.durationDays + 1}"/> days / <c:out value="${pkg.durationDays}"/> nights</c:if>
            </p>
        </section>

        <section class="pk-feature">
            <img src="${pageContext.request.contextPath}/${empty pkg.imagePath ? 'images/villa-image-7534.png' : pkg.imagePath}" alt="<c:out value='${pkg.packageName}'/>">
        </section>

        <div class="pk-layout">
            <article class="pk-article">
                <c:forEach var="line" items="${detail.descriptionLines}"><p class="pk-lede"><c:out value="${line}"/></p></c:forEach>

                <c:if test="${not empty detail.startingNetPrice}">
                    <p class="pk-startline">Starting from <strong><fmt:formatNumber value="${detail.startingNetPrice}" pattern="#,##0"/> VNĐ</strong> net
                        per villa <c:out value="${unit}"/><c:if test="${pkg.perStay}"> (<c:out value="${pkg.durationDays}"/> nights)</c:if>
                        <small>(<fmt:formatNumber value="${detail.startingPrice}" pattern="#,##0"/> VNĐ including <c:out value="${detail.taxLabel}"/>% tax and <c:out value="${detail.serviceChargeLabel}"/>% service charge)</small></p>
                </c:if>
                <c:forEach var="line" items="${detail.noteLines}"><p class="pk-note-line"><c:out value="${line}"/></p></c:forEach>

                <c:if test="${not empty detail.includeLines}">
                    <h2>Includes</h2>
                    <ul class="pk-list"><c:forEach var="line" items="${detail.includeLines}"><li><c:out value="${line}"/></li></c:forEach></ul>
                </c:if>

                <c:if test="${pkg.perStay and not empty pkg.yourVillaText}">
                    <h2>Your Villa</h2>
                    <p class="pk-lede"><c:out value="${pkg.yourVillaText}"/></p>
                    <ul class="pk-list"><c:forEach var="line" items="${detail.yourVillaLines}"><li><c:out value="${line}"/></li></c:forEach></ul>
                </c:if>

                <h2><c:out value="${pkg.perStay ? 'Rate' : 'Rates by Villa'}"/></h2>
                <c:set var="showOccupancy" value="${pkg.perStay or pkg.basePackage}"/>
                <c:set var="showPrivileges" value="${not pkg.perStay and not pkg.basePackage}"/>
                <div class="pk-table-wrap">
                    <table class="pk-table">
                        <thead>
                            <tr>
                                <th>Villa</th><th>Size</th>
                                <c:if test="${showOccupancy}"><th>Standard occupancy</th></c:if>
                                <th>Rate (VND / villa / <c:out value="${pkg.perStay ? 'stay' : 'night'}"/>)</th>
                                <th>Price you pay<small>incl. <c:out value="${detail.taxLabel}"/>% tax &amp; <c:out value="${detail.serviceChargeLabel}"/>% service</small></th>
                                <c:if test="${showPrivileges}"><th>Package privileges per night</th></c:if>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${detail.villas}">
                                <tr>
                                    <td><c:out value="${row.villaName}"/></td>
                                    <td><c:out value="${row.areaSqm}"/> m&sup2;</td>
                                    <c:if test="${showOccupancy}"><td><c:out value="${row.occupancyText}"/></td></c:if>
                                    <td><fmt:formatNumber value="${row.netPrice}" pattern="#,##0"/></td>
                                    <td><strong><fmt:formatNumber value="${row.grossPrice}" pattern="#,##0"/> VNĐ</strong></td>
                                    <c:if test="${showPrivileges}"><td><c:out value="${row.privilegeSummary}"/></td></c:if>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <c:if test="${not empty pkg.rateNote}"><p class="pk-small"><c:out value="${pkg.rateNote}"/></p></c:if>

                <c:if test="${not empty detail.serviceLines and not pkg.perStay}">
                    <h2>Package Privileges</h2>
                    <c:if test="${not empty pkg.privilegesNote}"><p class="pk-small"><c:out value="${pkg.privilegesNote}"/></p></c:if>
                    <ul class="pk-list"><c:forEach var="line" items="${detail.serviceLines}"><li><c:out value="${line}"/></li></c:forEach></ul>
                </c:if>

                <c:if test="${not pkg.perStay}">
                <h2>Villa Privileges</h2>
                <div class="pk-table-wrap">
                    <table class="pk-table">
                        <thead><tr><th>Villa</th><th>Villa benefits, included under every package</th></tr></thead>
                        <tbody>
                            <c:forEach var="row" items="${detail.villas}">
                                <tr>
                                    <td><c:out value="${row.villaName}"/></td>
                                    <td><c:forEach var="item" items="${row.villaBenefits}" varStatus="st"><c:if test="${not st.first}">; </c:if><c:out value="${item}"/></c:forEach></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                </c:if>

                <c:if test="${not empty detail.mealLines}">
                    <h2>Your Daily Meals</h2>
                    <ul class="pk-list"><c:forEach var="line" items="${detail.mealLines}"><li><c:out value="${line}"/></li></c:forEach></ul>
                </c:if>

                <c:if test="${not empty detail.termLines}">
                    <h2>Terms &amp; Conditions</h2>
                    <ul class="pk-list"><c:forEach var="line" items="${detail.termLines}"><li><c:out value="${line}"/></li></c:forEach></ul>
                </c:if>

                <p class="pk-book"><a class="vl-btn vl-btn-primary pk-book-btn" href="${bookUrl}">Book now</a></p>
            </article>

            <aside class="pk-side" aria-label="Other packages">
                <h2>Offer for you</h2>
                <c:forEach var="other" items="${otherPackages}">
                    <c:url var="otherUrl" value="/packages/detail"><c:param name="id" value="${other.packageId}"/></c:url>
                    <a class="pk-side-item" href="${otherUrl}">
                        <img src="${pageContext.request.contextPath}/${empty other.imagePath ? 'images/villa-image-7534.png' : other.imagePath}" alt="" loading="lazy">
                        <span><strong><c:out value="${other.packageName}"/></strong><small>Read more</small></span>
                    </a>
                </c:forEach>
                <a class="vl-btn pk-side-all" href="${pageContext.request.contextPath}/packages">All packages</a>
            </aside>
        </div>
    </main>

    <%@ include file="/views/fragments/site-footer.jspf" %>
</div>
<%@ include file="/views/fragments/i18n-public-packs.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
</body>
</html>
