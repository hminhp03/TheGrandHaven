# Hướng dẫn làm tay 3 test case còn "chưa xác nhận"

Dùng cho: **PROF-FLOW-03** (phần tự động cần tài khoản riêng), **BKG-FLOW-04** (VNPay sandbox) và **CHK-FLOW-04** (chốt hóa đơn, thanh toán, trả phòng).
BKG-FLOW-04 và CHK-FLOW-04 đi qua cổng thanh toán và kết thúc lưu trú nên không tự động hóa; người kiểm thử tự nhập thẻ thử của VNPay sandbox, Playwright không nhập dữ liệu thẻ.
Chụp ảnh từng bước, lưu vào `05-Development/test-report/manual/` theo tên `<mã test>-<số bước>.png`.

## A. PROF-FLOW-03: hồ sơ sức khỏe (tự động, cần một tài khoản riêng)

Test thêm, xóa từng mục và xóa toàn bộ hồ sơ sức khỏe của một tài khoản khách, nên KHÔNG dùng tài khoản của Lily.

Điều kiện của tài khoản: là tài khoản khách đã xác minh email, không có đặt phòng đang chờ hoặc đang lưu trú (nếu có thì thao tác xóa toàn bộ bị chặn, EF05-1).
Tạo tài khoản ở `/auth/register` (phải tích đồng ý Điều khoản và Chính sách riêng tư), xác minh email, đăng nhập thử một lần.

Chạy: `run-system-test.ps1 -AllowWrites` sẽ hỏi "Email tài khoản test hồ sơ sức khỏe". Nhập email và mật khẩu của tài khoản đó (Enter để bỏ qua).
Test kiểm: không tích đồng ý thì không lưu; tích đồng ý thì lưu và hiện ra; xóa một mục thì các mục khác còn; xóa toàn bộ với mật khẩu sai thì không xóa, mật khẩu đúng thì xóa hết (đây cũng là cách rút đồng ý: hệ thống ghi một bản ghi đồng ý = false).
Phần mã hóa ghi chú và quyền đọc của Therapist không kiểm được qua giao diện web, ghi rõ trong ghi chú test.

## B. BKG-FLOW-04: thanh toán thẻ qua VNPay sandbox

Chuẩn bị: ứng dụng đang ở chế độ VNPay sandbox (các khóa sandbox đã cấu hình); thẻ thử và OTP lấy trên trang sandbox hoặc tài liệu VNPay.

1. Đăng nhập Lily, mở `/booking/new`, chọn biệt thự, ngày ở và số khách, nhập thông tin khách. Chụp ảnh trang tóm tắt.
2. Ở bước thanh toán (`/booking/payment`) chọn thanh toán thẻ/VNPay, bấm thanh toán. Hệ thống chuyển sang trang VNPay sandbox. Chụp ảnh (thấy địa chỉ sandbox.vnpayment.vn).
3. Chọn ngân hàng thử, nhập thẻ thử và OTP của sandbox. Chụp ảnh sau khi thanh toán xong.
4. Hệ thống quay về `/booking/vnpay/return`, rồi chuyển tới trang xác nhận. Kiểm: booking ở trạng thái đã xác nhận và đã thanh toán trong `/my-bookings`; số tiền khớp. Chụp ảnh.
5. Ca thất bại: lặp lại từ bước 1 nhưng ở trang VNPay bấm hủy giao dịch. Kiểm: booking KHÔNG ở trạng thái đã xác nhận, không bị tính tiền; có thể thanh toán lại. Chụp ảnh.
6. (Tùy chọn, bảo mật) Ở một lần quay về, sửa một ký tự của `vnp_SecureHash` trên URL rồi tải lại. Kỳ vọng: hệ thống từ chối chữ ký sai, booking không đổi trạng thái.

Đạt khi: bước 4 đạt, bước 5 đạt (và bước 6 nếu làm).

## C. CHK-FLOW-04: chốt hóa đơn, thanh toán, trả phòng, villa Dirty, đánh giá

Làm sau cùng, vì bước trả phòng kết thúc lưu trú (sau đó Lily chỉ còn lưu trú còn lại và test tự động dùng lưu trú đó).
Lưu trú dùng: GH-000035 (V-105) của Lily, hoặc một lưu trú mới nếu muốn giữ GH-000035.

1. Đăng nhập Lễ tân (`robert@staff.com`), mở hóa đơn: `/reception/checkout/invoice?roomBookingId=35`. Kiểm hóa đơn gộp đủ phí spa, F&B, minibar, giặt là. Chụp ảnh.
2. Quy tắc BR-02: nếu còn đơn F&B chưa giao hoặc chưa thanh toán, hoặc buổi spa chưa hoàn tất, nút chốt hóa đơn bị thay bằng "Bị chặn bởi đơn chưa hoàn tất". Chụp ảnh đây là bằng chứng BR-02.
3. Dọn các đơn đó: Bếp (`marco@staff.com`, `/fnb/chef/dashboard`) đánh dấu các đơn là đã giao (hoặc khách hủy bữa trước giờ chốt); Lễ tân xử lý buổi spa ở `/spa/reception/stay?roomBookingId=35`. Tải lại hóa đơn: nút "Xác nhận hóa đơn với khách & chốt số dư" xuất hiện. Chụp ảnh.
4. Bấm chốt hóa đơn. Kiểm trạng thái "ĐÃ CHỐT SỔ (FINALIZED)". Chụp ảnh.
5. Thanh toán số dư: VNPay sandbox (như mục B bước 2 đến 3) hoặc VietQR sandbox (xem `test/SEPAY-LOCAL-SETUP.md`). Chụp ảnh.
6. Bấm "Hoàn tất trả phòng". Kiểm: hóa đơn Paid, lưu trú chuyển sang đã trả phòng. Chụp ảnh.
7. Villa V-105 chuyển Dirty: kiểm ở bảng buồng phòng của Lễ tân hoặc Housekeeper. Chụp ảnh.
8. Đăng nhập Lily, gửi đánh giá lưu trú ở `/guest/reviews/new` (hoặc liên kết đánh giá trong hóa đơn/lịch trình). Kiểm đánh giá được ghi nhận. Chụp ảnh.

Đạt khi: các bước 3 đến 8 đạt (bước 2 là bằng chứng bổ sung cho BR-02).

## D. Ghi kết quả vào báo cáo

Tạo (hoặc sửa) `05-Development/test-report/playwright/results/manual-results.json`. Chỉ ghi mục đã làm xong, đúng sự thật:

```json
{
  "BKG-FLOW-04": {
    "status": "Passed",
    "date": "12/11/2026",
    "tester": "Trường",
    "notes": ["Thanh toán thẻ qua VNPay sandbox thành công; hủy giao dịch thì booking không được xác nhận."],
    "evidence": ["Booking GH-0000xx: Confirmed, Paid", "Hủy tại VNPay: booking giữ nguyên trạng thái chờ"],
    "screenshots": ["manual/BKG-FLOW-04-1.png", "manual/BKG-FLOW-04-4.png"]
  }
}
```

`status` là `Passed` hoặc `Failed` (nếu bước nào lỗi, ghi rõ bước và hiện tượng trong `notes`). Sau đó chạy `node apply-manual-results.js` (script `run-system-test.ps1` tự chạy bước này), rồi sinh lại báo cáo HTML và Report5.
Kết quả làm tay chỉ áp dụng cho test case đang "Pending" ở lần chạy tự động; nếu test tự động đã có kết quả Passed/Failed thì giữ kết quả tự động.
