/*
 * fnb-chef.js — Tương tác màn bếp Module 4 (UC17, UC18, Figma 37/38). Nguyễn Đức Cảnh.
 *
 *  - Bấm nút trên phiếu bếp ("Bắt đầu nấu", "Đã nấu xong", "Đã giao tới villa"): gửi form ở nền (fetch),
 *    KHÔNG tải lại trang, giữ nguyên vị trí cuộn. Phiếu trượt từ cột cũ sang cột mới (kỹ thuật FLIP);
 *    đơn đã giao thì phiếu mờ dần và rời khỏi bảng. Số liệu, thanh tiến độ, bảng nhu cầu cập nhật theo.
 *  - Màn chi tiết đơn: bấm nút → thanh tiến trình chạy sang bước tiếp theo tại chỗ.
 *
 * Server vẫn là nơi quyết định: trang trả về sau khi đổi trạng thái (POST → redirect → GET) được đọc
 * lại và dùng làm dữ liệu mới, nên số liệu trên màn hình luôn khớp database.
 * Không JS (hoặc lỗi mạng): form gửi theo cách thường, trang tải lại như trước.
 */
(function () {   // Hàm tự chạy ngay khi tải file (IIFE)
  'use strict';   // Chế độ nghiêm ngặt của JavaScript

  // Người dùng bật "giảm chuyển động" trong hệ điều hành thì tắt hiệu ứng
  var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var EASE = 'cubic-bezier(.2, .75, .2, 1)';   // Đường cong tốc độ dùng chung cho các hiệu ứng
  var busy = false;   // Cờ đang gửi một yêu cầu đổi trạng thái (chặn bấm 2 lần)

  // ------------------------------------------------------------ tiện ích
  function toast(message, isError) {   // Hàm hiện thông báo nhỏ góc màn hình (toast)
    if (!message) {   // Không có nội dung thì…
      return;   // …không làm gì
    }
    var box = document.querySelector('.fnb-toast');   // Tìm hộp thông báo đã có
    if (!box) {   // Chưa có thì tạo mới
      box = document.createElement('div');   // Tạo thẻ div
      box.className = 'fnb-toast';   // Class để CSS tạo kiểu (fnb.css)
      box.setAttribute('role', 'status');   // role=status: trình đọc màn hình đọc thông báo
      box.setAttribute('aria-live', 'polite');   // Đọc nhẹ nhàng, không cắt ngang
      document.body.appendChild(box);   // Gắn hộp vào cuối trang
    }
    box.textContent = message;   // Ghi nội dung thông báo
    box.classList.toggle('is-error', !!isError);   // Thông báo lỗi thì thêm class is-error (màu đỏ)
    box.classList.remove('is-shown');   // Gỡ class hiện để chạy lại hiệu ứng
    void box.offsetWidth;   // Ép trình duyệt vẽ lại (để hiệu ứng trượt vào chạy lại từ đầu)
    box.classList.add('is-shown');   // Thêm class is-shown → hộp trượt vào
    clearTimeout(box._timer);   // Huỷ hẹn giờ tắt của lần trước
    // Tự tắt sau 3,5 giây (lỗi: 6 giây)
    box._timer = setTimeout(function () { box.classList.remove('is-shown'); }, isError ? 6000 : 3500);
  }

  function animate(el, frames, options) {   // Hàm chạy hiệu ứng an toàn (Web Animations API)
    if (reduceMotion || !el.animate) {   // Tắt chuyển động hoặc trình duyệt không hỗ trợ thì…
      return { finished: Promise.resolve() };   // …trả về "đã xong" ngay, không chạy hiệu ứng
    }
    var anim = el.animate(frames, options);   // Chạy hiệu ứng
    // Trả về lời hứa khi hiệu ứng xong (bỏ qua lỗi nếu bị huỷ)
    return { finished: anim.finished ? anim.finished.catch(function () {}) : Promise.resolve() };
  }

  // Hàm thay một phần trang cũ bằng phần tương ứng trong trang mới server trả về
  function replace(oldEl, doc, selector) {
    var fresh = doc.querySelector(selector);   // Tìm phần mới trong HTML server trả về
    if (oldEl && fresh) {   // Có cả phần cũ và phần mới thì…
      var node = document.importNode(fresh, true);   // …sao chép phần mới vào trang hiện tại
      oldEl.replaceWith(node);   // …thay phần cũ
      return node;   // Trả về phần mới
    }
    return oldEl;   // Không thay được thì giữ phần cũ
  }

  function flashOf(doc) {   // Hàm đọc thông báo flash trong trang mới (do UpdateMealOrderStatusServlet đặt vào session)
    var ok = doc.querySelector('.fnb-flash--ok');   // Thông báo thành công
    var err = doc.querySelector('.fnb-flash--error');   // Thông báo lỗi
    // Trả về chữ của 2 loại thông báo
    return { ok: ok ? ok.textContent.trim() : '', error: err ? err.textContent.trim() : '' };
  }

// TrangThaiBep-6 KhachTraLai-6 TrangThaiChiTiet-6 XacNhanHop-4 → UpdateMealOrderStatusServlet.java dòng 38
// Hàm send: gửi form đổi trạng thái ở nền bằng fetch, không tải lại trang
  function send(form) {   // Hàm gửi form đổi trạng thái ở nền, không tải lại trang
    // Gom các ô của form (mã đơn, trạng thái mới, _csrf) thành dữ liệu gửi
    var body = new URLSearchParams(new FormData(form));
    return fetch(form.action, {   // Gửi tới form.action = /fnb/chef/order-status (UpdateMealOrderStatusServlet)
      method: 'POST',   // Phương thức POST vì thao tác ghi dữ liệu
      body: body,   // Thân request: các ô của form
      credentials: 'same-origin',   // Gửi kèm cookie phiên đăng nhập
      headers: { 'Accept': 'text/html' }   // Muốn nhận về trang HTML
    }).then(function (res) {   // Khi server trả lời (servlet redirect về màn bếp, fetch tự theo redirect)
      if (!res.ok || res.url.indexOf('/auth/login') >= 0) {   // Lỗi, hoặc bị đẩy về trang đăng nhập (hết phiên) thì…
        throw new Error('fallback');   // …ném lỗi để chuyển sang cách gửi form thường
      }
      return res.text();   // Lấy nội dung HTML trả về
    }).then(function (html) {   // Rồi…
      // …phân tích HTML thành một trang ảo để lấy từng phần
      return new DOMParser().parseFromString(html, 'text/html');
    });
  }

  function setBusy(button, on) {   // Hàm bật/tắt trạng thái "đang cập nhật" của nút
    if (!button) {   // Không có nút thì…
      return;   // …bỏ qua
    }
    if (on) {   // Bật:
      button.dataset.label = button.innerHTML;   // Nhớ chữ cũ của nút
      // Đổi chữ nút thành vòng xoay + "Đang cập nhật…"
      button.innerHTML = '<span class="fnb-spin" aria-hidden="true"></span> Đang cập nhật…';
      button.disabled = true;   // Khoá nút
    } else if (button.dataset.label) {   // Tắt và có chữ cũ:
      button.innerHTML = button.dataset.label;   // Trả lại chữ cũ
      button.disabled = false;   // Mở khoá nút
    }
  }

  // ------------------------------------------------------------ bảng điều phối: phiếu trượt sang cột mới
  function ticketRects(board) {   // Hàm ghi lại vị trí trên màn hình của mọi phiếu (bước "First" của kỹ thuật FLIP)
    var map = {};   // Bảng tra: mã đơn → vị trí
    board.querySelectorAll('.fnb-ticket[data-ref]').forEach(function (el) {   // Duyệt mọi phiếu có mã đơn (data-ref)
      map[el.dataset.ref] = el.getBoundingClientRect();   // Lưu vị trí của phiếu
    });
    return map;   // Trả về bảng tra
  }

  function leave(card) {   // Hàm hiệu ứng phiếu rời bảng khi đơn đã giao
    // Đơn đã giao: bản sao của phiếu nằm đè đúng chỗ cũ, hiện dấu ✓ rồi mờ dần, bay lên
    var r = card.getBoundingClientRect();   // Vị trí hiện tại của phiếu
    var ghost = card.cloneNode(true);   // Tạo bản sao của phiếu
    ghost.classList.add('fnb-ticket--ghost');   // Class ghost: bản sao nằm cố định đè lên chỗ cũ
    ghost.style.left = r.left + 'px';   // Đặt bản sao đúng toạ độ trái
    ghost.style.top = r.top + 'px';   // …đúng toạ độ trên
    ghost.style.width = r.width + 'px';   // …đúng chiều rộng
    ghost.style.height = r.height + 'px';   // …đúng chiều cao
    var stamp = document.createElement('div');   // Tạo con dấu "✓ Đã giao"
    stamp.className = 'fnb-ticket__stamp';   // Class tạo kiểu con dấu
    // Chữ theo ngôn ngữ trang
    stamp.textContent = document.documentElement.lang === 'vi' ? '✓ Đã giao' : '✓ Delivered';
    ghost.appendChild(stamp);   // Gắn con dấu vào bản sao
    document.body.appendChild(ghost);   // Gắn bản sao vào trang
    animate(ghost, [   // Chạy hiệu ứng trên bản sao:
      { transform: 'none', opacity: 1 },   // Lúc đầu: nguyên vẹn
      { transform: 'scale(1.02)', opacity: 1, offset: 0.35 },   // Phóng nhẹ
      { transform: 'translate(40px, -30px) scale(.9)', opacity: 0 }   // Bay lên, nhỏ lại và mờ hẳn
    // Kéo dài 0,9 giây, xong thì xoá bản sao
    ], { duration: 900, easing: EASE }).finished.then(function () { ghost.remove(); });
    if (reduceMotion) {   // Tắt chuyển động thì…
      ghost.remove();   // …xoá bản sao ngay
    }
  }

  function updateDashboard(form, doc) {   // Hàm cập nhật màn bếp sau khi đổi trạng thái (doc = trang mới server trả về)
    var board = document.querySelector('.fnb-board');   // Bảng hiện tại
    var card = form.closest('.fnb-ticket');   // Phiếu chứa form vừa bấm
    var ref = card ? card.dataset.ref : '';   // Mã đơn của phiếu đó
    var before = ticketRects(board);   // Ghi vị trí mọi phiếu trước khi thay bảng

    if (!doc.querySelector('.fnb-board')) {   // Trang mới không có bảng (lỗi bất thường) thì…
      throw new Error('fallback');   // …ném lỗi để tải lại trang theo cách thường
    }
    // Số liệu, tiến độ, bảng nhu cầu: thay bằng bản mới từ server
    replace(document.querySelector('.fnb-stats'), doc, '.fnb-stats');   // Thay ô số liệu tổng
    var progress = replace(document.querySelector('.fnb-progress'), doc, '.fnb-progress');   // Thay thanh tiến độ
    replace(document.querySelector('#demand'), doc, '#demand');   // Thay bảng nhu cầu nguyên liệu (#demand)
    var newBoard = replace(board, doc, '.fnb-board');   // Thay cả bảng phiếu
    bindForms(newBoard);   // Gắn lại sự kiện cho các form trong bảng mới

    // Thanh tiến độ chạy từ độ dài cũ sang mới
    if (progress) {   // Có thanh tiến độ thì…
      progress.querySelectorAll('.fnb-seg').forEach(function (seg) {   // …cho từng đoạn chạy hiệu ứng
        // Từ ngắn và mờ sang đầy đủ
        animate(seg, [{ transform: 'scaleX(.6)', opacity: .5 }, { transform: 'none', opacity: 1 }],
                { duration: 600, easing: EASE });   // Trong 0,6 giây
      });
    }

    var moved = null;   // Phiếu vừa đổi trạng thái (nếu còn trên bảng)
    // Duyệt phiếu trong bảng mới (bước "Last" của FLIP)
    newBoard.querySelectorAll('.fnb-ticket[data-ref]').forEach(function (el) {
      var from = before[el.dataset.ref];   // Vị trí cũ của phiếu này
      if (!from) {   // Phiếu mới xuất hiện thì…
        return;   // …không cần hiệu ứng
      }
      var to = el.getBoundingClientRect();   // Vị trí mới
      var dx = from.left - to.left;   // Độ lệch ngang cũ − mới
      var dy = from.top - to.top;   // Độ lệch dọc cũ − mới
      if (el.dataset.ref === ref) {   // Đây là phiếu vừa bấm:
        moved = el;   // Ghi nhớ phiếu đã di chuyển
        el.classList.add('is-flying');   // Class is-flying: nổi lên trên các phiếu khác
        animate(el, [   // Hiệu ứng bay từ chỗ cũ sang chỗ mới (bước "Invert" + "Play"):
          // Bắt đầu đúng ở vị trí cũ
          { transform: 'translate(' + dx + 'px, ' + dy + 'px) scale(1)', boxShadow: '0 4px 12px rgba(39,41,31,.08)' },
          // Giữa đường: nhấc lên và phóng to nhẹ
          { transform: 'translate(' + (dx * 0.5) + 'px, ' + (dy * 0.5 - 24) + 'px) scale(1.04)', boxShadow: '0 24px 48px rgba(39,41,31,.22)', offset: 0.5 },
          { transform: 'none', boxShadow: '0 4px 12px rgba(39,41,31,.08)' }   // Kết thúc ở vị trí mới
        ], { duration: 750, easing: EASE }).finished.then(function () {   // Kéo dài 0,75 giây; xong thì…
          el.classList.remove('is-flying');   // …bỏ class bay
          /* [HIỆU ỨNG #14] Gắn class is-arrived → thẻ đơn nháy viền 1,6 giây (CSS fnb.css dòng 1538); 1,6 giây sau gỡ class.
           */
          el.classList.add('is-arrived');   // [HIỆU ỨNG #14] thêm class is-arrived → viền nháy
          setTimeout(function () { el.classList.remove('is-arrived'); }, 1600);   // 1,6 giây sau gỡ class
          var r = el.getBoundingClientRect();   // Vị trí phiếu sau khi tới
          if (r.top < 0 || r.bottom > window.innerHeight) {   // Phiếu nằm ngoài màn hình thì…
            el.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'nearest' });   // …cuộn tới phiếu
          }
        });
      } else if (dx || dy) {   // Phiếu khác bị xê dịch:
        // …trượt nhẹ từ chỗ cũ về chỗ mới
        animate(el, [{ transform: 'translate(' + dx + 'px, ' + dy + 'px)' }, { transform: 'none' }],
                { duration: 450, easing: EASE });   // Trong 0,45 giây
      }
    });

    // Phiếu không còn trên bảng (đã giao) → hiệu ứng rời đi
    if (!moved && card) {   // Phiếu vừa bấm không còn trên bảng (đã giao xong) thì…
      leave(card);   // …chạy hiệu ứng rời bảng (dòng 116)
    }
    // Số đếm của cột vừa thay đổi nhảy nhẹ
    newBoard.querySelectorAll('.fnb-col__count').forEach(function (count) {   // Duyệt các ô số đếm của cột
      // Nhảy nhẹ để báo số đã đổi
      animate(count, [{ transform: 'scale(1.35)' }, { transform: 'none' }], { duration: 400, easing: EASE });
    });
  }

  // ------------------------------------------------------------ chi tiết đơn: thanh tiến trình chạy tại chỗ
  function updateDetail(doc) {   // Hàm cập nhật màn chi tiết đơn (meal-order-detail.jsp) sau khi đổi trạng thái
    var flow = document.querySelector('.fnb-flow');   // Khung thanh tiến trình
    // Vị trí bước đang hiện tại trên thanh tiến trình cũ (−1 nếu không có)
    var oldCurrent = flow ? Array.prototype.indexOf.call(flow.querySelectorAll('.fnb-stepper-line li'),
            flow.querySelector('.fnb-stepper-line li.is-current')) : -1;   // …tìm thẻ li có class is-current
    if (!doc.querySelector('.fnb-flow')) {   // Trang mới không có thanh tiến trình thì…
      throw new Error('fallback');   // …ném lỗi để tải lại trang theo cách thường
    }
    // Thay phần đầu đơn (mã đơn, nhãn trạng thái)
    replace(document.querySelector('.fnb-orderhead'), doc, '.fnb-orderhead');
    var newFlow = replace(flow, doc, '.fnb-flow');   // Thay thanh tiến trình bằng bản mới
    bindForms(newFlow);   // Gắn lại sự kiện cho form trong phần mới
    var steps = newFlow.querySelectorAll('.fnb-stepper-line li');   // Các bước trên thanh mới
    if (oldCurrent >= 0 && steps[oldCurrent]) {   // Có bước cũ thì…
      steps[oldCurrent].classList.add('is-justdone');   // …bước vừa xong chạy hiệu ứng "vừa hoàn thành"
      if (steps[oldCurrent + 1]) {   // Có bước kế tiếp thì…
        steps[oldCurrent + 1].classList.add('is-filling');   // …bước kế tiếp chạy hiệu ứng "đang lấp đầy"
      }
    }
    var pill = document.querySelector('.fnb-orderhead .fnb-pill');   // Nhãn trạng thái ở đầu đơn
    if (pill) {   // Có nhãn thì…
      // …phóng to rồi thu lại để báo đã đổi
      animate(pill, [{ transform: 'scale(1.25)' }, { transform: 'none' }], { duration: 500, easing: EASE });
    }
  }

  // ------------------------------------------------------------ gắn sự kiện
  // Hộp xác nhận giữa màn hình (thay cho window.confirm) — dùng đúng màu/chữ của màn bếp
  var confirmBox = null;   // Hộp thoại hỏi lại (chỉ tạo một lần, dùng lại)
  function isVi() {   // Hàm kiểm tra trang đang ở tiếng Việt
    // Đọc ngôn ngữ từ thẻ <html lang> hoặc data-lang của body
    var l = (document.documentElement.getAttribute('lang') || (document.body && document.body.getAttribute('data-lang')) || '').toLowerCase();
    return l.indexOf('vi') === 0;   // Bắt đầu bằng "vi" là tiếng Việt
  }
  /* [HIỆU ỨNG #15] HỘP THOẠI HỎI LẠI của màn bếp (từ khóa: hộp thoại xác nhận, Hủy, Xác nhận): tạo <dialog class="fnb-confirm"> một lần bằng JavaScript, đặt tiêu đề = chữ trên nút vừa bấm, nội dung = data-confirm của form. Hai nút "Hủy" / "Xác nhận" do JS tạo (không có trong JSP). Bấm "Xác nhận" mới chạy run(form) để gửi POST. Hiệu ứng hiện: fnb.css .fnb-confirm[open] (dòng 2642).
   */
  // Hàm hiện hộp thoại Hủy / Xác nhận trước khi đổi trạng thái; onOk chạy khi bấm Xác nhận
// TrangThaiBep-4 KhachTraLai-4 TrangThaiChiTiet-4 → dòng 341
// Hàm askConfirm: hiện hộp hỏi lại trước khi đổi trạng thái
  function askConfirm(form, message, onOk) {
    // Trình duyệt quá cũ không có thẻ <dialog> thì…
    if (!window.HTMLDialogElement || typeof HTMLDialogElement.prototype.showModal !== 'function') {
      if (window.confirm(message)) { onOk(); }   // …dùng hộp confirm có sẵn của trình duyệt
      return;   // Dừng
    }
    if (!confirmBox) {   // Chưa tạo hộp thoại thì tạo
      confirmBox = document.createElement('dialog');   // Tạo thẻ <dialog>
      confirmBox.className = 'fnb-confirm';   // Class tạo kiểu (fnb.css)
      confirmBox.setAttribute('aria-labelledby', 'fnb-confirm-title');   // Tiêu đề hộp cho trình đọc màn hình
      confirmBox.innerHTML =   // Nội dung HTML của hộp:
        '<div class="fnb-confirm__card">' +   // Khung thẻ
        '<p class="fnb-confirm__ref"></p>' +   // Dòng mã đơn
        '<h2 class="fnb-confirm__title" id="fnb-confirm-title"></h2>' +   // Tiêu đề (tên nút vừa bấm)
        '<p class="fnb-confirm__msg"></p>' +   // Câu hỏi lại
        '<div class="fnb-confirm__actions">' +   // Hàng nút
// HuyHop-1 → dòng 304
// Dòng này: tạo nút Hủy trong hộp hỏi lại
        '<button type="button" class="fnb-confirm__btn fnb-confirm__btn--no"></button>' +   // Nút Hủy
// XacNhanHop-1 → dòng 307
// Dòng này: tạo nút Xác nhận trong hộp hỏi lại
        '<button type="button" class="fnb-confirm__btn fnb-confirm__btn--yes"></button>' +   // Nút Xác nhận
        '</div></div>';   // Đóng các thẻ
      document.body.appendChild(confirmBox);   // Gắn hộp vào trang
      // Bấm ra ngoài thẻ = hủy
      // Bấm vào vùng tối ngoài thẻ → đóng như bấm Hủy
      confirmBox.addEventListener('click', function (e) { if (e.target === confirmBox) { confirmBox.close('cancel'); } });
    }
    var vi = isVi();   // Ngôn ngữ trang
    var btn = form.querySelector('button[type="submit"]');   // Nút submit của form vừa bấm (ví dụ "Bắt đầu nấu")
    var refInput = form.querySelector('input[name="ref"]');   // Ô ẩn ref = mã đơn
    // Tiêu đề = chữ trên nút, bỏ ký tự mũi tên, gọn khoảng trắng
    var title = btn ? btn.textContent.replace(/[\u2192\u21A9]/g, '').replace(/\s+/g, ' ').trim() : '';
    // Ghi "Đơn <mã>"
    confirmBox.querySelector('.fnb-confirm__ref').textContent = refInput ? (vi ? 'Đơn ' : 'Order ') + refInput.value : '';
    confirmBox.querySelector('.fnb-confirm__title').textContent = title;   // Ghi tiêu đề
    // Ghi câu hỏi (lấy từ data-confirm của form trong chef-dashboard.jsp)
    confirmBox.querySelector('.fnb-confirm__msg').textContent = message;
    var no = confirmBox.querySelector('.fnb-confirm__btn--no');   // Nút Hủy
    var yes = confirmBox.querySelector('.fnb-confirm__btn--yes');   // Nút Xác nhận
    no.textContent = vi ? 'Hủy' : 'Cancel';   // Chữ nút Hủy theo ngôn ngữ
    yes.textContent = vi ? 'Xác nhận' : 'Confirm';   // Chữ nút Xác nhận theo ngôn ngữ
    // Gỡ trình nghe cũ bằng cách thay nút
    var no2 = no.cloneNode(true), yes2 = yes.cloneNode(true);   // Sao chép 2 nút để bỏ sự kiện cũ của lần hỏi trước
    no.parentNode.replaceChild(no2, no);   // Thay nút Hủy
    yes.parentNode.replaceChild(yes2, yes);   // Thay nút Xác nhận
    // Bấm Hủy → đóng hộp với kết quả cancel
// HuyHop-2 → hết
// Dòng này: bấm Hủy thì đóng hộp, không làm gì
    no2.addEventListener('click', function () { confirmBox.close('cancel'); });
// XacNhanHop-2 → dòng 341
// Dòng này: bấm Xác nhận thì đóng hộp với kết quả ok, rồi chạy run
    yes2.addEventListener('click', function () { confirmBox.close('ok'); });   // Bấm Xác nhận → đóng hộp với kết quả ok
    confirmBox.onclose = function () {   // Khi hộp đóng:
      confirmBox.onclose = null;   // Bỏ sự kiện để lần sau không chạy lại
      if (confirmBox.returnValue === 'ok') { onOk(); }   // Kết quả ok thì chạy onOk (gửi form)
    };
    confirmBox.returnValue = '';   // Xoá kết quả cũ
    confirmBox.showModal();   // Mở hộp ở giữa màn hình, chặn bấm phía sau
    yes2.focus();   // Đưa con trỏ vào nút Xác nhận
  }

// TrangThaiBep-3 KhachTraLai-3 TrangThaiChiTiet-3 → dòng 255
// Hàm onSubmit: chặn gửi form bình thường, hỏi lại rồi mới gửi
  function onSubmit(event) {   // Hàm chạy khi bấm nút trên phiếu bếp (submit form data-chef-action)
    var form = event.currentTarget;   // Form vừa được gửi
    if (busy) {   // Đang có yêu cầu chạy thì…
      event.preventDefault();   // …chặn gửi thêm
      return;
    }
    var ask = form.getAttribute('data-confirm');   // Câu hỏi lại trong data-confirm của form
    if (ask) {   // Có câu hỏi thì…
      // Mọi lần đổi trạng thái đều hỏi lại để tránh bấm nhầm (chưa có hoàn tác)
      event.preventDefault();   // …chặn gửi ngay
      askConfirm(form, ask, function () { run(form); });   // …hiện hộp thoại, Xác nhận thì gọi run (dòng 341)
      return;
    }
    if (!window.fetch || !window.DOMParser || !window.URLSearchParams) {   // Trình duyệt thiếu fetch/DOMParser thì…
      return;   // …để form gửi theo cách thường (tải lại trang)
    }
    event.preventDefault();   // Chặn tải lại trang
    run(form);   // Gửi ở nền
  }

// TrangThaiBep-5 KhachTraLai-5 TrangThaiChiTiet-5 XacNhanHop-3 → dòng 73
// Hàm run: gửi form ở nền rồi cập nhật bảng bếp / trang chi tiết
  function run(form) {   // Hàm gửi form ở nền và cập nhật màn hình
    if (busy) {   // Đang có yêu cầu chạy thì…
      return;   // …bỏ qua
    }
    if (!window.fetch || !window.DOMParser || !window.URLSearchParams) {   // Trình duyệt thiếu tính năng thì…
      form.removeEventListener('submit', onSubmit);   // …gỡ sự kiện để không bị chặn lại
      form.submit();   // …gửi form theo cách thường
      return;
    }
    busy = true;   // Đánh dấu đang gửi
    var button = form.querySelector('button[type="submit"]');   // Nút submit của form
    setBusy(button, true);   // Đổi nút sang "Đang cập nhật…"
    var isDashboard = !!form.closest('.fnb-board');   // Form nằm trên bảng điều phối hay màn chi tiết đơn

    var posted = false;   // Cờ: server đã nhận và trả lời chưa
    // Gửi form (hàm send dòng 73) → POST /fnb/chef/order-status → UpdateMealOrderStatusServlet dòng 104 để Service
    //   đổi trạng thái trong DB
    send(form).then(function (doc) {
      posted = true;   // Server đã trả lời
      var flash = flashOf(doc);   // Đọc thông báo flash trong trang trả về
      if (flash.error) {   // Có lỗi (M4-004/007/009…) thì…
        setBusy(button, false);   // …trả nút về như cũ
        toast(flash.error, true);   // …hiện thông báo lỗi
        return;
      }
      if (isDashboard) {   // Trên bảng điều phối thì…
        updateDashboard(form, doc);   // …cập nhật bảng (dòng 142)
      } else {
        updateDetail(doc);   // Màn chi tiết thì cập nhật thanh tiến trình (dòng 216)
      }
      // Xoá các thông báo cũ in sẵn trên trang
      document.querySelectorAll('.fnb-content > .fnb-flash').forEach(function (el) { el.remove(); });
      toast(flash.ok, false);   // Hiện thông báo thành công
    }).catch(function () {   // Có lỗi trong quá trình trên:
      if (posted) {   // Server đã đổi trạng thái rồi thì…
        // Server đã đổi trạng thái nhưng không vẽ lại tại chỗ được → tải lại trang, KHÔNG gửi lại form
        window.location.reload();   // …tải lại trang (GET), không gửi lại form
        return;
      }
      // Chưa gửi được (mất mạng, hết phiên…) → gửi form theo cách thường
      form.removeEventListener('submit', onSubmit);   // …gỡ sự kiện
      form.submit();   // …gửi form theo cách thường
    }).then(function () {   // Cuối cùng:
      busy = false;   // …mở khoá cho lần bấm sau
    });
  }

  function bindForms(root) {   // Hàm gắn sự kiện submit cho các form đổi trạng thái
    // Tìm mọi form có data-chef-action (trong root hoặc cả trang)
    (root || document).querySelectorAll('form[data-chef-action]').forEach(function (form) {
      form.addEventListener('submit', onSubmit);   // Bấm nút → chạy onSubmit (dòng 319 để hỏi lại trước khi gửi)
    });
  }

  // ------------------------------------------------------------ menu bên trái: cuộn mượt tới mục trên cùng trang
  function bindSideNav() {   // Hàm làm menu trái cuộn mượt tới từng mục
    var links = document.querySelectorAll('.fnb-side__nav a[data-nav]');   // Các link menu có data-nav
    if (!document.querySelector('.fnb-board, .fnb-dayempty')) {   // Trang không có bảng điều phối thì…
      return;   // …không làm gì
    }
    links.forEach(function (link) {   // Duyệt từng link
// HangDoi-2 → #queue · NhuCau-2 → #demand
// Dòng này: bấm mục menu trái thì cuộn mượt tới phần đó
      link.addEventListener('click', function (event) {   // Khi bấm link:
        var key = link.dataset.nav;   // Mục cần tới
        // "top" là đầu trang, còn lại tìm phần tử có id đó
        var target = key === 'top' ? document.body : document.getElementById(key);
        if (!target && key !== 'top') {   // Không thấy mục thì…
          target = document.querySelector('.fnb-dayempty');   // …cuộn tới thông báo "không có đơn"
        }
        if (!target) {   // Vẫn không có thì…
          return;   // …để link chạy bình thường
        }
        event.preventDefault();   // Chặn nhảy trang
        // Đánh dấu link đang chọn
        links.forEach(function (other) { other.classList.toggle('is-active', other === link); });
        if (key === 'top') {   // Mục đầu trang:
          window.scrollTo({ top: 0, behavior: reduceMotion ? 'auto' : 'smooth' });   // …cuộn mượt lên đầu
        } else {
          // Mục khác: cuộn mượt tới mục
          target.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'start' });
        }
        if (target.id) {   // Mục có id thì…
          history.replaceState(null, '', '#' + target.id);   // …đổi #id trên thanh địa chỉ (không thêm lịch sử)
        }
      });
    });
  }

  // ------------------------------------------------------------ bảng điều phối: tự làm mới mỗi 30 giây
  // Chỉ thay phần [data-fnb-live] (số liệu, bảng đơn, nhu cầu) — không tải lại trang, giữ chỗ cuộn.
  // Dừng khi tab bị ẩn (quay lại thì cập nhật ngay), dời lại khi người dùng vừa thao tác (10 giây)
  // hoặc đang gửi một nút chuyển trạng thái. Báo nhẹ khi có đơn mới / đơn vừa sẵn sàng giao.
  function bindAutoRefresh() {   // Hàm tự làm mới bảng điều phối mỗi 30 giây
    var live = document.querySelector('[data-fnb-live]');   // Vùng tự làm mới (data-fnb-live trong chef-dashboard.jsp)
    if (!live || !window.fetch || !window.DOMParser) {   // Không có vùng này hoặc trình duyệt thiếu tính năng thì…
      return;   // …không tự làm mới
    }
    var INTERVAL = 30000, QUIET = 10000;   // Chu kỳ 30 giây; im lặng 10 giây sau khi người dùng thao tác
    var vi = document.documentElement.lang === 'vi';   // Trang tiếng Việt?
    var label = document.querySelector('[data-fnb-updated]');   // Chỗ hiện "Cập nhật lúc …"
    // Lần thao tác cuối, lúc làm mới kế tiếp, lúc cập nhật gần nhất, cờ đang tải
    var lastTouch = 0, nextAt = Date.now() + INTERVAL, updatedAt = new Date(), loading = false;

    // Hàm định dạng giờ:phút
    function hm(d) { return d.getHours() + ':' + (d.getMinutes() < 10 ? '0' : '') + d.getMinutes(); }
    function paintLabel() {   // Hàm ghi dòng "Cập nhật lúc … · tự làm mới sau … giây"
      if (!label) { return; }   // Không có chỗ hiện thì bỏ qua
      var left = Math.max(0, Math.ceil((nextAt - Date.now()) / 1000));   // Số giây còn lại tới lần làm mới
      label.textContent = vi   // Ghi chữ theo ngôn ngữ:
          ? 'Cập nhật lúc ' + hm(updatedAt) + ' · tự làm mới sau ' + left + ' giây'   // …tiếng Việt
          : 'Updated ' + hm(updatedAt) + ' · auto-refresh in ' + left + 's';   // …tiếng Anh
    }
    function columns(root) {   // Hàm lập bảng tra: mã đơn → cột trạng thái đang đứng
      var map = {};   // Bảng tra
      root.querySelectorAll('.fnb-col').forEach(function (col) {   // Duyệt từng cột
        var m = col.className.match(/fnb-col--([\w-]+)/);   // Lấy tên cột từ class fnb-col--<tên>
        // Ghi cột của từng phiếu
        col.querySelectorAll('.fnb-ticket[data-ref]').forEach(function (t) { map[t.dataset.ref] = m ? m[1] : ''; });
      });
      return map;   // Trả về bảng tra
    }
    function busyNow() {   // Hàm kiểm tra có nên hoãn làm mới không
      var a = document.activeElement;   // Phần tử đang được thao tác
      // Đang gửi, đang tải, tab ẩn, hoặc người dùng vừa thao tác < 10 giây
      return busy || loading || document.hidden || Date.now() - lastTouch < QUIET
          // …hoặc đang ở thanh chọn ngày / một form đổi trạng thái
          || (a && a.closest && a.closest('.fnb-daybar, form[data-chef-action]'));
    }
// LamMoiBep-3 → MealPrepDashboardServlet.java dòng 32
// Hàm refresh: tải lại bảng bếp ở nền rồi thay các phiếu
    function refresh(force) {   // Hàm làm mới bảng (force = làm ngay, không hoãn)
      // The persistent staff shell keeps this document alive behind the current workspace.
      // Đang mở một màn khác trong khung nhân viên thì không làm mới
      if (document.body.classList.contains('staff-workspace-active')) return;
      if (!force && busyNow()) {   // Không ép và đang bận thì…
        nextAt = Date.now() + 5000;   // thử lại sau 5 giây
        return;
      }
      loading = true;   // Đánh dấu đang tải
      var url = location.pathname + location.search;   // Địa chỉ trang hiện tại (/fnb/chef/dashboard?date=…)
      // Tải lại trang ở nền bằng GET → MealPrepDashboardServlet dòng 60 để dựng lại bảng bếp
      fetch(url, { credentials: 'same-origin', headers: { 'Accept': 'text/html' } }).then(function (res) {
        // Lỗi hoặc hết phiên thì dừng
        if (!res.ok || res.url.indexOf('/auth/login') >= 0) { throw new Error('stop'); }
        return res.text();   // Lấy HTML
      }).then(function (html) {   // Rồi…
        var doc = new DOMParser().parseFromString(html, 'text/html');   // …phân tích HTML
        var fresh = doc.querySelector('[data-fnb-live]');   // Vùng tự làm mới trong trang mới
        if (!fresh) { return; }   // Không có thì thôi
        var before = columns(live), after = columns(fresh);   // Bảng tra cột của từng đơn trước và sau
        if (live.innerHTML !== fresh.innerHTML) {   // Nội dung có thay đổi thì…
          live.innerHTML = fresh.innerHTML;   // …thay vùng cũ bằng nội dung mới
          bindForms(live);   // …gắn lại sự kiện cho các nút
          var added = 0, ready = 0;   // Đếm số đơn mới và số đơn vừa sẵn sàng giao
          Object.keys(after).forEach(function (ref) {   // Duyệt các đơn trong bảng mới
            if (!(ref in before)) { added++; }   // Đơn chưa có trong bảng cũ → đơn mới
            // Đơn vừa chuyển sang cột "Sẵn sàng giao"
            if (after[ref] === 'ready-for-delivery' && before[ref] !== 'ready-for-delivery') { ready++; }
          });
          var msg = [];   // Các câu báo
          // Có đơn mới → "Có N đơn mới"
          if (added) { msg.push(vi ? 'Có ' + added + ' đơn mới' : added + (added > 1 ? ' new orders' : ' new order')); }
          // Có đơn sẵn sàng → "N đơn sẵn sàng giao"
          if (ready) { msg.push(vi ? ready + ' đơn sẵn sàng giao' : ready + (ready > 1 ? ' orders ready to deliver' : ' order ready to deliver')); }
          if (msg.length) { toast(msg.join(' · '), false); }   // Có câu báo thì hiện toast
        }
        updatedAt = new Date();   // Ghi lại giờ cập nhật
      }).catch(function () {}).then(function () {   // Lỗi thì bỏ qua; cuối cùng:
        loading = false;   // …bỏ cờ đang tải
        nextAt = Date.now() + INTERVAL;   // …hẹn lần làm mới kế tiếp sau 30 giây
        paintLabel();   // …cập nhật dòng chữ giờ
      });
    }

    // Ghi nhận mỗi lần người dùng bấm chuột, gõ phím, chuyển ô
    ['pointerdown', 'keydown', 'focusin'].forEach(function (type) {
      document.addEventListener(type, function () { lastTouch = Date.now(); }, true);   // …lưu thời điểm thao tác cuối
    });
    document.addEventListener('visibilitychange', function () {   // Khi quay lại tab:
      if (!document.hidden) { refresh(true); }   // …làm mới ngay
    });
    var button = document.querySelector('[data-fnb-refresh]');   // Nút "Làm mới" thủ công
    if (button) {   // Có nút thì…
// LamMoiBep-2 → dòng 472
// Dòng này: bấm Làm mới thì gọi refresh ngay
      button.addEventListener('click', function (event) {   // …khi bấm:
        event.preventDefault();   // …chặn hành động mặc định
        refresh(true);   // …làm mới ngay
      });
    }
    setInterval(function () {   // Mỗi giây:
      if (Date.now() >= nextAt) { refresh(false); }   // …tới giờ thì làm mới (có thể hoãn nếu đang bận)
      paintLabel();   // …cập nhật số giây đếm ngược
    }, 1000);
    paintLabel();   // Ghi dòng chữ ngay lúc tải trang
  }

  bindForms(document);   // Lúc tải trang: gắn sự kiện cho mọi form đổi trạng thái
  bindSideNav();   // Gắn cuộn mượt cho menu trái
  bindAutoRefresh();   // Bật tự làm mới 30 giây
})();   // Kết thúc hàm tự chạy thứ nhất

/*
 * Bảng bếp · cột "Đã mang tới": nút "Xong, ẩn đi" cho từng đơn và "Ẩn tất cả".
 * Chỉ ẩn trên trình duyệt này (localStorage) — đơn vẫn ở trạng thái Delivered trong hệ thống.
 * Bảng được thay lại khi tự làm mới / đổi trạng thái, nên MutationObserver áp dụng lại mỗi lần.
 */
(function () {   // Hàm tự chạy thứ hai: nút "Xong, ẩn đi" ở cột Đã mang tới
  'use strict';   // Chế độ nghiêm ngặt
  // Nhớ theo "mã đơn | ngày phục vụ | villa | số suất" và chỉ trong 2 ngày. Trước đây nhớ theo mã đơn (MO-1…):
  // chạy lại resort.sql thì mã đơn đếm lại từ 1, đơn mới trùng mã bị ẩn ngay khi vừa sang "Đã mang tới".
  var KEY = 'fnbDoneKeys';   // Tên khoá lưu danh sách đơn đã ẩn (localStorage)
  var MAX = 400;   // Chỉ nhớ tối đa 400 đơn
  var TTL_MS = 2 * 24 * 60 * 60 * 1000;   // Mỗi đơn ẩn chỉ nhớ trong 2 ngày
  try { localStorage.removeItem('fnbDoneRefs'); } catch (e) { /* bỏ danh sách cũ theo mã đơn */ }   // Xoá danh sách kiểu cũ (theo mã đơn)

  // Đơn đã ẩn ở cột "Đã mang tới" rồi bị khách trả lại phải hiện lại ở cột "Khách trả lại" (khoá riêng, tiền tố R|)
  function keyOf(card) {   // Hàm tạo khoá nhớ của một phiếu
    // data-done-key do chef-dashboard.jsp in (mã đơn|ngày|villa|suất), không có thì dùng mã đơn
    var k = card.getAttribute('data-done-key') || card.getAttribute('data-ref');
    // Phiếu ở cột Khách trả lại thì thêm tiền tố R| để nhớ riêng
    return card.closest && card.closest('.fnb-col--returned') ? 'R|' + k : k;
  }
  function load() {   // Hàm đọc danh sách đã ẩn
    try {
      var v = JSON.parse(localStorage.getItem(KEY) || '[]');   // Đọc JSON từ localStorage
      var now = Date.now();   // Giờ hiện tại
      // Chỉ giữ mục hợp lệ và chưa quá 2 ngày
      return Array.isArray(v) ? v.filter(function (e) { return e && e.k && now - e.t < TTL_MS; }) : [];
    } catch (e) { return []; }   // Lỗi thì coi như rỗng
  }
  function save(list) {   // Hàm lưu danh sách đã ẩn
    try { localStorage.setItem(KEY, JSON.stringify(list.slice(-MAX))); } catch (e) { /* bộ nhớ bị chặn: chỉ ẩn trong lần xem này */ }   // Lưu 400 mục mới nhất; bị chặn thì bỏ qua
  }
  function remembered(key) {   // Hàm kiểm tra một khoá đã được ẩn chưa
    // Duyệt danh sách, thấy thì trả true
    for (var i = 0; i < memory.length; i++) { if (memory[i].k === key) { return true; } }
    return false;   // Không thấy
  }
  var memory = load();   // Danh sách đã ẩn đọc lúc tải trang
  save(memory);   // Lưu lại (đã lọc mục quá hạn)

  function apply() {   // Hàm áp dụng ẩn cho các cột Đã mang tới và Khách trả lại
    // Gọi applyCol cho từng cột
    document.querySelectorAll('.fnb-col--delivered, .fnb-col--returned').forEach(applyCol);
  }

  function applyCol(col) {   // Hàm áp dụng cho một cột
    if (!col) { return; }   // Không có cột thì bỏ qua
    var cards = col.querySelectorAll('.fnb-ticket[data-ref]');   // Các phiếu trong cột
    var hidden = 0;   // Đếm số phiếu bị ẩn
    cards.forEach(function (card) {   // Duyệt từng phiếu
      var isDone = remembered(keyOf(card));   // Phiếu này đã được bấm ẩn chưa
      // Đã ẩn và không đang chạy hiệu ứng rời → ẩn
      if (isDone && !card.classList.contains('is-leaving')) { card.hidden = true; }
      if (!isDone) { card.hidden = false; }   // Chưa ẩn → hiện
      if (card.hidden) { hidden++; }   // Đếm phiếu ẩn
    });
    var visible = cards.length - hidden;   // Số phiếu còn hiện
    var count = col.querySelector('.fnb-col__count');   // Ô số đếm của cột
    if (count) { count.textContent = String(visible); }   // Ghi số còn hiện
    var note = col.querySelector('[data-fnb-done-note]');   // Dòng "Đã ẩn N đơn · Hiện lại"
    if (note) {   // Có dòng này thì…
      note.hidden = hidden === 0;   // …chỉ hiện khi có phiếu bị ẩn
      var n = note.querySelector('[data-fnb-done-count]');   // …chỗ ghi số N
      if (n) { n.textContent = String(hidden); }   // …ghi số phiếu đã ẩn
    }
    var all = col.querySelector('[data-fnb-done-all]');   // Nút "Ẩn tất cả"
    if (all) { all.hidden = visible < 2; }   // Chỉ hiện khi còn từ 2 phiếu
    var empty = col.querySelector('.fnb-col__empty');   // Dòng "cột trống" có sẵn
    if (visible === 0 && !empty && cards.length) {   // Ẩn hết mà chưa có dòng trống thì…
      var p = document.createElement('p');   // …tạo dòng <p>
      p.className = 'fnb-col__empty fnb-col__empty--done';   // …class tạo kiểu
      // …chữ "Đã dọn hết đơn đã giao"
      p.textContent = document.documentElement.lang === 'vi' ? 'Đã dọn hết đơn đã giao' : 'All delivered orders cleared';
      var bar = col.querySelector('[data-fnb-donebar]');   // …vị trí chèn: sau thanh nút
      (bar || col.lastChild).after(p);   // …chèn vào
    } else if (visible > 0) {   // Còn phiếu hiện thì…
      // …xoá dòng trống do JS tạo
      col.querySelectorAll('.fnb-col__empty--done').forEach(function (el) { el.remove(); });
    }
  }

// AnTatCa-3 XongAnDi-3 → hết
// Hàm hideCard: ẩn một phiếu khỏi bảng (có hiệu ứng), nhớ đã ẩn
  function hideCard(card) {   // Hàm ẩn một phiếu (có hiệu ứng)
    var key = keyOf(card);   // Khoá nhớ của phiếu
    // Chưa nhớ thì thêm vào danh sách và lưu
    if (!remembered(key)) { memory.push({ k: key, t: Date.now() }); save(memory); }
    // Người dùng bật giảm chuyển động?
    var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reduce) { card.hidden = true; apply(); return; }   // Có thì ẩn ngay không hiệu ứng
    // Mờ dần + trượt sang phải, rồi thu chiều cao về 0 (CSS transition), sau đó ẩn hẳn
    card.style.maxHeight = card.offsetHeight + 'px';   // Cố định chiều cao hiện tại để CSS thu về 0 được
    card.classList.add('is-leaving');   // Class is-leaving: mờ dần, trượt sang phải
    requestAnimationFrame(function () {   // Khung hình kế tiếp…
      requestAnimationFrame(function () { card.classList.add('is-gone'); });   // …thêm is-gone để thu chiều cao về 0
    });
    setTimeout(function () {   // Sau 0,48 giây:
      card.classList.remove('is-leaving', 'is-gone');   // …bỏ các class hiệu ứng
      card.style.maxHeight = '';   // …bỏ chiều cao cố định
      card.hidden = true;   // …ẩn hẳn
      apply();   // …cập nhật số đếm
    }, 480);
  }

  document.addEventListener('click', function (event) {   // Bắt mọi cú bấm trên trang
    var t = event.target.closest ? event.target : null;   // Phần tử được bấm
    if (!t) { return; }   // Không hợp lệ thì bỏ qua
// XongAnDi-2 → dòng 627
// Dòng này: kiểm tra có phải bấm nút Xong, ẩn đi không
    var done = t.closest('[data-fnb-done]');   // Bấm nút "Xong, ẩn đi" (data-fnb-done)?
    if (done) {   // Có thì…
      event.preventDefault();   // …chặn hành động mặc định
      var card = done.closest('.fnb-ticket[data-ref]');   // …tìm phiếu chứa nút
      if (card) { hideCard(card); }   // …ẩn phiếu đó
      return;
    }
// AnTatCa-2 → dòng 627
// Dòng này: kiểm tra có phải bấm Ẩn tất cả không
    if (t.closest('[data-fnb-done-all]')) {   // Bấm "Ẩn tất cả"?
      event.preventDefault();   // …chặn mặc định
      var colAll = t.closest('.fnb-col');   // …cột chứa nút
      // …ẩn mọi phiếu còn hiện trong cột
      (colAll || document).querySelectorAll('.fnb-ticket[data-ref]:not([hidden])').forEach(hideCard);
      return;
    }
// HienLai-2 → hết
// Dòng này: bấm Hiện lại thì hiện lại các phiếu đã ẩn trong cột
    if (t.closest('[data-fnb-done-restore]')) {   // Bấm "Hiện lại"?
      event.preventDefault();   // …chặn mặc định
      var keys = [];   // …danh sách khoá cần bỏ
      var colRestore = t.closest('.fnb-col');   // …cột chứa nút
      // …lấy khoá của mọi phiếu trong cột
      (colRestore || document).querySelectorAll('.fnb-ticket[data-ref]').forEach(function (c) { keys.push(keyOf(c)); });
      memory = memory.filter(function (e) { return keys.indexOf(e.k) < 0; });   // …bỏ các khoá đó khỏi danh sách đã ẩn
      save(memory);   // …lưu
      apply();   // …áp dụng lại (phiếu hiện ra)
    }
  });

  var pending = false;   // Cờ đã hẹn áp dụng chưa
  function schedule() {   // Hàm hẹn áp dụng ở khung hình kế tiếp
    if (pending) { return; }   // Đã hẹn thì thôi
    pending = true;   // Đánh dấu đã hẹn
    requestAnimationFrame(function () { pending = false; apply(); });   // Khung hình kế tiếp: bỏ cờ, áp dụng
  }
  function start() {   // Hàm khởi động
    apply();   // Áp dụng lần đầu
    if (window.MutationObserver) {   // Có MutationObserver thì…
      new MutationObserver(function (records) {   // …theo dõi thay đổi DOM
        for (var i = 0; i < records.length; i++) {   // …duyệt các thay đổi
          // …có phần tử mới (bảng vừa được tự làm mới) → hẹn áp dụng lại
          if (records[i].addedNodes.length) { schedule(); return; }
        }
      }).observe(document.body, { childList: true, subtree: true });   // …theo dõi toàn trang
    }
  }
  // Trang chưa tải xong thì đợi, xong rồi thì chạy ngay
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', start); } else { start(); }
})();   // Kết thúc hàm tự chạy thứ hai
