/*
 * Bước thông tin khách UC07: mở hộp thoại điều kiện giá khi khách bấm liên kết trong dòng xác nhận.
 */
(function () {
    'use strict';

    var dialog = document.getElementById('salesConditions');
    if (!dialog || typeof dialog.showModal !== 'function') { return; }

    document.querySelectorAll('[data-open-dialog]').forEach(function (link) {
        link.addEventListener('click', function (event) {
            event.preventDefault();
            dialog.showModal();
            dialog.querySelector('.booking-dialog-body').scrollTop = 0;
        });
    });
    dialog.querySelectorAll('[data-close-dialog]').forEach(function (button) {
        button.addEventListener('click', function () { dialog.close(); });
    });
    // Cho phép đóng hộp thoại khi khách bấm vùng nền mờ bên ngoài nội dung.
    dialog.addEventListener('click', function (event) {
        if (event.target === dialog) { dialog.close(); }
    });
})();
