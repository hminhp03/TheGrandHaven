<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Select Villa - Minibar & Amenity - The Grand Haven">
  <title>${not empty msg['hk.mb.select.title'] ? msg['hk.mb.select.title'] : (isVi ? 'Chọn Villa ghi nhận Minibar & Tiện ích' : 'Select Villa for Minibar & Amenity')} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter:400,500,600,700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3525 a { text-decoration: none; display: block; }
    .select-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 16px;
      width: 100%;
      margin-top: 10px;
    }
    .select-card {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      gap: 16px;
      box-shadow: 0 1px 3px rgba(0,0,0,0.03);
    }
    .hk-btn-primary {
      background: #35644E;
      color: #FFFFFF;
      border: none;
      border-radius: 8px;
      padding: 10px 18px;
      font-size: 13.5px;
      font-weight: 600;
      cursor: pointer;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      text-decoration: none;
      transition: background 0.15s ease;
    }
    .hk-btn-primary:hover {
      background: #2B5240;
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
    <!-- Top Bar with Language Dropdown -->
    <div class="top-bar-3544">
      <p class="text-3545"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-3546">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>

    <!-- Content Area -->
    <div class="content-3551">
      <c:if test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">
        <div style="background: #FEF3C7; border: 1.5px solid #F59E0B; border-radius: 8px; padding: 12px 18px; margin-bottom: 16px; font-size: 13.5px; color: #92400E; display: flex; align-items: center; justify-content: space-between;">
          <div style="display: flex; align-items: center; gap: 10px;">
            <span>
              <strong>${isVi ? 'Chế độ: Nhân viên bảo trì (Chỉ xem Minibar)' : 'Mode: Maintenance Staff (Read-only)'}</strong><br>
              <span style="font-size: 12.5px; opacity: 0.95;">${isVi ? 'Bạn có thể xem lịch sử tiêu thụ và kiểm kê minibar, nhưng không thể ghi nhận hoặc tính phí folio.' : 'You can view minibar consumption, but editing and posting folio charges are disabled.'}</span>
            </span>
          </div>
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration: none; padding: 6px 14px; background: #92400E; color: #FFFFFF; border-radius: 6px; font-size: 12px; font-weight: 700; white-space: nowrap;">
            ${isVi ? 'Sang trang Bảo trì →' : 'Go to Maintenance →'}
          </a>
        </div>
      </c:if>
      <div class="page-heading-3552">
        <p class="text-3553" style="font-size: 12.5px; text-transform: uppercase; letter-spacing: 0.5px; color: #74756D; font-weight: 600; margin: 0 0 4px 0;">${not empty msg['hk.dash.title'] ? msg['hk.dash.title'] : (isVi ? 'Vận hành buồng phòng' : 'Housekeeping operations')}</p>
        <h1 class="text-3554" style="font-size: 24px; font-weight: 700; color: #27291F; margin: 0;">${not empty msg['hk.mb.select.title'] ? msg['hk.mb.select.title'] : (isVi ? 'Chọn Villa ghi nhận Minibar & Tiện ích' : 'Select Villa for Minibar & Amenity')}</h1>
      </div>

      <c:choose>
        <c:when test="${empty stays}">
          <div style="background: #FFFFFF; border: 1px solid #DDD8CC; border-radius: 12px; padding: 48px 24px; text-align: center; color: #74756D; margin-top: 10px;">
            <p style="font-size: 16px; margin: 0 0 8px 0; color: #27291F; font-weight: 600;">${not empty msg['hk.mb.select.empty'] ? msg['hk.mb.select.empty'] : (isVi ? 'Không có phòng nào đủ điều kiện' : 'No active stays eligible')}</p>
            <p style="margin: 0; font-size: 13.5px;">${not empty msg['hk.mb.select.empty_desc'] ? msg['hk.mb.select.empty_desc'] : (isVi ? 'Hiện không có căn villa nào đang có khách với folio mở sẵn sàng ghi nhận minibar.' : 'There are currently no occupied villas with open folios ready for minibar recording.')}</p>
          </div>
        </c:when>
        <c:otherwise>
          <div class="select-grid">
            <c:forEach var="stay" items="${stays}">
              <div class="select-card">
                <div>
                  <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px;">
                    <h3 style="margin: 0; font-size: 18px; color: #27291F; font-weight: 700;">Villa <c:out value="${stay.villaNumber}"/></h3>
                    <span style="font-size: 11.5px; font-weight: 600; color: #35644E; background: #E7EFEA; padding: 3px 8px; border-radius: 4px;">${not empty msg['hk.mb.select.open_folio'] ? msg['hk.mb.select.open_folio'] : (isVi ? 'Folio đang mở' : 'Open folio')}</span>
                  </div>
                  <p style="margin: 0 0 6px 0; font-size: 13px; color: #74756D;">
                    ${not empty msg['hk.mb.select.stay'] ? msg['hk.mb.select.stay'] : (isVi ? 'Lưu trú' : 'Stay')} #<c:out value="${stay.roomBookingId}"/> · ${not empty msg['hk.mb.select.villa_id'] ? msg['hk.mb.select.villa_id'] : (isVi ? 'Mã Villa' : 'Villa ID')}: <c:out value="${stay.villaId}"/>
                  </p>
                  <p style="margin: 0; font-size: 13px; color: #27291F;">
                    <c:if test="${not empty stay.checkInDate}">${not empty msg['hk.mb.select.check_in'] ? msg['hk.mb.select.check_in'] : (isVi ? 'Nhận phòng' : 'Check-in')}: <c:out value="${stay.checkInDate}"/></c:if>
                    <c:if test="${not empty stay.checkOutDate}"> · ${not empty msg['hk.mb.select.check_out'] ? msg['hk.mb.select.check_out'] : (isVi ? 'Trả phòng' : 'Check-out')}: <c:out value="${stay.checkOutDate}"/></c:if>
                  </p>
                </div>
                <c:url value="/housekeeping/minibar" var="minibarUrl">
                  <c:param name="villaId" value="${stay.villaId}"/>
                </c:url>
                <%-- [ĐIỀU HƯỚNG] LINK mở trang ghi nhận minibar cho villa — GET /housekeeping/minibar?villaId=...
                     → Servlet xử lý   : RecordMinibarServlet.java doGet() dòng 84
                     → Sau khi bấm     : forward (RecordMinibarServlet.java dòng 97) tới /views/housekeeping/minibar-record.jsp
                     → Nghiệp vụ BR-07: Tải danh mục minibar, số lượng kiểm kê và thông tin Folio đang mở của villa
                     → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/minibar?villaId=... Status 200
                --%>
                <a href="${minibarUrl}" class="hk-btn-primary">
                  <span>${not empty msg['hk.mb.select.btn_record'] ? msg['hk.mb.select.btn_record'] : (isVi ? 'Ghi nhận tiêu thụ' : 'Record consumption')}</span>
                </a>
              </div>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>

      <!-- Recent Consumption History Section (Resort-wide) -->
      <div style="background: #FFFFFF; border: 1px solid #DDD8CC; border-radius: 12px; padding: 24px; margin-top: 28px; width: 100%; box-sizing: border-box; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
        <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 18px; flex-wrap: wrap; gap: 14px;">
          <div>
            <div style="display: flex; align-items: center; gap: 10px;">
              <h2 style="margin: 0; font-size: 18px; color: #27291F; font-weight: 700;">
                ${isVi ? 'Lịch sử ghi nhận Minibar & Tiện ích gần đây' : 'Recent Minibar & Amenity Consumption Records'}
              </h2>
              <span id="historyRecordBadge" style="background: #F2EFE9; color: #4E4F48; font-size: 12px; font-weight: 600; padding: 2px 10px; border-radius: 12px; border: 1px solid #E2DED5;">
                <span id="historyVisibleCount">${not empty recentHistory ? fn:length(recentHistory) : 0}</span>&nbsp;${isVi ? 'bản ghi' : 'records'}
              </span>
            </div>
          </div>

          <!-- Villa Filter Control -->
          <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
            <label for="historyVillaFilter" style="font-size: 12.5px; font-weight: 600; color: #74756D;">
              ${isVi ? 'Lọc theo phòng:' : 'Filter by villa:'}
            </label>
            <div style="position: relative;">
              <select id="historyVillaFilter" onchange="filterHistoryByVilla()" style="padding: 7px 32px 7px 12px; font-size: 12.5px; font-weight: 600; border: 1.5px solid #DDD8CC; border-radius: 8px; background: #FFFFFF; color: #27291F; cursor: pointer; outline: none; appearance: none; -webkit-appearance: none; min-width: 170px;">
                <option value="">${isVi ? 'Tất cả các phòng' : 'All villas'}</option>
              </select>
              <div style="position: absolute; right: 12px; top: 50%; transform: translateY(-50%); pointer-events: none; color: #74756D; font-size: 10px;">▼</div>
            </div>
            <button type="button" id="btnResetHistoryFilter" onclick="resetHistoryFilter()" style="display: none; padding: 6px 12px; font-size: 12px; font-weight: 600; background: #F5F2EA; color: #B42318; border: 1px solid #DDD8CC; border-radius: 6px; cursor: pointer; align-items: center; gap: 4px;">
              ${isVi ? 'Bỏ lọc' : 'Clear'}
            </button>
          </div>
        </div>

        <c:choose>
          <c:when test="${empty recentHistory}">
            <div style="padding: 36px 16px; text-align: center; color: #74756D; background: #FAF8F3; border-radius: 8px; border: 1px dashed #DDD8CC;">
              <p style="margin: 0; font-size: 14px; font-weight: 500;">
                ${isVi ? 'Chưa có lượt ghi nhận minibar hoặc tiện ích nào gần đây.' : 'No recent minibar or amenity consumption records logged yet.'}
              </p>
            </div>
          </c:when>
          <c:otherwise>
            <div id="historyTableWrapper" style="overflow-x: auto;">
              <table style="width: 100%; border-collapse: collapse; font-size: 13px;">
                <thead>
                  <tr style="border-bottom: 1px solid #E7E1D8; background: #FAF8F3; text-align: left; color: #74756D; font-size: 12px;">
                    <th style="padding: 10px 12px; font-weight: 600;">${isVi ? 'Thời gian ghi nhận' : 'Recorded Time'}</th>
                    <th style="padding: 10px 12px; font-weight: 600;">${isVi ? 'Biệt thự' : 'Villa'}</th>
                    <th style="padding: 10px 12px; font-weight: 600;">${isVi ? 'Mặt hàng' : 'Item'}</th>
                    <th style="padding: 10px 12px; font-weight: 600;">${isVi ? 'Phân loại' : 'Category'}</th>
                    <th style="padding: 10px 12px; font-weight: 600; text-align: center;">${isVi ? 'Số lượng' : 'Quantity'}</th>
                    <th style="padding: 10px 12px; font-weight: 600; text-align: center;">${isVi ? 'Trạng thái' : 'Status'}</th>
                    <th style="padding: 10px 12px; font-weight: 600; text-align: right;">${isVi ? 'Thao tác' : 'Action'}</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="h" items="${recentHistory}">
                    <tr class="history-item-row" data-villa="<c:out value='${h.villaNumber}'/>" style="border-bottom: 1px solid #F5F2EA; transition: background 0.15s ease;" onmouseover="this.style.background='#FDFCF9'" onmouseout="this.style.background='transparent'">
                      <td style="padding: 12px 12px; white-space: nowrap;">
                        <div style="font-weight: 600; color: #27291F;"><c:out value="${not empty h.formattedDate ? h.formattedDate : h.recordedAt}"/></div>
                        <c:if test="${not empty h.formattedTime}">
                          <div style="font-size: 11px; color: #74756D; margin-top: 2px;">
                            <c:out value="${h.formattedTime}"/>
                          </div>
                        </c:if>
                      </td>
                      <td style="padding: 12px 12px; white-space: nowrap;">
                        <span style="display: inline-block; font-weight: 600; color: #2A503D; background: #EBF3ED; border: 1px solid #CDE1D4; padding: 3px 9px; border-radius: 6px; font-size: 12px;">
                          Villa <c:out value="${h.villaNumber}"/>
                        </span>
                      </td>
                      <td style="padding: 12px 12px; color: #27291F; font-weight: 600;">
                        <c:set var="historyItemName" value="${h.itemName}"/>
                        <c:if test="${isVi}">
                          <c:choose>
                            <c:when test="${h.itemName eq 'Artisan Coconut Water'}"><c:set var="historyItemName" value="Nước dừa tươi Artisan"/></c:when>
                            <c:when test="${h.itemName eq 'San Pellegrino Sparkling Water 500ml'}"><c:set var="historyItemName" value="Nước khoáng có ga San Pellegrino 500ml"/></c:when>
                            <c:when test="${h.itemName eq 'Heineken Silver Draught Beer'}"><c:set var="historyItemName" value="Bia lon Heineken Silver"/></c:when>
                            <c:when test="${h.itemName eq 'Phu Quoc Local Craft IPA 330ml'}"><c:set var="historyItemName" value="Bia thủ công Phú Quốc IPA 330ml"/></c:when>
                            <c:when test="${h.itemName eq 'Moët & Chandon Brut Imperial 200ml'}"><c:set var="historyItemName" value="Sâm panh Moët & Chandon Brut 200ml"/></c:when>
                            <c:when test="${h.itemName eq 'Chateau Bordeaux Rouge 375ml'}"><c:set var="historyItemName" value="Rượu vang đỏ Chateau Bordeaux 375ml"/></c:when>
                            <c:when test="${h.itemName eq 'Sauvignon Blanc Marlborough 375ml'}"><c:set var="historyItemName" value="Rượu vang trắng Sauvignon Blanc 375ml"/></c:when>
                            <c:when test="${h.itemName eq 'Cold-Pressed Fresh Orange Juice'}"><c:set var="historyItemName" value="Nước cam tươi ép lạnh"/></c:when>
                            <c:when test="${h.itemName eq 'Gourmet Roasted Macadamia & Nuts'}"><c:set var="historyItemName" value="Hạt mắc ca & hạt sấy cao cấp"/></c:when>
                            <c:when test="${h.itemName eq 'Grand Haven Artisan Dark Chocolate'}"><c:set var="historyItemName" value="Sô-cô-la đen Grand Haven Artisan"/></c:when>
                            <c:when test="${h.itemName eq 'Organic Hibiscus Detox Herbal Tea'}"><c:set var="historyItemName" value="Trà thảo mộc Detox Hibiscus hữu cơ"/></c:when>
                            <c:when test="${h.itemName eq 'Red Bull Energy Drink 250ml'}"><c:set var="historyItemName" value="Nước tăng lực Red Bull 250ml"/></c:when>
                            <c:when test="${h.itemName eq 'Lemongrass & Lavender Essential Oil'}"><c:set var="historyItemName" value="Tinh dầu sả chanh & hoa oải hương"/></c:when>
                            <c:when test="${h.itemName eq 'The Grand Haven Premium Silk Bathrobe'}"><c:set var="historyItemName" value="Áo choàng tắm lụa cao cấp Grand Haven"/></c:when>
                            <c:when test="${h.itemName eq 'Organic Bamboo Toothbrush & Paste Set'}"><c:set var="historyItemName" value="Bộ bàn chải tre & kem đánh răng hữu cơ"/></c:when>
                            <c:when test="${h.itemName eq 'Luxury Wooden Shaving Razor & Foam Set'}"><c:set var="historyItemName" value="Bộ dao cạo gỗ & bọt cạo râu cao cấp"/></c:when>
                            <c:when test="${h.itemName eq 'Mineral Himalayan Dead Sea Bath Salt'}"><c:set var="historyItemName" value="Muối khoáng tắm biển chết Himalaya"/></c:when>
                            <c:when test="${h.itemName eq 'Handwoven Eco Linen Beach Tote Bag'}"><c:set var="historyItemName" value="Túi cói đi biển dệt tay cao cấp"/></c:when>
                            <c:when test="${h.itemName eq 'Extra Hypoallergenic Goose Pillow'}"><c:set var="historyItemName" value="Gối lông ngỗng chống dị ứng cấp thêm"/></c:when>
                            <c:when test="${h.itemName eq 'Organic Coffee & Coconut Body Scrub'}"><c:set var="historyItemName" value="Tẩy tế bào chết cà phê dừa hữu cơ"/></c:when>
                          </c:choose>
                        </c:if>
                        <c:out value="${historyItemName}"/>
                      </td>
                      <td style="padding: 12px 12px; white-space: nowrap;">
                        <c:choose>
                          <c:when test="${h.category == 'MINIBAR'}">
                            <span style="background: #FBF6EE; color: #8C6225; border: 1px solid #ECD8B8; font-size: 11px; font-weight: 600; padding: 2px 8px; border-radius: 4px;">Minibar</span>
                          </c:when>
                          <c:otherwise>
                            <span style="background: #EFF6FF; color: #1D4ED8; border: 1px solid #DBEAFE; font-size: 11px; font-weight: 600; padding: 2px 8px; border-radius: 4px;">${isVi ? 'Tiện ích' : 'Amenity'}</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="padding: 12px 12px; text-align: center; white-space: nowrap;">
                        <span style="display: inline-flex; align-items: center; gap: 3px; background: #F5F3EF; border: 1px solid #E5E1D8; padding: 3px 10px; border-radius: 6px; font-weight: 700; color: #27291F; font-size: 13px;">
                          <c:out value="${h.quantity}"/>&nbsp;<span style="font-size: 11px; font-weight: normal; color: #74756D;">${isVi ? 'món' : 'units'}</span>
                        </span>
                      </td>
                      <td style="padding: 12px 12px; text-align: center; white-space: nowrap;">
                        <c:choose>
                          <c:when test="${h.billingStatus == 'Billed'}">
                            <span style="background: #ECFDF5; color: #065F46; border: 1px solid #A7F3D0; font-size: 11px; font-weight: 600; padding: 3px 8px; border-radius: 4px;">${isVi ? 'Đã cộng vào hóa đơn tổng' : 'Billed'}</span>
                          </c:when>
                          <c:when test="${h.billingStatus == 'Waived'}">
                            <span style="background: #F3F4F6; color: #4B5563; border: 1px solid #E5E7EB; font-size: 11px; font-weight: 600; padding: 3px 8px; border-radius: 4px;">${isVi ? 'Miễn phí' : 'Waived'}</span>
                          </c:when>
                          <c:otherwise>
                            <span style="background: #FFFBEB; color: #B45309; border: 1px solid #FDE68A; font-size: 11px; font-weight: 600; padding: 3px 8px; border-radius: 4px;">${isVi ? 'Chưa thanh toán' : 'Unbilled'}</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="padding: 10px 12px; text-align: right; white-space: nowrap;">
                        <c:choose>
                          <c:when test="${not empty h.submissionId}">
                            <%-- [ĐIỀU HƯỚNG] LINK xem biên lai xác nhận kiểm kê — GET /housekeeping/minibar/confirmation?submissionId=...
                                 → Servlet xử lý   : MinibarConfirmationServlet.java doGet() dòng 45
                                 → Sau khi bấm     : forward tới /views/housekeeping/minibar-confirmation.jsp
                                 → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/minibar/confirmation?submissionId=... Status 200
                            --%>
                            <a href="${pageContext.request.contextPath}/housekeeping/minibar/confirmation?submissionId=${h.submissionId}"
                               style="text-decoration: none; display: inline-flex; align-items: center; gap: 4px; padding: 4px 10px; background: #E7EFEA; color: #35644E; font-size: 11.5px; font-weight: 600; border-radius: 4px; border: 1px solid #C8DDD0;"
                               title="${isVi ? 'Xem lại chi tiết phiếu xác nhận' : 'View receipt'}">
                              <span>${isVi ? 'Xem phiếu' : 'View receipt'}</span>
                            </a>
                          </c:when>
                          <c:otherwise>
                            <span style="color: #A09E95; font-size: 11px;">—</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
            <div id="historyFilterEmptyAlert" style="display: none; padding: 36px 16px; text-align: center; color: #74756D; background: #FAF8F3; border-radius: 8px; border: 1px dashed #DDD8CC; margin-top: 10px;">
              <p style="margin: 0; font-size: 14px; font-weight: 500;">
                ${isVi ? 'Không tìm thấy lượt ghi nhận minibar / tiện ích nào cho phòng này.' : 'No minibar or amenity consumption records found for this villa.'}
              </p>
              <button type="button" onclick="resetHistoryFilter()" style="margin-top: 10px; padding: 6px 16px; font-size: 12px; font-weight: 700; background: #35644E; color: #FFFFFF; border: none; border-radius: 6px; cursor: pointer;">
                ${isVi ? 'Xem tất cả phòng' : 'View all villas'}
              </button>
            </div>
          </c:otherwise>
        </c:choose>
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

function initHistoryVillaFilter() {
  var select = document.getElementById('historyVillaFilter');
  if (!select) return;

  var rows = document.querySelectorAll('.history-item-row');
  var villaCounts = {};

  rows.forEach(function(row) {
    var v = (row.getAttribute('data-villa') || '').trim();
    if (v) {
      villaCounts[v] = (villaCounts[v] || 0) + 1;
    }
  });

  // Also collect any villas from active stays on page if not already in villaCounts
  document.querySelectorAll('.select-card h3').forEach(function(el) {
    var txt = el.textContent || '';
    var match = txt.match(/Villa\s+([A-Za-z0-9\-]+)/i);
    if (match && match[1]) {
      var vNum = match[1].trim();
      if (typeof villaCounts[vNum] === 'undefined') {
        villaCounts[vNum] = 0;
      }
    }
  });

  // Sort villas naturally (e.g. V-101, V-102, V-201, V-302...)
  var sortedVillas = Object.keys(villaCounts).sort(function(a, b) {
    return a.localeCompare(b, undefined, { numeric: true, sensitivity: 'base' });
  });

  sortedVillas.forEach(function(v) {
    var opt = document.createElement('option');
    opt.value = v;
    var count = villaCounts[v];
    opt.textContent = 'Villa ' + v + (count > 0 ? ' (' + count + ')' : ' (0)');
    select.appendChild(opt);
  });

  // Check if URL has filterVilla param
  try {
    var urlParams = new URLSearchParams(window.location.search);
    var vParam = urlParams.get('filterVilla') || urlParams.get('villa');
    if (vParam) {
      select.value = vParam.replace(/^Villa\s+/i, '').trim();
      filterHistoryByVilla();
    }
  } catch (e) {}
}

function filterHistoryByVilla() {
  var select = document.getElementById('historyVillaFilter');
  if (!select) return;

  var selected = (select.value || '').trim();
  var rows = document.querySelectorAll('.history-item-row');
  var visibleCount = 0;

  rows.forEach(function(row) {
    var rowVilla = (row.getAttribute('data-villa') || '').trim();
    if (!selected || rowVilla === selected) {
      row.style.display = '';
      visibleCount++;
    } else {
      row.style.display = 'none';
    }
  });

  var countSpan = document.getElementById('historyVisibleCount');
  if (countSpan) {
    countSpan.textContent = visibleCount;
  }

  var resetBtn = document.getElementById('btnResetHistoryFilter');
  if (resetBtn) {
    resetBtn.style.display = selected ? 'inline-flex' : 'none';
  }

  var emptyAlert = document.getElementById('historyFilterEmptyAlert');
  var tableWrapper = document.getElementById('historyTableWrapper');
  if (emptyAlert && tableWrapper) {
    if (visibleCount === 0 && rows.length > 0) {
      emptyAlert.style.display = 'block';
      tableWrapper.style.display = 'none';
    } else {
      emptyAlert.style.display = 'none';
      tableWrapper.style.display = 'block';
    }
  }
}

function resetHistoryFilter() {
  var select = document.getElementById('historyVillaFilter');
  if (select) {
    select.value = '';
    filterHistoryByVilla();
  }
}

document.addEventListener('DOMContentLoaded', function() {
  initHistoryVillaFilter();
});
</script>
</body>
</html>
