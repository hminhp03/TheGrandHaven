<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%--
  health-profile-edit.jsp — Tạo/cập nhật hồ sơ sức khỏe và thông tin liên quan.
  Module 1 · View; form gửi đến /health/profile hoặc /health/companions tùy chế độ.
  Các danh sách và thông báo được Controller đưa vào request; JSP chỉ hiển thị và thu nhận lựa chọn.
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
    <title>New Health Profile — The Grand Haven</title>
    <style>html.hc-initializing body { visibility: hidden; }</style>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/health-page-ready.js?v=20261111-1"></script>

    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@500;600;700&family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@400;500;600;700&display=optional" rel="stylesheet">
    <style>
        :root {
            --bg-page: #F5F4EF;
            --bg-card: #FFFFFF;
            --bg-subnav: #E9E4D9;
            --color-primary: #353E35;
            --color-text-dark: #2B2E28;
            --color-text-muted: #6B7265;
            --color-accent-terracotta: #B47C56;
            --color-badge-olive: #72795B;
            --color-badge-brown: #94794B;
            --color-badge-diet: #545F51;
            --color-badge-pref: #676E62;
            --color-badge-mod: #545E50;
            --color-badge-sev: #B86B35;
            --color-badge-fatal: #DC2626;
            --color-save-btn: #545B4B;
            --color-danger-btn: #C22B2B;
            --color-footer-bg: #444A3C;
            --border-light: #E7E3D8;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
            background-color: var(--bg-page);
            color: var(--color-text-dark);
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


        .page-container {
            max-width: 1240px;
            margin: 0 auto;
            padding: 40px 24px 80px;
        }

        .page-header {
            margin-bottom: 32px;
        }

        .script-kicker {
            font-family: 'Dancing Script', cursive;
            font-size: 26px;
            color: var(--color-accent-terracotta);
            margin-bottom: 4px;
            display: block;
        }

        .page-title {
            font-family: 'Raleway', sans-serif;
            font-size: 40px;
            font-weight: 600;
            color: var(--color-text-dark);
            letter-spacing: -0.5px;
        }


        .content-grid {
            display: grid;
            grid-template-columns: 1fr 340px;
            gap: 32px;
            align-items: start;
        }

        .left-col {
            display: flex;
            flex-direction: column;
            gap: 28px;
        }


        .section-header-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 12px;
        }

        .section-heading {
            font-family: 'Raleway', sans-serif;
            font-size: 20px;
            font-weight: 600;
            color: var(--color-text-dark);
        }

        .section-instruction {
            font-size: 12px;
            color: var(--color-text-muted);
        }

        .count-pill {
            display: inline-block;
            font-size: 11px;
            font-weight: 600;
            padding: 3px 10px;
            border-radius: 12px;
            color: #FFFFFF;
        }
        .count-pill.khaki { background-color: #8C846C; }


        .mode-selection-container {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
        }

        .mode-card {
            background-color: var(--bg-card);
            border: 1.5px solid var(--border-light);
            border-radius: 8px;
            padding: 18px 20px;
            cursor: pointer;
            display: flex;
            gap: 14px;
            transition: all 0.2s;
        }

        .mode-card.active {
            border-color: #9A8356;
            background-color: #FAF8F2;
        }

        .mode-radio-icon {
            width: 18px;
            height: 18px;
            border-radius: 50%;
            border: 1.5px solid #8E836A;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-top: 2px;
            flex-shrink: 0;
        }

        .mode-card.active .mode-radio-icon::after {
            content: '';
            width: 9px;
            height: 9px;
            border-radius: 50%;
            background-color: #9A8356;
        }

        .mode-title {
            font-size: 13.5px;
            font-weight: 600;
            color: var(--color-text-dark);
            margin-bottom: 4px;
        }

        .mode-desc {
            font-size: 11.5px;
            color: var(--color-text-muted);
            line-height: 1.4;
        }


        .secure-banner-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 8px;
            padding: 16px 20px;
            display: flex;
            align-items: center;
            gap: 14px;
        }

        .secure-text {
            font-size: 12px;
            color: var(--color-text-muted);
        }


        .identity-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 8px;
            padding: 24px;
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px 24px;
        }

        .form-field-group {
            display: flex;
            flex-direction: column;
            gap: 6px;
        }

        .form-field-group.full-width {
            grid-column: 1 / -1;
        }

        .field-label {
            font-size: 10.5px;
            font-weight: 700;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            color: var(--color-text-dark);
        }

        .field-input, .field-select, .field-textarea {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #DED8CC;
            border-radius: 6px;
            background-color: #FFFFFF;
            font-family: inherit;
            font-size: 13.5px;
            color: var(--color-text-dark);
        }

        .field-textarea {
            min-height: 80px;
            resize: vertical;
        }


        .data-section-box {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .sub-box-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 8px;
            padding: 20px 24px;
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .sub-box-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding-bottom: 12px;
            border-bottom: 1px solid #F4EFE6;
        }

        .sub-box-title {
            font-size: 13px;
            font-weight: 700;
            color: var(--color-text-dark);
        }

        .sub-box-note {
            font-size: 11.5px;
            color: var(--color-text-muted);
        }


        .existing-item-row {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            padding-bottom: 12px;
            border-bottom: 1px solid #F7F4EC;
        }

        .existing-item-row:last-child {
            padding-bottom: 0;
            border-bottom: none;
        }

        .item-info-col {
            display: flex;
            flex-direction: column;
            gap: 3px;
        }

        .item-title {
            font-size: 13.5px;
            font-weight: 600;
            color: var(--color-text-dark);
        }

        .item-desc {
            font-size: 12px;
            color: var(--color-text-muted);
        }


        .status-badge {
            font-size: 9.5px;
            font-weight: 700;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            padding: 3px 8px;
            border-radius: 4px;
            color: #FFFFFF;
        }
        .badge-active { background-color: #8C784C; }
        .badge-dietary { background-color: #555E51; }
        .badge-pref { background-color: #697063; }
        .badge-fatal { background-color: #DC2626; }
        .badge-severe { background-color: #B86B35; }
        .badge-moderate { background-color: #545E50; }
        .badge-mild { background-color: #8C8874; }
        .badge-unshared { background-color: #A24B3C; }



        .consent-row {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-top: 6px;
        }

        .consent-row input[type="checkbox"] {
            width: 16px;
            height: 16px;
            accent-color: #353E35;
            cursor: pointer;
        }

        .consent-label {
            font-size: 12px;
            color: var(--color-text-dark);
            cursor: pointer;
        }

        .btn-modal-trigger {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 9px 16px;
            border: 1px dashed #A89F88;
            background-color: #FAF8F2;
            color: #4A4638;
            border-radius: 6px;
            font-size: 12.5px;
            font-weight: 500;
            cursor: pointer;
            width: fit-content;
            transition: all 0.2s;
        }

        .btn-modal-trigger:hover {
            background-color: #F2EDE0;
            border-color: #8A7E64;
        }


        .right-col {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }

        .sidebar-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 8px;
            padding: 24px;
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .progress-header {
            display: flex;
            justify-content: space-between;
            font-size: 12px;
            color: var(--color-text-muted);
            margin-bottom: 6px;
        }

        .progress-track {
            height: 5px;
            background-color: #EAE5D9;
            border-radius: 3px;
            overflow: hidden;
            margin-bottom: 16px;
        }

        .progress-bar-fill {
            height: 100%;
            background-color: var(--color-primary);
            width: 66%;
        }

        .btn-save-changes {
            width: 100%;
            padding: 13px;
            background-color: var(--color-save-btn);
            color: #FFFFFF;
            border: none;
            border-radius: 6px;
            font-size: 12.5px;
            font-weight: 700;
            letter-spacing: 1px;
            text-transform: uppercase;
            cursor: pointer;
            transition: background 0.2s;
        }

        .btn-save-changes:not(:disabled):hover {
            background-color: #424939;
        }

        .btn-save-changes:disabled {
            background-color: #AAADA3;
            color: #FFFFFF;
            opacity: 1;
            cursor: not-allowed;
        }

        .btn-discard {
            width: 100%;
            padding: 12px;
            background-color: #FFFFFF;
            color: var(--color-text-dark);
            border: 1px solid #D5CEBF;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 600;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            cursor: pointer;
            text-align: center;
            text-decoration: none;
            display: block;
        }

        .sidebar-helper-text {
            font-size: 11.5px;
            color: var(--color-text-muted);
            line-height: 1.45;
        }


        .selections-title {
            font-family: 'Raleway', sans-serif;
            font-size: 18px;
            font-weight: 600;
            color: var(--color-text-dark);
        }

        .selections-subhead {
            font-size: 10px;
            font-weight: 700;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            color: var(--color-text-muted);
            margin: 8px 0 6px;
        }

        .pills-container {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }

        .choice-pill {
            display: inline-flex;
            align-items: center;
            padding: 5px 12px;
            background-color: #FAF8F2;
            border: 1px solid #DED8CC;
            border-radius: 14px;
            font-size: 12px;
            color: #474D3F;
        }


        .info-card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-light);
            border-radius: 8px;
            padding: 20px;
            display: flex;
            gap: 12px;
        }

        .info-card-text {
            font-size: 11.5px;
            color: var(--color-text-muted);
            line-height: 1.45;
        }

        .btn-danger-red {
            width: 100%;
            padding: 13px 18px;
            background-color: var(--color-danger-btn);
            color: #FFFFFF;
            border: none;
            border-radius: 6px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            cursor: pointer;
            transition: background 0.2s;
        }

        .btn-danger-red:hover {
            background-color: #A82020;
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
            backdrop-filter: blur(4px);
        }

        .modal-dialog {
            background: #FFFFFF;
            border-radius: 16px;
            width: 100%;
            max-width: 860px;
            max-height: 90vh;
            display: flex;
            flex-direction: column;
            box-shadow: 0 16px 36px rgba(0,0,0,0.22);
            overflow: hidden;
            animation: modalFadeIn 0.2s ease-out;
        }

        @keyframes modalFadeIn {
            from { opacity: 0; transform: scale(0.97); }
            to { opacity: 1; transform: scale(1); }
        }

        .modal-header {
            padding: 24px 32px 18px;
            position: relative;
            border-bottom: 1px solid #F0EAE1;
        }

        .modal-header-title {
            font-family: 'Raleway', sans-serif;
            font-weight: 600;
            font-size: 24px;
            color: var(--color-text-dark);
            margin-bottom: 4px;
        }

        .modal-header-sub {
            font-size: 13px;
            color: var(--color-text-muted);
        }

        .modal-close-btn {
            position: absolute;
            top: 24px;
            right: 28px;
            width: 32px;
            height: 32px;
            border-radius: 50%;
            border: 1px solid #E5E0D5;
            background: #FFFFFF;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #666;
            font-size: 18px;
        }


        .modal-selected-bar {
            background-color: #F5F2EB;
            padding: 12px 32px;
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 10px;
            border-bottom: 1px solid #ECE7DC;
        }

        .modal-selected-label {
            font-size: 10.5px;
            font-weight: 700;
            letter-spacing: 0.8px;
            color: #555E4E;
            text-transform: uppercase;
        }

        .selected-tag-item {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 5px 12px;
            background-color: #596152;
            color: #FFFFFF;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 500;
        }

        .selected-tag-item .remove-tag {
            cursor: pointer;
            font-size: 14px;
            opacity: 0.8;
        }
        .selected-tag-item .remove-tag:hover { opacity: 1; }

        .selected-tag-item.sev-fatal { background-color: #B91C1C; }
        .selected-tag-item.sev-severe { background-color: #BA6B35; }
        .selected-tag-item.sev-moderate { background-color: #525B4C; }
        .selected-tag-item.sev-mild { background-color: #7A8274; }

        .modal-body-scrollable {
            padding: 24px 32px;
            overflow-y: auto;
            flex: 1;
        }


        .dietary-items-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px 32px;
        }

        .dietary-row {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 8px 10px;
            border-radius: 6px;
            cursor: pointer;
            transition: background 0.15s;
        }

        .dietary-row:hover {
            background-color: #F8F6F0;
        }

        .dietary-row input[type="checkbox"] {
            width: 17px;
            height: 17px;
            accent-color: #353E35;
            cursor: pointer;
        }

        .dietary-label {
            font-size: 13.5px;
            color: var(--color-text-dark);
            cursor: pointer;
        }


        .allergy-header-row {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 32px;
            background-color: #ECE7DD;
            padding: 8px 16px;
            font-size: 10px;
            font-weight: 700;
            letter-spacing: 0.8px;
            text-transform: uppercase;
            color: #525B4B;
            border-radius: 4px;
            margin-bottom: 12px;
        }

        .allergy-sub-cols {
            display: flex;
            justify-content: space-between;
        }

        .allergies-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 10px 32px;
        }

        .allergy-row-item {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 8px 12px;
            border-radius: 6px;
            border: 1px solid transparent;
            transition: all 0.15s;
        }

        .allergy-row-item.checked {
            background-color: #FAF7F0;
            border-color: #E2DBD0;
        }

        .allergy-row-item.checked.fatal-bg {
            background-color: #FDF2F2;
            border-color: #FCA5A5;
        }

        .allergy-row-item.checked.severe-bg {
            background-color: #FFF7ED;
            border-color: #FDBA74;
        }

        .allergy-left {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .allergy-left input[type="checkbox"] {
            width: 16px;
            height: 16px;
            accent-color: #353E35;
            cursor: pointer;
        }

        .allergy-name {
            font-size: 13.5px;
            color: var(--color-text-dark);
        }


        .severity-pills-group {
            display: flex;
            gap: 3px;
        }

        .sev-btn {
            padding: 3px 8px;
            border: 1px solid #D5CEBF;
            background-color: #FFFFFF;
            font-size: 10.5px;
            font-weight: 600;
            color: #666;
            border-radius: 4px;
            cursor: pointer;
            transition: all 0.15s;
        }

        .sev-btn:hover {
            border-color: #999;
        }

        .sev-btn.active.fatal {
            background-color: var(--color-badge-fatal);
            border-color: var(--color-badge-fatal);
            color: #FFFFFF;
        }
        .sev-btn.active.sev {
            background-color: var(--color-badge-sev);
            border-color: var(--color-badge-sev);
            color: #FFFFFF;
        }
        .sev-btn.active.mod {
            background-color: var(--color-badge-mod);
            border-color: var(--color-badge-mod);
            color: #FFFFFF;
        }
        .sev-btn.active.mild {
            background-color: #8C9286;
            border-color: #8C9286;
            color: #FFFFFF;
        }


        .fatal-warning-banner {
            margin-top: 20px;
            padding: 12px 18px;
            border: 1px solid #FCA5A5;
            background-color: #FEF2F2;
            border-radius: 8px;
            font-size: 12.5px;
            color: #DC2626;
            display: flex;
            align-items: center;
            gap: 10px;
        }


        .modal-footer {
            background-color: #F8F6F0;
            padding: 18px 32px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-top: 1px solid #ECE7DC;
        }

        .modal-footer-count {
            font-size: 13px;
            color: var(--color-text-muted);
        }

        .modal-footer-actions {
            display: flex;
            gap: 12px;
        }

        .btn-modal-cancel {
            padding: 9px 20px;
            border: 1px solid #D5CEBF;
            background-color: #FFFFFF;
            color: var(--color-text-dark);
            border-radius: 6px;
            font-size: 13px;
            font-weight: 500;
            cursor: pointer;
        }

        .btn-modal-save {
            padding: 9px 24px;
            background-color: #A86D43;
            color: #FFFFFF;
            border: none;
            border-radius: 6px;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }

        .btn-modal-save:hover {
            background-color: #925D37;
        }

        .field-label,
        .item-title,
        .status-badge,
        .count-pill,
        .modal-selected-label,
        .selected-chip,
        .dietary-label,
        .allergy-name,
        .severity-btn,
        .content-grid input,
        .content-grid select,
        .content-grid textarea,
        .modal-dialog input,
        .modal-dialog select {
            font-weight: 400;
        }

        #allergiesModalOverlay .allergies-grid { grid-template-columns: minmax(0, 1fr); gap: 0; }
        #allergiesModalOverlay .allergy-header-row { grid-template-columns: minmax(0, 1fr); }
        #allergiesModalOverlay .allergy-header-row .allergy-sub-cols:last-child { display: none; }
        #allergiesModalOverlay .allergy-row-item {
            display: grid;
            grid-template-columns: minmax(0, 1fr) minmax(350px, 1.3fr);
            gap: 20px;
            min-height: 54px;
        }
        #allergiesModalOverlay .allergy-left { min-width: 0; }
        #allergiesModalOverlay .allergy-left input { flex-shrink: 0; }
        #allergiesModalOverlay .severity-pills-group {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr)) minmax(145px, 1.7fr);
            gap: 6px;
        }
        #allergiesModalOverlay .sev-btn { min-height: 34px; white-space: nowrap; font-weight: 400; }
        #allergiesModalOverlay .modal-selected-bar > div { flex-wrap: wrap; }
        @media (max-width: 700px) {
            #allergiesModalOverlay .allergy-row-item { grid-template-columns: minmax(0, 1fr); gap: 10px; }
            #allergiesModalOverlay .severity-pills-group { grid-template-columns: repeat(2, minmax(0, 1fr)); }
            #allergiesModalOverlay .allergy-sub-cols span:last-child { display: none; }
            #allergiesModalOverlay .sev-btn { white-space: normal; }
        }
    </style>
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest-navigation.css">
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<style>
    @view-transition { navigation: none; }
    html::view-transition-group(*), html::view-transition-old(*), html::view-transition-new(*) { animation: none !important; }
</style>
<%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/health-policy-dialog.css?v=20261104-1">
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
            <a href="${pageContext.request.contextPath}/language?lang=${lang == 'vi' ? 'en' : 'vi'}" class="lang-switch" style="text-decoration:none; color:inherit;">${lang == 'vi' ? 'EN' : 'VIE'}</a>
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


    <%-- Nội dung form hồ sơ và các thông báo kết quả xử lý. --%>
    <main class="page-container">

        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="page-header">
            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <span class="script-kicker">Create your health profile</span>
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h1 class="page-title">New Health Profile</h1>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${param.message eq 'deleted'}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color:#E8F5E9; color:#2E7D32; padding:12px 18px; border-radius:6px; margin-bottom:20px; font-size:13.5px; border:1px solid #C8E6C9;">
                Record removed successfully.
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>

        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty hcMessage}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color:#E8F5E9; color:#2E7D32; padding:12px 18px; border-radius:6px; margin-bottom:20px; font-size:13.5px; border:1px solid #C8E6C9;" role="status">
                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                <c:out value="${hcMessage}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty hcError}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="background-color:#FFEBEE; color:#C62828; padding:12px 18px; border-radius:6px; margin-bottom:20px; font-size:13.5px;" role="alert">
                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                <c:out value="${hcError}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>



        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty sessionScope.flashMessage}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="${sessionScope.flashKind eq 'ok' ? 'background-color:#E8F5E9; color:#2E7D32; border:1px solid #C8E6C9;' : 'background-color:#FFEBEE; color:#C62828;'} padding:12px 18px; border-radius:6px; margin-bottom:20px; font-size:13.5px;" role="alert">
                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                <c:out value="${sessionScope.flashMessage}" />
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
            <div style="background-color:#FFEBEE; color:#C62828; padding:12px 18px; border-radius:6px; margin-bottom:20px; font-size:13.5px;">
                <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                <c:out value="${error}" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>

        <%-- Form lưu hồ sơ của chủ tài khoản hoặc khách đi cùng; action phụ thuộc chế độ hiện tại. --%>
        <form id="healthProfileForm" action="${pageContext.request.contextPath}${not empty hcCompanionMode ? '/health/companions' : '/health/profile'}" method="POST">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />

            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            <button type="submit" tabindex="-1" aria-hidden="true" style="position:absolute; left:-9999px; width:1px; height:1px; overflow:hidden;">Save</button>
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            <c:if test="${not empty hcCompanionMode}">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="bookingId" value="${companion.stay.bookingId}" />
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="declarationId" value="${companion.selected.declarationId}" />
            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
            </c:if>
            <%-- Cờ này chọn luồng lưu theo lô. Máy chủ chỉ thay thế các nhóm dữ liệu có trong danh sách gửi lên. --%>
            <input type="hidden" name="isBatch" value="true" />

            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="content-grid">

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="left-col">


                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${empty companion and not empty hcPickerError}">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="hcPicker">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="identity-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group full-width">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div class="mode-desc" style="color:#9b1c1c;"><c:out value="${L['hc.picker.loadError']}" /></div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${not empty companion}">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="hcPicker">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h2 class="section-heading"><c:out value="${L['hc.picker.title']}" /></h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="section-instruction"><c:out value="${L['hc.picker.sub']}" /></span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="identity-card">
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            <c:choose>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${empty companion.stays}">
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="form-field-group full-width">
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div class="mode-desc"><c:out value="${L['hc.picker.noStay']}" /></div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                </c:when>
                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                <c:otherwise>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="form-field-group">
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="field-label" for="hcStaySelect"><c:out value="${L['hc.picker.stay']}" /></label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="hcStaySelect" class="field-select">
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            <c:forEach items="${companion.stays}" var="st">
                                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                                <option value="${st.bookingId}"${st.bookingId == companion.stay.bookingId ? ' selected' : ''}><c:out value="${st.packageName}" /> &middot; <c:out value="${st.bookingCode}" /><c:if test="${not empty st.villaNumber}"> &middot; <c:out value="${L['hc.picker.villa']}" /> <c:out value="${st.villaNumber}" /></c:if></option>
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            </c:forEach>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="form-field-group">
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label class="field-label" for="hcGuestSelect"><c:out value="${L['hc.picker.guest']}" /></label>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        <select id="hcGuestSelect" class="field-select" data-booking="${companion.stay.bookingId}">
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            <c:if test="${not hcMeInPackage and empty companion.selected}">
                                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                                <option value="" selected disabled>&mdash;</option>
                                            <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                            </c:if>
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            <c:forEach items="${companion.rooms}" var="room">
                                                <%-- Khai báo thẻ optgroup và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                <optgroup label="<c:out value='${L["hc.picker.villa"]} ${room.villaNumber}' />">
                                                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                    <c:forEach items="${room.people}" var="person">
                                                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                        <c:choose>
                                                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                            <c:when test="${person.editable}">
                                                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                                                <option value="${person.declarationId}"${companion.selected.declarationId == person.declarationId ? ' selected' : ''}><c:out value="${person.name}" /></option>
                                                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                            </c:when>
                                                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                            <c:when test="${person.self}">

                                                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                                                <option value=""${empty companion.selected ? ' selected' : ''}><c:out value="${person.name}" /></option>
                                                            <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                            </c:when>
                                                            <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                            <c:otherwise>
                                                                <%-- Một lựa chọn bên trong danh sách select. --%>
                                                                <option value="" disabled><c:out value="${person.name}" /> (<c:out value="${L['hc.picker.hasAccount']}" />)</option>
                                                            <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                            </c:otherwise>
                                                        <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                        </c:choose>
                                                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                                    </c:forEach>
                                                <%-- Đóng thẻ optgroup để kết thúc phần tử giao diện tương ứng. --%>
                                                </optgroup>
                                            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                            </c:forEach>
                                        <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                        </select>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                </c:otherwise>
                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            </c:choose>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        <c:if test="${not empty hcCompanionMode}">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="secure-banner-card" style="margin-top:14px;">
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                <div>
                                    <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <strong style="font-size:13px; color:var(--color-text-dark);"><c:out value="${companion.selected.name}" /></strong>
                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        </c:if>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="secure-banner-card">
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="color:var(--color-text-dark);">
                            <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                            <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                        <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                        </svg>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div>
                            <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <strong style="font-size:13px; color:var(--color-text-dark);">Secure Wellness Portal</strong>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="secure-text">Only your assigned Stillwater Spa therapists can view these notes. Your physical health details are protected.</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                        <%-- Thông tin nhận diện và quyền chia sẻ hồ sơ. --%>
                        <h2 class="section-heading">Profile Identity</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="section-instruction">Editable when adding a new profile</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="identity-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">GUEST NAME</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" class="field-input" value="<c:out value='${not empty hcIdName ? hcIdName : (account != null ? account.fullName : "")}'/>" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">EMAIL ADDRESS</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="email" class="field-input" value="<c:out value='${not empty hcIdEmail ? hcIdEmail : (account != null ? account.email : "")}'/>" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group full-width">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty hcCompanionMode}"><label class="field-label"><c:out value="${L['hc.id.declaredBy']}" /></label></c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise><label class="field-label">PREFERRED CONTACT</label></c:otherwise>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                </c:choose>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty hcCompanionMode}">
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="text" class="field-input" name="declarantName" maxlength="120" required value="<c:out value='${hcIdContact}'/>" />
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="text" class="field-input" value="<c:out value='${hcIdContact}'/>" placeholder="&mdash;" readonly />
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    </c:otherwise>
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                </c:choose>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">BOOKING REFERENCE</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" class="field-input" value="<c:out value='${hcIdBooking}'/>" placeholder="&mdash;" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">ARRIVAL DATE</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" class="field-input" value="<c:out value='${hcIdArrival}'/>" placeholder="&mdash;" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">Booked villa category</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" class="field-input" value="<c:out value='${hcIdVilla}'/>" placeholder="&mdash;" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">Assigned villa</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" class="field-input" value="<c:out value='${hcIdVillaNumber}'/>" placeholder="${lang eq 'vi' ? 'Chưa được gán villa' : 'Villa not assigned yet'}" readonly />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="data-section-box">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                        <%-- Khai báo tình trạng sức khỏe thể chất và ghi chú liên quan. --%>
                        <h2 class="section-heading">Physical Health Data</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill khaki"><c:out value="${not empty physicalList ? physicalList.size() : 0}" /> Existing</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>


                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Existing records</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Review and manage recorded conditions</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="existingPhysicalContainer">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty physicalList}">
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${physicalList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="existing-item-row" style="display:flex; justify-content:space-between; align-items:center;">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="item-info-col">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-title"><c:out value="${item.conditionName}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-desc" translate="no"><c:out value="${item.conditionNotes}" /></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div style="display:flex; align-items:center; gap:8px;">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span style="display:inline-flex; align-items:center; gap:6px;">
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
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${not empty hcCompanionMode}">
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/companions/delete-item" formnovalidate
                                                                    data-confirm="${fn:escapeXml(L['hc.deleteItem.confirm'])}" onclick="return confirm(this.getAttribute('data-confirm'));"
                                                                    style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        </c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise>
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/profile/delete-item" formnovalidate
                                                       onclick="return confirm(window.GH_I18N ? GH_I18N.text('Are you sure you want to delete this physical condition/injury record?') : 'Are you sure you want to delete this physical condition/injury record?');"
                                                       style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        </c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div style="padding:14px; font-size:13px; color:var(--color-text-muted); font-style:italic;">
                                            No physical health conditions or injuries recorded yet.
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


                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Add another record</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Use this for new conditions</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">CONDITION OR INJURY NAME</label>
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="text" name="physicalCondition" class="field-input" placeholder="e.g. Chronic joint stiffness, recent ankle sprain" />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">SEVERITY</label>
                                <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                <select name="physicalSeverity" class="field-select">
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Moderate">Select severity</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Mild">Mild</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Moderate">Moderate</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Severe">Severe</option>
                                <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                </select>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">NOTES</label>
                                <%-- Trường nhập văn bản nhiều dòng. --%>
                                <textarea name="physicalNotes" class="field-textarea" placeholder="e.g. Please avoid heavy oil on legs, gentle manipulation only (Share only what your therapist needs)"></textarea>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>


                            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                            <c:choose>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                <c:when test="${not empty hcCompanionMode}">
                                    <%-- Khách đi cùng: người đặt tick thay mặt khách; chỉ khi tick thì therapist mới đọc được dòng thể chất (BR-03).
                                         Ô được tick sẵn khi hồ sơ thể chất hiện có của khách đã được chia sẻ (giữ nguyên trạng thái khi nhập lại). --%>
                                    <c:forEach var="pp" items="${physicalList}">
                                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                        <c:if test="${not pp.sharedWithSpa}"><c:set var="hcHasUnshared" value="true" /></c:if>
                                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                    </c:forEach>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="consent-row">
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="checkbox" id="consentPhysical" name="consentSpa"${not empty physicalList and not hcHasUnshared ? ' checked' : ''} />
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label for="consentPhysical" class="consent-label">
                                            <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                                            <c:out value="${L.f('hc.consentSpa', companion.selected.name)}" />
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        </label>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    </div>
                                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                    <c:if test="${hcHasUnshared}">
                                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                                        <p style="margin:6px 0 0; font-size:12px; color:#A24B3C;"><c:out value="${L['hc.notSharedHint']}" /></p>
                                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                                    </c:if>
                                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                </c:when>
                                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                <c:otherwise>
                                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                    <div class="consent-row">
                                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                        <input type="checkbox" id="consentPhysical" name="consentGiven" />
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        <label for="consentPhysical" class="consent-label">
                                            Consent: Use this information to tailor my spa therapy treatments (Decree 356/2025).
                                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                        </label>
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


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="data-section-box">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                        <%-- Chọn chế độ ăn và yêu cầu dinh dưỡng. --%>
                        <h2 class="section-heading">Dietary Preferences</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill khaki"><c:out value="${not empty dietaryList ? dietaryList.size() : 0}" /> Existing</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Existing preferences</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Review and manage recorded preferences</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="existingDietContainer">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty dietaryList}">
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${dietaryList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="existing-item-row" style="display:flex; justify-content:space-between; align-items:center;">
                                                 <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                 <div class="item-info-col">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-title" data-hc-key="<c:out value='${item.conditionName}' />"><c:out value="${item.conditionName}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-desc" translate="no"><c:out value="${item.conditionNotes}" /></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div style="display:flex; align-items:center; gap:8px;">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="status-badge badge-pref">PREFERENCE</span>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${not empty hcCompanionMode}">
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/companions/delete-item" formnovalidate
                                                                    data-confirm="${fn:escapeXml(L['hc.deleteItem.confirm'])}" onclick="return confirm(this.getAttribute('data-confirm'));"
                                                                    style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        </c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise>
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/profile/delete-item" formnovalidate
                                                       onclick="return confirm(window.GH_I18N ? GH_I18N.text('Are you sure you want to delete this dietary preference?') : 'Are you sure you want to delete this dietary preference?');"
                                                       style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        </c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div class="hc-empty-note" style="padding:14px; font-size:13px; color:var(--color-text-muted); font-style:italic;">
                                            No dietary preferences recorded yet. Click the button below to select preferences.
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


                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Add another preference</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Use this for new dietary notes</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            <button type="button" class="btn-modal-trigger" onclick="openDietaryModal()">
                                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <path d="M12 5v14M5 12h14"></path>
                                <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                                </svg>
                                Select Dietary Preferences (34 Available)
                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            </button>


                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="hiddenDietInputs"></div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">NOTES</label>
                                <%-- Trường nhập văn bản nhiều dòng. --%>
                                <textarea name="dietaryNotes" class="field-textarea" placeholder="e.g. Prefer lighter sweet taste, oat milk, scrambled tofu for breakfast tropical fruit platters in the morning"></textarea>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="data-section-box">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="section-header-row">
                        <%-- Chọn dị ứng và mức độ nghiêm trọng. --%>
                        <h2 class="section-heading">Allergies</h2>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span class="count-pill khaki"><c:out value="${not empty allergyList ? allergyList.size() : 0}" /> Existing</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Existing allergies</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Review and manage recorded allergies</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="existingAllergyContainer">
                                <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                <c:choose>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    <c:when test="${not empty allergyList}">
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        <c:forEach var="item" items="${allergyList}">
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            <div class="existing-item-row" style="display:flex; justify-content:space-between; align-items:center;">
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div class="item-info-col">
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-title" data-hc-key="<c:out value='${item.conditionName}' />"><c:out value="${item.conditionName}" /></span>
                                                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                                    <span class="item-desc" translate="no"><c:out value="${item.conditionNotes}" /></span>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                <div style="display:flex; align-items:center; gap:8px;">
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Fatal'}"><span class="status-badge badge-fatal">FATAL</span></c:when>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${item.severity eq 'Severe'}"><span class="status-badge badge-severe">SEVERE</span></c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise><span class="status-badge badge-moderate">MODERATE</span></c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    <c:choose>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        <c:when test="${not empty hcCompanionMode}">
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/companions/delete-item" formnovalidate
                                                                    data-confirm="${fn:escapeXml(L['hc.deleteItem.confirm'])}" onclick="return confirm(this.getAttribute('data-confirm'));"
                                                                    style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                                        </c:when>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        <c:otherwise>
                                                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                                            <button type="submit" name="itemId" value="${item.healthProfileId}" formaction="${pageContext.request.contextPath}/health/profile/delete-item" formnovalidate
                                                       onclick="return confirm(window.GH_I18N ? GH_I18N.text('Are you sure you want to delete this food allergy?') : 'Are you sure you want to delete this food allergy?');"
                                                       style="color:#C62828; text-decoration:none; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #FFCDD2; border-radius:4px; background:#FFEBEE; cursor:pointer; font-family:inherit;">DELETE</button>
                                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                                        </c:otherwise>
                                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                                    </c:choose>
                                                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                                </div>
                                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                            </div>
                                        <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                                        </c:forEach>
                                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                    </c:when>
                                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                    <c:otherwise>
                                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                                        <div class="hc-empty-note" style="padding:14px; font-size:13px; color:var(--color-text-muted); font-style:italic;">
                                            No food allergies recorded yet. Click the button below to select allergies if applicable.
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


                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="sub-box-card">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="sub-box-header">
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-title">Add another allergy</span>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note">Use this for new allergy entries</span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            <button type="button" class="btn-modal-trigger" onclick="openAllergiesModal()">
                                <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                    <path d="M12 5v14M5 12h14"></path>
                                <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                                </svg>
                                Select Food Allergies &amp; Severity (32 Available)
                            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                            </button>


                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div id="hiddenAllergyInputs"></div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">SEVERITY</label>
                                <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                <select name="allergySeverity" class="field-select">
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Moderate">Select severity</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Mild">Mild</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Moderate">Moderate</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Severe">Severe</option>
                                    <%-- Một lựa chọn bên trong danh sách select. --%>
                                    <option value="Fatal">Fatal</option>
                                <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                                </select>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>

                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="form-field-group">
                                <%-- Nhãn mô tả trường nhập tương ứng. --%>
                                <label class="field-label">NOTES</label>
                                <%-- Trường nhập văn bản nhiều dòng. --%>
                                <textarea name="allergyNotes" class="field-textarea" placeholder="e.g. Avoid all shellfish, including prawns, lobster, crab, mussels, oysters, and scallops."></textarea>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>


                <%-- Khai báo thẻ aside và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <aside class="right-col">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="sidebar-card">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="progress-header">
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span>Profile Completion</span>
                            <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <span>2 of 3 sections</span>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="progress-track">
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div class="progress-bar-fill"></div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>


                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="consent-agreement-box" style="margin-top: 18px; margin-bottom: 16px; padding: 14px; background: #F8F7F3; border: 1px solid #DFD9CE; border-radius: 8px;">
                            <%-- Nhãn mô tả trường nhập tương ứng. --%>
                            <label style="display: flex; align-items: flex-start; gap: 10px; cursor: pointer; font-size: 12px; line-height: 1.5; color: var(--color-text-dark);">
                                <%-- Ô đồng ý chính để trống khi mở biểu mẫu. Máy chủ kiểm tra lại xác nhận trước khi lưu. --%>
                                <input type="checkbox" id="consentGiven" name="consentGiven" value="true" required style="margin-top: 2px; accent-color: var(--color-save-btn); width: 17px; height: 17px; cursor: pointer; flex-shrink: 0;" />
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span>
                                    <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                                    <a id="healthPolicyLink" href="${pageContext.request.contextPath}/assets/legal/decree-356-2025.html" aria-haspopup="dialog" aria-controls="healthPolicyDialog" style="color:var(--color-primary); font-weight:600; text-decoration:underline; text-underline-offset:3px;">Consent to Process Health Data (Decree 356/2025/ND-CP)</a><br>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    <c:choose>
                                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                                        <c:when test="${not empty hcCompanionMode}"><c:out value="${L.f('hc.confirmText', companion.selected.name)}" /></c:when>
                                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                                        <c:otherwise>I voluntarily provide and consent to The Grand Haven storing and processing the above health and food allergy information to personalize safe spa and dining experiences. Data is securely encrypted with AES-256.</c:otherwise>
                                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                                    </c:choose>
                                <%-- Đóng thẻ span để kết thúc phần tử giao diện tương ứng. --%>
                                </span>
                            <%-- Nhãn mô tả trường nhập tương ứng. --%>
                            </label>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="submit" class="btn-save-changes" disabled>SAVE CHANGES</button>
                        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                        <a href="${pageContext.request.contextPath}/health/profile" class="btn-discard">DISCARD</a>
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        <p class="sidebar-helper-text">Save updates the selected profile. Discard returns to the overview without saving changes.</p>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="sidebar-card">
                        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                        <h3 class="selections-title">Your Selections</h3>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="selections-subhead">DIETARY PREFERENCES</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="pills-container" id="sidebarDietaryChoices">

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="selections-subhead">ALLERGIES</div>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="pills-container" id="sidebarAllergies">

                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="info-card">
                        <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" style="flex-shrink:0; margin-top:2px; color:var(--color-primary);">
                            <%-- Khai báo thẻ rect và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                            <%-- Khai báo thẻ path và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                        <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                        </svg>
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        <p class="info-card-text">
                            <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                            <strong>How we use this information:</strong><br>
                            Your food allergies and dietary preferences are shared exclusively with our culinary and service teams to personalize your experience. This data is encrypted and never shared with third parties.
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        </p>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>


                    <%-- Chủ tài khoản đang trong kỳ lưu trú: nút vẫn mở hộp nhập mật khẩu, máy chủ chặn khi bấm xoá (DataDeletionServlet) --%>
                    <button type="button" class="btn-danger-red" onclick="openDeleteModal()">
                        REQUEST PHYSICAL-HEALTH DATA DELETION
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    </button>
                <%-- Đóng thẻ aside để kết thúc phần tử giao diện tương ứng. --%>
                </aside>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>


        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty companion.deletable}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="data-section-box" id="hcDeleteCompanions" style="margin-top:28px;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="section-header-row">
                        <%-- Khu vực xóa dữ liệu hồ sơ, yêu cầu xác nhận theo đúng đối tượng/kỳ lưu trú. --%>
                        <h2 class="section-heading"><c:out value="${L['hc.delHeading']}" /></h2>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="sub-box-card">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="sub-box-header">
                        <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <span class="sub-box-note"><c:out value="${L['hc.delSub']}" /></span>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    <c:forEach items="${companion.deletable}" var="del">
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        <form action="${pageContext.request.contextPath}/health/companions/delete" method="POST"
                              data-confirm="${fn:escapeXml(L.f('hc.delConfirm', del.stay.bookingCode))}"
                              style="display:flex; flex-wrap:wrap; gap:12px; align-items:center; justify-content:space-between; padding:12px 0; border-top:1px solid #EFEAE0;">
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                            <input type="hidden" name="bookingId" value="${del.stay.bookingId}" />
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div>
                                <%-- Khai báo thẻ strong và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <strong><c:out value="${del.stay.packageName}" /></strong> &middot; <c:out value="${del.stay.bookingCode}" /><br>
                                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                                <span class="sub-box-note"><c:out value="${del.stay.checkIn}" /> &rarr; <c:out value="${del.stay.checkOut}" /> &middot; <c:out value="${L.f('hc.delCount', del.rows, del.guests)}" /></span>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
                                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                                <input type="password" name="password" class="field-input" style="width:220px;" required autocomplete="current-password"
                                       placeholder="<c:out value='${L["hc.delPassword"]}' />" aria-label="<c:out value='${L["hc.delPassword"]}' />" />
                                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                                <button type="submit" class="btn-modal-save" style="background:#B91C1C; cursor:pointer;"><c:out value="${L['hc.delButton']}" /></button>
                            <%-- Khối chứa các thành phần giao diện liên quan. --%>
                            </div>
                        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                        </form>
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    </c:forEach>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>
    <%-- Bắt đầu vùng nội dung chính của trang. --%>
    </main>

    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <%@ include file="/views/fragments/site-footer.jspf" %>




    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="dietaryModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-header">
                <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                <h3 class="modal-header-title">Dietary Preferences</h3>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="modal-header-sub">Please let us know your dietary preferences. Select all that apply (Decree 356/2025: no default checked boxes).</p>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="modal-close-btn" onclick="closeDietaryModal()">&times;</button>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-selected-bar" id="dietarySelectedBar">
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="modal-selected-label">SELECTED:</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div id="dietarySelectedTagsList" style="display:flex; flex-wrap:wrap; gap:8px;"></div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-body-scrollable">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="dietary-items-grid">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Alkaline Diet (No Acidic Food)" onchange="updateDietarySelection()"> <span class="dietary-label">Alkaline Diet (No Acidic Food)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Chicken-Free (no chicken stock)" onchange="updateDietarySelection()"> <span class="dietary-label">Chicken-Free (no chicken stock)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Diabetic Diet (Low Sugar)" onchange="updateDietarySelection()"> <span class="dietary-label">Diabetic Diet (Low Sugar)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Gluten Free Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Gluten Free Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Jain Vegetarian (Indian)" onchange="updateDietarySelection()"> <span class="dietary-label">Jain Vegetarian (Indian)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Lacto-Ovo Vegetarian (Only Dairy Food & Plant Food)" onchange="updateDietarySelection()"> <span class="dietary-label">Lacto-Ovo Vegetarian (Only Dairy Food &amp; Plant Food)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Low Calorie Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Low Calorie Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Low Fat Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Low Fat Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Low Sodium Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Low Sodium Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="No Beef" onchange="updateDietarySelection()"> <span class="dietary-label">No Beef</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="No Pork/Lard" onchange="updateDietarySelection()"> <span class="dietary-label">No Pork/Lard</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Ovo-Vegetarian (Only Eggs & Plant Food)" onchange="updateDietarySelection()"> <span class="dietary-label">Ovo-Vegetarian (Only Eggs &amp; Plant Food)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Pescetarian" onchange="updateDietarySelection()"> <span class="dietary-label">Pescetarian</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Polyols (sugar-free)" onchange="updateDietarySelection()"> <span class="dietary-label">Polyols (sugar-free)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Salt-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Salt-Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Spicy-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Spicy-Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Vegan (Only Plant Food and Products)" onchange="updateDietarySelection()"> <span class="dietary-label">Vegan (Only Plant Food and Products)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Yeast-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Yeast-Free</span></label>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Atkins" onchange="updateDietarySelection()"> <span class="dietary-label">Atkins</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Dairy-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Dairy-Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Egg-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Egg-Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Halal Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Halal Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Kosher Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Kosher Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Lacto-Vegetarian (Only Dairy Food & Plant Food, but no Eggs)" onchange="updateDietarySelection()"> <span class="dietary-label">Lacto-Vegetarian (Only Dairy Food &amp; Plant Food, but no Eggs)</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Low Carbohydrate Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Low Carbohydrate Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Low Protein Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Low Protein Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Meat Free" onchange="updateDietarySelection()"> <span class="dietary-label">Meat Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="No Pigeon" onchange="updateDietarySelection()"> <span class="dietary-label">No Pigeon</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="No Uncooked Product" onchange="updateDietarySelection()"> <span class="dietary-label">No Uncooked Product</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Paleo" onchange="updateDietarySelection()"> <span class="dietary-label">Paleo</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Pollotarian Diet" onchange="updateDietarySelection()"> <span class="dietary-label">Pollotarian Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Pure Organic / All Natural" onchange="updateDietarySelection()"> <span class="dietary-label">Pure Organic / All Natural</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Soy-Free" onchange="updateDietarySelection()"> <span class="dietary-label">Soy-Free</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="The Ketogenic Diet" onchange="updateDietarySelection()"> <span class="dietary-label">The Ketogenic Diet</span></label>
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="dietary-row"><input type="checkbox" value="Very Low Calorie Diet (800 calories per day)" onchange="updateDietarySelection()"> <span class="dietary-label">Very Low Calorie Diet (800 calories per day)</span></label>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-footer">
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="modal-footer-count" id="dietaryCountText">0 preferences selected</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-footer-actions">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-modal-cancel" onclick="closeDietaryModal()">Cancel</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-modal-save" onclick="saveDietaryModal()">Save</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>




    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="allergiesModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-header">
                <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                <h3 class="modal-header-title">Food Allergies</h3>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="modal-header-sub">Please let us know if you have any food allergies. Select all that apply and assign severity.</p>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="modal-close-btn" onclick="closeAllergiesModal()">&times;</button>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-selected-bar" style="flex-direction:column; align-items:flex-start; gap:8px;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="display:flex; align-items:center; gap:10px; flex-wrap:wrap;">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="modal-selected-label">SELECTED:</span>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="allergySelectedTagsList" style="display:flex; flex-wrap:wrap; gap:8px;"></div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="display:flex; align-items:center; gap:8px; font-size:11px; margin-top:2px;">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span style="color:#666;">Severity legend:</span>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="status-badge badge-fatal">FATAL</span>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="status-badge badge-severe">SEVERE</span>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="status-badge badge-moderate">MODERATE</span>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span class="status-badge" style="background:#8C9286;">MILD</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="padding:0 32px; margin-top:14px;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="allergy-header-row">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="allergy-sub-cols"><span>ALLERGEN</span><span>ASSIGN SEVERITY</span></div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="allergy-sub-cols"><span>ALLERGEN</span><span>ASSIGN SEVERITY</span></div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-body-scrollable" style="padding-top:4px;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="allergies-grid" id="allergyItemsContainer">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="allergyCol1">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div id="allergyCol2">

                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>


                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="fatal-warning-banner">
                    <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <%-- Khai báo thẻ circle và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <circle cx="12" cy="12" r="10"></circle>
                        <%-- Khai báo thẻ line và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <line x1="12" y1="8" x2="12" y2="12"></line>
                        <%-- Khai báo thẻ line và các thuộc tính/nội dung của phần tử giao diện này. --%>
                        <line x1="12" y1="16" x2="12.01" y2="16"></line>
                    <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
                    </svg>
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Fatal allergies are flagged to all culinary and service teams. Please verify accuracy before saving.</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>


            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-footer">
                <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <span class="modal-footer-count" id="allergiesCountText">0 allergies selected</span>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="modal-footer-actions">
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-modal-cancel" onclick="closeAllergiesModal()">Cancel</button>
                    <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                    <button type="button" class="btn-modal-save" onclick="saveAllergiesModal()">Save</button>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="modal-overlay" id="deleteModalOverlay">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="modal-dialog" style="max-width:480px;">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="modal-header">
                <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                <h3 class="modal-header-title" style="color:#B91C1C;">Delete Health &amp; Allergy Data</h3>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="button" class="modal-close-btn" onclick="closeDeleteModal()">&times;</button>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div style="padding:24px 32px;">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p style="font-size:13.5px; color:var(--color-text-muted); line-height:1.5; margin-bottom:18px;">
                    This action will permanently delete all your health data, allergies, and dietary preferences pursuant to Decree 356/2025/ND-CP. This action cannot be undone.
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                </p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p style="font-size:13.5px; color:#B91C1C; font-weight:600; line-height:1.5; margin:-8px 0 18px;">
                    <%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <c:set var="hcDelName" value="${not empty hcIdName ? hcIdName : (account != null ? account.fullName : '')}" />
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    <c:choose>
                        <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                        <c:when test="${L != null}"><c:out value="${L.f('hc.del.about', hcDelName)}" /></c:when>
                        <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                        <c:otherwise>About to delete <c:out value="${hcDelName}" />&#39;s health data</c:otherwise>
                    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                    </c:choose>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                </p>
                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                <form action="${pageContext.request.contextPath}${not empty hcCompanionMode ? '/health/companions/delete-guest' : '/health/delete'}" method="POST">
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${empty hcCompanionMode}">
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="hidden" name="returnTo" value="edit" />
                        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                        <c:if test="${not empty companion.stay}"><input type="hidden" name="bookingId" value="<c:out value='${companion.stay.bookingId}'/>" /></c:if>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    <c:if test="${not empty hcCompanionMode}">
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="hidden" name="bookingId" value="<c:out value='${companion.stay.bookingId}'/>" />
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="hidden" name="declarationId" value="<c:out value='${companion.selected.declarationId}'/>" />
                    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                    </c:if>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="form-field-group" style="margin-bottom:20px;">
                        <%-- Nhãn mô tả trường nhập tương ứng. --%>
                        <label class="field-label" for="confirmPasswordInput">CONFIRM ACCOUNT PASSWORD</label>
                        <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                        <input type="password" id="confirmPasswordInput" name="password" class="field-input" placeholder="Enter your password" required />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div style="display:flex; justify-content:flex-end; gap:12px;">
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="button" class="btn-modal-cancel" onclick="closeDeleteModal()">Cancel</button>
                        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                        <button type="submit" class="btn-modal-save" style="background:#B91C1C;">Delete Permanently</button>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                </form>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>

    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script>
        // ==========================================

        // ==========================================
        function openDietaryModal() {
            document.getElementById('dietaryModalOverlay').style.display = 'flex';
            updateDietarySelection();
        }

        function closeDietaryModal() {
            document.getElementById('dietaryModalOverlay').style.display = 'none';
        }

        function updateDietarySelection() {
            const checkboxes = document.querySelectorAll('#dietaryModalOverlay input[type="checkbox"]:checked');
            const tagsList = document.getElementById('dietarySelectedTagsList');
            tagsList.innerHTML = '';

            checkboxes.forEach(cb => {
                const tag = document.createElement('span');
                tag.className = 'selected-tag-item';
                tag.innerHTML = cb.value + ' <span class="remove-tag" onclick="uncheckDietary(\'' + cb.value.replace(/'/g, "\\'") + '\')">&times;</span>';
                tagsList.appendChild(tag);
            });

            document.getElementById('dietaryCountText').innerText = checkboxes.length + ' preferences selected';
        }

        function uncheckDietary(val) {
            document.querySelectorAll('#dietaryModalOverlay input[type="checkbox"]').forEach(cb => {
                if (cb.value === val) {
                    cb.checked = false;
                }
            });
            updateDietarySelection();
        }

        // Choices made in a modal show up at once in the matching "Existing" card, marked NOT SAVED until the form is
        // submitted with the consent box ticked. Items that are already recorded are not repeated.
        function hcRenderPending(containerId, items, onRemove) {
            const box = document.getElementById(containerId);
            if (!box) { return; }
            box.querySelectorAll('.hc-pending-row').forEach(function (n) { n.remove(); });
            // So khớp theo tên gốc (data-hc-key, luôn là chuỗi lưu trong CSDL) chứ không theo chữ đang hiển thị: khi trang
            // đang ở tiếng Việt, chữ hiển thị đã được dịch nên không còn khớp với giá trị gốc của ô chọn.
            const saved = Array.prototype.map.call(box.querySelectorAll('.existing-item-row:not(.hc-pending-row) .item-title'),
                function (e) { return (e.getAttribute('data-hc-key') || e.textContent).trim().toLowerCase(); });
            const fresh = items.filter(function (it) { return saved.indexOf(it.name.toLowerCase()) < 0; });
            const note = box.querySelector('.hc-empty-note');
            if (note) { note.style.display = fresh.length ? 'none' : ''; }
            fresh.forEach(function (it) {
                const row = document.createElement('div');
                row.className = 'existing-item-row hc-pending-row';
                row.style.cssText = 'display:flex; justify-content:space-between; align-items:center;';
                const info = document.createElement('div');
                info.className = 'item-info-col';
                const title = document.createElement('span');
                title.className = 'item-title';
                title.setAttribute('data-hc-key', it.name);
                title.textContent = it.name;
                const desc = document.createElement('span');
                desc.className = 'item-desc';
                desc.textContent = 'Not saved yet \u2014 tick the consent box and press Save Changes to keep it.';
                info.appendChild(title);
                info.appendChild(desc);
                const side = document.createElement('div');
                side.style.cssText = 'display:flex; align-items:center; gap:8px;';
                const badge = document.createElement('span');
                badge.className = 'status-badge ' + (it.badge || 'badge-pref');
                // Mỗi phần là một thẻ riêng để bộ dịch của trang dịch được từng phần ("NOT SAVED", mức độ)
                const badgeText = document.createElement('span');
                badgeText.textContent = 'NOT SAVED';
                badge.appendChild(badgeText);
                if (it.label) {
                    const sep = document.createElement('span');
                    sep.textContent = ' \u00b7 ';
                    const lab = document.createElement('span');
                    lab.textContent = it.label;
                    badge.appendChild(sep);
                    badge.appendChild(lab);
                }
                const remove = document.createElement('button');
                remove.type = 'button';
                remove.textContent = 'REMOVE';
                remove.style.cssText = 'color:#6b6a63; font-size:11px; font-weight:700; padding:4px 8px; border:1px solid #d9d4c7; border-radius:4px; background:#f4f1ea; cursor:pointer; font-family:inherit;';
                remove.addEventListener('click', function () { onRemove(it.name); });
                side.appendChild(badge);
                side.appendChild(remove);
                row.appendChild(info);
                row.appendChild(side);
                box.appendChild(row);
            });
        }

        function saveDietaryModal() {
            applyDietarySelection();
            closeDietaryModal();
        }

        function applyDietarySelection() {
            const checkboxes = document.querySelectorAll('#dietaryModalOverlay input[type="checkbox"]:checked');
            const hiddenContainer = document.getElementById('hiddenDietInputs');
            const sidebarPills = document.getElementById('sidebarDietaryChoices');
            hiddenContainer.innerHTML = '';
            sidebarPills.innerHTML = '';

            checkboxes.forEach(cb => {
                const hidden = document.createElement('input');
                hidden.type = 'hidden';
                hidden.name = 'selectedDiets';
                hidden.value = cb.value;
                hiddenContainer.appendChild(hidden);

                const pill = document.createElement('span');
                pill.className = 'choice-pill';
                pill.innerText = cb.value;
                sidebarPills.appendChild(pill);
            });

            hcRenderPending('existingDietContainer',
                Array.prototype.map.call(checkboxes, function (cb) { return { name: cb.value }; }),
                function (name) { uncheckDietary(name); applyDietarySelection(); });
        }

        // ==========================================
        // Food Allergies Modal Logic (Screenshot 4)
        // ==========================================
        const ALLERGEN_LIST_COL1 = [
            "Alcohol", "Asparagus", "Berries", "Cheese", "Eggs", "Gluten", 
            "Lupin", "Molluscs (Mussel, Oyster)", "Mustard", "Peanuts", "Seafood", 
            "Sesame", "Soy Products", "Strawberry", "Tomato", "Wheat"
        ];

        const ALLERGEN_LIST_COL2 = [
            "All Dairy Products", "Beans", "Celery", "Crustaceans", "Fish", 
            "Garlic", "Milk (Lactose Intolerant)", "MSG", "Onion", "Poultry", 
            "Seeds", "Shellfish", "Starch (Rice)", "Sulphur Dioxide and Sulphites", 
            "Tree Nuts (Walnuts, Pecans, Almonds)", "Yeast"
        ];

        // Decree 356/2025: Unchecked by default - no hardcoded pre-selected allergies
        const ALLERGY_STATE = {};

        // Load existing recorded dietary preferences from database
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty dietaryList}">
            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
            <c:forEach var="item" items="${dietaryList}">
                (function() {
                    const dietName = "<c:out value='${item.conditionName}' />".toLowerCase();
                    const boxes = Array.prototype.slice.call(document.querySelectorAll('#dietaryModalOverlay input[type="checkbox"]'));
                    // Khớp đúng tên trước; chỉ khi không có ô nào trùng hẳn mới khớp gần đúng. Nếu khớp gần đúng ngay từ đầu thì
                    // "Low Calorie Diet" kéo theo cả "Very Low Calorie Diet" và lưu thêm một mục chưa từng được chọn.
                    let hits = boxes.filter(cb => cb.value.toLowerCase() === dietName);
                    if (!hits.length) {
                        hits = boxes.filter(cb => cb.value.toLowerCase().includes(dietName) || dietName.includes(cb.value.toLowerCase()));
                    }
                    hits.forEach(cb => { cb.checked = true; });
                })();
            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
            </c:forEach>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>

        // Load existing recorded allergies from database
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty allergyList}">
            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
            <c:forEach var="item" items="${allergyList}">
                ALLERGY_STATE["<c:out value='${item.conditionName}' />"] = {
                    checked: true,
                    sev: "<c:out value='${not empty item.severity ? item.severity : \"Moderate\"}' />"
                };
            <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
            </c:forEach>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>

        function buildAllergyList(colId, list) {
            const container = document.getElementById(colId);
            container.innerHTML = '';

            list.forEach(item => {
                const state = ALLERGY_STATE[item] || { checked: false, sev: "Moderate" };
                const row = document.createElement('div');
                let rowClass = 'allergy-row-item';
                if (state.checked) {
                    rowClass += ' checked';
                    if (state.sev === 'Fatal') rowClass += ' fatal-bg';
                    if (state.sev === 'Severe') rowClass += ' severe-bg';
                }
                row.className = rowClass;
                row.id = 'allergyRow_' + item.replace(/[^a-zA-Z0-9]/g, '_');

                row.innerHTML = 
                    '<div class="allergy-left">' +
                        '<input type="checkbox" id="chk_' + row.id + '" ' + (state.checked ? 'checked' : '') + ' onchange="toggleAllergyRow(\'' + item.replace(/'/g, "\\'") + '\', this.checked)">' +
                        '<label for="chk_' + row.id + '" class="allergy-name">' + item + '</label>' +
                    '</div>' +
                    '<div class="severity-pills-group">' +
                        '<button type="button" class="sev-btn ' + (state.sev === 'Mild' ? 'active mild' : '') + '" onclick="setAllergySev(\'' + item.replace(/'/g, "\\'") + '\', \'Mild\')">Mild</button>' +
                        '<button type="button" class="sev-btn ' + (state.sev === 'Moderate' ? 'active mod' : '') + '" onclick="setAllergySev(\'' + item.replace(/'/g, "\\'") + '\', \'Moderate\')">Mod</button>' +
                        '<button type="button" class="sev-btn ' + (state.sev === 'Severe' ? 'active sev' : '') + '" onclick="setAllergySev(\'' + item.replace(/'/g, "\\'") + '\', \'Severe\')">Sev</button>' +
                        '<button type="button" class="sev-btn ' + (state.sev === 'Fatal' ? 'active fatal' : '') + '" onclick="setAllergySev(\'' + item.replace(/'/g, "\\'") + '\', \'Fatal\')">Fatal</button>' +
                    '</div>';
                container.appendChild(row);
            });
        }

        function toggleAllergyRow(name, isChecked) {
            if (!ALLERGY_STATE[name]) {
                ALLERGY_STATE[name] = { checked: isChecked, sev: "Moderate" };
            } else {
                ALLERGY_STATE[name].checked = isChecked;
            }
            refreshAllergiesUI();
        }

        function setAllergySev(name, sev) {
            if (!ALLERGY_STATE[name]) {
                ALLERGY_STATE[name] = { checked: true, sev: sev };
            } else {
                ALLERGY_STATE[name].checked = true;
                ALLERGY_STATE[name].sev = sev;
            }
            refreshAllergiesUI();
        }

        function refreshAllergiesUI() {
            buildAllergyList('allergyCol1', ALLERGEN_LIST_COL1);
            buildAllergyList('allergyCol2', ALLERGEN_LIST_COL2);

            const tagsContainer = document.getElementById('allergySelectedTagsList');
            tagsContainer.innerHTML = '';

            let fatalCount = 0, severeCount = 0, modCount = 0, mildCount = 0, total = 0;

            for (const [name, data] of Object.entries(ALLERGY_STATE)) {
                if (data.checked) {
                    total++;
                    if (data.sev === 'Fatal') fatalCount++;
                    if (data.sev === 'Severe') severeCount++;
                    if (data.sev === 'Moderate') modCount++;
                    if (data.sev === 'Mild') mildCount++;

                    let sevClass = 'sev-moderate';
                    if (data.sev === 'Fatal') sevClass = 'sev-fatal';
                    if (data.sev === 'Severe') sevClass = 'sev-severe';
                    if (data.sev === 'Mild') sevClass = 'sev-mild';

                    const tag = document.createElement('span');
                    tag.className = 'selected-tag-item ' + sevClass;
                    tag.innerHTML = name + ' [' + data.sev.toUpperCase() + '] <span class="remove-tag" onclick="removeAllergyTag(\'' + name.replace(/'/g, "\\'") + '\')">&times;</span>';
                    tagsContainer.appendChild(tag);
                }
            }

            document.getElementById('allergiesCountText').innerText = 
                total + ' allergies selected · ' + fatalCount + ' Fatal, ' + severeCount + ' Severe, ' + modCount + ' Moderate';
        }

        function removeAllergyTag(name) {
            if (ALLERGY_STATE[name]) {
                ALLERGY_STATE[name].checked = false;
            }
            refreshAllergiesUI();
        }

        function openAllergiesModal() {
            document.getElementById('allergiesModalOverlay').style.display = 'flex';
            refreshAllergiesUI();
        }

        function closeAllergiesModal() {
            document.getElementById('allergiesModalOverlay').style.display = 'none';
        }

        function saveAllergiesModal() {
            applyAllergiesSelection();
            closeAllergiesModal();
        }

        function applyAllergiesSelection() {
            const pending = [];
            const hiddenContainer = document.getElementById('hiddenAllergyInputs');
            const sidebarPills = document.getElementById('sidebarAllergies');
            hiddenContainer.innerHTML = '';
            sidebarPills.innerHTML = '';

            for (const [name, data] of Object.entries(ALLERGY_STATE)) {
                if (data.checked) {
                    const hidden = document.createElement('input');
                    hidden.type = 'hidden';
                    hidden.name = 'selectedAllergies';
                    hidden.value = name + ':' + data.sev;
                    hiddenContainer.appendChild(hidden);

                    const pill = document.createElement('span');
                    pill.className = 'choice-pill';
                    pill.innerText = name + ' (' + data.sev + ')';
                    sidebarPills.appendChild(pill);
                    pending.push({
                        name: name,
                        label: data.sev.toUpperCase(),
                        badge: data.sev === 'Fatal' ? 'badge-fatal' : (data.sev === 'Severe' ? 'badge-severe' : 'badge-moderate')
                    });
                }
            }

            hcRenderPending('existingAllergyContainer', pending,
                function (name) { removeAllergyTag(name); applyAllergiesSelection(); });
        }

        // ==========================================

        // ==========================================
        function openDeleteModal() {
            document.getElementById('deleteModalOverlay').style.display = 'flex';
        }
        function closeDeleteModal() {
            document.getElementById('deleteModalOverlay').style.display = 'none';
        }


        window.addEventListener('DOMContentLoaded', () => {
            updateDietarySelection();
            refreshAllergiesUI();
            saveDietaryModal();
            saveAllergiesModal();


            const profileTrigger = document.querySelector('.user-profile');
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
    <script>
        // ==========================================

        // ==========================================
        (function () {
            var CTX = '${pageContext.request.contextPath}';
            function open(bookingId, declarationId) {
                var url = CTX + '/health/profile/edit';
                if (bookingId) {
                    url += '?bookingId=' + encodeURIComponent(bookingId);
                    if (declarationId) { url += '&declarationId=' + encodeURIComponent(declarationId); }
                }
                window.location.href = url;
            }
            var stay = document.getElementById('hcStaySelect');
            var guest = document.getElementById('hcGuestSelect');
            if (stay) { stay.addEventListener('change', function () { open(stay.value, ''); }); }
            if (guest) { guest.addEventListener('change', function () { open(guest.getAttribute('data-booking'), guest.value); }); }

            document.querySelectorAll('form[data-confirm]').forEach(function (form) {
                form.addEventListener('submit', function (e) {
                    if (!window.confirm(form.getAttribute('data-confirm'))) { e.preventDefault(); }
                });
            });

        })();
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    </script>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/i18n-health.js?v=20261103-health-booking-1"></script>
    <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
    <script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261103-empty-stay-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>

<%-- Khai báo thẻ dialog và các thuộc tính/nội dung của phần tử giao diện này. --%>
<dialog id="healthPolicyDialog" class="health-policy-dialog" aria-labelledby="healthPolicyTitle">
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    <header class="health-policy-header">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div><p>THE GRAND HAVEN</p><h2 id="healthPolicyTitle">The Grand Haven — Bảo vệ dữ liệu sức khỏe</h2></div>
        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
        <button type="button" class="health-policy-x" data-policy-close aria-label="Đóng chính sách">×</button>
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    </header>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="health-policy-content" tabindex="0" aria-label="Nội dung chính sách"
         data-policy-src="${pageContext.request.contextPath}/assets/legal/decree-356-2025.html">
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p>Đang tải nội dung nghị định…</p>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>
    <%-- Bắt đầu vùng chân trang. --%>
    <footer class="health-policy-footer"><button type="button" data-policy-close>Đóng</button></footer>
<%-- Đóng thẻ dialog để kết thúc phần tử giao diện tương ứng. --%>
</dialog>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/health-policy-dialog.js?v=20261111-lazy-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/health-consent.js?v=20261111-2"></script>

<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
