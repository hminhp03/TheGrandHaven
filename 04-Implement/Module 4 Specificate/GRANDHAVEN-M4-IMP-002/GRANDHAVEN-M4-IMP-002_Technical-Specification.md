# ENGINEERING DOCUMENTATION STANDARD (EDS) v2.0

# Module 4: Dietary F&B Management (CORE 2) — Technical Specification

| Field                         | Value                                                                                                                                                                                                                                                                               |
| ----------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Document ID**         | `GRANDHAVEN-M4-IMP-002`                                                                                                                                                                                                                                                           |
| **Version**             | `1.6`                                                                                                                                                                                                                                                                             |
| **Date**                | `2026-10-05`                                                                                                                                                                                                                                                                      |
| **Status**              | `Draft`                                                                                                                                                                                                                                                                           |
| **Document Owner**      | `[ ] Cần xác nhận — Module 4 Owner`                                                                                                                                                                                                                                           |
| **Author**              | `Nguyễn Đức Cảnh — soạn thảo`                                                                                                                                                                                                                                              |
| **Reviewed by**         | `[ ] Pending — Team Lead G4`                                                                                                                                                                                                                                                     |
| **DPO Sign-off**        | `[ ] Pending` *(module đọc `health_profile` — bắt buộc)*                                                                                                                                                                                                                 |
| **Approved by**         | `[ ] Pending`                                                                                                                                                                                                                                                                     |
| **Last Review**         | `2026-11-11`                                                                                                                                                                                                                                                                      |
| **Based on EDS**        | `v2.0` (`00-Policy/PHASE-3_TDS.md`)                                                                                                                                                                                                                                             |
| **Tài liệu đi kèm** | `GRANDHAVEN-M4-TDD-002_Test-Specification.md` — đặc tả kiểm thử TDD (cùng thư mục)                                                                                                                                                                                       |
| **Liên quan**          | `GRANDHAVEN-M4-IMP-001` (Nguyễn Đức Cảnh, 2026-10-04). Bản 002 **kế thừa** 4 ADR của bản 001 và bổ sung các quyết định mới của giảng viên ngày 2026-10-05 về đặt phòng theo nhóm. Mã mới để không ghi đè tài liệu của thành viên khác |

---

## CHANGELOG

> **Policy 4.4 — Immutable History:** Không bao giờ xóa thông tin cũ. Mọi thay đổi phải ghi vào bảng này.

| Ngày      | Người thực hiện | Nội dung thay đổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| ---------- | ------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-10-05 | Võ Quang Trường  | Tạo tài liệu lần đầu. Nguồn:`UC-HAVEN-SPEC-2026` §6 (UC16–UC20), `BR-GH-2026`, `Screen Flow (1).drawio`, Figma (`guest-dining-meals`, `meal-operations-dashboard`, `meal-order-details`), AD 4.1–4.5 (bản đã sửa 2026-10-05), `WF04`, `resort.sql` 31 bảng, ADR-001, Coding Convention v2.1. Áp dụng quyết định giảng viên: mỗi khách chọn món bằng tài khoản riêng (D5), lọc dị ứng chỉ cho người có tài khoản (D6), gọi món thêm được cộng vào phòng **hoặc** trả ngay (D-PAY). Mục 5.2 dùng SQL Server DDL thay Prisma; mục 9 là URL mapping Servlet thay REST thuần |
| 2026-11-10 | Nguyễn Đức Cảnh   | **Bổ sung D6 — hồ sơ của người đi cùng không có tài khoản** (không đổi D5, D6; không đổi `resort.sql`, URL, mã lỗi). Bối cảnh: sau 2026-10-05 Module 1 thêm trang khai hộ hồ sơ sức khoẻ cho khách chỉ có tên trong bản khai (`health_profile.declaration_id`, có đồng ý), nên M4 dùng được dữ liệu này thay vì chỉ ghi `[D6] … bếp hỏi trực tiếp`. Thay đổi: (1) thực đơn của khách **vẫn lọc theo hồ sơ của chính tài khoản** (Q-OWN, D5/D6); (2) thêm **Q-COMPANION** (`HealthProfileDao.findCompanionDietByRoomBookingId`) — món hợp với khách nhưng không hợp hồ sơ người đi cùng của phòng được **cảnh báo** "không nên gọi giùm", vẫn đặt được, không hiện tên (BR-03); (3) **Q-KITCHEN**: đơn có tổng > 1 suất thêm cờ dị ứng / chế độ ăn của người đi cùng của phòng, `DISTINCT` để không trùng cờ, vẫn không có tên. Chỉ nhãn và mức độ, chỉ dòng `consent_given = 1`, `is_deleted = 0`. Thêm `MenuChoice.companionAllergens / companionMissingDiets`, `FnbI18nUtil.companionReason`, khoá `ms.companion.*`, 5 unit test (TC-SVC-025…029) |
| 2026-11-11 | Nguyễn Đức Cảnh   | **Đồng bộ tài liệu với code đang chạy (v1.3 → v1.6).** Không xoá nội dung cũ; phần bị thay thế được gắn ghi chú "Cập nhật 2026-11-11" và phần hiện hành nằm ở §0.5. Thay đổi: (1) v1.3 — UC19 **chỉ cộng vào folio phòng**, bỏ chế độ trả ngay PAY_AT_USE (ADR-M4-006, §6.3, M4-011, M4-012, `AlacartePaymentReturnServlet`, `PaymentGatewayClient` không còn dùng); (2) v1.6 — thêm trạng thái **`Returned`** (Delivered → Returned, khách trả món); (3) thêm vai trò bếp **F&B Staff** qua `KitchenRole` (Chef nấu, F&B Staff giao/nhận trả, Admin giám sát); (4) thêm mã lỗi **M4-014 … M4-017**; (5) đổi tên lớp thuần sang gói `util` (`MenuSafetyUtil`, `KitchenCutoffUtil`, `MealPlanUtil`); (6) thêm `StaySelectServlet` (`/fnb/stays`) cho khách ở nhiều villa; (7) phân quyền `/fnb/*` do `FnbGuard` kiểm tra trong servlet thay cho luật trong `AuthFilter`; (8) thêm cửa sổ sửa/huỷ `fnb.change.window.minutes`; (9) §0.4 — các phụ thuộc chặn đã được giải quyết trong `resort.sql`. |

---

## MỤC LỤC

0. [Phạm vi, nguồn và Logic Issues](#0-phạm-vi-nguồn-và-logic-issues)
1. [Tổng quan Module](#1-tổng-quan-module)
2. [Ma trận Truy vết](#2-ma-trận-truy-vết)
3. [Architecture Decision Records](#3-architecture-decision-records)
4. [Non-Functional Requirements &amp; SLA](#4-non-functional-requirements--sla)
5. [Static Modeling](#5-static-modeling)
6. [Dynamic Modeling](#6-dynamic-modeling)
7. [Domain Event Catalog](#7-domain-event-catalog)
8. [Interface Specification](#8-interface-specification)
9. [API Specification](#9-api-specification)
10. [Bảng mã lỗi](#10-bảng-mã-lỗi)
11. [Quy trình Triển khai](#11-quy-trình-triển-khai)
12. [Rollback &amp; Incident Runbook](#12-rollback--incident-runbook)
13. [Kịch bản Kiểm thử Chi tiết](#13-kịch-bản-kiểm-thử-chi-tiết)
14. [Phương pháp Xác minh](#14-phương-pháp-xác-minh)
15. [Mẫu thử thực tế](#15-mẫu-thử-thực-tế)
16. [Bảng tổng hợp phân quyền](#16-bảng-tổng-hợp-phân-quyền)
17. [AI Prompt Constraints](#17-ai-prompt-constraints)

---

## 0. Phạm vi, nguồn và Logic Issues

### 0.1. Cách dùng tài liệu (Spec-Driven + Test-Driven)

```
(1) Read §0.3 Logic Issues and §0.4 Blocking Dependencies
(2) Write the tests per GRANDHAVEN-M4-TDD-002 → run → confirm FAIL (Red Gate)
(3) Implement with the exact signatures in §8 → tests green
(4) Refactor, keep the tests green
(5) Tick Checklists §11.4 and §17.3 before opening the Merge Request
```

- **Spec-Driven:** class, method, câu SQL, mã lỗi trong code phải có ở §5, §8, §10. Thứ chưa có thì sửa spec trước (ghi CHANGELOG) rồi mới code.
- **Test-Driven:** mỗi rule ở §2 có ít nhất một test ở §13 và `GRANDHAVEN-M4-TDD-002`.

### 0.2. Nguồn đặc tả

| Ưu tiên | Tài liệu                                                                                                          | Phần dùng                                                                                                                                                                                                                                                                                           |
| --------- | ------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1         | `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` (Document ID `UC-HAVEN-SPEC-2026`)                 | §6 UC16–UC20, §9.3, §10 BR-01…BR-10                                                                                                                                                                                                                                                              |
| 2         | `02-Requirement/SWP391-HOS-03.md`                                                                                 | Module 4, Business Rule#3                                                                                                                                                                                                                                                                             |
| 3         | `03-Design/Database/resort.sql`                                                                                   | `menu_item`, `daily_meal_order`, `meal_order_item`, `extra_fb_order`, `extra_fb_order_item`, `health_profile`, `folio`, `folio_line_item`, `payment`, `room_booking`, `booking`, `retreat_package`, `guest_profile`, `account`, `role`, `account_role`, `audit_log` |
| 4         | `03-Design/ADR-001_MVC-Pattern.md`                                                                                | 4 layer, 8 AI Prompt Constraint                                                                                                                                                                                                                                                                       |
| 5         | `03-Design/Coding-Convention.md` v2.1                                                                             | Đặt tên, layer rule, kiểu dữ liệu, bảo mật                                                                                                                                                                                                                                                    |
| —        | `02-Requirement/Business_Rules.md` (`BR-GH-2026`)                                                               | Data BR#2, #3, #4, #5, #9, #10; bảng ánh xạ BR                                                                                                                                                                                                                                                     |
| —        | `03-Design/Screen Flow (1).drawio`                                                                                | Guest Dashboard →**Meal Selection** → **A-la-carte Selection** → **Meal Order Confirmation**; Staff Login → **Chef / F&B Dashboard** → **Meal Orders**                                                                                                             |
| —        | `03-Design/figma-export/guest-dining-meals.html`, `meal-operations-dashboard.html`, `meal-order-details.html` | Bố cục màn hình                                                                                                                                                                                                                                                                                   |
| —        | `02-Requirement/AD_Module4/AD_Module4.1…4.5`                                                                     | Luồng hoạt động (4.1 và 4.4 đã cập nhật 2026-10-05)                                                                                                                                                                                                                                          |
| —        | `02-Requirement/WF/WF04_Dietary_FB_Management.puml`                                                               | Luồng 29 bước                                                                                                                                                                                                                                                                                      |

> Yêu cầu ban đầu ghi `03-Design/Screen Flow.drawio`; file thực tế trong repo là `03-Design/Screen Flow (1).drawio`.

### 0.3. Logic Issues Resolved

> Bắt buộc đọc trước khi code. Test encode **hành vi đã sửa** ở cột cuối.

| #   | Đặc tả gốc (thiếu / mâu thuẫn)                                                                                                                          | Thực tế schema / quyết định                                                                                                                                   | Hành vi áp dụng                                                                                                                                                                                                                                                        |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| L1  | UC16: "Guest pre-selects**their** daily meals" — ngầm hiểu 1 tài khoản = 1 phòng                                                                   | Quyết định D5:**mỗi khách chọn món bằng tài khoản riêng**. `daily_meal_order` chỉ có `room_booking_id`, không biết tài khoản nào đặt | Mỗi đơn gắn với**người đặt** qua cột đề xuất `ordered_by_guest_profile_id` (§5.2.4, **chặn** — chờ sửa DB). Mỗi tài khoản có tối đa 1 đơn / bữa / ngày                                                                          |
| L2  | UC16 lọc theo "guest's dietary/allergy profile"                                                                                                               | Quyết định D6: hệ thống chỉ chịu trách nhiệm với người có tài khoản; người đi cùng không có tài khoản tự báo nhân viên                  | Bộ lọc dùng**hồ sơ của chính tài khoản đang đăng nhập**. Đặt `quantity > 1` (gọi giùm người không có tài khoản) được phép nhưng UI bắt buộc hiện cảnh báo D6 và đơn được gắn cờ `special_instructions` để bếp biết |
| L3  | UC19: "Charges are added to villa folio"                                                                                                                       | Quyết định D-PAY: phí gọi thêm**cộng vào phòng hoặc trả ngay**                                                                                    | Hai chế độ`ROOM` và `PAY_AT_USE` (ADR-M4-006)                                                                                                                                                                                                                     |
| L4  | UC18: "Ordered" → "Ready for Delivery"; WF04: "Ordered" → "Preparing" → "Ready for Delivery"; Figma: Ordered · Accepted · Preparing · Ready · Delivered | `order_status NVARCHAR(50)` không có CHECK                                                                                                                     | Máy trạng thái §6.4:`Pending Payment` → `Ordered` → `Preparing` → `Ready for Delivery` → `Delivered`, cộng `Cancelled`. Bỏ "Accepted" của Figma (không có trong UC)                                                                              |
| L5  | UC16 AF16-1: "edits until 2 hours before meal time"                                                                                                            | Schema không lưu giờ phục vụ                                                                                                                                  | Giờ phục vụ đọc từ`web.xml` (ADR-M4-003). Mặc định: Breakfast 07:00, Lunch 12:00, Dinner 18:30. Cutoff = giờ phục vụ − 120 phút                                                                                                                           |
| L6  | UC20 bước 3:`WHERE category = 'FOOD_ALLERGY'`; UC17 ví dụ "⚠ Villa 5 — Vegan"                                                                          | `health_profile.data_category ∈ {FOOD_ALLERGY, PHYSICAL_CONDITION, DIETARY_PREFERENCE}`; "Vegan" là `DIETARY_PREFERENCE`                                     | Bếp nhận`FOOD_ALLERGY` **và** `DIETARY_PREFERENCE`; **không bao giờ** nhận `PHYSICAL_CONDITION` (ADR-M4-001)                                                                                                                                      |
| L7  | UC17 bước 3: hiển thị "villa number"; Figma`meal-order-details` hiển thị **tên khách** ("Amelia Hart")                                         | RBAC matrix (`The Grand Haven.md` §8): Đầu bếp **Hidden** với họ tên/email/SĐT                                                                     | Bếp thấy**số villa + mã đơn**, **không** thấy tên khách (ADR-M4-008). Figma cần bỏ tên                                                                                                                                                           |
| L8  | UC18 bước 4: "notifies delivery staff"                                                                                                                       | Không có actor / role "Delivery Staff"                                                                                                                           | v1.0: đơn`Ready for Delivery` hiện ở cột "Sẵn sàng giao" trên dashboard. Không gửi thông báo đẩy                                                                                                                                                          |
| L9  | `retreat_package.included_meal_plan = 'Full Board'`                                                                                                          | Không có bảng ánh xạ gói → bữa                                                                                                                             | Ánh xạ trong`MealPlanPolicy`: `Full Board` = B/L/D; `Half Board` = B/D; `Bed & Breakfast` = B. Bữa ngoài gói không đặt qua UC16 — dùng UC19                                                                                                             |
| L10 | Thanh toán ngay cần ghi`payment`                                                                                                                           | `payment.payment_type CHECK IN (N'Refund')` — chỉ cho Refund; `payment` bắt buộc `folio_id`                                                              | Đề xuất thêm`N'Point of Use'` vào CHECK (§5.2.4, **chặn**). Ghi `folio_line_item` **và** `payment` cùng folio → số dư folio không đổi (ADR-M4-006)                                                                                       |
| L11 | `GRANDHAVEN-M4-IMP-001` TC-INT-003 tăng `folio.total_extra_fb`                                                                                            | BR-07: Module 5 tổng hợp hoá đơn**động** theo `room_booking_id`                                                                                     | Module 4**chỉ INSERT** `folio_line_item` (+ `payment` nếu trả ngay), không sửa cột tổng của `folio`                                                                                                                                                   |
| L12 | Seed`role` chỉ có `Admin`, `Guest`, `Spa Therapist`                                                                                                  | Không có role cho bếp                                                                                                                                           | Enum`RoleName` cần giá trị `Chef` (DB value `N'Chef'`). Module 1 bổ sung seed                                                                                                                                                                                   |
| L13 | Thành viên trong nhóm dùng phòng của người đặt                                                                                                       | Chưa có bảng gắn tài khoản ↔`room_booking` (AD 2.8 mới)                                                                                                  | Module 4 gọi`RoomBookingDao.findActiveStayForGuest(guestProfileId)` — Module 2 chịu trách nhiệm trả đúng phòng cho cả người đặt và thành viên đã gắn                                                                                                |
| L14 | Coding-Convention §6.7 AuthFilter không có rule cho`/fnb/` phía khách                                                                                   | —                                                                                                                                                                 | Thêm rule`{"/fnb/chef/", "CHEF,MANAGER"}` **trước** `{"/fnb/", "GUEST"}` (thứ tự quan trọng vì so khớp tiền tố đầu tiên)                                                                                                                           |
| L15 | `menu_item.allergens` và `dietary_tags` là văn bản tự do                                                                                              | —                                                                                                                                                                 | Quy ước: danh sách phân tách bằng dấu phẩy; so khớp theo**token** đã chuẩn hoá (trim, không phân biệt hoa thường, bỏ dấu cách thừa). Ô `allergens` rỗng nghĩa là "không chứa chất gây dị ứng đã biết" (ADR-M4-007)             |

### 0.4. Phụ thuộc chặn (Blocking Dependencies)

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** các phụ thuộc này **không còn chặn**. DEP-1 (`ordered_by_guest_profile_id` + unique theo bữa) và tài khoản mẫu Chef / F&B Staff (DEP-5) đã có trong `resort.sql`; DEP-2, DEP-3 không còn cần vì UC19 chỉ cộng vào phòng (§0.5 S1). Tên lớp ở dòng cuối mục này nay là `MenuSafetyUtil`, `KitchenCutoffUtil` (§0.5 S5).

Theo quyết định D7, **database sẽ sửa sau**. Các phần dưới đây đã được đặc tả đầy đủ nhưng **không chạy được** cho tới khi migration §5.2.4 được duyệt:

| ID    | Thay đổi cần có                                                                   | Chặn tính năng                   | Chủ sở hữu                 |
| ----- | ------------------------------------------------------------------------------------- | ----------------------------------- | ----------------------------- |
| DEP-1 | `daily_meal_order.ordered_by_guest_profile_id` + unique theo bữa                   | UC16 theo từng tài khoản (L1)    | Chủ`resort.sql`            |
| DEP-2 | `extra_fb_order.ordered_by_guest_profile_id`, `payment_mode`, `gateway_txn_ref` | UC19 hai chế độ thanh toán (L3) | Chủ`resort.sql`            |
| DEP-3 | `payment.payment_type` cho phép `N'Point of Use'`                                | UC19 trả ngay (L10)                | Chủ`resort.sql` + Module 5 |
| DEP-4 | Bảng gắn tài khoản ↔`room_booking`                                             | Thành viên nhóm đặt món (L13) | Module 2                      |
| DEP-5 | Seed role`Chef`                                                                     | UC17, UC18 (L12)                    | Module 1                      |

Phần **không** bị chặn có thể làm ngay: lọc thực đơn (`MenuSafetyFilter`), cutoff (`KitchenCutoffPolicy`), máy trạng thái, truy vấn dữ liệu sức khoẻ cho bếp (ADR-M4-001), dashboard UC17, UC18.

---

### 0.5. Trạng thái hiện hành của code (cập nhật 2026-11-11)

> Mục này là **nguồn đúng nhất** khi nội dung bên dưới (viết ngày 2026-10-05) khác với code. Các mục cũ được giữ nguyên theo Policy 4.4 và có ghi chú trỏ về đây.

| # | Nội dung trong bản 2026-10-05 | Code hiện tại | Mục bị thay thế |
| --- | --- | --- | --- |
| S1 | UC19 có hai chế độ: cộng vào phòng (ROOM) hoặc trả ngay qua SYS-01 (PAY_AT_USE) | **Chỉ cộng vào folio phòng** (v1.3). `ExtraFbServiceImpl.placeOrder()` ghi đơn + `folio_line_item` (`source_module = 'M4'`) trong một transaction; `gateway_txn_ref = NULL`. Không có `AlacartePaymentReturnServlet`, không gọi `PaymentGatewayClient`. Giá trị enum `PENDING_PAYMENT` còn trong `MealOrderStatus` nhưng không luồng nào tạo ra | L3, L10, DEP-2, DEP-3, ADR-M4-006, §6.3, §9.1, M4-011, M4-012, §15.4, §16 |
| S2 | Máy trạng thái kết thúc ở `Delivered` | Thêm **`Delivered → Returned`** (v1.6, khách trả món sau khi đã mang tới villa); lý do (tối đa 200 ký tự) chỉ ghi vào `audit_log`, sự kiện `MealOrderReturnedByGuest`. `Returned` và `Cancelled` là trạng thái kết thúc | §6.4, §7 |
| S3 | Bếp chỉ có role `Chef`; `Manager` được xem | Vai trò bếp lấy từ `KitchenRole.fromSessionRole()`: **Chef** (→ Preparing, Ready for Delivery; thấy cờ dị ứng), **F&B Staff** (→ Delivered, Returned; **không** đọc `health_profile`, không ghi audit READ), **Admin** (cả bốn bước; thấy cờ dị ứng). Role khác → `M4-004` | §9.1, §16, ma trận BR-03 |
| S4 | Mã lỗi `M4-001` … `M4-013` | Thêm `M4-014` … `M4-017` (xem §10); `M4-011`, `M4-012` không còn phát sinh | §10 |
| S5 | `MenuSafetyFilter`, `KitchenCutoffPolicy`, `MealPlanPolicy` | `com.grandhaven.util.MenuSafetyUtil`, `KitchenCutoffUtil`, `MealPlanUtil` (cùng trách nhiệm, đổi tên theo Coding Convention) | §0.4, §5.1, ADR-M4-007, §10, §11.3, §17 |
| S6 | Một tài khoản = một phòng đang lưu trú | Khách ở nhiều villa phải chọn villa trước: `StaySelectServlet` (`GET /fnb/stays`); thiếu lựa chọn → `M4-015`; cùng một bữa đã chọn ở villa khác → `M4-016` | §9.1, §16 |
| S7 | `AuthFilter` có luật `/fnb/chef/` và `/fnb/` | `FnbGuard` kiểm tra trong từng servlet: `requireRole(…, RoleName.GUEST)` cho phía khách, `KitchenRole` cho phía bếp; cũng cấp mã CSRF | §4.3, §9.1, M4-004 |
| S8 | Sửa/huỷ đơn UC16 tới giờ chốt của bếp | Thêm **cửa sổ sửa/huỷ** tính từ lúc đặt: `fnb.change.window.minutes` (mặc định 5 phút). Hết cửa sổ → `M4-017` dù chưa tới giờ chốt | ADR-M4-003, §6.4 |
| S9 | Gói "lunch or dinner" chưa được mô tả | Mỗi ngày chỉ giữ **một** trong hai bữa trưa / tối; vi phạm → `M4-014` (rollback cả ngày) | §1.1, UC16 |
| S10 | Thực đơn gọi thêm (UC19) | **Không lọc theo dị ứng** (đúng phạm vi §1.1): hiện mọi món À-la-carte đang bán kèm nhãn "có chứa…"; khách chọn thêm bữa "phục vụ cùng"; giờ phục vụ đã qua → `M4-002` | §6.2, §9.2 |
| S11 | D6 (bổ sung 2026-11-10) | Giữ nguyên: hồ sơ người đi cùng không có tài khoản chỉ để **cảnh báo**; đơn hơn 1 suất tự thêm ghi chú `[D6]` cho bếp | — |

---

## 1. Tổng quan Module

Module 4 lấy hồ sơ dị ứng và chế độ ăn của **từng tài khoản khách**, lọc thực đơn sao cho món không an toàn **không hiện ra**, nhận đơn trong khung giờ bếp còn mở, gom đơn cho bếp, và ghi khoản phí gọi thêm sang folio — hoặc thu tiền ngay qua cổng thanh toán.

Module là **CORE 2** vì mang ràng buộc riêng tư khó nhất hệ thống: bếp phải biết đủ để nấu an toàn (dị ứng, chế độ ăn), nhưng **không được** thấy bệnh lý thể chất hay danh tính khách.

| Field                           | Value                                                                                                                                                                                                                                                                      |
| ------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Module Name**           | Module 4 — Dietary F&B Management (CORE 2)                                                                                                                                                                                                                                |
| **Bounded Context**       | Food & Beverage Operations                                                                                                                                                                                                                                                 |
| **Data Classification**   | `Sensitive-PII` — đọc `health_profile` loại `FOOD_ALLERGY`, `DIETARY_PREFERENCE`                                                                                                                                                                               |
| **Compliance Scope**      | Nghị định 356/2025/NĐ-CP (dữ liệu sức khoẻ, đồng ý rõ ràng) · GDPR Art. 5.1(c) Data Minimisation · GDPR Art. 7 Consent · GDPR Art. 32                                                                                                                      |
| **Upstream Dependencies** | Module 1 (`health_profile`, `consent`, `menu_item` master data, `RoleName`, `AuthFilter`, `EncryptionUtil`); Module 2 (phòng đang lưu trú của tài khoản, `retreat_package.included_meal_plan`); Module 5 (`folio`, `PaymentGatewayClient` SYS-01) |
| **Downstream Consumers**  | Module 5 UC21/UC22 (`folio_line_item` `source_module = 'M4'`, `payment` `Point of Use`); Module 5 UC24 (doanh thu F&B)                                                                                                                                             |
| **Use Cases**             | UC16, UC17, UC18, UC19, UC20                                                                                                                                                                                                                                               |
| **Business Rules**        | BR-02, BR-03 (chính), BR-04, BR-05, BR-07                                                                                                                                                                                                                                 |
| **Màn hình**            | Guest:**Meal Selection** (`guest-dining-meals`) → **A-la-carte Selection** → **Meal Order Confirmation**. Chef: **Chef / F&B Dashboard** (`meal-operations-dashboard`) → **Meal Orders / Order Details** (`meal-order-details`)     |

### 1.1. Phạm vi v1.0

| Trong phạm vi                                                                                                 | Ngoài phạm vi                                                                       |
| -------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- |
| UC16 chọn món theo bữa, lọc theo hồ sơ của chính tài khoản, sửa trước cutoff, huỷ trước cutoff | Gợi ý dinh dưỡng / calories tự tính (Figma có, UC không yêu cầu bắt buộc) |
| UC17 dashboard gom theo bữa + theo món, cảnh báo dị ứng theo đơn                                       | Thông báo đẩy cho nhân viên giao món (L8)                                      |
| UC18 chuyển trạng thái theo máy trạng thái                                                               | Quản lý kho nguyên liệu                                                           |
| UC19 gọi món thêm: cộng vào phòng**hoặc** trả ngay qua SYS-01                                    | Hoàn tiền đơn trả ngay (Module 5)                                                |
| UC20 lọc dữ liệu sức khoẻ tại SQL cho ngữ cảnh bếp                                                    | Lọc dị ứng cho người không có tài khoản (D6)                                 |

---

## 2. Ma trận Truy vết

> **Policy:** Không viết code nếu không biết code đó phục vụ Rule nào.

| Requirement ID        | Loại            | Mô tả                                                                        | Thành phần Code                                                                                                                             | Compliance                  | ADR                                         |
| --------------------- | ---------------- | ------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------- | ------------------------------------------- |
| UC16                  | Use Case         | Khách chọn món theo bữa từ thực đơn đã lọc                          | `PreselectMealServlet` → `MealOrderServiceImpl.getFilteredMenu()`, `.saveSelection()`                                                  | —                          | ADR-001, ADR-M4-005                         |
| UC16 / EF16-1         | Exception        | Chưa có hồ sơ → hiện toàn bộ thực đơn + cảnh báo                  | `FilteredMenuResponse.profileComplete = false`                                                                                              | —                          | ADR-M4-007                                  |
| UC16 / AF16-1, EF16-2 | Alt / Exception  | Sửa được tới cutoff; quá cutoff bị chặn                                | `KitchenCutoffPolicy.isOpen()` → `M4-002`                                                                                                | —                          | ADR-M4-003                                  |
| UC17                  | Use Case         | Bếp xem đơn gom theo bữa, theo món, kèm cảnh báo dị ứng              | `MealPrepDashboardServlet` → `MealOrderServiceImpl.getPrepDashboard()`                                                                   | GDPR Art. 5.1(c)            | ADR-M4-001, ADR-M4-008                      |
| UC18                  | Use Case         | Bếp chuyển trạng thái đơn                                                | `UpdateMealOrderStatusServlet` → `MealOrderServiceImpl.updateStatus()`                                                                   | —                          | —                                          |
| UC19                  | Use Case         | Gọi món thêm, cộng vào phòng hoặc trả ngay                             | `OrderAlacarteServlet` → `ExtraFbServiceImpl.placeOrder()`; `AlacartePaymentReturnServlet` → `ExtraFbServiceImpl.completePayment()` | —                          | ADR-M4-002, ADR-M4-004,**ADR-M4-006** |
| UC20                  | Internal UC      | Che bệnh lý, chỉ lộ dị ứng + chế độ ăn                               | `HealthProfileDaoImpl.findKitchenSafeByOrderDate()`, `.findKitchenSafeByMealOrder()`                                                      | GDPR Art. 5.1(c)            | **ADR-M4-001**                        |
| **BR-02**       | Business Rule    | Đơn chưa thanh toán chặn check-out                                        | `folio_line_item` ghi trong cùng transaction với đơn (chế độ ROOM); đơn `Pending Payment` không vào bếp                       | —                          | ADR-M4-002, ADR-M4-006                      |
| **BR-03**       | Business Rule    | Bếp chỉ thấy dị ứng / chế độ ăn, lọc tại SQL; lễ tân không thấy | `HealthProfileDaoImpl` WHERE `data_category IN ('FOOD_ALLERGY','DIETARY_PREFERENCE')`; `AuthFilter`                                     | GDPR Art. 5.1(c)            | ADR-M4-001                                  |
| **BR-04**       | Business Rule    | Không đọc hồ sơ khi chưa đồng ý                                       | `AND consent_given = 1`                                                                                                                     | NĐ 356/2025 · GDPR Art. 7 | ADR-M4-001                                  |
| **BR-05**       | Business Rule    | Bỏ bản ghi đã xoá mềm                                                    | `AND is_deleted = 0`                                                                                                                        | GDPR Art. 17                | ADR-M4-001                                  |
| **BR-07**       | Business Rule    | Phí gom về folio qua`room_booking_id`                                      | `FolioLineItemDaoImpl.insertM4Charge()`                                                                                                     | —                          | ADR-M4-002                                  |
| Data BR#9             | Data BR          | `audit_log` chỉ INSERT                                                      | `AuditLogDao.insert()`                                                                                                                      | NĐ 356/2025                | —                                          |
| D5                    | Quyết định GV | Mỗi khách chọn món bằng tài khoản riêng                                | `ordered_by_guest_profile_id` (DEP-1)                                                                                                       | —                          | ADR-M4-005                                  |
| D6                    | Quyết định GV | Lọc dị ứng chỉ cho người có tài khoản                                 | `MenuSafetyFilter` dùng hồ sơ của tài khoản đăng nhập; cảnh báo khi `quantity > 1`                                             | —                          | ADR-M4-005                                  |
| D-PAY                 | Quyết định GV | Phí gọi thêm cộng vào phòng hoặc trả ngay                              | `PaymentMode.ROOM` / `PaymentMode.PAY_AT_USE`                                                                                             | —                          | ADR-M4-006                                  |

---

## 3. Architecture Decision Records

> ADR-001 (MVC + Service + DAO) là quyết định cấp dự án. ADR-M4-001…004 **kế thừa** từ `GRANDHAVEN-M4-IMP-001` (giữ nguyên nội dung, ghi tóm tắt). ADR-M4-005…008 là mới.

### ADR-M4-001 — Lọc dữ liệu sức khoẻ cho bếp tại tầng SQL *(kế thừa, mở rộng)*

| Field              | Value                                                      |
| ------------------ | ---------------------------------------------------------- |
| **Status**   | `Accepted` (bản 001) — mở rộng ở bản 002           |
| **Deciders** | Nguyễn Đức Cảnh (gốc); Võ Quang Trường (mở rộng) |
| **Date**     | 2026-10-04 / 2026-10-05                                    |

**Bối cảnh:** `health_profile` chứa cả ba loại dữ liệu trong một bảng. Lọc ở JSP hay Java đều đã để dữ liệu bệnh lý rời khỏi database.

**Quyết định:** Mọi truy vấn `health_profile` từ ngữ cảnh bếp phải có đủ ba mệnh đề, và chỉ chọn cột `condition_name`, `severity` — **không** chọn `notes_encrypted` (bếp không cần ghi chú chi tiết):

```sql
WHERE hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND hp.is_deleted    = 0
  AND hp.consent_given = 1
```

**Mở rộng ở bản 002:** truy vấn bếp đi theo **người đặt đơn** (`ordered_by_guest_profile_id`), không theo người đặt phòng (`booking.guest_profile_id`) — vì sau D5 hai người này có thể khác nhau.

**Hệ quả:** Cấm `SELECT *` trên `health_profile` trong Module 4. Không tái dùng câu SQL với Module 3 (Therapist).

---

### ADR-M4-002 — Đơn và dòng phí folio trong cùng transaction *(kế thừa)*

**Quyết định:** Chế độ `ROOM`: `extra_fb_order` + `extra_fb_order_item` + `folio_line_item` + `audit_log` ghi trong **một** transaction JDBC; Service giữ `Connection`, DAO nhận từ ngoài. Folio phải `folio_status = 'Open'` (khoá `UPDLOCK`), nếu không → rollback, `M4-006`.

**Hệ quả:** Không tồn tại trạng thái "đã gọi món nhưng chưa tính tiền".

---

### ADR-M4-003 — Giờ phục vụ và cutoff đọc từ cấu hình *(kế thừa, cụ thể hoá)*

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** ngoài giờ chốt, code có thêm cửa sổ sửa/huỷ `fnb.change.window.minutes` (mặc định 5 phút kể từ lúc đặt) — xem §0.5 S8. Lớp cấu hình là `KitchenCutoffUtil` (khoá `fnb.serve.breakfast`, `fnb.serve.lunch`, `fnb.serve.dinner`, `fnb.cutoff.minutes`).

**Quyết định:** `KitchenCutoffPolicy` đọc từ `web.xml`:

```xml
<context-param><param-name>fnb.serve.breakfast</param-name><param-value>07:00</param-value></context-param>
<context-param><param-name>fnb.serve.lunch</param-name><param-value>12:00</param-value></context-param>
<context-param><param-name>fnb.serve.dinner</param-name><param-value>18:30</param-value></context-param>
<context-param><param-name>fnb.cutoff.minutes</param-name><param-value>120</param-value></context-param>
```

`isOpen(date, mealTime, now)` trả `true` khi `now < date + serveTime(mealTime) − cutoffMinutes`. Biên: đúng thời điểm cutoff là **đã đóng** (so sánh `<`, không phải `<=`).

---

### ADR-M4-004 — Đóng băng giá tại thời điểm đặt *(kế thừa)*

**Quyết định:** `item_price_at_order` đọc từ `menu_item.price` trong DB lúc đặt. **Cấm** lấy giá hoặc tổng tiền từ request. Tổng đơn tính phía server bằng `BigDecimal`, làm tròn `HALF_UP` 2 chữ số.

---

### ADR-M4-005 — Đặt món theo từng tài khoản; phạm vi lọc dị ứng

| Field              | Value                                                              |
| ------------------ | ------------------------------------------------------------------ |
| **Status**   | `Proposed`                                                       |
| **Deciders** | Giảng viên hướng dẫn (D5, D6, 2026-10-05); Võ Quang Trường |
| **Date**     | 2026-10-05                                                         |

#### Bối cảnh

Một khách đặt phòng cho cả nhóm. Thành viên muốn dùng dịch vụ riêng thì tự tạo tài khoản và gắn vào phòng (AD 2.8). Nếu đơn ăn gắn theo phòng, hệ thống chỉ lọc được theo hồ sơ của người đặt phòng, và bếp không biết dị ứng của các thành viên.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                        | Ưu điểm                                                        | Nhược điểm                                               |
| ------------ | -------------------------------------------------------------- | ----------------------------------------------------------------- | ------------------------------------------------------------ |
| A            | Người đặt phòng chọn món cho cả nhóm                  | Không đổi schema                                               | Chỉ lọc theo hồ sơ người đặt. Bị giảng viên loại |
| B            | Mỗi tài khoản tự chọn món; đơn ghi người đặt đơn | Lọc đúng hồ sơ từng người; bếp cảnh báo đúng người | Cần cột`ordered_by_guest_profile_id` (DEP-1)             |
| C            | Người đặt phòng nhập dị ứng giùm người khác        | Phủ cả người không có tài khoản                           | Vi phạm BR-04: đồng ý phải do chính chủ               |

#### Quyết định

Chọn **B** (theo D5). Áp dụng D6: hệ thống chỉ lọc và cảnh báo cho **tài khoản đang đặt đơn**. Khi khách đặt `quantity > 1` cho một món (gọi giùm người đi cùng không có tài khoản), UI hiện cảnh báo bắt buộc và Service tự nối vào `special_instructions` dòng `"[D6] Có suất cho người không có tài khoản — bếp hỏi trực tiếp về dị ứng"`.

#### Hệ quả

- Mỗi tài khoản có **tối đa 1 đơn** cho mỗi cặp `(order_date, meal_time)` (trạng thái khác `Cancelled`) — ràng buộc unique đề xuất ở §5.2.4.
- *(Bổ sung 2026-11-10)* Khi người đặt phòng đã khai hộ hồ sơ cho người đi cùng không có tài khoản (`health_profile.declaration_id`, đã đồng ý), màn chọn món **cảnh báo** món không hợp người đi cùng (Q-COMPANION) và thẻ bếp của đơn > 1 suất có thêm cờ của họ (Q-KITCHEN). Thực đơn của khách vẫn chỉ lọc theo hồ sơ của chính tài khoản; hệ thống không khoá món vì không biết suất nào cho ai (D6).
- Dashboard bếp (UC17) cảnh báo dị ứng **theo đơn**, không theo villa.
- Phụ thuộc DEP-1, DEP-4.

---

### ADR-M4-006 — Gọi món thêm: cộng vào phòng hoặc trả ngay, ghi sổ theo kiểu "phí + thanh toán"

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** **ADR này đã bị thay thế từ v1.3.** UC19 chỉ còn chế độ cộng vào folio phòng; nhánh "trả ngay" không được triển khai (§0.5 S1). Nội dung dưới đây giữ lại làm lịch sử quyết định.

| Field              | Value                                           |
| ------------------ | ----------------------------------------------- |
| **Status**   | `Proposed` *(cần chủ Module 5 đồng ý)* |
| **Deciders** | Giảng viên (D-PAY); Võ Quang Trường        |
| **Date**     | 2026-10-05                                      |

#### Bối cảnh

UC19 gốc chỉ có "charge to villa folio". Giảng viên cho phép trả ngay. Module 5 cần biết khoản nào đã trả để không thu hai lần (AD 5.1 đã cập nhật "Skip Items Paid at Use"). Thanh toán qua VNPay là luồng **chuyển hướng** (redirect → return URL), không đồng bộ trong một request.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                         | Ưu điểm                                                                                                                  | Nhược điểm                                                                        |
| ------------ | ------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- |
| A            | Trả ngay thì**không** ghi folio                                        | Đơn giản                                                                                                                 | Module 5 mất dấu doanh thu F&B (UC24); không có chứng từ trong hoá đơn tổng |
| B            | Ghi`folio_line_item` **và** `payment` (`Point of Use`) cùng folio | Sổ cái đầy đủ: hoá đơn hiện cả khoản phí và khoản đã trả, số dư không đổi; UC24 đếm đủ doanh thu | Cần mở CHECK`payment_type` (DEP-3)                                                |
| C            | Bảng thanh toán riêng của Module 4                                          | Tách biệt                                                                                                                 | Trùng chức năng`payment`; Module 5 phải đọc thêm bảng                       |

#### Quyết định

Chọn **B**. Luồng:

1. **ROOM:** như ADR-M4-002. Đơn tạo ở trạng thái `Ordered`, vào bếp ngay.
2. **PAY_AT_USE:**
   - Bước 1 (request đặt món): ghi `extra_fb_order` trạng thái **`Pending Payment`** + item + `gateway_txn_ref`; **không** vào bếp; trả URL thanh toán SYS-01.
   - Bước 2 (return URL / IPN): xác minh chữ ký SYS-01. Thành công → trong **một** transaction: `folio_line_item` + `payment` (`payment_type = N'Point of Use'`, `payment_status = N'Completed'`, `gateway_ref`) + đơn chuyển `Ordered`. Thất bại / huỷ → đơn chuyển `Cancelled`.
   - Đơn `Pending Payment` quá **15 phút** (cấu hình `fnb.payment.timeoutMinutes`) bị coi là huỷ khi đọc, và được chuyển `Cancelled` ở lần truy cập kế tiếp.
   - Return URL xử lý **idempotent**: gọi lại với cùng `gateway_txn_ref` khi đơn đã `Ordered` thì không ghi thêm gì.

#### Hệ quả

- BR-02 giữ nguyên: khoản trả ngay có `payment` cân bằng nên không chặn check-out; khoản ROOM chưa trả vẫn chặn.
- Đơn chưa thanh toán không bao giờ tới bếp.
- Phụ thuộc DEP-2, DEP-3 và `PaymentGatewayClient` của Module 5 / Module 2.

---

### ADR-M4-007 — Lọc thực đơn cho khách bằng lớp thuần `MenuSafetyFilter`

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** lớp thuần này trong code tên là `com.grandhaven.util.MenuSafetyUtil` (§0.5 S5).

| Field            | Value        |
| ---------------- | ------------ |
| **Status** | `Proposed` |
| **Date**   | 2026-10-05   |

#### Bối cảnh

Khách được xem hồ sơ của **chính mình**, nên việc so khớp có thể làm ở Java mà không vi phạm BR-03. Phần dễ sai là so khớp chuỗi tự do (`"Peanut"` vs `"peanuts "`, `"Dairy, Egg"`).

#### Quyết định

`MenuSafetyFilter` là lớp **thuần** (không JDBC) trong `com.grandhaven.service.impl`:

- `normalize(s)`: `trim`, gộp nhiều khoảng trắng thành một, chuyển chữ thường. **Không** tự đổi số nhiều / số ít (không đoán `peanuts` = `peanut`) để tránh so khớp sai; master data phải nhập theo danh mục chuẩn bên dưới (§11.1).
- `tokens(s)`: tách theo dấu phẩy, `normalize` từng phần, bỏ phần rỗng.
- Món **không an toàn** khi `tokens(menu_item.allergens) ∩ {normalize(condition_name) | FOOD_ALLERGY}` khác rỗng.
- Món **không phù hợp** khi khách có `DIETARY_PREFERENCE` mà `tokens(menu_item.dietary_tags)` không chứa **tất cả** các preference đó.
- `is_available = 0` → luôn loại.
- Hồ sơ trống (không có bản ghi hợp lệ) → trả toàn bộ món còn bán + `profileComplete = false` (EF16-1).
- Kết quả trả kèm `removedCount` để UI hiện "Đã ẩn N món không phù hợp hồ sơ của bạn".

Danh mục chất gây dị ứng chuẩn (đề xuất cho master data UC04): `Peanut, Tree Nut, Milk, Egg, Fish, Shellfish, Soy, Wheat, Gluten, Sesame`. Danh mục chế độ ăn: `Vegan, Vegetarian, Halal, Gluten-Free, Dairy-Free`.

---

### ADR-M4-008 — Bếp thấy số villa và mã đơn, không thấy tên khách

| Field            | Value        |
| ---------------- | ------------ |
| **Status** | `Proposed` |
| **Date**   | 2026-10-05   |

**Bối cảnh:** UC17 yêu cầu "villa number"; Figma `meal-order-details` hiện "Amelia Hart · Vegetarian · Shellfish allergy". RBAC matrix (`The Grand Haven.md` §8) ghi Đầu bếp **Hidden** với họ tên.

**Quyết định:** DTO của bếp chỉ có `villaNumber`, `mealOrderCode` (dạng `MO-<meal_order_id>`), danh sách dị ứng / chế độ ăn. **Không** có `fullName`, `email`, `phone`, `guestProfileId`. Figma cần bỏ tên khách (ghi nhận cho người làm UI).

**Compliance Impact:** giảm khả năng liên kết dữ liệu sức khoẻ với danh tính (GDPR Art. 5.1(c), Art. 25).

---

## 4. Non-Functional Requirements & SLA

### 4.1. Performance & Availability

| Category     | Requirement                                | Target SLA       | Measurement Method                                                | Compliance Basis |
| ------------ | ------------------------------------------ | ---------------- | ----------------------------------------------------------------- | ---------------- |
| Latency      | Thực đơn đã lọc (UC16)               | `< 800ms` p95  | `System.nanoTime()` ghi log ở Service, tổng hợp cuối sprint | —               |
| Latency      | Lưu lựa chọn bữa ăn (UC16)            | `< 500ms` p95  | Như trên                                                        | —               |
| Latency      | Dashboard bếp (UC17)                      | `< 1200ms` p95 | Như trên — truy vấn gom nhóm                                 | —               |
| Latency      | Gọi món thêm chế độ ROOM (UC19)      | `< 500ms` p95  | Như trên                                                        | —               |
| Latency      | Xử lý return URL SYS-01 (UC19 trả ngay) | `< 800ms` p95  | Như trên                                                        | —               |
| Availability | Giờ phục vụ 06:00–22:00                | `99%`          | Kiểm tra thủ công theo ca                                      | —               |
| Throughput   | Khách đặt món đồng thời             | `30 req/s`     | Apache JMeter trên staging                                       | —               |

> Quy mô đồ án: 40 villa, trung bình 2–5 người/villa (đặt theo nhóm), cao điểm khoảng 300 lựa chọn bữa ăn/ngày và 40 đơn gọi thêm/ngày. Một Tomcat đơn.

### 4.2. Data Integrity & Retention

| Category     | Requirement                                                                       | Target            | Verification           | Compliance        |
| ------------ | --------------------------------------------------------------------------------- | ----------------- | ---------------------- | ----------------- |
| Atomicity    | Đơn ROOM và`folio_line_item` luôn đi cùng                                 | 100%              | TC-INT-003             | BR-02, ADR-M4-002 |
| Atomicity    | Trả ngay:`folio_line_item` + `payment` + đơn `Ordered` cùng transaction | 100%              | TC-INT-006             | ADR-M4-006        |
| Idempotency  | Return URL gọi lặp không ghi trùng                                            | 0 bản ghi trùng | TC-INT-007             | ADR-M4-006        |
| Uniqueness   | 1 đơn / tài khoản / bữa / ngày (khác`Cancelled`)                         | 0 vi phạm        | TC-INT-002 + §14.1 Q3 | ADR-M4-005        |
| Price        | `item_price_at_order = menu_item.price` lúc đặt                              | 100%              | TC-UNIT-005            | ADR-M4-004        |
| Kitchen gate | Không đơn`Pending Payment` nào hiện trên dashboard                        | 0                 | TC-INT-005             | ADR-M4-006        |
| Retention    | `audit_log` truy cập dữ liệu sức khoẻ                                      | 7 năm            | Backup DB              | NĐ 356/2025      |

### 4.3. Security

| Category              | Requirement                                                        | Target        | Verification                      | Compliance                   |
| --------------------- | ------------------------------------------------------------------ | ------------- | --------------------------------- | ---------------------------- |
| Data minimisation     | Bếp không nhận`PHYSICAL_CONDITION`, `notes_encrypted`       | 0 bản ghi    | TC-INT-001, TC-E2E-002            | **BR-03**, GDPR 5.1(c) |
| Identity minimisation | DTO bếp không có tên / email / SĐT khách                     | 0 trường    | TC-UNIT-009 (kiểm tra field DTO) | ADR-M4-008                   |
| Consent gate          | Không đọc hồ sơ`consent_given = 0`                          | 100%          | TC-INT-001                        | **BR-04**              |
| Ownership             | Khách chỉ thao tác đơn của**chính tài khoản mình** | 100%          | TC-E2E-003 (IDOR)                 | BR-03                        |
| Price integrity       | Không đọc giá / tổng tiền từ request                        | 0             | TC-E2E-005                        | ADR-M4-004                   |
| Gateway integrity     | Return URL phải xác minh chữ ký SYS-01                         | 100%          | TC-E2E-006                        | ADR-M4-006                   |
| SQL Injection         | `PreparedStatement`                                              | 0 nối chuỗi | Rà code + TC-E2E-004             | Coding-Convention §9.1      |
| XSS                   | `<c:out>` cho `special_instructions`, tên món                | 0 scriptlet   | TC-E2E-004                        | Coding-Convention §9.4      |
| Logging               | Không log tên dị ứng / bệnh lý                               | 0             | §14.2                            | Coding-Convention §8.2      |

### 4.4. Scalability & Capacity Planning

300 `meal_order_item`/ngày + 40 `extra_fb_order`/ngày → khoảng 125.000 dòng/năm. Truy vấn nóng: UC17 gom theo `(order_date, meal_time)`. Index đề xuất ở §5.2.4 — **chưa áp dụng**, cần chủ `resort.sql` duyệt.

---

## 5. Static Modeling

### 5.1. Class Diagram (PlantUML)

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** so với sơ đồ dưới đây, code hiện tại **không có** `AlacartePaymentReturnServlet`, `PaymentDao` (phía M4) và `PaymentGatewayClient`; **có thêm** `StaySelectServlet`, `FnbGuard`, `KitchenRole`; ba lớp thuần mang tên `MenuSafetyUtil`, `KitchenCutoffUtil`, `MealPlanUtil` (§0.5 S1, S3, S5, S6).

```plantuml
@startuml Module4_Dietary_FB_ClassDiagram
skinparam classAttributeIconSize 0
skinparam classFontStyle bold
skinparam backgroundColor #FAFAFA
skinparam ArrowColor #555555
skinparam ClassBorderColor #2E75B6
skinparam ClassHeaderBackgroundColor #D5E8F0

package "controller.fnb" {
  class PreselectMealServlet <<UC16>>
  class OrderAlacarteServlet <<UC19>>
  class AlacartePaymentReturnServlet <<UC19 SYS-01>>
  class MealPrepDashboardServlet <<UC17>>
  class MealOrderDetailServlet <<UC17/UC18>>
  class UpdateMealOrderStatusServlet <<UC18>>
}

package "service" {
  interface MealOrderService <<interface>> {
    + getFilteredMenu(guestProfileId : int, date : LocalDate, mealTime : MealTime) : FilteredMenuResponse
    + getMySelections(guestProfileId : int, date : LocalDate) : List<MealOrderResponse>
    + saveSelection(guestProfileId : int, actorAccountId : int, req : MealSelectionRequest) : MealOrderResponse
    + cancelSelection(guestProfileId : int, actorAccountId : int, mealOrderId : int) : void
    + getPrepDashboard(date : LocalDate, actorAccountId : int) : PrepDashboardResponse
    + getKitchenOrderDetail(orderRef : KitchenOrderRef, actorAccountId : int) : KitchenOrderDetailResponse
    + updateStatus(orderRef : KitchenOrderRef, next : MealOrderStatus, actorAccountId : int) : void
  }
  interface ExtraFbService <<interface>> {
    + getAlacarteMenu(guestProfileId : int) : FilteredMenuResponse
    + placeOrder(guestProfileId : int, actorAccountId : int, req : ExtraFbOrderRequest) : ExtraFbOrderResponse
    + completePayment(callback : PaymentCallback) : ExtraFbOrderResponse
  }
}

package "service.impl" {
  class MealOrderServiceImpl
  class ExtraFbServiceImpl
  class MenuSafetyFilter <<pure>> {
    + filter(items : List<MenuItem>, profile : DietProfile) : FilterResult
    {static} + tokens(raw : String) : Set<String>
  }
}

package "util" {
  class KitchenCutoffPolicy <<config>> {
    + isOpen(date : LocalDate, mealTime : MealTime, now : LocalDateTime) : boolean
    + cutoffAt(date : LocalDate, mealTime : MealTime) : LocalDateTime
  }
  class MealPlanPolicy <<pure>> {
    + includes(mealPlan : String, mealTime : MealTime) : boolean
  }
}

package "constant" {
  enum MealTime {
    BREAKFAST("Breakfast")
    LUNCH("Lunch")
    DINNER("Dinner")
  }
  enum MealOrderStatus {
    PENDING_PAYMENT("Pending Payment")
    ORDERED("Ordered")
    PREPARING("Preparing")
    READY_FOR_DELIVERY("Ready for Delivery")
    DELIVERED("Delivered")
    CANCELLED("Cancelled")
    + toDbValue() : String
    + fromDbValue(v : String) : MealOrderStatus
    + canTransitionTo(next) : boolean
  }
  enum PaymentMode {
    ROOM
    PAY_AT_USE
  }
  enum HealthDataCategory {
    FOOD_ALLERGY
    PHYSICAL_CONDITION
    DIETARY_PREFERENCE
  }
}

package "dao (owned by Module 4)" {
  interface MenuItemDao <<interface>> {
    + findAvailableByMealType(mealType : String) : List<MenuItem>
    + findByIds(conn, ids : Collection<Integer>) : Map<Integer, MenuItem>
  }
  interface DailyMealOrderDao <<interface>> {
    + findActiveByGuestAndMeal(conn, guestProfileId, date, mealTime) : DailyMealOrder
    + findByGuestAndDate(guestProfileId, date) : List<DailyMealOrder>
    + findByIdAndGuest(conn, mealOrderId, guestProfileId) : DailyMealOrder
    + insert(conn, order : DailyMealOrder) : int
    + replaceItems(conn, mealOrderId, items : List<MealOrderItem>) : void
    + updateInstructions(conn, mealOrderId, text : String) : int
    + updateStatus(conn, mealOrderId, from : String, to : String) : int
    + findKitchenRowsByDate(date : LocalDate) : List<KitchenOrderRow>
  }
  interface ExtraFbOrderDao <<interface>> {
    + insert(conn, order : ExtraFbOrder) : int
    + insertItems(conn, extraFbOrderId, items : List<ExtraFbOrderItem>) : void
    + findByTxnRefForUpdate(conn, gatewayTxnRef : String) : ExtraFbOrder
    + updateStatus(conn, extraFbOrderId, from : String, to : String) : int
    + cancelExpiredPending(conn, olderThan : LocalDateTime) : int
    + findKitchenRowsByDate(date : LocalDate) : List<KitchenOrderRow>
  }
}

package "dao (owned by other modules — M4 reads / limited INSERT only)" {
  interface HealthProfileDao <<M1>> {
    + findOwnDietProfile(guestProfileId : int) : List<HealthProfile>
    + findKitchenSafeByOrderDate(date : LocalDate) : Map<String, List<KitchenDietFlag>>
  }
  interface RoomBookingDao <<M2>> {
    + findActiveStayForGuest(guestProfileId : int) : ActiveStay
  }
  interface FolioDao <<M5>> {
    + findOpenByRoomBookingForUpdate(conn, roomBookingId : int) : Folio
  }
  interface FolioLineItemDao <<M5>> {
    + insertM4Charge(conn, item : FolioLineItem) : int
  }
  interface PaymentDao <<M5>> {
    + insertPointOfUse(conn, payment : Payment) : int
  }
  interface AuditLogDao <<shared>> {
    + insert(conn, log : AuditLog) : int
  }
  interface PaymentGatewayClient <<M5 / SYS-01>> {
    + createPaymentUrl(txnRef : String, amount : BigDecimal, returnUrl : String) : String
    + verifyCallback(params : Map<String,String>) : PaymentCallback
  }
}

PreselectMealServlet --> MealOrderService
MealPrepDashboardServlet --> MealOrderService
MealOrderDetailServlet --> MealOrderService
UpdateMealOrderStatusServlet --> MealOrderService
OrderAlacarteServlet --> ExtraFbService
AlacartePaymentReturnServlet --> ExtraFbService

MealOrderServiceImpl ..|> MealOrderService
ExtraFbServiceImpl ..|> ExtraFbService
MealOrderServiceImpl --> MenuSafetyFilter
MealOrderServiceImpl --> KitchenCutoffPolicy
MealOrderServiceImpl --> MealPlanPolicy
MealOrderServiceImpl --> DailyMealOrderDao
MealOrderServiceImpl --> ExtraFbOrderDao : UC17 also aggregates extra orders
MealOrderServiceImpl --> MenuItemDao
MealOrderServiceImpl --> HealthProfileDao
MealOrderServiceImpl --> RoomBookingDao
MealOrderServiceImpl --> AuditLogDao
ExtraFbServiceImpl --> MenuSafetyFilter
ExtraFbServiceImpl --> ExtraFbOrderDao
ExtraFbServiceImpl --> MenuItemDao
ExtraFbServiceImpl --> FolioDao
ExtraFbServiceImpl --> FolioLineItemDao
ExtraFbServiceImpl --> PaymentDao
ExtraFbServiceImpl --> PaymentGatewayClient
ExtraFbServiceImpl --> RoomBookingDao
ExtraFbServiceImpl --> HealthProfileDao
ExtraFbServiceImpl --> AuditLogDao
@enduml
```

> Controller không phụ thuộc DAO / Model (ADR-001 constraint 1). `KitchenOrderRef` gói `(type: MEAL|EXTRA, id)` vì dashboard bếp hiển thị cả đơn bữa ăn và đơn gọi thêm.

### 5.2. Data Structure — SQL Server DDL

#### 5.2.1. Bảng Module 4 sở hữu (trích nguyên văn `resort.sql`, KHÔNG SỬA)

```sql
CREATE TABLE menu_item (
    menu_item_id   INT IDENTITY(1,1) PRIMARY KEY,
    item_name      NVARCHAR(150) NOT NULL,
    description    NVARCHAR(MAX) NULL,
    category       NVARCHAR(100) NOT NULL,
    meal_type      NVARCHAR(100) NOT NULL,          -- Breakfast | Lunch | Dinner | A-la-carte (convention §0.3 L9)
    price          DECIMAL(18,2) NOT NULL,          -- BigDecimal
    allergens      NVARCHAR(MAX) NOT NULL,          -- comma-separated list (ADR-M4-007); '' = none
    dietary_tags   NVARCHAR(MAX) NULL,              -- e.g. 'Vegan, Gluten-Free'
    is_available   BIT NOT NULL CONSTRAINT DF_menu_available DEFAULT 1,
    CONSTRAINT CK_menu_price CHECK (price >= 0)
);

CREATE TABLE daily_meal_order (
    meal_order_id        INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id      INT NOT NULL,              -- FK room_booking (the room currently occupied)
    order_date           DATE NOT NULL,
    meal_time            NVARCHAR(50) NOT NULL,     -- MealTime.toDbValue()
    order_status         NVARCHAR(50) NOT NULL,     -- MealOrderStatus.toDbValue()
    is_package_included  BIT NOT NULL,              -- 1 = meal included in the package (UC16)
    special_instructions NVARCHAR(MAX) NULL,        -- note for the kitchen; may contain the [D6] line
    CONSTRAINT FK_daily_meal_room_booking FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);

CREATE TABLE meal_order_item (
    order_item_id        INT IDENTITY(1,1) PRIMARY KEY,
    meal_order_id        INT NOT NULL,
    menu_item_id         INT NOT NULL,
    quantity             INT NOT NULL,
    item_price_at_order  DECIMAL(18,2) NOT NULL,    -- ADR-M4-004
    CONSTRAINT CK_meal_item_quantity CHECK (quantity > 0),
    CONSTRAINT CK_meal_item_price    CHECK (item_price_at_order >= 0),
    CONSTRAINT FK_meal_item_order FOREIGN KEY (meal_order_id) REFERENCES daily_meal_order(meal_order_id),
    CONSTRAINT FK_meal_item_menu  FOREIGN KEY (menu_item_id)  REFERENCES menu_item(menu_item_id)
);

CREATE TABLE extra_fb_order (
    extra_fb_order_id  INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id    INT NOT NULL,
    order_date         DATE NOT NULL,
    order_time         DATETIME2 NOT NULL,
    total_amount       DECIMAL(18,2) NOT NULL,      -- computed on the server
    order_status       NVARCHAR(50) NOT NULL,       -- MealOrderStatus.toDbValue()
    CONSTRAINT CK_extra_fb_total CHECK (total_amount >= 0),
    CONSTRAINT FK_extra_fb_room_booking FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);

CREATE TABLE extra_fb_order_item (
    extra_fb_item_id     INT IDENTITY(1,1) PRIMARY KEY,
    extra_fb_order_id    INT NOT NULL,
    menu_item_id         INT NOT NULL,
    quantity             INT NOT NULL,
    item_price_at_order  DECIMAL(18,2) NOT NULL,
    CONSTRAINT CK_extra_fb_item_quantity CHECK (quantity > 0),
    CONSTRAINT CK_extra_fb_item_price    CHECK (item_price_at_order >= 0),
    CONSTRAINT FK_extra_fb_item_order FOREIGN KEY (extra_fb_order_id) REFERENCES extra_fb_order(extra_fb_order_id),
    CONSTRAINT FK_extra_fb_item_menu  FOREIGN KEY (menu_item_id)      REFERENCES menu_item(menu_item_id)
);
```

**Invariant ứng dụng (Module 4 đảm bảo):**

| #  | Invariant                                                                                                                                          | Nơi đảm bảo                         |
| -- | -------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| I1 | `extra_fb_order.total_amount = Σ(quantity × item_price_at_order)`                                                                              | `ExtraFbServiceImpl.calculateTotal()` |
| I2 | Đơn chế độ ROOM ở trạng thái khác`Cancelled` có đúng 1 `folio_line_item` `charge_type = 'EXTRA_FB'` mô tả chứa `EXTRA-<id>` | ADR-M4-002                              |
| I3 | Đơn PAY_AT_USE trạng thái`Ordered` trở đi có đúng 1 `folio_line_item` và 1 `payment` `Point of Use` cùng số tiền              | ADR-M4-006                              |
| I4 | Đơn`Pending Payment` không có `folio_line_item` và không hiện ở bếp                                                                   | ADR-M4-006                              |
| I5 | `daily_meal_order.is_package_included = 1` chỉ cho bữa thuộc `included_meal_plan`                                                           | `MealPlanPolicy`                      |
| I6 | Mỗi`(ordered_by_guest_profile_id, order_date, meal_time)` có tối đa 1 đơn khác `Cancelled`                                              | ADR-M4-005 + unique index đề xuất    |

#### 5.2.2. Cột của module khác mà Module 4 dùng

| Bảng (chủ)             | Đọc                                                                                                        | Ghi                                                                                                              | Ghi chú                                                                                             |
| ------------------------ | ------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `health_profile` (M1)  | `guest_profile_id`, `data_category`, `condition_name`, `severity`, `consent_given`, `is_deleted` | —                                                                                                               | **Không** đọc `notes_encrypted` ở ngữ cảnh bếp                                        |
| `room_booking` (M2)    | `room_booking_id`, `booking_id`, `assigned_villa_number`, `status`                                   | —                                                                                                               | Chỉ nhận`status = 'Checked-In'`                                                                  |
| `booking` (M2)         | `booking_id`, `package_id`, `check_in_date`, `check_out_date`                                        | —                                                                                                               | Ngày đặt món ∈`[check_in_date, check_out_date]`                                               |
| `retreat_package` (M1) | `included_meal_plan`                                                                                       | —                                                                                                               | `MealPlanPolicy`                                                                                   |
| `folio` (M5)           | `folio_id`, `folio_status`                                                                               | —                                                                                                               | Khoá`UPDLOCK`                                                                                     |
| `folio_line_item` (M5) | —                                                                                                           | `folio_id`, `charge_type`, `description`, `amount`, `charge_date`, `source_module`                   | **Chỉ INSERT**, `source_module = 'M4'`, `charge_type = 'EXTRA_FB'`                        |
| `payment` (M5)         | —                                                                                                           | `folio_id`, `payment_type`, `amount`, `payment_method`, `gateway_ref`, `payment_status`, `paid_at` | **Chỉ INSERT**, `payment_type = 'Point of Use'` (DEP-3), `payment_method = 'Credit Card'` |
| `audit_log` (shared)   | —                                                                                                           | `account_id`, `action`, `entity_affected`, `details`                                                     | **Chỉ INSERT**                                                                                |

#### 5.2.3. Câu SQL lõi (DAO dùng nguyên văn, chỉ thay `?`)

```sql
-- Q-OWN (HealthProfileDao.findOwnDietProfile) — the guest reads THEIR OWN profile to filter the menu
SELECT hp.health_profile_id, hp.data_category, hp.condition_name, hp.severity
FROM   health_profile hp
WHERE  hp.guest_profile_id = ?                                   -- from the session, NOT from the request
  AND  hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND  hp.consent_given = 1 AND hp.is_deleted = 0;

-- Q-COMPANION (HealthProfileDao.findCompanionDietByRoomBookingId) — D6, added 2026-11-10
-- profiles the booker declared on behalf of guests who are ONLY NAMED in the declaration of THIS room; WARNING only, no filtering
SELECT hp.health_profile_id, hp.data_category, hp.condition_name, hp.severity
FROM   health_profile hp
JOIN   residence_declaration rd ON rd.declaration_id = hp.declaration_id
WHERE  rd.room_booking_id = ?                                    -- the guest's selected room (already checked in the Service)
  AND  hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND  hp.consent_given = 1 AND hp.is_deleted = 0;

-- Q-KITCHEN (HealthProfileDao.findKitchenSafeByOrderDate) — ADR-M4-001, by the person WHO PLACED THE ORDER
-- (2026-11-10) orders with more than 1 serving (D6) also add the room's companion profiles; DISTINCT avoids duplicate flags; no names
SELECT DISTINCT o.meal_order_id AS order_id, N'MEAL' AS order_type,
       hp.data_category, hp.condition_name, hp.severity
FROM   daily_meal_order o
JOIN   health_profile hp ON (hp.guest_profile_id = o.ordered_by_guest_profile_id   -- DEP-1
       OR ((SELECT SUM(i.quantity) FROM meal_order_item i WHERE i.meal_order_id = o.meal_order_id) > 1
           AND hp.declaration_id IN (SELECT rd.declaration_id FROM residence_declaration rd
                                     WHERE rd.room_booking_id = o.room_booking_id)))
WHERE  o.order_date = ? AND o.order_status NOT IN (N'Cancelled', N'Pending Payment')
  AND  hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND  hp.is_deleted = 0 AND hp.consent_given = 1
UNION ALL
SELECT DISTINCT e.extra_fb_order_id, N'EXTRA', hp.data_category, hp.condition_name, hp.severity
FROM   extra_fb_order e
JOIN   health_profile hp ON (hp.guest_profile_id = e.ordered_by_guest_profile_id   -- DEP-2
       OR ((SELECT SUM(i.quantity) FROM extra_fb_order_item i WHERE i.extra_fb_order_id = e.extra_fb_order_id) > 1
           AND hp.declaration_id IN (SELECT rd.declaration_id FROM residence_declaration rd
                                     WHERE rd.room_booking_id = e.room_booking_id)))
WHERE  e.order_date = ? AND e.order_status NOT IN (N'Cancelled', N'Pending Payment')
  AND  hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND  hp.is_deleted = 0 AND hp.consent_given = 1;

-- Q-KROWS (DailyMealOrderDao.findKitchenRowsByDate) — UC17, ADR-M4-008: NO guest name
SELECT o.meal_order_id, o.meal_time, o.order_status, o.special_instructions,
       rb.assigned_villa_number, mi.item_name, i.quantity
FROM   daily_meal_order o
JOIN   room_booking rb    ON rb.room_booking_id = o.room_booking_id
JOIN   meal_order_item i  ON i.meal_order_id   = o.meal_order_id
JOIN   menu_item mi       ON mi.menu_item_id   = i.menu_item_id
WHERE  o.order_date = ? AND o.order_status NOT IN (N'Cancelled', N'Pending Payment')
ORDER BY o.meal_time, mi.item_name;

-- Q-KROWS-EX (ExtraFbOrderDao.findKitchenRowsByDate) — extra orders for the kitchen, NO guest name
SELECT e.extra_fb_order_id, e.order_time, e.order_status,
       rb.assigned_villa_number, mi.item_name, i.quantity
FROM   extra_fb_order e
JOIN   room_booking rb        ON rb.room_booking_id   = e.room_booking_id
JOIN   extra_fb_order_item i  ON i.extra_fb_order_id  = e.extra_fb_order_id
JOIN   menu_item mi           ON mi.menu_item_id      = i.menu_item_id
WHERE  e.order_date = ? AND e.order_status NOT IN (N'Cancelled', N'Pending Payment')
ORDER BY e.order_time;

-- Q-ACTIVE (DailyMealOrderDao.findActiveByGuestAndMeal) — ADR-M4-005, lock so two tabs cannot save at once
SELECT o.meal_order_id, o.order_status, o.special_instructions
FROM   daily_meal_order o WITH (UPDLOCK, HOLDLOCK)
WHERE  o.ordered_by_guest_profile_id = ? AND o.order_date = ? AND o.meal_time = ?
  AND  o.order_status <> N'Cancelled';

-- Q-STATUS (DailyMealOrderDao.updateStatus / ExtraFbOrderDao.updateStatus) — compare-and-set
UPDATE daily_meal_order SET order_status = ?
WHERE  meal_order_id = ? AND order_status = ?;

-- Q-FOLIO (FolioDao.findOpenByRoomBookingForUpdate)
SELECT f.folio_id, f.folio_status
FROM   folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  f.room_booking_id = ? AND f.folio_status = N'Open';

-- Q-CHARGE (FolioLineItemDao.insertM4Charge)
INSERT INTO folio_line_item (folio_id, charge_type, description, amount, charge_date, source_module)
VALUES (?, N'EXTRA_FB', ?, ?, ?, N'M4');

-- Q-PAY (PaymentDao.insertPointOfUse) — DEP-3
INSERT INTO payment (folio_id, payment_type, amount, payment_method, gateway_ref, payment_status, paid_at)
VALUES (?, N'Point of Use', ?, N'Credit Card', ?, N'Completed', ?);

-- Q-TXN (ExtraFbOrderDao.findByTxnRefForUpdate) — idempotent callback
SELECT e.extra_fb_order_id, e.room_booking_id, e.total_amount, e.order_status, e.payment_mode
FROM   extra_fb_order e WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  e.gateway_txn_ref = ?;

-- Q-EXPIRE (ExtraFbOrderDao.cancelExpiredPending)
UPDATE extra_fb_order SET order_status = N'Cancelled'
WHERE  order_status = N'Pending Payment' AND order_time < ?;
```

#### 5.2.4. Migration M4-MIG-001 (**đã gộp vào `resort.sql`**, không chạy riêng)

```sql
-- DEP-1: who placed the meal order (ADR-M4-005)
ALTER TABLE daily_meal_order ADD ordered_by_guest_profile_id INT NULL
    CONSTRAINT FK_daily_meal_guest REFERENCES guest_profile(guest_profile_id);
CREATE UNIQUE INDEX UX_daily_meal_guest_slot
    ON daily_meal_order (ordered_by_guest_profile_id, order_date, meal_time)
    WHERE order_status <> N'Cancelled' AND ordered_by_guest_profile_id IS NOT NULL;
ALTER TABLE daily_meal_order ADD CONSTRAINT CK_daily_meal_status CHECK (order_status IN
    (N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered', N'Cancelled'));
ALTER TABLE daily_meal_order ADD CONSTRAINT CK_daily_meal_time CHECK (meal_time IN (N'Breakfast', N'Lunch', N'Dinner'));

-- DEP-2: who placed the extra order + payment mode (ADR-M4-006)
ALTER TABLE extra_fb_order ADD ordered_by_guest_profile_id INT NULL
    CONSTRAINT FK_extra_fb_guest REFERENCES guest_profile(guest_profile_id);
ALTER TABLE extra_fb_order ADD payment_mode NVARCHAR(20) NOT NULL
    CONSTRAINT DF_extra_fb_payment_mode DEFAULT N'ROOM'
    CONSTRAINT CK_extra_fb_payment_mode CHECK (payment_mode IN (N'ROOM', N'PAY_AT_USE'));
ALTER TABLE extra_fb_order ADD gateway_txn_ref NVARCHAR(100) NULL;
CREATE UNIQUE INDEX UX_extra_fb_txn ON extra_fb_order (gateway_txn_ref) WHERE gateway_txn_ref IS NOT NULL;
ALTER TABLE extra_fb_order ADD CONSTRAINT CK_extra_fb_status CHECK (order_status IN
    (N'Pending Payment', N'Ordered', N'Preparing', N'Ready for Delivery', N'Delivered', N'Cancelled'));

-- DEP-3: allow point-of-use payment (coordinate with Module 5 — Module 5 may need other values)
ALTER TABLE payment DROP CONSTRAINT CK_payment_type;
ALTER TABLE payment ADD CONSTRAINT CK_payment_type CHECK (payment_type IN (N'Refund', N'Point of Use'));

-- Performance (optional)
CREATE INDEX IX_daily_meal_date ON daily_meal_order (order_date, meal_time) INCLUDE (order_status, room_booking_id);
CREATE INDEX IX_extra_fb_date   ON extra_fb_order (order_date) INCLUDE (order_status, room_booking_id);
CREATE INDEX IX_health_guest_cat ON health_profile (guest_profile_id, data_category) INCLUDE (consent_given, is_deleted);
```

> Các thay đổi trên đã nằm trong `03-Design/Database/resort.sql`. File `M4-MIG-001_proposed.sql` và `rollback_M4-MIG-001.sql` đã gỡ khỏi repo (29/10/2026); đoạn SQL ở đây chỉ để tham khảo, **không chạy** trên DB tạo từ `resort.sql` (cột và ràng buộc đã có).

---

## 6. Dynamic Modeling

### 6.1. Sequence — UC16 Pre-select Meals (Happy Path)

```plantuml
@startuml M4_UC16_HappyPath
skinparam backgroundColor #FAFAFA
actor "Guest (account G)" as G
participant "AuthFilter" as F
participant "PreselectMealServlet" as C
participant "MealOrderServiceImpl" as S
participant "MenuSafetyFilter" as MF
participant "KitchenCutoffPolicy" as K
participant "DailyMealOrderDaoImpl" as D
database "SQL Server" as DB

G -> F : GET /fnb/meals?date=2026-10-21&mealTime=Lunch
F -> F : BR-03: role = Guest?
F -> C
C -> S : getFilteredMenu(guestProfileId(session), date, LUNCH)
S -> DB : RoomBookingDao.findActiveStayForGuest(G)  // L13
S -> S : MealPlanPolicy.includes(plan, LUNCH)?
S -> DB : HealthProfileDao.findOwnDietProfile(G)   // Q-OWN
S -> DB : MenuItemDao.findAvailableByMealType("Lunch")
S -> MF : filter(items, profile)
MF --> S : FilterResult(safeItems, removedCount, profileComplete)
S -> K : isOpen(date, LUNCH, now)
S --> C : FilteredMenuResponse(items, removedCount, profileComplete, cutoffAt, open)
C --> G : views/fnb/meal-selection.jsp

G -> C : POST /fnb/meals (date, mealTime=Lunch, items=[{12,1}], instructions)
C -> S : saveSelection(G, actor, MealSelectionRequest)
activate S
S -> K : isOpen(...)  // EF16-2
S -> DB : BEGIN TRAN
S -> D : findActiveByGuestAndMeal(conn, G, date, LUNCH)   // Q-ACTIVE (UPDLOCK)
alt no existing order
  S -> D : insert(conn, DailyMealOrder{Ordered, is_package_included=1, ordered_by=G})
else order exists with status Ordered
  S -> S : AF16-1: edit the existing order (keep meal_order_id)
end
S -> DB : MenuItemDao.findByIds(conn, ids)   // ADR-M4-004 price from DB
S -> MF : re-filter the selected items (guards against a tampered request)
S -> D : replaceItems(conn, mealOrderId, items)
S -> DB : AuditLogDao.insert(CREATE/UPDATE daily_meal_order#id)
S -> DB : COMMIT
S --> C : MealOrderResponse
deactivate S
C --> G : redirect /fnb/meals/confirmation?id=...
@enduml
```

> Bước "filter lại các món được chọn" là bắt buộc: client có thể gửi `menuItemId` của món đã bị ẩn. Món không an toàn trong request → `M4-010`.

### 6.2. Sequence — UC19 ROOM Mode, Folio Error (Error Path)

```plantuml
@startuml M4_UC19_Room_ErrorPath
skinparam backgroundColor #FAFAFA
actor Guest as G
participant "OrderAlacarteServlet" as C
participant "ExtraFbServiceImpl" as S
participant "ExtraFbOrderDaoImpl" as E
participant "FolioDaoImpl" as FD
database "SQL Server" as DB

G -> C : POST /fnb/alacarte (items, paymentMode=ROOM)
C -> S : placeOrder(G, actor, req)
S -> DB : BEGIN TRAN
S -> E : insert(conn, ExtraFbOrder{Ordered, ROOM})
S -> E : insertItems(conn, ...)
S -> FD : findOpenByRoomBookingForUpdate(conn, rb)   // Q-FOLIO
FD --> S : null (no Open folio / already Finalized)
S -> DB : ROLLBACK   // ADR-M4-002: never leave an orphan order
S --> C : BusinessException M4-006
C --> G : alacarte.jsp + "No open folio. Please choose Pay now or contact reception"
@enduml
```

### 6.3. Sequence — UC19 PAY_AT_USE Mode (ADR-M4-006)

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** luồng PAY_AT_USE **không được triển khai** (bỏ từ v1.3, §0.5 S1). Sơ đồ giữ lại làm lịch sử.

```plantuml
@startuml M4_UC19_PayAtUse
skinparam backgroundColor #FAFAFA
actor Guest as G
participant "OrderAlacarteServlet" as C
participant "AlacartePaymentReturnServlet" as R
participant "ExtraFbServiceImpl" as S
participant "PaymentGatewayClient\n(SYS-01)" as PG
database "SQL Server" as DB

G -> C : POST /fnb/alacarte (items, paymentMode=PAY_AT_USE)
C -> S : placeOrder(...)
S -> DB : BEGIN; INSERT extra_fb_order{Pending Payment, PAY_AT_USE, txnRef}; items; COMMIT
S -> PG : createPaymentUrl(txnRef, total, returnUrl)
S --> C : ExtraFbOrderResponse(paymentUrl)
C --> G : 302 redirect → payment gateway

G -> PG : pay
PG -> R : GET /fnb/alacarte/payment-return?vnp_TxnRef=...&vnp_SecureHash=...
R -> S : completePayment(PaymentGatewayClient.verifyCallback(params))
alt invalid signature
  S --> R : BusinessException M4-012 (nothing written)
else success
  S -> DB : BEGIN
  S -> DB : findByTxnRefForUpdate(txnRef)   // Q-TXN
  alt order_status = Ordered (repeated call)
    S -> DB : COMMIT (no extra write)   // idempotent
  else order_status = Pending Payment
    S -> DB : FolioDao.findOpenByRoomBookingForUpdate
    S -> DB : INSERT folio_line_item (EXTRA_FB, M4)
    S -> DB : INSERT payment (Point of Use, Completed)
    S -> DB : UPDATE extra_fb_order → Ordered (CAS from Pending Payment)
    S -> DB : INSERT audit_log
    S -> DB : COMMIT
  end
else failed / guest cancelled
  S -> DB : UPDATE extra_fb_order → Cancelled (CAS from Pending Payment)
end
R --> G : views/fnb/meal-order-confirmation.jsp
@enduml
```

### 6.4. State Machine — `order_status` (both `daily_meal_order` and `extra_fb_order`)

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** máy trạng thái **hiện hành** theo `MealOrderStatus.canTransitionTo()` là sơ đồ ngay dưới đây; sơ đồ 2026-10-05 phía sau giữ lại làm lịch sử.

```plantuml
@startuml M4_OrderStatus_StateMachine_v1_6
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6

state "Ready for Delivery" as RFD

[*] --> Ordered : UC16 save selection\nUC19 charge to room
Ordered --> Ordered : AF16-1 edit dishes\n[before cut-off and within change window, UC16 orders only]
Ordered --> Cancelled : guest cancels\n[before cut-off and within change window, UC16 orders only]
Ordered --> Preparing : UC18 Chef / Admin
Preparing --> RFD : UC18 Chef / Admin
RFD --> Delivered : UC18 F&B Staff / Admin
Delivered --> Returned : UC18 F&B Staff / Admin\n[guest returns the dish, with reason]
Delivered --> [*]
Returned --> [*]
Cancelled --> [*]
@enduml
```

> Quyền theo vai trò nằm ở `KitchenRole.mayMoveTo()`: Chef → `Preparing`, `Ready for Delivery`; F&B Staff → `Delivered`, `Returned`; Admin → cả bốn. Sai vai trò → `M4-004`; sai thứ tự hoặc bị chen (CAS trả 0 dòng) → `M4-007`. Phía khách, thanh tình trạng món hiện "Đã trả lại" khi đơn ở `Returned`.

```plantuml
@startuml M4_OrderStatus_StateMachine
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6

state "Pending Payment" as PP
state "Ready for Delivery" as RFD

[*] --> Ordered : UC16 save selection\nUC19 ROOM mode
[*] --> PP : UC19 PAY_AT_USE mode
PP --> Ordered : SYS-01 confirms\n(write folio + payment)
PP --> Cancelled : SYS-01 fails / over 15 minutes
Ordered --> Ordered : AF16-1 edit dishes\n[before cut-off, UC16 orders only]
Ordered --> Cancelled : guest cancels\n[before cut-off, UC16 orders only]
Ordered --> Preparing : UC18 kitchen starts
Preparing --> RFD : UC18
RFD --> Delivered : UC18 delivered
Delivered --> [*]
Cancelled --> [*]
@enduml
```

> **⚠️ Invariant bất biến:**
>
> 1. Chỉ các chuyển tiếp trong sơ đồ là hợp lệ; `MealOrderStatus.canTransitionTo()` là nguồn sự thật duy nhất.
> 2. Đơn UC19 **không** được khách huỷ sau khi đã `Ordered` (đã ghi phí). Huỷ đơn đã tính phí là nghiệp vụ của Module 5 (ghi dòng bù trừ).
> 3. Mọi `UPDATE order_status` dùng compare-and-set (`WHERE order_status = ?`) để hai thao tác đồng thời không ghi đè nhau.
> 4. `Pending Payment` không bao giờ hiện trên dashboard bếp.

---

## 7. Domain Event Catalog

> Dự án không có message broker. "Event" được ghi thành **một dòng `audit_log`** trong cùng transaction với thay đổi dữ liệu (`details` là JSON, không chứa dữ liệu sức khoẻ). Module khác đọc trạng thái trực tiếp từ bảng.

### 7.1. Events Published

| Event Name                    | Trigger                                         | Publisher                | Subscriber(s)                                     | Ghi vào`audit_log`                                                                                                   | Async? |
| ----------------------------- | ----------------------------------------------- | ------------------------ | ------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | ------ |
| `MealSelectionSaved`        | UC16 lưu / sửa lựa chọn                     | `MealOrderServiceImpl` | Dashboard bếp (đọc bảng)                      | `action='CREATE'/'UPDATE'`, `entity_affected='daily_meal_order#<id>'`                                               | No     |
| `MealSelectionCancelled`    | Khách huỷ trước cutoff                      | `MealOrderServiceImpl` | Dashboard bếp                                    | `action='UPDATE'`                                                                                                     | No     |
| `MealOrderStatusChanged`    | UC18                                            | `MealOrderServiceImpl` | Khách (trang lịch sử), Module 5 (không dùng) | `action='UPDATE'`                                                                                                     | No     |
| `KitchenHealthDataAccessed` | UC17 / UC20 đọc dữ liệu dị ứng            | `MealOrderServiceImpl` | DPO (truy vết)                                   | `action='READ'`, `entity_affected='health_profile'`, `details` = số bản ghi, **không** có tên dị ứng | No     |
| `ExtraFbChargePosted`       | UC19 ROOM, hoặc PAY_AT_USE sau khi thanh toán | `ExtraFbServiceImpl`   | Module 5 (UC21 đọc`folio_line_item`)          | `action='CREATE'`, `entity_affected='folio_line_item#<id>'`                                                         | No     |
| `ExtraFbPaidAtUse`          | SYS-01 xác nhận                               | `ExtraFbServiceImpl`   | Module 5 (UC21 đọc`payment`)                  | `action='CREATE'`, `entity_affected='payment#<id>'`                                                                 | No     |
| `ExtraFbPaymentFailed`      | SYS-01 thất bại / hết hạn                   | `ExtraFbServiceImpl`   | —                                                | `action='UPDATE'`                                                                                                     | No     |

### 7.2. Events Consumed

| Event                                          | Source   | Cách tiêu thụ                                              | Xử lý                                       |
| ---------------------------------------------- | -------- | ------------------------------------------------------------- | --------------------------------------------- |
| Khách check-in / gắn tài khoản vào phòng | Module 2 | Đọc`RoomBookingDao.findActiveStayForGuest()` mỗi request | Không có phòng`Checked-In` → `M4-003` |
| Hồ sơ dị ứng thay đổi / bị xoá (BR-05) | Module 1 | Đọc trực tiếp`health_profile` mỗi lần lọc            | Không cache hồ sơ                          |
| Callback thanh toán                           | SYS-01   | `AlacartePaymentReturnServlet`                              | ADR-M4-006                                    |

### 7.3. Payload Schema (`audit_log.details`)

```json
{
  "event": "ExtraFbChargePosted",
  "version": "1.0",
  "occurredAt": "2026-10-21T12:05:31",
  "correlationId": "c1b0f3d6-6f2e-4a51-9a8f-2f8a3a1c9e11",
  "payload": { "extraFbOrderId": 57, "folioId": 12, "lineItemId": 301, "amount": "18.50", "paymentMode": "ROOM" }
}
```

> `correlationId` sinh trong Service (`UUID.randomUUID()`) ở đầu mỗi method ghi dữ liệu và được ghi kèm vào log server để truy vết. **Cấm** đưa `condition_name`, `severity`, `notes` vào `details`.

---

## 8. Interface Specification

> **Policy:** Mỗi interface khai báo `@version`. Breaking change phải tạo ADR mới. Service nhận `guestProfileId` / `actorAccountId` **đã lấy từ session ở Controller**, không bao giờ từ form.

### 8.1. Service Interface

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** chữ ký **hiện hành** trong `com.grandhaven.service` (khối 2026-10-05 phía sau giữ lại làm lịch sử). Khác biệt chính: lưu **cả ngày** trong một lần (`saveDaySelections`) thay cho từng bữa; mọi hàm phía khách nhận thêm `roomBookingId` (villa đã chọn, `null` = tự chọn khi chỉ có một kỳ lưu trú); `updateStatus` nhận `KitchenRole` và lý do; `ExtraFbService.completePayment` **không tồn tại** (§0.5 S1).

```java
public interface MealOrderService {
    int resolveGuestProfileId(int accountId);
    List<ActiveStay> listStays(int guestProfileId);
    DayPlanResponse getDayPlan(int guestProfileId, Integer roomBookingId, LocalDate date, LocalDate weekOf);
    void saveDaySelections(int guestProfileId, Integer roomBookingId, int actorAccountId, DaySelectionRequest request);
    void cancelSelection(int guestProfileId, int actorAccountId, int mealOrderId);

    PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId, boolean includeHealth);
    KitchenOrderCard getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId, boolean includeHealth);
    void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId, KitchenRole role, String reason);
}

public interface ExtraFbService {
    FilteredMenuResponse getAlacarteMenu(int guestProfileId, Integer roomBookingId);
    ExtraFbOrderResponse placeOrder(int guestProfileId, Integer roomBookingId, int actorAccountId, ExtraFbOrderRequest request);
}
```

> `includeHealth = false` khi vai trò là F&B Staff: Service không đọc `health_profile` và không ghi audit READ. Các hàm trên còn bản rút gọn (default) không có `roomBookingId` / `includeHealth` / `reason`.

```java
package com.grandhaven.service;

import com.grandhaven.constant.MealOrderStatus;
import com.grandhaven.constant.MealTime;
import com.grandhaven.dto.request.KitchenOrderRef;
import com.grandhaven.dto.request.MealSelectionRequest;
import com.grandhaven.dto.response.FilteredMenuResponse;
import com.grandhaven.dto.response.KitchenOrderDetailResponse;
import com.grandhaven.dto.response.MealOrderResponse;
import com.grandhaven.dto.response.PrepDashboardResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * MealOrderService — UC16, UC17, UC18 (UC20 is called inside UC17).
 *
 * <p>Layer: Service · Module: 4 · UC: UC16, UC17, UC18, UC20
 * <p>BR: BR-03, BR-04, BR-05 · ADR: ADR-M4-001, -003, -004, -005, -007, -008
 *
 * @version 1.0
 * @author  Vo Quang Truong
 */
public interface MealOrderService {

    /**
     * UC16 + EF16-1: menu filtered by the account's OWN profile (D6).
     * @throws BusinessException M4-003 when the account has no Checked-In room / the date is outside the stay
     * @throws BusinessException M4-008 when the meal is not part of the meal plan (MealPlanPolicy)
     */
    FilteredMenuResponse getFilteredMenu(int guestProfileId, LocalDate date, MealTime mealTime);

    /** UC16: the account's own selections for the day (including cancelled ones, to show history). */
    List<MealOrderResponse> getMySelections(int guestProfileId, LocalDate date);

    /**
     * UC16 + AF16-1: create or edit the account's selection for (date, mealTime).
     * Prices are read from the DB (ADR-M4-004). Items in the request are re-filtered (anti-tampering).
     * @throws BusinessException M4-001 invalid data
     * @throws BusinessException M4-002 past the cut-off
     * @throws BusinessException M4-005 item unavailable
     * @throws BusinessException M4-007 the order is in a status other than Ordered
     * @throws BusinessException M4-010 item not safe for the profile
     */
    MealOrderResponse saveSelection(int guestProfileId, int actorAccountId, MealSelectionRequest request);

    /**
     * Cancel a selection before the cut-off (Ordered → Cancelled).
     * @throws BusinessException M4-002, M4-007, M4-009 (not the account's order)
     */
    void cancelSelection(int guestProfileId, int actorAccountId, int mealOrderId);

    /**
     * UC17 + UC20: kitchen dashboard. Grouped by meal and by dish; allergy warnings per ORDER.
     * Never returns guest name / email / phone (ADR-M4-008). Writes an audit READ (KitchenHealthDataAccessed).
     */
    PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId);

    /** UC17/UC18: detail of one order for the kitchen. @throws BusinessException M4-009 */
    KitchenOrderDetailResponse getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId);

    /**
     * UC18: change status according to MealOrderStatus.canTransitionTo(). Compare-and-set.
     * @throws BusinessException M4-007 invalid transition / another operation got in first
     * @throws BusinessException M4-009 order not found
     */
    void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId);
}
```

```java
package com.grandhaven.service;

import com.grandhaven.dto.request.ExtraFbOrderRequest;
import com.grandhaven.dto.request.PaymentCallback;
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.dto.response.FilteredMenuResponse;

/**
 * ExtraFbService — UC19 order extras, charge to room or pay now.
 *
 * <p>Layer: Service · Module: 4 · UC: UC19 · BR: BR-02, BR-07
 * <p>ADR: ADR-M4-002, ADR-M4-004, ADR-M4-006
 *
 * @version 1.0
 */
public interface ExtraFbService {

    /** UC19: menu_item meal_type = 'A-la-carte', filtered by the account's profile (ADR-M4-007). */
    FilteredMenuResponse getAlacarteMenu(int guestProfileId);

    /**
     * UC19.
     * ROOM: order + items + folio_line_item + audit in ONE transaction → status Ordered.
     * PAY_AT_USE: order Pending Payment + txnRef; returns paymentUrl; NOT sent to the kitchen.
     * @throws BusinessException M4-001, M4-003, M4-005, M4-006 (ROOM, no Open folio), M4-010
     */
    ExtraFbOrderResponse placeOrder(int guestProfileId, int actorAccountId, ExtraFbOrderRequest request);

    /**
     * UC19 PAY_AT_USE: handle the SYS-01 return URL / IPN. Idempotent by txnRef.
     * Success: folio_line_item + payment(Point of Use) + Ordered in ONE transaction.
     * @throws BusinessException M4-012 invalid signature
     * @throws BusinessException M4-011 order expired / cancelled
     */
    ExtraFbOrderResponse completePayment(PaymentCallback callback);
}
```

### 8.2. Repository (DAO) Interface

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** chữ ký **hiện hành** của các DAO Module 4 dùng. So với khối 2026-10-05 phía sau: bỏ `findByTxnRefForUpdate`, `cancelExpiredPending`, `PaymentDao.insertPointOfUse`, `PaymentGatewayClient` (§0.5 S1); thêm các hàm đọc theo đơn, `findStatusForUpdate`, và hàm lấy **nhiều** kỳ lưu trú.

```java
public interface HealthProfileDao {            // the part Module 4 uses
    List<HealthProfile> findOwnDietProfile(int guestProfileId) throws SQLException;                                   // Q-OWN
    List<HealthProfile> findCompanionDietByRoomBookingId(int roomBookingId) throws SQLException;                      // Q-COMPANION
    Map<String, List<KitchenDietFlag>> findKitchenSafeByOrderDate(Connection conn, LocalDate date) throws SQLException; // Q-KITCHEN
    List<KitchenDietFlag> findKitchenSafeByOrder(Connection conn, String orderType, int orderId) throws SQLException;
}

public interface DailyMealOrderDao {
    DailyMealOrder findActiveByGuestAndMeal(Connection conn, int guestProfileId, LocalDate date, MealTime mealTime) throws SQLException;
    List<DailyMealOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException;
    List<MealOrderItem> findItems(int mealOrderId) throws SQLException;
    DailyMealOrder findByIdAndGuest(Connection conn, int mealOrderId, int guestProfileId) throws SQLException;
    int  insert(Connection conn, DailyMealOrder order) throws SQLException;
    void replaceItems(Connection conn, int mealOrderId, List<MealOrderItem> items) throws SQLException;
    int  updateInstructions(Connection conn, int mealOrderId, String text) throws SQLException;
    int  updateStatus(Connection conn, int mealOrderId, String fromDbValue, String toDbValue) throws SQLException;   // CAS
    String findStatusForUpdate(Connection conn, int mealOrderId) throws SQLException;
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;
    List<KitchenOrderRow> findKitchenRowsByOrder(int mealOrderId) throws SQLException;
}

public interface ExtraFbOrderDao {
    int  insert(Connection conn, ExtraFbOrder order) throws SQLException;
    void insertItems(Connection conn, int extraFbOrderId, List<ExtraFbOrderItem> items) throws SQLException;
    List<ExtraFbOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException;
    List<ExtraFbOrderItem> findItems(int extraFbOrderId) throws SQLException;
    int  updateStatus(Connection conn, int extraFbOrderId, String fromDbValue, String toDbValue) throws SQLException; // CAS
    String findStatusForUpdate(Connection conn, int extraFbOrderId) throws SQLException;
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;
    List<KitchenOrderRow> findKitchenRowsByOrder(int extraFbOrderId) throws SQLException;
}

public interface MenuItemDao {                 // the part Module 4 uses (menu administration methods belong to Master Data)
    List<MenuItem> findAvailableByMealType(String mealType) throws SQLException;
    Map<Integer, MenuItem> findByIds(Connection conn, Collection<Integer> ids) throws SQLException;
}

public interface RoomBookingDao {              // Module 2
    ActiveStay findActiveStayDetailForGuest(int guestProfileId) throws SQLException;
    List<ActiveStay> findActiveStayDetailsForGuest(int guestProfileId) throws SQLException;   // guest staying in several villas
}
public interface FolioDao {                    // Module 5
    Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException;  // returns folio_id, UPDLOCK
}
public interface FolioLineItemDao {            // Module 5 — Module 4 only INSERTs
    int insertM4Charge(Connection connection, FolioLineItem item) throws SQLException;
}
```

```java
package com.grandhaven.dao;

/**
 * HealthProfileDao — the table is owned by Module 1. Module 4 is READ-ONLY through the methods below.
 * SELECT * is FORBIDDEN; reading notes_encrypted in the kitchen context is FORBIDDEN.
 * @version 1.0
 */
public interface HealthProfileDao {

    /** Q-OWN: the signed-in guest's OWN profile, used to filter the menu (ADR-M4-007). */
    List<HealthProfile> findOwnDietProfile(int guestProfileId) throws SQLException;

    /** Q-COMPANION (D6, 2026-11-10): profiles of the room's companions WITHOUT an account — warning only. */
    List<HealthProfile> findCompanionDietByRoomBookingId(int roomBookingId) throws SQLException;

    /**
     * Q-KITCHEN (ADR-M4-001): key = "MEAL:<id>" or "EXTRA:<id>", value = list of flags (no guest name).
     * Three mandatory predicates: data_category IN ('FOOD_ALLERGY','DIETARY_PREFERENCE'), is_deleted = 0, consent_given = 1.
     */
    Map<String, List<KitchenDietFlag>> findKitchenSafeByOrderDate(LocalDate date) throws SQLException;
}
```

```java
package com.grandhaven.dao;

/** DailyMealOrderDao — owned by Module 4. No delete(): cancelling = moving to Cancelled. @version 1.0 */
public interface DailyMealOrderDao {
    DailyMealOrder findActiveByGuestAndMeal(Connection conn, int guestProfileId, LocalDate date, MealTime mealTime) throws SQLException; // Q-ACTIVE, UPDLOCK
    List<DailyMealOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException;
    DailyMealOrder findByIdAndGuest(Connection conn, int mealOrderId, int guestProfileId) throws SQLException;              // ownership
    int  insert(Connection conn, DailyMealOrder order) throws SQLException;                                                 // returns meal_order_id
    void replaceItems(Connection conn, int mealOrderId, List<MealOrderItem> items) throws SQLException;                      // DELETE meal_order_item + INSERT in the same tx
    int  updateInstructions(Connection conn, int mealOrderId, String text) throws SQLException;
    int  updateStatus(Connection conn, int mealOrderId, String fromDbValue, String toDbValue) throws SQLException;          // Q-STATUS, CAS
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;                                        // Q-KROWS
}
```

```java
package com.grandhaven.dao;

/** ExtraFbOrderDao — owned by Module 4. @version 1.0 */
public interface ExtraFbOrderDao {
    int  insert(Connection conn, ExtraFbOrder order) throws SQLException;
    void insertItems(Connection conn, int extraFbOrderId, List<ExtraFbOrderItem> items) throws SQLException;
    ExtraFbOrder findByTxnRefForUpdate(Connection conn, String gatewayTxnRef) throws SQLException;   // Q-TXN
    int  updateStatus(Connection conn, int extraFbOrderId, String fromDbValue, String toDbValue) throws SQLException;
    int  cancelExpiredPending(Connection conn, LocalDateTime olderThan) throws SQLException;          // Q-EXPIRE
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;
}
```

```java
package com.grandhaven.dao;

/** MenuItemDao — Module 1 master data, Module 4 read-only. @version 1.0 */
public interface MenuItemDao {
    List<MenuItem> findAvailableByMealType(String mealType) throws SQLException;
    Map<Integer, MenuItem> findByIds(Connection conn, Collection<Integer> ids) throws SQLException;  // current price, including unavailable items
}
```

```java
// DAOs of other modules — Module 4 needs the methods below (agree with the module owner before coding)
public interface RoomBookingDao {      // Module 2
    /** The account's Checked-In room: the booker OR a linked member (AD 2.8). null if none. */
    ActiveStay findActiveStayForGuest(int guestProfileId) throws SQLException;
}
public interface FolioDao {            // Module 5
    Folio findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException;   // Q-FOLIO
}
public interface FolioLineItemDao {    // Module 5 — Module 4 only INSERTs, no update/delete
    int insertM4Charge(Connection conn, FolioLineItem item) throws SQLException;                    // Q-CHARGE
}
public interface PaymentDao {          // Module 5 — Module 4 only INSERTs Point of Use
    int insertPointOfUse(Connection conn, Payment payment) throws SQLException;                    // Q-PAY
}
public interface PaymentGatewayClient { // SYS-01, provided by Module 5 / Module 2
    String createPaymentUrl(String txnRef, BigDecimal amount, String returnUrl);
    PaymentCallback verifyCallback(Map<String, String> params);   // valid=false when the signature is wrong
}
```

### 8.3. DTO

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** DTO **hiện hành** khác bảng 2026-10-05 phía sau ở các điểm: `DaySelectionRequest` (`LocalDate date`, `List<MealSelectionRequest> meals`) và `DayPlanResponse` (kỳ lưu trú, các ngày, `List<MealSection> meals`, đơn gọi thêm, `packageServings`, `isProfileComplete`, `removedCount`) thay cho `getFilteredMenu` / `MealOrderResponse`; `ExtraFbOrderRequest` gồm `LocalDate serviceDate`, `MealTime serveWith`, `List<OrderItemLine> items` — **không có** `PaymentMode`; `ExtraFbOrderResponse` không có `paymentMode`, `paymentUrl`, có thêm `serviceDate`, `serveWith`, `serveAt`; `KitchenOrderDetailResponse` gộp vào `KitchenOrderCard`; `FilterResult`, `DietProfile` nằm trong `MenuSafetyUtil`; `PaymentCallback` không được Module 4 dùng.

| DTO                                                             | Field                                                                                                                                                                                                                           | Ghi chú                                                                                                       |
| --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| `MealSelectionRequest`                                        | `LocalDate date`, `MealTime mealTime`, `List<ItemLine> items`, `String specialInstructions`                                                                                                                             | `ItemLine{int menuItemId; int quantity}`; `quantity` 1..10; `specialInstructions` ≤ 500 ký tự         |
| `ExtraFbOrderRequest`                                         | `List<ItemLine> items`, `PaymentMode paymentMode`                                                                                                                                                                           | **Không** có giá, tổng tiền, `roomBookingId`                                                      |
| `PaymentCallback`                                             | `boolean valid`, `boolean success`, `String txnRef`, `String gatewayRef`, `BigDecimal amount`                                                                                                                         | Do`PaymentGatewayClient.verifyCallback()` tạo                                                               |
| `KitchenOrderRef`                                             | `OrderType type (MEAL / EXTRA)`, `int id`                                                                                                                                                                                   | Parse từ`MO-<id>` / `EX-<id>`                                                                             |
| `FilteredMenuResponse`                                        | `List<MenuItemDto> items`, `int removedCount`, `boolean profileComplete`, `LocalDateTime cutoffAt`, `boolean open`, `boolean showCompanionWarning`                                                                  | `showCompanionWarning` luôn `true` để JSP hiện ghi chú D6 khi khách chọn `quantity > 1`           |
| `MenuItemDto`                                                 | `int menuItemId`, `String itemName`, `String description`, `BigDecimal price`, `String dietaryTags`                                                                                                                   | Không có`allergens` thô                                                                                   |
| `MealOrderResponse`                                           | `int mealOrderId`, `LocalDate date`, `MealTime mealTime`, `String status`, `List<OrderLineDto> lines`, `LocalDateTime editableUntil`                                                                                |                                                                                                                |
| `ExtraFbOrderResponse`                                        | `int extraFbOrderId`, `String status`, `BigDecimal totalAmount`, `PaymentMode paymentMode`, `String paymentUrl`                                                                                                       | `paymentUrl` chỉ có khi `PAY_AT_USE`                                                                     |
| `PrepDashboardResponse`                                       | `Map<MealTime, MealSummary> byMeal`, `List<KitchenOrderCard> queue`, `int allergyFlagCount`                                                                                                                               | `MealSummary{covers, byDish: Map<String,Integer>}`                                                           |
| `FilterResult` *(service.impl, record)*                     | `List<MenuItem> safeItems`, `int removedCount`, `boolean profileComplete`                                                                                                                                                 | Kết quả của`MenuSafetyFilter`; `removedCount` chỉ đếm món **còn bán** bị loại vì hồ sơ |
| `DietProfile` *(service.impl, record)*                      | `Set<String> allergies`, `Set<String> preferences`, `boolean complete`; `static DietProfile of(List<HealthProfile>)`                                                                                                    | Token đã chuẩn hoá                                                                                         |
| `KitchenDietFlag` *(dto.response)*                          | `String category`, `String conditionName`, `String severity`                                                                                                                                                              | Không có`notes`                                                                                            |
| `KitchenOrderRow` *(dto.response, read model của DAO)*     | `int orderId`, `String orderType`, `String mealTime`, `String status`, `String villaNumber`, `String itemName`, `int quantity`, `String specialInstructions`                                                    | Kết quả Q-KROWS / Q-KROWS-EX                                                                                 |
| `ActiveStay` *(dto.response, Module 2 cung cấp)*           | `int roomBookingId`, `int bookingId`, `String villaNumber`, `LocalDate checkInDate`, `LocalDate checkOutDate`, `String includedMealPlan`                                                                            |                                                                                                                |
| `OrderLineDto`                                                | `String itemName`, `int quantity`, `BigDecimal unitPrice`                                                                                                                                                                 |                                                                                                                |
| `MealSummary`                                                 | `int covers`, `Map<String,Integer> byDish`                                                                                                                                                                                  |                                                                                                                |
| `BusinessException` *(com.grandhaven.exception, unchecked)* | `String code`                                                                                                                                                                                                                 | Dùng chung các module; nếu bản 001 đã tạo thì dùng lại, không tạo trùng                           |
| `KitchenOrderCard` / `KitchenOrderDetailResponse`           | `String orderCode`, `String villaNumber`, `MealTime/“A-la-carte”`, `String status`, `List<OrderLineDto> lines`, `List<String> foodAllergies`, `List<String> dietaryPreferences`, `String specialInstructions` | **Không** có `fullName`, `email`, `phone`, `guestProfileId` (ADR-M4-008)                       |

---

## 9. API Specification

> Ứng dụng Servlet/JSP server-rendered. Endpoint là URL mapping của Servlet; phản hồi là `forward` tới JSP hoặc `redirect`. Không có REST JSON trừ khi ghi rõ.

### 9.1. Endpoints Table

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** bảng endpoint **hiện hành** (theo `@WebServlet` trong `controller/fnb`). Bảng 2026-10-05 phía sau giữ lại làm lịch sử; dòng `/fnb/alacarte/payment-return` và ghi chú về `AuthFilter` không còn áp dụng (§0.5 S1, S7).

| Method | Path | Roles (kiểm tra bởi `FnbGuard`) | Servlet | View |
| --- | --- | --- | --- | --- |
| `GET` | `/fnb/stays` | `Guest` | `StaySelectServlet` | chọn villa khi khách ở nhiều villa |
| `GET` / `POST` | `/fnb/meals` | `Guest` | `PreselectMealServlet` | `views/fnb/meal-selection.jsp` → redirect `/fnb/meals/confirmation` |
| `POST` | `/fnb/meals/cancel` | `Guest` | `PreselectMealServlet` | redirect → `/fnb/meals` |
| `GET` | `/fnb/meals/confirmation` | `Guest` | `PreselectMealServlet` | `views/fnb/meal-order-confirmation.jsp` (kèm thanh tình trạng món) |
| `GET` / `POST` | `/fnb/alacarte` | `Guest` | `OrderAlacarteServlet` | `views/fnb/alacarte-selection.jsp` → redirect confirmation (chỉ cộng vào phòng) |
| `GET` | `/fnb/chef/dashboard` | `Chef`, `F&B Staff`, `Admin` | `MealPrepDashboardServlet` | `views/fnb/chef-dashboard.jsp` |
| `GET` | `/fnb/chef/order` | `Chef`, `F&B Staff`, `Admin` | `MealOrderDetailServlet` | `views/fnb/meal-order-detail.jsp` |
| `POST` | `/fnb/chef/order-status` | `Chef` (Preparing, Ready), `F&B Staff` (Delivered, Returned), `Admin` (tất cả) | `UpdateMealOrderStatusServlet` | redirect về dashboard hoặc trang chi tiết |

| Method   | Path                                              | Auth                      | Roles                 | Servlet                          | View                                                                                 | Idempotent?                            |
| -------- | ------------------------------------------------- | ------------------------- | --------------------- | -------------------------------- | ------------------------------------------------------------------------------------ | -------------------------------------- |
| `GET`  | `/fnb/meals?date=&mealTime=`                    | Session                   | `Guest`             | `PreselectMealServlet`         | `views/fnb/meal-selection.jsp`                                                     | Yes                                    |
| `POST` | `/fnb/meals`                                    | Session                   | `Guest`             | `PreselectMealServlet`         | redirect →`/fnb/meals/confirmation`                                               | No                                     |
| `POST` | `/fnb/meals/cancel`                             | Session                   | `Guest`             | `PreselectMealServlet`         | redirect →`/fnb/meals`                                                            | No                                     |
| `GET`  | `/fnb/meals/confirmation?id=` hoặc `?extra=` | Session                   | `Guest`             | `PreselectMealServlet`         | `views/fnb/meal-order-confirmation.jsp` (chỉ hiện đơn của chính tài khoản) | Yes                                    |
| `GET`  | `/fnb/alacarte`                                 | Session                   | `Guest`             | `OrderAlacarteServlet`         | `views/fnb/alacarte-selection.jsp`                                                 | Yes                                    |
| `POST` | `/fnb/alacarte`                                 | Session                   | `Guest`             | `OrderAlacarteServlet`         | ROOM: redirect → confirmation; PAY_AT_USE: 302 → SYS-01                            | No                                     |
| `GET`  | `/fnb/alacarte/payment-return`                  | **Chữ ký SYS-01** | —                    | `AlacartePaymentReturnServlet` | `views/fnb/meal-order-confirmation.jsp`                                            | **Yes** (idempotent theo txnRef) |
| `GET`  | `/fnb/chef/dashboard?date=`                     | Session                   | `Chef`, `Manager` | `MealPrepDashboardServlet`     | `views/fnb/chef-dashboard.jsp`                                                     | Yes                                    |
| `GET`  | `/fnb/chef/order?ref=MO-57`                     | Session                   | `Chef`, `Manager` | `MealOrderDetailServlet`       | `views/fnb/meal-order-detail.jsp`                                                  | Yes                                    |
| `POST` | `/fnb/chef/order-status`                        | Session                   | `Chef`              | `UpdateMealOrderStatusServlet` | redirect →`/fnb/chef/order?ref=`                                                  | No                                     |

> `AuthFilter`: thêm `{"/fnb/alacarte/payment-return", PUBLIC}` vào `PUBLIC_URLS` (SYS-01 gọi không có session; bảo vệ bằng chữ ký). Thêm `{"/fnb/chef/", "CHEF,MANAGER"}` **trước** `{"/fnb/", "GUEST"}` (L14).

### 9.2. Request / Response

#### `POST /fnb/meals` — Lưu lựa chọn bữa ăn

```
date=2026-10-21&mealTime=Lunch&menuItemId=12&quantity=1&specialInstructions=No+shared+utensils
```

| Kết quả             | HTTP | Phản hồi                                                                |
| --------------------- | ---- | ------------------------------------------------------------------------- |
| Thành công          | 302  | `Location: /fnb/meals/confirmation?id=88`                               |
| Thiếu / sai tham số | 200  | `meal-selection.jsp` + lỗi `M4-001`                                  |
| Quá cutoff           | 200  | `meal-selection.jsp` + "Ordering for this meal has closed" (`M4-002`) |
| Món không an toàn  | 200  | `meal-selection.jsp` + `M4-010`                                       |

#### `POST /fnb/alacarte` — Gọi món thêm

```
menuItemId=31&quantity=2&menuItemId=34&quantity=1&paymentMode=ROOM
```

| Kết quả                    | HTTP | Phản hồi                                                         |
| ---------------------------- | ---- | ------------------------------------------------------------------ |
| ROOM thành công            | 302  | `Location: /fnb/meals/confirmation?extra=57`                     |
| PAY_AT_USE                   | 302  | `Location: https://sandbox.vnpayment.vn/...`                     |
| Không có folio Open (ROOM) | 200  | `alacarte-selection.jsp` + `M4-006`, gợi ý chọn "Trả ngay" |

#### `POST /fnb/chef/order-status`

```
ref=MO-57&next=Preparing
```

| Kết quả         | HTTP | Phản hồi                              |
| ----------------- | ---- | --------------------------------------- |
| Thành công      | 302  | `Location: /fnb/chef/order?ref=MO-57` |
| Chuyển tiếp sai | 200  | `meal-order-detail.jsp` + `M4-007`  |

---

## 10. Bảng mã lỗi

> Tiền tố `M4-`. Mã lỗi + câu thông báo đi ra View; `stackTrace` chỉ vào log server. **Không** in `e.getMessage()` của `SQLException` lên JSP.

| Code       | HTTP | Message (EN)                           | Message (VI)                                      | Trigger                                                                                                                                 |
| ---------- | ---- | -------------------------------------- | ------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| `M4-001` | 400  | Validation failed                      | Dữ liệu không hợp lệ                         | Thiếu`mealTime`, `quantity ∉ [1,10]`, `menuItemId` không phải số, `specialInstructions` > 500 ký tự, `paymentMode` sai |
| `M4-002` | 409  | Ordering for this meal has closed      | Đã đóng đặt món cho bữa này              | `KitchenCutoffPolicy.isOpen() = false` — EF16-2                                                                                      |
| `M4-003` | 403  | No active stay                         | Bạn chưa có phòng đang lưu trú             | Không có`room_booking` `Checked-In` cho tài khoản, hoặc ngày ngoài kỳ lưu trú                                             |
| `M4-004` | 403  | Insufficient permissions               | Không đủ quyền                                | Role sai — chặn ở`AuthFilter`, kiểm lại ở Service                                                                               |
| `M4-005` | 409  | Menu item no longer available          | Món đã hết                                    | `menu_item.is_available = 0` lúc xác nhận                                                                                          |
| `M4-006` | 409  | No open folio for this stay            | Không có folio đang mở                        | Chế độ ROOM mà không có`folio` `Open`                                                                                         |
| `M4-007` | 409  | Invalid status transition              | Chuyển trạng thái không hợp lệ              | Vi phạm §6.4 hoặc CAS trả 0 dòng                                                                                                   |
| `M4-008` | 409  | Meal not included in your package      | Bữa này không có trong gói                   | `MealPlanPolicy.includes() = false` — hướng khách sang UC19                                                                       |
| `M4-009` | 404  | Order not found                        | Không tìm thấy đơn                           | Sai id hoặc không phải đơn của tài khoản (không tiết lộ đơn tồn tại)                                                     |
| `M4-010` | 409  | Item not safe for your dietary profile | Món không phù hợp hồ sơ ăn uống của bạn | Món trong request bị`MenuSafetyFilter` loại                                                                                        |
| `M4-011` | 409  | Payment session expired                | Phiên thanh toán đã hết hạn                 | Đơn`Pending Payment` quá `fnb.payment.timeoutMinutes` hoặc đã `Cancelled`                                                   |
| `M4-012` | 400  | Invalid payment callback               | Phản hồi thanh toán không hợp lệ            | `PaymentCallback.valid = false`                                                                                                       |
| `M4-013` | 500  | Internal error                         | Lỗi hệ thống                                   | `SQLException` không lường trước                                                                                                 |
| `M4-014` | 409  | Your package includes lunch or dinner each day. Please choose one of the two. | Gói của bạn gồm bữa trưa HOẶC bữa tối mỗi ngày. Hãy chọn một trong hai bữa. | Gói "lunch or dinner" mà trong ngày còn cả hai bữa sau khi lưu (rollback cả ngày) — *thêm 2026-11-11* |
| `M4-015` | 409  | You are staying in more than one villa. Please choose the villa you are ordering for. | Bạn đang lưu trú ở nhiều biệt thự. Hãy chọn biệt thự muốn đặt món. | Khách có hơn một kỳ lưu trú đang hiệu lực mà chưa chọn villa (`/fnb/stays`) — *thêm 2026-11-11* |
| `M4-016` | 409  | You already chose this meal for another villa on this day. Clear it there first. | Bạn đã chọn bữa này cho một biệt thự khác trong ngày. Hãy bỏ món ở đó trước. | Trùng bữa giữa hai villa của cùng tài khoản — *thêm 2026-11-11* |
| `M4-017` | 409  | The time to change or cancel this order has passed. It has been sent to the kitchen. | Đã hết thời gian chỉnh sửa hoặc huỷ đơn này. Đơn đã được chuyển cho bếp. | Quá `fnb.change.window.minutes` (mặc định 5) kể từ lúc đặt — *thêm 2026-11-11* |

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** `M4-011` và `M4-012` **không còn phát sinh** từ v1.3 (bỏ trả ngay). `M4-004` do `FnbGuard` / `KitchenRole` trả về, không phải `AuthFilter`. Tên lớp trong cột Trigger nay là `KitchenCutoffUtil`, `MealPlanUtil`, `MenuSafetyUtil`. Nguồn: `com.grandhaven.constant.FnbErrorCode`.

---

## 11. Quy trình Triển khai

### 11.1. Prerequisites

- [ ] ADR-M4-005…008 được Team Lead chuyển sang `Accepted`
- [ ] DPO sign-off (module đọc dữ liệu sức khoẻ)
- [ ] **DEP-1…DEP-5** (§0.4) đã xong — tối thiểu DEP-1, DEP-4, DEP-5 để chạy UC16/UC17
- [ ] `dal/DBContext.java` đã chuyển thành `com.grandhaven.util.DbContext` và trỏ `databaseName=TheGrandHaven` (hiện đang trỏ `Resort`)
- [ ] Master data `menu_item.allergens` / `dietary_tags` nhập theo danh mục chuẩn ADR-M4-007; `meal_type` ∈ {Breakfast, Lunch, Dinner, A-la-carte}
- [ ] `test/` có JUnit 5 (`junit-jupiter-api`, `-engine`), Mockito 5, và database `TheGrandHaven_Test`

### 11.2. Pre-Migration Checklist

- [ ] Backup: `BACKUP DATABASE TheGrandHaven TO DISK = 'D:\backup\TheGrandHaven_YYYYMMDD.bak'`
- [x] M4-MIG-001 đã gộp vào `resort.sql` (không còn bước chạy migration riêng)
- [ ] Rollback §12.2 đã chạy thử trên `TheGrandHaven_Test`
- [ ] Module 5 đồng ý giá trị `payment_type = 'Point of Use'`

### 11.3. Implementation Steps (theo thứ tự TDD)

#### Chặng 1 — Constant + lớp thuần (không cần DB)

```
src/java/com/grandhaven/constant/  MealTime.java, MealOrderStatus.java, PaymentMode.java, HealthDataCategory.java
src/java/com/grandhaven/service/impl/MenuSafetyFilter.java
src/java/com/grandhaven/util/      KitchenCutoffPolicy.java, MealPlanPolicy.java
test/com/grandhaven/...            TC-UNIT-001…008 written FIRST, run red, then code
```

#### Chặng 2 — Model + DAO

```
src/java/com/grandhaven/model/  MenuItem, DailyMealOrder, MealOrderItem, ExtraFbOrder, ExtraFbOrderItem
                                (+ HealthProfile, FolioLineItem, Payment if the owning module has not created them)
src/java/com/grandhaven/dao/    MenuItemDao, DailyMealOrderDao, ExtraFbOrderDao (+ impl/)
                                HealthProfileDao: add findOwnDietProfile, findKitchenSafeByOrderDate
```

> ⚠️ Viết và review `HealthProfileDaoImpl.findKitchenSafeByOrderDate()` **đầu tiên**. File này sai là lộ dữ liệu y tế.

#### Chặng 3 — Service

Khung transaction bắt buộc (ADR-M4-002), dùng cho `saveSelection`, `placeOrder` (ROOM), `completePayment`:

```java
Connection conn = null;
try {
    conn = DbContext.getConnection();
    conn.setAutoCommit(false);
    // ... write steps, the DAOs receive conn from outside ...
    conn.commit();
} catch (SQLException e) {
    if (conn != null) conn.rollback();
    LOGGER.log(Level.SEVERE, "UC19 placeOrder failed, extraFbOrderId=" + orderId, e);  // NEVER log health data
    throw new BusinessException("M4-013");
} finally {
    if (conn != null) { conn.setAutoCommit(true); conn.close(); }
}
```

`BusinessException` (lỗi nghiệp vụ, mang mã `M4-xxx`) được ném **trước** khi rollback trong khối `catch (BusinessException e) { conn.rollback(); throw e; }` riêng.

#### Chặng 4 — Controller + View

```
src/java/com/grandhaven/controller/fnb/  PreselectMealServlet, OrderAlacarteServlet, AlacartePaymentReturnServlet,
                                         MealPrepDashboardServlet, MealOrderDetailServlet, UpdateMealOrderStatusServlet
web/views/fnb/                           meal-selection.jsp, alacarte-selection.jsp, meal-order-confirmation.jsp,
                                         chef-dashboard.jsp, meal-order-detail.jsp
```

JSP chỉ JSTL/EL. Cảnh báo D6 bắt buộc trên `meal-selection.jsp`:

```jsp
<c:if test="${menu.showCompanionWarning}">
  <p class="note-d6">Bộ lọc dị ứng chỉ áp dụng cho hồ sơ của tài khoản này. Nếu bạn đặt thêm suất cho người
     đi cùng chưa có tài khoản, vui lòng báo trực tiếp nhân viên nhà hàng về dị ứng của họ.</p>
</c:if>
<c:if test="${not menu.profileComplete}">
  <p class="warn">Please complete your dietary profile for personalized filtering</p>
</c:if>
```

#### Chặng 5 — Verification sau deploy

```bash
curl -i http://localhost:8080/TheGrandHaven/fnb/chef/dashboard
# Expected: 302 to /auth/login when not signed in
```

### 11.4. Deployment / Merge Checklist

- [ ] Tất cả test §13 xanh; Red Gate §14.3 đã làm và có bằng chứng
- [ ] `grep -rn "SELECT \*" src/java/com/grandhaven/dao/impl/HealthProfileDaoImpl.java` → không có kết quả
- [ ] `grep -rn "notes_encrypted" src/java/com/grandhaven/dao/impl/*` → chỉ xuất hiện ở method của Module 1, không ở method bếp
- [ ] DTO bếp không có `fullName` / `email` / `phone` (TC-UNIT-009)
- [ ] Thử 1 đơn ROOM → có `folio_line_item` `source_module = 'M4'`
- [ ] Thử 1 đơn PAY_AT_USE trên VNPay sandbox → có `payment` `Point of Use` và đơn `Ordered`
- [ ] Checklist Coding-Convention §14 dán vào Merge Request
- [ ] Nhánh `feat/module4-dietary-fb`, **không** push thẳng `main`

---

## 12. Rollback & Incident Runbook

### 12.1. Điều kiện kích hoạt Rollback

| Điều kiện                                                 | Ngưỡng                    | Người quyết định            |
| ------------------------------------------------------------ | --------------------------- | -------------------------------- |
| Dashboard bếp hiện`PHYSICAL_CONDITION` hoặc tên khách | **Bất kỳ**          | Team Lead + DPO — rollback ngay |
| Đơn ROOM không có dòng folio tương ứng (§14.1 Q4)   | Bất kỳ                    | Team Lead                        |
| Thanh toán trùng (2`payment` cùng `gateway_ref`)      | Bất kỳ                    | Team Lead + chủ Module 5        |
| Lỗi`M4-013`                                               | > 5% request trong 10 phút | Người trực                    |

### 12.2. Rollback Procedure

```bash
# Step 1 — remove the module: restore the previous WAR from D:\deploy\archive\ and restart Tomcat
# Step 2 — the M4 schema lives in resort.sql (no separate migration). Only if M4 columns/constraints really must be removed:
#          back up the DB, then run the reference SQL below by hand in SSMS.
# Step 3 — smoke test
curl -i http://localhost:8080/TheGrandHaven/fnb/meals   # Expected: 302 (login) or 200
```

SQL tham khảo để gỡ thay đổi M4 (chạy tay, sau khi backup):

```sql
DROP INDEX IF EXISTS IX_health_guest_cat ON health_profile;
DROP INDEX IF EXISTS IX_extra_fb_date ON extra_fb_order;
DROP INDEX IF EXISTS IX_daily_meal_date ON daily_meal_order;
ALTER TABLE payment DROP CONSTRAINT CK_payment_type;
ALTER TABLE payment ADD CONSTRAINT CK_payment_type CHECK (payment_type IN (N'Refund'));   -- run only when no 'Point of Use' rows remain
ALTER TABLE extra_fb_order DROP CONSTRAINT CK_extra_fb_status;
DROP INDEX IF EXISTS UX_extra_fb_txn ON extra_fb_order;
ALTER TABLE extra_fb_order DROP CONSTRAINT CK_extra_fb_payment_mode, DF_extra_fb_payment_mode;
ALTER TABLE extra_fb_order DROP COLUMN gateway_txn_ref, payment_mode;
ALTER TABLE extra_fb_order DROP CONSTRAINT FK_extra_fb_guest;
ALTER TABLE extra_fb_order DROP COLUMN ordered_by_guest_profile_id;
ALTER TABLE daily_meal_order DROP CONSTRAINT CK_daily_meal_time, CK_daily_meal_status;
DROP INDEX IF EXISTS UX_daily_meal_guest_slot ON daily_meal_order;
ALTER TABLE daily_meal_order DROP CONSTRAINT FK_daily_meal_guest;
ALTER TABLE daily_meal_order DROP COLUMN ordered_by_guest_profile_id;
```

> ⚠️ Rollback migration **làm mất** thông tin người đặt đơn. Chỉ chạy khi chưa có dữ liệu thật.

### 12.3. Notification Protocol

| Thời điểm         | Người nhận      | Kênh      | Nội dung                                                             |
| -------------------- | ------------------ | ---------- | --------------------------------------------------------------------- |
| Ngay khi phát hiện | Cả nhóm G4       | Nhóm chat | "M4 incident: [mô tả]"                                              |
| Trong 30 phút       | DPO / giảng viên | Email      | Bắt buộc nếu dữ liệu sức khoẻ có thể đã lộ (NĐ 356/2025) |

### 12.4. Post-Incident Review

Hoàn thành trong 48 giờ: dòng thời gian, nguyên nhân gốc (5 Whys), phạm vi ảnh hưởng (bao nhiêu khách, dữ liệu nào), cách khắc phục, việc phòng ngừa.

---

## 13. Kịch bản Kiểm thử Chi tiết

> **Test Data Classification:** `SYNTHETIC` cho mọi kịch bản. Không dùng dữ liệu khách thật.
> **Red Gate:** test viết trước, chạy với stub ném `UnsupportedOperationException`, xác nhận FAIL rồi mới implement.
> Đặc tả đầy đủ (bước, fixture, oracle, file test) ở **`GRANDHAVEN-M4-TDD-002_Test-Specification.md`**. Bảng dưới là danh mục để truy vết.

### 13.1. Unit Tests

| ID          | Tên                                                                  | Hàm được test                                                    | Oracle                                      |
| ----------- | --------------------------------------------------------------------- | -------------------------------------------------------------------- | ------------------------------------------- |
| TC-UNIT-001 | Loại món chứa chất khách dị ứng                                | `MenuSafetyFilter.filter()`                                        | ADR-M4-007, UC16 bước 2                   |
| TC-UNIT-002 | Chế độ ăn là điều kiện bắt buộc                             | `MenuSafetyFilter.filter()`                                        | ADR-M4-007, UC16 mô tả "vegan meals only" |
| TC-UNIT-003 | Chuẩn hoá token (hoa/thường, khoảng trắng, chuỗi rỗng)        | `MenuSafetyFilter.tokens()`                                        | ADR-M4-007                                  |
| TC-UNIT-004 | Hồ sơ trống → toàn bộ thực đơn +`profileComplete=false`    | `MenuSafetyFilter.filter()`                                        | EF16-1                                      |
| TC-UNIT-005 | Giá đóng băng, tổng tiền tính phía server                     | `ExtraFbServiceImpl.placeOrder()` (mock DAO)                       | ADR-M4-004                                  |
| TC-UNIT-006 | Cutoff: biên đúng 2 giờ trước là đã đóng                   | `KitchenCutoffPolicy.isOpen()`                                     | AF16-1, EF16-2, ADR-M4-003                  |
| TC-UNIT-007 | Máy trạng thái                                                     | `MealOrderStatus.canTransitionTo()`, `fromDbValue()`             | §6.4                                       |
| TC-UNIT-008 | Gói ăn ↔ bữa                                                      | `MealPlanPolicy.includes()`                                        | L9                                          |
| TC-UNIT-009 | DTO bếp không có trường định danh                              | Reflection trên`KitchenOrderCard`, `KitchenOrderDetailResponse` | ADR-M4-008                                  |
| TC-UNIT-010 | Món không an toàn trong request bị từ chối                      | `MealOrderServiceImpl.saveSelection()`                             | M4-010                                      |
| TC-UNIT-011 | Một đơn / tài khoản / bữa: lần lưu thứ hai là**sửa** | `MealOrderServiceImpl.saveSelection()`                             | ADR-M4-005, AF16-1                          |
| TC-UNIT-012 | `quantity > 1` tự thêm dòng `[D6]` vào ghi chú bếp          | `MealOrderServiceImpl.saveSelection()`                             | ADR-M4-005                                  |
| TC-UNIT-013 | Callback sai chữ ký →`M4-012`, không ghi gì                    | `ExtraFbServiceImpl.completePayment()`                             | ADR-M4-006                                  |
| TC-UNIT-014 | Lưu sau cutoff bị chặn ở Service                                  | `MealOrderServiceImpl.saveSelection()`                             | EF16-2                                      |
| TC-UNIT-015 | Bữa không thuộc gói →`M4-008`                                  | `MealOrderServiceImpl.getFilteredMenu()`                           | L9                                          |

### 13.2. Integration Tests (SQL Server `TheGrandHaven_Test`)

| ID         | Tên                                                                                                                                | Oracle                               |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------ |
| TC-INT-001 | ⭐ Truy vấn bếp chỉ trả`FOOD_ALLERGY` + `DIETARY_PREFERENCE`, đồng ý = 1, chưa xoá, theo **người đặt đơn** | ADR-M4-001, BR-03/04/05              |
| TC-INT-002 | Unique 1 đơn / tài khoản / bữa khi 2 request song song                                                                         | ADR-M4-005, UX_daily_meal_guest_slot |
| TC-INT-003 | ROOM: đơn + folio cùng transaction; folio`Finalized` → không có dòng nào                                                  | ADR-M4-002, BR-02                    |
| TC-INT-004 | Dashboard gom đúng số lượng theo bữa và theo món                                                                            | UC17 bước 1, 3                     |
| TC-INT-005 | Đơn`Pending Payment` / `Cancelled` không hiện ở bếp                                                                       | ADR-M4-006                           |
| TC-INT-006 | Trả ngay thành công: folio + payment +`Ordered` cùng transaction                                                              | ADR-M4-006                           |
| TC-INT-007 | Callback gọi 2 lần → chỉ 1`payment`, 1 `folio_line_item`                                                                    | ADR-M4-006                           |
| TC-INT-008 | Đọc dữ liệu sức khoẻ cho bếp ghi`audit_log` READ, `details` không có tên dị ứng                                     | Data BR#9, §7                       |
| TC-INT-009 | Thành viên nhóm (tài khoản đã gắn phòng) đặt món, đơn gắn đúng`room_booking_id` của phòng                      | L13, AD 2.8                          |
| TC-INT-010 | Hai Chef cùng chuyển trạng thái một đơn → compare-and-set, chỉ một thành công                                           | §6.4 invariant 3                    |

### 13.3. E2E / Security Tests

| ID         | Tên                                                                         | Oracle                |
| ---------- | ---------------------------------------------------------------------------- | --------------------- |
| TC-E2E-001 | Luồng UC16 đầy đủ qua HTTP                                              | UC16                  |
| TC-E2E-002 | ⭐ Bếp không thấy bệnh lý thể chất và tên khách trong HTML         | BR-03, ADR-M4-008     |
| TC-E2E-003 | IDOR: khách huỷ / sửa đơn của tài khoản khác →`M4-009`           | §4.3 Ownership       |
| TC-E2E-004 | SQL Injection và XSS trong`specialInstructions`                           | Coding-Convention §9 |
| TC-E2E-005 | Giả mạo giá: gửi thêm`price=0.01` → bị bỏ qua                      | ADR-M4-004            |
| TC-E2E-006 | Giả mạo callback thanh toán không có chữ ký                           | ADR-M4-006            |
| TC-E2E-007 | Phân quyền: Guest gọi`/fnb/chef/*`, Receptionist gọi `/fnb/*` → 403 | §16                  |

---

## 14. Phương pháp Xác minh

### 14.1. Database Inspection

```sql
-- Q1: the kitchen reads only the right data categories — rerun Q-KITCHEN for the test date, count by category
SELECT hp.data_category, COUNT(*) AS n
FROM daily_meal_order o JOIN health_profile hp ON hp.guest_profile_id = o.ordered_by_guest_profile_id
WHERE o.order_date = '2026-10-21'
  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE') AND hp.is_deleted = 0 AND hp.consent_given = 1
GROUP BY hp.data_category;
-- Expected: no PHYSICAL_CONDITION rows (because of the IN predicate), matching the seeded record count

-- Q2: every non-Cancelled ROOM order has exactly 1 folio line
SELECT e.extra_fb_order_id
FROM extra_fb_order e
LEFT JOIN folio f ON f.room_booking_id = e.room_booking_id
LEFT JOIN folio_line_item li ON li.folio_id = f.folio_id AND li.source_module = N'M4'
     AND li.description LIKE CONCAT(N'%EXTRA-', e.extra_fb_order_id, N'%')
WHERE e.payment_mode = N'ROOM' AND e.order_status <> N'Cancelled'
GROUP BY e.extra_fb_order_id HAVING COUNT(li.line_item_id) <> 1;
-- Expected: 0 rows

-- Q3: no two orders for the same account / meal / day
SELECT ordered_by_guest_profile_id, order_date, meal_time, COUNT(*) AS n
FROM daily_meal_order WHERE order_status <> N'Cancelled'
GROUP BY ordered_by_guest_profile_id, order_date, meal_time HAVING COUNT(*) > 1;
-- Expected: 0 rows

-- Q4: PAY_AT_USE orders that are Ordered have a balancing payment
SELECT e.extra_fb_order_id, e.total_amount, p.amount
FROM extra_fb_order e
JOIN folio f ON f.room_booking_id = e.room_booking_id
LEFT JOIN payment p ON p.folio_id = f.folio_id AND p.payment_type = N'Point of Use'
     AND p.gateway_ref IS NOT NULL
WHERE e.payment_mode = N'PAY_AT_USE' AND e.order_status NOT IN (N'Pending Payment', N'Cancelled')
  AND (p.payment_id IS NULL OR p.amount <> e.total_amount);
-- Expected: 0 rows

-- Q5: the audit log does not contain allergy names
SELECT log_id FROM audit_log
WHERE entity_affected = N'health_profile' AND (details LIKE N'%Peanut%' OR details LIKE N'%Shellfish%');
-- Expected: 0 rows
```

### 14.2. Log Verification

```bash
# No health data in the Tomcat logs
findstr /S /I "Peanut Shellfish Vegan condition_name" "%CATALINA_HOME%\logs\*.log"
# Expected: no results
```

### 14.3. Red Gate — xác minh test thực sự kiểm tra

| Test        | Cách phá có chủ đích                                          | Kết quả bắt buộc |
| ----------- | ------------------------------------------------------------------- | -------------------- |
| TC-UNIT-001 | Bỏ bước so khớp allergens                                       | FAIL                 |
| TC-UNIT-006 | Đổi`<` thành `<=` ở cutoff                                  | FAIL                 |
| TC-UNIT-009 | Thêm field`fullName` vào `KitchenOrderCard`                   | FAIL                 |
| TC-INT-001  | Thêm`N'PHYSICAL_CONDITION'` vào mệnh đề `IN`               | FAIL                 |
| TC-INT-003  | Bỏ`conn.rollback()`                                              | FAIL                 |
| TC-INT-007  | Bỏ kiểm tra`order_status = 'Ordered'` trong `completePayment` | FAIL                 |
| TC-E2E-005  | Đọc`price` từ request                                          | FAIL                 |

---

## 15. Mẫu thử thực tế

### 15.1. Lấy thực đơn đã lọc (khách G-101 dị ứng Shellfish, chế độ Vegetarian)

```bash
curl -i -b "JSESSIONID=<guest-101>" "http://localhost:8080/TheGrandHaven/fnb/meals?date=2026-10-21&mealTime=Lunch"
```

Expected: 200, HTML có "Charred Pumpkin, Tamarind & Garden Leaves"; **không** có "Reef Fish"; có dòng "Đã ẩn 2 món không phù hợp hồ sơ của bạn".

### 15.2. Lưu lựa chọn — quá cutoff (11:00, Lunch phục vụ 12:00)

```bash
curl -i -b "JSESSIONID=<guest-101>" -X POST http://localhost:8080/TheGrandHaven/fnb/meals \
  -d "date=2026-10-21&mealTime=Lunch&menuItemId=12&quantity=1"
```

Expected: 200, trang có "Ordering for this meal has closed" (`M4-002`).

### 15.3. Gọi món thêm — chế độ ROOM, không có folio đang mở

```bash
curl -i -b "JSESSIONID=<guest-102>" -X POST http://localhost:8080/TheGrandHaven/fnb/alacarte \
  -d "menuItemId=31&quantity=2&paymentMode=ROOM"
```

Expected: 200, trang có `M4-006` và gợi ý "Trả ngay".

### 15.4. Callback giả mạo

```bash
curl -i "http://localhost:8080/TheGrandHaven/fnb/alacarte/payment-return?vnp_TxnRef=EX-57-1729&vnp_ResponseCode=00"
```

Expected: 400 / trang lỗi `M4-012`; DB không đổi.

### 15.5. Bếp mở dashboard — sai quyền

```bash
curl -i -b "JSESSIONID=<receptionist>" http://localhost:8080/TheGrandHaven/fnb/chef/dashboard
```

Expected: 403.

---

## 16. Bảng tổng hợp phân quyền

> **🔄 Cập nhật 2026-11-11 (đồng bộ với code):** bảng phân quyền **hiện hành**; hai bảng 2026-10-05 phía sau giữ lại làm lịch sử (cột `Manager` và `SYS-01` không còn đúng — §0.5 S1, S3).

| Endpoint | `Guest` | `Chef` | `F&B Staff` | `Admin` | Role khác |
| --- | :---: | :---: | :---: | :---: | :---: |
| `GET /fnb/stays`, `GET/POST /fnb/meals`, `/fnb/meals/cancel`, `/fnb/meals/confirmation` | ✅ Own | ❌ | ❌ | ❌ | ❌ |
| `GET/POST /fnb/alacarte` | ✅ Own | ❌ | ❌ | ❌ | ❌ |
| `GET /fnb/chef/dashboard`, `/fnb/chef/order` | ❌ | ✅ | ✅ (không có cờ dị ứng) | ✅ | ❌ |
| `POST /fnb/chef/order-status` → `Preparing`, `Ready for Delivery` | ❌ | ✅ | ❌ | ✅ | ❌ |
| `POST /fnb/chef/order-status` → `Delivered`, `Returned` | ❌ | ❌ | ✅ | ✅ | ❌ |

| Role (ngữ cảnh bếp) | `FOOD_ALLERGY` | `DIETARY_PREFERENCE` | `PHYSICAL_CONDITION` | Tên khách |
| --- | :---: | :---: | :---: | :---: |
| Chef | ✅ | ✅ | ❌ | ❌ (ADR-M4-008) |
| F&B Staff | ❌ (không đọc `health_profile`, không ghi audit READ) | ❌ | ❌ | ❌ |
| Admin (qua dashboard bếp) | ✅ | ✅ | ❌ | ❌ |

| Endpoint                                         | `Guest` | `Chef` | `Receptionist` | `Therapist` | `Housekeeper` | `Manager` |    SYS-01    |
| ------------------------------------------------ | :-------: | :------: | :--------------: | :-----------: | :-------------: | :---------: | :-----------: |
| `GET /fnb/meals`                               |  ✅ Own  |    ❌    |        ❌        |      ❌      |       ❌       |     ❌     |      ❌      |
| `POST /fnb/meals`, `/fnb/meals/cancel`       |  ✅ Own  |    ❌    |        ❌        |      ❌      |       ❌       |     ❌     |      ❌      |
| `GET /fnb/meals/confirmation`                  |  ✅ Own  |    ❌    |        ❌        |      ❌      |       ❌       |     ❌     |      ❌      |
| `GET/POST /fnb/alacarte`                       |  ✅ Own  |    ❌    |        ❌        |      ❌      |       ❌       |     ❌     |      ❌      |
| `GET /fnb/alacarte/payment-return`             |    —    |    —    |        —        |      —      |       —       |     —     | ✅ (chữ ký) |
| `GET /fnb/chef/dashboard`, `/fnb/chef/order` |    ❌    |  ✅ All  |        ❌        |      ❌      |       ❌       |   ✅ All   |      ❌      |
| `POST /fnb/chef/order-status`                  |    ❌    |  ✅ All  |        ❌        |      ❌      |       ❌       |     ❌     |      ❌      |

**Chú thích:** ✅ Được phép · ❌ 403 (`M4-004`) · `Own` = chỉ đơn và hồ sơ của **chính tài khoản** đăng nhập (D5)

### Ma trận truy cập dữ liệu sức khoẻ (BR-03)

| Role                              |          `FOOD_ALLERGY`          | `DIETARY_PREFERENCE` | `PHYSICAL_CONDITION` |   Tên khách   |
| --------------------------------- | :--------------------------------: | :--------------------: | :--------------------: | :-------------: |
| Guest (hồ sơ của chính mình) |                 ✅                 |           ✅           |    ✅*(Module 1)*    |       ✅       |
| **Chef / F&B**              | ✅`condition_name`, `severity` |           ✅           |           ❌           | ❌ (ADR-M4-008) |
| Therapist                         |                 ❌                 |           ❌           |    ✅*(Module 3)*    |       ✅       |
| Receptionist                      |                 ❌                 |           ❌           |           ❌           |       ✅       |
| Manager*(qua dashboard bếp)*   | ✅`condition_name`, `severity` |           ✅           |           ❌           |       ❌       |

> Manager được mở dashboard bếp để giám sát. Manager dùng **cùng câu SQL và cùng DTO** với Chef, nên cũng chỉ thấy dị ứng / chế độ ăn, không thấy bệnh lý thể chất hay tên khách.

---

## 17. AI Prompt Constraints

### 17.1 Constraint Summary Table

| #  | Constraint                                                                                                                                                                                                                                                | Source                                  | Last Verified |
| -- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | ------------- |
| C1 | PHẢI tách 4 layer Controller → Service → DAO → Model. KHÔNG SQL trong Servlet, KHÔNG gọi DAO từ Servlet                                                                                                                                          | `ADR-001`                             | 2026-10-05    |
| C2 | Truy vấn`health_profile` ngữ cảnh bếp PHẢI có `data_category IN ('FOOD_ALLERGY','DIETARY_PREFERENCE')`, `is_deleted = 0`, `consent_given = 1`; join theo `ordered_by_guest_profile_id`; CẤM `SELECT *`, CẤM chọn `notes_encrypted` | `ADR-M4-001`, `BR-03/04/05`         | 2026-10-05    |
| C3 | Lọc thực đơn khách dùng hồ sơ của**chính tài khoản đăng nhập** (`guestProfileId` từ session). Món trong request phải được lọc lại                                                                                          | `ADR-M4-005`, `ADR-M4-007`, D5/D6   | 2026-10-05    |
| C4 | ROOM: đơn + item +`folio_line_item` + `audit_log` trong MỘT transaction. PAY_AT_USE: chỉ ghi folio + payment sau khi SYS-01 xác nhận, idempotent theo `gateway_txn_ref`                                                                       | `ADR-M4-002`, `ADR-M4-006`          | 2026-10-05    |
| C5 | Giá và tổng tiền đọc từ`menu_item.price` trong DB, `BigDecimal`. CẤM đọc từ request                                                                                                                                                        | `ADR-M4-004`                          | 2026-10-05    |
| C6 | DTO bếp KHÔNG có`fullName`, `email`, `phone`, `guestProfileId`                                                                                                                                                                                 | `ADR-M4-008`                          | 2026-10-05    |
| C7 | Trạng thái dùng enum`MealOrderStatus` (`toDbValue`/`fromDbValue`/`canTransitionTo`); `UPDATE` trạng thái phải compare-and-set                                                                                                             | §6.4                                   | 2026-10-05    |
| C8 | `PreparedStatement` + `?`; tên bảng/cột snake_case như `resort.sql`; class PascalCase, field camelCase; package `com.grandhaven.*`; `DbContext`                                                                                             | `Coding-Convention v2.1`, `ADR-001` | 2026-10-05    |
| C9 | JSP chỉ JSTL/EL,`<c:out>`; `meal-selection.jsp` bắt buộc hiện cảnh báo D6                                                                                                                                                                       | `ADR-001` constraint 4, D6            | 2026-10-05    |

### 17.2 Constraint Injection Block

```
[CONSTRAINT BLOCK — Module: Module 4 Dietary F&B Management]
Per TDS GRANDHAVEN-M4-IMP-002 and the related ADRs:

1. Keep 4 layers: Controller (Servlet) -> Service -> DAO -> Model (ADR-001).
   NO SQL in Servlets. NO DAO calls from Servlets. The Controller takes guestProfileId/actorAccountId from the session.
2. Every health_profile query for the kitchen MUST include:
     data_category IN ('FOOD_ALLERGY','DIETARY_PREFERENCE') AND is_deleted = 0 AND consent_given = 1
   and join on ordered_by_guest_profile_id. SELECT * is FORBIDDEN. Selecting notes_encrypted is FORBIDDEN.
3. Filter the menu with MenuSafetyFilter using the signed-in account's OWN profile.
   Re-filter the items in the request before saving; unsafe item -> BusinessException("M4-010").
4. ROOM: extra_fb_order + extra_fb_order_item + folio_line_item + audit_log in ONE transaction.
   PAY_AT_USE: create the order as 'Pending Payment'; write folio_line_item + payment('Point of Use') + move to 'Ordered'
   only after PaymentGatewayClient.verifyCallback() is valid; handle idempotently by gateway_txn_ref.
5. Prices come from menu_item.price in the DB, as BigDecimal. Taking prices/totals from the request is FORBIDDEN.
6. Kitchen DTOs must NOT contain fullName, email, phone, guestProfileId.
7. Statuses use the MealOrderStatus enum; UPDATE ... WHERE order_status = ? (compare-and-set).
8. PreparedStatement with ?. Table/column names in snake_case exactly as in resort.sql. Classes PascalCase, fields camelCase.
   Connections come from com.grandhaven.util.DbContext.
9. JSPs use JSTL/EL only, with <c:out>. meal-selection.jsp must show the D6 warning.

[CONTEXT BLOCK]
- Bounded Context: Food & Beverage Operations
- Data Classification: Sensitive-PII
- Compliance: ND 356/2025/ND-CP, GDPR Art. 5.1(c), Art. 7, Art. 32
- Tech: Java 17, Servlet/JSP (jakarta.*), Tomcat 10, SQL Server, JDBC; test JUnit 5 + Mockito
- Project name: The Grand Haven (do NOT use Xoai Aura Retreat)
- Interfaces: §8.1, §8.2, §8.3 · Error codes: §10 (M4-) · Auth: §16 · SQL: §5.2.3

[TASK BLOCK]
Implement {method / use case} satisfying the constraints above.
Use the exact signatures in §8. Tests must cover the TCs in GRANDHAVEN-M4-TDD-002.
```

### 17.3 Constraint Quality Checklist

- [X] Mỗi constraint truy ngược được về ADR / BR / quyết định giảng viên
- [X] Không có constraint chung chung
- [X] `Last Verified` = 2026-10-05
- [X] Có ≥ 3 constraint cụ thể (9)
- [X] Tham chiếu §8 Interface và §16 Auth Matrix

### 17.4 Anti-Pattern Detection

| AP-ID     | Anti-Pattern          | Dấu hiệu trong Module 4                                                               | Hành động                    |
| --------- | --------------------- | --------------------------------------------------------------------------------------- | ------------------------------- |
| AP-AI-001 | Unconstrained Gen     | Code đọc`health_profile` không có đủ 3 mệnh đề                               | Reject                          |
| AP-AI-003 | Implicit Decision     | Code tự tạo`folio` khi không tìm thấy, hoặc cập nhật `folio.total_extra_fb` | Reject — trái ADR-M4-002, L11 |
| AP-AI-005 | Hallucinated Contract | Import class không có ở §8 (vd`MealService`, `OrderRepository`)                 | Reject                          |

---

## PHỤ LỤC

### A. Glossary

| Thuật ngữ           | Định nghĩa                                                                                                                                                                             |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Cutoff                | Thời điểm đóng nhận / sửa đơn cho một bữa: giờ phục vụ − 120 phút                                                                                                         |
| D5, D6, D-PAY         | Quyết định giảng viên 2026-10-05: mỗi khách chọn món bằng tài khoản riêng; lọc dị ứng chỉ cho người có tài khoản; phí gọi thêm cộng vào phòng hoặc trả ngay |
| ROOM / PAY_AT_USE     | Hai chế độ thanh toán của UC19                                                                                                                                                       |
| Folio                 | Sổ nợ của phòng trong kỳ lưu trú, Module 5 sở hữu                                                                                                                                |
| Data Minimisation     | Chỉ cấp lượng dữ liệu tối thiểu cần cho công việc                                                                                                                              |
| Compare-and-set (CAS) | `UPDATE ... WHERE status = <giá trị cũ>`; 0 dòng nghĩa là đã bị thao tác khác đổi trước                                                                                  |
| Red Gate              | Test phải FAIL với stub trước khi implement                                                                                                                                           |

### B. Tài liệu tham chiếu

| Document               | Path                                                                                                                                                              |
| ---------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Use Case Specification | `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md` §6                                                                                                |
| Business Rules         | `02-Requirement/Business_Rules.md`                                                                                                                              |
| Database Schema        | `03-Design/Database/resort.sql`                                                                                                                                 |
| ADR-001 MVC Pattern    | `03-Design/ADR-001_MVC-Pattern.md`                                                                                                                              |
| Coding Convention v2.1 | `03-Design/Coding-Convention.md`                                                                                                                                |
| EDS Template           | `00-Policy/PHASE-3_TDS.md`                                                                                                                                      |
| Test Spec Template     | `00-Policy/PHASE-4_Test-Spec.md` *(file đang chứa dấu xung đột git chưa gỡ)*                                                                           |
| Screen Flow            | `03-Design/Screen Flow (1).drawio`                                                                                                                              |
| Activity Diagrams      | `02-Requirement/AD_Module4/`, `AD_Module2/AD_Module2.8_Link_Account_to_Room_Booking.drawio`, `AD_Module5/AD_Module5.1_Generate_Consolidated_Invoice.drawio` |
| Workflow               | `02-Requirement/WF/WF04_Dietary_FB_Management.puml`                                                                                                             |
| Bản trước           | `GRANDHAVEN-M4-IMP-001` (Nguyễn Đức Cảnh, 2026-10-04)                                                                                                       |
| Test Specification     | `GRANDHAVEN-M4-TDD-002_Test-Specification.md` (cùng thư mục)                                                                                                 |

---

*End of GRANDHAVEN-M4-IMP-002 — Technical Specification v1.0*
