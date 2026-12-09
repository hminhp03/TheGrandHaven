# TEST-DRIVEN DEVELOPMENT SPECIFICATION

# Module 4 — Dietary F&B Management (CORE 2)

**Document ID:** `GRANDHAVEN-M4-TDD-002`
**Version:** `1.6`
**Date:** `2026-10-05`
**Status:** `Draft`
**Standard:** ISO/IEC/IEEE 29119-3:2021 — Test Documentation
**Author:** `Nguyễn Đức Cảnh`
**Reviewed by:** `[ ] Pending — Team Lead G4`
**DPO Sign-off:** `[ ] Pending`
**Approved by:** `[ ] Pending`
**Classification:** `Internal — Confidential`

**References:**

- `GRANDHAVEN-M4-IMP-002_Technical-Specification.md` — đặc tả kỹ thuật (cùng thư mục). Mọi "§" trong tài liệu này trỏ về file đó.
- `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` §6 — UC16–UC20
- `02-Requirement/Business_Rules.md` — BR-02, BR-03, BR-04, BR-05, BR-07
- `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md` v2.1
- Nghị định 356/2025/NĐ-CP — dữ liệu sức khoẻ

> **Quy ước TDD:** viết test (`*Test.java`, `*IT.java`) → chạy → xác nhận FAIL 🔴 → implement → PASS 🟢 → refactor 🔵.
> Không đánh dấu ✅ khi `ant test` chưa xanh. Dữ liệu test **SYNTHETIC** hoàn toàn.
> Template gốc `00-Policy/PHASE-4_Test-Spec.md` đang chứa dấu xung đột git (`<<<<<<<`); tài liệu này theo **nội dung** của template, đã đổi phần TypeScript/Prisma sang Java/JUnit 5/JDBC cho đúng stack dự án.

---

## CHANGELOG

> **Policy 4.4 — Immutable History.**

| Ngày      | Người thực hiện | Nội dung                                                         |
| ---------- | ------------------- | ----------------------------------------------------------------- |
| 2026-10-05 | Võ Quang Trường  | Khởi tạo — TDD spec cho Module 4 theo`GRANDHAVEN-M4-IMP-002` |
| 2026-11-10 | Nguyễn Đức Cảnh   | Thêm 5 test `MealOrderServiceImplTest` cho bổ sung D6 (IMP-002 CHANGELOG 2026-11-10): TC-SVC-025 dị ứng người đi cùng chỉ cảnh báo, không khoá món của khách · TC-SVC-026 bỏ hồ sơ phòng khác / chưa đồng ý / đã xoá · TC-SVC-027 hồ sơ người đi cùng không thay hồ sơ của khách (EF16-1 vẫn đúng) · TC-SVC-028 gọi giùm nhiều suất vẫn lưu, có ghi chú `[D6]` · TC-SVC-029 thẻ bếp đơn > 1 suất có cờ người đi cùng, không trùng; đơn 1 suất thì không. Fake: `FnbFakeStore.addCompanionHealth` |
| 2026-11-11 | Nguyễn Đức Cảnh   | Đồng bộ với bộ test đang có trong `05-Development/TheGrandHeaven/test` (IMP-002 CHANGELOG 2026-11-11): thêm §0 — danh sách file test thật, ánh xạ TC của tài liệu này sang test thật, các TC không còn áp dụng (trả ngay PAY_AT_USE), và các khoảng trống chưa có test. Không xoá nội dung cũ; không đánh dấu ✅ cho TC nào vì chưa chạy lại `ant test` trong lần cập nhật này. |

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

## 0. Trạng thái hiện hành của bộ test (cập nhật 2026-11-11)

> Mục này phản ánh **code test đang có**. Các mục §3–§5 bên dưới (viết ngày 2026-10-05) giữ nguyên theo Policy 4.4; khi khác nhau thì mục này đúng hơn. Lần cập nhật này **không chạy** bộ test, nên không có kết quả Pass/Fail nào được ghi ở đây.

### 0.1. File test Module 4 đang có

| File (`test/com/grandhaven/…`) | Số `@Test` | Kiểm tra |
| --- | :---: | --- |
| `util/MenuSafetyUtilTest.java` | 7 | Lọc món theo dị ứng / chế độ ăn, so khớp theo token, hồ sơ trống, bỏ bản ghi chưa đồng ý hoặc đã xoá, bỏ `PHYSICAL_CONDITION` |
| `util/KitchenCutoffUtilTest.java` | 6 | Giờ chốt = giờ phục vụ − 120 phút, mặc định khi thiếu cấu hình, cửa sổ sửa/huỷ 5 phút (`fnb.change.window.minutes`) |
| `util/MealPlanUtilTest.java` | 1 | Nhận ra gói "lunch or dinner" |
| `constant/MealOrderStatusTest.java` | 5 | Bảng chuyển tiếp 7 × 7 (có `Delivered → Returned`), `fromDbValue` / `toDbValue` |
| `service/impl/MealOrderServiceImplTest.java` | 29 | UC16, UC17, UC18, UC20, D5/D6 ở mức Service với `FnbFakeStore` (không dùng SQL Server) |
| `service/impl/ExtraFbServiceImplTest.java` | 4 | UC19 chỉ cộng vào phòng: thực đơn không lọc, đơn + dòng folio + audit trong một transaction, rollback khi không có folio mở, validation |

Tổng: 52 `@Test`. Các lớp hỗ trợ: `FnbFakeStore`, `FnbScenario`.

### 0.2. Ánh xạ TC của tài liệu này sang test thật

| TC trong tài liệu | Trạng thái | Test thật |
| --- | --- | --- |
| TC-UNIT-001, 002, 004 | Có test | `MenuSafetyUtilTest` (tài liệu ghi `MenuSafetyFilterTest`) |
| TC-UNIT-003 (chuẩn hoá token) | Không có test mang mã này | So khớp theo token được kiểm trong biến thể Red Gate của TC-UNIT-001 (`partialWordDoesNotMatchAllergenToken`) |
| TC-UNIT-005 (giá đóng băng) | Có test, đổi mã | TC-SVC-021 trong `ExtraFbServiceImplTest` |
| TC-UNIT-006 | Có test | `KitchenCutoffUtilTest` (tài liệu ghi `KitchenCutoffPolicyTest`) |
| TC-UNIT-007 | Có test | `MealOrderStatusTest` — đã cập nhật cho v1.6 |
| TC-UNIT-008 | Một phần | `MealPlanUtilTest` chỉ có TC-UNIT-008b |
| TC-UNIT-009 (DTO bếp không có trường định danh) | Không có file `KitchenDtoPrivacyTest` | Dashboard tối thiểu hoá dữ liệu được kiểm ở TC-SVC-013 |
| TC-UNIT-010 | Có test, đổi mã | TC-SVC-008 |
| TC-UNIT-011 | Có test, đổi mã | TC-SVC-006 |
| TC-UNIT-012 | Có test, đổi mã | TC-SVC-010 |
| TC-UNIT-013 (callback sai chữ ký) | **Không còn áp dụng** | Bỏ trả ngay từ v1.3 |
| TC-UNIT-014 | Có test, đổi mã | TC-SVC-007 |
| TC-UNIT-015 (bữa không thuộc gói, `M4-008`) | **Chưa thấy test** | — |
| TC-INT-001 … TC-INT-010 | Chưa có file `*IT.java` chạy trên SQL Server | Hành vi gần tương ứng ở mức Service: TC-SVC-021/022 (đơn + folio một transaction), TC-SVC-014 (gom dashboard), TC-SVC-024 (audit READ cùng transaction) |
| TC-INT-005 (phần `Pending Payment`), TC-INT-006, TC-INT-007 | **Không còn áp dụng** | Bỏ trả ngay từ v1.3 |
| TC-E2E-001 … TC-E2E-007 | Chưa có `FnbEndpointsE2E` | Thư mục `test-report/playwright` chưa có kịch bản riêng cho `/fnb/*` |
| TC-E2E-006 (giả mạo callback thanh toán) | **Không còn áp dụng** | Bỏ trả ngay từ v1.3 |

### 0.3. Test có trong code nhưng chưa có trong §4

| Mã trong code | Nội dung |
| --- | --- |
| TC-SVC-001 … TC-SVC-018 | UC16: lọc theo hồ sơ của chính tài khoản, món không hợp hiện mờ kèm lý do, không có hồ sơ, không có phòng, ngày check-out, lật tuần, giờ chốt, lưu / sửa / huỷ đơn, rollback cả ngày khi có món không an toàn, validation, món cũ không còn chọn được. UC17/UC18/UC20: dashboard tối thiểu hoá, gom theo bữa và món, luồng trạng thái, luật chuyển trạng thái, đọc mã `MO-` / `EX-` |
| TC-SVC-020 … TC-SVC-023 | UC19 chỉ cộng vào phòng (xem §0.1) |
| TC-SVC-024 | Bếp đọc `health_profile` và ghi audit READ trong cùng transaction |
| TC-SVC-025 … TC-SVC-029 | D6: hồ sơ người đi cùng chỉ cảnh báo, ghi chú `[D6]`, cờ người đi cùng trên thẻ bếp |
| TC-SVC-027 (`kitchenRolesAreSeparated`) | Phân quyền Chef / F&B Staff / Admin, sai vai trò → `M4-004` |
| TC-SVC-031 | v1.6: F&B Staff ghi nhận `Delivered → Returned` kèm lý do; Chef không được ghi |

### 0.4. Khoảng trống cần bổ sung

| # | Khoảng trống | Ghi chú |
| --- | --- | --- |
| G1 | Chưa có test cho `M4-008` (bữa không thuộc gói), `M4-014` (trưa hoặc tối), `M4-015` (phải chọn villa), `M4-016` (bữa đã chọn ở villa khác), `M4-017` (hết cửa sổ sửa/huỷ ở mức Service) | Không tìm thấy các mã này trong thư mục `test` |
| G2 | Mã `TC-SVC-027` bị dùng **hai lần** trong `MealOrderServiceImplTest` (`kitchenRolesAreSeparated` và `companionProfileDoesNotReplaceOwnProfile`) | Nên đổi một trong hai sang mã khác |
| G3 | Chưa có test tích hợp trên SQL Server và test E2E cho `/fnb/*` | TC-INT và TC-E2E của tài liệu này chưa được hiện thực |
| G4 | Thanh tình trạng món phía khách hiển thị "Đã trả lại" (sửa 2026-11-11) chưa có test tự động | Chỉ kiểm tra tay trên trình duyệt |

---

## 1. Thông tin Module

| Field                           | Value                                                                                                                                                                                                     |
| ------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Feature / Gap ID**      | `M4-ALL` (UC16–UC20)                                                                                                                                                                                   |
| **Module**                | Module 4 — Dietary F&B Management (Food & Beverage Operations)                                                                                                                                           |
| **Spec gốc**             | `GRANDHAVEN-M4-IMP-002`                                                                                                                                                                                 |
| **Priority**              | 🔴 P0 (UC16, UC17, UC20 — an toàn thực phẩm và dữ liệu sức khoẻ) · 🟠 P1 (UC18, UC19)                                                                                                           |
| **Data Classification**   | `Sensitive-PII`                                                                                                                                                                                         |
| **Compliance Scope**      | NĐ 356/2025 (đồng ý, mã hoá, tối thiểu hoá) · GDPR Art. 5.1(c), Art. 7                                                                                                                          |
| **Upstream Dependencies** | Module 1 (`health_profile`, `menu_item`, `RoleName`), Module 2 (`RoomBookingDao.findActiveStayForGuest`), Module 5 (`FolioDao`, `FolioLineItemDao`, `PaymentDao`, `PaymentGatewayClient`) |
| **Downstream Consumers**  | Module 5 UC21/UC22/UC24                                                                                                                                                                                   |

### 1.1 AI Generation Context (CASE 2.0)

| Field                          | Value                                                                |
| ------------------------------ | -------------------------------------------------------------------- |
| **AI Assisted?**         | `Yes`                                                              |
| **Constraint Source**    | `GRANDHAVEN-M4-IMP-002` §17.2, `ADR-001 §AI Prompt Constraint` |
| **Constraints Injected** | C1–C9 (§17.1 của spec)                                            |
| **Model**                | Claude (claude-opus-5-5)                                             |
| **Trust Level**          | `T2 → T3 (pending Red Gate)`                                      |

---

## 2. Logic Issues Resolved

> Test encode **hành vi đã sửa**. Chi tiết đầy đủ ở §0.3 của spec.

| #   | Spec gốc                              | Thực tế                                 | Fix áp dụng trong test                                                                                                   |
| --- | -------------------------------------- | ----------------------------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| L1  | UC16 ngầm 1 tài khoản = 1 phòng    | D5: mỗi tài khoản tự đặt            | TC-UNIT-011, TC-INT-002, TC-INT-009 kiểm tra theo`ordered_by_guest_profile_id`                                          |
| L2  | Lọc theo "guest's profile"            | D6: chỉ hồ sơ tài khoản đăng nhập | TC-UNIT-001/002 dùng hồ sơ của**G-101**, không phải người đặt phòng; TC-UNIT-012 kiểm tra dòng `[D6]` |
| L3  | UC19 chỉ cộng vào phòng            | D-PAY: thêm trả ngay                    | TC-INT-006, TC-INT-007, TC-UNIT-013, TC-E2E-006                                                                            |
| L4  | Trạng thái đơn không thống nhất | Máy trạng thái §6.4                   | TC-UNIT-007                                                                                                                |
| L6  | UC20 chỉ`FOOD_ALLERGY`              | Bếp nhận thêm`DIETARY_PREFERENCE`    | TC-INT-001 kỳ vọng**cả hai** loại, **không** `PHYSICAL_CONDITION`                                       |
| L7  | Figma hiện tên khách cho bếp       | ADR-M4-008                                | TC-UNIT-009, TC-E2E-002                                                                                                    |
| L10 | `payment_type` chỉ `Refund`       | DEP-3 mở thêm`Point of Use`           | TC-INT-006 chạy**sau** M4-MIG-001                                                                                   |
| L11 | Bản 001 tăng`folio.total_extra_fb` | Chỉ INSERT dòng folio                   | TC-INT-003 kỳ vọng các cột tổng của`folio` **không đổi**                                                  |

---

## 3. Test Design Specification

### TDS-01 — Scope

```
Module 4 — các tầng được kiểm thử:
├── Pure logic (không DB, không mock)      MenuSafetyFilter, KitchenCutoffPolicy, MealPlanPolicy, MealOrderStatus
├── Service (Mockito mock DAO, Clock cố định) MealOrderServiceImpl, ExtraFbServiceImpl
├── DAO (SQL Server TheGrandHaven_Test)      HealthProfileDaoImpl (phần M4), DailyMealOrderDaoImpl, ExtraFbOrderDaoImpl
├── Integration (Service + DAO thật + DB)     transaction, unique, idempotency, audit
└── E2E / Security (HTTP vào Tomcat test)     phân quyền, IDOR, XSS, SQLi, giả mạo giá / callback
```

**Công cụ:** JUnit 5.10, Mockito 5, `java.time.Clock.fixed()`, JDBC tới `TheGrandHaven_Test`, HttpClient của JDK 17 cho E2E. Thư mục test NetBeans: `05-Development/TheGrandHeaven/test/` *(tên thư mục project hiện là `TheGrandHeaven`)*.

### TDS-02 — Test Basis

| Source                                     | Items Derived                                                      |
| ------------------------------------------ | ------------------------------------------------------------------ |
| UC16 (bước 1–5, AF16-1, EF16-1, EF16-2) | Lọc thực đơn, cutoff, sửa đơn, hồ sơ trống               |
| UC17 (bước 1–4)                         | Gom theo bữa / món, cảnh báo theo đơn                        |
| UC18                                       | Chuyển trạng thái                                               |
| UC19 + D-PAY                               | ROOM, PAY_AT_USE, folio, payment                                   |
| UC20 + BR-03/04/05                         | 3 mệnh đề SQL, không bệnh lý, không tên                    |
| ADR-M4-001…008                            | Ràng buộc kiến trúc                                            |
| NĐ 356/2025                               | Đồng ý (`consent_given = 1`), không log dữ liệu sức khoẻ |
| Spec §5.2.3, §6.4, §10                  | SQL, máy trạng thái, mã lỗi                                   |

### TDS-03 — Test Conditions and Coverage Items

| Condition ID | Điều kiện                                                        | Coverage Item                                         | Test Cases                                                  |
| ------------ | ------------------------------------------------------------------- | ----------------------------------------------------- | ----------------------------------------------------------- |
| TC-COND-001  | Món chứa chất khách dị ứng không bao giờ hiện              | `MenuSafetyFilter.filter()`                         | TC-UNIT-001, TC-UNIT-003                                    |
| TC-COND-002  | Chế độ ăn là điều kiện bắt buộc                           | `MenuSafetyFilter.filter()`                         | TC-UNIT-002                                                 |
| TC-COND-003  | Hồ sơ trống → toàn bộ + cảnh báo                            | `MenuSafetyFilter.filter()`                         | TC-UNIT-004                                                 |
| TC-COND-004  | Đóng nhận đơn đúng thời điểm cutoff                       | `KitchenCutoffPolicy.isOpen()`, `saveSelection()` | TC-UNIT-006, TC-UNIT-014                                    |
| TC-COND-005  | Chỉ chuyển trạng thái hợp lệ                                  | `MealOrderStatus`, `updateStatus()`               | TC-UNIT-007, TC-INT-010                                     |
| TC-COND-006  | Bữa ngoài gói không đặt qua UC16                              | `MealPlanPolicy`, `getFilteredMenu()`             | TC-UNIT-008, TC-UNIT-015                                    |
| TC-COND-007  | Giá / tổng tiền chỉ từ DB                                      | `ExtraFbServiceImpl.placeOrder()`                   | TC-UNIT-005, TC-E2E-005                                     |
| TC-COND-008  | Bếp không thấy bệnh lý, tên khách                            | `HealthProfileDaoImpl`, DTO bếp                    | TC-UNIT-009, TC-INT-001, TC-E2E-002                         |
| TC-COND-009  | 1 đơn / tài khoản / bữa / ngày                                | `saveSelection()`, unique index                     | TC-UNIT-011, TC-INT-002                                     |
| TC-COND-010  | Đơn ROOM luôn đi cùng dòng folio                              | `placeOrder()`                                      | TC-INT-003                                                  |
| TC-COND-011  | Trả ngay: chỉ ghi sổ sau khi SYS-01 xác nhận, idempotent       | `completePayment()`                                 | TC-UNIT-013, TC-INT-005, TC-INT-006, TC-INT-007, TC-E2E-006 |
| TC-COND-012  | Ghi audit khi bếp đọc dữ liệu sức khoẻ, không có nội dung | `getPrepDashboard()`                                | TC-INT-008                                                  |
| TC-COND-013  | Khách chỉ thao tác đơn của mình                              | `findByIdAndGuest()`                                | TC-E2E-003                                                  |
| TC-COND-014  | Món không an toàn gửi giả mạo bị từ chối                   | `saveSelection()`                                   | TC-UNIT-010                                                 |
| TC-COND-015  | D6: đặt nhiều suất gắn cờ cho bếp                            | `saveSelection()`                                   | TC-UNIT-012                                                 |
| TC-COND-016  | Thành viên nhóm đặt món vào đúng phòng                    | `findActiveStayForGuest()`                          | TC-INT-009                                                  |
| TC-COND-017  | Phân quyền URL, chống SQLi / XSS                                 | `AuthFilter`, JSP                                   | TC-E2E-004, TC-E2E-007                                      |

### TDS-04 — Test Techniques

| Technique (ISO 29119-4)  | Áp dụng                                                                                               | Lý do                                            |
| ------------------------ | ------------------------------------------------------------------------------------------------------- | ------------------------------------------------- |
| Equivalence Partitioning | Hồ sơ: chỉ dị ứng / chỉ chế độ ăn / cả hai / trống; chế độ thanh toán ROOM / PAY_AT_USE | Mỗi lớp cho kết quả lọc / ghi sổ khác nhau |
| Boundary Value Analysis  | Cutoff (−1s, 0s, +1s);`quantity` (0, 1, 10, 11); `specialInstructions` (500, 501 ký tự)          | Lỗi`<` / `<=` là lỗi phổ biến nhất      |
| State Transition Testing | `MealOrderStatus` (6 trạng thái, 36 cặp)                                                           | Bảng đầy đủ hợp lệ / không hợp lệ       |
| Decision Table           | `consent_given` × `is_deleted` × `data_category` (2×2×3 = 12 tổ hợp)                        | Chứng minh chỉ 2/12 tổ hợp tới bếp          |
| Error Guessing           | Giả mạo giá, callback không chữ ký, IDOR,`<script>`, `' OR 1=1 --`                            | Vector tấn công thực tế                       |
| Concurrency              | 2 luồng lưu cùng bữa; 2 callback cùng`txnRef`                                                    | Unique / idempotency                              |

### TDS-05 — Test Data Requirements (SYNTHETIC)

| Fixture ID | Type                         | Value                                                                                                                                                                                                                                                                                                                                   | Mục đích                                  |
| ---------- | ---------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- |
| `FX-001` | DB seed`menu_item`         | Bảng FX-001 bên dưới                                                                                                                                                                                                                                                                                                                | Thực đơn                                  |
| `FX-002` | DB seed`health_profile`    | Bảng FX-002 bên dưới                                                                                                                                                                                                                                                                                                                | Hồ sơ dị ứng / chế độ ăn / bệnh lý |
| `FX-003` | DB seed lưu trú            | `booking` B-1 (G-101, gói Full Board, 2026-10-20 → 2026-10-24); `room_booking` RB-1 villa `V-101` `Checked-In`; `folio` F-1 `Open`; G-102 gắn vào RB-1 (DEP-4); G-103 cũng gắn vào RB-1 (không có hồ sơ); G-104: RB-2 villa `V-102`, `folio` F-2 `Finalized`; G-105: booking `Confirmed`, chưa check-in | Phòng, folio                                |
| `FX-004` | `Clock`                    | `Clock.fixed(Instant.parse("2026-10-21T02:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"))` = 09:00 giờ VN                                                                                                                                                                                                                                   | Thời gian cố định                        |
| `FX-005` | Cấu hình                   | `fnb.serve.breakfast=07:00`, `lunch=12:00`, `dinner=18:30`, `fnb.cutoff.minutes=120`, `fnb.payment.timeoutMinutes=15`                                                                                                                                                                                                         | Cutoff: B 05:00, L 10:00, D 16:30            |
| `FX-006` | Stub`PaymentGatewayClient` | `verifyCallback`: `vnp_SecureHash=VALID` → `valid=true`; khác → `valid=false`; `vnp_ResponseCode=00` → `success=true`                                                                                                                                                                                                   | SYS-01 giả lập                             |
| `FX-007` | Tài khoản                  | `account` 101 (G-101), 102 (G-102), 103 (G-103), 104 (G-104), 105 (G-105), 201 (Chef, role `Chef`), 301 (Receptionist), 401 (Manager)                                                                                                                                                                                               | Phân quyền                                 |

**FX-001 — `menu_item`**

| id | item_name            | meal_type  | price | allergens       | dietary_tags                       | is_available |
| -- | -------------------- | ---------- | ----- | --------------- | ---------------------------------- | ------------ |
| 11 | Pad Thai             | Lunch      | 14.00 | `Peanut, Egg` | ``                                 | 1            |
| 12 | Charred Pumpkin Bowl | Lunch      | 16.00 | `Tree Nut`    | `Vegan, Vegetarian`              | 1            |
| 13 | Garden Salad         | Lunch      | 12.00 | ``              | `Vegan, Vegetarian, Gluten-Free` | 1            |
| 14 | Reef Fish            | Lunch      | 22.00 | `Fish`        | ``                                 | 1            |
| 15 | Prawn Curry          | Lunch      | 20.00 | `Shellfish`   | ``                                 | 1            |
| 16 | Tofu Stir-fry        | Lunch      | 15.00 | `Soy`         | `Vegan, Vegetarian`              | **0**  |
| 21 | Coconut Chia         | Breakfast  | 9.00  | `Tree Nut`    | `Vegan, Vegetarian`              | 1            |
| 31 | Fresh Coconut        | A-la-carte | 6.50  | ``              | `Vegan, Vegetarian`              | 1            |
| 34 | Cheese Platter       | A-la-carte | 18.00 | `Milk`        | `Vegetarian`                     | 1            |
| 35 | Shrimp Skewers       | A-la-carte | 15.00 | `Shellfish`   | ``                                 | 1            |

**FX-002 — `health_profile`**

| guest | data_category      | condition_name  | severity | consent_given | is_deleted  | Ghi chú                                     |
| ----- | ------------------ | --------------- | -------- | ------------- | ----------- | -------------------------------------------- |
| G-101 | FOOD_ALLERGY       | Shellfish       | Severe   | 1             | 0           | Bếp phải thấy                             |
| G-101 | DIETARY_PREFERENCE | Vegetarian      | —       | 1             | 0           | Bếp phải thấy                             |
| G-101 | PHYSICAL_CONDITION | Lower back pain | Moderate | 1             | 0           | **Bếp không bao giờ được thấy** |
| G-102 | FOOD_ALLERGY       | Peanut          | Severe   | 1             | 0           | Bếp phải thấy                             |
| G-102 | FOOD_ALLERGY       | Sesame          | Mild     | **0**   | 0           | Không đồng ý → ẩn (BR-04)              |
| G-102 | FOOD_ALLERGY       | Egg             | Mild     | 1             | **1** | Đã xoá → ẩn (BR-05)                     |
| G-103 | —                 | —              | —       | —            | —          | Không có hồ sơ                           |

**Script seed:** `test/resources/m4_fixture.sql` — tạo FX-001…FX-003, FX-007 với `SET IDENTITY_INSERT`. Mỗi test integration chạy trong transaction và **rollback** ở `@AfterEach` (trừ test đồng thời, xoá dữ liệu theo id).

---

## 4. Test Case Specification

> **TC ID:** `M4-TC-<loại>-<NNN>` viết tắt `TC-UNIT-NNN`, `TC-INT-NNN`, `TC-E2E-NNN` cho khớp spec §13.
> **Status:** 🔴 Not written / 🟡 Written-failing / 🟢 Passing

### Props Isolation Boilerplate (CASE 2.0 — BẮT BUỘC)

> Mỗi test tạo instance mới qua factory. Không có biến dùng chung bị sửa giữa các test (chống AP-AI-002 Green-from-Birth).

```java
package com.grandhaven.service.impl;

import com.grandhaven.model.HealthProfile;
import com.grandhaven.model.MenuItem;
import java.math.BigDecimal;
import java.util.List;

/** Factory du lieu SYNTHETIC — dong bo voi FX-001, FX-002. Moi lan goi tra object MOI. */
final class M4Fixtures {
    private M4Fixtures() {}

    static MenuItem item(int id, String name, String mealType, String price,
                         String allergens, String tags, boolean available) {
        MenuItem m = new MenuItem();
        m.setMenuItemId(id);
        m.setItemName(name);
        m.setMealType(mealType);
        m.setPrice(new BigDecimal(price));
        m.setAllergens(allergens);
        m.setDietaryTags(tags);
        m.setAvailable(available);
        return m;
    }

    static List<MenuItem> lunchMenu() {   // FX-001, chi bua trua
        return List.of(
            item(11, "Pad Thai", "Lunch", "14.00", "Peanut, Egg", "", true),
            item(12, "Charred Pumpkin Bowl", "Lunch", "16.00", "Tree Nut", "Vegan, Vegetarian", true),
            item(13, "Garden Salad", "Lunch", "12.00", "", "Vegan, Vegetarian, Gluten-Free", true),
            item(14, "Reef Fish", "Lunch", "22.00", "Fish", "", true),
            item(15, "Prawn Curry", "Lunch", "20.00", "Shellfish", "", true),
            item(16, "Tofu Stir-fry", "Lunch", "15.00", "Soy", "Vegan, Vegetarian", false));
    }

    static HealthProfile hp(String category, String name) {
        HealthProfile h = new HealthProfile();
        h.setDataCategory(category);
        h.setConditionName(name);
        h.setConsentGiven(true);
        h.setDeleted(false);
        return h;
    }

    static List<HealthProfile> profileG101() {   // DAO Q-OWN da loc PHYSICAL_CONDITION
        return List.of(hp("FOOD_ALLERGY", "Shellfish"), hp("DIETARY_PREFERENCE", "Vegetarian"));
    }

    static List<HealthProfile> profileG102() {
        return List.of(hp("FOOD_ALLERGY", "Peanut"));
    }
}
```

---

### UNIT TESTS

### TC-UNIT-001 — Loại món chứa chất khách dị ứng

**Severity:** `CRITICAL` · **Legal:** NĐ 356/2025 (an toàn khách) · **Feature Under Test:** `MenuSafetyFilter.filter()`
**Test File:** `test/com/grandhaven/service/impl/MenuSafetyFilterTest.java`
**TDD Phase:** 🔴 RED · **Condition Ref:** TC-COND-001
**Oracle Source:** UC16 bước 2 ("filters out unsafe menu items"), ADR-M4-007

**Preconditions:** FX-001 (lunch), hồ sơ G-102 (`Peanut`).

**Steps:** filter(lunchMenu(), DietProfile.of(profileG102()))

**Expected (PASS):**

- `safeItems` id = `{12, 13, 14, 15}` theo đúng thứ tự đầu vào
- `removedCount = 1` (chỉ món 11; món 16 hết hàng **không** tính vào `removedCount`)
- Món 12 (`Tree Nut`) **vẫn hiện** — `Peanut` ≠ `Tree Nut`, không suy diễn
- `profileComplete = true`

**Expected (FAIL — dấu hiệu lỗi):** món 11 có trong kết quả; hoặc món 12 bị ẩn (so khớp chuỗi con `"nut"`).

```java
@Test
void removesItemsContainingGuestAllergen() {
    FilterResult r = new MenuSafetyFilter().filter(M4Fixtures.lunchMenu(),
            DietProfile.of(M4Fixtures.profileG102()));
    assertEquals(List.of(12, 13, 14, 15), ids(r.safeItems()));   // Oracle: UC16 buoc 2
    assertEquals(1, r.removedCount());                            // Oracle: ADR-M4-007
    assertTrue(r.profileComplete());
}
```

**Implementation Note:** so khớp theo **token**, không dùng `String.contains()`.

---

### TC-UNIT-002 — Chế độ ăn là điều kiện bắt buộc

**Severity:** `HIGH` · **Feature:** `MenuSafetyFilter.filter()` · **Condition:** TC-COND-002
**Oracle:** UC16 mô tả ("vegan meals only"), ADR-M4-007

**Preconditions:** FX-001 (lunch), hồ sơ G-101 (`Shellfish` + `Vegetarian`).

**Expected (PASS):**

- `safeItems` = `{12, 13}`
- `removedCount = 3` (11 và 14 thiếu tag `Vegetarian`; 15 chứa `Shellfish` và thiếu tag)
- Món 16 hết hàng → không có, không tính

**Expected (FAIL):** món 11 hoặc 14 xuất hiện (bỏ qua preference); món 15 xuất hiện.

---

### TC-UNIT-003 — Chuẩn hoá token

**Severity:** `HIGH` · **Feature:** `MenuSafetyFilter.tokens()` · **Technique:** EP + BVA · **Oracle:** ADR-M4-007

| Input                           | Expected`Set<String>`                                         |
| ------------------------------- | --------------------------------------------------------------- |
| `" Peanut ,egg,, SHELLFISH "` | `{"peanut", "egg", "shellfish"}`                              |
| `"Tree  Nut"` (2 dấu cách)  | `{"tree nut"}`                                                |
| `""`                          | `{}`                                                          |
| `null`                        | `{}` (không ném `NullPointerException`)                   |
| `"Peanuts"`                   | `{"peanuts"}` — **không** tự đổi thành `peanut` |

Viết dạng `@ParameterizedTest @MethodSource`.

---

### TC-UNIT-004 — Hồ sơ trống: toàn bộ thực đơn + cảnh báo (EF16-1)

**Severity:** `MEDIUM` · **Oracle:** EF16-1

**Preconditions:** FX-001 (lunch), hồ sơ G-103 = `List.of()`.

**Expected (PASS):** `safeItems` = `{11, 12, 13, 14, 15}` (món 16 hết hàng vẫn bị loại); `removedCount = 0`; `profileComplete = false`.

**Expected (FAIL):** danh sách rỗng; hoặc `profileComplete = true`.

---

### TC-UNIT-005 — Giá đóng băng và tổng tiền tính phía server

**Severity:** `CRITICAL` · **CWE:** CWE-602 (Client-Side Enforcement of Server-Side Security)
**Feature:** `ExtraFbServiceImpl.placeOrder()` với mock DAO · **Oracle:** ADR-M4-004, Invariant I1

**Preconditions:** Mock `MenuItemDao.findByIds` trả FX-001 món 31 (`6.50`), 34 (`18.00`); mock `RoomBookingDao.findActiveStayForGuest(101)` trả RB-1; mock `FolioDao.findOpenByRoomBookingForUpdate` trả F-1; hồ sơ G-101 (Vegetarian) — món 31, 34 đều có tag `Vegetarian`, không chứa Shellfish.

**Steps:** `placeOrder(101, 101, req(items=[{31,2},{34,1}], mode=ROOM))`

**Expected (PASS):**

- `ExtraFbOrderDao.insert` nhận `totalAmount = 31.00` (2 × 6.50 + 1 × 18.00), scale 2
- `insertItems` nhận `itemPriceAtOrder` = `6.50`, `18.00`
- `FolioLineItemDao.insertM4Charge` nhận `amount = 31.00`, `chargeType = "EXTRA_FB"`, `sourceModule = "M4"`
- Kết quả `status = "Ordered"`, `paymentMode = ROOM`, `paymentUrl = null`

```java
@Test
void totalIsComputedFromDatabasePrices() throws Exception {
    when(menuItemDao.findByIds(any(), eq(Set.of(31, 34)))).thenReturn(Map.of(
            31, M4Fixtures.item(31, "Fresh Coconut", "A-la-carte", "6.50", "", "Vegan, Vegetarian", true),
            34, M4Fixtures.item(34, "Cheese Platter", "A-la-carte", "18.00", "Milk", "Vegetarian", true)));
    // ... stub stay, folio, profile ...
    ExtraFbOrderResponse res = service.placeOrder(101, 101, request(PaymentMode.ROOM, line(31, 2), line(34, 1)));

    ArgumentCaptor<ExtraFbOrder> order = ArgumentCaptor.forClass(ExtraFbOrder.class);
    verify(extraFbOrderDao).insert(any(), order.capture());
    assertEquals(new BigDecimal("31.00"), order.getValue().getTotalAmount());   // Oracle: ADR-M4-004, I1
    assertEquals("Ordered", res.getStatus());
}
```

**Expected (FAIL):** tổng tiền khác `31.00`; hoặc có cách truyền giá qua `ExtraFbOrderRequest` (DTO **không được có** field giá).

---

### TC-UNIT-006 — Cutoff: biên đúng thời điểm là đã đóng

**Severity:** `HIGH` · **Feature:** `KitchenCutoffPolicy.isOpen()` · **Technique:** BVA · **Oracle:** AF16-1, EF16-2, ADR-M4-003

**Preconditions:** FX-005 (Lunch phục vụ 12:00, cutoff 120 phút → 10:00).

| `date`   | `mealTime` | `now`             | Expected                  |
| ---------- | ------------ | ------------------- | ------------------------- |
| 2026-10-21 | LUNCH        | 2026-10-21T09:59:59 | `true`                  |
| 2026-10-21 | LUNCH        | 2026-10-21T10:00:00 | **`false`**       |
| 2026-10-21 | LUNCH        | 2026-10-21T10:00:01 | `false`                 |
| 2026-10-22 | LUNCH        | 2026-10-21T11:00:00 | `true` (bữa ngày mai) |
| 2026-10-21 | BREAKFAST    | 2026-10-21T04:59:59 | `true`                  |
| 2026-10-21 | DINNER       | 2026-10-21T16:30:00 | `false`                 |

**Expected (FAIL):** dòng 2 trả `true` (dùng `<=` hoặc `isAfter` sai chiều).

---

### TC-UNIT-007 — Máy trạng thái `MealOrderStatus`

**Severity:** `HIGH` · **Technique:** State Transition (bảng đầy đủ 6 × 6) · **Oracle:** spec §6.4

Chuyển tiếp **hợp lệ** (mọi cặp khác phải trả `false`):

| Từ                          | Sang                         |
| ---------------------------- | ---------------------------- |
| `Pending Payment`          | `Ordered`, `Cancelled`   |
| `Ordered`                  | `Preparing`, `Cancelled` |
| `Preparing`                | `Ready for Delivery`       |
| `Ready for Delivery`       | `Delivered`                |
| `Delivered`, `Cancelled` | *(không có)*             |

Bổ sung:

- `fromDbValue("Ready for Delivery")` = `READY_FOR_DELIVERY`; `fromDbValue("ready for delivery")` cũng hợp lệ (không phân biệt hoa thường)
- `fromDbValue("Accepted")` ném `IllegalArgumentException` (L4 — trạng thái Figma bị loại)
- `READY_FOR_DELIVERY.toDbValue()` = `"Ready for Delivery"` (có dấu cách)

**Expected (FAIL):** có code dùng `MealOrderStatus.valueOf(dbValue)` (sẽ ném lỗi với `"Ready for Delivery"`).

---

### TC-UNIT-008 — Gói ăn ↔ bữa

**Severity:** `MEDIUM` · **Feature:** `MealPlanPolicy.includes()` · **Oracle:** L9

| plan                      | BREAKFAST |      LUNCH      | DINNER |
| ------------------------- | :-------: | :-------------: | :----: |
| `Full Board`            |   true   |      true      |  true  |
| `Half Board`            |   true   | **false** |  true  |
| `Bed & Breakfast`       |   true   |      false      | false |
| `full board` (thường) |   true   |      true      |  true  |
| `Unknown Plan`          |   false   |      false      | false |
| `null`                  |   false   |      false      | false |

---

### TC-UNIT-009 — DTO bếp không có trường định danh

**Severity:** `CRITICAL` · **CWE:** CWE-359 (Exposure of Private Personal Information)
**Feature:** `KitchenOrderCard`, `KitchenOrderDetailResponse` · **Oracle:** ADR-M4-008, RBAC matrix

**Steps:** dùng reflection `getDeclaredFields()` trên hai class.

**Expected (PASS):** không có field tên (không phân biệt hoa thường) thuộc tập `{fullName, guestName, email, phone, guestProfileId, accountId}`. Có field `villaNumber`, `orderCode`, `foodAllergies`, `dietaryPreferences`.

**Expected (FAIL):** ai đó thêm `guestName` để hiển thị như Figma.

---

### TC-UNIT-010 — Món không an toàn trong request bị từ chối

**Severity:** `CRITICAL` · **CWE:** CWE-602 · **Feature:** `MealOrderServiceImpl.saveSelection()` · **Oracle:** M4-010, C3

**Preconditions:** FX-004 (09:00, Lunch còn mở); hồ sơ G-101; menu trưa FX-001.

**Steps:** `saveSelection(101, 101, req(2026-10-21, LUNCH, items=[{15,1}]))` — món 15 chứa `Shellfish`.

**Expected (PASS):** `BusinessException` mã `M4-010`; `DailyMealOrderDao.insert` và `replaceItems` **không** được gọi; connection rollback.

---

### TC-UNIT-011 — Lần lưu thứ hai cho cùng bữa là sửa đơn

**Severity:** `HIGH` · **Oracle:** ADR-M4-005, AF16-1

**Preconditions:** mock `findActiveByGuestAndMeal(conn, 101, 2026-10-21, LUNCH)` trả đơn id 88 trạng thái `Ordered`.

**Steps:** `saveSelection(101, 101, req(…, items=[{13,1}]))`

**Expected (PASS):** `insert` **không** được gọi; `replaceItems(conn, 88, [13×1 @ 12.00])` được gọi đúng 1 lần; response `mealOrderId = 88`.

**Biến thể:** đơn 88 đang `Preparing` → `M4-007`, không ghi gì.

---

### TC-UNIT-012 — `quantity > 1` gắn cờ D6 cho bếp

**Severity:** `HIGH` · **Oracle:** ADR-M4-005 (D6)

| Request                                                          | `specialInstructions` đầu vào | Expected lưu xuống DAO                                                                                |
| ---------------------------------------------------------------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------- |
| `{13, 1}`                                                      | `"No onion"`                     | `"No onion"`                                                                                          |
| `{13, 2}`                                                      | `"No onion"`                     | `"No onion\n[D6] Có suất cho người không có tài khoản — bếp hỏi trực tiếp về dị ứng"` |
| `{13, 2}` (lưu lại lần 2, ghi chú đã có dòng `[D6]`) | giữ nguyên                       | dòng`[D6]` xuất hiện **đúng 1 lần**                                                       |
| `{13, 2}`                                                      | `null`                           | chỉ dòng`[D6]`                                                                                      |

---

### TC-UNIT-013 — Callback sai chữ ký

**Severity:** `CRITICAL` · **CWE:** CWE-345 (Insufficient Verification of Data Authenticity) · **Oracle:** ADR-M4-006

**Steps:** `completePayment(PaymentCallback{valid=false, txnRef="EX-57-1"})`

**Expected (PASS):** `BusinessException` `M4-012`; `verifyNoInteractions(extraFbOrderDao, folioDao, folioLineItemDao, paymentDao)`.

---

### TC-UNIT-014 — Lưu sau cutoff bị chặn ở Service

**Severity:** `HIGH` · **Oracle:** EF16-2

**Preconditions:** `Clock` = 2026-10-21T10:00:00 (+07).

**Expected (PASS):** `saveSelection(… LUNCH …)` ném `M4-002`; không mở connection ghi.

---

### TC-UNIT-015 — Bữa không thuộc gói

**Severity:** `MEDIUM` · **Oracle:** L9, M4-008

**Preconditions:** stay của G-101 có `included_meal_plan = "Half Board"`.

**Expected (PASS):** `getFilteredMenu(101, 2026-10-21, LUNCH)` ném `M4-008`.

---

### SECURITY TEST CASES (Integration + E2E)

### TC-INT-001 — ⭐ Truy vấn bếp chỉ trả đúng 2 loại dữ liệu, theo người đặt đơn

**Severity:** `CRITICAL` · **OWASP:** A01:2021 Broken Access Control · **CWE:** CWE-359
**Legal:** NĐ 356/2025; GDPR Art. 5.1(c) · **Feature:** `HealthProfileDaoImpl.findKitchenSafeByOrderDate()`
**Test File:** `test/com/grandhaven/dao/impl/HealthProfileDaoImplIT.java` · **Technique:** Decision Table (12 tổ hợp)

**Preconditions:** M4-MIG-001 đã chạy trên `TheGrandHaven_Test`; FX-002, FX-003; hai đơn trưa 2026-10-21: `MO-A` (người đặt G-101), `MO-B` (người đặt G-102), cùng phòng RB-1.

**Steps:** `findKitchenSafeByOrderDate(2026-10-21)`

**Expected (PASS):**

- `MEAL:<MO-A>` → `{FOOD_ALLERGY: Shellfish (Severe), DIETARY_PREFERENCE: Vegetarian}`
- `MEAL:<MO-B>` → `{FOOD_ALLERGY: Peanut (Severe)}` — **không** có `Sesame` (consent 0), **không** có `Egg` (đã xoá)
- Không có phần tử nào mang `Lower back pain` hay `PHYSICAL_CONDITION`
- Không có cột / trường `notes_encrypted` trong `KitchenDietFlag`
- Cảnh báo của `MO-B` **không** chứa Shellfish (không gộp theo phòng — ADR-M4-005)

**Expected (FAIL — lỗ hổng):** xuất hiện `Lower back pain`; hoặc hồ sơ G-101 xuất hiện trong `MO-B` (join theo `booking.guest_profile_id`).

---

### TC-E2E-002 — ⭐ HTML dashboard bếp không chứa bệnh lý và tên khách

**Severity:** `CRITICAL` · **OWASP:** A01:2021 · **Feature:** `GET /fnb/chef/dashboard`, `GET /fnb/chef/order?ref=MO-A`

**Preconditions:** như TC-INT-001; đăng nhập account 201 (Chef).

**Steps:** lấy HTML hai trang.

**Expected (PASS):** HTML **không** chứa `Lower back pain`, `PHYSICAL`, tên đầy đủ của account 101/102, email; **có** `V-101`, `MO-`, `Shellfish`, `Peanut`, `Vegetarian`.

**Expected (FAIL):** chuỗi `Lower back pain` hoặc tên khách xuất hiện ở bất kỳ đâu, kể cả HTML comment hay thuộc tính `data-*`.

---

### TC-E2E-003 — IDOR: thao tác đơn của tài khoản khác

**Severity:** `HIGH` · **OWASP:** A01:2021 · **CWE:** CWE-639

**Preconditions:** đơn trưa id 88 của G-101.

**Steps:** đăng nhập G-102 (cùng phòng!) → `POST /fnb/meals/cancel` với `mealOrderId=88`.

**Expected (PASS):** `M4-009`; đơn 88 vẫn `Ordered`. *(Cùng phòng không có nghĩa là được sửa đơn của nhau — D5.)*

---

### TC-E2E-004 — SQL Injection và XSS

**Severity:** `HIGH` · **OWASP:** A03:2021 Injection

| Input                                             | Endpoint                | Expected                                                                            |
| ------------------------------------------------- | ----------------------- | ----------------------------------------------------------------------------------- |
| `specialInstructions=<script>alert(1)</script>` | `POST /fnb/meals`     | Lưu nguyên văn; HTML trang xác nhận và dashboard bếp hiện`&lt;script&gt;` |
| `mealTime=Lunch' OR 1=1 --`                     | `GET /fnb/meals`      | `M4-001` (enum không parse được), không lỗi SQL                             |
| `ref=MO-1;DROP TABLE menu_item`                 | `GET /fnb/chef/order` | `M4-001` / `M4-009`; bảng còn nguyên                                         |

---

### TC-E2E-005 — Giả mạo giá

**Severity:** `CRITICAL` · **CWE:** CWE-602

**Steps:** `POST /fnb/alacarte` với `menuItemId=34&quantity=1&price=0.01&totalAmount=0.01&paymentMode=ROOM`.

**Expected (PASS):** `extra_fb_order.total_amount = 18.00`; `folio_line_item.amount = 18.00`.

---

### TC-E2E-006 — Giả mạo callback thanh toán

**Severity:** `CRITICAL` · **OWASP:** A08:2021 Software and Data Integrity Failures · **CWE:** CWE-345

**Preconditions:** đơn `EX-57` `Pending Payment`, `gateway_txn_ref = 'EX-57-1'`.

**Steps:** `GET /fnb/alacarte/payment-return?vnp_TxnRef=EX-57-1&vnp_ResponseCode=00` (không có / sai `vnp_SecureHash`).

**Expected (PASS):** trang lỗi `M4-012`; đơn vẫn `Pending Payment`; không có `payment`, không có `folio_line_item` mới.

---

### TC-E2E-007 — Phân quyền URL

**Severity:** `HIGH` · **OWASP:** A01:2021

| Tài khoản        | Request                                                 | Expected                   |
| ------------------ | ------------------------------------------------------- | -------------------------- |
| Chưa đăng nhập | `GET /fnb/meals`                                      | 302 →`/auth/login`      |
| Guest 101          | `GET /fnb/chef/dashboard`                             | 403                        |
| Receptionist 301   | `GET /fnb/meals`                                      | 403                        |
| Receptionist 301   | `GET /fnb/chef/dashboard`                             | 403                        |
| Manager 401        | `GET /fnb/chef/dashboard`                             | 200                        |
| Manager 401        | `POST /fnb/chef/order-status`                         | 403                        |
| Chef 201           | `POST /fnb/chef/order-status ref=MO-A&next=Preparing` | 302, đơn →`Preparing` |

---

### INTEGRATION TEST CASES

### TC-INT-002 — Hai request song song cho cùng bữa

**Severity:** `HIGH` · **Feature:** `saveSelection()` + `UX_daily_meal_guest_slot` · **Oracle:** ADR-M4-005, I6

**Steps:** 2 luồng, `CountDownLatch` cùng bắt đầu, cùng gọi `saveSelection(101, …, 2026-10-22, LUNCH, items khác nhau)`.

**Expected (PASS):** đúng **1** dòng `daily_meal_order` khác `Cancelled` cho `(101, 2026-10-22, Lunch)`; luồng thứ hai hoặc thành công dưới dạng **sửa** (cùng id) hoặc nhận `M4-007`; không có `SQLException` lọt ra ngoài.

**DB Assertion:**

```sql
SELECT COUNT(*) FROM daily_meal_order
WHERE ordered_by_guest_profile_id = 101 AND order_date = '2026-10-22' AND meal_time = N'Lunch'
  AND order_status <> N'Cancelled';   -- Expected: 1
```

---

### TC-INT-003 — ROOM: đơn và dòng folio cùng transaction

**Severity:** `CRITICAL` · **Oracle:** ADR-M4-002, BR-02, L11

| Kịch bản                             | Expected                                                                                                                                                                                                     |
| -------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| G-101, RB-1, F-1`Open`, `[{31,2}]` | +1`extra_fb_order` `Ordered`, +1 item, +1 `folio_line_item` (`EXTRA_FB`, `M4`, `13.00`, mô tả chứa `EXTRA-<id>`); các cột `total_*` và `balance_due` của F-1 **không đổi** |
| G-104, RB-2, F-2`Finalized`          | `M4-006`; **0** dòng mới ở `extra_fb_order`, `extra_fb_order_item`, `folio_line_item`, `audit_log`                                                                                        |

**Mock strategy:** không mock — ý nghĩa test nằm ở transaction thật.

---

### TC-INT-004 — Dashboard gom đúng

**Severity:** `HIGH` · **Oracle:** UC17 bước 1, 3

**Preconditions:** ngày 2026-10-21: G-101 trưa `{13×1}`; G-102 trưa `{13×1, 14×1}`; G-101 tối `{12×1}` nhưng đã `Cancelled`; 1 đơn gọi thêm ROOM `{31×2}` `Ordered` do **G-103** đặt (không có hồ sơ → 0 cờ); 1 đơn gọi thêm `Pending Payment` `{34×1}` do G-101 đặt.

**Expected (PASS):**

- `byMeal[LUNCH].covers = 2`, `byDish = {Garden Salad: 2, Reef Fish: 1}`
- `byMeal[DINNER]` không có đơn đã huỷ
- `queue` có đơn gọi thêm `{Fresh Coconut ×2}`, **không** có đơn `Pending Payment`
- `allergyFlagCount = 3` (Shellfish + Vegetarian của MO-A, Peanut của MO-B)

---

### TC-INT-005 — Đơn `Pending Payment` và `Cancelled` không tới bếp

**Severity:** `CRITICAL` · **Oracle:** ADR-M4-006, Invariant I4

**Expected (PASS):** `findKitchenRowsByDate` của cả hai DAO không trả đơn ở hai trạng thái này; `findKitchenSafeByOrderDate` cũng không.

---

### TC-INT-006 — Trả ngay thành công

**Severity:** `CRITICAL` · **Oracle:** ADR-M4-006, Invariant I3 · **Preconditions:** M4-MIG-001 (DEP-2, DEP-3)

**Steps:**

1. `placeOrder(101, 101, [{34,1}], PAY_AT_USE)` → `status = "Pending Payment"`, `paymentUrl` khác null
2. `completePayment(PaymentCallback{valid, success, txnRef, gatewayRef="VNP123", amount=18.00})`

**Expected (PASS):**

- Sau bước 1: 0 `folio_line_item` mới, 0 `payment` mới
- Sau bước 2: đơn `Ordered`; +1 `folio_line_item` `18.00`; +1 `payment` (`Point of Use`, `Completed`, `gateway_ref = 'VNP123'`, `amount = 18.00`, cùng `folio_id`)
- Số tiền callback khác `total_amount` → `M4-012`, không ghi gì (biến thể)

---

### TC-INT-007 — Callback gọi lặp

**Severity:** `HIGH` · **Technique:** Concurrency · **Oracle:** ADR-M4-006 (idempotent)

**Steps:** sau TC-INT-006 bước 1, gọi `completePayment` **2 lần** từ 2 luồng đồng thời với cùng callback.

**Expected (PASS):** đúng 1 `payment`, đúng 1 `folio_line_item` cho đơn; cả hai lời gọi trả `status = "Ordered"`, không ném lỗi.

---

### TC-INT-008 — Audit khi bếp đọc dữ liệu sức khoẻ

**Severity:** `HIGH` · **Oracle:** Data BR #9, spec §7.1 `KitchenHealthDataAccessed`

**Steps:** `getPrepDashboard(2026-10-21, 201)`.

**Expected (PASS):** +1 `audit_log` (`account_id = 201`, `action = 'READ'`, `entity_affected = 'health_profile'`); `details` là JSON có `records` = 3; `details` **không** chứa `Shellfish`, `Peanut`, `Vegetarian`.

---

### TC-INT-009 — Thành viên nhóm đặt món vào đúng phòng

**Severity:** `HIGH` · **Oracle:** L13, AD 2.8 · **Preconditions:** DEP-4 (G-102 đã gắn vào RB-1)

**Steps:** `saveSelection(102, 102, 2026-10-21, LUNCH, [{14,1}])` lúc 09:00.

**Expected (PASS):** đơn mới có `room_booking_id = RB-1`, `ordered_by_guest_profile_id = 102`; bộ lọc dùng hồ sơ G-102 (`Peanut`), **không** dùng hồ sơ G-101 (món 14 Reef Fish không có tag Vegetarian nhưng vẫn được đặt).

**Biến thể:** G-105 (chưa check-in) → `M4-003`.

---

### TC-INT-010 — `updateStatus` compare-and-set

**Severity:** `MEDIUM` · **Oracle:** spec §6.4 invariant 3

**Steps:** 2 luồng Chef cùng gọi `updateStatus(MO-A, PREPARING)` khi đơn đang `Ordered`.

**Expected (PASS):** một luồng thành công; luồng kia nhận `M4-007`; `audit_log` có đúng 1 dòng UPDATE cho chuyển tiếp này.

---

### TC-E2E-001 — Luồng UC16 qua HTTP

**Severity:** `HIGH` · **Feature:** `PreselectMealServlet`

**Steps:** đăng nhập G-101 → `GET /fnb/meals?date=2026-10-21&mealTime=Lunch` → `POST /fnb/meals` (`menuItemId=13&quantity=1`) → theo redirect.

**Expected (PASS):** GET có `Garden Salad`, `Charred Pumpkin Bowl`, không có `Prawn Curry`, `Pad Thai`, `Reef Fish`; có câu cảnh báo D6; POST trả 302 → `/fnb/meals/confirmation?id=<n>`; trang xác nhận có `Garden Salad`, hạn sửa `10:00`.

---

## 5. Red-Green-Refactor Tracker

| TC ID           | Test File                                                          | 🔴 RED | 🟢 GREEN (commit) | 🔵 Refactor |
| --------------- | ------------------------------------------------------------------ | :-----: | :---------------: | ----------- |
| TC-UNIT-001     | `test/com/grandhaven/service/impl/MenuSafetyFilterTest.java`     | `[ ]` |                  |             |
| TC-UNIT-002     | `MenuSafetyFilterTest.java`                                      | `[ ]` |                  |             |
| TC-UNIT-003     | `MenuSafetyFilterTest.java`                                      | `[ ]` |                  |             |
| TC-UNIT-004     | `MenuSafetyFilterTest.java`                                      | `[ ]` |                  |             |
| TC-UNIT-005     | `test/com/grandhaven/service/impl/ExtraFbServiceImplTest.java`   | `[ ]` |                  |             |
| TC-UNIT-006     | `test/com/grandhaven/util/KitchenCutoffPolicyTest.java`          | `[ ]` |                  |             |
| TC-UNIT-007     | `test/com/grandhaven/constant/MealOrderStatusTest.java`          | `[ ]` |                  |             |
| TC-UNIT-008     | `test/com/grandhaven/util/MealPlanPolicyTest.java`               | `[ ]` |                  |             |
| TC-UNIT-009     | `test/com/grandhaven/dto/response/KitchenDtoPrivacyTest.java`    | `[ ]` |                  |             |
| TC-UNIT-010     | `test/com/grandhaven/service/impl/MealOrderServiceImplTest.java` | `[ ]` |                  |             |
| TC-UNIT-011     | `MealOrderServiceImplTest.java`                                  | `[ ]` |                  |             |
| TC-UNIT-012     | `MealOrderServiceImplTest.java`                                  | `[ ]` |                  |             |
| TC-UNIT-013     | `ExtraFbServiceImplTest.java`                                    | `[ ]` |                  |             |
| TC-UNIT-014     | `MealOrderServiceImplTest.java`                                  | `[ ]` |                  |             |
| TC-UNIT-015     | `MealOrderServiceImplTest.java`                                  | `[ ]` |                  |             |
| TC-INT-001      | `test/com/grandhaven/dao/impl/HealthProfileDaoImplIT.java`       | `[ ]` |                  |             |
| TC-INT-002      | `test/com/grandhaven/service/impl/MealOrderServiceIT.java`       | `[ ]` |                  |             |
| TC-INT-003      | `test/com/grandhaven/service/impl/ExtraFbServiceIT.java`         | `[ ]` |                  |             |
| TC-INT-004      | `MealOrderServiceIT.java`                                        | `[ ]` |                  |             |
| TC-INT-005      | `test/com/grandhaven/dao/impl/KitchenRowsIT.java`                | `[ ]` |                  |             |
| TC-INT-006      | `ExtraFbServiceIT.java`                                          | `[ ]` |                  |             |
| TC-INT-007      | `ExtraFbServiceIT.java`                                          | `[ ]` |                  |             |
| TC-INT-008      | `MealOrderServiceIT.java`                                        | `[ ]` |                  |             |
| TC-INT-009      | `MealOrderServiceIT.java`                                        | `[ ]` |                  |             |
| TC-INT-010      | `MealOrderServiceIT.java`                                        | `[ ]` |                  |             |
| TC-E2E-001…007 | `test/com/grandhaven/e2e/FnbEndpointsE2E.java`                   | `[ ]` |                  |             |

### 5.1 Red Gate Protocol (CASE 2.0 — GATE-2)

> Trước khi implement, chạy toàn bộ test với stub ném lỗi. **Mọi** test phải FAIL. Test nào PASS ngay là **AP-AI-002** → viết lại.

**Stub cho Red Phase:**

```java
public final class MenuSafetyFilter {
    public FilterResult filter(List<MenuItem> items, DietProfile profile) {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    }
    public static Set<String> tokens(String raw) {
        throw new UnsupportedOperationException("Not implemented — Red Phase stub");
    }
}
```

*(Tương tự cho `KitchenCutoffPolicy`, `MealPlanPolicy`, `MealOrderServiceImpl`, `ExtraFbServiceImpl`. Enum `MealOrderStatus` ở Red Phase: `canTransitionTo()` ném lỗi.)*

**Red Gate Verification:**

| TC ID            | Stub                                    | Expected | Actual          | Root cause nếu PASS                                |
| ---------------- | --------------------------------------- | -------- | --------------- | --------------------------------------------------- |
| TC-UNIT-001…015 | `throw UnsupportedOperationException` | 🔴 FAIL  | ☐ FAIL ☐ PASS | ☐ Tautology ☐ Shared state ☐ Hallucinated import |
| TC-INT-001       | DAO trả`Map.of()`                    | 🔴 FAIL  | ☐ FAIL ☐ PASS | ☐ Seed thiếu                                      |
| TC-INT-002…010  | Service stub                            | 🔴 FAIL  | ☐ FAIL ☐ PASS |                                                     |
| TC-E2E-001…007  | Servlet trả 501                        | 🔴 FAIL  | ☐ FAIL ☐ PASS |                                                     |

**Red Gate bổ sung — "phá có chủ đích" sau khi GREEN** (spec §14.3): mỗi dòng phải làm test tương ứng FAIL trở lại.

| Test        | Cách phá                                                                     | Kết quả bắt buộc                                                                |
| ----------- | ------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------- |
| TC-UNIT-001 | Thay so khớp token bằng`allergens.contains(name)`                          | FAIL ở món 12 (`Tree Nut` vs `nut`) — kiểm thêm biến thể hồ sơ `Nut` |
| TC-UNIT-006 | `<` → `<=`                                                                | FAIL                                                                                |
| TC-UNIT-009 | Thêm`private String guestName;` vào `KitchenOrderCard`                   | FAIL                                                                                |
| TC-INT-001  | Thêm`N'PHYSICAL_CONDITION'` vào `IN (...)`                               | FAIL                                                                                |
| TC-INT-001  | Join theo`booking.guest_profile_id` thay vì `ordered_by_guest_profile_id` | FAIL (MO-B có Shellfish)                                                           |
| TC-INT-003  | Bỏ`conn.rollback()`                                                         | FAIL                                                                                |
| TC-INT-007  | Bỏ nhánh "đã`Ordered` thì không ghi"                                   | FAIL (2 payment)                                                                    |
| TC-E2E-005  | Đọc`price` từ request                                                     | FAIL                                                                                |

**Red Gate Evidence:**

- Stub commit hash: `___`
- Tất cả FAIL? ☐ Yes → **GATE-2 PASS** (T2 → T3)
- Log: `05-Development/TheGrandHeaven/build/test/results/red-gate-m4.txt`

---

## 6. Entry / Exit Criteria

### Entry Criteria

- [ ] `GRANDHAVEN-M4-IMP-002` đã được Team Lead review
- [ ] Logic Issues (§2) được xác nhận
- [ ] M4-MIG-001 đã chạy trên `TheGrandHaven_Test` *(bắt buộc cho TC-INT-001…010; TC-UNIT-* không cần)*
- [ ] `test/resources/m4_fixture.sql` (FX-001…FX-007) sẵn sàng
- [ ] `DbContext` đọc chuỗi kết nối test từ biến môi trường `GH_TEST_DB_URL` (không hard-code mật khẩu)

### Exit Criteria (DoD)

- [ ] `ant test` — tất cả unit test xanh, không `@Disabled`
- [ ] Integration test xanh trên `TheGrandHaven_Test`
- [ ] Coverage ≥ 80% dòng cho `MenuSafetyFilter`, `KitchenCutoffPolicy`, `MealPlanPolicy`, `MealOrderServiceImpl`, `ExtraFbServiceImpl`, `HealthProfileDaoImpl` (phần M4) — đo bằng JaCoCo
- [ ] `grep -rn "Peanut\|Shellfish\|condition_name" logs/` → không có
- [ ] Không có `double` cho tiền; không có `java.util.Date`

**Exit Criteria bổ sung — CASE 2.0:**

- [ ] **Red Gate (§5.1)** có bằng chứng
- [ ] **Contract Existence** — mọi import trong test resolve được: `ant compile-test` không lỗi `cannot find symbol`
- [ ] **Props Isolation** — không có field `static` bị sửa trong class test; dữ liệu tạo qua `M4Fixtures`
- [ ] **Oracle Source** — mỗi `assert` quan trọng có comment `// Oracle: <UC/BR/ADR>`

### Suspension Criteria

- DEP-1…DEP-5 chưa xong → tạm dừng TC-INT-001…010 (unit test vẫn chạy)
- Phát hiện mâu thuẫn mới giữa UC Spec và quyết định giảng viên → dừng, ghi Logic Issue mới, hỏi Team Lead

---

## 7. Rollback Plan

```bash
# Go migration tren DB test (KHONG chay tren DB that)
sqlcmd -S localhost -d TheGrandHaven_Test -i "04-Implement/Module 4 Specificate/GRANDHAVEN-M4-IMP-002/rollback_M4-MIG-001.sql"

# Hoan tac file code cua Module 4
git checkout -- 05-Development/TheGrandHeaven/src/java/com/grandhaven/controller/fnb \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/MealOrderServiceImpl.java \
                05-Development/TheGrandHeaven/src/java/com/grandhaven/service/impl/ExtraFbServiceImpl.java
```

---

## 8. CASE 2.0 Anti-Pattern Detection

| AP-ID     | Anti-Pattern             | Dấu hiệu trong TDD spec này                                     | Check | Gate   |
| --------- | ------------------------ | ------------------------------------------------------------------ | :---: | ------ |
| AP-AI-001 | Unconstrained Generation | TC không tham chiếu ADR / UC / BR                                |  ☐  | G-0    |
| AP-AI-002 | Green-from-Birth         | Test PASS với stub (§5.1)                                        |  ☐  | G-2 ★ |
| AP-AI-003 | Implicit Decision        | Test giả định quyết định không có ADR (vd. tự tạo folio) |  ☐  | G-1    |
| AP-AI-004 | Layer Violation          | Test kiểm tra Servlet có logic nghiệp vụ                       |  ☐  | G-4    |
| AP-AI-005 | Hallucinated Contract    | Test import class không có ở spec §8                           |  ☐  | G-3    |

**Kết quả review:**

- [ ] Không phát hiện anti-pattern → TDD spec approved
- [ ] Có anti-pattern → ghi vào bảng dưới, sửa trước khi implement

| AP | TC ID | Mô tả | Fix | Fixed? |
| -- | ----- | ------- | --- | :----: |
|    |       |         |     |   ☐   |

---

*End of GRANDHAVEN-M4-TDD-002 — Test Specification v1.0*
