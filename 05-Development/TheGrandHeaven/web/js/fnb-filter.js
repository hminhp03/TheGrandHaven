/*
 * fnb-filter.js — thanh tìm & lọc phiếu cho màn Hàng đợi chế biến (Module 4 · UC17/UC18).
 * Lý do: một ngày có thể có hàng trăm villa gọi món; nhân viên cần tìm đúng phiếu của đúng villa để mang món đi.
 * Chạy hoàn toàn trên trình duyệt: ẩn/hiện phiếu (.fnb-ticket) theo ô tìm kiếm + chip bữa + chip dị ứng.
 * Không gửi gì lên server, không đổi trạng thái đơn. Dữ liệu tìm lấy từ thuộc tính data-* của từng phiếu
 * (data-villa, data-svc, data-allergy, data-search) do chef-dashboard.jsp in ra.
 * Thanh lọc nằm ngoài [data-fnb-live] nên chữ đang gõ không mất khi bảng tự làm mới; sau mỗi lần làm mới /
 * đổi trạng thái (DOM của bảng bị thay) bộ lọc được áp dụng lại.
 */
(function () {   // Hàm tự chạy ngay khi tải file (IIFE)
  'use strict';   // Chế độ nghiêm ngặt của JavaScript
  // Thanh tìm & lọc trên màn bếp (thẻ data-fnb-filter trong chef-dashboard.jsp)
  var bar = document.querySelector('[data-fnb-filter]');
  if (!bar) { return; }   // Trang không có thanh lọc (không phải màn bếp) thì dừng

  var input = bar.querySelector('[data-fnb-q]');   // Ô gõ tìm kiếm (data-fnb-q)
  var clearBtn = bar.querySelector('[data-fnb-clear]');   // Nút xoá bộ lọc (data-fnb-clear)
  var countEl = bar.querySelector('[data-fnb-count]');   // Chỗ hiện số đơn đang hiển thị (data-fnb-count)
  var chips = bar.querySelectorAll('[data-fnb-svc]');   // Các chip chọn bữa Sáng / Trưa / Tối (data-fnb-svc)
  // Chip "Có dị ứng" (data-fnb-allergy), có thể không có nếu vai trò không được xem sức khoẻ
  var allergyChip = bar.querySelector('[data-fnb-allergy]');
  // Câu báo khi không có đơn nào khớp, lấy từ thuộc tính data-nomatch (đã dịch EN/VI ở JSP)
  var noMatchText = bar.getAttribute('data-nomatch') || 'No matching orders';
  var vi = document.documentElement.lang === 'vi';   // Trang đang ở tiếng Việt hay không (thẻ <html lang>)
  var KEY = 'fnbChefFilter';   // Tên khoá lưu bộ lọc trong sessionStorage
  var state = { q: '', svc: '', allergy: false };   // Trạng thái bộ lọc: chữ tìm, bữa đang chọn, có lọc dị ứng không

  try {   // Thử đọc bộ lọc đã lưu (để tải lại trang vẫn giữ bộ lọc)
    // Đọc chuỗi JSON đã lưu trong sessionStorage của tab này
    var saved = JSON.parse(sessionStorage.getItem(KEY) || 'null');
    if (saved && typeof saved === 'object') {   // Có dữ liệu hợp lệ thì…
      state.q = String(saved.q || '');   // …khôi phục chữ tìm
      state.svc = String(saved.svc || '');   // …khôi phục bữa đang chọn
      state.allergy = !!saved.allergy && !!allergyChip;   // …khôi phục lọc dị ứng (chỉ khi có chip dị ứng)
    }
  } catch (e) { /* sessionStorage bị chặn: chỉ không nhớ bộ lọc */ }

  function persist() {   // Hàm lưu bộ lọc hiện tại vào sessionStorage
    try { sessionStorage.setItem(KEY, JSON.stringify(state)); } catch (e) { /* bỏ qua */ }   // Ghi state thành chuỗi JSON; trình duyệt chặn thì bỏ qua
  }

  // Bỏ dấu tiếng Việt, chữ thường: "Phở" khớp "pho", "Đà Lạt" khớp "da lat"
  function fold(s) {   // Hàm chuẩn hoá chữ để so khớp
    // Chữ thường, đ→d, bỏ dấu tiếng Việt
    return String(s || '').toLowerCase().replace(/đ/g, 'd').normalize('NFD').replace(/[̀-ͯ]/g, '');
  }
  function squash(s) { return s.replace(/[\s\-_.]/g, ''); }   // Bỏ khoảng trắng, gạch, chấm: "V-12" khớp "v12"

  function hayOf(card) {   // Hàm chuẩn bị chuỗi tìm của một phiếu (có nhớ đệm)
    // Chuỗi tìm của phiếu, JSP in sẵn vào data-search (số villa, tên món…)
    var raw = card.getAttribute('data-search') || '';
    // Chỉ chuẩn hoá lại khi chuỗi đổi: lưu bản bỏ dấu (__hay) và bản bỏ khoảng trắng (__hay2)
    if (card.__hayRaw !== raw) { card.__hayRaw = raw; card.__hay = fold(raw); card.__hay2 = squash(card.__hay); }
    return card;   // Trả lại chính phiếu
  }

  function matches(card, tokens) {   // Hàm kiểm tra một phiếu có khớp bộ lọc không
    // Đang lọc theo bữa mà phiếu khác bữa → không khớp
    if (state.svc && card.getAttribute('data-svc') !== state.svc) { return false; }
    // Đang lọc dị ứng mà phiếu không có dị ứng → không khớp
    if (state.allergy && card.getAttribute('data-allergy') !== '1') { return false; }
    if (!tokens.length) { return true; }   // Không gõ chữ gì → khớp
    hayOf(card);   // Chuẩn bị chuỗi tìm của phiếu (dòng 49)
    // Chỉ lấy chữ số trong số villa của phiếu
    var villaDigits = (card.getAttribute('data-villa') || '').replace(/\D/g, '');
    var refDigits = (card.getAttribute('data-ref') || '').replace(/\D/g, '');   // Chỉ lấy chữ số trong mã đơn
    for (var i = 0; i < tokens.length; i++) {   // Duyệt từng từ khách gõ
      var t = tokens[i];   // Từ đang xét
      if (/^\d+$/.test(t)) {   // Từ toàn chữ số → so với số villa / mã đơn
        // Số thuần: khớp đầu số villa ("12" → villa 12, 120 nhưng không phải 112) hoặc đúng số mã đơn
        // Không khớp số villa (đầu số) cũng không đúng mã đơn → loại
        if (!(villaDigits.indexOf(t) === 0 || refDigits === t)) { return false; }
      // Từ có chữ: không có trong chuỗi tìm (cả bản bỏ khoảng trắng) →
      } else if (card.__hay.indexOf(t) < 0 && card.__hay2.indexOf(squash(t)) < 0) {
        return false;   // …loại phiếu
      }
    }
    return true;   // Mọi từ đều khớp → giữ phiếu
  }

  // Có đang lọc gì không (có chữ, có bữa, hoặc có lọc dị ứng)
  function isActive() { return !!(fold(state.q).trim() || state.svc || state.allergy); }

// TimBep-3 ChipBepTatCa-4 ChipSang-4 ChipTrua-4 ChipToi-4 ChipGoiThem-4 ChipDiUng-4 XoaBoLoc-4 → hết
// Hàm apply: ẩn / hiện phiếu theo bộ lọc và cập nhật số đếm
  function apply() {   // Hàm áp dụng bộ lọc: ẩn/hiện phiếu và cập nhật số đếm
    var board = document.querySelector('.fnb-board');   // Bảng các cột trạng thái trên màn bếp
    bar.hidden = !board;   // Không có bảng thì ẩn thanh lọc
    if (!board) { return; }   // Không có bảng thì dừng
    var tokens = fold(state.q).split(/\s+/).filter(Boolean);   // Tách chữ tìm thành các từ (đã bỏ dấu)
    var active = isActive();   // Có đang lọc không
    var shown = 0, total = 0;   // Đếm số phiếu đang hiện / tổng số phiếu

    board.querySelectorAll('.fnb-col').forEach(function (col) {   // Duyệt từng cột trạng thái (Đã đặt, Đang nấu…)
      var cards = col.querySelectorAll('.fnb-ticket[data-ref]');   // Các phiếu đơn trong cột
      var visible = 0;   // Số phiếu còn hiện trong cột
      cards.forEach(function (card) {   // Duyệt từng phiếu
        var ok = matches(card, tokens);   // Phiếu có khớp không
        // Chỉ đổi class khi cần: không khớp thì thêm fnb-filtered-out (CSS ẩn đi)
        if (card.classList.contains('fnb-filtered-out') === ok) { card.classList.toggle('fnb-filtered-out', !ok); }
        if (ok) { visible++; }   // Khớp thì đếm thêm
      });
      shown += visible; total += cards.length;   // Cộng dồn vào tổng

      var count = col.querySelector('.fnb-col__count');   // Ô số đếm trên đầu cột
      // Đang lọc: "hiện/tổng", không lọc: chỉ tổng
      var text = active ? visible + '/' + cards.length : String(cards.length);
      // Chỉ ghi khi chữ khác (tránh vẽ lại thừa)
      if (count && count.textContent !== text) { count.textContent = text; }

      var none = col.querySelector('.fnb-col__nomatch');   // Dòng "không có đơn khớp" của cột (nếu đã tạo)
      // Cần hiện dòng này khi đang lọc, cột có phiếu mà không phiếu nào khớp
      var need = active && cards.length > 0 && visible === 0;
      if (need && !none) {   // Cần mà chưa có thì tạo mới
        none = document.createElement('p');   // Tạo thẻ <p>
        // Class fnb-js: đánh dấu do JS tạo, để MutationObserver (dòng 206) bỏ qua
        none.className = 'fnb-col__nomatch fnb-js';
        none.textContent = noMatchText;   // Nội dung: câu báo không khớp
        var anchor = col.querySelector('.fnb-col__hint');   // Chỗ chèn: sau dòng gợi ý của cột
        // Có chỗ gợi ý thì chèn sau, không thì chèn cuối cột
        if (anchor) { anchor.after(none); } else { col.appendChild(none); }
      }
      if (none && none.hidden !== !need) { none.hidden = !need; }   // Ẩn/hiện dòng báo cho đúng trạng thái
    });

    var label;   // Chữ tổng kết trên thanh lọc
    if (!active) { label = vi ? total + ' đơn' : total + (total === 1 ? ' order' : ' orders'); }   // Không lọc: "N đơn"
    else if (shown === 0) { label = noMatchText; }   // Lọc mà không có gì: câu báo không khớp
    // Lọc có kết quả: "Hiển thị x/y đơn"
    else { label = vi ? 'Hiển thị ' + shown + '/' + total + ' đơn' : 'Showing ' + shown + ' of ' + total; }
    if (countEl.textContent !== label) { countEl.textContent = label; }   // Ghi chữ tổng kết (chỉ khi đổi)
    countEl.classList.toggle('is-empty', active && shown === 0);   // Thêm class is-empty khi không có kết quả (đổi màu)
    clearBtn.hidden = !active;   // Chỉ hiện nút xoá bộ lọc khi đang lọc
  }

  function syncControls() {   // Hàm đồng bộ giao diện các nút theo state
    if (input.value !== state.q) { input.value = state.q; }   // Ô tìm hiện đúng chữ trong state
    chips.forEach(function (c) {   // Duyệt các chip bữa
      var on = c.getAttribute('data-fnb-svc') === state.svc;   // Chip này có phải bữa đang chọn không
      c.classList.toggle('is-on', on);   // Bật/tắt kiểu "đang chọn"
      c.setAttribute('aria-pressed', on ? 'true' : 'false');   // Báo trạng thái bấm cho trình đọc màn hình
    });
    if (allergyChip) {   // Có chip dị ứng thì…
      allergyChip.classList.toggle('is-on', state.allergy);   // …bật/tắt kiểu đang chọn
      // …báo trạng thái cho trình đọc màn hình
      allergyChip.setAttribute('aria-pressed', state.allergy ? 'true' : 'false');
    }
  }

// ChipBepTatCa-3 ChipSang-3 ChipTrua-3 ChipToi-3 ChipGoiThem-3 ChipDiUng-3 XoaBoLoc-3 → dòng 86
// Hàm update: lưu bộ lọc, đồng bộ nút, rồi gọi apply
  function update() { persist(); syncControls(); apply(); }   // Hàm gọi sau mỗi thay đổi: lưu, đồng bộ nút, áp dụng lọc

  // Mỗi lần gõ: cập nhật state, lưu, lọc ngay
// TimBep-2 → dòng 86
// Dòng này: gõ vào ô tìm thì lọc lại ngay
  input.addEventListener('input', function () { state.q = input.value; persist(); apply(); });
  input.addEventListener('keydown', function (e) {   // Bắt phím trong ô tìm
    // Bấm Esc khi có chữ → xoá chữ tìm
    if (e.key === 'Escape' && input.value) { state.q = ''; update(); e.stopPropagation(); }
  });
  chips.forEach(function (c) {   // Gắn sự kiện cho từng chip bữa
    // Bấm chip → chọn bữa đó (chip "Tất cả" có giá trị rỗng)
// ChipBepTatCa-2 ChipSang-2 ChipTrua-2 ChipToi-2 ChipGoiThem-2 → dòng 152
// Dòng này: bấm chip bữa thì lọc theo bữa đó
    c.addEventListener('click', function () { state.svc = c.getAttribute('data-fnb-svc') || ''; update(); });
  });
  if (allergyChip) {   // Có chip dị ứng thì…
    // …bấm để bật/tắt lọc dị ứng
// ChipDiUng-2 → dòng 152
// Dòng này: bấm chip dị ứng thì bật / tắt lọc đơn có dị ứng
    allergyChip.addEventListener('click', function () { state.allergy = !state.allergy; update(); });
  }
// XoaBoLoc-2 → dòng 152
// Dòng này: bấm Xóa bộ lọc thì xoá hết điều kiện lọc
  clearBtn.addEventListener('click', function () {   // Nút xoá bộ lọc
    // Xoá hết điều kiện, áp dụng lại, đưa con trỏ về ô tìm
    state.q = ''; state.svc = ''; state.allergy = false; update(); input.focus();
  });
  // Bấm "/" để nhảy vào ô tìm kiếm (khi không đang gõ ở ô khác)
  document.addEventListener('keydown', function (e) {   // Phím tắt cho cả trang
    var t = e.target;   // Phần tử đang được gõ
    if (e.key === '/' && !e.ctrlKey && !e.metaKey && !e.altKey   // Phím "/" không kèm Ctrl/Cmd/Alt…
        // …và không đang gõ trong ô nhập khác
        && !(t && (/^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName) || t.isContentEditable))) {
      e.preventDefault(); input.focus(); input.select();   // Chặn gõ ký tự "/", nhảy vào ô tìm và chọn sẵn chữ cũ
    }
  });

  // Áp dụng lại khi bảng bị thay (tự làm mới 30 giây, hoặc đổi trạng thái một phiếu)
  var pending = false;   // Cờ: đã hẹn áp dụng lọc chưa (tránh chạy nhiều lần liền)
  function schedule() {   // Hàm hẹn áp dụng lọc ở khung hình kế tiếp
    if (pending) { return; }   // Đã hẹn rồi thì thôi
    pending = true;   // Đánh dấu đã hẹn
    requestAnimationFrame(function () { pending = false; apply(); });   // Khung hình kế tiếp: bỏ cờ và áp dụng lọc
  }
  // Vùng bảng tự làm mới (data-fnb-live trong chef-dashboard.jsp, fnb-chef.js thay nội dung)
  var live = document.querySelector('[data-fnb-live]');
  if (live && window.MutationObserver) {   // Trình duyệt hỗ trợ MutationObserver thì theo dõi vùng này
    new MutationObserver(function (records) {   // Tạo bộ theo dõi thay đổi DOM
      for (var i = 0; i < records.length; i++) {   // Duyệt các thay đổi
        var added = records[i].addedNodes;   // Các phần tử vừa được thêm
        for (var j = 0; j < added.length; j++) {   // Duyệt từng phần tử thêm vào
          var n = added[j];   // Phần tử đang xét
          // Là thẻ HTML thật và không do chính file này tạo (fnb-js) → hẹn áp dụng lại bộ lọc
          if (n.nodeType === 1 && !(n.classList && n.classList.contains('fnb-js'))) { schedule(); return; }
        }
      }
    }).observe(live, { childList: true, subtree: true });   // Theo dõi cả con cháu của vùng bảng
  }

  syncControls();   // Lúc tải trang: hiện đúng trạng thái nút
  apply();   // Lúc tải trang: áp dụng bộ lọc đã lưu
})();   // Kết thúc hàm tự chạy
