/** Detailed EN/VI text for sign-in, registration and email-verification feedback. */
(function () {
  'use strict';
  var phrases = {
    'Login - The Grand Haven': 'Đăng nhập - The Grand Haven',
    'Log In - The Grand Haven': 'Đăng nhập - The Grand Haven',
    'Not a Grand Haven member yet?': 'Bạn chưa là hội viên Grand Haven?',
    'Join Now': 'Đăng ký ngay',
    'Registration successful - The Grand Haven': 'Đăng ký thành công - The Grand Haven',
    '. The verification link expires in': '. Link xác thực sẽ hết hạn sau',
    '16 minutes': '16 phút',
    'Return to Login': 'Về trang đăng nhập',
    'Log In': 'Đăng nhập', 'Register': 'Đăng ký',
    'Email address': 'Địa chỉ email', 'Email Or Member ID': 'Địa chỉ email hoặc mã hội viên',
    'Password': 'Mật khẩu', 'Show': 'Hiện', 'Hide': 'Ẩn',
    'Enter your password': 'Nhập mật khẩu của bạn',
    'Create your account': 'Tạo tài khoản của bạn',
    'Choose a secure password': 'Chọn mật khẩu đủ mạnh',
    'Repeat chosen password': 'Nhập lại mật khẩu đã chọn',
    'Phone Number': 'Số điện thoại', 'First Name': 'Tên', 'Last Name': 'Họ',
    'e.g. Amelia': 'VD: An', 'e.g. Jones': 'VD: Nguyễn',
    'Security requirements': 'Yêu cầu bảo mật',
    'One number & special char': 'Ít nhất một chữ số và một ký tự đặc biệt',
    'Try demo accounts': 'Dùng thử tài khoản mẫu',
    'Guest': 'Khách hàng',
    'Fill guest account': 'Điền tài khoản Khách hàng',
    'Click to fill the guest credentials, then select': 'Bấm vào để tự động điền tài khoản và mật khẩu của khách, sau đó bấm',
    'to sign in': 'để đăng nhập',
    'Demo account filled. Select Log In to continue.': 'Đã điền tài khoản mẫu. Bấm Đăng nhập để tiếp tục.',
    'No email yet? Check your': 'Chưa nhận được email? Hãy kiểm tra thư mục',
    'Spam': 'Thư rác', 'or': 'hoặc', 'register again': 'đăng ký lại',
    'Payment successful. Please sign in again.': 'Đã thanh toán thành công, vui lòng đăng nhập lại.',
    'Payment failed. Please try again.': 'Thanh toán thất bại. Vui lòng thử lại.',
    'Your email has been verified. Please sign in.': 'Tài khoản đã được xác thực thành công! Vui lòng đăng nhập.',
    'Your password has been reset. Please sign in.': 'Mật khẩu đã được đặt lại thành công! Vui lòng đăng nhập.',
    'This account has no password. Please set a password before signing in.': 'Tài khoản chưa có mật khẩu. Hãy đặt mật khẩu trước khi đăng nhập.',
    'Set password and sign in': 'Đặt mật khẩu và đăng nhập',
    'Enter a new password': 'Nhập mật khẩu mới',
    'Invalid email/role or password.': 'Email hoặc mật khẩu không chính xác.',
    'Your email is not verified. Please check your inbox and follow the verification link.': 'Email chưa được xác thực. Vui lòng kiểm tra hộp thư và bấm vào link xác thực.',
    'Your account has been deactivated and this session has ended.': 'Tài khoản của bạn đã bị vô hiệu hóa (Deactivated). Phiên làm việc đã kết thúc.',
    'Your account has been deactivated. Please contact the system administrator.': 'Tài khoản của bạn đã bị vô hiệu hóa (Deactivated). Vui lòng liên hệ Quản lý Hệ thống để được hỗ trợ.',
    'This account has no password in the database. Enter a password below to save it and sign in.': 'Tài khoản này chưa có mật khẩu trong database. Vui lòng nhập mật khẩu vào ô bên dưới để lưu vào database (dạng chữ) và đăng nhập.',
    'Check your email!': 'Kiểm tra email của bạn!',
    'We sent an email-verification link to:': 'Chúng tôi đã gửi một đường link xác thực đến email:',
    'Open your inbox and select': 'Vui lòng mở hộp thư và bấm vào nút',
    'Verify Account': '“Xác Thực Tài Khoản”',
    'in the email to activate your account.': 'trong email để kích hoạt tài khoản của bạn.',
    'If you cannot find the email, check': 'Nếu không thấy email, hãy kiểm tra mục',
    'Spam folder': 'Thư rác (Spam)',
    'or the Promotions tab.': 'hoặc tab Quảng cáo.',
    'Back to Login': 'Quay lại Đăng nhập',
    'Email verification - The Grand Haven': 'Xác thực email - The Grand Haven',
    'Please follow the verification link sent to your email.': 'Vui lòng click vào link xác nhận đã được gửi đến email của bạn.',
    'This email is not registered.': 'Email chưa đăng ký trong hệ thống.',
    'This account is already verified. Please sign in.': 'Tài khoản đã được xác thực. Vui lòng đăng nhập.',
    'The verification link is invalid, expired or already used.': 'Đường link xác nhận không hợp lệ, đã hết hạn hoặc đã được sử dụng.',
    'Please complete this field.': 'Vui lòng điền trường này.',
    'Please enter a valid email address.': 'Vui lòng nhập địa chỉ email hợp lệ.'
  };
  window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || [];
  window.GH_I18N_EXTRA.push({ phrases: phrases, templates: [
    ['Account temporarily locked. Try again in {0} minute(s).', 'Tài khoản tạm thời bị khóa. Vui lòng thử lại sau {0} phút.']
  ], patterns: [] });
  function nativeMessage(field) {
    field.setCustomValidity('');
    var english = field.validity.valueMissing ? 'Please complete this field.'
      : field.validity.typeMismatch && field.type === 'email' ? 'Please enter a valid email address.' : '';
    if (english) { field.setCustomValidity(window.GH_I18N ? window.GH_I18N.text(english) : english); field.dataset.authValidation = english; }
  }
  document.addEventListener('invalid', function (event) {
    if (event.target.setCustomValidity) { nativeMessage(event.target); }
  }, true);
  document.addEventListener('input', function (event) {
    if (event.target.dataset && event.target.dataset.authValidation) {
      event.target.setCustomValidity(''); delete event.target.dataset.authValidation;
    }
  });
  document.addEventListener('gh:langchange', function () {
    document.querySelectorAll('[data-auth-validation]').forEach(nativeMessage);
  });
})();
