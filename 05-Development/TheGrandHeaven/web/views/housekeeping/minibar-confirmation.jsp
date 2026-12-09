<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Minibar Recorded - The Grand Haven">
  <title>${isVi ? 'Đã ghi nhận Minibar & Tiện ích' : 'Minibar & Amenity Recorded'} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3525 a { text-decoration: none; display: block; }
    .confirm-card {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 10px;
      padding: 28px;
      max-width: 680px;
      margin-top: 20px;
      box-sizing: border-box;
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
        <p class="text-3524"><span class="text-rgb-53-100-78">${isVi ? 'Đang trong ca · 07:00–15:00' : 'On shift · 07:00–15:00'}</span></p>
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
      <p class="text-3539"><span class="text-white"><span data-today>22 Oct 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-3540">
      <p class="text-3541">
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-3543">
    <div class="top-bar-3544">
      <p class="text-3545"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-3546">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>
    <div class="content-3551">
      <div class="page-heading-3552">
        <p class="text-3553"><span class="text-rgb-39-41-31">${isVi ? "Vận hành buồng phòng" : "Housekeeping operations"}</span></p>
        <p class="text-3554"><span class="text-rgb-39-41-31">${isVi ? "Đã ghi nhận Minibar & Tiện ích" : "Minibar & Amenity Recorded"}</span></p>
      </div>

      <div class="confirm-card">
        <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 16px;">
          <div>
            <h2 style="margin: 0; font-size: 18px; color: #27291F;">Villa <c:out value="${record.villaNumber}"/></h2>
          </div>
        </div>

        <div style="background: #FAFAF8; border: 1px solid #E7E1D8; border-radius: 8px; padding: 14px 18px; margin-bottom: 20px;">
          <p style="margin: 0 0 8px 0; font-size: 14px; font-weight: 600; color: #27291F;">${isVi ? "Các món đã ghi nhận" : "Recorded line items"} (<c:out value="${record.totalUnits}"/>&nbsp;${isVi ? "món" : "total units"}):</p>
          <ul style="margin: 0; padding-left: 20px; font-size: 13px; color: #3B4034; line-height: 1.8;">
            <c:forEach var="line" items="${record.lines}">
              <li>
                <c:set var="lineItemName" value="${line.itemName}"/>
                <c:if test="${isVi}">
                  <c:choose>
                    <c:when test="${line.itemName eq 'Artisan Coconut Water'}"><c:set var="lineItemName" value="Nước dừa tươi Artisan"/></c:when>
                    <c:when test="${line.itemName eq 'San Pellegrino Sparkling Water 500ml'}"><c:set var="lineItemName" value="Nước khoáng có ga San Pellegrino 500ml"/></c:when>
                    <c:when test="${line.itemName eq 'Heineken Silver Draught Beer'}"><c:set var="lineItemName" value="Bia lon Heineken Silver"/></c:when>
                    <c:when test="${line.itemName eq 'Phu Quoc Local Craft IPA 330ml'}"><c:set var="lineItemName" value="Bia thủ công Phú Quốc IPA 330ml"/></c:when>
                    <c:when test="${line.itemName eq 'Moët & Chandon Brut Imperial 200ml'}"><c:set var="lineItemName" value="Sâm panh Moët & Chandon Brut 200ml"/></c:when>
                    <c:when test="${line.itemName eq 'Chateau Bordeaux Rouge 375ml'}"><c:set var="lineItemName" value="Rượu vang đỏ Chateau Bordeaux 375ml"/></c:when>
                    <c:when test="${line.itemName eq 'Sauvignon Blanc Marlborough 375ml'}"><c:set var="lineItemName" value="Rượu vang trắng Sauvignon Blanc 375ml"/></c:when>
                    <c:when test="${line.itemName eq 'Cold-Pressed Fresh Orange Juice'}"><c:set var="lineItemName" value="Nước cam tươi ép lạnh"/></c:when>
                    <c:when test="${line.itemName eq 'Gourmet Roasted Macadamia & Nuts'}"><c:set var="lineItemName" value="Hạt mắc ca & hạt sấy cao cấp"/></c:when>
                    <c:when test="${line.itemName eq 'Grand Haven Artisan Dark Chocolate'}"><c:set var="lineItemName" value="Sô-cô-la đen Grand Haven Artisan"/></c:when>
                    <c:when test="${line.itemName eq 'Organic Hibiscus Detox Herbal Tea'}"><c:set var="lineItemName" value="Trà thảo mộc Detox Hibiscus hữu cơ"/></c:when>
                    <c:when test="${line.itemName eq 'Red Bull Energy Drink 250ml'}"><c:set var="lineItemName" value="Nước tăng lực Red Bull 250ml"/></c:when>
                    <c:when test="${line.itemName eq 'Lemongrass & Lavender Essential Oil'}"><c:set var="lineItemName" value="Tinh dầu sả chanh & hoa oải hương"/></c:when>
                    <c:when test="${line.itemName eq 'The Grand Haven Premium Silk Bathrobe'}"><c:set var="lineItemName" value="Áo choàng tắm lụa cao cấp Grand Haven"/></c:when>
                    <c:when test="${line.itemName eq 'Organic Bamboo Toothbrush & Paste Set'}"><c:set var="lineItemName" value="Bộ bàn chải tre & kem đánh răng hữu cơ"/></c:when>
                    <c:when test="${line.itemName eq 'Luxury Wooden Shaving Razor & Foam Set'}"><c:set var="lineItemName" value="Bộ dao cạo gỗ & bọt cạo râu cao cấp"/></c:when>
                    <c:when test="${line.itemName eq 'Mineral Himalayan Dead Sea Bath Salt'}"><c:set var="lineItemName" value="Muối khoáng tắm biển chết Himalaya"/></c:when>
                    <c:when test="${line.itemName eq 'Handwoven Eco Linen Beach Tote Bag'}"><c:set var="lineItemName" value="Túi cói đi biển dệt tay cao cấp"/></c:when>
                    <c:when test="${line.itemName eq 'Extra Hypoallergenic Goose Pillow'}"><c:set var="lineItemName" value="Gối lông ngỗng chống dị ứng cấp thêm"/></c:when>
                    <c:when test="${line.itemName eq 'Organic Coffee & Coconut Body Scrub'}"><c:set var="lineItemName" value="Tẩy tế bào chết cà phê dừa hữu cơ"/></c:when>
                  </c:choose>
                </c:if>
                <strong><c:out value="${lineItemName}"/></strong> (<c:out value="${line.category eq 'MINIBAR' ? 'Minibar' : (isVi ? 'Tiện ích' : 'Amenity')}"/>) —
                <span style="font-weight: 600; color: #27291F;"><c:out value="${line.quantity}"/>&nbsp;${isVi ? 'món' : 'units'}</span>
                <c:if test="${line.unitPrice != null}">
                  · <fmt:formatNumber value="${line.unitPrice}" pattern="#,##0"/> VNĐ&nbsp;${isVi ? '/ món' : 'each'} = <strong><fmt:formatNumber value="${line.subtotal}" pattern="#,##0"/> VNĐ</strong>
                </c:if>
              </li>
            </c:forEach>
          </ul>
          <c:if test="${record.totalAmount != null}">
            <div style="margin-top: 12px; padding-top: 10px; border-top: 1px dashed #DDD8CC; display: flex; justify-content: space-between; font-weight: 600; font-size: 15px; color: #27291F;">
              <span>${isVi ? "Tổng tiền ghi vào Folio:" : "Total Posted to Folio:"}</span>
              <span style="color: #35644E; font-size: 16px;"><fmt:formatNumber value="${record.totalAmount}" pattern="#,##0"/> VNĐ</span>
            </div>
          </c:if>
        </div>

        <p style="font-size: 13px; color: #74756D; margin-bottom: 24px;">
          ${isVi ? "Trạng thái tính phí:" : "Billing status:"} <span style="color: #35644E; font-weight: 600;"><c:choose><c:when test="${isVi and (empty record.billingStatus or record.billingStatus eq 'Billed')}">Đã cộng vào hóa đơn tổng</c:when><c:when test="${isVi and record.billingStatus eq 'Waived'}">Miễn phí</c:when><c:when test="${isVi}"><c:out value="${record.billingStatus}"/></c:when><c:otherwise><c:out value="${not empty record.billingStatus ? record.billingStatus : 'Billed'}"/></c:otherwise></c:choose></span>
        </p>

        <div style="display: flex; gap: 12px; flex-wrap: wrap;">
          <c:url value="/housekeeping/minibar" var="recordAgainUrl">
            <c:param name="villaId" value="${record.villaId}"/>
          </c:url>
          <%-- [ĐIỀU HƯỚNG] LINK ghi nhận thêm cho villa — GET /housekeeping/minibar?villaId=...
               → Servlet xử lý   : RecordMinibarServlet.java doGet() dòng 84
               → Sau khi bấm     : forward (RecordMinibarServlet.java dòng 97) tới /views/housekeeping/minibar-record.jsp
               → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/minibar?villaId=... Status 200
          --%>
          <a href="${recordAgainUrl}" class="action-4182" style="text-decoration: none;">
            <p class="text-4183"><span class="text-rgb-248-246-239">${isVi ? "Ghi nhận thêm cho Villa " : "Record more for Villa "}<c:out value="${record.villaNumber}"/></span></p>
          </a>
          <a href="${pageContext.request.contextPath}/housekeeping/minibar" class="action-4196" style="text-decoration: none;">
            <p class="text-4197"><span class="text-rgb-39-41-31">${isVi ? "Chọn villa khác" : "Select another villa"}</span></p>
          </a>
          <a href="${pageContext.request.contextPath}/housekeeping/dashboard" class="action-4196" style="text-decoration: none;">
            <p class="text-4197"><span class="text-rgb-39-41-31">${isVi ? "Về bảng điều khiển" : "Back to dashboard"}</span></p>
          </a>
        </div>

      </div>
    </div>
  </div>
</div>

<script>
(function() {
  var d = new Date();
  var opts = { day: 'numeric', month: 'short', year: 'numeric' };
  var formatted = d.toLocaleDateString(${isVi ? "'vi-VN'" : "'en-GB'"}, opts);
  document.querySelectorAll('[data-today]').forEach(function(el) {
    el.textContent = formatted;
  });
})();
</script>
</body>
</html>
