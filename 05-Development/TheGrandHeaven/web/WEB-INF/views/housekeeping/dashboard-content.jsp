<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<style>
  .task-row-4170 {
    width: 100% !important;
    display: grid !important;
    grid-template-columns: minmax(260px, 1fr) minmax(90px, 0.18fr) minmax(130px, 0.28fr) minmax(260px, 0.55fr) !important;
    align-items: center !important;
    gap: 16px !important;
    padding: 14px 0 !important;
    border-bottom: 1px solid #DDD8CC !important;
    box-sizing: border-box !important;
  }
  .task-row-4170.hk-hidden-row {
    display: none !important;
  }
  .task-row-4170 > .task-4171 {
    min-width: 0 !important;
    flex: unset !important;
  }
  .task-row-4170 > .priority-4174 {
    text-align: center !important;
    min-width: 70px !important;
  }
  .task-row-4170 > .status-4178 {
    text-align: center !important;
    min-width: 110px !important;
  }
  .task-row-actions {
    display: flex !important;
    flex-direction: row !important;
    justify-content: flex-end !important;
    align-items: center !important;
    gap: 8px !important;
    flex-wrap: nowrap !important;
    white-space: nowrap !important;
  }
  .task-row-actions form {
    margin: 0 !important;
    display: inline-flex !important;
  }
  .task-row-actions button,
  .task-row-actions a {
    display: inline-flex !important;
    align-items: center !important;
    justify-content: center !important;
    height: 36px !important;
    box-sizing: border-box !important;
    white-space: nowrap !important;
    margin: 0 !important;
  }
  /* Fill the available Admin workspace instead of retaining the narrow
     intrinsic-width layout from the staff-only dashboard. */
  .priority-task-queue-4159,
  .rows-4169 {
    width: 100% !important;
    align-items: stretch !important;
    box-sizing: border-box !important;
  }
  #hkFilterForm {
    width: 100% !important;
    box-sizing: border-box !important;
  }
  @media (max-width: 980px) {
    .task-row-4170 {
      grid-template-columns: minmax(220px, 1fr) 90px 130px !important;
    }
    .task-row-actions {
      grid-column: 1 / -1;
      justify-content: flex-start !important;
    }
  }
  @media (max-width: 620px) {
    .task-row-4170 {
      grid-template-columns: 1fr !important;
      gap: 10px !important;
    }
    .task-row-4170 > .priority-4174,
    .task-row-4170 > .status-4178 {
      text-align: left !important;
    }
    .task-row-actions {
      flex-wrap: wrap !important;
    }
  }
</style>

<div class="workspace-panels-4158" style="width: 100%; margin-top: 24px; display: flex; flex-direction: column; gap: 24px;">

  <!-- PANEL 1: Priority task queue (Figma 4159) -->
  <div class="priority-task-queue-4159" style="background: #FFFFFF; border: 1px solid #DDD8CC; border-radius: 10px; padding: 22px; width: 100%; box-sizing: border-box;">
    <div class="panel-header-4160" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
      <div class="title-block-4161">
        <p class="text-4162" style="font-family: var(--font-family-lora, serif); font-size: 20px; font-weight: 700; color: #27291F; margin: 0 0 4px 0;">
          ${not empty msg['hk.dash.queue.title'] ? msg['hk.dash.queue.title'] : (isVi ? 'Hàng đợi dọn phòng ưu tiên' : 'Priority task queue')}
        </p>
        <p class="text-4163" style="font-size: 13px; color: #74756D; margin: 0;">
          <c:out value="${dashboard.totalTaskCount}"/>&nbsp;${isVi ? 'tác vụ cần xử lý trong ca trực' : 'operational tasks'} · <c:out value="${dashboard.inProgressCount}"/>&nbsp;${isVi ? 'đang dọn' : 'in progress'} · <span data-today>18 Oct 2026</span> ${isVi ? 'hôm nay' : 'snapshot'}
        </p>
      </div>
      <div class="quick-actions-4164" style="display: flex; gap: 8px; align-items: center;">
        <button type="button" id="btnToggleCleanRooms" onclick="toggleCleanRooms()" style="background: #FAFAF8; border: 1px solid #DDD8CC; border-radius: 8px; padding: 7px 14px; font-size: 12px; font-weight: 700; color: #35644E; cursor: pointer; display: inline-flex; align-items: center; height: 36px; transition: all 0.2s ease;">
          <span id="toggleCleanText">${isVi ? 'Xem cả phòng sạch' : 'Show clean rooms'}</span>
        </button>
        <a href="${pageContext.request.contextPath}/housekeeping/dashboard/export" class="action-4165" style="text-decoration: none; padding: 7px 14px; background: #F5F2EA; border: 1px solid #DDD8CC; border-radius: 8px; display: inline-flex; align-items: center; cursor: pointer;">
          <p class="text-4166" style="margin: 0; font-size: 12px; font-weight: 700; color: #27291F;">${not empty msg['hk.dash.btn.export'] ? msg['hk.dash.btn.export'] : (isVi ? 'Xuất file' : 'Export')}</p>
        </a>
        <a href="${pageContext.request.contextPath}/housekeeping/tasks" class="action-4167" style="text-decoration: none; padding: 7px 14px; background: #3B4034; border-radius: 8px; display: inline-flex; align-items: center; cursor: pointer;">
          <p class="text-4168" style="margin: 0; font-size: 12px; font-weight: 700; color: #F8F6EF;">${not empty msg['hk.dash.btn.open_queue'] ? msg['hk.dash.btn.open_queue'] : (isVi ? 'Mở hàng đợi' : 'Open queue')}</p>
        </a>
      </div>
    </div>

    <!-- Filter Bar -->
    <form id="hkFilterForm" method="get" action="${pageContext.request.contextPath}/housekeeping/dashboard" onsubmit="event.preventDefault(); applyHkFilter();" style="display: flex; gap: 12px; flex-wrap: wrap; align-items: center; padding: 12px 16px; background: #FDFCF9; border: 1px solid #EFEAE0; border-radius: 8px; margin-bottom: 16px;">
      <div style="display: flex; align-items: center; gap: 6px;">
        <label for="zoneFilter" style="font-size: 12px; font-weight: 600; color: #74756D;">${not empty msg['hk.dash.filter.zone'] ? msg['hk.dash.filter.zone'] : (isVi ? 'Khu vực' : 'Zone')}:</label>
        <select id="zoneFilter" name="zone" onchange="applyHkFilter()" style="padding: 6px 10px; font-size: 12px; border: 1px solid #DDD8CC; border-radius: 6px; background: #fff; color: #27291F; cursor: pointer;">
          <option value="">${not empty msg['hk.dash.filter.all'] ? msg['hk.dash.filter.all'] : (isVi ? 'Tất cả' : 'All')}</option>
          <option value="Garden" <c:if test="${param.zone eq 'Garden' or param.zone eq 'Garden View'}">selected</c:if>>Garden Serenity</option>
          <option value="Pool" <c:if test="${param.zone eq 'Pool'}">selected</c:if>>Private Pool</option>
          <option value="Ocean" <c:if test="${param.zone eq 'Ocean' or param.zone eq 'Ocean View'}">selected</c:if>>Oceanfront</option>
          <option value="Heritage" <c:if test="${param.zone eq 'Heritage'}">selected</c:if>>Heritage Garden</option>
          <option value="Estate" <c:if test="${param.zone eq 'Estate'}">selected</c:if>>Grand Haven Estate</option>
          <option value="Royal" <c:if test="${param.zone eq 'Royal'}">selected</c:if>>Presidential Royal</option>
        </select>
      </div>
      <div style="display: flex; align-items: center; gap: 6px;">
        <label for="priorityFilter" style="font-size: 12px; font-weight: 600; color: #74756D;">${isVi ? 'Độ ưu tiên' : 'Priority'}:</label>
        <select id="priorityFilter" name="priority" onchange="applyHkFilter()" style="padding: 6px 10px; font-size: 12px; border: 1px solid #DDD8CC; border-radius: 6px; background: #fff; color: #27291F; cursor: pointer;">
          <option value="">${isVi ? 'Tất cả' : 'All'}</option>
          <option value="HIGH" <c:if test="${param.priority eq 'HIGH' or param.priority eq 'P1'}">selected</c:if>>${isVi ? 'P1 - Cao (Đón khách/VIP)' : 'P1 - High (Arrivals/VIP)'}</option>
          <option value="MEDIUM" <c:if test="${param.priority eq 'MEDIUM' or param.priority eq 'P2'}">selected</c:if>>${isVi ? 'P2 - Trung bình (Dọn định kỳ)' : 'P2 - Medium (Standard)'}</option>
          <option value="LOW" <c:if test="${param.priority eq 'LOW' or param.priority eq 'P3'}">selected</c:if>>${isVi ? 'P3 - Thấp (Đang ở/Spa)' : 'P3 - Low (Stayover/Spa)'}</option>
        </select>
      </div>


      <div style="display: flex; align-items: center; gap: 6px;">
        <label for="statusFilter" style="font-size: 12px; font-weight: 600; color: #74756D;">${isVi ? 'Trạng thái' : 'Status'}:</label>
        <select id="statusFilter" name="status" onchange="applyHkFilter()" style="padding: 6px 10px; font-size: 12px; border: 1px solid #DDD8CC; border-radius: 6px; background: #fff; color: #27291F; cursor: pointer;">
          <option value="">${isVi ? 'Tất cả' : 'All'}</option>
          <option value="Dirty" <c:if test="${param.status eq 'Dirty' or param.status eq 'Pending'}">selected</c:if>>${isVi ? 'Chưa dọn / Chờ dọn' : 'Pending / Dirty'}</option>
          <option value="In Progress" <c:if test="${param.status eq 'In Progress'}">selected</c:if>>${isVi ? 'Đang dọn' : 'In Progress'}</option>
          <option value="Clean" <c:if test="${param.status eq 'Clean'}">selected</c:if>>${isVi ? 'Sạch' : 'Clean'}</option>
        </select>
      </div>


      <button type="button" id="btnResetHkFilter" onclick="resetHkFilter()" style="display: none; padding: 6px 12px; font-size: 12px; font-weight: 600; background: #F5F2EA; color: #B42318; border: 1px solid #DDD8CC; border-radius: 6px; cursor: pointer;">
        ${isVi ? 'Bỏ lọc' : 'Clear'}
      </button>
    </form>

    <!-- Active Metric Filter Banner -->
    <div id="hk-metric-filter-banner" style="display: none; align-items: center; justify-content: space-between; padding: 10px 16px; background: #E7EFEA; border: 1px solid #35644E; border-radius: 8px; margin-bottom: 14px; font-size: 13px; color: #27291F;">
      <span style="font-weight: 500;">
        ${isVi ? 'Đang lọc theo thẻ:' : 'Filtered by metric:'} <strong id="hk-metric-filter-label" style="color: #35644E;"></strong> · <span id="hk-metric-filter-count"></span> ${isVi ? 'tác vụ' : 'tasks'}
      </span>
      <button type="button" onclick="clearMetricFilter()" style="background: none; border: none; color: #B42318; font-weight: 700; cursor: pointer; font-size: 12px; padding: 4px 8px;">
        ${isVi ? 'Bỏ lọc thẻ' : 'Reset filter'}
      </button>
    </div>

    <!-- Task Rows (Figma rows-4169) -->
    <div class="rows-4169" style="display: flex; flex-direction: column;">
      <c:set var="hasAnyTasks" value="false"/>
      <c:forEach var="lane" items="${dashboardLanes}">
        <c:if test="${not empty lane.items}">
          <c:set var="hasAnyTasks" value="true"/>
          <c:forEach var="item" items="${lane.items}">
            <c:set var="isCleanRoom" value="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN'}"/>
            <div class="task-row-4170 ${isCleanRoom ? 'hk-hidden-row' : ''}" 
                 data-task-type="${item.taskType}" 
                 data-arrival="${item.arrivalToday}" 
                 data-status="${item.cleaningStatus}" 
                 data-priority="${item.priority}"
                 data-zone="<c:out value='${item.zone}'/>"
                 data-category="<c:out value='${item.categoryName}'/>"
                 data-mine="${not empty item.assigneeName and not empty sessionScope.user and item.assigneeName eq sessionScope.user.fullName}"
                 data-clean="${isCleanRoom}"
                 style="justify-content: space-between; align-items: center; padding: 14px 0; border-bottom: 1px solid #DDD8CC; gap: 16px;">
              <div class="task-4171" style="flex: 1;">
                <p class="text-4172" style="font-size: 14px; font-weight: 700; color: #27291F; margin: 0 0 3px 0;">
                  Villa <c:out value="${item.villaNumber}"/>
                  <c:choose>
                    <c:when test="${item.taskType eq 'STAYOVER_SERVICE'}"> · <span style="font-weight: 500; color: #74756D;">${isVi ? 'Dọn phòng khách đang ở' : 'Stayover service'}</span></c:when>
                    <c:when test="${item.taskType eq 'DEPARTURE_CLEAN'}"> · <span style="font-weight: 500; color: #74756D;">${item.arrivalToday ? (isVi ? 'Dọn phòng đón khách' : 'Arrival clean') : (isVi ? 'Dọn phòng khách trả' : 'Departure clean')}</span></c:when>
                    <c:when test="${item.taskType eq 'POST_MAINTENANCE_CLEAN'}"> · <span style="font-weight: 500; color: #74756D;">${isVi ? 'Dọn sau bảo trì' : 'Post-maintenance clean'}</span></c:when>
                    <c:when test="${item.arrivalToday and (item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN')}"> · <span style="font-weight: 500; color: #35644E;">${isVi ? 'Sẵn sàng đón khách' : 'Ready for arrival'}</span></c:when>
                    <c:when test="${item.arrivalToday}"> · <span style="font-weight: 500; color: #B42318;">${isVi ? 'Dọn phòng đón khách' : 'Arrival clean'}</span></c:when>
                    <c:when test="${not empty item.taskType}"> · <span style="font-weight: 500; color: #74756D;"><c:out value="${item.taskType}"/></span></c:when>
                  </c:choose>
                </p>
                <p class="text-4173" style="font-size: 12px; color: #74756D; margin: 0;">
                  HK-<c:out value="${item.taskId > 0 ? item.taskId : item.villaId}"/> · 
                  <c:choose>
                    <c:when test="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN'}">
                      <span style="color: #35644E; font-weight: 600;">${isVi ? 'Sẵn sàng đón khách' : 'Ready for guests'}</span>
                    </c:when>
                    <c:otherwise>
                      <c:if test="${item.arrivalToday}"><span style="color: #35644E; font-weight: 600;">ETA 14:00</span> · </c:if>
                      ${not empty msg['hk.dash.item.due'] ? msg['hk.dash.item.due'] : (isVi ? 'Hạn xong' : 'Due')}&nbsp;<c:out value="${item.dueAt != null ? fn:substring(item.dueAt, 11, 16) : '14:00'}"/> · 
                      <c:choose>
                        <c:when test="${not empty item.assigneeName and not empty sessionScope.user and item.assigneeName eq sessionScope.user.fullName}">
                          <span style="font-weight: 600; color: #35644E;"><c:out value="${sessionScope.user.fullName}"/></span>
                        </c:when>
                        <c:when test="${not empty item.assigneeName}">
                          <c:out value="${item.assigneeName}"/>
                        </c:when>
                        <c:otherwise>
                          <span style="color: #B42318; font-style: italic;">${not empty msg['hk.dash.item.unassigned'] ? msg['hk.dash.item.unassigned'] : (isVi ? 'Chưa phân công' : 'Unassigned')}</span>
                        </c:otherwise>
                      </c:choose>
                    </c:otherwise>
                  </c:choose>
                </p>
              </div>

              <!-- Priority Badge -->
              <div class="priority-4174" style="text-align: center; min-width: 60px;">
                <p class="text-4175" style="font-size: 11px; color: #74756D; margin: 0 0 3px 0;">${not empty msg['hk.dash.priority'] ? msg['hk.dash.priority'] : (isVi ? 'Ưu tiên' : 'Priority')}</p>
                <c:choose>
                  <c:when test="${item.priority eq 'HIGH'}">
                    <div class="frame-4176" style="display: inline-block; padding: 4px 10px; border-radius: 999px; background: #FEE4E2;">
                      <p class="text-4177" style="margin: 0; font-size: 11px; font-weight: 700; color: #B42318;">P1</p>
                    </div>
                  </c:when>
                  <c:when test="${item.priority eq 'MEDIUM'}">
                    <div class="frame-4176" style="display: inline-block; padding: 4px 10px; border-radius: 999px; background: #FEF0C7;">
                      <p class="text-4177" style="margin: 0; font-size: 11px; font-weight: 700; color: #B54708;">P2</p>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <div class="frame-4176" style="display: inline-block; padding: 4px 10px; border-radius: 999px; background: #E5EDE7;">
                      <p class="text-4177" style="margin: 0; font-size: 11px; font-weight: 700; color: #35644E;">P3</p>
                    </div>
                  </c:otherwise>
                </c:choose>
              </div>

              <!-- Status Badge -->
              <div class="status-4178" style="text-align: center; min-width: 90px;">
                <p class="text-4179" style="font-size: 11px; color: #74756D; margin: 0 0 3px 0;">${not empty msg['hk.dash.status'] ? msg['hk.dash.status'] : (isVi ? 'Trạng thái' : 'Status')}</p>
                <div class="frame-4180" style="display: inline-block; padding: 4px 10px; border-radius: 999px; background: ${item.cleaningStatus eq 'Clean' ? '#E7EFEA' : ((item.cleaningStatus eq 'In Progress' or item.cleaningStatus eq 'IN_PROGRESS') ? '#FFF7E8' : '#FDE8E8')};">
                  <p class="text-4181" style="margin: 0; font-size: 11px; font-weight: 700; color: ${item.cleaningStatus eq 'Clean' ? '#35644E' : ((item.cleaningStatus eq 'In Progress' or item.cleaningStatus eq 'IN_PROGRESS') ? '#8A5A00' : '#B42318')};">
                    <c:choose>
                      <c:when test="${isVi and (item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN')}">Sạch</c:when>
                      <c:when test="${isVi and (item.cleaningStatus eq 'In Progress' or item.cleaningStatus eq 'IN_PROGRESS')}">Đang dọn</c:when>
                      <c:when test="${isVi and (item.cleaningStatus eq 'Pending' or item.cleaningStatus eq 'PENDING')}">Chờ dọn</c:when>
                      <c:when test="${isVi and (item.cleaningStatus eq 'Dirty' or item.cleaningStatus eq 'DIRTY')}">Chưa dọn</c:when>
                      <c:when test="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN'}">Clean</c:when>
                      <c:when test="${item.cleaningStatus eq 'In Progress' or item.cleaningStatus eq 'IN_PROGRESS'}">In progress</c:when>
                      <c:when test="${item.cleaningStatus eq 'Pending' or item.cleaningStatus eq 'PENDING'}">Pending</c:when>
                      <c:when test="${item.cleaningStatus eq 'Dirty' or item.cleaningStatus eq 'DIRTY'}">Dirty</c:when>
                      <c:otherwise><c:out value="${item.cleaningStatus}"/></c:otherwise>
                    </c:choose>
                  </p>
                </div>
                <c:if test="${item.skippedCleaningToday}">
                  <div style="margin-top: 5px; padding: 3px 8px; border-radius: 6px; background: #FFF4E5; border: 1px solid #FFE0B2; font-size: 10px; font-weight: 700; color: #B76E00; white-space: nowrap;">
                    ${isVi ? 'Hoãn dọn hôm nay' : 'Skip Cleaning Today'}
                  </div>
                </c:if>
              </div>

              <!-- Action Button -->
              <div class="task-row-actions" style="flex-shrink: 0; text-align: right; display: flex; gap: 8px; justify-content: flex-end; align-items: center;">
                <c:choose>
                  <c:when test="${item.skippedCleaningToday and not dashboard.readOnly}">
                    <%-- [ĐIỀU HƯỚNG] FORM yêu cầu dọn lại (Khách đổi ý) — POST /housekeeping/tasks/unskip
                         → Servlet xử lý   : HousekeepingDashboardServlet.java doPost() dòng 135
                         → Sau khi gửi     : redirect (HousekeepingDashboardServlet.java dòng 141) tới /housekeeping/dashboard?unskipped=<villaId>
                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/unskip Status 302, Response Headers > Location = /housekeeping/dashboard?unskipped=...
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/housekeeping/tasks/unskip" style="margin: 0;">
                      <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                      <input type="hidden" name="villaId" value="<c:out value='${item.villaId}'/>">
                      <button type="submit" style="border: 1px solid #35644E; background: #F4F8F5; color: #35644E; cursor: pointer; padding: 0 12px; border-radius: 8px; font-size: 11px; font-weight: 700; white-space: nowrap;" title="${isVi ? 'Khách đổi ý yêu cầu dọn lại' : 'Guest changed mind, request clean'}">
                        ${isVi ? 'Khách muốn dọn' : 'Request Clean'}
                      </button>
                    </form>
                  </c:when>
                  <c:when test="${item.claimable and not dashboard.readOnly}">
                    <%-- [ĐIỀU HƯỚNG] FORM nhận dọn phòng (Claim task) — POST /housekeeping/tasks/start
                         → Servlet xử lý   : HousekeepingDashboardServlet.java doPost() dòng 145
                         → Sau khi gửi     : redirect (HousekeepingDashboardServlet.java dòng 151) tới /housekeeping/tasks/detail?taskId=<taskId> (chuyển sang màn hình Checklist dọn dẹp)
                         → Khóa dữ liệu    : Service áp dụng Khóa bi quan (Pessimistic Lock: WITH UPDLOCK, ROWLOCK) chống nhận trùng phòng giữa 2 nhân viên
                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/start Status 302, Response Headers > Location = /housekeeping/tasks/detail?taskId=...
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/housekeeping/tasks/start" style="margin: 0;">
                      <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                      <input type="hidden" name="villaId" value="<c:out value='${item.villaId}'/>">
                      <button type="submit" class="action-4182" style="border: none; cursor: pointer; padding: 0 16px; background: #716C50; border-radius: 8px; display: inline-flex; align-items: center; justify-content: center;">
                        <span style="margin: 0; font-size: 12px; font-weight: 700; color: #F8F6EF; white-space: nowrap;">${not empty msg['hk.dash.btn.claim'] ? msg['hk.dash.btn.claim'] : (isVi ? 'Nhận việc' : 'Assign')}</span>
                      </button>
                    </form>
                    <%-- [ĐIỀU HƯỚNG] FORM hoãn dọn phòng hôm nay (Khách yêu cầu DND) — POST /housekeeping/tasks/skip
                         → Servlet xử lý   : HousekeepingDashboardServlet.java doPost() dòng 124
                         → Sau khi gửi     : redirect (HousekeepingDashboardServlet.java dòng 131) tới /housekeeping/dashboard?skipped=<villaId>
                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /housekeeping/tasks/skip Status 302, Response Headers > Location = /housekeeping/dashboard?skipped=...
                    --%>
                    <form method="post" action="${pageContext.request.contextPath}/housekeeping/tasks/skip" style="margin: 0;">
                      <input type="hidden" name="_csrf" value="${fn:escapeXml(_csrf)}">
                      <input type="hidden" name="villaId" value="<c:out value='${item.villaId}'/>">
                      <button type="submit" style="border: 1px solid #DDD8CC; background: #FFFFFF; color: #74756D; cursor: pointer; padding: 0 12px; border-radius: 8px; font-size: 11px; font-weight: 700; white-space: nowrap;" title="${isVi ? 'Khách không muốn dọn phòng trong ngày hôm nay' : 'Guest chooses not to clean today'}">
                        ${isVi ? 'Hoãn dọn hôm nay' : 'Skip Cleaning Today'}
                      </button>
                    </form>
                  </c:when>
                  <c:when test="${item.taskId > 0}">
                    <%-- [ĐIỀU HƯỚNG] LINK "Mở tác vụ" (Xem checklist phòng đang dọn) — GET /housekeeping/tasks?taskId=<id>
                         → Đích            : GET /housekeeping/tasks?taskId=${item.taskId}
                         → Servlet xử lý   : CompleteCleaningTaskServlet.java doGet() dòng 66
                         → Trang hiển thị  : cleaning-task-detail.jsp (forward dòng 121)
                         → Chứng minh      : Bấm nút → URL đổi thành /housekeeping/tasks?taskId=... ; F12 > Network thấy GET Status 200
                    --%>
                    <a href="${pageContext.request.contextPath}/housekeeping/tasks?taskId=${item.taskId}" class="action-4182" style="text-decoration: none; display: inline-flex; align-items: center; justify-content: center; padding: 0 14px; background: #3B4034; border-radius: 8px; text-align: center;">
                      <span style="margin: 0; font-size: 12px; font-weight: 700; color: #F8F6EF; white-space: nowrap;">${not empty msg['hk.dash.btn.open_task'] ? msg['hk.dash.btn.open_task'] : (isVi ? 'Mở tác vụ' : 'Open task')}</span>
                    </a>
                  </c:when>
                  <c:when test="${item.cleaningStatus eq 'Clean' or item.cleaningStatus eq 'CLEAN' or item.cleaningStatus eq 'Completed'}">
                    <span style="font-size: 11px; font-weight: 700; color: #35644E; padding: 6px 14px; background: #E7EFEA; border-radius: 8px; border: 1px solid #D0E1D4; display: inline-flex; align-items: center; white-space: nowrap;">
                      ${isVi ? 'Phòng sạch' : 'Clean'}
                    </span>
                  </c:when>
                  <c:otherwise>
                    <%-- [ĐIỀU HƯỚNG] LINK "Xem xét" bảo trì — GET /housekeeping/maintenance
                         → Đích            : GET /housekeeping/maintenance
                         → Servlet xử lý   : ReportMaintenanceServlet.java doGet() dòng 55
                         → Trang hiển thị  : maintenance-list.jsp (forward dòng 173)
                         → Chứng minh      : Bấm nút → URL đổi thành /housekeeping/maintenance ; F12 > Network thấy GET Status 200
                    --%>
                    <a href="${pageContext.request.contextPath}/housekeeping/maintenance" class="action-4165" style="text-decoration: none; display: inline-flex; align-items: center; justify-content: center; padding: 0 14px; background: #F5F2EA; border: 1px solid #DDD8CC; border-radius: 8px;">
                      <span style="margin: 0; font-size: 11px; font-weight: 700; color: #393527; white-space: nowrap;">${not empty msg['hk.dash.btn.review'] ? msg['hk.dash.btn.review'] : (isVi ? 'Xem xét' : 'Review')}</span>
                    </a>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>
          </c:forEach>
        </c:if>
      </c:forEach>

      <c:if test="${not hasAnyTasks}">
        <div style="padding: 36px 16px; text-align: center; color: #74756D;">
          <p style="margin: 0; font-size: 13.5px;">${not empty msg['hk.dash.empty_queue'] ? msg['hk.dash.empty_queue'] : (isVi ? 'Hiện không có tác vụ dọn phòng nào trong hàng đợi.' : 'No cleaning tasks currently in queue.')}</p>
        </div>
      </c:if>
      <div id="hk-filter-empty-alert" style="display: none; padding: 28px 16px; text-align: center; color: #74756D;">
        <p style="margin: 0; font-size: 13.5px;">${isVi ? 'Không có tác vụ nào khớp với bộ lọc đã chọn.' : 'No tasks match the selected filter.'}</p>
        <button type="button" onclick="resetHkFilter()" style="margin-top: 8px; border: 1px solid #DDD8CC; background: #fff; padding: 5px 12px; border-radius: 6px; font-size: 12px; color: #35644E; font-weight: 600; cursor: pointer;">
          ${isVi ? 'Bỏ lọc để xem tất cả' : 'Reset filters'}
        </button>
      </div>
      <div id="hk-metric-empty-msg" style="display: none; padding: 36px 16px; text-align: center; color: #74756D;">
        <p style="margin: 0; font-size: 13.5px;">${isVi ? 'Không có tác vụ nào thuộc nhóm này trong hàng đợi.' : 'No tasks in the queue matching this metric.'}</p>
      </div>
    </div>
  </div>

</div>

<script>
function applyHkFilter() {
  var zoneSelect = document.getElementById('zoneFilter');
  var prioritySelect = document.getElementById('priorityFilter');
  var statusSelect = document.getElementById('statusFilter');
  if (!zoneSelect || !statusSelect) return;

  var zone = (zoneSelect.value || '').toLowerCase().trim();
  var priority = prioritySelect ? (prioritySelect.value || '').toUpperCase().trim() : '';
  var status = (statusSelect.value || '').toLowerCase().trim();

  var rows = document.querySelectorAll('.task-row-4170');
  var visibleCount = 0;
  var isFiltered = (zone !== '' || priority !== '' || status !== '');
  var showClean = (window.isCleanRoomsShown && window.isCleanRoomsShown());

  rows.forEach(function(row) {
    var rZone = (row.getAttribute('data-zone') || '').toLowerCase();
    var rCat = (row.getAttribute('data-category') || '').toLowerCase();
    var rStatus = (row.getAttribute('data-status') || '').toLowerCase();
    var rPriority = (row.getAttribute('data-priority') || '').toUpperCase().trim();
    var isClean = row.getAttribute('data-clean') === 'true';

    var matchZone = !zone || rZone.indexOf(zone) !== -1 || rCat.indexOf(zone) !== -1;
    var matchPriority = !priority || rPriority === priority || (priority === 'P1' && rPriority === 'HIGH') || (priority === 'P2' && rPriority === 'MEDIUM') || (priority === 'P3' && (rPriority === 'LOW' || !rPriority));
    var matchStatus = false;
    if (!status) {
      matchStatus = !isClean || showClean;
    } else if (status === 'dirty' || status === 'pending') {
      matchStatus = (rStatus === 'dirty' || rStatus === 'pending');
    } else if (status === 'in progress' || status === 'in_progress') {
      matchStatus = (rStatus === 'in progress' || rStatus === 'in_progress');
    } else if (status === 'clean') {
      matchStatus = (rStatus === 'clean');
    } else {
      matchStatus = (rStatus === status);
    }

    if (matchZone && matchPriority && matchStatus) {
      row.classList.remove('hk-hidden-row');
      row.style.setProperty('display', 'grid', 'important');
      visibleCount++;
    } else {
      row.classList.add('hk-hidden-row');
      row.style.setProperty('display', 'none', 'important');
    }
  });

  var resetBtn = document.getElementById('btnResetHkFilter');
  if (resetBtn) {
    resetBtn.style.display = isFiltered ? 'inline-block' : 'none';
  }

  var emptyMsg = document.getElementById('hk-filter-empty-alert');
  if (emptyMsg) {
    emptyMsg.style.display = (visibleCount === 0 && rows.length > 0) ? 'block' : 'none';
  }
}

function resetHkFilter() {
  var zoneSelect = document.getElementById('zoneFilter');
  var prioritySelect = document.getElementById('priorityFilter');
  var statusSelect = document.getElementById('statusFilter');
  if (zoneSelect) zoneSelect.value = '';
  if (prioritySelect) prioritySelect.value = '';
  if (statusSelect) statusSelect.value = '';
  applyHkFilter();
}
</script>
