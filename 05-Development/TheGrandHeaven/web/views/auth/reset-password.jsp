<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  reset-password.jsp — Giao diện đặt mật khẩu mới từ link chứa token.
  Module 1 · View; nhận token/error từ ResetPasswordServlet.
  Form POST token và mật khẩu mới đến /auth/reset-password.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="vi">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta charset="UTF-8">
  <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
  <title>Đặt lại mật khẩu - The Grand Haven</title>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <style>
    :root {
      --olive: #716c50;
      --muted: #8c897f;
      --line: #e7e1d8;
    }
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; min-height: 100%; }
    body {
      min-height: 100vh;
      padding: 12px 10px;
      background: #fffdfa;
      font-family: 'Inter', sans-serif;
      color: #1b211d;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .page-wrap {
      width: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 20px 0;
    }
    .card {
      width: min(510px, calc(100% - 20px));
      min-height: 510px;
      padding: 48px 40px 40px;
      border: 1px solid var(--line);
      border-radius: 15px;
      background: #fff;
      box-shadow: 0 4px 24px rgba(27,33,29,0.05);
      position: relative;
    }
    .logo { text-align: center; margin-bottom: 24px; }
    .logo-name {
      font-family: 'Inter', sans-serif;
      font-size: 16px;
      font-weight: 700;
      letter-spacing: 3px;
      color: var(--olive);
      display: block;
    }
    .logo-sub {
      font-family: 'Inter', sans-serif;
      font-size: 10px;
      font-weight: 500;
      letter-spacing: 2px;
      color: var(--muted);
      display: block;
      margin-top: 4px;
    }
    .card h1 {
      margin: 0 0 10px;
      color: var(--olive);
      font-size: 22px;
      font-weight: 700;
      line-height: 1.25;
      text-align: center;
      font-family: 'Inter', sans-serif;
    }
    .subtitle {
      margin: 0 0 28px;
      color: var(--muted);
      font-size: 15px;
      line-height: 1.55;
      text-align: center;
      font-family: 'Inter', sans-serif;
    }
    .field { margin-bottom: 20px; }
    .label {
      display: block;
      margin-bottom: 8px;
      font-size: 13px;
      font-weight: 700;
      letter-spacing: .3px;
      font-family: 'Inter', sans-serif;
      color: #1b211d;
    }
    .label em {
      color: #cf4136;
      font-style: normal;
    }
    .input-wrap {
      position: relative;
      width: 100%;
    }
    .input-wrap input,
    input[type="password"],
    input[type="text"] {
      width: 100% !important;
      height: 49px;
      padding: 0 65px 0 17px;
      border: 1px solid var(--line);
      border-radius: 4px;
      font: 16px 'Inter', sans-serif;
      color: #1b211d;
      background: #fff;
      outline: none;
      transition: border-color 0.2s, box-shadow 0.2s;
      box-sizing: border-box;
    }
    .input-wrap input::placeholder,
    input::placeholder {
      color: #aaa69d;
      font-family: 'Inter', sans-serif;
    }
    .input-wrap input:focus,
    input:focus {
      outline: 2px solid #716c5022;
      border-color: var(--olive);
    }
    .toggle-btn {
      position: absolute;
      right: 12px;
      top: 50%;
      transform: translateY(-50%);
      background: none;
      border: none;
      cursor: pointer;
      color: var(--olive);
      font: 600 13px 'Inter', sans-serif;
      padding: 6px 10px;
      border-radius: 4px;
      user-select: none;
      transition: color 0.15s, background-color 0.15s;
    }
    .toggle-btn:hover {
      color: #5d593f;
      background: rgba(113, 108, 80, 0.08);
    }
    .strength-bar {
      height: 4px;
      border-radius: 2px;
      margin-top: 8px;
      background: var(--line);
      overflow: hidden;
    }
    .strength-fill {
      height: 100%;
      width: 0;
      border-radius: 2px;
      transition: all 0.3s;
    }
    .strength-text {
      font-size: 12px;
      font-weight: 600;
      color: var(--muted);
      margin-top: 6px;
      font-family: 'Inter', sans-serif;
    }
    .send {
      width: 100%;
      height: 56px;
      margin-top: 24px;
      border: 0;
      border-radius: 8px;
      background: var(--olive);
      color: #fff;
      cursor: pointer;
      font: 700 16px 'Inter', sans-serif;
      letter-spacing: 1px;
      transition: background 0.2s;
    }
    .send:hover {
      background: #5d593f;
    }
    .back {
      margin: 24px 0 0;
      text-align: center;
      color: var(--muted);
      font-size: 15px;
      font-family: 'Inter', sans-serif;
    }
    .back a,
    a {
      color: var(--olive);
      font-weight: 700;
      text-decoration: none !important;
      transition: color 0.2s;
    }
    .back a:hover,
    a:hover {
      color: #5d593f;
      text-decoration: none !important;
    }
    .security {
      text-align: center;
      padding-top: 24px;
      margin-top: 24px;
      border-top: 1px solid var(--line);
      color: var(--muted);
      font-size: 14px;
      font-family: 'Inter', sans-serif;
    }
    .error {
      margin: -12px 0 20px;
      padding: 12px 14px;
      border: 1px solid #d85e52;
      border-radius: 5px;
      background: #fff4f2;
      color: #a82d23;
      font-size: 13px;
      font-family: 'Inter', sans-serif;
      text-align: center;
      line-height: 1.5;
    }
    @media (max-width: 560px) {
      body { padding: 8px; }
      .card { width: calc(100% - 16px); min-height: 0; padding: 40px 24px 32px; }
      .card h1 { font-size: 20px; }
    }
  </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="page-wrap">
  <%-- Khu vực nhập mật khẩu mới hoặc hiển thị lỗi của link đặt lại. --%>
  <main class="card">
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="logo">
      <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <span class="logo-name">THE GRAND HAVEN</span>
      <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <span class="logo-sub">KHU NGHỈ DƯỠNG ĐẢO RIÊNG TƯ</span>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>

    <%-- Không có token và cũng không có lỗi: quay lại trang yêu cầu link mới. --%>
    <c:if test="${empty token && empty error}">
      <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
      <script>window.location.href = '${pageContext.request.contextPath}/auth/forgot-password';</script>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    </c:if>

    <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
    <h1>Đặt lại mật khẩu</h1>

    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
    <p class="subtitle">Nhập mật khẩu mới cho tài khoản của bạn.</p>

    <%-- Hiển thị lỗi như token không hợp lệ/hết hạn; cho phép yêu cầu link mới. --%>
    <c:if test="${not empty error}">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="error"><c:out value="${error}" escapeXml="false"/></div>
      <%-- Đoạn văn bản hiển thị cho người dùng. --%>
      <p class="back" style="margin-top: -8px; margin-bottom: 20px;"><a href="${pageContext.request.contextPath}/auth/forgot-password">Yêu cầu link mới</a></p>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    </c:if>

    <%-- Chỉ hiện form đặt lại khi Controller cung cấp token. --%>
    <c:if test="${not empty token}">
      <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
      <form action="${pageContext.request.contextPath}/auth/reset-password" method="POST">
        <%-- Gửi lại token để máy chủ xác định yêu cầu đặt lại mật khẩu. --%>
        <input type="hidden" name="token" value="<c:out value='${token}'/>">

        <%-- Mật khẩu mới và chỉ báo độ mạnh ở trình duyệt. --%>
        <div class="field">
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="label" for="newPassword">Mật khẩu mới <em>*</em></label>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="input-wrap">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input type="password" id="newPassword" name="newPassword" required
                   placeholder="Tối thiểu 8 ký tự" minlength="8"
                   oninput="checkStrength(this.value)">
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            <button type="button" class="toggle-btn" onclick="togglePwd('newPassword', this)">Hiện</button>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="strength-bar"><div class="strength-fill" id="strengthFill"></div></div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="strength-text" id="strengthText"></div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Nhập lại mật khẩu để Controller/Service kiểm tra hai giá trị khớp nhau. --%>
        <div class="field">
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="label" for="confirmPassword">Xác nhận mật khẩu <em>*</em></label>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="input-wrap">
            <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
            <input type="password" id="confirmPassword" name="confirmPassword" required
                   placeholder="Nhập lại mật khẩu mới">
            <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
            <button type="button" class="toggle-btn" onclick="togglePwd('confirmPassword', this)">Hiện</button>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
        <button type="submit" class="send">ĐẶT LẠI MẬT KHẨU</button>
      <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
      </form>
    <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
    </c:if>

    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
    <p class="back"><a href="${pageContext.request.contextPath}/auth/login">Quay lại đăng nhập</a></p>

    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="security">
      <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <span>Thông tin của bạn được bảo mật tuyệt đối</span>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>
  <%-- Bắt đầu vùng nội dung chính của trang. --%>
  </main>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>

<%-- [HÀNH VI JS] Hiện/ẩn mật khẩu và cập nhật chỉ báo độ mạnh ở giao diện. --%>
<script>
  function togglePwd(id, btn) {
    var el = document.getElementById(id);
    if (!el) return;
    var isPassword = el.type === 'password';
    el.type = isPassword ? 'text' : 'password';

    var targetBtn = btn || (el.parentElement ? el.parentElement.querySelector('.toggle-btn') : null);
    if (targetBtn) {
      targetBtn.textContent = isPassword ? 'Ẩn' : 'Hiện';
    }
  }

  function checkStrength(val) {
    var fill = document.getElementById('strengthFill');
    var text = document.getElementById('strengthText');
    if (!fill || !text) return;
    var score = 0;
    if (val.length >= 8) score++;
    if (/[A-Z]/.test(val)) score++;
    if (/[0-9]/.test(val)) score++;
    if (/[^A-Za-z0-9]/.test(val)) score++;
    var colors = ['#E74C3C','#E67E22','#F1C40F','#27AE60'];
    var labels = ['Yếu','Trung bình','Khá','Mạnh'];
    fill.style.width = (score * 25) + '%';
    fill.style.background = colors[score - 1] || 'var(--line)';
    text.textContent = score > 0 ? labels[score - 1] : '';
  }
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
</script>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
