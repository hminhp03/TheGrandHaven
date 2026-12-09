<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Trang lỗi dùng chung cho wizard booking; chỉ hiển thị thông báo đã được Controller gắn vào request. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Booking unavailable - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>
    <main class="bk-main">
        <section class="booking-intro">
            <p class="booking-eyebrow">BOOKING</p>
            <h1>We could not complete this step</h1>
        </section>
        <div class="bk-alert" role="alert"><c:out value="${error}"/></div>
        <div class="booking-actions">
            <a class="booking-button booking-button-primary" href="${pageContext.request.contextPath}/booking/new">Start a new search</a>
            <a class="booking-button booking-button-secondary" href="${pageContext.request.contextPath}/packages">Browse retreats</a>
        </div>
    </main>
    <%@ include file="fragments/booking-bottom.jspf" %>
</body>
</html>
