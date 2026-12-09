<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>Không có quyền truy cập — The Grand Haven</title>
    <style>
        body { margin: 0; padding: 24px; background: #faf8f5; color: #1b211d; font-family: Arial, sans-serif; }
        main { max-width: 600px; margin: 12vh auto; padding: 32px; background: white; border: 1px solid #e4dfd5; border-radius: 12px; }
        h1 { font-size: 25px; color: #2c4a3e; }
        p { line-height: 1.7; }
        nav { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 24px; }
        a { padding: 12px 16px; border-radius: 6px; background: #2c4a3e; color: white; text-decoration: none; }
        a.secondary { background: #ece9e3; color: #1b211d; }
    </style>
</head>
<body>
<main>
    <p>The Grand Haven · 403</p>
    <h1>Không có quyền truy cập trang này</h1>
    <c:choose>
        <c:when test="${not empty requiredCheckoutRole}">
            <p>Trang này dành cho
                <strong><c:choose>
                    <c:when test="${requiredCheckoutRole eq 'Admin'}">Quản lý (Admin)</c:when>
                    <c:when test="${requiredCheckoutRole eq 'Guest'}">Khách hàng (Guest)</c:when>
                    <c:otherwise>Lễ tân (Receptionist)</c:otherwise>
                </c:choose></strong>.
                Vai trò hiện tại của bạn: <strong><c:out value="${sessionScope.role}"/></strong>.
            </p>
        </c:when>
        <c:when test="${not empty requestScope['jakarta.servlet.error.message']}">
            <p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
        </c:when>
        <c:otherwise>
            <p>Yêu cầu chưa được cho phép hoặc phiên xác nhận đã hết hạn. Hãy quay lại trang phù hợp với tài khoản và tải lại trước khi thao tác.</p>
        </c:otherwise>
    </c:choose>
    <nav aria-label="Các trang có thể truy cập">
        <c:choose>
            <c:when test="${not empty sessionScope.accountId and sessionScope.role eq 'Receptionist'}">
                <a href="${pageContext.request.contextPath}/checkout/invoice">Về trang Checkout</a>
            </c:when>
            <c:when test="${not empty sessionScope.accountId and sessionScope.role eq 'Admin'}">
                <a href="${pageContext.request.contextPath}/admin/analytics/revenue">Về trang Doanh thu</a>
            </c:when>
            <c:when test="${not empty sessionScope.accountId and sessionScope.role eq 'Guest'}">
                <a href="${pageContext.request.contextPath}/guest/reviews/new">Về trang Đánh giá</a>
            </c:when>
        </c:choose>
        <a class="secondary" href="${pageContext.request.contextPath}/">Trang chủ</a>
        <a class="secondary" href="${pageContext.request.contextPath}/auth/login">Đăng nhập tài khoản khác</a>
    </nav>
</main>
</body>
</html>
