-- MERGED resort.sql — 2026-11-02 (M1→M6 + booking VNPAY migration + residence migration)
-- Gốc: resort.sql giahuy (43 bảng, lineage M2/M6: booking_payment, packages, villa category)
--      + phần M1/M2/M3 của lineage 34 bảng (room_booking_member, account_sso_identity, M3 spa seed/constraint/index).
--      Kết quả: 46 bảng (45 + laundry_pricing của M6, SYNC BLOCK S12). Các điểm khác biệt so với 43 bảng nằm trọn trong SYNC BLOCK (S1…S13) và phần seed M3.
-- CHẠY LẠI = LÀM MỚI: nếu database TheGrandHaven đã tồn tại thì bị DROP (mọi kết nối đang mở bị ngắt, MỌI DỮ LIỆU MẤT),
--      rồi tạo lại toàn bộ schema + dữ liệu nền (tài khoản, danh mục, giá). KHÔNG có booking / folio / thanh toán mẫu: các dữ liệu đó do người dùng tự tạo khi chạy ứng dụng. Muốn giữ dữ liệu: sao lưu trước khi chạy.
--      Chạy bằng sqlcmd phải có -I (QUOTED_IDENTIFIER ON, bắt buộc cho filtered index) và -b (dừng ở lỗi đầu tiên):
--      sqlcmd -S localhost,1433 -U sa -P "<password>" -I -b -f 65001 -i resort.sql
-- Mật khẩu cho DB phát triển mới:
--   lily@guest.com / Guest@123 (khách test M2/M3/M4/M6; tự đặt phòng); jane@guest.com / Guest@123 (khách test thứ hai, dùng chung hash với Linh); robert@staff.com / Receptionist@123; sarah@staff.com / Therapist@123
--   marco@staff.com / Chef@123; nina@staff.com (F&B Staff) / Chef@123; elena@staff.com / Housekeeper@123; alex@guest.com / Alex@123456
--   admin@staff.com / Admin@123456
--   23 therapist bổ sung (mai, linh, lan, huong, thao, ngoc, vy, trang, ha, quan, tuan, minh, hoa, dung, phuc, nhi, khoa, yen, bao, chi, duy, my, son @staff.com): Staff@123
-- Không gộp: các schema 31/33 bảng cũ, script ALTER trùng, script rollback, bản resort_3/4/6 (cùng lineage 43 bảng;
--   khác nhau ở hash mật khẩu mẫu, tài khoản admin và cờ DROP DATABASE).
-- TIỀN TỆ: VND là đơn vị tiền tệ DUY NHẤT của hệ thống (không còn USD, không quy đổi tỉ giá lúc chạy).
--   Mọi cột tiền (DECIMAL(18,2)) lưu số VND nguyên (phần thập phân luôn .00). Dữ liệu mẫu được đổi từ USD
--   theo tỉ giá cố định 1 USD = 25,766 VND (ví dụ 320.00 USD -> 8,245,120.00 VND). Ứng dụng làm tròn VND về số nguyên.

-- ============================================================
-- THE GRAND HAVEN MANAGEMENT SYSTEM
-- SQL Server Database Schema (46 Tables, snake_case, singular)
-- Đã gộp các script rời (trước đây ở 05-Development/TheGrandHeaven/web/sql):
--   alter_account_auth.sql        -> account.failed_login_count/locked_until, bảng account_token, role Staff/Manager
--   m2_booking_guest_count.sql    -> booking.guest_count
--   m2_booking_multi_room.sql     -> special_request, guest_details (booking luôn gắn một gói; không còn villa-only)
--   m2_residence_per_guest.sql    -> residence_declaration.id_type, bỏ UQ theo room_booking (khai báo từng người)
--   m2_residence_unique_id.sql    -> residence_declaration.id_number_hash + UX_residence_booking_id_hash: CCCD / passport không được trùng
--   residence_declaration (khai báo lưu trú ở check-in) -> ngày sinh, giới tính, mã quốc tịch / nước cấp giấy tờ, hạn giấy tờ, visa;
--                                  id_type thêm 'Birth Certificate'; index IX_residence_room_booking, IX_room_booking_booking.
--                                  (đã gộp m2_residence_declaration_migration.sql: SYNC [S18] cuối file)
--                                  Database ĐÃ CÓ DỮ LIỆU: KHÔNG chạy cả file (sẽ DROP database); chỉ chạy riêng các lệnh SYNC [S11], [S17], [S18], [S19] ở cuối file.
--   residence_declaration: khai báo chi tiết khách Việt Nam (địa chỉ, nghề nghiệp, lý do lưu trú) và form NA17 khách nước ngoài (thời hạn tạm trú); SYNC [S19]
--   spa_session.recipient_declaration_id (M3) -> người dùng liệu trình là khách chỉ có tên trong residence_declaration (không tài khoản);
--                                  SYNC [S19] cuối file cho database đã có dữ liệu (chỉ thêm cột nullable + FK + CHECK + index).
--   spa_session.booked_by_* (M3)      -> người đặt lịch spa (người ở phòng có tài khoản / khách chỉ có tên) + tài khoản bấm đặt;
--                                  SYNC [S21] cuối file (chỉ thêm cột nullable + FK + CHECK, điền ngược từ audit_log).
--   spa_session.outcome_* / cancelled_* / cancel_* (M3) -> ai đóng buổi (therapist / lễ tân / Admin; không có tự đóng) và
--                                  ai huỷ buổi, vai trò, lý do; SYNC [S22] cuối file (chỉ thêm cột nullable + FK + CHECK + index,
--                                  điền ngược từ audit_log).
--   spa_session.couple_group_id (M3) -> Massage đôi đặt theo CẶP: hai buổi của một lần đặt chung một mã cặp;
--                                  SYNC [S23] cuối file (thêm cột nullable + index, nối các cặp Massage đôi đã có).
--   health_profile / consent_record (M1) -> declaration_id, entered_by_account_id / given_by_account_id: người đặt phòng nhập hộ hồ sơ sức khỏe
--                                  của khách đi cùng chỉ có tên trong bản khai (guest_profile_id cho phép NULL); SYNC [S20] cuối file
--                                  (chỉ thêm cột nullable + FK + CHECK + index; dòng cũ không đổi).
--   booking_no_show_migration.sql -> booking.booking_status thêm 'No-Show' (khách không đến, lễ tân xác nhận); SYNC [S17] cuối file
--   m2_remove_deposit_promo.sql   -> bỏ promo code; payment_type 'Booking Payment'; folio.booking_paid
--   booking_payment (mới)         -> thanh toán lúc đặt phòng: cọc 50% hoặc thanh toán đủ, thẻ tín dụng hoặc chuyển khoản (mô phỏng)
--   booking_vnpay_sandbox_migration.sql -> booking_payment: payment_method thêm 'VNPay', payment_status thêm 'Pending'
--                                  (đã có trong CREATE TABLE booking_payment; SYNC [S14] cho database tạo từ schema cũ)
--   seed_demo_module5.sql         -> chỉ giữ tài khoản Hằng ở phần dữ liệu nền; fixture booking / folio / payment M5 đã BỊ BỎ
--                                  (booking, thanh toán, folio do người dùng tự tạo khi chạy chương trình, không seed giả lập).
--   Các SELECT * để tra cứu trong script rời không được gộp.
--   M6-MIG-001 (GRANDHAVEN-M6-IMP-001 §5.2.4) -> ancillary_item, laundry_request_item, billing_status /
--                                  submission_id cho minibar & laundry, cleaning_task cho phòng spa, cột bảo trì;
--                                  tài khoản SYSTEM (system@thegrandhaven.local, is_active = 0) cho job đêm
-- Quy tắc nghiệp vụ: khi đặt phòng khách trả cọc 50% HOẶC thanh toán đủ (thẻ tín dụng / chuyển khoản), không có mã khuyến mãi.
--   Booking chỉ thành 'Confirmed' sau khi thanh toán; chưa trả thì 'Pending' và chỉ giữ villa 30 phút.
--   Số dư còn lại sau khi cọc (50%) khách trả khi CHECK-IN. Mọi gói đều KHÔNG hoàn tiền (retreat_package.is_refundable luôn = 0);
--   cọc cũng không hoàn lại. Phần chi tiêu phát sinh trong kỳ lưu trú thu lúc check-out (folio.balance_due, payment_type = 'Final Settlement').
-- Architecture Alignment: ADR-001 (MVC 4 Layers), Coding-Convention v2.1
-- Modules:
--   M1: Authentication, Role, Health Profile, Master Data
--   M2: Booking, Room Assignment, Check-In, Residence Declaration
--   M3: Spa Scheduling, Therapist, Treatment Room
--   M4: Dietary & F&B, Daily Meal Pre-selection, Extra F&B Ordering
--   M5: Consolidated Folio, Final Settlement, Post-Stay Review, Analytics
--   M6: Housekeeping, Minibar, Laundry, Maintenance
-- ============================================================

USE master;
GO

-- Làm mới: bỏ database cũ (nếu có) rồi tạo lại. SINGLE_USER ... ROLLBACK IMMEDIATE ngắt các kết nối đang mở
-- (ví dụ Tomcat) để DROP không bị chặn.
IF DB_ID(N'TheGrandHaven') IS NOT NULL
BEGIN
    ALTER DATABASE [TheGrandHaven] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [TheGrandHaven];
END;
GO

CREATE DATABASE [TheGrandHaven];
GO

USE TheGrandHaven;
GO

-- ============================================================
-- TABLE CREATION (database vừa được tạo mới ở trên)
-- ============================================================

GO

-- ============================================================
-- MODULE 1: AUTHENTICATION & HEALTH PROFILE
-- ============================================================

CREATE TABLE account (
    account_id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(150) NOT NULL,
    email NVARCHAR(255) NOT NULL,
    password_hash NVARCHAR(255) NULL,
    phone NVARCHAR(30) NULL,
    account_type NVARCHAR(50) NOT NULL,
    is_verified BIT NOT NULL CONSTRAINT DF_account_is_verified DEFAULT 0,
    is_active BIT NOT NULL CONSTRAINT DF_account_is_active DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_account_created_at DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NULL,
    failed_login_count INT NOT NULL CONSTRAINT DF_account_failed_login DEFAULT 0,
    locked_until DATETIME2 NULL,
    CONSTRAINT UQ_account_email UNIQUE (email),
    CONSTRAINT CK_account_type CHECK (account_type IN (N'Guest', N'Staff'))
);
GO

-- Token một lần cho xác minh email / đặt mật khẩu (chỉ lưu chuỗi băm SHA-256 của token)
CREATE TABLE account_token (
    token_id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    purpose VARCHAR(50) NOT NULL,         -- 'EMAIL_VERIFICATION' | 'SET_PASSWORD'
    expires_at DATETIME2 NOT NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_account_token_created DEFAULT GETDATE(),
    is_used BIT NOT NULL CONSTRAINT DF_account_token_used DEFAULT 0,
    CONSTRAINT FK_account_token_account
        FOREIGN KEY (account_id) REFERENCES account(account_id) ON DELETE CASCADE
);
GO

CREATE TABLE role (
    role_id INT IDENTITY(1,1) PRIMARY KEY,
    role_name NVARCHAR(100) NOT NULL,
    description NVARCHAR(MAX) NULL,
    permissions NVARCHAR(MAX) NOT NULL,
    CONSTRAINT UQ_role_name UNIQUE (role_name)
);
GO

CREATE TABLE account_role (
    account_id INT NOT NULL,
    role_id INT NOT NULL,
    CONSTRAINT PK_account_role PRIMARY KEY (account_id, role_id),
    CONSTRAINT FK_account_role_account
        FOREIGN KEY (account_id) REFERENCES account(account_id),
    CONSTRAINT FK_account_role_role
        FOREIGN KEY (role_id) REFERENCES role(role_id)
);
GO

CREATE TABLE guest_profile (
    guest_profile_id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL,
    date_of_birth DATE NULL,
    gender NVARCHAR(30) NULL,
    nationality NVARCHAR(100) NULL,
    id_number NVARCHAR(100) NULL,
    id_type NVARCHAR(30) NULL,
    id_data_encrypted NVARCHAR(MAX) NULL,
    loyalty_points INT NOT NULL CONSTRAINT DF_guest_loyalty DEFAULT 0,
    CONSTRAINT UQ_guest_profile_account UNIQUE (account_id),
    CONSTRAINT CK_guest_id_type CHECK (id_type IS NULL OR id_type IN (N'CCCD', N'Passport')),
    CONSTRAINT CK_guest_loyalty CHECK (loyalty_points >= 0),
    CONSTRAINT FK_guest_profile_account
        FOREIGN KEY (account_id) REFERENCES account(account_id)
);
GO

-- Hồ sơ nhập hộ cho khách chỉ có tên trong bản khai: SYNC [S20] cuối file đổi guest_profile_id thành NULL và thêm declaration_id
CREATE TABLE health_profile (
    health_profile_id INT IDENTITY(1,1) PRIMARY KEY,
    guest_profile_id INT NOT NULL,
    data_category NVARCHAR(50) NOT NULL,
    condition_name NVARCHAR(255) NOT NULL,
    severity NVARCHAR(50) NULL,
    notes_encrypted NVARCHAR(MAX) NOT NULL,
    consent_given BIT NOT NULL,
    consent_timestamp DATETIME2 NULL,
    is_deleted BIT NOT NULL CONSTRAINT DF_health_is_deleted DEFAULT 0,
    deleted_at DATETIME2 NULL,
    CONSTRAINT CK_health_category CHECK (
        data_category IN (
            N'FOOD_ALLERGY',
            N'PHYSICAL_CONDITION',
            N'DIETARY_PREFERENCE'
        )
    ),
    CONSTRAINT FK_health_guest
        FOREIGN KEY (guest_profile_id) REFERENCES guest_profile(guest_profile_id)
);
GO

CREATE TABLE consent_record (
    consent_id INT IDENTITY(1,1) PRIMARY KEY,
    guest_profile_id INT NOT NULL,
    consent_type NVARCHAR(100) NOT NULL,
    is_consented BIT NOT NULL,
    consent_timestamp DATETIME2 NULL,
    ip_address NVARCHAR(45) NULL,
    CONSTRAINT FK_consent_guest
        FOREIGN KEY (guest_profile_id) REFERENCES guest_profile(guest_profile_id)
);
GO

CREATE TABLE audit_log (
    log_id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL,
    action NVARCHAR(20) NOT NULL,
    entity_affected NVARCHAR(150) NOT NULL,
    [timestamp] DATETIME2 NOT NULL CONSTRAINT DF_audit_timestamp DEFAULT SYSDATETIME(),
    details NVARCHAR(MAX) NULL,
    CONSTRAINT CK_audit_action CHECK (
        action IN (N'CREATE', N'READ', N'UPDATE', N'DELETE')
    ),
    CONSTRAINT FK_audit_account
        FOREIGN KEY (account_id) REFERENCES account(account_id)
);
GO

-- ============================================================
-- MODULE 1: MASTER DATA (VILLA & SPA)
-- ============================================================

CREATE TABLE villa_category (
    villa_category_id INT IDENTITY(1,1) PRIMARY KEY,
    category_name NVARCHAR(100) NOT NULL,
    tagline NVARCHAR(150) NULL,              -- "A Tropical Sanctuary"
    display_order INT NOT NULL,              -- thứ tự hiển thị trong danh sách villa
    image_path NVARCHAR(260) NULL,           -- ảnh đại diện, đường dẫn tương đối so với web root
    description NVARCHAR(MAX) NULL,          -- Overview (mỗi đoạn một dòng)
    view_type NVARCHAR(100) NULL,            -- Key Facts: View
    bed_configuration NVARCHAR(200) NULL,    -- Key Facts: Bed / Bed Configuration
    key_facts NVARCHAR(200) NULL,            -- dòng tóm tắt dưới tên villa trên trang villa (Part 5): view · bed/bedrooms · m² · khách
    bedroom_count INT NOT NULL,
    bathroom_count INT NULL,                 -- chỉ có khi nguồn nêu rõ số phòng tắm
    area_sqm INT NOT NULL,
    max_occupancy INT NOT NULL,
    base_price_per_night DECIMAL(18,2) NOT NULL,
    room_features NVARCHAR(MAX) NULL,        -- Room Features (mỗi dòng một ý)
    perks_benefits NVARCHAR(MAX) NULL,       -- Perks & Benefits (mỗi dòng một ý)
    is_active BIT NOT NULL CONSTRAINT DF_villa_category_active DEFAULT 1,
    CONSTRAINT UQ_villa_category_name UNIQUE (category_name),
    CONSTRAINT CK_villa_category_occupancy CHECK (max_occupancy > 0),
    CONSTRAINT CK_villa_category_bedrooms CHECK (bedroom_count > 0),
    CONSTRAINT CK_villa_category_area CHECK (area_sqm > 0),
    CONSTRAINT CK_villa_category_price CHECK (base_price_per_night >= 0)
);
GO

-- Catalog listing + filter: chỉ loại đang bán, theo bộ sưu tập, giá, sức chứa
CREATE INDEX IX_villa_category_catalog
    ON villa_category (is_active, display_order)
    INCLUDE (max_occupancy, bedroom_count, area_sqm, base_price_per_night);
GO

CREATE TABLE villa (
    villa_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_category_id INT NOT NULL,
    villa_number NVARCHAR(50) NOT NULL,
    front_desk_status NVARCHAR(50) NOT NULL,   -- 'Expected Arrival' do job 05:00 đặt (Data BR #15): mỗi loại villa có N booking Confirmed đến hôm nay thì N villa Vacant của loại đó (Clean trước) được đánh dấu; villa vật lý vẫn chỉ gán lúc check-in
    housekeeping_status NVARCHAR(30) NOT NULL,
    notes NVARCHAR(MAX) NULL,
    is_active BIT NOT NULL CONSTRAINT DF_villa_active DEFAULT 1,  -- 0 = ngừng khai thác (lịch sử giữ nguyên)
    CONSTRAINT UQ_villa_number UNIQUE (villa_number),
    CONSTRAINT UQ_villa_id_category UNIQUE (villa_id, villa_category_id),   -- cho FK ghép từ room_booking
    CONSTRAINT CK_villa_front_status CHECK (
        front_desk_status IN (
            N'Vacant', N'Occupied', N'Departure',
            N'Expected Arrival', N'Out of Order', N'Out of Service'
        )
    ),
    CONSTRAINT CK_villa_housekeeping CHECK (
        housekeeping_status IN (N'Clean', N'Dirty')
    ),
    CONSTRAINT FK_villa_category
        FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id)
);
GO

-- Đếm villa trống theo loại, villa board lọc theo loại / trạng thái
CREATE INDEX IX_villa_category_status
    ON villa (villa_category_id, front_desk_status, housekeeping_status)
    INCLUDE (is_active, villa_number);
GO

-- Danh mục tiện nghi dùng để lọc (facet). Mô tả chi tiết vẫn nằm ở villa_category.amenities.
CREATE TABLE amenity (
    amenity_id INT IDENTITY(1,1) PRIMARY KEY,
    amenity_code NVARCHAR(40) NOT NULL,
    amenity_name NVARCHAR(100) NOT NULL,
    amenity_group NVARCHAR(40) NOT NULL,
    display_order INT NOT NULL CONSTRAINT DF_amenity_order DEFAULT 0,
    is_active BIT NOT NULL CONSTRAINT DF_amenity_active DEFAULT 1,
    CONSTRAINT UQ_amenity_code UNIQUE (amenity_code),
    CONSTRAINT UQ_amenity_name UNIQUE (amenity_name)
);
GO

CREATE TABLE villa_category_amenity (
    villa_category_id INT NOT NULL,
    amenity_id INT NOT NULL,
    inclusion NVARCHAR(20) NOT NULL CONSTRAINT DF_vca_inclusion DEFAULT N'Included',
    CONSTRAINT PK_villa_category_amenity PRIMARY KEY (villa_category_id, amenity_id),
    CONSTRAINT CK_vca_inclusion CHECK (inclusion IN (N'Included', N'Optional')),
    CONSTRAINT FK_vca_category
        FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id),
    CONSTRAINT FK_vca_amenity
        FOREIGN KEY (amenity_id) REFERENCES amenity(amenity_id)
);
GO

CREATE INDEX IX_vca_amenity ON villa_category_amenity (amenity_id, villa_category_id);
GO

-- Ảnh của từng loại villa: 3 ảnh nổi bật (Highlight) + 12 ảnh thư viện (Gallery).
-- Ảnh đại diện / hero nằm ở villa_category.image_path.
CREATE TABLE villa_category_image (
    image_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_category_id INT NOT NULL,
    image_path NVARCHAR(260) NOT NULL,      -- đường dẫn tương đối so với web root
    image_role NVARCHAR(20) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT CK_vci_role CHECK (image_role IN (N'Highlight', N'Gallery')),
    CONSTRAINT UQ_vci_slot UNIQUE (villa_category_id, image_role, sort_order),
    CONSTRAINT FK_vci_category
        FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id)
);
GO

-- Thuế & phí dịch vụ áp dụng lên toàn bộ giá lưu trú (giá hiển thị cho khách luôn đã gồm hai khoản này).
CREATE TABLE pricing_rule (
    pricing_rule_id INT IDENTITY(1,1) PRIMARY KEY,
    rule_code NVARCHAR(30) NOT NULL,         -- TAX | SERVICE_CHARGE
    rule_name NVARCHAR(100) NOT NULL,
    rate_percent DECIMAL(5,2) NOT NULL,      -- tính trên giá gốc (chưa thuế/phí)
    is_active BIT NOT NULL CONSTRAINT DF_pricing_rule_active DEFAULT 1,
    CONSTRAINT UQ_pricing_rule_code UNIQUE (rule_code),
    CONSTRAINT CK_pricing_rule_rate CHECK (rate_percent >= 0 AND rate_percent <= 100)
);
GO

-- Nội dung "Room details" ở bước chọn phòng của quy trình booking.
CREATE TABLE villa_category_booking_info (
    booking_info_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_category_id INT NOT NULL,
    description NVARCHAR(MAX) NOT NULL,          -- mô tả ngắn trong panel Room details (Part 4)
    bed_summary NVARCHAR(100) NOT NULL,          -- dòng thứ ba dưới tên villa: "1 x King-size bed"
    bedding NVARCHAR(MAX) NOT NULL,              -- Bedding, mỗi dòng một ý
    max_occupancy_text NVARCHAR(100) NOT NULL,   -- "2 adults + 2 children (0-11 years old)"
    occupancy_notes NVARCHAR(MAX) NOT NULL,      -- chính sách trẻ em / extra bed, mỗi dòng một ý
    facilities NVARCHAR(MAX) NOT NULL,           -- Facilities, mỗi dòng một ý
    villa_benefits NVARCHAR(MAX) NOT NULL,       -- quyền lợi THUỘC VILLA, có dưới mọi gói (Part 1); không lặp lại ở gói
    CONSTRAINT UQ_vcbi_category UNIQUE (villa_category_id),
    CONSTRAINT FK_vcbi_category
        FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id)
);
GO

CREATE TABLE spa_service (
    spa_service_id INT IDENTITY(1,1) PRIMARY KEY,
    service_name NVARCHAR(150) NOT NULL,
    description NVARCHAR(MAX) NULL,
    duration_minutes INT NOT NULL,
    price DECIMAL(18,2) NOT NULL,
    category NVARCHAR(100) NOT NULL,
    image_path NVARCHAR(260) NULL,
    is_active BIT NOT NULL CONSTRAINT DF_spa_service_active DEFAULT 1,
    CONSTRAINT CK_spa_duration CHECK (duration_minutes > 0),
    CONSTRAINT CK_spa_price CHECK (price >= 0)
);
GO

CREATE TABLE treatment_room (
    treatment_room_id INT IDENTITY(1,1) PRIMARY KEY,
    room_name NVARCHAR(100) NOT NULL,
    room_type NVARCHAR(100) NOT NULL,
    equipment NVARCHAR(MAX) NULL,
    capacity INT NOT NULL,
    status NVARCHAR(30) NOT NULL,
    CONSTRAINT CK_treatment_capacity CHECK (capacity > 0),
    CONSTRAINT CK_treatment_status CHECK (
        status IN (N'Available', N'In Use', N'Maintenance')
    )
);
GO

CREATE TABLE retreat_package (
    package_id INT IDENTITY(1,1) PRIMARY KEY,
    package_code NVARCHAR(10) NOT NULL,          -- FS-01 .. FS-05 (Villa Stay), CR-06 .. CR-18 (Curated Retreat)
    package_name NVARCHAR(150) NOT NULL,
    description NVARCHAR(MAX) NULL,              -- phần giới thiệu của bài chi tiết
    goal_category NVARCHAR(100) NOT NULL,        -- mục tiêu chính (mục tiêu đầy đủ nằm ở package_goal)
    duration_days INT NOT NULL,                  -- số đêm: tối thiểu (gói lưu trú) hoặc cố định (retreat)
    total_price DECIMAL(18,2) NOT NULL,          -- giá khởi điểm (net) = giá thấp nhất trong package_villa_rate
    included_spa_sessions INT NOT NULL,
    included_meal_plan NVARCHAR(100) NOT NULL,
    is_active BIT NOT NULL CONSTRAINT DF_package_active DEFAULT 1,
    -- Resort chỉ bán villa kèm một gói (package). Gói cơ bản "Bed & Breakfast" là điểm bắt đầu của mọi villa;
    -- các gói còn lại có giá cao hơn theo từng villa. Khách thấy gói dưới tên "rate" ở bước chọn phòng.
    is_base_package BIT NOT NULL CONSTRAINT DF_package_base DEFAULT 0,
    includes_internet BIT NOT NULL CONSTRAINT DF_package_internet DEFAULT 0,
    is_refundable BIT NOT NULL CONSTRAINT DF_package_refundable DEFAULT 0,   -- mọi gói đều KHÔNG hoàn tiền (v13)
    cancellation_policy NVARCHAR(500) NOT NULL CONSTRAINT DF_package_cancellation
        DEFAULT N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
    package_group NVARCHAR(30) NOT NULL CONSTRAINT DF_package_group DEFAULT N'Curated Retreat',   -- Villa Stay | Curated Retreat
    package_type NVARCHAR(60) NOT NULL CONSTRAINT DF_package_type DEFAULT N'Curated Retreat',   -- Villa Stay | Villa Stay (Default Package) | Villa Signature Retreat | Curated Retreat
    wellness_category NVARCHAR(120) NOT NULL CONSTRAINT DF_package_wellness DEFAULT N'Wellness Retreat',
    intensity NVARCHAR(20) NOT NULL CONSTRAINT DF_package_intensity DEFAULT N'Gentle',
    best_for NVARCHAR(300) NULL,
    is_per_stay BIT NOT NULL CONSTRAINT DF_package_per_stay DEFAULT 1,   -- 1 = giá mỗi villa mỗi kỳ lưu trú (độ dài cố định); 0 = giá mỗi villa mỗi đêm
    guests_covered NVARCHAR(300) NULL,
    scheduled_services NVARCHAR(MAX) NULL,       -- mỗi dòng một dịch vụ
    dietary_profile NVARCHAR(200) NULL,
    health_profile NVARCHAR(200) NULL,
    published_date DATE NULL,
    stay_notes NVARCHAR(MAX) NULL,               -- mỗi dòng một ghi chú về kỳ lưu trú
    includes NVARCHAR(MAX) NULL,                 -- mỗi dòng một mục "Includes"
    your_villa_text NVARCHAR(MAX) NULL,          -- retreat gắn với một villa: mô tả villa của gói (mục "Your Villa")
    your_villa_highlights NVARCHAR(MAX) NULL,    -- mỗi dòng một điểm nổi bật của villa
    daily_meals NVARCHAR(MAX) NULL,
    terms NVARCHAR(MAX) NULL,
    important_information NVARCHAR(MAX) NULL,
    valid_from DATE NULL,                        -- thời gian áp dụng (NULL = quanh năm)
    valid_to DATE NULL,
    image_path NVARCHAR(260) NULL,
    rate_note NVARCHAR(500) NULL,                -- chú thích dưới bảng giá của bài chi tiết (giá net, phụ phí mùa cao...)
    privileges_note NVARCHAR(500) NULL,          -- câu dẫn của mục "Package Privileges" (gói lưu trú)
    spa_privilege NVARCHAR(300) NULL,            -- quyền lợi spa của gói (v12): buổi trị liệu kèm theo, NULL = không có
    CONSTRAINT UQ_package_code UNIQUE (package_code),
    CONSTRAINT CK_package_duration CHECK (duration_days > 0),
    CONSTRAINT CK_package_price CHECK (total_price >= 0),
    CONSTRAINT CK_package_spa_sessions CHECK (included_spa_sessions >= 0),
    CONSTRAINT CK_package_non_refundable CHECK (is_refundable = 0),
    CONSTRAINT CK_package_valid CHECK (valid_from IS NULL OR valid_to IS NULL OR valid_to >= valid_from)
);
GO

-- Chỉ có đúng một gói cơ bản đang là gói gốc của hệ thống.
CREATE UNIQUE INDEX UQ_retreat_package_base ON retreat_package (is_base_package) WHERE is_base_package = 1;
GO

-- Mục tiêu (goal filter, UC06): một gói có thể thuộc nhiều mục tiêu.
CREATE TABLE package_goal (
    package_id INT NOT NULL,
    goal_name NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_package_goal PRIMARY KEY (package_id, goal_name),
    CONSTRAINT FK_package_goal_package
        FOREIGN KEY (package_id) REFERENCES retreat_package(package_id)
);
GO

-- Giá và nội dung "rate detail" của một gói cho từng villa mà gói được bán.
-- net_price: giá net (chưa thuế & phí dịch vụ) mỗi villa mỗi đêm (is_per_stay = 0) hoặc mỗi villa mỗi kỳ lưu trú (is_per_stay = 1).
-- NULL ở gói cơ bản = dùng villa_category.base_price_per_night. Không có dòng = villa không được bán gói này.
CREATE TABLE package_villa_rate (
    package_id INT NOT NULL,
    villa_category_id INT NOT NULL,
    net_price DECIMAL(18,2) NULL,
    occupancy_text NVARCHAR(60) NOT NULL,        -- "2 adults"
    rate_highlights NVARCHAR(MAX) NOT NULL,      -- mỗi dòng một ý nổi bật của rate
    included_benefits NVARCHAR(MAX) NOT NULL,    -- mỗi dòng một quyền lợi
    privilege_summary NVARCHAR(300) NULL,        -- cột "Package privileges per night" ở bảng giá theo villa
    rate_intro NVARCHAR(MAX) NULL,               -- đoạn giới thiệu ngắn của rate detail (v15); NULL với Bed & Breakfast
    CONSTRAINT PK_package_villa_rate PRIMARY KEY (package_id, villa_category_id),
    CONSTRAINT CK_package_villa_rate_price CHECK (net_price IS NULL OR net_price >= 0),
    CONSTRAINT FK_pvr_package FOREIGN KEY (package_id) REFERENCES retreat_package(package_id),
    CONSTRAINT FK_pvr_villa FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id)
);
GO

CREATE TABLE package_spa_inclusion (
    package_spa_id INT IDENTITY(1,1) PRIMARY KEY,
    package_id INT NOT NULL,
    spa_service_id INT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT CK_package_spa_quantity CHECK (quantity > 0),
    CONSTRAINT UQ_package_spa UNIQUE (package_id, spa_service_id),
    CONSTRAINT FK_package_spa_package
        FOREIGN KEY (package_id) REFERENCES retreat_package(package_id),
    CONSTRAINT FK_package_spa_service
        FOREIGN KEY (spa_service_id) REFERENCES spa_service(spa_service_id)
);
GO

-- ============================================================
-- MODULE 2: BOOKING, CHECK-IN & RESIDENCE DECLARATION
-- ============================================================

CREATE TABLE booking (
    booking_id INT IDENTITY(1,1) PRIMARY KEY,
    guest_profile_id INT NOT NULL,
    package_id INT NOT NULL,              -- luôn có gói; gói cơ bản là Bed and Breakfast
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    booking_status NVARCHAR(30) NOT NULL,
    total_cost DECIMAL(18,2) NOT NULL,     -- đã gồm thuế & phí dịch vụ
    tax_amount DECIMAL(18,2) NOT NULL CONSTRAINT DF_booking_tax DEFAULT 0,
    service_charge_amount DECIMAL(18,2) NOT NULL CONSTRAINT DF_booking_service DEFAULT 0,
    guest_count INT NOT NULL CONSTRAINT DF_booking_guest_count DEFAULT 1,
    special_request NVARCHAR(1000) NULL,
    guest_details NVARCHAR(MAX) NULL,     -- người đặt + khách lưu trú nhập ở bước Details
    created_at DATETIME2 NOT NULL CONSTRAINT DF_booking_created DEFAULT SYSDATETIME(),
    CONSTRAINT CK_booking_dates CHECK (check_out_date > check_in_date),
    CONSTRAINT CK_booking_status CHECK (
        booking_status IN (
            N'Pending', N'Confirmed', N'Checked-In',
            N'Checked-Out', N'Cancelled',
            N'No-Show'          -- khách không đến: lễ tân xác nhận (hệ thống không tự chuyển), nhả suất villa, giữ tiền cọc
        )
    ),
    CONSTRAINT CK_booking_total CHECK (total_cost >= 0),
    CONSTRAINT CK_booking_charges CHECK (tax_amount >= 0 AND service_charge_amount >= 0),
    CONSTRAINT FK_booking_guest
        FOREIGN KEY (guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_booking_package
        FOREIGN KEY (package_id) REFERENCES retreat_package(package_id)
);
GO

-- Thanh toán của khách khi đặt phòng (mô phỏng, chưa nối cổng thanh toán thật).
-- Khách chọn cọc 50% hoặc thanh toán đủ, bằng thẻ tín dụng hoặc chuyển khoản.
-- Mỗi villa là một booking nên mỗi lần thanh toán ghi một dòng cho từng booking.
-- Số dư còn lại sau khi cọc được thanh toán khi check-in (ghi vào payment 'Booking Payment' ở Module 2/5). Không lưu số thẻ, CVV hay ngày hết hạn.
CREATE TABLE booking_payment (
    booking_payment_id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id INT NOT NULL,
    payment_option NVARCHAR(20) NOT NULL,       -- Deposit (50%) | Full | Balance (số dư thu tại quầy lúc check-in)
    payment_method NVARCHAR(30) NOT NULL,       -- Credit Card | VNPay | Bank Transfer | Cash (chỉ thu tại quầy lễ tân)
    amount DECIMAL(18,2) NOT NULL,              -- số tiền của lần thanh toán này (đã gồm thuế & phí)
    payment_status NVARCHAR(30) NOT NULL,       -- Pending | Completed | Failed
    transaction_ref NVARCHAR(60) NULL,          -- mã giao dịch của cổng (mô phỏng)
    failure_reason NVARCHAR(200) NULL,
    paid_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_booking_payment_created DEFAULT SYSDATETIME(),
    CONSTRAINT CK_booking_payment_option CHECK (payment_option IN (N'Deposit', N'Full', N'Balance')),
    CONSTRAINT CK_booking_payment_method CHECK (payment_method IN (N'Credit Card', N'VNPay', N'Bank Transfer', N'Cash')),
    CONSTRAINT CK_booking_payment_status CHECK (payment_status IN (N'Pending', N'Completed', N'Failed')),
    CONSTRAINT CK_booking_payment_amount CHECK (amount > 0),
    CONSTRAINT FK_booking_payment_booking
        FOREIGN KEY (booking_id) REFERENCES booking(booking_id)
);
CREATE INDEX IX_booking_payment_booking ON booking_payment (booking_id);
GO

-- Room Booking: một suất ở của khách (một villa = một booking = một room_booking).
-- QUY TẮC GÁN VILLA: lúc khách đặt phòng hệ thống CHỈ giữ chỗ theo LOẠI villa (villa_category_id): số villa còn trống của loại
-- đó = số villa resort sở hữu - số room_booking của loại đó chồng ngày. Villa vật lý (villa.villa_number, ví dụ V-102) KHÔNG được
-- gán lúc đặt phòng: chỉ lễ tân gán khi khách check-in (villa_id IS NULL trong lúc status = 'Reserved').
-- LƯU Ý NGHIỆP VỤ: Khi Check-in tại Module 2 (WF02-S12), Module 2 sẽ:
-- 1. Lễ tân chọn villa vật lý cùng loại, sạch, trống; room_booking.villa_id được gán lúc này
-- 2. Chuyển room_booking sang status = 'Checked-In' và villa.front_desk_status = 'Occupied'
-- 3. Tạo residence_declaration
-- 4. KHỞI TẠO BẢN GHI folio VỚI folio_status = 'Open' ĐỂ MỞ TÀI KHOẢN CHI PHÍ TRUNG TÂM!
CREATE TABLE room_booking (
    room_booking_id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id INT NOT NULL,
    villa_category_id INT NOT NULL,       -- loại villa đã đặt (giữ chỗ theo số lượng)
    villa_id INT NULL,                    -- villa vật lý: NULL cho tới khi lễ tân gán lúc check-in
    assigned_villa_number NVARCHAR(50) NULL,
    check_in_actual DATETIME2 NULL,
    check_out_actual DATETIME2 NULL,
    status NVARCHAR(30) NOT NULL,
    CONSTRAINT CK_room_booking_status CHECK (
        status IN (N'Reserved', N'Checked-In', N'Checked-Out')
    ),
    -- Reserved => chưa có villa; Checked-In / Checked-Out => đã có villa
    CONSTRAINT CK_room_booking_assignment CHECK (
        (status = N'Reserved' AND villa_id IS NULL)
        OR (status IN (N'Checked-In', N'Checked-Out') AND villa_id IS NOT NULL)
    ),
    CONSTRAINT FK_room_booking_booking
        FOREIGN KEY (booking_id) REFERENCES booking(booking_id),
    CONSTRAINT FK_room_booking_category
        FOREIGN KEY (villa_category_id) REFERENCES villa_category(villa_category_id),
    -- villa được gán phải cùng loại với loại đã đặt (không kiểm tra khi villa_id = NULL)
    CONSTRAINT FK_room_booking_villa
        FOREIGN KEY (villa_id, villa_category_id) REFERENCES villa(villa_id, villa_category_id)
);
GO

-- Đếm số suất đã bán theo loại villa và ngày
CREATE INDEX IX_room_booking_category ON room_booking (villa_category_id) INCLUDE (booking_id, villa_id, status);
GO

CREATE TABLE residence_declaration (
    declaration_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    guest_name NVARCHAR(150) NOT NULL,
    id_type NVARCHAR(30) NULL,            -- CCCD | Passport (khai báo từng người: nhiều dòng / room_booking)
    id_number_encrypted NVARCHAR(MAX) NOT NULL,
    id_number_hash CHAR(64) NULL,         -- HMAC-SHA256 của số giấy tờ: dùng để chặn trùng (id_number_encrypted có IV ngẫu nhiên nên không so sánh được)
    nationality NVARCHAR(100) NOT NULL,
    declared_date DATETIME2 NOT NULL CONSTRAINT DF_residence_declared DEFAULT SYSDATETIME(),
    reported_to_authority BIT NOT NULL CONSTRAINT DF_residence_reported DEFAULT 0,
    -- Thông tin người khai báo và giấy tờ (xem SYNC [S18] ở cuối file cho database đã có dữ liệu). NULL ở các dòng khai báo cũ.
    -- Quy tắc ở ứng dụng (DeclarationRules): quốc tịch Việt Nam dùng CCCD / Passport (dưới 14 tuổi thêm Birth Certificate);
    -- quốc tịch khác CHỈ dùng Passport và phải có visa_status. nationality_code / issuing_country_code là mã ISO 3166-1 alpha-2.
    date_of_birth DATE NULL,
    gender NVARCHAR(10) NULL,
    nationality_code CHAR(2) NULL,           -- nationality (tên nước) vẫn giữ để hiển thị và tương thích dữ liệu cũ
    issuing_country_code CHAR(2) NULL,       -- nước cấp giấy tờ, khác với quốc tịch
    document_expiry_date DATE NULL,          -- NULL với CCCD không thời hạn và giấy khai sinh
    visa_status NVARCHAR(20) NULL,           -- chỉ khách nước ngoài: Visa | Exempt
    visa_number_encrypted NVARCHAR(MAX) NULL,
    visa_expiry_date DATE NULL,               -- cột cũ: form hiện tại không hỏi visa nữa (xem temporary_residence_until)
    -- Khách Việt Nam (form cổng dân cư quốc gia): nghề nghiệp, nơi làm việc, SĐT, dân tộc, địa chỉ thường trú / tạm trú, lý do lưu trú
    occupation NVARCHAR(100) NULL,
    workplace NVARCHAR(200) NULL,
    phone NVARCHAR(20) NULL,
    ethnicity NVARCHAR(50) NULL,
    residence_type NVARCHAR(20) NULL,        -- Permanent | Temporary | Other (thường trú | tạm trú | địa chỉ khác)
    address_country_code CHAR(2) NULL,       -- nước của địa chỉ khai báo (mặc định VN)
    address_province NVARCHAR(100) NULL,     -- tỉnh / thành phố
    address_ward NVARCHAR(100) NULL,         -- xã / phường / đặc khu
    address_detail NVARCHAR(300) NULL,       -- số nhà, đường phố, thôn xóm...
    stay_reason NVARCHAR(200) NULL,
    -- Khách nước ngoài (form NA17): họ tên, giới tính, ngày sinh, quốc tịch, số hộ chiếu đã có ở các cột trên;
    -- thêm thời hạn chứng nhận tạm trú. Thời gian lưu trú lấy từ booking, địa chỉ cơ sở lưu trú là của resort.
    temporary_residence_until DATE NULL,
    CONSTRAINT CK_residence_type CHECK (residence_type IS NULL OR residence_type IN (N'Permanent', N'Temporary', N'Other')),
    CONSTRAINT CK_residence_id_type CHECK (id_type IS NULL OR id_type IN (N'CCCD', N'Passport', N'Birth Certificate')),
    CONSTRAINT CK_residence_gender CHECK (gender IS NULL OR gender IN (N'Male', N'Female', N'Other')),
    CONSTRAINT CK_residence_visa_status CHECK (visa_status IS NULL OR visa_status IN (N'Visa', N'Exempt')),
    CONSTRAINT FK_residence_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);
-- một giấy tờ chỉ được khai báo một lần trong cùng một suất ở (CCCD / passport không được trùng giữa các khách của booking)
CREATE UNIQUE INDEX UX_residence_booking_id_hash ON residence_declaration (room_booking_id, id_number_hash)
    WHERE id_number_hash IS NOT NULL;
-- tra cứu giấy tờ đã khai báo ở booking khác còn hiệu lực
CREATE INDEX IX_residence_id_hash ON residence_declaration (id_number_hash) INCLUDE (room_booking_id)
    WHERE id_number_hash IS NOT NULL;
-- Panel check-in của lễ tân (UC08) đọc khai báo theo suất ở, và từ booking sang suất ở.
-- UX_residence_booking_id_hash có filter nên không phục vụ được các dòng cũ chưa có id_number_hash.
CREATE INDEX IX_residence_room_booking ON residence_declaration (room_booking_id);
CREATE INDEX IX_room_booking_booking ON room_booking (booking_id);
GO

-- Danh sách chờ villa của lễ tân (UC08 AF08-2): khách đến sớm mà chưa có villa Vacant + Clean của loại đã đặt.
-- Thứ tự chờ = queued_at; villa vẫn chỉ được gán lúc check-in (khi đó dòng chuyển sang 'Assigned').
CREATE TABLE arrival_waitlist (
    waitlist_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    queued_by_account_id INT NOT NULL,
    queued_at DATETIME2 NOT NULL CONSTRAINT DF_arrival_waitlist_queued DEFAULT SYSDATETIME(),
    status NVARCHAR(20) NOT NULL CONSTRAINT DF_arrival_waitlist_status DEFAULT N'Waiting',
    resolved_at DATETIME2 NULL,
    CONSTRAINT CK_arrival_waitlist_status CHECK (status IN (N'Waiting', N'Assigned', N'Removed')),
    CONSTRAINT FK_arrival_waitlist_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_arrival_waitlist_account
        FOREIGN KEY (queued_by_account_id) REFERENCES account(account_id)
);
-- mỗi suất ở chỉ có tối đa một dòng đang chờ
CREATE UNIQUE INDEX UX_arrival_waitlist_waiting ON arrival_waitlist (room_booking_id) WHERE status = N'Waiting';
GO

-- ============================================================
-- MODULE 3: SPA SCHEDULING
-- ============================================================

CREATE TABLE spa_session (
    session_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    recipient_guest_profile_id INT NULL,
    recipient_declaration_id INT NULL,    -- khách lưu trú CHỈ CÓ TÊN trong residence_declaration (không tài khoản); khi có thì recipient_guest_profile_id = NULL
    spa_service_id INT NOT NULL,
    therapist_account_id INT NOT NULL,
    treatment_room_id INT NOT NULL,
    session_date DATE NOT NULL,
    start_time DATETIME2 NOT NULL,
    end_time DATETIME2 NOT NULL,
    session_status NVARCHAR(30) NOT NULL,
    is_extra BIT NOT NULL,
    payment_mode NVARCHAR(20) NULL,       -- 'ROOM' | 'PAY_AT_USE' (chỉ dùng khi is_extra = 1)
    gateway_txn_ref NVARCHAR(100) NULL,   -- Mã giao dịch khi thanh toán PAY_AT_USE online
    hold_expires_at DATETIME2 NULL,       -- Hạn giữ chỗ khi ở trạng thái 'Pending Payment'
    charge_amount DECIMAL(18,2) NULL,     -- Giá đóng băng tại thời điểm đặt (is_extra = 1)
    notes NVARCHAR(MAX) NULL,
    completed_at DATETIME2 NULL,
    booked_by_guest_profile_id INT NULL,  -- NGƯỜI ĐẶT LỊCH là người ở phòng có tài khoản (khách chọn trong danh sách người ở phòng)
    booked_by_declaration_id INT NULL,    -- NGƯỜI ĐẶT LỊCH là khách đi cùng CHỈ CÓ TÊN trong bản khai (đặt từ máy người khác)
    booked_by_account_id INT NULL,        -- tài khoản thực sự bấm đặt (khách hoặc lễ tân); lễ tân đặt → hai cột trên NULL
    -- KẾT QUẢ BUỔI (Completed / No-Show): ai đóng, lúc nào, bằng cách nào. Luôn là một người đóng. NULL ở dòng cũ
    outcome_recorded_at DATETIME2 NULL,
    outcome_by_account_id INT NULL,
    outcome_source NVARCHAR(20) NULL,     -- 'THERAPIST' | 'RECEPTION' | 'ADMIN' (không có tự đóng — quyết định 2026-11-03)
    outcome_correction_reason NVARCHAR(500) NULL, -- lý do khi Admin hiệu chỉnh kết quả đã đóng (chỉ khi outcome_source = 'ADMIN')
    -- HUỶ BUỔI: ai huỷ, vai trò, lúc nào, lý do. NULL ở dòng cũ chưa điền ngược được
    cancelled_at DATETIME2 NULL,
    cancelled_by_account_id INT NULL,
    cancelled_by_role NVARCHAR(20) NULL,  -- 'GUEST' | 'RECEPTION' | 'THERAPIST' | 'ADMIN'
    cancel_reason_code NVARCHAR(30) NULL, -- lý do chọn từ danh sách cố định, câu chữ hiển thị trung tính (không lộ dữ liệu sức khoẻ)
    cancel_reason_text NVARCHAR(500) NULL,-- lý do tự nhập của lễ tân / Admin (nhân viên xem; không ghi dữ liệu sức khoẻ)
    cancel_note NVARCHAR(MAX) NULL,       -- ghi chú riêng của therapist khi huỷ, MÃ HOÁ như notes ('v1:...'); chỉ therapist / Admin xem
    -- LIỆU TRÌNH ĐÔI (Couples Massage): hai buổi của MỘT lần đặt cặp có cùng couple_group_id = session_id của buổi thứ nhất
    couple_group_id INT NULL,             -- NULL = buổi một người (hoặc buổi đôi đặt trước khi có luật đặt theo cặp)
    CONSTRAINT CK_spa_session_time CHECK (end_time > start_time),
    CONSTRAINT CK_spa_session_status CHECK (
        session_status IN (
            N'Scheduled', N'Pending Payment', N'Completed',
            N'No-Show', N'Cancelled'
        )
    ),
    CONSTRAINT CK_spa_session_payment_mode CHECK (
        payment_mode IS NULL OR payment_mode IN (N'ROOM', N'PAY_AT_USE')
    ),
    CONSTRAINT FK_spa_session_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_spa_session_recipient
        FOREIGN KEY (recipient_guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_spa_session_recipient_decl
        FOREIGN KEY (recipient_declaration_id) REFERENCES residence_declaration(declaration_id),
    CONSTRAINT CK_spa_session_one_recipient CHECK (recipient_guest_profile_id IS NULL OR recipient_declaration_id IS NULL),
    CONSTRAINT FK_spa_session_booked_by_profile
        FOREIGN KEY (booked_by_guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_spa_session_booked_by_decl
        FOREIGN KEY (booked_by_declaration_id) REFERENCES residence_declaration(declaration_id),
    CONSTRAINT FK_spa_session_booked_by_account
        FOREIGN KEY (booked_by_account_id) REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_one_booker CHECK (booked_by_guest_profile_id IS NULL OR booked_by_declaration_id IS NULL),
    CONSTRAINT FK_spa_session_outcome_by
        FOREIGN KEY (outcome_by_account_id) REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_outcome_source CHECK (
        outcome_source IS NULL OR outcome_source IN (N'THERAPIST', N'RECEPTION', N'ADMIN')
    ),
    CONSTRAINT CK_spa_session_outcome_fields CHECK (
        (outcome_recorded_at IS NULL AND outcome_by_account_id IS NULL AND outcome_source IS NULL)
        OR (outcome_recorded_at IS NOT NULL AND outcome_by_account_id IS NOT NULL AND outcome_source IS NOT NULL
            AND session_status IN (N'Completed', N'No-Show'))
    ),
    CONSTRAINT CK_spa_session_outcome_correction CHECK (
        outcome_correction_reason IS NULL OR outcome_source = N'ADMIN'
    ),
    CONSTRAINT FK_spa_session_cancelled_by
        FOREIGN KEY (cancelled_by_account_id) REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_cancelled_role CHECK (
        cancelled_by_role IS NULL OR cancelled_by_role IN (N'GUEST', N'RECEPTION', N'THERAPIST', N'ADMIN')
    ),
    CONSTRAINT CK_spa_session_cancel_reason_code CHECK (
        cancel_reason_code IS NULL OR cancel_reason_code IN (
            N'GUEST_REQUEST', N'THERAPIST_UNAVAILABLE', N'UNSAFE_TO_PERFORM',
            N'OPERATIONAL_ISSUE', N'OUTCOME_CORRECTION', N'OTHER'
        )
    ),
    CONSTRAINT CK_spa_session_cancel_fields CHECK (
        (cancelled_at IS NULL AND cancelled_by_account_id IS NULL AND cancelled_by_role IS NULL
            AND cancel_reason_code IS NULL AND cancel_reason_text IS NULL AND cancel_note IS NULL)
        OR (cancelled_at IS NOT NULL AND cancelled_by_account_id IS NOT NULL AND cancelled_by_role IS NOT NULL
            AND cancel_reason_code IS NOT NULL AND session_status = N'Cancelled')
    ),
    CONSTRAINT FK_spa_session_service
        FOREIGN KEY (spa_service_id) REFERENCES spa_service(spa_service_id),
    CONSTRAINT FK_spa_session_therapist
        FOREIGN KEY (therapist_account_id) REFERENCES account(account_id),
    CONSTRAINT FK_spa_session_treatment_room
        FOREIGN KEY (treatment_room_id) REFERENCES treatment_room(treatment_room_id)
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_spa_session_txn
ON spa_session (gateway_txn_ref)
WHERE gateway_txn_ref IS NOT NULL;
GO

-- Liệu trình đôi: tìm buổi còn lại của cặp (huỷ / đổi lịch cả cặp)
CREATE NONCLUSTERED INDEX IX_spa_session_couple
ON spa_session (couple_group_id)
WHERE couple_group_id IS NOT NULL;
GO

CREATE TABLE therapist_schedule (
    schedule_id INT IDENTITY(1,1) PRIMARY KEY,
    therapist_account_id INT NOT NULL,
    work_date DATE NOT NULL,
    start_time DATETIME2 NOT NULL,
    end_time DATETIME2 NOT NULL,
    is_available BIT NOT NULL,
    CONSTRAINT CK_therapist_schedule_time CHECK (end_time > start_time),
    CONSTRAINT FK_therapist_schedule_account
        FOREIGN KEY (therapist_account_id) REFERENCES account(account_id)
);
GO

-- ============================================================
-- MODULE 4: DIETARY & F&B
-- ============================================================

CREATE TABLE menu_item (
    menu_item_id INT IDENTITY(1,1) PRIMARY KEY,
    item_name NVARCHAR(150) NOT NULL,
    description NVARCHAR(MAX) NULL,
    category NVARCHAR(100) NOT NULL,
    meal_type NVARCHAR(100) NOT NULL,
    price DECIMAL(18,2) NOT NULL,
    allergens NVARCHAR(MAX) NOT NULL,
    dietary_tags NVARCHAR(MAX) NULL,
    image_path NVARCHAR(260) NULL,
    is_available BIT NOT NULL CONSTRAINT DF_menu_available DEFAULT 1,
    CONSTRAINT CK_menu_price CHECK (price >= 0)
);
GO

CREATE TABLE daily_meal_order (
    meal_order_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    ordered_by_guest_profile_id INT NULL,
    order_date DATE NOT NULL,
    meal_time NVARCHAR(50) NOT NULL,
    order_status NVARCHAR(50) NOT NULL,
    is_package_included BIT NOT NULL,
    special_instructions NVARCHAR(MAX) NULL,
    -- M4: lúc khách đặt đơn — khách chỉ được chỉnh sửa / huỷ trong fnb.change.window.minutes (mặc định 5) phút đầu.
    --     Ứng dụng tự ghi giờ từ Clock của Service; DEFAULT chỉ dùng cho dữ liệu mẫu chèn bằng script.
    ordered_at DATETIME2(0) NULL CONSTRAINT DF_daily_meal_ordered_at DEFAULT SYSDATETIME(),
    CONSTRAINT CK_daily_meal_time CHECK (
        meal_time IN (N'Breakfast', N'Lunch', N'Dinner')
    ),
    CONSTRAINT CK_daily_meal_status CHECK (
        order_status IN (
            N'Ordered', N'Preparing', N'Ready for Delivery',
            N'Delivered', N'Cancelled', N'Returned'
        )
    ),
    CONSTRAINT FK_daily_meal_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_daily_meal_guest
        FOREIGN KEY (ordered_by_guest_profile_id) REFERENCES guest_profile(guest_profile_id)
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_daily_meal_guest_slot
ON daily_meal_order (ordered_by_guest_profile_id, order_date, meal_time)
WHERE order_status <> N'Cancelled' AND ordered_by_guest_profile_id IS NOT NULL;
GO

CREATE TABLE meal_order_item (
    order_item_id INT IDENTITY(1,1) PRIMARY KEY,
    meal_order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT NOT NULL,
    item_price_at_order DECIMAL(18,2) NOT NULL,
    CONSTRAINT CK_meal_item_quantity CHECK (quantity > 0),
    CONSTRAINT CK_meal_item_price CHECK (item_price_at_order >= 0),
    CONSTRAINT FK_meal_item_order
        FOREIGN KEY (meal_order_id) REFERENCES daily_meal_order(meal_order_id),
    CONSTRAINT FK_meal_item_menu
        FOREIGN KEY (menu_item_id) REFERENCES menu_item(menu_item_id)
);
GO

-- ============================================================
-- MODULE 4 / MODULE 5 INTEGRATION: EXTRA F&B ORDERS
-- ============================================================
-- LƯU Ý ĐẶC TẢ NGHIỆP VỤ (BUSINESS RULES & ARCHITECTURE):
-- 1. Hai chế độ thanh toán (ADR-M4-006):
--    - ROOM: Ghi nợ vào folio phòng. Lúc đặt món, hệ thống tự động sinh folio_line_item (source_module = 'M4').
--    - PAY_AT_USE: Khách trả ngay tại chỗ (VNPay QR / Thẻ / Tiền mặt). Khi thanh toán thành công, hệ thống
--      sinh folio_line_item (source_module = 'M4') VÀ sinh bản ghi payment (payment_type = 'Point of Use').
--
-- 2. QUY TẮC MODULE 5 LẤY TIỀN MÓN ĂN (NGĂN CHẶN DOUBLE COUNTING):
--    Module 5 lấy tiền món ăn từ ĐÚNG MỘT NGUỒN DUY NHẤT:
--    - Cách A (Khuyến nghị - Theo Sổ cái Folio):
--        Lấy từ `folio_line_item` WHERE `source_module = 'M4'`.
--        Khi tính Balance Due, hệ thống trừ đi các khoản đã trả trong bảng `payment`:
--        Balance Due = Sum(folio_line_item) - Sum(payment WHERE payment_type IN ('Booking Payment', 'Point of Use')).
--        (Booking Payment = cọc 50% hoặc thanh toán đủ đã ghi ở booking_payment; phần còn lại thu lúc check-out.)
--        Khoản PAY_AT_USE đã có payment('Point of Use') tương ứng triệt tiêu về 0, không thu 2 lần!
--    - Cách B (Theo bảng nghiệp vụ riêng):
--        Chỉ lấy từ `extra_fb_order` WHERE `payment_mode = 'ROOM'` (bỏ qua toàn bộ các đơn PAY_AT_USE).
--        Nếu theo cách B thì TUYỆT ĐỐI KHÔNG đọc `folio_line_item` có `source_module = 'M4'`, và KHÔNG trừ Point of Use.
--    => TUYỆT ĐỐI KHÔNG lấy cả hai nguồn (vừa line item vừa extra_fb_order) vì sẽ bị tính trùng 2 lần chi phí!
--
-- 3. TRẠNG THÁI ĐƠN ĂN CHẶN CHECK-OUT (BR-02 Consolidated Billing Lock):
--    Trạng thái chặn Check-out phải là:
--        'Pending Payment', 'Ordered', 'Preparing', 'Ready for Delivery'
--    (Thay cho chuỗi 'Pending' vốn KHÔNG TỒN TẠI trong database).
--    Chỉ có 'Delivered' (đã giao hoàn tất) và 'Cancelled' (đã hủy) là cho phép Check-out!
-- ============================================================

CREATE TABLE extra_fb_order (
    extra_fb_order_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    ordered_by_guest_profile_id INT NULL,
    order_date DATE NOT NULL,
    order_time DATETIME2 NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    order_status NVARCHAR(50) NOT NULL,
    payment_mode NVARCHAR(20) NOT NULL CONSTRAINT DF_extra_fb_payment_mode DEFAULT N'ROOM',
    gateway_txn_ref NVARCHAR(100) NULL,
    CONSTRAINT CK_extra_fb_total CHECK (total_amount >= 0),
    CONSTRAINT CK_extra_fb_payment_mode CHECK (
        payment_mode IN (N'ROOM', N'PAY_AT_USE')
    ),
    CONSTRAINT CK_extra_fb_status CHECK (
        order_status IN (
            N'Pending Payment', N'Ordered', N'Preparing',
            N'Ready for Delivery', N'Delivered', N'Cancelled', N'Returned'
        )
    ),
    CONSTRAINT FK_extra_fb_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_extra_fb_guest
        FOREIGN KEY (ordered_by_guest_profile_id) REFERENCES guest_profile(guest_profile_id)
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_extra_fb_txn
ON extra_fb_order (gateway_txn_ref)
WHERE gateway_txn_ref IS NOT NULL;
GO

CREATE TABLE extra_fb_order_item (
    extra_fb_item_id INT IDENTITY(1,1) PRIMARY KEY,
    extra_fb_order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT NOT NULL,
    item_price_at_order DECIMAL(18,2) NOT NULL,
    CONSTRAINT CK_extra_fb_item_quantity CHECK (quantity > 0),
    CONSTRAINT CK_extra_fb_item_price CHECK (item_price_at_order >= 0),
    CONSTRAINT FK_extra_fb_item_order
        FOREIGN KEY (extra_fb_order_id) REFERENCES extra_fb_order(extra_fb_order_id),
    CONSTRAINT FK_extra_fb_item_menu
        FOREIGN KEY (menu_item_id) REFERENCES menu_item(menu_item_id)
);
GO

-- ============================================================
-- MODULE 5: CHECKOUT, CONSOLIDATED FOLIO & ANALYTICS
-- ============================================================
-- LƯU Ý PHÂN ĐỊNH TRÁCH NHIỆM (MODULE RESPONSIBILITY MATRIX):
-- 1. AI TẠO FOLIO OPEN LÚC CHECK-IN?
--    -> MODULE 2 TẠO!
--    Lý do: Khi khách check-in tại quầy Lễ tân (WF02-S12), Module 2 ghi nhận room_booking
--    sang 'Checked-In' và đồng thời tạo bản ghi `folio` ở trạng thái `'Open'` gắn với room_booking_id.
--    Tài khoản chi phí trung tâm (Folio Open) này là điều kiện tiên quyết để các module
--    M3 (Spa), M4 (F&B), M6 (Minibar, Laundry) có thể hạch toán dòng phí (folio_line_item) trong suốt kỳ nghỉ.
-- 2. VAI TRÒ CỦA MODULE 5:
--    -> Module 5 quản lý Giai đoạn Trả phòng (Departure / Check-out - WF06):
--    - Kiểm tra điều kiện chặn: không còn ca Spa 'Scheduled'/'Pending Payment', không còn đơn ăn
--      'Pending Payment'/'Ordered'/'Preparing'/'Ready for Delivery'.
--    - Tổng hợp toàn bộ dòng chi phí (M2, M3, M4, M6), đối trừ khoản đã thanh toán lúc booking (Booking Payment = tổng booking_payment Completed: cọc 50% hoặc thanh toán đủ) và các khoản trả tại chỗ (Point of Use).
--    - Chốt snapshot hóa đơn: chuyển folio_status từ 'Open' -> 'Finalized'.
--    - Thu số dư balance_due: tạo bản ghi payment (payment_type = 'Final Settlement'), chuyển folio_status -> 'Paid'.
--    - Hoàn tất trả phòng: chuyển room_booking.status = 'Checked-Out', đổi villa.front_desk_status = 'Vacant',
--      đổi villa.housekeeping_status = 'Dirty' (BR-13) để bàn giao dọn dẹp cho Module 6.
-- ============================================================

CREATE TABLE folio (
    folio_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    total_package_cost DECIMAL(18,2) NULL,
    total_extra_spa DECIMAL(18,2) NULL,
    total_extra_fb DECIMAL(18,2) NULL,
    total_minibar DECIMAL(18,2) NULL,
    total_laundry DECIMAL(18,2) NULL,
    booking_paid DECIMAL(18,2) NULL,      -- đã thanh toán lúc booking (cọc 50% hoặc đủ) = tổng booking_payment Completed của booking
    balance_due DECIMAL(18,2) NULL,
    folio_status NVARCHAR(30) NOT NULL,
    generated_at DATETIME2 NOT NULL CONSTRAINT DF_folio_generated DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_folio_room_booking UNIQUE (room_booking_id),
    CONSTRAINT CK_folio_status CHECK (
        folio_status IN (N'Open', N'Finalized', N'Paid')
    ),
    CONSTRAINT FK_folio_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);
GO

CREATE TABLE folio_line_item (
    line_item_id INT IDENTITY(1,1) PRIMARY KEY,
    folio_id INT NOT NULL,
    charge_type NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    charge_date DATETIME2 NOT NULL,
    source_module NVARCHAR(10) NOT NULL,
    CONSTRAINT CK_folio_source_module CHECK (
        source_module IN (N'M2', N'M3', N'M4', N'M6')
    ),
    CONSTRAINT FK_folio_line_folio
        FOREIGN KEY (folio_id) REFERENCES folio(folio_id)
);
GO

CREATE TABLE payment (
    payment_id INT IDENTITY(1,1) PRIMARY KEY,
    folio_id INT NOT NULL,
    payment_type NVARCHAR(50) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    payment_method NVARCHAR(50) NOT NULL,
    gateway_ref NVARCHAR(255) NULL,
    payment_status NVARCHAR(50) NOT NULL,
    paid_at DATETIME2 NULL,
    CONSTRAINT CK_payment_type CHECK (
        payment_type IN (
            N'Booking Payment',     -- Thanh toán tiền phòng lúc booking (M2); khoản cọc / thanh toán khi đặt nằm ở bảng booking_payment
            N'Final Settlement',    -- Quyết toán số dư lúc Checkout (M5)
            N'Point of Use',        -- Trả ngay tại chỗ khi dùng dịch vụ Spa/F&B (M3/M4)
            N'Refund'               -- Hoàn tiền nếu khách trả thừa hoặc hủy dịch vụ
        )
    ),
    CONSTRAINT CK_payment_method CHECK (
        payment_method IN (N'Cash', N'Credit Card', N'VNPay', N'Bank Transfer')
    ),
    CONSTRAINT CK_payment_status CHECK (
        payment_status IN (
            N'Pending', N'Completed', N'Pending Reconciliation', N'Failed'
        )
    ),
    CONSTRAINT CK_payment_amount CHECK (amount >= 0),
    CONSTRAINT FK_payment_folio
        FOREIGN KEY (folio_id) REFERENCES folio(folio_id)
);
GO

CREATE TABLE review (
    review_id INT IDENTITY(1,1) PRIMARY KEY,
    guest_profile_id INT NOT NULL,
    booking_id INT NOT NULL,
    star_rating INT NOT NULL,
    review_text NVARCHAR(MAX) NOT NULL,
    submitted_at DATETIME2 NOT NULL CONSTRAINT DF_review_submitted DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_review_booking UNIQUE (booking_id),
    CONSTRAINT CK_review_rating CHECK (star_rating BETWEEN 1 AND 5),
    CONSTRAINT FK_review_guest
        FOREIGN KEY (guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_review_booking
        FOREIGN KEY (booking_id) REFERENCES booking(booking_id)
);
GO

-- ============================================================
-- MODULE 6: HOUSEKEEPING & MAINTENANCE
-- ============================================================

CREATE TABLE cleaning_task (
    task_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_id INT NULL,
    treatment_room_id INT NULL,           -- dọn phòng spa (UC26 nhóm LOW); đúng một trong villa_id / treatment_room_id
    assigned_account_id INT NULL,
    task_type NVARCHAR(100) NOT NULL,
    priority NVARCHAR(20) NOT NULL,
    status NVARCHAR(50) NOT NULL,
    assigned_at DATETIME2 NULL,
    completed_at DATETIME2 NULL,
    notes NVARCHAR(MAX) NULL,
    CONSTRAINT CK_cleaning_priority CHECK (
        priority IN (N'High', N'Medium', N'Low')
    ),
    CONSTRAINT CK_cleaning_target CHECK (
        (villa_id IS NOT NULL AND treatment_room_id IS NULL)
        OR (villa_id IS NULL AND treatment_room_id IS NOT NULL)
    ),
    CONSTRAINT CK_cleaning_status CHECK (status IN (N'Pending', N'In Progress', N'Completed')),
    CONSTRAINT CK_cleaning_completed CHECK (
        (status = N'Completed' AND completed_at IS NOT NULL)
        OR (status <> N'Completed' AND completed_at IS NULL)
    ),
    CONSTRAINT CK_cleaning_in_progress CHECK (status <> N'In Progress' OR assigned_account_id IS NOT NULL),
    CONSTRAINT FK_cleaning_villa
        FOREIGN KEY (villa_id) REFERENCES villa(villa_id),
    CONSTRAINT FK_cleaning_treatment_room
        FOREIGN KEY (treatment_room_id) REFERENCES treatment_room(treatment_room_id),
    CONSTRAINT FK_cleaning_account
        FOREIGN KEY (assigned_account_id) REFERENCES account(account_id)
);
GO
-- mỗi villa / phòng spa chỉ có tối đa một task đang mở
CREATE UNIQUE INDEX UX_cleaning_open_villa ON cleaning_task (villa_id)
    WHERE status IN (N'Pending', N'In Progress') AND villa_id IS NOT NULL;
CREATE UNIQUE INDEX UX_cleaning_open_room ON cleaning_task (treatment_room_id)
    WHERE status IN (N'Pending', N'In Progress') AND treatment_room_id IS NOT NULL;
CREATE INDEX IX_cleaning_assignee_open ON cleaning_task (assigned_account_id, status)
    INCLUDE (villa_id, treatment_room_id);
GO

-- Danh mục minibar / amenity do Module 6 ghi số lượng (áp dụng đơn giá resort tự động đẩy Folio)
CREATE TABLE ancillary_item (
    item_code NVARCHAR(30) NOT NULL CONSTRAINT PK_ancillary_item PRIMARY KEY,
    item_name NVARCHAR(150) NOT NULL,
    item_category NVARCHAR(20) NOT NULL
        CONSTRAINT CK_ancillary_item_category CHECK (item_category IN (N'MINIBAR', N'AMENITY')),
    unit_label NVARCHAR(30) NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL CONSTRAINT DF_ancillary_unit_price DEFAULT 0.00,
    default_par_qty INT NULL
        CONSTRAINT CK_ancillary_item_par CHECK (default_par_qty IS NULL OR default_par_qty >= 0),
    display_order INT NOT NULL CONSTRAINT DF_ancillary_item_order DEFAULT 100,
    is_active BIT NOT NULL CONSTRAINT DF_ancillary_item_active DEFAULT 1
);
GO

CREATE TABLE minibar_consumption (
    consumption_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    item_name NVARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(18,2) NULL,        -- Module 6 để NULL; Module 5 điền khi định giá
    recorded_at DATETIME2 NOT NULL CONSTRAINT DF_minibar_recorded DEFAULT SYSDATETIME(),
    item_code NVARCHAR(30) NULL,
    item_category NVARCHAR(20) NOT NULL CONSTRAINT DF_minibar_category DEFAULT N'MINIBAR',
    recorded_by_account_id INT NULL,
    submission_id UNIQUEIDENTIFIER NULL,
    billing_status NVARCHAR(20) NOT NULL CONSTRAINT DF_minibar_billing DEFAULT N'Unbilled',
    folio_line_item_id INT NULL,
    CONSTRAINT CK_minibar_quantity CHECK (quantity > 0),
    CONSTRAINT CK_minibar_price CHECK (unit_price IS NULL OR unit_price >= 0),
    CONSTRAINT CK_minibar_category CHECK (item_category IN (N'MINIBAR', N'AMENITY')),
    CONSTRAINT CK_minibar_billing CHECK (billing_status IN (N'Unbilled', N'Billed', N'Waived')),
    CONSTRAINT CK_minibar_billed_has_price CHECK (
        billing_status <> N'Billed' OR (unit_price IS NOT NULL AND folio_line_item_id IS NOT NULL)
    ),
    CONSTRAINT FK_minibar_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_minibar_item FOREIGN KEY (item_code) REFERENCES ancillary_item(item_code),
    CONSTRAINT FK_minibar_recorder FOREIGN KEY (recorded_by_account_id) REFERENCES account(account_id),
    CONSTRAINT FK_minibar_line_item FOREIGN KEY (folio_line_item_id) REFERENCES folio_line_item(line_item_id)
);
GO
CREATE INDEX IX_minibar_unbilled ON minibar_consumption (room_booking_id, billing_status);
CREATE INDEX IX_minibar_submission ON minibar_consumption (submission_id) WHERE submission_id IS NOT NULL;
GO

CREATE TABLE maintenance_report (
    report_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_id INT NOT NULL,
    reported_by_account_id INT NOT NULL,
    issue_description NVARCHAR(MAX) NOT NULL,
    severity NVARCHAR(50) NOT NULL,
    impact_level NVARCHAR(30) NOT NULL,
    reported_at DATETIME2 NOT NULL CONSTRAINT DF_maintenance_reported DEFAULT SYSDATETIME(),
    resolved_at DATETIME2 NULL,
    status NVARCHAR(50) NOT NULL,
    equipment_name NVARCHAR(150) NULL,
    resolved_by_account_id INT NULL,
    resolution_note NVARCHAR(1000) NULL,
    CONSTRAINT CK_maintenance_impact CHECK (
        impact_level IN (N'OOO', N'OOS', N'None')
    ),
    CONSTRAINT CK_maintenance_status CHECK (status IN (N'Reported', N'In Progress', N'Resolved')),
    CONSTRAINT CK_maintenance_severity CHECK (severity IN (N'Critical', N'Major', N'Minor')),
    CONSTRAINT CK_maintenance_resolved CHECK (
        (status = N'Resolved' AND resolved_at IS NOT NULL)
        OR (status <> N'Resolved' AND resolved_at IS NULL)
    ),
    CONSTRAINT FK_maintenance_villa
        FOREIGN KEY (villa_id) REFERENCES villa(villa_id),
    CONSTRAINT FK_maintenance_reporter
        FOREIGN KEY (reported_by_account_id) REFERENCES account(account_id),
    CONSTRAINT FK_maintenance_resolver
        FOREIGN KEY (resolved_by_account_id) REFERENCES account(account_id)
);
GO
CREATE INDEX IX_maintenance_villa_open ON maintenance_report (villa_id, status)
    INCLUDE (impact_level, severity);
GO

CREATE TABLE laundry_request (
    laundry_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    item_count INT NOT NULL,
    total_charge DECIMAL(18,2) NULL,      -- Module 6 để NULL; Module 5 điền khi định giá
    requested_at DATETIME2 NOT NULL CONSTRAINT DF_laundry_requested DEFAULT SYSDATETIME(),
    status NVARCHAR(50) NOT NULL,
    service_type NVARCHAR(30) NULL,
    turnaround NVARCHAR(20) NULL,
    recorded_by_account_id INT NULL,
    delivered_at DATETIME2 NULL,
    delivered_by_account_id INT NULL,
    submission_id UNIQUEIDENTIFIER NULL,
    billing_status NVARCHAR(20) NOT NULL CONSTRAINT DF_laundry_billing DEFAULT N'Unbilled',
    folio_line_item_id INT NULL,
    CONSTRAINT CK_laundry_item_count CHECK (item_count > 0),
    CONSTRAINT CK_laundry_charge CHECK (total_charge IS NULL OR total_charge >= 0),
    CONSTRAINT CK_laundry_service CHECK (
        service_type IS NULL OR service_type IN (N'Wash & Fold', N'Dry Cleaning', N'Express Eco-Steam')
    ),
    CONSTRAINT CK_laundry_turnaround CHECK (turnaround IS NULL OR turnaround IN (N'Standard', N'Express')),
    CONSTRAINT CK_laundry_billing CHECK (billing_status IN (N'Unbilled', N'Billed', N'Waived')),
    CONSTRAINT CK_laundry_status CHECK (status IN (N'Processing', N'Delivered')),
    CONSTRAINT CK_laundry_delivered CHECK (
        (status = N'Delivered' AND delivered_at IS NOT NULL) OR (status = N'Processing' AND delivered_at IS NULL)
    ),
    CONSTRAINT CK_laundry_billed_has_price CHECK (
        billing_status <> N'Billed' OR (total_charge IS NOT NULL AND folio_line_item_id IS NOT NULL)
    ),
    CONSTRAINT FK_laundry_room_booking
        FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_laundry_recorder FOREIGN KEY (recorded_by_account_id) REFERENCES account(account_id),
    CONSTRAINT FK_laundry_deliverer FOREIGN KEY (delivered_by_account_id) REFERENCES account(account_id),
    CONSTRAINT FK_laundry_line_item FOREIGN KEY (folio_line_item_id) REFERENCES folio_line_item(line_item_id)
);
GO
CREATE UNIQUE INDEX UX_laundry_submission ON laundry_request (submission_id) WHERE submission_id IS NOT NULL;
CREATE INDEX IX_laundry_unbilled ON laundry_request (room_booking_id, billing_status) INCLUDE (status);
GO

CREATE TABLE laundry_request_item (
    laundry_item_id INT IDENTITY(1,1) CONSTRAINT PK_laundry_request_item PRIMARY KEY,
    laundry_id INT NOT NULL CONSTRAINT FK_laundry_item_request REFERENCES laundry_request(laundry_id),
    garment_category NVARCHAR(50) NOT NULL,
    quantity INT NOT NULL CONSTRAINT CK_laundry_item_qty CHECK (quantity > 0),
    CONSTRAINT UQ_laundry_item_category UNIQUE (laundry_id, garment_category)
);
GO

-- Biểu giá giặt ủi resort (Module 6 tính tiền tự động theo gói dịch vụ và thời gian nhận đồ)
CREATE TABLE laundry_pricing (
    pricing_id INT IDENTITY(1,1) PRIMARY KEY,
    service_type NVARCHAR(50) NOT NULL,
    turnaround NVARCHAR(20) NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    CONSTRAINT UQ_laundry_pricing UNIQUE (service_type, turnaround)
);
GO

-- ============================================================
-- PERFORMANCE & OPERATIONAL INDEXES
-- ============================================================

CREATE NONCLUSTERED INDEX IX_daily_meal_date ON daily_meal_order (order_date, meal_time) INCLUDE (order_status, room_booking_id);
CREATE NONCLUSTERED INDEX IX_extra_fb_date ON extra_fb_order (order_date) INCLUDE (order_status, room_booking_id, payment_mode);
CREATE NONCLUSTERED INDEX IX_health_guest_cat ON health_profile (guest_profile_id, data_category) INCLUDE (consent_given, is_deleted);
CREATE NONCLUSTERED INDEX IX_folio_line_item_folio ON folio_line_item (folio_id) INCLUDE (charge_type, amount, source_module, charge_date);
CREATE NONCLUSTERED INDEX IX_payment_folio_status ON payment (folio_id, payment_status) INCLUDE (amount, payment_type, payment_method, paid_at);
CREATE NONCLUSTERED INDEX IX_spa_session_reporting ON spa_session (session_date, session_status) INCLUDE (therapist_account_id, start_time, end_time, room_booking_id);
GO

-- ============================================================
-- SYNC BLOCK (idempotent) — đồng bộ schema với code đã merge M1→M6
-- Mỗi lệnh chỉ chạy khi chưa có (chạy lại nhiều lần an toàn). Dùng chung cho:
--   * resort.sql              : chạy ngay sau khi tạo bảng, trước dữ liệu mẫu
-- Lý do từng mục xem MERGE-NOTES.md (cột "Code gọi gì").
-- ============================================================

-- [S1] M2 — bảng thành viên gắn vào phòng (RoomBookingDaoImpl M2 + spa/support/RoomBookingDaoImpl M3 đều JOIN bảng này)
IF OBJECT_ID(N'dbo.room_booking_member', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.room_booking_member (
        room_booking_member_id INT IDENTITY(1,1) PRIMARY KEY,
        room_booking_id INT NOT NULL,
        guest_profile_id INT NOT NULL,
        linked_at DATETIME2 NOT NULL CONSTRAINT DF_room_booking_member_linked DEFAULT SYSDATETIME(),
        CONSTRAINT UX_room_booking_member UNIQUE (room_booking_id, guest_profile_id),
        CONSTRAINT FK_room_booking_member_rb
            FOREIGN KEY (room_booking_id) REFERENCES dbo.room_booking(room_booking_id),
        CONSTRAINT FK_room_booking_member_guest
            FOREIGN KEY (guest_profile_id) REFERENCES dbo.guest_profile(guest_profile_id)
    );
    CREATE NONCLUSTERED INDEX IX_room_booking_member_guest
        ON dbo.room_booking_member (guest_profile_id) INCLUDE (room_booking_id);
END;
GO

-- [S2] M1 — định danh SSO (DEP-M1-3). Code hiện chỉ có đăng nhập SSO giả lập; bảng giữ sẵn cho SSO thật.
IF OBJECT_ID(N'dbo.account_sso_identity', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.account_sso_identity (
        account_sso_identity_id INT IDENTITY(1,1) PRIMARY KEY,
        account_id INT NOT NULL,
        provider NVARCHAR(20) NOT NULL,
        provider_subject NVARCHAR(255) NOT NULL,
        email_at_link NVARCHAR(255) NULL,
        linked_at DATETIME2 NOT NULL CONSTRAINT DF_account_sso_linked DEFAULT SYSDATETIME(),
        CONSTRAINT FK_account_sso_account FOREIGN KEY (account_id) REFERENCES dbo.account(account_id),
        CONSTRAINT CK_account_sso_provider CHECK (provider IN (N'GOOGLE', N'FACEBOOK')),
        CONSTRAINT UX_account_sso_subject UNIQUE (provider, provider_subject),
        CONSTRAINT UX_account_sso_account UNIQUE (account_id, provider)
    );
END;
GO

-- [S3] account_token.used_at — AccountTokenDaoImpl (M1, đánh dấu dùng token bằng used_at).
--      AccountDaoImpl lại dùng is_used. Giữ CẢ HAI cột để hai DAO cùng chạy được.
IF COL_LENGTH(N'dbo.account_token', N'used_at') IS NULL
    ALTER TABLE dbo.account_token ADD used_at DATETIME2 NULL;
GO
UPDATE dbo.account_token SET used_at = created_at WHERE is_used = 1 AND used_at IS NULL;
GO

-- [S4] booking.booking_code — spa/support/RoomBookingDaoImpl (M3) SELECT/LIKE b.booking_code.
--      Cột TÍNH TOÁN, trùng công thức BookingDaoImpl.codeFor(): 'GH-' + booking_id đệm 0 đủ 6 chữ số.
IF COL_LENGTH(N'dbo.booking', N'booking_code') IS NULL
    ALTER TABLE dbo.booking ADD booking_code AS
        (N'GH-' + CASE WHEN booking_id < 1000000
                       THEN RIGHT(N'000000' + CONVERT(NVARCHAR(10), booking_id), 6)
                       ELSE CONVERT(NVARCHAR(10), booking_id) END) PERSISTED;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UX_booking_code' AND object_id = OBJECT_ID(N'dbo.booking'))
    CREATE UNIQUE NONCLUSTERED INDEX UX_booking_code ON dbo.booking (booking_code);
GO

-- [S5] booking.deposit_amount / deposit_paid / promo_code — BookingDaoImpl.findById/findByRoomBookingId vẫn SELECT 3 cột này.
--      M2 đã bỏ cọc-theo-booking + mã khuyến mãi (nguồn sự thật là booking_payment), nên đây là cột TƯƠNG THÍCH:
--      luôn 0 / 0 / NULL. Gỡ cột khi BookingDaoImpl bỏ 3 cột khỏi SELECT.
IF COL_LENGTH(N'dbo.booking', N'deposit_amount') IS NULL
    ALTER TABLE dbo.booking ADD deposit_amount DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_booking_deposit_amount DEFAULT 0;
GO
IF COL_LENGTH(N'dbo.booking', N'deposit_paid') IS NULL
    ALTER TABLE dbo.booking ADD deposit_paid BIT NOT NULL
        CONSTRAINT DF_booking_deposit_paid DEFAULT 0;
GO
IF COL_LENGTH(N'dbo.booking', N'promo_code') IS NULL
    ALTER TABLE dbo.booking ADD promo_code NVARCHAR(100) NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_deposit')
    ALTER TABLE dbo.booking ADD CONSTRAINT CK_booking_deposit CHECK (deposit_amount >= 0);
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_guest_count')
    ALTER TABLE dbo.booking ADD CONSTRAINT CK_booking_guest_count CHECK (guest_count > 0);
GO

-- [S6] folio.deposit_paid — FolioDaoImpl / Folio.depositPaid (M5) ghi & đọc cột này.
--      Schema M2 đặt tên cột là booking_paid (cùng ý nghĩa: đã thanh toán lúc đặt phòng). Giữ CẢ HAI, đồng bộ giá trị.
IF COL_LENGTH(N'dbo.folio', N'deposit_paid') IS NULL
    ALTER TABLE dbo.folio ADD deposit_paid DECIMAL(18,2) NULL;
GO
UPDATE dbo.folio SET deposit_paid = booking_paid WHERE deposit_paid IS NULL AND booking_paid IS NOT NULL;
GO

-- [S7] payment.payment_type — enum PaymentType (M5) có 'Deposit' và KHÔNG có 'Booking Payment'
--      (PaymentType.fromDbValue ném lỗi với giá trị lạ). CHECK nhận cả hai; dữ liệu mới/đã có đổi sang 'Deposit'.
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_payment_type'
           AND OBJECT_NAME(parent_object_id) = N'payment' AND definition NOT LIKE N'%Deposit%')
    ALTER TABLE dbo.payment DROP CONSTRAINT CK_payment_type;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_payment_type')
    ALTER TABLE dbo.payment ADD CONSTRAINT CK_payment_type CHECK (
        payment_type IN (N'Deposit', N'Booking Payment', N'Final Settlement', N'Point of Use', N'Refund'));
GO
UPDATE dbo.payment SET payment_type = N'Deposit' WHERE payment_type = N'Booking Payment';
GO

-- [S8] M3 — spa_service.description_en (SpaServiceDaoImpl SELECT description_en)
IF COL_LENGTH(N'dbo.spa_service', N'description_en') IS NULL
    ALTER TABLE dbo.spa_service ADD description_en NVARCHAR(MAX) NULL;
GO

-- [S9] M1 — public image selected by an administrator for a spa service (UC04).
IF COL_LENGTH(N'dbo.spa_service', N'image_path') IS NULL
    ALTER TABLE dbo.spa_service ADD image_path NVARCHAR(260) NULL;
GO

-- [S9] M3 — ràng buộc & index của spa_session (bản M3 có, bản M2-centric thiếu).
--      Giữ 'Pending Payment', gateway_txn_ref, hold_expires_at của bản 43 bảng (FolioDaoImpl M5 vẫn kiểm tra 'Pending Payment').
--      Mỗi ràng buộc bọc TRY/CATCH: nếu DB cũ có dòng vi phạm thì chỉ in cảnh báo, không làm hỏng cả script.
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_extra_fields')
BEGIN
BEGIN TRY
    ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_extra_fields CHECK (
        (is_extra = 0 AND payment_mode IS NULL AND charge_amount IS NULL)
        OR (is_extra = 1 AND payment_mode IS NOT NULL AND charge_amount IS NOT NULL AND charge_amount >= 0));
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_extra_fields chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_same_day')
BEGIN
BEGIN TRY
    ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_same_day CHECK (
        CAST(start_time AS DATE) = session_date AND CAST(end_time AS DATE) = session_date);
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_same_day chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_completed')
BEGIN
BEGIN TRY
    ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_completed CHECK (
        (session_status = N'Completed' AND completed_at IS NOT NULL)
        OR (session_status <> N'Completed' AND completed_at IS NULL));
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_completed chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_therapist_day' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    CREATE NONCLUSTERED INDEX IX_spa_session_therapist_day
        ON dbo.spa_session (therapist_account_id, session_date) INCLUDE (start_time, end_time, session_status);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_room_day' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    CREATE NONCLUSTERED INDEX IX_spa_session_room_day
        ON dbo.spa_session (treatment_room_id, session_date) INCLUDE (start_time, end_time, session_status);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_recipient_day' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    CREATE NONCLUSTERED INDEX IX_spa_session_recipient_day
        ON dbo.spa_session (recipient_guest_profile_id, session_date) INCLUDE (start_time, end_time, session_status);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_room_booking' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    CREATE NONCLUSTERED INDEX IX_spa_session_room_booking
        ON dbo.spa_session (room_booking_id) INCLUDE (spa_service_id, session_status, is_extra);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_therapist_schedule_day' AND object_id = OBJECT_ID(N'dbo.therapist_schedule'))
    CREATE NONCLUSTERED INDEX IX_therapist_schedule_day
        ON dbo.therapist_schedule (work_date, therapist_account_id) INCLUDE (start_time, end_time, is_available);
GO

-- [S10] M3 — hạn mức buổi spa của gói tính theo số khách và số đêm (PackageCredits, RetreatPackageDaoImpl M3):
--      quantity_scope: PER_STAY (cố định cả lần đặt) | PER_GUEST_STAY (nhân số khách) | PER_GUEST_NIGHT (nhân số khách và số đêm)
--      choice_group  : các dòng cùng nhóm là phương án thay thế của nhau, chỉ tính một lần vào tổng hạn mức của phòng
--      Dòng cũ (không có phạm vi) mặc định PER_STAY = số buổi cố định, hành vi như trước.
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'quantity_scope') IS NULL
    ALTER TABLE dbo.package_spa_inclusion ADD quantity_scope NVARCHAR(20) NOT NULL
        CONSTRAINT DF_package_spa_scope DEFAULT N'PER_STAY'
        CONSTRAINT CK_package_spa_scope CHECK (quantity_scope IN (N'PER_STAY', N'PER_GUEST_STAY', N'PER_GUEST_NIGHT'));
GO
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'choice_group') IS NULL
    ALTER TABLE dbo.package_spa_inclusion ADD choice_group NVARCHAR(20) NULL;
GO

-- [S11] M2 — HMAC số giấy tờ trong khai báo lưu trú để kiểm tra trùng mà không lưu plaintext.
IF COL_LENGTH(N'dbo.residence_declaration', N'id_number_hash') IS NULL
    ALTER TABLE dbo.residence_declaration ADD id_number_hash CHAR(64) NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UX_residence_booking_id_hash' AND object_id = OBJECT_ID(N'dbo.residence_declaration'))
    CREATE UNIQUE INDEX UX_residence_booking_id_hash ON dbo.residence_declaration (room_booking_id, id_number_hash)
        WHERE id_number_hash IS NOT NULL;
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_residence_id_hash' AND object_id = OBJECT_ID(N'dbo.residence_declaration'))
    CREATE INDEX IX_residence_id_hash ON dbo.residence_declaration (id_number_hash) INCLUDE (room_booking_id)
        WHERE id_number_hash IS NOT NULL;
GO

-- [S12] M6 — đơn giá minibar/amenity và bảng giá giặt ủi để tự động ghi vào folio_line_item
--       (ConsumptionServiceImpl / AncillaryItemDaoImpl.unit_price / LaundryPricingDaoImpl).
--       service_type / turnaround dùng đúng giá trị của CK_laundry_service / CK_laundry_turnaround
--       (LaundryServiceType.toDbValue / LaundryTurnaround.toDbValue), KHÔNG dùng tên enum.
IF COL_LENGTH(N'dbo.ancillary_item', N'unit_price') IS NULL
    ALTER TABLE dbo.ancillary_item ADD unit_price DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_ancillary_unit_price DEFAULT 0.00;
GO
IF OBJECT_ID(N'dbo.laundry_pricing', N'U') IS NULL
    CREATE TABLE dbo.laundry_pricing (
        pricing_id INT IDENTITY(1,1) PRIMARY KEY,
        service_type NVARCHAR(30) NOT NULL,
        turnaround NVARCHAR(20) NOT NULL,
        unit_price DECIMAL(18,2) NOT NULL,
        CONSTRAINT UQ_laundry_pricing UNIQUE (service_type, turnaround),
        CONSTRAINT CK_laundry_pricing_service
            CHECK (service_type IN (N'Wash & Fold', N'Dry Cleaning', N'Express Eco-Steam')),
        CONSTRAINT CK_laundry_pricing_turnaround CHECK (turnaround IN (N'Standard', N'Express')),
        CONSTRAINT CK_laundry_pricing_price CHECK (unit_price >= 0)
    );
GO
-- (Biểu giá giặt ủi được seed ở phần SAMPLE DATA bên dưới; không insert ở đây để tránh trùng UQ_laundry_pricing.)
GO
-- Backfill giá cho DB cũ (chỉ sửa dòng còn giá mặc định 0.00 nên chạy lại an toàn)
UPDATE dbo.ancillary_item SET unit_price = 128830.00  WHERE item_code = N'MB-COCONUT-WATER' AND unit_price = 0;
UPDATE dbo.ancillary_item SET unit_price = 206128.00  WHERE item_code = N'MB-ARTISAN-SNACK' AND unit_price = 0;
UPDATE dbo.ancillary_item SET unit_price = 386490.00 WHERE item_code = N'AM-AROMA-OIL'     AND unit_price = 0;
UPDATE dbo.ancillary_item SET unit_price = 901810.00 WHERE item_code = N'AM-SILK-ROBE'     AND unit_price = 0;
GO

-- [S13] M2 → M6 — folio mở cùng lúc check-in (CheckInServiceImpl.checkIn / FolioDaoImpl.openIfAbsent).
--       Vá các lưu trú ĐÃ check-in trước khi có bước này: thiếu folio thì M6 (minibar / laundry) báo
--       "Folio không ở trạng thái mở". Chỉ thêm dòng còn thiếu, chạy lại an toàn.
INSERT INTO dbo.folio (room_booking_id, total_package_cost, total_extra_spa, total_extra_fb, total_minibar,
                       total_laundry, booking_paid, deposit_paid, balance_due, folio_status)
SELECT rb.room_booking_id, b.total_cost, 0, 0, 0, 0, p.paid, p.paid,
       CASE WHEN b.total_cost > p.paid THEN b.total_cost - p.paid ELSE 0 END, N'Open'
FROM dbo.room_booking rb
JOIN dbo.booking b ON b.booking_id = rb.booking_id
CROSS APPLY (SELECT COALESCE(SUM(bp.amount), 0) AS paid FROM dbo.booking_payment bp
             WHERE bp.booking_id = b.booking_id AND bp.payment_status = N'Completed') p
WHERE rb.status = N'Checked-In'
  AND NOT EXISTS (SELECT 1 FROM dbo.folio f WHERE f.room_booking_id = rb.room_booking_id);
GO

-- [S14] M2 — VNPay Sandbox booking payment. Pending is persisted before redirect so only a
-- signed callback can confirm the reservation. Existing databases need the same migration script.
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_payment_method'
           AND definition NOT LIKE N'%VNPay%')
    ALTER TABLE dbo.booking_payment DROP CONSTRAINT CK_booking_payment_method;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_payment_method')
    ALTER TABLE dbo.booking_payment ADD CONSTRAINT CK_booking_payment_method
        CHECK (payment_method IN (N'Credit Card', N'VNPay', N'Bank Transfer', N'Cash'));
GO
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_payment_status'
           AND definition NOT LIKE N'%Pending%')
    ALTER TABLE dbo.booking_payment DROP CONSTRAINT CK_booking_payment_status;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_payment_status')
    ALTER TABLE dbo.booking_payment ADD CONSTRAINT CK_booking_payment_status
        CHECK (payment_status IN (N'Pending', N'Completed', N'Failed'));
GO

-- ============================================================
-- SAMPLE DATA (CHUẨN HÓA CHO TOÀN BỘ 6 MODULE)
-- Dữ liệu mẫu dùng cho môi trường phát triển (Development),
-- chạy Unit/Integration Test và Demo đồ án ISP392.
-- ============================================================

-- 1. Roles & Accounts
SET IDENTITY_INSERT role ON;
INSERT INTO role (role_id, role_name, description, permissions)
VALUES
(1, N'Admin', N'System Administrator', N'ALL'),
(2, N'Guest', N'Resort Guest / Customer', N'READ_OWN'),
(3, N'Spa Therapist', N'Therapist and Yoga Instructor', N'READ_PHYSICAL_HEALTH'),
(4, N'Receptionist', N'Front Desk Receptionist', N'FRONT_DESK_OPERATIONS'),
(5, N'Chef', N'Kitchen Chef & F&B Staff', N'READ_DIETARY_ALLERGY'),
(6, N'Housekeeper', N'Villa Housekeeping & Maintenance Staff', N'ROOM_CLEANING_OPERATIONS'),
(7, N'Staff', N'Nhân viên resort', N'["view_villas", "manage_bookings"]'),
(8, N'Manager', N'Quản lý resort', N'["all"]'),
(9, N'Maintenance Staff', N'Facility & Equipment Maintenance Staff', N'MAINTENANCE_OPERATIONS'),
(10, N'F&B Staff', N'F&B Service Staff - mang món tới villa (không xem dị ứng / chế độ ăn)', N'FNB_DELIVERY');
SET IDENTITY_INSERT role OFF;
GO

SET IDENTITY_INSERT account ON;
INSERT INTO account
(account_id, full_name, email, password_hash, phone, account_type,
 is_verified, is_active, created_at, updated_at)
VALUES
(1, N'Linh Guest', N'lily@guest.com', N'$2a$10$SbBSKl3dlb9c7V8pM76BI.1GUM.XTwNXkM6qf1fIqLaMFX3kkFHLO', N'0901234567', N'Guest', 1, 1, SYSDATETIME(), NULL),
(2, N'Sương Therapist', N'sarah@staff.com', N'$2a$10$NrKbR31dw9EiQZZqJUUH1.XcWXF.G4qADRNYl2O/MtKYyFU61Zgo2', N'0902345678', N'Staff', 1, 1, SYSDATETIME(), NULL),
(3, N'Thông Receptionist', N'robert@staff.com', N'$2a$10$9NDbQtZTl7D8Q.FPbug3segWEx0ILmONkR8fAZd2Q8u74fXcwD0c6', N'0903456789', N'Staff', 1, 1, SYSDATETIME(), NULL),
(4, N'Sang Chef', N'marco@staff.com', N'$2a$10$CFLtTEiXeZNMLJGyZx4bMukpkdVdvNIqtdyoGXu8Wm3yCu5oU9m8O', N'0904567890', N'Staff', 1, 1, SYSDATETIME(), NULL),
(5, N'Hạnh Housekeeper', N'elena@staff.com', N'$2a$10$MLBpXOnKi69mCoivAXnw7OX1tXBIG0/3dlVs6xnjix5IPUS9fSUqm', N'0905678901', N'Staff', 1, 1, SYSDATETIME(), NULL),
(6, N'Huy Member', N'alex@guest.com', N'$2a$10$bHvyC3cBYQIDxlo5hdSMjuhENyGH6viLulpjNDzVS3.QIRIMQ0o8O', N'0906789012', N'Guest', 1, 1, SYSDATETIME(), NULL),

-- Tài khoản hệ thống cho job đêm (night audit, quét khoá bảo trì): không đăng nhập được (is_active = 0, không mật khẩu)
(7, N'SYSTEM', N'system@thegrandhaven.local', NULL, NULL, N'Staff', 1, 0, SYSDATETIME(), NULL),
-- M3: 23 chuyên viên trị liệu bổ sung (cùng Sương = 24 người, mỗi ca 8 người). Mật khẩu Staff@123.
(8, N'Mai Therapist', N'mai@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0907890123', N'Staff', 1, 1, SYSDATETIME(), NULL),
(9, N'Linh Therapist', N'linh@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0908901234', N'Staff', 1, 1, SYSDATETIME(), NULL),
(10, N'Lan Therapist', N'lan@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0909112209', N'Staff', 1, 1, SYSDATETIME(), NULL),
(11, N'Hương Therapist', N'huong@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0910112210', N'Staff', 1, 1, SYSDATETIME(), NULL),
(12, N'Thảo Therapist', N'thao@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0911112211', N'Staff', 1, 1, SYSDATETIME(), NULL),
(13, N'Ngọc Therapist', N'ngoc@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0912112212', N'Staff', 1, 1, SYSDATETIME(), NULL),
(14, N'Vy Therapist', N'vy@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0913112213', N'Staff', 1, 1, SYSDATETIME(), NULL),
(15, N'Trang Therapist', N'trang@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0914112214', N'Staff', 1, 1, SYSDATETIME(), NULL),
(16, N'Hà Therapist', N'ha@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0915112215', N'Staff', 1, 1, SYSDATETIME(), NULL),
(17, N'Quân Therapist', N'quan@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0916112216', N'Staff', 1, 1, SYSDATETIME(), NULL),
(18, N'Tuấn Therapist', N'tuan@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0917112217', N'Staff', 1, 1, SYSDATETIME(), NULL),
(19, N'Minh Therapist', N'minh@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0918112218', N'Staff', 1, 1, SYSDATETIME(), NULL),
(20, N'Hoa Therapist', N'hoa@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0919112219', N'Staff', 1, 1, SYSDATETIME(), NULL),
(21, N'Dung Therapist', N'dung@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0920112220', N'Staff', 1, 1, SYSDATETIME(), NULL),
(22, N'Phúc Therapist', N'phuc@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0921112221', N'Staff', 1, 1, SYSDATETIME(), NULL),
(23, N'Nhi Therapist', N'nhi@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0922112222', N'Staff', 1, 1, SYSDATETIME(), NULL),
(24, N'Khoa Therapist', N'khoa@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0923112223', N'Staff', 1, 1, SYSDATETIME(), NULL),
(25, N'Yến Therapist', N'yen@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0924112224', N'Staff', 1, 1, SYSDATETIME(), NULL),
(26, N'Bảo Therapist', N'bao@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0925112225', N'Staff', 1, 1, SYSDATETIME(), NULL),
(27, N'Chi Therapist', N'chi@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0926112226', N'Staff', 1, 1, SYSDATETIME(), NULL),
(28, N'Duy Therapist', N'duy@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0927112227', N'Staff', 1, 1, SYSDATETIME(), NULL),
(29, N'Mỹ Therapist', N'my@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0928112228', N'Staff', 1, 1, SYSDATETIME(), NULL),
(30, N'Sơn Therapist', N'son@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0929112229', N'Staff', 1, 1, SYSDATETIME(), NULL),
-- M1: tài khoản quản trị để vào /admin/* (AuthFilter chỉ cho role Admin / Manager)
(31, N'System Administrator', N'admin@staff.com', N'$2a$10$bqlZdy4vwjXCE18q8SBc0e8hUGlzCkK6djn7a9n2JtiqZ1abf.MCO', N'0930112230', N'Staff', 1, 1, SYSDATETIME(), NULL),
-- M6: tài khoản nhân viên kỹ thuật bảo trì (Đức Maintenance, Mật khẩu Staff@123)
(32, N'Đức Maintenance', N'david@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0931112231', N'Staff', 1, 1, SYSDATETIME(), NULL);
SET IDENTITY_INSERT account OFF;
GO

INSERT INTO account_role (account_id, role_id)
VALUES
(1, 2), -- Linh: Guest
(2, 3), -- Sương: Therapist
(3, 4), -- Thông: Receptionist
(4, 5), -- Sang: Chef
(5, 6), -- Hạnh: Housekeeper
(6, 2), -- Huy: Guest
(8, 3),
(9, 3),
(10, 3),
(11, 3),
(12, 3),
(13, 3),
(14, 3),
(15, 3),
(16, 3),
(17, 3),
(18, 3),
(19, 3),
(20, 3),
(21, 3),
(22, 3),
(23, 3),
(24, 3),
(25, 3),
(26, 3),
(27, 3),
(28, 3),
(29, 3),
(30, 3), -- 23 therapist bổ sung (M3)
(31, 1), -- Admin
(32, 9); -- Đức: Maintenance Staff
GO

-- M4: Ngân - F&B Staff (mang món tới villa, KHÔNG thấy dị ứng / chế độ ăn). Dùng chung hash mật khẩu với Sang (Chef@123).
INSERT INTO account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at, updated_at)
SELECT N'Ngân F&B Staff', N'nina@staff.com', password_hash, N'0907000444', N'Staff', 1, 1, SYSDATETIME(), NULL
FROM account WHERE email = N'marco@staff.com';
INSERT INTO account_role (account_id, role_id)
SELECT a.account_id, r.role_id FROM account a CROSS JOIN role r
WHERE a.email = N'nina@staff.com' AND r.role_name = N'F&B Staff';
GO

-- Hằng Guest: khách test thứ hai (trước đây tạo bởi seed_demo_module5.sql). Dùng chung hash mật khẩu với Linh (Guest@123).
-- Hằng không có booking/folio mẫu: lưu trú của Hằng cũng do người dùng tự đặt khi chạy ứng dụng.
INSERT INTO account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at, updated_at)
SELECT N'Hằng Guest', N'jane@guest.com', password_hash, N'0901234568', N'Guest', 1, 1, SYSDATETIME(), NULL
FROM account WHERE email = N'lily@guest.com';
INSERT INTO account_role (account_id, role_id)
SELECT a.account_id, r.role_id FROM account a CROSS JOIN role r
WHERE a.email = N'jane@guest.com' AND r.role_name = N'Guest';
GO

-- 2. Guest Profiles & Health Profiles
SET IDENTITY_INSERT guest_profile ON;
INSERT INTO guest_profile
(guest_profile_id, account_id, date_of_birth, gender, nationality,
 id_number, id_type, id_data_encrypted, loyalty_points)
VALUES
(1, 1, '1992-05-15', N'Female', N'Vietnamese', N'001092000123', N'CCCD', N'ENC_DATA_LILY_001', 150),
(2, 6, '1995-08-20', N'Male', N'Vietnamese', N'001095000456', N'CCCD', N'ENC_DATA_ALEX_002', 50);
SET IDENTITY_INSERT guest_profile OFF;
GO

-- Hồ sơ khách của Hằng (id tự sinh, chèn sau khối id cố định ở trên để không trùng khóa với Linh / Huy).
INSERT INTO guest_profile (account_id, date_of_birth, gender, nationality, id_number, id_type, id_data_encrypted, loyalty_points)
SELECT account_id, '1993-03-10', N'Female', N'Vietnamese', N'001093000789', N'CCCD', N'ENC_DATA_JANE_003', 0
FROM account WHERE email = N'jane@guest.com';
GO

INSERT INTO health_profile
(guest_profile_id, data_category, condition_name, severity, notes_encrypted, consent_given, consent_timestamp, is_deleted)
VALUES
(1, N'FOOD_ALLERGY', N'Peanut', N'Severe', N'ENC_NOTES_ALLERGY_PEANUT', 1, SYSDATETIME(), 0),
(1, N'DIETARY_PREFERENCE', N'Vegetarian', N'Mild', N'ENC_NOTES_VEGETARIAN', 1, SYSDATETIME(), 0),
(1, N'PHYSICAL_CONDITION', N'Lower Back Pain', N'Moderate', N'ENC_NOTES_BACK_PAIN', 1, SYSDATETIME(), 0);
GO

-- M4: hồ sơ dị ứng mẫu để Chef thấy trên phiếu món (Linh thêm Shellfish).
-- Sesame chưa đồng ý (BR-04) và Egg đã xóa (BR-05) -> Chef KHÔNG được thấy, dùng để test bộ lọc.
INSERT INTO health_profile
(guest_profile_id, data_category, condition_name, severity, notes_encrypted, consent_given, consent_timestamp, is_deleted, deleted_at)
VALUES
(1, N'FOOD_ALLERGY', N'Shellfish', N'Severe', N'ENC_NOTES_ALLERGY_SHELLFISH', 1, SYSDATETIME(), 0, NULL),
(2, N'FOOD_ALLERGY', N'Peanut',    N'Severe', N'ENC_NOTES_ALLERGY_PEANUT',    1, SYSDATETIME(), 0, NULL),
(2, N'FOOD_ALLERGY', N'Sesame',    N'Mild',   N'ENC_NOTES_ALLERGY_SESAME',    0, NULL,          0, NULL),
(2, N'FOOD_ALLERGY', N'Egg',       N'Mild',   N'ENC_NOTES_ALLERGY_EGG',       1, SYSDATETIME(), 1, SYSDATETIME());
GO

-- 3. Master Data: Villa, Spa Services, Retreat Packages
SET IDENTITY_INSERT villa_category ON;
INSERT INTO villa_category
(villa_category_id, category_name, tagline, display_order, image_path,
 description, view_type, bed_configuration, key_facts,
 bedroom_count, bathroom_count, area_sqm, max_occupancy, base_price_per_night,
 room_features, perks_benefits, is_active)
VALUES
(1, N'Garden Serenity Villa', N'A Tropical Sanctuary', 1, N'images/villas/garden-serenity-villa-hero.png',
 N'Discover a peaceful tropical hideaway where classical resort elegance meets the natural beauty of lush gardens. Garden Serenity Villa is made for couples who want privacy and calm: a private plunge pool, a secluded garden, and warm natural materials that feel refined yet welcoming.' + CHAR(10) + N'Wake up surrounded by greenery, linger over a quiet morning on your terrace, or sink into the freestanding bathtub after a day at the resort. Every detail invites you to slow down.',
 N'Private Garden View', N'1 King Bed', N'PRIVATE GARDEN VIEW · 1 KING BED · 75 M² · 2 GUESTS',
 1, 1, 75, 2, 8245120.00,
 N'Private plunge pool and tropical garden' + CHAR(10) + N'Outdoor terrace' + CHAR(10) + N'Freestanding bathtub and rain shower' + CHAR(10) + N'Natural stone bathroom' + CHAR(10) + N'King-size bed' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TV' + CHAR(10) + N'Minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wardrobe and personal safe',
 N'A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.' + CHAR(10) + N'Relax in the privacy of your own plunge pool and tropical garden.' + CHAR(10) + N'Enjoy the shared swimming pool, gardens, and scheduled group wellness activities of the resort.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1),
(2, N'Private Pool Wellness Villa', N'Your Private Sanctuary for Rest and Renewal', 2, N'images/villas/private-pool-wellness-villa-hero.png',
 N'Reconnect with yourself in a villa designed around privacy, relaxation, and well-being. Surrounded by tropical greenery, the Private Pool Wellness Villa pairs natural finishes with a private swimming pool, an inviting outdoor lounge, and a calm atmosphere inspired by Bali''s wellness traditions.' + CHAR(10) + N'Begin the day with a swim, take herbal tea on the terrace, or spend a quiet afternoon in your own sanctuary. It is a balance of tropical comfort and understated luxury for couples seeking a restorative escape.',
 N'Tropical Garden View', N'1 King Bed', N'TROPICAL GARDEN VIEW · 1 KING BED · 110 M² · 2 GUESTS',
 1, 1, 110, 2, 12625340.00,
 N'Private swimming pool' + CHAR(10) + N'Private terrace and outdoor lounge' + CHAR(10) + N'Freestanding soaking bathtub and rain shower' + CHAR(10) + N'Natural stone bathroom' + CHAR(10) + N'Wellness tea corner' + CHAR(10) + N'King-size bed' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TV' + CHAR(10) + N'Minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wardrobe and personal safe',
 N'A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.' + CHAR(10) + N'Enjoy your own swimming pool and outdoor relaxation area.' + CHAR(10) + N'Join the scheduled group yoga and mindfulness sessions held at the resort.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1),
(3, N'Oceanfront Wellness Villa', N'Where the Ocean Becomes Your Sanctuary', 3, N'images/villas/oceanfront-wellness-villa-hero.png',
 N'Panoramic sea views meet spacious interiors and refined tropical design. With two bedrooms, a private infinity swimming pool and an ocean-facing terrace, the Oceanfront Wellness Villa gives families and small groups comfort and privacy in equal measure.' + CHAR(10) + N'Watch the ocean from your terrace, gather in the living and dining area, or float in your infinity pool as the sea breeze drifts through. Every space brings the calm of the coast into your stay.',
 N'Panoramic Ocean View', NULL, N'PANORAMIC OCEAN VIEW · 2 BEDROOMS · 2 PRIVATE BATHROOMS · 160 M² · 4 GUESTS',
 2, 2, 160, 4, 13913640.00,
 N'Two bedrooms, master with king-size bed' + CHAR(10) + N'Private infinity swimming pool' + CHAR(10) + N'Ocean-facing terrace' + CHAR(10) + N'Living room and private dining area' + CHAR(10) + N'Two private bathrooms' + CHAR(10) + N'Bathtub and rain shower' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wardrobes and personal safes',
 N'A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.' + CHAR(10) + N'Relax in your private infinity pool with the ocean before you.' + CHAR(10) + N'Enjoy the shared swimming pool, gardens, and scheduled group wellness activities of the resort.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1),
(4, N'Heritage Garden Residence', N'Timeless Grandeur, Surrounded by Nature', 4, N'images/villas/heritage-garden-residence-hero.png',
 N'Classical architectural details, natural stone, and warm teakwood give Heritage Garden Residence an atmosphere of understated grandeur. Set in a private tropical garden, this three-bedroom residence is a welcoming retreat for families and groups who want privacy and time together.' + CHAR(10) + N'Swim in your private pool, share leisurely meals in the dining area, or unwind in the outdoor lounge among lush greenery. It brings the comfort of a private home together with the hospitality of a luxury resort.',
 N'Private Garden View', NULL, N'PRIVATE GARDEN VIEW · 3 BEDROOMS · 3 PRIVATE BATHROOMS · 220 M² · 6 GUESTS',
 3, 3, 220, 6, 17263220.00,
 N'Three bedrooms, master with king-size bed' + CHAR(10) + N'Private swimming pool and tropical garden' + CHAR(10) + N'Living room, private dining area, and outdoor lounge' + CHAR(10) + N'Private terrace' + CHAR(10) + N'Three private bathrooms' + CHAR(10) + N'Bathtub in selected bathrooms and rain showers' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wardrobes and personal safes',
 N'A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.' + CHAR(10) + N'Make the most of your private pool, garden, and outdoor gathering spaces.' + CHAR(10) + N'Enjoy the shared resort facilities and scheduled group wellness activities.' + CHAR(10) + N'Concierge assistance is available for restaurant and wellness reservations.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1),
(5, N'The Grand Haven Estate', N'An Exceptional Retreat, Entirely Your Own', 5, N'images/villas/the-grand-haven-estate-hero.png',
 N'Exceptional space and privacy define The Grand Haven Estate, a signature residence of classical tropical architecture, elegant interiors, and expansive private grounds. Four bedrooms, a large swimming pool, and generous living spaces make it the resort''s most exclusive home for families and groups.' + CHAR(10) + N'Gather in the grand living room, share long meals in the private dining area, or spend an afternoon among the tropical gardens. For a special occasion or simply time together, it offers the freedom of a private residence with personalised resort hospitality.',
 N'Private Tropical Garden', NULL, N'PRIVATE TROPICAL GARDEN · 4 BEDROOMS · 4 PRIVATE BATHROOMS · 350 M² · 8 GUESTS',
 4, 4, 350, 8, 21128120.00,
 N'Four bedrooms, master with king-size bed' + CHAR(10) + N'Large private swimming pool' + CHAR(10) + N'Expansive tropical gardens' + CHAR(10) + N'Grand living room and spacious dining area' + CHAR(10) + N'Outdoor lounge areas and private terraces' + CHAR(10) + N'Four private bathrooms' + CHAR(10) + N'Bathtub in selected bathrooms and rain showers' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Premium minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wardrobes and personal safes',
 N'A signature welcome drink, seasonal fresh fruits, and herbal tea await on arrival.' + CHAR(10) + N'Enjoy exclusive use of the estate''s swimming pool, gardens, and terraces.' + CHAR(10) + N'Enjoy the shared resort facilities and scheduled group wellness activities.' + CHAR(10) + N'Concierge assistance is available for dining, spa, and resort arrangements.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1),
(6, N'Presidential Royal Villa', N'The Ultimate Expression of Royal Luxury', 6, N'images/villas/presidential-royal-villa-hero.png',
 N'The highest expression of exclusivity at The Grand Haven: an oceanfront residence where timeless royal elegance meets refined tropical architecture. Expansive living areas, five bedrooms, and sweeping ocean views are made for distinguished guests who value privacy, prestige, and personal service.' + CHAR(10) + N'Spend the day by the private infinity pool, host an elegant dinner in the formal dining room, or retreat to the entertainment room and the dedicated wellness suite. With a butler, a personal concierge, and VIP privileges, every detail is arranged for families, VIP travellers, and life''s most memorable occasions.',
 N'Panoramic Ocean View', NULL, N'PANORAMIC OCEAN VIEW · 5 BEDROOMS · 5 PRIVATE BATHROOMS · 650 M² · 10 GUESTS',
 5, 5, 650, 10, 30919200.00,
 N'Five bedrooms, each with a private bathroom' + CHAR(10) + N'Private infinity swimming pool' + CHAR(10) + N'Grand living room and formal dining area' + CHAR(10) + N'Private entertainment room' + CHAR(10) + N'Dedicated wellness suite' + CHAR(10) + N'Marble bathrooms with soaking bathtubs' + CHAR(10) + N'Ocean-facing terraces and expansive tropical gardens' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Premium minibar' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Personal wardrobes and safes',
 N'A signature welcome experience with seasonal fresh fruits and premium amenities.' + CHAR(10) + N'Exclusive VIP lounge access during your stay.' + CHAR(10) + N'Private airport transfers, subject to advance arrangement.' + CHAR(10) + N'One signature spa treatment per guest per stay, for up to ten guests, subject to reservation and availability.' + CHAR(10) + N'Dedicated butler service and personalised concierge assistance throughout your stay.' + CHAR(10) + N'Private use of the infinity pool, tropical gardens, and ocean-facing terraces.' + CHAR(10) + N'Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.', 1);
SET IDENTITY_INSERT villa_category OFF;
GO

INSERT INTO pricing_rule (rule_code, rule_name, rate_percent, is_active)
VALUES
(N'TAX', N'Tax', 10.00, 1),
(N'SERVICE_CHARGE', N'Service charge', 5.00, 1);
GO

INSERT INTO villa_category_booking_info
(villa_category_id, description, bed_summary, bedding, max_occupancy_text,
 occupancy_notes, facilities, villa_benefits)
VALUES
(1,
 N'A private garden sanctuary of 75 m² made for couples. Natural stone, warm wood, a private plunge pool and a freestanding bathtub with a rain shower set the tone for slow, quiet days among tropical greenery.',
 N'1 x King-size bed', N'1 x King-size bed',
 N'2 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Private plunge pool' + CHAR(10) + N'Private tropical garden' + CHAR(10) + N'Outdoor terrace' + CHAR(10) + N'Freestanding bathtub' + CHAR(10) + N'Rain shower' + CHAR(10) + N'Natural stone private bathroom' + CHAR(10) + N'Hair dryer' + CHAR(10) + N'Flat-screen TV' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Welcome drink, seasonal fresh fruits, and herbal tea upon arrival' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens' + CHAR(10) + N'Scheduled group wellness activities, subject to the resort schedule'),
(2,
 N'A restorative 110 m² villa built around its own swimming pool. A shaded outdoor lounge, a soaking bathtub and a wellness tea corner make privacy, rest and renewal the heart of the stay.',
 N'1 x King-size bed', N'1 x King-size bed',
 N'2 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Private swimming pool' + CHAR(10) + N'Private terrace and outdoor lounge' + CHAR(10) + N'Freestanding soaking bathtub' + CHAR(10) + N'Rain shower' + CHAR(10) + N'Wellness tea corner' + CHAR(10) + N'Hair dryer' + CHAR(10) + N'Flat-screen TV' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Welcome drink, seasonal fresh fruits, and herbal tea upon arrival' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens' + CHAR(10) + N'Scheduled group yoga and mindfulness activities, subject to the resort schedule'),
(3,
 N'Two bedrooms, a living room and a private dining area open to panoramic ocean views. Step onto the ocean-facing terrace or into the private infinity pool, where the sea becomes part of every day.',
 N'1 x King-size bed + second bedroom', N'Master bedroom: 1 x King-size bed' + CHAR(10) + N'Second bedroom: king or twin beds on request, confirmed before arrival',
 N'4 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Private infinity swimming pool' + CHAR(10) + N'Ocean-facing terrace' + CHAR(10) + N'Living room and private dining area' + CHAR(10) + N'Two private bathrooms' + CHAR(10) + N'Bathtub and rain shower' + CHAR(10) + N'Hair dryer' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Welcome drink, seasonal fresh fruits, and herbal tea upon arrival' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens' + CHAR(10) + N'Scheduled group wellness activities, subject to the resort schedule'),
(4,
 N'A three-bedroom residence of 220 m² in a private tropical garden, with a swimming pool, living room, dining area and outdoor lounge. The comfort of a private home, with concierge assistance close at hand.',
 N'1 x King-size bed + 2 bedrooms', N'Master bedroom: 1 x King-size bed' + CHAR(10) + N'Two further bedrooms: king or twin beds on request, confirmed before arrival',
 N'6 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Private swimming pool' + CHAR(10) + N'Private tropical garden' + CHAR(10) + N'Living room, dining area, and outdoor lounge' + CHAR(10) + N'Three private bathrooms' + CHAR(10) + N'Bathtub in selected bathrooms and rain showers' + CHAR(10) + N'Hair dryers' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Welcome drink, seasonal fresh fruits, and herbal tea upon arrival' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens' + CHAR(10) + N'Scheduled group wellness activities, subject to the resort schedule' + CHAR(10) + N'Concierge assistance for restaurant and wellness reservations'),
(5,
 N'Four bedrooms, a large private swimming pool and expansive tropical grounds across 350 m². A grand living room and a spacious dining area make it the natural home for celebrations and family gatherings.',
 N'1 x King-size bed + 3 bedrooms', N'Master bedroom: 1 x King-size bed' + CHAR(10) + N'Three further bedrooms: king or twin beds on request, confirmed before arrival',
 N'8 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Premium minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Large private swimming pool' + CHAR(10) + N'Expansive tropical gardens' + CHAR(10) + N'Grand living room and spacious dining area' + CHAR(10) + N'Outdoor lounge areas and private terraces' + CHAR(10) + N'Four private bathrooms' + CHAR(10) + N'Bathtub in selected bathrooms and rain showers' + CHAR(10) + N'Hair dryers' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Signature welcome drink, seasonal fresh fruits, and herbal tea upon arrival' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens' + CHAR(10) + N'Scheduled group wellness activities, subject to the resort schedule' + CHAR(10) + N'Concierge assistance for dining, spa, and resort arrangements'),
(6,
 N'The highest level of privacy at The Grand Haven: 650 m² with five en-suite bedrooms, a private infinity pool, a wellness suite and an entertainment room, all facing the ocean and looked after by a dedicated butler.',
 N'5 bedrooms, master king', N'Master bedroom: 1 x King-size bed' + CHAR(10) + N'Four further bedrooms: bed allocation confirmed before arrival',
 N'10 adults + 2 children (0–11 years old)',
 N'Children (0–5 years): stay free, sharing existing bedding. Breakfast is free of charge when the booked package includes breakfast.' + CHAR(10) + N'Children (6–11 years): no extra bed. Breakfast, when the package includes it, is charged at VND 386,490 net per child per night.' + CHAR(10) + N'Extra bed for a child (6–11 years) with breakfast: VND 1,159,470 net per child per night, subject to availability, maximum one extra bed per bedroom.' + CHAR(10) + N'Children aged 12 years and above are counted as adults and count towards the maximum number of adults.' + CHAR(10) + N'Baby cot: complimentary on request, subject to availability.' + CHAR(10) + N'Child rates are proposed demo settings and must be configured as business rules. Package privileges cover only the guests named in the package; additional guests are charged à la carte.',
 N'No smoking' + CHAR(10) + N'Air conditioning' + CHAR(10) + N'Premium minibar' + CHAR(10) + N'In-villa safe' + CHAR(10) + N'Private infinity swimming pool' + CHAR(10) + N'Ocean-facing terraces and expansive tropical gardens' + CHAR(10) + N'Grand living room and formal dining area' + CHAR(10) + N'Private entertainment room' + CHAR(10) + N'Dedicated wellness suite' + CHAR(10) + N'Five en-suite marble bathrooms with soaking bathtubs' + CHAR(10) + N'Flat-screen TVs' + CHAR(10) + N'Tea and coffee facilities' + CHAR(10) + N'Wi-Fi access',
 N'Signature welcome amenities and seasonal fresh fruits' + CHAR(10) + N'VIP lounge access' + CHAR(10) + N'Private airport transfers, subject to advance arrangement' + CHAR(10) + N'One signature spa treatment per guest per stay, for up to 10 guests, subject to reservation' + CHAR(10) + N'Dedicated butler service' + CHAR(10) + N'Personalised concierge assistance' + CHAR(10) + N'Shared resort facilities, including the main swimming pool and tropical gardens');
GO

SET IDENTITY_INSERT amenity ON;
INSERT INTO amenity (amenity_id, amenity_code, amenity_name, amenity_group, display_order, is_active)
VALUES
(1, N'PRIVATE_POOL', N'Private pool', N'Pool & Bath', 1, 1),
(2, N'INFINITY_POOL', N'Infinity pool', N'Pool & Bath', 2, 1),
(3, N'BATHTUB', N'Bathtub', N'Pool & Bath', 3, 1),
(4, N'RAIN_SHOWER', N'Rain shower', N'Pool & Bath', 4, 1),
(5, N'MARBLE_BATHROOM', N'Marble bathroom', N'Pool & Bath', 5, 1),
(6, N'OCEAN_VIEW', N'Ocean view', N'Views & Outdoors', 6, 1),
(7, N'GARDEN_VIEW', N'Garden view', N'Views & Outdoors', 7, 1),
(8, N'PRIVATE_GARDEN', N'Private garden', N'Views & Outdoors', 8, 1),
(9, N'TERRACE', N'Terrace', N'Views & Outdoors', 9, 1),
(10, N'OUTDOOR_LOUNGE', N'Outdoor lounge', N'Views & Outdoors', 10, 1),
(11, N'KING_BED', N'King-size bed', N'Living & Dining', 11, 1),
(12, N'LIVING_ROOM', N'Separate living room', N'Living & Dining', 12, 1),
(13, N'DINING_AREA', N'Dining area', N'Living & Dining', 13, 1),
(14, N'ENTERTAINMENT_ROOM', N'Entertainment room', N'Living & Dining', 14, 1),
(15, N'MINIBAR', N'Minibar', N'Living & Dining', 15, 1),
(16, N'WELLNESS_ACTIVITIES', N'Group wellness activities', N'Wellness', 16, 1),
(17, N'WELLNESS_SUITE', N'Wellness suite', N'Wellness', 17, 1),
(18, N'IN_VILLA_TREATMENTS', N'In-villa treatments', N'Wellness', 18, 1),
(19, N'DAILY_BREAKFAST', N'Daily breakfast', N'Service', 19, 1),
(20, N'BUTLER_SERVICE', N'Butler service', N'Service', 20, 1),
(21, N'PRIVATE_CHEF', N'Private chef', N'Service', 21, 1),
(22, N'CONCIERGE', N'Concierge', N'Service', 22, 1),
(23, N'VIP_LOUNGE', N'VIP lounge access', N'Service', 23, 1),
(24, N'AIRPORT_TRANSFER', N'Airport transfer', N'Service', 24, 1),
(25, N'SIGNATURE_SPA', N'Signature spa treatment', N'Service', 25, 1);
SET IDENTITY_INSERT amenity OFF;
GO

INSERT INTO villa_category_amenity (villa_category_id, amenity_id, inclusion)
VALUES
(1, 1, N'Included'),
(1, 3, N'Included'),
(1, 4, N'Included'),
(1, 7, N'Included'),
(1, 8, N'Included'),
(1, 9, N'Included'),
(1, 11, N'Included'),
(1, 15, N'Included'),
(1, 19, N'Included'),
(1, 16, N'Included'),
(1, 18, N'Optional'),
(2, 1, N'Included'),
(2, 3, N'Included'),
(2, 4, N'Included'),
(2, 7, N'Included'),
(2, 9, N'Included'),
(2, 10, N'Included'),
(2, 11, N'Included'),
(2, 15, N'Included'),
(2, 19, N'Included'),
(2, 16, N'Included'),
(2, 18, N'Optional'),
(3, 1, N'Included'),
(3, 2, N'Included'),
(3, 3, N'Included'),
(3, 4, N'Included'),
(3, 6, N'Included'),
(3, 9, N'Included'),
(3, 11, N'Included'),
(3, 12, N'Included'),
(3, 13, N'Included'),
(3, 15, N'Included'),
(3, 19, N'Included'),
(3, 16, N'Included'),
(3, 18, N'Optional'),
(4, 1, N'Included'),
(4, 3, N'Included'),
(4, 4, N'Included'),
(4, 7, N'Included'),
(4, 8, N'Included'),
(4, 9, N'Included'),
(4, 10, N'Included'),
(4, 11, N'Included'),
(4, 12, N'Included'),
(4, 13, N'Included'),
(4, 15, N'Included'),
(4, 19, N'Included'),
(4, 16, N'Included'),
(4, 22, N'Included'),
(4, 21, N'Optional'),
(4, 18, N'Optional'),
(5, 1, N'Included'),
(5, 3, N'Included'),
(5, 4, N'Included'),
(5, 7, N'Included'),
(5, 8, N'Included'),
(5, 9, N'Included'),
(5, 10, N'Included'),
(5, 11, N'Included'),
(5, 12, N'Included'),
(5, 13, N'Included'),
(5, 15, N'Included'),
(5, 19, N'Included'),
(5, 16, N'Included'),
(5, 22, N'Included'),
(5, 20, N'Optional'),
(5, 21, N'Optional'),
(5, 18, N'Optional'),
(6, 1, N'Included'),
(6, 2, N'Included'),
(6, 3, N'Included'),
(6, 5, N'Included'),
(6, 6, N'Included'),
(6, 8, N'Included'),
(6, 9, N'Included'),
(6, 12, N'Included'),
(6, 13, N'Included'),
(6, 14, N'Included'),
(6, 17, N'Included'),
(6, 15, N'Included'),
(6, 19, N'Included'),
(6, 23, N'Included'),
(6, 24, N'Included'),
(6, 25, N'Included'),
(6, 20, N'Included'),
(6, 22, N'Included'),
(6, 21, N'Optional'),
(6, 18, N'Optional');
GO

INSERT INTO villa_category_image (villa_category_id, image_path, image_role, sort_order)
VALUES
(1, N'images/villas/garden-serenity-villa-photo-01.png', N'Highlight', 1),
(1, N'images/villas/garden-serenity-villa-photo-02.png', N'Highlight', 2),
(1, N'images/villas/garden-serenity-villa-photo-03.png', N'Highlight', 3),
(1, N'images/villas/garden-serenity-villa-photo-04.png', N'Gallery', 1),
(1, N'images/villas/garden-serenity-villa-photo-05.png', N'Gallery', 2),
(1, N'images/villas/garden-serenity-villa-photo-06.png', N'Gallery', 3),
(1, N'images/villas/garden-serenity-villa-photo-07.png', N'Gallery', 4),
(1, N'images/villas/garden-serenity-villa-photo-08.png', N'Gallery', 5),
(1, N'images/villas/garden-serenity-villa-photo-09.png', N'Gallery', 6),
(1, N'images/villas/garden-serenity-villa-photo-10.png', N'Gallery', 7),
(1, N'images/villas/garden-serenity-villa-photo-11.png', N'Gallery', 8),
(1, N'images/villas/garden-serenity-villa-photo-12.png', N'Gallery', 9),
(1, N'images/villas/garden-serenity-villa-photo-13.png', N'Gallery', 10),
(1, N'images/villas/garden-serenity-villa-photo-14.png', N'Gallery', 11),
(1, N'images/villas/garden-serenity-villa-photo-15.png', N'Gallery', 12),
(2, N'images/villas/private-pool-wellness-villa-photo-01.png', N'Highlight', 1),
(2, N'images/villas/private-pool-wellness-villa-photo-02.png', N'Highlight', 2),
(2, N'images/villas/private-pool-wellness-villa-photo-03.png', N'Highlight', 3),
(2, N'images/villas/private-pool-wellness-villa-photo-04.png', N'Gallery', 1),
(2, N'images/villas/private-pool-wellness-villa-photo-05.png', N'Gallery', 2),
(2, N'images/villas/private-pool-wellness-villa-photo-06.png', N'Gallery', 3),
(2, N'images/villas/private-pool-wellness-villa-photo-01.png', N'Gallery', 4),
(2, N'images/villas/private-pool-wellness-villa-photo-02.png', N'Gallery', 5),
(2, N'images/villas/private-pool-wellness-villa-photo-03.png', N'Gallery', 6),
(2, N'images/villas/the-grand-haven-estate-photo-04.png', N'Gallery', 7),
(2, N'images/villas/presidential-royal-villa-photo-03.png', N'Gallery', 8),
(2, N'images/villas/heritage-garden-residence-photo-03.png', N'Gallery', 9),
(2, N'images/villas/garden-serenity-villa-photo-13.png', N'Gallery', 10),
(2, N'images/villas/garden-serenity-villa-photo-12.png', N'Gallery', 11),
(2, N'images/villas/the-grand-haven-estate-photo-02.png', N'Gallery', 12),
(3, N'images/villas/oceanfront-wellness-villa-photo-01.png', N'Highlight', 1),
(3, N'images/villas/oceanfront-wellness-villa-photo-02.png', N'Highlight', 2),
(3, N'images/villas/oceanfront-wellness-villa-photo-03.png', N'Highlight', 3),
(3, N'images/villas/oceanfront-wellness-villa-photo-04.png', N'Gallery', 1),
(3, N'images/villas/oceanfront-wellness-villa-photo-05.png', N'Gallery', 2),
(3, N'images/villas/oceanfront-wellness-villa-photo-06.png', N'Gallery', 3),
(3, N'images/villas/oceanfront-wellness-villa-photo-01.png', N'Gallery', 4),
(3, N'images/villas/oceanfront-wellness-villa-photo-02.png', N'Gallery', 5),
(3, N'images/villas/oceanfront-wellness-villa-photo-03.png', N'Gallery', 6),
(3, N'images/villas/the-grand-haven-estate-photo-02.png', N'Gallery', 7),
(3, N'images/villas/presidential-royal-villa-photo-06.png', N'Gallery', 8),
(3, N'images/villas/heritage-garden-residence-photo-03.png', N'Gallery', 9),
(3, N'images/villas/private-pool-wellness-villa-photo-06.png', N'Gallery', 10),
(3, N'images/villas/private-pool-wellness-villa-photo-05.png', N'Gallery', 11),
(3, N'images/villas/heritage-garden-residence-photo-06.png', N'Gallery', 12),
(4, N'images/villas/heritage-garden-residence-photo-01.png', N'Highlight', 1),
(4, N'images/villas/heritage-garden-residence-photo-02.png', N'Highlight', 2),
(4, N'images/villas/heritage-garden-residence-photo-03.png', N'Highlight', 3),
(4, N'images/villas/heritage-garden-residence-photo-04.png', N'Gallery', 1),
(4, N'images/villas/heritage-garden-residence-photo-05.png', N'Gallery', 2),
(4, N'images/villas/heritage-garden-residence-photo-06.png', N'Gallery', 3),
(4, N'images/villas/heritage-garden-residence-photo-01.png', N'Gallery', 4),
(4, N'images/villas/heritage-garden-residence-photo-02.png', N'Gallery', 5),
(4, N'images/villas/heritage-garden-residence-photo-03.png', N'Gallery', 6),
(4, N'images/villas/private-pool-wellness-villa-photo-03.png', N'Gallery', 7),
(4, N'images/villas/garden-serenity-villa-photo-10.png', N'Gallery', 8),
(4, N'images/villas/the-grand-haven-estate-photo-03.png', N'Gallery', 9),
(4, N'images/villas/oceanfront-wellness-villa-photo-01.png', N'Gallery', 10),
(4, N'images/villas/oceanfront-wellness-villa-photo-02.png', N'Gallery', 11),
(4, N'images/villas/garden-serenity-villa-photo-14.png', N'Gallery', 12),
(5, N'images/villas/the-grand-haven-estate-photo-01.png', N'Highlight', 1),
(5, N'images/villas/the-grand-haven-estate-photo-02.png', N'Highlight', 2),
(5, N'images/villas/the-grand-haven-estate-photo-03.png', N'Highlight', 3),
(5, N'images/villas/the-grand-haven-estate-photo-04.png', N'Gallery', 1),
(5, N'images/villas/the-grand-haven-estate-photo-05.png', N'Gallery', 2),
(5, N'images/villas/the-grand-haven-estate-photo-06.png', N'Gallery', 3),
(5, N'images/villas/the-grand-haven-estate-photo-01.png', N'Gallery', 4),
(5, N'images/villas/the-grand-haven-estate-photo-02.png', N'Gallery', 5),
(5, N'images/villas/the-grand-haven-estate-photo-03.png', N'Gallery', 6),
(5, N'images/villas/private-pool-wellness-villa-photo-01.png', N'Gallery', 7),
(5, N'images/villas/presidential-royal-villa-photo-02.png', N'Gallery', 8),
(5, N'images/villas/presidential-royal-villa-photo-03.png', N'Gallery', 9),
(5, N'images/villas/oceanfront-wellness-villa-photo-02.png', N'Gallery', 10),
(5, N'images/villas/oceanfront-wellness-villa-photo-05.png', N'Gallery', 11),
(5, N'images/villas/heritage-garden-residence-photo-06.png', N'Gallery', 12),
(6, N'images/villas/presidential-royal-villa-photo-01.png', N'Highlight', 1),
(6, N'images/villas/presidential-royal-villa-photo-02.png', N'Highlight', 2),
(6, N'images/villas/presidential-royal-villa-photo-03.png', N'Highlight', 3),
(6, N'images/villas/presidential-royal-villa-photo-04.png', N'Gallery', 1),
(6, N'images/villas/presidential-royal-villa-photo-05.png', N'Gallery', 2),
(6, N'images/villas/presidential-royal-villa-photo-06.png', N'Gallery', 3),
(6, N'images/villas/presidential-royal-villa-photo-01.png', N'Gallery', 4),
(6, N'images/villas/presidential-royal-villa-photo-02.png', N'Gallery', 5),
(6, N'images/villas/presidential-royal-villa-photo-03.png', N'Gallery', 6),
(6, N'images/villas/oceanfront-wellness-villa-photo-05.png', N'Gallery', 7),
(6, N'images/villas/garden-serenity-villa-photo-07.png', N'Gallery', 8),
(6, N'images/villas/heritage-garden-residence-photo-03.png', N'Gallery', 9),
(6, N'images/villas/private-pool-wellness-villa-photo-05.png', N'Gallery', 10),
(6, N'images/villas/garden-serenity-villa-photo-04.png', N'Gallery', 11),
(6, N'images/villas/garden-serenity-villa-photo-10.png', N'Gallery', 12);
GO

-- Villa inventory: 80 villa (20 + 20 + 15 + 10 + 10 + 5). Ba villa đầu giữ dữ liệu demo.
SET IDENTITY_INSERT villa ON;
INSERT INTO villa
(villa_id, villa_category_id, villa_number, front_desk_status, housekeeping_status, notes)
VALUES
(1, 1, N'V-101', N'Vacant', N'Clean', NULL),
(2, 1, N'V-102', N'Vacant', N'Clean', N'Sẵn sàng đón khách mới'),
(3, 2, N'V-201', N'Vacant', N'Clean', N'Sẵn sàng đón khách mới');
SET IDENTITY_INSERT villa OFF;
GO

-- Số villa V-<loại><số thứ tự 2 chữ số>: V-101..V-120, V-201..V-220, V-301..V-315, ...
WITH units (villa_category_id, unit_count) AS (
    SELECT villa_category_id, unit_count
    FROM (VALUES (1, 20), (2, 20), (3, 15), (4, 10), (5, 10), (6, 5)) AS t (villa_category_id, unit_count)
),
seq (n) AS (
    SELECT TOP (20) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) FROM sys.all_objects
)
INSERT INTO villa (villa_category_id, villa_number, front_desk_status, housekeeping_status, notes)
SELECT u.villa_category_id,
       CONCAT(N'V-', u.villa_category_id, RIGHT(CONCAT(N'0', s.n), 2)),
       N'Vacant', N'Clean', NULL
FROM units u
JOIN seq s ON s.n <= u.unit_count
WHERE CONCAT(N'V-', u.villa_category_id, RIGHT(CONCAT(N'0', s.n), 2)) NOT IN (N'V-101', N'V-102', N'V-201')
ORDER BY u.villa_category_id, s.n;
GO

SET IDENTITY_INSERT spa_service ON;
-- 3 hang muc x 2 lieu trinh, moi lieu trinh 1 thoi luong. Mo ta 2 ngon ngu: cac buoc chinh, phu hop voi ai, luu y.
INSERT INTO spa_service
(spa_service_id, service_name, description, description_en, duration_minutes, price, category, is_active,
 image_path)
VALUES
(1, N'Aromatherapy Massage',
 N'Bắt đầu bằng ngâm chân thảo mộc ấm, sau đó massage toàn thân với tinh dầu hữu cơ (oải hương, sả chanh hoặc ngọc lan tây tuỳ chọn) bằng lực vừa phải và kết thúc với trà gừng ấm. Phù hợp khi cơ thể căng mỏi, khó ngủ hoặc cần thư giãn sau chuyến bay dài. Vui lòng báo chuyên viên nếu bạn dị ứng tinh dầu hoặc đang mang thai.',
 N'Begins with a warm herbal foot soak, followed by a full-body massage with organic essential oils (lavender, lemongrass or ylang-ylang, your choice) at medium pressure, and ends with warm ginger tea. Ideal for tired, tense muscles, poor sleep or unwinding after a long flight. Please tell your therapist if you are allergic to essential oils or pregnant.',
 60, 2061280.00, N'Massage Therapy', 1,
 N'images/botanical-ritual-2473.png'),
(2, N'Hot Stone Therapy',
 N'Đá bazan núi lửa được làm ấm đặt dọc cột sống và trong lòng bàn tay, kết hợp massage toàn thân bằng đá nóng và dầu thảo mộc giúp làm ấm sâu và giãn cơ. Phù hợp với người đau mỏi cơ kéo dài, tay chân hay lạnh hoặc cần thả lỏng sâu. Không dùng cho người huyết áp cao, tiểu đường, giãn tĩnh mạch hoặc đang mang thai.',
 N'Warmed volcanic basalt stones are placed along the spine and in the palms, combined with a full-body hot stone and herbal oil massage that warms deeply and loosens tight muscles. Suited to long-standing muscle aches, cold hands and feet, or anyone who needs to fully let go. Not suitable for high blood pressure, diabetes, varicose veins or pregnancy.',
 90, 2834260.00, N'Body Treatment', 1,
 N'images/feature-image-7139.png'),
(3, N'Herbal Facial Care',
 N'Làm sạch da bằng sữa rửa mặt thảo mộc, xông hơi lá sả và tía tô, tẩy tế bào chết nhẹ, đắp mặt nạ nghệ – mật ong rồi massage mặt thư giãn. Phù hợp với da xỉn màu, da mệt mỏi sau khi đi nắng hoặc người lần đầu chăm sóc da tại spa. Chuyên viên sẽ hỏi về tình trạng da và dị ứng trước khi bắt đầu.',
 N'A herbal cleanse, a lemongrass and perilla leaf steam, gentle exfoliation and a turmeric and honey mask, finished with a relaxing facial massage. Suited to dull or sun-tired skin, and to anyone new to spa facials. Your therapist will ask about your skin and any allergies before starting.',
 45, 1674790.00, N'Facial Care', 1,
 N'images/image-7121.png'),
(4, N'Head, Neck & Shoulder Massage',
 N'Liệu trình ngắn tập trung vào vùng đầu, cổ và vai: day ấn huyệt da đầu, giải toả cơ cổ vai bằng dầu dừa ấm và chườm khăn nóng. Phù hợp với người ngồi máy tính nhiều, đau mỏi vai gáy hoặc đau đầu do căng thẳng; có thể đặt trước một liệu trình khác. Không thực hiện khi vùng cổ có chấn thương chưa lành.',
 N'A short treatment focused on the head, neck and shoulders: scalp acupressure, release of the neck and shoulder muscles with warm coconut oil, and a hot towel compress. Suited to long hours at a screen, a stiff neck or tension headaches, and easy to pair with another treatment. Not performed if you have an unhealed neck injury.',
 30, 1159470.00, N'Massage Therapy', 1,
 N'images/image-6034.png'),
(5, N'Radiance Renewal Facial',
 N'Liệu trình chuyên sâu gồm làm sạch kép, tẩy da chết bằng enzyme đu đủ, thoa tinh chất vitamin C, đắp mặt nạ cấp ẩm nha đam và massage nâng cơ mặt. Phù hợp với da khô, thiếu sức sống hoặc có dấu hiệu lão hoá sớm. Không khuyến nghị cho da đang mụn viêm nặng hoặc vừa làm thủ thuật thẩm mỹ trong vòng 2 tuần.',
 N'An in-depth facial with a double cleanse, papaya enzyme exfoliation, a vitamin C serum, a hydrating aloe vera mask and a lifting facial massage. Suited to dry, tired-looking skin or early signs of ageing. Not recommended for severely inflamed acne or within 2 weeks of a cosmetic procedure.',
 60, 2190110.00, N'Facial Care', 1,
 N'images/gallery-image-6011.png'),
(6, N'Coconut Body Scrub & Wrap',
 N'Tẩy tế bào chết toàn thân bằng muối biển và dừa nạo, tắm tráng, ủ cơ thể với bơ dừa và mật ong trong 20 phút rồi kết thúc bằng lớp dưỡng ẩm nhẹ. Phù hợp với da khô, sạm sau những ngày đi biển hoặc khi muốn làn da mềm mịn trước bữa tối. Tránh thực hiện khi da đang cháy nắng hoặc có vết thương hở.',
 N'A full-body exfoliation with sea salt and grated coconut, a rinse, then a 20-minute wrap in coconut butter and honey, finished with a light moisturiser. Suited to dry or sun-darkened skin after days at the beach, or for soft, smooth skin before dinner. Avoid if you are sunburnt or have open cuts.',
 75, 2447770.00, N'Body Treatment', 1,
 N'images/feature-image-7612.png'),
(7, N'Couples Massage',
 N'Hai khách nằm cạnh nhau trong phòng đôi riêng, mỗi người có một chuyên viên: massage toàn thân bằng tinh dầu ấm với lực vừa phải, kết thúc bằng trà thảo mộc dùng chung. Mỗi khách đặt một buổi vào cùng giờ trong cùng phòng villa; giá tính cho mỗi người. Vui lòng báo chuyên viên nếu bạn dị ứng tinh dầu hoặc đang mang thai.',
 N'Two guests lie side by side in a private couples suite, each with their own therapist: a full-body warm-oil massage at medium pressure, finished with shared herbal tea. Each guest books one session at the same time from the same villa; the price is per person. Please tell your therapist if you are allergic to essential oils or pregnant.',
 60, 2318940.00, N'Couples Therapy', 1,
 N'images/feature-image-7796.png'),
(8, N'Herbal Foot Ritual',
 N'Ngâm chân trong nước thảo mộc ấm, tẩy tế bào chết nhẹ cho bàn chân rồi massage bàn chân và bắp chân bằng dầu thảo mộc. Phù hợp sau khi đi bộ hoặc đứng nhiều, hoặc khi bạn chỉ có ít thời gian. Báo chuyên viên nếu bạn có vết thương hở ở chân hoặc bị giãn tĩnh mạch.',
 N'A soak in warm herbal water, a gentle foot exfoliation, then a foot and calf massage with herbal oil. Suited to after a long walk or day on your feet, or when you only have a little time. Tell your therapist if you have open cuts on your feet or varicose veins.',
 45, 1417130.00, N'Massage Therapy', 1,
 N'images/feature-image-7778.png'),
(9, N'Stretch & Wellness Massage',
 N'Massage kết hợp kéo giãn nhẹ cho lưng, hông, vai và chân, tập trung vào những vùng căng sau khi tập yoga, đi bộ đường dài hoặc ngồi lâu. Phù hợp với người muốn thư giãn cơ mà không cần liệu trình dài. Báo chuyên viên nếu bạn đang có chấn thương cơ hoặc khớp.',
 N'A massage combined with gentle stretching for the back, hips, shoulders and legs, focused on areas that feel tight after yoga, a long walk or long hours sitting. Suited to easing muscles without a long session. Tell your therapist about any muscle or joint injury.',
 45, 1803620.00, N'Massage Therapy', 1,
 N'images/image-7127.png'),
(10, N'Balinese Massage',
 N'Massage truyền thống Bali kết hợp ấn huyệt, kéo giãn và vuốt dài bằng dầu dừa ấm, lực từ vừa đến mạnh theo ý bạn. Phù hợp khi cơ bắp căng mỏi lâu ngày hoặc muốn một buổi trọn vẹn để thả lỏng. Không dùng cho người huyết áp cao chưa kiểm soát hoặc đang mang thai ba tháng đầu.',
 N'A traditional Balinese massage combining acupressure, stretching and long strokes with warm coconut oil, at medium to firm pressure as you prefer. Suited to long-standing muscle tension or a full session of letting go. Not suitable with uncontrolled high blood pressure or in the first trimester of pregnancy.',
 90, 2705430.00, N'Massage Therapy', 1,
 N'images/therapy-image-2439.png'),
(11, N'Balinese Body Scrub',
 N'Tẩy tế bào chết toàn thân bằng hỗn hợp gạo, nghệ và hoa nhài theo công thức Bali, tắm tráng rồi thoa kem dưỡng ẩm. Phù hợp với da xỉn màu hoặc khô, trước khi massage hoặc trước bữa tối. Tránh khi da đang cháy nắng hoặc có vết thương hở.',
 N'A full-body exfoliation with a Balinese blend of rice, turmeric and jasmine, a rinse, then a moisturiser. Suited to dull or dry skin, before a massage or before dinner. Avoid if you are sunburnt or have open cuts.',
 60, 1932450.00, N'Body Treatment', 1,
 N'images/gallery-image-6012.png');
SET IDENTITY_INSERT spa_service OFF;
GO

SET IDENTITY_INSERT treatment_room ON;
INSERT INTO treatment_room
(treatment_room_id, room_name, room_type, equipment, capacity, status)
VALUES
(1, N'Lotus Room', N'Massage Therapy', N'Massage Bed, Essential Oil Burner, Shower', 1, N'Available'),
(2, N'Bamboo Room', N'Body Treatment', N'Massage Bed, Herbal Steam Box, Bathtub', 1, N'Available'),
(3, N'Jasmine Room', N'Facial Care', N'Facial Bed, Steamer, Magnifying Lamp', 1, N'Available'),
(4, N'Orchid Room', N'Massage Therapy', N'Massage Bed, Hot Towel Cabinet, Shower', 1, N'Available'),
(5, N'Camellia Room', N'Massage Therapy', N'Massage Bed, Aroma Diffuser, Shower', 1, N'Available'),
(6, N'Frangipani Room', N'Body Treatment', N'Wet Treatment Table, Rain Shower, Herbal Steam Box', 1, N'Available'),
(7, N'Magnolia Room', N'Massage Therapy', N'Massage Bed, Aroma Diffuser, Shower', 1, N'Available'),
(8, N'Lavender Room', N'Massage Therapy', N'Massage Bed, Essential Oil Burner, Shower', 1, N'Available'),
(9, N'Sandalwood Room', N'Body Treatment', N'Wet Treatment Table, Rain Shower, Herbal Steam Box', 1, N'Available'),
(10, N'Lily Room', N'Facial Care', N'Facial Bed, Steamer, Magnifying Lamp', 1, N'Available'),
(11, N'Serenity Suite', N'Couples Therapy', N'Two Massage Beds, Private Shower, Aroma Diffuser, Tea Corner', 2, N'Available');
SET IDENTITY_INSERT treatment_room OFF;
GO

SET IDENTITY_INSERT retreat_package ON;
INSERT INTO retreat_package
(package_id, package_code, package_name, description, goal_category, duration_days, total_price,
 included_spa_sessions, included_meal_plan, is_active, is_base_package, includes_internet, is_refundable,
 cancellation_policy, package_group, package_type, wellness_category, intensity, best_for, is_per_stay,
 guests_covered, scheduled_services, dietary_profile, health_profile, published_date, stay_notes,
 includes, your_villa_text, your_villa_highlights, daily_meals, terms, important_information, valid_from, valid_to,
 image_path, spa_privilege, rate_note, privileges_note)
VALUES
(1, N'FS-01', N'Bed & Breakfast', N'The default way to stay at The Grand Haven and the lowest rate for every villa. Choose your villa and the length of your stay, then wake to a nourishing breakfast, tropical gardens, and the calm of a classic Balinese-inspired sanctuary.', N'Rest & Relaxation', 1, 8245120.00, 0,
 N'Bed & breakfast', 1, 1, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Villa Stay', N'Villa Stay (Default Package)', N'Wellness Stay (accommodation-led)', N'Gentle', N'Independent travellers and couples who want a calm base and their own schedule', 0, N'Standard occupancy of the selected villa',
 N'No scheduled services included; group wellness classes are optional', N'Recommended (to pre-select breakfast)', N'Not required', '2026-10-16', N'Book and stay year-round, subject to availability' + CHAR(10) + N'Breakfast covers the villa''s standard occupancy. Villa benefits are listed separately below and apply under every package.',
 N'Accommodation in your selected villa, for any length of stay' + CHAR(10) + N'Daily breakfast for registered guests, up to the villa''s standard occupancy' + CHAR(10) + N'Complimentary high-speed Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy', NULL, NULL, N'Daily breakfast for every registered guest, pre-selected from the morning menu and served in your villa or at the signature restaurant. Please choose by 8:00 pm the evening before.' + CHAR(10) + N'Lunch and dinner are not included. Order them à la carte, or choose a package with meals before you book.', N'Flexible length of stay, subject to availability.' + CHAR(10) + N'The rate is per villa per night and covers the villa''s standard occupancy.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the villa rate.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Spa treatments, private wellness sessions, and special dining are charged separately.' + CHAR(10) + N'Additional guests and children are subject to the villa''s occupancy and child policy.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed rate is per villa per night. The final price depends on the selected dates, length of stay, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7372.png', N'No treatment included; spa treatments can be booked à la carte', N'VND per villa per night. Peak-period surcharge: 20% of the villa rate from 20 December 2026 to 03 January 2027 and from 05 to 14 February 2027 (demo dates). Net, before taxes and service charges.', N'The same privileges apply in every villa. The Presidential Royal Villa receives an upgraded set.'),
(2, N'FS-02', N'Daily Spa Ritual Stay', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves.', N'Rest & Relaxation', 1, 11079380.00, 0,
 N'Bed & breakfast', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Villa Stay', N'Villa Stay', N'Spa & Relaxation Stay', N'Gentle', N'Guests who want a daily treatment without committing to a fixed itinerary', 0, N'Package privileges for 2 guests (4 guests in the Presidential Royal Villa)',
 N'Spa treatment, 60 min: 1 per guest per night, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Presidential Royal Villa only: treatments are given in the villa with a private set-up', N'Recommended (to pre-select breakfast)', N'Optional, visible to the assigned therapist only', '2026-10-16', N'Book and stay year-round, subject to availability' + CHAR(10) + N'Package privileges cover 2 guests in every villa, and 4 guests in the Presidential Royal Villa. Villa benefits are listed separately and apply under every package.',
 N'Accommodation in your selected villa' + CHAR(10) + N'Daily breakfast for registered guests' + CHAR(10) + N'Complimentary high-speed Wi-Fi' + CHAR(10) + N'One 60-minute spa treatment per guest for each night of stay, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', NULL, NULL, N'Daily breakfast for every registered guest, pre-selected from the morning menu and served in your villa or at the signature restaurant.' + CHAR(10) + N'Light lunch and dinner options are available à la carte, with spa-friendly choices marked on the menu.', N'Flexible length of stay, subject to availability.' + CHAR(10) + N'The rate is per villa per night and includes the daily treatments for 2 guests (4 guests in the Presidential Royal Villa).' + CHAR(10) + N'Spa sessions must be reserved in advance and are confirmed only when a therapist and a treatment room are both available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the villa rate.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed rate is per villa per night. The final price depends on the selected dates, length of stay, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/image-6034.png', N'One 60-minute treatment per guest each night', N'VND per villa per night. Peak-period surcharge: 20% of the villa rate from 20 December 2026 to 03 January 2027 and from 05 to 14 February 2027 (demo dates). Net, before taxes and service charges.', N'The same privileges apply in every villa. The Presidential Royal Villa receives an upgraded set.'),
(3, N'FS-03', N'Nourish Half-Board Stay', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.', N'Rest & Relaxation', 1, 10306400.00, 0,
 N'Half board (breakfast + lunch or dinner)', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Villa Stay', N'Villa Stay', N'Wellness Dining Stay', N'Gentle', N'Guests who want nourishing, planned meals without leaving the resort', 0, N'Package privileges for 2 guests (4 guests in the Presidential Royal Villa)',
 N'Set-menu lunch or dinner: 1 per guest per day, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Presidential Royal Villa only: meals are butler-served in the villa', N'Required before meals are prepared', N'Not required', '2026-10-16', N'Book and stay year-round, subject to availability' + CHAR(10) + N'Package privileges cover 2 guests in every villa, and 4 guests in the Presidential Royal Villa. Villa benefits are listed separately and apply under every package.',
 N'Accommodation in your selected villa' + CHAR(10) + N'Daily breakfast for registered guests' + CHAR(10) + N'One wellness-inspired set-menu lunch or dinner per guest per day, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Complimentary high-speed Wi-Fi', NULL, NULL, N'Breakfast every morning, plus your choice of a set-menu lunch or dinner each day, selected in advance from a menu filtered to your dietary and allergy profile.' + CHAR(10) + N'Menus follow a plant-forward, seasonal approach, with vegan, vegetarian, gluten-free, and nut-free options marked clearly.' + CHAR(10) + N'Premium items, additional meals, and beverages outside the package are charged to your villa.', N'Flexible length of stay, subject to availability.' + CHAR(10) + N'The rate is per villa per night and includes one set meal per guest per day, for 2 guests (4 guests in the Presidential Royal Villa).' + CHAR(10) + N'Dietary preferences and allergies are provided through the guest profile and confirmed with the resort before meals are prepared.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the villa rate.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed rate is per villa per night. The final price depends on the selected dates, length of stay, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7406.png', N'None: this package is dining-focused; spa treatments can be booked à la carte', N'VND per villa per night. Peak-period surcharge: 20% of the villa rate from 20 December 2026 to 03 January 2027 and from 05 to 14 February 2027 (demo dates). Net, before taxes and service charges.', N'The same privileges apply in every villa. The Presidential Royal Villa receives an upgraded set.'),
(4, N'FS-04', N'Total Ease All-Inclusive Stay', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other.', N'Rest & Relaxation', 1, 15201940.00, 0,
 N'All inclusive (breakfast, lunch, dinner, selected beverages)', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Villa Stay', N'Villa Stay', N'Wellness Dining Stay', N'Gentle', N'Families and groups who want every meal planned and no bills to track', 0, N'Package privileges for 2 guests (4 guests in the Presidential Royal Villa)',
 N'Set-menu lunch: 1 per guest per day, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Set-menu dinner: 1 per guest per day, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Presidential Royal Villa only: meals are butler-served in the villa' + CHAR(10) + N'Express treatment, 30 min: 1 per guest per night, for 2 guests (4 guests in the Presidential Royal Villa)', N'Required before meals are prepared', N'Not required', '2026-10-16', N'Book and stay year-round, subject to availability' + CHAR(10) + N'Package privileges cover 2 guests in every villa, and 4 guests in the Presidential Royal Villa. Villa benefits are listed separately and apply under every package.',
 N'Accommodation in your selected villa' + CHAR(10) + N'Daily breakfast for registered guests' + CHAR(10) + N'Daily 2-course set-menu lunch and 2-course set-menu dinner for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Selected non-alcoholic beverages and designated beverages from the package menu' + CHAR(10) + N'Complimentary high-speed Wi-Fi' + CHAR(10) + N'One 30-minute express treatment per guest for each night of stay, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', NULL, NULL, N'Breakfast, a 2-course lunch, and a 2-course dinner every day, each selected in advance from a menu filtered to your dietary and allergy profile.' + CHAR(10) + N'Selected beverages from the package menu are included throughout the day: fresh juices, herbal infusions, soft drinks, and a house wine and beer selection with dinner.' + CHAR(10) + N'Premium dishes, private dining, and drinks outside the package menu are charged to your villa.', N'Flexible length of stay, subject to availability.' + CHAR(10) + N'The rate is per villa per night and includes all meals for 2 guests (4 guests in the Presidential Royal Villa).' + CHAR(10) + N'Only food and beverages listed in the package menu are included.' + CHAR(10) + N'Dietary preferences and allergies are provided through the guest profile before meals are prepared.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the villa rate.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Express treatments must be reserved in advance and are confirmed only when a therapist and a treatment room are both available.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed rate is per villa per night. The final price depends on the selected dates, length of stay, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/image-7360.png', N'One 30-minute express treatment per guest each night, plus spa lounge access', N'VND per villa per night. Peak-period surcharge: 20% of the villa rate from 20 December 2026 to 03 January 2027 and from 05 to 14 February 2027 (demo dates). Net, before taxes and service charges.', N'The same privileges apply in every villa. The Presidential Royal Villa receives an upgraded set.'),
(5, N'FS-05', N'Linger Longer Stay Plan', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment.', N'Rest & Relaxation', 3, 10821720.00, 0,
 N'Bed & breakfast + daily dining credit', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Villa Stay', N'Villa Stay (Extended)', N'Extended Wellness Stay', N'Gentle', N'Long-stay guests, remote workers, and families who want a daily dining credit and a daily express treatment', 0, N'Package privileges for 2 guests (4 guests in the Presidential Royal Villa)',
 N'Express treatment, 30 min: 1 per guest per night, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Dining credit: applied to lunch or dinner each night', N'Recommended (to pre-select breakfast and credit meals)', N'Not required', '2026-10-16', N'Minimum stay: 3 consecutive nights · Stay period: 17 October 2026 to 31 March 2027' + CHAR(10) + N'Package privileges cover 2 guests in every villa, and 4 guests in the Presidential Royal Villa. Villa benefits are listed separately and apply under every package.',
 N'Accommodation in your selected villa, minimum 3 nights' + CHAR(10) + N'Daily breakfast for registered guests' + CHAR(10) + N'Complimentary high-speed Wi-Fi' + CHAR(10) + N'Daily dining credit set by villa category, applied to lunch or dinner' + CHAR(10) + N'One 30-minute express treatment per guest for each night of stay, for 2 guests (4 guests in the Presidential Royal Villa)' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', NULL, NULL, N'Daily breakfast for every registered guest, pre-selected from the morning menu and served in your villa or at the signature restaurant.' + CHAR(10) + N'A daily dining credit, set by villa category, can be applied to any lunch or dinner order; the meal is chosen in advance like any other daily meal.', N'Minimum stay of 3 nights (a booking rule, not a privilege). Stay period: 17 October 2026 to 31 March 2027.' + CHAR(10) + N'The rate is per villa per night, always above the Bed & Breakfast base for the same villa.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the villa rate; the dining credit has no cash value and cannot be carried over.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged. Date changes are subject to availability and any rate difference.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Express treatments must be reserved in advance and are confirmed only when a therapist and a treatment room are both available.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed rate is per villa per night. The final price depends on the selected dates, length of stay, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', '2026-10-17', '2027-03-31', N'images/image-7766.png', N'One 30-minute express treatment per guest each night, plus spa lounge access', N'VND per villa per night. Peak-period surcharge: 20% of the villa rate from 20 December 2026 to 03 January 2027 and from 05 to 14 February 2027 (demo dates). Net, before taxes and service charges.', N'The same privileges apply in every villa. The Presidential Royal Villa receives an upgraded set.'),
(6, N'CR-06', N'Moonlit Reconnection Retreat', N'The signature retreat of Garden Serenity Villa, made for two. Your private plunge pool, freestanding bathtub, and tropical garden become the setting for a floating breakfast, a lantern-lit dinner, and a slow, unhurried reconnection.', N'Romance & Couples', 2, 28342600.00, 0,
 N'Bed & breakfast + one private romantic dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Couples Wellness Retreat', N'Gentle', N'Honeymooners and couples marking an anniversary who want complete privacy', 1, N'Experiences for 2 guests',
 N'Couples'' spa treatment, 60 min: 1 (couples'' room and two therapists)' + CHAR(10) + N'Moonlit meditation in your private garden: 1', N'Recommended (romantic dinner menu)', N'Optional, visible to the assigned therapist only', '2026-10-16', N'Available exclusively in Garden Serenity Villa (the villa''s signature retreat) · Experiences for 2 guests',
 N'2 nights'' accommodation in Garden Serenity Villa' + CHAR(10) + N'Daily breakfast for 2 guests' + CHAR(10) + N'Romantic welcome set-up: petals on the freestanding bathtub, candles, and seasonal fresh fruits' + CHAR(10) + N'One floating breakfast for 2, served in your private plunge pool' + CHAR(10) + N'One private romantic dinner for 2 on your garden terrace, lit by lanterns' + CHAR(10) + N'One 60-minute couples'' spa treatment' + CHAR(10) + N'One guided moonlit meditation in your private tropical garden' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Garden Serenity Villa: 75 m², 1 bedroom, private garden view, up to 2 adults. A peaceful private retreat among lush tropical gardens, made for couples, with natural stone, warm wood, and a private plunge pool.', N'Private plunge pool' + CHAR(10) + N'Freestanding bathtub and rain shower' + CHAR(10) + N'Private tropical garden and outdoor terrace' + CHAR(10) + N'King bed', N'Daily breakfast for 2, with one morning served as a floating breakfast in your plunge pool.' + CHAR(10) + N'One private romantic dinner on your terrace: a four-course wellness tasting menu chosen in advance and adapted to your allergy profile.' + CHAR(10) + N'Lunch is à la carte and charged to your villa.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Garden Serenity Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7408.png', N'One 60-minute couples'' treatment', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(7, N'CR-07', N'Deep Rest Sleep Retreat', N'A slower-paced retreat in the quiet of Garden Serenity Villa, where the private garden and the freestanding bathtub invite an early night. Calming evening rituals, a restorative spa treatment, and gentle breathing practice help you take home better rest.', N'Better Sleep', 2, 25250680.00, 0,
 N'Breakfast + daily light dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Sleep & Restoration Retreat', N'Gentle', N'Busy professionals who want a quiet, private place to rebuild healthy rest habits', 1, N'Experiences for 2 guests',
 N'Relaxation spa treatment, 60 min: 1 per guest (2 sessions)' + CHAR(10) + N'Guided meditation and breathing session for 2: 1', N'Recommended (light dinner)', N'Optional, visible to the assigned therapist only', '2026-10-16', N'Available exclusively in Garden Serenity Villa · Experiences for 2 guests',
 N'2 nights'' accommodation in Garden Serenity Villa' + CHAR(10) + N'Daily breakfast for 2 guests' + CHAR(10) + N'Daily light dinner for 2 guests, designed for restful evenings' + CHAR(10) + N'One 60-minute relaxation spa treatment per guest' + CHAR(10) + N'One guided meditation and breathing session for 2 in your private garden' + CHAR(10) + N'An evening herbal tea ritual served in your villa, followed by a soak in the freestanding bathtub' + CHAR(10) + N'A relaxation amenity set for the bedside' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Garden Serenity Villa: 75 m², 1 bedroom, private garden view, up to 2 adults. A peaceful private retreat among lush tropical gardens, made for couples, with natural stone, warm wood, and a private plunge pool.', N'Private plunge pool' + CHAR(10) + N'Freestanding bathtub and rain shower' + CHAR(10) + N'Private tropical garden and outdoor terrace' + CHAR(10) + N'King bed', N'Daily breakfast and a light, early dinner chosen from a caffeine-free evening menu that is filtered to your dietary profile.' + CHAR(10) + N'An evening herbal tea ritual is served in your villa.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Garden Serenity Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/story-image-7752.png', N'One 60-minute relaxation treatment per guest', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(8, N'CR-08', N'Spice Garden Kitchen Journey', N'Discover the flavours of Bali in three nights of garden-to-table cooking. Pick herbs and spices with our chef, cook a Balinese lunch together, and end the stay with a private barbecue on the terrace of Garden Serenity Villa.', N'Healthy Eating & Nutrition', 3, 39679640.00, 0,
 N'Breakfast + cooking-class lunch + private barbecue dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Culinary Wellness Retreat', N'Gentle', N'Food lovers and couples who want to cook, taste, and dine in the resort''s own gardens', 1, N'Experiences for 2 guests',
 N'Garden picking walk with the chef: 1' + CHAR(10) + N'Balinese cooking class for 2: 1' + CHAR(10) + N'Spice-garden tasting: 1' + CHAR(10) + N'Private barbecue dinner for 2 on the villa terrace: 1' + CHAR(10) + N'Herbal foot ritual, 45 min: 1 per guest', N'Required before the class and dinner', N'Not required', '2026-10-16', N'Available exclusively in Garden Serenity Villa · Experiences for 2 guests',
 N'3 nights'' accommodation in Garden Serenity Villa' + CHAR(10) + N'Daily breakfast for 2 guests' + CHAR(10) + N'One garden picking walk with the resort chef to gather herbs, spices, and seasonal produce' + CHAR(10) + N'One Balinese cooking class for 2, followed by a shared lunch of the dishes you prepared' + CHAR(10) + N'One spice-garden tasting with herbal tonics and house-made sambal' + CHAR(10) + N'One welcome aperitif per guest before your villa dinner' + CHAR(10) + N'One private barbecue dinner for 2, grilled by the chef on your garden terrace' + CHAR(10) + N'One 45-minute herbal foot ritual per guest after your cooking class' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Garden Serenity Villa: 75 m², 1 bedroom, private garden view, up to 2 adults. A peaceful private retreat among lush tropical gardens, made for couples, with natural stone, warm wood, and a private plunge pool.', N'Private plunge pool' + CHAR(10) + N'Freestanding bathtub and rain shower' + CHAR(10) + N'Private tropical garden and outdoor terrace' + CHAR(10) + N'King bed', N'Daily breakfast for 2, served in your villa or at the signature restaurant.' + CHAR(10) + N'On cooking-class day, lunch is the meal you cook together. The barbecue dinner is chosen in advance from a menu filtered to your allergy and dietary profile.' + CHAR(10) + N'Other lunches and dinners are à la carte and charged to your villa.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Garden Serenity Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'The cooking class and barbecue dinner must be booked at least 2 days in advance.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/chef-image-7417.png', N'One 45-minute herbal foot ritual per guest', N'Rate for the whole villa for 3 nights, net, before taxes and service charges.', NULL),
(9, N'CR-09', N'Breath & Balance Yoga Retreat', N'The signature retreat of Private Pool Wellness Villa, built around its outdoor lounge, private swimming pool, and wellness tea corner. Practise yoga at sunrise beside your pool, eat light and nourishing meals, and leave grounded and renewed.', N'Yoga & Movement', 2, 36072400.00, 0,
 N'Breakfast + daily wellness lunch', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Mind-Body Retreat (Yoga & Mindfulness)', N'Moderate', N'Beginners and regular practitioners who want guided yoga beside their own pool', 1, N'Experiences for 2 guests',
 N'Instructor-led yoga session for 2: 2' + CHAR(10) + N'Private breathing and mindfulness session: 1' + CHAR(10) + N'Post-yoga stretch massage, 45 min: 1 per guest', N'Recommended (daily lunch)', N'Optional, visible to the assigned instructor only', '2026-10-16', N'Available exclusively in Private Pool Wellness Villa (the villa''s signature retreat) · Experiences for 2 guests',
 N'2 nights'' accommodation in Private Pool Wellness Villa' + CHAR(10) + N'Daily breakfast for 2 guests' + CHAR(10) + N'Daily wellness set lunch for 2 guests' + CHAR(10) + N'Two instructor-led yoga sessions for 2 on your outdoor lounge deck, such as sunrise yoga and a sunset flow' + CHAR(10) + N'One private breathing and mindfulness session' + CHAR(10) + N'A curated herbal tea selection for your wellness tea corner' + CHAR(10) + N'One 45-minute post-yoga stretch massage per guest' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Private Pool Wellness Villa: 110 m², 1 bedroom, tropical garden view, up to 2 adults. A restorative escape with a full private swimming pool, an outdoor lounge, and a wellness-inspired atmosphere.', N'Private swimming pool' + CHAR(10) + N'Outdoor lounge and private terrace' + CHAR(10) + N'Freestanding soaking bathtub' + CHAR(10) + N'Wellness tea corner' + CHAR(10) + N'King bed', N'Daily breakfast and a wellness set lunch, selected in advance from a plant-forward menu filtered to your dietary profile.' + CHAR(10) + N'Dinner is à la carte; light, post-practice dishes are marked on the menu.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Private Pool Wellness Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/image-7127.png', N'One 45-minute post-yoga stretch massage per guest', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(10, N'CR-10', N'Balinese Heritage Spa Journey', N'Inspired by Balinese healing traditions, this three-day journey centres on long, unhurried spa rituals: a traditional massage, a warm herbal body scrub, and a flower bath in the natural-stone soaking tub of Private Pool Wellness Villa.', N'Spa & Relaxation', 2, 37103040.00, 0,
 N'Breakfast + one spa-friendly dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Traditional Spa Retreat', N'Gentle', N'Guests who want a deep, traditional spa experience with a natural-stone soaking bath at home', 1, N'Experiences for 2 guests',
 N'Traditional Balinese massage, 90 min: 1 per guest' + CHAR(10) + N'Herbal body scrub or wrap, 60 min: 1 per guest' + CHAR(10) + N'Flower bath ritual in the villa: 1', N'Recommended (dinner)', N'Optional, visible to the assigned therapist only', '2026-10-16', N'Available exclusively in Private Pool Wellness Villa · Experiences for 2 guests',
 N'2 nights'' accommodation in Private Pool Wellness Villa' + CHAR(10) + N'Daily breakfast for 2 guests' + CHAR(10) + N'One 90-minute traditional Balinese massage per guest' + CHAR(10) + N'One 60-minute herbal body scrub or wrap per guest' + CHAR(10) + N'One flower bath ritual prepared in your freestanding soaking bathtub' + CHAR(10) + N'Herbal tonic tasting with a spa therapist at your wellness tea corner' + CHAR(10) + N'One spa-friendly set dinner for 2' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Private Pool Wellness Villa: 110 m², 1 bedroom, tropical garden view, up to 2 adults. A restorative escape with a full private swimming pool, an outdoor lounge, and a wellness-inspired atmosphere.', N'Private swimming pool' + CHAR(10) + N'Outdoor lounge and private terrace' + CHAR(10) + N'Freestanding soaking bathtub' + CHAR(10) + N'Wellness tea corner' + CHAR(10) + N'King bed', N'Daily breakfast for 2, served in your villa or at the signature restaurant.' + CHAR(10) + N'One light, spa-friendly dinner selected in advance from a menu filtered to your dietary profile. Lunch is à la carte.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Private Pool Wellness Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/suite-image-2497.png', N'One 90-minute Balinese massage and one 60-minute body scrub per guest', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(11, N'CR-11', N'Reset & Replenish Programme', N'A five-day lifestyle reset in Private Pool Wellness Villa that combines plant-forward meals, hydration, daily movement, and restorative spa time. Start each morning with a stretch and a swim in your private pool, and let every meal be planned for you.', N'Healthy Lifestyle & Weight Management', 4, 82451200.00, 0,
 N'Full board (plant-forward daily meals, juices, and infusions)', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Detoxification Lifestyle Retreat', N'Moderate', N'Guests who want a structured lifestyle reset with plant-forward meals, swimming, and rest', 1, N'Experiences for 2 guests',
 N'Spa treatment, 60 min: 2 per guest (4 sessions)' + CHAR(10) + N'Morning stretch: daily' + CHAR(10) + N'Sauna and steam: daily' + CHAR(10) + N'Guided mindfulness session: 1' + CHAR(10) + N'Guided nature walk: 1', N'Required before arrival', N'Optional, visible to the assigned therapist only', '2026-10-16', N'Available exclusively in Private Pool Wellness Villa · Experiences for 2 guests',
 N'4 nights'' accommodation in Private Pool Wellness Villa' + CHAR(10) + N'Daily plant-forward breakfast, lunch, and dinner for 2 guests' + CHAR(10) + N'Fresh juices and herbal infusions throughout the day, served at your wellness tea corner' + CHAR(10) + N'Two 60-minute restorative spa treatments per guest' + CHAR(10) + N'Daily morning stretch on your outdoor lounge deck' + CHAR(10) + N'Daily sauna and steam bath access' + CHAR(10) + N'One guided mindfulness session' + CHAR(10) + N'One guided nature walk' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Private Pool Wellness Villa: 110 m², 1 bedroom, tropical garden view, up to 2 adults. A restorative escape with a full private swimming pool, an outdoor lounge, and a wellness-inspired atmosphere.', N'Private swimming pool' + CHAR(10) + N'Outdoor lounge and private terrace' + CHAR(10) + N'Freestanding soaking bathtub' + CHAR(10) + N'Wellness tea corner' + CHAR(10) + N'King bed', N'Three plant-forward meals a day, with fresh juices and herbal infusions between meals. Choose each day''s dishes in advance from a menu filtered to your allergy and dietary profile.' + CHAR(10) + N'Coffee, alcohol, and refined sugar are replaced by herbal and fruit-based alternatives for the length of the programme.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Private Pool Wellness Villa. The price is per villa per stay. Experiences for 2 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'A lifestyle programme only. It does not diagnose or treat any condition and makes no claim to remove toxins or cause weight loss.' + CHAR(10) + N'Not recommended for guests who are pregnant or have a medical condition affecting diet; please consult your doctor before booking.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/botanical-ritual-2473.png', N'Two 60-minute restorative treatments per guest, plus daily sauna and steam', N'Rate for the whole villa for 4 nights, net, before taxes and service charges.', NULL),
(12, N'CR-12', N'Sea Breeze Renewal Retreat', N'The signature retreat of Oceanfront Wellness Villa, shared by up to four guests across its two bedrooms. Wake to panoramic ocean views, swim in your private infinity pool, and let the sea air set the pace from sunrise yoga to a sunset dinner.', N'Stress Relief', 2, 52047320.00, 0,
 N'Breakfast + nutrition lunch + sunset dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Ocean Wellness Retreat (couples, friends, or small family)', N'Gentle', N'Two couples, friends, or a small family who want ocean views, an infinity pool, and two bedrooms', 1, N'Experiences for up to 4 guests',
 N'Private sunrise yoga on the ocean-facing terrace, 30 min: 1' + CHAR(10) + N'Afternoon spa ritual, 60 min: 1 per guest' + CHAR(10) + N'Sunset meditation: 1', N'Required (lunch and dinner)', N'Optional, visible to the assigned therapist and instructor only', '2026-10-16', N'Available exclusively in Oceanfront Wellness Villa (the villa''s signature retreat) · Experiences for up to 4 guests',
 N'2 nights'' accommodation in Oceanfront Wellness Villa' + CHAR(10) + N'Daily breakfast for up to 4 guests' + CHAR(10) + N'In-villa evening bath ritual with mineral bath salts and hot herbal tea' + CHAR(10) + N'One private 30-minute sunrise yoga session on your ocean-facing terrace (advance booking required)' + CHAR(10) + N'One nutrition-focused set lunch for up to 4 guests, served in your private dining area' + CHAR(10) + N'One 60-minute afternoon spa ritual per guest' + CHAR(10) + N'One afternoon tea for up to 4 guests on your terrace' + CHAR(10) + N'One guided sunset meditation by your infinity pool' + CHAR(10) + N'One sunset dinner with beverages for up to 4 guests' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Oceanfront Wellness Villa: 160 m², 2 bedrooms, panoramic ocean view, up to 4 adults. A spacious two-bedroom retreat with panoramic ocean views and a private infinity pool, ideal for families and small groups.', N'Private infinity swimming pool' + CHAR(10) + N'Two bedrooms, master king' + CHAR(10) + N'Living room and private dining area' + CHAR(10) + N'Ocean-facing terrace', N'Daily breakfast for up to 4 guests, served in your villa or at the signature restaurant.' + CHAR(10) + N'One nutrition-focused set lunch and one sunset dinner with beverages, each selected in advance from a menu filtered to every guest''s dietary profile.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Oceanfront Wellness Villa. The price is per villa per stay. Experiences for up to 4 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Private yoga sessions must be booked at least 1 day in advance.' + CHAR(10) + N'The second bedroom''s bed configuration is confirmed before arrival.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/hero-image-8267.png', N'One 60-minute afternoon spa ritual per guest', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(13, N'CR-13', N'Vital Energy Active Retreat', N'Four days of guided movement, fresh food, and proper recovery in Oceanfront Wellness Villa. Train on your ocean-facing terrace, move through the water of your private infinity pool, and finish with a recovery massage and a steam.', N'Yoga & Movement', 3, 66991600.00, 0,
 N'Breakfast + daily post-activity wellness lunch', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Active Wellness Retreat (Movement & Recovery)', N'Moderate', N'Active couples or friends who want guided movement, fresh food, and proper recovery by the sea', 1, N'Experiences for up to 4 guests',
 N'Guided movement session on the ocean-facing terrace: 2' + CHAR(10) + N'Aqua fitness session in the infinity pool: 1' + CHAR(10) + N'Guided nature walk: 1' + CHAR(10) + N'Recovery massage, 60 min: 1 per guest' + CHAR(10) + N'Sauna and steam: daily', N'Recommended (daily lunch)', N'Optional (activity notes), visible to the assigned instructor and therapist only', '2026-10-16', N'Available exclusively in Oceanfront Wellness Villa · Experiences for up to 4 guests',
 N'3 nights'' accommodation in Oceanfront Wellness Villa' + CHAR(10) + N'Daily breakfast and a post-activity wellness lunch for up to 4 guests' + CHAR(10) + N'Two guided morning movement sessions for up to 4 guests on your ocean-facing terrace, focused on mobility and core strength' + CHAR(10) + N'One aqua fitness session in your private infinity pool' + CHAR(10) + N'One guided nature walk through the resort grounds' + CHAR(10) + N'One 60-minute recovery massage per guest' + CHAR(10) + N'Sauna and steam bath access throughout your stay' + CHAR(10) + N'Access to the fitness centre' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Oceanfront Wellness Villa: 160 m², 2 bedrooms, panoramic ocean view, up to 4 adults. A spacious two-bedroom retreat with panoramic ocean views and a private infinity pool, ideal for families and small groups.', N'Private infinity swimming pool' + CHAR(10) + N'Two bedrooms, master king' + CHAR(10) + N'Living room and private dining area' + CHAR(10) + N'Ocean-facing terrace', N'Daily breakfast and a post-activity wellness lunch, chosen in advance from a menu filtered to every guest''s dietary and allergy profile, with protein-forward and plant-forward dishes marked.' + CHAR(10) + N'Dinner is à la carte, with lighter recovery dishes marked on the menu.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Oceanfront Wellness Villa. The price is per villa per stay. Experiences for up to 4 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'A lifestyle activity programme with low-impact sessions suited to most fitness levels. It is not medical advice or a clinical fitness assessment; please consult your doctor before booking if you have an injury or health condition.' + CHAR(10) + N'Sessions must be booked at least 1 day in advance.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7168.png', N'One 60-minute recovery massage per guest, plus daily sauna and steam', N'Rate for the whole villa for 3 nights, net, before taxes and service charges.', NULL),
(14, N'CR-14', N'Family Roots & Nature Retreat', N'The signature retreat of Heritage Garden Residence, whose three bedrooms, private garden, and dining area are made for families. Children join age-appropriate activities while parents enjoy a treatment of their own, and every dinner is shared around your own table.', N'Family Wellness', 3, 93788240.00, 0,
 N'Half board (breakfast + dinner, children''s menu)', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Family Wellness Retreat', N'Gentle', N'Families with children who want shared, screen-light time in a private garden residence', 1, N'Experiences for up to 6 guests, children included',
 N'Spa treatment, 60 min: 1 per registered adult' + CHAR(10) + N'Family nature activity: 1' + CHAR(10) + N'Family cooking workshop: 1' + CHAR(10) + N'Family mindfulness activity: 1', N'Required (including children''s allergies)', N'Optional (adults), visible to the assigned therapist only', '2026-10-16', N'Available exclusively in Heritage Garden Residence (the villa''s signature retreat) · Experiences for up to 6 guests, children included',
 N'3 nights'' accommodation in Heritage Garden Residence' + CHAR(10) + N'Daily breakfast and dinner for up to 6 guests, with a children''s menu, served at your private dining table' + CHAR(10) + N'One family-friendly guided nature activity in your private garden and the resort grounds' + CHAR(10) + N'One family cooking workshop with a shared lunch' + CHAR(10) + N'One guided mindfulness activity adapted for families' + CHAR(10) + N'One 60-minute spa treatment per registered adult' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Heritage Garden Residence: 220 m², 3 bedrooms, private garden view, up to 6 adults. Classical tropical architecture, generous living spaces, and a private garden for families and groups.', N'Private swimming pool and tropical garden' + CHAR(10) + N'Three bedrooms with private bathrooms' + CHAR(10) + N'Private dining area and outdoor lounge' + CHAR(10) + N'Concierge assistance', N'Daily breakfast and dinner for every registered guest. Children''s portions and a children''s menu are available, and each child''s allergies are recorded with a parent''s consent.' + CHAR(10) + N'The family cooking workshop includes a shared lunch.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Heritage Garden Residence. The price is per villa per stay. Experiences for up to 6 guests, children included; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7228.png', N'One 60-minute treatment per registered adult', N'Rate for the whole villa for 3 nights, net, before taxes and service charges.', NULL),
(15, N'CR-15', N'Wholesome Table Nutrition Retreat', N'A wellness journey in Heritage Garden Residence focused on balanced meals, mindful eating, and gentle movement. Cook with our chef at your own dining table, learn simple habits for healthier eating, and enjoy produce picked from our gardens.', N'Healthy Eating & Nutrition', 3, 82193540.00, 0,
 N'Breakfast + daily wellness lunch', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Healthy Eating & Nutrition Retreat', N'Gentle', N'Friends or family who want to reset eating habits together around a shared table', 1, N'Experiences for up to 4 guests',
 N'Healthy cooking workshop for up to 4: 1' + CHAR(10) + N'Introductory nutrition session (general healthy eating): 1' + CHAR(10) + N'Guided nature walk: 1' + CHAR(10) + N'Guided mindfulness session: 1' + CHAR(10) + N'Wellness massage, 45 min: 1 per guest', N'Required before the workshop and meals', N'Not required', '2026-10-16', N'Available exclusively in Heritage Garden Residence · Experiences for up to 4 guests',
 N'3 nights'' accommodation in Heritage Garden Residence' + CHAR(10) + N'Daily breakfast for up to 4 guests' + CHAR(10) + N'Daily wellness set lunch for up to 4 guests, served in your private dining area' + CHAR(10) + N'One healthy cooking workshop for up to 4 guests with the resort chef' + CHAR(10) + N'One introductory nutrition session focused on general healthy eating' + CHAR(10) + N'One guided nature walk through your private garden and the resort grounds' + CHAR(10) + N'One guided mindfulness session' + CHAR(10) + N'One 45-minute wellness massage per guest to complement your nutrition programme' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Heritage Garden Residence: 220 m², 3 bedrooms, private garden view, up to 6 adults. Classical tropical architecture, generous living spaces, and a private garden for families and groups.', N'Private swimming pool and tropical garden' + CHAR(10) + N'Three bedrooms with private bathrooms' + CHAR(10) + N'Private dining area and outdoor lounge' + CHAR(10) + N'Concierge assistance', N'Daily breakfast and a wellness set lunch, each pre-selected from a menu filtered to every guest''s allergy and dietary profile.' + CHAR(10) + N'The cooking workshop turns your own garden-picked ingredients into a shared lunch.' + CHAR(10) + N'Dinner is à la carte, with balanced-plate options marked on the menu.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Heritage Garden Residence. The price is per villa per stay. Experiences for up to 4 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/feature-image-7794.png', N'One 45-minute wellness massage per guest', N'Rate for the whole villa for 3 nights, net, before taxes and service charges.', NULL),
(16, N'CR-16', N'Milestone Celebration Retreat', N'The signature retreat of The Grand Haven Estate, whose four bedrooms, grand living room, and expansive tropical grounds are made for gathering. Your celebration is set up before you arrive, with a private chef dinner, a cake, and a sunset toast beside the large private pool.', N'Family Wellness', 2, 72660120.00, 0,
 N'Breakfast + one private chef celebration dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Celebration & Family Wellness Retreat', N'Gentle', N'Birthdays, anniversaries, and gatherings of up to eight guests on private grounds', 1, N'Experiences for up to 8 guests',
 N'Private chef celebration dinner: 1' + CHAR(10) + N'Sunset toast on the grounds: 1' + CHAR(10) + N'Private group sunrise yoga or mindfulness session: 1' + CHAR(10) + N'Spa treatments for the guests of honour, 60 min: 2', N'Required (including every guest''s allergies)', N'Not required', '2026-10-16', N'Available exclusively in The Grand Haven Estate (the villa''s signature retreat) · Experiences for up to 8 guests',
 N'2 nights'' accommodation in The Grand Haven Estate' + CHAR(10) + N'Daily breakfast for up to 8 guests' + CHAR(10) + N'Celebration set-up in the grand living room and dining area: floral décor, candles, and a personalised welcome note' + CHAR(10) + N'One private chef celebration dinner for up to 8 guests, served in your dining area or on the garden terrace' + CHAR(10) + N'One celebration cake of your choice, prepared by our pastry chef' + CHAR(10) + N'One sunset toast by the private pool with sparkling wine or a non-alcoholic alternative for every adult guest' + CHAR(10) + N'One private group sunrise yoga or mindfulness session on the grounds' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Two 60-minute spa treatments for the guests of honour' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'The Grand Haven Estate: 350 m², 4 bedrooms, private tropical garden, up to 8 adults. Our signature private residence, with expansive tropical grounds, a large private pool, and generous indoor and outdoor living spaces.', N'Large private swimming pool' + CHAR(10) + N'Four bedrooms with private bathrooms' + CHAR(10) + N'Grand living room and spacious dining area' + CHAR(10) + N'Outdoor lounge areas and concierge assistance', N'Daily breakfast for every registered guest, served in your villa or at the signature restaurant.' + CHAR(10) + N'The celebration dinner is a multi-course menu chosen in advance and filtered to every guest''s allergy and dietary profile. The chef sees only allergies and dietary choices.' + CHAR(10) + N'Other meals are à la carte and charged to your villa.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in The Grand Haven Estate. The price is per villa per stay. Experiences for up to 8 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Please share the celebration date and the guest list at least 3 days before arrival.' + CHAR(10) + N'Additional décor, entertainment, and photography can be arranged and are charged separately.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/hero-image-7336.png', N'Two 60-minute treatments for the guests of honour', N'Rate for the whole villa for 2 nights, net, before taxes and service charges.', NULL),
(17, N'CR-17', N'Ayurveda-Inspired Balance Retreat', N'A four-day retreat inspired by Ayurvedic lifestyle traditions, set among the expansive tropical grounds of The Grand Haven Estate. A daily rhythm of warm-oil massage, gentle yoga on the lawn, breathing, and balanced seasonal meals is shaped by a brief lifestyle consultation at the start of your stay.', N'Stress Relief', 3, 96622500.00, 0,
 N'Breakfast + daily Ayurveda-inspired lunch', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Curated Retreat', N'Ayurveda-Inspired Wellness Retreat', N'Moderate', N'Groups of friends or family curious about Ayurvedic lifestyle practices and a daily rhythm of rest', 1, N'Experiences for up to 4 guests',
 N'Lifestyle consultation (non-medical): 1 per guest' + CHAR(10) + N'Warm-oil massage, 60 min: 2 per guest' + CHAR(10) + N'Yoga and breathing session: 2' + CHAR(10) + N'Evening meditation: 1', N'Required before arrival', N'Optional, visible to the assigned therapist and instructor only', '2026-10-16', N'Available exclusively in The Grand Haven Estate · Experiences for up to 4 guests',
 N'3 nights'' accommodation in The Grand Haven Estate' + CHAR(10) + N'Daily breakfast and Ayurveda-inspired lunch for up to 4 guests' + CHAR(10) + N'One lifestyle consultation per guest to shape your daily rhythm' + CHAR(10) + N'Two 60-minute warm-oil massages per guest' + CHAR(10) + N'Two yoga and breathing sessions on the grounds' + CHAR(10) + N'One guided evening meditation' + CHAR(10) + N'Herbal teas and spiced infusions throughout your stay' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'The Grand Haven Estate: 350 m², 4 bedrooms, private tropical garden, up to 8 adults. Our signature private residence, with expansive tropical grounds, a large private pool, and generous indoor and outdoor living spaces.', N'Large private swimming pool' + CHAR(10) + N'Four bedrooms with private bathrooms' + CHAR(10) + N'Grand living room and spacious dining area' + CHAR(10) + N'Outdoor lounge areas and concierge assistance', N'Breakfast and a warm, spiced Ayurveda-inspired lunch each day, selected in advance from a menu filtered to every guest''s dietary and allergy profile.' + CHAR(10) + N'Dinner is à la carte; lighter evening dishes are marked on the menu.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in The Grand Haven Estate. The price is per villa per stay. Experiences for up to 4 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'Wellness practices inspired by Ayurvedic tradition. The programme provides no medical diagnosis or treatment.' + CHAR(10) + N'The lifestyle consultation offers general guidance only and does not replace advice from a doctor.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/hero-image-5981.png', N'Two 60-minute warm-oil massages per guest, plus a lifestyle consultation', N'Rate for the whole villa for 3 nights, net, before taxes and service charges.', NULL),
(18, N'CR-18', N'Presidential Sanctuary Signature Journey', N'The signature journey of Presidential Royal Villa, designed around its private wellness suite, formal dining room, entertainment room, and infinity pool above the sea. Your butler arranges every session around your pace, from sunrise yoga on the terrace to a chef''s table dinner.', N'Stress Relief', 4, 165417720.00, 0,
 N'Breakfast + three wellness dinners + one chef''s table dinner', 1, 0, 1, 0, N'This rate is non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged and is non-refundable.',
 N'Curated Retreat', N'Villa Signature Retreat', N'Holistic Wellness Retreat (private wellness suite)', N'Moderate', N'Distinguished guests and two couples who want the full resort experience, delivered privately', 1, N'Experiences for up to 4 guests',
 N'Spa treatment in the private wellness suite, 60 min: 2 per guest' + CHAR(10) + N'Private yoga sessions on the ocean-facing terrace: 2' + CHAR(10) + N'Chef''s table dinner in the formal dining room: 1' + CHAR(10) + N'Cinema evening in the entertainment room: 1' + CHAR(10) + N'Sunrise meditation above the sea: 1', N'Required before the dinners', N'Optional, visible to the assigned therapist and instructor only', '2026-10-16', N'Available exclusively in Presidential Royal Villa (the villa''s signature retreat) · Experiences for up to 4 guests',
 N'4 nights'' accommodation in Presidential Royal Villa' + CHAR(10) + N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Three wellness dinners for up to 4 guests, served in your formal dining room' + CHAR(10) + N'One chef''s table dinner for up to 4 guests, prepared by the resort chef' + CHAR(10) + N'Two 60-minute spa treatments per guest in your private wellness suite, in addition to the villa''s signature spa treatment' + CHAR(10) + N'Two private yoga sessions on your ocean-facing terrace' + CHAR(10) + N'One guided sunrise meditation above the sea' + CHAR(10) + N'One cinema evening in your private entertainment room, with chef''s snacks' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments', N'Presidential Royal Villa: 650 m², 5 bedrooms, panoramic ocean view, up to 10 adults. The highest level of privacy and exclusivity: five en-suite bedrooms, an infinity pool, a wellness suite, and personalised royal hospitality.', N'Private infinity swimming pool' + CHAR(10) + N'Five en-suite bedrooms' + CHAR(10) + N'Dedicated wellness suite and entertainment room' + CHAR(10) + N'VIP lounge, private airport transfers, one signature spa treatment per guest per stay, butler and concierge', N'Premium daily breakfast and three wellness dinners, each pre-selected from a menu filtered to every guest''s dietary profile.' + CHAR(10) + N'The chef''s table dinner is a multi-course menu prepared for your party and served in the formal dining room.' + CHAR(10) + N'Lunch is à la carte and charged to your villa.', N'Valid year-round, subject to availability.' + CHAR(10) + N'This package is designed for and available only in Presidential Royal Villa. The price is per villa per stay. Experiences for up to 4 guests; additional guests are charged à la carte or at the villa''s extra-guest rate.' + CHAR(10) + N'Included sessions and dining require advance scheduling and are confirmed only when the therapist or instructor and the treatment room are available.' + CHAR(10) + N'Peak periods carry a 20% surcharge on the accommodation share of the package.' + CHAR(10) + N'Non-refundable. If the booking is cancelled or the guest does not arrive, the full booking amount is charged.' + CHAR(10) + N'Payment: pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.' + CHAR(10) + N'The villa''s included signature spa treatment per guest per stay is separate from, and in addition to, the treatments in this journey.' + CHAR(10) + N'Available exclusively to registered guests staying at The Grand Haven. The resort does not accept outside guests or day visitors for packages, dining, or spa services.',
 N'The displayed total is per villa for the whole stay, and the average price per night is shown for reference. The final price depends on the selected dates, availability, and applicable taxes or fees. Spa treatments, floating breakfast, and special dining arrangements are charged separately unless included in a selected package.', NULL, NULL, N'images/island-image-7011.png', N'Two 60-minute treatments per guest in the private wellness suite', N'Rate for the whole villa for 4 nights, net, before taxes and service charges.', NULL);
SET IDENTITY_INSERT retreat_package OFF;
GO

INSERT INTO package_goal (package_id, goal_name)
VALUES
(1, N'Rest & Relaxation'),
(2, N'Rest & Relaxation'),
(2, N'Stress Relief'),
(2, N'Spa & Relaxation'),
(3, N'Rest & Relaxation'),
(3, N'Healthy Eating & Nutrition'),
(4, N'Rest & Relaxation'),
(4, N'Healthy Eating & Nutrition'),
(4, N'Spa & Relaxation'),
(5, N'Rest & Relaxation'),
(5, N'Healthy Lifestyle & Weight Management'),
(6, N'Romance & Couples'),
(6, N'Stress Relief'),
(6, N'Spa & Relaxation'),
(7, N'Better Sleep'),
(7, N'Stress Relief'),
(7, N'Spa & Relaxation'),
(8, N'Healthy Eating & Nutrition'),
(8, N'Rest & Relaxation'),
(8, N'Spa & Relaxation'),
(9, N'Yoga & Movement'),
(9, N'Mindfulness & Meditation'),
(9, N'Stress Relief'),
(9, N'Spa & Relaxation'),
(10, N'Spa & Relaxation'),
(10, N'Stress Relief'),
(10, N'Romance & Couples'),
(11, N'Healthy Lifestyle & Weight Management'),
(11, N'Healthy Eating & Nutrition'),
(11, N'Stress Relief'),
(12, N'Stress Relief'),
(12, N'Mindfulness & Meditation'),
(12, N'Spa & Relaxation'),
(12, N'Family Wellness'),
(13, N'Yoga & Movement'),
(13, N'Healthy Lifestyle & Weight Management'),
(13, N'Stress Relief'),
(14, N'Family Wellness'),
(14, N'Mindfulness & Meditation'),
(14, N'Healthy Eating & Nutrition'),
(14, N'Spa & Relaxation'),
(15, N'Healthy Eating & Nutrition'),
(15, N'Healthy Lifestyle & Weight Management'),
(15, N'Mindfulness & Meditation'),
(15, N'Spa & Relaxation'),
(16, N'Family Wellness'),
(16, N'Rest & Relaxation'),
(16, N'Spa & Relaxation'),
(17, N'Stress Relief'),
(17, N'Yoga & Movement'),
(17, N'Healthy Eating & Nutrition'),
(17, N'Mindfulness & Meditation'),
(18, N'Stress Relief'),
(18, N'Yoga & Movement'),
(18, N'Mindfulness & Meditation'),
(18, N'Healthy Eating & Nutrition'),
(18, N'Spa & Relaxation');
GO

INSERT INTO package_villa_rate
(package_id, villa_category_id, net_price, occupancy_text, rate_highlights,
 included_benefits, privilege_summary)
VALUES
(1, 1, NULL, N'2 adults',
 N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(1, 2, NULL, N'2 adults',
 N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(1, 3, NULL, N'4 adults',
 N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(1, 4, NULL, N'6 adults',
 N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(1, 5, NULL, N'8 adults',
 N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(1, 6, NULL, N'10 adults',
 N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy',
 NULL),
(2, 1, 11079380.00, N'2 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × 60-min spa treatment'),
(2, 2, 15459600.00, N'2 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × 60-min spa treatment'),
(2, 3, 16747900.00, N'4 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × 60-min spa treatment'),
(2, 4, 20097480.00, N'6 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × 60-min spa treatment'),
(2, 5, 23962380.00, N'8 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × 60-min spa treatment'),
(2, 6, 37618360.00, N'10 adults',
 N'Daily spa treatment included' + CHAR(10) + N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily replenished minibar, according to the resort''s amenity policy' + CHAR(10) + N'Spa treatment, 60 min daily for 4 guests' + CHAR(10) + N'Private in-villa treatment set-up' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'4 × 60-min spa treatment, private in-villa set-up'),
(3, 1, 10306400.00, N'2 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 2 guests',
 N'2 × set lunch or dinner'),
(3, 2, 14686620.00, N'2 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 2 guests',
 N'2 × set lunch or dinner'),
(3, 3, 15974920.00, N'4 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 2 guests',
 N'2 × set lunch or dinner'),
(3, 4, 19324500.00, N'6 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 2 guests',
 N'2 × set lunch or dinner'),
(3, 5, 23189400.00, N'8 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 2 guests',
 N'2 × set lunch or dinner'),
(3, 6, 36330060.00, N'10 adults',
 N'Half board package' + CHAR(10) + N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Wellness set lunch or dinner daily for 4 guests' + CHAR(10) + N'Butler-served in-villa service',
 N'4 × set lunch or dinner, butler-served'),
(4, 1, 15201940.00, N'2 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 2 guests' + CHAR(10) + N'Two-course dinner daily for 2 guests' + CHAR(10) + N'Selected beverages daily for 2 guests' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × lunch, dinner, and beverages; 2 × 30-min express treatment'),
(4, 2, 19582160.00, N'2 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 2 guests' + CHAR(10) + N'Two-course dinner daily for 2 guests' + CHAR(10) + N'Selected beverages daily for 2 guests' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × lunch, dinner, and beverages; 2 × 30-min express treatment'),
(4, 3, 20870460.00, N'4 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 2 guests' + CHAR(10) + N'Two-course dinner daily for 2 guests' + CHAR(10) + N'Selected beverages daily for 2 guests' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × lunch, dinner, and beverages; 2 × 30-min express treatment'),
(4, 4, 24220040.00, N'6 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 2 guests' + CHAR(10) + N'Two-course dinner daily for 2 guests' + CHAR(10) + N'Selected beverages daily for 2 guests' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × lunch, dinner, and beverages; 2 × 30-min express treatment'),
(4, 5, 28084940.00, N'8 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 2 guests' + CHAR(10) + N'Two-course dinner daily for 2 guests' + CHAR(10) + N'Selected beverages daily for 2 guests' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'2 × lunch, dinner, and beverages; 2 × 30-min express treatment'),
(4, 6, 46121140.00, N'10 adults',
 N'All-inclusive package' + CHAR(10) + N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two-course lunch daily for 4 guests' + CHAR(10) + N'Two-course dinner daily for 4 guests' + CHAR(10) + N'Selected beverages daily for 4 guests' + CHAR(10) + N'Express treatment, 30 min daily for 4 guests' + CHAR(10) + N'Butler-served in-villa service' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'4 × lunch, dinner, beverages, butler-served; 4 × 30-min express treatment'),
(5, 1, 10821720.00, N'2 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 1,030,640 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 1,030,640 credit + 2 × 30-min express'),
(5, 2, 15201940.00, N'2 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 1,030,640 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 1,030,640 credit + 2 × 30-min express'),
(5, 3, 16490240.00, N'4 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 1,030,640 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 1,030,640 credit + 2 × 30-min express'),
(5, 4, 19839820.00, N'6 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 1,030,640 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 1,030,640 credit + 2 × 30-min express'),
(5, 5, 23704720.00, N'8 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 1,030,640 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 2 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 1,030,640 credit + 2 × 30-min express'),
(5, 6, 36587720.00, N'10 adults',
 N'Daily dining credit and express treatment included' + CHAR(10) + N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Dining credit of VND 3,091,920 per night, applied to lunch or dinner' + CHAR(10) + N'Express treatment, 30 min daily for 4 guests' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 N'VND 3,091,920 credit + 4 × 30-min express'),
(6, 1, 28342600.00, N'2 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Romantic welcome set-up: petals on the freestanding bathtub, candles, and seasonal fresh fruits' + CHAR(10) + N'One floating breakfast for 2, served in your private plunge pool' + CHAR(10) + N'One private romantic dinner for 2 on your garden terrace, lit by lanterns' + CHAR(10) + N'One 60-minute couples'' spa treatment' + CHAR(10) + N'One guided moonlit meditation in your private tropical garden' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(7, 1, 25250680.00, N'2 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily light dinner for 2 guests, designed for restful evenings' + CHAR(10) + N'One 60-minute relaxation spa treatment per guest' + CHAR(10) + N'One guided meditation and breathing session for 2 in your private garden' + CHAR(10) + N'An evening herbal tea ritual served in your villa, followed by a soak in the freestanding bathtub' + CHAR(10) + N'A relaxation amenity set for the bedside' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(8, 1, 39679640.00, N'2 adults',
 N'Curated retreat, 4 days / 3 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'One garden picking walk with the resort chef to gather herbs, spices, and seasonal produce' + CHAR(10) + N'One Balinese cooking class for 2, followed by a shared lunch of the dishes you prepared' + CHAR(10) + N'One spice-garden tasting with herbal tonics and house-made sambal' + CHAR(10) + N'One welcome aperitif per guest before your villa dinner' + CHAR(10) + N'One private barbecue dinner for 2, grilled by the chef on your garden terrace' + CHAR(10) + N'One 45-minute herbal foot ritual per guest after your cooking class' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(9, 2, 36072400.00, N'2 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily wellness set lunch for 2 guests' + CHAR(10) + N'Two instructor-led yoga sessions for 2 on your outdoor lounge deck, such as sunrise yoga and a sunset flow' + CHAR(10) + N'One private breathing and mindfulness session' + CHAR(10) + N'A curated herbal tea selection for your wellness tea corner' + CHAR(10) + N'One 45-minute post-yoga stretch massage per guest' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(10, 2, 37103040.00, N'2 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'One 90-minute traditional Balinese massage per guest' + CHAR(10) + N'One 60-minute herbal body scrub or wrap per guest' + CHAR(10) + N'One flower bath ritual prepared in your freestanding soaking bathtub' + CHAR(10) + N'Herbal tonic tasting with a spa therapist at your wellness tea corner' + CHAR(10) + N'One spa-friendly set dinner for 2' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(11, 2, 82451200.00, N'2 adults',
 N'Curated retreat, 5 days / 4 nights' + CHAR(10) + N'Breakfast included for up to 2 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 2 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily plant-forward breakfast, lunch, and dinner for 2 guests' + CHAR(10) + N'Fresh juices and herbal infusions throughout the day, served at your wellness tea corner' + CHAR(10) + N'Two 60-minute restorative spa treatments per guest' + CHAR(10) + N'Daily morning stretch on your outdoor lounge deck' + CHAR(10) + N'Daily sauna and steam bath access' + CHAR(10) + N'One guided mindfulness session' + CHAR(10) + N'One guided nature walk' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(12, 3, 52047320.00, N'4 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'In-villa evening bath ritual with mineral bath salts and hot herbal tea' + CHAR(10) + N'One private 30-minute sunrise yoga session on your ocean-facing terrace (advance booking required)' + CHAR(10) + N'One nutrition-focused set lunch for up to 4 guests, served in your private dining area' + CHAR(10) + N'One 60-minute afternoon spa ritual per guest' + CHAR(10) + N'One afternoon tea for up to 4 guests on your terrace' + CHAR(10) + N'One guided sunset meditation by your infinity pool' + CHAR(10) + N'One sunset dinner with beverages for up to 4 guests' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(13, 3, 66991600.00, N'4 adults',
 N'Curated retreat, 4 days / 3 nights' + CHAR(10) + N'Breakfast included for up to 4 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 4 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Two guided morning movement sessions for up to 4 guests on your ocean-facing terrace, focused on mobility and core strength' + CHAR(10) + N'One aqua fitness session in your private infinity pool' + CHAR(10) + N'One guided nature walk through the resort grounds' + CHAR(10) + N'One 60-minute recovery massage per guest' + CHAR(10) + N'Sauna and steam bath access throughout your stay' + CHAR(10) + N'Access to the fitness centre' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(14, 4, 93788240.00, N'6 adults',
 N'Curated retreat, 4 days / 3 nights' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'One family-friendly guided nature activity in your private garden and the resort grounds' + CHAR(10) + N'One family cooking workshop with a shared lunch' + CHAR(10) + N'One guided mindfulness activity adapted for families' + CHAR(10) + N'One 60-minute spa treatment per registered adult' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(15, 4, 82193540.00, N'6 adults',
 N'Curated retreat, 4 days / 3 nights' + CHAR(10) + N'Breakfast included for up to 6 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 6 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Daily wellness set lunch for up to 4 guests, served in your private dining area' + CHAR(10) + N'One healthy cooking workshop for up to 4 guests with the resort chef' + CHAR(10) + N'One introductory nutrition session focused on general healthy eating' + CHAR(10) + N'One guided nature walk through your private garden and the resort grounds' + CHAR(10) + N'One guided mindfulness session' + CHAR(10) + N'One 45-minute wellness massage per guest to complement your nutrition programme' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(16, 5, 72660120.00, N'8 adults',
 N'Curated retreat, 3 days / 2 nights' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Celebration set-up in the grand living room and dining area: floral décor, candles, and a personalised welcome note' + CHAR(10) + N'One private chef celebration dinner for up to 8 guests, served in your dining area or on the garden terrace' + CHAR(10) + N'One celebration cake of your choice, prepared by our pastry chef' + CHAR(10) + N'One sunset toast by the private pool with sparkling wine or a non-alcoholic alternative for every adult guest' + CHAR(10) + N'One private group sunrise yoga or mindfulness session on the grounds' + CHAR(10) + N'Late check-out, subject to availability' + CHAR(10) + N'Two 60-minute spa treatments for the guests of honour' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(17, 5, 96622500.00, N'8 adults',
 N'Curated retreat, 4 days / 3 nights' + CHAR(10) + N'Breakfast included for up to 8 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Daily breakfast for up to 8 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'One lifestyle consultation per guest to shape your daily rhythm' + CHAR(10) + N'Two 60-minute warm-oil massages per guest' + CHAR(10) + N'Two yoga and breathing sessions on the grounds' + CHAR(10) + N'One guided evening meditation' + CHAR(10) + N'Herbal teas and spiced infusions throughout your stay' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL),
(18, 6, 165417720.00, N'10 adults',
 N'Curated retreat, 5 days / 4 nights' + CHAR(10) + N'Breakfast included for up to 10 registered guests' + CHAR(10) + N'Internet included' + CHAR(10) + N'Non-refundable',
 N'Premium daily breakfast for up to 10 registered guests' + CHAR(10) + N'Complimentary Wi-Fi' + CHAR(10) + N'Three wellness dinners for up to 4 guests, served in your formal dining room' + CHAR(10) + N'One chef''s table dinner for up to 4 guests, prepared by the resort chef' + CHAR(10) + N'Two 60-minute spa treatments per guest in your private wellness suite, in addition to the villa''s signature spa treatment' + CHAR(10) + N'Two private yoga sessions on your ocean-facing terrace' + CHAR(10) + N'One guided sunrise meditation above the sea' + CHAR(10) + N'One cinema evening in your private entertainment room, with chef''s snacks' + CHAR(10) + N'Access to the spa relaxation lounge, sauna, and steam room, with priority booking for spa treatments',
 NULL);
GO

-- v15 Part 3: giới thiệu ngắn của từng rate detail (hiển thị trước mục 'Package inclusions'; B&B không có)
UPDATE package_villa_rate SET rate_intro = X.intro
FROM package_villa_rate r JOIN (VALUES
(N'FS-02', N'Garden Serenity Villa', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-02', N'Private Pool Wellness Villa', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-02', N'Oceanfront Wellness Villa', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-02', N'Heritage Garden Residence', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-02', N'The Grand Haven Estate', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-02', N'Presidential Royal Villa', N'Your villa stay with a Balinese-inspired spa treatment every day. Spend mornings by your pool, afternoons in the hands of our therapists, and let the evenings take care of themselves. One flat rate covers the whole villa.'),
(N'FS-03', N'Garden Serenity Villa', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-03', N'Private Pool Wellness Villa', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-03', N'Oceanfront Wellness Villa', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-03', N'Heritage Garden Residence', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-03', N'The Grand Haven Estate', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-03', N'Presidential Royal Villa', N'A relaxed villa stay with a daily breakfast and one wellness-inspired set meal. Choose lunch or dinner each day and enjoy light, seasonal cuisine alongside the comfort and privacy of your villa.'),
(N'FS-04', N'Garden Serenity Villa', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-04', N'Private Pool Wellness Villa', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-04', N'Oceanfront Wellness Villa', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-04', N'Heritage Garden Residence', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-04', N'The Grand Haven Estate', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-04', N'Presidential Royal Villa', N'A villa stay in which breakfast, lunch, dinner, and selected beverages are all taken care of. Settle in, choose your meals each day, and spend your time on the pool, the garden, and each other. The larger the villa, the better the value per guest.'),
(N'FS-05', N'Garden Serenity Villa', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'FS-05', N'Private Pool Wellness Villa', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'FS-05', N'Oceanfront Wellness Villa', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'FS-05', N'Heritage Garden Residence', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'FS-05', N'The Grand Haven Estate', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'FS-05', N'Presidential Royal Villa', N'A plan for guests who want to settle in. Every night your villa receives a dining credit set by villa category, and every registered guest enjoys a 30-minute express treatment. Minimum stay of 3 nights.'),
(N'CR-06', N'Garden Serenity Villa', N'The signature retreat of Garden Serenity Villa, made for two. Your private plunge pool, freestanding bathtub, and tropical garden become the setting for a floating breakfast, a lantern-lit dinner, and a slow, unhurried reconnection.'),
(N'CR-07', N'Garden Serenity Villa', N'A slower-paced retreat in the quiet of Garden Serenity Villa, where the private garden and the freestanding bathtub invite an early night. Calming evening rituals, a restorative spa treatment, and gentle breathing practice help you take home better rest.'),
(N'CR-08', N'Garden Serenity Villa', N'Discover the flavours of Bali in three nights of garden-to-table cooking. Pick herbs and spices with our chef, cook a Balinese lunch together, and end the stay with a private barbecue on the terrace of Garden Serenity Villa.'),
(N'CR-09', N'Private Pool Wellness Villa', N'The signature retreat of Private Pool Wellness Villa, built around its outdoor lounge, private swimming pool, and wellness tea corner. Practise yoga at sunrise beside your pool, eat light and nourishing meals, and leave grounded and renewed.'),
(N'CR-10', N'Private Pool Wellness Villa', N'Inspired by Balinese healing traditions, this three-day journey centres on long, unhurried spa rituals: a traditional massage, a warm herbal body scrub, and a flower bath in the natural-stone soaking tub of Private Pool Wellness Villa.'),
(N'CR-11', N'Private Pool Wellness Villa', N'A five-day lifestyle reset in Private Pool Wellness Villa that combines plant-forward meals, hydration, daily movement, and restorative spa time. Start each morning with a stretch and a swim in your private pool, and let every meal be planned for you.'),
(N'CR-12', N'Oceanfront Wellness Villa', N'The signature retreat of Oceanfront Wellness Villa, shared by up to four guests across its two bedrooms. Wake to panoramic ocean views, swim in your private infinity pool, and let the sea air set the pace from sunrise yoga to a sunset dinner.'),
(N'CR-13', N'Oceanfront Wellness Villa', N'Four days of guided movement, fresh food, and proper recovery in Oceanfront Wellness Villa. Train on your ocean-facing terrace, move through the water of your private infinity pool, and finish with a recovery massage and a steam.'),
(N'CR-14', N'Heritage Garden Residence', N'The signature retreat of Heritage Garden Residence, whose three bedrooms, private garden, and dining area are made for families. Children join age-appropriate activities while parents enjoy a treatment of their own, and every dinner is shared around your own table.'),
(N'CR-15', N'Heritage Garden Residence', N'A wellness journey in Heritage Garden Residence focused on balanced meals, mindful eating, and gentle movement. Cook with our chef at your own dining table, learn simple habits for healthier eating, and enjoy produce picked from our gardens.'),
(N'CR-16', N'The Grand Haven Estate', N'The signature retreat of The Grand Haven Estate, whose four bedrooms, grand living room, and expansive tropical grounds are made for gathering. Your celebration is set up before you arrive, with a private chef dinner, a cake, and a sunset toast beside the large private pool.'),
(N'CR-17', N'The Grand Haven Estate', N'A four-day retreat inspired by Ayurvedic lifestyle traditions, set among the expansive tropical grounds of The Grand Haven Estate. A daily rhythm of warm-oil massage, gentle yoga on the lawn, breathing, and balanced seasonal meals is shaped by a brief lifestyle consultation at the start of your stay.'),
(N'CR-18', N'Presidential Royal Villa', N'The signature journey of Presidential Royal Villa, designed around its private wellness suite, formal dining room, entertainment room, and infinity pool above the sea. Your butler arranges every session around your pace, from sunrise yoga on the terrace to a chef''s table dinner.')
) AS X(code, villa, intro)
  ON r.package_id = (SELECT package_id FROM retreat_package WHERE package_code = X.code)
 AND r.villa_category_id = (SELECT villa_category_id FROM villa_category WHERE category_name = X.villa);
GO

-- Villa benefits are seeded together with villa_category_booking_info (villa_sql14.py)
GO








SET IDENTITY_INSERT package_spa_inclusion ON;
INSERT INTO package_spa_inclusion (package_spa_id, package_id, spa_service_id, quantity, quantity_scope, choice_group)
VALUES
(1, 2, 1, 1, N'PER_GUEST_NIGHT', N'A'),
(2, 2, 5, 1, N'PER_GUEST_NIGHT', N'A'),
(3, 4, 4, 1, N'PER_GUEST_NIGHT', NULL),
(4, 5, 4, 1, N'PER_GUEST_NIGHT', NULL),
(5, 6, 7, 2, N'PER_STAY', NULL),
(6, 7, 1, 1, N'PER_GUEST_STAY', N'A'),
(7, 8, 8, 1, N'PER_GUEST_STAY', NULL),
(8, 9, 9, 1, N'PER_GUEST_STAY', NULL),
(9, 10, 10, 1, N'PER_GUEST_STAY', NULL),
(10, 10, 11, 1, N'PER_GUEST_STAY', NULL),
(11, 11, 1, 2, N'PER_GUEST_STAY', N'A'),
(12, 11, 5, 2, N'PER_GUEST_STAY', N'A'),
(13, 12, 1, 1, N'PER_GUEST_STAY', N'A'),
(14, 12, 5, 1, N'PER_GUEST_STAY', N'A'),
(15, 13, 1, 1, N'PER_GUEST_STAY', N'A'),
(16, 14, 1, 1, N'PER_GUEST_STAY', N'A'),
(17, 14, 5, 1, N'PER_GUEST_STAY', N'A'),
(18, 15, 9, 1, N'PER_GUEST_STAY', NULL),
(19, 16, 1, 2, N'PER_STAY', N'A'),
(20, 16, 5, 2, N'PER_STAY', N'A'),
(21, 17, 1, 2, N'PER_GUEST_STAY', N'A'),
(22, 18, 1, 2, N'PER_GUEST_STAY', N'A'),
(23, 18, 5, 2, N'PER_GUEST_STAY', N'A'),
(24, 2, 7, 1, N'PER_GUEST_NIGHT', N'A'),
(25, 2, 11, 1, N'PER_GUEST_NIGHT', N'A'),
(26, 7, 5, 1, N'PER_GUEST_STAY', N'A'),
(27, 7, 7, 1, N'PER_GUEST_STAY', N'A'),
(28, 7, 11, 1, N'PER_GUEST_STAY', N'A'),
(29, 11, 7, 2, N'PER_GUEST_STAY', N'A'),
(30, 11, 11, 2, N'PER_GUEST_STAY', N'A'),
(31, 12, 7, 1, N'PER_GUEST_STAY', N'A'),
(32, 12, 11, 1, N'PER_GUEST_STAY', N'A'),
(33, 13, 7, 1, N'PER_GUEST_STAY', N'A'),
(34, 14, 7, 1, N'PER_GUEST_STAY', N'A'),
(35, 14, 11, 1, N'PER_GUEST_STAY', N'A'),
(36, 16, 7, 2, N'PER_STAY', N'A'),
(37, 16, 11, 2, N'PER_STAY', N'A'),
(38, 17, 7, 2, N'PER_GUEST_STAY', N'A'),
(39, 18, 7, 2, N'PER_GUEST_STAY', N'A'),
(40, 18, 11, 2, N'PER_GUEST_STAY', N'A');
SET IDENTITY_INSERT package_spa_inclusion OFF;
-- included_spa_sessions = số buổi tham chiếu: 1 khách ở đúng số đêm của gói (hạn mức thật = package_spa_inclusion x khách x đêm,
-- PackageCredits). Chỉ còn dùng làm số cố định cho gói không có dòng package_spa_inclusion.
UPDATE retreat_package SET included_spa_sessions = CASE package_id
    WHEN 2 THEN 1 WHEN 4 THEN 1 WHEN 5 THEN 3 WHEN 6 THEN 2 WHEN 7 THEN 1 WHEN 8 THEN 1 WHEN 9 THEN 1
    WHEN 10 THEN 2 WHEN 11 THEN 2 WHEN 12 THEN 1 WHEN 13 THEN 1 WHEN 14 THEN 1 WHEN 15 THEN 1
    WHEN 16 THEN 2 WHEN 17 THEN 2 WHEN 18 THEN 2 ELSE included_spa_sessions END;
GO

-- [S14] M3 — mọi dịch vụ spa 60 phút đều dùng được credit của gói (trước đây Couples Massage và Balinese Body Scrub
--       không có dòng package_spa_inclusion nên khách phải trả tiền). Cùng nhóm 'A' = phương án thay thế của nhau:
--       đặt dịch vụ nào cũng trừ 1 buổi trong cùng hạn mức (PackageCredits). Couples Massage là buổi theo từng người
--       (mỗi khách một buổi, cùng giờ, cùng villa) nên 2 khách = 2 credit. Idempotent: chạy lại không tạo dòng trùng.
--       DB mới đã có các dòng này từ phần seed phía trên (khối này không làm gì).
UPDATE dbo.package_spa_inclusion SET choice_group = N'A'
WHERE choice_group IS NULL AND spa_service_id = 1 AND package_id IN (7, 13, 17);
GO
INSERT INTO dbo.package_spa_inclusion (package_id, spa_service_id, quantity, quantity_scope, choice_group)
SELECT v.package_id, v.spa_service_id, v.quantity, v.quantity_scope, N'A'
FROM (VALUES (2,7,1,N'PER_GUEST_NIGHT'),(2,11,1,N'PER_GUEST_NIGHT'),(7,5,1,N'PER_GUEST_STAY'),(7,7,1,N'PER_GUEST_STAY'),(7,11,1,N'PER_GUEST_STAY'),(11,7,2,N'PER_GUEST_STAY'),(11,11,2,N'PER_GUEST_STAY'),(12,7,1,N'PER_GUEST_STAY'),(12,11,1,N'PER_GUEST_STAY'),(13,7,1,N'PER_GUEST_STAY'),(14,7,1,N'PER_GUEST_STAY'),(14,11,1,N'PER_GUEST_STAY'),(16,7,2,N'PER_STAY'),(16,11,2,N'PER_STAY'),(17,7,2,N'PER_GUEST_STAY'),(18,7,2,N'PER_GUEST_STAY'),(18,11,2,N'PER_GUEST_STAY')) AS v(package_id, spa_service_id, quantity, quantity_scope)
WHERE EXISTS (SELECT 1 FROM dbo.retreat_package p WHERE p.package_id = v.package_id)
  AND NOT EXISTS (SELECT 1 FROM dbo.package_spa_inclusion x
                  WHERE x.package_id = v.package_id AND x.spa_service_id = v.spa_service_id);
GO

-- [S15] M3 — số khách được hưởng quyền lợi spa theo khách theo đêm của gói (FS-02, FS-04, FS-05): mô tả gói ghi
--       "2 khách (4 khách ở Presidential Royal Villa)". PackageCredits chỉ nhân dòng PER_GUEST_NIGHT với số khách này
--       (nhỏ hơn giữa số khách đặt phòng và số khách được hưởng). Phạm vi PER_GUEST_STAY / PER_STAY không đổi.
--       Villa chưa có dòng trong bảng được tính 2 khách. Idempotent: chạy lại không tạo dòng trùng.
IF OBJECT_ID(N'dbo.spa_villa_guest_allowance', N'U') IS NULL
    CREATE TABLE dbo.spa_villa_guest_allowance (
        villa_category_id INT NOT NULL PRIMARY KEY,
        covered_guests INT NOT NULL,
        CONSTRAINT CK_spa_villa_guest_allowance CHECK (covered_guests > 0),
        CONSTRAINT FK_spa_villa_guest_allowance_category
            FOREIGN KEY (villa_category_id) REFERENCES dbo.villa_category(villa_category_id)
    );
GO
INSERT INTO dbo.spa_villa_guest_allowance (villa_category_id, covered_guests)
SELECT c.villa_category_id, CASE WHEN c.category_name = N'Presidential Royal Villa' THEN 4 ELSE 2 END
FROM dbo.villa_category c
WHERE NOT EXISTS (SELECT 1 FROM dbo.spa_villa_guest_allowance a WHERE a.villa_category_id = c.villa_category_id);
GO

-- [S16] M3 — số khách tối đa được tính credit của từng gói (package_spa_inclusion.max_guests, NULL = không giới hạn).
--       CR-15, CR-17, CR-18 chỉ hứa trải nghiệm cho "tối đa 4 khách" nhưng villa của gói chứa 6, 8, 10 khách:
--       hạn mức = số buổi mỗi khách x min(số khách, max_guests), vẫn dùng chung cho cả phòng (PackageCredits).
--       Idempotent: chạy lại không đổi kết quả.
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'max_guests') IS NULL
    ALTER TABLE dbo.package_spa_inclusion ADD max_guests INT NULL
        CONSTRAINT CK_package_spa_max_guests CHECK (max_guests IS NULL OR max_guests > 0);
GO
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'max_guests') IS NOT NULL
    EXEC sp_executesql N'UPDATE dbo.package_spa_inclusion SET max_guests = 4 WHERE package_id IN (15, 17, 18) AND (max_guests IS NULL OR max_guests <> 4);';
GO

-- 4. Booking thông thường do người dùng tạo khi chạy project
--    (đặt phòng -> thanh toán -> check-in -> dịch vụ -> check-out).
--    Không còn ngoại lệ: file không seed booking / folio / spa_session / đơn F&B nào.

-- 5b. Therapist Schedule (Module 3 - ca lam cua therapist)
-- Cap nhat 2026-10-13: spa mo cua 09:00 - 22:00 moi ngay (truoc do 08:00), 3 ca goi nhau 30 phut:
--   Ca 1 09:00-13:30 | Ca 2 13:00-17:30 | Ca 3 17:00-22:00   (khop spa.openTime / spa.closeTime trong web.xml)
-- 12 therapist (Sương, Mai, Linh + 9 nguoi bo sung), moi ca 4 nguoi. Moi therapist lam 1 ca/ngay, xoay vong theo
-- ngay (ca 1 -> ca 2 -> ca 3 -> ca 1): hom nay lam ca sang thi mai lam ca chieu, ngay kia ca toi.
-- Ca cua therapist thu idx (xep theo account_id) vao ngay D = (idx + so ngay tu 02/10) mod 3.
-- Moc 2026-10-02: Sương lam ca 1 ngay 02/10 va ca 2 ngay 03/10 (khop 2 buoi spa mau o tren).
-- Pham vi: tu 2026-10-01 den ngay muon hon giua (ngay chay script + 60 ngay) va ngay tra phong xa nhat
-- trong booking (de luon co ca lam trong suot thoi gian luu tru). So therapist nen la boi so cua 3 de cac ca deu nhau.
DECLARE @schedule_end DATE = DATEADD(DAY, 60, CAST(SYSDATETIME() AS DATE));
IF (SELECT MAX(check_out_date) FROM booking) > @schedule_end
    SET @schedule_end = (SELECT MAX(check_out_date) FROM booking);
;WITH therapist AS (
    SELECT a.account_id, ROW_NUMBER() OVER (ORDER BY a.account_id) - 1 AS idx
    FROM account a
    WHERE a.account_type = N'Staff' AND a.is_active = 1
      AND EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id
                  WHERE ar.account_id = a.account_id AND r.role_name = N'Spa Therapist')
),
shift AS (
    SELECT shift_no, start_min, end_min
    FROM (VALUES (0, 540, 810), (1, 780, 1050), (2, 1020, 1320)) AS v (shift_no, start_min, end_min)
),
day_list AS (
    SELECT TOP (DATEDIFF(DAY, '2026-10-01', @schedule_end) + 1)
           DATEADD(DAY, ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) - 1, CAST('2026-10-01' AS DATE)) AS work_date
    FROM sys.all_objects AS o1 CROSS JOIN sys.all_objects AS o2
)
INSERT INTO therapist_schedule (therapist_account_id, work_date, start_time, end_time, is_available)
SELECT t.account_id,
       d.work_date,
       DATEADD(MINUTE, s.start_min, CAST(d.work_date AS DATETIME2)),
       DATEADD(MINUTE, s.end_min,   CAST(d.work_date AS DATETIME2)),
       1
FROM day_list d
CROSS JOIN therapist t
JOIN shift s ON s.shift_no = ((t.idx + DATEDIFF(DAY, '2026-10-02', d.work_date)) % 3 + 3) % 3;
GO

-- 6. Menu Items & F&B Orders
SET IDENTITY_INSERT menu_item ON;
INSERT INTO menu_item
(menu_item_id, item_name, description, category, meal_type, price, allergens, dietary_tags, is_available)
VALUES
(1, N'Avocado & Quinoa Zen Salad', N'Salad hạt diêm mạch, bơ tươi và sốt chanh leo', N'Salad', N'Lunch', 566852.00, N'None', N'Vegan, Gluten-Free', 1),
(2, N'Grilled Organic Salmon with Asparagus', N'Cá hồi hữu cơ áp chảo măng tây nướng', N'Main', N'Dinner', 979108.00, N'Fish', N'Gluten-Free', 1),
(3, N'Cold-Pressed Green Detox Juice', N'Nước ép cần tây, táo xanh và dưa chuột ép chậm', N'Beverage', N'Breakfast', 309192.00, N'None', N'Vegan, Detox', 1),
(4, N'Peanut Butter Energy Bowl', N'Bát yến mạch bơ đậu phộng chuối (Cảnh báo dị ứng)', N'Dessert', N'Breakfast', 386490.00, N'Peanut', N'Vegetarian', 1);
-- Thực đơn M4 (Dietary F&B): bữa sáng 101-104, bữa trưa 111-115 & 201-216, bữa tối 121-125 & 221-235, gọi thêm 131-140.
INSERT INTO menu_item
(menu_item_id, item_name, description, category, meal_type, price, allergens, dietary_tags, is_available)
VALUES
(101, N'Coconut chia & tropical fruit', N'Coconut milk · chia seeds · mango · papaya', N'Breakfast', N'Breakfast',  231894.00, N'Coconut, Seeds',     N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(102, N'Garden eggs on sourdough',      N'Poached eggs · sourdough · avocado · garden herbs', N'Breakfast', N'Breakfast', 283426.00, N'Egg, Wheat', N'Vegetarian', 1),
(103, N'Banana & oat pancakes',         N'Oat pancakes · banana · cultured yoghurt · honey', N'Breakfast', N'Breakfast', 257660.00, N'Wheat, Milk, Egg', N'Vegetarian', 1),
(104, N'Smoked fish kedgeree',          N'Spiced rice · smoked fish · soft egg', N'Breakfast', N'Breakfast', 360724.00, N'Fish, Egg', N'', 1),
(111, N'Charred pumpkin bowl',          N'Tamarind · garden leaves · toasted seeds', N'Garden', N'Lunch', 412256.00, N'Seeds, Sesame', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(112, N'Garden tasting plate',          N'Seasonal vegetables · herb oil · cashew cream', N'Garden', N'Lunch', 386490.00, N'Tree Nut', N'Vegan, Vegetarian', 1),
(113, N'Prawn green curry',             N'Tiger prawns · green curry · jasmine rice', N'Reef & fire', N'Lunch', 566852.00, N'Shellfish, Coconut', N'Gluten-Free', 1),
(114, N'Reef fish tacos',               N'Line-caught fish · lime slaw · corn tortilla', N'Reef & fire', N'Lunch', 515320.00, N'Fish, Wheat', N'', 1),
(115, N'Satay tofu skewers',            N'Grilled tofu · peanut satay', N'Garden', N'Lunch', 360724.00, N'Peanut, Soy', N'Vegan, Vegetarian', 1),
(121, N'Line-caught fish',              N'Green mango · coastal herbs · coconut broth', N'Reef & fire', N'Dinner', 979108.00, N'Fish, Coconut', N'Dairy-Free, Gluten-Free', 1),
(122, N'Pumpkin over flame',            N'Tamarind glaze · pumpkin seed · sesame', N'Garden', N'Dinner', 721448.00, N'Seeds, Sesame', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(123, N'Hearth-roasted chicken',        N'Ginger · lemongrass · soy glaze', N'Reef & fire', N'Dinner', 876044.00, N'Soy, Wheat', N'Dairy-Free', 1),
(124, N'Warm mushroom tart',            N'Roasted mushrooms · cultured cream · herbs', N'Garden', N'Dinner', 618384.00, N'Wheat, Milk, Egg', N'Vegetarian', 1),
(125, N'Grilled lobster tail',          N'Garlic butter · charred lime', N'Reef & fire', N'Dinner', 1185236.00, N'Shellfish, Milk', N'Gluten-Free', 0),
(131, N'Lime leaf cooler',              N'Lime · mint · lime leaf · soda · 250 ml', N'Beverages', N'A-la-carte', 257660.00, N'None', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(132, N'Pineapple & ginger',            N'Pineapple · ginger · sparkling water · 250 ml', N'Beverages', N'A-la-carte', 257660.00, N'None', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(133, N'Tea or coffee',                 N'Black tea, herbal infusion or espresso', N'Beverages', N'A-la-carte', 128830.00, N'None', N'Vegan, Vegetarian', 1),
(134, N'Coconut rice',                  N'Steamed rice · coconut milk · crisp shallot', N'Sides', N'A-la-carte', 231894.00, N'Coconut', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(135, N'Wood-fired greens',             N'Seasonal leaves · garlic · toasted sesame', N'Sides', N'A-la-carte', 257660.00, N'Garlic, Sesame', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(136, N'Warm flatbread',                N'Hearth-baked bread · whipped herb butter', N'Sides', N'A-la-carte', 206128.00, N'Wheat, Milk, Yeast', N'Vegetarian', 1),
(137, N'Charred cucumber',              N'Coconut curd · lime leaf · toasted sesame', N'Garden', N'A-la-carte', 463788.00, N'Coconut, Sesame', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(138, N'Green papaya & garden leaves',  N'Green mango · lime dressing · crushed peanuts', N'Garden', N'A-la-carte', 515320.00, N'Peanut', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(139, N'Grilled prawn skewers',         N'Tiger prawns · chilli lime · herbs', N'Reef & fire', N'A-la-carte', 463788.00, N'Shellfish', N'Gluten-Free', 1),
(140, N'Cacao & banana',                N'Dark cacao crémeux · roasted banana · sea salt', N'Sweet', N'A-la-carte', 412256.00, N'Milk, Egg', N'Vegetarian, Gluten-Free', 1),
(201, N'Braised chicken with ginger', N'Chicken · young ginger · caramelised fish sauce', N'Reef & fire', N'Lunch', 463788.00, N'Fish', N'Dairy-Free, Gluten-Free', 1),
(202, N'Stir-fried squid with celery and ginger', N'Squid · celery · ginger · garlic', N'Reef & fire', N'Lunch', 515320.00, N'Shellfish, Celery, Garlic', N'Dairy-Free', 1),
(203, N'Braised sea bass in clay pot', N'Sea bass · black pepper · fish sauce · clay pot', N'Reef & fire', N'Lunch', 618384.00, N'Fish', N'Dairy-Free, Gluten-Free', 1),
(204, N'Stir-fried beef with green pepper', N'Beef · green bell pepper · onion · soy', N'Reef & fire', N'Lunch', 566852.00, N'Soy, Wheat', N'Dairy-Free', 1),
(205, N'Braised pork in clay pot', N'Pork · egg · coconut water · fish sauce', N'Reef & fire', N'Lunch', 489554.00, N'Fish, Egg, Coconut', N'Dairy-Free, Gluten-Free', 1),
(206, N'Stir-fried shrimp in sweet and sour sauce', N'Shrimp · pineapple · tomato · sweet and sour sauce', N'Reef & fire', N'Lunch', 618384.00, N'Shellfish', N'Dairy-Free', 1),
(207, N'Crispy fried sea bass with tamarind sauce', N'Sea bass · tamarind · crispy batter', N'Reef & fire', N'Lunch', 644150.00, N'Fish, Wheat', N'Dairy-Free', 1),
(208, N'Stir-fried beef with onion and celery', N'Beef · onion · celery · oyster sauce', N'Reef & fire', N'Lunch', 566852.00, N'Celery, Shellfish, Soy', N'Dairy-Free', 1),
(209, N'Slow cooked Australian beef', N'Australian beef · potatoes · vegetables · pepper sauce', N'Reef & fire', N'Lunch', 876044.00, N'Milk', N'Gluten-Free', 1),
(210, N'Slow cooked duck leg', N'Duck leg · fried noodles · mushroom sauce', N'Reef & fire', N'Lunch', 824512.00, N'Wheat, Egg, Milk', N'', 1),
(211, N'Grilled chicken breast with mushroom sauce', N'Chicken breast · potato · vegetables · mushroom sauce', N'Reef & fire', N'Lunch', 669916.00, N'Milk', N'Gluten-Free', 1),
(212, N'Soft tofu with Sichuan sauce', N'Silken tofu · Sichuan pepper · chilli · soy', N'Garden', N'Lunch', 412256.00, N'Soy, Wheat', N'Vegan, Vegetarian, Dairy-Free', 1),
(213, N'Eggplant stuffed with mixed mushrooms', N'Eggplant · mixed mushrooms · pepper sauce', N'Garden', N'Lunch', 438022.00, N'Soy', N'Vegan, Vegetarian, Dairy-Free', 1),
(214, N'Stir-fried rice noodles with green beans', N'Rice noodles · green beans · carrot · soy', N'Garden', N'Lunch', 386490.00, N'Soy, Wheat', N'Vegan, Vegetarian, Dairy-Free', 1),
(215, N'Wok fried tofu with tomato sauce', N'Tofu · tomato · spring onion', N'Garden', N'Lunch', 360724.00, N'Soy', N'Vegan, Vegetarian, Dairy-Free, Gluten-Free', 1),
(216, N'Italian vegetable lasagna', N'Pasta sheets · vegetables · tomato sauce · cheese', N'Garden', N'Lunch', 515320.00, N'Wheat, Milk, Egg', N'Vegetarian', 1),
(221, N'Braised chicken with mushroom', N'Chicken · shiitake mushroom · fish sauce', N'Reef & fire', N'Dinner', 515320.00, N'Fish, Soy', N'Dairy-Free', 1),
(222, N'Steamed squid with ginger', N'Squid · ginger · spring onion', N'Reef & fire', N'Dinner', 566852.00, N'Shellfish', N'Dairy-Free, Gluten-Free', 1),
(223, N'Fish sauce glazed pork belly', N'Pork belly · caramelised fish sauce · black pepper', N'Reef & fire', N'Dinner', 541086.00, N'Fish', N'Dairy-Free, Gluten-Free', 1),
(224, N'Crispy fried fish in sweet and sour sauce', N'Fish fillet · crispy batter · sweet and sour sauce', N'Reef & fire', N'Dinner', 618384.00, N'Fish, Wheat', N'Dairy-Free', 1),
(225, N'Sauteed diced beef', N'Diced beef · garlic · onion · black pepper', N'Reef & fire', N'Dinner', 721448.00, N'Soy, Garlic', N'Dairy-Free', 1),
(226, N'Stir-fried squid with sweet and sour sauce', N'Squid · pineapple · bell pepper · sweet and sour sauce', N'Reef & fire', N'Dinner', 566852.00, N'Shellfish', N'Dairy-Free', 1),
(227, N'Pan-seared sea bass with lemon butter', N'Sea bass · baby carrot · lemon butter sauce', N'Reef & fire', N'Dinner', 927576.00, N'Fish, Milk', N'Gluten-Free', 1),
(228, N'Grilled beef rib eye', N'Rib eye · pumpkin purée · vegetables · green pepper sauce', N'Reef & fire', N'Dinner', 1133704.00, N'Milk', N'Gluten-Free', 1),
(229, N'Pan-seared salmon with lemon butter', N'Salmon · baby carrot · lemon butter sauce', N'Reef & fire', N'Dinner', 979108.00, N'Fish, Milk', N'Gluten-Free', 1),
(230, N'Grilled lamb rack', N'Lamb rack · pumpkin purée · vegetables · green pepper sauce', N'Reef & fire', N'Dinner', 1185236.00, N'Milk', N'Gluten-Free', 1),
(231, N'Vegetable risotto', N'Arborio rice · seasonal vegetables · parmesan', N'Garden', N'Dinner', 566852.00, N'Milk', N'Vegetarian, Gluten-Free', 1),
(232, N'Vegetarian curry with bread', N'Vegetables · tofu · coconut curry · bread', N'Garden', N'Dinner', 463788.00, N'Coconut, Soy, Wheat', N'Vegan, Vegetarian, Dairy-Free', 1),
(233, N'Grilled eggplant with soy sauce', N'Eggplant · soy sauce · spring onion', N'Garden', N'Dinner', 386490.00, N'Soy, Wheat', N'Vegan, Vegetarian, Dairy-Free', 1),
(234, N'Braised tofu with soy sauce', N'Tofu · soy sauce · shiitake', N'Garden', N'Dinner', 386490.00, N'Soy, Wheat', N'Vegan, Vegetarian, Dairy-Free', 1),
(235, N'Wok-fried mixed mushrooms', N'Mixed mushrooms · garlic · soy', N'Garden', N'Dinner', 438022.00, N'Soy, Garlic', N'Vegan, Vegetarian, Dairy-Free', 1);
SET IDENTITY_INSERT menu_item OFF;
GO

-- 7. Module 6: Minibar & Laundry
-- Danh mục mặt hàng UC28 / AF28-1: 20 món Minibar & Amenities cao cấp cho khu nghỉ dưỡng The Grand Haven
INSERT INTO ancillary_item (item_code, item_name, item_category, unit_label, unit_price, default_par_qty, display_order)
VALUES 
    (N'MB-COCONUT-WATER',  N'Artisan Coconut Water',                 N'MINIBAR', N'bottle', 128830.00,  4, 10),
    (N'MB-MINERAL-WATER',  N'San Pellegrino Sparkling Water 500ml',  N'MINIBAR', N'bottle', 154596.00,  4, 20),
    (N'MB-HEINEKEN-BEER',  N'Heineken Silver Draught Beer',          N'MINIBAR', N'can',    180362.00,  4, 30),
    (N'MB-CRAFT-IPA',      N'Phu Quoc Local Craft IPA 330ml',        N'MINIBAR', N'bottle', 231894.00,  2, 40),
    (N'MB-MOET-CHAMPAGNE', N'Moët & Chandon Brut Imperial 200ml',    N'MINIBAR', N'bottle', 1236768.00, 1, 50),
    (N'MB-RED-WINE',       N'Chateau Bordeaux Rouge 375ml',          N'MINIBAR', N'bottle', 901810.00, 1, 60),
    (N'MB-WHITE-WINE',     N'Sauvignon Blanc Marlborough 375ml',     N'MINIBAR', N'bottle', 824512.00, 1, 70),
    (N'MB-ORANGE-JUICE',   N'Cold-Pressed Fresh Orange Juice',       N'MINIBAR', N'bottle', 167479.00,  2, 80),
    (N'MB-ARTISAN-SNACK',  N'Gourmet Roasted Macadamia & Nuts',      N'MINIBAR', N'pack',   206128.00,  2, 90),
    (N'MB-DARK-CHOCOLATE', N'Grand Haven Artisan Dark Chocolate',    N'MINIBAR', N'box',    257660.00, 2, 100),
    (N'MB-DETOX-TEA',      N'Organic Hibiscus Detox Herbal Tea',     N'MINIBAR', N'can',    115947.00,  2, 110),
    (N'MB-ENERGY-DRINK',   N'Red Bull Energy Drink 250ml',           N'MINIBAR', N'can',    128830.00,  2, 120),
    (N'AM-AROMA-OIL',      N'Lemongrass & Lavender Essential Oil',   N'AMENITY', N'bottle', 386490.00, 1, 10),
    (N'AM-SILK-ROBE',      N'The Grand Haven Premium Silk Bathrobe', N'AMENITY', N'piece',  901810.00, 2, 20),
    (N'AM-BAMBOO-DENTAL',  N'Organic Bamboo Toothbrush & Paste Set', N'AMENITY', N'set',    103064.00,  4, 30),
    (N'AM-SHAVING-KIT',    N'Luxury Wooden Shaving Razor & Foam Set',N'AMENITY', N'set',    154596.00,  2, 40),
    (N'AM-BATH-SALT',      N'Mineral Himalayan Dead Sea Bath Salt',  N'AMENITY', N'jar',    309192.00, 1, 50),
    (N'AM-BEACH-BAG',      N'Handwoven Eco Linen Beach Tote Bag',    N'AMENITY', N'piece',  644150.00, 1, 60),
    (N'AM-GOOSE-PILLOW',   N'Extra Hypoallergenic Goose Pillow',     N'AMENITY', N'piece',  463788.00, 2, 70),
    (N'AM-BODY-SCRUB',     N'Organic Coffee & Coconut Body Scrub',   N'AMENITY', N'jar',    412256.00, 1, 80);
GO

-- Seed biểu giá giặt ủi resort (hỗ trợ cả tên hiển thị và mã chuẩn enum)
INSERT INTO laundry_pricing (service_type, turnaround, unit_price)
VALUES 
    (N'Wash & Fold', N'Standard', 128830.00),
    (N'Wash & Fold', N'Express', 193245.00),
    (N'Dry Cleaning', N'Standard', 257660.00),
    (N'Dry Cleaning', N'Express', 386490.00),
    (N'Express Eco-Steam', N'Standard', 206128.00),
    (N'Express Eco-Steam', N'Express', 309192.00),
    (N'WASH_AND_FOLD', N'STANDARD', 128830.00),
    (N'WASH_AND_FOLD', N'EXPRESS', 193245.00),
    (N'DRY_CLEANING', N'STANDARD', 257660.00),
    (N'DRY_CLEANING', N'EXPRESS', 386490.00),
    (N'EXPRESS_ECO_STEAM', N'STANDARD', 206128.00),
    (N'EXPRESS_ECO_STEAM', N'EXPRESS', 309192.00);
GO

-- ============================================================
-- VERIFICATION QUERY
-- ============================================================

SELECT TABLE_NAME, TABLE_TYPE
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO

-- Validate table count and essential parent/child sample data before success message.
IF (SELECT COUNT(*) FROM sys.tables WHERE is_ms_shipped = 0) <> 47
    THROW 51001, 'Validation failed: expected 47 tables.', 1;
IF (SELECT COUNT(*) FROM dbo.retreat_package) <> 18
    THROW 51002, 'Validation failed: expected 18 packages.', 1;
IF (SELECT COUNT(*) FROM dbo.package_villa_rate) <> 43
    THROW 51054, 'Validation failed: expected 43 package rates.', 1;
IF EXISTS (SELECT 1 FROM dbo.package_villa_rate r JOIN dbo.retreat_package p ON p.package_id = r.package_id
           JOIN dbo.villa_category v ON v.villa_category_id = r.villa_category_id
           WHERE p.is_base_package = 0 AND p.is_per_stay = 0 AND r.net_price <= v.base_price_per_night)
    THROW 51055, 'Validation failed: every package rate must be above the Bed and Breakfast base.', 1;
IF (SELECT COUNT(*) FROM dbo.retreat_package WHERE is_base_package = 1) <> 1
    THROW 51053, 'Validation failed: expected one base Bed and Breakfast package.', 1;
IF EXISTS (SELECT 1 FROM dbo.booking) OR EXISTS (SELECT 1 FROM dbo.room_booking)
   OR EXISTS (SELECT 1 FROM dbo.folio) OR EXISTS (SELECT 1 FROM dbo.payment)
    THROW 51003, 'Validation failed: booking data must be created at runtime, none may be seeded.', 1;
IF (SELECT COUNT(*) FROM dbo.villa_category) <> 6
    THROW 51009, 'Validation failed: villa_category seed data.', 1;
IF (SELECT COUNT(*) FROM dbo.villa_category_booking_info) <> 6
    THROW 51051, 'Validation failed: expected 6 villa booking infos.', 1;
IF (SELECT COUNT(*) FROM dbo.pricing_rule WHERE is_active = 1) <> 2
    THROW 51052, 'Validation failed: expected tax and service charge rules.', 1;
IF (SELECT COUNT(*) FROM dbo.villa_category_image) <> 90
    THROW 51012, 'Validation failed: each villa category needs 3 highlight + 12 gallery images.', 1;
IF (SELECT COUNT(*) FROM dbo.villa) <> 80
    THROW 51010, 'Validation failed: villa inventory must hold 80 villas.', 1;
IF EXISTS (
    SELECT 1 FROM dbo.villa_category vc
    WHERE (SELECT COUNT(*) FROM dbo.villa v WHERE v.villa_category_id = vc.villa_category_id)
          <> CASE vc.villa_category_id WHEN 1 THEN 20 WHEN 2 THEN 20 WHEN 3 THEN 15
                                       WHEN 4 THEN 10 WHEN 5 THEN 10 ELSE 5 END
)
    THROW 51011, 'Validation failed: villas per category do not match the villa inventory.', 1;
-- Thanh toán lúc booking: tổng các khoản Completed không được vượt tổng tiền của booking.
IF EXISTS (
    SELECT 1
    FROM booking b
    JOIN (SELECT booking_id, SUM(amount) AS paid
          FROM booking_payment WHERE payment_status = N'Completed' GROUP BY booking_id) p
      ON p.booking_id = b.booking_id
    WHERE p.paid > b.total_cost
)
    THROW 51060, 'Validation failed: a booking has been paid more than its total.', 1;
-- Villa vật lý chỉ được gán lúc check-in: không room_booking Reserved nào được có villa.
IF EXISTS (SELECT 1 FROM room_booking WHERE status = N'Reserved' AND villa_id IS NOT NULL)
    THROW 51061, 'Validation failed: a reserved room_booking already has a villa assigned.', 1;
PRINT N'TheGrandHaven: 47 tables created, master data seeded, no booking data (created at runtime).';
GO
UPDATE account SET password_hash = 'Staff@123' WHERE email <> N'system@thegrandhaven.local';

-- ============================================================
-- SYNC BLOCK: Đảm bảo role Maintenance Staff và tài khoản david@staff.com
-- (Idempotent: bỏ qua nếu role / tài khoản đã được seed ở trên)
-- ============================================================
USE [TheGrandHaven];
GO

IF NOT EXISTS (SELECT 1 FROM dbo.role WHERE LOWER(role_name) IN (N'maintenance staff', N'maintenance'))
BEGIN
    INSERT INTO dbo.role (role_name, description, permissions)
    VALUES (N'Maintenance Staff', N'Facility & Equipment Maintenance Staff', N'MAINTENANCE_OPERATIONS');
END;
GO

DECLARE @MaintRoleId INT;
SELECT TOP 1 @MaintRoleId = role_id FROM dbo.role WHERE LOWER(role_name) IN (N'maintenance staff', N'maintenance');

IF NOT EXISTS (SELECT 1 FROM dbo.account WHERE LOWER(email) = 'david@staff.com')
BEGIN
    INSERT INTO dbo.account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at)
    VALUES (N'Đức Maintenance', N'david@staff.com', N'$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m', N'0931112231', N'Staff', 1, 1, SYSDATETIME());
    
    DECLARE @NewAccId INT = SCOPE_IDENTITY();
    IF @NewAccId IS NOT NULL AND @MaintRoleId IS NOT NULL
    BEGIN
        INSERT INTO dbo.account_role (account_id, role_id) VALUES (@NewAccId, @MaintRoleId);
    END;
END
ELSE IF @MaintRoleId IS NOT NULL
BEGIN
    DECLARE @ExistingAccId INT;
    SELECT TOP 1 @ExistingAccId = account_id FROM dbo.account WHERE LOWER(email) = 'david@staff.com';
    IF @ExistingAccId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.account_role WHERE account_id = @ExistingAccId AND role_id = @MaintRoleId)
    BEGIN
        DELETE FROM dbo.account_role WHERE account_id = @ExistingAccId;
        INSERT INTO dbo.account_role (account_id, role_id) VALUES (@ExistingAccId, @MaintRoleId);
    END;
END;
GO

-- SYNC: Role F&B Staff và tài khoản nina@staff.com (M4)
IF NOT EXISTS (SELECT 1 FROM dbo.role WHERE LOWER(role_name) IN (N'f&b staff', N'fnb staff'))
BEGIN
    INSERT INTO dbo.role (role_name, description, permissions)
    VALUES (N'F&B Staff', N'F&B Service Staff - mang món tới villa (không xem dị ứng / chế độ ăn)', N'FNB_DELIVERY');
END;
GO

DECLARE @FnbRoleId INT;
SELECT TOP 1 @FnbRoleId = role_id FROM dbo.role WHERE LOWER(role_name) IN (N'f&b staff', N'fnb staff');

IF NOT EXISTS (SELECT 1 FROM dbo.account WHERE LOWER(email) = 'nina@staff.com')
BEGIN
    INSERT INTO dbo.account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at)
    SELECT N'Ngân F&B Staff', N'nina@staff.com', password_hash, N'0907000444', N'Staff', 1, 1, SYSDATETIME()
    FROM dbo.account WHERE LOWER(email) = 'marco@staff.com';

    DECLARE @NewNinaId INT = SCOPE_IDENTITY();
    IF @NewNinaId IS NOT NULL AND @FnbRoleId IS NOT NULL
    BEGIN
        INSERT INTO dbo.account_role (account_id, role_id) VALUES (@NewNinaId, @FnbRoleId);
    END;
END
ELSE IF @FnbRoleId IS NOT NULL
BEGIN
    DECLARE @ExistingNinaId INT;
    SELECT TOP 1 @ExistingNinaId = account_id FROM dbo.account WHERE LOWER(email) = 'nina@staff.com';
    IF @ExistingNinaId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.account_role WHERE account_id = @ExistingNinaId AND role_id = @FnbRoleId)
    BEGIN
        INSERT INTO dbo.account_role (account_id, role_id) VALUES (@ExistingNinaId, @FnbRoleId);
    END;
END;
GO

-- SYNC [M4-RET]: M4 v1.6 — trạng thái 'Returned' (khách trả lại món sau khi F&B Staff đã mang tới villa) cho
--   daily_meal_order và extra_fb_order. Đã có trong CREATE TABLE ở trên; khối này cho database tạo từ schema cũ.
--   Idempotent, KHÔNG xoá dữ liệu: chỉ thay CHECK khi định nghĩa hiện tại chưa có 'Returned'.
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = N'CK_daily_meal_status' AND parent_object_id = OBJECT_ID(N'dbo.daily_meal_order')
                 AND definition LIKE N'%Returned%')
BEGIN
    IF EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = N'CK_daily_meal_status' AND parent_object_id = OBJECT_ID(N'dbo.daily_meal_order'))
        ALTER TABLE dbo.daily_meal_order DROP CONSTRAINT CK_daily_meal_status;
    ALTER TABLE dbo.daily_meal_order ADD CONSTRAINT CK_daily_meal_status CHECK (
        order_status IN (N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered', N'Cancelled', N'Returned'));
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = N'CK_extra_fb_status' AND parent_object_id = OBJECT_ID(N'dbo.extra_fb_order')
                 AND definition LIKE N'%Returned%')
BEGIN
    IF EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = N'CK_extra_fb_status' AND parent_object_id = OBJECT_ID(N'dbo.extra_fb_order'))
        ALTER TABLE dbo.extra_fb_order DROP CONSTRAINT CK_extra_fb_status;
    ALTER TABLE dbo.extra_fb_order ADD CONSTRAINT CK_extra_fb_status CHECK (
        order_status IN (N'Pending Payment', N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered',
                         N'Cancelled', N'Returned'));
END;
GO

-- SYNC [S16]: Cột max_guests cho package_spa_inclusion
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'max_guests') IS NULL
BEGIN
    ALTER TABLE dbo.package_spa_inclusion ADD max_guests INT NULL
        CONSTRAINT CK_package_spa_max_guests CHECK (max_guests IS NULL OR max_guests > 0);
END;
GO
IF COL_LENGTH(N'dbo.package_spa_inclusion', N'max_guests') IS NOT NULL
BEGIN
    EXEC sp_executesql N'UPDATE dbo.package_spa_inclusion SET max_guests = 4 WHERE package_id IN (15, 17, 18) AND (max_guests IS NULL OR max_guests <> 4);';
END;
GO

-- SYNC [S17]: M2 — booking_status thêm 'No-Show' (UC08): booking 'Confirmed' mà khách không đến, do LỄ TÂN xác nhận
--   (hệ thống không tự chuyển). Booking No-Show không còn giữ suất villa; tiền cọc được giữ, không hoàn.
--   Đã gộp từ booking_no_show_migration.sql.
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_status'
           AND parent_object_id = OBJECT_ID(N'dbo.booking') AND definition NOT LIKE N'%No-Show%')
    ALTER TABLE dbo.booking DROP CONSTRAINT CK_booking_status;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_booking_status'
               AND parent_object_id = OBJECT_ID(N'dbo.booking'))
    ALTER TABLE dbo.booking ADD CONSTRAINT CK_booking_status
        CHECK (booking_status IN (N'Pending', N'Confirmed', N'Checked-In', N'Checked-Out', N'Cancelled', N'No-Show'));
GO

-- SYNC [S18]: M2 — thông tin người khai báo và giấy tờ của residence_declaration (UC08), cho database tạo từ schema cũ.
--   Chỉ thêm các cột nullable còn thiếu và index đọc khai báo theo suất ở (IX_residence_room_booking).
--   Đã gộp từ m2_residence_declaration_migration.sql.
IF COL_LENGTH(N'dbo.residence_declaration', N'date_of_birth') IS NULL
    ALTER TABLE dbo.residence_declaration ADD date_of_birth DATE NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'gender') IS NULL
    ALTER TABLE dbo.residence_declaration ADD gender NVARCHAR(10) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'nationality_code') IS NULL
    ALTER TABLE dbo.residence_declaration ADD nationality_code CHAR(2) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'issuing_country_code') IS NULL
    ALTER TABLE dbo.residence_declaration ADD issuing_country_code CHAR(2) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'document_expiry_date') IS NULL
    ALTER TABLE dbo.residence_declaration ADD document_expiry_date DATE NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'visa_status') IS NULL
    ALTER TABLE dbo.residence_declaration ADD visa_status NVARCHAR(20) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'visa_number_encrypted') IS NULL
    ALTER TABLE dbo.residence_declaration ADD visa_number_encrypted NVARCHAR(MAX) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'visa_expiry_date') IS NULL
    ALTER TABLE dbo.residence_declaration ADD visa_expiry_date DATE NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_residence_room_booking'
               AND object_id = OBJECT_ID(N'dbo.residence_declaration'))
    CREATE INDEX IX_residence_room_booking ON dbo.residence_declaration (room_booking_id);
GO

-- SYNC [S19]: M3 — người dùng liệu trình có thể là khách lưu trú CHỈ CÓ TÊN trong bản khai lưu trú (residence_declaration).
--   Một phòng có nhiều khách nhưng chỉ vài người có tài khoản (guest_profile); spa_session.recipient_guest_profile_id
--   không trỏ được tới khách không tài khoản. Cột mới recipient_declaration_id (nullable) trỏ tới dòng khai báo của khách đó;
--   mỗi buổi chỉ có MỘT trong hai cột (CHECK). Dòng cũ không đổi (cột mới NULL). Chỉ THÊM, không sửa hay xóa dữ liệu.
--   FK và CHECK bọc TRY/CATCH như [S9]: nếu có lỗi chỉ in cảnh báo, không làm hỏng cả script.
--   Code M3 (SpaSessionDaoImpl, SpaResourceLockDaoImpl) đọc cột này nên PHẢI chạy trước khi chạy bản code mới.
IF COL_LENGTH(N'dbo.spa_session', N'recipient_declaration_id') IS NULL
    ALTER TABLE dbo.spa_session ADD recipient_declaration_id INT NULL;
GO
IF COL_LENGTH(N'dbo.spa_session', N'recipient_declaration_id') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_recipient_decl')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_recipient_decl
        FOREIGN KEY (recipient_declaration_id) REFERENCES dbo.residence_declaration(declaration_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_recipient_decl chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF COL_LENGTH(N'dbo.spa_session', N'recipient_declaration_id') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_one_recipient')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_one_recipient
        CHECK (recipient_guest_profile_id IS NULL OR recipient_declaration_id IS NULL);';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_one_recipient chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF COL_LENGTH(N'dbo.spa_session', N'recipient_declaration_id') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_recipient_decl_day'
                   AND object_id = OBJECT_ID(N'dbo.spa_session'))
    EXEC sp_executesql N'CREATE NONCLUSTERED INDEX IX_spa_session_recipient_decl_day
        ON dbo.spa_session (recipient_declaration_id, session_date) INCLUDE (start_time, end_time, session_status);';
GO

-- SYNC [S20]: M1 — hồ sơ sức khỏe NHẬP HỘ cho khách lưu trú chỉ có tên trong bản khai lưu trú (residence_declaration).
--   Người đặt phòng nhập hộ khách đi cùng (không tài khoản) và tick xác nhận đã được người đó đồng ý. Trước đây
--   health_profile / consent_record chỉ gắn guest_profile_id (có tài khoản). Thay đổi, chỉ THÊM:
--     * guest_profile_id cho phép NULL; cột mới declaration_id trỏ tới bản khai của khách đó; mỗi dòng chỉ có MỘT trong hai (CHECK).
--       Mọi dòng cũ có guest_profile_id nên giữ nguyên, không đổi hành vi truy vấn theo guest_profile_id.
--     * entered_by_account_id / given_by_account_id = tài khoản người đặt đã nhập và xác nhận hộ (NULL ở dòng tự khai).
--   Cách chạy trên database ĐÃ CÓ DỮ LIỆU: chạy riêng khối này (idempotent). IX_health_guest_cat được xóa rồi tạo lại
--   vì SQL Server không cho đổi NULL / NOT NULL của cột nằm trong khóa index. FK / CHECK bọc TRY/CATCH như [S19].
--   Code M1 (CompanionHealthDaoImpl) và M3 (HealthProfileDaoImpl) đọc các cột này nên PHẢI chạy trước khi chạy bản code mới.
IF EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_health_guest_cat' AND object_id = OBJECT_ID(N'dbo.health_profile'))
    DROP INDEX IX_health_guest_cat ON dbo.health_profile;
GO
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.health_profile')
           AND name = N'guest_profile_id' AND is_nullable = 0)
    ALTER TABLE dbo.health_profile ALTER COLUMN guest_profile_id INT NULL;
GO
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.consent_record')
           AND name = N'guest_profile_id' AND is_nullable = 0)
    ALTER TABLE dbo.consent_record ALTER COLUMN guest_profile_id INT NULL;
GO
IF COL_LENGTH(N'dbo.health_profile', N'declaration_id') IS NULL
    ALTER TABLE dbo.health_profile ADD declaration_id INT NULL;
IF COL_LENGTH(N'dbo.health_profile', N'entered_by_account_id') IS NULL
    ALTER TABLE dbo.health_profile ADD entered_by_account_id INT NULL;
IF COL_LENGTH(N'dbo.consent_record', N'declaration_id') IS NULL
    ALTER TABLE dbo.consent_record ADD declaration_id INT NULL;
IF COL_LENGTH(N'dbo.consent_record', N'given_by_account_id') IS NULL
    ALTER TABLE dbo.consent_record ADD given_by_account_id INT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_health_guest_cat' AND object_id = OBJECT_ID(N'dbo.health_profile'))
    CREATE NONCLUSTERED INDEX IX_health_guest_cat ON dbo.health_profile (guest_profile_id, data_category) INCLUDE (consent_given, is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_health_declaration_cat' AND object_id = OBJECT_ID(N'dbo.health_profile'))
    EXEC sp_executesql N'CREATE NONCLUSTERED INDEX IX_health_declaration_cat
        ON dbo.health_profile (declaration_id, data_category) INCLUDE (consent_given, is_deleted) WHERE declaration_id IS NOT NULL;';
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_health_declaration')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.health_profile ADD CONSTRAINT FK_health_declaration
        FOREIGN KEY (declaration_id) REFERENCES dbo.residence_declaration(declaration_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_health_declaration chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_health_entered_by')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.health_profile ADD CONSTRAINT FK_health_entered_by
        FOREIGN KEY (entered_by_account_id) REFERENCES dbo.account(account_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_health_entered_by chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_consent_declaration')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.consent_record ADD CONSTRAINT FK_consent_declaration
        FOREIGN KEY (declaration_id) REFERENCES dbo.residence_declaration(declaration_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_consent_declaration chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_consent_given_by')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.consent_record ADD CONSTRAINT FK_consent_given_by
        FOREIGN KEY (given_by_account_id) REFERENCES dbo.account(account_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_consent_given_by chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_health_one_subject')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.health_profile ADD CONSTRAINT CK_health_one_subject
        CHECK ((guest_profile_id IS NOT NULL AND declaration_id IS NULL) OR (guest_profile_id IS NULL AND declaration_id IS NOT NULL));';
END TRY
BEGIN CATCH PRINT N'WARN CK_health_one_subject chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_consent_one_subject')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.consent_record ADD CONSTRAINT CK_consent_one_subject
        CHECK ((guest_profile_id IS NOT NULL AND declaration_id IS NULL) OR (guest_profile_id IS NULL AND declaration_id IS NOT NULL));';
END TRY
BEGIN CATCH PRINT N'WARN CK_consent_one_subject chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO

-- SYNC [S21]: M3 — NGƯỜI ĐẶT LỊCH của từng buổi spa (minh bạch khi đặt hộ / đặt nhầm, dễ truy vấn).
--   Khách chọn người đặt trong danh sách người đang ở CHÍNH phòng đó (tài khoản hoặc khách đi cùng chỉ có tên — khi máy
--   người kia trục trặc). Lễ tân đặt ở màn lễ tân → hai cột người đặt NULL, chỉ có booked_by_account_id = lễ tân.
--     * booked_by_guest_profile_id / booked_by_declaration_id: người đặt lịch, mỗi buổi tối đa MỘT trong hai (CHECK).
--     * booked_by_account_id: tài khoản thực sự bấm đặt (khách hoặc lễ tân).
--   Chỉ THÊM cột nullable + FK + CHECK. Dòng cũ được điền ngược booked_by_account_id từ dòng audit_log CREATE
--   'spa_session#<id>' sớm nhất; nếu tài khoản đó là khách thì điền luôn booked_by_guest_profile_id. Không tìm thấy → NULL
--   (màn hình hiện "Không rõ"). FK / CHECK bọc TRY/CATCH như [S19]. Chạy lại nhiều lần được.
--   Code M3 (SpaSessionDaoImpl) đọc các cột này nên PHẢI chạy trước khi chạy bản code mới.
IF COL_LENGTH(N'dbo.spa_session', N'booked_by_guest_profile_id') IS NULL
    ALTER TABLE dbo.spa_session ADD booked_by_guest_profile_id INT NULL;
IF COL_LENGTH(N'dbo.spa_session', N'booked_by_declaration_id') IS NULL
    ALTER TABLE dbo.spa_session ADD booked_by_declaration_id INT NULL;
IF COL_LENGTH(N'dbo.spa_session', N'booked_by_account_id') IS NULL
    ALTER TABLE dbo.spa_session ADD booked_by_account_id INT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_booked_by_profile')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_booked_by_profile
        FOREIGN KEY (booked_by_guest_profile_id) REFERENCES dbo.guest_profile(guest_profile_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_booked_by_profile chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_booked_by_decl')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_booked_by_decl
        FOREIGN KEY (booked_by_declaration_id) REFERENCES dbo.residence_declaration(declaration_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_booked_by_decl chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_booked_by_account')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_booked_by_account
        FOREIGN KEY (booked_by_account_id) REFERENCES dbo.account(account_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_booked_by_account chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_one_booker')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_one_booker
        CHECK (booked_by_guest_profile_id IS NULL OR booked_by_declaration_id IS NULL);';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_one_booker chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
-- Điền ngược cho buổi đặt trước khi có cột (chỉ dòng còn NULL cả ba cột): tài khoản ghi audit CREATE sớm nhất
UPDATE ss
SET    ss.booked_by_account_id = first_audit.account_id,
       ss.booked_by_guest_profile_id = gp.guest_profile_id
FROM   dbo.spa_session ss
CROSS APPLY (SELECT TOP (1) al.account_id
             FROM   dbo.audit_log al
             WHERE  al.action = N'CREATE'
               AND  al.entity_affected = N'spa_session#' + CAST(ss.session_id AS NVARCHAR(20))
             ORDER BY al.[timestamp], al.log_id) first_audit
JOIN   dbo.account a ON a.account_id = first_audit.account_id
LEFT JOIN dbo.guest_profile gp ON gp.account_id = a.account_id AND a.account_type = N'Guest'
WHERE  ss.booked_by_account_id IS NULL
  AND  ss.booked_by_guest_profile_id IS NULL
  AND  ss.booked_by_declaration_id IS NULL;
GO

-- SYNC [S22]: M3 — AI ĐÓNG BUỔI và AI HUỶ BUỔI spa (quyết định chủ Module 3, 2026-11-02).
--   Gói A — đóng buổi: therapist đóng từ giờ bắt đầu; lễ tân / Admin đóng từ giờ kết thúc. KHÔNG có tự đóng (quyết định
--   2026-11-03): buổi quá giờ chưa đóng giữ 'Scheduled', chặn check-out (BR-02) và hiện lời nhắc cho lễ tân / therapist /
--   Admin cho tới khi có người đóng. Admin hiệu chỉnh được kết quả đã đóng (bắt buộc lý do).
--     * outcome_recorded_at / outcome_by_account_id / outcome_source: có cả ba hoặc không có cột nào (CHECK), chỉ khi
--       session_status là 'Completed' / 'No-Show'. completed_at giữ nguyên ý nghĩa cũ (chỉ 'Completed').
--     * outcome_correction_reason: chỉ khi outcome_source = 'ADMIN' (Admin hiệu chỉnh).
--   Gói B — huỷ buổi: vẫn dùng trạng thái 'Cancelled', thêm người huỷ, vai trò, lý do.
--     * cancelled_at / cancelled_by_account_id / cancelled_by_role / cancel_reason_code: có cả bốn hoặc không có cột nào
--       (CHECK), chỉ khi session_status = 'Cancelled'.
--     * cancel_reason_code: danh sách cố định, câu chữ hiển thị trung tính để lễ tân / khách xem không lộ dữ liệu sức khoẻ.
--     * cancel_reason_text: lễ tân / Admin tự nhập. cancel_note: ghi chú riêng của therapist, MÃ HOÁ ('v1:'), chỉ therapist /
--       Admin xem.
--   Chỉ THÊM cột nullable + FK + CHECK + index; code hiện tại (chưa ghi các cột này) vẫn chạy được sau khi chạy khối này.
--   Dòng cũ được điền ngược từ audit_log (sự kiện SpaSessionCompleted / SpaSessionNoShow / AdminSpaSession... /
--   SpaSessionCancelled); không tìm thấy thì để NULL (màn hình hiện "không rõ"). FK / CHECK / điền ngược bọc TRY/CATCH như
--   [S19]: lỗi chỉ in cảnh báo. Chạy lại nhiều lần được.
IF COL_LENGTH(N'dbo.spa_session', N'outcome_recorded_at') IS NULL
    ALTER TABLE dbo.spa_session ADD outcome_recorded_at DATETIME2 NULL;
IF COL_LENGTH(N'dbo.spa_session', N'outcome_by_account_id') IS NULL
    ALTER TABLE dbo.spa_session ADD outcome_by_account_id INT NULL;
IF COL_LENGTH(N'dbo.spa_session', N'outcome_source') IS NULL
    ALTER TABLE dbo.spa_session ADD outcome_source NVARCHAR(20) NULL;
IF COL_LENGTH(N'dbo.spa_session', N'outcome_correction_reason') IS NULL
    ALTER TABLE dbo.spa_session ADD outcome_correction_reason NVARCHAR(500) NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancelled_at') IS NULL
    ALTER TABLE dbo.spa_session ADD cancelled_at DATETIME2 NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancelled_by_account_id') IS NULL
    ALTER TABLE dbo.spa_session ADD cancelled_by_account_id INT NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancelled_by_role') IS NULL
    ALTER TABLE dbo.spa_session ADD cancelled_by_role NVARCHAR(20) NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancel_reason_code') IS NULL
    ALTER TABLE dbo.spa_session ADD cancel_reason_code NVARCHAR(30) NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancel_reason_text') IS NULL
    ALTER TABLE dbo.spa_session ADD cancel_reason_text NVARCHAR(500) NULL;
IF COL_LENGTH(N'dbo.spa_session', N'cancel_note') IS NULL
    ALTER TABLE dbo.spa_session ADD cancel_note NVARCHAR(MAX) NULL;
GO
-- Điền ngược KẾT QUẢ cho buổi đã 'Completed' / 'No-Show' trước khi có cột: dòng audit đóng buổi mới nhất
BEGIN TRY
    EXEC sp_executesql N'
    UPDATE ss
    SET    ss.outcome_recorded_at   = last_outcome.[timestamp],
           ss.outcome_by_account_id = last_outcome.account_id,
           ss.outcome_source        = CASE WHEN last_outcome.details LIKE N''%"event":"AdminSpaSession%''
                                           THEN N''ADMIN'' ELSE N''THERAPIST'' END
    FROM   dbo.spa_session ss
    CROSS APPLY (SELECT TOP (1) al.account_id, al.[timestamp], al.details
                 FROM   dbo.audit_log al
                 WHERE  al.action = N''UPDATE''
                   AND  al.entity_affected = N''spa_session#'' + CAST(ss.session_id AS NVARCHAR(20))
                   AND (al.details LIKE N''%"event":"SpaSessionCompleted"%''
                        OR al.details LIKE N''%"event":"SpaSessionNoShow"%''
                        OR al.details LIKE N''%"event":"AdminSpaSessionCompleted"%''
                        OR al.details LIKE N''%"event":"AdminSpaSessionNoShow"%'')
                 ORDER BY al.[timestamp] DESC, al.log_id DESC) last_outcome
    WHERE  ss.session_status IN (N''Completed'', N''No-Show'')
      AND  ss.outcome_recorded_at IS NULL;';
END TRY
BEGIN CATCH PRINT N'WARN [S22] điền ngược kết quả buổi chưa chạy được: ' + ERROR_MESSAGE(); END CATCH;
GO
-- Điền ngược NGƯỜI HUỶ cho buổi đã 'Cancelled': dòng audit SpaSessionCancelled mới nhất.
-- Khách huỷ → 'GUEST' / 'GUEST_REQUEST'; lễ tân huỷ → 'RECEPTION' / 'OTHER' (lý do tự nhập điền ở bước sau).
BEGIN TRY
    EXEC sp_executesql N'
    UPDATE ss
    SET    ss.cancelled_at            = last_cancel.[timestamp],
           ss.cancelled_by_account_id = last_cancel.account_id,
           ss.cancelled_by_role       = CASE WHEN last_cancel.details LIKE N''%"cancelledBy":"GUEST"%''
                                               OR last_cancel.account_type = N''Guest''
                                             THEN N''GUEST'' ELSE N''RECEPTION'' END,
           ss.cancel_reason_code      = CASE WHEN last_cancel.details LIKE N''%"cancelledBy":"GUEST"%''
                                               OR last_cancel.account_type = N''Guest''
                                             THEN N''GUEST_REQUEST'' ELSE N''OTHER'' END
    FROM   dbo.spa_session ss
    CROSS APPLY (SELECT TOP (1) al.account_id, al.[timestamp], al.details, a.account_type
                 FROM   dbo.audit_log al
                 JOIN   dbo.account a ON a.account_id = al.account_id
                 WHERE  al.action = N''UPDATE''
                   AND  al.entity_affected = N''spa_session#'' + CAST(ss.session_id AS NVARCHAR(20))
                   AND  al.details LIKE N''%"event":"SpaSessionCancelled"%''
                 ORDER BY al.[timestamp] DESC, al.log_id DESC) last_cancel
    WHERE  ss.session_status = N''Cancelled''
      AND  ss.cancelled_at IS NULL;';
END TRY
BEGIN CATCH PRINT N'WARN [S22] điền ngược người huỷ chưa chạy được: ' + ERROR_MESSAGE(); END CATCH;
GO
-- Lý do tự nhập của lễ tân (payload.reason trong audit). Cần JSON_VALUE (SQL Server 2016+, mức tương thích >= 130);
-- không hỗ trợ thì bỏ qua — dòng vẫn hợp lệ, chỉ thiếu câu lý do.
BEGIN TRY
    EXEC sp_executesql N'
    UPDATE ss
    SET    ss.cancel_reason_text = LEFT(JSON_VALUE(last_cancel.details, ''$.payload.reason''), 500)
    FROM   dbo.spa_session ss
    CROSS APPLY (SELECT TOP (1) al.details
                 FROM   dbo.audit_log al
                 WHERE  al.action = N''UPDATE''
                   AND  al.entity_affected = N''spa_session#'' + CAST(ss.session_id AS NVARCHAR(20))
                   AND  al.details LIKE N''%"event":"SpaSessionCancelled"%''
                 ORDER BY al.[timestamp] DESC, al.log_id DESC) last_cancel
    WHERE  ss.cancelled_by_role = N''RECEPTION''
      AND  ss.cancel_reason_text IS NULL
      AND  ISJSON(last_cancel.details) = 1;';
END TRY
BEGIN CATCH PRINT N'WARN [S22] điền ngược lý do huỷ của lễ tân chưa chạy được: ' + ERROR_MESSAGE(); END CATCH;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_outcome_by')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_outcome_by
        FOREIGN KEY (outcome_by_account_id) REFERENCES dbo.account(account_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_outcome_by chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_outcome_source')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_outcome_source
        CHECK (outcome_source IS NULL OR outcome_source IN (N''THERAPIST'', N''RECEPTION'', N''ADMIN''));';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_outcome_source chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_outcome_fields')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_outcome_fields
        CHECK ((outcome_recorded_at IS NULL AND outcome_by_account_id IS NULL AND outcome_source IS NULL)
            OR (outcome_recorded_at IS NOT NULL AND outcome_by_account_id IS NOT NULL AND outcome_source IS NOT NULL
                AND session_status IN (N''Completed'', N''No-Show'')));';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_outcome_fields chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_outcome_correction')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_outcome_correction
        CHECK (outcome_correction_reason IS NULL OR outcome_source = N''ADMIN'');';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_outcome_correction chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_spa_session_cancelled_by')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT FK_spa_session_cancelled_by
        FOREIGN KEY (cancelled_by_account_id) REFERENCES dbo.account(account_id);';
END TRY
BEGIN CATCH PRINT N'WARN FK_spa_session_cancelled_by chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_cancelled_role')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_cancelled_role
        CHECK (cancelled_by_role IS NULL OR cancelled_by_role IN (N''GUEST'', N''RECEPTION'', N''THERAPIST'', N''ADMIN''));';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_cancelled_role chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_cancel_reason_code')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_cancel_reason_code
        CHECK (cancel_reason_code IS NULL OR cancel_reason_code IN (N''GUEST_REQUEST'', N''THERAPIST_UNAVAILABLE'',
            N''UNSAFE_TO_PERFORM'', N''OPERATIONAL_ISSUE'', N''OUTCOME_CORRECTION'', N''OTHER''));';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_cancel_reason_code chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_spa_session_cancel_fields')
BEGIN
BEGIN TRY
    EXEC sp_executesql N'ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_cancel_fields
        CHECK ((cancelled_at IS NULL AND cancelled_by_account_id IS NULL AND cancelled_by_role IS NULL
                AND cancel_reason_code IS NULL AND cancel_reason_text IS NULL AND cancel_note IS NULL)
            OR (cancelled_at IS NOT NULL AND cancelled_by_account_id IS NOT NULL AND cancelled_by_role IS NOT NULL
                AND cancel_reason_code IS NOT NULL AND session_status = N''Cancelled''));';
END TRY
BEGIN CATCH PRINT N'WARN CK_spa_session_cancel_fields chưa thêm được: ' + ERROR_MESSAGE(); END CATCH;
END;
GO
-- Danh sách nhắc của lễ tân: buổi 'Scheduled' đã quá giờ kết thúc (chưa ai đóng)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_status_end' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    CREATE NONCLUSTERED INDEX IX_spa_session_status_end
        ON dbo.spa_session (session_status, end_time) INCLUDE (therapist_account_id, room_booking_id);
GO

-- SYNC [S23]: M3 — MASSAGE ĐÔI ĐẶT THEO CẶP (quyết định chủ Module 3, 2026-11-15; sửa Q14).
--   Couples Massage là liệu trình cho HAI người: một lần đặt ghi hai dòng spa_session (mỗi người một dòng, một therapist),
--   cùng giờ, cùng phòng trị liệu đôi (Serenity Suite, capacity = 2), trừ 2 buổi trong gói. Buổi trả phí: giá dịch vụ là
--   giá CẢ CẶP, chia đôi cho hai dòng (charge_amount + dòng phí folio). Huỷ / đổi lịch một người là huỷ / đổi cả cặp.
--     * couple_group_id: session_id của buổi thứ nhất trong cặp, hai dòng của cặp cùng giá trị; NULL = buổi một người.
--   THÊM cột nullable + index lọc, rồi NỐI các cặp Massage đôi đã có trong DB (vd 3 cặp của dữ liệu demo 16/11: hai buổi
--   cùng phòng villa, cùng phòng trị liệu đôi, cùng giờ bắt đầu). Buổi đôi lẻ (không đủ 2 người) giữ NULL. Chạy lại
--   nhiều lần được — chỉ nối các dòng còn NULL.
--   LƯU Ý THỨ TỰ: resort.sql chưa có buổi spa nào, nên sau khi chạy resort_demo_data_2026-11-16.sql hãy chạy lại khối
--   SYNC [S23] này một lần để nối các cặp demo.
--   Code M3 (SpaSessionDaoImpl: ghi buổi, tìm buổi còn lại của cặp, đếm lượt tự huỷ) đọc cột này nên PHẢI chạy trước
--   khi chạy bản code mới.
IF COL_LENGTH(N'dbo.spa_session', N'couple_group_id') IS NULL
    ALTER TABLE dbo.spa_session ADD couple_group_id INT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_spa_session_couple' AND object_id = OBJECT_ID(N'dbo.spa_session'))
    EXEC sp_executesql N'CREATE NONCLUSTERED INDEX IX_spa_session_couple
        ON dbo.spa_session (couple_group_id) WHERE couple_group_id IS NOT NULL;';
GO
-- Nối các cặp Massage đôi đã có: couple_group_id = session_id nhỏ hơn của cặp (chỉ nhóm có ĐÚNG 2 buổi, còn NULL)
UPDATE s SET s.couple_group_id = g.first_id
FROM dbo.spa_session s
JOIN dbo.spa_service sv ON sv.spa_service_id = s.spa_service_id AND sv.category = N'Couples Therapy'
JOIN (SELECT ss.room_booking_id, ss.treatment_room_id, ss.start_time, MIN(ss.session_id) AS first_id
      FROM dbo.spa_session ss
      JOIN dbo.spa_service sv2 ON sv2.spa_service_id = ss.spa_service_id AND sv2.category = N'Couples Therapy'
      WHERE ss.couple_group_id IS NULL
      GROUP BY ss.room_booking_id, ss.treatment_room_id, ss.start_time
      HAVING COUNT(*) = 2) g
  ON g.room_booking_id = s.room_booking_id AND g.treatment_room_id = s.treatment_room_id AND g.start_time = s.start_time
WHERE s.couple_group_id IS NULL;
GO

-- SYNC [S19]: M2 — khai báo lưu trú chi tiết (UC08). Khách Việt Nam: nghề nghiệp, nơi làm việc, SĐT, dân tộc, địa chỉ
--   (thường trú / tạm trú / khác; quốc gia, tỉnh, xã, chi tiết) và lý do lưu trú. Khách nước ngoài (form NA17): thêm
--   temporary_residence_until (thời hạn chứng nhận tạm trú). Chỉ thêm các cột nullable còn thiếu.
IF COL_LENGTH(N'dbo.residence_declaration', N'occupation') IS NULL
    ALTER TABLE dbo.residence_declaration ADD occupation NVARCHAR(100) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'workplace') IS NULL
    ALTER TABLE dbo.residence_declaration ADD workplace NVARCHAR(200) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'phone') IS NULL
    ALTER TABLE dbo.residence_declaration ADD phone NVARCHAR(20) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'ethnicity') IS NULL
    ALTER TABLE dbo.residence_declaration ADD ethnicity NVARCHAR(50) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'residence_type') IS NULL
    ALTER TABLE dbo.residence_declaration ADD residence_type NVARCHAR(20) NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_residence_type' AND parent_object_id = OBJECT_ID(N'dbo.residence_declaration'))
    ALTER TABLE dbo.residence_declaration ADD CONSTRAINT CK_residence_type
        CHECK (residence_type IS NULL OR residence_type IN (N'Permanent', N'Temporary', N'Other'));
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'address_country_code') IS NULL
    ALTER TABLE dbo.residence_declaration ADD address_country_code CHAR(2) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'address_province') IS NULL
    ALTER TABLE dbo.residence_declaration ADD address_province NVARCHAR(100) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'address_ward') IS NULL
    ALTER TABLE dbo.residence_declaration ADD address_ward NVARCHAR(100) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'address_detail') IS NULL
    ALTER TABLE dbo.residence_declaration ADD address_detail NVARCHAR(300) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'stay_reason') IS NULL
    ALTER TABLE dbo.residence_declaration ADD stay_reason NVARCHAR(200) NULL;
GO
IF COL_LENGTH(N'dbo.residence_declaration', N'temporary_residence_until') IS NULL
    ALTER TABLE dbo.residence_declaration ADD temporary_residence_until DATE NULL;
GO

-- SYNC [M4-IMG]: M4 - gan anh mon (web/images/uploads/*.jpg) cho menu_item.image_path.
-- An toan chay nhieu lan, KHONG xoa du lieu. Ghep theo hinh anh; muon doi anh mot mon chi can sua dong tuong ung roi chay lai.
-- (Truoc day nam trong file rieng m4_dish_images.sql, da gop vao day.)
UPDATE menu_item SET image_path = N'images/uploads/de39d2a2-0e40-4ad1-956c-74bb32723244.jpg' WHERE menu_item_id = 1; -- Avocado & Quinoa Zen Salad
UPDATE menu_item SET image_path = N'images/uploads/0bb7fc30-8ab9-4776-8f50-6d733cf76a14.jpg' WHERE menu_item_id = 2; -- Grilled Organic Salmon with Asparagus
UPDATE menu_item SET image_path = N'images/uploads/1209db2d-31f7-467a-b822-a46cef95dc6d.jpg' WHERE menu_item_id = 3; -- Cold-Pressed Green Detox Juice
UPDATE menu_item SET image_path = N'images/uploads/92331459-b0c6-4033-bd20-983e098ba6fa.jpg' WHERE menu_item_id = 4; -- Peanut Butter Energy Bowl
UPDATE menu_item SET image_path = N'images/uploads/1940b79a-c88e-4cf7-a2f5-09df750d698f.jpg' WHERE menu_item_id = 101; -- Coconut chia & tropical fruit
UPDATE menu_item SET image_path = N'images/uploads/b397d98b-d21e-4bc9-b748-a16ec8343296.jpg' WHERE menu_item_id = 102; -- Garden eggs on sourdough
UPDATE menu_item SET image_path = N'images/uploads/4deeb23d-bbb8-4788-a29f-8391c746db8e.jpg' WHERE menu_item_id = 103; -- Banana & oat pancakes
UPDATE menu_item SET image_path = N'images/uploads/9b7ab7ce-d972-4c99-9e6b-8357cfe647f7.jpg' WHERE menu_item_id = 104; -- Smoked fish kedgeree
UPDATE menu_item SET image_path = N'images/uploads/c03207b0-d397-4e1d-9fbd-794c8f2cb46f.jpg' WHERE menu_item_id = 111; -- Charred pumpkin bowl
UPDATE menu_item SET image_path = N'images/uploads/22690d68-c6e0-4037-b7c9-d9ceb7accaee.jpg' WHERE menu_item_id = 112; -- Garden tasting plate
UPDATE menu_item SET image_path = N'images/uploads/e4ddd8c5-8353-4d51-8041-9f88d8d71cc3.jpg' WHERE menu_item_id = 113; -- Prawn green curry
UPDATE menu_item SET image_path = N'images/uploads/d4d521ef-9466-4adc-9f1c-3add89745de4.jpg' WHERE menu_item_id = 114; -- Reef fish tacos
UPDATE menu_item SET image_path = N'images/uploads/c9083359-4014-4321-87eb-98cb91a8745a.jpg' WHERE menu_item_id = 115; -- Satay tofu skewers
UPDATE menu_item SET image_path = N'images/uploads/843c767c-85d7-4b90-8c33-fbd5214592d1.jpg' WHERE menu_item_id = 121; -- Line-caught fish
UPDATE menu_item SET image_path = N'images/uploads/05c15be1-23cd-4eb9-a37c-f84c22ffdcdd.jpg' WHERE menu_item_id = 122; -- Pumpkin over flame
UPDATE menu_item SET image_path = N'images/uploads/3381ad74-de89-4533-b7a3-f25801603ccf.jpg' WHERE menu_item_id = 123; -- Hearth-roasted chicken
UPDATE menu_item SET image_path = N'images/uploads/d10639d3-0fef-454d-938e-409680192e50.jpg' WHERE menu_item_id = 124; -- Warm mushroom tart
UPDATE menu_item SET image_path = N'images/uploads/b2fe6e84-02bf-4075-8614-37646f6aee7e.jpg' WHERE menu_item_id = 125; -- Grilled lobster tail
UPDATE menu_item SET image_path = N'images/uploads/2aed39c0-9287-4ba3-89dc-63b397d48ee8.jpg' WHERE menu_item_id = 131; -- Lime leaf cooler
UPDATE menu_item SET image_path = N'images/uploads/c7446ffa-9668-4fa0-ac9b-bf2d205019b2.jpg' WHERE menu_item_id = 132; -- Pineapple & ginger
UPDATE menu_item SET image_path = N'images/uploads/086f2e8b-76ab-4c64-8751-0045dac6fcc1.jpg' WHERE menu_item_id = 133; -- Tea or coffee
UPDATE menu_item SET image_path = N'images/uploads/929e6c4c-84ab-4d53-88ab-b0ce209e4745.jpg' WHERE menu_item_id = 134; -- Coconut rice
UPDATE menu_item SET image_path = N'images/uploads/0646292c-774a-49a3-8d49-9bc5694a5648.jpg' WHERE menu_item_id = 135; -- Wood-fired greens
UPDATE menu_item SET image_path = N'images/uploads/74562080-0149-4480-abdf-260c69329a8b.jpg' WHERE menu_item_id = 136; -- Warm flatbread
UPDATE menu_item SET image_path = N'images/uploads/14f194ad-a022-41e9-b997-2fed5f9121b3.jpg' WHERE menu_item_id = 137; -- Charred cucumber
UPDATE menu_item SET image_path = N'images/uploads/c31de454-18ee-49a9-a008-63c718130f8c.jpg' WHERE menu_item_id = 138; -- Green papaya & garden leaves
UPDATE menu_item SET image_path = N'images/uploads/45529c3e-b41f-4e37-b79e-1cb4873afbbc.jpg' WHERE menu_item_id = 139; -- Grilled prawn skewers
UPDATE menu_item SET image_path = N'images/uploads/7e047ab4-f162-43a1-a6b3-74ec136410fe.jpg' WHERE menu_item_id = 140; -- Cacao & banana
UPDATE menu_item SET image_path = N'images/uploads/081294d8-c1e3-43d3-963a-b2ae5ae6d757.jpg' WHERE menu_item_id = 201; -- Braised chicken with ginger
UPDATE menu_item SET image_path = N'images/uploads/101fb4d1-eaf4-4351-990c-337873378c07.jpg' WHERE menu_item_id = 202; -- Stir-fried squid with celery and ginger
UPDATE menu_item SET image_path = N'images/uploads/afbbdb51-cd1f-47de-90ef-32ccc31e7eb1.jpg' WHERE menu_item_id = 203; -- Braised sea bass in clay pot
UPDATE menu_item SET image_path = N'images/uploads/28fa499b-0dc4-4811-b243-7dd66febcbd3.jpg' WHERE menu_item_id = 204; -- Stir-fried beef with green pepper
UPDATE menu_item SET image_path = N'images/uploads/b94d702d-1422-4006-b626-280eeb16c2e7.jpg' WHERE menu_item_id = 205; -- Braised pork in clay pot
UPDATE menu_item SET image_path = N'images/uploads/3585f2e4-ac69-4127-8229-683dd806175c.jpg' WHERE menu_item_id = 206; -- Stir-fried shrimp in sweet and sour sauce
UPDATE menu_item SET image_path = N'images/uploads/6fd6afc7-38e9-4962-8e17-682522c619e7.jpg' WHERE menu_item_id = 207; -- Crispy fried sea bass with tamarind sauce
UPDATE menu_item SET image_path = N'images/uploads/84b0ae22-d56b-4a77-9a63-84634a5adc56.jpg' WHERE menu_item_id = 208; -- Stir-fried beef with onion and celery
UPDATE menu_item SET image_path = N'images/uploads/289d6716-3d4d-4271-8421-082ab1da93e0.jpg' WHERE menu_item_id = 209; -- Slow cooked Australian beef
UPDATE menu_item SET image_path = N'images/uploads/c4911a7a-9f00-479b-9442-1ccbc5d992bb.jpg' WHERE menu_item_id = 210; -- Slow cooked duck leg
UPDATE menu_item SET image_path = N'images/uploads/3cd78bc8-b1d2-4aee-a648-ef0bb3a65280.jpg' WHERE menu_item_id = 211; -- Grilled chicken breast with mushroom sauce
UPDATE menu_item SET image_path = N'images/uploads/926d451a-2bee-46b1-a0f3-6d9970e801b7.jpg' WHERE menu_item_id = 212; -- Soft tofu with Sichuan sauce
UPDATE menu_item SET image_path = N'images/uploads/14bffe17-869d-46ba-a85b-ab7621bf9c39.jpg' WHERE menu_item_id = 213; -- Eggplant stuffed with mixed mushrooms
UPDATE menu_item SET image_path = N'images/uploads/87c8b237-bb96-49e7-b57f-d47664639111.jpg' WHERE menu_item_id = 214; -- Stir-fried rice noodles with green beans
UPDATE menu_item SET image_path = N'images/uploads/6784412b-2b6a-49f8-9acf-106ba1595aac.jpg' WHERE menu_item_id = 215; -- Wok fried tofu with tomato sauce
UPDATE menu_item SET image_path = N'images/uploads/093b426d-d31d-4dbd-a06a-339e1bc3f975.jpg' WHERE menu_item_id = 216; -- Italian vegetable lasagna
UPDATE menu_item SET image_path = N'images/uploads/bea45936-adca-4d07-995b-2eb86ccdab1b.jpg' WHERE menu_item_id = 221; -- Braised chicken with mushroom
UPDATE menu_item SET image_path = N'images/uploads/677cc9db-3d02-4c73-a862-4f8eb126ded5.jpg' WHERE menu_item_id = 222; -- Steamed squid with ginger
UPDATE menu_item SET image_path = N'images/uploads/1718670f-20c5-493c-a984-40d9fa5f344e.jpg' WHERE menu_item_id = 223; -- Fish sauce glazed pork belly
UPDATE menu_item SET image_path = N'images/uploads/5c930bcb-28ff-4166-ac74-dcf4efeef9e8.jpg' WHERE menu_item_id = 224; -- Crispy fried fish in sweet and sour sauce
UPDATE menu_item SET image_path = N'images/uploads/fff2e674-28d8-4220-8189-a9e67e17ad93.jpg' WHERE menu_item_id = 225; -- Sauteed diced beef
UPDATE menu_item SET image_path = N'images/uploads/f3197b03-ad38-4e61-87b7-5ac864031a67.jpg' WHERE menu_item_id = 226; -- Stir-fried squid with sweet and sour sauce
UPDATE menu_item SET image_path = N'images/uploads/58c6e653-74e9-4f4c-807f-419c613ca1e3.jpg' WHERE menu_item_id = 227; -- Pan-seared sea bass with lemon butter
UPDATE menu_item SET image_path = N'images/uploads/feba1365-29cc-4f30-bbc9-d110dcb25368.jpg' WHERE menu_item_id = 228; -- Grilled beef rib eye
UPDATE menu_item SET image_path = N'images/uploads/a3abf710-b2bc-459e-80c7-94055f30f973.jpg' WHERE menu_item_id = 229; -- Pan-seared salmon with lemon butter
UPDATE menu_item SET image_path = N'images/uploads/5ec80d2c-d375-457c-ba7b-8006409429bd.jpg' WHERE menu_item_id = 230; -- Grilled lamb rack
UPDATE menu_item SET image_path = N'images/uploads/bb1902c6-5221-492a-a16a-a4e095ae7eb1.jpg' WHERE menu_item_id = 231; -- Vegetable risotto
UPDATE menu_item SET image_path = N'images/uploads/fe14d033-101e-4bd1-a12d-dfb29b7659af.jpg' WHERE menu_item_id = 232; -- Vegetarian curry with bread
UPDATE menu_item SET image_path = N'images/uploads/5b630cf9-31c2-4a53-a0a9-5ec4ac1ff35b.jpg' WHERE menu_item_id = 233; -- Grilled eggplant with soy sauce
UPDATE menu_item SET image_path = N'images/uploads/7fc2709d-9bbd-4640-89a0-1e4019bd34b7.jpg' WHERE menu_item_id = 234; -- Braised tofu with soy sauce
UPDATE menu_item SET image_path = N'images/uploads/c69d9801-ea1e-4664-ba8f-943c13fa0f03.jpg' WHERE menu_item_id = 235; -- Wok-fried mixed mushrooms
GO

select * from account