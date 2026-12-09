<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Housekeeping Maintenance Reports - The Grand Haven">
  <title>${not empty msg['hk.maint.title'] ? msg['hk.maint.title'] : (isVi ? 'Báo cáo sự cố bảo trì' : 'Maintenance Reports')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3278 a { text-decoration: none; display: block; }
    .metrics-3312 {
      display: flex !important;
      flex-direction: row !important;
      gap: 14px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .metric-card-3313, .metric-card-3316, .metric-card-3319, .metric-card-3322 {
      flex: 1 !important;
      box-sizing: border-box !important;
      cursor: pointer;
      transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.15s ease;
      user-select: none;
      border: 1px solid transparent;
    }
    .metric-card-3313:hover, .metric-card-3316:hover, .metric-card-3319:hover, .metric-card-3322:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(53, 100, 78, 0.14);
      border-color: #35644E !important;
    }
    .metric-card-3313:active, .metric-card-3316:active, .metric-card-3319:active, .metric-card-3322:active {
      transform: translateY(0);
    }
    .hk-maint-metric-active {
      outline: 2.5px solid #35644E !important;
      background: #F4F8F5 !important;
    }
    .workspace-panels-3325 {
      display: flex !important;
      flex-direction: column !important;
      gap: 18px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .report-form-panel-3326, .node-3378, .node-3426, .laundry-service-3499 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .rows-3436, .rows-3509 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .issue-row-3437 {
      width: 100% !important;
      box-sizing: border-box !important;
      cursor: pointer;
    }
    .issue-row-active {
      background: #F4F8F5 !important;
      border-left: 4px solid #35644E !important;
    }
    .hk-evidence-dropzone {
  cursor: pointer !important;
  transition: border-color 0.2s ease, background-color 0.2s ease, box-shadow 0.2s ease;
  width: 100%;
  box-sizing: border-box;
}
.hk-evidence-dropzone:hover {
  border-color: #35644E !important;
  background-color: #F0F4F1 !important;
}
.hk-evidence-dropzone.dragover {
  border: 2px dashed #35644E !important;
  background-color: #E8EDE9 !important;
  box-shadow: 0 0 0 4px rgba(53, 100, 78, 0.15) !important;
}
@keyframes hkSpin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
.hk-btn-clean {
      background: none;
      border: none;
      padding: 0;
      font-family: inherit;
      font-size: inherit;
      font-weight: inherit;
      color: inherit;
      cursor: pointer;
    }
    .action-3310 a, .action-3432 a, .action-3434 a, .action-3445 a, .action-3455 a, .action-3505 a, .action-3507 a {
      text-decoration: none;
      color: inherit;
      display: block;
    }
    .hk-custom-select, .hk-custom-input, .hk-custom-textarea {
      width: 100%;
      border: 1px solid #DDD8CC;
      border-radius: 6px;
      padding: 8px 12px;
      font-family: inherit;
      font-size: 13.5px;
      color: #27291F;
      background: #FAFAF8;
      box-sizing: border-box;
    }
    .hk-custom-select:focus, .hk-custom-input:focus, .hk-custom-textarea:focus {
      outline: none;
      border-color: #35644E;
      background: #FFFFFF;
    }
    .sev-pill {
      cursor: pointer;
      user-select: none;
      padding: 6px 14px;
      border-radius: 6px;
      border: 1px solid #DDD8CC;
      background: #FAFAF8;
      font-size: 13px;
      font-weight: 600;
      display: inline-flex;
      align-items: center;
      gap: 6px;
    }
    .sev-pill.active {
      background: #35644E;
      color: #FFFFFF;
      border-color: #35644E;
    }
    .sev-pill.active span {
      color: #FFFFFF !important;
    }
    .lock-pill {
      cursor: pointer;
      user-select: none;
      padding: 10px 16px;
      border-radius: 8px;
      font-size: 13px;
      font-weight: 600;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      transition: all 0.2s ease;
      background: #FAFAF8;
      border: 1px solid #DDD8CC;
      color: #74756D;
    }
    .lock-pill:hover {
      border-color: #A8A29E;
    }
    .lock-pill.active-none {
      background: #35644E;
      border-color: #35644E;
      color: #FFFFFF !important;
      box-shadow: 0 1px 3px rgba(0,0,0,0.1);
    }
    .lock-pill.active-none span {
      color: #FFFFFF !important;
      font-weight: 700;
    }
    .lock-pill.active-oos {
      background: #FEF0C7;
      border-color: #FEDF89;
      color: #8A5A00 !important;
      box-shadow: 0 1px 3px rgba(0,0,0,0.06);
    }
    .lock-pill.active-oos span {
      color: #8A5A00 !important;
      font-weight: 700;
    }
    .lock-pill.active-ooo {
      background: #FEE4E2;
      border-color: #FECDCA;
      color: #B42318 !important;
      box-shadow: 0 1px 3px rgba(0,0,0,0.06);
    }
    .lock-pill.active-ooo span {
      color: #B42318 !important;
      font-weight: 700;
    }
    .maint-history-table {
      width: 100%;
      border-collapse: collapse;
      font-size: 13px;
    }
    .maint-history-table th {
      background: #EFECE4;
      color: #74756D;
      font-size: 11px;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      padding: 14px 16px;
      text-align: left;
      border-bottom: 1.5px solid #DDD8CC;
    }
    .maint-history-table td {
      padding: 16px;
      border-bottom: 1px solid #EFECE4;
      vertical-align: top;
      color: #27291F;
    }
    .maint-history-table tr:hover td {
      background-color: #FAFAF8;
    }
    .badge-cleared {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      padding: 4px 10px;
      background: #EBF5F0;
      border: 1px solid #35644E;
      color: #1B3C2B;
      border-radius: 6px;
      font-weight: 700;
      font-size: 12px;
      white-space: nowrap;
    }
    .repair-note-box {
      margin-top: 6px;
      padding: 8px 12px;
      background: #F4F8F5;
      border-left: 3px solid #35644E;
      border-radius: 4px;
      font-size: 12.5px;
      color: #1B3C2B;
      line-height: 1.4;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<c:set var="isMaintStaffUser" value="${isMaintenanceStaff or isMaintStaff or housekeepingActor.maintenance or sessionScope.staffRole eq 'MAINTENANCE_STAFF' or sessionScope.role eq 'MAINTENANCE' or sessionScope.role eq 'Maintenance Staff'}" />
<div class="node-3269">

  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-3270">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-3271">
      <p class="text-3272"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3273"><span class="text-white">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}</span></p>
    </div>
    </a>
    <div class="workspace-3274">
      <p class="text-3275"><span class="text-white"><c:choose><c:when test="${isMaintStaffUser}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
    </div>
    <div class="navigation-links-3278">
      <c:choose>
        <c:when test="${isMaintStaffUser}">
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
            <div class="navigation-item-3287 hk-nav-active">
              <p class="text-3288"><span class="text-rgb-248-246-239">${isVi ? 'Quản lý Bảo trì' : 'Maintenance Reports'}</span></p>
            </div>
          </a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/housekeeping/dashboard">
            <div class="navigation-item-3279">
              <p class="text-3280"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
            </div>
          </a>
          <a href="${pageContext.request.contextPath}/housekeeping/tasks">
            <div class="navigation-item-3281">
              <p class="text-3282"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}</span></p>
            </div>
          </a>
          <c:if test="${sessionScope.role ne 'RECEPTIONIST'}">
            <a href="${pageContext.request.contextPath}/housekeeping/minibar">
              <div class="navigation-item-3283">
                <p class="text-3284"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}</span></p>
              </div>
            </a>
            <a href="${pageContext.request.contextPath}/housekeeping/laundry">
              <div class="navigation-item-3285">
                <p class="text-3286"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}</span></p>
              </div>
            </a>
          </c:if>
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
            <div class="navigation-item-3287 hk-nav-active">
              <p class="text-3288"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
            </div>
          </a>
        </c:otherwise>
      </c:choose>
    </div>
    <div class="shift-context-3289">
      <p class="text-3290"><span class="text-white">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-3291"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3292"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-3293">
      <p class="text-3294"></p>
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-3296">
    <!-- Top Bar with Segmented Pill Language Switch -->
    <div class="top-bar-3297">
      <p class="text-3298"><span class="text-rgb-116-117-109"><c:choose><c:when test="${isMaintStaffUser}">${isVi ? 'Grand Haven / Quản lý Bảo trì' : 'Grand Haven / Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</c:otherwise></c:choose></span></p>
      <div class="header-controls-3299">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>

    <!-- Content Area matching Figma 43 -->
    <div class="content-3304">

      <!-- Flash Notification Banners -->
      <c:if test="${not empty param.created}">
        <div style="background: #EBF5F0; border: 1.5px solid #35644E; color: #1B3C2B; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; display: flex; align-items: center; gap: 10px; width: 100%; box-sizing: border-box;">
          <span>
            <c:choose>
              <c:when test="${isVi}">Báo cáo sự cố <strong>#MR-<c:out value="${param.created}"/></strong> đã được tạo thành công! Khóa bảo vệ: <strong><c:out value="${param.lockOutcome}"/></strong>.</c:when>
              <c:otherwise>Maintenance report <strong>#MR-<c:out value="${param.created}"/></strong> created successfully! Applied lock: <strong><c:out value="${param.lockOutcome}"/></strong>.</c:otherwise>
            </c:choose>
          </span>
        </div>
      </c:if>
      <c:if test="${not empty param.updated}">
        <div style="background: #EBF5F0; border: 1.5px solid #35644E; color: #1B3C2B; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; display: flex; align-items: center; gap: 10px; width: 100%; box-sizing: border-box;">
          <span>
            <c:choose>
              <c:when test="${isVi}">Sự cố <strong>#MR-<c:out value="${param.updated}"/></strong> đã được xử lý và gỡ khóa villa thành công! Tác vụ dọn phòng đã được tự động kích hoạt.</c:when>
              <c:otherwise>Incident <strong>#MR-<c:out value="${param.updated}"/></strong> resolved and villa lock released successfully! Cleaning task generated.</c:otherwise>
            </c:choose>
          </span>
        </div>
      </c:if>

      <!-- Page Heading -->
      <div class="page-heading-3305">
        <div class="heading-copy-3306">
          <p class="text-3307"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</span></p>
          <p class="text-3308"><span class="text-rgb-39-41-31">
            <c:choose>
              <c:when test="${maintenanceHistory}">
                ${isVi ? 'Lịch sử các sự cố đã khắc phục' : 'Resolved Maintenance History'}
              </c:when>
              <c:otherwise>
                ${not empty msg['hk.maint.title'] ? msg['hk.maint.title'] : (isVi ? 'Báo cáo sự cố bảo trì' : 'Maintenance Reports')}
              </c:otherwise>
            </c:choose>
          </span></p>
        </div>
        <div class="action-3310" style="background: transparent; padding: 0;">
          <div style="display: inline-flex; gap: 8px; align-items: center; background: #EDEAE1; padding: 4px; border-radius: 8px; border: 1px solid #DDD8CC;">
            <a href="${pageContext.request.contextPath}/housekeeping/maintenance" 
               style="text-decoration: none; padding: 8px 16px; border-radius: 6px; font-size: 13px; font-weight: 600; display: inline-flex; align-items: center; gap: 7px; ${!maintenanceHistory ? 'background: #27291F; color: #FFFFFF; box-shadow: 0 1px 3px rgba(0,0,0,0.15);' : 'background: transparent; color: #4C4A38;'}">
              <span>${isVi ? 'Hàng đợi cần sửa' : 'Open Reports'}</span>
              <span style="background: ${!maintenanceHistory ? '#35644E' : '#DDD8CC'}; color: ${!maintenanceHistory ? '#FFFFFF' : '#4C4A38'}; padding: 1px 7px; border-radius: 10px; font-size: 11px; font-weight: 700;">
                <c:out value="${openCount}"/>
              </span>
            </a>
            <a href="${pageContext.request.contextPath}/housekeeping/maintenance?resolved=true" 
               style="text-decoration: none; padding: 8px 16px; border-radius: 6px; font-size: 13px; font-weight: 600; display: inline-flex; align-items: center; gap: 7px; ${maintenanceHistory ? 'background: #35644E; color: #FFFFFF; box-shadow: 0 1px 3px rgba(0,0,0,0.15);' : 'background: transparent; color: #4C4A38;'}">
              <span>${isVi ? 'Lịch sử đã sửa' : 'Resolved History'}</span>
              <span style="background: ${maintenanceHistory ? '#1B3C2B' : '#DDD8CC'}; color: ${maintenanceHistory ? '#FFFFFF' : '#4C4A38'}; padding: 1px 7px; border-radius: 10px; font-size: 11px; font-weight: 700;">
                <c:out value="${resolvedCount}"/>
              </span>
            </a>
          </div>
        </div>
      </div>

      <!-- Metrics -->
      <c:choose>
        <c:when test="${maintenanceHistory}">
          <div class="metrics-3312">
            <div class="metric-card-3313" onclick="scrollToResolvedHistory()" title="${isVi ? 'Nhấn để cuộn xem bảng chi tiết các sự cố đã khắc phục bên dưới' : 'Click to view resolved records table below'}">
              <p class="text-3314"><span class="text-rgb-76-74-56"><c:out value="${resolvedCount}"/>&nbsp;${isVi ? 'đã khắc phục' : 'resolved'}</span></p>
              <p class="text-3315"><span class="text-rgb-53-100-78">${isVi ? 'Hoàn tất sửa chữa & gỡ khóa (7 ngày) ↓' : 'Repairs completed in last 7 days ↓'}</span></p>
            </div>
            <div class="metric-card-3316" onclick="window.location.href='${pageContext.request.contextPath}/housekeeping/maintenance'" title="${isVi ? 'Nhấn để chuyển sang xem danh sách sự cố đang mở cần sửa' : 'Click to view open reports awaiting repair'}">
              <p class="text-3317"><span class="text-rgb-76-74-56"><c:out value="${openCount}"/>&nbsp;${isVi ? 'đang mở' : 'open reports'}</span></p>
              <p class="text-3318"><span class="text-rgb-53-100-78">${isVi ? 'Sự cố tồn đọng đang chờ kỹ thuật →' : 'Pending incidents awaiting repair →'}</span></p>
            </div>
            <div class="metric-card-3319" onclick="scrollToClearedRooms()" title="${isVi ? 'Nhấn để xem các villa đã được gỡ khóa và phục hồi trạng thái đón khách' : 'Click to view rooms released back to inventory'}">
              <p class="text-3320"><span class="text-rgb-76-74-56">${isVi ? 'Đã gỡ khóa' : 'Cleared'}</span></p>
              <p class="text-3321"><span class="text-rgb-53-100-78">${isVi ? 'Phòng đã sẵn sàng phục vụ đón khách ↓' : 'Rooms released back to inventory ↓'}</span></p>
            </div>
            <div class="metric-card-3322" onclick="scrollToAuditTrail()" title="${isVi ? 'Nhấn để xem chi tiết lưu vết kiểm toán: người sửa, giờ sửa và biên bản' : 'Click to inspect full audit trail'}">
              <p class="text-3323"><span class="text-rgb-76-74-56">100%</span></p>
              <p class="text-3324"><span class="text-rgb-53-100-78">${isVi ? 'Lưu vết lịch sử đầy đủ theo quy định ↓' : 'Audit compliance verified ↓'}</span></p>
            </div>
          </div>
        </c:when>
        <c:otherwise>
          <div class="metrics-3312">
            <div class="metric-card-3313" data-maint-filter="OPEN" title="${isVi ? 'Nhấn để lọc tất cả sự cố đang mở' : 'Click to filter open reports'}">
              <p class="text-3314"><span class="text-rgb-76-74-56"><c:out value="${openCount}"/>&nbsp;${isVi ? 'đang mở' : 'open'}</span></p>
              <p class="text-3315"><span class="text-rgb-53-100-78">${not empty msg['hk.maint.metric.open_desc'] ? msg['hk.maint.metric.open_desc'] : (isVi ? 'Tổng số sự cố chưa khắc phục' : 'Active maintenance reports')}</span></p>
            </div>
            <div class="metric-card-3316" data-maint-filter="URGENT" title="${isVi ? 'Nhấn để lọc sự cố khẩn cấp' : 'Click to filter urgent incidents'}">
              <p class="text-3317"><span class="text-rgb-76-74-56"><c:out value="${urgentCount}"/>&nbsp;${isVi ? 'khẩn cấp' : 'urgent'}</span></p>
              <p class="text-3318"><span class="text-rgb-53-100-78">${not empty msg['hk.maint.metric.urgent_desc'] ? msg['hk.maint.metric.urgent_desc'] : (isVi ? 'Ưu tiên cao & khẩn cấp' : 'Priority 1 and 2 incidents')}</span></p>
            </div>
            <div class="metric-card-3319" data-maint-filter="LOCKED" title="${isVi ? 'Nhấn để lọc các villa bị khóa bảo trì' : 'Click to filter locked villas'}">
              <p class="text-3320"><span class="text-rgb-76-74-56"><c:out value="${lockedCount}"/>&nbsp;${isVi ? 'khóa villa' : 'locked'}</span></p>
              <p class="text-3321"><span class="text-rgb-180-35-24" style="font-weight: 600;">${isVi ? 'Villa tạm khóa bảo trì' : 'Villas under maintenance lock'}</span></p>
            </div>
            <div class="metric-card-3322" data-maint-filter="NOLOCK" title="${isVi ? 'Nhấn để lọc sự cố nhẹ (không khóa villa)' : 'Click to filter minor issues (no villa lock)'}">
              <p class="text-3323"><span class="text-rgb-76-74-56"><c:out value="${noLockCount}"/>&nbsp;${isVi ? 'không khóa' : 'no lock'}</span></p>
              <p class="text-3324"><span class="text-rgb-53-100-78">${isVi ? 'Sự cố nhẹ · Đón khách bình thường' : 'Same-day assignment allowed'}</span></p>
            </div>
            <div class="metric-card-3313" onclick="window.location.href='${pageContext.request.contextPath}/housekeeping/maintenance?resolved=true'" style="cursor: pointer;" title="${isVi ? 'Nhấn để xem lịch sử các sự cố đã khắc phục' : 'Click to view resolved maintenance records'}">
              <p class="text-3314"><span style="color: #35644E;"><c:out value="${resolvedCount}"/>&nbsp;${isVi ? 'đã khắc phục' : 'resolved'}</span></p>
              <p class="text-3315"><span class="text-rgb-53-100-78">${isVi ? 'Xem lịch sử sửa chữa →' : 'View resolved history →'}</span></p>
            </div>
          </div>
        </c:otherwise>
      </c:choose>

      <!-- 100% Figma Workspace Panels -->
      <div class="workspace-panels-3325">
        <c:choose>
          <c:when test="${maintenanceHistory}">
            <!-- Dedicated Resolved Maintenance History View -->
            <div id="resolvedHistoryPanel" class="report-form-panel-3326" style="width: 100%; max-width: 100%; box-sizing: border-box;">
              <div class="panel-header-3327" style="border-bottom: 1.5px solid #DDD8CC; padding-bottom: 14px; margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                <div class="title-block-3328">
                  <p class="text-3329" style="margin: 0;"><span class="text-rgb-39-41-31" style="font-size: 18px; font-weight: 700;">${isVi ? 'Lịch sử các báo cáo sự cố đã khắc phục' : 'Resolved Maintenance History'}</span></p>
                </div>
                <div style="display: flex; gap: 10px; align-items: center;">
                  <span style="background: #EBF5F0; border: 1px solid #35644E; color: #1B3C2B; padding: 6px 14px; border-radius: 6px; font-size: 13px; font-weight: 600;">
                    ${isVi ? 'Tổng số:' : 'Total:'}&nbsp;<c:out value="${resolvedCount}"/>&nbsp;${isVi ? 'bản ghi' : 'records'}
                  </span>
                  <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration: none; padding: 7px 14px; background: #27291F; color: #FFFFFF; border-radius: 6px; font-size: 13px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;">
                    ${isVi ? '← Xem sự cố đang mở' : '← View open reports'}
                  </a>
                </div>
              </div>

              <!-- Content: empty or table -->
              <c:choose>
                <c:when test="${empty resolvedTickets}">
                  <div style="padding: 48px 24px; text-align: center; background: #FAFAF8; border: 1px dashed #DDD8CC; border-radius: 10px; margin: 20px 0;">
                    <p style="font-size: 16px; font-weight: 700; color: #27291F; margin: 0 0 16px 0;">
                      ${isVi ? 'Chưa có sự cố nào được khắc phục trong 7 ngày qua' : 'No resolved maintenance records found in the last 7 days'}
                    </p>
                    <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="display: inline-block; padding: 9px 20px; background: #35644E; color: #FFFFFF; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600;">
                      ${isVi ? 'Quay lại Báo cáo sự cố đang mở' : 'Return to Open Incidents'}
                    </a>
                  </div>
                </c:when>
                <c:otherwise>
                  <div style="overflow-x: auto; width: 100%; border: 1px solid #DDD8CC; border-radius: 8px; background: #FFFFFF; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
                    <table class="maint-history-table">
                      <thead>
                        <tr>
                          <th style="width: 130px;">${isVi ? 'Phòng nào' : 'Villa / Room'}</th>
                          <th>${isVi ? 'Sửa cái gì (Hạng mục & Ghi chú)' : 'Equipment & Repair Details'}</th>
                          <th style="width: 190px;">${isVi ? 'Ai là người sửa' : 'Resolved by'}</th>
                          <th style="width: 180px;">${isVi ? 'Sửa lúc nào' : 'Resolved at'}</th>
                          <th style="width: 140px; text-align: center;">${isVi ? 'Trạng thái' : 'Status'}</th>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="t" items="${resolvedTickets}">
                          <tr>
                            <!-- 1. Phòng nào -->
                            <td>
                              <div style="font-weight: 700; color: #27291F; font-size: 14px;">
                                Villa <c:out value="${t.villaNumber}"/>
                              </div>
                              <div style="font-size: 11.5px; color: #8C887B; margin-top: 3px;">
                                #MR-<c:out value="${t.reportId}"/>
                              </div>
                            </td>

                            <!-- 2. Sửa cái gì -->
                            <td>
                              <div style="font-weight: 600; color: #1B3C2B; font-size: 13.5px;">
                                <c:choose><c:when test="${isVi and (t.equipmentName eq 'Bathroom faucet' or fn:toLowerCase(t.equipmentName) eq 'bathroom faucet')}">Vòi nước phòng tắm</c:when><c:when test="${isVi and (t.equipmentName eq 'Bedside lamp' or fn:toLowerCase(t.equipmentName) eq 'bedside lamp')}">Đèn đầu giường</c:when><c:when test="${isVi and (t.equipmentName eq 'Air conditioning unit' or fn:toLowerCase(t.equipmentName) eq 'air conditioning unit')}">Hệ thống điều hòa</c:when><c:when test="${isVi and (t.equipmentName eq 'Pool pump' or fn:toLowerCase(t.equipmentName) eq 'pool pump')}">Máy bơm hồ bơi</c:when><c:when test="${isVi and (t.equipmentName eq 'Shower door' or fn:toLowerCase(t.equipmentName) eq 'shower door')}">Cửa phòng tắm kính</c:when><c:when test="${isVi and (t.equipmentName eq 'Water heater' or fn:toLowerCase(t.equipmentName) eq 'water heater')}">Bình nóng lạnh</c:when><c:when test="${isVi and (t.equipmentName eq 'Terrace latch' or fn:toLowerCase(t.equipmentName) eq 'terrace latch')}">Chốt cửa ban công</c:when><c:otherwise><c:out value="${t.equipmentName}"/></c:otherwise></c:choose>
                              </div>
                              <c:if test="${not empty t.description}">
                                <c:choose>
                                  <c:when test="${fn:contains(t.description, '[Ảnh đính kèm: ')}">
                                    <c:set var="maintDescFull" value="${t.description}"/>
                                    <c:set var="maintDescText" value="${fn:substringBefore(maintDescFull, '[Ảnh đính kèm: ')}"/>
                                    <c:set var="maintImgPart" value="${fn:substringAfter(maintDescFull, '[Ảnh đính kèm: ')}"/>
                                    <c:set var="maintImgUrl" value="${fn:substringBefore(maintImgPart, ']')}"/>
                                    <c:set var="maintDescClean" value="${empty maintDescText ? maintDescFull : maintDescText}"/>
                                    <div style="font-size: 12.5px; color: #74756D; margin-top: 4px; line-height: 1.4;">
                                      <span style="font-weight: 500;">${isVi ? 'Hiện trạng:' : 'Issue:'}</span>
                                      <c:choose>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Dripping faucet in the guest bathroom.'}">Vòi nước rò rỉ liên tục trong phòng tắm của khách.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Bedside lamp flickers (guest in villa, to be fixed after check-out).'}">Đèn đầu giường bị chớp nháy (villa đang có khách, xử lý sau khi trả phòng).</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Air conditioning stops cooling after about 20 minutes. Technician called.'}">Điều hòa tự ngắt lạnh sau khoảng 20 phút hoạt động. Đã gọi kỹ thuật tới kiểm tra.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Private pool pump makes a grinding noise and loses pressure.'}">Máy bơm hồ bơi riêng phát tiếng ồn lạ và bị tụt áp lực nước.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Shower door seal is loose and leaks onto the floor.'}">Gioăng cửa phòng tắm bị hở, làm nước tràn ra sàn phòng.</c:when>
                                        <c:otherwise><c:out value="${maintDescClean}"/></c:otherwise>
                                      </c:choose>
                                    </div>
                                    <c:if test="${not empty maintImgUrl}">
                                      <div style="margin-top: 6px;">
                                        <a href="${pageContext.request.contextPath}/${maintImgUrl}" target="_blank" style="display: inline-flex; align-items: center; gap: 5px; padding: 3px 8px; font-size: 11.5px; font-weight: 600; color: #35644E; background: #E8EDE9; border: 1px solid #C4D6CB; border-radius: 4px; text-decoration: none;">
                                          ${isVi ? 'Xem ảnh bằng chứng' : 'View photo'} ↗
                                        </a>
                                      </div>
                                    </c:if>
                                  </c:when>
                                  <c:otherwise>
                                    <c:set var="maintDescClean" value="${t.description}"/>
                                    <div style="font-size: 12.5px; color: #74756D; margin-top: 4px; line-height: 1.4;">
                                      <span style="font-weight: 500;">${isVi ? 'Hiện trạng:' : 'Issue:'}</span>
                                      <c:choose>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Dripping faucet in the guest bathroom.'}">Vòi nước rò rỉ liên tục trong phòng tắm của khách.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Bedside lamp flickers (guest in villa, to be fixed after check-out).'}">Đèn đầu giường bị chớp nháy (villa đang có khách, xử lý sau khi trả phòng).</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Air conditioning stops cooling after about 20 minutes. Technician called.'}">Điều hòa tự ngắt lạnh sau khoảng 20 phút hoạt động. Đã gọi kỹ thuật tới kiểm tra.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Private pool pump makes a grinding noise and loses pressure.'}">Máy bơm hồ bơi riêng phát tiếng ồn lạ và bị tụt áp lực nước.</c:when>
                                        <c:when test="${isVi and fn:trim(maintDescClean) eq 'Shower door seal is loose and leaks onto the floor.'}">Gioăng cửa phòng tắm bị hở, làm nước tràn ra sàn phòng.</c:when>
                                        <c:otherwise><c:out value="${maintDescClean}"/></c:otherwise>
                                      </c:choose>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                              </c:if>
                              <c:if test="${not empty t.resolutionNote}">
                                <div class="repair-note-box">
                                  <strong>${isVi ? 'Biên bản sửa chữa:' : 'Repair note:'}</strong>&nbsp;
                                  <c:choose>
                                    <c:when test="${isVi and fn:trim(t.resolutionNote) eq 'Replaced the pump motor and ran it for 2 hours without fault.'}">Đã thay thế động cơ bơm mới và chạy thử tải trong 2 giờ hoạt động ổn định.</c:when>
                                    <c:when test="${isVi and fn:trim(t.resolutionNote) eq 'Re-sealed the door and checked for leaks.'}">Đã gia cố lại gioăng silicon chống thấm và kiểm tra kín nước.</c:when>
                                    <c:otherwise><c:out value="${t.resolutionNote}"/></c:otherwise>
                                  </c:choose>
                                </div>
                              </c:if>
                            </td>

                            <!-- 3. Ai là người sửa -->
                            <td>
                              <div style="font-weight: 600; color: #27291F;">
                                <c:out value="${not empty t.resolverName ? t.resolverName : (isVi ? 'Đội Kỹ thuật bảo trì' : 'Engineering team')}"/>
                              </div>
                              <c:if test="${not empty t.reporterName}">
                                <div style="font-size: 11.5px; color: #8C887B; margin-top: 3px;">
                                  ${isVi ? 'Người báo:' : 'Reported by:'}&nbsp;<c:out value="${t.reporterName}"/>
                                </div>
                              </c:if>
                            </td>

                            <!-- 4. Sửa lúc nào -->
                            <td>
                              <div style="font-weight: 600; color: #27291F; font-size: 13px;">
                                <c:out value="${t.formattedResolvedAt}"/>
                              </div>
                              <c:if test="${not empty t.formattedReportedAt}">
                                <div style="font-size: 11.5px; color: #8C887B; margin-top: 3px;">
                                  ${isVi ? 'Báo lúc:' : 'Reported:'}&nbsp;<c:out value="${t.formattedReportedAt}"/>
                                </div>
                              </c:if>
                            </td>

                            <!-- 5. Trạng thái -->
                            <td style="text-align: center;">
                              <span class="badge-cleared">
                                ${isVi ? 'Đã gỡ khóa' : 'Cleared'}
                              </span>
                              <div style="font-size: 11px; color: #74756D; margin-top: 4px;">
                                ${isVi ? 'Sẵn sàng đón khách' : 'Back in service'}
                              </div>
                            </td>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
          </c:when>
          <c:otherwise>
            <!-- Panel 1: New Maintenance Report Form (Only for Housekeeper / Manager) -->
            <c:if test="${not isMaintStaffUser}">
            <div class="report-form-panel-3326">
              <div class="panel-header-3327">
            <div class="title-block-3328">
              <p class="text-3329"><span class="text-rgb-39-41-31">${not empty msg['hk.maint.form.title'] ? msg['hk.maint.form.title'] : (isVi ? 'Báo cáo sự cố mới' : 'New maintenance report')}</span></p>
            </div>
          </div>

          <%-- [ĐIỀU HƯỚNG] FORM tạo báo cáo sự cố bảo trì mới — POST /housekeeping/maintenance
               → Servlet xử lý   : ReportMaintenanceServlet.java doPost() dòng 242
               → Sau khi gửi     : redirect (ReportMaintenanceServlet.java dòng 271) tới /housekeeping/maintenance?created=<id>&reportId=<id>&lockOutcome=...
               → Nghiệp vụ BR-09: Khởi tạo phiếu sự cố và phân tích tác động khóa villa (OOS/OOO)
               → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/maintenance Status 302, Response Headers > Location = /housekeeping/maintenance?created=...
          --%>
          <form method="post" action="${pageContext.request.contextPath}/housekeeping/maintenance" id="maintenanceReportForm" class="form-3333">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">

            <!-- Villa Location -->
            <div class="field-3334">
              <p class="text-3335"><span class="text-rgb-116-117-109">${not empty msg['hk.maint.form.villa_label'] ? msg['hk.maint.form.villa_label'] : (isVi ? 'Villa / Vị trí' : 'Villa / location')}</span></p>
              <div class="frame-3336" style="padding: 0; background: transparent; border: none;">
                <c:choose>
                  <c:when test="${not empty form}">
                    <input type="hidden" name="villaId" value="${form.villaId}">
                    <p class="text-3337" style="margin: 0; padding: 10px 14px; background: #FAFAF8; border: 1px solid #DDD8CC; border-radius: 6px;">
                      <span class="text-rgb-39-41-31">Villa <c:out value="${form.villaNumber}"/> · <c:out value="${form.categoryName}"/> (<c:out value="${form.frontDeskStatus}"/>)</span>
                    </p>
                  </c:when>
                  <c:otherwise>
                    <select name="villaId" class="hk-custom-select" required>
                      <option value="">${not empty msg['hk.maint.form.villa_select'] ? msg['hk.maint.form.villa_select'] : (isVi ? 'Chọn căn villa sự cố…' : 'Select villa location…')}</option>
                      <c:forEach var="v" items="${villas}">
                        <option value="${v.villaId}">Villa <c:out value="${v.villaNumber}"/> · <c:out value="${v.categoryName}"/> (<c:out value="${v.frontDeskStatus}"/>)</option>
                      </c:forEach>
                    </select>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>

            <!-- Issue Type / Equipment -->
            <div class="field-3338">
              <p class="text-3339"><span class="text-rgb-116-117-109">${not empty msg['hk.maint.form.equip_label'] ? msg['hk.maint.form.equip_label'] : (isVi ? 'Hạng mục hư hại' : 'Issue type')}</span></p>
              <div class="frame-3340" style="padding: 0; background: transparent; border: none;">
                <input type="text" name="equipmentName" placeholder="${not empty msg['hk.maint.form.equip_placeholder'] ? msg['hk.maint.form.equip_placeholder'] : (isVi ? 'Ví dụ: Điều hòa, Ống nước, Khóa cửa ban công, Đèn trần…' : 'e.g. HVAC / air conditioning, Plumbing, Terrace latch…')}" class="hk-custom-input" maxlength="150" minlength="2" required>
              </div>
            </div>

            <!-- Description -->
            <div class="field-3342">
              <p class="text-3343"><span class="text-rgb-116-117-109">${not empty msg['hk.maint.form.desc_label'] ? msg['hk.maint.form.desc_label'] : (isVi ? 'Mô tả chi tiết' : 'Description')}</span></p>
              <div class="frame-3344" style="padding: 0; background: transparent; border: none;">
                <textarea name="description" rows="3" placeholder="${not empty msg['hk.maint.form.desc_placeholder'] ? msg['hk.maint.form.desc_placeholder'] : (isVi ? 'Mô tả hiện trạng hư hại và tình trạng thiết bị…' : 'Describe the observed issue and operational condition…')}" maxlength="2000" minlength="5" class="hk-custom-textarea" required></textarea>
              </div>
            </div>

            <!-- Severity Pills -->
            <div class="field-3346">
              <p class="text-3347"><span class="text-rgb-116-117-109">${not empty msg['hk.maint.form.sev_label'] ? msg['hk.maint.form.sev_label'] : (isVi ? 'Mức độ nghiêm trọng' : 'Severity')}</span></p>
              <div class="frame-3348" style="display: flex; gap: 8px;">
                <label class="sev-pill active" id="pill-minor">
                  <input type="radio" name="severity" value="MINOR" checked onchange="updateLockImpact('MINOR')" style="display: none;">
                  <span class="text-rgb-39-41-31">${not empty msg['hk.maint.form.sev_minor'] ? msg['hk.maint.form.sev_minor'] : (isVi ? 'Thấp' : 'Low')}</span>
                </label>
                <label class="sev-pill" id="pill-major">
                  <input type="radio" name="severity" value="MAJOR" onchange="updateLockImpact('MAJOR')" style="display: none;">
                  <span class="text-rgb-39-41-31">${not empty msg['hk.maint.form.sev_major'] ? msg['hk.maint.form.sev_major'] : (isVi ? 'Trung bình' : 'Medium')}</span>
                </label>
                <label class="sev-pill" id="pill-critical">
                  <input type="radio" name="severity" value="CRITICAL" onchange="updateLockImpact('CRITICAL')" style="display: none;">
                  <span class="text-rgb-180-35-24">${not empty msg['hk.maint.form.sev_crit'] ? msg['hk.maint.form.sev_crit'] : (isVi ? 'Khẩn cấp' : 'Urgent')}</span>
                </label>
              </div>
            </div>

            <!-- Optional photo / evidence -->
            <div class="field-3357">
              <p class="text-3358"><span class="text-rgb-116-117-109">${isVi ? 'Hình ảnh / bằng chứng hư hại (Tùy chọn)' : 'Optional photo / evidence'}</span></p>

              <!-- Hidden input for file selection & uploaded server path -->
              <input type="file" id="evidenceFileInput" accept="image/jpeg,image/png,image/webp,image/gif" style="display: none;" onchange="handleEvidenceFileSelect(this)">
              <input type="hidden" name="evidenceImagePath" id="input-evidence-image-path" value="">

              <!-- Interactive Dropzone Box -->
              <div class="frame-3359 hk-evidence-dropzone" id="evidenceDropzone" onclick="triggerEvidenceUpload()" ondragover="handleEvidenceDragOver(event)" ondragleave="handleEvidenceDragLeave(event)" ondrop="handleEvidenceDrop(event)">
                <!-- Empty State -->
                <div id="evidenceEmptyState" style="display: flex; align-items: center; gap: 14px; width: 100%;">
                  <div style="flex: 1;">
                    <p class="text-3360" style="margin: 0; font-weight: 600; color: #27291F;">
                      <span>${isVi ? 'Nhấp để chọn ảnh hoặc kéo thả vào đây' : 'Click to select photo or drag & drop'}</span>
                    </p>
                    <p class="text-3361" style="margin: 3px 0 0 0; font-size: 12px; color: #74756D;">
                      <span>${isVi ? 'Hỗ trợ ảnh JPG, PNG, WEBP tối đa 10MB để hỗ trợ đội kỹ thuật kiểm tra.' : 'JPG, PNG, WEBP up to 10MB to assist engineering team.'}</span>
                    </p>
                  </div>
                  <button type="button" class="hk-upload-browse-btn" onclick="event.stopPropagation(); triggerEvidenceUpload();" style="padding: 6px 14px; font-size: 12.5px; font-weight: 600; color: #35644E; background: #FFFFFF; border: 1px solid #C4D6CB; border-radius: 6px; cursor: pointer; white-space: nowrap;">
                    ${isVi ? 'Chọn ảnh…' : 'Browse…'}
                  </button>
                </div>

                <!-- Uploading State -->
                <div id="evidenceUploadingState" style="display: none; align-items: center; gap: 12px; width: 100%; padding: 4px 0;">
                  <div class="hk-upload-spinner" style="width: 24px; height: 24px; border: 3px solid #E8EDE9; border-top-color: #35644E; border-radius: 50%; animation: hkSpin 0.8s linear infinite;"></div>
                  <span style="font-size: 13px; font-weight: 600; color: #35644E;">${isVi ? 'Đang tải hình ảnh lên hệ thống…' : 'Uploading image…'}</span>
                </div>

                <!-- Preview State (After Upload) -->
                <div id="evidencePreviewState" style="display: none; align-items: center; gap: 14px; width: 100%;">
                  <div style="position: relative; width: 64px; height: 64px; border-radius: 6px; overflow: hidden; border: 1px solid #DDD8CC; flex-shrink: 0; background: #1C1E1A;">
                    <img id="evidencePreviewImg" src="" alt="Evidence preview" style="width: 100%; height: 100%; object-fit: cover;">
                  </div>
                  <div style="flex: 1; min-width: 0;">
                    <div style="display: flex; align-items: center; gap: 6px;">
                      <span style="display: inline-block; padding: 2px 8px; font-size: 11px; font-weight: 700; color: #166534; background: #DCFCE7; border-radius: 4px;">${isVi ? 'Đã tải lên' : 'Uploaded'}</span>
                      <span id="evidenceFileName" style="font-size: 12.5px; font-weight: 600; color: #27291F; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;"></span>
                    </div>
                    <div id="evidenceFileSize" style="font-size: 11.5px; color: #74756D; margin-top: 3px;"></div>
                  </div>
                  <div style="display: flex; gap: 8px;">
                    <button type="button" onclick="event.stopPropagation(); triggerEvidenceUpload();" style="padding: 5px 10px; font-size: 12px; font-weight: 500; color: #35644E; background: #FFF; border: 1px solid #C4D6CB; border-radius: 4px; cursor: pointer;">
                      ${isVi ? 'Đổi ảnh' : 'Change'}
                    </button>
                    <button type="button" onclick="event.stopPropagation(); clearEvidencePhoto();" style="padding: 5px 10px; font-size: 12px; font-weight: 500; color: #DC2626; background: #FEF2F2; border: 1px solid #FECACA; border-radius: 4px; cursor: pointer;">
                      ${isVi ? 'Xóa' : 'Remove'}
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- Operational impact / lock -->
            <div class="field-3362">
              <p class="text-3363"><span class="text-rgb-116-117-109">${isVi ? 'Tác động vận hành / Khóa villa' : 'Operational impact / lock'}</span></p>
              <div class="frame-3364" style="display: flex; gap: 8px;">
                <input type="hidden" name="lockOption" id="input-lock-option" value="NONE">
                <div class="lock-pill active-none" id="pill-lock-none" onclick="selectLockOption('NONE')">
                  <span>${isVi ? 'Không khóa' : 'No lock'}</span>
                </div>
                <div class="lock-pill" id="pill-lock-apply" onclick="selectLockOption('APPLY')">
                  <span id="lock-apply-badge-text">OOS</span>
                </div>
              </div>
            </div>

            <!-- Actions Submit -->
            <div class="actions-3374">
              <button type="submit" class="frame-3375" style="border:none; cursor:pointer; font-family:inherit; text-align:center;">
                <p class="text-3376"><span class="text-rgb-248-246-239">${not empty msg['hk.maint.form.btn_submit'] ? msg['hk.maint.form.btn_submit'] : (isVi ? 'Kiểm tra & Gửi báo cáo' : 'Review & submit report')}</span></p>
              </button>
            </div>
          </form>
        </div>
        </c:if>

        <!-- Panel 2: Selected Issue Context -->
        <c:if test="${not empty selectedTicket}">
          <div class="node-3378">
            <div class="panel-header-3379">
              <div class="title-block-3380">
                <p class="text-3381"><span class="text-rgb-39-41-31">${not empty msg['hk.maint.detail.title'] ? msg['hk.maint.detail.title'] : (isVi ? 'Chi tiết sự cố đang chọn' : 'Selected issue context')}</span></p>
                <p class="text-3382"><span class="text-rgb-116-117-109">MR-<c:out value="${selectedTicket.reportId}"/> · Villa <c:out value="${selectedTicket.villaNumber}"/> · <c:choose><c:when test="${isVi and (selectedTicket.equipmentName eq 'Bathroom faucet' or fn:toLowerCase(selectedTicket.equipmentName) eq 'bathroom faucet')}">Vòi nước phòng tắm</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Bedside lamp' or fn:toLowerCase(selectedTicket.equipmentName) eq 'bedside lamp')}">Đèn đầu giường</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Air conditioning unit' or fn:toLowerCase(selectedTicket.equipmentName) eq 'air conditioning unit')}">Hệ thống điều hòa</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Pool pump' or fn:toLowerCase(selectedTicket.equipmentName) eq 'pool pump')}">Máy bơm hồ bơi</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Shower door' or fn:toLowerCase(selectedTicket.equipmentName) eq 'shower door')}">Cửa phòng tắm kính</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Water heater' or fn:toLowerCase(selectedTicket.equipmentName) eq 'water heater')}">Bình nóng lạnh</c:when><c:when test="${isVi and (selectedTicket.equipmentName eq 'Terrace latch' or fn:toLowerCase(selectedTicket.equipmentName) eq 'terrace latch')}">Chốt cửa ban công</c:when><c:otherwise><c:out value="${selectedTicket.equipmentName}"/></c:otherwise></c:choose> · <c:choose><c:when test="${selectedTicket.severity eq 'MINOR' or fn:toUpperCase(selectedTicket.severity) eq 'MINOR'}">${isVi ? 'Mức Nhẹ' : 'MINOR'}</c:when><c:when test="${selectedTicket.severity eq 'MAJOR' or fn:toUpperCase(selectedTicket.severity) eq 'MAJOR'}">${isVi ? 'Mức Vừa' : 'MAJOR'}</c:when><c:when test="${selectedTicket.severity eq 'CRITICAL' or fn:toUpperCase(selectedTicket.severity) eq 'CRITICAL'}">${isVi ? 'Khẩn cấp' : 'CRITICAL'}</c:when><c:otherwise><c:out value="${selectedTicket.severity}"/></c:otherwise></c:choose> · <c:choose><c:when test="${selectedTicket.impact eq 'OOO' or fn:toUpperCase(selectedTicket.impact) eq 'OOO'}">${isVi ? 'Khóa OOO' : 'OOO'}</c:when><c:when test="${selectedTicket.impact eq 'OOS' or fn:toUpperCase(selectedTicket.impact) eq 'OOS'}">${isVi ? 'Khóa OOS' : 'OOS'}</c:when><c:when test="${selectedTicket.impact eq 'NONE' or fn:toUpperCase(selectedTicket.impact) eq 'NONE'}">${isVi ? 'Không khóa' : 'NONE'}</c:when><c:otherwise><c:out value="${selectedTicket.impact}"/></c:otherwise></c:choose></span></p>
              </div>
              <div class="status-badge-3383">
                <p class="text-3384">
                  <span class="text-rgb-138-90-0">
                    <c:choose>
                      <c:when test="${selectedTicket.status eq 'REPORTED' or fn:toUpperCase(selectedTicket.status) eq 'REPORTED'}">${isVi ? 'ĐÃ TIẾP NHẬN' : 'REPORTED'}</c:when>
                      <c:when test="${selectedTicket.status eq 'IN_PROGRESS' or fn:toUpperCase(selectedTicket.status) eq 'IN_PROGRESS'}">${isVi ? 'ĐANG SỬA CHỮA' : 'IN PROGRESS'}</c:when>
                      <c:when test="${selectedTicket.status eq 'RESOLVED' or fn:toUpperCase(selectedTicket.status) eq 'RESOLVED'}">${isVi ? 'ĐÃ KHẮC PHỤC' : 'RESOLVED'}</c:when>
                      <c:otherwise><c:out value="${selectedTicket.status}"/></c:otherwise>
                    </c:choose>
                  </span>
                </p>
              </div>
            </div>
            <div class="summary-3385">
              <div class="frame-3386">
                <p class="text-3387"><span class="text-rgb-116-117-109">${isVi ? "Lễ tân" : "Front desk"}</span></p>
                <p class="text-3388"><span class="text-rgb-39-41-31">
                  <c:choose>
                    <c:when test="${selectedTicket.impact eq 'OOO'}">${isVi ? 'Khóa bảo trì (OOO)' : 'OOO Lock'}</c:when>
                    <c:when test="${selectedTicket.impact eq 'OOS'}">${isVi ? 'Khóa tạm ngưng (OOS)' : 'OOS Lock'}</c:when>
                    <c:otherwise>${isVi ? 'Không khóa (Bình thường)' : 'No lock (Normal)'}</c:otherwise>
                  </c:choose>
                </span></p>
              </div>
              <div class="frame-3389">
                <p class="text-3390"><span class="text-rgb-116-117-109">${isVi ? "Buồng phòng" : "Housekeeping"}</span></p>
                <p class="text-3391"><span class="text-rgb-39-41-31">${selectedTicket.status eq 'RESOLVED' ? (isVi ? 'Sạch sẽ' : 'Clean') : (isVi ? 'Cần kiểm tra' : 'Dirty')}</span></p>
              </div>
              <div class="frame-3392">
                <p class="text-3393"><span class="text-rgb-116-117-109">${isVi ? "Đủ điều kiện đón khách" : "Eligible"}</span></p>
                <p class="text-3394"><span class="text-rgb-39-41-31">
                  <c:choose>
                    <c:when test="${selectedTicket.impact eq 'OOO' or selectedTicket.impact eq 'OOS'}">${isVi ? 'Đang khóa (Không thể gán)' : 'Not assignable'}</c:when>
                    <c:otherwise><span style="color: #166534; font-weight: 600;">${isVi ? 'Có thể đón khách' : 'Assignable'}</span></c:otherwise>
                  </c:choose>
                </span></p>
              </div>
            </div>
            <div class="current-state-3395">
              <p class="text-3396"><span class="text-rgb-116-117-109">${isVi ? "Hiện trạng phòng" : "Current state"}</span></p>
              <div class="frame-3397">
                <div class="frame-3398">
                  <p class="text-3399">
                    <span class="text-rgb-138-90-0">
                      <c:choose>
                        <c:when test="${selectedTicket.impact eq 'OOO'}">${isVi ? 'Khóa OOO' : 'OOO'}</c:when>
                        <c:when test="${selectedTicket.impact eq 'OOS'}">${isVi ? 'Khóa OOS' : 'OOS'}</c:when>
                        <c:when test="${selectedTicket.impact eq 'NONE'}">${isVi ? 'Không khóa' : 'NONE'}</c:when>
                        <c:otherwise><c:out value="${selectedTicket.impact}"/></c:otherwise>
                      </c:choose>
                    </span>
                  </p>
                </div>
                <div class="frame-3400">
                  <p class="text-3401"><span class="text-rgb-53-100-78">${isVi ? "Cần dọn phòng" : "Needs cleaning"}</span></p>
                </div>
                <div class="frame-3402">
                  <p class="text-3403">
                    <span class="text-rgb-138-90-0">
                      <c:choose>
                        <c:when test="${selectedTicket.status eq 'REPORTED' or fn:toUpperCase(selectedTicket.status) eq 'REPORTED'}">${isVi ? 'Đã tiếp nhận' : 'Reported'}</c:when>
                        <c:when test="${selectedTicket.status eq 'IN_PROGRESS' or fn:toUpperCase(selectedTicket.status) eq 'IN_PROGRESS'}">${isVi ? 'Đang sửa' : 'In Progress'}</c:when>
                        <c:when test="${selectedTicket.status eq 'RESOLVED' or fn:toUpperCase(selectedTicket.status) eq 'RESOLVED'}">${isVi ? 'Đã khắc phục' : 'Resolved'}</c:when>
                        <c:otherwise><c:out value="${selectedTicket.status}"/></c:otherwise>
                      </c:choose>
                    </span>
                  </p>
                </div>
              </div>
              <c:choose>
                <c:when test="${fn:contains(selectedTicket.description, '[Ảnh đính kèm: ')}">
                  <c:set var="selTicketDesc" value="${selectedTicket.description}"/>
                  <c:set var="selTicketText" value="${fn:substringBefore(selTicketDesc, '[Ảnh đính kèm: ')}"/>
                  <c:set var="selTicketImgPart" value="${fn:substringAfter(selTicketDesc, '[Ảnh đính kèm: ')}"/>
                  <c:set var="selTicketImg" value="${fn:substringBefore(selTicketImgPart, ']')}"/>
                  <c:set var="descToDisplay" value="${empty selTicketText ? selTicketDesc : selTicketText}"/>
                  <p class="text-3404"><span class="text-rgb-39-41-31">
                    <c:choose>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Dripping faucet in the guest bathroom.'}">Vòi nước rò rỉ liên tục trong phòng tắm của khách.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Bedside lamp flickers (guest in villa, to be fixed after check-out).'}">Đèn đầu giường bị chớp nháy (villa đang có khách, xử lý sau khi trả phòng).</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Air conditioning stops cooling after about 20 minutes. Technician called.'}">Điều hòa tự ngắt lạnh sau khoảng 20 phút hoạt động. Đã gọi kỹ thuật tới kiểm tra.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Private pool pump makes a grinding noise and loses pressure.'}">Máy bơm hồ bơi riêng phát tiếng ồn lạ và bị tụt áp lực nước.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Shower door seal is loose and leaks onto the floor.'}">Gioăng cửa phòng tắm bị hở, làm nước tràn ra sàn phòng.</c:when>
                      <c:otherwise><c:out value="${descToDisplay}"/></c:otherwise>
                    </c:choose>
                  </span></p>
                  <c:if test="${not empty selTicketImg}">
                    <div style="margin-top: 12px; border-radius: 8px; overflow: hidden; border: 1px solid #DDD8CC; background: #FAFAF8;">
                      <a href="${pageContext.request.contextPath}/${selTicketImg}" target="_blank" title="${isVi ? 'Bấm để mở ảnh gốc' : 'Click to view full size'}" style="display: block; position: relative; max-height: 220px; overflow: hidden; background: #1C1E1A; text-align: center;">
                        <img src="${pageContext.request.contextPath}/${selTicketImg}" alt="Evidence" style="max-width: 100%; max-height: 220px; object-fit: contain; vertical-align: middle;">
                        <div style="position: absolute; bottom: 8px; right: 8px; background: rgba(0,0,0,0.65); color: #FFF; font-size: 11px; padding: 3px 8px; border-radius: 4px; pointer-events: none;">
                          ${isVi ? 'Phóng to' : 'Zoom'}
                        </div>
                      </a>
                      <div style="padding: 8px 12px; display: flex; justify-content: space-between; align-items: center; background: #F5F2EA; border-top: 1px solid #DDD8CC;">
                        <span style="font-size: 12px; font-weight: 600; color: #27291F;">${isVi ? 'Ảnh hiện trường hư hại' : 'Evidence photo'}</span>
                        <a href="${pageContext.request.contextPath}/${selTicketImg}" target="_blank" style="font-size: 12px; font-weight: 600; color: #35644E; text-decoration: none;">
                          ${isVi ? 'Mở cửa sổ mới ↗' : 'Open in new tab ↗'}
                        </a>
                      </div>
                    </div>
                  </c:if>
                </c:when>
                <c:otherwise>
                  <c:set var="descToDisplay" value="${selectedTicket.description}"/>
                  <p class="text-3404"><span class="text-rgb-39-41-31">
                    <c:choose>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Dripping faucet in the guest bathroom.'}">Vòi nước rò rỉ liên tục trong phòng tắm của khách.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Bedside lamp flickers (guest in villa, to be fixed after check-out).'}">Đèn đầu giường bị chớp nháy (villa đang có khách, xử lý sau khi trả phòng).</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Air conditioning stops cooling after about 20 minutes. Technician called.'}">Điều hòa tự ngắt lạnh sau khoảng 20 phút hoạt động. Đã gọi kỹ thuật tới kiểm tra.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Private pool pump makes a grinding noise and loses pressure.'}">Máy bơm hồ bơi riêng phát tiếng ồn lạ và bị tụt áp lực nước.</c:when>
                      <c:when test="${isVi and fn:trim(descToDisplay) eq 'Shower door seal is loose and leaks onto the floor.'}">Gioăng cửa phòng tắm bị hở, làm nước tràn ra sàn phòng.</c:when>
                      <c:otherwise><c:out value="${descToDisplay}"/></c:otherwise>
                    </c:choose>
                  </span></p>
                </c:otherwise>
              </c:choose>
            </div>

            <!-- Resolution Form or Resolved Details -->
            <c:choose>
              <c:when test="${selectedTicket.status eq 'RESOLVED'}">
                <div style="background: #E8EDE9; border: 1px solid #C4D6CB; border-radius: 8px; padding: 14px 18px; margin-top: 14px; font-size: 13px; color: #1B3C2B;">
                  <div style="display:flex; align-items:center; gap:6px; font-weight:700; margin-bottom:4px;">
                    <span>${isVi ? 'Sự cố đã được sửa chữa xong' : 'Incident Resolved'}</span>
                  </div>
                  <strong>${not empty msg['hk.maint.detail.resolved_by'] ? msg['hk.maint.detail.resolved_by'] : (isVi ? 'Người sửa' : 'Resolved by')}:</strong>&nbsp;<c:out value="${selectedTicket.resolverName}"/>&nbsp;${isVi ? 'lúc' : 'at'}&nbsp;<c:out value="${selectedTicket.resolvedAt}"/><br>
                  <strong>${not empty msg['hk.maint.detail.resolution_note'] ? msg['hk.maint.detail.resolution_note'] : (isVi ? 'Ghi chú sửa chữa' : 'Resolution note')}:</strong>&nbsp;
                  <c:choose>
                    <c:when test="${isVi and fn:trim(selectedTicket.resolutionNote) eq 'Replaced the pump motor and ran it for 2 hours without fault.'}">Đã thay thế động cơ bơm mới và chạy thử tải trong 2 giờ hoạt động ổn định.</c:when>
                    <c:when test="${isVi and fn:trim(selectedTicket.resolutionNote) eq 'Re-sealed the door and checked for leaks.'}">Đã gia cố lại gioăng silicon chống thấm và kiểm tra kín nước.</c:when>
                    <c:otherwise><c:out value="${selectedTicket.resolutionNote}"/></c:otherwise>
                  </c:choose>
                </div>
              </c:when>
              <c:when test="${isMaintenanceStaff or isMaintStaff or housekeepingActor.maintenance or housekeepingActor.manager or sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
                <%-- Nhân viên bảo trì / Quản lý: Quy trình tuần tự 2 bước --%>
                <c:choose>
                  <c:when test="${selectedTicket.status eq 'REPORTED'}">
                    <%-- BƯỚC 1: Sự cố mới ghi nhận -> Tiếp nhận sửa chữa --%>
                    <div style="background: #FFFBEB; border: 1.5px solid #FCD34D; border-radius: 8px; padding: 16px 20px; margin-top: 14px;">
                      <div style="display: flex; align-items: center; gap: 8px; font-weight: 700; color: #92400E; margin-bottom: 12px;">
                        <span>${isVi ? 'Bước 1: Tiếp nhận yêu cầu sửa chữa' : 'Step 1: Accept Work Order'}</span>
                      </div>

                      <%-- [ĐIỀU HƯỚNG] FORM tiếp nhận sửa chữa sự cố (Kỹ thuật viên) — POST /housekeeping/maintenance/start-work
                           → Servlet xử lý   : ReportMaintenanceServlet.java doPost() dòng 202
                           → Sau khi gửi     : redirect (ReportMaintenanceServlet.java dòng 214) tới /housekeeping/maintenance?reportId=<reportId>
                           → Phân quyền BR-03: Chỉ nhân viên bảo trì (MAINTENANCE_STAFF) hoặc Quản lý mới được quyền tiếp nhận
                           → Nghiệp vụ       : Chuyển trạng thái phiếu từ REPORTED sang IN_PROGRESS
                           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/maintenance/start-work Status 302, Response Headers > Location = /housekeeping/maintenance?reportId=...
                      --%>
                      <form method="post" action="${pageContext.request.contextPath}/housekeeping/maintenance/start-work" style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                        <input type="hidden" name="reportId" value="${selectedTicket.reportId}">

                        <button type="submit" class="hk-btn-clean" style="padding: 10px 22px; border-radius: 6px; background: #D97706; color: #FFF; font-weight: 700; font-size: 13.5px; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; box-shadow: 0 1px 3px rgba(217, 119, 6, 0.3);">
                          ${isVi ? 'Tiếp nhận sửa chữa' : 'Start Work'}
                        </button>

                        <button type="button" onclick="document.getElementById('fastResolveBox').style.display='block'; this.style.display='none';" class="hk-btn-clean" style="padding: 8px 14px; font-size: 12.5px; color: #78350F; background: transparent; border: 1px dashed #D97706; border-radius: 6px; cursor: pointer;">
                          ${isVi ? 'Đã sửa xong luôn? Nhập biên bản hoàn tất' : 'Already finished? Complete now'}
                        </button>

                        <a href="${pageContext.request.contextPath}/housekeeping/maintenance" class="frame-3421" style="text-decoration:none; padding: 10px 16px;">
                          <p class="text-3425"><span class="text-rgb-39-41-31">${not empty msg['hk.maint.detail.btn_unselect'] ? msg['hk.maint.detail.btn_unselect'] : (isVi ? 'Bỏ chọn' : 'Unselect')}</span></p>
                        </a>
                      </form>

                      <%-- Hộp giải quyết nhanh nếu kỹ thuật viên đã sửa xong tại chỗ --%>
                      <div id="fastResolveBox" style="display: none; margin-top: 14px; padding-top: 14px; border-top: 1px solid #FDE68A;">
                        <%-- [ĐIỀU HƯỚNG] FORM nghiệm thu nhanh tại chỗ — POST /housekeeping/maintenance/resolve
                             → Servlet xử lý   : ReportMaintenanceServlet.java doPost() dòng 221
                             → Sau khi gửi     : redirect (ReportMaintenanceServlet.java dòng 236) tới /housekeeping/maintenance?resolved=true&updated=<reportId>
                             → Nghiệp vụ BR-09: Chuyển trạng thái sang RESOLVED, giải phóng khóa villa OOS/OOO và tự động sinh tác vụ dọn sau bảo trì
                             → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/maintenance/resolve Status 302, Response Headers > Location = /housekeeping/maintenance?resolved=true...
                        --%>
                        <form method="post" action="${pageContext.request.contextPath}/housekeeping/maintenance/resolve">
                          <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                          <input type="hidden" name="reportId" value="${selectedTicket.reportId}">
                          <p class="text-3406" style="margin-bottom: 6px;"><span class="text-rgb-116-117-109">${isVi ? 'Biên bản & Ghi chú sửa chữa hoàn tất' : 'Resolution notes'}</span></p>
                          <textarea name="resolutionNote" rows="2" placeholder="${isVi ? 'Nhập chi tiết sửa chữa thiết bị, linh kiện thay thế…' : 'Enter repair details…'}" class="hk-custom-textarea" required></textarea>
                          <div style="margin-top: 10px;">
                            <button type="submit" class="hk-btn-clean" style="padding: 10px 18px; border-radius: 6px; background: #35644E; color: #FFF; font-weight: 700; font-size: 13.5px; cursor: pointer;">
                              <c:choose>
                                <c:when test="${selectedTicket.impact eq 'OOO' or selectedTicket.impact eq 'OOS'}">
                                  ${isVi ? 'Xác nhận đã sửa & Mở khóa villa' : 'Confirm Fixed & Release Villa Lock'}
                                </c:when>
                                <c:otherwise>
                                  ${isVi ? 'Xác nhận đã sửa' : 'Confirm Fixed'}
                                </c:otherwise>
                              </c:choose>
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  </c:when>

                  <c:otherwise>
                    <%-- BƯỚC 2: Sự cố đã tiếp nhận (IN PROGRESS) -> Form nhập biên bản & Nút XÁC NHẬN ĐÃ SỬA --%>
                    <%-- [ĐIỀU HƯỚNG] FORM nghiệm thu hoàn tất sửa chữa — POST /housekeeping/maintenance/resolve
                         → Servlet xử lý   : ReportMaintenanceServlet.java doPost() dòng 221
                         → Sau khi gửi     : redirect (ReportMaintenanceServlet.java dòng 236) tới /housekeeping/maintenance?resolved=true&updated=<reportId>
                         → Phân quyền BR-03: Chỉ nhân viên bảo trì (MAINTENANCE_STAFF) hoặc Quản lý mới được quyền xác nhận hoàn thành
                         → Nghiệp vụ BR-09: Mở khóa phòng OOS/OOO, kích hoạt tác vụ Dọn sau bảo trì (POST_MAINTENANCE_CLEAN) cho Buồng phòng
                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/maintenance/resolve Status 302, Response Headers > Location = /housekeeping/maintenance?resolved=true...
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/housekeeping/maintenance/resolve" id="resolveForm" style="margin-top: 14px;">
                      <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                      <input type="hidden" name="reportId" value="${selectedTicket.reportId}">

                      <div style="background: #F0FDF4; border: 1.5px solid #86EFAC; border-radius: 8px; padding: 12px 16px; margin-bottom: 12px; font-size: 12.5px; color: #166534; display: flex; align-items: center; gap: 8px;">
                        <span><strong>${isVi ? 'Bước 2: Thiết bị đang trong quá trình sửa chữa.' : 'Step 2: Repair in progress.'}</strong> ${isVi ? 'Sau khi sửa chữa xong, vui lòng nhập biên bản bên dưới và bấm xác nhận.' : 'After completing repairs, enter notes below and confirm.'}</span>
                      </div>

                      <div class="proposed-update-3405">
                        <p class="text-3406"><span class="text-rgb-116-117-109">${not empty msg['hk.maint.detail.note_label'] ? msg['hk.maint.detail.note_label'] : (isVi ? 'Biên bản & Ghi chú sửa chữa' : 'Resolution & repair notes')}</span></p>
                        <textarea name="resolutionNote" rows="2" placeholder="${isVi ? 'Nhập chi tiết sửa chữa thiết bị, linh kiện thay thế trước khi xác nhận…' : 'Enter repair details before confirming…'}" class="hk-custom-textarea" style="margin-top: 6px;" required></textarea>
                        <p class="text-3414" style="margin-top: 6px;">
                          <c:choose>
                            <c:when test="${selectedTicket.impact eq 'OOO' or selectedTicket.impact eq 'OOS'}">
                              <span class="text-rgb-180-35-24" style="font-weight:600;">
                                ${isVi ? 'Sự cố này đang KHÓA VILLA. Sau khi sửa xong, nhấn xác nhận để MỞ KHÓA VILLA và tự động kích hoạt tác vụ dọn dẹp cho buồng phòng nghiệm thu.'
                                      : 'This incident has an active villa lock. Resolving will release the lock and generate a cleaning task.'}
                              </span>
                            </c:when>
                            <c:otherwise>
                              <span class="text-rgb-53-100-78" style="font-weight:600;">
                                ${isVi ? 'Sự cố này ở mức thấp (KHÔNG KHÓA VILLA). Nhấn xác nhận để hoàn tất sửa chữa mà không thay đổi trạng thái villa.'
                                      : 'Low severity incident with no villa lock. Confirming resolution completes the ticket without changing room status.'}
                              </span>
                            </c:otherwise>
                          </c:choose>
                        </p>
                      </div>

                      <div class="actions-3415" style="margin-top: 12px; display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
                        <button type="submit" class="frame-3416 hk-btn-clean" style="padding: 10px 18px; border-radius: 6px; background: #35644E; color: #FFF; display: inline-flex; align-items: center; gap: 8px; cursor: pointer;">
                          <c:choose>
                            <c:when test="${selectedTicket.impact eq 'OOO' or selectedTicket.impact eq 'OOS'}">
                              <span style="font-weight: 700; font-size: 13.5px;">${isVi ? 'Xác nhận đã sửa & Mở khóa villa' : 'Confirm Fixed & Release Villa Lock'}</span>
                            </c:when>
                            <c:otherwise>
                              <span style="font-weight: 700; font-size: 13.5px;">${isVi ? 'Xác nhận đã sửa' : 'Confirm Fixed'}</span>
                            </c:otherwise>
                          </c:choose>
                        </button>

                        <a href="${pageContext.request.contextPath}/housekeeping/maintenance" class="frame-3421" style="text-decoration:none; padding: 10px 16px;">
                          <p class="text-3425"><span class="text-rgb-39-41-31">${not empty msg['hk.maint.detail.btn_unselect'] ? msg['hk.maint.detail.btn_unselect'] : (isVi ? 'Bỏ chọn' : 'Unselect')}</span></p>
                        </a>
                      </div>
                    </form>
                  </c:otherwise>
                </c:choose>
              </c:when>
              <c:otherwise>
                <%-- Nhân viên buồng phòng (Housekeeper): CHỈ GHI LẠI BẢN GHI SỰ CỐ, KHÔNG ĐƯỢC PHÉP ẤN NÚT SỬA HOẶC MỞ KHÓA VILLA --%>
                <div style="background: #F8F9FA; border: 1.5px solid #E2E8F0; border-radius: 8px; padding: 14px 18px; margin-top: 14px; font-size: 13px; color: #475569;">
                  <div style="display: flex; align-items: center; gap: 8px; font-weight: 600; color: #1E293B; margin-bottom: 6px;">
                    <span>${isVi ? 'Quy định phân quyền:' : 'Staff Permissions:'}</span>
                  </div>
                  <p style="margin: 0; line-height: 1.5;">
                    ${isVi ? 'Nhân viên buồng phòng chỉ ghi lại bản ghi sự cố hư hại trong villa. Quyền tiếp nhận sửa chữa, xác nhận hoàn thành và mở khóa villa thuộc về <strong>Nhân viên kỹ thuật bảo trì</strong>.'
                          : 'Housekeepers only record damage reports. Only Maintenance Staff can confirm repairs and release villa locks.'}
                  </p>
                  <div style="margin-top: 10px; padding: 8px 12px; background: #FFF; border-radius: 6px; border: 1px dashed #CBD5E1; display: inline-flex; align-items: center; gap: 8px;">
                    <span>${isVi ? 'Tình trạng xử lý:' : 'Current Status:'}</span>
                    <c:choose>
                      <c:when test="${selectedTicket.status eq 'REPORTED'}">
                        <span style="color: #D97706; font-weight: 700;">${isVi ? 'Đã ghi nhận bản ghi — Đang chờ nhân viên bảo trì tới sửa' : 'Reported — Awaiting maintenance staff'}</span>
                      </c:when>
                      <c:when test="${selectedTicket.status eq 'IN_PROGRESS'}">
                        <span style="color: #2563EB; font-weight: 700;">${isVi ? 'Nhân viên bảo trì đang tiến hành sửa chữa' : 'In Progress — Maintenance staff on site'}</span>
                      </c:when>
                      <c:otherwise>
                        <span style="color: #16A34A; font-weight: 700;">${isVi ? 'Đã hoàn tất sửa chữa' : 'Resolved'}</span>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </div>
              </c:otherwise>
            </c:choose>
          </div>
        </c:if>

        <!-- Panel 3: Existing Issue Records -->
        <div class="node-3426">
          <div class="panel-header-3427">
            <div class="title-block-3428">
              <p class="text-3429"><span class="text-rgb-39-41-31">${not empty msg['hk.maint.list.title'] ? msg['hk.maint.list.title'] : (isVi ? 'Danh sách bản ghi sự cố' : 'Existing issue records')}</span></p>
              <p class="text-3430"><span class="text-rgb-116-117-109"><c:out value="${openCount}"/>&nbsp;${isVi ? 'sự cố đang mở' : 'open reports'} · <c:out value="${fn:length(tickets)}"/>&nbsp;${isVi ? 'tổng số bản ghi' : 'total records'}</span></p>
            </div>
            <div class="quick-actions-3431">
              <div class="action-3432">
                <a href="${pageContext.request.contextPath}/housekeeping/dashboard/export">
                  <p class="text-3433"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.btn.export'] ? msg['hk.dash.btn.export'] : (isVi ? 'Xuất file' : 'Export')}</span></p>
                </a>
              </div>
              <div class="action-3434">
                <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
                  <p class="text-3435"><span class="text-rgb-248-246-239">${not empty msg['hk.task.open_queue'] ? msg['hk.task.open_queue'] : (isVi ? 'Mở hàng đợi' : 'Open queue')}</span></p>
                </a>
              </div>
            </div>
          </div>


          <!-- Active Metric Filter Banner -->
          <div id="hk-maint-filter-banner" style="display: none; align-items: center; justify-content: space-between; padding: 10px 16px; background: #E7EFEA; border: 1px solid #35644E; border-radius: 8px; margin: 12px 0; font-size: 13px; color: #27291F;">
            <span style="font-weight: 500;">
              ${isVi ? 'Đang lọc:' : 'Filtered by:'} <strong id="hk-maint-filter-label" style="color: #35644E;"></strong> · <span id="hk-maint-filter-count"></span> ${isVi ? 'bản ghi' : 'records'}
            </span>
            <button type="button" onclick="clearMaintFilter()" style="background: none; border: none; color: #B42318; font-weight: 700; cursor: pointer; font-size: 12px; padding: 4px 8px;">
              ${isVi ? 'Bỏ lọc thẻ' : 'Reset filter'}
            </button>
          </div>

          <div class="rows-3436">
            <c:choose>
              <c:when test="${empty tickets}">
                <div style="padding: 36px 20px; text-align: center; background: #F8F7F4; border: 1px dashed #DDD8CC; border-radius: 8px; margin: 12px 0;">
                  <p style="font-weight: 700; font-size: 15px; color: #27291F; margin: 0 0 6px 0;">
                    ${isVi ? 'Không có sự cố bảo trì nào cần xử lý' : 'No pending maintenance reports'}
                  </p>
                  <p style="font-size: 13px; color: #74756D; margin: 0 auto 16px auto; max-width: 480px; line-height: 1.5;">
                    ${isVi ? 'Tất cả các villa đang hoạt động bình thường hoặc đã được đội kỹ thuật khắc phục xong.' : 'All villas are in operational condition or have been resolved.'}
                  </p>
                  <c:if test="${resolvedCount > 0}">
                    <a href="${pageContext.request.contextPath}/housekeeping/maintenance?resolved=true" 
                       style="display: inline-flex; align-items: center; gap: 8px; padding: 9px 18px; background: #35644E; color: #FFFFFF; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600; box-shadow: 0 2px 4px rgba(0,0,0,0.08);">
                      ${isVi ? 'Xem ' += resolvedCount += ' sự cố đã sửa xong (Lịch sử 7 ngày qua)' : 'View ' += resolvedCount += ' resolved maintenance records'} →
                    </a>
                  </c:if>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="ticket" items="${tickets}">
                  <div class="issue-row-3437 <c:if test='${not empty selectedTicket and selectedTicket.reportId == ticket.reportId}'>issue-row-active</c:if>"
                       data-ticket-status="${ticket.status}"
                       data-ticket-severity="${ticket.severity}"
                       data-ticket-impact="${ticket.impact}"
                       data-villa-number="${ticket.villaNumber}">
                    <div class="issue-3438">
                      <p class="text-3439"><span class="text-rgb-39-41-31">MR-<c:out value="${ticket.reportId}"/> · Villa <c:out value="${ticket.villaNumber}"/> · <c:choose><c:when test="${isVi and (ticket.equipmentName eq 'Bathroom faucet' or fn:toLowerCase(ticket.equipmentName) eq 'bathroom faucet')}">Vòi nước phòng tắm</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Bedside lamp' or fn:toLowerCase(ticket.equipmentName) eq 'bedside lamp')}">Đèn đầu giường</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Air conditioning unit' or fn:toLowerCase(ticket.equipmentName) eq 'air conditioning unit')}">Hệ thống điều hòa</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Pool pump' or fn:toLowerCase(ticket.equipmentName) eq 'pool pump')}">Máy bơm hồ bơi</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Shower door' or fn:toLowerCase(ticket.equipmentName) eq 'shower door')}">Cửa phòng tắm kính</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Water heater' or fn:toLowerCase(ticket.equipmentName) eq 'water heater')}">Bình nóng lạnh</c:when><c:when test="${isVi and (ticket.equipmentName eq 'Terrace latch' or fn:toLowerCase(ticket.equipmentName) eq 'terrace latch')}">Chốt cửa ban công</c:when><c:otherwise><c:out value="${ticket.equipmentName}"/></c:otherwise></c:choose></span></p>
                      <p class="text-3440"><span class="text-rgb-116-117-109">
                        <c:choose><c:when test="${ticket.severity eq 'MINOR' or fn:toUpperCase(ticket.severity) eq 'MINOR'}">${isVi ? 'Mức Nhẹ' : 'MINOR'}</c:when><c:when test="${ticket.severity eq 'MAJOR' or fn:toUpperCase(ticket.severity) eq 'MAJOR'}">${isVi ? 'Mức Vừa' : 'MAJOR'}</c:when><c:when test="${ticket.severity eq 'CRITICAL' or fn:toUpperCase(ticket.severity) eq 'CRITICAL'}">${isVi ? 'Khẩn cấp' : 'CRITICAL'}</c:when><c:otherwise><c:out value="${ticket.severity}"/></c:otherwise></c:choose> · <c:choose><c:when test="${ticket.impact eq 'OOO' or fn:toUpperCase(ticket.impact) eq 'OOO'}">${isVi ? 'Khóa OOO' : 'OOO'}</c:when><c:when test="${ticket.impact eq 'OOS' or fn:toUpperCase(ticket.impact) eq 'OOS'}">${isVi ? 'Khóa OOS' : 'OOS'}</c:when><c:when test="${ticket.impact eq 'NONE' or fn:toUpperCase(ticket.impact) eq 'NONE'}">${isVi ? 'Không khóa' : 'NONE'}</c:when><c:otherwise><c:out value="${ticket.impact}"/></c:otherwise></c:choose> · ${not empty msg['hk.maint.detail.reported_by'] ? msg['hk.maint.detail.reported_by'] : (isVi ? 'Người báo cáo' : 'Reported by')}: <c:choose><c:when test="${isVi and ticket.reporterName eq 'Staff'}">Nhân viên</c:when><c:otherwise><c:out value="${not empty ticket.reporterName ? ticket.reporterName : 'Staff'}"/></c:otherwise></c:choose>
                      </span></p>
                    </div>
                    <div class="status-3441">
                      <p class="text-3442"><span class="text-rgb-116-117-109">${isVi ? 'Trạng thái' : 'Status'}</span></p>
                      <div class="frame-3443">
                        <p class="text-3444">
                          <c:choose>
                            <c:when test="${ticket.status eq 'RESOLVED'}">
                              <span class="text-rgb-53-100-78" style="font-weight: 600;">${not empty msg['hk.maint.badge.cleared'] ? msg['hk.maint.badge.cleared'] : (isVi ? 'Đã sửa xong' : 'Cleared')}</span>
                            </c:when>
                            <c:when test="${ticket.status eq 'IN_PROGRESS'}">
                              <span style="color: #2563EB; font-weight: 600;">${isVi ? 'Đang sửa' : 'In Progress'}</span>
                            </c:when>
                            <c:when test="${ticket.impact eq 'OOO'}">
                              <span class="text-rgb-180-35-24" style="font-weight: 600;">${isVi ? 'Khóa bảo trì' : 'OOO'}</span>
                            </c:when>
                            <c:when test="${ticket.impact eq 'OOS'}">
                              <span class="text-rgb-138-90-0" style="font-weight: 600;">${isVi ? 'Khóa OOS' : 'OOS'}</span>
                            </c:when>
                            <c:otherwise>
                              <span style="color: #475569; font-weight: 600;">${isVi ? 'Không khóa' : 'No Lock'}</span>
                            </c:otherwise>
                          </c:choose>
                        </p>
                      </div>
                    </div>
                    <div class="action-3445">
                      <a href="${pageContext.request.contextPath}/housekeeping/maintenance?reportId=${ticket.reportId}">
                        <p class="text-3446"><span class="text-rgb-39-41-31">
                          <c:choose>
                            <c:when test="${not empty selectedTicket and selectedTicket.reportId == ticket.reportId}">${not empty msg['hk.task.active_badge'] ? msg['hk.task.active_badge'] : (isVi ? 'Đang chọn' : 'Selected')}</c:when>
                            <c:otherwise>${not empty msg['hk.maint.list.btn_view'] ? msg['hk.maint.list.btn_view'] : (isVi ? 'Xem / Xử lý' : 'Review')}</c:otherwise>
                          </c:choose>
                        </span></p>
                      </a>
                    </div>
                  </div>
                </c:forEach>
              </c:otherwise>
            </c:choose>
            <div id="hk-maint-empty-msg" style="display: none; padding: 28px; text-align: center; color: #74756D; font-size: 13.5px;">
              ${isVi ? 'Không có bản ghi nào phù hợp với bộ lọc này.' : 'No records matching this filter.'}
            </div>
          </div>
        </div>
        </c:otherwise>
      </c:choose>

      </div>
    </div>
  </div>
</div>

<script>
var isUploadingEvidence = false;

function triggerEvidenceUpload() {
  var fileInput = document.getElementById('evidenceFileInput');
  if (fileInput) fileInput.click();
}

function handleEvidenceFileSelect(input) {
  if (input && input.files && input.files[0]) {
    processEvidenceFile(input.files[0]);
  }
}

function handleEvidenceDragOver(e) {
  e.preventDefault();
  e.stopPropagation();
  var dropzone = document.getElementById('evidenceDropzone');
  if (dropzone) dropzone.classList.add('dragover');
}

function handleEvidenceDragLeave(e) {
  e.preventDefault();
  e.stopPropagation();
  var dropzone = document.getElementById('evidenceDropzone');
  if (dropzone) dropzone.classList.remove('dragover');
}

function handleEvidenceDrop(e) {
  e.preventDefault();
  e.stopPropagation();
  var dropzone = document.getElementById('evidenceDropzone');
  if (dropzone) dropzone.classList.remove('dragover');
  if (e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files[0]) {
    processEvidenceFile(e.dataTransfer.files[0]);
  }
}

function formatEvidenceSize(bytes) {
  if (!bytes || bytes === 0) return '0 B';
  var k = 1024;
  var sizes = ['B', 'KB', 'MB', 'GB'];
  var i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
}

function clearEvidencePhoto() {
  var hiddenPath = document.getElementById('input-evidence-image-path');
  var fileInput = document.getElementById('evidenceFileInput');
  var emptyState = document.getElementById('evidenceEmptyState');
  var uploadingState = document.getElementById('evidenceUploadingState');
  var previewState = document.getElementById('evidencePreviewState');
  var previewImg = document.getElementById('evidencePreviewImg');

  if (hiddenPath) hiddenPath.value = '';
  if (fileInput) fileInput.value = '';
  if (previewImg) previewImg.src = '';
  if (emptyState) emptyState.style.display = 'flex';
  if (uploadingState) uploadingState.style.display = 'none';
  if (previewState) previewState.style.display = 'none';
  isUploadingEvidence = false;
}

function processEvidenceFile(file) {
  var isVi = ${isVi};
  var validTypes = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];
  if (validTypes.indexOf(file.type.toLowerCase()) === -1 && !file.name.match(/\.(jpg|jpeg|png|webp|gif)$/i)) {
    alert(isVi ? 'Vui lòng chỉ chọn tệp hình ảnh (JPG, PNG, WEBP, GIF).' : 'Please select an image file (JPG, PNG, WEBP, GIF).');
    return;
  }
  if (file.size > 10 * 1024 * 1024) {
    alert(isVi ? 'Kích thước tệp vượt quá 10MB. Vui lòng chọn ảnh nhỏ hơn.' : 'Image size exceeds 10MB limit. Please select a smaller photo.');
    return;
  }

  var emptyState = document.getElementById('evidenceEmptyState');
  var uploadingState = document.getElementById('evidenceUploadingState');
  var previewState = document.getElementById('evidencePreviewState');
  var previewImg = document.getElementById('evidencePreviewImg');
  var fileNameEl = document.getElementById('evidenceFileName');
  var fileSizeEl = document.getElementById('evidenceFileSize');
  var hiddenPath = document.getElementById('input-evidence-image-path');

  if (emptyState) emptyState.style.display = 'none';
  if (previewState) previewState.style.display = 'none';
  if (uploadingState) uploadingState.style.display = 'flex';
  isUploadingEvidence = true;

  var csrfToken = '${fn:escapeXml(_csrf)}';
  var formData = new FormData();
  formData.append('_csrf', csrfToken);
  formData.append('evidenceFile', file);

  fetch('${pageContext.request.contextPath}/housekeeping/maintenance/upload', {
    method: 'POST',
    body: formData
  })
  .then(function(res) {
    return res.json().then(function(data) {
      return { status: res.status, ok: res.ok, data: data };
    });
  })
  .then(function(result) {
    isUploadingEvidence = false;
    if (uploadingState) uploadingState.style.display = 'none';
    if (result.ok && result.data && result.data.success) {
      if (hiddenPath) hiddenPath.value = result.data.filePath;
      if (fileNameEl) fileNameEl.textContent = result.data.fileName || file.name;
      if (fileSizeEl) fileSizeEl.textContent = formatEvidenceSize(result.data.size || file.size);

      var reader = new FileReader();
      reader.onload = function(e) {
        if (previewImg) previewImg.src = e.target.result;
      };
      reader.readAsDataURL(file);

      if (previewState) previewState.style.display = 'flex';
    } else {
      var msg = (result.data && result.data.message) ? result.data.message : (isVi ? 'Không thể tải ảnh lên' : 'Upload failed');
      alert((isVi ? 'Lỗi tải ảnh: ' : 'Upload error: ') + msg);
      clearEvidencePhoto();
    }
  })
  .catch(function(err) {
    isUploadingEvidence = false;
    if (uploadingState) uploadingState.style.display = 'none';
    alert((isVi ? 'Lỗi kết nối khi tải ảnh: ' : 'Network error: ') + err.message);
    clearEvidencePhoto();
  });
}

document.addEventListener('DOMContentLoaded', function() {
  var form = document.getElementById('maintenanceReportForm');
  if (form) {
    form.addEventListener('submit', function(e) {
      if (isUploadingEvidence) {
        e.preventDefault();
        alert(${isVi ? "'Hình ảnh đang được tải lên, vui lòng chờ trong giây lát...'" : "'Image is uploading, please wait a moment...'"});
        return false;
      }
    });
  }
});

var currentSeverity = 'MINOR';
var currentLockOption = 'NONE';

function selectLockOption(opt) {
  currentLockOption = opt;
  var input = document.getElementById('input-lock-option');
  if (input) input.value = opt;

  var pillNone = document.getElementById('pill-lock-none');
  var pillApply = document.getElementById('pill-lock-apply');

  if (opt === 'NONE') {
    if (pillNone) {
      pillNone.className = 'lock-pill active-none';
    }
    if (pillApply) {
      pillApply.className = 'lock-pill';
    }
  } else {
    if (pillNone) {
      pillNone.className = 'lock-pill';
    }
    if (pillApply) {
      pillApply.className = 'lock-pill ' + (currentSeverity === 'MINOR' ? 'active-oos' : 'active-ooo');
    }
  }
  renderLockImpactText();
}

function renderLockImpactText() {
  var el = document.getElementById('lock-impact-text');
  if (!el) return;
  var isVi = ${isVi};
  if (currentLockOption === 'NONE') {
    el.innerHTML = '<span class="text-rgb-39-41-31">' +
      (isVi ? 'Sự cố mức thấp: Không khóa villa. Báo cáo sự cố được lưu để nhân viên bảo trì xem rồi tới sửa, villa vẫn tiếp tục đón khách bình thường.'
           : 'Low severity: No lock applied. The report is saved for maintenance staff to review and repair, villa stays available.') + '</span>';
    return;
  }
  if (currentSeverity === 'MINOR') {
    el.innerHTML = '<span class="text-rgb-39-41-31">' +
      (isVi ? 'Khóa OOS (Out of Service) chặn gán villa cùng ngày. Villa vẫn ở trong quỹ phòng nhưng không thể check-in cho đến khi sửa chữa xong.'
           : 'OOS blocks same-day assignment. The villa remains in inventory, but it will not be available for check-in until the issue is resolved and the lock is removed.') + '</span>';
  } else if (currentSeverity === 'MAJOR') {
    el.innerHTML = '<span class="text-rgb-39-41-31">' +
      (isVi ? 'Sự cố nghiêm trọng: Khóa villa tức thì, ngăn Lễ tân gán khách vào villa này cho đến khi nhân viên bảo trì sửa xong và mở khóa.'
           : 'Severe issue: Immediate lock applied, preventing guest assignment until maintenance resolves and unlocks.') + '</span>';
  } else if (currentSeverity === 'CRITICAL') {
    el.innerHTML = '<span class="text-rgb-180-35-24" style="font-weight:600;">' +
      (isVi ? 'Khẩn cấp: Tự động kích hoạt khóa OOO ngay lập tức và phát cảnh báo ưu tiên xử lý tới đội kỹ thuật.'
           : 'Critical severity: Immediate OOO lock applied and urgent alert dispatched to engineering lead.') + '</span>';
  }
}

function updateLockImpact(severity) {
  currentSeverity = severity;
  var pMinor = document.getElementById('pill-minor');
  var pMajor = document.getElementById('pill-major');
  var pCrit = document.getElementById('pill-critical');
  var badgeText = document.getElementById('lock-apply-badge-text');

  if (pMinor) pMinor.classList.remove('active');
  if (pMajor) pMajor.classList.remove('active');
  if (pCrit) pCrit.classList.remove('active');

  if (severity === 'MINOR') {
    if (pMinor) pMinor.classList.add('active');
    if (badgeText) badgeText.textContent = 'OOS';
    selectLockOption('NONE');
  } else if (severity === 'MAJOR') {
    if (pMajor) pMajor.classList.add('active');
    if (badgeText) badgeText.textContent = 'OOO';
    selectLockOption('APPLY');
  } else if (severity === 'CRITICAL') {
    if (pCrit) pCrit.classList.add('active');
    if (badgeText) badgeText.textContent = 'OOO';
    selectLockOption('APPLY');
  }
}

function scrollToResolvedHistory() {
  var el = document.getElementById('resolvedHistoryPanel');
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    el.style.transition = 'box-shadow 0.4s ease';
    el.style.boxShadow = '0 0 0 3px rgba(53, 100, 78, 0.45)';
    setTimeout(function() {
      el.style.boxShadow = '';
    }, 1500);
  }
}

function scrollToClearedRooms() {
  var el = document.getElementById('resolvedHistoryPanel');
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    var badges = document.querySelectorAll('.badge-cleared');
    badges.forEach(function(badge) {
      badge.style.transition = 'transform 0.3s ease, background-color 0.3s ease';
      badge.style.transform = 'scale(1.18)';
      badge.style.backgroundColor = '#C8E6C9';
      setTimeout(function() {
        badge.style.transform = '';
        badge.style.backgroundColor = '';
      }, 1500);
    });
  }
}

function scrollToAuditTrail() {
  var el = document.getElementById('resolvedHistoryPanel');
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    var notes = document.querySelectorAll('.repair-note-box');
    notes.forEach(function(box) {
      box.style.transition = 'background-color 0.3s ease, border-color 0.3s ease, transform 0.3s ease';
      box.style.background = '#E8F5E9';
      box.style.borderLeftColor = '#2E7D32';
      box.style.transform = 'translateX(6px)';
      setTimeout(function() {
        box.style.background = '';
        box.style.borderLeftColor = '';
        box.style.transform = '';
      }, 1600);
    });
  }
}

(function() {
  var d = new Date();
  var opts = { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' };
  var formatted = d.toLocaleDateString(${isVi ? "'vi-VN'" : "'en-GB'"}, opts);
  document.querySelectorAll('[data-today]').forEach(function(el) {
    el.textContent = formatted;
  });

  // Maintenance Metric Cards interactive filter & Villa Filter
  var currentFilter = null;
  var cards = document.querySelectorAll('[data-maint-filter]');
  var labels = {
    'OPEN': ${isVi ? "'Tất cả sự cố đang mở (Open)'" : "'All open reports'"},
    'URGENT': ${isVi ? "'Sự cố khẩn cấp (Urgent / P1 & P2)'" : "'Urgent incidents'"},
    'LOCKED': ${isVi ? "'Villa bị khóa bảo trì'" : "'Locked villas'"},
    'OOO': ${isVi ? "'Khóa bảo trì Out of Order (OOO)'" : "'Out of Order (OOO)'"},
    'OOS': ${isVi ? "'Khóa Out of Service (OOS)'" : "'Out of Service (OOS)'"},
    'NOLOCK': ${isVi ? "'Sự cố nhẹ (Không khóa villa)'" : "'Minor issues (No villa lock)'"}
  };

  window.applyAllMaintFilters = function() {
    var villaSelect = document.getElementById('hk-villa-select-filter');
    var villaSearch = document.getElementById('hk-villa-search-input');
    var selectedVilla = villaSelect ? villaSelect.value.trim().toLowerCase() : '';
    var searchKeyword = villaSearch ? villaSearch.value.trim().toLowerCase() : '';

    var visibleCount = 0;
    var rows = document.querySelectorAll('.issue-row-3437');
    rows.forEach(function(row) {
      var status = (row.getAttribute('data-ticket-status') || '').toUpperCase();
      var severity = (row.getAttribute('data-ticket-severity') || '').toUpperCase();
      var impact = (row.getAttribute('data-ticket-impact') || '').toUpperCase();
      var villaNum = (row.getAttribute('data-villa-number') || '').toLowerCase();

      var metricMatch = true;
      if (currentFilter === 'OPEN') {
        metricMatch = (status !== 'RESOLVED');
      } else if (currentFilter === 'URGENT') {
        metricMatch = (severity === 'CRITICAL' || severity === 'MAJOR' || severity === 'HIGH' || severity.indexOf('1') !== -1 || severity.indexOf('2') !== -1);
      } else if (currentFilter === 'LOCKED') {
        metricMatch = (impact === 'OOO' || impact === 'OOS');
      } else if (currentFilter === 'OOO') {
        metricMatch = (impact === 'OOO');
      } else if (currentFilter === 'OOS') {
        metricMatch = (impact === 'OOS');
      } else if (currentFilter === 'NOLOCK') {
        metricMatch = (impact === 'NONE' || impact === '' || impact === 'NULL');
      }

      var villaMatch = true;
      if (selectedVilla && villaNum !== selectedVilla) {
        villaMatch = false;
      }
      if (searchKeyword && villaNum.indexOf(searchKeyword) === -1) {
        villaMatch = false;
      }

      if (metricMatch && villaMatch) {
        row.style.display = 'flex';
        visibleCount++;
      } else {
        row.style.display = 'none';
      }
    });

    var banner = document.getElementById('hk-maint-filter-banner');
    var labelEl = document.getElementById('hk-maint-filter-label');
    var countEl = document.getElementById('hk-maint-filter-count');
    var emptyMsg = document.getElementById('hk-maint-empty-msg');

    if (banner && labelEl && countEl) {
      var filterParts = [];
      if (currentFilter) {
        filterParts.push(labels[currentFilter] || currentFilter);
      }
      if (selectedVilla) {
        filterParts.push('Villa ' + selectedVilla.toUpperCase());
      } else if (searchKeyword) {
        filterParts.push('Villa: ' + searchKeyword.toUpperCase());
      }

      if (filterParts.length > 0) {
        labelEl.textContent = filterParts.join(' + ');
        countEl.textContent = visibleCount;
        banner.style.display = 'flex';
      } else {
        banner.style.display = 'none';
      }
    }

    if (emptyMsg) {
      emptyMsg.style.display = (visibleCount === 0 && rows.length > 0) ? 'block' : 'none';
    }
  };

  window.clearVillaFilterOnly = function() {
    var villaSelect = document.getElementById('hk-villa-select-filter');
    var villaSearch = document.getElementById('hk-villa-search-input');
    if (villaSelect) villaSelect.value = '';
    if (villaSearch) villaSearch.value = '';
    applyAllMaintFilters();
  };

  window.clearMaintFilter = function() {
    currentFilter = null;
    cards.forEach(function(c) { c.classList.remove('hk-maint-metric-active'); });
    clearVillaFilterOnly();
  };

  cards.forEach(function(card) {
    card.addEventListener('click', function() {
      var filterType = this.getAttribute('data-maint-filter');
      if (currentFilter === filterType) {
        currentFilter = null;
        this.classList.remove('hk-maint-metric-active');
      } else {
        cards.forEach(function(c) { c.classList.remove('hk-maint-metric-active'); });
        currentFilter = filterType;
        this.classList.add('hk-maint-metric-active');
      }
      applyAllMaintFilters();

      // Smooth scroll to records panel
      var listPanel = document.querySelector('.node-3426');
      if (listPanel) {
        listPanel.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    });
  });
})();
</script>
</body>
</html>
