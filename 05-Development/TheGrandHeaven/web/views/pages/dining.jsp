<%@ page contentType="text/html;charset=UTF-8" language="java" %><%-- Khai báo trang JSP: HTML, UTF-8, ngôn ngữ Java --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %><%-- Nạp JSTL core (c:) --%>
<%@ taglib uri="/WEB-INF/fnb.tld" prefix="gh" %><%-- Nạp hàm riêng Module 4 (gh:, WEB-INF/fnb.tld) --%>
<c:choose><%-- Chọn ngôn ngữ trang: --%>
  <c:when test="${empty sessionScope.lang}"><%-- Session chưa có lang thì… --%>
    <c:set var="currentLang" value="en" scope="request"/><%-- …dùng tiếng Anh --%>
  </c:when>
  <c:otherwise><%-- Có rồi thì… --%>
    <c:set var="currentLang" value="${sessionScope.lang}" scope="request"/><%-- …dùng ngôn ngữ trong session --%>
  </c:otherwise>
</c:choose>
<!DOCTYPE html><%-- Khai báo HTML5 --%>
<html lang="en"><%-- Thẻ html --%>
<head><%-- Phần đầu --%>
  <meta charset="UTF-8"><%-- Mã hoá UTF-8 --%>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"><%-- Hiển thị đúng trên điện thoại --%>
  <title>Dining - The Grand Haven</title><%-- Tiêu đề tab --%>
  <link rel="preconnect" href="https://fonts.googleapis.com"><%-- Kết nối sớm tới Google Fonts --%>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin><%-- … --%>
  <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@300;400;500;600&family=Noto+Serif+Display:ital,wght@0,400;0,500;1,400&family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet"><%-- Nạp font chữ --%>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css"><%-- Nạp CSS chung của website --%>
  <%@ include file="/views/fragments/site-chrome-style.jspf" %><%-- Chèn CSS khung header/footer chung --%>
  <style><%-- Mở khối CSS riêng của trang Ẩm thực --%>
    *, *::before, *::after { box-sizing: border-box; }<%-- Tính kích thước gồm cả viền --%>
    html, body { margin: 0; padding: 0; background: #F7F3EC; overflow-x: hidden; }<%-- Bỏ lề trang, nền kem, chặn cuộn ngang --%>
    p { margin: 0; }<%-- Bỏ lề đoạn văn --%>
    a { color: inherit; text-decoration: none; }<%-- Link không gạch chân --%>
    .page-root { width: 100%; min-height: 100vh; position: relative; }<%-- Khung gốc của trang --%>

    /* Song ngữ: hiện bản theo body[data-lang] (i18n.js đổi thuộc tính này khi bấm VIE / EN, không tải lại trang) */
    body[data-lang^="vi"] .i-en, body:not([data-lang^="vi"]) .i-vi { display: none !important; }<%-- Song ngữ: chỉ hiện chữ đúng ngôn ngữ (body[data-lang]) --%>

    /* ===== Module 4 · Ẩm thực tại The Grand Haven ===== */
    .lx { --paper: #F7F3EC; --stone: #EDE6D9; --ink: #24231C; --muted: #6E6A5D; --olive: #5F5B42; --olive-2: #716C50; --brass: #B08D57; --night: #1F201A;<%-- Bảng màu của trang (biến CSS) --%>
      font-family: 'Inter', system-ui, sans-serif; color: var(--ink); font-size: 16px; }<%-- Font và cỡ chữ mặc định --%>
    .lx h1, .lx h2, .lx h3 { font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-weight: 300; letter-spacing: -.02em; margin: 0; color: inherit; }<%-- Kiểu tiêu đề h1–h3 --%>
    .lx img { display: block; max-width: 100%; }<%-- Ảnh co theo khung --%>
    .lx a:focus-visible, .lx summary:focus-visible { outline: 2px solid var(--brass); outline-offset: 4px; }<%-- Viền khi dùng bàn phím --%>
    .lx-kicker { font-size: 13px; letter-spacing: .08em; color: var(--brass); margin-bottom: 22px; }<%-- Dòng chữ nhỏ trên tiêu đề --%>

    .lx-btn { display: inline-flex; align-items: center; justify-content: center; min-height: 54px; padding: 0 38px;<%-- Kiểu nút chính (Đặt món ngay) --%>
      background: var(--olive); color: #fff; font-size: 14px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase;<%-- …màu, chữ in hoa --%>
      border-radius: 2px; transition: background-color .25s; }<%-- …bo góc, hiệu ứng đổi màu --%>
    .lx-btn:hover { background: #4C4934; }<%-- Rê chuột: tối hơn --%>
    .lx a.lx-btn, .lx a.lx-btn:visited, .lx button.lx-btn { color: #fff !important; text-decoration: none !important; border: 0; cursor: pointer; font-family: 'Inter', sans-serif; }<%-- Ép màu chữ trắng cho nút (thắng CSS chung) --%>
    .lx a.lx-btn--light, .lx a.lx-btn--light:visited { color: #24231C !important; }<%-- Nút sáng: chữ tối --%>
    .lx a.lx-link, .lx a.lx-link:visited, .lx .lx-link--btn { color: #5F5B42 !important; }<%-- Màu link chữ --%>
    .lx .lx-link--btn { background: none; border: 0; border-bottom: 1px solid rgba(95,91,66,.45); padding: 0 0 3px; font: inherit; font-size: 15px; font-weight: 500; cursor: pointer; }<%-- Kiểu nút dạng link (Hé lộ thực đơn) --%>
    .lx-center--two { display: flex; align-items: center; justify-content: center; gap: 30px; flex-wrap: wrap; }<%-- Hàng 2 nút căn giữa --%>
    .lx-btn--light { background: #fff; color: var(--ink); }<%-- Nút sáng --%>
    .lx-btn--light:hover { background: var(--stone); }<%-- Rê chuột nút sáng --%>
    .lx-link { font-size: 15px; font-weight: 500; color: var(--olive); padding-bottom: 3px; border-bottom: 1px solid rgba(95,91,66,.45); transition: border-color .25s, color .25s; }<%-- Kiểu link gạch chân --%>
    .lx-link:hover { color: var(--brass); border-color: var(--brass); }<%-- Rê chuột link --%>
    .lx-actions { display: flex; align-items: center; gap: 30px; flex-wrap: wrap; margin-top: 40px; }<%-- Hàng nút dưới tiêu đề --%>

    /* Hero */
    .lx-hero { display: grid; grid-template-columns: minmax(0, 1.15fr) minmax(0, .85fr); min-height: 640px; background: var(--paper); }<%-- Phần hero: 2 cột chữ + ảnh --%>
    .lx-hero__copy { padding: 110px 40px 96px max(296px, calc((100vw - 1240px) / 2)); display: flex; flex-direction: column; justify-content: center; }<%-- Cột chữ --%>
    .lx-hero h1 { font-size: clamp(34px, 3.3vw, 52px); line-height: 1.18; letter-spacing: -.025em; font-weight: 300; }<%-- Cỡ tiêu đề lớn --%>
    .lx-h1-l { display: block; }<%-- Mỗi dòng tiêu đề một khối --%>
    .lx-h1-l--soft { color: #8A7A55; }<%-- Dòng tiêu đề màu nhạt --%>
    .lx-hero__lead { margin-top: 28px; font-size: 18px; line-height: 1.75; color: var(--muted); max-width: 46ch; }<%-- Đoạn dẫn --%>
    .lx-hero__img { position: relative; overflow: hidden; min-height: 520px; }<%-- Cột ảnh --%>
    .lx-hero__img img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }<%-- Ảnh phủ kín cột --%>

    /* Intro */
    .lx-intro { max-width: 980px; margin: 0 auto; padding: 136px 48px 120px; text-align: center; }<%-- Đoạn giới thiệu căn giữa --%>
    .lx-intro p { font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-size: clamp(24px, 2.4vw, 32px); line-height: 1.5; color: var(--olive); font-weight: 300; letter-spacing: -.01em; }<%-- Chữ lớn --%>

    .lx-head { max-width: 1240px; margin: 0 auto 56px; padding: 0 48px; display: flex; justify-content: space-between; align-items: end; gap: 48px; }<%-- Đầu mỗi phần: tiêu đề + mô tả --%>
    .lx-head h2 { font-size: clamp(36px, 3.8vw, 56px); line-height: 1.05; }<%-- Cỡ tiêu đề phần --%>
    .lx-head p { max-width: 42ch; font-size: 16px; line-height: 1.7; color: var(--muted); }<%-- Mô tả phần --%>
    .lx-head--center { flex-direction: column; align-items: center; text-align: center; gap: 18px; }<%-- Biến thể căn giữa --%>

    /* Ba khoảnh khắc */
    .lx-moments { padding-bottom: 140px; }<%-- Phần 3 bữa trong ngày --%>
    .lx-moments__grid { max-width: 1240px; margin: 0 auto; padding: 0 48px; display: grid; grid-template-columns: repeat(3, 1fr); gap: 40px; }<%-- Lưới 3 cột --%>
    .lx-moment__img { overflow: hidden; }<%-- Khung ảnh --%>
    .lx-moment__img img { width: 100%; aspect-ratio: 4 / 5; object-fit: cover; transition: transform 1.2s ease; }<%-- Ảnh tỉ lệ 4:5 --%>
    .lx-moment:hover .lx-moment__img img { transform: scale(1.04); }<%-- Rê chuột: phóng nhẹ ảnh --%>
    .lx-moment__meta { display: flex; align-items: baseline; gap: 14px; margin: 26px 0 10px; padding-bottom: 14px; border-bottom: 1px solid #DDD4C3; font-size: 13px; color: var(--muted); }<%-- Hàng giờ + tên bữa --%>
    .lx-moment__time { font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-size: 30px; color: var(--brass); line-height: 1; }<%-- Giờ (7:00, 12:00, 18:30) --%>
    .lx-moment h3 { font-size: 30px; line-height: 1.15; }<%-- Tiêu đề bữa --%>
    .lx-moment p { margin: 12px 0 22px; font-size: 15px; line-height: 1.75; color: var(--muted); }<%-- Mô tả bữa --%>

    /* Món */
    .lx-menu { background: var(--stone); padding: 128px 0 120px; }<%-- Phần món nổi bật --%>
    .lx-menu__grid { max-width: 1240px; margin: 0 auto; padding: 0 48px; display: grid; grid-template-columns: repeat(3, 1fr); gap: 48px 40px; }<%-- Lưới 3 cột --%>
    .lx-dish { margin: 0; }<%-- Khung món --%>
    .lx-dish img { width: 100%; aspect-ratio: 16 / 10; object-fit: cover; }<%-- Ảnh món 16:10 --%>
    .lx-dish figcaption { margin-top: 16px; font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-size: 24px; line-height: 1.25; }<%-- Tên món --%>
    .lx-dish figcaption span { display: block; font-family: 'Inter', sans-serif; font-size: 12px; letter-spacing: .08em; color: var(--brass); margin-bottom: 6px; }<%-- Dòng phụ dưới tên --%>
    .lx-center { text-align: center; margin-top: 64px; }<%-- Khối căn giữa --%>

    /* Dành riêng cho bạn */
    .lx-care { max-width: 1240px; margin: 0 auto; padding: 140px 48px; display: grid; grid-template-columns: 1fr 1.1fr; gap: 96px; align-items: center; }<%-- Phần "Dành riêng cho bạn": 2 cột --%>
    .lx-care__img img { width: 100%; aspect-ratio: 580 / 640; object-fit: cover; }<%-- Ảnh --%>
    .lx-care h2 { font-size: clamp(34px, 3.4vw, 50px); line-height: 1.08; max-width: 18ch; }<%-- Tiêu đề --%>
    .lx-care__list { list-style: none; margin: 34px 0 0; padding: 0; }<%-- Danh sách lợi ích --%>
    .lx-care__list li { position: relative; padding: 18px 0 18px 34px; border-top: 1px solid #DDD4C3; font-size: 16px; line-height: 1.7; color: var(--muted); }<%-- Mỗi dòng có gạch trên --%>
    .lx-care__list li::before { content: ""; position: absolute; left: 4px; top: 27px; width: 12px; height: 7px; border-left: 1.5px solid var(--brass); border-bottom: 1.5px solid var(--brass); transform: rotate(-45deg); }<%-- Dấu ✓ vẽ bằng viền --%>

    /* Các bước */
    .lx-steps { background: var(--night); color: #F1ECE1; }<%-- Phần các bước: nền tối --%>
    .lx-steps__inner { max-width: 1240px; margin: 0 auto; padding: 120px 48px; }<%-- Khung trong --%>
    .lx-steps h2 { font-size: clamp(34px, 3.6vw, 52px); line-height: 1.08; max-width: 20ch; }<%-- Tiêu đề --%>
    .lx-steps ol { list-style: none; margin: 56px 0 56px; padding: 0; display: grid; grid-template-columns: repeat(3, 1fr); gap: 48px; }<%-- Danh sách 3 bước --%>
    .lx-steps li { display: flex; gap: 22px; padding-top: 26px; border-top: 1px solid rgba(241,236,225,.2); }<%-- Mỗi bước --%>
    .lx-step__n { font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-size: 46px; line-height: .9; color: var(--brass); }<%-- Số thứ tự lớn --%>
    .lx-steps h3 { font-size: 26px; line-height: 1.2; }<%-- Tên bước --%>
    .lx-steps p { margin-top: 10px; font-size: 15px; line-height: 1.7; color: rgba(241,236,225,.68); }<%-- Mô tả bước --%>

    /* FAQ */
    .lx-faq { max-width: 880px; margin: 0 auto; padding: 136px 48px 140px; }<%-- Phần hỏi đáp --%>
    .lx-faq h2 { font-size: clamp(34px, 3.4vw, 48px); margin-bottom: 36px; text-align: center; }<%-- Tiêu đề --%>
    .lx-faq__item { border-top: 1px solid #DDD4C3; }<%-- Mỗi câu có gạch trên --%>
    .lx-faq__item:last-of-type { border-bottom: 1px solid #DDD4C3; }<%-- Câu cuối có gạch dưới --%>
    .lx-faq__item summary { list-style: none; cursor: pointer; position: relative; padding: 26px 48px 26px 0; font-family: 'Be Vietnam Pro', 'Inter', sans-serif; font-size: 24px; }<%-- Dòng câu hỏi (bấm để mở) --%>
    .lx-faq__item summary::-webkit-details-marker { display: none; }<%-- Ẩn mũi tên mặc định --%>
    .lx-faq__item summary::before, .lx-faq__item summary::after { content: ""; position: absolute; right: 8px; top: 50%; width: 16px; height: 1.5px; background: var(--olive); transition: transform .25s; }<%-- Dấu + vẽ bằng 2 gạch --%>
    .lx-faq__item summary::after { transform: rotate(90deg); }<%-- Gạch dọc của dấu + --%>
    .lx-faq__item[open] summary::after { transform: rotate(0deg); }<%-- Đang mở: thành dấu − --%>
    .lx-faq__item p { padding: 0 48px 28px 0; font-size: 16px; line-height: 1.75; color: var(--muted); }<%-- Câu trả lời --%>

    /* Kêu gọi cuối */
    .lx-final { position: relative; min-height: 560px; display: flex; align-items: center; justify-content: center; overflow: hidden; background: var(--night); text-align: center; }<%-- Phần kêu gọi cuối: ảnh nền --%>
    .lx-final__img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }<%-- Ảnh phủ kín --%>
    .lx-final__veil { position: absolute; inset: 0; background: rgba(20,20,14,.55); }<%-- Lớp tối phủ ảnh --%>
    .lx-final__copy { position: relative; max-width: 860px; padding: 96px 32px; color: #fff; }<%-- Chữ trên ảnh --%>
    .lx-final h2 { font-size: clamp(34px, 4vw, 56px); line-height: 1.12; margin-bottom: 40px; }<%-- Tiêu đề --%>

    @media (max-width: 1200px) and (min-width: 981px) { .lx-hero__copy { padding-left: 290px; } }<%-- Màn 981–1200px: lùi lề chữ hero --%>
    @media (max-width: 980px) {<%-- Màn ≤ 980px (máy tính bảng, điện thoại): --%>
      .lx-hero { grid-template-columns: 1fr; }<%-- …hero 1 cột --%>
      .lx-hero__copy { padding: 300px 20px 48px; }<%-- …lề chữ hero --%>
      .lx-hero__img { min-height: 360px; }<%-- …ảnh hero thấp hơn --%>
      .lx-intro { padding: 88px 20px 72px; }<%-- …lề phần giới thiệu --%>
      .lx-head { flex-direction: column; align-items: flex-start; gap: 16px; padding: 0 20px; margin-bottom: 36px; }<%-- …đầu phần xếp dọc --%>
      .lx-head--center { align-items: center; }<%-- …căn giữa --%>
      .lx-moments__grid, .lx-menu__grid { grid-template-columns: 1fr; padding: 0 20px; gap: 48px; }<%-- …lưới 1 cột --%>
      .lx-menu__grid { grid-template-columns: 1fr 1fr; gap: 28px 16px; }<%-- …lưới món 2 cột --%>
      .lx-dish figcaption { font-size: 19px; }<%-- …chữ tên món nhỏ hơn --%>
      .lx-moments { padding-bottom: 96px; }<%-- …lề dưới --%>
      .lx-menu { padding: 88px 0; }<%-- …lề phần món --%>
      .lx-care { grid-template-columns: 1fr; gap: 44px; padding: 96px 20px; }<%-- …phần dành riêng 1 cột --%>
      .lx-steps__inner { padding: 88px 20px; }<%-- …lề phần các bước --%>
      .lx-steps ol { grid-template-columns: 1fr; gap: 28px; }<%-- …các bước 1 cột --%>
      .lx-faq { padding: 96px 20px; }<%-- …lề hỏi đáp --%>
    }
    @media (prefers-reduced-motion: reduce) { .lx-btn, .lx-moment__img img, .lx-faq__item summary::after { transition: none; } .lx-moment:hover .lx-moment__img img { transform: none; } }<%-- Người dùng tắt chuyển động: bỏ hiệu ứng --%>

    /* ===== Cuốn thực đơn (dialog) ===== */
    html.mb-lock { overflow: hidden; }<%-- Khoá cuộn trang khi sổ thực đơn mở --%>
    .mb { font-family: 'Inter', system-ui, sans-serif; border: 0; padding: 0; margin: auto; background: transparent; width: min(1180px, calc(100vw - 32px)); max-height: calc(100vh - 32px); color: #EFE9DC; overflow: visible; }<%-- Hộp thoại sổ thực đơn (<dialog class=mb>) --%>
    .mb::backdrop { background: rgba(14,14,10,.72); backdrop-filter: blur(3px); }<%-- Nền tối mờ phía sau --%>
    .mb[open] .mb-frame { animation: mb-open .5s cubic-bezier(.2,.7,.2,1); }<%-- Sổ hiện lên có hiệu ứng --%>
    @keyframes mb-open { from { opacity: 0; transform: translateY(24px) scale(.97); } to { opacity: 1; transform: none; } }<%-- Hiệu ứng mở sổ: trượt lên + phóng --%>
    .mb-sr { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); }<%-- Chữ chỉ cho trình đọc màn hình --%>
    .mb-frame { position: relative; display: flex; flex-direction: column; max-height: calc(100vh - 32px); }<%-- Khung sổ --%>
    .mb-close { position: absolute; top: -14px; right: -14px; z-index: 3; width: 44px; height: 44px; border-radius: 50%; border: 0; cursor: pointer;<%-- Nút ✕ đóng sổ --%>
      background: #EFE9DC; color: #24231C; font-size: 26px; line-height: 1; box-shadow: 0 6px 20px rgba(0,0,0,.35); }<%-- …màu, bóng --%>
    /* [HIỆU ỨNG #16] KHUNG SÁCH 3D — perspective 2400px tạo chiều sâu để tờ giấy lật nhìn như đang cong ra phía người xem.
     */
    .mb-book { position: relative; perspective: 2400px; overflow-y: auto; border-radius: 6px; box-shadow: 0 40px 90px rgba(0,0,0,.55); background: #1E1F1A; }<%-- Khung sách 3D (perspective) --%>
    .mb-spread { display: none; grid-template-columns: 1fr 1fr; min-height: min(720px, calc(100vh - 140px)); position: relative; }<%-- Mỗi cặp trang; mặc định ẩn --%>
    .mb-spread.is-current { display: grid; }<%-- Cặp trang đang xem thì hiện --%>
    .mb-spread::after { content: ""; position: absolute; top: 0; bottom: 0; left: 50%; width: 70px; transform: translateX(-50%); pointer-events: none;<%-- Bóng gáy sách ở giữa --%>
      background: linear-gradient(90deg, rgba(0,0,0,0) 0%, rgba(0,0,0,.38) 48%, rgba(255,255,255,.04) 52%, rgba(0,0,0,0) 100%); }<%-- …màu chuyển gáy --%>
    .mb-spread.turn-next .mb-page:last-child { animation: mb-flip-next .6s ease; transform-origin: left center; }<%-- Hiệu ứng lật tới (kiểu cũ) --%>
    .mb-spread.turn-prev .mb-page:first-child { animation: mb-flip-prev .6s ease; transform-origin: right center; }<%-- Hiệu ứng lật lui (kiểu cũ) --%>
    @keyframes mb-flip-next { from { transform: rotateY(-75deg); opacity: .3; } to { transform: none; opacity: 1; } }<%-- Keyframes lật tới --%>
    @keyframes mb-flip-prev { from { transform: rotateY(75deg); opacity: .3; } to { transform: none; opacity: 1; } }<%-- Keyframes lật lui --%>
    /* Lật trang như sách thật: một tờ giấy xoay quanh gáy, mặt trước = trang cũ, mặt sau = trang mới */
    /* [HIỆU ỨNG #16] LỚP LẬT TRANG — .mb-flip (khung 3D phủ lên sách), .mb-flip__leaf (tờ giấy xoay quanh gáy: lật tới = xoay quanh mép trái nửa phải, lật lui = ngược lại), .mb-flip__face--front / --back (mặt trước / mặt sau, mặt sau xoay sẵn 180°), .mb-flip__under (nửa trang cũ nằm dưới). JS: hàm show() dòng 766.
     */
    .mb-flip { position: absolute; left: 0; right: 0; top: 0; z-index: 2; pointer-events: none; perspective: 2600px; }<%-- Lớp lật trang phủ lên sách --%>
    .mb-flip__under { position: absolute; top: 0; bottom: 0; width: 50%; overflow: hidden; }<%-- Nửa trang bên dưới --%>
    .mb-flip__under::after { content: ""; position: absolute; inset: 0; background: rgba(0,0,0,.55); opacity: 0; animation: mb-under-shade var(--mb-flip-ms) ease-in-out forwards; }<%-- Bóng tối dần trên nửa dưới --%>
    .mb-flip__leaf { position: absolute; top: 0; bottom: 0; width: 50%; transform-style: preserve-3d; will-change: transform; }<%-- Tờ giấy xoay quanh gáy --%>
    .mb-flip--next .mb-flip__leaf { left: 50%; transform-origin: left center; animation: mb-leaf-next var(--mb-flip-ms) cubic-bezier(.45,.05,.3,1) forwards; }<%-- Lật tới: xoay tờ phải sang trái --%>
    .mb-flip--prev .mb-flip__leaf { left: 0; transform-origin: right center; animation: mb-leaf-prev var(--mb-flip-ms) cubic-bezier(.45,.05,.3,1) forwards; }<%-- Lật lui: xoay tờ trái sang phải --%>
    .mb-flip__face { position: absolute; inset: 0; overflow: hidden; backface-visibility: hidden; -webkit-backface-visibility: hidden; background: #23241E; }<%-- Mặt tờ giấy (ẩn mặt sau) --%>
    .mb-flip__face--back { transform: rotateY(180deg); }<%-- Mặt sau xoay 180° --%>
    .mb-flip__face > .mb-page { height: 100%; box-sizing: border-box; }<%-- Trang trong mặt tờ --%>
    .mb-flip__face::after { content: ""; position: absolute; inset: 0; pointer-events: none; opacity: 0; animation: mb-face-shade var(--mb-flip-ms) ease-in-out forwards; }<%-- Bóng trên mặt tờ khi lật --%>
    .mb-flip--next .mb-flip__face--front::after { background: linear-gradient(90deg, rgba(0,0,0,.05), rgba(0,0,0,.55)); }<%-- Bóng mặt trước khi lật tới --%>
    .mb-flip--next .mb-flip__face--back::after  { background: linear-gradient(270deg, rgba(0,0,0,.05), rgba(0,0,0,.55)); }<%-- Bóng mặt sau khi lật tới --%>
    .mb-flip--prev .mb-flip__face--front::after { background: linear-gradient(270deg, rgba(0,0,0,.05), rgba(0,0,0,.55)); }<%-- Bóng mặt trước khi lật lui --%>
    .mb-flip--prev .mb-flip__face--back::after  { background: linear-gradient(90deg, rgba(0,0,0,.05), rgba(0,0,0,.55)); }<%-- Bóng mặt sau khi lật lui --%>
    .mb-flip__under > .mb-page { height: 100%; box-sizing: border-box; }<%-- Trang ở nửa dưới --%>
    /* [HIỆU ỨNG #16] KEYFRAMES LẬT TRANG — mb-leaf-next: tờ giấy quay 0° → −180° (sang trang sau); mb-leaf-prev: 0° → 180° (về trang trước); mb-face-shade / mb-under-shade: đổ bóng mờ đậm dần rồi nhạt khi giấy lật.
     */
    @keyframes mb-leaf-next { 0% { transform: rotateY(0); } 100% { transform: rotateY(-180deg); } }<%-- Keyframes tờ quay 0 → −180° --%>
    @keyframes mb-leaf-prev { 0% { transform: rotateY(0); } 100% { transform: rotateY(180deg); } }<%-- Keyframes tờ quay 0 → 180° --%>
    @keyframes mb-face-shade { 0% { opacity: 0; } 50% { opacity: 1; } 100% { opacity: 0; } }<%-- Keyframes bóng mặt tờ --%>
    @keyframes mb-under-shade { 0% { opacity: .45; } 100% { opacity: 0; } }<%-- Keyframes bóng nửa dưới --%>
    .mb-spread.mb-fade { animation: mb-fade .35s ease; }<%-- Hiệu ứng mờ dần khi nhảy trang qua mục lục --%>
    @keyframes mb-fade { from { opacity: 0; } to { opacity: 1; } }<%-- Keyframes mờ dần --%>
    .mb-page { padding: 46px 52px 40px; background:<%-- Một trang sổ: lề và nền giấy tối --%>
        radial-gradient(120% 90% at 50% 0%, rgba(255,255,255,.05), rgba(255,255,255,0) 60%),<%-- …vân sáng --%>
        repeating-linear-gradient(115deg, rgba(255,255,255,.012) 0 2px, rgba(0,0,0,.012) 2px 4px), #23241E; }<%-- …vân giấy --%>
    .mb-page__head { margin-bottom: 26px; padding-bottom: 18px; border-bottom: 1px solid rgba(239,233,220,.16); }<%-- Đầu trang --%>
    .mb-page__head h3 { font-family: 'Noto Serif Display', Georgia, serif; font-style: italic; font-weight: 400; font-size: 42px; line-height: 1.1; color: #D9B97C; margin: 0; }<%-- Tên mục (chữ nghiêng) --%>
    .mb-page__head p { margin-top: 10px; font-size: 13px; letter-spacing: .04em; color: rgba(239,233,220,.62); }<%-- Dòng phụ --%>
    /* .mb-page để thắng .mb-list của portal.css (Module 2: nền trắng, bo góc) khi khách đã đăng nhập */
    .mb-page .mb-list { list-style: none; margin: 0; padding: 0; display: grid; gap: 18px; overflow: visible; border: 0; border-radius: 0; background: none; box-shadow: none; }<%-- Danh sách món trong trang --%>
    .mb-dish { display: grid; grid-template-columns: 100px 1fr; gap: 20px; align-items: center; }<%-- Một món: ảnh tròn + chữ --%>
    .mb-dish__plate { width: 100px; height: 100px; border-radius: 50%; overflow: hidden; box-shadow: 0 10px 24px rgba(0,0,0,.45); background: #EDE6D9; }<%-- Đĩa ảnh tròn --%>
    .mb-dish__plate img { width: 100%; height: 100%; object-fit: cover; transform: scale(1.55); }<%-- Ảnh món --%>
    .mb-dish__body b, .mb-line__name b { display: block; font-family: 'Noto Serif Display', Georgia, serif; font-weight: 500; font-size: 20px; line-height: 1.25; color: #F6F1E6; }<%-- Tên món --%>
    .mb-dish__body i, .mb-line i { display: block; margin-top: 5px; font-style: normal; font-size: 13.5px; line-height: 1.55; color: rgba(239,233,220,.8); }<%-- Mô tả món --%>
    .mb-dish__tags { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; margin-top: 8px; }<%-- Hàng nhãn --%>
    .mb-tag { font-size: 11.5px; padding: 3px 10px; border-radius: 999px; background: rgba(217,185,124,.16); color: #E5C990; }<%-- Nhãn chế độ ăn --%>
    .mb-al { font-size: 11.5px; color: rgba(239,233,220,.66); }<%-- Chữ dị ứng --%>
    .mb-page .mb-list--lines { gap: 0; }<%-- Danh sách dạng dòng --%>
    .mb-line { padding: 13px 0; border-bottom: 1px dashed rgba(239,233,220,.14); }<%-- Một dòng --%>
    .mb-line__name { display: flex; align-items: baseline; gap: 12px; }<%-- Tên + giá --%>
    .mb-line__name b { font-size: 17px; }<%-- Cỡ tên --%>
    /* Set Á – Âu: thêm ảnh tròn nhỏ cạnh tên món (ảnh lấy từ Admin qua gh:dishImage) */
    .mb-line--img { display: grid; grid-template-columns: 100px 1fr; gap: 20px; align-items: center; }<%-- Dòng có ảnh tròn --%>
    .mb-line__plate { width: 100px; height: 100px; border-radius: 50%; overflow: hidden; box-shadow: 0 10px 24px rgba(0,0,0,.45); background: #EDE6D9; }<%-- Đĩa ảnh --%>
    .mb-line__plate img { width: 100%; height: 100%; object-fit: cover; transform: scale(1.55); }<%-- Ảnh --%>
    .mb-line__text { min-width: 0; }<%-- Phần chữ --%>
    .mb-page--cover { display: flex; flex-direction: column; justify-content: center; text-align: center; border-right: 0;<%-- Trang bìa --%>
      background: radial-gradient(90% 70% at 50% 40%, rgba(217,185,124,.10), rgba(0,0,0,0) 70%), #1D1E19; }<%-- …nền --%>
    .mb-cover__brand { font-family: 'Dancing Script', cursive; font-size: 30px; color: rgba(239,233,220,.7); }<%-- Chữ thương hiệu --%>
    .mb-cover__title { font-family: 'Noto Serif Display', Georgia, serif; font-style: italic; font-size: 84px; font-weight: 400; line-height: 1.05; color: #D9B97C; margin: 18px 0 6px; }<%-- Chữ tiêu đề bìa --%>
    .mb-cover__sub { font-family: 'Noto Serif Display', Georgia, serif; font-style: italic; font-size: 18px; color: rgba(239,233,220,.75); }<%-- Dòng phụ bìa --%>
    .mb-cover__toc { list-style: none; margin: 40px auto 0; padding: 0; width: min(320px, 100%); }<%-- Mục lục --%>
    .mb-cover__toc button { width: 100%; display: flex; justify-content: space-between; align-items: baseline; gap: 12px; padding: 14px 4px; background: none; border: 0;<%-- Mỗi mục lục là nút nhảy trang --%>
      border-bottom: 1px solid rgba(239,233,220,.16); color: #F6F1E6; font-family: 'Noto Serif Display', Georgia, serif; font-size: 20px; cursor: pointer; }<%-- … --%>
    .mb-cover__toc button span { font-family: 'Inter', sans-serif; font-size: 13px; color: #D9B97C; }<%-- Số trang --%>
    .mb-cover__toc button:hover { color: #D9B97C; }<%-- Rê chuột --%>
    .mb-cover__note { margin-top: 32px; font-size: 13px; line-height: 1.6; color: rgba(239,233,220,.55); max-width: 34ch; margin-left: auto; margin-right: auto; }<%-- Ghi chú bìa --%>
    .mb-bar { display: flex; align-items: center; gap: 14px; padding: 16px 4px 0; }<%-- Thanh dưới sổ (‹ Trang 1/4 › · Đặt món) --%>
    .mb-nav { width: 46px; height: 46px; border-radius: 50%; border: 1px solid rgba(239,233,220,.45); background: rgba(20,20,14,.4); color: #EFE9DC; font-size: 26px; line-height: 1; cursor: pointer; }<%-- Nút ‹ › --%>
    .mb-nav:disabled { opacity: .3; cursor: default; }<%-- Nút bị khoá ở trang đầu/cuối --%>
    .mb-count { font-size: 14px; color: rgba(239,233,220,.8); min-width: 90px; text-align: center; }<%-- Chữ "Trang 1/4" --%>
    .mb .mb-order { margin-left: auto; background: #D9B97C !important; color: #1E1F1A !important; }<%-- Nút Đặt món trong sổ --%>
    .mb button:focus-visible, .mb a:focus-visible { outline: 2px solid #D9B97C; outline-offset: 3px; }<%-- Viền khi dùng bàn phím --%>
    @media (max-width: 860px) {<%-- Màn ≤ 860px: --%>
      .mb-spread, .mb-spread.is-current { grid-template-columns: 1fr; }<%-- …mỗi cặp trang 1 cột --%>
      .mb-spread::after { display: none; }<%-- …bỏ bóng gáy --%>
      .mb-page { padding: 34px 22px 30px; }<%-- …lề trang --%>
      .mb-page + .mb-page { border-top: 1px solid rgba(239,233,220,.12); }<%-- …gạch ngăn giữa 2 trang --%>
      .mb-dish { grid-template-columns: 84px 1fr; gap: 14px; }<%-- …món nhỏ hơn --%>
      .mb-dish__plate { width: 84px; height: 84px; }<%-- …đĩa ảnh nhỏ hơn --%>
      .mb-cover__title { font-size: 72px; }<%-- …chữ bìa nhỏ hơn --%>
      .mb-close { top: 8px; right: 8px; }<%-- …nút ✕ vào trong --%>
      .mb .mb-order { padding: 0 16px; min-height: 46px; font-size: 12px; letter-spacing: .08em; white-space: nowrap; }<%-- …nút Đặt món gọn --%>
      .mb-count { min-width: 64px; font-size: 13px; }<%-- …chữ trang nhỏ --%>
      .mb-bar { gap: 8px; }<%-- …thanh dưới gọn --%>
    }
    @media (prefers-reduced-motion: reduce) { .mb[open] .mb-frame, .mb-spread.turn-next .mb-page:last-child, .mb-spread.turn-prev .mb-page:first-child { animation: none; } }<%-- Tắt chuyển động: bỏ hiệu ứng sổ --%>

    /* ===== Đồng hồ đếm ngược tới bữa ăn (góc trái, đi theo màn hình) ===== */
    /* [HIỆU ỨNG #17] KHUNG ĐỒNG HỒ — cố định (position: fixed) góc trái, nền tối mờ có làm nhòe phía sau. Dấu hai chấm giữa các số nhấp nháy mỗi giây nhờ keyframes mc-blink (dòng 268). Trạng thái .is-min (thu gọn) và .is-closed (đã chốt món) ở các dòng bên dưới.
     */
    .mc { position: fixed; left: 20px; top: 100px; z-index: 60; width: 236px; padding: 16px 18px 16px;<%-- Hộp đồng hồ đếm ngược cố định góc trái --%>
      background: rgba(31,32,26,.92); color: #F1ECE1; border: 1px solid rgba(217,185,124,.35); border-radius: 6px;<%-- …nền tối, viền vàng --%>
      box-shadow: 0 16px 40px rgba(20,20,14,.32); font-family: 'Inter', system-ui, sans-serif; backdrop-filter: blur(6px); }<%-- …bóng, làm nhoè nền --%>
    .mc p { margin: 0; }<%-- Bỏ lề đoạn văn --%>
    .mc-label { font-size: 12.5px; line-height: 1.4; color: rgba(241,236,225,.78); padding-right: 22px; }<%-- Dòng "Bữa … bắt đầu sau" --%>
    .mc-digits { display: flex; align-items: baseline; justify-content: space-between; margin-top: 8px;<%-- Hàng số giờ:phút:giây --%>
      font-size: 34px; font-weight: 600; line-height: 1; color: #E2C58C; font-variant-numeric: tabular-nums; letter-spacing: .01em; }<%-- …chữ to, số đều nhau --%>
    .mc-digits span { display: inline-block; min-width: 1.25em; text-align: center; }<%-- Mỗi số --%>
    .mc-digits i { font-style: normal; color: rgba(226,197,140,.55); animation: mc-blink 1s steps(1) infinite; }<%-- Dấu : nhấp nháy --%>
    @keyframes mc-blink { 50% { opacity: .2; } }<%-- Keyframes nhấp nháy --%>
    .mc-units { display: flex; justify-content: space-between; padding: 4px 6px 0 2px; font-size: 10.5px; color: rgba(241,236,225,.5); }<%-- Hàng đơn vị giờ/phút/giây --%>
    .mc-units span { min-width: 3.6em; text-align: center; }<%-- Mỗi đơn vị --%>
    .mc-cut { margin-top: 12px !important; padding-top: 10px; border-top: 1px solid rgba(241,236,225,.14); font-size: 12px; line-height: 1.45; color: rgba(241,236,225,.72); }<%-- Dòng giờ chốt đặt món --%>
    .mc.is-closed .mc-cut { color: #E8B98A; }<%-- Đã chốt thì màu cam --%>
    .mc-sr { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); }<%-- Chữ cho trình đọc màn hình --%>
    .mc a.mc-cta, .mc a.mc-cta:visited { display: flex; align-items: center; justify-content: center; margin-top: 12px; min-height: 38px; border-radius: 3px;<%-- Nút Đặt món trong hộp --%>
      background: #D9B97C; color: #1F201A !important; font-size: 12px; font-weight: 700; letter-spacing: .1em; text-transform: uppercase; text-decoration: none !important; }<%-- …màu --%>
    .mc a.mc-cta:hover { background: #E5C990; }<%-- Rê chuột --%>
    .mc-toggle { position: absolute; top: 8px; right: 8px; width: 26px; height: 26px; border-radius: 50%; border: 1px solid rgba(241,236,225,.25);<%-- Nút thu nhỏ hộp --%>
      background: transparent; color: #F1ECE1; font-size: 16px; line-height: 1; cursor: pointer; }<%-- … --%>
    .mc-toggle:focus-visible, .mc a.mc-cta:focus-visible { outline: 2px solid #D9B97C; outline-offset: 2px; }<%-- Viền khi dùng bàn phím --%>
    .mc.is-min { width: auto; padding: 10px 44px 10px 14px; }<%-- Hộp thu nhỏ --%>
    .mc.is-min .mc-label, .mc.is-min .mc-units, .mc.is-min .mc-cut, .mc.is-min .mc-cta { display: none; }<%-- …ẩn bớt chữ --%>
    .mc.is-min .mc-digits { margin: 0; font-size: 20px; gap: 2px; }<%-- …chỉ còn số --%>
    .mc.is-min .mc-toggle { top: 50%; transform: translateY(-50%); }<%-- …nút ở giữa --%>
    @media (max-width: 760px) {<%-- Màn ≤ 760px: --%>
      .mc { left: 10px; width: 196px; padding: 12px 14px; }<%-- …hộp nhỏ hơn --%>
      .mc-digits { font-size: 27px; }<%-- …số nhỏ hơn --%>
      .mc-cta { display: none !important; }<%-- …ẩn nút Đặt món --%>
    }
    @media (prefers-reduced-motion: reduce) { .mc-digits i { animation: none; } }<%-- Tắt chuyển động: dấu : đứng yên --%>

    /* ===== Chuyển động giống trang chọn món M4 ===== */
    html { background: #F7F3EC; }<%-- Nền kem cho cả trang --%>
    html body.pt-body { background: transparent !important; }<%-- Body trong suốt để thấy nền --%>
    .gd-ambient { position: fixed; inset: 0; z-index: -1; overflow: hidden; pointer-events: none; }<%-- Lớp nền đốm nắng cố định sau nội dung (hiệu ứng #19) --%>
    .gd-sky { position: absolute; inset: 0; overflow: hidden; pointer-events: none; z-index: 0; }<%-- Lớp sao trong vài phần --%>
    .lx-steps, .lx-final { position: relative; }<%-- Phần có lớp sao --%>
    .lx-steps__inner, .lx-final__copy { position: relative; z-index: 1; }<%-- Nội dung nằm trên lớp sao --%>
    .lx-final .gd-sky { z-index: 1; }<%-- Lớp sao phần cuối --%>
    .lx-final__copy { z-index: 2; }<%-- Chữ phần cuối trên cùng --%>
    .gd-amb { position: absolute; pointer-events: none; animation: var(--d, 6s) ease-in-out var(--delay, 0s) infinite; }<%-- Mỗi chấm nhấp nháy theo thời gian riêng (--d, --delay) --%>
    .gd-amb svg { display: block; width: 100%; height: 100%; overflow: visible; }<%-- Hình SVG trong chấm --%>
    .gd-amb--bokeh { border-radius: 50%; background: radial-gradient(circle, rgba(232,190,120,.32) 0%, rgba(232,190,120,.1) 45%, rgba(232,190,120,0) 72%); animation-name: gd-bokeh; }<%-- Đốm nắng --%>
    .gd-amb--star { border-radius: 50%; background: #F6ECD0; box-shadow: 0 0 6px 1px rgba(243,230,196,.7); animation-name: gd-twinkle; }<%-- Ngôi sao --%>
    .gd-amb--sparkle { animation-name: gd-sparkle; }<%-- Sao 4 cánh --%>
    .gd-amb--sparkle path { fill: #E6D29C; filter: drop-shadow(0 0 3px rgba(230,210,156,.7)); }<%-- Màu sao 4 cánh --%>
    @keyframes gd-twinkle { 0%, 100% { opacity: .15; transform: scale(.7); } 50% { opacity: 1; transform: scale(1); } }<%-- Keyframes sao --%>
    @keyframes gd-sparkle { 0%, 100% { opacity: 0; transform: scale(.4) rotate(0deg); } 40% { opacity: 1; transform: scale(1) rotate(20deg); } 70% { opacity: .55; } }<%-- Keyframes sao 4 cánh --%>
    @keyframes gd-bokeh { 0%, 100% { opacity: .2; transform: scale(.94); } 50% { opacity: .55; transform: scale(1.04); } }<%-- Keyframes đốm nắng --%>

    .gd-gallery { display: none; }<%-- Dây ảnh ẩn trên màn nhỏ --%>
    @media (min-width: 1600px) {<%-- Màn ≥ 1600px: hiện dây ảnh hai bên --%>
      .gd-gallery { display: block; position: absolute; height: 0; width: calc((100vw - 1240px) / 2); z-index: 3; pointer-events: none; }<%-- …khung dây --%>
      .gd-gallery--left { left: 0; }<%-- …bên trái --%>
      .gd-gallery--right { right: 0; }<%-- …bên phải --%>
      /* [HIỆU ỨNG #18] DÂY + KẸP + ẢNH trang /dining: .gd-rope (dây thừng), .gd-hang__peg (kẹp gỗ), .gd-hang__card (khung ảnh polaroid màu kem + chú thích chữ viết tay). Không có animation: ảnh đứng yên, chỉ nghiêng sẵn theo biến --rot.
       */
      .gd-rope { position: absolute; left: 50%; top: 0; width: 7px; margin-left: -3.5px; height: var(--gd-rope, 0px);<%-- Sợi dây thừng (dài theo --gd-rope) --%>
        background: repeating-linear-gradient(160deg, #D5BD93 0 3px, #A8885C 3px 6px, #E2CFA9 6px 8px);<%-- …vân dây --%>
        border-radius: 4px; box-shadow: 1px 2px 4px rgba(59,51,38,.18); }<%-- …bo góc --%>
      .gd-rope::before { content: ""; position: absolute; left: 50%; top: -14px; width: 18px; height: 18px; margin-left: -9px;<%-- Vòng treo đầu dây --%>
        border: 3px solid #B08D57; border-radius: 50%; box-shadow: 0 1px 2px rgba(59,51,38,.2); }<%-- … --%>
      .gd-rope::after { content: ""; position: absolute; left: 50%; bottom: -8px; width: 13px; height: 13px; margin-left: -6.5px;<%-- Nút thắt cuối dây --%>
        border-radius: 50%; background: radial-gradient(circle at 35% 35%, #E2CFA9, #A8885C); }<%-- … --%>
      .gd-hang { position: absolute; left: 50%; width: min(calc(100% - 56px), 220px); --x: -50%; --rot: 0deg;<%-- Khung treo một ảnh --%>
        transform: translate(var(--x), 0) rotate(var(--rot)); transform-origin: 50% 0; }<%-- …nghiêng nhẹ --%>
      .gd-hang__peg { position: absolute; left: 50%; top: -14px; width: 12px; height: 32px; margin-left: -6px; z-index: 2;<%-- Kẹp gỗ --%>
        background: linear-gradient(90deg, #B98E62 0 46%, #8C6844 46% 54%, #C49A6C 54% 100%); border-radius: 3px; box-shadow: 0 2px 3px rgba(59,51,38,.3); }<%-- …màu gỗ --%>
      .gd-hang__card { margin: 0; background: #F1E3BF; padding: 9px 9px 7px; border-radius: 3px;<%-- Khung ảnh polaroid --%>
        box-shadow: 0 14px 30px rgba(27,33,29,.18), 0 1px 3px rgba(27,33,29,.12); }<%-- …bóng --%>
      .gd-hang__card img { display: block; width: 100%; aspect-ratio: 4 / 5; object-fit: cover; border-radius: 2px; background: #EDE6D9; }<%-- Ảnh 4:5 --%>
      .gd-hang__card figcaption { margin-top: 6px; text-align: center; font-family: 'Dancing Script', cursive; font-size: 18px; line-height: 1.25; color: #6B6448; }<%-- Chú thích chữ viết tay --%>
    }
    @media (min-width: 1600px) and (max-width: 1799px) { .gd-hang { width: min(calc(100% - 40px), 170px); } .gd-hang__card figcaption { font-size: 15px; } }<%-- Màn 1600–1799px: ảnh nhỏ hơn --%>
    @media (prefers-reduced-motion: reduce) {<%-- Tắt chuyển động: --%>
      .gd-amb { animation: none !important; opacity: .6; }<%-- …chấm đứng yên --%>
    }

    /* Đổi ngôn ngữ: cùng nhịp với chuyển trang vào Ẩm thực (mờ .7s, hiện 1s trễ .35s, nhích lên 10px) */
    /* [HIỆU ỨNG #20] ĐỔI NGÔN NGỮ MỜ DẦN trang /dining — khi đổi EN/VI, trang cũ mờ 0,7 giây rồi trang mới hiện dần 1 giây (View Transition, class gh-vt-lang) và nội dung chính trượt lên nhẹ (gh-lang-in).
     */
    html.gh-vt-lang::view-transition-old(root) { animation: gh-lang-out .7s cubic-bezier(.4, 0, .2, 1) both; }<%-- Đổi ngôn ngữ: trang cũ mờ 0,7 giây --%>
    html.gh-vt-lang::view-transition-new(root) { animation: gh-lang-in 1s cubic-bezier(.22, .61, .36, 1) .35s both; }<%-- …trang mới hiện 1 giây --%>
    html.gh-vt-lang::view-transition-group(gh-header) { animation-duration: .6s; }<%-- …header đổi nhanh hơn --%>
    @keyframes gh-lang-out { to { opacity: 0; } }<%-- Keyframes mờ đi --%>
    @keyframes gh-lang-in { from { opacity: 0; transform: translateY(10px); } }<%-- Keyframes hiện + nhích lên --%>
    main.lx.lx-lang-out { opacity: 0; transition: opacity .35s ease; }<%-- Nội dung mờ đi khi đổi ngôn ngữ (không hỗ trợ View Transition) --%>
    main.lx.lx-lang-in { animation: gh-lang-in 1s cubic-bezier(.22, .61, .36, 1) both; }<%-- Nội dung hiện lại --%>
  </style>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/dining-typography.css?v=20261103-scale-3"><%-- Nạp CSS chữ dùng chung --%>
</head><%-- Hết phần đầu --%>
<body class="pt-body" data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<%-- Thân trang Ẩm thực; data-lang để CSS ẩn/hiện chữ EN/VI, data-ctx để JS ghép đường dẫn --%>
<div class="page-root"><%-- Khung gốc --%>
  <%@ include file="/views/fragments/site-header.jspf" %><%-- Chèn header chung của website --%>

  <%-- [HIỆU ỨNG] === MỤC LỤC HIỆU ỨNG MODULE 4 — tìm bằng từ khóa "[HIỆU ỨNG" hoặc từ khóa tiếng Việt bên dưới ===
       TRANG ĐẶT MÓN CỦA KHÁCH (/fnb/meals, /fnb/alacarte...; màn hình rộng ≥ 1648px mới thấy dây ảnh):
         #1 DÂY THỪNG + KẸP GỖ + ẢNH POLAROID ĐUNG ĐƯA hai bên lề   · từ khóa: dây thừng, kẹp gỗ, ảnh đung đưa,
             fnb-rope, fnb-hang, fnb-swing, fnb-sway
         #2 DÂY DÀI RA KHI CUỘN, ảnh hiện tới đâu đung đưa tới đó      · từ khóa: cuộn trang, dây dài ra,
             revealGallery, --fnb-rope
         #3 LÁ NHIỆT ĐỚI ĐUNG ĐƯA hai bên lề (1500–1647px)             · từ khóa: lá cây, botanical, fnb-sway
         #4 ĐỐM NẮNG / SAO LẤP LÁNH làm nền                           · từ khóa: bokeh, sao lấp lánh, fnb-amb,
             fnb-ambient
         #5 ĐỔI NGÀY: nội dung TRƯỢT + MỜ DẦN, không tải lại trang     · từ khóa: đổi ngày, trượt, fnb-swap,
             navigateMeals
         #6 ĐỔI TUẦN: hàng 7 ô ngày TRƯỢT trái/phải                    · từ khóa: đổi tuần, fnb-days__list, switchWeek
         #7 Ô NGÀY nhấc lên khi rê chuột, đổi màu ngay khi bấm         · từ khóa: ô ngày, fnb-day:hover, is-selected
         #8 HỘP THOẠI "Rời đi mà chưa xác nhận?" hiện dần              · từ khóa: hộp thoại rời trang, confirmLeave,
             fnb-dialog
         #9 THÔNG BÁO NHỎ góc phải dưới trượt vào rồi tự tắt            · từ khóa: toast, thông báo nhỏ, guestToast
        #10 NÚT "THÊM" biến thành bộ +/− khi bấm                       · từ khóa: nút Thêm, stepper, is-zero
        #11 ĐỔI NGÔN NGỮ EN/VI: chữ mờ dần rồi hiện lại, không tải lại · từ khóa: đổi ngôn ngữ, switchLanguage,
            is-translating
        #12 CHUYỂN TRANG MƯỢT giữa các trang (trang cũ mờ, trang M4 hiện) · từ khóa: view-transition, fnb-vt-in,
            fnb-vt-out
        #13 THEO DÕI ĐƠN: chấm nhấp nháy, bước đổi màu, ô nháy viền     · từ khóa: theo dõi đơn, fnb-track, fnbLive,
            refreshStatus
       MÀN BẾP: #14 THẺ ĐƠN NHÁY VIỀN khi vừa chuyển cột (fnb-arrive) · #15 HỘP THOẠI HỎI LẠI Hủy/Xác nhận
           (fnb-confirm-in, askConfirm)
       TRANG GIỚI THIỆU ẨM THỰC CÔNG KHAI (/dining, file views/pages/dining.jsp):
        #16 QUYỂN THỰC ĐƠN LẬT TRANG (Trang 1/4, nút ‹ ›)             · từ khóa: lật trang, thực đơn, mb-flip, menu-book
        #17 ĐỒNG HỒ ĐẾM NGƯỢC tới bữa ăn (giờ : phút : giây)            · từ khóa: đồng hồ đếm ngược, meal-clock,
            mc-digits
        #18 DÂY THỪNG + ẢNH POLAROID trang /dining (ẢNH ĐỨNG YÊN, dây hiện sẵn, KHÔNG đung đưa) · từ khóa: gd-rope,
            gd-hang
        #19 ĐỐM NẮNG / SAO LẤP LÁNH nền trang /dining                  · từ khóa: gd-ambient, gd-sky
        #20 ĐỔI NGÔN NGỮ MỜ DẦN trang /dining                           · từ khóa: gh-vt-lang, gh-lang-in --%>
  <!-- Module 4 · Ẩm thực tại The Grand Haven: trang giới thiệu & đặt món --><%-- Ghi chú HTML --%>
  <main class="lx" data-lang="${currentLang}"><%-- Nội dung chính của trang Ẩm thực --%>
    <section class="lx-hero"><%-- Phần hero --%>
      <div class="lx-hero__copy"><%-- Cột chữ --%>
        <p class="lx-kicker"><span class="i-vi" lang="vi">Ẩm thực tại The Grand Haven</span><span class="i-en" lang="en">Dining at The Grand Haven</span></p><%-- Dòng nhỏ "Ẩm thực tại The Grand Haven" --%>
        <h1><span class="lx-h1-l"><span class="i-vi" lang="vi">Sáng mai ăn gì?</span><span class="i-en" lang="en">What’s for breakfast?</span></span><span class="lx-h1-l lx-h1-l--soft"><span class="i-vi" lang="vi">Bếp chỉ chờ bạn chọn.</span><span class="i-en" lang="en">Your table awaits.</span></span></h1><%-- Tiêu đề lớn --%>
        <p class="lx-hero__lead"><span class="i-vi" lang="vi">Chọn trước từng bữa cho cả kỳ nghỉ chỉ trong vài chạm. Đầu bếp nấu riêng theo khẩu vị và hồ sơ ăn uống của bạn. Việc còn lại của bạn chỉ là ngồi xuống và thưởng thức.</span><span class="i-en" lang="en">Choose every meal of your stay in a few taps. Our chefs cook to your taste and dietary profile. All that is left for you is to sit down and enjoy.</span></p><%-- Đoạn dẫn --%>
        <div class="lx-actions"><%-- Hàng nút --%>
<%-- DatNgayDauTrang-1 → PreselectMealServlet.java dòng 67 --%>          <a class="lx-btn" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a>
          <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
               → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
          <%-- [HIỆU ỨNG #16] NÚT MỞ CUỐN THỰC ĐƠN (1/2) — "Hé lộ thực đơn" (từ khóa: mở thực đơn, hé lộ thực đơn)
               → Bấm: mở hộp thoại <dialog id="menu-book"> (quyển thực đơn lật trang) ngay trên trang, KHÔNG chuyển
                   trang. Hộp hiện lên bằng animation mb-open 0,5 giây (trượt lên 24px, phóng từ 97%).
               → Xử lý: hàm open() dòng 886 (gọi showModal(), khóa cuộn nền) để mở cuốn thực đơn; đăng ký sự
                   kiện ở dòng 898. --%>
<%-- HeLoThucDon-1 → dòng 898 --%>          <button type="button" class="lx-link lx-link--btn" data-open-menu><span class="i-vi" lang="vi">Hé lộ thực đơn</span><span class="i-en" lang="en">Take a look at the menu</span></button><%-- Nút "Hé lộ thực đơn": mở sổ thực đơn (data-open-menu, JS dòng 898) --%>
        </div>
      </div>
      <div class="lx-hero__img"><img src="${pageContext.request.contextPath}/images/feature-image-7372.png" alt="" /></div><%-- Ảnh hero --%>
    </section>

    <section class="lx-intro"><%-- Đoạn giới thiệu --%>
      <p><span class="i-vi" lang="vi">Có những bữa ăn người ta nhớ mãi sau kỳ nghỉ. Bí quyết không nằm ở công thức, mà ở chỗ bếp đã hiểu bạn trước khi bạn kịp ngồi vào bàn.</span><span class="i-en" lang="en">Some meals stay with you long after the holiday. The secret is not the recipe, but a kitchen that knows you before you reach the table.</span></p><%-- Câu giới thiệu --%>
    </section>

    <section class="lx-moments" aria-labelledby="lx-moments-t"><%-- Phần 3 bữa trong ngày --%>
      <div class="lx-head"><%-- Đầu phần --%>
        <h2 id="lx-moments-t"><span class="i-vi" lang="vi">Ba khoảnh khắc mỗi ngày</span><span class="i-en" lang="en">Three moments, every day</span></h2><%-- Tiêu đề "Ba khoảnh khắc mỗi ngày" --%>
        <p><span class="i-vi" lang="vi">Mỗi bữa một khung cảnh. Bạn chỉ cần chọn món, chúng tôi lo phần còn lại.</span><span class="i-en" lang="en">A different setting for each meal. You choose the dish, we take care of the rest.</span></p><%-- Mô tả phần --%>
      </div>
      <div class="lx-moments__grid"><%-- Lưới 3 bữa --%>
        <article class="lx-moment"><%-- Thẻ bữa sáng --%>
          <div class="lx-moment__img"><img src="${pageContext.request.contextPath}/images/image-7366.png" alt="" loading="lazy" /></div><%-- Ảnh bữa sáng --%>
          <div class="lx-moment__meta"><span class="lx-moment__time">7:00</span><span><span class="i-vi" lang="vi">Bữa sáng</span><span class="i-en" lang="en">Breakfast</span> · The Veranda</span></div><%-- Giờ 7:00 · Bữa sáng · The Veranda --%>
          <h3><span class="i-vi" lang="vi">Bình minh trên đầm nước</span><span class="i-en" lang="en">Sunrise over the lagoon</span></h3><%-- Tiêu đề bữa sáng --%>
          <p><span class="i-vi" lang="vi">Trái cây được hái lúc trời còn sương. Món nào sẽ nằm trên bàn bạn sáng mai? Câu trả lời là của bạn.</span><span class="i-en" lang="en">Fruit picked while the dew is still on it. Which dish will be on your table tomorrow? That is for you to decide.</span></p><%-- Mô tả bữa sáng --%>
<%-- DatBuaSang-1 → PreselectMealServlet.java dòng 67 --%>          <a class="lx-link" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món bữa sáng</span><span class="i-en" lang="en">Order breakfast</span></a>
          <%-- Link "Đặt món bữa sáng": link thường, mở trang chọn món hôm nay (đủ 3 bữa)
               Chưa đăng nhập thì FnbGuard.java dòng 90 chuyển sang trang đăng nhập
               → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
        </article>
        <article class="lx-moment"><%-- Thẻ bữa trưa --%>
          <div class="lx-moment__img"><img src="${pageContext.request.contextPath}/images/image-7360.png" alt="" loading="lazy" /></div><%-- Ảnh bữa trưa --%>
          <div class="lx-moment__meta"><span class="lx-moment__time">12:00</span><span><span class="i-vi" lang="vi">Bữa trưa</span><span class="i-en" lang="en">Lunch</span> · Drift</span></div><%-- Giờ 12:00 · Bữa trưa · Drift --%>
          <h3><span class="i-vi" lang="vi">Bữa trưa chân trần trên cát</span><span class="i-en" lang="en">A barefoot lunch on the sand</span></h3><%-- Tiêu đề bữa trưa --%>
          <p><span class="i-vi" lang="vi">Cá vừa lên thuyền buổi sáng, cà ri thơm lá chanh và gió biển. Chỉ cần chọn trước, bàn sẽ chờ bạn dưới dù trắng.</span><span class="i-en" lang="en">The morning’s catch, curry scented with lime leaf and a sea breeze. Choose ahead and a table waits under the white parasols.</span></p><%-- Mô tả bữa trưa --%>
<%-- DatBuaTrua-1 → PreselectMealServlet.java dòng 67 --%>          <a class="lx-link" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món bữa trưa</span><span class="i-en" lang="en">Order lunch</span></a>
          <%-- Link "Đặt món bữa trưa": link thường, mở trang chọn món hôm nay (đủ 3 bữa)
               Chưa đăng nhập thì FnbGuard.java dòng 90 chuyển sang trang đăng nhập
               → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
        </article>
        <article class="lx-moment"><%-- Thẻ bữa tối --%>
          <div class="lx-moment__img"><img src="${pageContext.request.contextPath}/images/image-7354.png" alt="" loading="lazy" /></div><%-- Ảnh bữa tối --%>
          <div class="lx-moment__meta"><span class="lx-moment__time">18:30</span><span><span class="i-vi" lang="vi">Bữa tối</span><span class="i-en" lang="en">Dinner</span> · Ember</span></div><%-- Giờ 18:30 · Bữa tối · Ember --%>
          <h3><span class="i-vi" lang="vi">Lửa than và ánh nến</span><span class="i-en" lang="en">Charcoal and candlelight</span></h3><%-- Tiêu đề bữa tối --%>
          <p><span class="i-vi" lang="vi">Bếp lửa được nhóm khi mặt trời lặn. Phần còn lại của buổi tối, hãy để từng món ăn tự kể.</span><span class="i-en" lang="en">The hearth is lit as the sun goes down. Let each course tell the rest of the evening.</span></p><%-- Mô tả bữa tối --%>
<%-- DatBuaToi-1 → PreselectMealServlet.java dòng 67 --%>          <a class="lx-link" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món bữa tối</span><span class="i-en" lang="en">Order dinner</span></a>
          <%-- Link "Đặt món bữa tối": link thường, mở trang chọn món hôm nay (đủ 3 bữa)
               Chưa đăng nhập thì FnbGuard.java dòng 90 chuyển sang trang đăng nhập
               → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
        </article>
      </div>
    </section>

    <section class="lx-menu" id="lx-menu" aria-labelledby="lx-menu-t"><%-- Phần "Một vài món đang chờ bạn" (#lx-menu) --%>
      <div class="lx-head lx-head--center"><%-- Đầu phần căn giữa --%>
        <h2 id="lx-menu-t"><span class="i-vi" lang="vi">Một vài món đang chờ bạn</span><span class="i-en" lang="en">A few dishes waiting for you</span></h2><%-- Tiêu đề phần --%>
        <p><span class="i-vi" lang="vi">Còn hơn 50 món khác trong thực đơn theo mùa, chỉ hiện ra khi bạn đăng nhập, và đã được lọc sẵn theo khẩu vị của bạn.</span><span class="i-en" lang="en">More than 50 other dishes in the seasonal menu appear once you sign in, already filtered to your palate.</span></p><%-- Mô tả phần --%>
      </div>
      <div class="lx-menu__grid"><%-- Lưới 6 món nổi bật --%>
          <c:if test="${diningAvailability['coconut-chia-tropical-fruit'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món coconut-chia-tropical-fruit khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['coconut-chia-tropical-fruit']['image']}" alt="" loading="lazy" width="480" height="300" />
            <%-- Ảnh món coconut-chia-tropical-fruit; đường dẫn do Admin cấu hình (diningContent), tải khi cuộn tới --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa sáng</span><span class="i-en" lang="en">Breakfast</span></span><c:out value="${gh:dish(diningContent['coconut-chia-tropical-fruit']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
          <c:if test="${diningAvailability['garden-eggs-on-sourdough'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món garden-eggs-on-sourdough khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['garden-eggs-on-sourdough']['image']}" alt="" loading="lazy" width="480" height="300" />
            <%-- Ảnh món garden-eggs-on-sourdough; đường dẫn do Admin cấu hình (diningContent), tải khi cuộn tới --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa sáng</span><span class="i-en" lang="en">Breakfast</span></span><c:out value="${gh:dish(diningContent['garden-eggs-on-sourdough']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
          <c:if test="${diningAvailability['prawn-green-curry'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món prawn-green-curry khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['prawn-green-curry']['image']}" alt="" loading="lazy" width="480" height="300" /><%-- Ảnh món prawn-green-curry (đường dẫn do Admin cấu hình, diningContent) --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa trưa</span><span class="i-en" lang="en">Lunch</span></span><c:out value="${gh:dish(diningContent['prawn-green-curry']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
          <c:if test="${diningAvailability['charred-pumpkin-bowl'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món charred-pumpkin-bowl khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['charred-pumpkin-bowl']['image']}" alt="" loading="lazy" width="480" height="300" />
            <%-- Ảnh món charred-pumpkin-bowl; đường dẫn do Admin cấu hình (diningContent), tải khi cuộn tới --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa trưa</span><span class="i-en" lang="en">Lunch</span></span><c:out value="${gh:dish(diningContent['charred-pumpkin-bowl']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
          <c:if test="${diningAvailability['line-caught-fish'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món line-caught-fish khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['line-caught-fish']['image']}" alt="" loading="lazy" width="480" height="300" /><%-- Ảnh món line-caught-fish (đường dẫn do Admin cấu hình, diningContent) --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa tối</span><span class="i-en" lang="en">Dinner</span></span><c:out value="${gh:dish(diningContent['line-caught-fish']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
          <c:if test="${diningAvailability['hearth-roasted-chicken'] eq true}"><figure class="lx-dish">
          <%-- Chỉ in món hearth-roasted-chicken khi món còn bán (diningAvailability, servlet đọc từ DB) --%>
            <img src="${pageContext.request.contextPath}/${diningContent['hearth-roasted-chicken']['image']}" alt="" loading="lazy" width="480" height="300" />
            <%-- Ảnh món hearth-roasted-chicken; đường dẫn do Admin cấu hình (diningContent), tải khi cuộn tới --%>
            <figcaption><span><span class="i-vi" lang="vi">Bữa tối</span><span class="i-en" lang="en">Dinner</span></span><c:out value="${gh:dish(diningContent['hearth-roasted-chicken']['name'], currentLang)}"/></figcaption><%-- Nhãn bữa + tên món đã dịch --%>
          </figure></c:if><%-- Hết món --%>
      </div>
      <%-- [HIỆU ỨNG #16] NÚT MỞ CUỐN THỰC ĐƠN (2/2) — "Mở cuốn thực đơn" (cùng chức năng với nút "Hé lộ thực đơn")
           → Bấm: mở quyển thực đơn lật trang, KHÔNG chuyển trang. Xử lý: open() dòng 886 để mở cuốn thực đơn;
               đăng ký ở dòng 898. --%>
<%-- MoThucDon-1 → dòng 898 --%><%-- DatNgayCanhThucDon-1 → PreselectMealServlet.java dòng 67 --%>      <div class="lx-center lx-center--two"><button type="button" class="lx-btn" data-open-menu><span class="i-vi" lang="vi">Mở cuốn thực đơn</span><span class="i-en" lang="en">Open the menu</span></button><a class="lx-link" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a></div>
      <%-- Nút "Mở cuốn thực đơn" (JS mở sổ, không chuyển trang) và link "Đặt món ngay"
           Link là link thường → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals,
               doGet dòng 108 --%>
    </section>

    <section class="lx-care" aria-labelledby="lx-care-t"><%-- Phần "Dành riêng cho bạn" --%>
      <div class="lx-care__img"><img src="${pageContext.request.contextPath}/images/chef-image-7417.png" alt="" loading="lazy" /></div><%-- Ảnh đầu bếp --%>
      <div class="lx-care__copy"><%-- Cột chữ --%>
        <p class="lx-kicker"><span class="i-vi" lang="vi">Dành riêng cho bạn</span><span class="i-en" lang="en">Made for you</span></p><%-- Dòng nhỏ --%>
        <h2 id="lx-care-t"><span class="i-vi" lang="vi">Bếp biết bạn dị ứng gì, trước khi bạn kịp nhắc.</span><span class="i-en" lang="en">The kitchen knows your allergies before you mention them.</span></h2><%-- Tiêu đề --%>
        <ul class="lx-care__list"><%-- Danh sách lợi ích --%>
          <li><span class="i-vi" lang="vi">Món chứa chất bạn dị ứng hoặc không hợp chế độ ăn sẽ không bao giờ xuất hiện khi bạn chọn.</span><span class="i-en" lang="en">Dishes with something you are allergic to, or outside your diet, never appear when you choose.</span></li><%-- Lợi ích 1: món dị ứng không xuất hiện --%>
          <li><span class="i-vi" lang="vi">Bếp chỉ thấy dị ứng và chế độ ăn bạn đồng ý chia sẻ. Mọi ghi chú sức khỏe khác vẫn là của riêng bạn.</span><span class="i-en" lang="en">The kitchen sees only the allergies and diets you agree to share. Every other health note stays private.</span></li><%-- Lợi ích 2: bếp chỉ thấy dị ứng và chế độ ăn (UC20) --%>
          <li><span class="i-vi" lang="vi">Lưu ý của bạn đi kèm từng phiếu món tới bếp, để không ai phải đoán.</span><span class="i-en" lang="en">Your notes travel with every order to the kitchen, so no one has to guess.</span></li><%-- Lợi ích 3: lưu ý đi kèm phiếu --%>
        </ul>
        <div class="lx-actions"><%-- Hàng nút --%>
<%-- DatNgayHoSo-1 → PreselectMealServlet.java dòng 67 --%>          <a class="lx-btn" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a><%-- Nút "Đặt món ngay" → GET /fnb/meals --%>
          <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
               → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
<%-- CapNhatHoSo-1 → HealthProfileServlet.java dòng 33 --%>          <a class="lx-link" href="${pageContext.request.contextPath}/health/profile"><span class="i-vi" lang="vi">Cập nhật hồ sơ ăn uống</span><span class="i-en" lang="en">Update my dietary profile</span></a>
          <%-- Link "Cập nhật hồ sơ ăn uống", trang thường
               → HealthProfileServlet.java (module hồ sơ) --%>
        </div>
      </div>
    </section>

    <section class="lx-steps" aria-labelledby="lx-steps-t"><%-- Phần các bước --%>
      <div class="lx-steps__inner"><%-- Khung trong --%>
        <h2 id="lx-steps-t"><span class="i-vi" lang="vi">Chưa đầy một phút cho một bữa ăn như ý.</span><span class="i-en" lang="en">Under a minute to a meal made for you.</span></h2><%-- Tiêu đề --%>
        <ol><%-- Danh sách 3 bước --%>
          <li><span class="lx-step__n">1</span><div><h3><span class="i-vi" lang="vi">Chọn ngày trong kỳ nghỉ</span><span class="i-en" lang="en">Pick a day of your stay</span></h3><p><span class="i-vi" lang="vi">Lịch kỳ nghỉ của bạn đã sẵn sàng ngay khi đăng nhập.</span><span class="i-en" lang="en">Your stay calendar is ready the moment you sign in.</span></p></div></li><%-- 1: chọn ngày --%>
          <li><span class="lx-step__n">2</span><div><h3><span class="i-vi" lang="vi">Chọn món cho từng bữa</span><span class="i-en" lang="en">Choose a dish for each meal</span></h3><p><span class="i-vi" lang="vi">Một món cho mỗi khách, chỉ những món hợp với hồ sơ ăn uống của bạn.</span><span class="i-en" lang="en">One dish per guest, only from dishes that suit your dietary profile.</span></p></div></li><%-- 2: chọn món --%>
          <li><span class="lx-step__n">3</span><div><h3><span class="i-vi" lang="vi">Xác nhận, bếp bắt tay vào việc</span><span class="i-en" lang="en">Confirm and the kitchen begins</span></h3><p><span class="i-vi" lang="vi">Đổi ý vẫn kịp, đến hai tiếng trước giờ phục vụ.</span><span class="i-en" lang="en">Changed your mind? You have until two hours before service.</span></p></div></li><%-- 3: xác nhận --%>
        </ol>
<%-- DatNgayKhoi1-1 → PreselectMealServlet.java dòng 67 --%>        <a class="lx-btn lx-btn--light" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a><%-- Nút "Đặt món ngay" → GET /fnb/meals --%>
        <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
             → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
      </div>
    </section>

    <section class="lx-faq" aria-labelledby="lx-faq-t"><%-- Phần hỏi đáp --%>
      <h2 id="lx-faq-t"><span class="i-vi" lang="vi">Trước khi bạn đặt món</span><span class="i-en" lang="en">Before you order</span></h2><%-- Tiêu đề --%>
        <details class="lx-faq__item"><%-- Câu hỏi 1 (bấm để mở) --%>
          <summary><span class="i-vi" lang="vi">Bữa nào tôi có thể đặt trước?</span><span class="i-en" lang="en">Which meals can I order ahead?</span></summary><%-- Câu: bữa nào đặt trước được --%>
          <p><span class="i-vi" lang="vi">Các bữa đã bao gồm trong gói của bạn: sáng, trưa hoặc tối tùy gói. Món gọi thêm ngoài gói thì khách nào cũng gọi được.</span><span class="i-en" lang="en">The meals your package includes: breakfast, lunch or dinner depending on the package. Extras beyond the package are open to every guest.</span></p><%-- Trả lời --%>
        </details><%-- Hết câu 1 --%>
        <details class="lx-faq__item"><%-- Câu hỏi 2 --%>
          <summary><span class="i-vi" lang="vi">Hạn chót để đặt món là khi nào?</span><span class="i-en" lang="en">When is the ordering deadline?</span></summary><%-- Câu: hạn chót đặt món --%>
          <p><span class="i-vi" lang="vi">Hai tiếng trước giờ phục vụ: 5:00 cho bữa sáng (phục vụ 7:00), 10:00 cho bữa trưa (12:00), 16:30 cho bữa tối (18:30). Trước hạn chót bạn vẫn đổi món thoải mái.</span><span class="i-en" lang="en">Two hours before service: 5:00 for breakfast (served 7:00), 10:00 for lunch (12:00), 16:30 for dinner (18:30). You can change freely until then.</span></p><%-- Trả lời: 2 tiếng trước giờ phục vụ (KitchenCutoffUtil) --%>
        </details><%-- Hết câu 2 --%>
        <details class="lx-faq__item"><%-- Câu hỏi 3 --%>
          <summary><span class="i-vi" lang="vi">Mỗi khách được chọn mấy món?</span><span class="i-en" lang="en">How many dishes per guest?</span></summary><%-- Câu: mỗi khách mấy món --%>
          <p><span class="i-vi" lang="vi">Mỗi khách một món cho mỗi bữa, theo số khách đã đăng ký trong biệt thự.</span><span class="i-en" lang="en">One dish per guest at each meal, for the guests registered in your villa.</span></p><%-- Trả lời: số suất ≤ số khách --%>
        </details><%-- Hết câu 3 --%>
        <details class="lx-faq__item"><%-- Câu hỏi 4 --%>
          <summary><span class="i-vi" lang="vi">Tôi có dị ứng thực phẩm thì sao?</span><span class="i-en" lang="en">What if I have a food allergy?</span></summary><%-- Câu: dị ứng thực phẩm --%>
          <p><span class="i-vi" lang="vi">Khai báo trong hồ sơ ăn uống. Món chứa chất đó sẽ không xuất hiện khi bạn chọn, và bếp thấy lưu ý ngay trên phiếu món. Nhãn món chỉ mô tả nguyên liệu, nên với dị ứng nặng, hãy báo thêm cho đội bếp.</span><span class="i-en" lang="en">Add it to your dietary profile. Dishes containing it will not appear when you choose, and the kitchen sees the note on your order. Labels describe ingredients only, so please also tell the team about severe allergies.</span></p><%-- Trả lời --%>
        </details><%-- Hết câu 4 --%>
        <details class="lx-faq__item"><%-- Câu hỏi 5 --%>
          <summary><span class="i-vi" lang="vi">Ai có thể đặt món?</span><span class="i-en" lang="en">Who can order?</span></summary><%-- Câu: ai được đặt --%>
          <p><span class="i-vi" lang="vi">Khách đang lưu trú tại The Grand Haven, sau khi đã nhận phòng. Đăng nhập bằng tài khoản khách để bắt đầu.</span><span class="i-en" lang="en">Guests staying at The Grand Haven, once checked in. Sign in with your guest account to begin.</span></p><%-- Trả lời: khách đã nhận phòng --%>
        </details><%-- Hết câu 5 --%>
    </section>

    <section class="lx-final"><%-- Phần kêu gọi cuối --%>
      <img class="lx-final__img" src="${pageContext.request.contextPath}/images/hero-image-7336.png" alt="" loading="lazy" /><%-- Ảnh nền --%>
      <div class="lx-final__veil"></div><%-- Lớp tối --%>
      <div class="lx-final__copy"><%-- Chữ --%>
        <h2><span class="i-vi" lang="vi">Bàn ăn đẹp nhất trên đảo đang chờ được dọn. Chỉ còn thiếu lựa chọn của bạn.</span><span class="i-en" lang="en">The finest table on the island is waiting to be set. It only needs your choice.</span></h2><%-- Tiêu đề --%>
<%-- DatNgayKhoi2-1 → PreselectMealServlet.java dòng 67 --%>        <a class="lx-btn lx-btn--light" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a><%-- Nút "Đặt món ngay" → GET /fnb/meals --%>
        <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
             → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
      </div>
    </section>
  </main>

  <%-- [HIỆU ỨNG #16] QUYỂN THỰC ĐƠN LẬT TRANG (từ khóa: lật trang, cuốn thực đơn, Trang 1/4, menu-book)
       Đây là hộp thoại <dialog id="menu-book"> mở khi bấm nút "Hé lộ thực đơn" / "Mở cuốn thực đơn" (các nút có
           thuộc tính data-open-menu). Mỗi "trải sách" là một cặp trang <section class="mb-page"> đặt cạnh nhau; có 4
           trải (bìa + mục lục, bữa sáng, ..., gọi thêm).
       Nút ‹ › (data-prev / data-next) ở dưới (dòng 793) và phím mũi tên ← → trên bàn phím đều gọi hàm show() — hàm
           lật trang (dòng 844 để lật sang trang khác của sổ).
       CSS hiệu ứng lật: khung nhìn 3D .mb-book có perspective (dòng 164); tờ giấy .mb-flip__leaf xoay quanh
           gáy sách bằng rotateY 0° → −180° (lật tới) hoặc 0° → 180° (lật lui) trong 0,95 giây (keyframes
           mb-leaf-next / mb-leaf-prev, dòng 193). --%>
  <dialog class="mb" id="menu-book" aria-labelledby="mb-title"><%-- Hộp thoại sổ thực đơn (<dialog id=menu-book>), mở bằng showModal() ở JS --%>
    <div class="mb-frame"><%-- Khung sổ --%>
      <h2 id="mb-title" class="mb-sr"><span class="i-vi" lang="vi">Thực đơn The Grand Haven</span><span class="i-en" lang="en">The Grand Haven menu</span></h2><%-- Tiêu đề cho trình đọc màn hình --%>
      <%-- [HIỆU ỨNG #16] NÚT ĐÓNG QUYỂN THỰC ĐƠN ✕ (góc trên phải, nhô ra ngoài khung)
           → Bấm: đóng hộp thoại, trả con trỏ về nút đã mở nó. Xử lý: close() dòng 893 để đóng cuốn thực đơn; đăng
               ký dòng 899.
           → Cũng đóng được bằng: bấm ra ngoài khung sách, hoặc phím Esc (hành vi mặc định của <dialog>). --%>
<%-- DongThucDon-1 → dòng 899 --%>      <button type="button" class="mb-close" data-close aria-label="${currentLang == 'vi' ? 'Đóng thực đơn' : 'Close menu'}">&times;</button><%-- Nút ✕ đóng sổ (data-close) --%>
      <div class="mb-book"><%-- Khung sách 3D --%>
        <div class="mb-spread is-current" data-spread="0" aria-hidden="false"><%-- Cặp trang 0 (bìa + bữa sáng), đang hiện --%>
          <section class="mb-page mb-page--cover"><%-- Trang bìa --%>
            <p class="mb-cover__brand">The Grand Haven</p><%-- Tên khách sạn --%>
            <h3 class="mb-cover__title"><span class="i-vi" lang="vi">Thực đơn</span><span class="i-en" lang="en">The menu</span></h3><%-- Tiêu đề "Thực đơn" --%>
            <p class="mb-cover__sub"><span class="i-vi" lang="vi">Mùa khô 2026</span><span class="i-en" lang="en">Dry season 2026</span></p><%-- Dòng "Mùa khô 2026" --%>
            <ol class="mb-cover__toc"><%-- Mục lục --%>
              <%-- [HIỆU ỨNG #16] 4 NÚT MỤC LỤC trên trang bìa: Bữa sáng · Bữa trưa · Bữa tối · Gọi thêm (4 dòng <li> kế
                   tiếp, mỗi nút có data-go = số trải sách 1–4)
                   → Bấm: nhảy tới trang món tương ứng bằng show(n, 1) — chạy đúng hiệu ứng LẬT TRANG TỚI (tờ giấy
                       xoay −180° quanh gáy sách, 0,95 giây). Không chuyển trang web.
                   → Xử lý: dòng 902 gọi show() dòng 844. --%>
<%-- MucLucSang-1 → dòng 902 --%>              <li><button type="button" data-go="1"><span class="i-vi" lang="vi">Bữa sáng</span><span class="i-en" lang="en">Breakfast</span><span>7:00</span></button></li><%-- Mục lục: Bữa sáng → nhảy cặp trang 1 (data-go) --%>
<%-- MucLucTrua-1 → dòng 902 --%>              <li><button type="button" data-go="2"><span class="i-vi" lang="vi">Bữa trưa</span><span class="i-en" lang="en">Lunch</span><span>12:00</span></button></li><%-- Mục lục: Bữa trưa --%>
<%-- MucLucToi-1 → dòng 902 --%>              <li><button type="button" data-go="3"><span class="i-vi" lang="vi">Bữa tối</span><span class="i-en" lang="en">Dinner</span><span>18:30</span></button></li><%-- Mục lục: Bữa tối --%>
<%-- MucLucGoiThem-1 → dòng 902 --%>              <li><button type="button" data-go="4"><span class="i-vi" lang="vi">Gọi thêm</span><span class="i-en" lang="en">Extras</span><span><span class="i-vi" lang="vi">cả ngày</span><span class="i-en" lang="en">all day</span></span></button></li><%-- Mục lục: Gọi thêm --%>
            </ol>
            <p class="mb-cover__note"><span class="i-vi" lang="vi">Khi đặt món, bạn chỉ thấy những món hợp với hồ sơ ăn uống của mình.</span><span class="i-en" lang="en">When you order, you only see the dishes that suit your dietary profile.</span></p><%-- Ghi chú bìa --%>
          </section>
          <section class="mb-page "><%-- Trang bữa sáng --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Bữa sáng</span><span class="i-en" lang="en">Breakfast</span></h3><p><span class="i-vi" lang="vi">The Veranda, phục vụ 7:00</span><span class="i-en" lang="en">The Veranda, served at 7:00</span></p></header><%-- Đầu trang: "Bữa sáng" --%>
            <ul class="mb-list"><%-- Danh sách món --%>
              <c:if test="${diningAvailability['coconut-chia-tropical-fruit'] eq true}"><li class="mb-dish"><%-- Món coconut-chia-tropical-fruit trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['coconut-chia-tropical-fruit']['image']}" alt="" /></span>
                <%-- Ảnh món coconut-chia-tropical-fruit trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['coconut-chia-tropical-fruit']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['coconut-chia-tropical-fruit']['name'], diningContent['coconut-chia-tropical-fruit']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: dừa, các loại hạt</span><span class="i-en" lang="en">Contains: coconut, seeds</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['garden-eggs-on-sourdough'] eq true}"><li class="mb-dish"><%-- Món garden-eggs-on-sourdough trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['garden-eggs-on-sourdough']['image']}" alt="" /></span>
                <%-- Ảnh món garden-eggs-on-sourdough trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['garden-eggs-on-sourdough']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['garden-eggs-on-sourdough']['name'], diningContent['garden-eggs-on-sourdough']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: trứng, lúa mì</span><span class="i-en" lang="en">Contains: egg, wheat</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['banana-oat-pancakes'] eq true}"><li class="mb-dish"><%-- Món banana-oat-pancakes trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['banana-oat-pancakes']['image']}" alt="" /></span>
                <%-- Ảnh món banana-oat-pancakes trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['banana-oat-pancakes']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['banana-oat-pancakes']['name'], diningContent['banana-oat-pancakes']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: lúa mì, sữa, trứng</span><span class="i-en" lang="en">Contains: wheat, milk, egg</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['smoked-fish-kedgeree'] eq true}"><li class="mb-dish"><%-- Món smoked-fish-kedgeree trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['smoked-fish-kedgeree']['image']}" alt="" /></span>
                <%-- Ảnh món smoked-fish-kedgeree trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['smoked-fish-kedgeree']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['smoked-fish-kedgeree']['name'], diningContent['smoked-fish-kedgeree']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, trứng</span><span class="i-en" lang="en">Contains: fish, egg</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
            </ul>
          </section>
        </div>
        <div class="mb-spread" data-spread="1" aria-hidden="true"><%-- Cặp trang 1 (bữa trưa), đang ẩn --%>
          <section class="mb-page "><%-- Trang bữa trưa --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Bữa trưa</span><span class="i-en" lang="en">Lunch</span></h3><p><span class="i-vi" lang="vi">Drift, phục vụ 12:00</span><span class="i-en" lang="en">Drift, served at 12:00</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list"><%-- Danh sách món --%>
              <c:if test="${diningAvailability['charred-pumpkin-bowl'] eq true}"><li class="mb-dish"><%-- Món charred-pumpkin-bowl trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['charred-pumpkin-bowl']['image']}" alt="" /></span>
                <%-- Ảnh món charred-pumpkin-bowl trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['charred-pumpkin-bowl']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['charred-pumpkin-bowl']['name'], diningContent['charred-pumpkin-bowl']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: các loại hạt, mè</span><span class="i-en" lang="en">Contains: seeds, sesame</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['garden-tasting-plate'] eq true}"><li class="mb-dish"><%-- Món garden-tasting-plate trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['garden-tasting-plate']['image']}" alt="" /></span>
                <%-- Ảnh món garden-tasting-plate trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['garden-tasting-plate']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['garden-tasting-plate']['name'], diningContent['garden-tasting-plate']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hạt cây</span><span class="i-en" lang="en">Contains: tree nut</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['prawn-green-curry'] eq true}"><li class="mb-dish"><%-- Món prawn-green-curry trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['prawn-green-curry']['image']}" alt="" /></span><%-- Ảnh món prawn-green-curry (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['prawn-green-curry']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['prawn-green-curry']['name'], diningContent['prawn-green-curry']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ, dừa</span><span class="i-en" lang="en">Contains: shellfish, coconut</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['reef-fish-tacos'] eq true}"><li class="mb-dish"><%-- Món reef-fish-tacos trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['reef-fish-tacos']['image']}" alt="" /></span><%-- Ảnh món reef-fish-tacos (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['reef-fish-tacos']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['reef-fish-tacos']['name'], diningContent['reef-fish-tacos']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, lúa mì</span><span class="i-en" lang="en">Contains: fish, wheat</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['satay-tofu-skewers'] eq true}"><li class="mb-dish"><%-- Món satay-tofu-skewers trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['satay-tofu-skewers']['image']}" alt="" /></span>
                <%-- Ảnh món satay-tofu-skewers trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['satay-tofu-skewers']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['satay-tofu-skewers']['name'], diningContent['satay-tofu-skewers']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu phộng, đậu nành</span><span class="i-en" lang="en">Contains: peanut, soy</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
            </ul>
          </section>
          <section class="mb-page "><%-- Trang set trưa Á – Âu --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Set trưa Á – Âu</span><span class="i-en" lang="en">Asian & Western lunch set</span></h3><p><span class="i-vi" lang="vi">Chọn một món chính</span><span class="i-en" lang="en">Choose one main</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list mb-list--lines"><%-- Danh sách dạng dòng --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Braised chicken with ginger')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Gà kho gừng</span><span class="i-en" lang="en">Braised chicken with ginger</span></b></span><i><span class="i-vi" lang="vi">Gà, gừng non, nước mắm kho keo</span><span class="i-en" lang="en">Chicken, young ginger, caramelised fish sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá</span><span class="i-en" lang="en">Contains: fish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried squid with celery and ginger')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Mực xào cần tây và gừng</span><span class="i-en" lang="en">Stir-fried squid with celery and ginger</span></b></span><i><span class="i-vi" lang="vi">Mực, cần tây, gừng, tỏi</span><span class="i-en" lang="en">Squid, celery, ginger, garlic</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ, cần tây, tỏi</span><span class="i-en" lang="en">Contains: shellfish, celery, garlic</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Braised sea bass in clay pot')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cá chẽm kho tộ</span><span class="i-en" lang="en">Braised sea bass in clay pot</span></b></span><i><span class="i-vi" lang="vi">Cá chẽm, tiêu đen, nước mắm, nồi đất</span><span class="i-en" lang="en">Sea bass, black pepper, fish sauce, clay pot</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá</span><span class="i-en" lang="en">Contains: fish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried beef with green pepper')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Bò xào ớt xanh</span><span class="i-en" lang="en">Stir-fried beef with green pepper</span></b></span><i><span class="i-vi" lang="vi">Bò, ớt chuông xanh, hành tây, nước tương</span><span class="i-en" lang="en">Beef, green bell pepper, onion, soy</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Braised pork in clay pot')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Thịt heo kho tộ</span><span class="i-en" lang="en">Braised pork in clay pot</span></b></span><i><span class="i-vi" lang="vi">Thịt heo, trứng, nước dừa, nước mắm</span><span class="i-en" lang="en">Pork, egg, coconut water, fish sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, trứng, dừa</span><span class="i-en" lang="en">Contains: fish, egg, coconut</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried shrimp in sweet and sour sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Tôm xào sốt chua ngọt</span><span class="i-en" lang="en">Stir-fried shrimp in sweet and sour sauce</span></b></span><i><span class="i-vi" lang="vi">Tôm, thơm, cà chua, sốt chua ngọt</span><span class="i-en" lang="en">Shrimp, pineapple, tomato, sweet and sour sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ</span><span class="i-en" lang="en">Contains: shellfish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Crispy fried sea bass with tamarind sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cá chẽm chiên giòn sốt me</span><span class="i-en" lang="en">Crispy fried sea bass with tamarind sauce</span></b></span><i><span class="i-vi" lang="vi">Cá chẽm, me chua, bột chiên giòn</span><span class="i-en" lang="en">Sea bass, tamarind, crispy batter</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, lúa mì</span><span class="i-en" lang="en">Contains: fish, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried beef with onion and celery')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Bò xào hành tây và cần tây</span><span class="i-en" lang="en">Stir-fried beef with onion and celery</span></b></span><i><span class="i-vi" lang="vi">Bò, hành tây, cần tây, dầu hào</span><span class="i-en" lang="en">Beef, onion, celery, oyster sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cần tây, hải sản có vỏ, đậu nành</span><span class="i-en" lang="en">Contains: celery, shellfish, soy</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Slow cooked Australian beef')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Bò Úc hầm chậm</span><span class="i-en" lang="en">Slow cooked Australian beef</span></b></span><i><span class="i-vi" lang="vi">Bò Úc, khoai tây, rau củ, sốt tiêu</span><span class="i-en" lang="en">Australian beef, potatoes, vegetables, pepper sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa</span><span class="i-en" lang="en">Contains: milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Slow cooked duck leg')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Đùi vịt hầm chậm</span><span class="i-en" lang="en">Slow cooked duck leg</span></b></span><i><span class="i-vi" lang="vi">Đùi vịt, mì xào, sốt nấm</span><span class="i-en" lang="en">Duck leg, fried noodles, mushroom sauce</span></i><span class="mb-dish__tags"><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: lúa mì, trứng, sữa</span><span class="i-en" lang="en">Contains: wheat, egg, milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Grilled chicken breast with mushroom sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Ức gà nướng sốt nấm</span><span class="i-en" lang="en">Grilled chicken breast with mushroom sauce</span></b></span><i><span class="i-vi" lang="vi">Ức gà, khoai tây, rau củ, sốt nấm</span><span class="i-en" lang="en">Chicken breast, potato, vegetables, mushroom sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa</span><span class="i-en" lang="en">Contains: milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Soft tofu with Sichuan sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Đậu hũ non sốt Tứ Xuyên</span><span class="i-en" lang="en">Soft tofu with Sichuan sauce</span></b></span><i><span class="i-vi" lang="vi">Đậu hũ non, tiêu Tứ Xuyên, ớt, nước tương</span><span class="i-en" lang="en">Silken tofu, Sichuan pepper, chilli, soy</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Eggplant stuffed with mixed mushrooms')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cà tím nhồi nấm sốt tiêu</span><span class="i-en" lang="en">Eggplant stuffed with mixed mushrooms</span></b></span><i><span class="i-vi" lang="vi">Cà tím, nấm tổng hợp, sốt tiêu</span><span class="i-en" lang="en">Eggplant, mixed mushrooms, pepper sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành</span><span class="i-en" lang="en">Contains: soy</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried rice noodles with green beans')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Hủ tiếu xào đậu que</span><span class="i-en" lang="en">Stir-fried rice noodles with green beans</span></b></span><i><span class="i-vi" lang="vi">Hủ tiếu, đậu que, cà rốt, nước tương</span><span class="i-en" lang="en">Rice noodles, green beans, carrot, soy</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Wok fried tofu with tomato sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Đậu hũ sốt cà chua</span><span class="i-en" lang="en">Wok fried tofu with tomato sauce</span></b></span><i><span class="i-vi" lang="vi">Đậu hũ, cà chua, hành lá</span><span class="i-en" lang="en">Tofu, tomato, spring onion</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành</span><span class="i-en" lang="en">Contains: soy</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Italian vegetable lasagna')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Mì Ý nhiều tầng sốt cà chua</span><span class="i-en" lang="en">Italian vegetable lasagna</span></b></span><i><span class="i-vi" lang="vi">Lá mì Ý, rau củ, sốt cà chua, phô mai</span><span class="i-en" lang="en">Pasta sheets, vegetables, tomato sauce, cheese</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: lúa mì, sữa, trứng</span><span class="i-en" lang="en">Contains: wheat, milk, egg</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
            </ul>
          </section>
        </div>
        <div class="mb-spread" data-spread="2" aria-hidden="true"><%-- Cặp trang 2 (bữa tối) --%>
          <section class="mb-page "><%-- Trang bữa tối --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Bữa tối</span><span class="i-en" lang="en">Dinner</span></h3><p><span class="i-vi" lang="vi">Ember, phục vụ 18:30</span><span class="i-en" lang="en">Ember, served at 18:30</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list"><%-- Danh sách món --%>
              <c:if test="${diningAvailability['line-caught-fish'] eq true}"><li class="mb-dish"><%-- Món line-caught-fish trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['line-caught-fish']['image']}" alt="" /></span><%-- Ảnh món line-caught-fish (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['line-caught-fish']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['line-caught-fish']['name'], diningContent['line-caught-fish']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, dừa</span><span class="i-en" lang="en">Contains: fish, coconut</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['pumpkin-over-flame'] eq true}"><li class="mb-dish"><%-- Món pumpkin-over-flame trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['pumpkin-over-flame']['image']}" alt="" /></span>
                <%-- Ảnh món pumpkin-over-flame trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['pumpkin-over-flame']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['pumpkin-over-flame']['name'], diningContent['pumpkin-over-flame']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: các loại hạt, mè</span><span class="i-en" lang="en">Contains: seeds, sesame</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['hearth-roasted-chicken'] eq true}"><li class="mb-dish"><%-- Món hearth-roasted-chicken trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['hearth-roasted-chicken']['image']}" alt="" /></span>
                <%-- Ảnh món hearth-roasted-chicken trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['hearth-roasted-chicken']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['hearth-roasted-chicken']['name'], diningContent['hearth-roasted-chicken']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['warm-mushroom-tart'] eq true}"><li class="mb-dish"><%-- Món warm-mushroom-tart trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['warm-mushroom-tart']['image']}" alt="" /></span>
                <%-- Ảnh món warm-mushroom-tart trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['warm-mushroom-tart']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['warm-mushroom-tart']['name'], diningContent['warm-mushroom-tart']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: lúa mì, sữa, trứng</span><span class="i-en" lang="en">Contains: wheat, milk, egg</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
            </ul>
          </section>
          <section class="mb-page "><%-- Trang set tối Á – Âu --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Set tối Á – Âu</span><span class="i-en" lang="en">Asian & Western dinner set</span></h3><p><span class="i-vi" lang="vi">Chọn một món chính</span><span class="i-en" lang="en">Choose one main</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list mb-list--lines"><%-- Danh sách dạng dòng --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Braised chicken with mushroom')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Gà kho nấm</span><span class="i-en" lang="en">Braised chicken with mushroom</span></b></span><i><span class="i-vi" lang="vi">Gà, nấm đông cô, nước mắm</span><span class="i-en" lang="en">Chicken, shiitake mushroom, fish sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, đậu nành</span><span class="i-en" lang="en">Contains: fish, soy</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Steamed squid with ginger')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Mực hấp gừng</span><span class="i-en" lang="en">Steamed squid with ginger</span></b></span><i><span class="i-vi" lang="vi">Mực, gừng, hành lá</span><span class="i-en" lang="en">Squid, ginger, spring onion</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ</span><span class="i-en" lang="en">Contains: shellfish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Fish sauce glazed pork belly')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Ba chỉ kho nước mắm</span><span class="i-en" lang="en">Fish sauce glazed pork belly</span></b></span><i><span class="i-vi" lang="vi">Ba chỉ, nước mắm kho keo, tiêu đen</span><span class="i-en" lang="en">Pork belly, caramelised fish sauce, black pepper</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá</span><span class="i-en" lang="en">Contains: fish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Crispy fried fish in sweet and sour sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cá chiên giòn sốt chua ngọt</span><span class="i-en" lang="en">Crispy fried fish in sweet and sour sauce</span></b></span><i><span class="i-vi" lang="vi">Phi lê cá, bột chiên giòn, sốt chua ngọt</span><span class="i-en" lang="en">Fish fillet, crispy batter, sweet and sour sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, lúa mì</span><span class="i-en" lang="en">Contains: fish, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Sauteed diced beef')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Bò xào cắt hạt lựu</span><span class="i-en" lang="en">Sauteed diced beef</span></b></span><i><span class="i-vi" lang="vi">Bò cắt hạt lựu, tỏi, hành tây, tiêu đen</span><span class="i-en" lang="en">Diced beef, garlic, onion, black pepper</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, tỏi</span><span class="i-en" lang="en">Contains: soy, garlic</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Stir-fried squid with sweet and sour sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Mực xào sốt chua ngọt</span><span class="i-en" lang="en">Stir-fried squid with sweet and sour sauce</span></b></span><i><span class="i-vi" lang="vi">Mực, thơm, ớt chuông, sốt chua ngọt</span><span class="i-en" lang="en">Squid, pineapple, bell pepper, sweet and sour sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không sữa</span><span class="i-en" lang="en">Dairy-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ</span><span class="i-en" lang="en">Contains: shellfish</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Pan-seared sea bass with lemon butter')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cá chẽm áp chảo sốt bơ chanh</span><span class="i-en" lang="en">Pan-seared sea bass with lemon butter</span></b></span><i><span class="i-vi" lang="vi">Cá chẽm, cà rốt non, sốt bơ chanh</span><span class="i-en" lang="en">Sea bass, baby carrot, lemon butter sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, sữa</span><span class="i-en" lang="en">Contains: fish, milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Grilled beef rib eye')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Bò ribeye nướng</span><span class="i-en" lang="en">Grilled beef rib eye</span></b></span><i><span class="i-vi" lang="vi">Bò ribeye, purée bí đỏ, rau củ, sốt tiêu xanh</span><span class="i-en" lang="en">Rib eye, pumpkin purée, vegetables, green pepper sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa</span><span class="i-en" lang="en">Contains: milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Pan-seared salmon with lemon butter')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cá hồi áp chảo sốt bơ chanh</span><span class="i-en" lang="en">Pan-seared salmon with lemon butter</span></b></span><i><span class="i-vi" lang="vi">Cá hồi, cà rốt non, sốt bơ chanh</span><span class="i-en" lang="en">Salmon, baby carrot, lemon butter sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: cá, sữa</span><span class="i-en" lang="en">Contains: fish, milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Grilled lamb rack')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Sườn cừu nướng</span><span class="i-en" lang="en">Grilled lamb rack</span></b></span><i><span class="i-vi" lang="vi">Sườn cừu, purée bí đỏ, rau củ, sốt tiêu xanh</span><span class="i-en" lang="en">Lamb rack, pumpkin purée, vegetables, green pepper sauce</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa</span><span class="i-en" lang="en">Contains: milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Vegetable risotto')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cơm gạo Ý nấu rau củ</span><span class="i-en" lang="en">Vegetable risotto</span></b></span><i><span class="i-vi" lang="vi">Gạo Ý, rau củ theo mùa, phô mai parmesan</span><span class="i-en" lang="en">Arborio rice, seasonal vegetables, parmesan</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa</span><span class="i-en" lang="en">Contains: milk</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Vegetarian curry with bread')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cà ri chay ăn kèm bánh mì</span><span class="i-en" lang="en">Vegetarian curry with bread</span></b></span><i><span class="i-vi" lang="vi">Rau củ, đậu hũ, cà ri nước cốt dừa, bánh mì</span><span class="i-en" lang="en">Vegetables, tofu, coconut curry, bread</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: dừa, đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: coconut, soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Grilled eggplant with soy sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Cà tím nướng sốt xì dầu</span><span class="i-en" lang="en">Grilled eggplant with soy sauce</span></b></span><i><span class="i-vi" lang="vi">Cà tím, xì dầu, hành lá</span><span class="i-en" lang="en">Eggplant, soy sauce, spring onion</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Braised tofu with soy sauce')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Đậu hũ sốt nước tương</span><span class="i-en" lang="en">Braised tofu with soy sauce</span></b></span><i><span class="i-vi" lang="vi">Đậu hũ, nước tương, nấm đông cô</span><span class="i-en" lang="en">Tofu, soy sauce, shiitake</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, lúa mì</span><span class="i-en" lang="en">Contains: soy, wheat</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
              <li class="mb-line mb-line--img"><span class="mb-line__plate"><img src="${pageContext.request.contextPath}/${gh:dishImage(dishImg, 'Wok-fried mixed mushrooms')}" alt="" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/fnb/dishes/_placeholder.svg'" /></span><span class="mb-line__text"><span class="mb-line__name"><b><span class="i-vi" lang="vi">Nấm xào thập cẩm</span><span class="i-en" lang="en">Wok-fried mixed mushrooms</span></b></span><i><span class="i-vi" lang="vi">Nấm tổng hợp, tỏi, nước tương</span><span class="i-en" lang="en">Mixed mushrooms, garlic, soy</span></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu nành, tỏi</span><span class="i-en" lang="en">Contains: soy, garlic</span></span></span></span></li><%-- Một món trong set: ảnh tròn + tên + mô tả --%>
            </ul>
          </section>
        </div>
        <div class="mb-spread" data-spread="3" aria-hidden="true"><%-- Cặp trang 3 (gọi thêm) --%>
          <section class="mb-page "><%-- Trang gọi thêm 1 --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Gọi thêm</span><span class="i-en" lang="en">Extras</span></h3><p><span class="i-vi" lang="vi">Đồ uống và món kèm, tính vào hóa đơn biệt thự</span><span class="i-en" lang="en">Drinks and sides, charged to your villa</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list"><%-- Danh sách món --%>
              <c:if test="${diningAvailability['lime-leaf-cooler'] eq true}"><li class="mb-dish"><%-- Món lime-leaf-cooler trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['lime-leaf-cooler']['image']}" alt="" /></span><%-- Ảnh món lime-leaf-cooler (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['lime-leaf-cooler']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['lime-leaf-cooler']['name'], diningContent['lime-leaf-cooler']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['pineapple-ginger'] eq true}"><li class="mb-dish"><%-- Món pineapple-ginger trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['pineapple-ginger']['image']}" alt="" /></span><%-- Ảnh món pineapple-ginger (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['pineapple-ginger']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['pineapple-ginger']['name'], diningContent['pineapple-ginger']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['tea-or-coffee'] eq true}"><li class="mb-dish"><%-- Món tea-or-coffee trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['tea-or-coffee']['image']}" alt="" /></span><%-- Ảnh món tea-or-coffee (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['tea-or-coffee']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['tea-or-coffee']['name'], diningContent['tea-or-coffee']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['coconut-rice'] eq true}"><li class="mb-dish"><%-- Món coconut-rice trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['coconut-rice']['image']}" alt="" /></span><%-- Ảnh món coconut-rice (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['coconut-rice']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['coconut-rice']['name'], diningContent['coconut-rice']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: dừa</span><span class="i-en" lang="en">Contains: coconut</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['wood-fired-greens'] eq true}"><li class="mb-dish"><%-- Món wood-fired-greens trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['wood-fired-greens']['image']}" alt="" /></span><%-- Ảnh món wood-fired-greens (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['wood-fired-greens']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['wood-fired-greens']['name'], diningContent['wood-fired-greens']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: tỏi, mè</span><span class="i-en" lang="en">Contains: garlic, sesame</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['warm-flatbread'] eq true}"><li class="mb-dish"><%-- Món warm-flatbread trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['warm-flatbread']['image']}" alt="" /></span><%-- Ảnh món warm-flatbread (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['warm-flatbread']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['warm-flatbread']['name'], diningContent['warm-flatbread']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: lúa mì, sữa, men</span><span class="i-en" lang="en">Contains: wheat, milk, yeast</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
            </ul>
          </section>
          <section class="mb-page "><%-- Trang gọi thêm 2 --%>
            <header class="mb-page__head"><h3><span class="i-vi" lang="vi">Gọi thêm</span><span class="i-en" lang="en">Extras</span></h3><p><span class="i-vi" lang="vi">Vườn, biển và món ngọt</span><span class="i-en" lang="en">Garden, reef and sweet</span></p></header><%-- Đầu trang --%>
            <ul class="mb-list"><%-- Danh sách món --%>
              <c:if test="${diningAvailability['charred-cucumber'] eq true}"><li class="mb-dish"><%-- Món charred-cucumber trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['charred-cucumber']['image']}" alt="" /></span><%-- Ảnh món charred-cucumber (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['charred-cucumber']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['charred-cucumber']['name'], diningContent['charred-cucumber']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: dừa, mè</span><span class="i-en" lang="en">Contains: coconut, sesame</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['green-papaya-garden-leaves'] eq true}"><li class="mb-dish"><%-- Món green-papaya-garden-leaves trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['green-papaya-garden-leaves']['image']}" alt="" /></span>
                <%-- Ảnh món green-papaya-garden-leaves trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['green-papaya-garden-leaves']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['green-papaya-garden-leaves']['name'], diningContent['green-papaya-garden-leaves']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Thuần chay</span><span class="i-en" lang="en">Vegan</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: đậu phộng</span><span class="i-en" lang="en">Contains: peanut</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['grilled-prawn-skewers'] eq true}"><li class="mb-dish"><%-- Món grilled-prawn-skewers trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['grilled-prawn-skewers']['image']}" alt="" /></span>
                <%-- Ảnh món grilled-prawn-skewers trong cuốn thực đơn (đường dẫn từ diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['grilled-prawn-skewers']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['grilled-prawn-skewers']['name'], diningContent['grilled-prawn-skewers']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: hải sản có vỏ</span><span class="i-en" lang="en">Contains: shellfish</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
              <c:if test="${diningAvailability['cacao-banana'] eq true}"><li class="mb-dish"><%-- Món cacao-banana trong sổ: chỉ hiện khi còn bán --%>
                <span class="mb-dish__plate"><img src="${pageContext.request.contextPath}/${diningContent['cacao-banana']['image']}" alt="" /></span><%-- Ảnh món cacao-banana (đường dẫn do Admin cấu hình, diningContent) --%>
                <span class="mb-dish__body"><b><c:out value="${gh:dish(diningContent['cacao-banana']['name'], currentLang)}"/></b><i><c:out value="${gh:dishDesc(diningContent['cacao-banana']['name'], diningContent['cacao-banana']['description'], currentLang)}"/></i><span class="mb-dish__tags"><span class="mb-tag"><span class="i-vi" lang="vi">Ăn chay</span><span class="i-en" lang="en">Vegetarian</span></span><span class="mb-tag"><span class="i-vi" lang="vi">Không gluten</span><span class="i-en" lang="en">Gluten-Free</span></span><span class="mb-al"><span class="i-vi" lang="vi">Có chứa: sữa, trứng</span><span class="i-en" lang="en">Contains: milk, egg</span></span></span></span><%-- Tên món đã dịch (gh:dish), mô tả, nhãn chế độ ăn, chất dị ứng --%>
              </li></c:if><%-- Hết món --%>
            </ul>
          </section>
        </div>
      </div>
      <div class="mb-bar"><%-- Thanh dưới sổ --%>

        <%-- Hiệu ứng #16: nút lật trang ‹ (trang trước) và › (trang sau) của cuốn thực đơn
             Bấm gọi show(cur ∓ 1) (dòng 844); khoá ở trang đầu/cuối, chữ "Trang 1 / 4" do paint() ghi --%>
<%-- TrangTruoc-1 → dòng 900 --%>        <button type="button" class="mb-nav" data-prev aria-label="${currentLang == 'vi' ? 'Trang trước' : 'Previous page'}">&#8249;</button><%-- Nút ‹ trang trước (data-prev, JS dòng 900) --%>
        <span class="mb-count" data-count aria-live="polite"></span><%-- Chữ "Trang 1 / 4" (hàm paint dòng 881 ghi) --%>
        <%-- [HIỆU ỨNG #16] NÚT LẬT SANG TRANG SAU › (nút ‹ ở dòng trên là trang trước)
             → Bấm: show(cur + 1, 1) dòng 844 để lật sang trang khác của sổ — tờ giấy lật từ phải sang trái (rotateY
                 0° → −180°, keyframes
                 mb-leaf-next). Nút bị khóa ở trang cuối (hàm paint()). Đăng ký sự kiện dòng 901; phím mũi tên
                 → cũng gọi hàm này (dòng 906). --%>
<%-- TrangSau-1 → dòng 901 --%>        <button type="button" class="mb-nav" data-next aria-label="${currentLang == 'vi' ? 'Trang sau' : 'Next page'}">&#8250;</button><%-- Nút › trang sau (data-next, JS dòng 901) --%>
        <%-- [HIỆU ỨNG #16] NÚT "ĐẶT MÓN NGAY" trong quyển thực đơn (góc dưới phải)
             → LINK thật (không phải JavaScript): bấm chuyển trang tới GET /fnb/meals → PreselectMealServlet.doGet()
                 (controller/fnb/PreselectMealServlet.java dòng 108 để mở trang chọn món hoặc trang xác nhận)
                     → views/fnb/meal-selection.jsp (trang Chọn bữa ăn
                 trong ngày).
             → Chứng minh: bấm → thanh địa chỉ đổi thành /TheGrandHaven/fnb/meals; F12 > Network thấy GET
                 /fnb/meals Status 200 (chưa đăng nhập thì bị đưa tới /auth/login). --%>
<%-- DatNgayTrongSo-1 → PreselectMealServlet.java dòng 67 --%>        <a class="lx-btn mb-order" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a><%-- Nút "Đặt món ngay" trong sổ → GET /fnb/meals --%>
        <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
             → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
      </div>
    </div>
  </dialog>
  <script><%-- Mở JS của sổ thực đơn --%>
    (function () {<%-- Hàm tự chạy --%>
      var dlg = document.getElementById('menu-book');<%-- Hộp thoại sổ --%>
      if (!dlg) return;<%-- Không có thì dừng --%>
      function isVi() { return /^vi/i.test(document.body.getAttribute('data-lang') || ''); }<%-- Hàm kiểm tra trang đang tiếng Việt --%>
      var spreads = dlg.querySelectorAll('.mb-spread'), cur = 0, opener = null, flipping = false;<%-- Các cặp trang, cặp đang xem, nút đã mở sổ, cờ đang lật --%>
      /* [HIỆU ỨNG #16] THỜI GIAN LẬT TRANG = 950 ms. Muốn lật nhanh/chậm hơn thì sửa số này (CSS đọc qua biến --mb-flip-ms).
       */
      var FLIP_MS = 950;<%-- Thời gian lật trang 950 ms --%>
      var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;<%-- Người dùng tắt chuyển động? --%>
      function pagesOf(spread) { return spread.querySelectorAll(':scope > .mb-page'); }<%-- Hàm lấy các trang trong một cặp --%>
      function copyOf(page) {<%-- Hàm sao chép một trang (để làm mặt tờ giấy khi lật) --%>
        var c = page.cloneNode(true);<%-- Sao chép --%>
        c.removeAttribute('id'); c.setAttribute('aria-hidden', 'true');<%-- Bỏ id, ẩn với trình đọc màn hình --%>
        c.querySelectorAll('[id]').forEach(function (el) { el.removeAttribute('id'); });<%-- Bỏ id các phần tử con (tránh trùng id) --%>
        c.querySelectorAll('a, button').forEach(function (el) { el.setAttribute('tabindex', '-1'); });<%-- Không cho Tab vào bản sao --%>
        return c;<%-- Trả bản sao --%>
      }
      function layer(cls, child, side) {<%-- Hàm tạo một lớp div --%>
        var el = document.createElement('div');<%-- Tạo div --%>
        el.className = cls;<%-- Đặt class --%>
        if (side) { el.style[side] = '0'; }<%-- Đặt sát cạnh trái/phải --%>
        if (child) { el.appendChild(child); }<%-- Gắn nội dung --%>
        return el;<%-- Trả lớp --%>
      }
      /* [HIỆU ỨNG #16] HÀM LẬT TRANG — các bước:
       * 1) Khóa không cho lật chồng (biến flipping). 2) Trang cũ bỏ is-current, trang mới thêm is-current. 3) Chỉ lật kiểu giấy khi màn rộng ≥ 861px đang hiện hai trang cạnh nhau và máy không bật "giảm chuyển động"; ngược lại chỉ mờ dần (mb-fade).
       * 4) Tạo lớp .mb-flip gồm: nửa trang cũ nằm dưới (mb-flip__under) + một TỜ GIẤY (mb-flip__leaf) hai mặt — mặt trước là trang cũ, mặt sau là trang mới (xoay sẵn 180°). 5) Tờ giấy xoay rotateY quanh gáy sách trong FLIP_MS = 950ms; có đổ bóng mb-face-shade / mb-under-shade tăng cảm giác giấy cong.
       * 6) Đến nửa đường (FLIP_MS × 0,5) ẩn nửa trang cũ để lộ trang mới bên dưới; hết animation thì xóa lớp .mb-flip.
       */
<%-- MucLucSang-3 MucLucTrua-3 MucLucToi-3 MucLucGoiThem-3 TrangTruoc-3 TrangSau-3 → hết | Hàm show: lật cuốn thực đơn sang cặp trang được chọn --%>      function show(n, dir) {<%-- Hàm lật sang cặp trang n (dir = 1 tới, −1 lui) --%>
        if (flipping || n < 0 || n >= spreads.length || n === cur) return;<%-- Đang lật, ngoài phạm vi, hoặc trùng trang thì bỏ --%>
        var from = spreads[cur], to = spreads[n], book = dlg.querySelector('.mb-book');<%-- Cặp cũ, cặp mới, khung sách --%>
        var fromPages = pagesOf(from), toPages = pagesOf(to);<%-- Các trang của 2 cặp --%>
        // Lật như sách chỉ khi đang hiện hai trang cạnh nhau (màn rộng) và máy không bật "giảm chuyển động"
        var twoPage = window.matchMedia('(min-width: 861px)').matches && fromPages.length === 2 && toPages.length === 2;<%-- Chỉ lật kiểu sách khi màn rộng và mỗi cặp đủ 2 trang --%>
        if (book) book.scrollTop = 0;<%-- Cuộn sổ về đầu --%>
        from.classList.remove('is-current'); from.setAttribute('aria-hidden', 'true');<%-- Ẩn cặp cũ --%>
        to.classList.remove('turn-next', 'turn-prev', 'mb-fade');<%-- Bỏ hiệu ứng cũ của cặp mới --%>
        to.classList.add('is-current'); to.setAttribute('aria-hidden', 'false');<%-- Hiện cặp mới --%>
        cur = n; paint();<%-- Ghi cặp hiện tại, cập nhật số trang --%>
        if (reduceMotion || !twoPage || !book) {<%-- Màn nhỏ / tắt chuyển động thì… --%>
          void to.offsetWidth; to.classList.add('mb-fade');<%-- …chỉ mờ dần --%>
          return;
        }
        flipping = true;<%-- Bắt đầu lật: khoá lật chồng --%>
        var next = dir > 0;<%-- Hướng lật --%>
        var flip = layer('mb-flip ' + (next ? 'mb-flip--next' : 'mb-flip--prev'));<%-- Tạo lớp lật trang --%>
        flip.style.setProperty('--mb-flip-ms', FLIP_MS + 'ms');<%-- Truyền thời gian lật cho CSS --%>
        flip.style.height = book.clientHeight + 'px'; // chi cao bang khung nhin, khong cao bang ca trang dai: tranh meo phoi canh lam chu bi truot xuong
        // Nửa chưa lật vẫn là trang cũ cho tới khi tờ giấy phủ lên (lật tới: nửa trái; lật lui: nửa phải)
        flip.appendChild(layer('mb-flip__under', copyOf(fromPages[next ? 0 : 1]), next ? 'left' : 'right'));<%-- Nửa trang cũ nằm dưới --%>
        var leaf = layer('mb-flip__leaf');<%-- Tạo tờ giấy --%>
        leaf.appendChild(layer('mb-flip__face mb-flip__face--front', copyOf(fromPages[next ? 1 : 0])));<%-- Mặt trước tờ = trang cũ --%>
        leaf.appendChild(layer('mb-flip__face mb-flip__face--back', copyOf(toPages[next ? 0 : 1])));<%-- Mặt sau tờ = trang mới --%>
        flip.appendChild(leaf);<%-- Gắn tờ vào lớp lật --%>
        book.appendChild(flip);<%-- Gắn lớp lật vào sổ --%>
        var done = false;<%-- Cờ đã xong --%>
        function finish() {<%-- Hàm kết thúc lật --%>
          if (done) return; done = true; flipping = false;<%-- Chỉ chạy 1 lần, mở khoá lật --%>
          if (flip.parentNode) flip.parentNode.removeChild(flip);<%-- Xoá lớp lật --%>
        }
        // Nửa đường: tờ giấy đã dựng đứng, bỏ lớp trang cũ ở nửa còn lại để lộ trang mới phía dưới
        setTimeout(function () { var u = flip.querySelector('.mb-flip__under'); if (u) u.style.visibility = 'hidden'; }, FLIP_MS * 0.5);<%-- Nửa đường: ẩn nửa trang cũ để lộ trang mới --%>
        leaf.addEventListener('animationend', finish);<%-- Hết hiệu ứng thì kết thúc --%>
        setTimeout(finish, FLIP_MS + 200);<%-- Dự phòng: kết thúc sau 1,15 giây --%>
      }
      function paint() {<%-- Hàm cập nhật số trang và nút ‹ › --%>
        dlg.querySelector('[data-count]').textContent = (isVi() ? 'Trang ' : 'Page ') + (cur + 1) + ' / ' + spreads.length;<%-- Ghi "Trang x / 4" --%>
        dlg.querySelector('[data-prev]').disabled = cur === 0;<%-- Trang đầu: khoá nút ‹ --%>
        dlg.querySelector('[data-next]').disabled = cur === spreads.length - 1;<%-- Trang cuối: khoá nút › --%>
      }
<%-- HeLoThucDon-3 MoThucDon-3 → hết | Hàm open: mở cuốn thực đơn --%>      function open(e) {<%-- Hàm mở sổ --%>
        if (e) e.preventDefault();<%-- Chặn hành động mặc định của nút --%>
        opener = document.activeElement;<%-- Nhớ nút đã mở để trả focus --%>
        if (typeof dlg.showModal === 'function') dlg.showModal(); else dlg.setAttribute('open', '');<%-- Mở hộp thoại ở giữa màn hình --%>
        document.documentElement.classList.add('mb-lock');<%-- Khoá cuộn trang phía sau --%>
        paint();<%-- Cập nhật số trang --%>
      }
<%-- DongThucDon-3 → hết | Hàm close: đóng cuốn thực đơn --%>      function close() { if (dlg.open) dlg.close(); }<%-- Hàm đóng sổ --%>
      dlg.addEventListener('close', function () {<%-- Khi sổ đóng: --%>
        document.documentElement.classList.remove('mb-lock');<%-- …mở lại cuộn trang --%>
        if (opener && opener.focus) opener.focus();<%-- …trả focus về nút đã mở --%>
      });
<%-- HeLoThucDon-2 MoThucDon-2 → dòng 886 | Dòng này: gắn việc mở cuốn thực đơn cho mọi nút mở sổ --%>      document.querySelectorAll('[data-open-menu]').forEach(function (b) { b.addEventListener('click', open); });<%-- Gắn mở sổ cho mọi nút data-open-menu --%>
<%-- DongThucDon-2 → dòng 893 | Dòng này: bấm nút ✕ thì đóng sổ --%>      dlg.querySelector('[data-close]').addEventListener('click', close);<%-- Nút ✕ → đóng --%>
<%-- TrangTruoc-2 → dòng 844 | Dòng này: bấm nút ‹ thì lật lui một cặp trang --%>      dlg.querySelector('[data-prev]').addEventListener('click', function () { show(cur - 1, -1); });<%-- Nút ‹ → lật lui --%>
<%-- TrangSau-2 → dòng 844 | Dòng này: bấm nút › thì lật tới một cặp trang --%>      dlg.querySelector('[data-next]').addEventListener('click', function () { show(cur + 1, 1); });<%-- Nút › → lật tới --%>
<%-- MucLucSang-2 MucLucTrua-2 MucLucToi-2 MucLucGoiThem-2 → dòng 844 | Dòng này: bấm mục lục thì nhảy tới cặp trang của bữa đó --%>      dlg.querySelectorAll('[data-go]').forEach(function (b) { b.addEventListener('click', function () { show(+b.getAttribute('data-go'), 1); }); });<%-- Mục lục → nhảy tới cặp trang (lật tới) --%>
      dlg.addEventListener('click', function (e) { if (e.target === dlg) close(); });<%-- Bấm nền tối ngoài sổ → đóng --%>
      new MutationObserver(function () { if (dlg.open) paint(); }).observe(document.body, { attributes: true, attributeFilter: ['data-lang'] });<%-- Đổi ngôn ngữ → cập nhật chữ số trang --%>
      dlg.addEventListener('keydown', function (e) {<%-- Phím trong sổ: --%>
        if (e.key === 'ArrowRight') show(cur + 1, 1);<%-- → lật tới --%>
        if (e.key === 'ArrowLeft') show(cur - 1, -1);<%-- ← lật lui --%>
      });
    })();<%-- Kết thúc hàm tự chạy --%>
  </script>
  <%-- [HIỆU ỨNG #17] ĐỒNG HỒ ĐẾM NGƯỢC TỚI BỮA ĂN (từ khóa: đồng hồ đếm ngược, bữa trưa tại Drift bắt đầu sau,
       01:28:28, meal-clock)
       Hộp nhỏ cố định bên trái màn hình: dòng chữ "Bữa ... tại ... bắt đầu sau", ba ô số giờ : phút : giây
           (.mc-digits), dòng "Nhận đặt món đến ..." hoặc "Đã chốt món cho bữa này. Đặt ngay cho bữa sau.", và nút ĐẶT
           MÓN NGAY (link tới /fnb/meals).
       Nút − / + ở góc (data-mc-toggle) thu gọn thành chỉ còn số, mở lại khi bấm; lựa chọn được nhớ trong
           localStorage (khóa gh_meal_clock_min).
       Toàn bộ logic nằm ở thẻ <script> ngay bên dưới (hàm tick, dòng 966); CSS ở lớp .mc (dòng 259). --%>
  <aside class="mc" id="meal-clock" aria-label="${currentLang == 'vi' ? 'Đồng hồ đếm ngược tới bữa ăn' : 'Countdown to the next meal'}"><%-- Hộp đồng hồ đếm ngược (hiệu ứng #17) --%>
    <%-- [HIỆU ỨNG #17] NÚT THU GỌN / MỞ RỘNG ĐỒNG HỒ (dấu − hoặc +, góc trên phải của hộp đồng hồ)
         → Bấm −: hộp thu gọn chỉ còn ba số giờ:phút:giây (class is-min, ẩn chữ, đơn vị, nút đặt món); bấm + để mở
             lại. Lựa chọn được nhớ trong localStorage (khóa gh_meal_clock_min) nên tải lại trang vẫn giữ.
         → Xử lý: setMin() dòng 998; đăng ký sự kiện dòng 1007. Không chuyển trang, không gọi server. --%>
<%-- ThuGonDongHo-1 → dòng 1007 --%>    <button type="button" class="mc-toggle" data-mc-toggle aria-expanded="true" aria-label="${currentLang == 'vi' ? 'Thu gọn đồng hồ' : 'Collapse clock'}">&minus;</button><%-- Nút thu gọn / mở rộng (−/+) --%>
    <p class="mc-label" data-mc-label></p><%-- Dòng "Bữa … tại … bắt đầu sau" --%>
    <p class="mc-digits" data-mc-digits aria-hidden="true"><span>00</span><i>:</i><span>00</span><i>:</i><span>00</span></p><%-- Ba ô số giờ : phút : giây --%>
    <p class="mc-units" aria-hidden="true"><span><span class="i-vi" lang="vi">giờ</span><span class="i-en" lang="en">hrs</span></span><span><span class="i-vi" lang="vi">phút</span><span class="i-en" lang="en">min</span></span><span><span class="i-vi" lang="vi">giây</span><span class="i-en" lang="en">sec</span></span></p><%-- Đơn vị giờ / phút / giây --%>
    <p class="mc-sr" data-mc-sr aria-live="off"></p><%-- Chữ cho trình đọc màn hình --%>
    <p class="mc-cut" data-mc-cut></p><%-- Dòng giờ chốt đặt món --%>
    <%-- [HIỆU ỨNG #17] NÚT "ĐẶT MÓN NGAY" của đồng hồ đếm ngược
         → LINK thật: bấm chuyển trang tới GET /fnb/meals → PreselectMealServlet.doGet()
             (controller/fnb/PreselectMealServlet.java dòng 108 để mở trang chọn món hoặc trang xác nhận)
                 → meal-selection.jsp. Khi đã quá giờ chốt (hộp có class
             is-closed) chữ báo "Đã chốt món cho bữa này. Đặt ngay cho bữa sau." nhưng nút vẫn dẫn tới cùng trang.
         → Chứng minh: bấm → URL đổi thành /TheGrandHaven/fnb/meals; F12 > Network thấy GET /fnb/meals Status
             200. Trên màn hình hẹp (< 640px) nút này bị ẩn bằng CSS (.mc-cta { display: none }). --%>
<%-- DatNgayDongHo-1 → PreselectMealServlet.java dòng 67 --%>    <a class="mc-cta" href="${pageContext.request.contextPath}/fnb/meals"><span class="i-vi" lang="vi">Đặt món ngay</span><span class="i-en" lang="en">Order now</span></a><%-- Nút "Đặt món ngay" → GET /fnb/meals --%>
    <%-- Nút "Đặt món ngay": link thường, trình duyệt tải cả trang
         → PreselectMealServlet.java dòng 67 để Tomcat chọn đúng servlet nhận /fnb/meals, doGet dòng 108 --%>
  </aside>
  <script><%-- Mở JS đồng hồ --%>
    (function () {<%-- Hàm tự chạy --%>
      var el = document.getElementById('meal-clock');<%-- Hộp đồng hồ --%>
      if (!el) return;<%-- Không có thì dừng --%>
      function isVi() { return /^vi/i.test(document.body.getAttribute('data-lang') || ''); }<%-- Hàm kiểm tra tiếng Việt --%>
      // Giờ phục vụ & giờ chốt (KitchenCutoffUtil: phục vụ 7:00 / 12:00 / 18:30, chốt trước 120 phút)
      var meals = [<%-- Giờ phục vụ 3 bữa (trùng KitchenCutoffUtil) --%>
        { h: 7,  m: 0,  vi: 'Bữa sáng', en: 'Breakfast', place: 'The Veranda' },<%-- Sáng 7:00 --%>
        { h: 12, m: 0,  vi: 'Bữa trưa', en: 'Lunch',     place: 'Drift' },<%-- Trưa 12:00 --%>
        { h: 18, m: 30, vi: 'Bữa tối',  en: 'Dinner',    place: 'Ember' }<%-- Tối 18:30 --%>
      ];
      /* [HIỆU ỨNG #17] CÁC MỐC GIỜ ĐẾM NGƯỢC: bữa sáng 7:00 (The Veranda), bữa trưa 12:00 (Drift), bữa tối 18:30 (Ember) — mảng meals ở trên. CUTOFF = 120 phút: hết hạn đặt món trước giờ phục vụ 2 tiếng (giống KitchenCutoffUtil ở server). Khi đã quá giờ chốt thì hộp thêm class is-closed và đổi dòng chữ.
       */
      var CUTOFF = 120 * 60000;<%-- Giờ chốt: 120 phút trước giờ phục vụ --%>
      function at(base, h, m, addDay) { var d = new Date(base); if (addDay) d.setDate(d.getDate() + 1); d.setHours(h, m, 0, 0); return d; }<%-- Hàm tạo thời điểm h:m của ngày base (cộng 1 ngày nếu cần) --%>
      function nextMeal(now) {<%-- Hàm tìm bữa kế tiếp --%>
        for (var i = 0; i < meals.length; i++) { var d = at(now, meals[i].h, meals[i].m); if (d > now) return { meal: meals[i], at: d }; }<%-- Bữa đầu tiên còn chưa tới giờ --%>
        return { meal: meals[0], at: at(now, meals[0].h, meals[0].m, true) };<%-- Hết bữa hôm nay → bữa sáng ngày mai --%>
      }
      function pad(n) { return (n < 10 ? '0' : '') + n; }<%-- Hàm thêm số 0 phía trước --%>
      function hm(d) { return d.getHours() + ':' + pad(d.getMinutes()); }<%-- Hàm định dạng giờ:phút --%>
      var digits = el.querySelectorAll('[data-mc-digits] span');<%-- Ba ô số --%>
      var label = el.querySelector('[data-mc-label]'), cut = el.querySelector('[data-mc-cut]'), sr = el.querySelector('[data-mc-sr]');<%-- Chỗ ghi nhãn, giờ chốt, chữ đọc --%>
      /* [HIỆU ỨNG #17] HÀM ĐẾM NGƯỢC — chạy mỗi 1 giây (setInterval ở dòng dưới): tìm bữa kế tiếp bằng nextMeal(); tính số giây còn lại → đổi ba ô giờ/phút/giây; nếu bữa kế tiếp ở ngày mai thì thêm chữ "ngày mai"; so với giờ chốt để bật/tắt class is-closed (đổi màu dòng chốt món).
       */
      function tick() {<%-- Hàm cập nhật đồng hồ (mỗi giây) --%>
        var vi = isVi();<%-- Tiếng Việt? --%>
        var now = new Date(), n = nextMeal(now), left = Math.max(0, Math.floor((n.at - now) / 1000));<%-- Bây giờ, bữa kế tiếp, số giây còn lại --%>
        var h = Math.floor(left / 3600), m = Math.floor(left % 3600 / 60), s = left % 60;<%-- Đổi ra giờ, phút, giây --%>
        digits[0].textContent = pad(h); digits[1].textContent = pad(m); digits[2].textContent = pad(s);<%-- Ghi 3 ô số --%>
        var tomorrow = n.at.getDate() !== now.getDate();<%-- Bữa kế tiếp có phải ngày mai --%>
        var name = vi ? n.meal.vi : n.meal.en;<%-- Tên bữa --%>
        label.textContent = vi ? name + (tomorrow ? ' ngày mai' : '') + ' tại ' + n.meal.place + ' bắt đầu sau'<%-- Nhãn tiếng Việt --%>
                               : name + (tomorrow ? ' tomorrow' : '') + ' at ' + n.meal.place + ' starts in';<%-- Nhãn tiếng Anh --%>
        var c = new Date(n.at - CUTOFF), open = now < c;<%-- Giờ chốt của bữa và còn nhận đặt không --%>
        el.classList.toggle('is-closed', !open);<%-- Đã chốt thì thêm is-closed (màu cam) --%>
        cut.textContent = open ? (vi ? 'Nhận đặt món đến ' + hm(c) : 'Orders close at ' + hm(c))<%-- Còn nhận: "Nhận đặt món đến …" --%>
                               : (vi ? 'Đã chốt món cho bữa này. Đặt ngay cho bữa sau.' : 'Orders for this meal have closed. Order for the next one.');<%-- Đã chốt: "Đã chốt món cho bữa này…" --%>
        sr.textContent = (vi ? 'Còn ' : '') + h + (vi ? ' giờ ' : ' h ') + m + (vi ? ' phút' : ' min');<%-- Chữ cho trình đọc màn hình --%>
      }
      tick(); setInterval(tick, 1000);<%-- Chạy ngay rồi lặp lại mỗi giây --%>
      new MutationObserver(function () { tick(); setMin(el.classList.contains('is-min'), false); }).observe(document.body, { attributes: true, attributeFilter: ['data-lang'] });<%-- Đổi ngôn ngữ → vẽ lại chữ --%>

      // Đi theo màn hình: nằm ngay dưới header khi ở đầu trang, rồi dính sát mép trên khi cuộn
      var header = document.querySelector('.site-public-header, .pt-top'), GAP = 16;<%-- Thanh header và khoảng cách 16px --%>
      /* [HIỆU ỨNG #17] ĐỒNG HỒ ĐI THEO MÀN HÌNH KHI CUỘN — ở đầu trang nằm ngay dưới thanh menu, kéo xuống thì dính sát mép trên (cách 16px). Tính lại mỗi lần cuộn / đổi cỡ cửa sổ (scroll, resize).
       */
      function place() {<%-- Hàm đặt vị trí hộp theo header --%>
        var hb = header ? header.getBoundingClientRect().bottom : 0;<%-- Đáy header --%>
        el.style.top = Math.max(GAP, hb + GAP) + 'px';<%-- Đặt hộp ngay dưới header (tối thiểu 16px) --%>
      }
      place(); window.addEventListener('scroll', place, { passive: true }); window.addEventListener('resize', place);<%-- Chạy ngay, khi cuộn và khi đổi cỡ cửa sổ --%>

      // Luôn mở đầy đủ từ đầu; khách bấm − / + để thu gọn hoặc mở lại (nhớ trong localStorage).
      var tg = el.querySelector('[data-mc-toggle]');<%-- Nút −/+ --%>
      /* [HIỆU ỨNG #17] THU GỌN / MỞ RỘNG ĐỒNG HỒ — bấm nút − thì thêm class is-min (ẩn chữ, đơn vị, nút đặt món, chỉ còn số), bấm + để mở lại; nhớ lựa chọn trong localStorage.
       */
<%-- ThuGonDongHo-3 → hết | Hàm setMin: thu gọn hoặc mở rộng đồng hồ bữa ăn, nhớ lựa chọn --%>      function setMin(on, save) {<%-- Hàm thu gọn / mở rộng --%>
        var vi = isVi();<%-- Tiếng Việt? --%>
        el.classList.toggle('is-min', on);<%-- Bật/tắt class is-min --%>
        tg.setAttribute('aria-expanded', on ? 'false' : 'true');<%-- Báo trạng thái cho trình đọc màn hình --%>
        tg.innerHTML = on ? '+' : '&minus;';<%-- Chữ nút: + khi thu gọn, − khi mở --%>
        tg.setAttribute('aria-label', on ? (vi ? 'Mở rộng đồng hồ' : 'Expand clock') : (vi ? 'Thu gọn đồng hồ' : 'Collapse clock'));<%-- Nhãn nút --%>
        if (save) { try { localStorage.setItem('gh_meal_clock_min', on ? '1' : '0'); } catch (e) {} }<%-- Lưu lựa chọn vào localStorage --%>
      }
      try { if (localStorage.getItem('gh_meal_clock_min') === '1') setMin(true, false); } catch (e) {}<%-- Lần trước thu gọn thì thu gọn luôn --%>
<%-- ThuGonDongHo-2 → dòng 998 | Dòng này: bấm nút − / + thì đảo trạng thái thu gọn của đồng hồ --%>      tg.addEventListener('click', function () { setMin(!el.classList.contains('is-min'), true); });<%-- Bấm nút → đảo trạng thái và lưu --%>
    })();<%-- Kết thúc hàm tự chạy --%>
  </script>
  <div class="gd-pool" hidden aria-hidden="true"><%-- Kho ảnh ẩn cho dây ảnh trang /dining --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-7372.png" data-vi="Bữa sáng bên biển" data-en="Breakfast by the sea" alt="">
    <%-- Ảnh kho ẩn "Bữa sáng bên biển": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-7406.png" data-vi="Đầu bếp hoàn thiện từng đĩa" data-en="Plated by our chefs" alt="">
    <%-- Ảnh kho ẩn "Đầu bếp hoàn thiện từng đĩa": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú
           thích --%>
    <img data-src="${pageContext.request.contextPath}/images/chef-image-7417.png" data-vi="Rau thơm hái từ vườn bếp" data-en="Herbs from our garden" alt="">
    <%-- Ảnh kho ẩn "Rau thơm hái từ vườn bếp": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú
           thích --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-7408.png" data-vi="Bữa tối dưới ánh nến" data-en="Dinner by candlelight" alt="">
    <%-- Ảnh kho ẩn "Bữa tối dưới ánh nến": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/ember-kitchen-2637.png" data-vi="Bếp lửa Ember" data-en="The Ember fire kitchen" alt="">
    <%-- Ảnh kho ẩn "Bếp lửa Ember": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-7794.png" data-vi="Hoàng hôn bên bàn tiệc" data-en="Sunset at the table" alt="">
    <%-- Ảnh kho ẩn "Hoàng hôn bên bàn tiệc": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/image-7360.png" data-vi="Bữa trưa trên bãi cát" data-en="Lunch on the sand" alt="">
    <%-- Ảnh kho ẩn "Bữa trưa trên bãi cát": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/image-7366.png" data-vi="Bữa sáng trên hiên nhà" data-en="Breakfast on the veranda" alt="">
    <%-- Ảnh kho ẩn "Bữa sáng trên hiên nhà": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/hero-image-6287.png" data-vi="Bữa tối bên mặt nước" data-en="Dinner by the water" alt="">
    <%-- Ảnh kho ẩn "Bữa tối bên mặt nước": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/hero-image-7336.png" data-vi="Nhà hàng trên vách đá" data-en="Evening on the cliff terrace" alt="">
    <%-- Ảnh kho ẩn "Nhà hàng trên vách đá": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/image-7766.png" data-vi="Hoàng hôn bên hồ bơi" data-en="Sunset by the pool" alt="">
    <%-- Ảnh kho ẩn "Hoàng hôn bên hồ bơi": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/featured-image-8041.png" data-vi="Chạng vạng ở biệt thự biển" data-en="Dusk at the beach villa" alt="">
    <%-- Ảnh kho ẩn "Chạng vạng ở biệt thự biển": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú
           thích --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-6174.png" data-vi="Buổi sáng trên đầm" data-en="Morning on the lagoon" alt="">
    <%-- Ảnh kho ẩn "Buổi sáng trên đầm": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/feature-image-7839.png" data-vi="Vịnh nhỏ yên bình" data-en="A quiet cove" alt="">
    <%-- Ảnh kho ẩn "Vịnh nhỏ yên bình": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
    <img data-src="${pageContext.request.contextPath}/images/gallery-image-6170.png" data-vi="Hái lượm trong rừng" data-en="Foraging in the forest" alt="">
    <%-- Ảnh kho ẩn "Hái lượm trong rừng": data-src là đường dẫn, JS gắn vào khi cần; data-vi/data-en là chú thích --%>
  </div>
  <%-- [HIỆU ỨNG #18] HAI DÂY THỪNG TRÊN TRANG /dining (từ khóa: dây thừng, ảnh polaroid trang dining, gd-rope, gd-hang)
       Giống trang đặt món nhưng KHÁC: ở đây dây hiện sẵn đủ dài ngay khi tải trang (rope = height) và ảnh đứng yên
           (không có animation lắc/đung đưa; CSS .gd-hang không có keyframes). Ảnh xáo ngẫu nhiên mỗi lần vào trang. Chỉ
           hiện từ màn hình ≥ 1600px.
       Hiệu ứng DÂY DÀI RA KHI CUỘN + ẢNH ĐUNG ĐƯA chỉ có ở trang đặt món (các trang /fnb/..., fnb.js
           revealGallery, fnb.css fnb-swing/fnb-sway). JS của trang này: hàm build() dòng 1098, reveal() dòng 1131. --%>
  <div class="gd-gallery gd-gallery--left" aria-hidden="true"><span class="gd-rope"></span></div><%-- Khung dây bên trái --%>
  <div class="gd-gallery gd-gallery--right" aria-hidden="true"><span class="gd-rope"></span></div><%-- Khung dây bên phải --%>
  <script><%-- Mở JS nền + dây ảnh --%>
    /* Chuyển động giống trang chọn món M4 (fnb.js): đốm nắng / sao lấp lánh làm nền, và ảnh polaroid
       kẹp trên dây thừng hai bên lề (đứng yên, xáo ngẫu nhiên mỗi lần vào trang). */
    (function () {<%-- Hàm tự chạy --%>
      var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;<%-- Người dùng tắt chuyển động? --%>
      function rnd(a, b) { return a + Math.random() * (b - a); }<%-- Hàm số ngẫu nhiên --%>
      var SPARKLE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 1C12.8 8 16 11.2 23 12C16 12.8 12.8 16 12 23C11.2 16 8 12.8 1 12C8 11.2 11.2 8 12 1Z"/></svg>';<%-- Hình sao 4 cánh (SVG) --%>
      /* [HIỆU ỨNG #19] TẠO ĐỐM NẮNG / SAO LẤP LÁNH NỀN trang /dining: bokeh (đốm nắng mờ) phủ cả trang phía sau; star (sao) và sparkle (ngôi sao 4 cánh) rải trong hai khối nền tối .lx-steps và .lx-final. Mỗi chấm có thời gian và độ trễ ngẫu nhiên. CSS keyframes gd-twinkle / gd-sparkle / gd-bokeh (dòng 306).
       */
      function amb(type) {<%-- Hàm tạo một chấm nền --%>
        var el = document.createElement('span'), s = el.style, size, d;<%-- Tạo span --%>
        el.className = 'gd-amb gd-amb--' + type;<%-- Class theo loại --%>
        s.left = rnd(1, 99).toFixed(1) + '%'; s.top = rnd(0, 100).toFixed(2) + '%';<%-- Vị trí ngẫu nhiên --%>
        if (type === 'star') { size = Math.random() < .15 ? rnd(3.2, 4.4) : rnd(1.4, 2.8); d = rnd(2.5, 6); }<%-- Sao: nhỏ, nháy nhanh --%>
        else if (type === 'sparkle') { size = rnd(9, 18); d = rnd(4, 8); el.innerHTML = SPARKLE; }<%-- Sao 4 cánh: vừa, chèn SVG --%>
        else { size = rnd(30, 90); d = rnd(6, 12); }<%-- Đốm nắng: to, chậm --%>
        s.width = s.height = size.toFixed(1) + 'px';<%-- Kích thước --%>
        s.setProperty('--d', d.toFixed(1) + 's'); s.setProperty('--delay', (-rnd(0, d)).toFixed(1) + 's');<%-- Thời gian nháy và độ trễ ngẫu nhiên --%>
        return el;<%-- Trả chấm --%>
      }
      // Nền sáng: đốm nắng mờ phủ cả trang (sau nội dung)
      var layer = document.createElement('div'); layer.className = 'gd-ambient'; layer.setAttribute('aria-hidden', 'true');<%-- Lớp nền đốm nắng --%>
      var n = Math.max(4, Math.round(window.innerWidth * window.innerHeight / 100000 * 0.6));<%-- Số đốm theo diện tích màn hình --%>
      for (var i = 0; i < n; i++) layer.appendChild(amb('bokeh'));<%-- Tạo đốm --%>
      document.body.insertBefore(layer, document.body.firstChild);<%-- Chèn vào đầu body --%>
      // Mảng nền tối: sao lấp lánh và vài ngôi sao 4 cánh
      document.querySelectorAll('.lx-steps, .lx-final').forEach(function (sec) {<%-- Với phần nền tối (các bước, kêu gọi cuối): --%>
        var sky = document.createElement('div'); sky.className = 'gd-sky'; sky.setAttribute('aria-hidden', 'true');<%-- …tạo lớp sao --%>
        var r = sec.getBoundingClientRect(), area = Math.max(r.width * Math.max(r.height, 500), 300000) / 100000;<%-- …diện tích phần --%>
        for (var k = 0; k < Math.round(area * 3.5); k++) sky.appendChild(amb('star'));<%-- …rải sao --%>
        for (var j = 0; j < Math.max(2, Math.round(area * .3)); j++) sky.appendChild(amb('sparkle'));<%-- …rải vài sao 4 cánh --%>
        sec.insertBefore(sky, sec.firstChild);<%-- …chèn vào phần --%>
      });

      // Ảnh treo dây thừng
      var STEP = 400, order = null, ticking = false;<%-- Khoảng cách ảnh 400px, thứ tự xáo, cờ hẹn --%>
      function isVi() { return /^vi/i.test(document.body.getAttribute('data-lang') || ''); }<%-- Hàm kiểm tra tiếng Việt --%>
      function shuffled(n) { var a = []; for (var i = 0; i < n; i++) a.push(i);<%-- Hàm xáo trộn dãy 0..n−1 --%>
        for (var k = n - 1; k > 0; k--) { var r = Math.floor(Math.random() * (k + 1)), t = a[k]; a[k] = a[r]; a[r] = t; } return a; }<%-- …Fisher–Yates --%>
      function caption() {<%-- Hàm đổi chú thích theo ngôn ngữ --%>
        var vi = isVi();<%-- Tiếng Việt? --%>
        document.querySelectorAll('.gd-hang figcaption').forEach(function (c) { c.textContent = c.getAttribute(vi ? 'data-vi' : 'data-en'); });<%-- Ghi chú thích data-vi / data-en --%>
      }
      /* [HIỆU ỨNG #18] DỰNG HAI DÂY ẢNH trang /dining: tính đoạn từ cuối khối hero tới đầu khối cuối trang, đặt các khung ảnh cách nhau STEP = 400px (dây phải lệch nửa bước), mỗi ảnh nghiêng ngẫu nhiên ±3,5°.
       */
      function build() {<%-- Hàm dựng hai dây ảnh --%>
        var pool = document.querySelector('.gd-pool'), sides = document.querySelectorAll('.gd-gallery');<%-- Kho ảnh và 2 khung dây --%>
        if (!pool || sides.length < 2 || getComputedStyle(sides[0]).display === 'none') return;<%-- Màn nhỏ (khung ẩn) thì dừng --%>
        var photos = pool.querySelectorAll('img');<%-- Ảnh trong kho --%>
        var hero = document.querySelector('.lx-hero'), fin = document.querySelector('.lx-final');<%-- Phần hero và phần cuối --%>
        var top = (hero ? hero.getBoundingClientRect().bottom + window.scrollY : 200) + 60;<%-- Đầu dây: dưới hero 60px --%>
        var bottom = (fin ? fin.getBoundingClientRect().top + window.scrollY : document.body.scrollHeight) - 80;<%-- Cuối dây: trên phần cuối 80px --%>
        var height = Math.max(0, bottom - top), key = Math.round(height / 40) + ':' + Math.round(top / 40);<%-- Chiều dài và khoá --%>
        if (sides[0].dataset.key === key) return;<%-- Không đổi thì thôi --%>
        if (!order) order = shuffled(photos.length);<%-- Xáo thứ tự lần đầu --%>
        sides.forEach(function (side, s) {<%-- Duyệt 2 dây --%>
          side.dataset.key = key; side.dataset.top = String(top);<%-- Lưu khoá và điểm đầu --%>
          side.style.top = top + 'px'; side.style.height = height + 'px';<%-- Đặt vị trí và chiều dài --%>
          side.querySelectorAll('.gd-hang').forEach(function (h) { h.remove(); });<%-- Gỡ ảnh cũ --%>
          for (var i = 0; ; i++) {<%-- Đặt từng ảnh --%>
            var y = 40 + i * STEP + (s === 1 ? STEP / 2 : 0);<%-- Vị trí ảnh (dây phải lệch nửa bước) --%>
            if (y + 300 > height) break;<%-- Hết chỗ thì dừng --%>
            var p = photos[order[(i * 2 + s) % order.length]];<%-- Ảnh theo thứ tự xáo --%>
            var hang = document.createElement('div');<%-- Tạo khung treo --%>
            hang.className = 'gd-hang'; hang.dataset.y = String(y); hang.style.top = y + 'px';<%-- Class, vị trí --%>
            hang.style.setProperty('--rot', (Math.random() * 7 - 3.5).toFixed(1) + 'deg');<%-- Nghiêng ngẫu nhiên --%>
            hang.style.setProperty('--x', 'calc(-50% + ' + Math.round(Math.random() * 16 - 8) + 'px)');<%-- Lệch ngang ngẫu nhiên --%>
            hang.innerHTML = '<span class="gd-hang__peg"></span><figure class="gd-hang__card"><img alt="" loading="lazy"><figcaption></figcaption></figure>';<%-- HTML kẹp gỗ + khung ảnh --%>
            hang.querySelector('img').src = p.getAttribute('data-src');<%-- Đặt ảnh --%>
            var fc = hang.querySelector('figcaption'); fc.setAttribute('data-vi', p.getAttribute('data-vi')); fc.setAttribute('data-en', p.getAttribute('data-en'));<%-- Gắn chú thích 2 ngôn ngữ --%>
            side.appendChild(hang);<%-- Treo lên dây --%>
          }
          side.dataset.rope = '0';<%-- Đặt lại độ dài dây --%>
        });
        caption(); reveal();<%-- Ghi chú thích, hiện ảnh --%>
      }
      /* [HIỆU ỨNG #18] HIỆN ẢNH TRÊN DÂY trang /dining: rope = toàn bộ chiều cao dây (không phụ thuộc vị trí cuộn) nên mọi ảnh gắn is-in ngay khi tải trang — khác với trang đặt món nơi dây dài ra theo cuộn.
       */
      function reveal() {<%-- Hàm hiện ảnh trên dây --%>
        ticking = false;<%-- Bỏ cờ hẹn --%>
        document.querySelectorAll('.gd-gallery').forEach(function (side) {<%-- Duyệt 2 dây --%>
          if (!side.dataset.key) return;<%-- Chưa dựng thì bỏ qua --%>
          var height = parseFloat(side.style.height) || 0;<%-- Chiều dài dây --%>
          var reach = window.scrollY + window.innerHeight * .82 - parseFloat(side.dataset.top || '0');<%-- Điểm với tới (không dùng ở trang này) --%>
          var rope = height;<%-- Dây hiện đủ dài ngay (khác trang đặt món) --%>
          side.dataset.rope = String(rope); side.style.setProperty('--gd-rope', rope + 'px');<%-- Gán biến CSS --gd-rope --%>
          side.querySelectorAll('.gd-hang:not(.is-in)').forEach(function (h) { if (parseFloat(h.dataset.y) + 20 <= rope) h.classList.add('is-in'); });<%-- Ảnh trong đoạn dây → thêm is-in --%>
        });
      }
      window.addEventListener('resize', function () { build(); reveal(); });<%-- Đổi cỡ cửa sổ → dựng lại --%>
      window.addEventListener('load', function () { build(); reveal(); });<%-- Tải xong → dựng --%>
      setTimeout(function () { build(); reveal(); }, 300);<%-- Dự phòng sau 0,3 giây --%>
      new MutationObserver(caption).observe(document.body, { attributes: true, attributeFilter: ['data-lang'] });<%-- Đổi ngôn ngữ → đổi chú thích --%>
    })();<%-- Kết thúc hàm tự chạy --%>
  </script>

</div>

<%@ include file="/views/fragments/site-footer.jspf" %><%-- Chèn footer chung --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script><%-- Nạp bộ dịch chung (nút VIE/EN của header) --%>
</body><%-- Hết thân trang --%>
</html><%-- Hết trang --%>
