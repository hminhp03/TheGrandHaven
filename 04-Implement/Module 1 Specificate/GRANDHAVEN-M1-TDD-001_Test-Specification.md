# TEST-DRIVEN DEVELOPMENT SPECIFICATION
# Module 1 — Authentication & Sensitive Health Profile

**Document ID:** `GRANDHAVEN-M1-TDD-001`
**Version:** `1.0`
**Date:** `2026-10-06`
**Status:** `Draft`
**Standard:** ISO/IEC/IEEE 29119-3:2021 — Test Documentation
**Author:** `Võ Quang Trường — soạn thảo`
**Reviewed by:** `[ ] Pending — Team Lead G4`
**DPO Sign-off:** `[ ] Pending`
**Approved by:** `[ ] Pending`
**Classification:** `Internal — Confidential`

**References:**

- `GRANDHAVEN-M1-IMP-001_Technical-Specification.md` — đặc tả kỹ thuật (cùng thư mục). Mọi "§" trong tài liệu này trỏ về file đó.
- `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` §3 — UC01, UC01A, UC02, UC03, UC04, UC05
- `02-Requirement/Business_Rules.md` — BR-03, BR-04, BR-05; Data BR #1, #2, #3, #4, #5, #9
- `02-Requirement/AD_Module1/AD_Module1.1…1.8`, `02-Requirement/WF/WF01_Guest_Onboarding_Health_Profile.puml`
- `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md` v2.1
- Nghị định 356/2025/NĐ-CP; GDPR; OWASP ASVS v4.0.3

> **Quy ước TDD:** viết test (`*Test.java`, `*IT.java`, `*E2E.java`) → chạy → xác nhận FAIL 🔴 → implement → PASS 🟢 → refactor 🔵.
> Không đánh dấu ✅ khi `ant test` chưa xanh. Dữ liệu test **SYNTHETIC** hoàn toàn — email, họ tên, ghi chú y tế trong fixture là giả; khoá mã hoá test **không bao giờ** dùng cho môi trường thật.
> Template `00-Policy/PHASE-4_Test-Spec.md` viết cho TypeScript/Prisma; tài liệu này theo **nội dung** của template, đổi sang Java 17 / JUnit 5 / JDBC cho đúng stack dự án.

---

## CHANGELOG

> **Policy 4.4 — Immutable History.**

| Ngày | Người thực hiện | Nội dung |
|------|-----------------|----------|
| 2026-10-06 | Võ Quang Trường | Khởi tạo — TDD spec cho Module 1 theo `GRANDHAVEN-M1-IMP-001`: xác thực, phiên, CSRF, hồ sơ sức khoẻ có đồng ý, quyền xoá, nhân viên, master data, hợp đồng dùng chung |

---

## MỤC LỤC

1. [Thông tin Module](#1-thông-tin-module)
2. [Logic Issues Resolved](#2-logic-issues-resolved)
3. [Test Design Specification](#3-test-design-specification)
4. [Test Case Specification](#4-test-case-specification)
5. [Red-Green-Refactor Tracker](#5-red-green-refactor-tracker)
6. [Entry / Exit Criteria](#6-entry--exit-criteria)
7. [Rollback Plan](#7-rollback-plan)
8. [CASE 2.0 Anti-Pattern Detection](#8-case-20-anti-pattern-detection)

---

## 1. Thông tin Module

| Field | Value |
|-------|-------|
| **Feature / Gap ID** | `M1-ALL` (UC01, UC01A, UC02, UC03, UC04, UC05 + hạ tầng chung §8.4) |
| **Module** | Module 1 — Authentication & Sensitive Health Profile (Identity, Consent & Reference Data) |
| **Spec gốc** | `GRANDHAVEN-M1-IMP-001` |
| **Priority** | 🔴 P0 (`AuthFilter`, `CsrfFilter`, phiên, `EncryptionUtil`, UC02 đồng ý, UC05 xoá — mọi module phụ thuộc) · 🟠 P1 (UC01 đăng ký / khoá / SSO, UC03) · 🟡 P2 (UC04) |
| **Data Classification** | `Sensitive-PII` (sức khoẻ, đồng ý) · `PII` · bí mật (hash, token, khoá) |
| **Compliance Scope** | NĐ 356/2025 (Điều 4, 6) · GDPR Art. 5.1(c), 7, 17, 25, 32 · OWASP ASVS V2, V3, V4 |
| **Upstream Dependencies** | SYS-03 Google (stub FX-009), SMTP (stub FX-008), Module 2 (`BookingDao.hasActiveOrUpcomingForGuest`, bảng `booking`, `room_booking_member`), Module 3 (`spa_session` cho Q-IMPACT, Q-HEALTH) |
| **Downstream Consumers** | **Mọi module** — TC-UNIT-001, TC-UNIT-002, TC-UNIT-008, TC-INT-010 là hợp đồng mà M2–M6 dựa vào |

### 1.1 AI Generation Context (CASE 2.0)

| Field | Value |
|-------|-------|
| **AI Assisted?** | `Yes` |
| **Constraint Source** | `GRANDHAVEN-M1-IMP-001` §17.2, `ADR-001 §AI Prompt Constraint` |
| **Constraints Injected** | C1–C10 (§17.1 của spec) |
| **Model** | Claude (claude-opus-5-5) |
| **Trust Level** | `T2 → T3 (pending Red Gate)` |

---

## 2. Logic Issues Resolved

> Test encode **hành vi đã sửa**. Chi tiết đầy đủ ở §0.3 của spec.

| # | Spec gốc | Thực tế / quyết định | Fix áp dụng trong test |
|---|----------|----------------------|------------------------|
| L1 | UC01 "verifies the token" — không có chỗ lưu | `account_token`, chỉ lưu SHA-256, một lần, 24h | TC-UNIT-007, TC-UNIT-012, TC-INT-001, TC-INT-002 |
| L2 | EF01-3 khoá 5 lần / 15′ — không có cột | `failed_login_count`, `locked_until`, một câu `UPDATE` | TC-UNIT-009, TC-INT-003, TC-E2E-002 |
| L3 | AF01-1 "creates/links account" | Google OIDC; liên kết khi `email_verified`; claim tài khoản chưa xác minh; nhân viên không SSO | TC-UNIT-010, TC-UNIT-021, TC-INT-005 |
| L4 | UC03 "temporary password" qua email | Link `SET_PASSWORD` 72h | TC-UNIT-012 #6–#8, TC-UNIT-016 #1, TC-E2E-008 |
| L5 | Role `MANAGER`/`THERAPIST` trong code, `Admin`/`Spa Therapist` trong DB | `RoleName` ánh xạ hai chiều; session lưu tên enum | TC-UNIT-008, TC-UNIT-020 |
| L6 | `account_role` nhiều–nhiều | Đúng 1 role / tài khoản | TC-UNIT-016 #2, Q-V2 |
| L7 | "Encrypt sensitive fields" vs M3/M4 cần lọc theo `condition_name` | Nhãn chuẩn bản rõ + ghi chú mã hoá | TC-UNIT-013, TC-INT-006, TC-INT-010 |
| L8–L10 | Đồng ý "with timestamp"; hai loại; ô không tick sẵn | `consent_record` chỉ INSERT; `HEALTH_DATA` / `DIETARY_DATA`; tick lại mỗi lần lưu; kiểm ở Service | TC-UNIT-014, TC-INT-006, TC-E2E-004 |
| L11 | UC05 "permanently" vs Data BR #4 "soft-deleted" | Xoá mềm + xoá trắng | TC-UNIT-015, TC-INT-008, Q-V4 |
| L12 | "No active/upcoming bookings" | Người đặt **hoặc** thành viên; `Pending` còn hạn, `Confirmed`, `Checked-In` | TC-UNIT-015 #5, TC-INT-009 |
| L13 | "Confirms by entering password" — SSO không có mật khẩu | Đăng nhập lại ≤ 10′ + cụm `DELETE` | TC-UNIT-015 #3, #4 |
| L14 | EF03-2 "delete last admin" | Chặn vô hiệu / hạ role làm 0 quản lý; chặn tự vô hiệu | TC-UNIT-016, TC-INT-007 |
| L15 | "Revokes all sessions" | `SessionRegistry.invalidateAll()` sau commit | TC-UNIT-019, TC-E2E-008 |
| L17–L19 | Ngừng bán; cảnh báo ảnh hưởng; trùng tên | `is_active` / `Maintenance`; `M1-015` + `acknowledgeImpact`; `M1-016`; `M1-023` | TC-UNIT-017, TC-UNIT-018, TC-INT-011, TC-E2E-009 |
| L20, L21 | Login "Email or Member ID"; form First/Last/Country | Chỉ email; `full_name`, E.164, `nationality` | TC-UNIT-011, TC-UNIT-023 |
| L22 | `dal/DBContext.java` chứa `sa` / `123` | `DbContext` đọc `GH_DB_*` | §6 Entry, §11.4 spec (grep) |
| L23 | Chưa có CSRF | `CsrfFilter`, `_csrf` | TC-UNIT-002, TC-E2E-006 |
| L25 | Seed không có tài khoản quản lý | M1-MIG-001 tạo từ biến `ADMIN_*` | TC-INT-013 |
| L26 | Tài khoản `SYSTEM` của M2 | Không hiện ở danh sách nhân viên | TC-INT-012 |
| Bản mẫu §6.7 | `rule[1].contains(userRole)`, không đổi session id | `Set<RoleName>`, `matches()`, mặc định đóng, đổi id | TC-UNIT-001, TC-UNIT-020, TC-E2E-001 |

---

## 3. Test Design Specification

### TDS-01 — Scope

```
Module 1 — cac tang duoc kiem thu:
├── Pure logic (khong DB, khong mock)          AuthorizationRules / AuthFilter.decide, SafeRedirect, PasswordHasher, PasswordPolicy,
│                                              EncryptionUtil, TokenGenerator, RoleName, HealthCatalog, MasterDataValidator,
│                                              AuditDetails, MiniJson, ValidationUtil
├── Filter / Session (Mockito mock Servlet API) AuthFilter, CsrfFilter, SessionManager, SessionRegistry
├── Service (Mockito mock DAO, Clock co dinh)   AuthServiceImpl, HealthProfileServiceImpl, StaffAccountServiceImpl, MasterDataServiceImpl
├── Integration client (HTTP gia lap)           HttpGoogleOidcClient voi HttpServer JDK tren cong ngau nhien
├── DAO + Integration (SQL Server _Test)        token, khoa dang nhap, SSO, ho so suc khoe, xoa, quan ly cuoi cung,
│                                              cau SQL cho M2/M3/M4, master data, migration
└── E2E / Security (HTTP vao Tomcat test)       dang ky → xac minh → dang nhap, khoa, dang xuat, o dong y, RBAC, CSRF,
                                               UC05, UC03 thu hoi session, UC04, XSS / open redirect / log
```

**Công cụ:** JUnit 5.10, Mockito 5 (`mockito-inline` cho `HttpSession`), `java.time.Clock.fixed()`, `CountDownLatch` + `ExecutorService` cho test đồng thời (mỗi luồng **một connection riêng**), JDBC tới `TheGrandHaven_Test`, `com.sun.net.httpserver.HttpServer` (JDK) giả lập Google, `java.net.http.HttpClient` (JDK 17) + `CookieManager` cho E2E. Thư mục test NetBeans: `05-Development/TheGrandHeaven/test/` *(tên thư mục project hiện là `TheGrandHeaven`)*.

### TDS-02 — Test Basis

| Source | Items Derived |
|--------|---------------|
| UC01 (bước 1–6, AF01-1, AF01-2, EF01-1..4) + AD 1.1, 1.2 | Đăng ký, xác minh, gửi lại, đăng nhập, khoá, SSO, dự phòng khi SSO lỗi |
| UC01A (bước 1–5, AF01A-1, AF01A-2, EF01A-1, EF01A-2) + AD 1.3 | Huỷ phiên, xoá cookie, không dùng lại phiên, đăng xuất lặp |
| UC02 (bước 1–7, AF02-1, AF02-2, EF02-1, EF02-2) + AD 1.4, WF01 | Ô đồng ý trống, đồng ý theo phần, danh mục, mã hoá, rollback |
| UC03 (bước 1–6, AF03-1, AF03-2, EF03-1, EF03-2) + AD 1.5, 1.6 | Tạo, sửa, vô hiệu, mời, quản lý cuối cùng, thu hồi phiên |
| UC04 (bước 1–6, AF04-1, AF04-2, EF04-1) + AD 1.7 | 5 loại master data, danh mục, cảnh báo, ngừng bán |
| UC05 (bước 1–6, AF05-1, EF05-1, EF05-2) + AD 1.8 | Xác minh lại, chọn phần, chặn khi còn booking, xoá trắng, audit |
| BR-03, BR-04, BR-05; Data BR #1, #2, #3, #4, #5, #9 | Ràng buộc nghiệp vụ |
| ADR-M1-001…009, spec §5.2.3, §6.9, §8.4, §9.1, §10 | Kiến trúc, SQL, trạng thái, hợp đồng, rule URL, mã lỗi |

### TDS-03 — Test Conditions and Coverage Items

| Condition ID | Điều kiện | Coverage Item | Test Cases |
|--------------|-----------|---------------|------------|
| TC-COND-001 | URL chỉ mở cho đúng role; mặc định đóng; thứ tự rule | `AuthorizationRules`, `AuthFilter.decide()` | TC-UNIT-001, TC-E2E-005 |
| TC-COND-002 | Mọi `POST` có CSRF token đúng | `CsrfFilter` | TC-UNIT-002, TC-E2E-006 |
| TC-COND-003 | Phiên mới khi đăng nhập; huỷ đúng khi đăng xuất / vô hiệu hoá | `SessionManager`, `SessionRegistry` | TC-UNIT-019, TC-UNIT-020, TC-E2E-001, TC-E2E-003, TC-E2E-008 |
| TC-COND-004 | Mật khẩu băm chậm, có salt; chính sách mật khẩu | `PasswordHasher`, `PasswordPolicy` | TC-UNIT-004, TC-UNIT-005 |
| TC-COND-005 | Đăng nhập: không lộ tài khoản; khoá 5 / 15′ chính xác kể cả đồng thời | `AuthServiceImpl.login()`, Q-FAIL | TC-UNIT-009, TC-INT-003, TC-E2E-002 |
| TC-COND-006 | Token một lần, chỉ lưu hash, hết hạn, gửi lại có giới hạn | `TokenGenerator`, `AccountTokenDao` | TC-UNIT-007, TC-UNIT-012, TC-INT-001, TC-INT-002 |
| TC-COND-007 | Đăng ký đúng dữ liệu, email duy nhất không phân biệt hoa thường | `register()`, `UQ_account_email` | TC-UNIT-011, TC-UNIT-023, TC-INT-001, TC-INT-004 |
| TC-COND-008 | SSO an toàn: state / nonce / email_verified / claim / nhân viên | `completeSso()`, `HttpGoogleOidcClient` | TC-UNIT-010, TC-UNIT-021, TC-INT-005 |
| TC-COND-009 | Mã hoá ghi chú đúng, phát hiện bị sửa | `EncryptionUtil` | TC-UNIT-006, TC-INT-006, Q-V7 |
| TC-COND-010 | Không lưu khi chưa đồng ý; ô đồng ý không tick sẵn | `saveSection()`, JSP | TC-UNIT-014, TC-E2E-004 |
| TC-COND-011 | Danh mục và ràng buộc mục hồ sơ | `HealthCatalog` | TC-UNIT-013, Q-V5 |
| TC-COND-012 | Lưu một phần thay thế nguyên tử, không chạm phần kia | `saveSection()`, Q-WIPE | TC-UNIT-014, TC-INT-006 |
| TC-COND-013 | Xoá: xác minh lại, chặn khi còn booking, xoá trắng, rút đồng ý, idempotent | `eraseCategories()`, Q-ACTIVE-STAY-GUEST | TC-UNIT-015, TC-INT-008, TC-INT-009, TC-E2E-007 |
| TC-COND-014 | Không bao giờ 0 quản lý; actor còn quyền; đúng 1 role | `StaffAccountServiceImpl` | TC-UNIT-016, TC-INT-007, TC-INT-012 |
| TC-COND-015 | Master data hợp lệ, khớp danh mục M3/M4, cảnh báo ảnh hưởng | `MasterDataValidator`, `MasterDataServiceImpl` | TC-UNIT-017, TC-UNIT-018, TC-INT-011, TC-E2E-009 |
| TC-COND-016 | Câu SQL cho module khác chỉ trả đúng phạm vi dữ liệu | `HealthProfileDao` (Q-HEALTH, Q-OWN, Q-KITCHEN, Q-HEALTH-FLAG) | TC-INT-010 |
| TC-COND-017 | `audit_log` / log không chứa nội dung nhạy cảm | `AuditDetails`, logging | TC-UNIT-022, TC-E2E-010, Q-V9 |
| TC-COND-018 | Không open redirect, không XSS | `SafeRedirect`, JSP | TC-UNIT-003, TC-E2E-010 |
| TC-COND-019 | Migration đúng, idempotent, gỡ được; bootstrap quản lý | M1-MIG-001 | TC-INT-013 |
| TC-COND-020 | Chuẩn hoá đầu vào (email, phone, role DB) | `ValidationUtil`, `RoleName` | TC-UNIT-008, TC-UNIT-023 |

### TDS-04 — Test Techniques

| Technique (ISO 29119-4) | Áp dụng | Lý do |
|-------------------------|---------|-------|
| Equivalence Partitioning | Đường dẫn public / có rule / không rule; role 6 + chưa đăng nhập; tài khoản Guest đã / chưa xác minh / SSO-only / Staff / vô hiệu; loại dữ liệu sức khoẻ 3; loại master data 5 | Mỗi lớp đi một nhánh khác |
| Boundary Value Analysis | Mật khẩu 7 / 8 / 32 / 33; lần sai 4 / 5 / 6; `locked_until` = now ± 1s; token `expires_at` = now ± 1s; ghi chú 1000 / 1001; mục 20 / 21; xác minh lại 10′ ± 1s; `deposit_percentage` 0 / 100 / 100.01; Σ `quantity` = `included` − 1 / = / + 1 | Lỗi `<` / `<=` là lỗi phổ biến nhất ở khoá, hạn token, giới hạn |
| State Transition Testing | Tài khoản (Unverified / Active / Locked / Deactivated — §6.9); token (Active / Used / Revoked / Expired); dòng hồ sơ (Active → Wiped); đồng ý (None / Given / Withdrawn) | Bảng đầy đủ, kể cả chuyển tiếp **cấm** |
| Decision Table | `login()` 9 nhánh; `completeSso()` 8 nhánh; quản lý cuối cùng (target là manager? × hành động × actor = target? × số manager khác) | Thứ tự kiểm tra quyết định thông báo nào được trả |
| Concurrency | 10 luồng / 1 token; 10 luồng sai mật khẩu; 2 callback SSO / 1 email; 2 quản lý vô hiệu nhau; 2 tab lưu cùng phần | Khoá DB, câu nguyên tử |
| Error Guessing | Sửa token 1 ký tự; `next=//evil.com`; `<script>` trong tên / ghi chú; `guestProfileId` giả; form từ origin khác; mã hoá sai khoá; `' OR 1=1 --` trong tìm nhân viên | Vector tấn công thực tế |

### TDS-05 — Test Data Requirements (SYNTHETIC)

| Fixture ID | Type | Value | Mục đích |
|------------|------|-------|----------|
| `FX-001` | DB seed tài khoản | Bảng FX-001 | Khách, nhân viên, quản lý, `SYSTEM` |
| `FX-002` | DB seed hồ sơ sức khoẻ + đồng ý | Bảng FX-002 | UC02, UC05, câu SQL cho M3/M4 |
| `FX-003` | DB seed token + SSO | Bảng FX-003 | Xác minh, đặt mật khẩu, claim |
| `FX-004` | DB seed master data | Bảng FX-004 | UC04, Q-IMPACT |
| `FX-005` | DB seed booking / thành viên / phiên spa / đơn ăn | Bảng FX-005 (cần M2-MIG-001, M3-MIG-001, M4-MIG-001) | EF05-1, Q-ACTIVE-STAY-GUEST, Q-IMPACT, Q-HEALTH |
| `FX-006` | `Clock` | `CLOCK_NOW = 2026-10-06T02:00:00Z` (= 06/10/2026 09:00 giờ VN), zone `Asia/Ho_Chi_Minh`; `clockPlus(Duration)` | Thời gian cố định |
| `FX-007` | Cấu hình + khoá | `AuthPolicyConfig.defaults()` nhưng `passwordIterations = 1000` (test nhanh); `TEST_KEY` = 32 byte `0x01…0x20`, Base64 `AQIDBAUGBwgJCgsMDQ4PEBESExQVFhcYGRobHB0eHyA=` | Băm / mã hoá có thể lặp lại |
| `FX-008` | Stub `EmailService` | `RecordingEmailService`: ghi `(method, to, link)` vào danh sách; `failNext = true` → ném `EmailDeliveryException` | Gửi sau commit, lấy link trong E2E |
| `FX-009` | Stub `GoogleOidcClient` | `ScriptedGoogleOidcClient`: `isConfigured()` cấu hình được; `exchange()` trả `SsoIdentity` đã định sẵn hoặc ném `SsoProviderException` | AF01-1, EF01-4 |
| `FX-010` | HTTP harness | `CsrfAwareClient`: `GET` trang, đọc `name="_csrf" value="…"`, giữ cookie; `loginAs(email, password, portal)` | E2E |

**FX-001 — tài khoản** (mật khẩu chung `Haven2026!` băm với 1000 vòng trừ khi ghi khác)

| account_id | guest_profile_id | Họ tên / email | Loại / role DB | Trạng thái | Ghi chú |
|------------|------------------|----------------|----------------|-----------|---------|
| 1 | 1 | Jane Guest / `jane@guest.com` | Guest / `Guest` | verified, active | Seed — đặt mật khẩu trong fixture; người đặt B-1 `Confirmed` |
| 42 | 17 | Lan Tran / `lan.tran@mail.com` | Guest / `Guest` | verified, active | Hồ sơ đầy đủ, **không** booking |
| 43 | 18 | Uma Unverified / `uma@mail.com` | Guest / `Guest` | **`is_verified = 0`**, active | Có mật khẩu — kịch bản claim SSO |
| 44 | 19 | Sam SsoOnly / `sam@mail.com` | Guest / `Guest` | verified, active, **`password_hash = NULL`** | Đã liên kết Google `sub-sam-001` |
| 45 | 20 | Dee Disabled / `dee@mail.com` | Guest / `Guest` | verified, **`is_active = 0`** | |
| 46 | 21 | Max Member / `max@mail.com` | Guest / `Guest` | verified, active | Thành viên đã gắn của B-60 `Checked-In` |
| 47 | 22 | Pia Pending / `pia@mail.com` | Guest / `Guest` | verified, active | Người đặt B-61 `Pending` còn hạn |
| 48 | 23 | Eli Expired / `eli@mail.com` | Guest / `Guest` | verified, active | Người đặt B-62 `Pending` **hết** hạn, B-63 `Checked-Out`, B-64 `Cancelled` |
| 2 | — | Sarah Therapist / `sarah@staff.com` | Staff / `Spa Therapist` | verified, active | Seed — đặt mật khẩu |
| 3 | — | Robert Receptionist / `robert@staff.com` | Staff / `Receptionist` | verified, active | Seed |
| 4 | — | Marco Chef / `marco@staff.com` | Staff / `Chef` | verified, active | Seed |
| 5 | — | Elena Housekeeper / `elena@staff.com` | Staff / `Housekeeper` | verified, active | Seed |
| 7 | — | Mona Manager / `mona@grandhaven.vn` | Staff / `Admin` | verified, active | Quản lý A |
| 8 | — | Ben Manager / `ben@grandhaven.vn` | Staff / `Admin` | verified, active | Quản lý B |
| 52 | — | Nora Newstaff / `nora@grandhaven.vn` | Staff / `Spa Therapist` | **`is_verified = 0`, `password_hash = NULL`** | Đã được mời (FX-003 T-NORA) |
| 900 | — | SYSTEM / `system@thegrandhaven.local` | Staff / **không role** | `is_active = 0` | DEP-M2-4 |

**FX-002 — hồ sơ sức khoẻ và đồng ý** (ghi chú mã hoá bằng `TEST_KEY` khi seed qua `M1Fixtures.seedHealth()`)

| health_profile_id | gp | `data_category` | `condition_name` | `severity` | Ghi chú (bản rõ trước mã hoá) | `is_deleted` |
|-------------------|----|-----------------|------------------|------------|-------------------------------|--------------|
| 301 | 17 | `PHYSICAL_CONDITION` | `Lower Back Pain` | `Moderate` | "Đau khi nằm sấp quá 20 phút" | 0 |
| 302 | 17 | `FOOD_ALLERGY` | `Peanut` | `Severe` | "Mang theo EpiPen" | 0 |
| 303 | 17 | `DIETARY_PREFERENCE` | `Vegan` | `NULL` | — (`''`) | 0 |
| 304 | 17 | `FOOD_ALLERGY` | `[deleted]` | `NULL` | `''`, `deleted_at = 2026-09-01` | 1 |
| 311 | 1 | `FOOD_ALLERGY` | `Shellfish` | `Mild` | — | 0 |
| 321 | 21 | `PHYSICAL_CONDITION` | `Recent Injury` | `Severe` | "Bong gân cổ chân trái" | 0 |

| consent_record | gp | `consent_type` | `is_consented` | `consent_timestamp` |
|----------------|----|----------------|----------------|---------------------|
| 401 | 17 | `HEALTH_DATA` | 1 | 2026-09-10 08:00 |
| 402 | 17 | `DIETARY_DATA` | 1 | 2026-09-10 08:01 |
| 403 | 1 | `DIETARY_DATA` | 1 | 2026-09-20 10:00 |
| 404 | 21 | `HEALTH_DATA` | 1 | 2026-10-01 09:00 |

**FX-003 — token và SSO** (raw token cố định để test; DB lưu `sha256Hex(raw)`)

| Tên | account | `purpose` | raw (43 ký tự) | `created_at` | `expires_at` | `used_at` |
|-----|---------|-----------|-----|--------------|--------------|-----------|
| T-UMA | 43 | `VERIFY_EMAIL` | `uma-verify-00000000000000000000000000000001` | 06/10 08:00 | 07/10 08:00 | NULL |
| T-UMA-OLD | 43 | `VERIFY_EMAIL` | `uma-verify-00000000000000000000000000000000` | 05/10 07:00 | 06/10 07:00 (**hết hạn**) | NULL |
| T-USED | 42 | `VERIFY_EMAIL` | `lan-verify-00000000000000000000000000000000` | 01/09 | 02/09 | 01/09 09:00 |
| T-NORA | 52 | `SET_PASSWORD` | `nora-setpw-00000000000000000000000000000001` | 05/10 09:00 | 08/10 09:00 | NULL |

| account_sso_identity | account | provider | `provider_subject` |
|----------------------|---------|----------|--------------------|
| 501 | 44 | `GOOGLE` | `sub-sam-001` |

**FX-004 — master data**

| Bảng | Dữ liệu |
|------|---------|
| `villa_category` | 1 `Pool Villa Suite` (seed) · 2 · 450.00 · active · 2 `Garden Villa` · 4 · 300.00 · active |
| `villa` | 1 `V-101` cat 1 · 2 `V-102` cat 1 · 3 `V-103` cat 1 (seed) · 4 `V-201` cat 2 `Vacant`/`Clean` |
| `spa_service` | 1 `Deep Rest Massage` · `Massage` · 60′ · 120.00 · 2 `Glow Facial` · `Facial` · 45′ · 90.00 · 3 `Sunrise Yoga` · `Yoga` · 60′ · 40.00 · 4 `Old Scrub` · `Body Treatment` · 30′ · 50.00 · **inactive** |
| `treatment_room` | 1 `Lotus` · `Massage` · `Available` · 2 `Jade` · `Facial` · `Available` · 3 `Pavilion` · `Yoga` · **`In Use`** · 4 `Coral` · `Massage` · **`Maintenance`** |
| `retreat_package` | 1 `5-Day Mindful Zen` (seed: `Mindfulness`, 5 ngày, 2500.00, 30%, 3 buổi, `Full Board`) · 2 `Detox Reset` · `Detoxification` · 3 · 1500.00 · 25.00 · 2 · `Half Board` |
| `package_spa_inclusion` | (1, 1, 2), (1, 3, 1), (2, 2, 2) |

**FX-005 — booking, thành viên, phiên spa, đơn ăn** (cần M2-MIG-001, M3-MIG-001, M4-MIG-001)

| booking | Người đặt (gp) | Gói | Villa / room_booking | Ngày | Trạng thái | `hold_expires_at` |
|---------|----------------|-----|----------------------|------|-----------|-------------------|
| B-1 | 1 (Jane) | 1 | V-101 / RB-1 `Reserved` | 01→05/10 | `Confirmed` (seed) | — |
| B-60 | 1 (Jane) | 1 | V-102 / RB-60 `Checked-In` | 04→09/10 | `Checked-In` | — |
| B-61 | 22 (Pia) | 2 | V-201 / RB-61 `Reserved` | 20→23/10 | `Pending` | 06/10 09:10 (**còn** hạn ở `CLOCK_NOW`) |
| B-62 | 23 (Eli) | 2 | V-201 / RB-62 `Reserved` | 25→28/10 | `Pending` | 06/10 08:50 (**hết** hạn) |
| B-63 | 23 (Eli) | 1 | V-103 / RB-63 `Checked-Out` | 20→25/09 | `Checked-Out` | — |
| B-64 | 23 (Eli) | 1 | V-103 / RB-64 `Reserved` | 01→06/11 | `Cancelled` | — |

| Đối tượng | Dữ liệu |
|-----------|---------|
| `room_booking_member` | (RB-60, gp 21 Max) |
| `daily_meal_order` | M-1: RB-60, `ordered_by_guest_profile_id = 17` (Lan), **07/10**, `Dinner`, `Ordered`, `is_package_included = 1` — dữ liệu chỉ để kiểm câu Q-KITCHEN (cần M4-MIG-001), không hợp lệ nghiệp vụ |
| `spa_session` | S-101: RB-60, dịch vụ 1, therapist 2, phòng 1, **06/10** 10:00–11:00, `Scheduled`, `recipient_guest_profile_id = 21` · S-102: RB-60, dịch vụ 2, therapist 2, phòng 2, **10/10**, `Scheduled`, người nhận 1 · S-103: RB-63, dịch vụ 1, phòng 1, 22/09, `Completed`, người nhận 23 |

**Script seed** (tạo khi implement, nằm trong mã nguồn test): `test/resources/m1_fixture.sql` (FX-001, FX-003, FX-004 không có ghi chú) + `M1Fixtures.seedHealth(conn)` (FX-002, cần mã hoá bằng Java) + `test/resources/m1_fixture_m2m3.sql` (FX-005, chỉ chạy khi đã áp M2-MIG-001, M3-MIG-001, M4-MIG-001). Mỗi test integration chạy trong transaction và **rollback** ở `@AfterEach`, trừ test đồng thời (nhiều connection) — các test này xoá dữ liệu theo id đã ghi nhận.

---

## 4. Test Case Specification

> **TC ID:** `M1-TC-<loại>-<NNN>` viết tắt `TC-UNIT-NNN`, `TC-INT-NNN`, `TC-E2E-NNN` cho khớp spec §13.
> **Status:** 🔴 Not written / 🟡 Written-failing / 🟢 Passing

### Props Isolation Boilerplate (CASE 2.0 — BẮT BUỘC)

> Mỗi test tạo instance mới qua factory. Không có biến dùng chung bị sửa giữa các test (chống AP-AI-002 Green-from-Birth). `EncryptionTestSupport.useTestKey()` (gọi `EncryptionUtil.initForTest(TEST_KEY)`) trong `@BeforeAll` của từng class — khoá không đổi giữa các test nên không phải trạng thái bị sửa.

```java
package com.grandhaven.service.impl;

import com.grandhaven.constant.DataCategory;
import com.grandhaven.constant.RoleName;
import com.grandhaven.constant.Severity;
import com.grandhaven.dto.SessionUser;
import com.grandhaven.dto.request.HealthEntryInput;
import com.grandhaven.util.AuthPolicyConfig;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;

/** Factory du lieu SYNTHETIC — dong bo voi FX-001…FX-007. Moi lan goi tra object MOI. */
final class M1Fixtures {
    private M1Fixtures() {}

    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    static final String TEST_PASSWORD = "Haven2026!";

    static Clock clockNow()                 { return Clock.fixed(Instant.parse("2026-10-06T02:00:00Z"), VN); }  // 06/10 09:00
    static Clock clockPlus(Duration d)      { return Clock.offset(clockNow(), d); }
    static LocalDateTime now()              { return LocalDateTime.now(clockNow()); }

    static byte[] testKey() {                // FX-007 — 0x01..0x20, KHONG dung ngoai test
        byte[] k = new byte[32];
        for (int i = 0; i < 32; i++) k[i] = (byte) (i + 1);
        return k;
    }
    static String testKeyBase64()           { return Base64.getEncoder().encodeToString(testKey()); }

    static AuthPolicyConfig config()        { return AuthPolicyConfig.defaults().withPasswordIterations(1000); }

    static SessionUser lan()                // FX-001 account 42 — co mat khau, dang nhap luc 08:00
    { return new SessionUser(42, "Lan Tran", "lan.tran@mail.com", RoleName.GUEST, 17, now().minusHours(1), true); }

    static SessionUser samSsoOnly(Duration sinceLogin)   // FX-001 account 44 — SSO-only
    { return new SessionUser(44, "Sam SsoOnly", "sam@mail.com", RoleName.GUEST, 19, now().minus(sinceLogin), false); }

    static SessionUser mona()               // quan ly A
    { return new SessionUser(7, "Mona Manager", "mona@grandhaven.vn", RoleName.MANAGER, null, now().minusMinutes(5), true); }

    static HealthEntryInput peanutSevere(String note)
    { return new HealthEntryInput(DataCategory.FOOD_ALLERGY, "Peanut", Severity.SEVERE, note); }

    static HealthEntryInput vegan()
    { return new HealthEntryInput(DataCategory.DIETARY_PREFERENCE, "Vegan", null, null); }

    static HealthEntryInput backPain(Severity s, String note)
    { return new HealthEntryInput(DataCategory.PHYSICAL_CONDITION, "Lower Back Pain", s, note); }
}
```

---
### UNIT TESTS

### TC-UNIT-001 — ⭐ `AuthFilter.decide()`: bảng rule hợp nhất

**Severity:** `CRITICAL` · **Feature Under Test:** `AuthFilter.decide(path, authenticated, roleAttr)`, `AuthorizationRules`
**Test File:** `test/com/grandhaven/filter/AuthFilterDecideTest.java` (`@ParameterizedTest` + `@CsvSource`)
**TDD Phase:** 🔴 RED · **Condition Ref:** TC-COND-001
**Oracle Source:** spec §9.1 (bảng rule), ADR-M1-001, M3 L20, M4 L14, M6 §16, Coding-Convention §6.7

`Decision` ∈ {`ALLOW`, `LOGIN`, `FORBIDDEN`}. Cột Role trống = chưa đăng nhập (`authenticated = false`); có giá trị = chuỗi attribute `role` trong session.

| # | `path` | Role | Kỳ vọng | Lý do |
|---|--------|------|---------|-------|
| 1 | `/` | — | `ALLOW` | `PUBLIC_EXACT` |
| 2 | `/admin/staff` | — | `LOGIN` | **`"/"` không được làm mọi đường dẫn thành public** |
| 3 | `/auth/login`, `/auth/sso/google/callback` | — | `ALLOW` | `/auth/` |
| 4 | `/packages`, `/packages/detail` | — | `ALLOW` | M2 UC06 |
| 5 | `/packagesX` | — | `LOGIN` | `matches()` không coi `/packagesX` là con của `/packages` |
| 6 | `/booking/payment-return`, `/spa/payment-return`, `/fnb/alacarte/payment-return` | — | `ALLOW` | SYS-01 |
| 7 | `/assets/css/site.css` | — | `ALLOW` | |
| 8 | `/spa/therapist/schedule` | `THERAPIST` | `ALLOW` | |
| 9 | `/spa/therapist/schedule` | `GUEST` | `FORBIDDEN` | rule `/spa/therapist/` đứng **trước** `/spa/` |
| 10 | `/spa/reception/extra` | `RECEPTIONIST` | `ALLOW` | M3 L20 |
| 11 | `/spa/schedule` | `GUEST` / `MANAGER` / `RECEPTIONIST` | `ALLOW` / `ALLOW` / `FORBIDDEN` | |
| 12 | `/fnb/chef/dashboard` | `CHEF` / `GUEST` | `ALLOW` / `FORBIDDEN` | M4 L14 |
| 13 | `/fnb/meals` | `GUEST` / `CHEF` | `ALLOW` / `FORBIDDEN` | `/fnb/` chỉ `GUEST` |
| 14 | `/reception/arrivals` | `RECEPTIONIST` / `MANAGER` / `GUEST` | `ALLOW` / `ALLOW` / `FORBIDDEN` | |
| 15 | `/my-bookings`, `/my-bookings/join` | `GUEST` | `ALLOW` | không `/` cuối |
| 16 | `/my-bookingsX` | `GUEST` | `FORBIDDEN` | không khớp rule nào → mặc định đóng |
| 17 | `/checkout/invoice` | `RECEPTIONIST` / `GUEST` | `ALLOW` / `FORBIDDEN` | M5 |
| 18 | `/reviews/submit` | `GUEST` / `RECEPTIONIST` | `ALLOW` / `FORBIDDEN` | M5 UC25 |
| 19 | `/housekeeping/dashboard` | `HOUSEKEEPER` / `RECEPTIONIST` / `CHEF` | `ALLOW` / `ALLOW` / `FORBIDDEN` | M6 §16 |
| 20 | `/admin/staff` | `MANAGER` / `RECEPTIONIST` | `ALLOW` / `FORBIDDEN` | |
| 21 | `/account/health-profile` | `GUEST` / `RECEPTIONIST` / `THERAPIST` / `MANAGER` | `ALLOW` / `FORBIDDEN` × 3 | BR-03 |
| 22 | `/guest/dashboard` | `GUEST` / `MANAGER` | `ALLOW` / `FORBIDDEN` | |
| 23 | `/unknown/page` | `MANAGER` | `FORBIDDEN` | mặc định đóng — kể cả quản lý |
| 24 | `/admin/staff` | `role = "Admin"` (chuỗi DB, không phải tên enum) | `FORBIDDEN` | session phải lưu tên enum; `valueOf` lỗi → từ chối, không ném |
| 25 | `/admin/staff` | `role = "SOUS_MANAGER"` | `FORBIDDEN` | chặn lỗi `String.contains` của bản mẫu |

```java
@ParameterizedTest(name = "[{index}] {0} as {1} -> {2}")
@CsvSource({
    "/,               ,           ALLOW",
    "/admin/staff,    ,           LOGIN",       // Oracle: spec §9.1 PUBLIC_EXACT tach rieng
    "/spa/therapist/schedule, GUEST, FORBIDDEN", // Oracle: ADR-M1-001 rule dau tien khop
    "/my-bookingsX,   GUEST,      FORBIDDEN",   // Oracle: mac dinh dong
    "/admin/staff,    SOUS_MANAGER, FORBIDDEN"  // Oracle: ADR-M1-001 boi canh 1
})
void decide(String path, String role, AuthFilter.Decision expected) {
    assertEquals(expected, AuthFilter.decide(path, role != null, role));
}
```

**Thêm:** 1 000 lần `decide()` trên 25 đường dẫn chạy < 50 ms (NFR §4.1 ≤ 2 ms / request).
**FAIL — dấu hiệu lỗi:** dùng `startsWith("/")` cho `"/"`; dùng `contains`; quên mặc định đóng; đổi thứ tự rule.

---

### TC-UNIT-002 — `CsrfFilter`

**Severity:** `CRITICAL` · **Feature:** `CsrfFilter.doFilter()` (mock `HttpServletRequest`, `FilterChain`) · **Condition:** TC-COND-002 · **Oracle:** ADR-M1-001, L23, spec §9.1

| # | Method / path | Session `csrfToken` | Tham số / header | Kỳ vọng |
|---|---------------|---------------------|------------------|---------|
| 1 | `GET /account/privacy` | `T1` | — | `chain.doFilter` được gọi |
| 2 | `POST /account/privacy/delete` | `T1` | `_csrf=T1` | qua |
| 3 | như #2 | `T1` | header `X-CSRF-Token: T1` | qua |
| 4 | như #2 | `T1` | `_csrf=T2` | `403`, `M1-019`, chain **không** gọi |
| 5 | như #2 | `T1` | không có | `403`, `M1-019` |
| 6 | `POST /admin/staff/deactivate` | không có session | `_csrf=X` | `403` |
| 7 | `POST /auth/login` | `T1` | `_csrf=T2` | forward lại `login.jsp` với `M1-019` (không 403) |
| 8 | `POST /auth/logout` | không có session | không có | qua (LogoutServlet tự chuyển về login) |
| 9 | `POST /auth/logout` | `T1` | `_csrf=T2` | `403` (chống đăng xuất cưỡng bức) |
| 10 | `GET`/`POST /spa/payment-return` | — | — | qua (`CSRF_EXEMPT`) |
| 11 | `POST /account/health-profile/save` | `T1` | `_csrf=T1` có thêm 1 ký tự | `403` |

Kiểm thêm: so sánh dùng `MessageDigest.isEqual` (spy `CsrfFilter.constantTimeEquals` được gọi); log `WARNING` **không** chứa giá trị token.

---

### TC-UNIT-003 — `SafeRedirect.internalPathOrNull()`

**Severity:** `HIGH` · **Condition:** TC-COND-018 · **Oracle:** ASVS V5.1.5, ADR-M1-001

| # | `next` | Kỳ vọng |
|---|--------|---------|
| 1 | `/account/health-profile` | `/account/health-profile` |
| 2 | `/admin/staff?role=CHEF` | `/admin/staff?role=CHEF` |
| 3 | `//evil.com/x` | `null` |
| 4 | `https://evil.com` | `null` |
| 5 | `/\evil.com` | `null` |
| 6 | `javascript:alert(1)` | `null` |
| 7 | `/auth/logout` | `null` (không quay lại trang auth sau đăng nhập) |
| 8 | `null`, `""` | `null` |
| 9 | Chuỗi 2 001 ký tự | `null` |

---

### TC-UNIT-004 — `PasswordHasher`

**Severity:** `CRITICAL` · **Condition:** TC-COND-004 · **Oracle:** ADR-M1-004, OWASP Password Storage Cheat Sheet

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `hash("Haven2026!".toCharArray(), 1000)` | khớp `^pbkdf2\$1000\$[A-Za-z0-9+/]{22}==\$[A-Za-z0-9+/]{43}=$` |
| 2 | Hai lần `hash` cùng mật khẩu | chuỗi khác nhau (salt ngẫu nhiên) |
| 3 | `verify("Haven2026!", h)` / `verify("haven2026!", h)` | `true` / `false` |
| 4 | `verify(pw, "pbkdf2$1000$bad")`, `verify(pw, null)` | `false`, không ném |
| 5 | `needsRehash("pbkdf2$1000$…", 600000)` | `true`; `needsRehash("pbkdf2$600000$…", 600000)` → `false` |
| 6 | `hash(pw)` (mặc định) | số vòng trong chuỗi = `600000` |
| 7 | `verifyDummy(pw)` | chạy, không ném; thời gian ≥ 50% thời gian `verify` thật (cùng số vòng — chống dò email) |
| 8 | Sau `hash(pw)` | mảng `pw` được ghi đè `\0` |

---

### TC-UNIT-005 — `PasswordPolicy.check()`

**Severity:** `HIGH` · **Condition:** TC-COND-004 · **Oracle:** Figma `15-register`, ADR-M1-004, `M1-021`

| # | Mật khẩu | Email | Kỳ vọng (danh sách vi phạm) |
|---|----------|-------|-----------------------------|
| 1 | `Haven26!` (8) | `lan.tran@mail.com` | `[]` |
| 2 | `Haven2!` (7) | | `[LENGTH]` |
| 3 | 32 ký tự hợp lệ | | `[]` |
| 4 | 33 ký tự hợp lệ | | `[LENGTH]` |
| 5 | `haven2026!` | | `[UPPERCASE]` |
| 6 | `HAVEN2026!` | | `[LOWERCASE]` |
| 7 | `HavenHaven` | | `[DIGIT_OR_SPECIAL]` |
| 8 | `HavenHaven!` | | `[]` (ký tự đặc biệt thay chữ số) |
| 9 | `Lan.Tran2026` | `lan.tran@mail.com` | `[CONTAINS_EMAIL]` (không phân biệt hoa thường) |
| 10 | `abc` | | `[LENGTH, UPPERCASE, DIGIT_OR_SPECIAL]` (đủ mọi vi phạm, thứ tự cố định) |

---

### TC-UNIT-006 — ⭐ `EncryptionUtil`

**Severity:** `CRITICAL` · **Condition:** TC-COND-009 · **Oracle:** ADR-M1-002, NIST SP 800-38D, Data BR #5

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `decrypt(encrypt("Đau khi nằm sấp quá 20 phút 🧘"))` | bằng bản gốc (UTF-8, emoji) |
| 2 | `encrypt(x)` hai lần | khác nhau (IV ngẫu nhiên); cả hai bắt đầu `v1:` |
| 3 | Độ dài Base64 sau `v1:` của bản rõ 10 byte | giải mã Base64 ra 12 + 10 + 16 = 38 byte |
| 4 | Đổi 1 ký tự Base64 ở giữa bản mã | `decrypt` → `EncryptionException` |
| 5 | Bỏ tiền tố `v1:` / đổi thành `v2:` | `EncryptionException` |
| 6 | Giải mã bằng khoá khác (`initForTest(otherKey)`) | `EncryptionException` |
| 7 | `encrypt("")`, `encrypt(null)` | `IllegalArgumentException` |
| 8 | `initForTest(new byte[16])` | `IllegalArgumentException` (bắt buộc 32 byte) |
| 9 | Biến `GH_DATA_KEY` thiếu (kiểm qua `EncryptionUtil.loadKey(null)`) | `IllegalStateException` thông điệp có tên biến, **không** có giá trị khoá |
| 10 | Thông điệp của mọi exception ở #4–#9 | không chứa bản rõ, bản mã, khoá |

```java
@Test
void tamperedCiphertextIsRejected() {
    String c = EncryptionUtil.encrypt("Mang theo EpiPen");
    char[] chars = c.toCharArray();
    int i = 3 + (chars.length - 3) / 2;
    chars[i] = chars[i] == 'A' ? 'B' : 'A';
    assertThrows(EncryptionException.class, () -> EncryptionUtil.decrypt(new String(chars)));  // Oracle: ADR-M1-002 (GCM tag)
}
```

**FAIL — dấu hiệu lỗi:** `AES/ECB`, `AES/CBC` không HMAC, IV cố định, khoá đọc từ file trong repo.

---

### TC-UNIT-007 — `TokenGenerator`

**Severity:** `HIGH` · **Condition:** TC-COND-006 · **Oracle:** ADR-M1-003

| # | Kiểm tra | Kỳ vọng |
|---|----------|---------|
| 1 | `newRawToken()` | 43 ký tự, khớp `^[A-Za-z0-9_-]{43}$` (Base64URL, không `=`) |
| 2 | 10 000 lần | không trùng |
| 3 | `sha256Hex("abc")` | `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad` (vector chuẩn FIPS 180-2) |
| 4 | `sha256Hex(raw)` | 64 ký tự `[0-9a-f]` |
| 5 | Mã nguồn `TokenGenerator` | dùng `SecureRandom` (kiểm bằng reflection field type) |

---

### TC-UNIT-008 — `RoleName`

**Severity:** `HIGH` · **Condition:** TC-COND-020 · **Oracle:** L5, seed `role` của `resort.sql`, spec §8.4, §9.1

| # | Gọi | Kỳ vọng |
|---|-----|---------|
| 1 | `fromDbValue("Admin")` | `MANAGER` |
| 2 | `fromDbValue("Spa Therapist")`, `"spa therapist"` | `THERAPIST` (không phân biệt hoa thường) |
| 3 | `fromDbValue("Guest" / "Receptionist" / "Chef" / "Housekeeper")` | `GUEST` / `RECEPTIONIST` / `CHEF` / `HOUSEKEEPER` |
| 4 | `fromDbValue("Manager")`, `null` | `IllegalArgumentException` liệt kê 6 giá trị hợp lệ |
| 5 | `toDbValue()` của 6 giá trị | khớp đúng 6 dòng seed `role` |
| 6 | `dashboardPath()` | `GUEST → /guest/dashboard`, `RECEPTIONIST → /reception/arrivals`, `THERAPIST → /spa/therapist/schedule`, `CHEF → /fnb/chef/dashboard`, `HOUSEKEEPER → /housekeeping/dashboard`, `MANAGER → /admin/dashboard` |
| 7 | Với mỗi role, `AuthFilter.decide(r.dashboardPath(), true, r.name())` | `ALLOW` (dashboard của role không bị chính bảng rule chặn) |

---

### TC-UNIT-009 — ⭐ `AuthServiceImpl.login()`: bảng quyết định 9 nhánh

**Severity:** `CRITICAL` · **Feature:** `AuthServiceImpl.login(LoginRequest, ip)` (mock `AccountDao`, `AuditLogDao`; `Clock` = FX-006; cấu hình FX-007)
**Test File:** `test/com/grandhaven/service/impl/AuthServiceLoginTest.java` · **Condition:** TC-COND-005 · **Oracle:** ADR-M1-004, EF01-3, L20

| # | `findForLogin` trả | Mật khẩu | Portal | Kỳ vọng | Gọi DAO |
|---|--------------------|----------|--------|---------|---------|
| 1 | `null` | bất kỳ | GUEST | `M1-004` | `verifyDummy` 1 lần; **không** `registerFailedLogin`, **không** audit |
| 2 | Lan, `lockedUntil = now + 5′` | đúng | GUEST | `M1-005`, `details.minutes = 5` | **không** gọi `verify` |
| 3 | Sam, `passwordHash = null` | bất kỳ | GUEST | `M1-004` | `verifyDummy`; không tăng đếm |
| 4 | Lan, count 2 | sai | GUEST | `M1-004` | `registerFailedLogin(42, now, 5, 15)`; audit `LoginFailed {attempt: 3}` |
| 5 | Lan, count 4; DAO trả `(5, now + 15′)` | sai | GUEST | `M1-005` | audit `AccountLocked` |
| 6 | Robert (Staff) | đúng | **GUEST** | `M1-004` | **không** `registerFailedLogin` |
| 7 | Dee (`is_active = 0`) | đúng | GUEST | `M1-009` | |
| 8 | Uma (`is_verified = 0`) | đúng | GUEST | `M1-006` | |
| 9 | Lan, count 3, hash **500** vòng | đúng | GUEST | `SessionUser{42, GUEST, gp 17, authenticatedAt = now, hasPassword = true}` | `resetFailedLogin(42)`; `updatePasswordHash` (rehash vì 500 < 1 000 của cấu hình test FX-007); audit `LoginSucceeded`. Hash 1 000 vòng → **không** rehash |
| 10 | Lan, `lockedUntil = now − 1s`, count 5 | đúng | GUEST | thành công | khoá đã hết hạn |
| 11 | Email `"  LAN.Tran@Mail.COM "` | — | — | `findForLogin("lan.tran@mail.com")` | chuẩn hoá trước khi tra |
| 12 | Robert | đúng | STAFF | `SessionUser{3, RECEPTIONIST, gp null}` | |

Thứ tự kiểm tra **bắt buộc** đúng như bảng (khoá trước mật khẩu; mật khẩu trước cổng / trạng thái / xác minh) — test #2, #6, #7, #8 đồng thời chứng minh thứ tự. Câu thông báo của #1, #3, #4, #6 **giống hệt nhau** (`assertEquals` trên `getMessage()`).

---

### TC-UNIT-010 — ⭐ `AuthServiceImpl.completeSso()`

**Severity:** `CRITICAL` · **Feature:** `completeSso()` (mock DAO, `ScriptedGoogleOidcClient` FX-009) · **Condition:** TC-COND-008 · **Oracle:** ADR-M1-005, AF01-1, EF01-4

```gherkin
Feature: AF01-1 SSO Google tao / lien ket tai khoan an toan
  Background:
    Given test data classification: SYNTHETIC
    And expectedState = "S1", expectedNonce = "N1", clock = CLOCK_NOW

  Scenario Outline: cac nhanh cua ADR-M1-005 buoc 1–7
    Given callback state = "<state>", error = "<error>"
    And Google tra <identity>
    And DB: <db>
    When completeSso(...)
    Then ket qua la <result>
    And cac lenh ghi: <writes>

    Examples:
      | state | error         | identity                                          | db                                     | result                | writes |
      | S2    |               | —                                                 | —                                      | M1-008                | khong goi Google |
      | S1    | access_denied | —                                                 | —                                      | M1-007                | khong goi Google |
      | S1    |               | SsoProviderException (timeout)                    | —                                      | M1-007                | khong mo transaction |
      | S1    |               | sub=g-1, lan.tran@mail.com, emailVerified=false   | —                                      | M1-008                | khong |
      | S1    |               | sub=sub-sam-001, sam@mail.com, true               | Q-SSO-FIND → 44                        | SessionUser 44, hasPassword=false | audit LoginSucceeded |
      | S1    |               | sub=g-new, new.guest@mail.com, true               | khong co tai khoan                     | SessionUser moi, GUEST | Q-ACC-INS(Guest, hash NULL, verified 1) + Q-AR-INS(Guest) + Q-GP-INS + Q-SSO-INS + audit SsoAccountCreated |
      | S1    |               | sub=g-rob, robert@staff.com, true                 | Staff 3                                | M1-010                | rollback, khong Q-SSO-INS |
      | S1    |               | sub=g-lan, lan.tran@mail.com, true                | Guest 42 verified                      | SessionUser 42, hasPassword=true | Q-SSO-INS(42); KHONG Q-SSO-CLAIM |
      | S1    |               | sub=g-uma, uma@mail.com, true                     | Guest 43 CHUA verified, co mat khau    | SessionUser 43, hasPassword=false | Q-SSO-CLAIM(43) + Q-TOKEN-REVOKE(43, VERIFY_EMAIL) + Q-SSO-INS |
      | S1    |               | sub=g-dee, dee@mail.com, true                     | Guest 45 is_active = 0                 | M1-009                | rollback |
```

So sánh `state` phải dùng `MessageDigest.isEqual` (state `null` → `M1-008`, không `NullPointerException`).

---

### TC-UNIT-011 — `AuthServiceImpl.register()`

**Severity:** `HIGH` · **Condition:** TC-COND-007 · **Oracle:** UC01 bước 1–3, EF01-1, L21, ADR-M1-003

| # | Đầu vào | Kỳ vọng |
|---|---------|---------|
| 1 | `Lan`, `Tran`, `Lan.Tran@Mail.com`, `0901234567`, `Vietnam`, `Haven2026!` ×2 | `insert(Account{fullName "Lan Tran", email "lan.tran@mail.com", phone "+84901234567", type Guest, verified false})`; `insertRole(GUEST)`; `GuestProfileDao.insert(id, "Vietnam")`; `revokeActive` rồi `AccountTokenDao.insert(VERIFY_EMAIL, hash 64 hex, expires = now + 24h)`; audit `AccountRegistered`; trả `maskedEmail = "l***@mail.com"` |
| 2 | Như #1 | `InOrder`: `conn.commit()` **trước** `EmailService.sendVerification(...)`; link = `GH_APP_BASE_URL + "/auth/verify?token=" + raw` và `sha256Hex(raw)` = hash đã lưu |
| 3 | `existsByEmail → true` | `M1-002` câu "Email already exists. Please log in or use forgot password."; không mở transaction |
| 4 | `insert` ném `SQLException` mã `2627` (đua với người khác) | rollback, `M1-002` |
| 5 | Mật khẩu `haven` | `M1-021` kèm `details.violations` |
| 6 | Xác nhận khác mật khẩu | `M1-001` trường `confirmPassword` |
| 7 | `firstName` rỗng; email `lan@`; `country = "Atlantis"` | `M1-001` với 3 lỗi trường |
| 8 | `EmailService` ném `EmailDeliveryException` (FX-008 `failNext`) | **không** ném ra ngoài; audit `VerificationEmailFailed` (ghi riêng); kết quả vẫn trả |
| 9 | Đăng ký thứ 21 từ cùng IP trong 1 giờ | `M1-020` (đếm trong `RegisterServlet` — test ở `RegisterServletTest`) |

---

### TC-UNIT-012 — Gửi lại link, xác minh, đặt mật khẩu

**Severity:** `HIGH` · **Condition:** TC-COND-006 · **Oracle:** ADR-M1-003, EF01-2, L4

| # | Gọi | Bối cảnh mock | Kỳ vọng |
|---|-----|---------------|---------|
| 1 | `resendVerification("nobody@mail.com")` | không có tài khoản | trả bình thường, **không** gửi email, **không** ghi |
| 2 | `resendVerification("lan.tran@mail.com")` | đã xác minh | như #1 |
| 3 | `resendVerification("uma@mail.com")` | `countCreatedSince = 2` | `revokeActive(43, VERIFY_EMAIL)` + token mới + email |
| 4 | như #3 | `countCreatedSince = 3` | `M1-020`, không ghi |
| 5 | `verifyEmail(raw)` | `consume → null` | `M1-003` |
| 6 | `checkSetPasswordToken(T-NORA)` | `findValid → Nora` | `SetPasswordForm{"Nora Newstaff", "n***@grandhaven.vn"}`; **không** gọi `consume` |
| 7 | `setPassword({T-NORA, "Therapy2026!" ×2})` | `consume → 52` | `setPasswordFromInvite(52, hash, now)` → `is_verified = 1` (L4); audit `PasswordSet` |
| 8 | `setPassword` với mật khẩu yếu | — | `M1-021` **trước** khi tiêu thụ token (token còn dùng được) |
| 9 | `verifyEmail("không phải base64url!")` | — | `M1-003`, không gọi DAO |

---

### TC-UNIT-013 — `HealthCatalog.validate()`

**Severity:** `CRITICAL` · **Condition:** TC-COND-011 · **Oracle:** ADR-M1-006, ADR-M4-007 (danh mục chung), L7

| # | Phần | Mục | Kỳ vọng |
|---|------|-----|---------|
| 1 | DIETARY | `Peanut/SEVERE`, `Vegan/null` | `[]` |
| 2 | DIETARY | `Peanut/null` | lỗi `severity` bắt buộc với `FOOD_ALLERGY` |
| 3 | DIETARY | `Vegan/MILD` | lỗi `severity` phải rỗng với `DIETARY_PREFERENCE` |
| 4 | DIETARY | `peanut/SEVERE` | lỗi — phải đúng nhãn chuẩn (`Peanut`), Servlet **không** tự sửa |
| 5 | DIETARY | `Other/SEVERE` | lỗi — `FOOD_ALLERGY` không có `Other` |
| 6 | PHYSICAL | `Other/null`, ghi chú rỗng | lỗi — `Other` bắt buộc ghi chú |
| 7 | PHYSICAL | `Other/null`, ghi chú "Thoát vị đĩa đệm L4" | `[]` |
| 8 | PHYSICAL | `Lower Back Pain` × 2 | lỗi trùng |
| 9 | PHYSICAL | mục có `category = FOOD_ALLERGY` | lỗi — mục không thuộc phần đang lưu |
| 10 | DIETARY | 15 mục khác nhau (đủ 10 dị ứng + 5 chế độ ăn) / 21 mục (có lặp) | `[]` / lỗi số lượng — kiểm số lượng **trước** khi duyệt từng mục (chống form giả gửi hàng nghìn dòng) |
| 11 | PHYSICAL | ghi chú 1 000 / 1 001 ký tự | `[]` / lỗi độ dài |
| 12 | PHYSICAL | 0 mục | lỗi "Chọn ít nhất một mục" |
| 13 | — | `HealthCatalog.ALLERGENS`, `.DIETS` | đúng **bằng** danh sách ADR-M4-007 (`assertIterableEquals`) — hợp đồng với M4 |

---

### TC-UNIT-014 — ⭐ `HealthProfileServiceImpl.saveSection()`

**Severity:** `CRITICAL` · **Feature:** `saveSection(user, req, ip)` (`Mockito.mockStatic(DbContext.class)` trả `Connection` mock; mock DAO) · **Condition:** TC-COND-010, TC-COND-012 · **Oracle:** UC02, EF02-1, EF02-2, L8–L10, ADR-M1-006

| # | Bối cảnh | Kỳ vọng |
|---|----------|---------|
| 1 | `consent = false`, mục hợp lệ | `M1-011` câu "You must provide explicit consent to store sensitive health data"; `verifyNoInteractions(healthProfileDao, consentRecordDao, auditLogDao)`; `DbContext.getConnection()` **không** được gọi |
| 2 | `consent = true`, DIETARY `[peanutSevere("Mang theo EpiPen"), vegan()]` | `InOrder`: `lockForUpdate(conn, 17)` → `wipeActive(conn, 17, {FOOD_ALLERGY, DIETARY_PREFERENCE}, now)` → `insert` ×2 → `ConsentRecordDao.insert(conn, 17, DIETARY_DATA, true, now, ip)` → `AuditLogDao.insert` → `commit` |
| 3 | như #2 | dòng `Peanut`: `notesEncrypted` bắt đầu `v1:` và giải mã ra "Mang theo EpiPen"; dòng `Vegan`: `notesEncrypted = ""`; cả hai `consentGiven = true`, `consentTimestamp = now` |
| 4 | như #2 | `wipeActive` **không** chứa `PHYSICAL_CONDITION` (AF02-2) |
| 5 | `mockStatic(EncryptionUtil.class)`: `encrypt` ném `EncryptionException` | `M1-012`; `DbContext.getConnection()` **không** được gọi (mã hoá trước transaction) |
| 6 | `insert` thứ 2 ném `SQLException` | `rollback()` gọi đúng 1 lần; `M1-012`; log `SEVERE` có `correlationId`, **không** có "EpiPen" / "Peanut" |
| 7 | `user.guestProfileId = 17`, `req` có trường lạ `guestProfileId = 18` (DTO không có trường này — kiểm bằng reflection) | mọi lời gọi DAO dùng 17 |
| 8 | User nhân viên (`guestProfileId = null`) | `M1-010` |
| 9 | User khách chưa xác minh (mock `AccountDao.findSessionUser` → `is_verified = 0`) | `M1-006` |
| 10 | Audit payload | khoá chỉ gồm `guestProfileId`, `section`, `rows`, `consentType`, `textVersion` (`AuditDetails` ném nếu có khoá cấm — TC-UNIT-022) |
| 11 | `getSectionForm(17, DIETARY)` | `consentChecked = false` dù gp 17 đã đồng ý trước đó (L10); ghi chú đã giải mã; dòng giải mã lỗi → `noteUnreadable = true`, không ném |

---

### TC-UNIT-015 — ⭐ `HealthProfileServiceImpl.eraseCategories()`

**Severity:** `CRITICAL` · **Condition:** TC-COND-013 · **Oracle:** UC05, AF05-1, EF05-1, EF05-2, L11–L13, ADR-M1-007

| # | User / yêu cầu | Mock | Kỳ vọng |
|---|----------------|------|---------|
| 1 | Lan, `{DIETARY}`, mật khẩu sai | `findPasswordHash` → hash thật | `registerFailedLogin(42, …)`; `M1-018`; không gọi `BookingDao`, không xoá |
| 2 | Lan, mật khẩu sai, DAO báo vừa khoá | `registerFailedLogin` → `(5, now + 15′)` | `M1-005` |
| 3 | Sam (SSO-only), `authenticatedAt = now − 9′59″`, `confirmPhrase = "DELETE"` | — | qua bước xác minh |
| 4 | Sam, `now − 10′01″` / cụm `"delete"` / cụm rỗng | — | `M1-018` cả ba |
| 5 | Jane, `{DIETARY}`, mật khẩu đúng | `hasActiveOrUpcomingForGuest(1, now) → true` | `M1-017` câu "Please complete or cancel all active bookings before requesting data deletion"; `wipeActive` **không** gọi |
| 6 | Lan, `{DIETARY}`, đúng | `false`; `wipeActive → 2` | `InOrder`: `lockForUpdate(17)` → `wipeActive(17, {FOOD_ALLERGY, DIETARY_PREFERENCE})` → `ConsentRecordDao.insert(17, DIETARY_DATA, **false**)` → audit `DELETE` `{"categories":["DIETARY"],"rows":2,"requestedBy":"DATA_SUBJECT"}` → `commit`; `ErasureResult.rowsErased = 2` |
| 7 | Lan, `{PHYSICAL, DIETARY}` | `wipeActive → 3` | `wipeActive` với cả 3 loại; **2** dòng consent `false` (`HEALTH_DATA`, `DIETARY_DATA`) |
| 8 | Lan, `{DIETARY}` lần 2 | `wipeActive → 0` | vẫn thành công, consent `false` mới vẫn ghi, audit `rows: 0` |
| 9 | `sections = {}` | — | `M1-001` |
| 10 | `wipeActive` ném `SQLException` | — | rollback, `M1-012` |
| 11 | Mọi nhánh | — | không bao giờ gọi `EncryptionUtil.decrypt` (xoá trắng không cần giải mã — ADR-M1-007) |

---

### TC-UNIT-016 — ⭐ `StaffAccountServiceImpl`: quản lý cuối cùng, actor, thu hồi phiên

**Severity:** `CRITICAL` · **Condition:** TC-COND-014 · **Oracle:** UC03, AF03-1, AF03-2, EF03-1, EF03-2, L4, L6, L14, L15, ADR-M1-008

| # | Gọi | Mock | Kỳ vọng |
|---|-----|------|---------|
| 1 | `createStaff(7, {Mai Nguyen, mai@grandhaven.vn, +84912345678, THERAPIST})` | email chưa có | `insert(Staff, hash null, verified false)` + `insertRole(THERAPIST)` + token `SET_PASSWORD` (72h) + audit `StaffCreated`; commit **rồi** `sendStaffInvite(..., THERAPIST)` |
| 2 | `createStaff(7, {..., role = GUEST})` | — | `M1-001` |
| 3 | `createStaff(7, {email = lan.tran@mail.com})` | `existsByEmail → true` | `M1-002` câu "This email is already associated with an existing account" |
| 4 | `setActive(7, 8, false)` | `lockStaff(7)` → Mona MANAGER active; `lockStaff(8)` → Ben MANAGER active; `countActiveManagersExcept(8) → 1` | `InOrder`: `lockAdminRole` → `lockStaff(7)` → `lockStaff(8)` → `setActive(8, false)` → `revokeActive(8, SET_PASSWORD)` → audit → commit → `SessionRegistry.invalidateAll(8)` |
| 5 | `setActive(7, 8, false)` | `countActiveManagersExcept(8) → 0` | `M1-014` câu "Cannot remove the last System Manager"; rollback; `invalidateAll` **không** gọi |
| 6 | `setActive(7, 7, false)` | — | `M1-014` (tự vô hiệu) |
| 7 | `updateStaff(7, 7, {role = CHEF})` | — | `M1-014` (tự hạ) |
| 8 | `setActive(8, 7, false)` | `lockStaff(8)` → Ben `is_active = 0` | `M1-010` |
| 9 | `updateStaff(7, 2, {role = CHEF})` (Sarah) | — | `updateRole(2, CHEF)`; commit **rồi** `invalidateAll(2)` |
| 10 | `updateStaff(7, 2, {email = sarah.n@staff.com})` | email chưa có | `updateStaffDetails`; `invalidateAll(2)` |
| 11 | `updateStaff(7, 2, {chỉ đổi phone})` | — | **không** `invalidateAll` |
| 12 | `setActive(7, 2, false)` lần 2 (đã vô hiệu) | `setActive → 0 dòng` | thành công, không audit trùng (idempotent) |
| 13 | `resendInvite(7, 52)` | Nora active | `revokeActive(52, SET_PASSWORD)` + token mới + email; audit `StaffInviteResent` |
| 14 | `resendInvite(7, 45)` (Dee — khách) / `resendInvite(7, 999)` | `lockStaff → null` | `M1-013` |
| 15 | `updateStaff(7, 8, {role = CHEF})` (hạ Ben) | `countActiveManagersExcept(8) → 1` | thành công; `invalidateAll(8)` |

---

### TC-UNIT-017 — `MasterDataValidator`

**Severity:** `HIGH` · **Condition:** TC-COND-015 · **Oracle:** ADR-M1-009, ADR-M3-004, L5 của M3, L9 của M4, `resort.sql` CHECK

| # | Loại | Trường | Biên | Kỳ vọng |
|---|------|--------|------|---------|
| 1 | `VILLA_CATEGORY` | `max_occupancy` | 0 / 1 / 12 / 13 | lỗi / ok / ok / lỗi |
| 2 | `VILLA_CATEGORY` | `base_price_per_night` | `-0.01` / `0.00` / `450.005` | lỗi / ok / lỗi (quá 2 chữ số) |
| 3 | `SPA_SERVICE` | `duration_minutes` | 45 / 50 | ok / lỗi (không thuộc {30, 45, 60, 75, 90, 120}) |
| 4 | `SPA_SERVICE` | `category` | `Massage` / `Massages` / `massage` | ok / lỗi / lỗi (phải đúng nhãn danh mục — ADR-M3-004) |
| 5 | `TREATMENT_ROOM` | `room_type` | `Hydrotherapy` / `Sauna` | ok / lỗi |
| 6 | `TREATMENT_ROOM` | `capacity` | 0 / 1 / 10 / 11 | lỗi / ok / ok / lỗi |
| 7 | `RETREAT_PACKAGE` | `goal_category` | `Ayurveda` / `Wellness` | ok / lỗi |
| 8 | `RETREAT_PACKAGE` | `included_meal_plan` | `Full Board` / `All Inclusive` | ok / lỗi (M4 `MealPlanPolicy` không hiểu) |
| 9 | `RETREAT_PACKAGE` | `deposit_percentage` | `0.00` / `100.00` / `100.01` | ok / ok / lỗi |
| 10 | `RETREAT_PACKAGE` | `included = 3`, inclusions Σ = 2 / 3 / 4 | | lỗi / ok / ok |
| 11 | `RETREAT_PACKAGE` | `included = 2`, inclusions rỗng | | lỗi |
| 12 | `RETREAT_PACKAGE` | `included = 0`, inclusions rỗng | | ok |
| 13 | `RETREAT_PACKAGE` | inclusions trùng `spaServiceId`, `quantity = 0` | | lỗi cả hai |
| 14 | `RETREAT_PACKAGE` | `duration_days` | 0 / 1 / 30 / 31 | lỗi / ok / ok / lỗi |
| 15 | Mọi loại | tên | rỗng / chỉ khoảng trắng / dài hơn giới hạn cột | lỗi; tên được `trim()` trước khi kiểm |

---

### TC-UNIT-018 — `MasterDataServiceImpl`: cảnh báo, trùng tên, ngừng bán

**Severity:** `HIGH` · **Condition:** TC-COND-015 · **Oracle:** UC04, AF04-1, AF04-2, EF04-1, L17–L19, ADR-M1-009

| # | Gọi | Mock | Kỳ vọng |
|---|-----|------|---------|
| 1 | `save(7, pkgForm{id = 1, price 2600}, false)` | `countActiveBookings(1) → 1` | `M1-015` `details.count = 1`; **không** `update` |
| 2 | như #1 với `acknowledgeImpact = true` | | `update` + `replaceInclusions` cùng `conn`, commit; audit `MasterDataUpdated {impactCount: 1}` |
| 3 | `save(7, pkgForm{id = null, ...}, false)` | | `insert`; `countActiveBookings` **không** gọi (tạo mới không cảnh báo) |
| 4 | `save(7, spaForm{name "deep rest massage", id = null})` | `existsByName → true` | `M1-016` |
| 5 | `save(7, villaForm{id = 1, villaCategoryId 2 (đổi loại)}, true)` | `VillaDao.countActiveBookings(1) → 1` | `M1-023` **kể cả** khi `acknowledgeImpact = true` |
| 6 | `save(7, villaForm{id = 4, chỉ đổi notes}, false)` | `countActiveBookings(4) → 0` | `updateDetails` — **không** đụng `front_desk_status`, `housekeeping_status` |
| 7 | `setActive(7, TREATMENT_ROOM, 1, false, true)` | `countUpcomingSessions → 2` | `setAvailability(1, false)` → status `Maintenance` |
| 8 | `setActive(7, VILLA, 4, false, true)` | | `M1-001` (L17 — villa dùng OOO/OOS của M6) |
| 9 | `setActive(7, SPA_SERVICE, 2, false, false)` | `countUpcomingSessions(2, today) → 1` | `M1-015` |
| 10 | `setActive(7, RETREAT_PACKAGE, 2, true, false)` (mở bán lại) | | thành công, không kiểm ảnh hưởng |
| 11 | `insert` ném `SQLException` 2627 (unique `villa_number`) | | rollback, `M1-016` |
| 12 | `getForm(RETREAT_PACKAGE, null)` | | `options` chứa `GOALS`, `MEAL_PLANS`, danh sách `SpaServiceDao.findAllActive()` (không có dịch vụ 4 inactive) |

---

### TC-UNIT-019 — `SessionRegistry`

**Severity:** `HIGH` · **Condition:** TC-COND-003 · **Oracle:** L15, ADR-M1-008

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `register(2, s1)`, `register(2, s2)`, `register(3, s3)` → `invalidateAll(2)` | trả 2; `s1.invalidate()`, `s2.invalidate()` gọi; `s3` không |
| 2 | `s1.invalidate()` ném `IllegalStateException` (đã hết hạn) | `invalidateAll` vẫn huỷ `s2`, trả 1 |
| 3 | `sessionDestroyed(event(s1))` | `s1` bị gỡ khỏi map; `invalidateAll(2)` sau đó không gọi `s1` |
| 4 | `invalidateAll(999)` | trả 0, không ném |
| 5 | 8 luồng đăng ký / huỷ đồng thời 1 000 lần | không `ConcurrentModificationException`; map rỗng ở cuối |

---

### TC-UNIT-020 — `SessionManager`

**Severity:** `CRITICAL` · **Condition:** TC-COND-003 · **Oracle:** ADR-M1-001, UC01A, ASVS V3.2.1

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `establish(req, res, lan())` khi `req` đã có session ẩn danh `old` | `old.invalidate()` **trước** `req.getSession(true)`; session mới có `user`, `accountId = 42`, `role = "GUEST"`, `guestProfileId = 17`, `csrfToken` (43 ký tự, khác token của `old`); `setMaxInactiveInterval(1800)`; `SessionRegistry.register(42, new)`; trả `/guest/dashboard` |
| 2 | `establish` cho Mona | `role = "MANAGER"` (tên enum, **không** phải `"Admin"`); `guestProfileId = null`; trả `/admin/dashboard` |
| 3 | `establish` với `next = /account/privacy` hợp lệ | trả `/account/privacy` |
| 4 | `terminate(req, res)` có session | audit `LoggedOut`; `invalidate()`; `res.addCookie(JSESSIONID, maxAge 0, path = contextPath, httpOnly)` |
| 5 | `terminate` khi `req.getSession(false) == null` | không ném, không audit |
| 6 | `terminate` gọi 2 lần liên tiếp | lần 2 như #5 (EF01A-2) |

---

### TC-UNIT-021 — `HttpGoogleOidcClient` với máy chủ giả

**Severity:** `HIGH` · **Feature:** `exchange(code, nonce)` gọi `com.sun.net.httpserver.HttpServer` trên `localhost:0` · **Condition:** TC-COND-008 · **Oracle:** ADR-M1-005, OIDC Core §3.1.3.7

| # | Máy chủ giả trả | Kỳ vọng |
|---|-----------------|---------|
| 1 | `/token` 200 `{access_token, id_token(aud = client, iss = https://accounts.google.com, exp = now + 1h, nonce = N1)}`; `/userinfo` 200 `{sub, email, email_verified: true, name}` | `SsoIdentity` đúng 4 trường |
| 2 | `id_token.aud` khác | `BusinessException M1-008` |
| 3 | `iss = https://evil.example` | `M1-008` |
| 4 | `exp = now − 1s` | `M1-008` |
| 5 | `nonce = N2` | `M1-008` |
| 6 | `/token` 503 | `SsoProviderException` |
| 7 | `/token` chậm 6 s (timeout 5 s) | `SsoProviderException` trong ≤ 5,5 s |
| 8 | `/userinfo` `email_verified: "true"` (chuỗi) | chấp nhận như `true`; `email_verified` thiếu → `false` |
| 9 | `authorizationUrl("S1", "N1")` | có `response_type=code`, `scope=openid%20email%20profile`, `state=S1`, `nonce=N1`, `redirect_uri` đã URL-encode |
| 10 | Log của client | không có `code`, `access_token`, `id_token`, `sub` |

---

### TC-UNIT-022 — `AuditDetails` và `MiniJson`

**Severity:** `HIGH` · **Condition:** TC-COND-017 · **Oracle:** spec §7.3, Data BR #9, UC05 bước 5

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `AuditDetails.of("section", "DIETARY", "rows", 2).event("HealthSectionSaved").toJson()` | JSON hợp lệ có `event`, `version = "1.0"`, `occurredAt`, `correlationId`, `payload.section`, `payload.rows` |
| 2 | Giá trị chứa `"`, `\`, xuống dòng, `</script>` | được escape; `MiniJson.parse(toJson())` trả lại đúng giá trị |
| 3 | Khoá `conditionName`, `note`, `notes`, `severity`, `password`, `passwordHash`, `token`, `email`, `sub` | `IllegalArgumentException` |
| 4 | Giá trị chuỗi bắt đầu `v1:` hoặc `pbkdf2$` | `IllegalArgumentException` (lưới an toàn khi đặt nhầm tên khoá) |
| 5 | `MiniJson.parse("{\"a\":true,\"b\":\"x\",\"c\":12}")` | `Map{a=true, b="x", c=12L}`; JSON lồng nhau / mảng → `IllegalArgumentException` (không cần cho payload Google) |

---

### TC-UNIT-023 — `ValidationUtil`

**Severity:** `MEDIUM` · **Condition:** TC-COND-007, TC-COND-020 · **Oracle:** Data BR #1, L21

| # | Gọi | Kỳ vọng |
|---|-----|---------|
| 1 | `normalizeEmail("  Lan.Tran@Mail.COM ")` | `lan.tran@mail.com` |
| 2 | `normalizeEmail("lan@")`, `"@mail.com"`, `"lan mail.com"`, chuỗi 256 ký tự | `IllegalArgumentException` |
| 3 | `normalizePhoneE164("0901234567")` | `+84901234567` |
| 4 | `normalizePhoneE164("+84 90-123-4567")` | `+84901234567` |
| 5 | `normalizePhoneE164("+447911123456")` | giữ nguyên |
| 6 | `normalizePhoneE164("12345")`, `"abc"` | `IllegalArgumentException` |
| 7 | `normalizePhoneE164("")`, `null` | `null` (số điện thoại tuỳ chọn) |
| 8 | `escapeLike("50%_off[x]\\")` | `50\%\_off\[x]\\\\` (dùng với `ESCAPE N'\'`) |

---
### INTEGRATION TEST CASES

> Chạy trên `TheGrandHaven_Test` đã áp M1-MIG-001, seed `m1_fixture.sql` + `M1Fixtures.seedHealth()`. TC-INT-009, TC-INT-010 cần thêm M2-MIG-001, M3-MIG-001, M4-MIG-001 và `m1_fixture_m2m3.sql`. `EncryptionTestSupport.useTestKey()`. Stub `EmailService` (FX-008), `GoogleOidcClient` (FX-009).

### TC-INT-001 — Đăng ký và xác minh trên DB thật

**Severity:** `CRITICAL` · **Condition:** TC-COND-006, TC-COND-007 · **Oracle:** UC01 bước 1–4, ADR-M1-003, I1, I2
**Test File:** `test/com/grandhaven/service/impl/RegistrationIT.java`

```gherkin
Feature: UC01 dang ky va xac minh email
  Background:
    Given test data classification: SYNTHETIC
    And FX-001, FX-003, clock = CLOCK_NOW

  Scenario: dang ky moi luu dung du lieu, token chi o dang hash
    When register(Lan2 Tran, "Lan2.Tran@Mail.com", "0901234568", "Vietnam", "Haven2026!")
    Then account co email "lan2.tran@mail.com", account_type 'Guest', is_verified 0, password_hash LIKE 'pbkdf2$%'
    And account_role cua tai khoan do = 1 dong 'Guest' (Q-V2 khong co dong moi)
    And guest_profile co nationality 'Vietnam'
    And account_token co 1 dong VERIFY_EMAIL, expires_at = now + 24h, used_at NULL
    And token_hash = sha256Hex(raw trong link cua RecordingEmailService) va KHONG bang raw

  Scenario: token chi dung mot lan
    When verifyEmail(T-UMA) lan 1
    Then account 43 is_verified = 1; account_token T-UMA used_at = now
    When verifyEmail(T-UMA) lan 2
    Then BusinessException M1-003

  Scenario: token het han va token da dung
    Then verifyEmail(T-UMA-OLD) → M1-003 va account 43 khong doi
    And verifyEmail(T-USED) → M1-003

  Scenario: gui lai vo hieu token cu
    When resendVerification("uma@mail.com")
    Then T-UMA co used_at = now (bi thu hoi) va co dung 1 token VERIFY_EMAIL moi chua dung cho account 43
```

---

### TC-INT-002 — ⭐ 10 luồng tiêu thụ cùng một token

**Severity:** `CRITICAL` · **Condition:** TC-COND-006 · **Oracle:** ADR-M1-003 (tiêu thụ nguyên tử)
**Test File:** `test/com/grandhaven/dao/impl/AccountTokenConcurrencyIT.java`

```gherkin
Scenario: Q-TOKEN-CONSUME dong thoi
  Given token T-NORA chua dung, 10 luong cho cung CountDownLatch, moi luong mot connection
  When latch nha va moi luong goi AccountTokenDao.consume(conn, sha256Hex(T-NORA), SET_PASSWORD, now) roi commit
  Then dung 1 luong nhan 52, 9 luong nhan null
  And SELECT COUNT(*) FROM account_token WHERE token_hash = sha256Hex(T-NORA) AND used_at IS NOT NULL = 1
```

---

### TC-INT-003 — ⭐ Đếm sai mật khẩu đồng thời và khoá

**Severity:** `CRITICAL` · **Condition:** TC-COND-005 · **Oracle:** EF01-3, ADR-M1-004 (Q-FAIL một câu)
**Test File:** `test/com/grandhaven/dao/impl/AccountLockoutIT.java`

| # | Bối cảnh | Thao tác | Kỳ vọng |
|---|----------|----------|---------|
| 1 | Lan `failed_login_count = 0` | 10 luồng gọi `registerFailedLogin(42, now, 5, 15)` đồng thời (mỗi luồng một connection) | `failed_login_count = 10`; `locked_until = now + 15′`; 10 kết quả trả về có `count` khác nhau đôi một (1…10) |
| 2 | Lan `count = 4`, `locked_until NULL` | 1 lần | `(5, now + 15′)` |
| 3 | Lan `count = 5`, `locked_until = now − 1s` | 1 lần | `(1, NULL)` — khoá đã hết, đếm lại |
| 4 | Lan `count = 3` | `resetFailedLogin(42)` | `(0, NULL)` |
| 5 | Qua service: 5 lần `login` sai rồi 1 lần đúng (cùng `CLOCK_NOW`) | | 4 × `M1-004`, 1 × `M1-005`, lần đúng → `M1-005` |
| 6 | Như #5, lần đúng với `clockPlus(15′ + 1s)` | | thành công; `count = 0` |

**FAIL — dấu hiệu lỗi:** #1 ra `count < 10` (đọc rồi ghi hai câu).

---

### TC-INT-004 — Email duy nhất không phân biệt hoa thường

**Severity:** `HIGH` · **Condition:** TC-COND-007 · **Oracle:** Data BR #1, I9, collation `SQL_Latin1_General_CP1_CI_AS`

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `AccountDao.insert(conn, email = "LAN.TRAN@mail.com")` trực tiếp (bỏ qua chuẩn hoá) | `SQLException` mã `2627` |
| 2 | `register(..., "LAN.TRAN@mail.com", ...)` | `M1-002` |
| 3 | `createStaff(7, {email = "Jane@Guest.com"})` | `M1-002` (EF03-1 áp dụng cả email của khách) |
| 4 | Trước M1-MIG-001 chèn `Mixed@Case.com`; áp migration | email thành `mixed@case.com`; Q-V1 trả 0 dòng |

---

### TC-INT-005 — SSO trên DB thật: claim, tài khoản mới đồng thời

**Severity:** `CRITICAL` · **Condition:** TC-COND-008 · **Oracle:** ADR-M1-005, `UX_account_sso_subject`
**Test File:** `test/com/grandhaven/service/impl/SsoIT.java`

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `completeSso` với Google trả `{g-uma, uma@mail.com, true}` | account 43: `password_hash IS NULL`, `is_verified = 1`; T-UMA `used_at` có giá trị; 1 dòng `account_sso_identity (43, GOOGLE, g-uma)`; `login(uma@mail.com, mật khẩu cũ)` → `M1-004` |
| 2 | Lặp lại #1 | không thêm dòng; đăng nhập account 43 (nhánh "đã liên kết") |
| 3 | 2 luồng cùng `completeSso` `{g-new, new.guest@mail.com, true}` | đúng **1** `account` email đó, **1** `guest_profile`, **1** `account_sso_identity`; luồng thứ hai chờ Q-ACC-BY-EMAIL-LOCK rồi đi nhánh "đã liên kết" — cả hai nhận `SessionUser` cùng `accountId`, không lỗi |
| 4 | `AccountSsoIdentityDao.insert(conn, 42, GOOGLE, "sub-sam-001", …)` trực tiếp | `SQLException` 2627 (`UX_account_sso_subject`) |
| 5 | `completeSso` `{g-lan-2, lan.tran@mail.com, true}` khi Lan đã có `GOOGLE` `g-lan` | `SQLException` 2627 trên `UX_account_sso_account` → `M1-008` (một tài khoản chỉ liên kết một định danh Google) |
| 6 | 2 luồng cùng `sub = g-x` nhưng email khác nhau (`x1@mail.com`, `x2@mail.com` — giả lập Google đổi email) | một luồng tạo tài khoản; luồng kia gặp 2627 trên `UX_account_sso_subject`, chạy lại một lần và đăng nhập vào tài khoản đã liên kết — tổng cộng 1 tài khoản |

---

### TC-INT-006 — ⭐ `saveSection` trên DB thật

**Severity:** `CRITICAL` · **Condition:** TC-COND-009, TC-COND-012 · **Oracle:** UC02, AF02-1, AF02-2, EF02-2, ADR-M1-006, I3, I4, I7
**Test File:** `test/com/grandhaven/service/impl/HealthProfileIT.java`

```gherkin
Feature: UC02 luu tung phan
  Background:
    Given test data classification: SYNTHETIC
    And FX-001, FX-002, clock = CLOCK_NOW, user = Lan (gp 17)

  Scenario: luu lai phan an uong chi thay the phan do
    When saveSection(Lan, DIETARY, consent = true, [Peanut/MODERATE "Chi di ung dau phong rang", Halal])
    Then dong 302 va 303 co is_deleted = 1, condition_name '[deleted]', severity NULL, notes_encrypted '' (Q-V4 = 0 dong)
    And co 2 dong moi is_deleted = 0: Peanut/Moderate (notes LIKE 'v1:%'), Halal/NULL (notes '')
    And dong 301 (PHYSICAL) KHONG doi — so sanh tung cot voi truoc khi luu
    And consent_record moi: (17, DIETARY_DATA, 1, now)
    And audit_log moi: action UPDATE, entity 'health_profile', JSON_VALUE(details,'$.event') = 'HealthSectionSaved'
    And details KHONG chua 'Peanut', 'Halal', 'dau phong', 'v1:' (Q-V9 = 0 dong)

  Scenario: loi giua chung giu nguyen du lieu cu (EF02-2)
    Given AuditLogDao bi thay bang ban nem SQLException
    When saveSection(Lan, DIETARY, consent = true, [Egg/MILD])
    Then BusinessException M1-012
    And dong 302, 303 van is_deleted = 0 voi noi dung cu; khong co dong Egg; khong co consent_record moi

  Scenario: ghi chu doc lai dung
    When getMyProfile(17)
    Then dong Peanut co note "Chi di ung dau phong rang" (giai ma); dong Halal note rong

  Scenario: hai tab luu cung luc
    Given 2 luong cung saveSection(Lan, DIETARY, ...) voi 2 bo muc khac nhau
    Then sau ca hai: so dong DIETARY dang hoat dong = so muc cua DUNG MOT trong hai yeu cau (khong tron, khong nhan doi)
```

---

### TC-INT-007 — ⭐ Hai quản lý vô hiệu hoá nhau

**Severity:** `CRITICAL` · **Condition:** TC-COND-014 · **Oracle:** EF03-2, ADR-M1-008, I6
**Test File:** `test/com/grandhaven/service/impl/LastManagerIT.java`

```gherkin
Scenario: chi con Mona (7) va Ben (8) la quan ly
  Given 2 luong, CountDownLatch, moi luong mot connection
  When luong A goi setActive(7, 8, false) va luong B goi setActive(8, 7, false) cung luc
  Then dung 1 luong thanh cong
  And luong con lai nhan M1-010 hoac M1-014
  And Q-V6 (§14.1) tra 0 dong — van con dung 1 quan ly dang hoat dong
  And chay lai 20 lan (dat lai du lieu moi lan): ket qua tren dung 20/20
```

Bổ sung: `updateStaff(7, 8, {role = CHEF})` song song `updateStaff(8, 7, {role = CHEF})` → cũng đúng 1 thành công.

---

### TC-INT-008 — ⭐ `eraseCategories` trên DB thật

**Severity:** `CRITICAL` · **Condition:** TC-COND-013 · **Oracle:** UC05, BR-05, Data BR #4, ADR-M1-007, I3, I8

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `eraseCategories(Lan, {DIETARY}, "Haven2026!")` | 302, 303 xoá trắng, `deleted_at = now`; 301 nguyên; `consent_record (17, DIETARY_DATA, 0, now)` là dòng mới nhất (Q-CONSENT-LATEST); audit `DELETE` `rows: 2`; Q-V4, Q-V8 = 0 dòng |
| 2 | Sau #1: `HealthProfileDao.findOwnDietProfile(17)` (Q-OWN) | 0 dòng |
| 3 | Sau #1: `findKitchenSafeByOrderDate(07/10)` (đơn M-1 của gp 17) | key `MEAL:<M-1>` không có cờ nào |
| 4 | Gọi lại #1 với `clockPlus(1h)` | thành công, `rowsErased = 0`; `deleted_at` của 302, 303 **vẫn** là thời điểm #1 |
| 5 | `eraseCategories(Lan, {PHYSICAL})` | 301 xoá trắng; `findPhysicalForTherapist` (Q-HEALTH) không còn trả dòng của gp 17 |
| 6 | `eraseCategories(Jane, {DIETARY})` | `M1-017`; 311 nguyên |
| 7 | `eraseCategories(Max (gp 21), {PHYSICAL})` — Max là **thành viên** của B-60 `Checked-In` | `M1-017`; 321 nguyên |
| 8 | Sau #1: `getPrivacyOverview(Lan)` | `dietaryCount = 0`, `physicalCount = 1`; `consents[DIETARY_DATA].consented = false` |

---

### TC-INT-009 — Q-ACTIVE-STAY-GUEST (hợp đồng với Module 2)

**Severity:** `HIGH` · **Condition:** TC-COND-013 · **Oracle:** L12, EF05-1, spec §5.2.3
**Test File:** `test/com/grandhaven/dao/impl/BookingDaoActiveStayContractIT.java` (chạy trên `BookingDaoImpl` của Module 2; nếu M2 chưa có, chạy trên `BookingDaoStub` dùng đúng câu Q-ACTIVE-STAY-GUEST)

| # | gp | Dữ liệu FX-005 | `now` | Kỳ vọng |
|---|----|----------------|-------|---------|
| 1 | 1 (Jane) | B-1 `Confirmed`, B-60 `Checked-In` | `CLOCK_NOW` | `true` |
| 2 | 21 (Max) | thành viên RB-60 `Checked-In` | | `true` |
| 3 | 22 (Pia) | B-61 `Pending`, hạn 09:10 | 09:00 | `true` |
| 4 | 22 (Pia) | như #3 | 09:10 (= hạn) | `false` (`hold_expires_at > now` nghiêm ngặt) |
| 5 | 23 (Eli) | B-62 `Pending` hết hạn, B-63 `Checked-Out`, B-64 `Cancelled` | 09:00 | `false` |
| 6 | 17 (Lan) | không có booking | | `false` |

---

### TC-INT-010 — ⭐ Câu SQL cho Module 2 / 3 / 4 trả đúng phạm vi

**Severity:** `CRITICAL` · **Condition:** TC-COND-016 · **Oracle:** BR-03, Data BR #3, ADR-M3-003, ADR-M4-001, L10 của M2, spec §8.4
**Test File:** `test/com/grandhaven/dao/impl/HealthProfileDaoContractIT.java`

| # | Gọi | Dữ liệu | Kỳ vọng |
|---|-----|---------|---------|
| 1 | `findPhysicalForTherapist(S-101, 2, 06/10)` | S-101 người nhận gp 21 | đúng 1 dòng 321 (`Recent Injury`, `Severe`, ghi chú mã hoá) |
| 2 | `findPhysicalForTherapist(S-101, 4 (Marco), 06/10)` | sai therapist | 0 dòng |
| 3 | `findPhysicalForTherapist(S-101, 2, 07/10)` | sai ngày | 0 dòng |
| 4 | `findPhysicalForTherapist(S-102, 2, 10/10)` | người nhận gp 1 (Jane) — **không phải** người đặt RB-60 | chỉ dòng `PHYSICAL_CONDITION` của gp 1 (không có → 0 dòng); **không** trả 311 (`FOOD_ALLERGY`) |
| 5 | `findOwnDietProfile(17)` | | 302, 303; không có 301, 304; `ResultSetMetaData` không có cột `notes_encrypted` |
| 6 | `findKitchenSafeByOrderDate(07/10)` | đơn M-1 của gp 17 | key `MEAL:<M-1>` có cờ `Peanut/Severe`, `Vegan`; không có `Lower Back Pain`; không có tên khách |
| 7 | `countConsentedActive(17)` / `(23)` | | 3 / 0 |
| 8 | Ghi `consent_given = 0` cho 302 (giả lập dữ liệu cũ) | | #5, #6 không còn 302 |
| 9 | `GuestProfileDao.findByEmail("jane@guest.com")` / `("robert@staff.com")` / `("dee@mail.com")` | | `GuestIdentity{1, 1, "Jane Guest", …}` / `null` (nhân viên) / `null` (vô hiệu) |

---

### TC-INT-011 — Master data trên DB thật

**Severity:** `HIGH` · **Condition:** TC-COND-015 · **Oracle:** UC04, EF04-1, ADR-M1-009

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `RetreatPackageDao.countActiveBookings(1)` / `(2)` | 2 (B-1, B-60; B-63 `Checked-Out`, B-64 `Cancelled` không đếm) / 2 (B-61, B-62 — `Pending` hết hạn vẫn đếm, đếm thừa là chủ ý của ADR-M1-009) |
| 2 | `VillaCategoryDao.countActiveBookings(1)` | 2 (B-1 V-101, B-60 V-102); B-63 `Checked-Out`, B-64 `Cancelled` không đếm |
| 3 | `VillaDao.countActiveBookings(3)` (V-103) | 0 |
| 4 | `SpaServiceDao.countUpcomingSessions(1, 06/10)` / `(2, 06/10)` / `(1, 07/10)` | 1 (S-101) / 1 (S-102) / 0 |
| 5 | `TreatmentRoomDao.countUpcomingSessions(1, 06/10)` | 1 (S-101; S-103 đã `Completed`) |
| 6 | `save(pkg 1 với 3 inclusion mới)`, ép lỗi ở INSERT inclusion thứ 3 | rollback: `package_spa_inclusion` của gói 1 vẫn là (1,1,2), (1,3,1); `retreat_package` không đổi |
| 7 | 2 luồng cùng tạo villa `V-301` | đúng 1 thành công, luồng kia `M1-016` |
| 8 | `setAvailability(3 (Pavilion, In Use), true)` | 1 dòng → `Available`; `TreatmentRoomDao.update(...)` trên phòng 3 không đổi `status` |
| 9 | `setActive(VILLA_CATEGORY, 2, false, true)` rồi `findOptions(...)` (M2) | loại 2 không còn trong kết quả |

---

### TC-INT-012 — Danh sách nhân viên

**Severity:** `MEDIUM` · **Condition:** TC-COND-014 · **Oracle:** UC03 bước 1, L26, Coding-Convention §9.1

| # | `StaffQuery` | Kỳ vọng |
|---|--------------|---------|
| 1 | trống | 2, 3, 4, 5, 7, 8, 52 (7 dòng, sắp theo tên); **không** có 900 `SYSTEM`, không có khách |
| 2 | `role = THERAPIST` | 2, 52 |
| 3 | `active = false` | 0 dòng (sau khi vô hiệu 52 → 1 dòng) |
| 4 | `keyword = "grandhaven"` | 7, 8, 52 |
| 5 | `keyword = "%"` | 0 dòng (`%` được escape, không phải "tất cả") |
| 6 | `keyword = "' OR 1=1 --"` | 0 dòng, không lỗi |
| 7 | 25 nhân viên giả, `page = 2` | 5 dòng; `countStaff = 25` |

---

### TC-INT-013 — Migration M1-MIG-001 và rollback

**Severity:** `HIGH` · **Condition:** TC-COND-019 · **Oracle:** spec §5.2.4, §12.2, L25, DEP-M1-1…4
**Cách chạy:** `sqlcmd -b` trên bản sao `TheGrandHaven_Test` tạo từ `resort.sql` gốc; kết quả ghi vào MR

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Chạy migration **không** truyền `-v ADMIN_*` | `sqlcmd` dừng với lỗi biến chưa định nghĩa; `OBJECT_ID('dbo.account_token')` vẫn `NULL` |
| 2 | Truyền `ADMIN_PASSWORD_HASH="abc"` | `THROW 50001`; không có bảng mới, không có tài khoản mới (transaction rollback) |
| 3 | Truyền đủ biến hợp lệ | in "áp dụng thành công"; có `account_token`, `account_sso_identity`, cột `failed_login_count`, `locked_until`, `CK_consent_type`, `IX_consent_guest_type`, `CK_health_severity`, `IX_health_active_guest`; 1 tài khoản `Admin` mới đăng nhập được |
| 4 | Chạy lại #3 | in "bỏ qua"; không thêm tài khoản |
| 5 | `INSERT consent_record (..., consent_type = 'MARKETING', ...)` | lỗi CHECK |
| 6 | Tạo tài khoản SSO-only rồi chạy rollback | `THROW 50101`; schema giữ nguyên |
| 7 | Xoá tài khoản SSO-only, chạy rollback | bảng / cột / ràng buộc mới biến mất; tài khoản quản lý đầu tiên **còn**; `consent_record`, `audit_log` không mất dòng |
| 8 | Chạy rollback lần 2 | in "không có gì để rollback" |

---

### SECURITY / E2E TEST CASES

> Tomcat 10 test chạy WAR với `GH_DB_URL` → `TheGrandHaven_Test`, `GH_DATA_KEY` = `TEST_KEY`, không có `GH_SMTP_HOST` (dùng `LogOnlyEmailService` — test đọc link từ log hoặc từ `RecordingEmailService` khi chạy embedded), `GH_GOOGLE_*` trỏ máy chủ giả của TC-UNIT-021. Client: `CsrfAwareClient` (FX-010). Base URL `http://localhost:8080/TheGrandHaven`.

### TC-E2E-001 — UC01 đủ luồng và đổi session id

**Severity:** `CRITICAL` · **Condition:** TC-COND-003, TC-COND-007 · **Oracle:** UC01 bước 1–6, ASVS V3.2.1

```gherkin
Scenario: dang ky → xac minh → dang nhap
  Given GET /auth/register → 200, co _csrf, JSESSIONID = J0
  When POST /auth/register (Kim, Le, kim.le@mail.com, 0912345678, Vietnam, Haven2026! x2, _csrf)
  Then 302 → /auth/register/sent; trang hien "k***@mail.com"
  When GET link xac minh lay tu log
  Then 302 → /auth/login?verified=1
  When POST /auth/login (kim.le@mail.com, Haven2026!, _csrf)
  Then 302 → /guest/dashboard
  And cookie JSESSIONID moi J1 ≠ J0                     # Oracle: ASVS V3.2.1
  And GET /guest/dashboard voi J0 → 302 /auth/login       # session cu da bi huy
  And header Set-Cookie co HttpOnly; SameSite=Lax
```

---

### TC-E2E-002 — Khoá và thông báo không lộ tài khoản

**Severity:** `HIGH` · **Condition:** TC-COND-005 · **Oracle:** EF01-3, ASVS V2.2

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | `POST /auth/login` `nobody@mail.com` / sai và `lan.tran@mail.com` / sai | HTML phần thông báo **giống hệt** ("Invalid email or password.") |
| 2 | 5 lần sai cho Lan | lần 5 HTTP 423, `M1-005` có số phút |
| 3 | Lần 6 mật khẩu đúng | vẫn `M1-005` |
| 4 | `POST /auth/staff-login` với Lan (khách) đúng mật khẩu (sau khi đặt lại khoá) | `M1-004`; `failed_login_count` không tăng |

---

### TC-E2E-003 — Đăng xuất

**Severity:** `HIGH` · **Condition:** TC-COND-003 · **Oracle:** UC01A, AF01A-1, AF01A-2, EF01A-1, EF01A-2

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Đăng nhập Lan trên client A và client B | cả hai vào được `/guest/dashboard` |
| 2 | A: `POST /auth/logout` (`_csrf`) | 302 `/auth/login?loggedOut=1`; `Set-Cookie: JSESSIONID=; Max-Age=0` |
| 3 | A dùng lại cookie cũ `GET /account/health-profile` | 302 `/auth/login?next=/account/health-profile` |
| 4 | B `GET /guest/dashboard` | 200 (AF01A-1 — chỉ phiên hiện tại) |
| 5 | A `POST /auth/logout` lần 2 (không session) | 302 `/auth/login`, không 500 (EF01A-2) |
| 6 | `GET /auth/logout` | 405 |
| 7 | Mọi trang sau đăng nhập (`/guest/dashboard`, `/account/*`, `/admin/*`) | header `Cache-Control: no-store` |
| 8 | Lặp #1–#3 cho Robert (Receptionist), Sarah (Therapist), Mona (Manager) | như trên (AF01A-2 — mọi role) |

---

### TC-E2E-004 — ⭐ Ô đồng ý không bao giờ tick sẵn; server từ chối khi thiếu đồng ý

**Severity:** `CRITICAL` · **Condition:** TC-COND-010 · **Oracle:** UC02 bước 2, EF02-1, BR-04, Data BR #2, NĐ 356/2025, Coding-Convention §9.3

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Lan (đã đồng ý cả hai loại ở FX-002) `GET /account/health-profile/edit?section=PHYSICAL` và `?section=DIETARY` | HTML: mọi `<input type="checkbox" name="consent"` **không** có thuộc tính `checked` (parse bằng regex trên thẻ, không chỉ tìm chuỗi) |
| 2 | `POST /save` thiếu `consent` → trang lỗi hiện lại | ô đồng ý vẫn không `checked`; dữ liệu mục đã nhập được giữ |
| 3 | `POST /save` với `consent=off`, `consent=`, `consent=true` | `off` / rỗng → `M1-011`; chỉ `on` được chấp nhận (khớp giá trị mặc định của checkbox HTML) — `true` → `M1-011` |
| 4 | Sau #2, #3 | `SELECT COUNT(*) FROM health_profile WHERE guest_profile_id = 17` và `consent_record` không đổi |
| 5 | Trang có văn bản đồng ý và phiên bản `2026-10-v1` | có |

---

### TC-E2E-005 — ⭐ Ma trận phân quyền §16 và §9.1

**Severity:** `CRITICAL` · **Condition:** TC-COND-001 · **Oracle:** spec §9.1, §16, BR-03
**Test File:** `test/com/grandhaven/e2e/AuthorizationMatrixE2E.java` (`@ParameterizedTest` 7 vai × 14 URL)

| URL đại diện | Không đăng nhập | GUEST | RECEPTIONIST | THERAPIST | CHEF | HOUSEKEEPER | MANAGER |
|--------------|-----------------|-------|--------------|-----------|------|-------------|---------|
| `/guest/dashboard` | 302 | 200 | 403 | 403 | 403 | 403 | 403 |
| `/account/health-profile` | 302 | 200 | 403 | 403 | 403 | 403 | 403 |
| `/admin/staff` | 302 | 403 | 403 | 403 | 403 | 403 | 200 |
| `/admin/master-data` | 302 | 403 | 403 | 403 | 403 | 403 | 200 |
| `/spa/therapist/schedule` | 302 | 403 | 403 | ≠403 | 403 | 403 | ≠403 |
| `/spa/schedule` | 302 | ≠403 | 403 | 403 | 403 | 403 | ≠403 |
| `/fnb/chef/dashboard` | 302 | 403 | 403 | 403 | ≠403 | 403 | ≠403 |
| `/fnb/meals` | 302 | ≠403 | 403 | 403 | 403 | 403 | 403 |
| `/reception/arrivals` | 302 | 403 | ≠403 | 403 | 403 | 403 | ≠403 |
| `/housekeeping/dashboard` | 302 | 403 | ≠403 | 403 | 403 | ≠403 | ≠403 |
| `/checkout/invoice` | 302 | 403 | ≠403 | 403 | 403 | 403 | ≠403 |
| `/packages` | 200 | 200 | 200 | 200 | 200 | 200 | 200 |
| `/unknown` | 302 | 403 | 403 | 403 | 403 | 403 | 403 |
| `/auth/login` | 200 | 200 | 200 | 200 | 200 | 200 | 200 |

`≠403` = qua `AuthFilter` (Servlet của module khác có thể chưa có → 404 cũng chấp nhận). Bổ sung: Lan `GET /account/health-profile?guestProfileId=1` → chỉ thấy dữ liệu gp 17.

---

### TC-E2E-006 — CSRF từ origin khác

**Severity:** `CRITICAL` · **Condition:** TC-COND-002 · **Oracle:** L23, ASVS V4.2.2

| # | Thao tác (cookie hợp lệ, **không** có `_csrf`) | Kỳ vọng |
|---|-----------------------------------------------|---------|
| 1 | Lan: `POST /account/privacy/delete` `sections=DIETARY&password=Haven2026!` | 403 `M1-019`; hồ sơ không đổi |
| 2 | Mona: `POST /admin/staff/deactivate` `id=2` | 403; Sarah vẫn `is_active = 1` |
| 3 | Mona: `POST /admin/master-data/save` | 403 |
| 4 | Lan: `POST /account/health-profile/save` với `_csrf` của **phiên khác** | 403 |
| 5 | Cookie có `SameSite=Lax` | trình duyệt không gửi cookie cho `POST` cross-site (kiểm header, không cần trình duyệt thật) |

---

### TC-E2E-007 — UC05 đủ luồng

**Severity:** `CRITICAL` · **Condition:** TC-COND-013 · **Oracle:** UC05 bước 1–6, AF05-1, EF05-1, EF05-2

```gherkin
Scenario: xoa du lieu an uong
  Given Lan dang nhap
  When GET /account/privacy → hien "3 muc" va trang thai dong y
  And GET /account/privacy/delete → co "This action is permanent and cannot be undone", o chon PHYSICAL / DIETARY, o mat khau
  And POST /account/privacy/delete (sections=DIETARY, password=Haven2026!, _csrf)
  Then 302 /account/privacy?erased=1 → "Your health data has been permanently removed"
  And GET /account/health-profile → phan an uong rong, phan the chat con Lower Back Pain

Scenario: EF05-1 con booking
  Given Jane dang nhap (B-1 Confirmed)
  When POST /account/privacy/delete (sections=DIETARY, password, _csrf)
  Then 200 + "Please complete or cancel all active bookings before requesting data deletion"

Scenario: EF05-2 huy
  Given Lan o trang xac nhan
  When bam "Huy" (GET /account/privacy)
  Then khong co request POST nao; health_profile khong doi

Scenario: SSO-only
  Given Sam dang nhap bang Google gia luc T
  When POST /account/privacy/delete (sections=PHYSICAL, confirmPhrase=DELETE) luc T + 11 phut
  Then M1-018 + nut "Dang nhap lai bang Google"
```

---

### TC-E2E-008 — UC03 mời, đặt mật khẩu, thu hồi phiên

**Severity:** `HIGH` · **Condition:** TC-COND-003, TC-COND-014 · **Oracle:** UC03 bước 2–6, AF03-2, L4, L15

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Mona `POST /admin/staff/save` (Tara Therapist, `tara@grandhaven.vn`, `THERAPIST`) | 302; email mời có link `/auth/set-password?token=…`; **không** có mật khẩu trong email |
| 2 | Mở link (GET) 2 lần | cả hai hiện form (GET không tiêu thụ) |
| 3 | `POST /auth/set-password` mật khẩu hợp lệ | 302 `/auth/staff-login?passwordSet=1`; dùng lại link → `M1-003` |
| 4 | Tara đăng nhập `/auth/staff-login` | 302 `/spa/therapist/schedule` |
| 5 | Mona vô hiệu hoá Tara | 302 `/admin/staff` |
| 6 | Request kế tiếp của Tara (cookie cũ) | 302 `/auth/login` (phiên đã bị `invalidateAll`) |
| 7 | Tara đăng nhập lại | `M1-009` |
| 8 | Mona tự vô hiệu hoá | 409 `M1-014` |

---

### TC-E2E-009 — UC04 cảnh báo ảnh hưởng và lan truyền

**Severity:** `MEDIUM` · **Condition:** TC-COND-015 · **Oracle:** UC04 bước 6, AF04-1, EF04-1

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Mona sửa giá gói 1 → 2600.00, `acknowledgeImpact=false` | 200 + "This item is used in 2 active bookings. Changes may affect ongoing reservations." + nút "Vẫn lưu"; DB không đổi |
| 2 | Bấm "Vẫn lưu" | 302; `retreat_package.total_price = 2600.00`; `booking.total_cost` của B-1 **không** đổi |
| 3 | Khách `GET /packages/detail?id=1` (M2) | hiện giá mới |
| 4 | Ngừng bán gói 2 (có xác nhận) | `/packages` không còn gói 2 |
| 5 | Tạo dịch vụ spa trùng tên `deep rest massage` | `M1-016` |

---

### TC-E2E-010 — XSS, open redirect, rò rỉ log

**Severity:** `HIGH` · **Condition:** TC-COND-017, TC-COND-018 · **Oracle:** spec §4.3, §14.2, Coding-Convention §9.4

| # | Thao tác | Kỳ vọng |
|---|----------|---------|
| 1 | Đăng ký với `firstName = <script>alert(1)</script>` | `/guest/dashboard` hiện `&lt;script&gt;`, không thực thi |
| 2 | Lưu ghi chú `"><img src=x onerror=alert(1)>` cho mục `Other` | trang hồ sơ hiện đã escape |
| 3 | Mona tìm nhân viên `q=<b>x</b>` | ô tìm kiếm hiện lại đã escape |
| 4 | `GET /auth/login?next=//evil.com` → đăng nhập | 302 tới dashboard, **không** tới `evil.com` |
| 5 | Sau toàn bộ E2E: chạy lệnh grep ở spec §14.2 trên log Tomcat test | không có kết quả ngoài dòng `DEV-ONLY verification link` |
| 6 | Sau toàn bộ E2E: Q-V1…Q-V10 | 0 dòng |

---

## 5. Red-Green-Refactor Tracker

| TC ID | Test File | 🔴 RED | 🟢 GREEN (commit) | 🔵 Refactor |
|-------|-----------|:------:|:-----------------:|-------------|
| TC-UNIT-001 | `test/com/grandhaven/filter/AuthFilterDecideTest.java` | `[ ]` | | |
| TC-UNIT-002 | `test/com/grandhaven/filter/CsrfFilterTest.java` | `[ ]` | | |
| TC-UNIT-003 | `test/com/grandhaven/util/SafeRedirectTest.java` | `[ ]` | | |
| TC-UNIT-004 | `test/com/grandhaven/util/PasswordHasherTest.java` | `[ ]` | | |
| TC-UNIT-005 | `test/com/grandhaven/util/policy/PasswordPolicyTest.java` | `[ ]` | | |
| TC-UNIT-006 | `test/com/grandhaven/util/EncryptionUtilTest.java` | `[ ]` | | |
| TC-UNIT-007 | `test/com/grandhaven/util/TokenGeneratorTest.java` | `[ ]` | | |
| TC-UNIT-008 | `test/com/grandhaven/constant/RoleNameTest.java` | `[ ]` | | |
| TC-UNIT-009 | `test/com/grandhaven/service/impl/AuthServiceLoginTest.java` | `[ ]` | | |
| TC-UNIT-010 | `test/com/grandhaven/service/impl/AuthServiceSsoTest.java` | `[ ]` | | |
| TC-UNIT-011, 012 | `test/com/grandhaven/service/impl/AuthServiceRegistrationTest.java` + `test/com/grandhaven/controller/auth/RegisterServletTest.java` | `[ ]` | | |
| TC-UNIT-013 | `test/com/grandhaven/util/policy/HealthCatalogTest.java` | `[ ]` | | |
| TC-UNIT-014, 015 | `test/com/grandhaven/service/impl/HealthProfileServiceImplTest.java` | `[ ]` | | |
| TC-UNIT-016 | `test/com/grandhaven/service/impl/StaffAccountServiceImplTest.java` | `[ ]` | | |
| TC-UNIT-017 | `test/com/grandhaven/util/policy/MasterDataValidatorTest.java` | `[ ]` | | |
| TC-UNIT-018 | `test/com/grandhaven/service/impl/MasterDataServiceImplTest.java` | `[ ]` | | |
| TC-UNIT-019 | `test/com/grandhaven/util/SessionRegistryTest.java` | `[ ]` | | |
| TC-UNIT-020 | `test/com/grandhaven/util/SessionManagerTest.java` | `[ ]` | | |
| TC-UNIT-021 | `test/com/grandhaven/integration/HttpGoogleOidcClientTest.java` | `[ ]` | | |
| TC-UNIT-022 | `test/com/grandhaven/util/AuditDetailsTest.java` | `[ ]` | | |
| TC-UNIT-023 | `test/com/grandhaven/util/ValidationUtilTest.java` | `[ ]` | | |
| TC-INT-001, 004 | `test/com/grandhaven/service/impl/RegistrationIT.java` | `[ ]` | | |
| TC-INT-002 | `test/com/grandhaven/dao/impl/AccountTokenConcurrencyIT.java` | `[ ]` | | |
| TC-INT-003 | `test/com/grandhaven/dao/impl/AccountLockoutIT.java` | `[ ]` | | |
| TC-INT-005 | `test/com/grandhaven/service/impl/SsoIT.java` | `[ ]` | | |
| TC-INT-006, 008 | `test/com/grandhaven/service/impl/HealthProfileIT.java` | `[ ]` | | |
| TC-INT-007 | `test/com/grandhaven/service/impl/LastManagerIT.java` | `[ ]` | | |
| TC-INT-009 | `test/com/grandhaven/dao/impl/BookingDaoActiveStayContractIT.java` | `[ ]` | | |
| TC-INT-010 | `test/com/grandhaven/dao/impl/HealthProfileDaoContractIT.java` | `[ ]` | | |
| TC-INT-011 | `test/com/grandhaven/service/impl/MasterDataIT.java` | `[ ]` | | |
| TC-INT-012 | `test/com/grandhaven/dao/impl/AccountDaoStaffIT.java` | `[ ]` | | |
| TC-INT-013 | Chạy script spec §5.2.4 / §12.2 bằng `sqlcmd -b` trên bản sao DB test, kết quả ghi vào MR | `[ ]` | | |
| TC-E2E-001…004, 007, 010 | `test/com/grandhaven/e2e/AuthAndHealthE2E.java` | `[ ]` | | |
| TC-E2E-005 | `test/com/grandhaven/e2e/AuthorizationMatrixE2E.java` | `[ ]` | | |
| TC-E2E-006 | `test/com/grandhaven/e2e/CsrfE2E.java` | `[ ]` | | |
| TC-E2E-008, 009 | `test/com/grandhaven/e2e/AdminE2E.java` | `[ ]` | | |

### 5.1 Red Gate Protocol (CASE 2.0 — GATE-2)

> Trước khi implement, chạy toàn bộ test với stub ném lỗi. **Mọi** test phải FAIL. Test nào PASS ngay là **AP-AI-002** → viết lại.

**Stub cho Red Phase:**

```java
public final class AuthFilter implements Filter {
    static Decision decide(String path, boolean authenticated, String roleAttr) {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    }
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    }
}

public final class EncryptionUtil {
    public static String encrypt(String plain) { throw new UnsupportedOperationException("Red Phase stub"); }
    public static String decrypt(String cipher) { throw new UnsupportedOperationException("Red Phase stub"); }
}
```

*(Tương tự cho `CsrfFilter`, `SessionManager`, `SessionRegistry`, `PasswordHasher`, `PasswordPolicy`, `TokenGenerator`, `SafeRedirect`, `ValidationUtil`, `AuditDetails`, `MiniJson`, `HealthCatalog`, `MasterDataValidator`, `HttpGoogleOidcClient`, bốn `*ServiceImpl` và DAO impl. Enum `RoleName` ở Red Phase: `fromDbValue()`, `dashboardPath()` ném lỗi.)*

**Red Gate Verification:**

| TC ID | Stub | Expected | Actual | Root cause nếu PASS |
|-------|------|----------|--------|---------------------|
| TC-UNIT-001…023 | `throw UnsupportedOperationException` | 🔴 FAIL | ☐ FAIL ☐ PASS | ☐ Tautology ☐ Shared state ☐ Hallucinated import |
| TC-UNIT-014 #1, TC-UNIT-015 #5 | Service stub **không** kiểm tra gì, chỉ gọi DAO | 🔴 FAIL (`verifyNoInteractions` hỏng) | ☐ FAIL ☐ PASS | ☐ Assert sai đối tượng |
| TC-INT-002, 003, 007 | DAO `SELECT` rồi `UPDATE` (hai câu, không khoá) | 🔴 FAIL | ☐ FAIL ☐ PASS | ☐ Latch sai ☐ Dùng chung connection |
| TC-INT-001, 004…006, 008…012 | DAO / Service stub | 🔴 FAIL | ☐ FAIL ☐ PASS | ☐ Seed thiếu |
| TC-INT-013 | Chạy rollback trước migration | 🔴 FAIL | ☐ FAIL ☐ PASS | |
| TC-E2E-001…010 | Servlet trả 501; `AuthFilter` stub cho qua mọi thứ | 🔴 FAIL | ☐ FAIL ☐ PASS | |

> ⚠️ TC-INT-002, 003, 007 có thể PASS "may mắn" nếu các luồng không thật sự chạy song song. Bắt buộc: `CountDownLatch` nhả cùng lúc, mỗi luồng **một connection riêng**, chạy Red Gate **3 lần** — phải FAIL 3/3 với stub hai câu. Nếu không ổn định, thêm `WAITFOR DELAY '00:00:00.200'` giữa bước đọc và bước ghi **trong stub** để mở rộng cửa sổ race.

**Red Gate bổ sung — "phá có chủ đích" sau khi GREEN** (spec §14.3): mỗi dòng phải làm test tương ứng FAIL trở lại.

| Test | Cách phá | Kết quả bắt buộc |
|------|----------|------------------|
| TC-UNIT-001 #9 | Đảo `/spa/` lên trước `/spa/therapist/` | FAIL |
| TC-UNIT-001 #2 | Đưa `"/"` vào `PUBLIC_URLS` (dùng `matches()`) | FAIL |
| TC-UNIT-001 #23, TC-E2E-005 | Không khớp rule → cho qua | FAIL |
| TC-UNIT-001 #25 | Quay về `rule[1].contains(userRole)` | FAIL |
| TC-UNIT-020 #1, TC-E2E-001 | Bỏ `old.invalidate()` | FAIL |
| TC-UNIT-009 #2 | Kiểm tra mật khẩu trước kiểm tra khoá | FAIL (`verify` bị gọi) |
| TC-UNIT-009 #1 | Bỏ `verifyDummy` | FAIL |
| TC-INT-003 #1 | Q-FAIL tách thành `SELECT` + `UPDATE` | FAIL (`count < 10`) |
| TC-INT-001, TC-INT-002 | Bỏ `AND used_at IS NULL` | FAIL |
| TC-UNIT-010 hàng Uma, TC-INT-005 #1 | Bỏ nhánh claim | FAIL (mật khẩu cũ vẫn đăng nhập được) |
| TC-UNIT-014 #1, TC-E2E-004 #3 | Bỏ kiểm tra `consent` ở Service | FAIL |
| TC-E2E-004 #1 | JSP thêm `${consented ? 'checked' : ''}` | FAIL |
| TC-INT-006, Q-V7 | Bỏ `EncryptionUtil.encrypt()` khi lưu ghi chú | FAIL |
| TC-INT-006 #1 | Q-WIPE không lọc `data_category` | FAIL (dòng 301 bị xoá) |
| TC-INT-008 #1, Q-V4 | Q-WIPE chỉ đặt `is_deleted = 1` | FAIL |
| TC-INT-008 #4 | Q-WIPE bỏ `AND is_deleted = 0` | FAIL (`deleted_at` bị ghi lại) |
| TC-INT-008 #7 | Q-ACTIVE-STAY-GUEST bỏ nhánh `room_booking_member` | FAIL |
| TC-INT-007 | Bỏ Q-LOCK-ADMIN-ROLE | FAIL (cả hai thành công ít nhất 1/20 lần) |
| TC-UNIT-016 #8 | Không khoá / kiểm lại dòng actor | FAIL |
| TC-INT-010 #4 | Q-HEALTH join qua `booking.guest_profile_id` | FAIL |
| TC-INT-010 #5 | Q-OWN chọn thêm `notes_encrypted` | FAIL |
| TC-UNIT-022 #3 | Bỏ danh sách khoá cấm | FAIL |
| TC-UNIT-018 #5 | `M1-023` chỉ áp dụng khi `!acknowledgeImpact` | FAIL |

**Red Gate Evidence:**

- Stub commit hash: `___`
- Tất cả FAIL? ☐ Yes → **GATE-2 PASS** (T2 → T3)
- Log: `05-Development/TheGrandHeaven/build/test/results/red-gate-m1.txt`

---

## 6. Entry / Exit Criteria

### Entry Criteria

- [ ] `GRANDHAVEN-M1-IMP-001` đã được Team Lead review; chủ M2–M6 xác nhận bảng rule §9.1 và hợp đồng §8.4
- [ ] Logic Issues (§2) được xác nhận; L4 (link đặt mật khẩu), L11 (xoá trắng) có ý kiến BA / DPO hoặc chấp nhận tạm theo ADR
- [ ] M1-MIG-001 đã chạy trên `TheGrandHaven_Test` *(bắt buộc cho TC-INT-*; TC-UNIT-* không cần)*; M2-MIG-001, M3-MIG-001, M4-MIG-001 cho TC-INT-009, TC-INT-010
- [ ] `test/resources/m1_fixture.sql`, `m1_fixture_m2m3.sql`, `M1Fixtures.seedHealth()` sẵn sàng
- [ ] `DbContext` đọc chuỗi kết nối test từ `GH_TEST_DB_URL` (spec §11.1); không hard-code mật khẩu
- [ ] `GH_DATA_KEY` của môi trường test = `TEST_KEY` (FX-007) — **khác** khoá dev / demo
- [ ] Stub `EmailService` (FX-008), `GoogleOidcClient` (FX-009); stub `BookingDao` nếu Module 2 chưa có

### Exit Criteria (DoD)

- [ ] `ant test` — tất cả unit test xanh, không `@Disabled`
- [ ] Integration test xanh trên `TheGrandHaven_Test`; TC-INT-002, 003, 007 xanh **5 lần liên tiếp**
- [ ] Coverage ≥ 80% dòng cho `AuthServiceImpl`, `HealthProfileServiceImpl`, `StaffAccountServiceImpl`, `MasterDataServiceImpl`, `HealthProfileDaoImpl`, `AccountDaoImpl`; `AuthFilter`, `CsrfFilter`, `EncryptionUtil`, `PasswordHasher`, `HealthCatalog`, `MasterDataValidator` ≥ 95% nhánh (JaCoCo)
- [ ] §14.1 Q-V1…Q-V10 trả 0 dòng sau khi chạy toàn bộ integration test
- [ ] Lệnh grep ở spec §14.2 trên `build/test/results/` và log Tomcat test → không có kết quả (trừ file fixture)
- [ ] Không có `java.util.Random`, `Math.random`, `LocalDateTime.now()` / `LocalDate.now()` không tham số trong `service/impl` và `util` (dùng `Clock`, `SecureRandom`)

**Exit Criteria bổ sung — CASE 2.0:**

- [ ] **Red Gate (§5.1)** có bằng chứng
- [ ] **Contract Existence** — mọi import trong test resolve được: `ant compile-test` không lỗi `cannot find symbol`
- [ ] **Props Isolation** — không có field `static` bị sửa trong class test; dữ liệu tạo qua `M1Fixtures`
- [ ] **Oracle Source** — mỗi `assert` quan trọng có comment `// Oracle: <UC/BR/ADR/Figma>`
- [ ] **Hợp đồng dùng chung** — TC-UNIT-001, TC-UNIT-008, TC-INT-010 xanh **trước** khi M2–M6 merge Servlet của họ

### Suspension Criteria

- DEP-M1-1…4 chưa xong → tạm dừng TC-INT-001…003, 005, 013 và E2E liên quan (unit test vẫn chạy)
- TC-INT-002, 003, 007 xanh / đỏ thất thường → dừng merge, điều tra câu nguyên tử / thứ tự khoá trước
- Bất kỳ test nào làm lộ ghi chú y tế bản rõ vào log / DB → dừng toàn bộ, báo DPO theo spec §12.3
- Phát hiện mâu thuẫn mới giữa UC Spec, AD, Figma, ERD → dừng, ghi Logic Issue mới, hỏi Team Lead

---

## 7. Rollback Plan

```bash
# Go migration tren DB test (KHONG chay tren DB that): chay script rollback o GRANDHAVEN-M1-IMP-001 §12.2
sqlcmd -S localhost -d TheGrandHaven_Test -b -i rollback_m1.sql   # rollback_m1.sql = noi dung khoi SQL o §12.2

# Hoan tac file code cua Module 1 (KHONG hoan tac dal/DBContext.java ve ban co mat khau tren may dung chung)
git checkout -- 05-Development/TheGrandHeaven/src/java/com/grandhaven/filter \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/auth \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/AuthServiceImpl.java \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java
```

> Hoàn tác `filter/` ảnh hưởng **mọi** module — báo nhóm trước (spec §12.3).

---

## 8. CASE 2.0 Anti-Pattern Detection

| AP-ID | Anti-Pattern | Dấu hiệu trong TDD spec này | Check | Gate |
|-------|-------------|------------------------------|:-----:|------|
| AP-AI-001 | Unconstrained Generation | TC không tham chiếu ADR / UC / BR / Figma | ☐ | G-0 |
| AP-AI-002 | Green-from-Birth | Test PASS với stub (§5.1); test đồng thời PASS vì luồng chạy tuần tự; test ô đồng ý chỉ `contains("checked")` trên chuỗi đã escape | ☐ | G-2 ★ |
| AP-AI-003 | Implicit Decision | Test giả định quyết định không có ADR (vd. gửi mật khẩu tạm qua email, xoá cứng hồ sơ, cho SSO nhân viên, tick sẵn ô đồng ý khi đã đồng ý trước) | ☐ | G-1 |
| AP-AI-004 | Layer Violation | Test kiểm tra Servlet có logic nghiệp vụ, gọi DAO, hoặc mã hoá ở DAO | ☐ | G-4 |
| AP-AI-005 | Hallucinated Contract | Test import class không có ở spec §8 (vd. `ConsentService`, `UserDao`, `AuthServiceImpl.loginWithGoogle()`, `HealthProfileDao.deleteByGuest()`) | ☐ | G-3 |

**Kết quả review:**

- [ ] Không phát hiện anti-pattern → TDD spec approved
- [ ] Có anti-pattern → ghi vào bảng dưới, sửa trước khi implement

| AP | TC ID | Mô tả | Fix | Fixed? |
|----|-------|-------|-----|:------:|
| | | | | ☐ |

---

*End of GRANDHAVEN-M1-TDD-001 — Test Specification v1.0*
