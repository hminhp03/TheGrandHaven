<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Housekeeping Cleaning Tasks - The Grand Haven">
  <title>${not empty msg['hk.task.title'] ? msg['hk.task.title'] : (isVi ? 'Tác vụ dọn phòng đón khách' : 'Arrival Cleaning Tasks')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3769 a { text-decoration: none; display: block; }
    .metrics-3800 {
      display: grid !important;
      grid-template-columns: repeat(3, 1fr) !important;
      gap: 18px !important;
      width: 100% !important;
      box-sizing: border-box !important;
      margin-bottom: 24px !important;
    }
    .metric-card-3804, .metric-card-3807, .metric-card-3810 {
      background: #FFFFFF !important;
      border: 1px solid #DDD8CC !important;
      border-radius: 12px !important;
      padding: 18px 24px !important;
      box-shadow: 0 1px 4px rgba(39, 41, 31, 0.04) !important;
      display: flex !important;
      flex-direction: column !important;
      justify-content: center !important;
      gap: 6px !important;
      box-sizing: border-box !important;
      min-height: 92px !important;
      cursor: pointer !important;
      transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease !important;
      user-select: none !important;
      position: relative !important;
    }
    .metric-card-3804:hover, .metric-card-3807:hover, .metric-card-3810:hover {
      transform: translateY(-2px) !important;
      box-shadow: 0 6px 16px rgba(53, 100, 78, 0.12) !important;
      border-color: #35644E !important;
    }
    .metric-card-3804:active, .metric-card-3807:active, .metric-card-3810:active {
      transform: translateY(0) !important;
    }
    .metric-card-3804.hk-metric-active, .metric-card-3807.hk-metric-active, .metric-card-3810.hk-metric-active {
      outline: 2.5px solid #35644E !important;
      background: #F4F8F5 !important;
      border-color: #35644E !important;
    }
    @media (max-width: 900px) {
      .metrics-3800 {
        grid-template-columns: 1fr !important;
        gap: 12px !important;
      }
    }
    .workspace-panels-3813 {
      display: flex !important;
      flex-direction: column !important;
      gap: 18px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .priority-task-queue-3814, .selected-task-detail-3923, .operational-panel-4030, .node-4041, .node-4084 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .rows-3824, .rows-4032, .rows-4043, .rows-4086 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .task-row-3825, .data-row-4033, .data-row-4035, .data-row-4037, .data-row-4039, .asset-row-4044, .asset-row-4054, .asset-row-4064, .asset-row-4074, .maintenance-row-4087, .maintenance-row-4097 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .action-3820 a, .action-3822 a, .action-3837 a, .action-4052 a, .action-4062 a, .action-4072 a, .action-4082 a, .action-4095 a, .action-4105 a {
      text-decoration: none;
      color: inherit;
      display: block;
    }
    .action-3820, .action-3822, .action-3837, .action-3928, .action-4052, .action-4062, .action-4072, .action-4082, .action-4095, .action-4105 {
      cursor: pointer;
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
    .task-row-active {
      background: #F4F8F5 !important;
      border-left: 4px solid #35644E !important;
    }
    .summary-3930 {
      display: flex !important;
      flex-direction: row !important;
      gap: 12px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .summary-3930 .frame-3931, .summary-3930 .frame-3934, .summary-3930 .frame-3937, .summary-3930 .frame-3940, .summary-3930 .frame-3943 {
      flex: 1 !important;
      box-sizing: border-box !important;
    }
    .checklist-3946 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .checklist-row-item {
      display: flex !important;
      flex-direction: row !important;
      justify-content: space-between !important;
      align-items: center !important;
      padding: 10px 14px !important;
      border-bottom: 1px solid #F5F2EA !important;
      background: #FFFFFF !important;
      border-radius: 6px !important;
      margin-bottom: 6px !important;
      box-sizing: border-box !important;
      cursor: pointer;
    }
    .checklist-row-item:hover {
      background: #FAF8F5 !important;
    }
    .chk-input {
      width: 18px;
      height: 18px;
      accent-color: #35644E;
      cursor: pointer;
      margin-right: 12px;
    }
    .notes-textarea-fld {
      width: 100%;
      border: 1px solid #DDD8CC;
      border-radius: 8px;
      padding: 10px 14px;
      font-size: 13.5px;
      font-family: inherit;
      box-sizing: border-box;
      background: #FAFAF8;
      color: #27291F;
      margin-top: 8px;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>

<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="41-cleaning-task-3760">

  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-3761">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-3762">
      <p class="text-3763"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3764"><span class="text-white">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}</span></p>
    </div>
    </a>
    <div class="workspace-3765">
      <p class="text-3766"><span class="text-white"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
    </div>
    <div class="navigation-links-3769">
      <a href="${pageContext.request.contextPath}/housekeeping/dashboard">
        <div class="navigation-item-3770">
          <p class="text-3771"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/tasks">
        <div class="navigation-item-3772 hk-nav-active">
          <p class="text-3773"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}</span></p>
        </div>
      </a>
      <c:if test="${sessionScope.role ne 'RECEPTIONIST'}">
        <a href="${pageContext.request.contextPath}/housekeeping/minibar">
          <div class="navigation-item-3774">
            <p class="text-3775"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}</span></p>
          </div>
        </a>
        <a href="${pageContext.request.contextPath}/housekeeping/laundry">
          <div class="navigation-item-3776">
            <p class="text-3777"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}</span></p>
          </div>
        </a>
      </c:if>
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
        <div class="navigation-item-3778">
          <p class="text-3779"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-3780">
      <p class="text-3781"><span class="text-white">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-3782"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3783"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-3784">
      <p class="text-3785"></p>
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-3787">
    <!-- Top Bar with Segmented Pill Language Switch -->
    <div class="top-bar-3788">
      <p class="text-3789"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-3790">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>

    <!-- Content Area matching Figma 41 -->
    <div class="content-3795">

      <!-- Flash Notification Banners -->
      <c:if test="${not empty param.completed}">
        <div style="background: #EBF5F0; border: 1.5px solid #35644E; color: #1B3C2B; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; display: flex; align-items: center; gap: 10px; width: 100%; box-sizing: border-box;">
          <span>
            <c:choose>
              <c:when test="${isVi}">Đã hoàn thành dọn dẹp và cập nhật trạng thái phòng sang <strong>Clean (Sạch)</strong> thành công cho tác vụ #<c:out value="${param.completed}"/>!</c:when>
              <c:otherwise>Cleaning task #<c:out value="${param.completed}"/>&nbsp;completed and room marked <strong>Clean</strong> successfully!</c:otherwise>
            </c:choose>
          </span>
        </div>
      </c:if>
      <c:if test="${not empty param.saved}">
        <div style="background: #EBF5F0; border: 1.5px solid #35644E; color: #1B3C2B; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; display: flex; align-items: center; gap: 10px; width: 100%; box-sizing: border-box;">
          <span>
            <c:choose>
              <c:when test="${isVi}">
                Đã lưu tiến độ dọn phòng thành công! (Đã tick <c:out value="${not empty param.savedCount ? param.savedCount : 0}"/> mục, bạn có thể tiếp tục dọn dẹp hoặc quay lại sau)
              </c:when>
              <c:otherwise>
                Cleaning progress saved successfully! (<c:out value="${not empty param.savedCount ? param.savedCount : 0}"/> items completed)
              </c:otherwise>
            </c:choose>
          </span>
        </div>
      </c:if>
      <c:if test="${not empty taskError}">
        <div style="background: #FEF3F2; border: 1.5px solid #B42318; color: #B42318; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; display: flex; align-items: center; gap: 10px; width: 100%; box-sizing: border-box;">
          <span><c:out value="${taskError}"/></span>
        </div>
      </c:if>

      <!-- Page Heading -->
      <div class="page-heading-3796">
        <p class="text-3797"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</span></p>
        <p class="text-3798"><span class="text-rgb-39-41-31">${not empty msg['hk.task.title'] ? msg['hk.task.title'] : (isVi ? 'Tác vụ dọn phòng đón khách' : 'Arrival Cleaning Tasks')}</span></p>
      </div>

      <!-- Metrics -->
      <div class="metrics-3800">
        <div class="metric-card-3804" data-metric-filter="occupied" title="${isVi ? 'Nhấn để lọc phòng đang ở / bẩn' : 'Click to filter occupied / dirty'}">
          <p class="text-3805"><span class="text-rgb-76-74-56"><c:out value="${dashboard.occupiedDirtyCount}"/>&nbsp;${not empty msg['hk.task.metric.occupied_rooms'] ? msg['hk.task.metric.occupied_rooms'] : (isVi ? 'đang ở / cần dọn' : 'occupied / dirty')}</span></p>
          <p class="text-3806"><span class="text-rgb-53-100-78">${not empty msg['hk.task.metric.occupied_sub'] ? msg['hk.task.metric.occupied_sub'] : (isVi ? 'Dọn hàng ngày · tổng vệ sinh' : 'Daily turnover · deep cleans')}</span></p>
        </div>
        <div class="metric-card-3807" data-metric-filter="departure" title="${isVi ? 'Nhấn để lọc phòng khách trả' : 'Click to filter departure cleans'}">
          <p class="text-3808"><span class="text-rgb-76-74-56"><c:out value="${dashboard.departureCleanCount}"/>&nbsp;${not empty msg['hk.task.metric.departure_rooms'] ? msg['hk.task.metric.departure_rooms'] : (isVi ? 'phòng khách trả' : 'departure cleans')}</span></p>
          <p class="text-3809"><span class="text-rgb-53-100-78"><c:out value="${dashboard.departureInProgressCount}"/>&nbsp;${isVi ? 'đang dọn' : 'in progress'} · <c:out value="${dashboard.departurePendingCount}"/>&nbsp;${isVi ? 'chờ dọn' : 'pending'}</span></p>
        </div>
        <div class="metric-card-3810" data-metric-filter="complete" title="${isVi ? 'Nhấn để lọc phòng đã hoàn thành / sẵn sàng' : 'Click to filter complete / ready'}">
          <p class="text-3811"><span class="text-rgb-76-74-56"><c:out value="${dashboard.completionPercentage}"/>%&nbsp;${not empty msg['hk.task.metric.completion_rooms'] ? msg['hk.task.metric.completion_rooms'] : (isVi ? 'hoàn tất' : 'complete')}</span></p>
          <p class="text-3812"><span class="text-rgb-53-100-78"><c:out value="${fn:length(dashboard.completedToday)}"/>&nbsp;${isVi ? 'trên' : 'of'}&nbsp;<c:out value="${fn:length(dashboard.completedToday) + dashboard.totalTaskCount}"/>&nbsp;${isVi ? 'phòng đã dọn' : 'rooms cleaned today'}</span></p>
        </div>
      </div>

      <!-- 100% Figma Workspace Panels -->
      <div class="workspace-panels-3813">

        <!-- Panel 1: Priority task queue -->
        <div class="priority-task-queue-3814">
          <div class="panel-header-3815">
            <div class="title-block-3816">
              <p class="text-3817"><span class="text-rgb-39-41-31">${not empty msg['hk.task.queue_title'] ? msg['hk.task.queue_title'] : (isVi ? 'Hàng đợi dọn phòng ưu tiên' : 'Priority task queue')}</span></p>
            </div>
            <div class="quick-actions-3819" style="display: flex; gap: 8px; align-items: center;">
              <button type="button" id="btnToggleCleanRooms" onclick="toggleCleanRooms()" style="background: #FAFAF8; border: 1px solid #DDD8CC; border-radius: 6px; padding: 6px 14px; font-size: 12.5px; font-weight: 600; color: #35644E; cursor: pointer; display: inline-flex; align-items: center; height: 36px; transition: all 0.2s ease;">
                <span id="toggleCleanText">${isVi ? 'Xem cả phòng sạch' : 'Show clean rooms'}</span>
              </button>
              <div class="action-3820">
                <a href="${pageContext.request.contextPath}/housekeeping/dashboard/export">
                  <p class="text-3821"><span class="text-rgb-39-41-31">${not empty msg['hk.task.export'] ? msg['hk.task.export'] : (isVi ? 'Xuất file' : 'Export')}</span></p>
                </a>
              </div>
              <div class="action-3822">
                <a href="${pageContext.request.contextPath}/housekeeping/tasks">
                  <p class="text-3823"><span class="text-rgb-248-246-239">${not empty msg['hk.task.open_queue'] ? msg['hk.task.open_queue'] : (isVi ? 'Mở hàng đợi' : 'Open queue')}</span></p>
                </a>
              </div>
            </div>
          </div>

          <!-- Active Metric Filter Banner -->
          <div id="hk-metric-filter-banner" style="display: none; align-items: center; justify-content: space-between; padding: 10px 16px; background: #E7EFEA; border: 1px solid #35644E; border-radius: 8px; margin: 12px 0 14px 0; font-size: 13px; color: #27291F;">
            <span style="font-weight: 500;">
              ${isVi ? 'Đang lọc theo thẻ:' : 'Filtered by metric:'} <strong id="hk-metric-filter-label" style="color: #35644E;"></strong> · <span id="hk-metric-filter-count"></span> ${isVi ? 'tác vụ' : 'tasks'}
            </span>
            <button type="button" onclick="clearMetricFilter()" style="background: none; border: none; color: #B42318; font-weight: 700; cursor: pointer; font-size: 12px; padding: 4px 8px;">
              ${isVi ? 'Bỏ lọc thẻ' : 'Reset filter'}
            </button>
          </div>
          <div id="hk-metric-empty-msg" style="display: none; padding: 36px 16px; text-align: center; color: #74756D;">
            <p style="margin: 0; font-size: 13.5px;">${isVi ? 'Không có tác vụ nào thuộc nhóm này trong hàng đợi.' : 'No tasks in the queue matching this metric.'}</p>
          </div>

          <div class="rows-3824">
            <c:set var="renderedAny" value="false"/>
            <c:set var="taskList" value="${not empty priorityOrderedTasks ? priorityOrderedTasks : dashboard.priorityOrderedQueue}"/>

            <!-- BR-08: Hàng đợi dọn phòng sắp xếp theo mức độ ưu tiên từ cao tới thấp (P1 -> P2 -> P3) -->
            <c:forEach var="item" items="${taskList}">
              <c:set var="renderedAny" value="true"/>
              <c:set var="isCleanRoom" value="${(item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN') and (empty item.taskId or item.taskId == 0)}"/>
              <div class="task-row-3825 <c:if test='${not empty task and task.card.taskId == item.taskId}'>task-row-active</c:if>"
                   data-task-type="${item.taskType}"
                   data-arrival="${item.arrivalToday}"
                   data-status="${item.cleaningStatus}"
                   data-priority="${item.priority}"
                   data-clean="${isCleanRoom}"
                   <c:if test="${isCleanRoom}">style="display: none;"</c:if>>
                <div class="task-3826">
                  <p class="text-3827"><span class="text-rgb-39-41-31">
                    Villa <c:out value="${item.villaNumber}"/> ·
                    <c:choose>
                      <c:when test="${isCleanRoom}">
                        <span style="color: #35644E; font-weight: 600;">${isVi ? 'Phòng sạch sẵn sàng' : 'Ready for guests'}</span>
                      </c:when>
                      <c:when test="${item.taskType eq 'STAYOVER_SERVICE'}">${isVi ? 'Dọn phòng khách đang ở' : 'Stayover service'}</c:when>
                      <c:when test="${item.taskType eq 'DEPARTURE_CLEAN'}">${item.arrivalToday ? (isVi ? 'Dọn phòng đón khách' : 'Arrival clean') : (isVi ? 'Dọn phòng khách trả' : 'Departure clean')}</c:when>
                      <c:when test="${item.taskType eq 'POST_MAINTENANCE_CLEAN'}">${isVi ? 'Dọn sau bảo trì' : 'Post-maintenance clean'}</c:when>
                      <c:otherwise><span style="color: #35644E; font-weight: 600;">${isVi ? 'Phòng sạch' : 'Clean'}</span></c:otherwise>
                    </c:choose>
                  </span></p>
                  <p class="text-3828"><span class="text-rgb-116-117-109">
                    <c:choose>
                      <c:when test="${not empty item.taskId and item.taskId > 0}">HK-<c:out value="${item.taskId}"/></c:when>
                      <c:otherwise>Room #<c:out value="${item.villaId}"/></c:otherwise>
                    </c:choose>
                    · ${not empty msg['hk.dash.item.due'] ? msg['hk.dash.item.due'] : (isVi ? 'Hạn xong' : 'Due')}&nbsp;<c:out value="${item.dueAt != null ? fn:substring(item.dueAt, 11, 16) : '15:00'}"/> · 
                    <c:choose>
                      <c:when test="${not empty item.assigneeName and not empty sessionScope.user and item.assigneeName eq sessionScope.user.fullName}">
                        <span style="font-weight: 600; color: #35644E;"><c:out value="${sessionScope.user.fullName}"/></span>
                      </c:when>
                      <c:when test="${item.lane eq 'MY_TASKS'}">
                        <span style="font-weight: 600; color: #35644E;"><c:out value="${not empty item.assigneeName ? item.assigneeName : (isVi ? 'Tôi' : 'Me')}"/></span>
                      </c:when>
                      <c:when test="${not empty item.assigneeName}">
                        <c:out value="${item.assigneeName}"/>
                      </c:when>
                      <c:otherwise>
                        <span style="color: #B42318; font-style: italic;">${not empty msg['hk.dash.item.unassigned'] ? msg['hk.dash.item.unassigned'] : (isVi ? 'Chưa phân công' : 'Unassigned')}</span>
                      </c:otherwise>
                    </c:choose>
                  </span></p>
                </div>
                <div class="priority-3829">
                  <p class="text-3830"><span class="text-rgb-116-117-109">${not empty msg['hk.dash.col.priority'] ? msg['hk.dash.col.priority'] : (isVi ? 'Ưu tiên' : 'Priority')}</span></p>
                  <div class="frame-3831">
                    <p class="text-3832">
                      <c:choose>
                        <c:when test="${item.priority eq 'HIGH'}"><span class="text-rgb-180-35-24" style="font-weight: 700;">P1</span></c:when>
                        <c:when test="${item.priority eq 'MEDIUM'}"><span class="text-rgb-138-90-0" style="font-weight: 700;">P2</span></c:when>
                        <c:otherwise><span class="text-rgb-76-74-56" style="font-weight: 700;">P3</span></c:otherwise>
                      </c:choose>
                    </p>
                  </div>
                </div>
                <div class="status-3833">
                  <p class="text-3834"><span class="text-rgb-116-117-109">${not empty msg['hk.dash.col.status'] ? msg['hk.dash.col.status'] : (isVi ? 'Trạng thái' : 'Status')}</span></p>
                  <div class="frame-3835">
                    <p class="text-3836">
                      <c:choose>
                        <c:when test="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN'}">
                          <span style="color: #35644E; font-weight: 700;">${isVi ? 'Sạch' : 'Clean'}</span>
                        </c:when>
                        <c:when test="${item.cleaningStatus eq 'In Progress' or item.cleaningStatus eq 'IN_PROGRESS'}">
                          <span style="color: #8A5A00; font-weight: 700;">${isVi ? 'Đang dọn' : 'In progress'}</span>
                        </c:when>
                        <c:otherwise>
                          <span style="color: #B42318; font-weight: 700;">${isVi ? 'Chưa dọn' : 'Dirty'}</span>
                        </c:otherwise>
                      </c:choose>
                    </p>
                  </div>
                </div>
                <div class="action-3837" style="<c:if test='${empty item.taskId and not item.claimable}'>background:#FAFAF8; border:1px solid #DDD8CC;</c:if>">
                  <c:choose>
                    <c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
                      <span style="font-size: 11.5px; color: #74756D; padding: 4px 8px; font-weight: 500;">${isVi ? 'Chỉ xem' : 'View only'}</span>
                    </c:when>
                    <c:when test="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN'}">
                      <span style="font-size: 11.5px; font-weight: 700; color: #35644E; padding: 5px 12px; background: #E7EFEA; border-radius: 6px; border: 1px solid #D0E1D4; display: inline-flex; align-items: center; white-space: nowrap;">
                        ${isVi ? 'Phòng sạch' : 'Clean'}
                      </span>
                    </c:when>
                    <c:when test="${item.claimable}">
                      <%-- [ĐIỀU HƯỚNG] FORM nhận việc trong danh sách — POST /housekeeping/tasks/start
                           → Servlet xử lý   : HousekeepingDashboardServlet.java doPost() dòng 145
                           → Sau khi gửi     : redirect (HousekeepingDashboardServlet.java dòng 151) tới /housekeeping/tasks/detail?taskId=<mã tác vụ vừa nhận>
                           → Nghiệp vụ BR-08: Gán nhân viên buồng phòng đang đăng nhập (sessionScope.user) làm người phụ trách
                           → Khóa dữ liệu    : Pessimistic Lock (WITH UPDLOCK, ROWLOCK) chống nhận trùng phòng giữa 2 nhân viên
                           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/start Status 302, Response Headers > Location = /housekeeping/tasks/detail?taskId=...
                      --%>
                      <form method="post" action="${pageContext.request.contextPath}/housekeeping/tasks/start" style="margin: 0;">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                        <c:choose>
                          <c:when test="${item.spaRoom}"><input type="hidden" name="treatmentRoomId" value="${item.treatmentRoomId}"></c:when>
                          <c:otherwise><input type="hidden" name="villaId" value="${item.villaId}"></c:otherwise>
                        </c:choose>
                        <button type="submit" class="hk-btn-clean">
                          <p class="text-3838"><span class="text-rgb-248-246-239">${not empty msg['hk.dash.btn.claim'] ? msg['hk.dash.btn.claim'] : (isVi ? 'Nhận việc' : 'Claim')}</span></p>
                        </button>
                      </form>
                    </c:when>
                    <c:when test="${not empty item.taskId}">
                      <%-- [ĐIỀU HƯỚNG] LINK mở chi tiết tác vụ — GET /housekeeping/tasks/detail?taskId=...
                           → Servlet xử lý   : CompleteCleaningTaskServlet.java doGet() dòng 66
                           → Sau khi bấm     : forward (CompleteCleaningTaskServlet.java dòng 121) tới /views/housekeeping/cleaning-task-detail.jsp hiển thị checklist
                           → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/tasks/detail?taskId=... Status 200
                      --%>
                      <a href="${pageContext.request.contextPath}/housekeeping/tasks/detail?taskId=${item.taskId}">
                        <p class="text-3838"><span class="text-rgb-248-246-239">
                          <c:choose>
                            <c:when test="${not empty task and task.card.taskId == item.taskId}">${not empty msg['hk.task.active_badge'] ? msg['hk.task.active_badge'] : (isVi ? 'Đang chọn' : 'Selected')}</c:when>
                            <c:otherwise>${not empty msg['hk.dash.btn.open_task'] ? msg['hk.dash.btn.open_task'] : (isVi ? 'Mở tác vụ' : 'Open task')}</c:otherwise>
                          </c:choose>
                        </span></p>
                      </a>
                    </c:when>
                    <c:otherwise>
                      <%-- [ĐIỀU HƯỚNG] LINK xem xét bảo trì — GET /housekeeping/maintenance
                           → Servlet xử lý   : ReportMaintenanceServlet.java doGet() dòng 55
                           → Sau khi bấm     : forward (ReportMaintenanceServlet.java dòng 173) tới /views/housekeeping/maintenance-list.jsp
                           → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/maintenance Status 200
                      --%>
                      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
                        <p class="text-3838"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.btn.review'] ? msg['hk.dash.btn.review'] : (isVi ? 'Xem xét' : 'Review')}</span></p>
                      </a>
                    </c:otherwise>
                  </c:choose>
                </div>
              </div>
            </c:forEach>

            <c:if test="${not renderedAny}">
              <div style="padding: 24px; text-align: center; color: #74756D; font-size: 13.5px;">
                ${not empty msg['hk.dash.empty_queue'] ? msg['hk.dash.empty_queue'] : (isVi ? 'Hiện không có tác vụ dọn phòng nào trong hàng đợi.' : 'No cleaning tasks currently in queue.')}
              </div>
            </c:if>
          </div>
        </div>

        <!-- Panel 2: Selected task detail -->
        <div class="selected-task-detail-3923">
          <c:choose>
            <c:when test="${not empty task}">
              <%-- [ĐIỀU HƯỚNG] FORM checklist dọn phòng — POST /housekeeping/tasks/complete
                   → Servlet xử lý   : CompleteCleaningTaskServlet.java doPost() dòng 132
                   → Nút "Lưu tiến độ" (action=save): redirect GET /housekeeping/tasks?taskId=<id>&saved=true (dòng 171)
                   → Nút "Xác nhận phòng Sạch" (action=complete): redirect GET /housekeeping/tasks?completed=<id> (dòng 185)
                   → Nghiệp vụ BR-11: completeTask() kiểm tra bắt buộc 100% Checklist phải được tích chọn (HousekeepingServiceImpl.java dòng 733)
                   → Nghiệp vụ BR-09: Chặn hoàn tất nếu villa đang có báo hỏng chưa sửa (HousekeepingServiceImpl.java dòng 744)
                   → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/complete Status 302, Response Headers > Location = /housekeeping/tasks?...
              --%>
              <form method="post" action="${pageContext.request.contextPath}/housekeeping/tasks/complete" id="completeTaskForm" style="width: 100%; display: flex; flex-direction: column; gap: 14px;">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                <input type="hidden" name="taskId" value="<c:out value='${task.card.taskId}'/>">

                <c:if test="${task.card.status eq 'PENDING' and sessionScope.staffRole ne 'MAINTENANCE_STAFF'}">
                  <div style="background: #FFF9E6; border: 1px solid #FFE082; color: #8A6D00; padding: 12px 16px; border-radius: 8px; font-size: 13.5px; display: flex; align-items: center; gap: 10px;">
                    <span><strong>${isVi ? 'Tác vụ đang chờ tiếp nhận:' : 'Task pending claim:'}</strong> ${isVi ? 'Vui lòng nhấn nút "Nhận việc" ở góc phải để bắt đầu thực hiện.' : 'Please click "Claim task" button on the top right to start.'}</span>
                  </div>
                </c:if>

                <div class="panel-header-3924">
                  <div class="title-block-3925">
                    <p class="text-3926"><span class="text-rgb-39-41-31">${not empty msg['hk.task.detail_title'] ? fn:replace(msg['hk.task.detail_title'], '{0}', task.card.villaNumber) : 'Villa '}<c:if test="${empty msg['hk.task.detail_title']}"><c:out value="${task.card.villaNumber}"/></c:if></span></p>
                    <p class="text-3927"><span class="text-rgb-116-117-109">HK-<c:out value="${task.card.taskId}"/> · Villa <c:out value="${task.card.villaNumber}"/> · <c:choose><c:when test="${task.card.taskType eq 'STAYOVER_SERVICE'}">${isVi ? 'Dọn phòng khách đang ở' : 'Stayover service'}</c:when><c:when test="${task.card.taskType eq 'DEPARTURE_CLEAN'}">${isVi ? 'Dọn phòng khách trả' : 'Departure clean'}</c:when><c:when test="${task.card.taskType eq 'POST_MAINTENANCE_CLEAN'}">${isVi ? 'Dọn sau bảo trì' : 'Post-maintenance clean'}</c:when><c:otherwise><c:out value="${task.card.taskType}"/></c:otherwise></c:choose> · ${not empty msg['hk.task.owner_label'] ? msg['hk.task.owner_label'] : (isVi ? 'Người phụ trách' : 'Owner')}: <c:choose><c:when test="${task.card.status eq 'PENDING'}">${isVi ? 'Chưa phân công' : 'Unassigned'}</c:when><c:when test="${not empty task.card.assigneeName}"><c:out value="${task.card.assigneeName}"/></c:when><c:when test="${not empty sessionScope.user.fullName}"><c:out value="${sessionScope.user.fullName}"/></c:when><c:otherwise>${isVi ? 'Chưa phân công' : 'Unassigned'}</c:otherwise></c:choose></span></p>
                  </div>
                  <div class="action-3928">
                    <c:choose>
                      <c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
                        <span style="background: #FEF3C7; color: #92400E; padding: 5px 12px; border-radius: 6px; font-size: 12px; font-weight: 600;">${isVi ? 'Chỉ xem' : 'Read-only'}</span>
                      </c:when>
                      <c:when test="${task.card.status eq 'PENDING'}">
                        <button type="button" class="hk-btn-clean" onclick="claimCurrentTask(<c:out value='${task.card.villaId}'/>, 0)" style="cursor: pointer; background: #35644E; border: none; border-radius: 6px; padding: 6px 14px;">
                          <p class="text-3929"><span class="text-rgb-248-246-239">${isVi ? 'Nhận việc' : 'Claim task'}</span></p>
                        </button>
                      </c:when>
                      <c:otherwise>
                        <%-- [ĐIỀU HƯỚNG] NÚT "Lưu tiến độ" trên thanh tiêu đề — POST /housekeeping/tasks/complete (action=save)
                             → Servlet xử lý   : CompleteCleaningTaskServlet.java doPost() dòng 132 (nhánh dòng 166: action=save)
                             → Sau khi gửi     : redirect (CompleteCleaningTaskServlet.java dòng 171) tới /housekeeping/tasks?taskId=<id>&saved=true&savedCount=<count>
                             → Nghiệp vụ BR-11: Lưu tạm các ô checklist đã tích vào DB (bảng housekeeping_task_checklist), không đổi trạng thái phòng
                             → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/complete Status 302, Response Headers > Location = /housekeeping/tasks?taskId=...&saved=true
                        --%>
                        <button type="submit" name="action" value="save" class="hk-btn-clean" <c:if test="${not empty task.openReportId}">disabled</c:if> style="cursor: pointer; background: transparent; border: none; padding: 0;">
                          <p class="text-3929"><span class="text-rgb-248-246-239">${not empty msg['hk.task.save_progress'] ? msg['hk.task.save_progress'] : (isVi ? 'Lưu tiến độ' : 'Save progress')}</span></p>
                        </button>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </div>

                <div class="summary-3930">
                  <div class="frame-3931">
                    <p class="text-3932"><span class="text-rgb-116-117-109">${not empty msg['hk.task.status_label'] ? msg['hk.task.status_label'] : (isVi ? 'Trước dọn' : 'Before')}</span></p>
                    <p class="text-3933"><span class="text-rgb-39-41-31"><c:choose><c:when test="${task.card.status eq 'IN_PROGRESS'}">${isVi ? 'Đang dọn' : 'In progress'}</c:when><c:when test="${task.card.status eq 'PENDING'}">${isVi ? 'Chờ dọn' : 'Pending'}</c:when><c:otherwise>${not empty msg['hk.task.before_status'] ? msg['hk.task.before_status'] : (isVi ? 'Chưa dọn' : 'Dirty')}</c:otherwise></c:choose></span></p>
                  </div>
                  <div class="frame-3934">
                    <p class="text-3935"><span class="text-rgb-116-117-109">${not empty msg['hk.task.owner_label'] ? msg['hk.task.owner_label'] : (isVi ? 'Phụ trách' : 'Owner')}</span></p>
                    <p class="text-3936"><span class="text-rgb-39-41-31"><c:choose><c:when test="${task.card.status eq 'PENDING'}">${isVi ? 'Chưa phân công' : 'Unassigned'}</c:when><c:when test="${not empty task.card.assigneeName}"><c:out value="${task.card.assigneeName}"/></c:when><c:when test="${not empty sessionScope.user.fullName}"><c:out value="${sessionScope.user.fullName}"/></c:when><c:otherwise>${isVi ? 'Chưa phân công' : 'Unassigned'}</c:otherwise></c:choose></span></p>
                  </div>
                  <div class="frame-3937">
                    <p class="text-3938"><span class="text-rgb-116-117-109">ETA</span></p>
                    <p class="text-3939"><span class="text-rgb-39-41-31"><c:out value="${task.card.assignedAt != null ? fn:substring(task.card.assignedAt, 11, 16) : '14:10'}"/></span></p>
                  </div>
                  <div class="frame-3940">
                    <p class="text-3941"><span class="text-rgb-116-117-109">${not empty msg['hk.task.due_label'] ? msg['hk.task.due_label'] : (isVi ? 'Hạn xong' : 'Due')}</span></p>
                    <p class="text-3942"><span class="text-rgb-39-41-31">13:30</span></p>
                  </div>
                  <div class="frame-3943">
                    <p class="text-3944"><span class="text-rgb-116-117-109">${not empty msg['hk.dash.col.priority'] ? msg['hk.dash.col.priority'] : (isVi ? 'Ưu tiên' : 'Priority')}</span></p>
                    <p class="text-3945"><span class="text-rgb-39-41-31">
                      <c:choose>
                        <c:when test="${task.card.priority eq 'HIGH'}">P1</c:when>
                        <c:when test="${task.card.priority eq 'MEDIUM'}">P2</c:when>
                        <c:otherwise>P3</c:otherwise>
                      </c:choose>
                    </span></p>
                  </div>
                </div>

                <!-- Detailed Checklist with Interactive Checkboxes -->
                <div class="checklist-3946">
                  <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                    <p class="text-3947" style="margin: 0;"><span class="text-rgb-116-117-109">${not empty msg['hk.task.checklist_title'] ? msg['hk.task.checklist_title'] : (isVi ? 'Danh mục kiểm tra chi tiết' : 'Detailed checklist')}</span></p>
                    <c:if test="${empty task.openReportId}">
                      <button type="button" onclick="document.querySelectorAll('input[name=checked]').forEach(function(c){c.checked=true;});"
                              style="background:#E8EDE9; border:1px solid #35644E; color:#35644E; border-radius:4px; padding:3px 8px; font-size:11px; font-weight:600; cursor:pointer;">
                        ${not empty msg['hk.task.check_all'] ? msg['hk.task.check_all'] : (isVi ? 'Chọn tất cả' : 'Check all')}
                      </button>
                    </c:if>
                  </div>

                  <c:forEach var="check" items="${task.checklist}">
                    <label class="checklist-row-item" for="chk_${fn:escapeXml(check.code)}">
                      <div style="display: flex; align-items: center;">
                        <input type="checkbox" name="checked" value="${fn:escapeXml(check.code)}" id="chk_${fn:escapeXml(check.code)}"
                               class="chk-input" ${check.checked ? 'checked' : ''} <c:if test="${not empty task.openReportId or sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">disabled</c:if>>
                        <p class="text-3951" style="margin: 0;"><span class="text-rgb-39-41-31"><c:out value="${isVi ? check.label : check.labelEn}"/></span></p>
                      </div>
                      <div class="frame-3952" style="background: #E8EDE9; padding: 2px 8px; border-radius: 4px;">
                        <p class="text-3953" style="margin: 0;"><span class="text-rgb-53-100-78">${not empty msg['hk.task.required'] ? msg['hk.task.required'] : (isVi ? 'Bắt buộc' : 'Required')}</span></p>
                      </div>
                    </label>
                  </c:forEach>
                </div>

                <!-- Completion Notes with Form Textarea -->
                <div class="completion-notes-4002" style="width: 100%; box-sizing: border-box; padding: 16px; background: #F5F2EA; border: 1px solid #DDD8CC; border-radius: 8px; display: flex; flex-direction: column; gap: 8px;">
                  <p class="text-4003" style="margin: 0;"><span class="text-rgb-116-117-109">${not empty msg['hk.task.notes_label'] ? msg['hk.task.notes_label'] : (isVi ? 'Ghi chú hoàn tất' : 'Completion notes')}</span></p>
                  <textarea name="note" rows="3" maxlength="500" class="notes-textarea-fld"
                            placeholder="${not empty msg['hk.task.notes_placeholder'] ? msg['hk.task.notes_placeholder'] : (isVi ? 'Nhập ghi chú về tình trạng phòng…' : 'Enter notes regarding room condition…')}"
                            style="width: 100%; box-sizing: border-box; border: 1px solid #DDD8CC; border-radius: 6px; padding: 10px 14px; font-size: 13.5px; font-family: inherit; background: #FFFFFF; color: #27291F; resize: vertical; min-height: 80px; margin: 0;"
                            <c:if test="${not empty task.openReportId or sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">disabled</c:if>><c:out value="${task.savedNote}"/></textarea>
                </div>

                <div id="checklistCompletionModal" hidden role="presentation" style="position:fixed; inset:0; z-index:10000; padding:20px; background:rgba(26,33,27,0.50);">
  <div id="checklistCompletionDialog" role="alertdialog" aria-modal="true" aria-labelledby="checklistCompletionTitle" aria-describedby="checklistCompletionMessage" tabindex="-1" style="width:min(100%,480px); box-sizing:border-box; margin:auto; background:#FFFFFF; border:1px solid #E7E1D5; border-radius:14px; padding:24px; box-shadow:0 18px 55px rgba(25,32,26,0.24);">
    <div style="display:flex; align-items:flex-start; gap:14px;">
      <span aria-hidden="true" style="display:inline-flex; flex:0 0 34px; height:34px; align-items:center; justify-content:center; border-radius:50%; background:#FEF3C7; color:#9A6700; font-size:20px; font-weight:800;">!</span>
      <div style="flex:1;">
        <h2 id="checklistCompletionTitle" style="margin:2px 0 8px; color:#27291F; font-size:19px; line-height:1.35;">${isVi ? 'Chưa thể xác nhận phòng sạch' : 'Room not ready to mark clean'}</h2>
        <p id="checklistCompletionMessage" style="margin:0; color:#55574F; font-size:14px; line-height:1.6;"></p>
      </div>
    </div>
    <div style="display:flex; justify-content:flex-end; margin-top:22px;">
      <button type="button" id="checklistCompletionClose" style="min-width:100px; border:0; border-radius:8px; padding:10px 18px; background:#35644E; color:#FFFFFF; font:600 14px inherit; cursor:pointer;">${isVi ? 'Đã hiểu' : 'Got it'}</button>
    </div>
  </div>
</div>
                <!-- Actions -->
                <div style="margin-top: 18px; display: flex; flex-direction: column; gap: 12px; width: 100%;">
                  <c:choose>
                    <c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
                      <div style="background:#FEF3C7; border:1.5px solid #F59E0B; border-radius:8px; padding:12px 16px; font-size:13.5px; color:#92400E; display:flex; align-items:center; gap:8px;">
                        <span><strong>${isVi ? 'Chế độ Chỉ đọc:' : 'Read-only mode:'}</strong> ${isVi ? 'Nhân viên bảo trì không có quyền nhận việc hoặc hoàn tất dọn phòng.' : 'Maintenance staff cannot claim or complete cleaning tasks.'}</span>
                      </div>
                    </c:when>

                    <c:when test="${task.card.status eq 'PENDING'}">
                      <button type="button" onclick="claimCurrentTask(<c:out value='${task.card.villaId}'/>, 0)" 
                              style="width: 100%; border: none; cursor: pointer; background: #35644E; color: #FFFFFF; border-radius: 8px; padding: 13px 20px; font-size: 14px; font-weight: 700; font-family: inherit; box-shadow: 0 2px 6px rgba(53,100,78,0.25); transition: all 0.2s; display: flex; align-items: center; justify-content: center;">
                        ${isVi ? 'Nhận việc này để bắt đầu dọn phòng' : 'Claim this task to start cleaning'}
                      </button>
                    </c:when>

                    <c:otherwise>
                      <%-- [ĐIỀU HƯỚNG] NÚT "Lưu tiến độ và xác nhận phòng Sạch" — POST /housekeeping/tasks/complete (action=complete)
                           → Servlet xử lý   : CompleteCleaningTaskServlet.java doPost() dòng 132 (nhánh dòng 177: action=complete)
                           → Sau khi gửi     : redirect (CompleteCleaningTaskServlet.java dòng 185) tới /housekeeping/tasks?completed=<id>
                           → Nghiệp vụ BR-11: Bắt buộc 100% Checklist phải được tích chọn (HousekeepingServiceImpl.java dòng 733). Nếu thiếu mục: modal cảnh báo bật lên chặn submit
                           → Nghiệp vụ BR-09: Chặn hoàn tất nếu villa đang có sự cố bảo trì chưa đóng (HousekeepingServiceImpl.java dòng 744)
                           → Sau thành công  : Trạng thái phòng chuyển sang 'Clean' (hoặc 'Inspected'), sẵn sàng đón khách mới
                           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/complete Status 302, Response Headers > Location = /housekeeping/tasks?completed=...
                      --%>
                      <button type="submit" name="action" value="complete"
                              style="width: 100%; box-sizing: border-box; background: #35644E; border: none; color: #FFFFFF; border-radius: 8px; padding: 13px 22px; font-weight: 700; font-size: 14px; font-family: inherit; cursor: pointer; box-shadow: 0 2px 6px rgba(53,100,78,0.25); transition: all 0.2s; display: flex; align-items: center; justify-content: center;"
                              <c:if test="${not empty task.openReportId}">disabled</c:if>>
                        ${not empty msg['hk.task.btn_complete'] ? msg['hk.task.btn_complete'] : (isVi ? 'Lưu tiến độ và xác nhận phòng Sạch' : 'Save progress and mark room Clean')}
                      </button>
                    </c:otherwise>
                  </c:choose>

                  <%-- [ĐIỀU HƯỚNG] LINK "Báo sự cố hư hại & khóa villa" — GET /housekeeping/maintenance/new?villaId=...
                       → Servlet xử lý   : ReportMaintenanceServlet.java doGet() dòng 55
                       → Sau khi bấm     : forward (ReportMaintenanceServlet.java dòng 169) tới /views/housekeeping/maintenance-create.jsp kèm villaId được chọn sẵn
                       → Nghiệp vụ BR-09: Chuyển sang màn hình tạo báo cáo hư hại cho villa này (kèm phân tích tác động khóa OOS/OOO)
                       → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/maintenance/new?villaId=... Status 200
                  --%>
                  <a href="${pageContext.request.contextPath}/housekeeping/maintenance/new?villaId=${task.card.villaId}" 
                     style="display: flex; align-items: center; justify-content: center; width: 100%; box-sizing: border-box; background: #FFF9F9; border: 1.5px solid #FCA5A5; color: #B91C1C; border-radius: 8px; padding: 11px 18px; text-decoration: none; font-size: 13.5px; font-weight: 600; font-family: inherit; transition: all 0.2s; box-shadow: 0 1px 2px rgba(185,28,28,0.05);">
                    ${not empty msg['hk.task.btn_report_maint'] ? msg['hk.task.btn_report_maint'] : (isVi ? 'Báo sự cố hư hại & khóa villa' : 'Report issue and escalate maintenance lock')}
                  </a>
                </div>
              </form>
            </c:when>
            <c:otherwise>
              <!-- Empty state when no task selected -->
              <div style="padding: 48px 24px; text-align: center; color: #74756D; width: 100%; box-sizing: border-box;">
                <h3 style="font-size: 17px; font-weight: 700; color: #27291F; margin: 0 0 8px 0;">${not empty msg['hk.task.no_selection_title'] ? msg['hk.task.no_selection_title'] : (isVi ? 'Chưa chọn tác vụ dọn phòng nào' : 'No cleaning task selected')}</h3>
                <p style="font-size: 13.5px; margin: 0 0 16px 0; line-height: 1.5;">${not empty msg['hk.task.no_selection_desc'] ? msg['hk.task.no_selection_desc'] : (isVi ? 'Vui lòng chọn một phòng từ Hàng đợi dọn phòng ưu tiên ở trên để xem danh mục kiểm tra vệ sinh.' : 'Please select a room from the Priority task queue above to view inspection checklist.')}</p>
                <a href="${pageContext.request.contextPath}/housekeeping/dashboard" style="display:inline-block; background:#35644E; color:#FFF; padding:8px 16px; border-radius:6px; text-decoration:none; font-size:13px; font-weight:600;">
                  ${not empty msg['hk.task.btn_return_dash'] ? msg['hk.task.btn_return_dash'] : (isVi ? 'Quay lại Bảng điều khiển' : 'Return to Housekeeping Dashboard')}
                </a>
              </div>
            </c:otherwise>
          </c:choose>
        </div>

        <!-- Panel 3: 7-Day Cleaned Villas History -->
        <div class="cleaning-history-panel" style="background: #FFFFFF; border-radius: 8px; border: 1px solid #E8E5DD; padding: 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); width: 100%; box-sizing: border-box;">
          <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; border-bottom: 1px solid #F0ECE1; padding-bottom: 14px; flex-wrap: wrap; gap: 10px;">
            <div>
              <h3 style="font-size: 16px; font-weight: 700; color: #27291F; margin: 0; display: flex; align-items: center; gap: 8px;">
                <span>${isVi ? 'Lịch sử các villa đã dọn trong vòng 7 ngày' : 'Villa Cleaning History (Last 7 Days)'}</span>
              </h3>
            </div>
            <div style="display: flex; align-items: center; gap: 8px;">
              <span style="background: #EBF5F0; color: #35644E; font-weight: 600; font-size: 12.5px; padding: 5px 14px; border-radius: 20px; border: 1px solid #C8E2D4;">
                <c:out value="${fn:length(cleaningHistory)}"/>&nbsp;${isVi ? 'lượt dọn đã xong' : 'completed cleans'}
              </span>
            </div>
          </div>

          <c:choose>
            <c:when test="${not empty cleaningHistory}">
              <div style="overflow-x: auto; width: 100%;">
                <table style="width: 100%; border-collapse: collapse; font-size: 13.5px; text-align: left;">
                  <thead>
                    <tr style="background: #FAF8F5; border-bottom: 1.5px solid #E8E5DD; color: #74756D; font-size: 12px; text-transform: uppercase; letter-spacing: 0.5px;">
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Mã tác vụ' : 'Task ID'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Villa / Vị trí' : 'Villa / Location'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Loại phòng' : 'Villa Category'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Loại dọn dẹp' : 'Task Type'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Nhân viên thực hiện' : 'Cleaned By'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Thời gian xong' : 'Completed At'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Ghi chú' : 'Notes'}</th>
                      <th style="padding: 12px 14px; font-weight: 600;">${isVi ? 'Trạng thái' : 'Status'}</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="item" items="${cleaningHistory}">
                      <tr style="border-bottom: 1px solid #F5F2EA; transition: background 0.15s;" onmouseover="this.style.background='#FBFBF9'" onmouseout="this.style.background='transparent'">
                        <td style="padding: 12px 14px; font-weight: 600; color: #35644E; white-space: nowrap;">
                          HK-<c:out value="${item.taskId}"/>
                        </td>
                        <td style="padding: 12px 14px; font-weight: 600; color: #27291F; white-space: nowrap;">
                          <c:choose>
                            <c:when test="${item.spaRoom}"><c:out value="${item.locationName}"/></c:when>
                            <c:otherwise>Villa <c:out value="${item.locationName}"/></c:otherwise>
                          </c:choose>
                        </td>
                        <td style="padding: 12px 14px; color: #55574E; white-space: nowrap;">
                          <c:out value="${item.categoryName}"/>
                        </td>
                        <td style="padding: 12px 14px; white-space: nowrap;">
                          <span style="display: inline-block; padding: 3px 8px; border-radius: 4px; font-size: 12px; font-weight: 500; background: #F0ECE1; color: #27291F;">
                            <c:choose>
                              <c:when test="${isVi}"><c:out value="${item.taskTypeLabel}"/></c:when>
                              <c:otherwise><c:out value="${item.taskTypeLabelEn}"/></c:otherwise>
                            </c:choose>
                          </span>
                        </td>
                        <td style="padding: 12px 14px; color: #27291F; white-space: nowrap;">
                          <c:out value="${not empty item.completedBy ? item.completedBy : (isVi ? 'Hệ thống / Phân công' : 'System')}"/>
                        </td>
                        <td style="padding: 12px 14px; color: #74756D; white-space: nowrap;">
                          <c:out value="${item.formattedCompletedAt}"/>
                        </td>
                        <td style="padding: 12px 14px; color: #74756D; max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="<c:out value='${item.displayNotes}'/>">
                          <c:out value="${item.displayNotes}"/>
                        </td>
                        <td style="padding: 12px 14px; white-space: nowrap;">
                          <span style="display: inline-flex; align-items: center; gap: 4px; padding: 3px 10px; border-radius: 12px; font-size: 12px; font-weight: 600; background: #EBF5F0; color: #2E7D32; border: 1px solid #D2E7DC;">
                            ${isVi ? 'Sạch' : 'Clean'}
                          </span>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:when>
            <c:otherwise>
              <div style="text-align: center; padding: 36px 16px; color: #74756D; background: #FAF8F5; border-radius: 6px;">
                <p style="font-size: 13.5px; font-weight: 500; margin: 0 0 4px 0; color: #27291F;">
                  ${isVi ? 'Chưa có bản ghi villa nào được hoàn tất dọn dẹp trong 7 ngày qua.' : 'No villa cleanings recorded in the past 7 days.'}
                </p>
                <p style="font-size: 12.5px; margin: 0; color: #74756D;">
                  ${isVi ? 'Khi nhân viên hoàn thành dọn phòng và bấm xác nhận Clean, thông tin sẽ được lưu và hiển thị tại đây.' : 'When room cleans are completed and confirmed as Clean, they will be logged here.'}
                </p>
              </div>
            </c:otherwise>
          </c:choose>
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

  var form = document.getElementById('completeTaskForm');
  if (form) {
    var clickedAction = 'complete';
    form.querySelectorAll('button[type="submit"]').forEach(function(btn) {
      btn.addEventListener('click', function() {
        clickedAction = this.getAttribute('value') || 'complete';
      });
    });

    var checklistModal = document.getElementById('checklistCompletionModal');
    var checklistDialog = document.getElementById('checklistCompletionDialog');
    var checklistMessage = document.getElementById('checklistCompletionMessage');
    var checklistClose = document.getElementById('checklistCompletionClose');
    var checklistBoxes = form.querySelectorAll('input[name="checked"]');
    var focusBeforeChecklistModal = null;

    function remainingChecklistItems() {
      var remaining = 0;
      checklistBoxes.forEach(function(cb) { if (!cb.checked) remaining++; });
      return remaining;
    }

    function openChecklistModal() {
      if (!checklistModal || !checklistMessage) return;
      var remaining = remainingChecklistItems();
      var message = ${isVi}
        ? 'Vui lòng tích chọn hoàn thành 100% danh mục kiểm tra chi tiết trước khi xác nhận phòng sạch. Còn thiếu {0} mục.'
        : 'Please complete 100% of the detailed checklist before confirming the room is clean. {0} items remain.';
      checklistMessage.textContent = message.replace('{0}', remaining);
      focusBeforeChecklistModal = document.activeElement;
      checklistModal.hidden = false;
      checklistModal.style.display = 'flex';
      checklistModal.style.alignItems = 'center';
      checklistModal.style.justifyContent = 'center';
      document.body.style.overflow = 'hidden';
      if (checklistClose) checklistClose.focus();
    }

    function closeChecklistModal() {
      if (!checklistModal) return;
      checklistModal.hidden = true;
      checklistModal.style.display = '';
      document.body.style.overflow = '';
      var firstUnchecked = null;
      checklistBoxes.forEach(function(cb) {
        if (!cb.checked && !firstUnchecked) firstUnchecked = cb;
      });
      if (firstUnchecked) firstUnchecked.focus();
      else if (focusBeforeChecklistModal && focusBeforeChecklistModal.focus) focusBeforeChecklistModal.focus();
    }

    if (checklistClose) checklistClose.addEventListener('click', closeChecklistModal);
    if (checklistModal) {
      checklistModal.addEventListener('click', function(event) {
        if (event.target === checklistModal) closeChecklistModal();
      });
      document.addEventListener('keydown', function(event) {
        if (!checklistModal.hidden && event.key === 'Escape') closeChecklistModal();
      });
    }

    form.addEventListener('submit', function(e) {
      var submitter = e.submitter;
      var action = (submitter && submitter.getAttribute('value')) || clickedAction;
      if (action === 'save' || action === 'save_progress') return;
      if (checklistBoxes.length === 0) return;
      if (remainingChecklistItems() > 0) {
        e.preventDefault();
        openChecklistModal();
      }
    });

    if (new URLSearchParams(window.location.search).get('checklistError') === '1') {
      openChecklistModal();
    }
  }

  window.claimCurrentTask = function(villaId) {
    var form = document.createElement('form');
    form.method = 'POST';
    form.action = '${pageContext.request.contextPath}/housekeeping/tasks/start';
    var csrf = document.createElement('input');
    csrf.type = 'hidden';
    csrf.name = '_csrf';
    csrf.value = '${fn:escapeXml(_csrf)}';
    form.appendChild(csrf);
    if (villaId && parseInt(villaId, 10) > 0) {
      var vInput = document.createElement('input');
      vInput.type = 'hidden';
      vInput.name = 'villaId';
      vInput.value = villaId;
      form.appendChild(vInput);
    }
    document.body.appendChild(form);
    form.submit();
  };

  // Metric card interactive filter
  var currentFilter = null;
  var cards = document.querySelectorAll('[data-metric-filter]');
  var labels = {
    'arrival': ${isVi ? "'Phòng đón khách (Arrivals)'" : "'Arrival cleans'"},
    'occupied': ${isVi ? "'Phòng đang ở / Cần dọn (Stayover/Dirty)'" : "'Occupied / dirty'"},
    'departure': ${isVi ? "'Phòng khách trả (Departure)'" : "'Departure cleans'"},
    'complete': ${isVi ? "'Phòng đã hoàn thành / Sẵn sàng (Complete/Ready)'" : "'Complete / ready'"}
  };

  var cleanRoomsShown = false;
  window.toggleCleanRooms = function() {
    cleanRoomsShown = !cleanRoomsShown;
    var btn = document.getElementById('btnToggleCleanRooms');
    var icon = document.getElementById('toggleCleanIcon');
    var text = document.getElementById('toggleCleanText');
    var isVi = ${isVi};

    if (cleanRoomsShown) {
      if (text) text.textContent = isVi ? 'Ẩn phòng sạch' : 'Hide clean rooms';
      if (btn) {
        btn.style.background = '#E7EFEA';
        btn.style.borderColor = '#35644E';
      }
      document.querySelectorAll('.task-row-3825[data-clean="true"]').forEach(function(row) {
        row.style.display = 'flex';
      });
    } else {
      if (text) text.textContent = isVi ? 'Xem cả phòng sạch' : 'Show clean rooms';
      if (btn) {
        btn.style.background = '#FAFAF8';
        btn.style.borderColor = '#DDD8CC';
      }
      document.querySelectorAll('.task-row-3825[data-clean="true"]').forEach(function(row) {
        row.style.display = 'none';
      });
    }
  };

  window.clearMetricFilter = function() {
    currentFilter = null;
    cards.forEach(function(c) { c.classList.remove('hk-metric-active'); });
    var banner = document.getElementById('hk-metric-filter-banner');
    if (banner) banner.style.display = 'none';
    var emptyMsg = document.getElementById('hk-metric-empty-msg');
    if (emptyMsg) emptyMsg.style.display = 'none';
    document.querySelectorAll('.task-row-3825').forEach(function(row) {
      var isClean = row.getAttribute('data-clean') === 'true';
      if (isClean && !cleanRoomsShown) {
        row.style.display = 'none';
      } else {
        row.style.display = 'flex';
      }
    });
  };

  cards.forEach(function(card) {
    card.addEventListener('click', function() {
      var filterType = this.getAttribute('data-metric-filter');
      if (currentFilter === filterType) {
        clearMetricFilter();
        return;
      }

      currentFilter = filterType;
      cards.forEach(function(c) { c.classList.remove('hk-metric-active'); });
      this.classList.add('hk-metric-active');

      var visibleCount = 0;
      var rows = document.querySelectorAll('.task-row-3825');
      rows.forEach(function(row) {
        var isArrival = row.getAttribute('data-arrival') === 'true' || row.getAttribute('data-priority') === 'HIGH';
        var taskType = row.getAttribute('data-task-type') || '';
        var status = (row.getAttribute('data-status') || '').toLowerCase();
        var isClean = row.getAttribute('data-clean') === 'true';

        var match = false;
        if (filterType === 'arrival') {
          match = isArrival || taskType === 'ARRIVAL_CLEAN';
        } else if (filterType === 'occupied') {
          match = taskType === 'STAYOVER_SERVICE' || status === 'dirty' || status === 'pending';
        } else if (filterType === 'departure') {
          match = taskType === 'DEPARTURE_CLEAN';
        } else if (filterType === 'complete') {
          match = status === 'clean' || status === 'completed' || isClean;
        }

        if (match) {
          row.style.display = 'flex';
          visibleCount++;
        } else {
          row.style.display = 'none';
        }
      });

      var banner = document.getElementById('hk-metric-filter-banner');
      var labelEl = document.getElementById('hk-metric-filter-label');
      var countEl = document.getElementById('hk-metric-filter-count');
      var emptyMsg = document.getElementById('hk-metric-empty-msg');

      if (banner && labelEl && countEl) {
        labelEl.textContent = labels[filterType] || filterType;
        countEl.textContent = visibleCount;
        banner.style.display = 'flex';
      }

      if (emptyMsg) {
        if (visibleCount === 0 && rows.length > 0) {
          if (filterType === 'arrival') {
            emptyMsg.innerHTML = '<p style="margin: 0; font-size: 14px; font-weight: 700; color: #27291F;">' +
              (${isVi ? "'Hôm nay không có phòng nào có lịch đón khách mới (Arrivals)'" : "'No arrivals scheduled for today.'"}) +
              '</p><p style="margin: 6px 0 14px 0; font-size: 13px; color: #74756D;">' +
              (${isVi ? "'Toàn bộ 4 phòng đang hoạt động đều đã hoàn tất check-in (hiện thuộc nhóm Phòng đang ở · Stayover).'" : "'All active rooms are currently occupied/stayover.'"}) +
              '</p><button type="button" onclick="clearMetricFilter()" style="padding: 7px 16px; background: #35644E; color: #fff; border: none; border-radius: 6px; font-size: 12px; font-weight: 700; cursor: pointer;">' +
              (${isVi ? "'Bỏ lọc thẻ để xem tất cả phòng'" : "'Reset filter to view all'"}) + '</button>';
          } else {
            emptyMsg.innerHTML = '<p style="margin: 0 0 12px 0; font-size: 13.5px; color: #74756D;">' +
              (${isVi ? "'Không có tác vụ nào thuộc nhóm này trong hàng đợi.'" : "'No tasks in the queue matching this metric.'"}) +
              '</p><button type="button" onclick="clearMetricFilter()" style="padding: 6px 14px; background: #35644E; color: #fff; border: none; border-radius: 6px; font-size: 12px; font-weight: 700; cursor: pointer;">' +
              (${isVi ? "'Bỏ lọc thẻ để xem tất cả'" : "'Reset filter to view all'"}) + '</button>';
          }
          emptyMsg.style.display = 'block';
        } else {
          emptyMsg.style.display = 'none';
        }
      }

      // Smooth scroll to task queue
      var queueEl = document.querySelector('.priority-task-queue-3814');
      if (queueEl) {
        queueEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    });
  });
})();
</script>
</body>
</html>
