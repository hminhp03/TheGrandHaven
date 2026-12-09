<%-- Trang lỗi chung của Module 3. Dữ liệu: errorCode, errorMessage, errorStatus. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['errorPage.title']} · The Grand Haven</title>
</head>
<body class="gh-spa">
<%@ include file="/views/spa/includes/header.jspf" %>
<main class="gh-main" id="main">
  <div class="gh-container">
    <section class="gh-confirm">
      <div class="gh-confirm__icon" style="background:var(--gh-danger-bg);color:var(--gh-danger)" aria-hidden="true">!</div>
      <p class="gh-eyebrow" style="color:var(--gh-olive)">${L.f('errorPage.status', errorStatus)}<c:if test="${errorCode != 'CSRF'}"> · <c:out value="${errorCode}"/></c:if></p>
      <h1 class="gh-h1">${L['errorPage.heading']}</h1>
      <p class="gh-lead gh-muted" style="margin:0 auto"><c:out value="${errorMessage}"/></p>
      <div class="gh-actions">
        <a class="gh-btn" href="javascript:history.back()">${L['errorPage.back']}</a>
        <a class="gh-btn gh-btn--outline" href="${pageContext.request.contextPath}/spa-services">${L['errorPage.services']}</a>
      </div>
    </section>
  </div>
</main>
<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
