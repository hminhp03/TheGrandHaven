<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Record Laundry Service - The Grand Haven">
  <title>${isVi ? 'Ghi nhận dịch vụ giặt là' : 'Record Laundry Service'} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css2?family=Lora:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/laundry-figma.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    body {
      margin: 0;
      padding: 0;
      background-color: #F5F2EA;
      font-family: var(--font-family-inter);
      -webkit-font-smoothing: antialiased;
    }
    a { text-decoration: none; color: inherit; }

    /* ── Sidebar active item ── */
    .navigation-links-10 a { display: block; width: 100%; }

    /* ── Two-column layout: left panel (forms) + right panel (summary) ── */
    .entry-and-review-86 {
      display: grid !important;
      grid-template-columns: 1.55fr 1fr !important;
      gap: 24px !important;
      width: 100% !important;
      box-sizing: border-box !important;
      align-items: start !important;
    }

    .laundry-entry-87 {
      display: flex !important;
      flex-direction: column !important;
      width: 100% !important;
      min-width: 0 !important;
    }

    /* ── White cards ── */
    .room-and-stay-lookup-49,
    .guest-laundry-items-88,
    .notes-and-condition-153,
    .node-166 {
      background: #FFFFFF !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 10px !important;
      padding: 22px !important;
      box-sizing: border-box !important;
    }
    .guest-laundry-items-88,
    .notes-and-condition-153 { margin-bottom: 20px !important; }

    /* ── Lookup row ── */
    .lookup-fields-55 {
      display: grid !important;
      grid-template-columns: repeat(4, 1fr) !important;
      gap: 14px !important;
      align-items: end !important;
      margin-bottom: 16px !important;
    }

    /* ── Matched stay bar ── */
    .matched-stay-76 {
      display: grid !important;
      grid-template-columns: repeat(3, 1fr) !important;
      gap: 16px !important;
      background: #FDFBF7 !important;
      border: 1px solid #EFEAE0 !important;
      border-radius: 8px !important;
      padding: 14px 18px !important;
    }

    /* ── Item table: 3 cols only (category | service type | qty) ── */
    .table-header-98,
    .laundry-item-row {
      display: grid !important;
      grid-template-columns: 2.2fr 1.2fr 1fr 36px !important;
      align-items: center !important;
      gap: 10px !important;
    }
    .table-header-98 {
      padding-bottom: 8px !important;
      border-bottom: 1.5px solid #DDD8CC !important;
      font-size: 11px !important;
      font-weight: 600 !important;
      letter-spacing: 0.5px !important;
      color: #74756D !important;
    }
    .laundry-item-row {
      padding: 11px 0 !important;
      border-bottom: 1px solid #F5F2EA !important;
    }
    .laundry-item-row:last-child { border-bottom: none !important; }

    /* ── Figma-style select ── */
    .figma-select-clean {
      width: 100% !important;
      background: transparent !important;
      border: none !important;
      outline: none !important;
      font-family: var(--font-family-inter) !important;
      font-size: 13px !important;
      font-weight: 500 !important;
      color: #27291F !important;
      cursor: pointer !important;
      -webkit-appearance: none !important;
      appearance: none !important;
    }
    .input-58, .input-64, .input-70,
    .item-select-wrapper, .srv-select-wrapper {
      display: flex !important;
      align-items: center !important;
      background: #FAFAF8 !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 6px !important;
      padding: 6px 10px !important;
      gap: 6px !important;
      position: relative !important;
      box-sizing: border-box !important;
    }
    .srv-select-wrapper { padding: 5px 8px !important; }

    /* ── Qty stepper ── */
    .qty-stepper {
      display: flex !important;
      align-items: center !important;
      background: #F5F2EA !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 6px !important;
      overflow: hidden !important;
    }
    .qty-btn {
      background: none !important;
      border: none !important;
      font-size: 15px !important;
      font-weight: 700 !important;
      color: #27291F !important;
      cursor: pointer !important;
      width: 28px !important;
      height: 28px !important;
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      flex-shrink: 0 !important;
    }
    .qty-btn:hover { background: #E8E4D8 !important; }
    .qty-num {
      width: 30px !important;
      text-align: center !important;
      border: none !important;
      background: transparent !important;
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #27291F !important;
      padding: 0 !important;
    }
    .qty-num::-webkit-inner-spin-button,
    .qty-num::-webkit-outer-spin-button { -webkit-appearance: none !important; }

    /* ── Remove row button ── */
    .remove-row-btn {
      background: none !important;
      border: none !important;
      cursor: pointer !important;
      padding: 4px !important;
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      border-radius: 4px !important;
      color: #A0998A !important;
      font-size: 15px !important;
    }
    .remove-row-btn:hover { background: #F0ECE1 !important; color: #B42318 !important; }

    /* ── Footer count ── */
    .item-count-149 {
      display: flex !important;
      justify-content: space-between !important;
      padding-top: 10px !important;
      font-size: 12px !important;
      color: #74756D !important;
    }

    /* ── Notes textarea ── */
    .notes-input-159, .notes-input-163 {
      background: #FAFAF8 !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 6px !important;
      padding: 10px 12px !important;
      margin-top: 6px !important;
    }
    .notes-textarea-clean {
      width: 100% !important;
      min-height: 60px !important;
      background: transparent !important;
      border: none !important;
      outline: none !important;
      resize: vertical !important;
      font-family: var(--font-family-inter) !important;
      font-size: 13px !important;
      color: #27291F !important;
      box-sizing: border-box !important;
    }
    .notes-textarea-clean::placeholder { color: #A09C90 !important; font-style: italic !important; }

    /* ── Right panel summary card (Forced flex-column & full width) ── */
    .node-166 {
      display: flex !important;
      flex-direction: column !important;
      gap: 16px !important;
      width: 100% !important;
      min-width: 0 !important;
      min-height: auto !important;
      background: #FFFFFF !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 10px !important;
      padding: 22px !important;
      box-sizing: border-box !important;
      position: sticky !important;
      top: 20px !important;
    }
    .node-166 > * {
      width: 100% !important;
      box-sizing: border-box !important;
    }

    .summary-lines {
      display: flex !important;
      flex-direction: column !important;
      gap: 6px !important;
      width: 100% !important;
    }
    .summary-line-item {
      display: flex !important;
      justify-content: space-between !important;
      align-items: center !important;
      font-size: 13px !important;
      color: #27291F !important;
      padding: 6px 0 !important;
      border-bottom: 1px solid #F5F2EA !important;
    }
    .summary-line-item:last-child { border-bottom: none !important; }
    .summary-badge-qty {
      font-weight: 700 !important;
      color: #35644E !important;
      background: #E7EFEA !important;
      border-radius: 4px !important;
      padding: 2px 8px !important;
      font-size: 12px !important;
    }
    .total-garment-count {
      font-size: 28px !important;
      font-weight: 700 !important;
      color: #27291F !important;
      letter-spacing: -0.5px !important;
      margin: 4px 0 0 0 !important;
    }
    .review-readiness-185 {
      display: flex !important;
      flex-direction: column !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .review-check-187, .review-check-191, .review-check-195 {
      display: flex !important;
      align-items: center !important;
      gap: 8px !important;
      font-size: 13px !important;
      color: #27291F !important;
      padding: 4px 0 !important;
    }

    /* ── Duplicate caution box ── */
    .node-199 {
      display: flex !important;
      flex-direction: column !important;
      width: 100% !important;
      box-sizing: border-box !important;
      background: #FDF7E7 !important;
      border: 1px solid #E8C96A !important;
      border-radius: 8px !important;
      padding: 14px 16px !important;
    }
    .caution-heading-200 {
      display: flex !important;
      align-items: center !important;
      gap: 8px !important;
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #8A5A00 !important;
      margin-bottom: 6px !important;
    }

    /* ── Confirmation checkbox ── */
    .staff-confirmation-206 {
      display: flex !important;
      flex-direction: row !important;
      align-items: flex-start !important;
      gap: 10px !important;
      cursor: pointer !important;
      user-select: none !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .node-207 {
      width: 16px !important;
      height: 16px !important;
      border: 2px solid #74756D !important;
      border-radius: 3px !important;
      flex-shrink: 0 !important;
      margin-top: 1px !important;
      position: relative !important;
      transition: background 0.15s, border-color 0.15s !important;
    }
    .node-207.checked {
      background: #35644E !important;
      border-color: #35644E !important;
    }
    .node-207.checked::after {
      content: '' !important;
      position: absolute !important;
      left: 3px !important;
      top: 0px !important;
      width: 5px !important;
      height: 9px !important;
      border: solid white !important;
      border-width: 0 2px 2px 0 !important;
      transform: rotate(45deg) !important;
    }

    /* ── Draft actions ── */
    .node-209 {
      display: flex !important;
      flex-direction: column !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .draft-actions-210 {
      display: flex !important;
      flex-direction: row !important;
      gap: 10px !important;
      width: 100% !important;
      box-sizing: border-box !important;
      margin-bottom: 10px !important;
    }
    .action-211, .action-213 {
      flex: 1 !important;
      text-align: center !important;
      padding: 9px 0 !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 6px !important;
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #27291F !important;
      cursor: pointer !important;
      background: #FAFAF8 !important;
    }
    .action-211:hover { background: #F0ECE1 !important; }
    .action-213:hover { background: #F0ECE1 !important; }

    /* ── Post button ── */
    .action-215 {
      width: 100% !important;
      text-align: center !important;
      padding: 11px 0 !important;
      border-radius: 8px !important;
      background: #E8EDE9 !important;
      font-size: 14px !important;
      font-weight: 700 !important;
      color: #74756D !important;
      cursor: not-allowed !important;
      transition: background 0.2s, color 0.2s !important;
      box-sizing: border-box !important;
    }
    .action-215.enabled {
      background: #35644E !important;
      color: #F8F6EF !important;
      cursor: pointer !important;
    }
    .action-215.enabled:hover { background: #2B5242 !important; }

    /* ── Field label ── */
    .field-label {
      font-size: 12px !important;
      color: #74756D !important;
      margin-bottom: 4px !important;
    }

    /* ── Add item button ── */
    .action-93 {
      display: flex !important;
      align-items: center !important;
      gap: 5px !important;
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #35644E !important;
      cursor: pointer !important;
      padding: 5px 10px !important;
      border-radius: 6px !important;
      border: 1px solid #C4D6C9 !important;
      background: #E8EDE9 !important;
    }
    .action-93:hover { background: #D8EBE1 !important; }

    /* ── Back button ── */
    .action-39 {
      display: inline-flex !important;
      align-items: center !important;
      gap: 6px !important;
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #35644E !important;
      background: #E8EDE9 !important;
      padding: 6px 14px !important;
      border-radius: 6px !important;
      cursor: pointer !important;
    }
    .action-39:hover { background: #D8EBE1 !important; }

    /* ── Flash banner ── */
    .flash-error {
      background: #FBEBEB !important;
      border: 1px solid #F0B8B8 !important;
      color: #B42318 !important;
      padding: 10px 16px !important;
      border-radius: 6px !important;
      font-size: 13px !important;
      margin-bottom: 12px !important;
    }

    /* ── Cursor helpers ── */
    .decrease-quantity-118, .increase-quantity-122,
    .trash-2-125, .staff-confirmation-206 { cursor: pointer !important; }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="node-1">
  <!-- ═══════════════════════════════════════ SIDEBAR ═══════════════════════════════════════ -->
  <div class="staff-navigation-2">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-3">
      <p class="text-4"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-5"><span class="text-rgb-248-246-239">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'VẬN HÀNH NHÂN VIÊN' : 'STAFF OPERATIONS')}</span></p>
    </div>
    </a>
    <div class="workspace-6">
      <p class="text-7"><span class="text-rgb-248-246-239"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${isVi ? 'KHÔNG GIAN BUỒNG PHÒNG' : 'HOUSEKEEPING WORKSPACE'}</c:otherwise></c:choose></span></p>
    </div>
    <div class="navigation-links-10">
      <a href="${pageContext.request.contextPath}/housekeeping/dashboard">
        <div class="navigation-item-11">
          <p class="text-12"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/tasks">
        <div class="navigation-item-13">
          <p class="text-14"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/minibar">
        <div class="navigation-item-15">
          <p class="text-16"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/laundry">
        <div class="navigation-item-17 hk-nav-active">
          <p class="text-18"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
        <div class="navigation-item-19">
          <p class="text-20"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-21">
      <p class="text-22"><span class="text-rgb-248-246-239">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-23"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-24"><span class="text-rgb-248-246-239"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-25">
      <p class="text-26"></p>
    </div>
  </div>

  <!-- ═══════════════════════════════════════ WORKSPACE ════════════════════════════════════ -->
  <div class="workspace-28">
    <div class="top-bar-29">
      <p class="text-30"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-31">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>

    <div class="content-36">
      <c:if test="${not empty param.error}">
        <div class="flash-error"><strong>Error:</strong> <c:out value="${param.error}"/></div>
      </c:if>

      <!-- Page heading -->
      <div class="page-heading-37">
        <div class="back-and-draft-state-38">
          <div class="action-39" onclick="window.location.href='${pageContext.request.contextPath}/housekeeping/laundry'">
            <div class="arrow-left-40">
              <img src="${pageContext.request.contextPath}/images/vector-41.svg" alt="back" width="12" />
            </div>
            <span>${isVi ? 'Quay lại danh sách giặt là' : 'Back to laundry service'}</span>
          </div>
        </div>
        <div class="title-block-45" style="margin-top:14px;">
          <p class="text-46" style="font-size:11px;letter-spacing:1px;color:#74756D;margin:0;">${isVi ? 'QUY TRÌNH BUỒNG PHÒNG' : 'HOUSEKEEPING OPERATIONS'}</p>
          <p class="text-47" style="font-size:24px;font-weight:700;color:#27291F;margin:4px 0 0;">${isVi ? 'Ghi nhận dịch vụ giặt là' : 'Record Laundry Service'}</p>
        </div>
      </div>

      <!-- ── Room & Stay Lookup ── -->
      <div class="room-and-stay-lookup-49">
        <div class="panel-header-50" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
          <p class="text-52" style="margin:0;font-size:15px;font-weight:600;color:#27291F;">${isVi ? 'Tra cứu phòng & kỳ lưu trú' : 'Room and stay lookup'}</p>
          <span style="font-size:11px;font-weight:600;color:#35644E;background:#E7EFEA;padding:3px 9px;border-radius:4px;">${isVi ? 'Đang mở (Folio mở)' : 'Open folio'}</span>
        </div>
        <div class="lookup-fields-55">
          <div class="field-56">
            <p class="field-label">${isVi ? 'Phòng / Biệt thự' : 'Room / villa'}</p>
            <div class="input-58">
              <select class="figma-select-clean" id="villaSelect"
                      onchange="window.location.href='${pageContext.request.contextPath}/housekeeping/laundry/new?villaId='+this.value">
                <c:forEach var="s" items="${stays}">
                  <option value="${s.villaId}" ${s.villaId eq page.stay.villaId ? 'selected' : ''}>
                    Villa <c:out value="${s.villaNumber}"/>
                  </option>
                </c:forEach>
                <c:if test="${empty stays}">
                  <option value="1">Tide Pavilion 07</option>
                </c:if>
              </select>
              <img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="11" style="flex-shrink:0;pointer-events:none;"/>
            </div>
          </div>
          <div class="field-62">
            <p class="field-label">${isVi ? 'Mã đặt phòng' : 'Booking reference'}</p>
            <div class="input-64" style="font-size:13px;font-weight:600;color:#27291F;">
              GHV-RB-<c:out value="${page.stay.roomBookingId}"/>
              <img src="${pageContext.request.contextPath}/images/vector-67.svg" alt="" width="13" style="margin-left:auto;flex-shrink:0;"/>
            </div>
          </div>
          <div class="field-68">
            <p class="field-label">${isVi ? 'Ngày dịch vụ' : 'Service date'}</p>
            <div class="input-70" style="font-size:13px;font-weight:500;color:#27291F;">
              <span data-today-short>23 Oct 2026</span>
              <img src="${pageContext.request.contextPath}/images/vector-73.svg" alt="" width="13" style="margin-left:auto;flex-shrink:0;"/>
            </div>
          </div>
          <div style="display:flex;align-items:flex-end;">
            <span style="font-size:12px;font-weight:600;color:#35644E;background:#E7EFEA;padding:7px 14px;border-radius:6px;white-space:nowrap;">${isVi ? 'Khớp kỳ lưu trú' : 'Matched stay'}</span>
          </div>
        </div>
        <div class="matched-stay-76">
          <div class="guest-77">
            <p style="margin:0 0 2px;font-size:10px;letter-spacing:0.6px;color:#74756D;">${isVi ? 'KHÁCH LƯU TRÚ' : 'MATCHED GUEST'}</p>
            <p style="margin:0;font-weight:600;color:#27291F;">${isVi ? 'Khách đang ở' : 'In-house Guest'}</p>
          </div>
          <div class="stay-80">
            <p style="margin:0 0 2px;font-size:10px;letter-spacing:0.6px;color:#74756D;">${isVi ? 'THỜI GIAN LƯU TRÚ' : 'STAY DATES'}</p>
            <p style="margin:0;font-weight:500;color:#27291F;">
              <c:choose>
                <c:when test="${not empty page.stay.checkInDate}">
                  <c:out value="${page.stay.checkInDate}"/> → <c:out value="${page.stay.checkOutDate}"/>
                </c:when>
                <c:otherwise>18 Oct → 23 Oct 2026</c:otherwise>
              </c:choose>
            </p>
          </div>
          <div class="date-validation-83">
            <p style="margin:0 0 2px;font-size:10px;letter-spacing:0.6px;color:#74756D;">${isVi ? 'NGÀY DỊCH VỤ' : 'SERVICE DATE'}</p>
            <p style="margin:0;font-weight:600;color:#35644E;">${isVi ? 'Hợp lệ trong kỳ lưu trú · Giờ resort' : 'Within guest stay · Island time'}</p>
          </div>
        </div>
      </div>

      <!-- ── Two-column section ── -->
      <div class="entry-and-review-86">
        <!-- LEFT: garment entry + notes -->
        <div class="laundry-entry-87">

          <!-- Garment items panel -->
          <div class="guest-laundry-items-88">
            <div class="panel-header-89" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
              <div>
                <p class="text-91" style="margin:0;font-size:15px;font-weight:600;color:#27291F;">${isVi ? 'Danh mục đồ giặt của khách' : 'Guest laundry items'}</p>
              </div>
              <div class="action-93" id="addItemBtn" onclick="addItemRow()" style="cursor:pointer;">
                <img src="${pageContext.request.contextPath}/images/vector-95.svg" alt="" width="11"/>
                <span>${isVi ? 'Thêm đồ giặt' : 'Add garment'}</span>
              </div>
            </div>

            <!-- Service type selector (one per ticket, not per line) -->
            <div style="display:flex;gap:12px;align-items:center;margin-bottom:14px;padding:12px;background:#FDFBF7;border:1px solid #EFEAE0;border-radius:8px;">
              <div style="flex:1;">
                <p class="field-label">${isVi ? 'Loại dịch vụ' : 'Service type'}</p>
                <div class="srv-select-wrapper">
                  <select class="figma-select-clean" id="serviceTypeSelect" name="serviceType" onchange="onServiceTypeChange()">
                    <option value="WASH_AND_FOLD" selected>${isVi ? 'Giặt & Gấp' : 'Wash & Fold'}</option>
                    <option value="DRY_CLEANING">${isVi ? 'Giặt khô cao cấp' : 'Dry Cleaning'}</option>
                    <option value="EXPRESS_ECO_STEAM">${isVi ? 'Hấp sinh thái siêu tốc' : 'Express Eco-Steam'}</option>
                  </select>
                  <img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="10" style="flex-shrink:0;pointer-events:none;"/>
                </div>
              </div>
              <div style="flex:1;">
                <p class="field-label">${isVi ? 'Thời gian hoàn thành' : 'Turnaround'}</p>
                <div class="srv-select-wrapper">
                  <select class="figma-select-clean" id="turnaroundSelect" name="turnaround" onchange="recalculate()">
                    <option value="STANDARD" selected>${isVi ? 'Tiêu chuẩn (24h)' : 'Standard'}</option>
                    <option value="EXPRESS">${isVi ? 'Hỏa tốc (4h)' : 'Express'}</option>
                  </select>
                  <img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="10" style="flex-shrink:0;pointer-events:none;"/>
                </div>
              </div>
            </div>

            <div class="item-table-97">
              <!-- Table header: 3 data columns + delete -->
              <div class="table-header-98">
                <span>${isVi ? 'DANH MỤC TRANG PHỤC' : 'GARMENT CATEGORY'}</span>
                <span></span><%-- service type col hidden --%>
                <span style="text-align:center;">${isVi ? 'SỐ LƯỢNG' : 'QTY'}</span>
                <span></span>
              </div>
              <!-- Item rows container -->
              <div id="itemsContainer">
                <!-- Row 1 default: Shirt / Top, qty 2 -->
                <div class="laundry-item-row" data-category="SHIRT_TOP" data-qty="2">
                  <div class="item-select-wrapper">
                    <select class="figma-select-clean item-cat-select" onchange="onCategoryChange(this)">
                      <option value="SHIRT_TOP" selected>${isVi ? 'Áo sơ mi / Áo phông / Polo (0.33× · Tiêu chuẩn)' : 'Shirt / Polo / T-shirt (0.33× · Standard)'}</option>
                      <option value="TROUSERS_JEANS">${isVi ? 'Quần tây / Quần jeans dài (0.43×)' : 'Trousers / Jeans (0.43×)'}</option>
                      <option value="SHORTS_SKIRT">${isVi ? 'Quần short / Chân váy (0.27×)' : 'Shorts / Skirt (0.27×)'}</option>
                      <option value="SUIT_BLAZER">${isVi ? 'Bộ Suit / Áo Vest / Blazer (0.8× · Đắt tiền)' : 'Suit / Blazer / Tuxedo (0.8× · Luxury)'}</option>
                      <option value="DRESS">${isVi ? 'Đầm dạ hội / Váy liền (0.6× · Cao cấp)' : 'Evening Dress / Gown (0.6× · Premium)'}</option>
                      <option value="SILK_DELICATES">${isVi ? 'Đồ lụa / Tơ tằm / Đồ mỏng cao cấp (0.83× · Đắt tiền)' : 'Silk & Delicates (0.83× · Luxury)'}</option>
                      <option value="OUTERWEAR">${isVi ? 'Áo khoác / Áo len / Măng tô (0.67× · Cao cấp)' : 'Jacket / Outerwear / Coat (0.67× · Premium)'}</option>
                      <option value="SLEEPWEAR">${isVi ? 'Đồ ngủ / Bộ Pijama lụa (0.33×)' : 'Sleepwear / Pajamas (0.33×)'}</option>
                      <option value="SWIMWEAR">${isVi ? 'Đồ bơi / Đồ tắm biển (0.33×)' : 'Swimwear / Beachwear (0.33×)'}</option>
                      <option value="UNDERWEAR_SOCKS">${isVi ? 'Đồ lót / Tất vớ (0.17× · Phổ thông)' : 'Underwear / Socks (0.17× · Basic)'}</option>
                      <option value="SPORTSWEAR">${isVi ? 'Trang phục thể thao / Đồ tập (0.33×)' : 'Activewear / Sportswear (0.33×)'}</option>
                      <option value="SCARF_TIE">${isVi ? 'Khăn choàng cổ / Cà vạt / Nơ (0.23×)' : 'Scarf / Tie / Bowtie (0.23×)'}</option>
                      <option value="TRADITIONAL_COSTUME">${isVi ? 'Áo dài truyền thống / Yukata (0.73× · Cao cấp)' : 'Traditional Costume (0.73× · Premium)'}</option>
                      <option value="BEDDING_LINEN">${isVi ? 'Ga trải giường / Khăn tắm cá nhân (0.5×)' : 'Linen & Bedding (0.5×)'}</option>
                      <option value="BABY_CHILD">${isVi ? 'Quần áo trẻ em / Em bé (0.2× · Phổ thông)' : 'Baby & Kids Wear (0.2× · Basic)'}</option>
                      <option value="OTHER">${isVi ? 'Trang phục & Đồ vải khác (0.33×)' : 'Other (0.33×)'}</option>
                    </select>
                    <img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="10" style="flex-shrink:0;pointer-events:none;"/>
                  </div>
                  <span></span><%-- empty middle col aligns with header --%>
                  <div class="qty-stepper">
                    <button type="button" class="qty-btn" onclick="changeQty(this,-1)">−</button>
                    <input type="number" class="qty-num qty-label" value="2" min="1" max="99" onchange="onQtyInputChange(this)"/>
                    <button type="button" class="qty-btn" onclick="changeQty(this,1)">+</button>
                  </div>
                  <button type="button" class="remove-row-btn" onclick="removeRow(this)" title="${isVi ? 'Xóa' : 'Remove'}" style="background: none; border: 1px solid #DDD8CC; border-radius: 4px; padding: 2px 8px; font-size: 11.5px; cursor: pointer; color: #B42318;">${isVi ? 'Xóa' : 'Remove'}</button>
                </div>
                <!-- Row 2 default: Dress, qty 1 -->
                <div class="laundry-item-row" data-category="DRESS" data-qty="1">
                  <div class="item-select-wrapper">
                    <select class="figma-select-clean item-cat-select" onchange="onCategoryChange(this)">
                      <option value="SHIRT_TOP">${isVi ? 'Áo sơ mi / Áo phông / Polo (0.33× · Tiêu chuẩn)' : 'Shirt / Polo / T-shirt (0.33× · Standard)'}</option>
                      <option value="TROUSERS_JEANS">${isVi ? 'Quần tây / Quần jeans dài (0.43×)' : 'Trousers / Jeans (0.43×)'}</option>
                      <option value="SHORTS_SKIRT">${isVi ? 'Quần short / Chân váy (0.27×)' : 'Shorts / Skirt (0.27×)'}</option>
                      <option value="SUIT_BLAZER">${isVi ? 'Bộ Suit / Áo Vest / Blazer (0.8× · Đắt tiền)' : 'Suit / Blazer / Tuxedo (0.8× · Luxury)'}</option>
                      <option value="DRESS" selected>${isVi ? 'Đầm dạ hội / Váy liền (0.6× · Cao cấp)' : 'Evening Dress / Gown (0.6× · Premium)'}</option>
                      <option value="SILK_DELICATES">${isVi ? 'Đồ lụa / Tơ tằm / Đồ mỏng cao cấp (0.83× · Đắt tiền)' : 'Silk & Delicates (0.83× · Luxury)'}</option>
                      <option value="OUTERWEAR">${isVi ? 'Áo khoác / Áo len / Măng tô (0.67× · Cao cấp)' : 'Jacket / Outerwear / Coat (0.67× · Premium)'}</option>
                      <option value="SLEEPWEAR">${isVi ? 'Đồ ngủ / Bộ Pijama lụa (0.33×)' : 'Sleepwear / Pajamas (0.33×)'}</option>
                      <option value="SWIMWEAR">${isVi ? 'Đồ bơi / Đồ tắm biển (0.33×)' : 'Swimwear / Beachwear (0.33×)'}</option>
                      <option value="UNDERWEAR_SOCKS">${isVi ? 'Đồ lót / Tất vớ (0.17× · Phổ thông)' : 'Underwear / Socks (0.17× · Basic)'}</option>
                      <option value="SPORTSWEAR">${isVi ? 'Trang phục thể thao / Đồ tập (0.33×)' : 'Activewear / Sportswear (0.33×)'}</option>
                      <option value="SCARF_TIE">${isVi ? 'Khăn choàng cổ / Cà vạt / Nơ (0.23×)' : 'Scarf / Tie / Bowtie (0.23×)'}</option>
                      <option value="TRADITIONAL_COSTUME">${isVi ? 'Áo dài truyền thống / Yukata (0.73× · Cao cấp)' : 'Traditional Costume (0.73× · Premium)'}</option>
                      <option value="BEDDING_LINEN">${isVi ? 'Ga trải giường / Khăn tắm cá nhân (0.5×)' : 'Linen & Bedding (0.5×)'}</option>
                      <option value="BABY_CHILD">${isVi ? 'Quần áo trẻ em / Em bé (0.2× · Phổ thông)' : 'Baby & Kids Wear (0.2× · Basic)'}</option>
                      <option value="OTHER">${isVi ? 'Trang phục & Đồ vải khác (0.33×)' : 'Other (0.33×)'}</option>
                    </select>
                    <img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="10" style="flex-shrink:0;pointer-events:none;"/>
                  </div>
                  <span></span>
                  <div class="qty-stepper">
                    <button type="button" class="qty-btn" onclick="changeQty(this,-1)">−</button>
                    <input type="number" class="qty-num qty-label" value="1" min="1" max="99" onchange="onQtyInputChange(this)"/>
                    <button type="button" class="qty-btn" onclick="changeQty(this,1)">+</button>
                  </div>
                  <button type="button" class="remove-row-btn" onclick="removeRow(this)" title="${isVi ? 'Xóa' : 'Remove'}" style="background: none; border: 1px solid #DDD8CC; border-radius: 4px; padding: 2px 8px; font-size: 11.5px; cursor: pointer; color: #B42318;">${isVi ? 'Xóa' : 'Remove'}</button>
                </div>
              </div>

              <div class="item-count-149" style="margin-top:10px;">
                <span id="footerCountText" style="font-weight:600;color:#27291F;">3&nbsp;${isVi ? 'món · 2 danh mục' : 'items · 2 categories'}</span>
                <span class="text-rgb-116-117-109">${isVi ? 'Chỉ ghi số lượng nguyên · tối thiểu 1' : 'Whole quantities only · minimum 1'}</span>
              </div>
            </div>
          </div>

          <!-- Notes & condition panel -->
          <div class="notes-and-condition-153">
            <p style="margin:0 0 12px;font-size:15px;font-weight:600;color:#27291F;">${isVi ? 'Ghi chú & Tình trạng đồ giặt' : 'Notes & condition'}</p>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:14px;">
              <div class="notes-field-157">
                <p class="field-label">${isVi ? 'Ghi chú dịch vụ (không bắt buộc)' : 'Service notes (optional)'}</p>
                <div class="notes-input-159">
                  <textarea class="notes-textarea-clean" id="serviceNotes" placeholder="${isVi ? 'Hướng dẫn xử lý đặc biệt (VD: không dùng nước xả)...' : 'Add handling instructions…'}"></textarea>
                </div>
              </div>
              <div class="notes-field-161">
                <p class="field-label">${isVi ? 'Tình trạng trước khi nhận (không bắt buộc)' : 'Item condition (optional)'}</p>
                <div class="notes-input-163">
                  <textarea class="notes-textarea-clean" id="itemCondition" placeholder="${isVi ? 'Ghi nhận vết ố, sờn, rách trước khi giặt...' : 'Record observed condition, if needed…'}"></textarea>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- RIGHT: item summary + actions -->
        <div class="node-166">
          <div class="panel-header-167" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
            <p style="margin:0;font-size:15px;font-weight:600;color:#27291F;">${isVi ? 'Tóm tắt phiếu giặt' : 'Item summary'}</p>
            <span style="font-size:11px;font-weight:600;color:#35644E;background:#E7EFEA;padding:3px 9px;border-radius:4px;">${isVi ? 'Phiếu mới' : 'New ticket'}</span>
          </div>

          <!-- Summary lines -->
          <div class="summary-lines" id="summaryLines">
            <div class="summary-line-item">
              <span>${isVi ? 'Áo sơ mi / Áo phông' : 'Shirt / Top'}</span>
              <span class="summary-badge-qty">×2</span>
            </div>
            <div class="summary-line-item">
              <span>${isVi ? 'Đầm dạ hội / Váy liền' : 'Dress'}</span>
              <span class="summary-badge-qty">×1</span>
            </div>
          </div>

          <!-- Total garment count -->
          <div style="margin-top:16px;padding:14px;background:#FDFBF7;border:1px solid #EFEAE0;border-radius:8px;">
            <p style="margin:0 0 2px;font-size:10px;letter-spacing:0.6px;color:#74756D;">${isVi ? 'TỔNG SỐ ĐỒ GIẶT' : 'TOTAL GARMENTS'}</p>
            <p class="total-garment-count" id="totalGarmentCount">3</p>
            <p style="margin:4px 0 0;font-size:11px;color:#74756D;">
              ${isVi ? 'món đang chọn cho' : 'items queued for'} <span id="srvTypeLabel">${isVi ? 'Giặt & Gấp' : 'Wash & Fold'}</span> · <span id="turnaroundLabel">${isVi ? 'Tiêu chuẩn (24h)' : 'Standard'}</span>
            </p>
          </div>

          <!-- Rate & Estimated Folio Charge -->
          <div style="margin-top:12px;padding:12px 14px;background:#F8F6EF;border:1px solid #DDD8CC;border-radius:8px;">
            <div style="display:flex;justify-content:space-between;align-items:center;font-size:12px;color:#74756D;margin-bottom:4px;">
              <span>${isVi ? 'Đơn giá cơ sở / món (Áo sơ mi):' : 'Base tariff / item (Shirt):'}</span>
              <span id="ratePerItem" style="font-weight:600;color:#27291F;">42,514 VNĐ</span>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;font-size:14px;font-weight:600;color:#27291F;border-top:1px dashed #DDD8CC;padding-top:6px;margin-top:6px;">
              <span>${isVi ? 'Ước tính phí (Folio):' : 'Estimated Folio Charge:'}</span>
              <span id="estimatedTotal" style="color:#35644E;font-size:16px;">162,326 VNĐ</span>
            </div>
          </div>

          <!-- Review readiness -->
          <div class="review-readiness-185" style="margin-top:16px;">
            <p style="margin:0 0 8px;font-size:13px;font-weight:600;color:#27291F;">${isVi ? 'Điều kiện sẵn sàng' : 'Review readiness'}</p>
            <div class="review-check-187">
              <img src="${pageContext.request.contextPath}/images/vector-189.svg" alt="" width="16"/>
              <span>${isVi ? 'Đã liên kết hồ sơ phòng mở' : 'Open folio selected'}</span>
            </div>
            <div class="review-check-191">
              <img src="${pageContext.request.contextPath}/images/vector-193.svg" alt="" width="16"/>
              <span>${isVi ? 'Ngày dịch vụ hợp lệ trong kỳ lưu trú' : 'Service date within stay'}</span>
            </div>
            <div class="review-check-195">
              <img src="${pageContext.request.contextPath}/images/vector-197.svg" alt="" width="16"/>
              <span id="readinessText">2 ${isVi ? 'danh mục · số lượng hợp lệ' : 'categories · quantities valid'}</span>
            </div>
          </div>

          <!-- Staff confirmation checkbox -->
          <div class="staff-confirmation-206" style="margin-top:20px;" onclick="toggleConfirmation()">
            <div class="node-207" id="confirmCheckbox"></div>
            <p class="text-208" style="margin:0;font-size:13px;color:#27291F;">${isVi ? 'Tôi đã kiểm tra kỹ số lượng đồ giặt và danh sách phiếu hiện tại.' : 'I reviewed the garment counts and existing laundry entries.'}</p>
          </div>

          <!-- Action buttons -->
          <c:choose>
            <c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
              <div style="background:#FEF3C7; border:1.5px solid #F59E0B; border-radius:8px; padding:14px; font-size:13px; color:#92400E; text-align:center; font-weight:600; margin-top:16px;">
                ${isVi ? 'Chế độ Chỉ đọc: Nhân viên bảo trì không có quyền tạo phiếu giặt là.' : 'Read-only: Maintenance staff cannot create laundry records.'}
              </div>
            </c:when>
            <c:otherwise>
              <div class="node-209" style="margin-top:18px;">
                <%-- [ĐIỀU HƯỚNG] NÚT "Lưu phiếu giặt là" — submitForm() gửi POST /housekeeping/laundry/new
                   → Form ẩn xử lý   : #laundryForm dòng 823
                   → Servlet xử lý   : RecordLaundryServlet.java doPost() dòng 147
                   → Sau khi gửi     : redirect (RecordLaundryServlet.java dòng 189) tới /housekeeping/laundry/confirmation?id=<ticketId>
                   → Nghiệp vụ BR-06: Tự động tính phí giặt theo bảng giá DB (nhân hệ số phụ thu Express nếu có) và hạch toán vào Folio
                   → Bảo mật         : MoneyParameterGuard chặn truyền giá tiền từ client, chống gian lận
                   → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/laundry/new Status 302, Response Headers > Location = /housekeeping/laundry/confirmation?id=...
              --%>
              <div class="action-215" id="saveBtn" onclick="submitForm()">
                  ${isVi ? 'Lưu phiếu giặt là' : 'Save laundry record'}
                </div>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <p class="text-218" style="font-size:11px;color:#A0998A;margin-top:8px;">
        ${isVi ? 'Người ghi nhận:' : 'Entered by'}
        <c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Elena Housekeeper'}"/>
        · <span data-today>23 Oct 2026</span>
      </p>
    </div>
  </div>
</div>

<!-- ═══ [ĐIỀU HƯỚNG] Hidden POST form gửi dữ liệu phiếu giặt là mới — POST /housekeeping/laundry/new
     → Servlet xử lý   : RecordLaundryServlet.java doPost() dòng 147
     → Sau khi tạo     : redirect (RecordLaundryServlet.java dòng 189) tới /housekeeping/laundry/confirmation?id=<ticketId>
     → Chứng minh      : F12 > Network (tick Preserve log), bấm lưu phiếu: thấy POST /housekeeping/laundry/new Status 302, Response Headers > Location = /housekeeping/laundry/confirmation?id=...
═══ -->
<form id="laundryForm" method="post"
      action="${pageContext.request.contextPath}/housekeeping/laundry/new"
      style="display:none;">
  <input type="hidden" name="_csrf"             value="${fn:escapeXml(_csrf)}"/>
  <input type="hidden" name="submissionId"      value="${page.submissionId}"/>
  <input type="hidden" name="villaId"           id="formVillaId" value="${page.stay.villaId}"/>
  <input type="hidden" name="serviceType"       id="formServiceType" value="WASH_AND_FOLD"/>
  <input type="hidden" name="turnaround"        id="formTurnaround" value="STANDARD"/>
  <input type="hidden" name="specialInstructions" id="formNotes" value=""/>
  <div id="hiddenLineFields"></div>
</form>

<script>
(function () {
  'use strict';

  /* ── State ── */
  var confirmed = false;

  /* ── DOM shortcuts ── */
  function qs(id) { return document.getElementById(id); }

  /* ── Init ── */
  document.addEventListener('DOMContentLoaded', function () { recalculate(); });

  /* ── Category change ── */
  window.onCategoryChange = function (sel) {
    var row = sel.closest('.laundry-item-row');
    row.setAttribute('data-category', sel.value);
    recalculate();
  };

  /* ── Qty stepper (Tối thiểu 1) ── */
  window.changeQty = function (btn, delta) {
    var row = btn.closest('.laundry-item-row');
    var inp = row.querySelector('.qty-label');
    var qty = Math.max(1, (parseInt(inp.value, 10) || 1) + delta);
    inp.value = qty;
    row.setAttribute('data-qty', qty);
    recalculate();
  };

  window.onQtyInputChange = function (inp) {
    var row = inp.closest('.laundry-item-row');
    var qty = Math.max(1, parseInt(inp.value, 10) || 1);
    inp.value = qty;
    row.setAttribute('data-qty', qty);
    recalculate();
  };

  /* ── Remove row ── */
  window.removeRow = function (btn) {
    var container = qs('itemsContainer');
    var rows = container.querySelectorAll('.laundry-item-row');
    if (rows.length <= 1) {
      alert('At least one garment category is required.');
      return;
    }
    btn.closest('.laundry-item-row').remove();
    recalculate();
  };

  /* ── Add row ── */
  window.addItemRow = function () {
    var container = qs('itemsContainer');
    var div = document.createElement('div');
    div.className = 'laundry-item-row';
    div.setAttribute('data-category', 'SHIRT_TOP');
    div.setAttribute('data-qty', '1');
    var isVi = ${isVi ? 'true' : 'false'};
    div.innerHTML =
      '<div class="item-select-wrapper">'
      + '<select class="figma-select-clean item-cat-select" onchange="onCategoryChange(this)">'
      + '<option value="SHIRT_TOP" selected>' + (isVi ? 'Áo sơ mi / Áo phông / Polo (0.33× · Tiêu chuẩn)' : 'Shirt / Polo / T-shirt (0.33× · Standard)') + '</option>'
      + '<option value="TROUSERS_JEANS">' + (isVi ? 'Quần tây / Quần jeans dài (0.43×)' : 'Trousers / Jeans (0.43×)') + '</option>'
      + '<option value="SHORTS_SKIRT">' + (isVi ? 'Quần short / Chân váy (0.27×)' : 'Shorts / Skirt (0.27×)') + '</option>'
      + '<option value="SUIT_BLAZER">' + (isVi ? 'Bộ Suit / Áo Vest / Blazer (0.8× · Đắt tiền)' : 'Suit / Blazer / Tuxedo (0.8× · Luxury)') + '</option>'
      + '<option value="DRESS">' + (isVi ? 'Đầm dạ hội / Váy liền (0.6× · Cao cấp)' : 'Evening Dress / Gown (0.6× · Premium)') + '</option>'
      + '<option value="SILK_DELICATES">' + (isVi ? 'Đồ lụa / Tơ tằm / Đồ mỏng cao cấp (0.83× · Đắt tiền)' : 'Silk & Delicates (0.83× · Luxury)') + '</option>'
      + '<option value="OUTERWEAR">' + (isVi ? 'Áo khoác / Áo len / Măng tô (0.67× · Cao cấp)' : 'Jacket / Outerwear / Coat (0.67× · Premium)') + '</option>'
      + '<option value="SLEEPWEAR">' + (isVi ? 'Đồ ngủ / Bộ Pijama lụa (0.33×)' : 'Sleepwear / Pajamas (0.33×)') + '</option>'
      + '<option value="SWIMWEAR">' + (isVi ? 'Đồ bơi / Đồ tắm biển (0.33×)' : 'Swimwear / Beachwear (0.33×)') + '</option>'
      + '<option value="UNDERWEAR_SOCKS">' + (isVi ? 'Đồ lót / Tất vớ (0.17× · Phổ thông)' : 'Underwear / Socks (0.17× · Basic)') + '</option>'
      + '<option value="SPORTSWEAR">' + (isVi ? 'Trang phục thể thao / Đồ tập (0.33×)' : 'Activewear / Sportswear (0.33×)') + '</option>'
      + '<option value="SCARF_TIE">' + (isVi ? 'Khăn choàng cổ / Cà vạt / Nơ (0.23×)' : 'Scarf / Tie / Bowtie (0.23×)') + '</option>'
      + '<option value="TRADITIONAL_COSTUME">' + (isVi ? 'Áo dài truyền thống / Yukata (0.73× · Cao cấp)' : 'Traditional Costume (0.73× · Premium)') + '</option>'
      + '<option value="BEDDING_LINEN">' + (isVi ? 'Ga trải giường / Khăn tắm cá nhân (0.5×)' : 'Linen & Bedding (0.5×)') + '</option>'
      + '<option value="BABY_CHILD">' + (isVi ? 'Quần áo trẻ em / Em bé (0.2× · Phổ thông)' : 'Baby & Kids Wear (0.2× · Basic)') + '</option>'
      + '<option value="OTHER">' + (isVi ? 'Trang phục & Đồ vải khác (0.33×)' : 'Other (0.33×)') + '</option>'
      + '</select>'
      + '<img src="${pageContext.request.contextPath}/images/vector-61.svg" alt="" width="10" style="flex-shrink:0;pointer-events:none;"/>'
      + '</div>'
      + '<span></span>'
      + '<div class="qty-stepper">'
      + '<button type="button" class="qty-btn" onclick="changeQty(this,-1)">−</button>'
      + '<input type="number" class="qty-num qty-label" value="1" min="1" max="99" onchange="onQtyInputChange(this)"/>'
      + '<button type="button" class="qty-btn" onclick="changeQty(this,1)">+</button>'
      + '</div>'
      + '<button type="button" class="remove-row-btn" onclick="removeRow(this)" title="' + (isVi ? 'Xóa' : 'Remove') + '" style="background: none; border: 1px solid #DDD8CC; border-radius: 4px; padding: 2px 8px; font-size: 11.5px; cursor: pointer; color: #B42318;">' + (isVi ? 'Xóa' : 'Remove') + '</button>';
    container.appendChild(div);
    recalculate();
  };

  /* ── Tariff Table ── */
  var TARIFF_MAP = {
    'WASH_AND_FOLD': { 'STANDARD': 128830, 'EXPRESS': 193245 },
    'DRY_CLEANING': { 'STANDARD': 257660, 'EXPRESS': 386490 },
    'EXPRESS_ECO_STEAM': { 'STANDARD': 206128, 'EXPRESS': 309192 }
  };

  /* ── Category Multipliers: đồ càng đắt tiền/cao cấp thì giá càng cao ── */
  var CATEGORY_MULTIPLIER = {
    'UNDERWEAR_SOCKS': 0.17,
    'BABY_CHILD': 0.20,
    'SCARF_TIE': 0.23,
    'SHORTS_SKIRT': 0.27,
    'SHIRT_TOP': 0.33,
    'SPORTSWEAR': 0.33,
    'SWIMWEAR': 0.33,
    'SLEEPWEAR': 0.33,
    'OTHER': 0.33,
    'TROUSERS_JEANS': 0.43,
    'TROUSERS_SKIRT': 0.43,
    'BEDDING_LINEN': 0.50,
    'DRESS': 0.60,
    'OUTERWEAR': 0.67,
    'TRADITIONAL_COSTUME': 0.73,
    'SUIT_BLAZER': 0.80,
    'SILK_DELICATES': 0.83
  };

  /* ── Service type label update ── */
  window.onServiceTypeChange = function () {
    var sel = qs('serviceTypeSelect');
    qs('srvTypeLabel').textContent = sel.options[sel.selectedIndex].text;
    recalculate();
  };

  /* ── Recalculate summary ── */
  function recalculate() {
    var container = qs('itemsContainer');
    var rows = container.querySelectorAll('.laundry-item-row');
    var totalItems = 0;
    var summaryHtml = '';
    var validCats = 0;
    var isVi = ${isVi ? 'true' : 'false'};

    var turnaroundSel = qs('turnaroundSelect');
    qs('turnaroundLabel').textContent = turnaroundSel.options[turnaroundSel.selectedIndex].text;

    /* Calculate pricing */
    var srvType = qs('serviceTypeSelect') ? qs('serviceTypeSelect').value : 'WASH_AND_FOLD';
    var turnaround = turnaroundSel ? turnaroundSel.value : 'STANDARD';
    var baseRate = (TARIFF_MAP[srvType] && TARIFF_MAP[srvType][turnaround]) || 128830;
    var estTotal = 0;

    rows.forEach(function (row) {
      var catSel = row.querySelector('.item-cat-select');
      var catVal = catSel ? catSel.value : (row.getAttribute('data-category') || 'SHIRT_TOP');
      var label = catSel ? catSel.options[catSel.selectedIndex].text : '';
      var qty = Math.max(1, parseInt(row.getAttribute('data-qty') || '1', 10));
      var mult = CATEGORY_MULTIPLIER[catVal] || 1.0;
      var itemRate = Math.round(baseRate * mult);
      var lineSubtotal = itemRate * qty;
      estTotal += lineSubtotal;
      totalItems += qty;
      validCats++;
      summaryHtml +=
        '<div class="summary-line-item">'
        + '<div>'
        + '<span>' + label + '</span>'
        + '<span style="font-size:11.5px;color:#74756D;display:block;">' + itemRate.toLocaleString('en-US') + ' VNĐ / ' + (isVi ? 'món' : 'item') + '</span>'
        + '</div>'
        + '<span class="summary-badge-qty">×' + qty + ' = ' + lineSubtotal.toLocaleString('en-US') + ' VNĐ</span>'
        + '</div>';
    });

    qs('summaryLines').innerHTML = summaryHtml
      || '<p style="font-size:13px;color:#A0998A;">' + (isVi ? 'Chưa có món nào được chọn.' : 'No items entered yet.') + '</p>';
    qs('totalGarmentCount').textContent = totalItems;
    qs('footerCountText').textContent = totalItems + (isVi ? ' món · ' : ' items · ') + rows.length + (isVi ? ' danh mục' : ' categories');
    qs('readinessText').textContent = validCats + (isVi ? ' danh mục · số lượng hợp lệ' : ' categories · quantities valid');

    if (qs('ratePerItem')) {
      var shirtRate = Math.round(baseRate * (CATEGORY_MULTIPLIER['SHIRT_TOP'] || 0.33));
      qs('ratePerItem').textContent = shirtRate.toLocaleString('en-US') + ' VNĐ';
    }
    if (qs('estimatedTotal')) { qs('estimatedTotal').textContent = estTotal.toLocaleString('en-US') + ' VNĐ'; }
  }

  /* ── Confirmation toggle ── */
  window.toggleConfirmation = function () {
    confirmed = !confirmed;
    var box = qs('confirmCheckbox');
    var btn = qs('saveBtn');
    if (confirmed) {
      box.classList.add('checked');
      btn.classList.add('enabled');
    } else {
      box.classList.remove('checked');
      btn.classList.remove('enabled');
    }
  };

  /* ── Reset form / Clear entered items ── */
  window.clearDraft = function () {
    if (!confirm('${isVi ? "Xác nhận đặt lại số lượng đồ giặt về mặc định (tối thiểu 1)?" : "Reset and set all laundry quantities to default (minimum 1)?"}')) { return; }
    var rows = qs('itemsContainer').querySelectorAll('.laundry-item-row');
    rows.forEach(function (row) {
      var inp = row.querySelector('.qty-label');
      if (inp) inp.value = 1;
      row.setAttribute('data-qty', '1');
    });
    if (qs('serviceNotes')) qs('serviceNotes').value = '';
    if (qs('itemCondition')) qs('itemCondition').value = '';
    recalculate();
  };

  /* ── Submit form ── */
  window.submitForm = function () {
    if (!confirmed) {
      alert(${isVi ? "'Vui lòng đánh dấu vào ô xác nhận trước khi lưu phiếu.'" : "'Please tick the confirmation checkbox before saving.'"});
      return;
    }
    var container = qs('itemsContainer');
    var rows = container.querySelectorAll('.laundry-item-row');
    var hiddenDiv = qs('hiddenLineFields');
    hiddenDiv.innerHTML = '';

    var totalSelected = 0;
    rows.forEach(function (row) {
      var cat = row.getAttribute('data-category');
      var qty = parseInt(row.getAttribute('data-qty') || '0', 10);
      if (qty > 0) {
        totalSelected += qty;
        var ci = document.createElement('input');
        ci.type = 'hidden'; ci.name = 'category'; ci.value = cat;
        hiddenDiv.appendChild(ci);
        var qi = document.createElement('input');
        qi.type = 'hidden'; qi.name = 'quantity'; qi.value = qty;
        hiddenDiv.appendChild(qi);
      }
    });

    if (totalSelected === 0) {
      alert(${isVi ? "'Vui lòng nhập số lượng cho ít nhất một món đồ trước khi lưu.'" : "'Please enter at least one garment before saving.'"});
      return;
    }

    /* Service type + turnaround */
    if (qs('villaSelect')) {
      qs('formVillaId').value = qs('villaSelect').value;
    }
    qs('formServiceType').value = qs('serviceTypeSelect').value;
    qs('formTurnaround').value  = qs('turnaroundSelect').value;

    /* Combine notes */
    var notes = qs('serviceNotes').value.trim();
    var cond  = qs('itemCondition').value.trim();
    if (cond) { notes = notes ? notes + ' | Condition: ' + cond : 'Condition: ' + cond; }
    qs('formNotes').value = notes;

    qs('laundryForm').submit();
  };

  (function() {
    var d = new Date();
    var opts = { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' };
    var formatted = d.toLocaleDateString(${isVi ? "'vi-VN'" : "'en-GB'"}, opts);
    document.querySelectorAll('[data-today]').forEach(function(el) {
      el.textContent = formatted;
    });
  })();
})();
</script>
</body>
</html>
