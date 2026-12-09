-- =====================================================================================================
-- THE GRAND HAVEN — DỮ LIỆU DEMO CHO NGÀY BẢO VỆ 16/11/2026
-- File: 03-Design/Database/resort_demo_data_2026-11-16.sql
--
-- CÁCH DÙNG
--   1. Chạy resort.sql trước (tạo schema + dữ liệu nền; resort.sql DROP & tạo lại database, không có booking nào).
--   2. Chạy file này (bắt buộc có -I và -b):
--        sqlcmd -S localhost,1433 -U sa -P "<password>" -I -b -f 65001 -i resort_demo_data_2026-11-16.sql
--   Chạy lại = chạy lại resort.sql rồi chạy file này. File TỪ CHỐI chạy khi bảng booking đã có dữ liệu
--   (tránh trộn với dữ liệu người dùng tự tạo) và chạy trong MỘT transaction: lỗi ở đâu thì rollback toàn bộ.
--
-- NGÀY DEMO = 16/11/2026 (thứ Hai). Dữ liệu dùng ngày CỐ ĐỊNH, không tính theo ngày chạy script. Ứng dụng lấy
-- "hôm nay" từ đồng hồ máy (LocalDate.now()): để các màn hình Check-in / Check-out khớp, hãy demo vào đúng ngày 16/11
-- (hoặc đặt giờ máy về 16/11/2026) — check-in chỉ cho phép đúng ngày đến (M2-016).
--
-- NỘI DUNG (tổng 32 booking: 6 + 8 + 5 + 7 + 4 + 1 + 1)
--   H1–H6  Đã check-out (11/11–15/11)  : lịch sử, review, folio Paid; H5 / H6 vừa trả phòng, villa còn Dirty + cleaning_task
--   I1–I8  ĐANG Ở, lưu trú qua 16/11  : Checked-In, folio Open, đã dùng spa / F&B / minibar / giặt ủi
--   D1–D5  CHECK-OUT HÔM NAY 16/11    : Checked-In, check_out_date = 16/11, folio Open có phí phát sinh
--                                        D1 thanh toán nợ còn lại | D2 có khoản Point of Use | D3 BỊ CHẶN bởi buổi spa
--                                        'Scheduled' lúc 14:00 (BR-02) | D4 không phát sinh gì, số dư 0 | D5 folio lớn
--   A1–A7  CHECK-IN HÔM NAY 16/11     : Confirmed, đã cọc / đã trả đủ, chưa gán villa (A1 A4 A5 chưa khai báo lưu trú;
--                                        A3 thiếu 1 khai báo; A2 A6 sẵn sàng; A7 còn số dư phải thu tại quầy)
--   F1–F4  Booking tương lai (17/11–25/11) | X1 Cancelled (giữ cọc) | X2 No-Show (11/14)
--
-- SPA (M3):  ~60 buổi: Completed / Scheduled hôm nay và ngày mai / No-Show / Cancelled (khách huỷ, lễ tân huỷ) / lễ tân đóng buổi;
--            buổi trong gói (is_extra = 0) và buổi mua thêm tính vào phòng (M3); phòng Lavender Room đang Maintenance;
--            therapist id 12 và 20 nghỉ 16/11, id 25 nghỉ 17/11 (is_available = 0). Therapist / phòng đã xếp sẵn không trùng giờ.
-- F&B (M4):  bữa trong gói đủ trạng thái (Delivered / Ready for Delivery / Ordered / Returned / Cancelled) + 22 đơn gọi thêm
--            (ROOM và PAY_AT_USE; Ordered, Preparing, Ready, Delivered, Cancelled, Returned, Pending Payment) cho bảng bếp 16/11.
-- HOUSEKEEPING (M6): task Departure / Stayover / Post-Maintenance / Spa Room Reset (Pending, In Progress, Completed), 5 báo cáo
--            bảo trì (V-208 OOO, V-110 OOS, V-203 khoá hoãn vì có khách, 2 đã Resolved), minibar & giặt ủi (Processing / Delivered).
--
-- TÀI KHOẢN: mật khẩu khách mới được SAO CHÉP từ lily@guest.com. resort.sql đặt mật khẩu mọi tài khoản là 'Staff@123'
--   (xem dòng UPDATE account SET password_hash cuối resort.sql) nên khách demo đăng nhập bằng email + Staff@123.
--   Nhân viên: robert@staff.com (lễ tân), elena@staff.com (housekeeper), sarah@staff.com / mai@staff.com... (therapist),
--   marco@staff.com (chef), nina@staff.com (F&B staff), admin@staff.com (admin) — cùng mật khẩu Staff@123.
--
-- CẬP NHẬT 25/11/2026 (bảo vệ vòng 2) — GIA HẠN TÀI KHOẢN DEMO lily@guest.com (booking I1, gói FS-02, villa V-104):
--   * Check-out 18/11 -> 29/11/2026 (vẫn Checked-In). Tổng tiền, cọc / số dư, folio, quyền lợi spa trong gói
--     (1 buổi / người / đêm) đều tự tính lại theo số đêm mới — không cần sửa tay.
--   * Buổi spa ngày 16/11 (S10–S12) đã qua -> Completed; S56 / S57 dời 17/11 10:00 -> 28/11 18:00 (còn > 24h,
--     demo được Đổi giờ / Huỷ). 18:00 nằm trong ca 17:00–22:00 của therapist 30 và 9 ngày 28/11.
--   * Mục đã qua ngày của I1 được đóng: bữa sáng 17/11 (ML003) và đơn gọi thêm XF15 -> Delivered, giặt ủi LD02 -> Delivered.
--   Các booking khác giữ nguyên ngày 16/11.
--
-- LƯU Ý DỮ LIỆU NHẠY CẢM (BR-04/05/06): cột mã hoá (guest_profile.id_data_encrypted, residence_declaration.
--   id_number_encrypted, health_profile.notes_encrypted) dùng chuỗi giữ chỗ 'ENC_...' giống dữ liệu mẫu của resort.sql,
--   KHÔNG phải bản mã thật: ứng dụng hiển thị số giấy tờ dạng '••••' và không giải mã được. Số giấy tờ trong khai báo
--   lưu trú vì vậy không có id_number_hash (cho phép NULL).
-- =====================================================================================================

USE TheGrandHaven;
GO
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
GO

-- Từ chối chạy khi đã có booking (không trộn với dữ liệu người dùng).
IF EXISTS (SELECT 1 FROM dbo.booking)
BEGIN
    RAISERROR(N'Demo data aborted: table booking is not empty. Run resort.sql first (it recreates the database), then this file.', 16, 1);
    SET NOEXEC ON;
END;
GO

SET XACT_ABORT ON;
BEGIN TRANSACTION;


-- ============================================================================================================
-- 1. TÀI KHOẢN KHÁCH + HỒ SƠ KHÁCH (mật khẩu sao chép từ lily@guest.com)
-- ============================================================================================================
CREATE TABLE #new_guest (full_name NVARCHAR(150), email NVARCHAR(255), phone NVARCHAR(30), created_at DATETIME2);
INSERT INTO #new_guest (full_name, email, phone, created_at) VALUES
(N'Ngô Phương Nam', N'nam.ngo@guest.com', N'0912000001', '2026-10-01 09:00:00'),
(N'Lý Thị Hương', N'huong.ly@guest.com', N'0912000002', '2026-10-02 09:07:00'),
(N'Emma Wilson', N'emma.wilson@guest.com', N'0912000003', '2026-10-03 09:14:00'),
(N'Kenji Tanaka', N'kenji.tanaka@guest.com', N'0912000004', '2026-10-04 09:21:00'),
(N'Lê Thị Thu Hà', N'thu.le@guest.com', N'0912000005', '2026-10-05 09:28:00'),
(N'Trần Quang Minh', N'minh.tran@guest.com', N'0912000006', '2026-10-06 09:35:00'),
(N'Phạm Văn Hùng', N'hung.pham@guest.com', N'0912000007', '2026-10-07 09:42:00'),
(N'Võ Ngọc Lan', N'lan.vo@guest.com', N'0912000008', '2026-10-08 09:49:00'),
(N'Đỗ Minh Đức', N'duc.do@guest.com', N'0912000009', '2026-10-09 09:56:00'),
(N'James Carter', N'james.carter@guest.com', N'0912000010', '2026-10-10 09:03:00'),
(N'Sophie Martin', N'sophie.martin@guest.com', N'0912000011', '2026-10-11 09:10:00'),
(N'Bùi Thanh Mai', N'mai.bui@guest.com', N'0912000012', '2026-10-12 09:17:00'),
(N'Đặng Quốc Khánh', N'khanh.dang@guest.com', N'0912000013', '2026-10-13 09:24:00'),
(N'Hoàng Thu Trang', N'trang.hoang@guest.com', N'0912000014', '2026-10-14 09:31:00'),
(N'Phan Thanh Tùng', N'tung.phan@guest.com', N'0912000015', '2026-10-15 09:38:00'),
(N'Nguyễn Diễm Quỳnh', N'quynh.nguyen@guest.com', N'0912000016', '2026-10-16 09:45:00'),
(N'Trương Gia Bình', N'binh.truong@guest.com', N'0912000017', '2026-10-17 09:52:00'),
(N'Vũ Hoàng Anh', N'anh.vu@guest.com', N'0912000018', '2026-10-18 09:59:00'),
(N'Đinh Thị Hoa', N'hoa.dinh@guest.com', N'0912000019', '2026-10-19 09:06:00'),
(N'Trịnh Văn Long', N'long.trinh@guest.com', N'0912000020', '2026-10-20 09:13:00'),
(N'Lương Thế Vinh', N'vinh.luong@guest.com', N'0912000021', '2026-10-21 09:20:00'),
(N'Michael Brown', N'michael.brown@guest.com', N'0912000022', '2026-10-22 09:27:00'),
(N'Dương Bảo Ngọc', N'ngoc.duong@guest.com', N'0912000023', '2026-10-23 09:34:00'),
(N'Cao Minh Tuấn', N'tuan.cao@guest.com', N'0912000024', '2026-10-24 09:41:00'),
(N'Lâm Thanh Sơn', N'son.lam@guest.com', N'0912000025', '2026-10-25 09:48:00');

INSERT INTO dbo.account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at, updated_at)
SELECT g.full_name, g.email, l.password_hash, g.phone, N'Guest', 1, 1, g.created_at, NULL
FROM #new_guest g
CROSS JOIN (SELECT password_hash FROM dbo.account WHERE email = N'lily@guest.com') l;

INSERT INTO dbo.account_role (account_id, role_id)
SELECT a.account_id, r.role_id
FROM #new_guest g
JOIN dbo.account a ON a.email = g.email
JOIN dbo.role r ON r.role_name = N'Guest';

CREATE TABLE #new_profile (email NVARCHAR(255), date_of_birth DATE, gender NVARCHAR(30), nationality NVARCHAR(100),
                           id_number NVARCHAR(100), id_type NVARCHAR(30), id_data_encrypted NVARCHAR(MAX), loyalty_points INT);
INSERT INTO #new_profile (email, date_of_birth, gender, nationality, id_number, id_type, id_data_encrypted, loyalty_points) VALUES
(N'nam.ngo@guest.com', '1987-02-11', N'Male', N'Vietnamese', N'079099100137', N'CCCD', N'ENC_DATA_NAM_NGO', 80),
(N'huong.ly@guest.com', '1990-07-23', N'Female', N'Vietnamese', N'079099100274', N'CCCD', N'ENC_DATA_HUONG_LY', 60),
(N'emma.wilson@guest.com', '1984-04-02', N'Female', N'British', N'P40002733', N'Passport', N'ENC_DATA_EMMA_WILSON', 120),
(N'kenji.tanaka@guest.com', '1980-09-14', N'Male', N'Japanese', N'P40003644', N'Passport', N'ENC_DATA_KENJI_TANAKA', 200),
(N'thu.le@guest.com', '1990-03-30', N'Female', N'Vietnamese', N'079099100685', N'CCCD', N'ENC_DATA_THU_LE', 40),
(N'minh.tran@guest.com', '1988-12-05', N'Male', N'Vietnamese', N'079099100822', N'CCCD', N'ENC_DATA_MINH_TRAN', 30),
(N'hung.pham@guest.com', '1985-06-18', N'Male', N'Vietnamese', N'079099100959', N'CCCD', N'ENC_DATA_HUNG_PHAM', 0),
(N'lan.vo@guest.com', '1993-01-27', N'Female', N'Vietnamese', N'079099101096', N'CCCD', N'ENC_DATA_LAN_VO', 0),
(N'duc.do@guest.com', '1982-10-09', N'Male', N'Vietnamese', N'079099101233', N'CCCD', N'ENC_DATA_DUC_DO', 100),
(N'james.carter@guest.com', '1979-05-21', N'Male', N'American', N'P40009110', N'Passport', N'ENC_DATA_JAMES_CARTER', 90),
(N'sophie.martin@guest.com', '1986-08-12', N'Female', N'French', N'P40010021', N'Passport', N'ENC_DATA_SOPHIE_MARTIN', 150),
(N'mai.bui@guest.com', '1991-11-03', N'Female', N'Vietnamese', N'079099101644', N'CCCD', N'ENC_DATA_MAI_BUI', 0),
(N'khanh.dang@guest.com', '1979-02-16', N'Male', N'Vietnamese', N'079099101781', N'CCCD', N'ENC_DATA_KHANH_DANG', 220),
(N'trang.hoang@guest.com', '1996-04-25', N'Female', N'Vietnamese', N'079099101918', N'CCCD', N'ENC_DATA_TRANG_HOANG', 0),
(N'tung.phan@guest.com', '1981-09-07', N'Male', N'Vietnamese', N'079099102055', N'CCCD', N'ENC_DATA_TUNG_PHAN', 0),
(N'quynh.nguyen@guest.com', '1992-12-19', N'Female', N'Vietnamese', N'079099102192', N'CCCD', N'ENC_DATA_QUYNH_NGUYEN', 0),
(N'binh.truong@guest.com', '1977-07-01', N'Male', N'Vietnamese', N'079099102329', N'CCCD', N'ENC_DATA_BINH_TRUONG', 310),
(N'anh.vu@guest.com', '1989-03-14', N'Male', N'Vietnamese', N'079099102466', N'CCCD', N'ENC_DATA_ANH_VU', 0),
(N'hoa.dinh@guest.com', '1994-06-06', N'Female', N'Vietnamese', N'079099102603', N'CCCD', N'ENC_DATA_HOA_DINH', 0),
(N'long.trinh@guest.com', '1983-01-20', N'Male', N'Vietnamese', N'079099102740', N'CCCD', N'ENC_DATA_LONG_TRINH', 0),
(N'vinh.luong@guest.com', '1980-11-28', N'Male', N'Vietnamese', N'079099102877', N'CCCD', N'ENC_DATA_VINH_LUONG', 0),
(N'michael.brown@guest.com', '1975-08-30', N'Male', N'American', N'P40020042', N'Passport', N'ENC_DATA_MICHAEL_BROWN', 0),
(N'ngoc.duong@guest.com', '1987-05-09', N'Female', N'Vietnamese', N'079099103151', N'CCCD', N'ENC_DATA_NGOC_DUONG', 500),
(N'tuan.cao@guest.com', '1995-10-15', N'Male', N'Vietnamese', N'079099103288', N'CCCD', N'ENC_DATA_TUAN_CAO', 0),
(N'son.lam@guest.com', '1991-04-04', N'Male', N'Vietnamese', N'079099103425', N'CCCD', N'ENC_DATA_SON_LAM', 0);

INSERT INTO dbo.guest_profile (account_id, date_of_birth, gender, nationality, id_number, id_type, id_data_encrypted, loyalty_points)
SELECT a.account_id, p.date_of_birth, p.gender, p.nationality, p.id_number, p.id_type, p.id_data_encrypted, p.loyalty_points
FROM #new_profile p
JOIN dbo.account a ON a.email = p.email;

CREATE TABLE #src_health (email NVARCHAR(255), data_category NVARCHAR(50), condition_name NVARCHAR(255), severity NVARCHAR(50),
                          notes_encrypted NVARCHAR(MAX));
INSERT INTO #src_health (email, data_category, condition_name, severity, notes_encrypted) VALUES
(N'hung.pham@guest.com', N'DIETARY_PREFERENCE', N'Low sodium', N'Mild', N'ENC_NOTES_LOW_SODIUM'),
(N'lan.vo@guest.com', N'FOOD_ALLERGY', N'Shellfish', N'Severe', N'ENC_NOTES_SHELLFISH'),
(N'mai.bui@guest.com', N'PHYSICAL_CONDITION', N'Neck and shoulder tension', N'Mild', N'ENC_NOTES_NECK_AND_SHOULDER_TENSION'),
(N'james.carter@guest.com', N'FOOD_ALLERGY', N'Tree Nut', N'Severe', N'ENC_NOTES_TREE_NUT'),
(N'sophie.martin@guest.com', N'DIETARY_PREFERENCE', N'Low sugar', N'Mild', N'ENC_NOTES_LOW_SUGAR'),
(N'duc.do@guest.com', N'PHYSICAL_CONDITION', N'Lower Back Pain', N'Moderate', N'ENC_NOTES_LOWER_BACK_PAIN'),
(N'khanh.dang@guest.com', N'PHYSICAL_CONDITION', N'Shoulder stiffness', N'Moderate', N'ENC_NOTES_SHOULDER_STIFFNESS'),
(N'binh.truong@guest.com', N'PHYSICAL_CONDITION', N'Knee pain', N'Mild', N'ENC_NOTES_KNEE_PAIN');

INSERT INTO dbo.health_profile (guest_profile_id, data_category, condition_name, severity, notes_encrypted, consent_given,
                                consent_timestamp, is_deleted, deleted_at)
SELECT gp.guest_profile_id, h.data_category, h.condition_name, h.severity, h.notes_encrypted, 1, N'2026-11-01T10:00:00', 0, NULL
FROM #src_health h
JOIN dbo.account a ON a.email = h.email
JOIN dbo.guest_profile gp ON gp.account_id = a.account_id;

-- BR-04: bản ghi đồng ý (chỉ cho khách đã có hồ sơ sức khoẻ, cộng Linh và Huy đã có sẵn hồ sơ)
INSERT INTO dbo.consent_record (guest_profile_id, consent_type, is_consented, consent_timestamp, ip_address)
SELECT DISTINCT gp.guest_profile_id, N'HEALTH_AND_DIETARY_PROFILE', 1, N'2026-11-01T10:00:00', N'203.0.113.25'
FROM dbo.guest_profile gp
JOIN dbo.account a ON a.account_id = gp.account_id
WHERE a.email IN (SELECT email FROM #src_health) OR a.email IN (N'lily@guest.com', N'alex@guest.com');


-- ============================================================================================================
-- 2. BOOKING — giá lấy từ package_villa_rate / villa_category + pricing_rule (thuế, phí dịch vụ), làm tròn VND như ứng dụng
-- ============================================================================================================
CREATE TABLE #src_booking (seq INT PRIMARY KEY, k VARCHAR(8) UNIQUE, booker_email NVARCHAR(255), package_code NVARCHAR(10), villa_category_id INT,
                           check_in DATE, check_out DATE, booking_status NVARCHAR(30), guest_count INT,
                           special_request NVARCHAR(1000), guest_details NVARCHAR(MAX), created_at DATETIME2);
INSERT INTO #src_booking (seq, k, booker_email, package_code, villa_category_id, check_in, check_out, booking_status, guest_count, special_request, guest_details, created_at) VALUES
(1, N'H1', N'nam.ngo@guest.com', N'FS-01', 1, '2026-11-09', '2026-11-11', N'Checked-Out', 2, NULL, N'Booker: Mr Ngô Phương Nam | +84 912000001 | nam.ngo@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Ngô Phương Nam (adult)' + CHAR(10) + N'Guest 2: Ms Trần Thanh Hà (adult)', '2026-10-26 10:00:00'),
(2, N'H2', N'huong.ly@guest.com', N'FS-03', 2, '2026-11-10', '2026-11-13', N'Checked-Out', 2, NULL, N'Booker: Mr Lý Thị Hương | +84 912000002 | huong.ly@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Lý Thị Hương (adult)' + CHAR(10) + N'Guest 2: Mr Phan Anh Dũng (adult)', '2026-10-27 10:03:00'),
(3, N'H3', N'emma.wilson@guest.com', N'FS-02', 3, '2026-11-12', '2026-11-15', N'Checked-Out', 2, N'Late breakfast on the terrace, please.', N'Booker: Mr Emma Wilson | +44 912000003 | emma.wilson@guest.com | United Kingdom' + CHAR(10) + N'Guest 1: Ms Emma Wilson (adult)' + CHAR(10) + N'Guest 2: Mr Oliver Wilson (adult)', '2026-10-29 10:06:00'),
(4, N'H4', N'kenji.tanaka@guest.com', N'CR-14', 4, '2026-11-12', '2026-11-15', N'Checked-Out', 3, NULL, N'Booker: Mr Kenji Tanaka | +44 912000004 | kenji.tanaka@guest.com | Japan' + CHAR(10) + N'Guest 1: Mr Kenji Tanaka (adult)' + CHAR(10) + N'Guest 2: Ms Yuki Tanaka (adult)' + CHAR(10) + N'Guest 3: Mr Haru Tanaka (child)', '2026-10-29 10:09:00'),
(5, N'H5', N'thu.le@guest.com', N'FS-02', 1, '2026-11-14', '2026-11-15', N'Checked-Out', 2, NULL, N'Booker: Mr Lê Thị Thu Hà | +84 912000005 | thu.le@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Lê Thị Thu Hà (adult)' + CHAR(10) + N'Guest 2: Mr Lê Minh Quân (adult)', '2026-10-31 10:12:00'),
(6, N'H6', N'minh.tran@guest.com', N'FS-01', 2, '2026-11-14', '2026-11-15', N'Checked-Out', 2, NULL, N'Booker: Mr Trần Quang Minh | +84 912000006 | minh.tran@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Trần Quang Minh (adult)' + CHAR(10) + N'Guest 2: Ms Nguyễn Hải Yến (adult)', '2026-10-31 10:15:00'),
(7, N'I1', N'lily@guest.com', N'FS-02', 1, '2026-11-14', '2026-11-29', N'Checked-In', 2, N'Vegetarian meals, severe peanut and shellfish allergy.', N'Booker: Mr Linh Guest | +84 901234567 | lily@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Linh Guest (adult)' + CHAR(10) + N'Guest 2: Ms Hằng Guest (adult)', '2026-10-31 10:18:00'),
(8, N'I2', N'hung.pham@guest.com', N'FS-04', 2, '2026-11-15', '2026-11-19', N'Checked-In', 2, N'Anniversary trip: please prepare a flower arrangement.', N'Booker: Mr Phạm Văn Hùng | +84 912000007 | hung.pham@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Phạm Văn Hùng (adult)' + CHAR(10) + N'Guest 2: Ms Đoàn Thị Phương (adult)', '2026-11-01 10:21:00'),
(9, N'I3', N'lan.vo@guest.com', N'FS-03', 3, '2026-11-13', '2026-11-17', N'Checked-In', 4, N'Family trip with parents. Shellfish allergy.', N'Booker: Mr Võ Ngọc Lan | +84 912000008 | lan.vo@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Võ Ngọc Lan (adult)' + CHAR(10) + N'Guest 2: Mr Võ Thanh Bình (adult)' + CHAR(10) + N'Guest 3: Ms Lê Thị Mai (adult)' + CHAR(10) + N'Guest 4: Ms Võ Gia Hân (adult)', '2026-10-30 10:24:00'),
(10, N'I4', N'duc.do@guest.com', N'CR-14', 4, '2026-11-15', '2026-11-18', N'Checked-In', 4, NULL, N'Booker: Mr Đỗ Minh Đức | +84 912000009 | duc.do@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Đỗ Minh Đức (adult)' + CHAR(10) + N'Guest 2: Ms Hồ Thị Thanh Tâm (adult)' + CHAR(10) + N'Guest 3: Mr Đỗ Minh Khôi (child)' + CHAR(10) + N'Guest 4: Ms Đỗ Ngọc Bảo Anh (child)', '2026-11-01 10:27:00'),
(11, N'I5', N'james.carter@guest.com', N'FS-01', 5, '2026-11-14', '2026-11-17', N'Checked-In', 3, NULL, N'Booker: Mr James Carter | +44 912000010 | james.carter@guest.com | United States' + CHAR(10) + N'Guest 1: Mr James Carter (adult)' + CHAR(10) + N'Guest 2: Ms Laura Carter (adult)' + CHAR(10) + N'Guest 3: Mr Ethan Carter (adult)', '2026-10-31 10:30:00'),
(12, N'I6', N'sophie.martin@guest.com', N'CR-18', 6, '2026-11-14', '2026-11-18', N'Checked-In', 2, N'VIP guests. Private airport transfer arranged.', N'Booker: Mr Sophie Martin | +44 912000011 | sophie.martin@guest.com | France' + CHAR(10) + N'Guest 1: Ms Sophie Martin (adult)' + CHAR(10) + N'Guest 2: Mr Antoine Dubois (adult)', '2026-10-31 10:33:00'),
(13, N'I7', N'alex@guest.com', N'FS-01', 1, '2026-11-15', '2026-11-17', N'Checked-In', 1, N'Peanut allergy (severe).', N'Booker: Mr Huy Member | +84 906789012 | alex@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Huy Member (adult)', '2026-11-01 10:36:00'),
(14, N'I8', N'mai.bui@guest.com', N'FS-02', 2, '2026-11-14', '2026-11-17', N'Checked-In', 2, NULL, N'Booker: Mr Bùi Thanh Mai | +84 912000012 | mai.bui@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Bùi Thanh Mai (adult)' + CHAR(10) + N'Guest 2: Mr Bùi Quốc Việt (adult)', '2026-10-31 10:39:00'),
(15, N'D1', N'khanh.dang@guest.com', N'FS-02', 1, '2026-11-13', '2026-11-16', N'Checked-In', 2, NULL, N'Booker: Mr Đặng Quốc Khánh | +84 912000013 | khanh.dang@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Đặng Quốc Khánh (adult)' + CHAR(10) + N'Guest 2: Ms Vương Thị Hồng (adult)', '2026-10-30 10:42:00'),
(16, N'D2', N'trang.hoang@guest.com', N'FS-03', 2, '2026-11-14', '2026-11-16', N'Checked-In', 2, NULL, N'Booker: Mr Hoàng Thu Trang | +84 912000014 | trang.hoang@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Hoàng Thu Trang (adult)' + CHAR(10) + N'Guest 2: Mr Lương Đức Thịnh (adult)', '2026-10-31 10:45:00'),
(17, N'D3', N'tung.phan@guest.com', N'CR-12', 3, '2026-11-14', '2026-11-16', N'Checked-In', 4, N'Sea Breeze retreat; a spa session is still scheduled on departure day.', N'Booker: Mr Phan Thanh Tùng | +84 912000015 | tung.phan@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Phan Thanh Tùng (adult)' + CHAR(10) + N'Guest 2: Ms Đinh Thị Lệ (adult)' + CHAR(10) + N'Guest 3: Mr Phan Tuấn Kiệt (adult)' + CHAR(10) + N'Guest 4: Ms Phan Khánh Vy (adult)', '2026-10-31 10:48:00'),
(18, N'D4', N'quynh.nguyen@guest.com', N'FS-01', 4, '2026-11-15', '2026-11-16', N'Checked-In', 3, NULL, N'Booker: Mr Nguyễn Diễm Quỳnh | +84 912000016 | quynh.nguyen@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Nguyễn Diễm Quỳnh (adult)' + CHAR(10) + N'Guest 2: Mr Nguyễn Văn Hải (adult)' + CHAR(10) + N'Guest 3: Ms Trần Thị Sen (adult)', '2026-11-01 10:51:00'),
(19, N'D5', N'binh.truong@guest.com', N'FS-04', 1, '2026-11-12', '2026-11-16', N'Checked-In', 2, NULL, N'Booker: Mr Trương Gia Bình | +84 912000017 | binh.truong@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Trương Gia Bình (adult)' + CHAR(10) + N'Guest 2: Ms Mạc Thị Thanh Thảo (adult)', '2026-10-29 10:54:00'),
(20, N'A1', N'anh.vu@guest.com', N'FS-02', 1, '2026-11-16', '2026-11-18', N'Confirmed', 2, NULL, N'Booker: Mr Vũ Hoàng Anh | +84 912000018 | anh.vu@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Vũ Hoàng Anh (adult)' + CHAR(10) + N'Guest 2: Ms Khúc Thị Ngân (adult)', '2026-11-02 10:57:00'),
(21, N'A2', N'hoa.dinh@guest.com', N'FS-01', 2, '2026-11-16', '2026-11-17', N'Confirmed', 2, NULL, N'Booker: Mr Đinh Thị Hoa | +84 912000019 | hoa.dinh@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Đinh Thị Hoa (adult)' + CHAR(10) + N'Guest 2: Mr Kiều Minh Hiếu (adult)', '2026-11-02 10:00:00'),
(22, N'A3', N'long.trinh@guest.com', N'FS-03', 3, '2026-11-16', '2026-11-19', N'Confirmed', 4, N'Please prepare two extra pillows.', N'Booker: Mr Trịnh Văn Long | +84 912000020 | long.trinh@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Trịnh Văn Long (adult)' + CHAR(10) + N'Guest 2: Ms Cao Thị Bích (adult)' + CHAR(10) + N'Guest 3: Ms Trịnh Bảo Châu (adult)' + CHAR(10) + N'Guest 4: Mr Trịnh Gia Huy (adult)', '2026-11-02 10:03:00'),
(23, N'A4', N'vinh.luong@guest.com', N'CR-14', 4, '2026-11-16', '2026-11-19', N'Confirmed', 4, NULL, N'Booker: Mr Lương Thế Vinh | +84 912000021 | vinh.luong@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Lương Thế Vinh (adult)' + CHAR(10) + N'Guest 2: Ms Tạ Thị Hạnh (adult)' + CHAR(10) + N'Guest 3: Mr Lương Thế Anh (child)' + CHAR(10) + N'Guest 4: Ms Lương Mai Phương (child)', '2026-11-02 10:06:00'),
(24, N'A5', N'michael.brown@guest.com', N'FS-01', 5, '2026-11-16', '2026-11-18', N'Confirmed', 2, N'Foreign guests (passport, form NA17). Early check-in requested.', N'Booker: Mr Michael Brown | +44 912000022 | michael.brown@guest.com | United States' + CHAR(10) + N'Guest 1: Mr Michael Brown (adult)' + CHAR(10) + N'Guest 2: Ms Sarah Brown (adult)', '2026-11-02 10:09:00'),
(25, N'A6', N'ngoc.duong@guest.com', N'CR-18', 6, '2026-11-16', '2026-11-20', N'Confirmed', 2, N'VIP: butler service and private dinner on 18/11.', N'Booker: Mr Dương Bảo Ngọc | +84 912000023 | ngoc.duong@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Dương Bảo Ngọc (adult)' + CHAR(10) + N'Guest 2: Mr Quách Hữu Phước (adult)', '2026-11-02 10:12:00'),
(26, N'A7', N'tuan.cao@guest.com', N'FS-01', 1, '2026-11-16', '2026-11-17', N'Confirmed', 1, N'Solo traveller, balance to be paid at the desk.', N'Booker: Mr Cao Minh Tuấn | +84 912000024 | tuan.cao@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Cao Minh Tuấn (adult)', '2026-11-02 10:15:00'),
(27, N'F1', N'nam.ngo@guest.com', N'FS-02', 1, '2026-11-17', '2026-11-20', N'Confirmed', 2, NULL, N'Booker: Mr Ngô Phương Nam | +84 912000001 | nam.ngo@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Ngô Phương Nam (adult)' + CHAR(10) + N'Guest 2: Ms Trần Thanh Hà (adult)', '2026-11-03 10:18:00'),
(28, N'F2', N'huong.ly@guest.com', N'FS-04', 2, '2026-11-18', '2026-11-21', N'Confirmed', 2, NULL, N'Booker: Mr Lý Thị Hương | +84 912000002 | huong.ly@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Lý Thị Hương (adult)' + CHAR(10) + N'Guest 2: Mr Phan Anh Dũng (adult)', '2026-11-04 10:21:00'),
(29, N'F3', N'kenji.tanaka@guest.com', N'CR-12', 3, '2026-11-20', '2026-11-22', N'Confirmed', 2, NULL, N'Booker: Mr Kenji Tanaka | +44 912000004 | kenji.tanaka@guest.com | Japan' + CHAR(10) + N'Guest 1: Mr Kenji Tanaka (adult)' + CHAR(10) + N'Guest 2: Ms Yuki Tanaka (adult)', '2026-11-06 10:24:00'),
(30, N'F4', N'emma.wilson@guest.com', N'FS-01', 5, '2026-11-22', '2026-11-25', N'Confirmed', 2, NULL, N'Booker: Mr Emma Wilson | +44 912000003 | emma.wilson@guest.com | United Kingdom' + CHAR(10) + N'Guest 1: Ms Emma Wilson (adult)' + CHAR(10) + N'Guest 2: Mr Oliver Wilson (adult)', '2026-11-08 10:27:00'),
(31, N'X1', N'thu.le@guest.com', N'FS-01', 2, '2026-11-17', '2026-11-19', N'Cancelled', 2, N'Cancelled by the guest on 12/11. Deposit kept (non-refundable rate).', N'Booker: Mr Lê Thị Thu Hà | +84 912000005 | thu.le@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Ms Lê Thị Thu Hà (adult)' + CHAR(10) + N'Guest 2: Mr Lê Minh Quân (adult)', '2026-11-03 10:30:00'),
(32, N'X2', N'son.lam@guest.com', N'FS-01', 1, '2026-11-14', '2026-11-15', N'No-Show', 1, N'Guest did not arrive (confirmed no-show).', N'Booker: Mr Lâm Thanh Sơn | +84 912000025 | son.lam@guest.com | Vietnam' + CHAR(10) + N'Guest 1: Mr Lâm Thanh Sơn (adult)', '2026-10-31 10:33:00');

CREATE TABLE #bk (k VARCHAR(8) PRIMARY KEY, booking_id INT NOT NULL);

;WITH priced AS (
    SELECT s.*, gp.guest_profile_id, p.package_id,
           CASE WHEN p.is_per_stay = 1 THEN base.net ELSE base.net * DATEDIFF(DAY, s.check_in, s.check_out) END AS subtotal
    FROM #src_booking s
    JOIN dbo.account a ON a.email = s.booker_email
    JOIN dbo.guest_profile gp ON gp.account_id = a.account_id
    JOIN dbo.retreat_package p ON p.package_code = s.package_code
    JOIN dbo.villa_category vc ON vc.villa_category_id = s.villa_category_id
    LEFT JOIN dbo.package_villa_rate r ON r.package_id = p.package_id AND r.villa_category_id = s.villa_category_id
    CROSS APPLY (SELECT CASE WHEN p.is_base_package = 1 THEN vc.base_price_per_night ELSE r.net_price END AS net) base
),
charged AS (
    SELECT pr.*,
           ROUND(pr.subtotal * (SELECT rate_percent FROM dbo.pricing_rule WHERE rule_code = N'TAX') / 100.0, 0) AS tax,
           ROUND(pr.subtotal * (SELECT rate_percent FROM dbo.pricing_rule WHERE rule_code = N'SERVICE_CHARGE') / 100.0, 0) AS svc
    FROM priced pr
)
MERGE dbo.booking AS t
USING charged AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (guest_profile_id, package_id, check_in_date, check_out_date, booking_status, total_cost, tax_amount,
            service_charge_amount, guest_count, special_request, guest_details, created_at)
    VALUES (c.guest_profile_id, c.package_id, c.check_in, c.check_out, c.booking_status, c.subtotal + c.tax + c.svc, c.tax,
            c.svc, c.guest_count, c.special_request, c.guest_details, c.created_at)
OUTPUT c.k, inserted.booking_id INTO #bk (k, booking_id);


-- ============================================================================================================
-- 3. ROOM_BOOKING — villa vật lý chỉ gán cho khách đã check-in / check-out (booking khác để Reserved, villa_id = NULL)
-- ============================================================================================================
CREATE TABLE #src_rb (seq INT PRIMARY KEY, k VARCHAR(8) UNIQUE, villa_category_id INT, villa_number NVARCHAR(50), ci_actual DATETIME2,
                      co_actual DATETIME2, status NVARCHAR(30));
INSERT INTO #src_rb (seq, k, villa_category_id, villa_number, ci_actual, co_actual, status) VALUES
(1, N'H1', 1, N'V-103', '2026-11-09 15:10:00', N'2026-11-11 10:40:00', N'Checked-Out'),
(2, N'H2', 2, N'V-202', '2026-11-10 14:50:00', N'2026-11-13 11:05:00', N'Checked-Out'),
(3, N'H3', 3, N'V-301', '2026-11-12 15:30:00', N'2026-11-15 11:20:00', N'Checked-Out'),
(4, N'H4', 4, N'V-403', '2026-11-12 14:20:00', N'2026-11-15 11:40:00', N'Checked-Out'),
(5, N'H5', 1, N'V-106', '2026-11-14 15:45:00', N'2026-11-15 11:50:00', N'Checked-Out'),
(6, N'H6', 2, N'V-204', '2026-11-14 16:00:00', N'2026-11-15 12:10:00', N'Checked-Out'),
(7, N'I1', 1, N'V-104', '2026-11-14 15:20:00', NULL, N'Checked-In'),
(8, N'I2', 2, N'V-203', '2026-11-15 14:45:00', NULL, N'Checked-In'),
(9, N'I3', 3, N'V-302', '2026-11-13 16:05:00', NULL, N'Checked-In'),
(10, N'I4', 4, N'V-401', '2026-11-15 14:10:00', NULL, N'Checked-In'),
(11, N'I5', 5, N'V-501', '2026-11-14 15:00:00', NULL, N'Checked-In'),
(12, N'I6', 6, N'V-601', '2026-11-14 13:40:00', NULL, N'Checked-In'),
(13, N'I7', 1, N'V-107', '2026-11-15 15:35:00', NULL, N'Checked-In'),
(14, N'I8', 2, N'V-206', '2026-11-14 16:20:00', NULL, N'Checked-In'),
(15, N'D1', 1, N'V-101', '2026-11-13 15:15:00', NULL, N'Checked-In'),
(16, N'D2', 2, N'V-201', '2026-11-14 14:30:00', NULL, N'Checked-In'),
(17, N'D3', 3, N'V-303', '2026-11-14 15:50:00', NULL, N'Checked-In'),
(18, N'D4', 4, N'V-402', '2026-11-15 16:10:00', NULL, N'Checked-In'),
(19, N'D5', 1, N'V-102', '2026-11-12 14:00:00', NULL, N'Checked-In'),
(20, N'A1', 1, NULL, NULL, NULL, N'Reserved'),
(21, N'A2', 2, NULL, NULL, NULL, N'Reserved'),
(22, N'A3', 3, NULL, NULL, NULL, N'Reserved'),
(23, N'A4', 4, NULL, NULL, NULL, N'Reserved'),
(24, N'A5', 5, NULL, NULL, NULL, N'Reserved'),
(25, N'A6', 6, NULL, NULL, NULL, N'Reserved'),
(26, N'A7', 1, NULL, NULL, NULL, N'Reserved'),
(27, N'F1', 1, NULL, NULL, NULL, N'Reserved'),
(28, N'F2', 2, NULL, NULL, NULL, N'Reserved'),
(29, N'F3', 3, NULL, NULL, NULL, N'Reserved'),
(30, N'F4', 5, NULL, NULL, NULL, N'Reserved'),
(31, N'X1', 2, NULL, NULL, NULL, N'Reserved'),
(32, N'X2', 1, NULL, NULL, NULL, N'Reserved');

INSERT INTO dbo.room_booking (booking_id, villa_category_id, villa_id, assigned_villa_number, check_in_actual, check_out_actual, status)
SELECT bk.booking_id, r.villa_category_id, v.villa_id, r.villa_number, r.ci_actual, r.co_actual, r.status
FROM #src_rb r
JOIN #bk bk ON bk.k = r.k
LEFT JOIN dbo.villa v ON v.villa_number = r.villa_number AND v.villa_category_id = r.villa_category_id
ORDER BY r.seq;

-- bảng tra tiện dụng cho các khối sau: 1 booking = 1 room_booking = 1 villa
CREATE TABLE #stay (k VARCHAR(8) PRIMARY KEY, booking_id INT, room_booking_id INT, guest_profile_id INT, booker_account_id INT,
                    villa_id INT, villa_number NVARCHAR(50), status NVARCHAR(30), check_in DATE, check_out DATE,
                    ci_actual DATETIME2, co_actual DATETIME2, total_cost DECIMAL(18,2));
INSERT INTO #stay
SELECT bk.k, b.booking_id, rb.room_booking_id, b.guest_profile_id, gp.account_id, rb.villa_id, rb.assigned_villa_number,
       b.booking_status, b.check_in_date, b.check_out_date, rb.check_in_actual, rb.check_out_actual, b.total_cost
FROM #bk bk
JOIN dbo.booking b ON b.booking_id = bk.booking_id
JOIN dbo.room_booking rb ON rb.booking_id = b.booking_id
JOIN dbo.guest_profile gp ON gp.guest_profile_id = b.guest_profile_id;

-- Hằng Guest là thành viên có tài khoản của lưu trú I1 (người đặt spa / ăn uống hộ được gắn qua room_booking_member)
INSERT INTO dbo.room_booking_member (room_booking_id, guest_profile_id, linked_at)
SELECT st.room_booking_id, gp.guest_profile_id, st.ci_actual
FROM #stay st
JOIN dbo.account a ON a.email = N'jane@guest.com'
JOIN dbo.guest_profile gp ON gp.account_id = a.account_id
WHERE st.k = 'I1';


-- ============================================================================================================
-- 4. TRẠNG THÁI VILLA (front_desk_status / housekeeping_status) theo tình hình ngày 16/11
-- ============================================================================================================
-- Đang ở (còn qua 16/11) = Occupied; trả phòng hôm nay = Departure (Data BR #16); Clean
UPDATE v SET v.front_desk_status = CASE WHEN st.check_out = '2026-11-16' THEN N'Departure' ELSE N'Occupied' END,
             v.housekeeping_status = N'Clean'
FROM dbo.villa v
JOIN #stay st ON st.villa_id = v.villa_id
WHERE st.status = N'Checked-In';

-- Vừa trả phòng hôm qua (H5, H6): villa Vacant nhưng còn Dirty, chờ housekeeping
UPDATE v SET v.front_desk_status = N'Vacant', v.housekeeping_status = N'Dirty'
FROM dbo.villa v
JOIN #stay st ON st.villa_id = v.villa_id
WHERE st.k IN ('H5', 'H6');

-- Data BR #15: villa Expected Arrival = số booking Confirmed đến hôm nay của từng loại (Clean chọn trước)
;WITH demand AS (
    SELECT rb.villa_category_id, COUNT(*) AS need
    FROM dbo.room_booking rb
    JOIN dbo.booking b ON b.booking_id = rb.booking_id
    WHERE rb.status = N'Reserved' AND b.booking_status = N'Confirmed' AND b.check_in_date = '2026-11-16'
    GROUP BY rb.villa_category_id
), candidate AS (
    SELECT v.villa_id, v.villa_category_id,
           ROW_NUMBER() OVER (PARTITION BY v.villa_category_id
               ORDER BY CASE v.housekeeping_status WHEN 'Clean' THEN 0 ELSE 1 END, v.villa_number) AS rn
    FROM dbo.villa v
    WHERE v.front_desk_status = N'Vacant' AND v.is_active = 1
)
UPDATE v SET v.front_desk_status = N'Expected Arrival'
FROM dbo.villa v
JOIN candidate c ON c.villa_id = v.villa_id
JOIN demand d ON d.villa_category_id = c.villa_category_id
WHERE c.rn <= d.need;


-- ============================================================================================================
-- 5. KHAI BÁO LƯU TRÚ (BR-06) — khách đang ở / đã trả phòng đủ; khách đến hôm nay khai báo một phần
-- ============================================================================================================
CREATE TABLE #src_decl (k VARCHAR(8), guest_name NVARCHAR(150), id_type NVARCHAR(30), id_number_encrypted NVARCHAR(MAX),
                        nationality NVARCHAR(100), visa_number_encrypted NVARCHAR(MAX), declared_date DATETIME2,
                        reported_to_authority BIT, date_of_birth DATE, gender NVARCHAR(10), nationality_code CHAR(2),
                        issuing_country_code CHAR(2), document_expiry_date DATE, occupation NVARCHAR(100), workplace NVARCHAR(200),
                        ethnicity NVARCHAR(50), residence_type NVARCHAR(20), address_country_code CHAR(2),
                        address_province NVARCHAR(100), address_ward NVARCHAR(100), address_detail NVARCHAR(300),
                        stay_reason NVARCHAR(200), temporary_residence_until DATE);
INSERT INTO #src_decl (k, guest_name, id_type, id_number_encrypted, nationality, visa_number_encrypted, declared_date, reported_to_authority, date_of_birth, gender, nationality_code, issuing_country_code, document_expiry_date, occupation, workplace, ethnicity, residence_type, address_country_code, address_province, address_ward, address_detail, stay_reason, temporary_residence_until) VALUES
(N'H1', N'Ngô Phương Nam', N'CCCD', N'ENC_ID_H1_1', N'Vietnam', NULL, '2026-11-09 15:10:00', 1, '1987-02-11', N'Male', N'VN', N'VN', '2027-02-11', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Tourism / holiday', NULL),
(N'H1', N'Trần Thanh Hà', N'CCCD', N'ENC_ID_H1_2', N'Vietnam', NULL, '2026-11-09 15:10:00', 1, '1989-08-02', N'Female', N'VN', N'VN', '2029-08-02', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Health and wellness', NULL),
(N'H2', N'Lý Thị Hương', N'CCCD', N'ENC_ID_H2_1', N'Vietnam', NULL, '2026-11-10 14:50:00', 1, '1990-07-23', N'Female', N'VN', N'VN', '2030-07-23', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Health and wellness', NULL),
(N'H2', N'Phan Anh Dũng', N'CCCD', N'ENC_ID_H2_2', N'Vietnam', NULL, '2026-11-10 14:50:00', 1, '1988-03-17', N'Male', N'VN', N'VN', '2028-03-17', N'Business owner', NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Tourism / holiday', NULL),
(N'H3', N'Emma Wilson', N'Passport', N'ENC_ID_H3_1', N'United Kingdom', NULL, '2026-11-12 15:30:00', 1, '1984-04-02', N'Female', N'GB', N'GB', '2030-04-02', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-15'),
(N'H3', N'Oliver Wilson', N'Passport', N'ENC_ID_H3_2', N'United Kingdom', NULL, '2026-11-12 15:30:00', 1, '1982-12-11', N'Male', N'GB', N'GB', '2030-12-11', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-15'),
(N'H4', N'Kenji Tanaka', N'Passport', N'ENC_ID_H4_1', N'Japan', NULL, '2026-11-12 14:20:00', 1, '1980-09-14', N'Male', N'JP', N'JP', '2030-09-14', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-15'),
(N'H4', N'Yuki Tanaka', N'Passport', N'ENC_ID_H4_2', N'Japan', NULL, '2026-11-12 14:20:00', 1, '1983-02-20', N'Female', N'JP', N'JP', '2030-02-20', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-15'),
(N'H4', N'Haru Tanaka', N'Passport', N'ENC_ID_H4_3', N'Japan', NULL, '2026-11-12 14:20:00', 1, '2018-06-01', N'Male', N'JP', N'JP', '2030-06-01', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-15'),
(N'H5', N'Lê Thị Thu Hà', N'CCCD', N'ENC_ID_H5_1', N'Vietnam', NULL, '2026-11-14 15:45:00', 1, '1990-03-30', N'Female', N'VN', N'VN', '2030-03-30', N'Doctor', NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Tourism / holiday', NULL),
(N'H5', N'Lê Minh Quân', N'CCCD', N'ENC_ID_H5_2', N'Vietnam', NULL, '2026-11-14 15:45:00', 1, '1990-08-15', N'Male', N'VN', N'VN', '2030-08-15', N'Designer', NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Health and wellness', NULL),
(N'H6', N'Trần Quang Minh', N'CCCD', N'ENC_ID_H6_1', N'Vietnam', NULL, '2026-11-14 16:00:00', 1, '1988-12-05', N'Male', N'VN', N'VN', '2028-12-05', N'Designer', NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Health and wellness', NULL),
(N'H6', N'Nguyễn Hải Yến', N'CCCD', N'ENC_ID_H6_2', N'Vietnam', NULL, '2026-11-14 16:00:00', 1, '1990-01-09', N'Female', N'VN', N'VN', '2030-01-09', N'Civil servant', NULL, N'Kinh', N'Permanent', N'VN', N'Huế', N'Phường Phú Hội', N'5 Lê Lợi', N'Tourism / holiday', NULL),
(N'I1', N'Linh Guest', N'CCCD', N'ENC_ID_I1_1', N'Vietnam', NULL, '2026-11-14 15:20:00', 1, '1992-05-15', N'Female', N'VN', N'VN', '2032-05-15', N'Civil servant', NULL, N'Kinh', N'Permanent', N'VN', N'Huế', N'Phường Phú Hội', N'5 Lê Lợi', N'Tourism / holiday', NULL),
(N'I1', N'Hằng Guest', N'CCCD', N'ENC_ID_I1_2', N'Vietnam', NULL, '2026-11-14 15:20:00', 1, '1993-03-10', N'Female', N'VN', N'VN', '2033-03-10', N'Marketing manager', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Visiting family or friends', NULL),
(N'I2', N'Phạm Văn Hùng', N'CCCD', N'ENC_ID_I2_1', N'Vietnam', NULL, '2026-11-15 14:45:00', 1, '1985-06-18', N'Male', N'VN', N'VN', '2025-06-18', N'Marketing manager', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Visiting family or friends', NULL),
(N'I2', N'Đoàn Thị Phương', N'CCCD', N'ENC_ID_I2_2', N'Vietnam', NULL, '2026-11-15 14:45:00', 1, '1987-09-24', N'Female', N'VN', N'VN', '2027-09-24', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Tourism / holiday', NULL),
(N'I3', N'Võ Ngọc Lan', N'CCCD', N'ENC_ID_I3_1', N'Vietnam', NULL, '2026-11-13 16:05:00', 1, '1993-01-27', N'Female', N'VN', N'VN', '2033-01-27', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Tourism / holiday', NULL),
(N'I3', N'Võ Thanh Bình', N'CCCD', N'ENC_ID_I3_2', N'Vietnam', NULL, '2026-11-13 16:05:00', 1, '1965-05-12', N'Male', N'VN', N'VN', '2005-05-12', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Health and wellness', NULL),
(N'I3', N'Lê Thị Mai', N'CCCD', N'ENC_ID_I3_3', N'Vietnam', NULL, '2026-11-13 16:05:00', 1, '1967-11-30', N'Female', N'VN', N'VN', '2007-11-30', N'Business owner', NULL, N'Kinh', N'Permanent', N'VN', N'Hải Phòng', N'Phường Hồng Bàng', N'9 Điện Biên Phủ', N'Tourism / holiday', NULL),
(N'I3', N'Võ Gia Hân', N'CCCD', N'ENC_ID_I3_4', N'Vietnam', NULL, '2026-11-13 16:05:00', 1, '2012-07-19', N'Female', N'VN', N'VN', '2052-07-19', NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Visiting family or friends', NULL),
(N'I4', N'Đỗ Minh Đức', N'CCCD', N'ENC_ID_I4_1', N'Vietnam', NULL, '2026-11-15 14:10:00', 1, '1982-10-09', N'Male', N'VN', N'VN', '2022-10-09', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Health and wellness', NULL),
(N'I4', N'Hồ Thị Thanh Tâm', N'CCCD', N'ENC_ID_I4_2', N'Vietnam', NULL, '2026-11-15 14:10:00', 1, '1984-04-22', N'Female', N'VN', N'VN', '2024-04-22', N'Business owner', NULL, N'Kinh', N'Permanent', N'VN', N'Hải Phòng', N'Phường Hồng Bàng', N'9 Điện Biên Phủ', N'Tourism / holiday', NULL),
(N'I4', N'Đỗ Minh Khôi', N'Birth Certificate', N'ENC_ID_I4_3', N'Vietnam', NULL, '2026-11-15 14:10:00', 1, '2016-08-08', N'Male', N'VN', N'VN', NULL, NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Visiting family or friends', NULL),
(N'I4', N'Đỗ Ngọc Bảo Anh', N'Birth Certificate', N'ENC_ID_I4_4', N'Vietnam', NULL, '2026-11-15 14:10:00', 1, '2019-12-30', N'Female', N'VN', N'VN', NULL, NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Tourism / holiday', NULL),
(N'I5', N'James Carter', N'Passport', N'ENC_ID_I5_1', N'United States', NULL, '2026-11-14 15:00:00', 1, '1979-05-21', N'Male', N'US', N'US', '2030-05-21', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-17'),
(N'I5', N'Laura Carter', N'Passport', N'ENC_ID_I5_2', N'United States', NULL, '2026-11-14 15:00:00', 1, '1981-02-14', N'Female', N'US', N'US', '2030-02-14', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-17'),
(N'I5', N'Ethan Carter', N'Passport', N'ENC_ID_I5_3', N'United States', NULL, '2026-11-14 15:00:00', 1, '2008-09-03', N'Male', N'US', N'US', '2030-09-03', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-17'),
(N'I6', N'Sophie Martin', N'Passport', N'ENC_ID_I6_1', N'France', NULL, '2026-11-14 13:40:00', 1, '1986-08-12', N'Female', N'FR', N'FR', '2030-08-12', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-18'),
(N'I6', N'Antoine Dubois', N'Passport', N'ENC_ID_I6_2', N'France', NULL, '2026-11-14 13:40:00', 1, '1984-01-25', N'Male', N'FR', N'FR', '2030-01-25', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-18'),
(N'I7', N'Huy Member', N'CCCD', N'ENC_ID_I7_1', N'Vietnam', NULL, '2026-11-15 15:35:00', 1, '1995-08-20', N'Male', N'VN', N'VN', '2035-08-20', N'Doctor', NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Tourism / holiday', NULL),
(N'I8', N'Bùi Thanh Mai', N'CCCD', N'ENC_ID_I8_1', N'Vietnam', NULL, '2026-11-14 16:20:00', 1, '1991-11-03', N'Female', N'VN', N'VN', '2031-11-03', N'Designer', NULL, N'Kinh', N'Permanent', N'VN', N'Huế', N'Phường Phú Hội', N'5 Lê Lợi', N'Health and wellness', NULL),
(N'I8', N'Bùi Quốc Việt', N'CCCD', N'ENC_ID_I8_2', N'Vietnam', NULL, '2026-11-14 16:20:00', 1, '1989-02-28', N'Male', N'VN', N'VN', '2029-02-28', N'Civil servant', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Tourism / holiday', NULL),
(N'D1', N'Đặng Quốc Khánh', N'CCCD', N'ENC_ID_D1_1', N'Vietnam', NULL, '2026-11-13 15:15:00', 1, '1979-02-16', N'Male', N'VN', N'VN', '2019-02-16', N'Civil servant', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Tourism / holiday', NULL),
(N'D1', N'Vương Thị Hồng', N'CCCD', N'ENC_ID_D1_2', N'Vietnam', NULL, '2026-11-13 15:15:00', 1, '1981-06-06', N'Female', N'VN', N'VN', '2021-06-06', N'Marketing manager', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Visiting family or friends', NULL),
(N'D2', N'Hoàng Thu Trang', N'CCCD', N'ENC_ID_D2_1', N'Vietnam', NULL, '2026-11-14 14:30:00', 1, '1996-04-25', N'Female', N'VN', N'VN', '2036-04-25', N'Marketing manager', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Visiting family or friends', NULL),
(N'D2', N'Lương Đức Thịnh', N'CCCD', N'ENC_ID_D2_2', N'Vietnam', NULL, '2026-11-14 14:30:00', 1, '1994-10-11', N'Male', N'VN', N'VN', '2034-10-11', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Tourism / holiday', NULL),
(N'D3', N'Phan Thanh Tùng', N'CCCD', N'ENC_ID_D3_1', N'Vietnam', NULL, '2026-11-14 15:50:00', 1, '1981-09-07', N'Male', N'VN', N'VN', '2021-09-07', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Tourism / holiday', NULL),
(N'D3', N'Đinh Thị Lệ', N'CCCD', N'ENC_ID_D3_2', N'Vietnam', NULL, '2026-11-14 15:50:00', 1, '1983-03-03', N'Female', N'VN', N'VN', '2023-03-03', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Hải Phòng', N'Phường Hồng Bàng', N'9 Điện Biên Phủ', N'Health and wellness', NULL),
(N'D3', N'Phan Tuấn Kiệt', N'CCCD', N'ENC_ID_D3_3', N'Vietnam', NULL, '2026-11-14 15:50:00', 1, '2010-05-26', N'Male', N'VN', N'VN', '2050-05-26', NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Tourism / holiday', NULL),
(N'D3', N'Phan Khánh Vy', N'Birth Certificate', N'ENC_ID_D3_4', N'Vietnam', NULL, '2026-11-14 15:50:00', 1, '2013-01-15', N'Female', N'VN', N'VN', NULL, NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Visiting family or friends', NULL),
(N'D4', N'Nguyễn Diễm Quỳnh', N'CCCD', N'ENC_ID_D4_1', N'Vietnam', NULL, '2026-11-15 16:10:00', 1, '1992-12-19', N'Female', N'VN', N'VN', '2032-12-19', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Hải Phòng', N'Phường Hồng Bàng', N'9 Điện Biên Phủ', N'Health and wellness', NULL),
(N'D4', N'Nguyễn Văn Hải', N'CCCD', N'ENC_ID_D4_2', N'Vietnam', NULL, '2026-11-15 16:10:00', 1, '1960-04-04', N'Male', N'VN', N'VN', '2000-04-04', N'Business owner', NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Tourism / holiday', NULL),
(N'D4', N'Trần Thị Sen', N'CCCD', N'ENC_ID_D4_3', N'Vietnam', NULL, '2026-11-15 16:10:00', 1, '1962-09-09', N'Female', N'VN', N'VN', '2002-09-09', N'Accountant', NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Visiting family or friends', NULL),
(N'D5', N'Trương Gia Bình', N'CCCD', N'ENC_ID_D5_1', N'Vietnam', NULL, '2026-11-12 14:00:00', 1, '1977-07-01', N'Male', N'VN', N'VN', '2017-07-01', N'Business owner', NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Tourism / holiday', NULL),
(N'D5', N'Mạc Thị Thanh Thảo', N'CCCD', N'ENC_ID_D5_2', N'Vietnam', NULL, '2026-11-12 14:00:00', 1, '1980-12-12', N'Female', N'VN', N'VN', '2020-12-12', N'Accountant', NULL, N'Kinh', N'Permanent', N'VN', N'Khánh Hòa', N'Phường Nha Trang', N'33 Trần Phú', N'Visiting family or friends', NULL),
(N'A2', N'Đinh Thị Hoa', N'CCCD', N'ENC_ID_A2_1', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1994-06-06', N'Female', N'VN', N'VN', '2034-06-06', N'Doctor', NULL, N'Kinh', N'Permanent', N'VN', N'Huế', N'Phường Phú Hội', N'5 Lê Lợi', N'Tourism / holiday', NULL),
(N'A2', N'Kiều Minh Hiếu', N'CCCD', N'ENC_ID_A2_2', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1993-02-02', N'Male', N'VN', N'VN', '2033-02-02', N'Designer', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Health and wellness', NULL),
(N'A3', N'Trịnh Văn Long', N'CCCD', N'ENC_ID_A3_1', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1983-01-20', N'Male', N'VN', N'VN', '2023-01-20', N'Designer', NULL, N'Kinh', N'Permanent', N'VN', N'Hà Nội', N'Phường Cầu Giấy', N'12 Trần Thái Tông', N'Health and wellness', NULL),
(N'A3', N'Cao Thị Bích', N'CCCD', N'ENC_ID_A3_2', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1985-05-05', N'Female', N'VN', N'VN', '2025-05-05', N'Civil servant', NULL, N'Kinh', N'Permanent', N'VN', N'Thành phố Hồ Chí Minh', N'Phường Bến Nghé', N'45 Lê Thánh Tôn', N'Tourism / holiday', NULL),
(N'A3', N'Trịnh Bảo Châu', N'CCCD', N'ENC_ID_A3_3', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '2011-10-10', N'Female', N'VN', N'VN', '2051-10-10', NULL, NULL, N'Kinh', N'Permanent', N'VN', N'Đà Nẵng', N'Phường Hải Châu', N'78 Bạch Đằng', N'Visiting family or friends', NULL),
(N'A6', N'Dương Bảo Ngọc', N'CCCD', N'ENC_ID_A6_1', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1987-05-09', N'Female', N'VN', N'VN', '2027-05-09', N'Software engineer', NULL, N'Kinh', N'Permanent', N'VN', N'Hải Phòng', N'Phường Hồng Bàng', N'9 Điện Biên Phủ', N'Tourism / holiday', NULL),
(N'A6', N'Quách Hữu Phước', N'CCCD', N'ENC_ID_A6_2', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1985-10-23', N'Male', N'VN', N'VN', '2025-10-23', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Health and wellness', NULL),
(N'A7', N'Cao Minh Tuấn', N'CCCD', N'ENC_ID_A7_1', N'Vietnam', NULL, '2026-11-16 08:50:00', 0, '1995-10-15', N'Male', N'VN', N'VN', '2035-10-15', N'Teacher', NULL, N'Kinh', N'Permanent', N'VN', N'Cần Thơ', N'Phường Ninh Kiều', N'102 Nguyễn Trãi', N'Health and wellness', NULL);

INSERT INTO dbo.residence_declaration (room_booking_id, guest_name, id_type, id_number_encrypted, id_number_hash, nationality,
        declared_date, reported_to_authority, date_of_birth, gender, nationality_code, issuing_country_code, document_expiry_date,
        visa_status, visa_number_encrypted, visa_expiry_date, occupation, workplace, phone, ethnicity, residence_type,
        address_country_code, address_province, address_ward, address_detail, stay_reason, temporary_residence_until)
SELECT st.room_booking_id, d.guest_name, d.id_type, d.id_number_encrypted, NULL, d.nationality,
       d.declared_date, d.reported_to_authority, d.date_of_birth, d.gender, d.nationality_code, d.issuing_country_code,
       d.document_expiry_date, NULL, NULL, NULL, d.occupation, d.workplace, NULL, d.ethnicity, d.residence_type,
       d.address_country_code, d.address_province, d.address_ward, d.address_detail, d.stay_reason, d.temporary_residence_until
FROM #src_decl d
JOIN #stay st ON st.k = d.k;


-- ============================================================================================================
-- 6. THANH TOÁN LÚC ĐẶT PHÒNG (booking_payment) — cọc 50% / trả đủ; số dư thu bằng tiền mặt lúc check-in
-- ============================================================================================================
CREATE TABLE #src_pay (k VARCHAR(8), payment_option NVARCHAR(20), payment_method NVARCHAR(30), paid_at DATETIME2,
                       transaction_ref NVARCHAR(60));
INSERT INTO #src_pay (k, payment_option, payment_method, paid_at, transaction_ref) VALUES
(N'H1', N'Full', N'VNPay', '2026-10-26 10:08:00', N'VNP2610261008-H1'),
(N'H2', N'Deposit', N'Credit Card', '2026-10-27 10:11:00', N'CC-2610271011-H2'),
(N'H2', 'Balance', 'Cash', '2026-11-10 14:30:00', N'DESK-CASH-2611101430-H2'),
(N'H3', N'Full', N'Credit Card', '2026-10-29 10:14:00', N'CC-2610291014-H3'),
(N'H4', N'Full', N'Bank Transfer', '2026-10-29 10:17:00', N'BANK-2610291017-H4'),
(N'H5', N'Deposit', N'VNPay', '2026-10-31 10:20:00', N'VNP2610311020-H5'),
(N'H5', 'Balance', 'Cash', '2026-11-14 15:25:00', N'DESK-CASH-2611141525-H5'),
(N'H6', N'Full', N'VNPay', '2026-10-31 10:23:00', N'VNP2610311023-H6'),
(N'I1', N'Deposit', N'VNPay', '2026-10-31 10:26:00', N'VNP2610311026-I1'),
(N'I1', 'Balance', 'Cash', '2026-11-14 15:00:00', N'DESK-CASH-2611141500-I1'),
(N'I2', N'Full', N'VNPay', '2026-11-01 10:29:00', N'VNP2611011029-I2'),
(N'I3', N'Deposit', N'Bank Transfer', '2026-10-30 10:32:00', N'BANK-2610301032-I3'),
(N'I3', 'Balance', 'Cash', '2026-11-13 15:45:00', N'DESK-CASH-2611131545-I3'),
(N'I4', N'Full', N'Bank Transfer', '2026-11-01 10:35:00', N'BANK-2611011035-I4'),
(N'I5', N'Full', N'Credit Card', '2026-10-31 10:38:00', N'CC-2610311038-I5'),
(N'I6', N'Deposit', N'Credit Card', '2026-10-31 10:41:00', N'CC-2610311041-I6'),
(N'I6', 'Balance', 'Cash', '2026-11-14 13:20:00', N'DESK-CASH-2611141320-I6'),
(N'I7', N'Full', N'VNPay', '2026-11-01 10:44:00', N'VNP2611011044-I7'),
(N'I8', N'Deposit', N'VNPay', '2026-10-31 10:47:00', N'VNP2610311047-I8'),
(N'I8', 'Balance', 'Cash', '2026-11-14 16:00:00', N'DESK-CASH-2611141600-I8'),
(N'D1', N'Deposit', N'VNPay', '2026-10-30 10:50:00', N'VNP2610301050-D1'),
(N'D1', 'Balance', 'Cash', '2026-11-13 14:55:00', N'DESK-CASH-2611131455-D1'),
(N'D2', N'Full', N'VNPay', '2026-10-31 10:53:00', N'VNP2610311053-D2'),
(N'D3', N'Full', N'Bank Transfer', '2026-10-31 10:56:00', N'BANK-2610311056-D3'),
(N'D4', N'Full', N'Credit Card', '2026-11-01 10:59:00', N'CC-2611011059-D4'),
(N'D5', N'Deposit', N'Credit Card', '2026-10-29 10:02:00', N'CC-2610291002-D5'),
(N'D5', 'Balance', 'Cash', '2026-11-12 13:40:00', N'DESK-CASH-2611121340-D5'),
(N'A1', N'Deposit', N'VNPay', '2026-11-02 10:05:00', N'VNP2611021005-A1'),
(N'A2', N'Full', N'VNPay', '2026-11-02 10:08:00', N'VNP2611021008-A2'),
(N'A3', N'Full', N'Bank Transfer', '2026-11-02 10:11:00', N'BANK-2611021011-A3'),
(N'A4', N'Deposit', N'VNPay', '2026-11-02 10:14:00', N'VNP2611021014-A4'),
(N'A5', N'Full', N'Credit Card', '2026-11-02 10:17:00', N'CC-2611021017-A5'),
(N'A6', N'Full', N'Bank Transfer', '2026-11-02 10:20:00', N'BANK-2611021020-A6'),
(N'A7', N'Deposit', N'VNPay', '2026-11-02 10:23:00', N'VNP2611021023-A7'),
(N'F1', N'Full', N'VNPay', '2026-11-03 10:26:00', N'VNP2611031026-F1'),
(N'F2', N'Deposit', N'Credit Card', '2026-11-04 10:29:00', N'CC-2611041029-F2'),
(N'F3', N'Full', N'Credit Card', '2026-11-06 10:32:00', N'CC-2611061032-F3'),
(N'F4', N'Deposit', N'Credit Card', '2026-11-08 10:35:00', N'CC-2611081035-F4'),
(N'X1', N'Deposit', N'VNPay', '2026-11-03 10:38:00', N'VNP2611031038-X1'),
(N'X2', N'Deposit', N'VNPay', '2026-10-31 10:41:00', N'VNP2610311041-X2');

INSERT INTO dbo.booking_payment (booking_id, payment_option, payment_method, amount, payment_status, transaction_ref,
                                 failure_reason, paid_at, created_at)
SELECT st.booking_id, p.payment_option, p.payment_method,
       CASE p.payment_option
            WHEN N'Full' THEN b.total_cost
            WHEN N'Deposit' THEN ROUND(b.total_cost * 0.5, 0)
            ELSE b.total_cost - ROUND(b.total_cost * 0.5, 0) END,
       N'Completed', p.transaction_ref, NULL, p.paid_at, DATEADD(MINUTE, -3, p.paid_at)
FROM #src_pay p
JOIN #stay st ON st.k = p.k
JOIN dbo.booking b ON b.booking_id = st.booking_id;


-- ============================================================================================================
-- 7. FOLIO (BR-07) — mở lúc check-in; các khoản thanh toán lúc đặt được sao chép sang payment (loại Deposit) như CheckInServiceImpl
-- ============================================================================================================
INSERT INTO dbo.folio (room_booking_id, total_package_cost, total_extra_spa, total_extra_fb, total_minibar, total_laundry,
                       booking_paid, deposit_paid, balance_due, folio_status, generated_at)
SELECT st.room_booking_id, st.total_cost, 0, 0, 0, 0, 0, 0, 0,
       CASE WHEN st.status = N'Checked-Out' THEN N'Paid' ELSE N'Open' END, st.ci_actual
FROM #stay st
WHERE st.status IN (N'Checked-In', N'Checked-Out');

CREATE TABLE #folio (k VARCHAR(8) PRIMARY KEY, folio_id INT, room_booking_id INT);
INSERT INTO #folio
SELECT st.k, f.folio_id, st.room_booking_id
FROM #stay st JOIN dbo.folio f ON f.room_booking_id = st.room_booking_id;

INSERT INTO dbo.payment (folio_id, payment_type, amount, payment_method, gateway_ref, payment_status, paid_at)
SELECT f.folio_id, N'Deposit', bp.amount, bp.payment_method, bp.transaction_ref, bp.payment_status, bp.paid_at
FROM #folio f
JOIN #stay st ON st.k = f.k
JOIN dbo.booking_payment bp ON bp.booking_id = st.booking_id AND bp.payment_status = N'Completed';


-- ============================================================================================================
-- 8. SPA (Module 3) — buổi trong gói (is_extra = 0) và buổi mua thêm tính vào phòng (is_extra = 1, folio_line_item M3)
-- ============================================================================================================
CREATE TABLE #src_spa (sk VARCHAR(8) PRIMARY KEY, k VARCHAR(8), who NVARCHAR(150), spa_service_id INT, session_date DATE,
                       start_hm VARCHAR(5), status NVARCHAR(30), is_extra BIT, room_id INT, therapist_id INT,
                       cancel_role NVARCHAR(20), cancel_code NVARCHAR(30), cancel_text NVARCHAR(500), close_src NVARCHAR(20));
INSERT INTO #src_spa (sk, k, who, spa_service_id, session_date, start_hm, status, is_extra, room_id, therapist_id, cancel_role, cancel_code, cancel_text, close_src) VALUES
('S1', N'H2', N'B', 10, '2026-11-11', '15:00', N'Completed', 1, 1, 2, NULL, NULL, NULL, NULL),
('S2', N'H3', N'B', 1, '2026-11-13', '10:00', N'Completed', 0, 1, 10, NULL, NULL, NULL, NULL),
('S3', N'H3', N'D:Oliver Wilson', 5, '2026-11-13', '10:00', N'Completed', 0, 3, 16, NULL, NULL, NULL, NULL),
('S4', N'H3', N'B', 11, '2026-11-14', '16:00', N'Completed', 0, 2, 19, NULL, NULL, NULL, NULL),
('S5', N'H4', N'B', 7, '2026-11-13', '11:00', N'Completed', 0, 11, 16, NULL, NULL, NULL, NULL),
('S6', N'H4', N'D:Yuki Tanaka', 7, '2026-11-13', '11:00', N'Completed', 0, 11, 22, NULL, NULL, NULL, NULL),
('S7', N'I1', N'B', 1, '2026-11-14', '18:00', N'Completed', 0, 5, 29, NULL, NULL, NULL, NULL),
('S8', N'I1', N'P:jane', 5, '2026-11-15', '10:30', N'Completed', 0, 10, 29, NULL, NULL, NULL, NULL),
('S9', N'I1', N'B', 11, '2026-11-15', '15:00', N'Completed', 0, 2, 21, NULL, NULL, NULL, NULL),
('S10', N'I1', N'B', 1, '2026-11-16', '10:00', N'Completed', 0, 1, 28, NULL, NULL, NULL, NULL),
('S11', N'I1', N'P:jane', 5, '2026-11-16', '11:00', N'Completed', 0, 10, 2, NULL, NULL, NULL, NULL),
('S12', N'I1', N'B', 2, '2026-11-16', '15:00', N'Completed', 1, 6, 26, NULL, NULL, NULL, NULL),
('S13', N'I2', N'B', 4, '2026-11-15', '18:30', N'Completed', 0, 1, 19, NULL, NULL, NULL, NULL),
('S14', N'I2', N'D:Đoàn Thị Phương', 4, '2026-11-15', '18:30', N'Completed', 0, 4, 13, NULL, NULL, NULL, NULL),
('S15', N'I2', N'B', 4, '2026-11-16', '16:00', N'Scheduled', 0, 1, 17, NULL, NULL, NULL, NULL),
('S16', N'I2', N'D:Đoàn Thị Phương', 4, '2026-11-16', '16:00', N'Scheduled', 0, 4, 14, NULL, NULL, NULL, NULL),
('S17', N'I3', N'B', 10, '2026-11-14', '11:00', N'Completed', 1, 1, 9, NULL, NULL, NULL, NULL),
('S18', N'I3', N'D:Lê Thị Mai', 3, '2026-11-15', '14:00', N'Completed', 1, 3, 21, NULL, NULL, NULL, NULL),
('S19', N'I3', N'B', 9, '2026-11-16', '17:30', N'Scheduled', 1, 1, 27, NULL, NULL, NULL, NULL),
('S20', N'I4', N'B', 11, '2026-11-15', '17:00', N'Completed', 0, 2, 16, NULL, NULL, NULL, NULL),
('S21', N'I4', N'B', 7, '2026-11-16', '10:00', N'Scheduled', 0, 11, 22, NULL, NULL, NULL, NULL),
('S22', N'I4', N'D:Hồ Thị Thanh Tâm', 7, '2026-11-16', '10:00', N'Scheduled', 0, 11, 25, NULL, NULL, NULL, NULL),
('S23', N'I5', N'B', 2, '2026-11-15', '10:00', N'Completed', 1, 2, 14, NULL, NULL, NULL, NULL),
('S24', N'I5', N'D:Laura Carter', 2, '2026-11-15', '10:00', N'Completed', 1, 6, 26, NULL, NULL, NULL, NULL),
('S25', N'I5', N'B', 6, '2026-11-16', '14:00', N'Scheduled', 1, 2, 29, NULL, NULL, NULL, NULL),
('S26', N'I6', N'B', 7, '2026-11-15', '11:00', N'Completed', 0, 11, 23, NULL, NULL, NULL, NULL),
('S27', N'I6', N'D:Antoine Dubois', 7, '2026-11-15', '11:00', N'Completed', 0, 11, 11, NULL, NULL, NULL, NULL),
('S28', N'I6', N'B', 5, '2026-11-16', '10:30', N'Scheduled', 0, 3, 19, NULL, NULL, NULL, NULL),
('S29', N'I6', N'D:Antoine Dubois', 1, '2026-11-16', '10:30', N'Scheduled', 0, 5, 16, NULL, NULL, NULL, NULL),
('S30', N'I7', N'B', 8, '2026-11-16', '16:00', N'Scheduled', 1, 5, 11, NULL, NULL, NULL, NULL),
('S31', N'I8', N'B', 1, '2026-11-14', '17:30', N'Completed', 0, 1, 23, NULL, NULL, NULL, NULL),
('S32', N'I8', N'D:Bùi Quốc Việt', 1, '2026-11-14', '17:30', N'Completed', 0, 4, 8, NULL, NULL, NULL, NULL),
('S33', N'I8', N'B', 5, '2026-11-15', '11:00', N'No-Show', 0, 3, 20, NULL, NULL, NULL, NULL),
('S34', N'I8', N'D:Bùi Quốc Việt', 11, '2026-11-15', '16:00', N'Cancelled', 0, 2, 27, NULL, NULL, NULL, NULL),
('S35', N'I8', N'B', 1, '2026-11-16', '13:30', N'Scheduled', 0, 1, 23, NULL, NULL, NULL, NULL),
('S36', N'D1', N'B', 1, '2026-11-13', '18:00', N'Completed', 0, 1, 30, NULL, NULL, NULL, NULL),
('S37', N'D1', N'D:Vương Thị Hồng', 5, '2026-11-14', '11:00', N'Completed', 0, 3, 18, NULL, NULL, NULL, NULL),
('S38', N'D1', N'B', 1, '2026-11-15', '10:00', N'Completed', 0, 1, 17, NULL, NULL, NULL, NULL),
('S39', N'D1', N'B', 2, '2026-11-15', '15:30', N'Completed', 1, 9, 18, NULL, NULL, NULL, NULL),
('S40', N'D2', N'B', 9, '2026-11-15', '16:00', N'Completed', 1, 1, 24, NULL, NULL, NULL, NULL),
('S41', N'D3', N'B', 1, '2026-11-15', '10:00', N'Completed', 0, 4, 11, NULL, NULL, NULL, NULL),
('S42', N'D3', N'D:Đinh Thị Lệ', 5, '2026-11-15', '10:00', N'Completed', 0, 3, 23, NULL, NULL, NULL, NULL),
('S43', N'D3', N'D:Phan Tuấn Kiệt', 11, '2026-11-15', '14:00', N'Completed', 0, 2, 12, NULL, NULL, NULL, NULL),
('S44', N'D3', N'B', 10, '2026-11-16', '14:00', N'Scheduled', 1, 4, 17, NULL, NULL, NULL, NULL),
('S45', N'D5', N'B', 4, '2026-11-13', '17:30', N'Completed', 0, 1, 24, NULL, NULL, NULL, NULL),
('S46', N'D5', N'D:Mạc Thị Thanh Thảo', 4, '2026-11-13', '17:30', N'Completed', 0, 4, 30, NULL, NULL, NULL, NULL),
('S47', N'D5', N'B', 4, '2026-11-14', '17:30', N'Completed', 0, 5, 20, NULL, NULL, NULL, NULL),
('S48', N'D5', N'D:Mạc Thị Thanh Thảo', 4, '2026-11-14', '17:30', N'Completed', 0, 7, 14, NULL, NULL, NULL, NULL),
('S49', N'D5', N'B', 10, '2026-11-14', '11:30', N'Completed', 1, 4, 27, NULL, NULL, NULL, NULL),
('S50', N'D5', N'B', 2, '2026-11-15', '11:00', N'Completed', 1, 9, 17, NULL, NULL, NULL, NULL),
('S51', N'D5', N'D:Mạc Thị Thanh Thảo', 6, '2026-11-15', '14:30', N'Completed', 1, 6, 9, NULL, NULL, NULL, NULL),
('S52', N'I3', N'D:Võ Thanh Bình', 10, '2026-11-16', '10:00', N'Scheduled', 1, 4, 13, NULL, NULL, NULL, NULL),
('S53', N'I3', N'D:Lê Thị Mai', 8, '2026-11-14', '15:00', N'Completed', 1, 1, 16, NULL, NULL, NULL, N'RECEPTION'),
('S54', N'I7', N'B', 4, '2026-11-16', '09:30', N'Completed', 1, 1, 25, NULL, NULL, NULL, NULL),
('S55', N'I4', N'D:Hồ Thị Thanh Tâm', 1, '2026-11-16', '15:00', N'Cancelled', 0, 1, 14, N'RECEPTION', N'THERAPIST_UNAVAILABLE', N'Therapist unavailable today; guest offered another slot', NULL),
('S56', N'I1', N'B', 5, '2026-11-28', '18:00', N'Scheduled', 0, 3, 30, NULL, NULL, NULL, NULL),
('S57', N'I1', N'P:jane', 1, '2026-11-28', '18:00', N'Scheduled', 0, 1, 9, NULL, NULL, NULL, NULL),
('S58', N'I2', N'B', 4, '2026-11-17', '11:00', N'Scheduled', 0, 1, 12, NULL, NULL, NULL, NULL),
('S59', N'I2', N'D:Đoàn Thị Phương', 4, '2026-11-17', '11:00', N'Scheduled', 0, 4, 18, NULL, NULL, NULL, NULL),
('S60', N'I6', N'B', 2, '2026-11-17', '15:00', N'Scheduled', 1, 2, 16, NULL, NULL, NULL, NULL),
('S61', N'I4', N'B', 9, '2026-11-17', '16:00', N'Scheduled', 1, 1, 2, NULL, NULL, NULL, NULL);

CREATE TABLE #sess (sk VARCHAR(8) PRIMARY KEY, session_id INT NOT NULL);

;WITH s AS (
    SELECT x.*, st.room_booking_id, st.guest_profile_id AS booker_profile, st.booker_account_id,
           sv.duration_minutes, sv.price, sv.service_name,
           CAST(CONCAT(CONVERT(VARCHAR(10), x.session_date, 23), 'T', x.start_hm, ':00') AS DATETIME2) AS start_time
    FROM #src_spa x
    JOIN #stay st ON st.k = x.k
    JOIN dbo.spa_service sv ON sv.spa_service_id = x.spa_service_id
),
s2 AS (
    SELECT s.*, DATEADD(MINUTE, s.duration_minutes, s.start_time) AS end_time,
           -- người nhận liệu trình
           CASE WHEN s.who = 'B' THEN s.booker_profile
                WHEN s.who LIKE 'P:%' THEN (SELECT gp.guest_profile_id FROM dbo.account a JOIN dbo.guest_profile gp ON gp.account_id = a.account_id
                                            WHERE a.email = CONCAT(SUBSTRING(s.who, 3, 50), N'@guest.com')) END AS recipient_profile,
           CASE WHEN s.who LIKE 'D:%' THEN (SELECT TOP 1 d.declaration_id FROM dbo.residence_declaration d
                                            WHERE d.room_booking_id = s.room_booking_id AND d.guest_name = SUBSTRING(s.who, 3, 150)) END AS recipient_decl
    FROM s
)
MERGE dbo.spa_session AS t
USING s2 AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (room_booking_id, recipient_guest_profile_id, recipient_declaration_id, spa_service_id, therapist_account_id,
            treatment_room_id, session_date, start_time, end_time, session_status, is_extra, payment_mode, gateway_txn_ref,
            hold_expires_at, charge_amount, notes, completed_at,
            booked_by_guest_profile_id, booked_by_declaration_id, booked_by_account_id,
            outcome_recorded_at, outcome_by_account_id, outcome_source, outcome_correction_reason,
            cancelled_at, cancelled_by_account_id, cancelled_by_role, cancel_reason_code, cancel_reason_text, cancel_note)
    VALUES (c.room_booking_id, c.recipient_profile, c.recipient_decl, c.spa_service_id, c.therapist_id,
            c.room_id, c.session_date, c.start_time, c.end_time, c.status, c.is_extra,
            CASE WHEN c.is_extra = 1 THEN N'ROOM' END, NULL, NULL, CASE WHEN c.is_extra = 1 THEN c.price END, NULL,
            CASE WHEN c.status = N'Completed' THEN DATEADD(MINUTE, 5, c.end_time) END,
            -- người đặt: lễ tân đặt hộ I7 (booked_by_account_id = Thông), còn lại do chính khách đặt
            CASE WHEN c.k = 'I7' THEN NULL ELSE c.booker_profile END, NULL,
            CASE WHEN c.k = 'I7' THEN (SELECT account_id FROM dbo.account WHERE email = N'robert@staff.com') ELSE c.booker_account_id END,
            CASE WHEN c.status IN (N'Completed', N'No-Show')
                 THEN CASE WHEN c.status = N'Completed' THEN DATEADD(MINUTE, 5, c.end_time) ELSE DATEADD(MINUTE, 20, c.start_time) END END,
            CASE WHEN c.status IN (N'Completed', N'No-Show')
                 THEN CASE WHEN c.close_src = N'RECEPTION' THEN (SELECT account_id FROM dbo.account WHERE email = N'robert@staff.com')
                           ELSE c.therapist_id END END,
            CASE WHEN c.status IN (N'Completed', N'No-Show') THEN COALESCE(c.close_src, N'THERAPIST') END, NULL,
            CASE WHEN c.status = N'Cancelled' THEN DATEADD(DAY, -1, c.start_time) END,
            CASE WHEN c.status = N'Cancelled'
                 THEN CASE WHEN c.cancel_role = N'RECEPTION' THEN (SELECT account_id FROM dbo.account WHERE email = N'robert@staff.com')
                           ELSE c.booker_account_id END END,
            CASE WHEN c.status = N'Cancelled' THEN COALESCE(c.cancel_role, N'GUEST') END,
            CASE WHEN c.status = N'Cancelled' THEN COALESCE(c.cancel_code, N'GUEST_REQUEST') END,
            CASE WHEN c.status = N'Cancelled' THEN c.cancel_text END, NULL)
OUTPUT c.sk, inserted.session_id INTO #sess (sk, session_id);


-- ============================================================================================================
-- 9. F&B GỌI THÊM (Module 4) — ROOM ghi vào folio; PAY_AT_USE trả ngay (payment Point of Use) — mỗi đơn có dòng phí M4
-- ============================================================================================================
CREATE TABLE #src_xfb (ref VARCHAR(8) PRIMARY KEY, k VARCHAR(8), order_date DATE, hm VARCHAR(5), order_status NVARCHAR(50),
                       payment_mode NVARCHAR(20), gateway_txn_ref NVARCHAR(100));
CREATE TABLE #src_xfb_item (ref VARCHAR(8), menu_item_id INT, quantity INT);
INSERT INTO #src_xfb (ref, k, order_date, hm, order_status, payment_mode, gateway_txn_ref) VALUES
(N'XF01', N'H2', '2026-11-11', '20:00', N'Delivered', N'ROOM', NULL),
(N'XF02', N'I2', '2026-11-15', '19:30', N'Delivered', N'ROOM', NULL),
(N'XF03', N'I3', '2026-11-14', '20:00', N'Delivered', N'ROOM', NULL),
(N'XF04', N'I3', '2026-11-16', '19:00', N'Ordered', N'ROOM', NULL),
(N'XF05', N'I5', '2026-11-15', '21:00', N'Delivered', N'ROOM', NULL),
(N'XF06', N'I6', '2026-11-15', '20:30', N'Delivered', N'ROOM', NULL),
(N'XF07', N'I8', '2026-11-15', '19:45', N'Delivered', N'ROOM', NULL),
(N'XF08', N'D1', '2026-11-14', '19:30', N'Delivered', N'ROOM', NULL),
(N'XF09', N'D2', '2026-11-15', '20:00', N'Delivered', N'PAY_AT_USE', N'SEPAY-DEMO-261115-XF09'),
(N'XF10', N'D2', '2026-11-15', '21:30', N'Delivered', N'ROOM', NULL),
(N'XF11', N'D3', '2026-11-15', '20:00', N'Delivered', N'ROOM', NULL),
(N'XF12', N'D5', '2026-11-13', '20:30', N'Delivered', N'ROOM', NULL),
(N'XF13', N'D5', '2026-11-14', '21:00', N'Delivered', N'ROOM', NULL),
(N'XF14', N'D5', '2026-11-15', '13:00', N'Delivered', N'PAY_AT_USE', N'SEPAY-DEMO-261115-XF14'),
(N'XF15', N'I1', '2026-11-16', '12:30', N'Delivered', N'ROOM', NULL),
(N'XF16', N'I2', '2026-11-16', '13:00', N'Preparing', N'ROOM', NULL),
(N'XF17', N'I4', '2026-11-16', '12:00', N'Ordered', N'ROOM', NULL),
(N'XF18', N'I5', '2026-11-16', '14:00', N'Ordered', N'ROOM', NULL),
(N'XF19', N'I6', '2026-11-16', '11:30', N'Delivered', N'ROOM', NULL),
(N'XF20', N'I7', '2026-11-16', '10:30', N'Cancelled', N'ROOM', NULL),
(N'XF21', N'I8', '2026-11-16', '09:30', N'Returned', N'ROOM', NULL),
(N'XF22', N'I3', '2026-11-16', '18:00', N'Pending Payment', N'PAY_AT_USE', N'SEPAY-DEMO-261116-XF22');
INSERT INTO #src_xfb_item (ref, menu_item_id, quantity) VALUES
(N'XF01', 121, 2),
(N'XF02', 121, 1),
(N'XF02', 123, 1),
(N'XF02', 133, 2),
(N'XF03', 134, 2),
(N'XF03', 140, 2),
(N'XF04', 131, 2),
(N'XF04', 136, 1),
(N'XF05', 229, 2),
(N'XF05', 137, 1),
(N'XF06', 228, 2),
(N'XF06', 230, 1),
(N'XF07', 231, 1),
(N'XF07', 233, 1),
(N'XF08', 132, 2),
(N'XF08', 134, 1),
(N'XF09', 131, 2),
(N'XF09', 135, 1),
(N'XF10', 140, 2),
(N'XF11', 139, 2),
(N'XF11', 137, 1),
(N'XF11', 131, 4),
(N'XF12', 228, 1),
(N'XF12', 227, 1),
(N'XF13', 140, 2),
(N'XF13', 133, 2),
(N'XF14', 138, 1),
(N'XF14', 131, 2),
(N'XF15', 131, 2),
(N'XF15', 134, 1),
(N'XF15', 135, 1),
(N'XF16', 139, 2),
(N'XF16', 131, 2),
(N'XF17', 131, 2),
(N'XF17', 140, 2),
(N'XF18', 136, 2),
(N'XF18', 131, 3),
(N'XF19', 133, 2),
(N'XF19', 140, 2),
(N'XF20', 133, 1),
(N'XF21', 131, 1),
(N'XF22', 132, 2),
(N'XF22', 134, 2);

CREATE TABLE #xo (ref VARCHAR(8) PRIMARY KEY, extra_fb_order_id INT NOT NULL);

;WITH s AS (
    SELECT x.*, st.room_booking_id, st.guest_profile_id,
           CAST(CONCAT(CONVERT(VARCHAR(10), x.order_date, 23), 'T', x.hm, ':00') AS DATETIME2) AS order_time,
           (SELECT SUM(mi.price * i.quantity) FROM #src_xfb_item i JOIN dbo.menu_item mi ON mi.menu_item_id = i.menu_item_id
            WHERE i.ref = x.ref) AS total
    FROM #src_xfb x JOIN #stay st ON st.k = x.k
)
MERGE dbo.extra_fb_order AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (room_booking_id, ordered_by_guest_profile_id, order_date, order_time, total_amount, order_status, payment_mode,
            gateway_txn_ref)
    VALUES (c.room_booking_id, c.guest_profile_id, c.order_date, c.order_time, c.total, c.order_status, c.payment_mode,
            c.gateway_txn_ref)
OUTPUT c.ref, inserted.extra_fb_order_id INTO #xo (ref, extra_fb_order_id);

INSERT INTO dbo.extra_fb_order_item (extra_fb_order_id, menu_item_id, quantity, item_price_at_order)
SELECT xo.extra_fb_order_id, i.menu_item_id, i.quantity, mi.price
FROM #src_xfb_item i
JOIN #xo xo ON xo.ref = i.ref
JOIN dbo.menu_item mi ON mi.menu_item_id = i.menu_item_id;


-- ============================================================================================================
-- 10. MINIBAR & GIẶT ỦI (Module 6) — mỗi lần ghi nhận = một dòng phí M6 trong folio (billing_status = Billed)
-- ============================================================================================================
CREATE TABLE #src_mini (ref VARCHAR(8), k VARCHAR(8), item_code NVARCHAR(30), quantity INT, recorded_at DATETIME2);
INSERT INTO #src_mini (ref, k, item_code, quantity, recorded_at) VALUES
(N'MB01', N'H1', N'MB-HEINEKEN-BEER', 2, '2026-11-10 08:30:00'),
(N'MB02', N'H2', N'MB-WHITE-WINE', 1, '2026-11-12 09:00:00'),
(N'MB02', N'H2', N'MB-DARK-CHOCOLATE', 1, '2026-11-12 09:00:00'),
(N'MB03', N'I1', N'MB-COCONUT-WATER', 2, '2026-11-15 09:20:00'),
(N'MB03', N'I1', N'MB-ARTISAN-SNACK', 1, '2026-11-15 09:20:00'),
(N'MB04', N'I2', N'MB-RED-WINE', 1, '2026-11-16 08:40:00'),
(N'MB04', N'I2', N'MB-MINERAL-WATER', 2, '2026-11-16 08:40:00'),
(N'MB05', N'I3', N'MB-HEINEKEN-BEER', 4, '2026-11-15 09:10:00'),
(N'MB05', N'I3', N'MB-ORANGE-JUICE', 2, '2026-11-15 09:10:00'),
(N'MB06', N'I5', N'MB-MOET-CHAMPAGNE', 1, '2026-11-15 09:30:00'),
(N'MB06', N'I5', N'MB-DARK-CHOCOLATE', 1, '2026-11-15 09:30:00'),
(N'MB07', N'I6', N'MB-MOET-CHAMPAGNE', 2, '2026-11-15 09:00:00'),
(N'MB07', N'I6', N'AM-BATH-SALT', 1, '2026-11-15 09:00:00'),
(N'MB08', N'D1', N'MB-COCONUT-WATER', 3, '2026-11-15 09:15:00'),
(N'MB08', N'D1', N'MB-DETOX-TEA', 1, '2026-11-15 09:15:00'),
(N'MB09', N'D2', N'MB-CRAFT-IPA', 2, '2026-11-15 09:20:00'),
(N'MB10', N'D3', N'MB-ENERGY-DRINK', 2, '2026-11-15 09:25:00'),
(N'MB10', N'D3', N'MB-MINERAL-WATER', 4, '2026-11-15 09:25:00'),
(N'MB11', N'D5', N'MB-WHITE-WINE', 1, '2026-11-14 09:10:00'),
(N'MB11', N'D5', N'MB-DARK-CHOCOLATE', 2, '2026-11-14 09:10:00'),
(N'MB12', N'D5', N'AM-AROMA-OIL', 1, '2026-11-15 09:10:00'),
(N'MB12', N'D5', N'MB-HEINEKEN-BEER', 2, '2026-11-15 09:10:00'),
(N'MB13', N'I4', N'MB-ORANGE-JUICE', 2, '2026-11-16 08:50:00'),
(N'MB13', N'I4', N'AM-BATH-SALT', 1, '2026-11-16 08:50:00'),
(N'MB14', N'I7', N'MB-COCONUT-WATER', 1, '2026-11-16 08:45:00'),
(N'MB15', N'I8', N'MB-DETOX-TEA', 2, '2026-11-15 09:40:00'),
(N'MB15', N'I8', N'AM-SHAVING-KIT', 1, '2026-11-15 09:40:00'),
(N'MB16', N'I1', N'AM-AROMA-OIL', 1, '2026-11-16 09:05:00');
CREATE TABLE #src_laun (ref VARCHAR(8) PRIMARY KEY, k VARCHAR(8), service_type NVARCHAR(30), turnaround NVARCHAR(20),
                        requested_at DATETIME2, status NVARCHAR(50), delivered_at DATETIME2);
CREATE TABLE #src_laun_item (ref VARCHAR(8), garment_category NVARCHAR(50), quantity INT, multiplier DECIMAL(5,2));
INSERT INTO #src_laun (ref, k, service_type, turnaround, requested_at, status, delivered_at) VALUES
(N'LD01', N'H2', N'Wash & Fold', N'Standard', '2026-11-11 09:00:00', N'Delivered', '2026-11-12 16:00:00'),
(N'LD02', N'I1', N'Wash & Fold', N'Standard', '2026-11-16 08:50:00', N'Delivered', '2026-11-17 16:00:00'),
(N'LD03', N'I3', N'Dry Cleaning', N'Standard', '2026-11-15 10:15:00', N'Delivered', '2026-11-15 19:15:00'),
(N'LD04', N'I6', N'Express Eco-Steam', N'Express', '2026-11-16 08:30:00', N'Processing', NULL),
(N'LD05', N'D1', N'Wash & Fold', N'Standard', '2026-11-14 10:00:00', N'Delivered', '2026-11-15 17:00:00'),
(N'LD06', N'D3', N'Wash & Fold', N'Express', '2026-11-15 10:30:00', N'Delivered', '2026-11-15 18:30:00'),
(N'LD07', N'D5', N'Dry Cleaning', N'Express', '2026-11-14 09:30:00', N'Delivered', '2026-11-14 18:00:00'),
(N'LD08', N'D5', N'Express Eco-Steam', N'Standard', '2026-11-15 09:40:00', N'Delivered', '2026-11-15 19:00:00'),
(N'LD09', N'I2', N'Wash & Fold', N'Express', '2026-11-16 09:00:00', N'Processing', NULL),
(N'LD10', N'I5', N'Dry Cleaning', N'Standard', '2026-11-15 10:00:00', N'Delivered', '2026-11-15 18:00:00'),
(N'LD11', N'I8', N'Express Eco-Steam', N'Standard', '2026-11-16 09:20:00', N'Processing', NULL),
(N'LD12', N'I4', N'Wash & Fold', N'Standard', '2026-11-16 09:10:00', N'Processing', NULL);
INSERT INTO #src_laun_item (ref, garment_category, quantity, multiplier) VALUES
(N'LD01', N'Shirt / Top', 5, 0.33),
(N'LD02', N'Shirt / Top', 3, 0.33),
(N'LD02', N'Sleepwear', 2, 0.33),
(N'LD03', N'Suit / Blazer', 2, 0.8),
(N'LD03', N'Traditional Costume', 1, 0.73),
(N'LD04', N'Dress', 3, 0.6),
(N'LD04', N'Scarf & Tie', 2, 0.23),
(N'LD05', N'Shirt / Top', 3, 0.33),
(N'LD05', N'Trousers / Jeans', 2, 0.43),
(N'LD06', N'Shirt / Top', 4, 0.33),
(N'LD06', N'Underwear / Socks', 6, 0.17),
(N'LD06', N'Baby & Kids Wear', 3, 0.2),
(N'LD07', N'Suit / Blazer', 1, 0.8),
(N'LD07', N'Dress', 2, 0.6),
(N'LD08', N'Silk & Delicates', 2, 0.83),
(N'LD09', N'Shirt / Top', 2, 0.33),
(N'LD09', N'Underwear / Socks', 4, 0.17),
(N'LD10', N'Suit / Blazer', 1, 0.8),
(N'LD10', N'Dress', 1, 0.6),
(N'LD11', N'Silk & Delicates', 1, 0.83),
(N'LD12', N'Baby & Kids Wear', 4, 0.2),
(N'LD12', N'Sleepwear', 3, 0.33);

-- housekeeper ghi nhận: Hạnh (elena@staff.com)
DECLARE @elena INT = (SELECT account_id FROM dbo.account WHERE email = N'elena@staff.com');

CREATE TABLE #li (ref VARCHAR(12) PRIMARY KEY, line_item_id INT NOT NULL);

-- ===== dòng phí M3 (buổi spa mua thêm: ghi lúc đặt, một dòng mỗi buổi)
;WITH s AS (
    SELECT ss.sk, f.folio_id, sv.service_name, sp.session_id, sv.price, x.start_hm, x.session_date, st.villa_number,
           DATEADD(HOUR, -20, CAST(CONCAT(CONVERT(VARCHAR(10), x.session_date, 23), 'T', x.start_hm, ':00') AS DATETIME2)) AS charge_date
    FROM #src_spa x
    JOIN #sess ss ON ss.sk = x.sk
    JOIN dbo.spa_session sp ON sp.session_id = ss.session_id
    JOIN dbo.spa_service sv ON sv.spa_service_id = x.spa_service_id
    JOIN #stay st ON st.k = x.k
    JOIN #folio f ON f.k = x.k
    WHERE x.is_extra = 1
)
MERGE dbo.folio_line_item AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (folio_id, charge_type, description, amount, charge_date, source_module)
    VALUES (c.folio_id, N'Extra Spa Session', CONCAT(N'Spa: ', c.service_name, N' - session #', c.session_id), c.price, c.charge_date, N'M3')
OUTPUT c.sk, inserted.line_item_id INTO #li (ref, line_item_id);

-- ===== dòng phí M4 (F&B gọi thêm — cả ROOM lẫn PAY_AT_USE)
;WITH s AS (
    SELECT x.ref, f.folio_id, xo.extra_fb_order_id, o.total_amount, o.order_time, x.hm,
           (SELECT STRING_AGG(CONCAT(i.quantity, N'× ', mi.item_name), N', ') FROM #src_xfb_item i
            JOIN dbo.menu_item mi ON mi.menu_item_id = i.menu_item_id WHERE i.ref = x.ref) AS items_text
    FROM #src_xfb x
    JOIN #xo xo ON xo.ref = x.ref
    JOIN dbo.extra_fb_order o ON o.extra_fb_order_id = xo.extra_fb_order_id
    JOIN #folio f ON f.k = x.k
    WHERE x.order_status IN (N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered')   -- đơn huỷ / trả lại / chờ thanh toán chưa tính phí
)
MERGE dbo.folio_line_item AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (folio_id, charge_type, description, amount, charge_date, source_module)
    VALUES (c.folio_id, N'Extra F&B (Room Charge)',
            LEFT(CONCAT(N'EX-', c.extra_fb_order_id, N' · À la carte · ', c.items_text), 500), c.total_amount, c.order_time, N'M4')
OUTPUT c.ref, inserted.line_item_id INTO #li (ref, line_item_id);

-- PAY_AT_USE: khách đã trả ngay tại chỗ => payment 'Point of Use' (Data rule: bù trừ với dòng phí M4 ở trên)
INSERT INTO dbo.payment (folio_id, payment_type, amount, payment_method, gateway_ref, payment_status, paid_at)
SELECT f.folio_id, N'Point of Use', o.total_amount, N'VNPay', o.gateway_txn_ref, N'Completed', o.order_time
FROM #src_xfb x
JOIN #xo xo ON xo.ref = x.ref
JOIN dbo.extra_fb_order o ON o.extra_fb_order_id = xo.extra_fb_order_id
JOIN #folio f ON f.k = x.k
WHERE x.payment_mode = N'PAY_AT_USE' AND x.order_status IN (N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered');

-- ===== dòng phí M6: minibar (một dòng mỗi lần ghi nhận, giá lấy từ ancillary_item)
;WITH s AS (
    SELECT m.ref, f.folio_id, st.villa_number, MIN(m.recorded_at) AS recorded_at, SUM(m.quantity) AS units,
           SUM(m.quantity * a.unit_price) AS amount
    FROM #src_mini m
    JOIN dbo.ancillary_item a ON a.item_code = m.item_code
    JOIN #stay st ON st.k = m.k
    JOIN #folio f ON f.k = m.k
    GROUP BY m.ref, f.folio_id, st.villa_number
)
MERGE dbo.folio_line_item AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (folio_id, charge_type, description, amount, charge_date, source_module)
    VALUES (c.folio_id, N'Minibar Consumption', CONCAT(N'Minibar tiêu thụ Villa ', c.villa_number, N' (', c.units, N' món)'),
            c.amount, c.recorded_at, N'M6')
OUTPUT c.ref, inserted.line_item_id INTO #li (ref, line_item_id);

INSERT INTO dbo.minibar_consumption (room_booking_id, item_name, quantity, unit_price, recorded_at, item_code, item_category,
                                     recorded_by_account_id, submission_id, billing_status, folio_line_item_id)
SELECT st.room_booking_id, a.item_name, m.quantity, a.unit_price, m.recorded_at, m.item_code, a.item_category, @elena, NEWID(),
       N'Billed', li.line_item_id
FROM #src_mini m
JOIN dbo.ancillary_item a ON a.item_code = m.item_code
JOIN #stay st ON st.k = m.k
JOIN #li li ON li.ref = m.ref;

-- ===== dòng phí M6: giặt ủi (đơn giá laundry_pricing x hệ số loại đồ x số lượng, như ConsumptionServiceImpl)
;WITH s AS (
    SELECT l.ref, f.folio_id, st.villa_number, l.service_type, l.turnaround, l.requested_at,
           SUM(li.quantity) AS item_count,
           ROUND(SUM(CAST(lp.unit_price * li.multiplier AS DECIMAL(18,4)) * li.quantity), 0) AS total_charge
    FROM #src_laun l
    JOIN #src_laun_item li ON li.ref = l.ref
    JOIN dbo.laundry_pricing lp ON lp.service_type = l.service_type AND lp.turnaround = l.turnaround
    JOIN #stay st ON st.k = l.k
    JOIN #folio f ON f.k = l.k
    GROUP BY l.ref, f.folio_id, st.villa_number, l.service_type, l.turnaround, l.requested_at
)
MERGE dbo.folio_line_item AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (folio_id, charge_type, description, amount, charge_date, source_module)
    VALUES (c.folio_id, N'Laundry Service',
            CONCAT(N'Dịch vụ giặt ủi (', c.service_type, N' - ', c.turnaround, N') ', c.item_count, N' món - Villa ', c.villa_number),
            c.total_charge, c.requested_at, N'M6')
OUTPUT c.ref, inserted.line_item_id INTO #li (ref, line_item_id);

CREATE TABLE #lr (ref VARCHAR(8) PRIMARY KEY, laundry_id INT NOT NULL);
;WITH s AS (
    SELECT l.*, st.room_booking_id, lil.line_item_id, fli.amount AS total_charge,
           (SELECT SUM(i.quantity) FROM #src_laun_item i WHERE i.ref = l.ref) AS item_count
    FROM #src_laun l
    JOIN #stay st ON st.k = l.k
    JOIN #li lil ON lil.ref = l.ref
    JOIN dbo.folio_line_item fli ON fli.line_item_id = lil.line_item_id
)
MERGE dbo.laundry_request AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (room_booking_id, item_count, total_charge, requested_at, status, service_type, turnaround, recorded_by_account_id,
            delivered_at, delivered_by_account_id, submission_id, billing_status, folio_line_item_id)
    VALUES (c.room_booking_id, c.item_count, c.total_charge, c.requested_at, c.status, c.service_type, c.turnaround, @elena,
            c.delivered_at, CASE WHEN c.status = N'Delivered' THEN @elena END, NEWID(), N'Billed', c.line_item_id)
OUTPUT c.ref, inserted.laundry_id INTO #lr (ref, laundry_id);

INSERT INTO dbo.laundry_request_item (laundry_id, garment_category, quantity)
SELECT lr.laundry_id, i.garment_category, i.quantity
FROM #src_laun_item i JOIN #lr lr ON lr.ref = i.ref;


-- ============================================================================================================
-- 11. BỮA ĂN TRONG GÓI (Module 4, daily_meal_order) — đã giao các ngày trước, hôm nay / ngày mai đang chờ phục vụ
-- ============================================================================================================
CREATE TABLE #src_meal (ref VARCHAR(8) PRIMARY KEY, k VARCHAR(8), order_date DATE, meal_time NVARCHAR(50),
                        order_status NVARCHAR(50), ordered_at DATETIME2);
CREATE TABLE #src_meal_item (ref VARCHAR(8), menu_item_id INT, quantity INT);
INSERT INTO #src_meal (ref, k, order_date, meal_time, order_status, ordered_at) VALUES
(N'ML001', N'I1', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML002', N'I1', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML003', N'I1', '2026-11-17', N'Breakfast', N'Delivered', '2026-11-16 07:30:00'),
(N'ML004', N'I2', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML005', N'I2', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML006', N'I2', '2026-11-16', N'Lunch', N'Ready for Delivery', '2026-11-15 20:30:00'),
(N'ML007', N'I2', '2026-11-16', N'Dinner', N'Ordered', '2026-11-15 20:30:00'),
(N'ML008', N'I2', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML009', N'I3', '2026-11-13', N'Dinner', N'Delivered', '2026-11-12 20:00:00'),
(N'ML010', N'I3', '2026-11-14', N'Breakfast', N'Delivered', '2026-11-13 20:00:00'),
(N'ML011', N'I3', '2026-11-14', N'Dinner', N'Delivered', '2026-11-13 20:00:00'),
(N'ML012', N'I3', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML013', N'I3', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML014', N'I3', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML015', N'I3', '2026-11-16', N'Dinner', N'Ordered', '2026-11-15 20:30:00'),
(N'ML016', N'I3', '2026-11-16', N'Dinner', N'Cancelled', '2026-11-15 18:10:00'),
(N'ML017', N'I3', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML018', N'I4', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML019', N'I4', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML020', N'I4', '2026-11-16', N'Dinner', N'Ordered', '2026-11-15 20:30:00'),
(N'ML021', N'I4', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML022', N'I5', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML023', N'I5', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML024', N'I5', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML025', N'I6', '2026-11-14', N'Dinner', N'Delivered', '2026-11-13 20:00:00'),
(N'ML026', N'I6', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML027', N'I6', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML028', N'I6', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML029', N'I6', '2026-11-16', N'Dinner', N'Ordered', '2026-11-15 20:30:00'),
(N'ML030', N'I6', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML031', N'I7', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML032', N'I7', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML033', N'I8', '2026-11-15', N'Breakfast', N'Returned', '2026-11-14 20:00:00'),
(N'ML034', N'I8', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML035', N'I8', '2026-11-17', N'Breakfast', N'Ordered', '2026-11-16 07:30:00'),
(N'ML036', N'D1', '2026-11-14', N'Breakfast', N'Delivered', '2026-11-13 20:00:00'),
(N'ML037', N'D1', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML038', N'D1', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML039', N'D2', '2026-11-14', N'Dinner', N'Delivered', '2026-11-13 20:00:00'),
(N'ML040', N'D2', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML041', N'D2', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML042', N'D2', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML043', N'D3', '2026-11-14', N'Dinner', N'Delivered', '2026-11-13 20:00:00'),
(N'ML044', N'D3', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML045', N'D3', '2026-11-15', N'Lunch', N'Delivered', '2026-11-14 20:00:00'),
(N'ML046', N'D3', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML047', N'D3', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML048', N'D4', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00'),
(N'ML049', N'D5', '2026-11-12', N'Dinner', N'Delivered', '2026-11-11 20:00:00'),
(N'ML050', N'D5', '2026-11-13', N'Breakfast', N'Delivered', '2026-11-12 20:00:00'),
(N'ML051', N'D5', '2026-11-13', N'Lunch', N'Delivered', '2026-11-12 20:00:00'),
(N'ML052', N'D5', '2026-11-13', N'Dinner', N'Delivered', '2026-11-12 20:00:00'),
(N'ML053', N'D5', '2026-11-14', N'Breakfast', N'Delivered', '2026-11-13 20:00:00'),
(N'ML054', N'D5', '2026-11-14', N'Lunch', N'Delivered', '2026-11-13 20:00:00'),
(N'ML055', N'D5', '2026-11-14', N'Dinner', N'Delivered', '2026-11-13 20:00:00'),
(N'ML056', N'D5', '2026-11-15', N'Breakfast', N'Delivered', '2026-11-14 20:00:00'),
(N'ML057', N'D5', '2026-11-15', N'Lunch', N'Delivered', '2026-11-14 20:00:00'),
(N'ML058', N'D5', '2026-11-15', N'Dinner', N'Delivered', '2026-11-14 20:00:00'),
(N'ML059', N'D5', '2026-11-16', N'Breakfast', N'Delivered', '2026-11-15 20:30:00');
INSERT INTO #src_meal_item (ref, menu_item_id, quantity) VALUES
(N'ML001', 103, 1),
(N'ML001', 101, 1),
(N'ML002', 101, 1),
(N'ML002', 103, 1),
(N'ML003', 103, 1),
(N'ML003', 101, 1),
(N'ML004', 221, 1),
(N'ML004', 223, 1),
(N'ML005', 103, 1),
(N'ML005', 102, 1),
(N'ML006', 111, 1),
(N'ML006', 112, 1),
(N'ML007', 121, 1),
(N'ML007', 122, 1),
(N'ML008', 101, 1),
(N'ML008', 103, 1),
(N'ML009', 124, 2),
(N'ML009', 123, 2),
(N'ML010', 101, 2),
(N'ML010', 103, 2),
(N'ML011', 124, 2),
(N'ML011', 123, 2),
(N'ML012', 101, 2),
(N'ML012', 103, 2),
(N'ML013', 124, 2),
(N'ML013', 123, 2),
(N'ML014', 101, 2),
(N'ML014', 103, 2),
(N'ML015', 124, 2),
(N'ML015', 123, 2),
(N'ML016', 124, 4),
(N'ML017', 103, 2),
(N'ML017', 101, 2),
(N'ML018', 221, 2),
(N'ML018', 223, 2),
(N'ML019', 104, 2),
(N'ML019', 101, 2),
(N'ML020', 231, 2),
(N'ML020', 121, 2),
(N'ML021', 103, 2),
(N'ML021', 102, 2),
(N'ML022', 101, 2),
(N'ML022', 103, 1),
(N'ML023', 103, 2),
(N'ML023', 101, 1),
(N'ML024', 101, 2),
(N'ML024', 103, 1),
(N'ML025', 221, 1),
(N'ML025', 223, 1),
(N'ML026', 102, 1),
(N'ML026', 104, 1),
(N'ML027', 231, 1),
(N'ML027', 121, 1),
(N'ML028', 101, 1),
(N'ML028', 103, 1),
(N'ML029', 122, 1),
(N'ML029', 123, 1),
(N'ML030', 102, 1),
(N'ML030', 104, 1),
(N'ML031', 103, 1),
(N'ML032', 101, 1),
(N'ML033', 103, 1),
(N'ML033', 102, 1),
(N'ML034', 102, 1),
(N'ML034', 104, 1),
(N'ML035', 104, 1),
(N'ML035', 101, 1),
(N'ML036', 101, 1),
(N'ML036', 103, 1),
(N'ML037', 103, 1),
(N'ML037', 102, 1),
(N'ML038', 102, 1),
(N'ML038', 104, 1),
(N'ML039', 221, 1),
(N'ML039', 223, 1),
(N'ML040', 101, 1),
(N'ML040', 103, 1),
(N'ML041', 231, 1),
(N'ML041', 121, 1),
(N'ML042', 102, 1),
(N'ML042', 104, 1),
(N'ML043', 122, 2),
(N'ML043', 123, 2),
(N'ML044', 101, 2),
(N'ML044', 103, 2),
(N'ML045', 201, 2),
(N'ML045', 211, 2),
(N'ML046', 221, 2),
(N'ML046', 223, 2),
(N'ML047', 104, 2),
(N'ML047', 101, 2),
(N'ML048', 101, 2),
(N'ML048', 103, 1),
(N'ML049', 121, 1),
(N'ML049', 122, 1),
(N'ML050', 102, 1),
(N'ML050', 104, 1),
(N'ML051', 201, 1),
(N'ML051', 211, 1),
(N'ML052', 124, 1),
(N'ML052', 221, 1),
(N'ML053', 103, 1),
(N'ML053', 102, 1),
(N'ML054', 111, 1),
(N'ML054', 112, 1),
(N'ML055', 231, 1),
(N'ML055', 121, 1),
(N'ML056', 101, 1),
(N'ML056', 103, 1),
(N'ML057', 201, 1),
(N'ML057', 211, 1),
(N'ML058', 123, 1),
(N'ML058', 124, 1),
(N'ML059', 104, 1),
(N'ML059', 101, 1);

CREATE TABLE #mo (ref VARCHAR(8) PRIMARY KEY, meal_order_id INT NOT NULL);
;WITH s AS (
    SELECT m.*, st.room_booking_id, st.guest_profile_id FROM #src_meal m JOIN #stay st ON st.k = m.k
)
MERGE dbo.daily_meal_order AS t
USING s AS c ON 1 = 0
WHEN NOT MATCHED THEN
    INSERT (room_booking_id, ordered_by_guest_profile_id, order_date, meal_time, order_status, is_package_included,
            special_instructions, ordered_at)
    VALUES (c.room_booking_id, c.guest_profile_id, c.order_date, c.meal_time, c.order_status, 1, NULL, c.ordered_at)
OUTPUT c.ref, inserted.meal_order_id INTO #mo (ref, meal_order_id);

INSERT INTO dbo.meal_order_item (meal_order_id, menu_item_id, quantity, item_price_at_order)
SELECT mo.meal_order_id, i.menu_item_id, i.quantity, mi.price
FROM #src_meal_item i
JOIN #mo mo ON mo.ref = i.ref
JOIN dbo.menu_item mi ON mi.menu_item_id = i.menu_item_id;


-- ============================================================================================================
-- 12. CHỐT SỐ LIỆU FOLIO — tổng các khoản theo nguồn; folio Paid có thêm khoản Final Settlement lúc check-out
-- ============================================================================================================
-- tổng theo dòng phí (Open: ứng dụng vẫn tính lại trực tiếp từ folio_line_item; ở đây để các cột nhất quán)
UPDATE f SET
    f.total_extra_spa = x.spa, f.total_extra_fb = x.fb, f.total_minibar = x.minibar, f.total_laundry = x.laundry
FROM dbo.folio f
CROSS APPLY (SELECT
        COALESCE(SUM(CASE WHEN li.source_module = N'M3' THEN li.amount END), 0) AS spa,
        COALESCE(SUM(CASE WHEN li.source_module = N'M4' THEN li.amount END), 0) AS fb,
        COALESCE(SUM(CASE WHEN li.source_module = N'M6' AND li.charge_type LIKE N'Minibar%' THEN li.amount END), 0) AS minibar,
        COALESCE(SUM(CASE WHEN li.source_module = N'M6' AND li.charge_type LIKE N'Laundry%' THEN li.amount END), 0) AS laundry
    FROM dbo.folio_line_item li WHERE li.folio_id = f.folio_id) x;

-- đã thanh toán lúc đặt phòng (cọc / đủ / số dư thu lúc check-in)
UPDATE f SET f.booking_paid = p.paid, f.deposit_paid = p.paid
FROM dbo.folio f
CROSS APPLY (SELECT COALESCE(SUM(py.amount), 0) AS paid FROM dbo.payment py
             WHERE py.folio_id = f.folio_id AND py.payment_type = N'Deposit' AND py.payment_status = N'Completed') p;

-- khách đã trả phòng: quyết toán phần còn lại (Final Settlement) rồi balance_due = 0
INSERT INTO dbo.payment (folio_id, payment_type, amount, payment_method, gateway_ref, payment_status, paid_at)
SELECT f.folio_id, N'Final Settlement',
       f.total_package_cost + f.total_extra_spa + f.total_extra_fb + f.total_minibar + f.total_laundry
           - COALESCE((SELECT SUM(py.amount) FROM dbo.payment py WHERE py.folio_id = f.folio_id AND py.payment_status = N'Completed'), 0),
       N'Credit Card', CONCAT(N'POS-FINAL-', st.k), N'Completed', st.co_actual
FROM dbo.folio f
JOIN #folio fo ON fo.folio_id = f.folio_id
JOIN #stay st ON st.k = fo.k
WHERE f.folio_status = N'Paid'
  AND f.total_package_cost + f.total_extra_spa + f.total_extra_fb + f.total_minibar + f.total_laundry
        - COALESCE((SELECT SUM(py.amount) FROM dbo.payment py WHERE py.folio_id = f.folio_id AND py.payment_status = N'Completed'), 0) > 0;

-- balance_due = tổng phí - tổng đã trả (Open: số còn phải thu lúc check-out; Paid: 0)
UPDATE f SET f.balance_due =
    f.total_package_cost + f.total_extra_spa + f.total_extra_fb + f.total_minibar + f.total_laundry
        - COALESCE((SELECT SUM(py.amount) FROM dbo.payment py WHERE py.folio_id = f.folio_id AND py.payment_status = N'Completed'), 0)
FROM dbo.folio f;


-- ============================================================================================================
-- 13. REVIEW SAU LƯU TRÚ (UC22) — chỉ các booking đã Checked-Out trước 15/11
-- ============================================================================================================
CREATE TABLE #src_review (k VARCHAR(8), star_rating INT, review_text NVARCHAR(MAX), submitted_at DATETIME2);
INSERT INTO #src_review (k, star_rating, review_text, submitted_at) VALUES
(N'H1', 5, N'A quiet, spotless villa and breakfast on the terrace every morning. The team remembered our names by day two.', '2026-11-11 21:15:00'),
(N'H2', 4, N'Beautiful private pool and attentive staff. Dinner service was slow on the first evening, otherwise perfect.', '2026-11-13 20:40:00'),
(N'H3', 5, N'The Daily Spa Ritual made the whole stay. Oceanfront villa was spacious and the therapists were excellent.', '2026-11-15 18:05:00'),
(N'H4', 5, N'Our son loved the garden and the children''s menu. Very well organised family stay, thank you!', '2026-11-15 20:30:00');

INSERT INTO dbo.review (guest_profile_id, booking_id, star_rating, review_text, submitted_at)
SELECT st.guest_profile_id, st.booking_id, r.star_rating, r.review_text, r.submitted_at
FROM #src_review r JOIN #stay st ON st.k = r.k;


-- ============================================================================================================
-- 14. HOUSEKEEPING & BẢO TRÌ (Module 6) + TÀI NGUYÊN SPA — task dọn đủ loại/trạng thái, báo cáo bảo trì, phòng trị liệu, ca therapist
-- ============================================================================================================
-- ===== bảo trì (BR-09): Major/Critical => OOO, Minor => OOS. Villa đang có khách (V-203) chỉ ghi nhận, khoá hoãn tới khi khách rời đi.
INSERT INTO dbo.maintenance_report (villa_id, reported_by_account_id, issue_description, severity, impact_level, reported_at,
                                    resolved_at, status, equipment_name, resolved_by_account_id, resolution_note)
SELECT v.villa_id, (SELECT account_id FROM dbo.account WHERE email = N'elena@staff.com'), m.issue, m.severity, m.impact,
       m.reported_at, m.resolved_at, m.status, m.equipment,
       CASE WHEN m.status = N'Resolved' THEN (SELECT account_id FROM dbo.account WHERE email = N'david@staff.com') END, m.note
FROM (VALUES
    (N'V-208', N'Air conditioning stops cooling after about 20 minutes. Technician called.', N'Major', N'OOO',
     CAST(N'2026-11-15T16:20:00' AS DATETIME2), CAST(NULL AS DATETIME2), N'In Progress', N'Air conditioning unit', CAST(NULL AS NVARCHAR(1000))),
    (N'V-110', N'Dripping faucet in the guest bathroom.', N'Minor', N'OOS',
     CAST(N'2026-11-16T07:40:00' AS DATETIME2), NULL, N'Reported', N'Bathroom faucet', NULL),
    (N'V-203', N'Bedside lamp flickers (guest in villa, to be fixed after check-out).', N'Minor', N'OOS',
     CAST(N'2026-11-16T08:10:00' AS DATETIME2), NULL, N'Reported', N'Bedside lamp', NULL),
    (N'V-305', N'Private pool pump makes a grinding noise and loses pressure.', N'Major', N'OOO',
     CAST(N'2026-11-12T09:00:00' AS DATETIME2), CAST(N'2026-11-13T15:30:00' AS DATETIME2), N'Resolved', N'Pool pump',
     N'Replaced the pump motor and ran it for 2 hours without fault.'),
    (N'V-410', N'Shower door seal is loose and leaks onto the floor.', N'Minor', N'OOS',
     CAST(N'2026-11-14T10:00:00' AS DATETIME2), CAST(N'2026-11-14T14:00:00' AS DATETIME2), N'Resolved', N'Shower door',
     N'Re-sealed the door and checked for leaks.')
) m (villa_number, issue, severity, impact, reported_at, resolved_at, status, equipment, note)
JOIN dbo.villa v ON v.villa_number = m.villa_number;

-- khoá villa theo báo cáo còn mở (villa trống): V-208 Out of Order, V-110 Out of Service
UPDATE dbo.villa SET front_desk_status = N'Out of Order', notes = N'Điều hoà hỏng, kỹ thuật đang xử lý (MR V-208)' WHERE villa_number = N'V-208';
UPDATE dbo.villa SET front_desk_status = N'Out of Service', notes = N'Rò rỉ vòi nước phòng tắm' WHERE villa_number = N'V-110';

-- ===== task dọn dẹp (cleaning_task): Hạnh là housekeeper duy nhất trong seed, chỉ một task In Progress
INSERT INTO dbo.cleaning_task (villa_id, treatment_room_id, assigned_account_id, task_type, priority, status, assigned_at,
                               completed_at, notes)
SELECT v.villa_id, NULL,
       CASE WHEN t.assigned = 1 THEN (SELECT account_id FROM dbo.account WHERE email = N'elena@staff.com') END,
       t.task_type, t.priority, t.status, t.assigned_at, t.completed_at, t.notes
FROM (VALUES
    -- vừa trả phòng hôm qua (H5 / H6): một đang dọn, một đang chờ
    (N'V-106', N'Departure Clean', N'High', N'In Progress', 1, CAST(N'2026-11-16T07:30:00' AS DATETIME2), CAST(NULL AS DATETIME2),
     N'Check-out 15/11 11:50. Villa vừa trả phòng, đang dọn.'),
    (N'V-204', N'Departure Clean', N'High', N'Pending', 0, NULL, NULL, N'Check-out 15/11 12:10. Cần dọn trước giờ nhận phòng 16/11.'),
    -- dọn giữa kỳ lưu trú (Stayover) cho villa đang có khách
    (N'V-104', N'Stayover Service', N'Medium', N'Pending', 0, NULL, NULL, N'Khách Linh báo cần thay khăn và đổ rác.'),
    (N'V-401', N'Stayover Service', N'Low', N'Pending', 0, NULL, NULL, NULL),
    (N'V-203', N'Stayover Service', N'Medium', N'Completed', 1, N'2026-11-16T08:00:00', N'2026-11-16T08:50:00', N'Đã thay khăn, bổ sung minibar.'),
    (N'V-501', N'Stayover Service', N'Medium', N'Completed', 1, N'2026-11-15T09:00:00', N'2026-11-15T10:05:00', NULL),
    -- lịch sử dọn sau trả phòng
    (N'V-301', N'Departure Clean', N'High', N'Completed', 1, N'2026-11-15T12:10:00', N'2026-11-15T13:10:00', N'Check-out 15/11 11:20.'),
    (N'V-403', N'Departure Clean', N'Medium', N'Completed', 1, N'2026-11-15T12:00:00', N'2026-11-15T13:15:00', N'Check-out 15/11 11:40.'),
    (N'V-103', N'Departure Clean', N'Medium', N'Completed', 1, N'2026-11-11T11:00:00', N'2026-11-11T12:00:00', NULL),
    (N'V-202', N'Departure Clean', N'Medium', N'Completed', 1, N'2026-11-13T11:30:00', N'2026-11-13T12:30:00', NULL),
    (N'V-305', N'Post-Maintenance Clean', N'Medium', N'Completed', 1, N'2026-11-13T16:00:00', N'2026-11-13T16:45:00',
     N'Dọn sau khi thay bơm hồ bơi.')
) t (villa_number, task_type, priority, status, assigned, assigned_at, completed_at, notes)
JOIN dbo.villa v ON v.villa_number = t.villa_number;

-- dọn phòng trị liệu sau buổi spa (Spa Room Reset, ưu tiên thấp)
INSERT INTO dbo.cleaning_task (villa_id, treatment_room_id, assigned_account_id, task_type, priority, status, assigned_at,
                               completed_at, notes)
SELECT NULL, r.treatment_room_id, CASE WHEN t.assigned = 1 THEN (SELECT account_id FROM dbo.account WHERE email = N'elena@staff.com') END,
       N'Spa Room Reset', N'Low', t.status, t.assigned_at, t.completed_at, t.notes
FROM (VALUES
    (N'Lotus Room', N'Pending', 0, CAST(NULL AS DATETIME2), CAST(NULL AS DATETIME2), N'Sau buổi Aromatherapy 10:00.'),
    (N'Bamboo Room', N'Completed', 1, CAST(N'2026-11-15T17:30:00' AS DATETIME2), CAST(N'2026-11-15T18:00:00' AS DATETIME2), NULL),
    (N'Jasmine Room', N'Completed', 1, CAST(N'2026-11-16T08:15:00' AS DATETIME2), CAST(N'2026-11-16T08:40:00' AS DATETIME2), NULL)
) t (room_name, status, assigned, assigned_at, completed_at, notes)
JOIN dbo.treatment_room r ON r.room_name = t.room_name;

-- ===== tài nguyên spa: phòng Lavender đang bảo trì; vài therapist nghỉ (không nhận lịch)
UPDATE dbo.treatment_room SET status = N'Maintenance' WHERE room_name = N'Lavender Room';
UPDATE dbo.therapist_schedule SET is_available = 0
WHERE (therapist_account_id = 12 AND work_date = '2026-11-16')
   OR (therapist_account_id = 20 AND work_date = '2026-11-16')
   OR (therapist_account_id = 25 AND work_date = '2026-11-17');


-- ============================================================================================================
-- 15. AUDIT LOG (Data BR #9) — dấu vết check-in / check-out / no-show do lễ tân Thông thực hiện
-- ============================================================================================================
DECLARE @robert INT = (SELECT account_id FROM dbo.account WHERE email = N'robert@staff.com');

INSERT INTO dbo.audit_log (account_id, action, entity_affected, [timestamp], details)
SELECT @robert, N'UPDATE', CONCAT(N'booking#', st.booking_id), st.ci_actual, CONCAT(N'Checked in to villa ', st.villa_number)
FROM #stay st WHERE st.status IN (N'Checked-In', N'Checked-Out');

INSERT INTO dbo.audit_log (account_id, action, entity_affected, [timestamp], details)
SELECT @robert, N'UPDATE', CONCAT(N'booking#', st.booking_id), st.co_actual, CONCAT(N'Checked out of villa ', st.villa_number)
FROM #stay st WHERE st.status = N'Checked-Out';

INSERT INTO dbo.audit_log (account_id, action, entity_affected, [timestamp], details)
SELECT @robert, N'UPDATE', CONCAT(N'booking#', st.booking_id), N'2026-11-14T23:00:00',
       N'No-show confirmed by the receptionist (arrival 2026-11-14); deposit kept, not refundable'
FROM #stay st WHERE st.k = 'X2';

INSERT INTO dbo.audit_log (account_id, action, entity_affected, [timestamp], details)
SELECT st.booker_account_id, N'UPDATE', CONCAT(N'booking#', st.booking_id), N'2026-11-12T16:20:00',
       N'Booking cancelled by the guest; deposit kept (non-refundable rate)'
FROM #stay st WHERE st.k = 'X1';


-- ============================================================================================================
-- 16. KIỂM TRA TOÀN VẸN — lỗi thì THROW và rollback toàn bộ
-- ============================================================================================================
-- Therapist không trùng giờ; phòng trị liệu không vượt sức chứa (Serenity Suite có sức chứa 2)
IF EXISTS (SELECT 1 FROM dbo.spa_session a JOIN dbo.spa_session b
           ON a.session_id < b.session_id AND a.therapist_account_id = b.therapist_account_id
          AND a.start_time < b.end_time AND b.start_time < a.end_time
           WHERE a.session_status <> N'Cancelled' AND b.session_status <> N'Cancelled')
    THROW 52001, 'Demo data: a therapist has overlapping spa sessions.', 1;
IF EXISTS (SELECT 1 FROM dbo.spa_session a
           JOIN dbo.treatment_room r ON r.treatment_room_id = a.treatment_room_id
           WHERE a.session_status <> N'Cancelled'
             AND (SELECT COUNT(*) FROM dbo.spa_session b WHERE b.treatment_room_id = a.treatment_room_id
                    AND b.session_status <> N'Cancelled' AND b.start_time <= a.start_time AND b.end_time > a.start_time) > r.capacity)
    THROW 52002, 'Demo data: a treatment room is over capacity.', 1;
-- villa không được có hai khách cùng lúc
IF EXISTS (SELECT 1 FROM dbo.room_booking a JOIN dbo.room_booking b
           ON a.room_booking_id < b.room_booking_id AND a.villa_id = b.villa_id
           JOIN dbo.booking ba ON ba.booking_id = a.booking_id JOIN dbo.booking bb ON bb.booking_id = b.booking_id
           WHERE ba.check_in_date < bb.check_out_date AND bb.check_in_date < ba.check_out_date)
    THROW 52003, 'Demo data: a villa is double-booked.', 1;
-- tổng đã trả lúc đặt không vượt tổng tiền booking
IF EXISTS (SELECT 1 FROM dbo.booking b
           JOIN (SELECT booking_id, SUM(amount) AS paid FROM dbo.booking_payment WHERE payment_status = N'Completed' GROUP BY booking_id) p
             ON p.booking_id = b.booking_id WHERE p.paid > b.total_cost)
    THROW 52004, 'Demo data: a booking is paid more than its total.', 1;
-- số khai báo lưu trú không vượt số khách; khách đã check-in phải khai báo đủ
IF EXISTS (SELECT 1 FROM dbo.booking b JOIN dbo.room_booking rb ON rb.booking_id = b.booking_id
           WHERE (SELECT COUNT(*) FROM dbo.residence_declaration d WHERE d.room_booking_id = rb.room_booking_id) > b.guest_count
              OR (b.booking_status IN (N'Checked-In', N'Checked-Out')
                  AND (SELECT COUNT(*) FROM dbo.residence_declaration d WHERE d.room_booking_id = rb.room_booking_id) <> b.guest_count))
    THROW 52005, 'Demo data: residence declarations do not match guest_count.', 1;
-- mỗi buổi spa nằm trọn trong một ca làm (therapist_schedule) của therapist được gán
IF EXISTS (SELECT 1 FROM dbo.spa_session s WHERE NOT EXISTS (
               SELECT 1 FROM dbo.therapist_schedule ts WHERE ts.therapist_account_id = s.therapist_account_id
                  AND ts.work_date = s.session_date AND ts.is_available = 1
                  AND ts.start_time <= s.start_time AND ts.end_time >= s.end_time))
    THROW 52006, 'Demo data: a spa session is outside its therapist shift.', 1;

COMMIT TRANSACTION;


DROP TABLE #new_guest, #new_profile, #src_health, #src_booking, #bk, #src_rb, #stay, #src_decl, #src_pay, #folio, #src_spa, #sess,
           #src_xfb, #src_xfb_item, #xo, #src_mini, #src_laun, #src_laun_item, #li, #lr, #src_meal, #src_meal_item, #mo, #src_review;
GO
SET NOEXEC OFF;
GO

-- ====================================================================================================
-- ĐỐI CHIẾU NHANH SAU KHI CHẠY
-- ====================================================================================================
SELECT b.booking_code AS [Mã booking], a.full_name AS [Người đặt], p.package_code AS [Gói], vc.category_name AS [Loại villa],
       COALESCE(rb.assigned_villa_number, N'(chưa gán)') AS [Villa], b.check_in_date AS [Nhận phòng], b.check_out_date AS [Trả phòng],
       b.booking_status AS [Trạng thái], b.guest_count AS [Số khách], f.folio_status AS [Folio], f.balance_due AS [Còn phải thu]
FROM dbo.booking b
JOIN dbo.guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
JOIN dbo.account a ON a.account_id = gp.account_id
JOIN dbo.retreat_package p ON p.package_id = b.package_id
JOIN dbo.room_booking rb ON rb.booking_id = b.booking_id
JOIN dbo.villa_category vc ON vc.villa_category_id = rb.villa_category_id
LEFT JOIN dbo.folio f ON f.room_booking_id = rb.room_booking_id
ORDER BY b.booking_id;
GO

