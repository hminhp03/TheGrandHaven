<%--
  meal-selection.jsp — Figma 24 "Meal Selection"
  Module 4 · UC16 (AF16-1, EF16-1, EF16-2) · Actor: Guest · Nguyễn Đức Cảnh
  Dữ liệu: request "plan" (DayPlanResponse), "fnbFlash", "fnbError", "blockingError", "fnbLang".
  Chỉ JSTL/EL, không scriptlet (ADR-001 rule 4). Mọi chuỗi từ DB in qua c:out.
  data-swap="days" / "body": fnb.js đổi ngày tại chỗ (không tải lại trang), không JS thì link vẫn chạy bình thường.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: xuất HTML, mã hoá UTF-8 (hiện đúng tiếng Việt) --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp thư viện JSTL core, tiền tố c: (c:if, c:forEach, c:out…) --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt, tiền tố fmt: (fmt:message đọc chữ từ fnb_en/vi.properties) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions, tiền tố fn: (fn:escapeXml chống chèn mã HTML) --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4, tiền tố gh: (khai báo ở WEB-INF/fnb.tld → FnbI18nUtil.java) --%>
<!DOCTYPE html><%-- Khai báo tài liệu HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}" class="fnb-guest-root"><%-- Thẻ html, lang = vi hoặc en theo fnbLang do servlet đặt; fnb.js đọc lang này --%>
<head><%-- Phần đầu trang --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf: meta, CSS chung fnb.css, biến ctx, L (ngôn ngữ) --%>
  <title><fmt:message key="page.select.title"/><%-- VI: Chọn bữa ăn trong ngày --%> · The Grand Haven</title>
  <link rel="stylesheet" href="${ctx}/css/fnb-lock.css?v=${fnbAssetVersion}-l1"><%-- Nạp CSS thanh khoá 5 phút (fnb-lock.css) --%>
</head><%-- Hết phần đầu --%>
<body class="fnb-page fnb-guest"><%-- Thân trang; class fnb-guest để fnb.js biết đây là trang khách --%>
<c:set var="fnbStep" value="select"/><%-- Đánh dấu bước hiện tại = select (thanh bước đánh dấu "Chọn món") --%>
<%@ include file="_guest-header.jspf" %><%-- Chèn header khách: logo, menu, nút EN/VIE --%>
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
<%@ include file="_guest-gallery.jspf" %><%-- Chèn dây ảnh polaroid hai bên lề (hiệu ứng #1) --%>

<c:set var="fnbPageKey" value="select"/><%-- Khoá trang = select (đoạn mở đầu hiện chữ của trang chọn món) --%>
<%@ include file="_guest-intro.jspf" %><%-- Chèn đoạn mở đầu (tiêu đề, lời dẫn, thanh bước) --%>

<main class="fnb-main" id="fnb-content" data-fnb-view="select"><%-- Vùng nội dung chính; data-fnb-view=select để fnb.js biết đang ở màn chọn món --%>
  <div class="fnb-wrap"><%-- Khung căn giữa nội dung --%>
    <c:choose><%-- Chọn 1 trong 2 trường hợp: --%>
      <c:when test="${empty plan}"><%-- Không có plan (chưa nhận phòng / lỗi M4-003, servlet đặt blockingError, PreselectMealServlet.java dòng 338) --%>
        <c:if test="${not empty fnbError}"><%-- Có lỗi thì… --%>
          <div class="fnb-alert fnb-alert--error" role="alert"><span class="fnb-alert__icon">!</span><div><c:out value="${fnbError}"/></div></div><%-- …hiện hộp lỗi (c:out chống chèn mã) --%>
        </c:if>
        <div class="fnb-card fnb-blank"><%-- Thẻ "Ẩm thực sẽ mở khi bạn đã nhận phòng" --%>
          <p class="fnb-blank__script"><fmt:message key="blank.script"/><%-- VI: Chúng tôi mong được đón tiếp bạn. --%></p>
          <h2 class="fnb-card__title"><fmt:message key="blank.dining"/><%-- VI: Ẩm thực sẽ mở khi bạn đã nhận phòng --%></h2>
          <p class="fnb-muted"><c:out value="${empty blockingError ? '' : blockingError}"/><c:if test="${empty blockingError}"><fmt:message key="error.M4-003"/><%-- VI: Bạn không có kỳ lưu trú đang diễn ra vào ngày này. --%></c:if></p>
          <p class="fnb-muted fnb-small"><fmt:message key="blank.companion"/><%-- VI: Nếu bạn đi cùng người đã đặt biệt thự, hãy nhờ lễ tân liên kết tài khoản của bạn với đặt phòng. --%></p>
        </div>
      </c:when>
      <c:otherwise><%-- Có plan (bình thường): --%>
        <%@ include file="_guest-days.jspf" %><%-- Chèn hàng 7 ô ngày + nút Tuần này/trước/sau (_guest-days.jspf) --%>

        <div class="fnb-swap" data-swap="body" aria-live="polite"><%-- Vùng nội dung đổi theo ngày; fnb.js thay vùng này khi đổi ngày tại chỗ --%>
        <c:if test="${not empty fnbFlash}"><%-- Có thông báo thành công (flash) thì… --%>
          <div class="fnb-alert fnb-alert--ok" role="status"><span class="fnb-alert__icon">✓</span><div><c:out value="${fnbFlash}"/></div></div><%-- …hiện hộp xanh --%>
        </c:if>
        <c:if test="${not empty fnbError}"><%-- Có thông báo lỗi thì… --%>
          <div class="fnb-alert fnb-alert--error" role="alert"><span class="fnb-alert__icon">!</span><div><c:out value="${fnbError}"/></div></div><%-- …hiện hộp đỏ (vd. M4-002 quá giờ chốt) --%>
        </c:if>
        <c:if test="${not plan.profileComplete}"><%-- Hồ sơ sức khoẻ chưa khai đủ thì… --%>
          <div class="fnb-alert fnb-alert--warn" role="note"><span class="fnb-alert__icon">i</span><%-- …hiện lời nhắc vàng --%>
            <div><strong><fmt:message key="ms.profileTitle"/><%-- VI: Hoàn thiện hồ sơ ăn uống để thực đơn hợp với bạn hơn --%></strong>
              <%-- [ĐIỀU HƯỚNG] LINK "Cập nhật hồ sơ sức khỏe" (ms.profileLink)
                   → Đích            : GET /health/profile
                   → Servlet xử lý   : auth/HealthProfileServlet.java doGet() dòng 41 (Module hồ sơ sức khỏe)
                   → Trang hiển thị : health/health-profile.jsp
                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /health/profile ; F12 > Network thấy
                       GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng "Servlet xử lý"
                       ở trên. --%>
<%-- ThemDiUng-1 → HealthProfileServlet.java dòng 33 --%>              <fmt:message key="ms.profileBody"/><%-- VI: Bạn đang xem toàn bộ thực đơn. --%> <a class="fnb-arrowlink" href="${ctx}/health/profile"><fmt:message key="ms.profileLink"/><%-- VI: Thêm dị ứng và sở thích --%></a></div>
          </div>
        </c:if>

        <%-- [ĐIỀU HƯỚNG] FORM chọn món cả ngày — các nút submit trong form này gửi POST /fnb/meals
             → Servlet xử lý   : PreselectMealServlet.java doPost() dòng 156 (lưu món, kiểm tra cutoff) để kiểm tra
                 rồi lưu các món vào database
             → Lưu xong        : redirect GET /fnb/meals/confirmation?date=... (PreselectMealServlet.java dòng 209
                 để chuyển sang trang xác nhận, F5 không gửi lại form)
             → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /fnb/meals Status 302,
                 Response Headers > Location = trang kế tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi" ở
                 trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại trang, POST trả 4xx. --%>
<%-- XacNhanMon-2 → fnb.js dòng 838 | Dòng này: form chọn món, gửi POST /fnb/meals (_csrf, stay, date, meals, qty, note) --%>        <form method="post" action="${ctx}/fnb/meals" id="fnbDayForm" data-dirty-guard autocomplete="off">
        <%-- 2 xác nhận món: form gửi các món đã chọn của cả ngày (POST, dữ liệu nằm trong thân request)
             Gửi: _csrf, stay, date, meals, qty_<bữa>_<món>, note_<bữa>
             → 3: PreselectMealServlet.java dòng 67 (@WebServlet) để Tomcat chọn đúng servlet nhận /fnb/meals
                 → 4: doPost dòng 156 để kiểm tra rồi lưu các món vào database --%>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
          <%-- Ô ẩn _csrf: mã chống giả mạo form, lấy từ session (FnbGuard.java dòng 193)
               → kiểm tra ở PreselectMealServlet.java dòng 168 (FnbGuard.validCsrf dòng 272) để chặn form giả
                   mạo, sai mã trả 403 --%>
          <%-- Khách ở nhiều villa: lưu cho đúng phòng của trang này (server kiểm tra lại phòng thuộc khách) --%>
          <input type="hidden" name="stay" value="${fn:escapeXml(plan.stay.roomBookingId)}">
          <%-- Ô ẩn stay: mã villa đang đặt món (plan.stay.roomBookingId, ActiveStay.java dòng 71)
               → PreselectMealServlet.java dòng 195 để chọn đúng villa đọc qua FnbGuard.selectedStay --%>
          <input type="hidden" name="date" value="${fn:escapeXml(plan.isoDate)}">
          <%-- Ô ẩn date: ngày đang đặt món, dạng yyyy-MM-dd (DayPlanResponse.java dòng 75)
               → PreselectMealServlet.java dòng 174 để đọc ngày đặt món đọc bằng getParameter("date") --%>

          <div class="fnb-grid"><%-- Lưới 2 cột: trái = các bữa, phải = tóm tắt --%>
            <div class="fnb-stack"><%-- Cột trái --%>
              <c:if test="${not empty plan.meals}"><%@ include file="_diet-legend.jspf" %></c:if><%-- Có bữa thì chèn chú thích ký hiệu chế độ ăn (VG, DF, GF…) --%>
              <c:if test="${empty plan.meals}"><%-- Gói không có bữa nào thì… --%>
                <div class="fnb-card"><p class="fnb-muted"><fmt:message key="ms.noMeals"/><%-- VI: Gói của bạn không bao gồm bữa ăn cố định. Bạn vẫn có thể gọi thêm món ngoài gói. --%></p></div>
              </c:if>

              <%-- Gói "lunch or dinner": hiện cả bữa trưa và bữa tối, mỗi ngày chỉ chọn một trong hai (fnb.js khoá bữa kia; Service chặn M4-014) --%>
              <c:if test="${plan.stay.lunchOrDinner and not empty plan.meals}"><%-- Gói trưa-hoặc-tối thì… --%>
                <div class="fnb-either" role="note"><%-- …hiện lời nhắc "chỉ chọn trưa hoặc tối" --%>
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 4v16M17 4v16M3 8h8M13 16h8"/></svg><%-- Biểu tượng (SVG) --%>
                  <p><b><fmt:message key="ms.either.title"/><%-- VI: Gói của bạn: bữa trưa hoặc bữa tối --%></b> <fmt:message key="ms.either.body"/><%-- VI: Mỗi ngày chọn một trong hai bữa — chọn món ở bữa này thì bữa kia tạm khoá. --%></p>
                </div>
              </c:if>
              <c:forEach var="meal" items="${plan.meals}"><%-- Lặp qua 3 bữa của ngày (plan.meals, mỗi phần tử là MealSection) --%>
                <c:choose><%-- Chọn nhà hàng và ảnh theo bữa: --%>
                  <c:when test="${meal.mealKey == 'BREAKFAST'}"><c:set var="venue" value="The Veranda"/><c:set var="photo" value="node-1461.png"/></c:when><%-- Bữa sáng: The Veranda --%>
                  <c:when test="${meal.mealKey == 'LUNCH'}"><c:set var="venue" value="The Veranda"/><c:set var="photo" value="node-1243.png"/></c:when><%-- Bữa trưa: The Veranda --%>
                  <c:otherwise><c:set var="venue" value="Ember"/><c:set var="photo" value="node-1514.png"/></c:otherwise><%-- Bữa tối: Ember --%>
                </c:choose>
                <c:set var="mealName" value="${gh:meal(meal.mealKey, L)}"/><%-- Tên bữa đã dịch (gh:meal) --%>

                <section class="fnb-meal ${meal.editable ? '' : 'is-closed'}" data-meal="${fn:escapeXml(meal.mealKey)}" data-max="${fn:escapeXml(plan.stay.guestCount)}" data-taken="${meal.servingsSelected}"${plan.stay.lunchOrDinner and meal.mealKey != 'BREAKFAST' ? ' data-either' : ''}>
                <%-- Khung một bữa (sáng/trưa/tối); data-meal và data-max = số khách để fnb.js tính tổng suất
                     Bữa đã quá giờ sửa thì có thêm class is-closed --%>
                  <header class="fnb-meal__head"><%-- Đầu khung bữa --%>
                    <img class="fnb-meal__photo" src="${ctx}/images/${fn:escapeXml(photo)}" alt="${fn:escapeXml(venue)}" loading="lazy"><%-- Ảnh nhà hàng --%>
                    <div class="fnb-meal__info"><%-- Thông tin bữa --%>
                      <div class="fnb-eyebrow"><c:out value="${mealName}"/> · <fmt:message key="ms.packageMeal"/><%-- VI: Bữa trong gói --%></div>
                      <h2 class="fnb-meal__venue"><c:out value="${venue}"/></h2><%-- Tên nhà hàng --%>
                      <p class="fnb-meal__meta"><fmt:message key="venue.${meal.mealKey}"/><%-- VI: Bàn ăn sáng yên tĩnh nhìn ra đầm nước | Hiên vườn rợp bóng, thong thả | Garden House · nướng trên lửa than --%></p>
                      <c:if test="${meal.hasOrder}"><%-- Đã có đơn thì… --%>
                        <span class="fnb-status"><c:out value="${meal.orderCode}"/> · <c:out value="${gh:status(meal.status, L)}"/></span><%-- …hiện mã đơn và trạng thái (Đã đặt, Đang nấu…) --%>
                      </c:if>
                    </div>
                    <div class="fnb-meal__time"><span><fmt:message key="ms.servedAt"/><%-- VI: Phục vụ lúc --%></span><b><c:out value="${gh:time(meal.serveTime, L)}"/></b></div>
                  </header>
                  <c:if test="${meal.hasOrder and meal.lockedByWindow and not empty meal.orderedAt}"><%-- Bữa vừa đặt, còn trong 5 phút sửa thì… --%>
                    <c:set var="lockBtn" value="${false}"/><%-- …không hiện nút Chỉnh sửa món ở trang này --%>
                    <%@ include file="_edit-lock.jspf" %><%-- …chèn thanh "Đặt lúc … · Sau … sẽ không thể chỉnh sửa" --%>
                  </c:if>

                  <c:choose><%-- Chọn theo bữa còn sửa được hay không: --%>
                    <c:when test="${meal.editable}"><%-- Còn sửa được (meal.editable) → hiện danh sách món để chọn --%>
                      <input type="hidden" name="meals" value="${fn:escapeXml(meal.mealKey)}">
                      <%-- Ô ẩn meals: báo bữa này (BREAKFAST/LUNCH/DINNER) có trong form, chỉ in khi bữa còn sửa được
                           → PreselectMealServlet.java dòng 229 để đọc danh sách bữa đọc bằng
                               getParameterValues("meals") --%>
                      <div class="fnb-meal__rule"><%-- Dòng luật --%>
                        <span><fmt:message key="ms.rule"><fmt:param value="${fn:escapeXml(gh:dateTime(meal.lockAt, L))}"/></fmt:message></span><%-- "Đổi món trước …" (giờ khoá đã định dạng) --%>
                        <b class="fnb-count"><span data-servings><c:out value="${meal.servingsSelected}"/></span> / <c:out value="${plan.stay.guestCount}"/> <fmt:message key="common.servings"/><%-- VI: suất --%></b>
                        <%-- Dòng đếm "đã chọn / số khách", chỉ để xem, không gửi lên server
                             Số khách lấy từ ActiveStay.java dòng 83; fnb.js cập nhật khi bấm + / − --%>
                      </div>

                      <c:if test="${plan.stay.lunchOrDinner and meal.mealKey != 'BREAKFAST'}"><%-- Gói trưa-hoặc-tối và không phải bữa sáng thì… --%>
                        <p class="fnb-meal__either" data-either-lock hidden><fmt:message key="ms.either.locked"/><%-- VI: Hôm nay bạn đã chọn bữa kia. Bỏ món ở bữa đó để đổi sang bữa này. --%></p>
                      </c:if>
                      <div class="fnb-dishes"><%-- Danh sách món --%>
                        <c:forEach var="choice" items="${meal.choices}"><%-- Lặp qua từng món của bữa (meal.choices, mỗi phần tử là MenuChoice) --%>
                          <div class="fnb-dish ${choice.quantity > 0 ? 'is-selected' : ''} ${choice.blocked ? 'is-blocked' : ''}"${choice.blocked ? ' aria-disabled="true"' : ''}><%-- Ô món; đã chọn thêm is-selected, bị khoá thêm is-blocked --%>
                            <img class="fnb-dish__img" src="${ctx}/${fn:escapeXml(gh:dishImage(dishImg, choice.item.itemName))}" alt="" loading="lazy"<%-- Ảnh món (gh:dishImage) --%>
                                 onerror="this.onerror=null;this.src='${ctx}/images/fnb/dishes/_placeholder.svg'"><%-- Lỗi ảnh thì dùng ảnh thay thế --%>
                            <div class="fnb-dish__body"><%-- Phần chữ của món --%>
                              <p class="fnb-dish__name"><c:out value="${gh:dish(choice.item.itemName, L)}"/></p><%-- Tên món đã dịch --%>
                              <c:if test="${not empty choice.item.description}"><p class="fnb-dish__desc"><span class="fnb-dish__label"><fmt:message key="common.ingredients"/><%-- VI: Nguyên liệu --%>:</span> <c:out value="${gh:dishDesc(choice.item.itemName, choice.item.description, L)}"/></p></c:if>
                              <div class="fnb-tags"><%-- Các nhãn chế độ ăn --%>
                                <c:set var="tagSrc" value="${choice.item.tagCodes}"/><%@ include file="_diet-tags.jspf" %><%-- Chèn nhãn VG/DF/GF của món --%>
                                <c:if test="${not empty choice.item.containsLabel}"><span class="fnb-contains"><fmt:message key="common.contains"/><%-- VI: Có chứa --%> <c:out value="${gh:allergens(choice.item.containsLabel, L)}"/></span></c:if>
                              </div>
                              <%-- Món không hợp hồ sơ ăn uống: hiện mờ kèm lý do, không có ô số suất nên không gửi lên được --%>
                              <c:if test="${choice.blocked}"><%-- Món bị khoá thì… --%>
                                <p class="fnb-dish__blocked"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="11" width="14" height="10" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/></svg><c:out value="${gh:blockReason(choice, L)}"/></p>
                                <%-- Lý do món bị chặn (dị ứng, chế độ ăn) kèm biểu tượng ổ khoá --%>
                              </c:if>
                              <%-- D6: hợp với bạn nhưng không hợp người đi cùng không có tài khoản — vẫn đặt được, chỉ cảnh báo, không có tên --%>
                              <c:if test="${choice.companionWarning}"><%-- Món không hợp người đi cùng thì… --%>
                                <p class="fnb-dish__companion"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3 2 21h20L12 3z"/><path d="M12 10v5M12 18h.01"/></svg><c:out value="${gh:companionReason(choice, L)}"/></p><%-- …hiện cảnh báo (gh:companionReason) --%>
                              </c:if>
                            </div>
                            <div class="fnb-dish__right"><%-- Phần bên phải (bộ đếm số suất) --%>
                              <c:choose><%-- Chọn: --%>
                                <c:when test="${choice.blocked}"><%-- Món bị khoá → không có bộ đếm --%>
                                  <span class="fnb-dish__badge fnb-dish__badge--blocked"><fmt:message key="ms.blocked.badge"/><%-- VI: Không hợp hồ sơ --%></span>
                                </c:when>
                                <c:otherwise><%-- Món chọn được → hiện bộ +/− --%>
                              <span class="fnb-dish__badge"><fmt:message key="common.included"/><%-- VI: Đã bao gồm --%></span>
                              <span class="fnb-stepper" data-stepper><%-- Bộ đếm; fnb.js bắt cú bấm trong data-stepper --%>
                                <%-- [HÀNH VI JS] NÚT "−" (bớt 1 suất)
                                     → KHÔNG chuyển trang, KHÔNG gửi server. Chạy bằng JavaScript:
                                     → Xử lý           : web/js/fnb.js dòng 258–267 (click ủy quyền trên document)
                                         để bắt cú bấm trên cả trang:
                                         giảm giá trị ô số bên cạnh 1, không dưới min, rồi phát sự kiện 'input'
                                     → Sau đó          : fnb.js dòng 118–119 (trong refreshMeal dòng 101) khóa nút
                                         "+" khi tổng số suất đã bằng số khách (max), khóa nút "−" khi ô = 0
                                     → Chỉ khi bấm "Xác nhận món trong ngày" thì số suất mới được gửi (POST /fnb/meals)
                                     → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi.
                                         F12 > Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- BotSuat-1 → fnb.js dòng 261 --%>                                <button type="button" data-step="-1" aria-label="<fmt:message key='ms.removeOne'/>">−</button><%-- Nút − (data-step=-1), fnb.js dòng 261 xử lý --%>
                                <%-- Nút − giảm 1 suất; type="button" nên không gửi form
                                     fnb.js dòng 258 bắt click, trừ 1 vào ô số, dòng 323 tính lại tổng suất --%>
<%-- OSoSuat-1 → fnb.js dòng 326 --%>                                <input type="number" min="0" max="${fn:escapeXml(plan.stay.guestCount)}" inputmode="numeric"
                                <%-- Ô nhập số suất của một món, từ 0 đến số khách (thẻ viết tiếp tới dòng 212)
                                     Server kiểm tra lại tổng suất ≤ số khách ở MealOrderServiceImpl.java dòng 1219 --%>
                                       name="qty_${fn:escapeXml(meal.mealKey)}_${fn:escapeXml(choice.item.menuItemId)}" value="${fn:escapeXml(choice.quantity)}"
                                       <%-- Tên ô qty_<bữa>_<mã món>, giá trị là số suất đã lưu (MenuChoice.java
                                              dòng 78)
                                            → PreselectMealServlet.java dòng 247 để lọc các ô số suất của bữa
                                                gom các ô theo tiền tố qty_<bữa>_ --%>
                                       aria-label="${fn:escapeXml(gh:dish(choice.item.itemName, L))}">
                                       <%-- aria-label: tên món cho trình đọc màn hình, không gửi lên server; dấu >
                                              đóng thẻ input dòng 204 --%>
                                <%-- [HÀNH VI JS] NÚT "+" (thêm 1 suất) — giống nút "−" ở trên
                                     → Xử lý           : web/js/fnb.js dòng 261 để cộng/trừ số suất (tăng ô số 1,
                                         tối đa = số khách của
                                         villa)
                                     → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi.
                                         F12 > Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ThemSuat-1 → fnb.js dòng 261 --%>                                <button type="button" data-step="1" aria-label="<fmt:message key='ms.addOne'/>">+</button><%-- Nút + (data-step=1), fnb.js dòng 261 xử lý --%>
                                <%-- Nút + tăng 1 suất; type="button" nên không gửi form
                                     fnb.js dòng 258 bắt click, cộng 1 vào ô số, dòng 323 tính lại tổng suất --%>
                              </span>
                                </c:otherwise>
                              </c:choose>
                            </div>
                          </div>
                        </c:forEach>
                      </div>
                      <c:if test="${empty meal.menu.items}"><%-- Bữa không có món nào thì… --%>
                        <p class="fnb-empty"><fmt:message key="ms.noMatch"/><%-- VI: Hôm nay chưa có món nào hợp với hồ sơ ăn uống của bạn. Bếp rất sẵn lòng chuẩn bị riêng — hãy cho chúng tôi biết. --%></p>
                      </c:if>
                      <c:if test="${not empty meal.droppedItems}"><%-- Có món bị loại khỏi đơn cũ thì… --%>
                        <p class="fnb-note fnb-note--alert"><fmt:message key="ms.dropped"/>
                        <%-- Cảnh báo: các món đã chọn trước đây nay không còn hợp hồ sơ ăn uống, sẽ bị bỏ khi xác
                               nhận --%>
                          <c:forEach var="dropped" items="${meal.droppedItems}" varStatus="st"><c:out value="${dropped}"/>${st.last ? '' : ', '}</c:forEach></p><%-- …liệt kê tên các món đó --%>
                      </c:if>
                      <c:if test="${meal.menu.removedCount > 0}"><%-- Có món bị ẩn vì không an toàn thì… --%>
                        <p class="fnb-note"><fmt:message key="ms.hidden"><fmt:param value="${meal.menu.removedCount}"/></fmt:message></p><%-- …"Đã ẩn N món không hợp hồ sơ của bạn" --%>
                      </c:if>
                      <label class="fnb-meal__notelabel" for="note_${fn:escapeXml(meal.mealKey)}"><fmt:message key="ms.noteLabel"/><%-- VI: Ghi chú cho bếp --%> <span><fmt:message key="steps.optional"/><%-- VI: không bắt buộc --%></span></label>
                      <textarea class="fnb-meal__note" id="note_${fn:escapeXml(meal.mealKey)}" name="note_${fn:escapeXml(meal.mealKey)}" maxlength="500" rows="2"
                      <%-- Ô ghi chú của bữa, tên note_<bữa>, tối đa 500 ký tự (thẻ viết tiếp tới dòng 249)
                           → PreselectMealServlet.java dòng 263 để đọc ghi chú của bữa; MealOrderServiceImpl.java
                               dòng 1227 chặn quá 500 ký
                             tự --%>
                                placeholder="<fmt:message key='ms.notePlaceholder'/>"><c:out value="${meal.specialInstructions}"/></textarea>
                                <%-- Chữ gợi ý (khoá ms.notePlaceholder) và ghi chú cũ đã lưu (MealSection.java
                                       dòng 132) --%>
                      <c:if test="${meal.hasOrder}"><%-- Đã có đơn thì… --%>
                        <p class="fnb-note"><fmt:message key="ms.cancelHint"/><%-- VI: Muốn huỷ bữa này, đưa tất cả món về 0 rồi xác nhận trước giờ chốt. --%></p>
                      </c:if>
                    </c:when>
                    <c:otherwise><%-- Không sửa được nữa → chỉ xem --%>
                      <c:choose><%-- Chọn: --%>
                        <c:when test="${meal.hasOrder}"><%-- Đã có đơn → hiện các món đã đặt --%>
                          <div class="fnb-meal__rule"><span><fmt:message key="ms.yourSelection"/><%-- VI: Món bạn đã chọn --%></span><b class="fnb-count"><c:out value="${meal.servingsSelected}"/> <fmt:message key="${meal.servingsSelected == 1 ? 'common.serving' : 'common.servings'}"/></b></div>
                          <div class="fnb-dishes"><%-- Danh sách món đã đặt --%>
                            <c:forEach var="line" items="${meal.lines}"><%-- Lặp qua dòng món của đơn --%>
                              <div class="fnb-dish is-selected"><%-- Ô món (đã chọn) --%>
                                <img class="fnb-dish__img" src="${ctx}/${fn:escapeXml(gh:dishImage(dishImg, line.itemName))}" alt="" loading="lazy"<%-- Ảnh món --%>
                                     onerror="this.onerror=null;this.src='${ctx}/images/fnb/dishes/_placeholder.svg'"><%-- Lỗi ảnh thì dùng ảnh thay thế --%>
                                <div class="fnb-dish__body"><%-- Phần chữ --%>
                                  <p class="fnb-dish__name"><c:out value="${gh:dish(line.itemName, L)}"/></p><%-- Tên món đã dịch --%>
                                  <div class="fnb-tags"><c:set var="tagSrc" value="${line.tagCodes}"/><%@ include file="_diet-tags.jspf" %></div><%-- Nhãn chế độ ăn --%>
                                </div>
                                <div class="fnb-dish__right"><span class="fnb-dish__badge"><fmt:message key="common.included"/><%-- VI: Đã bao gồm --%></span><span class="fnb-dish__qty">× <c:out value="${line.quantity}"/></span></div>
                              </div>
                            </c:forEach>
                          </div>
                        </c:when>
                        <c:otherwise><p class="fnb-empty"><fmt:message key="ms.noSelection"/><%-- VI: Bạn chưa chọn món cho bữa này. --%></p></c:otherwise>
                      </c:choose>
                      <p class="fnb-lock"><%-- Dòng khoá --%>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="4" y="11" width="16" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/></svg><%-- Biểu tượng ổ khoá --%>
                        <c:choose><%-- Chọn lý do khoá: --%>
                          <c:when test="${not empty meal.elsewhereVilla}"><fmt:message key="ms.elsewhere"><fmt:param value="${fn:escapeXml(meal.elsewhereVilla)}"/></fmt:message></c:when><%-- Bữa đã chọn ở villa khác (M4-016) --%>
                          <c:when test="${meal.open and meal.status == 'Ordered'}"><fmt:message key="lock.windowPassed"/><%-- VI: Đã hết thời gian chỉnh sửa — món đã chuyển cho bếp. --%></c:when>
                          <c:otherwise><fmt:message key="${meal.open ? 'ms.started' : 'error.M4-002'}"/></c:otherwise><%-- Đã bắt đầu nấu / quá giờ chốt (M4-002) --%>
                        </c:choose>
                      </p>
                    </c:otherwise>
                  </c:choose>
                </section>
              </c:forEach>

              <%-- [ĐIỀU HƯỚNG] LINK banner "Gọi thêm món" (extras banner)
                   → Đích            : GET /fnb/alacarte?date=<ngày đang chọn>
                   → Servlet xử lý   : OrderAlacarteServlet.java doGet() dòng 101 để mở trang gọi thêm
                   → Trang hiển thị : alacarte-selection.jsp (OrderAlacarteServlet.java forward dòng 266 để hiện
                       alacarte-selection.jsp)
                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/alacarte?date=<ngày đang chọn> ;
                       F12 > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo
                       dòng "Servlet xử lý" ở trên. --%>
<%-- BannerGoiThem-1 → fnb.js dòng 1158 --%>              <a class="fnb-extras-banner" href="${ctx}/fnb/alacarte?date=${fn:escapeXml(plan.isoDate)}">
              <%-- Banner "Gọi thêm món": link sang trang gọi thêm của cùng ngày
                   fnb.js dòng 1158 bắt click, tải trang ở nền bằng fetch
                   → OrderAlacarteServlet.java dòng 60 để Tomcat chọn đúng servlet nhận /fnb/alacarte, doGet
                       dòng 101 --%>
                <img src="${ctx}/images/ember-kitchen-785.png" alt="" loading="lazy"><%-- Ảnh banner --%>
                <span class="fnb-extras-banner__body"><%-- Phần chữ banner --%>
                  <span class="fnb-eyebrow"><fmt:message key="ms.extrasEyebrow"/><%-- VI: Tuỳ chọn · Ngoài gói --%></span>
                  <span class="fnb-extras-banner__title"><fmt:message key="ms.extrasTitle"/><%-- VI: Thêm vài món cho bàn ăn --%></span>
                  <span class="fnb-extras-banner__meta"><fmt:message key="ms.extrasMeta"><fmt:param value="${plan.extraItemCount}"/><fmt:param value="${fn:escapeXml(plan.extrasTotalLabel)}"/></fmt:message></span><%-- "N món · tổng tiền" đã gọi thêm --%>
                </span>
                <span class="fnb-extras-banner__cta"><fmt:message key="ms.extrasCta"/><%-- VI: Xem thực đơn gọi thêm --%></span>
              </a>
            </div>

            <aside class="fnb-stack fnb-sticky"><%-- Cột phải, dính khi cuộn --%>
              <div class="fnb-card fnb-plan"><%-- Thẻ tóm tắt ngày --%>
                <div class="fnb-eyebrow"><fmt:message key="plan.eyebrow"/><%-- VI: Thực đơn trong ngày --%></div>
                <h2 class="fnb-plan__title"><c:out value="${gh:longDate(plan.date, L)}"/></h2><%-- Ngày dài đã dịch --%>
                <c:set var="planChip" value="${not plan.anyEditable ? 'plan.closed' : (plan.packageServings > 0 ? 'plan.sent' : 'plan.draft')}"/><%-- Chọn nhãn trạng thái ngày: đã khoá / đã gửi / nháp --%>
                <span class="fnb-chip ${planChip == 'plan.draft' ? 'fnb-chip--draft' : (planChip == 'plan.sent' ? 'fnb-chip--ok' : '')}"><fmt:message key="${planChip}"/></span><%-- Hiện nhãn (màu theo trạng thái) --%>

                <div class="fnb-rows"><%-- Danh sách dòng --%>
                  <div class="fnb-row"><span><fmt:message key="plan.guests"/><%-- VI: Số khách --%></span><span><c:out value="${plan.stay.guestCount}"/> · <fmt:message key="common.villa"/><%-- VI: Biệt thự --%> <c:out value="${plan.stay.villaNumber}"/></span></div>
                  <div class="fnb-row"><span><fmt:message key="plan.package"/><%-- VI: Gói nghỉ dưỡng --%></span><span><c:out value="${plan.stay.packageName}"/> · <c:out value="${gh:mealPlan(plan.stay.includedMealPlan, L)}"/></span></div>
                </div>

                <div class="fnb-plan__head"><fmt:message key="plan.packageMeals"/><%-- VI: Bữa trong gói --%></div>
                <div class="fnb-rows"><%-- Danh sách dòng --%>
                  <c:forEach var="meal" items="${plan.meals}"><%-- Lặp qua 3 bữa --%>
                    <div class="fnb-row"><span><c:out value="${gh:meal(meal.mealKey, L)}"/> <small><c:out value="${gh:time(meal.serveTime, L)}"/></small></span><span data-summary-for="${fn:escapeXml(meal.mealKey)}"><c:out value="${meal.servingsSelected}"/> <fmt:message key="${meal.servingsSelected == 1 ? 'common.serving' : 'common.servings'}"/></span></div>
                    <%-- Một dòng tóm tắt: tên bữa, giờ phục vụ, số suất (data-summary-for để fnb.js cập nhật) --%>
                  </c:forEach>
                  <div class="fnb-row"><span><fmt:message key="plan.allPackage"/><%-- VI: Các bữa trong gói --%></span><span class="fnb-ok"><fmt:message key="common.included"/><%-- VI: Đã bao gồm --%></span></div>
                </div>

                <div class="fnb-plan__head"><fmt:message key="plan.paidExtras"/><%-- VI: Món gọi thêm --%> <small><fmt:message key="common.itemCount"><fmt:param value="${plan.extraItemCount}"/></fmt:message></small></div>
                <c:if test="${not empty plan.extras}"><%-- Có đơn gọi thêm thì… --%>
                <details class="fnb-xsum"><%-- …khung mở/đóng được --%>
                  <summary><span class="fnb-xmore__open"><fmt:message key="plan.extrasView"/><%-- VI: Xem chi tiết --%></span><span class="fnb-xmore__close"><fmt:message key="confirm.showLess"/><%-- VI: Thu gọn --%></span></summary>
                  <div class="fnb-rows fnb-xsum__list"><%-- …danh sách --%>
                  <c:forEach var="extra" items="${plan.extras}"><%-- …lặp qua đơn gọi thêm --%>
                    <c:forEach var="line" items="${extra.lines}"><%-- …lặp qua dòng món --%>
                      <div class="fnb-row"><span><c:out value="${line.quantity}"/> × <c:out value="${gh:dish(line.itemName, L)}"/></span><span><c:out value="${line.lineTotalLabel}"/></span></div><%-- …"2 × Tên món  giá" --%>
                    </c:forEach>
                    <p class="fnb-rows__detail"><c:out value="${extra.orderCode}"/> · <c:out value="${gh:meal(extra.serveWithKey, L)}"/> <c:out value="${gh:clock(extra.serveAt, L)}"/> · <c:out value="${gh:status(extra.status, L)}"/></p><%-- …mã đơn · bữa · giờ --%>
                  </c:forEach>
                  </div>
                </details>
                </c:if>
                <c:if test="${empty plan.extras}"><p class="fnb-rows__detail"><fmt:message key="plan.noExtras"/><%-- VI: Chưa có món gọi thêm cho ngày này. --%></p></c:if>

                <div class="fnb-total"><span><fmt:message key="plan.extrasTotal"/><%-- VI: Tổng gọi thêm --%></span><b><c:out value="${plan.extrasTotalLabel}"/></b></div>
                <%-- [ĐIỀU HƯỚNG] NÚT "Xác nhận món trong ngày" (plan.confirm) — type=submit của form fnbDayForm (dòng
                     form ở trên)
                     → Đích            : POST /fnb/meals
                     → Servlet xử lý   : PreselectMealServlet.java doPost() dòng 156 để kiểm tra rồi lưu các món vào
                         database
                     → Thành công      : redirect GET /fnb/meals/confirmation?date=... (PreselectMealServlet.java
                         dòng 209 để chuyển sang trang xác nhận, F5 không gửi lại form) → meal-order-confirmation.jsp
                     → Bị khóa (disabled) khi plan.anyEditable = false (đã quá giờ chốt)
                     → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /fnb/meals
                         Status 302, Response Headers > Location = trang kế tiếp (ghi ở dòng "Thành công / Lưu xong
                         / Sau khi đổi" ở trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại
                         trang, POST trả 4xx. --%>
<%-- XacNhanMon-1 → dòng 86 --%>                <button type="submit" class="fnb-btn fnb-btn--primary fnb-btn--block" ${plan.anyEditable ? '' : 'disabled'}><fmt:message key="plan.confirm"/><%-- VI: Xác nhận món trong ngày --%></button>
                <%-- 1 xác nhận món: nút submit, bấm là gửi form; bị khoá khi không còn bữa nào sửa được
                     fnb.js dòng 838 bắt submit, gửi POST /fnb/meals bằng fetch, không tải lại trang
                     → 2: meal-selection.jsp dòng 86 để gửi các món đã chọn --%>
                <p class="fnb-plan__foot"><fmt:message key="plan.confirmHint"/><%-- VI: Món đã xác nhận được gửi ngay đến bếp. Bạn vẫn đổi được đến giờ chốt — hai tiếng trước giờ phục vụ. --%></p>
                <%-- [ĐIỀU HƯỚNG] LINK "Xem các bữa đã xác nhận" (plan.viewConfirmed)
                     → Đích            : GET /fnb/meals/confirmation?date=<ngày>
                     → Servlet xử lý   : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc trang
                         xác nhận
                     → Trang hiển thị : meal-order-confirmation.jsp (VIEW_CONFIRMATION dòng 66, forward dòng 284)
                     → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/meals/confirmation?date=<ngày>
                         ; F12 > Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code
                         theo dòng "Servlet xử lý" ở trên. --%>
<%-- XemBuaDaXacNhan-1 → fnb.js dòng 1158 --%>                <a class="fnb-arrowlink" href="${ctx}/fnb/meals/confirmation?date=${fn:escapeXml(plan.isoDate)}"><fmt:message key="plan.viewConfirmed"/><%-- VI: Xem các bữa đã xác nhận --%></a>
                <%-- Link "Xem các bữa đã xác nhận" của ngày đang chọn
                     fnb.js dòng 1158 bắt click, tải trang ở nền bằng fetch
                     → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet
                         dòng 108 (confirmation = true ở dòng 128) --%>
              </div>

              <c:set var="fnbPrefNoteKey" value="prefs.noteSelect"/><%-- Khoá câu nhắc của khung hồ sơ (prefs.noteSelect) --%>
              <%@ include file="_guest-preferences.jspf" %><%-- Chèn khung "Xem hồ sơ ăn uống & sức khoẻ" (link /health/profile) --%>

              <div class="fnb-card fnb-card--soft"><%-- Thẻ thông tin gói --%>
                <h3 class="fnb-side-title"><fmt:message key="ms.includedTitle"/><%-- VI: Gói của bạn gồm những gì? --%></h3>
                <p class="fnb-muted fnb-small" style="margin:0"><fmt:message key="ms.includedBody"><fmt:param value="${fn:escapeXml(plan.stay.packageName)}"/><fmt:param value="${fn:escapeXml(gh:mealPlan(plan.stay.includedMealPlan, L))}"/></fmt:message></p><%-- "Gói <tên gói> gồm…" --%>
              </div>
            </aside>
          </div>
        </form>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="_guest-footer.jspf" %><%-- Chèn footer khách --%>
<script src="${ctx}/js/fnb.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb.js: đổi ngày tại chỗ, nút +/−, gửi form ở nền, hiệu ứng --%>
<script src="${ctx}/js/fnb-lock.js?v=${fnbAssetVersion}-l1"></script><%-- Nạp fnb-lock.js: tự làm mờ nút sau 5 phút --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
