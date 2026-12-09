<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  forgot-password.jsp — Giao diện yêu cầu đặt lại mật khẩu.
  Module 1 · View; nhận error và trạng thái sent từ ForgotPasswordServlet.
  Form gửi email bằng POST đến /auth/forgot-password.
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
  <title>Quên mật khẩu - The Grand Haven</title>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <style>
    :root { --olive: #716c50; --muted: #8c897f; --line: #e7e1d8; }
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; min-height: 100%; }
    body { min-height: 100vh; padding: 12px 10px; background: #fffdfa; font-family: 'Inter', sans-serif; color: #1b211d; display: flex; align-items: center; justify-content: center; }
    .page-wrap { width: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 20px 0; }
    .card { width: min(510px, calc(100% - 20px)); min-height: 510px; padding: 48px 40px 40px; border: 1px solid var(--line); border-radius: 15px; background: #fff; box-shadow: 0 4px 24px rgba(27,33,29,0.05); }
    .logo { text-align: center; margin-bottom: 24px; }
    .logo-name { font-family: 'Inter', sans-serif; font-size: 16px; font-weight: 700; letter-spacing: 3px; color: var(--olive); display: block; }
    .logo-sub { font-family: 'Inter', sans-serif; font-size: 10px; font-weight: 500; letter-spacing: 2px; color: var(--muted); display: block; margin-top: 4px; }
    .card h1 { margin: 0 0 10px; color: var(--olive); font-size: 22px; font-weight: 700; line-height: 1.25; text-align: center; font-family: 'Inter', sans-serif; }
    .description { margin: 0 0 28px; color: var(--muted); font-size: 15px; line-height: 1.55; text-align: center; font-family: 'Inter', sans-serif; }
    .label { display: block; margin-bottom: 8px; font-size: 13px; font-weight: 700; letter-spacing: .3px; font-family: 'Inter', sans-serif; }
    .label em { color: #cf4136; font-style: normal; }
    input { width: 100%; height: 49px; padding: 0 17px; border: 1px solid var(--line); border-radius: 4px; font: 16px 'Inter', sans-serif; color: #1b211d; background: #fff; outline: none; transition: border-color 0.2s; }
    input::placeholder { color: #aaa69d; }
    input:focus { outline: 2px solid #716c5022; border-color: var(--olive); }
    .send { width: 100%; height: 56px; margin-top: 24px; border: 0; border-radius: 8px; background: var(--olive); color: #fff; cursor: pointer; font: 700 16px 'Inter', sans-serif; letter-spacing: 1px; transition: background 0.2s; }
    .send:hover { background: #5d593f; }
    .back { margin: 24px 0 0; text-align: center; color: var(--muted); font-size: 15px; font-family: 'Inter', sans-serif; }
    .back a, a { color: var(--olive); font-weight: 700; text-decoration: none !important; transition: color 0.2s; }
    .back a:hover, a:hover { color: #5d593f; text-decoration: none !important; }
    .security { text-align: center; padding-top: 24px; margin-top: 24px; border-top: 1px solid var(--line); color: var(--muted); font-size: 14px; font-family: 'Inter', sans-serif; }
    .error { margin: -12px 0 20px; padding: 12px 14px; border: 1px solid #d85e52; border-radius: 5px; background: #fff4f2; color: #a82d23; font-size: 13px; font-family: 'Inter', sans-serif; text-align: center; line-height: 1.5; }
    .sent { text-align: center; padding-top: 60px; }
    .sent h1 { margin-bottom: 15px; }
    .sent p { color: var(--muted); line-height: 1.6; font-family: 'Inter', sans-serif; }
    .sent a { color: var(--olive); font-weight: 700; text-decoration: none !important; }
    @media (max-width: 560px) { body { padding: 8px; } .card { width: calc(100% - 16px); min-height: 0; padding: 40px 24px 32px; } .card h1 { font-size: 20px; } }
  </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="page-wrap">
  <%-- Thẻ nội dung chính của trang quên mật khẩu. --%>
  <main class="card">
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="logo">
      <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <span class="logo-name">THE GRAND HAVEN</span>
      <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <span class="logo-sub">KHU NGHỈ DƯỠNG ĐẢO RIÊNG TƯ</span>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>
    <%-- Chọn hiển thị xác nhận đã gửi yêu cầu hoặc biểu mẫu nhập email. --%>
    <c:choose>
      <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
      <c:when test="${param.sent == 'true'}">
        <%-- Trạng thái sau khi gửi yêu cầu: hướng dẫn khách kiểm tra hộp thư và Spam. --%>
        <section class="sent">
          <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
          <h1>Kiểm tra email của bạn</h1>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p>Nếu email tồn tại trong hệ thống, bạn sẽ nhận được link đặt lại mật khẩu trong vài phút.</p>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p>Vui lòng kiểm tra cả thư mục Spam.</p>
          <%-- Đoạn văn bản hiển thị cho người dùng. --%>
          <p><a href="${pageContext.request.contextPath}/auth/login">← Quay lại đăng nhập</a></p>
        <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
        </section>
      <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
      </c:when>
      <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
      <c:otherwise>
        <%-- Trạng thái nhập email để nhận link đặt lại mật khẩu. --%>
        <h1>Quên mật khẩu?</h1>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="description">Nhập email đã đăng ký và chúng tôi sẽ gửi link đặt lại mật khẩu cho bạn.</p>
        <%-- Hiển thị lỗi Servlet/Service trả về, nếu có. --%>
        <c:if test="${not empty error}">
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="error"><c:out value="${error}" /></div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>
        <%-- Gửi email khách nhập lên ForgotPasswordServlet bằng POST. --%>
        <form action="${pageContext.request.contextPath}/auth/forgot-password" method="POST">
          <%-- Nhãn mô tả trường nhập tương ứng. --%>
          <label class="label" for="email">EMAIL <em>*</em></label>
          <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
          <input type="email" id="email" name="email" required placeholder="ten@example.com" value="<c:out value='${param.email}'/>">
          <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
          <button type="submit" class="send">GỬI LINK ĐẶT LẠI MẬT KHẨU</button>
        <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
        </form>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="back"><a href="${pageContext.request.contextPath}/auth/login">← Quay lại đăng nhập</a></p>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="security">
          <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
          <span>Thông tin của bạn được bảo mật tuyệt đối</span>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
      <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
      </c:otherwise>
    <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
    </c:choose>
  <%-- Bắt đầu vùng nội dung chính của trang. --%>
  </main>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
