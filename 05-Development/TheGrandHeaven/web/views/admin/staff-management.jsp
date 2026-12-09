<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  staff-management.jsp — Trang quản lý tài khoản nhân viên và vai trò.
  Module 1 · View; nhận danh sách, bộ lọc, cảnh báo và thông báo từ StaffManagementServlet.
  Các form GET lọc dữ liệu; form POST tạo/cập nhật/khóa tài khoản.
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
    <title>Staff Accounts &amp; Roles — The Grand Haven</title>
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta name="description" content="Manage staff accounts and role assignments — The Grand Haven Resort">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@600;700&family=Playfair+Display:wght@500;600;700&family=Inter:wght@300;400;500;600;700&family=Lora:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --sidebar-bg:     #2B3424;
            --sidebar-hover:  #3A4530;
            --sidebar-active: #4A5940;
            --sidebar-border: rgba(255,255,255,0.06);
            --bg-page:        #F5F4EF;
            --bg-card:        #FFFFFF;
            --color-text-dark: #2B2E28;
            --color-text-muted: #6B7265;
            --color-accent:   #B47C56;
            --border-light:   #E7E3D8;
            --color-green:    #2E7D32;
            --color-gray:     #757575;
            --admin-sidebar-width: 220px;
        }

        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg-page);
            color: var(--color-text-dark);
            -webkit-font-smoothing: antialiased;
            display: flex;
            min-height: 100vh;
        }


        .sidebar {
            width: var(--admin-sidebar-width);
            min-height: 100vh;
            background-color: var(--sidebar-bg);
            display: flex;
            flex-direction: column;
            flex-shrink: 0;
            position: fixed;
            top: 0; left: 0; bottom: 0;
            overflow-y: auto;
            scrollbar-gutter: stable;
            scrollbar-width: thin;
            scrollbar-color: rgba(255,255,255,0.2) transparent;
        }
        .sidebar::-webkit-scrollbar {
            width: 5px;
        }
        .sidebar::-webkit-scrollbar-thumb {
            background: rgba(255, 255, 255, 0.2);
            border-radius: 4px;
        }
        .sidebar::-webkit-scrollbar-track {
            background: transparent;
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
            color: rgba(255,255,255,0.65);
            text-transform: uppercase;
            margin-top: 5px;
            display: block;
        }

        .sidebar-section-label {
            font-size: 9px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
            color: rgba(255,255,255,0.3);
            padding: 20px 20px 8px;
        }

        .sidebar-nav { list-style: none; padding: 0 10px; }
        .sidebar-nav li a,
        .sidebar-nav li .sidebar-menu-toggle {
            display: flex;
            align-items: center;
            gap: 10px;
            width: 100%;
            box-sizing: border-box;
            padding: 10px 12px;
            border: 0;
            border-radius: 6px;
            background: transparent;
            text-decoration: none;
            text-align: left;
            font-size: 13px;
            font-weight: 500;
            color: rgba(255,255,255,0.65);
            transition: background 0.18s, color 0.18s;
            margin-bottom: 2px;
            cursor: pointer;
        }
        .sidebar-nav li a:hover,
        .sidebar-nav li .sidebar-menu-toggle:hover { background-color: var(--sidebar-hover); color: #FFF; }
        .sidebar-nav li a.active,
        .sidebar-nav li .sidebar-menu-toggle.active { background-color: var(--sidebar-active); color: #FFFFFF; font-weight: 600; }
        .sidebar-nav li a svg,
        .sidebar-nav li .sidebar-menu-toggle svg { opacity: 0.7; flex-shrink: 0; }
        .sidebar-nav li a.active svg,
        .sidebar-nav li .sidebar-menu-toggle.active svg { opacity: 1; }

        .sidebar-property {
            margin: auto 0 0;
            border-top: 1px solid var(--sidebar-border);
            padding: 16px 20px;
        }
        .prop-label { font-size: 9px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: rgba(255,255,255,0.3); margin-bottom: 4px; }
        .prop-name { font-size: 13px; font-weight: 600; color: #FFF; }
        .prop-meta { font-size: 11px; color: rgba(255,255,255,0.4); margin-top: 1px; }

        .sidebar-user {
            border-top: 1px solid var(--sidebar-border);
            padding: 14px 20px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .user-info-name { font-size: 13px; font-weight: 600; color: #FFF; }
        .user-info-link { font-size: 11px; color: rgba(255,255,255,0.4); text-decoration: none; }
        .user-info-link:hover { color: rgba(255,255,255,0.7); }


        .main-content {
            margin-left: var(--admin-sidebar-width);
            width: calc(100% - var(--admin-sidebar-width));
            min-width: 0;
            flex: 1;
            display: flex;
            flex-direction: column;
        }
        .main-content.is-reception-operations {
            box-sizing: border-box;
            height: 100dvh;
            min-inline-size: 0;
            overflow: hidden;
        }




        .main-content.is-housekeeping-operations,
        .main-content.is-chef-operations,
        .main-content.is-fnb-operations,
        .main-content.is-therapist-operations {
            height: auto !important;
            min-height: 100dvh;
            overflow: visible !important;
        }

        .topbar {
            background-color: var(--bg-card);
            border-bottom: 1px solid var(--border-light);
            height: 52px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 36px;
            position: sticky;
            top: 0;
            z-index: 100;
        }
        .breadcrumb { font-size: 12px; color: var(--color-text-muted); }
        .breadcrumb span { font-weight: 600; color: var(--color-text-dark); }
        .topbar-right {
            display: flex;
            align-items: center;
            gap: 18px;
            font-size: 12px;
            color: var(--color-text-muted);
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
        .btn-logout-top:hover { background-color: #F5F2EA; }

        .page-main { padding: 32px 40px 80px; }

        .page-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-end;
            margin-bottom: 28px;
        }
        .page-kicker { font-size: 10px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: var(--color-text-muted); margin-bottom: 4px; }
        .page-title { font-family: 'Playfair Display', serif; font-size: 30px; font-weight: 500; color: var(--color-text-dark); }

        .btn-add {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            padding: 10px 18px;
            background-color: var(--sidebar-bg);
            color: #FFF;
            border: none;
            border-radius: 6px;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            transition: background 0.18s;
            text-decoration: none;
        }
        .btn-add:hover { background-color: var(--sidebar-active); }


        .alert-success {
            background-color: #E8F5E9;
            color: #2E7D32;
            padding: 12px 18px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-size: 13.5px;
        }
        .spa-warn p { margin: 0 0 8px; line-height: 1.5; }
        .spa-warn .spa-warn-title { font-size: 15px; }
        .spa-warn-list { margin: 0 0 12px; padding-left: 20px; line-height: 1.6; }
        .spa-warn-actions { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
        .alert-error {
            background-color: #FFEBEE;
            color: #C62828;
            padding: 12px 18px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-size: 13.5px;
        }


        .metrics-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 24px; }
        .metric-card {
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
        }
        .metric-val { font-size: 14px; font-weight: 700; font-family: inherit; color: inherit; }
        .metric-label { font-size: 14px; font-weight: 700; font-family: inherit; color: inherit; margin: 0; text-transform: none; letter-spacing: normal; }


        .period-tabs-bar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 20px;
            background: #FFFFFF;
            padding: 10px 18px;
            border-radius: 8px;
            border: 1px solid var(--border-light);
            box-shadow: 0 1px 3px rgba(0,0,0,0.02);
        }
        .period-tabs-label {
            font-size: 12.5px;
            font-weight: 600;
            color: #4C4A38;
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .period-tabs {
            display: flex;
            gap: 8px;
        }
        .period-tab {
            padding: 6px 14px;
            border-radius: 5px;
            font-size: 12px;
            font-weight: 500;
            text-decoration: none;
            color: #6B7265;
            background: #F4F1EA;
            transition: all 0.15s;
        }
        .period-tab:hover {
            color: #2B2E28;
            background: #EAE6DC;
        }
        .period-tab.active {
            background: var(--sidebar-bg);
            color: #FFFFFF;
            font-weight: 600;
        }


        .capabilities-panel {
            background: #FFFFFF;
            border: 1px solid var(--border-light);
            border-radius: 10px;
            padding: 22px 24px;
            margin-bottom: 22px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.02);
        }
        .capabilities-header {
            margin-bottom: 16px;
        }
        .capabilities-title {
            font-size: 15px;
            font-weight: 600;
            color: var(--color-text-dark);
            margin-bottom: 4px;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .capabilities-desc {
            font-size: 13px;
            color: var(--color-text-muted);
            line-height: 1.5;
        }
        .capabilities-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 12px;
        }
        .capability-card {
            background: #FAF8F4;
            border: 1px solid #EAE5D9;
            border-radius: 8px;
            padding: 14px;
            transition: transform 0.15s, border-color 0.15s;
        }
        .capability-card:hover {
            transform: translateY(-2px);
            border-color: #D5CEBF;
            background: #FFFFFF;
        }
        .cap-title {
            font-size: 13px;
            font-weight: 600;
            color: #2D3328;
            margin-bottom: 6px;
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .cap-desc {
            font-size: 12px;
            color: #6E7467;
            line-height: 1.45;
        }


        .role-kpi-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 14px;
            margin-bottom: 22px;
        }
        .role-kpi-card {
            background: #FFFFFF;
            border: 1px solid #DDD8CC;
            border-radius: 10px;
            padding: 16px 18px;
            box-shadow: 0 1px 4px rgba(0,0,0,0.03);
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }
        .role-kpi-top {
            font-size: 11.5px;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            color: #6B7265;
            margin-bottom: 8px;
        }
        .role-kpi-val {
            font-family: 'Playfair Display', Georgia, serif;
            font-size: 24px;
            font-weight: 700;
            color: #2B3424;
            margin-bottom: 4px;
        }
        .role-kpi-sub {
            font-size: 11px;
            color: #8C897F;
        }

        .section-subheading {
            font-size: 14.5px;
            font-weight: 600;
            color: #2B2E28;
            margin: 24px 0 12px;
            display: flex;
            align-items: center;
            gap: 8px;
        }


        .toolbar-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 10px;
            padding: 14px 20px;
            margin-bottom: 20px;
            display: flex;
            gap: 14px;
            align-items: center;
            justify-content: space-between;
        }
        .search-group { display: flex; gap: 10px; flex: 1; max-width: 400px; }
        .input-search { flex: 1; padding: 9px 13px; border: 1px solid #DED8CC; border-radius: 6px; font-size: 13px; font-family: inherit; outline: none; }
        .input-search:focus { border-color: var(--sidebar-bg); }
        .filters-group { display: flex; gap: 12px; }
        .select-filter { padding: 9px 13px; border: 1px solid #DED8CC; border-radius: 6px; font-size: 13px; background-color: #FFF; font-family: inherit; outline: none; }
        .btn-filter { padding: 9px 16px; background-color: #FAF8F2; border: 1px solid #DED8CC; border-radius: 6px; font-size: 13px; font-weight: 600; cursor: pointer; transition: background 0.18s; }
        .btn-filter:hover { background-color: #F0EDE4; }


        .table-card { background-color: var(--bg-card); border: 1px solid var(--border-light); border-radius: 10px; overflow: hidden; }
        .data-table { width: 100%; border-collapse: collapse; text-align: left; }
        .data-table th { background-color: #FAF8F2; padding: 13px 18px; font-size: 10px; font-weight: 700; letter-spacing: 0.8px; text-transform: uppercase; color: #555E4E; border-bottom: 1px solid var(--border-light); }
        .data-table td { padding: 15px 18px; font-size: 13.5px; border-bottom: 1px solid #F5F2EA; vertical-align: middle; }
        .data-table tr:last-child td { border-bottom: none; }
        .data-table tr:hover td { background-color: #FCFBF7; }

        .role-badge { display: inline-block; padding: 3px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; }
        .role-therapist { background-color: #E8F5E9; color: #2E7D32; }
        .role-chef { background-color: #FFF3E0; color: #E65100; }
        .role-receptionist { background-color: #E3F2FD; color: #1565C0; }
        .role-housekeeper { background-color: #E0F2F1; color: #00695C; }
        .role-admin { background-color: #F3E5F5; color: #7B1FA2; }

        .status-pill { display: inline-flex; align-items: center; gap: 5px; font-size: 12px; font-weight: 600; }
        .status-dot { width: 7px; height: 7px; border-radius: 50%; }
        .status-pill.active { color: var(--color-green); }
        .status-pill.active .status-dot { background-color: var(--color-green); }
        .status-pill.inactive { color: var(--color-gray); }
        .status-pill.inactive .status-dot { background-color: var(--color-gray); }

        .table-actions { display: flex; gap: 6px; }
        .btn-edit { padding: 5px 12px; background: none; border: 1px solid #D5CEBF; border-radius: 4px; font-size: 12px; font-weight: 500; cursor: pointer; transition: all 0.15s; }
        .btn-edit:hover { background-color: #FAF8F2; }
        .btn-toggle { padding: 5px 12px; background: none; border: 1px solid #D5CEBF; border-radius: 4px; font-size: 12px; font-weight: 500; cursor: pointer; transition: all 0.15s; }
        .btn-toggle:hover { background-color: #FAF8F2; }


        .modal-overlay {
            position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
            background: rgba(0,0,0,0.48); display: none; justify-content: center;
            align-items: center; z-index: 9999; backdrop-filter: blur(4px);
        }
        .modal-dialog {
            background: #FFFFFF; border-radius: 14px; width: 100%; max-width: 520px;
            padding: 32px; box-shadow: 0 16px 40px rgba(0,0,0,0.18); position: relative;
        }
        .modal-title { font-family: 'Playfair Display', serif; font-size: 22px; margin-bottom: 22px; color: var(--color-text-dark); }
        .form-group { margin-bottom: 16px; }
        .form-label { display: block; font-size: 10px; font-weight: 700; letter-spacing: 0.8px; text-transform: uppercase; margin-bottom: 6px; color: var(--color-text-muted); }
        .form-input, .form-select { width: 100%; padding: 10px 13px; border: 1px solid #D5CEBF; border-radius: 6px; font-size: 13.5px; font-family: inherit; outline: none; transition: border 0.15s; }
        .form-input:focus, .form-select:focus { border-color: var(--sidebar-bg); }

        .rbac-preview {
            background-color: #FAF8F2; border: 1px solid #EAE3D2; border-radius: 7px;
            padding: 12px 14px; font-size: 12px; color: #555E4E; line-height: 1.5; margin-top: 10px;
        }
        .rbac-preview-title { font-weight: 700; margin-bottom: 3px; color: var(--color-text-dark); font-size: 12.5px; }

        .modal-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 24px; }
        .btn-secondary { padding: 9px 16px; border: 1px solid #D5CEBF; background: #FFF; border-radius: 6px; cursor: pointer; font-size: 13px; }
        .btn-primary { padding: 9px 20px; border: none; background: var(--sidebar-bg); color: #FFF; border-radius: 6px; cursor: pointer; font-size: 13px; font-weight: 600; transition: background 0.18s; }
        .btn-primary:hover { background-color: var(--sidebar-active); }


        .sidebar-subnav {
            list-style: none;
            padding: 0;
            margin: 0;
            max-height: 0;
            overflow: hidden;
            overflow-anchor: none;
            transition: max-height 0.25s cubic-bezier(0.4, 0, 0.2, 1);
        }
        .sidebar-subnav.is-open {
            max-height: 360px;
        }
        .sidebar-subnav li {
            list-style: none;
            margin: 0;
            padding: 0;
        }
        .sidebar-subnav li:first-child {
            margin-top: 2px;
        }
        .sidebar-subnav li:last-child {
            margin-bottom: 4px;
        }
        .sidebar-subnav li a,
        #subnav-reception li a,
        #subnav-housekeeping li a,
        #subnav-chef li a,
        #subnav-fnb li a,
        #subnav-therapist li a {
            display: flex;
            align-items: center;
            width: 100%;
            box-sizing: border-box;
            min-height: 34px;
            padding: 7px 12px 7px 22px;
            border-radius: 6px;
            text-decoration: none;
            font-family: 'Inter', sans-serif;
            font-size: 12.5px;
            font-weight: 500;
            line-height: 1.35;
            color: rgba(255,255,255,0.72);
            transition: background 0.15s, color 0.15s;
            margin-bottom: 2px;
        }
        .sidebar-subnav li a:hover,
        #subnav-reception li a:hover,
        #subnav-housekeeping li a:hover,
        #subnav-chef li a:hover,
        #subnav-fnb li a:hover,
        #subnav-therapist li a:hover {
            background-color: var(--sidebar-hover);
            color: #FFF;
        }
        .sidebar-subnav li a.active,
        #subnav-reception li a.active,
        #subnav-housekeeping li a.active,
        #subnav-chef li a.active,
        #subnav-fnb li a.active,
        #subnav-therapist li a.active {
            background-color: #62695E;
            color: #FFFFFF;
            font-weight: 600;
        }
        .sidebar-subnav li a .subnav-dot {
            display: none;
        }
        .sidebar-subnav li a.active .subnav-dot {
            background: #FFFFFF;
        }
        .sidebar-nav li a .expand-arrow,
        .sidebar-nav li .sidebar-menu-toggle .expand-arrow {
            margin-left: auto;
            opacity: 0.4;
            transition: transform 0.2s;
            flex-shrink: 0;
        }
        .sidebar-nav li a.is-expanded .expand-arrow,
        .sidebar-nav li .sidebar-menu-toggle.is-expanded .expand-arrow {
            transform: rotate(180deg);
            opacity: 0.7;
        }


        .staff-ops-frame-wrap {
            position: relative;
            width: 100%;
            min-height: calc(100vh - 52px);
            background: var(--bg-page);
        }
        .staff-ops-frame-wrap iframe {
            width: 100%;
            height: calc(100vh - 52px);
            border: none;
            display: block;
        }
        .staff-ops-header.is-hidden,
        .staff-ops-nav.is-hidden {
            display: none;
        }
        .page-main.is-reception-operations {
            display: flex;
            flex: 1 1 auto;
            box-sizing: border-box;
            inline-size: 100%;
            max-inline-size: none;
            min-height: 0;
            margin: 0;
            padding: 0 !important;
            overflow: hidden;
        }


        body > .main-content.is-reception-operations > main.page-main.is-reception-operations {
            flex: 1 1 0;
            inline-size: 100% !important;
            max-inline-size: none !important;
            block-size: calc(100dvh - 52px);
            min-inline-size: 0;
            margin: 0 !important;
            padding: 0 !important;
        }
        body > .main-content.is-housekeeping-operations > main.page-main.is-housekeeping-operations,
        body > .main-content.is-chef-operations > main.page-main.is-chef-operations,
        body > .main-content.is-fnb-operations > main.page-main.is-fnb-operations,
        body > .main-content.is-therapist-operations > main.page-main.is-therapist-operations {
            display: block;
            flex: none;
            block-size: auto;
            min-block-size: calc(100dvh - 52px);
            overflow: visible;
        }


        .main-content.is-therapist-operations > .page-main.is-therapist-operations {
            display: block !important;
            flex: none !important;
            block-size: auto !important;
            min-block-size: calc(100dvh - 52px);
            overflow: visible !important;
        }
        .staff-ops-frame-wrap.is-full-reception-operations,
        .staff-ops-frame-wrap.is-full-reception-operations iframe {
            min-width: 0;
            min-height: 0;
            height: 100%;
        }
        .staff-ops-frame-wrap.is-full-reception-operations {
            box-sizing: border-box;
            flex: 1 1 0;
            inline-size: 100%;
            max-inline-size: none;
            margin: 0;
            overflow: hidden;
        }
        .staff-ops-frame-wrap.is-full-reception-operations iframe {
            display: block;
            inline-size: 100%;
            max-inline-size: none;
            block-size: 100%;
            background: #F6F3EC;
        }
        body > .main-content.is-reception-operations .staff-ops-frame-wrap.is-full-reception-operations {
            inline-size: 100% !important;
            max-inline-size: none !important;
            margin: 0 !important;
        }
        .staff-ops-frame-wrap.is-full-housekeeping-operations,
        .staff-ops-frame-wrap.is-full-chef-operations,
        .staff-ops-frame-wrap.is-full-fnb-operations,
        .staff-ops-frame-wrap.is-full-therapist-operations {
            display: block;
            block-size: auto;
            min-block-size: calc(100dvh - 52px);
            overflow: visible;
        }


        .staff-ops-frame-wrap.is-full-housekeeping-operations iframe,
        .staff-ops-frame-wrap.is-full-chef-operations iframe,
        .staff-ops-frame-wrap.is-full-fnb-operations iframe,
        .staff-ops-frame-wrap.is-full-therapist-operations iframe {
            block-size: auto;
            min-block-size: calc(100dvh - 52px);
        }
        @media (max-width: 900px) {
            :root { --admin-sidebar-width: 190px; }
        }
        @media (max-width: 640px) {
            :root { --admin-sidebar-width: 170px; }
            .sidebar-nav { padding: 0 8px; }
            .sidebar-nav li a { padding-left: 10px; padding-right: 10px; }
        }
        .staff-ops-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 20px 40px 0;
        }
        .staff-ops-title-group {
            display: flex;
            flex-direction: column;
        }
        .staff-ops-badge {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 10px;
            font-weight: 700;
            letter-spacing: 0.5px;
            text-transform: uppercase;
            margin-bottom: 6px;
            width: fit-content;
        }
        .staff-ops-badge.is-reception {
            background: #E3F2FD;
            color: #1565C0;
        }
        .staff-ops-badge.is-housekeeping {
            background: #E0F2F1;
            color: #00695C;
        }
        .staff-ops-nav {
            display: flex;
            gap: 4px;
            padding: 12px 40px 0;
            border-bottom: 1px solid var(--border-light);
            background: var(--bg-card);
            margin: 0 -40px;
            padding-left: 40px;
            padding-right: 40px;
        }
        .staff-ops-nav a {
            padding: 10px 16px;
            font-size: 12.5px;
            font-weight: 500;
            color: var(--color-text-muted);
            text-decoration: none;
            border-bottom: 2px solid transparent;
            transition: all 0.15s;
            white-space: nowrap;
        }
        .staff-ops-nav a:hover {
            color: var(--color-text-dark);
        }
        .staff-ops-nav a.is-active {
            color: var(--color-text-dark);
            font-weight: 600;
            border-bottom-color: var(--sidebar-bg);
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
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}" class="admin-operations-page staff-accounts-page ${not empty param.view and param.view ne 'staff' ? 'admin-workspace-active' : ''}">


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
                <a href="${pageContext.request.contextPath}/admin/dashboard" id="nav-dashboard">
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
                    Dashboard
                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                </a>
            <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
            </li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li>
                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                <a href="${pageContext.request.contextPath}/admin/staff" class="${empty param.view || param.view eq 'staff' ? 'active' : ''}" id="nav-staff">
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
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
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><ellipse cx="12" cy="5" rx="9" ry="3"/><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/></svg>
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
                <button type="button" class="sidebar-menu-toggle ${(param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff') ? 'active is-expanded' : ''}" id="nav-therapist"
                   aria-controls="subnav-therapist" aria-expanded="${(param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff') ? 'true' : 'false'}"
                   onclick="return toggleSubnav(event, 'subnav-therapist')">
                    Spa Therapists
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg class="expand-arrow" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                </button>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-subnav ${(param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff') ? 'is-open' : ''}" id="subnav-therapist">
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Spa+Therapist&view=schedule" class="${param.role eq 'Spa Therapist' && param.view eq 'schedule' ? 'active' : ''}">My schedule</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Spa+Therapist&view=services" class="${param.role eq 'Spa Therapist' && param.view eq 'services' ? 'active' : ''}">Spa treatments</a></li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>
            <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
            </li>

            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="sidebar-menu-toggle ${(param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff') ? 'active is-expanded' : ''}" id="nav-receptionist"
                   aria-controls="subnav-reception" aria-expanded="${(param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff') ? 'true' : 'false'}"
                   onclick="return toggleSubnav(event, 'subnav-reception')">
                    Receptionists
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg class="expand-arrow" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                </button>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-subnav ${(param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff') ? 'is-open' : ''}" id="subnav-reception">
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=dashboard" class="${param.role eq 'Receptionist' && param.view eq 'dashboard' ? 'active' : ''}">Dashboard</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=arrivals" class="${param.role eq 'Receptionist' && param.view eq 'arrivals' ? 'active' : ''}">Arrivals & check-in</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=bookings" class="${param.role eq 'Receptionist' && param.view eq 'bookings' ? 'active' : ''}">Bookings</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=villas" class="${param.role eq 'Receptionist' && param.view eq 'villas' ? 'active' : ''}">Villa status</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=spa" class="${param.role eq 'Receptionist' && param.view eq 'spa' ? 'active' : ''}">Spa & Therapy</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=checkout" class="${param.role eq 'Receptionist' && param.view eq 'checkout' ? 'active' : ''}">Checkout & invoice</a></li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>
            <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
            </li>
            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="sidebar-menu-toggle ${(param.role eq 'Chef' && not empty param.view && param.view ne 'staff') ? 'active is-expanded' : ''}" id="nav-chef"
                   aria-controls="subnav-chef" aria-expanded="${(param.role eq 'Chef' && not empty param.view && param.view ne 'staff') ? 'true' : 'false'}"
                   onclick="return toggleSubnav(event, 'subnav-chef')">
                    Kitchen &amp; delivery
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg class="expand-arrow" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                </button>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-subnav ${(param.role eq 'Chef' && not empty param.view && param.view ne 'staff') ? 'is-open' : ''}" id="subnav-chef">
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Chef&view=dashboard" class="${param.role eq 'Chef' && param.view eq 'dashboard' ? 'active' : ''}">Meal operations</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Chef&view=queue" class="${param.role eq 'Chef' && param.view eq 'queue' ? 'active' : ''}">Preparation queue</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Chef&view=details" class="${param.role eq 'Chef' && param.view eq 'details' ? 'active' : ''}">Meal order details</a></li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>
            <%-- Đóng thẻ li để kết thúc phần tử giao diện tương ứng. --%>
            </li>

            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <li>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="sidebar-menu-toggle ${(param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff') ? 'active is-expanded' : ''}" id="nav-housekeeper"
                   aria-controls="subnav-housekeeping" aria-expanded="${(param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff') ? 'true' : 'false'}"
                   onclick="return toggleSubnav(event, 'subnav-housekeeping')">
                    Housekeepers
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg class="expand-arrow" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                </button>
                <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <ul class="sidebar-subnav ${(param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff') ? 'is-open' : ''}" id="subnav-housekeeping">
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=dashboard" class="${param.role eq 'Housekeeper' && param.view eq 'dashboard' ? 'active' : ''}">Dashboard</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=cleaning" class="${param.role eq 'Housekeeper' && param.view eq 'cleaning' ? 'active' : ''}">Cleaning tasks</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=minibar" class="${param.role eq 'Housekeeper' && param.view eq 'minibar' ? 'active' : ''}">Minibar & amenity</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=laundry" class="${param.role eq 'Housekeeper' && param.view eq 'laundry' ? 'active' : ''}">Laundry service</a></li>
                    <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <li><a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=maintenance" class="${param.role eq 'Housekeeper' && param.view eq 'maintenance' ? 'active' : ''}">Maintenance reports</a></li>
                <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                </ul>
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
            


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div id="profilePopover" style="display: none; position: absolute; bottom: 100%; left: 14px; right: 14px; margin-bottom: 8px; background: #242B1E; border: 1px solid rgba(255,255,255,0.18); border-radius: 8px; padding: 14px; box-shadow: 0 10px 25px rgba(0,0,0,0.5); z-index: 1000;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="font-size: 13px; font-weight: 600; color: #FFFFFF; margin-bottom: 2px;">Sofia Mendes</div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="font-size: 11px; color: rgba(255,255,255,0.65); margin-bottom: 8px;">System Administrator</div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="font-size: 10.5px; color: #A8DFC0; background: rgba(53,100,78,0.5); padding: 3px 8px; border-radius: 4px; display: inline-block; margin-bottom: 12px;">On shift &middot; 07:00&ndash;15:00</div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="border-top: 1px solid rgba(255,255,255,0.12); padding-top: 10px;">
                    <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                    <form action="${pageContext.request.contextPath}/auth/logout" method="POST" style="margin: 0;">
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="submit" style="width: 100%; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.2); color: #FFF; padding: 6px 12px; border-radius: 4px; font-size: 11.5px; cursor: pointer; text-align: center; transition: all 0.15s;">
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


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="main-content ${param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff' ? 'is-reception-operations' : ''} ${(param.role eq 'Receptionist' || param.role eq 'Housekeeper' || param.role eq 'Chef' || param.role eq 'F&B Staff' || param.role eq 'Spa Therapist') && not empty param.view && param.view ne 'staff' ? 'is-staff-operations' : ''} ${param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff' ? 'is-housekeeping-operations' : ''} ${param.role eq 'Chef' && not empty param.view && param.view ne 'staff' ? 'is-chef-operations' : ''} ${param.role eq 'F&B Staff' && not empty param.view && param.view ne 'staff' ? 'is-fnb-operations' : ''} ${param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff' ? 'is-therapist-operations' : ''}">

        <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
        <header class="topbar">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="breadcrumb">Grand Haven / <span>Admin</span></div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="topbar-right">
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span id="topbarDate"></span>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="pt-lang" data-lang-toggle
                      data-ctx="${pageContext.request.contextPath}"
                      title="Switch language / Đổi ngôn ngữ"
                      style="cursor:pointer;user-select:none;font-size:11px;font-weight:700;letter-spacing:0.5px;padding:3px 9px;border:1px solid #B9B39E;border-radius:20px;color:#4C4A38;background:#F5F2EA;transition:background .15s,color .15s;">
                  <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                  <c:set var="smLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
                  <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                  <span data-i18n="nav.lang_toggle">${smLang == 'vi' ? 'EN' : 'VIE'}</span>
                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                </span>
                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                <form action="${pageContext.request.contextPath}/auth/logout" method="POST" style="margin:0;">
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-logout-top" id="btn-staff-logout">Logout</button>
                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                </form>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
        </header>

<%-- Khu vực chính: tùy role/view có thể hiện danh sách nhân viên hoặc workspace vận hành. --%>
<main class="page-main ${param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff' ? 'is-reception-operations' : ''} ${(param.role eq 'Receptionist' || param.role eq 'Housekeeper' || param.role eq 'Chef' || param.role eq 'F&B Staff' || param.role eq 'Spa Therapist') && not empty param.view && param.view ne 'staff' ? 'is-staff-operations' : ''} ${param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff' ? 'is-housekeeping-operations' : ''} ${param.role eq 'Chef' && not empty param.view && param.view ne 'staff' ? 'is-chef-operations' : ''} ${param.role eq 'F&B Staff' && not empty param.view && param.view ne 'staff' ? 'is-fnb-operations' : ''} ${param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff' ? 'is-therapist-operations' : ''}">


            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.role eq 'Spa Therapist' && not empty param.view && param.view ne 'staff'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-frame-wrap is-full-staff-operations is-full-therapist-operations">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="therapistFrameUrl" value="${pageContext.request.contextPath}/spa/therapist/schedule?embed=admin" />
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${param.view eq 'services'}"><c:set var="therapistFrameUrl" value="${pageContext.request.contextPath}/spa-services?embed=admin" /></c:if>
                    <%-- Khai báo thẻ iframe và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <iframe src="${therapistFrameUrl}"
                            id="staffOpsFrame" title="Therapist workspace — Admin oversight"></iframe>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>

            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.role eq 'Receptionist' && not empty param.view && param.view ne 'staff'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-header is-hidden">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="staff-ops-title-group">
                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <span class="staff-ops-badge is-reception">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                            Reception Operations
                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                        </span>
                        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                        <h1 class="page-title" style="font-size: 24px;">
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            <c:choose>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'dashboard'}">Reception Dashboard</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'arrivals'}">Arrivals &amp; Check-in</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'bookings'}">Bookings</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'villas'}">Villa Status Board</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'spa'}">Spa &amp; Therapy</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'checkout'}">Checkout &amp; Invoice</c:when>
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            </c:choose>
                        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                        </h1>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=staff" class="btn-add" style="font-size: 12px; padding: 8px 14px;">
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                        Staff accounts
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    </a>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khai báo thẻ nav và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <nav class="staff-ops-nav is-hidden">
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=dashboard" class="${param.view eq 'dashboard' ? 'is-active' : ''}">Dashboard</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=arrivals" class="${param.view eq 'arrivals' ? 'is-active' : ''}">Arrivals</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=bookings" class="${param.view eq 'bookings' ? 'is-active' : ''}">Bookings</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=villas" class="${param.view eq 'villas' ? 'is-active' : ''}">Villa status</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=spa" class="${param.view eq 'spa' ? 'is-active' : ''}">Spa &amp; Therapy</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&view=checkout" class="${param.view eq 'checkout' ? 'is-active' : ''}">Checkout</a>
                <%-- Đóng thẻ nav để kết thúc phần tử giao diện tương ứng. --%>
                </nav>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-frame-wrap is-full-reception-operations">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="rcFrameUrl" value="${pageContext.request.contextPath}" />
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    <c:choose>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'arrivals'}"><c:set var="rcFrameUrl" value="${rcFrameUrl}/reception/arrivals?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'bookings'}"><c:set var="rcFrameUrl" value="${rcFrameUrl}/reception/bookings?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'villas'}"><c:set var="rcFrameUrl" value="${rcFrameUrl}/reception/villas?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'spa'}"><c:set var="rcFrameUrl" value="${rcFrameUrl}/spa/reception?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'checkout'}"><c:set var="rcFrameUrl" value="${rcFrameUrl}/reception/checkout/invoice?embed=admin" /></c:when>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        <c:otherwise><c:set var="rcFrameUrl" value="${rcFrameUrl}/reception/dashboard?embed=admin" /></c:otherwise>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    </c:choose>
                    <%-- Khai báo thẻ iframe và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <iframe src="${rcFrameUrl}" id="staffOpsFrame" title="Reception workspace — Admin oversight"></iframe>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>

            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.role eq 'Housekeeper' && not empty param.view && param.view ne 'staff'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-header is-hidden">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="staff-ops-title-group">
                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <span class="staff-ops-badge is-housekeeping">
                            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
                            Housekeeping Operations
                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                        </span>
                        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                        <h1 class="page-title" style="font-size: 24px;">
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            <c:choose>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'dashboard'}">Housekeeping Dashboard</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'cleaning'}">Cleaning Tasks</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'minibar'}">Minibar &amp; Amenity</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'laundry'}">Laundry Service</c:when>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${param.view eq 'maintenance'}">Maintenance Reports</c:when>
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            </c:choose>
                        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                        </h1>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=staff" class="btn-add" style="font-size: 12px; padding: 8px 14px;">
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                        Staff accounts
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    </a>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khai báo thẻ nav và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <nav class="staff-ops-nav is-hidden">
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=dashboard" class="${param.view eq 'dashboard' ? 'is-active' : ''}">Dashboard</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=cleaning" class="${param.view eq 'cleaning' ? 'is-active' : ''}">Cleaning tasks</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=minibar" class="${param.view eq 'minibar' ? 'is-active' : ''}">Minibar</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=laundry" class="${param.view eq 'laundry' ? 'is-active' : ''}">Laundry</a>
                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                    <a href="${pageContext.request.contextPath}/admin/staff?role=Housekeeper&view=maintenance" class="${param.view eq 'maintenance' ? 'is-active' : ''}">Maintenance</a>
                <%-- Đóng thẻ nav để kết thúc phần tử giao diện tương ứng. --%>
                </nav>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-frame-wrap is-full-reception-operations is-full-staff-operations is-full-housekeeping-operations">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hkFrameUrl" value="${pageContext.request.contextPath}" />
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    <c:choose>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'cleaning'}"><c:set var="hkFrameUrl" value="${hkFrameUrl}/housekeeping/tasks?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'minibar'}"><c:set var="hkFrameUrl" value="${hkFrameUrl}/housekeeping/minibar?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'laundry'}"><c:set var="hkFrameUrl" value="${hkFrameUrl}/housekeeping/laundry?embed=admin" /></c:when>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${param.view eq 'maintenance'}"><c:set var="hkFrameUrl" value="${hkFrameUrl}/housekeeping/maintenance?embed=admin" /></c:when>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        <c:otherwise><c:set var="hkFrameUrl" value="${hkFrameUrl}/housekeeping/dashboard?embed=admin" /></c:otherwise>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    </c:choose>
                    <%-- Khai báo thẻ iframe và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <iframe src="${hkFrameUrl}" id="staffOpsFrame" title="Housekeeping workspace — Admin oversight"></iframe>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>


            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.role eq 'F&B Staff' && not empty param.view && param.view ne 'staff'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-frame-wrap is-full-reception-operations is-full-staff-operations is-full-fnb-operations">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="fnbFrameUrl" value="${pageContext.request.contextPath}/fnb/chef/dashboard?embed=admin" />
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${param.view eq 'queue' || param.view eq 'details'}"><c:set var="fnbFrameUrl" value="${fnbFrameUrl}#queue" /></c:if>
                    <%-- Khai báo thẻ iframe và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <iframe src="${fnbFrameUrl}"
                            id="staffOpsFrame" title="F&amp;B workspace — Admin oversight"></iframe>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>


            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.role eq 'Chef' && not empty param.view && param.view ne 'staff'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="staff-ops-frame-wrap is-full-reception-operations is-full-staff-operations is-full-chef-operations">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="chefFrameUrl" value="${pageContext.request.contextPath}/fnb/chef/dashboard?embed=admin" />
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${param.view eq 'queue' || param.view eq 'details'}"><c:set var="chefFrameUrl" value="${chefFrameUrl}#queue" /></c:if>
                    <%-- Khai báo thẻ iframe và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <iframe src="${chefFrameUrl}"
                            id="staffOpsFrame" title="Chef workspace — Admin oversight"></iframe>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>






    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    <c:if test="${empty param.view || param.view eq 'staff' || empty param.role || param.role eq 'ALL' || (param.role ne 'Receptionist' && param.role ne 'Housekeeper' && param.role ne 'Chef' && param.role ne 'F&B Staff' && param.role ne 'Spa Therapist')}">


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="page-header">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="page-kicker">Admin Operations</div>
                    <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                    <h1 class="page-title">
                        Staff Accounts &amp; Roles
                    <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                    </h1>
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="page-subtitle" id="pageSubtitle">
                        RBAC administration &middot; <span id="accountCountText"><c:out value="${metricTotal != null ? metricTotal : (not empty staffList ? staffList.size() : 0)}"/> accounts</span>
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    </p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="display: flex; gap: 10px; align-items: center;">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-add" onclick="openAddModal()" id="btn-add-staff">
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                        Add New Staff
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    </button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Thông báo kết quả tạo/cập nhật nhân viên, lỗi và cảnh báo lịch spa. --%>
            <c:if test="${param.message eq 'staff_created'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-success">Tài khoản nhân viên mới đã được tạo thành công với vai trò phân quyền hệ thống.</div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.message eq 'staff_updated'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-success">Thông tin và phân quyền nhân viên đã được cập nhật thành công.</div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${param.message eq 'status_updated'}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-success">Trạng thái tài khoản đã được cập nhật.</div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${not empty error}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-error"><c:out value="${error}"/></div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Module 3 (gói B): therapist còn buổi spa sắp tới → cảnh báo + xác nhận lần hai (không chặn hẳn) --%>
            <c:if test="${not empty spaWarnSessions}">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="alert-error spa-warn" role="alert">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="spa-warn-title">Trị liệu viên <strong><c:out value="${spaWarnName}"/></strong> còn ${spaWarnSessions.size()} buổi spa sắp tới.</p>
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p>Khoá tài khoản sẽ KHÔNG tự huỷ các buổi này — khách vẫn thấy lịch và không ai thực hiện. Nên đổi trị liệu viên (màn Lễ tân &rarr; Spa của phòng) hoặc huỷ buổi (workspace Therapist) trước khi khoá.</p>
                    <%-- Khai báo thẻ ul và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <ul class="spa-warn-list">
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach items="${spaWarnSessions}" var="ws">
                            <%-- Khai báo thẻ li và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <li>#${ws.sessionId} &middot; <c:out value="${ws.dateLabel}"/> <c:out value="${ws.rangeLabel}"/> &middot; <c:out value="${ws.serviceName}"/> &middot; <c:out value="${ws.guestName}"/><c:if test="${not empty ws.villaNumber}"> (Villa <c:out value="${ws.villaNumber}"/>)</c:if></li>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Đóng thẻ ul để kết thúc phần tử giao diện tương ứng. --%>
                    </ul>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="spa-warn-actions">
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a class="btn-edit" href="${pageContext.request.contextPath}/admin/staff?role=Receptionist&amp;view=spa">Mở màn Spa của lễ tân</a>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a class="btn-edit" href="${pageContext.request.contextPath}/admin/staff?role=Spa%20Therapist&amp;view=schedule">Mở workspace Therapist</a>
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        <form action="${pageContext.request.contextPath}/admin/staff/toggle" method="POST" style="display:inline;">
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="targetId" value="${spaWarnTargetId}" />
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="isActive" value="false" />
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="confirmSpa" value="1" />
                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            <button type="submit" class="btn-toggle"
                                    onclick="return confirm('Vẫn khoá tài khoản dù còn ${spaWarnSessions.size()} buổi spa sắp tới?')">Vẫn khoá tài khoản</button>
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        </form>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>


            <%-- Bộ lọc GET tìm kiếm nhân viên theo từ khóa, vai trò và trạng thái. --%>
            <form action="${pageContext.request.contextPath}/admin/staff" method="GET" class="toolbar-card" id="filterForm">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="search-group">
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" name="q" id="searchInput" class="input-search" value="<c:out value='${param.q}'/>" placeholder="Search by name, email, phone or role…" autocomplete="off" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="filters-group">
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="role" id="roleFilter" class="select-filter">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="ALL">All Roles</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Spa Therapist" <c:if test="${param.role eq 'Spa Therapist'}">selected</c:if>>Spa Therapist</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Chef" <c:if test="${param.role eq 'Chef'}">selected</c:if>>Chef</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Receptionist" <c:if test="${param.role eq 'Receptionist'}">selected</c:if>>Receptionist</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Housekeeper" <c:if test="${param.role eq 'Housekeeper'}">selected</c:if>>Housekeeper</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="F&B Staff" <c:if test="${param.role eq 'F&B Staff'}">selected</c:if>>F&B Staff</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Admin" <c:if test="${param.role eq 'Admin'}">selected</c:if>>Admin</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="status" id="statusFilter" class="select-filter">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="all">All Statuses</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="active" <c:if test="${param.status eq 'active'}">selected</c:if>>Active</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="inactive" <c:if test="${param.status eq 'inactive'}">selected</c:if>>Inactive</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-filter" id="btn-filter">Filter</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="table-card">
                <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <table class="data-table" id="staffTable">
                    <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <thead>
                        <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <tr>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Staff Name</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Email Address</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Phone</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Assigned Role</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Status</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Actions</th>
                        <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                        </tr>
                    <%-- Đóng thẻ thead để kết thúc phần tử giao diện tương ứng. --%>
                    </thead>
                    <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <tbody>
                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                        <c:choose>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            <c:when test="${not empty staffList}">
                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                <c:forEach var="staff" items="${staffList}">
                                    <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <tr data-role="<c:out value='${staff.roleName}'/>" data-status="${staff.active ? 'active' : 'inactive'}">
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td translate="no"><strong><c:out value="${staff.fullName}"/></strong></td>
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td translate="no"><c:out value="${staff.email}"/></td>
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td><c:out value="${not empty staff.phone ? staff.phone : '—'}"/></td>
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td>
                                             <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                             <c:choose>
                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                <c:when test="${staff.roleName eq 'Spa Therapist'}"><span class="role-badge role-therapist">Spa Therapist</span></c:when>
                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                <c:when test="${staff.roleName eq 'Chef'}"><span class="role-badge role-chef">Chef</span></c:when>
                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                <c:when test="${staff.roleName eq 'Receptionist'}"><span class="role-badge role-receptionist">Receptionist</span></c:when>
                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                <c:when test="${staff.roleName eq 'Housekeeper'}"><span class="role-badge role-housekeeper">Housekeeper</span></c:when>
                                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                <c:when test="${staff.roleName eq 'F&B Staff'}"><span class="role-badge role-chef">F&B Staff</span></c:when>
                                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                <c:otherwise><span class="role-badge role-admin"><c:out value="${staff.roleName}"/></span></c:otherwise>
                                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                            </c:choose>
                                        <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                        </td>
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td>
                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <span class="status-pill <c:out value='${staff.active ? "active" : "inactive"}'/>"> 
                                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <span class="status-dot"></span>
                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                <c:out value="${staff.active ? 'Active' : 'Inactive'}"/>
                                            <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                            </span>
                                        <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                        </td>
                                        <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <td>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="table-actions">
                                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                <button type="button" class="btn-edit"
                                                        data-edit-account-id="${staff.accountId}" onclick="openEditModal('${staff.accountId}','${staff.fullName}','${staff.email}','${staff.phone}','${staff.roleName}')">
                                                    Edit
                                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                </button>
                                                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                                <form action="${pageContext.request.contextPath}/admin/staff/toggle" method="POST" style="display:inline;">
                                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                    <input type="hidden" name="targetId" value="${staff.accountId}" />
                                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                    <input type="hidden" name="isActive" value="${!staff.active}" />
                                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                    <button type="submit" class="btn-toggle"
                                                            data-confirm="Are you sure you want to change this account activation status?"
                                                            onclick="return confirm(this.getAttribute('data-confirm'))">
                                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                        <c:out value="${staff.active ? 'Deactivate' : 'Activate'}"/>
                                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                    </button>
                                                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                                </form>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                        </td>
                                    <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                    </tr>
                                <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                </c:forEach>
                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                            </c:when>
                            <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                            <c:otherwise>
                                <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <tr>
                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <td colspan="6" style="text-align:center; padding:36px; color:var(--color-text-muted);">
                                        Không tìm thấy tài khoản nhân viên nào khớp với điều kiện lọc.
                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                    </td>
                                <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                </tr>
                            <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                            </c:otherwise>
                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                        </c:choose>
                    <%-- Đóng thẻ tbody để kết thúc phần tử giao diện tương ứng. --%>
                    </tbody>
                <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                </table>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>

            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
        <%-- Bắt đầu vùng nội dung chính của trang. --%>
        </main>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="staffModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3 class="modal-title" id="modalTitle">Add New Staff</h3>
            <%-- Form POST lưu thông tin tài khoản nhân viên và vai trò được gán. --%>
            <form id="staffForm" action="${pageContext.request.contextPath}/admin/staff/save" method="POST">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" id="hiddenAccountId" name="accountId" value="0" />

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="form-label" for="inputFullName">Họ và Tên</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" id="inputFullName" name="fullName" class="form-input" required placeholder="VD: Nguyễn Thị Mai" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="form-label" for="inputEmail">Email</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="email" id="inputEmail" name="email" class="form-input" required placeholder="VD: mai.nguyen@thegrandhaven.com" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="form-label" for="inputPhone">Số Điện Thoại</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" id="inputPhone" name="phone" class="form-input" placeholder="VD: +84 912 345 678" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="form-label" for="selectRole">Vai Trò (ROLE — RBAC)</label>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select id="selectRole" name="roleName" class="form-select" onchange="updateRbacPreview(this.value)">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Spa Therapist">Spa Therapist</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Chef">Chef</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Receptionist">Receptionist</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Housekeeper">Housekeeper</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="F&B Staff">F&B Staff</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Admin">Admin (Manager)</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="rbac-preview" id="rbacPreview">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="rbac-preview-title" id="rbacTitle">Role: Spa Therapist</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div id="rbacDesc">Quyền hạn: Xem lịch hẹn trị liệu, phòng spa được giao, và ghi chú thể chất/y tế của khách hàng (không có quyền xem dị ứng món ăn — BR-03).</div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-footer">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-secondary" onclick="closeModal()">Hủy</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-primary" id="btnSubmit">Lưu tài khoản</button>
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

        const d = new Date();
        const el = document.getElementById('topbarDate');
        if (el) el.textContent = d.toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });


        const ROLES = {
            "Spa Therapist": {
                title: "Role: Spa Therapist",
                desc: "Permissions: View assigned therapy appointments, spa rooms and physical health notes; no access to dietary allergies (BR-03)."
            },
            "Chef": {
                title: "Role: Culinary Chef",
                desc: "Permissions: View daily meal orders and consented food allergies and dietary preferences; no access to physical medical conditions (BR-03)."
            },
            "Receptionist": {
                title: "Role: Receptionist (Front Desk)",
                desc: "Permissions: Manage check-in/check-out, assign villas, book extra spa sessions and prepare consolidated folio invoices."
            },
            "Housekeeper": {
                title: "Role: Housekeeper",
                desc: "Permissions: View cleaning tasks, update room cleanliness, record minibar consumption and laundry requests."
            },
            "F&B Staff": {
                title: "Role: F&B Staff",
                desc: "Permissions: Deliver meal orders and update delivery status; no access to health or allergy records (BR-03)."
            },
            "Admin": {
                title: "Role: System Manager (Admin)",
                desc: "Full permissions: Manage staff, roles, master data and reports; perform all reception, therapist, kitchen, delivery, housekeeping and maintenance operations."
            }
        };

        function updateRbacPreview(role) {
            const info = ROLES[role] || ROLES["Spa Therapist"];
            document.getElementById('rbacTitle').textContent = window.GH_I18N ? GH_I18N.text(info.title) : info.title;
            document.getElementById('rbacDesc').textContent = window.GH_I18N ? GH_I18N.text(info.desc) : info.desc;
        }

        function openAddModal() {
            document.getElementById('modalTitle').textContent = 'Add New Staff';
            document.getElementById('hiddenAccountId').value = '0';
            document.getElementById('inputFullName').value = '';
            document.getElementById('inputEmail').value = '';
            document.getElementById('inputPhone').value = '';
            // SECURITY: đọc role từ query string phía client; KHÔNG nhúng ${param.role} vào chuỗi JS (XSS, Convention §9.4)
            const currentRole = new URLSearchParams(window.location.search).get('role') || '';
            const defaultRole = (currentRole && ROLES[currentRole]) ? currentRole : 'Spa Therapist';
            document.getElementById('selectRole').value = defaultRole;
            document.getElementById('inputEmail').readOnly = false;
            updateRbacPreview(defaultRole);
            document.getElementById('staffModalOverlay').style.display = 'flex';
        }

        function openEditModal(id, name, email, phone, role) {
            document.getElementById('modalTitle').textContent = 'Edit Staff Member';
            document.getElementById('hiddenAccountId').value = id;
            document.getElementById('inputFullName').value = name;
            document.getElementById('inputEmail').value = email;
            document.getElementById('inputPhone').value = phone || '';
            document.getElementById('selectRole').value = role;
            document.getElementById('inputEmail').readOnly = false;
            updateRbacPreview(role);
            document.getElementById('staffModalOverlay').style.display = 'flex';
        }

        function closeModal() {
            document.getElementById('staffModalOverlay').style.display = 'none';
        }


        var modalOvl = document.getElementById('staffModalOverlay');
        if (modalOvl) {
            modalOvl.addEventListener('click', function(e) {
                if (e.target === this) closeModal();
            });
        }


        function toggleProfileDropdown() {
            const pop = document.getElementById('profilePopover');
            if (pop) {
                pop.style.display = (pop.style.display === 'none' || pop.style.display === '') ? 'block' : 'none';
            }
        }
        document.addEventListener('click', function(e) {
            const userBox = document.getElementById('sidebarUserBox');
            const pop = document.getElementById('profilePopover');
            if (pop && userBox && !userBox.contains(e.target)) {
                pop.style.display = 'none';
            }
        });


        function toggleSubnav(event, subnavId) {
            var subnav = document.getElementById(subnavId);
            var link = event.currentTarget;
            event.preventDefault();
            event.stopPropagation();
            if (subnav && link) {
                var isOpen = subnav.classList.contains('is-open');
                subnav.classList.toggle('is-open', !isOpen);
                link.classList.toggle('is-expanded', !isOpen);
                link.setAttribute('aria-expanded', !isOpen ? 'true' : 'false');
            }
            return false;
        }


        (function() {
            var searchInput = document.getElementById('searchInput');
            var roleFilter = document.getElementById('roleFilter');
            var statusFilter = document.getElementById('statusFilter');
            var accountFilters = new URLSearchParams(window.location.search);
            if (roleFilter) roleFilter.value = accountFilters.get('role') || 'ALL';
            if (statusFilter) statusFilter.value = accountFilters.get('status') || 'all';

            var staffTable = document.getElementById('staffTable');
            var accountCountText = document.getElementById('accountCountText');
            if (!staffTable) return;

            var tbody = staffTable.querySelector('tbody');
            if (!tbody) return;

            function filterRows() {
                var query = (searchInput ? searchInput.value : '').trim().toLowerCase();
                var selectedRole = (roleFilter ? roleFilter.value : 'ALL').trim().toLowerCase();
                var selectedStatus = (statusFilter ? statusFilter.value : 'all').trim().toLowerCase();

                var rows = tbody.querySelectorAll('tr:not(.no-matching-js-row)');
                var visibleCount = 0;
                var totalRows = 0;

                rows.forEach(function(row) {
                    if (row.cells.length < 6) return;
                    totalRows++;

                    var nameText = (row.cells[0] ? row.cells[0].textContent : '').toLowerCase();
                    var emailText = (row.cells[1] ? row.cells[1].textContent : '').toLowerCase();
                    var phoneText = (row.cells[2] ? row.cells[2].textContent : '').toLowerCase();
                    var roleText = (row.cells[3] ? row.cells[3].textContent : '').toLowerCase();
                    var statusText = (row.cells[4] ? row.cells[4].textContent : '').toLowerCase();

                    var matchQuery = !query || 
                        nameText.indexOf(query) !== -1 ||
                        emailText.indexOf(query) !== -1 ||
                        phoneText.indexOf(query) !== -1 ||
                        roleText.indexOf(query) !== -1;

                    var matchRole = (selectedRole === 'all' || !selectedRole) ||
                        (row.getAttribute('data-role') || '').toLowerCase() === selectedRole;

                    var matchStatus = (selectedStatus === 'all' || !selectedStatus) ||
                        (row.getAttribute('data-status') || '').toLowerCase() === selectedStatus;

                    if (matchQuery && matchRole && matchStatus) {
                        row.style.display = '';
                        visibleCount++;
                    } else {
                        row.style.display = 'none';
                    }
                });

                var noMatchRow = tbody.querySelector('.no-matching-js-row');
                if (visibleCount === 0 && totalRows > 0) {
                    if (!noMatchRow) {
                        noMatchRow = document.createElement('tr');
                        noMatchRow.className = 'no-matching-js-row';
                        noMatchRow.innerHTML = '<td colspan="6" style="text-align:center; padding: 36px; color: #8C827A;">' +
                            'Không tìm thấy tài khoản nhân viên nào khớp với điều kiện lọc.' +
                            '</td>';
                        tbody.appendChild(noMatchRow);
                    } else {
                        noMatchRow.style.display = '';
                    }
                } else if (noMatchRow) {
                    noMatchRow.style.display = 'none';
                }

                if (accountCountText) {
                    var isFiltered = query !== '' || (selectedRole !== 'all' && selectedRole !== '') || (selectedStatus !== 'all' && selectedStatus !== '');
                    accountCountText.textContent = visibleCount + ' accounts' + (isFiltered ? ' (filtered)' : '');
                }
            }

            if (searchInput) searchInput.addEventListener('input', filterRows);
            if (roleFilter) roleFilter.addEventListener('change', filterRows);
            if (statusFilter) statusFilter.addEventListener('change', filterRows);
        })();

    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    </script>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261104-access-review-9"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>

<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script>
(function () {
    var id = new URLSearchParams(window.location.search).get('editAccountId');
    if (!id || !/^\d+$/.test(id)) return;
    var button = document.querySelector('[data-edit-account-id="' + id + '"]');
    if (button) button.click();
})();
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
</script>

<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
