/** EN/VI display translations for registration; form values remain unchanged. */
(function () {
  'use strict';
  var phrases = {
    'I agree to the': 'Tôi đồng ý với',
    'I have read and agree to the': 'Tôi đã đọc và đồng ý với',
    'Please accept the Terms and Conditions and Privacy Policy to register.': 'Vui lòng đồng ý với Điều khoản và điều kiện và Chính sách bảo mật để đăng ký.',
    'Register - The Grand Haven': 'Đăng ký - The Grand Haven',
    'Vietnam': 'Việt Nam',
    'United States': 'Hoa Kỳ',
    'United Kingdom': 'Vương quốc Anh',
    'Australia': 'Úc',
    'Japan': 'Nhật Bản',
    'South Korea': 'Hàn Quốc',
    'Singapore': 'Singapore',
    '8-32 characters': '8–32 ký tự',
    'By selecting "Join Free", you agree to The Grand Haven Club': 'Khi chọn “Đăng ký miễn phí”, bạn đồng ý với',
    'Terms and Conditions': 'Điều khoản và điều kiện của The Grand Haven Club',
    'and acknowledge our': 'và xác nhận đã đọc',
    'Privacy Statement': 'Chính sách quyền riêng tư của chúng tôi',
    '. Members enjoy exclusive rates, digital resort keys, and reward nights.': '. Hội viên được hưởng mức giá riêng, khóa điện tử tại khu nghỉ dưỡng và các đêm nghỉ thưởng.',
    'Password must be at least 8 characters. Must contain: lowercase (a-z), uppercase (A-Z), at least one number (0-9) and one special character.': 'Mật khẩu phải có ít nhất 8 ký tự, gồm chữ thường (a-z), chữ hoa (A-Z), ít nhất một chữ số (0-9) và một ký tự đặc biệt.',
    'Please enter your full name': 'Vui lòng nhập họ và tên',
    'Please enter email / phone number': 'Vui lòng nhập email / số điện thoại',
    'Please enter your email': 'Vui lòng nhập email',
    'Please enter your phone number': 'Vui lòng nhập số điện thoại',
    'Please enter phone number': 'Vui lòng nhập số điện thoại',
    'Please enter password': 'Vui lòng nhập mật khẩu',
    'Invalid email address format': 'Email không đúng định dạng',
    'Please confirm your password': 'Vui lòng nhập mật khẩu xác nhận',
    'Passwords do not match': 'Mật khẩu xác nhận không khớp',
    'Passwords do not match.': 'Mật khẩu xác nhận không khớp.',
    'Password mismatch': 'Mật khẩu xác nhận không khớp',
    'Email is required.': 'Vui lòng nhập email.',
    'This email is already registered.': 'Email này đã được đăng ký.',
    'This phone number is already registered.': 'Số điện thoại này đã được đăng ký.'
  };
  Object.keys(phrases).forEach(function (key) {
    phrases['* ' + key] = '* ' + phrases[key];
  });
  window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || [];
  window.GH_I18N_EXTRA.push({ phrases: phrases, patterns: [] });
})();
