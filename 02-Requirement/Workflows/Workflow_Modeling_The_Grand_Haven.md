# Workflow Modeling — The Grand Haven Management System

| Metadata                  | Value                                                      |
| ------------------------- | ---------------------------------------------------------- |
| **Document ID**     | WF-GRANDHAVEN-2026                                         |
| **Project**         | The Grand Haven — Wellness Resort & Spa Management System |
| **Project Code**    | ISP392-HOS-04                                              |
| **Modeling Method** | IBM Workflow Chart / Activity Diagram (PlantUML)           |
| **Level**           | Requirements Analysis (System & Actors)                    |
| **Version**         | 1.0                                                        |
| **Created Date**    | 2026-09-21                                                 |
| **Author**          | BA Team — FA26-ISP392-IS2005-G4                           |
| **Status**          | Draft                                                      |

---

## Table of Contents

1. [Workflow Overview &amp; Coverage Matrix](#1-workflow-overview--coverage-matrix)
2. [WF01 — Guest Onboarding &amp; Health Profile Management](#2-wf01--guest-onboarding--health-profile-management)
3. [WF02 — Retreat Package Booking &amp; Accommodation Check-In](#3-wf02--retreat-package-booking--accommodation-check-in)
4. [WF03 — Spa &amp; Therapy Session Lifecycle](#4-wf03--spa--therapy-session-lifecycle)
5. [WF04 — Dietary F&amp;B Order Lifecycle](#5-wf04--dietary-fb-order-lifecycle)
6. [WF05 — Housekeeping &amp; Villa Operations](#6-wf05--housekeeping--villa-operations)
7. [WF06 — Consolidated Checkout, Billing &amp; Analytics](#7-wf06--consolidated-checkout-billing--analytics)
8. [Cross-Workflow Integration Map](#8-cross-workflow-integration-map)
9. [Appendix — Activity Diagram Files](#9-appendix--activity-diagram-files)

---

## 1. Workflow Overview & Coverage Matrix

### 1.1 Phương pháp Modeling

Tài liệu này sử dụng phương pháp **IBM Workflow Modeling** kết hợp **UML Activity Diagram** để mô hình hóa 6 quy trình nghiệp vụ chính của hệ thống The Grand Haven. Mỗi workflow:

- Sử dụng **Swimlanes** để phân tách hành động giữa các tác nhân (Actors) và Hệ thống (System)
- Đánh **mã số thứ tự** cho từng bước hoạt động
- Mô tả tại mức **phân tích yêu cầu** (requirements analysis): tập trung vào WHAT (hệ thống làm gì) chứ không phải HOW (cài đặt như thế nào)
- Áp dụng **Decision Points** (điểm quyết định) cho các luồng thay thế và ngoại lệ
- Tham chiếu đến **Business Rules** (BR-01 → BR-07) khi có ràng buộc nghiệp vụ

### 1.2 Coverage Matrix — 6 Workflows bao quát 30 Use Cases

| Workflow       | Tên Workflow                     | Use Cases Covered                  | Modules                  | Actors                                                        |
| -------------- | --------------------------------- | ---------------------------------- | ------------------------ | ------------------------------------------------------------- |
| **WF01** | Guest Onboarding & Health Profile | UC01, UC02, UC03, UC05             | M1                       | Guest, System, Email service (SYS-02)                              |
| **WF02** | Retreat Booking & Check-In        | UC04, UC06, UC07, UC08, UC09, UC10 | M1, M2                   | Guest, Receptionist, System, Payment Gateway (SYS-01)         |
| **WF03** | Spa & Therapy Session Lifecycle   | UC11, UC12, UC13, UC14, UC15       | M3                       | Guest, Therapist, Receptionist, System                      |
| **WF04** | Dietary F&B Order Lifecycle       | UC16, UC17, UC18, UC19, UC20       | M4                       | Guest, Chef/F&B Staff, System                                 |
| **WF05** | Housekeeping & Villa Operations   | UC26, UC27, UC28, UC29, UC30       | M6                       | Housekeeper, System                                           |
| **WF06** | Checkout, Billing & Analytics     | UC21, UC22, UC23, UC24, UC25       | M5                       | Guest, Receptionist, Admin, System, Payment Gateway (SYS-01)  |
|                |                                   | **30/30 UCs ✅**             | **6/6 Modules ✅** | **All Actors ✅**                                       |

### 1.3 Business Rules Coverage

| Business Rule   | Description                        | Workflows        |
| --------------- | ---------------------------------- | ---------------- |
| **BR-01** | 2D Double-Booking Prevention (Spa) | WF03             |
| **BR-02** | Consolidated Billing Constraint    | WF06             |
| **BR-03** | Data Minimization (RBAC)           | WF01, WF03, WF04 |
| **BR-04** | Explicit Consent (Decree 356/2025) | WF01             |
| **BR-05** | Right to Deletion                  | WF01             |
| **BR-06** | Residence Declaration              | WF02             |
| **BR-07** | Guest Folio Aggregation            | WF06             |

---

## 2. WF01 — Guest Onboarding & Health Profile Management

> **File PlantUML:** [`WF01_Guest_Onboarding_Health_Profile.puml`](WF01_Guest_Onboarding_Health_Profile.puml)

### 2.1 Tổng quan

| Field                    | Value                                                                                                                              |
| ------------------------ | ---------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**    | WF01                                                                                                                               |
| **Tên**           | Guest Onboarding & Health Profile Management                                                                                       |
| **Mục tiêu**     | Khách tạo tài khoản, xác thực, thiết lập hồ sơ sức khỏe/dinh dưỡng nhạy cảm, và thực hiện quyền xóa dữ liệu |
| **Use Cases**      | UC01, UC02, UC03, UC05                                                                                                             |
| **Module**         | Module 1: Authentication & Sensitive Health Profile                                                                                |
| **Actors**         | Guest, System, Configured email service (SYS-02)                                                                                         |
| **Business Rules** | BR-03 (RBAC), BR-04 (Explicit Consent), BR-05 (Right to Deletion)                                                                  |

### 2.2 Mô tả các bước hoạt động

#### Phase A: Đăng ký & Đăng nhập (UC01)

| Step | Actor    | Mô tả hoạt động                                                    | UC Ref | Ghi chú                                                  |
| ---- | -------- | ----------------------------------------------------------------------- | ------ | --------------------------------------------------------- |
| 1    | Guest    | Truy cập trang đăng ký / đăng nhập                               | UC01   | Điểm bắt đầu workflow                                |
| 2b   | Guest    | Nhập thông tin đăng ký (Họ tên, Email, Mật khẩu) | UC01   | Main flow                                                 |
| 3b   | System   | Kiểm tra định dạng dữ liệu và tính duy nhất của Email         | UC01   | **EF01-1:** Email đã tồn tại → hiển thị lỗi |
| 4b   | System   | Gửi email xác thực (verification link)                               | UC01   | Verification link, hiệu lực 16 phút                       |
| 5b   | Guest    | Mở email → Nhấn liên kết xác thực                                | UC01   | **EF01-2:** Link hết hạn → gửi lại             |
| 6b   | System   | Xác minh token → Kích hoạt tài khoản                              | UC01   | Account activated                                         |
| 7    | System   | Khách đăng nhập bằng email/mật khẩu; tạo Session và chuyển đến Dashboard  | UC01   | **EF01-3:** Sai password 5 lần → khóa 15 phút   |

#### Phase B: Thiết lập Hồ sơ Sức khỏe & Dinh dưỡng (UC02)

| Step | Actor  | Mô tả hoạt động                                                                   | UC Ref | Ghi chú                                                              |
| ---- | ------ | -------------------------------------------------------------------------------------- | ------ | --------------------------------------------------------------------- |
| 8    | Guest  | Truy cập mục "Hồ sơ Sức khỏe của tôi"                                          | UC02   | Sau khi đăng nhập thành công                                     |
| 9    | System | Hiển thị form hồ sơ với các checkbox đồng ý**KHÔNG được tick sẵn** | UC02   | **BR-04:** Nghị định 356/2025 — Điều 6 (Explicit Consent) |
| 10   | System | Ghi nhận đồng ý với timestamp và IP Address → consent_record                  | UC02   | **EF02-1:** Không tick → form bị khóa                       |
| 11   | Guest  | Nhập sở thích dinh dưỡng (vegan, dị ứng đậu phộng...)                        | UC02   | Dietary preferences                                                   |
| 12   | Guest  | Nhập tình trạng sức khỏe (đau lưng, chấn thương...)                          | UC02   | Physical health conditions                                            |
| 13   | Guest  | Xác nhận và gửi form                                                               | UC02   | Submit                                                                |
| 14   | System | Mã hóa AES ghi chú notes_encrypted; tên tình trạng/mức độ hiện đọc được              | UC02   | Chỉ ghi chú được mã hóa                                               |
| 15   | System | Lưu hồ sơ mã hóa vào health_profile (ba nhóm dữ liệu)                          | UC02   | Encrypted storage                                                     |
| 16   | System | Hiển thị xác nhận: "Hồ sơ đã được lưu thành công"                        | UC02   | Confirmation                                                          |

#### Phase C: Quyền Xóa Dữ liệu (UC05)

| Step | Actor  | Mô tả hoạt động                                                        | UC Ref | Ghi chú                                |
| ---- | ------ | --------------------------------------------------------------------------- | ------ | --------------------------------------- |
| 17   | Guest  | Truy cập "Cài đặt Quyền riêng tư" → "Xóa dữ liệu sức khỏe"     | UC05   | Post-retreat                            |
| 18   | System | Kiểm tra booking đang hoạt động                                        | UC05   | **EF05-1:** Còn booking → chặn |
| 19   | System | Hiển thị cảnh báo: "Hành động này không thể hoàn tác"           | UC05   | Warning message                         |
| 20   | Guest  | Xác nhận danh tính bằng mật khẩu                                      | UC05   | Identity verification                   |
| 21   | System | Xác minh mật khẩu                                                        | UC05   | Authentication                          |
| 22   | Guest  | Nhấn xác nhận cuối cùng                                                | UC05   | Final confirmation                      |
| 23   | System | Xóa vĩnh viễn tất cả dữ liệu health_profile (ba nhóm dữ liệu)      | UC05   | **BR-05:** Irreversible deletion  |
| 24   | System | Ghi audit trail vào audit_log (chỉ timestamp + user_id)           | UC05   | Không lưu nội dung đã xóa         |
| 25   | System | Hiển thị xác nhận: "Dữ liệu sức khỏe đã được xóa vĩnh viễn" | UC05   | Completion                              |

---

## 3. WF02 — Retreat Package Booking & Accommodation Check-In

> **File PlantUML:** [`WF02_Retreat_Booking_CheckIn.puml`](WF02_Retreat_Booking_CheckIn.puml)

### 3.1 Tổng quan

| Field                    | Value                                                                                                                           |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**    | WF02                                                                                                                            |
| **Tên**           | Retreat Package Booking & Accommodation Check-In                                                                                |
| **Mục tiêu**     | Khách duyệt, đặt gói nghỉ dưỡng, thanh toán đặt cọc; Lễ tân thực hiện check-in, khai báo tạm trú, gán villa |
| **Use Cases**      | UC04, UC06, UC07, UC08, UC09, UC10                                                                                              |
| **Modules**        | Module 1 (Master Data), Module 2 (Booking & Accommodation)                                                                      |
| **Actors**         | Guest, Receptionist, System, Payment Gateway (SYS-01)                                                                           |
| **Business Rules** | BR-06 (Residence Declaration)                                                                                                   |

### 3.2 Mô tả các bước hoạt động

#### Phase A: Thiết lập dữ liệu nền — Admin (UC04)

| Step | Actor | Mô tả hoạt động                                                                           | UC Ref | Ghi chú                  |
| ---- | ----- | ---------------------------------------------------------------------------------------------- | ------ | ------------------------- |
| 0    | Admin | [Tiền điều kiện] Thiết lập Master Data: Villa Categories, Spa Services, Retreat Packages | UC04   | Theo chuẩn GWI Standards |

#### Phase B: Duyệt & Đặt gói nghỉ dưỡng (UC06 + UC07)

| Step | Actor      | Mô tả hoạt động                                                              | UC Ref | Ghi chú                                                                     |
| ---- | ---------- | --------------------------------------------------------------------------------- | ------ | ---------------------------------------------------------------------------- |
| 1    | Guest      | Truy cập trang "Retreat Packages"                                                | UC06   | Không cần đăng nhập để browse                                         |
| 2    | System     | Hiển thị danh mục gói với hình ảnh, mô tả, giá, availability            | UC06   | Catalog display                                                              |
| 3    | Guest      | Lọc theo mục tiêu sức khỏe (Weight Loss, Stress Relief, Yoga, Detox)         | UC06   | Real-time filter                                                             |
| 4    | System     | Lọc và hiển thị các gói phù hợp                                           | UC06   | **AF06-1:** Không có kết quả → gợi ý                            |
| 5    | Guest      | Chọn một gói và xem chi tiết (duration, spa sessions, meals, villa types)    | UC06   | Package detail view                                                          |
| 6    | Guest      | Chọn ngày Check-In và Check-Out                                                | UC07   | Date picker                                                                  |
| 7    | System     | Kiểm tra tính khả dụng cho ngày đã chọn                                   | UC07   | **AF07-1:** Không có → gợi ý ngày/villa khác                    |
| 8    | Guest      | Chọn loại Villa (Deluxe Pool, Garden Villa...)                                  | UC07   | Villa category selection                                                     |
| 9    | System     | Tính toán tổng chi phí và số tiền đặt cọc (Total × Deposit_Percentage) | UC07   | Auto-calculate                                                               |
| 10   | System     | Hiển thị Booking Summary: Package + Villa + Dates + Tổng + Cọc                | UC07   | Review before payment                                                        |
| 11   | Guest      | Xem lại tóm tắt và nhấn "Thanh toán đặt cọc"                             | UC07   | Proceed to payment                                                           |
| 12   | System     | Chuyển hướng đến Payment Gateway (SYS-01)                                    | UC07   | Stripe/VNPay/PayPal                                                          |
| 13   | Payment GW | Xử lý thanh toán đặt cọc online                                             | UC07   | External processing                                                          |
| 14   | System     | **[Decision]** Thanh toán thành công?                                    | UC07   | **EF07-1:** Thất bại → retry; **EF07-2:** Timeout 15' → hủy |
| 15   | System     | Tạo BOOKING record (Status = "Confirmed — Deposit Paid")                        | UC07   | Booking created                                                              |
| 16   | System     | Reserve villa inventory cho ngày đã chọn                                      | UC07   | **EF07-3:** Concurrent conflict → database locking                    |
| 17   | System     | Gửi email xác nhận với chi tiết booking                                      | UC07   | Confirmation email                                                           |

#### Phase C: Nhận phòng — Check-In (UC08 + UC09)

| Step | Actor        | Mô tả hoạt động                                                  | UC Ref | Ghi chú                                                         |
| ---- | ------------ | --------------------------------------------------------------------- | ------ | ---------------------------------------------------------------- |
| 18   | Receptionist | Mở Dashboard "Khách đến hôm nay" (Today's Arrivals)              | UC08   | Daily arrival dashboard                                          |
| 19   | System       | Hiển thị danh sách khách expected check-in với chi tiết booking | UC08   | Dashboard display                                                |
| 20   | Receptionist | Chọn booking của khách đến nhận phòng                          | UC08   | Select guest                                                     |
| 21   | System       | Hiển thị chi tiết booking, thông tin gói, health profile summary | UC08   | Booking detail                                                   |
| 22   | Receptionist | Xác minh danh tính khách (CMND / CCCD / Passport)                  | UC08   | ID verification                                                  |
| 23   | Receptionist | Nhập thông tin khai báo tạm trú                                  | UC08   | **BR-06:** Luật Cư trú 2020                             |
| 24   | System       | Mã hóa dữ liệu giấy tờ và lưu vào RESIDENCE_DECLARATION      | UC08   | Encrypted at rest                                                |
| 25   | Receptionist | Gán số villa cụ thể (VD: V101, V205)                              | UC08   | **EF08-1:** Villa đang Maintenance → gợi ý villa khác |
| 26   | System       | **[Decision]** Deposit đã nhận?                              | UC08   | **EF08-2:** Chưa → chặn check-in                        |
| 27   | System       | Cập nhật Booking Status = "Checked-In"                              | UC08   | Status update                                                    |
| 28   | System       | Cập nhật Villa Status = "Occupied" (UC09)                           | UC09   | Villa status management                                          |
| 29   | System       | Tạo lịch trình (Itinerary) và gửi welcome email                  | UC08   | Auto-generate itinerary                                          |

#### Phase D: Xem chi tiết & Lịch trình (UC10)

| Step | Actor  | Mô tả hoạt động                                                          | UC Ref | Ghi chú       |
| ---- | ------ | ----------------------------------------------------------------------------- | ------ | -------------- |
| 30   | Guest  | Truy cập "Booking của tôi"                                                 | UC10   | My Bookings    |
| 31   | System | Hiển thị danh sách booking (quá khứ, hiện tại, sắp tới)              | UC10   | Booking list   |
| 32   | Guest  | Chọn booking hiện tại → "Xem Lịch trình"                                | UC10   | View itinerary |
| 33   | System | Hiển thị timeline hàng ngày: Spa sessions, Bữa ăn, Yoga, Check-out date | UC10   | Daily timeline |

---

## 4. WF03 — Spa & Therapy Session Lifecycle

> **File PlantUML:** [`WF03_Spa_Therapy_Scheduling.puml`](WF03_Spa_Therapy_Scheduling.puml)

### 4.1 Tổng quan

| Field                    | Value                                                                                                                                                     |
| ------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**    | WF03                                                                                                                                                      |
| **Tên**           | Spa & Therapy Session Lifecycle                                                                                                                           |
| **Mục tiêu**     | Khách đặt lịch spa (2D matching), Therapist xem lịch & hồ sơ sức khỏe (RBAC), đánh dấu hoàn thành/vắng, Receptionist đặt spa ngoài gói |
| **Use Cases**      | UC11, UC12, UC13, UC14, UC15                                                                                                                              |
| **Module**         | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                                                                        |
| **Actors**         | Guest, Spa Therapist, Receptionist, System                                                                                                           |
| **Business Rules** | BR-01 (2D Double-Booking Prevention), BR-03 (Data Minimization)                                                                                           |

### 4.2 Mô tả các bước hoạt động

#### Phase A: Đặt lịch Spa / Trị liệu (UC11 + UC12)

| Step | Actor        | Mô tả hoạt động                                                                  | UC Ref | Ghi chú                                                |
| ---- | ------------ | ------------------------------------------------------------------------------------- | ------ | ------------------------------------------------------- |
| 1    | Guest        | Truy cập "Đặt lịch Spa" (đã checked-in, có gói bao gồm spa)                  | UC11   | Precondition                                            |
| 2    | System       | Hiển thị các loại trị liệu có trong gói (Hot Stone, Aromatherapy...)          | UC11   | Treatment catalog                                       |
| 3    | Guest        | Chọn loại trị liệu                                                                | UC11   | Treatment type selection                                |
| 4    | System       | Hiển thị bộ chọn ngày                                                            | UC11   | Date picker                                             |
| 5    | Guest        | Chọn ngày mong muốn                                                                | UC11   | Date selection                                          |
| 6    | System       | [UC12] Truy vấn tất cả Therapist có chứng chỉ cho loại trị liệu              | UC12   | **BR-01** — Phase 1: Filter qualified therapists |
| 7    | System       | [UC12] Lọc Therapist theo lịch trống (không bị booked tại time slot)            | UC12   | **BR-01** — Phase 2: Availability check          |
| 8    | System       | [UC12] Truy vấn tất cả Treatment Room phù hợp với loại trị liệu              | UC12   | **BR-01** — Phase 3: Room type matching          |
| 9    | System       | [UC12] Lọc Room theo tình trạng trống (không bị booked tại time slot)          | UC12   | **BR-01** — Phase 4: Room availability           |
| 10   | System       | [UC12]**Cross-match:** Tìm tổ hợp (Therapist, Room) CẢ HAI đều trống     | UC12   | **BR-01** — Phase 5: 2D matching                 |
| 11   | System       | Hiển thị danh sách time slots khả dụng với tên Therapist                       | UC11   | **EF12-1/2/3:** Không có → gợi ý ngày khác |
| 12   | Guest        | Chọn time slot mong muốn                                                            | UC11   | Slot selection                                          |
| 13   | Guest        | Xác nhận đặt lịch                                                                | UC11   | Confirm booking                                         |
| 14   | System       | **Database Transaction:** Lock đồng thời Therapist + Treatment Room (atomic) | UC11   | **EF11-1:** Race condition → slot vừa bị book  |
| 15   | System       | Tạo SPA_SESSION record (Status = "Scheduled")                                        | UC11   | **EF11-2:** Hết session credit → thông báo    |
| 16   | System       | Thêm vào Itinerary của khách và lịch của Therapist                             | UC11   | Schedule update                                         |

#### Phase B: Therapist xem Lịch & Hồ sơ sức khỏe (UC13)

| Step | Actor     | Mô tả hoạt động                                                                                                   | UC Ref | Ghi chú                                      |
| ---- | --------- | ---------------------------------------------------------------------------------------------------------------------- | ------ | --------------------------------------------- |
| 17  | Therapist | Mở "Lịch làm việc hôm nay"                                                                                        | UC13   | Daily schedule                                |
| 18  | System    | Hiển thị danh sách sessions hôm nay: Thời gian, Tên khách, Loại trị liệu, Số phòng                         | UC13   | Schedule display                              |
| 19  | Therapist | Chọn một session để xem chi tiết khách                                                                           | UC13   | Guest details                                 |
| 20  | System    | Truy xuất hồ sơ sức khỏe của khách                                                                              | UC13   | Health data retrieval                         |
| 21  | System    | **[BR-03 — RBAC]** Lọc: ✅ Hiển thị: đau lưng, chấn thương; ❌ Ẩn: dị ứng thực phẩm, chế độ ăn | UC13   | Data Minimization enforced in SQL             |
| 22  | System    | Hiển thị health notes đã lọc RBAC                                                                                 | UC13   | **EF13-1:** Chưa điền → thông báo |

#### Phase C: Cập nhật trạng thái Session (UC14)

| Step | Actor     | Mô tả hoạt động                                                     | UC Ref | Ghi chú             |
| ---- | --------- | ------------------------------------------------------------------------ | ------ | -------------------- |
| 23  | Therapist | Sau buổi trị liệu, mở danh sách sessions (Status = "Scheduled")     | UC14   | Post-session         |
| 24  | Therapist | Chọn session vừa kết thúc                                            | UC14   | Session selection    |
| 25  | System    | Hiển thị tùy chọn: "Completed" / "No-Show"                           | UC14   | Status options       |
| 26a | Therapist | [No-Show] Chọn "Vắng mặt"                                             | UC14   | Guest didn't appear  |
| 27a | System    | Ghi nhận No-Show (session credit không hoàn, thông báo cho khách)  | UC14   | No refund per policy |
| 26b | Therapist | [Completed] Chọn "Hoàn thành"                                         | UC14   | Session completed    |
| 27b | System    | Cập nhật trạng thái = "Completed", ghi nhận thời gian hoàn thành | UC14   | Completion recorded  |
| 28  | System    | Giải phóng Treatment Room và slot Therapist                           | UC14   | Resources released   |

#### Phase D: Đặt Spa ngoài gói — Receptionist (UC15)

| Step | Actor        | Mô tả hoạt động                                                      | UC Ref | Ghi chú                     |
| ---- | ------------ | ------------------------------------------------------------------------- | ------ | ---------------------------- |
| 29  | Receptionist | Tìm kiếm khách đang checked-in                                        | UC15   | Guest search                 |
| 30  | System       | Hiển thị chi tiết booking của khách                                  | UC15   | Booking details              |
| 31  | Receptionist | Chọn "Đặt Spa thêm"                                                   | UC15   | Extra spa request            |
| 32  | System       | Hiển thị danh sách dịch vụ spa với giá                             | UC15   | Service catalog with pricing |
| 33  | Receptionist | Chọn dịch vụ, ngày và giờ                                           | UC15   | Service + time selection     |
| 34  | System       | Chạy UC12 (Auto-Find 2D) để tìm slot khả dụng                       | UC15   | Reuse 2D matching            |
| 35  | Receptionist | Xác nhận đặt lịch                                                    | UC15   | Confirm                      |
| 36  | System       | Tạo SPA_SESSION (is_extra = 1)                                         | UC15   | Extra session                |
| 37  | System       | Thêm chi phí vào Villa Folio (FOLIO_LINE_ITEM, charge_type = "Extra Spa Session")| UC15   | Charge to folio              |
| 38  | System       | Cập nhật Itinerary khách và lịch Therapist                           | UC15   | Schedule update              |

---

## 5. WF04 — Dietary F&B Order Lifecycle

> **File PlantUML:** [`WF04_Dietary_FB_Management.puml`](WF04_Dietary_FB_Management.puml)

### 5.1 Tổng quan

| Field                    | Value                                                                                                                                                   |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**    | WF04                                                                                                                                                    |
| **Tên**           | Dietary F&B Order Lifecycle                                                                                                                             |
| **Mục tiêu**     | Khách chọn bữa ăn tự động lọc theo dị ứng; Chef xem dashboard với cảnh báo (Data Masking); cập nhật trạng thái; đặt thêm a-la-carte |
| **Use Cases**      | UC16, UC17, UC18, UC19, UC20                                                                                                                            |
| **Module**         | Module 4: Dietary F&B Management (CORE 2)                                                                                                               |
| **Actors**         | Guest, Chef/F&B Staff, System                                                                                                                           |
| **Business Rules** | BR-03 (Data Minimization — Chef chỉ xem food allergies)                                                                                               |

### 5.2 Mô tả các bước hoạt động

#### Phase A: Khách chọn bữa ăn theo hồ sơ dinh dưỡng (UC16)

| Step | Actor  | Mô tả hoạt động                                                                             | UC Ref | Ghi chú                                                    |
| ---- | ------ | ------------------------------------------------------------------------------------------------ | ------ | ----------------------------------------------------------- |
| 1    | Guest  | Truy cập "Menu Hôm nay" (đã checked-in)                                                      | UC16   | Precondition: checked-in + dietary profile                  |
| 2    | System | Truy xuất health_profile của khách (giải mã)                                               | UC16   | Decrypt for processing                                      |
| 3    | System | Tự động lọc menu: loại bỏ món chứa allergen, ưu tiên món phù hợp dietary preference | UC16   | **EF16-1:** Không có profile → full menu + warning |
| 4    | System | Hiển thị menu đã lọc an toàn, chia theo bữa (Breakfast/Lunch/Dinner) + calories           | UC16   | Safe menu display                                           |
| 5    | Guest  | Chọn món cho từng bữa ăn trong ngày                                                        | UC16   | Meal selection                                              |
| 6    | System | Kiểm tra giờ chốt đơn (Cutoff Time: 2 giờ trước bữa)                                    | UC16   | **EF16-2:** Quá giờ → "Đã đóng"                |
| 7    | Guest  | Xác nhận chọn món                                                                            | UC16   | **AF16-1:** Có thể sửa trước cutoff              |
| 8    | System | Lưu MEAL_ORDER (Order_Type = "PACKAGE_MEAL") và MEAL_ORDER_ITEM                                | UC16   | Order created                                               |
| 9    | System | Gửi đơn đến Kitchen Dashboard                                                               | UC16   | To chef dashboard                                           |

#### Phase B: Chef xem Dashboard & Cảnh báo dị ứng (UC17 + UC20)

| Step | Actor  | Mô tả hoạt động                                                                  | UC Ref | Ghi chú                                        |
| ---- | ------ | ------------------------------------------------------------------------------------- | ------ | ----------------------------------------------- |
| 10   | Chef   | Mở "Daily Meal Prep Dashboard"                                                       | UC17   | Kitchen dashboard                               |
| 11   | System | [UC20] Xác minh vai trò người truy cập = Chef/F&B Staff                          | UC20   | Role verification                               |
| 12   | System | [UC20] Thực thi SQL query với WHERE category = 'FOOD_ALLERGY'                       | UC20   | **BR-03:** Data Minimization at SQL level |
| 13   | System | [UC20]**ẨN toàn bộ:** Medical history, Physical health, Mental health        | UC20   | Masked data                                     |
| 14   | System | Tổng hợp đơn theo bữa (Breakfast/Lunch/Dinner)                                   | UC17   | Aggregation                                     |
| 15   | System | Hiển thị Dashboard: Tên món — Số lượng — Số villa — ⚠ Cảnh báo dị ứng | UC17   | "⚠ Villa 12 — Peanut Allergy"                 |

#### Phase C: Cập nhật trạng thái bữa ăn (UC18)

| Step | Actor  | Mô tả hoạt động                                                      | UC Ref | Ghi chú              |
| ---- | ------ | ------------------------------------------------------------------------- | ------ | --------------------- |
| 16   | Chef   | Xem đơn trong queue "Đang chuẩn bị" (Status = "Ordered")             | UC18   | Preparation queue     |
| 17   | Chef   | Chọn đơn để cập nhật                                               | UC18   | Order selection       |
| 18   | System | Hiển thị chi tiết đơn                                                | UC18   | Order details         |
| 19   | Chef   | Cập nhật trạng thái: "Ordered" → "Preparing" → "Ready for Delivery" | UC18   | Status pipeline       |
| 20   | System | Ghi nhận trạng thái với timestamp                                     | UC18   | Timestamp recording   |
| 21   | System | Thông báo cho nhân viên giao món                                     | UC18   | Delivery notification |

#### Phase D: Đặt thêm A-la-carte ngoài gói (UC19)

| Step | Actor  | Mô tả hoạt động                                                     | UC Ref | Ghi chú           |
| ---- | ------ | ------------------------------------------------------------------------ | ------ | ------------------ |
| 22   | Guest  | Truy cập "Menu Extra / A-la-carte"                                      | UC19   | Extra menu         |
| 23   | System | Hiển thị danh sách món a-la-carte với giá                          | UC19   | A-la-carte catalog |
| 24   | Guest  | Chọn món và số lượng                                               | UC19   | Item selection     |
| 25   | System | Tính tổng tiền                                                        | UC19   | Calculate total    |
| 26   | Guest  | Xác nhận đơn                                                         | UC19   | Confirm order      |
| 27   | System | Lưu MEAL_ORDER (Order_Type = "A_LA_CARTE", Is_Package_Included = false) | UC19   | Extra order        |
| 28   | System | Thêm chi phí vào Villa Folio (FOLIO_LINE_ITEM, Category = "EXTRA_FB") | UC19   | Charge to folio    |
| 29   | System | Gửi đơn đến Kitchen Dashboard                                       | UC19   | To chef            |

---

## 6. WF05 — Housekeeping & Villa Operations

> **File PlantUML:** [`WF05_Housekeeping_Villa_Operations.puml`](WF05_Housekeeping_Villa_Operations.puml)

### 6.1 Tổng quan

| Field                         | Value                                                                                                                                                       |
| ----------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**         | WF05                                                                                                                                                        |
| **Tên**                | Housekeeping & Villa Operations                                                                                                                             |
| **Mục tiêu**          | Housekeeper quản lý dọn dẹp ưu tiên, cập nhật trạng thái villa, ghi nhận minibar/giặt ủi (auto-charge vào folio), báo cáo sự cố bảo trì |
| **Use Cases**           | UC26, UC27, UC28, UC29, UC30                                                                                                                                |
| **Module**              | Module 6: Housekeeping & Villa Operations                                                                                                                   |
| **Actors**              | Housekeeper, System                                                                                                                                         |
| **Cross-Module Impact** | FOLIO_LINE_ITEM (M5), VILLA.Physical_Status (M2)                                                                                                            |

### 6.2 Mô tả các bước hoạt động

#### Phase A: Dashboard dọn dẹp ưu tiên (UC26)

| Step | Actor       | Mô tả hoạt động                                                                                    | UC Ref | Ghi chú                               |
| ---- | ----------- | ------------------------------------------------------------------------------------------------------- | ------ | -------------------------------------- |
| 1    | Housekeeper | Mở Dashboard dọn dẹp theo thời gian thực                                                           | UC26   | Real-time dashboard                    |
| 2    | System      | Truy xuất danh sách Villa "Needs Cleaning" (Dirty)                                   | UC26   | Auto-detect from status                |
| 3    | System      | Truy xuất danh sách khách expected arrivals (Today's Arrivals)                                       | UC26   | Cross-reference with Receptionist data |
| 4    | System      | Tự động sắp xếp ưu tiên: P1 High (khách sắp Check-in), P2 Medium (Checkout), P3 Low (Stayover) | UC26   | Auto-prioritization                    |
| 5    | System      | Hiển thị Dashboard: tasks theo mức ưu tiên + vị trí + trạng thái                               | UC26   | Prioritized task list                  |

#### Phase B: Hoàn thành dọn dẹp & Cập nhật Villa (UC27)

| Step | Actor       | Mô tả hoạt động                                                      | UC Ref | Ghi chú                                        |
| ---- | ----------- | ------------------------------------------------------------------------- | ------ | ----------------------------------------------- |
| 6    | Housekeeper | Tiến hành dọn dẹp villa theo danh sách                               | UC27   | Physical cleaning                               |
| 7    | Housekeeper | Đánh dấu task = "Completed"                                            | UC27   | Mark complete                                   |
| 8    | System      | Ghi nhận thời gian hoàn thành (Completed_At)                          | UC27   | Timestamp                                       |
| 9    | System      | Tự động chuyển Villa.Physical_Status: "Needs Cleaning" → "Available" | UC27   | **Key outcome:** Villa ready for check-in |
| 10   | System      | Receptionist giờ có thể gán khách vào villa này                    | UC27   | Cross-module: enables UC08                      |

#### Phase C: Ghi nhận tiêu thụ Minibar (UC28)

| Step | Actor       | Mô tả hoạt động                                                   | UC Ref | Ghi chú                                          |
| ---- | ----------- | ---------------------------------------------------------------------- | ------ | ------------------------------------------------- |
| 11   | Housekeeper | Kiểm tra minibar trong quá trình dọn phòng                        | UC28   | During room makeup                                |
| 12   | Housekeeper | Nhập danh sách sản phẩm minibar đã dùng (tên + số lượng)    | UC28   | Consumption recording                             |
| 13   | System      | Tra bảng giá minibar và tính tổng (Quantity × Unit_Price)        | UC28   | Auto-calculate                                    |
| 14   | System      | Tạo MINIBAR_CONSUMPTION record liên kết với Booking                | UC28   | Record created                                    |
| 15   | System      | **Auto-push** charge vào FOLIO_LINE_ITEM (Category = "MINIBAR") | UC28   | **Cross-module:** auto-charge to Folio (M5) |

#### Phase D: Báo cáo sự cố bảo trì (UC29)

| Step | Actor       | Mô tả hoạt động                                               | UC Ref | Ghi chú                            |
| ---- | ----------- | ------------------------------------------------------------------ | ------ | ----------------------------------- |
| 16   | Housekeeper | Phát hiện thiết bị hư hỏng (điều hòa, đường ống...)   | UC29   | Damage discovery                    |
| 17   | Housekeeper | Tạo báo cáo sự cố: mô tả + thiết bị + mức nghiêm trọng | UC29   | Maintenance report                  |
| 18   | System      | Tạo MAINTENANCE_REPORT record                                     | UC29   | Record created                      |
| 19   | System      | **Tức thì** chuyển Villa.Physical_Status → "Maintenance" | UC29   | **Immediate status change**   |
| 20   | System      | Receptionist KHÔNG THỂ gán khách vào villa này               | UC29   | **Cross-module:** blocks UC08 |
| 21   | System      | Thông báo đến đội bảo trì                                  | UC29   | Maintenance team notification       |
| 22   | System      | [Sau sửa xong] Report_Status = "Resolved"                         | UC29   | Resolution                          |
| 23   | System      | Villa → "Needs Cleaning" (cần dọn trước khi Available)        | UC29   | Back to cleaning flow               |

#### Phase E: Ghi nhận dịch vụ giặt ủi (UC30)

| Step | Actor       | Mô tả hoạt động                                                   | UC Ref | Ghi chú                                          |
| ---- | ----------- | ---------------------------------------------------------------------- | ------ | ------------------------------------------------- |
| 24   | Housekeeper | Tiếp nhận yêu cầu giặt ủi từ khách                             | UC30   | Laundry request                                   |
| 25   | Housekeeper | Nhập số lượng đồ giặt                                           | UC30   | Item count                                        |
| 26   | System      | Tính chi phí giặt ủi theo bảng giá và số lượng               | UC30   | Auto-calculate                                    |
| 27   | System      | Tạo LAUNDRY_REQUEST record liên kết với Booking                    | UC30   | Record created                                    |
| 28   | System      | **Auto-push** charge vào FOLIO_LINE_ITEM (Category = "LAUNDRY") | UC30   | **Cross-module:** auto-charge to Folio (M5) |

---

## 7. WF06 — Consolidated Checkout, Billing & Analytics

> **File PlantUML:** [`WF06_Checkout_Billing_Analytics.puml`](WF06_Checkout_Billing_Analytics.puml)

### 7.1 Tổng quan

| Field                    | Value                                                                                                                                     |
| ------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------- |
| **Workflow ID**    | WF06                                                                                                                                      |
| **Tên**           | Consolidated Checkout, Billing & Analytics                                                                                                |
| **Mục tiêu**     | Tổng hợp hóa đơn (validate pending orders), thanh toán cuối, đổi villa status, đánh giá, dashboard doanh thu, xuất báo cáo |
| **Use Cases**      | UC21, UC22, UC23, UC24, UC25                                                                                                              |
| **Module**         | Module 5: Consolidated Checkout & Analytics                                                                                               |
| **Actors**         | Guest, Receptionist, Admin/Manager, System, Payment Gateway (SYS-01)                                                                      |
| **Business Rules** | BR-02 (Consolidated Billing Constraint), BR-07 (Guest Folio Aggregation)                                                                  |

### 7.2 Mô tả các bước hoạt động

#### Phase A: Tạo hóa đơn tổng hợp — Check-Out (UC21)

| Step | Actor        | Mô tả hoạt động                                                                               | UC Ref | Ghi chú                                         |
| ---- | ------------ | -------------------------------------------------------------------------------------------------- | ------ | ------------------------------------------------ |
| 1    | Receptionist | Khởi tạo quy trình Check-Out cho khách                                                         | UC21   | Checkout initiation                              |
| 2    | System       | Truy xuất tất cả charges liên kết qua Booking_ID                                              | UC21   | **BR-07:** Guest Folio Aggregation         |
| 3    | System       | Kiểm tra pending/unpaid Spa và F&B orders                                                        | UC21   | **BR-02:** Consolidated Billing Constraint |
| 4    | System       | **[Decision]** Còn đơn chưa thanh toán?                                                 | UC21   | **EF21-1:** Có → CHẶN checkout          |
| 5    | System       | Tổng hợp FOLIO: (+) Package + Extra Spa + Extra F&B + Minibar + Laundry − Deposit = Balance Due | UC21   | Dynamic calculation                              |
| 6    | System       | Hiển thị FOLIO chi tiết với từng FOLIO_LINE_ITEM                                              | UC21   | Invoice breakdown                                |
| 7    | Receptionist | Xem lại hóa đơn cùng khách                                                                   | UC21   | Joint review                                     |
| 8    | Receptionist | **[Decision]** Khách phản đối khoản phí? → Điều chỉnh/xóa dòng phí              | UC21   | **AF21-1:** Adjust line items              |
| 9    | System       | Tính lại tổng (nếu điều chỉnh)                                                              | UC21   | Recalculate                                      |
| 10   | Receptionist | Xác nhận hóa đơn là chính xác                                                              | UC21   | Confirm invoice                                  |
| 11   | System       | Chốt hóa đơn (Folio_Status = "Finalized")                                                      | UC21   | Invoice finalized                                |

#### Phase B: Thanh toán cuối & Đổi trạng thái Villa (UC22)

| Step | Actor        | Mô tả hoạt động                                                    | UC Ref | Ghi chú                                        |
| ---- | ------------ | ----------------------------------------------------------------------- | ------ | ----------------------------------------------- |
| 12   | Receptionist | Chọn phương thức thanh toán cùng khách                           | UC22   | Payment method                                  |
| 13   | System       | Hiển thị số dư còn phải thanh toán (Balance_Due)                 | UC22   | Balance display                                 |
| 14   | Receptionist | Khởi tạo thanh toán                                                  | UC22   | Initiate payment                                |
| 15   | System       | Gửi yêu cầu thanh toán đến Payment Gateway (SYS-01)               | UC22   | Gateway request                                 |
| 16   | Payment GW   | Xử lý thanh toán số dư còn lại                                   | UC22   | External processing                             |
| 17   | System       | **[Decision]** Thanh toán thành công?                          | UC22   | **EF22-1:** Thất bại → giữ checked-in |
| 18   | System       | Ghi nhận PAYMENT (Payment_Type = "FINAL_CHECKOUT", Status = "Success") | UC22   | Payment recorded                                |
| 19   | System       | Cập nhật Booking Status = "Checked-Out"                               | UC22   | Status update                                   |
| 20   | System       | Chuyển Villa Status → "Needs Cleaning" (→ WF05)                      | UC22   | **Cross-workflow:** triggers Housekeeping |
| 21   | System       | Cập nhật lịch sử lưu trú của khách                              | UC22   | Stay history                                    |
| 22   | System       | Gửi email tóm tắt checkout cho khách                                | UC22   | Checkout summary email                          |

#### Phase C: Khách đánh giá trải nghiệm (UC23)

| Step | Actor  | Mô tả hoạt động                                           | UC Ref | Ghi chú                               |
| ---- | ------ | -------------------------------------------------------------- | ------ | -------------------------------------- |
| 23   | System | Gửi email post-checkout với link đánh giá                 | UC23   | Review invitation                      |
| 24   | Guest  | Nhấn link hoặc truy cập từ "Booking của tôi"             | UC23   | **AF23-1:** From booking history |
| 25   | System | Hiển thị form đánh giá: Xếp hạng sao (1-5) + Nhận xét | UC23   | Review form                            |
| 26   | Guest  | Nhập đánh giá và xếp hạng → Gửi                       | UC23   | Submit review                          |
| 27   | System | Kiểm tra: độ dài tối thiểu + nội dung phù hợp         | UC23   | Validation                             |
| 28   | System | Lưu REVIEW record, cập nhật điểm trung bình resort       | UC23   | Aggregate rating                       |

#### Phase D: Dashboard Doanh thu — Admin (UC24)

| Step | Actor  | Mô tả hoạt động                                                           | UC Ref | Ghi chú            |
| ---- | ------ | ------------------------------------------------------------------------------ | ------ | ------------------- |
| 29   | Admin  | Truy cập "Revenue Dashboard"                                                  | UC24   | Analytics dashboard |
| 30   | System | Tổng hợp dữ liệu doanh thu từ PAYMENT và FOLIO_LINE_ITEM                 | UC24   | Data aggregation    |
| 31   | System | Render: Pie Chart (doanh thu by Packages/Spa/F&B) + Bar Chart (monthly trends) | UC24   | Visual analytics    |
| 32   | Admin  | Chọn bộ lọc khoảng thời gian                                              | UC24   | Date range filter   |
| 33   | System | Tính lại và làm mới biểu đồ                                            | UC24   | Refresh charts      |
| 34   | Admin  | Drill down vào một hạng mục → xem chi tiết line items                    | UC24   | Detail view         |

#### Phase E: Xuất báo cáo Occupancy & Utilization (UC25)

| Step | Actor  | Mô tả hoạt động                                                                                   | UC Ref | Ghi chú          |
| ---- | ------ | ------------------------------------------------------------------------------------------------------ | ------ | ----------------- |
| 35   | Admin  | Truy cập "Báo cáo" → chọn "Occupancy & Utilization Report"                                        | UC25   | Report selection  |
| 36   | Admin  | Chọn tháng và năm                                                                                  | UC25   | Month/Year filter |
| 37   | System | Tính toán: Tỷ lệ lấp đầy villa (%) + Tỷ lệ sử dụng Therapist (%)                            | UC25   | Calculation       |
| 38   | System | Tạo file Excel (.xlsx): Sheet 1 (Villa Occupancy), Sheet 2 (Therapist Utilization), Sheet 3 (Summary) | UC25   | Excel generation  |
| 39   | Admin  | Nhấn "Export to Excel" → Trình duyệt tải file                                                     | UC25   | Download          |

---

## 8. Cross-Workflow Integration Map

```mermaid
graph TD
    subgraph "WF01: Onboarding"
        A1["UC01: Register/Login"] --> A2["UC02: Health Profile"]
        A2 -.-> A3["UC05: Right to Deletion"]
    end

    subgraph "WF02: Booking"
        B0["UC04: Master Data"] --> B1["UC06: Browse Packages"]
        B1 --> B2["UC07: Book & Pay Deposit"]
        B2 --> B3["UC08: Check-In"]
        B3 --> B4["UC09: Villa Status"]
        B3 --> B5["UC10: View Itinerary"]
    end

    subgraph "WF03: Spa"
        C1["UC11: Schedule Spa"] --> C2["UC12: Auto-Find 2D"]
        C2 --> C3["UC13: Therapist View"]
        C3 --> C4["UC14: Mark Status"]
        C1 -.-> C5["UC15: Extra Spa"]
    end

    subgraph "WF04: F&B"
        D1["UC16: Auto-Filter Menu"] --> D2["UC17: Chef Dashboard"]
        D2 --> D3["UC18: Update Meal Status"]
        D1 -.-> D4["UC19: A-la-carte"]
        D2 --> D5["UC20: Data Masking"]
    end

    subgraph "WF05: Housekeeping"
        E1["UC26: Cleaning Dashboard"] --> E2["UC27: Complete Cleaning"]
        E1 --> E3["UC28: Minibar"]
        E1 --> E4["UC29: Maintenance"]
        E1 --> E5["UC30: Laundry"]
    end

    subgraph "WF06: Checkout"
        F1["UC21: Generate Invoice"] --> F2["UC22: Process Payment"]
        F2 --> F3["UC23: Submit Review"]
        F2 -.-> F4["UC24: Revenue Dashboard"]
        F4 -.-> F5["UC25: Export Report"]
    end

    %% Cross-workflow links
    A2 -->|"Health data"| C3
    A2 -->|"Dietary data"| D1
    B2 -->|"Booking created"| C1
    B2 -->|"Booking created"| D1
    B3 -->|"Villa status"| E1
    C5 -->|"Extra charge"| F1
    D4 -->|"Extra charge"| F1
    E3 -->|"Minibar charge"| F1
    E5 -->|"Laundry charge"| F1
    F2 -->|"Villa → Needs Cleaning"| E1
    E2 -->|"Villa → Available"| B4
    E4 -->|"Villa → Maintenance"| B4

    style A1 fill:#BBDEFB,stroke:#1565C0
    style A2 fill:#BBDEFB,stroke:#1565C0
    style A3 fill:#BBDEFB,stroke:#1565C0
    style B0 fill:#90CAF9,stroke:#1565C0
    style B1 fill:#90CAF9,stroke:#1565C0
    style B2 fill:#90CAF9,stroke:#1565C0
    style B3 fill:#90CAF9,stroke:#1565C0
    style B4 fill:#90CAF9,stroke:#1565C0
    style B5 fill:#90CAF9,stroke:#1565C0
    style C1 fill:#64B5F6,stroke:#1565C0
    style C2 fill:#64B5F6,stroke:#1565C0
    style C3 fill:#64B5F6,stroke:#1565C0
    style C4 fill:#64B5F6,stroke:#1565C0
    style C5 fill:#64B5F6,stroke:#1565C0
    style D1 fill:#42A5F5,stroke:#1565C0,color:#fff
    style D2 fill:#42A5F5,stroke:#1565C0,color:#fff
    style D3 fill:#42A5F5,stroke:#1565C0,color:#fff
    style D4 fill:#42A5F5,stroke:#1565C0,color:#fff
    style D5 fill:#42A5F5,stroke:#1565C0,color:#fff
    style E1 fill:#2196F3,stroke:#1565C0,color:#fff
    style E2 fill:#2196F3,stroke:#1565C0,color:#fff
    style E3 fill:#2196F3,stroke:#1565C0,color:#fff
    style E4 fill:#2196F3,stroke:#1565C0,color:#fff
    style E5 fill:#2196F3,stroke:#1565C0,color:#fff
    style F1 fill:#1E88E5,stroke:#0D47A1,color:#fff
    style F2 fill:#1E88E5,stroke:#0D47A1,color:#fff
    style F3 fill:#1E88E5,stroke:#0D47A1,color:#fff
    style F4 fill:#1E88E5,stroke:#0D47A1,color:#fff
    style F5 fill:#1E88E5,stroke:#0D47A1,color:#fff
```

### Key Integration Points

| From Workflow | To Workflow                           | Data/Trigger                    | Business Purpose                                     |
| ------------- | ------------------------------------- | ------------------------------- | ---------------------------------------------------- |
| WF01 → WF03  | Health Profile → Therapist RBAC View | Health data (physical only)     | Therapist xem ghi chú sức khỏe trước trị liệu |
| WF01 → WF04  | Dietary Profile → Auto-Filter Menu   | Dietary/allergy data            | Lọc menu tự động an toàn cho khách             |
| WF02 → WF03  | Booking → Spa Scheduling             | Booking_ID, Package sessions    | Khách đặt spa sessions trong gói                 |
| WF02 → WF04  | Booking → Meal Orders                | Booking_ID, included meals      | Khách chọn bữa ăn hàng ngày                    |
| WF02 → WF05  | Check-In → Cleaning Dashboard        | Villa status changes            | Housekeeper biết villa nào cần dọn               |
| WF03 → WF06  | Extra Spa → Folio                    | FOLIO_LINE_ITEM charge          | Phí spa thêm → hóa đơn tổng hợp              |
| WF04 → WF06  | Extra F&B → Folio                    | FOLIO_LINE_ITEM charge          | Phí F&B thêm → hóa đơn tổng hợp              |
| WF05 → WF06  | Minibar/Laundry → Folio              | FOLIO_LINE_ITEM charge          | Phí minibar/giặt → hóa đơn tổng hợp          |
| WF06 → WF05  | Checkout → Needs Cleaning            | Villa status = "Needs Cleaning" | Trigger dọn dẹp sau checkout                       |
| WF05 → WF02  | Cleaning Done → Villa Available      | Villa status = "Available"      | Villa sẵn sàng cho check-in mới                   |
| WF05 → WF02  | Maintenance → Villa Blocked          | Villa status = "Maintenance"    | Chặn Receptionist gán khách                       |

---

## 9. Appendix — Activity Diagram Files

### 9.1 PlantUML Files

| File                                                                                      | Workflow | Description                                                     |
| ----------------------------------------------------------------------------------------- | -------- | --------------------------------------------------------------- |
| [`WF01_Guest_Onboarding_Health_Profile.puml`](WF01_Guest_Onboarding_Health_Profile.puml) | WF01     | Email Registration/Verification, Health Profile, Right to Deletion      |
| [`WF02_Retreat_Booking_CheckIn.puml`](WF02_Retreat_Booking_CheckIn.puml)                 | WF02     | Browse, Book Package, Pay Deposit, Check-In, Villa Management   |
| [`WF03_Spa_Therapy_Scheduling.puml`](WF03_Spa_Therapy_Scheduling.puml)                   | WF03     | Schedule Spa (2D Match), Therapist View, Mark Status, Extra Spa |
| [`WF04_Dietary_FB_Management.puml`](WF04_Dietary_FB_Management.puml)                     | WF04     | Auto-Filter Menu, Chef Dashboard, Meal Status, A-la-carte       |
| [`WF05_Housekeeping_Villa_Operations.puml`](WF05_Housekeeping_Villa_Operations.puml)     | WF05     | Cleaning Dashboard, Minibar, Laundry, Maintenance               |
| [`WF06_Checkout_Billing_Analytics.puml`](WF06_Checkout_Billing_Analytics.puml)           | WF06     | Invoice, Payment, Review, Revenue Dashboard, Export Report      |

### 9.2 Rendering Instructions

**Option 1 — VS Code Extension:**

1. Cài extension "PlantUML" (jebbs.plantuml)
2. Mở file `.puml`
3. Nhấn `Alt + D` để preview

**Option 2 — PlantUML Online Server:**

1. Truy cập [https://www.plantuml.com/plantuml/uml/](https://www.plantuml.com/plantuml/uml/)
2. Copy & paste nội dung file `.puml`
3. Nhấn "Submit" để render

**Option 3 — Command Line:**

```bash
java -jar plantuml.jar WF01_Guest_Onboarding_Health_Profile.puml -tsvg
```

### 9.3 Color Scheme Reference

Toàn bộ 6 activity diagrams sử dụng gam màu **xanh lam (Blue)** thống nhất:

| Element           | Color Code  | Usage                       |
| ----------------- | ----------- | --------------------------- |
| Background        | `#F0F8FF` | Alice Blue — nền chung    |
| Activity          | `#BBDEFB` | Light Blue — hoạt động  |
| Border            | `#1565C0` | Dark Blue — viền          |
| Text              | `#0D47A1` | Navy — chữ                |
| Arrow             | `#1565C0` | Dark Blue — mũi tên      |
| Note              | `#E3F2FD` | Very Light Blue — ghi chú |
| Guest Lane        | `#E3F2FD` | Lightest Blue               |
| System Lane       | `#BBDEFB` | Light Blue                  |
| Receptionist Lane | `#C8E6C9` | Light Green                 |
| Therapist Lane    | `#FFECB3` | Light Amber                 |
| Chef Lane         | `#FFECB3` | Light Amber                 |
| Payment GW Lane   | `#D1C4E9` | Light Purple                |
| Admin Lane        | `#FFF9C4` | Light Yellow                |

---

*End of Workflow Modeling Document*
