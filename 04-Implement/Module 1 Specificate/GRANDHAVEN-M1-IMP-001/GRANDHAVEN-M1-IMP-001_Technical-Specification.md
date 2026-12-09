# Module 1 — Authentication & Sensitive Health Profile

# Technical Specification

| Thuộc tính             | Giá trị                                                                                       |
| ------------------------ | ----------------------------------------------------------------------------------------------- |
| Document ID              | `GRANDHAVEN-M1-IMP-001`                                                                       |
| Version                  | `2.0`                                                                                         |
| Cập nhật               | `2026-11-10`                                                                                  |
| Trạng thái             | Đã đối chiếu mã nguồn; chờ nhóm review/nghiệm thu                                     |
| Tác giả bản đầu     | Võ Quang Trường                                                                              |
| Phạm vi đối chiếu    | Working tree `05-Development/TheGrandHeaven`, gồm thay đổi cục bộ chưa commit           |
| Kiến trúc yêu cầu    | ADR-001: MVC + Service + DAO; Coding Convention hiện tại v2.2                                 |
| Xác minh lần sửa này | Đọc tĩnh source/schema/config/test; chưa chạy Java test, ứng dụng, SQL Server hoặc SMTP |

## CHANGELOG

| Ngày      | Người thực hiện                   | Nội dung thay đổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| ---------- | ------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-10-06 | Nguyễn Thị Ánh Tuyết              | Tạo tài liệu lần đầu. Nguồn: `UC-HAVEN-SPEC-2026` §3 (UC01, UC01A, UC02, UC03, UC04, UC05), §2 (ACT-01…06, SYS-03), §9.3, §10; `SWP391-HOS-03.md` Module 1; `BR-GH-2026` (Data BR #1, #2, #3, #4, #5, #9); `Screen Flow (1).drawio`; Figma `14-login`, `15-register`, `19-20-health-profile`, `19-20-health-profile-dietery-allergies`, `20-edit-create-health-profile`, `guest-reviews-account`, `guest-dropdown`, `staff-accounts-roles`, `master-data-management`, `admin-dashboard`; AD 1.1–1.8; `WF01`; `ERD_Specification.md` G-05…G-09, G-16, G-17; `resort.sql` bản hiện tại (seed 6 role); `05-Development/TheGrandHeaven` (`dal/DBContext.java`, `web.xml`, `nbproject/project.properties`); ADR-001; Coding Convention v2.1. Mục 5.2 dùng SQL Server DDL thay Prisma; mục 9 là URL mapping Servlet thay REST thuần |
| 2026-11-10 | Codex — theo yêu cầu người dùng | v2.0: đối chiếu triển khai hiện tại; sửa nguồn, token/lockout/password, session/role, consent/xóa dữ liệu, staff/master data; bổ sung companion health và account privacy; hợp nhất kiểm thử vào tài liệu này, bỏ file TDD riêng. Các hạn chế chưa sửa code được ghi tại §11.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |

## 1. Phạm vi và nguồn chuẩn

Tài liệu mô tả **code đang có**, không xác nhận mọi yêu cầu kiến trúc/bảo mật đã được đáp ứng. Các sai lệch ở §11 không phải quyết định thay đổi yêu cầu. Không tạo mã UC/BR mới, không sửa requirement.

Nguồn thực tế trong repository, theo thứ tự ưu tiên:

1. [Use Case Specification](../../../02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md), §3 và §10.
2. [Đề bài hiện có — ISP392-HOS-04](../../../02-Requirement/Docs-Requirement/ISP392-HOS-04.md), Module 1. Không tìm thấy `02-Requirement/SWP391-HOS-03.md` ở đường dẫn cũ.
3. [Schema](../../../03-Design/Database/resort.sql), gồm các khối SYNC sau CREATE TABLE.
4. [ADR-001](../../../03-Design/ADR-001_MVC-Pattern.md).
5. [Coding Convention](../../../03-Design/Coding-Convention.md).
6. [Business Rules](../../../02-Requirement/Docs-Requirement/Business_Rules.md) và [workflow onboarding](../../../02-Requirement/Workflows/WF01_Guest_Onboarding_Health_Profile.puml).

Từ §2, `src/`, `web/`, `test/` tính từ `05-Development/TheGrandHeaven/`. URL tính sau context path thực tế khi deploy, không suy từ tên thư mục dự án.

**Khác biệt nguồn:** UC01 EF01-3 còn ghi demo bypass lockout; working tree hiện khóa mọi tài khoản. Comment trong code gán BR-01/02/03 cho password/lockout/email không phải định nghĩa BR chính thức. Tài liệu truy vết các hành vi đó vào UC01; giữ BR-03 = phân quyền, BR-04 = consent, BR-05 = quyền xóa.

| UC              | Chức năng thực tế                                    | Thành phần chính                          | BR chính thức liên quan      |
| --------------- | -------------------------------------------------------- | -------------------------------------------- | ------------------------------- |
| UC01            | Register/verify/login, password reset/change, liên hệ  | AuthService, AccountService, AccountDao      | BR-03 cho kiểm soát truy cập |
| UC01A           | Logout phiên hiện tại                                 | LogoutServlet                                | Không có BR riêng            |
| UC02            | Health/dietary/allergy, khai hộ, đọc theo role        | HealthProfileService, CompanionHealthService | BR-03, BR-04                    |
| UC03            | Tìm/tạo/sửa/role/activate nhân viên                 | StaffService, StaffManagementServlet         | BR-03                           |
| UC04            | Hạng villa, căn villa, spa, gói nghỉ, món ăn       | MasterDataService, MasterDataServlet         | BR-03 cho quản trị            |
| UC05            | Purge health/khai hộ và xóa account đủ điều kiện | DataDeletionService, AccountPrivacyService   | BR-03, BR-05                    |
| Trong UC01/UC05 | Xuất PDF dữ liệu tài khoản                          | AccountPrivacyServlet, AccountDataPdf        | BR-03                           |

Không có provider login Google/Facebook trong phạm vi hiện tại. Có bảng SSO không chứng minh SSO hoạt động. Không có queue yêu cầu xóa, email báo cáo dữ liệu, OTP login mới hay account settings quản lý thiết bị/2FA.

## 2. Kiến trúc và bản đồ source

```text
Browser → Filter → Servlet → Service interface → Impl → DAO → SQL Server
Browser ← JSP / JSON / PDF ← DTO hoặc kết quả xử lý
```

| Nhóm            | Vị trí/thành phần thực tế                                                                                                                                                                                                |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Auth Controller  | `src/java/com/grandhaven/controller/auth/`                                                                                                                                                                                   |
| Admin Controller | `controller/admin/StaffManagementServlet.java`, `MasterDataServlet.java`, `AdminDashboardServlet.java`                                                                                                                   |
| Service + Impl   | `service/`, `service/impl/`: AuthService, AccountService, HealthProfileService, ConsentService, DataDeletionService, StaffService, MasterDataService, CompanionHealthService, AccountPrivacyService, HealthIdentityService |
| DAO + Impl       | `dao/`, `dao/impl/`: AccountDao, GuestProfileDao, HealthProfileDao, ConsentRecordDao, AuditLogDao, CompanionHealthDao, AccountPrivacyDao và DAO danh mục                                                                 |
| Model            | `model/Account.java`, GuestProfile, HealthProfile, ConsentRecord, AuditLog và entity danh mục                                                                                                                              |
| DTO              | `dto/request/`: LoginRequest, RegisterRequest, HealthProfileRequest, CompanionHealthForm; `dto/response/`: AccountResponse, HealthProfileResponse, StaffAccountDto, AccountDataResponse                                    |
| View             | `web/views/auth/`, `web/views/health/`, `web/views/admin/`                                                                                                                                                               |
| Hạ tầng        | `filter/`, `util/`: trạng thái account, quyền, CSRF, locale, crypto, password, mail, DB pool                                                                                                                            |

Bản đồ trên không chứng nhận toàn bộ code tuân thủ ADR: MasterDataServlet còn dùng entity trực tiếp, AuthFilter gọi DAO; xem §11.

## 3. Dữ liệu

| Bảng                         | Hợp đồng quan trọng                                                                                                                          |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| `account`                   | email unique, password_hash nullable, account_type Guest/Staff, is_verified/is_active, failed_login_count/locked_until                           |
| `account_token`             | token_hash SHA-256, purpose, expires_at, is_used; SYNC thêm used_at nhưng DAO auth hiện đánh dấu bằng is_used                             |
| `role`, `account_role`    | Quan hệ nhiều–nhiều; login lấy một role qua getRoleName(), không chứng minh toàn hệ thống cưỡng chế một role                      |
| `guest_profile`             | account_id unique, thông tin cơ bản/giấy tờ; ensureGuestProfile() tạo nếu thiếu                                                          |
| `health_profile`            | category, condition_name, severity, notes_encrypted, consent và cờ xóa; SYNC thêm declaration_id và cho guest_profile_id NULL để khai hộ |
| `consent_record`            | consent_type, is_consented, timestamp, IP; có mở rộng companion. Account erasure còn UPDATE consent cũ                                      |
| `audit_log`                 | CHECK action chỉ CREATE/READ/UPDATE/DELETE; định danh và tóm tắt thao tác                                                                 |
| Booking/lưu trú/tài chính | booking, room_booking, room_booking_member, residence_declaration, folio, payment, booking_payment: sở hữu, eligibility và export             |
| Danh mục                     | villa_category, villa, amenity, villa_category_amenity, spa_service, retreat_package, menu_item và bảng cấu hình liên quan                  |

Token, cột lockout và account_sso_identity đã có trong schema hiện tại; bỏ giả định “chờ migration M1” của bản 1.0. Không dùng DDL đề xuất cũ để ghi đè schema, không cố định số bảng theo con số lịch sử 31.

Giá tiền dùng BigDecimal, ngày nghiệp vụ LocalDate, thời điểm LocalDateTime; DAO có chuyển Date/Timestamp ở biên JDBC. Mọi tên bảng/cột SQL giữ snake_case.

**Mã hóa:** EncryptionUtil dùng AES/GCM/NoPadding, IV ngẫu nhiên 12 byte, tag 128 bit, Base64 của `IV || ciphertext-with-tag`. AES_SECRET_KEY được đọc như byte UTF-8, không decode Base64; muốn AES-256 phải cấp 32 byte. Code còn khóa fallback. Notes được mã hóa, condition_name/severity còn bản rõ. Không mô tả toàn bộ hồ sơ đã mã hóa. Đổi khóa trực tiếp có thể khiến notes cũ không đọc được.

## 4. Authentication và password — UC01

### 4.1. Register/verify/resend

AuthServiceImpl.register() kiểm tra email bắt buộc, password policy và confirm. Verified email trùng bị từ chối; account unverified có thể được cập nhật tên/phone/password. Account mới active nhưng unverified, gán Guest.

Token verify gồm **10 ký tự chữ/số**, SecureRandom, hạn **16 phút**; DAO lưu SHA-256, purpose EMAIL_VERIFICATION. EmailUtil gửi link; service có thể log rồi bỏ qua lỗi gửi mail. Trang đăng ký thành công không chứng minh mail đã giao.

verifyEmail() tìm token chưa dùng/còn hạn, mark account verified rồi mark token used; không tạo authenticated session. resendOtp() là tên method gửi lại **link**, không phải OTP. verifyOtp() là stub false; route legacy xử lý link.

Lookup token hiện không lọc purpose; resend INSERT thêm token, không vô hiệu token cũ. Mark verified/consume là thao tác riêng, chưa one-time atomic khi request đồng thời. Register account/role/token cũng chưa chung transaction.

### 4.2. Password/reset

PasswordPolicy yêu cầu 8–32 ký tự, chữ hoa ASCII, chữ thường ASCII, số, ký tự ngoài chữ/số. Register/change dùng policy; reset servlet kiểm tra trước service. Không suy ra mọi method ghi password tự kiểm tra policy.

Mật khẩu mới hiện được lưu **bản rõ** vào password_hash trong register/change/reset. PasswordHasher kiểm tra cả BCrypt và legacy plaintext. Login kiểm tra mật khẩu thực tế, phân biệt hoa/thường, có tương thích trim khoảng trắng; không có master password vượt mật khẩu đang lưu.

POST /auth/set-demo-password hiện **410 Gone**, không đổi credential/không tạo session. Method service cùng mục đích còn tồn tại không chứng minh endpoint cũ vẫn sử dụng được.

issuePasswordResetLink() phân biệt UNKNOWN_EMAIL/NOT_VERIFIED/SENT, tạo token **32 ký tự chữ/số**, hạn **16 phút**, purpose SET_PASSWORD. Reset kiểm tra token → update password → mark used bằng lookup chung chưa tách purpose và chưa cùng transaction. ForgotPasswordServlet còn lưu devResetLink vào session; cần review ngoài dev. Lỗi email có thể bị bỏ qua.

### 4.3. Login/lockout

1. AccountDao.findByEmailOrRoleName() tìm email hoặc identifier role/demo fallback; không phải email-only.
2. Từ chối locked_until còn hạn, account inactive, email unverified.
3. Password sai gọi registerFailedLogin(accountId, 5, 15). DAO dùng UPDATE + OUTPUT inserted.locked_until để tăng count và khóa lần sai thứ năm trong 15 phút, gồm cả demo.
4. Password đúng gọi resetLoginFailures(), chỉ thành công khi không có khóa còn hiệu lực, rồi trả AccountResponse/role DB.

Service dùng thời gian JVM, DAO dùng SQL Server; cần đồng bộ đồng hồ. Test fake DAO không chứng minh tính đúng dưới cạnh tranh trên SQL Server.

## 5. Session, role và HTTP protection

LoginServlet hủy session cũ, tạo session mới, idle timeout **30 phút**.

| Key                | Hợp đồng                                                                                                      |
| ------------------ | ---------------------------------------------------------------------------------------------------------------- |
| accountId          | Integer                                                                                                          |
| role               | Chuỗi từ DB, không phải luôn tên enum                                                                      |
| user               | AccountResponse                                                                                                  |
| csrfToken          | UUID cho form                                                                                                    |
| guestProfileId     | Code ensure cho account không thuộc Admin/Manager, không chỉ Guest                                           |
| staffRole          | Nhánh Housekeeper/Maintenance; login còn nhận tham số phụ, không dùng thay role DB để kết luận quyền |
| lang/currentLang   | Ngôn ngữ giao diện, cùng cookie locale                                                                       |
| accountPrivacyCsrf | Token riêng do account settings tạo                                                                            |

RoleName hiện có GUEST, RECEPTIONIST, THERAPIST, CHEF, ADMIN, HOUSEKEEPER, MANAGER, MAINTENANCE. **ADMIN và MANAGER riêng biệt**, map Admin/Manager; không dùng quy ước cũ MANAGER → Admin. Enum không bao phủ mọi role string vận hành, ví dụ F&B Staff.

Admin dùng danh tính thật khi vào staff workspace. continue đi qua BookingContinuation.sanitize() và quyền đích. Admin/Manager về /admin/dashboard, Receptionist về /reception/dashboard, Housekeeper/Maintenance về workspace tương ứng; role khác về /dashboard để điều phối tiếp.

### 5.1. Filters/CSRF

Theo mapping web.xml: SecurityHeaders → Compression → StaticAsset → Locale → AccountStatus → Auth → các filter chuyên module → CsrfProtection. Không mô tả chuỗi filter dự kiến cũ như hiện trạng.

- AccountStatusFilter áp dụng toàn app, bỏ static: deactivate/xóa làm phiên bị hủy ở request động tiếp theo; lỗi DB trả 503. Không có invalidate mọi phiên tức thời.
- AuthFilter bảo vệ route được map: admin, account, reception, my-bookings và các route khác trong web.xml. Admin/Manager vào admin; Receptionist/Admin vào reception; Guest vào my-bookings. Filter còn gọi DAO kiểm tra account và bỏ qua lỗi DB; AccountStatus chạy trước.
- Health servlet/API có kiểm tra session/role riêng; không suy ra AuthFilter bao phủ /health/*.
- CsrfProtectionFilter hiện **csrf.mode=enforce**. Chỉ kiểm tra POST/PUT/PATCH/DELETE của path được liệt kê; thiếu config mặc định log. Có off/log/enforce.
- Account/health dùng _csrf; staff/master tự kiểm tra; companion dùng SpaCsrf. Privacy gửi csrfToken đối chiếu accountPrivacyCsrf. Checkout có token checkoutCsrf riêng. Không có một giao thức _csrf toàn hệ thống.

### 5.2. Logout — UC01A

GET/POST /auth/logout cùng qua guard nguồn request; cross-site bị bỏ qua và redirect dashboard. Hợp lệ thì invalidate phiên, có thể tạo phiên mới chỉ giữ lang rồi về login. Guard dùng Sec-Fetch-Site hoặc Referer/Host; thiếu cả hai vẫn cho qua. Không có logout all devices. GET /lang do cùng servlet xử lý ngôn ngữ/session/cookie.

## 6. Health, consent và RBAC — UC02

### 6.1. Hồ sơ chính chủ

HealthProfileServlet lấy guestProfileId từ session hoặc ensure theo account; hỗ trợ một mục/batch. Category chuẩn: PHYSICAL_CONDITION, FOOD_ALLERGY, DIETARY_PREFERENCE; alias được normalize không phải category mới trong schema.

| Method                                  | Hành vi                                                                               | Transaction                                                   |
| --------------------------------------- | -------------------------------------------------------------------------------------- | ------------------------------------------------------------- |
| saveProfile(request, operatorAccountId) | Bắt buộc consent, ghi consent, encrypt notes, insert health, audit CREATE            | DAO tự mở connection, chưa atomic                          |
| saveBatchProfiles(...)                  | Xóa category gửi lên, insert lại, consent HEALTH_AND_DIETARY_PROFILE, audit UPDATE | Cùng connection, commit/rollback service                     |
| deleteProfileItem(id, guestProfileId)   | Hard DELETE theo cả item/owner                                                        | Không password/eligibility/audit/withdrawal tại method này |

Batch rỗng trả về; chỉ category có trong request được thay thế. Không mô tả mọi lần lưu có hai consent độc lập HEALTH_DATA/DIETARY_DATA như thiết kế cũ.

Checkbox xác nhận chính trong health-profile-edit.jsp ban đầu bỏ trống, service kiểm tra lại. Checkbox companion consentSpa có thể dựng checked khi đã chia sẻ trước đó; đây là điểm cần review BR-04.

### 6.2. API đọc/ghi

GET /api/health/profile và /api/health/summary cùng trả JSON: status, role, guestProfileId, recordCount, data.

| Role                                | Theo code hiện tại                                                                                                        |
| ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| Guest                               | Profile chính mình; ID khác bị 403                                                                                      |
| Therapist                           | Thể chất và notes giải mã; fallback PHYSICAL                                                                           |
| Chef                                | Dị ứng/chế độ ăn, conditionNotes=null; fallback FOOD                                                                  |
| Admin                               | Hợp category staff; SQL kiểm tra account active + role Admin, consent_given=1, is_deleted=0; READ audit cùng transaction |
| Receptionist/Housekeeper            | 403                                                                                                                         |
| Manager/Maintenance/không hỗ trợ | Không tự kế thừa nhánh Admin ở API này; 403                                                                          |

**Giới hạn:** Therapist/Chef dùng findByCategory() chỉ lọc profile/category/is_deleted, chưa kiểm tra assignment therapist hoặc consent_given trong query đó. Không lấy bảo đảm của DAO spa/kitchen khác để mô tả API chung. READ audit ngoài nhánh Admin có thể bị bỏ qua khi lỗi; decrypt lỗi trả notes rỗng.

POST nhận **form parameters**, không JSON body: dataCategory, conditionName, severity, conditionNotes, consentGiven. Profile lấy theo session nhưng chưa có role Guest guard rõ như GET. Cả /summary cùng annotation nhận POST, trong khi exact CSRF path chỉ có /api/health/profile.

### 6.3. Companion health

CompanionHealthServlet chỉ nhận Guest và POST kiểm tra SpaCsrf. Form chọn bookingId/declarationId; service kiểm tra account/booking/bản khai, không tin ID gửi từ form. Health khai hộ liên kết declaration_id, không đồng nhất với guest account.

CompanionHealthForm chứa thể chất, dietary/allergy, notes, declarantName, confirmed, shareWithSpa. Service thay category, lưu chia sẻ thể chất/consent/audit cùng transaction. Audit có thể chứa tên người khai; cần review hạn chế PII.

Xóa mục, xóa người, xóa theo booking là ba hành vi khác nhau. Xóa toàn bộ có password/điều kiện hết lưu trú; không suy ra xóa mục có cùng điều kiện. Module 3 dùng thông tin thể chất được chia sẻ; Module 4 dùng nhãn/cảnh báo dietary/allergy companion, không lấy notes sức khỏe cho bếp.

## 7. Deletion và account privacy — UC05

### 7.1. Purge health chính chủ

POST /health/delete gọi DataDeletionService.permanentDelete(guestProfileId, accountId, password):

1. Đọc account; có password thì bắt buộc khớp. Account chưa có password hiện bỏ so sánh, không có SSO reauthentication 10 phút.
2. GuestProfileDao.hasActiveBookings() chặn booking profile đứng tên ở Pending/Confirmed/Checked-In; chưa kiểm tra member, hold expiry hoặc công nợ.
3. Transaction **hard DELETE** health, INSERT consent HEALTH_DATA_DELETION=false, INSERT audit DELETE, commit; lỗi rollback ba thao tác.

Không phải soft-delete + [deleted]. Password/eligibility kiểm tra trước transaction; chưa chống thay đổi điều kiện đồng thời. Service nhận hai ID nhưng không tự kiểm tra quan hệ owner; caller phải truyền đúng session identity.

### 7.2. Export PDF

POST /account/privacy, action=export, password, csrfToken. Identity chỉ lấy session user kiểu AccountResponse; không nhận account ID từ form. Khóa/verify account, export và audit READ cùng transaction. AccountDataPdf.render() trả application/pdf, attachment grand-haven-account-data.pdf, no-store/private.

PDF EN/VI có phân trang/font Unicode, chứa allowlist account/basic profile, booking/payment/folio thuộc account và consent. Loại password/token/giấy tờ/health records/khách khác. Không phải full database export, không có queue/email delivery.

### 7.3. Erase account

Cùng endpoint, action=delete, password, confirmed=yes, csrfToken. Service kiểm tra confirm trước khi mở transaction **SERIALIZABLE**, sau đó:

1. Lock/verify password thật, hỗ trợ BCrypt/legacy; không chấp nhận password thiếu/rỗng/placeholder.
2. Chỉ Guest không có staff role. Chặn booking/stay chưa kết thúc, member liên quan, folio chưa quyết toán/payment pending theo hasOutstandingStay().
3. Xóa health join trực tiếp guest_profile; UPDATE consent=false/bỏ IP; xóa trắng dữ liệu cơ bản/giấy tờ profile.
4. Xóa tokens/SSO identity/role links; anonymize email deleted-UUID@account.invalid/tên, bỏ phone/password, deactivate và reset lockout.
5. Audit DELETE cùng transaction; lỗi rollback và khôi phục isolation.

Giữ key account/profile, lịch sử booking/payment/residence. Không hứa xóa mọi bản khai lưu trú, backup hay health chỉ liên kết declaration_id của companion: DAO erase hiện chỉ xóa health qua guest_profile. Khai hộ dùng §6.3.

Controller hủy phiên hiện tại; phiên khác bị chặn ở request động kế tiếp. Xác nhận sai password 5 lần khóa privacy **5 phút trong session**, khác login lock 15 phút ở DB.

## 8. Staff và master data

### 8.1. UC03

StaffManagementServlet kiểm tra session/Admin hoặc Manager và _csrf ở POST. Search theo role/status/q; workspace role/view giữ danh tính Admin.

StaffService kiểm tra tên/email bắt buộc và email trùng. Chặn self-deactivate và đổi role/deactivate khiến không còn Admin/Manager active khác. Kiểm tra service chưa chứng minh chống hai request đồng thời làm mất admin cuối.

AccountDao.createStaffAccount() tạo Staff verified/active và role trong transaction DAO, **không password, không welcome email/link mời**. Không coi account mới là đã onboard/login được. Audit service ghi riêng sau DAO, chưa atomic.

Khóa therapist có lịch tới cần cảnh báo rồi confirmSpa=1; không tự hủy/phân công lại session spa. Đổi role DB chưa refresh role trong mọi session cũ; kiểm tra account active không thay thế refresh quyền.

### 8.2. UC04

| Tab       | itemType | Nội dung                                          |
| --------- | -------- | -------------------------------------------------- |
| villa     | villa    | Hạng villa, giá/capacity, amenities, ảnh/filter |
| inventory | unit     | Căn villa, số/hạng/active/paging                |
| spa       | spa      | Dịch vụ và trạng thái                         |
| retreat   | retreat  | Gói nghỉ và trạng thái                        |
| food      | food     | Menu item, Dining content/price/availability       |

Không có tab treatment room CRUD trong MasterDataServlet. Menu và deactivate villa đã có, không còn GAP dự kiến bản 1.0.

Service kiểm tra tên trùng, dữ liệu/giá theo loại. Villa/hạng có kiểm tra sử dụng/booking chưa hoàn tất. Nhiều nhánh deactivate category/spa/package **chặn** khi còn booking/service chưa xong dù chữ ký còn acknowledgeImpact; không mô tả “Vẫn lưu luôn được”. Bed and Breakfast cơ bản không deactivate được.

Upload qua ImageStorageService; controller giới hạn 5 MiB/file, 6 MiB/request. Master audit hiện best-effort, ghi riêng, có thể lỗi mà nghiệp vụ vẫn thành công.

## 9. Hợp đồng URL/phản hồi

Form dùng request parameters hoặc multipart; không coi toàn module là REST JSON. Form thường forward JSP/redirect khi lỗi, không có hệ mã M1-001… thống nhất.

| Method   | URL                                                | Hành vi                                       |
| -------- | -------------------------------------------------- | ---------------------------------------------- |
| GET/POST | /auth/register                                     | Register form/submit                           |
| GET/POST | /auth/login                                        | Login/session                                  |
| GET      | /auth/verify-email                                 | token verify                                   |
| GET/POST | /auth/verify-email-legacy                          | VerifyOtpServlet xử lý link, không OTP mới |
| GET/POST | /auth/forgot-password                              | Form/reset email                               |
| GET/POST | /auth/reset-password                               | token/newPassword/confirmPassword              |
| POST     | /auth/set-demo-password                            | 410 Gone                                       |
| GET/POST | /auth/logout                                       | Logout/guard nguồn                            |
| GET      | /lang                                              | Locale                                         |
| GET/POST | /account/settings, /account, /profile              | Contact/password                               |
| POST     | /account/privacy                                   | action export/delete, token riêng             |
| GET/POST | /health/profile, /health/profile/edit              | Xem/edit/save                                  |
| POST     | /health/profile/delete-item                        | Xóa mục chính chủ                          |
| POST     | /health/delete                                     | Purge health                                   |
| GET/POST | /api/health/profile, /api/health/summary           | JSON response, POST form input                 |
| GET/POST | /health/companions                                 | GET redirect edit; POST save                   |
| POST     | /health/companions/delete-item                     | Xóa dòng khai hộ                            |
| POST     | /health/companions/delete-guest                    | Xóa khai hộ một người                     |
| POST     | /health/companions/delete                          | Xóa theo booking                              |
| GET      | /admin/dashboard                                   | Tổng quan Admin                               |
| GET      | /admin/staff                                       | Search/workspace                               |
| POST     | /admin/staff/save, /admin/staff/toggle             | Save/status                                    |
| GET      | /admin/master-data                                 | Năm tab                                       |
| POST     | /admin/master-data/save, /admin/master-data/toggle | Save/status theo itemType                      |

Health API: 400 input, 401 thiếu session, 403 không có quyền, 500 lỗi xử lý; form có thể redirect login. Privacy dùng mã nội bộ PASSWORD_INCORRECT, CONFIRM_REQUIRED, STAFF_ACCOUNT, OUTSTANDING_STAY; companion dùng hc.err.*. Không đưa mã lỗi thiết kế chưa implement thành hợp đồng hiện tại.

## 10. Tích hợp, cấu hình và vận hành

M2 cung cấp booking/member/residence và auth continuation. M3 dùng session/health chia sẻ/master spa, tự quản lý assignment. M4 dùng menu availability và nhãn dietary/allergy/cảnh báo companion; không coi F&B là placeholder theo README cũ. M5/M6 dùng identity thật và filter riêng.

Không coi SessionUser/SessionRegistry/EmailService dự kiến của bản cũ là API đã tồn tại. Các event name trong audit details là metadata; không chứng minh có event bus/outbox/retry worker. Audit persistence thực không đồng nghĩa dashboard audit feed đang đọc DB; giao diện Admin còn sample alerts/event rows.

Java 17, Jakarta Servlet 6, Tomcat 10.1+, SQL Server/JDBC, Ant/NetBeans build.xml/nbproject; thư viện app web/WEB-INF/lib, test test/lib.

| Config                              | Theo code                                                                      |
| ----------------------------------- | ------------------------------------------------------------------------------ |
| GH_DB_URL/GH_DB_USER/GH_DB_PASSWORD | DbContext env, còn fallback hardcode, không fail-fast bắt buộc đủ env    |
| AES_SECRET_KEY                      | UTF-8 key, còn fallback; giữ khóa tương ứng dữ liệu cũ                |
| GH_SMTP_HOST/GH_SMTP_PORT           | SMTP config có default                                                        |
| SMTP_USERNAME/GH_SMTP_USER          | Thứ tự env username, sau đó còn config/property                           |
| SMTP_PASSWORD/GH_SMTP_PASSWORD      | Thứ tự env password, không ghi giá trị vào tài liệu/log                |
| RESEND_API_KEY                      | Provider tùy chọn được EmailUtil hỗ trợ; xem nhánh chọn mail provider |
| csrf.mode                           | Context param hiện enforce                                                    |
| spa.devLogin.enabled                | Hiện false                                                                    |

DB mới dùng resort.sql; DB có sẵn xem resort_sync_existing_db.sql và backup trước. Không chạy SQL trong lần sửa tài liệu này. Clean and Build/deploy WAR theo context thực tế; env phải tới process Tomcat.

Smoke test trên môi trường giả lập/cô lập: DB/schema, email tới hộp thư thử, verify/reset, session/CSRF, health/consent/role, các nhánh deletion và CRUD. Không có benchmark/SLA đã đo trong lần đối chiếu này; các mốc thời gian token/session không phải kết quả hiệu năng.

Rollback ứng dụng dùng WAR/config trước tương thích schema, giữ khóa mã hóa. Không đưa DROP/migration đảo ngược giả định vào runbook. Khôi phục backup phải có quy trình xử lý dữ liệu đã yêu cầu xóa, không tự đưa dữ liệu ấy trở lại phục vụ. Ranh giới rollback nghiệp vụ theo transaction từng luồng ở trên.

## 11. Sai lệch và giới hạn cần xử lý

Đây là kết quả đọc code, không phải mã UC/BR mới hoặc thay đổi code đã hoàn tất.

| Vấn đề                                                             | Bằng chứng/ý nghĩa                                                              |
| --------------------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| Password mới bản rõ                                                | AuthServiceImpl/AccountServiceImpl; không công bố BCrypt đồng nhất            |
| Token chưa tách purpose/thu hồi cũ/consume atomic                 | AccountDaoImpl và service auth/account; cần thử chéo purpose/replay/race        |
| Register nhiều bước không atomic                                  | Account/role/token/profile có thể dở dang khi lỗi                               |
| Secret fallback                                                       | DbContext/EncryptionUtil; chưa đạt secret config bắt buộc                      |
| Audit một số luồng ghi riêng/bỏ qua lỗi                         | Single health, READ thường, staff/master; chưa đạt toàn bộ ADR rule 9        |
| Health API Therapist/Chef thiếu consent/assignment SQL               | findByCategory; phạm vi đọc rộng hơn BR-03 mong muốn                          |
| API POST role guard/summary CSRF                                      | HealthProfileApiServlet/CsrfProtectionFilter; kiểm tra từng alias                 |
| Xóa từng mục khác purge                                           | Không đủ password/booking/audit/withdrawal như xóa toàn bộ                   |
| Purge health kiểm tra trước transaction/bỏ password khi chưa có | DataDeletionServiceImpl; owner/member/race cần bổ sung review                     |
| Consent không đồng nhất/append-only                               | Các loại khác nhau; account erase UPDATE lịch sử                               |
| consentSpa có thể tick sẵn                                         | health-profile-edit.jsp; review BR-04 riêng                                        |
| Admin/Manager khác quyền                                            | RoleName/API health/AuthFilter; không suy ra union quyền cho Manager              |
| Quyền session/admin cuối                                            | Role session cũ chưa refresh; check admin cuối chưa atomic                      |
| Layer/DTO                                                             | MasterDataServlet entity, AuthFilter DAO; chưa hoàn toàn ADR                     |
| PII/error output                                                      | Companion audit có declarant; một số servlet trả exception message; cần review |
| Admin sample dashboard                                                | Không coi sample count/audit rows là dữ liệu thật                              |

## 12. Kiểm thử hợp nhất

Thay file TDD riêng bằng nội dung dưới để chỉ giữ một Technical Specification. Các giả định TDD 1.0 như SSO/SessionRegistry/thời hạn cũ không phải test đã implement.

### 12.1. Test source hiện có

Đường dẫn tính từ test/com/grandhaven/:

| Nhóm            | Bằng chứng                                                                                                                                                   |
| ---------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Password/lockout | service/impl/AccountPasswordCheckTest.java, AccountPasswordPolicyTest.java, AuthLockoutTest.java                                                               |
| Privacy          | service/impl/AccountPrivacyServiceTest.java, controller/auth/AccountPrivacyServletTest.java, filter/AccountStatusFilterTest.java, util/AccountDataPdfTest.java |
| Health/companion | service/impl/HealthIdentityServiceTest.java, CompanionHealthServiceImplTest.java, CompanionHealthEmptyStayTest.java                                            |
| Master           | service/impl/MasterDataAvailabilityTest.java                                                                                                                   |

AuthLockoutTest.java chưa tracked theo git status khi bắt đầu; không coi đã merge/CI chạy. Có cả test JUnit và entrypoint main; không mặc định ant test chạy tất cả. Dùng runner/classpath phù hợp. Lần cập nhật này **chưa chạy test Java**, không ghi PASS/coverage suy đoán.

### 12.2. Kịch bản nghiệm thu cần chạy

| Kịch bản           | Cần quan sát/kiểm tra                                                                          |
| -------------------- | ------------------------------------------------------------------------------------------------- |
| Register             | Policy/confirm, verified duplicate, cập nhật unverified, lỗi giữa các bước                 |
| Verify/reset/resend  | Hạn 16 phút, sai/expired/used, chéo purpose, token cũ, request đồng thời                   |
| Password             | BCrypt/plaintext đúng, sai hoa/thường/rỗng/hash lỗi, không master bypass                   |
| Lockout              | Sai lần 5 khóa 15 phút kể cả demo, hết hạn đếm lại, race SQL Server                     |
| Session/logout       | Phiên mới sau login, session cũ vô hiệu, cross-site, các thiết bị khác                   |
| Deactivate/DB outage | Chặn request động tiếp theo, AccountStatus 503                                                |
| CSRF                 | Thiếu/sai token từng route/alias, summary POST, các loại token riêng                         |
| Consent              | Không tick không ghi; timestamp; companion consentSpa                                           |
| Crypto               | Notes không plaintext, round-trip khóa test, sai khóa/dữ liệu hỏng                          |
| Owner/RBAC           | Guest không xem/xóa người khác; staff category/assignment/consent; Admin/Manager             |
| Batch transaction    | Lỗi health/consent/audit rollback cả category replacement                                       |
| Purge                | Password/eligibility, owner/member/race, hard delete + withdrawal + audit                         |
| Companion            | Booking/declaration không thuộc account, consent/share, tách delete mục/người/booking       |
| PDF                  | Identity từ session, password/CSRF, EN/VI/phân trang, allowlist/no sensitive fields             |
| Account erase        | Chặn staff/thiếu confirm/stay/folio/payment; anonymize; rollback audit; session revoke          |
| Staff                | Duplicate/self-deactivate/admin cuối/role refresh; account mới chưa có password               |
| Master               | Năm tab CRUD/status, duplicate/price/impact, villa đang dùng/gói cơ bản, catalog cập nhật |

Chỉ kết luận đã kiểm chứng khi có lệnh, môi trường và kết quả thực tế. Phân biệt test fake với tích hợp SQL Server/SMTP/trình duyệt; ghi nhận hoặc xử lý §11 trước nghiệm thu.

## 13. Quy tắc bảo trì

Đọc ADR/Coding Convention/schema trước sửa Java/JSP/SQL. Giữ Service/DAO interface, DTO ở biên Controller, PreparedStatement, BigDecimal/java.time; JSP không scriptlet, escape dữ liệu động. Dùng mã UC/BR requirement, không lấy comment sai làm chuẩn. Health/consent/audit cần chung transaction, quyền cần route và SQL. Không log password/token/health/giấy tờ; không sửa requirement để che sai lệch.

Thay hợp đồng phải cập nhật tài liệu/test/changelog. Theo nhánh docs/fix/feat và Conventional Commits; không commit/push/merge trực tiếp main.
