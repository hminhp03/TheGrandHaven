/*
 * fnb-lock.js — Làm mờ nút "Chỉnh sửa món" đúng phút thứ 5 sau khi đặt (Module 4 · UC16 · Nguyễn Đức Cảnh).
 *
 * [data-fnb-lock] = epoch ms lúc khoá, [data-server-now] = giờ server lúc render (bù lệch giờ máy khách).
 * Tới giờ: thêm .is-locked (CSS đổi dòng chữ sang "đã khoá"), bỏ link của nút; nếu nằm trong một bữa đang mở
 * ở màn chọn món thì khoá luôn ô chọn món của bữa đó. Server vẫn chặn thật (M4-017).
 */
(function () {   // Hàm tự chạy ngay khi file được tải (IIFE), biến bên trong không lọt ra ngoài trang
  'use strict';   // Chế độ nghiêm ngặt của JavaScript: báo lỗi sớm khi viết sai

  // Hàm khoá một thanh "Đặt lúc … · Sau … sẽ không thể chỉnh sửa" (box = thẻ div có data-fnb-lock, in ở
  //   _edit-lock.jspf dòng 9)
  function lockNow(box) {
    // Thêm class is-locked → CSS (fnb-lock.css) đổi dòng chữ sang "đã khoá" và làm mờ nút
    box.classList.add('is-locked');
    box.removeAttribute('data-fnb-lock');   // Xoá data-fnb-lock để lần tick() sau không xử lý lại thanh này
    // Tìm nút "Chỉnh sửa món" trong thanh (thẻ <a data-fnb-lock-btn> ở _edit-lock.jspf dòng 27)
    box.querySelectorAll('[data-fnb-lock-btn]').forEach(function (btn) {
      btn.removeAttribute('href');   // Bỏ href → bấm vào không còn chuyển tới /fnb/meals?edit=1
      btn.setAttribute('aria-disabled', 'true');   // Báo cho trình đọc màn hình biết nút đã bị vô hiệu
      btn.setAttribute('tabindex', '-1');   // Không cho phím Tab nhảy vào nút nữa
    });
    // Tìm khung bữa ăn chứa thanh này (chỉ có khi đang ở màn chọn món meal-selection.jsp)
    var section = box.closest('.fnb-meal');
    if (section) {   // Có khung bữa → khoá luôn phần chọn món của bữa đó
      section.classList.add('is-closed', 'is-expired');   // Đánh dấu bữa đã đóng (CSS làm mờ khung)
      // Duyệt mọi ô nhập trong bữa (ô số suất, nút +/−, ghi chú)
      section.querySelectorAll('input, button, textarea, select').forEach(function (el) {
        // Ô ẩn meals (meal-selection.jsp dòng 147) thì xoá hẳn để form không gửi bữa này lên server nữa
        if (el.name === 'meals' && el.type === 'hidden') { el.remove(); return; }
        el.disabled = true;   // Các ô còn lại: vô hiệu hoá, không sửa được
      });
      var form = section.closest('form');   // Tìm form chứa bữa (form POST /fnb/meals, meal-selection.jsp dòng 86)
      // Nếu form không còn bữa nào để gửi (không còn ô meals) thì…
      if (form && !form.querySelector('input[name="meals"]')) {
        // …khoá luôn nút "Xác nhận món trong ngày" (meal-selection.jsp dòng 362)
        form.querySelectorAll('button[type="submit"]').forEach(function (b) { b.disabled = true; });
      }
    }
  }

  function tick() {   // Hàm kiểm tra mốc khoá, được gọi mỗi giây (dòng 79)
    var nowLocal = Date.now();   // Giờ hiện tại của máy khách (mili giây)
    // Duyệt mọi thanh khoá còn đang đếm giờ (data-fnb-lock do _edit-lock.jspf dòng 9 in ra)
    document.querySelectorAll('[data-fnb-lock]').forEach(function (box) {
      if (box.dataset.offset === undefined) {   // Lần đầu gặp thanh này thì tính độ lệch giờ giữa server và máy khách
        // Giờ server lúc tạo trang (data-server-now ← PreselectMealServlet.java dòng 333 fnbServerNow)
        var serverNow = Number(box.dataset.serverNow);
        // offset = giờ server − giờ máy khách; lưu vào data-offset để dùng lại
        box.dataset.offset = isFinite(serverNow) && serverNow > 0 ? String(serverNow - nowLocal) : '0';
      }
      // Mốc khoá (ms) = giờ đặt + 5 phút, server tính sẵn (meal.lockEpochMillis)
      var deadline = Number(box.getAttribute('data-fnb-lock'));
      // Giờ máy khách đã bù lệch ≥ mốc khoá → hết 5 phút được sửa
      if (deadline && nowLocal + Number(box.dataset.offset) >= deadline) {
        lockNow(box);   // Gọi lockNow (dòng 13) để khoá thanh này
      }
    });
    // Nút "Sửa món trong ngày": mờ khi bữa cuối cùng còn sửa được cũng đã qua phút thứ 5
    // Duyệt nút "Sửa món trong ngày" có mốc khoá (meal-order-confirmation.jsp dòng 213, data-fnb-lock-day)
    document.querySelectorAll('[data-fnb-lock-day]').forEach(function (day) {
      if (day.dataset.offset === undefined) {   // Lần đầu: tính độ lệch giờ như dòng 46–50
        var serverNow = Number(day.dataset.serverNow);   // Giờ server lúc tạo trang
        // Lưu độ lệch giờ vào data-offset
        day.dataset.offset = isFinite(serverNow) && serverNow > 0 ? String(serverNow - nowLocal) : '0';
      }
      // Mốc khoá của cả ngày (bữa cuối cùng còn sửa được + 5 phút)
      var deadline = Number(day.getAttribute('data-fnb-lock-day'));
      if (deadline && nowLocal + Number(day.dataset.offset) >= deadline) {   // Đã qua mốc khoá thì…
        day.classList.add('is-disabled');   // …thêm class is-disabled để nút xám đi
        day.removeAttribute('href');   // Bỏ href → bấm không còn đi tới /fnb/meals?edit=1
        day.removeAttribute('data-fnb-lock-day');   // Xoá mốc khoá để không xử lý lại
        day.setAttribute('aria-disabled', 'true');   // Báo cho trình đọc màn hình biết nút đã bị vô hiệu
      }
    });
  }

  tick();   // Chạy kiểm tra ngay khi tải trang (trang mở lại sau khi đã quá 5 phút thì khoá liền)
  setInterval(tick, 1000);   // Sau đó kiểm tra lại mỗi 1000 ms (1 giây)
  // Khi khách quay lại tab (trình duyệt có thể tạm dừng setInterval lúc ẩn tab) thì kiểm tra ngay
  document.addEventListener('visibilitychange', function () { if (!document.hidden) { tick(); } });
})();   // Kết thúc hàm tự chạy
