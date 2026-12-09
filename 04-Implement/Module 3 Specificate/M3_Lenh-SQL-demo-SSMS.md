# Module 3 (Spa & Therapy): Lệnh SQL cho từng phần (demo trong SSMS)

> Người thực hiện: Võ Quang Trường (HE186563). Cập nhật 25/11/2026.
> Tên bảng và cột lấy từ `03-Design/Database/resort.sql`. Câu SQL giống (hoặc rút gọn từ) câu thật trong DAO của Module 3, phần nào có ghi tên hằng số / hàm để mở code đối chiếu.

**Cách dùng:** trong SSMS mở **New Query**. Dán **khối chuẩn bị** bên dưới lên đầu và sửa email, ngày. Sau đó dán thêm câu của phần muốn xem. **Bôi đen cả khối chuẩn bị lẫn câu đó rồi bấm Execute (F5)**, vì các biến `@email`, `@date`, `@gp`… chỉ tồn tại trong một lần chạy. Phần nào có thao tác trên web thì chạy câu **trước**, làm thao tác, rồi chạy **lại** để so sánh.

```sql
USE TheGrandHaven;
DECLARE @email   NVARCHAR(255) = N'lily@guest.com';        -- khách dùng để demo
DECLARE @thEmail NVARCHAR(255) = N'ten_therapist@staff.com'; -- therapist dùng để demo
DECLARE @date    DATE = '2026-11-27';                       -- ngày đang xem / đặt
DECLARE @gp INT = (SELECT gp.guest_profile_id FROM account a
                   JOIN guest_profile gp ON gp.account_id = a.account_id WHERE a.email = @email);
DECLARE @th INT = (SELECT account_id FROM account WHERE email = @thEmail);
DECLARE @rb INT = (SELECT TOP 1 rb.room_booking_id FROM room_booking rb
                   JOIN booking b ON b.booking_id = rb.booking_id
                   WHERE rb.status = N'Checked-In'
                     AND (b.guest_profile_id = @gp
                          OR EXISTS (SELECT 1 FROM room_booking_member m
                                     WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = @gp))
                   ORDER BY rb.room_booking_id);
SELECT @gp AS guest_profile_id, @th AS therapist_account_id, @rb AS room_booking_id;
```

> Khách ở nhiều phòng: `@rb` lấy phòng đầu tiên. Muốn xem phòng khác thì gán tay, ví dụ `SET @rb = 12;`.

---

## 1. Đăng nhập và vai trò (`SpaAccessFilter`)

Khi đăng nhập, session lưu `accountId` và `role`. Filter dựa vào `role` để cho vào khu vực: `/spa/therapist/*` cần **Spa Therapist** hoặc **Admin**, `/spa/reception/*` cần **Receptionist** hoặc **Admin**, các URL còn lại cần **Guest**. Sai vai trò thì báo 403 `M3-004`.

```sql
SELECT a.account_id, a.full_name, a.email, a.account_type, r.role_name AS vai_tro, a.is_active
FROM account a
LEFT JOIN account_role ar ON ar.account_id = a.account_id
LEFT JOIN role r          ON r.role_id     = ar.role_id
WHERE a.email IN (@email, @thEmail)
   OR r.role_name IN (N'Spa Therapist', N'Receptionist', N'Admin');
```

## 2. Đổi accountId → guestProfileId

Mọi thao tác của khách trong Module 3 đều chạy theo `guest_profile_id`.

```sql
SELECT gp.guest_profile_id, gp.account_id, a.full_name, a.email
FROM guest_profile gp JOIN account a ON a.account_id = gp.account_id
WHERE a.email = @email;
```

## 3. Phòng đang ở (Checked-In): `requireStay`, lỗi M3-002 / M3-019

Câu này giống `RoomBookingDao.findActiveStaysForGuest`: lấy phòng **Checked-In** mà khách là người đặt hoặc thành viên.

- Không ra dòng nào: khách chưa check-in, trang đặt lịch báo **M3-002** và danh mục bị khoá.
- Ra từ 2 dòng trở lên: khách phải chọn phòng ở `/spa/stays` (**M3-019**).

```sql
SELECT rb.room_booking_id, rb.assigned_villa_number AS villa, rb.status,
       b.booking_id, b.check_in_date, b.check_out_date, b.guest_count,
       rp.package_code, rp.package_name,
       DATEADD(DAY, -1, b.check_out_date) AS ngay_cuoi_dat_spa
FROM room_booking rb
JOIN booking b          ON b.booking_id  = rb.booking_id
JOIN retreat_package rp ON rp.package_id = b.package_id
WHERE rb.status = N'Checked-In'
  AND (b.guest_profile_id = @gp
       OR EXISTS (SELECT 1 FROM room_booking_member m
                  WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = @gp));
```

## 4. Danh mục liệu trình (S1, S2, S3)

Câu này giống `SpaServiceDao.findAllActive`: chỉ hiện dịch vụ đang bán. Dịch vụ có `is_active = 0` sẽ biến khỏi trang; nếu khách đặt dịch vụ đó từ một màn hình cũ thì báo **M3-006**.

```sql
SELECT spa_service_id, service_name, category, duration_minutes, price, is_active
FROM spa_service
ORDER BY is_active DESC, category, service_name;
```

## 5. Hạn mức buổi trong gói của phòng (S5, `checkCredit`)

**Câu 1: số buổi gói tặng.** Câu này tính gần đúng giống `PackageCredits`: số buổi mỗi dòng nhân theo phạm vi (`PER_GUEST_NIGHT`, `PER_GUEST_STAY`, `PER_STAY`). Code thật còn hai điểm câu này không làm: các dòng cùng `choice_group` chỉ tính **dòng lớn nhất**, và số khách được hưởng không vượt `covered_guests` / `max_guests`.

**Câu 2: số buổi đã dùng.** Đây đúng là `Q_CREDIT` / `Q_CREDIT_SVC`: chỉ đếm buổi trong gói (`is_extra = 0`) và không đếm buổi đã huỷ.

```sql
-- Câu 1: quyền lợi spa của gói, tính theo số khách và số đêm của phòng
SELECT pi.spa_service_id, sv.service_name, pi.quantity, pi.quantity_scope, pi.choice_group, pi.max_guests,
       b.guest_count, DATEDIFF(DAY, b.check_in_date, b.check_out_date) AS so_dem,
       COALESCE(ga.covered_guests, 2) AS so_khach_duoc_huong,
       pi.quantity * CASE pi.quantity_scope
           WHEN N'PER_GUEST_NIGHT' THEN (CASE WHEN b.guest_count < COALESCE(ga.covered_guests, 2)
                                              THEN b.guest_count ELSE COALESCE(ga.covered_guests, 2) END)
                                        * DATEDIFF(DAY, b.check_in_date, b.check_out_date)
           WHEN N'PER_GUEST_STAY'  THEN b.guest_count
           ELSE 1 END AS han_muc_gan_dung
FROM room_booking rb
JOIN booking b ON b.booking_id = rb.booking_id
JOIN package_spa_inclusion pi ON pi.package_id = b.package_id
JOIN spa_service sv ON sv.spa_service_id = pi.spa_service_id
LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id
WHERE rb.room_booking_id = @rb;

-- Câu 2: đã dùng bao nhiêu buổi trong gói (tổng và theo từng dịch vụ)
SELECT COUNT(*) AS da_dung_tong
FROM spa_session WHERE room_booking_id = @rb AND is_extra = 0 AND session_status <> N'Cancelled';

SELECT spa_service_id, COUNT(*) AS da_dung
FROM spa_session WHERE room_booking_id = @rb AND is_extra = 0 AND session_status <> N'Cancelled'
GROUP BY spa_service_id;
```

> Còn buổi trong gói thì nút **Book now** dẫn tới chế độ `mode=INCLUDED`, hết thì `PAID`. Nếu đặt trả phí cho dịch vụ vẫn còn buổi miễn phí thì báo **M3-018**.

## 6. Ai được dùng liệu trình (chọn người ở S6, lỗi M3-014)

Người trong phòng gồm 3 nguồn: người đặt phòng, thành viên có tài khoản (`room_booking_member`), và người chỉ có tên trong khai báo lưu trú (`residence_declaration`). Chọn người không thuộc danh sách này thì báo **M3-014**.

```sql
SELECT N'Người đặt phòng' AS nguon, a.full_name, gp.guest_profile_id, NULL AS declaration_id
FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
JOIN account a ON a.account_id = gp.account_id
WHERE rb.room_booking_id = @rb
UNION ALL
SELECT N'Thành viên có tài khoản', a.full_name, m.guest_profile_id, NULL
FROM room_booking_member m JOIN guest_profile gp ON gp.guest_profile_id = m.guest_profile_id
JOIN account a ON a.account_id = gp.account_id
WHERE m.room_booking_id = @rb
UNION ALL
SELECT N'Chỉ có tên (khai báo lưu trú)', rd.guest_name, NULL, rd.declaration_id
FROM residence_declaration rd WHERE rd.room_booking_id = @rb;
```

## 7. Ca làm của therapist trong ngày (dữ liệu đầu vào của `findSlots`, lỗi M3-010)

Câu này đúng là `TherapistScheduleDaoImpl.Q_SHIFT`. Một buổi phải nằm **trọn** trong một ca, không thì báo **M3-010**. Ca có `is_available = 0` là therapist nghỉ.

```sql
SELECT ts.therapist_account_id, a.full_name, ts.work_date,
       CONVERT(VARCHAR(5), ts.start_time, 108) AS bat_dau_ca,
       CONVERT(VARCHAR(5), ts.end_time, 108)   AS ket_thuc_ca, ts.is_available
FROM therapist_schedule ts
JOIN account a ON a.account_id = ts.therapist_account_id
WHERE ts.work_date = @date AND a.account_type = N'Staff' AND a.is_active = 1
  AND EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id
              WHERE ar.account_id = a.account_id AND r.role_name = N'Spa Therapist')
ORDER BY ts.start_time, a.full_name;
```

## 8. Lịch đã kín trong ngày và phòng trị liệu (vì sao một khung "Hết chỗ")

Một khung giờ chỉ đặt được khi có **therapist rảnh** (tính thêm 15 phút nghỉ mỗi đầu) **và** có **phòng trị liệu trống**. Phòng đang `Maintenance` không được dùng.

```sql
-- Các buổi đang chiếm therapist / phòng trong ngày
SELECT ss.session_id, a.full_name AS therapist, tr.room_name,
       CONVERT(VARCHAR(5), ss.start_time, 108) AS bat_dau,
       CONVERT(VARCHAR(5), ss.end_time, 108)   AS ket_thuc,
       CONVERT(VARCHAR(5), DATEADD(MINUTE, -15, ss.start_time), 108) AS ban_tu,
       CONVERT(VARCHAR(5), DATEADD(MINUTE,  15, ss.end_time),   108) AS ban_den,
       ss.session_status
FROM spa_session ss
JOIN account a         ON a.account_id = ss.therapist_account_id
JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id
WHERE ss.session_date = @date AND ss.session_status = N'Scheduled'
ORDER BY ss.start_time, therapist;

-- Phòng trị liệu: loại, sức chứa, trạng thái
SELECT treatment_room_id, room_name, room_type, capacity, status FROM treatment_room ORDER BY treatment_room_id;
```

## 9. Giới hạn 3 buổi / người / ngày (M3-024)

Câu này đúng là `Q_DAY_COUNT_G` trong `SpaSessionDaoImpl.countRecipientSessionsOnDate`. Kết quả đạt 3 thì nút Confirm bị ẩn, còn nếu gửi form thì Service báo **M3-024**. Lễ tân đặt hộ không bị giới hạn này.

```sql
SELECT COUNT(*) AS so_buoi_trong_ngay, 3 - COUNT(*) AS con_dat_duoc
FROM spa_session
WHERE recipient_guest_profile_id = @gp AND session_date = @date AND session_status <> N'Cancelled';
```

## 10. Bấm "Confirm booking": xem trước và sau

Chạy câu này **trước** khi bấm, bấm trên web, rồi chạy **lại**. Lần sau sẽ có thêm một dòng `Scheduled` mới (do `INSERT` trong `SpaSessionDaoImpl.insert`) và một dòng `audit_log` "SpaSessionScheduled" được ghi trong **cùng** transaction.

```sql
SELECT TOP 5 ss.session_id, ss.room_booking_id, sv.service_name, ss.session_date,
       CONVERT(VARCHAR(5), ss.start_time, 108) AS bat_dau, CONVERT(VARCHAR(5), ss.end_time, 108) AS ket_thuc,
       a.full_name AS therapist, tr.room_name, ss.session_status, ss.is_extra, ss.payment_mode, ss.charge_amount,
       ss.booked_by_account_id, LEFT(ss.notes, 12) AS notes_ma_hoa
FROM spa_session ss
JOIN spa_service sv    ON sv.spa_service_id = ss.spa_service_id
JOIN account a         ON a.account_id = ss.therapist_account_id
JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id
WHERE ss.room_booking_id = @rb
ORDER BY ss.session_id DESC;

SELECT TOP 5 log_id, account_id, action, entity_affected, [timestamp], LEFT(details, 120) AS details
FROM audit_log
WHERE entity_affected LIKE N'spa_session#%' OR entity_affected LIKE N'folio_line_item#%'
ORDER BY log_id DESC;
```

> Cột `notes` có dạng `v1:…` vì ghi chú được mã hoá trước khi lưu. Trong DB không có ghi chú ở dạng chữ đọc được.

## 11. Buổi trả phí: dòng phí vào folio (BR-07, lỗi M3-011)

Đặt trả phí thì có thêm một dòng `Extra Spa Session` (`source_module = 'M3'`) trong `folio_line_item`. Huỷ buổi trả phí thì có thêm một dòng **âm** cùng số tiền; dòng cũ không bị xoá. Phòng không có folio `Open` thì báo **M3-011**.

```sql
SELECT f.folio_id, f.folio_status, li.line_item_id, li.charge_type, li.description, li.amount, li.charge_date
FROM folio f
JOIN folio_line_item li ON li.folio_id = f.folio_id
WHERE f.room_booking_id = @rb AND li.source_module = N'M3'
ORDER BY li.line_item_id DESC;
```

## 12. Itinerary: buổi hiện ra và nút Reschedule / Cancel (luật 24 giờ, M3-008)

Câu này giống `Q_ROOM` của `findByRoomBooking`: lấy buổi của phòng, bỏ các buổi do khách tự huỷ. Cột `con_doi_huy_duoc` tính đúng như `SpaMapper` + `canChange`: còn `Scheduled` **và** bây giờ vẫn trước mốc (giờ bắt đầu − 24 giờ). Cột này bằng 0 thì Itinerary hiện chữ "đã khoá" thay cho hai nút.

```sql
SELECT ss.session_id, sv.service_name, ss.start_time, ss.session_status,
       DATEADD(HOUR, -24, ss.start_time) AS han_doi_huy,
       CASE WHEN ss.session_status = N'Scheduled' AND SYSDATETIME() < DATEADD(HOUR, -24, ss.start_time)
            THEN 1 ELSE 0 END AS con_doi_huy_duoc
FROM spa_session ss JOIN spa_service sv ON sv.spa_service_id = ss.spa_service_id
WHERE ss.room_booking_id = @rb
  AND (ss.session_status <> N'Cancelled' OR ss.cancelled_by_role IN (N'THERAPIST', N'RECEPTION', N'ADMIN'))
ORDER BY ss.start_time, ss.session_id;
```

## 13. Đổi giờ (POST /spa/schedule/reschedule)

Ghi nhớ `session_id` trước khi đổi, rồi chạy lại câu này sau khi đổi. **Mã buổi giữ nguyên**, chỉ có giờ, therapist và phòng thay đổi. Giá và dòng phí cũng giữ nguyên.

```sql
DECLARE @sid INT = 0;   -- ← điền session_id của buổi định đổi
SELECT session_id, session_date, start_time, end_time, therapist_account_id, treatment_room_id,
       session_status, is_extra, charge_amount
FROM spa_session WHERE session_id = @sid;
```

## 14. Khách huỷ buổi (POST /spa/schedule/cancel, lỗi M3-025)

Huỷ **không xoá** dòng: `session_status` chuyển thành `Cancelled` và ghi người huỷ, vai trò, mã lý do. Lượt tự huỷ của phòng mỗi ngày là `max(2, 1 × số người)`. Câu thứ hai đúng là `Q_GUEST_CANCELS`. Khi hết lượt thì báo **M3-025**.

```sql
-- Buổi đã huỷ của phòng
SELECT session_id, session_status, cancelled_at, cancelled_by_role, cancel_reason_code, cancelled_by_account_id
FROM spa_session WHERE room_booking_id = @rb AND session_status = N'Cancelled'
ORDER BY cancelled_at DESC;

-- Lượt khách tự huỷ hôm nay so với hạn mức
SELECT COUNT(DISTINCT COALESCE(couple_group_id, -session_id)) AS da_tu_huy_hom_nay,
       (SELECT CASE WHEN b.guest_count > 2 THEN b.guest_count ELSE 2 END
        FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
        WHERE rb.room_booking_id = @rb) AS han_muc
FROM spa_session
WHERE room_booking_id = @rb AND session_status = N'Cancelled' AND cancelled_by_role = N'GUEST'
  AND cancelled_at >= CAST(CAST(SYSDATETIME() AS DATE) AS DATETIME2)
  AND cancelled_at <  DATEADD(DAY, 1, CAST(CAST(SYSDATETIME() AS DATE) AS DATETIME2));
```

## 15. Lịch trong ngày của therapist (S8)

Therapist chỉ thấy những buổi có `therapist_account_id` là chính mình. Admin thì thấy toàn bộ spa (bỏ dòng `AND ss.therapist_account_id = @th`).

```sql
SELECT ss.session_id, CONVERT(VARCHAR(5), ss.start_time, 108) AS bat_dau, sv.service_name,
       COALESCE(ga.full_name, rd.guest_name) AS khach, tr.room_name, ss.session_status
FROM spa_session ss
JOIN spa_service sv    ON sv.spa_service_id = ss.spa_service_id
JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id
LEFT JOIN guest_profile gp ON gp.guest_profile_id = ss.recipient_guest_profile_id
LEFT JOIN account ga       ON ga.account_id = gp.account_id
LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id
WHERE ss.session_date = @date AND ss.therapist_account_id = @th
ORDER BY ss.start_time;
```

## 16. Chi tiết buổi: dữ liệu sức khoẻ lấy từ Module 1 (S9, BR-03)

**Câu 1** đúng là `HealthProfileDaoImpl.SQL_HEALTH`. Nó chỉ lấy hồ sơ thể chất (`PHYSICAL_CONDITION`) đã đồng ý, chưa xoá, của **người dùng liệu trình**, và chỉ khi buổi đó đúng là của therapist đang đăng nhập.

**Câu 2** cho xem cả những dòng bị loại, để giải thích vì sao therapist không thấy (dị ứng ăn uống là phần của bếp, hồ sơ chưa đồng ý, hồ sơ đã xoá).

**Câu 3** là nhật ký đọc: mỗi lần mở trang chi tiết thì có thêm một dòng `READ`.

```sql
DECLARE @sid2 INT = 0;   -- ← điền session_id đang xem

-- Câu 1: đúng dữ liệu therapist được thấy
SELECT hp.health_profile_id, hp.condition_name, hp.severity, LEFT(hp.notes_encrypted, 20) AS notes_ma_hoa
FROM spa_session ss
JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id
                        OR hp.declaration_id   = ss.recipient_declaration_id)
WHERE ss.session_id = @sid2 AND ss.therapist_account_id = @th
  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')
  AND hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 1 AND hp.is_deleted = 0;

-- Câu 2: toàn bộ hồ sơ của người dùng liệu trình (kể cả dòng bị loại)
SELECT hp.health_profile_id, hp.data_category, hp.condition_name, hp.consent_given, hp.is_deleted
FROM spa_session ss
JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id
                        OR hp.declaration_id   = ss.recipient_declaration_id)
WHERE ss.session_id = @sid2;

-- Câu 3: nhật ký đọc dữ liệu sức khoẻ
SELECT TOP 5 log_id, account_id, action, entity_affected, [timestamp], LEFT(details, 150) AS details
FROM audit_log WHERE action = N'READ' AND entity_affected = N'health_profile'
ORDER BY log_id DESC;
```

> Nếu `notes_ma_hoa` có dạng `ENC_NOTES_…` thì đó là dữ liệu mẫu chưa được mã hoá thật. Trang vẫn hiện tên bệnh và mức độ, chỉ ẩn phần ghi chú (bản sửa ngày 25/11).

## 17. Therapist đóng buổi: Completed / No-show (M3-009, M3-023)

Câu `UPDATE` thật (`Q_STATUS`) có điều kiện `AND session_status = 'Scheduled'`. Vì vậy nếu hai người cùng bấm thì người sau cập nhật 0 dòng và nhận **M3-009**.

- **No-show** được ghi từ lúc tới giờ bắt đầu.
- **Completed** chỉ được ghi khi đã **quá** 50% thời lượng (**M3-023**).

Câu dưới tính các mốc này để so với nút trên web.

```sql
SELECT session_id, session_status, start_time, end_time,
       DATEADD(SECOND, DATEDIFF(SECOND, start_time, end_time) / 2, start_time) AS completed_sau_moc,
       SYSDATETIME() AS bay_gio,
       outcome_source, outcome_by_account_id, outcome_recorded_at, completed_at
FROM spa_session WHERE session_id = @sid2;
```

## 18. Lễ tân: tìm phòng và buổi quá giờ chưa đóng (S10, BR-02)

Câu 1 liệt kê các phòng đang ở để lễ tân tìm. Câu 2 lấy những buổi **đã qua giờ kết thúc mà vẫn `Scheduled`**. Những buổi này chặn check-out (BR-02), nên màn lễ tân nhắc đóng chúng. Lễ tân chỉ đóng được buổi đã qua giờ kết thúc (**M3-021**).

```sql
-- Phòng đang ở (tìm theo tên khách / số villa)
DECLARE @kw NVARCHAR(100) = N'';   -- ← từ khoá, để trống = tất cả
SELECT rb.room_booking_id, rb.assigned_villa_number AS villa, a.full_name AS nguoi_dat, b.check_in_date, b.check_out_date
FROM room_booking rb
JOIN booking b ON b.booking_id = rb.booking_id
JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
JOIN account a ON a.account_id = gp.account_id
WHERE rb.status = N'Checked-In'
  AND (@kw = N'' OR a.full_name LIKE N'%' + @kw + N'%' OR rb.assigned_villa_number LIKE N'%' + @kw + N'%');

-- Buổi quá giờ chưa đóng (toàn spa)
SELECT ss.session_id, ss.room_booking_id, sv.service_name, ss.start_time, ss.end_time, ss.session_status
FROM spa_session ss JOIN spa_service sv ON sv.spa_service_id = ss.spa_service_id
WHERE ss.session_status = N'Scheduled' AND ss.end_time < SYSDATETIME()
ORDER BY ss.end_time;
```

## 19. Lễ tân huỷ / đổi therapist / đóng buổi (S11)

Chạy câu này trước và sau mỗi thao tác của lễ tân, so các cột tương ứng:

- **Huỷ:** `cancelled_by_role = RECEPTION` (Admin làm ở màn lễ tân thì là `ADMIN`), có `cancel_reason_code`. Huỷ chỉ được làm trước giờ bắt đầu (**M3-009**).
- **Đổi therapist:** chỉ cột `therapist_account_id` đổi; giờ và phòng giữ nguyên. Câu `Q_REASSIGN` có điều kiện "buổi còn `Scheduled` và vẫn là therapist cũ".
- **Đóng buổi:** `outcome_source = RECEPTION`.

```sql
SELECT session_id, session_status, therapist_account_id, start_time, treatment_room_id,
       cancelled_by_role, cancel_reason_code, cancel_reason_text, outcome_source, outcome_by_account_id
FROM spa_session WHERE room_booking_id = @rb
ORDER BY session_id DESC;
```

## 20. Demo nhanh các lỗi

| Lỗi | Cách tạo trên web | Câu SQL để giải thích |
|---|---|---|
| **M3-002** chưa check-in | Đăng nhập khách có booking `Confirmed` nhưng chưa nhận phòng | Mục 3 không ra dòng nào |
| **M3-019** nhiều phòng | Khách có 2 phòng Checked-In | Mục 3 ra từ 2 dòng |
| **M3-005 / M3-006** hết buổi trong gói | Đặt hết buổi trong gói rồi đặt thêm ở chế độ trong gói | Mục 5: số đã dùng bằng hạn mức |
| **M3-007** giờ vừa bị đặt | Mở 2 trình duyệt, cùng chọn một khung, bấm Confirm lần lượt | Mục 8: khung đó đã có buổi `Scheduled` |
| **M3-008** quá hạn đổi / huỷ | Buổi còn dưới 24 giờ | Mục 12: `con_doi_huy_duoc = 0` |
| **M3-024** quá 3 buổi / ngày | Đặt buổi thứ 4 cho cùng một người trong ngày | Mục 9: `con_dat_duoc = 0` |
| **M3-025** hết lượt tự huỷ | Huỷ liên tiếp trong ngày | Mục 14: `da_tu_huy_hom_nay >= han_muc` |
| **M3-003** xem buổi của người khác | Therapist sửa `?id=` trên URL sang buổi người khác | Mục 15: buổi không có `therapist_account_id = @th` |

> Không cần sửa DB để demo lỗi. Nếu lỡ thử nghiệm làm bẩn dữ liệu thì nạp lại theo đúng thứ tự: chạy `resort.sql`, rồi `resort_demo_data_2026-11-16.sql`, rồi khối **SYNC [S23]** trong `resort.sql`.
