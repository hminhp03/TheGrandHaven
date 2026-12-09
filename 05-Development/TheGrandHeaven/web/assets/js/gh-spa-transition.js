/* The Grand Haven — Module 3 (Spa & Therapy): hướng hiệu ứng chuyển trang (View Transitions giữa các trang)
   và chuẩn bị khôi phục vị trí cuộn sau khi đổi ngôn ngữ.
   Nạp ĐỒNG BỘ trong <head> (head.jspf) để kịp bắt sự kiện pagereveal trước khi trang mới hiện lần đầu.
   Trình duyệt không hỗ trợ: không làm gì, trang vẫn chuyển bình thường và dùng hiệu ứng hiện dần trong CSS. */
(function () {
  'use strict';

  // Thứ tự bước của luồng đặt lịch (khách và lễ tân), so theo cuối đường dẫn để không phụ thuộc context path
  var FLOW_STEPS = [
    { path: '/spa/schedule/confirmation', step: 3 },
    { path: '/spa/schedule/slots', step: 2 },
    { path: '/spa/schedule', step: 1 },
    { path: '/spa/reception/slots', step: 2 },
    { path: '/spa/reception', step: 1 }
  ];

  // Khôi phục vị trí cuộn sau khi đổi ngôn ngữ (gh-spa.js mục 8 ghi, mục 9 đọc — cùng khoá LANG_SCROLL_KEY)
  var LANG_SCROLL_KEY = 'gh.langScroll';
  var LANG_SCROLL_MAX_AGE_MS = 30000;
  var RESTORE_FAILSAFE_MS = 1500;

  // Đường dẫn hiện tại, bỏ tham số lang (SpaLocaleFilter cũng bỏ tham số này khi quay lại trang)
  var currentPageKey = function () {
    var params = new URLSearchParams(window.location.search);
    params.delete('lang');
    var query = params.toString();
    return window.location.pathname + (query ? '?' + query : '');
  };

  var isRestoringScroll = false;
  try {
    var saved = JSON.parse(window.sessionStorage.getItem(LANG_SCROLL_KEY) || 'null');
    isRestoringScroll = !!saved && saved.url === currentPageKey()
        && Date.now() - saved.time < LANG_SCROLL_MAX_AGE_MS;
  } catch (ignored) {
    isRestoringScroll = false;
  }
  if (isRestoringScroll && !window.GH_SITE_MOTION) {
    // Ẩn trang trong lúc chờ cuộn về chỗ cũ; luôn hiện lại sau tối đa 1,5 giây dù có lỗi gì
    document.documentElement.classList.add('gh-scroll-restore');
    window.setTimeout(function () {
      document.documentElement.classList.remove('gh-scroll-restore');
    }, RESTORE_FAILSAFE_MS);
  }

  var stepOf = function (url) {
    if (!url) { return 0; }
    var path = new URL(url, window.location.href).pathname;
    for (var i = 0; i < FLOW_STEPS.length; i++) {
      if (path.slice(-FLOW_STEPS[i].path.length) === FLOW_STEPS[i].path) { return FLOW_STEPS[i].step; }
    }
    return 0;
  };

  // forward = đi tới bước sau; back = bấm "Quay lại" về bước trước; fade = mọi trường hợp còn lại
  var directionOf = function () {
    var activation = window.navigation && window.navigation.activation;
    if (!activation || !activation.from || !activation.entry) { return 'fade'; }
    var fromStep = stepOf(activation.from.url);
    var toStep = stepOf(activation.entry.url);
    if (fromStep === 0 || toStep === 0 || fromStep === toStep) { return 'fade'; }
    if (activation.navigationType === 'traverse') { return toStep < fromStep ? 'back' : 'forward'; }
    return toStep > fromStep ? 'forward' : 'fade';
  };

  window.addEventListener('pagereveal', function (e) {
    if (!e.viewTransition) { return; }
    // Đổi ngôn ngữ trên cùng trang: bỏ hiệu ứng chuyển trang để trang mở thẳng ở vị trí cuộn cũ
    if (isRestoringScroll) {
      document.documentElement.setAttribute('data-gh-nav', 'none');
      e.viewTransition.skipTransition();
      return;
    }
    // Đặt trên <html>: CSS chọn kiểu trượt theo thuộc tính này và tắt hiệu ứng hiện dần dự phòng.
    // Không gỡ thuộc tính sau khi xong, vì gỡ ra sẽ làm hiệu ứng hiện dần chạy lại.
    document.documentElement.setAttribute('data-gh-nav', directionOf());
  });
})();
