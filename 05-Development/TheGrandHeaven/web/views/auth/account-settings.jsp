<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- LocaleFilter (session > cookie > default) đã đặt request attribute "lang"; không có thì đọc session. Chỉ nhận vi/en. --%>
<c:set var="lang" scope="request" value="${(not empty requestScope.lang ? requestScope.lang : sessionScope.lang) eq 'vi' ? 'vi' : 'en'}"/>
<%--
  account-settings.jsp — Giao diện quản lý thông tin tài khoản và quyền riêng tư.
  Module 1 · View; hiển thị message/error và gửi các action updateContact, updatePassword, export, delete.
  JSP chỉ hiển thị dữ liệu; các form chuyển request đến Servlet tương ứng.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="${lang}">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta charset="UTF-8">
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
  <title>Account Settings - The Grand Haven</title>
  

  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,400;0,500;0,600;0,700;1,400;1,600&family=Dancing+Script:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&family=Rethink+Sans:ital,wght@0,400;0,500;0,600;0,700;1,400;1,600&display=swap" rel="stylesheet">
  

  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">

  <style>

    *, *::before, *::after {
      box-sizing: border-box;
      margin: 0;
      padding: 0;
    }

    body {
      background-color: #F6F3EC;
      font-family: 'Rethink Sans', sans-serif;
      color: #423F2F;
      -webkit-font-smoothing: antialiased;
      -moz-osx-font-smoothing: grayscale;
    }

    a {
      text-decoration: none;
      color: inherit;
    }


    .account-settings-container {
      width: 100%;
      min-height: 100vh;
      background-color: #F6F3EC;
      display: flex;
      flex-direction: column;
    }


    .top-navbar-wrapper {
      background-color: #FFFFFF;
      width: 100%;
      display: flex;
      flex-direction: column;
    }

    .signed-in-header-464 {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
      padding: 0 64px;
      height: 84px;
      width: 100%;
      border-bottom: 1px solid #EBE9E1;
    }

    .brand-465 {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .brand-465 .text-466 span {
      font-family: 'Dancing Script', cursive;
      font-size: 26px;
      font-weight: 700;
      color: #716C50;
      line-height: 1;
    }

    .brand-465 .text-467 span {
      font-family: 'Inter', sans-serif;
      font-size: 9px;
      letter-spacing: 2px;
      text-transform: uppercase;
      color: #77746B;
    }

    .primary-links-468 {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 32px;
    }

    .primary-links-468 p span {
      font-family: 'Inter', sans-serif;
      font-size: 15px;
      font-weight: 500;
      color: #1B211D;
      transition: color 0.2s;
    }

    .primary-links-468 p span:hover {
      color: #716C50;
    }

    .guest-actions-474 {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 20px;
    }

    .account-trigger-478 {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 8px;
      padding: 8px 12px;
      cursor: pointer;
      position: relative;
      border-radius: 6px;
      transition: background 0.2s;
    }

    .account-trigger-478:hover {
      background-color: #F6F3EC;
    }

    .account-trigger-478 .text-480 span {
      font-family: 'Inter', sans-serif;
      font-size: 13px;
      font-weight: 600;
      color: #716C50;
    }

    .account-trigger-478:hover .user-dropdown-menu {
      display: block;
    }


    .user-dropdown-menu {
      display: none;
      position: absolute;
      top: 100%;
      right: 0;
      margin-top: 6px;
      background: #FFFFFF;
      border: 1px solid #EBE9E1;
      border-radius: 8px;
      box-shadow: 0 4px 16px rgba(0,0,0,0.08);
      min-width: 220px;
      z-index: 1000;
      overflow: hidden;
    }

    .user-dropdown-menu a {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      color: #1B211D;
      font-family: 'Inter', sans-serif;
      font-size: 13px;
      font-weight: 600;
      transition: background 0.2s;
    }

    .user-dropdown-menu a:hover {
      background-color: #F6F3EC;
    }

    .user-dropdown-menu .dropdown-divider-line {
      height: 1px;
      background-color: #EBE9E1;
    }

    .text-482 span {
      font-family: 'Inter', sans-serif;
      font-size: 13px;
      font-weight: 600;
      color: #1B211D;
      cursor: pointer;
    }


    .guest-portal-links-483 {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 55px;
      padding: 0 64px 0 157px;
      width: 100%;
      height: 56px;
      background-color: #E4E1D6;
      border-bottom: 1px solid #E7E1D8;
    }

    .guest-portal-links-483 .nav-tab-item {
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: flex-start;
      gap: 4px;
      height: 100%;
      cursor: pointer;
      position: relative;
    }

    .guest-portal-links-483 .nav-tab-item p span {
      font-family: 'Inter', sans-serif;
      font-size: 14px;
      color: #423F2F;
      font-weight: 500;
      transition: color 0.2s;
    }

    .guest-portal-links-483 .nav-tab-item:hover p span {
      color: #716C50;
    }

    .guest-portal-links-483 .nav-tab-item.active p span {
      color: #716C50;
      font-weight: 700;
    }

    .guest-portal-links-483 .nav-tab-item.active::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      width: 100%;
      height: 2px;
      background-color: #716C50;
    }


    .account-introduction-499 {
      display: flex;
      flex-direction: column;
      justify-content: flex-start;
      align-items: flex-start;
      gap: 12px;
      padding: 44px 64px 32px 64px;
      width: 100%;
      background-color: #FFFFFF;
      border-bottom: 1px solid #EBE9E1;
    }

    .text-500 span {
      font-family: 'Dancing Script', cursive;
      font-size: 28px;
      font-weight: 600;
      color: #B27A45;
    }

    .page-heading-501 {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: flex-end;
      width: 100%;
    }

    .introduction-502 {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .text-503 span {
      font-family: 'Raleway', sans-serif;
      font-size: 40px;
      font-weight: 600;
      line-height: 1.1;
      color: #423F2F;
    }

    .text-504 span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 15px;
      color: #77746B;
    }

    .account-context-505 {
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      gap: 4px;
      text-align: right;
    }

    .text-506 span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 10px;
      letter-spacing: 1.4px;
      text-transform: uppercase;
      font-weight: 700;
      color: #B27A45;
    }

    .text-507 span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 16px;
      font-weight: 700;
      color: #423F2F;
    }

    .text-508 span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #77746B;
    }


    .settings-workspace-509 {
      display: flex;
      flex-direction: column;
      gap: 48px;
      padding: 32px 64px 64px 64px;
      width: 100%;
      max-width: 1440px;
      margin: 0 auto;
    }


    .account-and-security-510 {
      display: grid;
      grid-template-columns: 1.55fr 1fr;
      gap: 32px;
      width: 100%;
      align-items: start;
    }

    .account-preferences-511,
    .sign-in-and-security-593 {
      display: flex;
      flex-direction: column;
      gap: 24px;
      width: 100%;
    }


    .settings-card {
      background-color: #FFFFFF;
      border: 1px solid #E7E1D8;
      border-radius: 8px;
      padding: 28px;
      display: flex;
      flex-direction: column;
      gap: 20px;
      width: 100%;
    }

    .section-heading-flex {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .card-title-text span {
      font-family: 'Raleway', sans-serif;
      font-weight: 700;
      font-size: 22px;
      color: #423F2F;
    }

    .card-subtitle-desc span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 14px;
      line-height: 1.55;
      color: #77746B;
    }


    .badge-saved {
      background-color: #F1F0E7;
      padding: 5px 10px;
      border-radius: 4px;
    }

    .badge-saved span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 10px;
      letter-spacing: 0.4px;
      color: #716C50;
    }

    .badge-unsaved {
      background-color: #F6F3EC;
      padding: 5px 10px;
      border-radius: 4px;
    }

    .badge-unsaved span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 10px;
      letter-spacing: 0.4px;
      color: #B27A45;
    }


    .form-fields-row {
      display: flex;
      gap: 16px;
      width: 100%;
    }

    .account-field-unit {
      display: flex;
      flex-direction: column;
      gap: 8px;
      width: 100%;
    }

    .field-label span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 12px;
      color: #423F2F;
    }

    .styled-input-box {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 10px;
      padding: 0 14px;
      height: 44px;
      width: 100%;
      background-color: #FFFFFF;
      border: 1px solid #E7E1D8;
      border-radius: 6px;
      position: relative;
    }

    .styled-input-box:focus-within {
      border-color: #716C50;
    }

    .native-input {
      width: 100%;
      height: 100%;
      border: none;
      background: transparent;
      outline: none;
      font-family: 'Rethink Sans', sans-serif;
      font-size: 14px;
      color: #423F2F;
    }

    .native-input::placeholder {
      color: #77746B;
      opacity: 1;
    }

    .native-select {
      width: 100%;
      height: 100%;
      border: none;
      background: transparent;
      outline: none;
      font-family: 'Rethink Sans', sans-serif;
      font-size: 14px;
      color: #423F2F;
      appearance: none;
      -webkit-appearance: none;
      cursor: pointer;
    }

    .select-chevron {
      position: absolute;
      right: 14px;
      pointer-events: none;
      display: flex;
      align-items: center;
    }


    .custom-divider {
      width: 100%;
      height: 1px;
      background-color: #E7E1D8;
      margin: 4px 0;
    }


    .card-footer-flex {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .footer-muted-text span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #77746B;
    }

    .btn-action-disabled {
      padding: 10px 20px;
      background-color: #D7D3C5;
      border: 1px solid #D7D3C5;
      border-radius: 6px;
      cursor: default;
    }

    .btn-action-disabled span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      letter-spacing: 0.6px;
      text-transform: uppercase;
      color: #77746B;
    }

    .btn-action-primary {
      padding: 10px 20px;
      background-color: #716C50;
      border: 1px solid #716C50;
      border-radius: 6px;
      cursor: pointer;
      transition: background 0.2s;
    }

    .btn-action-primary:hover {
      background-color: #5B563F;
    }

    .btn-action-primary span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      letter-spacing: 0.6px;
      text-transform: uppercase;
      color: #FFFFFF;
    }

    .btn-action-outline {
      padding: 10px 20px;
      background-color: #FFFFFF;
      border: 1px solid #716C50;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
    }

    .btn-action-outline:hover {
      background-color: #F6F3EC;
    }

    .btn-action-outline span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      letter-spacing: 0.6px;
      text-transform: uppercase;
      color: #716C50;
    }

    .btn-action-danger-outline {
      padding: 10px 20px;
      background-color: #FFFFFF;
      border: 1px solid #A3493D;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
    }

    .btn-action-danger-outline:hover {
      background-color: #FBF5F2;
    }

    .btn-action-danger-outline span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      letter-spacing: 0.6px;
      text-transform: uppercase;
      color: #A3493D;
    }


    .lang-row-flex {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 24px;
      width: 100%;
    }

    .lang-row-left {
      display: flex;
      flex-direction: column;
      gap: 8px;
      flex: 1;
    }

    .lang-row-right {
      flex: 1;
    }

    .lang-note-changed span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #B27A45;
    }


    .pref-item-row {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
      gap: 24px;
      width: 100%;
    }

    .pref-info-left {
      display: flex;
      flex-direction: column;
      gap: 5px;
      flex: 1;
    }

    .pref-title span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 14px;
      color: #423F2F;
    }

    .pref-desc span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      line-height: 1.55;
      color: #77746B;
    }

    .pref-control-right {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 8px;
    }

    .pref-state-label span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #77746B;
    }


    .toggle-switch-pill {
      width: 38px;
      height: 22px;
      background-color: #D7D3C5;
      border-radius: 20px;
      padding: 2px;
      display: flex;
      align-items: center;
      cursor: pointer;
      transition: background-color 0.2s;
    }

    .toggle-switch-pill.active {
      background-color: #716C50;
      justify-content: flex-end;
    }

    .toggle-handle-circle {
      width: 18px;
      height: 18px;
      background-color: #FFFFFF;
      border-radius: 50%;
      box-shadow: 0 1px 3px rgba(0,0,0,0.15);
      transition: transform 0.2s;
    }


    .notice-box {
      background-color: #F6F3EC;
      border-radius: 6px;
      padding: 12px 14px;
      width: 100%;
    }

    .notice-box p span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      line-height: 1.55;
      color: #77746B;
    }

    .cancel-link-text {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 13px;
      text-decoration: underline;
      color: #716C50;
      cursor: pointer;
      background: none;
      border: none;
    }


    .password-guidance-box {
      background-color: #F6F3EC;
      border-radius: 6px;
      padding: 12px 14px;
      display: flex;
      flex-direction: column;
      gap: 6px;
      width: 100%;
    }

    .guidance-title span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      text-transform: uppercase;
      color: #716C50;
    }

    .guidance-desc span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      line-height: 1.6;
      color: #77746B;
    }

    .eye-icon-btn {
      cursor: pointer;
      user-select: none;
    }


    .session-item-row {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
      gap: 12px;
      width: 100%;
    }

    .session-icon-wrap {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 24px;
    }

    .session-meta-info {
      display: flex;
      flex-direction: column;
      gap: 4px;
      flex: 1;
    }

    .session-title span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 14px;
      color: #423F2F;
    }

    .session-desc span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #77746B;
    }

    .sign-out-link {
      border: 0;
      background: transparent;
      padding: 0;
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 13px;
      text-decoration: underline;
      color: #716C50;
      cursor: pointer;
    }


    .privacy-data-section {
      display: flex;
      flex-direction: column;
      gap: 20px;
      width: 100%;
    }

    .privacy-heading-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .privacy-main-title span {
      font-family: 'Raleway', sans-serif;
      font-size: 30px;
      font-weight: 600;
      color: #423F2F;
    }

    .privacy-policy-link span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 13px;
      text-decoration: underline;
      color: #716C50;
    }

    .privacy-cards-grid {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 24px;
      width: 100%;
    }

    .privacy-card {
      background-color: #FFFFFF;
      border: 1px solid #E7E1D8;
      border-radius: 8px;
      padding: 28px;
      display: flex;
      flex-direction: column;
      align-items: flex-start;
      gap: 20px;
    }

    .privacy-card > button:last-child {
      margin-top: auto;
    }

    .privacy-card.deletion-card {
      background-color: #FBF5F2;
    }

    .privacy-card .card-icon-wrap {
      width: 32px;
      height: 32px;
      display: flex;
      align-items: center;
    }

    .privacy-disclaimer-text span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #77746B;
    }


    .site-footer-676 {
      background-color: #716C50;
      padding: 40px 80px 48px 80px;
      width: 100%;
      display: none !important;
      flex-direction: column;
      gap: 36px;
      margin-top: 48px;
    }

    .footer-main-columns {
      display: grid;
      grid-template-columns: 1.5fr 1fr 1fr 1.4fr;
      gap: 40px;
      width: 100%;
    }

    .footer-brand-col {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    .footer-brand-title span {
      font-family: 'Dancing Script', cursive;
      font-size: 40px;
      color: #FFFFFF;
      line-height: 1;
    }

    .footer-brand-tagline span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 13px;
      text-transform: uppercase;
      letter-spacing: 1.5px;
      color: #D6D0BC;
    }

    .footer-social-links {
      display: flex;
      gap: 14px;
      margin-top: 8px;
    }

    .social-circle {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background-color: rgba(255, 255, 255, 0.1);
      border: 1px solid rgba(255, 255, 255, 0.2);
      display: flex;
      justify-content: center;
      align-items: center;
      cursor: pointer;
      transition: background 0.2s;
    }

    .social-circle:hover {
      background-color: rgba(255, 255, 255, 0.2);
    }

    .footer-nav-col {
      display: flex;
      flex-direction: column;
      gap: 14px;
    }

    .footer-col-heading span {
      font-family: 'Rethink Sans', sans-serif;
      font-weight: 700;
      font-size: 11px;
      text-transform: uppercase;
      letter-spacing: 1px;
      color: #D6D0BC;
    }

    .footer-col-links {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }

    .footer-col-links a span,
    .footer-col-links p span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 14px;
      color: #F6F3EC;
      transition: color 0.2s;
    }

    .footer-col-links a:hover span {
      color: #FFFFFF;
    }

    .footer-contact-col {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    .footer-contact-info span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 13px;
      line-height: 1.6;
      color: #D6D0BC;
    }

    .footer-times-block {
      display: flex;
      flex-direction: column;
      gap: 4px;
      margin-top: 6px;
    }

    .footer-times-block span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #D6D0BC;
    }

    .footer-bottom-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
      padding-top: 24px;
      border-top: 1px solid rgba(255, 255, 255, 0.18);
    }

    .copyright-text span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #D6D0BC;
    }

    .legal-links-list {
      display: flex;
      gap: 24px;
    }

    .legal-links-list a span {
      font-family: 'Rethink Sans', sans-serif;
      font-size: 12px;
      color: #D6D0BC;
      transition: color 0.2s;
    }

    .legal-links-list a:hover span {
      color: #FFFFFF;
    }


    @media (max-width: 1024px) {
      .account-and-security-510 {
        grid-template-columns: 1fr;
      }
      .privacy-cards-grid {
        grid-template-columns: 1fr;
      }
      .footer-main-columns {
        grid-template-columns: 1fr 1fr;
      }
      .signed-in-header-464,
      .account-introduction-499,
      .settings-workspace-509 {
        padding-left: 24px;
        padding-right: 24px;
      }
      .guest-portal-links-483 {
        padding-left: 24px;
        padding-right: 24px;
        overflow-x: auto;
      }
    }

    @media (max-width: 768px) {
      .form-fields-row {
        flex-direction: column;
      }
      .page-heading-501 {
        flex-direction: column;
        align-items: flex-start;
        gap: 16px;
      }
      .account-context-505 {
        align-items: flex-start;
        text-align: left;
      }
      .footer-main-columns {
        grid-template-columns: 1fr;
      }
      .footer-bottom-bar {
        flex-direction: column;
        gap: 16px;
        align-items: flex-start;
      }
    }
  </style>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest-navigation.css">
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body class="pt-body" data-lang="${lang}" data-ctx="${pageContext.request.contextPath}">
  <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
  <c:set var="portalActive" value="profile"/>
  <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
  <%@ include file="/views/fragments/portal-header.jspf" %>
  <style>.top-navbar-wrapper{display:none}</style>

<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="account-settings-container">


  <%-- Khối chứa các thành phần giao diện liên quan. --%>
  <div class="top-navbar-wrapper">
    <%-- Header tài khoản đã đăng nhập: điều hướng, tên người dùng và menu tài khoản. --%>
    <header class="signed-in-header-464">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="brand-465">
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="${pageContext.request.contextPath}/" style="display:flex; flex-direction:column;">
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="text-466"><span class="text-rgb-113-108-80">The Grand Haven</span></p>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="text-467"><span class="text-rgb-119-116-107">Private island retreat</span></p>
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        </a>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

      <%-- Khai báo thẻ nav và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <nav class="primary-links-468">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p><a href="${pageContext.request.contextPath}/"><span>Home</span></a></p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p><a href="${pageContext.request.contextPath}/villas"><span>Villas</span></a></p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p><a href="${pageContext.request.contextPath}/dining"><span>Dining</span></a></p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p><a href="${pageContext.request.contextPath}/spa"><span>Spa</span></a></p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p><a href="${pageContext.request.contextPath}/experiences"><span>Experiences</span></a></p>
      <%-- Đóng thẻ nav để kết thúc phần tử giao diện tương ứng. --%>
      </nav>

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="guest-actions-474">

        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="account-trigger-478">
          <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
          <img src="${pageContext.request.contextPath}/images/user-479.svg" class="user-479" alt="user" />
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="text-480">
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span>Hello, <c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Guest'}" /></span>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          </p>
          <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
          <img src="${pageContext.request.contextPath}/images/account-chevron-481.svg" class="account-chevron-481" alt="account-chevron" />


          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="user-dropdown-menu">
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            <a href="${pageContext.request.contextPath}/account/settings">
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div style="display: flex; align-items: center; gap: 10px;">
                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2"><circle cx="12" cy="12" r="3"></circle><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path></svg>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span>My Account</span>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
              <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#8C897F" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            </a>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="dropdown-divider-line"></div>
            <%-- Form đăng xuất gửi POST kèm CSRF token từ session. --%>
            <form action="${pageContext.request.contextPath}/auth/logout" method="post" style="margin:0;">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
              <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
              <button type="submit" class="account-logout-button">
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div style="display: flex; align-items: center; gap: 10px;">
                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span>Log Out</span>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
              <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
              </button>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="${pageContext.request.contextPath}/lang?lang=${lang == 'vi' ? 'en' : 'vi'}" class="text-482" style="text-decoration:none; cursor:pointer;"><span>${lang == 'vi' ? 'EN' : 'VIE'}</span></a>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    </header>


    <%-- Khai báo thẻ nav và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <nav class="guest-portal-links-483">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='${pageContext.request.contextPath}/dashboard'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-485"><span>Overview</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item active" onclick="location.href='${pageContext.request.contextPath}/account/settings'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-487"><span>Profile</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='${pageContext.request.contextPath}/my-bookings'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-490"><span>My Bookings</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='${pageContext.request.contextPath}/experiences'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-492"><span>Itinerary</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='${pageContext.request.contextPath}/spa'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-494"><span>Spa &amp; Therapy</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='${pageContext.request.contextPath}/fnb/meals'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-496"><span>Dining</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="nav-tab-item" onclick="location.href='#folio'">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-498"><span>Folio</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Đóng thẻ nav để kết thúc phần tử giao diện tương ứng. --%>
    </nav>
  <%-- Khối chứa các thành phần giao diện liên quan. --%>
  </div>


  <%-- Tiêu đề và phần giới thiệu chức năng cài đặt tài khoản. --%>
  <section class="account-introduction-499">
    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
    <p class="text-500"><span>A little care for your peace of mind.</span></p>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="page-heading-501">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="introduction-502">
        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
        <h1 class="text-503" style="font-weight: normal; margin: 0;"><span>Account settings</span></h1>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="text-504"><span>Manage your contact details and password.</span></p>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>
  <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
  </section>

  <%-- Nội dung các biểu mẫu cài đặt tài khoản. --%>
  <main class="settings-workspace-509">


    <%-- Hiển thị thông báo thành công hoặc lỗi do Controller chuyển sang request. --%>
    <c:if test="${not empty message}">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div style="background-color: #E8F5E9; border: 1px solid #C8E6C9; color: #2E7D32; padding: 14px 20px; border-radius: 6px; font-family: 'Rethink Sans', sans-serif; font-size: 14px; font-weight: 600;">
        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
        <c:out value="${message}" />
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    </c:if>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    <c:if test="${not empty error}">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div style="background-color: #FFEBEE; border: 1px solid #FFCDD2; color: #C62828; padding: 14px 20px; border-radius: 6px; font-family: 'Rethink Sans', sans-serif; font-size: 14px; font-weight: 600;">
        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
        <c:out value="${error}" />
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    </c:if>
    

    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="account-and-security-510">
      

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="account-preferences-511">
        

        <%-- Cập nhật tên và số điện thoại; email chỉ hiển thị, không sửa trong form này. --%>
        <form action="${pageContext.request.contextPath}/account/settings" method="post" class="settings-card settings-card-512">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="action" value="updateContact" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="section-heading-flex">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h2 class="card-title-text" style="font-size: 22px; margin: 0;"><span>Account &amp; contact details</span></h2>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="card-subtitle-desc"><span>Keep your details up to date so our guest team can reach you.</span></p>

          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          <c:if test="${not empty message and contactSuccess}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color: #E8F5E9; border: 1px solid #C8E6C9; color: #2E7D32; padding: 12px 16px; border-radius: 6px; font-family: 'Rethink Sans', sans-serif; font-size: 14px; font-weight: 600; margin: 10px 0 15px 0;">
              ✓ <c:out value="${message}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          </c:if>


          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="form-fields-row">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="account-field-unit">
              <%-- Nhãn mô tả trường nhập tương ứng. --%>
              <label class="field-label" for="firstName"><span>Full name</span></label>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="styled-input-box">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="text" id="fullName" name="fullName" class="native-input" required
                  value="${not empty accountDetails.fullName ? accountDetails.fullName : sessionScope.user.fullName}" />
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>


          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="account-field-unit">
            <%-- Nhãn mô tả trường nhập tương ứng. --%>
            <label class="field-label" for="emailAddress"><span>Email address</span></label>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="styled-input-box">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="email" id="emailAddress" class="native-input" disabled style="background:#FAF9F5; color:#77746B; cursor:not-allowed;"
                value="${sessionScope.user.email}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>


          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="form-fields-row">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="account-field-unit">
              <%-- Nhãn mô tả trường nhập tương ứng. --%>
              <label class="field-label" for="phoneNumber"><span>Phone number · optional</span></label>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="styled-input-box">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="tel" id="phoneNumber" name="phone" class="native-input" 
                  placeholder="Add a phone number" 
                  value="${not empty accountDetails.phone ? accountDetails.phone : sessionScope.user.phone}" />
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="custom-divider"></div>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="card-footer-flex">
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p class="footer-muted-text"><span>Save updates to your account details.</span></p>
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            <button type="submit" class="btn-action-primary">
              <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <span>Save contact details</span>
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            </button>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>


      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="sign-in-and-security-593">
        

        <%-- Đổi mật khẩu: gửi mật khẩu hiện tại, mật khẩu mới và xác nhận đến Controller. --%>
        <form action="${pageContext.request.contextPath}/account/settings" method="post" class="settings-card settings-card-594">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="action" value="updatePassword" />
          <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
          <h2 class="card-title-text" style="font-size: 22px; margin: 0;"><span>Password</span></h2>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="card-subtitle-desc"><span>Choose a new password to update your sign-in.</span></p>

          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          <c:if test="${not empty message and passwordSuccess}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color: #E8F5E9; border: 1px solid #C8E6C9; color: #2E7D32; padding: 12px 16px; border-radius: 6px; font-family: 'Rethink Sans', sans-serif; font-size: 14px; font-weight: 600; margin: 10px 0 15px 0;">
              ✓ <c:out value="${message}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          </c:if>
          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          <c:if test="${not empty error and 'updatePassword'.equals(param.action)}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color: #FFEBEE; border: 1px solid #FFCDD2; color: #C62828; padding: 12px 16px; border-radius: 6px; font-family: 'Rethink Sans', sans-serif; font-size: 14px; font-weight: 600; margin: 10px 0 15px 0;">
              ⚠ <c:out value="${error}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
          </c:if>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="account-field-unit">
            <%-- Nhãn mô tả trường nhập tương ứng. --%>
            <label class="field-label" for="currPass"><span>Current password</span></label>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="styled-input-box">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="password" id="currPass" name="currentPassword" class="native-input" required />
              <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
              <img src="${pageContext.request.contextPath}/images/show-password-601.svg" class="eye-icon-btn" alt="show" onclick="togglePassView('currPass', this)" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="account-field-unit">
            <%-- Nhãn mô tả trường nhập tương ứng. --%>
            <label class="field-label" for="newPass"><span>New password</span></label>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="styled-input-box">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="password" id="newPass" name="newPassword" class="native-input" required minlength="8" maxlength="32" autocomplete="new-password" aria-describedby="accountPasswordRules" />
              <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
              <img src="${pageContext.request.contextPath}/images/show-password-606.svg" class="eye-icon-btn" alt="show" onclick="togglePassView('newPass', this)" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="account-field-unit">
            <%-- Nhãn mô tả trường nhập tương ứng. --%>
            <label class="field-label" for="confirmPass"><span>Confirm new password</span></label>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="styled-input-box">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="password" id="confirmPass" name="confirmPassword" class="native-input" required maxlength="32" autocomplete="new-password" />
              <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
              <img src="${pageContext.request.contextPath}/images/show-password-611.svg" class="eye-icon-btn" alt="show" onclick="togglePassView('confirmPass', this)" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>


          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="password-guidance-box">
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p class="guidance-title"><span>Security requirements</span></p>
            <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <ul id="accountPasswordRules" class="account-password-rules">
              <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <li data-password-rule="length"><span>8–32 characters</span></li>
              <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <li data-password-rule="upper"><span>One uppercase letter</span></li>
              <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <li data-password-rule="lower"><span>One lowercase letter</span></li>
              <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <li data-password-rule="special"><span>At least one digit and one special character</span></li>
            <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
            </ul>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="card-footer-flex">
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            <a href="${pageContext.request.contextPath}/auth/forgot-password" class="cancel-link-text">
              <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <span>Forgot password?</span>
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            </a>
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            <button type="submit" class="btn-action-primary">
              <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
              <span>Update password</span>
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            </button>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Khu vực quyền riêng tư: mở hồ sơ sức khỏe, tải dữ liệu hoặc yêu cầu xóa tài khoản. --%>
    <section class="privacy-data-section">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="privacy-heading-bar">
        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
        <h2 class="privacy-main-title" style="margin: 0;"><span>Privacy &amp; data</span></h2>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="privacy-cards-grid">
        

        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="privacy-card">
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="card-icon-wrap">
            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
            <img src="${pageContext.request.contextPath}/images/vector-656.svg" alt="health" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
          <h3 class="card-title-text" style="font-size: 22px; margin: 0;"><span>Health profile</span></h3>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="card-subtitle-desc" style="flex: 1;">
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span>Review treatment and dietary information separately. Physical-health data deletion can be requested from your Health Profile.</span>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          </p>
          <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
          <button type="button" class="btn-action-outline" onclick="location.href='${pageContext.request.contextPath}/health/profile'">
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span>Manage health profile</span>
          <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
          </button>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Yêu cầu xuất dữ liệu tài khoản; xác nhận bằng mật khẩu và CSRF token. --%>
        <form action="${pageContext.request.contextPath}/account/privacy" method="post" class="privacy-card">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="action" value="export" />
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.accountPrivacyCsrf}' />" />
          <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
          <h3 class="card-title-text"><span>Your account data</span></h3>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="card-subtitle-desc"><span>Download a PDF report of your account, basic profile, bookings, payments and consent history. Passwords, tokens, identity documents and health data are excluded.</span></p>
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="field-label" for="exportPassword"><span>Confirm your password</span></label>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="styled-input-box">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input id="exportPassword" name="password" type="password" class="native-input" autocomplete="current-password" required maxlength="256" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
          <button type="submit" class="btn-action-outline"><span>Download account data</span></button>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>

        <%-- Yêu cầu xóa tài khoản; nhập mật khẩu và tick ô xác nhận trước khi gửi. --%>
        <form action="${pageContext.request.contextPath}/account/privacy" method="post" class="privacy-card deletion-card">
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="action" value="delete" />
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.accountPrivacyCsrf}' />" />
          <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
          <h3 class="card-title-text"><span>Delete account</span></h3>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p class="card-subtitle-desc"><span>This permanently erases your account contact details, basic profile and health data, revokes consent and disables sign-in. Booking, payment and residence documents are retained. Active stays and unsettled payments block deletion. Staff accounts cannot be deleted here.</span></p>
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="field-label" for="deletePassword"><span>Confirm your password</span></label>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="styled-input-box">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input id="deletePassword" name="password" type="password" class="native-input" autocomplete="current-password" required maxlength="256" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="card-subtitle-desc" style="display:flex;gap:12px;align-items:flex-start">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input type="checkbox" name="confirmed" value="yes" required />
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span>I understand the retained records and confirm permanent account deletion.</span>
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          </label>
          <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
          <button type="submit" class="btn-action-danger-outline"><span>Permanently delete my account</span></button>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
    </section>

  <%-- Bắt đầu vùng nội dung chính của trang. --%>
  </main>


  <%-- Footer chung của website, hiện đang được ẩn bằng thuộc tính style. --%>
  <footer class="site-footer-676" style="display:none">
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="footer-main-columns">
      

      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="footer-brand-col">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-brand-title"><span>The Grand Haven</span></div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-brand-tagline"><span>A Secluded Tropical Retreat</span></div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-social-links">
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="social-circle">
            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
            <img src="${pageContext.request.contextPath}/images/instagram-683.svg" alt="instagram" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="social-circle">
            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
            <img src="${pageContext.request.contextPath}/images/facebook-685.svg" alt="facebook" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="social-circle">
            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
            <img src="${pageContext.request.contextPath}/images/twitter-687.svg" alt="twitter" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="social-circle">
            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
            <img src="${pageContext.request.contextPath}/images/youtube-689.svg" alt="youtube" />
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>


      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="footer-nav-col">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-col-heading"><span>Stay</span></div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-col-links">
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="${pageContext.request.contextPath}/villas"><span>Villas &amp; Suites</span></a>
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="${pageContext.request.contextPath}/packages"><span>Retreat Packages</span></a>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>


      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="footer-nav-col">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-col-heading"><span>Experiences</span></div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-col-links">
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="${pageContext.request.contextPath}/dining"><span>Dining</span></a>
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="${pageContext.request.contextPath}/spa"><span>Spa &amp; Therapy</span></a>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>


      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="footer-contact-col">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-col-heading"><span>Find Us</span></div>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="footer-contact-info">
          <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
          <span>A secluded tropical shore · Arrival details shared with confirmed guests</span>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        </p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="footer-contact-info">
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="mailto:stay@thegrandhaven.com" style="color: #F6F3EC;"><span>stay@thegrandhaven.com</span></a>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        </p>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="footer-contact-info">
          <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
          <a href="tel:+18884726836" style="color: #F6F3EC;"><span>+1 (888) 472-6836</span></a>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        </p>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="footer-times-block">
          <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
          <span>Check-in: 3:00 PM</span>
          <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
          <span>Check-out: 12:00 PM</span>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="footer-bottom-bar">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="copyright-text">
        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
        <span>© 2025 The Grand Haven. All rights reserved.</span>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="legal-links-list">
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="javascript:void(0)"><span>FAQs</span></a>
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="javascript:void(0)"><span>Privacy Policy</span></a>
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="javascript:void(0)"><span>Terms of Stay</span></a>
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="javascript:void(0)"><span>Cookie Preferences</span></a>
        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="javascript:void(0)"><span>Accessibility</span></a>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>
  <%-- Bắt đầu vùng chân trang. --%>
  </footer>

<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>

<style>
  .user-dropdown-menu{z-index:5000!important;pointer-events:auto!important}
  .account-logout-button{width:100%;display:flex;align-items:center;justify-content:space-between;padding:12px 16px;border:0;background:#F6F3EC;color:#1B211D;font:600 13px/1 'Inter',sans-serif;cursor:pointer;text-align:left}
  .account-logout-button:hover{background:#EBE9E1}
  .account-password-rules{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:10px 18px;list-style:none;margin:12px 0 0;padding:0;font:400 13px/1.5 'Rethink Sans',sans-serif}
  .account-password-rules li{display:flex;align-items:flex-start;gap:8px;color:#77746B}
  .account-password-rules li::before{content:'○';flex:none}
  .account-password-rules li.is-valid{color:#38644C}
  .account-password-rules li.is-valid::before{content:'✓'}
  .account-password-rules li.is-invalid{color:#B94232}
  @media(max-width:600px){.account-password-rules{grid-template-columns:1fr}}
</style>


<%-- [HÀNH VI JS] Chuyển đổi hiển thị/ẩn mật khẩu trong biểu mẫu. --%>
<script>
  function togglePassView(inputId, imgElem) {
    var field = document.getElementById(inputId);
    if (!field) return;
    if (field.type === 'password') {
      field.type = 'text';
      imgElem.style.opacity = '0.5';
    } else {
      field.type = 'password';
      imgElem.style.opacity = '1';
    }
  }

<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
</script>

<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-account.js?v=20261103-password-policy-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/account-password.js?v=20261103-password-policy-1"></script>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/profile-footer.jspf" %>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
