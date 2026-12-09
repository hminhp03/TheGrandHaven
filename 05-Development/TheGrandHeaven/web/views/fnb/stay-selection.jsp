<%--
  stay-selection.jsp — "Chọn biệt thự để đặt món"
  Module 4 · UC16, UC19 · Actor: Guest · Nguyễn Đức Cảnh
  Hiện khi một tài khoản đang ở từ hai villa trở lên (mỗi villa một booking, một gói ăn, một hoá đơn riêng).
  Dữ liệu: "stays" (List<ActiveStay>), "selectedStayId" (Integer | null), "stayTarget" (meals | alacarte),
           "stayDate" (yyyy-MM-dd | rỗng), "blockingError", "fnbLang".
  Chọn một thẻ → /fnb/{stayTarget}?stay={room_booking_id}; server kiểm tra phòng thuộc khách (BR-03).
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%-- Khai báo trang JSP: HTML, UTF-8 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><%-- Nạp JSTL core (c:) --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %><%-- Nạp JSTL fmt --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%-- Nạp JSTL functions (fn:) --%>
<%@ taglib prefix="gh" uri="/WEB-INF/fnb.tld" %><%-- Nạp hàm riêng Module 4 (gh:) --%>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="${fnbLang == 'vi' ? 'vi' : 'en'}" class="fnb-guest-root"><%-- Thẻ html, lang theo fnbLang --%>
<head><%-- Phần đầu --%>
  <%@ include file="_head.jspf" %><%-- Chèn _head.jspf --%>
  <title><fmt:message key="page.stays.title"/><%-- VI: Chọn biệt thự để đặt món --%> · The Grand Haven</title>
</head><%-- Hết phần đầu --%>
<body class="fnb-page fnb-guest"><%-- Thân trang khách --%>
<c:set var="fnbStep" value="select"/><%-- Bước hiện tại = select --%>
<%@ include file="_guest-header.jspf" %><%-- Chèn header khách --%>
<%-- Ảnh treo hai bên như các trang Ẩm thực khác: bấm chọn biệt thự, fnb.js chỉ thay phần giữa nên ảnh phải có sẵn ở đây --%>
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
<%@ include file="_guest-gallery.jspf" %><%-- Chèn dây ảnh polaroid --%>

<section class="fnb-intro"><%-- Đoạn mở đầu --%>
  <div class="fnb-wrap"><%-- Khung căn giữa --%>
    <div class="fnb-intro__text"><%-- Tiêu đề, lời dẫn --%>
      <p class="fnb-intro__script"><fmt:message key="page.stays.script"/><%-- VI: Mỗi biệt thự, một bàn ăn riêng. --%></p>
      <h1 class="fnb-intro__title"><fmt:message key="page.stays.title"/><%-- VI: Chọn biệt thự để đặt món --%></h1>
      <p class="fnb-intro__lead"><fmt:message key="page.stays.lead"/><%-- VI: Bạn đang lưu trú ở nhiều biệt thự. Hãy chọn biệt thự muốn đặt món — mỗi biệt thự có gói ăn và hoá đơn riêng. --%></p>
    </div>
  </div>
</section>

<main class="fnb-main" id="fnb-content"><%-- Vùng nội dung chính --%>
  <div class="fnb-wrap"><%-- Khung căn giữa --%>
    <c:choose><%-- Chọn: --%>
      <c:when test="${empty stays}"><%-- Không có villa nào đang ở --%>
        <div class="fnb-card fnb-blank"><%-- Thẻ thông báo --%>
          <p class="fnb-blank__script"><fmt:message key="blank.script"/><%-- VI: Chúng tôi mong được đón tiếp bạn. --%></p>
          <h2 class="fnb-card__title"><fmt:message key="blank.dining"/><%-- VI: Ẩm thực sẽ mở khi bạn đã nhận phòng --%></h2>
          <p class="fnb-muted"><c:out value="${empty blockingError ? '' : blockingError}"/><c:if test="${empty blockingError}"><fmt:message key="error.M4-003"/><%-- VI: Bạn không có kỳ lưu trú đang diễn ra vào ngày này. --%></c:if></p>
        </div>
      </c:when>
      <c:otherwise><%-- Có villa: --%>
        <ul class="fnb-stays" role="list"><%-- Danh sách thẻ villa --%>
          <c:forEach var="stay" items="${stays}"><%-- Lặp qua các villa đang ở (stays, do StaySelectServlet đặt) --%>
            <c:set var="isCurrent" value="${selectedStayId == stay.roomBookingId}"/><%-- Villa đang được chọn? --%>
            <li class="fnb-stay ${isCurrent ? 'is-current' : ''}"><%-- Thẻ villa; đang chọn thì nổi bật --%>
              <div class="fnb-stay__head"><%-- Đầu thẻ --%>
                <div>
                  <div class="fnb-eyebrow"><fmt:message key="common.villa"/><%-- VI: Biệt thự --%></div>
                  <div class="fnb-stay__villa"><c:out value="${stay.villaNumber}"/></div><%-- Số villa --%>
                </div>
                <c:if test="${isCurrent}"><span class="fnb-stay__badge"><fmt:message key="stays.current"/><%-- VI: Đang chọn --%></span></c:if>
              </div>
              <dl class="fnb-stay__facts"><%-- Các thông tin: kỳ ở, gói, số khách --%>
                <div><dt><fmt:message key="stays.package"/><%-- VI: Gói nghỉ dưỡng --%></dt><dd><c:out value="${stay.packageName}"/></dd></div>
                <div>
                  <dt><fmt:message key="stays.meals"/><%-- VI: Bữa trong gói --%></dt>
                  <dd><%-- Giá trị --%>
                    <c:choose><%-- Chọn: --%>
                      <c:when test="${empty stay.mealKeys}"><fmt:message key="stays.noMeals"/><%-- VI: Không có bữa cố định · chỉ gọi thêm món --%></c:when>
                      <c:otherwise><c:forEach var="mealKey" items="${stay.mealKeys}" varStatus="st"><fmt:message key="stays.meal.${mealKey}"/><%-- VI: Bữa sáng | Bữa trưa | Bữa tối | Trưa hoặc tối --%><c:if test="${not st.last}"> · </c:if></c:forEach></c:otherwise>
                    </c:choose>
                  </dd>
                </div>
                <div><dt><fmt:message key="days.yourStay"/><%-- VI: Kỳ nghỉ --%></dt><dd><c:out value="${gh:stayRange(stay, L)}"/> · <fmt:message key="intro.nightsGuests"><fmt:param value="${stay.nights}"/><fmt:param value="${stay.guestCount}"/></fmt:message></dd></div>
              </dl>
              <%-- [ĐIỀU HƯỚNG] THẺ chọn phòng (mỗi phòng 1 thẻ) — bấm để vào trang đích
                   → Đích            : GET /fnb/${stayTarget}?stay=<room_booking_id>&date=<ngày>  (stayTarget =
                       meals hoặc alacarte, do StaySelectServlet.java dòng 113 đặt để JSP biết sẽ mở trang đặt món
                           hay gọi thêm)
                   → Nếu meals       : PreselectMealServlet.java doGet() dòng 108 để mở trang chọn món hoặc trang xác
                       nhận → meal-selection.jsp
                   → Nếu alacarte    : OrderAlacarteServlet.java doGet() dòng 101 để mở trang gọi thêm
                       → alacarte-selection.jsp
                   → (Trang này do StaySelectServlet.java doGet() dòng 76 để hiện trang chọn villa, forward
                       dòng 125; khách chỉ có 0–1 phòng
                       thì bị redirect thẳng ở dòng 104)
                   → Chứng minh      : bấm nút → thanh địa chỉ đổi thành
                       /fnb/${stayTarget}?stay=<room_booking_id>&date=<ngày> ; F12 > Network thấy GET Status 200
                       (Ctrl+click để mở link thật trong tab mới). Mở code theo dòng "Servlet xử lý" ở trên. --%>
<%-- DatMonBietThu-1 → fnb.js dòng 1158 --%>              <a class="fnb-btn fnb-btn--primary fnb-btn--block" href="${ctx}/fnb/${stayTarget}?stay=${stay.roomBookingId}${empty stayDate ? '' : '&amp;date='}${fn:escapeXml(stayDate)}">
              <%-- Nút chọn villa này: mở trang đặt món hoặc gọi thêm cho đúng villa
                   → PreselectMealServlet.java dòng 67 (/fnb/meals) để Tomcat chọn đúng servlet nhận /fnb/meals hoặc
                       OrderAlacarteServlet.java dòng 60
                     (/fnb/alacarte) --%>
                <fmt:message key="stays.choose"/><%-- VI: Đặt món cho biệt thự này --%> <span aria-hidden="true">→</span>
              </a>
            </li>
          </c:forEach>
        </ul>
        <p class="fnb-stays__note"><fmt:message key="stays.note"/><%-- VI: Bạn có thể đổi sang biệt thự khác bất cứ lúc nào bằng nút “Đổi biệt thự” ở đầu trang Ẩm thực. --%></p>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="_guest-footer.jspf" %><%-- Chèn footer khách --%>
<script src="${ctx}/js/fnb.js?v=${fnbAssetVersion}"></script><%-- Nạp fnb.js --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
