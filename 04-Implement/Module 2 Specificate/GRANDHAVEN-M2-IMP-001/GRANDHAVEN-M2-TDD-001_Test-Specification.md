# Module 2 — Retreat Package & Accommodation Booking
# Test Specification — GRANDHAVEN-M2-TDD-001

| Thuộc tính | Giá trị |
|---|---|
| Document ID | GRANDHAVEN-M2-TDD-001 |
| Phiên bản | 2.0 — đối chiếu implementation hiện tại (as-built) |
| Ngày cập nhật | 2026-11-10 |
| Baseline | `05-Development/TheGrandHeaven` working tree, HEAD `a14feafa`; `03-Design/Database/resort.sql` (46 bảng) |
| Phạm vi | UC06–UC10 và các include / luồng bổ sung của Module 2 (thanh toán lúc đặt, walk-in, danh sách chờ, no-show, hủy booking, job villa buổi sáng); điểm giao tiếp với M3/M4/M5/M6 |
| Tài liệu kỹ thuật | [GRANDHAVEN-M2-IMP-001_Technical-Specification.md](GRANDHAVEN-M2-IMP-001_Technical-Specification.md) — mọi "§" trong tài liệu này trỏ về file đó, trừ khi ghi khác |
| Chuẩn tham chiếu | ISO/IEC/IEEE 29119-3:2021 (cấu trúc tài liệu); không tuyên bố đã đạt chứng nhận nào |
| Trạng thái | Chờ review. **Chưa có JUnit riêng cho Module 2**; phần lớn ca dưới đây là *kế hoạch* (xem nhãn bằng chứng ở §1.1). Review / DPO sign-off: chưa ký |

## Changelog

> **Policy 4.4 — Immutable History.** Các ca của bản 1.0 không bị xoá lặng lẽ: §9 ghi rõ từng mã cũ được giữ, thay hay bỏ và vì sao.

| Ngày | Phiên bản | Người thực hiện | Nội dung |
|---|---|---|---|
| 2026-10-06 | 1.0 | Phan Hải Minh | Khởi tạo: 22 ca unit (`TC-UNIT-001…022`), 12 ca integration (`TC-INT-001…012`), 8 ca E2E/security (`TC-E2E-001…008`) cho thiết kế 1.0 (đặt theo nhóm, mã booking ngẫu nhiên, cọc 15′, khoá villa, `BF-NEW`, migration M2-MIG-001) |
| 2026-11-10 | 2.0 | Đối chiếu as-built | Viết lại theo `GRANDHAVEN-M2-IMP-001` v2.0: bỏ ca dựa trên hành vi không còn tồn tại (promo, hold 15′, khoá villa, mã booking ngẫu nhiên, `BF-NEW`, migration, email); thêm ca cho hành vi thực tế (hold 30′, `booking_payment`, VNPay/VietQR, villa gán lúc check-in, waitlist, no-show, hủy booking, khai báo chi tiết, reveal/lookup). Thêm kiểm kê bằng chứng thực có (Playwright `02-m2-booking.spec.ts`, báo cáo system test 09/11, JUnit gián tiếp). Ca nào chưa viết ghi rõ là *kế hoạch* |

---

## 1. Cơ sở và quy ước

Nguồn requirement, schema và convention: các link ở §1 của Technical Specification (`AGENTS.md` §9). Module 2 **không** có Business Rule riêng ngoài **BR-03** (phân quyền), **BR-06** (khai báo lưu trú, mã hoá giấy tờ), **BR-07** (folio mở lúc check-in), **BR-09 / Data BR #14** (villa bảo trì), **BR-11 / Data BR #11** (villa sẵn sàng khi check-in), Data BR #8, #15, #16. Không tự đặt mã UC/BR mới.

Project root: `05-Development/TheGrandHeaven`. Các mã `TC-M2-…` dưới đây là **mã đặc tả**, không nhất thiết trùng tên `@Test`. Dữ liệu test **SYNTHETIC**: số CCCD/hộ chiếu trong fixture là số giả; không dùng dữ liệu thật.

### 1.1. Phân loại bằng chứng

| Nhãn | Ý nghĩa |
|---|---|
| **Có coverage source** | Có test tự động trong repo thực sự gọi hành vi này; chưa có nghĩa là đã chạy lại trên baseline ghi ở đầu tài liệu |
| **Đã chạy (thủ công, 09/11)** | Có trong `05-Development/test-report/system-test-report.html` ngày 09/11/2026 (chạy thủ công bằng trình duyệt trên app thật, không phải Playwright) |
| **Kế hoạch** | Chưa có automation; oracle bên dưới là *kỳ vọng theo code hiện tại*, **không** gắn PASS |
| **Gap** | Hành vi mong đợi (theo UC Spec / bản 1.0) mà code chưa thực hiện — ghi actual và target riêng (xem Technical Spec §13) |

Bản 1.0 đánh dấu mọi ca ở trạng thái "Red → Green" mà không có bằng chứng thực thi; bản này **bỏ** bảng Red-Green-Refactor đó. Không có dữ liệu lịch sử để khẳng định từng ca được viết trước implementation hay đã qua Red Gate.

---

## 2. Phạm vi, môi trường và dữ liệu

### 2.1. Cấp độ kiểm thử

| Cấp | Công cụ | Cần DB | Hiện trạng |
|---|---|---|---|
| Unit — lớp thuần | JUnit 5.6.0 (jar trong `test/lib`, plain `javac`; không có Mockito) | Không | **Chưa có** cho Module 2 (xem §3.3) |
| Component — service với DAO giả | JUnit 5 + inject DAO giả bằng reflection (mẫu: `MasterDataAvailabilityTest.inject`, `ItineraryServiceImplTest`) | Không | Chỉ `ItineraryServiceImpl` |
| Integration — SQL Server | JUnit 5 + JDBC trên database **bản sao** | Có | Chưa có |
| E2E / system | Playwright (`05-Development/system-test`) | Có (app chạy thật) | **Có** — 18 ca M2 (§3.1) |
| Thủ công / quan sát | Trình duyệt, SSMS | Có | Báo cáo 09/11 (§3.2) |

Service tạo DAO bằng `new` trong field (ADR-001 chấp nhận, không có DI), nên unit test service cần inject bằng reflection hoặc kiểm thử qua DB thật; đừng viết test yêu cầu constructor mà code không có.

### 2.2. Entry criteria

- Database tạo từ `resort.sql` **bản sao** (xem cảnh báo dưới), `sqlcmd -I -b -f 65001`. `-I` bắt buộc (index có filter).
- Tomcat 10.1+, Java 17; biến `GH_DB_URL/USER/PASSWORD`, `AES_SECRET_KEY` (để test mã hoá có kết quả ổn định), `VNPAY_*` (dummy là đủ cho test không đi qua cổng), `VIETQR_*` (nếu thiếu, thanh toán VietQR trả 400 "Thiếu hoặc sai cấu hình VIETQR_BANK_CODE" — đã quan sát ở ST-M2-07).
- `resort.sql` **`DROP` database `TheGrandHaven`** mỗi lần chạy: với test integration dùng bản sao đã đổi tên database, ví dụ `sed 's/TheGrandHaven/TGH_test/g' resort.sql > resort_test.sql`, và trỏ `GH_DB_URL` vào `databaseName=TGH_test`. **Không** chạy trên database có dữ liệu cần giữ.
- `resort.sql` **không seed booking / folio / payment**: mọi fixture booking phải do test tạo (qua walk-in của lễ tân hoặc `INSERT` có kiểm soát).

### 2.3. Fixture tham chiếu

| Dữ liệu | Giá trị | Ghi chú |
|---|---|---|
| Khách | `lily@guest.com`, `jane@guest.com`, `alex@guest.com` | Mật khẩu seed của dự án (Playwright dùng `GH_PASSWORD`, mặc định `Staff@123`; README system-test) |
| Lễ tân | `robert@staff.com` | Receptionist |
| Admin | `admin@staff.com` | Được vào `/reception/*` |
| Housekeeper | `elena@staff.com` | Chỉ để kiểm tra bị chặn khỏi `/reception/*` |
| Loại villa / gói | 6 loại, 14 villa, 18 gói, 43 dòng `package_villa_rate` (seed) | Số villa ít → dễ thử hết suất |
| Giấy tờ giả | `GH_TEST_ID_NUMBER` = `079090123456` (CCCD 12 số) | Playwright |
| Thuế / phí | `pricing_rule`: `TAX` 10%, `SERVICE_CHARGE` 5% | Giá hiển thị đã gồm hai khoản |

---

## 3. Kiểm kê bằng chứng hiện có

### 3.1. Playwright — `05-Development/system-test/tests/02-m2-booking.spec.ts`

Chạy tuần tự (một worker); `M2-FLOW-03/04/05` truyền `bookingId`/`roomBookingId` sang các module sau qua `.state/state.json`. Nhãn: **Có coverage source** (chưa có kết quả chạy lại gắn với baseline này).

| Mã Playwright | Hành vi kiểm tra | Yêu cầu |
|---|---|---|
| `M2-FLOW-01` | Khách vãng lai mở `/packages`, vào chi tiết gói; `/villas`, vào chi tiết villa | UC06 |
| `M2-FLOW-02` | Khách `lily` chọn ngày (+40 ngày, 2 đêm), chọn phòng, điền summary (tick điều khoản), tới `/booking/payment` (có đếm ngược giữ chỗ, hai lựa chọn `DEPOSIT`/`FULL`, chọn `BANK_TRANSFER` hiện hướng dẫn chuyển khoản); sang `/my-bookings`, hủy booking `Pending` (tick xác nhận + gõ e-mail) và thấy trạng thái đã hủy | UC07, UC10 |
| `M2-FLOW-03` | Lễ tân tạo walk-in (Cash) cho `jane`, 2 tên khách; ngăn kéo check-in hiện đúng khách | UC08 AF08-1 |
| `M2-FLOW-04` | Lễ tân khai báo đủ khách, gán villa `Clean`, check-in; phía khách lấy `roomBookingId` cho M3–M6 | UC08, BR-06, BR-11 |
| `M2-FLOW-05` | Khách đã check-in thấy lưu trú trong My Bookings và Itinerary | UC10 |
| `M2-FLOW-06` | Lễ tân lọc bảng villa (`hk=`), đổi housekeeping `Clean → Dirty` rồi trả lại | UC09 |
| `M2-NEG-01.A` | Ngày trả ≤ ngày nhận: không có phòng nào được đề xuất | UC07 |
| `M2-NEG-01.B` | Ngày nhận ở quá khứ: không có phòng nào | UC07 |
| `M2-NEG-01.C` | Summary không tick điều khoản: không sang `/booking/payment` | UC07 |
| `M2-NEG-01.D` | Summary với e-mail sai: không sang `/booking/payment` | UC07 |
| `M2-NEG-01.E` | Mở trang thanh toán của booking người khác: bị chặn / không hiện nút trả | UC07, BR-03 (IDOR) |
| `M2-NEG-02` | Check-in khi thiếu tờ khai bị từ chối (form khai báo vẫn bắt buộc, khách chưa vào `Checked-In`); dọn bằng no-show | UC08, BR-06 |
| `M2-NEG-03.A…D` | Walk-in bị từ chối: e-mail khách không tồn tại / số đêm 0 / không chọn gói / tên khách trống | UC08 AF08-1 |

> `M2-FLOW-03` chỉ tạo walk-in bằng **Cash**; chưa có ca tự động cho Bank Transfer / Credit Card tại quầy, thu số dư, danh sách chờ, no-show đúng giờ, `reveal`, `lookup`, bảng khách đến theo `readiness`, dashboard, sổ booking, job buổi sáng.

### 3.2. Báo cáo system test thủ công 09/11/2026

`05-Development/test-report/system-test-report.html` — Module 2: **10 ca, 7 đạt, 0 lỗi, 1 "cần hỏi", 2 chưa chạy được**. Môi trường: Tomcat + SQL Server của chủ máy, context `/TheGrandHaven/`.

| Mã báo cáo | Nội dung | Kết quả |
|---|---|---|
| `ST-M2-01` | `/booking/rooms` theo ngày + villa → 200, 6 mức giá / gói, lọc và sắp xếp | Đạt |
| `ST-M2-02` | `checkIn=2020-01-01` → 409 "Check-in date cannot be in the past" (chưa thử riêng trả < nhận) | Đạt |
| `ST-M2-03` | 3, 5, 6 người lớn vào villa 2 khách → 409; 0 người lớn + 3 trẻ → 400; villa/gói không tồn tại → 404; tham số lỗi → 400 | Đạt |
| `ST-M2-04` | Form thông tin khách: thiếu điều khoản / e-mail sai / thiếu tên → ở lại form; 9 người lớn → 400 | Đạt |
| `ST-M2-05` | Tạo booking hợp lệ giữ phòng 30′: tổng 25.482.574 VNĐ, cọc 50% = 12.741.287 VNĐ | Đạt |
| `ST-M2-06` | `POST /booking/payment` thiếu/sai `method` → 400 "Please choose a payment method" | Đạt |
| `ST-M2-07` | `method=BANK_TRANSFER` thiếu cấu hình → 400; hệ thống không tự báo thanh toán thành công | Đạt |
| `ST-M2-08` | `method=CREDIT_CARD` → redirect ra VNPay (không theo tiếp) | Đạt (một phần) |
| `ST-M2-09` | Check-in có khai báo, gán villa, mở folio | **Chưa chạy** (cần booking đã thanh toán) |
| `ST-M2-10` | Giá "Garden Serenity" hiển thị **2,300 VNĐ/đêm** trong khi villa khác 14–16 triệu | **Cần hỏi** — nghi dữ liệu seed sai (quy đổi USD → VND); chưa xác nhận ở `resort.sql` |

Hai phát hiện liên quan Module 2 trong báo cáo: `ST-SEC-01` (nhiều form POST của lễ tân/khách không có CSRF token: walk-in, no-show, bulk-available, hủy booking) và `ST-SEC-03` (id villa sai → 400/404, lộ trang lỗi mặc định Tomcat). Sau báo cáo, `web.xml` đã có `CsrfProtectionFilter` với `csrf.mode = enforce` phủ `/reception/*`, `/my-bookings*`, `/booking/*` (commit `645ea90d`) — **cần chạy lại** `TC-M2-E-06` để xác nhận.

### 3.3. JUnit hiện có chạm vào Module 2

| Test | Chạm tới | Ghi chú |
|---|---|---|
| `service/impl/ItineraryServiceImplTest` | UC10: chọn booking để xem lịch trình (mặc định lưu trú đang ở; chọn đúng booking; booking lạ / không đủ điều kiện quay về mặc định; không có lưu trú) | **Có coverage source** cho `ItineraryServiceImpl` |
| `util/MoneyUtilTest` | Làm tròn VND, định dạng, thuế/phí và cọc 50% làm tròn nguyên đồng | Dùng chung các module |
| `spa/support/dao/ActiveStayTest`, `service/impl/RoomPeopleTest` | Hợp đồng đọc lưu trú / người ở của M3, M4 | Gián tiếp |
| `service/impl/PackageSpaSeedTest` | Dữ liệu seed `package_spa_inclusion` trong `resort.sql` | Seed gói |

**Không có** test nào cho `BookingServiceImpl`, `PaymentServiceImpl`, `CheckInServiceImpl`, `VillaStatusServiceImpl`, `VillaLifecycleServiceImpl`, `StayServiceImpl`, `StayDatePolicy`, `PackageStayPolicy`, `BookingPriceCalculator`, `PaymentOption`, `BookingStatus`, `VillaStatusPolicy`, `NoShowPolicy`, `DeclarationRules`, `IdDocumentValidator`. Đây là khoảng trống chính của module; §4–§5 là đặc tả ca cần viết.

---

## 4. Ca unit / component — lớp thuần và service (KẾ HOẠCH)

> Tất cả ca trong mục này mang nhãn **Kế hoạch**. Oracle được suy ra từ code hiện tại và ghi kèm số liệu cụ thể để viết test không cần đoán.

### TC-M2-U-01 — `BookingPriceCalculator.quote()` (UC07, ADR-M2-004)

Chính sách mặc định `PricingPolicy.DEFAULT` (thuế 10%, phí 5%), tiền VND làm tròn `HALF_UP`.

| # | `netRate` | `perStay` | `nights` | Kỳ vọng `subtotal / tax / service / total` |
|---|---|---|---|---|
| 1 | 10.000.000 | `true` | 5 | 10.000.000 / 1.000.000 / 500.000 / **11.500.000** |
| 2 | 2.000.000 | `false` | 3 | 6.000.000 / 600.000 / 300.000 / **6.900.000** |
| 3 | 1.234.567 | `true` | 2 | 1.234.567 / 123.457 (123.456,7 → lên) / 61.728 (61.728,35 → xuống) / **1.419.752** |
| 4 | 0 | `true` | 1 | 0 / 0 / 0 / 0 |
| 5 | −1 | bất kỳ | 1 | `IllegalArgumentException` |
| 6 | `null` | bất kỳ | 1 | `IllegalArgumentException` |
| 7 | 1.000.000 | `false` | 0 | `IllegalArgumentException` |

Bất biến: kết quả **không phụ thuộc số khách**; `total = subtotal + tax + service`.

### TC-M2-U-02 — `PaymentOption` (UC07)

| Đầu vào | Kỳ vọng |
|---|---|
| `DEPOSIT.amountOf(1.000.000)` | 500.000 |
| `DEPOSIT.amountOf(1.000.001)` | 500.001 (`HALF_UP`) |
| `FULL.amountOf(1.000.001)` | 1.000.001 |
| `fromParameter(" deposit ")`, `("FULL")` | `DEPOSIT`, `FULL` (không phân biệt hoa thường, có `trim`) |
| `fromParameter("BALANCE")`, `("x")`, `(null)` | `null` (`BALANCE` không chọn được từ form khách) |
| `toDbValue()` | `Deposit`, `Full`, `Balance` (khớp `CK_booking_payment_option`) |

### TC-M2-U-03 — `StayDatePolicy.validateStay(in, out, today)` (UC07)

`today = 2026-11-10`.

| in / out | Kỳ vọng |
|---|---|
| 11-10 / 11-11 | trả 1 (đặt cho hôm nay được) |
| 11-09 / 11-11 | `M2-003` "cannot be in the past" |
| today+365 / +366 | hợp lệ (ngày cuối cùng được phép) |
| today+366 / +367 | `M2-003` "more than 1 year" |
| in / in | `M2-003` "Check-out must be after check-in" |
| in / in−1 | `M2-003` |
| in / in+30 | trả 30 |
| in / in+31 | `M2-003` "cannot exceed 30 nights" |
| `null` / bất kỳ | `M2-001` |
| in / `null` | `M2-001` |

`checkOutFor(in, n)` = `in + n` (n < 1 coi như 1); `null` → `null`. Thêm cặp biên 28/29/30 tháng 2 và đổi năm.

### TC-M2-U-04 — `PackageStayPolicy` (UC07)

| Hàm | Đầu vào | Kỳ vọng |
|---|---|---|
| `fitsLength` | gói per-stay, `duration_days = 5`: nights 4 / 5 / 6 | `false` / `true` / `false` |
| `fitsLength` | gói per-night, `duration_days = 2`: nights 1 / 2 / 7 | `false` / `true` / `true` |
| `withinValidity` | `valid_from 12-01`, `valid_to 12-31`: (11-30→12-02) / (12-01→12-05) / (12-28→12-31) / (12-28→01-01) | `false` / `true` / `true` (ngày trả = `valid_to` vẫn hợp lệ) / `false` |
| `withinValidity` | `valid_from`, `valid_to` đều `NULL` | `true` |
| `netRate` | gói cơ bản (`is_base_package`) | `villa_category.base_price_per_night` |
| `netRate` | gói thường, `net_price IS NULL` | `base_price_per_night` |
| `netRate` | gói thường, `net_price = X` | `X` |
| `netRate` | dòng `package_villa_rate` không tồn tại | `null` ⇒ service ném `M2-008` |

### TC-M2-U-05 — `BookingStatus.canTransitionTo()`

| Từ \ Đến | Pending | Confirmed | Checked-In | Checked-Out | Cancelled | No-Show |
|---|---|---|---|---|---|---|
| Pending | — | ✔ | ✘ | ✘ | ✔ | ✘ |
| Confirmed | ✘ | — | ✔ | ✘ | ✔ | ✔ |
| Checked-In | ✘ | ✘ | — | ✔ | ✘ | ✘ |
| Checked-Out / Cancelled / No-Show | ✘ | ✘ | ✘ | ✘ | ✘ | ✘ |

Thêm: `fromDbValue("checked-in")` (không phân biệt hoa thường) → `CHECKED_IN`; chuỗi lạ → `IllegalArgumentException`; `canTransitionTo(null)` → `false`.

### TC-M2-U-06 — `VillaStatusPolicy` (UC08 BR-11, UC09)

`canCheckIn(front, hk)`:

| front \ hk | Clean | Dirty |
|---|---|---|
| Vacant | ✔ | ✘ |
| Expected Arrival | ✔ | ✘ |
| Occupied, Departure, Out of Order, Out of Service | ✘ | ✘ |
| `null` bất kỳ tham số | ✘ | ✘ |

`receptionistTargets(from, guestInside, openMaintenance, checkOutDue)`:

| from | guestInside | openMaintenance | checkOutDue | Kỳ vọng |
|---|---|---|---|---|
| Vacant | không | không | — | {Out of Service, Out of Order} |
| Expected Arrival | không | không | — | {Vacant, Out of Service, Out of Order} |
| Out of Order | không | **có** | — | ∅ (BR-09) |
| Out of Order | không | không | — | {Vacant, Out of Service} |
| Occupied | **có** | — | có | {Departure} |
| Occupied | **có** | — | không | ∅ |
| Departure | **có** | — | — | {Occupied} |
| `null` | — | — | — | ∅ |

`canReceptionistChangeHousekeeping(Clean, Dirty)` ⇒ `true`; cùng giá trị ⇒ `false`; `null` ⇒ `false`.

### TC-M2-U-07 — `NoShowPolicy` (UC08)

| `checkIn` | `now` | `canConfirm` |
|---|---|---|
| hôm qua | bất kỳ | `true` |
| hôm nay | 19:59 | `false` |
| hôm nay | 20:00 | `true` (`CONFIRMABLE_FROM`) |
| ngày mai | bất kỳ | `false` |
| `null` | bất kỳ | `false` |

`isOverdue(checkIn, today)` ⇔ `checkIn < today`.

### TC-M2-U-08 — `IdDocumentValidator` và `DeclarationRules` (UC08, BR-06)

`IdDocumentValidator.validate(type, number)` (số đã `trim` + hoa):

| Loại | Hợp lệ | Không hợp lệ (`M2-001`) |
|---|---|---|
| CCCD | `079090123456` | 11 số; 13 số; `07909012345A` |
| Passport | `AB12345` (7), `AB1234567890` (12) | `AB1234` (6), 13 ký tự, có ký tự đặc biệt |
| Birth Certificate | `A/12-3` | `AB` (2), `A B 1` (khoảng trắng) |
| bất kỳ | — | `type = null`, số rỗng |

`mask(n)`: độ dài ≤ 4 → `****`.

`DeclarationRules.validate(request, checkIn, checkOut)` — bộ ca (mọi ca lỗi ném `M2-001`, HTTP 400):

| # | Tình huống | Kỳ vọng |
|---|---|---|
| 1 | Khách VN ≥ 14 tuổi, CCCD hợp lệ, có lý do lưu trú, tỉnh, xã | hợp lệ |
| 2 | Khách VN ≥ 14 tuổi, loại `Birth Certificate` | "accepted only for a guest under 14" |
| 3 | Khách VN < 14 tuổi, `Birth Certificate` | hợp lệ |
| 4 | Khách nước ngoài, loại `CCCD` | "Foreign nationals must be declared with a passport." |
| 5 | Passport, không có hạn | "Enter the passport's expiry date." |
| 6 | Hạn giấy tờ < ngày nhận phòng | "The document has expired…" |
| 7 | Khách nước ngoài, `temporary_residence_until` < ngày trả | "must cover the whole stay" |
| 8 | Khách nước ngoài, thiếu `temporary_residence_until` | "Enter the date until which…" |
| 9 | Ngày sinh ở tương lai / quá 120 tuổi | "Check the date of birth." |
| 10 | CCCD nhưng nước cấp ≠ VN | "issued by Vietnam" |
| 11 | Khách VN thiếu lý do lưu trú / tỉnh / xã | thông báo tương ứng |
| 12 | SĐT sai định dạng; dân tộc ngoài danh mục | thông báo tương ứng |

`isChild(dob, on)` ⇔ tuổi < 14; `isAdult` ⇔ tuổi ≥ 18; `allowedTypes` theo quốc tịch và `child`.

### TC-M2-U-09 — Tính "đã cọc / còn nợ" (`ArrivalRowResponse`, EF08-2)

| `totalCost` | `paidAmount` | `isDepositReceived` | `getBalanceDue` |
|---|---|---|---|
| 0 | 0 | `false` | 0 |
| 1.000.000 | 499.999 | `false` | 500.001 |
| 1.000.000 | 500.000 | `true` | 500.000 |
| 1.000.001 | 500.000 | `false` (500.000 < 500.000,5) | 500.001 |
| 1.000.001 | 500.001 | `true` (khớp `PaymentOption.DEPOSIT`) | 500.000 |
| 1.000.000 | 1.200.000 | `true` | 0 (không âm) |

### TC-M2-U-10 — `MyBookingCardDto` (UC10)

| `status` | `checkOut` | `getGroup()` | `isCancellable()` |
|---|---|---|---|
| Pending | — | `pending` | `true` |
| Confirmed | tương lai | `upcoming` | `true` |
| Confirmed | đã qua | `past` | `true` |
| Checked-In | — | `staying` | `false` |
| Checked-Out | — | `past` | `false` |
| Cancelled / No-Show | — | `cancelled` | `false` (`isReleased()` = `true`) |

`getBalanceDue()` = 0 khi `Cancelled`.

### TC-M2-U-11 — `EncryptionUtil` và che số (BR-06, Data BR #5)

| Kiểm tra | Kỳ vọng |
|---|---|
| `decrypt(encrypt(x)) == x` | đúng |
| Hai lần `encrypt(x)` | **khác** nhau (IV ngẫu nhiên) |
| `encrypt(x)` | không chứa `x` ở dạng rõ |
| `fingerprint(x)` hai lần | **giống** nhau; `fingerprint(x) ≠ fingerprint(y)` |
| `fingerprint` | 64 ký tự hex (`CHAR(64)`) |
| Che số (`CheckInServiceImpl.maskedNumber`, kiểm tra qua `findPriorDeclarations`) | chỉ lộ 4 ký tự cuối; DTO không còn `idNumberEncrypted` |

Test này chạy với `AES_SECRET_KEY` đặt rõ (xem Technical Spec §13.5).

### TC-M2-U-12 — `PaymentServiceImpl.handleVnpayCallback()` (component, DAO giả)

Cần inject `BookingPaymentDao` và `BookingDao` giả (reflection). Chữ ký tính bằng `VnpayGateway` với bí mật test.

| # | Tình huống | Kỳ vọng |
|---|---|---|
| 1 | Chữ ký sai | `M2-023` (400); **không** gọi `compareAndSetStatus`, **không** đổi `booking_payment` |
| 2 | `vnp_TxnRef` không đúng mẫu `BK…O{D\|F}I…X…` | `M2-023` |
| 3 | `expectedAccountId` khác `accountId` trong tham chiếu | `M2-024` (403) |
| 4 | Số dòng `Pending` ≠ số booking trong tham chiếu, hoặc `payment_method ≠ VNPay` | `M2-023` |
| 5 | Tất cả dòng đã `Completed` (gọi lặp / F5) | trả `successful = true`, **không** ghi gì |
| 6 | `vnp_Amount/100` ≠ tổng `amount` | `M2-023` |
| 7 | `ResponseCode ≠ 00` hoặc `TransactionStatus ≠ 00` | các dòng `Pending → Failed` (kèm `failure_reason`), `successful = false`, booking **vẫn** `Pending` |
| 8 | Thành công, booking còn `Pending` | booking `Confirmed`, dòng `Completed`, `successful = true` |
| 9 | Thành công, nhưng `compareAndSetStatus` trả 0 (đã hết hạn / hủy) | `M2-022` (409), rollback: **dòng thanh toán vẫn `Pending`** (Gap, Technical Spec §13.13) |

### TC-M2-U-13 — `StayServiceImpl.cancelBooking()` (component, DAO giả)

| # | Tình huống | Kỳ vọng |
|---|---|---|
| 1 | Booking không thuộc tài khoản | `M2-010` |
| 2 | `Checked-In` / `Cancelled` / `No-Show` / `Checked-Out` | `M2-024` |
| 3 | Chưa tick "không hoàn tiền" | `M2-025` |
| 4 | E-mail gõ sai (so không phân biệt hoa thường, có `trim`) | `M2-023` |
| 5 | Hợp lệ, `Pending` hoặc `Confirmed` | `compareAndSetStatus(from, 'Cancelled')`; `audit_log` ghi số tiền đã trả "không hoàn" |
| 6 | CAS trả 0 (đổi trạng thái giữa chừng) | `M2-024` |

### TC-M2-U-14 — `CheckInServiceImpl.checkIn()` — bảng quyết định (component, DAO giả)

Mỗi hàng chỉ **một** điều kiện sai, các điều kiện còn lại đúng; kiểm tra cả **thứ tự** ném lỗi theo bảng ở Technical Spec §6.3.

| # | Điều kiện sai | Lỗi |
|---|---|---|
| 1 | Booking không tồn tại | `M2-010` |
| 2 | `Pending` | `M2-013` |
| 3 | `Confirmed` nhưng đã trả < 50% | `M2-013` |
| 4 | `Cancelled` / `No-Show` / `Checked-In` | `M2-017` |
| 5 | Ngày nhận ≠ hôm nay | `M2-016` |
| 6 | Số tờ khai < `guest_count` | `M2-015` |
| 7 | Mọi người khai đều < 18 tuổi | `M2-015` |
| 8 | Còn số dư | `M2-013` |
| 9 | `villaId ≤ 0` | `M2-014` |
| 10 | Villa khác loại / `is_active = 0` / không tồn tại | `M2-014` |
| 11 | Villa `Vacant` + `Dirty`, hoặc `Occupied`, hoặc OOO/OOS | `M2-014` |
| 12 | Tất cả đúng | `Confirmed → Checked-In`, villa `Occupied`, `room_booking` gán villa, folio mở, audit ghi |

### TC-M2-U-15 — `CheckInServiceImpl.markNoShow()` / `addToWaitlist()` / `createWalkIn()` (component)

| # | Tình huống | Kỳ vọng |
|---|---|---|
| 1 | No-show hôm nay lúc 19:00 | `M2-026` |
| 2 | No-show hôm nay lúc 20:00 / ngày đến đã qua | `Confirmed → No-Show`, rời danh sách chờ, `audit_log` nêu tiền cọc giữ lại |
| 3 | Waitlist khi còn villa `Clean` cùng loại | `M2-017` "assign it instead" |
| 4 | Waitlist, hết villa sạch, ngày đến = hôm nay | `enqueue` thành công; lần hai → `M2-017` "already on the waiting list" |
| 5 | Waitlist, ngày đến ≠ hôm nay | `M2-016` |
| 6 | Walk-in với `paymentOption ≠ FULL` | `M2-020` |
| 7 | Walk-in, phương thức `VNPAY` | `M2-020` |
| 8 | Walk-in, e-mail không phải tài khoản Guest (kể cả Staff) | `M2-021` |
| 9 | Walk-in hợp lệ | booking `Confirmed`, một dòng `booking_payment` `Full` `Completed`, `audit_log` `CREATE` |
| 10 | Thu số dư (`BALANCE`) khi chưa đủ cọc | `M2-013`; khi hết nợ → `M2-017` |
| 11 | Thu tại quầy bằng `Bank Transfer` cho booking online | `M2-020` (Gap §13.4) |

---

## 5. Integration — SQL Server (KẾ HOẠCH)

Database bản sao (§2.2). Mỗi ca ghi **setup → hành động → oracle SQL**. Nhãn: **Kế hoạch**.

### TC-M2-I-01 — ⭐ Tranh suất cuối cùng (EF07-3)

- **Setup:** loại villa `C` có đúng `N` villa trong kho; tạo `N − 1` booking `Confirmed` chồng khoảng ngày `[in, out)`.
- **Hành động:** 10 luồng cùng gọi `BookingService.createBookings()` cho `C`, cùng ngày (dùng `CountDownLatch`).
- **Oracle:** **đúng 1** luồng thành công, 9 luồng `M2-005`; `SELECT COUNT(*) FROM booking WHERE booking_status IN ('Pending','Confirmed')` cho `C` và khoảng ngày = `N` (không vượt kho). Không có lỗi deadlock `1205` rò ra (nếu có → ghi nhận Gap §13.11).

### TC-M2-I-02 — Câu đếm tồn kho (`countFreeSlots`, `countAvailableByCategory`)

| Tình huống | Kỳ vọng |
|---|---|
| Hai booking nối tiếp (trả 12-05, nhận 12-05) | Không chồng: vẫn còn suất ngày 12-05 |
| Hai booking chồng đúng một đêm | Đêm đó tính 2 suất |
| Villa `Out of Service` / `Out of Order` / `is_active = 0` | Không tính vào kho |
| Booking `Cancelled` / `No-Show` / `Checked-Out` | Không chiếm suất, dù `room_booking.status = 'Reserved'` |
| Booking `Pending` quá 30′ chưa bị dọn | Vẫn bị đếm cho tới khi `cancelExpiredPending()` chạy (Gap §13.12); `create()` dọn trước nên đặt mới **không** bán thiếu |

### TC-M2-I-03 — Giữ chỗ 30 phút (Data BR #14)

- **Setup:** tạo booking `Pending`, `UPDATE booking SET created_at = DATEADD(MINUTE, -31, SYSDATETIME())`.
- **Hành động:** mở `/my-bookings` hoặc `/booking/payment?ids=…` hoặc gọi `createBookings()` khác.
- **Oracle:** `booking_status = 'Cancelled'`; suất được nhả; trang thanh toán trả `M2-022` "30-minute payment window has ended". Booking 29 phút **không** bị hủy.

### TC-M2-I-04 — Callback VNPay trên DB thật

- Tạo booking `Pending` + dòng `booking_payment` `Pending` bằng `startVnpayPayment()` (cổng không bị gọi vì chỉ dựng URL), rồi gọi `handleVnpayCallback()` với chữ ký hợp lệ.
- **Oracle:** (a) thành công: booking `Confirmed`, mọi dòng `Completed`, **không** có `folio` (folio mở lúc check-in); (b) gọi lặp: không thêm dòng, không đổi `paid_at`; (c) sai số tiền: không đổi gì; (d) thất bại: dòng `Failed`, booking `Pending`.

### TC-M2-I-05 — Khai báo lưu trú

| Kiểm tra | Oracle |
|---|---|
| Cùng giấy tờ hai lần trong **một** villa | Lần hai `M2-017`; chỉ 1 dòng (`UX_residence_booking_id_hash`); hai luồng đồng thời: một thắng, một nhận `M2-017` (lỗi 2601/2627 được bắt) |
| Cùng giấy tờ ở **hai** villa khác nhau của cùng người đặt | Cho phép (cảnh báo ở giao diện) |
| Khai quá `guest_count` | `M2-018` |
| Khai khi không phải ngày đến | `M2-016` |
| `SELECT id_number_encrypted` | Không chứa số rõ; `id_number_hash` 64 hex |
| Xoá tờ khai trước check-in | 1 dòng mất, `audit_log` `DELETE`; sau check-in → `M2-017`, dòng còn |
| `reveal` | Trả số rõ **một lần**, có `audit_log` cùng transaction (rollback nếu audit lỗi), header `Cache-Control: no-store` |
| `lookup` | Kết quả che số, loại trừ booking đang mở, có `audit_log` không chứa số |

### TC-M2-I-06 — ⭐ Check-in và hai lễ tân một villa (Data BR #11)

- **Setup:** hai booking `Confirmed` đến hôm nay cùng loại, đủ tờ khai, đã đủ tiền; chỉ **một** villa `Vacant + Clean`.
- **Hành động:** hai luồng cùng `checkIn()` hai booking với cùng `villaId`.
- **Oracle:** đúng một booking `Checked-In`; luồng còn lại `M2-014` ("just taken" / "no longer available"); villa `Occupied`; `room_booking.villa_id` / `assigned_villa_number` / `check_in_actual` được điền cho booking thắng và **vẫn `NULL`** cho booking thua; một `folio` `Open` kèm `payment` kiểu `Deposit` sao chép từ `booking_payment` `Completed`; hai luồng cùng `checkIn()` **một** booking → một thắng, một `M2-017`.

### TC-M2-I-07 — Ràng buộc schema

| Ràng buộc | Kiểm tra |
|---|---|
| `CK_room_booking_assignment` | `INSERT` `Reserved` có `villa_id` → lỗi; `Checked-In` không có `villa_id` → lỗi |
| `FK_room_booking_villa (villa_id, villa_category_id)` | Gán villa khác loại → lỗi |
| `CK_booking_status` | `'No-Show'` hợp lệ; giá trị lạ → lỗi |
| `UX_booking_code`, cột tính toán | `booking_code = 'GH-' + 6 chữ số`; hai booking không trùng |
| `UX_arrival_waitlist_waiting` | Hai dòng `Waiting` cùng `room_booking_id` → lỗi; sau `Assigned`/`Removed` thêm được |
| `CK_package_non_refundable` | `is_refundable = 1` → lỗi |
| `CK_booking_payment_*` | Giá trị `payment_option`/`method`/`status` ngoài danh sách → lỗi; `amount ≤ 0` → lỗi |

### TC-M2-I-08 — Job villa buổi sáng (Data BR #15, #16)

| Setup | Hành động | Oracle |
|---|---|---|
| 2 booking `Confirmed` đến hôm nay cùng loại; 3 villa `Vacant` loại đó (2 `Clean`, 1 `Dirty`) | `runMorningJob(today)` | 2 villa `Clean` thành `Expected Arrival`; villa `Dirty` giữ `Vacant`; trả `{0, 2, 0}` |
| Chạy lại ngay | `runMorningJob(today)` | Không đổi gì, trả `{0, 0, 0}` (idempotent) |
| Một booking bị hủy | `runMorningJob(today)` | Một villa `Expected Arrival` thừa về `Vacant` |
| `room_booking` `Checked-In` có `check_out_date = hôm nay`, villa `Occupied` | `runMorningJob(today)` | Villa `Departure` |
| `runIfDue()` lúc 04:59 | — | `false`, không đụng DB |

### TC-M2-I-09 — UC09 trên DB thật

| Tình huống | Oracle |
|---|---|
| Villa có khách `Checked-In`, lễ tân đặt `Vacant` | `M2-017` kèm tên khách, ngày trả; trạng thái không đổi |
| Villa `Out of Order` còn `maintenance_report` chưa `Resolved`, lễ tân đặt `Vacant` | `M2-017` (BR-09) |
| Cùng villa sau khi báo cáo `Resolved` | Đổi được |
| Villa trống, lễ tân đặt `Occupied` hoặc `Expected Arrival` | `M2-017` |
| `bulkMakeAvailable([a, b, c])` với `b` đổi trạng thái giữa chừng | `a`, `c` đổi; `b` bị bỏ qua, kết quả báo đủ cả ba |
| Mọi thay đổi | Một dòng `audit_log` `UPDATE villa#<số>` |

### TC-M2-I-10 — Thu tiền tại quầy và walk-in

- Booking `Pending` + `recordDeskPayment(DEPOSIT, Cash)` → `Confirmed`, một dòng `booking_payment` `Deposit` `Completed`, `transaction_ref` bắt đầu `DESK-CASH-`.
- Hai lễ tân thu cùng lúc → đúng một `Confirmed` (CAS), người kia `M2-022`; **không** có hai dòng thanh toán.
- `BALANCE` cho booking đủ cọc: dòng `Balance`, sau đó `balanceDue = 0` và `checkIn()` qua được điều kiện số dư.
- Walk-in hợp lệ: booking `Confirmed` + một dòng `Full`; `check_in_date = hôm nay`.

### TC-M2-I-11 — Hợp đồng đọc cho M3 / M4

- `RoomBookingDao.findActiveStayForGuest()`, `findActiveStayDetailsForGuest()` (`com.grandhaven.dao`) trả đúng phòng `Checked-In` của **người đặt**; khách khác không thấy.
- `room_booking_member` rỗng ⇒ "thành viên" chỉ là người đặt; **thêm một dòng** `room_booking_member` bằng SQL ⇒ tài khoản đó thấy phòng ở `findActiveStayDetailsForGuest()` (kiểm tra hợp đồng mà M3/M4 dựa vào, dù M2 chưa có luồng ghi — Technical Spec §13.1).
- Cả hai `RoomBookingDao` (M2 và `spa.support.dao`) cho kết quả **nhất quán** với cùng dữ liệu (nhắc nợ §13.6).

### TC-M2-I-12 — Nhật ký kiểm toán

`audit_log` có dòng cho: tạo / xoá tờ khai, `reveal`, `lookup`, check-in, mở folio, thu tiền tại quầy, walk-in, waitlist (thêm/bỏ), no-show, hủy booking, đổi trạng thái villa. `details` **không** chứa số giấy tờ, số thẻ, e-mail đầy đủ. `action ∈ {CREATE, READ, UPDATE, DELETE}`. `AuditLogDao` không có `update`/`delete`.

---

## 6. E2E / bảo mật / thủ công

### TC-M2-E-01 — Luồng UC06 → UC07 → UC08 → UC10

Đã tự động hoá một phần bởi `M2-FLOW-01…05` (§3.1). Phần **chưa** có: thanh toán thành công thật (VNPay sandbox), thu cọc tại quầy cho booking đặt online, thu số dư, check-in booking **đặt online** (chỉ walk-in được check-in trong Playwright).

### TC-M2-E-02 — IDOR

| Hành động | Kỳ vọng |
|---|---|
| Guest B mở `/booking/payment?ids=<booking của A>`, `/booking/confirmation?ids=…` | Không hiện dữ liệu / nút trả của A (`M2-010` hoặc trang lỗi). Đã có `M2-NEG-01.E` |
| Guest B `POST /my-bookings/cancel` với `bookingId` của A | `M2-010`; booking của A không đổi |
| Guest B `GET /itinerary?bookingId=<của A>` | Quay về lịch trình mặc định của B (xem `ItineraryServiceImplTest`) |
| Guest B mở callback `…/booking/vnpay/return` với tham chiếu của A | `M2-024` (403) |

### TC-M2-E-03 — Ma trận quyền (`AuthFilter`, BR-03)

| Người gọi | `/packages`, `/villas`, `/booking/new`, `/booking/rooms` | `/booking/summary`, `/booking/payment` | `/my-bookings`, `/itinerary` | `/reception/*` |
|---|---|---|---|---|
| Chưa đăng nhập | 200 | 302 → `/auth/login?continue=…` | 302 → `/auth/login` | 302 → `/auth/login` |
| Guest | 200 | 200 | 200 | **403** |
| Receptionist, Admin | 200 | **403** "Only guest accounts can start a booking." / "…can pay for a booking." | `/my-bookings` **403** (chỉ guest) | 200 |
| Manager | 200 | chặn | `/my-bookings` 403 | **403** (không nằm trong `STAFF_ROLES`) |
| Housekeeper, Therapist, F&B | 200 | chặn | `/my-bookings` 403 | **403** |

`/booking/summary|pay|confirmation` (`CreateBookingServlet.requireGuest()`) và `/booking/payment|vnpay/return` (`BookingPaymentServlet.requireGuest()`) trả 403 cho mọi vai trò khác Guest; chưa đăng nhập thì chuyển về `/auth/login` (kèm `continue` chỉ ở `/booking/summary`).

### TC-M2-E-04 — Giả mạo callback và tham số

| Hành động | Kỳ vọng |
|---|---|
| `GET /booking/vnpay/return` thiếu / sai `vnp_SecureHash` | 400 `M2-023`; không đổi `booking_payment`, `booking` |
| Phát lại một callback hợp lệ đã xử lý | Chuyển tới xác nhận, không nhân đôi dòng |
| `GET /payments/vnpay/return?vnp_TxnRef=BK…` | 302 `/booking/vnpay/return` kèm nguyên query |
| `POST /booking/payment` thiếu / sai `method` | 400 `M2-020` "Please choose a payment method" (đã quan sát `ST-M2-06`) |
| `option=BALANCE` từ form khách | `M2-020` |

### TC-M2-E-05 — Toàn vẹn giá

Gửi thêm `total=1`, `price=1`, `deposit=1`, `taxAmount=0` vào `POST /booking/summary`, `/booking/pay`, `/booking/payment`: `booking.total_cost`, `tax_amount`, `service_charge_amount` và số tiền ở `booking_payment` **vẫn** tính từ DB; đổi `packageId` / `villaCategoryId` sang giá trị không bán (ngừng bán, gói không bán ở loại villa đó) → `M2-002` / `M2-004` / `M2-008`.

### TC-M2-E-06 — CSRF (`csrf.mode = enforce`)

Mọi POST dưới `/reception/*`, `/my-bookings/*`, `/booking/*` **thiếu** token → bị từ chối (không đổi dữ liệu). Cụ thể kiểm lại các form báo cáo ở `ST-SEC-01`: `walk-in`, `no-show`, `bulk-available`, `/my-bookings/cancel`, `night-audit`. Có token hợp lệ → xử lý bình thường. `GET` không bị ảnh hưởng. *(Kết quả hiện chưa có: phải chạy lại sau commit `645ea90d`.)*

### TC-M2-E-07 — SQL injection và XSS

| Đầu vào | Kỳ vọng |
|---|---|
| `/packages?keyword=%25`, `_`, `[`, `' OR 1=1 --` | Không lỗi SQL; `%`, `_`, `[` được escape (không khớp mọi gói); không rò stack trace |
| `/villas/detail?id='`, `-1`, `abc`, chuỗi rất dài | 400 hoặc 404, không stack trace (ST-SEC-03: hiện là trang lỗi mặc định của Tomcat) |
| Tên khách / yêu cầu đặc biệt / tên giấy tờ chứa `<script>alert(1)</script>` | Hiển thị dạng text ở summary, xác nhận, My Bookings, bảng lễ tân, sổ booking (`<c:out>`); không chạy script |

### TC-M2-E-08 — Dữ liệu sức khoẻ (BR-03)

Nhập hồ sơ sức khoẻ cho khách có booking đến hôm nay (qua M1), mở `/reception/dashboard`, `/reception/arrivals?open=<id>`, `/reception/bookings/detail?id=<id>`: **không** hiện loại hay nội dung hồ sơ sức khoẻ, dị ứng, **cũng không** hiện cờ "đã khai / chưa khai" (hành vi hiện tại, Technical Spec §12.2); chân trang ghi "Reception view excludes dietary and physical-treatment information".

### TC-M2-E-09 — Lưới villa và lễ tân (UC09)

`M2-FLOW-06` đã tự động hoá housekeeping `Clean ↔ Dirty`. Cần thêm thủ công: bulk-clean, bulk-available, đặt OOS/OOO cho villa trống và nhận `M2-017` khi villa có khách; `GET /reception/villas?villa=<id>` hiện lịch sử.

### TC-M2-E-10 — Giá hiển thị

Dữ liệu seed: đối chiếu mọi `villa_category.base_price_per_night` và `package_villa_rate.net_price` — không có giá bất thường (ví dụ 2.300 VNĐ/đêm ở `ST-M2-10`); giá hiển thị ở danh sách, bước chọn phòng, tổng thanh toán và xác nhận **nhất quán** (cùng thuế 10% + phí 5%).

---

## 7. Cách chạy và thu bằng chứng

### 7.1. Playwright (đã có)

```bash
cd 05-Development/system-test
npm install && npx playwright install chromium
export GH_BASE_URL=http://localhost:8080/TheGrandHaven     # mặc định của test là /TheGrandHeaven_Old — kiểm tra context path thật
npx playwright test tests/02-m2-booking.spec.ts            # module sau cần stay của M2 (state.json)
npx playwright show-report
```

### 7.2. JUnit (cho các ca §4)

`test/lib` chỉ có **JUnit 5.6.0** (api/engine/params, platform 1.6.0) — **không** có Mockito và không có `junit-platform-launcher`. Biên dịch `src/java` và `test` bằng `javac` với classpath `test/lib/*` + thư viện Servlet của Tomcat 10.1; vì thiếu launcher, báo cáo 08/11 dùng một runner phản chiếu tự viết (xem `test-report/grandhaven-test-run-20261108.html`). Test M2 nên đặt tại `test/com/grandhaven/util/` (lớp thuần) và `test/com/grandhaven/service/impl/` (service với DAO giả, inject bằng reflection như `MasterDataAvailabilityTest`), theo cấu trúc test hiện có. Cách chạy chi tiết của Module 5 ở §7 của `GRANDHAVEN-M5-TDD-001` có thể dùng lại.

### 7.3. SQL integration

Dùng database bản sao (§2.2). Mỗi ca `I-xx` tự tạo dữ liệu và dọn lại (không dựa vào seed booking vì seed không có booking). Chạy riêng, không song song với Playwright cùng database.

---

## 8. Traceability và exit criteria

| Yêu cầu | Ca kiểm thử | Trạng thái |
|---|---|---|
| UC06 duyệt / lọc gói, villa | `M2-FLOW-01`, `ST-M2-01`, `TC-M2-E-07` | Playwright + thủ công; thiếu ca lọc theo mục tiêu / loại villa |
| UC07 chọn ngày / phòng / giá | `U-01`, `U-03`, `U-04`, `ST-M2-02…04`, `M2-NEG-01.A/B`, `E-05` | Chỉ có E2E và thủ công; unit là **kế hoạch** |
| UC07 giữ chỗ 30′, chống bán trùng (Data BR #14) | `I-01`, `I-02`, `I-03` | **Kế hoạch** (chưa có bằng chứng) |
| UC07 thanh toán VNPay / VietQR | `U-02`, `U-12`, `I-04`, `ST-M2-05…08`, `E-04` | Một phần thủ công; callback chưa có test |
| UC07 include (callback, toàn vẹn) | `U-12`, `I-04`, `E-04` | **Kế hoạch** |
| UC08 khách đến, khai báo, check-in | `U-08`, `U-09`, `U-14`, `I-05`, `I-06`, `M2-FLOW-03/04`, `M2-NEG-02/03` | E2E một phần; còn lại kế hoạch |
| UC08 AF08-1 walk-in, AF08-2 waitlist, no-show | `U-15`, `I-10`, `M2-FLOW-03`, `M2-NEG-03` | Walk-in có E2E; waitlist / no-show chỉ kế hoạch |
| UC09 villa | `U-06`, `I-08`, `I-09`, `M2-FLOW-06`, `E-09` | E2E một phần |
| UC10 My Bookings / hủy / lịch trình | `U-10`, `U-13`, `M2-FLOW-02/05`, `ItineraryServiceImplTest`, `E-02` | Lịch trình có JUnit; còn lại E2E / kế hoạch |
| BR-03 phân quyền | `E-02`, `E-03`, `E-08`, `ST-SEC-01` | Một phần; **phải chạy lại sau fix CSRF** |
| BR-06 mã hoá giấy tờ | `U-08`, `U-11`, `I-05`, `I-12` | **Kế hoạch** |
| BR-07 folio mở lúc check-in | `U-14`, `I-06` | **Kế hoạch** |
| BR-09 / BR-11 villa | `U-06`, `I-09`, `U-14` | **Kế hoạch** |
| Data BR #15, #16 | `I-08` | **Kế hoạch** |

### 8.1. Exit criteria (đề xuất)

1. Mọi ca `U-xx` có test JUnit chạy xanh (`javac` + launcher), không cần DB.
2. `I-01`, `I-03`, `I-04`, `I-06`, `I-08` xanh trên database bản sao, lặp 5 lần không flaky.
3. `M2-*` Playwright xanh trên baseline mới; ghi ngày chạy vào tài liệu này.
4. `E-06` (CSRF) và `E-10` (giá seed) được xác nhận ở `ST-SEC-01`, `ST-M2-10`.
5. DPO review `U-11`, `I-05`, `I-12` trước khi coi BR-06 là đạt.
6. Các Gap §13 của Technical Spec được nhóm quyết định (cài, bỏ, hoặc chấp nhận) và cập nhật cả hai tài liệu.

### 8.2. Suspension

Dừng test integration nếu `resort.sql` bị chạy nhầm lên database thật; dừng Playwright khi Tomcat không kết nối được DB (kết quả lỗi sẽ giả).

---

## 9. Ánh xạ ca của bản 1.0

| Mã 1.0 | Nội dung 1.0 | Xử lý ở 2.0 |
|---|---|---|
| `TC-UNIT-001` | Công thức giá theo Figma (`package × guest + villa × đêm`) | **Thay** bằng `U-01` (công thức mới, thuế + phí, không theo số khách) |
| `TC-UNIT-002` | Giảm giá và làm tròn | **Bỏ phần giảm giá** (không còn promo); làm tròn nằm ở `U-01` và `MoneyUtilTest` |
| `TC-UNIT-003` | Ngày trả phòng, biên ngày nhận | **Thay** bằng `U-03` (khách chọn ngày trả, tối đa 30 đêm) |
| `TC-UNIT-004` | Mã khuyến mãi | **Bỏ** — `PromoCodePolicy` là code chết (§13.7) |
| `TC-UNIT-005` | Máy trạng thái `BookingStatus` | **Giữ**, thêm `No-Show` → `U-05` |
| `TC-UNIT-006` | Mã booking ngẫu nhiên | **Bỏ** — mã tuần tự; kiểm tra công thức ở `I-07` (Gap §13.2) |
| `TC-UNIT-007` | `VillaStatusPolicy` | **Giữ**, đổi oracle theo `receptionistTargets` hiện tại → `U-06` |
| `TC-UNIT-008` | `IdDocumentValidator` | **Giữ**, đổi định dạng Passport 7–12, thêm Birth Certificate → `U-08` |
| `TC-UNIT-009` | `BookingPolicyConfig` | **Bỏ** — không có lớp này, hằng số cố định |
| `TC-UNIT-010`, `011` | `quote()` / `startDepositPayment()` dưới khoá | **Thay** bằng `U-01`, `U-02`, `I-01` (khoá chỉ ở `villa_category`) |
| `TC-UNIT-012`, `013` | Callback: chữ ký, số tiền, thất bại, gọi lặp, mất villa | **Thay** bằng `U-12` (không còn "mất villa" vì chưa gán villa) |
| `TC-UNIT-014` | Email sau commit | **Bỏ** — không có email (Gap §13.10) |
| `TC-UNIT-015` | Lễ tân chỉ thấy cờ sức khoẻ; số đã che | **Thay** bằng `U-11` (che số) và `E-08` (không có cờ) |
| `TC-UNIT-016` | Khai báo: mã hoá, giới hạn, khoá sau check-in | **Giữ** → `U-08`, `U-11`, `I-05` |
| `TC-UNIT-017` | Check-in decision table | **Giữ**, đổi theo điều kiện thật → `U-14` |
| `TC-UNIT-018` | UC09: EF09-1, bảo trì còn mở, hàng loạt | **Giữ** → `U-06`, `I-09` |
| `TC-UNIT-019`, `020` | Phạm vi nhìn thấy của thành viên; gắn tài khoản (`BF-NEW`) | **Bỏ** — chưa cài (Gap §13.1); `I-11` kiểm hợp đồng đọc |
| `TC-UNIT-021` | `VillaLifecycleJob` | **Thay** bằng `I-08` (`VillaLifecycleServiceImpl`) |
| `TC-UNIT-022` | Khung transaction: ánh xạ lỗi SQL Server | **Bỏ** — chưa có ánh xạ `1205`/`1222` (Gap §13.11) |
| `TC-INT-001` | 10 luồng tranh villa cuối | **Giữ** → `I-01` (tranh *suất* của loại villa) |
| `TC-INT-002` | Câu tồn kho trên DB thật | **Giữ** → `I-02` |
| `TC-INT-003` | Giữ chỗ 15′ | **Đổi** 30′ → `I-03` |
| `TC-INT-004` | Cọc ghi đủ folio / `Package Base` / `payment`, gọi lặp không nhân đôi | **Đổi**: cọc ghi `booking_payment`, folio mở lúc check-in → `I-04`, `I-06` |
| `TC-INT-005` | Callback sau khi hết hạn | **Thay** bằng `U-12` #9 và Gap §13.13 |
| `TC-INT-006` | Khai báo từng người | **Giữ** → `I-05` |
| `TC-INT-007` | Hai lễ tân, một villa | **Giữ** → `I-06` |
| `TC-INT-008`, `009` | Chống dò mã; hai thành viên tranh chỗ cuối | **Bỏ** (`BF-NEW`) |
| `TC-INT-010` | Job buổi sáng | **Giữ** → `I-08` |
| `TC-INT-011` | Hợp đồng `RoomBookingDao` cho M3/M4 | **Giữ** → `I-11` |
| `TC-INT-012` | Migration và rollback M2-MIG-001 | **Bỏ** — migration chưa bao giờ được áp; schema ở `resort.sql` (`I-07` kiểm schema) |
| `TC-E2E-001` | Luồng UC06 → UC07 | **Giữ** → `E-01`, `M2-FLOW-*` |
| `TC-E2E-002`, `003`, `004`, `005` | IDOR, `AuthFilter`, giả mạo giá / villa, callback giả | **Giữ** → `E-02`…`E-05` |
| `TC-E2E-006` | Lễ tân không thấy sức khoẻ, số giấy tờ đã che | **Giữ** → `E-08`, `U-11` |
| `TC-E2E-007` | SQL injection và XSS | **Giữ** → `E-07` |
| `TC-E2E-008` | Luồng nhóm xuyên module | **Bỏ phần "thành viên gắn tài khoản"**; phần xuyên module dựa vào `roomBookingId` của `M2-FLOW-04` (các spec M3–M6) |
| §5 Red-Green-Refactor Tracker, §8 Anti-Pattern | Bảng trạng thái, danh sách chống mẫu | **Bỏ** — không có bằng chứng lịch sử; nội dung còn đúng đã gộp vào §1.1 và §8.1 |

*Không có ca nào ở bản 2.0 được tuyên bố "đã Green" ngoài các dòng ghi nhãn "Đạt" ở §3.2 (thủ công, 09/11/2026).*
