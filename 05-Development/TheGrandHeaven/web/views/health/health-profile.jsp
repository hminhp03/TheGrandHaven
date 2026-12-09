<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  health-profile.jsp — Trang xem hồ sơ sức khỏe của khách và khách đi cùng.
  Module 1 · View; hiển thị các danh sách thể chất, chế độ ăn, dị ứng cùng trạng thái từ Controller.
  Các form xóa dữ liệu gửi đến endpoint sức khỏe tương ứng.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="${lang eq 'vi' ? 'vi' : 'en'}">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta charset="UTF-8">
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
    <title>Health Profile — The Grand Haven</title>

    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@500;600;700&family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
    
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest-navigation.css">
    
    <style>
        *, *::before, *::after {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        :root {
            --sand:          #716C50;
            --sand-light:    #8C897F;
            --sand-mid:      #77756D;
            --dark-text:     #2D2B28;
            --dark-body:     #1B211D;
            --accent:        #B27A45;
            --cream:         #F6F3EC;
            --subnav-bg:     #D6CEBE;
            --content-bg:    #F3EFEA;
            --border:        #E8E3D8;
            --card-border:   #E6E1D6;
            --badge-brown:   #96683B;
            --badge-olive:   #5C5847;
            --fatal-red:     #C62828;
            --severe-orange: #B27A45;
            --moderate-gray: #5C5847;
            --white:         #FFFFFF;
            --footer-bg:     #615C47;
        }

        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background-color: var(--content-bg);
            color: var(--dark-text);
            -webkit-font-smoothing: antialiased;
            overflow-x: hidden;
        }


        .logo a {
            display: flex;
            flex-direction: column;
            text-decoration: none;
        }
        .logo .brand-name {
            font-family: 'Dancing Script', cursive;
            font-size: 28px;
            font-weight: 700;
            color: #716C50;
            line-height: 1;
            margin: 0;
        }
        .logo .brand-subtitle {
            font-family: 'Inter', sans-serif;
            font-size: 10px;
            font-weight: 400;
            letter-spacing: 2px;
            color: #8C897F;
            text-transform: uppercase;
            margin: 2px 0 0 0;
            line-height: 1;
        }
        .main-menu {
            display: flex;
            gap: 32px;
            align-items: center;
            margin: 0;
            padding: 0;
            list-style: none;
        }
        .main-menu a {
            font-family: 'Inter', sans-serif;
            font-size: 16px !important;
            font-weight: 400 !important;
            color: #1B211D !important;
            line-height: 1 !important;
            transition: color 0.2s ease;
            text-decoration: none;
        }
        .main-menu a:hover {
            color: #716C50 !important;
        }
        .user-actions {
            display: flex;
            align-items: center;
            gap: 24px;
        }
        .user-profile {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            font-weight: 500;
            cursor: pointer;
            position: relative;
            padding: 8px 0;
        }
        .user-profile::after {
            content: '';
            position: absolute;
            top: 100%;
            left: 0;
            width: 100%;
            height: 12px;
            background: transparent;
        }
        .user-profile:hover .dropdown-menu,
        .user-profile.open .dropdown-menu {
            display: block;
        }
        .dropdown-menu {
            display: none;
            position: absolute;
            top: 100%;
            right: 0;
            margin-top: 12px;
            background: #FFFFFF;
            border: 1px solid #EBE9E1;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.05);
            min-width: 220px;
            z-index: 1000;
            overflow: hidden;
        }
        .dropdown-menu a {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 16px;
            color: #1B211D;
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
        }
        .dropdown-menu a:hover {
            background: #F6F3EC;
        }
        .dropdown-menu .dropdown-divider {
            height: 1px;
            background: #EBE9E1;
            margin: 0;
        }
        .lang-switcher, .lang-switch {
            font-size: 12px;
            font-weight: 600;
            color: #1B211D;
            text-decoration: none;
        }


        .sub-nav {
            background: #EBE9E1;
            height: 56px;
            display: flex;
            justify-content: center;
            align-items: center;
            width: 100%;
            box-sizing: border-box;
        }
        .sub-nav-menu {
            display: flex;
            gap: 48px;
            list-style: none;
            margin: 0;
            padding: 0;
            white-space: nowrap;
        }
        .sub-nav-menu li {
            font-size: 14px;
            color: #716C50;
            cursor: pointer;
            position: relative;
            height: 56px;
            display: flex;
            align-items: center;
            box-sizing: border-box;
        }
        .sub-nav-menu li a {
            color: inherit;
            text-decoration: none;
            display: flex;
            align-items: center;
            height: 100%;
        }
        .sub-nav-menu li.active {
            font-weight: 600;
            color: #1B211D;
        }
        .sub-nav-menu li.active::after {
            content: '';
            position: absolute;
            bottom: 0;
            left: 0;
            width: 100%;
            height: 2px;
            background: #716C50;
        }


        .page-title-banner {
            background-color: #FFFFFF;
            width: 100%;
            border-bottom: 1px solid rgba(0,0,0,0.04);
        }

        .title-banner-inner {
            max-width: 1240px;
            margin: 0 auto;
            padding: 38px 48px 30px;
        }

        .script-kicker {
            font-family: 'Dancing Script', cursive;
            font-size: 26px;
            font-weight: 600;
            color: var(--accent);
            margin-bottom: 6px;
            display: block;
            line-height: 1.2;
        }

        .page-title {
            font-family: 'Raleway', sans-serif;
            font-size: 44px;
            font-weight: 600;
            color: var(--dark-text);
            letter-spacing: -0.5px;
            line-height: 1.15;
        }


        .page-content-wrapper {
            background-color: var(--content-bg);
            width: 100%;
            padding: 36px 0 80px;
        }

        .content-container {
            max-width: 1240px;
            margin: 0 auto;
            padding: 0 48px;
        }


        .alert-banner {
            padding: 14px 20px;
            border-radius: 8px;
            margin-bottom: 24px;
            font-size: 13.5px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .alert-banner.success {
            background-color: #E8F5E9;
            color: #2E7D32;
            border: 1px solid #C8E6C9;
        }
        .alert-banner.error {
            background-color: #FFEBEE;
            color: #C62828;
            border: 1px solid #FFCDD2;
        }


        .content-grid {
            display: grid;
            grid-template-columns: 1fr 330px;
            gap: 36px;
            align-items: start;
        }


        .left-col {
            display: flex;
            flex-direction: column;
            gap: 32px;
        }


        .secure-banner-card {
            background-color: #FFFFFF;
            border: 1px solid var(--card-border);
            border-radius: 8px;
            padding: 16px 20px;
            display: flex;
            align-items: flex-start;
            gap: 14px;
        }

        .secure-icon {
            color: #6D6855;
            margin-top: 1px;
            flex-shrink: 0;
        }

        .secure-title {
            font-size: 13.5px;
            font-weight: 600;
            color: var(--dark-text);
            margin-bottom: 2px;
        }

        .secure-text {
            font-size: 12px;
            color: var(--sand-light);
            line-height: 1.45;
        }


        .section-block {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .section-header-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 0 2px;
        }

        .section-heading {
            font-family: 'Raleway', sans-serif;
            font-size: 20px;
            font-weight: 600;
            color: var(--dark-text);
        }

        .count-pill {
            display: inline-block;
            font-size: 11px;
            font-weight: 600;
            padding: 3px 12px;
            border-radius: 12px;
            color: #FFFFFF;
            background-color: var(--badge-brown);
            letter-spacing: 0.2px;
        }

        .count-pill > span { margin-left: 0.3em; }


        .data-card {
            background-color: #FFFFFF;
            border: 1px solid var(--card-border);
            border-radius: 8px;
            padding: 22px 26px;
        }

        .data-card-title {
            font-family: 'Inter', sans-serif;
            font-size: 15px;
            font-weight: 700;
            color: #222222;
            margin-bottom: 16px;
        }

        .items-list {
            display: flex;
            flex-direction: column;
        }

        .data-item-row {
            display: flex;
            flex-direction: column;
            gap: 3px;
            padding-bottom: 14px;
            margin-bottom: 14px;
            border-bottom: 1px solid #ECE7DD;
        }

        .data-item-row:last-child {
            padding-bottom: 0;
            margin-bottom: 0;
            border-bottom: none;
        }

        .item-main-line {
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .item-name {
            font-size: 13.5px;
            font-weight: 400;
            color: var(--dark-text);
        }

        .item-label-pref {
            font-size: 13.5px;
            color: var(--dark-text);
            font-weight: 400;
        }

        .item-val-pref {
            font-size: 12.5px;
            color: var(--sand-mid);
            margin-top: 2px;
        }

        .item-note {
            font-size: 12.5px;
            color: var(--sand-mid);
            line-height: 1.45;
        }


        .hc-guest-tag {
            margin-top: 18px;
            padding: 10px 14px;
            background: #F4F1EA;
            border-left: 3px solid var(--badge-brown);
            border-radius: 6px;
            display: flex;
            flex-direction: column;
            gap: 2px;
        }
        .hc-guest-name { font-size: 14.5px; font-weight: 700; color: #2b2a26; }
        .hc-guest-stay { font-size: 12px; color: var(--sand-mid); }
        .hc-guest-items {
            margin: 4px 0 0 6px;
            padding-left: 16px;
            border-left: 2px solid var(--border);
        }
        .status-badge {
            font-size: 10px;
            font-weight: 400;
            text-transform: uppercase;
            letter-spacing: 0.05em;
            padding: 4px 12px;
            border-radius: 4px;
            color: #FFFFFF;
            white-space: nowrap;
        }

        .badge-active   { background-color: var(--badge-brown); }
        .badge-dietary  { background-color: var(--badge-olive); }
        .badge-preference { background-color: var(--badge-olive); }
        .badge-fatal    { background-color: var(--fatal-red); }
        .badge-severe   { background-color: var(--severe-orange); }
        .badge-moderate { background-color: var(--moderate-gray); }
        .badge-mild     { background-color: #8C8874; }
        .badge-unshared { background-color: #A24B3C; }
        .badge-group    { display: inline-flex; align-items: center; gap: 6px; flex-shrink: 0; }


        .right-col {
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .actions-card {
            background-color: #FFFFFF;
            border: 1px solid var(--card-border);
            border-radius: 8px;
            padding: 22px 20px;
            display: flex;
            flex-direction: column;
            gap: 14px;
        }

        .btn-action-outline {
            display: block;
            width: 100%;
            padding: 12px 14px;
            border: 1.5px solid #716C50;
            background-color: #FFFFFF;
            color: #4A4638;
            text-align: center;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.08em;
            text-transform: uppercase;
            border-radius: 6px;
            cursor: pointer;
            text-decoration: none;
            transition: all 0.2s;
            box-sizing: border-box;
        }

        .btn-action-outline:hover {
            background-color: #F6F3EC;
            border-color: #5C5847;
        }

        .btn-action-danger {
            display: block;
            width: 100%;
            padding: 12px 14px;
            border: none;
            background-color: var(--fatal-red);
            color: #FFFFFF;
            text-align: center;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.06em;
            text-transform: uppercase;
            border-radius: 6px;
            cursor: pointer;
            transition: background-color 0.2s;
            box-sizing: border-box;
        }

        .btn-action-danger:hover {
            background-color: #A82020;
        }


        .luxury-footer {
            background-color: var(--footer-bg) !important;
            color: #EFECE4 !important;
            padding: 50px 48px 24px !important;
            margin-top: 0 !important;
            width: 100% !important;
            box-sizing: border-box !important;
        }

        .footer-grid {
            max-width: 1240px;
            margin: 0 auto;
            display: grid;
            grid-template-columns: 1.4fr 1fr 1fr 1.3fr;
            gap: 48px;
            padding-bottom: 40px;
            border-bottom: 1px solid rgba(255,255,255,0.15);
        }

        .footer-brand .brand-logo-script {
            color: #FFFFFF;
            font-size: 28px;
        }

        .footer-brand .brand-logo-sub {
            color: #D8D3C4;
            font-size: 8.5px;
            letter-spacing: 2px;
            margin-top: 4px;
        }

        .social-icons-row {
            display: flex;
            gap: 10px;
            margin-top: 20px;
        }

        .social-circle-btn {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            background-color: rgba(255,255,255,0.14);
            border: none;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #FFFFFF;
            text-decoration: none;
            font-size: 12px;
            transition: background 0.2s;
        }

        .social-circle-btn:hover {
            background-color: rgba(255,255,255,0.25);
        }

        .footer-col-title {
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
            color: #E5E0D0;
            margin-bottom: 16px;
        }

        .footer-links {
            list-style: none;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .footer-links a {
            color: #D8D3C4;
            text-decoration: none;
            font-size: 12.5px;
            transition: color 0.2s;
        }

        .footer-links a:hover {
            color: #FFFFFF;
        }

        .footer-contact-item {
            display: flex;
            gap: 10px;
            align-items: flex-start;
            font-size: 12.5px;
            color: #D8D3C4;
            line-height: 1.45;
            margin-bottom: 12px;
        }

        .footer-contact-item svg {
            margin-top: 2px;
            flex-shrink: 0;
        }

        .footer-bottom {
            max-width: 1240px;
            margin: 20px auto 0;
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 11.5px;
            color: #C8C2AD;
        }

        .footer-legal-links {
            display: flex;
            gap: 24px;
        }

        .site-legal-link {
            background: none;
            border: none;
            color: #C8C2AD;
            font-size: 11.5px;
            cursor: pointer;
            padding: 0;
            text-decoration: none;
            transition: color 0.2s;
        }

        .site-legal-link:hover {
            color: #FFFFFF;
        }


        .modal-overlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: rgba(0,0,0,0.5);
            display: none;
            justify-content: center;
            align-items: center;
            z-index: 9999;
            backdrop-filter: blur(3px);
        }

        .modal-card {
            background: #FFFFFF;
            border-radius: 12px;
            width: 100%;
            max-width: 480px;
            padding: 32px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            position: relative;
        }

        .modal-title {
            font-family: 'Playfair Display', serif;
            font-size: 22px;
            color: #B91C1C;
            margin-bottom: 8px;
        }

        .modal-desc {
            font-size: 13.5px;
            color: var(--sand-mid);
            line-height: 1.5;
            margin-bottom: 20px;
        }

        .modal-input-group {
            margin-bottom: 20px;
        }

        .modal-label {
            display: block;
            font-size: 12px;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            margin-bottom: 6px;
            color: var(--dark-text);
        }

        .modal-input {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid var(--border);
            border-radius: 6px;
            font-size: 14px;
            box-sizing: border-box;
        }

        .modal-actions {
            display: flex;
            justify-content: flex-end;
            gap: 12px;
            margin-top: 24px;
        }

        /* Danh sách chọn người cần xoá hồ sơ */
        .del-target-list {
            display: flex;
            flex-direction: column;
            gap: 8px;
            max-height: 240px;
            overflow-y: auto;
        }
        .del-target {
            display: flex;
            align-items: flex-start;
            gap: 10px;
            padding: 10px 12px;
            border: 1px solid var(--border);
            border-radius: 8px;
            background: #FFFFFF;
            cursor: pointer;
            text-transform: none;
            letter-spacing: 0;
            font-weight: 400;
        }
        .del-target input[type="radio"] { margin-top: 3px; accent-color: #B91C1C; flex-shrink: 0; }
        .del-target.is-selected { border-color: #B91C1C; background: #FEF6F6; }
        .del-target.is-disabled { cursor: not-allowed; background: #F8F7F3; opacity: .75; }
        .del-target-body { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
        .del-target-name { font-size: 14px; font-weight: 600; color: var(--dark-text); }
        .del-target-meta { font-size: 12px; color: var(--sand-mid); }
        .del-target-state { font-size: 11.5px; color: #8A6D1F; font-weight: 500; }
        .del-target-state.is-ready { color: #3B6B45; }

        .btn-secondary {
            padding: 9px 18px;
            border: 1px solid var(--border);
            background: #FFFFFF;
            color: var(--dark-text);
            border-radius: 6px;
            font-size: 13px;
            font-weight: 500;
            cursor: pointer;
        }

        .btn-confirm-delete {
            padding: 9px 20px;
            border: none;
            background: var(--fatal-red);
            color: #FFFFFF;
            border-radius: 6px;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }
        .btn-confirm-delete:disabled { opacity: .45; cursor: not-allowed; }

        @media (max-width: 992px) {
            .content-grid {
                grid-template-columns: 1fr;
            }
            .footer-grid {
                grid-template-columns: 1fr 1fr;
            }
            .title-banner-inner,
            .content-container,
            .top-navbar,
            .sub-navbar {
                padding-left: 24px !important;
                padding-right: 24px !important;
            }
        }
    </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body data-ctx="${pageContext.request.contextPath}" data-lang="${lang eq 'vi' ? 'vi' : 'en'}">
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    <header class="top-nav unified-guest-navbar">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="logo">
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            <a href="${pageContext.request.contextPath}/">
                <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                <h1 class="brand-name">The Grand Haven</h1>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="brand-subtitle">PRIVATE ISLAND RETREAT</span>
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            </a>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
        <ul class="main-menu">
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/">Home</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/packages">Villas</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/dining">Dining</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/spa">Spa</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/experiences">Experiences</a></li>
        <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
        </ul>

        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="user-actions">
            
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="user-profile">
                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                    <%-- Khai báo thẻ circle và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <circle cx="12" cy="7" r="4"></circle>
                <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                </svg>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="user-name">Hello, <c:out value="${sessionScope.user != null ? sessionScope.user.fullName : (account != null ? account.fullName : 'Guest')}" /></span>
                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <%-- Khai báo thẻ polyline và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <polyline points="6 9 12 15 18 9"></polyline>
                <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                </svg>
                
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="dropdown-menu">
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/account/settings">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div style="display: flex; align-items: center; gap: 12px;">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <%-- Khai báo thẻ circle và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <circle cx="12" cy="12" r="3"></circle>
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1Z"></path>
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span>My Account</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#8C897F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <%-- Khai báo thẻ polyline và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <polyline points="9 18 15 12 9 6"></polyline>
                        <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                        </svg>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    </a>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="dropdown-divider"></div>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/auth/logout" style="background: #F6F3EC;">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div style="display: flex; align-items: center; gap: 12px;">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                                <%-- Khai báo thẻ polyline và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <polyline points="16 17 21 12 16 7"></polyline>
                                <%-- Khai báo thẻ line và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <line x1="21" y1="12" x2="9" y2="12"></line>
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span>Log Out</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    </a>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            
            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
            <a href="${pageContext.request.contextPath}/lang?lang=${lang == 'vi' ? 'en' : 'vi'}" class="lang-switch" style="text-decoration:none; color:inherit;">${lang == 'vi' ? 'EN' : 'VIE'}</a>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    </header>


    <%-- Khai báo thẻ nav và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <nav class="sub-nav">
        <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
        <ul class="sub-nav-menu">
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/dashboard">Overview</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li class="active"><a href="${pageContext.request.contextPath}/health/profile">Profile</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/my-bookings">My Bookings</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/experiences">Itinerary</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/spa-services">Spa &amp; Therapy</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/fnb/meals">Dining</a></li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li><a href="${pageContext.request.contextPath}/guest/folio">Folio</a></li>
        <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
        </ul>
    <%-- Đóng thẻ nav để kết thúc phần tử giao diện tương ứng. --%>
    </nav>


    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
    <section class="page-title-banner">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="title-banner-inner">
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span class="script-kicker">Treatment-relevant information only.</span>
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h1 class="page-title">Health profile</h1>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
    </section>


    <%-- Nội dung hồ sơ và các thông báo thành công/lỗi. --%>
    <main class="page-content-wrapper">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="content-container">
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.message eq 'saved'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-banner success">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Your health profile and dietary preferences have been securely updated and encrypted.</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.hcMsg eq 'guestDeleted'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-banner success">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>All health data declared for this guest was deleted.</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${not empty param.hcErr}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-banner error">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>
                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                        <c:choose>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            <c:when test="${param.hcErr eq 'hc.err.password'}">The password is incorrect.</c:when>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            <c:when test="${param.hcErr eq 'hc.err.notEnded'}">You can only delete data of a stay that has ended.</c:when>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            <c:when test="${param.hcErr eq 'hc.err.nothing'}">There is no health data left to delete for this guest.</c:when>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            <c:when test="${param.hcErr eq 'hc.err.selfStay'}">You cannot delete your own health data while your stay is in progress. You can do it after check-out.</c:when>
                            <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                            <c:otherwise>You cannot delete health information for this guest.</c:otherwise>
                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                        </c:choose>
                    <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                    </span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>


            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${not empty sessionScope.flashMessage}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-banner ${sessionScope.flashKind eq 'ok' ? 'success' : 'error'}" role="alert">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span><c:out value="${sessionScope.flashMessage}" /></span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khai báo thẻ c:remove và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <c:remove var="flashMessage" scope="session" />
                <%-- Khai báo thẻ c:remove và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <c:remove var="flashKind" scope="session" />
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${not empty error}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-banner error">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span><c:out value="${error}" /></span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>

            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="content-grid">

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="left-col">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="secure-banner-card">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="secure-icon">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="secure-title">Secure Wellness Portal</div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="secure-text">Only your assigned Stillwater Spa therapists can view these notes. Your physical health details are protected.</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hcPhysCount" value="${not empty physicalList ? physicalList.size() : 0}" />
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hcDietCount" value="${not empty dietaryList ? dietaryList.size() : 0}" />
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hcAllergyCount" value="${not empty allergyList ? allergyList.size() : 0}" />
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    <c:forEach var="cg" items="${hcCompanionData}">
                        <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <c:set var="hcPhysCount" value="${hcPhysCount + cg.physical.size()}" />
                        <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <c:set var="hcDietCount" value="${hcDietCount + cg.dietary.size()}" />
                        <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <c:set var="hcAllergyCount" value="${hcAllergyCount + cg.allergy.size()}" />
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    </c:forEach>


                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hcSelfMeta"><span>Account holder</span><c:forEach var="ss" items="${hcSelfStays}" varStatus="st"><c:choose><c:when test="${st.first}"> &middot; </c:when><c:otherwise> | </c:otherwise></c:choose><c:out value="${ss.packageName}" /> &middot; <c:out value="${ss.bookingCode}" /><c:if test="${not empty ss.villaNumber}"> &middot; <span>Villa</span> <c:out value="${ss.villaNumber}" /></c:if></c:forEach></c:set>


            <%-- Danh sách dữ liệu sức khỏe thể chất của chủ tài khoản và khách đi cùng. --%>
            <section class="section-block">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h2 class="section-heading">Physical Health Data</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill">
                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                <c:out value="${hcPhysCount}" /> <span>Recorded entries</span>
                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                            </span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="data-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="data-card-title">Recorded treatment conditions</div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="items-list">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty physicalList or hcPhysCount > 0}">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty physicalList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-tag">
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-name"><c:out value="${account.fullName}" /></span>
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-stay">${hcSelfMeta}</span>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-items">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${physicalList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="data-item-row">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="item-main-line">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-name"><c:out value="${item.conditionName}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="badge-group">
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Severe'}"><span class="status-badge badge-severe">SEVERE</span></c:when>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Mild'}"><span class="status-badge badge-mild">MILD</span></c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise><span class="status-badge badge-moderate">MODERATE</span></c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        <c:if test="${not item.sharedWithSpa}"><span class="status-badge badge-unshared">NOT SHARED WITH SPA</span></c:if>
                                                    <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                    </span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                <c:if test="${not empty item.conditionNotes}">
                                                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                                                    <p class="item-note"><c:out value="${item.conditionNotes}" /></p>
                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                </c:if>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty physicalList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="cg" items="${hcCompanionData}">
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            <c:if test="${not empty cg.physical}">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-tag">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-name"><c:out value="${cg.name}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-stay"><c:out value="${cg.stay.packageName}" /> &middot; <c:out value="${cg.stay.bookingCode}" /><c:if test="${not empty cg.villaNumber}"> &middot; <span>Villa</span> <c:out value="${cg.villaNumber}" /></c:if></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-items">
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                <c:forEach var="item" items="${cg.physical}">
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    <div class="data-item-row">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="item-main-line">
                                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                            <span class="item-name"><c:out value="${item.conditionName}" /></span>
                                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                            <span class="badge-group">
                                                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                            <c:choose>
                                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                                <c:when test="${item.severity eq 'Severe'}"><span class="status-badge badge-severe">SEVERE</span></c:when>
                                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                                <c:when test="${item.severity eq 'Mild'}"><span class="status-badge badge-mild">MILD</span></c:when>
                                                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                                <c:otherwise><span class="status-badge badge-moderate">MODERATE</span></c:otherwise>
                                                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                            </c:choose>
                                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                                <c:if test="${not item.sharedWithSpa}"><span class="status-badge badge-unshared">NOT SHARED WITH SPA</span></c:if>
                                                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                            </span>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        <c:if test="${not empty item.conditionNotes}">
                                                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                                                            <p class="item-note"><c:out value="${item.conditionNotes}" /></p>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        </c:if>
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    </div>
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                </c:forEach>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div style="padding:14px 0; font-size:13px; color:var(--sand-mid); font-style:italic;">
                                            No medical conditions or physical health information recorded.
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        </div>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    </c:otherwise>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                </c:choose>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
                    </section>


            <%-- Danh sách chế độ ăn và nhu cầu dinh dưỡng. --%>
            <section class="section-block">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h2 class="section-heading">Dietary Preferences</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill">
                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                <c:out value="${hcDietCount}" /> <span>Recorded entries</span>
                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                            </span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="data-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="data-card-title">Recorded dietary preferences</div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="items-list">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty dietaryList or hcDietCount > 0}">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty dietaryList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-tag">
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-name"><c:out value="${account.fullName}" /></span>
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-stay">${hcSelfMeta}</span>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-items">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${dietaryList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="data-item-row">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="item-main-line">
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    <div>
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="item-label-pref"><c:out value="${item.conditionName}" /></span>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        <c:if test="${not empty item.conditionNotes}">
                                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                            <div class="item-val-pref"><c:out value="${item.conditionNotes}" /></div>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        </c:if>
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    </div>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="status-badge badge-preference">PREFERENCE</span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty dietaryList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="cg" items="${hcCompanionData}">
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            <c:if test="${not empty cg.dietary}">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-tag">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-name"><c:out value="${cg.name}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-stay"><c:out value="${cg.stay.packageName}" /> &middot; <c:out value="${cg.stay.bookingCode}" /><c:if test="${not empty cg.villaNumber}"> &middot; <span>Villa</span> <c:out value="${cg.villaNumber}" /></c:if></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-items">
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                <c:forEach var="item" items="${cg.dietary}">
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    <div class="data-item-row">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="item-main-line">
                                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                            <div>
                                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                                <span class="item-label-pref"><c:out value="${item.conditionName}" /></span>
                                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                                <c:if test="${not empty item.conditionNotes}">
                                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                                    <div class="item-val-pref"><c:out value="${item.conditionNotes}" /></div>
                                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                                </c:if>
                                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                            </div>
                                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                            <span class="status-badge badge-preference">PREFERENCE</span>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    </div>
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                </c:forEach>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div style="padding:14px 0; font-size:13px; color:var(--sand-mid); font-style:italic;">
                                            No dietary preferences recorded.
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        </div>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    </c:otherwise>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                </c:choose>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
                    </section>


            <%-- Danh sách dị ứng và thông tin mức độ. --%>
            <section class="section-block">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h2 class="section-heading">Allergies</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill">
                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                <c:out value="${hcAllergyCount}" /> <span>Recorded entries</span>
                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                            </span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="data-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="data-card-title">Recorded allergy entries</div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="items-list">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty allergyList or hcAllergyCount > 0}">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty allergyList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-tag">
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-name"><c:out value="${account.fullName}" /></span>
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="hc-guest-stay">${hcSelfMeta}</span>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="hc-guest-items">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${allergyList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="data-item-row">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="item-main-line">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-name"><c:out value="${item.conditionName}" /></span>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Fatal'}"><span class="status-badge badge-fatal">FATAL</span></c:when>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Severe'}"><span class="status-badge badge-severe">SEVERE</span></c:when>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Mild'}"><span class="status-badge badge-mild">MILD</span></c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise><span class="status-badge badge-moderate">MODERATE</span></c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                <c:if test="${not empty item.conditionNotes}">
                                                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                                                    <p class="item-note"><c:out value="${item.conditionNotes}" /></p>
                                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                </c:if>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not empty allergyList and not empty hcCompanionData}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="cg" items="${hcCompanionData}">
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            <c:if test="${not empty cg.allergy}">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-tag">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-name"><c:out value="${cg.name}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="hc-guest-stay"><c:out value="${cg.stay.packageName}" /> &middot; <c:out value="${cg.stay.bookingCode}" /><c:if test="${not empty cg.villaNumber}"> &middot; <span>Villa</span> <c:out value="${cg.villaNumber}" /></c:if></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="hc-guest-items">
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                <c:forEach var="item" items="${cg.allergy}">
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    <div class="data-item-row">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="item-main-line">
                                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                            <span class="item-name"><c:out value="${item.conditionName}" /></span>
                                                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                            <c:choose>
                                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                                <c:when test="${item.severity eq 'Fatal'}"><span class="status-badge badge-fatal">FATAL</span></c:when>
                                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                                <c:when test="${item.severity eq 'Severe'}"><span class="status-badge badge-severe">SEVERE</span></c:when>
                                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                                <c:when test="${item.severity eq 'Mild'}"><span class="status-badge badge-mild">MILD</span></c:when>
                                                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                                <c:otherwise><span class="status-badge badge-moderate">MODERATE</span></c:otherwise>
                                                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                            </c:choose>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        <c:if test="${not empty item.conditionNotes}">
                                                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                                                            <p class="item-note"><c:out value="${item.conditionNotes}" /></p>
                                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                                        </c:if>
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    </div>
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                </c:forEach>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            </c:if>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div style="padding:14px 0; font-size:13px; color:var(--sand-mid); font-style:italic;">
                                            No food allergies recorded.
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        </div>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    </c:otherwise>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                </c:choose>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
                    </section>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>


                <%-- Khai báo thẻ aside và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <aside class="right-col">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="actions-card">
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/health/profile/edit" class="btn-action-outline">
                            ADD/EDIT HEALTH PROFILE
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="button" class="btn-action-danger" onclick="openDeleteModal()">
                            REQUEST PHYSICAL-HEALTH DATA DELETION
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        </button>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Đóng thẻ aside để kết thúc phần tử giao diện tương ứng. --%>
                </aside>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Bắt đầu vùng nội dung chính của trang. --%>
    </main>

    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <%@ include file="/views/fragments/site-footer.jspf" %>


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="deleteModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-card">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3 class="modal-title">Delete Health &amp; Allergy Data</h3>
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p class="modal-desc">
                This action will permanently delete all your health, medical condition, and food allergy data pursuant to Decree 356/2025/ND-CP. This operation cannot be undone.
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            </p>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form id="deleteForm" action="${pageContext.request.contextPath}/health/delete" method="POST">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="returnTo" value="overview" disabled />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="bookingId" value="" disabled />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="declarationId" value="" disabled />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-input-group">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="modal-label">Select whose health data to delete:</span>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="del-target-list" id="delTargetList">
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="del-target is-selected">
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="radio" name="delTarget" value="self" checked />
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="del-target-body">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="del-target-name"><c:out value="${not empty account ? account.fullName : sessionScope.user.fullName}" /></span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="del-target-meta">${hcSelfMeta}</span>
                                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                <c:if test="${hcSelfLocked}"><span class="del-target-state">Stay in progress &mdash; can be deleted after check-out</span></c:if>
                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                            </span>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        </label>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach items="${hcDeleteTargets}" var="tg">
                            <%-- Nhãn mô tả trường nhập tương ứng. --%>
                            <label class="del-target${tg.ended ? '' : ' is-disabled'}">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="radio" name="delTarget" value="guest"
                                       data-booking="${tg.bookingId}" data-declaration="${tg.declarationId}"${tg.ended ? '' : ' disabled'} />
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="del-target-body">
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span class="del-target-name"><c:out value="${tg.name}" /></span>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span class="del-target-meta"><c:out value="${tg.packageName}" /> &middot; <c:out value="${tg.bookingCode}" /><c:if test="${not empty tg.villaNumber}"> &middot; <span>Villa</span> <c:out value="${tg.villaNumber}" /></c:if></span>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    <c:choose>
                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                        <c:when test="${tg.ended}"><span class="del-target-state is-ready">Stay ended</span></c:when>
                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                        <c:otherwise><span class="del-target-state">Stay in progress &mdash; can be deleted after check-out</span></c:otherwise>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    </c:choose>
                                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                </span>
                            <%-- Nhãn mô tả trường nhập tương ứng. --%>
                            </label>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-input-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label" for="delPassword">Enter your password to confirm:</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="password" id="delPassword" name="password" class="modal-input" required placeholder="Enter account password" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-actions">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-secondary" onclick="closeDeleteModal()">Cancel</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-confirm-delete">Confirm Permanent Deletion</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>

    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script>
        function openDeleteModal() {
            document.getElementById('deleteModalOverlay').style.display = 'flex';
        }
        // Chọn người cần xoá: chính mình → /health/delete; khách đi cùng (gói đã kết thúc) → /health/companions/delete-guest
        (function () {
            var form = document.getElementById('deleteForm');
            var list = document.getElementById('delTargetList');
            if (!form || !list) { return; }
            var ctx = '${pageContext.request.contextPath}';
            var extra = ['returnTo', 'bookingId', 'declarationId'].map(function (n) { return form.querySelector('input[name="' + n + '"]'); });
            var submit = form.querySelector('.btn-confirm-delete');
            function apply() {
                var picked = list.querySelector('input[name="delTarget"]:checked');
                if (!picked || picked.disabled) {
                    // Chủ tài khoản đang lưu trú (hoặc không chọn gì): chuyển sang người đầu tiên còn xoá được
                    picked = list.querySelector('input[name="delTarget"]:not(:disabled)');
                    if (picked) { picked.checked = true; }
                }
                if (submit) { submit.disabled = !picked; }
                Array.prototype.forEach.call(list.querySelectorAll('.del-target'), function (row) {
                    var radio = row.querySelector('input');
                    row.classList.toggle('is-selected', radio === picked);
                });
                var guest = !!picked && picked.value === 'guest';
                form.action = ctx + (guest ? '/health/companions/delete-guest' : '/health/delete');
                extra.forEach(function (input) { input.disabled = !guest; });
                if (guest) {
                    form.querySelector('input[name="bookingId"]').value = picked.getAttribute('data-booking');
                    form.querySelector('input[name="declarationId"]').value = picked.getAttribute('data-declaration');
                }
            }
            list.addEventListener('change', apply);
            apply();
        })();
        function closeDeleteModal() {
            document.getElementById('deleteModalOverlay').style.display = 'none';
        }


        document.addEventListener('DOMContentLoaded', function() {
            var profileTrigger = document.querySelector('.user-profile');
            if (profileTrigger) {
                profileTrigger.addEventListener('click', function(e) {
                    if (e.target.closest('.dropdown-menu')) return;
                    this.classList.toggle('open');
                });
                document.addEventListener('click', function(e) {
                    if (!e.target.closest('.user-profile')) {
                        profileTrigger.classList.remove('open');
                    }
                });
            }
        });
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    </script>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/i18n-health.js?v=20261102-health-2"></script>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
