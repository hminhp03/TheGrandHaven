<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Record Minibar & Amenity Consumption - The Grand Haven">
  <title>${not empty msg['hk.mb.rec.title'] ? msg['hk.mb.rec.title'] : (isVi ? 'Ghi nhận tiêu thụ Minibar & Tiện ích' : 'Record Minibar & Amenity Consumption')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3525 a { text-decoration: none; display: block; }
    .metrics-3556 {
      display: flex !important;
      flex-direction: row !important;
      gap: 14px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .metric-card-3557, .metric-card-3560, .metric-card-3563, .metric-card-3566 {
      flex: 1 !important;
      box-sizing: border-box !important;
    }
    .workspace-panels-3569 {
      display: flex !important;
      flex-direction: column !important;
      gap: 18px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .room-and-stay-lookup-3570, .minibar-consumption-3621, .node-3679, .charge-preview-3735 {
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .summary-grid-3577 {
      display: flex !important;
      flex-direction: row !important;
      gap: 14px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }
    .col-1-3578, .col-2-3588, .col-3-3598, .col-4-3608 {
      flex: 1 !important;
      box-sizing: border-box !important;
    }
    .hk-inventory-table {
      width: 100% !important;
      border-collapse: separate !important;
      border-spacing: 0 !important;
      background: #FFFFFF !important;
      border: 1px solid #E5E0D5 !important;
      border-radius: 8px !important;
      overflow: hidden !important;
      margin-bottom: 8px !important;
    }
    .hk-inventory-table th {
      background: #F4EFE6 !important;
      color: #555243 !important;
      font-size: 11.5px !important;
      font-weight: 700 !important;
      letter-spacing: 0.5px !important;
      text-transform: uppercase !important;
      padding: 12px 18px !important;
      border-bottom: 1px solid #DDD8CC !important;
    }
    .hk-inventory-table td {
      padding: 12px 18px !important;
      vertical-align: middle !important;
      border-bottom: 1px solid #F0ECE1 !important;
    }
    .hk-inventory-table tr:last-child td {
      border-bottom: none !important;
    }
    .hk-inventory-table tbody tr:hover td {
      background: #FAF8F5 !important;
    }
    .hk-item-title {
      font-size: 14px !important;
      font-weight: 600 !important;
      color: #27291F !important;
      margin: 0 !important;
    }
    .hk-item-code {
      font-size: 11.5px !important;
      color: #8C8A7E !important;
      margin: 3px 0 0 0 !important;
    }
    .hk-badge {
      display: inline-block !important;
      padding: 3px 9px !important;
      border-radius: 4px !important;
      font-size: 11.5px !important;
      font-weight: 600 !important;
      background: #EFECE3 !important;
      color: #4C4A38 !important;
    }
    .hk-price-tag {
      font-size: 14.5px !important;
      font-weight: 700 !important;
      color: #2D6A4F !important;
    }
    .hk-stepper {
      display: inline-flex !important;
      align-items: center !important;
      background: #F4EFE6 !important;
      border: 1px solid #D0C9BA !important;
      border-radius: 6px !important;
      overflow: hidden !important;
      height: 32px !important;
    }
    .hk-stepper-btn {
      width: 32px !important;
      height: 32px !important;
      border: none !important;
      background: transparent !important;
      cursor: pointer !important;
      font-size: 16px !important;
      font-weight: bold !important;
      color: #27291F !important;
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      user-select: none !important;
    }
    .hk-stepper-btn:hover {
      background: #E5DFC8 !important;
    }
    .hk-stepper-input {
      width: 36px !important;
      height: 32px !important;
      border: none !important;
      background: transparent !important;
      text-align: center !important;
      font-size: 13.5px !important;
      font-weight: 700 !important;
      color: #27291F !important;
      padding: 0 !important;
    }
    .hk-stepper-input::-webkit-inner-spin-button, .hk-stepper-input::-webkit-outer-spin-button {
      -webkit-appearance: none !important;
      margin: 0 !important;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
<div class="node-3516">
  <!-- Staff Navigation Sidebar -->
  <div class="staff-navigation-3517">
    <a href="${pageContext.request.contextPath}/" style="text-decoration: none; display: block; cursor: pointer;" title="The Grand Haven - Home">
    <div class="wordmark-3518">
      <p class="text-3519"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3520"><span class="text-white">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'Vận hành nhân viên' : 'Staff operations')}</span></p>
    </div>
    </a>
    <div class="workspace-3521">
      <p class="text-3522"><span class="text-white"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
      <div class="status-badge-3523">
        <p class="text-3524"><span class="text-rgb-53-100-78">${not empty msg['hk.shift_status'] ? msg['hk.shift_status'] : (isVi ? 'Đang trong ca · 07:00–15:00' : 'On shift · 07:00–15:00')}</span></p>
      </div>
    </div>
    <div class="navigation-links-3525">
      <a href="${pageContext.request.contextPath}/housekeeping/dashboard">
        <div class="navigation-item-3526">
          <p class="text-3527"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/tasks">
        <div class="navigation-item-3528">
          <p class="text-3529"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.tasks'] ? msg['hk.nav.tasks'] : (isVi ? 'Tác vụ dọn phòng' : 'Cleaning tasks')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/minibar">
        <div class="navigation-item-3530 hk-nav-active">
          <p class="text-3531"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.minibar'] ? msg['hk.nav.minibar'] : (isVi ? 'Minibar & Tiện ích' : 'Minibar & amenity')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/laundry">
        <div class="navigation-item-3532">
          <p class="text-3533"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.laundry'] ? msg['hk.nav.laundry'] : (isVi ? 'Dịch vụ giặt là' : 'Laundry service')}</span></p>
        </div>
      </a>
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
        <div class="navigation-item-3534">
          <p class="text-3535"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-3536">
      <p class="text-3537"><span class="text-white">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-3538"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3539"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-3540">
      <p class="text-3541"></p>
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-3543">
    <!-- Top Bar with Segmented Pill Language Switch -->
    <div class="top-bar-3544">
      <p class="text-3545"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-3546">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>

    <!-- Content Area matching Figma 40 -->
    <div class="content-3551">

      <!-- Page Heading -->
      <div class="page-heading-3552" style="display: flex; justify-content: space-between; align-items: flex-start; width: 100%;">
        <div>
          <p class="text-3553"><span class="text-rgb-39-41-31">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</span></p>
          <p class="text-3554"><span class="text-rgb-39-41-31">${not empty msg['hk.mb.rec.title'] ? msg['hk.mb.rec.title'] : (isVi ? 'Ghi nhận tiêu thụ Minibar & Tiện ích' : 'Record Minibar & Amenity Consumption')}</span></p>
        </div>
        <div>
          <a href="${pageContext.request.contextPath}/housekeeping/minibar" style="text-decoration:none; background:#E8EDE9; color:#35644E; padding:8px 14px; border-radius:6px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;">
            ${not empty msg['hk.mb.rec.switch_villa'] ? msg['hk.mb.rec.switch_villa'] : (isVi ? '← Chọn villa khác' : '← Switch villa')}
          </a>
        </div>
      </div>

      <!-- Metrics -->
      <div class="metrics-3556">
        <div class="metric-card-3557">
          <p class="text-3558"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.room'] ? msg['hk.mb.rec.metric.room'] : (isVi ? 'Phòng' : 'Room')}</span></p>
          <p class="text-3559"><span class="text-rgb-76-74-56">Villa <c:out value="${page.stay.villaNumber}"/></span></p>
        </div>
        <div class="metric-card-3560">
          <p class="text-3561"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.booking'] ? msg['hk.mb.rec.metric.booking'] : (isVi ? 'Mã đặt phòng' : 'Booking reference')}</span></p>
          <p class="text-3562"><span class="text-rgb-76-74-56">GHV-RB-<c:out value="${page.stay.roomBookingId}"/></span></p>
        </div>
        <div class="metric-card-3563">
          <p class="text-3564"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.guest'] ? msg['hk.mb.rec.metric.guest'] : (isVi ? 'Khách hàng' : 'Guest')}</span></p>
          <p class="text-3565"><span class="text-rgb-76-74-56">${not empty msg['hk.mb.rec.inhouse_guest'] ? msg['hk.mb.rec.inhouse_guest'] : (isVi ? 'Khách lưu trú' : 'In-house Guest')}</span></p>
        </div>
        <div class="metric-card-3566">
          <p class="text-3567"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.date'] ? msg['hk.mb.rec.metric.date'] : (isVi ? 'Ngày tiêu thụ' : 'Consumption date')}</span></p>
          <p class="text-3568"><span class="text-rgb-76-74-56"><span data-today>18 Oct 2026</span></span></p>
        </div>
      </div>

      <c:if test="${param.zeroVerified eq 'true'}">
        <div style="background: #EBF5F0; border: 1.5px solid #35644E; color: #1B3C2B; padding: 14px 20px; border-radius: 8px; font-weight: 500; font-size: 14px; margin-bottom: 16px; width: 100%; box-sizing: border-box; box-shadow: 0 1px 3px rgba(0,0,0,0.04); line-height: 1.5;">
          <strong>${isVi ? 'Đã ghi nhận kiểm kê phòng:' : 'Room inventory verified:'}</strong>
          ${isVi ? 'Villa ' += page.stay.villaNumber += ' không phát sinh tiêu thụ minibar và tiện ích (0 VNĐ). Trạng thái kiểm tra định kỳ đã được xác nhận thành công và hóa đơn phòng giữ nguyên.'
                 : 'Villa ' += page.stay.villaNumber += ' verified with zero minibar / amenity consumption (0 VNĐ). Periodic inspection logged successfully and room folio remains unchanged.'}
        </div>
      </c:if>

      <c:if test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
        <div style="background: #FEF3C7; border: 1.5px solid #F59E0B; border-radius: 8px; padding: 12px 18px; margin-bottom: 16px; font-size: 13.5px; color: #92400E; display: flex; align-items: center; justify-content: space-between;">
          <div><strong>${isVi ? 'Chế độ: Nhân viên bảo trì (Chỉ xem)' : 'Mode: Maintenance Staff (Read-only)'}</strong> · ${isVi ? 'Bạn chỉ có quyền xem thông tin minibar & tiện ích, không thể điều chỉnh số lượng hoặc hạch toán vào hóa đơn.' : 'You can only view minibar and amenity items, editing quantities and posting to folio is disabled.'}</div>
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration: none; padding: 6px 14px; background: #92400E; color: #FFFFFF; border-radius: 6px; font-size: 12px; font-weight: 700; white-space: nowrap;">
            ${isVi ? 'Sang trang Bảo trì →' : 'Go to Maintenance →'}
          </a>
        </div>
      </c:if>

      <!-- Main Form Container -->
      <%-- [ĐIỀU HƯỚNG] FORM ghi nhận tiêu thụ Minibar — POST /housekeeping/minibar
           → Servlet xử lý   : RecordMinibarServlet.java doPost() dòng 107
           → TH 1 (0 VNĐ)    : Nếu không dùng đồ (hoặc tổng = 0), redirect dòng 154 tới /housekeeping/minibar?villaId=<id>&zeroVerified=true (xác nhận kiểm kê sạch)
           → TH 2 (Có tiêu thụ): redirect dòng 172 tới /housekeeping/minibar/confirmation?submissionId=<uuid>
           → Nghiệp vụ BR-07: Tự động tính tiền theo đơn giá niêm yết DB và hạch toán dòng phí trực tiếp vào Folio phòng khách đang mở
           → Bảo mật tài chính: MoneyParameterGuard chặn client truyền field giá, chống giả mạo số tiền (Parameter Tampering)
           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/minibar Status 302, Response Headers > Location = /housekeeping/minibar/...
      --%>
      <form method="post" action="${pageContext.request.contextPath}/housekeeping/minibar" id="minibar-record-form" style="width: 100%;">
        <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
        <input type="hidden" name="submissionId" value="<c:out value='${page.submissionId}'/>">
        <input type="hidden" name="villaId" value="<c:out value='${page.stay.villaId}'/>">

        <!-- 100% Figma Workspace Panels -->
        <div class="workspace-panels-3569">

          <!-- Panel 1: Room and stay lookup (4 Columns) -->
          <div class="room-and-stay-lookup-3570">
            <div class="panel-header-3571">
              <div class="title-block-3572">
                <p class="text-3573"><span class="text-rgb-39-41-31">${isVi ? 'Thông tin phòng và kỳ lưu trú' : 'Room and stay lookup'}</span></p>
              </div>
              <div class="status-badge-3575">
                <p class="text-3576"><span class="text-rgb-53-100-78">${not empty msg['hk.mb.select.open_folio'] ? msg['hk.mb.select.open_folio'] : (isVi ? 'Folio đang mở' : 'Open folio')}</span></p>
              </div>
            </div>
            <div class="summary-grid-3577">
              <div class="col-1-3578">
                <div class="field-3579">
                  <p class="text-3580"><span class="text-rgb-116-117-109">${isVi ? 'Tình trạng lưu trú' : 'Stay status'}</span></p>
                  <p class="text-3581"><span class="text-rgb-39-41-31">${isVi ? 'Đang lưu trú' : 'In-house stay'}</span></p>
                </div>
                <div class="field-3582">
                  <p class="text-3583"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.booking'] ? msg['hk.mb.rec.metric.booking'] : (isVi ? 'Mã đặt phòng' : 'Booking reference')}</span></p>
                  <p class="text-3584"><span class="text-rgb-39-41-31">GHV-RB-<c:out value="${page.stay.roomBookingId}"/></span></p>
                </div>
                <div class="field-3585">
                  <p class="text-3586"><span class="text-rgb-116-117-109">Villa</span></p>
                  <p class="text-3587"><span class="text-rgb-39-41-31">Villa <c:out value="${page.stay.villaNumber}"/></span></p>
                </div>
              </div>
              <div class="col-2-3588">
                <div class="field-3589">
                  <p class="text-3590"><span class="text-rgb-116-117-109">Check-in</span></p>
                  <p class="text-3591"><span class="text-rgb-39-41-31"><c:out value="${page.stay.checkInDate}"/></span></p>
                </div>
                <div class="field-3592">
                  <p class="text-3593"><span class="text-rgb-116-117-109">Check-out</span></p>
                  <p class="text-3594"><span class="text-rgb-39-41-31"><c:out value="${page.stay.checkOutDate}"/></span></p>
                </div>
                <div class="field-3595">
                  <p class="text-3596"><span class="text-rgb-116-117-109">${isVi ? 'Độ dài lưu trú' : 'Length of stay'}</span></p>
                  <p class="text-3597"><span class="text-rgb-39-41-31"><c:out value="${not empty page.stay.checkOutDate and not empty page.stay.checkInDate ? (page.stay.checkOutDate.dayOfYear - page.stay.checkInDate.dayOfYear) : 3}"/>&nbsp;${isVi ? 'đêm' : 'nights'}</span></p>
                </div>
              </div>
              <div class="col-3-3598">
                <div class="field-3599">
                  <p class="text-3600"><span class="text-rgb-116-117-109">${isVi ? 'Gói nghỉ dưỡng' : 'Package'}</span></p>
                  <p class="text-3601"><span class="text-rgb-39-41-31">${isVi ? 'Gói Phục Hồi &amp; Tái Tạo (Restore &amp; Renew)' : 'Restore &amp; Renew'}</span></p>
                </div>
                <div class="field-3602">
                  <p class="text-3603"><span class="text-rgb-116-117-109">${isVi ? 'Nhân viên thực hiện' : 'Handled by'}</span></p>
                  <p class="text-3604"><span class="text-rgb-39-41-31"><c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Sofia Mendes'}"/> · 07:00–15:00</span></p>
                </div>
                <div class="field-3605">
                  <p class="text-3606"><span class="text-rgb-116-117-109">${not empty msg['hk.mb.rec.metric.date'] ? msg['hk.mb.rec.metric.date'] : (isVi ? 'Ngày tiêu thụ' : 'Consumption date')}</span></p>
                  <p class="text-3607"><span class="text-rgb-39-41-31"><span data-today>18 Oct 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
                </div>
              </div>
              <div class="col-4-3608">
                <div class="field-3609">
                  <p class="text-3610"><span class="text-rgb-116-117-109">${isVi ? 'Trạng thái hóa đơn' : 'Folio status'}</span></p>
                  <div class="frame-3611">
                    <p class="text-3612"><span style="color:#35644E; font-weight:600;">${isVi ? 'Chờ ghi nhận' : 'Pending entry'}</span></p>
                  </div>
                </div>
                <div class="field-3613">
                  <p class="text-3614"><span class="text-rgb-116-117-109">${isVi ? 'Trạng thái phòng' : 'Villa status'}</span></p>
                  <div class="frame-3615">
                    <c:choose>
                      <c:when test="${page.stay.housekeepingStatus eq 'Clean'}">
                        <p class="text-3616"><span style="color: #35644E; font-weight: 600;">${isVi ? 'Đang ở / sạch' : 'Occupied / clean'}</span></p>
                      </c:when>
                      <c:otherwise>
                        <p class="text-3616"><span class="text-rgb-138-90-0">${isVi ? 'Đang ở / cần dọn' : 'Occupied / dirty'}</span></p>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </div>
                <div class="field-3617">
                  <p class="text-3618"><span class="text-rgb-116-117-109">${isVi ? 'Truy cập' : 'Access'}</span></p>
                  <div class="frame-3619">
                    <p class="text-3620"><span class="text-rgb-138-90-0">${isVi ? 'Hoạt động' : 'Active'}</span></p>
                  </div>
                </div>
              </div>
            </div>
          </div>


          <!-- Panel 1.5: Current Stay Consumptions History -->
          <c:choose>
            <c:when test="${not empty page.groupedHistory}">
              <div style="background:#FFFFFF; border:1px solid #DDD8CC; border-radius:10px; padding:22px 24px; box-sizing:border-box;">
                <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:14px; flex-wrap:wrap; gap:10px;">
                  <div>
                    <h3 style="margin:0; font-size:16px; font-weight:700; color:#27291F; display:flex; align-items:center; gap:8px;">
                      <span style="display:inline-block; width:10px; height:10px; border-radius:50%; background:#2D6A4F;"></span>
                      ${isVi ? 'Lịch sử tiêu thụ đã ghi nhận trong kỳ lưu trú này' : 'Consumption History for Current Stay'}
                    </h3>
                  </div>
                  <div style="display:flex; align-items:center; gap:8px;">
                    <span style="font-size:12px; font-weight:600; background:#E7EFEA; color:#35644E; padding:4px 10px; border-radius:4px; border:1px solid #C8DDD0;">
                      ${isVi ? 'Đã hạch toán Folio' : 'Posted to Folio'}
                    </span>
                  </div>
                </div>

                <!-- Table of Past Submissions -->
                <div style="overflow-x:auto;">
                  <table style="width:100%; border-collapse:collapse; font-size:13px; border:1px solid #EFEAE0; border-radius:8px; overflow:hidden;">
                    <thead>
                      <tr style="background:#F6F3EC; text-align:left; color:#555243; font-size:11.5px; font-weight:700; letter-spacing:0.5px; text-transform:uppercase;">
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0;">${isVi ? 'Thời gian ghi nhận' : 'Recorded At'}</th>
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0;">${isVi ? 'Mã phiếu' : 'Receipt Ref'}</th>
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0;">${isVi ? 'Chi tiết các món đã ghi' : 'Consumed Items Breakdown'}</th>
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0; text-align:center;">${isVi ? 'Tổng số lượng' : 'Total Qty'}</th>
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0; text-align:center;">${isVi ? 'Trạng thái Folio' : 'Folio Status'}</th>
                        <th style="padding:10px 14px; border-bottom:1px solid #E0DAD0; text-align:right;">${isVi ? 'Thao tác' : 'Action'}</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="batch" items="${page.groupedHistory}">
                        <tr style="border-bottom:1px solid #F0ECE1; background:#FFFFFF;">
                          <td style="padding:12px 14px; white-space:nowrap; vertical-align:middle;">
                            <div style="font-weight:600; color:#27291F;"><c:out value="${batch.formattedDate}"/></div>
                            <div style="font-size:11.5px; color:#74756D;"><c:out value="${batch.formattedTime}"/></div>
                          </td>
                          <td style="padding:12px 14px; white-space:nowrap; vertical-align:middle;">
                            <span style="font-family:monospace; font-weight:700; color:#35644E; background:#FAF8F3; padding:2px 6px; border-radius:4px; border:1px solid #E5E0D5;">
                              <c:out value="${batch.recordCode}"/>
                            </span>
                          </td>
                          <td style="padding:12px 14px; vertical-align:middle;">
                            <div style="display:flex; flex-wrap:wrap; gap:6px;">
                              <c:forEach var="it" items="${batch.items}">
                                <c:set var="historyItemName" value="${it.itemName}"/>
                                <c:if test="${isVi}">
                                  <c:choose>
                                    <c:when test="${it.itemCode eq 'MB-COCONUT-WATER'}"><c:set var="historyItemName" value="Nước dừa tươi Artisan"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-MINERAL-WATER'}"><c:set var="historyItemName" value="Nước khoáng có ga San Pellegrino 500ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-HEINEKEN-BEER'}"><c:set var="historyItemName" value="Bia lon Heineken Silver"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-CRAFT-IPA'}"><c:set var="historyItemName" value="Bia thủ công Phú Quốc IPA 330ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-MOET-CHAMPAGNE'}"><c:set var="historyItemName" value="Sâm panh Moët &amp; Chandon Brut 200ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-RED-WINE'}"><c:set var="historyItemName" value="Rượu vang đỏ Chateau Bordeaux 375ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-WHITE-WINE'}"><c:set var="historyItemName" value="Rượu vang trắng Sauvignon Blanc 375ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-ORANGE-JUICE'}"><c:set var="historyItemName" value="Nước cam tươi ép lạnh"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-ARTISAN-SNACK'}"><c:set var="historyItemName" value="Hạt mắc ca &amp; hạt sấy cao cấp"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-DARK-CHOCOLATE'}"><c:set var="historyItemName" value="Sô-cô-la đen Grand Haven Artisan"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-DETOX-TEA'}"><c:set var="historyItemName" value="Trà thảo mộc Detox Hibiscus hữu cơ"/></c:when>
                                    <c:when test="${it.itemCode eq 'MB-ENERGY-DRINK'}"><c:set var="historyItemName" value="Nước tăng lực Red Bull 250ml"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-AROMA-OIL'}"><c:set var="historyItemName" value="Tinh dầu sả chanh &amp; hoa oải hương"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-SILK-ROBE'}"><c:set var="historyItemName" value="Áo choàng tắm lụa cao cấp Grand Haven"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-BAMBOO-DENTAL'}"><c:set var="historyItemName" value="Bộ bàn chải tre &amp; kem đánh răng hữu cơ"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-SHAVING-KIT'}"><c:set var="historyItemName" value="Bộ dao cạo gỗ &amp; bọt cạo râu cao cấp"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-BATH-SALT'}"><c:set var="historyItemName" value="Muối khoáng tắm biển chết Himalaya"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-BEACH-BAG'}"><c:set var="historyItemName" value="Túi cói đi biển dệt tay cao cấp"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-GOOSE-PILLOW'}"><c:set var="historyItemName" value="Gối lông ngỗng chống dị ứng cấp thêm"/></c:when>
                                    <c:when test="${it.itemCode eq 'AM-BODY-SCRUB'}"><c:set var="historyItemName" value="Tẩy tế bào chết cà phê dừa hữu cơ"/></c:when>
                                  </c:choose>
                                </c:if>
                                <span style="display:inline-flex; align-items:center; gap:4px; background:#FAF8F3; border:1px solid #E5DFD3; padding:2px 8px; border-radius:4px; font-size:12px; color:#3B4034;">
                                  <strong><c:out value="${historyItemName}"/></strong>
                                  <span style="color:#2D6A4F; font-weight:700;">×<c:out value="${it.quantity}"/></span>
                                </span>
                              </c:forEach>
                            </div>
                          </td>
                          <td style="padding:12px 14px; text-align:center; vertical-align:middle; font-weight:700; color:#27291F;">
                            <c:out value="${batch.totalQuantity}"/>&nbsp;${isVi ? 'món' : 'units'}
                          </td>
                          <td style="padding:12px 14px; text-align:center; vertical-align:middle;">
                            <span style="display:inline-block; padding:3px 8px; border-radius:4px; font-size:11px; font-weight:600; background:#E7EFEA; color:#35644E;">
                              ${isVi ? 'Đã vào Folio' : 'Billed'}
                            </span>
                          </td>
                          <td style="padding:12px 14px; text-align:right; vertical-align:middle; white-space:nowrap;">
                            <a href="${pageContext.request.contextPath}/housekeeping/minibar/confirmation?submissionId=${batch.submissionId}"
                               style="text-decoration:none; display:inline-flex; align-items:center; gap:4px; padding:6px 12px; background:#35644E; color:#FFFFFF; border-radius:5px; font-size:12px; font-weight:600;"
                               title="${isVi ? 'Mở xem chi tiết phiếu xác nhận' : 'View Confirmation Receipt'}">
                              <span>${isVi ? 'Xem phiếu' : 'View receipt'}</span>
                            </a>
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>


              </div>
            </c:when>
            <c:otherwise>
              <div style="background:#FBF9F5; border:1px dashed #DDD8CC; border-radius:8px; padding:12px 18px; display:flex; align-items:center; justify-content:space-between; font-size:12.5px; color:#74756D;">
                <span>${isVi ? 'Chưa có lượt tiêu thụ minibar hoặc tiện ích nào được ghi nhận trước đó cho kỳ lưu trú này.' : 'No minibar or amenity consumption has been recorded yet for this stay.'}</span>
                <span style="color:#35644E; font-weight:600;">Villa <c:out value="${page.stay.villaNumber}"/></span>
              </div>
            </c:otherwise>
          </c:choose>

          <!-- Panel 2: Minibar consumption count -->
          <div class="minibar-consumption-3621" style="background:#FFFFFF; border:1px solid #DDD8CC; border-radius:10px; padding:22px 24px; box-sizing:border-box;">
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:16px;">
              <div>
                <h3 style="margin:0; font-size:17px; font-weight:700; color:#27291F;">${isVi ? 'Kiểm kê đồ uống minibar' : 'Minibar consumption count'}</h3>
              </div>
              
            </div>

            <table class="hk-inventory-table">
              <thead>
                <tr>
                  <th style="width:42%; text-align:left;">${isVi ? 'Tên đồ uống & Mã' : 'Item & Code'}</th>
                  <th style="width:23%; text-align:left;">${isVi ? 'Quy cách đóng gói' : 'Unit & Packaging'}</th>
                  <th style="width:17%; text-align:right;">${isVi ? 'Đơn giá' : 'Unit price'}</th>
                  <th style="width:18%; text-align:right;">${isVi ? 'Số lượng' : 'Quantity'}</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${page.minibarItems}">
                  <c:set var="displayName" value="${item.itemName}"/>
                  <c:if test="${isVi}">
                    <c:choose>
                      <c:when test="${item.itemCode eq 'MB-COCONUT-WATER'}"><c:set var="displayName" value="Nước dừa tươi Artisan"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-MINERAL-WATER'}"><c:set var="displayName" value="Nước khoáng có ga San Pellegrino 500ml"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-HEINEKEN-BEER'}"><c:set var="displayName" value="Bia lon Heineken Silver"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-CRAFT-IPA'}"><c:set var="displayName" value="Bia thủ công Phú Quốc IPA 330ml"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-MOET-CHAMPAGNE'}"><c:set var="displayName" value="Sâm panh Moët &amp; Chandon Brut 200ml"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-RED-WINE'}"><c:set var="displayName" value="Rượu vang đỏ Chateau Bordeaux 375ml"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-WHITE-WINE'}"><c:set var="displayName" value="Rượu vang trắng Sauvignon Blanc 375ml"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-ORANGE-JUICE'}"><c:set var="displayName" value="Nước cam tươi ép lạnh"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-ARTISAN-SNACK'}"><c:set var="displayName" value="Hạt mắc ca &amp; hạt sấy cao cấp"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-DARK-CHOCOLATE'}"><c:set var="displayName" value="Sô-cô-la đen Grand Haven Artisan"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-DETOX-TEA'}"><c:set var="displayName" value="Trà thảo mộc Detox Hibiscus hữu cơ"/></c:when>
                      <c:when test="${item.itemCode eq 'MB-ENERGY-DRINK'}"><c:set var="displayName" value="Nước tăng lực Red Bull 250ml"/></c:when>
                    </c:choose>
                  </c:if>
                  <c:set var="displayUnit" value="${item.unitLabel != null ? item.unitLabel : (isVi ? 'Đơn vị chuẩn' : 'Unit')}"/>
                  <c:if test="${isVi}">
                    <c:choose>
                      <c:when test="${item.unitLabel eq 'bottle'}"><c:set var="displayUnit" value="Chai"/></c:when>
                      <c:when test="${item.unitLabel eq 'can'}"><c:set var="displayUnit" value="Lon"/></c:when>
                      <c:when test="${item.unitLabel eq 'pack'}"><c:set var="displayUnit" value="Gói"/></c:when>
                      <c:when test="${item.unitLabel eq 'box'}"><c:set var="displayUnit" value="Hộp"/></c:when>
                      <c:when test="${item.unitLabel eq 'piece'}"><c:set var="displayUnit" value="Cái"/></c:when>
                      <c:when test="${item.unitLabel eq 'set'}"><c:set var="displayUnit" value="Bộ"/></c:when>
                      <c:when test="${item.unitLabel eq 'jar'}"><c:set var="displayUnit" value="Hũ"/></c:when>
                    </c:choose>
                  </c:if>
                  <tr>
                    <td>
                      <p class="hk-item-title"><c:out value="${displayName}"/></p>
                      <p class="hk-item-code">Mã: <c:out value="${item.itemCode}"/></p>
                    </td>
                    <td>
                      <span class="hk-badge">
                        <c:out value="${displayUnit}"/>
                      </span>
                    </td>
                    <td style="text-align:right;">
                      <span class="hk-price-tag"><fmt:formatNumber value="${item.unitPrice}" pattern="#,##0"/> VNĐ</span>
                    </td>
                    <td style="text-align:right;">
                      <div class="hk-stepper" style="display:inline-flex;">
                        <button type="button" class="hk-stepper-btn" onclick="stepQty('${fn:escapeXml(item.itemCode)}', -1)">−</button>
                        <input type="hidden" name="itemCode" value="${fn:escapeXml(item.itemCode)}">
                        <input type="number" id="qty_${fn:escapeXml(item.itemCode)}" name="quantity" min="0" max="<c:out value='${page.maxQuantityPerLine}'/>" value="0"
                               class="hk-stepper-input minibar-qty" data-name="${fn:escapeXml(displayName)}" data-price="${item.unitPrice}" onchange="updateSummary()">
                        <button type="button" class="hk-stepper-btn" onclick="stepQty('${fn:escapeXml(item.itemCode)}', 1)">+</button>
                      </div>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>

            <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 16px; margin-top:8px; background:#FAF9F5; border-radius:6px; border:1px solid #EFEAE0;">
              <span style="font-size:13.5px; font-weight:600; color:#3B4034;">${isVi ? 'Tổng số món Minibar đã chọn:&nbsp;' : 'Total minibar items selected:&nbsp;'}</span>
              <span style="font-size:14px; font-weight:700; color:#2D6A4F;" id="minibar-subtotal-val">0 ${isVi ? 'món' : 'units'} (0 VNĐ)</span>
            </div>
          </div>

          <!-- Panel 3: Amenity replenishment count -->
          <div class="node-3679" style="background:#FFFFFF; border:1px solid #DDD8CC; border-radius:10px; padding:22px 24px; box-sizing:border-box;">
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:16px;">
              <div>
                <h3 style="margin:0; font-size:17px; font-weight:700; color:#27291F;">${isVi ? 'Cấp phát tiện ích phòng' : 'Amenity replenishment'}</h3>
              </div>
              
            </div>

            <table class="hk-inventory-table">
              <thead>
                <tr>
                  <th style="width:42%; text-align:left;">${isVi ? 'Tên vật tư & Mã' : 'Amenity & Code'}</th>
                  <th style="width:23%; text-align:left;">${isVi ? 'Quy cách đóng gói' : 'Unit & Packaging'}</th>
                  <th style="width:17%; text-align:right;">${isVi ? 'Đơn giá' : 'Unit price'}</th>
                  <th style="width:18%; text-align:right;">${isVi ? 'Số lượng' : 'Quantity'}</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${page.amenityItems}">
                  <c:set var="displayName" value="${item.itemName}"/>
                  <c:if test="${isVi}">
                    <c:choose>
                      <c:when test="${item.itemCode eq 'AM-AROMA-OIL'}"><c:set var="displayName" value="Tinh dầu sả chanh &amp; hoa oải hương"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-SILK-ROBE'}"><c:set var="displayName" value="Áo choàng tắm lụa cao cấp Grand Haven"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-BAMBOO-DENTAL'}"><c:set var="displayName" value="Bộ bàn chải tre &amp; kem đánh răng hữu cơ"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-SHAVING-KIT'}"><c:set var="displayName" value="Bộ dao cạo gỗ &amp; bọt cạo râu cao cấp"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-BATH-SALT'}"><c:set var="displayName" value="Muối khoáng tắm biển chết Himalaya"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-BEACH-BAG'}"><c:set var="displayName" value="Túi cói đi biển dệt tay cao cấp"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-GOOSE-PILLOW'}"><c:set var="displayName" value="Gối lông ngỗng chống dị ứng cấp thêm"/></c:when>
                      <c:when test="${item.itemCode eq 'AM-BODY-SCRUB'}"><c:set var="displayName" value="Tẩy tế bào chết cà phê dừa hữu cơ"/></c:when>
                    </c:choose>
                  </c:if>
                  <c:set var="displayUnit" value="${item.unitLabel != null ? item.unitLabel : (isVi ? 'Đơn vị chuẩn' : 'Unit')}"/>
                  <c:if test="${isVi}">
                    <c:choose>
                      <c:when test="${item.unitLabel eq 'bottle'}"><c:set var="displayUnit" value="Chai"/></c:when>
                      <c:when test="${item.unitLabel eq 'can'}"><c:set var="displayUnit" value="Lon"/></c:when>
                      <c:when test="${item.unitLabel eq 'pack'}"><c:set var="displayUnit" value="Gói"/></c:when>
                      <c:when test="${item.unitLabel eq 'box'}"><c:set var="displayUnit" value="Hộp"/></c:when>
                      <c:when test="${item.unitLabel eq 'piece'}"><c:set var="displayUnit" value="Cái"/></c:when>
                      <c:when test="${item.unitLabel eq 'set'}"><c:set var="displayUnit" value="Bộ"/></c:when>
                      <c:when test="${item.unitLabel eq 'jar'}"><c:set var="displayUnit" value="Hũ"/></c:when>
                    </c:choose>
                  </c:if>
                  <tr>
                    <td>
                      <p class="hk-item-title"><c:out value="${displayName}"/></p>
                      <p class="hk-item-code">Mã: <c:out value="${item.itemCode}"/></p>
                    </td>
                    <td>
                      <span class="hk-badge">
                        <c:out value="${displayUnit}"/>
                      </span>
                    </td>
                    <td style="text-align:right;">
                      <span class="hk-price-tag"><fmt:formatNumber value="${item.unitPrice}" pattern="#,##0"/> VNĐ</span>
                    </td>
                    <td style="text-align:right;">
                      <div class="hk-stepper" style="display:inline-flex;">
                        <button type="button" class="hk-stepper-btn" onclick="stepQty('${fn:escapeXml(item.itemCode)}', -1)">−</button>
                        <input type="hidden" name="itemCode" value="${fn:escapeXml(item.itemCode)}">
                        <input type="number" id="qty_${fn:escapeXml(item.itemCode)}" name="quantity" min="0" max="<c:out value='${page.maxQuantityPerLine}'/>" value="0"
                               class="hk-stepper-input amenity-qty" data-name="${fn:escapeXml(displayName)}" data-price="${item.unitPrice}" onchange="updateSummary()">
                        <button type="button" class="hk-stepper-btn" onclick="stepQty('${fn:escapeXml(item.itemCode)}', 1)">+</button>
                      </div>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>

            <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 16px; margin-top:8px; background:#FAF9F5; border-radius:6px; border:1px solid #EFEAE0;">
              <span style="font-size:13.5px; font-weight:600; color:#3B4034;">${isVi ? 'Tổng số tiện ích cấp thêm:&nbsp;' : 'Total amenity items replenished:&nbsp;'}</span>
              <span style="font-size:14px; font-weight:700; color:#2D6A4F;" id="amenity-subtotal-val">0 ${isVi ? 'món' : 'units'} (0 VNĐ)</span>
            </div>
          </div>

          <!-- Panel 4: Quantity summary & submit -->
          <div class="charge-preview-3735" style="background:#FFFFFF; border:1px solid #DDD8CC; border-radius:10px; padding:22px 24px; box-sizing:border-box;">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
              <div>
                <h3 style="margin:0; font-size:17px; font-weight:700; color:#27291F;">${isVi ? 'Tổng hợp chi phí & Hạch toán Folio' : 'Charge Summary & Folio Posting'}</h3>
              </div>
              <span style="font-size:11px; font-weight:600; background:#E7EFEA; color:#35644E; padding:4px 10px; border-radius:4px;">
                ${isVi ? 'Tự động hạch toán Folio (BR-07)' : 'Auto-Folio Integration'}
              </span>
            </div>

            <div style="display:grid; grid-template-columns: 1.4fr 1fr; gap:20px; align-items:start;">
              <!-- Left side: Breakdown of items -->
              <div style="background:#FAF9F6; border:1px solid #E5E0D5; border-radius:8px; padding:16px;">
                <p style="margin:0 0 10px; font-size:13px; font-weight:700; color:#4C4A38; text-transform:uppercase; letter-spacing:0.5px;">
                  ${isVi ? 'Chi tiết các món đã chọn' : 'Selected Items Breakdown'}
                </p>
                <div id="preview-list">
                  <div style="padding:16px 8px; text-align:center; color:#8C8A7E; font-size:13px;">
                    ${isVi ? 'Phòng chưa ghi nhận đơn. Vui lòng bấm dấu (+) ở các bảng trên để chọn đồ uống / tiện ích.' : 'No quantities selected yet. Adjust counts above.'}
                  </div>
                </div>
              </div>

              <!-- Right side: Total and submission button -->
              <div style="background:#F7F4EB; border:1.5px solid #DDD7CA; border-radius:8px; padding:20px;">
                <p style="margin:0 0 12px; font-size:13px; font-weight:700; color:#27291F; text-transform:uppercase; letter-spacing:0.5px;">
                  ${isVi ? 'Hạch toán hóa đơn phòng (Folio)' : 'Folio Settlement'}
                </p>
                <div style="display:flex; justify-content:space-between; margin-bottom:8px; font-size:13px; color:#5A584A;">
                  <span>${isVi ? 'Villa:' : 'Villa:'}</span>
                  <strong>Villa <c:out value="${page.stay.villaNumber}"/></strong>
                </div>
                <div style="display:flex; justify-content:space-between; margin-bottom:8px; font-size:13px; color:#5A584A;">
                  <span>${isVi ? 'Mã đặt phòng:' : 'Booking Ref:'}</span>
                  <strong>GHV-RB-<c:out value="${page.stay.roomBookingId}"/></strong>
                </div>
                <div style="border-top:1px dashed #DDD8CC; margin:14px 0 12px;"></div>
                <div style="display:flex; justify-content:space-between; align-items:baseline; margin-bottom:16px;">
                  <span style="font-size:15px; font-weight:700; color:#27291F;">${isVi ? 'Tổng tiền dự kiến:' : 'Total charges:'}</span>
                  <span style="font-size:22px; font-weight:800; color:#2D6A4F;" id="draft-subtotal-val">0 VNĐ</span>
                </div>
                <div style="display:flex; gap:10px;">
                  <button type="submit" id="btn-post-folio" <c:if test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">disabled title="${isVi ? 'Chế độ chỉ xem đối với nhân viên bảo trì' : 'Read-only for maintenance staff'}" style="opacity:0.5; cursor:not-allowed;"</c:if>
                          style="width:100%; flex:1; background:#35644E; border:none; border-radius:6px; padding:10px; font-size:13px; font-weight:700; color:#FFFFFF; cursor:pointer; box-shadow:0 2px 6px rgba(53,100,78,0.25);">
                    <span id="btn-post-folio-text">${isVi ? 'Xác nhận kiểm kê (Không tiêu thụ)' : 'Confirm Inspection (Zero Consumption)'}</span>
                  </button>
                </div>
              </div>
            </div>
          </div>

        </div>
      </form>



    </div>
  </div>
</div>

<script>
function stepQty(code, delta) {
  var input = document.getElementById('qty_' + code);
  if (!input) return;
  var val = parseInt(input.value, 10) || 0;
  val = Math.max(0, Math.min(parseInt(input.max, 10) || 99, val + delta));
  input.value = val;
  updateSummary();
}

function updateSummary() {
  function fmtMoney(value) { return Math.round(value).toLocaleString('en-US'); }
  var minibarInputs = document.querySelectorAll('.minibar-qty');
  var amenityInputs = document.querySelectorAll('.amenity-qty');
  var mTotalQty = 0;
  var mTotalAmt = 0;
  var aTotalQty = 0;
  var aTotalAmt = 0;
  var linesHtml = '';
  var isVi = ${isVi};
  var unitWord = isVi ? 'món' : 'units';

  minibarInputs.forEach(function(inp) {
    var q = parseInt(inp.value, 10) || 0;
    var price = parseFloat(inp.dataset.price) || 0;
    if (q > 0) {
      mTotalQty += q;
      var sub = q * price;
      mTotalAmt += sub;
      linesHtml += '<div style="display:flex; justify-content:space-between; align-items:center; padding:10px 14px; border-bottom:1px solid #ECE7DC; font-size:13px;">' +
        '<div><strong>' + escapeHtml(inp.dataset.name) + '</strong> <span style="color:#74756D;">(×' + q + ' · ' + fmtMoney(price) + ' VNĐ)</span></div>' +
        '<div style="font-weight:700; color:#2D6A4F;">' + fmtMoney(sub) + ' VNĐ</div>' +
        '</div>';
    }
  });

  amenityInputs.forEach(function(inp) {
    var q = parseInt(inp.value, 10) || 0;
    var price = parseFloat(inp.dataset.price) || 0;
    if (q > 0) {
      aTotalQty += q;
      var sub = q * price;
      aTotalAmt += sub;
      linesHtml += '<div style="display:flex; justify-content:space-between; align-items:center; padding:10px 14px; border-bottom:1px solid #ECE7DC; font-size:13px;">' +
        '<div><strong>' + escapeHtml(inp.dataset.name) + '</strong> <span style="color:#74756D;">(Amenity ×' + q + ' · ' + fmtMoney(price) + ' VNĐ)</span></div>' +
        '<div style="font-weight:700; color:#2D6A4F;">' + fmtMoney(sub) + ' VNĐ</div>' +
        '</div>';
    }
  });

  var totalAll = mTotalQty + aTotalQty;
  var grandTotalAmt = mTotalAmt + aTotalAmt;

  var mbSubtotal = document.getElementById('minibar-subtotal-val');
  if (mbSubtotal) mbSubtotal.textContent = mTotalQty + ' ' + unitWord + ' (' + fmtMoney(mTotalAmt) + ' VNĐ)';

  var aSubtotal = document.getElementById('amenity-subtotal-val');
  if (aSubtotal) aSubtotal.textContent = aTotalQty + ' ' + unitWord + ' (' + fmtMoney(aTotalAmt) + ' VNĐ)';

  var draftSubtotal = document.getElementById('draft-subtotal-val');
  if (draftSubtotal) draftSubtotal.textContent = '' + fmtMoney(grandTotalAmt) + ' VNĐ (' + totalAll + ' ' + unitWord + ')';

  var previewList = document.getElementById('preview-list');
  if (previewList) {
    if (totalAll === 0) {
      previewList.innerHTML = '<div style="padding:16px 12px; text-align:center; color:#555243; font-size:13px; line-height:1.5;">' +
        '<strong>' + (isVi ? 'Trạng thái kiểm kê: Không phát sinh tiêu thụ' : 'Inventory status: No consumption') + '</strong><br>' +
        '<span style="font-size:12px; color:#74756D;">' + (isVi ? 'Khách không sử dụng đồ minibar hoặc tiện ích. Bấm nút bên phải để xác nhận kiểm kê phòng.' : 'No items consumed. Click button on the right to confirm inspection.') + '</span>' +
        '</div>';
    } else {
      previewList.innerHTML = linesHtml;
    }
  }

  var postBtnText = document.getElementById('btn-post-folio-text');
  var postBtn = document.getElementById('btn-post-folio');
  if (postBtnText) {
    if (totalAll === 0) {
      postBtnText.textContent = isVi ? 'Xác nhận kiểm kê (Không tiêu thụ)' : 'Confirm Inspection (Zero Consumption)';
      if (postBtn) postBtn.style.background = '#35644E';
    } else {
      postBtnText.textContent = (isVi ? 'Đẩy vào Folio phòng (' : 'Post to folio (') + fmtMoney(grandTotalAmt) + ' VNĐ) →';
      if (postBtn) postBtn.style.background = '#27291F';
    }
  }
}

// Call on page load
updateSummary();

function escapeHtml(str) {
  var div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}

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
