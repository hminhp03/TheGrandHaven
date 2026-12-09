/* The Grand Haven — Module 3 (Spa & Therapy). Không dùng thư viện; tắt JavaScript trang vẫn dùng được. */
(function () {
  'use strict';

  // 1. Hỏi lại trước khi gửi form huỷ / đánh dấu trạng thái
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.getAttribute('data-confirm'))) {
        e.preventDefault();
      }
    });
  });

  // 2. Đếm ký tự ghi chú
  document.querySelectorAll('[data-count-for]').forEach(function (out) {
    var field = document.getElementById(out.getAttribute('data-count-for'));
    if (!field) { return; }
    var max = parseInt(field.getAttribute('maxlength'), 10) || 0;
    var update = function () { out.textContent = field.value.length + ' / ' + max; };
    field.addEventListener('input', update);
    update();
  });

  // Chạy lại một animation CSS bằng cách gỡ lớp, ép trình duyệt tính lại bố cục rồi gắn lại lớp
  var replayClass = function (el, className) {
    el.classList.remove(className);
    void el.offsetWidth;
    el.classList.add(className);
  };

  // 3. Chọn slot: cập nhật tóm tắt (loé sáng ô vừa đổi), bật nút xác nhận
  var slotForm = document.querySelector('form[data-slot-form]');
  if (slotForm) {
    var submit = slotForm.querySelector('[data-slot-submit]');
    var timeOut = document.querySelector('[data-slot-time]');
    var whoOut = document.querySelector('[data-slot-who]');
    var showValue = function (out, value, isUserChange) {
      if (!out || out.textContent === value) { return; }
      out.textContent = value;
      if (isUserChange) { replayClass(out, 'is-flash'); }
    };
    var sync = function (e) {
      var picked = slotForm.querySelector('input[name="slot"]:checked');
      if (submit && !submit.classList.contains('is-loading')) { submit.disabled = !picked; }
      if (picked) {
        showValue(timeOut, picked.getAttribute('data-range'), !!e);
        showValue(whoOut, picked.getAttribute('data-who'), !!e);
      }
    };
    slotForm.querySelectorAll('input[name="slot"]').forEach(function (r) { r.addEventListener('change', sync); });
    [timeOut, whoOut].forEach(function (out) {
      if (out) { out.addEventListener('animationend', function () { out.classList.remove('is-flash'); }); }
    });
    sync();
  }

  // 4. Tô viền lựa chọn đang chọn (thay cho :has(), NetBeans chưa hỗ trợ cú pháp này)
  document.querySelectorAll('.gh-choice').forEach(function (group) {
    var labels = group.querySelectorAll('label');
    var mark = function () {
      labels.forEach(function (l) {
        var input = l.querySelector('input');
        l.classList.toggle('is-checked', !!(input && input.checked));
      });
    };
    group.addEventListener('change', mark);
    mark();
  });

  // 5. Nút gửi có data-busy-label: hiện vòng quay và khoá nút sau khi bấm, tránh gửi trùng
  //    (chạy sau mục 1 nên nếu khách bấm "Huỷ" ở hộp hỏi lại thì không khoá nút)
  var lockButton = function (button) {
    button.setAttribute('data-idle-html', button.innerHTML);
    button.disabled = true;
    button.classList.add('is-loading');
    button.setAttribute('aria-busy', 'true');
    button.innerHTML = '';
    var spinner = document.createElement('span');
    spinner.className = 'gh-btn__spinner';
    spinner.setAttribute('aria-hidden', 'true');
    button.appendChild(spinner);
    button.appendChild(document.createTextNode(button.getAttribute('data-busy-label')));
  };
  var unlockButton = function (button) {
    if (!button.classList.contains('is-loading')) { return; }
    button.innerHTML = button.getAttribute('data-idle-html');
    button.classList.remove('is-loading');
    button.removeAttribute('aria-busy');
    button.disabled = false;
  };
  var busyButtons = document.querySelectorAll('button[data-busy-label]');
  busyButtons.forEach(function (button) {
    var form = button.form;
    if (!form) { return; }
    form.addEventListener('submit', function (e) {
      if (button.classList.contains('is-loading')) {
        e.preventDefault();
        return;
      }
      if (!e.defaultPrevented) { lockButton(button); }
    });
  });
  // Khách bấm "Quay lại" sau khi gửi: trang lấy từ bộ nhớ đệm nên mở khoá nút
  window.addEventListener('pageshow', function (e) {
    if (e.persisted) { busyButtons.forEach(unlockButton); }
  });

  // 6. Thanh lọc hạng mục cho lưới thẻ dịch vụ: thêm nút theo data-category, gạch chân trượt theo nút đang chọn
  document.querySelectorAll('[data-filter-for]').forEach(function (bar) {
    var grid = document.getElementById(bar.getAttribute('data-filter-for'));
    if (!grid) { return; }
    var cards = grid.querySelectorAll('[data-category]');
    var categories = [];
    var labels = {};
    cards.forEach(function (card) {
      var category = card.getAttribute('data-category');
      if (category && categories.indexOf(category) < 0) {
        categories.push(category);
        // Nhan hien thi theo ngon ngu (data-category-label); gia tri loc van la hang muc goc trong CSDL.
        labels[category] = (card.getAttribute('data-category-label') || '').trim() || category;
      }
    });
    if (categories.length < 2) { return; }
    categories.forEach(function (category) {
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'gh-filter__btn';
      button.setAttribute('data-filter-value', category);
      button.setAttribute('aria-pressed', 'false');
      button.textContent = labels[category];
      bar.appendChild(button);
    });
    var ink = document.createElement('span');
    ink.className = 'gh-filter__ink';
    ink.setAttribute('aria-hidden', 'true');
    bar.appendChild(ink);
    bar.hidden = false;

    var moveInk = function () {
      var active = bar.querySelector('[aria-pressed="true"]');
      if (!active) { return; }
      ink.style.width = active.offsetWidth + 'px';
      var inkTop = active.offsetTop + active.offsetHeight + 5;
      ink.style.transform = 'translate(' + active.offsetLeft + 'px, ' + inkTop + 'px)';
    };
    var apply = function (value) {
      bar.querySelectorAll('.gh-filter__btn').forEach(function (b) {
        b.setAttribute('aria-pressed', String(b.getAttribute('data-filter-value') === value));
      });
      cards.forEach(function (card) {
        var isMatch = value === '' || card.getAttribute('data-category') === value;
        card.hidden = !isMatch;
        if (isMatch) { replayClass(card, 'is-entering'); }
      });
      moveInk();
    };
    bar.addEventListener('click', function (e) {
      var button = e.target.closest('.gh-filter__btn');
      if (button) { apply(button.getAttribute('data-filter-value')); }
    });
    cards.forEach(function (card) {
      card.addEventListener('animationend', function () { card.classList.remove('is-entering'); });
    });
    window.addEventListener('resize', moveInk);
    moveInk();
  });

  // 7. Header dính trên đầu khi cuộn: hiện bóng mờ khi đã rời đầu trang (is-scrolled);
  //    trên điện thoại thu gọn menu chính khi đã cuộn xa (is-compact). Hai ngưỡng khác nhau để khi header
  //    thấp đi, trình duyệt bù lại vị trí cuộn cũng không làm lớp bật / tắt liên tục.
  var COMPACT_ON_Y = 80;
  var COMPACT_OFF_Y = 8;
  var header = document.querySelector('.gh-header');
  if (header) {
    var markScrolled = function () {
      var y = window.scrollY;
      header.classList.toggle('is-scrolled', y > 4);
      if (y > COMPACT_ON_Y) {
        header.classList.add('is-compact');
      } else if (y < COMPACT_OFF_Y) {
        header.classList.remove('is-compact');
      }
    };
    window.addEventListener('scroll', markScrolled, { passive: true });
    markScrolled();
  }

  // Khoá và đường dẫn phải khớp với gh-spa-transition.js (đọc trong <head> để ẩn trang lúc khôi phục)
  var LANG_SCROLL_KEY = 'gh.langScroll';
  var LANG_SWITCH_DELAY_MS = 220;
  var currentPageKey = function () {
    var params = new URLSearchParams(window.location.search);
    params.delete('lang');
    var query = params.toString();
    return window.location.pathname + (query ? '?' + query : '');
  };
  var prefersReducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // 8. Nút gạt ngôn ngữ: ghi lại vị trí cuộn, cho núm trượt sang ngôn ngữ mới rồi mới chuyển trang.
  //    Nghe ở pha capture trên document để chạy TRƯỚC i18n.js: bộ dịch phía trình duyệt cũng bắt nút này và chỉ đổi chữ
  //    ngay tại chỗ, nên chuỗi do máy chủ dựng (tên liệu trình, thông báo...) bị dịch lẻ từng cụm, lẫn Anh–Việt.
  //    Trang Spa dựng song ngữ ở máy chủ nên phải tải lại qua /spa-lang.
  document.addEventListener('click', function (e) {
    var toggle = e.target && e.target.closest ? e.target.closest('[data-lang-switch]') : null;
    if (!toggle) { return; }
    {
      // Ctrl / Shift / chuột giữa: để trình duyệt mở tab mới như link thường
      if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) { return; }
      e.preventDefault();
      e.stopImmediatePropagation();
      try {
        window.sessionStorage.setItem(LANG_SCROLL_KEY, JSON.stringify({
          url: currentPageKey(), y: window.scrollY, time: Date.now()
        }));
      } catch (ignored) {
        // Trình duyệt chặn sessionStorage: vẫn đổi ngôn ngữ, chỉ không giữ được vị trí cuộn
      }
      toggle.setAttribute('data-lang', toggle.getAttribute('data-lang') === 'en' ? 'vi' : 'en');
      window.setTimeout(function () {
        window.location.href = toggle.href;
      }, (window.GH_SITE_MOTION || prefersReducedMotion) ? 0 : LANG_SWITCH_DELAY_MS);
    }
  }, true);

  // 9. Vừa đổi ngôn ngữ: cuộn về đúng chỗ cũ rồi mới hiện trang
  var restoreLangScroll = function () {
    var saved = null;
    try {
      saved = JSON.parse(window.sessionStorage.getItem(LANG_SCROLL_KEY) || 'null');
      window.sessionStorage.removeItem(LANG_SCROLL_KEY);
    } catch (ignored) {
      saved = null;
    }
    if (!saved || saved.url !== currentPageKey()) { return; }
    var targetY = saved.y;
    window.scrollTo(0, targetY);
    // Ảnh / font tải xong có thể làm trang dài ra: cuộn lại một lần nữa nếu người dùng chưa tự cuộn
    var hasUserScrolled = false;
    var markUserScroll = function () { hasUserScrolled = true; };
    ['wheel', 'touchstart', 'keydown'].forEach(function (type) {
      window.addEventListener(type, markUserScroll, { once: true, passive: true });
    });
    window.addEventListener('load', function () {
      if (!hasUserScrolled && Math.abs(window.scrollY - targetY) > 2) { window.scrollTo(0, targetY); }
    }, { once: true });
  };
  // (Q25: không còn bước chọn người đặt — người đặt mặc định là chính khách đang đăng nhập, nên không cần mã ở đây.)

  if (document.documentElement.classList.contains('gh-scroll-restore')) {
    restoreLangScroll();
    document.documentElement.classList.remove('gh-scroll-restore');
  }
})();
