<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Villa Status Board – Reception | The Grand Haven">
  <title>Villa Status Board – The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@400;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <style>
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; padding: 0; background: #F5F4EF; font-family: 'Inter', sans-serif; overflow-x: hidden; }
    p { margin: 0; } a { color: inherit; text-decoration: none; }
    button, input, select { font-family: 'Inter', sans-serif; }
    .vs-root { display: flex; min-height: 100vh; }
    .vs-sidebar { width: 220px; background: #353E35; color: #F8F6EF; display: flex; flex-direction: column; flex-shrink: 0; position: fixed; top: 0; left: 0; bottom: 0; z-index: 10; }
    .vs-sidebar-brand { padding: 24px 20px 18px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .vs-brand-name { font-family: 'Playfair Display', Georgia, serif; font-size: 18.5px; font-weight: 600; font-style: normal; color: #F8F6EF; margin-bottom: 2px; white-space: nowrap; letter-spacing: 0.2px; }
    .vs-brand-sub { font-size: 8.5px; font-weight: 600; letter-spacing: 1.8px; text-transform: uppercase; color: rgba(248,246,239,0.65); }
    .vs-sidebar-ws { padding: 14px 20px 12px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .vs-ws-label { font-size: 10px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: rgba(248,246,239,0.5); margin-bottom: 6px; }
    .vs-ws-name { font-size: 14px; font-weight: 600; color: #F8F6EF; margin-bottom: 6px; }
    .vs-shift-badge { display: inline-flex; padding: 3px 10px; border-radius: 20px; background: rgba(53,100,78,0.4); font-size: 11px; color: #A8DFC0; font-weight: 600; }
    .vs-nav { padding: 14px 12px; flex: 1; }
    .vs-nav-item { display: flex; align-items: center; gap: 8px; padding: 9px 12px; border-radius: 4px; cursor: pointer; font-size: 13px; color: rgba(248,246,239,0.75); transition: all 0.15s; margin-bottom: 2px; text-decoration: none; }
    .vs-nav-item:hover { background: rgba(255,255,255,0.08); color: #F8F6EF; }
    .vs-nav-item.active { background: rgba(255,255,255,0.14); color: #F8F6EF; font-weight: 600; }
    .vs-sidebar-footer { padding: 14px 20px; border-top: 1px solid rgba(255,255,255,0.1); }
    .vs-footer-property { font-size: 13px; font-weight: 600; color: #F8F6EF; margin-bottom: 2px; }
    .vs-footer-date { font-size: 11px; color: rgba(248,246,239,0.5); }
    .vs-footer-label { font-size: 10px; letter-spacing: 1px; text-transform: uppercase; color: rgba(248,246,239,0.4); margin-bottom: 4px; }
    .vs-sidebar-user { padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.08); }
    .vs-user-name { font-size: 13px; font-weight: 600; color: #F8F6EF; }
    .vs-user-role { font-size: 11px; color: rgba(248,246,239,0.5); }
    .vs-main { margin-left: 220px; flex: 1; display: flex; flex-direction: column; min-width: 0; }
    .vs-topbar { height: 52px; background: #FFF; border-bottom: 1px solid #E8E6DE; display: flex; align-items: center; justify-content: space-between; padding: 0 28px; position: sticky; top: 0; z-index: 5; }
    .vs-breadcrumb { font-size: 13px; color: #74756D; }
    .vs-topbar-right { display: flex; align-items: center; gap: 18px; }
    .vs-date-badge { font-size: 12px; font-weight: 700; color: #356E4A; background: #E6F2EC; border-radius: 20px; padding: 4px 12px; }
    .vs-notif { font-size: 13px; color: #27291F; cursor: pointer; }
    .vs-avatar { width: 30px; height: 30px; border-radius: 50%; background: #4A4739; color: #FFF; font-size: 11px; font-weight: 700; display: flex; align-items: center; justify-content: center; }
    .vs-content { padding: 28px 28px 60px; flex: 1; }
    .vs-page-eyebrow { font-size: 11px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: #74756D; margin-bottom: 6px; }
    .vs-page-title { font-family: 'Raleway', sans-serif; font-size: 28px; font-weight: 700; color: #27291F; margin-bottom: 6px; }
    .vs-page-sub { font-size: 13px; color: #74756D; margin-bottom: 24px; max-width: 680px; line-height: 1.55; }
    .vs-metrics { display: grid; grid-template-columns: repeat(4,1fr); gap: 14px; margin-bottom: 24px; }
    .vs-metric { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; padding: 16px 20px; }
    .vs-metric-value { font-family: 'Raleway', sans-serif; font-size: 20px; font-weight: 700; color: #4C4A38; margin-bottom: 4px; }
    .vs-metric-label { font-size: 12px; font-weight: 600; color: #35644E; }
    .vs-workspace { display: grid; grid-template-columns: 1fr 320px; gap: 20px; align-items: start; }
    .vs-panel { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; overflow: hidden; }
    .vs-panel-header { padding: 16px 20px; border-bottom: 1px solid #F0EDE6; display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 10px; }
    .vs-panel-title { font-size: 15px; font-weight: 700; color: #27291F; }
    .vs-panel-sub { font-size: 12px; color: #8C897F; margin-top: 3px; }
    .vs-panel-actions { display: flex; gap: 10px; }
    .vs-btn-outline { background: transparent; border: 1px solid #D1CBBC; padding: 7px 16px; font-size: 12px; font-weight: 600; border-radius: 3px; cursor: pointer; color: #4A4739; transition: all 0.15s; }
    .vs-btn-outline:hover { background: #F3F0E8; }
    .vs-btn-primary { background: #27291F; color: #FFF; border: none; padding: 7px 16px; font-size: 12px; font-weight: 700; border-radius: 3px; cursor: pointer; transition: background 0.15s; }
    .vs-btn-primary:hover { background: #4A4739; }
    .vs-search-bar { padding: 12px 20px; border-bottom: 1px solid #F0EDE6; display: flex; align-items: center; gap: 12px; }
    .vs-search-input { flex: 1; border: 1px solid #DDD9CE; border-radius: 3px; padding: 8px 12px; font-size: 13px; color: #27291F; outline: none; background: #FDFCF9; }
    .vs-search-input:focus { border-color: #716C50; }
    .vs-filter-select { border: 1px solid #DDD9CE; border-radius: 3px; padding: 8px 12px; font-size: 12px; color: #4A4739; background: #FDFCF9; outline: none; cursor: pointer; }
    .vs-table { width: 100%; border-collapse: collapse; }
    .vs-thead th { padding: 10px 16px; text-align: left; font-size: 10px; font-weight: 700; letter-spacing: 1px; text-transform: uppercase; color: #8C897F; background: #FDFCF9; border-bottom: 1px solid #F0EDE6; white-space: nowrap; }
    .vs-tbody tr { border-bottom: 1px solid #F5F4EF; transition: background 0.12s; cursor: pointer; }
    .vs-tbody tr:last-child { border-bottom: none; }
    .vs-tbody tr:hover { background: #FDFCF9; }
    .vs-tbody tr.selected { background: #F3F0E8; }
    .vs-tbody td { padding: 13px 16px; font-size: 13px; color: #27291F; vertical-align: middle; }
    .vs-villa-name { font-weight: 600; color: #27291F; }
    .vs-villa-id { font-size: 11px; color: #8C897F; margin-top: 2px; }
    .vs-badge { display: inline-flex; align-items: center; gap: 4px; padding: 3px 9px; border-radius: 12px; font-size: 11px; font-weight: 600; white-space: nowrap; }
    .vs-badge-vacant { background: #EEF4FF; color: #2D5FA8; }
    .vs-badge-occupied { background: #F0EDE8; color: #6B5B3E; }
    .vs-badge-clean { background: #E6F2EC; color: #356E4A; }
    .vs-badge-dirty { background: #FEF3CD; color: #7A5700; }
    .vs-badge-oos { background: #FFE8E8; color: #A02020; }
    .vs-badge-oos2 { background: #F5EDE8; color: #A0392B; }
    .vs-badge-exp { background: #EDF5FF; color: #1A5CA8; }
    .vs-badge-dep { background: #F5F0E8; color: #7A5500; }
    .vs-badge-assignable { background: #E6F2EC; color: #356E4A; }
    .vs-badge-not-assignable { background: #FFE8E8; color: #A02020; }
    .vs-badge-same-day { background: #FEF3CD; color: #7A5700; }
    .vs-detail { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; overflow: hidden; position: sticky; top: 62px; }
    .vs-detail-header { padding: 16px 20px; border-bottom: 1px solid #F0EDE6; display: flex; align-items: center; justify-content: space-between; }
    .vs-detail-title { font-size: 14px; font-weight: 700; color: #27291F; }
    .vs-detail-sub { font-size: 12px; color: #8C897F; margin-top: 2px; }
    .vs-detail-assign-btn { background: #27291F; color: #FFF; border: none; padding: 8px 16px; font-size: 12px; font-weight: 700; border-radius: 3px; cursor: pointer; transition: background 0.15s; }
    .vs-detail-assign-btn:hover { background: #4A4739; }
    .vs-detail-body { padding: 16px 20px; }
    .vs-stat-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 16px; }
    .vs-stat-label { font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 4px; }
    .vs-section-label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 8px; }
    .vs-state-badges { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
    .vs-state-desc { font-size: 12px; color: #74756D; line-height: 1.55; margin-bottom: 16px; }
    .vs-proposed-box { background: #F5F4EF; border: 1px solid #E0DAC8; border-radius: 4px; padding: 14px 16px; margin-bottom: 16px; }
    .vs-proposed-label { font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; color: #8C897F; margin-bottom: 8px; }
    .vs-proposed-badges { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
    .vs-proposed-desc { font-size: 12px; color: #74756D; line-height: 1.5; }
    .vs-detail-actions { display: flex; flex-direction: column; gap: 8px; }
    .vs-action-row { display: flex; align-items: center; gap: 10px; padding: 10px 14px; background: #F8F7F2; border-radius: 4px; cursor: pointer; transition: background 0.15s; }
    .vs-action-row:hover { background: #F0EDE6; }
    .vs-action-icon { font-size: 15px; }
    .vs-action-text { font-size: 13px; font-weight: 600; color: #27291F; }
    .vs-action-row.danger { background: #FEF0EE; }
    .vs-action-row.danger .vs-action-icon, .vs-action-row.danger .vs-action-text { color: #A02020; }
    .vs-action-row.danger:hover { background: #FDE0DC; }
    @media (max-width: 1024px) { .vs-workspace { grid-template-columns: 1fr; } .vs-metrics { grid-template-columns: 1fr 1fr; } }
  </style>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/staff-operations.css?v=20261015-2">
</head>
<body class="staff-operations-page" data-context-path="${pageContext.request.contextPath}">
<div class="vs-root">
  <aside class="vs-sidebar">
    <div class="vs-sidebar-brand"><p class="vs-brand-name">The Grand Haven</p><p class="vs-brand-sub">Staff Operations</p></div>
    <div class="vs-sidebar-ws"><p class="vs-ws-label">Reception Workspace</p><p class="vs-ws-name">The Grand Haven</p><span class="vs-shift-badge">On shift · 07:00–15:00</span></div>
    <nav class="vs-nav">
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp">Arrivals &amp; check-in</a>
      <a class="vs-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp">Villa assignment</a>
      <a class="vs-nav-item active" href="${pageContext.request.contextPath}/views/demo/admin-dashboard.jsp">Villa status</a>
      <a class="vs-nav-item" href="#">Checkout &amp; invoice</a>
    </nav>
    <div class="vs-sidebar-footer"><p class="vs-footer-label">Property</p><p class="vs-footer-property">The Grand Haven</p><p class="vs-footer-date" id="sidebarDate">18 Oct 2026 · Island time</p></div>
    <div class="vs-sidebar-user"><p class="vs-user-name">Sofia Mendes</p><a href="${pageContext.request.contextPath}/auth/login" class="vs-user-role">Profile &amp; access ▾</a></div>
  </aside>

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
      <h1 class="vs-page-title">Villa Status Board</h1>
      <p class="vs-page-sub">Monitor and update physical villa operational statuses independently. This workspace uses the 7 source-record villas as the working sample, preserving separate front-desk and housekeeping axes.</p>

      <div class="vs-metrics">
        <div class="vs-metric"><p class="vs-metric-value">2 Vacant</p><p class="vs-metric-label">Ready for assignment</p></div>
        <div class="vs-metric"><p class="vs-metric-value">1 Expected Arrival</p><p class="vs-metric-label">Clean and ready</p></div>
        <div class="vs-metric"><p class="vs-metric-value">1 Occupied</p><p class="vs-metric-label">Stayover</p></div>
        <div class="vs-metric"><p class="vs-metric-value">1 Departure</p><p class="vs-metric-label">Priority clean</p></div>
      </div>

      <div class="vs-workspace">
        <div class="vs-panel">
          <div class="vs-panel-header">
            <div><p class="vs-panel-title">Villa operational records</p><p class="vs-panel-sub">7 displayed sample villas · independent front-desk and housekeeping statuses</p></div>
            <div class="vs-panel-actions">
              <button class="vs-btn-outline" onclick="showToast('Exporting…')">Export</button>
              <button class="vs-btn-primary" onclick="showToast('Queue opened')">Open queue</button>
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
              <option value="departure">Departure</option>
            </select>
          </div>
          <table class="vs-table">
            <thead class="vs-thead"><tr><th>VILLA</th><th>FRONT DESK</th><th>HOUSEKEEPING</th><th>ISSUE / REASON</th><th>ELIGIBLE</th><th>ACTION</th></tr></thead>
            <tbody class="vs-tbody" id="villaTableBody">
              <tr class="selected" id="vr-0" onclick="selectVilla(0)"><td><p class="vs-villa-name">Canopy 01</p><p class="vs-villa-id">GH-11842</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-vacant">Vacant</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">None</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-assignable">Assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(0)">Detail</button></td></tr>
              <tr id="vr-1" onclick="selectVilla(1)"><td><p class="vs-villa-name">Canopy 04</p><p class="vs-villa-id">GH-11846</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-oos">OOS</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">A/C inspection</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-same-day">Same-day block</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(1)">Detail</button></td></tr>
              <tr id="vr-2" onclick="selectVilla(2)"><td><p class="vs-villa-name">Tide 07</p><p class="vs-villa-id">GH-11851</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-exp">Expected Arrival</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">None</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-assignable">Assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(2)">Detail</button></td></tr>
              <tr id="vr-3" onclick="selectVilla(3)"><td><p class="vs-villa-name">Tide 09</p><p class="vs-villa-id">GH-11852</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-vacant">Vacant</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Cleaning required</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(3)">Detail</button></td></tr>
              <tr id="vr-4" onclick="selectVilla(4)"><td><p class="vs-villa-name">Horizon 02</p><p class="vs-villa-id">GH-11853</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-occupied">Occupied</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-clean">Clean</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Stayover</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(4)">Detail</button></td></tr>
              <tr id="vr-5" onclick="selectVilla(5)"><td><p class="vs-villa-name">Mangrove 03</p><p class="vs-villa-id">GH-11854</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-dep">Departure</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Priority clean</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(5)">Detail</button></td></tr>
              <tr id="vr-6" onclick="selectVilla(6)"><td><p class="vs-villa-name">Horizon 04</p><p class="vs-villa-id">GH-11855</p></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Front desk</p><span class="vs-badge vs-badge-oos2">OOO</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Housekeeping</p><span class="vs-badge vs-badge-dirty">Dirty</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Issue / reason</p><span style="font-size:13px;color:#4A4739;">Removed from inventory</span></td><td><p style="font-size:11px;color:#8C897F;margin-bottom:3px;">Eligible</p><span class="vs-badge vs-badge-not-assignable">Not assignable</span></td><td><button class="vs-btn-outline" onclick="event.stopPropagation();selectVilla(6)">Detail</button></td></tr>
            </tbody>
          </table>
        </div>

        <div class="vs-detail">
          <div class="vs-detail-header">
            <div><p class="vs-detail-title">Selected villa detail</p><p class="vs-detail-sub" id="detailVillaSub">Canopy 01 · GH-11842 · ready for assignment</p></div>
            <a href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp" style="text-decoration:none;">
              <button class="vs-detail-assign-btn">Assign</button>
            </a>
          </div>
          <div class="vs-detail-body">
            <div class="vs-stat-row">
              <div><p class="vs-stat-label">Front Desk</p><span class="vs-badge vs-badge-vacant" id="detailFrontDesk">Vacant</span></div>
              <div><p class="vs-stat-label">Housekeeping</p><span class="vs-badge vs-badge-clean" id="detailHousekeeping">Clean</span></div>
              <div><p class="vs-stat-label">Eligible</p><span class="vs-badge vs-badge-assignable" id="detailEligible">Assignable</span></div>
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
              <div class="vs-action-row" onclick="saveStatus()"><span class="vs-action-icon">✔</span><span class="vs-action-text">Save proposed status update</span></div>
              <div class="vs-action-row danger" onclick="discardChange()"><span class="vs-action-icon">✕</span><span class="vs-action-text">Discard proposed change</span></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
<script>
  var villas = [
    { name:'Canopy 01', id:'GH-11842', frontDesk:'Vacant', hk:'Clean', eligible:'Assignable', desc:'No issues or blocks are recorded for this villa. Both front-desk and housekeeping statuses support assignment.', proposed:'Mark as Occupied once guest arrives. Housekeeping remains Clean.' },
    { name:'Canopy 04', id:'GH-11846', frontDesk:'OOS', hk:'Clean', eligible:'Same-day block', desc:'Blocked by operations. A/C unit under inspection. Villa cannot be assigned until inspection clears.', proposed:'Mark OOS cleared once A/C inspection is completed by maintenance.' },
    { name:'Tide 07', id:'GH-11851', frontDesk:'Expected Arrival', hk:'Clean', eligible:'Assignable', desc:'Villa is clean and ready. Guest arrival expected today. Assignment is clear.', proposed:'Mark as Occupied once guest checks in. Housekeeping remains Clean.' },
    { name:'Tide 09', id:'GH-11852', frontDesk:'Vacant', hk:'Dirty', eligible:'Not assignable', desc:'Housekeeping status is Dirty and must be updated to Clean before assignment can proceed.', proposed:'Blocked by housekeeping. Request priority clean to restore assignability.' },
    { name:'Horizon 02', id:'GH-11853', frontDesk:'Occupied', hk:'Clean', eligible:'Not assignable', desc:'Villa is currently occupied (stayover). Cannot be reassigned during active stay.', proposed:'Stayover ends 20 Oct 2026. Villa returns to Vacant after departure.' },
    { name:'Mangrove 03', id:'GH-11854', frontDesk:'Departure', hk:'Dirty', eligible:'Not assignable', desc:'Guest checked out. Priority clean required before villa can be reassigned.', proposed:'Assign priority clean task. Villa becomes assignable after clean confirmation.' },
    { name:'Horizon 04', id:'GH-11855', frontDesk:'OOO', hk:'Dirty', eligible:'Not assignable', desc:'Villa removed from inventory (OOO). No bookings or assignments possible.', proposed:'Restore to inventory via admin panel once renovation resolves.' }
  ];
  var selected = 0;
  var fdColors = { 'Vacant':'vs-badge-vacant','Occupied':'vs-badge-occupied','Expected Arrival':'vs-badge-exp','OOS':'vs-badge-oos','OOO':'vs-badge-oos2','Departure':'vs-badge-dep' };
  var hkColors = { 'Clean':'vs-badge-clean','Dirty':'vs-badge-dirty' };
  var elColors = { 'Assignable':'vs-badge-assignable','Not assignable':'vs-badge-not-assignable','Same-day block':'vs-badge-same-day' };
  function selectVilla(idx) {
    selected = idx;
    document.querySelectorAll('#villaTableBody tr').forEach(function(r,i){ r.classList.toggle('selected', i===idx); });
    var v = villas[idx];
    document.getElementById('detailVillaSub').textContent = v.name + ' · ' + v.id + ' · ' + (v.eligible==='Assignable'?'ready for assignment':'check detail');
    document.getElementById('detailFrontDesk').textContent = v.frontDesk; document.getElementById('detailFrontDesk').className = 'vs-badge '+(fdColors[v.frontDesk]||'vs-badge-vacant');
    document.getElementById('detailHousekeeping').textContent = v.hk; document.getElementById('detailHousekeeping').className = 'vs-badge '+(hkColors[v.hk]||'vs-badge-clean');
    document.getElementById('detailEligible').textContent = v.eligible; document.getElementById('detailEligible').className = 'vs-badge '+(elColors[v.eligible]||'vs-badge-not-assignable');
    document.getElementById('detailStateBadges').innerHTML = '<span class="vs-badge '+(fdColors[v.frontDesk]||'vs-badge-vacant')+'">'+v.frontDesk+'</span> <span class="vs-badge '+(hkColors[v.hk]||'vs-badge-clean')+'">'+v.hk+'</span> <span class="vs-badge '+(elColors[v.eligible]||'vs-badge-not-assignable')+'">'+v.eligible+'</span>';
    document.getElementById('detailDesc').textContent = v.desc;
    document.getElementById('proposedDesc').textContent = v.proposed;
  }
  function filterTable() {
    var q = document.getElementById('villaSearch').value.toLowerCase();
    var sf = document.getElementById('statusFilter').value.toLowerCase();
    document.querySelectorAll('#villaTableBody tr').forEach(function(row){ row.style.display = ((!q||row.textContent.toLowerCase().includes(q))&&(!sf||row.textContent.toLowerCase().includes(sf)))?'':' none'; });
  }
  function assignVilla() { showToast('Villa ' + villas[selected].name + ' assigned!'); }
  function saveStatus() { showToast('Status update saved for ' + villas[selected].name); }
  function discardChange() { showToast('Change discarded for ' + villas[selected].name); }
  function showToast(msg) { var t=document.createElement('div'); t.textContent=msg; t.style.cssText='position:fixed;bottom:28px;right:28px;background:#27291F;color:#FFF;padding:12px 20px;border-radius:5px;font-size:13px;font-weight:600;box-shadow:0 4px 18px rgba(0,0,0,0.2);z-index:9999;'; document.body.appendChild(t); setTimeout(function(){ t.style.opacity='0'; t.style.transition='opacity 0.3s'; setTimeout(function(){t.remove();},300); },3000); }
  (function(){ var now=new Date(); var str=now.toLocaleDateString('en-GB',{weekday:'long',day:'numeric',month:'long',year:'numeric'}); var e1=document.getElementById('topbarDate'),e2=document.getElementById('sidebarDate'); if(e1)e1.textContent=str; if(e2)e2.textContent=now.toLocaleDateString('en-GB',{day:'numeric',month:'long',year:'numeric'})+' · Island time'; })();
</script>
<script src="${pageContext.request.contextPath}/staff-session.js?v=20261014-2"></script>
</body>
</html>
