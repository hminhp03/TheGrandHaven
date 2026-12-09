<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Housekeeping Notice - The Grand Haven">
  <title>${not empty msg['hk.error.heading'] ? msg['hk.error.heading'] : (isVi ? 'Thông báo vận hành' : 'Operation Notice')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-4116 a { text-decoration: none; display: block; }
    .error-card {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 10px;
      padding: 32px;
      max-width: 600px;
      margin-top: 24px;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="node-4107">
  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-4108">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-4109">
      <p class="text-4110"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['app.name'] ? msg['app.name'] : (isVi ? 'The Grand Haven' : 'The Grand Haven')}"/></span></p>
      <p class="text-4111"><span class="text-white"><c:out value="${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}"/></span></p>
    </div>
    </a>
    <div class="workspace-4112">
      <p class="text-4113"><span class="text-white"><c:out value="${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}"/></span></p>
      <div class="status-badge-4114">
        <p class="text-4115"><span class="text-rgb-53-100-78"><c:out value="${not empty msg['hk.shift_status'] ? msg['hk.shift_status'] : (isVi ? 'Đang trong ca · 07:00–15:00' : 'On shift · 07:00–15:00')}"/></span></p>
      </div>
    </div>
    <div class="navigation-links-4116">
      <a href="${pageContext.request.contextPath}/housekeeping/dashboard">
        <div class="navigation-item-4117">
          <p class="text-4118"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}"/></span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/tasks">
        <div class="navigation-item-4119">
          <p class="text-4120"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}"/></span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/minibar">
        <div class="navigation-item-4121">
          <p class="text-4122"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}"/></span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/laundry">
        <div class="navigation-item-4123">
          <p class="text-4124"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}"/></span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
        <div class="navigation-item-4123">
          <p class="text-4124"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}"/></span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-4125">
      <p class="text-4126"><span class="text-white"><c:out value="${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}"/></span></p>
      <p class="text-4127"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-4128"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · <c:out value="${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}"/></span></p>
    </div>
    <div class="staff-profile-4129">
      <p class="text-4130"><span class="text-rgb-248-246-239"><c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Staff'}"/></span></p>
      <p class="text-4131"><a href="${pageContext.request.contextPath}/auth/logout" style="color: rgba(255,255,255,0.7); text-decoration: none;"><span class="text-white"><c:out value="${not empty msg['hk.profile_access'] ? msg['hk.profile_access'] : (isVi ? 'Hồ sơ & Phân quyền ▾' : 'Profile & access ▾')}"/></span></a></p>
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-4132">
    <div class="top-bar-4133">
      <p class="text-4134"><span class="text-rgb-116-117-109"><c:out value="${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}"/></span></p>
      <div class="header-controls-4135">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>
    <div class="content-4140">
      <div class="page-heading-4141">
        <p class="text-4142"><span class="text-rgb-39-41-31"><c:out value="${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}"/></span></p>
        <p class="text-4143"><span class="text-rgb-39-41-31"><c:out value="${not empty msg['hk.error.heading'] ? msg['hk.error.heading'] : (isVi ? 'Thông báo vận hành' : 'Operation Notice')}"/></span></p>
      </div>

      <div class="error-card">
        <div style="background: #FFF4E5; border: 1px solid #FFE2B8; color: #8A5A00; padding: 14px 18px; border-radius: 8px; margin-bottom: 18px; font-size: 14.5px; font-weight: 600; line-height: 1.5;">
          <c:out value="${errorMessage}"/>
        </div>
        <c:if test="${not empty errorCode}">
          <p style="margin: 0 0 20px 0; font-size: 13px; color: #74756D;">
            <c:out value="${not empty msg['hk.error.code'] ? msg['hk.error.code'] : (isVi ? 'Mã lỗi' : 'Code')}"/>: <code><c:out value="${errorCode}"/></code>
          </p>
        </c:if>
        <div style="display: flex; gap: 12px; align-items: center; flex-wrap: wrap;">
          <a href="javascript:history.back()" style="display: inline-flex; align-items: center; background: #35644E; color: #FFFFFF; padding: 10px 18px; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600;">
            ${isVi ? 'Quay lại' : 'Go back'}
          </a>
          <%-- [ĐIỀU HƯỚNG] LINK quay lại Bảng điều khiển khi gặp lỗi — GET /housekeeping/dashboard
               → Servlet xử lý   : HousekeepingDashboardServlet.java doGet() dòng 78
               → Sau khi bấm     : forward (HousekeepingDashboardServlet.java dòng 106) tới /views/housekeeping/dashboard.jsp
               → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/dashboard Status 200
          --%>
          <a href="${pageContext.request.contextPath}/housekeeping/dashboard" class="action-4182" style="text-decoration: none; display: inline-flex;">
            <p class="text-4183"><span class="text-rgb-248-246-239"><c:out value="${not empty msg['hk.error.btn_return'] ? msg['hk.error.btn_return'] : (isVi ? 'Quay lại Bảng điều khiển' : 'Return to dashboard')}"/></span></p>
          </a>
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
})();
</script>
</body>
</html>
