-- MODULE 5: SQL tra cuu theo luong demo UC21-UC25.
-- Doi @BookingId, @ReportYear, @ReportMonth truoc khi chay.
-- Chi doc du lieu. Thanh toan, checkout va gui review thuc hien tren website.
-- Nguon: resort.sql, CheckoutDaoImpl, AnalyticsDaoImpl, AnalyticsServiceImpl.
USE [TheGrandHaven];
GO
SET NOCOUNT ON;

DECLARE @BookingId INT = 2;
DECLARE @ReportYear INT = 2026;
DECLARE @ReportMonth INT = 11;
DECLARE @StartDate DATE = DATEFROMPARTS(@ReportYear, @ReportMonth, 1);
DECLARE @EndDate DATE = DATEADD(MONTH, 1, @StartDate);

-- 01. TIM MA PHONG DAT VA FOLIO TU BOOKING.
-- Website checkout nhap room_booking_id, khong mac dinh bang booking_id.
SELECT b.booking_id, rb.room_booking_id, f.folio_id,
       rb.assigned_villa_number, b.booking_status,
       rb.status AS room_booking_status, f.folio_status,
       rb.check_in_actual, rb.check_out_actual
FROM booking b
JOIN room_booking rb ON rb.booking_id = b.booking_id
LEFT JOIN folio f ON f.room_booking_id = rb.room_booking_id
WHERE b.booking_id = @BookingId
ORDER BY rb.room_booking_id;

-- 02. UC21: CHI TIET CAC DONG PHI.
SELECT rb.room_booking_id, f.folio_id, li.line_item_id,
       li.source_module, li.charge_type, li.description,
       li.amount, li.charge_date
FROM room_booking rb
JOIN folio f ON f.room_booking_id = rb.room_booking_id
JOIN folio_line_item li ON li.folio_id = f.folio_id
WHERE rb.booking_id = @BookingId
ORDER BY rb.room_booking_id, li.charge_date, li.line_item_id;

-- 03. UC21: TONG HOA DON DA LUU.
-- Day la snapshot; tai lai/tao hoa don tren website de he thong tinh lai.
SELECT rb.room_booking_id, f.folio_id, f.folio_status,
       f.total_package_cost, f.total_extra_spa, f.total_extra_fb,
       f.total_minibar, f.total_laundry, f.booking_paid, f.balance_due
FROM room_booking rb
JOIN folio f ON f.room_booking_id = rb.room_booking_id
WHERE rb.booking_id = @BookingId;

-- 04. KIEM TRA SPA VA THERAPIST KHI HOA DON/ CHECKOUT BI VUONG.
-- is_extra=1: ngoai goi. payment_mode=ROOM: tinh vao phong.
-- Xem dong phi o muc 02 de doi chieu khoan phi da duoc ghi nhan.
SELECT s.room_booking_id, s.session_id, ss.service_name,
       a.account_id AS therapist_account_id, a.full_name AS therapist_name,
       s.session_date, s.start_time, s.end_time, s.session_status,
       s.is_extra, s.payment_mode, s.charge_amount, s.completed_at
FROM spa_session s
JOIN room_booking rb ON rb.room_booking_id = s.room_booking_id
JOIN spa_service ss ON ss.spa_service_id = s.spa_service_id
JOIN account a ON a.account_id = s.therapist_account_id
WHERE rb.booking_id = @BookingId
ORDER BY s.session_date, s.start_time;

-- 05. KIEM TRA F&B: BUA TRONG GOI VA DON GOI THEM.
SELECT d.room_booking_id, d.meal_order_id, d.order_date,
       d.meal_time, d.order_status, d.is_package_included
FROM daily_meal_order d
JOIN room_booking rb ON rb.room_booking_id = d.room_booking_id
WHERE rb.booking_id = @BookingId
ORDER BY d.order_date, d.meal_order_id;

SELECT e.room_booking_id, e.extra_fb_order_id, e.order_date,
       e.order_status, e.payment_mode, e.total_amount
FROM extra_fb_order e
JOIN room_booking rb ON rb.room_booking_id = e.room_booking_id
WHERE rb.booking_id = @BookingId
ORDER BY e.order_date, e.extra_fb_order_id;

-- 06. UC22: DOI CHIEU TIEN PHONG TU MODULE 2 VA THANH TOAN TAI FOLIO.
-- Hai bang co muc dich khac nhau; khong cong tat ca hai bang mot cach truc tiep.
SELECT booking_payment_id, booking_id, payment_option, payment_method,
       amount, payment_status, transaction_ref, paid_at
FROM booking_payment
WHERE booking_id = @BookingId
ORDER BY booking_payment_id;

SELECT rb.room_booking_id, p.payment_id, p.folio_id,
       p.payment_type, p.payment_method, p.amount,
       p.payment_status, p.gateway_ref, p.paid_at
FROM payment p
JOIN folio f ON f.folio_id = p.folio_id
JOIN room_booking rb ON rb.room_booking_id = f.room_booking_id
WHERE rb.booking_id = @BookingId
ORDER BY p.payment_id;

-- 07. UC22: GIAO DICH QUYET TOAN DANG CHO, CO THE CHAN THANH TOAN LAN HAI.
SELECT rb.room_booking_id, p.payment_id, p.payment_method,
       p.amount, p.payment_status, p.gateway_ref
FROM payment p
JOIN folio f ON f.folio_id = p.folio_id
JOIN room_booking rb ON rb.room_booking_id = f.room_booking_id
WHERE rb.booking_id = @BookingId
  AND p.payment_type = N'Final Settlement'
  AND p.payment_status IN (N'Pending', N'Pending Reconciliation');

-- 08. UC22: KET QUA SAU KHI QUYET TOAN TREN WEBSITE.
-- Doi chieu Checked-Out / Paid va trang thai villa hien tai.
-- Villa co the da duoc don/giao khach moi neu tra cuu muon hon thoi diem checkout.
SELECT b.booking_id, b.booking_status, rb.room_booking_id,
       rb.status AS room_booking_status, rb.check_out_actual,
       f.folio_status, f.balance_due, v.villa_number,
       v.front_desk_status, v.housekeeping_status
FROM booking b
JOIN room_booking rb ON rb.booking_id = b.booking_id
LEFT JOIN folio f ON f.room_booking_id = rb.room_booking_id
LEFT JOIN villa v ON v.villa_id = rb.villa_id
WHERE b.booking_id = @BookingId;

SELECT ct.task_id, v.villa_number, ct.task_type, ct.priority,
       ct.status, ct.assigned_account_id, ct.assigned_at, ct.completed_at
FROM cleaning_task ct
JOIN villa v ON v.villa_id = ct.villa_id
WHERE EXISTS (
    SELECT 1 FROM room_booking rb
    WHERE rb.booking_id = @BookingId AND rb.villa_id = ct.villa_id
)
ORDER BY ct.task_id DESC;

-- 09. UC23: KIEM TRA REVIEW SAU KHI GUEST GUI TREN WEBSITE.
SELECT review_id, booking_id, guest_profile_id,
       star_rating, review_text, submitted_at
FROM review
WHERE booking_id = @BookingId;

-- 10. UC24: DOANH THU THANG (SNAPSHOT FOLIO PAID, LOC NGAY CHECKOUT THUC TE).
-- Cung nguon va dieu kien voi AnalyticsDaoImpl.findRevenue.
SELECT COALESCE(SUM(COALESCE(f.total_package_cost, 0)), 0) AS package_revenue,
       COALESCE(SUM(COALESCE(f.total_extra_spa, 0)), 0) AS spa_revenue,
       COALESCE(SUM(COALESCE(f.total_extra_fb, 0)), 0) AS fb_revenue,
       COALESCE(SUM(COALESCE(f.total_minibar, 0)), 0) AS minibar_revenue,
       COALESCE(SUM(COALESCE(f.total_laundry, 0)), 0) AS laundry_revenue,
       COALESCE(SUM(COALESCE(f.total_package_cost, 0)
                   + COALESCE(f.total_extra_spa, 0) + COALESCE(f.total_extra_fb, 0)
                   + COALESCE(f.total_minibar, 0) + COALESCE(f.total_laundry, 0)), 0)
           AS total_revenue
FROM folio f
JOIN room_booking rb ON rb.room_booking_id = f.room_booking_id
WHERE f.folio_status = N'Paid'
  AND rb.check_out_actual >= @StartDate AND rb.check_out_actual < @EndDate;

-- 11. UC25: CONG SUAT VILLA THEO DEM, LOAI DEM OOO BAO TRI.
-- Checkout cung ngay checkin tinh 0 dem theo code hien tai.
;WITH days AS (
    SELECT @StartDate AS d
    UNION ALL
    SELECT DATEADD(DAY, 1, d) FROM days WHERE DATEADD(DAY, 1, d) < @EndDate
), metrics AS (
    SELECT v.villa_id, v.villa_number,
           SUM(CASE WHEN o.ooo = 0 AND stay.occupied = 1 THEN 1 ELSE 0 END) AS occupied_nights,
           SUM(CASE WHEN o.ooo = 0 THEN 1 ELSE 0 END) AS available_nights
    FROM villa v
    CROSS JOIN days
    CROSS APPLY (
        SELECT CASE WHEN EXISTS (
            SELECT 1 FROM maintenance_report m
            WHERE m.villa_id = v.villa_id AND m.impact_level = N'OOO'
              AND m.reported_at < DATEADD(DAY, 1, days.d)
              AND (m.resolved_at IS NULL OR m.resolved_at > days.d)
        ) THEN 1 ELSE 0 END AS ooo
    ) o
    CROSS APPLY (
        SELECT CASE WHEN EXISTS (
            SELECT 1 FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE rb.villa_id = v.villa_id
              AND rb.status IN (N'Checked-In', N'Checked-Out')
              AND CAST(COALESCE(rb.check_in_actual, CAST(b.check_in_date AS DATETIME2)) AS DATE) <= days.d
              AND CAST(COALESCE(rb.check_out_actual,
                  CASE WHEN rb.status = N'Checked-In' THEN SYSDATETIME()
                       ELSE CAST(b.check_out_date AS DATETIME2) END) AS DATE) > days.d
        ) THEN 1 ELSE 0 END AS occupied
    ) stay
    GROUP BY v.villa_id, v.villa_number
)
SELECT villa_id, villa_number, occupied_nights, available_nights,
       CAST(COALESCE(100.0 * occupied_nights / NULLIF(available_nights, 0), 0) AS DECIMAL(18,2))
           AS occupancy_percent,
       CAST(COALESCE(100.0 * SUM(occupied_nights) OVER ()
           / NULLIF(SUM(available_nights) OVER (), 0), 0) AS DECIMAL(18,2)) AS overall_occupancy_percent
FROM metrics
ORDER BY villa_number
OPTION (MAXRECURSION 31);

-- 12. UC25: CONG SUAT THERAPIST = PHUT CA COMPLETED / PHUT LICH KHA DUNG * 100.
SELECT a.account_id AS therapist_account_id, a.full_name,
       COALESCE(s.sessions, 0) AS completed_sessions,
       COALESCE(s.minutes, 0) AS completed_minutes,
       COALESCE(t.minutes, 0) AS available_minutes,
       CAST(CASE WHEN COALESCE(t.minutes, 0) <= 0 THEN 0
                 ELSE 100.0 * COALESCE(s.minutes, 0) / t.minutes END AS DECIMAL(18,2)) AS utilization_percent
FROM account a
OUTER APPLY (
    SELECT SUM(DATEDIFF(MINUTE, start_time, end_time)) AS minutes, COUNT(*) AS sessions
    FROM spa_session
    WHERE therapist_account_id = a.account_id AND session_status = N'Completed'
      AND session_date >= @StartDate AND session_date < @EndDate
) s
OUTER APPLY (
    SELECT SUM(DATEDIFF(MINUTE, start_time, end_time)) AS minutes
    FROM therapist_schedule
    WHERE therapist_account_id = a.account_id AND is_available = 1
      AND work_date >= @StartDate AND work_date < @EndDate
) t
WHERE EXISTS (
    SELECT 1 FROM account_role ar
    JOIN [role] r ON r.role_id = ar.role_id
    WHERE ar.account_id = a.account_id AND r.role_name = N'Spa Therapist'
)
ORDER BY a.full_name;
