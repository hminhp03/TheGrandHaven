# Module 2 — Tài liệu học code, database và kịch bản thuyết trình

> **Phạm vi:** Module 2 — trang công khai, danh mục villa, gói nghỉ dưỡng, khách tạo booking và lễ tân check-in. Không trình bày tích hợp VNPay, VietQR hay cổng thanh toán bên ngoài.
>
> **Lưu ý về code hiện tại:** bước tạo booking có thể mở trang thanh toán và tạo `booking_payment` ở trạng thái `Pending`. Vì vậy, demo phần khách sẽ dừng sau khi hệ thống tạo booking; không thực hiện hoặc khẳng định giao dịch thanh toán đã tích hợp thành công. Luồng check-in cần một booking đã `Confirmed` và số dư bằng 0; phần chuẩn bị dữ liệu được ghi riêng ở kịch bản.

## 1. Mục tiêu học

Sau khi đọc và thực hành, có thể giải thích:

1. Người dùng đi từ trang giới thiệu đến chọn villa/gói và gửi yêu cầu đặt phòng như thế nào.
2. Vai trò của Controller, Service, DAO, Model/DTO và JSP trong một request.
3. Vì sao một villa được đặt theo **loại villa** trước, rồi mới được lễ tân gán **villa vật lý** lúc check-in.
4. Những bảng database chính, quan hệ khóa và trạng thái booking.
5. Cách đọc các câu SQL `SELECT`, `JOIN`, `WHERE`, `GROUP BY`, `HAVING`, `INSERT`, `UPDATE` trong ngữ cảnh Module 2.
6. Các điều kiện cần đạt trước khi lễ tân bấm check-in.

## 2. Bản đồ Module 2 trong project

Mã nguồn chính nằm trong [`TheGrandHeaven/`](../05-Development/TheGrandHeaven/). Tài liệu as-built nên dùng để tra contract hiện tại là [GRANDHAVEN-M2-IMP-001_Technical-Specification.md](../04-Implement/Module%202%20Specificate/GRANDHAVEN-M2-IMP-001/GRANDHAVEN-M2-IMP-001_Technical-Specification.md); schema là [resort.sql](../03-Design/Database/resort.sql).

| Việc cần tìm | File tiêu biểu | Vai trò |
|---|---|---|
| Trang public/home | `web/views/pages/home.jsp` | Giao diện giới thiệu và điểm bắt đầu để khách tìm ngày nghỉ |
| Danh mục/chi tiết villa | `web/views/booking/villa-catalog.jsp`, `villa-catalog-detail.jsp` | Render dữ liệu loại villa |
| Danh sách/chi tiết package | `web/views/booking/packages.jsp`, `package-detail.jsp` | Render gói, bộ lọc, mức giá và quyền lợi |
| Wizard booking | `web/views/booking/booking-stay.jsp`, `booking-rooms.jsp`, `booking-summary.jsp` | Chọn ngày, villa/gói, thông tin khách và xác nhận |
| Trang lễ tân | `web/views/reception/arrivals.jsp` | Bảng khách đến, khai báo và thao tác check-in |
| Điều hướng danh mục | `src/java/com/grandhaven/controller/booking/BrowseVillaServlet.java`, `BrowsePackageServlet.java` | Nhận GET, gọi Service và forward đến JSP |
| Tạo booking | `src/java/com/grandhaven/controller/booking/CreateBookingServlet.java` | Điều hướng wizard; tiếp nhận POST tạo booking |
| Check-in | `src/java/com/grandhaven/controller/booking/CheckInServlet.java` | Nhận các thao tác trên workspace lễ tân |
| Business logic | `src/java/com/grandhaven/service/impl/BookingServiceImpl.java`, `CheckInServiceImpl.java`, `VillaServiceImpl.java`, `RetreatPackageServiceImpl.java` | Kiểm tra nghiệp vụ, tính toán và điều phối transaction |
| Truy cập database | `src/java/com/grandhaven/dao/impl/BookingDaoImpl.java`, `RoomBookingDaoImpl.java`, `VillaDaoImpl.java`, `RetreatPackageDaoImpl.java` | Chạy SQL và ánh xạ kết quả |
| Entity | `src/java/com/grandhaven/model/Booking.java`, `RoomBooking.java`, `Villa.java`, `VillaCategory.java`, `RetreatPackage.java` | Biểu diễn dữ liệu nghiệp vụ |
| Quản trị danh mục | `src/java/com/grandhaven/controller/admin/MasterDataServlet.java`, `src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java`, `web/views/admin/master-data.jsp` | Quản lý dữ liệu villa/package và các danh mục khác |
| Giá package theo loại villa | `src/java/com/grandhaven/dao/impl/PackageVillaRateDaoImpl.java`, `src/java/com/grandhaven/util/PackageStayPolicy.java`, `BookingPriceCalculator.java` | Đọc rate áp dụng và tính giá booking |

### Đọc kiến trúc 4 lớp

Ví dụ khi mở danh sách package:

```text
Trình duyệt
  -> BrowsePackageServlet (Controller)
  -> RetreatPackageServiceImpl (Service)
  -> RetreatPackageDaoImpl (DAO)
  -> SQL Server: retreat_package / package_goal / package_villa_rate
  -> Java objects / DTO
  -> packages.jsp (View)
  -> HTML trả về trình duyệt
```

- **Controller/Servlet:** hiểu HTTP (`GET`, `POST`, URL, request parameter), gọi Service, chọn JSP/redirect; không nên chứa business logic dài.
- **Service:** thực hiện quy tắc nghiệp vụ, kiểm tra đầu vào, tính giá, điều phối DAO; với thao tác ghi quan trọng thì mở transaction.
- **DAO:** tập trung SQL, dùng `PreparedStatement`, ánh xạ `ResultSet` thành object.
- **Model/Entity:** ánh xạ dữ liệu như `Booking`, `VillaCategory`.
- **DTO:** gói dữ liệu vừa đủ cho một màn hình/request, ví dụ `ArrivalRowResponse`; không nhất thiết giống nguyên một bảng.
- **JSP/View:** trình bày dữ liệu. JSP nhận attributes từ Controller và dùng JSTL/EL để render; không tự truy vấn database.

Một câu trả lời ngắn khi được hỏi “Servlet làm gì?”:

> “Servlet là lớp nhận request web và điều phối. Nó không nên tự tính quy tắc đặt phòng; phần đó nằm trong Service. DAO mới là nơi chạy SQL.”

## 3. Public page, villa và package

### 3.1 Public page

Trang home là mặt tiền công khai: giới thiệu resort, hình ảnh/nội dung, điều hướng đến trải nghiệm, villa, package và khu vực chọn ngày. Khách có thể xem catalog mà chưa đăng nhập. Đến bước nhập thông tin và gửi yêu cầu tạo booking thì hệ thống yêu cầu tài khoản Guest.

Không nên giới thiệu home page như một trang “đặt phòng hoàn tất”. Nó là điểm khám phá/điều hướng; dữ liệu về package và villa được tải ở các route catalog riêng.

### 3.2 Villa: đặt theo loại, không chọn số villa cụ thể

- **Loại villa (`villa_category`):** nhóm sản phẩm khách nhìn thấy, có tên, mô tả, sức chứa, diện tích, số phòng, giá cơ bản và hình ảnh.
- **Villa vật lý (`villa`):** căn thực tế trong resort, có số như `V-101`, trạng thái lễ tân và trạng thái housekeeping.
- Trang `/villas` giới thiệu các loại villa đang hoạt động. Chi tiết `/villas/detail?id=...` nạp mô tả, ảnh, tiện nghi và các thông tin hiển thị.
- Tại bước booking, hệ thống giữ một suất theo `villa_category_id`. `room_booking.villa_id` vẫn `NULL`.
- Lễ tân chọn villa cụ thể cùng loại, đang ở trạng thái phù hợp và sạch, khi check-in. Khi thành công, `room_booking.villa_id` được gán và villa chuyển sang `Occupied`.

**Cách nói dễ nhớ:** “Khách mua hạng phòng; lễ tân phân căn cụ thể khi khách đến.”

### 3.3 Package: gói nghỉ dưỡng/rate gắn với loại villa

- `retreat_package` chứa tên, mô tả, nhóm/mục tiêu, thời lượng, quyền lợi và tình trạng đang bán.
- `package_goal` cho phép một package có nhiều mục tiêu dùng làm bộ lọc.
- `package_villa_rate` cho biết package nào được bán cho loại villa nào và mức giá của cặp đó. Không có dòng tương ứng nghĩa là gói đó không bán với loại villa đó.
- `package_spa_inclusion` mô tả các quyền lợi spa đi kèm; nội dung này là dữ liệu liên quan package, không có nghĩa module 2 quản lý lịch therapist.
- `villa_category_booking_info`, ảnh và amenity bổ sung nội dung hiển thị cho lựa chọn phòng.
- Giá trên UI được Service dựng từ dữ liệu package/rate và chính sách giá; phía server tính lại khi tạo booking. Không tin giá do trình duyệt gửi lên.

**Cách giải thích quan hệ:** “Package là quyền lợi/giá; villa category là loại chỗ ở. Bảng `package_villa_rate` nối hai phần để xác định tổ hợp nào có thể bán.”

## 4. Database: những bảng cần nhớ

Schema được tạo cho SQL Server tại [resort.sql](../03-Design/Database/resort.sql). Các bảng cốt lõi trong luồng demo:

| Bảng | Hiểu đơn giản | Liên hệ luồng |
|---|---|---|
| `account` | Tài khoản đăng nhập, email, tên và thông tin tài khoản | Khách đăng nhập; tài khoản lễ tân có role |
| `account_role`, `role` | Quan hệ tài khoản — vai trò | Kiểm tra quyền truy cập |
| `guest_profile` | Hồ sơ guest nối với `account` | Một booking thuộc hồ sơ người đặt |
| `villa_category` | Danh mục loại villa | Khách lựa chọn loại villa |
| `villa` | Các căn villa vật lý | Lễ tân gán căn thực tế |
| `retreat_package` | Danh mục package | Khách lựa chọn gói |
| `package_goal` | Mục tiêu của package | Bộ lọc danh sách |
| `package_villa_rate` | Package bán được với villa category nào, cùng giá/rate info | Tạo lựa chọn hợp lệ |
| `booking` | Đơn đặt: khách, package, ngày, trạng thái và tổng tiền | Một villa đặt tương ứng một booking |
| `room_booking` | Suất lưu trú gắn booking và loại villa | Cầu nối sang villa vật lý ở check-in |
| `residence_declaration` | Một dòng khai báo cho từng khách lưu trú | Điều kiện bắt buộc trước check-in |
| `booking_payment` | Ghi nhận khoản thanh toán theo booking | Chỉ giải thích trạng thái khi cần; không demo tích hợp thanh toán |

### Quan hệ cần vẽ khi thuyết trình

```text
account 1 ── 0..1 guest_profile 1 ── nhiều booking
retreat_package 1 ── nhiều booking
retreat_package nhiều ── nhiều villa_category (qua package_villa_rate)
booking 1 ── 1 room_booking
villa_category 1 ── nhiều room_booking
villa 0..1 ── nhiều room_booking theo thời gian
room_booking 1 ── nhiều residence_declaration
```

Mối quan hệ `villa` với `room_booking` phụ thuộc lịch sử: một căn có thể được gán cho nhiều booking khác nhau vào các kỳ khác nhau, nhưng không được bị chiếm chồng ngày.

### Từ vựng schema để đọc SQL

- `PRIMARY KEY (PK)`: định danh duy nhất cho dòng.
- `FOREIGN KEY (FK)`: đảm bảo giá trị tham chiếu tới dòng tồn tại ở bảng liên quan.
- `IDENTITY`: SQL Server tự tăng ID.
- `NOT NULL`: bắt buộc có giá trị.
- `NULL`: chưa có/không áp dụng; ví dụ `room_booking.villa_id` chưa được gán trước check-in.
- `UNIQUE`: không cho trùng trong phạm vi ràng buộc.
- `CHECK`: chỉ cho phép giá trị thỏa điều kiện, ví dụ status thuộc danh sách cho phép.
- `DEFAULT`: giá trị mặc định khi lệnh `INSERT` không truyền cột đó.
- `DECIMAL(18,2)`: kiểu số chính xác cho giá trị tiền; trong Java dùng `BigDecimal`.
- `BIT`: giá trị đúng/sai, thường là cờ như `is_active`.

## 5. Trạng thái và luồng nghiệp vụ

### 5.1 Khách tạo booking

```text
Xem villa/package
 -> chọn ngày nhận/trả + số khách
 -> chọn loại villa + package/rate
 -> đăng nhập Guest, nhập thông tin
 -> POST tạo booking
 -> hệ thống kiểm tra ngày, sức chứa, package/rate, tồn kho
 -> ghi booking (Pending) + room_booking (Reserved, villa_id = NULL)
 -> dừng demo tại trang thanh toán, không thực hiện tích hợp cổng thanh toán
```

`Pending` có nghĩa yêu cầu đã được tạo/giữ suất tạm thời nhưng chưa trở thành booking được xác nhận. Code hiện tại dùng thời hạn giữ chỗ 30 phút; booking hết hạn có thể bị chuyển `Cancelled` khi luồng liên quan dọn booking quá hạn.

Một đơn khách chọn nhiều villa có thể sinh nhiều `booking`, mỗi cái tương ứng một suất ở `room_booking`; do đó đừng giả định một lần submit chỉ có một dòng booking.

### 5.2 Check-in của lễ tân

```text
Receptionist/Admin mở bảng khách đến
 -> tìm đúng booking đến hôm nay
 -> booking phải Confirmed, còn số dư = 0
 -> khai báo đủ từng khách lưu trú (có ít nhất một người trưởng thành)
 -> chọn villa vật lý cùng loại, trống và sạch
 -> bấm Check in
 -> Service kiểm tra lại trong transaction
 -> booking = Checked-In; room_booking được gán villa và = Checked-In
 -> villa = Occupied; tạo folio nếu chưa có; ghi audit
```

Điều kiện quan trọng theo `CheckInServiceImpl.checkIn()`:

1. Booking tồn tại và đang `Confirmed`.
2. Ngày check-in là hôm nay.
3. Số khai báo bằng `guest_count`, đồng thời có ít nhất một khách từ 18 tuổi.
4. Số dư chưa thanh toán bằng 0.
5. Villa được chọn đang hoạt động, đúng loại đã đặt, `Vacant` hoặc `Expected Arrival`, và `Clean`.
6. Villa không bị booking lưu trú khác chiếm trùng ngày.

Số giấy tờ trong residence declaration được mã hóa trước khi lưu. Khi thuyết trình/demo, chỉ dùng dữ liệu giả; không đọc hoặc chụp thông tin định danh thật.

### 5.3 Vì sao transaction/CAS quan trọng?

Check-in cập nhật nhiều bảng liên quan. Nếu cập nhật booking thành `Checked-In` nhưng thất bại khi gán villa, database sẽ sai trạng thái. Service dùng transaction để commit toàn bộ hoặc rollback toàn bộ.

`compareAndSetStatus` là cập nhật có điều kiện, ví dụ khái niệm:

```sql
UPDATE booking
SET booking_status = 'Checked-In'
WHERE booking_id = @bookingId
  AND booking_status = 'Confirmed';
```

Nếu một lễ tân khác đã check-in booking trước, câu lệnh này cập nhật 0 dòng; request thứ hai không thể âm thầm ghi đè trạng thái. Tương tự, kiểm tra tồn kho/gán villa được chạy lại trong phần ghi để giảm rủi ro hai request đồng thời lấy cùng tài nguyên.

## 6. Vai trò/chức vụ liên quan

| Vai trò | Việc làm trong phạm vi Module 2 | Quyền truy cập đáng nhớ |
|---|---|---|
| Khách (`Guest`) | Xem trang public, villa, package; đăng nhập để gửi booking; xem booking của mình | Chỉ được xem dữ liệu booking thuộc tài khoản của mình |
| Lễ tân (`receptionist`) | Xem khách đến, nhập residence declaration, ghi nhận thao tác tại quầy, chọn villa và check-in | Được vào `/reception/*` |
| Quản trị viên (`admin`) | Có thể thực hiện thao tác lễ tân trong code hiện tại | Được vào `/reception/*` |
| Quản lý (`manager`) | Không thuộc quyền lễ tân trong cấu hình Module 2 hiện tại | `AuthFilter` không cho vào `/reception/*`; đừng nói manager có quyền check-in |

Khách chưa đăng nhập vẫn xem được các trang public. Các thao tác ghi booking cần Guest đăng nhập. Các POST phía lễ tân cần phiên có quyền và được bảo vệ CSRF.

## 7. SQL thực hành (chỉ SELECT, an toàn để quan sát)

Các ví dụ bên dưới dành cho SQL Server và chỉ đọc dữ liệu. Chọn database test/demo trước khi chạy. **Không chạy** câu `DROP DATABASE`, `DELETE`, `TRUNCATE` hoặc script khởi tạo schema trên database đang dùng thật.

### 7.1 Xem các loại villa đang bán

```sql
SELECT villa_category_id, category_name, bedroom_count, area_sqm,
       max_occupancy, base_price_per_night
FROM villa_category
WHERE is_active = 1
ORDER BY display_order;
```

Đọc theo thứ tự: bảng nguồn `villa_category` → lọc `is_active = 1` → trả các cột cần hiển thị → sắp theo `display_order`.

### 7.2 Xem package và loại villa được package đó bán

```sql
SELECT rp.package_code, rp.package_name, rp.package_group,
       vc.category_name, pvr.net_price, pvr.occupancy_text
FROM retreat_package AS rp
JOIN package_villa_rate AS pvr ON pvr.package_id = rp.package_id
JOIN villa_category AS vc ON vc.villa_category_id = pvr.villa_category_id
WHERE rp.is_active = 1
  AND vc.is_active = 1
ORDER BY rp.package_code, vc.display_order;
```

`JOIN` nối theo khóa. Dùng `JOIN` (inner join) ở đây để chỉ hiện cặp package/category thực sự có dòng `package_villa_rate`.

### 7.3 Theo dõi booking, loại villa và villa vật lý

```sql
SELECT b.booking_code, b.booking_status, b.check_in_date, b.check_out_date,
       vc.category_name, rb.status AS room_booking_status,
       v.villa_number, b.guest_count, b.total_cost
FROM booking AS b
JOIN room_booking AS rb ON rb.booking_id = b.booking_id
JOIN villa_category AS vc ON vc.villa_category_id = rb.villa_category_id
LEFT JOIN villa AS v ON v.villa_id = rb.villa_id
ORDER BY b.created_at DESC;
```

`LEFT JOIN villa` giữ lại booking chưa được gán villa; trường `villa_number` khi đó là `NULL`. Đây là cách nhìn rõ khác nhau giữa “đặt loại villa” và “được giao villa cụ thể”.

### 7.4 Bảng khách đến trong ngày và số khai báo

```sql
DECLARE @arrivalDate date = CAST(GETDATE() AS date);

SELECT b.booking_code, b.booking_status, b.check_in_date,
       gp.account_id, a.full_name, a.email,
       vc.category_name, b.guest_count,
       COUNT(rd.declaration_id) AS declared_count,
       v.villa_number
FROM booking AS b
JOIN guest_profile AS gp ON gp.guest_profile_id = b.guest_profile_id
JOIN account AS a ON a.account_id = gp.account_id
JOIN room_booking AS rb ON rb.booking_id = b.booking_id
JOIN villa_category AS vc ON vc.villa_category_id = rb.villa_category_id
LEFT JOIN residence_declaration AS rd ON rd.room_booking_id = rb.room_booking_id
LEFT JOIN villa AS v ON v.villa_id = rb.villa_id
WHERE b.check_in_date = @arrivalDate
GROUP BY b.booking_code, b.booking_status, b.check_in_date,
         gp.account_id, a.full_name, a.email,
         vc.category_name, b.guest_count, v.villa_number
ORDER BY b.booking_code;
```

`COUNT` đếm số tờ khai; `GROUP BY` gom các dòng declaration về một dòng hiển thị cho booking. Lưu ý đây là câu truy vấn học tập để hiểu dữ liệu, không phải bản sao nguyên văn query của DAO.

### 7.5 Kiểm tra booking thiếu khai báo

```sql
SELECT b.booking_code, b.guest_count,
       COUNT(rd.declaration_id) AS declared_count
FROM booking AS b
JOIN room_booking AS rb ON rb.booking_id = b.booking_id
LEFT JOIN residence_declaration AS rd ON rd.room_booking_id = rb.room_booking_id
WHERE b.check_in_date = CAST(GETDATE() AS date)
  AND b.booking_status = 'Confirmed'
GROUP BY b.booking_code, b.guest_count
HAVING COUNT(rd.declaration_id) < b.guest_count;
```

`WHERE` lọc trước khi nhóm; `HAVING` lọc kết quả nhóm sau phép đếm. Nếu query trả về booking, còn thiếu declaration trước check-in.

### 7.6 Đối chiếu status sau check-in

```sql
SELECT b.booking_code, b.booking_status,
       rb.status AS room_booking_status,
       vc.category_name, v.villa_number,
       v.front_desk_status, v.housekeeping_status
FROM booking AS b
JOIN room_booking AS rb ON rb.booking_id = b.booking_id
JOIN villa_category AS vc ON vc.villa_category_id = rb.villa_category_id
LEFT JOIN villa AS v ON v.villa_id = rb.villa_id
WHERE b.booking_code = @bookingCode;
```

Thay `@bookingCode` bằng biến do công cụ SQL hỗ trợ hoặc dùng một giá trị thử cụ thể. Sau check-in thành công, kỳ vọng booking và room booking là `Checked-In`, villa được gán và front desk status là `Occupied`.

### Từ khóa SQL dùng trong buổi trình bày

| Từ khóa | Cách hiểu |
|---|---|
| `SELECT` | Chọn cột muốn xem |
| `FROM` | Bảng nguồn |
| `JOIN ... ON` | Nối các bảng qua khóa liên quan |
| `LEFT JOIN` | Giữ dòng bảng trái dù chưa có bản ghi khớp bên phải |
| `WHERE` | Lọc từng dòng trước khi nhóm |
| `GROUP BY` | Gom dòng theo các cột, thường đi với `COUNT`, `SUM` |
| `HAVING` | Lọc sau khi đã gom/aggregate |
| `ORDER BY` | Sắp xếp kết quả |
| `INSERT` | Tạo dòng mới |
| `UPDATE` | Thay đổi dòng hiện có |
| `BEGIN/COMMIT/ROLLBACK` | Bắt đầu/kết thúc/hủy một transaction |

Trong code Java, `?` trong `PreparedStatement` là placeholder cho giá trị. Ví dụ DAO bind `bookingId` vào `WHERE booking_id = ?`; không nối trực tiếp dữ liệu người dùng vào SQL.

## 8. Kịch bản thuyết trình và demo

### Chuẩn bị trước buổi demo

- Chạy ứng dụng và kiểm tra database test có dữ liệu package/villa.
- Có một tài khoản Guest và một tài khoản Receptionist (hoặc Admin) hoạt động; không trình chiếu mật khẩu.
- Phần khách demo chọn ngày hợp lệ, villa còn suất, package phù hợp sức chứa.
- Để demo check-in, dùng dữ liệu giả. Chuẩn bị booking có ngày đến là **ngày hiện tại**, status `Confirmed`, một khách trưởng thành, đủ số dư đã thanh toán (`balanceDue = 0`) và chưa check-in. Villa cùng loại phải `Vacant`/`Expected Arrival` và `Clean`.
- Có thể chuẩn bị fixture trước hoặc dùng chức năng ghi nhận tiền **tại quầy** trong Module 2 để đưa booking thử từ `Pending` sang `Confirmed`/đã trả đủ. Đây không phải tích hợp cổng thanh toán. Nếu muốn loại mọi thao tác thanh toán khỏi phần trình diễn, bỏ qua bước này và mở sẵn booking fixture thỏa điều kiện.
- Không dùng dữ liệu giấy tờ thật. Chuẩn bị thông tin giả phù hợp form demo.
- Không chạy file schema/seed vào môi trường chứa dữ liệu cần giữ; schema có script tạo database và có thể xóa/tạo lại dữ liệu.

### Phần A — Giới thiệu public page, villa và package (khoảng 2 phút)

**Thao tác:** mở home page, chỉ khu vực giới thiệu và điều hướng; mở danh mục villa, một trang chi tiết; mở danh sách package, thử bộ lọc và mở chi tiết.

**Lời thoại gợi ý:**

> “Đây là khu vực công khai của The Grand Haven. Khách có thể tìm hiểu resort, xem danh mục villa và các gói nghỉ dưỡng trước khi đăng nhập. Trang villa giới thiệu loại chỗ ở, sức chứa, tiện nghi và hình ảnh. Package mô tả mục tiêu nghỉ dưỡng và quyền lợi; mỗi package chỉ áp dụng cho một số loại villa được cấu hình. Bảng `package_villa_rate` là nơi nối gói với loại villa và giá tương ứng. Ở giai đoạn này khách chưa được chọn một căn vật lý cụ thể.”

**Điểm nhấn kỹ thuật để nói thêm:**

> “Khi mở danh mục, Servlet nhận GET và gọi Service; Service lấy dữ liệu qua DAO; DAO truy vấn SQL Server; dữ liệu được gửi sang JSP để render. Catalog public cho xem nội dung; việc còn suất cho ngày cụ thể sẽ được kiểm tra lại trong wizard booking.”

### Phần B — Demo khách tạo booking (khoảng 3–4 phút, không gồm thanh toán)

**Thao tác đề xuất:**

1. Từ public page mở luồng booking.
2. Chọn ngày nhận/trả hợp lệ và số khách (ít nhất một người lớn).
3. Chọn loại villa/package đang được bán cho nhau và còn suất.
4. Đăng nhập tài khoản Guest nếu hệ thống yêu cầu.
5. Nhập thông tin người đặt và khách, chấp nhận điều khoản.
6. Bấm xác nhận gửi booking.
7. Dừng tại bước chuyển sang trang thanh toán; không nhập thông tin thẻ/QR, không mở VNPay hoặc khẳng định booking đã được thanh toán/Confirmed.
8. Nếu có quyền xem dữ liệu demo, dùng query 7.3 để chỉ ra `booking_status = Pending`, `room_booking.status = Reserved`, `villa_id = NULL`.

**Lời thoại gợi ý:**

> “Khách chọn ngày, số người, loại villa và package. Khi gửi, backend kiểm tra lại ngày, sức chứa, thời hạn package và tồn kho; hệ thống không tin giá do browser gửi. Mỗi villa tạo thành một booking và một room_booking. Booking mới ở trạng thái Pending, còn room_booking giữ suất theo loại villa và chưa gán số villa vật lý. Demo của nhóm dừng tại đây vì tích hợp hệ thống thanh toán nằm ngoài phạm vi trình bày.”

**Nếu giảng viên hỏi vì sao chưa thấy Confirmed:**

> “`Confirmed` chỉ xuất hiện sau khi booking đạt điều kiện xác nhận thanh toán. Phần tích hợp thanh toán không nằm trong demo này, nên em không mô phỏng callback VNPay/VietQR và không gọi booking Pending là booking đã xác nhận.”

### Phần C — Demo lễ tân check-in (khoảng 4–5 phút)

**Điều kiện đầu vào:** dùng booking thử đã chuẩn bị theo phần đầu. Nếu đang dùng booking vừa tạo ở Phần B, trước khi check-in cần hoàn tất bước xác nhận và đưa số dư về 0. Có thể dùng chức năng ghi nhận tiền tại quầy của Module 2 (không phải tích hợp thanh toán), hoặc chuyển sang fixture đã chuẩn bị; nếu không có thì dừng tại màn hình readiness và giải thích điều kiện còn thiếu.

**Thao tác:**

1. Đăng nhập vai trò Receptionist/Admin và mở `/reception/arrivals`.
2. Lọc/ngày đến hôm nay, tìm booking thử và mở chi tiết.
3. Đối chiếu trạng thái, số khách, số khai báo còn thiếu, số dư và loại villa.
4. Nếu thiếu, nhập declaration giả cho từng khách; demo một khách trưởng thành. Không đọc to số giấy tờ; để ý màn hình che số giấy tờ.
5. Chọn villa cùng loại đang sạch và sẵn sàng.
6. Bấm check-in; xác nhận kết quả và villa được gán.
7. Nếu tiện, chạy query 7.6 để xác nhận trạng thái `Checked-In` và căn được ghi vào `room_booking`.

**Lời thoại gợi ý:**

> “Bảng khách đến giúp lễ tân biết booking nào sẵn sàng. Hệ thống không cho check-in nếu booking chưa Confirmed, không phải ngày đến, thiếu khai báo, còn số dư hoặc villa không đúng loại/chưa sạch. Sau khi chọn căn, Service kiểm tra lại để tránh hai người cùng gán một villa. Các cập nhật trạng thái booking, villa và room_booking nằm trong một transaction. Thành công thì booking và room_booking chuyển Checked-In, villa chuyển Occupied, và hệ thống khởi tạo folio để các module dịch vụ dùng chung trong thời gian lưu trú.”

### Phần D — Chốt kiến trúc và database (khoảng 1 phút)

> “Về kiến trúc, Servlet nhận HTTP; Service giữ quy tắc nghiệp vụ; DAO thực hiện SQL; các bảng `booking`, `room_booking`, `villa` và `residence_declaration` giữ từng phần trạng thái. Tách `booking` khỏi `room_booking` giúp thông tin đơn đặt và phân bổ suất lưu trú có nhiệm vụ riêng. Khách đặt loại villa trước; lễ tân chỉ gán căn cụ thể lúc check-in.”

## 9. Câu hỏi thường gặp khi thuyết trình

**Hỏi: `booking` và `room_booking` khác nhau thế nào?**  
`booking` lưu đơn đặt, chủ booking, package, ngày, số khách, trạng thái và giá. `room_booking` lưu suất ở, loại villa và căn vật lý được gán sau. Quan hệ hiện tại là một booking có một room_booking cho một villa.

**Hỏi: Vì sao không gán villa cụ thể lúc đặt?**  
Khách đặt theo loại villa; số căn thực tế có thể đổi theo tình trạng vận hành. Lễ tân chọn căn cùng loại đang sạch/sẵn sàng khi khách đến.

**Hỏi: `Pending` có nghĩa là đã đặt chắc chắn chưa?**  
Booking đã được ghi và giữ suất tạm thời, nhưng chưa phải trạng thái Confirmed. Demo không đi qua hệ thống thanh toán.

**Hỏi: Vì sao cần đủ declaration trước check-in?**  
Mỗi khách lưu trú cần một dòng khai báo; số khai báo phải bằng `guest_count` và nhóm phải có ít nhất một người trưởng thành.

**Hỏi: Vì sao không chỉ chạy một `UPDATE`?**  
Check-in đồng thời thay đổi nhiều bảng và phải kiểm tra lại villa. Transaction giúp commit/rollback đồng bộ; cập nhật có điều kiện ngăn hai request cùng thắng trên một booking.

**Hỏi: `JOIN` trong câu truy vấn đang làm gì?**  
Nó nối các dòng có khóa liên quan, ví dụ `booking_id` nối `booking` với `room_booking`, hoặc `villa_category_id` nối suất ở với danh mục villa.

**Hỏi: Vì sao khai báo dùng mã hóa?**  
Thông tin giấy tờ là dữ liệu nhạy cảm. Ứng dụng mã hóa trước khi ghi; khi tìm trùng dùng fingerprint/hash thay vì lưu số giấy tờ rõ để so sánh. Dữ liệu demo phải là giả.

## 10. Checklist nói đúng phạm vi

- [ ] Gọi đây là **Module 2: villa/package, booking và lễ tân check-in**.
- [ ] Nêu rõ trang public cho phép duyệt catalog; gửi booking yêu cầu tài khoản Guest.
- [ ] Phân biệt `villa_category` (loại khách đặt) với `villa` (căn vật lý).
- [ ] Gọi booking mới là `Pending`, không nói là đã Confirmed.
- [ ] Nói rõ dừng trước tích hợp VNPay/VietQR/cổng ngoài.
- [ ] Giải thích check-in cần booking Confirmed, đủ khai báo, có người lớn, không còn số dư và villa sạch/cùng loại.
- [ ] Không trình bày checkout, night audit hoặc các module spa/F&B như phần demo Module 2.
- [ ] Không dùng dữ liệu thật, đặc biệt giấy tờ định danh.

## 11. Nguồn để học tiếp trong repository

- [GRANDHAVEN-M2-IMP-001 Technical Specification](../04-Implement/Module%202%20Specificate/GRANDHAVEN-M2-IMP-001/GRANDHAVEN-M2-IMP-001_Technical-Specification.md) — nguồn mô tả triển khai as-built và ranh giới module.
- [M2 Create Booking Sequence](../02-Requirement/SDS-Diagrams/M2/M2_Seq_CreateBooking.puml) — sơ đồ sequence tạo booking.
- [M2 Check-in Sequence](../02-Requirement/SDS-Diagrams/M2/M2_Seq_CheckIn.puml) — sơ đồ sequence check-in.
- [resort.sql](../03-Design/Database/resort.sql) — schema chuẩn SQL Server.
- [BrowseVillaServlet.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/booking/BrowseVillaServlet.java) — luồng GET catalog villa.
- [BrowsePackageServlet.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/booking/BrowsePackageServlet.java) — luồng GET package.
- [CreateBookingServlet.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/booking/CreateBookingServlet.java) — wizard booking và POST tạo booking.
- [BookingServiceImpl.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/BookingServiceImpl.java) — kiểm tra và ghi booking.
- [CheckInServlet.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/booking/CheckInServlet.java) — endpoint lễ tân.
- [CheckInServiceImpl.java](../05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/CheckInServiceImpl.java) — khai báo lưu trú và quy tắc check-in.

## 12. Bán và quản lý villa/package — giải thích theo nghiệp vụ

### 12.1 Phân biệt sản phẩm, giá và tồn kho

Hãy hình dung resort đang bán một **tổ hợp** gồm:

```text
Khoảng ngày + Villa Category + Retreat Package / Rate + số khách
```

- `villa_category` là **loại sản phẩm lưu trú** (sức chứa, số phòng, diện tích, giá cơ bản và nội dung catalog).
- `retreat_package` là **gói quyền lợi/điều kiện lưu trú** (ví dụ Bed & Breakfast hoặc curated retreat, thời lượng, bữa ăn, quyền lợi và trạng thái bán).
- `package_villa_rate` là **bảng giá bán của một gói trên một loại villa cụ thể**. Đây là quan hệ nhiều-nhiều có thêm dữ liệu nghiệp vụ như `net_price`, sức chứa hiển thị và quyền lợi của rate.
- `villa` là **tồn kho vật lý**. Số lượng căn thuộc loại villa và tình trạng căn quyết định khả năng bán, không phải số lượng package.

Package không phải một villa, và giá không nhất thiết là một con số duy nhất cho toàn bộ các hạng villa. Cùng package có thể có giá/điều kiện khác nhau tùy loại villa. Nếu cặp package/category không có dòng trong `package_villa_rate`, cặp đó không được bán trong booking.

### 12.2 Vòng đời bán hàng nhìn từ khách

1. **Duyệt catalog:** khách mở `/packages` hoặc `/villas`; hệ thống chỉ đưa ra các package/category đang active và có nội dung hiển thị. Package có thể lọc theo mục tiêu, từ khóa và loại villa.
2. **Xem chi tiết:** trang package cho biết thời lượng, quyền lợi và những villa category áp dụng; trang villa cho biết sức chứa, tiện nghi, ảnh và mô tả.
3. **Chọn kỳ nghỉ:** khách nhập check-in/check-out, số khách và package/category. Ngày ở phải hợp lệ; mỗi villa tối đa 6 khách theo code hiện tại và phải có ít nhất một người lớn.
4. **Tìm tổ hợp có thể bán:** hệ thống kiểm tra package đang active, villa category đang active, có rate nối hai loại này, kỳ ở phù hợp thời lượng/hiệu lực của package, sức chứa đủ và còn chỗ.
5. **Tạo booking:** giá được tính lại ở server từ dữ liệu database; request của trình duyệt không phải nguồn giá đáng tin cậy. Booking giữ chỗ theo villa category, chưa chỉ định căn vật lý.
6. **Nhận khách:** khi đến ngày lưu trú, lễ tân chọn căn vật lý cùng category. Sau khi check-in, căn chuyển sang `Occupied`.

### 12.3 Package áp dụng cho bao lâu và tính tiền ra sao?

`PackageStayPolicy` quyết định thời lượng và giá thuần:

- Nếu package có `is_per_stay = true`, số đêm phải **đúng** `duration_days`; `net_price` là giá cho cả kỳ.
- Nếu `is_per_stay = false`, số đêm phải **ít nhất** `duration_days`; `net_price` là giá mỗi villa mỗi đêm.
- Nếu có `valid_from`/`valid_to`, toàn bộ kỳ ở phải nằm trong khoảng hiệu lực.
- Với package cơ bản, hoặc rate có `net_price = NULL`, giá thuần lấy từ `villa_category.base_price_per_night`.
- Không có rate cho category thì không có giá hợp lệ, và Service từ chối tạo booking.

Trong dữ liệu seed hiện tại, Bed & Breakfast được cấu hình `is_per_stay = false`, nên giá cơ bản của villa được nhân theo số đêm. Khi đọc logic tổng quát, luôn xem cả `is_per_stay` lẫn rate của package thay vì chỉ nhìn tên gói.

Ví dụ minh họa, không phải giá seed của project: một package có `net_price = 10.000.000`, cấu hình tính theo mỗi đêm, và khách chọn 3 đêm:

```text
subtotal        = 10.000.000 × 3 = 30.000.000
thuế (10%)      =  3.000.000
phí dịch vụ (5%)=  1.500.000
tổng            = 34.500.000
```

Nếu package tính giá theo cả kỳ, subtotal là `net_price` một lần, không nhân số đêm. Giá được làm tròn theo quy tắc tiền VND. Số khách không làm thay đổi phép tính giá hiện tại; số khách chủ yếu tham gia kiểm tra sức chứa và khai báo.

### 12.4 Nhân viên quản lý danh mục ở đâu?

`/admin/master-data` là trang quản trị danh mục, Servlet cho phép role `admin` và `manager`; POST cần CSRF token. Nghiệp vụ đang có:

| Dữ liệu | Việc quản lý | Tác động |
|---|---|---|
| Villa category | Tạo/sửa tên, mô tả, ảnh, thứ tự hiển thị, thông tin phòng, sức chứa, diện tích, giá cơ bản, tiện nghi; bật/ngừng active | Ảnh hưởng catalog public, sức chứa và giá gốc của package cơ bản |
| Villa vật lý | Tạo/sửa số villa, gán category, ghi chú; bật/ngừng khai thác | Tăng/giảm inventory vật lý của category |
| Retreat package | Tạo/sửa tên, mô tả, ảnh, goal category, duration, `total_price`, số buổi spa, meal plan, trạng thái active | Ảnh hưởng danh sách package và các nội dung master data của package |
| Package rate theo category | Bảng `package_villa_rate` được đọc khi dựng chi tiết và kiểm tra booking | Đây là nơi xác định package bán được ở category nào và giá rate cụ thể |

**Giới hạn cần nói đúng khi thuyết trình:** code quản trị package hiện lưu các trường cơ bản của `retreat_package`. `PackageVillaRateDaoImpl` mà booking dùng chỉ có các phương thức đọc; trong `MasterDataServlet` không có form/handler ghi `package_villa_rate` hoặc quản lý đầy đủ `package_goal`/`package_spa_inclusion`. Vì vậy không nên nói người quản trị có thể sửa mọi rate theo từng villa ngay trên màn hình Master Data hiện tại. Các rate dùng cho bán hàng phải đã có trong dữ liệu cấu hình/database. `total_price` trên form quản trị không thay thế phép tính quote theo `package_villa_rate` mà Service thực hiện khi đặt.

Các quy tắc an toàn khi ngừng bán:

- Không thể tắt package Bed & Breakfast cơ bản.
- Không thể ngừng package khi đang có booking ở trạng thái `Pending`, `Confirmed` hoặc `Checked-In`.
- Không thể ngừng villa category khi còn booking/dịch vụ đang hoạt động.
- Chỉnh `is_active` khác với đổi trạng thái vận hành của một villa vật lý. `is_active` là có đưa vào catalog/inventory hay không; `front_desk_status` và `housekeeping_status` là trạng thái vận hành hằng ngày do khu lễ tân/housekeeping quản lý.

### 12.5 Kiểm tra tồn kho theo kỳ nghỉ

Inventory không đơn giản là “đếm căn `Vacant` tại thời điểm hiện tại”. Khi bán một khoảng ngày, code lấy số villa active của category, loại trừ villa `Out of Order`/`Out of Service` (căn bẩn vẫn là inventory nhưng chưa thể giao khách), sau đó tính số booking giữ chỗ chồng lấn theo từng đêm:

```text
available slots = số villa active, không OOO/OOS của category
                  - số booking cùng category chiếm nhiều nhất trong một đêm của kỳ được hỏi
```

Khoảng ngày là nửa mở `[checkIn, checkOut)`: đêm check-out không bị tính là một đêm lưu trú, nên khách trước trả phòng ngày X thì khách sau có thể nhận ngày X. Các booking `Pending`, `Confirmed`, `Checked-In` đều có thể giữ tồn kho; `Cancelled` và `No-Show` không còn chiếm suất. Đây là phép tính tồn kho để bán theo kỳ; kiểm tra `Vacant + Clean` được áp dụng riêng khi lễ tân chọn căn cụ thể lúc check-in.

Trang tìm kiếm dùng để hiển thị lựa chọn. Khi gửi booking, Service khóa dòng `villa_category` rồi đếm lại tồn kho trong transaction. Nếu người khác vừa lấy suất cuối, request hiện tại bị từ chối thay vì bán quá số căn. `Pending` giữ suất 30 phút; code dọn booking quá hạn theo kiểu lazy khi một số luồng được gọi, không phải một đồng hồ tức thời trên browser.

## 13. Nghiệp vụ booking — từng bước và các nhánh

### 13.1 Trình tự từ thao tác đến database

```text
GET /booking/new
   -> nhập ngày và số khách
GET /booking/rooms
   -> chọn category và package/rate
GET/POST /booking/summary
   -> Guest nhập liên hệ, danh sách khách, yêu cầu đặc biệt, chấp nhận điều khoản
POST /booking/pay
   -> BookingService kiểm tra + tính giá + tạo dữ liệu trong transaction
   -> redirect đến trang kế tiếp (phần demo dừng trước tích hợp thanh toán)
```

Chi tiết nghiệp vụ ở bước `POST /booking/pay`:

1. **Xác thực dữ liệu:** ngày đến không ở quá khứ/xa quá giới hạn; check-out sau check-in; tối đa 30 đêm; chọn từ 1 đến 5 villa; kiểm tra số khách, có người lớn, email/SĐT và thông tin guest.
2. **Làm sạch giữ chỗ cũ:** hủy các booking Pending quá 30 phút để không giữ inventory mãi.
3. **Kiểm tra tổ hợp đã chọn:** category và package còn active; package có rate cho category; số đêm phù hợp package; ngày nằm trong hiệu lực package; sức chứa đáp ứng số khách.
4. **Tính quote từ server:** xác định rate thuần, subtotal, thuế và phí dịch vụ. Không đọc tổng tiền từ hidden input như sự thật.
5. **Bắt đầu transaction:** lấy hoặc tạo `guest_profile`; khóa category; kiểm tra lại trạng thái bán và tồn kho dưới khóa.
6. **Ghi từng villa:** insert `booking` ở `Pending`; insert `room_booking` ở `Reserved`, với `villa_id = NULL`. Nhiều villa được gửi cùng lượt sẽ tạo nhiều cặp booking/room_booking.
7. **Kết thúc:** nếu tất cả villa thành công thì commit; nếu bất kỳ lựa chọn nào hết chỗ hoặc dữ liệu không còn hợp lệ thì rollback toàn bộ lượt gửi.

### 13.2 Các nhánh khách có thể gặp

| Tình huống | Kết quả nghiệp vụ |
|---|---|
| Chưa đăng nhập ở bước summary | Điều hướng sang login rồi tiếp tục luồng nội bộ đã lưu |
| Sai ngày, sức chứa hoặc thông tin liên hệ | Trả lỗi validation; chưa tạo booking |
| Package không bán cho villa đã chọn / không đúng số đêm / ngoài ngày hiệu lực | Từ chối tổ hợp; cần chọn package hoặc ngày khác |
| Catalog báo còn chỗ nhưng người khác vừa đặt suất cuối | Kiểm tra lại dưới transaction thất bại với lỗi hết suất; không ghi một phần |
| Khách chọn nhiều villa, một villa không còn hợp lệ | Rollback các villa trong cùng lượt tạo, tránh đơn dở dang |
| Tạo thành công | Booking là Pending, room booking là Reserved; chưa gán villa vật lý |
| Pending quá 30 phút | Khi một luồng dọn hết hạn chạy, booking thành Cancelled và suất được nhả |

**Các status khác nhau đang trả lời hai câu hỏi khác nhau:**

- `booking.booking_status`: giao dịch/đơn đặt đang ở giai đoạn nào (`Pending`, `Confirmed`, `Checked-In`, `Checked-Out`, `Cancelled`, `No-Show`).
- `room_booking.status`: suất lưu trú đã được giữ hay đã vào/ra villa (`Reserved`, `Checked-In`, `Checked-Out`).

Vì vậy `Pending + Reserved + villa_id NULL` là kết quả tạo booking bình thường, không phải lỗi lưu dữ liệu.

## 14. Nghiệp vụ check-in — bảng đến, điều kiện, kết quả và ngoại lệ

### 14.1 Bảng khách đến là bảng công việc, không chỉ là danh sách booking

Lễ tân mở `GET /reception/arrivals`. Service tổng hợp booking, số khách, thanh toán đã ghi nhận, số residence declaration và villa còn sẵn. Mỗi booking được gắn một trạng thái sẵn sàng theo thứ tự ưu tiên:

1. `NO_SHOW`: đã bị lễ tân đánh dấu không đến.
2. `CHECKED_IN`: đã check-in; không chạy lại như khách mới đến.
3. `DEPOSIT_DUE`: booking chưa Confirmed hoặc chưa ghi nhận đủ tối thiểu 50%.
4. `IN_REVIEW`: còn thiếu khai báo cho một hay nhiều khách.
5. `VILLA_HOLD`: hiện không có villa Vacant + Clean cùng loại.
6. `BALANCE_DUE`: còn tiền phải thu trước check-in.
7. `READY`: đạt các kiểm tra trên và sẵn sàng thực hiện check-in.

Trạng thái hiển thị là hướng dẫn để lễ tân biết cần xử lý gì trước; Service vẫn kiểm tra lại tất cả điều kiện khi nhận POST check-in.

### 14.2 Khai báo người lưu trú

Khai báo là **mỗi người một declaration** gắn với `room_booking`, không phải một form duy nhất đại diện cho cả nhóm:

```text
room_booking.guest_count = 3
=> cần 3 dòng residence_declaration
=> ít nhất một người khai báo phải từ 18 tuổi
```

Lễ tân xác minh giấy tờ gốc rồi nhập thông tin. Service kiểm tra loại giấy tờ, định dạng, quốc tịch, ngày sinh/hạn giấy tờ và các trường cư trú cần thiết; sau đó mã hóa số giấy tờ và tạo fingerprint để dò trùng. Số giấy tờ không được lưu dưới dạng bản rõ. Chỉ khai báo khi booking `Confirmed` và đúng ngày nhận phòng; khai báo không đủ hoặc không hợp lệ sẽ chặn check-in.

Nếu nhập nhầm trước check-in, khai báo có thể được xóa theo luồng được phép rồi nhập lại; sau khi check-in, không còn đường xóa declaration qua thao tác này. Không dùng chức năng reveal trong demo học tập.

### 14.3 Xử lý tiền tại quầy trong quy trình check-in (không phải tích hợp cổng)

Tách **xác nhận tiền** khỏi **động tác nhận phòng**:

- Booking `Pending`: lễ tân có thể ghi nhận khoản tại quầy theo lựa chọn Deposit hoặc Full. Khi ghi nhận đủ điều kiện, booking được chuyển sang `Confirmed`.
- Booking `Confirmed` đã đủ cọc nhưng còn `balanceDue`: ghi nhận khoản Balance tại quầy trước; khi số dư về 0 thì mới đủ điều kiện check-in.
- Booking `Confirmed` đã thanh toán đủ: bỏ qua bước thu tiền tại check-in.
- Booking chưa đủ cọc/ chưa Confirmed: không thể đi thẳng vào check-in.

Đây là nghiệp vụ ghi nhận khoản tiền tại quầy trong Module 2. Kịch bản này không thực hiện redirect/callback, không xác minh giao dịch qua VNPay/VietQR và không tuyên bố các cổng ngoài nằm trong phạm vi demo.

### 14.4 Chọn villa và commit check-in

Khi booking đã sẵn sàng:

1. Lễ tân chọn một villa thuộc đúng `villa_category_id` của `room_booking`.
2. Villa phải active, front desk status là `Vacant` hoặc `Expected Arrival`, housekeeping status là `Clean`.
3. Service xác minh booking tồn tại, status Confirmed, check-in date là hôm nay, khai báo đủ, có người lớn và `balanceDue = 0`.
4. Service kiểm tra lại villa không bị booking khác chiếm chồng khoảng ngày.
5. Trong cùng transaction, cập nhật booking `Confirmed → Checked-In`, chiếm villa (`Occupied`), gán `room_booking.villa_id`/số villa/thời gian check-in, giải quyết waitlist nếu có, mở folio nếu chưa tồn tại và ghi audit theo luồng hiện tại.
6. Chỉ khi mọi thao tác đều thành công mới commit. Nếu update cạnh tranh hoặc ghi dữ liệu thất bại, rollback để không tạo trạng thái “booking đã check-in nhưng villa chưa được gán”.

**Kết quả cần đối chiếu:** `booking.booking_status = Checked-In`; `room_booking.status = Checked-In`; `room_booking.villa_id` khác NULL; villa được chọn có `front_desk_status = Occupied`.

### 14.5 Các ngoại lệ check-in cần biết

| Nhánh | Ý nghĩa và cách xử lý |
|---|---|
| Chưa đủ cọc hoặc chưa Confirmed | Không check-in; xử lý trạng thái/ghi nhận tiền tại quầy đúng quy trình |
| Chưa đến ngày nhận phòng | Không tạo declaration/check-in sớm qua luồng này; dùng booking đúng ngày demo |
| Thiếu declaration hoặc không có người lớn | Hoàn tất khai báo hợp lệ cho cả nhóm |
| Còn balance | Ghi nhận khoản còn lại tại quầy trước check-in |
| Không có villa Vacant + Clean cùng loại | Chưa gán villa; booking có thể vào arrival waitlist nếu thỏa điều kiện nghiệp vụ |
| Villa vừa được lễ tân khác lấy / có booking overlap | Lần kiểm tra cuối thất bại; chọn căn khác còn hợp lệ |
| Booking đã được check-in bởi request khác | Compare-and-set không cập nhật được từ Confirmed; request lặp bị từ chối |
| Khách không đến | Lễ tân đánh dấu No-Show sau thời điểm được phép: sau 20:00 ngày đến hoặc ngày sau; suất được nhả và khoản giữ lại theo chính sách non-refundable |

Check-out thuộc Module 5; Night Audit thuộc Module 6. Hai thao tác đó không phải bước tiếp theo của kịch bản Module 2.
