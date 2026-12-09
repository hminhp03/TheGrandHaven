<%--
  meal-order-detail.jsp — Figma 38 "Meal Order Details"
  Module 4 · UC17, UC18, UC20 · Actor: Chef · Nguyễn Đức Cảnh
  Dữ liệu: "order" (KitchenOrderCard), "canCook", "canDeliver", "seesHealth", "fnbFlash", "fnbError", "blockingError".
  Khác Figma theo tài liệu chung: không hiện tên khách (UC17, BR-03); không có bước "Accepted"
  (trạng thái theo CK_daily_meal_status). ?date= chỉ dùng để quay lại đúng ngày trên bảng bếp.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: HTML, UTF-8 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp JSTL core (c:) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions (fn:) --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4 (gh:) --%>
<%-- Ngôn ngữ EN / VIE: FnbGuard đặt fnbLang theo ?lang= hoặc cookie gh_lang (nút EN/VIE trên thanh trên cùng) --%>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}"><%-- Thẻ html, lang theo fnbLang --%>
<head><%-- Phần đầu --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf --%>
  <title><fmt:message key="chef.order.pageTitle"/><%-- VI: Chi tiết đơn ăn --%> · The Grand Haven</title>
</head><%-- Hết phần đầu --%>
<body class="fnb-page"><%-- Thân trang --%>
<div class="fnb-staff"><%-- Khung màn nhân viên --%>
  <c:set var="fnbNav" value="queue"/><%-- Mục menu đang chọn = queue --%>
  <%@ include file="_staff-sidebar.jspf" %><%-- Chèn menu trái --%>

  <div class="fnb-work"><%-- Vùng làm việc --%>
    <fmt:message var="fnbCrumb" key="chef.order.pageTitle"/><%-- Đọc tiêu đề trang vào biến fnbCrumb cho thanh trên --%>
    <%@ include file="_staff-topbar.jspf" %><%-- Chèn thanh trên --%>

    <div class="fnb-content"><%-- Vùng nội dung --%>
      <c:url var="backHref" value="/fnb/chef/dashboard"><c:if test="${not empty fnbDay}"><c:param name="date" value="${fnbDay}"/></c:if></c:url><%-- Địa chỉ nút Quay lại bảng bếp (kèm ngày đang xem) --%>
      <c:url var="fnbRefreshHref" value="/fnb/chef/order"><c:if test="${not empty param.ref}"><c:param name="ref" value="${param.ref}"/></c:if><c:if test="${not empty param.date}"><c:param name="date" value="${param.date}"/></c:if></c:url><%-- Địa chỉ nút Làm mới chính trang này (kèm ref, date) --%>
      <div class="fnb-pagehead fnb-pagehead--tight"><%-- Đầu trang --%>
        <%-- [ĐIỀU HƯỚNG] LINK "Quay lại" (chef.order.back)
             → Đích            : GET /fnb/chef/dashboard?date=<ngày>#queue (c:url backHref, dòng 30)
             → Servlet xử lý   : MealPrepDashboardServlet.java doGet() dòng 60 để dựng lại bảng bếp
             → Trang hiển thị : chef-dashboard.jsp
             → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/dashboard?date=<ngày>#queue ; F12
                 > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                 "Servlet xử lý" ở trên. --%>
<%-- QuayLaiHangDoi-1 → MealPrepDashboardServlet.java dòng 32 --%>        <a class="fnb-backlink" href="${fn:escapeXml(backHref)}#queue"><span aria-hidden="true">←</span> <fmt:message key="chef.order.back"/><%-- VI: Quay lại hàng đợi --%></a>
        <%-- [ĐIỀU HƯỚNG] LINK "Làm mới" (chef.refresh)
             → Đích            : GET /fnb/chef/order?ref=<mã đơn>&date=<ngày> (tải lại chính trang này)
             → Servlet xử lý   : MealOrderDetailServlet.java doGet() dòng 60 để đọc mã đơn và hiện trang chi tiết
             → Trang hiển thị : meal-order-detail.jsp (MealOrderDetailServlet.java forward dòng 25 để mở trang chi
                 tiết một đơn)
             → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/chef/order?ref=<mã đơn>&date=<ngày> ;
                 F12 > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                 "Servlet xử lý" ở trên. --%>
<%-- LamMoiChiTiet-1 → MealOrderDetailServlet.java dòng 33 --%>        <a class="fnb-refresh" href="${fn:escapeXml(fnbRefreshHref)}" data-fnb-refresh><fmt:message key="chef.refresh"/><%-- VI: Làm mới --%></a>
      </div>
      <div class="fnb-kicker"><fmt:message key="chef.kicker"/><%-- VI: Chef / F&B Staff · Điều phối bếp --%></div>

      <c:choose><%-- Chọn: --%>
        <c:when test="${empty order}"><%-- Không tìm thấy đơn (M4-009) hoặc lỗi --%>
          <h1 class="fnb-h1"><fmt:message key="chef.order.pageTitle"/><%-- VI: Chi tiết đơn ăn --%></h1>
          <c:if test="${not empty fnbError}"><div class="fnb-flash fnb-flash--error" role="alert"><c:out value="${fnbError}"/></div></c:if><%-- Có lỗi thì hiện hộp đỏ --%>
          <div class="fnb-box"><p class="fnb-box__empty"><c:choose><c:when test="${empty blockingError}"><fmt:message key="chef.order.notFound"/><%-- VI: Không tìm thấy đơn. --%></c:when><c:otherwise><c:out value="${blockingError}"/></c:otherwise></c:choose></p></div>
        </c:when>
        <c:otherwise><%-- Có đơn: --%>
          <c:set var="statusKey" value="${fn:toLowerCase(fn:replace(order.status, ' ', '-'))}"/><%-- Khoá trạng thái (vd. ready-for-delivery) để chọn màu nhãn --%>
          <div class="fnb-orderhead"><%-- Đầu đơn (fnb-chef.js thay phần này sau khi đổi trạng thái) --%>
            <h1 class="fnb-h1"><fmt:message key="chef.order.title"><fmt:param value="${order.orderCode}"/></fmt:message></h1><%-- "Đơn MO-12" --%>
            <span class="fnb-pill fnb-pill--lg fnb-pill--${fn:escapeXml(statusKey)}"><fmt:message key="chef.step.${statusKey}"/><%-- VI: Đã đặt | Đang nấu | Sẵn sàng giao | Đã mang tới | Đã huỷ | Khách trả lại --%></span>
          </div>
          <ul class="fnb-facts"><%-- Các thông tin: villa, bữa, giờ, số suất (không tên khách) --%>
            <li><span><fmt:message key="chef.villa"/><%-- VI: Villa --%></span><b><c:out value="${order.villaNumber}"/></b></li>
            <li><span><fmt:message key="chef.order.service"/><%-- VI: Bữa --%></span><b><c:choose><c:when test="${order.serviceLabel == 'À-la-carte'}"><fmt:message key="chef.svc.extra"/><%-- VI: Món gọi thêm --%></c:when><c:otherwise><c:out value="${gh:meal(order.serviceLabel, L)}"/></c:otherwise></c:choose></b></li>
            <li><span><fmt:message key="chef.order.serveAt"/><%-- VI: Giờ phục vụ --%></span><b><c:out value="${order.timeLabel}"/></b></li>
            <li><span><fmt:message key="chef.order.servingsLabel"/><%-- VI: Số suất --%></span><b><c:out value="${order.servings}"/></b></li>
            <li><span><fmt:message key="chef.order.type"/><%-- VI: Loại --%></span><b><fmt:message key="${order.packageIncluded ? 'chef.order.package' : 'chef.order.extra'}"/></b></li>
          </ul>

          <c:if test="${not empty fnbFlash}"><div class="fnb-flash fnb-flash--ok" role="status"><c:out value="${fnbFlash}"/></div></c:if><%-- Flash thành công --%>
          <c:if test="${not empty fnbError}"><div class="fnb-flash fnb-flash--error" role="alert"><c:out value="${fnbError}"/></div></c:if><%-- Flash lỗi --%>

          <%-- Tiến trình chế biến + nút sang bước tiếp theo --%>
          <section class="fnb-box fnb-flow"><%-- Khung thanh tiến trình (fnb-chef.js updateDetail dòng 216 thay phần này) --%>
            <h2 class="fnb-box__title"><fmt:message key="chef.order.flow"/><%-- VI: Tiến trình chế biến --%></h2>
            <ol class="fnb-stepper-line"><%-- Thanh các bước --%>
              <c:forEach var="step" items="${order.steps}" varStatus="st"><%-- Lặp qua các bước: Đã đặt → Đang chuẩn bị → Sẵn sàng → Đã mang tới --%>
                <li class="${step.done ? 'is-done' : ''} ${step.current ? 'is-current' : ''}"><%-- Bước đã xong is-done, bước hiện tại is-current --%>
                  <span class="fnb-stepper-line__dot"><c:out value="${step.done ? '✓' : st.count}"/></span><%-- Chấm: ✓ hoặc số thứ tự --%>
                  <span class="fnb-stepper-line__label"><fmt:message key="chef.step.${fn:toLowerCase(fn:replace(step.label, ' ', '-'))}"/></span><%-- Tên bước đã dịch --%>
                  <c:if test="${step.current}"><small><fmt:message key="chef.order.now"/><%-- VI: Hiện tại --%></small></c:if>
                </li>
              </c:forEach>
            </ol>
            <c:choose><%-- Chọn: --%>
              <c:when test="${empty order.nextStatus}"><%-- Không còn bước tiếp (đã giao / đã trả lại) --%>
                <p class="fnb-flow__done"><span aria-hidden="true">✓</span> <fmt:message key="chef.order.finished"/><%-- VI: Đơn này đã được mang tới villa. Không cần thao tác thêm. --%></p>
              </c:when>
              <c:otherwise><%-- Còn bước tiếp: --%>
                <%-- Chef: bắt đầu nấu / nấu xong; F&B Staff: đã mang tới villa. Không có quyền thì nút mờ đi --%>
                <c:set var="nextKey" value="${fn:toLowerCase(fn:replace(order.nextStatus, ' ', '-'))}"/><%-- Khoá bước tiếp --%>
                <c:set var="stepOwner" value="${order.nextStatus == 'Delivered' ? 'deliver' : 'cook'}"/><%-- Bước của ai: giao (F&B Staff) hay nấu (Chef) --%>
                <c:set var="stepAllowed" value="${stepOwner == 'deliver' ? canDeliver : canCook}"/><%-- Vai trò hiện tại được làm không --%>
                <div class="fnb-flow__action ${stepAllowed ? '' : 'is-locked'}"><%-- Khung nút; không được làm thì mờ --%>
                  <p><fmt:message key="chef.order.nextStep"/><%-- VI: Bước tiếp theo: --%> <b><fmt:message key="chef.step.${nextKey}"/><%-- VI: Đã đặt | Đang nấu | Sẵn sàng giao | Đã mang tới | Đã huỷ | Khách trả lại --%></b><br>
                    <span class="fnb-muted"><fmt:message key="chef.next.${nextKey}.hint"/><%-- VI: Bấm khi bếp bắt đầu nấu đơn này. | Chef bấm khi món đã nấu xong, sẵn sàng mang ra khỏi bếp. | F&B Staff bấm sau khi đã mang món tới villa và giao tận tay khách. --%></span></p>
                  <c:choose><%-- Chọn: --%>
                    <c:when test="${stepAllowed}"><%-- Được làm → form đổi trạng thái --%>
                      <%-- [ĐIỀU HƯỚNG] FORM đổi trạng thái đơn — POST /fnb/chef/order-status
                           → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để kiểm tra rồi
                               đổi trạng thái đơn
                           → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java dòng 126 để quay về bảng
                               bếp hoặc trang chi tiết) tới target
                               tính ở dòng 94:
                                               returnTo=dashboard → /fnb/chef/dashboard?date=...  |  ngược lại
                                                   → /fnb/chef/order?ref=<mã đơn> (meal-order-detail.jsp)
                           → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST
                               /fnb/chef/order-status Status 302, Response Headers > Location = trang kế tiếp (ghi
                               ở dòng "Thành công / Lưu xong / Sau khi đổi" ở trên), rồi GET Status 200. Nếu lỗi
                               nghiệp vụ thì KHÔNG có 302: ở lại trang, POST trả 4xx. --%>
<%-- TrangThaiChiTiet-2 → fnb-chef.js dòng 319 | Dòng này: form đổi trạng thái ở trang chi tiết, gửi POST /fnb/chef/order-status --%>                      <form method="post" action="${ctx}/fnb/chef/order-status" data-chef-action data-confirm="<fmt:message key='chef.confirm.${nextKey}'/>">
                      <%-- 2 đổi trạng thái: form ở trang chi tiết gửi lệnh chuyển đơn sang bước tiếp (POST)
                           fnb-chef.js hỏi Hủy / Xác nhận rồi gửi bằng fetch
                           → 3: UpdateMealOrderStatusServlet.java dòng 38 (@WebServlet) để Tomcat chọn đúng
                               servlet nhận lệnh đổi trạng thái → 4: doPost dòng 72 để kiểm tra rồi đổi trạng thái
                               đơn --%>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><%-- Ô ẩn mã chống giả mạo --%>
                        <input type="hidden" name="ref" value="${fn:escapeXml(order.orderCode)}"><%-- Ô ẩn mã đơn --%>
                        <input type="hidden" name="next" value="${fn:escapeXml(order.nextStatus)}"><%-- Ô ẩn trạng thái đích --%>
                        <input type="hidden" name="returnTo" value="detail"><%-- Ô ẩn: đổi xong quay lại trang chi tiết --%>
                        <%-- [ĐIỀU HƯỚNG] NÚT chuyển bước kế tiếp — submit form phía trên
                             → Đích            : POST /fnb/chef/order-status
                             → Servlet xử lý   : UpdateMealOrderStatusServlet.java doPost() dòng 72 để kiểm tra rồi
                                 đổi trạng thái đơn
                             → Sau khi đổi      : redirect (UpdateMealOrderStatusServlet.java dòng 126 để quay về
                                 bảng bếp hoặc trang chi tiết) tới target
                                 tính ở dòng 94:
                                                 returnTo=dashboard → /fnb/chef/dashboard?date=...  |  ngược lại
                                                     → /fnb/chef/order?ref=<mã đơn> (meal-order-detail.jsp)
                             → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST
                                 /fnb/chef/order-status Status 302, Response Headers > Location = trang kế tiếp
                                 (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở trên), rồi GET Status 200. Nếu
                                 lỗi nghiệp vụ thì KHÔNG có 302: ở lại trang, POST trả 4xx. --%>
<%-- TrangThaiChiTiet-1 → dòng 114 --%>                        <button type="submit" class="fnb-staffbtn fnb-staffbtn--lg"><fmt:message key="chef.action.${nextKey}"/><%-- VI: Bắt đầu nấu | Đã nấu xong | Đã mang tới villa | Khách trả lại --%> <span aria-hidden="true">→</span></button>
                        <%-- 1 đổi trạng thái: nút submit lớn chuyển đơn sang bước tiếp
                             fnb-chef.js bắt submit, hỏi xác nhận rồi gửi bằng fetch
                             → 2: meal-order-detail.jsp dòng 114 để gửi lệnh đổi trạng thái --%>
                      </form>
                    </c:when>
                    <c:otherwise><%-- Không được làm → nút mờ --%>
                      <div class="fnb-ticket__locked"><%-- Biểu tượng khoá + lý do --%>
<%-- NutKhoaChiTiet-1 → hết (nút khoá) --%>                        <button type="button" class="fnb-staffbtn fnb-staffbtn--lg" disabled aria-disabled="true"><fmt:message key="chef.action.${nextKey}"/><%-- VI: Bắt đầu nấu | Đã nấu xong | Đã mang tới villa | Khách trả lại --%> <span aria-hidden="true">→</span></button>
                        <small><span aria-hidden="true">🔒</span> <fmt:message key="chef.lock.${stepOwner}"/><%-- VI: Chỉ Chef được cập nhật bước này | Chỉ F&B Staff được cập nhật bước này --%></small>
                      </div>
                    </c:otherwise>
                  </c:choose>
                </div>
              </c:otherwise>
            </c:choose>
            <p class="fnb-tiny fnb-muted"><fmt:message key="chef.order.audit"/><%-- VI: Mỗi lần đổi trạng thái đều được ghi lại thời gian và tài khoản nhân viên trong nhật ký audit. --%></p>
          </section>

          <div class="fnb-panels"><%-- Hàng 2 khung --%>
            <section class="fnb-box"><%-- Khung danh sách món --%>
              <h2 class="fnb-box__title"><fmt:message key="chef.order.dishes"/><%-- VI: Món cần chuẩn bị --%></h2>
              <table class="fnb-table"><%-- Bảng món --%>
                <thead><tr><th scope="col"><fmt:message key="chef.order.dish"/><%-- VI: Món --%></th><th scope="col" class="is-num"><fmt:message key="chef.order.qty"/><%-- VI: SL --%></th></tr></thead>
                <tbody><%-- Thân bảng --%>
                  <c:forEach var="line" items="${order.lines}"><%-- Lặp qua món --%>
                    <tr><td><c:out value="${gh:dish(line.itemName, L)}"/></td><td class="is-num"><b><c:out value="${line.quantity}"/></b></td></tr><%-- Tên món đã dịch + số lượng --%>
                  </c:forEach>
                </tbody>
              </table>
              <c:if test="${not empty order.specialInstructions}"><%-- Có ghi chú thì… --%>
                <div class="fnb-callout"><%-- …khung ghi chú --%>
                  <b><fmt:message key="chef.note"/><%-- VI: Ghi chú đặc biệt --%></b>
                  <p><c:out value="${order.specialInstructions}"/></p><%-- …nội dung ghi chú --%>
                </div>
              </c:if>
            </section>

            <section class="fnb-box"><%-- Khung dị ứng / chế độ ăn --%>
              <h2 class="fnb-box__title"><fmt:message key="chef.order.safety"/><%-- VI: An toàn thực phẩm --%></h2>
              <c:set var="fnbCard" value="${order}"/><%-- Truyền đơn cho file cờ --%>
              <%@ include file="_chef-flags.jspf" %><%-- Chèn cờ dị ứng / chế độ ăn (chỉ khi được xem sức khoẻ, UC20) --%>
              <p class="fnb-privacy fnb-privacy--inline"><span aria-hidden="true">🔒</span> <fmt:message key="chef.privacy"/><%-- VI: Màn bếp chỉ hiện dị ứng thực phẩm và chế độ ăn. Không bao giờ hiện tên khách hay tiền sử bệnh. --%></p>
            </section>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<script src="${ctx}/js/fnb-chef.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb-chef.js (gửi nút ở nền, cập nhật thanh tiến trình tại chỗ) --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
