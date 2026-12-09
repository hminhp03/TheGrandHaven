<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="${isVi ? 'vi' : 'en'}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Report Maintenance Issues - The Grand Haven">
  <title>${isVi ? 'Báo cáo sự cố bảo trì' : 'Report Maintenance Issues'} - The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/housekeeping.css">
  <style>
    .navigation-links-3278 a { text-decoration: none; display: block; }
    .maint-input {
      width: 100%;
      padding: 8px 12px;
      border: 1px solid #DDD8CC;
      border-radius: 6px;
      font-size: 13px;
      color: #27291F;
      background: #FAFAF8;
      box-sizing: border-box;
      font-family: inherit;
    }
    .severity-options {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
    .severity-btn-label {
      padding: 6px 14px;
      border: 1px solid #DDD8CC;
      border-radius: 6px;
      font-size: 13px;
      font-weight: 500;
      cursor: pointer;
      background: #FAFAF8;
      color: #3B4034;
      display: inline-flex;
      align-items: center;
      gap: 6px;
    }
    .severity-btn-label input[type="radio"] {
      margin: 0;
      accent-color: #3B4034;
    }
  </style>
<%@ include file="/views/fragments/staff-first-paint.jspf" %>
</head>
<body class="${param.embed eq 'admin' ? 'hk-admin-frame' : ''}">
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
      <div class="status-badge-3276">
        <p class="text-3277"><span class="text-rgb-53-100-78">${isVi ? 'Đang trong ca · 07:00–15:00' : 'On shift · 07:00–15:00'}</span></p>
      </div>
    </div>
    <div class="navigation-links-3278">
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
      <a href="${pageContext.request.contextPath}/housekeeping/maintenance">
        <div class="navigation-item-3287 hk-nav-active">
          <p class="text-3288"><span class="text-rgb-248-246-239">${not empty msg['hk.nav.maintenance'] ? msg['hk.nav.maintenance'] : (isVi ? 'Báo cáo bảo trì' : 'Maintenance reports')}</span></p>
        </div>
      </a>
    </div>
    <div class="shift-context-3289">
      <p class="text-3290"><span class="text-white">${not empty msg['hk.property'] ? msg['hk.property'] : (isVi ? 'Cơ sở' : 'Property')}</span></p>
      <p class="text-3291"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
      <p class="text-3292"><span class="text-white"><span data-today>Sunday, 18 October 2026</span> · ${not empty msg['hk.island_time'] ? msg['hk.island_time'] : (isVi ? 'Giờ trên đảo' : 'Island time')}</span></p>
    </div>
    <div class="staff-profile-3293">
      <p class="text-3294"><span class="text-rgb-248-246-239"><c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Sofia Mendes'}"/></span></p>
      <p class="text-3295"><a href="${pageContext.request.contextPath}/auth/logout" style="color: rgba(255,255,255,0.7); text-decoration: none;"><span class="text-white">${isVi ? 'Hồ sơ & Phân quyền ▾' : 'Profile & access ▾'}</span></a></p>
    </div>
  </div>

  <!-- Page Area -->
  <div class="page-3296">
    <div class="top-bar-3297">
      <p class="text-3298"><span class="text-rgb-116-117-109">${not empty msg['hk.breadcrumb'] ? msg['hk.breadcrumb'] : (isVi ? 'Grand Haven / Buồng phòng' : 'Grand Haven / Housekeeping')}</span></p>
      <div class="header-controls-3299">
        <span class="topbar-date hk-topbar-date" data-today-short></span>
        <%@ include file="/views/housekeeping/fragments/lang-dropdown.jspf" %>
        <a href="${pageContext.request.contextPath}/auth/logout" class="hk-logout-btn" title="${isVi ? 'Đăng xuất khỏi hệ thống' : 'Logout of system'}">${isVi ? 'Đăng xuất' : 'Logout'}</a>
      </div>
    </div>
    <div class="content-3304">
      <div class="page-heading-3305">
        <div class="heading-copy-3306">
          <p class="text-3307"><span class="text-rgb-39-41-31">${isVi ? "Vận hành buồng phòng" : "Housekeeping operations"}</span></p>
          <p class="text-3308"><span class="text-rgb-39-41-31">${isVi ? "Báo cáo sự cố bảo trì mới" : "New Maintenance Report"}</span></p>
          <p class="text-3309"><span class="text-rgb-39-41-31">
            ${isVi ? "Báo cáo sự cố hư hỏng villa, xem trước mức khóa villa đề xuất và gửi đi để quản lý tiếp nhận xử lý." : "Report facility damage, preview proposed villa locks, and submit for manager review without releasing active maintenance blocks."}
          </span></p>
        </div>
        <div class="action-3310">
          <%-- [ĐIỀU HƯỚNG] LINK xem hàng đợi bảo trì đang mở — GET /housekeeping/maintenance
               → Servlet xử lý   : ReportMaintenanceServlet.java doGet() dòng 55
               → Sau khi bấm     : forward (ReportMaintenanceServlet.java dòng 173) tới /views/housekeeping/maintenance-list.jsp
               → Chứng minh      : F12 > Network, bấm nút: thấy GET /housekeeping/maintenance Status 200
          --%>
          <a href="${pageContext.request.contextPath}/housekeeping/maintenance" style="text-decoration:none;">
            <p class="text-3311"><span class="text-rgb-248-246-239">${isVi ? "Xem hàng đợi đang mở" : "View open queue"}</span></p>
          </a>
        </div>
      </div>

      <!-- Metrics -->
      <div class="metrics-3312">
        <div class="metric-card-3313">
          <p class="text-3314"><span class="text-rgb-76-74-56">${isVi ? "Báo cáo đang mở" : "Active reports"}</span></p>
          <p class="text-3315"><span class="text-rgb-53-100-78">${isVi ? "Hàng đợi bảo trì cần xử lý" : "Open maintenance queue"}</span></p>
        </div>
        <div class="metric-card-3316">
          <p class="text-3317"><span class="text-rgb-76-74-56">${isVi ? "Khẩn cấp" : "Critical"}</span></p>
          <p class="text-3318"><span class="text-rgb-53-100-78">${isVi ? "Cần xử lý ngay lập tức" : "Requires immediate action"}</span></p>
        </div>
        <div class="metric-card-3319">
          <p class="text-3319"><span class="text-rgb-76-74-56">${isVi ? "Khóa bảo trì (OOO)" : "OOO Lock"}</span></p>
          <p class="text-3320"><span class="text-rgb-53-100-78">${isVi ? "Tạm ngưng phục vụ & gỡ khỏi kho" : "Removed from inventory"}</span></p>
        </div>
        <div class="metric-card-3322">
          <p class="text-3323"><span class="text-rgb-76-74-56">${isVi ? "Khóa Out of Service (OOS)" : "OOS Lock"}</span></p>
          <p class="text-3324"><span class="text-rgb-53-100-78">${isVi ? "Chặn nhận phòng trong ngày" : "Same-day check-in blocked"}</span></p>
        </div>
      </div>

      <div class="workspace-panels-3325">
        <!-- Report Form Panel -->
        <div class="report-form-panel-3326">
          <div class="panel-header-3327">
            <div class="title-block-3328">
              <p class="text-3329"><span class="text-rgb-39-41-31">${isVi ? "Tạo phiếu báo cáo sự cố mới" : "New maintenance report"}</span></p>
              <p class="text-3330"><span class="text-rgb-116-117-109">${isVi ? "Xem trước tác động khóa villa trước khi gửi báo cáo sự cố" : "Preview proposed villa lock before submitting issue report"}</span></p>
            </div>
          </div>

          <%-- [ĐIỀU HƯỚNG] FORM tạo báo cáo sự cố bảo trì mới — POST /housekeeping/maintenance
               → Servlet xử lý   : ReportMaintenanceServlet.java doPost() dòng 242
               → Sau khi gửi     : redirect (ReportMaintenanceServlet.java dòng 271) tới /housekeeping/maintenance?created=<reportId>&reportId=<reportId>&lockOutcome=...
               → Nghiệp vụ BR-09: Phân tích mức độ sự cố (MINOR/MAJOR/CRITICAL), áp dụng quy tắc khóa phòng OOS/OOO tương ứng (HousekeepingServiceImpl.java)
               → Bảo mật         : Kiểm tra CSRF Token bắt buộc, chống Path Traversal trên đường dẫn ảnh bằng chứng
               → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/maintenance Status 302, Response Headers > Location = /housekeeping/maintenance?created=...
          --%>
          <form method="post" action="${pageContext.request.contextPath}/housekeeping/maintenance" id="maintenanceReportForm" class="form-3333">
            <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">

            <!-- Villa Location Field -->
            <div class="field-3334">
              <p class="text-3335"><span class="text-rgb-116-117-109">${isVi ? "Căn biệt thự / Vị trí" : "Villa / location"}</span></p>
              <c:choose>
                <c:when test="${not empty form}">
                  <input type="hidden" name="villaId" value="${form.villaId}">
                  <div class="frame-3336">
                    <p class="text-3337"><span class="text-rgb-39-41-31">
                      Villa <c:out value="${form.villaNumber}"/> · <c:out value="${form.categoryName}"/> · <c:choose><c:when test="${isVi and form.frontDeskStatus eq 'Vacant'}">Trống</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Occupied'}">Có khách</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Departure'}">Khách trả</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Expected Arrival'}">Khách sắp đến</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Out of Order'}">Khóa OOO</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Out of Service'}">Khóa OOS</c:when><c:otherwise><c:out value="${form.frontDeskStatus}"/></c:otherwise></c:choose>
                    </span></p>
                  </div>
                </c:when>
                <c:otherwise>
                  <select name="villaId" class="maint-input" required>
                    <option value="">${isVi ? "Chọn căn biệt thự…" : "Select villa location…"}</option>
                    <c:forEach var="v" items="${villas}">
                      <option value="${v.villaId}">Villa <c:out value="${v.villaNumber}"/> · <c:out value="${v.categoryName}"/></option>
                    </c:forEach>
                  </select>
                </c:otherwise>
              </c:choose>
            </div>

            <!-- Issue Type Field -->
            <div class="field-3338">
              <p class="text-3339"><span class="text-rgb-116-117-109">${isVi ? "Hạng mục / Thiết bị hư hỏng" : "Issue type / equipment"}</span></p>
              <input type="text" name="equipmentName" placeholder="${isVi ? 'VD: Điều hòa / HVAC, Chốt cửa ban công, Bình nóng lạnh…' : 'e.g. HVAC / Air conditioning, Terrace latch, Water heater…'}" class="maint-input" maxlength="150" minlength="2" required>
            </div>

            <!-- Description Field -->
            <div class="field-3342">
              <p class="text-3343"><span class="text-rgb-116-117-109">${isVi ? "Mô tả chi tiết sự cố" : "Description"}</span></p>
              <textarea name="description" placeholder="${isVi ? 'Mô tả chi tiết hiện trạng hư hỏng, ảnh hưởng tới khách và vị trí thiết bị…' : 'Describe the issue in detail, guest impact, and observed condition…'}" rows="4" maxlength="2000" minlength="10" class="maint-input" required></textarea>
            </div>

            <!-- Severity Field -->
            <div class="field-3346">
              <p class="text-3347"><span class="text-rgb-116-117-109">${isVi ? "Mức độ nghiêm trọng" : "Severity"}</span></p>
              <div class="severity-options">
                <label class="severity-btn-label">
                  <input type="radio" name="severity" value="MINOR" checked onchange="updateLockImpact('MINOR')">
                  ${isVi ? "Nhẹ / Thấp (OOS - Không khóa villa)" : "Low / Minor (OOS)"}
                </label>
                <label class="severity-btn-label">
                  <input type="radio" name="severity" value="MAJOR" onchange="updateLockImpact('MAJOR')">
                  ${isVi ? "Vừa / Đáng kể (OOO - Khóa bảo trì)" : "Medium / Major (OOO)"}
                </label>
                <label class="severity-btn-label">
                  <input type="radio" name="severity" value="CRITICAL" onchange="updateLockImpact('CRITICAL')">
                  ${isVi ? "Nghiêm trọng / Khẩn cấp (OOO - Khóa bảo trì)" : "High / Critical (OOO)"}
                </label>
              </div>
            </div>

            <!-- Evidence Field -->
            <div class="field-3357">
              <p class="text-3358"><span class="text-rgb-116-117-109">${isVi ? 'Ảnh chụp / Bằng chứng (Tùy chọn)' : 'Optional photo / evidence'}</span></p>
              <div class="frame-3359">
                <p class="text-3360"><span class="text-rgb-39-41-31">${isVi ? 'Đính kèm bằng chứng' : 'Evidence attachment'}</span></p>
                <p class="text-3361"><span class="text-rgb-116-117-109">${isVi ? "Thêm ghi chú hoặc ảnh chụp hỗ trợ đội ngũ kỹ thuật kiểm tra hiện trường." : "Add notes or photos to support maintenance team inspection."}</span></p>
              </div>
            </div>

            <!-- Action Buttons -->
            <div class="actions-3374">
              <button type="submit" class="frame-3375" style="border:none; cursor:pointer; width:100%; justify-content:center; background:#3B4034; border-radius:8px; padding:12px 16px;">
                <p class="text-3376"><span class="text-rgb-248-246-239">${isVi ? 'Kiểm tra &amp; Gửi báo cáo' : 'Review &amp; submit report'}</span></p>
              </button>
            </div>
          </form>
        </div>

        <!-- Issue Context Panel -->
        <div class="node-3378">
          <div class="panel-header-3379">
            <div class="title-block-3380">
              <p class="text-3381"><span class="text-rgb-39-41-31">${isVi ? "Bối cảnh sự cố được chọn" : "Selected issue context"}</span></p>
              <p class="text-3382"><span class="text-rgb-116-117-109">${isVi ? "Quy tắc khóa vận hành và phân bổ phòng" : "Operational lock and room assignment rules"}</span></p>
            </div>
            <div class="status-badge-3383">
              <p class="text-3384"><span class="text-rgb-138-90-0">${isVi ? "Đang xem xét" : "In review"}</span></p>
            </div>
          </div>
          <div class="summary-3385">
            <div class="frame-3386">
              <p class="text-3387"><span class="text-rgb-116-117-109">${isVi ? "Lễ tân" : "Front desk"}</span></p>
              <p class="text-3388"><span class="text-rgb-39-41-31"><c:choose><c:when test="${isVi and form.frontDeskStatus eq 'Vacant'}">Trống</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Occupied'}">Có khách</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Departure'}">Khách trả</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Expected Arrival'}">Khách sắp đến</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Out of Order'}">Khóa OOO</c:when><c:when test="${isVi and form.frontDeskStatus eq 'Out of Service'}">Khóa OOS</c:when><c:otherwise><c:out value="${not empty form ? form.frontDeskStatus : (isVi ? 'Hoạt động' : 'Active')}"/></c:otherwise></c:choose></span></p>
            </div>
            <div class="frame-3389">
              <p class="text-3390"><span class="text-rgb-116-117-109">${isVi ? "Buồng phòng" : "Housekeeping"}</span></p>
              <p class="text-3391"><span class="text-rgb-39-41-31">${isVi ? 'Được bảo vệ' : 'Protected'}</span></p>
            </div>
            <div class="frame-3392">
              <p class="text-3393"><span class="text-rgb-116-117-109">${isVi ? "Điều kiện đón khách" : "Eligible"}</span></p>
              <p class="text-3394"><span class="text-rgb-39-41-31">${isVi ? 'Cần duyệt' : 'Requires review'}</span></p>
            </div>
          </div>
          <div class="current-state-3395">
            <p class="text-3396"><span class="text-rgb-116-117-109">${isVi ? "Quy định vận hành" : "Operational rule"}</span></p>
            <div class="frame-3397">
              <div class="frame-3398"><p class="text-3399"><span class="text-rgb-138-90-0">OOS</span></p></div>
              <div class="frame-4000"><p class="text-3401"><span class="text-rgb-53-100-78">${isVi ? 'Được bảo vệ' : 'Protected'}</span></p></div>
            </div>
            <p class="text-3404"><span class="text-rgb-39-41-31">
              ${isVi ? "Nếu villa hiện đang có khách lưu trú, trạng thái Lễ tân vẫn được giữ nguyên không gián đoạn và việc khóa villa sẽ hoãn lại. Sau khi sửa xong sẽ tự động tạo tác vụ Dọn sau bảo trì." : "If guests are currently in villa, front desk status is kept uninterrupted and lock is deferred. Resolved issues generate a Post-Maintenance Clean task."}
            </span></p>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>

<script>
function updateLockImpact(severity) {
  var el = document.getElementById('lock-impact-text');
  if (!el) return;
  if (severity === 'MINOR') {
    el.innerHTML = '<span class="text-rgb-39-41-31">' + (${isVi ? "'Mức độ Nhẹ áp dụng khóa OOS (Out of Service). Villa vẫn thuộc kho phòng nhưng bị chặn nhận khách trong ngày cho đến khi xử lý.'" : "'Minor severity applies OOS (Out of Service) lock. Villa remains in inventory, but same-day assignment is blocked until resolved.'"}) + '</span>';
  } else if (severity === 'MAJOR') {
    el.innerHTML = '<span class="text-rgb-39-41-31">' + (${isVi ? "'Mức độ Vừa áp dụng khóa OOO (Out of Order). Villa tạm thời bị gỡ khỏi kho phòng trống cho đến khi hoàn tất sửa chữa.'" : "'Major severity applies OOO (Out of Order) lock. Villa is removed from available inventory until repaired.'"}) + '</span>';
  } else if (severity === 'CRITICAL') {
    el.innerHTML = '<span class="text-rgb-180-35-24">' + (${isVi ? "'Mức độ Khẩn cấp áp dụng khóa OOO ngay lập tức và chuyển tiếp mức ưu tiên cao nhất tới Trưởng bộ phận Kỹ thuật.'" : "'Critical severity applies immediate OOO lock and escalates priority to engineering lead.'"}) + '</span>';
  }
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
