# ERD Specification – Hệ thống Quản lý Villa Retreat & Spa (ISP392)

| Thông tin               | Nội dung                                                                                                |
| ------------------------ | -------------------------------------------------------------------------------------------------------- |
| Tên sơ đồ            | ISP392_ERD                                                                                               |
| Phiên bản tài liệu   | 2.0                                                                                                      |
| Nguồn                   | `Entity_Relationship_Diagram.puml`, mục 3.2 *Entity Descriptions*, mục 3.3 *Data Business Rules* |
| Số thực thể           | 31 (đối chiếu lại với PUML: khớp)                                                                  |
| Số quan hệ             | 36 (đối chiếu lại với PUML: khớp)                                                                  |
| Số quy tắc nghiệp vụ | 16 (BR-01 → BR-16)                                                                                      |
| Số module               | 6 phân hệ (tương ứng 6 thành viên, chia thành 7 cụm thực thể dữ liệu - mục 2)                        |

> **Phạm vi đối chiếu.** PUML chỉ khai báo tên thuộc tính, PK/FK và `unique`; không có kiểu dữ liệu hay NULL/NOT NULL. Cột "Kiểu gợi ý" là suy luận, cần xác nhận khi thiết kế database vật lý.
> Các điều khoản pháp lý (Nghị định 356/2025, Luật Cư trú 2020) được trích **đúng như tài liệu nghiệp vụ cung cấp**, chưa được kiểm chứng độc lập.

### Ký hiệu đánh dấu trong tài liệu

| Ký hiệu | Ý nghĩa                                                                                           |
| --------- | --------------------------------------------------------------------------------------------------- |
| ✅        | ERD (PUML) đã hỗ trợ đầy đủ                                                                 |
| ⚠️      | ERD hỗ trợ một phần, cần bổ sung hoặc cần tầng ứng dụng/DB enforce                       |
| ❌        | ERD chưa hỗ trợ, cần chỉnh sửa PUML                                                           |
| ➕        | Đề xuất bổ sung (không có trong PUML hiện tại)                                              |
| 🆕        | Thực thể có trong PUML nhưng**không** được mô tả ở mục 3.2 tài liệu nghiệp vụ |

---

## 1. Quy ước ký hiệu quan hệ

| Ký hiệu    | Ý nghĩa                     |
| ------------ | ----------------------------- |
| **PK** | Primary Key – khóa chính   |
| **FK** | Foreign Key – khóa ngoại   |
| **UQ** | Unique – giá trị duy nhất |
| `\|\|`       | Đúng một (1)               |
| `o\|`       | Không hoặc một (0..1)      |
| `o{`       | Không hoặc nhiều (0..N)    |
| `\|{`       | Một hoặc nhiều (1..N)      |

---

## 2. Tổng quan module

Hệ thống được thiết kế theo **6 phân hệ nghiệp vụ chính (tương ứng 6 thành viên phụ trách)**, trong đó Module 1 bao gồm cả phần Xác thực người dùng và Quản trị Dữ liệu chủ (Master Data - UC04):

| Phân hệ (Module) | Cụm thực thể dữ liệu | Thực thể | Phụ trách & Phạm vi UC |
| :--- | :--- | :--- | :--- |
| **Module 1** | **Xác thực & Hồ sơ sức khỏe** | `account`, `role`, `account_role`, `guest_profile`, `health_profile`, `consent_record`, `audit_log` | Sinh viên 1 (UC01–UC03, UC05) |
| **Module 1 (Mở rộng)** | **Dữ liệu chủ (Master Data)** | `villa_category`, `villa`, `spa_service`, `treatment_room`, `retreat_package`, `package_spa_inclusion` | Sinh viên 1 (UC04 - Master Data Admin) |
| **Module 2** | **Đặt phòng & Check-in (Booking)** | `booking`, `room_booking`, `residence_declaration` | Sinh viên 2 (UC06–UC10) |
| **Module 3** | **Lịch Spa (Spa 2D Engine)** | `spa_session`, `therapist_schedule` | Sinh viên 3 (UC11–UC15) |
| **Module 4** | **Ẩm thực theo chế độ (Dietary F&B)** | `menu_item`, `daily_meal_order`, `meal_order_item`, `extra_fb_order`, `extra_fb_order_item` | Sinh viên 4 (UC16–UC20) |
| **Module 5** | **Quyết toán Folio & Đánh giá (Checkout)** | `folio`, `folio_line_item`, `payment`, `review` | Sinh viên 5 (UC21–UC25) |
| **Module 6** | **Buồng phòng & Bảo trì (Housekeeping)** | `cleaning_task`, `minibar_consumption`, `maintenance_report`, `laundry_request` | Sinh viên 6 (UC26–UC30) |

**Thực thể trung tâm:** `room_booking` là "hub" – spa, ăn uống, minibar, giặt ủi, khai báo lưu trú và folio đều neo vào `room_booking`. `account` là điểm neo của mọi tác nhân (khách, therapist, housekeeper, người báo cáo bảo trì, người tạo audit log).

---

## 3. Sơ đồ quan hệ (Mermaid)

> `booking → room_booking` được vẽ là **1..N** theo quy tắc "một Booking phải có ít nhất một Room_Booking" (PUML hiện đang vẽ 0..N, xem mục 11, G-04).

```mermaid
erDiagram
    account ||--o{ account_role : has
    role ||--o{ account_role : has
    account ||--o| guest_profile : "is"
    guest_profile ||--o{ health_profile : has
    guest_profile ||--o{ consent_record : gives
    account ||--o{ audit_log : performs

    villa_category ||--o{ villa : classifies
    retreat_package ||--o{ package_spa_inclusion : includes
    spa_service ||--o{ package_spa_inclusion : "included in"

    guest_profile ||--o{ booking : makes
    retreat_package ||--o{ booking : "booked as"
    booking ||--|{ room_booking : contains
    villa ||--o{ room_booking : "assigned to"
    room_booking ||--o| residence_declaration : declares

    room_booking ||--o{ spa_session : has
    spa_service ||--o{ spa_session : "type of"
    account ||--o{ spa_session : "therapist"
    treatment_room ||--o{ spa_session : hosts
    account ||--o{ therapist_schedule : works

    room_booking ||--o{ daily_meal_order : has
    daily_meal_order ||--o{ meal_order_item : contains
    menu_item ||--o{ meal_order_item : "ordered as"
    room_booking ||--o{ extra_fb_order : places
    extra_fb_order ||--o{ extra_fb_order_item : contains
    menu_item ||--o{ extra_fb_order_item : "ordered as"

    room_booking ||--|| folio : billed
    folio ||--o{ folio_line_item : lists
    folio ||--o{ payment : receives
    guest_profile ||--o{ review : writes
    booking ||--o{ review : "reviewed in"

    villa ||--o{ cleaning_task : needs
    account ||--o{ cleaning_task : "assigned to"
    room_booking ||--o{ minibar_consumption : records
    villa ||--o{ maintenance_report : has
    account ||--o{ maintenance_report : reports
    room_booking ||--o{ laundry_request : requests
```

---

## 4. Đặc tả chi tiết thực thể

Mỗi thực thể gồm: **Mục đích**, **Định danh nghiệp vụ**, **Vòng đời trạng thái**, bảng thuộc tính (đúng theo PUML) và **đề xuất bổ sung** (➕) nếu tài liệu nghiệp vụ yêu cầu điều mà PUML chưa có.

### 4.1. Module 1A – Xác thực & Hồ sơ sức khỏe (Auth & Sensitive Health)

#### 4.1.1. `account` – Tài khoản người dùng

| Mục                    | Nội dung                                                                                                                                                                           |
| ----------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Mọi người có tài khoản trong hệ thống, bất kể vai trò (Guest hoặc Staff).                                                                                               |
| Định danh nghiệp vụ | Email (và username, nếu dùng) phải duy nhất trên toàn hệ thống.                                                                                                            |
| Vòng đời             | **Unverified** (chờ xác nhận email) → **Active** (bình thường) ↔ **Inactive** (vô hiệu hóa/đình chỉ). Suy ra từ `is_verified` và `is_active`. |

| Thuộc tính  | Khóa | Kiểu gợi ý | Mô tả                                                                                |
| ------------- | ----- | ------------- | -------------------------------------------------------------------------------------- |
| account_id    | PK    | BIGINT / UUID | Mã tài khoản                                                                        |
| full_name     |       | VARCHAR       | Họ tên đầy đủ                                                                    |
| email         | UQ    | VARCHAR       | Email đăng nhập, duy nhất (BR-01)                                                  |
| password_hash |       | VARCHAR       | Mật khẩu đã băm (không lưu mật khẩu gốc)                                     |
| phone         |       | VARCHAR       | Số điện thoại                                                                      |
| account_type  |       | ENUM          | `GUEST` / `STAFF` – phân loại chung; quyền chi tiết do `role` quyết định |
| is_verified   |       | BOOLEAN       | Đã xác nhận email chưa (Unverified = FALSE)                                       |
| is_active     |       | BOOLEAN       | Còn hoạt động (Inactive = FALSE)                                                   |
| created_at    |       | TIMESTAMP     | Thời điểm tạo                                                                      |
| updated_at    |       | TIMESTAMP     | Thời điểm cập nhật gần nhất                                                     |

➕ **Đề xuất:** tài liệu nghiệp vụ nhắc "Username and email must be unique" nhưng PUML **không có** cột `username`. Hoặc thêm `username` (UQ), hoặc sửa lại tài liệu chỉ yêu cầu email duy nhất (xem G-05).

#### 4.1.2. `role` – Vai trò (RBAC)

| Mục                    | Nội dung                                                                                 |
| ----------------------- | ----------------------------------------------------------------------------------------- |
| Mục đích             | Định nghĩa vai trò cho Role-Based Access Control.                                     |
| Định danh nghiệp vụ | `role_name` duy nhất. Giá trị mẫu: Guest, Receptionist, Spa Therapist, Chef, Admin. |
| Vòng đời             | Dữ liệu từ điển tĩnh, hiếm khi thay đổi.                                         |

| Thuộc tính | Khóa | Kiểu gợi ý | Mô tả                  |
| ------------ | ----- | ------------- | ------------------------ |
| role_id      | PK    | INT           | Mã vai trò             |
| role_name    | UQ    | VARCHAR       | Tên vai trò, duy nhất |
| description  |       | TEXT          | Mô tả vai trò         |
| permissions  |       | TEXT / JSON   | Danh sách quyền hạn   |

➕ **Lưu ý:** danh sách mẫu chưa có vai trò cho `cleaning_task.assigned_account_id` (nhân viên buồng phòng) và người xử lý bảo trì. Cần thêm ví dụ `Housekeeper`, `Maintenance` vào dữ liệu khởi tạo (seed data) của `role`.

#### 4.1.3. `account_role` – Gán vai trò cho tài khoản 🆕

Bảng trung gian N–N giữa `account` và `role`. Một tài khoản có thể có nhiều vai trò.

| Thuộc tính | Khóa             | Kiểu gợi ý | Mô tả     |
| ------------ | ----------------- | ------------- | ----------- |
| account_id   | PK, FK → account | BIGINT / UUID | Tài khoản |
| role_id      | PK, FK → role    | INT           | Vai trò    |

*Khóa chính tổng hợp: (account_id, role_id).*

#### 4.1.4. `guest_profile` – Hồ sơ khách

| Mục                    | Nội dung                                                                                                                             |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Lưu thông tin cá nhân và giấy tờ pháp lý mở rộng của khách resort.                                                       |
| Định danh nghiệp vụ | Quan hệ 1–1 chặt với`account` (mỗi hồ sơ thuộc đúng một tài khoản; mỗi tài khoản khách có tối đa một hồ sơ). |
| Vòng đời             | Tồn tại chừng nào`account` cha còn tồn tại (xóa/cascade theo `account`).                                                  |

| Thuộc tính      | Khóa             | Kiểu gợi ý | Mô tả                                                    |
| ----------------- | ----------------- | ------------- | ---------------------------------------------------------- |
| guest_profile_id  | PK                | BIGINT / UUID | Mã hồ sơ khách                                         |
| account_id        | FK → account, UQ | BIGINT / UUID | Tài khoản sở hữu                                       |
| date_of_birth     |                   | DATE          | Ngày sinh                                                 |
| gender            |                   | ENUM          | Giới tính                                                |
| nationality       |                   | VARCHAR       | Quốc tịch                                                |
| id_number         |                   | VARCHAR       | Số giấy tờ tùy thân (**phải mã hóa**, BR-05) |
| id_type           |                   | ENUM          | Loại giấy tờ (CCCD, hộ chiếu…)                       |
| id_data_encrypted |                   | BLOB / TEXT   | Dữ liệu giấy tờ đã mã hóa (chi tiết hộ chiếu…) |

⚠️ **Lưu ý bảo mật:** BR-05 yêu cầu ID number được mã hóa at-rest, nhưng cột `id_number` không có hậu tố `_encrypted` trong khi `id_data_encrypted` thì có. Cần quyết định rõ: `id_number` lưu ciphertext (đổi tên `id_number_encrypted`) hoặc bỏ cột plaintext (G-08). Trong tài liệu nghiệp vụ, "ID number (encrypted)" là thuộc tính nghiệp vụ chính.

#### 4.1.5. `health_profile` – Hồ sơ sức khỏe

| Mục                    | Nội dung                                                                                                |
| ----------------------- | -------------------------------------------------------------------------------------------------------- |
| Mục đích             | Kho dữ liệu**rất nhạy cảm** về tình trạng thể chất và dị ứng thực phẩm của khách. |
| Định danh nghiệp vụ | Một khách có**nhiều** hồ sơ (ví dụ: một cho dị ứng đậu phộng, một cho đau lưng).  |
| Vòng đời             | **Active → Deleted** (xóa mềm, đáp ứng Right to Deletion, BR-04).                            |

| Thuộc tính      | Khóa               | Kiểu gợi ý | Mô tả                                                                                                        |
| ----------------- | ------------------- | ------------- | -------------------------------------------------------------------------------------------------------------- |
| health_profile_id | PK                  | BIGINT / UUID | Mã hồ sơ sức khỏe                                                                                         |
| guest_profile_id  | FK → guest_profile | BIGINT / UUID | Khách sở hữu                                                                                                |
| data_category     |                     | ENUM          | `FOOD` (dị ứng/chế độ ăn) hoặc `PHYSICAL` (tình trạng thể chất) – cơ sở phân quyền (BR-03) |
| condition_name    |                     | VARCHAR       | Tên tình trạng                                                                                              |
| severity          |                     | ENUM          | Mức độ nghiêm trọng                                                                                       |
| notes_encrypted   |                     | BLOB / TEXT   | Ghi chú y tế đã mã hóa (BR-05)                                                                           |
| consent_given     |                     | BOOLEAN       | Cờ đồng ý tại thời điểm tạo; phải TRUE mới được lưu (BR-02)                                     |
| consent_timestamp |                     | TIMESTAMP     | Thời điểm đồng ý                                                                                         |
| is_deleted        |                     | BOOLEAN       | Cờ xóa mềm                                                                                                  |
| deleted_at        |                     | TIMESTAMP     | Thời điểm xóa mềm                                                                                         |

⚠️ `consent_given` / `consent_timestamp` trùng lặp một phần với `consent_record`. Khuyến nghị coi `consent_record` là nguồn sự thật có thể kiểm toán; `health_profile.consent_*` là bản sao tiện truy vấn, hoặc thay bằng FK `consent_id` (G-17).

#### 4.1.6. `consent_record` – Nhật ký đồng ý

| Mục                    | Nội dung                                                                                                                       |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Nhật ký**có thể kiểm toán** về sự đồng ý rõ ràng của khách cho việc lưu dữ liệu sức khỏe nhạy cảm. |
| Định danh nghiệp vụ | Tổ hợp duy nhất (`guest_profile_id`, `consent_type`).                                                                    |
| Vòng đời             | Bản ghi**vĩnh viễn, không được sửa** sau khi đã ghi.                                                            |

| Thuộc tính      | Khóa               | Kiểu gợi ý  | Mô tả                                                                               |
| ----------------- | ------------------- | -------------- | ------------------------------------------------------------------------------------- |
| consent_id        | PK                  | BIGINT / UUID  | Mã bản ghi đồng ý                                                                |
| guest_profile_id  | FK → guest_profile | BIGINT / UUID  | Khách                                                                                |
| consent_type      |                     | ENUM / VARCHAR | Loại đồng ý (xử lý dữ liệu sức khỏe thể chất, dị ứng…)                 |
| is_consented      |                     | BOOLEAN        | TRUE khi khách tích chọn chủ động; UI**không** được tick sẵn (BR-02) |
| consent_timestamp |                     | TIMESTAMP      | Thời điểm ghi nhận                                                                |
| ip_address        |                     | VARCHAR(45)    | IP lúc đồng ý (đủ chỗ cho IPv6)                                                |

⚠️ **Mâu thuẫn thiết kế cần quyết định (G-07):** "Unique (guest, type)" + "không được sửa" khiến khách **không thể rút lại** đồng ý (không update được, không thêm dòng mới được). Phương án đề xuất: (a) cho phép nhiều dòng theo thời gian, unique trên (`guest_profile_id`, `consent_type`, `consent_timestamp`), dòng mới nhất có hiệu lực; hoặc (b) giữ unique nhưng việc rút đồng ý được thực hiện qua soft-delete `health_profile` + ghi `audit_log`. Cần xác nhận với đội nghiệp vụ.

#### 4.1.7. `audit_log` – Nhật ký kiểm toán

| Mục                    | Nội dung                                                                                              |
| ----------------------- | ------------------------------------------------------------------------------------------------------ |
| Mục đích             | Dấu vết bảo mật/tuân thủ cho mọi truy cập, sửa đổi, xóa dữ liệu nhạy cảm.              |
| Định danh nghiệp vụ | Không có khóa tự nhiên; dùng ID sinh bởi hệ thống.                                            |
| Vòng đời             | **Append-only, vĩnh viễn, bất biến** – không ai (kể cả Admin) được sửa/xóa (BR-09). |

| Thuộc tính    | Khóa         | Kiểu gợi ý     | Mô tả                                                    |
| --------------- | ------------- | ----------------- | ---------------------------------------------------------- |
| log_id          | PK            | BIGINT (identity) | Mã log                                                    |
| account_id      | FK → account | BIGINT / UUID     | Tài khoản thực hiện hành động (người tác động) |
| action          |               | VARCHAR / ENUM    | Hành động (VIEW, CREATE, UPDATE, DELETE…)              |
| entity_affected |               | VARCHAR           | Thực thể/bản ghi bị tác động                        |
| timestamp       |               | TIMESTAMP         | Thời điểm thực hiện                                   |
| details         |               | TEXT / JSON       | Chi tiết (không chứa dữ liệu sức khỏe dạng rõ)    |

➕ Khuyến nghị tách `entity_affected` thành `entity_type` + `entity_id` để truy vết chính xác (G-09). `account_id` cần cho phép NULL hoặc có tài khoản "SYSTEM" cho các job tự động (Night Audit…).

---

### 4.2. Module 1B – Dữ liệu chủ (Master Data - UC04 Admin)

#### 4.2.1. `villa_category` – Hạng villa

| Mục                    | Nội dung                                                                        |
| ----------------------- | -------------------------------------------------------------------------------- |
| Mục đích             | Phân loại villa, quyết định sức chứa, giá và tiện nghi.                |
| Định danh nghiệp vụ | `category_name` duy nhất (ví dụ "Pool Villa Suite").                        |
| Vòng đời             | **Active** (nhận booking mới) · **Inactive** (ngừng khai thác). |

| Thuộc tính         | Khóa | Kiểu gợi ý | Mô tả                  |
| -------------------- | ----- | ------------- | ------------------------ |
| villa_category_id    | PK    | INT           | Mã hạng villa          |
| category_name        | UQ    | VARCHAR       | Tên hạng               |
| description          |       | TEXT          | Mô tả                  |
| max_occupancy        |       | INT           | Sức chứa tối đa      |
| base_price_per_night |       | DECIMAL(12,2) | Giá cơ bản mỗi đêm |
| amenities            |       | TEXT / JSON   | Tiện nghi               |
| is_active            |       | BOOLEAN       | Còn áp dụng           |

#### 4.2.2. `villa` – Villa

| Mục                    | Nội dung                                                                                                                            |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------ |
| Mục đích             | Đơn vị phòng vật lý gán cho khách, theo dõi bằng**ma trận trạng thái PMS 2 chiều** (Front Desk × Housekeeping). |
| Định danh nghiệp vụ | `villa_number` duy nhất tuyệt đối trong toàn resort.                                                                          |
| Vòng đời             | Xem mục 7.1: Front Desk {Vacant, Expected Arrival, Occupied, Departure, OOO, OOS}; Housekeeping {Clean, Dirty}.                     |

| Thuộc tính        | Khóa                | Kiểu gợi ý | Mô tả                                                                         |
| ------------------- | -------------------- | ------------- | ------------------------------------------------------------------------------- |
| villa_id            | PK                   | INT           | Mã villa                                                                       |
| villa_category_id   | FK → villa_category | INT           | Hạng villa                                                                     |
| villa_number        | UQ                   | VARCHAR       | Số hiệu villa                                                                 |
| front_desk_status   |                      | ENUM          | `VACANT`, `EXPECTED_ARRIVAL`, `OCCUPIED`, `DEPARTURE`, `OOO`, `OOS` |
| housekeeping_status |                      | ENUM          | `CLEAN`, `DIRTY`                                                            |
| floor               |                      | INT / VARCHAR | Tầng / khu vực                                                                |
| notes               |                      | TEXT          | Ghi chú                                                                        |

Hai trạng thái là **hai cột độc lập**; mọi tổ hợp đều có thể tồn tại nhưng chỉ một số tổ hợp cho phép check-in (BR-11).

#### 4.2.3. `spa_service` – Dịch vụ spa

| Mục                    | Nội dung                                                          |
| ----------------------- | ------------------------------------------------------------------ |
| Mục đích             | Định nghĩa các liệu trình có thể cung cấp.                |
| Định danh nghiệp vụ | `service_name` duy nhất. ⚠️ PUML chưa đánh `<<unique>>`. |
| Vòng đời             | **Active / Inactive**.                                       |

| Thuộc tính     | Khóa   | Kiểu gợi ý | Mô tả                                   |
| ---------------- | ------- | ------------- | ----------------------------------------- |
| spa_service_id   | PK      | INT           | Mã dịch vụ                             |
| service_name     | UQ (➕) | VARCHAR       | Tên dịch vụ                            |
| description      |         | TEXT          | Mô tả                                   |
| duration_minutes |         | INT           | Thời lượng (phút)                     |
| price            |         | DECIMAL(12,2) | Đơn giá (dùng khi`is_extra = TRUE`) |
| category         |         | VARCHAR       | Nhóm dịch vụ                           |
| is_active        |         | BOOLEAN       | Còn cung cấp                            |

#### 4.2.4. `treatment_room` – Phòng trị liệu

| Mục                    | Nội dung                                                       |
| ----------------------- | --------------------------------------------------------------- |
| Mục đích             | Không gian vật lý nơi liệu trình diễn ra.                |
| Định danh nghiệp vụ | `room_name` duy nhất. ⚠️ PUML chưa đánh `<<unique>>`. |
| Vòng đời             | **Available ↔ In Use ↔ Maintenance**.                   |

| Thuộc tính      | Khóa   | Kiểu gợi ý | Mô tả                                    |
| ----------------- | ------- | ------------- | ------------------------------------------ |
| treatment_room_id | PK      | INT           | Mã phòng                                 |
| room_name         | UQ (➕) | VARCHAR       | Tên phòng                                |
| room_type         |         | VARCHAR       | Loại phòng                               |
| equipment         |         | TEXT          | Trang thiết bị                           |
| capacity          |         | INT           | Sức chứa                                 |
| status            |         | ENUM          | `AVAILABLE`, `IN_USE`, `MAINTENANCE` |

#### 4.2.5. `retreat_package` – Gói retreat

| Mục                    | Nội dung                                                                                                         |
| ----------------------- | ----------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Gói trải nghiệm wellness trọn gói: lưu trú + spa + chế độ ăn.                                          |
| Định danh nghiệp vụ | `package_name` duy nhất. ⚠️ PUML chưa đánh `<<unique>>`.                                                |
| Vòng đời             | **Active** (được bán) · **Inactive** (ngừng bán). Chỉ gói Active mới được đặt (BR-08). |

| Thuộc tính          | Khóa   | Kiểu gợi ý | Mô tả                                                 |
| --------------------- | ------- | ------------- | ------------------------------------------------------- |
| package_id            | PK      | INT           | Mã gói                                                |
| package_name          | UQ (➕) | VARCHAR       | Tên gói                                               |
| description           |         | TEXT          | Mô tả                                                 |
| goal_category         |         | VARCHAR       | Nhóm mục tiêu (Detox, thư giãn, giảm cân…)      |
| duration_days         |         | INT           | Số ngày                                               |
| total_price           |         | DECIMAL(12,2) | Tổng giá gói                                         |
| included_spa_sessions |         | INT           | Số buổi spa bao gồm (dữ liệu dẫn xuất, xem G-20) |
| included_meal_plan    |         | VARCHAR       | Chế độ ăn bao gồm                                  |
| is_active             |         | BOOLEAN       | Còn bán                                               |

#### 4.2.6. `package_spa_inclusion` – Dịch vụ spa trong gói 🆕

Bảng trung gian N–N giữa `retreat_package` và `spa_service`.

| Thuộc tính   | Khóa                 | Kiểu gợi ý | Mô tả                                  |
| -------------- | --------------------- | ------------- | ---------------------------------------- |
| package_spa_id | PK                    | INT           | Mã dòng                                |
| package_id     | FK → retreat_package | INT           | Gói retreat                             |
| spa_service_id | FK → spa_service     | INT           | Dịch vụ spa                            |
| quantity       |                       | INT           | Số buổi của dịch vụ này trong gói |

➕ Nên có UQ (`package_id`, `spa_service_id`) để không lặp dòng.

---

### 4.3. Module 2 – Đặt phòng & Check-in (Booking & Check-in)

#### 4.3.1. `booking` – Đơn đặt

| Mục                    | Nội dung                                                                                                                |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Mục đích             | Đặt chỗ**mang tính tài chính** của khách cho một gói retreat trong khoảng ngày cụ thể.               |
| Định danh nghiệp vụ | Không có khóa tự nhiên; phân biệt bằng ID hệ thống.                                                            |
| Vòng đời             | **Pending Deposit → Confirmed → Checked-In → Checked-Out** (kết thúc) hoặc **Cancelled** (kết thúc). |

| Thuộc tính     | Khóa                 | Kiểu gợi ý | Mô tả                                                                            |
| ---------------- | --------------------- | ------------- | ---------------------------------------------------------------------------------- |
| booking_id       | PK                    | BIGINT / UUID | Mã đơn đặt                                                                    |
| guest_profile_id | FK → guest_profile   | BIGINT / UUID | Khách đặt                                                                       |
| package_id       | FK → retreat_package | INT           | Gói đã chọn (phải Active – BR-08)                                            |
| check_in_date    |                       | DATE          | Ngày nhận phòng dự kiến                                                       |
| check_out_date   |                       | DATE          | Ngày trả phòng dự kiến (CHECK > check_in_date)                                |
| booking_status   |                       | ENUM          | `PENDING_PAYMENT`, `CONFIRMED`, `CHECKED_IN`, `CANCELLED`, `CHECKED_OUT` |
| total_cost       |                       | DECIMAL(12,2) | Tổng chi phí                                                                     |
| created_at       |                       | TIMESTAMP     | Thời điểm tạo                                                                  |

#### 4.3.2. `room_booking` – Gán villa cho đơn đặt

| Mục                    | Nội dung                                                                                        |
| ----------------------- | ------------------------------------------------------------------------------------------------ |
| Mục đích             | Gán đơn đặt vào**villa cụ thể**; là hub của folio và mọi dịch vụ phát sinh. |
| Định danh nghiệp vụ | Một`booking` phải có **ít nhất một** `room_booking`.                             |
| Vòng đời             | **Reserved → Checked-In → Checked-Out**.                                                 |

| Thuộc tính          | Khóa         | Kiểu gợi ý | Mô tả                                       |
| --------------------- | ------------- | ------------- | --------------------------------------------- |
| room_booking_id       | PK            | BIGINT / UUID | Mã                                           |
| booking_id            | FK → booking | BIGINT / UUID | Đơn đặt                                   |
| villa_id              | FK → villa   | INT           | Villa được gán                            |
| assigned_villa_number |               | VARCHAR       | Số villa lúc gán (snapshot lịch sử)      |
| check_in_actual       |               | TIMESTAMP     | Thời điểm nhận phòng thực tế           |
| check_out_actual      |               | TIMESTAMP     | Thời điểm trả phòng thực tế            |
| status                |               | ENUM          | `RESERVED`, `CHECKED_IN`, `CHECKED_OUT` |

#### 4.3.3. `residence_declaration` – Khai báo lưu trú

| Mục                    | Nội dung                                                                                                                              |
| ----------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Bản ghi pháp lý phục vụ báo cáo lưu trú với công an địa phương, theo Luật Cư trú 2020 (theo tài liệu nghiệp vụ). |
| Định danh nghiệp vụ | Ánh xạ**1–1 chặt** với `room_booking`.                                                                                    |
| Vòng đời             | **Draft → Reported to Authority** (suy ra từ `reported_to_authority`).                                                       |

| Thuộc tính          | Khóa                  | Kiểu gợi ý | Mô tả                        |
| --------------------- | ---------------------- | ------------- | ------------------------------ |
| declaration_id        | PK                     | BIGINT        | Mã khai báo                  |
| room_booking_id       | FK → room_booking, UQ | BIGINT / UUID | Lượt lưu trú               |
| guest_name            |                        | VARCHAR       | Họ tên khách khai báo      |
| id_number_encrypted   |                        | BLOB / TEXT   | Số giấy tờ đã mã hóa    |
| nationality           |                        | VARCHAR       | Quốc tịch                    |
| declared_date         |                        | DATE          | Ngày khai báo                |
| reported_to_authority |                        | BOOLEAN       | FALSE = Draft, TRUE = Reported |

⚠️ Quan hệ PUML là 1–**0..1**, nghiệp vụ nói "strict 1-to-1". Cần làm rõ: bản ghi được tạo tự động ở Draft khi check-in (khi đó là 1–1 thực sự) hay tạo thủ công. Ngoài ra nếu một villa có nhiều khách lưu trú, mô hình 1 `room_booking` – 1 khai báo không đủ chỗ cho khách đi cùng (G-12).

---

### 4.4. Module 3 – Lịch Spa (Spa Scheduling 2D Engine)

#### 4.4.1. `spa_session` – Buổi spa

| Mục                    | Nội dung                                                                                           |
| ----------------------- | --------------------------------------------------------------------------------------------------- |
| Mục đích             | Lịch hẹn trị liệu liên kết khách (qua`room_booking`), therapist, phòng và dịch vụ.     |
| Định danh nghiệp vụ | Therapist**và** Phòng trị liệu không được trùng thời gian với buổi khác (BR-06). |
| Vòng đời             | **Scheduled → Completed** / **No-Show** / **Cancelled** (3 trạng thái cuối).  |

| Thuộc tính         | Khóa                | Kiểu gợi ý | Mô tả                                                        |
| -------------------- | -------------------- | ------------- | -------------------------------------------------------------- |
| session_id           | PK                   | BIGINT        | Mã buổi spa                                                  |
| room_booking_id      | FK → room_booking   | BIGINT / UUID | Lượt lưu trú của khách                                   |
| spa_service_id       | FK → spa_service    | INT           | Dịch vụ                                                      |
| therapist_account_id | FK → account        | BIGINT / UUID | Therapist phụ trách (tài khoản có vai trò Spa Therapist) |
| treatment_room_id    | FK → treatment_room | INT           | Phòng trị liệu                                              |
| session_date         |                      | DATE          | Ngày thực hiện                                              |
| start_time           |                      | TIME          | Giờ bắt đầu                                                |
| end_time             |                      | TIME          | Giờ kết thúc (CHECK > start_time)                           |
| session_status       |                      | ENUM          | `SCHEDULED`, `COMPLETED`, `NO_SHOW`, `CANCELLED`       |
| is_extra             |                      | BOOLEAN       | TRUE = buổi mua thêm ngoài gói → tính phí vào folio    |
| notes                |                      | TEXT          | Ghi chú                                                       |
| completed_at         |                      | TIMESTAMP     | Thời điểm hoàn thành                                      |

#### 4.4.2. `therapist_schedule` – Lịch làm việc therapist 🆕

| Thuộc tính         | Khóa         | Kiểu gợi ý | Mô tả            |
| -------------------- | ------------- | ------------- | ------------------ |
| schedule_id          | PK            | BIGINT        | Mã lịch          |
| therapist_account_id | FK → account | BIGINT / UUID | Therapist          |
| work_date            |               | DATE          | Ngày làm việc   |
| start_time           |               | TIME          | Giờ bắt đầu ca |
| end_time             |               | TIME          | Giờ kết thúc ca |
| is_available         |               | BOOLEAN       | Còn nhận lịch   |

BR-06 chỉ nêu kiểm tra trùng lịch giữa các `spa_session`; việc buổi spa phải nằm trong ca `therapist_schedule` đang `is_available = TRUE` là suy luận hợp lý, cần xác nhận (G-15).

---

### 4.5. Module 4 – Ẩm thực theo chế độ (Dietary F&B)

#### 4.5.1. `menu_item` – Món trong thực đơn 🆕

| Thuộc tính | Khóa | Kiểu gợi ý | Mô tả                                         |
| ------------ | ----- | ------------- | ----------------------------------------------- |
| menu_item_id | PK    | INT           | Mã món                                        |
| item_name    |       | VARCHAR       | Tên món                                       |
| description  |       | TEXT          | Mô tả                                         |
| category     |       | VARCHAR       | Nhóm món                                      |
| meal_type    |       | ENUM          | Bữa (sáng, trưa, tối, phụ…)               |
| price        |       | DECIMAL(12,2) | Giá bán (dùng cho Extra F&B)                 |
| allergens    |       | TEXT / JSON   | Chất gây dị ứng                             |
| dietary_tags |       | TEXT / JSON   | Nhãn chế độ ăn (chay, keto, gluten-free…) |
| is_available |       | BOOLEAN       | Còn phục vụ                                  |

`allergens` được Chef dùng đối chiếu với `health_profile` (loại `FOOD`) ở tầng ứng dụng; không có FK trực tiếp.

#### 4.5.2. `daily_meal_order` – Đơn ăn hằng ngày (đã gồm trong gói)

| Mục                    | Nội dung                                                                                             |
| ----------------------- | ----------------------------------------------------------------------------------------------------- |
| Mục đích             | Bữa ăn thuộc gói,**không** tính thêm phí.                                               |
| Định danh nghiệp vụ | Liên kết trực tiếp với`room_booking`.                                                          |
| Vòng đời             | **Ordered → Preparing → Ready → Delivered** (kết thúc) / **Cancelled** (kết thúc). |

| Thuộc tính         | Khóa              | Kiểu gợi ý | Mô tả                                                             |
| -------------------- | ------------------ | ------------- | ------------------------------------------------------------------- |
| meal_order_id        | PK                 | BIGINT        | Mã đơn ăn                                                       |
| room_booking_id      | FK → room_booking | BIGINT / UUID | Lượt lưu trú                                                    |
| order_date           |                    | DATE          | Ngày ăn                                                           |
| meal_time            |                    | ENUM / TIME   | Bữa/khung giờ                                                     |
| order_status         |                    | ENUM          | `ORDERED`, `PREPARING`, `READY`, `DELIVERED`, `CANCELLED` |
| is_package_included  |                    | BOOLEAN       | TRUE = nằm trong gói                                              |
| special_instructions |                    | TEXT          | Yêu cầu đặc biệt                                               |

#### 4.5.3. `meal_order_item` – Chi tiết đơn ăn hằng ngày 🆕

| Thuộc tính        | Khóa                  | Kiểu gợi ý | Mô tả                                 |
| ------------------- | ---------------------- | ------------- | --------------------------------------- |
| order_item_id       | PK                     | BIGINT        | Mã dòng                               |
| meal_order_id       | FK → daily_meal_order | BIGINT        | Đơn ăn                               |
| menu_item_id        | FK → menu_item        | INT           | Món                                    |
| quantity            |                        | INT           | Số lượng (CHECK > 0)                 |
| item_price_at_order |                        | DECIMAL(12,2) | Giá tại thời điểm đặt (snapshot) |

#### 4.5.4. `extra_fb_order` – Đơn F&B phát sinh

| Mục                    | Nội dung                                                                                             |
| ----------------------- | ----------------------------------------------------------------------------------------------------- |
| Mục đích             | Món gọi thêm ngoài gói,**phát sinh phí vào folio**.                                     |
| Định danh nghiệp vụ | Liên kết trực tiếp với`room_booking`.                                                          |
| Vòng đời             | **Ordered → Preparing → Ready → Delivered** (kết thúc) / **Cancelled** (kết thúc). |

| Thuộc tính      | Khóa              | Kiểu gợi ý | Mô tả                                                             |
| ----------------- | ------------------ | ------------- | ------------------------------------------------------------------- |
| extra_fb_order_id | PK                 | BIGINT        | Mã đơn                                                           |
| room_booking_id   | FK → room_booking | BIGINT / UUID | Lượt lưu trú                                                    |
| order_date        |                    | DATE          | Ngày đặt                                                         |
| order_time        |                    | TIME          | Giờ đặt                                                          |
| total_amount      |                    | DECIMAL(12,2) | Tổng tiền (dẫn xuất từ các dòng item)                        |
| order_status      |                    | ENUM          | `ORDERED`, `PREPARING`, `READY`, `DELIVERED`, `CANCELLED` |

➕ Mô tả nghiệp vụ liệt kê `special_instructions` cho cả hai loại đơn nhưng `extra_fb_order` chưa có cột này; ngược lại `daily_meal_order` chưa có `total_amount` (hợp lý vì đã gồm trong gói) (G-11).

#### 4.5.5. `extra_fb_order_item` – Chi tiết đơn F&B phát sinh 🆕

| Thuộc tính        | Khóa                | Kiểu gợi ý | Mô tả                                 |
| ------------------- | -------------------- | ------------- | --------------------------------------- |
| extra_fb_item_id    | PK                   | BIGINT        | Mã dòng                               |
| extra_fb_order_id   | FK → extra_fb_order | BIGINT        | Đơn F&B                               |
| menu_item_id        | FK → menu_item      | INT           | Món                                    |
| quantity            |                      | INT           | Số lượng (CHECK > 0)                 |
| item_price_at_order |                      | DECIMAL(12,2) | Giá tại thời điểm đặt (snapshot) |

---

### 4.6. Module 5 – Quyết toán Folio, Thanh toán & Đánh giá (Checkout & Analytics)

#### 4.6.1. `folio` – Hóa đơn tổng hợp

| Mục                    | Nội dung                                                                                                           |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Hóa đơn hợp nhất toàn bộ kỳ lưu trú, tổng hợp mọi khoản phí.                                         |
| Định danh nghiệp vụ | **1–1 chặt** với `room_booking`.                                                                         |
| Vòng đời             | **Open** (đang cộng dồn phí) → **Finalized** (khóa để checkout) → **Paid** (kết thúc). |

| Thuộc tính       | Khóa                  | Kiểu gợi ý | Mô tả                                    |
| ------------------ | ---------------------- | ------------- | ------------------------------------------ |
| folio_id           | PK                     | BIGINT        | Mã folio                                  |
| room_booking_id    | FK → room_booking, UQ | BIGINT / UUID | Lượt lưu trú                           |
| total_package_cost |                        | DECIMAL(12,2) | Tổng tiền gói                           |
| total_extra_spa    |                        | DECIMAL(12,2) | Tổng spa phát sinh (`is_extra = TRUE`) |
| total_extra_fb     |                        | DECIMAL(12,2) | Tổng F&B phát sinh                       |
| total_minibar      |                        | DECIMAL(12,2) | Tổng minibar                              |
| total_laundry      |                        | DECIMAL(12,2) | Tổng giặt ủi                            |
| balance_due        |                        | DECIMAL(12,2) | Số còn phải thanh toán                 |
| folio_status       |                        | ENUM          | `OPEN`, `FINALIZED`, `PAID`          |
| generated_at       |                        | TIMESTAMP     | Thời điểm lập                          |

#### 4.6.2. `folio_line_item` – Dòng phí trong folio

Phát sinh tự động khi ghi nhận minibar/giặt ủi (BR-07); tương tự cho spa/F&B phát sinh (suy luận, xem G-19).

| Thuộc tính  | Khóa       | Kiểu gợi ý | Mô tả                                                              |
| ------------- | ----------- | ------------- | -------------------------------------------------------------------- |
| line_item_id  | PK          | BIGINT        | Mã dòng                                                            |
| folio_id      | FK → folio | BIGINT        | Folio                                                                |
| charge_type   |             | ENUM          | `PACKAGE`, `EXTRA_SPA`, `EXTRA_FB`, `MINIBAR`, `LAUNDRY`… |
| description   |             | VARCHAR       | Diễn giải                                                          |
| amount        |             | DECIMAL(12,2) | Số tiền                                                            |
| charge_date   |             | DATE          | Ngày phát sinh                                                     |
| source_module |             | VARCHAR       | Module nguồn                                                        |

⚠️ **BR-10** nói về "unpaid Folio_Line_Items" nhưng bảng này **không có** cột trạng thái thanh toán và `payment` chỉ nối với `folio`, không nối với dòng phí. Cần ➕ `is_paid` / `payment_status`, hoặc định nghĩa "unpaid" = `balance_due > 0` (G-03). ➕ Cũng nên có `source_id` (khóa của bản ghi nguồn) để truy vết dòng phí về `minibar_consumption` / `laundry_request` / `spa_session` / `extra_fb_order`.

#### 4.6.3. `payment` – Thanh toán

| Mục                    | Nội dung                                                                                                             |
| ----------------------- | --------------------------------------------------------------------------------------------------------------------- |
| Mục đích             | Giao dịch tài chính xử lý trên folio (đặt cọc, thanh toán cuối).                                           |
| Định danh nghiệp vụ | `gateway_ref` duy nhất **theo từng cổng thanh toán** (UQ tổ hợp `payment_gateway` + `gateway_ref`). |
| Vòng đời             | **Pending → Completed** / **Failed** / **Refunded**.                                               |

| Thuộc tính   | Khóa       | Kiểu gợi ý | Mô tả                                              |
| -------------- | ----------- | ------------- | ---------------------------------------------------- |
| payment_id     | PK          | BIGINT        | Mã giao dịch                                       |
| folio_id       | FK → folio | BIGINT        | Folio                                                |
| payment_type   |             | ENUM          | `BANKING`, `VISA`…                              |
| amount         |             | DECIMAL(12,2) | Số tiền                                            |
| payment_method |             | VARCHAR       | Phương thức (tiền mặt, thẻ, chuyển khoản…)  |
| gateway_ref    |             | VARCHAR       | Mã tham chiếu cổng thanh toán                    |
| payment_status |             | ENUM          | `PENDING`, `COMPLETED`, `FAILED`, `REFUNDED` |
| paid_at        |             | TIMESTAMP     | Thời điểm thanh toán thành công                |

⚠️ PUML thiếu cột cổng thanh toán nên không thể thể hiện "unique per gateway" (G-02). Ngoài ra tài liệu ghi "Completed (terminal)" nhưng `Refunded` logic xảy ra *sau* `Completed` → cần thống nhất đồ thị trạng thái (mục 7.7).

#### 4.6.4. `review` – Đánh giá 🆕

| Thuộc tính     | Khóa               | Kiểu gợi ý | Mô tả                         |
| ---------------- | ------------------- | ------------- | ------------------------------- |
| review_id        | PK                  | BIGINT        | Mã đánh giá                 |
| guest_profile_id | FK → guest_profile | BIGINT / UUID | Khách đánh giá              |
| booking_id       | FK → booking       | BIGINT / UUID | Đơn đặt được đánh giá |
| star_rating      |                     | TINYINT       | Số sao (CHECK 1–5)            |
| review_text      |                     | TEXT          | Nội dung                       |
| submitted_at     |                     | TIMESTAMP     | Thời điểm gửi               |

Tài liệu nghiệp vụ không có quy tắc cho thực thể này. Đề xuất: chỉ cho đánh giá khi `booking_status = CHECKED_OUT`, và `review.guest_profile_id` phải trùng `booking.guest_profile_id`; UQ (`booking_id`, `guest_profile_id`) nếu mỗi đơn chỉ đánh giá một lần.

---

### 4.7. Module 6 – Buồng phòng & Bảo trì (Housekeeping & Villa Operations)

#### 4.7.1. `cleaning_task` – Công việc dọn phòng

| Mục                    | Nội dung                                                                                                 |
| ----------------------- | --------------------------------------------------------------------------------------------------------- |
| Mục đích             | Lịch dọn dẹp cho 30 căn villa.                                    |
| Định danh nghiệp vụ | Gắn với villa cụ thể.                                                                                 |
| Vòng đời             | **Pending → In Progress → Completed**; khi Completed, `villa.housekeeping_status` → `CLEAN`. |

| Thuộc tính        | Khóa         | Kiểu gợi ý | Mô tả                                                              |
| ------------------- | ------------- | ------------- | -------------------------------------------------------------------- |
| task_id             | PK            | BIGINT        | Mã công việc                                                      |
| villa_id            | FK → villa   | INT           | Villa cần dọn                                                      |
| assigned_account_id | FK → account | BIGINT / UUID | Housekeeper được giao                                             |
| task_type           |               | ENUM          | Loại việc (dọn thường, dọn sâu, turn-down…)                  |
| priority            |               | ENUM          | Mức ưu tiên (tăng cho villa`EXPECTED_ARRIVAL` / `DEPARTURE`) |
| status              |               | ENUM          | `PENDING`, `IN_PROGRESS`, `COMPLETED`                          |
| assigned_at         |               | TIMESTAMP     | Thời điểm giao                                                    |
| completed_at        |               | TIMESTAMP     | Thời điểm hoàn thành                                            |
| notes               |               | TEXT          | Ghi chú                                                             |

#### 4.7.2. `maintenance_report` – Báo cáo bảo trì

| Mục                    | Nội dung                                                                                         |
| ----------------------- | ------------------------------------------------------------------------------------------------- |
| Mục đích             | Theo dõi sự cố, sửa chữa cơ sở vật chất của 30 căn villa.                       |
| Định danh nghiệp vụ | Gắn với villa cụ thể.                               |
| Vòng đời             | **Reported** (kích hoạt villa → OOO/OOS) → **In Progress** → **Resolved**. |

| Thuộc tính           | Khóa         | Kiểu gợi ý | Mô tả                                                                                                        |
| ---------------------- | ------------- | ------------- | -------------------------------------------------------------------------------------------------------------- |
| report_id              | PK            | BIGINT        | Mã báo cáo                                                                                                  |
| villa_id               | FK → villa   | INT           | Villa gặp sự cố                                                                                             |
| reported_by_account_id | FK → account | BIGINT / UUID | Người báo cáo                                                                                              |
| issue_description      |               | TEXT          | Mô tả sự cố                                                                                                |
| severity               |               | ENUM          | Mức độ nghiêm trọng                                                                                       |
| impact_level           |               | ENUM          | `OOO` (lỗi lớn, rút khỏi kho bán) / `OOS` (lỗi nhỏ, vẫn bán nhưng không gán hôm nay) – BR-14 |
| reported_at            |               | TIMESTAMP     | Thời điểm báo cáo                                                                                         |
| resolved_at            |               | TIMESTAMP     | Thời điểm xử lý xong                                                                                      |
| status                 |               | ENUM          | `REPORTED`, `IN_PROGRESS`, `RESOLVED`                                                                    |

✅ **Chuẩn hóa nghiệp vụ (G-01 Resolved):** Nghiệp vụ dọn phòng spa đã được loại bỏ hoàn toàn khỏi hệ thống (cả nhân viên buồng phòng lẫn kỹ thuật viên spa đều không thực hiện quy trình dọn spa). Toàn bộ `cleaning_task` và `maintenance_report` chỉ tập trung quản lý 30 căn Villa (`villa_id` NOT NULL), khớp 100% với schema `resort.sql`.

#### 4.7.3. `minibar_consumption` – Tiêu thụ minibar 🆕

| Thuộc tính    | Khóa              | Kiểu gợi ý | Mô tả                |
| --------------- | ------------------ | ------------- | ---------------------- |
| consumption_id  | PK                 | BIGINT        | Mã bản ghi           |
| room_booking_id | FK → room_booking | BIGINT / UUID | Lượt lưu trú       |
| item_name       |                    | VARCHAR       | Tên mặt hàng        |
| quantity        |                    | INT           | Số lượng            |
| unit_price      |                    | DECIMAL(12,2) | Đơn giá             |
| recorded_at     |                    | TIMESTAMP     | Thời điểm ghi nhận |

Mỗi bản ghi mới **tự động** sinh một `folio_line_item` ngay lập tức (BR-07).

#### 4.7.4. `laundry_request` – Yêu cầu giặt ủi 🆕

| Thuộc tính    | Khóa              | Kiểu gợi ý | Mô tả                |
| --------------- | ------------------ | ------------- | ---------------------- |
| laundry_id      | PK                 | BIGINT        | Mã yêu cầu          |
| room_booking_id | FK → room_booking | BIGINT / UUID | Lượt lưu trú       |
| item_count      |                    | INT           | Số món               |
| total_charge    |                    | DECIMAL(12,2) | Tổng phí             |
| requested_at    |                    | TIMESTAMP     | Thời điểm yêu cầu |
| status          |                    | ENUM          | Trạng thái xử lý   |

Mỗi yêu cầu mới **tự động** sinh một `folio_line_item` ngay lập tức (BR-07).

---

## 5. Đặc tả quan hệ

| #  | Thực thể cha (1)    | Thực thể con        | Cardinality        | FK                     | Ý nghĩa                                         | Ghi chú                                        |
| -- | --------------------- | --------------------- | ------------------ | ---------------------- | ------------------------------------------------- | ----------------------------------------------- |
| 1  | account               | account_role          | 1 – 0..N          | account_id             | Tài khoản có nhiều vai trò                   | ✅                                              |
| 2  | role                  | account_role          | 1 – 0..N          | role_id                | Vai trò gán cho nhiều tài khoản              | ✅                                              |
| 3  | account               | guest_profile         | 1 – 0..1          | account_id (UQ)        | Tài khoản khách có đúng một hồ sơ khách | ✅ Tài khoản nhân viên không có hồ sơ   |
| 4  | guest_profile         | health_profile        | 1 – 0..N          | guest_profile_id       | Khách có nhiều mục sức khỏe                 | ✅                                              |
| 5  | guest_profile         | consent_record        | 1 – 0..N          | guest_profile_id       | Khách có nhiều bản ghi đồng ý              | ⚠️ UQ (guest, type)                           |
| 6  | account               | audit_log             | 1 – 0..N          | account_id             | Tài khoản sinh nhiều log                       | ⚠️ Cho phép SYSTEM/NULL                      |
| 7  | villa_category        | villa                 | 1 – 0..N          | villa_category_id      | Hạng gồm nhiều villa                           | ✅                                              |
| 8  | retreat_package       | package_spa_inclusion | 1 – 0..N          | package_id             | Gói gồm nhiều dịch vụ spa                    | ✅                                              |
| 9  | spa_service           | package_spa_inclusion | 1 – 0..N          | spa_service_id         | Dịch vụ nằm trong nhiều gói                  | ✅                                              |
| 10 | guest_profile         | booking               | 1 – 0..N          | guest_profile_id       | Khách có nhiều đơn đặt                     | ✅                                              |
| 11 | retreat_package       | booking               | 1 – 0..N          | package_id             | Gói được đặt nhiều lần                    | ⚠️ Gói phải Active (BR-08)                  |
| 12 | booking               | room_booking          | 1 –**1..N** | booking_id             | Đơn đặt gồm ≥ 1 villa                       | ❌ PUML đang vẽ 0..N (G-04)                   |
| 13 | villa                 | room_booking          | 1 – 0..N          | villa_id               | Villa được đặt nhiều lần theo thời gian   | ⚠️ Chưa có rule chống trùng ngày         |
| 14 | room_booking          | residence_declaration | 1 – 0..1          | room_booking_id (UQ)   | Mỗi lượt lưu trú có khai báo lưu trú     | ⚠️ Nghiệp vụ nói 1–1 (G-12)               |
| 15 | room_booking          | spa_session           | 1 – 0..N          | room_booking_id        | Nhiều buổi spa                                  | ✅                                              |
| 16 | spa_service           | spa_session           | 1 – 0..N          | spa_service_id         | Dịch vụ được thực hiện nhiều lần         | ✅                                              |
| 17 | account (therapist)   | spa_session           | 1 – 0..N          | therapist_account_id   | Therapist phụ trách nhiều buổi                | ⚠️ Cần kiểm tra vai trò + trùng lịch     |
| 18 | treatment_room        | spa_session           | 1 – 0..N          | treatment_room_id      | Phòng dùng cho nhiều buổi                     | ⚠️ Cần kiểm tra trùng lịch                |
| 19 | account (therapist)   | therapist_schedule    | 1 – 0..N          | therapist_account_id   | Therapist có nhiều ca làm                      | ✅                                              |
| 20 | room_booking          | daily_meal_order      | 1 – 0..N          | room_booking_id        | Nhiều đơn ăn theo ngày                       | ✅                                              |
| 21 | daily_meal_order      | meal_order_item       | 1 – 1..N          | meal_order_id          | Đơn ăn gồm ≥ 1 món                          | ✅ (PUML vẽ 0..N)                              |
| 22 | menu_item             | meal_order_item       | 1 – 0..N          | menu_item_id           | Món xuất hiện trong nhiều đơn               | ✅                                              |
| 23 | room_booking          | extra_fb_order        | 1 – 0..N          | room_booking_id        | Nhiều đơn F&B phát sinh                       | ✅                                              |
| 24 | extra_fb_order        | extra_fb_order_item   | 1 – 1..N          | extra_fb_order_id      | Đơn F&B gồm ≥ 1 món                          | ✅ (PUML vẽ 0..N)                              |
| 25 | menu_item             | extra_fb_order_item   | 1 – 0..N          | menu_item_id           | Món xuất hiện trong nhiều đơn F&B           | ✅                                              |
| 26 | room_booking          | folio                 | 1 – 1             | room_booking_id (UQ)   | Mỗi lượt lưu trú đúng một folio           | ✅                                              |
| 27 | folio                 | folio_line_item       | 1 – 0..N          | folio_id               | Folio gồm nhiều dòng phí                      | ⚠️ Thiếu trạng thái thanh toán dòng phí |
| 28 | folio                 | payment               | 1 – 0..N          | folio_id               | Folio nhiều giao dịch                           | ⚠️ Thiếu cổng thanh toán                   |
| 29 | guest_profile         | review                | 1 – 0..N          | guest_profile_id       | Khách viết nhiều đánh giá                   | ✅                                              |
| 30 | booking               | review                | 1 – 0..N          | booking_id             | Đơn đặt được đánh giá                   | ✅                                              |
| 31 | villa                 | cleaning_task         | 1 – 0..N          | villa_id               | Villa nhiều công việc dọn                     | ✅ Chuẩn hóa chỉ quản lý 30 Villa            |
| 32 | account (housekeeper) | cleaning_task         | 1 – 0..N          | assigned_account_id    | Nhân viên nhiều công việc                    | ⚠️ Kiểm tra vai trò                         |
| 33 | room_booking          | minibar_consumption   | 1 – 0..N          | room_booking_id        | Nhiều bản ghi minibar                           | ✅                                              |
| 34 | villa                 | maintenance_report    | 1 – 0..N          | villa_id               | Villa nhiều báo cáo bảo trì                  | ✅ Chuẩn hóa chỉ quản lý 30 Villa            |
| 35 | account               | maintenance_report    | 1 – 0..N          | reported_by_account_id | Tài khoản báo cáo nhiều sự cố              | ✅                                              |
| 36 | room_booking          | laundry_request       | 1 – 0..N          | room_booking_id        | Nhiều yêu cầu giặt ủi                        | ✅                                              |

> Mục 21 và 24 là khuyến nghị làm chặt cardinality (đơn không có món là vô nghĩa); không ảnh hưởng số lượng quan hệ (vẫn 36).

---

## 6. Ràng buộc toàn vẹn

### 6.1. Ràng buộc duy nhất (Unique)

| Bảng                 | Cột                             | Nguồn                           |
| --------------------- | -------------------------------- | -------------------------------- |
| account               | email                            | PUML ✅                          |
| account               | username (nếu giữ)             | Nghiệp vụ ➕                   |
| role                  | role_name                        | PUML ✅                          |
| guest_profile         | account_id                       | PUML ✅                          |
| villa_category        | category_name                    | PUML ✅                          |
| villa                 | villa_number                     | PUML ✅                          |
| residence_declaration | room_booking_id                  | PUML ✅                          |
| folio                 | room_booking_id                  | PUML ✅                          |
| retreat_package       | package_name                     | Nghiệp vụ ➕                   |
| spa_service           | service_name                     | Nghiệp vụ ➕                   |
| treatment_room        | room_name                        | Nghiệp vụ ➕                   |
| consent_record        | (guest_profile_id, consent_type) | Nghiệp vụ ➕ (xem G-07)        |
| payment               | (payment_gateway, gateway_ref)   | Nghiệp vụ ➕ (cần cột cổng) |
| package_spa_inclusion | (package_id, spa_service_id)     | Đề xuất ➕                    |

### 6.2. Khóa chính tổng hợp

| Bảng        | Khóa                 |
| ------------ | --------------------- |
| account_role | (account_id, role_id) |

### 6.3. Ràng buộc CHECK đề xuất

| Bảng                                 | Điều kiện                                                                                   |
| ------------------------------------- | ---------------------------------------------------------------------------------------------- |
| booking                               | `check_out_date > check_in_date`; `paid`                                                   |
| retreat_package                       | `paid`; `duration_days > 0`                                                                |
| spa_session                           | `end_time > start_time`; `session_status = 'COMPLETED'` ⇒ `completed_at IS NOT NULL`    |
| meal_order_item / extra_fb_order_item | `quantity > 0`                                                                               |
| review                                | `star_rating BETWEEN 1 AND 5`                                                                |
| health_profile                        | `consent_given = TRUE` khi tạo (BR-02); `is_deleted = TRUE` ⇒ `deleted_at IS NOT NULL` |
| maintenance_report                    | `impact_level IN ('OOO','OOS')`                                                              |

### 6.4. Danh sách khóa ngoại

| Bảng con             | Cột FK                                                                  | Bảng tham chiếu                                  |
| --------------------- | ------------------------------------------------------------------------ | -------------------------------------------------- |
| account_role          | account_id, role_id                                                      | account, role                                      |
| guest_profile         | account_id                                                               | account                                            |
| health_profile        | guest_profile_id                                                         | guest_profile                                      |
| consent_record        | guest_profile_id                                                         | guest_profile                                      |
| audit_log             | account_id                                                               | account                                            |
| villa                 | villa_category_id                                                        | villa_category                                     |
| package_spa_inclusion | package_id, spa_service_id                                               | retreat_package, spa_service                       |
| booking               | guest_profile_id, package_id                                             | guest_profile, retreat_package                     |
| room_booking          | booking_id, villa_id                                                     | booking, villa                                     |
| residence_declaration | room_booking_id                                                          | room_booking                                       |
| spa_session           | room_booking_id, spa_service_id, therapist_account_id, treatment_room_id | room_booking, spa_service, account, treatment_room |
| therapist_schedule    | therapist_account_id                                                     | account                                            |
| daily_meal_order      | room_booking_id                                                          | room_booking                                       |
| meal_order_item       | meal_order_id, menu_item_id                                              | daily_meal_order, menu_item                        |
| extra_fb_order        | room_booking_id                                                          | room_booking                                       |
| extra_fb_order_item   | extra_fb_order_id, menu_item_id                                          | extra_fb_order, menu_item                          |
| folio                 | room_booking_id                                                          | room_booking                                       |
| folio_line_item       | folio_id                                                                 | folio                                              |
| payment               | folio_id                                                                 | folio                                              |
| review                | guest_profile_id, booking_id                                             | guest_profile, booking                             |
| cleaning_task         | villa_id, assigned_account_id                                            | villa, account                                     |
| minibar_consumption   | room_booking_id                                                          | room_booking                                       |
| maintenance_report    | villa_id, reported_by_account_id                                         | villa, account                                     |
| laundry_request       | room_booking_id                                                          | room_booking                                       |

---

## 7. Vòng đời trạng thái

### 7.1. Villa – ma trận 2 chiều

**Front Desk status**

| Từ                       | Đến            | Điều kiện / tác nhân                                                                                         | Quy tắc     |
| ------------------------- | ---------------- | ----------------------------------------------------------------------------------------------------------------- | ------------ |
| Vacant                    | Expected Arrival | `system date = booking.check_in_date`; job khởi tạo buổi sáng                                               | BR-15        |
| Vacant / Expected Arrival | Occupied         | Lễ tân check-in;**bắt buộc** `housekeeping_status = Clean`                                            | BR-11        |
| Occupied                  | Departure        | `system date = check_out_date` của `room_booking` đang hoạt động; job buổi sáng                        | BR-16        |
| Departure                 | Vacant           | `room_booking` Checked-Out thành công (folio `Paid`); đồng thời housekeeping → Dirty                    | BR-13, BR-10 |
| Bất kỳ                  | OOO              | `maintenance_report.impact_level = 'OOO'` được tạo – rút khỏi kho bán                                   | BR-14        |
| Bất kỳ                  | OOS              | `maintenance_report.impact_level = 'OOS'` được tạo – vẫn trong kho bán, không gán được hôm nay     | BR-14        |
| OOO / OOS                 | ?                | **Chưa được đặc tả** – xem G-13 (đề xuất: về `Vacant` + `Dirty` khi báo cáo `Resolved`) | –           |

**Housekeeping status**

| Từ   | Đến | Tác nhân                          | Quy tắc |
| ----- | ----- | ----------------------------------- | -------- |
| Clean | Dirty | Night Audit: mọi villa`Occupied` | BR-12    |
| Clean | Dirty | Checkout thành công               | BR-13    |
| Dirty | Clean | `cleaning_task` → Completed      | –       |

**Ma trận cho phép check-in**

| Front Desk \ Housekeeping        | Clean        | Dirty    |
| -------------------------------- | ------------ | -------- |
| Vacant                           | ✅ Cho phép | ❌ Chặn |
| Expected Arrival                 | ✅ Cho phép | ❌ Chặn |
| Occupied / Departure / OOO / OOS | ❌ Chặn     | ❌ Chặn |

### 7.2. Booking

`Pending Payment → Confirmed → Checked-In → Checked-Out` (kết thúc); `Cancelled` (kết thúc). Đề xuất: `Cancelled` chỉ từ `Pending Payment` hoặc `Confirmed`; `Pending → Confirmed` khi có `payment` ở trạng thái `COMFIRMED`.

### 7.3. Room_Booking

`Reserved → Checked-In → Checked-Out`. Đồng bộ với `booking_status` và trạng thái `villa`.

### 7.4. Spa_Session

`Scheduled → Completed` | `No-Show` | `Cancelled` (cả ba là trạng thái cuối).

### 7.5. Daily_Meal_Order / Extra_FB_Order

`Ordered → Preparing → Ready → Delivered` (cuối); `Cancelled` (cuối, từ bất kỳ trạng thái trước `Delivered`).

### 7.6. Folio

`Open → Finalized → Paid` (cuối). Không thể chuyển `Paid` khi còn khoản chưa thanh toán (BR-10).

### 7.7. Payment

`Pending → Completed` hoặc `Pending → Failed`; `Completed → Refunded` (đề xuất – tài liệu ghi `Completed` là trạng thái cuối nhưng hoàn tiền chỉ có nghĩa sau khi hoàn tất).

### 7.8. Cleaning_Task / Maintenance_Report

- Cleaning: `Pending → In Progress → Completed` (kích hoạt villa → Clean).
- Maintenance: `Reported` (kích hoạt villa → OOO/OOS) `→ In Progress → Resolved`.

### 7.9. Các thực thể kiểu Active / Inactive

`villa_category`, `spa_service`, `retreat_package` (cột `is_active`); `treatment_room` dùng `status` (Available/In Use/Maintenance); `account` dùng cặp (`is_verified`, `is_active`).

---

## 8. Quy tắc nghiệp vụ dữ liệu (Data Business Rules)

Cột **ERD** cho biết mô hình hiện tại đã hỗ trợ dữ liệu cho quy tắc đó hay chưa.

| ID    | Quy tắc                                 | Mô tả                                                                                                                                       | Áp dụng trên                                                       | Cách enforce đề xuất                                                                                                                                                               | ERD                                     |
| ----- | ---------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| BR-01 | Unique email                             | Không hai người dùng nào trùng email.                                                                                                   | `account`                                                           | UNIQUE index (so sánh không phân biệt hoa thường); validate khi tạo/đổi email                                                                                                 | ✅                                      |
| BR-02 | Explicit Consent (Nghị định 356/2025) | Không lưu dữ liệu nhạy cảm trừ khi`is_consented = TRUE`; UI không được tick sẵn.                                                | `consent_record`, `health_profile`                                | Service kiểm tra tồn tại`consent_record` hợp lệ trước khi INSERT `health_profile`; CHECK `consent_given = TRUE`; checkbox mặc định bỏ chọn                           | ⚠️                                    |
| BR-03 | Data Minimization / RBAC                 | Thể chất: chỉ Therapist xem. Dị ứng ăn uống: chỉ Chef xem. Lễ tân không xem cả hai.                                               | `health_profile`                                                    | Revoke truy cập trực tiếp bảng; cấp 2 view:`v_physical_conditions` (data_category = PHYSICAL) cho Therapist, `v_dietary_allergies` (FOOD) cho Chef; API kiểm role            | ✅ (nhờ`data_category`)              |
| BR-04 | Right to Deletion                        | Xóa mềm (`is_deleted = TRUE`) khi khách yêu cầu; để lại bản ghi bất biến trong `audit_log`.                                    | `health_profile`                                                    | Transaction: UPDATE`is_deleted`, `deleted_at` + INSERT `audit_log`; mọi view lọc `is_deleted = FALSE`; khuyến nghị xóa trắng `notes_encrypted` (G-16)                  | ✅                                      |
| BR-05 | Encrypted Identity & Health Data         | ID number, hộ chiếu, ghi chú y tế mã hóa at-rest.                                                                                       | `guest_profile`, `health_profile` (và `residence_declaration`) | Mã hóa tầng ứng dụng (AES-256-GCM) hoặc TDE/column encryption; khóa lưu ngoài DB                                                                                              | ⚠️ (`id_number` chưa rõ mã hóa) |
| BR-06 | 2D Double-Booking Prevention             | Không tạo`spa_session` nếu therapist **hoặc** phòng trị liệu đã có buổi khác chồng khoảng `start_time`–`end_time`. | `spa_session`                                                       | Transaction + khóa hàng; điều kiện chồng:`new.start < old.end AND new.end > old.start` cùng `session_date`, bỏ qua buổi `Cancelled`; (PostgreSQL: exclusion constraint) | ✅                                      |
| BR-07 | Housekeeping & Folio Integration         | Ghi`minibar_consumption` hoặc `laundry_request` ⇒ tự sinh `folio_line_item` ngay.                                                    | `minibar_consumption`, `laundry_request`                          | Transaction chung (hoặc trigger) tạo dòng phí + cập nhật`folio.total_minibar/total_laundry` và `balance_due`                                                                | ✅                                      |
| BR-08 | Booking requires Active Package          | Chỉ được đặt gói có trạng thái Active.                                                                                              | `booking`                                                           | Validate`retreat_package.is_active = TRUE` khi tạo booking                                                                                                                          | ✅                                      |
| BR-09 | Audit Logs are Permanent                 | Ghi xong không sửa/xóa, kể cả System Admin.                                                                                              | `audit_log`                                                         | Chỉ cấp quyền INSERT/SELECT; trigger chặn UPDATE/DELETE/TRUNCATE; cân nhắc chuỗi băm hoặc WORM storage                                                                        | ⚠️                                    |
| BR-10 | Consolidated Billing Lock                | Folio không được chuyển`Paid` (và villa không được rời `Occupied`) nếu còn khoản chưa thanh toán.                         | `folio`, `payment`                                                | Kiểm tra trong transaction checkout; cần xác định "chưa thanh toán" (G-03); xem mâu thuẫn với BR-16 (G-10)                                                                   | ❌/⚠️                                 |
| BR-11 | Strict Check-In Prerequisites            | Chỉ check-in khi`front_desk_status ∈ {Vacant, Expected Arrival}` **và** `housekeeping_status = Clean`.                           | `room_booking` (check-in)                                           | Controller kiểm tra +`SELECT … FOR UPDATE` trên villa                                                                                                                             | ✅                                      |
| BR-12 | Overnight Dirty Guarantee                | Mỗi đêm (vd 00:00/Night Audit), job đặt`housekeeping_status = Dirty` cho mọi villa `Occupied`.                                      | `villa`                                                             | Job định kỳ (CRON); idempotent; ghi log chạy                                                                                                                                       | ✅                                      |
| BR-13 | Checkout Status Transition               | Checkout thành công:`front_desk_status` Departure → Vacant, `housekeeping_status` → Dirty.                                            | `villa`, `room_booking`                                           | Một transaction với cập nhật`room_booking` → Checked-Out                                                                                                                        | ✅                                      |
| BR-14 | OOO vs OOS                               | `OOO`: rút hẳn khỏi kho bán. `OOS`: vẫn trong kho bán nhưng không gán được cho khách hôm nay.                               | `maintenance_report`                                                | Khi tạo báo cáo cập nhật`villa.front_desk_status`; truy vấn tồn kho loại OOO, truy vấn gán phòng hôm nay loại cả OOS                                                   | ⚠️ (xem G-13)                         |
| BR-15 | Expected Arrival Lifecycle               | Ngày hệ thống =`check_in_date` ⇒ villa Vacant → Expected Arrival.                                                                      | `villa` / `booking`                                               | Job khởi tạo buổi sáng                                                                                                                                                             | ✅                                      |
| BR-16 | Departure Lifecycle                      | Ngày hệ thống =`check_out_date` của `room_booking` đang hoạt động ⇒ Occupied → Departure.                                       | `villa` / `room_booking`                                          | Job khởi tạo buổi sáng                                                                                                                                                             | ✅                                      |

---

## 9. Công việc định kỳ (Scheduled Jobs)

| Job                    | Thời điểm           | Hành động                                                                                                                              | Rule         |
| ---------------------- | ---------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- | ------------ |
| Morning Initialization | Đầu ngày (vd 05:00) | (1) Villa`Vacant` có booking check-in hôm nay → `Expected Arrival`; (2) Villa `Occupied` có check-out hôm nay → `Departure` | BR-15, BR-16 |
| Night Audit            | Hằng đêm (vd 00:00) | Mọi villa`Occupied` → `housekeeping_status = Dirty` → tạo `cleaning_task` cho lịch sáng                                       | BR-12        |

> Thứ tự nên chạy: Night Audit (đêm) → Morning Initialization (sáng). Cả hai cần **idempotent** và ghi `audit_log` với tài khoản SYSTEM. Villa vừa `Departure` hôm nay và có khách nhận phòng cùng ngày cần xử lý đặc biệt (G-14b).

---

## 10. Ma trận phân quyền dữ liệu nhạy cảm (RBAC)

| Dữ liệu                             | Guest (chủ sở hữu)   | Receptionist                            | Spa Therapist | Chef   | Admin                                  |
| ------------------------------------- | ----------------------- | --------------------------------------- | ------------- | ------ | -------------------------------------- |
| `health_profile` – PHYSICAL        | Xem/Sửa/Yêu cầu xóa | ❌                                      | ✅ Xem        | ❌     | ❓ Chưa đặc tả                     |
| `health_profile` – FOOD (dị ứng) | Xem/Sửa/Yêu cầu xóa | ❌                                      | ❌            | ✅ Xem | ❓ Chưa đặc tả                     |
| `guest_profile` (ID đã mã hóa)  | Xem/Sửa                | Chỉ cần thiết cho check-in/khai báo | ❌            | ❌     | ❓                                     |
| `consent_record`                    | Xem, tạo               | ❌                                      | ❌            | ❌     | ❓ (chỉ đọc kiểm toán)            |
| `audit_log`                         | ❌                      | ❌                                      | ❌            | ❌     | Chỉ đọc – không sửa/xóa (BR-09) |

Mọi truy cập vào `health_profile` đều phải ghi `audit_log` (xem BR-04, mục đích của `audit_log`). Vai trò Admin trong BR-03 chưa được nêu: cần quyết định có xem được dữ liệu sức khỏe hay không (nguyên tắc tối thiểu hóa dữ liệu: mặc định **không**).

---

## 11. Đối chiếu ERD ↔ Nghiệp vụ: lỗ hổng, mâu thuẫn và đề xuất

### 11.1. Độ phủ mô tả

Thực thể có trong PUML nhưng **không** được mô tả ở mục 3.2: `account_role`, `package_spa_inclusion`, `therapist_schedule`, `menu_item`, `meal_order_item`, `extra_fb_order_item`, `folio_line_item` (chỉ xuất hiện trong BR-07), `review`, `minibar_consumption`, `laundry_request` (chỉ xuất hiện trong BR-07). Đây phần lớn là bảng chi tiết/trung gian nên hợp lý, riêng `review` không có bất kỳ quy tắc nào.

### 11.2. Cần sửa PUML (ưu tiên cao)

| ID   | Vấn đề                                                                                                                               | Đề xuất                                                                                                                                                    |
| ---- | --------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| G-01 | Nghiệp vụ ban đầu ghi "Villas and Spa rooms", nhưng phạm vi chốt lại bỏ dọn spa. | Đã chuẩn hóa: Bỏ hoàn toàn nghiệp vụ dọn spa. Hệ thống chỉ quản lý 30 Villa (`villa_id`), giữ nguyên schema `resort.sql`. |
| G-02 | "Gateway reference unique**per gateway**" – `payment` không có cột cổng.                                                   | Thêm`payment_gateway`; UQ (`payment_gateway`, `gateway_ref`).                                                                                          |
| G-03 | BR-10 dựa vào "unpaid Folio_Line_Items" nhưng`folio_line_item` không có trạng thái thanh toán.                                | Thêm`is_paid` / `payment_status` (hoặc bảng phân bổ payment ↔ line item); hoặc định nghĩa lại điều kiện thành `balance_due = 0`.         |
| G-04 | "Booking phải có ≥ 1 Room_Booking" nhưng PUML là `                                                                                 |                                                                                                                                                               |
| G-05 | Nghiệp vụ yêu cầu Username duy nhất,`account` không có username.                                                               | Thêm`username` UQ, hoặc loại yêu cầu username khỏi tài liệu.                                                                                        |
| G-06 | Nghiệp vụ nêu unique cho`package_name`, `service_name`, `room_name` nhưng PUML chưa đánh `<<unique>>`.                   | Thêm`<<unique>>` cho 3 cột.                                                                                                                               |
| G-07 | `consent_record`: UQ (guest, type) + bất biến ⇒ không thể rút đồng ý.                                                        | Chọn: (a) nhiều dòng theo thời gian, dòng mới nhất có hiệu lực; hoặc (b) giữ UQ, rút đồng ý ⇒ soft-delete`health_profile` + `audit_log`. |
| G-08 | `guest_profile.id_number` không rõ mã hóa, trong khi BR-05 yêu cầu mã hóa.                                                    | Đổi tên`id_number_encrypted` (hoặc bỏ cột, chỉ giữ `id_data_encrypted`); nếu cần tìm kiếm, thêm cột băm (blind index).                     |
| G-09 | `audit_log.entity_affected` là chuỗi tự do; `account_id` bắt buộc nhưng có job hệ thống.                                   | Tách`entity_type` + `entity_id`; cho phép tài khoản SYSTEM hoặc `account_id` NULL; cân nhắc thêm `ip_address`.                                |

### 11.3. Mâu thuẫn trong chính tài liệu nghiệp vụ (cần xác nhận)

| ID    | Mâu thuẫn                                                                                                                                                                            | Cách hiểu đề xuất                                                                                                                                                                |
| ----- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| G-10  | BR-10: villa không được rời`Occupied` nếu còn khoản chưa trả; nhưng BR-16 tự động chuyển `Occupied → Departure` vào ngày check-out.                              | Hiểu BR-10 áp dụng cho bước**check-out cuối cùng** (`Departure → Vacant`); `Departure` chỉ là trạng thái cảnh báo cho Housekeeping, không phải "đã rời". |
| G-13  | BR-14 nêu OOO/OOS khi tạo báo cáo nhưng không nói villa trở về trạng thái nào khi`Resolved`; cũng chưa nêu villa đang `Occupied` bị báo OOO thì xử lý ra sao. | Khi`Resolved`: villa → `Vacant` + `Dirty` (cần dọn trước khi bán). Villa đang có khách: cần quy trình chuyển phòng riêng, nằm ngoài ERD.                        |
| G-14a | Chưa có quy tắc chống đặt trùng villa theo khoảng ngày (chỉ có chống trùng cho spa).                                                                                      | Bổ sung rule: một villa không thể có hai`room_booking` chồng ngày (không tính `Cancelled`).                                                                              |
| G-14b | Villa`Departure` hôm nay và `Expected Arrival` hôm nay xung đột (BR-15 yêu cầu trạng thái trước là `Vacant`).                                                        | Job BR-15 chạy lại sau khi villa về`Vacant`, hoặc cho phép cờ phụ "có khách đến trong ngày".                                                                            |
| G-12  | `residence_declaration` "1–1 chặt" với `room_booking` nhưng quy định khai báo lưu trú thường tính theo từng người ở.                                               | Xác nhận với nghiệp vụ; nếu cần cho nhiều khách mỗi villa, tách thực thể "khách lưu trú" (stay_guest) và cho khai báo tham chiếu tới nó.                         |
| G-18  | `payment`: ghi `Completed (terminal)` nhưng có `Refunded`.                                                                                                                     | Thống nhất:`Completed → Refunded` là chuyển hợp lệ; `Failed` là trạng thái cuối riêng.                                                                                |

### 11.4. Cải tiến & dữ liệu dư thừa (ưu tiên thấp/trung bình)

| ID   | Quan sát                                                                                                                                                                                                                                                                                                                 | Gợi ý                                                                                                                                                             |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| G-11 | `special_instructions` chỉ có ở `daily_meal_order`; mô tả nghiệp vụ liệt kê cho cả hai loại đơn.                                                                                                                                                                                                         | Thêm cột cho`extra_fb_order` nếu cần.                                                                                                                         |
| G-15 | `therapist_schedule` không được nhắc trong BR-06.                                                                                                                                                                                                                                                                  | Bổ sung kiểm tra buổi spa nằm trong ca khả dụng của therapist.                                                                                               |
| G-16 | Xóa mềm`health_profile` giữ nguyên `notes_encrypted`.                                                                                                                                                                                                                                                             | Xóa trắng`notes_encrypted` và `condition_name` khi soft-delete để thực sự đáp ứng Right to Deletion; `audit_log` chỉ ghi ID, không ghi nội dung. |
| G-17 | `health_profile.consent_given` trùng lặp `consent_record`.                                                                                                                                                                                                                                                          | Thay bằng FK`consent_id`, hoặc coi là bản sao đã đối soát.                                                                                               |
| G-19 | BR-07 chỉ nêu tự sinh dòng phí cho minibar/giặt ủi; spa`is_extra` và `extra_fb_order` cũng có cột tổng trong folio.                                                                                                                                                                                       | Áp dụng cùng cơ chế tự sinh`folio_line_item` cho `spa_session` (is_extra) và `extra_fb_order` khi giao/hoàn thành.                                   |
| G-20 | Dữ liệu dẫn xuất/dư:`booking.deposit_paid` ↔ `folio.deposit_paid` ↔ `payment`; `retreat_package.included_spa_sessions` ↔ tổng `package_spa_inclusion.quantity`; `folio.total_*`, `balance_due`, `extra_fb_order.total_amount`; `room_booking.assigned_villa_number` ↔ `villa.villa_number`. | Chọn một nguồn sự thật (khuyến nghị: tính từ`payment` / `folio_line_item`); dùng view/trigger hoặc ghi rõ thời điểm chốt số.                   |
| G-21 | Vai trò mẫu thiếu Housekeeper/Maintenance;`therapist_account_id`, `assigned_account_id` không ràng buộc vai trò.                                                                                                                                                                                               | Seed thêm vai trò; kiểm tra role ở tầng ứng dụng hoặc trigger.                                                                                              |
| G-22 | `review` không có quy tắc nghiệp vụ.                                                                                                                                                                                                                                                                               | Chỉ cho đánh giá khi`Checked-Out`; một đánh giá cho mỗi (booking, guest).                                                                                |
| G-23 | Hầu hết bảng nghiệp vụ không có`created_at`/`updated_at`.                                                                                                                                                                                                                                                      | Bổ sung nếu cần theo dõi thay đổi (không áp dụng cho`consent_record` và `audit_log` vì bất biến).                                                  |

### 11.5. Tóm tắt thay đổi so với phiên bản trước

- Bổ sung **Mục đích / Định danh nghiệp vụ / Vòng đời** cho từng thực thể theo mục 3.2.
- Hợp nhất 16 **quy tắc nghiệp vụ** (BR-01 → BR-16) kèm cách enforce và mức độ ERD hỗ trợ (thay cho mục "quy tắc suy ra" cũ).
- Chuẩn hóa **giá trị enum** cho trạng thái theo vòng đời nghiệp vụ; thêm **ma trận trạng thái villa 2 chiều** và ma trận check-in.
- Thêm mục **Scheduled Jobs**, **RBAC**, **ràng buộc unique/CHECK bổ sung**.
- Thay phần "Nhận xét" cũ bằng **bảng đối chiếu có mã G-xx** phân loại: cần sửa PUML / mâu thuẫn nghiệp vụ / cải tiến.
- Sửa cardinality `booking → room_booking` thành 1..N; ghi nhận các UQ nghiệp vụ còn thiếu trong PUML.
