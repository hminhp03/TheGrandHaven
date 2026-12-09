# Module 5 — chạy và kiểm tra

Luồng hiện tại: lễ tân tra cứu `roomBookingId` → xem các dòng phí → điều chỉnh khi cần → xác nhận/chốt hóa đơn → xác nhận thu/hoàn tiền hoặc chuyển VNPay → biên nhận. Folio phải được Module 2 tạo khi check-in. Xem hóa đơn không tạo hoặc chốt folio.

## Phân quyền

- Receptionist: hóa đơn, điều chỉnh, chốt và quyết toán.
- Guest: review cho booking của chính tài khoản đang đăng nhập; không lấy guest ID từ form.
- Admin: doanh thu và báo cáo.
- Tất cả URL alias đi qua cùng filter. Các POST từ giao diện phải có CSRF token của session. Các JSP checkout không được truy cập trực tiếp.
- Service kiểm tra lại account đang active và role bằng SQL. Các truy vấn review lọc ownership theo `account_id`.

## Phương thức thanh toán

- Cash: lễ tân xác nhận đã thực thu/hoàn tiền.
- Credit Card: dùng POS ngoài hệ thống; lễ tân phải nhập mã giao dịch POS đã thành công.
- Bank Transfer: lễ tân phải kiểm tra tiền đã đến tài khoản và nhập mã giao dịch ngân hàng.
- VNPay: chuyển sang gateway và lưu `Pending`. Chỉ IPN có chữ ký hợp lệ, đúng merchant, reference, số tiền và trạng thái thành công mới được đóng folio. Return URL trình duyệt không ghi nhận thanh toán.
- Số dư bằng 0 vẫn được đóng sổ. Số dư âm là hoàn tiền thừa: nhập xác nhận Cash/POS/Bank Transfer sau khi thực sự hoàn tiền, hệ thống ghi `Refund` với số tiền dương.
- Nếu có payment đang `Pending` hoặc `Pending Reconciliation`, hệ thống chặn thu lần hai. Không tự chuyển payment sang Failed chỉ vì trình duyệt chưa quay lại hoặc chưa nhận IPN.
- Giao dịch đã được gateway thu nhưng không còn đủ điều kiện checkout được giữ ở `Pending Reconciliation`; phòng vẫn đang lưu trú. IPN hợp lệ lặp lại có thể hoàn tất khi các điều kiện nghiệp vụ đã được xử lý. Cần tra soát trên VNPay nếu không có kết quả cuối cùng.

## Cấu hình runtime

Không ghi secret vào source hoặc gửi secret vào chat. Đặt các biến môi trường trước khi khởi động Tomcat:

| Biến | Ý nghĩa |
| --- | --- |
| `VNPAY_TMN_CODE` | Mã merchant sandbox |
| `VNPAY_HASH_SECRET` | Secret được VNPay cấp |
| `VNPAY_RETURN_URL` | URL public kết thúc bằng `/TheGrandHeaven/payments/vnpay/return` (sửa context theo deployment thực tế) |
| `VNPAY_PAYMENT_URL` | Tùy chọn; mặc định `https://sandbox.vnpayment.vn/paymentv2/vpcpay.html` |
| `GH_PUBLIC_BASE_URL` | URL public của ứng dụng, gồm context, dùng cho link review trong email |
| `SMTP_USERNAME`, `SMTP_PASSWORD` | Cấu hình gửi email theo EmailUtil hiện có |
| `GH_REVIEW_BLOCKED_WORDS` | Tùy chọn: danh sách từ cấm, phân cách bằng dấu phẩy; thay thế danh sách mặc định |

Đăng ký IPN với VNPay: `https://<public-host>/<context>/payments/vnpay/ipn`. IPN cần truy cập được từ VNPay, không thể chỉ là localhost. Khi chưa có cấu hình, VNPay báo chưa sẵn sàng và không tạo payment thành công giả.

Tham chiếu giao thức: [VNPay PAY 2.1.0](https://sandbox.vnpayment.vn/apis/docs/thanh-toan-pay/pay.html). Chưa kiểm thử một giao dịch qua ngân hàng sandbox thật; cần cấu hình merchant và public IPN để kiểm tra bước đó.

Email là best effort sau commit; lỗi SMTP không hoàn tác thanh toán. Khi chưa cấu hình SMTP/public URL, vẫn checkout được và không gửi email.

## Báo cáo

- Doanh thu chỉ từ snapshot của folio `Paid`, ghi nhận theo `check_out_actual`. Có lọc khoảng ngày, biểu đồ tháng và bảng chi tiết bộ phận. Thanh toán theo phương thức là số tiền hoàn tất trừ Refund của các folio Paid trong kỳ.
- Occupancy đếm từng villa-night, cắt theo ranh giới tháng, không tính đúp các kỳ lưu trú trùng nhau; loại đêm OOO khỏi inventory khả dụng. Ngày checkout không phải đêm lưu trú. Phòng đang lưu trú dùng số đêm đã qua theo ngày hiện tại.
- Utilization = phút trị liệu `Completed` / phút trong `therapist_schedule` có `is_available=1`. Lịch không được chồng nhau để tổng thời gian khả dụng có ý nghĩa.
- Excel `.xlsx` có Summary, Villa Occupancy, Therapist Utilization; dữ liệu số là numeric cells, nội dung người dùng là text cells.

## Kiểm thử

Từ thư mục project:

```powershell
./test/run-module5-tests.ps1 -JavaHome 'D:/JAVA/JDK17'
./test/run-module5-tests.ps1 -JavaHome 'D:/JAVA/JDK17' -SqlServer
```

Suite hồi quy chạy độc lập bằng JDK 17, không cần JUnit/Maven. Các test SQL dùng cấu hình `GH_DB_URL`, `GH_DB_USER`, `GH_DB_PASSWORD` của DbContext, hoặc cấu hình dev mặc định. Test transaction tạo fixture riêng trong một outer transaction, giữ các commit của Service trong transaction kiểm thử và rollback toàn bộ fixture/audit ở cuối. Không dùng kết quả này để tuyên bố đã kiểm thử durability hoặc concurrency qua nhiều kết nối.

Đã kiểm tra trong phiên sửa ngày 16/10/2026:

- Compile Java với JDK 17.
- Suite regression: phân quyền/CSRF, số tiền sai, folio sai, pending orders, chốt hóa đơn, thanh toán lặp, tiền cọc/Point of Use/Refund, rollback, chữ ký và trạng thái IPN.
- SQL Server thật: truy vấn revenue/occupancy/utilization; quyết toán, rollback khi cập nhật villa bị lỗi, đọc receipt Paid, review hết hạn, ownership và review trùng. Mọi fixture được rollback.
- Jasper/Tomcat 10.1: compile cả 5 JSP checkout.
- openpyxl: đọc độc lập workbook, xác nhận 3 sheet, tiếng Việt, XML escaping, dữ liệu numeric và frozen header.

Các mã BR trong technical spec M5 chưa đồng nhất với UC gốc. Phần review 30 ngày được triển khai theo yêu cầu technical spec, không tự đổi mã BR hoặc sửa spec.
