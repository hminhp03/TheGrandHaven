/*
 * Bộ chọn khoảng ngày hai tháng, dùng chung ở thanh tìm kiếm trang chủ và các bước chọn lưu trú của UC07.
 *
 * StayCalendar({
 *   pop: vùng div rỗng sẽ chứa giao diện lịch
 *   openers: các nút bật/tắt lịch
 *   checkIn, checkOut: input ẩn lưu ngày theo yyyy-mm-dd
 *   min, max: ngày nhận phòng sớm nhất/muộn nhất được chọn; mặc định hôm nay đến hôm nay + 365 ngày
 *   maxNights: số đêm tối đa, mặc định 30
 *   availText: hàm tùy chọn trả về dòng thông tin tình trạng chỗ
 *   submitOnApply: form tùy chọn được gửi khi bấm Áp dụng
 *   onChange: hàm tùy chọn nhận ngày nhận/trả phòng dạng Date (checkOut có thể null)
 * })
 */
(function () {
    'use strict';

    var MONTHS_EN = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
    var MONTHS_VI = ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6', 'Tháng 7', 'Tháng 8', 'Tháng 9', 'Tháng 10', 'Tháng 11', 'Tháng 12'];
    var DOW_EN = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    var DOW_VI = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];

    function isVi() {
        return (document.documentElement.lang || (document.body && document.body.getAttribute('data-lang')) || '').toLowerCase().startsWith('vi');
    }

    // Phân tích ngày theo giờ địa phương để tránh dịch ngày do chuyển đổi múi giờ UTC.
    function pad(n) { return n < 10 ? '0' + n : String(n); }
    function parse(v) { var p = v.split('-'); return new Date(+p[0], +p[1] - 1, +p[2]); }
    function iso(d) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); }
    function addDays(d, n) { return new Date(d.getFullYear(), d.getMonth(), d.getDate() + n); }
    function startOfMonth(d) { return new Date(d.getFullYear(), d.getMonth(), 1); }

    window.StayCalendar = function (cfg) {
        var pop = cfg.pop;
        var inEl = cfg.checkIn;
        var outEl = cfg.checkOut;
        var maxNights = cfg.maxNights || 30;
        var today = new Date();
        today = new Date(today.getFullYear(), today.getMonth(), today.getDate());
        var min = cfg.min ? parse(cfg.min) : today;
        var max = cfg.max ? parse(cfg.max) : addDays(min, 365);
        var ci = inEl.value ? parse(inEl.value) : null;
        var co = ci && outEl.value ? parse(outEl.value) : null;
        if (co && co <= ci) { co = null; }
        var view = startOfMonth(ci || min);

        pop.innerHTML =
            (cfg.availText ? '<p class="bk-sb-avail"></p>' : '') +
            '<div class="bk-cal-wrap">' +
            '<button type="button" class="bk-cal-nav bk-cal-prev" aria-label="Previous month">&#8249;</button>' +
            '<div class="bk-cal-months"></div>' +
            '<button type="button" class="bk-cal-nav bk-cal-next" aria-label="Next month">&#8250;</button>' +
            '</div>' +
            '<div class="bk-sb-foot"><span class="bk-cal-note"></span>' +
            '<button type="button" class="bk-sb-apply">Apply</button></div>';
        var availEl = pop.querySelector('.bk-sb-avail');
        var monthsBox = pop.querySelector('.bk-cal-months');
        var prevBtn = pop.querySelector('.bk-cal-prev');
        var nextBtn = pop.querySelector('.bk-cal-next');
        var noteEl = pop.querySelector('.bk-cal-note');
        var applyBtn = pop.querySelector('.bk-sb-apply');

        // Dựng lưới một tháng, đánh dấu ngày bắt đầu/kết thúc và khóa ngày ngoài giới hạn.
        function monthHtml(first) {
            var months = isVi() ? MONTHS_VI : MONTHS_EN;
            var dows = isVi() ? DOW_VI : DOW_EN;
            var html = '<div class="bk-cal-month"><h3>' + months[first.getMonth()] + ' ' + first.getFullYear() + '</h3><div class="bk-cal-grid">';
            dows.forEach(function (n) { html += '<span class="bk-cal-dow">' + n + '</span>'; });
            var lead = (first.getDay() + 6) % 7;
            for (var i = 0; i < lead; i++) { html += '<span></span>'; }
            var days = new Date(first.getFullYear(), first.getMonth() + 1, 0).getDate();
            for (var d = 1; d <= days; d++) {
                var day = new Date(first.getFullYear(), first.getMonth(), d);
                var off = day < min || day > max || (ci && !co && day > addDays(ci, maxNights));
                var cls = 'bk-cal-day';
                if (off) { cls += ' is-off'; }
                if (ci && day.getTime() === ci.getTime()) { cls += ' is-start'; }
                if (co && day.getTime() === co.getTime()) { cls += ' is-end'; }
                if (ci && co && day > ci && day < co) { cls += ' is-range'; }
                html += '<button type="button" class="' + cls + '" data-date="' + iso(day) + '"' + (off ? ' disabled' : '') + '>' + d + '</button>';
            }
            return html + '</div></div>';
        }

        // Vẽ hai tháng cạnh nhau và đồng bộ nhãn, nút điều hướng, ghi chú thời lượng.
        function paint() {
            var months = isVi() ? MONTHS_VI : MONTHS_EN;
            var next = new Date(view.getFullYear(), view.getMonth() + 1, 1);
            monthsBox.innerHTML = monthHtml(view) + monthHtml(next);
            prevBtn.disabled = view <= startOfMonth(min);
            nextBtn.disabled = next >= startOfMonth(max);
            applyBtn.textContent = isVi() ? 'Áp dụng' : 'Apply';
            prevBtn.setAttribute('aria-label', isVi() ? 'Tháng trước' : 'Previous month');
            nextBtn.setAttribute('aria-label', isVi() ? 'Tháng sau' : 'Next month');
            if (availEl) { availEl.textContent = cfg.availText(); }
            noteEl.textContent = ci
                ? (isVi()
                    ? 'Lưu trú tối đa ' + maxNights + ' đêm từ ' + ci.getDate() + ' ' + months[ci.getMonth()] + ', ' + ci.getFullYear()
                    : maxNights + ' nights maximum stay from ' + months[ci.getMonth()] + ' ' + ci.getDate() + ', ' + ci.getFullYear())
                : (isVi() ? 'Lưu trú tối đa ' + maxNights + ' đêm' : maxNights + ' nights maximum stay');
            applyBtn.disabled = !co;
        }

        // Khi đổi ngôn ngữ, dựng lại nhãn lịch nhưng giữ nguyên ngày khách đã chọn.
        document.addEventListener('gh:langchange', function () {
            paint();
        });

        // Ghi lựa chọn vào input ẩn để form gửi yyyy-mm-dd và thông báo cho màn hình sử dụng lịch.
        function changed() {
            inEl.value = ci ? iso(ci) : '';
            outEl.value = co ? iso(co) : '';
            if (cfg.onChange) { cfg.onChange(ci, co); }
            paint();
        }

        // Đóng popover đồng thời cập nhật aria-expanded cho mọi nút mở lịch.
        function close() {
            pop.hidden = true;
            cfg.openers.forEach(function (b) { b.setAttribute('aria-expanded', 'false'); });
        }
        // Canh popover theo nút bấm và giới hạn vị trí để lịch không tràn khỏi khung chứa.
        function place(opener) {
            var room = pop.parentNode.clientWidth - pop.offsetWidth;
            pop.style.left = Math.max(0, Math.min(opener.offsetLeft, room)) + 'px';
        }
        // Trước khi mở, cho màn hình gọi callback chuẩn bị dữ liệu rồi hiển thị đúng tháng nhận phòng.
        function open(opener) {
            if (cfg.beforeOpen) { cfg.beforeOpen(); }
            if (ci) { view = startOfMonth(ci); }
            pop.hidden = false;
            cfg.openers.forEach(function (b) { b.setAttribute('aria-expanded', b === opener ? 'true' : 'false'); });
            paint();
            place(opener);
        }

        cfg.openers.forEach(function (btn) {
            btn.addEventListener('click', function () {
                if (pop.hidden) { open(btn); } else { close(); }
            });
        });
        document.addEventListener('click', function (e) {
            // Click ngoài lịch và các nút mở sẽ đóng popover; click bên trong thì giữ nguyên.
            if (pop.hidden) { return; }
            var path = e.composedPath();
            if (path.indexOf(pop) >= 0) { return; }
            for (var i = 0; i < cfg.openers.length; i++) {
                if (path.indexOf(cfg.openers[i]) >= 0) { return; }
            }
            close();
        });
        document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { close(); } });

        monthsBox.addEventListener('click', function (e) {
            // Lần chọn đầu là ngày nhận phòng; lần tiếp theo chọn trả phòng hoặc bắt đầu khoảng mới.
            var btn = e.target.closest('[data-date]');
            if (!btn || btn.disabled) { return; }
            var day = parse(btn.dataset.date);
            if (ci && !co && day > ci) {
                co = day;
            } else if (ci && !co && day.getTime() === ci.getTime()) {
                return;
            } else {
                ci = day;
                co = null;
            }
            changed();
        });
        prevBtn.addEventListener('click', function () { view = new Date(view.getFullYear(), view.getMonth() - 1, 1); paint(); });
        nextBtn.addEventListener('click', function () { view = new Date(view.getFullYear(), view.getMonth() + 1, 1); paint(); });
        applyBtn.addEventListener('click', function () {
            // Áp dụng lựa chọn bằng cách đóng lịch và gửi form nếu cấu hình yêu cầu.
            close();
            if (cfg.submitOnApply) {
                if (cfg.submitOnApply.requestSubmit) { cfg.submitOnApply.requestSubmit(); } else { cfg.submitOnApply.submit(); }
            }
        });

        if (cfg.onChange) { cfg.onChange(ci, co); }

        return {
            close: close,
            refresh: paint,
            hasRange: function () { return !!(ci && co); },
            open: function () { open(cfg.openers[0]); }
        };
    };
})();
