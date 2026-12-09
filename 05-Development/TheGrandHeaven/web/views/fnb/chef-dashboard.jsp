<%--
  chef-dashboard.jsp — Figma 37 "Meal Operations Dashboard"
  Module 4 · UC17 (include UC20), UC18 · Actor: Chef · Nguyễn Đức Cảnh
  Dữ liệu: "dashboard" (PrepDashboardResponse), "canCook" (Chef), "canDeliver" (F&B Staff), "seesHealth",
  "fnbFlash", "fnbError", "blockingError". Bước không thuộc vai trò đang đăng nhập thì nút hiện mờ (spec M4 §0.7).
  BR-03 / ADR-M4-008: chỉ số villa + mã đơn, không tên khách, không bệnh lý thể chất.
  Bố cục: chọn ngày → số suất từng bữa → tiến độ trong ngày → bảng 3 cột (chờ làm / đang làm / chờ mang đi)
  → bảng nhu cầu theo bữa. Câu chữ EN/VI lấy từ fnb_*.properties (khoá chef.*).
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: xuất HTML, UTF-8 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp JSTL core (c:) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions (fn:) --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt (fmt:message) --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4 (gh:) --%>
<%-- Ngôn ngữ EN / VIE: FnbGuard đặt fnbLang theo ?lang= hoặc cookie gh_lang (nút EN/VIE trên thanh trên cùng) --%>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}"><%-- Thẻ html, lang theo fnbLang --%>
<head><%-- Phần đầu --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf --%>
  <link rel="stylesheet" href="${ctx}/css/fnb-filter.css?v=${fnbAssetVersion}-f1"><%-- Nạp CSS thanh tìm & lọc phiếu --%>
  <title><fmt:message key="chef.dash.title"/><%-- VI: Bảng điều phối bếp --%> · The Grand Haven</title>
</head><%-- Hết phần đầu --%>
<body class="fnb-page ${param.embed eq 'admin' ? 'fnb-admin-frame' : ''}">
<%-- Thân trang bếp; mở trong khung Admin (?embed=admin) thì thêm class fnb-admin-frame --%>
<div class="fnb-staff"><%-- Khung màn nhân viên --%>
  <c:set var="fnbNav" value="dashboard"/><%-- Đánh dấu mục menu đang chọn = dashboard --%>
  <c:if test="${param.embed ne 'admin'}"><%@ include file="_staff-sidebar.jspf" %></c:if><%-- Không mở trong Admin thì chèn menu trái --%>

  <div class="fnb-work"><%-- Vùng làm việc bên phải --%>
    <c:if test="${not empty dashboard}"><c:set var="fnbTopDate" value="${gh:longDate(dashboard.date, L)}"/></c:if><%-- Có dữ liệu thì đặt ngày dài cho thanh trên --%>
    <c:if test="${param.embed ne 'admin'}"><%@ include file="_staff-topbar.jspf" %></c:if><%-- Không mở trong Admin thì chèn thanh trên --%>

    <div class="fnb-content"><%-- Vùng nội dung --%>
      <%-- Keep the Admin embed flag while navigating dates.  Without it a date
           change reloads the standalone kitchen workspace inside the Admin iframe. --%>
      <c:url var="fnbRefreshHref" value="/fnb/chef/dashboard"><%-- Tạo địa chỉ nút Làm mới: /fnb/chef/dashboard --%>
        <c:if test="${not empty dashboard}"><c:param name="date" value="${dashboard.isoDate}"/></c:if><%-- …kèm ngày đang xem --%>
        <c:if test="${param.embed eq 'admin'}"><c:param name="embed" value="admin"/></c:if><%-- …kèm embed=admin nếu đang trong Admin --%>
      </c:url><%-- Hết c:url --%>
      <div class="fnb-pagehead"><%-- Đầu trang --%>
        <div><%-- Tiêu đề --%>
          <div class="fnb-kicker"><fmt:message key="chef.kicker"/><%-- VI: Chef / F&B Staff · Điều phối bếp --%></div>
          <h1 class="fnb-h1"><fmt:message key="chef.dash.title"/><%-- VI: Bảng điều phối bếp --%></h1>
          <p class="fnb-lead"><fmt:message key="chef.dash.lead"/><%-- VI: Mọi thứ đầu bếp và nhân viên F&B cần cho một ngày phục vụ: bao nhiêu suất, đơn nào cần làm tiếp và khách nào bị dị ứng. --%></p>
        </div>
        <div class="fnb-refreshbox"><%-- Khung nút làm mới --%>
          <%-- [ĐIỀU HƯỚNG] LINK "Làm mới" (chef.refresh)
               → Đích            : GET /fnb/chef/dashboard?date=... (URL tạo ở c:url fnbRefreshHref phía trên)
               → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
               → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
               → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=... ; F12 >
                   Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                   "Servlet xử lý" ở trên. --%>
<%-- LamMoiBep-1 → fnb-chef.js dòng 527 --%>          <a class="fnb-refresh" href="${fn:escapeXml(fnbRefreshHref)}" data-fnb-refresh><fmt:message key="chef.refresh"/><%-- VI: Làm mới --%></a>
          <%-- Nút "Làm mới": tải lại bảng phiếu
               fnb-chef.js dòng 527 bắt click, refresh (dòng 472) tải bảng ở nền, không tải lại cả trang --%>
          <span class="fnb-autorefresh" data-fnb-updated aria-live="off"></span>
          <%-- Chỗ trống để fnb-chef.js dòng 447 ghi "Cập nhật lúc … · tự làm mới sau … giây" --%>
        </div>
      </div>

      <c:if test="${not empty fnbFlash}"><div class="fnb-flash fnb-flash--ok" role="status"><c:out value="${fnbFlash}"/></div></c:if><%-- Có flash thành công thì hiện hộp xanh --%>
      <c:if test="${not empty fnbError}"><div class="fnb-flash fnb-flash--error" role="alert"><c:out value="${fnbError}"/></div></c:if><%-- Có flash lỗi thì hiện hộp đỏ --%>

      <c:choose><%-- Chọn: --%>
        <c:when test="${empty dashboard}"><%-- Không có dữ liệu bảng (lỗi / không có quyền) --%>
          <div class="fnb-box"><p class="fnb-box__empty"><c:choose><c:when test="${empty blockingError}"><fmt:message key="chef.dash.unavailable"/><%-- VI: Bảng điều phối bếp tạm thời chưa mở được. Vui lòng thử lại. --%></c:when><c:otherwise><c:out value="${blockingError}"/></c:otherwise></c:choose></p></div>
        </c:when>
        <c:otherwise><%-- Có dữ liệu: --%>
          <%-- Tổng số đơn theo trạng thái trong ngày (cộng từ các bữa) --%>
          <c:set var="sumOrdered" value="${0}"/><c:set var="sumPreparing" value="${0}"/><%-- Biến cộng dồn số đơn theo trạng thái --%>
          <c:set var="sumReady" value="${0}"/><c:set var="sumDelivered" value="${0}"/><%-- … --%>
          <c:forEach var="summary" items="${dashboard.summaries}"><%-- Lặp qua tổng hợp từng bữa (dashboard.summaries) --%>
            <c:set var="sumOrdered" value="${sumOrdered + summary.ordered}"/><%-- Cộng số đơn Đã đặt --%>
            <c:set var="sumPreparing" value="${sumPreparing + summary.preparing}"/><%-- Cộng Đang chuẩn bị --%>
            <c:set var="sumReady" value="${sumReady + summary.ready}"/><%-- Cộng Sẵn sàng --%>
            <c:set var="sumDelivered" value="${sumDelivered + summary.delivered}"/><%-- Cộng Đã mang tới --%>
          </c:forEach>
          <%-- v1.6: đơn khách đã trả lại cũng tính vào tổng, để ngày chỉ toàn đơn trả vẫn hiện bảng bếp (không báo "không có đơn") --%>
          <c:set var="sumReturned" value="${0}"/><%-- Biến đếm đơn khách trả lại --%>
          <c:forEach var="rc" items="${dashboard.queue}"><c:if test="${rc.status == 'Returned'}"><c:set var="sumReturned" value="${sumReturned + 1}"/></c:if></c:forEach><%-- Đếm đơn Returned trong hàng đợi --%>
          <c:set var="sumOrders" value="${sumOrdered + sumPreparing + sumReady + sumDelivered + sumReturned}"/><%-- Tổng số đơn của ngày --%>
          <jsp:useBean id="fnbNow" class="java.util.Date"/><%-- Tạo đối tượng ngày hiện tại --%>
          <fmt:formatDate var="fnbTodayIso" value="${fnbNow}" pattern="yyyy-MM-dd"/><%-- Định dạng hôm nay yyyy-MM-dd --%>
          <c:set var="isToday" value="${dashboard.isoDate == fnbTodayIso}"/><%-- Ngày đang xem có phải hôm nay --%>

          <%-- Chọn ngày phục vụ --%>
          <c:url var="fnbPreviousDayHref" value="/fnb/chef/dashboard"><%-- Địa chỉ nút ngày trước --%>
            <c:param name="date" value="${dashboard.prevDate}"/><%-- …date = ngày trước --%>
            <c:if test="${param.embed eq 'admin'}"><c:param name="embed" value="admin"/></c:if><%-- …kèm embed=admin --%>
          </c:url><%-- Hết c:url --%>
          <c:url var="fnbNextDayHref" value="/fnb/chef/dashboard"><%-- Địa chỉ nút ngày sau --%>
            <c:param name="date" value="${dashboard.nextDate}"/><%-- …date = ngày sau --%>
            <c:if test="${param.embed eq 'admin'}"><c:param name="embed" value="admin"/></c:if><%-- …kèm embed=admin --%>
          </c:url><%-- Hết c:url --%>
          <c:url var="fnbTodayHref" value="/fnb/chef/dashboard"><%-- Địa chỉ nút Hôm nay (không kèm date) --%>
            <c:if test="${param.embed eq 'admin'}"><c:param name="embed" value="admin"/></c:if><%-- …kèm embed=admin --%>
          </c:url><%-- Hết c:url --%>
          <div class="fnb-daybar"><%-- Thanh chọn ngày --%>
            <%-- [ĐIỀU HƯỚNG] NÚT "Ngày trước" (mũi tên trái)
                 → Đích            : GET /fnb/chef/dashboard?date=<ngày-1> (c:url fnbPreviousDayHref)
                 → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
                 → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
                 → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=<ngày-1> ; F12
                     > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                     "Servlet xử lý" ở trên. --%>
<%-- NgayTruoc-1 → MealPrepDashboardServlet.java dòng 32 --%>            <a class="fnb-daybar__step" href="${fn:escapeXml(fnbPreviousDayHref)}"><%-- Nút ‹ ngày trước → GET /fnb/chef/dashboard?date=… --%>
              <span aria-hidden="true">‹</span> <c:out value="${gh:dayOfWeek(dashboard.prevDate, L)} ${fn:substring(dashboard.prevDate, 8, 10)}/${fn:substring(dashboard.prevDate, 5, 7)}"/><%-- Chữ "T2 21/10" của ngày trước --%>
            </a>
            <%-- [ĐIỀU HƯỚNG] FORM chọn ngày bằng ô lịch — GET /fnb/chef/dashboard?date=<ngày chọn>
                 → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
                 → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
                 → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=<ngày ; F12 >
                     Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                     "Servlet xử lý" ở trên. --%>
<%-- XemNgay-2 → MealPrepDashboardServlet.java dòng 32 | Dòng này: form chọn ngày, gửi GET /fnb/chef/dashboard?date= --%>            <form class="fnb-daybar__pick" method="get" action="${ctx}/fnb/chef/dashboard"><%-- Form chọn ngày (GET /fnb/chef/dashboard) --%>
              <c:if test="${param.embed eq 'admin'}"><input type="hidden" name="embed" value="admin"></c:if><%-- Trong Admin thì gửi kèm embed=admin --%>
              <span class="fnb-daybar__label"><fmt:message key="chef.dash.serviceDay"/><%-- VI: Ngày phục vụ --%><c:if test="${isToday}"> · <b><fmt:message key="chef.dash.today"/><%-- VI: Hôm nay --%></b></c:if></span>
              <span class="fnb-daybar__date"><c:out value="${gh:longDate(dashboard.date, L)}"/></span><%-- Ngày đang xem --%>
              <label class="fnb-daybar__input"><%-- Ô chọn ngày --%>
                <span><fmt:message key="chef.dash.pickDate"/><%-- VI: Chọn ngày --%></span>
                <input type="date" name="date" value="${fn:escapeXml(dashboard.isoDate)}" onchange="this.form.submit()"><%-- Ô date; chọn xong tự gửi form (onchange) --%>
              </label>
              <%-- [ĐIỀU HƯỚNG] NÚT "Đi" (chỉ hiện khi tắt JavaScript) — submit form chọn ngày ở trên
                   → Đích            : GET /fnb/chef/dashboard?date=<ngày>
                   → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
                   → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=<ngày> ; F12
                       > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                       "Servlet xử lý" ở trên. --%>
<%-- XemNgay-1 → dòng 116 --%>              <noscript><button type="submit" class="fnb-staffbtn fnb-staffbtn--sm"><fmt:message key="chef.dash.go"/><%-- VI: Xem --%></button></noscript>
            </form>
            <%-- [ĐIỀU HƯỚNG] NÚT "Ngày sau" (mũi tên phải)
                 → Đích            : GET /fnb/chef/dashboard?date=<ngày+1> (c:url fnbNextDayHref)
                 → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
                 → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
                 → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=<ngày+1> ; F12
                     > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                     "Servlet xử lý" ở trên. --%>
<%-- NgaySau-1 → MealPrepDashboardServlet.java dòng 32 --%>            <a class="fnb-daybar__step" href="${fn:escapeXml(fnbNextDayHref)}"><%-- Nút ngày sau › --%>
              <c:out value="${gh:dayOfWeek(dashboard.nextDate, L)} ${fn:substring(dashboard.nextDate, 8, 10)}/${fn:substring(dashboard.nextDate, 5, 7)}"/> <span aria-hidden="true">›</span><%-- Chữ của ngày sau --%>
            </a>
            <%-- [ĐIỀU HƯỚNG] LINK "Về hôm nay" (chef.dash.backToday)
                 → Đích            : GET /fnb/chef/dashboard (không kèm date = hôm nay, c:url fnbTodayHref)
                 → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
                 → Trang hiển thị : chef-dashboard.jsp (MealPrepDashboardServlet.java forward dòng 23 để mở bảng bếp)
                 → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard ; F12 > Network thấy
                     GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng "Servlet xử lý" ở
                     trên. --%>
<%-- HomNay-1 → MealPrepDashboardServlet.java dòng 32 --%>            <c:if test="${not isToday}"><a class="fnb-daybar__today" href="${fn:escapeXml(fnbTodayHref)}"><fmt:message key="chef.dash.backToday"/><%-- VI: Về hôm nay --%></a></c:if>
          </div>

          <%-- Thanh tìm & lọc phiếu: nằm NGOÀI data-fnb-live nên không bị mất chữ đang gõ khi bảng tự làm mới 30 giây.
               Lọc hoàn toàn trên trình duyệt (fnb-filter.js) theo villa / mã đơn / tên món / bữa / dị ứng —
                   không đổi dữ liệu. --%>
          <div class="fnb-find" data-fnb-filter data-nomatch="<fmt:message key='chef.filter.nomatch'/>" role="search" ${sumOrders == 0 ? 'hidden' : ''}><%-- Thanh tìm & lọc phiếu (fnb-filter.js); ẩn khi không có đơn --%>
            <label class="fnb-find__search"><%-- Ô tìm --%>
              <span class="fnb-find__icon" aria-hidden="true">⌕</span><%-- Biểu tượng --%>
<%-- TimBep-1 → fnb-filter.js dòng 157 --%>              <input type="search" data-fnb-q autocomplete="off" spellcheck="false" enterkeyhint="search"<%-- Ô gõ tìm (data-fnb-q) --%>
                     placeholder="<fmt:message key='chef.filter.placeholder'/>" aria-label="<fmt:message key='chef.filter.placeholder'/>"><%-- Chữ gợi ý --%>
            </label>
            <div class="fnb-find__chips" role="group" aria-label="<fmt:message key='chef.filter.service'/>"><%-- Nhóm chip bữa --%>
              <%-- [HÀNH VI JS] CÁC Ô LỌC theo bữa: Tất cả / Bữa sáng / Bữa trưa / Bữa tối / Món gọi thêm (5 nút
                   data-fnb-svc, 3 nút giữa chữ lấy từ gh:meal)
                   → KHÔNG tải lại trang, KHÔNG gọi server. Lọc ngay trên trình duyệt:
                   → Xử lý           : web/js/fnb-filter.js dòng 162 (gán state.svc = giá trị data-fnb-svc rồi update())
                   → Kết quả         : apply() dòng 86 ẩn các thẻ đơn không khớp (so với data-svc của thẻ); trạng
                       thái lọc nhớ trong sessionStorage
                   → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 > Network:
                       không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ChipBepTatCa-1 → fnb-filter.js dòng 166 --%>              <button type="button" class="fnb-find__chip is-on" data-fnb-svc="" aria-pressed="true"><fmt:message key="chef.filter.all"/><%-- VI: Tất cả --%></button>
<%-- ChipSang-1 → fnb-filter.js dòng 166 --%>              <button type="button" class="fnb-find__chip" data-fnb-svc="Breakfast" aria-pressed="false"><c:out value="${gh:meal('Breakfast', L)}"/></button><%-- Chip Bữa sáng (data-fnb-svc) --%>
<%-- ChipTrua-1 → fnb-filter.js dòng 166 --%>              <button type="button" class="fnb-find__chip" data-fnb-svc="Lunch" aria-pressed="false"><c:out value="${gh:meal('Lunch', L)}"/></button><%-- Chip Bữa trưa --%>
<%-- ChipToi-1 → fnb-filter.js dòng 166 --%>              <button type="button" class="fnb-find__chip" data-fnb-svc="Dinner" aria-pressed="false"><c:out value="${gh:meal('Dinner', L)}"/></button><%-- Chip Bữa tối --%>
<%-- ChipGoiThem-1 → fnb-filter.js dòng 166 --%>              <button type="button" class="fnb-find__chip" data-fnb-svc="À-la-carte" aria-pressed="false"><fmt:message key="chef.svc.extra"/><%-- VI: Món gọi thêm --%></button>
              <%-- [HÀNH VI JS] Ô LỌC "Chỉ đơn có dị ứng" (chỉ hiện khi vai trò được xem sức khỏe: seesHealth)
                   → KHÔNG gọi server. Xử lý: web/js/fnb-filter.js dòng 172 (bật/tắt state.allergy, chỉ giữ thẻ có
                       data-allergy=1)
                   → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 > Network:
                       không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ChipDiUng-1 → fnb-filter.js dòng 172 --%>              <c:if test="${seesHealth}"><button type="button" class="fnb-find__chip fnb-find__chip--alert" data-fnb-allergy aria-pressed="false"><span aria-hidden="true">⚠</span> <fmt:message key="chef.filter.allergy"/><%-- VI: Chỉ đơn có dị ứng --%></button></c:if>
            </div>
            <%-- [HÀNH VI JS] NÚT "Xóa bộ lọc" (ẩn cho tới khi có bộ lọc)
                 → KHÔNG gọi server. Xử lý: web/js/fnb-filter.js dòng 176 (xóa ô tìm, bữa, dị ứng rồi update(), đưa
                     con trỏ về ô tìm)
                 → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 > Network:
                     không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- XoaBoLoc-1 → fnb-filter.js dòng 176 --%>            <button type="button" class="fnb-find__clear" data-fnb-clear hidden><fmt:message key="chef.filter.clear"/><%-- VI: Xóa bộ lọc --%></button>
            <p class="fnb-find__count" data-fnb-count aria-live="polite"></p><%-- Chỗ hiện "Hiển thị x/y đơn" --%>
          </div>

          <%-- data-fnb-live: phần này được fnb-chef.js tự làm mới mỗi 30 giây (chỉ thay phần này, giữ chỗ cuộn) --%>
          <div data-fnb-live><%-- Vùng tự làm mới mỗi 30 giây (fnb-chef.js dòng 435) --%>
          <c:choose><%-- Chọn: --%>
            <c:when test="${sumOrders == 0}"><%-- Ngày không có đơn nào --%>
              <div class="fnb-dayempty"><%-- Khung "không có đơn" --%>
                <div class="fnb-dayempty__icon" aria-hidden="true">🍽</div><%-- Biểu tượng --%>
                <h2><fmt:message key="chef.dash.emptyTitle"/><%-- VI: Ngày này chưa có đơn nào --%></h2>
                <p><fmt:message key="chef.dash.emptyBody"/><%-- VI: Đơn sẽ hiện ở đây khi khách chọn bữa trong gói hoặc gọi thêm món cho ngày này. Dùng mũi tên để xem ngày khác. --%></p>
              </div>
            </c:when>
            <c:otherwise><%-- Có đơn: --%>
              <%-- Số suất từng bữa + cờ dị ứng --%>
              <div class="fnb-stats"><%-- Hàng ô số liệu --%>
                <c:forEach var="summary" items="${dashboard.summaries}"><%-- Lặp qua từng bữa --%>
                  <c:set var="isExtra" value="${summary.label == 'À-la-carte'}"/><%-- Là món gọi thêm? --%>
                  <div class="fnb-stat ${summary.covers == 0 ? 'is-zero' : ''}"><%-- Ô số liệu; 0 thì mờ --%>
                    <span class="fnb-stat__label"><c:choose><c:when test="${isExtra}"><fmt:message key="chef.svc.extra"/><%-- VI: Món gọi thêm --%></c:when><c:otherwise><c:out value="${gh:meal(summary.label, L)}"/></c:otherwise></c:choose></span>
                    <span class="fnb-stat__num"><c:out value="${summary.covers}"/></span><%-- Số suất --%>
                    <span class="fnb-stat__unit"><fmt:message key="${isExtra ? 'chef.unit.items' : 'chef.unit.covers'}"/></span><%-- Đơn vị: suất / món --%>
                  </div>
                </c:forEach>
                <c:if test="${seesHealth}"><%-- Vai trò được xem sức khoẻ (Chef, Admin) thì… --%>
                <div class="fnb-stat fnb-stat--alert ${dashboard.allergyFlagCount == 0 ? 'is-zero' : ''}"><%-- …ô đếm đơn có dị ứng --%>
                  <span class="fnb-stat__label"><span aria-hidden="true">⚠</span> <fmt:message key="chef.stat.allergy"/><%-- VI: Cảnh báo dị ứng --%></span>
                  <span class="fnb-stat__num"><c:out value="${dashboard.allergyFlagCount}"/></span><%-- …số đơn có dị ứng --%>
                  <span class="fnb-stat__unit"><fmt:message key="chef.stat.allergyUnit"/><%-- VI: đơn có khách dị ứng thực phẩm --%></span>
                </div>
                </c:if>
              </div>

              <%-- Tiến độ trong ngày --%>
              <section class="fnb-progress" aria-labelledby="fnbProgressTitle"><%-- Thanh tiến độ trong ngày --%>
                <div class="fnb-progress__head"><%-- Đầu --%>
                  <h2 id="fnbProgressTitle"><fmt:message key="chef.prog.title"/><%-- VI: Tiến độ trong ngày --%></h2>
                  <span><fmt:message key="chef.prog.summary"><fmt:param value="${sumDelivered}"/><fmt:param value="${sumOrders}"/></fmt:message></span><%-- "Đã mang tới x/y đơn" --%>
                </div>
                <div class="fnb-progress__bar" aria-hidden="true"><%-- Thanh màu --%>
                  <c:if test="${sumOrdered > 0}"><span class="fnb-seg fnb-seg--ordered" style="flex-grow:${sumOrdered}"></span></c:if><%-- Đoạn Đã đặt (rộng theo số đơn) --%>
                  <c:if test="${sumPreparing > 0}"><span class="fnb-seg fnb-seg--preparing" style="flex-grow:${sumPreparing}"></span></c:if><%-- Đoạn Đang chuẩn bị --%>
                  <c:if test="${sumReady > 0}"><span class="fnb-seg fnb-seg--ready-for-delivery" style="flex-grow:${sumReady}"></span></c:if><%-- Đoạn Sẵn sàng --%>
                  <c:if test="${sumDelivered > 0}"><span class="fnb-seg fnb-seg--delivered" style="flex-grow:${sumDelivered}"></span></c:if><%-- Đoạn Đã mang tới --%>
                  <c:if test="${sumReturned > 0}"><span class="fnb-seg fnb-seg--returned" style="flex-grow:${sumReturned}"></span></c:if><%-- Đoạn Khách trả lại --%>
                </div>
                <ul class="fnb-progress__legend"><%-- Chú thích màu --%>
                  <li><i class="fnb-seg--ordered"></i><fmt:message key="chef.col.ordered"/><%-- VI: Chờ làm --%> <b><c:out value="${sumOrdered}"/></b></li>
                  <li><i class="fnb-seg--preparing"></i><fmt:message key="chef.col.preparing"/><%-- VI: Đang nấu --%> <b><c:out value="${sumPreparing}"/></b></li>
                  <li><i class="fnb-seg--ready-for-delivery"></i><fmt:message key="chef.col.ready-for-delivery"/><%-- VI: Sẵn sàng giao --%> <b><c:out value="${sumReady}"/></b></li>
                  <li><i class="fnb-seg--delivered"></i><fmt:message key="chef.col.delivered"/><%-- VI: Đã mang tới --%> <b><c:out value="${sumDelivered}"/></b></li>
                  <c:if test="${sumReturned > 0}"><li><i class="fnb-seg--returned"></i><fmt:message key="chef.col.returned"/><%-- VI: Khách trả lại --%> <b><c:out value="${sumReturned}"/></b></li></c:if>
                </ul>
              </section>

              <%-- Hàng đợi: 3 cột theo trạng thái, trong mỗi cột sắp theo giờ phục vụ --%>
              <section class="fnb-section" id="queue"><%-- Khu bảng phiếu (#queue) --%>
                <div class="fnb-section__head"><%-- Đầu khu --%>
                  <h2><fmt:message key="chef.queue.title"/><%-- VI: Hàng đợi chế biến --%></h2>
                  <p><fmt:message key="chef.queue.hint"/><%-- VI: Đơn đi từ trái sang phải. Chef chuyển đơn tới “Sẵn sàng giao”, F&B Staff bấm “Đã mang tới villa”. Nút không thuộc vai trò của bạn sẽ mờ đi. Giờ phục vụ sớm nhất nằm trên cùng. --%></p>
                </div>
                <div class="fnb-board"><%-- Bảng các cột trạng thái --%>
                  <c:forTokens var="column" items="Ordered|Preparing|Ready for Delivery|Delivered|Returned" delims="|">
                  <%-- Lặp 5 cột trạng thái: Đã đặt, Đang chuẩn bị, Sẵn sàng, Đã mang tới, Khách trả lại --%>
                    <c:set var="colKey" value="${fn:toLowerCase(fn:replace(column, ' ', '-'))}"/><%-- Khoá cột: chữ thường, khoảng trắng → gạch (vd. ready-for-delivery) --%>
                    <c:set var="colCount" value="${0}"/><%-- Đếm số phiếu của cột --%>
                    <c:forEach var="card" items="${dashboard.queue}"><c:if test="${card.status == column}"><c:set var="colCount" value="${colCount + 1}"/></c:if></c:forEach><%-- Đếm --%>
                    <div class="fnb-col fnb-col--${colKey}"><%-- Một cột (fnb-col--<khoá>) --%>
                      <header class="fnb-col__head"><%-- Đầu cột --%>
                        <h3><fmt:message key="chef.col.${colKey}"/><%-- VI: Chờ làm | Đang nấu | Sẵn sàng giao | Đã mang tới | Không có đơn | Khách trả lại --%></h3>
                        <span class="fnb-col__count"><c:out value="${colCount}"/></span><%-- Số phiếu (fnb-filter.js cập nhật khi lọc) --%>
                      </header>
                      <p class="fnb-col__hint"><fmt:message key="chef.col.${colKey}.hint"/><%-- VI: Đơn mới, bếp chưa bắt đầu. | Bếp đang nấu. | Đã nấu xong, chờ F&B Staff mang tới villa. | F&B Staff đã giao món cho khách tại villa. | Khách đã trả lại món sau khi mang tới villa. Bếp lưu ý, không dùng lại. --%></p>
                      <c:if test="${colCount == 0}"><p class="fnb-col__empty"><fmt:message key="chef.col.empty"/><%-- VI: Không có đơn --%></p></c:if>
                      <c:if test="${(column == 'Delivered' or column == 'Returned') and colCount > 0}"><%-- Cột Đã mang tới / Khách trả lại có phiếu thì… --%>
                        <%-- Ẩn đơn đã giao khỏi màn hình này (chỉ ẩn trên trình duyệt này, đơn vẫn lưu trong hệ thống) --%>
                        <div class="fnb-donebar" data-fnb-donebar><%-- …thanh nút "Ẩn tất cả" --%>
                          <%-- [HÀNH VI JS] NÚT "Ẩn tất cả" (cột Đã giao / Khách trả lại)
                               → KHÔNG đổi dữ liệu, KHÔNG gọi server. Xử lý: web/js/fnb-chef.js dòng 662 — gọi
                                   hideCard() (dòng 627) cho mọi thẻ đang hiện trong cột
                               → Chỉ ẩn trên trình duyệt này (lưu localStorage); đơn vẫn ở trạng thái
                                   Delivered/Returned trong CSDL
                               → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                                   Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- AnTatCa-1 → fnb-chef.js dòng 662 --%>                          <button type="button" class="fnb-donebar__all" data-fnb-done-all><fmt:message key="chef.done.all"/><%-- VI: Ẩn tất cả --%></button>
                          <span class="fnb-donebar__hidden" data-fnb-done-note hidden><%-- …dòng "Đã ẩn N đơn · Hiện lại" --%>
                            <span data-fnb-done-count></span> <fmt:message key="chef.done.hiddenLabel"/><%-- VI: đơn đã ẩn --%>
                            <%-- [HÀNH VI JS] NÚT "Hiện lại" (hiện lại các đơn đã ẩn trong cột)
                                 → KHÔNG gọi server. Xử lý: web/js/fnb-chef.js dòng 671 — xóa thẻ của cột khỏi danh
                                     sách đã ẩn (localStorage) rồi apply()
                                 → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12
                                     > Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- HienLai-1 → fnb-chef.js dòng 671 --%>                            · <button type="button" class="fnb-donebar__restore" data-fnb-done-restore><fmt:message key="chef.done.restore"/><%-- VI: Hiện lại --%></button>
                          </span>
                        </div>
                      </c:if>
                      <c:forEach var="card" items="${dashboard.queue}"><%-- Lặp qua mọi phiếu của ngày --%>
                        <c:if test="${card.status == column}"><%-- Chỉ lấy phiếu thuộc cột này --%>
                          <c:url var="detailHref" value="/fnb/chef/order"><c:param name="ref" value="${card.orderCode}"/><c:param name="date" value="${dashboard.isoDate}"/></c:url><%-- Địa chỉ trang chi tiết đơn /fnb/chef/order?ref=…&date=… --%>
                          <%-- Chuỗi tìm kiếm của phiếu: villa, mã đơn, bữa, tên món (gốc + bản dịch), ghi chú --%>
                          <c:set var="fnbHay" value="${card.villaNumber} ${card.orderCode} ${card.serviceLabel} ${card.specialInstructions}"/><%-- Chuỗi tìm của phiếu: villa, mã đơn, bữa, ghi chú --%>
                          <c:forEach var="line" items="${card.lines}"><c:set var="fnbHay" value="${fnbHay} ${line.itemName} ${gh:dish(line.itemName, L)}"/></c:forEach><%-- …cộng tên các món (EN + VI) --%>
                          <article class="fnb-ticket ${card.hasAllergy ? 'has-allergy' : ''}" data-ref="${fn:escapeXml(card.orderCode)}" data-villa="${fn:escapeXml(card.villaNumber)}" data-svc="${fn:escapeXml(card.serviceLabel)}" data-allergy="${card.hasAllergy ? '1' : '0'}" data-search="${fn:escapeXml(fn:toLowerCase(fnbHay))}" data-done-key="${fn:escapeXml(card.orderCode)}|${fn:escapeXml(card.isoDate)}|${fn:escapeXml(card.villaNumber)}|${card.servings}">
                          <%-- Một phiếu món; data-ref, data-villa, data-svc, data-allergy để JS lọc và tìm --%>
                            <div class="fnb-ticket__top"><%-- Hàng trên --%>
                              <span class="fnb-ticket__time"><c:out value="${card.timeLabel}"/></span><%-- Giờ phục vụ --%>
                              <span class="fnb-ticket__svc"><%-- Bữa --%>
                                <c:choose><c:when test="${card.serviceLabel == 'À-la-carte'}"><fmt:message key="chef.svc.extra"/><%-- VI: Món gọi thêm --%></c:when><c:otherwise><c:out value="${gh:meal(card.serviceLabel, L)}"/></c:otherwise></c:choose>
                              </span>
                            </div>
                            <div class="fnb-ticket__where"><%-- Villa · mã đơn · số suất (không có tên khách, BR-03) --%>
                              <fmt:message key="chef.villa"/><%-- VI: Villa --%> <b><c:out value="${card.villaNumber}"/></b>
                              <%-- [ĐIỀU HƯỚNG] LINK mã đơn (MO-...) trên thẻ
                                   → Đích            : GET /fnb/chef/order?ref=<mã đơn>&date=<ngày> (c:url
                                       detailHref, khai báo ở dòng gần trên)
                                   → Servlet xử lý   : MealOrderDetailServlet.java doGet() dòng 60 để đọc mã đơn và
                                       hiện trang chi tiết
                                   → Trang hiển thị : meal-order-detail.jsp (MealOrderDetailServlet.java forward
                                       dòng 25 để mở trang chi tiết một đơn)
                                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành
                                       /fnb/chef/order?ref=<mã đơn>&date=<ngày> ; F12 > Network thấy GET Status 200
                                       (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng "Servlet xử
                                       lý" ở trên. --%>
<%-- BamPhieu-1 → MealOrderDetailServlet.java dòng 33 --%>                              · <a href="${fn:escapeXml(detailHref)}"><c:out value="${card.orderCode}"/></a><%-- Link mã đơn → trang chi tiết --%>
                              · <fmt:message key="chef.servings"><fmt:param value="${card.servings}"/></fmt:message><%-- Số suất --%>
                            </div>
                            <ul class="fnb-ticket__dishes"><%-- Danh sách món --%>
                              <c:forEach var="line" items="${card.lines}"><%-- Lặp qua món --%>
                                <li><b><c:out value="${line.quantity}"/>×</b> <c:out value="${gh:dish(line.itemName, L)}"/></li><%-- "2× Tên món" --%>
                              </c:forEach>
                            </ul>
                            <c:set var="fnbCard" value="${card}"/><%-- Truyền phiếu cho file cờ --%>
                            <%@ include file="_chef-flags.jspf" %><%-- Chèn cờ dị ứng / chế độ ăn (_chef-flags.jspf, chỉ khi được xem sức khoẻ) --%>
                            <c:if test="${card.status == 'Delivered'}"><p class="fnb-ticket__received"><span aria-hidden="true">✓</span> <fmt:message key="chef.deliveredToGuest"/><%-- VI: F&B Staff đã giao cho khách --%></p></c:if>
                            <c:if test="${card.status == 'Returned'}"><p class="fnb-ticket__returned"><span aria-hidden="true">↩</span> <fmt:message key="chef.returnedByGuest"/><%-- VI: Khách đã trả món --%></p></c:if>
                            <c:if test="${not empty card.specialInstructions}"><%-- Có ghi chú thì hiện --%>
                              <p class="fnb-ticket__note" title="<c:out value='${card.specialInstructions}'/>"><b><fmt:message key="chef.note"/><%-- VI: Ghi chú đặc biệt --%>:</b> <c:out value="${card.specialInstructions}"/></p>
                            </c:if>
                            <div class="fnb-ticket__actions"><%-- Khu nút thao tác --%>
                              <c:if test="${not empty card.nextStatus}"><%-- Còn bước tiếp theo thì… --%>
                                <%-- Chef: bắt đầu nấu / nấu xong; F&B Staff: đã mang tới villa. Không có quyền thì nút mờ đi --%>
                                <c:set var="stepOwner" value="${card.nextStatus == 'Delivered' ? 'deliver' : 'cook'}"/><%-- Bước này của ai: giao (F&B Staff) hay nấu (Chef) --%>
                                <c:set var="stepAllowed" value="${stepOwner == 'deliver' ? canDeliver : canCook}"/><%-- Vai trò hiện tại có được làm bước này không (canDeliver / canCook) --%>
                                <c:set var="stepKey" value="${fn:toLowerCase(fn:replace(card.nextStatus, ' ', '-'))}"/><%-- Khoá bước để chọn chữ nút --%>
                                <c:choose><%-- Chọn: --%>
                                  <c:when test="${stepAllowed}"><%-- Được phép → form đổi trạng thái --%>
                                    <%-- Mọi lần đổi trạng thái đều hỏi lại (chưa có hoàn tác) --%>
                                    <%-- [ĐIỀU HƯỚNG] FORM đổi trạng thái đơn sang bước kế tiếp — POST
                                         /fnb/chef/order-status (hidden: ref, next, returnTo)
                                         → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để
                                             kiểm tra rồi đổi trạng thái đơn
                                         → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java dòng 126
                                             để quay về bảng bếp hoặc trang chi tiết)
                                             tới target tính ở dòng 94:
                                                             returnTo=dashboard → /fnb/chef/dashboard?date=...  |
                                                                 ngược lại → /fnb/chef/order?ref=<mã đơn>
                                                                 (meal-order-detail.jsp)
                                         → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy
                                             POST /fnb/chef/order-status Status 302, Response Headers > Location =
                                             trang kế tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở
                                             trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại
                                             trang, POST trả 4xx. --%>
<%-- TrangThaiBep-2 → fnb-chef.js dòng 319 | Dòng này: form đổi trạng thái phiếu, gửi POST /fnb/chef/order-status --%>                                    <form method="post" action="${ctx}/fnb/chef/order-status" data-chef-action data-confirm="<fmt:message key='chef.confirm.${stepKey}'/>">
                                    <%-- 2 đổi trạng thái: form gửi lệnh chuyển phiếu sang bước tiếp (POST)
                                         Gửi: _csrf, ref, next, returnTo; fnb-chef.js hỏi Hủy / Xác nhận rồi gửi bằng
                                           fetch
                                         → 3: UpdateMealOrderStatusServlet.java dòng 38 (@WebServlet) để Tomcat chọn
                                             đúng servlet nhận lệnh đổi trạng thái → 4:
                                             doPost dòng 72 để kiểm tra rồi đổi trạng thái đơn --%>
                                      <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><%-- Ô ẩn mã chống giả mạo --%>
                                      <input type="hidden" name="ref" value="${fn:escapeXml(card.orderCode)}"><%-- Ô ẩn mã đơn (ref) --%>
                                      <input type="hidden" name="next" value="${fn:escapeXml(card.nextStatus)}"><%-- Ô ẩn trạng thái đích (next) --%>
                                      <input type="hidden" name="returnTo" value="dashboard"><%-- Ô ẩn: đổi xong quay về bảng điều phối --%>
                                      <input type="hidden" name="date" value="${fn:escapeXml(dashboard.isoDate)}"><%-- Ô ẩn ngày đang xem --%>
                                      <%-- [ĐIỀU HƯỚNG] NÚT chuyển bước kế tiếp (Preparing / Ready / ... tuỳ stepKey) —
                                           submit form phía trên
                                           → Đích            : POST /fnb/chef/order-status
                                           → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để
                                               kiểm tra rồi đổi trạng thái đơn
                                           → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java
                                               dòng 126) tới target tính ở dòng 94 để biết quay về trang nào:
                                                               returnTo=dashboard → /fnb/chef/dashboard?date=...  |
                                                                   ngược lại → /fnb/chef/order?ref=<mã đơn>
                                                                   (meal-order-detail.jsp)
                                           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy
                                               POST /fnb/chef/order-status Status 302, Response Headers > Location
                                               = trang kế tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở
                                               trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại
                                               trang, POST trả 4xx. --%>
<%-- TrangThaiBep-1 → dòng 351 --%>                                      <button type="submit" class="fnb-staffbtn fnb-ticket__go"><fmt:message key="chef.action.${stepKey}"/><%-- VI: Bắt đầu nấu | Đã nấu xong | Đã mang tới villa | Khách trả lại --%> <span aria-hidden="true">→</span></button>
                                      <%-- 1 đổi trạng thái: nút submit chuyển phiếu sang bước tiếp (vd. Đã đặt
                                             → Đang chuẩn bị)
                                           fnb-chef.js bắt submit, hỏi xác nhận rồi gửi bằng fetch
                                           → 2: chef-dashboard.jsp dòng 351 để gửi lệnh đổi trạng thái --%>
                                    </form>
                                  </c:when>
                                  <c:otherwise><%-- Không được phép → nút mờ có chú thích --%>
                                    <span class="fnb-ticket__locked" title="<fmt:message key='chef.lock.${stepOwner}'/>"><%-- Biểu tượng khoá + lý do --%>
<%-- NutKhoaBep-1 → hết (nút khoá) --%>                                      <button type="button" class="fnb-staffbtn fnb-ticket__go" disabled aria-disabled="true"><fmt:message key="chef.action.${stepKey}"/><%-- VI: Bắt đầu nấu | Đã nấu xong | Đã mang tới villa | Khách trả lại --%> <span aria-hidden="true">→</span></button>
                                      <small><span aria-hidden="true">🔒</span> <fmt:message key="chef.lock.${stepOwner}"/><%-- VI: Chỉ Chef được cập nhật bước này | Chỉ F&B Staff được cập nhật bước này --%></small>
                                    </span>
                                  </c:otherwise>
                                </c:choose>
                              </c:if>
                              <c:if test="${card.status == 'Delivered' and canDeliver}"><%-- Đơn đã giao và vai trò được giao thì… --%>
                                <%-- v1.6: khách trả lại món → F&B Staff ghi nhận, Chef thấy ở cột "Khách trả lại" --%>
                                <%-- [ĐIỀU HƯỚNG] FORM "Khách trả món" — POST /fnb/chef/order-status (next=Returned, kèm
                                     lý do)
                                     → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để kiểm
                                         tra rồi đổi trạng thái đơn
                                     → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java dòng 126 để
                                         quay về bảng bếp hoặc trang chi tiết) tới
                                         target tính ở dòng 94:
                                                         returnTo=dashboard → /fnb/chef/dashboard?date=...  |  ngược
                                                             lại → /fnb/chef/order?ref=<mã đơn> (meal-order-detail.jsp)
                                     → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST
                                         /fnb/chef/order-status Status 302, Response Headers > Location = trang kế
                                         tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở trên), rồi GET
                                         Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại trang, POST trả 4xx. --%>
<%-- KhachTraLai-2 → fnb-chef.js dòng 319 | Dòng này: form Khách trả lại, gửi POST /fnb/chef/order-status kèm lý do --%>                                <form method="post" action="${ctx}/fnb/chef/order-status" class="fnb-ticket__return" data-chef-action data-confirm="<fmt:message key='chef.confirm.returned'/>"><%-- …form "Khách trả lại" (POST /fnb/chef/order-status, next=Returned) --%>
                                <%-- 2 trả món: form gửi lệnh đánh dấu khách trả lại món (POST)
                                     fnb-chef.js hỏi Hủy / Xác nhận rồi gửi bằng fetch
                                     → 3: UpdateMealOrderStatusServlet.java dòng 38 (@WebServlet) để Tomcat chọn
                                         đúng servlet nhận lệnh đổi trạng thái → 4: doPost
                                         dòng 72 để kiểm tra rồi đổi trạng thái đơn --%>
                                  <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><%-- Ô ẩn mã chống giả mạo --%>
                                  <input type="hidden" name="ref" value="${fn:escapeXml(card.orderCode)}"><%-- Ô ẩn mã đơn --%>
                                  <input type="hidden" name="next" value="Returned"><%-- Ô ẩn trạng thái đích = Returned --%>
                                  <input type="hidden" name="returnTo" value="dashboard"><%-- Ô ẩn: quay về bảng --%>
                                  <input type="hidden" name="date" value="${fn:escapeXml(dashboard.isoDate)}"><%-- Ô ẩn ngày --%>
<%-- LyDoTraLai-1 → gửi cùng nút KTL: chef-dashboard.jsp dòng 435 --%>                                  <input type="text" name="reason" maxlength="200" class="fnb-ticket__reason" placeholder="<fmt:message key='chef.return.reason'/>" aria-label="<fmt:message key='chef.return.reason'/>"><%-- Ô nhập lý do trả lại (tối đa 200 ký tự) --%>
                                  <%-- [ĐIỀU HƯỚNG] NÚT "Trả món" — submit form fnb-ticket__return phía trên
                                       → Đích            : POST /fnb/chef/order-status
                                       → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để
                                           kiểm tra rồi đổi trạng thái đơn
                                       → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java dòng 126 để
                                           quay về bảng bếp hoặc trang chi tiết)
                                           tới target tính ở dòng 94:
                                                           returnTo=dashboard → /fnb/chef/dashboard?date=...  |
                                                               ngược lại → /fnb/chef/order?ref=<mã đơn>
                                                               (meal-order-detail.jsp)
                                       → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy
                                           POST /fnb/chef/order-status Status 302, Response Headers > Location =
                                           trang kế tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở trên),
                                           rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại trang,
                                           POST trả 4xx. --%>
<%-- KhachTraLai-1 → dòng 408 --%>                                  <button type="submit" class="fnb-staffbtn fnb-ticket__return-btn"><span aria-hidden="true">↩</span> <fmt:message key="chef.action.returned"/><%-- VI: Khách trả lại --%></button>
                                  <%-- 1 trả món: nút submit đánh dấu khách trả lại món
                                       fnb-chef.js bắt submit, hỏi xác nhận rồi gửi bằng fetch
                                       → 2: chef-dashboard.jsp dòng 408 để gửi lệnh trả món --%>
                                </form>
                              </c:if>
                              <%-- [HÀNH VI JS] NÚT "Xong, ẩn đi" trên từng thẻ đã giao/trả
                                   → KHÔNG đổi dữ liệu, KHÔNG gọi server. Xử lý: web/js/fnb-chef.js dòng 648
                                       → hideCard() dòng 627 (ẩn thẻ, nhớ trong localStorage) để ẩn thẻ phiếu
                                   → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi.
                                       F12 > Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- XongAnDi-1 → fnb-chef.js dòng 653 --%>                              <c:if test="${card.status == 'Delivered' or card.status == 'Returned'}"><button type="button" class="fnb-staffbtn fnb-ticket__done" data-fnb-done><span aria-hidden="true">✓</span> <fmt:message key="chef.done"/><%-- VI: Xong, ẩn đi --%></button></c:if>
                              <%-- [ĐIỀU HƯỚNG] LINK "Chi tiết" (chef.details)
                                   → Đích            : GET /fnb/chef/order?ref=<mã đơn>&date=<ngày> (c:url detailHref)
                                   → Servlet xử lý   : MealOrderDetailServlet.java doGet() dòng 60 để đọc mã đơn và
                                       hiện trang chi tiết
                                   → Trang hiển thị : meal-order-detail.jsp (MealOrderDetailServlet.java forward
                                       dòng 25 để mở trang chi tiết một đơn)
                                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành
                                       /fnb/chef/order?ref=<mã đơn>&date=<ngày> ; F12 > Network thấy GET Status 200
                                       (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng "Servlet xử
                                       lý" ở trên. --%>
<%-- ChiTiet-1 → MealOrderDetailServlet.java dòng 33 --%>                              <a class="fnb-ticket__more" href="${fn:escapeXml(detailHref)}"><fmt:message key="chef.details"/><%-- VI: Chi tiết --%></a>
                            </div>
                          </article>
                        </c:if>
                      </c:forEach>
                    </div>
                  </c:forTokens>
                </div>
              </section>

              <%-- Nhu cầu theo bữa --%>
              <section class="fnb-box fnb-demand" id="demand"><%-- Bảng nhu cầu theo bữa (#demand) --%>
                <h2 class="fnb-box__title"><fmt:message key="chef.demand.title"/><%-- VI: Nhu cầu theo bữa --%></h2>
                <p class="fnb-box__hint"><fmt:message key="chef.demand.hint"/><%-- VI: Số suất cần nấu cho từng bữa và số đơn đang ở mỗi bước. --%></p>
                <div class="fnb-tablewrap"><%-- Khung bảng cuộn ngang --%>
                  <table class="fnb-table"><%-- Bảng --%>
                    <thead><%-- Đầu bảng --%>
                      <tr><%-- Hàng tiêu đề --%>
                        <th scope="col"><fmt:message key="chef.demand.service"/><%-- VI: Bữa --%></th>
                        <th scope="col" class="is-num"><fmt:message key="chef.demand.covers"/><%-- VI: Suất --%></th>
                        <th scope="col" class="is-num"><fmt:message key="chef.col.ordered"/><%-- VI: Chờ làm --%></th>
                        <th scope="col" class="is-num"><fmt:message key="chef.col.preparing"/><%-- VI: Đang nấu --%></th>
                        <th scope="col" class="is-num"><fmt:message key="chef.col.ready-for-delivery"/><%-- VI: Sẵn sàng giao --%></th>
                        <th scope="col" class="is-num"><fmt:message key="chef.col.delivered"/><%-- VI: Đã mang tới --%></th>
                        <th scope="col"><fmt:message key="chef.demand.dishes"/><%-- VI: Món trong ngày --%></th>
                      </tr>
                    </thead>
                    <tbody><%-- Thân bảng --%>
                      <c:forEach var="summary" items="${dashboard.summaries}"><%-- Lặp qua từng bữa --%>
                        <tr class="${summary.covers == 0 ? 'is-zero' : ''}"><%-- Một hàng; 0 suất thì mờ --%>
                          <th scope="row"><c:choose><c:when test="${summary.label == 'À-la-carte'}"><fmt:message key="chef.svc.extra"/><%-- VI: Món gọi thêm --%></c:when><c:otherwise><c:out value="${gh:meal(summary.label, L)}"/></c:otherwise></c:choose></th>
                          <td class="is-num"><b><c:out value="${summary.covers}"/></b></td><%-- Tổng suất --%>
                          <td class="is-num"><c:out value="${summary.ordered == 0 ? '–' : summary.ordered}"/></td><%-- Số Đã đặt (0 hiện –) --%>
                          <td class="is-num"><c:out value="${summary.preparing == 0 ? '–' : summary.preparing}"/></td><%-- Số Đang chuẩn bị --%>
                          <td class="is-num"><c:out value="${summary.ready == 0 ? '–' : summary.ready}"/></td><%-- Số Sẵn sàng --%>
                          <td class="is-num"><c:out value="${summary.delivered == 0 ? '–' : summary.delivered}"/></td><%-- Số Đã mang tới --%>
                          <td><%-- Cột món cần chuẩn bị --%>
                            <c:choose><%-- Chọn: --%>
                              <c:when test="${empty summary.dishes}"><span class="fnb-muted"><fmt:message key="chef.demand.none"/><%-- VI: Không có đơn --%></span></c:when>
                              <c:otherwise><%-- Có món: --%>
                                <ul class="fnb-dishchips"><%-- …danh sách chip --%>
                                  <c:forEach var="dish" items="${summary.dishes}"><li><c:out value="${gh:dish(dish.itemName, L)}"/> <b>×<c:out value="${dish.quantity}"/></b></li></c:forEach><%-- …"Tên món ×N" --%>
                                </ul>
                              </c:otherwise>
                            </c:choose>
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>
              </section>
            </c:otherwise>
          </c:choose>
          </div>
          <p class="fnb-privacy"><span aria-hidden="true">🔒</span> <fmt:message key="chef.privacy"/><%-- VI: Màn bếp chỉ hiện dị ứng thực phẩm và chế độ ăn. Không bao giờ hiện tên khách hay tiền sử bệnh. --%></p>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<script src="${ctx}/js/fnb-chef.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb-chef.js: gửi nút trạng thái ở nền, tự làm mới, ẩn đơn đã giao --%>
<script src="${ctx}/js/fnb-filter.js?v=${fnbAssetVersion}-f1"></script><%-- Nạp fnb-filter.js: tìm & lọc phiếu --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script><%-- Nạp bộ dịch khung nhân viên (Module 1) --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script><%-- Nạp bộ dịch Admin --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script><%-- Nạp bộ dịch chung --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
