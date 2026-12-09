# System test (Playwright) - The Grand Haven, Module 1-6

Bộ system test (function test) chạy bằng giao diện thật qua Playwright + Chromium. Test case nằm trong
`GrandHaven_System_Tests.xlsx` (cùng thư mục với README này) (theo mẫu `Report5_System_Tests.xlsx`: sheet Cover / Test Cases / Test Statistics và mỗi
module một sheet). **Mã test case trong Excel (ví dụ `M2-FLOW-04`, `M1-NEG-03`) chính là phần đầu tên test trong script**,
nên kết quả được nạp ngược vào Excel tự động.

| File spec | Module | Test case |
|---|---|---|
| `01-m1-account.spec.ts` | M1 tài khoản, quyền, hồ sơ sức khỏe | M1-FLOW-01..06, M1-NEG-01..04 |
| `02-m2-booking.spec.ts` | M2 đặt phòng, lễ tân, check-in, bảng villa | M2-FLOW-01..06, M2-NEG-01..03 (**tạo "lưu trú đang ở" cho các module sau**) |
| `03-m3-spa.spec.ts` | M3 spa | M3-FLOW-01..05, M3-NEG-01..02 |
| `04-m4-fnb.spec.ts` | M4 ăn uống, bếp | M4-FLOW-01..04, M4-NEG-01..02 |
| `05-m1-companions.spec.ts` | M1 hồ sơ sức khỏe khách đi cùng | M1-FLOW-07 |
| `06-m6-housekeeping.spec.ts` | M6 minibar, giặt là, bảo trì, skip, quyền | M6-FLOW-01,03..07, M6-NEG-01..02 |
| `07-m5-checkout.spec.ts` | M5 hóa đơn, thanh toán, đánh giá, doanh thu | M5-FLOW-01..05, M5-NEG-01 |
| `08-m6-cleaning.spec.ts` | M6 dọn villa sau checkout | M6-FLOW-02 |

Các file chạy **tuần tự, một worker** (đánh số 01..08). Trạng thái dùng chung (booking, mã stay, villa, mã đơn ăn...) lưu ở
`.state/state.json`; test nào thiếu điều kiện trước thì được bỏ qua và ghi **Pending** (kèm lý do) thay vì báo lỗi.

## Chuẩn bị

1. Ứng dụng chạy trên Tomcat, database tạo từ `03-Design/Database/resort.sql` (README của project có hướng dẫn). Các tài khoản demo
   (`lily/alex/jane@guest.com`, `robert/elena/marco/nina/sarah/david/admin@staff.com`) dùng mật khẩu seed `Staff@123`.
2. Node.js 18+, rồi trong thư mục này:

```powershell
npm install
npx playwright install chromium
```

## Chạy

```powershell
npm test                       # toàn bộ (48 test case)
npm run test:headed            # xem trình duyệt chạy
npx playwright test tests/02-m2-booking.spec.ts   # một module (module sau cần stay của M2)
npx playwright show-report     # báo cáo HTML chi tiết (ảnh chụp + trace khi lỗi)
```

Biến môi trường (đều có mặc định):

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `GH_BASE_URL` | `http://localhost:8080/TheGrandHeaven_Old` | URL gốc có context path |
| `GH_PASSWORD` | `Staff@123` | mật khẩu tài khoản demo |
| `GH_TEST_ID_NUMBER` | `079090123456` | số CCCD giả dùng khi khai báo cư trú của stay thử |
| `GH_DB_HOST`, `GH_DB_PORT`, `GH_DB_USER`, `GH_DB_PASSWORD`, `GH_DB_NAME` | (không có) | tùy chọn: cho phép M1-FLOW-01 đánh dấu tài khoản mới đã xác minh (OTP gửi qua e-mail nên test không đọc được). Thiếu thì test này là **Pending** |

## Nạp kết quả vào Excel

```powershell
pip install openpyxl
python tools/fill_results.py --round 1 --tester "Trường"      # đọc results/results.json, ghi vào GrandHaven_System_Tests.xlsx
```

Mỗi lần chạy lại, dùng `--round 2` / `--round 3` để điền vào các cột Round 2 / Round 3. Mở Excel để các công thức thống kê và biểu đồ
tự tính lại. Test case dạng bảng sub-case (`NEG`) chỉ **Passed** khi mọi sub-case (`.A`, `.B`...) đều qua.

## Lưu ý quan trọng

- **Script được viết từ việc đọc mã JSP/servlet, chưa chạy được trên ứng dụng thật** (môi trường viết không có SQL Server/Tomcat). Lần chạy
  đầu chắc chắn cần chỉnh một số selector/câu chữ; sửa trong file spec tương ứng. Kết quả Round 1 trong Excel đang là `Pending`.
- Test tạo dữ liệu thật trong database (booking walk-in, hồ sơ sức khỏe của `jane@guest.com`, nhân viên `*@gh-systest.local`, báo hỏng...).
  Chạy trên database dev, không chạy trên dữ liệu nộp/demo cuối.
- Thanh toán online (VNPay/VietQR) không được mô phỏng: nếu hóa đơn còn số dư cần cổng thanh toán, `M5-FLOW-03` ghi **Pending**; hãy tất toán
  thủ công rồi chạy lại `07`/`08`. Test **không** nhập thẻ/tài khoản ngân hàng.
- Các NEG kiểm tra "bị chặn" chấp nhận cả 401/403/404 lẫn chuyển hướng khỏi trang yêu cầu.
