<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Laundry Tickets - The Grand Haven">
  <title>${not empty msg['hk.ld.list.title'] ? msg['hk.ld.list.title'] : (isVi ? 'Dịch vụ Giặt là' : 'Laundry Service')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-10 a { text-decoration: none; display: block; }
    .metrics-grid-4 {
      display: grid !important;
      grid-template-columns: repeat(4, 1fr) !important;
      gap: 16px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .metric-card-box {
      background: #FFFFFF !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 10px !important;
      padding: 20px !important;
      display: flex !important;
      flex-direction: column !important;
      gap: 4px !important;
      cursor: pointer;
      transition: transform 0.15s ease, box-shadow 0.15s ease;
      user-select: none;
    }
    .metric-card-box:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(53, 100, 78, 0.12);
    }
    .hk-laundry-metric-active {
      outline: 2.5px solid #35644E !important;
      background: #F4F8F5 !important;
    }
    .metric-num {
      font-size: 28px !important;
      font-weight: 700 !important;
      color: #3B4034 !important;
      line-height: 1.1 !important;
    }
    .metric-lbl {
      font-size: 13px !important;
      color: #35644E !important;
      font-weight: 500 !important;
    }
    .ticket-table-wrap {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 10px;
      overflow: hidden;
      width: 100%;
      box-sizing: border-box;
    }
    .ticket-row-item {
      display: grid;
      grid-template-columns: 140px 140px 1.5fr 120px 130px 180px;
      align-items: center;
      padding: 16px 20px;
      border-bottom: 1px solid #F0ECE1;
      gap: 12px;
      font-size: 13px;
    }
    .ticket-header-row {
      background: #FAFAF8;
      font-size: 12px;
      color: #74756D;
      font-weight: 600;
      letter-spacing: 0.5px;
      border-bottom: 1.5px solid #DDD8CC;
    }
    .stay-picker-box {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 10px;
      padding: 20px;
      display: flex;
      flex-direction: column;
      gap: 14px;
    }
    .stay-chips {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }
    .stay-chip-btn {
      background: #FDFBF7;
      border: 1px solid #DDD8CC;
      border-radius: 8px;
      padding: 8px 16px;
      font-size: 13px;
      font-weight: 600;
      color: #27291F;
      text-decoration: none;
      display: inline-flex;
      align-items: center;
      gap: 8px;
      transition: all 0.15s ease;
    }
    .stay-chip-btn:hover {
      background: #3B4034;
      color: #F8F6EF;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="node-1">
  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-2">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-3">
      <p class="text-4"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-5"><span class="text-rgb-248-246-239">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}</span></p>
    </div>
    </a>
    <div class="workspace-6">
      <p class="text-7"><span class="text-rgb-248-246-239"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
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

  <!-- Workspace Area -->
  <div class="workspace-28">
    <!-- Top Bar with Language Dropdown -->
    <div class="top-bar-29">
      <p class="text-30"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-31">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>
    <div class="content-36">
      <div class="page-heading-37" style="display: flex; justify-content: space-between; align-items: flex-start; width: 100%;">
        <div class="title-block-45">
          <p class="text-46" style="margin: 0; font-size: 12px; letter-spacing: 1px; color: #74756D; text-transform: uppercase;">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</p>
          <h1 class="text-47" style="margin: 4px 0 0; font-size: 24px; font-weight: 700; color: #27291F;">${not empty msg['hk.ld.list.title'] ? msg['hk.ld.list.title'] : (isVi ? 'Dịch vụ Giặt là' : 'Laundry Service')}</h1>
        </div>
        <div>
          <c:choose>
            <c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
              <span style="background: #FEF3C7; color: #92400E; border: 1px solid #F59E0B; padding: 8px 14px; border-radius: 8px; font-weight: 600; font-size: 12.5px; display: inline-flex; align-items: center; gap: 6px;">
                ${isVi ? 'Chế độ Chỉ đọc (Bảo trì)' : 'Read-only (Maintenance)'}
              </span>
            </c:when>
            <c:otherwise>
              <%-- [ĐIỀU HƯỚNG] LINK tạo phiếu giặt là mới — GET /housekeeping/laundry/new
                   → Servlet xử lý   : RecordLaundryServlet.java doGet() dòng 64
                   → Sau khi bấm     : forward (RecordLaundryServlet.java dòng 127) tới /views/housekeeping/laundry-create.jsp
                   → Nghiệp vụ BR-06: Chuẩn bị form tạo phiếu giặt là cho các villa đang có khách
                   → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/laundry/new Status 200
              --%>
              <a href="${pageContext.request.contextPath}/housekeeping/laundry/new" style="text-decoration: none; background: #35644E; color: #FFFFFF; padding: 10px 18px; border-radius: 8px; font-weight: 600; font-size: 13px; display: inline-flex; align-items: center; gap: 8px;">
                ${not empty msg['hk.ld.list.btn_new'] ? msg['hk.ld.list.btn_new'] : (isVi ? '+ Phiếu giặt là mới' : '+ New Laundry Ticket')}
              </a>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <!-- Flash Messages -->
      <c:if test="${not empty param.delivered}">
        <div style="background: #EBF5EB; border: 1px solid #B8E0B8; color: #2E6038; padding: 12px 18px; border-radius: 8px; font-size: 14px; font-weight: 500;">
          ${isVi ? 'Phiếu giặt là #' : 'Laundry ticket #'}<c:out value="${param.delivered}"/>&nbsp;${isVi ? 'đã được xác nhận giao thành công cho khách tại villa.' : 'has been marked as Delivered to villa.'}
        </div>
      </c:if>
      <c:if test="${param.error eq 'no_active_stays'}">
        <div style="background: #FFF4E5; border: 1px solid #FFE0B2; color: #8A5A00; padding: 12px 18px; border-radius: 8px; font-size: 14px;">
          ${isVi ? 'Hiện không có villa nào đang có khách lưu trú để tạo phiếu giặt là.' : 'No occupied villas with open folios are currently available for laundry intake.'}
        </div>
      </c:if>

      <!-- 4 Top Metrics -->
      <div class="metrics-grid-4">
        <div class="metric-card-box" data-laundry-filter="PROCESSING" title="${isVi ? 'Nhấn để lọc đồ đang giặt' : 'Click to filter in washing'}">
          <span class="metric-num"><c:out value="${processingCount}"/></span>
          <span class="metric-lbl">${not empty msg['hk.ld.metric.washing'] ? msg['hk.ld.metric.washing'] : (isVi ? 'Đang giặt / Xử lý' : 'In washing / Processing')}</span>
        </div>
        <div class="metric-card-box" data-laundry-filter="DELIVERED" title="${isVi ? 'Nhấn để lọc đồ đã giao' : 'Click to filter delivered'}">
          <span class="metric-num"><c:out value="${deliveredCount}"/></span>
          <span class="metric-lbl">${not empty msg['hk.ld.metric.delivered'] ? msg['hk.ld.metric.delivered'] : (isVi ? 'Đã giao về villa' : 'Delivered to villa')}</span>
        </div>
        <div class="metric-card-box" data-laundry-filter="ALL" title="${isVi ? 'Nhấn để xem tất cả phiếu giặt là' : 'Click to view all tickets'}">
          <span class="metric-num"><c:out value="${totalGarments}"/></span>
          <span class="metric-lbl">${isVi ? 'Tổng số đồ giặt xử lý' : 'Total garments handled'}</span>
        </div>
        <div class="metric-card-box" data-laundry-filter="EXPRESS" title="${isVi ? 'Nhấn để lọc yêu cầu hỏa tốc' : 'Click to filter express requests'}">
          <span class="metric-num"><c:out value="${expressCount}"/></span>
          <span class="metric-lbl">${isVi ? 'Yêu cầu giặt hỏa tốc' : 'Express turnaround requests'}</span>
        </div>
      </div>

      <!-- Quick Room Intake Picker -->
      <c:if test="${not empty stays and sessionScope.staffRole ne 'MAINTENANCE_STAFF'}">
        <div class="stay-picker-box">
          <p style="margin: 0; font-size: 14px; font-weight: 600; color: #27291F;">${isVi ? 'Tiếp nhận nhanh theo phòng:' : 'Quick intake by active room:'}</p>
          <div class="stay-chips">
            <c:forEach var="s" items="${stays}">
              <a href="${pageContext.request.contextPath}/housekeeping/laundry/new?villaId=${s.villaId}" class="stay-chip-btn">
                <span>Villa <c:out value="${s.villaNumber}"/></span>
                <span style="font-size: 11px; opacity: 0.7;">(${isVi ? 'Lưu trú' : 'Stay'} #<c:out value="${s.roomBookingId}"/>)</span>
              </a>
            </c:forEach>
          </div>
        </div>
      </c:if>

      <!-- Filter Controls -->
      <div style="display: flex; gap: 8px; align-items: center;">
        <span style="font-size: 13px; font-weight: 600; color: #74756D; margin-right: 6px;">${isVi ? 'Lọc theo trạng thái:' : 'Filter status:'}</span>
        <a href="${pageContext.request.contextPath}/housekeeping/laundry?status=ALL" style="text-decoration:none; padding:6px 14px; border-radius:6px; font-size:12px; font-weight:600; ${currentStatus eq 'ALL' ? 'background:#35644E; color:#fff;' : 'background:#fff; color:#27291F; border:1px solid #DDD8CC;'}">
          ${isVi ? 'Tất cả' : 'All'}
        </a>
        <a href="${pageContext.request.contextPath}/housekeeping/laundry?status=PROCESSING" style="text-decoration:none; padding:6px 14px; border-radius:6px; font-size:12px; font-weight:600; ${currentStatus eq 'PROCESSING' ? 'background:#35644E; color:#fff;' : 'background:#fff; color:#27291F; border:1px solid #DDD8CC;'}">
          ${isVi ? 'Đang giặt' : 'Processing'}
        </a>
        <a href="${pageContext.request.contextPath}/housekeeping/laundry?status=DELIVERED" style="text-decoration:none; padding:6px 14px; border-radius:6px; font-size:12px; font-weight:600; ${currentStatus eq 'DELIVERED' ? 'background:#35644E; color:#fff;' : 'background:#fff; color:#27291F; border:1px solid #DDD8CC;'}">
          ${isVi ? 'Đã giao' : 'Delivered'}
        </a>
      </div>

      <!-- Active Metric Filter Banner -->
      <div id="hk-laundry-filter-banner" style="display: none; align-items: center; justify-content: space-between; padding: 10px 16px; background: #E7EFEA; border: 1px solid #35644E; border-radius: 8px; margin-bottom: 12px; font-size: 13px; color: #27291F;">
        <span style="font-weight: 500;">
          ${isVi ? 'Đang lọc theo thẻ:' : 'Filtered by:'}&nbsp;<strong id="hk-laundry-filter-label" style="color: #35644E;"></strong> · <span id="hk-laundry-filter-count"></span>&nbsp;${isVi ? 'phiếu' : 'tickets'}
        </span>
        <button type="button" onclick="clearLaundryFilter()" style="background: none; border: none; color: #B42318; font-weight: 700; cursor: pointer; font-size: 12px; padding: 4px 8px;">
          ${isVi ? 'Bỏ lọc thẻ' : 'Reset filter'}
        </button>
      </div>

      <!-- Ticket List Table -->
      <div class="ticket-table-wrap">
        <div class="ticket-row-item ticket-header-row">
          <div>${not empty msg['hk.ld.table.ticket'] ? msg['hk.ld.table.ticket'] : (isVi ? 'MÃ PHIẾU' : 'TICKET CODE')}</div>
          <div>${isVi ? 'VILLA' : 'VILLA'}</div>
          <div>${not empty msg['hk.ld.table.items'] ? msg['hk.ld.table.items'] : (isVi ? 'ĐỒ GIẶT & DỊCH VỤ' : 'ITEMS & SERVICE')}</div>
          <div>${not empty msg['hk.ld.table.sla'] ? msg['hk.ld.table.sla'] : (isVi ? 'THỜI HẠN GIAO' : 'TURNAROUND')}</div>
          <div>${not empty msg['hk.ld.table.status'] ? msg['hk.ld.table.status'] : (isVi ? 'TRẠNG THÁI' : 'STATUS')}</div>
          <div style="text-align: right;">${not empty msg['hk.ld.table.actions'] ? msg['hk.ld.table.actions'] : (isVi ? 'THAO TÁC' : 'ACTION')}</div>
        </div>

        <c:choose>
          <c:when test="${empty tickets}">
            <div style="padding: 40px; text-align: center; color: #74756D; font-size: 14px;">
              ${isVi ? 'Không tìm thấy phiếu giặt là nào.' : 'No laundry tickets found matching current filters.'}
            </div>
          </c:when>
          <c:otherwise>
            <c:forEach var="ticket" items="${tickets}">
              <div class="ticket-row-item hk-laundry-ticket-row" data-ticket-status="${ticket.status}" data-ticket-turnaround="${ticket.turnaround}">
                <div>
                  <strong style="color: #27291F; font-size: 13px;"><c:out value="${ticket.ticketCode}"/></strong>
                </div>
                <div>
                  <span style="color: #3B4034; font-weight: 600;">Villa <c:out value="${ticket.villaNumber}"/></span>
                </div>
                <div>
                  <span style="color: #27291F; font-weight: 500;"><c:out value="${ticket.itemCount}"/>&nbsp;${isVi ? 'món' : 'items'}</span>
                  <span style="color: #74756D;">· 
                    <c:choose>
                      <c:when test="${ticket.serviceType eq 'WASH_AND_FOLD'}">${isVi ? 'Giặt &amp; Gấp' : 'Wash &amp; Fold'}</c:when>
                      <c:when test="${ticket.serviceType eq 'DRY_CLEANING'}">${isVi ? 'Giặt khô cao cấp' : 'Premium Dry Cleaning'}</c:when>
                      <c:when test="${ticket.serviceType eq 'EXPRESS_ECO_STEAM'}">${isVi ? 'Hấp sinh thái Eco-Steam' : 'Express Eco-Steam'}</c:when>
                      <c:otherwise><c:out value="${ticket.serviceType}"/></c:otherwise>
                    </c:choose>
                  </span>
                </div>
                <div>
                  <span style="font-size: 12px; font-weight: 500; ${ticket.turnaround eq 'EXPRESS' ? 'color:#B42318; font-weight:600;' : 'color:#74756D;'}">
                    <c:choose>
                      <c:when test="${ticket.turnaround eq 'STANDARD'}">${isVi ? 'Tiêu chuẩn (24h)' : 'Standard (24h)'}</c:when>
                      <c:when test="${ticket.turnaround eq 'EXPRESS'}">${isVi ? 'Hỏa tốc (4h)' : 'Express (4h)'}</c:when>
                      <c:otherwise><c:out value="${ticket.turnaround}"/></c:otherwise>
                    </c:choose>
                  </span>
                </div>
                <div>
                  <span style="font-size: 12px; font-weight: 600; padding: 4px 10px; border-radius: 6px; ${ticket.status eq 'DELIVERED' ? 'background:#E7EFEA; color:#35644E;' : 'background:#FFF4E5; color:#8A5A00;'}">
                    <c:choose>
                      <c:when test="${ticket.status eq 'DELIVERED'}">${isVi ? 'Đã giao' : 'Delivered'}</c:when>
                      <c:when test="${ticket.status eq 'PROCESSING'}">${isVi ? 'Đang xử lý' : 'In Processing'}</c:when>
                      <c:otherwise><c:out value="${ticket.status}"/></c:otherwise>
                    </c:choose>
                  </span>
                </div>
                <div style="text-align: right; display: flex; justify-content: flex-end; gap: 8px;">
                  <c:url value="/housekeeping/laundry/confirmation" var="ticketUrl">
                    <c:param name="id" value="${ticket.laundryId}"/>
                  </c:url>
                  <a href="${ticketUrl}" style="text-decoration: none; padding: 6px 12px; font-size: 12px; font-weight: 600; border: 1px solid #DDD8CC; border-radius: 6px; color: #27291F; background: #fff;">
                    ${isVi ? 'Xem phiếu' : 'View'}
                  </a>
                  <c:if test="${ticket.status eq 'PROCESSING' and sessionScope.staffRole ne 'MAINTENANCE_STAFF'}">
                    <%-- [ĐIỀU HƯỚNG] FORM giao đồ giặt hoàn tất cho khách — POST /housekeeping/laundry/deliver
                         → Servlet xử lý   : RecordLaundryServlet.java doPost() dòng 156
                         → Sau khi gửi     : redirect (RecordLaundryServlet.java dòng 160) tới /housekeeping/laundry?delivered=<laundryId>
                         → Nghiệp vụ BR-06: Chuyển trạng thái phiếu từ PROCESSING sang DELIVERED (Đã giao khách)
                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/laundry/deliver Status 302, Response Headers > Location = /housekeeping/laundry?delivered=...
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/housekeeping/laundry/deliver" style="margin: 0;">
                      <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                      <input type="hidden" name="laundryId" value="${ticket.laundryId}">
                      <button type="submit" style="border: none; cursor: pointer; padding: 6px 14px; font-size: 12px; font-weight: 600; background: #35644E; color: #fff; border-radius: 6px;">
                        ${isVi ? 'Giao đồ' : 'Deliver'}
                      </button>
                    </form>
                  </c:if>
                </div>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>
        <div id="hk-laundry-empty-msg" style="display: none; padding: 40px; text-align: center; color: #74756D; font-size: 14px;">
          ${isVi ? 'Không tìm thấy phiếu giặt là nào thuộc nhóm này.' : 'No laundry tickets matching this filter.'}
        </div>
      </div>

    </div>
  </div>
</div>

<script>
(function() {
  var d = new Date();
  var opts = { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' };
  var formatted = d.toLocaleDateString(${isVi ? "'vi-VN'" : "'en-GB'"}, opts);
  document.querySelectorAll('[data-today]').forEach(function(el) {
    el.textContent = formatted;
  });

  // Laundry Metric Cards interactive filter
  var currentFilter = null;
  var cards = document.querySelectorAll('[data-laundry-filter]');
  var labels = {
    'PROCESSING': ${isVi ? "'Đang giặt / Xử lý'" : "'In washing / Processing'"},
    'DELIVERED': ${isVi ? "'Đã giao về villa'" : "'Delivered to villa'"},
    'ALL': ${isVi ? "'Tất cả đồ giặt'" : "'All garments'"},
    'EXPRESS': ${isVi ? "'Yêu cầu hỏa tốc'" : "'Express turnaround'"}
  };

  window.clearLaundryFilter = function() {
    currentFilter = null;
    cards.forEach(function(c) { c.classList.remove('hk-laundry-metric-active'); });
    var banner = document.getElementById('hk-laundry-filter-banner');
    if (banner) banner.style.display = 'none';
    var emptyMsg = document.getElementById('hk-laundry-empty-msg');
    if (emptyMsg) emptyMsg.style.display = 'none';
    document.querySelectorAll('.hk-laundry-ticket-row').forEach(function(row) {
      row.style.display = 'grid';
    });
  };

  cards.forEach(function(card) {
    card.addEventListener('click', function() {
      var filterType = this.getAttribute('data-laundry-filter');
      if (currentFilter === filterType) {
        clearLaundryFilter();
        return;
      }

      currentFilter = filterType;
      cards.forEach(function(c) { c.classList.remove('hk-laundry-metric-active'); });
      this.classList.add('hk-laundry-metric-active');

      var visibleCount = 0;
      var rows = document.querySelectorAll('.hk-laundry-ticket-row');
      rows.forEach(function(row) {
        var status = (row.getAttribute('data-ticket-status') || '').toUpperCase();
        var turnaround = (row.getAttribute('data-ticket-turnaround') || '').toUpperCase();

        var match = false;
        if (filterType === 'ALL') {
          match = true;
        } else if (filterType === 'PROCESSING') {
          match = status === 'PROCESSING';
        } else if (filterType === 'DELIVERED') {
          match = status === 'DELIVERED';
        } else if (filterType === 'EXPRESS') {
          match = turnaround === 'EXPRESS';
        }

        if (match) {
          row.style.display = 'grid';
          visibleCount++;
        } else {
          row.style.display = 'none';
        }
      });

      var banner = document.getElementById('hk-laundry-filter-banner');
      var labelEl = document.getElementById('hk-laundry-filter-label');
      var countEl = document.getElementById('hk-laundry-filter-count');
      var emptyMsg = document.getElementById('hk-laundry-empty-msg');

      if (banner && labelEl && countEl) {
        labelEl.textContent = labels[filterType] || filterType;
        countEl.textContent = visibleCount;
        banner.style.display = 'flex';
      }

      if (emptyMsg) {
        emptyMsg.style.display = (visibleCount === 0 && rows.length > 0) ? 'block' : 'none';
      }

      // Smooth scroll to table
      var tableWrap = document.querySelector('.ticket-table-wrap');
      if (tableWrap) {
        tableWrap.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    });
  });
})();
</script>
</body>
</html>
