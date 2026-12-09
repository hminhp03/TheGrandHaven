/*
 * Điều khiển giao diện thanh toán UC07: đổi giữa VNPay và chuyển khoản, đồng thời cập nhật số tiền phải trả.
 * Thông tin thẻ chỉ được nhập trên trang do VNPay lưu trữ.
 */
(function () {
    'use strict';

    var form = document.getElementById('paymentForm');
    if (!form) { return; }

    var total = parseFloat(form.dataset.total);
    var deposit = parseFloat(form.dataset.deposit);
    var panels = form.querySelectorAll('.bkp-panel');
    var button = document.getElementById('payButton');

    function money(value) {
        // Định dạng số tiền VND theo quy ước hiển thị không có phần thập phân.
        return Math.round(value).toLocaleString('en-US') + ' VNĐ';
    }
    function checked(name) {
        var el = form.querySelector('input[name="' + name + '"]:checked');
        return el ? el.value : null;
    }

    function refresh() {
        // Đồng bộ số tiền, số dư, panel phương thức và trạng thái lựa chọn sau mỗi lần đổi radio.
        var full = checked('option') === 'FULL';
        var now = full ? total : deposit;
        document.getElementById('payNow').textContent = money(now);
        document.getElementById('sidePayNow').textContent = money(now);
        document.getElementById('sideBalance').textContent = money(total - now);

        var method = checked('method');
        panels.forEach(function (panel) { panel.hidden = panel.dataset.panel !== method; });
        button.textContent = method === 'BANK_TRANSFER' ? 'SHOW QR CODE' : 'CONTINUE TO VNPAY';
        form.querySelectorAll('.bkp-tab, .bkp-choice').forEach(function (label) {
            var input = label.querySelector('input');
            label.classList.toggle('is-selected', input.checked);
        });
    }

    form.addEventListener('change', refresh);

    form.addEventListener('submit', function () {
        // Khóa nút khi gửi để hạn chế khách tạo nhiều yêu cầu thanh toán do bấm liên tục.
        var method = checked('method');
        button.disabled = true;
        button.textContent = method === 'BANK_TRANSFER' ? 'CREATING QR CODE...' : 'REDIRECTING TO VNPAY...';
    });

    refresh();
})();
