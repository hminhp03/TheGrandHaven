// --------------------------------------------------------------------------
// ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
// --------------------------------------------------------------------------
//
// [M5 1 - LUỒNG CHÍNH]
//
// ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
// FILE: web/assets/js/checkout-reception.js
// VAI TRÒ: JavaScript browser thay đổi giao diện; submit/điều hướng mới gửi HTTP.
//
// [M5 3 - GIẢI THÍCH CODE]
//
// CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
// BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.
//
// [M5 4 - FILE VÀ HÀM MỞ TIẾP]
//
// CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
// dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.
//
// --------------------------------------------------------------------------
/* View: Module 5, UC21–UC25. Presentation and keyboard interaction only. */
(window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || []).push({
    phrases: {
        'Revenue dashboard': 'Bảng điều khiển doanh thu',
        'Monthly reports & Excel': 'Báo cáo tháng & Excel',
        'Checkout & Invoice': 'Trả phòng & Hóa đơn',
        'Review charges, confirm the balance and complete the guest departure.': 'Kiểm tra chi phí, xác nhận số dư và hoàn tất trả phòng cho khách.',
        'Room booking ID': 'Mã phòng đặt',
        'Look up invoice': 'Tra cứu hóa đơn',
        'Use the room booking ID from the guest stay, not the GH booking code.': 'Dùng mã phòng đặt của lượt lưu trú, không nhập mã đặt phòng GH.',
        'Your next checkout starts here': 'Bắt đầu trả phòng cho khách',
        'Enter a room booking ID above to review the folio and prepare the final invoice.': 'Nhập mã phòng đặt ở trên để xem hồ sơ chi phí và chuẩn bị hóa đơn cuối kỳ.',
        'Review the folio': 'Kiểm tra hồ sơ chi phí',
        'Check the stay, extra services and payments already received.': 'Đối chiếu lưu trú, dịch vụ phát sinh và các khoản đã thanh toán.',
        'Confirm the balance': 'Chốt số dư hóa đơn',
        'Complete outstanding services, then confirm the invoice with the guest.': 'Hoàn tất các dịch vụ đang chờ rồi xác nhận hóa đơn với khách.',
        'Complete departure': 'Hoàn tất trả phòng',
        'Settle the remaining balance and hand the villa over to housekeeping.': 'Quyết toán số dư còn lại và bàn giao villa cho bộ phận buồng phòng.',
        'Departure complete': 'Đã hoàn tất trả phòng',
        'Review the receipt or return to your reception workspace.': 'Xem lại hóa đơn hoặc quay về không gian lễ tân.',
        'Credit Card / ATM (VNPAY)': 'Thẻ tín dụng / ATM nội địa (VNPAY)',
        'Bank transfer': 'Chuyển khoản ngân hàng',
        'Verify the transfer details and confirm only after the funds arrive.': 'Đối chiếu thông tin và chỉ xác nhận sau khi tiền đã vào tài khoản.',
        'Transfer details': 'Thông tin chuyển khoản',
        'Scan to transfer': 'Quét mã để chuyển khoản'
    }
});
(function () {
    'use strict';
    var modal = document.getElementById('paymentModal');
    if (!modal) return;
    var trigger = null;
    var previousOverflow = '';
    var focusable = 'button, a[href], input:not([type="hidden"]), select, textarea, [tabindex="0"]';
    // --------------------------------------------------------------------------
    // [M5 1 - LUỒNG CHÍNH]
    //
    // Em đổi trạng thái hiển thị để mở hộp chọn phương thức thanh toán. Đây là hàm được onclick của
    // nút Quyết toán & Trả phòng tại invoice.jsp gọi.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // Chỉ phần tử modal được chọn và câu lệnh cập nhật hiển thị trong hàm ngay bên dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // Mở web/views/checkout/invoice.jsp.
    // Ctrl+F tìm Xác nhận thu tiền / chuyển VNPay để thấy nút submit của hộp.
    // Sau khi khách chọn phương thức và bấm xác nhận, mở ProcessPaymentServlet.java → doPost().
    //
    // --------------------------------------------------------------------------
    window.openPaymentModal = function () {
        trigger = document.activeElement;
        previousOverflow = document.body.style.overflow;
        modal.style.display = 'flex';
        modal.setAttribute('aria-hidden', 'false');
        document.body.style.overflow = 'hidden';
        var method = modal.querySelector('select');
        if (method) method.focus();
    };
    // --------------------------------------------------------------------------
    // [M5 1 - LUỒNG CHÍNH]
    //
    // Em đổi trạng thái hiển thị để đóng hộp thanh toán. Nút Hủy, nút đóng, thao tác ngoài hộp hoặc
    // Escape đi theo các lệnh gọi trong file này.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // Chỉ phần tử modal được chọn và câu lệnh cập nhật hiển thị trong hàm ngay bên dưới.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // Mở web/views/checkout/invoice.jsp.
    // Ctrl+F tìm Xác nhận thu tiền / chuyển VNPay để thấy nút submit của hộp.
    // Sau khi khách chọn phương thức và bấm xác nhận, mở ProcessPaymentServlet.java → doPost().
    //
    // --------------------------------------------------------------------------
    window.closePaymentModal = function () {
        modal.style.display = 'none';
        modal.setAttribute('aria-hidden', 'true');
        document.body.style.overflow = previousOverflow;
        if (trigger) trigger.focus();
    };
    modal.addEventListener('click', function (event) {
        if (event.target === modal) window.closePaymentModal();
    });
    modal.addEventListener('keydown', function (event) {
        if (event.key === 'Escape') window.closePaymentModal();
        if (event.key !== 'Tab') return;
        var controls = Array.prototype.filter.call(modal.querySelectorAll(focusable), function (node) {
            return !node.disabled && node.getClientRects().length > 0;
        });
        var first = controls[0];
        var last = controls[controls.length - 1];
        if (event.shiftKey && document.activeElement === first) {
            event.preventDefault();
            last.focus();
        } else if (!event.shiftKey && document.activeElement === last) {
            event.preventDefault();
            first.focus();
        }
    });
})();
