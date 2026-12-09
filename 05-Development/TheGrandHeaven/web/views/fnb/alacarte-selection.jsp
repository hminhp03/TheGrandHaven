<%--
  alacarte-selection.jsp — Figma 26 "À-la-carte Selection"
  Module 4 · UC19 · Actor: Guest · Nguyễn Đức Cảnh
  Dữ liệu: "plan" (DayPlanResponse), "menu" (FilteredMenuResponse), "serveWith",
           "serveOptions" (MealTime.name() → giờ phục vụ), "fnbError", "blockingError", "fnbLang".
  UC19: thực đơn KHÔNG lọc theo hồ sơ — khách xem nhãn "Contains"; phí cộng vào folio của villa.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: xuất HTML, mã hoá UTF-8 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp JSTL core, tiền tố c: --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt (fmt:message đọc fnb_en/vi.properties) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions (fn:escapeXml chống chèn mã) --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4 tiền tố gh: (WEB-INF/fnb.tld → FnbI18nUtil) --%>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}" class="fnb-guest-root"><%-- Thẻ html, lang theo fnbLang --%>
<head><%-- Phần đầu --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf --%>
  <title><fmt:message key="page.alacarte.title"/><%-- VI: Gọi thêm món --%> · The Grand Haven</title>
</head><%-- Hết phần đầu --%>
<body class="fnb-page fnb-guest"><%-- Thân trang khách --%>
<c:set var="fnbStep" value="alacarte"/><%-- Bước hiện tại = alacarte (thanh bước đánh dấu "Gọi thêm") --%>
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

<c:set var="fnbPageKey" value="alacarte"/><%-- Khoá trang = alacarte --%>
<%@ include file="_guest-intro.jspf" %><%-- Chèn đoạn mở đầu --%>

<main class="fnb-main" id="fnb-content"><%-- Vùng nội dung chính (không có data-fnb-view → fnb.js biết là trang gọi thêm) --%>
  <div class="fnb-wrap"><%-- Khung căn giữa --%>
    <c:if test="${not empty fnbError}"><%-- Có lỗi (servlet đặt fnbError khi đặt món thất bại) thì… --%>
      <div class="fnb-alert fnb-alert--error" role="alert"><span class="fnb-alert__icon">!</span><div><c:out value="${fnbError}"/></div></div><%-- …hiện hộp đỏ --%>
    </c:if>

    <c:choose><%-- Chọn: --%>
      <c:when test="${empty plan or empty menu}"><%-- Chưa có villa hoặc thực đơn → thẻ chưa mở --%>
        <div class="fnb-card fnb-blank"><%-- Thẻ thông báo --%>
          <p class="fnb-blank__script"><fmt:message key="blank.script"/><%-- VI: Chúng tôi mong được đón tiếp bạn. --%></p>
          <h2 class="fnb-card__title"><fmt:message key="blank.alacarte"/><%-- VI: Gọi thêm món sẽ mở khi bạn đã nhận phòng --%></h2>
          <p class="fnb-muted"><c:out value="${empty blockingError ? '' : blockingError}"/><c:if test="${empty blockingError}"><fmt:message key="error.M4-003"/><%-- VI: Bạn không có kỳ lưu trú đang diễn ra vào ngày này. --%></c:if></p>
        </div>
      </c:when>
      <c:otherwise><%-- Có dữ liệu: --%>
        <%-- [ĐIỀU HƯỚNG] FORM gọi thêm món — nút submit gửi POST /fnb/alacarte
             → Servlet xử lý   : OrderAlacarteServlet.java doPost() dòng 131 để kiểm tra rồi lưu đơn gọi thêm
             → Lưu xong        : redirect GET /fnb/meals/confirmation?date=... (OrderAlacarteServlet.java dòng 180
                 để chuyển sang trang xác nhận)
             → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /fnb/alacarte Status
                 302, Response Headers > Location = trang kế tiếp (ghi ở dòng "Thành công / Lưu xong / Sau khi đổi"
                 ở trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại trang, POST trả 4xx. --%>
<%-- GoiThemTinhTien-2 → fnb.js dòng 838 | Dòng này: form gọi thêm, gửi POST /fnb/alacarte (món, số lượng, ngày, bữa, _csrf) --%>        <form method="post" action="${ctx}/fnb/alacarte" id="fnbAlacarteForm" autocomplete="off">
        <%-- 2 gọi thêm: form gửi đơn gọi thêm món (POST)
             Gửi: _csrf, stay, date, serveWith, qty_<mã món>; fnb.js dòng 838 bắt submit, gửi bằng fetch
             → 3: OrderAlacarteServlet.java dòng 60 (@WebServlet) để Tomcat chọn đúng servlet nhận
                 /fnb/alacarte → 4: doPost dòng 131 để kiểm tra rồi lưu đơn gọi thêm --%>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><%-- Ô ẩn mã chống giả mạo (session csrfToken, FnbGuard.java dòng 193) --%>
          <%-- BR-07: phí vào folio của đúng phòng của trang này (khách ở nhiều villa) --%>
          <input type="hidden" name="stay" value="${fn:escapeXml(plan.stay.roomBookingId)}">
          <%-- Ô ẩn stay: mã villa để tính tiền món gọi thêm vào đúng villa
               → OrderAlacarteServlet.java dòng 167 để chọn villa tính tiền đọc qua FnbGuard.selectedStay --%>
          <div class="fnb-grid"><%-- Lưới 2 cột --%>
            <div class="fnb-stack"><%-- Cột trái --%>
              <div class="fnb-feature"><%-- Ảnh giới thiệu bếp Ember --%>
                <img src="${ctx}/images/ember-kitchen-785.png" alt="Ember"><%-- Ảnh --%>
                <div class="fnb-feature__body"><%-- Chữ giới thiệu --%>
                  <div class="fnb-eyebrow fnb-eyebrow--light"><fmt:message key="ac.eyebrow"/><%-- VI: Gọi thêm · Bếp Ember --%></div>
                  <h2 class="fnb-feature__title"><fmt:message key="ac.featureTitle"/><%-- VI: Vườn, biển &amp; lửa --%></h2>
                  <p class="fnb-feature__meta"><c:out value="${gh:longDate(plan.date, L)}"/> · <fmt:message key="common.villa"/><%-- VI: Biệt thự --%> <c:out value="${plan.stay.villaNumber}"/> · <fmt:message key="ac.featureMeta"/><%-- VI: phục vụ cùng bữa bạn chọn --%></p>
                </div>
              </div>

              <div class="fnb-card fnb-menu-card"><%-- Thẻ thực đơn --%>
                <div class="fnb-toolbar"><%-- Thanh công cụ --%>
                  <label class="fnb-search"><%-- Ô tìm món --%>
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg><%-- Biểu tượng kính lúp --%>
<%-- TimMonGoiThem-1 → fnb.js dòng 337 --%>                    <input type="search" id="fnbSearch" placeholder="<fmt:message key='ac.search'/>" aria-label="<fmt:message key='ac.search'/>"><%-- Ô gõ tìm (id fnbSearch); fnb.js dòng 337 lọc khi gõ --%>
                  </label>
                  <span class="fnb-toolbar__count"><span id="fnbCount"><c:out value="${fn:length(menu.items)}"/></span> <fmt:message key="js.items"/><%-- VI: món --%> · <span id="fnbCatLabel"><fmt:message key="js.allCategories"/><%-- VI: Tất cả nhóm món --%></span></span>
                </div>
                <div class="fnb-filters" role="tablist" aria-label="<fmt:message key='ac.categories'/>"><%-- Hàng chip nhóm món --%>
                  <%-- [HÀNH VI JS] NÚT lọc nhóm "Tất cả"
                       → KHÔNG chuyển trang. Chạy bằng JavaScript:
                       → Xử lý           : web/js/fnb.js dòng 283 (đánh dấu nút đang chọn, đặt activeFilter) rồi gọi
                           để đổi bộ lọc món
                           applyFilter() dòng 227
                       → Kết quả         : ẩn/hiện các thẻ món theo data-category, cập nhật số món (#fnbCount) và
                           tên nhóm (#fnbCatLabel)
                       → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                           Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ChipTatCa-1 → fnb.js dòng 283 --%>                  <button type="button" class="fnb-filter is-active" data-filter=""><fmt:message key="ac.allItems"/><%-- VI: Tất cả --%></button>
                  <c:forEach var="category" items="${menu.categories}"><%-- Lặp qua các nhóm món (menu.categories) --%>
                    <%-- [HÀNH VI JS] NÚT lọc theo từng nhóm món (tạo bằng c:forEach, mỗi nhóm một nút; chữ lấy từ
                         gh:category)
                         → KHÔNG chuyển trang. Xử lý: web/js/fnb.js dòng 283 để đổi bộ lọc món → applyFilter()
                             dòng 227 để lọc món theo nút đang chọn (giống nút
                             "Tất cả")
                         → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                             Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ChipNhomMon-1 → fnb.js dòng 283 --%>                    <button type="button" class="fnb-filter" data-filter="${fn:escapeXml(category)}" data-label="${fn:escapeXml(gh:category(category, L))}"><c:out value="${gh:category(category, L)}"/></button><%-- Chip một nhóm; fnb.js dòng 283 lọc theo data-filter --%>
                  </c:forEach>
                </div>
                <%@ include file="_diet-legend.jspf" %><%-- Chèn chú thích ký hiệu chế độ ăn --%>
                <p class="fnb-note fnb-note--soft"><fmt:message key="ac.notFiltered"/><%-- VI: Danh sách này không lọc theo hồ sơ sức khoẻ. Hãy xem dòng “Có chứa” ở từng món và báo đội ngũ bếp về dị ứng — có thể nhiễm chéo. --%></p>

                <div class="fnb-dishgrid" id="fnbGrid"><%-- Lưới món (id fnbGrid) --%>
                  <c:forEach var="item" items="${menu.items}"><%-- Lặp qua món gọi thêm (menu.items, do ExtraFbServiceImpl.getAlacarteMenu trả về) --%>
                    <article class="fnb-tile is-zero" data-category="${fn:escapeXml(item.category)}"<%-- Ô món; data-category để lọc nhóm --%>
                             data-search="${fn:escapeXml(fn:toLowerCase(item.itemName))} ${fn:escapeXml(fn:toLowerCase(item.description))} ${fn:escapeXml(fn:toLowerCase(gh:dish(item.itemName, L)))} ${fn:escapeXml(fn:toLowerCase(gh:dishDesc(item.itemName, item.description, L)))}"<%-- data-search: chuỗi để tìm (tên, mô tả, nhóm, chữ thường) --%>
                             data-name="${fn:escapeXml(gh:dish(item.itemName, L))}" data-price="${fn:escapeXml(item.price)}"><%-- data-name, data-price: fnb.js dùng vẽ giỏ và tính tiền --%>
                      <figure class="fnb-tile__media"><%-- Khung ảnh --%>
                        <img src="${ctx}/${fn:escapeXml(gh:dishImage(dishImg, item.itemName))}" alt="${fn:escapeXml(gh:dish(item.itemName, L))}" loading="lazy"<%-- Ảnh món --%>
                             onerror="this.onerror=null;this.src='${ctx}/images/fnb/dishes/_placeholder.svg'"><%-- Lỗi ảnh thì dùng ảnh thay thế --%>
                        <span class="fnb-tile__cat"><c:out value="${gh:category(item.category, L)}"/></span><%-- Nhãn nhóm món --%>
                        <b class="fnb-tile__plan" hidden>✓ <fmt:message key="ac.added"/><%-- VI: Đã thêm --%></b>
                      </figure>
                      <div class="fnb-tile__head"><%-- Hàng tên + giá --%>
                        <h3 class="fnb-tile__name"><c:out value="${gh:dish(item.itemName, L)}"/></h3><%-- Tên món đã dịch --%>
                        <span class="fnb-price"><c:out value="${item.priceLabel}"/></span><%-- Giá đã định dạng --%>
                      </div>
                      <c:if test="${not empty item.description}"><%-- Có mô tả thì… --%>
                        <div class="fnb-ingr"><%-- …khung thành phần --%>
                          <span class="fnb-ingr__label"><fmt:message key="common.ingredients"/><%-- VI: Nguyên liệu --%></span>
                          <ul class="fnb-ingr__list"><c:forEach var="part" items="${fn:split(gh:dishDesc(item.itemName, item.description, L), '·')}"><li><c:out value="${fn:trim(part)}"/></li></c:forEach></ul><%-- …danh sách thành phần (tách theo dấu ·) --%>
                        </div>
                      </c:if>
                      <div class="fnb-tags"><%-- Nhãn chế độ ăn --%>
                        <c:set var="tagSrc" value="${item.tagCodes}"/><%@ include file="_diet-tags.jspf" %><%-- Chèn nhãn VG/DF/GF --%>
                        <c:if test="${not empty item.containsLabel}"><span class="fnb-contains"><fmt:message key="common.contains"/><%-- VI: Có chứa --%> <c:out value="${gh:allergens(item.containsLabel, L)}"/></span></c:if>
                      </div>
                      <div class="fnb-tile__foot"><%-- Chân ô món (nút Thêm / bộ +/−) --%>
                        <span><fmt:message key="ac.perItem"/><%-- VI: Giá mỗi món --%></span>
                        <%-- [HÀNH VI JS] NÚT "Thêm" trên thẻ món
                             → KHÔNG gửi server. Xử lý: web/js/fnb.js dòng 273 để thêm món vào giỏ — đặt ô số của
                                 thẻ món = 1 rồi phát
                                 'input' (giỏ bên phải tự cập nhật)
                             → Chỉ khi bấm nút gửi đơn (ac.submit) mới POST /fnb/alacarte
                             → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                                 Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- NutThem-1 → fnb.js dòng 273 --%>                        <button type="button" class="fnb-btn fnb-btn--primary fnb-add" data-add><span aria-hidden="true">+</span> <fmt:message key="ac.add"/><%-- VI: Thêm --%></button>
                        <%-- Nút "+ Thêm": cho món vào giỏ; type="button" nên không gửi form
                             fnb.js dòng 273 đặt số lượng = 1 rồi vẽ lại giỏ (renderCart dòng 169) --%>
                        <span class="fnb-stepper" data-stepper><%-- Bộ đếm số lượng --%>
                          <%-- [HÀNH VI JS] NÚT "−" trên thẻ món
                               → KHÔNG gửi server. Xử lý: web/js/fnb.js dòng 261 (giảm ô số 1, min 0) để cộng/trừ số
                                   suất
                               → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                                   Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- BotSuatGoiThem-1 → fnb.js dòng 261 --%>                          <button type="button" data-step="-1" aria-label="<fmt:message key='ms.removeOne'/>">−</button><%-- Nút − (fnb.js dòng 261) --%>
                          <%-- Nút − giảm 1 phần, không gửi form
                               fnb.js dòng 258 trừ 1 vào ô số lượng, dòng 334 vẽ lại giỏ và tổng tiền --%>
<%-- OSoGoiThem-1 → fnb.js dòng 334 --%>                          <input type="number" min="0" max="10" inputmode="numeric" name="qty_${fn:escapeXml(item.menuItemId)}" value="0"
                          <%-- Ô số lượng của một món gọi thêm (0 đến 10), tên qty_<mã món>
                               → OrderAlacarteServlet.java dòng 155 gom các ô qty_ để gom các ô qty_ thành danh
                                   sách món --%>
                                 aria-label="${fn:escapeXml(gh:dish(item.itemName, L))}"><%-- Tên món cho trình đọc màn hình --%>
                          <%-- [HÀNH VI JS] NÚT "+" trên thẻ món
                               → KHÔNG gửi server. Xử lý: web/js/fnb.js dòng 261 (tăng ô số 1, max 10) để cộng/trừ
                                   số suất
                               → Chứng minh      : bấm nút → giao diện đổi ngay, thanh địa chỉ KHÔNG đổi. F12 >
                                   Network: không có request mới. Mở code theo dòng "Xử lý" ở trên. --%>
<%-- ThemSuatGoiThem-1 → fnb.js dòng 261 --%>                          <button type="button" data-step="1" aria-label="<fmt:message key='ms.addOne'/>">+</button><%-- Nút + (fnb.js dòng 261) --%>
                          <%-- Nút + tăng 1 phần, không gửi form
                               fnb.js dòng 258 cộng 1 vào ô số lượng, dòng 334 vẽ lại giỏ và tổng tiền --%>
                        </span>
                      </div>
                    </article>
                  </c:forEach>
                </div>
                <c:if test="${empty menu.items}"><p class="fnb-empty"><fmt:message key="ac.unavailable"/><%-- VI: Thực đơn gọi thêm hiện chưa phục vụ. --%></p></c:if>
              </div>
              <p class="fnb-legend"><fmt:message key="ac.prices"/><%-- VI: Giá tính bằng VND. --%></p>
              <div class="fnb-pair"><%-- Hàng 2 thẻ phụ --%>
                <div class="fnb-card fnb-card--soft"><%-- Thẻ "đã lên kế hoạch hôm nay" --%>
                  <div class="fnb-eyebrow"><fmt:message key="ac.stayIncluded"/><%-- VI: Các bữa trong gói vẫn giữ nguyên --%></div>
                  <h3 class="fnb-side-title" style="margin-top:6px"><fmt:message key="ac.already"/><%-- VI: Đã có trong kế hoạch ngày này --%></h3>
                  <c:set var="anyPlanned" value="false"/><%-- Biến: có món nào đã đặt chưa --%>
                  <div class="fnb-rows"><%-- Danh sách --%>
                    <c:forEach var="meal" items="${plan.meals}"><%-- Lặp qua 3 bữa --%>
                      <c:if test="${meal.hasOrder}"><%-- Bữa đã có đơn thì… --%>
                        <c:set var="anyPlanned" value="true"/><%-- …đánh dấu có --%>
                        <div class="fnb-row"><span><c:out value="${gh:meal(meal.mealKey, L)}"/> <small><c:out value="${gh:time(meal.serveTime, L)}"/></small></span><span><c:forEach var="line" items="${meal.lines}" varStatus="st"><c:out value="${gh:dish(line.itemName, L)}"/> × <c:out value="${line.quantity}"/>${st.last ? '' : ', '}</c:forEach></span></div><%-- …dòng bữa + giờ + số suất --%>
                      </c:if>
                    </c:forEach>
                    <c:forEach var="extra" items="${plan.extras}"><%-- Lặp qua đơn gọi thêm --%>
                      <c:set var="anyPlanned" value="true"/><%-- Đánh dấu có --%>
                      <div class="fnb-row"><span><c:out value="${extra.orderCode}"/> <small><c:out value="${gh:meal(extra.serveWithKey, L)}"/> <c:out value="${gh:clock(extra.serveAt, L)}"/></small></span><span><c:out value="${extra.totalLabel}"/></span></div><%-- Dòng mã đơn + bữa + giờ --%>
                    </c:forEach>
                  </div>
                  <c:if test="${not anyPlanned}"><p class="fnb-muted fnb-small" style="margin:0"><fmt:message key="ac.nothingPlanned"/><%-- VI: Chưa có gì cho ngày này. --%></p></c:if>
                </div>

                <c:set var="fnbPrefNoteKey" value="prefs.noteAlacarte"/><%-- Khoá câu nhắc khung hồ sơ --%>
                <%@ include file="_guest-preferences.jspf" %><%-- Chèn khung "Xem hồ sơ ăn uống & sức khoẻ" --%>
              </div>
            </div>

            <aside class="fnb-aside"><%-- Cột phải --%>
              <div class="fnb-card fnb-plan fnb-order" id="fnbOrder"><%-- Thẻ giỏ hàng (fnb.js renderCart vẽ nội dung) --%>
                <div class="fnb-confirm__head" style="margin-bottom:0"><%-- Đầu thẻ --%>
                  <div><%-- Tiêu đề --%>
                    <div class="fnb-eyebrow"><fmt:message key="ac.yourOrder"/><%-- VI: Đơn của bạn --%></div>
                    <h2 class="fnb-plan__title"><fmt:message key="ac.selected"/><%-- VI: Món đã chọn --%></h2>
                  </div>
                  <span class="fnb-chip" id="fnbCartChip">0 <fmt:message key="js.items"/><%-- VI: món --%></span>
                </div>
                <div class="fnb-addbox"><%-- Khung chọn ngày và bữa --%>
                  <label for="fnbDate"><fmt:message key="ac.day"/><%-- VI: Ngày --%></label>
                  <%-- Chỉ từ hôm nay tới ngày cuối kỳ lưu trú; data-meals = các bữa chưa tới giờ phục vụ (fnb-alacarte-date.js) --%>
<%-- ChonNgayGiao-1 → fnb-alacarte-date.js dòng 35 --%>                  <select class="fnb-select" id="fnbDate" name="date" data-fnb-acdate>
                  <%-- Ô chọn ngày giao món, tên date; fnb-alacarte-date.js đổi danh sách bữa khi đổi ngày
                       → OrderAlacarteServlet.java dòng 149 để đọc ngày giao món đọc bằng getParameter("date") --%>
                    <c:forEach var="d" items="${acDates}"><%-- Lặp qua các ngày còn đặt được (acDates do servlet tính, dòng 257) --%>
                      <option value="${fn:escapeXml(d.key)}" data-meals="${fn:escapeXml(d.value)}" ${d.key == plan.isoDate ? 'selected' : ''}><c:out value="${gh:longDateIso(d.key, L)}"/></option><%-- Một ngày; data-meals = các bữa còn mở của ngày đó --%>
                    </c:forEach>
                  </select><%-- Hết ô chọn ngày --%>
                  <label for="fnbServe"><fmt:message key="ac.serveWith"/><%-- VI: Phục vụ cùng --%></label>
<%-- ChonBuaPhucVu-1 → gửi cùng nút G: alacarte-selection.jsp dòng 251 --%>                  <select class="fnb-select" id="fnbServe" name="serveWith"><%-- Ô chọn "phục vụ cùng bữa" (tên serveWith, gửi lên doPost) --%>
                    <c:forEach var="opt" items="${serveOptions}"><%-- Lặp qua 3 bữa (serveOptions) --%>
                      <c:set var="optOpen" value="${fn:contains(acMeals, opt.key)}"/><%-- Bữa này còn mở không (có trong acMeals) --%>
                      <option value="${fn:escapeXml(opt.key)}" ${opt.key == serveWith ? 'selected' : ''} ${optOpen ? '' : 'disabled hidden'}><c:out value="${gh:meal(opt.key, L)}"/> · <c:out value="${gh:time(opt.value, L)}"/></option><%-- Một bữa; không còn mở thì ẩn và khoá --%>
                    </c:forEach>
                  </select><%-- Hết ô chọn bữa --%>
                  <c:if test="${empty acDates}"><%-- Không còn ngày nào đặt được thì… --%>
                    <p class="fnb-note fnb-note--alert"><fmt:message key="ac.noDates"/><%-- VI: Kỳ lưu trú không còn bữa nào để gọi thêm món. --%></p>
                  </c:if>
                  <p><fmt:message key="ac.delivered"><fmt:param value="${fn:escapeXml(plan.stay.villaNumber)}"/></fmt:message></p><%-- "Món sẽ được mang tới villa <số>" --%>
                </div>
                <div id="fnbCart"><p class="fnb-empty"><fmt:message key="js.cartEmpty"/><%-- VI: Chưa có món nào. Hãy chọn món ăn hoặc đồ uống trong thực đơn. --%></p></div>
                <div class="fnb-total"><span><fmt:message key="plan.extrasTotal"/><%-- VI: Tổng gọi thêm --%></span><b id="fnbCartTotal">0 VNĐ</b></div>
                <%-- [ĐIỀU HƯỚNG] NÚT gửi đơn gọi thêm (ac.submit) — type=submit của form fnbAlacarteForm
                     → Đích            : POST /fnb/alacarte
                     → Servlet xử lý   : OrderAlacarteServlet.java doPost() dòng 131 để kiểm tra rồi lưu đơn gọi thêm
                     → Thành công      : redirect /fnb/meals/confirmation?date=... (dòng 180 để chuyển sang trang
                         xác nhận)
                         → meal-order-confirmation.jsp
                     → Bị khóa khi giỏ trống (acDates rỗng)
                     → Chứng minh      : F12 > Network (tick Preserve log), bấm nút: thấy POST /fnb/alacarte
                         Status 302, Response Headers > Location = trang kế tiếp (ghi ở dòng "Thành công / Lưu xong
                         / Sau khi đổi" ở trên), rồi GET Status 200. Nếu lỗi nghiệp vụ thì KHÔNG có 302: ở lại
                         trang, POST trả 4xx. --%>
<%-- GoiThemTinhTien-1 → dòng 61 --%>                <button type="submit" class="fnb-btn fnb-btn--primary fnb-btn--block" id="fnbCartSubmit"${empty acDates ? ' disabled' : ''}><fmt:message key="ac.submit"/><%-- VI: Gọi thêm · Tính vào biệt thự --%></button>
                <%-- 1 gọi thêm: nút submit "Gọi thêm · Tính vào biệt thự", bấm là gửi form
                     fnb.js dòng 838 bắt submit, gửi POST /fnb/alacarte bằng fetch
                     → 2: alacarte-selection.jsp dòng 61 để gửi đơn gọi thêm --%>
                <p class="fnb-plan__foot"><fmt:message key="ac.chargedFoot"/><%-- VI: Cộng vào hoá đơn biệt thự và thanh toán khi trả phòng. Không cần thanh toán riêng. --%></p>
                <%-- [ĐIỀU HƯỚNG] NÚT "Quay lại" (ac.back)
                     → Đích            : GET /fnb/meals?date=<ngày>
                     → Servlet xử lý   : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc trang
                         xác nhận
                     → Trang hiển thị : meal-selection.jsp (VIEW_SELECTION dòng 64, forward dòng 284)
                     → Chứng minh      : bấm nút → thanh địa chỉ đổi thành /fnb/meals?date=<ngày> ; F12 >
                         Network thấy GET Status 200 (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng
                         "Servlet xử lý" ở trên. --%>
<%-- QuayLaiChonMon-1 → fnb.js dòng 1158 --%>                <a class="fnb-btn fnb-btn--ghost fnb-btn--block fnb-btn--back" href="${ctx}/fnb/meals?date=${fn:escapeXml(plan.isoDate)}"><fmt:message key="ac.back"/><%-- VI: Quay lại chọn món trong ngày --%></a>
              </div>

            </aside>
          </div>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="_guest-footer.jspf" %><%-- Chèn footer khách --%>
<script src="${ctx}/js/fnb.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb.js (giỏ, lọc, tìm, gửi form ở nền) --%>
<script src="${ctx}/js/fnb-alacarte-date.js?v=${fnbAssetVersion}-d1"></script><%-- Nạp fnb-alacarte-date.js (ngày ↔ bữa) --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
