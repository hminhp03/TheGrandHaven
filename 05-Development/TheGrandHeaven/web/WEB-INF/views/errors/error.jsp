<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Shared branded error page for 400 / 404 / 405 / 500 (web.xml). Shows only the status code and a fixed message:
     never the exception, stack trace or the request that failed. Language follows the session (EN by default). --%>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="vi" value="${sessionScope.lang eq 'vi'}"/>
<!DOCTYPE html>
<html lang="${vi ? 'vi' : 'en'}">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <meta name="robots" content="noindex"/>
    <title>
        <c:choose>
            <c:when test="${status == 404}">${vi ? 'Không tìm thấy trang' : 'Page not found'}</c:when>
            <c:when test="${status == 400}">${vi ? 'Yêu cầu không hợp lệ' : 'Invalid request'}</c:when>
            <c:when test="${status == 405}">${vi ? 'Thao tác không được hỗ trợ' : 'Action not allowed'}</c:when>
            <c:otherwise>${vi ? 'Đã xảy ra lỗi' : 'Something went wrong'}</c:otherwise>
        </c:choose>
        &middot; The Grand Haven
    </title>
    <style>
        body { margin: 0; padding: 24px; background: #faf8f5; color: #1b211d; font-family: Arial, sans-serif; }
        main { max-width: 600px; margin: 12vh auto; padding: 32px; background: white; border: 1px solid #e4dfd5; border-radius: 12px; }
        h1 { font-size: 25px; color: #2c4a3e; }
        p { line-height: 1.7; }
        .brand { color: #716c50; letter-spacing: .08em; text-transform: uppercase; font-size: 13px; margin: 0; }
        nav { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 24px; }
        a { padding: 12px 16px; border-radius: 6px; background: #2c4a3e; color: white; text-decoration: none; }
        a.secondary { background: #ece9e3; color: #1b211d; }
    </style>
</head>
<body>
<main>
    <p class="brand">The Grand Haven &middot; <c:out value="${empty status ? 'Error' : status}"/></p>
    <c:choose>
        <c:when test="${status == 404}">
            <h1>${vi ? 'Không tìm thấy trang này' : 'We could not find that page'}</h1>
            <p>${vi ? 'Đường dẫn có thể đã thay đổi hoặc không còn tồn tại.' : 'The link may have changed or no longer exists.'}</p>
        </c:when>
        <c:when test="${status == 400}">
            <h1>${vi ? 'Yêu cầu không hợp lệ' : 'That request was not valid'}</h1>
            <p>${vi ? 'Thông tin gửi lên bị thiếu hoặc sai định dạng. Hãy quay lại và thử lại.' : 'Some of the details sent were missing or in the wrong format. Please go back and try again.'}</p>
        </c:when>
        <c:when test="${status == 405}">
            <h1>${vi ? 'Thao tác này không được hỗ trợ' : 'That action is not supported here'}</h1>
            <p>${vi ? 'Hãy mở trang từ menu của website thay vì gõ trực tiếp đường dẫn.' : 'Please open the page from the website menu instead of typing the address directly.'}</p>
        </c:when>
        <c:otherwise>
            <h1>${vi ? 'Đã xảy ra lỗi' : 'Something went wrong'}</h1>
            <p>${vi ? 'Hệ thống chưa xử lý được yêu cầu của bạn. Vui lòng thử lại sau ít phút.' : 'We could not complete your request. Please try again in a few minutes.'}</p>
        </c:otherwise>
    </c:choose>
    <nav aria-label="${vi ? 'Các trang có thể truy cập' : 'Where to go next'}">
        <a href="${pageContext.request.contextPath}/">${vi ? 'Trang chủ' : 'Home'}</a>
        <c:if test="${empty sessionScope.accountId}">
            <a class="secondary" href="${pageContext.request.contextPath}/auth/login">${vi ? 'Đăng nhập' : 'Sign in'}</a>
        </c:if>
    </nav>
</main>
</body>
</html>
