/** UC07: chỉ hiển thị trạng thái VietQR do server xác minh; trình duyệt không tự xác nhận đã nhận tiền. */
(function () {
    'use strict';

    var page = document.getElementById('vietQrPayment');
    if (!page) { return; }
    var status = document.getElementById('vietQrStatus');
    var help = document.getElementById('vietQrHelp');
    var checkButton = document.getElementById('vietQrCheck');
    var loginLink = document.getElementById('vietQrLogin');
    var context = document.body.dataset.ctx || '';
    var reference = page.dataset.reference;
    var timer;
    var controller;
    var inFlight = false;
    var stopped = false;
    var state = 'pending';
    var started = Date.now();
    var messages = {
        pending: ['Đang chờ ngân hàng xác nhận giao dịch...', 'Waiting for bank confirmation...'],
        checking: ['Đang kiểm tra giao dịch...', 'Checking payment...'],
        delayed: ['Chưa nhận được xác nhận từ ngân hàng.', 'Bank confirmation has not arrived yet.'],
        error: ['Chưa thể kiểm tra giao dịch. Hệ thống sẽ thử lại.', 'Unable to check payment. We will retry.'],
        login: ['Phiên đăng nhập đã hết hạn hoặc không có quyền xem giao dịch.', 'Your session expired or cannot access this payment.'],
        missing: ['Không tìm thấy giao dịch thuộc tài khoản hiện tại.', 'This payment was not found for your account.'],
        completed: ['Đã nhận được thanh toán. Đang mở xác nhận đặt phòng...', 'Payment received. Opening your booking confirmation...']
    };

    function render() {
        // Cập nhật thông báo theo ngôn ngữ và trạng thái, đồng thời khóa nút khi đang gọi API.
        var english = !/^vi/i.test(document.body.dataset.lang || document.documentElement.lang || 'vi');
        status.textContent = messages[state][english ? 1 : 0];
        help.textContent = english
            ? 'This page updates after bank confirmation. Do not pay again. If the bank shows a successful transfer but this page keeps waiting, contact reception with your transfer reference.'
            : 'Trang tự cập nhật sau khi ngân hàng xác nhận. Không thanh toán lại. Nếu đã chuyển thành công nhưng vẫn chờ, hãy liên hệ lễ tân kèm mã chuyển khoản.';
        checkButton.textContent = english ? 'Check again' : 'Kiểm tra lại';
        loginLink.textContent = english ? 'Sign in again' : 'Đăng nhập lại';
        loginLink.hidden = state !== 'login';
        checkButton.disabled = inFlight || state === 'completed';
    }

    async function checkPayment() {
        // Chặn yêu cầu đồng thời hoặc yêu cầu đã bị dừng khi trang ẩn/đóng.
        if (inFlight || stopped) { return; }
        window.clearTimeout(timer);
        inFlight = true;
        state = 'checking';
        render();
        controller = new AbortController();
        var timeout = window.setTimeout(function () { controller.abort(); }, 10000);
        try {
            // Chỉ hỏi server trạng thái theo mã tham chiếu; cookie cùng origin xác thực phiên Guest.
            var response = await window.fetch(context + '/my-bookings/vietqr-status?reference=' + encodeURIComponent(reference), {
                credentials: 'same-origin', cache: 'no-store',
                headers: { Accept: 'application/json' }, signal: controller.signal
            });
            if (response.redirected || response.status === 401 || response.status === 403) {
                // Phiên hết hạn hoặc sai quyền: dừng polling và gợi ý khách đăng nhập lại.
                state = 'login';
                stopped = true;
            } else if (response.status === 404) {
                // Mã giao dịch không thuộc tài khoản hiện tại hoặc không còn tồn tại.
                state = 'missing';
                stopped = true;
            } else if (!response.ok || !(response.headers.get('Content-Type') || '').includes('application/json')) {
                state = 'error';
            } else {
                var result = await response.json();
                // Chỉ điều hướng khi server xác nhận hoàn tất và trả danh sách booking ID hợp lệ.
                if (result.status === 'completed' && Array.isArray(result.bookingIds)
                        && result.bookingIds.length > 0
                        && result.bookingIds.every(function (id) { return Number.isSafeInteger(id) && id > 0; })) {
                    state = 'completed';
                    stopped = true;
                    render();
                    window.location.assign(context + '/booking/confirmation?ids=' + result.bookingIds.join(','));
                } else if (result.status === 'pending') {
                    state = Date.now() - started > 60000 ? 'delayed' : 'pending';
                } else {
                    state = 'error';
                }
            }
        } catch (error) {
            if (!stopped) { state = 'error'; }
        } finally {
            window.clearTimeout(timeout);
            inFlight = false;
            render();
            if (!stopped) {
                // Poll chậm hơn khi tab nền để giảm yêu cầu không cần thiết.
                timer = window.setTimeout(checkPayment, document.hidden ? 15000 : 5000);
            }
        }
    }

    checkButton.addEventListener('click', function () {
        if (state === 'completed') { return; }
        stopped = false;
        checkPayment();
    });
    document.addEventListener('gh:langchange', render);
    document.addEventListener('visibilitychange', function () {
        // Kiểm tra ngay khi khách quay lại tab đang hiển thị.
        if (!document.hidden) { checkPayment(); }
    });
    window.addEventListener('pagehide', function () {
        // Hủy timer và request đang chạy khi rời trang để tránh polling nền.
        stopped = true;
        window.clearTimeout(timer);
        if (controller) { controller.abort(); }
    });
    window.addEventListener('pageshow', function (event) {
        if (event.persisted) { stopped = false; checkPayment(); }
    });
    if (reference) { checkPayment(); }
    else { state = 'missing'; stopped = true; render(); }
})();
