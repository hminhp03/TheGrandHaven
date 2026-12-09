# TEST-DRIVEN DEVELOPMENT SPECIFICATION

# Module 6 — Housekeeping & Villa Operations

**Document ID:** `GRANDHAVEN-M6-TDD-001`
**Version:** `1.0`
**Date:** `2026-10-07`
**Status:** `Draft`
**Standard:** ISO/IEC/IEEE 29119-3:2021 — Test Documentation
**Author:** `Ngô Thị Bích Thảo — soạn thảo`
**Reviewed by:** `[ ] Pending — Team Lead G4`
**DPO Sign-off:** `[ ] Không bắt buộc` *(Module 6 không xử lý dữ liệu cá nhân nhạy cảm — `GRANDHAVEN-M6-IMP-001` §1)*
**Approved by:** `[ ] Pending`
**Classification:** `Internal`

**References:**

- `GRANDHAVEN-M6-IMP-001_Technical-Specification.md` — đặc tả kỹ thuật (cùng thư mục). Mọi "§" trong tài liệu này trỏ về file đó.
- `02-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md` §8 — UC26–UC30; §10 — BR-02, BR-07, BR-08, BR-09, BR-10
- `02-Requirement/Business_Rules.md` — Data BR #7, #9, #11–#16
- `02-Requirement/ISP392-HOS-04.md` — Module 6
- `03-Design/Screen Flow (1).drawio` — Staff Login → Housekeeper Dashboard → Cleaning Task · Record Minibar / Ammenity · Report Maintenance Issues · Record Laundry Service
- `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md` v2.1
- `00-Policy/PHASE-3_TDS.md` (§13 Kịch bản kiểm thử), `00-Policy/PHASE-4_Test-Spec.md` (khung tài liệu TDD)
- Quyết định **ADR-M6-001 (Amended 2026-10-25)**, thay yêu cầu D-HK (2026-10-07): housekeeper không nhập giá; Module 6 tự tra giá resort, sinh `folio_line_item` (`source_module = 'M6'`); Module 5 chỉ tổng hợp

> **Quy ước TDD:** viết test (`*Test.java`, `*IT.java`, `*E2E.java`) → chạy → xác nhận FAIL 🔴 → implement → PASS 🟢 → refactor 🔵.
> Không đánh dấu ✅ khi `ant test` chưa xanh. Dữ liệu test **SYNTHETIC** hoàn toàn.
> Template `00-Policy/PHASE-4_Test-Spec.md` viết cho TypeScript/Prisma; tài liệu này theo **nội dung** của template, đổi sang Java 17 / JUnit 5 / JDBC cho đúng stack dự án (giống `GRANDHAVEN-M3-TDD-001`).

---

## CHANGELOG

> **Policy 4.4 — Immutable History.**

| Ngày      | Người thực hiện       | Nội dung                                                                                                                                          |
| ---------- | ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-10-07 | `Ngô Thị Bích Thảo` | Khởi tạo — TDD spec cho Module 6 theo`GRANDHAVEN-M6-IMP-001`, đã gồm yêu cầu D-HK (housekeeper chỉ ghi số lượng, không tính tiền) |
| 2026-11-07 | `canh27 (Cảnh) cùng Claude` | Đồng bộ TDD theo code Module 6 (phương án C, ADR-M6-001 Amended): đổi kỳ vọng UC28 / UC30 từ "không giá, `Unbilled`, 0 dòng folio" sang "tự tính giá, `Billed`, 1 dòng `folio_line_item`"; thay TC-INT-013 (hợp đồng M5 `findUnbilled`/`markBilled`) bằng kiểm tra ghi folio; cập nhật mã lỗi UC28 (`M6-002` / `M6-010` / `M6-011`), kiểm tra kiến trúc, E2E, mutation. |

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

| Field                           | Value                                                                                                                                                                                                                                                                                                                                 |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Feature / Gap ID**      | `M6-ALL` (UC26–UC30, Night Audit Data BR #12)                                                                                                                                                                                                                                                                                      |
| **Module**                | Module 6 — Housekeeping & Villa Operations (Rooms Division — Housekeeping & Engineering)                                                                                                                                                                                                                                            |
| **Spec gốc**             | `GRANDHAVEN-M6-IMP-001`                                                                                                                                                                                                                                                                                                             |
| **Priority**              | 🔴 P0 (UC29 — BR-09; UC27 — EF27-1; ADR-M6-001 cho UC28 / UC30) · 🟠 P1 (UC26 — BR-08, nhận việc đồng thời; UC28, UC30 ghi nhận + tính tiền) · 🟡 P2 (Night Audit, sweeper, phòng spa)                                                                                                                                                |
| **Data Classification**   | `Internal`                                                                                                                                                                                                                                                                                                                          |
| **Compliance Scope**      | NĐ 356/2025 (tối thiểu hoá — không dữ liệu khách) · AHLA (checklist)                                                                                                                                                                                                                                                        |
| **Upstream Dependencies** | Module 1 (`SessionUser`, `RoleName`, `AuthFilter`, `CsrfFilter`, `AuditLogDao`, `BusinessException`, `DbContext`), Module 2 (`InventoryLockDao`, `VillaDao`, `BookingDao`, `RoomBookingDao`, tài khoản `SYSTEM`), Module 3 (`spa_session` — chỉ đọc), Module 5 (`folio.folio_status` — chỉ đọc) |
| **Downstream Consumers**  | Module 2 UC08 / UC09, Module 5 UC21 / UC22 / UC24 (đọc `folio_line_item`, `source_module = 'M6'`)                                                                                                                                                                                                                                                |

### 1.1 AI Generation Context (CASE 2.0)

| Field                          | Value                                                                |
| ------------------------------ | -------------------------------------------------------------------- |
| **AI Assisted?**         | `Yes`                                                              |
| **Constraint Source**    | `GRANDHAVEN-M6-IMP-001` §17.2, `ADR-001 §AI Prompt Constraint` |
| **Constraints Injected** | C1–C9 (§17.1 của spec)                                            |
| **Model**                | Claude (claude-opus-5-5)                                             |
| **Trust Level**          | `T2 → T3 (pending Red Gate)`                                      |

---

## 2. Logic Issues Resolved

> Test encode **hành vi đã sửa**. Chi tiết đầy đủ ở §0.3 của spec.

| #        | Spec gốc                                                                         | Thực tế / quyết định                                           | Fix áp dụng trong test                                                                                                                                                                                                                                                       |
| -------- | --------------------------------------------------------------------------------- | ------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| L1, ADR-M6-001 | UC28 / UC30: hệ thống tính `số lượng × đơn giá`, đẩy phí vào folio | **Đúng theo code (phương án C):** Module 6 tự tra `ancillary_item.unit_price` / `laundry_pricing`, sinh `folio_line_item`; Module 5 chỉ tổng hợp | TC-UNIT-016, TC-INT-006, TC-INT-009 kỳ vọng `unit_price` / `total_charge` = giá resort, `billing_status = 'Billed'`, `folio_line_item_id` ≠ NULL, đúng **1** dòng `folio_line_item` mới / lần gửi, `folio.balance_due` tăng đúng tổng |
| L2, L3   | `VILLA.Physical_Status` = Available                                             | Hai cột; Module 6 chỉ`Dirty → Clean`                           | TC-INT-005 kỳ vọng`front_desk_status` **không đổi** khi hoàn tất                                                                                                                                                                                                |
| L4       | HIGH "within 2 hours"                                                             | Không có giờ đến                                               | TC-UNIT-001 dòng 5; TC-INT-002 ca G-14b (V-113)                                                                                                                                                                                                                               |
| L5       | Villa có khách không thuộc nhóm nào                                         | `Occupied + Dirty` = LOW; `Departure` = chờ                    | TC-UNIT-001 dòng 4, 7                                                                                                                                                                                                                                                         |
| L7       | Task tạo từ nhiều nguồn                                                       | Task tạo khi nhận việc;`Pending` có sẵn được nhận lại   | TC-UNIT-009 kịch bản 3; TC-INT-001                                                                                                                                                                                                                                           |
| L9       | EF27-1 "pending maintenance issue"                                                | Báo cáo mở =`status <> 'Resolved'`                             | TC-UNIT-011, TC-INT-003                                                                                                                                                                                                                                                        |
| L10      | Severity → ?                                                                     | Critical/Major → OOO, Minor → OOS                                 | TC-UNIT-003                                                                                                                                                                                                                                                                    |
| L11      | Khoá ngay cả khi có khách                                                     | Khoá hoãn                                                         | TC-UNIT-004, TC-UNIT-013 kịch bản 3, TC-INT-007                                                                                                                                                                                                                              |
| L12      | AF29-1 "Needs Cleaning"                                                           | Về`Expected Arrival` / `Vacant` + `Dirty` + task `Pending` | TC-UNIT-014, TC-INT-008                                                                                                                                                                                                                                                        |
| L15      | Ghi sau checkout                                                                  | Chỉ khi`Checked-In`, folio `Open`                              | TC-UNIT-015, TC-INT-010                                                                                                                                                                                                                                                        |
| L17      | `unit_price NOT NULL`                                                           | DEP-M6-1 / DEP-M6-5; `ancillary_item.unit_price` mặc định `0.00` khi seed (GAP-M6-09) | TC-INT-006 kỳ vọng giá bản ghi = giá danh mục; TC-INT-012 |
| L21      | Night Audit không có chủ                                                       | `NightAuditJob` idempotent                                        | TC-UNIT-018, TC-INT-011                                                                                                                                                                                                                                                        |
| L22      | Lễ tân "báo hỏng" (chú thích M1)                                            | Lễ tân chỉ xem                                                   | TC-UNIT-010 kịch bản 6, TC-E2E-003                                                                                                                                                                                                                                           |

---

## 3. Test Design Specification

### TDS-01 — Scope

```
Module 6 — cac tang duoc kiem thu:
├── Pure logic (khong DB, khong mock)          CleaningPriorityCalculator, MaintenanceImpactPolicy, MaintenanceLockPolicy,
│                                               ConsumptionLineValidator, CleaningChecklist, cac enum, MoneyParameterGuard,
│                                               HousekeepingPolicy
├── Service (Mockito mock DAO, Clock co dinh)   HousekeepingServiceImpl, MaintenanceServiceImpl, ConsumptionServiceImpl,
│                                               NightAuditJob, MaintenanceLockSweeper, HousekeepingTx
├── Kien truc (reflection + quet ma nguon)      DTO / Model / Servlet / Service cua Module 6 — ADR-M6-001, ADR-M6-007, L23
├── DAO (SQL Server TheGrandHaven_Test)         CleaningTaskDaoImpl, MaintenanceReportDaoImpl, MinibarConsumptionDaoImpl,
│                                               LaundryRequestDaoImpl, AncillaryItemDaoImpl, LaundryPricingDaoImpl
├── Integration (Service + DAO that + DB)       khoa dong thoi, CAS, khoa hoan, idempotency, job, migration
└── E2E / Security (HTTP vao Tomcat test)       Screen Flow, phan quyen, IDOR, XSS, SQLi, khong co o nhap gia tren HTML
```

**Công cụ:** JUnit 5.10, Mockito 5, `java.time.Clock.fixed()`, `CountDownLatch` + `ExecutorService` cho test đồng thời, JDBC tới `TheGrandHaven_Test`, `java.net.http.HttpClient` (JDK 17) cho E2E, `java.lang.reflect` + `java.nio.file.Files.walk` cho test kiến trúc. Thư mục test NetBeans: `05-Development/TheGrandHeaven/test/` *(tên thư mục project hiện là `TheGrandHeaven`)*.

### TDS-02 — Test Basis

| Source                                                | Items Derived                                                                                     |
| ----------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| UC26 (bước 1–5, AF26-1), BR-08                     | Bảng ưu tiên §6.6.1, sắp xếp, lọc + đếm HIGH bị ẩn, nhận việc, chống nhận trùng   |
| UC27 (bước 1–6, EF27-1)                            | Checklist theo loại việc, chặn khi còn báo cáo mở,`Dirty → Clean`, `readyForCheckIn`  |
| UC28 (bước 1–6, AF28-1), BR-02, BR-07, BR-10, ADR-M6-001 | Chỉ nhập số lượng, hệ thống tự tính tiền, phòng`Checked-In`, folio `Open`, chống gửi trùng |
| UC29 (bước 1–6, AF29-1), BR-09, Data BR#14         | Severity → impact, bảng khoá §6.6.2, khoá hoãn, Maintenance Queue, resolve                  |
| UC30 (bước 1–6)                                    | Loại đồ, dịch vụ, tốc độ,`item_count`, mã phiếu, `Processing → Delivered`          |
| Data BR#11, #12, #13, #15, #16                        | Night Audit; đọc kết quả checkout / job buổi sáng của module khác                         |
| ADR-M6-001…007                                       | Ranh giới tiền, CAS, khoá, idempotency,`Clock`, tối thiểu hoá dữ liệu                   |
| §10 Error codes                                      | `M6-001`…`M6-017`                                                                            |
| §16 Auth matrix                                      | Lễ tân chỉ xem, người giữ task, Manager                                                     |

### TDS-03 — Test Conditions and Coverage Items

| Condition ID | Điều kiện                                                                                                                     | Coverage Item                                               | Test Cases                                                                |
| ------------ | -------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------- | ------------------------------------------------------------------------- |
| TC-COND-001  | Mỗi tổ hợp trạng thái villa vào đúng lane / priority / claimable                                                         | `CleaningPriorityCalculator.classify()`                   | TC-UNIT-001, TC-INT-002                                                   |
| TC-COND-002  | Dashboard sắp đúng thứ tự, lọc giữ ranking, đếm HIGH bị ẩn                                                            | `ORDER`, `getDashboard()`                               | TC-UNIT-002, TC-UNIT-009                                                  |
| TC-COND-003  | Không bao giờ có 2 task mở cùng villa / phòng spa, kể cả đồng thời                                                    | `startTask()`, Q-LOCK-VILLA, `UX_cleaning_open_*`       | TC-UNIT-009, TC-UNIT-010, TC-INT-001                                      |
| TC-COND-004  | Hoàn tất chỉ khi checklist đủ, không còn báo cáo mở, đúng người giữ; chỉ đổi housekeeping                      | `completeTask()`, `CleaningChecklist`                   | TC-UNIT-006, TC-UNIT-011, TC-UNIT-012, TC-INT-003, TC-INT-005             |
| TC-COND-005  | Severity → impact; quyết định khoá đúng bảng §6.6.2                                                                     | `MaintenanceImpactPolicy`, `MaintenanceLockPolicy`      | TC-UNIT-003, TC-UNIT-004                                                  |
| TC-COND-006  | Báo hỏng khoá ngay / nâng mức / hoãn; resolve mở khoá đúng đích, hạ mức, tạo task`Pending`                      | `reportIssue()`, `resolve()`                            | TC-UNIT-013, TC-UNIT-014, TC-INT-008                                      |
| TC-COND-007  | Khoá hoãn được áp sau khi villa về`Vacant`; sweeper không mở khoá                                                    | `MaintenanceLockSweeper`                                  | TC-UNIT-019, TC-INT-007                                                   |
| TC-COND-008  | **ADR-M6-001:** Housekeeper không nhập được giá; tham số giá bị từ chối; giá lấy từ DB; bản ghi `Billed` có giá và dòng folio | DTO, JSP, `MoneyParameterGuard`, Q-MB-INS, Q-LR-INS, Q-FLI-INS | TC-UNIT-008, TC-UNIT-016, TC-UNIT-017, TC-INT-006, TC-INT-009, TC-E2E-006 |
| TC-COND-009  | Ghi tiêu thụ chỉ cho phòng`Checked-In`, folio `Open` (kiểm tra dưới khoá)                                            | `recordMinibar()`, `recordLaundry()`                    | TC-UNIT-015, TC-INT-010                                                   |
| TC-COND-010  | Gửi lặp không tạo bản ghi mới                                                                                              | `submissionId`, Q-LOCK-RB, PRG                            | TC-UNIT-015, TC-INT-006, TC-E2E-008                                       |
| TC-COND-011  | Giặt ủi:`item_count = Σ`, mã phiếu, deliver CAS                                                                           | `recordLaundry()`, `markLaundryDelivered()`             | TC-UNIT-007, TC-UNIT-016, TC-INT-009                                      |
| TC-COND-012  | Night Audit idempotent, chỉ`Occupied + Clean`                                                                                 | `NightAuditJob`                                           | TC-UNIT-018, TC-INT-011                                                   |
| TC-COND-013  | Ghi folio: 1 dòng `folio_line_item` (`source_module = 'M6'`), cộng `balance_due` / `total_minibar` / `total_laundry`, rollback khi lỗi | `FolioLineItemDao.insert`, `updateFolioTotals` | TC-INT-013 |
| TC-COND-014  | Không lộ dữ liệu khách; không join bảng cấm                                                                              | DTO, SQL, HTML                                              | TC-UNIT-017, TC-E2E-005                                                   |
| TC-COND-015  | Phân quyền URL + tầng 2, IDOR, CSRF, SQLi, XSS                                                                                | `AuthFilter`, `StaffWriteGuard`, JSP                    | TC-UNIT-010, TC-E2E-002, TC-E2E-003, TC-E2E-004                           |
| TC-COND-016  | Migration đúng và gỡ được; tính năng tự tắt khi thiếu schema                                                         | M6-MIG-001, rollback,`SchemaCapabilityProbe`              | TC-UNIT-015 kịch bản 4, TC-INT-012                                      |
| TC-COND-017  | Ánh xạ lỗi SQL → mã M6                                                                                                      | `HousekeepingTx`                                          | TC-UNIT-020                                                               |
| TC-COND-018  | Luồng UI hoàn chỉnh theo Screen Flow; villa khoá không gán được ở M2                                                   | Servlet + JSP                                               | TC-E2E-001, TC-E2E-007                                                    |

### TDS-04 — Test Techniques

| Technique (ISO 29119-4)     | Áp dụng                                                                                                                                                                                                  | Lý do                                        |
| --------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------- |
| Decision Table              | `classify()` (front desk 6 × housekeeping 2 × khách đến 2 × báo cáo mở 2 × task 3); `MaintenanceLockPolicy` (front desk 6 × impact 3 × khách 2)                                           | Hai bảng quyết định là lõi BR-08, BR-09 |
| State Transition Testing    | `CleaningTaskStatus` (3 trạng thái + mới), `MaintenanceStatus` (3), `LaundryStatus` (2), `BillingStatus` (3)                                                                                    | Bảng hợp lệ / không hợp lệ đầy đủ   |
| Equivalence Partitioning    | Role (6); loại việc (4); loại mặt hàng MINIBAR / AMENITY; loại dịch vụ giặt (3) × tốc độ (2)                                                                                                  | Mỗi lớp đi một nhánh                     |
| Boundary Value Analysis     | Số lượng 0 / 1 / 50 / 51; tổng giặt 200 / 201; mô tả 9 / 10 / 2000 / 2001 ký tự; thiết bị 1 / 2 / 150 / 151; ghi chú 500 / 501; 30 / 31 dòng minibar;`lockSweepMinutes` (4′59″ / 5′00″) | Lỗi`<` / `<=`                            |
| Concurrency                 | 10 luồng cùng nhận một villa; báo hỏng ∥ hoàn tất; 5 lần gửi cùng`submissionId`; 2 luồng deliver cùng phiếu                                                                               | ADR-M6-002, ADR-M6-005, I4                    |
| Error Guessing              | Gửi`price`, `unitPrice`, `amount`; đoán `taskId` của người khác; `villaId=1 OR 1=1`; `<script>` trong mô tả; F5 sau POST; lễ tân `POST`                                           | Vector thực tế, ADR-M6-001                      |
| Static / Architecture check | Reflection trên DTO / Model; quét import                                                                                                                                                                 | ADR-M6-001, ADR-M6-007, ADR-001#1             |

### TDS-05 — Test Data Requirements (SYNTHETIC)

| Fixture ID | Type                                 | Value                                                                                                                                                                                      | Mục đích                                                                                          |
| ---------- | ------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------- |
| `FX-001` | DB seed tài khoản                  | Bảng FX-001                                                                                                                                                                               | Housekeeper, lễ tân, quản lý, vai trò khác,`SYSTEM`, khách (chỉ để kiểm tra không lộ) |
| `FX-002` | DB seed villa                        | Bảng FX-002                                                                                                                                                                               | Đủ mọi dòng của bảng §6.6.1                                                                   |
| `FX-003` | DB seed lưu trú / folio            | Bảng FX-003                                                                                                                                                                               | Khách đến hôm nay, G-14b, phòng`Checked-In`, folio `Open` / `Finalized` / không có      |
| `FX-004` | DB seed bảo trì                    | Bảng FX-004                                                                                                                                                                               | Báo cáo mở OOO / OOS / đã`Resolved`                                                           |
| `FX-005` | DB seed phòng spa*(sau DEP-M6-2)* | Bảng FX-005                                                                                                                                                                               | Q-DASH-SPA                                                                                           |
| `FX-006` | `Clock`                            | `CLOCK_BASE = Clock.fixed(Instant.parse("2026-10-21T03:30:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"))` = **21/10/2026 10:30** giờ VN. Night Audit dùng `clockAt("2026-10-22T00:00")` | Thời gian cố định                                                                                |
| `FX-007` | Cấu hình                           | `HousekeepingPolicy.defaults()` = refresh 60, lock timeout 5000, sweep 5, night 00:00, estimate 45/20/60/15, minibar 30 dòng × 50, laundry 200 / 100                                   |                                                                                                      |
| `FX-008` | `HousekeepingCapabilities`         | `ALL_ON = (true, true, true)`; `LEGACY = (false, false, false)` (schema gốc `resort.sql`)                                                                                           | Bật / tắt tính năng                                                                              |
| `FX-009` | Danh mục`ancillary_item`          | 4 dòng seed của M6-MIG-001 +`MB-OLD-SODA` (`MINIBAR`, `is_active = 0`)                                                                                                             | UC28                                                                                                 |

**FX-001 — tài khoản** *(id ≥ 51 để không đụng seed 1–5 của `resort.sql`)*

| account_id | Tên                         | `account_type` | Role (DB)           | `is_active` | Ghi chú                                                                                                |
| ---------- | ---------------------------- | ---------------- | ------------------- | ------------- | ------------------------------------------------------------------------------------------------------- |
| 51         | Elena Vo (**H1**)      | Staff            | Housekeeper         | 1             | Người thao tác chính                                                                                |
| 52         | Hoa Nguyen (**H2**)    | Staff            | Housekeeper         | 1             | Tranh việc với H1                                                                                     |
| 61         | Rita Reception (**R**) | Staff            | Receptionist        | 1             | Chỉ xem                                                                                                |
| 71         | Max Manager (**MGR**)  | Staff            | Admin (`MANAGER`) | 1             | Toàn quyền Module 6                                                                                   |
| 81         | Tom Therapist                | Staff            | Spa Therapist       | 1             | Bị chặn 403                                                                                           |
| 91         | Ana Chef                     | Staff            | Chef                | 1             | Bị chặn 403                                                                                           |
| 99         | SYSTEM                       | Staff            | *(không có)*    | 0             | `system@thegrandhaven.local` (DEP-M6-6)                                                               |
| 101        | Peter Booker                 | Guest            | Guest               | 1             | Khách RB-63 — tên**không được** xuất hiện ở Module 6; email `peter.booker@guest.test` |
| 102        | Quinn Arrival                | Guest            | Guest               | 1             | Khách đến hôm nay (V-112)                                                                           |

**FX-002 — villa** (`villa_category` 11 `Garden Pool Villa`, 12 `Ocean Suite`)

| villa_id | Số   | Loại | `front_desk_status` | `housekeeping_status` | Kỳ vọng dashboard (21/10 10:30)                                                                                                   |
| -------- | ----- | ----- | --------------------- | ----------------------- | ----------------------------------------------------------------------------------------------------------------------------------- |
| 12       | V-112 | 11    | Vacant                | Dirty                   | **HIGH**, nhận được (khách đến hôm nay RB-71)                                                                         |
| 13       | V-113 | 11    | Vacant                | Dirty                   | **HIGH** (G-14b: RB-72 trả phòng 08:10 hôm nay; RB-73 khách đến hôm nay; job 05:00 lúc đó villa còn `Departure`) |
| 14       | V-114 | 12    | Occupied              | Dirty                   | **LOW** — stayover; RB-63 `Checked-In`, folio F-63 `Open` (đích UC28 / UC30)                                           |
| 15       | V-115 | 11    | Vacant                | Dirty                   | **MEDIUM** — trả phòng 20/10 11:00 (chờ lâu nhất)                                                                       |
| 16       | V-116 | 12    | Vacant                | Dirty                   | **MEDIUM** — trả phòng 21/10 09:30 (sau V-115)                                                                             |
| 17       | V-117 | 12    | Departure             | Dirty                   | `WAITING_CHECKOUT` (HIGH vì RB-75 đến hôm nay); RB-64 `Checked-In`, folio F-64 **`Finalized`**                      |
| 18       | V-118 | 11    | Out of Order          | Dirty                   | `LOCKED` (#70 OOO mở)                                                                                                            |
| 19       | V-119 | 11    | Vacant                | Clean                   | *Không hiện* (đích `M6-017`)                                                                                                |
| 20       | V-120 | 12    | Occupied              | Clean                   | *Không hiện*; RB-65 `Checked-In`, **không có** folio (UC28 vẫn ghi được); đích Night Audit                      |
| 21       | V-121 | 11    | Expected Arrival      | Clean                   | *Không hiện*; khách đến hôm nay RB-76 (đích UC29 → `LOCK_OOO` + `arrivalAffected`)                                   |
| 22       | V-122 | 12    | Out of Service        | Dirty                   | `LOCKED` (#72 OOS mở) — đích nâng mức / hạ mức                                                                            |

**FX-003 — lưu trú / folio**

| Đối tượng        | Dữ liệu                                                                                    |
| -------------------- | -------------------------------------------------------------------------------------------- |
| B-201 / RB-71        | Quinn (102), villa 12,`Confirmed`, `check_in_date = 2026-10-21`, RB `Reserved`         |
| B-202 / RB-72        | Peter (101), villa 13, 18→21/10, RB`Checked-Out`, `check_out_actual = 2026-10-21 08:10` |
| B-203 / RB-73        | khách synthetic, villa 13,`Confirmed`, `check_in_date = 2026-10-21`, RB `Reserved`    |
| B-204 / RB-63 / F-63 | Peter (101), villa 14, 18→22/10, RB`Checked-In`, folio `Open`                           |
| B-205 / RB-64 / F-64 | villa 17, 17→21/10, RB`Checked-In`, folio **`Finalized`**                         |
| B-206 / RB-75        | villa 17,`Confirmed`, `check_in_date = 2026-10-21`, RB `Reserved`                      |
| B-207 / RB-65        | villa 20, 19→24/10, RB`Checked-In`, **không** có folio                            |
| B-208 / RB-76        | villa 21,`Confirmed`, `check_in_date = 2026-10-21`, RB `Reserved`                      |
| RB-66, RB-67         | villa 15`Checked-Out` 2026-10-20 11:00; villa 16 `Checked-Out` 2026-10-21 09:30          |

**FX-004 — `maintenance_report`**

| report_id | villa | severity | impact | status      | Ghi chú                                   |
| --------- | ----- | -------- | ------ | ----------- | ------------------------------------------ |
| 70        | 18    | Critical | OOO    | Reported    | Mở — V-118`LOCKED`                     |
| 71        | 18    | Major    | OOO    | Resolved    | `resolved_at` 2026-10-15 — không tính |
| 72        | 22    | Minor    | OOS    | In Progress | Mở — V-122`Out of Service`             |

**FX-005 — phòng spa** *(chỉ khi `spaRoomsEnabled`)*: `treatment_room` 31 `Stillwater 1` (Massage, Available), 32 `Garden Room` (Facial, Available), 33 `Stillwater 3` (Massage, **Maintenance**). `spa_session` hôm nay: phòng 31 `Completed` 09:00–10:00, phòng 31 `Scheduled` 13:00–14:00, phòng 32 `Scheduled` 15:00–16:00, phòng 33 `Completed` 08:00–09:00. `cleaning_task` phòng 31 `Completed` lúc 08:55. → Kỳ vọng: **chỉ** phòng 31 hiện ở LOW, "phiên kế tiếp 13:00".

**Script seed** (tạo khi implement, nằm trong mã nguồn test): `test/resources/m6_fixture.sql` — tạo FX-001…FX-005 bằng `SET IDENTITY_INSERT … ON`, chạy trên `TheGrandHaven_Test` **đã áp** `M6-MIG-001` và `M2-MIG-001`. Bản `test/resources/m6_fixture_legacy.sql` (không có cột / bảng của migration) cho các test chạy với `LEGACY`. Mỗi test integration chạy trong transaction và **rollback** ở `@AfterEach`, trừ test đồng thời (nhiều connection) — các test này xoá dữ liệu theo id đã ghi nhận ở `@AfterEach`.

---

## 4. Test Case Specification

> **TC ID:** `M6-TC-<loại>-<NNN>` viết tắt `TC-UNIT-NNN`, `TC-INT-NNN`, `TC-E2E-NNN` cho khớp spec §13.
> **Status:** 🔴 Not written / 🟡 Written-failing / 🟢 Passing

### Props Isolation Boilerplate (CASE 2.0 — BẮT BUỘC)

> Mỗi test tạo instance mới qua factory. Không có biến dùng chung bị sửa giữa các test (chống AP-AI-002 Green-from-Birth).

```java
package com.grandhaven.service.impl;

import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.SessionUser;
import com.grandhaven.dto.response.VillaCleaningRow;
import com.grandhaven.util.HousekeepingCapabilities;
import com.grandhaven.util.HousekeepingPolicy;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Factory du lieu SYNTHETIC — dong bo voi FX-001…FX-009. Moi lan goi tra object MOI. */
final class M6Fixtures {
    private M6Fixtures() {}

    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    static final LocalDate D21 = LocalDate.of(2026, 10, 21);

    /** FX-006: 21/10/2026 10:30 gio VN. */
    static Clock clockBase() { return Clock.fixed(Instant.parse("2026-10-21T03:30:00Z"), VN); }

    static Clock clockAt(String isoLocal) {                       // vd "2026-10-22T00:00"
        return Clock.fixed(LocalDateTime.parse(isoLocal).atZone(VN).toInstant(), VN);
    }

    static HousekeepingPolicy policy() { return HousekeepingPolicy.defaults(); }          // FX-007
    static HousekeepingCapabilities allOn()  { return new HousekeepingCapabilities(true, true, true); }   // FX-008
    static HousekeepingCapabilities legacy() { return new HousekeepingCapabilities(false, false, false); }

    static SessionUser h1()  { return SessionUser.staff(51, "Elena Vo", RoleName.HOUSEKEEPER); }
    static SessionUser h2()  { return SessionUser.staff(52, "Hoa Nguyen", RoleName.HOUSEKEEPER); }
    static SessionUser rec() { return SessionUser.staff(61, "Rita Reception", RoleName.RECEPTIONIST); }
    static SessionUser mgr() { return SessionUser.staff(71, "Max Manager", RoleName.MANAGER); }

    /** Mot dong Q-DASH-VILLA. Tham so null = khong co. */
    static VillaCleaningRow villa(int id, String number, String frontDesk, String housekeeping,
                                  boolean arrivalToday, LocalDateTime lastCheckOut,
                                  Integer taskId, String taskStatus, String taskType, Integer assigneeId,
                                  int openReports, Integer maxImpactRank) {
        return new VillaCleaningRow(id, number, 11, "Garden Pool Villa", frontDesk, housekeeping,
                arrivalToday, lastCheckOut, taskId, taskStatus, taskType, assigneeId,
                assigneeId == null ? null : (assigneeId == 51 ? "Elena Vo" : "Hoa Nguyen"),
                null, openReports == 0 ? null : 70, openReports, maxImpactRank);
    }

    static VillaCleaningRow vacantDirty(int id, boolean arrivalToday) {
        return villa(id, "V-" + (100 + id), "Vacant", "Dirty", arrivalToday, null, null, null, null, null, 0, null);
    }

    static LocalDateTime at(String isoLocal) { return LocalDateTime.parse(isoLocal); }
}
```

> `SessionUser.staff(...)` là factory **chỉ có trong `test/`** (`SessionUserTestSupport`) — Module 1 không cần thêm method production. `VillaCleaningRow` là record (§8.3); nếu nhóm dùng POJO, factory đổi sang setter — chữ ký test không đổi.

---

### UNIT TESTS

### TC-UNIT-001 — Bảng ưu tiên `classify()` (§6.6.1)

**Severity:** `CRITICAL` · **Feature Under Test:** `CleaningPriorityCalculator.classify()`
**Test File:** `test/com/grandhaven/service/impl/CleaningPriorityCalculatorTest.java`
**TDD Phase:** 🔴 RED · **Condition Ref:** TC-COND-001
**Oracle Source:** UC26 bước 3, BR-08, L4, L5, ADR-M6-002

| #  | Dữ liệu dòng (người xem = 51)                                         | Kỳ vọng lane       | priority           | claimable | `blockedCode` | taskType                         |
| -- | -------------------------------------------------------------------------- | -------------------- | ------------------ | --------- | --------------- | -------------------------------- |
| 1  | Vacant/Dirty, task 901`In Progress` của **51**                    | `MY_TASKS`         | priority của task | —        | —              | theo task                        |
| 2  | Out of Order/Dirty, 1 báo cáo mở rank 2                                 | `LOCKED`           | `null`           | `false` | `M6-005`      | —                               |
| 2b | Vacant/Dirty,**có** báo cáo mở (khoá hoãn chưa áp)           | `LOCKED`           | `null`           | `false` | `M6-005`      | —                               |
| 3  | Vacant/Dirty, khách đến hôm nay, task`In Progress` của **52** | `QUEUE`            | HIGH               | `false` | `M6-004`      | theo task                        |
| 4  | Departure/Dirty, khách đến hôm nay                                     | `WAITING_CHECKOUT` | HIGH               | `false` | `M6-007`      | DEPARTURE_CLEAN                  |
| 4b | Departure/Dirty, không khách đến                                       | `WAITING_CHECKOUT` | MEDIUM             | `false` | `M6-007`      | DEPARTURE_CLEAN                  |
| 5  | Vacant/Dirty, khách đến hôm nay                                        | `QUEUE`            | **HIGH**     | `true`  | —              | DEPARTURE_CLEAN                  |
| 5b | Expected Arrival/Dirty                                                     | `QUEUE`            | **HIGH**     | `true`  | —              | DEPARTURE_CLEAN                  |
| 6  | Vacant/Dirty, không khách đến                                          | `QUEUE`            | **MEDIUM**   | `true`  | —              | DEPARTURE_CLEAN                  |
| 6b | Vacant/Dirty, task`Pending` loại `Post-Maintenance Clean`             | `QUEUE`            | MEDIUM             | `true`  | —              | **POST_MAINTENANCE_CLEAN** |
| 7  | Occupied/Dirty                                                             | `QUEUE`            | **LOW**      | `true`  | —              | STAYOVER_SERVICE                 |
| 9  | Vacant/Clean, task`Pending`                                              | *ẩn* (`null`)   | —                 | —        | —              | —                               |

```java
@Test
void vacantDirtyWithArrivalTodayIsHighAndClaimable() {
    DashboardItem item = new CleaningPriorityCalculator(M6Fixtures.policy())
            .classify(M6Fixtures.vacantDirty(12, true), 51);
    assertEquals(DashboardLane.QUEUE, item.lane());
    assertEquals(CleaningPriority.HIGH, item.priority());                         // Oracle: UC26 buoc 3, BR-08
    assertTrue(item.claimable());
    assertEquals(45, item.estimateMinutes());                                     // Oracle: §6.6.1, FX-007
}

@Test
void openReportLocksEvenWhenFrontDeskNotYetLocked() {                             // dong 2b — L11
    VillaCleaningRow row = M6Fixtures.villa(15, "V-115", "Vacant", "Dirty", false, null,
            null, null, null, null, 1, 1);
    DashboardItem item = new CleaningPriorityCalculator(M6Fixtures.policy()).classify(row, 51);
    assertEquals(DashboardLane.LOCKED, item.lane());                              // Oracle: BR-09, EF27-1
    assertFalse(item.claimable());
    assertEquals("M6-005", item.blockedCode());
}
```

**FAIL — dấu hiệu lỗi:** dòng 2b ra `QUEUE` (chỉ xét front desk); dòng 7 ra `MEDIUM`; dòng 4 `claimable = true`.

---

### TC-UNIT-002 — Thứ tự dashboard `ORDER`

**Severity:** `HIGH` · **Feature:** `CleaningPriorityCalculator.ORDER` · **Condition:** TC-COND-002 · **Oracle:** UC26 bước 3–4, §6.6.1

**Input:** 9 item của FX-002 (V-112…V-118, V-122) + 1 task của H1, xáo trộn ngẫu nhiên (seed cố định `new Random(6)`).
**Expected thứ tự:** `MY_TASKS` → HIGH (V-112 trước V-113? — cả hai nhận được; `last_check_out_at`: V-113 = 08:10, V-112 = `null` → **V-113, V-112**) → MEDIUM (**V-115** 20/10 11:00, **V-116** 21/10 09:30) → LOW (V-114) → `WAITING_CHECKOUT` (V-117) → `LOCKED` (V-118, V-122 theo số villa).

**FAIL nếu:** `null` đứng trước; MEDIUM sắp theo số villa thay vì giờ trả phòng; `LOCKED` lẫn vào `QUEUE`.

---

### TC-UNIT-003 — `MaintenanceImpactPolicy.impactOf()`

**Severity:** `HIGH` · **Condition:** TC-COND-005 · **Oracle:** Data BR #14, L10

```java
@ParameterizedTest
@CsvSource({"CRITICAL,OOO", "MAJOR,OOO", "MINOR,OOS"})
void severityMapsToImpact(MaintenanceSeverity severity, ImpactLevel expected) {
    assertEquals(expected, MaintenanceImpactPolicy.impactOf(severity));            // Oracle: Data BR #14, ADR-M6-004
}

@Test
void nullSeverityIsRejected() {
    assertThrows(NullPointerException.class, () -> MaintenanceImpactPolicy.impactOf(null));
}
```

Thêm: không giá trị nào trả `ImpactLevel.NONE` (lặp `MaintenanceSeverity.values()`).

---

### TC-UNIT-004 — `MaintenanceLockPolicy` (§6.6.2) và bảng chuyển tiếp ADR-M6-003

**Severity:** `CRITICAL` · **Feature:** `MaintenanceLockPolicy.decide()`, `.targetOf()` · **Condition:** TC-COND-005 · **Oracle:** BR-09, Data BR #14, L11, ADR-M6-003

| #  | current          | maxOpen  | guestCheckedIn        | Kỳ vọng`decide`                     | `targetOf(action, arrivalToday)`                              |
| -- | ---------------- | -------- | --------------------- | --------------------------------------- | --------------------------------------------------------------- |
| 1  | VACANT           | OOO      | false                 | `LOCK_OOO`                            | `OUT_OF_ORDER`                                                |
| 2  | EXPECTED_ARRIVAL | OOS      | false                 | `LOCK_OOS`                            | `OUT_OF_SERVICE`                                              |
| 3  | OUT_OF_SERVICE   | OOO      | false                 | `ESCALATE_TO_OOO`                     | `OUT_OF_ORDER`                                                |
| 4  | OUT_OF_ORDER     | OOO      | false                 | `NO_CHANGE`                           | —                                                              |
| 5  | OUT_OF_SERVICE   | OOS      | false                 | `NO_CHANGE`                           | —                                                              |
| 6  | OCCUPIED         | OOO      | true                  | `DEFER_GUEST_IN_VILLA`                | —                                                              |
| 7  | DEPARTURE        | OOS      | true                  | `DEFER_GUEST_IN_VILLA`                | —                                                              |
| 8  | VACANT           | `null` | false                 | `NO_CHANGE`                           | —                                                              |
| 9  | OUT_OF_ORDER     | OOS      | false                 | `DOWNGRADE_TO_OOS` *(resolve mode)* | `OUT_OF_SERVICE`                                              |
| 10 | OUT_OF_ORDER     | `null` | false                 | `UNLOCK` *(resolve mode)*           | `EXPECTED_ARRIVAL` nếu arrivalToday, ngược lại `VACANT` |
| 11 | OUT_OF_SERVICE   | `null` | false                 | `UNLOCK` *(resolve mode)*           | như dòng 10                                                   |
| 12 | OUT_OF_ORDER     | OOS      | false*(sweep mode)* | `NO_CHANGE`                           | — (sweeper không hạ mức)                                    |

> `decide()` có tham số thứ tư `PolicyMode mode` (`REPORT_OR_SWEEP` / `RESOLVE`): chỉ `RESOLVE` được trả `DOWNGRADE_TO_OOS`, `UNLOCK`. Nếu nhóm thích hai method riêng (`decideOnReport`, `decideOnResolve`) thì đổi chữ ký ở §8 trước (ghi CHANGELOG) — bảng kỳ vọng không đổi.

**Kiểm tra bổ sung:** với mọi `current ∈ {OCCUPIED, DEPARTURE}` và mọi `maxOpen`, `decide` **không bao giờ** trả hành động đổi front desk (lặp toàn bộ tổ hợp).

**FAIL — dấu hiệu lỗi:** dòng 6 trả `LOCK_OOO` (đè trạng thái có khách); dòng 12 trả `DOWNGRADE_TO_OOS`.

---

### TC-UNIT-005 — Enum trạng thái và chuyển đổi chuỗi DB

**Severity:** `MEDIUM` · **Condition:** TC-COND-016 (một phần) · **Oracle:** Coding-Convention §6.6, §6.7 spec

- `CleaningTaskStatus.fromDbValue("In Progress") == IN_PROGRESS`; `fromDbValue("IN_PROGRESS")` → `IllegalArgumentException` (không dùng `valueOf`); `toDbValue()` của mọi hằng khớp chuỗi trong §5.2.3.
- `canTransitionTo` đủ 9 cặp của bảng §6.7.1 (3 ✅, 6 ❌).
- `MaintenanceStatus.isOpen()`: `REPORTED`, `IN_PROGRESS` → true; `RESOLVED` → false.
- `LaundryServiceType.fromDbValue("Wash & Fold") == WASH_AND_FOLD`; `ImpactLevel.fromRank(null) == null`, `fromRank(2) == OOO`.
- `BillingStatus` có đúng 3 hằng; Module 6 chỉ tham chiếu `UNBILLED` (kiểm ở TC-UNIT-017).

---

### TC-UNIT-006 — `CleaningChecklist`

**Severity:** `HIGH` · **Condition:** TC-COND-004 · **Oracle:** UC27 bước 2, L8, bảng §8.3

| # | Loại việc      | Tick                                     | Kỳ vọng`missing()`                                     |
| - | ---------------- | ---------------------------------------- | ---------------------------------------------------------- |
| 1 | DEPARTURE_CLEAN  | đủ 7 mục                              | `[]`                                                     |
| 2 | DEPARTURE_CLEAN  | thiếu`MINIBAR_CHECKED`                | `[MINIBAR_CHECKED]`                                      |
| 3 | STAYOVER_SERVICE | 6 mục (không có`EQUIPMENT_CHECKED`) | `[]`                                                     |
| 4 | SPA_ROOM_RESET   | thiếu`TREATMENT_BED_SANITIZED`        | `[TREATMENT_BED_SANITIZED]`                              |
| 5 | DEPARTURE_CLEAN  | đủ + mã lạ`"FOO"`                  | `M6-001` (mã không thuộc checklist)                   |
| 6 | bất kỳ         | rỗng                                    | toàn bộ mục của loại việc, đúng thứ tự khai báo |

---

### TC-UNIT-007 — `ConsumptionLineValidator`

**Severity:** `HIGH` · **Condition:** TC-COND-008, TC-COND-011 · **Oracle:** UC28 bước 2, UC30 bước 2, §8.3 ràng buộc

| #  | Input                                                | Kỳ vọng                                                                                                                                                     |
| -- | ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1  | `MB-COCONUT-WATER × 2`, `MB-COCONUT-WATER × 1` | 1 dòng`× 3` (gộp)                                                                                                                                        |
| 2  | `quantity = 0`                                     | `M6-001` field `lines[0].quantity`                                                                                                                        |
| 3  | `quantity = 1` / `50`                            | hợp lệ                                                                                                                                                      |
| 4  | `quantity = 51`                                    | `M6-001`                                                                                                                                                    |
| 5  | `MB-OLD-SODA` (`is_active = 0`)                  | `M6-001` field `lines[0].itemCode`                                                                                                                        |
| 6  | `NOPE-1` (không có)                              | `M6-001`                                                                                                                                                    |
| 7  | 31 dòng khác mã                                   | `M6-001` field `lines`                                                                                                                                    |
| 8  | Danh sách rỗng                                     | `M6-001` (UI có nút "Không có tiêu thụ" — không gửi request)                                                                                       |
| 9  | Giặt:`SHIRT_TOP × 100` + `DRESS × 100`        | hợp lệ (tổng 200)                                                                                                                                          |
| 10 | Giặt: tổng 201                                     | `M6-001` field `lines`                                                                                                                                    |
| 11 | Giặt:`SHIRT_TOP × 2`, `SHIRT_TOP × 3`         | 1 dòng`× 5`                                                                                                                                               |
| 12 | Kết quả mọi ca hợp lệ                           | Kiểu trả về`MinibarLine` / `LaundryLine` **không có** method / field nào tên chứa `price`, `amount`, `total`, `charge` (reflection) |

---

### TC-UNIT-008 — `MoneyParameterGuard` (ADR-M6-001)

**Severity:** `CRITICAL` · **Condition:** TC-COND-008 · **Oracle:** ADR-M6-001, §9.1

```java
@ParameterizedTest
@ValueSource(strings = {"price", "unitPrice", "Unit_Price", "unit-price", "AMOUNT", "total", "totalCharge",
                        "total_charge", "charge", "fee", "cost", "subtotal"})
void moneyParametersAreRejected(String name) {
    HttpServletRequest req = mock(HttpServletRequest.class);
    when(req.getParameterNames()).thenReturn(Collections.enumeration(List.of("villaId", name, "quantity")));
    BusinessException ex = assertThrows(BusinessException.class, () -> MoneyParameterGuard.rejectIfPresent(req));
    assertEquals("M6-012", ex.getCode());                                         // Oracle: ADR-M6-001
}

@ParameterizedTest
@ValueSource(strings = {"villaId", "itemCode", "quantity", "submissionId", "serviceType", "turnaround",
                        "category", "_csrf", "note"})
void ordinaryParametersPass(String name) {
    HttpServletRequest req = mock(HttpServletRequest.class);
    when(req.getParameterNames()).thenReturn(Collections.enumeration(List.of(name)));
    assertDoesNotThrow(() -> MoneyParameterGuard.rejectIfPresent(req));
}
```

---

### TC-UNIT-009 — `startTask()` thành công, idempotent, nhận task `Pending`, lọc dashboard

**Severity:** `HIGH` · **Feature:** `HousekeepingServiceImpl.startTask()`, `.getDashboard()` · **Condition:** TC-COND-002, TC-COND-003 · **Oracle:** UC26 bước 5, ADR-M6-002

| # | Mock                                                                                                                                | Gọi                        | Kỳ vọng                                                                                                                                                                                                                                                                                       |
| - | ----------------------------------------------------------------------------------------------------------------------------------- | --------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 | `lockVilla(12)` → Vacant/Dirty; `countOpenByVilla` → 0; `findOpenByVillaForUpdate` → `null`; `insertInProgress` → 901 | `startTask(h1, villa 12)` | `TaskCardResponse(901, In Progress)`; `insertInProgress` nhận `assignedAccountId = 51`, `priority = "High"`, `assignedAt = 2026-10-21T10:30`; `AuditLogDao.insert` 1 lần với event `TASK_STARTED`; thứ tự gọi: `lockVilla` **trước** mọi DAO khác (`InOrder`) |
| 2 | `findOpenByVillaForUpdate` → task 901 `In Progress` của 51                                                                    | `startTask(h1, 12)`       | trả 901;**không** gọi `insert*` / `claimPending`; không audit                                                                                                                                                                                                                     |
| 3 | `findOpenByVillaForUpdate` → task 905 `Pending`, type `Post-Maintenance Clean`; `claimPending` → 1                        | `startTask(h1, 15)`       | `claimPending(conn, 905, 51, "Medium", now)`; response `taskType = POST_MAINTENANCE_CLEAN`                                                                                                                                                                                                  |
| 4 | `claimPending` → 0 (người khác vừa nhận)                                                                                    | như 3                      | đọc lại`findOpenByVillaForUpdate` → `In Progress` của 52 → `M6-004`                                                                                                                                                                                                                 |
| 5 | `getDashboard(h1, filter type = 12)` trên 9 dòng FX-002                                                                         | —                          | `queue` chỉ villa loại 12 (V-114, V-116); `hiddenHighCount = 2` (V-112, V-113 loại 11); thứ tự giữ nguyên `ORDER`                                                                                                                                                                  |
| 6 | `getDashboard(rec, …)`                                                                                                           | —                          | `readOnly = true`; danh sách giống `h1` (trừ `myTasks`)                                                                                                                                                                                                                                |

---

### TC-UNIT-010 — `startTask()` các nhánh từ chối

**Severity:** `HIGH` · **Condition:** TC-COND-003, TC-COND-015 · **Oracle:** UC26, §10, §16

| # | Tình huống (mock dưới khoá)                                   | Kỳ vọng                                                                 | Không được gọi                  |
| - | ------------------------------------------------------------------ | ------------------------------------------------------------------------- | ------------------------------------ |
| 1 | `countOpenByVilla` = 1                                           | `M6-005` (details `reportId`)                                         | `insert*`, `claimPending`, audit |
| 2 | front desk`Out of Service`, không báo cáo mở (dữ liệu cũ) | `M6-005`                                                                | như trên                           |
| 3 | front desk`Departure`                                            | `M6-007`                                                                | như trên                           |
| 4 | Vacant/**Clean**, không task mở                            | `M6-017`                                                                | như trên                           |
| 5 | task`In Progress` của 52                                        | `M6-004`, details `assignee = "Hoa Nguyen"`                           | như trên                           |
| 6 | Người gọi`rec()`                                              | `M6-003` — **trước** khi mở connection                        | `DbContext.getConnection()`        |
| 7 | `StartTaskRequest(villaId = 12, treatmentRoomId = 31)`           | `M6-001`                                                                | connection                           |
| 8 | `treatmentRoomId = 31`, capabilities `legacy()`                | `M6-014`                                                                | connection                           |
| 9 | Mọi ca trên                                                      | `Connection.rollback()` được gọi đúng 1 lần, `commit()` 0 lần | —                                   |

---

### TC-UNIT-011 — `completeTask()` EF27-1

**Severity:** `CRITICAL` · **Condition:** TC-COND-004 · **Oracle:** UC27 bước 2, EF27-1, I4

| # | Mock                                                             | Kỳ vọng                                                                                                                                             | Không được gọi                         |
| - | ---------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------- |
| 1 | Checklist thiếu`MINIBAR_CHECKED`                              | `M6-006`, `details.missing = ["MINIBAR_CHECKED"]`                                                                                                 | `complete`, `compareAndSetHousekeeping` |
| 2 | Checklist đủ,`countOpenByVilla` (dưới khoá) = 1           | `M6-005`, `details.reportId = 70`                                                                                                                 | như trên                                  |
| 3 | Checklist đủ, front desk`Out of Order`, không báo cáo mở | `M6-005`                                                                                                                                            | như trên                                  |
| 4 | Checklist đủ, không báo cáo mở                             | `complete(conn, 901, 51, json, 10:30)` rồi `compareAndSetHousekeeping(conn, 12, "Dirty", "Clean")` — **theo thứ tự**, sau `lockVilla` | —                                          |

**Thứ tự bắt buộc (InOrder):** `findById(901)` → `lockVilla(12)` → `findByIdForUpdate(901)` → `countOpenByVilla(conn, 12)` → `complete` → `compareAndSetHousekeeping` → `audit`. Kiểm tra checklist có thể trước hoặc sau khoá nhưng **phải** trước `complete`.

---

### TC-UNIT-012 — `completeTask()`: CAS, quyền, `alreadyClean`, audit không lộ ghi chú

**Severity:** `HIGH` · **Condition:** TC-COND-004 · **Oracle:** ADR-M6-003, §7.3, §16

| # | Tình huống                                                           | Kỳ vọng                                                                                          |
| - | ---------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| 1 | `complete(...)` trả 0                                               | `M6-008`; rollback; không đổi villa                                                           |
| 2 | `findByIdForUpdate` → assignee 52, người gọi h1                  | `M6-008` (không lộ là của ai)                                                                |
| 3 | như 2, người gọi`mgr()`                                          | thành công;`complete` nhận `accountId = 52` (giữ người làm), audit `account_id = 71`  |
| 4 | `compareAndSetHousekeeping` trả 0 (lễ tân đã đánh dấu sạch) | thành công,`alreadyClean = true`, `readyForCheckIn` theo front desk                          |
| 5 | Vacant + Clean sau hoàn tất                                          | `readyForCheckIn = true`; Occupied → `false`                                                  |
| 6 | `note = "Khach de lai do quen o tu"`                                 | `notesJson` chứa note; **`AuditLog.details` không chứa** chuỗi note (ArgumentCaptor) |
| 7 | `note` 501 ký tự                                                   | `M6-001` trước khi mở connection                                                              |

> Ở dòng 3, Q-TASK-COMPLETE có điều kiện `assigned_account_id = ?` — Service truyền **assignee của task** khi người gọi là `MANAGER`, truyền **accountId người gọi** khi là `HOUSEKEEPER`.

---

### TC-UNIT-013 — `reportIssue()`

**Severity:** `CRITICAL` · **Feature:** `MaintenanceServiceImpl.reportIssue()` · **Condition:** TC-COND-006 · **Oracle:** UC29 bước 2–5, BR-09, ADR-M6-004

| # | Villa (mock`lockVilla`)          | Severity | Báo cáo mở khác | Kỳ vọng ghi                                                                                                                       | `lockOutcome`             | Cờ                         |
| - | ---------------------------------- | -------- | ------------------- | ----------------------------------------------------------------------------------------------------------------------------------- | --------------------------- | --------------------------- |
| 1 | V-121 Expected Arrival             | CRITICAL | —                  | `insert(impact OOO, status Reported)`; `CAS(EA → Out of Order)`                                                                | `LOCKED_OOO`              | `arrivalAffected = true`  |
| 2 | V-119 Vacant                       | MINOR    | —                  | `CAS(Vacant → Out of Service)`                                                                                                   | `LOCKED_OOS`              | `arrivalAffected = false` |
| 3 | V-114 Occupied                     | MAJOR    | —                  | `insert(OOO)`; **không** `compareAndSetFrontDesk`                                                                        | `DEFERRED_GUEST_IN_VILLA` | `guestInVilla = true`     |
| 4 | V-122 Out of Service               | CRITICAL | #72 OOS             | `CAS(OOS → Out of Order)`                                                                                                        | `ESCALATED`               | —                          |
| 5 | V-118 Out of Order                 | MINOR    | #70 OOO             | không CAS                                                                                                                          | `ALREADY_LOCKED`          | —                          |
| 6 | CAS trả 0 (front desk vừa đổi) | —       | —                  | đọc lại`lockVilla`? **Không** — đã giữ khoá nên CAS = 0 nghĩa là dữ liệu lệch → `M6-015` + log `SEVERE` | —                          | —                          |

**Validation (trước connection):** `equipmentName` 1 ký tự → `M6-001`; 2 / 150 → OK; 151 → `M6-001`; `description` 9 → `M6-001`, 10 / 2000 OK, 2001 → `M6-001`; `severity = null` → `M6-001`; người gọi `rec()` → `M6-003`.

**Trước DEP-M6-3** (`maintenanceColumnsEnabled = false`): `insert` nhận `issueDescription = "[HVAC unit] Khong lam lanh, chay nuoc"`, `equipmentName = null`.

**Audit:** `details` có `reportId`, `villaId`, `severity`, `impact`, `lock`; **không** có chuỗi mô tả.

---

### TC-UNIT-014 — `resolve()` (AF29-1)

**Severity:** `CRITICAL` · **Condition:** TC-COND-006 · **Oracle:** AF29-1, L12, ADR-M6-003

| # | Trước                                           | Còn mở sau khi resolve | `hasConfirmedArrival` | Kỳ vọng                                                                                                                                                                                                                        |
| - | ------------------------------------------------- | ------------------------ | ----------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 | V-118 OOO,#70 (duy nhất)                         | không                   | `true`                | `resolve(conn, 70, 51, note, now)` = 1; `CAS(Out of Order → Expected Arrival)`; `CAS(Clean → Dirty)` (nếu `Clean`); `insertPendingIfAbsent(conn, 18, POST_MAINTENANCE_CLEAN, priority)`; `lockOutcome = UNLOCKED` |
| 2 | như 1                                            | không                   | `false`               | `CAS(Out of Order → Vacant)`                                                                                                                                                                                                  |
| 3 | V-118 OOO,#70 OOO + #73 OOS                       | #73 OOS                  | —                      | `CAS(Out of Order → Out of Service)`; **không** tạo task; `DOWNGRADED`                                                                                                                                              |
| 4 | V-118 OOO,#70 + #74 OOO                           | #74 OOO                  | —                      | không CAS front desk;`STILL_LOCKED`                                                                                                                                                                                           |
| 5 | Villa Occupied (khoá hoãn), báo cáo duy nhất | không                   | —                      | không đổi front desk;`CAS(Clean → Dirty)`; tạo task `Pending`                                                                                                                                                           |
| 6 | `resolve` trả 0 (đã Resolved)                | —                       | —                      | `M6-011`; rollback                                                                                                                                                                                                             |
| 7 | Villa đã`Dirty`                               | không                   | `false`               | `compareAndSetHousekeeping` trả 0 → **không lỗi**                                                                                                                                                                    |

**Thứ tự (InOrder):** `findByIdForUpdate`? **Không** — `lockVilla(villaId của báo cáo)` **trước**, rồi `findByIdForUpdate(report)`: Service đọc `villaId` bằng một SELECT không khoá trước, khoá villa, rồi khoá báo cáo (cùng thứ tự `villa → maintenance_report` với `reportIssue()`).

---

### TC-UNIT-015 — `ConsumptionService`: điều kiện ghi, gửi lặp, tính năng tắt

**Severity:** `CRITICAL` · **Condition:** TC-COND-009, TC-COND-010, TC-COND-016 · **Oracle:** L15, ADR-M6-005, §0.4

| # | Tình huống                                                                                                                  | Kỳ vọng                                                                                                 | Không được gọi                       |
| - | ----------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------- | ----------------------------------------- |
| 1 | `findActiveStayByVilla(15)` → `null`                                                                                     | `M6-002`                                                                                                | `lockRoomBooking`, `insertQuantities` |
| 2 | V-117: `findActiveStayByVilla` → RB-64 lúc mở form, nhưng `findStayForUpdate` (dưới khoá) → folio `Finalized` | `M6-011`                                                                                                | `folioLineItemDao.insert`, `insertQuantities` |
| 3 | V-120: không có folio (`folioId <= 0`) — **GAP-M6-10** | Code hiện bỏ qua dòng folio nhưng gán `Billed` ⇒ INSERT vi phạm `CK_minibar_billed_has_price` ⇒ `M6-015`. Kỳ vọng sau khi sửa: từ chối bằng lỗi nghiệp vụ | — |
| 4 | Capabilities`legacy()`                                                                                                      | `M6-014` từ `getMinibarPage`, `recordMinibar`, `getLaundryPage`, `recordLaundry`               | mọi DAO                                  |
| 5 | `findBySubmission(conn, S)` → 2 dòng có sẵn                                                                             | trả`MinibarRecordResponse(replayed = true)` với 2 dòng cũ                                           | `insertQuantities`, audit               |
| 6 | Laundry:`findBySubmission` → phiếu 123                                                                                    | trả phiếu 123`replayed = true`                                                                        | `insertQuantities`                      |
| 7 | Thứ tự (InOrder)                                                                                                            | `findBySubmission` → `lockRoomBooking` → `findStayForUpdate` → `folioLineItemDao.insert` → `updateFolioTotals` → `insertQuantities` → `audit` | —                                        |
| 8 | `findStayForUpdate` → `status = 'Checked-Out'`                                                                           | `M6-010`                                                                                                | `folioLineItemDao.insert`, `insertQuantities` |

---

### TC-UNIT-016 — Dữ liệu ghi xuống DAO: tự tính giá, sinh dòng folio (ADR-M6-001)

**Severity:** `CRITICAL` · **Condition:** TC-COND-008, TC-COND-011 · **Oracle:** ADR-M6-001, I5, BR-10

```java
@Test
void minibarRowsCarryResortPriceAndFolioLink() throws Exception {
    // ... arrange: stay RB-63 Open (folio F-63), catalog FX-009 co unit_price (MB-COCONUT-WATER 3.50, AM-AROMA-OIL 2.00), submission S chua co
    service.recordMinibar(M6Fixtures.h1(), request(S, 14,
            line("MB-COCONUT-WATER", 2), line("AM-AROMA-OIL", 1)));

    ArgumentCaptor<FolioLineItem> fli = ArgumentCaptor.forClass(FolioLineItem.class);
    verify(folioLineItemDao).insert(any(), fli.capture());
    assertEquals("M6", fli.getValue().getSourceModule());                         // Oracle: ADR-M6-001
    assertEquals("Minibar Consumption", fli.getValue().getChargeType());
    assertEquals(0, new BigDecimal("9.00").compareTo(fli.getValue().getAmount())); // 2×3.50 + 1×2.00 — Oracle: BR-10
    verify(folioLineItemDao).updateFolioTotals(any(), eq(63 /*folioId*/), eq(new BigDecimal("9.00")), isNull());

    ArgumentCaptor<List<MinibarConsumption>> rows = ArgumentCaptor.forClass(List.class);
    verify(minibarDao).insertQuantities(any(), rows.capture());
    assertEquals(2, rows.getValue().size());
    MinibarConsumption first = rows.getValue().get(0);
    assertEquals(63, first.getRoomBookingId());                                   // Oracle: BR-07 — suy tu villa, khong tu form
    assertEquals("MB-COCONUT-WATER", first.getItemCode());
    assertEquals("Coconut Water", first.getItemName());                           // ban chup ten tu danh muc
    assertEquals("MINIBAR", first.getItemCategory());
    assertEquals(2, first.getQuantity());
    assertEquals(51, first.getRecordedByAccountId());                             // tu SessionUser
    assertEquals(0, new BigDecimal("3.50").compareTo(first.getUnitPrice()));      // Oracle: gia tu ancillary_item, khong tu form
    assertEquals("Billed", first.getBillingStatus());                             // Oracle: ADR-M6-001, I5
    assertNotNull(first.getFolioLineItemId());                                    // Oracle: CK_minibar_billed_has_price
    assertEquals("AMENITY", rows.getValue().get(1).getItemCategory());            // Oracle: AF28-1
    verifyNoInteractions(paymentDao);                                              // Oracle: L23 — khong dung bang payment
}
```

**Laundry:** `recordLaundry` tra giá từ `laundry_pricing` × `GarmentCategory.getPriceMultiplier()`, sinh 1 `folio_line_item` (`charge_type = 'Laundry Service'`, `source_module = 'M6'`) rồi `insertQuantities(conn, request, items)` nhận `itemCount = 5` (= 3 + 2), `totalCharge` = tổng tiền, `billingStatus = 'Billed'`, `folioLineItemId`, `serviceType = "Wash & Fold"`, `turnaround = "Express"`, `status` không do Service đặt (câu SQL cố định `Processing`), 2 `LaundryRequestItem`; response `ticketCode = "LR-000123"` khi `laundry_id = 123`, `"LR-1234567"` khi `laundry_id = 1234567` (không cắt số).

**Bổ sung:** form gửi `roomBookingId=8` (phòng khác) → bị **bỏ qua**, bản ghi vẫn gắn RB-63 suy từ `villaId=14` (C4).

---

### TC-UNIT-017 — Kiểm tra kiến trúc: không nhận giá từ client, không dữ liệu khách, đúng layer

**Severity:** `CRITICAL` · **Feature:** toàn bộ class Module 6 · **Condition:** TC-COND-008, TC-COND-014 · **Oracle:** ADR-M6-001, ADR-M6-007, ADR-001 #1, L23
**Test File:** `test/com/grandhaven/architecture/HousekeepingArchitectureTest.java`

| # | Phạm vi                                                                                                                                 | Quy tắc                                                                                                                                                                                                                                                                                                                                                   | Cách kiểm                       |
| - | ---------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| 1 | Mọi DTO **request** của Module 6 (§8.3) | Không field kiểu `BigDecimal`, `Double`, `double`, `Float`; không field tên chứa `price`, `amount`, `total`, `charge`, `fee`, `cost` (giá chỉ do Backend tính, ADR-M6-001) | Reflection `getDeclaredFields()` |
| 2 | Như trên                                                                                                                               | Không field tên chứa`guest`, `email`, `phone`, `nationality`, `passport`, `health`, `allergy`, `diet`, `condition`; field kết thúc `Name` chỉ được là `villaNumber`, `itemName`, `categoryName`, `typeName`, `roomName`, `assigneeName`, `reporterName`, `resolverName`, `recorderName`, `delivererName` | Reflection                        |
| 3 | `controller/housekeeping/*.java`                                                                                                       | Không`import java.sql`, `com.grandhaven.dao`, `com.grandhaven.model`                                                                                                                                                                                                                                                                                | Quét text file nguồn            |
| 4 | `service/impl/{Housekeeping,Maintenance,Consumption}ServiceImpl.java`, `NightAuditJob.java`, `MaintenanceLockSweeper.java` | Không `import jakarta.servlet`, `PaymentDao`, `HealthProfileDao`, `GuestProfileDao`; `FolioLineItemDao` và `LaundryPricingDao` **chỉ** được import trong `ConsumptionServiceImpl` | Quét text |
| 5 | `dao/impl/{CleaningTask,MaintenanceReport,MinibarConsumption,LaundryRequest,AncillaryItem}DaoImpl.java` | Chuỗi SQL không chứa `guest_profile`, `health_profile`, `residence_declaration`, `payment` (cho phép `unit_price`, `total_charge`, `folio_line_item_id` theo ADR-M6-001) | Quét text |
| 6 | `web/views/housekeeping/*.jsp` | Không `<%` (scriptlet); không `<input name="price\|amount\|total…">` (đơn giá / thành tiền chỉ hiển thị, không nhập); mọi `${…}` có thể chứa chuỗi người dùng nằm trong `<c:out>` | Quét text |
| 7 | Mọi class Module 6                                                                                                                      | Có Javadoc đầu file với`Layer:`, `Module:  6`, `UC:`, `BR:`, `@author`                                                                                                                                                                                                                                                                       | Quét text (AGENTS.md §6)        |

**FAIL — dấu hiệu lỗi:** thêm `private BigDecimal price;` vào một DTO request (hoặc `import FolioLineItemDao` vào `HousekeepingServiceImpl`) → dòng 1 / 4 đỏ (Red Gate §5.1).

---

### TC-UNIT-018 — `NightAuditJob`

**Severity:** `HIGH` · **Condition:** TC-COND-012 · **Oracle:** Data BR #12, ADR-M6-006

| # | Mock                                                                                                                          | Clock                              | Kỳ vọng                                                                                                                                                                                                                           |
| - | ----------------------------------------------------------------------------------------------------------------------------- | ---------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 | `findIdByEmail` → 99; `countRecentEvents(99, "villa", "NIGHT_AUDIT", 2026-10-22T00:00)` → 0; `markOccupiedDirty` → 3 | `2026-10-22T00:00`               | `NightAuditResult(2026-10-22, skipped=false, villasMarked=3)`; audit 1 dòng `UPDATE villa {"event":"NIGHT_AUDIT","businessDate":"2026-10-22","villas":3}` cùng connection; `commit` 1 lần; rồi `sweeper.sweep()` 1 lần |
| 2 | `countRecentEvents` → 1                                                                                                    | như 1                             | `skipped = true`; **không** gọi `markOccupiedDirty`; không audit                                                                                                                                                       |
| 3 | `findIdByEmail` → `null`                                                                                                 | —                                 | `HousekeepingJobListener` không lên lịch job (`policy.jobEnabled() == false`), log `WARNING`                                                                                                                               |
| 4 | `markOccupiedDirty` ném `SQLException`                                                                                   | —                                 | rollback;`run()` **không** ném ra ngoài (log `SEVERE`); executor vẫn chạy lần sau                                                                                                                                   |
| 5 | Business date                                                                                                                 | `clockAt("2026-10-22T00:00:30")` | `businessDate = 2026-10-22` (giờ VN, không phải UTC 2026-10-21)                                                                                                                                                                |

---

### TC-UNIT-019 — `MaintenanceLockSweeper`

**Severity:** `HIGH` · **Condition:** TC-COND-007 · **Oracle:** L11, ADR-M6-004 (sweeper không mở khoá)

| # | `findVillasNeedingLock` → villa / trạng thái dưới khoá / maxOpen | Kỳ vọng                                                                    |
| - | ------------------------------------------------------------------------ | ---------------------------------------------------------------------------- |
| 1 | V-115 Vacant, OOS                                                        | `CAS(Vacant → Out of Service)`; audit SYSTEM `MAINTENANCE_LOCK_APPLIED` |
| 2 | V-122 Out of Service, OOO                                                | `CAS(Out of Service → Out of Order)`                                      |
| 3 | V-114 Occupied (dữ liệu đổi giữa SELECT và khoá)                  | không CAS                                                                   |
| 4 | V-118 Out of Order, OOS                                                  | **không** hạ mức                                                    |
| 5 | Villa không còn báo cáo mở dưới khoá (vừa resolve)              | không CAS                                                                   |
| 6 | 3 villa, villa thứ 2 lỗi SQL                                           | villa 1 và 3 vẫn được xử lý (transaction riêng / villa); trả 2      |

---

### TC-UNIT-020 — `HousekeepingTx`: ánh xạ lỗi

**Severity:** `MEDIUM` · **Condition:** TC-COND-017 · **Oracle:** §10

| `SQLException.getErrorCode()` / tình huống    | Kỳ vọng                                                                                              |
| ------------------------------------------------- | ------------------------------------------------------------------------------------------------------ |
| 1205 (deadlock)                                   | rollback →`M6-016`                                                                                  |
| 1222 (lock timeout)                               | rollback →`M6-016`                                                                                  |
| 2601 với message chứa`UX_cleaning_open_villa` | `M6-004`                                                                                             |
| 2601 với`UX_laundry_submission`                | Service đọc lại phiếu theo`submissionId` → `replayed = true` (không lỗi)                    |
| 547 do`CK_minibar_quantity`                     | `M6-001`                                                                                             |
| 208 (invalid object — thiếu migration)          | `M6-014`                                                                                             |
| 4060 / khác                                      | `M6-015`, log có `correlationId`, message không chứa câu SQL                                   |
| `BusinessException` ném trong work             | rollback, ném lại**nguyên** mã                                                               |
| Mọi trường hợp                                | `setAutoCommit(true)` và `close()` trong `finally`; `SET LOCK_TIMEOUT 5000` gửi trước work |

---

### INTEGRATION TEST CASES

> Chạy trên `TheGrandHaven_Test` đã áp `M6-MIG-001` + `M2-MIG-001`, seed `m6_fixture.sql`. DAO của Module 2 (`InventoryLockDao`, `VillaDao`, `BookingDao`, `RoomBookingDao`) dùng bản thật nếu Module 2 đã merge; nếu chưa, dùng bản tạm của Module 6 với **đúng** câu SQL ở spec §5.2.3 (ADR-M6-003). Mỗi luồng đồng thời dùng **một connection riêng**.

### TC-INT-001 — ⭐ 10 luồng cùng nhận villa V-112

**Severity:** `CRITICAL` · **Condition:** TC-COND-003 · **Oracle:** ADR-M6-002, I1
**Test File:** `test/com/grandhaven/service/impl/HousekeepingConcurrencyIT.java`

```gherkin
Feature: Mot villa chi mot nguoi don
  Background:
    Given test data classification: SYNTHETIC
    And database TheGrandHaven_Test da seed FX-001…FX-004
    And 10 tai khoan Housekeeper synthetic 201…210 (account_role Housekeeper)

  Scenario: 10 housekeeper cung bam "Nhan viec" V-112
    Given 10 luong cho cung mot CountDownLatch
    When latch duoc nha va moi luong goi startTask(actor_i, villaId = 12)
    Then dung 1 luong nhan TaskCardResponse
    And 9 luong nhan BusinessException M6-004 (hoac M6-016 neu het thoi gian cho khoa)
    And SELECT COUNT(*) FROM cleaning_task WHERE villa_id = 12 AND status IN ('Pending','In Progress') = 1
    And Q-V1 (spec §14.1) tra 0 dong
    And audit_log co dung 1 dong TASK_STARTED cho villa 12

  Scenario: Luoi an toan UX_cleaning_open_villa
    Given mot connection INSERT truc tiep cleaning_task (villa 12, 'Pending') khi da co task 'In Progress'
    Then SQL Server tra loi 2601
```

**Ghi chú:** chạy **5 lần liên tiếp** phải xanh cả 5.

---

### TC-INT-002 — Q-DASH-VILLA trên dữ liệu thật

**Severity:** `HIGH` · **Condition:** TC-COND-001 · **Oracle:** BR-08, L4 (G-14b), L5

`getDashboard(h1, không lọc)` với `CLOCK_BASE`:

| Villa               | Kỳ vọng                                                                                                                                             |
| ------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| V-112               | `QUEUE` HIGH, claimable                                                                                                                             |
| V-113               | `QUEUE` HIGH, claimable — **dù** `front_desk_status = 'Vacant'` (không phải `Expected Arrival`): `has_arrival_today = 1` nhờ RB-73 |
| V-115, V-116        | `QUEUE` MEDIUM, V-115 trước V-116                                                                                                                 |
| V-114               | `QUEUE` LOW, `STAYOVER_SERVICE`                                                                                                                   |
| V-117               | `WAITING_CHECKOUT` HIGH                                                                                                                             |
| V-118, V-122        | `LOCKED`, `openReportId` = 70 / 72                                                                                                                |
| V-119, V-120, V-121 | không xuất hiện                                                                                                                                    |

Thêm: HTML của trang (`dashboard.jsp` render bằng `JspTestRenderer` hoặc E2E) không chứa `Peter Booker`, `Quinn Arrival`.

---

### TC-INT-003 — ⭐ Báo hỏng ∥ hoàn tất cùng villa (I4)

**Severity:** `CRITICAL` · **Condition:** TC-COND-004, TC-COND-006 · **Oracle:** BR-09, EF27-1, ADR-M6-002 (khoá villa chung)

```gherkin
  Scenario: H1 bam "Mark Completed" V-116 dung luc H2 bao hong V-116
    Given H1 dang giu task In Progress cua V-116 (Vacant/Dirty), checklist du
    And 2 luong cho cung CountDownLatch
    When luong A goi completeTask(h1, task V-116) va luong B goi reportIssue(h2, villa 16, MINOR)
    Then chi co 2 ket cuc hop le:
      | A truoc B | task Completed, villa Clean → roi Out of Service; bao cao Reported |
      | B truoc A | bao cao Reported, villa Out of Service; A nhan M6-005; villa van Dirty, task van In Progress |
    And KHONG BAO GIO: villa Clean va front_desk Vacant trong khi con bao cao mo (Q-V2, Q-V7 = 0 dong)
```

Lặp **20 lần**; ghi lại số lần mỗi kết cục — cả hai đều phải xuất hiện ít nhất một lần (nếu không, tăng `WAITING` trong stub để chắc chắn hai luồng thật sự chồng nhau).

---

### TC-INT-004 — Q-DASH-SPA *(sau DEP-M6-2)*

**Severity:** `MEDIUM` · **Condition:** TC-COND-001 · **Oracle:** UC26 bước 3 (LOW), L6

Seed FX-005, `CLOCK_BASE` (10:30): chỉ phòng 31 xuất hiện (`last_session_end` 10:00 > lần dọn 08:55), `nextSessionStart = 13:00`; phòng 32 (chưa có phiên kết thúc) và 33 (`Maintenance`) không xuất hiện. Sau khi H1 nhận + hoàn tất phòng 31 lúc 10:40 (`clockAt("2026-10-21T10:40")`) → phòng 31 biến mất; `treatment_room.status` của 31 **không đổi** (`Available`).

---

### TC-INT-005 — UC27 end-to-end

**Severity:** `HIGH` · **Condition:** TC-COND-004 · **Oracle:** UC27 bước 3–5, ADR-M6-003

| # | Kịch bản                                                                                                                             | Kỳ vọng DB                                                                                                                                                                                                                                                                        |
| - | -------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 | H1 nhận V-112 → hoàn tất đủ checklist                                                                                            | `cleaning_task`: `Completed`, `completed_at = 10:30`, `notes` JSON có 7 mã; `villa 12`: `housekeeping_status = 'Clean'`, **`front_desk_status` vẫn `'Vacant'`**; 2 dòng audit (`TASK_STARTED`, `TASK_COMPLETED`); response `readyForCheckIn = true` |
| 2 | H1 nhận V-116; lễ tân (M2 UC09 — giả lập bằng`UPDATE villa SET housekeeping_status='Clean'`) đánh dấu sạch; H1 hoàn tất | task`Completed`; villa `Clean`; response `alreadyClean = true`                                                                                                                                                                                                                |
| 3 | H1 nhận V-114 (Occupied) → hoàn tất 6 mục stayover                                                                                | villa`Clean`, front desk `Occupied`; `readyForCheckIn = false`                                                                                                                                                                                                                |
| 4 | Gọi hoàn tất lần 2                                                                                                                 | `M6-008`; DB không đổi                                                                                                                                                                                                                                                         |

---

### TC-INT-006 — ⭐ UC28 gửi trùng `submissionId` song song, tự tính giá (ADR-M6-001)

**Severity:** `CRITICAL` · **Condition:** TC-COND-008, TC-COND-010 · **Oracle:** ADR-M6-001, ADR-M6-005, I5

```gherkin
  Scenario: Wi-Fi chap chon — 5 request cung submissionId
    Given villa V-114 (RB-63 Checked-In, folio F-63 Open)
    And submissionId S moi
    When 5 luong cung goi recordMinibar(h1, S, villa 14, [MB-COCONUT-WATER × 2, MB-ARTISAN-SNACK × 1])
    Then SELECT COUNT(*) FROM minibar_consumption WHERE submission_id = S = 2
    And moi dong: unit_price = ancillary_item.unit_price cua ma do, billing_status = 'Billed', folio_line_item_id IS NOT NULL (cung 1 gia tri),
        recorded_by_account_id = 51, room_booking_id = 63
    And 4 luong nhan response replayed = true
    And SELECT COUNT(*) FROM folio_line_item WHERE folio_id = F-63 AND source_module = 'M6' tang dung 1 (khong 5)
    And folio F-63: total_minibar va balance_due tang dung bang tong (2 x gia nuoc dua + 1 x gia snack), khong tang 5 lan
    And Q-V3, Q-V5 tra 0 dong
```

---

### TC-INT-007 — Khoá hoãn được áp sau checkout

**Severity:** `HIGH` · **Condition:** TC-COND-007 · **Oracle:** L11, ADR-M6-004

1. H1 báo hỏng V-114 (Occupied), `MINOR` → `lockOutcome = DEFERRED_GUEST_IN_VILLA`; `front_desk_status` vẫn `Occupied`.
2. Giả lập checkout của Module 5: `UPDATE room_booking SET status='Checked-Out'…; UPDATE villa SET front_desk_status='Vacant', housekeeping_status='Dirty' WHERE villa_id=14`.
3. H1 thử nhận V-114 → `M6-005` (báo cáo mở — ngay cả trước khi sweeper chạy).
4. `MaintenanceLockSweeper.sweep()` → `front_desk_status = 'Out of Service'`; audit SYSTEM `MAINTENANCE_LOCK_APPLIED`.
5. Gọi `sweep()` lần 2 → không đổi, không audit mới (idempotent).

---

### TC-INT-008 — AF29-1 resolve

**Severity:** `CRITICAL` · **Condition:** TC-COND-006 · **Oracle:** AF29-1, L12, ERD G-13

| # | Kịch bản                                                                                                                     | Kỳ vọng DB                                                                                                                                                              |
| - | ------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1 | Thêm booking`Confirmed` đến hôm nay cho V-118; H1 resolve #70                                                            | #70 `Resolved`, `resolved_at`, `resolved_by_account_id = 51`; villa 18 `Expected Arrival` + `Dirty`; 1 `cleaning_task` `Pending` `Post-Maintenance Clean` |
| 2 | Không có khách đến; resolve#70                                                                                            | villa 18`Vacant`                                                                                                                                                        |
| 3 | Thêm#73 (V-118, Minor, OOS, Reported); resolve #70                                                                            | villa 18`Out of Service`; không tạo task                                                                                                                              |
| 4 | Resolve#70 lần 2                                                                                                              | `M6-011`; DB không đổi                                                                                                                                               |
| 5 | Sau kịch bản 1: H1 nhận V-118 → task`Pending` được **nhận lại** (cùng `task_id`), không có task thứ hai | Q-V1 = 0                                                                                                                                                                  |

---

### TC-INT-009 — UC30 ghi số món và trả đồ

**Severity:** `HIGH` · **Condition:** TC-COND-008, TC-COND-011 · **Oracle:** UC30, L18, ADR-M6-001

1. `recordLaundry(h1, S2, villa 14, WASH_AND_FOLD, EXPRESS, [SHIRT_TOP × 3, TROUSERS_SKIRT × 2])` → `laundry_request`: `item_count = 5`, `total_charge` = Σ(`laundry_pricing.unit_price` × hệ số loại đồ × số lượng), `status = 'Processing'`, `billing_status = 'Billed'`, `folio_line_item_id` ≠ NULL, 1 dòng `folio_line_item` (`charge_type = 'Laundry Service'`, `source_module = 'M6'`), `folio.total_laundry` / `balance_due` tăng đúng tổng, `service_type = 'Wash & Fold'`, `turnaround = 'Express'`; 2 dòng `laundry_request_item`; `ticketCode = "LR-" + 6 chữ số`.
2. Gửi lại cùng `S2` → không có phiếu mới (`UX_laundry_submission`).
3. 2 luồng cùng `markLaundryDelivered(laundryId)` → 1 thành công, 1 `M6-013`; `delivered_at`, `delivered_by_account_id` đúng người thành công.
4. `getLaundryTickets(h1, villa 14, PROCESSING)` sau bước 3 → rỗng.

---

### TC-INT-010 — Folio chuyển `Finalized` giữa lúc mở form và lúc gửi

**Severity:** `HIGH` · **Condition:** TC-COND-009 · **Oracle:** L15, BR-02

1. `getMinibarPage(h1, 14)` → 200 (F-63 `Open`).
2. Kết nối khác: `UPDATE folio SET folio_status = 'Finalized' WHERE folio_id = F-63` (giả lập Module 5).
3. `recordMinibar(...)` → `M6-010`; `COUNT(*) FROM minibar_consumption WHERE room_booking_id = 63` không đổi.
4. Biến thể đồng thời: Module 5 giữ khoá `UPDLOCK` trên `folio` F-63 (transaction mở) → `recordMinibar` chờ; Module 5 commit `Finalized` → `recordMinibar` nhận `M6-010` (không ghi). Module 5 rollback → `recordMinibar` ghi thành công.

---

### TC-INT-011 — Night Audit idempotent

**Severity:** `HIGH` · **Condition:** TC-COND-012 · **Oracle:** Data BR #12, ADR-M6-006

`clockAt("2026-10-22T00:00")`: villa `Occupied + Clean` (V-120) → `Dirty`; V-114 (`Occupied + Dirty`) không đổi; V-119 (`Vacant + Clean`), V-121 (`Expected Arrival + Clean`) không đổi; 1 dòng audit `NIGHT_AUDIT` `businessDate = 2026-10-22`, `account_id = 99`. Chạy lại cùng ngày → `skipped = true`, không audit mới. `clockAt("2026-10-23T00:00")` → chạy lại bình thường.

---

### TC-INT-012 — Migration `M6-MIG-001` và rollback

**Severity:** `HIGH` · **Condition:** TC-COND-016 · **Oracle:** spec §5.2.4, §12.2

1. Bản sao `TheGrandHaven_Test` **chưa** áp migration: `SchemaCapabilityDao.probe()` → `(false, false, false)`; UC28 → `M6-014`.
2. Chạy `M6-MIG-001` bằng `sqlcmd -b` → thành công; 4 câu kiểm tra sau migration (§5.2.4) đúng; `probe()` → `(true, true, true)`.
3. Chạy lại `M6-MIG-001` → dừng có kiểm soát (`CREATE TABLE ancillary_item` đã tồn tại) và **không** thay đổi gì (transaction rollback).
4. Seed một `minibar_consumption` có `unit_price` (và `ancillary_item.unit_price`) → chạy rollback → `THROW 51611` (dữ liệu giá sẽ mất), schema không đổi.
5. Xoá dữ liệu đó → rollback → schema giống hệt `resort.sql` gốc (so `INFORMATION_SCHEMA.COLUMNS` + `sys.check_constraints` của 4 bảng Module 6 với snapshot lấy trước bước 2).
6. Pre-check: seed `cleaning_task.status = 'Done'` → `M6-MIG-001` `THROW 51603`.

---

### TC-INT-013 — Ghi folio từ Module 6 (`FolioLineItemDao`, ADR-M6-001)

**Severity:** `HIGH` · **Condition:** TC-COND-013 · **Oracle:** ADR-M6-001, DEP-M6-4

1. Sau TC-INT-006 + TC-INT-009 (RB-63): `SELECT * FROM folio_line_item WHERE folio_id = F-63 AND source_module = 'M6'` → đúng 2 dòng (1 minibar, 1 giặt ủi); `charge_type` lần lượt `Minibar Consumption`, `Laundry Service`.
2. `folio.balance_due` = giá trị đầu + tổng hai dòng; `total_minibar` / `total_laundry` tăng đúng phần của mình.
3. Mọi `minibar_consumption` / `laundry_request` của lần gửi có `folio_line_item_id` trỏ đúng dòng folio, `billing_status = 'Billed'`.
4. `UPDATE minibar_consumption SET folio_line_item_id = NULL WHERE …` (vẫn `Billed`) → lỗi `547` (`CK_minibar_billed_has_price`).
5. Ép lỗi giữa chừng (ví dụ `insertQuantities` ném `SQLException`) → rollback: **0** dòng `folio_line_item` mới, `balance_due` không đổi, `M6-015` / `M6-016`.
6. Giả lập Module 5 UC21: đọc `folio_line_item` của F-63 → thấy 2 dòng `source_module = 'M6'`; không truy vấn `minibar_consumption` / `laundry_request`.
7. Folio `Finalized` → `recordMinibar` ném `M6-011`, không có dòng folio mới.

---

### SECURITY / E2E TEST CASES

> Chạy qua HTTP vào Tomcat test (`http://localhost:8080/TheGrandHaven`), đăng nhập bằng tài khoản FX-001 qua trang đăng nhập nhân viên của Module 1. File: `test/com/grandhaven/e2e/HousekeepingEndpointsE2E.java`.

### TC-E2E-001 — Luồng Screen Flow UC26 → UC27

**Severity:** `HIGH` · **Condition:** TC-COND-018 · **Oracle:** Screen Flow (Staff Login → Housekeeper Dashboard → Cleaning Task), UC26, UC27

H1 đăng nhập → redirect `/housekeeping/dashboard` (`RoleName.HOUSEKEEPER.dashboardPath()`) → thấy V-112 badge HIGH → `POST /housekeeping/tasks/start villaId=12` (302) → trang Cleaning Task có 7 checkbox **không** có thuộc tính `checked` → `POST /housekeeping/tasks/complete` thiếu 1 mục → 422 + `M6-006`, 6 ô đã tick vẫn giữ → gửi đủ → 302 dashboard với thông báo "sẵn sàng". R (lễ tân) mở trang villa của Module 2 → V-112 hiện "Vacant · Clean" (chọn được khi check-in).

### TC-E2E-002 — IDOR

**Severity:** `CRITICAL` · **Condition:** TC-COND-015 · **Oracle:** §16, C4, C5

- H2 `GET /housekeeping/tasks/detail?taskId=<task của H1>` → 404 + `M6-002`.
- H2 `POST /housekeeping/tasks/complete taskId=<task của H1>` → `M6-008`; task không đổi.
- MGR hoàn tất task của H1 → 302; `cleaning_task.assigned_account_id` vẫn 51; audit `account_id = 71`.
- H1 `POST /housekeeping/minibar villaId=14&roomBookingId=67&recordedByAccountId=52…` → bản ghi gắn RB-63, `recorded_by_account_id = 51`.

### TC-E2E-003 — Phân quyền và CSRF

**Severity:** `CRITICAL` · **Condition:** TC-COND-015 · **Oracle:** §16, L22, M1 §9.1

| Người gọi                           | Request                                                                                      | Kỳ vọng                                              |
| -------------------------------------- | -------------------------------------------------------------------------------------------- | ------------------------------------------------------ |
| R                                      | `GET /housekeeping/dashboard`                                                              | 200; HTML không có form`/housekeeping/tasks/start` |
| R                                      | `GET /housekeeping/maintenance`                                                            | 200; không có nút "Resolve"                         |
| R                                      | `POST /housekeeping/tasks/start`, `/housekeeping/maintenance`, `/housekeeping/minibar` | 403 +`M6-003`                                        |
| Tom Therapist, Ana Chef, Peter (Guest) | `GET /housekeeping/dashboard`                                                              | 403 (tầng 1)                                          |
| Chưa đăng nhập                     | `GET /housekeeping/dashboard`                                                              | 302 → trang đăng nhập                              |
| H1                                     | `POST /housekeeping/tasks/start` **không** `_csrf`                                | 403 +`M1-019`                                        |

### TC-E2E-004 — SQL Injection và XSS

**Severity:** `CRITICAL` · **Condition:** TC-COND-015 · **Oracle:** Coding-Convention §9.1, §9.4

- `POST /housekeeping/maintenance` với `description=<script>alert(1)</script> hong voi nuoc` → Maintenance Queue chứa `&lt;script&gt;`, không chứa `<script>alert(1)</script>`.
- `GET /housekeeping/minibar?villaId=14%20OR%201=1` → 400 + `M6-001`.
- `GET /housekeeping/dashboard?type=1;DROP TABLE villa` → 400 + `M6-001`; bảng `villa` còn nguyên.

### TC-E2E-005 — Không lộ dữ liệu khách (ADR-M6-007)

**Severity:** `HIGH` · **Condition:** TC-COND-014 · **Oracle:** ADR-M6-007, BR-03

HTML của mọi trang `GET` Module 6 (dashboard, task detail V-114, minibar V-114, laundry V-114, maintenance list, laundry ticket) **không** chứa: `Peter Booker`, `peter.booker@guest.test`, `Quinn Arrival`, quốc tịch / số giấy tờ seed, và các chuỗi sức khoẻ seed của Module 1 (nếu DB test có, ví dụ `Peanut`, `Lower-back`).

### TC-E2E-006 — ⭐ Không có ô nhập giá trên giao diện và request (ADR-M6-001)

**Severity:** `CRITICAL` · **Condition:** TC-COND-008 · **Oracle:** ADR-M6-001

- (Cũ, đã bỏ) HTML các trang `minibar-record`, `minibar-confirmation`, `laundry-create`, `laundry-ticket`, `laundry-list` **không** chứa (không phân biệt hoa thường): `price`, `unit price`, `amount`, `total`, `subtotal`, `₫`, `VND`, `$`, `Thành tiền`, `Tổng tiền`, `Đơn giá` — và không có `<input>` nào `type="number"` ngoài các ô `quantity`.
- `POST /housekeeping/minibar … &price=1` → 400 + `M6-012`; `COUNT(*) FROM minibar_consumption` không đổi.
- `POST /housekeeping/laundry … &totalCharge=10` → 400 + `M6-012`.
- Các trang `minibar-record`, `laundry-create`: **không** có `<input>` nào tên `price` / `amount` / `total` / `unitPrice`; đơn giá và thành tiền chỉ ở dạng văn bản (`<span>`), lấy từ Backend.
- Sau khi ghi hợp lệ: `SELECT unit_price, billing_status FROM minibar_consumption WHERE submission_id = ?` → giá = `ancillary_item.unit_price`, `Billed`; trang xác nhận hiển thị đơn giá, thành tiền, tổng tiền khớp DB.

### TC-E2E-007 — Villa khoá không gán được ở front desk

**Severity:** `CRITICAL` · **Condition:** TC-COND-018 · **Oracle:** BR-09, UC29 bước 5, UC08 (M2)

H1 báo hỏng V-121 (`Expected Arrival`, khách RB-76 đến hôm nay), `CRITICAL` → banner "có khách đến hôm nay — báo lễ tân đổi villa". R mở trang check-in RB-76 của Module 2 → V-121 **không** có trong danh sách villa chọn được (Q-CHECKIN-VILLA yêu cầu `Vacant`/`Expected Arrival` + `Clean`). Sau khi H1 resolve + hoàn tất dọn → V-121 `Expected Arrival · Clean` → R chọn được.

### TC-E2E-008 — PRG + gửi lặp

**Severity:** `HIGH` · **Condition:** TC-COND-010 · **Oracle:** ADR-M6-005

H1 gửi form minibar → 302 → trang xác nhận; trình duyệt "Back" rồi gửi lại form cũ (cùng `submissionId`) → 302 tới **cùng** trang xác nhận (`replayed`); F5 trang xác nhận → không có `POST`. `COUNT(*)` theo `submissionId` = số mặt hàng gửi lần đầu.

---

## 5. Red-Green-Refactor Tracker

| TC ID                | Test File                                                                                           | 🔴 RED | 🟢 GREEN (commit) | 🔵 Refactor |
| -------------------- | --------------------------------------------------------------------------------------------------- | :-----: | :---------------: | ----------- |
| TC-UNIT-001, 002     | `test/com/grandhaven/service/impl/CleaningPriorityCalculatorTest.java`                            | `[ ]` |                  |             |
| TC-UNIT-003, 004     | `test/com/grandhaven/service/impl/MaintenancePoliciesTest.java`                                   | `[ ]` |                  |             |
| TC-UNIT-005, 006     | `test/com/grandhaven/constant/HousekeepingEnumsTest.java`                                         | `[ ]` |                  |             |
| TC-UNIT-007          | `test/com/grandhaven/service/impl/ConsumptionLineValidatorTest.java`                              | `[ ]` |                  |             |
| TC-UNIT-008          | `test/com/grandhaven/controller/housekeeping/MoneyParameterGuardTest.java`                        | `[ ]` |                  |             |
| TC-UNIT-009…012     | `test/com/grandhaven/service/impl/HousekeepingServiceImplTest.java`                               | `[ ]` |                  |             |
| TC-UNIT-013, 014     | `test/com/grandhaven/service/impl/MaintenanceServiceImplTest.java`                                | `[ ]` |                  |             |
| TC-UNIT-015, 016     | `test/com/grandhaven/service/impl/ConsumptionServiceImplTest.java`                                | `[ ]` |                  |             |
| TC-UNIT-017          | `test/com/grandhaven/architecture/HousekeepingArchitectureTest.java`                              | `[ ]` |                  |             |
| TC-UNIT-018, 019     | `test/com/grandhaven/service/impl/HousekeepingJobsTest.java`                                      | `[ ]` |                  |             |
| TC-UNIT-020          | `test/com/grandhaven/service/impl/HousekeepingTxTest.java`                                        | `[ ]` |                  |             |
| TC-INT-001, 003      | `test/com/grandhaven/service/impl/HousekeepingConcurrencyIT.java`                                 | `[ ]` |                  |             |
| TC-INT-002, 004, 005 | `test/com/grandhaven/service/impl/HousekeepingServiceIT.java`                                     | `[ ]` |                  |             |
| TC-INT-006, 009, 010 | `test/com/grandhaven/service/impl/ConsumptionServiceIT.java`                                      | `[ ]` |                  |             |
| TC-INT-007, 008      | `test/com/grandhaven/service/impl/MaintenanceServiceIT.java`                                      | `[ ]` |                  |             |
| TC-INT-011           | `test/com/grandhaven/service/impl/NightAuditJobIT.java`                                           | `[ ]` |                  |             |
| TC-INT-012           | Chạy script spec §5.2.4 / §12.2 bằng`sqlcmd -b` trên bản sao DB test; kết quả ghi vào MR | `[ ]` |                  |             |
| TC-INT-013           | `test/com/grandhaven/service/impl/ConsumptionFolioPostingIT.java`                                         | `[ ]` |                  |             |
| TC-E2E-001…008      | `test/com/grandhaven/e2e/HousekeepingEndpointsE2E.java`                                           | `[ ]` |                  |             |

### 5.1 Red Gate Protocol (CASE 2.0 — GATE-2)

> Trước khi implement, chạy toàn bộ test với stub ném lỗi. **Mọi** test phải FAIL. Test nào PASS ngay là **AP-AI-002** → viết lại.

**Stub cho Red Phase:**

```java
public final class CleaningPriorityCalculator {
    public CleaningPriorityCalculator(HousekeepingPolicy policy) { }
    public DashboardItem classify(VillaCleaningRow row, int viewerAccountId) {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    }
    public static final Comparator<DashboardItem> ORDER = (a, b) -> {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    };
}
```

*(Tương tự cho `MaintenanceImpactPolicy`, `MaintenanceLockPolicy`, `ConsumptionLineValidator`, `CleaningChecklist.missing()`, `MoneyParameterGuard.rejectIfPresent()`, ba `*ServiceImpl`, `NightAuditJob`, `MaintenanceLockSweeper`, `HousekeepingTx`, và các DAO impl. Enum ở Red Phase: `fromDbValue()` và `canTransitionTo()` ném lỗi.)*

**Ngoại lệ có chủ đích:** TC-UNIT-017 (kiến trúc) với code **rỗng** sẽ PASS vì chưa có gì để vi phạm. Red Gate cho test này dùng **fixture vi phạm**: thư mục `test/resources/arch-violations/` chứa `BadMinibarDto.java` (có `BigDecimal unitPrice`), `BadServlet.java` (import `java.sql.Connection`), `bad.jsp` (chữ `Thành tiền`). Test chạy trên thư mục đó phải FAIL đủ 3 quy tắc, rồi mới trỏ sang mã nguồn thật.

**Red Gate Verification:**

| TC ID                               | Stub                                                                                 | Expected                                                     | Actual          | Root cause nếu PASS                                |
| ----------------------------------- | ------------------------------------------------------------------------------------ | ------------------------------------------------------------ | --------------- | --------------------------------------------------- |
| TC-UNIT-001…016, 018…020          | `throw UnsupportedOperationException`                                              | 🔴 FAIL                                                      | ☐ FAIL ☐ PASS | ☐ Tautology ☐ Shared state ☐ Hallucinated import |
| TC-UNIT-017                         | Fixture vi phạm`arch-violations/`                                                 | 🔴 FAIL (3 quy tắc)                                         | ☐ FAIL ☐ PASS | ☐ Quét sai thư mục ☐ Regex sai                 |
| TC-INT-001, 003                     | `startTask()` / `completeTask()` **không** khoá villa (bỏ Q-LOCK-VILLA) | 🔴 FAIL (> 1 task mở; hoặc villa Clean khi còn báo cáo) | ☐ FAIL ☐ PASS | ☐ Latch sai ☐ Pool 1 connection                   |
| TC-INT-006                          | Không khoá`room_booking`, kiểm `submissionId` bằng SELECT thường           | 🔴 FAIL (> 2 dòng)                                          | ☐ FAIL ☐ PASS | ☐ Luồng chạy tuần tự                           |
| TC-INT-002, 004, 005, 007…011, 013 | DAO / Service stub                                                                   | 🔴 FAIL                                                      | ☐ FAIL ☐ PASS | ☐ Seed thiếu                                      |
| TC-INT-012                          | Chạy rollback trước migration                                                     | 🔴 FAIL                                                      | ☐ FAIL ☐ PASS |                                                     |
| TC-E2E-001…008                     | Servlet trả 501                                                                     | 🔴 FAIL                                                      | ☐ FAIL ☐ PASS |                                                     |

> ⚠️ TC-INT-001, 003, 006 có thể PASS "may mắn" nếu các luồng không thật sự chạy song song. Bắt buộc: `CountDownLatch` nhả cùng lúc, mỗi luồng **một connection riêng**, chạy Red Gate **3 lần** — phải FAIL 3/3 với stub không khoá. Nếu không FAIL ổn định, thêm `WAITFOR DELAY '00:00:00.200'` giữa bước kiểm tra và bước ghi **trong stub** để mở rộng cửa sổ race.

**Red Gate bổ sung — "phá có chủ đích" sau khi GREEN** (spec §14.3): mỗi dòng phải làm test tương ứng FAIL trở lại.

| Test                    | Cách phá                                                                                 | Kết quả bắt buộc |
| ----------------------- | ------------------------------------------------------------------------------------------ | -------------------- |
| TC-INT-001              | Bỏ Q-LOCK-VILLA trong`startTask()`                                                      | FAIL                 |
| TC-UNIT-011, TC-INT-003 | Bỏ`countOpenByVilla` trong `completeTask()`                                           | FAIL                 |
| TC-INT-002              | `has_arrival_today` chỉ dựa `front_desk_status = 'Expected Arrival'`                 | FAIL ca V-113        |
| TC-UNIT-001             | Bỏ dòng 2b (chỉ xét front desk khi xác định`LOCKED`)                              | FAIL                 |
| TC-INT-006              | Ghi `unit_price = 0.00` thay vì giá resort                                               | FAIL               |
| TC-INT-013              | Bỏ `folioLineItemDao.insert()` khỏi `recordMinibar()`                                  | FAIL               |
| TC-UNIT-017             | Thêm `private BigDecimal price;` vào một DTO request                                   | FAIL                 |
| TC-UNIT-008, TC-E2E-006 | Bỏ`MoneyParameterGuard` khỏi `RecordMinibarServlet`                                  | FAIL                 |
| TC-INT-006              | Bỏ Q-LOCK-RB trước Q-MB-SUB                                                             | FAIL                 |
| TC-INT-010              | Kiểm`folio_status` bằng giá trị đọc lúc mở form (không đọc lại dưới khoá) | FAIL bước 3        |
| TC-UNIT-004, TC-INT-007 | Cho`decide()` trả `LOCK_OOO` khi `guestCheckedIn`                                   | FAIL                 |
| TC-UNIT-019             | Sweeper thực hiện`DOWNGRADE_TO_OOS`                                                    | FAIL dòng 4         |
| TC-INT-011              | Bỏ chốt`countRecentEvents` trong `NightAuditJob`                                     | FAIL lần chạy 2    |
| TC-INT-008              | Resolve luôn đưa villa về`Vacant` (không xét khách đến)                         | FAIL kịch bản 1    |

**Red Gate Evidence:**

- Stub commit hash: `___`
- Tất cả FAIL? ☐ Yes → **GATE-2 PASS** (T2 → T3)
- Log: `05-Development/TheGrandHeaven/build/test/results/red-gate-m6.txt`

---

## 6. Entry / Exit Criteria

### Entry Criteria

- [ ] `GRANDHAVEN-M6-IMP-001` đã được Team Lead review; **Module 5 Owner xác nhận ADR-M6-001 / DEP-M6-4**
- [ ] Logic Issues (§2) được xác nhận; GAP-M6-05, GAP-M6-06 có câu trả lời hoặc chấp nhận giá trị mặc định
- [ ] `M6-MIG-001` và `M2-MIG-001` đã chạy trên `TheGrandHaven_Test` *(bắt buộc cho TC-INT-*, trừ TC-INT-012 bước 1; TC-UNIT-* không cần)*
- [ ] `test/resources/m6_fixture.sql`, `m6_fixture_legacy.sql` (FX-001…FX-005, FX-009) sẵn sàng
- [ ] `DbContext` đọc chuỗi kết nối test từ biến môi trường `GH_TEST_DB_URL` (không hard-code mật khẩu)
- [ ] DAO tạm của Module 2 (nếu Module 2 chưa merge) dùng **đúng** câu SQL spec §5.2.3, nằm trong `src/` của Module 6 với chú thích `// TEMP until Module 2 merge (DEP-M6-7)`

### Exit Criteria (DoD)

- [ ] `ant test` — tất cả unit test xanh, không `@Disabled`
- [ ] Integration test xanh trên `TheGrandHaven_Test`; TC-INT-001, 003, 006 xanh **5 lần liên tiếp**
- [ ] Coverage ≥ 80% dòng cho `CleaningPriorityCalculator`, `MaintenanceLockPolicy`, `ConsumptionLineValidator`, `HousekeepingServiceImpl`, `MaintenanceServiceImpl`, `ConsumptionServiceImpl`, `NightAuditJob`, `MaintenanceLockSweeper` — đo bằng JaCoCo; `CleaningPriorityCalculator` và `MaintenanceLockPolicy` ≥ 95% nhánh
- [ ] §14.1 Q-V1…Q-V7 trả 0 dòng sau khi chạy toàn bộ test integration
- [ ] `grep -riE "Peter Booker|peter.booker@guest.test|Quinn Arrival" build/test/results/ logs/` → không có
- [ ] TC-UNIT-017 xanh trên mã nguồn thật (không tiền, không dữ liệu khách, đúng layer)
- [ ] Không có `double` / `BigDecimal` trong DTO / Model / Servlet Module 6; không `java.util.Date`; không `LocalDateTime.now()` trong `service/impl` (dùng `Clock`)

**Exit Criteria bổ sung — CASE 2.0:**

- [ ] **Red Gate (§5.1)** có bằng chứng
- [ ] **Contract Existence** — mọi import trong test resolve được: `ant compile-test` không lỗi `cannot find symbol`
- [ ] **Props Isolation** — không có field `static` bị sửa trong class test; dữ liệu tạo qua `M6Fixtures`
- [ ] **Oracle Source** — mỗi `assert` quan trọng có comment `// Oracle: <UC/BR/ADR>`

### Suspension Criteria

- DEP-M6-1…3 chưa xong → tạm dừng TC-INT-004, 006, 009, 010, 013, TC-E2E-006, 008 (unit test và các TC-INT còn lại vẫn chạy với `LEGACY`)
- DEP-M6-7 (Module 2) đổi chữ ký → dừng, đồng bộ spec §8.2 trước
- TC-INT-001, 003, 006 xanh / đỏ thất thường (flaky) → dừng merge, điều tra giao thức khoá trước
- Module 5 từ chối DEP-M6-4 → dừng UC28 / UC30, đưa về Team Lead (Module 6 đã tự tính tiền theo ADR-M6-001; bảng giá `ancillary_item.unit_price` / `laundry_pricing` phải được nhập trước khi bật UC28 / UC30)

---

## 7. Rollback Plan

```bash
# Go migration tren DB test (KHONG chay tren DB that): chay script rollback o GRANDHAVEN-M6-IMP-001 §12.2
sqlcmd -S localhost -d TheGrandHaven_Test -b -i rollback_m6.sql   # rollback_m6.sql = noi dung khoi SQL o §12.2

# Hoan tac file code cua Module 6
git checkout -- 05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/housekeeping \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/HousekeepingServiceImpl.java \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/MaintenanceServiceImpl.java \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/ConsumptionServiceImpl.java \
                05-Development/TheGrandHeaven/web/views/housekeeping
```

> `rollback_m6.sql` và `m6_fixture*.sql` là file **của mã nguồn test** (tạo khi implement, trong `05-Development/…/test/resources/`), không phải tài liệu trong `04-Implement/`.

---

## 8. CASE 2.0 Anti-Pattern Detection

| AP-ID                    | Anti-Pattern             | Dấu hiệu trong TDD spec này                                                                                                                                       | Check | Gate   |
| ------------------------ | ------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---: | ------ |
| AP-AI-001                | Unconstrained Generation | TC không tham chiếu ADR / UC / BR                                                                                                                           |  ☐  | G-0    |
| AP-AI-002                | Green-from-Birth         | Test PASS với stub (§5.1); test đồng thời PASS vì luồng chạy tuần tự; test kiến trúc PASS vì chưa có code                                             |  ☐  | G-2 ★ |
| AP-AI-003                | Implicit Decision        | Test giả định quyết định không có ADR (vd. tự tính giá minibar, tự ghi folio, sweeper tự mở khoá, job tự tạo task, đổi villa có khách sang OOO) |  ☐  | G-1    |
| AP-AI-004                | Layer Violation          | Test kiểm tra Servlet có logic nghiệp vụ hoặc gọi DAO                                                                                                          |  ☐  | G-4    |
| AP-AI-005                | Hallucinated Contract    | Test import class không có ở spec §8 (vd.`FolioLineItemDao` trong test service Module 6, `VILLA.Physical_Status`, `UC26-SUB1`)                             |  ☐  | G-3    |
| AP-AI-006*(riêng M6)* | Money Leak               | Bất kỳ assert nào kỳ vọng giá / thành tiền**do Module 6** tạo                                                                                         |  ☐  | G-1    |

**Kết quả review:**

- [ ] Không phát hiện anti-pattern → TDD spec approved
- [ ] Có anti-pattern → ghi vào bảng dưới, sửa trước khi implement

| AP | TC ID | Mô tả | Fix | Fixed? |
| -- | ----- | ------- | --- | :----: |
|    |       |         |     |   ☐   |

---

*End of GRANDHAVEN-M6-TDD-001 — Test Specification v1.0*
