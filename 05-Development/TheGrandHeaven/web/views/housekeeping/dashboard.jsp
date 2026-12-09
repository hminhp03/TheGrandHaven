<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Housekeeping Dashboard - The Grand Haven">
<c:if test="${param.embed ne 'admin'}">
  <meta name="staff-refresh" content="${dashboard.refreshSeconds > 0 ? dashboard.refreshSeconds : 60}">
</c:if>
  <title>${not empty msg['hk.dash.heading'] ? msg['hk.dash.heading'] : (isVi ? 'Bảng điều khiển Buồng phòng' : 'Housekeeping Dashboard')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="node-4107">
  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-4108">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-4109">
      <p class="text-4110"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-4111"><span class="text-white">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}</span></p>
    </div>
    </a>
    <div class="workspace-4112">
      <p class="text-4113"><span class="text-white"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
    </div>
    <div class="navigation-links-4116">
      <a href="${pageContext.request.contextPath}/housekeeping/dashboard" style="text-decoration: none; display: block;">
        <div class="navigation-item-4117 hk-nav-active">
          <p class="text-4118"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/tasks" style="text-decoration: none; display: block;">
        <div class="navigation-item-4119">
          <p class="text-4120"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}</span></p>
        </div>
      </a>
      <c:if test="${sessionScope.role ne 'RECEPTIONIST'}">
        <a href="${pageContext.request.contextPath}/housekeeping/minibar" style="text-decoration: none; display: block;">
          <div class="navigation-item-4121">
            <p class="text-4122"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}</span></p>
          </div>
        </a>
        <a href="${pageContext.request.contextPath}/housekeeping/laundry" style="text-decoration: none; display: block;">
          <div class="navigation-item-4123">
            <p class="text-4124"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}</span></p>
          </div>
        </a>
      </c:if>
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration: none; display: block;">
        <div class="navigation-item-4123">
          <p class="text-4124"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-4125">
      <p class="text-4126"><span class="text-white">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-4127"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-4128"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-4129">
      <p class="text-4130"></p>
    </div>
  </div>

  <!-- Page Content -->
  <div class="page-4132">
    <div class="top-bar-4133">
      <p class="text-4134"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-4135">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>
    <div class="content-4140">
      <c:if test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
        <div style="background: #FEF3C7; border: 1.5px solid #F59E0B; border-radius: 8px; padding: 12px 18px; margin-bottom: 16px; font-size: 13.5px; color: #92400E; display: flex; align-items: center; justify-content: space-between;">
          <div style="display: flex; align-items: center; gap: 10px;">
            <span>
              <strong>${isVi ? 'Chế độ: Nhân viên bảo trì (Chỉ xem buồng phòng)' : 'Mode: Maintenance Staff (Read-only)'}</strong><br>
              <span style="font-size: 12.5px; opacity: 0.95;">${isVi ? 'Bạn có thể xem trạng thái các phòng và tiến độ dọn dẹp, nhưng các nút nhận việc/dọn phòng đã bị vô hiệu hóa.' : 'You can view room cleaning progress, but claiming tasks is disabled.'}</span>
            </span>
          </div>
          <%-- [ĐIỀU HƯỚNG] LINK sang trang Báo cáo Bảo trì (dành cho nhân viên bảo trì) — GET /housekeeping/maintenance
               → Servlet xử lý   : ReportMaintenanceServlet.java doGet() dòng 55
               → Sau khi bấm     : forward (ReportMaintenanceServlet.java dòng 173) tới /views/housekeeping/maintenance-list.jsp
               → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/maintenance Status 200
          --%>
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration: none; padding: 6px 14px; background: #92400E; color: #FFFFFF; border-radius: 6px; font-size: 12px; font-weight: 700; white-space: nowrap;">
            ${isVi ? 'Sang trang Báo cáo Bảo trì →' : 'Go to Maintenance Reports →'}
          </a>
        </div>
      </c:if>
      <c:if test="${not empty param.skipped}">
        <div style="padding: 12px 18px; margin-bottom: 16px; background-color: #FFF9E6; border-left: 4px solid #F59E0B; border-radius: 6px; color: #92400E; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 3px rgba(0,0,0,0.06);">
          <span><strong>${isVi ? 'Đã ghi nhận yêu cầu của khách:' : 'Guest Preference Recorded:'}</strong> ${isVi ? 'Đã chọn Bỏ qua dọn phòng hôm nay (Skip Cleaning Today). Trạng thái phòng vẫn là Cần dọn (Dirty).' : 'Skipped cleaning for today upon guest request. Villa status remains Dirty.'}</span>
        </div>
      </c:if>
      <c:if test="${not empty param.unskipped}">
        <div style="padding: 12px 18px; margin-bottom: 16px; background-color: #E8F5E9; border-left: 4px solid #2E7D32; border-radius: 6px; color: #1B5E20; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 3px rgba(0,0,0,0.06);">
          <span><strong>${isVi ? 'Đã cập nhật yêu cầu:' : 'Request Updated:'}</strong> ${isVi ? 'Khách đã yêu cầu dọn phòng lại hôm nay. Tác vụ đã sẵn sàng để nhận việc.' : 'Guest requested cleaning. Task is now ready to claim.'}</span>
        </div>
      </c:if>
      <c:if test="${not empty param.nightAuditVillas}">
        <div style="padding: 12px 18px; margin-bottom: 16px; background-color: #E8F5E9; border-left: 4px solid #2E7D32; border-radius: 6px; color: #1B5E20; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 3px rgba(0,0,0,0.06);">
          <span><strong>${isVi ? 'Kiểm toán đêm hoàn tất:' : 'Night Audit Completed:'}</strong> ${isVi ? 'Đã chuyển' : 'Marked'} <strong><c:out value="${param.nightAuditVillas}"/></strong> ${isVi ? 'villa đang có khách (Occupied) sang trạng thái Cần dọn (Dirty).' : 'occupied villa(s) to Dirty status.'}</span>
        </div>
      </c:if>
      <div class="page-heading-4141">
        <p class="text-4142"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</span></p>
        <h1 class="text-4143" style="margin: 0 0 6px 0;"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.heading'] ? msg['hk.dash.heading'] : (isVi ? 'Bảng điều khiển Buồng phòng' : 'Housekeeping Dashboard')}</span></h1>
      </div>
      <style>
        .metrics-4145 {
          display: grid !important;
          grid-template-columns: repeat(3, 1fr) !important;
          gap: 18px !important;
          width: 100% !important;
          box-sizing: border-box !important;
          margin-bottom: 24px !important;
        }
        .metric-card-4149, .metric-card-4152, .metric-card-4155 {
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
        .metric-card-4149:hover, .metric-card-4152:hover, .metric-card-4155:hover {
          transform: translateY(-2px) !important;
          box-shadow: 0 6px 16px rgba(53, 100, 78, 0.12) !important;
          border-color: #35644E !important;
        }
        .hk-metric-active {
          outline: 2.5px solid #35644E !important;
          background: #F4F8F5 !important;
          border-color: #35644E !important;
        }
        @media (max-width: 900px) {
          .metrics-4145 {
            grid-template-columns: 1fr !important;
            gap: 12px !important;
          }
        }
      </style>

      <div class="metrics-4145">
        <div class="metric-card-4149" data-metric-filter="occupied" title="${isVi ? 'Nhấn để lọc phòng đang ở / bẩn' : 'Click to filter occupied/dirty'}">
          <p class="text-4150"><span class="text-rgb-76-74-56"><c:out value="${dashboard.occupiedDirtyCount}"/>&nbsp;${not empty msg['hk.dash.metric.occupied'] ? msg['hk.dash.metric.occupied'] : (isVi ? 'đang ở / cần dọn' : 'occupied / dirty')}</span></p>
          <p class="text-4151"><span class="text-rgb-53-100-78">${not empty msg['hk.dash.metric.occupied_desc'] ? msg['hk.dash.metric.occupied_desc'] : (isVi ? 'Dọn hàng ngày & tổng vệ sinh' : 'Daily turnover & deep cleans')}</span></p>
        </div>
        <div class="metric-card-4152" data-metric-filter="departure" title="${isVi ? 'Nhấn để lọc phòng khách trả' : 'Click to filter departure cleans'}">
          <p class="text-4153"><span class="text-rgb-76-74-56"><c:out value="${dashboard.departureCleanCount}"/>&nbsp;${not empty msg['hk.dash.metric.departure'] ? msg['hk.dash.metric.departure'] : (isVi ? 'phòng khách trả' : 'departure cleans')}</span></p>
          <p class="text-4154"><span class="text-rgb-53-100-78"><c:out value="${dashboard.departureInProgressCount}"/>&nbsp;${isVi ? 'đang dọn' : 'in progress'} · <c:out value="${dashboard.departurePendingCount}"/>&nbsp;${isVi ? 'chờ dọn' : 'pending'}</span></p>
        </div>
        <div class="metric-card-4155" data-metric-filter="complete" title="${isVi ? 'Nhấn để lọc phòng đã hoàn thành / sẵn sàng' : 'Click to filter completed/ready'}">
          <p class="text-4156"><span class="text-rgb-76-74-56"><c:out value="${dashboard.completionPercentage}"/>%&nbsp;${not empty msg['hk.dash.metric.complete'] ? msg['hk.dash.metric.complete'] : (isVi ? 'hoàn tất' : 'complete')}</span></p>
          <p class="text-4157"><span class="text-rgb-53-100-78"><c:out value="${fn:length(dashboard.completedToday)}"/>&nbsp;${isVi ? 'trên' : 'of'}&nbsp;<c:out value="${fn:length(dashboard.completedToday) + dashboard.totalTaskCount}"/>&nbsp;${isVi ? 'phòng đã dọn' : 'rooms cleaned today'}</span></p>
        </div>
      </div>

      <jsp:include page="/WEB-INF/views/housekeeping/dashboard-content.jsp"/>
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
  var shortFormatted = d.getDate() + '/' + (d.getMonth() + 1) + '/' + d.getFullYear();
  document.querySelectorAll('[data-today-short]').forEach(function(el) {
    el.textContent = shortFormatted;
  });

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
  window.isCleanRoomsShown = function() {
    return cleanRoomsShown;
  };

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
      document.querySelectorAll('.task-row-4170[data-clean="true"]').forEach(function(row) {
        row.classList.remove('hk-hidden-row');
        row.style.setProperty('display', 'grid', 'important');
      });
    } else {
      if (text) text.textContent = isVi ? 'Xem cả phòng sạch' : 'Show clean rooms';
      if (btn) {
        btn.style.background = '#FAFAF8';
        btn.style.borderColor = '#DDD8CC';
      }
      document.querySelectorAll('.task-row-4170[data-clean="true"]').forEach(function(row) {
        row.classList.add('hk-hidden-row');
        row.style.setProperty('display', 'none', 'important');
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
    document.querySelectorAll('.task-row-4170').forEach(function(row) {
      var isClean = row.getAttribute('data-clean') === 'true';
      if (isClean && !cleanRoomsShown) {
        row.classList.add('hk-hidden-row');
        row.style.setProperty('display', 'none', 'important');
      } else {
        row.classList.remove('hk-hidden-row');
        row.style.setProperty('display', 'grid', 'important');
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
      var rows = document.querySelectorAll('.task-row-4170');
      rows.forEach(function(row) {
        var isArrival = row.getAttribute('data-arrival') === 'true';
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
          row.classList.remove('hk-hidden-row');
          row.style.setProperty('display', 'grid', 'important');
          visibleCount++;
        } else {
          row.classList.add('hk-hidden-row');
          row.style.setProperty('display', 'none', 'important');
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
      var queueEl = document.querySelector('.priority-task-queue-4159');
      if (queueEl) {
        queueEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    });
  });
})();
</script>
</body>
</html>
