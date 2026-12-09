/*
 * fnb-alacarte-date.js — Màn gọi thêm (UC19): đổi ngày thì chỉ cho chọn các bữa chưa tới giờ phục vụ của ngày đó.
 * Module 4 · Nguyễn Đức Cảnh. Danh sách bữa còn mở do OrderAlacarteServlet tính (data-meals trên từng ngày);
 * server vẫn chặn lại (M4-002 nếu giờ phục vụ đã qua).
 */
(function () {   // Hàm tự chạy ngay khi tải file (IIFE)
  'use strict';   // Chế độ nghiêm ngặt của JavaScript
  // Ô chọn ngày trên trang gọi thêm món (alacarte-selection.jsp, thuộc tính data-fnb-acdate)
  var dateSel = document.querySelector('[data-fnb-acdate]');
  // Ô chọn "phục vụ cùng bữa" (id fnbServe); giá trị gửi lên OrderAlacarteServlet.doPost dòng 131
  var serveSel = document.getElementById('fnbServe');
  if (!dateSel || !serveSel) { return; }   // Trang không có 2 ô này (ví dụ chưa nhận phòng) thì dừng

// ChonNgayGiao-3 → hết
// Hàm sync: cập nhật danh sách bữa còn chọn được theo ngày đang chọn
  function sync() {   // Hàm cập nhật danh sách bữa còn chọn được theo ngày đang chọn
    var picked = dateSel.options[dateSel.selectedIndex];   // Lấy <option> ngày đang được chọn
    // data-meals = các bữa còn mở của ngày đó, ví dụ "LUNCH,DINNER" (do OrderAlacarteServlet.java dòng 241 tính,
    //   attribute acMeals)
    var open = picked ? (picked.getAttribute('data-meals') || '').split(',') : [];
    var firstOpen = null;   // Bữa còn mở đầu tiên, dùng để tự chọn nếu bữa hiện tại bị khoá
    Array.prototype.forEach.call(serveSel.options, function (opt) {   // Duyệt từng bữa trong ô fnbServe
      var ok = open.indexOf(opt.value) >= 0;   // Bữa này có nằm trong danh sách còn mở không
      opt.disabled = !ok;   // Không còn mở → không cho chọn
      opt.hidden = !ok;   // Không còn mở → ẩn luôn khỏi danh sách
      if (ok && !firstOpen) { firstOpen = opt; }   // Ghi nhớ bữa còn mở đầu tiên
    });
    var current = serveSel.options[serveSel.selectedIndex];   // Bữa đang được chọn hiện tại
    // Bữa đang chọn bị khoá (hoặc chưa chọn) → tự chuyển sang bữa còn mở đầu tiên
    if ((!current || current.disabled) && firstOpen) { firstOpen.selected = true; }
  }

// ChonNgayGiao-2 → dòng 16
// Dòng này: mỗi lần đổi ngày thì gọi sync
  dateSel.addEventListener('change', sync);   // Mỗi lần khách đổi ngày thì gọi sync (dòng 16)
  sync();   // Chạy một lần lúc tải trang
})();   // Kết thúc hàm tự chạy
