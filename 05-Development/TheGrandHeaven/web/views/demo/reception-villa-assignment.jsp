<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Guest & Villa Assignment – Reception | The Grand Haven">
  <title>Guest & Villa Assignment – The Grand Haven</title>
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
    .va-root { display: flex; min-height: 100vh; }

    /* SIDEBAR */
    .va-sidebar {
      width: 220px; background: #353E35; color: #F8F6EF;
      display: flex; flex-direction: column; flex-shrink: 0;
      position: fixed; top: 0; left: 0; bottom: 0; z-index: 10;
    }
    .va-sidebar-brand { padding: 24px 20px 18px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .va-brand-name { font-family: 'Dancing Script', cursive; font-size: 20px; color: #F8F6EF; margin-bottom: 2px; }
    .va-brand-sub { font-size: 9px; font-weight: 700; letter-spacing: 2px; text-transform: uppercase; color: rgba(248,246,239,0.55); }
    .va-sidebar-ws { padding: 14px 20px 12px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .va-ws-label { font-size: 10px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: rgba(248,246,239,0.5); margin-bottom: 6px; }
    .va-shift-badge { display: inline-flex; padding: 3px 10px; border-radius: 20px; background: rgba(53,100,78,0.4); font-size: 11px; color: #A8DFC0; font-weight: 600; }
    .va-nav { padding: 14px 12px; flex: 1; }
    .va-nav-item {
      display: flex; align-items: center; gap: 8px; padding: 9px 12px;
      border-radius: 4px; cursor: pointer; font-size: 13px; color: rgba(248,246,239,0.75);
      transition: all 0.15s; margin-bottom: 2px; text-decoration: none;
    }
    .va-nav-item:hover { background: rgba(255,255,255,0.08); color: #F8F6EF; }
    .va-nav-item.active { background: rgba(255,255,255,0.14); color: #F8F6EF; font-weight: 600; }
    .va-sidebar-footer { padding: 14px 20px; border-top: 1px solid rgba(255,255,255,0.1); }
    .va-footer-property { font-size: 13px; font-weight: 600; color: #F8F6EF; margin-bottom: 2px; }
    .va-footer-date { font-size: 11px; color: rgba(248,246,239,0.5); }
    .va-footer-label { font-size: 10px; letter-spacing: 1px; text-transform: uppercase; color: rgba(248,246,239,0.4); margin-bottom: 4px; }
    .va-sidebar-user { padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.08); }
    .va-user-name { font-size: 13px; font-weight: 600; color: #F8F6EF; }
    .va-user-role { font-size: 11px; color: rgba(248,246,239,0.5); }

    /* MAIN */
    .va-main { margin-left: 220px; flex: 1; display: flex; flex-direction: column; min-width: 0; }
    .va-topbar {
      height: 52px; background: #FFF; border-bottom: 1px solid #E8E6DE;
      display: flex; align-items: center; justify-content: space-between;
      padding: 0 28px; position: sticky; top: 0; z-index: 5;
    }
    .va-breadcrumb { font-size: 13px; color: #74756D; }
    .va-topbar-right { display: flex; align-items: center; gap: 18px; }
    .va-date-badge { font-size: 12px; font-weight: 700; color: #356E4A; background: #E6F2EC; border-radius: 20px; padding: 4px 12px; }
    .va-notif { font-size: 13px; color: #27291F; cursor: pointer; }
    .va-avatar { width: 30px; height: 30px; border-radius: 50%; background: #4A4739; color: #FFF; font-size: 11px; font-weight: 700; display: flex; align-items: center; justify-content: center; }

    /* CONTENT */
    .va-content { padding: 28px 28px 60px; flex: 1; max-width: 1320px; }
    .va-page-eyebrow { font-size: 11px; font-weight: 700; letter-spacing: 1.5px; text-transform: uppercase; color: #74756D; margin-bottom: 6px; }
    .va-page-title { font-family: 'Raleway', sans-serif; font-size: 28px; font-weight: 700; color: #27291F; margin-bottom: 4px; }
    .va-page-sub { font-size: 13px; color: #74756D; margin-bottom: 24px; }

    /* PROPOSED ASSIGNMENT BANNER */
    .va-banner {
      background: #FFFFFF; border: 1px solid #E8E6DE; border-radius: 6px;
      padding: 20px 24px; margin-bottom: 20px;
    }
    .va-banner-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
    .va-banner-title { font-size: 16px; font-weight: 700; color: #27291F; }
    .va-badge-proposed {
      font-size: 11px; font-weight: 600; padding: 3px 10px; border-radius: 12px;
      background: #EBF5F0; color: #2E6B4F; border: 1px solid #CDE6D9;
    }
    .va-banner-desc { font-size: 13px; color: #585A52; margin-bottom: 16px; line-height: 1.5; }
    .va-banner-grid {
      display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px;
      padding-top: 14px; border-top: 1px solid #F0EDE6; margin-bottom: 16px;
    }
    .va-grid-item-label { font-size: 11px; color: #8C897F; margin-bottom: 4px; }
    .va-grid-item-val { font-size: 13px; font-weight: 600; color: #27291F; }
    .va-alert-box {
      display: flex; align-items: center; gap: 10px; padding: 10px 14px;
      background: #FAF8F5; border: 1px solid #ECE7DE; border-radius: 4px;
      font-size: 12px; color: #69665C;
    }
    .va-alert-icon { font-size: 15px; color: #A07830; flex-shrink: 0; }

    /* SUMMARY METRICS */
    .va-metrics { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 24px; }
    .va-metric { background: #FFF; border: 1px solid #E8E6DE; border-radius: 6px; padding: 16px 20px; }
    .va-metric-value { font-family: 'Raleway', sans-serif; font-size: 20px; font-weight: 700; color: #4C4A38; margin-bottom: 4px; }
    .va-metric-label { font-size: 12px; color: #8C897F; }

    /* MAIN 2-COL WORKSPACE */
    .va-workspace { display: grid; grid-template-columns: 1fr 340px; gap: 20px; align-items: start; }

    /* LEFT: VILLA SELECTION */
    .va-selection-header { margin-bottom: 14px; }
    .va-selection-title { font-size: 16px; font-weight: 700; color: #27291F; margin-bottom: 4px; }
    .va-selection-sub { font-size: 12px; color: #74756D; line-height: 1.5; }

    .va-villa-card {
      background: #FFFFFF; border: 1px solid #E8E6DE; border-radius: 6px;
      padding: 18px 20px; margin-bottom: 12px; transition: all 0.15s;
    }
    .va-villa-card.selected {
      background: #F3F6F1; border: 1px solid #9DBFA8;
      box-shadow: 0 1px 4px rgba(46,107,79,0.08);
    }
    .va-villa-card-head { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 8px; }
    .va-villa-name { font-size: 14px; font-weight: 700; color: #27291F; }
    .va-villa-sub { font-size: 11px; color: #8C897F; margin-top: 2px; }

    .va-btn-selected {
      background: #27291F; color: #FFF; border: none; padding: 6px 14px;
      font-size: 11px; font-weight: 600; border-radius: 3px; cursor: default;
    }
    .va-btn-select {
      background: #FFFFFF; color: #27291F; border: 1px solid #DDD9CE; padding: 6px 14px;
      font-size: 11px; font-weight: 600; border-radius: 3px; cursor: pointer; transition: all 0.15s;
    }
    .va-btn-select:hover { background: #F5F4EF; border-color: #716C50; }

    .va-badges-row { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-bottom: 10px; }
    .va-badge {
      display: inline-flex; align-items: center; padding: 3px 8px; border-radius: 12px;
      font-size: 11px; font-weight: 600; white-space: nowrap;
    }
    .badge-exp { background: #EDF5FF; color: #1A5CA8; }
    .badge-clean { background: #E6F2EC; color: #356E4A; }
    .badge-eligible { background: #E6F2EC; color: #356E4A; }
    .badge-vacant { background: #EEF4FF; color: #2D5FA8; }
    .badge-dirty { background: #FEF3CD; color: #7A5700; }
    .badge-blocked { background: #FDE8E8; color: #A02020; }
    .badge-oos { background: #FFE8E8; color: #A02020; }
    .badge-occupied { background: #27291F; color: #FFF; }
    .badge-creds { background: #F0EDE8; color: #6B5B3E; }

    .va-villa-note { font-size: 12px; color: #585A52; line-height: 1.5; }
    .va-villa-note.warning { color: #A02020; }

    /* RIGHT: ACCESS ACTIVATION PANEL */
    .va-activation-panel {
      background: #FFFFFF; border: 1px solid #E8E6DE; border-radius: 6px;
      padding: 20px 22px; position: sticky; top: 62px;
    }
    .va-act-title { font-size: 15px; font-weight: 700; color: #27291F; margin-bottom: 4px; }
    .va-act-sub { font-size: 12px; color: #74756D; line-height: 1.5; margin-bottom: 18px; }

    /* CHECKLIST */
    .va-checklist { display: flex; flex-direction: column; gap: 14px; margin-bottom: 20px; }
    .va-check-item { display: flex; align-items: flex-start; gap: 10px; }
    .va-check-icon {
      width: 18px; height: 18px; border-radius: 50%;
      display: flex; align-items: center; justify-content: center;
      font-size: 11px; font-weight: 700; flex-shrink: 0; margin-top: 1px;
    }
    .va-check-icon.done { background: #E6F2EC; color: #356E4A; border: 1px solid #B8DEC9; }
    .va-check-icon.pending {
      background: #FFF9ED; color: #B07818;
      border: 1px dashed #D9A440;
    }
    .va-check-text-title { font-size: 12px; font-weight: 600; color: #27291F; margin-bottom: 2px; }
    .va-check-text-sub { font-size: 11px; color: #74756D; line-height: 1.4; }

    /* ACCESS CONFIG BOX */
    .va-config-box {
      background: #F8FAF7; border: 1px solid #E2EAE0; border-radius: 6px;
      padding: 14px 16px; margin-bottom: 16px;
    }
    .va-config-title { font-size: 11px; font-weight: 700; letter-spacing: 1px; text-transform: uppercase; color: #585A52; margin-bottom: 12px; }
    .va-config-row { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-bottom: 10px; }
    .va-cfg-field { background: #FFF; border: 1px solid #DDD9CE; border-radius: 4px; padding: 7px 10px; }
    .va-cfg-label { font-size: 10px; color: #8C897F; margin-bottom: 2px; }
    .va-cfg-val { font-size: 12px; font-weight: 600; color: #27291F; }
    .va-config-note {
      display: flex; align-items: flex-start; gap: 8px;
      font-size: 11px; color: #6E7265; line-height: 1.45; margin-top: 10px;
    }

    /* ACTIONS */
    .va-btn-back {
      width: 100%; background: #FFF; border: 1px solid #DDD9CE; border-radius: 4px;
      padding: 9px 14px; font-size: 12px; font-weight: 600; color: #27291F;
      cursor: pointer; transition: all 0.15s; margin-bottom: 14px;
    }
    .va-btn-back:hover { background: #F5F4EF; }

    .va-block-label { font-size: 12px; font-weight: 700; color: #27291F; margin-bottom: 3px; }
    .va-block-sub { font-size: 11px; color: #74756D; margin-bottom: 12px; line-height: 1.4; }

    .va-btn-draft {
      width: 100%; background: #FFF; border: 1px solid #DDD9CE; border-radius: 4px;
      padding: 9px 14px; font-size: 12px; font-weight: 600; color: #27291F;
      cursor: pointer; transition: all 0.15s; margin-bottom: 8px;
    }
    .va-btn-draft:hover { background: #F5F4EF; }

    .va-btn-assign-main {
      width: 100%; background: #9E9C96; color: #FFF; border: none; border-radius: 4px;
      padding: 10px 14px; font-size: 12px; font-weight: 700; cursor: pointer;
      display: flex; align-items: center; justify-content: center; gap: 6px;
      transition: background 0.15s;
    }
    .va-btn-assign-main.ready { background: #27291F; }
    .va-btn-assign-main.ready:hover { background: #4A4739; }

    .va-privacy-foot { font-size: 10px; color: #8C897F; margin-top: 14px; line-height: 1.4; }

    /* TOAST */
    .va-toast {
      position: fixed; bottom: 28px; right: 28px; background: #27291F; color: #FFF;
      padding: 12px 20px; border-radius: 5px; font-size: 13px; font-weight: 600;
      box-shadow: 0 4px 18px rgba(0,0,0,0.2); z-index: 9999;
    }
    @media (max-width: 1080px) {
      .va-workspace { grid-template-columns: 1fr; }
      .va-metrics { grid-template-columns: 1fr 1fr; }
      .va-banner-grid { grid-template-columns: 1fr 1fr; }
    }
  </style>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/reception-navigation.css?v=20261015-1">
</head>
<body>
<div class="va-root">
  <!-- SIDEBAR -->
  <aside class="va-sidebar">
    <div class="va-sidebar-brand">
      <p class="va-brand-name">The Grand Haven</p>
      <p class="va-brand-sub">Staff Operations</p>
    </div>
    <div class="va-sidebar-ws">
      <p class="va-ws-label">Reception Workspace</p>
      <span class="va-shift-badge">On shift · 07:00–15:00</span>
    </div>
    <nav class="va-nav">
      <a class="va-nav-item" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a class="va-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp">Arrivals &amp; check-in</a>
      <a class="va-nav-item active" href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp">Villa assignment</a>
      <a class="va-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-villa-status.jsp">Manage villas</a>
      <a class="va-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-villa-categories.jsp">Villa categories</a>
      <a class="va-nav-item" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp#invoice">Checkout &amp; invoice</a>
    </nav>
    <div class="va-sidebar-footer">
      <p class="va-footer-label">Property</p>
      <p class="va-footer-property">The Grand Haven</p>
      <p class="va-footer-date">18 Oct 2026 · Island time</p>
    </div>
    <div class="va-sidebar-user">
      <p class="va-user-name">Sofia Mendes</p>
      <a href="${pageContext.request.contextPath}/auth/login" class="va-user-role">Profile &amp; access ▾</a>
    </div>
  </aside>

  <!-- MAIN -->
  <div class="va-main">
    <!-- TOPBAR -->
    <div class="va-topbar">
      <span class="va-breadcrumb">Grand Haven / Reception</span>
      <div class="va-topbar-right">
        <span class="va-date-badge">18 Oct 2026</span>
        <span class="va-notif">Notifications · 3</span>
        <div class="va-avatar">SM</div>
      </div>
    </div>

    <!-- CONTENT -->
    <div class="va-content">
      <p class="va-page-eyebrow">Reception Operations</p>
      <h1 class="va-page-title">Guest &amp; Villa Assignment</h1>
      <p class="va-page-sub">Booking GHV-11842-26 · Amelia Hart · 18–23 Oct 2026</p>

      <!-- PROPOSED ASSIGNMENT BANNER -->
      <div class="va-banner">
        <div class="va-banner-top">
          <p class="va-banner-title">Proposed assignment</p>
          <span class="va-badge-proposed">Proposed</span>
        </div>
        <p class="va-banner-desc" id="bannerDesc">Amelia Hart is currently routed to Tide Pavilion 07 based on category, oceanfront request, and clean readiness.</p>
        <div class="va-banner-grid">
          <div>
            <p class="va-grid-item-label">Selected villa</p>
            <p class="va-grid-item-val" id="bannerVilla">Tide Pavilion 07</p>
          </div>
          <div>
            <p class="va-grid-item-label">Front desk status</p>
            <p class="va-grid-item-val" id="bannerFrontDesk">Expected Arrival</p>
          </div>
          <div>
            <p class="va-grid-item-label">Housekeeping</p>
            <p class="va-grid-item-val" id="bannerHousekeeping">Clean</p>
          </div>
          <div>
            <p class="va-grid-item-label">Access validity</p>
            <p class="va-grid-item-val">18–23 Oct 2026</p>
          </div>
        </div>
        <div class="va-alert-box">
          <span class="va-alert-icon">🛡</span>
          <span>Access activation remains blocked until the companion identity record is completed and the selected villa is confirmed eligible.</span>
        </div>
      </div>

      <!-- 4 SUMMARY METRIC CARDS -->
      <div class="va-metrics">
        <div class="va-metric">
          <p class="va-metric-value">2 adults</p>
          <p class="va-metric-label">2 guests in booking</p>
        </div>
        <div class="va-metric">
          <p class="va-metric-value">5 nights</p>
          <p class="va-metric-label">18–23 Oct 2026</p>
        </div>
        <div class="va-metric">
          <p class="va-metric-value">Restore &amp; Renew</p>
          <p class="va-metric-label">Package paid</p>
        </div>
        <div class="va-metric">
          <p class="va-metric-value">Oceanfront requested</p>
          <p class="va-metric-label">Tide Pavilion category</p>
        </div>
      </div>

      <!-- MAIN WORKSPACE 2 COLS -->
      <div class="va-workspace">
        <!-- LEFT: VILLA SELECTION -->
        <div class="va-selection-col">
          <div class="va-selection-header">
            <h2 class="va-selection-title">Villa selection</h2>
            <p class="va-selection-sub">Review eligible villas, blocked reasons, and occupied credentials before assigning the guest record.</p>
          </div>

          <!-- Villa 1: Tide Pavilion 07 -->
          <div class="va-villa-card selected" id="vc-0" onclick="chooseVilla(0)">
            <div class="va-villa-card-head">
              <div>
                <p class="va-villa-name">Tide Pavilion 07</p>
                <p class="va-villa-sub">Oceanfront · Dedicated host Maya Chen</p>
              </div>
              <button class="va-btn-selected" id="btn-v-0">Selected</button>
            </div>
            <div class="va-badges-row">
              <span class="va-badge badge-exp">Expected Arrival</span>
              <span class="va-badge badge-clean">Clean</span>
              <span class="va-badge badge-eligible">Eligible</span>
            </div>
            <p class="va-villa-note">Matches oceanfront request and dedicated host assignment. Ready for final assignment once guest access is unblocked.</p>
          </div>

          <!-- Villa 2: Tide Pavilion 09 -->
          <div class="va-villa-card" id="vc-1" onclick="chooseVilla(1)">
            <div class="va-villa-card-head">
              <div>
                <p class="va-villa-name">Tide Pavilion 09</p>
                <p class="va-villa-sub">Oceanfront · Standard arrival category</p>
              </div>
              <button class="va-btn-select" id="btn-v-1">Select</button>
            </div>
            <div class="va-badges-row">
              <span class="va-badge badge-vacant">Vacant</span>
              <span class="va-badge badge-dirty">Dirty</span>
              <span class="va-badge badge-blocked">Blocked</span>
            </div>
            <p class="va-villa-note warning">Blocked by housekeeping · Housekeeping status is Dirty and must be updated to Clean before assignment.</p>
          </div>

          <!-- Villa 3: Tide Pavilion 11 -->
          <div class="va-villa-card" id="vc-2" onclick="chooseVilla(2)">
            <div class="va-villa-card-head">
              <div>
                <p class="va-villa-name">Tide Pavilion 11</p>
                <p class="va-villa-sub">Oceanfront · Maintenance hold</p>
              </div>
              <button class="va-btn-select" id="btn-v-2">Select</button>
            </div>
            <div class="va-badges-row">
              <span class="va-badge badge-oos">OOS</span>
              <span class="va-badge badge-clean">Clean</span>
              <span class="va-badge badge-blocked">Blocked</span>
            </div>
            <p class="va-villa-note warning">Blocked by operations · Same-day assignment is blocked due to maintenance hold and OOS status.</p>
          </div>

          <!-- Villa 4: Tide Pavilion 03 -->
          <div class="va-villa-card" id="vc-3" onclick="chooseVilla(3)">
            <div class="va-villa-card-head">
              <div>
                <p class="va-villa-name">Tide Pavilion 03</p>
                <p class="va-villa-sub">Oceanfront · Occupied by existing guest</p>
              </div>
              <button class="va-btn-select" id="btn-v-3">Select</button>
            </div>
            <div class="va-badges-row">
              <span class="va-badge badge-occupied">Occupied</span>
              <span class="va-badge badge-creds">Active credentials</span>
            </div>
            <p class="va-villa-note warning">Occupied by another guest · Credentials are already active for the current stay and cannot be reused.</p>
          </div>
        </div>

        <!-- RIGHT: GUEST ACCESS ACTIVATION -->
        <div class="va-activation-panel">
          <p class="va-act-title">Guest access activation</p>
          <p class="va-act-sub">Access remains blocked until the companion identity record is complete and the selected villa is eligible.</p>

          <!-- CHECKLIST -->
          <div class="va-checklist">
            <!-- 1 -->
            <div class="va-check-item">
              <div class="va-check-icon done">✓</div>
              <div>
                <p class="va-check-text-title">Lead guest identity verified</p>
                <p class="va-check-text-sub">Complete · Amelia Hart record is ready for assignment.</p>
              </div>
            </div>
            <!-- 2 -->
            <div class="va-check-item">
              <div class="va-check-icon pending" id="chkCompanionIcon">○</div>
              <div>
                <p class="va-check-text-title">Companion identity verified</p>
                <p class="va-check-text-sub" id="chkCompanionText">Pending · Missing document type and issuing country. <a href="javascript:void(0)" onclick="verifyCompanion()" style="color:#716C50;text-decoration:underline;font-weight:600;">[Complete now]</a></p>
              </div>
            </div>
            <!-- 3 -->
            <div class="va-check-item">
              <div class="va-check-icon done">✓</div>
              <div>
                <p class="va-check-text-title">Residence declaration</p>
                <p class="va-check-text-sub">Complete · Declaration is recorded in the arrival record.</p>
              </div>
            </div>
            <!-- 4 -->
            <div class="va-check-item">
              <div class="va-check-icon done">✓</div>
              <div>
                <p class="va-check-text-title">Payment / deposit cleared</p>
                <p class="va-check-text-sub">Package paid · No outstanding deposit.</p>
              </div>
            </div>
            <!-- 5 -->
            <div class="va-check-item">
              <div class="va-check-icon done" id="chkVillaIcon">✓</div>
              <div>
                <p class="va-check-text-title">Clean villa assignment</p>
                <p class="va-check-text-sub" id="chkVillaText">Eligible · Tide Pavilion 07 is ready for assignment.</p>
              </div>
            </div>
            <!-- 6 -->
            <div class="va-check-item">
              <div class="va-check-icon pending" id="chkAccessIcon">○</div>
              <div>
                <p class="va-check-text-title">Access activation</p>
                <p class="va-check-text-sub" id="chkAccessText">Blocked · Waiting for companion identity completion.</p>
              </div>
            </div>
          </div>

          <!-- PROPOSED ACCESS CONFIGURATION -->
          <div class="va-config-box">
            <p class="va-config-title">Proposed access configuration</p>
            <div class="va-config-row">
              <div class="va-cfg-field">
                <p class="va-cfg-label">Access type</p>
                <p class="va-cfg-val">Digital key</p>
              </div>
              <div class="va-cfg-field">
                <p class="va-cfg-label">Validity</p>
                <p class="va-cfg-val">18–23 Oct 2026</p>
              </div>
            </div>
            <div class="va-config-row">
              <div class="va-cfg-field">
                <p class="va-cfg-label">Access status</p>
                <p class="va-cfg-val" id="cfgStatusVal">Pending</p>
              </div>
              <div class="va-cfg-field">
                <p class="va-cfg-label">Activation note</p>
                <p class="va-cfg-val" id="cfgNoteVal">Blocked until verification</p>
              </div>
            </div>
            <div class="va-config-note">
              <span style="font-size:14px;color:#716C50;">🛡</span>
              <span>Activation is simulated in this reception view. No actual key codes are generated until all readiness gates are complete.</span>
            </div>
          </div>

          <!-- ACTION BUTTONS -->
          <a href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp" style="text-decoration:none;">
            <button class="va-btn-back">Back to check-in &nbsp; ←</button>
          </a>

          <p class="va-block-label" id="actBlockLabel">Access activation blocked</p>
          <p class="va-block-sub" id="actBlockSub">Complete companion identity before assigning the villa.</p>

          <button class="va-btn-draft" onclick="saveDraft()">Save draft</button>
          <button class="va-btn-assign-main" id="btnAssignAction" onclick="assignAndActivate()">Assign &amp; activate access &nbsp; →</button>

          <p class="va-privacy-foot">Reception view excludes dietary and physical treatment information.</p>
        </div>
      </div>
    </div>
  </div>
</div>

<script>
  var villaList = [
    { name: 'Tide Pavilion 07', host: 'Dedicated host Maya Chen', fd: 'Expected Arrival', hk: 'Clean', eligible: true, blockedReason: null, desc: 'Amelia Hart is currently routed to Tide Pavilion 07 based on category, oceanfront request, and clean readiness.' },
    { name: 'Tide Pavilion 09', host: 'Standard arrival category', fd: 'Vacant', hk: 'Dirty', eligible: false, blockedReason: 'Blocked by housekeeping: Villa is Dirty.', desc: 'Cannot assign Tide Pavilion 09 until housekeeping completes cleaning.' },
    { name: 'Tide Pavilion 11', host: 'Maintenance hold', fd: 'OOS', hk: 'Clean', eligible: false, blockedReason: 'Blocked by operations: Same-day assignment blocked due to OOS status.', desc: 'Cannot assign Tide Pavilion 11 due to operational hold.' },
    { name: 'Tide Pavilion 03', host: 'Occupied by existing guest', fd: 'Occupied', hk: 'Clean', eligible: false, blockedReason: 'Occupied by another guest.', desc: 'Cannot assign Tide Pavilion 03 as it is currently occupied.' }
  ];

  var currentIdx = 0;
  var companionVerified = false;

  function chooseVilla(idx) {
    currentIdx = idx;
    var v = villaList[idx];

    // Update selection highlight
    for (var i = 0; i < 4; i++) {
      var card = document.getElementById('vc-' + i);
      var btn = document.getElementById('btn-v-' + i);
      if (i === idx) {
        card.classList.add('selected');
        btn.className = 'va-btn-selected';
        btn.textContent = 'Selected';
      } else {
        card.classList.remove('selected');
        btn.className = 'va-btn-select';
        btn.textContent = 'Select';
      }
    }

    // Update banner
    document.getElementById('bannerVilla').textContent = v.name;
    document.getElementById('bannerFrontDesk').textContent = v.fd;
    document.getElementById('bannerHousekeeping').textContent = v.hk;
    document.getElementById('bannerDesc').textContent = v.desc;

    // Update checklist item 5 (Clean villa assignment)
    var vIcon = document.getElementById('chkVillaIcon');
    var vText = document.getElementById('chkVillaText');
    if (v.eligible) {
      vIcon.className = 'va-check-icon done';
      vIcon.textContent = '✓';
      vText.textContent = 'Eligible · ' + v.name + ' is ready for assignment.';
    } else {
      vIcon.className = 'va-check-icon pending';
      vIcon.textContent = '○';
      vText.textContent = 'Blocked · ' + v.blockedReason;
    }

    evaluateGate();
    showToast('Selected ' + v.name);
  }

  function verifyCompanion() {
    companionVerified = true;
    var icon = document.getElementById('chkCompanionIcon');
    var text = document.getElementById('chkCompanionText');
    icon.className = 'va-check-icon done';
    icon.textContent = '✓';
    text.textContent = 'Complete · Passport ID verified (Julian Hart · GBR).';
    evaluateGate();
    showToast('Companion identity verified successfully!');
  }

  function evaluateGate() {
    var v = villaList[currentIdx];
    var ready = companionVerified && v.eligible;

    var accessIcon = document.getElementById('chkAccessIcon');
    var accessText = document.getElementById('chkAccessText');
    var statusVal = document.getElementById('cfgStatusVal');
    var noteVal = document.getElementById('cfgNoteVal');
    var blockLabel = document.getElementById('actBlockLabel');
    var blockSub = document.getElementById('actBlockSub');
    var btnAssign = document.getElementById('btnAssignAction');

    if (ready) {
      accessIcon.className = 'va-check-icon done';
      accessIcon.textContent = '✓';
      accessText.textContent = 'Ready · All verification gates passed.';
      statusVal.textContent = 'Ready';
      statusVal.style.color = '#356E4A';
      noteVal.textContent = 'Ready for assignment';
      blockLabel.textContent = 'Access ready for activation';
      blockLabel.style.color = '#356E4A';
      blockSub.textContent = 'All readiness criteria met. Digital key ready to issue.';
      btnAssign.classList.add('ready');
    } else {
      accessIcon.className = 'va-check-icon pending';
      accessIcon.textContent = '○';
      statusVal.textContent = 'Pending';
      statusVal.style.color = '#27291F';
      btnAssign.classList.remove('ready');

      if (!companionVerified && !v.eligible) {
        accessText.textContent = 'Blocked · Waiting for companion verification and eligible villa.';
        noteVal.textContent = 'Blocked: companion & villa';
        blockLabel.textContent = 'Access activation blocked';
        blockLabel.style.color = '#27291F';
        blockSub.textContent = 'Complete companion identity and select an eligible villa.';
      } else if (!companionVerified) {
        accessText.textContent = 'Blocked · Waiting for companion identity completion.';
        noteVal.textContent = 'Blocked until companion verified';
        blockLabel.textContent = 'Access activation blocked';
        blockLabel.style.color = '#27291F';
        blockSub.textContent = 'Complete companion identity before assigning the villa.';
      } else {
        accessText.textContent = 'Blocked · Selected villa is currently blocked.';
        noteVal.textContent = 'Villa not assignable';
        blockLabel.textContent = 'Villa assignment blocked';
        blockLabel.style.color = '#A02020';
        blockSub.textContent = v.blockedReason;
      }
    }
  }

  function saveDraft() {
    showToast('Draft assignment saved for booking GHV-11842-26.');
  }

  function assignAndActivate() {
    var v = villaList[currentIdx];
    if (!companionVerified) {
      showToast('⚠️ Please complete companion identity verification first.');
      return;
    }
    if (!v.eligible) {
      showToast('⚠️ ' + v.blockedReason);
      return;
    }
    showToast('✓ Successfully assigned ' + v.name + ' to Amelia Hart! Key activated.');
  }

  function showToast(msg) {
    var t = document.createElement('div');
    t.className = 'va-toast';
    t.textContent = msg;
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
