<%--
  meal-order-confirmation.jsp — Figma 25 "Meal Order Confirmation" · [LUỒNG XÁC NHẬN MÓN · 12] (tiếp theo → HẾT,
      trang meal-order-confirmation.jsp hiện ra) ← PreselectMealServlet.java dòng 348 forward tới trang này sau khi bấm
      "Xác nhận món trong ngày"
  Module 4 · UC16, UC19 · Actor: Guest · Nguyễn Đức Cảnh
  Dữ liệu: request "plan" (DayPlanResponse), "fnbFlash", "blockingError", "fnbLang".
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: xuất HTML, mã hoá UTF-8 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp JSTL core, tiền tố c: --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt (fmt:message đọc fnb_en/vi.properties) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions (fn:escapeXml chống chèn mã) --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4 tiền tố gh: (WEB-INF/fnb.tld → FnbI18nUtil) --%>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}" class="fnb-guest-root"><%-- Thẻ html, lang theo fnbLang do servlet đặt --%>
<head><%-- Phần đầu trang --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf: meta, CSS chung, biến ctx và L --%>
  <title><fmt:message key="page.confirm.docTitle"/><%-- VI: Bữa ăn trong ngày --%> · The Grand Haven</title>
  <link rel="stylesheet" href="${ctx}/css/fnb-lock.css?v=${fnbAssetVersion}-l1"><%-- Nạp CSS thanh khoá 5 phút --%>
</head><%-- Hết phần đầu --%>
<body class="fnb-page fnb-guest"><%-- Thân trang khách --%>
<c:set var="fnbStep" value="confirm"/><%-- Bước hiện tại = confirm (thanh bước đánh dấu "Xác nhận") --%>
<%@ include file="_guest-header.jspf" %><%-- Chèn header khách --%>
<%-- [HIỆU ỨNG #1] : Dây thừng + kẹp gỗ + ảnh polaroid đung đưa
     TỪ KHÓA TÌM: dây thừng, dây kẹp, kẹp gỗ, ảnh treo, ảnh đung đưa, polaroid, fnb-rope, fnb-hang, fnb-swing, fnb-sway
     THẤY GÌ: hai sợi dây thừng ở lề TRÁI và PHẢI, trên dây có ảnh viền trắng (như ảnh polaroid) kẹp bằng kẹp gỗ;
         ảnh thả xuống lắc mạnh rồi đung đưa nhẹ mãi. Chỉ hiện khi màn hình rộng từ 1648px trở lên.
     DÒNG DƯỚI = include file _guest-gallery.jspf (cùng thư mục) — file đó chứa: (1) kho ảnh ẩn .fnb-gallery-pool,
         (2) hai khung dây .fnb-gallery--left / --right, mỗi khung có <span class="fnb-rope"> là sợi dây.
     ẢNH + KẸP GỖ do JS tạo khi chạy: web/js/fnb.js hàm buildGallery (tìm "function buildGallery") — xáo ảnh, tạo
         .fnb-hang (kẹp .fnb-hang__peg + khung .fnb-hang__card), gắn vào dây.
     CHUYỂN ĐỘNG nằm ở web/css/fnb.css: .fnb-hang.is-in { animation: fnb-swing 1,6s } (rơi xuống + lắc giảm dần) rồi
         .fnb-hang.is-in .fnb-hang__card { animation: fnb-sway 7s infinite alternate } (đung đưa liên tục, điểm xoay ở
         chỗ kẹp). Tìm "HIỆU ỨNG #1" trong fnb.css.
     LIÊN QUAN: #2 = kéo màn hình xuống thì dây dài ra, ảnh hiện tới đó (fnb.js revealGallery). --%>
<%@ include file="_guest-gallery.jspf" %><%-- Chèn dây ảnh polaroid (hiệu ứng #1) --%>

<c:set var="hasMeals" value="${not empty plan and plan.packageServings > 0}"/><%-- hasMeals = ngày này đã có món trong gói (plan.packageServings > 0) --%>
<c:set var="fnbPageKey" value="${hasMeals ? 'confirm' : 'confirmEmpty'}"/><%-- Chọn chữ của đoạn mở đầu: đã xác nhận / chưa có món --%>
<%@ include file="_guest-intro.jspf" %><%-- Chèn đoạn mở đầu --%>

<main class="fnb-main" id="fnb-content" data-fnb-view="confirm"><%-- Vùng nội dung chính; data-fnb-view=confirm để fnb.js biết đang ở màn Đã xác nhận --%>
  <div class="fnb-wrap"><%-- Khung căn giữa --%>
    <c:choose><%-- Chọn: --%>
      <c:when test="${empty plan}"><%-- Không có plan (chưa nhận phòng) --%>
        <div class="fnb-card fnb-blank"><%-- Thẻ thông báo chưa mở --%>
          <p class="fnb-blank__script"><fmt:message key="blank.script"/><%-- VI: Chúng tôi mong được đón tiếp bạn. --%></p>
          <h2 class="fnb-card__title"><fmt:message key="blank.dining"/><%-- VI: Ẩm thực sẽ mở khi bạn đã nhận phòng --%></h2>
          <p class="fnb-muted"><c:out value="${empty blockingError ? '' : blockingError}"/><c:if test="${empty blockingError}"><fmt:message key="error.M4-003"/><%-- VI: Bạn không có kỳ lưu trú đang diễn ra vào ngày này. --%></c:if></p>
        </div>
      </c:when>
      <c:otherwise><%-- Có plan: --%>
        <%-- Hàng chọn ngày: xem ngày khác hoặc đặt tiếp cho hôm sau ngay từ màn đã xác nhận --%>
        <%@ include file="_guest-days.jspf" %><%-- Chèn hàng 7 ô ngày + nút tuần --%>

        <c:if test="${not empty fnbFlash}"><%-- Có thông báo flash ("Bữa ăn của bạn đã được xác nhận", PreselectMealServlet dòng 204) thì… --%>
          <div class="fnb-alert fnb-alert--ok" role="status"><span class="fnb-alert__icon">✓</span><%-- …hiện hộp xanh --%>
            <div><strong><c:out value="${fnbFlash}"/></strong><fmt:message key="confirm.flashBody"/><%-- VI: Bếp đã nhìn thấy lựa chọn của bạn. Bạn vẫn có thể đổi đến giờ chốt của từng bữa. --%></div>
          </div>
        </c:if>

        <div class="fnb-grid"><%-- Lưới 2 cột --%>
          <div class="fnb-stack"><%-- Cột trái --%>
            <section class="fnb-card fnb-confirm"><%-- Thẻ danh sách bữa đã xác nhận --%>
              <div class="fnb-confirm__head"><%-- Đầu thẻ --%>
                <div>
                  <div class="fnb-eyebrow"><fmt:message key="confirm.dailyTable"/><%-- VI: Bàn ăn trong ngày --%></div>
                  <h2 class="fnb-plan__title"><c:out value="${gh:longDate(plan.date, L)}"/></h2><%-- Ngày dài đã dịch --%>
                  <p class="fnb-muted fnb-small" style="margin:4px 0 0"><fmt:message key="common.villa"/><%-- VI: Biệt thự --%> <c:out value="${plan.stay.villaNumber}"/> · <fmt:message key="confirm.packageMeals"/><%-- VI: Bữa trong gói --%>: <c:out value="${gh:mealPlan(plan.stay.includedMealPlan, L)}"/></p>
                  <%-- [HIỆU ỨNG #13] CHẤM XANH NHẤP NHÁY "Tình trạng món tự cập nhật" (fnb-track__pulse, keyframes fnbLive trong fnb.css) — báo cho khách biết trang tự cập nhật, không cần F5. --%><c:if test="${hasMeals}"><p class="fnb-track__live"><span class="fnb-track__pulse" aria-hidden="true"></span><fmt:message key="track.live"/><%-- VI: Tình trạng món tự cập nhật khi bếp chuyển bước --%></p></c:if>
                </div>
                <span class="fnb-chip ${hasMeals ? 'fnb-chip--ok' : ''}"><fmt:message key="${hasMeals ? 'confirm.confirmed' : 'confirm.nothing'}"/></span><%-- Nhãn "Đã xác nhận" / "Chưa có món" --%>
              </div>

              <c:forEach var="meal" items="${plan.meals}"><%-- Lặp qua 3 bữa --%>
                <c:if test="${meal.hasOrder}"><%-- Chỉ hiện bữa đã có đơn --%>
                  <c:choose><%-- Chọn nhà hàng và ảnh: --%>
                    <c:when test="${meal.mealKey == 'BREAKFAST'}"><c:set var="venue" value="The Veranda"/><c:set var="photo" value="node-1461.png"/></c:when><%-- Sáng: The Veranda --%>
                    <c:when test="${meal.mealKey == 'LUNCH'}"><c:set var="venue" value="The Veranda"/><c:set var="photo" value="node-1243.png"/></c:when><%-- Trưa: The Veranda --%>
                    <c:otherwise><c:set var="venue" value="Ember"/><c:set var="photo" value="node-1514.png"/></c:otherwise><%-- Tối: Ember --%>
                  </c:choose>
                  <article class="fnb-confirm__meal"><%-- Khung một bữa đã đặt --%>
                    <img class="fnb-confirm__photo" src="${ctx}/images/${fn:escapeXml(photo)}" alt="${fn:escapeXml(venue)}" loading="lazy"><%-- Ảnh nhà hàng --%>
                    <div class="fnb-confirm__body"><%-- Phần chữ --%>
                      <div class="fnb-confirm__top"><%-- Hàng trên --%>
                        <div>
                          <div class="fnb-eyebrow"><c:out value="${gh:meal(meal.mealKey, L)}"/> · <c:out value="${gh:time(meal.serveTime, L)}"/></div><%-- Tên bữa · giờ phục vụ --%>
                          <h3 class="fnb-confirm__venue"><c:out value="${venue}"/></h3><%-- Tên nhà hàng --%>
                        </div>
                        <span class="fnb-status" data-status-of="${fn:escapeXml(meal.orderCode)}"><c:out value="${meal.orderCode}"/> · <c:out value="${gh:status(meal.status, L)}"/></span>
                        <%-- Mã đơn và trạng thái của bữa; data-status-of để fnb.js đổi trạng thái tại chỗ khi bếp cập
                               nhật --%>
                      </div>
                      <c:set var="trackCode" value="${meal.orderCode}"/><c:set var="trackStatus" value="${meal.status}"/><%-- Truyền mã đơn và trạng thái cho thanh theo dõi --%>

                      <%-- Hiệu ứng #13: thanh trạng thái đơn (Đã đặt → Đang chuẩn bị → Sẵn sàng → Đã mang tới)
                           HTML ở _guest-track.jspf (dòng dưới); fnb.js refreshStatus tự cập nhật, CSS fnb-track --%>
                      <%@ include file="_guest-track.jspf" %><%-- Chèn thanh theo dõi đơn (Đã đặt → Đang nấu → Sẵn sàng → Đã mang tới) --%>
                      <div class="fnb-confirm__lines"><%-- Danh sách món của đơn --%>
                        <c:forEach var="line" items="${meal.lines}"><%-- Lặp qua từng món --%>
                          <div class="fnb-confirm__line"><%-- Một dòng món --%>
                            <div class="fnb-confirm__name"><span><c:out value="${gh:dish(line.itemName, L)}"/> <i>× <c:out value="${line.quantity}"/></i></span><span class="fnb-ok"><fmt:message key="common.included"/><%-- VI: Đã bao gồm --%></span></div>
                            <div class="fnb-tags"><%-- Nhãn chế độ ăn --%>
                              <c:set var="tagSrc" value="${line.tagCodes}"/><%@ include file="_diet-tags.jspf" %><%-- Chèn nhãn VG/DF/GF --%>
                              <c:if test="${not empty line.containsLabel}"><span class="fnb-contains"><fmt:message key="common.contains"/><%-- VI: Có chứa --%> <c:out value="${gh:allergens(line.containsLabel, L)}"/></span></c:if>
                            </div>
                          </div>
                        </c:forEach>
                        <c:if test="${not empty meal.specialInstructions}"><%-- Có ghi chú thì hiện ghi chú --%>
                          <div class="fnb-confirm__line"><div class="fnb-confirm__name"><span><fmt:message key="ms.noteLabel"/><%-- VI: Ghi chú cho bếp --%></span></div><p class="fnb-muted fnb-small" style="margin:4px 0 0"><c:out value="${meal.specialInstructions}"/></p></div>
                        </c:if>
                      </div>
                      <%-- 5 phút sau khi đặt thì khoá chỉnh sửa (KitchenCutoffUtil.lockAt); đơn cũ chưa có giờ đặt → giữ dòng hạn đổi món --%>
                      <c:choose><%-- Chọn: --%>
                        <c:when test="${meal.lockedByWindow and not empty meal.orderedAt}"><%-- Bữa vừa đặt, còn trong 5 phút sửa thì… --%>
                          <c:set var="lockBtn" value="${true}"/><%-- …cho hiện nút "Chỉnh sửa món" --%>
                          <%@ include file="_edit-lock.jspf" %><%-- …chèn thanh khoá (_edit-lock.jspf) --%>
                        </c:when>
                        <c:otherwise><%-- Còn lại: --%>
                          <p class="fnb-note"><fmt:message key="confirm.mealFoot"><fmt:param value="${meal.servingsSelected}"/><fmt:param value="${fn:escapeXml(gh:dateTime(meal.lockAt, L))}"/></fmt:message></p><%-- …"N suất · …" --%>
                        </c:otherwise>
                      </c:choose>
                    </div>
                  </article>
                </c:if>
              </c:forEach>
              <c:if test="${not hasMeals}"><%-- Ngày chưa có món thì… --%>
                <%-- [ĐIỀU HƯỚNG] LINK "Chọn món" khi ngày chưa có món nào (confirm.chooseMeals)
                     → Đích            : GET /fnb/meals?date=<ngày>&edit=1 (edit=1 → luôn hiện lại trang chọn món,
                         không nhảy sang bản tóm tắt)
                     → Servlet xử lý   : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc trang
                         xác nhận
                     → Trang hiển thị : meal-selection.jsp (VIEW_SELECTION dòng 64, forward dòng 284)
                     → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/meals?date=<ngày>&edit=1 ; F12
                         > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo
                         dòng "Servlet xử lý" ở trên. --%>
<%-- ChonMon-1 → fnb.js dòng 1158 --%>                <p class="fnb-empty"><fmt:message key="confirm.noMeals"/><%-- VI: Bạn chưa chọn bữa nào trong gói cho ngày này. --%> <a class="fnb-arrowlink" href="${ctx}/fnb/meals?date=${fn:escapeXml(plan.isoDate)}&amp;edit=1"><fmt:message key="confirm.chooseMeals"/><%-- VI: Chọn món --%></a></p>
              </c:if>
            </section>

            <section class="fnb-card"><%-- Thẻ món gọi thêm --%>
              <div class="fnb-confirm__head"><%-- Đầu thẻ --%>
                <div>
                  <div class="fnb-eyebrow"><fmt:message key="confirm.outside"/><%-- VI: Ngoài gói --%></div>
                  <h2 class="fnb-side-title" style="margin:6px 0 0"><fmt:message key="confirm.extrasTitle"/><%-- VI: Món gọi thêm --%></h2>
                </div>
                <span class="fnb-chip"><fmt:message key="confirm.charged"/><%-- VI: Tính vào biệt thự --%></span>
              </div>
              <c:forEach var="extra" items="${plan.extras}"><%-- Lặp qua các đơn gọi thêm --%>
                <div class="fnb-extra"><%-- Một đơn gọi thêm --%>
                  <p class="fnb-extra__meta"><c:out value="${extra.orderCode}"/> · <c:out value="${gh:meal(extra.serveWithKey, L)}"/> <c:out value="${gh:clock(extra.serveAt, L)}"/> · <span data-status-of="${fn:escapeXml(extra.orderCode)}"><c:out value="${gh:status(extra.status, L)}"/></span></p><%-- Mã đơn · đi kèm bữa · giờ đặt --%>
                  <c:set var="trackCode" value="${extra.orderCode}"/><c:set var="trackStatus" value="${extra.status}"/><%-- Truyền mã và trạng thái cho thanh theo dõi --%>

                  <%-- Hiệu ứng #13: thanh trạng thái đơn (Đã đặt → Đang chuẩn bị → Sẵn sàng → Đã mang tới)
                       HTML ở _guest-track.jspf (dòng dưới); fnb.js refreshStatus tự cập nhật, CSS fnb-track --%>
                  <%@ include file="_guest-track.jspf" %><%-- Chèn thanh theo dõi đơn --%>
                  <%-- Gọn khi gọi nhiều món: 2 cột, hiện 4 món đầu, phần còn lại mở bằng "Xem thêm" (details, không cần JS) --%>
                  <ul class="fnb-xlines" role="list"><%-- Danh sách món (tối đa 4 dòng đầu) --%>
                    <c:forEach var="line" items="${extra.lines}" end="3"><%-- Lặp 4 món đầu --%>
                      <li class="fnb-xline"><span class="fnb-xline__qty"><c:out value="${line.quantity}"/>×</span><span class="fnb-xline__name"><c:out value="${gh:dish(line.itemName, L)}"/><small><fmt:message key="confirm.each"><fmt:param value="${fn:escapeXml(line.unitPriceLabel)}"/></fmt:message></small></span><b class="fnb-xline__sum"><c:out value="${line.lineTotalLabel}"/></b></li><%-- "2× Tên món" --%>
                    </c:forEach>
                  </ul>
                  <c:if test="${fn:length(extra.lines) gt 4}"><%-- Hơn 4 món thì… --%>
                    <details class="fnb-xmore"><%-- …khung "xem thêm" --%>
                      <summary><span class="fnb-xmore__open"><fmt:message key="confirm.showMore"><fmt:param value="${fn:length(extra.lines) - 4}"/></fmt:message></span><span class="fnb-xmore__close"><fmt:message key="confirm.showLess"/><%-- VI: Thu gọn --%></span></summary>
                      <ul class="fnb-xlines" role="list"><%-- …danh sách --%>
                        <c:forEach var="line" items="${extra.lines}" begin="4"><%-- …lặp các món còn lại --%>
                          <li class="fnb-xline"><span class="fnb-xline__qty"><c:out value="${line.quantity}"/>×</span><span class="fnb-xline__name"><c:out value="${gh:dish(line.itemName, L)}"/><small><fmt:message key="confirm.each"><fmt:param value="${fn:escapeXml(line.unitPriceLabel)}"/></fmt:message></small></span><b class="fnb-xline__sum"><c:out value="${line.lineTotalLabel}"/></b></li><%-- …dòng món --%>
                        </c:forEach>
                      </ul>
                    </details>
                  </c:if>
                  <div class="fnb-xtotal"><span><fmt:message key="confirm.orderTotal"><fmt:param value="${fn:length(extra.lines)}"/></fmt:message></span><b><c:out value="${extra.totalLabel}"/></b></div><%-- Tổng tiền của đơn --%>
                </div>
              </c:forEach>
              <c:if test="${empty plan.extras}"><p class="fnb-empty"><fmt:message key="confirm.noExtras"/><%-- VI: Không có món gọi thêm trong ngày này. --%></p></c:if>
              <p class="fnb-note"><fmt:message key="confirm.extrasFoot"/><%-- VI: Giá tính bằng VND. Món gọi thêm được cộng vào hoá đơn biệt thự và thanh toán khi trả phòng. --%></p>
            </section>
          </div>

          <aside class="fnb-stack fnb-sticky"><%-- Cột phải, dính khi cuộn --%>
            <div class="fnb-card fnb-plan"><%-- Thẻ tóm tắt --%>
              <div class="fnb-eyebrow"><fmt:message key="confirm.summary"/><%-- VI: Tóm tắt --%></div>
              <h2 class="fnb-plan__title"><fmt:message key="confirm.summaryTitle"/><%-- VI: Trong gói &amp; gọi thêm --%></h2>
              <p class="fnb-muted fnb-small" style="margin:4px 0 0"><fmt:message key="confirm.summaryLead"/><%-- VI: Mỗi khách một món cho mỗi bữa trong gói. --%></p>
              <div class="fnb-rows" style="margin-top:14px"><%-- Danh sách dòng --%>
                <c:forEach var="meal" items="${plan.meals}"><%-- Lặp qua 3 bữa --%>
                  <div class="fnb-row"><span><c:out value="${gh:meal(meal.mealKey, L)}"/> <small><c:out value="${meal.servingsSelected}"/> <fmt:message key="${meal.servingsSelected == 1 ? 'common.serving' : 'common.servings'}"/></small></span><span class="${meal.hasOrder ? 'fnb-ok' : ''}"><fmt:message key="${meal.hasOrder ? 'common.included' : 'confirm.notSelected'}"/></span></div><%-- Tên bữa + số suất --%>
                </c:forEach>
                <div class="fnb-row"><span><fmt:message key="confirm.optionalExtras"/><%-- VI: Món gọi thêm --%> <small><fmt:message key="common.itemCount"><fmt:param value="${plan.extraItemCount}"/></fmt:message></small></span><span><c:out value="${plan.extrasTotalLabel}"/></span></div>
              </div>
              <div class="fnb-total"><span><fmt:message key="plan.extrasTotal"/><%-- VI: Tổng gọi thêm --%></span><b><c:out value="${plan.extrasTotalLabel}"/></b></div>
              <p class="fnb-plan__foot" style="margin-top:0"><fmt:message key="confirm.noReceipt"/><%-- VI: Bữa trong gói không phát sinh thêm chi phí. Trang này không phải biên lai thanh toán. --%></p>
              <div class="fnb-stack" style="gap:10px;margin-top:16px"><%-- Khung các nút --%>
                <%-- Mờ khi không còn bữa nào sửa được; nếu chỉ còn các bữa đang trong 5 phút thì fnb-lock.js làm mờ đúng lúc bữa cuối khoá --%>
                <c:set var="dayFree" value="${false}"/><c:set var="dayLock" value="${0}"/><%-- Biến tạm: còn bữa trống chưa đặt? và mốc khoá muộn nhất --%>
                <c:forEach var="m" items="${plan.meals}"><%-- Lặp qua 3 bữa --%>
                  <c:if test="${m.editable and not m.hasOrder}"><c:set var="dayFree" value="${true}"/></c:if><%-- Có bữa còn sửa được mà chưa đặt → dayFree --%>
                  <c:if test="${m.editable and m.hasOrder and m.lockEpochMillis gt dayLock}"><c:set var="dayLock" value="${m.lockEpochMillis}"/></c:if>
                  <%-- Không in gì: ghi nhớ mốc khoá muộn nhất vào biến dayLock
                       fnb-lock.js dùng mốc này để làm mờ nút Sửa món đúng lúc --%>
                </c:forEach>
                <c:choose><%-- Chọn: --%>
                  <c:when test="${plan.anyEditable}"><%-- Còn bữa sửa được (DayPlanResponse.isAnyEditable dòng 156) → nút thật dòng 213 để mở trang sửa món --%>
                    <%-- [ĐIỀU HƯỚNG] NÚT "Chỉnh sửa món" (cho đổi món trước giờ chốt)
                         → Đích            : GET /fnb/meals?date=<ngày>&edit=1 (edit=1 → luôn hiện lại trang chọn
                             món, không nhảy sang bản tóm tắt)
                         → Servlet xử lý   : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc
                             trang xác nhận
                         → Trang hiển thị : meal-selection.jsp (VIEW_SELECTION dòng 64, forward dòng 284)
                         → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/meals?date=<ngày>&edit=1 ;
                             F12 > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code
                             theo dòng "Servlet xử lý" ở trên. --%>
<%-- SuaMon-1 → fnb.js dòng 1158 --%>                    <a class="fnb-btn fnb-btn--primary fnb-btn--block" href="${ctx}/fnb/meals?date=${fn:escapeXml(plan.isoDate)}&amp;edit=1"<c:if test="${not dayFree and dayLock gt 0}"> data-fnb-lock-day="${dayLock}" data-server-now="${fnbServerNow}"</c:if>><fmt:message key="confirm.edit"/><%-- VI: Sửa món trong ngày --%></a>
                    <%-- Nút "Sửa món trong ngày": mở lại trang chọn món kèm edit=1
                         fnb.js dòng 1158 bắt click, tải trang ở nền; fnb-lock.js dòng 61 khoá nút khi hết 5 phút
                         → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet
                             dòng 108 --%>
                  </c:when>
                  <c:otherwise><%-- Không còn → nút xám dòng 220 để hiện nút xám --%>
                    <span class="fnb-btn fnb-btn--primary fnb-btn--block is-disabled" aria-disabled="true"><fmt:message key="confirm.edit"/><%-- VI: Sửa món trong ngày --%></span>
                  </c:otherwise>
                </c:choose>
                <%-- [ĐIỀU HƯỚNG] NÚT "Gọi thêm món" (confirm.addExtras)
                     → Đích            : GET /fnb/alacarte?date=<ngày>
                     → Servlet xử lý   : OrderAlacarteServlet.java doGet() dòng 101 để mở trang gọi thêm
                     → Trang hiển thị : alacarte-selection.jsp (OrderAlacarteServlet.java forward dòng 266 để hiện
                         alacarte-selection.jsp)
                     → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/alacarte?date=<ngày> ; F12 >
                         Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                         "Servlet xử lý" ở trên. --%>
<%-- GoiThemMon-1 → fnb.js dòng 1158 --%>                <a class="fnb-btn fnb-btn--ghost fnb-btn--block" href="${ctx}/fnb/alacarte?date=${fn:escapeXml(plan.isoDate)}"><fmt:message key="confirm.addExtras"/><%-- VI: Gọi thêm món --%></a>
                <%-- Nút "Gọi thêm món": sang trang gọi thêm của ngày này
                     fnb.js dòng 1158 bắt click, tải trang ở nền bằng fetch
                     → OrderAlacarteServlet.java dòng 60 để Tomcat chọn đúng servlet nhận /fnb/alacarte, doGet
                         dòng 101 --%>
              </div>
            </div>

            <c:set var="fnbPrefNoteKey" value="prefs.noteConfirm"/><%-- Khoá câu nhắc của khung hồ sơ --%>
            <%@ include file="_guest-preferences.jspf" %><%-- Chèn khung "Xem hồ sơ ăn uống & sức khoẻ" --%>

            <div class="fnb-card fnb-card--soft"><%-- Thẻ phụ --%>
              <h3 class="fnb-side-title"><fmt:message key="confirm.flexTitle"/><%-- VI: Linh hoạt cho ngày của bạn --%></h3>
              <p class="fnb-muted fnb-small"><fmt:message key="confirm.flexBody"/><%-- VI: Xem các ngày khác ở mục Ẩm thực. Bữa trong gói có thể đổi đến hai tiếng trước giờ phục vụ. --%></p>
              <%-- [ĐIỀU HƯỚNG] LINK "Quay lại trang chọn món" (confirm.backToDining)
                   → Đích            : GET /fnb/meals?date=<ngày>&edit=1 (edit=1 → luôn hiện lại trang chọn món,
                       không nhảy sang bản tóm tắt)
                   → Servlet xử lý   : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc trang xác
                       nhận
                   → Trang hiển thị : meal-selection.jsp (VIEW_SELECTION dòng 64, forward dòng 284)
                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/meals?date=<ngày>&edit=1 ; F12 >
                       Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                       "Servlet xử lý" ở trên. --%>
<%-- QuayLaiAmThuc-1 → fnb.js dòng 1158 --%>              <a class="fnb-arrowlink" href="${ctx}/fnb/meals?date=${fn:escapeXml(plan.isoDate)}&amp;edit=1"><fmt:message key="confirm.backToDining"/><%-- VI: Quay lại Ẩm thực --%></a>
              <%-- Link quay lại trang chọn món để sửa (edit=1)
                   fnb.js dòng 1158 bắt click, tải trang ở nền bằng fetch
                   → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
            </div>
          </aside>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="_guest-footer.jspf" %><%-- Chèn footer khách --%>
<script src="${ctx}/js/fnb.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb.js (theo dõi đơn tự cập nhật, đổi ngày tại chỗ…) --%>
<script src="${ctx}/js/fnb-lock.js?v=${fnbAssetVersion}-l1"></script><%-- Nạp fnb-lock.js (tự mờ nút sau 5 phút) --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
