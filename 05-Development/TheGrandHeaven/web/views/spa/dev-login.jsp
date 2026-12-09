<%-- Trang ĐĂNG NHẬP THỬ của Module 3 — chỉ khi web.xml có spa.devLogin.enabled = true. XOÁ khi merge. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['dev.title']}</title>
</head>
<body class="gh-spa">
<div class="gh-devbar">${L['dev.bar']}</div>
<div class="gh-container gh-lang-float"><%@ include file="/views/spa/includes/lang.jspf" %></div>
<main class="gh-main" id="main">
  <div class="gh-container" style="max-width:920px">
    <section class="gh-section">
      <p class="gh-eyebrow">Module 3 · Spa &amp; Therapy</p>
      <h1 class="gh-h1">${L['dev.heading']}</h1>
      <p class="gh-lead gh-muted">${L['dev.lead']}</p>
      <c:if test="${dbError}">
        <div class="gh-alert gh-alert--error" role="alert"><span class="gh-alert__icon">!</span>
          <p>${L['dev.dbError']}</p></div>
      </c:if>
      <div class="gh-accounts" style="margin-top:24px">
        <c:forEach items="${accounts}" var="a">
          <form method="post" action="${ctx}/spa-dev/login" style="margin:0">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="accountId" value="${a.accountId()}">
            <button class="gh-account" type="submit">
              <span class="gh-user__avatar" aria-hidden="true"><c:out value="${a.fullName().substring(0,1)}"/></span>
              <span><strong><c:out value="${a.fullName()}"/></strong><br>
                <span class="gh-small gh-muted"><c:out value="${a.roleName()}"/> · <c:out value="${a.email()}"/></span></span>
            </button>
          </form>
        </c:forEach>
      </div>
      <p style="margin-top:28px"><a class="gh-link" href="${ctx}/spa-services">${L['dev.publicLink']}</a></p>
    </section>
  </div>
</main>
</body>
</html>
