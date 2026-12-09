# Module 4 – Xem dữ liệu bằng SSMS (từng đoạn)

Dùng để kiểm tra dữ liệu Module 4 (Dietary F&B) trong database `TheGrandHaven` khi test hoặc bảo vệ.

## Cách dùng

1. Mở SSMS, chọn database **TheGrandHaven** ở ô chọn database trên thanh công cụ (hoặc chạy `USE TheGrandHaven;` trước).
2. Chép **một khối** `sql` bên dưới vào cửa sổ Query rồi bấm **F5**. Mỗi khối tự khai báo `@ngay` và `@top` nên chạy riêng được.
3. Muốn chạy nhiều khối cùng lúc thì chép các khối vào một cửa sổ và **thêm dòng `GO` giữa các khối**. Nếu thiếu `GO`, SSMS báo lỗi `The variable name '@ngay' has already been declared`.
4. Đổi `@ngay = '2026-11-15'` để chỉ xem một ngày; đổi `@top` để giới hạn số dòng (mặc định 30, dòng mới nhất ở trên).
5. Bảng 1 đến 6 trống nghĩa là chưa có ai đặt bữa hoặc gọi thêm trên web, không phải lỗi. Muốn có dữ liệu: đăng nhập `lily@guest.com`, đặt bữa, rồi chạy lại.

> Nên chạy khối **0a** trước. Nó luôn có dòng và cho biết bảng nào đang trống.

## Các khối

### 0a. Tổng quan: mỗi bảng Module 4 đang có bao nhiêu dòng

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT N'0a. Tổng quan số dòng' AS [Bảng], t.ten AS [Bảng dữ liệu], t.so_dong AS [Số dòng],
       CASE WHEN t.so_dong = 0 THEN N'TRỐNG: chưa có dữ liệu' ELSE N'Có dữ liệu' END AS [Ghi chú]
FROM (
    SELECT 1 AS thu_tu, N'menu_item (thực đơn)' AS ten, COUNT(*) AS so_dong FROM menu_item
    UNION ALL SELECT 2, N'room_booking đang Checked-In (có thể đặt bữa)', COUNT(*) FROM room_booking WHERE status = N'Checked-In'
    UNION ALL SELECT 3, N'daily_meal_order (đơn bữa theo gói)', COUNT(*) FROM daily_meal_order
    UNION ALL SELECT 4, N'meal_order_item', COUNT(*) FROM meal_order_item
    UNION ALL SELECT 5, N'extra_fb_order (đơn gọi thêm)', COUNT(*) FROM extra_fb_order
    UNION ALL SELECT 6, N'extra_fb_order_item', COUNT(*) FROM extra_fb_order_item
    UNION ALL SELECT 7, N'folio_line_item của Module 4', COUNT(*) FROM folio_line_item WHERE source_module = N'M4'
) t
ORDER BY t.thu_tu;
GO
```

### 0b. Lưu trú đang Checked-In: khách chỉ đặt bữa được khi có dòng ở đây

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'0b. Lưu trú Checked-In'   AS [Bảng],
    rb.room_booking_id          AS [Room booking],
    rb.assigned_villa_number    AS [Villa],
    rb.status                   AS [Trạng thái],
    rb.check_in_actual          AS [Check-in thực tế]
FROM room_booking rb
WHERE rb.status = N'Checked-In'
ORDER BY rb.room_booking_id DESC;
GO
```

### 1. Đơn bữa theo gói (daily_meal_order)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'1. Đơn bữa theo gói'                           AS [Bảng],
    CONCAT('MO-', o.meal_order_id)                   AS [Mã đơn],
    o.order_date                                     AS [Ngày phục vụ],
    o.meal_time                                      AS [Bữa],
    o.order_status                                   AS [Trạng thái],
    rb.assigned_villa_number                         AS [Villa],
    a.full_name                                      AS [Khách đặt],
    (SELECT SUM(i.quantity) FROM meal_order_item i
      WHERE i.meal_order_id = o.meal_order_id)       AS [Tổng suất],
    o.is_package_included                            AS [Trong gói],
    o.ordered_at                                     AS [Lúc đặt],
    o.special_instructions                           AS [Ghi chú]
FROM daily_meal_order o
LEFT JOIN room_booking  rb ON rb.room_booking_id  = o.room_booking_id
LEFT JOIN guest_profile gp ON gp.guest_profile_id = o.ordered_by_guest_profile_id
LEFT JOIN account       a  ON a.account_id        = gp.account_id
WHERE (@ngay IS NULL OR o.order_date = @ngay)
ORDER BY o.meal_order_id DESC;
GO
```

### 2. Món trong từng đơn bữa (meal_order_item + menu_item)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'2. Món của đơn bữa'                            AS [Bảng],
    CONCAT('MO-', i.meal_order_id)                   AS [Mã đơn],
    o.order_date                                     AS [Ngày phục vụ],
    o.meal_time                                      AS [Bữa],
    m.item_name                                      AS [Món],
    i.quantity                                       AS [Số suất],
    i.item_price_at_order                            AS [Giá lúc đặt],
    m.allergens                                      AS [Chứa chất dị ứng]
FROM meal_order_item i
JOIN daily_meal_order o ON o.meal_order_id = i.meal_order_id
LEFT JOIN menu_item   m ON m.menu_item_id  = i.menu_item_id
WHERE (@ngay IS NULL OR o.order_date = @ngay)
ORDER BY i.order_item_id DESC;
GO
```

### 3. Đơn gọi thêm (extra_fb_order)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'3. Đơn gọi thêm'                               AS [Bảng],
    CONCAT('EX-', e.extra_fb_order_id)               AS [Mã đơn],
    e.order_date                                     AS [Ngày phục vụ],
    e.order_time                                     AS [Giờ phục vụ],
    e.order_status                                   AS [Trạng thái],
    rb.assigned_villa_number                         AS [Villa],
    a.full_name                                      AS [Khách đặt],
    e.total_amount                                   AS [Tổng tiền],
    e.payment_mode                                   AS [Cách trả tiền]
FROM extra_fb_order e
LEFT JOIN room_booking  rb ON rb.room_booking_id  = e.room_booking_id
LEFT JOIN guest_profile gp ON gp.guest_profile_id = e.ordered_by_guest_profile_id
LEFT JOIN account       a  ON a.account_id        = gp.account_id
WHERE (@ngay IS NULL OR e.order_date = @ngay)
ORDER BY e.extra_fb_order_id DESC;
GO
```

### 4. Món trong từng đơn gọi thêm (extra_fb_order_item + menu_item)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'4. Món của đơn gọi thêm'                       AS [Bảng],
    CONCAT('EX-', x.extra_fb_order_id)               AS [Mã đơn],
    m.item_name                                      AS [Món],
    x.quantity                                       AS [Số lượng],
    x.item_price_at_order                            AS [Giá lúc đặt],
    x.quantity * x.item_price_at_order               AS [Thành tiền]
FROM extra_fb_order_item x
JOIN extra_fb_order e ON e.extra_fb_order_id = x.extra_fb_order_id
LEFT JOIN menu_item m ON m.menu_item_id      = x.menu_item_id
WHERE (@ngay IS NULL OR e.order_date = @ngay)
ORDER BY x.extra_fb_item_id DESC;
GO
```

### 5. Phí Module 4 đã ghi vào folio (Module 5 dùng khi check-out)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'5. Phí M4 trong folio'                         AS [Bảng],
    li.line_item_id                                  AS [Mã dòng phí],
    li.folio_id                                      AS [Folio],
    f.room_booking_id                                AS [Room booking],
    li.charge_type                                   AS [Loại phí],
    li.description                                   AS [Mô tả],
    li.amount                                        AS [Số tiền],
    li.charge_date                                   AS [Lúc ghi]
FROM folio_line_item li
LEFT JOIN folio f ON f.folio_id = li.folio_id
WHERE li.source_module = N'M4'
  AND (@ngay IS NULL OR CAST(li.charge_date AS DATE) = @ngay)
ORDER BY li.line_item_id DESC;
GO
```

### 6. Nhật ký thao tác của Module 4 (audit_log)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT TOP (@top)
    N'6. Audit Module 4'                             AS [Bảng],
    l.log_id                                         AS [Mã log],
    l.[timestamp]                                    AS [Thời điểm],
    a.full_name                                      AS [Người thao tác],
    l.action                                         AS [Hành động],
    l.entity_affected                                AS [Đối tượng],
    l.details                                        AS [Chi tiết (JSON)]
FROM audit_log l
LEFT JOIN account a ON a.account_id = l.account_id
WHERE (l.entity_affected LIKE N'daily_meal_order#%'
    OR l.entity_affected LIKE N'extra_fb_order#%'
    OR l.entity_affected LIKE N'folio_line_item#%')
  AND (@ngay IS NULL OR CAST(l.[timestamp] AS DATE) = @ngay)
ORDER BY l.log_id DESC;
GO
```

### 7. Thực đơn (menu_item)

```sql
DECLARE @ngay DATE = NULL;   -- vd: '2026-11-15'
DECLARE @top  INT  = 30;

SELECT
    N'7. Thực đơn'                                   AS [Bảng],
    m.menu_item_id                                   AS [Mã món],
    m.meal_type                                      AS [Loại bữa],
    m.category                                       AS [Nhóm],
    m.item_name                                      AS [Món],
    m.price                                          AS [Giá],
    m.allergens                                      AS [Chứa chất dị ứng],
    m.dietary_tags                                   AS [Nhãn chế độ ăn],
    m.is_available                                   AS [Đang bán]
FROM menu_item m
ORDER BY m.meal_type, m.category, m.item_name;
GO
```

