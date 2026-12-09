/* [HIỆU ỨNG] === MỤC LỤC HIỆU ỨNG MODULE 4 — tìm bằng từ khóa "[HIỆU ỨNG" hoặc từ khóa tiếng Việt bên dưới ===
 * TRANG ĐẶT MÓN CỦA KHÁCH (/fnb/meals, /fnb/alacarte...; màn hình rộng ≥ 1648px mới thấy dây ảnh):
 * #1 DÂY THỪNG + KẸP GỖ + ẢNH POLAROID ĐUNG ĐƯA hai bên lề   · từ khóa: dây thừng, kẹp gỗ, ảnh đung đưa, fnb-rope,
 *   fnb-hang, fnb-swing, fnb-sway
 * #2 DÂY DÀI RA KHI CUỘN, ảnh hiện tới đâu đung đưa tới đó      · từ khóa: cuộn trang, dây dài ra, revealGallery,
 *   --fnb-rope
 *   #3 LÁ NHIỆT ĐỚI ĐUNG ĐƯA hai bên lề (1500–1647px)             · từ khóa: lá cây, botanical, fnb-sway
 *   #4 ĐỐM NẮNG / SAO LẤP LÁNH làm nền                           · từ khóa: bokeh, sao lấp lánh, fnb-amb, fnb-ambient
 *   #5 ĐỔI NGÀY: nội dung TRƯỢT + MỜ DẦN, không tải lại trang     · từ khóa: đổi ngày, trượt, fnb-swap, navigateMeals
 *   #6 ĐỔI TUẦN: hàng 7 ô ngày TRƯỢT trái/phải                    · từ khóa: đổi tuần, fnb-days__list, switchWeek
 *   #7 Ô NGÀY nhấc lên khi rê chuột, đổi màu ngay khi bấm         · từ khóa: ô ngày, fnb-day:hover, is-selected
 * #8 HỘP THOẠI "Rời đi mà chưa xác nhận?" hiện dần              · từ khóa: hộp thoại rời trang, confirmLeave,
 *   fnb-dialog
 *   #9 THÔNG BÁO NHỎ góc phải dưới trượt vào rồi tự tắt            · từ khóa: toast, thông báo nhỏ, guestToast
 *  #10 NÚT "THÊM" biến thành bộ +/− khi bấm                       · từ khóa: nút Thêm, stepper, is-zero
 * #11 ĐỔI NGÔN NGỮ EN/VI: chữ mờ dần rồi hiện lại, không tải lại · từ khóa: đổi ngôn ngữ, switchLanguage,
 *   is-translating
 *  #12 CHUYỂN TRANG MƯỢT giữa các trang (trang cũ mờ, trang M4 hiện) · từ khóa: view-transition, fnb-vt-in, fnb-vt-out
 * #13 THEO DÕI ĐƠN: chấm nhấp nháy, bước đổi màu, ô nháy viền     · từ khóa: theo dõi đơn, fnb-track, fnbLive,
 *   refreshStatus
 * MÀN BẾP: #14 THẺ ĐƠN NHÁY VIỀN khi vừa chuyển cột (fnb-arrive) · #15 HỘP THOẠI HỎI LẠI Hủy/Xác nhận
 *   (fnb-confirm-in, askConfirm)
 * TRANG GIỚI THIỆU ẨM THỰC CÔNG KHAI (/dining, file views/pages/dining.jsp):
 *  #16 QUYỂN THỰC ĐƠN LẬT TRANG (Trang 1/4, nút ‹ ›)             · từ khóa: lật trang, thực đơn, mb-flip, menu-book
 *  #17 ĐỒNG HỒ ĐẾM NGƯỢC tới bữa ăn (giờ : phút : giây)            · từ khóa: đồng hồ đếm ngược, meal-clock, mc-digits
 *  #18 DÂY THỪNG + ẢNH POLAROID trang /dining (ẢNH ĐỨNG YÊN, dây hiện sẵn, KHÔNG đung đưa) · từ khóa: gd-rope, gd-hang
 *  #19 ĐỐM NẮNG / SAO LẤP LÁNH nền trang /dining                  · từ khóa: gd-ambient, gd-sky
 *  #20 ĐỔI NGÔN NGỮ MỜ DẦN trang /dining                           · từ khóa: gh-vt-lang, gh-lang-in
 */
/*
 * fnb.js — Tương tác phía khách cho Module 4 (Figma 24, 25, 26). Nguyễn Đức Cảnh.
 *
 *  - Nút +/−, tổng số suất mỗi bữa, giỏ món gọi thêm, lọc nhóm món, tìm kiếm.
 *  - Đổi ngày TẠI CHỖ: bấm một ngày → tải trang ngày đó ở nền (fetch), thay phần nội dung bên dưới
 *    với hiệu ứng trượt/mờ, giữ nguyên vị trí cuộn; nút Back/Forward của trình duyệt vẫn đúng.
 *  - Nút trượt EN/VIE: trượt trái = English, phải = Tiếng Việt; cả trang đổi ngôn ngữ không nhảy trang.
 *
 * Server vẫn kiểm tra lại mọi thứ: số suất, giá, món an toàn (ADR-M4-004, M4-010).
 * Không JS: link ngày và link ngôn ngữ (?lang=) vẫn chạy bằng tải lại trang bình thường.
 */
(function () {   // Hàm tự chạy ngay khi tải file (IIFE), biến bên trong không lọt ra ngoài
  'use strict';   // Chế độ nghiêm ngặt của JavaScript

  // Người dùng bật giảm chuyển động thì tắt hiệu ứng
  var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var busy = false;   // Cờ đang chuyển ngày/tuần (chặn bấm liên tục)

  // i18n.js của Module 1 (đi kèm footer dùng chung với Spa) tự gắn vào mọi [data-lang-switch]: chặn cú bấm,
  // dịch trang bằng từ điển riêng và đọc cookie "lang" — khác ngôn ngữ M4 đang hiển thị. Vì vậy:
  //  1) đánh dấu nút EN/VIE của M4 là "đã gắn" để i18n.js bỏ qua (M4 tự đổi ngôn ngữ qua server);
  //  2) đồng bộ cookie lang/gh_lang theo <html lang> để i18n.js chỉ dịch footer sang đúng ngôn ngữ trang.
  function pageLang() {   // Hàm lấy ngôn ngữ trang: 'vi' hoặc 'en' (theo thẻ <html lang> do server in)
    // Bắt đầu bằng vi là tiếng Việt, còn lại tiếng Anh
    return (document.documentElement.lang || 'en').toLowerCase().indexOf('vi') === 0 ? 'vi' : 'en';
  }
  function syncSiteLang(lang) {   // Hàm ghi ngôn ngữ vào cookie để các trang khác (footer chung, i18n.js) dùng đúng
    ['lang', 'gh_lang'].forEach(function (name) {   // Ghi 2 cookie lang và gh_lang
      // Cookie sống 1 năm, áp dụng cho cả web app
      document.cookie = name + '=' + lang + '; path=' + cookiePath() + '; max-age=31536000; SameSite=Lax';
    });
    try { window.localStorage.setItem('gh_lang', lang); } catch (ignored) { /* chế độ riêng tư */ }   // Ghi thêm vào localStorage; chế độ ẩn danh chặn thì bỏ qua
  }
  syncSiteLang(pageLang());   // Chạy ngay: đồng bộ cookie theo ngôn ngữ trang hiện tại
  // Đánh dấu nút EN/VIE của Module 4 là đã xử lý, để i18n.js của Module 1 không chặn cú bấm
  document.querySelectorAll('[data-lang-switch]').forEach(function (el) { el.__gh_switcher_bound = true; });

  // ------------------------------------------------------------ tiện ích
  // Hàm lấy chữ đã dịch theo khoá (từ khối JSON id=fnb-text trong JSP), không có thì dùng chữ dự phòng
  function text(key, fallback) {
    try {
      var el = document.getElementById('fnb-text');   // Khối <script type=application/json id=fnb-text> do JSP in sẵn
      var data = el ? JSON.parse(el.textContent) : {};   // Đọc JSON thành object
      return data[key] || fallback;   // Trả chữ theo khoá
    } catch (e) {
      return fallback;   // Lỗi đọc thì dùng chữ dự phòng
    }
  }

  function clamp(value, min, max) {   // Hàm ép một số vào khoảng [min, max]
    var n = parseInt(value, 10);   // Đổi sang số nguyên
    if (isNaN(n)) { n = 0; }   // Không phải số thì coi là 0
    return Math.max(min, Math.min(max, n));   // Kẹp trong khoảng
  }

  function money(amount) {   // Hàm định dạng tiền: 1250000 → "1,250,000 VNĐ"
    return Math.round(amount).toLocaleString('en-US') + ' VNĐ';   // Làm tròn, thêm dấu phẩy ngăn cách, gắn VNĐ
  }

  function wait(ms) {   // Hàm chờ ms mili giây (dùng cho hiệu ứng); tắt chuyển động thì không chờ
    // Trả về lời hứa xong sau ms
    return new Promise(function (resolve) { setTimeout(resolve, reduceMotion ? 0 : ms); });
  }

  // Hàm ghép số + đơn vị số ít/số nhiều: 1 serving / 2 servings
  function plural(n, one, many) { return n + ' ' + (n === 1 ? one : many); }

  // ------------------------------------------------------------ Figma 24: số suất mỗi bữa
  // Hàm cập nhật một bữa trên trang chọn món: tổng suất, nút +/−, dòng tóm tắt (meal = khung .fnb-meal)
// BotSuat-4 OSoSuat-3 ThemSuat-4 → hết
// Hàm refreshMeal: tính lại số suất và tổng của một bữa trên trang chọn món
  function refreshMeal(meal) {
    var key = meal.getAttribute('data-meal');   // Mã bữa BREAKFAST/LUNCH/DINNER (data-meal do meal-selection.jsp in)
    // Số suất tối đa = số khách (data-max ← plan.stay.guestCount)
    var max = parseInt(meal.getAttribute('data-max') || '1', 10);
    // Các ô số suất của bữa (meal-selection.jsp dòng 204)
    var inputs = meal.querySelectorAll('.fnb-dish input[type=number]');
    if (inputs.length === 0) { refreshEither(); return; } // bữa đã đóng: giữ số liệu server trả về
    var total = 0;   // Tổng số suất của bữa
    inputs.forEach(function (input) {   // Duyệt từng ô số suất
      var qty = clamp(input.value, 0, max);   // Số suất của món, kẹp trong 0..max
      total += qty;   // Cộng vào tổng
      // Món có suất > 0 thì thêm class is-selected (viền nổi bật)
      input.closest('.fnb-dish').classList.toggle('is-selected', qty > 0);
    });
    inputs.forEach(function (input) {   // Duyệt lại các ô để bật/tắt nút
      var plus = input.parentNode.querySelector('[data-step="1"]');   // Nút + của món
      var minus = input.parentNode.querySelector('[data-step="-1"]');   // Nút − của món
      if (plus) { plus.disabled = total >= max; }   // Tổng đã đủ số khách → khoá nút +
      if (minus) { minus.disabled = clamp(input.value, 0, max) === 0; }   // Món đang 0 suất → khoá nút −
    });
    // Chỗ hiện số suất đã chọn (meal-selection.jsp dòng 153, data-servings)
    var counter = meal.querySelector('[data-servings]');
    if (counter) { counter.textContent = total; }   // Ghi tổng mới
    // Dòng tóm tắt bữa ở cột bên phải (data-summary-for)
    var summary = document.querySelector('[data-summary-for="' + key + '"]');
    // Ghi "N servings" / "N suất"
    if (summary) { summary.textContent = plural(total, text('serving', 'serving'), text('servings', 'servings')); }
    refreshEither();   // Kiểm tra luật gói trưa-hoặc-tối
  }

  // Gói "lunch or dinner": mỗi ngày chỉ một trong hai bữa trưa / tối. Bữa kia đã có món thì khoá bữa này
  // (nút +, ô số suất), hiện lời nhắc; bỏ hết món ở bữa kia thì mở lại. Server vẫn kiểm tra (M4-014).
  function mealTotal(meal) {   // Hàm tính tổng suất của một bữa
    var inputs = meal.querySelectorAll('.fnb-dish input[type=number]');   // Các ô số suất
    // Bữa đã đóng: lấy số suất đã lưu (data-taken)
    if (inputs.length === 0) { return parseInt(meal.getAttribute('data-taken') || '0', 10) || 0; }
    var max = parseInt(meal.getAttribute('data-max') || '1', 10);   // Tối đa = số khách
    var total = 0;   // Tổng
    inputs.forEach(function (input) { total += clamp(input.value, 0, max); });   // Cộng từng ô
    return total;   // Trả tổng
  }
  // Hàm áp dụng luật gói "trưa HOẶC tối": chọn bữa này thì khoá bữa kia (server vẫn kiểm tra M4-014)
  function refreshEither() {
    // Các bữa thuộc gói trưa-hoặc-tối (data-either)
    var meals = Array.prototype.slice.call(document.querySelectorAll('.fnb-meal[data-either]'));
    if (meals.length < 2) { return; }   // Ít hơn 2 bữa thì không cần áp dụng
    var totals = meals.map(mealTotal);   // Tổng suất của từng bữa
    meals.forEach(function (meal, i) {   // Duyệt từng bữa
      var other = 0;   // Tổng suất của các bữa khác
      totals.forEach(function (t, j) { if (j !== i) { other += t; } });   // Cộng các bữa khác
      var locked = totals[i] === 0 && other > 0;   // Khoá bữa này khi nó chưa có món mà bữa kia đã có
      meal.classList.toggle('is-either-locked', locked);   // Thêm/bỏ class is-either-locked (CSS làm mờ)
      var note = meal.querySelector('[data-either-lock]');   // Lời nhắc "chỉ chọn trưa hoặc tối"
      if (note) { note.hidden = !locked; }   // Hiện lời nhắc khi bị khoá
      var max = parseInt(meal.getAttribute('data-max') || '1', 10);   // Tối đa = số khách
      meal.querySelectorAll('.fnb-dish input[type=number]').forEach(function (input) {   // Duyệt các ô số suất
        input.disabled = locked;   // Khoá/mở ô
        var plus = input.parentNode.querySelector('[data-step="1"]');   // Nút +
        if (plus) { plus.disabled = locked || totals[i] >= max; }   // Khoá nút + khi bị khoá hoặc đã đủ suất
      });
    });
  }

  // ------------------------------------------------------------ Figma 26: giỏ món gọi thêm
  var activeFilter = '';   // Nhóm món đang lọc trên trang gọi thêm (rỗng = tất cả)

// NutThem-4 BotSuatGoiThem-4 OSoGoiThem-3 ThemSuatGoiThem-4 → hết
// Hàm renderCart: vẽ lại giỏ món gọi thêm và tổng tiền
  function renderCart() {   // Hàm vẽ giỏ món gọi thêm (alacarte-selection.jsp)
    var grid = document.getElementById('fnbGrid');   // Lưới món (id fnbGrid)
    if (!grid) { return; }   // Không phải trang gọi thêm thì dừng
    var cart = document.getElementById('fnbCart');   // Khung giỏ hàng
    var total = 0;   // Tổng tiền
    var count = 0;   // Tổng số món
    cart.innerHTML = '';   // Xoá giỏ cũ để vẽ lại
    grid.querySelectorAll('.fnb-tile').forEach(function (tile) {   // Duyệt từng ô món
      // Ô số lượng của món (tên qty_<mã món>, gửi lên OrderAlacarteServlet.doPost)
      var input = tile.querySelector('input[type=number]');
      var qty = clamp(input.value, 0, 10);   // Số lượng, kẹp 0..10
      tile.classList.toggle('is-zero', qty === 0);   // 0 → class is-zero (hiện nút "Thêm", hiệu ứng #10)
      tile.classList.toggle('is-selected', qty > 0);   // > 0 → class is-selected
      tile.querySelector('.fnb-tile__plan').hidden = qty === 0;   // Ẩn/hiện dòng "tính vào villa"
      if (qty > 0) {   // Món có số lượng thì thêm vào giỏ:
        var price = parseFloat(tile.getAttribute('data-price'));   // Giá món (data-price do JSP in từ menu_item.price)
        total += price * qty;   // Cộng tiền
        count += qty;   // Cộng số món
        var line = document.createElement('div');   // Tạo dòng giỏ
        line.className = 'fnb-cartline';   // Class dòng giỏ
        var top = document.createElement('div');   // Hàng trên của dòng
        top.className = 'fnb-cartline__top';   // Class hàng trên
        var name = document.createElement('span');   // Tên món
        name.textContent = qty + ' × ' + tile.getAttribute('data-name');   // "2 × Tên món"
        var amount = document.createElement('span');   // Thành tiền
        amount.textContent = money(price * qty);   // Giá × số lượng
        top.appendChild(name);   // Gắn tên
        top.appendChild(amount);   // Gắn tiền
        var meta = document.createElement('div');   // Hàng phụ
        meta.className = 'fnb-cartline__meta';   // Class hàng phụ
        meta.textContent = money(price) + ' ' + text('each', 'each');   // "120,000 VNĐ mỗi món"
        line.appendChild(top);   // Gắn hàng trên
        line.appendChild(meta);   // Gắn hàng phụ
        cart.appendChild(line);   // Đưa dòng vào giỏ
      }
    });
    if (count === 0) {   // Giỏ trống thì…
      var empty = document.createElement('p');   // …tạo dòng thông báo
      empty.className = 'fnb-empty';   // …class
      empty.textContent = text('cartEmpty', 'Nothing added yet.');   // …"Chưa có món nào"
      cart.appendChild(empty);   // …gắn vào giỏ
    }
    document.getElementById('fnbCartTotal').textContent = money(total);   // Ghi tổng tiền
    // Ghi số món trên chip giỏ
    document.getElementById('fnbCartChip').textContent = plural(count, text('item', 'item'), text('items', 'items'));
    // Giỏ trống thì khoá nút "Gọi thêm · Tính vào biệt thự"
    document.getElementById('fnbCartSubmit').disabled = count === 0;
  }

  /** Chữ thường, bỏ dấu tiếng Việt: khách gõ "com dua" vẫn ra "Cơm dừa". */
  function fold(value) {   // Hàm chuẩn hoá chữ để tìm: chữ thường, bỏ dấu
    var v = String(value || '').toLowerCase().trim();   // Chữ thường, bỏ khoảng trắng 2 đầu
    // Bỏ dấu tiếng Việt và đổi đ → d
    return v.normalize ? v.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/\u0111/g, 'd') : v;
  }

// TimMonGoiThem-3 ChipTatCa-3 ChipNhomMon-3 → hết
// Hàm applyFilter: lọc món gọi thêm theo nhóm và chữ tìm
  function applyFilter() {   // Hàm lọc món theo nhóm và chữ tìm trên trang gọi thêm
    var grid = document.getElementById('fnbGrid');   // Lưới món
    if (!grid) { return; }   // Không có thì dừng
    var search = document.getElementById('fnbSearch');   // Ô tìm kiếm
    var term = fold((search && search.value) || '');   // Chữ tìm đã chuẩn hoá
    var shown = 0;   // Số món hiện
    grid.querySelectorAll('.fnb-tile').forEach(function (tile) {   // Duyệt từng ô món
      // Đúng nhóm món đang lọc (data-category)?
      var okCategory = !activeFilter || tile.getAttribute('data-category') === activeFilter;
      // Có chứa chữ tìm (data-search)?
      var okTerm = !term || fold(tile.getAttribute('data-search')).indexOf(term) !== -1;
      tile.hidden = !(okCategory && okTerm);   // Ẩn nếu không thoả cả hai
      if (!tile.hidden) { shown++; }   // Đếm món hiện
    });
    document.getElementById('fnbCount').textContent = shown;   // Ghi số món đang hiện
    var active = document.querySelector('.fnb-filter.is-active');   // Chip nhóm đang chọn
    document.getElementById('fnbCatLabel').textContent =   // Nhãn nhóm đang lọc:
        // …tên nhóm, hoặc "Tất cả nhóm"
        activeFilter && active ? (active.getAttribute('data-label') || activeFilter) : text('allCategories', 'All categories');
  }

  /** Gắn lại trạng thái sau khi trang/vùng nội dung vừa được thay. */
  function initPage() {   // Hàm khởi tạo lại trạng thái trang (sau khi tải hoặc sau khi đổi ngày)
    document.querySelectorAll('.fnb-meal[data-meal]').forEach(refreshMeal);   // Cập nhật từng bữa
    activeFilter = '';   // Bỏ lọc nhóm món
    renderCart();   // Vẽ lại giỏ
    markClean();   // Đánh dấu chưa có thay đổi chưa lưu
    buildGallery();   // Dựng dây ảnh hai bên lề (hiệu ứng #1)
  }

  // ------------------------------------------------------------ sự kiện (uỷ quyền trên document)
  document.addEventListener('click', function (event) {   // Bắt mọi cú bấm trên trang (một chỗ cho tất cả)
// BotSuatGoiThem-2 ThemSuatGoiThem-2 → dòng 334 · BotSuat-2 ThemSuat-2 → dòng 326
// Dòng này: kiểm tra có phải bấm nút + / − không, có thì cộng / trừ một suất
    var step = event.target.closest('[data-stepper] button[data-step]');   // Bấm nút +/− (data-step) trong bộ đếm?
    if (step) {   // Có thì…
      var input = step.parentNode.querySelector('input');   // …ô số của món đó
      var min = parseInt(input.min || '0', 10);   // …giá trị nhỏ nhất
      var max = parseInt(input.max || '10', 10);   // …giá trị lớn nhất (max = số khách)
      // …cộng/trừ 1 và kẹp trong khoảng
      input.value = clamp(clamp(input.value, min, max) + parseInt(step.getAttribute('data-step'), 10), min, max);
      input.dispatchEvent(new Event('input', { bubbles: true }));   // …phát sự kiện input để các hàm cập nhật tổng chạy
      return;   // …dừng
    }
// NutThem-2 → dòng 334
// Dòng này: kiểm tra có phải bấm nút Thêm không, có thì đặt số lượng bằng 1
    var add = event.target.closest('[data-add]');   // Bấm nút "Thêm" (data-add) trên ô món gọi thêm?
    if (add) {   // Có thì…
      var tileInput = add.closest('.fnb-tile').querySelector('input[type=number]');   // …ô số lượng của món
      tileInput.value = 1;   // …đặt số lượng = 1
      tileInput.dispatchEvent(new Event('input', { bubbles: true }));   // …phát sự kiện input để vẽ lại giỏ
      tileInput.focus();   // …đưa con trỏ vào ô số (bộ +/− hiện ra, hiệu ứng #10)
      return;   // …dừng
    }
// ChipTatCa-2 ChipNhomMon-2 → dòng 227
// Dòng này: kiểm tra có phải bấm chip nhóm món không, có thì lọc lại
    var filter = event.target.closest('.fnb-filter');   // Bấm chip nhóm món?
    if (filter) {   // Có thì…
      // …bỏ chọn mọi chip
      document.querySelectorAll('.fnb-filter').forEach(function (b) { b.classList.remove('is-active'); });
      filter.classList.add('is-active');   // …chọn chip này
      activeFilter = filter.getAttribute('data-filter');   // …nhớ nhóm đang lọc
      applyFilter();   // …lọc lại
      return;   // …dừng
    }
    // Bấm một ô ngày (thẻ <a class=fnb-day> trong _guest-days.jspf)?
// ONgay-2 → dòng 722
// Dòng này: kiểm tra có phải bấm ô ngày không, có thì đổi ngày tại chỗ
    var day = event.target.closest('a.fnb-day[data-day]');
    // …bấm chuột trái thường (không giữ Ctrl/Cmd/Shift để mở tab mới)
    if (day && !event.metaKey && !event.ctrlKey && !event.shiftKey && event.button === 0) {
      event.preventDefault();   // …chặn trình duyệt tải lại trang
      // …ô chưa được chọn thì đổi ngày tại chỗ (switchDay)
      if (!day.classList.contains('is-selected')) { switchDay(day); }
      return;   // …dừng
    }
    // Bấm nút Tuần này / Tuần trước / Tuần sau (_guest-days.jspf dòng 32/46/59)?
// TuanNay-2 TuanTruoc-2 TuanSau-2 VeTuanKyNghi-2 → dòng 754
// Dòng này: kiểm tra có phải bấm nút tuần không, có thì lật tuần tại chỗ
    var weekLink = event.target.closest('a[data-week-dir]');
    // …bấm chuột trái thường
    if (weekLink && !event.metaKey && !event.ctrlKey && !event.shiftKey && event.button === 0) {
      event.preventDefault();   // …chặn tải lại cả trang
      switchWeek(weekLink);   // …lật tuần tại chỗ (switchWeek dòng 754)
      return;   // …dừng
    }
// NgonNgu-2 → dòng 970
// Dòng này: kiểm tra có phải bấm nút EN/VIE không, có thì đổi ngôn ngữ
    var lang = event.target.closest('[data-lang-switch]');   // Bấm nút trượt EN/VIE?
    if (lang && !event.metaKey && !event.ctrlKey) {   // …không giữ Ctrl/Cmd
      event.preventDefault();   // …chặn chuyển trang
      // …không phải vừa kéo thì đổi sang ngôn ngữ còn lại
      if (!lang.dataset.dragged) { switchLanguage(lang.classList.contains('is-vi') ? 'en' : 'vi'); }
    }
  });

  document.addEventListener('input', function (event) {   // Bắt mọi lần thay đổi giá trị ô nhập
// BotSuat-3 OSoSuat-2 ThemSuat-3 → dòng 101
// Dòng này: ô số thuộc trang chọn món thì tính lại bữa đó
    var meal = event.target.closest('.fnb-meal[data-meal]');   // Ô thuộc một bữa trên trang chọn món?
    if (meal) {   // Có thì…
      refreshMeal(meal);   // …cập nhật tổng suất của bữa
      markDirty();   // …đánh dấu có thay đổi chưa lưu
      return;   // …dừng
    }
// NutThem-3 BotSuatGoiThem-3 OSoGoiThem-2 ThemSuatGoiThem-3 → dòng 169
// Dòng này: ô số thuộc trang gọi thêm thì vẽ lại giỏ
    if (event.target.closest('.fnb-tile')) { renderCart(); return; }   // Ô thuộc món gọi thêm → vẽ lại giỏ
// TimMonGoiThem-2 → dòng 227
// Dòng này: gõ vào ô tìm món thì lọc lại
    if (event.target.id === 'fnbSearch') { applyFilter(); }   // Ô tìm kiếm món → lọc lại
  });

  // Khi gửi form (bấm Xác nhận) → không còn thay đổi chưa lưu
  document.addEventListener('submit', function () { markClean(); });

  // ------------------------------------------------------------ chưa lưu → hỏi trước khi đổi ngày
  var dirty = false;   // Cờ: khách đã đổi món mà chưa bấm Xác nhận
  // Hàm bật cờ (chỉ khi form có data-dirty-guard, meal-selection.jsp dòng 86)
  function markDirty() { if (document.querySelector('[data-dirty-guard]')) { dirty = true; } }
  function markClean() { dirty = false; }   // Hàm tắt cờ

  /* [HIỆU ỨNG #8] HỘP THOẠI "Rời đi mà chưa xác nhận?" (từ khóa: hộp thoại rời trang, Tiếp tục chỉnh, Bỏ thay đổi)
   * Hiện khi khách đã đổi món (biến dirty) rồi bấm sang ngày khác / trang khác. Tạo <div class="fnb-dialog"> bằng
   *   JavaScript; sau 10ms thêm class is-open để nền tối dần và hộp trượt lên (transition trong fnb.css dòng 202).
   * Hai nút trong hộp do JS tạo ra (không có trong JSP): "Tiếp tục chỉnh" (js.stay) và "Bỏ thay đổi" (js.leave). Đóng
   *   hộp: xóa class is-open, 480ms sau mới remove() phần tử để kịp chạy hiệu ứng mờ.
   */
  function confirmLeave() {   // Hàm hiện hộp thoại "Rời đi mà chưa xác nhận?"; trả lời hứa true = được rời đi
    if (!dirty) { return Promise.resolve(true); }   // Không có thay đổi thì cho rời ngay
    return new Promise(function (resolve) {   // Tạo lời hứa, trả lời khi khách bấm nút
      var dialog = document.createElement('div');   // Lớp phủ tối
      dialog.className = 'fnb-dialog';   // Class (fnb.css tạo kiểu)
      dialog.setAttribute('role', 'alertdialog');   // Vai trò hộp cảnh báo cho trình đọc màn hình
      dialog.setAttribute('aria-modal', 'true');   // Chặn thao tác phía sau
      var box = document.createElement('div');   // Khung hộp
      box.className = 'fnb-dialog__box';   // Class khung
      var icon = document.createElement('div');   // Biểu tượng cảnh báo
      icon.className = 'fnb-dialog__icon';   // Class biểu tượng
      icon.setAttribute('aria-hidden', 'true');   // Trình đọc màn hình bỏ qua biểu tượng
      // Hình tam giác cảnh báo (SVG)
      icon.innerHTML = '<svg viewBox="0 0 24 24"><path d="M12 8v5"/><path d="M12 16.5v.01"/><path d="M10.3 3.9 2.6 17.2A2 2 0 0 0 4.3 20h15.4a2 2 0 0 0 1.7-2.8L13.7 3.9a2 2 0 0 0-3.4 0z"/></svg>';
      box.appendChild(icon);   // Gắn biểu tượng
      var title = document.createElement('h2');   // Tiêu đề
      title.id = 'fnb-dialog-title';   // id để liên kết
      dialog.setAttribute('aria-labelledby', 'fnb-dialog-title');   // Gắn tiêu đề làm nhãn của hộp
      // "Rời đi mà chưa xác nhận?" (chữ dịch từ fnb-text)
      title.textContent = text('unsavedTitle', 'Leave without confirming?');
      var body = document.createElement('p');   // Đoạn giải thích
      // "Thay đổi của ngày này chưa được xác nhận"
      body.textContent = text('unsavedBody', 'Your changes for this day are not confirmed yet.');
      var actions = document.createElement('div');   // Hàng nút
      actions.className = 'fnb-dialog__actions';   // Class hàng nút
// TiepTucChinh-1 → dòng 412
// Dòng này: tạo nút Tiếp tục chỉnh trong hộp hỏi rời trang
      var stay = document.createElement('button');   // Nút ở lại
      stay.type = 'button';   // Kiểu button
      stay.className = 'fnb-btn fnb-btn--ghost';   // Kiểu nút viền
      stay.textContent = text('stay', 'Keep editing');   // "Tiếp tục chỉnh"
// BoThayDoi-1 → dòng 415
// Dòng này: tạo nút Bỏ thay đổi trong hộp hỏi rời trang
      var leave = document.createElement('button');   // Nút rời đi
      leave.type = 'button';   // Kiểu button
      leave.className = 'fnb-btn fnb-btn--primary';   // Kiểu nút chính
      leave.textContent = text('leave', 'Discard changes');   // "Bỏ thay đổi"
      actions.appendChild(stay);   // Gắn nút ở lại
      actions.appendChild(leave);   // Gắn nút rời đi
      box.appendChild(title);   // Gắn tiêu đề vào khung
      box.appendChild(body);   // Gắn đoạn giải thích
      box.appendChild(actions);   // Gắn hàng nút
      dialog.appendChild(box);   // Gắn khung vào lớp phủ
      document.body.appendChild(dialog);   // Gắn lớp phủ vào trang
      void dialog.offsetWidth;   // ghi nhận trạng thái ẩn trước để hộp hiện ra từ từ
      setTimeout(function () { dialog.classList.add('is-open'); }, 10);   // Sau 10 ms thêm is-open → hộp hiện dần
      stay.focus();   // Đưa con trỏ vào nút ở lại
      function close(result) {   // Hàm đóng hộp với kết quả
        dialog.classList.remove('is-open');   // Bỏ is-open → hộp mờ đi
        setTimeout(function () { dialog.remove(); }, reduceMotion ? 0 : 480);   // Sau 0,48 giây xoá hộp
        document.removeEventListener('keydown', onKey);   // Bỏ bắt phím Esc
        resolve(result);   // Trả kết quả cho nơi gọi
      }
      function onKey(e) { if (e.key === 'Escape') { close(false); } }   // Bấm Esc = ở lại
      document.addEventListener('keydown', onKey);   // Bắt phím
// TiepTucChinh-2 → hết
// Dòng này: bấm Tiếp tục chỉnh thì đóng hộp, ở lại trang
      stay.addEventListener('click', function () { close(false); });   // Bấm Tiếp tục chỉnh → ở lại
// BoThayDoi-2 → hết
// Dòng này: bấm Bỏ thay đổi thì đóng hộp và cho rời trang
      leave.addEventListener('click', function () { close(true); });   // Bấm Bỏ thay đổi → rời đi
      // Bấm vùng tối bên ngoài → ở lại
      dialog.addEventListener('click', function (e) { if (e.target === dialog) { close(false); } });
    });
  }

  // ------------------------------------------------------------ tải trang ở nền
// ChinhSuaMon-4 TuanNay-6 TuanTruoc-6 TuanSau-6 ONgay-6 VeTuanKyNghi-6 TabAmThuc-4 BuocChonMon-4 BuocXacNhan-4
//   QuayLaiChonMon-4 ChonMon-4 SuaMon-4 QuayLaiAmThuc-4 XemBuaDaXacNhan-4 DatMonBietThu-4 → PreselectMealServlet.java
//   dòng 67 · BuocGoiThem-4 GoiThemMon-4 BannerGoiThem-4 → OrderAlacarteServlet.java dòng 60 · NgonNgu-4 → trang hiện
//   tại (?lang=)
// Hàm fetchPage: gửi GET tới server ở nền, nhận HTML trang mới
  function fetchPage(url) {   // Hàm tải một trang ở nền và trả về trang ảo (doc)
    // GET url, gửi kèm cookie; header X-Requested-With báo đây là tải nền
    return fetch(url, { credentials: 'same-origin', headers: { 'X-Requested-With': 'fetch' } })
      .then(function (res) {   // Khi server trả lời:
        // Hết phiên → bị chuyển về trang đăng nhập: để trình duyệt tải lại bình thường
        // Lỗi hoặc không còn ở /fnb/ (bị đẩy về đăng nhập) → ném lỗi để tải lại cả trang
        if (!res.ok || res.url.indexOf('/fnb/') === -1) { throw new Error('reload'); }
        return res.text().then(function (html) {   // Đọc HTML
          var doc = new DOMParser().parseFromString(html, 'text/html');   // Phân tích thành trang ảo
          doc.fnbUrl = res.url;   // địa chỉ cuối cùng (sau khi server chuyển hướng)
          return doc;   // Trả trang ảo
        });
      });
  }

  // Hàm thay vùng data-swap=<name> của trang hiện tại bằng vùng cùng tên trong trang mới
  function replaceRegion(doc, name) {
    var current = document.querySelector('[data-swap="' + name + '"]');   // Vùng hiện tại
    var next = doc.querySelector('[data-swap="' + name + '"]');   // Vùng mới
    if (current && next) {   // Có cả hai thì…
      current.replaceWith(document.importNode(next, true));   // …thay vùng cũ bằng bản sao vùng mới
      return document.querySelector('[data-swap="' + name + '"]');   // …trả về vùng vừa thay
    }
    return null;   // Không thay được
  }

  // ------------------------------------------------------------ đổi ngày / đổi tuần / xác nhận món tại chỗ
  // Chỉ phần giữa được thay. Header, ảnh treo hai bên, nền sao và footer đứng yên; hàng ô ngày giữ nguyên
  // vị trí trên màn hình nên trang không nhảy. Không JS → link và form vẫn chạy như thường.

  // Tải trước: rê chuột / chạm / tab vào ô ngày là bắt đầu tải, bấm vào thì gần như có ngay.
  var PREFETCH_TTL = 15000;   // Trang tải trước chỉ dùng trong 15 giây
  var pageCache = {};   // Bộ nhớ đệm: url → {thời điểm, lời hứa}

// TuanNay-5 TuanTruoc-5 TuanSau-5 ONgay-5 VeTuanKyNghi-5 → dòng 427
// Hàm fetchCached: như fetchPage nhưng dùng lại trang đã tải gần đây
  function fetchCached(url) {   // Hàm tải trang có nhớ đệm
    var hit = pageCache[url];   // Tìm trong bộ nhớ đệm
    if (hit && Date.now() - hit.at < PREFETCH_TTL) { return hit.promise; }   // Còn hạn thì dùng lại
    var promise = fetchPage(url);   // Chưa có thì tải mới
    pageCache[url] = { at: Date.now(), promise: promise };   // Lưu vào bộ nhớ đệm
    promise.catch(function () { delete pageCache[url]; });   // Tải lỗi thì xoá khỏi bộ nhớ đệm
    return promise;   // Trả lời hứa
  }

  function isCached(url) {   // Hàm kiểm tra url đã tải sẵn và còn hạn chưa
    var hit = pageCache[url];   // Tìm
    return !!hit && Date.now() - hit.at < PREFETCH_TTL;   // Có và còn hạn
  }

  function clearCache() { pageCache = {}; }   // Hàm xoá bộ nhớ đệm (sau khi lưu món, dữ liệu cũ không còn đúng)

  function prefetchFrom(target) {   // Hàm tải trước khi khách rê chuột / chạm vào ô ngày hoặc nút tuần
    // Tìm ô ngày hoặc nút tuần gần nhất
    var link = target && target.closest ? target.closest('a.fnb-day[data-day], a[data-week-dir]') : null;
    if (link && !link.classList.contains('is-selected')) { fetchCached(link.href); }   // Chưa chọn thì tải trước
  }
  document.addEventListener('mouseover', function (event) { prefetchFrom(event.target); });   // Rê chuột → tải trước
  // Tab bàn phím vào → tải trước
  document.addEventListener('focusin', function (event) { prefetchFrom(event.target); });
  // Chạm trên điện thoại → tải trước
  document.addEventListener('touchstart', function (event) { prefetchFrom(event.target); }, { passive: true });

  // Sau mỗi lần đổi ngày: tải sẵn ngày kế tiếp (khách thường đặt tiếp cho hôm sau)
  function prefetchNextDay() {   // Hàm tải sẵn ngày kế tiếp
    // Chạy lúc trình duyệt rảnh (không có thì sau 0,4 giây)
    var run = window.requestIdleCallback || function (fn) { return setTimeout(fn, 400); };
    run(function () {   // Khi rảnh:
      var tiles = Array.prototype.slice.call(document.querySelectorAll('a.fnb-day[data-day]'));   // Danh sách ô ngày
      // Vị trí ô đang chọn
      var current = tiles.findIndex(function (t) { return t.classList.contains('is-selected'); });
      if (current >= 0 && tiles[current + 1]) { fetchCached(tiles[current + 1].href); }   // Có ô kế tiếp thì tải sẵn
    });
  }

  // Giữ hàng ô ngày đúng chỗ cũ trên màn hình sau khi thay nội dung (không nhảy lên đầu trang)
  function anchorTop() {   // Hàm ghi vị trí hàng ô ngày trên màn hình
    var days = document.querySelector('[data-swap="days"]');   // Vùng hàng ô ngày
    return days ? days.getBoundingClientRect().top : null;   // Toạ độ trên của vùng
  }

  function restoreAnchor(before) {   // Hàm cuộn bù để hàng ô ngày đứng đúng chỗ cũ
    if (before === null) { return; }   // Không có vị trí cũ thì thôi
    var days = document.querySelector('[data-swap="days"]');   // Vùng hàng ô ngày mới
    if (!days) { return; }   // Không có thì thôi
    var delta = days.getBoundingClientRect().top - before;   // Độ lệch so với vị trí cũ
    if (Math.abs(delta) > 1) { window.scrollBy(0, delta); }   // Lệch hơn 1px thì cuộn bù
  }

  /* [HIỆU ỨNG #5 + #6] ĐỔI NGÀY / ĐỔI TUẦN TẠI CHỖ (từ khóa: đổi ngày, trượt, mờ dần, không tải lại trang)
   * Đổi NGÀY (week=false): các phần nội dung bên dưới bị gắn class is-leaving → mờ đi và trượt nhẹ 10px (fadeOut,
   *   dòng 650), tải trang ngày mới bằng fetch ở nền, rồi thay nội dung và gắn is-entering để nó hiện dần từ phía hướng
   *   ngày được chọn (enter()).
   * Đổi TUẦN (week=true): chỉ hàng 7 ô ngày (.fnb-days__list) trượt sang trái/phải; thực đơn và món đang chọn dở đứng
   *   yên.
   * Hướng trượt: biến --fnb-dir = +1 (sang ngày/tuần sau) hoặc −1 (về trước). CSS: fnb.css .fnb-swap (dòng 178) và
   *   .fnb-days__list (dòng 192).
   * Đổi ngày thành công thì địa chỉ trên thanh URL vẫn đổi bằng history.pushState (nên nút Back của trình duyệt vẫn
   *   quay lại ngày trước).
   * Nếu fetch lỗi: tự chuyển trang bình thường (window.location.href = url).
   */
// TuanNay-4 TuanTruoc-4 TuanSau-4 ONgay-4 VeTuanKyNghi-4 → dòng 463
// Hàm navigateMeals: tải trang ngày / tuần mới rồi thay nội dung tại chỗ
  function navigateMeals(url, options) {   // Hàm đổi ngày / lật tuần tại chỗ (url = link ô ngày hoặc nút tuần)
    if (busy) { return Promise.resolve(); }   // Đang chuyển thì bỏ qua
    var opts = options || {};   // Tuỳ chọn
    busy = true;   // Đánh dấu đang chuyển
    var direction = opts.direction || 1;   // Hướng trượt: 1 = tới, −1 = lui
    var week = !!opts.week;   // Đang lật tuần?
    var daysRegion = document.querySelector('[data-swap="days"]');   // Vùng hàng ô ngày
    var currentDate = daysRegion ? daysRegion.getAttribute('data-date') : '';   // Ngày đang chọn (data-date)
    var body = document.querySelector('[data-swap="body"]');   // Vùng nội dung chính
    var list = document.querySelector('.fnb-days__list');   // Hàng 7 ô ngày
    var ready = isCached(url);   // Trang đích đã tải sẵn chưa
    // Đổi ngày: phần dưới mờ đi. Lật tuần: chỉ hàng 7 ô ngày trượt, thực đơn (và món đang chọn dở) giữ nguyên
    if (!week) {   // Đổi ngày:
      // …phần nội dung bên dưới mờ đi và trượt (fadeOut)
      fadeOut(contentParts().concat(opts.viewChange ? introParts() : []), direction);
    }
    if (week && list) {   // Lật tuần:
      list.style.setProperty('--fnb-dir', direction);   // …đặt hướng trượt cho CSS
      list.classList.add('is-leaving');   // …hàng ô ngày trượt ra (class is-leaving)
    }
    // Nút tuần đang được focus (để trả focus sau khi thay)
    var focused = document.activeElement && document.activeElement.closest
        ? document.activeElement.closest('[data-week-dir]') : null;   // …tìm nút có data-week-dir
    var focusDir = focused ? focused.getAttribute('data-week-dir') : null;   // …hướng của nút đó

    // Chờ cả trang mới tải xong VÀ hiệu ứng mờ chạy xong
    return Promise.all([fetchCached(url), wait(ready ? 320 : 380)]).then(function (result) {
      var doc = result[0];   // Trang mới
      var finalUrl = doc.fnbUrl || url;   // Địa chỉ cuối cùng (sau redirect của server)
      var nextDays = doc.querySelector('[data-swap="days"]');   // Hàng ô ngày trong trang mới
      var dayChanged = !week || !nextDays || nextDays.getAttribute('data-date') !== currentDate;   // Ngày có đổi không
      // Ngày đã xác nhận → màn "Đã xác nhận" (Figma 25) thay cho màn Chọn món: thay cả phần nội dung.
      // Đổi giữa màn Chọn món và màn Đã xác nhận (hoặc thiếu vùng) →
      if (!nextDays || !daysRegion || (dayChanged && (viewOf(document) !== 'select' || viewOf(doc) !== 'select'))) {
        swapPage(doc, direction);   // …thay cả phần nội dung (swapPage)
        if (!opts.fromHistory) { history.pushState({ fnbDay: finalUrl }, '', finalUrl); }   // …đổi URL để Back/F5 đúng
        prefetchNextDay();   // …tải sẵn ngày kế tiếp
        return;   // …dừng
      }
      var before = anchorTop();   // Ghi vị trí hàng ô ngày
      if (week) {   // Lật tuần:
        var days = replaceRegion(doc, 'days');   // …thay hàng ô ngày
        var freshList = days && days.querySelector('.fnb-days__list');   // …hàng 7 ô mới
        if (freshList) { enter(freshList, direction); }   // …trượt vào
      } else {   // Đổi ngày (cùng màn):
        var title = document.querySelector('[data-day-title]');   // …tiêu đề ngày hiện tại
        var nextTitle = doc.querySelector('[data-day-title]');   // …tiêu đề ngày trong trang mới
        if (title && nextTitle) { title.textContent = nextTitle.textContent; }   // …ghi tiêu đề mới
      }
      if (dayChanged) {   // Ngày có đổi thì…
        replaceRegion(doc, 'steps');   // …thay thanh bước
        lockHeight(document.querySelector('main#fnb-content'));   // …giữ chiều cao trang để không giật
        var fresh = replaceRegion(doc, 'body');   // …thay vùng nội dung chính (data-swap=body)
        if (fresh) { enter(fresh, direction); }   // …cho vùng mới trượt vào
      }
      introParts().forEach(function (el) { el.classList.remove('is-leaving'); });   // Phần mở đầu hiện lại
      restoreAnchor(before);   // Cuộn bù để hàng ô ngày đứng yên
      document.title = doc.title;   // Đổi tiêu đề tab trình duyệt
      // Đổi URL (pushState) để Back/F5 đúng ngày/tuần
      if (!opts.fromHistory) { history.pushState({ fnbDay: finalUrl }, '', finalUrl); }
      // Đổi ngày: khởi tạo lại trang + tải sẵn ngày sau; lật tuần: chỉ dựng lại dây ảnh
      if (dayChanged) { initPage(); prefetchNextDay(); } else { buildGallery(); queueGallery(); }
      if (focusDir !== null) {   // Trước đó đang focus nút tuần thì…
        // …tìm lại nút cùng hướng trong hàng mới
        var target = document.querySelector('.fnb-days__weeknav [data-week-dir="' + focusDir + '"]')
            || document.querySelector('.fnb-days__weeknav [data-week-dir]');   // …không có thì lấy nút tuần đầu tiên
        if (target) { target.focus({ preventScroll: true }); }   // …trả focus (không cuộn)
      }
    }).catch(function () {   // Tải nền lỗi thì…
      window.location.href = url;   // …chuyển trang theo cách thường
    }).then(function () { busy = false; });   // Cuối cùng mở khoá busy
  }

  // Trang ngắn lại đột ngột làm cả trang giật: giữ chiều cao cũ một lúc rồi mới thả
  function lockHeight(main) {   // Hàm giữ chiều cao vùng chính 1 giây để trang không giật khi nội dung ngắn lại
    if (!main) { return; }   // Không có thì thôi
    clearTimeout(main._fnbUnlock);   // Huỷ hẹn thả cũ
    main.style.minHeight = main.offsetHeight + 'px';   // Đặt chiều cao tối thiểu = chiều cao hiện tại
    releaseHeight(main, 1000);   // 1 giây sau thả ra
  }

  // Thả chiều cao đang giữ: nếu phần mới ngắn hơn thì co lại từ từ (không hụt một nhịp ở cuối trang)
  function releaseHeight(el, delay) {   // Hàm thả chiều cao đang giữ (co từ từ nếu nội dung mới ngắn hơn)
    clearTimeout(el._fnbUnlock);   // Huỷ hẹn cũ
    el._fnbUnlock = setTimeout(function () {   // Sau delay ms:
      var locked = el.offsetHeight;   // …chiều cao đang giữ
      el.style.minHeight = '0px';   // …tạm bỏ giữ để đo
      var natural = el.offsetHeight;   // …chiều cao thật của nội dung mới
      el.style.minHeight = locked + 'px';   // …giữ lại như cũ
      if (reduceMotion || natural >= locked) {   // Tắt chuyển động hoặc nội dung không ngắn hơn thì…
        el.style.minHeight = '';   // …bỏ giữ ngay
        buildGallery();   // …dựng lại dây ảnh
        queueGallery();   // …hẹn hiện ảnh
        return;   // …dừng
      }
      void el.offsetHeight;   // Ép trình duyệt ghi nhận trạng thái
      // Thêm hiệu ứng co chiều cao 0,7 giây
      el.style.transition = getComputedStyle(el).transition + ', min-height .7s cubic-bezier(.4, 0, .2, 1)';
      el.style.minHeight = natural + 'px';   // Co về chiều cao thật
      el._fnbUnlock = setTimeout(function () {   // Sau 0,75 giây:
        el.style.minHeight = '';   // …bỏ chiều cao cố định
        el.style.transition = '';   // …bỏ hiệu ứng
        buildGallery();   // …dựng lại dây ảnh
        queueGallery();   // …hẹn hiện ảnh
      }, 750);
    }, delay);
  }

  // Các khối dưới hàng ô ngày của màn đang hiện (Chọn món: phần thực đơn; Đã xác nhận: thông báo + nội dung)
  function contentParts() {   // Hàm lấy các khối nội dung bên dưới hàng ô ngày
    // Mọi con trực tiếp của .fnb-wrap trừ hàng ô ngày
    return Array.prototype.slice.call(document.querySelectorAll('main#fnb-content .fnb-wrap > :not([data-swap="days"])'));
  }

  // Phần chữ của đoạn mở đầu đổi theo màn (tiêu đề, lời dẫn, thanh bước); khung lưu trú giữ nguyên
  function introParts() {   // Hàm lấy phần chữ của đoạn mở đầu
    // Tiêu đề, lời dẫn, thanh bước
    return Array.prototype.slice.call(document.querySelectorAll('.fnb-intro__text, .fnb-intro .fnb-steps-bar'));
  }

  function fadeOut(elements, direction) {   // Hàm làm mờ và trượt các khối (hiệu ứng #5)
    elements.forEach(function (el) {   // Duyệt từng khối
      el.classList.add('fnb-swap');   // Class fnb-swap: có hiệu ứng chuyển (fnb.css)
      el.style.setProperty('--fnb-dir', direction);   // Hướng trượt
      el.classList.add('is-leaving');   // Class is-leaving: mờ và trượt ra
    });
  }

  // Thay phần mở đầu + nội dung chính (vd. Chọn món → Đã xác nhận). Hàng ô ngày đứng yên tại chỗ,
  // phần bên dưới hiện dần lên.
  function swapPage(doc, direction) {   // Hàm thay cả phần mở đầu + nội dung (ví dụ màn Chọn món → màn Đã xác nhận)
    var main = document.querySelector('main#fnb-content');   // Vùng chính hiện tại
    var nextMain = doc.querySelector('main#fnb-content');   // Vùng chính trang mới
    if (!main || !nextMain) { throw new Error('reload'); }   // Thiếu vùng → tải lại cả trang
    var before = anchorTop();   // Ghi vị trí hàng ô ngày
    var height = main.offsetHeight;   // Chiều cao hiện tại
    var entering = [];   // Danh sách khối sẽ hiện dần
    var intro = document.querySelector('.fnb-intro');   // Đoạn mở đầu hiện tại
    var nextIntro = doc.querySelector('.fnb-intro');   // Đoạn mở đầu mới
    if (intro && nextIntro) {   // Có cả hai thì…
      // Phần mở đầu của hai màn dài ngắn khác nhau: giữ chiều cao cũ để hàng ô ngày không bị đẩy lên/xuống
      var introHeight = intro.offsetHeight;   // …chiều cao cũ
      var newIntro = document.importNode(nextIntro, true);   // …sao chép đoạn mở đầu mới
      newIntro.querySelectorAll('.fnb-intro__text, .fnb-steps-bar').forEach(function (el) {   // …các phần chữ trong đó
        el.classList.add('fnb-swap', 'is-entering');   // …bắt đầu ở trạng thái ẩn (is-entering)
        el.style.setProperty('--fnb-dir', direction || 1);   // …hướng trượt
        entering.push(el);   // …thêm vào danh sách hiện dần
      });
      intro.replaceWith(newIntro);   // …thay đoạn mở đầu
      if (newIntro.offsetHeight < introHeight) {   // Đoạn mới ngắn hơn thì…
        newIntro.style.minHeight = introHeight + 'px';   // …giữ chiều cao cũ
        releaseHeight(newIntro, 1000);   // …1 giây sau co lại
      }
    }
    var fresh = document.importNode(nextMain, true);   // Sao chép vùng chính mới
    var parts = fresh.querySelectorAll('.fnb-wrap > :not([data-swap="days"])');   // Các khối nội dung bên trong
    parts.forEach(function (el) {   // Duyệt từng khối
      el.classList.add('fnb-swap', 'is-entering');   // …bắt đầu ẩn
      el.style.setProperty('--fnb-dir', direction || 1);   // …hướng trượt
      entering.push(el);   // …thêm vào danh sách
    });
    fresh.style.minHeight = height + 'px';   // Giữ chiều cao cũ
    main.replaceWith(fresh);   // Thay vùng chính
    restoreAnchor(before);   // Cuộn bù
    var toggle = document.querySelector('[data-lang-switch]');   // Nút EN/VIE hiện tại
    var nextToggle = doc.querySelector('[data-lang-switch]');   // Nút EN/VIE trang mới
    // Cập nhật link đổi ngôn ngữ (giữ đúng ngày)
    if (toggle && nextToggle) { toggle.setAttribute('href', nextToggle.getAttribute('href')); }
    document.title = doc.title;   // Đổi tiêu đề tab
    void fresh.offsetWidth;   // ghi nhận trạng thái mờ trước, rồi mới cho hiện dần
    // Sau 20 ms bỏ is-entering → các khối hiện dần
    setTimeout(function () { entering.forEach(function (el) { el.classList.remove('is-entering'); }); }, 20);
    releaseHeight(fresh, 1000);   // 1 giây sau thả chiều cao
    initPage();   // Khởi tạo lại trang
  }

  function viewOf(doc) {   // Hàm biết trang đang là màn nào: 'select' (chọn món) hay 'confirm' (đã xác nhận)
    var main = doc.querySelector('main#fnb-content');   // Vùng chính
    return main ? main.getAttribute('data-fnb-view') || '' : '';   // Đọc data-fnb-view do JSP in
  }

  function enter(el, direction) {   // Hàm cho một khối trượt vào
    el.style.setProperty('--fnb-dir', direction);   // Hướng trượt
    el.classList.add('is-entering');   // Bắt đầu ẩn
    void el.offsetWidth;   // Ép trình duyệt ghi nhận
    setTimeout(function () { el.classList.remove('is-entering'); }, 20);   // Sau 20 ms bỏ ẩn → trượt vào
  }

  /* [HIỆU ỨNG #7] BẤM Ô NGÀY: ô được chọn đổi sang màu olive NGAY LẬP TỨC (trước khi dữ liệu về), rồi gọi navigateMeals() để nội dung trượt sang ngày mới. Trước đó hỏi confirmLeave() nếu có món chọn dở chưa xác nhận.
   */
// ONgay-3 → dòng 530
// Hàm switchDay: đổi sang ngày vừa bấm
  function switchDay(link, fromHistory) {   // Hàm đổi ngày khi bấm ô ngày (link = thẻ <a class=fnb-day>)
    var tiles = Array.prototype.slice.call(document.querySelectorAll('a.fnb-day'));   // Danh sách ô ngày
    var from = tiles.findIndex(function (t) { return t.classList.contains('is-selected'); });   // Vị trí ô đang chọn
    var to = tiles.indexOf(link);   // Vị trí ô vừa bấm
    return confirmLeave().then(function (ok) {   // Có thay đổi chưa lưu thì hỏi trước (confirmLeave dòng 355)
      if (!ok) { return; }   // Khách chọn ở lại thì dừng
      // Phản hồi ngay: ô ngày đổi màu trước khi dữ liệu về
      tiles.forEach(function (t) {   // Duyệt ô ngày
        // Chỉ ô vừa bấm có class is-selected (đổi màu ngay, hiệu ứng #7)
        t.classList.toggle('is-selected', t === link);
        // Đánh dấu ngày hiện tại cho trình đọc màn hình
        if (t === link) { t.setAttribute('aria-current', 'date'); } else { t.removeAttribute('aria-current'); }
      });
      dirty = false;   // Bỏ cờ chưa lưu
      // Ngày đã đặt (✓) mở màn "Đã xác nhận", ngày chưa đặt mở màn Chọn món: biết trước để
      // phần mở đầu (tiêu đề, thanh bước) cùng mờ đi một nhịp với nội dung, không đổi chữ đột ngột.
      // Ô có dấu ✓ (đã đặt) và không có edit=1 → sẽ mở màn Đã xác nhận
      var nextView = link.classList.contains('is-ordered') && !/[?&]edit=1/.test(link.href) ? 'confirm' : 'select';
      return navigateMeals(link.href, {   // Gọi navigateMeals với link của ô ngày
        direction: to >= from ? 1 : -1,   // Hướng: ô sau → trượt tới, ô trước → trượt lui
        fromHistory: fromHistory,   // Đang đi bằng nút Back?
        viewChange: nextView !== viewOf(document)   // Có đổi màn không
      });
    });
  }

  // Lật tuần (‹ Tuần trước · Tuần sau › · Tuần này · Về tuần của kỳ nghỉ): không hỏi "chưa lưu"
  // vì ngày đang chọn và món khách đang chọn dở không đổi
  /* [HIỆU ỨNG #6] BẤM "Tuần trước / Tuần sau / Tuần này": hướng trượt lấy từ thuộc tính data-week-dir (−1 hoặc 1) của nút; không hỏi "chưa lưu" vì ngày và món đang chọn không đổi.
   */
// TuanNay-3 TuanTruoc-3 TuanSau-3 VeTuanKyNghi-3 → dòng 530
// Hàm switchWeek: lật sang tuần vừa bấm
  function switchWeek(link) {   // Hàm lật tuần (link = nút tuần, _guest-days.jspf dòng 32/46/59)
    // data-week-dir âm → trượt lui, còn lại trượt tới
    var direction = parseInt(link.getAttribute('data-week-dir'), 10) < 0 ? -1 : 1;
    // Đổi tuần tại chỗ, chỉ thay hàng 7 ô ngày (navigateMeals dòng 530)
    return navigateMeals(link.href, { direction: direction, week: true });
  }

  window.addEventListener('popstate', function (event) {   // Khi bấm nút Back/Forward của trình duyệt
    if (!event.state) { return; }   // Không có trạng thái của mình thì bỏ qua
    if (pageKind(location.pathname) !== currentKind()) {   // Đi sang loại trang khác (chọn món ↔ gọi thêm) thì…
      dirty = false;   // …bỏ cờ chưa lưu
      goToGuestPage(location.href, { fromHistory: true });   // …chuyển trang tại chỗ
      return;   // …dừng
    }
    if (!event.state.fnbDay) { return; }   // Không phải trạng thái đổi ngày thì bỏ qua
    dirty = false;   // Bỏ cờ chưa lưu
    if (!document.querySelector('[data-swap="days"]')) {   // Không có hàng ô ngày thì…
      navigateMeals(location.href, { fromHistory: true });   // …tải lại nội dung tại chỗ
      return;   // …dừng
    }
    // Tìm ô ngày có link trùng địa chỉ hiện tại
    var match = Array.prototype.find.call(document.querySelectorAll('a.fnb-day'), function (a) { return a.href === location.href; });
    if (match) {   // Có thì…
      switchDay(match, true);   // …đổi sang ngày đó
    } else {
      navigateMeals(location.href, { week: true, fromHistory: true });   // Không có (khác tuần) thì lật tuần tại chỗ
    }
  });

  // ------------------------------------------------------------ xác nhận món / gọi thêm: gửi ở nền
  // Trang không tải lại và không nhảy lên đầu: màn "Đã xác nhận" hiện tại chỗ, kèm thông báo nhỏ ở góc.
  /* [HIỆU ỨNG #9] THÔNG BÁO NHỎ GÓC PHẢI DƯỚI (toast) — tạo <div class="fnb-toast">, thêm class is-shown để trượt/hiện dần (fnb.css dòng 1570), tự ẩn sau 3,5 giây (lỗi: 6 giây).
   */
  function guestToast(message, isError) {   // Hàm hiện thông báo nhỏ góc phải dưới (hiệu ứng #9)
    if (!message) { return; }   // Không có nội dung thì thôi
    var box = document.querySelector('.fnb-toast');   // Hộp đã có
    if (!box) {   // Chưa có thì tạo
      box = document.createElement('div');   // Tạo div
      box.className = 'fnb-toast';   // Class tạo kiểu
      box.setAttribute('role', 'status');   // Trình đọc màn hình đọc thông báo
      box.setAttribute('aria-live', 'polite');   // Đọc nhẹ nhàng
      document.body.appendChild(box);   // Gắn vào trang
    }
    box.textContent = message;   // Ghi nội dung
    box.classList.toggle('is-error', !!isError);   // Lỗi thì màu đỏ
    box.classList.remove('is-shown');   // Gỡ class hiện
    void box.offsetWidth;   // Ép vẽ lại để hiệu ứng chạy lại
    box.classList.add('is-shown');   // Hiện hộp (trượt vào)
    clearTimeout(box._timer);   // Huỷ hẹn tắt cũ
    // Tự tắt sau 3,5 giây (lỗi 6 giây)
    box._timer = setTimeout(function () { box.classList.remove('is-shown'); }, isError ? 6000 : 3500);
  }

// GoiThemTinhTien-4 → OrderAlacarteServlet.java dòng 60 · XacNhanMon-4 → PreselectMealServlet.java dòng 67
// Hàm postForm: đọc các ô của form (FormData) rồi gửi POST ở nền
  function postForm(form, submitter) {   // Hàm gửi form POST ở nền (dùng cho nút Xác nhận món và Gọi thêm)
    var data;   // Dữ liệu form
    // Gom các ô của form (kèm nút đã bấm nếu trình duyệt hỗ trợ)
    try { data = new FormData(form, submitter || undefined); } catch (e) { data = new FormData(form); }
    // Thêm tên/giá trị của nút đã bấm nếu còn thiếu
    if (submitter && submitter.name && !data.has(submitter.name)) { data.append(submitter.name, submitter.value); }
    // Gửi tới form.action (vd. /fnb/meals → PreselectMealServlet.doPost dòng 156 để kiểm tra rồi lưu các món vào
    //   database)
    return fetch(form.action, {
      method: 'POST',   // Phương thức POST
      body: new URLSearchParams(data),   // Thân request: các ô của form (_csrf, stay, date, meals, qty_…, note_…)
      credentials: 'same-origin',   // Gửi kèm cookie phiên
      headers: { 'X-Requested-With': 'fetch' }   // Báo đây là gửi nền
    }).then(function (res) {   // Khi server trả lời (fetch tự theo redirect 302 sang GET /fnb/meals/confirmation):
      // Không còn ở /fnb/ (hết phiên) → tải lại cả trang
      if (res.url.indexOf('/fnb/') === -1) { throw new Error('reload'); }
      var type = res.headers.get('Content-Type') || '';   // Kiểu nội dung trả về
      if (type.indexOf('text/html') === -1) { throw new Error('reload'); }   // Không phải HTML → tải lại cả trang
      return res.text().then(function (html) {   // Đọc HTML
        var doc = new DOMParser().parseFromString(html, 'text/html');   // Phân tích thành trang ảo
        doc.fnbUrl = res.url;   // Địa chỉ cuối cùng (sau redirect)
        doc.fnbRedirected = res.redirected;   // Server có redirect không (thành công) hay trả thẳng (lỗi)
        return doc;   // Trả trang ảo
      });
    });
  }

// GoiThemTinhTien-3 XacNhanMon-3 → dòng 809
// Dòng này: bắt sự kiện gửi form, chặn tải lại trang, tự gửi ở nền
  document.addEventListener('submit', function (event) {   // Bắt mọi lần gửi form trên trang
    var form = event.target;   // Form đang gửi
    // Chỉ xử lý form POST trong vùng chính (vd. form chọn món meal-selection.jsp dòng 86)…
    if (!form.matches || !form.matches('main#fnb-content form[method="post"]')
        // …trừ form đánh dấu data-hard-submit hoặc đã bị chặn
        || form.hasAttribute('data-hard-submit') || event.defaultPrevented) { return; }
    // Trình duyệt thiếu tính năng → để gửi theo cách thường
    if (!window.fetch || !window.DOMParser || !window.URLSearchParams) { return; }
    event.preventDefault();   // Chặn tải lại trang, tự gửi ở nền
    if (busy) { return; }   // Đang gửi thì bỏ qua
    busy = true;   // Đánh dấu đang gửi
    // Nút đã bấm (vd. "Xác nhận món trong ngày")
    var submitter = event.submitter || form.querySelector('[type="submit"]');
    var label = submitter ? submitter.innerHTML : '';   // Nhớ chữ cũ của nút
    if (submitter) { submitter.disabled = true; submitter.classList.add('is-busy'); }   // Khoá nút, thêm class is-busy
    var posted = false;   // Cờ: server đã trả lời chưa
    // Trong lúc gửi: nội dung cũ mờ dần (cùng nhịp với chuyển trang Chọn món ⇄ Gọi thêm) thay vì đứng im rồi
    // bị thay phụt một cái; nội dung mới trượt nhẹ vào, rồi cuộn êm lên đầu phần nội dung.
    document.body.classList.add('is-paging');   // Thêm class is-paging cho body (CSS làm mờ nội dung cũ)
    // Chờ server trả lời (postForm dòng 809) VÀ hiệu ứng mờ chạy xong
    Promise.all([postForm(form, event.submitter), wait(reduceMotion ? 0 : PAGE_FADE_OUT_MS)]).then(function (result) {
      var doc = result[0];   // Trang server trả về (trang xác nhận nếu lưu được, trang chọn món kèm lỗi nếu không)
      posted = true;   // Đánh dấu server đã nhận
      clearCache();   // Xoá bộ nhớ đệm (dữ liệu cũ đã sai sau khi lưu)
      // Trang trả về thiếu vùng chính → tải lại cả trang
      if (!doc.querySelector('main#fnb-content')) { throw new Error('reload'); }
      swapPage(doc, 1);   // Thay nội dung bằng trang mới (swapPage dòng 660)
      void document.body.offsetWidth;   // Ép trình duyệt ghi nhận
      setTimeout(function () {   // Sau 30 ms:
        document.body.classList.remove('is-paging');   // …bỏ lớp mờ
        // …tìm thông báo lỗi hoặc thanh bước
        var target = document.querySelector('main#fnb-content .fnb-alert--error') || document.querySelector('.fnb-steps-bar');
        if (target) {   // …có thì…
          var top = target.getBoundingClientRect().top + window.scrollY - 140;   // …tính vị trí cần cuộn tới
          // …đang ở dưới thì cuộn êm lên
          if (window.scrollY > top) { window.scrollTo({ top: Math.max(0, top), behavior: reduceMotion ? 'auto' : 'smooth' }); }
        }
      }, 30);
      var ok = doc.querySelector('main#fnb-content .fnb-alert--ok');   // Thông báo thành công trong trang mới
      var err = doc.querySelector('main#fnb-content .fnb-alert--error');   // Thông báo lỗi trong trang mới (M4-0xx)
      if (err) {   // Có lỗi thì…
        guestToast(err.textContent.replace(/\s+/g, ' ').replace(/^!\s*/, '').trim(), true);   // …hiện toast lỗi
      } else {
        // Thành công và server đã redirect → đổi URL thành /fnb/meals/confirmation?date=…
        if (doc.fnbRedirected) { history.pushState({ fnbDay: doc.fnbUrl }, '', doc.fnbUrl); }
        // Hiện toast "Bữa ăn của bạn đã được xác nhận"
        guestToast(ok ? (ok.querySelector('strong') || ok).textContent.replace(/^✓\s*/, '').trim() : '', false);
      }
    }).catch(function () {   // Có lỗi trong quá trình gửi:
      document.body.classList.remove('is-paging');   // …bỏ lớp mờ
      if (posted) {   // …server đã nhận rồi thì…
        window.location.reload();   // …tải lại trang (GET), không gửi lại form
        return;
      }
      // …chưa gửi được: trả nút về như cũ
      if (submitter) { submitter.disabled = false; submitter.classList.remove('is-busy'); submitter.innerHTML = label; }
      HTMLFormElement.prototype.submit.call(form);   // …gửi form theo cách thường (trình duyệt tự POST)
    }).then(function () { busy = false; });   // Cuối cùng mở khoá busy
  });

  // ------------------------------------------------------------ UC19: tình trạng món tự cập nhật
  // Trên màn "Đã xác nhận", cứ 20 giây hỏi lại server (chỉ khi tab đang mở và còn đơn chưa phục vụ).
  // Bếp đổi trạng thái → thanh tình trạng chạy sang bước mới tại chỗ + thông báo nhỏ ở góc, không tải lại trang.
  var STATUS_POLL_MS = 20000;   // Chu kỳ hỏi lại trạng thái đơn: 20 giây

  function openTracks() {   // Hàm kiểm tra còn đơn nào chưa xong để theo dõi
    // Duyệt các thanh theo dõi đơn (data-track trong _guest-track.jspf)
    return Array.prototype.some.call(document.querySelectorAll('[data-track]'), function (track) {
      var step = parseInt(track.getAttribute('data-step'), 10);   // Bước hiện tại 0..4
      // "Đã mang tới" vẫn còn có thể chuyển thành "Đã trả lại" nên tiếp tục hỏi lại server.
      // Còn đang chế biến (bước 1–3) hoặc đã giao nhưng còn có thể bị trả lại
      return (step > 0 && step < 4) || track.getAttribute('data-state') === 'delivered';
    });
  }

  /* [HIỆU ỨNG #13] THEO DÕI ĐƠN TỰ CẬP NHẬT: định kỳ hỏi lại server; khi bếp đổi trạng thái thì bước theo dõi đổi màu và ô tương ứng NHÁY VIỀN (class is-updated, keyframes fnbTrackFlash trong fnb.css dòng 2079). Chấm "đang diễn ra" nhấp nháy bằng fnbLive / fnbTrackPulse.
   */
  function refreshStatus() {   // Hàm hỏi lại server trạng thái đơn (hiệu ứng #13)
    // Bỏ qua khi đang bận, tab ẩn, không ở màn Đã xác nhận, hoặc không còn đơn cần theo dõi
    if (busy || document.hidden || viewOf(document) !== 'confirm' || !openTracks()) { return; }
    var url = location.href;   // Địa chỉ hiện tại
    fetchPage(url).then(function (doc) {   // Tải lại trang ở nền (GET → PreselectMealServlet.doGet)
      // Trong lúc tải khách đã đổi trang thì bỏ
      if (busy || location.href !== url || viewOf(document) !== 'confirm') { return; }
      pageCache[url] = { at: Date.now(), promise: Promise.resolve(doc) };   // Lưu vào bộ nhớ đệm
      var changed = [];   // Danh sách đơn vừa đổi trạng thái
      doc.querySelectorAll('[data-track]').forEach(function (next) {   // Duyệt các thanh theo dõi trong trang mới
        var code = next.getAttribute('data-track');   // Mã đơn
        var current = document.querySelector('[data-track="' + code + '"]');   // Thanh tương ứng trên trang hiện tại
        // Không có hoặc trạng thái không đổi thì bỏ qua
        if (!current || current.getAttribute('data-state') === next.getAttribute('data-state')) { return; }
        var fresh = document.importNode(next, true);   // Sao chép thanh mới
        fresh.classList.add('is-updated');   // Thêm is-updated → viền nháy
        current.replaceWith(fresh);   // Thay thanh cũ
        var badge = document.querySelector('[data-status-of="' + code + '"]');   // Nhãn trạng thái của đơn
        var nextBadge = doc.querySelector('[data-status-of="' + code + '"]');   // Nhãn mới
        if (badge && nextBadge) {   // Có cả hai thì…
          var freshBadge = document.importNode(nextBadge, true);   // …sao chép
          freshBadge.classList.add('is-updated');   // …nháy viền
          badge.replaceWith(freshBadge);   // …thay
        }
        // Tên bước hiện tại (vd. "Đang nấu")
        var label = next.querySelector('.fnb-track__steps .is-current .fnb-track__label');
        // Thêm vào danh sách: "MO-12 · Đang nấu"
        changed.push(code + ' · ' + (label ? label.textContent.trim() : ''));
      });
      if (changed.length) {   // Có đơn đổi thì…
        guestToast(changed.join('   ·   '), false);   // …hiện toast liệt kê
      }
    }).catch(function () { /* mạng chập chờn: lần sau hỏi lại */ });
  }

  setInterval(refreshStatus, STATUS_POLL_MS);   // Cứ 20 giây gọi refreshStatus
  // Quay lại tab thì hỏi ngay
  document.addEventListener('visibilitychange', function () { if (!document.hidden) { refreshStatus(); } });

  // ------------------------------------------------------------ nút trượt EN / VIE
  // Đổi ngôn ngữ tại chỗ: chỉ những vùng có chữ mờ đi rồi hiện dần ra bằng ngôn ngữ mới.
  // Nền sao, ảnh treo hai bên, chế độ Sáng/Hoàng hôn, nút trượt và vị trí cuộn đứng yên
  // (không thay cả <body> như trước nên nền và ảnh không bị dựng lại, trang không nháy).
  // Các vùng có chữ cần thay khi đổi ngôn ngữ
  var I18N_REGIONS = ['.fnb-skip', '.fnb-logo__sub', '.fnb-menu', '.fnb-profile', '.fnb-subnav',
    '.fnb-intro', 'main#fnb-content', '.fnb-footer', '#fnb-text', '.fnb-gallery-pool'];
  var I18N_FADE_OUT_MS = 400;   // Thời gian chữ mờ đi: 0,4 giây
  var I18N_SETTLE_MS = 1100;   // Sau 1,1 giây mới dựng lại dây ảnh

  /* [HIỆU ỨNG #11] ĐỔI NGÔN NGỮ EN/VI TẠI CHỖ (từ khóa: đổi ngôn ngữ, mờ dần, công tắc EN/VIE)
   * Cách làm: gắn class is-translating lên <body> (chữ mờ đi), tải bản trang ngôn ngữ mới ở nền, thay nội dung rồi gỡ
   *   class để chữ hiện lại. Giữ nguyên những gì khách đang nhập (số suất, ghi chú, giỏ món) và vị trí cuộn.
   */
// NgonNgu-3 → dòng 427
// Hàm switchLanguage: tải trang bằng ngôn ngữ mới rồi thay chữ tại chỗ
  function switchLanguage(lang) {   // Hàm đổi ngôn ngữ tại chỗ (hiệu ứng #11)
    if (busy) { return; }   // Đang bận thì bỏ qua
    var toggle = document.querySelector('[data-lang-switch]');   // Nút trượt EN/VIE
    if (!toggle) { return; }   // Không có thì thôi
    busy = true;   // Đánh dấu bận
    toggle.classList.toggle('is-vi', lang === 'vi');   // Trượt nút sang phía ngôn ngữ mới
    toggle.setAttribute('aria-checked', lang === 'vi' ? 'true' : 'false');   // Báo trạng thái cho trình đọc màn hình
    syncSiteLang(lang);   // Ghi cookie ngôn ngữ

    // Địa chỉ có sẵn ?lang= (vd. vừa bấm link ngôn ngữ) thì phải thay bằng ngôn ngữ mới,
    // nếu không server vẫn trả về ngôn ngữ cũ theo tham số trên địa chỉ.
    var target = new URL(location.href);   // Địa chỉ hiện tại
    var hadLangParam = target.searchParams.has('lang');   // Địa chỉ đã có ?lang= chưa
    target.searchParams.set('lang', lang);   // Đặt ?lang=<mới> (server đọc tham số này để chọn ngôn ngữ)

    document.body.classList.add('is-translating');   // Thêm is-translating cho body → chữ mờ đi
    // Tải trang ngôn ngữ mới ở nền, đồng thời chờ 0,4 giây
    Promise.all([fetchPage(target.toString()), wait(I18N_FADE_OUT_MS)]).then(function (result) {
      var doc = result[0];   // Trang mới
      // Thiếu vùng chính → tải lại cả trang
      if (!doc.querySelector('main#fnb-content')) { throw new Error('reload'); }
      // Có ?lang= trên địa chỉ thì cập nhật luôn
      if (hadLangParam && history.replaceState) { history.replaceState(history.state, '', target.toString()); }

      // Giữ lại những gì khách đang nhập (số suất, ghi chú, giỏ món) khi đổi ngôn ngữ
      var kept = {};   // Lưu tạm những gì khách đang nhập
      // Duyệt các ô trong form
      document.querySelectorAll('form input[name], form textarea[name], form select[name]').forEach(function (el) {
        if (el.type !== 'hidden') { kept[el.name] = el.value; }   // Lưu giá trị (trừ ô ẩn)
      });
      var search = document.getElementById('fnbSearch');   // Ô tìm kiếm
      var keptSearch = search ? search.value : '';   // Chữ đang tìm
      var wasDirty = dirty;   // Cờ chưa lưu
      var scrollY = window.scrollY;   // Vị trí cuộn
      var oldMain = document.querySelector('main#fnb-content');   // Vùng chính cũ
      var oldHeight = oldMain ? oldMain.offsetHeight : 0;   // Chiều cao cũ

      document.documentElement.lang = doc.documentElement.lang;   // Đổi lang của trang
      document.title = doc.title;   // Đổi tiêu đề tab
      I18N_REGIONS.forEach(function (selector) {   // Duyệt các vùng có chữ
        var current = document.querySelector(selector);   // Vùng hiện tại
        var next = doc.querySelector(selector);   // Vùng trong trang mới
        if (current && next) { current.replaceWith(document.importNode(next, true)); }   // Thay vùng
      });
      translateInPlace(doc, toggle);   // Đổi chữ ở các chỗ không thay (nút, chú thích ảnh)
      // Footer dùng chung (chữ tiếng Anh, i18n.js dịch) đổi theo ngôn ngữ mới
      syncSiteLang(lang);   // Ghi cookie ngôn ngữ
      if (window.GH_I18N && typeof window.GH_I18N.switchLanguage === 'function') {   // Có bộ dịch của Module 1 thì…
        try { window.GH_I18N.switchLanguage(lang); } catch (ignored) { /* footer giữ ngôn ngữ cũ */ }   // …dịch footer chung
      }

      // Giữ chiều cao phần giữa trong lúc chữ hiện lại để trang không co giãn dưới tay khách
      var newMain = document.querySelector('main#fnb-content');   // Vùng chính mới
      if (newMain && oldHeight) { newMain.style.minHeight = oldHeight + 'px'; }   // Giữ chiều cao cũ

      Object.keys(kept).forEach(function (name) {   // Trả lại giá trị khách đã nhập
        var el = document.querySelector('form [name="' + name + '"]');   // Ô cùng tên trong trang mới
        if (el && el.type !== 'hidden') { el.value = kept[name]; }   // Ghi lại giá trị
      });
      var newSearch = document.getElementById('fnbSearch');   // Ô tìm mới
      if (newSearch) { newSearch.value = keptSearch; }   // Ghi lại chữ tìm
      initPage();   // Khởi tạo lại trang
      dirty = wasDirty;   // Trả lại cờ chưa lưu
      applyFilter();   // Lọc lại món
      window.scrollTo(0, scrollY);   // Cuộn về chỗ cũ

      // Ép trình duyệt ghi nhận trạng thái "mờ" của phần mới rồi mới bỏ lớp → chữ hiện dần ra.
      // Dùng setTimeout thay vì requestAnimationFrame để vẫn chạy khi tab không vẽ khung hình.
      void document.body.offsetWidth;   // Ép trình duyệt ghi nhận trạng thái mờ
      setTimeout(function () {   // Sau 20 ms:
        window.scrollTo(0, scrollY);   // …cuộn về chỗ cũ
        document.body.classList.remove('is-translating');   // …bỏ is-translating → chữ hiện dần
      }, 20);
      setTimeout(function () {   // Sau 1,1 giây:
        if (newMain) { newMain.style.minHeight = ''; }   // …bỏ chiều cao cố định
        buildGallery();   // …dựng lại dây ảnh
        queueGallery();   // …hẹn hiện ảnh
      }, I18N_SETTLE_MS);
      busy = false;   // Hết bận
    }).catch(function (err) {   // Lỗi:
      // …ghi cảnh báo vào console
      if (window.console) { console.warn('fnb: language switch fell back to page load', err); }
      window.location.href = toggle.href;   // …chuyển trang theo cách thường (link ?lang=)
    });
  }

  // Những chỗ đứng yên nhưng có chữ: chỉ đổi chữ/thuộc tính, không thay phần tử
  function translateInPlace(doc, toggle) {   // Hàm đổi chữ ở các phần tử đứng yên
    var nextToggle = doc.querySelector('[data-lang-switch]');   // Nút EN/VIE trong trang mới
    if (nextToggle) {   // Có thì…
      toggle.setAttribute('href', nextToggle.getAttribute('href'));   // …cập nhật link
      toggle.setAttribute('title', nextToggle.getAttribute('title') || '');   // …cập nhật chú thích
    }
    var theme = document.querySelector('.fnb-theme');   // Nút đổi giao diện Sáng/Hoàng hôn
    var nextTheme = doc.querySelector('.fnb-theme');   // Bản mới
    // Cập nhật nhãn cho trình đọc màn hình
    if (theme && nextTheme) { theme.setAttribute('aria-label', nextTheme.getAttribute('aria-label') || ''); }
    document.querySelectorAll('[data-theme-set]').forEach(function (button) {   // Duyệt các nút chọn giao diện
      // Nút tương ứng trong trang mới
      var next = doc.querySelector('[data-theme-set="' + button.getAttribute('data-theme-set') + '"]');
      if (!next) { return; }   // Không có thì bỏ qua
      button.setAttribute('title', next.getAttribute('title') || '');   // Cập nhật chú thích
      button.setAttribute('aria-label', next.getAttribute('aria-label') || '');   // Cập nhật nhãn
    });
    // Chú thích dưới ảnh treo hai bên: ảnh giữ nguyên, chỉ đổi chữ
    var captions = {};   // Bảng tra: ảnh → chú thích mới
    // Duyệt ảnh trong kho ảnh của trang mới
    document.querySelectorAll('.fnb-gallery-pool img').forEach(function (img) {
      captions[img.getAttribute('data-src')] = img.getAttribute('alt');   // Lưu chú thích
    });
    document.querySelectorAll('.fnb-hang').forEach(function (hang) {   // Duyệt ảnh đang treo
      var img = hang.querySelector('img');   // Ảnh
      var caption = hang.querySelector('figcaption');   // Chú thích
      var next = img ? captions[img.getAttribute('src')] : null;   // Chú thích mới của ảnh này
      if (caption && next) { caption.textContent = next; }   // Ghi chú thích mới
    });
  }

  function cookiePath() {   // Hàm lấy đường dẫn gốc của web app cho cookie
    var link = document.querySelector('.fnb-logo');   // Logo (link về /dashboard)
    var href = link ? link.getAttribute('href') : '';   // Đường dẫn của logo
    var ctx = href ? href.replace(/\/dashboard$/, '') : '';   // Bỏ /dashboard ở cuối → còn context path
    return ctx || '/';   // Không có thì dùng /
  }

  // Kéo/vuốt nút EN/VIE: sang trái = EN, sang phải = VIE
  var drag = null;   // Trạng thái kéo nút EN/VIE
  document.addEventListener('pointerdown', function (event) {   // Bắt đầu nhấn
    var toggle = event.target.closest('[data-lang-switch]');   // Có phải nút EN/VIE không
    if (!toggle) { return; }   // Không thì bỏ qua
    drag = { el: toggle, x: event.clientX };   // Ghi vị trí bắt đầu
    delete toggle.dataset.dragged;   // Bỏ cờ vừa kéo
  });
  document.addEventListener('pointerup', function (event) {   // Thả tay
    if (!drag) { return; }   // Không đang kéo thì bỏ qua
    var dx = event.clientX - drag.x;   // Quãng kéo ngang
    var toggle = drag.el;   // Nút
    drag = null;   // Kết thúc kéo
    if (Math.abs(dx) > 8) {   // Kéo hơn 8px thì coi là vuốt:
      toggle.dataset.dragged = '1';   // …đánh dấu vừa kéo (để cú click ngay sau không đổi thêm lần nữa)
      setTimeout(function () { delete toggle.dataset.dragged; }, 50);   // …50 ms sau bỏ dấu
      var wantVi = dx > 0;   // …kéo sang phải = tiếng Việt
      // …khác ngôn ngữ hiện tại thì đổi
      if (wantVi !== toggle.classList.contains('is-vi')) { switchLanguage(wantVi ? 'vi' : 'en'); }
    }
  });
  // Không cho trình duyệt kéo-thả link (sẽ nuốt mất pointerup)
  document.addEventListener('dragstart', function (event) {   // Chặn kéo-thả link của trình duyệt
    // …khi kéo nút EN/VIE
    if (event.target.closest && event.target.closest('[data-lang-switch]')) { event.preventDefault(); }
  });
  document.addEventListener('pointercancel', function () { drag = null; });   // Bị huỷ thì bỏ trạng thái kéo

  document.addEventListener('keydown', function (event) {   // Phím trên nút EN/VIE
    var toggle = event.target.closest && event.target.closest('[data-lang-switch]');   // Đang ở nút EN/VIE?
    if (!toggle) { return; }   // Không thì bỏ qua
    // Phím → khi đang tiếng Anh: đổi sang tiếng Việt
    if (event.key === 'ArrowRight' && !toggle.classList.contains('is-vi')) { event.preventDefault(); switchLanguage('vi'); }
    // Phím ← khi đang tiếng Việt: đổi sang tiếng Anh
    if (event.key === 'ArrowLeft' && toggle.classList.contains('is-vi')) { event.preventDefault(); switchLanguage('en'); }
  });

  window.addEventListener('beforeunload', function (event) {   // Khi khách đóng tab / tải lại / gõ địa chỉ khác
    // Còn thay đổi chưa lưu → trình duyệt hiện hộp "Leave site?"
    if (dirty) { event.preventDefault(); event.returnValue = ''; }
  });

  // ------------------------------------------------------------ chuyển giữa Chọn món ⇄ Gọi thêm món tại chỗ
  // Không tải lại cả trang và không nhảy lên đầu: phần mở đầu + nội dung chính mờ dần đi rồi hiện dần
  // ra nội dung trang mới; header, nền sao, ảnh treo và footer đứng yên. Không JS → link chạy như thường.
  // Mẫu địa chỉ các trang khách của Module 4 (/fnb/alacarte, /fnb/meals, /fnb/meals/confirmation)
  var GUEST_PAGE = /\/fnb\/(alacarte|meals|meals\/confirmation)$/;
  var PAGE_FADE_OUT_MS = 400;   // Thời gian mờ đi khi chuyển trang: 0,4 giây

  function pageKind(path) {   // Hàm phân loại địa chỉ: trang gọi thêm hay trang chọn món
    // Kết thúc bằng /fnb/alacarte → 'alacarte', còn lại 'meals'
    return /\/fnb\/alacarte$/.test(path) ? 'alacarte' : 'meals';
  }

  function currentKind() {   // Hàm phân loại trang đang hiện
    var main = document.querySelector('main#fnb-content');   // Vùng chính
    // Có data-fnb-view (chỉ trang chọn món/xác nhận có) → 'meals'
    return main && main.hasAttribute('data-fnb-view') ? 'meals' : 'alacarte';
  }

// ChinhSuaMon-2 TabAmThuc-2 BuocChonMon-2 BuocXacNhan-2 BuocGoiThem-2 QuayLaiChonMon-2 ChonMon-2 SuaMon-2
//   GoiThemMon-2 QuayLaiAmThuc-2 BannerGoiThem-2 XemBuaDaXacNhan-2 DatMonBietThu-2 → dòng 1186
// Dòng này: bắt cú bấm link sang trang khách Module 4, chuyển trang tại chỗ
  document.addEventListener('click', function (event) {   // Bắt cú bấm link để chuyển trang Chọn món ⇄ Gọi thêm tại chỗ
    if (event.defaultPrevented || event.button !== 0   // Bỏ qua nếu đã bị xử lý, không phải chuột trái…
        // …hoặc đang giữ phím mở tab mới
        || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) { return; }
    var link = event.target.closest && event.target.closest('a[href]');   // Link được bấm
    if (!link || link.target === '_blank' || link.hasAttribute('download')   // Bỏ qua link mở tab mới, link tải file…
        || link.hasAttribute('data-lang-switch')) { return; }   // …và nút EN/VIE
    // Trình duyệt thiếu tính năng → chuyển trang bình thường
    if (!window.fetch || !window.DOMParser || !history.pushState) { return; }
    var url = new URL(link.href, location.href);   // Địa chỉ đầy đủ của link
    // Khác trang web hoặc không phải trang khách M4 → bỏ qua
    if (url.origin !== location.origin || !GUEST_PAGE.test(url.pathname)) { return; }
    if (!document.querySelector('main#fnb-content')) { return; }   // Trang hiện tại không có vùng chính → bỏ qua
    event.preventDefault();   // Chặn chuyển trang
    confirmLeave().then(function (ok) {   // Có thay đổi chưa lưu thì hỏi trước
      if (!ok) { return; }   // Khách chọn ở lại thì dừng
      discardChanges();   // Bỏ thay đổi
      goToGuestPage(url.href, {   // Chuyển trang tại chỗ
        // Bấm ở thanh bước thì giữ thanh bước đứng yên
        anchor: link.closest('.fnb-steps-bar') ? '.fnb-steps-bar' : null,
        reveal: !!link.closest('main#fnb-content')   // Bấm từ giữa trang thì sau đó cuộn lên đầu nội dung
      });
    });
  });

// ChinhSuaMon-3 TabAmThuc-3 BuocChonMon-3 BuocXacNhan-3 BuocGoiThem-3 QuayLaiChonMon-3 ChonMon-3 SuaMon-3
//   GoiThemMon-3 QuayLaiAmThuc-3 BannerGoiThem-3 XemBuaDaXacNhan-3 DatMonBietThu-3 → dòng 427
// Hàm goToGuestPage: tải trang mới ở nền rồi thay nội dung, không tải lại cả trang
  function goToGuestPage(url, options) {   // Hàm chuyển sang một trang khách của M4 mà không tải lại cả trang
    if (busy) { return; }   // Đang bận thì bỏ qua
    var opts = options || {};   // Tuỳ chọn
    busy = true;   // Đánh dấu bận
    var anchorEl = opts.anchor ? document.querySelector(opts.anchor) : null;   // Phần tử cần giữ đứng yên
    var anchorBefore = anchorEl ? anchorEl.getBoundingClientRect().top : null;   // Vị trí của nó
    var scrollY = window.scrollY;   // Vị trí cuộn
    document.body.classList.add('is-paging');   // Làm mờ nội dung (is-paging)

    // Tải trang mới ở nền, đồng thời chờ 0,4 giây
    Promise.all([fetchPage(url), wait(PAGE_FADE_OUT_MS)]).then(function (result) {
      var doc = result[0];   // Trang mới
      var nextMain = doc.querySelector('main#fnb-content');   // Vùng chính mới
      // Không phải trang khách M4 → tải lại cả trang
      if (!nextMain || !doc.body.classList.contains('fnb-guest')) { throw new Error('reload'); }
      var oldMain = document.querySelector('main#fnb-content');   // Vùng chính cũ
      var oldHeight = oldMain ? oldMain.offsetHeight : 0;   // Chiều cao cũ
      var finalUrl = doc.fnbUrl || url;   // Địa chỉ cuối cùng

      document.title = doc.title;   // Đổi tiêu đề tab
      // Thay đoạn mở đầu, vùng chính, khối chữ dịch
      ['.fnb-intro', 'main#fnb-content', '#fnb-text'].forEach(function (selector) {
        var current = document.querySelector(selector);   // Phần hiện tại
        var next = doc.querySelector(selector);   // Phần mới
        if (current && next) { current.replaceWith(document.importNode(next, true)); }   // Thay
      });
      translateInPlace(doc, document.querySelector('[data-lang-switch]'));   // Đổi chữ các chỗ đứng yên
      var newMain = document.querySelector('main#fnb-content');   // Vùng chính mới
      if (newMain && oldHeight) { newMain.style.minHeight = oldHeight + 'px'; }   // Giữ chiều cao cũ

      // Đổi URL (pushState)
      if (!opts.fromHistory) { history.pushState({ fnbDay: finalUrl, fnbPage: true }, '', finalUrl); }
      initPage();   // Khởi tạo lại trang
      applyFilter();   // Lọc lại món

      // Giữ chỗ đang nhìn: thanh bước (nếu bấm ở đó) đứng yên trên màn hình, nếu không thì giữ vị trí cuộn
      var anchorAfter = opts.anchor ? document.querySelector(opts.anchor) : null;   // Phần tử cần giữ trong trang mới
      if (anchorAfter && anchorBefore !== null) {   // Có thì…
        window.scrollBy(0, anchorAfter.getBoundingClientRect().top - anchorBefore);   // …cuộn bù để nó đứng yên
      } else {
        window.scrollTo(0, scrollY);   // Không thì giữ vị trí cuộn cũ
      }
      void document.body.offsetWidth;   // Ép trình duyệt ghi nhận
      setTimeout(function () {   // Sau 20 ms:
        document.body.classList.remove('is-paging');   // …bỏ lớp mờ
        // Bấm từ giữa trang (vd. banner "Gọi thêm món" cuối danh sách): cuộn êm lên đầu nội dung mới
        var steps = document.querySelector('.fnb-steps-bar');   // …thanh bước
        if (opts.reveal && steps) {   // …cần cuộn lên thì…
          var top = steps.getBoundingClientRect().top + window.scrollY - 160;   // …tính vị trí
          // …cuộn êm lên
          if (window.scrollY > top) { window.scrollTo({ top: Math.max(0, top), behavior: reduceMotion ? 'auto' : 'smooth' }); }
        }
      }, 20);
      setTimeout(function () {   // Sau 1,1 giây:
        if (newMain) { newMain.style.minHeight = ''; }   // …bỏ chiều cao cố định
        buildGallery();   // …dựng lại dây ảnh
        queueGallery();   // …hẹn hiện ảnh
      }, I18N_SETTLE_MS);
      busy = false;   // Hết bận
    }).catch(function () {   // Lỗi:
      window.location.href = url;   // …chuyển trang bình thường
    });
  }

  // Rời trang bằng link/nút của trang khi còn thay đổi chưa xác nhận: hỏi bằng hộp thoại của M4
  // (giữa màn hình, đúng giao diện Sáng/Hoàng hôn) thay cho hộp "Leave site?" của trình duyệt.
  // Hộp của trình duyệt chỉ còn hiện khi khách đóng tab, tải lại hoặc gõ địa chỉ khác,
  // vì trình duyệt không cho trang web thay hộp đó.
  document.addEventListener('click', function (event) {   // Bắt cú bấm link khác khi còn thay đổi chưa lưu
    if (!dirty || event.defaultPrevented || event.button !== 0   // Chỉ khi có thay đổi và là cú bấm chuột trái thường
        || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) { return; }   // …không giữ phím đặc biệt
    var link = event.target.closest && event.target.closest('a[href]');   // Link được bấm
    // Bỏ qua link tab mới, tải file
    if (!link || link.target === '_blank' || link.hasAttribute('download')) { return; }
    var href = link.getAttribute('href') || '';   // Đường dẫn của link
    if (href.charAt(0) === '#' || /^javascript:/i.test(href)) { return; }   // Bỏ qua link #… và javascript:
    var url = new URL(link.href, location.href);   // Địa chỉ đầy đủ
    if (url.origin !== location.origin) { return; }   // Khác trang web thì bỏ qua
    event.preventDefault();   // Chặn chuyển trang
    confirmLeave().then(function (ok) {   // Hỏi "Rời đi mà chưa xác nhận?"
      if (!ok) { return; }   // Khách ở lại thì dừng
      discardChanges();   // Bỏ thay đổi
      window.location.href = url.href;   // Chuyển trang
    });
  });

  // "Bỏ thay đổi": đưa mọi ô về đúng số server đã trả (số đã lưu) trước khi rời trang,
  // để bấm Back không thấy lại số chưa lưu.
  function discardChanges() {   // Hàm bỏ thay đổi: đưa mọi ô về giá trị server đã trả
    // reset() từng form trong vùng chính
    document.querySelectorAll('main#fnb-content form').forEach(function (form) { form.reset(); });
    dirty = false;   // Tắt cờ chưa lưu
  }

  // Bấm Back/Forward: trình duyệt có thể lấy lại nguyên trang cũ trong bộ nhớ (bfcache), kể cả số
  // chưa lưu và giỏ món. Khi đó tải lại để luôn hiện đúng dữ liệu đã lưu và trạng thái mới nhất.
  window.addEventListener('pageshow', function (event) {   // Khi trang hiện lại từ bộ nhớ của trình duyệt (bấm Back)
    if (event.persisted) { window.location.reload(); }   // …tải lại để có dữ liệu mới nhất
  });

  // Form ngoài phần chọn món (vd. Đăng xuất trên menu tài khoản): hỏi trước khi gửi
  document.addEventListener('submit', function (event) {   // Bắt mọi lần gửi form (giai đoạn bắt sớm)
    var form = event.target;   // Form
    // Không có thay đổi, hoặc form nằm trong vùng chính → bỏ qua
    if (!dirty || !form.closest || form.closest('main#fnb-content')) { return; }
    event.preventDefault();   // Chặn gửi
    event.stopPropagation();   // Chặn các xử lý khác
    confirmLeave().then(function (ok) {   // Hỏi trước
      if (!ok) { return; }   // Khách ở lại thì dừng
      dirty = false;   // Tắt cờ
      form.submit();   // Gửi form (vd. Đăng xuất)
    });
  }, true);

  /* Ảnh treo dây thừng hai bên lề: xáo ngẫu nhiên mỗi lần tải trang (đổi ngôn ngữ vẫn giữ thứ tự),
     dây dài ra theo thanh cuộn, tới đâu ảnh kẹp trên dây hiện ra tới đó. */
  var GALLERY_STEP = 400;     // khoảng cách giữa hai ảnh trên cùng một dây (px)
  var galleryOrder = null;    // thứ tự ảnh đã xáo cho lần tải trang này
  var galleryTicking = false;   // Cờ đã hẹn vẽ lại dây chưa

  function shuffled(n) {   // Hàm tạo dãy 0..n−1 đã xáo trộn ngẫu nhiên
    var a = [];   // Mảng
    for (var i = 0; i < n; i++) { a.push(i); }   // Điền 0..n−1
    for (var k = a.length - 1; k > 0; k--) {   // Thuật toán xáo Fisher–Yates
      var r = Math.floor(Math.random() * (k + 1));   // Chọn vị trí ngẫu nhiên
      var t = a[k]; a[k] = a[r]; a[r] = t;   // Hoán đổi
    }
    return a;   // Trả mảng đã xáo
  }

  /* [HIỆU ỨNG #1] DÂY THỪNG + KẸP GỖ + ẢNH POLAROID — DỰNG HAI DÂY ẢNH (từ khóa: dây kẹp, kẹp gỗ, ảnh treo dây)
   * Làm gì: tạo các thẻ <div class="fnb-hang"> (kẹp gỗ + khung ảnh) nối dọc hai dây bên lề trái/phải; ảnh xáo ngẫu
   *   nhiên mỗi lần vào trang, mỗi ảnh nghiêng ngẫu nhiên ±3,5° (biến --rot) và lệch ngang ±8px (--x).
   * Điều kiện: chỉ chạy khi hai khung .fnb-gallery đang hiện (CSS bật ở màn hình ≥ 1648px). Màn nhỏ hơn thì hàm thoát
   *   ngay (dòng kiểm tra display === 'none').
   * Nguồn ảnh: kho ảnh ẩn <div class="fnb-gallery-pool"> trong _guest-gallery.jspf (HTML đặt hai dây: dòng 59).
   * Khoảng cách giữa các ảnh: hằng GALLERY_STEP (400px); dây bên phải lệch nửa bước để ảnh hai bên so le.
   * Gọi lại khi: tải trang (load), đổi cỡ cửa sổ (resize), đổi ngày/tuần làm trang dài ra/ngắn lại (chỉ thêm/bớt ảnh,
   *   giữ ảnh cũ).
   * Giao diện/animation của kẹp, dây, ảnh: fnb.css — tìm ".fnb-rope" (dòng 1029), ".fnb-hang" (dòng 1047), keyframes
   *   fnb-swing (dòng 1140), fnb-sway (dòng 1056).
   */
  function buildGallery() {   // Hàm dựng hai dây ảnh hai bên lề (hiệu ứng #1)
    var pool = document.querySelector('.fnb-gallery-pool');   // Kho ảnh ẩn (_guest-gallery.jspf)
    var sides = document.querySelectorAll('.fnb-gallery');   // Hai khung dây trái/phải
    // Không có kho, thiếu khung, hoặc màn hình nhỏ (CSS ẩn khung) → dừng
    if (!pool || sides.length < 2 || getComputedStyle(sides[0]).display === 'none') { return; }
    var photos = pool.querySelectorAll('img');   // Các ảnh trong kho
    if (!photos.length) { return; }   // Không có ảnh thì dừng
    var nav = document.querySelector('.fnb-subnav') || document.querySelector('.fnb-topnav');   // Thanh menu
    var footer = document.querySelector('.profile-standard-footer, .fnb-footer');   // Footer
    // Điểm bắt đầu dây: dưới menu 34px
    var top = (nav ? nav.getBoundingClientRect().bottom + window.scrollY : 140) + 34;
    // Điểm cuối dây: trên footer 60px
    var bottom = (footer ? footer.getBoundingClientRect().top + window.scrollY : document.body.scrollHeight) - 60;
    var height = Math.max(0, bottom - top);   // Chiều dài dây
    var key = Math.round(height / 40) + ':' + photos.length;   // Khoá: chiều dài (làm tròn) + số ảnh
    if (sides[0].dataset.key === key) { return; }   // Không đổi so với lần trước thì không dựng lại

    // Chưa xáo (hoặc số ảnh đổi) thì xáo thứ tự
    if (!galleryOrder || galleryOrder.length !== photos.length) { galleryOrder = shuffled(photos.length); }
    // Giữ nguyên những ảnh đang treo (vị trí, độ nghiêng, ảnh nào) — chỉ thêm ảnh khi trang dài ra
    // và gỡ ảnh khi trang ngắn lại. Nhờ vậy đổi ngày/tuần không làm hai bên "tải lại".
    sides.forEach(function (side, s) {   // Duyệt 2 dây (s = 0 trái, 1 phải)
      side.dataset.key = key;   // Lưu khoá
      side.dataset.top = String(top);   // Lưu điểm bắt đầu
      side.style.top = top + 'px';   // Đặt vị trí trên của dây
      side.style.height = height + 'px';   // Đặt chiều dài dây
      var hangs = side.querySelectorAll('.fnb-hang');   // Các ảnh đang treo
      var count = 0;   // Số ảnh cần có
      for (var i = 0; ; i++) {   // Duyệt vị trí ảnh
        // Vị trí ảnh thứ i; dây phải lệch nửa bước để so le
        var y = 40 + i * GALLERY_STEP + (s === 1 ? GALLERY_STEP / 2 : 0);
        if (y + 300 > height) { break; }   // Hết chỗ thì dừng
        count++;   // Đếm
        if (hangs[i]) { continue; }   // Ảnh này đã treo thì giữ nguyên
        var photo = photos[galleryOrder[(i * 2 + s) % galleryOrder.length]];   // Chọn ảnh theo thứ tự đã xáo
        var hang = document.createElement('div');   // Tạo khung treo
        hang.className = 'fnb-hang';   // Class (fnb.css tạo kẹp, khung, hiệu ứng đung đưa)
        hang.dataset.y = String(y);   // Lưu vị trí
        hang.style.top = y + 'px';   // Đặt vị trí trên dây
        // Độ nghiêng ngẫu nhiên −3,5°..3,5°
        hang.style.setProperty('--rot', (Math.random() * 7 - 3.5).toFixed(1) + 'deg');
        // Lệch ngang ngẫu nhiên ±8px
        hang.style.setProperty('--x', 'calc(-50% + ' + Math.round(Math.random() * 16 - 8) + 'px)');
        // HTML: kẹp gỗ + khung ảnh polaroid + chú thích
        hang.innerHTML = '<span class="fnb-hang__peg"></span><figure class="fnb-hang__card"><img alt="" loading="lazy"><figcaption></figcaption></figure>';
        hang.querySelector('img').src = photo.getAttribute('data-src');   // Đặt ảnh
        hang.querySelector('figcaption').textContent = photo.getAttribute('alt');   // Đặt chú thích
        side.appendChild(hang);   // Treo lên dây
      }
      for (var k = count; k < hangs.length; k++) { hangs[k].remove(); }   // Gỡ ảnh thừa khi trang ngắn lại
      // Độ dài dây đã hiện không vượt chiều dài mới
      side.dataset.rope = String(Math.min(height, parseFloat(side.dataset.rope || '0')));
    });
    revealGallery();   // Cập nhật độ dài dây theo vị trí cuộn (hiệu ứng #2)
  }

  /* [HIỆU ỨNG #2] DÂY DÀI RA KHI CUỘN TRANG, ẢNH HIỆN TỚI ĐÂU ĐUNG ĐƯA TỚI ĐÓ (từ khóa: cuộn trang, dây dài ra, kẹp hiện dần)
   * Cách hoạt động: mỗi lần cuộn, tính reach = vị trí cuộn + 82% chiều cao màn hình − đỉnh của dây. rope = max(độ dài
   *   dây hiện có, min(chiều cao tối đa, reach)).
   * → Dây chỉ DÀI RA theo hướng cuộn xuống, KHÔNG co lại khi cuộn ngược lên (nhờ Math.max).
   * Gán độ dài vào biến CSS --fnb-rope; CSS .fnb-rope có transition height .45s nên dây kéo dài mượt (fnb.css
   *   dòng 1034).
   * Ảnh nào có vị trí y + 20 ≤ độ dài dây thì được gắn class is-in → CSS chạy animation fnb-swing (ảnh rơi xuống và
   *   lắc 1,6 giây) rồi fnb-sway (đung đưa nhẹ qua lại liên tục, 7 giây/lượt).
   * Vì vậy kéo màn hình xuống tới đâu thì dây dài tới đó và các ảnh trên đoạn dây mới thả xuống đung đưa.
   */
  function revealGallery() {   // Hàm kéo dài dây theo vị trí cuộn và thả ảnh xuống (hiệu ứng #2)
    galleryTicking = false;   // Bỏ cờ đã hẹn
    var sides = document.querySelectorAll('.fnb-gallery');   // Hai khung dây
    sides.forEach(function (side) {   // Duyệt từng dây
      if (!side.dataset.key) { return; }   // Dây chưa dựng thì bỏ qua
      var height = parseFloat(side.style.height) || 0;   // Chiều dài tối đa của dây
      // Điểm với tới = vị trí cuộn + 82% chiều cao màn hình − đỉnh dây
      var reach = window.scrollY + window.innerHeight * 0.82 - parseFloat(side.dataset.top || '0');
      // Độ dài dây: chỉ dài thêm, không co lại (Math.max)
      var rope = Math.max(parseFloat(side.dataset.rope || '0'), Math.min(height, Math.max(0, reach)));
      side.dataset.rope = String(rope);   // Lưu độ dài
      side.style.setProperty('--fnb-rope', rope + 'px');   // Gán biến CSS --fnb-rope → dây dài ra mượt
      side.querySelectorAll('.fnb-hang:not(.is-in)').forEach(function (hang) {   // Duyệt ảnh chưa hiện
        // Ảnh nằm trong đoạn dây đã hiện → thêm is-in (rơi xuống, đung đưa)
        if (parseFloat(hang.dataset.y) + 20 <= rope) { hang.classList.add('is-in'); }
      });
    });
  }

  /* [HIỆU ỨNG #2] CHỐNG GIẬT KHI CUỘN: gom nhiều lần cuộn thành 1 lần tính mỗi khung hình (requestAnimationFrame) rồi mới gọi revealGallery().
   */
  function queueGallery() {   // Hàm hẹn tính dây ở khung hình kế tiếp (gom nhiều lần cuộn)
    if (!galleryTicking) { galleryTicking = true; requestAnimationFrame(revealGallery); }   // Chưa hẹn thì hẹn
  }
  /* [HIỆU ỨNG #2] SỰ KIỆN CUỘN → gọi queueGallery(): đây là chỗ "kéo màn hình xuống thì dây và ảnh hiện thêm" bắt đầu chạy.
   */
  window.addEventListener('scroll', queueGallery, { passive: true });   // Mỗi lần cuộn → hẹn tính dây
  window.addEventListener('resize', function () { buildGallery(); queueGallery(); });   // Đổi cỡ cửa sổ → dựng lại dây
  // Tải xong trang (ảnh đã có kích thước) → dựng dây
  window.addEventListener('load', function () { buildGallery(); queueGallery(); });

  // Ghi trạng thái ban đầu vào lịch sử để nút Back hoạt động
  if (history.replaceState) { history.replaceState({ fnbDay: location.href }, '', location.href); }
  initPage();   // Khởi tạo trang lần đầu
})();   // Kết thúc hàm tự chạy chính

/*
 * Chế độ hiển thị trang khách Module 4: Sáng · Hoàng hôn.
 *  - Sáng: giao diện gốc. Hoàng hôn: nền tối ấm, dịu mắt buổi tối.
 *  - Khách chưa chọn lần nào: theo cài đặt Dark mode của thiết bị (tối → Hoàng hôn, sáng → Sáng).
 *  - Lưu trong localStorage "gh_theme"; _head.jspf đọc lại TRƯỚC khi vẽ trang nên không nháy màu.
 *  - Bắt sự kiện trên document để vẫn chạy sau khi đổi ngôn ngữ tại chỗ.
 */
(function () {   // Hàm tự chạy thứ hai: chế độ hiển thị (Sáng / Hoàng hôn)
  'use strict';   // Chế độ nghiêm ngặt

  var KEY = 'gh_theme';   // Tên khoá lưu chế độ trong localStorage
  var THEMES = ['light'];   // đã bỏ Dark mode: chỉ còn chế độ sáng
  var root = document.documentElement;   // Thẻ <html>
  // Cài đặt Dark mode của thiết bị
  var media = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : null;
  // Người dùng bật giảm chuyển động?
  var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var timer = null;   // Hẹn giờ gỡ hiệu ứng chuyển màu

  function saved() {   // Hàm đọc chế độ đã lưu
    try {
      var value = localStorage.getItem(KEY);   // Đọc localStorage
      return THEMES.indexOf(value) >= 0 ? value : null;   // Chỉ nhận giá trị hợp lệ
    } catch (e) {
      return null;   // Lỗi thì coi như chưa chọn
    }
  }

  function sync() {   // Hàm đồng bộ trạng thái các nút chọn chế độ
    var current = root.getAttribute('data-fnb-theme') || 'light';   // Chế độ hiện tại
    document.querySelectorAll('[data-theme-set]').forEach(function (button) {   // Duyệt các nút
      // Đánh dấu nút đang chọn
      button.setAttribute('aria-pressed', button.getAttribute('data-theme-set') === current ? 'true' : 'false');
    });
  }

  function apply(theme, animate) {   // Hàm áp dụng một chế độ
    if (animate && !reduce) {   // Có hiệu ứng thì…
      root.classList.add('fnb-theme-anim');   // …thêm class chuyển màu mượt
      clearTimeout(timer);   // …huỷ hẹn cũ
      timer = setTimeout(function () { root.classList.remove('fnb-theme-anim'); }, 850);   // …0,85 giây sau gỡ
    }
    root.setAttribute('data-fnb-theme', theme);   // Gắn data-fnb-theme lên <html> (CSS đổi màu theo thuộc tính này)
    if (root.classList.contains('fnb-guest-root')) {   // Trang khách thì…
      root.style.colorScheme = theme === 'dusk' ? 'dark' : 'light';  // thanh cuộn, ô chọn ngày… theo chế độ
    }
    sync();   // Đồng bộ nút
  }

  document.addEventListener('click', function (event) {   // Bấm nút chọn chế độ
    var button = event.target.closest && event.target.closest('[data-theme-set]');   // Nút có data-theme-set
    if (!button) {   // Không phải thì…
      return;   // …bỏ qua
    }
    var theme = button.getAttribute('data-theme-set');   // Chế độ của nút
    if (THEMES.indexOf(theme) < 0) {   // Không hợp lệ thì…
      return;   // …bỏ qua
    }
    try {
      localStorage.setItem(KEY, theme);   // Lưu lựa chọn
    } catch (e) {
      // Trình duyệt chặn bộ nhớ: vẫn đổi màu cho lần xem này
    }
    apply(theme, true);   // Áp dụng có hiệu ứng
  });

  // Chưa chọn lần nào thì đổi theo thiết bị khi khách bật/tắt Dark mode
  if (media) {   // Có cài đặt thiết bị thì…
    var onSystemChange = function () {   // …khi thiết bị đổi Dark mode:
      if (!saved()) {   // …khách chưa tự chọn thì…
        apply('light', true);   // …về chế độ sáng
      }
    };
    if (media.addEventListener) {   // Trình duyệt mới
      media.addEventListener('change', onSystemChange);   // …theo dõi thay đổi
    } else if (media.addListener) {   // Trình duyệt cũ
      media.addListener(onSystemChange);   // …theo dõi thay đổi
    }
  }

  if (window.MutationObserver) {   // Có MutationObserver thì…
    new MutationObserver(sync).observe(root, { childList: true });   // …khi <body> bị thay thì đồng bộ lại nút
  }
  sync();   // Đồng bộ lần đầu
})();   // Kết thúc hàm tự chạy thứ hai

/*
 * Nền trang khách theo chế độ hiển thị (một lớp cố định phủ cả màn hình, nằm sau mọi nội dung):
 *  - Hoàng hôn: sao lấp lánh thưa, vài ngôi sao 4 cánh vàng champagne.
 *  - Sáng: vài đốm nắng rất mờ.
 *  Tiết chế có chủ đích (như Aman): ảnh và nội dung là chính, nền chỉ gợi không khí.
 * Tạo sẵn mọi loại một lần theo diện tích màn hình; CSS chỉ hiện loại hợp với html[data-fnb-theme]
 * nên đổi chế độ là đổi ngay. Không bắt chuột; đứng yên nếu khách chọn "giảm chuyển động".
 */
(function () {   // Hàm tự chạy thứ ba: nền đốm nắng / sao lấp lánh (hiệu ứng #4)
  'use strict';   // Chế độ nghiêm ngặt

  // Hình ngôi sao 4 cánh (SVG)
  var SPARKLE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 1C12.8 8 16 11.2 23 12C16 12.8 12.8 16 12 23C11.2 16 8 12.8 1 12C8 11.2 11.2 8 12 1Z"/></svg>';
  // [loại, số lượng trên mỗi 100.000 px² màn hình]
  /* [HIỆU ỨNG #4] NỀN ĐỐM NẮNG / SAO LẤP LÁNH (từ khóa: bokeh, sao lấp lánh, đốm nắng)
   * JS tạo sẵn một lớp cố định .fnb-ambient phủ cả màn hình, sau nội dung; rải ngẫu nhiên: star (sao), sparkle (ngôi
   *   sao 4 cánh), bokeh (đốm nắng mờ). Số lượng tính theo diện tích màn hình (TYPES: số mỗi 100.000 px²).
   * Chuyển động nhấp nháy do CSS: fnb.css keyframes fnb-twinkle / fnb-sparkle / fnb-bokeh (dòng 1847). Mỗi chấm có
   *   thời gian (--d) và độ trễ (--delay) ngẫu nhiên nên không chớp cùng lúc.
   * Theo code hiện tại chế độ hiển thị chỉ còn 'light' (THEMES = ['light']), nên trên thực tế chủ yếu thấy đốm nắng
   *   mờ; sao lấp lánh thuộc chế độ Hoàng hôn (dusk) đã bỏ.
   */
  // Các loại chấm và mật độ (số chấm trên mỗi 100.000 px²)
  var TYPES = [['star', 4.5], ['sparkle', 0.3], ['bokeh', 0.5]];

  function rnd(min, max) {   // Hàm số ngẫu nhiên trong [min, max)
    return min + Math.random() * (max - min);   // Tính
  }

  function make(type) {   // Hàm tạo một chấm
    var el = document.createElement('span');   // Thẻ span
    var s = el.style;   // Kiểu
    var size = 3;   // Kích thước mặc định
    var duration = 6;   // Thời gian nhấp nháy mặc định
    el.className = 'fnb-amb fnb-amb--' + type;   // Class theo loại (fnb.css tạo kiểu)
    s.left = rnd(1, 99).toFixed(1) + '%';   // Vị trí ngang ngẫu nhiên
    s.top = rnd(0, 100).toFixed(2) + '%';   // Vị trí dọc ngẫu nhiên
    switch (type) {   // Theo loại:
      // Sao: nhỏ, nhấp nháy nhanh
      case 'star': size = Math.random() < 0.15 ? rnd(3.2, 4.4) : rnd(1.4, 2.8); duration = rnd(2.5, 6); break;
      // Sao 4 cánh: vừa, chèn hình SVG
      case 'sparkle': size = rnd(9, 18); duration = rnd(4, 8); el.innerHTML = SPARKLE; break;
      case 'bokeh': size = rnd(30, 90); duration = rnd(6, 12); break;   // Đốm nắng: to, chậm
      default: size = rnd(2.5, 5); duration = rnd(8, 14);   // Loại khác
    }
    s.width = size.toFixed(1) + 'px';   // Đặt chiều rộng
    s.height = size.toFixed(1) + 'px';   // Đặt chiều cao
    s.setProperty('--d', duration.toFixed(1) + 's');   // Thời gian nhấp nháy (biến CSS --d)
    // Độ trễ âm ngẫu nhiên để các chấm không nháy cùng lúc
    s.setProperty('--delay', (-rnd(0, duration)).toFixed(1) + 's');
    return el;   // Trả chấm
  }

  var builtFor = '';   // Kích thước màn hình đã dựng nền

  function build() {   // Hàm dựng lớp nền
    var body = document.body;   // Body
    if (!body || !body.classList.contains('fnb-guest')) {   // Không phải trang khách thì…
      return;   // …bỏ qua
    }
    var w = window.innerWidth;   // Chiều rộng màn hình
    var h = window.innerHeight;   // Chiều cao màn hình
    var key = Math.round(w / 100) + ':' + Math.round(h / 100);   // Khoá kích thước (làm tròn 100px)
    var layer = body.querySelector(':scope > .fnb-ambient');   // Lớp nền đã có
    if (layer && builtFor === key) {   // Đã dựng cho kích thước này thì…
      return;   // …thôi
    }
    builtFor = key;   // Ghi khoá
    if (!layer) {   // Chưa có lớp thì…
      layer = document.createElement('div');   // …tạo div
      layer.className = 'fnb-ambient';   // …class
      layer.setAttribute('aria-hidden', 'true');   // …trình đọc màn hình bỏ qua
      body.insertBefore(layer, body.firstChild);   // …chèn vào đầu body
    }
    layer.textContent = '';   // Xoá chấm cũ
    var area = (w * h) / 100000;   // Diện tích theo đơn vị 100.000 px²
    var frag = document.createDocumentFragment();   // Gom chấm vào fragment rồi gắn một lần (nhanh hơn)
    TYPES.forEach(function (entry) {   // Duyệt từng loại
      var count = Math.max(1, Math.round(area * entry[1]));   // Số chấm = diện tích × mật độ
      for (var i = 0; i < count; i++) {   // Tạo từng chấm
        frag.appendChild(make(entry[0]));   // …thêm vào fragment
      }
    });
    layer.appendChild(frag);   // Gắn vào lớp nền
  }

  var resizeTimer = null;   // Hẹn giờ dựng lại
  window.addEventListener('resize', function () {   // Khi đổi cỡ cửa sổ
    clearTimeout(resizeTimer);   // …huỷ hẹn cũ
    resizeTimer = setTimeout(build, 300);   // …0,3 giây sau dựng lại
  });
  // Đổi ngôn ngữ thay cả <body> → dựng lại lớp nền cho body mới
  if (window.MutationObserver) {   // Có MutationObserver thì…
    // …khi <body> bị thay thì dựng lại nền
    new MutationObserver(function () { builtFor = ''; build(); }).observe(document.documentElement, { childList: true });
  }
  build();   // Dựng lần đầu
})();   // Kết thúc hàm tự chạy thứ ba
