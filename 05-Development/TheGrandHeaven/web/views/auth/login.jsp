<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
  login.jsp — Giao diện đăng nhập tài khoản
  Module 1 · UC01 · Actor: Khách, nhân viên và Admin
  Dữ liệu: continueTo, paymentNotice, error/emailValue, showResend, verified/reset và sessionScope.
  Form gửi POST đến /auth/login; LoginServlet gọi AuthService rồi tạo session khi hợp lệ.
--%>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
    <%-- Ngôn ngữ lấy từ session; mặc định tiếng Anh nếu chưa chọn. --%>
    <c:set var="currentLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}" scope="request" />
    <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
    <!DOCTYPE html>
    <%-- Khai báo phần tử gốc của tài liệu HTML. --%>
    <html lang="${currentLang}">

    <%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
    <head>
      <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
      <meta charset="UTF-8">
      <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
      <meta name="description" content="Exported from Figma">
      <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
      <title>Log In - The Grand Haven</title>

      <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
      <link rel="preconnect" href="https://fonts.googleapis.com">
      <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
      <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
      <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
      <link
        href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;700&family=Raleway:wght@400;700&display=swap"
        rel="stylesheet">
      <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
      <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
      <%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
      <%@ include file="/views/fragments/site-chrome-style.jspf" %>

        <%-- [GIAO DIỆN] CSS riêng cho bố cục trang, khung đăng nhập và co giãn theo màn hình. --%>
        <style>

          *,
          *::before,
          *::after {
            box-sizing: border-box;
          }

          html,
          body {
            margin: 0;
            padding: 0;
            background: rgba(250, 249, 246, 1);
          }

          p {
            margin: 0;
          }

          a {
            color: inherit;
            text-decoration: none;
          }

          .login-page {
            padding: 0 !important;
          }


          .navigation-7907 {
            min-height: 84px;
          }

          .wordmark-7908 .text-7910 {
            margin-top: -2px;
          }

          /* Desktop grid: form luôn nằm trên trục giữa viewport, không lệch khi màn hình rộng. */
          .body-content-7921 {
            display: grid;
            grid-template-columns: minmax(0, 500px) minmax(320px, 520px);
            justify-content: center;
            align-items: center;
            column-gap: clamp(32px, 5vw, 96px);
            min-height: calc(100vh - 84px);
            padding: clamp(40px, 6vw, 96px) clamp(24px, 4vw, 80px);
            max-width: 1200px;
            margin: 0 auto;
            width: 100%;
            box-sizing: border-box;
          }

          .copy-7922 {
            grid-column: 1;
            width: min(100%, 500px);
            justify-self: start;
          }

          .login-panel-7926 {
            grid-column: 2;
            width: min(100%, 520px);
            justify-self: center;
          }

          .text-7923 {
            line-height: 56px;
          }


          .input-box-7933,
          .input-box-7937 {
            position: relative;
            height: 41px;
            padding: 0;
          }

          .figma-input {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            border: none;
            background: transparent;
            outline: none;
            font-family: 'Inter', sans-serif;
            font-size: 14px;
            color: #1B211D;
            padding: 0 16px;
          }

          .figma-input::placeholder {
            color: #8C897F;
            opacity: 1;
          }


          .footer-7959 {
            align-items: stretch;
          }

          .footer-main-7960 {
            display: grid;
            grid-template-columns: 427px 306px 307px 1fr;
            padding-bottom: 44px;
          }

          .contact-7989 {
            max-width: 240px;
          }

          .social-link-7965,
          .social-link-7968,
          .social-link-7971,
          .social-link-7974 {
            width: 36px;
            height: 36px;
          }

          .contact-symbol-7966,
          .contact-symbol-7969,
          .contact-symbol-7972,
          .contact-symbol-7975,
          .contact-symbol-7992,
          .contact-symbol-7996,
          .contact-symbol-8000,
          .contact-symbol-8005,
          .contact-symbol-8009 {
            display: flex;
          }

          .divider-8012 {
            width: 100%;
            height: 1px;
            margin-bottom: 46px;
          }


          .login-panel-7926 {
            width: 520px;
            flex: none;
            align-items: stretch;

            padding: 40px;
          }


          .forgot-action-7943,
          .primary-button-7945,
          .join-prompt-7947,
          .secure-footer-7955,
          .form-fields-7930,
          .node-7931,
          .field-password-7935 {
            width: 100%;
            box-sizing: border-box;
          }


          .primary-button-7945 {
            height: 50px;
            padding: 0;
            border: none;
            cursor: pointer;
          }


          .line-7950 {
            display: block;
            width: 100%;
            height: 1px;
            object-fit: fill;
          }


          .join-prompt-7947 {
            align-items: center;
          }

          @media (max-width: 1100px) {
            .body-content-7921 {
              grid-template-columns: minmax(0, 520px);
              justify-content: center;
              gap: 32px;
              min-height: auto;
              padding: 32px 16px;
            }

            .copy-7922,
            .login-panel-7926 {
              grid-column: 1;
              width: 100%;
              justify-self: center;
            }


            .footer-main-7960 {
              grid-template-columns: 1fr 1fr;
              row-gap: 32px;
            }
          }

          .set-pwd-panel {
            background: #FEF9E7;
            border: 1px solid #F39C12;
            border-radius: 6px;
            padding: 14px;
            margin-bottom: 16px;
          }

          .set-pwd-panel p {
            font-size: 13px;
            color: #8D6100;
            margin: 0 0 10px 0;
          }

          .set-pwd-input {
            width: 100%;
            padding: 9px 12px;
            border: 1px solid #E7CC70;
            border-radius: 5px;
            font-size: 14px;
            font-family: 'Inter', sans-serif;
            color: #1B211D;
            background: #FFFBF0;
            box-sizing: border-box;
            margin-bottom: 8px;
          }

          .set-pwd-btn {
            width: 100%;
            padding: 10px;
            background: #B27A45;
            color: #fff;
            border: none;
            border-radius: 5px;
            font-size: 13px;
            font-weight: 700;
            cursor: pointer;
          }

          .body-content-7921 {
            align-items: center !important;
            row-gap: 32px;
          }


          .unified-navbar {
            box-sizing: border-box;
            display: grid;
            grid-template-columns: 1fr auto 1fr;
            align-items: center;
            min-height: 84px;
            height: 84px;
            padding: 0 64px;
          }

          .unified-navbar .wordmark-7908 {
            justify-self: start;
          }

          .unified-navbar .primary-links-7911 {
            justify-self: center;
            align-items: center;
            gap: 26px;
          }

          .unified-navbar .primary-links-7911 p,
          .unified-navbar .guest-actions-7917 p {
            margin: 0;
            line-height: 1;
          }

          .unified-navbar .guest-actions-7917 {
            justify-self: end;
            align-items: center;
          }
        </style>
    <%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
    </head>

    <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
    <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      <div class="login-page">
        <%-- Thanh điều hướng chung của website. --%>
        <%@ include file="/views/fragments/site-header.jspf" %>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div style="display:none;">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="wordmark-7908 wordmark-8023">
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/" style="text-decoration:none; color:inherit;">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7909 text-8024"><span class="text-rgb-113-108-80">The Grand Haven</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7910 text-8025"><span class="text-rgb-140-137-127">PRIVATE ISLAND RETREAT</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="primary-links-7911 primary-links-8026">
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7912 text-8027"><span class="text-rgb-27-33-29" data-i18n="nav.home">Home</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/villas">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7913 text-8028"><span class="text-rgb-27-33-29" data-i18n="nav.villas">Villas</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/dining">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7914 text-8029"><span class="text-rgb-27-33-29" data-i18n="nav.dining">Dining</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/spa">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7915 text-8030"><span class="text-rgb-27-33-29" data-i18n="nav.spa">Spa</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/experiences">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7916 text-8031"><span class="text-rgb-27-33-29"
                    data-i18n="nav.experiences">Experiences</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="guest-actions-7917 guest-actions-8032">
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/auth/register" style="text-decoration:none;">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7920 text-8033" style="font-weight: normal;"><span class="text-rgb-27-33-29"
                    data-i18n="nav.signin">Sign in / Join us now</span></p>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              <a href="${pageContext.request.contextPath}/packages" style="text-decoration:none;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="action-7918 action-8033 action-8034">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7919 text-8035"><span class="text-white" data-i18n="nav.check_availability"
                      style="color: #ffffff !important; font-weight: 700 !important; font-size: 13px !important; letter-spacing: 1px !important; text-transform: uppercase !important;">BOOK
                      NOW</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
              <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
              </a>
              <%-- Đoạn văn bản hiển thị cho người dùng. --%>
              <p class="text-7920 text-8036" data-lang-toggle style="cursor:pointer; user-select:none;"><span
                  class="text-rgb-27-33-29" data-i18n="nav.lang_toggle">${currentLang == 'vi' ? 'EN' : 'VIE'}</span></p>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="body-content-7921">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="copy-7922">
              <%-- Đoạn văn bản hiển thị cho người dùng. --%>
              <p class="text-7923"><span class="text-rgb-113-108-80">A quieter world, held just for you.</span></p>
              <%-- Đoạn văn bản hiển thị cho người dùng. --%>
              <p class="text-7924"><span class="text-rgb-140-137-127">Secluded beachfront pavilions, botanical spa
                  therapies and private dining tailored entirely to the unhurried rhythm of your island stay.</span></p>
              <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
              <img src="${pageContext.request.contextPath}/images/island-retreat-image-7925.png" width="500" height="260" fetchpriority="high"
                class="island-retreat-image-7925" alt="island-retreat-image" />
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            <%-- [ĐIỀU HƯỚNG] Gửi thông tin đăng nhập đến LoginServlet bằng POST. --%>
            <form class="login-panel-7926" action="${pageContext.request.contextPath}/auth/login" method="POST">
              <%-- Hiện thông báo một lần sau khi xóa tài khoản, rồi xóa cờ khỏi session. --%>
              <c:if test="${sessionScope.accountDeleted}">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p role="status"><c:out value="${sessionScope.lang eq 'vi' ? 'Đã xóa thông tin cá nhân trong tài khoản và hồ sơ, dữ liệu sức khỏe, đồng thời thu hồi quyền đăng nhập. Chứng từ lịch sử được giữ lại.' : 'Account and profile personal details and health data were erased, and sign-in access was revoked. Historical documents were retained.'}" /></p>
                <%-- Khai báo thẻ c:remove và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <c:remove var="accountDeleted" scope="session" />
              <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
              </c:if>
              <%-- Giữ thông tin quay lại và trạng thái thanh toán qua lần submit đăng nhập. --%>
              <input type="hidden" name="continue" value="<c:out value='${continueTo}'/>">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="hidden" name="payment" value="<c:out value='${paymentNotice}'/>">
              <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
              <input type="hidden" name="staffRole" id="loginStaffRole" value="">
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="login-heading-7927">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7928"><span class="text-rgb-113-108-80">Log In</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7929"><span class="text-rgb-140-137-127">All fields are required. </span></p>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>


                <%-- Nhánh giao diện hiển thị biểu mẫu đặt mật khẩu khi Controller yêu cầu. --%>
                <c:if test="${showSetPassword}">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="set-pwd-panel">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p>This account has no password. Please set a password before signing in.</p>
                    <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                    <form action="${pageContext.request.contextPath}/auth/set-demo-password" method="POST">
                      <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                      <input type="hidden" name="accountId" value="<c:out value='${setPasswordAccountId}' />" />
                      <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                      <input type="text" name="newPassword" class="set-pwd-input"
                        placeholder="Enter a new password" required />
                      <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                      <button type="submit" class="set-pwd-btn">Set password and sign in</button>
                    <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
                    </form>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>

                <%-- Hiển thị lỗi đăng nhập; email chưa xác minh có hướng dẫn riêng để kiểm tra thư hoặc đăng ký lại. --%>
                <c:if test="${not empty error}">
                  <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                  <c:choose>
                    <%-- Email chưa xác minh dùng cảnh báo riêng, hướng dẫn kiểm tra hộp thư hoặc đăng ký lại. --%>
                    <c:when test="${showResend}">
                      <%-- Khối chứa các thành phần giao diện liên quan. --%>
                      <div
                        style="background:#FEF9E7;border:1px solid #F39C12;border-radius:4px;padding:12px 16px;margin-bottom:16px">
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        <p style="color:#8D6100;font-size:14px;margin:0 0 8px 0">⚠️
                          <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                          <c:out value="${error}" />
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        </p>
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        <p style="color:#8D6100;font-size:13px;margin:0"><span>No email yet? Check your</span> <strong>Spam</strong> <span>or</span> <a href="${pageContext.request.contextPath}/auth/register"
                            style="color:#716C50;font-weight:bold">register again</a>.
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        </p>
                      <%-- Khối chứa các thành phần giao diện liên quan. --%>
                      </div>
                    <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                    </c:when>
                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                    <c:otherwise>
                      <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                      <p
                        style="color:#C0392B;background:#FDEDEC;border:1px solid #E74C3C;border-radius:4px;padding:10px 14px;margin-bottom:16px;font-size:14px">
                        <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                        <c:out value="${error}" />
                      <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                      </p>
                    <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                    </c:otherwise>
                  <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
                  </c:choose>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>
                <%-- Các thông báo trạng thái được truyền đến sau thanh toán, xác minh email hoặc đặt lại mật khẩu. --%>
                <c:if test="${paymentNotice == 'success'}">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p role="status"
                    style="color:#2d6a4f;background:#d4edda;border:1px solid #c3e6cb;border-radius:4px;padding:10px 14px;margin-bottom:16px;font-size:14px">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Payment successful. Please sign in again.</span></p>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${paymentNotice == 'failed'}">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p role="alert"
                    style="color:#C0392B;background:#FDEDEC;border:1px solid #E74C3C;border-radius:4px;padding:10px 14px;margin-bottom:16px;font-size:14px">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Payment failed. Please try again.</span></p>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${param.verified == 'true'}">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p
                    style="color:#2d6a4f;background:#d4edda;border:1px solid #c3e6cb;border-radius:4px;padding:10px 14px;margin-bottom:16px;font-size:14px">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Your email has been verified. Please sign in.</span></p>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                <c:if test="${param.reset == 'true'}">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p
                    style="color:#2d6a4f;background:#d4edda;border:1px solid #c3e6cb;border-radius:4px;padding:10px 14px;margin-bottom:16px;font-size:14px">
                    <%-- Khai báo thẻ span và các thuộc tính/nội dung của phần tử giao diện này. --%>
                    <span>Your password has been reset. Please sign in.</span></p>
                <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
                </c:if>

                <%-- Hai trường chính gửi lên Service để xác thực email/định danh và mật khẩu. --%>
                <div class="form-fields-7930">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="node-7931">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-7932"><span class="text-rgb-27-33-29">Email address </span><span
                        class="text-rgb-255-56-60">*</span></p>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="input-box-7933">
                      <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                      <input type="text" id="loginEmail" name="email" required placeholder="Amelia.jones@example.com"
                        value="<c:out value='${not empty emailValue ? emailValue : param.email}'/>" class="figma-input">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="field-password-7935">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-7936"><span class="text-rgb-27-33-29">Password </span><span
                        class="text-rgb-255-56-60">*</span></p>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="input-box-7937">
                      <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                      <input type="password" id="loginPwd" name="password" required placeholder="Enter your password"
                        class="figma-input" style="padding-right: 90px;">
                      <%-- Khối chứa các thành phần giao diện liên quan. --%>
                      <div class="frame-7939" onclick="togglePwd('loginPwd')"
                        style="cursor:pointer; position:absolute; right:16px; top:50%; transform:translateY(-50%); z-index:2; display:flex; gap:8px; align-items:center;">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="eye-7940">
                          <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                          <img src="${pageContext.request.contextPath}/images/vector-7941.svg" class="vector-7941"
                            alt="vector" />
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                        <p class="text-7942"><span class="text-rgb-113-108-80">Show</span></p>
                      <%-- Khối chứa các thành phần giao diện liên quan. --%>
                      </div>
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Điều hướng sang luồng quên mật khẩu. --%>
                <div class="forgot-action-7943">
                  <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                  <a href="${pageContext.request.contextPath}/auth/forgot-password" style="text-decoration:none;">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-7944"><span class="text-rgb-113-108-80">Forgot your password?</span></p>
                  <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                  </a>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>



                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit" class="primary-button-7945">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7946"><span class="text-white">Log In</span></p>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                </button>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="join-prompt-7947">
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7948"><span class="text-rgb-140-137-127">Not a Grand Haven member yet?</span></p>
                  <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                  <a href="${pageContext.request.contextPath}/auth/register" style="text-decoration:none;">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-7949"><span class="text-rgb-113-108-80">Join Now</span></p>
                  <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
                  </a>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>


                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div style="width:100%; height:1px; background:#E7E1D8;"></div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="secure-footer-7955">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="lock-7956">
                    <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                    <img src="${pageContext.request.contextPath}/images/vector-7957.svg" class="vector-7957"
                      alt="vector" />
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7958"><span class="text-rgb-140-137-127">Your information is secure</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>

          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          <div class="footer-7959 auth-footer" style="display: none !important;">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="footer-main-7960">
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="brand-block-7961">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7962"><span class="text-white">The Grand Haven</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7963"><span class="text-rgb-214-208-188">A Secluded Tropical Retreat</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="social-links-7964">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="social-link-7965">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-7966">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-7967.svg" class="glyph-7967"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="social-link-7968">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-7969">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-7970.svg" class="glyph-7970"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="social-link-7971">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-7972">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-7973.svg" class="glyph-7973"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="social-link-7974">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-7975">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-7976.svg" class="glyph-7976"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="footer-navigation-7977">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7978"><span class="text-rgb-214-208-188">Stay</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7979"><span class="text-rgb-246-243-236">Villas &amp; Suites</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7980"><span class="text-rgb-246-243-236">Retreat Packages</span></p>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="footer-navigation-7982">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7983"><span class="text-rgb-214-208-188">Experiences</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7984"><span class="text-rgb-246-243-236">Dining</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7985"><span class="text-rgb-246-243-236">Spa &amp; Therapy</span></p>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="contact-7989">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-7990"><span class="text-rgb-214-208-188">Find Us</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="address-7991">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="contact-symbol-7992">
                    <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                    <img src="${pageContext.request.contextPath}/images/glyph-7993.svg" class="glyph-7993"
                      alt="glyph" />
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7994"><span class="text-rgb-200-194-173">A secluded tropical shore · Arrival details
                      shared with confirmed guests</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="email-7995">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="contact-symbol-7996">
                    <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                    <img src="${pageContext.request.contextPath}/images/glyph-7997.svg" class="glyph-7997"
                      alt="glyph" />
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-7998"><span class="text-rgb-246-243-236">stay@thegrandhaven.com</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="phone-7999">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="contact-symbol-8000">
                    <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                    <img src="${pageContext.request.contextPath}/images/glyph-8001.svg" class="glyph-8001"
                      alt="glyph" />
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                  <p class="text-8002"><span class="text-rgb-246-243-236">+1 (888) 472-6836</span></p>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="stay-times-8003">
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="stay-time-8004">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-8005">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-8006.svg" class="glyph-8006"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-8007"><span class="text-rgb-200-194-173">Check-in: 3:00 PM</span></p>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  <div class="stay-time-8008">
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    <div class="contact-symbol-8009">
                      <%-- Hiển thị hình ảnh với nguồn và văn bản thay thế được khai báo trong thuộc tính. --%>
                      <img src="${pageContext.request.contextPath}/images/glyph-8010.svg" class="glyph-8010"
                        alt="glyph" />
                    <%-- Khối chứa các thành phần giao diện liên quan. --%>
                    </div>
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p class="text-8011"><span class="text-rgb-200-194-173">Check-out: 12:00 PM</span></p>
                  <%-- Khối chứa các thành phần giao diện liên quan. --%>
                  </div>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="divider-8012"></div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="footer-bottom-8013">
              <%-- Đoạn văn bản hiển thị cho người dùng. --%>
              <p class="text-8014"><span class="text-rgb-168-158-135">© 2026 The Grand Haven. All rights
                  reserved.</span>
              <%-- Đoạn văn bản hiển thị cho người dùng. --%>
              </p>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              <div class="legal-links-8015">
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-8016"><span class="text-rgb-200-194-173">FAQs</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-8017"><span class="text-rgb-200-194-173">Privacy Policy</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-8018"><span class="text-rgb-200-194-173">Terms of Stay</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-8019"><span class="text-rgb-200-194-173">Cookie Preferences</span></p>
                <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                <p class="text-8020"><span class="text-rgb-200-194-173">Accessibility</span></p>
              <%-- Khối chứa các thành phần giao diện liên quan. --%>
              </div>
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            </div>
          <%-- Khối chứa các thành phần giao diện liên quan. --%>
          </div>
      <%-- Khối chứa các thành phần giao diện liên quan. --%>
      </div>

      <%-- [HÀNH VI JS] Nút con mắt chuyển trường mật khẩu giữa dạng ẩn và dạng chữ. --%>
      <script>
        function togglePwd(id) {
          const p = document.getElementById(id);
          p.type = p.type === 'password' ? 'text' : 'password';
          const caption = p.parentElement.querySelector('[onclick] span');
          if (caption) caption.textContent = window.GH_I18N ? window.GH_I18N.text(p.type === 'text' ? 'Hide' : 'Show') : (p.type === 'text' ? 'Hide' : 'Show');
        }

      <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
      </script>
      <%-- Footer chung và các script dịch giao diện. --%>
      <%@ include file="/views/fragments/profile-footer.jspf" %>
        <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
        <script src="${pageContext.request.contextPath}/assets/js/i18n-account.js?v=20261103-account-pdf-1"></script>
        <%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
        <script src="${pageContext.request.contextPath}/assets/js/i18n-auth.js?v=20261112-auth-2"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
    <%-- Bắt đầu phần nội dung hiển thị của trang. --%>
    </body>

    <%-- Khai báo phần tử gốc của tài liệu HTML. --%>
    </html>
