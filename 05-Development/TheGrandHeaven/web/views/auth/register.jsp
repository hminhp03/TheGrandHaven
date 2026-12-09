<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
  register.jsp — Giao diện tạo tài khoản Guest
  Module 1 · UC01 · Actor: Khách
  Dữ liệu: currentLang, continueTo, error và các giá trị form được giữ lại khi đăng ký lỗi.
  Gửi POST đến /auth/register; RegisterServlet gọi Service xử lý và chuyển sang trang phù hợp.
  Form kiểm tra dữ liệu ở trình duyệt; Service vẫn kiểm tra lại ở máy chủ.
--%>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
  <%-- Ngôn ngữ lấy từ session; mặc định tiếng Anh nếu chưa chọn. --%>
  <c:set var="currentLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}" scope="request" />
        <!DOCTYPE html>
        <html lang="${currentLang}">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Register - The Grand Haven</title>


            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link
        href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;700&family=Raleway:wght@400;700&display=swap"
        rel="stylesheet">

                <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
                <%@ include file="/views/fragments/site-chrome-style.jspf" %>

      <%-- [GIAO DIỆN] CSS riêng cho bố cục đăng ký, các trường nhập và hiển thị trên màn hình nhỏ. --%>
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

        .register-page {
          padding: 0 !important;
        }


        .navigation-8022 {
          min-height: 84px;
        }

        .wordmark-8023 .text-8025 {
          margin-top: -2px;
        }

        /* Desktop grid: form luôn nằm trên trục giữa viewport, không lệch khi màn hình rộng. */
        .body-content-8037 {
          display: grid;
          grid-template-columns: minmax(0, 500px) minmax(320px, 520px);
          justify-content: center;
          align-items: start;
          column-gap: clamp(32px, 5vw, 96px);
          padding: clamp(40px, 6vw, 96px) clamp(24px, 4vw, 80px);
        }

        .copy-8038 {
          grid-column: 1;
          width: min(100%, 500px);
          justify-self: start;
        }

        .text-8039 {
          line-height: 56px;
        }

        .registration-form-8042 {
          grid-column: 2;
          width: min(100%, 520px);
          justify-self: center;
        }

        .registration-fields-8045 {
          width: 100%;
          align-items: stretch;
        }

        .registration-fields-8045>* {
          width: 100%;
        }

        .name-row-8047,
        .primary-button-8111,
        .login-prompt-8113 {
          width: 100%;
        }

        .field-first-name-8048,
        .field-last-name-8052 {
          flex: 1 1 0;
          min-width: 0;
        }

        .phone-stack-8056,
        .field-email-address-8065,
        .node-8069,
        .field-password-8075,
        .node-8102 {
          width: 100%;
        }


        .input-box-8050,
        .input-box-8054,
        .input-box-8067,
        .input-box-8077,
        .input-box-8104,
        .country-prefix-8059,
        .phone-input-8063,
        .dropdown-box-8071 {
          position: relative;
          height: 41px;
        }

        .input-box-8050,
        .input-box-8054,
        .input-box-8067,
        .input-box-8077,
        .input-box-8104,
        .phone-input-8063 {
          padding: 0;
        }

        .country-prefix-8059 {
          width: 140px;
          flex: none;
          justify-content: flex-end;
        }

        .phone-input-8063 {
          flex: 1 1 0;
          width: auto;
        }

        .dropdown-box-8071 {
          justify-content: flex-end;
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

        select.figma-input {
          appearance: none;
          -webkit-appearance: none;
          cursor: pointer;
          z-index: 1;
        }

        .country-prefix-8059 select.figma-input {
          font-size: 13px;
          padding: 0 12px;
        }

        .chevron-down-8061,
        .chevron-down-8073 {
          pointer-events: none;
          display: flex;
        }


        .password-specs-block-8083 {
          width: 100%;
        }

        .requirement-grid-8085 {
          display: grid;
          grid-template-columns: 1fr 1fr;
          row-gap: 8px;
          column-gap: 16px;
          width: 100%;
        }

        .check-8087,
        .check-8091,
        .check-8095,
        .check-8099 {
          display: flex;
        }


        .text-8110 .text-rgb-113-108-80 {
          text-decoration: underline;
        }

        .primary-button-8111 {
          border: none;
          cursor: pointer;
        }


        .footer-8116 {
          align-items: stretch;
        }

        .footer-main-8117 {
          display: grid;
          grid-template-columns: 427px 306px 307px 1fr;
          padding-bottom: 44px;
        }

        .contact-8146 {
          max-width: 240px;
        }

        .social-link-8122,
        .social-link-8125,
        .social-link-8128,
        .social-link-8131 {
          width: 36px;
          height: 36px;
        }

        .contact-symbol-8123,
        .contact-symbol-8126,
        .contact-symbol-8129,
        .contact-symbol-8132,
        .contact-symbol-8149,
        .contact-symbol-8153,
        .contact-symbol-8157,
        .contact-symbol-8162,
        .contact-symbol-8166 {
          display: flex;
        }

        .divider-8169 {
          width: 100%;
          height: 1px;
          margin-bottom: 46px;
        }



        .unified-navbar { box-sizing:border-box; display:grid; grid-template-columns:1fr auto 1fr; align-items:center; min-height:84px; height:84px; padding:0 64px; }
        .unified-navbar .wordmark-7908 { justify-self:start; }
        .unified-navbar .primary-links-7911 { justify-self:center; align-items:center; gap:26px; }
        .unified-navbar .primary-links-7911 p,.unified-navbar .guest-actions-7917 p { margin:0; line-height:1; }
        .unified-navbar .guest-actions-7917 { justify-self:end; align-items:center; }

        @media (max-width: 1100px) {
          .body-content-8037 {
            grid-template-columns: minmax(0, 520px);
            justify-content: center;
            gap: 32px;
            padding: 32px 16px;
          }

          .copy-8038,
          .registration-form-8042 {
            grid-column: 1;
            width: 100%;
            justify-self: center;
          }

          .footer-main-8117 {
            grid-template-columns: 1fr 1fr;
            row-gap: 32px;
          }
        }
      </style>
        </head>
    <%-- data-ctx nhận context path --%>
    <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
            <div class="register-page">
        <%-- Thanh điều hướng chung của website. --%>
        <%@ include file="/views/fragments/site-header.jspf" %>

        <%-- Cột giới thiệu resort và khu vực nhập thông tin đăng ký. --%>
        <div class="body-content-8037">
                    <div class="copy-8038">
                        <p class="text-8039"><span class="text-rgb-113-108-80">A quieter world, held just for you.</span></p>
                        <p class="text-8040"><span class="text-rgb-140-137-127">Secluded beachfront pavilions, botanical spa
                therapies and private dining tailored entirely to the unhurried rhythm of your island stay.</span></p>
                        <img src="${pageContext.request.contextPath}/images/featured-image-8041.png" width="500" height="260" fetchpriority="high" class="featured-image-8041"
              alt="featured-image" />
                    </div>
          <%-- Hàm validateRegister( line 658) --%>
          <%-- Form đăng ký gửi POST đến RegisterServlet. --%>

                    <form id="registerForm" class="registration-form-8042" action="${pageContext.request.contextPath}/auth/register" method="POST" onsubmit="return validateRegister(event)" novalidate>
            <%-- Tiêu đề hiển thị ở đầu biểu mẫu đăng ký. --%>
            <div class="registration-heading-8043">
                            <p class="text-8044"><span class="text-rgb-113-108-80">Join Free</span></p>
                        </div>

            <%-- Các trường hồ sơ: họ tên, số điện thoại, email và quốc gia/khu vực. --%>
            <div class="registration-fields-8045">
              <%-- Dòng nhắc người dùng điền đầy đủ các thông tin bắt buộc. --%>
              <p class="text-8046"><span class="text-rgb-140-137-127">Join The Grand Haven Club — All fields are
                  required unless marked optional.</span></p>



              <%-- Dòng bố trí hai trường First Name và Last Name cạnh nhau. --%>
              <div class="name-row-8047">
                <%-- Nhóm nhập tên. --%>
                <div class="field-first-name-8048">
                  <%-- Nhãn First Name; dấu * biểu thị trường bắt buộc. --%>
                  <p class="text-8049"><span class="text-rgb-27-33-29">First Name </span><span
                      class="text-rgb-255-56-60">*</span></p>
                  <%-- Khung chứa ô nhập tên. --%>
                  <div class="input-box-8050">
                    <%-- name là khóa gửi lên request; required yêu cầu nhập; c:out giữ lại tên khi form báo lỗi. --%>
                    <input type="text" name="firstName" required placeholder="e.g. Amelia"
                      value="<c:out value='${param.firstName}'/>" class="figma-input">
                                    </div>
                                </div>
                <%-- Nhóm nhập họ. --%>
                <div class="field-last-name-8052">
                  <%-- Nhãn Last Name và dấu * bắt buộc. --%>
                  <p class="text-8053"><span class="text-rgb-27-33-29">Last Name </span><span
                      class="text-rgb-255-56-60">*</span></p>
                  <%-- Khung chứa ô nhập họ. --%>
                  <div class="input-box-8054">
                    <%-- name="lastName" là tên tham số; giá trị được giữ lại nếu đăng ký lỗi. --%>
                    <input type="text" name="lastName" required placeholder="e.g. Jones"
                      value="<c:out value='${param.lastName}'/>" class="figma-input">
                                    </div>
                                </div>
                            </div>

              <%-- Nhóm số điện thoại gồm mã quốc gia và phần số điện thoại. --%>
              <div class="phone-stack-8056">
                <%-- Nhãn số điện thoại và dấu sao chỉ báo trường bắt buộc. --%>
                <p class="text-8057"><span class="text-rgb-27-33-29">Phone Number </span><span
                    class="text-rgb-255-56-60">*</span></p>
                                <div class="phone-grid-8058">
                  <%-- Mã gọi được gửi dưới tên phoneCode; RegisterServlet hiện chỉ đọc phone. VN +84 được chọn mặc định. --%>
                  <div class="country-prefix-8059">
                                        <select name="phoneCode" class="figma-input">
                      <%-- Mã Việt Nam mặc định. --%>
                      <option value="+84" selected>VN +84</option>
                      <%-- Các mã quốc gia khác có thể chọn. --%>
                      <%-- Hoa Kỳ --%>
                      <option value="+1">US +1</option>
                      <%-- Vương quốc Anh --%>
                      <option value="+44">UK +44</option>
                      <%-- Úc --%>
                      <option value="+61">AU +61</option>
                      <%-- Nhật Bản --%>
                      <option value="+81">JP +81</option>
                      <%-- Hàn Quốc --%>
                      <option value="+82">KR +82</option>
                      <%-- Singapore --%>
                      <option value="+65">SG +65</option>
                                        </select>
                                        <div class="chevron-down-8061">
                                            <img src="${pageContext.request.contextPath}/images/vector-8062.svg" class="vector-8062"
                        alt="vector" />
                                        </div>
                                    </div>
                  <%-- Ô nhập số điện thoại; type tel phù hợp với bàn phím số trên thiết bị di động. --%>
                  <div class="phone-input-8063">
                    <%-- c:out điền lại số điện thoại đã gửi nếu cần hiển thị lại form. --%>
                    <input type="tel" name="phone" required placeholder="Phone Number"
                      value="<c:out value='${param.phone}'/>" class="figma-input">
                                    </div>
                                </div>
                            </div>

              <%-- Nhóm nhập địa chỉ email. --%>
              <div class="field-email-address-8065">
                <%-- Nhãn email và dấu sao bắt buộc. --%>
                <p class="text-8066"><span class="text-rgb-27-33-29">Email Address </span><span
                    class="text-rgb-255-56-60">*</span></p>
                                <div class="input-box-8067">
                  <%-- type email hỗ trợ kiểm tra sơ bộ định dạng; name=email là khóa gửi lên Servlet. --%>
                  <%-- Giá trị email được giữ lại khi server trả form về do lỗi. --%>
                  <input type="email" name="email" required placeholder="Amelia.jones@example.com"
                    value="<c:out value='${param.email}'/>" class="figma-input">
                                </div>
                            </div>

              <%-- Nhóm chọn quốc gia/khu vực cư trú. --%>
              <div class="node-8069">
                <%-- Nhãn quốc gia và dấu sao hiển thị trường bắt buộc. --%>
                <p class="text-8070"><span class="text-rgb-27-33-29">Country / Region </span><span
                    class="text-rgb-255-56-60">*</span></p>
                                <div class="dropdown-box-8071">
                  <%-- Lựa chọn gửi dưới tên country; Vietnam mặc định. RegisterServlet hiện chưa đọc trường này. --%>
                  <select name="country" class="figma-input">
                                        <option value="Vietnam" selected>Vietnam</option>
                    <%-- Các lựa chọn quốc gia khác trong danh sách. --%>
                    <%-- Hoa Kỳ --%>
                    <option value="United States">United States</option>
                    <%-- Vương quốc Anh --%>
                    <option value="United Kingdom">United Kingdom</option>
                    <%-- Úc --%>
                    <option value="Australia">Australia</option>
                    <%-- Nhật Bản --%>
                    <option value="Japan">Japan</option>
                    <%-- Hàn Quốc --%>
                    <option value="South Korea">South Korea</option>
                    <%-- Singapore --%>
                    <option value="Singapore">Singapore</option>
                                    </select>
                                    <div class="chevron-down-8073">
                                        <img src="${pageContext.request.contextPath}/images/vector-8074.svg" class="vector-8074"
                      alt="vector" />
                                    </div>
                                </div>
                            </div>

              <%-- Mật khẩu mới; checkPassword cập nhật dấu hiệu đạt yêu cầu ngay khi nhập. --%>
              <div class="field-password-8075">
                <%-- Nhãn mật khẩu và dấu sao bắt buộc. --%>
                <p class="text-8076"><span class="text-rgb-27-33-29">Password </span><span
                    class="text-rgb-255-56-60">*</span></p>
                                <div class="input-box-8077">
                  <%-- Trường mật khẩu gửi giá trị dưới tên password và gọi checkPassword khi người dùng nhập. --%>
                  <input type="password" id="regPwd" name="password" required placeholder="Choose a secure password"
                    class="figma-input" oninput="checkPassword()" style="padding-right: 90px;">
                  <%-- Nút biểu tượng mắt gọi togglePwd để hiện hoặc che mật khẩu. --%>
                  <div class="frame-8079" onclick="togglePwd('regPwd')"
                    style="cursor:pointer; position:absolute; right:16px; top:50%; transform:translateY(-50%); z-index:2;">
                                        <div class="eye-8080"><img src="${pageContext.request.contextPath}/images/vector-8081.svg"
                        class="vector-8081" alt="vector" /></div>
                                        <p class="text-8082"><span class="text-rgb-113-108-80">Show</span></p>
                                    </div>
                                </div>
                            </div>

              <%-- Bảng trạng thái hiển thị mật khẩu đã đạt từng quy tắc hay chưa. --%>
              <div class="password-specs-block-8083">
                <%-- Tiêu đề của nhóm quy tắc mật khẩu. --%>
                <p class="text-8084"><span class="text-rgb-113-108-80">Security Requirements</span></p>
                                <div class="requirement-grid-8085">
                  <%-- Yêu cầu độ dài 8–32 ký tự; JavaScript cập nhật icon-length và req-length. --%>
                  <div class="req-1-8086" style="display: flex; align-items: center; gap: 8px;">
                                        <div class="check-8087"><img id="icon-length" src="${pageContext.request.contextPath}/images/vector-8088.svg"
                        class="vector-8088" alt="vector" style="transition: filter 0.2s, opacity 0.2s;" /></div>
                                        <p class="text-8089" style="margin: 0;"><span id="req-length" class="text-rgb-140-137-127"
                        style="transition: color 0.3s;">8-32 characters</span></p>
                                    </div>
                  <%-- Yêu cầu có ít nhất một chữ cái viết hoa. --%>
                  <div class="req-2-8090" style="display: flex; align-items: center; gap: 8px;">
                                        <div class="check-8091"><img id="icon-upper" src="${pageContext.request.contextPath}/images/vector-8092.svg"
                        class="vector-8092" alt="vector" style="transition: filter 0.2s, opacity 0.2s;" /></div>
                                        <p class="text-8093" style="margin: 0;"><span id="req-upper" class="text-rgb-140-137-127"
                        style="transition: color 0.3s;">One uppercase letter</span></p>
                                    </div>
                  <%-- Yêu cầu có ít nhất một chữ cái viết thường. --%>
                  <div class="req-3-8094" style="display: flex; align-items: center; gap: 8px;">
                                        <div class="check-8095"><img id="icon-lower" src="${pageContext.request.contextPath}/images/vector-8096.svg"
                        class="vector-8096" alt="vector" style="transition: filter 0.2s, opacity 0.2s;" /></div>
                                        <p class="text-8097" style="margin: 0;"><span id="req-lower" class="text-rgb-140-137-127"
                        style="transition: color 0.3s;">One lowercase letter</span></p>
                                    </div>
                  <%-- Yêu cầu có số và ký tự đặc biệt theo chính sách mật khẩu. --%>
                  <div class="req-4-8098" style="display: flex; align-items: center; gap: 8px;">
                                        <div class="check-8099"><img id="icon-number" src="${pageContext.request.contextPath}/images/vector-8100.svg"
                        class="vector-8100" alt="vector" style="transition: filter 0.2s, opacity 0.2s;" /></div>
                                        <p class="text-8101" style="margin: 0;"><span id="req-number" class="text-rgb-140-137-127"
                        style="transition: color 0.3s;">One number &amp; special char</span></p>
                                    </div>
                                </div>
                            </div>

              <%-- Ô xác nhận mật khẩu được so sánh với mật khẩu chính trước khi gửi. --%>
              <div class="node-8102">
                <%-- Nhãn xác nhận mật khẩu và dấu sao bắt buộc. --%>
                <p class="text-8103"><span class="text-rgb-27-33-29">Confirm Password </span><span
                    class="text-rgb-255-56-60">*</span></p>
                                <div class="input-box-8104">
                  <%-- Người dùng nhập lại mật khẩu; validateRegister so sánh với regPwd. --%>
                  <input type="password" id="regConfirmPwd" name="confirmPassword" required
                    placeholder="Repeat chosen password" class="figma-input" oninput="checkPassword()" style="padding-right: 90px;">
                  <%-- Nút mắt hiện/che trường xác nhận mật khẩu. --%>
                  <div class="frame-8106" onclick="togglePwd('regConfirmPwd')"
                    style="cursor:pointer; position:absolute; right:16px; top:50%; transform:translateY(-50%); z-index:2;">
                                        <div class="eye-8107"><img src="${pageContext.request.contextPath}/images/vector-8108.svg"
                        class="vector-8108" alt="vector" /></div>
                                        <p class="text-8109"><span class="text-rgb-113-108-80">Show</span></p>
                                    </div>
                                </div>
                            </div>

              <%-- [BR-04] Hai ô đồng ý mặc định không chọn; cả Servlet và Service đều kiểm tra khi gửi form. --%>
              <div class="registration-agreements" style="display:grid;gap:12px;margin:18px 0;font-size:14px;line-height:1.6;">
                                <div style="display:flex;align-items:flex-start;gap:10px;">
                  <%-- Checkbox điều khoản gửi termsAccepted=true khi được chọn. --%>
                  <input type="checkbox" id="termsAccepted" name="termsAccepted" value="true" required style="margin-top:5px;accent-color:#716c50;">
                                    <div><label for="termsAccepted">${currentLang == 'vi' ? 'Tôi đồng ý với' : 'I agree to the'}</label>
                    <%-- Nút này mở nội dung Terms and Conditions, không submit form. --%>
                    <button type="button" data-legal-document="terms" style="border:0;background:none;padding:0;color:#716c50;text-decoration:underline;font:inherit;cursor:pointer;">Terms and Conditions</button>.</div>
                                </div>
                                <div style="display:flex;align-items:flex-start;gap:10px;">
                  <%-- Checkbox quyền riêng tư gửi privacyAccepted=true khi được chọn. --%>
                  <input type="checkbox" id="privacyAccepted" name="privacyAccepted" value="true" required style="margin-top:5px;accent-color:#716c50;">
                                    <div><label for="privacyAccepted">${currentLang == 'vi' ? 'Tôi đã đọc và đồng ý với' : 'I have read and agree to the'}</label>
                    <%-- Liên kết mở chính sách quyền riêng tư trong hộp thoại. --%>
                    <a id="healthPolicyLink" href="${pageContext.request.contextPath}/privacy-policy" aria-haspopup="dialog" aria-controls="healthPolicyDialog" style="color:#716c50;text-decoration:underline;">Privacy Policy</a>.</div>
                                </div>
                            </div>

              <%-- Vùng hiển thị lỗi từ server hoặc lỗi phát hiện ở trình duyệt. --%>
              <div id="formAlert" style="color: #ff383c; font-style: italic; font-size: 14px; font-weight: 500; margin-bottom: 14px; line-height: 1.4; text-align: left; <c:if test='${empty error}'>display:none;</c:if>">
                <%-- Chỉ in lỗi server khi biến error không rỗng; c:out escape nội dung trước khi hiển thị. --%>
                <c:if test="${not empty error}">
                  * <c:out value="${error}" />
                                </c:if>
                            </div>

              <%-- Nút submit kích hoạt validateRegister rồi gửi form nếu dữ liệu hợp lệ. --%>
              <button type="submit" id="btnSubmitRegister" class="primary-button-8111" style="cursor: pointer; transition: all 0.3s ease;">
                                <p class="text-8112"><span class="text-white">Join Free</span></p>
                            </button>

              <%-- Người đã có tài khoản có thể đi thẳng đến trang đăng nhập. --%>
              <div class="login-prompt-8113">
                                <p class="text-8114"><span class="text-rgb-140-137-127">Already a Grand Haven member?</span></p>
                                <a href="${pageContext.request.contextPath}/auth/login">
                                    <p class="text-8115"><span class="text-rgb-113-108-80">Log In</span></p>
                                </a>
                            </div>
                        </div>
                    </form>
                </div>

        <%-- Footer phụ của mẫu giao diện hiện đang bị ẩn bởi display:none. --%>
        <div class="footer-8116 auth-footer" style="display: none !important;">
          <%-- Khu vực thương hiệu, liên kết mạng xã hội, điều hướng và thông tin liên hệ. --%>
          <div class="footer-main-8117">
                        <div class="brand-block-8118">
              <%-- Tên thương hiệu ở chân trang. --%>
              <p class="text-8119"><span class="text-white">The Grand Haven</span></p>
              <%-- Câu giới thiệu ngắn của resort. --%>
              <p class="text-8120"><span class="text-rgb-214-208-188">A Secluded Tropical Retreat</span></p>
              <%-- Các icon mạng xã hội được dựng bằng ảnh SVG. --%>
              <div class="social-links-8121">
                                <div class="social-link-8122">
                                    <div class="contact-symbol-8123"><img src="${pageContext.request.contextPath}/images/glyph-8124.svg"
                      class="glyph-8124" alt="glyph" /></div>
                                </div>
                                <div class="social-link-8125">
                                    <div class="contact-symbol-8126"><img src="${pageContext.request.contextPath}/images/glyph-8127.svg"
                      class="glyph-8127" alt="glyph" /></div>
                                </div>
                                <div class="social-link-8128">
                                    <div class="contact-symbol-8129"><img src="${pageContext.request.contextPath}/images/glyph-8130.svg"
                      class="glyph-8130" alt="glyph" /></div>
                                </div>
                                <div class="social-link-8131">
                                    <div class="contact-symbol-8132"><img src="${pageContext.request.contextPath}/images/glyph-8133.svg"
                      class="glyph-8133" alt="glyph" /></div>
                                </div>
                            </div>
                        </div>

            <%-- Nhóm liên kết về lưu trú và gói nghỉ dưỡng. --%>
            <div class="footer-navigation-8134">
                            <p class="text-8135"><span class="text-rgb-214-208-188">Stay</span></p>
                            <p class="text-8136"><span class="text-rgb-246-243-236">Villas &amp; Suites</span></p>
                            <p class="text-8137"><span class="text-rgb-246-243-236">Retreat Packages</span></p>
                        </div>

            <%-- Nhóm liên kết về trải nghiệm, ẩm thực và spa. --%>
            <div class="footer-navigation-8139">
                            <p class="text-8140"><span class="text-rgb-214-208-188">Experiences</span></p>
                            <p class="text-8141"><span class="text-rgb-246-243-236">Dining</span></p>
                            <p class="text-8142"><span class="text-rgb-246-243-236">Spa &amp; Therapy</span></p>
                        </div>

            <%-- Thông tin liên hệ resort: địa chỉ, email, số điện thoại và giờ lưu trú. --%>
            <div class="contact-8146">
                            <p class="text-8147"><span class="text-rgb-214-208-188">Find Us</span></p>
              <%-- Địa chỉ/ghi chú về địa điểm resort. --%>
              <div class="address-8148">
                                <div class="contact-symbol-8149"><img src="${pageContext.request.contextPath}/images/glyph-8150.svg"
                    class="glyph-8150" alt="glyph" /></div>
                                <p class="text-8151"><span class="text-rgb-200-194-173">A secluded tropical shore · Arrival details
                    shared with confirmed guests</span></p>
                            </div>
              <%-- Email liên hệ. --%>
              <div class="email-8152">
                                <div class="contact-symbol-8153"><img src="${pageContext.request.contextPath}/images/glyph-8154.svg"
                    class="glyph-8154" alt="glyph" /></div>
                                <p class="text-8155"><span class="text-rgb-246-243-236">stay@thegrandhaven.com</span></p>
                            </div>
              <%-- Số điện thoại liên hệ. --%>
              <div class="phone-8156">
                                <div class="contact-symbol-8157"><img src="${pageContext.request.contextPath}/images/glyph-8158.svg"
                    class="glyph-8158" alt="glyph" /></div>
                                <p class="text-8159"><span class="text-rgb-246-243-236">+1 (888) 472-6836</span></p>
                            </div>
              <%-- Giờ nhận phòng và trả phòng được hiển thị ở footer. --%>
              <div class="stay-times-8160">
                                <div class="stay-time-8161">
                                    <div class="contact-symbol-8162"><img src="${pageContext.request.contextPath}/images/glyph-8163.svg"
                      class="glyph-8163" alt="glyph" /></div>
                                    <p class="text-8164"><span class="text-rgb-200-194-173">Check-in: 3:00 PM</span></p>
                                </div>
                                <div class="stay-time-8165">
                                    <div class="contact-symbol-8166"><img src="${pageContext.request.contextPath}/images/glyph-8167.svg"
                      class="glyph-8167" alt="glyph" /></div>
                                    <p class="text-8168"><span class="text-rgb-200-194-173">Check-out: 12:00 PM</span></p>
                                </div>
                            </div>
                        </div>
                    </div>

          <%-- Đường phân cách phần thông tin chính và phần bản quyền. --%>
          <div class="divider-8169"></div>

          <%-- Dòng cuối footer: bản quyền và các liên kết pháp lý. --%>
          <div class="footer-bottom-8170">
            <%-- Dòng thông tin bản quyền. --%>
            <p class="text-8171"><span class="text-rgb-168-158-135">© 2025 The Grand Haven. All rights reserved.</span>
                        </p>
            <%-- Các mục liên kết pháp lý và hỗ trợ. --%>
            <div class="legal-links-8172">
                            <p class="text-8173"><span class="text-rgb-200-194-173">FAQs</span></p>
                            <p class="text-8174"><span class="text-rgb-200-194-173">Privacy Policy</span></p>
                            <p class="text-8175"><span class="text-rgb-200-194-173">Terms of Stay</span></p>
                            <p class="text-8176"><span class="text-rgb-200-194-173">Cookie Preferences</span></p>
                            <p class="text-8177"><span class="text-rgb-200-194-173">Accessibility</span></p>
                        </div>
                    </div>
                </div>

            </div>

      <%-- [HÀNH VI JS] Hiện/ẩn mật khẩu, cập nhật yêu cầu mật khẩu và kiểm tra form trước khi submit. --%>
      <script>
        function togglePwd(id) {
          const p = document.getElementById(id);
          p.type = p.type === 'password' ? 'text' : 'password';
          const caption = p.parentElement.querySelector('[onclick] span');
          if (caption) caption.textContent = window.GH_I18N ? window.GH_I18N.text(p.type === 'text' ? 'Hide' : 'Show') : (p.type === 'text' ? 'Hide' : 'Show');
        }

        function checkPassword() {
          const pwd = document.getElementById('regPwd') ? document.getElementById('regPwd').value : '';
          const confirmPwd = document.getElementById('regConfirmPwd') ? document.getElementById('regConfirmPwd').value : '';

          const rules = [
            { textId: 'req-length', iconId: 'icon-length', ok: pwd.length >= 8 && pwd.length <= 32 },
            { textId: 'req-upper', iconId: 'icon-upper', ok: /[A-Z]/.test(pwd) },
            { textId: 'req-lower', iconId: 'icon-lower', ok: /[a-z]/.test(pwd) },
            { textId: 'req-number', iconId: 'icon-number', ok: /[0-9]/.test(pwd) && /[^A-Za-z0-9]/.test(pwd) }
          ];

          let allValid = true;

          rules.forEach(rule => {
            const elText = document.getElementById(rule.textId);
            const elIcon = document.getElementById(rule.iconId);

            if (pwd.length === 0) {
              allValid = false;
              if (elText) { elText.style.color = '#8C897F'; elText.style.fontWeight = 'normal'; }
              if (elIcon) { elIcon.style.filter = 'grayscale(1)'; elIcon.style.opacity = '0.35'; }
            } else if (rule.ok) {
              if (elText) { elText.style.color = '#2d6a4f'; elText.style.fontWeight = '600'; }
              if (elIcon) { elIcon.style.filter = 'none'; elIcon.style.opacity = '1'; }
            } else {
              allValid = false;
              if (elText) { elText.style.color = '#C0392B'; elText.style.fontWeight = '500'; }
              if (elIcon) {
                elIcon.style.filter = 'invert(27%) sepia(85%) saturate(2200%) hue-rotate(340deg) brightness(85%) contrast(90%)';
                elIcon.style.opacity = '0.9';
              }
            }
          });


          const pwdAlert = document.getElementById('pwdAlert');
          if (pwdAlert && allValid) {
            pwdAlert.style.display = 'none';
          }


          const confirmAlert = document.getElementById('confirmPwdAlert');
          if (confirmPwd.length > 0) {
            if (confirmPwd === pwd && confirmAlert) {
              confirmAlert.style.display = 'none';
            }
          }

          return allValid;
        }

        function showError(msg, focusEl) {
          const alertEl = document.getElementById('formAlert');
          if (alertEl) {
            alertEl.textContent = window.GH_I18N ? window.GH_I18N.text('* ' + msg) : '* ' + msg;
            alertEl.style.display = 'block';
          }
          if (focusEl) {
            try { focusEl.focus(); } catch (err) {}
          }
        }

        // Kiểm tra dữ liệu biểu mẫu ở trình duyệt trước khi gửi request lên Servlet.
        function validateRegister(e) {
          if (!document.getElementById('termsAccepted').checked || !document.getElementById('privacyAccepted').checked) {
            if (e) e.preventDefault();
            showError(window.GH_I18N ? window.GH_I18N.text('Please accept the Terms and Conditions and Privacy Policy to register.') : 'Please accept the Terms and Conditions and Privacy Policy to register.');
            return false;
          }
          const form = document.getElementById('registerForm');
          const firstName = form ? (form.querySelector('[name="firstName"]')?.value?.trim() || '') : '';
          const lastName = form ? (form.querySelector('[name="lastName"]')?.value?.trim() || '') : '';
          const phone = form ? (form.querySelector('[name="phone"]')?.value?.trim() || '') : '';
          const email = form ? (form.querySelector('[name="email"]')?.value?.trim() || '') : '';
          const pwd = document.getElementById('regPwd') ? document.getElementById('regPwd').value : '';
          const confirmPwd = document.getElementById('regConfirmPwd') ? document.getElementById('regConfirmPwd').value : '';

          const isVi = window.GH_I18N ? window.GH_I18N.detect() === 'vi' : document.documentElement.lang === 'vi';

          // 1. Kiểm tra họ và tên
          if (!firstName || !lastName) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập họ và tên' : 'Please enter your full name', !firstName ? form.querySelector('[name="firstName"]') : form.querySelector('[name="lastName"]'));
            return false;
          }

          // 2. Kiểm tra email & số điện thoại
          if (!email && !phone) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập email / số điện thoại' : 'Please enter email / phone number', form.querySelector('[name="email"]'));
            return false;
          }

          if (!email) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập email' : 'Please enter your email', form.querySelector('[name="email"]'));
            return false;
          }

          const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
          if (!emailRegex.test(email)) {
            if (e) e.preventDefault();
            showError(isVi ? 'Email không đúng định dạng' : 'Invalid email address format', form.querySelector('[name="email"]'));
            return false;
          }

          if (!phone) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập số điện thoại' : 'Please enter phone number', form.querySelector('[name="phone"]'));
            return false;
          }

          // 3. Kiểm tra mật khẩu
          if (!pwd) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập mật khẩu' : 'Please enter password', document.getElementById('regPwd'));
            return false;
          }

          const isPasswordValid = checkPassword();
          if (!isPasswordValid) {
            if (e) e.preventDefault();
            showError('Password must be at least 8 characters. Must contain: lowercase (a-z), uppercase (A-Z), at least one number (0-9) and one special character.', document.getElementById('regPwd'));
            return false;
          }

          // 4. Kiểm tra xác nhận mật khẩu
          if (!confirmPwd) {
            if (e) e.preventDefault();
            showError(isVi ? 'Vui lòng nhập mật khẩu xác nhận' : 'Please confirm your password', document.getElementById('regConfirmPwd'));
            return false;
          }

          if (confirmPwd !== pwd) {
            if (e) e.preventDefault();
            showError(isVi ? 'Mật khẩu xác nhận không khớp' : 'Passwords do not match', document.getElementById('regConfirmPwd'));
            return false;
          }

          const alertEl = document.getElementById('formAlert');
          if (alertEl) alertEl.style.display = 'none';
          return true;
        }

        // Tự động ẩn lỗi khi người dùng bắt đầu nhập lại
        document.addEventListener('DOMContentLoaded', function () {
          checkPassword();
          const form = document.getElementById('registerForm');
          if (form) {
            form.querySelectorAll('input').forEach(function (inp) {
              inp.addEventListener('input', function () {
                const alertEl = document.getElementById('formAlert');
                if (alertEl && alertEl.style.display !== 'none') {
                  alertEl.style.display = 'none';
                }
              });
            });
          }
        });

        document.addEventListener('DOMContentLoaded', checkPassword);
        window.addEventListener('load', checkPassword);
            </script>
      <%-- Footer chung cho trang hồ sơ/tài khoản. --%>
      <%@ include file="/views/fragments/profile-footer.jspf" %>
      <%-- Dialog hiển thị nội dung chính sách; script riêng điều khiển mở/đóng dialog. --%>
      <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/health-policy-dialog.css?v=20261104-1">
      <style>#btnSubmitRegister:disabled { opacity:.5; cursor:not-allowed !important; }</style>
      <dialog id="healthPolicyDialog" class="health-policy-dialog" aria-labelledby="healthPolicyTitle">
                <header class="health-policy-header">
                    <div><p>THE GRAND HAVEN</p><h2 id="healthPolicyTitle">Chính sách bảo vệ dữ liệu cá nhân</h2></div>
                    <button type="button" class="health-policy-x" data-policy-close aria-label="Đóng chính sách">×</button>
                </header>
                <div class="health-policy-content" tabindex="0" aria-label="Nội dung chính sách">
                    <%@ include file="/views/pages/personal-data-policy-body.jspf" %>
                </div>
                <footer class="health-policy-footer"><button type="button" data-policy-close>Đóng</button></footer>
      </dialog>
            <script src="${pageContext.request.contextPath}/assets/js/health-policy-dialog.js?v=20261104-1"></script>
      <%-- [HÀNH VI JS] Chỉ bật nút đăng ký khi cả điều khoản và chính sách riêng tư đã được đồng ý. --%>
      <script>
        (function () {
          var terms = document.getElementById('termsAccepted');
          var privacy = document.getElementById('privacyAccepted');
          var submit = document.getElementById('btnSubmitRegister');
          function updateAgreement() { submit.disabled = !terms.checked || !privacy.checked; }
          terms.addEventListener('change', updateAgreement);
          privacy.addEventListener('change', updateAgreement);
          window.addEventListener('pageshow', updateAgreement);
          updateAgreement();
        })();
            </script>
            <script src="${pageContext.request.contextPath}/assets/js/i18n-register.js?v=20261118-phone-error"></script>
            <script src="${pageContext.request.contextPath}/assets/js/i18n-auth.js?v=20261112-auth-2"></script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
        </body>

        </html>
