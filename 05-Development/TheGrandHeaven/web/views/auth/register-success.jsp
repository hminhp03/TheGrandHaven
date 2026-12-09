<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
  register-success.jsp — Trang thông báo đã tiếp nhận đăng ký
  Module 1 · UC01 · Actor: Khách
  Dữ liệu nhận từ RegisterServlet: account (dùng email) và continueTo (đường dẫn tiếp tục tùy chọn).
  Trang hướng dẫn khách kiểm tra email và xác minh tài khoản; chưa tự đăng nhập.
--%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
        <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Đăng ký thành công - The Grand Haven</title>
                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
        <%-- [GIAO DIỆN] Kiểu dáng thẻ xác nhận, biểu tượng, email và nút quay về đăng nhập. --%>
        <style>
            * {
                box-sizing:border-box;
            }
            body {
                min-height:100vh;
                margin:0;
                display:grid;
                place-items:center;
                padding:40px 20px;
                background:#faf9f6;
                color:#1b211d;
                font-family:Inter,Arial,sans-serif;
            }
            .verification-card {
                width:min(100%, 510px);
                min-height:610px;
                padding:58px 40px 48px;
                border:1px solid #e6e1d6;
                border-radius:14px;
                background:#fff;
                text-align:center;
            }
            .verification-icon {
                position:relative;
                display:grid;
                place-items:center;
                width:76px;
                height:76px;
                margin:0 auto 30px;
                border-radius:50%;
                background:#f1eee5;
                color:#716c50;
            }
            .verification-icon > svg {
                width:32px;
                height:32px;
                fill:none;
                stroke:currentColor;
                stroke-width:1.8;
                stroke-linecap:round;
                stroke-linejoin:round;
            }
            .verification-check {
                position:absolute;
                right:-3px;
                bottom:4px;
                display:grid;
                place-items:center;
                width:25px;
                height:25px;
                border:2px solid #fff;
                border-radius:50%;
                background:#817b59;
                color:#fff;
            }
            .verification-check svg {
                width:14px;
                height:14px;
                fill:none;
                stroke:currentColor;
                stroke-width:2.4;
                stroke-linecap:round;
                stroke-linejoin:round;
            }
            h1 {
                margin:0 0 20px;
                color:#716c50;
                font-size:28px;
                line-height:1.25;
                font-weight:700;
                letter-spacing:-.5px;
            }
            .intro {
                margin:0 0 22px;
                color:#8c897f;
                font-size:15px;
                line-height:1.6;
            }
            .email-box {
                display:flex;
                align-items:center;
                justify-content:center;
                gap:12px;
                width:fit-content;
                max-width:100%;
                margin:0 auto 24px;
                padding:14px 20px;
                border:1px solid #e5e0d6;
                border-radius:9px;
                color:#1b211d;
                font-size:15px;
                font-weight:700;
                line-height:1.25;
                overflow-wrap:anywhere;
            }
            .email-box svg {
                flex:0 0 18px;
                width:18px;
                height:18px;
                fill:none;
                stroke:#817b59;
                stroke-width:1.8;
                stroke-linecap:round;
                stroke-linejoin:round;
            }
            .instructions {
                margin:0 auto 30px;
                max-width:420px;
                color:#8c897f;
                font-size:15px;
                line-height:1.65;
                text-align:left;
            }
            .instructions strong {
                color:#1b211d;
                font-weight:700;
            }
            .notice {
                display:flex;
                align-items:flex-start;
                gap:15px;
                margin:0 10px 34px;
                padding:20px 22px;
                border:1px solid #e6e1d6;
                border-radius:10px;
                background:#f3efe4;
                color:#817b59;
                font-size:14px;
                line-height:1.55;
                text-align:left;
            }
            .notice svg {
                flex:0 0 22px;
                width:22px;
                height:22px;
                margin-top:1px;
                fill:none;
                stroke:#817b59;
                stroke-width:1.8;
                stroke-linecap:round;
                stroke-linejoin:round;
            }
            .notice strong {
                color:#1b211d;
                font-weight:700;
            }
            .login-button {
                display:flex;
                align-items:center;
                justify-content:center;
                width:100%;
                min-height:56px;
                border-radius:8px;
                background:#716c50;
                color:#fff;
                text-decoration:none;
                font-size:15px;
                font-weight:700;
                transition:background .2s ease;
            }
            .login-button:hover {
                background:#5e593f;
            }
            @media (max-width:560px) {
                body {
                    padding:20px 14px;
                }
                .verification-card {
                    min-height:0;
                    padding:42px 24px 30px;
                }
                .notice {
                    margin-right:0;
                    margin-left:0;
                }
                .email-box {
                    padding:13px 14px;
                    font-size:14px;
                }
            }
        </style>
        <%-- Hiệu ứng chuyển động dùng chung cho trang xác minh. --%>
        <%@ include file="/views/fragments/site-motion.jspf" %>
        </head>
        <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
        <%-- [NỘI DUNG] Báo đã gửi liên kết xác minh, hiển thị email và thời hạn liên kết. --%>
        <main class="verification-card" aria-labelledby="verificationTitle">
                        <div class="verification-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="m3 7 9 6 9-6"/></svg>
                <span class="verification-check"><svg viewBox="0 0 24 24"><path d="m5 12 4 4L19 6"/></svg></span>
                        </div>
                        <h1 id="verificationTitle">Kiểm tra email của bạn!</h1>
                        <p class="intro">Chúng tôi đã gửi một đường link xác thực đến email:</p>
            <%-- c:out escape email trước khi hiển thị để tránh chèn HTML không an toàn. --%>
            <p class="email-box"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="m3 7 9 6 9-6"/></svg><c:out value="${account.email}"/></p>
                        <p class="instructions">Vui lòng mở hộp thư và bấm vào nút <strong>“Xác Thực Tài Khoản”</strong> trong email để kích hoạt tài khoản của bạn.</p>
                        <div class="notice"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg><span>Nếu không thấy email, hãy kiểm tra mục <strong>Thư rác (Spam)</strong>. Link xác thực sẽ hết hạn sau <strong>16 phút</strong>.</span></div>
                <%-- Giữ tham số continue khi quay về đăng nhập, nếu Servlet đã cung cấp giá trị hợp lệ. --%>
                <c:url var="loginUrl" value="/auth/login"><c:if test="${not empty continueTo}"><c:param name="continue" value="${continueTo}"/></c:if></c:url>
                        <a class="login-button" href="${loginUrl}">Về trang đăng nhập</a>
        <%-- Bắt đầu vùng nội dung chính của trang. --%>
        </main>
        <%-- Nạp bản dịch cho nội dung xác thực và các thành phần chung. --%>
        <script src="${pageContext.request.contextPath}/assets/js/i18n-auth.js?v=20261103-auth-1"></script>
                <script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261030-utf8-all"></script>
        </body>
</html>
