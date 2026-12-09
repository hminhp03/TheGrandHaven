<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Villa Status Board & Manage Villa Categories – Reception | The Grand Haven">
  <title>Villa Status Board – The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@400;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <style>
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; padding: 0; background: #F5F4EF; font-family: 'Inter', sans-serif; color: #27291F; overflow-x: hidden; }
    p { margin: 0; } a { color: inherit; text-decoration: none; }
    button, input, select { font-family: 'Inter', sans-serif; }

    /* LAYOUT */
    .vs-root { display: flex; min-height: 100vh; }

    /* SIDEBAR */
    .vs-sidebar {
      width: 220px; background: #353E35; color: #F8F6EF;
      display: flex; flex-direction: column; flex-shrink: 0;
      position: fixed; top: 0; left: 0; bottom: 0; z-index: 10;
    }
    .vs-sidebar-brand { padding: 24px 20px 18px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .vs-brand-name { font-family: 'Dancing Script', cursive; font-size: 20px; color: #F8F6EF; margin-bottom: 2px; }
    .vs-brand-sub { font-size: 9px; font-weight: 700; letter-spacing: 2px; text-transform: uppercase; color: rgba(248,246,239,0.55); }
    .vs-sidebar-ws { padding: 14px 20px 12px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .vs-ws-label { font-size: 10px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: rgba(248,246,239,0.5); margin-bottom: 6px; }
    .vs-shift-badge { display: inline-flex; padding: 3px 10px; border-radius: 20px; background: rgba(53,100,78,0.4); font-size: 11px; color: #A8DFC0; font-weight: 600; }
    .vs-nav { padding: 14px 12px; flex: 1; }
    .vs-nav-item {
      display: flex; align-items: center; gap: 8px; padding: 9px 12px;
      border-radius: 4px; cursor: pointer; font-size: 13px; color: rgba(248,246,239,0.75);
      transition: all 0.15s; margin-bottom: 2px; text-decoration: none;
    }
    .vs-nav-item:hover { background: rgba(255,255,255,0.08); color: #F8F6EF; }
    .vs-nav-item.active { background: rgba(255,255,255,0.14); color: #F8F6EF; font-weight: 600; }
    .vs-sidebar-footer { padding: 14px 20px; border-top: 1px solid rgba(255,255,255,0.1); }
    .vs-footer-property { font-size: 13px; font-weight: 600; color: #F8F6EF; margin-bottom: 2px; }
    .vs-footer-date { font-size: 11px; color: rgba(248,246,239,0.5); }
    .vs-footer-label { font-size: 10px; letter-spacing: 1px; text-transform: uppercase; color: rgba(248,246,239,0.4); margin-bottom: 4px; }
    .vs-sidebar-user { padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.08); }
    .vs-user-name { font-size: 13px; font-weight: 600; color: #F8F6EF; }
    .vs-user-role { font-size: 11px; color: rgba(248,246,239,0.5); }

    /* MAIN */
    .vs-main { margin-left: 220px; flex: 1; display: flex; flex-direction: column; min-width: 0; }
    .vs-topbar {
      height: 52px; background: #FFF; border-bottom: 1px solid #E8E6DE;
      display: flex; align-items: center; justify-content: space-between;
      padding: 0 28px; position: sticky; top: 0; z-index: 5;
    }
    .vs-breadcrumb { font-size: 13px; color: #74756D; }
    .vs-topbar-right { display: flex; align-items: center; gap: 18px; }
    .vs-date-badge { font-size: 12px; font-weight: 700; color: #356E4A; background: #E6F2EC; border-radius: 20px; padding: 4px 12px; }
    .vs-notif { font-size: 13px; color: #27291F; cursor: pointer; }
    .vs-avatar { width: 30px; height: 30px; border-radius: 50%; background: #4A4739; color: #FFF; font-size: 11px; font-weight: 700; display: flex; align-items: center; justify-content: center; }

    /* CONTENT */
    .vs-content { padding: 28px 28px 60px; flex: 1; }
    .vs-page-eyebrow { font-size: 11px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: #74756D; margin-bottom: 6px; }
    .vs-page-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; flex-wrap: wrap; gap: 12px; }
    .vs-page-title { font-family: 'Raleway', sans-serif; font-size: 28px; font-weight: 700; color: #27291F; margin: 0; }
    .vs-category-btn {
      background: #FFFFFF; border: 1px solid #D1CBBC; color: #4A4739; padding: 7px 16px;
      font-size: 12px; font-weight: 600; border-radius: 3px; cursor: pointer; transition: all 0.15s;
      display: inline-flex; align-items: center; gap: 6px;
    }
    .vs-category-btn:hover { background: #EFECE5; border-color: #716C50; }
    .vs-page-sub { font-size: 13px; color: #74756D; margin-bottom: 24px; max-width: 720px; line-height: 1.55; }

    /* METRICS */
    .vs-metrics { display: grid; grid-template-columns: repeat(4,1fr); gap: 14px; margin-bottom: 24px; }
    .vs-metric { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; padding: 16px 20px; }
    .vs-metric-value { font-family: 'Raleway', sans-serif; font-size: 20px; font-weight: 700; color: #4C4A38; margin-bottom: 4px; }
    .vs-metric-label { font-size: 12px; font-weight: 600; color: #35644E; }

    /* CATEGORIES BAR */
    .vs-cat-bar {
      display: flex; align-items: center; gap: 8px; margin-bottom: 16px;
      overflow-x: auto; padding-bottom: 4px;
    }
    .vs-cat-pill {
      background: #FFFFFF; border: 1px solid #DDD9CE; border-radius: 20px;
      padding: 6px 14px; font-size: 12px; font-weight: 600; color: #4A4739;
      cursor: pointer; transition: all 0.15s; white-space: nowrap;
    }
    .vs-cat-pill:hover { background: #EFECE5; }
    .vs-cat-pill.active { background: #27291F; color: #FFF; border-color: #27291F; }

    /* WORKSPACE */
    .vs-workspace { display: grid; grid-template-columns: 1fr 340px; gap: 20px; align-items: start; }
    .vs-panel { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; overflow: hidden; }
    .vs-panel-header {
      padding: 16px 20px; border-bottom: 1px solid #F0EDE6;
      display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 10px;
    }
    .vs-panel-title { font-size: 15px; font-weight: 700; color: #27291F; }
    .vs-panel-sub { font-size: 12px; color: #8C897F; margin-top: 3px; }
    .vs-panel-actions { display: flex; gap: 10px; }
    .vs-btn-outline {
      background: transparent; border: 1px solid #D1CBBC; padding: 7px 16px;
      font-size: 12px; font-weight: 600; border-radius: 3px; cursor: pointer; color: #4A4739; transition: all 0.15s;
    }
    .vs-btn-outline:hover { background: #F3F0E8; }
    .vs-btn-primary {
      background: #27291F; color: #FFF; border: none; padding: 7px 16px;
      font-size: 12px; font-weight: 700; border-radius: 3px; cursor: pointer; transition: background 0.15s;
    }
    .vs-btn-primary:hover { background: #4A4739; }

    .vs-search-bar {
      padding: 12px 20px; border-bottom: 1px solid #F0EDE6;
      display: flex; align-items: center; gap: 12px;
    }
    .vs-search-input {
      flex: 1; border: 1px solid #DDD9CE; border-radius: 3px;
      padding: 8px 12px; font-size: 13px; color: #27291F; outline: none; background: #FDFCF9;
    }
    .vs-search-input:focus { border-color: #716C50; }
    .vs-filter-select {
      border: 1px solid #DDD9CE; border-radius: 3px;
      padding: 8px 12px; font-size: 12px; color: #4A4739; background: #FDFCF9; outline: none; cursor: pointer;
    }

    /* TABLE */
    .vs-table { width: 100%; border-collapse: collapse; }
    .vs-thead th {
      padding: 10px 16px; text-align: left; font-size: 10px; font-weight: 700;
      letter-spacing: 1px; text-transform: uppercase; color: #8C897F;
      background: #FDFCF9; border-bottom: 1px solid #F0EDE6; white-space: nowrap;
    }
    .vs-tbody tr { border-bottom: 1px solid #F5F4EF; transition: background 0.12s; cursor: pointer; }
    .vs-tbody tr:last-child { border-bottom: none; }
    .vs-tbody tr:hover { background: #FDFCF9; }
    .vs-tbody tr.selected { background: #F3F0E8; }
    .vs-tbody td { padding: 13px 16px; font-size: 13px; color: #27291F; vertical-align: middle; }
    .vs-villa-name { font-weight: 600; color: #27291F; }
    .vs-villa-id { font-size: 11px; color: #8C897F; margin-top: 2px; }

    /* BADGES */
    .vs-badge {
      display: inline-flex; align-items: center; gap: 4px; padding: 3px 9px;
      border-radius: 12px; font-size: 11px; font-weight: 600; white-space: nowrap;
    }
    .vs-badge-vacant { background: #EEF4FF; color: #2D5FA8; }
    .vs-badge-occupied { background: #27291F; color: #FFFFFF; }
    .vs-badge-clean { background: #E6F2EC; color: #356E4A; }
    .vs-badge-dirty { background: #FEF3CD; color: #7A5700; }
    .vs-badge-oos { background: #FFE8E8; color: #A02020; }
    .vs-badge-oos2 { background: #FDE8E8; color: #A0392B; }
    .vs-badge-exp { background: #EDF5FF; color: #1A5CA8; }
    .vs-badge-dep { background: #FEF3CD; color: #7A5700; }
    .vs-badge-assignable { background: #E6F2EC; color: #356E4A; }
    .vs-badge-not-assignable { background: #FFE8E8; color: #A02020; }
    .vs-badge-same-day { background: #FEF3CD; color: #7A5700; }

    /* DETAIL PANEL */
    .vs-detail { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; overflow: hidden; position: sticky; top: 62px; }
    .vs-detail-header {
      padding: 16px 20px; border-bottom: 1px solid #F0EDE6;
      display: flex; align-items: center; justify-content: space-between;
    }
    .vs-detail-title { font-size: 14px; font-weight: 700; color: #27291F; }
    .vs-detail-sub { font-size: 12px; color: #8C897F; margin-top: 2px; }
    .vs-detail-assign-btn {
      background: #27291F; color: #FFF; border: none; padding: 7px 16px;
      font-size: 12px; font-weight: 700; border-radius: 3px; cursor: pointer; transition: background 0.15s;
    }
    .vs-detail-assign-btn:hover { background: #4A4739; }
    .vs-detail-body { padding: 16px 20px; }
    .vs-stat-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; margin-bottom: 16px; }
    .vs-stat-label { font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 4px; }
    .vs-section-label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 8px; }
    .vs-state-badges { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
    .vs-state-desc { font-size: 12px; color: #74756D; line-height: 1.55; margin-bottom: 16px; }
    .vs-proposed-box { background: #F5F4EF; border: 1px solid #E0DAC8; border-radius: 4px; padding: 14px 16px; margin-bottom: 16px; }
    .vs-proposed-label { font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 8px; }
    .vs-proposed-badges { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
    .vs-proposed-desc { font-size: 12px; color: #74756D; line-height: 1.5; }
    .vs-detail-actions { display: flex; flex-direction: column; gap: 8px; }
    .vs-action-row {
      display: flex; align-items: center; gap: 10px; padding: 10px 14px;
      background: #F8F7F2; border-radius: 4px; cursor: pointer; transition: background 0.15s;
    }
    .vs-action-row:hover { background: #F0EDE6; }
    .vs-action-icon { font-size: 15px; }
    .vs-action-text { font-size: 13px; font-weight: 600; color: #27291F; }
    .vs-action-row.danger { background: #FEF0EE; }
    .vs-action-row.danger .vs-action-icon, .vs-action-row.danger .vs-action-text { color: #A02020; }
    .vs-action-row.danger:hover { background: #FDE0DC; }

    /* MODAL: MANAGE VILLA CATEGORIES */
    .vs-modal-backdrop {
      display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.5);
      z-index: 999; align-items: center; justify-content: center; padding: 20px;
    }
    .vs-modal-backdrop.open { display: flex; }
    .vs-modal {
      background: #FFF; border-radius: 8px; width: 100%; max-width: 820px;
      max-height: 90vh; overflow-y: auto; padding: 28px 32px;
      box-shadow: 0 10px 35px rgba(0,0,0,0.25);
    }
    .vs-modal-header { display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #E8E6DE; padding-bottom: 16px; margin-bottom: 20px; }
    .vs-modal-title { font-family: 'Raleway', sans-serif; font-size: 22px; font-weight: 700; color: #27291F; }
    .vs-modal-close { background: none; border: none; font-size: 22px; cursor: pointer; color: #74756D; }
    .vs-category-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 20px; }
    .vs-category-card { border: 1px solid #E0DAC8; border-radius: 6px; padding: 18px; background: #FAF9F6; }
    .vs-cat-name { font-family: 'Dancing Script', cursive; font-size: 26px; color: #716C50; margin-bottom: 4px; }
    .vs-cat-spec { font-size: 11px; font-weight: 700; letter-spacing: 1px; text-transform: uppercase; color: #B27A45; margin-bottom: 6px; }
    .vs-cat-price { font-size: 16px; font-weight: 700; color: #27291F; margin-bottom: 8px; }
    .vs-cat-desc { font-size: 12px; color: #74756D; line-height: 1.5; margin-bottom: 10px; }
    .vs-cat-amenities { font-size: 11px; color: #8C897F; }

    @media (max-width: 1024px) {
      .vs-workspace { grid-template-columns: 1fr; }
      .vs-metrics { grid-template-columns: 1fr 1fr; }
      .vs-category-grid { grid-template-columns: 1fr; }
    }
  </style>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/reception-navigation.css?v=20261015-1">
</head>
<body>
<div class="vs-root">
  <!-- SIDEBAR -->
  <aside class="vs-sidebar">
    <div class="vs-sidebar-brand"><p class="vs-brand-name">The Grand Haven</p><p class="vs-brand-sub">Staff Operations</p></div>
    <div class="vs-sidebar-ws">
      <p class="vs-ws-label">Reception Workspace</p>
      <span class="vs-shift-badge">On shift · 07:00–15:00</span>
    </div>
    <nav class="vs-nav">
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp">Arrivals &amp; check-in</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp">Villa assignment</a>
      <a class="vs-nav-item active" href="${pageContext.request.contextPath}/views/demo/reception-villa-status.jsp">Manage villas</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-villa-categories.jsp">Villa categories</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp#invoice">Checkout &amp; invoice</a>
    </nav>
    <div class="vs-sidebar-footer"><p class="vs-footer-label">Property</p><p class="vs-footer-property">The Grand Haven</p><p class="vs-footer-date" id="sidebarDate">Sunday, 18 October 2026 · Island time</p></div>
    <div class="vs-sidebar-user"><p class="vs-user-name">Sofia Mendes</p><a href="${pageContext.request.contextPath}/auth/login" class="vs-user-role">Profile &amp; access ▾</a></div>
  </aside>

  <!-- MAIN -->
  <div class="vs-main">
    <div class="vs-topbar">
      <span class="vs-breadcrumb">Grand Haven / Reception</span>
      <div class="vs-topbar-right">
        <span class="vs-date-badge" id="topbarDate">Sunday, 18 October 2026</span>
        <span class="vs-notif">Notifications · 3</span>
        <div class="vs-avatar">SM</div>
      </div>
    </div>

    <div class="vs-content">
      <p class="vs-page-eyebrow">Reception Operations</p>
      <div class="vs-page-title-row">
        <h1 class="vs-page-title">Villa Status Board</h1>
        <button class="vs-category-btn" onclick="openCategoryModal()">
          <span>🏠</span> Manage Villa Categories
        </button>
      </div>
      <p class="vs-page-sub">Monitor and update physical villa operational statuses independently. This workspace uses the 7 source-record villas as the working sample, preserving separate front-desk and housekeeping axes.</p>

      <!-- 4 METRICS -->
      <div class="vs-metrics">
        <div class="vs-metric"><p class="vs-metric-value" id="mVacant">2 Vacant</p><p class="vs-metric-label">Ready for assignment</p></div>
        <div class="vs-metric"><p class="vs-metric-value" id="mExp">1 Expected Arrival</p><p class="vs-metric-label">Clean and ready</p></div>
        <div class="vs-metric"><p class="vs-metric-value" id="mOcc">1 Occupied</p><p class="vs-metric-label">Stayover</p></div>
        <div class="vs-metric"><p class="vs-metric-value" id="mDep">1 Departure</p><p class="vs-metric-label">Priority clean</p></div>
      </div>

      <!-- CATEGORY FILTER PILLS -->
      <div class="vs-cat-bar">
        <div class="vs-cat-pill active" onclick="filterCategory('', this)">All Categories (7)</div>
        <div class="vs-cat-pill" onclick="filterCategory('Canopy', this)">Canopy House (2)</div>
        <div class="vs-cat-pill" onclick="filterCategory('Tide', this)">Tide Pavilion (2)</div>
        <div class="vs-cat-pill" onclick="filterCategory('Horizon', this)">Horizon Residence (2)</div>
        <div class="vs-cat-pill" onclick="filterCategory('Mangrove', this)">Mangrove Court (1)</div>
      </div>

      <!-- WORKSPACE 2 COLS -->
      <div class="vs-workspace">
        <!-- LEFT: TABLE -->
        <div class="vs-panel">
          <div class="vs-panel-header">
            <div>
              <p class="vs-panel-title">Villa operational records</p>
              <p class="vs-panel-sub">7 displayed sample villas · independent front-desk and housekeeping statuses</p>
            </div>
            <div class="vs-panel-actions">
              <button class="vs-btn-outline" onclick="showToast('Exporting operational villa list…')">Export</button>
              <button class="vs-btn-primary" onclick="showToast('Queue opened for assignment')">Open queue</button>
            </div>
          </div>
          <div class="vs-search-bar">
            <input type="text" class="vs-search-input" id="villaSearch" placeholder="Search villa, guest, or status" oninput="filterTable()">
            <select class="vs-filter-select" id="statusFilter" onchange="filterTable()">
              <option value="">All statuses</option>
              <option value="vacant">Vacant</option>
              <option value="occupied">Occupied</option>
              <option value="expected">Expected Arrival</option>
              <option value="oos">OOS</option>
              <option value="ooo">OOO</option>
              <option value="departure">Departure</option>
            </select>
          </div>
          <table class="vs-table">
            <thead class="vs-thead">
              <tr>
                <th>VILLA</th>
                <th>FRONT DESK</th>
                <th>HOUSEKEEPING</th>
                <th>ISSUE / REASON</th>
                <th>ELIGIBLE</th>
                <th>ACTIONS</th>
              </tr>
            </thead>
            <tbody class="vs-tbody" id="villaTableBody">
              <!-- Row 0: Canopy 01 -->
              <tr class="selected" id="vr-0" onclick="selectVilla(0)" data-cat="Canopy">
                <td><p class="vs-villa-name">Canopy 01</p><p class="vs-villa-id">GH-11842</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-vacant">Vacant</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">None</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-assignable">Assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(0)">Detail</button></td>
              </tr>
              <!-- Row 1: Canopy 04 -->
              <tr id="vr-1" onclick="selectVilla(1)" data-cat="Canopy">
                <td><p class="vs-villa-name">Canopy 04</p><p class="vs-villa-id">GH-11846</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-oos">OOS</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">A/C inspection</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-same-day">Same-day block</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(1)">Detail</button></td>
              </tr>
              <!-- Row 2: Tide 07 -->
              <tr id="vr-2" onclick="selectVilla(2)" data-cat="Tide">
                <td><p class="vs-villa-name">Tide 07</p><p class="vs-villa-id">GH-11851</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-exp">Expected Arrival</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">None</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-assignable">Assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(2)">Detail</button></td>
              </tr>
              <!-- Row 3: Tide 09 -->
              <tr id="vr-3" onclick="selectVilla(3)" data-cat="Tide">
                <td><p class="vs-villa-name">Tide 09</p><p class="vs-villa-id">GH-11852</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-vacant">Vacant</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Cleaning required</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(3)">Detail</button></td>
              </tr>
              <!-- Row 4: Horizon 02 -->
              <tr id="vr-4" onclick="selectVilla(4)" data-cat="Horizon">
                <td><p class="vs-villa-name">Horizon 02</p><p class="vs-villa-id">GH-11853</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-occupied">Occupied</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Stayover</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(4)">Detail</button></td>
              </tr>
              <!-- Row 5: Mangrove 03 -->
              <tr id="vr-5" onclick="selectVilla(5)" data-cat="Mangrove">
                <td><p class="vs-villa-name">Mangrove 03</p><p class="vs-villa-id">GH-11854</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-dep">Departure</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Priority clean</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(5)">Detail</button></td>
              </tr>
              <!-- Row 6: Horizon 04 -->
              <tr id="vr-6" onclick="selectVilla(6)" data-cat="Horizon">
                <td><p class="vs-villa-name">Horizon 04</p><p class="vs-villa-id">GH-11855</p></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-oos2">OOO</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Removed from inventory</span></td>
                <td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td>
                <td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(6)">Detail</button></td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- RIGHT: DETAIL -->
        <div class="vs-detail">
          <div class="vs-detail-header">
            <div>
              <p class="vs-detail-title">Selected villa detail</p>
              <p class="vs-detail-sub" id="detailVillaSub">Canopy 01 · GH-11842 · ready for assignment</p>
            </div>
            <a href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp" style="text-decoration:none;">
              <button class="vs-detail-assign-btn">Assign</button>
            </a>
          </div>
          <div class="vs-detail-body">
            <div class="vs-stat-row">
              <div>
                <p class="vs-stat-label">Front Desk</p>
                <span class="vs-badge vs-badge-vacant" id="detailFrontDesk">Vacant</span>
              </div>
              <div>
                <p class="vs-stat-label">Housekeeping</p>
                <span class="vs-badge vs-badge-clean" id="detailHousekeeping">Clean</span>
              </div>
              <div>
                <p class="vs-stat-label">Eligible</p>
                <span class="vs-badge vs-badge-assignable" id="detailEligible">Assignable</span>
              </div>
            </div>

            <p class="vs-section-label">Current State</p>
            <div class="vs-state-badges" id="detailStateBadges">
              <span class="vs-badge vs-badge-vacant">Vacant</span>
              <span class="vs-badge vs-badge-clean">Clean</span>
              <span class="vs-badge vs-badge-assignable">Assignable</span>
            </div>
            <p class="vs-state-desc" id="detailDesc">No issues or blocks are recorded for this villa. Both front-desk and housekeeping statuses support assignment.</p>

            <div class="vs-proposed-box">
              <p class="vs-proposed-label">Proposed Update</p>
              <div class="vs-proposed-badges" id="proposedBadges">
                <span class="vs-badge vs-badge-occupied">Occupied</span>
                <span class="vs-badge vs-badge-clean">Clean</span>
                <span class="vs-badge vs-badge-not-assignable">Not assignable</span>
              </div>
              <p class="vs-proposed-desc" id="proposedDesc">Proposed change: front desk → Occupied. Housekeeping remains Clean. Assignment eligibility will be removed after save.</p>
            </div>

            <div class="vs-detail-actions">
              <div class="vs-action-row" onclick="saveStatus()">
                <span class="vs-action-icon">✔</span>
                <span class="vs-action-text">Save proposed status update</span>
              </div>
              <div class="vs-action-row danger" onclick="discardChange()">
                <span class="vs-action-icon">✕</span>
                <span class="vs-action-text">Discard proposed change</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>

<!-- MODAL: MANAGE VILLA CATEGORIES -->
<div class="vs-modal-backdrop" id="categoryModal" onclick="closeCategoryModal(event)">
  <div class="vs-modal" onclick="event.stopPropagation()">
    <div class="vs-modal-header">
      <div>
        <h2 class="vs-modal-title">Manage Villa Categories</h2>
        <p style="font-size:12px;color:#74756D;margin-top:2px;">Master inventory categories maintained by Reception &amp; Management</p>
      </div>
      <button class="vs-modal-close" onclick="closeCategoryModal()">&times;</button>
    </div>

    <div class="vs-category-grid">
      <!-- Cat 1 -->
      <div class="vs-category-card">
        <p class="vs-cat-name">Canopy House</p>
        <p class="vs-cat-spec">1 Bedroom · 2 Guests Max · 96 m²</p>
        <p class="vs-cat-price">11,594,700 VNĐ <span style="font-size:12px;font-weight:normal;color:#74756D;">/ night</span></p>
        <p class="vs-cat-desc">A secluded hideaway nestled in garden foliage with outdoor rain shower, plunge pool, and shaded veranda.</p>
        <p class="vs-cat-amenities">Amenities: Plunge pool, Sala, Botanical bath, Espresso machine</p>
        <div style="margin-top:10px;display:flex;justify-content:space-between;align-items:center;">
          <span class="vs-badge vs-badge-clean">Active Category</span>
          <span style="font-size:11px;font-weight:600;color:#27291F;">2 Villas assigned</span>
        </div>
      </div>

      <!-- Cat 2 -->
      <div class="vs-category-card">
        <p class="vs-cat-name">Tide Pavilion</p>
        <p class="vs-cat-spec">1 Bedroom · 2 Guests Max · 118 m²</p>
        <p class="vs-cat-price">17,520,880 VNĐ <span style="font-size:12px;font-weight:normal;color:#74756D;">/ night</span></p>
        <p class="vs-cat-desc">Oceanfront pavilion featuring floor-to-ceiling doors opening directly to the private pool and sunset shore.</p>
        <p class="vs-cat-amenities">Amenities: Private infinity pool, Sunset deck, Dedicated host, Yoga mats</p>
        <div style="margin-top:10px;display:flex;justify-content:space-between;align-items:center;">
          <span class="vs-badge vs-badge-clean">Active Category</span>
          <span style="font-size:11px;font-weight:600;color:#27291F;">2 Villas assigned</span>
        </div>
      </div>

      <!-- Cat 3 -->
      <div class="vs-category-card">
        <p class="vs-cat-name">Horizon Residence</p>
        <p class="vs-cat-spec">2 Bedrooms · 4 Guests Max · 210 m²</p>
        <p class="vs-cat-price">32,207,500 VNĐ <span style="font-size:12px;font-weight:normal;color:#74756D;">/ night</span></p>
        <p class="vs-cat-desc">Panoramic coastline luxury residence with twin ocean-facing master suites, private long pool, and dining sala.</p>
        <p class="vs-cat-amenities">Amenities: 16m Long pool, In-villa butler pantry, Panoramic daybeds</p>
        <div style="margin-top:10px;display:flex;justify-content:space-between;align-items:center;">
          <span class="vs-badge vs-badge-clean">Active Category</span>
          <span style="font-size:11px;font-weight:600;color:#27291F;">2 Villas assigned</span>
        </div>
      </div>

      <!-- Cat 4 -->
      <div class="vs-category-card">
        <p class="vs-cat-name">Mangrove Court</p>
        <p class="vs-cat-spec">2 Bedrooms · 4 Guests Max · 184 m²</p>
        <p class="vs-cat-price">24,477,700 VNĐ <span style="font-size:12px;font-weight:normal;color:#74756D;">/ night</span></p>
        <p class="vs-cat-desc">Sheltered residence gathered around an inner courtyard and lagoon edge with fragrance gardens.</p>
        <p class="vs-cat-amenities">Amenities: Inner courtyard pool, Lagoon platform, Tea ceremony corner</p>
        <div style="margin-top:10px;display:flex;justify-content:space-between;align-items:center;">
          <span class="vs-badge vs-badge-clean">Active Category</span>
          <span style="font-size:11px;font-weight:600;color:#27291F;">1 Villa assigned</span>
        </div>
      </div>
    </div>

    <div style="display:flex;justify-content:flex-end;gap:10px;">
      <button class="vs-btn-outline" onclick="closeCategoryModal()">Close</button>
      <button class="vs-btn-primary" onclick="showToast('Category master specifications synced')">Sync Categories</button>
    </div>
  </div>
</div>

<script>
  var villas = [
    {
      name: 'Canopy 01', id: 'GH-11842', cat: 'Canopy',
      frontDesk: 'Vacant', hk: 'Clean', eligible: 'Assignable',
      desc: 'No issues or blocks are recorded for this villa. Both front-desk and housekeeping statuses support assignment.',
      proposedBadges: [
        { label: 'Occupied', cls: 'vs-badge-occupied' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Not assignable', cls: 'vs-badge-not-assignable' }
      ],
      proposed: 'Proposed change: front desk → Occupied. Housekeeping remains Clean. Assignment eligibility will be removed after save.'
    },
    {
      name: 'Canopy 04', id: 'GH-11846', cat: 'Canopy',
      frontDesk: 'OOS', hk: 'Clean', eligible: 'Same-day block',
      desc: 'Blocked by operations. A/C inspection scheduled. Same-day assignment is restricted until cleared.',
      proposedBadges: [
        { label: 'Vacant', cls: 'vs-badge-vacant' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Assignable', cls: 'vs-badge-assignable' }
      ],
      proposed: 'Proposed change: clear OOS once A/C check passes. Villa will return to Vacant & Assignable.'
    },
    {
      name: 'Tide 07', id: 'GH-11851', cat: 'Tide',
      frontDesk: 'Expected Arrival', hk: 'Clean', eligible: 'Assignable',
      desc: 'Matches oceanfront request and dedicated host assignment. Ready for final assignment once guest access is unblocked.',
      proposedBadges: [
        { label: 'Occupied', cls: 'vs-badge-occupied' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Not assignable', cls: 'vs-badge-not-assignable' }
      ],
      proposed: 'Proposed change: mark as Occupied upon check-in completion. Housekeeping remains Clean.'
    },
    {
      name: 'Tide 09', id: 'GH-11852', cat: 'Tide',
      frontDesk: 'Vacant', hk: 'Dirty', eligible: 'Not assignable',
      desc: 'Housekeeping status is Dirty and must be updated to Clean before assignment can proceed.',
      proposedBadges: [
        { label: 'Vacant', cls: 'vs-badge-vacant' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Assignable', cls: 'vs-badge-assignable' }
      ],
      proposed: 'Proposed change: expedite housekeeping priority clean. Once Clean, villa becomes Assignable.'
    },
    {
      name: 'Horizon 02', id: 'GH-11853', cat: 'Horizon',
      frontDesk: 'Occupied', hk: 'Clean', eligible: 'Not assignable',
      desc: 'Stayover guest currently in residence. Credentials active until departure on 23 Oct.',
      proposedBadges: [
        { label: 'Departure', cls: 'vs-badge-dep' },
        { label: 'Dirty', cls: 'vs-badge-dirty' },
        { label: 'Not assignable', cls: 'vs-badge-not-assignable' }
      ],
      proposed: 'Proposed change: auto-transition to Departure on check-out date. Housekeeping will mark Dirty.'
    },
    {
      name: 'Mangrove 03', id: 'GH-11854', cat: 'Mangrove',
      frontDesk: 'Departure', hk: 'Dirty', eligible: 'Not assignable',
      desc: 'Guest departed today. Priority turnover clean required before re-assignment.',
      proposedBadges: [
        { label: 'Vacant', cls: 'vs-badge-vacant' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Assignable', cls: 'vs-badge-assignable' }
      ],
      proposed: 'Proposed change: mark Vacant once housekeeping confirms Clean status.'
    },
    {
      name: 'Horizon 04', id: 'GH-11855', cat: 'Horizon',
      frontDesk: 'OOO', hk: 'Dirty', eligible: 'Not assignable',
      desc: 'Removed from inventory for deep maintenance. Not available for assignment.',
      proposedBadges: [
        { label: 'Vacant', cls: 'vs-badge-vacant' },
        { label: 'Clean', cls: 'vs-badge-clean' },
        { label: 'Assignable', cls: 'vs-badge-assignable' }
      ],
      proposed: 'Proposed change: restore to inventory only after full engineering sign-off.'
    }
  ];

  var selected = 0;
  var selectedCategory = '';

  var fdColors = {
    'Vacant': 'vs-badge-vacant',
    'Occupied': 'vs-badge-occupied',
    'Expected Arrival': 'vs-badge-exp',
    'OOS': 'vs-badge-oos',
    'OOO': 'vs-badge-oos2',
    'Departure': 'vs-badge-dep'
  };
  var hkColors = {
    'Clean': 'vs-badge-clean',
    'Dirty': 'vs-badge-dirty'
  };
  var elColors = {
    'Assignable': 'vs-badge-assignable',
    'Not assignable': 'vs-badge-not-assignable',
    'Same-day block': 'vs-badge-same-day'
  };

  function selectVilla(idx) {
    selected = idx;
    var rows = document.querySelectorAll('#villaTableBody tr');
    rows.forEach(function(r, i) { r.classList.toggle('selected', i === idx); });

    var v = villas[idx];
    document.getElementById('detailVillaSub').textContent = v.name + ' · ' + v.id + ' · ' + (v.eligible === 'Assignable' ? 'ready for assignment' : 'check detail');

    var fdEl = document.getElementById('detailFrontDesk');
    fdEl.textContent = v.frontDesk;
    fdEl.className = 'vs-badge ' + (fdColors[v.frontDesk] || 'vs-badge-vacant');

    var hkEl = document.getElementById('detailHousekeeping');
    hkEl.textContent = v.hk;
    hkEl.className = 'vs-badge ' + (hkColors[v.hk] || 'vs-badge-clean');

    var elEl = document.getElementById('detailEligible');
    elEl.textContent = v.eligible;
    elEl.className = 'vs-badge ' + (elColors[v.eligible] || 'vs-badge-not-assignable');

    document.getElementById('detailStateBadges').innerHTML =
      '<span class="vs-badge ' + (fdColors[v.frontDesk] || 'vs-badge-vacant') + '">' + v.frontDesk + '</span> ' +
      '<span class="vs-badge ' + (hkColors[v.hk] || 'vs-badge-clean') + '">' + v.hk + '</span> ' +
      '<span class="vs-badge ' + (elColors[v.eligible] || 'vs-badge-not-assignable') + '">' + v.eligible + '</span>';

    document.getElementById('detailDesc').textContent = v.desc;

    // Proposed badges
    var pBadgesHtml = '';
    v.proposedBadges.forEach(function(b) {
      pBadgesHtml += '<span class="vs-badge ' + b.cls + '">' + b.label + '</span> ';
    });
    document.getElementById('proposedBadges').innerHTML = pBadgesHtml;
    document.getElementById('proposedDesc').textContent = v.proposed;
  }

  function filterCategory(cat, el) {
    selectedCategory = cat;
    document.querySelectorAll('.vs-cat-pill').forEach(function(p) { p.classList.remove('active'); });
    el.classList.add('active');
    filterTable();
  }

  function filterTable() {
    var q = document.getElementById('villaSearch').value.toLowerCase();
    var sf = document.getElementById('statusFilter').value.toLowerCase();

    var rows = document.querySelectorAll('#villaTableBody tr');
    rows.forEach(function(row) {
      var text = row.textContent.toLowerCase();
      var cat = row.getAttribute('data-cat') || '';
      var matchesQ = !q || text.includes(q);
      var matchesSf = !sf || text.includes(sf);
      var matchesCat = !selectedCategory || cat.toLowerCase().includes(selectedCategory.toLowerCase());

      row.style.display = (matchesQ && matchesSf && matchesCat) ? '' : 'none';
    });
  }

  function saveStatus() {
    var v = villas[selected];
    showToast('✓ Status update successfully saved for ' + v.name);
  }

  function discardChange() {
    var v = villas[selected];
    showToast('✕ Proposed update discarded for ' + v.name);
  }

  function openCategoryModal() {
    document.getElementById('categoryModal').classList.add('open');
  }

  function closeCategoryModal() {
    document.getElementById('categoryModal').classList.remove('open');
  }

  function showToast(msg) {
    var t = document.createElement('div');
    t.textContent = msg;
    t.style.cssText = 'position:fixed;bottom:28px;right:28px;background:#27291F;color:#FFF;padding:12px 20px;border-radius:5px;font-size:13px;font-weight:600;box-shadow:0 4px 18px rgba(0,0,0,0.2);z-index:99999;';
    document.body.appendChild(t);
    setTimeout(function() {
      t.style.opacity = '0';
      t.style.transition = 'opacity 0.3s';
      setTimeout(function() { t.remove(); }, 300);
    }, 3200);
  }
</script>
</body>
</html>
