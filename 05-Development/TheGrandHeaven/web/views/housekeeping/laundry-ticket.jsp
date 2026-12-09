<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Laundry Ticket - The Grand Haven">
  <title>${isVi ? "Phiếu giặt là #" : "Laundry Ticket "}<c:out value="${ticket.ticketCode}"/> - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-10 a { text-decoration: none; display: block; }
    .ticket-card {
      background: #FFFFFF;
      border: 1px solid #DDD8CC;
      border-radius: 10px;
      padding: 28px;
      max-width: 680px;
      box-sizing: border-box;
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
      <p class="text-5"><span class="text-rgb-248-246-239">${not empty msg['app.staff_ops'] ? msg['app.staff_ops'] : (isVi ? 'VẬN HÀNH NHÂN VIÊN' : 'STAFF OPERATIONS')}</span></p>
    </div>
    </a>
    <div class="workspace-6">
      <p class="text-7"><span class="text-rgb-248-246-239"><c:choose><c:when test="${sessionScope.staffRole eq 'MAINTENANCE_STAFF'}">${isVi ? 'Kỹ thuật & Bảo trì' : 'Maintenance Operations'}</c:when><c:otherwise>${not empty msg['hk.workspace'] ? msg['hk.workspace'] : (isVi ? 'Không gian Buồng phòng' : 'Housekeeping workspace')}</c:otherwise></c:choose></span></p>
      <div class="status-badge-8">
        <p class="text-9"><span class="text-rgb-53-100-78">${isVi ? 'Đang trong ca · 07:00–15:00' : 'On shift · 07:00–15:00'}</span></p>
      </div>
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
      <p class="text-22"><span class="text-rgb-248-246-239">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'CƠ SỞ' : 'PROPERTY')}</span></p>
      <p class="text-23"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-24"><span class="text-rgb-248-246-239"><span data-today>22 Oct 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-25">
      <p class="text-26"><span class="text-rgb-248-246-239"><c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Sofia Mendes'}"/></span></p>
      <p class="text-27"><a href="${pageContext.request.contextPath}/auth/logout" style="color: rgba(255,255,255,0.7); text-decoration: none;"><span class="text-rgb-248-246-239">${isVi ? 'Hồ sơ &amp; Phân quyền ▾' : 'Profile &amp; access ▾'}</span></a></p>
    </div>
  </div>

  <!-- Workspace Area -->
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
      <div class="page-heading-37">
        <div class="title-block-45">
          <p class="text-46"><span class="text-rgb-39-41-31">${isVi ? "VẬN HÀNH BUỒNG PHÒNG" : "HOUSEKEEPING OPERATIONS"}</span></p>
          <p class="text-47"><span class="text-rgb-39-41-31">${isVi ? "Phiếu giặt là #" : "Laundry Ticket "}<c:out value="${ticket.ticketCode}"/></span></p>
        </div>
      </div>

      <div class="ticket-card">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px;">
          <div>
            <h2 style="margin: 0 0 6px 0; font-size: 20px; color: #27291F;">Villa <c:out value="${ticket.villaNumber}"/></h2>
            <p style="margin: 0; font-size: 13px; color: #74756D;">
              ${isVi ? 'Dịch vụ:' : 'Service:'} <strong>
                <c:choose>
                  <c:when test="${ticket.serviceType eq 'WASH_AND_FOLD'}">${isVi ? 'Giặt &amp; Gấp' : 'Wash &amp; Fold'}</c:when>
                  <c:when test="${ticket.serviceType eq 'DRY_CLEANING'}">${isVi ? 'Giặt khô cao cấp' : 'Premium Dry Cleaning'}</c:when>
                  <c:when test="${ticket.serviceType eq 'EXPRESS_ECO_STEAM'}">${isVi ? 'Hấp sinh thái Eco-Steam' : 'Express Eco-Steam'}</c:when>
                  <c:otherwise><c:out value="${ticket.serviceType}"/></c:otherwise>
                </c:choose>
              </strong> · ${isVi ? 'Thời hạn:' : 'Turnaround:'} <strong>
                <c:choose>
                  <c:when test="${ticket.turnaround eq 'STANDARD'}">${isVi ? 'Tiêu chuẩn (24h)' : 'Standard (24h)'}</c:when>
                  <c:when test="${ticket.turnaround eq 'EXPRESS'}">${isVi ? 'Hỏa tốc (4h)' : 'Express (4h)'}</c:when>
                  <c:otherwise><c:out value="${ticket.turnaround}"/></c:otherwise>
                </c:choose>
              </strong>
            </p>
          </div>
          <span style="font-size: 12px; font-weight: 600; padding: 4px 12px; border-radius: 6px; ${ticket.status eq 'DELIVERED' ? 'background:#E7EFEA; color:#35644E;' : 'background:#FFF4E5; color:#8A5A00;'}">
            <c:choose>
              <c:when test="${ticket.status eq 'DELIVERED'}">${isVi ? 'Đã giao' : 'Delivered'}</c:when>
              <c:when test="${ticket.status eq 'PROCESSING'}">${isVi ? 'Đang xử lý' : 'In Processing'}</c:when>
              <c:otherwise><c:out value="${ticket.status}"/></c:otherwise>
            </c:choose>
          </span>
        </div>

        <div style="background: #FAFAF8; border: 1px solid #E7E1D8; border-radius: 8px; padding: 14px 18px; margin-bottom: 20px;">
          <p style="margin: 0 0 10px 0; font-size: 14px; font-weight: 600; color: #27291F;">${isVi ? "Số món đồ trong phiếu:" : "Garments in ticket:"}</p>
          <ul style="margin: 0; padding-left: 20px; font-size: 13px; color: #3B4034; line-height: 1.8;">
            <c:forEach var="item" items="${ticket.items}">
              <li style="margin-bottom: 6px;">
                <strong>
                  <c:choose>
                    <c:when test="${item.category eq 'SHIRT_TOP'}">${isVi ? 'Áo sơ mi / Áo phông / Polo' : 'Shirt / T-shirt / Polo'}</c:when>
                    <c:when test="${item.category eq 'TROUSERS_JEANS'}">${isVi ? 'Quần tây / Quần jeans dài' : 'Trousers / Full-length jeans'}</c:when>
                    <c:when test="${item.category eq 'TROUSERS_SKIRT'}">${isVi ? 'Quần dài / Chân váy dài' : 'Trousers / Long skirt'}</c:when>
                    <c:when test="${item.category eq 'SHORTS_SKIRT'}">${isVi ? 'Quần short / Chân váy ngắn' : 'Shorts / Short skirt'}</c:when>
                    <c:when test="${item.category eq 'SUIT_BLAZER'}">${isVi ? 'Bộ Suit / Áo Vest / Blazer' : 'Suit / Blazer / Jacket'}</c:when>
                    <c:when test="${item.category eq 'DRESS'}">${isVi ? 'Đầm dạ hội / Váy liền' : 'Evening dress / One-piece gown'}</c:when>
                    <c:when test="${item.category eq 'SILK_DELICATES'}">${isVi ? 'Đồ lụa / Tơ tằm / Đồ mỏng cao cấp' : 'Silk / Delicates / Premium lace'}</c:when>
                    <c:when test="${item.category eq 'OUTERWEAR'}">${isVi ? 'Áo khoác / Áo len / Măng tô' : 'Coat / Wool sweater / Overcoat'}</c:when>
                    <c:when test="${item.category eq 'SLEEPWEAR'}">${isVi ? 'Đồ ngủ / Bộ Pijama lụa' : 'Sleepwear / Silk pyjamas'}</c:when>
                    <c:when test="${item.category eq 'SWIMWEAR'}">${isVi ? 'Đồ bơi / Đồ tắm biển' : 'Swimwear / Beachwear'}</c:when>
                    <c:when test="${item.category eq 'UNDERWEAR_SOCKS'}">${isVi ? 'Đồ lót / Tất vớ' : 'Undergarments / Socks'}</c:when>
                    <c:when test="${item.category eq 'SPORTSWEAR'}">${isVi ? 'Trang phục thể thao / Đồ tập' : 'Sportswear / Gym attire'}</c:when>
                    <c:when test="${item.category eq 'SCARF_TIE'}">${isVi ? 'Khăn choàng cổ / Cà vạt / Nơ' : 'Scarf / Necktie / Bow tie'}</c:when>
                    <c:when test="${item.category eq 'TRADITIONAL_COSTUME'}">${isVi ? 'Áo dài truyền thống / Yukata' : 'Traditional Ao Dai / Kimono / Yukata'}</c:when>
                    <c:when test="${item.category eq 'BEDDING_LINEN'}">${isVi ? 'Ga trải giường / Khăn tắm cá nhân' : 'Bedding linen / Personal towel'}</c:when>
                    <c:when test="${item.category eq 'BABY_CHILD'}">${isVi ? 'Quần áo trẻ em / Em bé' : 'Infant & Children clothing'}</c:when>
                    <c:when test="${item.category eq 'OTHER'}">${isVi ? 'Trang phục &amp; Đồ vải khác' : 'Other garments &amp; textile'}</c:when>
                    <c:otherwise><c:out value="${item.category}"/></c:otherwise>
                  </c:choose>
                </strong> — <span style="font-weight: 600;"><c:out value="${item.quantity}"/>&nbsp;${isVi ? 'món' : 'items'}</span>
                <c:if test="${item.unitPrice != null}">
                  · <fmt:formatNumber value="${item.unitPrice}" pattern="#,##0"/> VNĐ&nbsp;${isVi ? '/ món' : 'each'} = <strong><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/> VNĐ</strong>
                </c:if>
              </li>
            </c:forEach>
          </ul>
        </div>

        <div style="background: #F8F6EF; border: 1px solid #DDD8CC; border-radius: 8px; padding: 14px 18px; margin-bottom: 20px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
            <span style="font-size: 14px; font-weight: 600; color: #27291F;">${isVi ? "Tóm tắt thanh toán:" : "Billing Summary:"}</span>
            <span style="font-size: 13px; font-weight: 600; color: #35644E; background: #E7EFEA; padding: 3px 10px; border-radius: 4px;">
              <c:choose>
                <c:when test="${isVi and ticket.billingStatus eq 'Billed'}">Đã cộng vào hóa đơn tổng</c:when>
                <c:when test="${isVi and ticket.billingStatus eq 'Waived'}">Miễn phí</c:when>
                <c:when test="${isVi}">Đã cộng vào hóa đơn tổng</c:when>
                <c:otherwise><c:out value="${not empty ticket.billingStatus ? ticket.billingStatus : 'Billed'}"/></c:otherwise>
              </c:choose>
            </span>
          </div>
          <div style="display: flex; justify-content: space-between; align-items: center; font-size: 15px; color: #27291F; font-weight: 600;">
            <span>${isVi ? "Tổng phí (Ghi vào Folio):" : "Total Charge (Posted to Folio):"}</span>
            <span style="color: #35644E; font-size: 18px;"><fmt:formatNumber value="${ticket.totalCharge != null ? ticket.totalCharge : 0}" pattern="#,##0"/> VNĐ</span>
          </div>
        </div>

        <div style="display: flex; gap: 12px; flex-wrap: wrap;">
          <c:if test="${ticket.status eq 'PROCESSING' and sessionScope.staffRole ne 'MAINTENANCE_STAFF'}">
            <%-- [ĐIỀU HƯỚNG] FORM xác nhận đã giao đồ giặt lại cho khách — POST /housekeeping/laundry/deliver
                 → Servlet xử lý   : RecordLaundryServlet.java doPost() dòng 156
                 → Sau khi gửi     : redirect (RecordLaundryServlet.java dòng 160) tới /housekeeping/laundry?delivered=<laundryId>
                 → Nghiệp vụ BR-06: Hoàn tất chu trình giặt là, cập nhật trạng thái phiếu sang DELIVERED
                 → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/laundry/deliver Status 302, Response Headers > Location = /housekeeping/laundry?delivered=...
            --%>
            <form method="post" action="${pageContext.request.contextPath}/housekeeping/laundry/deliver" style="margin: 0;">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
              <input type="hidden" name="laundryId" value="${ticket.laundryId}">
              <button type="submit" class="action-4182" style="border: none; cursor: pointer;">
                <p class="text-4183"><span class="text-rgb-248-246-239">${isVi ? "Xác nhận đã giao đồ" : "Mark as Delivered"}</span></p>
              </button>
            </form>
          </c:if>
          <a href="${pageContext.request.contextPath}/housekeeping/laundry" class="action-4196" style="text-decoration: none;">
            <p class="text-4197"><span class="text-rgb-39-41-31">${isVi ? "Quay lại danh sách phiếu" : "Back to tickets"}</span></p>
          </a>
          <a href="${pageContext.request.contextPath}/housekeeping/dashboard" class="action-4196" style="text-decoration: none;">
            <p class="text-4197"><span class="text-rgb-39-41-31">${not empty msg['hk.nav.dashboard'] ? msg['hk.nav.dashboard'] : (isVi ? 'Bảng điều khiển' : 'Dashboard')}</span></p>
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
