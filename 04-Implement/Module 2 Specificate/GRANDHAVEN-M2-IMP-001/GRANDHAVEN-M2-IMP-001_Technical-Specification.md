# Module 2 — Retreat Package & Accommodation Booking
# Technical Specification — GRANDHAVEN-M2-IMP-001

| Thuộc tính | Giá trị |
|---|---|
| Document ID | GRANDHAVEN-M2-IMP-001 |
| Phiên bản | 2.0 — đối chiếu triển khai hiện tại (as-built) |
| Ngày cập nhật | 2026-11-10 |
| Mốc đối chiếu | Working tree `05-Development/TheGrandHeaven` và `03-Design/Database/resort.sql` (46 bảng) tại thời điểm cập nhật; HEAD `a14feafa` |
| Chủ sở hữu | Module 2 — FAL26-ISP392-IS2005-EIS-G4 |
| Tác giả bản 1.0 | Phan Hải Minh — soạn thảo |
| Người cập nhật bản 2.0 | Đối chiếu mã nguồn theo yêu cầu của thành viên Module 2 |
| Trạng thái | Chờ nhóm review; **không** phải chứng nhận chức năng đã nghiệm thu. DPO sign-off vẫn `[ ] Pending` (module ghi số CCCD / Hộ chiếu vào `residence_declaration`) |
| Tài liệu kiểm thử | [GRANDHAVEN-M2-TDD-001_Test-Specification.md](GRANDHAVEN-M2-TDD-001_Test-Specification.md) |
| Liên quan | `GHM2-IMP-001` (bản phác thảo 05/10, đã **bị thay thế**, xem đầu file đó) |

## Changelog

> **Policy 4.4 — Immutable History:** không xoá thông tin cũ. Mọi thay đổi ghi vào bảng này; các quyết định thiết kế của bản 1.0 không còn đúng được liệt kê ở Phụ lục A thay vì bị xoá lặng lẽ.

| Ngày | Phiên bản | Người thực hiện | Nội dung |
|---|---|---|---|
| 2026-10-06 | 1.0 | Phan Hải Minh | Tạo tài liệu lần đầu (bản **thiết kế** trước khi code): nguồn `UC-HAVEN-SPEC-2026` §4 (UC06–UC10), `Business_Rules.md`, Figma, AD 2.1–2.8, `WF02`, ERD; quyết định giảng viên 2026-10-05 (một khách đặt cho cả nhóm, thành viên gắn tài khoản bằng mã booking, khai báo lưu trú từng người, database sửa sau). 22 Logic Issue L1–L22, 8 ADR (ADR-M2-001…008), migration đề xuất M2-MIG-001 |
| 2026-11-10 | 2.0 | Đối chiếu as-built | Thay các contract dự kiến bằng tên class / method / URL / SQL / mã lỗi thực tế. Cấu trúc lại tài liệu (bỏ khung 17 mục của bản 1.0, theo mẫu `GRANDHAVEN-M5-IMP-001` v2.x). Cập nhật theo `resort.sql` hiện tại: tồn kho theo **loại villa**, villa vật lý gán lúc check-in; không còn mã khuyến mãi; thanh toán lúc đặt qua bảng `booking_payment` (cọc 50% hoặc trả đủ; VNPay sandbox, VietQR, quầy lễ tân); giữ chỗ 30 phút; folio mở lúc check-in; trạng thái `No-Show`; `arrival_waitlist`; khai báo lưu trú chi tiết theo form cổng dân cư / NA17; hủy booking phía khách; sổ booking và dashboard lễ tân. Ghi rõ phần của bản 1.0 **chưa được cài đặt** (`BF-NEW` gắn tài khoản bằng mã booking, email, migration M2-MIG-001, audit của job) ở §13 và Phụ lục A. Chuyển các mục ADR-M2-002…008 thành "quyết định đang áp dụng / đã thay" ở §3 |

---

## 1. Phạm vi và nguồn đối chiếu

Tài liệu mô tả **code hiện có**, không sửa hay thay thế use case specification gốc. Hành vi ghi dưới đây là hành vi quan sát từ source; chỗ chưa khớp với UC Spec hoặc với bản 1.0 được ghi ở §13 và Phụ lục A, **không** coi là đã được sửa.

Gốc project: `05-Development/TheGrandHeaven`. Các đường dẫn `src/java/...`, `web/...` tính từ gốc đó; `com.grandhaven.…` rút gọn thành tên class khi không gây nhầm.

Nguồn (theo thứ tự ưu tiên của `AGENTS.md` §9):

1. `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` — UC06–UC10.
2. `02-Requirement/SWP391-HOS-03.md` — Module 2.
3. `03-Design/Database/resort.sql` — 46 bảng, snake_case (bao gồm khối `SYNC BLOCK` S1…S22 ở cuối phần CREATE TABLE).
4. `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md`.
5. Controller, Service, DAO, DTO, JSP trong project.

> **Chú ý về "46 bảng":** `AGENTS.md` §3.3 còn ghi 31 bảng — đã cũ; `resort.sql` hiện có 46 bảng và `DROP` rồi tạo lại database `TheGrandHaven` mỗi lần chạy.

### 1.1. Ranh giới module

| Chức năng | Phạm vi trong code |
|---|---|
| **UC06** | Khách (không cần đăng nhập) duyệt gói, lọc theo mục tiêu / từ khoá / loại villa, xem chi tiết gói; duyệt danh mục villa (`/villas`) |
| **UC07** | Chọn ngày + số khách + loại villa + gói, nhập thông tin liên hệ, thanh toán **cọc 50% hoặc trả đủ** (VNPay sandbox hoặc VietQR), xác nhận booking |
| **UC07 include** "Process Online Deposit Payment" | `PaymentServiceImpl` + `BookingVnpayReturnServlet` (callback VNPay trình duyệt) |
| **UC08** | Lễ tân: bảng khách đến, khai báo lưu trú từng người, chọn villa vật lý, thu tiền tại quầy, check-in; walk-in; danh sách chờ; xác nhận no-show |
| **UC08 include** "Collect Residence Declaration Data" | `CheckInServiceImpl.addDeclaration()` |
| **UC09** | Lễ tân: bảng villa, đổi trạng thái front desk / housekeeping, cập nhật hàng loạt; job buổi sáng |
| **UC10** | Khách: My Bookings (5 nhóm), hủy booking (không hoàn tiền), lịch trình (`/itinerary`) |
| Bổ sung ngoài UC | Dashboard lễ tân (`/reception/dashboard`), sổ booking lễ tân (`/reception/bookings`) — đều chỉ đọc |
| **Chưa cài đặt** | `BF-NEW Link Account to Room Booking` (AD 2.8), email mã booking / chào mừng, chống dò mã — xem §13 |
| Ngoài phạm vi | Night Audit BR-12 (Module 6, `ReceptionNightAuditServlet` chỉ là nút gọi), checkout BR-13 (Module 5), `reported_to_authority` luôn `0` |

---

## 2. Kiến trúc và bản đồ mã nguồn

Kiến trúc theo ADR-001: `Controller → Service (Interface + Impl) → DAO (Interface + Impl) → Model`. Servlet khai báo URL bằng `@WebServlet`; filter khai báo trong `web/WEB-INF/web.xml`.

```text
com.grandhaven.controller.booking/        (13 file — Servlet cho cả màn hình khách và lễ tân)
  BrowsePackageServlet           /packages, /packages/detail, /experiences        UC06
  BrowseVillaServlet             /villas, /villas/detail                          UC06
  CreateBookingServlet           /booking/new|rooms|summary|pay|confirmation      UC07
  BookingPaymentServlet          /booking/payment                                 UC07 include
  BookingVnpayReturnServlet      /booking/vnpay/return                            UC07 include
  CheckInServlet                 /reception/arrivals[/...]                        UC08 (+ include)
  ManageVillaStatusServlet       /reception/villas[/...]                          UC09
  ReceptionDashboardServlet      /reception/dashboard                             UC08, UC09 (đọc)
  ReceptionBookingServlet        /reception/bookings[/detail]                     UC08 (đọc)
  ReceptionNightAuditServlet     /reception/night-audit                           Module 6 (chỉ đặt ở đây)
  ViewBookingServlet             /my-bookings, /my-bookings/cancel                UC10
  ItineraryServlet               /itinerary                                       UC10
  VillaSearchParams              (helper đọc tham số lọc villa)

com.grandhaven.service/                   Interface
  RetreatPackageService  BookingService  PaymentService  CheckInService
  VillaService  VillaStatusService  VillaLifecycleService
  StayService  ItineraryService  ReceptionBookingService  ReceptionDashboardService
com.grandhaven.service.impl/              *Impl tương ứng + MockPaymentGateway, VillaCatalogAssembler
com.grandhaven.dao/ + dao.impl/           BookingDao  RoomBookingDao  VillaDao  VillaStateDao
  ResidenceDeclarationDao  BookingPaymentDao  ArrivalWaitlistDao  ItineraryDao
  RetreatPackageDao  PackageVillaRateDao  VillaCategoryDao  VillaCategoryBookingInfoDao
  VillaCategoryImageDao  AmenityDao  PricingRuleDao  FolioDao (dùng chung với M5)
com.grandhaven.model/                     Booking  RoomBooking  RoomBookingMember  Villa  VillaCategory
  RetreatPackage  PackageVillaRate  PackageSpaInclusion  ResidenceDeclaration  BookingPayment
  PricingRule  VillaCategoryBookingInfo  VillaCategoryImage  Amenity  GuestProfile
com.grandhaven.util/                      lớp thuần (không cần DB)
  StayDatePolicy  PackageStayPolicy  BookingPriceCalculator  PricingPolicy  MoneyUtil
  VillaStatusPolicy  NoShowPolicy  DeclarationRules  IdDocumentValidator  CountryCatalog
  VietnamDeclarationCatalog  PackageFacilities  GuestCoverage  RoomSharing  BookingContinuation
  EncryptionUtil  VnpayGateway  VietQrGateway
com.grandhaven.constant/                  BookingStatus  RoomBookingStatus  FrontDeskStatus  HousekeepingStatus
  PaymentOption  PaymentMethod  PaymentStatus  IdDocumentType  Gender  ResidenceType  VisaStatus  ArrivalReadiness
com.grandhaven.filter/                    AuthFilter  CsrfProtectionFilter  VillaLifecycleListener (@WebListener)
com.grandhaven.exception/                 BusinessException (errorCode "M2-xxx" + HTTP status)
com.grandhaven.dto.request|response/      ~75 DTO gắn Module 2 (tên và vai trò ở §10.3)
com.grandhaven.spa.support.dao/           RoomBookingDao (+ Impl) của Module 3 — hợp đồng đọc `room_booking`, xem §9
```

Điểm khác với kế hoạch 1.0: **không** có `HealthProfileDao.countConsentedActive()` (lễ tân không thấy cả cờ sức khoẻ, xem §12.2), `StayService.linkAccount()`, `VillaLifecycleJob`/`BookingInventoryEngine`/`EmailService` riêng (thay bằng `VillaLifecycleServiceImpl`, `VillaDao.lockCategory()` và không gửi email); `NightAuditJob` thuộc Module 6.

Class thuần **có trong code nhưng không được gọi ở đâu** (chỉ còn là code chết, xem §13.7): `PromoCodePolicy`, `BookingCodeGenerator`.

---

## 3. Dữ liệu

### 3.1. Phân biệt ID và mã

| Tên | Bảng / cột | Ghi chú |
|---|---|---|
| `bookingId` | `booking.booking_id` | Một **villa = một booking**. Đặt nhiều villa một lần (tối đa `MAX_ROOMS = 5`) sinh nhiều booking dùng chung một lần thanh toán |
| `roomBookingId` | `room_booking.room_booking_id` | Suất ở của booking; "hub" mà M3, M4, M5, M6 neo vào. Một booking có đúng một `room_booking` |
| `villaCategoryId` | `villa_category` | Thứ khách đặt và thứ được **giữ chỗ** |
| `villaId` | `villa.villa_id` | Villa vật lý; `room_booking.villa_id` là `NULL` cho tới khi lễ tân gán lúc check-in |
| `bookingCode` | `booking.booking_code` | Cột **tính toán PERSISTED**: `GH-` + `booking_id` đệm 0 đủ 6 chữ số (ví dụ `GH-000041`), index duy nhất `UX_booking_code`. Trùng công thức `BookingDao.codeFor()`. **Tuần tự, đoán được** (xem §13) |
| `declarationId` | `residence_declaration.declaration_id` | Một dòng cho **mỗi người** lưu trú |
| `transaction_ref` | `booking_payment.transaction_ref` | Mã giao dịch gửi cổng (`BK…`) hoặc VietQR (`VQR…`) hoặc chứng từ quầy (`DESK-…`) |

### 3.2. Bảng Module 2 sở hữu (theo `resort.sql`)

| Bảng | Cột chính | Ràng buộc đáng chú ý |
|---|---|---|
| `retreat_package` | `package_code` (FS-01…, CR-06…), `package_group` (Villa Stay / Curated Retreat), `duration_days` (số đêm), `is_per_stay`, `is_base_package`, `total_price` (giá khởi điểm), `valid_from/valid_to`, `is_active`, `is_refundable`, `cancellation_policy`, `spa_privilege`, … | `CK_package_non_refundable (is_refundable = 0)`: mọi gói **không hoàn tiền**; `UQ_retreat_package_base`: chỉ một gói cơ bản (Bed & Breakfast); 18 gói seed |
| `package_goal` | `(package_id, goal_name)` | Một gói thuộc nhiều mục tiêu — nguồn của bộ lọc UC06 |
| `package_villa_rate` | `(package_id, villa_category_id)`, `net_price`, `occupancy_text`, `rate_highlights`, `included_benefits`, `rate_intro` | `net_price` `NULL` ở gói cơ bản = dùng `villa_category.base_price_per_night`. **Không có dòng = gói không bán ở loại villa đó** (thay cho giả định L9 của bản 1.0 "mọi gói đặt được mọi loại"). 43 dòng seed |
| `package_spa_inclusion` | `package_id, spa_service_id, quantity` | Buổi spa kèm gói (M3 đọc; hiển thị ở chi tiết gói) |
| `villa_category` | `base_price_per_night`, `max_occupancy`, `is_active`, nội dung catalog (`tagline`, `key_facts`, `room_features`, …) | 6 loại seed |
| `villa_category_booking_info`, `villa_category_image`, `villa_category_amenity`, `amenity` | Nội dung bước "Room details", ảnh, tiện nghi lọc | Chỉ đọc ở M2 |
| `pricing_rule` | `rule_code` `TAX` (10%), `SERVICE_CHARGE` (5%) | Giá hiển thị cho khách luôn đã gồm hai khoản này |
| `villa` | `villa_number`, `front_desk_status`, `housekeeping_status`, `is_active` | `CK_villa_front_status`: Vacant, Occupied, Departure, Expected Arrival, Out of Order, Out of Service; `CK_villa_housekeeping`: Clean, Dirty; `UQ_villa_id_category` cho FK ghép; 14 villa seed |
| `booking` | `guest_profile_id`, `package_id`, `check_in_date`, `check_out_date`, `booking_status`, `total_cost`, `tax_amount`, `service_charge_amount`, `guest_count`, `special_request`, `guest_details`, `created_at`, `booking_code` (tính toán) | `CK_booking_status`: Pending, Confirmed, Checked-In, Checked-Out, Cancelled, **No-Show**; `CK_booking_dates (check_out > check_in)` |
| `booking_payment` | `booking_id`, `payment_option` (Deposit / Full / Balance), `payment_method` (Credit Card / VNPay / Bank Transfer / Cash), `amount`, `payment_status` (Pending / Completed / Failed), `transaction_ref`, `failure_reason`, `paid_at` | Nguồn sự thật về tiền đã trả **lúc đặt**; không lưu số thẻ / CVV |
| `room_booking` | `booking_id`, `villa_category_id`, `villa_id` (NULL tới check-in), `assigned_villa_number`, `check_in_actual`, `status` | `CK_room_booking_status`: Reserved / Checked-In / Checked-Out; `CK_room_booking_assignment`: Reserved ⇒ `villa_id IS NULL`; Checked-In/Out ⇒ NOT NULL; FK ghép `(villa_id, villa_category_id)` bắt buộc villa **cùng loại** |
| `residence_declaration` | `room_booking_id`, `guest_name`, `id_type` (CCCD / Passport / Birth Certificate), `id_number_encrypted`, `id_number_hash`, `nationality`, `nationality_code`, `date_of_birth`, `gender`, `issuing_country_code`, `document_expiry_date`, địa chỉ + nghề nghiệp (khách VN), `temporary_residence_until` (khách nước ngoài), `reported_to_authority` | `UX_residence_booking_id_hash (room_booking_id, id_number_hash)` lọc `WHERE id_number_hash IS NOT NULL`: một giấy tờ chỉ khai một lần trong một villa; `IX_residence_id_hash` tra cứu liên booking; **không** còn `UQ` theo `room_booking` |
| `arrival_waitlist` | `room_booking_id`, `queued_by_account_id`, `queued_at`, `status` (Waiting / Assigned / Removed), `resolved_at` | `UX_arrival_waitlist_waiting`: tối đa một dòng `Waiting` cho một suất ở |
| `room_booking_member` | `room_booking_id`, `guest_profile_id`, `linked_at` | Tạo trong `SYNC [S1]`; M3, M4 **đọc**; **không có đoạn code nào ghi** (xem §13.1) |

### 3.3. Cột tương thích (SYNC BLOCK)

| Cột | Khối | Trạng thái |
|---|---|---|
| `booking.deposit_amount`, `booking.deposit_paid`, `booking.promo_code` | `[S5]` | Luôn `0` / `0` / `NULL`. `BookingDaoImpl.findById()` vẫn `SELECT` chúng. **Không** dùng để quyết định cọc — nguồn là `booking_payment` |
| `booking.booking_code` | `[S4]` | Cột tính toán (xem §3.1) |
| `folio.booking_paid`, `folio.deposit_paid` | `[S6]` | Giữ cả hai tên, đồng bộ giá trị (M5) |
| `payment.payment_type` | `[S7]` | Cho phép cả `Deposit` và `Booking Payment`; code M2 ghi `Deposit` |
| `booking_payment.payment_method`, `payment_status` | `[S14]` | Thêm `VNPay`, `Pending` cho database cũ |

### 3.4. Quy tắc dữ liệu và công thức

- **Tồn kho theo loại.** Số suất còn trống của loại villa C cho khoảng `[in, out)` = số villa `is_active = 1` và `front_desk_status NOT IN ('Out of Order', 'Out of Service')` của C − **số booking chồng nhau nhiều nhất trong một đêm** (booking `Pending`, `Confirmed`, `Checked-In` có `check_in_date < out AND check_out_date > in`). Đêm trả phòng của khách trước là đêm nhận phòng của khách sau (khoảng nửa mở). Code: `VillaDaoImpl.countFreeSlots()` (có khoá) và `countAvailableByCategory()` (hiển thị).
- **Giá.** `subtotal = netRate × (is_per_stay ? 1 : nights)`, làm tròn VND (`HALF_UP`, 0 chữ số); `tax = subtotal × 10%`; `serviceCharge = subtotal × 5%` (đều `HALF_UP`); `total_cost = subtotal + tax + serviceCharge`. `netRate`: gói cơ bản (hoặc `net_price IS NULL`) → `villa_category.base_price_per_night`; còn lại `package_villa_rate.net_price`. **Giá không phụ thuộc số khách**, không có giảm giá. Code: `BookingPriceCalculator.quote()`, `PackageStayPolicy.netRate()`, `PricingPolicy`. Giá luôn tính lại ở server từ DB (`BookingServiceImpl.validateAndPrice()`); request không mang giá.
- **Số đêm.** Khách chọn ngày nhận **và** ngày trả (bản 1.0 là "ngày trả = ngày nhận + duration_days"). `StayDatePolicy.validateStay()`: nhận phòng không ở quá khứ, không quá 365 ngày tới; trả > nhận; tối đa `MAX_NIGHTS = 30` đêm. `PackageStayPolicy.fitsLength()`: gói `is_per_stay = 1` phải **đúng** `duration_days` đêm, gói còn lại **tối thiểu** `duration_days` đêm; `withinValidity()`: cả kỳ nằm trong `valid_from … valid_to`.
- **Thanh toán lúc đặt.** `PaymentOption.DEPOSIT` = 50% `total_cost`, `FULL` = 100% (`MoneyUtil.round`, `HALF_UP`); `BALANCE` chỉ dùng ở quầy (thu số còn lại). Không hoàn tiền (xem §8).
- **Đã đặt cọc.** `ArrivalRowResponse.isDepositReceived()` ⇔ `total_cost > 0` **và** tổng `booking_payment` `Completed` ≥ `total_cost / 2`. `balanceDue = max(0, total_cost − paid)`.
- **Giữ chỗ.** Booking `Pending` giữ suất **30 phút** (`BookingServiceImpl.PAYMENT_HOLD_MINUTES`), tính từ `booking.created_at` theo đồng hồ database. Quá hạn bị chuyển `Cancelled` **lười** bởi `BookingDao.cancelExpiredPending(30)` — gọi ở đầu `create()`, `loadPaymentPage()` và `StayService.getMyBookings()`. Không có cột `hold_expires_at` ở `booking` (cột cùng tên trong `resort.sql` thuộc `spa_session` / `extra_fb_order`).
- **Giá trị tiền** luôn là **VND**, không chữ số thập phân (`MoneyUtil`; `README.md` mục Currency).

---

## 4. UC06 — Duyệt và lọc gói retreat

| Mục | Giá trị |
|---|---|
| URL (GET, công khai) | `/packages` (danh sách + lọc), `/packages/detail?id=…`, `/experiences` (cùng servlet), `/villas`, `/villas/detail?id=…` |
| Controller | `BrowsePackageServlet`, `BrowseVillaServlet` (+ `VillaSearchParams` đọc tham số) |
| Service | `RetreatPackageService`: `searchActivePackages(goal, keyword, villaCategoryId)`, `getActiveGoalCategories()`, `getPackageDetail(id)`, `getAllRates()`, `getStartingPrices()`; `VillaService.searchCatalog(criteria, checkIn, checkOut, onlyAvailable)`, `getAvailability()` |
| DAO | `RetreatPackageDaoImpl.searchActivePackages()` |
| Dữ liệu | `retreat_package` (`is_active = 1`), `package_goal`, `package_villa_rate`, `villa_category` |

Hành vi:

- Bộ lọc gói: mục tiêu (`goal_name` phải thuộc `getActiveGoalCategories()`, sai → `M2-001` "Unknown retreat goal."), từ khoá tên gói (chuẩn hoá, giới hạn 100 ký tự → `M2-001`, **escape `%`, `_`, `[`** trước khi `LIKE … ESCAPE '\'`), loại villa (`EXISTS package_villa_rate`).
- Giá khởi điểm hiển thị = giá thấp nhất trong `package_villa_rate` (`getStartingPrices()`), đã bao gồm thuế và phí dịch vụ khi tới bước đặt.
- Chi tiết gói (`PackageDetailResponse`): nội dung `retreat_package`, các dòng `package_villa_rate`, buổi spa kèm (`package_spa_inclusion`), tiện ích (`PackageFacilities`).
- Danh mục villa: `VillaSearchCriteria` (từ khoá, số khách, số phòng ngủ tối thiểu, khoảng giá, tiện nghi, sắp xếp) — mọi giá trị bind tham số; có chế độ chỉ hiện loại còn suất cho khoảng ngày.
- **Không** có bước gợi ý thay thế khi hết kết quả như AF06-1 của bản 1.0 (xem §13).

## 5. UC07 — Đặt gói, chọn villa và thanh toán

### 5.1. Các bước và URL

| Bước | URL | Quyền | Ghi chú |
|---|---|---|---|
| 1 Select your stay | `GET /booking/new` | Công khai | Ngày nhận/trả, số villa (≤ 5), số khách mỗi villa (≤ `MAX_GUESTS_PER_ROOM = 6`, **gồm cả trẻ em 2–12 tuổi**; mỗi villa phải có ít nhất **một người lớn**, `M2-001`). Wizard **không lưu trạng thái**: villa đã chọn đi theo các tham số lặp `room=<villaCategoryId>:<packageId>:<tổng khách>:<trẻ em>`. Ngày sai → thông báo, không tạo dữ liệu |
| 2 Select room & rate | `GET /booking/rooms` | Công khai | `RoomSelectionResponse` → `RoomOptionResponse` → `RateOptionResponse`: mỗi loại villa còn suất kèm gói bán được và giá cuối; hết chỗ → `Alternatives` (AF07-1) |
| 3 Details / Summary | `GET`/`POST /booking/summary` | **Guest** (chưa đăng nhập → `/auth/login?continue=…`) | Họ tên, SĐT, e-mail, quốc gia, tên từng khách, yêu cầu đặc biệt (≤ 1000 ký tự), phải chấp nhận điều khoản (`M2-NEG-01.C`) |
| 4 Tạo booking | `POST /booking/pay` | Guest | Gọi `BookingService.createBookings()`, redirect `GET /booking/payment?ids=…` |
| 5 Thanh toán | `GET`/`POST /booking/payment` | Guest sở hữu booking (xem IDOR ở §12) | Chọn `option` (DEPOSIT/FULL) và `method` |
| 6 Callback VNPay | `GET /booking/vnpay/return` | Guest sở hữu | Xác minh chữ ký, đổi `Pending → Confirmed`. `vnp_ReturnUrl` luôn là `<context>/payments/vnpay/return` (servlet của M5, dùng chung cho checkout); servlet đó **chuyển tiếp** mọi `vnp_TxnRef` bắt đầu bằng `BK` sang `/booking/vnpay/return` kèm nguyên query string |
| 7 Xác nhận | `GET /booking/confirmation?ids=…` | Guest | `BookingConfirmationResponse` + số tiền đã trả |

`BookingContinuation` giữ lại đường dẫn đang làm dở qua màn hình đăng nhập (chỉ chấp nhận đường dẫn nội bộ).

### 5.2. Tạo booking — `BookingServiceImpl.create()`

Một transaction cho toàn bộ villa trong lần gửi (`READ COMMITTED`, `autoCommit = false`):

1. `StayDatePolicy.validateStay()`; 1 ≤ số villa ≤ 5; kiểm tra thông tin liên hệ (`M2-012`: e-mail, SĐT `^[0-9 ()-]{6,20}$`, đủ tên mỗi khách).
2. `BookingDao.cancelExpiredPending(30)` — nhả suất của booking `Pending` quá hạn.
3. Với **từng villa**, tính giá trước khi chạm DB (`validateAndPrice`): sức chứa (`M2-006`), gói tồn tại (`M2-002`), gói bán ở loại villa đó (`M2-008`), độ dài kỳ ở (`M2-007`), hiệu lực gói (`M2-009`), rồi `BookingPriceCalculator.quote()`.
4. Trong transaction: tìm/ tạo `guest_profile` của tài khoản → với mỗi villa: `VillaDao.lockCategory()` (**khoá `villa_category` bằng `UPDLOCK, HOLDLOCK, ROWLOCK`**, mutex theo loại) → kiểm tra lại loại villa và gói còn bán (`M2-004`, `M2-002`) → `VillaDao.countFreeSlots()` < 1 thì `M2-005` → `INSERT booking` (`Pending`, `guest_count`, `guest_details` = dòng "Booker: …" + "Guest n: …") → `INSERT room_booking` (`Reserved`, `villa_id = NULL`).
5. `COMMIT`; lỗi bất kỳ → `ROLLBACK` toàn bộ (không có booking nào được tạo).

Walk-in dùng cùng `create()` nhưng trạng thái khởi tạo `Confirmed` (`createConfirmedBookings()`).

### 5.3. Thanh toán — `PaymentServiceImpl`

Số tiền một lần thanh toán = `PaymentOption.amountOf(total)` cho từng booking; mỗi booking một dòng `booking_payment`.

| Phương thức trên UI | Luồng | Trạng thái |
|---|---|---|
| `CREDIT_CARD` | `startVnpayPayment()` → ghi `booking_payment` (`VNPay`, `Pending`, `transaction_ref = BK{accountId}O{D|F}I{ids base36}X{uuid}`) → `VnpayGateway.createPaymentUrl()` → **redirect sang VNPay sandbox** (không có form thẻ nội bộ) | Booking vẫn `Pending` tới khi callback ký đúng |
| `BANK_TRANSFER` | `startVietQrPayment()` → ghi `booking_payment` (`Bank Transfer`, `Pending`, `VQR{id}R{accountId}X{uuid}`) → `VietQrGateway.create()` → trang `booking-vietqr.jsp` hiện QR (số tiền chính xác, VND) | **Không có xác nhận tự động.** Booking vẫn `Pending` và hết hạn sau 30 phút, trừ khi lễ tân ghi nhận tại quầy (§6.4). Không có trang nào của khách tự đánh dấu "đã chuyển" |
| Phương thức khác | `PaymentServiceImpl.pay()` → `MockPaymentGateway` (kiểm tra Luhn, thẻ kết thúc `0002` bị từ chối) | `MockPaymentGateway.supports()` chỉ cho `CREDIT_CARD`/`BANK_TRANSFER`, mà servlet đã rẽ nhánh hai giá trị đó trước → nhánh này **không với tới được từ UI** (code chết, xem §13.7) |

Callback VNPay — `handleVnpayCallback(params, expectedAccountId)`:

1. `VnpayGateway.verify()` (HMAC-SHA512 trên các tham số `vnp_*`) sai → `M2-023`.
2. `vnp_TxnRef` phải khớp mẫu `BK{accountId}O{D|F}I{ids}X…`; tài khoản trong phiên phải **trùng** `accountId` trong tham chiếu, ngược lại `M2-024` (403, BR-03).
3. Một transaction: `findByTransactionReferenceForUpdate()` khoá các dòng `Pending` của tham chiếu; số dòng, `booking_id`, `payment_option`, `payment_method = VNPay` phải khớp tham chiếu (`M2-023`).
4. Đã `Completed` hết → trả thành công, **không ghi gì** (idempotent: F5 / gọi lặp).
5. `vnp_Amount / 100` phải bằng tổng `amount` (`M2-023`).
6. `vnp_ResponseCode = 00` **và** `vnp_TransactionStatus = 00`: với từng booking `compareAndSetStatus(Pending → Confirmed)` (0 dòng ⇒ `M2-022` "đã quá hạn / không còn thanh toán được") rồi `updatePendingByTransactionReference(Completed)`; ngược lại ghi `Failed` + `failure_reason`, redirect về `/booking/payment?error=…` để thử lại.

Khác với bản 1.0: **không** tạo folio, `folio_line_item 'Package Base'` hay `payment 'Deposit'` ở bước này (folio mở lúc check-in, §6.3); **không** có IPN máy-chủ-tới-máy-chủ ở M2 (callback là redirect của trình duyệt, kèm kiểm tra phiên); **không** thử villa khác khi mất villa vì villa chưa được gán.

### 5.4. Trạng thái booking

```mermaid
stateDiagram-v2
    [*] --> Pending : createBookings (giữ suất 30')
    [*] --> Confirmed : createWalkIn (trả đủ tại quầy)
    Pending --> Confirmed : callback VNPay hợp lệ / ghi nhận thanh toán tại quầy
    Pending --> Cancelled : quá 30' (cancelExpiredPending) / khách hủy
    Confirmed --> CheckedIn : lễ tân check-in (§6.3)
    Confirmed --> Cancelled : khách hủy (không hoàn tiền)
    Confirmed --> NoShow : lễ tân xác nhận (sau 20:00 ngày đến hoặc các ngày sau)
    CheckedIn --> CheckedOut : Module 5 (checkout)
```

`BookingStatus.canTransitionTo()` mã hoá đúng đồ thị trên. Mọi chuyển trạng thái do M2 làm đều qua `BookingDaoImpl.compareAndSetStatus(conn, id, from, to)` (`UPDATE … WHERE booking_status = <from>`), nên hai thao tác đồng thời chỉ một bên thắng. `room_booking.status`: `Reserved → Checked-In` (M2, `markCheckedIn`) `→ Checked-Out` (M5). **`room_booking` của booking `Cancelled`/`No-Show` vẫn `Reserved`** — mọi câu tồn kho phải lọc theo `booking_status`, không theo `room_booking.status`.

---

## 6. UC08 — Lễ tân: khách đến, khai báo, check-in

Tất cả URL dưới `/reception/*`: `AuthFilter` chỉ cho `receptionist` và `admin` (Manager **không** vào được, khác bản 1.0). Mọi POST đi qua `CsrfProtectionFilter` (`csrf.mode = enforce`). Servlet: `CheckInServlet`.

### 6.1. Bảng khách đến

`GET /reception/arrivals?date=&q=&readiness=&categoryId=&group=&open=<bookingId>` → `CheckInService.getArrivalBoard(date, ArrivalFilter)` (`ArrivalBoardResponse`: danh sách `ArrivalRowResponse`, đếm theo `ArrivalReadiness`). Các link cũ `/reception/arrivals/booking?id=|code=`, `/reception/arrivals/assignment` chuyển hướng về `?open=<id>` (một workspace duy nhất; `code` tra theo mã `GH-…` qua `findBookingId()`).

`ArrivalReadiness` (`CheckInServiceImpl.readinessOf()`), thứ tự ưu tiên từ trên xuống:

| Giá trị | Điều kiện |
|---|---|
| `NO_SHOW` | `booking_status = No-Show` |
| `CHECKED_IN` | `Checked-In` |
| `DEPOSIT_DUE` | chưa `Confirmed` hoặc chưa đủ 50% (EF08-2) |
| `IN_REVIEW` | số tờ khai < `guest_count` |
| `VILLA_HOLD` | không có villa `Vacant + Clean` cùng loại (EF08-1) |
| `BALANCE_DUE` | còn số dư phải thu |
| `READY` | còn lại |

Nhóm lọc `group`: `waiting`, `checked`, `payment`. Danh sách phụ: quá hạn (`getOverdueArrivals()`), đang ở, trả phòng hôm nay.

### 6.2. Khai báo lưu trú từng người — `CheckInServiceImpl.addDeclaration()`

`POST /reception/arrivals/declaration` (BR-06; ADR-M2-007 còn hiệu lực). Chỉ khi booking `Confirmed` **và đúng ngày đến** (`M2-016` nếu không — khai báo cần đối chiếu giấy tờ gốc tại quầy).

Quy tắc (`DeclarationRules.validate()`, `IdDocumentValidator`):

- Tên 1–150 ký tự; ngày sinh hợp lệ (không quá 120 tuổi); giới tính; quốc tịch và nước cấp giấy tờ lấy từ `CountryCatalog` (mã ISO 3166-1 alpha-2).
- Khách **Việt Nam**: CCCD hoặc Passport; dưới 14 tuổi (`CHILD_UNDER_AGE`) được dùng thêm giấy khai sinh. **Khách nước ngoài**: chỉ Passport.
- Số giấy tờ: CCCD đúng 12 chữ số; Passport `[A-Z0-9]{7,12}` (bản 1.0 ghi 6–20); giấy khai sinh 3–20 ký tự `[A-Z0-9/-]`. Passport bắt buộc có ngày hết hạn; giấy tờ phải còn hạn tại ngày nhận phòng.
- Khách VN: bắt buộc lý do lưu trú (`VietnamDeclarationCatalog`), tỉnh/thành và xã/phường (danh mục khi địa chỉ ở VN), tuỳ chọn nghề nghiệp / nơi làm việc / SĐT / dân tộc. Khách nước ngoài (form NA17): bắt buộc `temporary_residence_until` ≥ ngày trả phòng.
- Một giấy tờ **không** xuất hiện hai lần trong cùng villa (`id_number_hash`, `M2-017`; cả khi hai máy cùng lưu: bắt lỗi SQL 2601/2627). Cùng một người **được** khai ở nhiều villa (người đặt nhiều phòng); giao diện chỉ cảnh báo (`findOtherBookingsOfBooker`, `findRowsSharingDocument`).
- Tối đa `guest_count` tờ khai (`M2-018`). Đủ `guest_count` tờ **và** có ít nhất một khách ≥ 18 tuổi (`M2-015`) mới check-in được.

Bảo vệ dữ liệu (BR-06, Data BR #5):

- Số giấy tờ mã hoá `EncryptionUtil.encrypt()` (AES-256-GCM, khoá `AES_SECRET_KEY`) **ở Service** trước khi DAO ghi; `id_number_hash` = `EncryptionUtil.fingerprint()` (HMAC-SHA256) để chặn trùng vì IV ngẫu nhiên làm bản mã không so sánh được.
- Màn hình chỉ hiện `•••• + 4 ký tự cuối` (`maskedNumber()`; DTO bỏ `idNumberEncrypted`).
- `POST /reception/arrivals/declaration/reveal` (`revealDeclarationNumber()`) giải mã **toàn bộ số** cho đúng booking đang mở: ghi `audit_log` **trong cùng transaction trước khi** trả số, trả `Cache-Control: no-store`, không redirect, không lưu session. Bản 1.0 ghi "không có chức năng xem lại số đầy đủ" — đã thay đổi.
- `POST …/declaration/lookup` (`findPriorDeclarations()`): tra người theo giấy tờ trong các booking khác (kết quả che số), cũng ghi `audit_log` (không kèm số). Số nhập qua POST nên không vào URL/log truy cập.
- `POST …/declaration/remove` (`removeDeclaration()`): xoá tờ khai **chưa check-in** (`ResidenceDeclarationDao.deleteBeforeCheckIn()`), `audit_log` `DELETE`. Sau check-in không có đường xoá.
- Không log số giấy tờ; `audit_log.details` chỉ có mã booking.

### 6.3. Chọn villa và điều kiện check-in — `CheckInServiceImpl.checkIn()`

`POST /reception/arrivals/check-in` (`bookingId`, `villaId`). Lần lượt kiểm tra, dừng ở lỗi đầu tiên:

| # | Điều kiện | Lỗi |
|---|---|---|
| 1 | Booking tồn tại | `M2-010` (404) |
| 2 | `Pending`, hoặc `Confirmed` mà chưa đủ 50% (EF08-2) | `M2-013` |
| 3 | `booking_status = Confirmed` | `M2-017` |
| 4 | `check_in_date = hôm nay` | `M2-016` |
| 5 | Đủ `guest_count` tờ khai | `M2-015` |
| 6 | Có người ≥ 18 tuổi trong villa | `M2-015` |
| 7 | **Số dư = 0** (phần còn lại thu lúc check-in, §6.4) | `M2-013` |
| 8 | Có chọn `villaId` | `M2-014` |
| 9 | Villa tồn tại, `is_active`, **cùng loại** với booking | `M2-014` |
| 10 | `VillaStatusPolicy.canCheckIn()` — `Vacant`/`Expected Arrival` **và** `Clean` (BR-11, Data BR #11) | `M2-014` |

Rồi một transaction: `VillaDao.hasOverlap()` (villa đã được booking khác chiếm trong khoảng ngày → `M2-014`) → `compareAndSetStatus(Confirmed → Checked-In)` (thua → `M2-017`) → `VillaDao.occupy()` (villa → `Occupied`; 0 dòng ⇒ `M2-014`) → `RoomBookingDao.markCheckedIn()` (gán `villa_id`, `assigned_villa_number`, `check_in_actual`) → `ArrivalWaitlistDao.resolve(…, 'Assigned')` → **`FolioDao.openIfAbsent()`** (BR-07: mở `folio` `Open` với `total_package_cost`, `booking_paid`, `balance_due`; nếu mới tạo thì sao chép các `booking_payment` `Completed` thành `payment` kiểu `Deposit`) + `audit_log`. `COMMIT`; sau đó `audit_log` `UPDATE booking#<id>`.

Danh sách villa chọn được: `VillaDao.findEligibleForCheckIn(categoryId)` (villa `is_active`, cùng loại, `front_desk_status IN ('Vacant','Expected Arrival')`, `housekeeping_status = 'Clean'`, không có `room_booking` `Checked-In` đang nằm trong villa đó). Lúc bấm check-in, `hasOverlap()` còn kiểm tra thêm khoảng ngày.

### 6.4. Thu tiền tại quầy, walk-in, danh sách chờ, no-show

| Chức năng | URL (POST) | Service | Quy tắc |
|---|---|---|---|
| Thu tiền | `/reception/arrivals/payment` | `recordDeskPayment()` | `option` = DEPOSIT/FULL cho booking `Pending` (→ `Confirmed` bằng CAS, `M2-022` nếu thua) hoặc `BALANCE` cho booking `Confirmed`/`Checked-In` đã đủ cọc (`M2-013` nếu chưa; `M2-017` nếu hết số dư). Phương thức tại quầy: **Cash hoặc Credit Card** (POS) — `M2-020` nếu khác. Chứng từ `DESK-{CASH|POS|BANK|VNPAY}-yyMMddHHmmss-{bookingId}`, `payment_status = Completed` |
| Walk-in (AF08-1) | `/reception/arrivals/walk-in` | `createWalkIn()` | Tìm khách theo e-mail (phải là tài khoản **Guest**, `M2-021` nếu không), nhận phòng **hôm nay**, `nights` ≥ 1, **bắt buộc trả đủ** (`FULL`; `M2-020`), phương thức Cash / Credit Card / Bank Transfer. Booking `Confirmed` ngay, kèm một dòng `booking_payment` |
| Danh sách chờ (AF08-2) | `/reception/arrivals/waitlist` (`action=remove` để bỏ) | `addToWaitlist()` / `removeFromWaitlist()` | Chỉ cho booking `Confirmed` đến **hôm nay** (`M2-016`) và chỉ khi **không còn** villa `Vacant + Clean` cùng loại (còn → `M2-017`, gán luôn). Có thứ tự (`queued_at`), mỗi suất một dòng `Waiting` |
| No-show | `/reception/arrivals/no-show` | `markNoShow()` | `NoShowPolicy.canConfirm()`: chỉ khi ngày đến đã qua, hoặc là hôm nay **từ 20:00** (`CONFIRMABLE_FROM`), ngược lại `M2-026`. CAS `Confirmed → No-Show` (suất được nhả, khách rời danh sách chờ), tiền cọc **giữ lại, không hoàn**; `audit_log` ghi số tiền giữ. Hệ thống **không tự** đánh dấu no-show |

### 6.5. Dashboard và sổ booking (chỉ đọc)

- `GET /reception/dashboard?view=week|month&date=&day=&tab=` — `ReceptionDashboardService.getDashboard()`/`getCalendar()` (lịch tuần / tháng): số khách đến, sẵn sàng, trả phòng, còn số dư, villa trống/bẩn/khoá, khách đang ở, booking `Pending`, người chờ; chỉ số cảnh báo.
- `GET /reception/bookings`, `/reception/bookings/detail?id=` — `ReceptionBookingService.search()`/`getDetail()`: lọc theo từ khoá (mã, tên người đặt, tên khách đã khai), trạng thái, loại villa, khoảng ngày; phân trang `PAGE_SIZE = 10`. Chi tiết **không** hiện giá trị giấy tờ (chỉ tên, loại giấy, quốc tịch).
- Giao diện lễ tân dùng chung bản dịch `assets/js/i18n-reception.js`.

---

## 7. UC09 — Quản lý trạng thái villa

`ManageVillaStatusServlet` — `GET /reception/villas` (lọc: từ khoá, loại, trạng thái front desk, housekeeping, phân trang 20; `?villa=<id>` mở khung chi tiết + lịch sử của một villa); `POST /reception/villas/status` (`villaId`, `axis` = front desk | housekeeping, `to`), `POST /reception/villas/update` (đổi housekeeping và/hoặc front desk trong một lần gửi), `POST /reception/villas/bulk-clean`, `POST /reception/villas/bulk-available`. Service: `VillaStatusService.getBoard()`, `getVillaDetail()`, `changeStatus()`, `bulkMarkClean()`, `bulkMakeAvailable()`; `VillaDao.findBoard()`, `countStatusMatrix()`, `findAttentionVillas()`, `findHistory()`.

### 7.1. Hai chiều trạng thái (ADR-M2-006 còn hiệu lực)

`villa.front_desk_status` (Vacant, Occupied, Departure, Expected Arrival, Out of Order, Out of Service) và `villa.housekeeping_status` (Clean, Dirty) độc lập. `VillaStatusPolicy` là lớp thuần dùng cho cả check-in và UC09.

| Ai | Chiều | Chuyển | Điều kiện |
|---|---|---|---|
| Lễ tân (UC09) | Housekeeping | `Clean ↔ Dirty` | Luôn được (`canReceptionistChangeHousekeeping`: khác trạng thái hiện tại) |
| Lễ tân, hàng loạt (AF09-1) | Housekeeping | `Dirty → Clean` | `bulkMarkClean()` |
| Lễ tân, hàng loạt | Cả hai | → `Vacant + Clean` | `bulkMakeAvailable()` — từng villa CAS riêng; villa đổi giữa chừng bị đếm "bỏ qua" (`M2-017`) |
| Lễ tân | Front desk | tới `Vacant`, `Out of Service`, `Out of Order` | `receptionistTargets()`: chỉ khi **không có khách `Checked-In`** và (nếu villa đang OOS/OOO) **không còn `maintenance_report` chưa `Resolved`** (BR-09) |
| Lễ tân | Front desk | `Occupied ↔ Departure` | Chỉ khi có khách đang ở: `Occupied → Departure` khi ngày trả phòng là hôm nay/đã qua; `Departure → Occupied` (gia hạn) |
| Check-in (M2) | Front desk | → `Occupied` | `VillaDao.occupy()` |
| Job buổi sáng | Front desk | `Vacant → Expected Arrival`, `Occupied → Departure`, `Expected Arrival → Vacant` (cờ thừa) | §7.2 |
| Checkout (M5), Night Audit/dọn phòng/bảo trì (M6) | — | phần còn lại | Ngoài M2 |

`Occupied` và `Expected Arrival` **không** đặt tay được. Chuyển không nằm trong bảng → `M2-017`; trạng thái lạ → `M2-001`. EF09-1: villa có khách bên trong chỉ đổi theo `Occupied ↔ Departure`, mọi đích khác báo `M2-017` kèm tên khách và ngày trả phòng. Mỗi thay đổi ghi `audit_log` (`UPDATE`, `villa#<số villa>`; lỗi ghi audit chỉ log `WARNING`, không huỷ thao tác).

> Khác bản 1.0 (L14): lễ tân **được** đặt `Out of Service`/`Out of Order` cho villa trống; bản 1.0 dành việc này cho Module 6. Villa bị `Out of Order`/`Out of Service` bị loại khỏi tồn kho tức thì (§3.4), không phân biệt hôm nay hay ngày tương lai như Data BR #14 ở bản 1.0.

### 7.2. Job buổi sáng — `VillaLifecycleServiceImpl.runMorningJob(today)`

Một transaction, ba lệnh `UPDATE` idempotent (Data BR #15, #16), trả `{released, arrivals, departures}`:

1. `releaseExpectedArrivals()`: `Expected Arrival → Vacant` với villa vượt quá số booking `Confirmed` cần đến hôm nay (theo loại, ưu tiên bỏ cờ villa `Dirty` trước).
2. `markExpectedArrivals()`: mỗi loại có **N** booking `Confirmed` đến hôm nay chưa check-in thì N villa `Vacant` của loại đó được gắn `Expected Arrival` (villa `Clean` trước; villa `Dirty` cũng được để housekeeping thấy cảnh báo). Villa vật lý vẫn chỉ gán lúc check-in nên villa được **chọn theo loại**, không theo booking.
3. `markDepartures()`: `Occupied → Departure` nếu có `room_booking` `Checked-In` với `check_out_date = hôm nay`.

Lịch chạy: `VillaLifecycleListener` (`@WebListener`) chạy `runIfDue()` sau 5 giây khi khởi động rồi **mỗi 60 giây**; `runIfDue()` tự quyết dựa trên giờ thật: chỉ chạy từ `05:00` (`grandhaven.villa.morningTime`, JVM property `HH:mm`), nhiều nhất một lần mỗi 30 giây, và các màn hình lễ tân cũng gọi nó để trang luôn thể hiện ngày hiện tại. **Không** ghi `audit_log` (không có tài khoản `SYSTEM` nào cho M2 — tài khoản `system@thegrandhaven.local` do M6 thêm cho Night Audit), **không** gọi `cancelExpiredPending()` (việc đó làm lười ở §3.4).

---

## 8. UC10 — My Bookings, hủy booking và lịch trình

| URL | Quyền | Chức năng |
|---|---|---|
| `GET /my-bookings` | Guest (`AuthFilter`) | `StayService.getMyBookings()` → `MyBookingsResponse` gồm 5 nhóm theo `MyBookingCardDto.getGroup()`: `staying` (`Checked-In`), `pending`, `upcoming` (`Confirmed`, chưa quá ngày trả), `past`, `cancelled` (gồm `No-Show`). Mỗi thẻ có mã `GH-…`, villa đã gán (nếu có), các khoản đã trả, số dư, và với `Pending` số giây còn giữ chỗ |
| `POST /my-bookings/cancel` | Guest | `StayService.cancelBooking(accountId, bookingId, confirmEmail, acknowledged)`; `GET` chuyển về `/my-bookings` |
| `GET /itinerary?bookingId=&stay=` | Người đã đăng nhập (`AuthFilter` chỉ yêu cầu đăng nhập; dữ liệu lấy theo `accountId` của phiên) | `ItineraryService.getItinerary(accountId, bookingId)` → `ItineraryResponse`/`ItineraryDayDto`/`ItineraryItemDto` |

Hủy booking (**không có trong bản 1.0**): chỉ `Pending` hoặc `Confirmed` (`isCancellable()`), booking phải thuộc `guest_profile` của người đang đăng nhập (`findMyBooking`; không thấy → `M2-010`). Khách phải tick xác nhận "không hoàn tiền" (`M2-025`) và gõ lại **đúng e-mail tài khoản** (`M2-023`). CAS `status → Cancelled` (thua → `M2-024`); `audit_log` ghi số tiền đã trả "không hoàn". Mọi gói đều không hoàn tiền (`CK_package_non_refundable`).

Lịch trình: ngày nhận/trả phòng (`ARRIVAL`/`CHECK_OUT`), buổi spa (M3; qua `SpaSessionService` khi có, nếu không thì `ItineraryDao.findSpaSessions()` chỉ đọc), bữa ăn (M4, `ItineraryDao.findMeals()`). Yoga ngoài phạm vi. Chọn được booking `Checked-In` hoặc `Confirmed` của chính tài khoản.

Phạm vi nhìn thấy: **chỉ người đặt** (`booking.guest_profile_id`) xem được booking. Không có phạm vi "thành viên đã gắn tài khoản" vì `BF-NEW` chưa cài (§13.1).

## 9. Hợp đồng đọc `room_booking` cho Module 3 / Module 4

Bản 1.0 hứa `RoomBookingDao.findActiveStayForGuest()`, `findMembers()`, `isMemberOfStay()`, `searchActiveStays()`. Hiện có **hai** DAO cùng tên `RoomBookingDao`:

| DAO | Package | Người dùng | Ghi chú |
|---|---|---|---|
| `RoomBookingDao` | `com.grandhaven.dao` | M2, M4 | `insert`, `markCheckedIn`, `findById`, `findByBookingId`, `updateStatus`, `updateCheckOutActual`, `findActiveStayForGuest`, `searchActiveStays`, `findActiveStayDetailForGuest`, `findActiveStayDetailsForGuest` (mọi phòng `Checked-In` mà tài khoản là người đặt **hoặc** có dòng `room_booking_member`) |
| `RoomBookingDao` | `com.grandhaven.spa.support.dao` | M3 | Bản của M3 (`ActiveStay`, `StayMember`, `StaySearchRow`, `DeclaredGuest`): `findMembers`, `isMemberOfStay`, tìm villa đang ở theo người đặt / số villa / mã booking |

Cả hai `JOIN room_booking_member` nhưng bảng này **không có dòng nào** (không đoạn code nào `INSERT`; `resort.sql` cũng không seed) nên trên thực tế "thành viên" chỉ là **người đặt**; khách đi cùng được M3/M4 nhận diện qua `residence_declaration` (người chỉ có tên, không tài khoản: `spa_session.recipient_declaration_id`, `health_profile.declaration_id`). Việc trùng tên class ở hai package là nợ kỹ thuật cần nhóm thống nhất (§13.6).

---

## 10. Contract thực tế

### 10.1. Service

| Interface | Phương thức (chữ ký rút gọn) | UC / BR |
|---|---|---|
| `RetreatPackageService` | `getActivePackages()`, `searchActivePackages(goal, keyword, villaCategoryId)`, `getActiveGoalCategories()`, `getPackageById(id)`, `getPackageDetail(id)`, `getRate(pkg, cat)`, `getAllRates()`, `getStartingPrices()`, `getPackageVillaNames()` | UC06 |
| `VillaService` | `getActiveCategories()`, `getCategoryById()`, `searchCatalog(criteria, in, out, onlyAvailable)`, `getImages()`, `getAmenities()`, `getAvailability(in, out)`, `getPricingPolicy()`, `getBookingInfos()` | UC06, UC07 |
| `BookingService` | `createBookings(accountId, CreateBookingRequest)` (`Pending`), `createConfirmedBookings(...)` (`Confirmed`, walk-in), `getConfirmations(accountId, ids)` | UC07 |
| `PaymentService` | `getPaymentPage(accountId, ids)`, `pay(...)`, `startVnpayPayment(accountId, req, clientIp)`, `startVietQrPayment(accountId, req)`, `handleVnpayCallback(params[, expectedAccountId])` | UC07 include |
| `CheckInService` | `getArrivals(date)`, `getArrivalBoard(date, ArrivalFilter)`, `getOverdueArrivals()`, `getStays(from, to)`, `getDepartures(date)`, `findBookingId(code)`, `getArrivalDetail(id)`, `addDeclaration()`, `revealDeclarationNumber()`, `findPriorDeclarations()`, `removeDeclaration()`, `checkIn()`, `recordDeskPayment()`, `addToWaitlist()`, `removeFromWaitlist()`, `markNoShow()`, `createWalkIn()` | UC08, BR-03, BR-06, BR-07, BR-11 |
| `VillaStatusService` | `getBoard(VillaFilter)`, `getVillaDetail(id)`, `changeStatus(actor, VillaStatusChangeRequest)`, `bulkMarkClean(actor, ids)`, `bulkMakeAvailable(actor, ids)` | UC09, BR-09 |
| `VillaLifecycleService` | `runMorningJob(today)`, `runIfDue()`, `morningTime()`, `lastRunAt()`, `reset()` | Data BR #15, #16 |
| `StayService` | `getMyBookings(accountId)`, `cancelBooking(accountId, bookingId, confirmEmail, acknowledged)` | UC10 |
| `ItineraryService` | `getItinerary(accountId[, bookingId])`, `bookingOfStay(roomBookingId)` | UC10 |
| `ReceptionBookingService` | `search(BookingSearchRequest)`, `getDetail(bookingId)` | UC08 (đọc) |
| `ReceptionDashboardService` | `getDashboard(date)`, `getCalendar(view, anchor, selected)` | UC08, UC09 (đọc) |

Service nhận/trả DTO, không import `HttpServletRequest`/`java.sql.*` ở chữ ký trừ `throws SQLException`. Service quản lý transaction (`DbContext.getConnection()`, `setAutoCommit(false)`, `commit`/`rollback`) và gọi DAO truyền `Connection`.

### 10.2. DAO (phần ghi / khoá quan trọng)

| DAO | Phương thức | Ghi chú |
|---|---|---|
| `VillaDao` | `lockCategory(conn, id)` | `SELECT … FROM villa_category WITH (UPDLOCK, HOLDLOCK, ROWLOCK)` |
| | `countFreeSlots(conn, cat, in, out)`, `countAvailableByCategory(in, out)` | Q-AVAILABLE-COUNT: số villa trong kho − đêm cao điểm (tính trong Java, `peakConcurrent`) |
| | `hasOverlap(conn, villaId, now, in, out, excludeRoomBookingId)` | Q-VILLA-OVERLAP: booking `Pending`/`Confirmed`/`Checked-In` của chính villa đó chồng ngày |
| | `findEligibleForCheckIn(cat)`, `occupy(conn, id)`, `compareAndSetFrontDesk/Housekeeping(...)`, `markExpectedArrivals/releaseExpectedArrivals/markDepartures(conn, today)`, `hasOpenMaintenance(conn, id)` | CAS: `UPDATE … WHERE <cột> = <giá trị cũ>` |
| `BookingDao` | `insert(conn, booking)`, `compareAndSetStatus(conn, id, from, to)`, `cancelExpiredPending(minutes)`, `findArrivals/findStays/findOverdueArrivals/findDepartures/findAllBookings`, `findArrival(id)`, `findMyBookings(guestProfileId)`, `findMyBooking(guestProfileId, id)`, `findConfirmation(accountId, id)`, `findOtherBookingsOfBooker(id)`, `codeFor(id)` | Tra cứu của khách luôn kèm `guest_profile_id` (BR-03, chống IDOR) |
| `RoomBookingDao` | `insert(conn, bookingId, categoryId)`, `markCheckedIn(conn, id, villaId, villaNumber, at)`, `updateStatus`, `updateCheckOutActual`, `findActiveStay*` | `markCheckedIn` là chỗ duy nhất gán `villa_id` |
| `BookingPaymentDao` | `insert(conn, payment)`, `findCompletedByBookingId(...)`, `findByTransactionReferenceForUpdate(conn, ref)`, `updatePendingByTransactionReference(conn, ref, status, reason)` | `UPDATE … WHERE payment_status = 'Pending'` |
| `ResidenceDeclarationDao` | `insert`, `findByRoomBooking`, `countByRoomBooking`, `deleteBeforeCheckIn`, `existsInRoomBooking`, `findOverlappingBookingId`, `findRowsByHash`, `findRowsSharingDocument`, `findRowById`, `findWithoutFingerprint`, `setFingerprint`, `findRoomBookingIdsByGuestName` | Chỉ nhận chuỗi **đã mã hoá**; xoá chỉ khi chưa check-in |
| `ArrivalWaitlistDao` | `enqueue`, `resolve(conn, roomBookingId, status)`, `findWaitingPositions()` | |
| `FolioDao` (M5) | `openIfAbsent(conn, roomBookingId, total, paid, balance)`, `findByRoomBookingId` | M2 chỉ gọi lúc check-in |
| `ItineraryDao` | `findSpaSessions(bookingId)`, `findMeals(bookingId)`, `findCheckedInRoomBookingId`, `findBookingIdByRoomBooking` | Chỉ đọc |
| `AuditLogDao` (M1) | `insert(conn, auditLog)` / `insert(auditLog)` | Không có `update`/`delete` (Data BR #9). Cột `action` chỉ `CREATE`/`READ`/`UPDATE`/`DELETE` |

Mọi truy vấn dùng `PreparedStatement`; chuỗi SQL nối chỉ ghép **hằng số tên cột/mệnh đề cố định** (`IN_STOCK`, `SOLD_STAYS`, `ARRIVAL_DEMAND`), giá trị luôn bind `?`.

### 10.3. DTO chính

| Nhóm | Request | Response |
|---|---|---|
| UC06 | `PackageSearchQuery`, `VillaSearchCriteria` | `PackageCardDto`, `PackageDetailResponse`, `PackageSearchResponse`, `VillaCatalogResponse`, `VillaTypeDto`, `IncludedServiceDto` |
| UC07 | `StayOptionsRequest`, `BookingQuoteRequest`, `BookingRoomRequest`, `CreateBookingRequest`, `PaymentRequest` | `StayOptionsResponse`, `Alternatives`, `RoomSelectionResponse`, `RoomOptionResponse`, `RateOptionResponse`, `BookingQuoteResponse`, `PriceQuote`, `PaymentPageResponse`, `PaymentLineDto`, `BookingConfirmationResponse`, `BookingVnpayResult`, `VietQrTransferResponse` |
| UC08 | `ArrivalFilter`, `ResidenceDeclarationRequest`, `CheckInRequest`, `DeskPaymentRequest`, `WalkInRequest`, `BookingSearchRequest` | `ArrivalBoardResponse`, `ArrivalRowResponse`, `ArrivalDetailResponse`, `DeclarationRowResponse`, `DeclarationDto`, `EligibleVillaResponse`, `CheckInResultResponse`, `BookingListResponse`, `BookingDetailResponse`, `ReceptionDashboardResponse`, `ReceptionCalendarResponse`, `CalendarDayResponse`, `CalendarEventResponse`, `DashboardAlertResponse` |
| UC09 | `VillaFilter`, `VillaStatusChangeRequest` | `VillaBoardResponse`, `VillaTileResponse`, `VillaDetailResponse`, `VillaHistoryRowResponse`, `BulkResultResponse` |
| UC10 | — | `MyBookingsResponse`, `MyBookingCardDto`, `ItineraryResponse`, `ItineraryDayDto`, `ItineraryItemDto` |

Ghi chú: `WalkInBookingRequest`, `LinkAccountResponse`, `StayMemberDto`, `ActiveStay` (ở `dto.response`) tồn tại nhưng không được luồng M2 nào dùng, hoặc chỉ do M3/M4 dùng (§13.7). `ArrivalRowResponse` **không** chứa trường sức khoẻ nào (BR-03).

### 10.4. Mã lỗi (`BusinessException`)

`BusinessException(errorCode, message, httpStatus)`; controller trả HTTP status tương ứng và render `booking-error.jsp` hoặc flash. Bảng dưới là các mã **đang được ném trong code**. Mã `M2-011`, `M2-019`, `M2-027…029` không được dùng (bản 1.0 có định nghĩa riêng — xem Phụ lục A).

| Mã | HTTP | Ý nghĩa thực tế | Nơi ném chính |
|---|---|---|---|
| `M2-001` | 400 | Dữ liệu vào thiếu / sai định dạng (ngày, tên, giấy tờ, mục tiêu lạ, trạng thái lạ…) | nhiều nơi, `DeclarationRules`, `IdDocumentValidator`, `StayDatePolicy` |
| `M2-002` | 404 / 409 | Gói không tồn tại hoặc đã ngừng bán (kiểm tra lại dưới khoá) | `BookingServiceImpl`, `CreateBookingServlet` |
| `M2-003` | 409 | Ngày nhận ở quá khứ / quá 365 ngày / trả ≤ nhận / quá 30 đêm | `StayDatePolicy` |
| `M2-004` | 404 / 409 | Loại villa không tồn tại hoặc ngừng bán | `BookingServiceImpl` |
| `M2-005` | 409 | **Hết suất** cho khoảng ngày | `BookingServiceImpl.create()` |
| `M2-006` | 409 | Số khách vượt `max_occupancy` | `BookingServiceImpl`, `CreateBookingServlet` |
| `M2-007` | 409 | Độ dài kỳ ở không khớp gói (đúng N đêm / tối thiểu N đêm) | `BookingServiceImpl`, `CreateBookingServlet` |
| `M2-008` | 409 | Gói không bán ở loại villa đã chọn | `BookingServiceImpl` |
| `M2-009` | 409 | Gói ngoài khoảng `valid_from…valid_to` | `BookingServiceImpl` |
| `M2-010` | 404 | Không tìm thấy booking / tờ khai / villa (hoặc booking không thuộc người gọi) | nhiều nơi |
| `M2-012` | 400 | Thông tin liên hệ / tên khách / yêu cầu đặc biệt không hợp lệ | `BookingServiceImpl`, `CheckInServiceImpl` |
| `M2-013` | 409 | Chưa đủ cọc 50%, hoặc còn số dư phải thu lúc check-in | `CheckInServiceImpl` |
| `M2-014` | 400 / 409 | Chưa chọn villa, villa sai loại / chưa sẵn sàng (BR-11) / vừa bị chiếm | `CheckInServiceImpl.checkIn()` |
| `M2-015` | 409 | Thiếu tờ khai, hoặc chỉ có người dưới 18 tuổi | `CheckInServiceImpl.checkIn()` |
| `M2-016` | 409 | Booking không đến **hôm nay** (check-in, khai báo, danh sách chờ) | `CheckInServiceImpl` |
| `M2-017` | 409 | Trạng thái không cho phép thao tác (booking, villa, tờ khai trùng, chuyển villa sai, hàng chờ…) | `CheckInServiceImpl`, `VillaStatusServiceImpl` |
| `M2-018` | 409 | Đã đủ `guest_count` tờ khai | `CheckInServiceImpl.addDeclaration()` |
| `M2-020` | 400 / 500 | Lựa chọn thanh toán sai (`option`, `method`, số tiền ≤ 0, cổng chưa cấu hình); lỗi mã hoá / giải mã giấy tờ (500) | `PaymentServiceImpl`, `CheckInServiceImpl`, `MockPaymentGateway` |
| `M2-021` | 404 / 402 | Walk-in: không có tài khoản Guest với e-mail đó (404); `MockPaymentGateway` từ chối thẻ (402, nhánh không với tới được từ UI) | `CheckInServiceImpl`, `PaymentServiceImpl` |
| `M2-022` | 409 | Booking đã trả / không còn thanh toán được (hết hạn giữ chỗ, đổi trạng thái giữa chừng) | `PaymentServiceImpl`, `CheckInServiceImpl` |
| `M2-023` | 400 | VNPay: sai chữ ký / tham chiếu / số tiền; Hủy booking: e-mail xác nhận không khớp tài khoản | `PaymentServiceImpl`, `StayServiceImpl` |
| `M2-024` | 403 / 409 | VNPay: phiên đăng nhập không phải chủ giao dịch (403); Hủy: booking không còn hủy được (409) | `PaymentServiceImpl`, `StayServiceImpl` |
| `M2-025` | 400 | Hủy booking: chưa xác nhận "không hoàn tiền" | `StayServiceImpl` |
| `M2-026` | 409 | No-show: chưa đến giờ được phép xác nhận (trước 20:00 ngày đến) | `CheckInServiceImpl.markNoShow()` |
| `M2-030` | 500 | Dữ liệu thanh toán tạm thời không khả dụng (lỗi SQL ở luồng thanh toán); "chưa trừ tiền" | `PaymentServiceImpl` |

> Một mã được dùng cho nhiều lỗi khác nhau (`M2-017`, `M2-020`, `M2-021`, `M2-023`, `M2-024`) — nhóm nên tách nếu cần test theo mã (§13.8). Lỗi SQL ở các luồng khác (kể cả deadlock `1205`/lock timeout `1222`) **không** được ánh xạ thành `M2-xxx`: servlet trả 500 "dữ liệu tạm thời không khả dụng" và không có booking nào được tạo.

---

## 11. HTTP endpoints và quyền

Quyền kiểm tra **hai lớp** (BR-03): `AuthFilter` (`web.xml`: `/reception/*`, `/account/*`, `/my-bookings`, `/my-bookings/*`, `/itinerary`, `/admin/*`) và code trong servlet (`/booking/summary|pay|confirmation|payment|vnpay/return` kiểm tra phiên và `role = Guest`). `CsrfProtectionFilter` (`csrf.mode = enforce`) phủ `/reception/*`, `/my-bookings*`, `/booking/*` cho request ghi.

| Method | URL | Quyền | Controller → Service | UC |
|---|---|---|---|---|
| GET | `/packages`, `/packages/detail`, `/experiences` | Công khai | `BrowsePackageServlet` → `RetreatPackageService` | UC06 |
| GET | `/villas`, `/villas/detail` | Công khai | `BrowseVillaServlet` → `VillaService` | UC06 |
| GET | `/booking/new`, `/booking/rooms` | Công khai | `CreateBookingServlet` → `VillaService`, `RetreatPackageService` | UC07 |
| GET/POST | `/booking/summary` | Guest | `CreateBookingServlet` | UC07 |
| POST | `/booking/pay` | Guest | → `BookingService.createBookings()` | UC07 |
| GET | `/booking/confirmation` | Guest | → `BookingService.getConfirmations()` | UC07 |
| GET/POST | `/booking/payment` | Guest sở hữu booking | `BookingPaymentServlet` → `PaymentService` | UC07 include |
| GET | `/booking/vnpay/return` | Guest sở hữu | `BookingVnpayReturnServlet` → `PaymentService.handleVnpayCallback()` | UC07 include |
| GET | `/payments/vnpay/return` | Công khai (chuyển tiếp) | `VnpayReturnServlet` (M5) → `/booking/vnpay/return` nếu `vnp_TxnRef` bắt đầu `BK` | UC07 include |
| GET | `/my-bookings` | Guest | `ViewBookingServlet` → `StayService.getMyBookings()` | UC10 |
| POST | `/my-bookings/cancel` | Guest | → `StayService.cancelBooking()` | UC10 |
| GET | `/itinerary` | Đăng nhập | `ItineraryServlet` → `ItineraryService` | UC10 |
| GET | `/reception/dashboard` | Receptionist, Admin | `ReceptionDashboardServlet` | UC08, UC09 |
| GET | `/reception/bookings`, `/reception/bookings/detail` | Receptionist, Admin | `ReceptionBookingServlet` | UC08 |
| GET | `/reception/arrivals` | Receptionist, Admin | `CheckInServlet` → `CheckInService.getArrivalBoard()`, `getArrivalDetail()` | UC08 |
| POST | `/reception/arrivals/declaration`, `/declaration/remove`, `/declaration/reveal`, `/declaration/lookup` | Receptionist, Admin | `CheckInServlet` | UC08 include, BR-06 |
| POST | `/reception/arrivals/check-in` | Receptionist, Admin | → `checkIn()` | UC08 |
| POST | `/reception/arrivals/payment`, `/walk-in`, `/waitlist`, `/no-show` | Receptionist, Admin | → `recordDeskPayment()`, `createWalkIn()`, `addToWaitlist()`/`removeFromWaitlist()`, `markNoShow()` | UC08 |
| GET | `/reception/villas` | Receptionist, Admin | `ManageVillaStatusServlet` → `VillaStatusService.getBoard()` | UC09 |
| POST | `/reception/villas/status`, `/update`, `/bulk-clean`, `/bulk-available` | Receptionist, Admin | → `changeStatus()`, `bulkMarkClean()`, `bulkMakeAvailable()` | UC09 |

---

## 12. Bảo mật và tuân thủ

### 12.1. Phân quyền (BR-03)

- Lớp 1 — `AuthFilter`: chưa đăng nhập → `/auth/login?continue=…` (đường dẫn nội bộ đã qua `BookingContinuation.sanitize`); tài khoản bị khoá → đăng xuất; `/reception/*` chỉ `receptionist` và `admin` (**Manager bị 403**); `/my-bookings*` chỉ `guest`.
- Lớp 2 — dữ liệu: truy vấn của khách luôn `JOIN guest_profile` theo `accountId` của phiên (`findMyBooking`, `findConfirmation`), nên đổi `id` trong URL không lộ booking của người khác (`M2-010`). Callback VNPay so `accountId` trong `vnp_TxnRef` với phiên (`M2-024`). Trang thanh toán không hiện nếu booking không thuộc người gọi.

### 12.2. Dữ liệu sức khoẻ

Lễ tân không thấy dữ liệu sức khoẻ/dị ứng. **Bản 2.0 chặt hơn bản 1.0 (L10):** hiện không có cả cờ "đã hoàn tất hồ sơ sức khoẻ: Có/Chưa"; `ArrivalRowResponse`, `ArrivalDetailResponse` và các JSP `reception/*` không đọc `health_profile`; chân trang lễ tân ghi "Reception view excludes dietary and physical-treatment information". Nếu UC Spec UC08 bước 2 vẫn yêu cầu cờ này thì đó là phần **chưa cài** (§13.3).

### 12.3. Giấy tờ định danh (BR-06, Data BR #5)

Xem §6.2: mã hoá ở Service (AES-256-GCM), băm HMAC để chống trùng, hiển thị che, `reveal` và `lookup` có audit cùng transaction, xoá chỉ trước check-in, không log số giấy tờ. DPO sign-off vẫn **chưa có**.

### 12.4. Audit

`AuditLogDao.insert()` (không có `update`/`delete`). M2 ghi `audit_log` cho: tạo/xoá tờ khai, xem số đầy đủ, tra cứu giấy tờ, check-in + mở folio (cùng transaction), thu tiền tại quầy, walk-in, danh sách chờ, no-show, hủy booking, đổi trạng thái villa. Khác bản 1.0: `details` là **văn bản tự do** (không JSON `event`/`correlationId`). Về transaction (ADR-001 rule 9 yêu cầu audit **cùng** transaction với nghiệp vụ):

- **Cùng transaction:** `reveal`, `lookup`, mở folio lúc check-in, no-show.
- **Sau commit, lỗi ghi audit chỉ log `WARNING` và không huỷ thao tác** (`CheckInServiceImpl.audit()`, `VillaStatusServiceImpl.audit()`, `StayServiceImpl`): tạo/xoá tờ khai, dòng audit chính của check-in, thu tiền tại quầy, walk-in, danh sách chờ, đổi trạng thái villa, hủy booking. Xem §13.9.

### 12.5. Khác

- SQL: `PreparedStatement` toàn bộ; từ khoá `LIKE` escape `%`, `_`, `[`.
- XSS: JSP dùng `<c:out>` / `fmt`; không scriptlet (quy ước đã áp dụng; cần rà lại bằng `grep '<%'` khi review).
- CSRF: token trong form, chế độ `enforce`.
- Cổng thanh toán: không lưu số thẻ/CVV; số tiền, tham chiếu và chữ ký đều kiểm tra lại ở server; tiền luôn tính lại từ DB.
- Mã hoá: `AES_SECRET_KEY` (biến môi trường). **Nếu thiếu, `EncryptionUtil` dùng khoá phát triển viết cứng trong source** — phải đặt khoá riêng ở môi trường thật (§13.5).

---

## 13. Giới hạn và chênh lệch cần review

Các mục dưới đây là **sự thật của code hiện tại**, không phải lỗi đã được sửa.

| # | Chủ đề | Hiện trạng | Việc cần nhóm quyết định |
|---|---|---|---|
| 13.1 | **`BF-NEW` Link Account to Room Booking** (AD 2.8, quyết định D2) | **Chưa cài**: không có servlet, service, màn hình "Join a Booking"; `room_booking_member` không có dòng nào (không `INSERT` ở đâu). M3/M4 vẫn `JOIN` bảng này nên "thành viên" = người đặt; khách đi cùng được nhận diện qua `residence_declaration` | Cài hay bỏ khỏi phạm vi? Nếu cài, cần mã booking **không đoán được** (§13.2) và chống dò mã |
| 13.2 | **Mã booking tuần tự** | `booking_code` = `GH-` + `booking_id` 6 chữ số (cột tính toán); `BookingCodeGenerator` (Crockford Base32 ngẫu nhiên, 2⁴⁰ tổ hợp) có trong code nhưng **không được dùng**. Lễ tân, M3, M4 tìm theo mã này | Nếu dùng mã làm "chìa khoá" gắn tài khoản (13.1) thì phải đổi sang mã ngẫu nhiên (cần cột thật + migration) |
| 13.3 | Cờ hồ sơ sức khoẻ cho lễ tân (UC08 bước 2) | Không hiển thị (§12.2) | Giữ chặt hơn UC Spec hay thêm cờ chỉ-đếm |
| 13.4 | **Thanh toán VietQR** | Chỉ tạo QR và dòng `booking_payment` `Pending`; **không có bước xác nhận chuyển khoản** cho khách; booking hết hạn sau 30 phút nếu lễ tân không ghi nhận. Quầy chỉ nhận Cash/Credit Card cho cọc online (`requireDeskMethod`) — **không có Bank Transfer** ở `recordDeskPayment()`; chỉ walk-in nhận Bank Transfer | Cho phép lễ tân xác nhận chuyển khoản cho booking `Pending`, hoặc nối xác nhận tự động |
| 13.5 | Khoá mã hoá phát triển viết cứng | `EncryptionUtil.getSecretKey()` dùng khoá mặc định khi không có `AES_SECRET_KEY`; `resort.sql` seed khai báo bằng khoá này sẽ không đọc được nếu đổi khoá | Bỏ fallback ở môi trường chạy thật; quy trình đổi khoá |
| 13.6 | Hai class `RoomBookingDao` | `com.grandhaven.dao` (M2) và `com.grandhaven.spa.support.dao` (M3) trùng tên, trùng truy vấn `JOIN room_booking_member` | Gộp về một hợp đồng ở `com.grandhaven.dao` |
| 13.7 | Code chết / không nối | `PromoCodePolicy` (mã `ZEN15`… viết cứng; Business Rule đã bỏ promo), `BookingCodeGenerator`, `PaymentServiceImpl.pay()` + `MockPaymentGateway` (không với tới được), `WalkInBookingRequest`, `LinkAccountResponse`, `StayMemberDto`, cột tương thích `booking.deposit_amount/deposit_paid/promo_code` | Xoá, hoặc giữ có chủ đích và ghi rõ |
| 13.8 | Mã lỗi dùng lẫn | Một mã cho nhiều lỗi (§10.4); `M2-021` vừa "không có tài khoản" vừa "thẻ bị từ chối" | Tách mã nếu muốn test theo mã |
| 13.9 | `audit_log` ngoài transaction | Một số thao tác ghi audit sau commit và nuốt lỗi (§12.4) | Đưa vào cùng transaction theo ADR-001 rule 9 |
| 13.10 | Không có email | Mã booking, chào mừng, thông báo hủy chưa gửi email (`EmailUtil` của M1 không được M2 gọi) | Quyết định có gửi không (mã booking đang hiện ở màn hình xác nhận và My Bookings) |
| 13.11 | Không giới hạn dò / không xử lý deadlock | Không có `SET LOCK_TIMEOUT` ở luồng tạo booking; lỗi `1205`/`1222` thành 500 chung, không có `M2-008` "villa vừa được đặt" như 1.0 | Thêm timeout + thông báo thân thiện |
| 13.12 | Giữ chỗ không có đồng hồ riêng | 30 phút tính từ `created_at`; nhả suất **lười**: `cancelExpiredPending()` chỉ chạy ở `create()`, `loadPaymentPage()` và `getMyBookings()`. `create()` luôn dọn **trước** khi đếm nên không bán thiếu, nhưng các trang chỉ hiển thị chỗ trống (UC06 / UC07 bước 2) có thể thấp hơn thực tế cho tới lần dọn kế tiếp | Cân nhắc dọn trong job §7.2 hoặc lọc theo `created_at` ngay trong câu đếm |
| 13.13 | Trả tiền sau khi hết hạn | VNPay báo thành công nhưng booking đã `Cancelled` → `M2-022`, **dòng `booking_payment` vẫn ở `Pending`** (callback `rollback`) và tiền đã trừ ở cổng; không có luồng hoàn tiền hay đối soát ở M2 | Quy trình xử lý thủ công / đối soát |
| 13.14 | Tồn kho theo loại, không theo villa | Hai booking cùng loại có thể phải chờ đủ villa `Clean` lúc check-in (EF08-1, danh sách chờ). `Out of Service` loại khỏi tồn kho ngay (mọi ngày) | Data BR #14 (OOS vẫn bán ngày tương lai) chưa áp dụng |
| 13.15 | Số liệu mẫu | `resort.sql` seed 14 villa / 6 loại / 18 gói / 43 giá; **không seed booking** (người dùng tự tạo khi chạy). Bản 1.0 dùng 25 villa | — |

---

## 14. Cấu hình và môi trường

| Tên | Nơi đặt | Ý nghĩa |
|---|---|---|
| `GH_DB_URL`, `GH_DB_USER`, `GH_DB_PASSWORD` | biến môi trường | Kết nối SQL Server (`DbContext`) |
| `AES_SECRET_KEY` | biến môi trường | Khoá AES-256 (đúng 32 byte) cho `EncryptionUtil` |
| `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_RETURN_URL`, `VNPAY_PAYMENT_URL` | biến môi trường | Cổng VNPay (mặc định sandbox). `vnp_ReturnUrl` luôn được ghép lại thành `<context>/payments/vnpay/return` |
| `VIETQR_BANK_CODE`, `VIETQR_ACCOUNT_NUMBER`, `VIETQR_ACCOUNT_NAME` | biến môi trường | Tài khoản nhận chuyển khoản cho QR |
| `grandhaven.villa.morningTime` | JVM property (`-D`) | Giờ chạy job buổi sáng (`HH:mm`, mặc định `05:00`) |
| `csrf.mode` | `web.xml` context-param | `enforce` |
| `PAYMENT_HOLD_MINUTES`, `MAX_ROOMS`, `MAX_GUESTS_PER_ROOM`, `MAX_NIGHTS`, `NoShowPolicy.CONFIRMABLE_FROM` | hằng số trong code (30, 5, 6, 30, 20:00) | **Không** cấu hình được (bản 1.0 hứa `booking.*` trong `web.xml`: `booking.payment.timeoutMinutes`, `booking.promoCodes`, `booking.lock.timeoutMs`… — không tồn tại) |

Database: chạy `03-Design/Database/resort.sql` bằng `sqlcmd -I -b -f 65001` (README). **Cảnh báo:** script `DROP` rồi tạo lại `TheGrandHaven`; không chạy trên database có dữ liệu cần giữ. App triển khai tại context `/TheGrandHaven` (NetBeans) hoặc tên WAR.

---

## 15. Xác minh, vận hành và rollback

### 15.1. Kiểm tra dữ liệu (SQL Server)

```sql
-- Q-V1: hai booking chiếm villa cụ thể chồng ngày (phải 0 dòng)
SELECT a.room_booking_id, b.room_booking_id
FROM room_booking a JOIN booking ba ON ba.booking_id = a.booking_id
JOIN room_booking b ON b.villa_id = a.villa_id AND b.room_booking_id > a.room_booking_id
JOIN booking bb ON bb.booking_id = b.booking_id
WHERE a.villa_id IS NOT NULL
  AND ba.booking_status IN ('Confirmed','Checked-In') AND bb.booking_status IN ('Confirmed','Checked-In')
  AND ba.check_in_date < bb.check_out_date AND ba.check_out_date > bb.check_in_date;

-- Q-V2: room_booking Checked-In phải có villa cùng loại, booking Checked-In (phải 0 dòng)
SELECT rb.room_booking_id FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
WHERE rb.status = 'Checked-In' AND (rb.villa_id IS NULL OR b.booking_status <> 'Checked-In');

-- Q-V3: số tờ khai không vượt guest_count; Checked-In phải đủ (phải 0 dòng)
SELECT rb.room_booking_id, b.guest_count, COUNT(d.declaration_id) AS declared
FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
LEFT JOIN residence_declaration d ON d.room_booking_id = rb.room_booking_id
GROUP BY rb.room_booking_id, b.guest_count, rb.status
HAVING COUNT(d.declaration_id) > b.guest_count
    OR (rb.status = 'Checked-In' AND COUNT(d.declaration_id) < b.guest_count);

-- Q-V4: số giấy tờ không được là bản rõ (nên dài, không phải 9–12 chữ số thuần)
SELECT TOP 5 id_number_encrypted FROM residence_declaration;

-- Q-V5: booking Confirmed phải có thanh toán Completed ≥ 50% (phải 0 dòng, trừ dữ liệu nhập tay)
SELECT b.booking_id FROM booking b
WHERE b.booking_status = 'Confirmed'
  AND ISNULL((SELECT SUM(p.amount) FROM booking_payment p WHERE p.booking_id = b.booking_id AND p.payment_status = 'Completed'), 0)
      < b.total_cost / 2;
```

### 15.2. Kiểm tra log

Log Tomcat không được chứa số CCCD/Hộ chiếu (tìm chuỗi 12 chữ số của giấy tờ thử), không chứa số thẻ. Lỗi giải mã chỉ ghi "a declaration could not be decrypted".

### 15.3. Kiểm thử

Xem [GRANDHAVEN-M2-TDD-001](GRANDHAVEN-M2-TDD-001_Test-Specification.md): hiện **không có JUnit riêng cho Module 2**; bằng chứng tự động là `05-Development/system-test/tests/02-m2-booking.spec.ts` (Playwright).

### 15.4. Rollback

- Code: triển khai lại WAR trước đó vào Tomcat (`dist/TheGrandHeaven.war` là sản phẩm sinh ra bởi Clean and Build; `build/`, `dist/` có thể cũ).
- Dữ liệu: **không có** script rollback riêng (bản 1.0 mô tả M2-MIG-001 và script gỡ, nhưng migration đó **chưa bao giờ được áp**; schema hiện nằm trong `resort.sql`). Sao lưu database trước mọi lần chạy `resort.sql`.
- Sau rollback: kiểm tra `/packages` (200, không cần đăng nhập), `/reception/arrivals` (302 về `/auth/login` khi chưa đăng nhập; 403 với Guest) và một đường đặt phòng thử tới bước thanh toán.

---

## 16. Sequence Diagram đối chiếu triển khai

### 16.1. UC07 — Đặt phòng và thanh toán VNPay

```mermaid
sequenceDiagram
    actor G as Guest
    participant CB as CreateBookingServlet
    participant BS as BookingServiceImpl
    participant VD as VillaDao
    participant BP as BookingPaymentServlet
    participant PS as PaymentServiceImpl
    participant V as VNPay sandbox
    participant RS as VnpayReturnServlet (M5)
    participant BR as BookingVnpayReturnServlet
    participant DB as SQL Server

    G->>CB: GET /booking/new, /booking/rooms (công khai)
    G->>CB: POST /booking/summary rồi /booking/pay
    CB->>BS: createBookings(accountId, request)
    BS->>BS: validateStay, validateAndPrice (giá từ DB)
    BS->>DB: BEGIN; cancelExpiredPending(30)
    loop mỗi villa
        BS->>VD: lockCategory (UPDLOCK, HOLDLOCK)
        BS->>VD: countFreeSlots (< 1 → M2-005)
        BS->>DB: INSERT booking (Pending) + room_booking (Reserved, villa_id NULL)
    end
    BS->>DB: COMMIT
    CB-->>G: 302 /booking/payment?ids=…
    G->>BP: POST option=DEPOSIT|FULL, method=CREDIT_CARD
    BP->>PS: startVnpayPayment()
    PS->>DB: INSERT booking_payment (VNPay, Pending, BK…)
    PS-->>G: 302 sang VNPay
    G->>V: thanh toán
    V-->>G: 302 /payments/vnpay/return?vnp_*
    G->>RS: GET (BK…) → 302 /booking/vnpay/return?vnp_*
    G->>BR: GET /booking/vnpay/return
    BR->>PS: handleVnpayCallback(params, accountId)
    PS->>PS: verify chữ ký, accountId, số tiền
    PS->>DB: lock booking_payment; CAS Pending→Confirmed; payment Completed
    BR-->>G: 302 /booking/confirmation?ids=…
```

### 16.2. UC08 — Khai báo và check-in

```mermaid
sequenceDiagram
    actor R as Receptionist
    participant CS as CheckInServlet
    participant CI as CheckInServiceImpl
    participant EU as EncryptionUtil
    participant DB as SQL Server

    R->>CS: POST /reception/arrivals/declaration (mỗi khách)
    CS->>CI: addDeclaration(actor, request)
    CI->>CI: requireConfirmed, requireArrivalDay, DeclarationRules.validate
    CI->>EU: encrypt(số), fingerprint(số)
    CI->>DB: BEGIN; đếm < guest_count; không trùng hash; INSERT residence_declaration; COMMIT
    CI->>DB: audit_log CREATE (không có số giấy tờ)
    R->>CS: POST /reception/arrivals/payment (thu số dư nếu còn)
    R->>CS: POST /reception/arrivals/check-in (bookingId, villaId)
    CS->>CI: checkIn(actor, request)
    CI->>CI: cọc ≥ 50%, đúng ngày, đủ tờ khai, có người lớn, số dư = 0, villa Vacant/Expected + Clean
    CI->>DB: BEGIN; hasOverlap; CAS booking Confirmed→Checked-In; villa→Occupied; room_booking gán villa
    CI->>DB: waitlist Assigned; folio openIfAbsent (+ payment Deposit); audit_log; COMMIT
    CS-->>R: 302 /reception/arrivals?open=…
```

### 16.3. Job buổi sáng

```mermaid
sequenceDiagram
    participant L as VillaLifecycleListener (mỗi 60 giây)
    participant S as VillaLifecycleServiceImpl
    participant DB as SQL Server
    L->>S: runIfDue()
    alt trước 05:00 hoặc vừa chạy < 30 giây
        S-->>L: false
    else
        S->>DB: BEGIN
        S->>DB: releaseExpectedArrivals (Expected Arrival → Vacant phần thừa)
        S->>DB: markExpectedArrivals (Vacant → Expected Arrival theo số booking đến)
        S->>DB: markDepartures (Occupied → Departure, check_out = hôm nay)
        S->>DB: COMMIT
        S-->>L: true (ghi log INFO nếu có thay đổi)
    end
```

Màn hình lễ tân (`/reception/*`) cũng gọi `runIfDue()` khi mở, nên không phụ thuộc hoàn toàn vào listener.

---

## Phụ lục A — Quyết định của bản 1.0 so với hiện trạng

| Mã v1.0 | Nội dung bản 1.0 | Hiện trạng v2.0 |
|---|---|---|
| L1 / DEP-M2-1 | `booking.guest_count`, `hold_expires_at`, `gateway_txn_ref`, `booking_code` ngẫu nhiên | `guest_count` **có**. `hold_expires_at`, `gateway_txn_ref` **không** có ở `booking` (tham chiếu giao dịch nằm ở `booking_payment.transaction_ref`; hạn giữ tính từ `created_at`). `booking_code` là cột tính toán từ `booking_id` |
| L2 / ADR-M2-005 | Mã `GH-XXXXXXXX` ngẫu nhiên, email sau commit, chống dò 5 lần/15′ | Mã tuần tự (§13.2); không email; không chống dò (chưa có luồng nhập mã) |
| L3 / ADR-M2-003 | Booking `Pending` + `room_booking` `Reserved` **kèm villa cụ thể**, hold 15′, bước 2 villa mất → thử villa khác cùng loại | Giữ chỗ **theo loại villa** (`villa_id` NULL), hold **30′**; không còn bước "villa đã mất" vì chưa gán villa |
| L4 | `Confirmed` + `deposit_paid = 1` | `Confirmed` nhưng "đã cọc" suy ra từ `booking_payment`; `deposit_paid` luôn 0 |
| L5 / DEP-M2-6 / ADR-M2-003 | Folio + `Package Base` + `payment Deposit` tạo **lúc cọc** | Folio mở **lúc check-in** (đúng bản vẽ Module 5); không có dòng `Package Base`; `payment` kiểu `Deposit` được sao chép từ `booking_payment` khi mở folio |
| L6 / ADR-M2-004 | `check_out = check_in + duration_days`; `checkIn ≥ today + minLeadDays` | Khách chọn cả ngày trả; gói per-stay đúng `duration_days` đêm, gói khác tối thiểu `duration_days`; tối đa 30 đêm; không có `minLeadDays` |
| L7 / ADR-M2-004 | `total = package×guest + villa/đêm×đêm − discount`; `deposit = total × deposit_percentage` | `total = netRate (+ nhân đêm nếu per-night) + thuế 10% + phí 5%`, không phụ thuộc số khách; cọc 50% hoặc trả đủ |
| L8 | Mã khuyến mãi từ `web.xml` | **Đã bỏ** (`resort.sql`: "không có mã khuyến mãi") |
| L9 | Mọi loại villa đặt được mọi gói | Phải có dòng `package_villa_rate` |
| L10 | Cờ hồ sơ sức khoẻ cho lễ tân | Không hiển thị cả cờ (§12.2) |
| L11 | Villa cụ thể giữ lúc đặt, lễ tân giữ/đổi lúc check-in | Villa **chỉ** gán lúc check-in |
| L12, ADR-M2-006 | Hai chiều trạng thái, bảng chuyển tiếp thuần | Giữ nguyên ý (`VillaStatusPolicy`); chi tiết khác ở §7.1 |
| L13 | OOS vẫn bán ngày tương lai | OOS/OOO đều loại khỏi tồn kho |
| L14 | Lễ tân không tự đặt OOO/OOS | Lễ tân **được** đặt (§7.1) |
| L15 / AF08-1 | Walk-in thu cọc tại quầy | Walk-in **trả đủ**, `Confirmed` ngay |
| L16 / AF08-2 | Danh sách chờ chưa có bảng | Có `arrival_waitlist` |
| L17 | `EmailService` gửi mã booking / chào mừng | Không gửi |
| L18 | `VillaLifecycleJob` 05:00, tài khoản `SYSTEM`, audit, huỷ hold | `VillaLifecycleServiceImpl`, tick 60 giây, không audit, không huỷ hold |
| L19 | Itinerary: ngày nhận/trả, spa, bữa ăn | Đúng như vậy |
| L20 / DEP-M2-2 / ADR-M2-008 / `BF-NEW` | Gắn tài khoản bằng mã booking | Bảng có (SYNC S1), **luồng chưa có** (§13.1) |
| L21 / DEP-M2-3 / ADR-M2-007 | Bỏ `UQ` theo phòng, thêm `id_type`; khai từng người | Đã làm, mở rộng: ngày sinh, giới tính, mã quốc gia, hạn giấy tờ, địa chỉ, `id_number_hash` + unique |
| L22 | `AuthFilter` thêm `/packages`, `/booking/payment-return`… | `/packages`, `/villas`, `/booking/new`, `/booking/rooms` công khai; `/booking/*` kiểm tra trong servlet; `/booking/vnpay/return` (không phải `payment-return`) |
| ADR-M2-002 | Khoá `villa_category` → `booking` → `villa`, `LOCK_TIMEOUT`, deadlock → `M2-008` | **Chỉ** khoá `villa_category` (đủ vì chưa chọn villa); không `LOCK_TIMEOUT`; check-in dùng CAS + `hasOverlap` thay cho khoá |
| ADR-M2-007 | Không xem lại số đầy đủ | Có `reveal` kèm audit và `Cache-Control: no-store` |
| §0.4 M2-MIG-001 + script rollback | Migration đề xuất | **Chưa áp**; schema nằm trong `resort.sql` |
| Mã lỗi `M2-008`…`M2-011`, `M2-019`, `M2-021`…`M2-023` (nghĩa 1.0) | Khoá, thanh toán, callback, tờ khai… | Nghĩa khác ở §10.4 |

## Phụ lục B — Tài liệu tham chiếu

- `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` — UC06–UC10.
- `02-Requirement/Business_Rules.md`, `02-Requirement/AD_Module2/`, `02-Requirement/WF/WF02_Retreat_Booking_CheckIn.puml`.
- `03-Design/Database/resort.sql`, `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md`.
- `04-Implement/Module 5 Specificate/GRANDHAVEN-M5-IMP-001/` — checkout, VNPay return dùng chung, folio.
- `04-Implement/Module 3 Specificate/` và `Module 4 Specificate/` — hợp đồng đọc `room_booking` / `residence_declaration`.
- `05-Development/system-test/` — Playwright, `02-m2-booking.spec.ts`.
