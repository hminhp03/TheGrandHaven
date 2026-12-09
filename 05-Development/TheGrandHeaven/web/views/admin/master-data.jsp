<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
        <%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
            <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
                <%--
                  master-data.jsp — Giao diện quản lý danh mục và dữ liệu nền.
                  Module 1 · View; tab, danh sách và warning/error do MasterDataServlet chuyển sang request.
                  Form GET lọc dữ liệu; form POST lưu mục hoặc cập nhật trạng thái.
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
                    <title>Master Data Management — The Grand Haven</title>
                    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
                    <meta name="description"
                        content="Reference Catalogs &amp; Master Data Management — The Grand Haven Resort">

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
                            --color-primary: #353E35;
                            --color-text-dark: #2B2E28;
                            --color-text-muted: #6B7265;
                            --color-accent: #B47C56;
                            --border-light: #E7E3D8;
                            --border-medium: #D5CEBF;
                            --color-green: #2E7D32;
                            --color-red: #C62828;
                            --color-gray: #757575;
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


                        .sidebar {
                            width: 220px;
                            min-height: 100vh;
                            background-color: var(--sidebar-bg);
                            display: flex;
                            flex-direction: column;
                            flex-shrink: 0;
                            position: fixed;
                            top: 0;
                            left: 0;
                            bottom: 0;
                            z-index: 100;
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

                        .sidebar-shift-badge {
                            display: inline-flex;
                            align-items: center;
                            min-height: 22px;
                            margin: 0 19px 12px;
                            padding: 0 10px;
                            border-radius: 999px;
                            background: #e8f1e9;
                            color: #35644e;
                            font-size: 10px;
                            font-weight: 600;
                            width: fit-content;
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


                        .main-content {
                            margin-left: 220px;
                            flex: 1;
                            display: flex;
                            flex-direction: column;
                            min-width: 0;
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
                            z-index: 90;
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
                            padding: 32px 40px 80px;
                            flex: 1;
                        }

                        .page-header {
                            display: flex;
                            justify-content: space-between;
                            align-items: flex-end;
                            margin-bottom: 24px;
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
                            font-size: 30px;
                            font-weight: 500;
                            color: var(--color-text-dark);
                        }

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
                            transition: all 0.18s;
                            text-decoration: none;
                        }

                        .btn-add:hover {
                            background-color: var(--sidebar-active);
                            transform: translateY(-1px);
                        }


                        .alert-success {
                            background-color: #E8F5E9;
                            color: #2E7D32;
                            padding: 12px 18px;
                            border-radius: 6px;
                            margin-bottom: 20px;
                            font-size: 13.5px;
                            border: 1px solid #C8E6C9;
                        }

                        .alert-error {
                            background-color: #FFEBEE;
                            color: #C62828;
                            padding: 12px 18px;
                            border-radius: 6px;
                            margin-bottom: 20px;
                            font-size: 13.5px;
                            border: 1px solid #FFCDD2;
                        }

                        .impact-warning-box {
                            background-color: #FFF3CD;
                            border: 1px solid #FFEEBA;
                            color: #856404;
                            padding: 16px 20px;
                            border-radius: 8px;
                            margin-bottom: 20px;
                            font-size: 13.5px;
                            display: flex;
                            flex-direction: column;
                            gap: 8px;
                        }


                        .tabs-nav {
                            display: flex;
                            gap: 8px;
                            margin-bottom: 20px;
                            border-bottom: 1px solid var(--border-light);
                        }

                        .tab-btn {
                            padding: 12px 20px;
                            background: none;
                            border: none;
                            font-size: 13.5px;
                            font-weight: 500;
                            color: var(--color-text-muted);
                            cursor: pointer;
                            position: relative;
                            transition: all 0.2s;
                            text-decoration: none;
                            display: inline-flex;
                            align-items: center;
                            gap: 6px;
                        }

                        .tab-btn:hover {
                            color: var(--color-text-dark);
                        }

                        .tab-btn.active {
                            color: var(--sidebar-bg);
                            font-weight: 600;
                        }

                        .tab-btn.active::after {
                            content: '';
                            position: absolute;
                            bottom: -1px;
                            left: 0;
                            right: 0;
                            height: 2px;
                            background-color: var(--sidebar-bg);
                        }

                        /* ── Khoa học hóa Table Card & Columns ── */
                        .table-card {
                            background-color: var(--bg-card);
                            border: 1px solid var(--border-medium);
                            border-radius: 8px;
                            overflow: hidden;
                            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
                        }

                        .data-table {
                            width: 100%;
                            border-collapse: collapse;
                            text-align: left;
                            font-size: 13px;
                        }

                        .data-table thead th {
                            background-color: #FAF8F2;
                            padding: 12px 16px;
                            font-size: 10.5px;
                            font-weight: 700;
                            letter-spacing: 0.8px;
                            text-transform: uppercase;
                            color: #555E4E;
                            border-bottom: 2px solid var(--border-medium);
                            border-right: 1px solid var(--border-light);
                            white-space: nowrap;
                        }

                        .data-table thead th:last-child {
                            border-right: none;
                        }

                        .data-table tbody td {
                            padding: 14px 16px;
                            border-bottom: 1px solid var(--border-light);
                            border-right: 1px solid var(--border-light);
                            vertical-align: top;
                            color: #33362E;
                            line-height: 1.5;
                        }

                        .data-table tbody td:last-child {
                            border-right: none;
                        }

                        .data-table tbody tr:last-child td {
                            border-bottom: none;
                        }

                        .data-table tbody tr {
                            transition: background-color 0.15s ease;
                            cursor: pointer;
                        }

                        .data-table tbody tr:hover {
                            background-color: #FAF8F2;
                        }

                        .data-table tbody tr.row-selected {
                            background-color: #F4EFE6 !important;
                        }

                        .category-name-text {
                            font-size: 14px;
                            font-weight: 600;
                            color: #272B24;
                            margin-bottom: 4px;
                        }

                        .category-desc-text {
                            font-size: 12px;
                            color: var(--color-text-muted);
                            line-height: 1.45;
                            max-width: 440px;
                        }

                        .price-text {
                            font-family: 'Inter', sans-serif;
                            font-size: 14px;
                            font-weight: 700;
                            color: #272B24;
                            white-space: nowrap;
                        }


                        .amenities-list {
                            display: flex;
                            flex-wrap: wrap;
                            gap: 4px;
                            max-width: 320px;
                        }

                        .amenity-chip {
                            display: inline-block;
                            background: #FAF8F2;
                            border: 1px solid #E5DFD1;
                            border-radius: 4px;
                            padding: 2px 7px;
                            font-size: 11px;
                            color: #4C5046;
                            line-height: 1.35;
                        }


                        .status-pill {
                            display: inline-flex;
                            align-items: center;
                            gap: 6px;
                            font-size: 12px;
                            font-weight: 600;
                            background: none;
                            border: 1px solid transparent;
                            padding: 4px 10px;
                            border-radius: 20px;
                            cursor: pointer;
                            transition: all 0.15s;
                        }

                        .status-dot {
                            width: 7px;
                            height: 7px;
                            border-radius: 50%;
                        }

                        .status-pill.active {
                            color: var(--color-green);
                            border-color: #C8E6C9;
                            background: #E8F5E9;
                        }

                        .status-pill.active .status-dot {
                            background-color: var(--color-green);
                        }

                        .status-pill.inactive {
                            color: var(--color-gray);
                            border-color: #E0E0E0;
                            background: #F5F5F5;
                        }

                        .status-pill.inactive .status-dot {
                            background-color: var(--color-gray);
                        }

                        .status-pill:hover {
                            opacity: 0.85;
                            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
                        }


                        .table-actions {
                            display: flex;
                            align-items: center;
                            gap: 6px;
                            white-space: nowrap;
                        }

                        .btn-table-edit {
                            padding: 5px 12px;
                            background: #FFFFFF;
                            border: 1px solid var(--border-medium);
                            border-radius: 4px;
                            font-size: 12px;
                            font-weight: 500;
                            color: #33362E;
                            cursor: pointer;
                            transition: all 0.15s;
                        }

                        .btn-table-edit:hover {
                            background-color: #FAF8F2;
                            border-color: #B5AC98;
                            color: #000;
                        }

                        .btn-table-toggle {
                            padding: 5px 12px;
                            background: #FFFFFF;
                            border-radius: 4px;
                            font-size: 12px;
                            font-weight: 500;
                            cursor: pointer;
                            transition: all 0.15s;
                        }

                        .btn-table-toggle.btn-deactivate {
                            border: 1px solid #FFCDD2;
                            color: #C62828;
                        }

                        .btn-table-toggle.btn-deactivate:hover {
                            background-color: #FFEBEE;
                            border-color: #EF9A9A;
                        }

                        .btn-table-toggle.btn-activate {
                            border: 1px solid #C8E6C9;
                            color: #2E7D32;
                        }

                        .btn-table-toggle.btn-activate:hover {
                            background-color: #E8F5E9;
                            border-color: #A5D6A7;
                        }


                        .modal-overlay {
                            position: fixed;
                            top: 0;
                            left: 0;
                            width: 100vw;
                            height: 100vh;
                            background: rgba(0, 0, 0, 0.5);
                            display: none;
                            justify-content: center;
                            align-items: center;
                            z-index: 9999;
                            backdrop-filter: blur(4px);
                        }

                        .modal-dialog {
                            background: #FFFFFF;
                            border-radius: 12px;
                            width: 100%;
                            max-width: 620px;
                            padding: 32px;
                            box-shadow: 0 16px 36px rgba(0, 0, 0, 0.2);
                            position: relative;
                            max-height: 90vh;
                            overflow-y: auto;
                        }

                        .modal-title {
                            font-family: 'Playfair Display', serif;
                            font-size: 24px;
                            font-weight: 500;
                            margin-bottom: 20px;
                            color: var(--color-text-dark);
                        }

                        .modal-form-group {
                            margin-bottom: 16px;
                        }

                        .modal-form-row {
                            display: grid;
                            grid-template-columns: 1fr 1fr;
                            gap: 16px;
                            margin-bottom: 16px;
                        }

                        .modal-label {
                            display: block;
                            font-size: 10.5px;
                            font-weight: 700;
                            letter-spacing: 0.8px;
                            text-transform: uppercase;
                            margin-bottom: 6px;
                            color: var(--color-text-muted);
                            cursor: pointer;
                        }

                        .modal-input,
                        .modal-select,
                        .modal-textarea {
                            width: 100%;
                            padding: 10px 13px;
                            border: 1px solid #D5CEBF;
                            border-radius: 6px;
                            font-size: 13.5px;
                            font-family: inherit;
                            outline: none;
                            transition: border 0.15s;
                        }

                        .modal-input:focus,
                        .modal-select:focus,
                        .modal-textarea:focus {
                            border-color: var(--sidebar-bg);
                            box-shadow: 0 0 0 2px rgba(43, 52, 36, 0.1);
                        }

                        .modal-textarea {
                            min-height: 80px;
                            resize: vertical;
                        }

                        .modal-actions {
                            display: flex;
                            justify-content: flex-end;
                            gap: 10px;
                            margin-top: 24px;
                        }

                        .btn-secondary {
                            padding: 9px 18px;
                            border: 1px solid #D5CEBF;
                            background: #FFF;
                            border-radius: 6px;
                            cursor: pointer;
                            font-size: 13px;
                            transition: all 0.15s;
                        }

                        .btn-secondary:hover {
                            background-color: #F5F2EA;
                        }

                        .btn-primary {
                            padding: 9px 22px;
                            border: none;
                            background: var(--sidebar-bg);
                            color: #FFF;
                            border-radius: 6px;
                            cursor: pointer;
                            font-size: 13px;
                            font-weight: 600;
                            transition: all 0.18s;
                        }

                        .btn-primary:hover {
                            background-color: var(--sidebar-active);
                        }

        .filter-bar {
            display: flex; flex-wrap: wrap; gap: 12px 14px; align-items: flex-end;
            background: var(--bg-card); border: 1px solid var(--border-light);
            border-radius: 10px; padding: 16px 18px; margin-bottom: 16px;
        }
        .filter-bar label { display: flex; flex-direction: column; gap: 5px; font-size: 11px; font-weight: 700;
            letter-spacing: 0.8px; text-transform: uppercase; color: #555E4E; }
        .filter-bar input, .filter-bar select {
            height: 38px; padding: 0 10px; border: 1px solid #D5CEBF; border-radius: 6px;
            font: inherit; font-size: 13px; background: #fff; min-width: 140px;
        }
        .filter-bar .grow { flex: 1 1 240px; }
        .filter-bar .btn-filter { height: 38px; padding: 0 18px; border: 0; border-radius: 6px;
            background: var(--color-primary); color: #fff; font-size: 12.5px; font-weight: 600; cursor: pointer; }
        .filter-bar .link-clear { font-size: 12.5px; color: var(--color-text-muted); align-self: center; }
        .filter-summary { margin: 0 0 12px; font-size: 13px; color: var(--color-text-muted); }
        .feature-chips { display: flex; flex-wrap: wrap; gap: 6px 8px; flex-basis: 100%; }
        .feature-chips label { flex-direction: row; align-items: center; gap: 6px; font-size: 12px; font-weight: 500;
            letter-spacing: 0; text-transform: none; color: var(--color-text-dark);
            padding: 5px 10px; border: 1px solid #D5CEBF; border-radius: 999px; background: #fff; }
        .feature-chips input { height: auto; min-width: 0; }
        .tag-list { display: flex; flex-wrap: wrap; gap: 4px; }
        .tag { font-size: 11.5px; padding: 2px 8px; border: 1px solid #E0DACD; border-radius: 999px; background: #FBFAF6; }
        .tag.optional { border-style: dashed; color: var(--color-text-muted); }
        .eyebrow { display: block; font-size: 10.5px; letter-spacing: 1.2px; text-transform: uppercase; color: var(--color-text-muted); }
        .pager { display: flex; gap: 14px; align-items: center; justify-content: flex-end; margin-top: 14px; font-size: 13px; }
        .pager a { color: var(--color-primary); font-weight: 600; text-decoration: none; }
        .state-pill { font-size: 11.5px; font-weight: 600; padding: 3px 9px; border-radius: 999px; background: #EEF1E8; color: #3E4A2F; }
        .state-pill.warn { background: #FBEBD8; color: #8A5320; }
        .state-pill.bad { background: #F6DDD7; color: #8B3320; }
        .amenity-picker { display: grid; grid-template-columns: 1fr 1fr; gap: 6px 16px; max-height: 190px; overflow-y: auto;
            border: 1px solid #E7E3D8; border-radius: 6px; padding: 10px 12px; }
        .amenity-picker .group { grid-column: 1 / -1; font-size: 10.5px; font-weight: 700; letter-spacing: 1px;
            text-transform: uppercase; color: var(--color-accent); margin-top: 4px; }
        .amenity-picker .row { display: flex; align-items: center; justify-content: space-between; gap: 8px; font-size: 13px; }
        .amenity-picker .row small { color: var(--color-text-muted); font-size: 11px; }
        .villa-image-editor { display:grid; grid-template-columns:96px 1fr; gap:12px; align-items:start; margin-top:10px; padding:10px; border:1px solid var(--border-light); border-radius:8px; background:#faf9f5; }
        .villa-image-preview { width:96px; height:72px; border-radius:6px; border:1px solid var(--border-medium); background:#eee9df; object-fit:cover; }
        .villa-image-empty { display:grid; place-items:center; width:96px; height:72px; padding:6px; border-radius:6px; border:1px dashed var(--border-medium); color:var(--color-text-muted); font-size:10px; text-align:center; }
                    </style>
                    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
                    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/staff-operations.css?v=20261015-3">
                <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
                <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-workspace.css?v=20261112-type-5">
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script defer src="${pageContext.request.contextPath}/assets/js/admin-workspace.js?v=20261112-black-11"></script>
<%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-workspace-headings.css?v=20261112-css-compat-11">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>

                <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
                <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}" class="admin-operations-page master-data-page">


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
                                <a href="${pageContext.request.contextPath}/admin/master-data" class="active"
                                    id="nav-masterdata">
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
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/staff?role=Spa+Therapist" id="nav-therapist">
                                    Spa Therapists
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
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



                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="profilePopover"
                                style="display: none; position: absolute; bottom: 100%; left: 14px; right: 14px; margin-bottom: 8px; background: #242B1E; border: 1px solid rgba(255,255,255,0.18); border-radius: 8px; padding: 14px; box-shadow: 0 10px 25px rgba(0,0,0,0.5); z-index: 1000;">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div style="font-size: 13px; font-weight: 600; color: #FFFFFF; margin-bottom: 2px;">
                                    Sofia Mendes</div>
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
                                        <input type="hidden" name="_csrf"
                                            value="<c:out value='${sessionScope.csrfToken}'/>" />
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


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="main-content">

                        <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
                        <header class="topbar">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="breadcrumb">Grand Haven / Admin / <span>Master Data</span></div>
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
                                  <c:set var="mdLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
                                  <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                  <span data-i18n="nav.lang_toggle">${mdLang == 'vi' ? 'EN' : 'VIE'}</span>
                                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                </span>
                                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                <form action="${pageContext.request.contextPath}/auth/logout" method="POST"
                                    style="margin:0;">
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="hidden" name="_csrf"
                                        value="<c:out value='${sessionScope.csrfToken}'/>" />
                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                    <button type="submit" class="btn-logout-top"
                                        id="btn-masterdata-logout">Logout</button>
                                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                </form>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
                        </header>

                        <%-- Khu vực chính gồm thông báo, các tab danh mục và biểu mẫu tương ứng. --%>
                        <main class="page-main">

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="page-header">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="page-kicker">Reference Catalogs</div>
                                    <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                                    <h1 class="page-title">Master Data Management</h1>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                <button type="button" class="btn-add" id="btn-add-item" onclick="openAddModal()">
                                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2">
                                        <%-- Khai báo thẻ line và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <line x1="12" y1="5" x2="12" y2="19"></line>
                                        <%-- Khai báo thẻ line và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <line x1="5" y1="12" x2="19" y2="12"></line>
                                    <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                                    </svg>
                                    Add New Item
                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                </button>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Cảnh báo ảnh hưởng đến booking và kết quả lưu/cập nhật trạng thái. --%>
                            <c:if test="${not empty warningMessage}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="impact-warning-box">
                                    <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <strong>Cảnh báo ảnh hưởng đặt phòng (EF04-1):</strong>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${warningMessage}" />
                                    <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                    </span>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span style="font-size:12px; color:#666;">Các booking đang hoạt động sẽ giữ nguyên
                                        mức giá cũ; việc thay đổi sẽ áp dụng cho các đặt chỗ mới.</span>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>

                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${param.message eq 'item_saved'}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="alert-success">
                                    ✓ Dữ liệu Master Data đã được lưu thành công và cập nhật trên toàn hệ thống.
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${param.message eq 'status_updated'}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="alert-success">
                                    ✓ Trạng thái hiển thị mục đã được cập nhật thành công.
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${not empty error}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="alert-error">
                                    ✕
                                    <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                    <c:out value="${error}" />
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>


                            <%-- Chọn nhóm dữ liệu cần xem và quản lý. --%>
                            <div class="tabs-nav">
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/master-data?tab=villa"
                                    class="tab-btn${activeTab eq 'villa' ? ' active' : ''}">
                                    Villa Categories (<strong>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${not empty villaCategories ? villaCategories.size() : 0}" />
                                    <%-- Đóng thẻ strong để kết thúc phần tử giao diện tương ứng. --%>
                                    </strong>)
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/master-data?tab=inventory"
                                    class="tab-btn${activeTab eq 'inventory' ? ' active' : ''}">
                                    Villas (<strong>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${villaCount}" />
                                    <%-- Đóng thẻ strong để kết thúc phần tử giao diện tương ứng. --%>
                                    </strong>)
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/master-data?tab=spa"
                                    class="tab-btn${activeTab eq 'spa' ? ' active' : ''}">
                                    Spa Services (<strong>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${not empty spaServices ? spaServices.size() : 0}" />
                                    <%-- Đóng thẻ strong để kết thúc phần tử giao diện tương ứng. --%>
                                    </strong>)
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/master-data?tab=retreat"
                                    class="tab-btn${activeTab eq 'retreat' ? ' active' : ''}">
                                    Retreat Packages (<strong>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${not empty retreatPackages ? retreatPackages.size() : 0}" />
                                    <%-- Đóng thẻ strong để kết thúc phần tử giao diện tương ứng. --%>
                                    </strong>)
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                <a href="${pageContext.request.contextPath}/admin/master-data?tab=food"
                                    class="tab-btn${activeTab eq 'food' ? ' active' : ''}">
                                    Food (<strong><c:out value="${not empty menuItems ? menuItems.size() : 0}" /></strong>)
                                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                </a>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>


                            <%-- Tab Villa: lọc danh mục, xem danh sách và bật/tắt trạng thái bán. --%>
                            <c:if test="${activeTab eq 'villa'}">
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form class="filter-bar" action="${pageContext.request.contextPath}/admin/master-data" method="get">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="tab" value="villa" />
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label class="grow">Search
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="search" name="q" maxlength="100" value="<c:out value='${criteria.keyword}'/>" placeholder="Name, feature..." />
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Status
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="status">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">All</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="active" ${statusFilter == 'active' ? 'selected' : ''}>Active</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="retired" ${statusFilter == 'retired' ? 'selected' : ''}>Inactive</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Guests
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="guests">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">Any</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="n" begin="1" end="${catalog.maxGuests}">
                            <%-- Một lựa chọn bên trong danh sách select. --%>
                            <option value="${n}" ${criteria.guests == n ? 'selected' : ''}><c:out value="${n}"/>+</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Bedrooms
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="bedrooms">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">Any</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="n" begin="1" end="${catalog.maxBedrooms}">
                            <%-- Một lựa chọn bên trong danh sách select. --%>
                            <option value="${n}" ${criteria.minBedrooms == n ? 'selected' : ''}><c:out value="${n}"/>+</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Sort
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="sort">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="recommended" ${criteria.sort == 'recommended' ? 'selected' : ''}>Display order</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="price-asc" ${criteria.sort == 'price-asc' ? 'selected' : ''}>Price: low to high</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="price-desc" ${criteria.sort == 'price-desc' ? 'selected' : ''}>Price: high to low</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="capacity" ${criteria.sort == 'capacity' ? 'selected' : ''}>Most guests</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="size" ${criteria.sort == 'size' ? 'selected' : ''}>Largest</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="feature-chips">
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    <c:forEach var="opt" items="${amenityOptions}">
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label>
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="checkbox" name="amenity" value="<c:out value='${opt.amenityCode}'/>"
                                   ${criteria.amenityCodes.contains(opt.amenityCode) ? 'checked' : ''} />
                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                            <c:out value="${opt.amenityName}"/>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        </label>
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    </c:forEach>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit" class="btn-filter">Apply</button>
                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                <a class="link-clear" href="${pageContext.request.contextPath}/admin/master-data?tab=villa">Clear</a>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p class="filter-summary">
                Showing <strong><c:out value="${fn:length(catalog.categories)}"/></strong>
                of <c:out value="${fn:length(villaCategories)}"/> categories
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            </p>

            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="table-card">
                <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <table class="data-table">
                    <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <thead>
                        <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <tr>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Category</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Size</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Guests</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Base Price / Night <small>(excl. tax &amp; service)</small></th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Villas</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Features</th>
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
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="cat" items="${catalog.categories}">
                            <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <c:set var="catTags" value="${catalog.amenitiesByCategory[cat.villaCategoryId]}"/>
                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <tr>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span class="eyebrow">#<c:out value="${cat.displayOrder}" /></span>
                                    <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <strong><c:out value="${cat.categoryName}" /></strong>
                                <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                </td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><c:out value="${cat.areaSqm}" /> m&sup2;<br><span style="font-size:12px; color:var(--color-text-muted);"><c:out value="${cat.bedroomCount}" /> <c:out value="${cat.bedroomCount == 1 ? 'bedroom' : 'bedrooms'}"/></span></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><c:out value="${cat.maxOccupancy}" /></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td class="price-text"><fmt:formatNumber value="${cat.basePricePerNight}" pattern="#,##0" /> VNĐ</td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><c:out value="${empty catalog.villaCounts[cat.villaCategoryId] ? 0 : catalog.villaCounts[cat.villaCategoryId]}" /></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td style="max-width:280px;">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="tag-list">
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="tag" items="${catTags}" end="4">
                                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <span class="tag ${tag.inclusion == 'Optional' ? 'optional' : ''}"><c:out value="${tag.amenityName}"/></span>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${fn:length(catTags) > 5}"><span class="tag optional">+<c:out value="${fn:length(catTags) - 5}"/></span></c:if>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                </td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span class="status-pill ${cat.active ? 'active' : 'inactive'}">
                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <span class="status-dot"></span>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${cat.active ? 'Active' : 'Inactive'}" />
                                    <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                    </span>
                                <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                </td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td>
                                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <c:set var="pairs" value=""/>
                                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                    <c:forEach var="tag" items="${catTags}">
                                        <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <c:set var="pairs" value="${pairs}${tag.amenityId}:${tag.inclusion},"/>
                                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                    </c:forEach>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="table-actions">
                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                        <button type="button" class="btn-table-edit"
                                                data-id="<c:out value='${cat.villaCategoryId}'/>"
                                                data-name="<c:out value='${cat.categoryName}'/>"
                                                data-order="<c:out value='${cat.displayOrder}'/>"
                                                data-occupancy="<c:out value='${cat.maxOccupancy}'/>"
                                                data-bedrooms="<c:out value='${cat.bedroomCount}'/>"
                                                data-area="<c:out value='${cat.areaSqm}'/>"
                                                data-price="<c:out value='${cat.basePricePerNight}'/>"
                                                data-tagline="<c:out value='${cat.tagline}'/>"
                                                data-image="<c:out value='${cat.imagePath}'/>"
                                                data-view="<c:out value='${cat.viewType}'/>"
                                                data-bed="<c:out value='${cat.bedConfiguration}'/>"
                                                data-bathrooms="<c:out value='${cat.bathroomCount}'/>"
                                                data-features="<c:out value='${cat.roomFeatures}'/>"
                                                data-perks="<c:out value='${cat.perksBenefits}'/>"
                                                data-key-facts="<c:out value='${cat.keyFacts}'/>"
                                                data-description="<c:out value='${cat.description}'/>"
                                                data-active="<c:out value='${cat.active}'/>"
                                                data-tags="<c:out value='${pairs}'/>"
                                                onclick="openEditVillaModal(this)">
                                            Edit
                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                        </button>
                                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                        <form action="${pageContext.request.contextPath}/admin/master-data/toggle" method="POST" style="display:inline;">
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="itemType" value="villa" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="targetId" value="${cat.villaCategoryId}" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="isActive" value="${!cat.active}" />
                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                            <button type="submit" class="btn-table-toggle" data-confirm="${cat.active ? 'Stop selling this villa category?' : 'Reactivate this villa category?'}" onclick="return confirm(this.getAttribute('data-confirm'))">
                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                <c:out value="${cat.active ? 'Deactivate' : 'Activate'}" />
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
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        <c:if test="${empty catalog.categories}">
                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <tr><td colspan="8" style="text-align:center; color:var(--color-text-muted);">No category matches these filters.</td></tr>
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        </c:if>
                    <%-- Đóng thẻ tbody để kết thúc phần tử giao diện tương ứng. --%>
                    </tbody>
                <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                </table>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>


                            <%-- Tab Inventory: lọc trạng thái villa và quản lý tình trạng vận hành. --%>
                            <c:if test="${activeTab eq 'inventory'}">
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form class="filter-bar" action="${pageContext.request.contextPath}/admin/master-data" method="get">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="tab" value="inventory" />
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label class="grow">Search
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="search" name="q" maxlength="50" value="<c:out value='${villaFilter.keyword}'/>" placeholder="Villa number, notes..." />
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Category
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="categoryId">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">All</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="cat" items="${villaCategories}">
                            <%-- Một lựa chọn bên trong danh sách select. --%>
                            <option value="${cat.villaCategoryId}" ${villaFilter.categoryId == cat.villaCategoryId ? 'selected' : ''}><c:out value="${cat.categoryName}"/></option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Front desk
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="fd">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">All</option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="st" items="${['Vacant','Expected Arrival','Occupied','Departure','Out of Service','Out of Order']}">
                            <%-- Một lựa chọn bên trong danh sách select. --%>
                            <option value="<c:out value='${st}'/>" ${villaFilter.frontDeskStatus == st ? 'selected' : ''}><c:out value="${st}"/></option>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Housekeeping
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="hk">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="">All</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Clean" ${villaFilter.housekeepingStatus == 'Clean' ? 'selected' : ''}>Clean</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Dirty" ${villaFilter.housekeepingStatus == 'Dirty' ? 'selected' : ''}>Dirty</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                <label>Operation
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select name="active">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="1" ${villaFilter.active == true ? 'selected' : ''}>Operating</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="0" ${villaFilter.active == false ? 'selected' : ''}>Retired</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="all" ${empty villaFilter.active ? 'selected' : ''}>All</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                </label>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit" class="btn-filter">Apply</button>
                <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                <a class="link-clear" href="${pageContext.request.contextPath}/admin/master-data?tab=inventory">Clear</a>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p class="filter-summary">
                <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <strong><c:out value="${inventory.total}"/></strong> villas &middot; page
                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                <c:out value="${inventory.page}"/> of <c:out value="${inventory.totalPages}"/>
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            </p>

            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="table-card">
                <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <table class="data-table">
                    <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <thead>
                        <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <tr>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Villa</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Category</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Front desk</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Housekeeping</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Notes</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Operation</th>
                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <th>Actions</th>
                        <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                        </tr>
                    <%-- Đóng thẻ thead để kết thúc phần tử giao diện tương ứng. --%>
                    </thead>
                    <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <tbody>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="row" items="${inventory.rows}">
                            <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <c:set var="v" value="${row.villa}"/>
                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <tr>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><strong><c:out value="${v.villaNumber}"/></strong></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><c:out value="${row.categoryName}"/></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><span class="state-pill ${v.frontDeskStatus == 'Occupied' ? 'warn' : ((v.frontDeskStatus == 'Out of Order' or v.frontDeskStatus == 'Out of Service') ? 'bad' : '')}"><c:out value="${v.frontDeskStatus}"/></span></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td><span class="state-pill ${v.housekeepingStatus == 'Dirty' ? 'warn' : ''}"><c:out value="${v.housekeepingStatus}"/></span></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td style="max-width:240px; font-size:12.5px;"><c:out value="${v.notes}"/></td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td>
                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <span class="status-pill ${v.active ? 'active' : 'inactive'}">
                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <span class="status-dot"></span>
                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                        <c:out value="${v.active ? 'Operating' : 'Retired'}" />
                                    <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                    </span>
                                <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                </td>
                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <td>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="table-actions">
                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                        <button type="button" class="btn-table-edit"
                                                data-id="<c:out value='${v.villaId}'/>"
                                                data-number="<c:out value='${v.villaNumber}'/>"
                                                data-category="<c:out value='${v.villaCategoryId}'/>"
                                                data-notes="<c:out value='${v.notes}'/>"
                                                onclick="openEditUnitModal(this)">Edit</button>
                                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                        <form action="${pageContext.request.contextPath}/admin/master-data/toggle" method="POST" style="display:inline;">
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="itemType" value="unit" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="targetId" value="${v.villaId}" />
                                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                            <input type="hidden" name="isActive" value="${!v.active}" />
                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                            <button type="submit" class="btn-table-toggle">
                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                <c:out value="${v.active ? 'Retire' : 'Restore'}" />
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
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        <c:if test="${empty inventory.rows}">
                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <tr><td colspan="7" style="text-align:center; color:var(--color-text-muted);">No villa matches these filters.</td></tr>
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        </c:if>
                    <%-- Đóng thẻ tbody để kết thúc phần tử giao diện tương ứng. --%>
                    </tbody>
                <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                </table>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>

            <%-- Khai báo thẻ c:url và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <c:url var="pagerBase" value="/admin/master-data">
                <%-- Khai báo thẻ c:param và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <c:param name="tab" value="inventory"/>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${not empty villaFilter.keyword}"><c:param name="q" value="${villaFilter.keyword}"/></c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${not empty villaFilter.categoryId}"><c:param name="categoryId" value="${villaFilter.categoryId}"/></c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${not empty villaFilter.frontDeskStatus}"><c:param name="fd" value="${villaFilter.frontDeskStatus}"/></c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${not empty villaFilter.housekeepingStatus}"><c:param name="hk" value="${villaFilter.housekeepingStatus}"/></c:if>
                <%-- Khai báo thẻ c:param và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <c:param name="active" value="${empty villaFilter.active ? 'all' : (villaFilter.active ? '1' : '0')}"/>
            <%-- Đóng thẻ c:url để kết thúc phần tử giao diện tương ứng. --%>
            </c:url>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="pager">
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${inventory.hasPrevious}"><a href="${pagerBase}&amp;page=${inventory.page - 1}">&larr; Previous</a></c:if>
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span>Page <c:out value="${inventory.page}"/> / <c:out value="${inventory.totalPages}"/></span>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${inventory.hasNext}"><a href="${pagerBase}&amp;page=${inventory.page + 1}">Next &rarr;</a></c:if>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>


                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${activeTab eq 'spa'}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="table-card">
                                    <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <table class="data-table" id="spaTable">
                                        <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <thead>
                                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <tr>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 34%;">Service Name &amp; Description</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 16%;">Treatment Category</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 12%; text-align: center;">Duration</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 14%; text-align: right;">Price (VND)</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 10%; text-align: center;">Status</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 14%; text-align: center;">Actions</th>
                                            <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                            </tr>
                                        <%-- Đóng thẻ thead để kết thúc phần tử giao diện tương ứng. --%>
                                        </thead>
                                        <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <tbody>
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            <c:forEach var="spa" items="${spaServices}">
                                                <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <tr id="spa-row-${spa.spaServiceId}" data-id="${spa.spaServiceId}"
                                                    data-name="<c:out value='${spa.serviceName}' />"
                                                    data-category="<c:out value='${spa.category}' />"
                                                    data-duration="${spa.durationMinutes}" data-price="${spa.price}"
                                                    data-image="<c:out value='${spa.imagePath}' />"
                                                    data-active="${spa.active}" data-description="<c:out value='${spa.description}'/>" onclick="selectRow(this)">
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="category-name-text">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${spa.serviceName}" />
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="category-desc-text"
                                                            id="desc-spa-${spa.spaServiceId}">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${spa.description}" />
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td>
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="amenity-chip" style="font-weight:600;">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${spa.category}" />
                                                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                        </span>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center; font-weight: 500;">
                                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                        <c:out value="${spa.durationMinutes}" /> mins
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: right;">
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="price-text"><fmt:formatNumber value="${spa.price}" pattern="#,##0" /> VNĐ
                                                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                        </span>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center;">
                                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                        <button type="button"
                                                            class="status-pill${spa.active ? ' active' : ' inactive'}"
                                                        title="Click to switch to ${spa.active ? 'Inactive' : 'Active'}"
                                                        onclick="event.stopPropagation();
                                                        document.getElementById('toggle-spa-${spa.spaServiceId}').submit();">
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="status-dot"></span>
                                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                        <c:out value="${spa.active ? 'Active' : 'Inactive'}" />
                                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                        </button>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center;">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="table-actions" style="justify-content: center;">
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="button" class="btn-table-edit"
                                                                onclick="event.stopPropagation(); editSpa('${spa.spaServiceId}')">
                                                                Edit
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            </button>
                                                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                                            <form id="toggle-spa-${spa.spaServiceId}"
                                                                action="${pageContext.request.contextPath}/admin/master-data/toggle"
                                                                method="POST" style="display:inline;">
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="_csrf"
                                                                    value="<c:out value='${sessionScope.csrfToken}'/>" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="itemType" value="spa" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="targetId"
                                                                    value="${spa.spaServiceId}" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="isActive"
                                                                    value="${!spa.active}" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="acknowledgeImpact"
                                                                    value="true" />
                                                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                                <button type="submit"
                                                                    class="btn-table-toggle${spa.active ? ' btn-deactivate' : ' btn-activate'}"
                                                                data-confirm="${spa.active ? 'Deactivate this spa service?' : 'Activate this spa service?'}" onclick="event.stopPropagation(); return confirm(this.getAttribute('data-confirm'))">
                                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                                <c:out
                                                                    value="${spa.active ? 'Deactivate' : 'Activate'}" />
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
                                        <%-- Đóng thẻ tbody để kết thúc phần tử giao diện tương ứng. --%>
                                        </tbody>
                                    <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                                    </table>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>


                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${activeTab eq 'retreat'}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="table-card">
                                    <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <table class="data-table" id="retreatTable">
                                        <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <thead>
                                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <tr>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 28%;">Package Name &amp; Focus</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 14%;">Goal (GWI)</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 10%; text-align: center;">Duration</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 12%; text-align: right;">Total Price</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 14%; text-align: center;">Sessions &amp; Meals</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 9%; text-align: center;">Status</th>
                                                <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <th style="width: 13%; text-align: center;">Actions</th>
                                            <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                            </tr>
                                        <%-- Đóng thẻ thead để kết thúc phần tử giao diện tương ứng. --%>
                                        </thead>
                                        <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <tbody>
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            <c:forEach var="pkg" items="${retreatPackages}">
                                                <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <tr id="retreat-row-${pkg.packageId}" data-id="${pkg.packageId}"
                                                    data-name="<c:out value='${pkg.packageName}' />"
                                                    data-goal="<c:out value='${pkg.goalCategory}' />"
                                                    data-duration="${pkg.durationDays}" data-price="${pkg.totalPrice}"
                                                    data-sessions="${pkg.includedSpaSessions}"
                                                    data-meal="<c:out value='${pkg.includedMealPlan}' />"
                                                    data-image="<c:out value='${pkg.imagePath}' />"
                                                    data-active="${pkg.active}" data-description="<c:out value='${pkg.description}'/>" onclick="selectRow(this)">
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="category-name-text">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${pkg.packageName}" />
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="category-desc-text"
                                                            id="desc-retreat-${pkg.packageId}">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${pkg.description}" />
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td>
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="amenity-chip" style="font-weight:600;">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${pkg.goalCategory}" />
                                                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                        </span>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center; font-weight: 500;">
                                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                        <c:out value="${pkg.durationDays}" /> Days
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: right;">
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="price-text"><fmt:formatNumber value="${pkg.totalPrice}"
                                                                pattern="#,##0" /> VNĐ
                                                        <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                                        </span>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center; font-size:12px;">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div><strong>
                                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                                <c:out value="${pkg.includedSpaSessions}" />
                                                            <%-- Đóng thẻ strong để kết thúc phần tử giao diện tương ứng. --%>
                                                            </strong> spa sessions</div>
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div style="color:var(--color-text-muted);">
                                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                            <c:out value="${pkg.includedMealPlan}" />
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        </div>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center;">
                                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                        <button type="button"
                                                            class="status-pill${pkg.active ? ' active' : ' inactive'}"
                                                        title="Click to switch to ${pkg.active ? 'Inactive' : 'Active'}"
                                                        onclick="event.stopPropagation();
                                                        document.getElementById('toggle-retreat-${pkg.packageId}').submit();">
                                                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                        <span class="status-dot"></span>
                                                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                        <c:out value="${pkg.active ? 'Active' : 'Inactive'}" />
                                                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                        </button>
                                                    <%-- Đóng thẻ td để kết thúc phần tử giao diện tương ứng. --%>
                                                    </td>
                                                    <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <td style="text-align: center;">
                                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                        <div class="table-actions" style="justify-content: center;">
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="button" class="btn-table-edit"
                                                                onclick="event.stopPropagation(); editRetreat('${pkg.packageId}')">
                                                                Edit
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            </button>
                                                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                                            <form id="toggle-retreat-${pkg.packageId}"
                                                                action="${pageContext.request.contextPath}/admin/master-data/toggle"
                                                                method="POST" style="display:inline;">
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="_csrf"
                                                                    value="<c:out value='${sessionScope.csrfToken}'/>" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="itemType" value="retreat" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="targetId"
                                                                    value="${pkg.packageId}" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="isActive"
                                                                    value="${!pkg.active}" />
                                                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                                                <input type="hidden" name="acknowledgeImpact"
                                                                    value="true" />
                                                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                                <button type="submit"
                                                                    class="btn-table-toggle${pkg.active ? ' btn-deactivate' : ' btn-activate'}"
                                                                data-confirm="${pkg.active ? 'Deactivate this retreat package?' : 'Activate this retreat package?'}" onclick="event.stopPropagation(); return confirm(this.getAttribute('data-confirm'))">
                                                                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                                                <c:out
                                                                    value="${pkg.active ? 'Deactivate' : 'Activate'}" />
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
                                        <%-- Đóng thẻ tbody để kết thúc phần tử giao diện tương ứng. --%>
                                        </tbody>
                                    <%-- Đóng thẻ table để kết thúc phần tử giao diện tương ứng. --%>
                                    </table>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>


                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${activeTab eq 'food'}">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="table-card">
                                    <%-- Khai báo thẻ table và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <table class="data-table" id="foodTable">
                                        <%-- Khai báo thẻ thead và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <thead><tr>
                                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <th style="width:28%;">Dish &amp; Description</th><th>Category</th><th>Meal</th>
                                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <th style="text-align:right;">Price</th><th>Dietary &amp; Allergens</th>
                                            <%-- Khai báo thẻ th và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <th style="text-align:center;">Status</th><th style="text-align:center;">Actions</th>
                                        <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                        </tr></thead>
                                        <%-- Khai báo thẻ tbody và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                        <tbody><c:forEach var="food" items="${menuItems}">
                                            <%-- Khai báo thẻ tr và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                            <tr id="food-row-${food.menuItemId}" data-id="${food.menuItemId}"
                                                data-name="<c:out value='${food.itemName}'/>" data-category="<c:out value='${food.category}'/>"
                                                data-meal="<c:out value='${food.mealType}'/>" data-price="${food.price}"
                                                data-allergens="<c:out value='${food.allergens}'/>" data-tags="<c:out value='${food.dietaryTags}'/>"
                                                data-image="<c:out value='${food.imagePath}'/>" data-available="${food.available}" data-description="<c:out value='${food.description}'/>" onclick="selectRow(this)">
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td><img src="${pageContext.request.contextPath}/<c:out value='${food.imagePath}'/>" alt="" style="width:52px;height:40px;object-fit:cover;border-radius:5px;vertical-align:middle;margin-right:10px;" onerror="this.style.display='none';"/><span class="category-name-text" style="display:inline-block;vertical-align:middle;"><c:out value="${food.itemName}"/></span>
                                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                    <div class="category-desc-text" id="desc-food-${food.menuItemId}"><c:out value="${food.description}"/></div></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td><span class="amenity-chip"><c:out value="${food.category}"/></span></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td><c:out value="${food.mealType}"/></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td style="text-align:right;"><span class="price-text"><fmt:formatNumber value="${food.price}" pattern="#,##0"/> VNĐ</span></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td style="font-size:12px;"><c:out value="${empty food.dietaryTags ? '—' : food.dietaryTags}"/><br/><span style="color:var(--color-text-muted);"><c:out value="${food.allergens}"/></span></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td style="text-align:center;"><button type="button" class="status-pill${food.available ? ' active' : ' inactive'}" onclick="event.stopPropagation();document.getElementById('toggle-food-${food.menuItemId}').submit();"><span class="status-dot"></span><c:out value="${food.available ? 'Available' : 'Hidden'}"/></button></td>
                                                <%-- Khai báo thẻ td và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <td style="text-align:center;"><div class="table-actions" style="justify-content:center;"><button type="button" class="btn-table-edit" onclick="event.stopPropagation();editFood('${food.menuItemId}')">Edit</button>
                                                    <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                                                    <form id="toggle-food-${food.menuItemId}" action="${pageContext.request.contextPath}/admin/master-data/toggle" method="POST" style="display:inline;"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"/><input type="hidden" name="itemType" value="food"/><input type="hidden" name="targetId" value="${food.menuItemId}"/><input type="hidden" name="isActive" value="${!food.available}"/><button type="submit" class="btn-table-toggle${food.available ? ' btn-deactivate' : ' btn-activate'}" data-confirm="Update this dish availability?" onclick="event.stopPropagation();return confirm(this.getAttribute('data-confirm'))"><c:out value="${food.available ? 'Hide' : 'Show'}"/></button></form>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div></td>
                                            <%-- Đóng thẻ tr để kết thúc phần tử giao diện tương ứng. --%>
                                            </tr>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach></tbody>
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
    <div class="modal-overlay" id="villaModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3 class="modal-title" id="villaModalTitle">Add Villa Category</h3>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form action="${pageContext.request.contextPath}/admin/master-data/save" method="POST" enctype="multipart/form-data">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="itemType" value="villa" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" id="villaCategoryId" name="villaCategoryId" value="0" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="acknowledgeImpact" value="true" />

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">CATEGORY NAME</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" id="villaCategoryName" name="categoryName" class="modal-input" required maxlength="100" placeholder="e.g. Ocean Breeze Pool Villa" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">DISPLAY ORDER</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaDisplayOrder" name="displayOrder" class="modal-input" required min="1" max="99" value="1" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">MAX OCCUPANCY (GUESTS)</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaMaxOccupancy" name="maxOccupancy" class="modal-input" required min="1" max="30" value="2" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">BEDROOMS</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaBedrooms" name="bedroomCount" class="modal-input" required min="1" max="20" value="1" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">AREA (m&sup2;)</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaArea" name="areaSqm" class="modal-input" required min="1" max="5000" value="75" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">BASE PRICE PER NIGHT (VND, EXCL. TAX &amp; SERVICE CHARGE)</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaBasePrice" name="basePricePerNight" class="modal-input" required step="1" min="0" value="11594700" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">TAGLINE</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" id="villaTagline" name="tagline" class="modal-input" maxlength="150" placeholder="e.g. A Tropical Sanctuary" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">OVERVIEW (ONE PARAGRAPH PER LINE)</label>
                    <%-- Trường nhập văn bản nhiều dòng. --%>
                    <textarea id="villaDescription" name="description" class="modal-textarea" placeholder="Overview shown on the villa detail page..."></textarea>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">VIEW</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="text" id="villaView" name="viewType" class="modal-input" maxlength="100" placeholder="e.g. Private Garden View" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">BED / BED CONFIGURATION</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="text" id="villaBed" name="bedConfiguration" class="modal-input" maxlength="200" placeholder="e.g. 1 King Bed" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">BATHROOMS (OPTIONAL)</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="number" id="villaBathrooms" name="bathroomCount" class="modal-input" min="1" max="20" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label" for="villaImageFile">IMAGE FROM COMPUTER</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="hidden" id="villaImage" name="imagePath" />
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="file" id="villaImageFile" name="imageFile" class="modal-input"
                               accept="image/jpeg,image/png,image/gif" />
                        <%-- Khai báo thẻ small và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <small style="display:block; margin-top:6px; color:var(--color-text-muted);">JPEG, PNG or GIF &middot; maximum 5 MB</small>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="villa-image-editor">
                            <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                            <img id="villaImagePreview" class="villa-image-preview" alt="Current villa image" hidden>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="villaImageEmpty" class="villa-image-empty">No image selected</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">ROOM FEATURES (ONE PER LINE)</label>
                    <%-- Trường nhập văn bản nhiều dòng. --%>
                    <textarea id="villaFeatures" name="roomFeatures" class="modal-textarea"></textarea>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">PERKS &amp; BENEFITS (ONE PER LINE)</label>
                    <%-- Trường nhập văn bản nhiều dòng. --%>
                    <textarea id="villaPerks" name="perksBenefits" class="modal-textarea"></textarea>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">KEY FACTS LINE (SHOWN UNDER THE VILLA NAME)</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input id="villaKeyFacts" name="keyFacts" type="text" maxlength="200" class="modal-input"
                           placeholder="PRIVATE GARDEN VIEW · 1 KING BED · 75 M² · 2 GUESTS">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">FILTERABLE FEATURES <small style="text-transform:none; font-weight:400;">(tick "opt." when offered on request / at extra cost)</small></label>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="amenity-picker">
                        <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <c:set var="pickerGroup" value=""/>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        <c:forEach var="opt" items="${amenityOptions}">
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            <c:if test="${opt.amenityGroup ne pickerGroup}">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="group"><c:out value="${opt.amenityGroup}"/></span>
                                <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <c:set var="pickerGroup" value="${opt.amenityGroup}"/>
                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                            </c:if>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="row">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label><input type="checkbox" name="amenityId" value="${opt.amenityId}" data-amenity="${opt.amenityId}"> <c:out value="${opt.amenityName}"/></label>
                                <%-- Khai báo thẻ small và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <small><label><input type="checkbox" name="optionalAmenityId" value="${opt.amenityId}" data-optional="${opt.amenityId}"> opt.</label></small>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                        </c:forEach>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group" style="display:flex; align-items:center; gap:8px;">
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="checkbox" id="villaIsActive" name="isActive" value="true" checked />
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="villaIsActive" style="font-size:13px; cursor:pointer;">Active for booking</label>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-actions">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-secondary" onclick="closeModals()">Cancel</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-primary">Save Category</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="unitModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3 class="modal-title" id="unitModalTitle">Add Villa</h3>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form action="${pageContext.request.contextPath}/admin/master-data/save" method="POST">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="itemType" value="unit" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" id="unitVillaId" name="villaId" value="0" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">VILLA NUMBER</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="text" id="unitNumber" name="villaNumber" class="modal-input" required maxlength="50" placeholder="e.g. V-121" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="modal-label">CATEGORY</label>
                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                        <select id="unitCategory" name="villaCategoryId" class="modal-select" required>
                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                            <c:forEach var="cat" items="${villaCategories}">
                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                <option value="${cat.villaCategoryId}"><c:out value="${cat.categoryName}"/></option>
                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                            </c:forEach>
                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                        </select>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label class="modal-label">NOTES</label>
                    <%-- Trường nhập văn bản nhiều dòng. --%>
                    <textarea id="unitNotes" name="notes" class="modal-textarea"></textarea>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p style="font-size:12px; color:var(--color-text-muted);">Front desk and housekeeping status are managed by Reception / Housekeeping.</p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-actions">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-secondary" onclick="closeModals()">Cancel</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="submit" class="btn-primary">Save Villa</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="modal-overlay" id="spaModalOverlay">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="modal-dialog">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h3 class="modal-title" id="spaModalTitle">Add Spa Service</h3>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            <form action="${pageContext.request.contextPath}/admin/master-data/save" method="POST" enctype="multipart/form-data">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="itemType" value="spa" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" id="spaServiceId" name="spaServiceId" value="0" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="acknowledgeImpact" value="true" />

                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="spaServiceName">SERVICE NAME</label>
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="text" id="spaServiceName" name="serviceName" class="modal-input"
                                        required placeholder="e.g. Deep Tissue Restorative Massage" />
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="spaCategory">CATEGORY</label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="spaCategory" name="category" class="modal-select"
                                            style="cursor:pointer;">
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Massage">Massage</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Facial">Facial</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Body Treatment">Body Treatment</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Yoga">Yoga</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Hydrotherapy">Hydrotherapy</option>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="spaDurationMinutes">DURATION (MINUTES)</label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="spaDurationMinutes" name="durationMinutes" class="modal-select"
                                            style="cursor:pointer;">
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="30">30 minutes</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="45">45 minutes</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="60" selected>60 minutes</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="75">75 minutes</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="90">90 minutes</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="120">120 minutes</option>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="spaPrice">PRICE (VND)</label>
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="number" id="spaPrice" name="price" class="modal-input" required
                                        step="1" min="0" value="3091920" />
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="spaImageFile">IMAGE FROM COMPUTER</label>
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="hidden" id="spaImagePath" name="spaImagePath" />
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="file" id="spaImageFile" name="spaImageFile" class="modal-input"
                                        accept="image/jpeg,image/png,image/gif" />
                                    <%-- Khai báo thẻ small và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <small style="display:block; margin-top:6px; color:var(--color-text-muted);">Current image is shown below. Choose a file only to replace it &middot; JPEG, PNG or GIF &middot; maximum 5 MB</small>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="villa-image-editor">
                                        <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                                        <img id="spaImagePreview" class="villa-image-preview" alt="Spa service preview" hidden />
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div id="spaImageEmpty" class="villa-image-empty">No image selected</div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="spaDescription">DESCRIPTION</label>
                                    <%-- Trường nhập văn bản nhiều dòng. --%>
                                    <textarea id="spaDescription" name="description" class="modal-textarea"
                                        placeholder="Description of the therapeutic benefits..."></textarea>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group" style="display:flex; align-items:center; gap:8px;">
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="checkbox" id="spaIsActive" name="isActive" value="true" checked
                                        style="width:16px; height:16px; cursor:pointer;" />
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label for="spaIsActive"
                                        style="font-size:13px; font-weight:500; cursor:pointer;">Active for appointment
                                        scheduling</label>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-actions">
                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                    <button type="button" class="btn-secondary" onclick="closeModals()">Cancel</button>
                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                    <button type="submit" class="btn-primary" id="btn-save-spa">Save Spa
                                        Service</button>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            </form>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="modal-overlay" id="retreatModalOverlay">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="modal-dialog">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h3 class="modal-title" id="retreatModalTitle">Add Retreat Package</h3>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            <form action="${pageContext.request.contextPath}/admin/master-data/save" method="POST" enctype="multipart/form-data">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="itemType" value="retreat" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" id="retreatPackageId" name="packageId" value="0" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="acknowledgeImpact" value="true" />

                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="retreatPackageName">PACKAGE NAME</label>
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="text" id="retreatPackageName" name="packageName" class="modal-input"
                                        required placeholder="e.g. 5-Day Mindful Zen Awakening" />
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="retreatGoalCategory">GOAL CATEGORY (GWI
                                            STANDARDS)</label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="retreatGoalCategory" name="goalCategory" class="modal-select"
                                            style="cursor:pointer;">
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Mindfulness">Mindfulness</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Detox">Detox / Detoxification</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Detoxification">Detoxification</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Ayurveda">Ayurveda</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Yoga & Movement">Yoga &amp; Movement</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Sleep & Recovery">Sleep &amp; Recovery</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Stress Relief">Stress Relief</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Weight Management">Weight Management</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Healthy Aging">Healthy Aging</option>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="retreatDurationDays">DURATION (DAYS)</label>
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="number" id="retreatDurationDays" name="durationDays"
                                            class="modal-input" required min="1" max="30" value="5" />
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="retreatTotalPrice">TOTAL PACKAGE PRICE
                                            (VND)</label>
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="number" id="retreatTotalPrice" name="totalPrice"
                                            class="modal-input" required step="1" min="0" value="66991600" />
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label">PAYMENT POLICY</label>
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="text" class="modal-input" readonly
                                            value="50% deposit or full payment at booking"
                                            style="background:#F5F4EF; cursor:not-allowed;" />
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="retreatIncludedSpaSessions">INCLUDED SPA
                                            SESSIONS</label>
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="number" id="retreatIncludedSpaSessions" name="includedSpaSessions"
                                            class="modal-input" required min="0" max="20" value="3" />
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div>
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="modal-label" for="retreatIncludedMealPlan">INCLUDED MEAL
                                            PLAN</label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="retreatIncludedMealPlan" name="includedMealPlan"
                                            class="modal-select" style="cursor:pointer;">
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Full Board">Full Board (All meals included)</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Half Board">Half Board (Breakfast &amp; Dinner)</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Bed & Breakfast">Bed &amp; Breakfast</option>
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            <option value="Detox Juice & Organic Meals">Detox Juice &amp; Organic Meals
                                            <%-- Một lựa chọn bên trong danh sách select. --%>
                                            </option>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="retreatImageFile">IMAGE FROM COMPUTER</label>
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="hidden" id="retreatImagePath" name="retreatImagePath" />
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="file" id="retreatImageFile" name="retreatImageFile" class="modal-input"
                                        accept="image/jpeg,image/png,image/gif" />
                                    <%-- Khai báo thẻ small và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <small style="display:block; margin-top:6px; color:var(--color-text-muted);">JPEG, PNG or GIF &middot; maximum 5 MB</small>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="villa-image-editor">
                                        <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                                        <img id="retreatImagePreview" class="villa-image-preview" alt="Retreat package preview" hidden />
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div id="retreatImageEmpty" class="villa-image-empty">No image selected</div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group">
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label class="modal-label" for="retreatDescription">DESCRIPTION</label>
                                    <%-- Trường nhập văn bản nhiều dòng. --%>
                                    <textarea id="retreatDescription" name="description" class="modal-textarea"
                                        placeholder="Comprehensive itinerary and retreat inclusions..."></textarea>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group" style="display:flex; align-items:center; gap:8px;">
                                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                    <input type="checkbox" id="retreatIsActive" name="isActive" value="true" checked
                                        style="width:16px; height:16px; cursor:pointer;" />
                                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                    <label for="retreatIsActive"
                                        style="font-size:13px; font-weight:500; cursor:pointer;">Active for guest
                                        booking</label>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-actions">
                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                    <button type="button" class="btn-secondary" onclick="closeModals()">Cancel</button>
                                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                    <button type="submit" class="btn-primary" id="btn-save-retreat">Save
                                        Package</button>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            </form>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="modal-overlay" id="foodModalOverlay">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="modal-dialog">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h3 class="modal-title" id="foodModalTitle">Add Food Item</h3>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            <form action="${pageContext.request.contextPath}/admin/master-data/save" method="POST" enctype="multipart/form-data">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" name="itemType" value="food" />
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="hidden" id="foodMenuItemId" name="menuItemId" value="0" />
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group"><label class="modal-label" for="foodItemName">DISH NAME</label><input id="foodItemName" name="itemName" class="modal-input" required maxlength="150" placeholder="e.g. Grilled organic salmon" /></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row"><div><label class="modal-label" for="foodCategory">CATEGORY</label><input id="foodCategory" name="category" class="modal-input" required maxlength="100" placeholder="e.g. Main, Salad, Beverage" /></div><div><label class="modal-label" for="foodMealType">MEAL TYPE</label><select id="foodMealType" name="mealType" class="modal-select"><option value="Breakfast">Breakfast</option><option value="Lunch">Lunch</option><option value="Dinner">Dinner</option><option value="A-la-carte">A-la-carte</option></select></div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-row"><div><label class="modal-label" for="foodPrice">PRICE (VND)</label><input id="foodPrice" name="price" class="modal-input" type="number" required min="0" step="1" value="0" /></div><div><label class="modal-label" for="foodAllergens">ALLERGENS</label><input id="foodAllergens" name="allergens" class="modal-input" maxlength="500" placeholder="None, Fish, Peanut..." /></div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group"><label class="modal-label" for="foodDietaryTags">DIETARY TAGS</label><input id="foodDietaryTags" name="dietaryTags" class="modal-input" maxlength="500" placeholder="Vegan, Vegetarian, Gluten-Free..." /></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group"><label class="modal-label" for="foodImageFile">IMAGE FROM COMPUTER</label><input type="hidden" id="foodImagePath" name="foodImagePath" /><input type="file" id="foodImageFile" name="foodImageFile" class="modal-input" accept="image/jpeg,image/png,image/gif" /><small style="display:block;margin-top:6px;color:var(--color-text-muted);">JPEG, PNG or GIF · maximum 5 MB</small><div class="villa-image-editor"><img id="foodImagePreview" class="villa-image-preview" alt="Dish preview" hidden /><div id="foodImageEmpty" class="villa-image-empty">No image selected</div></div></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group"><label class="modal-label" for="foodDescription">DESCRIPTION</label><textarea id="foodDescription" name="description" class="modal-textarea" placeholder="Dish description shown in Dining..."></textarea></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-form-group" style="display:flex;align-items:center;gap:8px;"><input type="checkbox" id="foodIsAvailable" name="isAvailable" value="true" checked style="width:16px;height:16px;cursor:pointer;"/><label for="foodIsAvailable" style="font-size:13px;font-weight:500;cursor:pointer;">Available in Dining</label></div>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="modal-actions"><button type="button" class="btn-secondary" onclick="closeModals()">Cancel</button><button type="submit" class="btn-primary">Save Food Item</button></div>
                            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                            </form>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>

                    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
                    <script>

                        const d = new Date();
                        const opts = { day: 'numeric', month: 'short', year: 'numeric' };
                        const dateEl = document.getElementById('topbarDate');
                        if (dateEl) {
                            dateEl.textContent = d.toLocaleDateString('en-GB', opts);
                        }

                        const activeTab = "${activeTab}";

                        function refreshVillaImagePreview() {
                            const input = document.getElementById('villaImage');
                            const preview = document.getElementById('villaImagePreview');
                            const empty = document.getElementById('villaImageEmpty');
                            if (!input || !preview || !empty) return;
                            const path = (input.value || '').trim().replace(/^\/+/, '');
                            if (!path || !path.startsWith('images/')) {
                                preview.hidden = true;
                                empty.hidden = false;
                                return;
                            }
                            preview.src = '${pageContext.request.contextPath}/' + path;
                            preview.onerror = function () { preview.hidden = true; empty.hidden = false; };
                            preview.hidden = false;
                            empty.hidden = true;
                        }

                        document.getElementById('villaImageFile').addEventListener('change', function () {
                            const file = this.files && this.files[0];
                            const preview = document.getElementById('villaImagePreview');
                            const empty = document.getElementById('villaImageEmpty');
                            if (!file) {
                                refreshVillaImagePreview();
                                return;
                            }
                            preview.src = URL.createObjectURL(file);
                            preview.hidden = false;
                            empty.hidden = true;
                        });

                        function refreshCatalogImagePreview(pathInputId, fileInputId, previewId, emptyId) {
                            const pathInput = document.getElementById(pathInputId);
                            const fileInput = document.getElementById(fileInputId);
                            const preview = document.getElementById(previewId);
                            const empty = document.getElementById(emptyId);
                            const file = fileInput && fileInput.files && fileInput.files[0];
                            if (!pathInput || !preview || !empty) return;
                            if (file) {
                                preview.src = URL.createObjectURL(file);
                                preview.hidden = false;
                                empty.hidden = true;
                                return;
                            }
                            const path = (pathInput.value || '').trim().replace(/^\/+/, '');
                            if (!path || !path.startsWith('images/')) {
                                preview.hidden = true;
                                empty.hidden = false;
                                return;
                            }
                            preview.src = '${pageContext.request.contextPath}/' + path;
                            preview.onerror = function () { preview.hidden = true; empty.hidden = false; };
                            preview.hidden = false;
                            empty.hidden = true;
                        }

                        function spaCategoryPreviewImage() {
                            const category = (document.getElementById('spaCategory').value || '')
                                .trim().toUpperCase();
                            if (category === 'FACIAL' || category === 'FACIAL CARE') {
                                return 'images/botanical-ritual-2473.png';
                            }
                            if (category === 'BODY TREATMENT') {
                                return 'images/feature-image-7796.png';
                            }
                            return 'images/feature-image-7139.png';
                        }

                        function refreshSpaImagePreview() {
                            const pathInput = document.getElementById('spaImagePath');
                            const serviceIdInput = document.getElementById('spaServiceId');
                            const savedPath = pathInput ? pathInput.value : '';
                            if ((savedPath || '').trim()) {
                                refreshCatalogImagePreview('spaImagePath', 'spaImageFile', 'spaImagePreview', 'spaImageEmpty');
                                return;
                            }
                            const fileInput = document.getElementById('spaImageFile');
                            const preview = document.getElementById('spaImagePreview');
                            const empty = document.getElementById('spaImageEmpty');
                            const file = fileInput && fileInput.files && fileInput.files[0];
                            if (file) {
                                preview.src = URL.createObjectURL(file);
                                preview.onerror = function () { preview.hidden = true; empty.hidden = false; };
                                preview.hidden = false;
                                empty.hidden = true;
                                return;
                            }
                            if (!serviceIdInput || serviceIdInput.value === '0') {
                                preview.hidden = true;
                                empty.hidden = false;
                                return;
                            }

                            preview.src = '${pageContext.request.contextPath}/' + spaCategoryPreviewImage();
                            preview.onerror = function () { preview.hidden = true; empty.hidden = false; };
                            preview.hidden = false;
                            empty.hidden = true;
                        }

                        function refreshRetreatImagePreview() {
                            refreshCatalogImagePreview('retreatImagePath', 'retreatImageFile', 'retreatImagePreview', 'retreatImageEmpty');
                        }

                        function refreshFoodImagePreview() {
                            const pathInput = document.getElementById('foodImagePath');
                            const fileInput = document.getElementById('foodImageFile');
                            const preview = document.getElementById('foodImagePreview');
                            const empty = document.getElementById('foodImageEmpty');
                            const file = fileInput && fileInput.files && fileInput.files[0];
                            const savedPath = pathInput ? pathInput.value.trim().replace(/^\/+/, '') : '';
                            if (file) {
                                preview.src = URL.createObjectURL(file);
                            } else if (savedPath.startsWith('images/')) {
                                preview.src = '${pageContext.request.contextPath}/' + savedPath;
                            } else {


                                preview.src = '${pageContext.request.contextPath}/images/ember-kitchen-785.png';
                            }
                            preview.onerror = function () { preview.hidden = true; empty.hidden = false; };
                            preview.hidden = false;
                            empty.hidden = true;
                        }

                        document.getElementById('spaImageFile').addEventListener('change', refreshSpaImagePreview);
                        document.getElementById('spaCategory').addEventListener('change', function () {
                            const pathInput = document.getElementById('spaImagePath');
                            const fileInput = document.getElementById('spaImageFile');
                            const hasUpload = fileInput && fileInput.files && fileInput.files[0];
                            if ((!pathInput || !pathInput.value.trim()) && !hasUpload) {
                                refreshSpaImagePreview();
                            }
                        });
                        document.getElementById('retreatImageFile').addEventListener('change', refreshRetreatImagePreview);
                        document.getElementById('foodImageFile').addEventListener('change', refreshFoodImagePreview);


                        function selectRow(rowElement) {
                            const table = rowElement.closest('table');
                            if (table) {
                                table.querySelectorAll('tr').forEach(r => r.classList.remove('row-selected'));
                            }
                            rowElement.classList.add('row-selected');
                        }

                        function openAddModal() {
                            if (activeTab === 'villa') {
                document.getElementById('villaModalTitle').innerText = 'Add Villa Category';
                document.getElementById('villaCategoryId').value = '0';
                document.getElementById('villaCategoryName').value = '';
                document.getElementById('villaDisplayOrder').value = '1';
                document.getElementById('villaMaxOccupancy').value = '2';
                document.getElementById('villaBedrooms').value = '1';
                document.getElementById('villaArea').value = '75';
                document.getElementById('villaBasePrice').value = '11594700';
                ['villaTagline', 'villaDescription', 'villaView', 'villaBed', 'villaBathrooms',
                 'villaImage', 'villaFeatures', 'villaPerks', 'villaKeyFacts'].forEach(function (id) {
                    document.getElementById(id).value = '';
                });
                document.getElementById('villaImageFile').value = '';
                setAmenityChoices('');
                document.getElementById('villaIsActive').checked = true;
                refreshVillaImagePreview();
                document.getElementById('villaModalOverlay').style.display = 'flex';
            } else if (activeTab === 'inventory') {
                document.getElementById('unitModalTitle').innerText = 'Add Villa';
                document.getElementById('unitVillaId').value = '0';
                document.getElementById('unitNumber').value = '';
                document.getElementById('unitNotes').value = '';
                document.getElementById('unitModalOverlay').style.display = 'flex';
            } else if (activeTab === 'spa') {
                                document.getElementById('spaModalTitle').innerText = 'Add Spa Service';
                                document.getElementById('spaServiceId').value = '0';
                                document.getElementById('spaServiceName').value = '';
                                document.getElementById('spaCategory').value = 'Massage';
                                document.getElementById('spaDurationMinutes').value = '60';
                                document.getElementById('spaPrice').value = '3091920';
                                document.getElementById('spaDescription').value = '';
                                document.getElementById('spaImagePath').value = '';
                                document.getElementById('spaImageFile').value = '';
                                document.getElementById('spaIsActive').checked = true;
                                refreshSpaImagePreview();
                                document.getElementById('spaModalOverlay').style.display = 'flex';
                            } else if (activeTab === 'retreat') {
                                document.getElementById('retreatModalTitle').innerText = 'Add Retreat Package';
                                document.getElementById('retreatPackageId').value = '0';
                                document.getElementById('retreatPackageName').value = '';
                                document.getElementById('retreatGoalCategory').value = 'Mindfulness';
                                document.getElementById('retreatDurationDays').value = '5';
                                document.getElementById('retreatTotalPrice').value = '66991600';
                                document.getElementById('retreatIncludedSpaSessions').value = '3';
                                document.getElementById('retreatIncludedMealPlan').value = 'Full Board';
                                document.getElementById('retreatDescription').value = '';
                                document.getElementById('retreatImagePath').value = '';
                                document.getElementById('retreatImageFile').value = '';
                                document.getElementById('retreatIsActive').checked = true;
                                refreshRetreatImagePreview();
                                document.getElementById('retreatModalOverlay').style.display = 'flex';
                            } else if (activeTab === 'food') {
                                document.getElementById('foodModalTitle').innerText = 'Add Food Item';
                                document.getElementById('foodMenuItemId').value = '0';
                                document.getElementById('foodItemName').value = '';
                                document.getElementById('foodCategory').value = '';
                                document.getElementById('foodMealType').value = 'Breakfast';
                                document.getElementById('foodPrice').value = '0.00';
                                document.getElementById('foodAllergens').value = 'None';
                                document.getElementById('foodDietaryTags').value = '';
                                document.getElementById('foodDescription').value = '';
                                document.getElementById('foodImagePath').value = '';
                                document.getElementById('foodImageFile').value = '';
                                document.getElementById('foodIsAvailable').checked = true;
                                refreshFoodImagePreview();
                                document.getElementById('foodModalOverlay').style.display = 'flex';
                            }
                        }


                        function setAmenityChoices(pairs) {
            var chosen = {};
            (pairs || '').split(',').forEach(function (pair) {
                var parts = pair.split(':');
                if (parts[0]) { chosen[parts[0]] = parts[1]; }
            });
            document.querySelectorAll('[data-amenity]').forEach(function (box) {
                box.checked = Object.prototype.hasOwnProperty.call(chosen, box.dataset.amenity);
            });
            document.querySelectorAll('[data-optional]').forEach(function (box) {
                box.checked = chosen[box.dataset.optional] === 'Optional';
            });
        }

                        function openEditVillaModal(btn) {
            var d = btn.dataset;
            document.getElementById('villaModalTitle').innerText = 'Edit Villa Category';
            document.getElementById('villaCategoryId').value = d.id;
            document.getElementById('villaCategoryName').value = d.name;
            document.getElementById('villaDisplayOrder').value = d.order;
            document.getElementById('villaMaxOccupancy').value = d.occupancy;
            document.getElementById('villaBedrooms').value = d.bedrooms;
            document.getElementById('villaArea').value = d.area;
            document.getElementById('villaBasePrice').value = d.price;
            document.getElementById('villaTagline').value = d.tagline || '';
            document.getElementById('villaDescription').value = d.description || '';
            document.getElementById('villaView').value = d.view || '';
            document.getElementById('villaBed').value = d.bed || '';
            document.getElementById('villaBathrooms').value = d.bathrooms || '';
            document.getElementById('villaImage').value = d.image || '';
            document.getElementById('villaImageFile').value = '';
            document.getElementById('villaFeatures').value = d.features || '';
            document.getElementById('villaPerks').value = d.perks || '';
            document.getElementById('villaKeyFacts').value = d.keyFacts || '';
            setAmenityChoices(d.tags);
            document.getElementById('villaIsActive').checked = d.active === 'true';
            refreshVillaImagePreview();
            document.getElementById('villaModalOverlay').style.display = 'flex';
        }

                        function openEditUnitModal(btn) {
            var d = btn.dataset;
            document.getElementById('unitModalTitle').innerText = 'Edit Villa';
            document.getElementById('unitVillaId').value = d.id;
            document.getElementById('unitNumber').value = d.number;
            document.getElementById('unitCategory').value = d.category;
            document.getElementById('unitNotes').value = d.notes || '';
            document.getElementById('unitModalOverlay').style.display = 'flex';
        }

                        function editSpa(id) {
                            const row = document.getElementById('spa-row-' + id);
                            if (!row) return;
                            const name = row.getAttribute('data-name');
                            const cat = row.getAttribute('data-category');
                            const dur = row.getAttribute('data-duration');
                            const price = row.getAttribute('data-price');
                            const active = row.getAttribute('data-active') === 'true';
                            const image = row.getAttribute('data-image') || '';
                            const desc = row.getAttribute('data-description') || ''; // Keep editable source data independent of UI language.

                            document.getElementById('spaModalTitle').innerText = 'Edit Spa Service';
                            document.getElementById('spaServiceId').value = id;
                            document.getElementById('spaServiceName').value = name;

                            const catSelect = document.getElementById('spaCategory');
                            for (let i = 0; i < catSelect.options.length; i++) {
                                if (catSelect.options[i].value.toLowerCase() === (cat || '').toLowerCase()) {
                                    catSelect.selectedIndex = i;
                                    break;
                                }
                            }

                            const durSelect = document.getElementById('spaDurationMinutes');
                            for (let i = 0; i < durSelect.options.length; i++) {
                                if (durSelect.options[i].value === String(dur)) {
                                    durSelect.selectedIndex = i;
                                    break;
                                }
                            }

                            document.getElementById('spaPrice').value = price;
                            document.getElementById('spaDescription').value = desc;
                            document.getElementById('spaImagePath').value = image;
                            document.getElementById('spaImageFile').value = '';
                            document.getElementById('spaIsActive').checked = active;
                            refreshSpaImagePreview();
                            document.getElementById('spaModalOverlay').style.display = 'flex';
                        }

                        function editRetreat(id) {
                            const row = document.getElementById('retreat-row-' + id);
                            if (!row) return;
                            const name = row.getAttribute('data-name');
                            const goal = row.getAttribute('data-goal') || '';
                            const duration = row.getAttribute('data-duration') || '3';
                            const price = row.getAttribute('data-price') || '0';
                            const sessions = row.getAttribute('data-sessions') || '0';
                            const meal = row.getAttribute('data-meal') || '';
                            const active = row.getAttribute('data-active') === 'true';
                            const image = row.getAttribute('data-image') || '';
                            const desc = row.getAttribute('data-description') || ''; // Keep editable source data independent of UI language.

                            document.getElementById('retreatModalTitle').innerText = 'Edit Retreat Package';
                            document.getElementById('retreatPackageId').value = id;
                            document.getElementById('retreatPackageName').value = name;


                            const goalSelect = document.getElementById('retreatGoalCategory');
                            let matched = false;
                            for (let i = 0; i < goalSelect.options.length; i++) {
                                const val = goalSelect.options[i].value;
                                if (val.toLowerCase() === goal.toLowerCase() ||
                                    (goal.toLowerCase().includes('detox') && val.toLowerCase().includes('detox'))) {
                                    goalSelect.selectedIndex = i;
                                    matched = true;
                                    break;
                                }
                            }
                            if (!matched && goal) {
                                const opt = new Option(goal, goal, true, true);
                                goalSelect.add(opt);
                            }

                            document.getElementById('retreatDurationDays').value = duration;
                            document.getElementById('retreatTotalPrice').value = price;
                            document.getElementById('retreatIncludedSpaSessions').value = sessions;


                            const mealSelect = document.getElementById('retreatIncludedMealPlan');
                            let matchedMeal = false;
                            for (let i = 0; i < mealSelect.options.length; i++) {
                                if (mealSelect.options[i].value.toLowerCase() === meal.toLowerCase()) {
                                    mealSelect.selectedIndex = i;
                                    matchedMeal = true;
                                    break;
                                }
                            }
                            if (!matchedMeal && meal) {
                                const optMeal = new Option(meal, meal, true, true);
                                mealSelect.add(optMeal);
                            }

                            document.getElementById('retreatDescription').value = desc;
                            document.getElementById('retreatImagePath').value = image;
                            document.getElementById('retreatImageFile').value = '';
                            document.getElementById('retreatIsActive').checked = active;
                            refreshRetreatImagePreview();
                            document.getElementById('retreatModalOverlay').style.display = 'flex';
                        }

                        function editFood(id) {
                            const row = document.getElementById('food-row-' + id);
                            if (!row) return;
                            const sourceDescription = row.getAttribute('data-description') || '';
                            document.getElementById('foodModalTitle').innerText = 'Edit Food Item';
                            document.getElementById('foodMenuItemId').value = id;
                            document.getElementById('foodItemName').value = row.getAttribute('data-name') || '';
                            document.getElementById('foodCategory').value = row.getAttribute('data-category') || '';
                            document.getElementById('foodMealType').value = row.getAttribute('data-meal') || 'Breakfast';
                            document.getElementById('foodPrice').value = row.getAttribute('data-price') || '0';
                            document.getElementById('foodAllergens').value = row.getAttribute('data-allergens') || 'None';
                            document.getElementById('foodDietaryTags').value = row.getAttribute('data-tags') || '';
                            document.getElementById('foodDescription').value = sourceDescription;
                            document.getElementById('foodImagePath').value = row.getAttribute('data-image') || '';
                            document.getElementById('foodImageFile').value = '';
                            document.getElementById('foodIsAvailable').checked = row.getAttribute('data-available') === 'true';
                            refreshFoodImagePreview();
                            document.getElementById('foodModalOverlay').style.display = 'flex';
                        }


                        function openEditSpaModal(id, name, cat, dur, price, desc, active) { editSpa(id); }
                        function openEditRetreatModal(id, name, goal, days, price, dep, spaSessions, meal, desc, active) { editRetreat(id); }

                        function closeModals() {
                            document.getElementById('villaModalOverlay').style.display = 'none';
                            document.getElementById('unitModalOverlay').style.display = 'none';
                            document.getElementById('spaModalOverlay').style.display = 'none';
                            document.getElementById('retreatModalOverlay').style.display = 'none';
                            document.getElementById('foodModalOverlay').style.display = 'none';
                        }


                        function toggleProfileDropdown() {
                            const pop = document.getElementById('profilePopover');
                            if (pop) {
                                pop.style.display = (pop.style.display === 'none' || pop.style.display === '') ? 'block' : 'none';
                            }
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
                    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
                    <script>

                        ['villaBasePrice', 'spaPrice', 'retreatTotalPrice', 'foodPrice'].forEach(function (id) {
                            const raw = document.getElementById(id);
                            if (!raw) return;
                            const display = raw.cloneNode(false);
                            display.type = 'text';
                            display.id = id + 'Display';
                            display.removeAttribute('name');
                            display.removeAttribute('step');
                            display.removeAttribute('min');
                            display.setAttribute('inputmode', 'numeric');
                            display.setAttribute('pattern', '[0-9]+([.][0-9]{3})*');
                            display.autocomplete = 'off';
                            raw.type = 'hidden';
                            raw.removeAttribute('required');
                            raw.insertAdjacentElement('afterend', display);
                            const label = document.querySelector('label[for="' + id + '"]');
                            if (label) label.htmlFor = display.id;
                            function group(value) {
                                return value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
                            }
                            function loadPrice() {
                                const value = raw.value.replace(/\.0+$/, '');
                                display.value = /^\d+$/.test(value) ? group(value) : value;
                            }
                            display.addEventListener('input', function () {
                                const digitsBefore = display.value.slice(0, display.selectionStart).replace(/\D/g, '').length;
                                if (!/^[\d.]*$/.test(display.value)) return;
                                const digits = display.value.replace(/\./g, '');
                                raw.value = digits;
                                display.value = group(digits);
                                let position = 0, count = 0;
                                while (position < display.value.length && count < digitsBefore) {
                                    if (/\d/.test(display.value[position])) count++;
                                    position++;
                                }
                                display.setSelectionRange(position, position);
                            });
                            const overlay = raw.closest('[id$="ModalOverlay"]');
                            if (overlay) new MutationObserver(loadPrice).observe(overlay, {attributes:true, attributeFilter:['style','class']});
                            raw.form.addEventListener('reset', function () { setTimeout(loadPrice, 0); });
                            loadPrice();
                        });
                    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
                    </script>
                    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
                    <script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261104-access-review-9"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
                <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
                </body>

                <%-- Khai báo phần tử gốc của tài liệu HTML. --%>
                </html>
