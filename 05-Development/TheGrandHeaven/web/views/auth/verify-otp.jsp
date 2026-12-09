<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  verify-otp.jsp — Giao diện nhập mã xác minh email.
  Module 1 · View; hiển thị error/message và gửi mã OTP đến VerifyOtpServlet.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="en">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta charset="UTF-8">
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta name="description" content="Exported from Figma">
  <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
  <title>Verify Email - The Grand Haven</title>

  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;700&family=Raleway:wght@400;700&display=swap" rel="stylesheet">
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">

  <style>

    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; padding: 0; background: rgba(250, 249, 246, 1); }
    p { margin: 0; }
    a { color: inherit; text-decoration: none; }

    .verify-page { padding: 0 !important; }


    .navigation-7907 { min-height: 84px; }
    .wordmark-7908 .text-7910 { margin-top: -2px; }


    .body-content-7921 { align-items: center; justify-content: flex-start; }
    .copy-7922 { width: 500px; flex: none; }
    .text-7923 { line-height: 56px; }
    .login-panel-7926 { width: 520px; flex: none; }
    .form-fields-7930 { width: 100%; align-items: stretch; }
    .form-fields-7930 > * { width: 100%; }
    .node-7931, .primary-button-7945, .join-prompt-7947 { width: 100%; }


    .input-box-7933 { position: relative; height: 41px; padding: 0; }
    .figma-input {
      position: absolute; top: 0; left: 0; width: 100%; height: 100%;
      border: none; background: transparent; outline: none;
      font-family: 'Inter', sans-serif; font-size: 14px; color: #1B211D; padding: 0 16px;
    }
    .figma-input::placeholder { color: #8C897F; opacity: 1; }

    .primary-button-7945 { border: none; cursor: pointer; }


    .footer-7959 { align-items: stretch; }
    .footer-main-7960 { display: grid; grid-template-columns: 427px 306px 307px 1fr; padding-bottom: 44px; }
    .contact-7989 { max-width: 240px; }
    .social-link-7965, .social-link-7968, .social-link-7971, .social-link-7974 { width: 36px; height: 36px; }
    .contact-symbol-7966, .contact-symbol-7969, .contact-symbol-7972, .contact-symbol-7975,
    .contact-symbol-7992, .contact-symbol-7996, .contact-symbol-8000, .contact-symbol-8005, .contact-symbol-8009 { display: flex; }
    .divider-8012 { width: 100%; height: 1px; margin-bottom: 46px; }

    @media (max-width: 1100px) {
      .body-content-7921 { flex-direction: column; padding: 32px 16px; }
      .copy-7922, .login-panel-7926 { width: 100%; }
      .footer-main-7960 { grid-template-columns: 1fr 1fr; row-gap: 32px; }
    }
  </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="verify-page">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="navigation-7907">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="wordmark-7908">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7909"><span class="text-rgb-113-108-80">The Grand Haven</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7910"><span class="text-rgb-140-137-127">PRIVATE ISLAND RETREAT</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="primary-links-7911">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7912"><span class="text-rgb-27-33-29">Home</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7913"><span class="text-rgb-27-33-29">Villas</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7914"><span class="text-rgb-27-33-29">Dining</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7915"><span class="text-rgb-27-33-29">Spa</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7916"><span class="text-rgb-27-33-29">Experiences</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="guest-actions-7917">
<%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
<a href="${pageContext.request.contextPath}/packages" style="text-decoration:none;">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="action-7918">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7919"><span class="text-white" style="color: #ffffff !important; font-weight: 700 !important; font-size: 13px !important; letter-spacing: 1px !important; text-transform: uppercase !important;">CHECK AVAILABILITY</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
</a>
<%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
<c:set var="currentLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7920 text-8036" data-lang-toggle style="cursor:pointer; user-select:none;"><span class="text-rgb-27-33-29" data-i18n="nav.lang_toggle">${currentLang == 'vi' ? 'EN' : 'VIE'}</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="body-content-7921">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="copy-7922">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7923"><span class="text-rgb-113-108-80">A quieter world, held just for you.</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7924"><span class="text-rgb-140-137-127">Secluded beachfront pavilions, botanical spa therapies and private dining tailored entirely to the unhurried rhythm of your island stay.</span></p>
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/island-retreat-image-7925.png" class="island-retreat-image-7925" alt="island-retreat-image" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Gửi mã OTP khách nhập đến Servlet để xác minh. --%>
<form class="login-panel-7926" action="${pageContext.request.contextPath}/auth/verify-otp" method="POST">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="login-heading-7927">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7928"><span class="text-rgb-113-108-80">Verify Email</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7929" style="margin-top: 8px; line-height: 1.5;"><span class="text-rgb-140-137-127">We've sent a 6-digit verification code to your email (<c:out value="${sessionScope.pendingVerifyEmail}"/>). Please enter it below.</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>

<%-- Hiển thị lỗi hoặc thông báo do Controller chuyển sang request. --%>
<c:if test="${not empty error}">
    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
    <p style="color: #C0392B; margin-bottom: 16px; font-size: 14px;"><c:out value="${error}" /></p>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
</c:if>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${not empty message}">
    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
    <p style="color: #2d6a4f; margin-bottom: 16px; font-size: 14px;"><c:out value="${message}" /></p>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
</c:if>

<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="form-fields-7930">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="node-7931">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7932"><span class="text-rgb-27-33-29">6-Digit Code </span><span class="text-rgb-255-56-60">*</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="input-box-7933">
<%-- Ô nhập mã OTP; giới hạn tối đa sáu ký tự. --%>
<input type="text" name="otp" required placeholder="123456" maxlength="6" class="figma-input" style="letter-spacing: 8px; font-size: 18px; text-align: center; font-weight: 600;">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
<button type="submit" class="primary-button-7945" style="border:none; padding:0; width:100%; cursor:pointer; margin-top: 24px;">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7946"><span class="text-white">Verify Account</span></p>
<%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
</button>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="join-prompt-7947" style="margin-top: 32px;">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7948"><span class="text-rgb-140-137-127">Didn't receive the code?</span></p>
<%-- Yêu cầu gửi lại mã xác minh qua endpoint với action=resend. --%>
<a href="${pageContext.request.contextPath}/auth/verify-otp?action=resend" style="text-decoration:none;"><p class="text-7949"><span class="text-rgb-113-108-80">Resend Code</span></p></a>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/line-7950.svg" class="line-7950" alt="line" />

<%-- Ghi chú bảo mật bên dưới biểu mẫu. --%>
<div class="secure-footer-7955">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="lock-7956">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/vector-7957.svg" class="vector-7957" alt="vector" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7958"><span class="text-rgb-140-137-127">Your information is secure</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
</form>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Footer thương hiệu, liên hệ và liên kết chung. --%>
<div class="footer-7959">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="footer-main-7960">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="brand-block-7961">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7962"><span class="text-white">The Grand Haven</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7963"><span class="text-rgb-214-208-188">A Secluded Tropical Retreat</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="social-links-7964">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="social-link-7965">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7966">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7967.svg" class="glyph-7967" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="social-link-7968">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7969">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7970.svg" class="glyph-7970" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="social-link-7971">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7972">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7973.svg" class="glyph-7973" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="social-link-7974">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7975">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7976.svg" class="glyph-7976" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="footer-navigation-7977">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7978"><span class="text-rgb-214-208-188">Stay</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7979"><span class="text-rgb-246-243-236">Villas &amp; Suites</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7980"><span class="text-rgb-246-243-236">Retreat Packages</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="footer-navigation-7982">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7983"><span class="text-rgb-214-208-188">Experiences</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7984"><span class="text-rgb-246-243-236">Dining</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7985"><span class="text-rgb-246-243-236">Spa &amp; Therapy</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-7989">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7990"><span class="text-rgb-214-208-188">Find Us</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="address-7991">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7992">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7993.svg" class="glyph-7993" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7994"><span class="text-rgb-200-194-173">A secluded tropical shore · Arrival details shared with confirmed guests</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="email-7995">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-7996">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-7997.svg" class="glyph-7997" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-7998"><span class="text-rgb-246-243-236">stay@thegrandhaven.com</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="phone-7999">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-8000">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-8001.svg" class="glyph-8001" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8002"><span class="text-rgb-246-243-236">+1 (888) 472-6836</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="stay-times-8003">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="stay-time-8004">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-8005">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-8006.svg" class="glyph-8006" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8007"><span class="text-rgb-200-194-173">Check-in: 3:00 PM</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="stay-time-8008">
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="contact-symbol-8009">
<%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
<img src="${pageContext.request.contextPath}/images/glyph-8010.svg" class="glyph-8010" alt="glyph" />
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8011"><span class="text-rgb-200-194-173">Check-out: 12:00 PM</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="divider-8012"></div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="footer-bottom-8013">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8014"><span class="text-rgb-168-158-135">© 2026 The Grand Haven. All rights reserved.</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="legal-links-8015">
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8016"><span class="text-rgb-200-194-173">FAQs</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8017"><span class="text-rgb-200-194-173">Privacy Policy</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8018"><span class="text-rgb-200-194-173">Terms of Stay</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8019"><span class="text-rgb-200-194-173">Cookie Preferences</span></p>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="text-8020"><span class="text-rgb-200-194-173">Accessibility</span></p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>

<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
