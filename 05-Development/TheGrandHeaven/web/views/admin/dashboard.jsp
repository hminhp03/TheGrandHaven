<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%--
          admin/dashboard.jsp — Trang tổng quan và các màn vận hành quản trị.
          Module 1 · View; dữ liệu thống kê, cảnh báo, audit và access review do AdminDashboardServlet cung cấp.
          Các biểu mẫu đăng xuất gửi POST đến /auth/logout.
        --%>
        <!DOCTYPE html>
        <%-- Khai báo phần tử gốc của tài liệu HTML. --%>
        <html lang="${currentLang}">

        <%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
        <head>
            <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
            <meta charset="UTF-8">
            <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
            <title>Admin Dashboard — The Grand Haven</title>
            <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
            <meta name="description" content="Admin Operations — The Grand Haven Resort Management System">
            <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
            <link
                href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@600;700&family=Playfair+Display:wght@500;600;700&family=Inter:wght@300;400;500;600;700&family=Lora:wght@400;500;600;700&display=swap"
                rel="stylesheet">
            <style>
                :root {
                    --sidebar-bg: #2B3424;
                    --sidebar-hover: #3A4530;
                    --sidebar-active: #4A5940;
                    --sidebar-border: rgba(255, 255, 255, 0.06);
                    --bg-page: #F5F4EF;
                    --bg-card: #FFFFFF;
                    --color-text-dark: #2B2E28;
                    --color-text-muted: #6B7265;
                    --color-accent: #B47C56;
                    --border-light: #E7E3D8;
                }

                * {
                    box-sizing: border-box;
                    margin: 0;
                    padding: 0;
                }

                body {
                    font-family: 'Inter', sans-serif;
                    background-color: var(--bg-page);
                    color: var(--color-text-dark);
                    -webkit-font-smoothing: antialiased;
                    display: flex;
                    min-height: 100vh;
                }

                /* ── Sidebar ── */
                .sidebar {
                    width: 220px;
                    min-height: 100vh;
                    background-color: var(--sidebar-bg);
                    display: flex;
                    flex-direction: column;
                    flex-shrink: 0;
                    padding: 0;
                    position: fixed;
                    top: 0;
                    left: 0;
                    bottom: 0;
                    overflow-y: auto;
                    scrollbar-width: thin;
                    scrollbar-color: rgba(255, 255, 255, 0.2) transparent;
                }

                .sidebar-brand {
                    padding: 28px 20px 20px;
                    border-bottom: 1px solid var(--sidebar-border);
                }

                .brand-script {
                    font-family: 'Playfair Display', Georgia, serif;
                    font-size: 18.5px;
                    font-weight: 600;
                    font-style: normal;
                    color: #FFFFFF;
                    line-height: 1.2;
                    letter-spacing: 0.2px;
                    white-space: nowrap;
                    display: block;
                }

                .brand-sub {
                    font-size: 8.5px;
                    letter-spacing: 1.8px;
                    color: rgba(255, 255, 255, 0.65);
                    text-transform: uppercase;
                    margin-top: 5px;
                    display: block;
                }

                .sidebar-section-label {
                    font-size: 9px;
                    font-weight: 700;
                    letter-spacing: 1.5px;
                    text-transform: uppercase;
                    color: rgba(255, 255, 255, 0.3);
                    padding: 20px 20px 8px;
                }

                .sidebar-nav {
                    list-style: none;
                    padding: 0 10px;
                }

                .sidebar-nav li a {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    padding: 10px 12px;
                    border-radius: 6px;
                    text-decoration: none;
                    font-size: 13px;
                    font-weight: 500;
                    color: rgba(255, 255, 255, 0.65);
                    transition: background 0.18s, color 0.18s;
                    margin-bottom: 2px;
                }

                .sidebar-nav li a:hover {
                    background-color: var(--sidebar-hover);
                    color: #FFF;
                }

                .sidebar-nav li a.active {
                    background-color: var(--sidebar-active);
                    color: #FFFFFF;
                    font-weight: 600;
                }

                .sidebar-nav li a svg {
                    opacity: 0.7;
                    flex-shrink: 0;
                }

                .sidebar-nav li a.active svg {
                    opacity: 1;
                }

                .sidebar-menu-toggle {
                    width: 100%; min-height: 39px; box-sizing: border-box; border: 0; background: transparent; font: inherit; text-align: left;
                    display: flex; align-items: center; justify-content: space-between; padding: 10px 12px;
                    border-radius: 6px; color: rgba(255, 255, 255, 0.65); font-size: 13px; font-weight: 500;
                    line-height: 19px; cursor: pointer; margin-bottom: 2px;
                }
                .sidebar-menu-toggle:hover, .sidebar-menu-toggle.active { background-color: var(--sidebar-hover); color: #FFF; }
                .sidebar-menu-toggle.active { background-color: var(--sidebar-active); font-weight: 600; }
                .sidebar-subnav { list-style: none; display: none; padding: 0 0 2px 15px; }
                .sidebar-subnav.is-open { display: block; }
                .sidebar-subnav a { font-size: 12.5px !important; padding: 9px 12px !important; }
                /* Reserve the chevron's space so expanding a group never moves the left menu. */
                .sidebar-menu-toggle .expand-arrow { width: 12px; margin-left: auto; flex: 0 0 12px; visibility: hidden; }
                .sidebar-menu-toggle.is-expanded .expand-arrow { visibility: visible; transform: rotate(180deg); }

                .sidebar-property {
                    margin: auto 0 0;
                    border-top: 1px solid var(--sidebar-border);
                    padding: 16px 20px;
                }

                .prop-label {
                    font-size: 9px;
                    font-weight: 700;
                    letter-spacing: 1.5px;
                    text-transform: uppercase;
                    color: rgba(255, 255, 255, 0.3);
                    margin-bottom: 4px;
                }

                .prop-name {
                    font-size: 13px;
                    font-weight: 600;
                    color: #FFF;
                }

                .prop-meta {
                    font-size: 11px;
                    color: rgba(255, 255, 255, 0.4);
                    margin-top: 1px;
                }

                .sidebar-user {
                    border-top: 1px solid var(--sidebar-border);
                    padding: 14px 20px;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                }

                .user-info-name {
                    font-size: 13px;
                    font-weight: 600;
                    color: #FFF;
                }

                .user-info-link {
                    font-size: 11px;
                    color: rgba(255, 255, 255, 0.4);
                    text-decoration: none;
                }

                .user-info-link:hover {
                    color: rgba(255, 255, 255, 0.7);
                }

                /* ── Main Content ── */
                .main-content {
                    margin-left: 220px;
                    flex: 1;
                    display: flex;
                    flex-direction: column;
                }

                .topbar {
                    background-color: var(--bg-card);
                    border-bottom: 1px solid var(--border-light);
                    height: 52px;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    padding: 0 36px;
                }

                .breadcrumb {
                    font-size: 12px;
                    color: var(--color-text-muted);
                }

                .breadcrumb span {
                    font-weight: 600;
                    color: var(--color-text-dark);
                }

                .topbar-right {
                    display: flex;
                    align-items: center;
                    gap: 18px;
                    font-size: 12px;
                    color: var(--color-text-muted);
                }

                .topbar-date {
                    font-weight: 500;
                }

                .btn-logout-top {
                    padding: 5px 12px;
                    background: none;
                    border: 1px solid var(--border-light);
                    border-radius: 5px;
                    font-size: 11.5px;
                    font-weight: 500;
                    color: #555;
                    cursor: pointer;
                    transition: all 0.18s;
                }

                .btn-logout-top:hover {
                    background-color: #F5F2EA;
                }

                .page-main {
                    padding: 36px 40px 80px;
                    max-width: 1100px;
                }

                .page-kicker {
                    font-size: 10px;
                    font-weight: 700;
                    letter-spacing: 1.5px;
                    text-transform: uppercase;
                    color: var(--color-text-muted);
                    margin-bottom: 4px;
                }

                .page-title {
                    font-family: 'Playfair Display', serif;
                    font-size: 34px;
                    font-weight: 500;
                    color: var(--color-text-dark);
                    margin-bottom: 4px;
                }

                .page-sub {
                    font-size: 13px;
                    color: var(--color-text-muted);
                    margin-bottom: 36px;
                }

                /* Stats Row — Horizontal Compact Cards */
                .stats-row {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
                    gap: 14px;
                    margin-bottom: 28px;
                }

                .stat-card {
                    background-color: #FFFFFF;
                    border: 1px solid #DDD8CC;
                    border-radius: 8px;
                    padding: 10px 18px;
                    display: flex;
                    align-items: center;
                    gap: 6px;
                    font-size: 14px;
                    font-weight: 700;
                    color: #4C4A38;
                    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.03);
                    white-space: nowrap;
                    text-decoration: none;
                    cursor: pointer;
                    transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
                }

                .stat-card:hover,
                .stat-card:focus-visible {
                    color: var(--color-text-dark);
                    border-color: #B9B39E;
                    box-shadow: 0 4px 12px rgba(43, 46, 40, 0.10);
                    transform: translateY(-1px);
                    outline: none;
                }

                .stat-val {
                    font-size: 14px;
                    font-weight: 700;
                    font-family: inherit;
                    color: inherit;
                }

                .stat-label {
                    font-size: 14px;
                    font-weight: 700;
                    font-family: inherit;
                    color: inherit;
                    margin: 0;
                }

                /* Content cards */
                .content-section {
                    background-color: var(--bg-card);
                    border: 1px solid var(--border-light);
                    border-radius: 10px;
                    margin-bottom: 20px;
                    overflow: hidden;
                }

                .section-head {
                    padding: 18px 24px;
                    border-bottom: 1px solid var(--border-light);
                }

                .section-title {
                    font-size: 14px;
                    font-weight: 600;
                    color: var(--color-text-dark);
                }

                .section-body {
                    padding: 0;
                }

                .section-row {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    padding: 14px 24px;
                    border-bottom: 1px solid #F5F2EA;
                    font-size: 13px;
                    color: var(--color-text-muted);
                }

                .section-row:last-child {
                    border-bottom: none;
                }

                .row-time {
                    font-weight: 600;
                    color: var(--color-text-dark);
                    min-width: 44px;
                }

                /* Shortcuts */
                .shortcut-list {
                    display: flex;
                    gap: 12px;
                    padding: 18px 24px;
                    flex-wrap: wrap;
                }

                .shortcut-btn {
                    padding: 8px 16px;
                    background-color: #FAF8F2;
                    border: 1px solid var(--border-light);
                    border-radius: 6px;
                    font-size: 12.5px;
                    font-weight: 500;
                    color: var(--color-text-dark);
                    text-decoration: none;
                    transition: all 0.18s;
                    cursor: pointer;
                }

                .shortcut-btn:hover {
                    background-color: var(--sidebar-bg);
                    color: #FFF;
                    border-color: var(--sidebar-bg);
                }
            </style>
            <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/staff-operations.css?v=20261103-reception-title">
        <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-workspace.css?v=20261112-type-5">
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script defer src="${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261112-black-11"></script>
<%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-workspace-headings.css?v=20261112-css-compat-11">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>

        <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
        <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}" class="admin-operations-page">

            <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <!-- ═══ SIDEBAR ═══ -->
            <%-- Khai báo thẻ aside và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <aside class="sidebar">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sidebar-brand">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="brand-script">The Grand Haven</span>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="brand-sub">Staff Operations</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sidebar-section-label">Admin Workspace</div>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="sidebar-shift-badge">On shift &middot; 07:00&ndash;15:00</span>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-nav">
                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <%@ include file="fragments/analytics-nav.jspf" %>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/dashboard" class="active" id="nav-dashboard">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <rect x="3" y="3" width="7" height="7" />
                                <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <rect x="14" y="3" width="7" height="7" />
                                <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <rect x="14" y="14" width="7" height="7" />
                                <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <rect x="3" y="14" width="7" height="7" />
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                            Dashboard
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/staff" id="nav-staff">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                <%-- Khai báo thẻ circle và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <circle cx="9" cy="7" r="4" />
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                            Staff accounts &amp; roles
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/master-data" id="nav-masterdata">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <%-- Khai báo thẻ ellipse và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <ellipse cx="12" cy="5" rx="9" ry="3" />
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3" />
                                <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5" />
                            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                            </svg>
                            Master data
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sidebar-section-label" style="padding-top: 16px;">STAFF MANAGEMENT</div>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-nav">
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="button" class="sidebar-menu-toggle ${param.expand eq 'therapist' ? 'active is-expanded' : ''}" id="nav-therapist"
                                aria-controls="subnav-therapist" aria-expanded="${param.expand eq 'therapist'}"
                                onclick="toggleTherapistMenu(event)">
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span>Spa Therapists</span><span class="expand-arrow" aria-hidden="true">⌄</span>
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        </button>
                        <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <ul class="sidebar-subnav ${param.expand eq 'therapist' ? 'is-open' : ''}" id="subnav-therapist">
                            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <li><a href="${pageContext.request.contextPath}/admin/staff?role=Spa+Therapist&amp;view=schedule">My schedule</a></li>
                            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <li><a href="${pageContext.request.contextPath}/admin/staff?role=Spa+Therapist&amp;view=services">Spa treatments</a></li>
                        <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                        </ul>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=dashboard" id="nav-receptionist">
                            Receptionists
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/staff?role=Chef" id="nav-chef">
                            Kitchen &amp; delivery
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=dashboard" id="nav-housekeeper">
                            Housekeepers
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
                    </li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sidebar-property">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="prop-label">Property</div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="prop-name">The Grand Haven</div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="prop-meta">24 Sep 2026 · Island time</div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sidebar-user" id="sidebarUserBox" style="position: relative;">
                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <!-- Profile Popover -->
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="profilePopover"
                        style="display: none; position: absolute; bottom: 100%; left: 14px; right: 14px; margin-bottom: 8px; background: #242B1E; border: 1px solid rgba(255,255,255,0.18); border-radius: 8px; padding: 14px; box-shadow: 0 10px 25px rgba(0,0,0,0.5); z-index: 1000;">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div style="font-size: 13px; font-weight: 600; color: #FFFFFF; margin-bottom: 2px;">Sofia Mendes
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div style="font-size: 11px; color: rgba(255,255,255,0.65); margin-bottom: 8px;">System
                            Administrator</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div
                            style="font-size: 10.5px; color: #A8DFC0; background: rgba(53,100,78,0.5); padding: 3px 8px; border-radius: 4px; display: inline-block; margin-bottom: 12px;">
                            On shift &middot; 07:00&ndash;15:00</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div style="border-top: 1px solid rgba(255,255,255,0.12); padding-top: 10px;">
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            <form action="${pageContext.request.contextPath}/auth/logout" method="POST"
                                style="margin: 0;">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                <button type="submit"
                                    style="width: 100%; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.2); color: #FFF; padding: 6px 12px; border-radius: 4px; font-size: 11.5px; cursor: pointer; text-align: center; transition: all 0.15s;">
                                    Logout &rarr;
                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                </button>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            </form>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Đóng thẻ aside để kết thúc phần tử giao diện tương ứng. --%>
            </aside>

            <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <!-- ═══ MAIN ═══ -->
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="main-content">
                <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <!-- Topbar -->
                <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
                <header class="topbar">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="breadcrumb">Grand Haven / <span>Admin</span></div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="topbar-right">
                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <span class="topbar-date" id="topbarDate"></span>
                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <span class="pt-lang" data-lang-toggle
                              data-ctx="${pageContext.request.contextPath}"
                              title="Switch language / Đổi ngôn ngữ"
                              style="cursor:pointer;user-select:none;font-size:11px;font-weight:700;letter-spacing:0.5px;padding:3px 9px;border:1px solid #B9B39E;border-radius:20px;color:#4C4A38;background:#F5F2EA;transition:background .15s,color .15s;">
                          <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                          <c:set var="admLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
                          <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                          <span data-i18n="nav.lang_toggle">${admLang == 'vi' ? 'EN' : 'VIE'}</span>
                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                        </span>
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        <form action="${pageContext.request.contextPath}/auth/logout" method="POST" style="margin:0;">
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            <button type="submit" class="btn-logout-top" id="btn-admin-logout">Logout</button>
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        </form>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
                </header>

                <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <!-- Page Content -->
                <%-- Nội dung thay đổi theo tham số view: tổng quan, cảnh báo, audit hoặc duyệt quyền truy cập. --%>
                <main class="page-main">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="page-kicker">Admin Operations</div>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    <c:choose>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'alerts'}">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h1 class="page-title">System alerts</h1>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p class="page-sub">Review items that need an administrator decision.</p>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'audit'}">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h1 class="page-title">Audit trail</h1>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p class="page-sub">Read-only record of recent administrative activity.</p>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'reviews'}">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h1 class="page-title">Access reviews</h1>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p class="page-sub">Review current staff roles and account status. Open an account to update its access.</p>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        <c:otherwise>
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h1 class="page-title">Admin Dashboard</h1>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p class="page-sub">System administration · operational overview</p>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        </c:otherwise>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    </c:choose>

                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${empty param.view}">
                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <!-- Stats -->
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="stats-row">
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a class="stat-card" href="${pageContext.request.contextPath}/admin/staff" aria-label="View all staff accounts">
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="stat-val"><c:out value="${totalStaff != null ? totalStaff : '—'}" /></span>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="stat-label">staff accounts</span>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>

                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a class="stat-card" href="${pageContext.request.contextPath}/admin/dashboard?view=alerts" aria-label="View active alerts">
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="stat-val">5</span>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="stat-label">active alerts</span>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        </a>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>

                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    <c:choose>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'alerts'}">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="content-section">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-head"><div class="section-title">Alerts requiring review</div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-body">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">High</span> · 3 password reset requests are pending administrator review.</span></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">Medium</span> · <c:out value="${inactiveStaff}"/> <span>inactive staff accounts</span>.</span></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">Info</span> · 1 account is temporarily locked after repeated failed sign-in attempts.</span></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'audit'}">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="content-section">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-head"><div class="section-title">Recent immutable audit events</div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-body">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">10:21</span> · Role updated · user hk.elena · by <c:out value="${sessionScope.user != null ? sessionScope.user.fullName : 'admin'}" /></span></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">09:58</span> · Package Restore &amp; Renew activated · by <c:out value="${sessionScope.user != null ? sessionScope.user.fullName : 'admin'}" /></span></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">09:41</span> · Login blocked after 5 attempts · chef.temp</span></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><span class="row-time">09:16</span> · Staff-account access reviewed · reception.jane</span></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'reviews'}">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="content-section">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-head"><div class="section-title">Staff access records</div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="section-body">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="section-row"><span><c:out value="${totalStaff}"/> <span>staff accounts</span> · <c:out value="${activeStaff}"/> <span>Active</span> · <c:out value="${inactiveStaff}"/> <span>Inactive</span></span><a class="shortcut-btn" href="${pageContext.request.contextPath}/admin/staff?role=ALL&amp;status=all">Open staff accounts</a></div>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    <c:choose>
                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                        <c:when test="${accessReviewError}"><div class="section-row">Unable to load staff access records. Please reload the page.</div></c:when>
                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                        <c:when test="${empty accessReviewStaff}"><div class="section-row">No staff accounts are available for review.</div></c:when>
                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                        <c:otherwise>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div style="overflow-x:auto;"><table class="data-table" style="width:100%;border-collapse:collapse;">
                                                <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <thead><tr><th style="padding:16px;text-align:left;">Staff Name</th><th style="padding:16px;text-align:left;">Email Address</th><th style="padding:16px;text-align:left;">Assigned Role</th><th style="padding:16px;text-align:left;">Status</th><th style="padding:16px;text-align:left;">Actions</th></tr></thead>
                                                <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <tbody><c:forEach var="staff" items="${accessReviewStaff}">
                                                    <%-- Khai báo thẻ c:url và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <c:url var="reviewAccountUrl" value="/admin/staff"><c:param name="role" value="ALL"/><c:param name="status" value="all"/><c:param name="q" value="${staff.email}"/><c:param name="editAccountId" value="${staff.accountId}"/></c:url>
                                                    <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <tr><td style="padding:16px;border-top:1px solid #eee8dd;"><c:out value="${staff.fullName}"/></td><td style="padding:16px;"><c:out value="${staff.email}"/></td><td style="padding:16px;"><c:out value="${staff.roleName}"/></td><td style="padding:16px;"><c:choose><c:when test="${staff.active}">Active</c:when><c:otherwise>Inactive</c:otherwise></c:choose></td><td style="padding:16px;"><a class="shortcut-btn" href="<c:out value='${reviewAccountUrl}'/>">Review / Edit access</a></td></tr>
                                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                </c:forEach></tbody>
                                            <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                                            </table></div>
                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                        </c:otherwise>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    </c:choose>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        </c:when>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        <c:otherwise>
                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <!-- Account health -->
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="content-section">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-head">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-title">Account and master-data health</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-body">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span><c:out value="${activeStaff}"/> <span>Active</span> · <c:out value="${inactiveStaff}"/> <span>Inactive</span></span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span>4 villa categories · 3 active retreat packages · 12 spa services</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span>5 treatment rooms · 3 dining venues</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        </c:otherwise>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    </c:choose>

                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${empty param.view}">
                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <!-- Audit events -->
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="content-section">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-head">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-title">Recent immutable audit events</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-body">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span><span class="row-time">10:21</span> · Role updated · user hk.elena · by
                                    <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                    <c:out
                                        value="${sessionScope.user != null ? sessionScope.user.fullName : 'admin'}" />
                                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                </span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span><span class="row-time">09:58</span> · Package Restore &amp; Renew activated · by
                                    <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                    <c:out
                                        value="${sessionScope.user != null ? sessionScope.user.fullName : 'admin'}" />
                                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                </span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-row">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span><span class="row-time">09:41</span> · Login blocked after 5 attempts ·
                                    chef.temp</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>

                    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <!-- Shortcuts -->
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="content-section">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-head">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="section-title">Shortcuts</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="shortcut-list">
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/reception/dashboard" class="shortcut-btn">Reception operations</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/reception/checkout/invoice" class="shortcut-btn">Checkout &amp; payment</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/spa/therapist/schedule" class="shortcut-btn">Therapist schedule &amp; session outcomes</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/spa/reception" class="shortcut-btn">Spa bookings</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/fnb/chef/dashboard" class="shortcut-btn">Kitchen &amp; delivery</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/housekeeping/dashboard" class="shortcut-btn">Housekeeping operations</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/housekeeping/maintenance" class="shortcut-btn">Maintenance</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/revenue-dashboard" class="shortcut-btn">Revenue dashboard · UC24</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/report" class="shortcut-btn">Occupancy &amp; utilization report · UC25</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/staff" class="shortcut-btn"
                                id="shortcut-staff">Create staff account</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/dashboard?view=alerts" class="shortcut-btn" id="shortcut-alerts">Review system alerts</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/dashboard?view=audit" class="shortcut-btn" id="shortcut-audit">Open audit trail</a>
                            <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                            <a href="${pageContext.request.contextPath}/admin/master-data" class="shortcut-btn"
                                id="shortcut-masterdata">Manage master data</a>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Bắt đầu vùng nội dung chính của trang. --%>
                </main>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>

            <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
            <script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261104-access-review-9"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
            <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
            <script>
                // Display current date in topbar
                var admLangCk = (document.cookie.match('(^|;) ?lang=([^;]*)') || [])[2] ||
                               (document.cookie.match('(^|;) ?gh_lang=([^;]*)') || [])[2] || 'en';
                var admIsVi = admLangCk.startsWith('vi');
                const d = new Date();
                const opts = { day: 'numeric', month: 'short', year: 'numeric' };
                document.getElementById('topbarDate').textContent = d.toLocaleDateString(admIsVi ? 'vi-VN' : 'en-GB', opts);

                // Toggle profile popover
                function toggleProfileDropdown() {
                    const pop = document.getElementById('profilePopover');
                    if (pop) {
                        pop.style.display = (pop.style.display === 'none' || pop.style.display === '') ? 'block' : 'none';
                    }
                }
                function toggleTherapistMenu(event) {
                    event.preventDefault();
                    event.stopPropagation();
                    const menu = document.getElementById('subnav-therapist');
                    const button = document.getElementById('nav-therapist');
                    if (!menu || !button) return false;
                    const open = menu.classList.toggle('is-open');
                    button.classList.toggle('active', open);
                    button.classList.toggle('is-expanded', open);
                    button.setAttribute('aria-expanded', open ? 'true' : 'false');
                    return false;
                }
                document.addEventListener('click', function (e) {
                    const userBox = document.getElementById('sidebarUserBox');
                    const pop = document.getElementById('profilePopover');
                    if (pop && userBox && !userBox.contains(e.target)) {
                        pop.style.display = 'none';
                    }
                });
            <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
            </script>
        <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
        </body>

        <%-- Khai báo phần tử gốc của tài liệu HTML. --%>
        </html>
