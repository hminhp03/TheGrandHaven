# ENGINEERING DOCUMENTATION STANDARD (EDS) v2.0

# Module 6: Housekeeping & Villa Operations — Technical Specification

| Field                         | Value                                                                                                                                                                                                                                                                                                                                                                                  |
| ----------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Document ID**         | `GRANDHAVEN-M6-IMP-001`                                                                                                                                                                                                                                                                                                                                                              |
| **Version**             | `1.0`                                                                                                                                                                                                                                                                                                                                                                                |
| **Date**                | `2026-10-07`                                                                                                                                                                                                                                                                                                                                                                         |
| **Status**              | `Draft`                                                                                                                                                                                                                                                                                                                                                                              |
| **Document Owner**      | `Module 6 Owner: Housekeeping - Villa Operations`                                                                                                                                                                                                                                                                                                                                    |
| **Author**              | `Ngô Thị Bích Thảo — soạn thảo`                                                                                                                                                                                                                                                                                                                                               |
| **Reviewed by**         | `[ ] Pending — Team Lead G4`                                                                                                                                                                                                                                                                                                                                                        |
| **DPO Sign-off**        | `[ ] Không bắt buộc` *(Module 6 không đọc, không ghi dữ liệu sức khoẻ hay giấy tờ tuỳ thân — xem §1, §16)*                                                                                                                                                                                                                                                       |
| **Approved by**         | `[ ] Pending`                                                                                                                                                                                                                                                                                                                                                                        |
| **Last Review**         | `2026-10-07`                                                                                                                                                                                                                                                                                                                                                                         |
| **Based on EDS**        | `v2.0` (`00-Policy/PHASE-3_TDS.md`)                                                                                                                                                                                                                                                                                                                                                |
| **Tài liệu đi kèm** | `GRANDHAVEN-M6-TDD-001_Test-Specification.md` — đặc tả kiểm thử TDD (cùng thư mục). Script migration đề xuất nằm trong §5.2.4, script rollback trong §12.2                                                                                                                                                                                                            |
| **Liên quan**          | `GRANDHAVEN-M1-IMP-001` (hạ tầng chung §8.4, `AuthorizationRules`), `GRANDHAVEN-M2-IMP-001` (`VillaDao`, `InventoryLockDao`, `BookingDao.hasConfirmedArrival()`, ADR-M2-006 bảng chuyển trạng thái villa, tài khoản `SYSTEM`), `GRANDHAVEN-M5-IMP-001` (tổng hợp hoá đơn — **người định giá** minibar / amenity / giặt ủi, xem ADR-M6-001) |

---

## CHANGELOG

> **Policy 4.4 — Immutable History:** Không bao giờ xóa thông tin cũ. Mọi thay đổi phải ghi vào bảng này.

| Ngày      | Người thực hiện                      | Nội dung thay đổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| ---------- | ---------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 2026-10-07 | `Ngô Thị Bích Thảo`                | Tạo tài liệu lần đầu. Nguồn:`UC-GRANDHAVEN-SPEC-2026` §8 (UC26–UC30), §2 (ACT-02, ACT-05, ACT-06), §9.3, §10 (BR-02, BR-07, BR-08, BR-09, BR-10); `ISP392-HOS-04.md` Module 6; `Business_Rules.md` (`BR-GH-2026`) Data BR #7, #9, #11–#16 và bảng ánh xạ mục 3; `03-Design/Screen Flow (1).drawio` (Staff Login → **Housekeeper Dashboard** → **Cleaning Task** · **Record Minibar / Ammenity** · **Report Maintenance Issues** · **Record Laundry Service**); `03-Design/Database/resort.sql` (31 bảng); `ADR-001_MVC-Pattern.md`; `Coding-Convention.md` v2.1. Tham khảo thêm: `UC-M6-SPEC-2026` (bản nháp Module 6), `ERD_Specification.md` §4.7, §7.1, §7.8, §9, G-01, G-13, G-14b. Mục 5.2 dùng SQL Server DDL thay Prisma; mục 9 là URL mapping Servlet thay REST thuần (giống M1–M5) |
| 2026-10-25 | `Review Board & Ngô Thị Bích Thảo` | Chuẩn hóa ADR-M6-001 (Amended 2026-10-25): Thay thế quyết định D-HK ngày 07/10/2026. Housekeeper không nhập giá bằng tay; Backend tự động áp đơn giá resort (từ `ancillary_item` / `laundry_pricing`) và lập tức sinh dòng `Folio_Line_Item` vào Folio phòng theo BR-10 & Data BR #7. Module 5 tổng hợp hóa đơn khi checkout. Đồng bộ toàn bộ tài liệu đặc tả và codebase Java.                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| 2026-11-07 | `canh27 (Cảnh) cùng Claude`          | Đồng bộ tài liệu theo code Module 6 (phương án C, ADR-M6-001 Amended): vẽ lại §6.4 (sequence UC28) — Module 6 tự tra `ancillary_item.unit_price`, sinh `folio_line_item` (`source_module = 'M6'`), cộng `folio.balance_due` / `total_minibar`, gán `billing_status = 'Billed'`; bỏ `HousekeepingChargeSourceDao` và luồng Module 5 `findUnbilled` / `markBilled`; cập nhật nguyên tắc D-HK, bảng truy vết, NFR, class diagram, bất biến I5, SQL §5.2.3, DDL M6-MIG-001 (`ancillary_item.unit_price`, `laundry_pricing`), state diagram §6.7.3, event catalog, DTO, mã lỗi UC28 / UC30, checklist, glossary; ghi các khác biệt còn lại giữa ADR và code ở GAP-M6-09…11. Nội dung D-HK cũ (07/10/2026) vẫn xem được trong lịch sử Git.                                                                            |
| 2026-11-13 | `Codex`                                | Reworked the Module 6 sequence diagrams in §6.1–§6.5 and §6.8–§6.9 in English. Aligned dashboard/task concurrency, UC27 status transitions, UC28/UC30 idempotency and immediate folio posting, deferred maintenance locks, and Night Audit with the accepted ADRs and interface contracts.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |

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
(1) Đọc §0.3 Logic Issues và §0.4 Phụ thuộc chặn — đặc biệt ADR-M6-001 (tự động áp giá resort & sinh folio_line_item tức thì; housekeeper không nhập giá tay)
(2) Viết test theo GRANDHAVEN-M6-TDD-001 → chạy → xác nhận FAIL (Red Gate §14.3)
(3) Implement đúng chữ ký §8 → test xanh
(4) Refactor, giữ test xanh
(5) Tick Checklist §11.4 và §17.3 rồi mới tạo Merge Request (nhánh feat/module6-housekeeping, KHÔNG push main)
```

- **Spec-Driven:** class, method, câu SQL, mã lỗi trong code phải có ở §5, §8, §10. Thứ chưa có thì sửa spec trước (ghi CHANGELOG) rồi mới code.
- **Test-Driven:** mỗi rule ở §2 có ít nhất một test ở §13 và `GRANDHAVEN-M6-TDD-001`. Test phải FAIL với stub trước khi implement.

### 0.2. Nguồn đặc tả

| Ưu tiên  | Tài liệu                                                                                                                                                               | Phần dùng                                                                                                                                                                                                                                                                                                             |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1          | `02-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md` (Document ID `UC-GRANDHAVEN-SPEC-2026`, v1.1)                                                     | §8 UC26–UC30, §2 Actor (ACT-02, ACT-05, ACT-06), §9.1, §9.3 include/extend, §10 BR-01…BR-10                                                                                                                                                                                                                      |
| 2          | `02-Requirement/ISP392-HOS-04.md`                                                                                                                                      | Module 6 (Student 6), mục 6.C Guest Cycle (vòng trạng thái phòng), mục 6.D Charge-to-Room, mục 6.E Night Audit                                                                                                                                                                                                   |
| 3          | `03-Design/Database/resort.sql`                                                                                                                                        | `cleaning_task`, `minibar_consumption`, `maintenance_report`, `laundry_request` (Module 6 sở hữu); `villa`, `villa_category`, `room_booking`, `booking`, `folio`, `account`, `role`, `account_role`, `audit_log`, `treatment_room`, `spa_session` (đọc / ghi có giới hạn, §5.2.2) |
| 4          | `03-Design/ADR-001_MVC-Pattern.md`                                                                                                                                     | 4 layer, 8 AI Prompt Constraint                                                                                                                                                                                                                                                                                         |
| 5          | `03-Design/Coding-Convention.md` v2.1                                                                                                                                  | Đặt tên, package`controller.housekeeping`, `views/housekeeping/`, layer rule, kiểu dữ liệu, AuthFilter §6.7, transaction §10.2, Git §13                                                                                                                                                                    |
| —         | `02-Requirement/Business_Rules.md` (`BR-GH-2026`)                                                                                                                    | Data BR#7, #9, #11, #12, #13, #14, #15, #16; bảng ánh xạ mã BR (mục 3)                                                                                                                                                                                                                                             |
| —         | `03-Design/Screen Flow (1).drawio`                                                                                                                                     | Staff Login →**Housekeeper Dashboard** → **Cleaning Task** · **Record Minibar / Ammenity** · **Report Maintenance Issues** · **Record Laundry Service**                                                                                                                              |
| —         | `00-Policy/PHASE-3_TDS.md`                                                                                                                                             | Khung 17 mục của tài liệu này                                                                                                                                                                                                                                                                                      |
| —         | ADR-M6-001 (Amended 2026-10-25)                                                                                                                                          | Housekeeper không nhập giá tay; Backend tự động tra đơn giá resort và lập tức sinh dòng Folio_Line_Item; Module 5 chỉ đọc tổng hợp hóa đơn khi checkout                                                                                                                                            |
| tham khảo | `04-Implement/Module 6 Specificate/Module 6 Specification/UC-Module6-Specification.md` (`UC-M6-SPEC-2026`, Draft)                                                    | Mô hình 2 cột trạng thái villa (§4), các tình huống ngoại lệ đã phân tích.**Không** dùng các mã sub-UC (`UC26-SUB1`…) và mã EF mới (`EF26-1`…) của bản nháp vì AGENTS.md cấm tự đặt số hiệu UC; các tình huống đó được ánh xạ sang mã lỗi §10                  |
| tham khảo | `02-Requirement/Entities Relationship Diagram/ERD_Specification.md`                                                                                                    | §4.7 (vòng đời`cleaning_task`, `maintenance_report`), §7.1 (ma trận villa 2 chiều), §9 (job định kỳ), G-01, G-13, G-14b                                                                                                                                                                                  |
| tham khảo | `GRANDHAVEN-M1-IMP-001` §8.4, §9.1 · `GRANDHAVEN-M2-IMP-001` ADR-M2-006, §5.2.3, §8.2 · `GRANDHAVEN-M5-IMP-001` L3, L4, ADR (Dynamic Aggregation), DEP-M5-05 | Hợp đồng dùng chung mà Module 6 gọi hoặc phải đáp ứng                                                                                                                                                                                                                                                        |

> Yêu cầu ghi thư mục kết quả là `04_Implement`; thư mục thực tế trong repo là `04-Implement/`. Tài liệu đặt ở `04-Implement/Module 6 Specificate/GRANDHAVEN-M6-IMP-001/`, cùng quy ước với Module 1–5.
>
> **Mã BR:** tài liệu dùng `BR-01…BR-10` của UC Spec §10 và ghi thêm "Data BR #n" theo `Business_Rules.md` mục 1 khi cần quy tắc dữ liệu chi tiết. Lưu ý bảng ánh xạ của `Business_Rules.md` lệch với UC Spec ở hai chỗ liên quan Module 6: **BR-08** trỏ tới Data BR #15 + #12 (UC Spec: *Prioritized Cleaning Dispatch*), **BR-09** trỏ tới Data BR #14 (UC Spec: *Maintenance Room Lockdown*). Hai cách hiểu này **không mâu thuẫn** — Data BR là cách hiện thực của BR tương ứng — nên tài liệu trích cả hai.

### 0.3. Logic Issues Resolved

> Bắt buộc đọc trước khi code. Test encode **hành vi đã sửa** ở cột cuối, không phải câu chữ gốc.

| #             | Đặc tả gốc (thiếu / mâu thuẫn)                                                                                                                                                                                                                                                                                                                                                            | Thực tế schema / quyết định                                                                                                                                                                                                                                                                 | Hành vi áp dụng trong Module 6                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| ------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **L1**  | UC28 bước 2–5: "System validates item availability and **unit price**… computes total `Quantity × Unit_Price`… pushes charge into `FOLIO_LINE_ITEM`"; AF28-1 "records extra amenity replenishment **with fee**"; UC30 bước 2–4: "calculates fee according to tariff… posts charge"; BR-10, Data BR #7: "cost must **instantly** auto-generate a Folio_Line_Item" | **Chuẩn hóa BR-10 & ADR-M6-001 (Amended 2026-10-25):** Housekeeper **không nhập giá tay**, chỉ ghi nhận mặt hàng & số lượng thực tế. Hệ thống tự động lấy đơn giá resort, tính thành tiền và lập tức đẩy dòng `Folio_Line_Item` vào Folio phòng. | **Tự động định giá và sinh Folio Line Item tức thì**: Module 6 đọc đơn giá từ danh mục resort (`ancillary_item.unit_price` cho minibar/amenity và `laundry_pricing` cho giặt ủi). Hệ thống tính thành tiền, tự động `INSERT INTO folio_line_item` (`source_module = 'M6'`), cập nhật `folio.balance_due` / `total_minibar` / `total_laundry`, liên kết `folio_line_item_id` và đánh dấu `billing_status = 'Billed'`. **Module 5** (Checkout & Billing) tổng hợp hóa đơn cuối cùng bằng cách đọc các dòng từ `folio_line_item` mà không cần tính lại hay lo trùng lặp chi phí. |
| **L2**  | UC27, UC29 dùng một cột`VILLA.Physical_Status` với giá trị "Needs Cleaning", "Available", "Maintenance"                                                                                                                                                                                                                                                                                  | `villa` có **hai** cột: `front_desk_status` (Vacant, Occupied, Departure, Expected Arrival, Out of Order, Out of Service) và `housekeeping_status` (Clean, Dirty). Data BR #11                                                                                                    | Ánh xạ cố định (giống ADR-M2-006 L12):**Needs Cleaning** = `housekeeping_status = 'Dirty'`; **Available** = `front_desk_status ∈ {Vacant, Expected Arrival}` **và** `housekeeping_status = 'Clean'`; **Maintenance** = `front_desk_status ∈ {Out of Order, Out of Service}`. Module 6 ghi `housekeeping_status` (Dirty ↔ Clean) và chỉ ghi `front_desk_status` cho việc khoá / mở khoá bảo trì (ADR-M6-003)                                                                                                                                                                                                      |
| **L3**  | UC27 bước 5 "atomically updates`VILLA.Physical_Status = 'Available'`"                                                                                                                                                                                                                                                                                                                        | Villa chỉ bán được khi**cả hai** cột đồng ý; Module 6 không sở hữu chiều front desk                                                                                                                                                                                          | Hoàn tất dọn phòng chỉ đổi`housekeeping_status: Dirty → Clean` (CAS). Villa "Available" khi front desk đang `Vacant`/`Expected Arrival`. Với villa `Occupied` (dọn lưu trú) chỉ đổi housekeeping, front desk giữ nguyên                                                                                                                                                                                                                                                                                                                                                                                                                      |
| **L4**  | UC26 bước 3 HIGH = "guests arriving**within 2 hours** or same day"                                                                                                                                                                                                                                                                                                                       | `booking` chỉ có `check_in_date DATE`, **không có giờ đến dự kiến**                                                                                                                                                                                                           | HIGH = villa`Dirty` có khách đến **hôm nay** (`front_desk_status = 'Expected Arrival'` **hoặc** có `room_booking` `Reserved` của booking `Confirmed` với `check_in_date = hôm nay` — bắt cả trường hợp G-14b: villa vừa trả phòng sáng nay, job buổi sáng của M2 đã chạy trước đó). Nhánh "trong 2 giờ" **không làm được** → **GAP-M6-01** (cần cột giờ đến dự kiến)                                                                                                                                                                                                                  |
| **L5**  | UC26 chỉ nêu 3 nhóm: HIGH (khách đến), MEDIUM (villa trống bẩn), LOW (phòng spa giữa các buổi)                                                                                                                                                                                                                                                                                       | Data BR#12 (Night Audit) đặt **mọi villa `Occupied`** thành `Dirty` mỗi đêm "để villa xuất hiện trên lịch dọn buổi sáng" — nhưng UC26 không xếp villa có khách vào nhóm nào                                                                                   | Villa`Occupied` + `Dirty` (dọn phòng đang ở — *stayover*) xếp **LOW** cùng phòng spa: khách đang ở nên thời điểm dọn linh hoạt, không chặn check-in của ai. Villa `Departure` (khách chưa trả phòng) hiện ở hàng chờ "Chờ trả phòng", **không nhận được** (`M6-007`)                                                                                                                                                                                                                                                                                                                                         |
| **L6**  | UC26 "Spa treatment rooms between scheduled sessions" (LOW); UC27 "inspecting and sanitizing the villa/spa room"                                                                                                                                                                                                                                                                                 | `cleaning_task.villa_id NOT NULL`, không có cột phòng spa; `treatment_room` không có trạng thái bẩn / sạch (ERD G-01)                                                                                                                                                              | Đề xuất`cleaning_task.treatment_room_id` (**DEP-M6-2**, M6-MIG-001). Khi có: phòng spa cần dọn = phòng có `spa_session` hôm nay đã kết thúc (`end_time ≤ now`, trạng thái `Completed`/`No-Show`) **sau** lần dọn hoàn tất gần nhất của phòng đó; thẻ hiện giờ phiên kế tiếp. Module 6 **không ghi** `treatment_room.status` (giống M3 L4). Trước khi có DEP-M6-2 → nhóm LOW chỉ có villa stayover                                                                                                                                                                                              |
| **L7**  | UC26 bước 5: chọn phòng → "System marks task as In Progress"; ERD §7.8:`Pending → In Progress → Completed`; `GRANDHAVEN-M5-IMP-001` L3: checkout "kích hoạt tạo / cập nhật `cleaning_task` ưu tiên High"                                                                                                                                                                    | Không có job nào bảo đảm luôn có`cleaning_task` cho mọi villa bẩn; nhiều nguồn có thể tạo task trùng                                                                                                                                                                           | Danh sách dashboard**tính động** từ trạng thái villa (ADR-M6-002). `cleaning_task` được tạo khi housekeeper **nhận việc** (INSERT `In Progress`), hoặc tồn tại sẵn ở `Pending` do Module 5 / AF29-1 tạo qua `CleaningTaskDao.insertPendingIfAbsent()`. Ưu tiên lưu trong `priority` luôn được **tính lại** lúc nhận việc. Mỗi villa có tối đa **một** task mở (`Pending`/`In Progress`) — khoá dòng villa + filtered unique index (DEP-M6-2)                                                                                                                                             |
| **L8**  | UC27 bước 2 "System validates required checklist items"; BR "AHLA Housekeeping & Sanitation Standards"                                                                                                                                                                                                                                                                                         | Không có bảng checklist                                                                                                                                                                                                                                                                       | Checklist là**hằng số** theo loại việc trong `CleaningChecklist` (enum, §8.3); mọi mục đều bắt buộc. Kết quả lưu vào `cleaning_task.notes` dạng JSON `{"v":1,"checklist":[...],"note":"..."}`. Nội dung mục mặc định cần Operations xác nhận — **GAP-M6-05**                                                                                                                                                                                                                                                                                                                                                               |
| **L9**  | EF27-1 "Checklist incomplete**or pending maintenance issue**"                                                                                                                                                                                                                                                                                                                              | `maintenance_report.status` không có CHECK; M2 coi báo cáo "mở" là `status <> 'Resolved'` (Q-OPEN-MAINT)                                                                                                                                                                               | Báo cáo mở =`status <> 'Resolved'` (dùng **chung** câu Q-OPEN-MAINT với M2). Villa còn báo cáo mở → không hoàn tất được (`M6-005`, kèm số báo cáo). Checklist thiếu → `M6-006` kèm danh sách mục còn thiếu                                                                                                                                                                                                                                                                                                                                                                                                                     |
| **L10** | UC29 bước 2 chọn "severity (Critical / Major / Minor)"; Data BR#14 phân biệt `OOO` (lỗi lớn) / `OOS` (lỗi nhỏ, không gán được hôm nay); `impact_level CHECK IN ('OOO','OOS','None')`                                                                                                                                                                                        | UC không nói housekeeper chọn`impact_level`                                                                                                                                                                                                                                                 | `impact_level` **suy ra** từ severity: Critical → `OOO`, Major → `OOO`, Minor → `OOS` (`MaintenanceImpactPolicy`, ADR-M6-004). Module 6 **không** sinh `None` ở v1.0 vì UC29 + BR-09 yêu cầu mọi báo cáo đều khoá villa                                                                                                                                                                                                                                                                                                                                                                                                         |
| **L11** | UC29 bước 4 "immediately changes Physical_Status = Maintenance"                                                                                                                                                                                                                                                                                                                                | Villa đang`Occupied`/`Departure` có khách ở bên trong; đổi front desk sang `Out of Order` làm mất trạng thái có khách (ERD G-13)                                                                                                                                              | Villa có khách: báo cáo vẫn được tạo, front desk**giữ nguyên**, phản hồi báo "khoá sẽ áp dụng khi khách trả phòng — báo lễ tân nếu cần đổi villa". Khoá được áp dụng **ngay khi** villa về `Vacant`/`Expected Arrival` bởi `MaintenanceLockSweeper` (5 phút/lần + sau Night Audit). Trong lúc chờ, UC27 bị chặn (L9) nên villa vẫn `Dirty` → Data BR #11 chặn check-in                                                                                                                                                                                                                              |
| **L12** | AF29-1 "Maintenance marks ticket Resolved → System sets Physical_Status = Needs Cleaning (requires housekeeper sign-off before becoming Available)"                                                                                                                                                                                                                                             | Actor "Maintenance Team"**không có** trong Actor Catalog; seed role 6 `Housekeeper` = "Villa Housekeeping **& Maintenance** Staff"; ERD G-13 đề xuất về `Vacant` + `Dirty`                                                                                               | Người có role`HOUSEKEEPER` hoặc `MANAGER` đánh dấu `Resolved`. Khi villa **không còn** báo cáo mở: front desk `Out of Order`/`Out of Service` → `Expected Arrival` (nếu có khách đến hôm nay) hoặc `Vacant`; housekeeping → `Dirty`; tạo task `Pending` loại `Post-Maintenance Clean`. Villa chỉ "Available" sau UC27. Còn báo cáo mở khác → giữ khoá ở mức cao nhất còn lại (có thể hạ `OOO → OOS`)                                                                                                                                                                                              |
| **L13** | UC29 bước 6 "routes work order alert to resort maintenance department"; UC29 postcondition 4 "Alert notification dispatched"                                                                                                                                                                                                                                                                   | Không có kênh thông báo, không có địa chỉ nhận;`EmailService` (M1 §8.4) không có method cho việc này                                                                                                                                                                           | v1.0: "work order" = phiếu xuất hiện ngay trên**Maintenance Queue** (`/housekeeping/maintenance`) cho mọi tài khoản Housekeeper / Manager, sắp theo severity. Email / SMS → **GAP-M6-04** (v1.1)                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| **L14** | UC27 bước 6 "pushes real-time status update to Front Desk Check-in Dashboard"; UC26 postcondition 1 "rendered dynamically in real time"                                                                                                                                                                                                                                                        | Dự án dùng Servlet/JSP, không có WebSocket / SSE                                                                                                                                                                                                                                            | Đồng bộ qua**cùng database**: màn hình lễ tân (M2) đọc `villa` ở mỗi lần tải. Dashboard housekeeping tự làm mới mỗi `housekeeping.dashboard.refreshSeconds` (mặc định 60 s) bằng `<meta http-equiv="refresh">` **chỉ** ở trang danh sách                                                                                                                                                                                                                                                                                                                                                                                    |
| **L15** | UC28 precondition "Villa is occupied**or under post-checkout cleaning inspection**"; "Active booking folio exists"                                                                                                                                                                                                                                                                         | Sau khi checkout, folio của Module 5 đã`Paid`; ghi thêm tiêu thụ lúc đó sẽ không bao giờ được thu (BR-02)                                                                                                                                                                       | Chỉ ghi khi villa có`room_booking.status = 'Checked-In'` (gồm ngày trả phòng, villa đang `Departure`, trước khi lễ tân bấm check-out). `folio` của phòng (nếu đã có) phải `Open`; `Finalized`/`Paid` → `M6-010` "Báo lễ tân xử lý phát sinh". Không có `room_booking` `Checked-In` → `M6-009`. Phát sinh sau trả phòng là nghiệp vụ của Module 5                                                                                                                                                                                                                                                               |
| **L16** | UC28 postcondition 3 "Minibar stock balance is deducted"; bước 6 "updates remaining villa inventory count"                                                                                                                                                                                                                                                                                     | Không có bảng tồn kho minibar theo villa, không có luồng bổ sung hàng                                                                                                                                                                                                                   | **Ngoài phạm vi v1.0** — **GAP-M6-03**. Bước 1 "default stock list" = danh mục mặt hàng `ancillary_item` (DEP-M6-1) kèm `default_par_qty` (số lượng chuẩn) để housekeeper đối chiếu                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **L17** | `minibar_consumption.item_name` là văn bản tự do; không có danh mục chuẩn; `unit_price NOT NULL`; `laundry_request.total_charge NOT NULL`, chỉ có `item_count`, không có loại đồ / loại dịch vụ / tốc độ                                                                                                                                                            | Backend tự động lấy đơn giá resort từ `ancillary_item` và biểu giá `laundry_pricing`, tính thành tiền và lưu vào `unit_price` / `total_charge`, liên kết `folio_line_item_id`                                                                                       | **Chuẩn hóa ADR-M6-001 (Amended 2026-10-25):** Thêm `item_code` → danh mục `ancillary_item` (có `unit_price`), `item_category`, `recorded_by_account_id`, `submission_id`, `billing_status` (`Billed`), `folio_line_item_id`; giặt ủi thêm `service_type`, `turnaround`, `delivered_at`, `delivered_by_account_id` và bảng `laundry_request_item`. Module 6 tự động tính tiền và sinh `folio_line_item` tức thì (`source_module = 'M6'`). Module 5 đọc dòng phí tổng hợp khi checkout.                                                                                                                  |
| **L18** | UC30 bước 1 "Housekeeper collects laundry bag… selects guest room"; bước 5 "generates tracking ticket"; bước 6 "updates laundry status to Delivered"                                                                                                                                                                                                                                      | `laundry_request.status` không có CHECK; không có mã phiếu                                                                                                                                                                                                                               | Trạng thái`Processing` → `Delivered` (CAS). Mã phiếu = `LR-` + `laundry_id` 6 chữ số (`LR-000123`), in trên nhãn túi đồ. Không có trạng thái huỷ / hư hỏng ở v1.0 (khiếu nại xử lý tại Module 5 AF21-1)                                                                                                                                                                                                                                                                                                                                                                                                                             |
| **L19** | UC30 bước 2 "garment categories, selected turnaround speed"; mô tả "Wash & Fold, Dry Cleaning, Express Eco-Steam"                                                                                                                                                                                                                                                                            | Không có danh mục loại đồ                                                                                                                                                                                                                                                                  | `service_type ∈ {Wash & Fold, Dry Cleaning, Express Eco-Steam}` (UC30), `turnaround ∈ {Standard, Express}`; loại đồ là enum `GarmentCategory` (§8.3) — danh sách mặc định cần Operations xác nhận (**GAP-M6-06**)                                                                                                                                                                                                                                                                                                                                                                                                                           |
| **L20** | UC26 AF26-1 "filters tasks by resort zone (Beachfront, Hillside) or Spa wing"                                                                                                                                                                                                                                                                                                                    | `villa` không có cột khu vực (`floor` là tầng, `notes` tự do)                                                                                                                                                                                                                       | Lọc theo**loại villa** (`villa_category_id`) và "Spa wing" (chỉ phòng spa, sau DEP-M6-2). Lọc theo khu → **GAP-M6-02** (cần cột `villa.zone`, chủ sở hữu master data Module 1). Khi lọc, dashboard luôn báo số việc **HIGH bị ẩn** ngoài bộ lọc                                                                                                                                                                                                                                                                                                                                                                            |
| **L21** | Data BR#12 Overnight Dirty Guarantee — không UC nào sở hữu; `GRANDHAVEN-M2-IMP-001` §1.1 ghi "Night Audit BR-12 (Module 6)"                                                                                                                                                                                                                                                              | Không có scheduler;`audit_log.account_id NOT NULL`                                                                                                                                                                                                                                           | Module 6 sở hữu`NightAuditJob` (ADR-M6-006): 00:00 hằng ngày (giờ `Asia/Ho_Chi_Minh`) và khi ứng dụng khởi động nếu đêm nay chưa chạy; một câu `UPDATE` compare-and-set `Occupied + Clean → Dirty`; ghi `audit_log` bằng tài khoản `SYSTEM` (DEP-M2-4). Job **không** tạo `cleaning_task` (dashboard tự tính, L7)                                                                                                                                                                                                                                                                                                        |
| **L22** | AuthFilter mẫu (Coding-Convention §6.7)`{"/housekeeping/", "HOUSEKEEPER,MANAGER"}`; `GRANDHAVEN-M1-IMP-001` §9.1 đã đặt `rule("/housekeeping/", HOUSEKEEPER, RECEPTIONIST, MANAGER)` kèm chú thích "lễ tân xem / báo hỏng"                                                                                                                                                   | UC29 chỉ có Primary Actor là Housekeeper                                                                                                                                                                                                                                                      | Giữ rule của M1 (tầng 1). Tầng 2 trong Servlet:`RECEPTIONIST` **chỉ xem** dashboard và Maintenance Queue (để biết villa nào sắp sẵn sàng / đang khoá); mọi `POST` của lễ tân → `M6-003`. Chú thích "báo hỏng" ở M1 cần sửa thành "chỉ xem" (gửi MR cho Module 1)                                                                                                                                                                                                                                                                                                                                                             |
| **L23** | Ghi nhận chi phí tức thì vào Folio theo BR-10 & Data BR #7                                                                                                                                                                                                                                                                                                                                  | Chuẩn hóa theo ADR-M6-001 (Amended 2026-10-25)                                                                                                                                                                                                                                                 | Áp dụng cho Module 6: `ConsumptionServiceImpl` sử dụng `FolioLineItemDao.insert()` và `updateFolioTotals()` để sinh dòng chi phí tức thì (`source_module = 'M6'`). Không class nào của Module 6 gọi `PaymentDao` hay can thiệp vào thanh toán/checkout (do Module 5 sở hữu).                                                                                                                                                                                                                                                                                                                                                             |
| **L24** | `UC-M6-SPEC-2026` (bản nháp) đặt `UC26-SUB1`, `UC28-SUB2`, `EF26-1…`, `AF28-2`, `AF30-1/2`, `EF29-1…3`; mô tả "System prices it and posts the charge"                                                                                                                                                                                                                      | AGENTS.md: "KHÔNG tự đặt số hiệu UC/BR mới"; D-HK                                                                                                                                                                                                                                         | Tài liệu này chỉ dùng mã của`UC-GRANDHAVEN-SPEC-2026`. Tình huống ngoại lệ bổ sung được gọi bằng **mã lỗi** (§10) và Logic Issue. Phần định giá / ghi folio của bản nháp **bị thay** bởi ADR-M6-001                                                                                                                                                                                                                                                                                                                                                                                                                        |

### 0.4. Phụ thuộc chặn (Blocking Dependencies)

Theo quyết định D7 của giảng viên (2026-10-05), **database sẽ sửa sau**. Các phần dưới đây đã được đặc tả đầy đủ nhưng **không chạy được trên schema hiện tại** cho tới khi migration được duyệt và áp dụng. `resort.sql` **không** bị sửa bởi tài liệu này.

| ID       | Thay đổi cần có                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   | Chặn tính năng                                                                                                                                                | Chủ sở hữu                     |
| -------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| DEP-M6-1 | M6-MIG-001 phần A: bảng`ancillary_item` (không có giá); `minibar_consumption` (`unit_price`1 NULL, `item_code`, `item_category`, `recorded_by_account_id`, `submission_id`, `billing_status`, `folio_line_item_id`); `laundry_request` (`total_charge` NULL, `service_type`, `turnaround`, `recorded_by_account_id`, `delivered_at`, `delivered_by_account_id`, `submission_id`, `billing_status`, `folio_line_item_id`, CHECK `status`); bảng `laundry_request_item` (L1, L17–L19) | UC28, AF28-1, UC30 (ghi). Đọc cho Module 5                                                                                                                     | Chủ`resort.sql`                |
| DEP-M6-2 | M6-MIG-001 phần B:`cleaning_task` (CHECK `status`, `villa_id` NULL + `treatment_room_id` + CHECK đúng một đích, filtered unique index một task mở / villa và / phòng spa) (L6, L7)                                                                                                                                                                                                                                                                                                                                  | Phòng spa ở UC26/UC27; chốt cứng "một task mở / villa" ở tầng DB (ở schema hiện tại đã có khoá dòng villa thay thế)                             | Chủ`resort.sql`                |
| DEP-M6-3 | M6-MIG-001 phần C:`maintenance_report` (`equipment_name`, `resolved_by_account_id`, `resolution_note`, CHECK `status`, `severity`, nhất quán `resolved_at`) (L10, L12)                                                                                                                                                                                                                                                                                                                                               | Lưu tên thiết bị thành cột riêng; người xử lý. Trước khi có: tên thiết bị ghép đầu`issue_description` dạng `"[<thiết bị>] <mô tả>"` | Chủ`resort.sql`                |
| DEP-M6-4 | **Module 5** tổng hợp các dòng `folio_line_item` do Module 6 tự động sinh (`source_module = 'M6'`), đọc `total_minibar` và `total_laundry` khi làm thủ tục trả phòng (UC21). Khi khách khiếu nại (AF21-1), Module 5 sử dụng `adjustLineItem` để điều chỉnh trực tiếp trên dòng folio trước khi thanh toán (UC22). Khớp với `GRANDHAVEN-M5-IMP-001` DEP-M5-05 và L4.                                                                                                              | BR-02, BR-07, BR-10 end-to-end                                                                                                                                   | Module 5                          |
| DEP-M6-5 | Bảng giá minibar / amenity / giặt ủi (`ancillary_item.unit_price`, `laundry_pricing`) được cấu hình sẵn trong CSDL resort                                                                                                                                                                                                                                                                                                                                                                                               | Module 6 tự động tra cứu để tính thành tiền khi ghi nhận tiêu thụ                                                                                    | Quản trị resort / Database Seed |
| DEP-M6-6 | Tài khoản`SYSTEM` (`system@thegrandhaven.local`, `is_active = 0`) — chính là **DEP-M2-4** (M2-MIG-001); `AccountDao.findIdByEmail(String)` (Module 1)                                                                                                                                                                                                                                                                                                                                                              | `NightAuditJob`, `MaintenanceLockSweeper` ghi `audit_log`                                                                                                  | Module 1 / Module 2               |
| DEP-M6-7 | Hợp đồng Module 2**đã có**: `InventoryLockDao.lockVilla()`, `.lockRoomBooking()`; `VillaDao.compareAndSetFrontDesk()`, `.compareAndSetHousekeeping()`; `BookingDao.hasConfirmedArrival()` (GRANDHAVEN-M2-IMP-001 §8.2, §5.2.3). Method **đề xuất thêm** (SQL ở §5.2.3): `VillaDao.markOccupiedDirty()` (Q-NIGHT-DIRTY), `RoomBookingDao.findActiveStayByVilla()` (Q-STAY-BY-VILLA), `RoomBookingDao.findStayForUpdate()` (Q-STAY-RECHECK)                                                   | Mọi luồng ghi của Module 6                                                                                                                                    | Module 2                          |
| DEP-M6-8 | Module 5 khi checkout (BR-13) gọi`CleaningTaskDao.insertPendingIfAbsent()` thay vì tự `INSERT cleaning_task` (L7)                                                                                                                                                                                                                                                                                                                                                                                                              | Tránh task trùng                                                                                                                                               | Module 5                          |

**Làm được ngay trên schema hiện tại:** `CleaningPriorityCalculator`, `CleaningChecklist`, `MaintenanceImpactPolicy`, `MaintenanceLockPolicy`, `HousekeepingPolicy`, các enum trạng thái (unit test thuần); UC26 (phần villa), UC27, UC29 + AF29-1 (tên thiết bị ghép vào mô tả), `NightAuditJob` (trừ dòng audit nếu chưa có `SYSTEM`), `MaintenanceLockSweeper`.

**Integration test** chạy trên `TheGrandHaven_Test` **đã áp** `M6-MIG-001` (và `M2-MIG-001` cho tài khoản `SYSTEM`). Database thật giữ nguyên cho tới khi chủ `resort.sql` duyệt. Ứng dụng tự phát hiện schema (`SchemaCapabilityProbe`, §8.1) để bật / tắt UC28, UC30 và phòng spa — không cần sửa code khi migration được áp.

---

## 1. Tổng quan Module

Module 6 là **bộ phận buồng phòng** của hệ thống. Nó quyết định một villa đã sạch và an toàn để bán lại hay chưa: xếp hàng việc dọn theo khách sắp đến, ghi nhận việc dọn xong, khoá villa ngay khi phát hiện hư hỏng, và **ghi lại số lượng** đồ minibar, amenity, đồ giặt khách đã dùng để bộ phận lễ tân tính tiền khi trả phòng.

Module có ba ràng buộc quan trọng:

1. **Villa không được bán khi chưa sạch hoặc đang hỏng.** Hoàn tất dọn phòng là bước duy nhất đưa `housekeeping_status` về `Clean` (ngoài thao tác thủ công của lễ tân ở M2 UC09). Báo cáo bảo trì khoá villa ngay lập tức (BR-09) và chặn hoàn tất dọn phòng cho tới khi xử lý xong.
2. **Housekeeper không nhập giá (D-HK, đã chuẩn hoá bởi ADR-M6-001 Amended).** Housekeeper chỉ ghi mã mặt hàng và số lượng; mọi tham số giá từ client bị từ chối (`M6-012`). `ConsumptionServiceImpl` tự tra đơn giá resort (`ancillary_item.unit_price`, `laundry_pricing`), tính thành tiền và sinh `folio_line_item` (`source_module = 'M6'`) ngay trong transaction ghi nhận. Giá chỉ có một nguồn sự thật (bảng giá resort); màn hình hiện đơn giá / thành tiền để đối chiếu nhưng không có ô nhập giá, nên housekeeper không thể (cố ý hay vô tình) làm lệch doanh thu. Module 5 chỉ đọc `folio_line_item` để tổng hợp hoá đơn, không định giá lại.
3. **Tối thiểu hoá dữ liệu (BR-03 hướng ngược lại).** Housekeeper không cần biết khách là ai. Màn hình Module 6 chỉ hiện **số villa**, loại villa, ngày trả phòng; không hiện tên, email, giấy tờ hay bất kỳ dữ liệu sức khoẻ nào. Không câu SQL nào của Module 6 join tới `health_profile`, `guest_profile`, `residence_declaration`.

| Field                           | Value                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| ------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Module Name**           | Module 6 — Housekeeping & Villa Operations                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| **Bounded Context**       | Rooms Division — Housekeeping & Engineering                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| **Data Classification**   | `Internal` — trạng thái villa, việc dọn, phiếu bảo trì, số lượng tiêu thụ theo `room_booking_id`, tên nhân viên. **Không** có PII của khách, **không** có dữ liệu sức khoẻ, **không** có dữ liệu tiền                                                                                                                                                                                                                                                                       |
| **Compliance Scope**      | Nghị định 356/2025/NĐ-CP — nguyên tắc tối thiểu hoá (Module 6 không xử lý dữ liệu cá nhân nhạy cảm) · AHLA Housekeeping & Sanitation Standards (UC27) · USALI (phân loại doanh thu "Other Operated Departments" do Module 5 làm)                                                                                                                                                                                                                                                                         |
| **Upstream Dependencies** | Module 1 (`account`, `role`, `account_role`, `villa`, `villa_category`, `treatment_room` master data, `AuthFilter`, `RoleName`, `SessionUser`, `DbContext`, `BusinessException`, `AuditLogDao`); Module 2 (`room_booking`, `booking`, trạng thái front desk, `VillaDao`, `InventoryLockDao`, `BookingDao.hasConfirmedArrival()`, tài khoản `SYSTEM`); Module 3 (`spa_session` — giờ kết thúc buổi spa, chỉ đọc, sau DEP-M6-2); Module 5 (`folio.folio_status` — chỉ đọc) |
| **Downstream Consumers**  | Module 2 UC08 / UC09 (villa`Clean` / `Out of Order` / `Out of Service`; `MaintenanceReportDao.countOpenByVilla()`); Module 5 UC21 / UC22 (đọc các dòng chi phí `source_module = 'M6'` qua `FolioLineItemDao` để tổng hợp hóa đơn khi checkout), UC24 (doanh thu Minibar / Laundry — "Other Operated Departments")                                                                                                                                                                                       |
| **Use Cases**             | UC26 (+ AF26-1), UC27 (+ EF27-1), UC28 (+ AF28-1), UC29 (+ AF29-1), UC30; job Data BR#12 (Night Audit)                                                                                                                                                                                                                                                                                                                                                                                                                           |
| **Business Rules**        | BR-08 (chính, UC26), BR-09 (chính, UC29), BR-02, BR-07, BR-10 (UC28, UC30 — thực hiện cùng Module 5 theo ADR-M6-001); Data BR#7, #9, #11, #12, #13, #14, #15, #16                                                                                                                                                                                                                                                                                                                                                          |
| **Màn hình**            | Staff Login →**Housekeeper Dashboard** (`views/housekeeping/dashboard.jsp`) → **Cleaning Task** (`cleaning-task-detail.jsp`) · **Record Minibar / Amenity** (`minibar-record.jsp`) · **Report Maintenance Issues** (`maintenance-create.jsp`, `maintenance-list.jsp`) · **Record Laundry Service** (`laundry-create.jsp`, `laundry-list.jsp`)                                                                                                                                   |

### 1.1. Phạm vi v1.0

| Trong phạm vi                                                                                                                                                                                     | Ngoài phạm vi (lý do)                                                                                                                                             |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| UC26 dashboard ưu tiên HIGH / MEDIUM / LOW tính động; nhận việc (`In Progress`) có khoá chống hai người nhận cùng villa; lọc theo loại villa (AF26-1)                            | Ưu tiên "trong 2 giờ" (GAP-M6-01 — không có giờ đến); lọc theo khu (GAP-M6-02 — không có cột)                                                          |
| Phòng spa trong nhóm LOW và "Spa wing" (sau DEP-M6-2)                                                                                                                                           | Phân công việc tự động cho từng housekeeper (UC không yêu cầu)                                                                                             |
| UC27 checklist bắt buộc theo loại việc, hoàn tất,`Dirty → Clean` (CAS), chặn khi còn báo cáo bảo trì mở (EF27-1)                                                                   | Đổi`front_desk_status` khi dọn xong (Module 2 / 5 sở hữu, L3)                                                                                                 |
| UC28 ghi nhận tiêu thụ minibar và amenity (AF28-1); tự động áp giá resort, sinh `folio_line_item` tức thì (ADR-M6-001); chống gửi trùng                                            | Nhập giá tay bởi Housekeeper (chống gian lận); trừ tồn kho minibar (GAP-M6-03)                                                                                |
| UC29 báo hỏng, suy ra OOO/OOS, khoá ngay hoặc khoá hoãn khi có khách; Maintenance Queue; bắt đầu xử lý; AF29-1 đánh dấu`Resolved` → `Dirty` + task `Post-Maintenance Clean` | Email / SMS cho đội kỹ thuật (GAP-M6-04); quy trình chuyển phòng cho khách đang ở (Module 2); báo hỏng phòng spa (M3 sở hữu`treatment_room.status`) |
| UC30 ghi nhận giặt ủi; tự động tính phí theo biểu giá resort + phụ phí express, sinh `folio_line_item` tức thì (ADR-M6-001); mã phiếu `LR-xxxxxx`; `Processing → Delivered` | Nhập giá tay bởi Housekeeper; khiếu nại bồi thường đồ giặt (Module 5 AF21-1 điều chỉnh dòng phí)                                                     |
| `NightAuditJob` (Data BR #12), `MaintenanceLockSweeper` (L11)                                                                                                                                  | Job buổi sáng Data BR#15 / #16 (Module 2 `VillaLifecycleJob`); chuyển `Departure → Vacant` khi checkout (Module 5, Data BR #13)                              |
| Tích hợp tự động sinh `FolioLineItem` (`source_module = 'M6'`) cho Module 5 đọc tổng hợp hóa đơn                                                                                   | Màn hình quản trị danh mục`ancillary_item` (seed bằng SQL ở v1.0 — GAP-M6-07)                                                                              |

---

## 2. Ma trận Truy vết

> **Policy:** Không viết code nếu không biết code đó phục vụ Rule nào.

| Requirement ID                                                  | Loại                  | Mô tả yêu cầu                                                                        | Thành phần Code                                                                                                                                                                                                  | Compliance        | ADR                              |
| --------------------------------------------------------------- | ---------------------- | ---------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------- | -------------------------------- |
| UC26                                                            | Use Case               | Dashboard việc dọn ưu tiên theo khách đến                                         | `HousekeepingDashboardServlet` → `HousekeepingServiceImpl.getDashboard()` → `CleaningTaskDao.findDashboardVillas()`, `.findDashboardSpaRooms()` → `CleaningPriorityCalculator.classify()`             | —                | **ADR-M6-002**             |
| UC26 bước 2 (include*Query Expected Arrivals (M2)*)         | Internal UC            | Đối chiếu khách đến hôm nay                                                       | Q-DASH-VILLA cột`has_arrival_today` (đọc `room_booking`, `booking`, `villa.front_desk_status`)                                                                                                          | —                | ADR-M6-002                       |
| UC26 bước 5                                                   | Use Case               | Nhận việc →`In Progress`, ghi người nhận                                         | `HousekeepingDashboardServlet` (`POST /housekeeping/tasks/start`) → `HousekeepingServiceImpl.startTask()`                                                                                                   | —                | **ADR-M6-002**             |
| UC26 / AF26-1                                                   | Alternative            | Lọc theo loại villa / Spa wing; báo số việc HIGH bị ẩn                            | `DashboardFilter`, `HousekeepingServiceImpl.getDashboard()`                                                                                                                                                    | —                | —                               |
| UC27                                                            | Use Case               | Mở thẻ việc, checklist, hoàn tất,`Dirty → Clean`                                 | `CompleteCleaningTaskServlet` → `HousekeepingServiceImpl.getTaskDetail()`, `.completeTask()` → `CleaningChecklist`, `VillaDao.compareAndSetHousekeeping()`                                             | AHLA              | ADR-M6-003                       |
| UC27 (extend*Update Villa Physical Status to Available (M2)*) | Internal UC            | Villa sẵn sàng cho check-in                                                            | `CompleteTaskResponse.readyForCheckIn` = front desk ∈ {Vacant, Expected Arrival} ∧ Clean                                                                                                                       | —                | ADR-M6-003                       |
| UC27 / EF27-1                                                   | Exception              | Checklist thiếu hoặc còn báo cáo bảo trì mở → chặn                             | `CleaningChecklist.missing()` → `M6-006`; `MaintenanceReportDao.countOpenByVilla()` → `M6-005`                                                                                                           | —                | ADR-M6-004                       |
| UC28                                                            | Use Case               | Ghi**số lượng** minibar đã dùng cho phòng đang lưu trú                   | `RecordMinibarServlet` → `ConsumptionServiceImpl.getMinibarPage()`, `.recordMinibar()` → `MinibarConsumptionDao.insertQuantities()`                                                                      | —                | **ADR-M6-001**, ADR-M6-005 |
| UC28 / AF28-1                                                   | Alternative            | Ghi amenity bổ sung (chỉ số lượng)                                                  | `ancillary_item.item_category = 'AMENITY'`, cùng đường ghi                                                                                                                                                   | —                | ADR-M6-001                       |
| UC28 (include*Auto-push Minibar Charge to Folio Line Item*)   | Internal UC            | Đẩy phí vào folio tức thì                                                          | Tự động sinh bởi Module 6 (ADR-M6-001): `FolioLineItemDao.insert()`, `updateFolioTotals()` với `source_module = 'M6'`, `billing_status = 'Billed'`                                                    | BR-10, Data BR #7 | **ADR-M6-001**             |
| UC29                                                            | Use Case               | Báo hỏng, khoá villa`Out of Order` / `Out of Service`                             | `ReportMaintenanceServlet` → `MaintenanceServiceImpl.reportIssue()` → `MaintenanceImpactPolicy`, `MaintenanceLockPolicy`, `VillaDao.compareAndSetFrontDesk()`                                          | —                | **ADR-M6-004**             |
| UC29 (extend*Lock Villa Physical Status to Maintenance (M2)*) | Internal UC            | Khoá villa khỏi Room Matrix của lễ tân                                              | M2 Q-FREE-VILLA / Q-CHECKIN-VILLA đã loại`Out of Order` / `Out of Service` (ADR-M2-006)                                                                                                                     | —                | ADR-M6-004                       |
| UC29 bước 6                                                   | Use Case               | Work order cho đội bảo trì                                                           | Maintenance Queue`GET /housekeeping/maintenance` → `MaintenanceServiceImpl.getQueue()`; `startWork()`                                                                                                       | —                | —                               |
| UC29 / AF29-1                                                   | Alternative            | Đánh dấu`Resolved` → `Dirty`, cần housekeeper ký nhận                         | `MaintenanceServiceImpl.resolve()` → `CleaningTaskDao.insertPendingIfAbsent()`                                                                                                                                | —                | ADR-M6-004                       |
| UC30                                                            | Use Case               | Ghi**số món** giặt ủi theo loại đồ, dịch vụ, tốc độ; mã phiếu        | `RecordLaundryServlet` → `ConsumptionServiceImpl.getLaundryPage()`, `.recordLaundry()` → `LaundryRequestDao.insertQuantities()`                                                                          | —                | **ADR-M6-001**, ADR-M6-005 |
| UC30 bước 6                                                   | Use Case               | Đánh dấu đã trả đồ                                                               | `ConsumptionServiceImpl.markLaundryDelivered()` (CAS)                                                                                                                                                            | —                | —                               |
| UC30 (include*Auto-push Laundry Charge to Folio Line Item*)   | Internal UC            | Đẩy phí giặt vào folio tức thì                                                    | Tự động tính theo `laundry_pricing` và sinh bởi Module 6 (ADR-M6-001): `FolioLineItemDao.insert()`, `updateFolioTotals()`                                                                              | BR-10, Data BR #7 | **ADR-M6-001**             |
| **BR-08**                                                 | Business Rule          | Ưu tiên villa có khách sắp đến                                                    | `CleaningPriorityCalculator` (bảng §6.6)                                                                                                                                                                       | —                | ADR-M6-002                       |
| **BR-09**                                                 | Business Rule          | Báo cáo bảo trì mở → villa`Maintenance`, không gán được                     | `MaintenanceLockPolicy` + CAS + `MaintenanceLockSweeper`; M2 đọc `countOpenByVilla()`                                                                                                                      | —                | **ADR-M6-004**             |
| **BR-02**                                                 | Business Rule          | Không check-out khi còn khoản chưa tính / chưa trả                                | Module 6: bản ghi tiêu thụ được ghi cùng dòng folio (`billing_status = 'Billed'`, `folio_line_item_id` ≠ NULL) nên checkout không còn khoản chưa tính; chỉ ghi khi folio `Open` (`M6-011`) | —                | ADR-M6-001                       |
| **BR-07**                                                 | Business Rule          | Module 5 gom mọi điểm bán qua`room_booking_id`                                     | Mọi bản ghi Module 6 gắn`room_booking_id` của phòng `Checked-In`                                                                                                                                          | —                | ADR-M6-001                       |
| **BR-10**                                                 | Business Rule          | Phí buồng phòng phải thành`folio_line_item`; chặn checkout khi chưa thanh toán | **Module 6** tự tra giá và sinh `folio_line_item` (`source_module = 'M6'`) ngay trong transaction (ADR-M6-001); Module 5 chỉ tổng hợp (DEP-M6-4)                                                   | —                | **ADR-M6-001**             |
| **D-HK**                                                  | Yêu cầu chủ dự án | Housekeeper không nhập giá tay (chuẩn hoá bởi ADR-M6-001)                          | Không có ô nhập giá; Controller từ chối tham số giá (`M6-012`); đơn giá do Service lấy từ CSDL; `TC-UNIT-008`, `TC-E2E-006`                                                                    | —                | **ADR-M6-001**             |
| Data BR#7                                                       | Data BR                | Minibar / Laundry →`folio_line_item`                                                  | Thực hiện **bởi Module 6 lúc ghi nhận** (L1, ADR-M6-001); Module 5 chỉ tổng hợp                                                                                                                      | —                | ADR-M6-001                       |
| Data BR#9                                                       | Data BR                | `audit_log` không sửa / xoá                                                         | `AuditLogDao` (M1) chỉ có `insert()`                                                                                                                                                                         | NĐ 356/2025      | —                               |
| Data BR#11                                                      | Data BR                | Check-in chỉ khi Vacant/Expected Arrival**và** Clean                             | Module 6 chỉ đưa villa về`Clean` qua UC27; chặn UC27 khi còn báo cáo mở                                                                                                                                 | —                | ADR-M6-003                       |
| Data BR#12                                                      | Data BR                | Mỗi đêm`Occupied → Dirty`                                                          | `NightAuditJob.run()` — Q-NIGHT-DIRTY                                                                                                                                                                           | —                | **ADR-M6-006**             |
| Data BR#13                                                      | Data BR                | Checkout →`Vacant` + `Dirty`                                                        | Module 5 thực hiện; Module 6 đọc kết quả, xếp MEDIUM/HIGH                                                                                                                                                   | —                | —                               |
| Data BR#14                                                      | Data BR                | OOO rút khỏi kho bán; OOS không gán hôm nay                                        | `MaintenanceImpactPolicy` (severity → impact), M2 đọc `front_desk_status`                                                                                                                                   | —                | ADR-M6-004                       |
| Data BR#15, #16                                                 | Data BR                | Expected Arrival / Departure buổi sáng                                                 | Module 2 thực hiện; Module 6 đọc để xếp HIGH và hàng "Chờ trả phòng"                                                                                                                                   | —                | ADR-M6-002                       |

---

## 3. Architecture Decision Records

> Kiến trúc nền là **ADR-001** (MVC + Service + DAO, 4 layer). Các ADR dưới đây là quyết định riêng của Module 6, không thay ADR-001.

### ADR-M6-001 — Module 6 tự động áp đơn giá resort, sinh folio_line_item tức thì; Module 5 tổng hợp hóa đơn khi checkout

| Field                | Value                                                                                 |
| -------------------- | ------------------------------------------------------------------------------------- |
| **Status**     | `Accepted (Amended 2026-10-25)` *(chuẩn hóa BR-10, Data BR #7 & review Mục 1)* |
| **Deciders**   | Review Board · `Ngô Thị Bích Thảo` (soạn thảo) · Module 5 Integration       |
| **Date**       | `2026-10-25` (sửa đổi từ bản nháp 2026-10-07)                                 |
| **Supersedes** | Quyết định hoãn tính tiền sang Module 5 ngày 2026-10-07 (D-HK)                 |

#### Bối cảnh

UC28 / UC30 / BR-10 / Data BR #7 mô tả hệ thống tự tính `số lượng × đơn giá` ngay khi housekeeper ghi nhận và tự động sinh bản ghi trong `folio_line_item`.
Yêu cầu vận hành:

1. **Housekeeper tuyệt đối không nhập giá bằng tay** (tránh gian lận hoặc sai sót). Housekeeper chỉ ghi nhận món và số lượng thực tế.
2. **Hệ thống tự động áp đơn giá resort đã cấu hình sẵn**: lấy từ `ancillary_item.unit_price` (cho minibar/amenity) và `laundry_pricing` (cho giặt ủi).
3. **Phí được sinh lập tức vào `folio_line_item`**: cập nhật nợ tức thời (`balance_due`, `total_minibar`, `total_laundry`) của phòng.
4. **Module 5 (Lễ tân / Checkout)**: Tổng hợp các dòng từ `folio_line_item` vào hóa đơn cuối cùng mà không cần quét lại dữ liệu lẻ hay tính toán lại giá.

#### Các phương án đã xem xét

| Phương án                         | Mô tả                                                                                                                                                         | Đánh giá                                                                                                                                                                          |
| :----------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| A (Cũ)                              | Housekeeper nhập giá tay                                                                                                                                      | **Bác bỏ**: Sai quy trình nghiệp vụ khách sạn cao cấp, dễ gian lận/nhầm lẫn.                                                                                       |
| B (Nháp 2026-10-07)                 | M6 chỉ ghi số lượng `Unbilled`, để M5 tự định giá khi check-out                                                                                     | **Bác bỏ**: Vi phạm quy tắc BR-10 và Data BR #7 ("cost must instantly auto-generate a Folio_Line_Item"). Khách và lễ tân không tra cứu được chi phí tức thời. |
| **C (Chuẩn - Được chọn)** | **M6 tự động tra đơn giá resort, sinh `folio_line_item` tức thì và gắn `billing_status = 'Billed'`; M5 tổng hợp hóa đơn khi checkout** | **Thỏa mãn 100%**: Đúng BR-10, bảo mật giá, tự động cập nhật số dư, M5 chỉ đọc `folio_line_item` một lần duy nhất mà không bị tính trùng lặp.      |

#### Quyết định

Chọn **Phương án C**:

- **Tự động lấy giá**: Backend Module 6 (`ConsumptionServiceImpl`) truy xuất đơn giá từ `ancillary_item.unit_price` hoặc bảng `laundry_pricing`. Nếu đơn giá `<= 0` hoặc `null`, hệ thống từ chối ghi nhận (`M6-015`) để bảo vệ doanh thu.
- **Tự động sinh `folio_line_item`**: Ngay trong transaction ghi nhận, một bản ghi `folio_line_item` mới được tạo với `source_module = 'M6'`, `charge_type = 'MINIBAR'` hoặc `'LAUNDRY'`, và số dư `folio.balance_due` được cập nhật đồng thời.
- **Trạng thái tính phí**: Gán `billing_status = 'Billed'` và lưu khóa ngoại `folio_line_item_id` vào `minibar_consumption` / `laundry_request` để đảm bảo tính bất biến (idempotency).
- **Trách nhiệm của Module 5**: Khi thực hiện thủ tục Check-out hoặc xem hóa đơn, Module 5 chỉ cần truy vấn `SELECT * FROM folio_line_item WHERE folio_id = ?` để hiển thị và thanh toán.

#### Hệ quả

**Tích cực:**

- Tuân thủ chính xác 100% tài liệu Use Case Spec (UC28, UC30, BR-07, BR-10, Data BR #7).
- Housekeeper không phải gõ tiền, hệ thống tự động hóa hoàn toàn.
- Dữ liệu tài chính minh bạch, tức thời giữa Buồng phòng và Lễ tân.
- Module 5 triển khai hóa đơn tổng cực kỳ đơn giản và an toàn, không lo rủi ro tính trùng chi phí.

**Compliance Impact:** không có. Dữ liệu số lượng không phải dữ liệu cá nhân nhạy cảm.

---

### ADR-M6-002 — Dashboard tính động từ trạng thái villa; một task mở cho mỗi villa

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

Villa trở nên bẩn từ nhiều nguồn: Night Audit (Data BR #12, Module 6), checkout (Data BR #13, Module 5), lễ tân đánh dấu thủ công (M2 UC09), xử lý xong bảo trì (AF29-1). Nếu dashboard chỉ đọc `cleaning_task`, mọi nguồn đều phải tạo task đúng lúc — thiếu một chỗ là villa bẩn "biến mất" khỏi danh sách. Ngoài ra hai housekeeper có thể bấm nhận cùng một villa.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                   | Ưu điểm                                                 | Nhược điểm                                                                      |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| A            | Mọi nguồn tạo`cleaning_task Pending`; dashboard đọc task                                                                                                           | Đúng ERD §7.8                                           | Phụ thuộc 4 module làm đúng; task trùng; villa bẩn không có task thì mất |
| **B**  | Dashboard = mọi villa`Dirty` (+ task đang mở); task được tạo **lúc nhận việc**; task `Pending` có sẵn (từ M5 / AF29-1) chỉ mang thêm loại việc | Không bao giờ sót villa bẩn; không cần job sinh task | Ưu tiên lưu trong task chỉ là ảnh chụp lúc nhận                            |

#### Quyết định

Chọn **Phương án B**.

- `HousekeepingServiceImpl.getDashboard()` đọc Q-DASH-VILLA (villa `Dirty` hoặc có task mở) và Q-DASH-SPA (sau DEP-M6-2), rồi `CleaningPriorityCalculator.classify()` xếp nhóm (bảng §6.6). Không ghi gì.
- `startTask(actor, villaId)` chạy trong **một** transaction:
  1. `InventoryLockDao.lockVilla(conn, villaId)` — `UPDLOCK, HOLDLOCK, ROWLOCK` (Q-LOCK-VILLA của M2). Mọi luồng ghi của Module 6 trên villa đều bắt đầu bằng khoá này → nhận việc, hoàn tất, báo hỏng, xử lý xong trên cùng villa chạy tuần tự.
  2. Kiểm tra dưới khoá: báo cáo mở / `Out of Order` / `Out of Service` → `M6-005`; `Departure` → `M6-007`; `Clean` và không có task mở → `M6-017`.
  3. `CleaningTaskDao.findOpenByVillaForUpdate()` → nếu `In Progress` của người khác → `M6-004` (kèm tên người đang dọn); của chính mình → trả lại (idempotent); `Pending` → CAS `Pending → In Progress`; không có → INSERT `In Progress`.
  4. `priority`, `task_type` ghi theo kết quả tính lại **dưới khoá**.
- Sau DEP-M6-2, filtered unique index `UX_cleaning_open_villa` là lưới an toàn thứ hai: nếu một module khác INSERT trực tiếp sai, lỗi `2601` → `M6-004`.
- Phòng spa (sau DEP-M6-2) không khoá dòng `treatment_room` (tránh chặn khoá của M3 ADR-M3-001); chống trùng hoàn toàn bằng `UX_cleaning_open_room`.

#### Hệ quả

**Tích cực:** villa bẩn luôn hiện; không có job sinh task; thử nghiệm đồng thời đơn giản (khoá một dòng).

**Tiêu cực / Trade-offs:** dashboard chạy truy vấn tổng hợp mỗi lần tải (≤ 200 villa — chấp nhận được, §4.1). `cleaning_task.priority` không phản ánh thay đổi sau lúc nhận (chỉ dùng cho báo cáo).

---

### ADR-M6-003 — Module 6 chỉ ghi các chuyển tiếp villa của mình, mọi lần ghi đều là compare-and-set

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

Bốn module cùng ghi bảng `villa` (ADR-M2-006). Ghi đè mù (`UPDATE villa SET front_desk_status = ?`) có thể xoá một chuyển tiếp vừa xảy ra ở module khác (ví dụ lễ tân vừa check-in thì Module 6 mở khoá bảo trì về `Vacant`).

#### Quyết định

Module 6 chỉ thực hiện các chuyển tiếp sau, **luôn** bằng `VillaDao.compareAndSetFrontDesk()` / `.compareAndSetHousekeeping()` của Module 2 (`UPDATE … WHERE villa_id = ? AND <cột> = <giá trị cũ>`), sau khi đã khoá dòng villa:

| Ai (Module 6)                                                                       | Chiều       | Từ                                  | Đến                                 | Điều kiện                                                                                                                                |
| ----------------------------------------------------------------------------------- | ------------ | ------------------------------------ | ------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| `HousekeepingServiceImpl.completeTask()` (UC27)                                   | Housekeeping | `Dirty`                            | `Clean`                             | Task`In Progress` của người gọi; checklist đủ; **không** còn báo cáo mở; front desk ∉ {Out of Order, Out of Service}    |
| `NightAuditJob` (Data BR #12)                                                     | Housekeeping | `Clean`                            | `Dirty`                             | front desk =`Occupied`                                                                                                                    |
| `MaintenanceServiceImpl.reportIssue()` / `MaintenanceLockSweeper` (UC29, BR-09) | Front desk   | `Vacant`, `Expected Arrival`     | `Out of Order` / `Out of Service` | Theo`MaintenanceLockPolicy` (§6.6)                                                                                                       |
| như trên                                                                          | Front desk   | `Out of Service`                   | `Out of Order`                      | Có báo cáo mở mức`OOO` (nâng mức)                                                                                                  |
| `MaintenanceServiceImpl.resolve()` (AF29-1)                                       | Front desk   | `Out of Order`                     | `Out of Service`                    | Còn báo cáo mở, mức cao nhất còn lại là`OOS` (hạ mức)                                                                          |
| như trên                                                                          | Front desk   | `Out of Order`, `Out of Service` | `Expected Arrival` / `Vacant`     | **Không** còn báo cáo mở; `Expected Arrival` nếu `BookingDao.hasConfirmedArrival(villa, hôm nay)`, ngược lại `Vacant` |
| như trên                                                                          | Housekeeping | `Clean`                            | `Dirty`                             | Báo cáo vừa`Resolved` (kỹ thuật viên đã làm việc trong villa)                                                                   |

- Module 6 **không** chuyển `Occupied`, `Departure` (của Module 2 / 5) và không đổi front desk khi villa có khách (L11).
- CAS trả `0` dòng: với `housekeeping_status` nghĩa là villa **đã** ở trạng thái đích (ví dụ lễ tân vừa đánh dấu sạch) → bỏ qua, ghi `alreadyClean`; với `front_desk_status` trong khi đang giữ khoá villa thì là dữ liệu bất thường → rollback, `M6-015`, log `SEVERE`. Không bao giờ ghi đè mù.

#### Hệ quả

**Tích cực:** không mất cập nhật giữa các module; test được bằng bảng chuyển tiếp (TC-UNIT-004).
**Tiêu cực:** cần hợp đồng của Module 2 (DEP-M6-7). Nếu Module 2 chưa xong, Module 6 viết tạm `VillaDaoImpl` với **đúng** câu Q-VILLA-FD-CAS / Q-HK-CAS của M2 rồi gộp lại khi Module 2 merge.

---

### ADR-M6-004 — Severity quyết định mức khoá; khoá theo mức cao nhất của báo cáo mở; khoá hoãn khi villa có khách

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

UC29 cho housekeeper chọn severity (Critical / Major / Minor); Data BR #14 lại phân biệt OOO / OOS; BR-09 yêu cầu khoá **ngay**. Một villa có thể có nhiều báo cáo mở cùng lúc (điều hoà hỏng, rồi vòi nước rò). Villa có khách thì không thể đổi sang `Out of Order` (L11).

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                               | Ưu điểm                                                     | Nhược điểm                                                                            |
| ------------ | ----------------------------------------------------------------------------------------------------- | -------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| A            | Housekeeper tự chọn`impact_level`                                                                 | Linh hoạt                                                     | UC29 không có bước này; housekeeper không phải người quyết định tồn kho bán |
| **B**  | `impact_level` suy ra từ severity; mức khoá của villa = mức cao nhất trong các báo cáo mở | Đúng UC29 + Data BR#14; nhất quán khi có nhiều báo cáo | Không có lựa chọn "không khoá" (`None`) ở v1.0                                   |

#### Quyết định

Chọn **Phương án B**.

- `MaintenanceImpactPolicy.impactOf(severity)`: `CRITICAL → OOO`, `MAJOR → OOO`, `MINOR → OOS`.
- `MaintenanceLockPolicy.decide(frontDesk, maxOpenImpact, guestCheckedIn, mode)` trả hành động (bảng §6.6.2): `LOCK_OOO`, `LOCK_OOS`, `ESCALATE_TO_OOO`, `DOWNGRADE_TO_OOS`, `UNLOCK`, `DEFER_GUEST_IN_VILLA`, `NO_CHANGE`. `mode` là enum lồng `MaintenanceLockPolicy.Mode { REPORT_OR_SWEEP, RESOLVE }`; chỉ `RESOLVE` được trả `DOWNGRADE_TO_OOS` / `UNLOCK`.
- `resolve()` đọc `villa_id` của báo cáo bằng `findById()` (không khoá), rồi khoá **villa trước, báo cáo sau** — cùng thứ tự `villa → maintenance_report` với `reportIssue()`.
- `reportIssue()` trong một transaction: khoá villa → INSERT `maintenance_report (status = 'Reported')` → tính lại `maxOpenImpact` (gồm báo cáo vừa tạo) → áp hành động bằng CAS → audit. Phản hồi gồm `lockOutcome`, `arrivalAffected` (villa có khách đến hôm nay — lễ tân phải đổi villa), `guestInVilla`.
- `MaintenanceLockSweeper` (mỗi `housekeeping.job.lockSweepMinutes`, mặc định 5 phút, và ngay sau `NightAuditJob`): mọi villa có báo cáo mở và front desk ∈ {Vacant, Expected Arrival, Out of Service}: khoá villa từng cái một trong transaction riêng, áp `MaintenanceLockPolicy`. Idempotent.
- Hoàn tất dọn phòng (UC27) bị chặn khi còn báo cáo mở → villa giữ `Dirty` → Data BR #11 chặn check-in kể cả trong khoảng giữa hai lần chạy sweeper.

#### Hệ quả

**Tích cực:** BR-09 đúng cả khi villa đang có khách; không có trạng thái "khoá" nằm ngoài bảng `villa`.
**Tiêu cực:** khoá hoãn có độ trễ tối đa 5 phút sau checkout — đã được bù bởi chặn UC27 (villa vẫn bẩn). Không có `None` (báo cáo ghi chú không khoá) — nếu Operations cần, thêm severity mới bằng ADR mới.

---

### ADR-M6-005 — Chống gửi trùng bản ghi tiêu thụ bằng `submission_id` dưới khoá `room_booking`

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

Housekeeper dùng tablet, mạng Wi-Fi resort chập chờn. Bấm "Gửi" hai lần sinh hai bản ghi → khách bị tính hai lần (Module 5 tính theo số lượng). CSRF token của Module 1 dùng cho cả phiên, không chống gửi lặp.

#### Quyết định

- Form UC28 / UC30 có trường ẩn `submissionId` (UUID sinh lúc `GET` trang).
- Service khoá dòng `room_booking` (`InventoryLockDao.lockRoomBooking()`, Q-LOCK-RB — cùng dòng M3 khoá cho credit spa) → kiểm tra `EXISTS … WHERE submission_id = ?` → có rồi thì **trả lại kết quả cũ** (HTTP 200, không ghi), chưa có thì INSERT.
- Sau POST thành công: redirect (PRG) tới trang xác nhận `?id=`; F5 không gửi lại.
- `laundry_request.submission_id` có filtered unique index (một submission = một phiếu); `minibar_consumption` có nhiều dòng / submission nên dùng index thường + khoá `room_booking`.

#### Hệ quả

**Tích cực:** không tính tiền hai lần; thứ tự khoá `room_booking` trùng với M3, M5 → không tạo vòng chờ.
**Tiêu cực:** cần cột mới (DEP-M6-1).

---

### ADR-M6-006 — Night Audit (Data BR #12) là job idempotent, chạy bằng `Clock` tiêm vào

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

Data BR #12 yêu cầu mỗi đêm mọi villa `Occupied` thành `Dirty`. `GRANDHAVEN-M2-IMP-001` giao job này cho Module 6. Ứng dụng chạy trên Tomcat của nhóm, có thể tắt qua đêm; chạy lại giữa ngày sẽ đánh bẩn villa vừa được dọn.

#### Quyết định

- `HousekeepingJobListener` (`ServletContextListener`) tạo một `ScheduledExecutorService` 1 luồng; lên lịch `NightAuditJob` lúc `housekeeping.job.nightAuditTime` (mặc định `00:00`, múi giờ `Asia/Ho_Chi_Minh`) và `MaintenanceLockSweeper` mỗi `lockSweepMinutes`.
- `NightAuditJob.run(businessDate)`:
  1. `AuditLogDao.countRecentEvents(systemId, "villa", "NIGHT_AUDIT", businessDate.atStartOfDay())` > 0 → **bỏ qua** (đã chạy đêm nay).
  2. Q-NIGHT-DIRTY: `UPDATE villa SET housekeeping_status = N'Dirty' WHERE front_desk_status = N'Occupied' AND housekeeping_status = N'Clean'` (CAS hàng loạt).
  3. INSERT `audit_log (SYSTEM, UPDATE, 'villa', {"event":"NIGHT_AUDIT","businessDate":…,"villas":n})` — cùng transaction với bước 2.
  4. Gọi `MaintenanceLockSweeper.run()`.
- Khi khởi động: nếu đêm hôm nay chưa có dòng `NIGHT_AUDIT` → chạy bù **một lần** (server tắt lúc 00:00 thì không ai dọn được qua hệ thống nên không có villa "vừa dọn" bị đánh bẩn nhầm; nếu đã chạy thì bước 1 bỏ qua).
- Mọi class job và service nhận `java.time.Clock` qua constructor — test dùng `Clock.fixed()`.

#### Hệ quả

**Tích cực:** idempotent; test không phụ thuộc giờ máy.
**Tiêu cực:** cần tài khoản `SYSTEM` (DEP-M6-6). Chưa có → job vẫn chạy bước 2 nhưng ghi `WARNING` "audit skipped: SYSTEM account missing" và **không** có chốt idempotent → chỉ bật job khi đã có `SYSTEM` (`housekeeping.job.enabled` tự `false` nếu thiếu).

---

### ADR-M6-007 — Không có dữ liệu cá nhân của khách trên màn hình buồng phòng

| Field              | Value                     |
| ------------------ | ------------------------- |
| **Status**   | `Proposed`              |
| **Deciders** | `Ngô Thị Bích Thảo` |
| **Date**     | `2026-10-07`            |

#### Bối cảnh

UC28 bước 1 "displays current guest booking info". Housekeeper thường làm việc trên tablet dùng chung, để ngoài hành lang. BR-03 cấm lễ tân / bếp / therapist thấy dữ liệu ngoài phạm vi; nguyên tắc tối thiểu hoá của NĐ 356/2025 áp dụng cho mọi vai trò.

#### Quyết định

- "Guest booking info" trên màn hình Module 6 = **số villa, loại villa, ngày nhận / trả phòng, mã `room_booking_id`**. Không có tên khách, email, số điện thoại, quốc tịch, giấy tờ, dữ liệu sức khoẻ, số khách đi cùng.
- DTO response của Module 6 không có trường nào tên chứa `guest`, `name` (ngoại trừ tên **nhân viên** `assigneeName`, `reporterName`, `resolverName`), `email`, `phone`, `health`, `allergy`, `price`, `amount`, `total`, `charge`. `TC-UNIT-017` kiểm tra bằng reflection.
- Câu SQL của Module 6 không join `guest_profile`, `health_profile`, `residence_declaration`, `consent_record`.

#### Hệ quả

**Tích cực:** Module 6 nằm ngoài phạm vi DPO sign-off; tablet bị mất không lộ dữ liệu khách.
**Tiêu cực:** Housekeeper không gọi khách theo tên khi giao đồ giặt — dùng số villa và mã phiếu `LR-xxxxxx`.

---

## 4. Non-Functional Requirements & SLA

### 4.1. Performance & Availability

| Category     | Requirement                                                      | Target SLA                                                                                          | Measurement Method                                  | Compliance Basis |
| ------------ | ---------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | --------------------------------------------------- | ---------------- |
| Latency      | `GET /housekeeping/dashboard` với 200 villa, 50 phòng spa    | p95`< 800 ms`                                                                                     | JMeter 20 người dùng đồng thời trên máy dev | UC26 "real time" |
| Latency      | `POST` nhận việc / hoàn tất / báo hỏng / ghi tiêu thụ  | p95`< 500 ms`; khoá villa chờ tối đa `housekeeping.lock.timeoutMs` = 5 000 ms → `M6-016` | JMeter + log thời gian trong Service               | —               |
| Freshness    | Thay đổi trạng thái villa hiện trên dashboard housekeeping | ≤`refreshSeconds` (60 s)                                                                         | Kiểm tra thủ công 2 trình duyệt                | L14              |
| Freshness    | Khoá hoãn (L11) có hiệu lực sau khi villa về`Vacant`     | ≤ 5 phút                                                                                          | TC-INT-007 với`Clock`                            | BR-09            |
| Availability | Theo Tomcat của nhóm (không có SLA riêng)                   | —                                                                                                  | —                                                  | —               |
| Job          | `NightAuditJob` hoàn tất                                     | `< 5 s` với 200 villa                                                                            | Log`INFO` thời lượng                           | Data BR#12       |

### 4.2. Data Integrity & Retention

| Category                     | Requirement                                                                                                                                             | Target                             | Verification Method       | Compliance Basis  |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------- | ------------------------- | ----------------- |
| Không tính trùng          | Một lần gửi = một tập bản ghi tiêu thụ                                                                                                          | 0 bản ghi trùng`submission_id` | TC-INT-006, Q-V3 (§14.1) | BR-02             |
| Không mất phí             | Mọi bản ghi tiêu thụ gắn `room_booking_id` `Checked-In` lúc ghi, `billing_status = 'Billed'` và có dòng `folio_line_item` tương ứng | 100%                               | Q-V4, Q-V5                | BR-07, BR-10      |
| Giá do hệ thống tự tính | `unit_price` / `total_charge` lấy từ bảng giá resort; bản ghi `Billed` ⇒ `folio_line_item_id` ≠ NULL và số tiền khớp dòng folio     | 100%                               | Q-V5                      | BR-10, ADR-M6-001 |
| Một task mở / villa        | Không villa nào có > 1 task`Pending`/`In Progress`                                                                                               | 0 vi phạm                         | Q-V1, TC-INT-001          | —                |
| Villa khoá đúng           | Villa có báo cáo mở và front desk ∈ {Vacant, Expected Arrival} lâu hơn 5 phút                                                                  | 0                                  | Q-V2                      | BR-09             |
| Audit                        | Mỗi thao tác ghi của Module 6 có 1 dòng`audit_log`; không sửa / xoá                                                                           | 100%                               | Q-V6                      | Data BR#9         |
| Retention                    | `cleaning_task`, `maintenance_report`, bản ghi tiêu thụ không bị xoá (không có method `delete` trong DAO)                                 | Vĩnh viễn ở v1.0                | Review §8.2              | Kế toán (USALI) |

### 4.3. Security

| Category                     | Requirement                                                                                                                                           | Target          | Verification Method     | Compliance Basis         |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ----------------------- | ------------------------ |
| Access control               | Tầng 1`AuthFilter` rule `/housekeeping/` (M1 §9.1); tầng 2 Servlet chặn `POST` theo role (§16)                                             | Least privilege | TC-E2E-002, TC-E2E-003  | ADR-001#5                |
| Data minimisation            | Không có dữ liệu cá nhân / sức khoẻ của khách trong response, JSP, log                                                                      | 0 trường      | TC-UNIT-017, TC-E2E-005 | ADR-M6-007, NĐ 356/2025 |
| Không nhận giá từ client | Housekeeper không nhập được giá; tham số giá trong request → `M6-012`; đơn giá chỉ lấy từ DB                                         | 0 tham số      | TC-UNIT-008, TC-E2E-006 | ADR-M6-001               |
| SQL Injection                | Mọi câu dùng`PreparedStatement`                                                                                                                  | 100%            | Review + TC-E2E-004     | Coding-Convention §9.1  |
| XSS                          | Mọi giá trị người dùng nhập (mô tả hỏng, ghi chú) hiện bằng`<c:out>`                                                                   | 100%            | TC-E2E-004              | Coding-Convention §9.4  |
| CSRF                         | Mọi`POST` qua `CsrfFilter` (M1)                                                                                                                  | 100%            | TC-E2E-003              | M1 ADR-M1-001            |
| IDOR                         | Hoàn tất task chỉ người đang giữ task (hoặc`MANAGER`)                                                                                       | 100%            | TC-E2E-002              | —                       |
| Logging                      | Log chỉ có id (`villaId`, `taskId`, `reportId`, `roomBookingId`), mã lỗi, `correlationId`; **không** log mô tả hỏng, ghi chú | 100%            | `grep` log (§14.2)   | Coding-Convention §8.2  |

### 4.4. Scalability & Capacity Planning

> Quy mô resort trong đề bài: dưới 100 villa, dưới 30 phòng spa, khoảng 10 housekeeper mỗi ca. Thiết kế giả định ≤ 200 villa, ≤ 50 phòng spa, ≤ 2 000 bản ghi tiêu thụ / ngày. Không cần cache: Q-DASH-VILLA chạy trên chỉ mục `IX_room_booking_villa` (M2-MIG-001) và `IX_maintenance_villa_open` (M6-MIG-001). Nếu vượt quy mô, phân trang dashboard theo loại villa trước khi thêm cache.

---

## 5. Static Modeling

### 5.1. Class Diagram (PlantUML)

> Package theo AGENTS.md §7 / Coding-Convention §3. Class có nhãn `<<M1>>`, `<<M2>>` là hợp đồng của module khác — Module 6 **gọi**, không định nghĩa lại. Class có nhãn `<<pure>>` không truy cập DB, không có trạng thái → unit test không cần mock.

```plantuml
@startuml GRANDHAVEN_M6_ClassDiagram
skinparam classAttributeIconSize 0
skinparam classFontStyle bold
skinparam backgroundColor #FAFAFA
skinparam ArrowColor #555555
skinparam ClassBorderColor #2E75B6
skinparam ClassHeaderBackgroundColor #D5E8F0

package "controller.housekeeping" {
  class HousekeepingDashboardServlet <<UC26>>
  class CompleteCleaningTaskServlet <<UC27>>
  class RecordMinibarServlet <<UC28>>
  class ReportMaintenanceServlet <<UC29>>
  class RecordLaundryServlet <<UC30>>
  class HousekeepingJobListener <<ServletContextListener>>
  class MoneyParameterGuard <<M6-012: chan gia tu client>> {
    + {static} FORBIDDEN : Set<String>
    + {static} rejectIfPresent(req : HttpServletRequest) : void
  }
  class StaffWriteGuard <<§16>> {
    + {static} requireWriter(user : SessionUser, allowed : Set<RoleName>) : void
  }
}

package "service" {
  interface HousekeepingService <<interface>> {
    + getDashboard(actor : SessionUser, filter : DashboardFilter) : DashboardResponse
    + startTask(actor : SessionUser, req : StartTaskRequest) : TaskCardResponse
    + getTaskDetail(actor : SessionUser, taskId : int) : TaskDetailResponse
    + completeTask(actor : SessionUser, req : CompleteTaskRequest) : CompleteTaskResponse
  }
  interface MaintenanceService <<interface>> {
    + getReportForm(actor : SessionUser, villaId : int) : MaintenanceFormResponse
    + reportIssue(actor : SessionUser, req : MaintenanceReportRequest) : MaintenanceTicketResponse
    + getQueue(actor : SessionUser, filter : MaintenanceQueueFilter) : List<MaintenanceTicketResponse>
    + startWork(actor : SessionUser, reportId : int) : MaintenanceTicketResponse
    + resolve(actor : SessionUser, req : ResolveMaintenanceRequest) : MaintenanceTicketResponse
  }
  interface ConsumptionService <<interface>> {
    + getMinibarPage(actor : SessionUser, villaId : int) : MinibarPageResponse
    + recordMinibar(actor : SessionUser, req : MinibarRecordRequest) : MinibarRecordResponse
    + getMinibarRecord(actor : SessionUser, submissionId : UUID) : MinibarRecordResponse
    + getLaundryPage(actor : SessionUser, villaId : int) : LaundryPageResponse
    + recordLaundry(actor : SessionUser, req : LaundryRecordRequest) : LaundryTicketResponse
    + getLaundryTickets(actor : SessionUser, filter : LaundryTicketFilter) : List<LaundryTicketResponse>
    + markLaundryDelivered(actor : SessionUser, laundryId : int) : LaundryTicketResponse
  }
}

package "service.impl" {
  class HousekeepingServiceImpl
  class MaintenanceServiceImpl
  class ConsumptionServiceImpl
  class NightAuditJob <<Data BR #12>> {
    + run() : NightAuditResult
    + runFor(businessDate : LocalDate) : NightAuditResult
  }
  class MaintenanceLockSweeper <<BR-09>> {
    + run() : int
  }
  class CleaningPriorityCalculator <<pure>> {
    + classify(row : VillaCleaningRow, me : int) : DashboardItem
    + classifySpaRoom(row : SpaRoomCleaningRow, me : int) : DashboardItem
    + taskTypeFor(row : VillaCleaningRow) : CleaningTaskType
    + {static} ORDER : Comparator<DashboardItem>
  }
  class MaintenanceImpactPolicy <<pure>> {
    + {static} impactOf(severity : MaintenanceSeverity) : ImpactLevel
  }
  class MaintenanceLockPolicy <<pure>> {
    + {static} decide(current : FrontDeskStatus, maxOpen : ImpactLevel, guestCheckedIn : boolean, mode : Mode) : LockAction
    + {static} targetOf(action : LockAction, hasArrivalToday : boolean) : FrontDeskStatus
  }
  class ConsumptionLineValidator <<pure>> {
    + normalizeMinibar(lines : List<MinibarLineRequest>, catalog : Map<String,AncillaryItem>) : List<MinibarLine>
    + normalizeLaundry(lines : List<LaundryLineRequest>) : List<LaundryLine>
  }
  class HousekeepingTx <<helper>> {
    + inTransaction(work : TxWork<T>) : T
  }
}

package "dao (Module 6 so huu)" {
  interface CleaningTaskDao
  interface MaintenanceReportDao
  interface MinibarConsumptionDao
  interface LaundryRequestDao
  interface AncillaryItemDao
  interface FolioLineItemDao <<M5 so huu; M6 goi insert / updateFolioTotals>>
  interface LaundryPricingDao
  interface SchemaCapabilityDao
}

package "dao (module khac so huu)" {
  interface InventoryLockDao <<M2>> {
    + lockVilla(conn, villaId) : LockedVilla
    + lockRoomBooking(conn, roomBookingId) : boolean
  }
  interface VillaDao <<M2>> {
    + compareAndSetFrontDesk(conn, villaId, from, to) : int
    + compareAndSetHousekeeping(conn, villaId, from, to) : int
  }
  interface BookingDao <<M2>> {
    + hasConfirmedArrival(conn, villaId, date) : boolean
  }
  interface RoomBookingDao <<M2>> {
    + findActiveStayByVilla(villaId) : VillaStay   ' DEP-M6-7 (de xuat)
    + findStayForUpdate(conn, roomBookingId) : VillaStay ' DEP-M6-7 (de xuat)
  }
  interface AuditLogDao <<M1>>
  interface AccountDao <<M1>> {
    + findIdByEmail(email) : Integer   ' DEP-M6-6
  }
}

package "model" {
  class CleaningTask {
    - taskId : int
    - villaId : Integer
    - treatmentRoomId : Integer
    - assignedAccountId : Integer
    - taskType : String
    - priority : String
    - status : String
    - assignedAt : LocalDateTime
    - completedAt : LocalDateTime
    - notes : String
  }
  class MaintenanceReport {
    - reportId : int
    - villaId : int
    - reportedByAccountId : int
    - equipmentName : String
    - issueDescription : String
    - severity : String
    - impactLevel : String
    - reportedAt : LocalDateTime
    - resolvedAt : LocalDateTime
    - resolvedByAccountId : Integer
    - resolutionNote : String
    - status : String
  }
  class MinibarConsumption {
    - consumptionId : int
    - roomBookingId : int
    - itemCode : String
    - itemName : String
    - itemCategory : String
    - quantity : int
    - unitPrice : BigDecimal
    - recordedAt : LocalDateTime
    - recordedByAccountId : int
    - submissionId : UUID
    - billingStatus : String
    - folioLineItemId : Integer
  }
  note bottom of MinibarConsumption
    unitPrice, folioLineItemId do ConsumptionServiceImpl ghi luc INSERT
    (billingStatus 'Billed'), KHONG nhan tu client (ADR-M6-001).
  end note
  class LaundryRequest {
    - laundryId : int
    - roomBookingId : int
    - itemCount : int
    - totalCharge : BigDecimal
    - serviceType : String
    - turnaround : String
    - requestedAt : LocalDateTime
    - status : String
    - recordedByAccountId : int
    - deliveredAt : LocalDateTime
    - deliveredByAccountId : Integer
    - submissionId : UUID
    - billingStatus : String
    - folioLineItemId : Integer
  }
  note bottom of LaundryRequest
    totalCharge, folioLineItemId do ConsumptionServiceImpl ghi (ADR-M6-001).
  end note
  class LaundryRequestItem {
    - laundryItemId : int
    - laundryId : int
    - garmentCategory : String
    - quantity : int
  }
  class AncillaryItem {
    - itemCode : String
    - itemName : String
    - itemCategory : String
    - unitLabel : String
    - unitPrice : BigDecimal
    - defaultParQty : Integer
    - displayOrder : int
    - active : boolean
  }
}

package "constant" {
  enum CleaningTaskStatus { PENDING\nIN_PROGRESS\nCOMPLETED }
  enum CleaningPriority { HIGH\nMEDIUM\nLOW }
  enum CleaningTaskType { DEPARTURE_CLEAN\nSTAYOVER_SERVICE\nPOST_MAINTENANCE_CLEAN\nSPA_ROOM_RESET }
  enum CleaningChecklist <<L8>>
  enum MaintenanceSeverity { CRITICAL\nMAJOR\nMINOR }
  enum ImpactLevel { OOO\nOOS\nNONE }
  enum MaintenanceStatus { REPORTED\nIN_PROGRESS\nRESOLVED }
  enum LockAction { LOCK_OOO\nLOCK_OOS\nESCALATE_TO_OOO\nDOWNGRADE_TO_OOS\nUNLOCK\nDEFER_GUEST_IN_VILLA\nNO_CHANGE }
  enum AncillaryCategory { MINIBAR\nAMENITY }
  enum LaundryStatus { PROCESSING\nDELIVERED }
  enum LaundryServiceType { WASH_AND_FOLD\nDRY_CLEANING\nEXPRESS_ECO_STEAM }
  enum LaundryTurnaround { STANDARD\nEXPRESS }
  enum GarmentCategory <<GAP-M6-06>>
  enum BillingStatus { UNBILLED\nBILLED\nWAIVED }
  enum DashboardLane { MY_TASKS\nQUEUE\nWAITING_CHECKOUT\nLOCKED }
  enum FrontDeskStatus <<M2>>
  enum HousekeepingStatus <<M2>>
  enum RoleName <<M1>>
}

package "util" {
  class HousekeepingPolicy {
    + {static} defaults() : HousekeepingPolicy
    + {static} load(props : Properties) : HousekeepingPolicy
    + refreshSeconds() : int
    + lockTimeoutMs() : int
    + lockSweepMinutes() : int
    + jobEnabled() : boolean
    + nightAuditTime() : LocalTime
    + zone() : ZoneId
    + estimateMinutes(type : CleaningTaskType) : int
    + maxMinibarLines() : int
    + maxQuantityPerLine() : int
    + maxLaundryItems() : int
  }
  class HousekeepingCapabilities <<record>> {
    + ancillaryEnabled : boolean
    + spaRoomsEnabled : boolean
    + maintenanceColumnsEnabled : boolean
  }
}

HousekeepingDashboardServlet --> HousekeepingService
CompleteCleaningTaskServlet --> HousekeepingService
RecordMinibarServlet --> ConsumptionService
RecordLaundryServlet --> ConsumptionService
ReportMaintenanceServlet --> MaintenanceService
RecordMinibarServlet ..> MoneyParameterGuard
RecordLaundryServlet ..> MoneyParameterGuard
HousekeepingJobListener --> NightAuditJob
HousekeepingJobListener --> MaintenanceLockSweeper
HousekeepingJobListener --> SchemaCapabilityDao

HousekeepingServiceImpl ..|> HousekeepingService
MaintenanceServiceImpl ..|> MaintenanceService
ConsumptionServiceImpl ..|> ConsumptionService

HousekeepingServiceImpl --> CleaningPriorityCalculator
HousekeepingServiceImpl --> CleaningTaskDao
HousekeepingServiceImpl --> MaintenanceReportDao
HousekeepingServiceImpl --> InventoryLockDao
HousekeepingServiceImpl --> VillaDao
HousekeepingServiceImpl --> AuditLogDao

MaintenanceServiceImpl --> MaintenanceImpactPolicy
MaintenanceServiceImpl --> MaintenanceLockPolicy
MaintenanceServiceImpl --> MaintenanceReportDao
MaintenanceServiceImpl --> CleaningTaskDao
MaintenanceServiceImpl --> InventoryLockDao
MaintenanceServiceImpl --> VillaDao
MaintenanceServiceImpl --> BookingDao
MaintenanceServiceImpl --> AuditLogDao

ConsumptionServiceImpl --> ConsumptionLineValidator
ConsumptionServiceImpl --> AncillaryItemDao
ConsumptionServiceImpl --> MinibarConsumptionDao
ConsumptionServiceImpl --> LaundryRequestDao
ConsumptionServiceImpl --> LaundryPricingDao
ConsumptionServiceImpl --> FolioLineItemDao
ConsumptionServiceImpl --> RoomBookingDao
ConsumptionServiceImpl --> InventoryLockDao
ConsumptionServiceImpl --> AuditLogDao

NightAuditJob --> MaintenanceLockSweeper
NightAuditJob --> AuditLogDao
MaintenanceLockSweeper --> MaintenanceReportDao
MaintenanceLockSweeper --> MaintenanceLockPolicy
MaintenanceLockSweeper --> VillaDao
MaintenanceLockSweeper --> InventoryLockDao

note "Module 6 tu tra gia va ghi folio_line_item (source_module M6) trong cung transaction;\nModule 5 chi doc folio_line_item de tong hop checkout — ADR-M6-001 Amended" as N1
FolioLineItemDao .. N1
@enduml
```

**Quy tắc phụ thuộc (kiểm bằng `TC-UNIT-017` — quét import):**

- `controller.housekeeping.*` không import `java.sql.*`, `com.grandhaven.dao.*`, `com.grandhaven.model.*`.
- `service.impl.*` của Module 6 không import `jakarta.servlet.*`, `PaymentDao`, `HealthProfileDao`, `GuestProfileDao`. **Ngoại lệ có chủ đích (ADR-M6-001):** chỉ `ConsumptionServiceImpl` được dùng `FolioLineItemDao` (`insert`, `updateFolioTotals`) và `LaundryPricingDao`; các service khác của Module 6 không import `FolioLineItemDao`.
- Field `BigDecimal` chỉ được có ở `MinibarConsumption`, `LaundryRequest`, `AncillaryItem`, `ConsumptionServiceImpl` và các DTO phản hồi UC28 / UC30 (đơn giá, thành tiền để hiển thị); `controller.housekeeping`, `HousekeepingServiceImpl`, `MaintenanceServiceImpl` và các Request DTO không có.

### 5.2. Data Structure — SQL Server DDL

> EDS mẫu dùng Prisma; dự án dùng SQL Server + JDBC nên mục này dùng DDL thật của `resort.sql`. Tên bảng / cột **giữ nguyên snake_case** (AGENTS.md §3.3).

#### 5.2.1. Bảng Module 6 sở hữu (hiện trạng `resort.sql`, không sửa)

```sql
CREATE TABLE cleaning_task (
    task_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_id INT NOT NULL,                        -- L6: phong spa can DEP-M6-2
    assigned_account_id INT NULL,                 -- housekeeper nhan viec
    task_type NVARCHAR(100) NOT NULL,             -- CleaningTaskType.toDbValue()
    priority NVARCHAR(20) NOT NULL,               -- CK: High | Medium | Low (anh chup luc nhan viec, ADR-M6-002)
    status NVARCHAR(50) NOT NULL,                 -- KHONG co CHECK — dung Pending | In Progress | Completed (DEP-M6-2)
    assigned_at DATETIME2 NULL,
    completed_at DATETIME2 NULL,
    notes NVARCHAR(MAX) NULL,                     -- JSON checklist (L8)
    CONSTRAINT CK_cleaning_priority CHECK (priority IN (N'High', N'Medium', N'Low')),
    CONSTRAINT FK_cleaning_villa FOREIGN KEY (villa_id) REFERENCES villa(villa_id),
    CONSTRAINT FK_cleaning_account FOREIGN KEY (assigned_account_id) REFERENCES account(account_id)
);

CREATE TABLE minibar_consumption (
    consumption_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    item_name NVARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,            -- L17: Module 6 KHONG co gia → DEP-M6-1 cho NULL
    recorded_at DATETIME2 NOT NULL CONSTRAINT DF_minibar_recorded DEFAULT SYSDATETIME(),
    CONSTRAINT CK_minibar_quantity CHECK (quantity > 0),
    CONSTRAINT CK_minibar_price CHECK (unit_price >= 0),
    CONSTRAINT FK_minibar_room_booking FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);

CREATE TABLE maintenance_report (
    report_id INT IDENTITY(1,1) PRIMARY KEY,
    villa_id INT NOT NULL,
    reported_by_account_id INT NOT NULL,
    issue_description NVARCHAR(MAX) NOT NULL,     -- truoc DEP-M6-3: "[<thiet bi>] <mo ta>"
    severity NVARCHAR(50) NOT NULL,               -- Critical | Major | Minor (UC29) — chua co CHECK
    impact_level NVARCHAR(30) NOT NULL,           -- OOO | OOS (ADR-M6-004); None khong dung o v1.0
    reported_at DATETIME2 NOT NULL CONSTRAINT DF_maintenance_reported DEFAULT SYSDATETIME(),
    resolved_at DATETIME2 NULL,
    status NVARCHAR(50) NOT NULL,                 -- Reported | In Progress | Resolved (ERD §7.8) — chua co CHECK
    CONSTRAINT CK_maintenance_impact CHECK (impact_level IN (N'OOO', N'OOS', N'None')),
    CONSTRAINT FK_maintenance_villa FOREIGN KEY (villa_id) REFERENCES villa(villa_id),
    CONSTRAINT FK_maintenance_reporter FOREIGN KEY (reported_by_account_id) REFERENCES account(account_id)
);

CREATE TABLE laundry_request (
    laundry_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,
    item_count INT NOT NULL,                      -- = SUM(laundry_request_item.quantity) sau DEP-M6-1
    total_charge DECIMAL(18,2) NOT NULL,          -- L17: Module 6 KHONG tinh → DEP-M6-1 cho NULL
    requested_at DATETIME2 NOT NULL CONSTRAINT DF_laundry_requested DEFAULT SYSDATETIME(),
    status NVARCHAR(50) NOT NULL,                 -- Processing | Delivered (L18) — chua co CHECK
    CONSTRAINT CK_laundry_item_count CHECK (item_count > 0),
    CONSTRAINT CK_laundry_charge CHECK (total_charge >= 0),
    CONSTRAINT FK_laundry_room_booking FOREIGN KEY (room_booking_id) REFERENCES room_booking(room_booking_id)
);
```

**Bất biến (invariant) Module 6 phải giữ — kiểm bằng §14.1:**

| #  | Invariant                                                                                                                                                                                      | Cơ chế                                                                                                                          |
| -- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| I1 | Mỗi villa có tối đa 1`cleaning_task` ở `Pending` / `In Progress`                                                                                                                    | Khoá dòng villa (ADR-M6-002) +`UX_cleaning_open_villa` (DEP-M6-2)                                                             |
| I2 | `cleaning_task.status = 'Completed'` ⇔ `completed_at IS NOT NULL`; `In Progress` ⇒ `assigned_account_id IS NOT NULL`                                                                 | Câu Q-TASK-COMPLETE, Q-TASK-CLAIM                                                                                                |
| I3 | Villa có báo cáo mở và front desk ∈ {Vacant, Expected Arrival} không quá`lockSweepMinutes`                                                                                           | `reportIssue()` + `MaintenanceLockSweeper`                                                                                    |
| I4 | Không villa nào chuyển`Dirty → Clean` bởi Module 6 khi còn báo cáo mở                                                                                                               | `completeTask()` kiểm tra dưới khoá villa                                                                                   |
| I5 | Bản ghi tiêu thụ do Module 6 tạo: `billing_status = 'Billed'`, `unit_price` / `total_charge` lấy từ bảng giá resort (không nhận từ client) và `folio_line_item_id` ≠ NULL | `INSERT folio_line_item` cùng transaction; CHECK `CK_minibar_billed_has_price`, `CK_laundry_billed_has_price` (ADR-M6-001) |
| I6 | Mọi bản ghi tiêu thụ gắn`room_booking` đang `Checked-In` lúc ghi, folio (nếu có) `Open`                                                                                         | Kiểm tra dưới khoá`room_booking` (ADR-M6-005)                                                                               |
| I7 | `maintenance_report.status = 'Resolved'` ⇔ `resolved_at IS NOT NULL`                                                                                                                      | Q-MAINT-RESOLVE; CHECK ở DEP-M6-3                                                                                                |
| I8 | Module 6 không bao giờ xoá dòng của bảng nào                                                                                                                                            | DAO không có`delete()`                                                                                                        |

#### 5.2.2. Cột của module khác mà Module 6 dùng

| Bảng (chủ sở hữu)                                                                | Cột đọc                                                                                                           | Cột ghi                                                                                                                                             | Ghi chú                                                                                  |
| ------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| `villa` (M1 tạo; M2 sở hữu front desk)                                          | `villa_id`, `villa_number`, `villa_category_id`, `front_desk_status`, `housekeeping_status`                | `housekeeping_status` (UC27, Night Audit, AF29-1); `front_desk_status` **chỉ** OOO/OOS ↔ Vacant/Expected Arrival (UC29, AF29-1, sweeper) | ADR-M6-003; luôn CAS qua`VillaDao` (M2)                                                |
| `villa_category` (M1)                                                              | `villa_category_id`, `category_name`                                                                             | —                                                                                                                                                   | Lọc AF26-1                                                                               |
| `room_booking` (M2)                                                                | `room_booking_id`, `villa_id`, `status`, `check_out_actual`, `booking_id`                                  | —                                                                                                                                                   | Khoá`UPDLOCK` qua `InventoryLockDao.lockRoomBooking()` (ADR-M6-005)                  |
| `booking` (M2)                                                                     | `booking_id`, `booking_status`, `check_in_date`, `check_out_date`                                            | —                                                                                                                                                   | Khách đến hôm nay (HIGH); ngày trả phòng trên màn hình                          |
| `folio` (M5)                                                                       | `folio_id`, `folio_status` theo `room_booking_id`                                                              | `balance_due`, `total_minibar`, `total_laundry` (chỉ cộng dồn, qua `FolioLineItemDao.updateFolioTotals`)                                  | L15, ADR-M6-001; cùng transaction và khoá `room_booking` (ADR-M6-005)                |
| `folio_line_item` (M5 sở hữu bảng)                                              | —                                                                                                                   | `INSERT` dòng `source_module = 'M6'`, `charge_type` = `Minibar Consumption` / `Laundry Service`                                           | ADR-M6-001. Không UPDATE / DELETE dòng folio; Module 5 đọc để tổng hợp hoá đơn |
| `payment` (M5)                                                                     | —                                                                                                                   | —                                                                                                                                                   | **Cấm** đọc / ghi                                                                |
| `account` (M1)                                                                     | `account_id`, `full_name` (của **nhân viên**: người nhận việc, người báo hỏng, người xử lý) | —                                                                                                                                                   | ADR-M6-007                                                                                |
| `treatment_room` (M1)                                                              | `treatment_room_id`, `room_name`, `room_type`, `status`                                                      | —                                                                                                                                                   | Sau DEP-M6-2. Không ghi`status` (L6)                                                   |
| `spa_session` (M3)                                                                 | `treatment_room_id`, `start_time`, `end_time`, `session_status`                                              | —                                                                                                                                                   | Sau DEP-M6-2; không đọc`notes`, `room_booking_id`                                  |
| `audit_log` (shared)                                                               | `details` (đếm `NIGHT_AUDIT`)                                                                                  | `account_id`, `action`, `entity_affected`, `details`                                                                                         | **Chỉ INSERT** (Data BR #9)                                                        |
| `guest_profile`, `health_profile`, `residence_declaration`, `consent_record` | —                                                                                                                   | —                                                                                                                                                   | **Cấm** (ADR-M6-007)                                                               |

#### 5.2.3. Câu SQL lõi (DAO dùng nguyên văn, chỉ thay `?`)

> Câu đánh dấu **[MIG]** chỉ chạy sau M6-MIG-001. Câu đánh dấu **[M2]** là câu của Module 2 — Module 6 gọi qua DAO của Module 2, ghi lại ở đây để test integration đối chiếu.

```sql
-- ===== UC26 Dashboard (CleaningTaskDao) =====

-- Q-DASH-VILLA (CleaningTaskDao.findDashboardVillas): villa ban + co task mo; tham so 1 = hom nay
SELECT v.villa_id, v.villa_number, vc.villa_category_id, vc.category_name,
       v.front_desk_status, v.housekeeping_status,
       CASE WHEN v.front_desk_status = N'Expected Arrival'
              OR EXISTS (SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
                         WHERE rb.villa_id = v.villa_id AND rb.status = N'Reserved'
                           AND b.booking_status = N'Confirmed' AND b.check_in_date = ?)
            THEN 1 ELSE 0 END AS has_arrival_today,
       lco.last_check_out_at,
       ot.task_id, ot.status AS task_status, ot.task_type, ot.assigned_account_id, ot.assigned_at,
       asg.full_name AS assignee_name,
       om.open_report_id, om.open_report_count, om.max_impact_rank
FROM   villa v
JOIN   villa_category vc ON vc.villa_category_id = v.villa_category_id
OUTER APPLY (SELECT MAX(rb.check_out_actual) AS last_check_out_at
             FROM room_booking rb WHERE rb.villa_id = v.villa_id AND rb.status = N'Checked-Out') lco
OUTER APPLY (SELECT TOP 1 ct.task_id, ct.status, ct.task_type, ct.assigned_account_id, ct.assigned_at
             FROM cleaning_task ct
             WHERE ct.villa_id = v.villa_id AND ct.status IN (N'Pending', N'In Progress')
             ORDER BY ct.task_id) ot
LEFT JOIN account asg ON asg.account_id = ot.assigned_account_id
OUTER APPLY (SELECT MIN(mr.report_id) AS open_report_id, COUNT(*) AS open_report_count,
                    MAX(CASE mr.impact_level WHEN N'OOO' THEN 2 WHEN N'OOS' THEN 1 ELSE 0 END) AS max_impact_rank
             FROM maintenance_report mr
             WHERE mr.villa_id = v.villa_id AND mr.status <> N'Resolved') om
WHERE  v.housekeeping_status = N'Dirty' OR ot.task_id IS NOT NULL
ORDER BY v.villa_number;

-- Q-DASH-ONE (CleaningTaskDao.findDashboardVilla): giong Q-DASH-VILLA nhung "WHERE v.villa_id = ?" thay dieu kien Dirty;
--   dung trong transaction (sau Q-LOCK-VILLA) de tinh lai uu tien duoi khoa, va cho form bao hong / minibar

-- Q-DASH-SPA [MIG] (CleaningTaskDao.findDashboardSpaRooms): phong spa co phien da ket thuc sau lan don gan nhat
-- tham so: 1 = dau ngay hom nay, 2 = now, 3 = now, 4 = cuoi ngay hom nay
SELECT tr.treatment_room_id, tr.room_name, tr.room_type,
       last_end.last_session_end, nxt.next_session_start,
       ot.task_id, ot.status AS task_status, ot.assigned_account_id, asg.full_name AS assignee_name
FROM   treatment_room tr
OUTER APPLY (SELECT MAX(ss.end_time) AS last_session_end
             FROM spa_session ss
             WHERE ss.treatment_room_id = tr.treatment_room_id
               AND ss.session_status IN (N'Completed', N'No-Show')
               AND ss.end_time >= ? AND ss.end_time <= ?) last_end
OUTER APPLY (SELECT MIN(ss.start_time) AS next_session_start
             FROM spa_session ss
             WHERE ss.treatment_room_id = tr.treatment_room_id
               AND ss.session_status = N'Scheduled' AND ss.start_time > ? AND ss.start_time < ?) nxt
OUTER APPLY (SELECT MAX(ct.completed_at) AS last_cleaned_at
             FROM cleaning_task ct
             WHERE ct.treatment_room_id = tr.treatment_room_id AND ct.status = N'Completed') lc
OUTER APPLY (SELECT TOP 1 ct.task_id, ct.status, ct.assigned_account_id
             FROM cleaning_task ct
             WHERE ct.treatment_room_id = tr.treatment_room_id AND ct.status IN (N'Pending', N'In Progress')) ot
LEFT JOIN account asg ON asg.account_id = ot.assigned_account_id
WHERE  tr.status <> N'Maintenance'
  AND  (ot.task_id IS NOT NULL
        OR (last_end.last_session_end IS NOT NULL
            AND (lc.last_cleaned_at IS NULL OR lc.last_cleaned_at < last_end.last_session_end)))
ORDER BY nxt.next_session_start, tr.room_name;

-- Q-MY-TASKS (CleaningTaskDao.findMyOpenTasks): the "Viec cua toi"
SELECT ct.task_id, ct.villa_id, v.villa_number, ct.treatment_room_id, ct.task_type, ct.priority, ct.status, ct.assigned_at
FROM   cleaning_task ct LEFT JOIN villa v ON v.villa_id = ct.villa_id
WHERE  ct.assigned_account_id = ? AND ct.status = N'In Progress'
ORDER BY ct.assigned_at;

-- ===== UC26 buoc 5 nhan viec =====

-- Q-LOCK-VILLA [M2] (InventoryLockDao.lockVilla)
SELECT villa_id, villa_category_id, villa_number, front_desk_status, housekeeping_status
FROM   villa WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE villa_id = ?;

-- Q-OPEN-TASK-LOCK (CleaningTaskDao.findOpenByVillaForUpdate)
SELECT ct.task_id, ct.villa_id, ct.treatment_room_id, ct.assigned_account_id, ct.task_type, ct.priority,
       ct.status, ct.assigned_at, ct.completed_at, ct.notes, a.full_name AS assignee_name
FROM   cleaning_task ct WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
LEFT JOIN account a ON a.account_id = ct.assigned_account_id
WHERE  ct.villa_id = ? AND ct.status IN (N'Pending', N'In Progress');

-- Q-TASK-CLAIM (CleaningTaskDao.claimPending): CAS Pending -> In Progress
UPDATE cleaning_task
SET    status = N'In Progress', assigned_account_id = ?, assigned_at = ?, priority = ?
WHERE  task_id = ? AND status = N'Pending';

-- Q-TASK-INS (CleaningTaskDao.insertInProgress) — RETURN_GENERATED_KEYS
INSERT INTO cleaning_task (villa_id, assigned_account_id, task_type, priority, status, assigned_at, completed_at, notes)
VALUES (?, ?, ?, ?, N'In Progress', ?, NULL, NULL);

-- Q-TASK-INS-ROOM [MIG] (CleaningTaskDao.insertInProgressForRoom): giong tren, villa_id = NULL, treatment_room_id = ?;
--   vi pham UX_cleaning_open_room (loi 2601/2627) → M6-004

-- Q-TASK-PENDING-IF-ABSENT (CleaningTaskDao.insertPendingIfAbsent): dung cho AF29-1 va Module 5 (DEP-M6-8);
--   goi SAU Q-LOCK-VILLA cua nguoi goi
INSERT INTO cleaning_task (villa_id, assigned_account_id, task_type, priority, status, assigned_at, completed_at, notes)
SELECT ?, NULL, ?, ?, N'Pending', NULL, NULL, NULL
WHERE  NOT EXISTS (SELECT 1 FROM cleaning_task
                   WHERE villa_id = ? AND status IN (N'Pending', N'In Progress'));

-- ===== UC27 hoan tat =====

-- Q-TASK-BY-ID (CleaningTaskDao.findById) / Q-TASK-BY-ID-LOCK (findByIdForUpdate: them WITH (UPDLOCK, HOLDLOCK, ROWLOCK))
SELECT ct.task_id, ct.villa_id, ct.treatment_room_id, ct.assigned_account_id, ct.task_type, ct.priority,
       ct.status, ct.assigned_at, ct.completed_at, ct.notes, a.full_name AS assignee_name
FROM   cleaning_task ct LEFT JOIN account a ON a.account_id = ct.assigned_account_id
WHERE  ct.task_id = ?;

-- Q-TASK-COMPLETE (CleaningTaskDao.complete): CAS In Progress -> Completed, dung nguoi giu viec
UPDATE cleaning_task
SET    status = N'Completed', completed_at = ?, notes = ?
WHERE  task_id = ? AND status = N'In Progress' AND assigned_account_id = ?;

-- Q-HK-CAS [M2] (VillaDao.compareAndSetHousekeeping)
UPDATE villa SET housekeeping_status = ? WHERE villa_id = ? AND housekeeping_status = ?;

-- Q-OPEN-MAINT [M2 dung chung] (MaintenanceReportDao.countOpenByVilla)
SELECT COUNT(*) AS open_count FROM maintenance_report WHERE villa_id = ? AND status <> N'Resolved';

-- ===== UC29 bao hong =====

-- Q-MAINT-INS (MaintenanceReportDao.insert) — RETURN_GENERATED_KEYS. Ban truoc DEP-M6-3 bo cot equipment_name.
INSERT INTO maintenance_report (villa_id, reported_by_account_id, equipment_name, issue_description,
       severity, impact_level, reported_at, resolved_at, status)
VALUES (?, ?, ?, ?, ?, ?, ?, NULL, N'Reported');

-- Q-MAINT-MAX (MaintenanceReportDao.maxOpenImpact): 2 = OOO, 1 = OOS, NULL = khong co bao cao mo
SELECT MAX(CASE impact_level WHEN N'OOO' THEN 2 WHEN N'OOS' THEN 1 ELSE 0 END) AS max_impact_rank
FROM   maintenance_report WHERE villa_id = ? AND status <> N'Resolved';

-- Q-VILLA-FD-CAS [M2] (VillaDao.compareAndSetFrontDesk)
UPDATE villa SET front_desk_status = ? WHERE villa_id = ? AND front_desk_status = ?;

-- Q-ARRIVAL-TODAY [M2] (BookingDao.hasConfirmedArrival)
SELECT CASE WHEN EXISTS (SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
                         WHERE rb.villa_id = ? AND b.booking_status = N'Confirmed' AND b.check_in_date = ?)
            THEN 1 ELSE 0 END AS has_arrival;

-- Q-GUEST-IN (MaintenanceReportDao.hasCheckedInStay): villa co khach dang o (L11)
SELECT CASE WHEN EXISTS (SELECT 1 FROM room_booking WHERE villa_id = ? AND status = N'Checked-In')
            THEN 1 ELSE 0 END AS guest_in;

-- Q-MAINT-QUEUE (MaintenanceReportDao.findQueue): bao cao mo; tham so = co hien Resolved 7 ngay qua hay khong (0/1), moc thoi gian
SELECT mr.report_id, mr.villa_id, v.villa_number, mr.equipment_name, mr.issue_description, mr.severity,
       mr.impact_level, mr.status, mr.reported_at, mr.resolved_at,
       rep.full_name AS reporter_name, res.full_name AS resolver_name,
       v.front_desk_status
FROM   maintenance_report mr
JOIN   villa v ON v.villa_id = mr.villa_id
JOIN   account rep ON rep.account_id = mr.reported_by_account_id
LEFT JOIN account res ON res.account_id = mr.resolved_by_account_id
WHERE  mr.status <> N'Resolved' OR (? = 1 AND mr.resolved_at >= ?)
ORDER BY CASE mr.severity WHEN N'Critical' THEN 0 WHEN N'Major' THEN 1 ELSE 2 END, mr.reported_at;
--   Ban truoc DEP-M6-3: bo mr.equipment_name, res.* (resolved_by_account_id chua co)

-- Q-MAINT-LOCK (MaintenanceReportDao.findByIdForUpdate)
SELECT report_id, villa_id, reported_by_account_id, equipment_name, issue_description, severity,
       impact_level, reported_at, resolved_at, status
FROM   maintenance_report WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE report_id = ?;

-- Q-MAINT-START (MaintenanceReportDao.compareAndSetStatus): Reported -> In Progress
UPDATE maintenance_report SET status = N'In Progress' WHERE report_id = ? AND status = N'Reported';

-- Q-MAINT-RESOLVE (MaintenanceReportDao.resolve): Reported | In Progress -> Resolved
UPDATE maintenance_report
SET    status = N'Resolved', resolved_at = ?, resolved_by_account_id = ?, resolution_note = ?
WHERE  report_id = ? AND status IN (N'Reported', N'In Progress');
--   Ban truoc DEP-M6-3: chi SET status, resolved_at

-- Q-SWEEP (MaintenanceReportDao.findVillasNeedingLock): villa con bao cao mo nhung chua khoa dung muc
SELECT v.villa_id
FROM   villa v
WHERE  v.front_desk_status IN (N'Vacant', N'Expected Arrival', N'Out of Service')
  AND  EXISTS (SELECT 1 FROM maintenance_report mr
               WHERE mr.villa_id = v.villa_id AND mr.status <> N'Resolved'
                 AND (v.front_desk_status <> N'Out of Service' OR mr.impact_level = N'OOO'));

-- ===== UC28 / UC30 ghi so luong =====

-- Q-STAY-BY-VILLA (RoomBookingDao.findActiveStayByVilla — DEP-M6-7, de xuat cho Module 2): KHONG co ten khach (ADR-M6-007)
SELECT TOP 1 rb.room_booking_id, rb.villa_id, v.villa_number, b.check_in_date, b.check_out_date, f.folio_status
FROM   room_booking rb
JOIN   booking b ON b.booking_id = rb.booking_id
JOIN   villa v ON v.villa_id = rb.villa_id
LEFT JOIN folio f ON f.room_booking_id = rb.room_booking_id
WHERE  rb.villa_id = ? AND rb.status = N'Checked-In'
ORDER BY rb.room_booking_id DESC;

-- Q-LOCK-RB [M2] (InventoryLockDao.lockRoomBooking)
SELECT room_booking_id FROM room_booking WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE room_booking_id = ?;

-- Q-STAY-RECHECK (RoomBookingDao.findStayForUpdate — DEP-M6-7): goi SAU Q-LOCK-RB
SELECT rb.room_booking_id, rb.villa_id, v.villa_number, rb.status, b.check_in_date, b.check_out_date, f.folio_status
FROM   room_booking rb
JOIN   booking b ON b.booking_id = rb.booking_id
JOIN   villa v ON v.villa_id = rb.villa_id
LEFT JOIN folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK) ON f.room_booking_id = rb.room_booking_id
WHERE  rb.room_booking_id = ?;

-- Q-ITEMS [MIG] (AncillaryItemDao.findActive / findByCodes) — doc ca unit_price (ADR-M6-001): don gia chi de Service tinh tien va hien thi, KHONG nhan tu client
SELECT item_code, item_name, item_category, unit_label, default_par_qty, display_order, is_active, unit_price
FROM   ancillary_item WHERE is_active = 1
ORDER BY item_category, display_order, item_name;

-- Q-MB-SUB [MIG] (MinibarConsumptionDao.findBySubmission): goi SAU Q-LOCK-RB
SELECT consumption_id, room_booking_id, item_code, item_name, item_category, quantity, unit_price, recorded_at,
       recorded_by_account_id, submission_id, billing_status, folio_line_item_id
FROM   minibar_consumption WHERE submission_id = ?;

-- Q-MB-INS [MIG] (MinibarConsumptionDao.insertQuantities) — addBatch, 1 dong / mat hang.
--   unit_price = don gia resort Service da tra; folio_line_item_id = dong folio vua INSERT (Q-FLI-INS); billing_status = N'Billed'
INSERT INTO minibar_consumption (room_booking_id, item_code, item_name, item_category, quantity, unit_price, recorded_at,
       recorded_by_account_id, submission_id, billing_status, folio_line_item_id)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- Q-LR-SUB [MIG] (LaundryRequestDao.findBySubmission)
SELECT laundry_id, room_booking_id, item_count, total_charge, service_type, turnaround, requested_at, status,
       recorded_by_account_id, delivered_at, delivered_by_account_id, submission_id, billing_status, folio_line_item_id
FROM   laundry_request WHERE submission_id = ?;

-- Q-LR-INS [MIG] (LaundryRequestDao.insertQuantities — phan dau) — RETURN_GENERATED_KEYS.
--   total_charge = tong tien Service tinh tu laundry_pricing; billing_status = N'Billed'; folio_line_item_id = dong folio vua INSERT
INSERT INTO laundry_request (room_booking_id, item_count, total_charge, service_type, turnaround, requested_at, status,
       recorded_by_account_id, submission_id, billing_status, folio_line_item_id)
VALUES (?, ?, ?, ?, ?, ?, N'Processing', ?, ?, ?, ?);

-- Q-LRI-INS [MIG] (LaundryRequestDao.insertQuantities — phan sau) — addBatch
INSERT INTO laundry_request_item (laundry_id, garment_category, quantity) VALUES (?, ?, ?);

-- Q-LR-TICKETS [MIG] (LaundryRequestDao.findTickets): tham so villa (NULL = tat ca) va trang thai (NULL = tat ca)
SELECT lr.laundry_id, lr.room_booking_id, v.villa_number, lr.item_count, lr.service_type, lr.turnaround,
       lr.status, lr.requested_at, lr.delivered_at, rec.full_name AS recorder_name, dlv.full_name AS deliverer_name
FROM   laundry_request lr
JOIN   room_booking rb ON rb.room_booking_id = lr.room_booking_id
JOIN   villa v ON v.villa_id = rb.villa_id
JOIN   account rec ON rec.account_id = lr.recorded_by_account_id
LEFT JOIN account dlv ON dlv.account_id = lr.delivered_by_account_id
WHERE  (? IS NULL OR rb.villa_id = ?) AND (? IS NULL OR lr.status = ?)
ORDER BY CASE lr.status WHEN N'Processing' THEN 0 ELSE 1 END, lr.requested_at;

-- Q-LRI-BY-ID [MIG] (LaundryRequestDao.findItems)
SELECT garment_category, quantity FROM laundry_request_item WHERE laundry_id = ? ORDER BY garment_category;

-- Q-LR-DELIVER [MIG] (LaundryRequestDao.markDelivered): CAS Processing -> Delivered
UPDATE laundry_request
SET    status = N'Delivered', delivered_at = ?, delivered_by_account_id = ?
WHERE  laundry_id = ? AND status = N'Processing';

-- ===== Job (Data BR #12) =====

-- Q-NIGHT-DIRTY (VillaDao — de xuat them cho Module 2: markOccupiedDirty; hoac CleaningTaskDao neu M2 khong nhan)
UPDATE villa SET housekeeping_status = N'Dirty'
WHERE  front_desk_status = N'Occupied' AND housekeeping_status = N'Clean';

-- Q-SYSTEM-ID (AccountDao.findIdByEmail — DEP-M6-6)
SELECT account_id FROM account WHERE email = ?;

-- Q-AUDIT-INS [M1] (AuditLogDao.insert) · Q-AUDIT-RECENT [M1] (AuditLogDao.countRecentEvents) — dung nguyen van M1 §5.2.3

-- ===== Ghi tien vao folio (Module 6 goi trong cung transaction UC28 / UC30 — ADR-M6-001 Amended) =====

-- Q-PRICE-LR [MIG] (LaundryPricingDao.getUnitPrice): bieu gia giat ui theo dich vu + toc do
SELECT unit_price FROM laundry_pricing WHERE service_type = ? AND turnaround = ?;

-- Q-FLI-INS [M5] (FolioLineItemDao.insert) — RETURN_GENERATED_KEYS; source_module = N'M6'
INSERT INTO folio_line_item (folio_id, charge_type, description, amount, charge_date, source_module)
VALUES (?, ?, ?, ?, ?, ?);

-- Q-FOLIO-TOTALS [M5] (FolioLineItemDao.updateFolioTotals) — cong don; chi them cot minibar / laundry khi delta > 0
UPDATE folio SET balance_due = COALESCE(balance_due, 0) + ?          -- tong delta
               , total_minibar = COALESCE(total_minibar, 0) + ?      -- UC28 (neu minibarDelta > 0)
               , total_laundry = COALESCE(total_laundry, 0) + ?      -- UC30 (neu laundryDelta > 0)
WHERE  folio_id = ?;

-- Q-M5-READ [M5]: Module 5 (UC21 / UC22) chi doc dong folio, khong quet minibar_consumption / laundry_request, khong tinh lai gia
SELECT line_item_id, charge_type, description, amount, charge_date, source_module
FROM   folio_line_item WHERE folio_id = ? ORDER BY charge_date;
```

> **Thứ tự khoá** (chống deadlock với Module 2, 3, 5): Module 6 chỉ khoá **một** trong hai loại dòng cha trong một transaction — `villa` (UC26, UC27, UC29, sweeper) **hoặc** `room_booking` (UC28, UC30). Module 2/5 khoá `booking` → `villa`; Module 3 khoá `room_booking` cho credit. Không có transaction nào của Module 6 khoá cả `villa` lẫn `room_booking`, nên không tạo vòng chờ. `folio` (khoá kèm trong Q-STAY-RECHECK) luôn được khoá **sau** `room_booking` — cùng thứ tự với Module 5 khi chốt hoá đơn.

#### 5.2.4. Migration đề xuất M6-MIG-001 (**CHƯA áp dụng** — D7, cần chủ `resort.sql` duyệt)

> Chạy bằng `sqlcmd -S <server> -d TheGrandHaven -b -i M6-MIG-001.sql` **chỉ** sau khi chủ `resort.sql` duyệt; mặc định chỉ chạy trên `TheGrandHaven_Test`. Script tự dừng (`THROW`) nếu dữ liệu hiện có không thoả điều kiện. Các `ALTER COLUMN` phải bỏ rồi tạo lại CHECK / FK trên cột đó vì SQL Server không cho đổi `NULL`-ability của cột đang bị CHECK hoặc FOREIGN KEY tham chiếu.

```sql
/* =====================================================================
   M6-MIG-001 — Module 6 Housekeeping (PROPOSED, chua ap dung)
   Nguon: GRANDHAVEN-M6-IMP-001 §0.4 DEP-M6-1, DEP-M6-2, DEP-M6-3
   ===================================================================== */
SET XACT_ABORT ON;
SET NOCOUNT ON;
BEGIN TRANSACTION;
GO

/* ---------- Kiem tra truoc (pre-check) ---------- */
IF EXISTS (SELECT 1 FROM dbo.minibar_consumption)
    THROW 51601, N'M6-MIG-001: minibar_consumption da co du lieu — phai quyet dinh billing_status cho ban ghi cu truoc', 1;
IF EXISTS (SELECT 1 FROM dbo.laundry_request)
    THROW 51602, N'M6-MIG-001: laundry_request da co du lieu — phai quyet dinh billing_status / service_type cho ban ghi cu truoc', 1;
IF EXISTS (SELECT 1 FROM dbo.cleaning_task WHERE status NOT IN (N'Pending', N'In Progress', N'Completed'))
    THROW 51603, N'M6-MIG-001: cleaning_task.status co gia tri ngoai Pending/In Progress/Completed', 1;
IF EXISTS (SELECT villa_id FROM dbo.cleaning_task WHERE status IN (N'Pending', N'In Progress')
           GROUP BY villa_id HAVING COUNT(*) > 1)
    THROW 51604, N'M6-MIG-001: co villa co nhieu hon 1 cleaning_task mo', 1;
IF EXISTS (SELECT 1 FROM dbo.maintenance_report
           WHERE status NOT IN (N'Reported', N'In Progress', N'Resolved')
              OR severity NOT IN (N'Critical', N'Major', N'Minor')
              OR (status = N'Resolved' AND resolved_at IS NULL)
              OR (status <> N'Resolved' AND resolved_at IS NOT NULL))
    THROW 51605, N'M6-MIG-001: maintenance_report co status / severity / resolved_at khong hop le', 1;
GO

/* ---------- Phan A (DEP-M6-1): danh muc mat hang + don gia resort (ADR-M6-001 Amended) ---------- */
CREATE TABLE dbo.ancillary_item (
    item_code NVARCHAR(30) NOT NULL CONSTRAINT PK_ancillary_item PRIMARY KEY,
    item_name NVARCHAR(150) NOT NULL,
    item_category NVARCHAR(20) NOT NULL
        CONSTRAINT CK_ancillary_item_category CHECK (item_category IN (N'MINIBAR', N'AMENITY')),
    unit_label NVARCHAR(30) NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL CONSTRAINT DF_ancillary_unit_price DEFAULT 0.00,   -- don gia resort (DEP-M6-5)
    default_par_qty INT NULL CONSTRAINT CK_ancillary_item_par CHECK (default_par_qty IS NULL OR default_par_qty >= 0),
    display_order INT NOT NULL CONSTRAINT DF_ancillary_item_order DEFAULT 100,
    is_active BIT NOT NULL CONSTRAINT DF_ancillary_item_active DEFAULT 1
);
GO
/* Seed: chi cac mat hang UC28 / AF28-1 neu ten; unit_price mac dinh 0.00 — Operations cap nhat don gia that truoc khi bat UC28 (DEP-M6-5, GAP-M6-07, GAP-M6-09). Danh muc day du do Operations cung cap. */
INSERT INTO dbo.ancillary_item (item_code, item_name, item_category, unit_label, default_par_qty, display_order)
VALUES (N'MB-COCONUT-WATER', N'Coconut Water',   N'MINIBAR', N'bottle', NULL, 10),
       (N'MB-ARTISAN-SNACK', N'Artisan Snack',   N'MINIBAR', N'pack',   NULL, 20),
       (N'AM-AROMA-OIL',     N'Aromatherapy Oil', N'AMENITY', N'bottle', NULL, 10),
       (N'AM-SILK-ROBE',     N'Extra Silk Robe', N'AMENITY', N'piece',  NULL, 20);
GO

/* ---------- Phan A: minibar_consumption ---------- */
ALTER TABLE dbo.minibar_consumption DROP CONSTRAINT CK_minibar_price;
ALTER TABLE dbo.minibar_consumption ALTER COLUMN unit_price DECIMAL(18,2) NULL;   -- NULL cho ban ghi cu; ban ghi moi do Module 6 ghi gia resort (ADR-M6-001)
ALTER TABLE dbo.minibar_consumption ADD CONSTRAINT CK_minibar_price CHECK (unit_price IS NULL OR unit_price >= 0);
ALTER TABLE dbo.minibar_consumption ADD
    item_code NVARCHAR(30) NULL CONSTRAINT FK_minibar_item REFERENCES dbo.ancillary_item(item_code),
    item_category NVARCHAR(20) NOT NULL CONSTRAINT DF_minibar_category DEFAULT N'MINIBAR'
        CONSTRAINT CK_minibar_category CHECK (item_category IN (N'MINIBAR', N'AMENITY')),
    recorded_by_account_id INT NULL CONSTRAINT FK_minibar_recorder REFERENCES dbo.account(account_id),
    submission_id UNIQUEIDENTIFIER NULL,
    billing_status NVARCHAR(20) NOT NULL CONSTRAINT DF_minibar_billing DEFAULT N'Unbilled'
        CONSTRAINT CK_minibar_billing CHECK (billing_status IN (N'Unbilled', N'Billed', N'Waived')),
    folio_line_item_id INT NULL CONSTRAINT FK_minibar_line_item REFERENCES dbo.folio_line_item(line_item_id);
GO
ALTER TABLE dbo.minibar_consumption ADD CONSTRAINT CK_minibar_billed_has_price
    CHECK (billing_status <> N'Billed' OR (unit_price IS NOT NULL AND folio_line_item_id IS NOT NULL));
CREATE INDEX IX_minibar_unbilled ON dbo.minibar_consumption (room_booking_id, billing_status);
CREATE INDEX IX_minibar_submission ON dbo.minibar_consumption (submission_id) WHERE submission_id IS NOT NULL;
GO

/* ---------- Phan A: bieu gia giat ui (ADR-M6-001) ---------- */
CREATE TABLE dbo.laundry_pricing (
    pricing_id INT IDENTITY(1,1) PRIMARY KEY,
    service_type NVARCHAR(50) NOT NULL,
    turnaround NVARCHAR(20) NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    CONSTRAINT UQ_laundry_pricing UNIQUE (service_type, turnaround)
);
GO

/* ---------- Phan A: laundry_request + laundry_request_item ---------- */
ALTER TABLE dbo.laundry_request DROP CONSTRAINT CK_laundry_charge;
ALTER TABLE dbo.laundry_request ALTER COLUMN total_charge DECIMAL(18,2) NULL;      -- NULL cho ban ghi cu; ban ghi moi do Module 6 ghi gia resort (ADR-M6-001)
ALTER TABLE dbo.laundry_request ADD CONSTRAINT CK_laundry_charge CHECK (total_charge IS NULL OR total_charge >= 0);
ALTER TABLE dbo.laundry_request ADD
    service_type NVARCHAR(30) NULL
        CONSTRAINT CK_laundry_service CHECK (service_type IS NULL OR service_type IN (N'Wash & Fold', N'Dry Cleaning', N'Express Eco-Steam')),
    turnaround NVARCHAR(20) NULL
        CONSTRAINT CK_laundry_turnaround CHECK (turnaround IS NULL OR turnaround IN (N'Standard', N'Express')),
    recorded_by_account_id INT NULL CONSTRAINT FK_laundry_recorder REFERENCES dbo.account(account_id),
    delivered_at DATETIME2 NULL,
    delivered_by_account_id INT NULL CONSTRAINT FK_laundry_deliverer REFERENCES dbo.account(account_id),
    submission_id UNIQUEIDENTIFIER NULL,
    billing_status NVARCHAR(20) NOT NULL CONSTRAINT DF_laundry_billing DEFAULT N'Unbilled'
        CONSTRAINT CK_laundry_billing CHECK (billing_status IN (N'Unbilled', N'Billed', N'Waived')),
    folio_line_item_id INT NULL CONSTRAINT FK_laundry_line_item REFERENCES dbo.folio_line_item(line_item_id);
GO
ALTER TABLE dbo.laundry_request ADD CONSTRAINT CK_laundry_status CHECK (status IN (N'Processing', N'Delivered'));
ALTER TABLE dbo.laundry_request ADD CONSTRAINT CK_laundry_delivered
    CHECK ((status = N'Delivered' AND delivered_at IS NOT NULL) OR (status = N'Processing' AND delivered_at IS NULL));
ALTER TABLE dbo.laundry_request ADD CONSTRAINT CK_laundry_billed_has_price
    CHECK (billing_status <> N'Billed' OR (total_charge IS NOT NULL AND folio_line_item_id IS NOT NULL));
CREATE UNIQUE INDEX UX_laundry_submission ON dbo.laundry_request (submission_id) WHERE submission_id IS NOT NULL;
CREATE INDEX IX_laundry_unbilled ON dbo.laundry_request (room_booking_id, billing_status) INCLUDE (status);
GO
CREATE TABLE dbo.laundry_request_item (
    laundry_item_id INT IDENTITY(1,1) CONSTRAINT PK_laundry_request_item PRIMARY KEY,
    laundry_id INT NOT NULL CONSTRAINT FK_laundry_item_request REFERENCES dbo.laundry_request(laundry_id),
    garment_category NVARCHAR(50) NOT NULL,
    quantity INT NOT NULL CONSTRAINT CK_laundry_item_qty CHECK (quantity > 0),
    CONSTRAINT UQ_laundry_item_category UNIQUE (laundry_id, garment_category)
);
GO

/* ---------- Phan B (DEP-M6-2): cleaning_task cho villa VA phong spa ---------- */
ALTER TABLE dbo.cleaning_task DROP CONSTRAINT FK_cleaning_villa;
ALTER TABLE dbo.cleaning_task ALTER COLUMN villa_id INT NULL;
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT FK_cleaning_villa FOREIGN KEY (villa_id) REFERENCES dbo.villa(villa_id);
ALTER TABLE dbo.cleaning_task ADD treatment_room_id INT NULL
    CONSTRAINT FK_cleaning_treatment_room REFERENCES dbo.treatment_room(treatment_room_id);
GO
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT CK_cleaning_target
    CHECK ((villa_id IS NOT NULL AND treatment_room_id IS NULL) OR (villa_id IS NULL AND treatment_room_id IS NOT NULL));
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT CK_cleaning_status
    CHECK (status IN (N'Pending', N'In Progress', N'Completed'));
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT CK_cleaning_completed
    CHECK ((status = N'Completed' AND completed_at IS NOT NULL) OR (status <> N'Completed' AND completed_at IS NULL));
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT CK_cleaning_in_progress
    CHECK (status <> N'In Progress' OR assigned_account_id IS NOT NULL);
CREATE UNIQUE INDEX UX_cleaning_open_villa ON dbo.cleaning_task (villa_id)
    WHERE status IN (N'Pending', N'In Progress') AND villa_id IS NOT NULL;
CREATE UNIQUE INDEX UX_cleaning_open_room ON dbo.cleaning_task (treatment_room_id)
    WHERE status IN (N'Pending', N'In Progress') AND treatment_room_id IS NOT NULL;
CREATE INDEX IX_cleaning_assignee_open ON dbo.cleaning_task (assigned_account_id, status) INCLUDE (villa_id, treatment_room_id);
GO

/* ---------- Phan C (DEP-M6-3): maintenance_report ---------- */
ALTER TABLE dbo.maintenance_report ADD
    equipment_name NVARCHAR(150) NULL,
    resolved_by_account_id INT NULL CONSTRAINT FK_maintenance_resolver REFERENCES dbo.account(account_id),
    resolution_note NVARCHAR(1000) NULL;
GO
ALTER TABLE dbo.maintenance_report ADD CONSTRAINT CK_maintenance_status
    CHECK (status IN (N'Reported', N'In Progress', N'Resolved'));
ALTER TABLE dbo.maintenance_report ADD CONSTRAINT CK_maintenance_severity
    CHECK (severity IN (N'Critical', N'Major', N'Minor'));
ALTER TABLE dbo.maintenance_report ADD CONSTRAINT CK_maintenance_resolved
    CHECK ((status = N'Resolved' AND resolved_at IS NOT NULL) OR (status <> N'Resolved' AND resolved_at IS NULL));
CREATE INDEX IX_maintenance_villa_open ON dbo.maintenance_report (villa_id, status) INCLUDE (impact_level, severity);
GO

COMMIT TRANSACTION;
PRINT N'M6-MIG-001 applied.';
GO
```

**Kiểm tra sau migration** (TC-INT-012):

```sql
SELECT is_nullable FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.minibar_consumption') AND name = N'unit_price';   -- 1
SELECT is_nullable FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.laundry_request') AND name = N'total_charge';     -- 1
SELECT COUNT(*) FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.ancillary_item') AND name = N'unit_price';          -- 1 (ADR-M6-001)
SELECT name FROM sys.indexes WHERE name IN (N'UX_cleaning_open_villa', N'UX_cleaning_open_room', N'UX_laundry_submission'); -- 3 dong
```

---

## 6. Dynamic Modeling

### 6.1. Sequence — UC26: View the Prioritized Dashboard and Start a Cleaning Task

```plantuml
@startuml M6_Seq_UC26_StartTask
skinparam sequenceArrowThickness 2
skinparam roundcorner 10
skinparam backgroundColor #FAFAFA

actor "Housekeeper" as HK
participant "AuthFilter (M1)" as AF
participant "CsrfFilter (M1)" as CF
participant "HousekeepingDashboardServlet" as C
participant "HousekeepingServiceImpl" as S
participant "CleaningPriorityCalculator" as PC
participant "CleaningTaskDao" as TD
participant "InventoryLockDao (M2)" as IL
participant "MaintenanceReportDao" as MR
participant "AuditLogDao (M1)" as AL
database "SQL Server" as DB

HK -> AF : GET /housekeeping/dashboard?type=...&spa=...
AF -> C : Authorize HOUSEKEEPER; continue
C -> S : getDashboard(actor, filter)
S -> TD : findDashboardVillas(today)
TD -> DB : Execute Q-DASH-VILLA
DB --> TD : Dirty villas and open tasks
TD --> S : VillaCleaningRow list
opt Spa rooms are enabled and included
  S -> TD : findDashboardSpaRooms(now)
  TD -> DB : Execute Q-DASH-SPA
  DB --> TD : Spa rooms requiring reset
  TD --> S : SpaCleaningRow list
end
S -> TD : findMyOpenTasks(actor.accountId)
TD -> DB : Execute Q-MY-TASKS
DB --> TD : Tasks assigned to the current housekeeper
TD --> S : Open task list
loop Each eligible villa or Spa room
  S -> PC : classify(row, actor.accountId, policy)
  PC --> S : DashboardItem(lane, priority, claimable, estimate)
end
S -> S : Apply filters, count hidden HIGH items, sort by ORDER
S --> C : DashboardResponse
C --> HK : 200 dashboard.jsp (prioritized work list)

HK -> AF : POST /housekeeping/tasks/start (villaId, _csrf)
AF -> CF : Authorized HOUSEKEEPER; continue
CF -> C : Valid CSRF token; continue
C -> C : StaffWriteGuard.requireWriter(actor)
C -> S : startTask(actor, StartTaskRequest)
activate S
S -> S : Begin transaction
S -> IL : lockVilla(connection, villaId)
IL -> DB : Execute Q-LOCK-VILLA with update/hold locks
DB --> IL : Locked villa state
IL --> S : Villa state
S -> MR : countOpenByVilla(connection, villaId)
MR -> DB : Execute Q-OPEN-MAINT
DB --> MR : Open report count
MR --> S : Report count
S -> TD : findDashboardVilla(connection, villaId, today)
TD -> DB : Execute Q-DASH-ONE
DB --> TD : Current cleaning and arrival state
TD --> S : VillaCleaningRow
S -> PC : classify(row, actor.accountId, policy)
PC --> S : Dispatch eligibility and priority
S -> TD : findOpenByVillaForUpdate(connection, villaId)
TD -> DB : Execute Q-OPEN-TASK-LOCK
DB --> TD : No open task
TD --> S : null
S -> TD : insertInProgress(connection, task)
TD -> DB : Execute Q-TASK-INS
DB --> TD : New task ID
TD --> S : taskId
S -> AL : insert(connection, TASK_STARTED audit event)
AL -> DB : Insert audit_log row
DB --> AL : Inserted
S -> S : Commit transaction
S --> C : TaskCardResponse(taskId, villa, In Progress)
deactivate S
C --> HK : 302 /housekeeping/tasks/detail?taskId=...

note over S,DB
  If the villa is locked, awaiting checkout, already assigned to another housekeeper,
  or no longer needs cleaning, the service rolls back and returns the corresponding
  business error (M6-005, M6-007, M6-004, or M6-017).
end note
@enduml
```

### 6.2. Sequence — UC26 Concurrency Error: Two Housekeepers Claim the Same Villa

```plantuml
@startuml M6_Seq_UC26_Race
skinparam backgroundColor #FAFAFA
actor "Housekeeper A" as HKA
actor "Housekeeper B" as HKB
participant "HousekeepingDashboardServlet A" as CA
participant "HousekeepingDashboardServlet B" as CB
participant "HousekeepingServiceImpl A" as SA
participant "HousekeepingServiceImpl B" as SB
participant "InventoryLockDao (M2)" as IL
participant "CleaningTaskDao" as TD
database "SQL Server" as DB

HKA -> CA : POST /housekeeping/tasks/start (villaId)
CA -> SA : startTask(actorA, request)
SA -> IL : lockVilla(connectionA, villaId)
IL -> DB : Acquire update/hold lock (Q-LOCK-VILLA)
DB --> IL : Lock granted to transaction A
IL --> SA : Locked villa state

HKB -> CB : POST /housekeeping/tasks/start (same villaId)
CB -> SB : startTask(actorB, request)
SB -> IL : lockVilla(connectionB, same villaId)
IL -> DB : Request conflicting update/hold lock
DB --> IL : Wait until transaction A completes

SA -> TD : findOpenByVillaForUpdate(connectionA, villaId)
TD -> DB : Execute Q-OPEN-TASK-LOCK
DB --> TD : No open task
SA -> TD : insertInProgress(connectionA, task assigned to A)
TD -> DB : Execute Q-TASK-INS
DB --> TD : taskId
SA -> SA : Commit transaction A; release villa lock

alt Transaction B acquires the lock after A commits
  DB --> IL : Grant lock to transaction B
  IL --> SB : Locked villa state
  SB -> TD : findOpenByVillaForUpdate(connectionB, villaId)
  TD -> DB : Execute Q-OPEN-TASK-LOCK
  DB --> TD : Task is In Progress and assigned to A
  TD --> SB : Existing task
  SB -> SB : Roll back transaction B
  SB --> CB : Business error M6-004 (another housekeeper owns the task)
  CB --> HKB : 409 dashboard with the current assignee
else Transaction B exceeds the configured lock timeout or deadlocks
  DB --> IL : SQL Server error 1222 or 1205
  IL --> SB : Lock acquisition failed
  SB -> SB : Roll back transaction B
  SB --> CB : M6-016 (concurrent operation; retry)
  CB --> HKB : 409 dashboard with a retry message
end
@enduml
```

The database lock serializes both requests. The unique filtered index on open villa tasks is the final integrity safeguard. A lock timeout (`1222`) or deadlock (`1205`) is mapped to `M6-016`; other SQL errors are mapped to `M6-015` with a `correlationId`.

### 6.3. Sequence — UC27: Complete a Villa Cleaning Task (Including EF27-1)

```plantuml
@startuml M6_Seq_UC27_Complete
skinparam backgroundColor #FAFAFA
actor "Housekeeper" as HK
participant "AuthFilter / CsrfFilter (M1)" as F
participant "CompleteCleaningTaskServlet" as C
participant "HousekeepingServiceImpl" as S
participant "CleaningChecklist" as CL
participant "CleaningTaskDao" as TD
participant "InventoryLockDao (M2)" as IL
participant "MaintenanceReportDao" as MR
participant "VillaDao (M2)" as V
participant "AuditLogDao (M1)" as AL
database "SQL Server" as DB

HK -> F : GET /housekeeping/tasks/detail?taskId=...
F -> C : Authorize task viewer; continue
C -> S : getTaskDetail(actor, taskId)
S -> TD : findById(taskId)
TD -> DB : Execute Q-TASK-BY-ID
DB --> TD : Task, villa, type, status, assignee
TD --> S : Task
S -> CL : itemsFor(task.taskType)
CL --> S : Required checklist items
S --> C : TaskDetailResponse(checklist, openReportId, savedNote)
C --> HK : 200 cleaning-task-detail.jsp (checklist starts unchecked)

HK -> F : POST /housekeeping/tasks/complete (taskId, checkedItems, note, _csrf)
F -> C : Authorized writer and valid CSRF token
C -> C : StaffWriteGuard.requireWriter(actor)
C -> S : completeTask(actor, CompleteTaskRequest)
S -> TD : findById(taskId)
TD -> DB : Execute Q-TASK-BY-ID
DB --> TD : Villa ID and task metadata
TD --> S : Initial task snapshot
S -> S : Begin transaction
S -> IL : lockVilla(connection, villaId)
IL -> DB : Execute Q-LOCK-VILLA
DB --> IL : Locked villa state
IL --> S : Current villa state
S -> TD : findByIdForUpdate(connection, taskId)
TD -> DB : Execute Q-TASK-BY-ID-LOCK
DB --> TD : Locked task state and assignee
TD --> S : Task must be In Progress and owned by actor (or actor is MANAGER)
S -> CL : missing(taskType, checkedItems)
CL --> S : Missing checklist items

alt Checklist is incomplete (EF27-1)
  S -> S : Roll back transaction
  S --> C : M6-006 with missing item codes
  C --> HK : 422 task detail; preserve checked items and request completion
else A maintenance report is still open (EF27-1)
  S -> MR : countOpenByVilla(connection, villaId)
  MR -> DB : Execute Q-OPEN-MAINT
  DB --> MR : Open report count greater than zero
  MR --> S : Report remains open
  S -> S : Roll back transaction
  S --> C : M6-005 with the open report reference
  C --> HK : 409 task detail with a link to the maintenance report
else Checklist is complete and no report is open
  S -> MR : countOpenByVilla(connection, villaId)
  MR -> DB : Execute Q-OPEN-MAINT
  DB --> MR : No open reports
  MR --> S : 0
  S -> TD : complete(connection, taskId, actor.accountId, notes, now)
  TD -> DB : Execute Q-TASK-COMPLETE
  DB --> TD : One task updated
  TD --> S : 1
  S -> V : compareAndSetHousekeeping(connection, villaId, Dirty, Clean)
  V -> DB : Execute Q-HK-CAS
  DB --> V : One villa updated
  V --> S : 1
  S -> AL : insert(connection, TASK_COMPLETED audit event)
  AL -> DB : Insert audit_log row
  DB --> AL : Inserted
  S -> S : Commit transaction
  S --> C : CompleteTaskResponse(readyForCheckIn)
  C --> HK : 302 /housekeeping/dashboard?completed=...
end

note over S,V
  UC27 changes the housekeeping status from Dirty to Clean using compare-and-set.
  It preserves the front-desk status (Vacant or Expected Arrival); Module 2 can
  then reflect the updated housekeeping state in its check-in workflow.
end note
@enduml
```

### 6.4. Sequence — UC28: Record Minibar Consumption and Post the Folio Charge

```plantuml
@startuml M6_Seq_UC28_Record
skinparam backgroundColor #FAFAFA
actor "Housekeeper" as HK
participant "AuthFilter / CsrfFilter (M1)" as F
participant "RecordMinibarServlet" as C
participant "MoneyParameterGuard" as MPG
participant "ConsumptionServiceImpl" as S
participant "ConsumptionLineValidator" as VAL
participant "RoomBookingDao (M2)" as RB
participant "InventoryLockDao (M2)" as IL
participant "AncillaryItemDao" as AI
participant "MinibarConsumptionDao" as MC
participant "FolioLineItemDao (M5 contract)" as FLI
participant "AuditLogDao (M1)" as AL
database "SQL Server" as DB

HK -> F : GET /housekeeping/minibar?villaId=...
F -> C : Authorize HOUSEKEEPER or MANAGER
C -> S : getMinibarPage(actor, villaId)
S -> RB : findActiveStayByVilla(villaId)
RB -> DB : Execute Q-STAY-BY-VILLA
DB --> RB : Active Checked-In stay and Open folio
RB --> S : VillaStay
S -> AI : findActive()
AI -> DB : Read active minibar / amenity catalog
DB --> AI : Active items and configured unit prices
AI --> S : Catalog
S --> C : MinibarPageResponse(villa, catalog, new submissionId)
C --> HK : 200 minibar-record.jsp (quantity inputs only; unit prices are read-only)

HK -> F : POST /housekeeping/minibar (submissionId, villaId, itemCode/quantity pairs, _csrf)
F -> C : Authorized writer and valid CSRF token
C -> MPG : rejectIfPresent(request)
alt Request contains a price or amount parameter
  MPG --> C : M6-012
  C --> HK : 400; no database changes
else No client-supplied money parameters
  MPG --> C : Accepted
  C -> S : recordMinibar(actor, request)
  S -> RB : findActiveStayByVilla(villaId)
  RB -> DB : Execute Q-STAY-BY-VILLA
  DB --> RB : Active room_booking and folio IDs
  RB --> S : VillaStay
  S -> S : Begin transaction
  S -> IL : lockRoomBooking(connection, roomBookingId)
  IL -> DB : Execute Q-LOCK-RB
  DB --> IL : Room-booking lock acquired
  IL --> S : Locked
  S -> RB : findStayForUpdate(connection, roomBookingId)
  RB -> DB : Execute Q-STAY-RECHECK
  DB --> RB : Rechecked stay and folio state
  RB --> S : Must be Checked-In with an Open folio
  S -> MC : findBySubmission(connection, submissionId)
  MC -> DB : Execute Q-MB-SUB under the room-booking lock
  DB --> MC : Existing rows or no rows
  MC --> S : Submission result
  alt This submissionId was already recorded
    S -> S : Commit read-only replay transaction
    S --> C : Return the previously recorded result (no new charge)
    C --> HK : 302 to the confirmation page
  else New submission
    S -> AI : findByCodes(connection, itemCodes)
    AI -> DB : Read active catalog rows and unit_price values
    DB --> AI : Catalog rows
    AI --> S : Catalog map
    S -> VAL : normalizeMinibar(lines, catalog)
    VAL --> S : Validated and normalized quantity lines
    S -> S : Calculate each line and total using resort unit prices (BR-10)
    S -> FLI : insert(connection, one folio_line_item, source_module=M6)
    FLI -> DB : Execute Q-FLI-INS
    DB --> FLI : New folio_line_item ID
    FLI --> S : line item ID
    S -> FLI : updateFolioTotals(connection, folioId, minibarDelta)
    FLI -> DB : Execute Q-FOLIO-TOTALS
    DB --> FLI : Folio totals updated
    S -> MC : insertQuantities(connection, lines, Billed, lineItemId)
    MC -> DB : Execute Q-MB-INS
    DB --> MC : Consumption rows inserted
    S -> AL : insert(connection, MINIBAR_RECORDED audit event)
    AL -> DB : Insert audit_log row
    DB --> AL : Inserted
    S -> S : Commit transaction
    S --> C : MinibarRecordResponse (quantities and posted charge)
    C --> HK : 302 /housekeeping/minibar/confirmation?submissionId=...
  end
end

note over FLI
  Module 6 posts one folio_line_item in the same transaction as the consumption rows.
  Module 5 reads the folio_line_item records during checkout; it does not reprice them.
end note
@enduml
```

Under ADR-M6-001 (amended), the service loads resort prices, calculates the charge, inserts one `folio_line_item` with `source_module = 'M6'`, updates the folio totals, and stores the resulting line-item reference with `billing_status = 'Billed'`. The housekeeper cannot submit a price. The current documented gaps for missing or non-positive configured prices remain listed in §0.3 and Appendix C; this sequence does not claim that those gaps are resolved.

### 6.5. Sequence — UC29: Report a Maintenance Issue and Apply an Immediate or Deferred Lock

```plantuml
@startuml M6_Seq_UC29_Report
skinparam backgroundColor #FAFAFA
actor "Housekeeper" as HK
participant "AuthFilter / CsrfFilter (M1)" as F
participant "ReportMaintenanceServlet" as C
participant "MaintenanceServiceImpl" as S
participant "MaintenanceImpactPolicy" as IP
participant "MaintenanceLockPolicy" as LP
participant "InventoryLockDao (M2)" as IL
participant "MaintenanceReportDao" as MR
participant "VillaDao (M2)" as V
participant "BookingDao (M2)" as BK
participant "AuditLogDao (M1)" as AL
participant "MaintenanceLockSweeper" as SW
participant "Module 5 Checkout" as M5
database "SQL Server" as DB

HK -> F : POST /housekeeping/maintenance (villaId, equipment, description, severity, _csrf)
F -> C : Authorized writer and valid CSRF token
C -> S : reportIssue(actor, request)
S -> IP : impactOf(severity)
IP --> S : OOO or OOS impact
S -> S : Begin transaction
S -> IL : lockVilla(connection, villaId)
IL -> DB : Execute Q-LOCK-VILLA
DB --> IL : Locked villa state
IL --> S : Current front-desk state
S -> MR : insert(connection, maintenance report, Reported)
MR -> DB : Execute Q-MAINT-INS
DB --> MR : reportId
MR --> S : reportId
S -> MR : maxOpenImpact(connection, villaId)
MR -> DB : Execute Q-MAINT-MAX
DB --> MR : Highest impact across open reports
MR --> S : Highest impact
S -> MR : hasCheckedInStay(connection, villaId)
MR -> DB : Execute Q-GUEST-IN
DB --> MR : Checked-In status
MR --> S : guestCheckedIn
S -> LP : decide(currentStatus, maxOpenImpact, guestCheckedIn, REPORT_OR_SWEEP)

alt Villa has no checked-in guest and impact requires a lock
  LP --> S : LOCK_OOO or LOCK_OOS
  S -> V : compareAndSetFrontDesk(connection, villaId, currentStatus, lockedStatus)
  V -> DB : Execute Q-VILLA-FD-CAS
  DB --> V : One villa updated
  V --> S : 1
  S -> BK : hasConfirmedArrival(connection, villaId, today)
  BK -> DB : Execute Q-ARRIVAL-TODAY
  DB --> BK : Arrival exists or does not exist
  BK --> S : arrivalAffected
  S -> AL : insert(connection, MAINTENANCE_REPORTED audit event)
  AL -> DB : Insert audit_log row
  DB --> AL : Inserted
  S -> S : Commit transaction
  S --> C : MaintenanceTicketResponse(LOCKED_OOO or LOCKED_OOS, arrivalAffected)
  C --> HK : 302 /housekeeping/maintenance?created=reportId
else Villa has a checked-in guest (deferred lock; L11)
  LP --> S : DEFER_GUEST_IN_VILLA; keep current front-desk status
  S -> AL : insert(connection, MAINTENANCE_REPORTED audit event)
  AL -> DB : Insert audit_log row
  DB --> AL : Inserted
  S -> S : Commit transaction
  S --> C : MaintenanceTicketResponse(DEFERRED_GUEST_IN_VILLA)
  C --> HK : 302 maintenance queue with a deferred-lock notice
end

== After checkout: the periodic lock sweeper applies the deferred lock ==
M5 -> DB : Complete checkout; villa becomes Vacant and Dirty
SW -> MR : findVillasNeedingLock()
MR -> DB : Execute Q-SWEEP
DB --> MR : Villa IDs with open reports and a pending lock
MR --> SW : Villa IDs
loop Each villa requiring a lock
  SW -> SW : Begin transaction
  SW -> IL : lockVilla(connection, villaId)
  IL -> DB : Execute Q-LOCK-VILLA
  DB --> IL : Current villa state
  IL --> SW : Locked state
  SW -> MR : maxOpenImpact(connection, villaId)
  MR -> DB : Execute Q-MAINT-MAX
  DB --> MR : Highest open impact
  MR --> SW : Impact
  SW -> LP : decide(currentStatus, impact, false, REPORT_OR_SWEEP)
  LP --> SW : LOCK_OOO, LOCK_OOS, or ESCALATE_TO_OOO
  SW -> V : compareAndSetFrontDesk(connection, villaId, currentStatus, targetStatus)
  V -> DB : Execute Q-VILLA-FD-CAS
  DB --> V : Update result
  SW -> AL : insert(connection, SYSTEM maintenance-lock audit event)
  AL -> DB : Insert audit_log row
  SW -> SW : Commit transaction
end
@enduml
```

The sweeper only applies or escalates maintenance locks. It does not unlock or downgrade a villa; those transitions belong to maintenance resolution under ADR-M6-004.

---

### 6.6. Bảng quyết định

#### 6.6.1. `CleaningPriorityCalculator.classify()` — BR-08, L4, L5

| # | Điều kiện (xét theo thứ tự, dừng ở dòng đầu tiên khớp)                                            | Lane                                   | Priority                                            | Nhận được?  | `taskType` mặc định                                |
| - | -------------------------------------------------------------------------------------------------------------- | -------------------------------------- | --------------------------------------------------- | --------------- | ------------------------------------------------------- |
| 1 | Có task`In Progress` của **chính người xem**                                                      | `MY_TASKS`                           | priority đã lưu                                  | — (đã nhận) | theo task                                               |
| 2 | `open_report_count > 0` **hoặc** front desk ∈ {Out of Order, Out of Service}                         | `LOCKED`                             | —                                                  | ❌`M6-005`    | —                                                      |
| 3 | Có task`In Progress` của **người khác**                                                           | `QUEUE` (hiện "Đang dọn bởi …") | theo bảng dưới                                   | ❌`M6-004`    | theo task                                               |
| 4 | front desk =`Departure`                                                                                      | `WAITING_CHECKOUT`                   | HIGH nếu`has_arrival_today`, ngược lại MEDIUM | ❌`M6-007`    | `DEPARTURE_CLEAN`                                     |
| 5 | `housekeeping_status = 'Dirty'` và `has_arrival_today = 1` (front desk `Vacant` / `Expected Arrival`) | `QUEUE`                              | **HIGH**                                      | ✅              | `DEPARTURE_CLEAN` (hoặc loại của task `Pending`) |
| 6 | `Dirty`, front desk = `Vacant`, không có khách đến hôm nay                                           | `QUEUE`                              | **MEDIUM**                                    | ✅              | như trên                                              |
| 7 | `Dirty`, front desk = `Occupied`                                                                           | `QUEUE`                              | **LOW**                                       | ✅              | `STAYOVER_SERVICE`                                    |
| 8 | Phòng spa có phiên kết thúc sau lần dọn gần nhất (sau DEP-M6-2)                                       | `QUEUE`                              | **LOW**                                       | ✅              | `SPA_ROOM_RESET`                                      |
| 9 | Villa`Clean`, có task `Pending` (ví dụ M5 tạo trước khi lễ tân đánh dấu sạch)                  | *ẩn*                                | —                                                  | —              | —                                                      |

- Task `Pending` có sẵn (từ AF29-1 / Module 5) → giữ `task_type` của task (ví dụ `Post-Maintenance Clean`), priority vẫn theo bảng.
- **Thứ tự** (`ORDER`): `MY_TASKS` → `QUEUE` (HIGH → MEDIUM → LOW) → `WAITING_CHECKOUT` → `LOCKED`. Trong cùng priority: nhận được trước, đang dọn bởi người khác sau; rồi `last_check_out_at` tăng dần (villa chờ lâu nhất trước, `NULL` cuối); rồi `villa_number`. Phòng spa: `next_session_start` tăng dần.
- **Ước tính** (UC26 bước 4): `HousekeepingPolicy.estimateMinutes(taskType)` — mặc định `DEPARTURE_CLEAN` 45, `STAYOVER_SERVICE` 20, `POST_MAINTENANCE_CLEAN` 60, `SPA_ROOM_RESET` 15 phút (**GAP-M6-05**: Operations xác nhận).
- **Màu badge:** HIGH đỏ `#B85450`, MEDIUM cam `#D79B00`, LOW xanh `#2E6DB4`; `LOCKED` xám kèm số báo cáo; `WAITING_CHECKOUT` viền nét đứt.

#### 6.6.2. `MaintenanceLockPolicy.decide(current, maxOpenImpact, guestCheckedIn, mode)` — BR-09, Data BR #14, L11, ADR-M6-004

| front desk hiện tại                                          | `maxOpenImpact`             | Khách`Checked-In`?           | Hành động                                                                              | Front desk đích                                                                           |
| -------------------------------------------------------------- | ----------------------------- | ------------------------------- | ----------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| `Vacant`, `Expected Arrival`                               | `OOO`                       | —                              | `LOCK_OOO`                                                                              | `Out of Order`                                                                            |
| `Vacant`, `Expected Arrival`                               | `OOS`                       | —                              | `LOCK_OOS`                                                                              | `Out of Service`                                                                          |
| `Out of Service`                                             | `OOO`                       | —                              | `ESCALATE_TO_OOO`                                                                       | `Out of Order`                                                                            |
| `Out of Order`                                               | `OOS`                       | —                              | `DOWNGRADE_TO_OOS` *(chỉ `mode = RESOLVE`)*; `NO_CHANGE` khi `REPORT_OR_SWEEP` | `Out of Service`                                                                          |
| `Out of Order` / `Out of Service`                          | `null` (hết báo cáo mở) | không                          | `UNLOCK` *(chỉ `mode = RESOLVE`)*                                                  | `Expected Arrival` nếu `hasConfirmedArrival(villa, hôm nay)`, ngược lại `Vacant` |
| `Out of Order` với `OOO`; `Out of Service` với `OOS` | (cùng mức)                  | —                              | `NO_CHANGE`                                                                             | —                                                                                          |
| `Occupied`, `Departure`                                    | bất kỳ                      | có                             | `DEFER_GUEST_IN_VILLA`                                                                  | *(giữ nguyên — sweeper áp sau)*                                                       |
| bất kỳ                                                       | `null`                      | — (`mode = REPORT_OR_SWEEP`) | `NO_CHANGE`                                                                             | —                                                                                          |

> `MaintenanceLockSweeper` chỉ thực hiện `LOCK_OOO`, `LOCK_OOS`, `ESCALATE_TO_OOO`; **không bao giờ** `UNLOCK` hay `DOWNGRADE` (chỉ `resolve()` mới mở khoá) — tránh mở khoá nhầm khi lễ tân đang xử lý.

### 6.7. State Machines

#### 6.7.1. `cleaning_task.status`

```plantuml
@startuml M6_State_CleaningTask
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6

[*] --> Pending : insertPendingIfAbsent()\n(AF29-1 resolve, Module 5 checkout — DEP-M6-8)
[*] --> InProgress : startTask() khi chua co task mo\n(UC26 buoc 5)
Pending --> InProgress : startTask() — CAS Q-TASK-CLAIM\nghi assigned_account_id, assigned_at, priority
InProgress --> Completed : completeTask() — Q-TASK-COMPLETE\nchecklist du, khong con bao cao mo\n+ villa Dirty → Clean
Completed --> [*]

note right of InProgress
  Invariant I1: toi da 1 task mo / villa.
  Khong co Cancelled o v1.0: villa bi khoa
  bao tri thi task giu In Progress va hien
  "Bi khoa boi bao cao #id" tren the cua
  nguoi dang giu; hoan tat sau khi Resolved.
end note
@enduml
```

| Từ \ Đến | Pending | In Progress | Completed |
| ----------- | :-----: | :---------: | :-------: |
| *(mới)*  |   ✅   |     ✅     |    ❌    |
| Pending     |   —   |     ✅     |    ❌    |
| In Progress |   ❌   |     —     |    ✅    |
| Completed   |   ❌   |     ❌     |    —    |

#### 6.7.2. `maintenance_report.status`

```plantuml
@startuml M6_State_Maintenance
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6
[*] --> Reported : reportIssue() — khoa villa ngay hoac hoan (ADR-M6-004)
Reported --> InProgress : startWork() — CAS Q-MAINT-START
Reported --> Resolved : resolve() — Q-MAINT-RESOLVE
InProgress --> Resolved : resolve()
Resolved --> [*] : neu het bao cao mo: mo khoa villa,\nhousekeeping → Dirty, task Pending Post-Maintenance Clean
@enduml
```

#### 6.7.3. `laundry_request.status` và `billing_status` (bản ghi tiêu thụ)

```plantuml
@startuml M6_State_Laundry_Billing
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6
state "laundry_request.status (Module 6)" as LS {
  [*] --> Processing : recordLaundry() (UC30 buoc 3)
  Processing --> Delivered : markLaundryDelivered() — CAS (UC30 buoc 6)
}
state "billing_status (Module 6 ghi khi tao ban ghi)" as BS {
  [*] --> Billed : Module 6 INSERT cung transaction voi folio_line_item (ADR-M6-001)
}
note bottom of BS
  Billed la trang thai cuoi. Unbilled / Waived van nam trong CHECK nhung Module 6 khong con tao
  (chi con o ban ghi cu truoc ADR-M6-001). Khach khieu nai (AF21-1): Module 5 dieu chinh dong folio
  bang adjustLineItem, khong doi billing_status.
end note
@enduml
```

> **⚠️ Invariant bất biến:** (1) Module 6 không xoá dòng nào; (2) Module 6 không ghi bất kỳ cột tiền nào; (3) mọi chuyển trạng thái là compare-and-set — `0` dòng cập nhật nghĩa là trạng thái đã đổi bởi người khác, phải đọc lại, không ghi đè.

### 6.8. Sequence — Night Audit (Data BR #12)

```plantuml
@startuml M6_Seq_NightAudit
skinparam backgroundColor #FAFAFA
participant "HousekeepingJobListener" as L
participant "ScheduledExecutorService" as X
participant "NightAuditJob" as J
participant "AccountDao (M1)" as AC
participant "AuditLogDao (M1)" as AL
participant "VillaDao (M2)" as V
participant "MaintenanceLockSweeper" as SW
database "SQL Server" as DB

L -> AC : findIdByEmail(system account email)
AC -> DB : Execute Q-SYSTEM-ID
DB --> AC : SYSTEM account ID or no row
AC --> L : SYSTEM account ID
alt SYSTEM account is missing or night audit is disabled
  L -> L : Disable scheduled jobs and write a configuration warning
else SYSTEM account is available
  L -> X : Schedule NightAuditJob for configured local midnight (Clock)
  loop Startup catch-up and each scheduled local-midnight invocation
  alt Startup catch-up
    L -> J : runFor(businessDate)
  else Scheduled run
    X -> J : runFor(businessDate)
  end
  J -> AL : countRecentEvents(SYSTEM, villa, NIGHT_AUDIT, businessDate start)
  AL -> DB : Execute NIGHT_AUDIT idempotency lookup
  DB --> AL : Existing audit event or no event
  AL --> J : Event count
  alt Audit already ran for this business date
    J --> X : NightAuditResult(skipped=true)
  else Audit has not run
    J -> J : Begin transaction
    J -> V : markOccupiedDirty(connection)
    V -> DB : Execute Q-NIGHT-DIRTY (Occupied and Clean villas)
    DB --> V : Number of villas updated
    V --> J : villasMarked
    J -> AL : insert(connection, NIGHT_AUDIT event with businessDate and count)
    AL -> DB : Insert audit_log row in the same transaction
    DB --> AL : Inserted
    J -> J : Commit transaction
    J -> SW : run()
    SW --> J : Deferred maintenance locks processed
    J --> X : NightAuditResult(skipped=false, villasMarked)
  end
  end
end
@enduml
```

`NightAuditJob` receives an injected `Clock`, so business-date and midnight behavior can be tested without using the machine clock. The occupied-to-dirty update and its idempotency audit event are committed in one transaction. The lock sweeper runs after that transaction.

### 6.9. Sequence — UC30: Record Laundry, Post the Folio Charge, and Deliver the Ticket

```plantuml
@startuml M6_Seq_UC30_Laundry
skinparam backgroundColor #FAFAFA
actor "Housekeeper" as HK
participant "AuthFilter / CsrfFilter (M1)" as F
participant "RecordLaundryServlet" as C
participant "MoneyParameterGuard" as MPG
participant "ConsumptionServiceImpl" as S
participant "ConsumptionLineValidator" as VAL
participant "RoomBookingDao (M2)" as RB
participant "InventoryLockDao (M2)" as IL
participant "LaundryPricingDao" as LP
participant "LaundryRequestDao" as LR
participant "FolioLineItemDao (M5 contract)" as FLI
participant "AuditLogDao (M1)" as AL
database "SQL Server" as DB

== UC30 step 1: Open the laundry form ==
HK -> F : GET /housekeeping/laundry/new?villaId=...
F -> C : Authorize HOUSEKEEPER or MANAGER
C -> S : getLaundryPage(actor, villaId)
S -> RB : findActiveStayByVilla(villaId)
RB -> DB : Execute Q-STAY-BY-VILLA
DB --> RB : Active Checked-In stay and Open folio
RB --> S : VillaStay
S --> C : LaundryPageResponse(villa, garment/service options, new submissionId)
C --> HK : 200 laundry-create.jsp (item counts only; no client price fields)

== UC30 steps 2–5: Record quantities and post the charge ==
HK -> F : POST /housekeeping/laundry (submissionId, villaId, service, turnaround, item/quantity pairs, _csrf)
F -> C : Authorized writer and valid CSRF token
C -> MPG : rejectIfPresent(request)
alt Request contains a price or amount parameter
  MPG --> C : M6-012
  C --> HK : 400; no database changes
else No client-supplied money parameters
  MPG --> C : Accepted
  C -> S : recordLaundry(actor, LaundryRecordRequest)
  S -> RB : findActiveStayByVilla(villaId)
  RB -> DB : Execute Q-STAY-BY-VILLA
  DB --> RB : Active room_booking and folio IDs
  RB --> S : VillaStay
  S -> S : Begin transaction
  S -> IL : lockRoomBooking(connection, roomBookingId)
  IL -> DB : Execute Q-LOCK-RB
  DB --> IL : Room-booking lock acquired
  IL --> S : Locked
  S -> RB : findStayForUpdate(connection, roomBookingId)
  RB -> DB : Execute Q-STAY-RECHECK
  DB --> RB : Current stay and folio state
  RB --> S : Must be Checked-In with an Open folio
  S -> LR : findBySubmission(connection, submissionId)
  LR -> DB : Execute Q-LR-SUB under the room-booking lock
  DB --> LR : Existing ticket or no ticket
  LR --> S : Submission result
  alt This submissionId was already recorded
    S -> S : Commit read-only replay transaction
    S --> C : Return the previously recorded ticket (no new charge)
    C --> HK : 302 to the existing confirmation page
  else New submission
    S -> VAL : normalizeLaundry(lines, serviceType, turnaround)
    VAL --> S : Validated item lines and total item count
    S -> LP : getUnitPrice(connection, serviceType, turnaround)
    LP -> DB : Execute Q-PRICE-LR
    DB --> LP : Configured resort tariff
    LP --> S : Unit price
    S -> S : Calculate total using the resort tariff (BR-10)
    S -> FLI : insert(connection, one laundry folio_line_item, source_module=M6)
    FLI -> DB : Execute Q-FLI-INS
    DB --> FLI : New folio_line_item ID
    FLI --> S : line item ID
    S -> FLI : updateFolioTotals(connection, folioId, laundryDelta)
    FLI -> DB : Execute Q-FOLIO-TOTALS
    DB --> FLI : Folio totals updated
    S -> LR : insertQuantities(connection, ticket, itemLines, Billed, lineItemId)
    LR -> DB : Execute Q-LR-INS and Q-LRI-INS
    DB --> LR : New laundry ticket ID
    LR --> S : laundryId
    S -> AL : insert(connection, LAUNDRY_RECORDED audit event)
    AL -> DB : Insert audit_log row
    DB --> AL : Inserted
    S -> S : Commit transaction
    S --> C : LaundryTicketResponse(ticket, itemCount, Processing)
    C --> HK : 302 /housekeeping/laundry/confirmation?id=...
  end
end

== UC30 step 6: Deliver the laundry ticket ==
HK -> F : POST /housekeeping/laundry/deliver (laundryId, _csrf)
F -> C : Authorized writer and valid CSRF token
C -> S : markLaundryDelivered(actor, laundryId)
S -> S : Begin transaction
S -> LR : markDelivered(connection, laundryId, actor.accountId, now)
LR -> DB : Execute Q-LR-DELIVER (compare-and-set Processing to Delivered)
DB --> LR : One row updated or zero rows
alt One row updated
  LR --> S : Delivered
  S -> AL : insert(connection, LAUNDRY_DELIVERED audit event)
  AL -> DB : Insert audit_log row
  DB --> AL : Inserted
  S -> S : Commit transaction
  S --> C : LaundryTicketResponse(Delivered)
  C --> HK : 302 /housekeeping/laundry?delivered=...
else Ticket is no longer Processing
  LR --> S : 0 rows updated
  S -> S : Roll back transaction
  S --> C : M6-013
  C --> HK : 409; ticket was already delivered or changed
end
@enduml
```

Under ADR-M6-001 (amended), Module 6 looks up the resort laundry tariff and creates one `folio_line_item` in the same transaction as the laundry records. The folio reference is stored with `billing_status = 'Billed'`; Module 5 reads the posted line during checkout and does not calculate the price again. Documented gaps for missing or non-positive tariffs remain listed in §0.3 and Appendix C.

---

## 7. Domain Event Catalog

> Dự án không có message broker. "Event" ở đây là **dòng `audit_log`** (`details` JSON) ghi trong cùng transaction với thay đổi dữ liệu, và là **trạng thái trong DB** mà module khác đọc. Tên event theo quy tắc `[Entity][PastTenseVerb]` của EDS, ghi trong `details.event` dạng `UPPER_SNAKE`.

### 7.1. Events Published

| Event Name (`details.event`)                            | Trigger         | Publisher                                         | Subscriber(s)                                                                              | `audit_log.action` / `entity_affected`      | Async?    |
| --------------------------------------------------------- | --------------- | ------------------------------------------------- | ------------------------------------------------------------------------------------------ | ----------------------------------------------- | --------- |
| `CleaningTaskStarted` (`TASK_STARTED`)                | UC26 bước 5   | `HousekeepingServiceImpl.startTask()`           | Dashboard của housekeeper khác (lần tải kế tiếp)                                     | `CREATE` hoặc `UPDATE` / `cleaning_task` | No        |
| `CleaningTaskCompleted` (`TASK_COMPLETED`)            | UC27            | `HousekeepingServiceImpl.completeTask()`        | Module 2 UC08 / UC09 (villa`Clean`)                                                      | `UPDATE` / `cleaning_task`                  | No        |
| `MinibarConsumptionRecorded` (`M6_MINIBAR_RECORDED`)  | UC28, AF28-1    | `ConsumptionServiceImpl.recordMinibar()`        | **Module 5** UC21 / UC22 (đọc dòng `folio_line_item`, `source_module = 'M6'`) | `CREATE` / `minibar_consumption`            | No        |
| `LaundryRequestRecorded` (`M6_LAUNDRY_RECORDED`)      | UC30 bước 3   | `ConsumptionServiceImpl.recordLaundry()`        | **Module 5** UC21                                                                    | `CREATE` / `laundry_request`                | No        |
| `LaundryDelivered` (`LAUNDRY_DELIVERED`)              | UC30 bước 6   | `ConsumptionServiceImpl.markLaundryDelivered()` | Module 5 (có thể cảnh báo khi checkout còn phiếu`Processing`)                      | `UPDATE` / `laundry_request`                | No        |
| `MaintenanceReported` (`MAINTENANCE_REPORTED`)        | UC29            | `MaintenanceServiceImpl.reportIssue()`          | Module 2 UC08 / UC09 (villa OOO/OOS;`countOpenByVilla`)                                  | `CREATE` / `maintenance_report`             | No        |
| `MaintenanceWorkStarted` (`MAINTENANCE_STARTED`)      | UC29 bước 6   | `MaintenanceServiceImpl.startWork()`            | —                                                                                         | `UPDATE` / `maintenance_report`             | No        |
| `MaintenanceResolved` (`MAINTENANCE_RESOLVED`)        | AF29-1          | `MaintenanceServiceImpl.resolve()`              | Module 2 (villa mở khoá,`Dirty`)                                                       | `UPDATE` / `maintenance_report`             | No        |
| `MaintenanceLockApplied` (`MAINTENANCE_LOCK_APPLIED`) | L11 khoá hoãn | `MaintenanceLockSweeper.run()`                  | Module 2                                                                                   | `UPDATE` / `villa` (tài khoản `SYSTEM`) | Yes (job) |
| `NightAuditCompleted` (`NIGHT_AUDIT`)                 | Data BR#12      | `NightAuditJob.runFor()`                        | Dashboard buổi sáng; chốt idempotent của chính job                                    | `UPDATE` / `villa` (tài khoản `SYSTEM`) | Yes (job) |

### 7.2. Events Consumed

| Event / trạng thái                                                | Source                        | Handler                                    | Action thực hiện                       |
| ------------------------------------------------------------------- | ----------------------------- | ------------------------------------------ | ---------------------------------------- |
| Villa`Vacant` + `Dirty` sau checkout (Data BR #13)              | Module 5 UC22                 | `HousekeepingServiceImpl.getDashboard()` | Villa vào nhóm MEDIUM / HIGH           |
| Task`Pending` do checkout tạo (DEP-M6-8)                         | Module 5                      | `startTask()`                            | Nhận task có sẵn thay vì tạo mới   |
| `Expected Arrival` / `Departure` buổi sáng (Data BR #15, #16) | Module 2`VillaLifecycleJob` | `CleaningPriorityCalculator`             | HIGH / hàng "Chờ trả phòng"          |
| `room_booking` `Checked-In`                                     | Module 2 UC08                 | `ConsumptionServiceImpl`                 | Cho phép ghi minibar / giặt ủi        |
| `folio_status` `Finalized` / `Paid`                           | Module 5 UC21 / UC22          | `ConsumptionServiceImpl`                 | Chặn ghi tiêu thụ mới (`M6-010`)   |
| `spa_session` `Completed` / `No-Show`                         | Module 3 UC14                 | `findDashboardSpaRooms()`                | Phòng spa vào nhóm LOW (sau DEP-M6-2) |

### 7.3. Payload Schema (`audit_log.details`)

```json
{
  "event": "MINIBAR_RECORDED",
  "v": 1,
  "correlationId": "c7d1a0e2-5b7f-4f0e-9f61-2f3a7d9c1e44",
  "roomBookingId": 63,
  "villaId": 14,
  "submissionId": "6b1f0d0e-2c3a-4a77-9a55-0c2f7e1b9d10",
  "lines": 2,
  "units": 3
}
```

| Trường                                                                                                               | Bắt buộc | Ghi chú                                                                                      |
| ---------------------------------------------------------------------------------------------------------------------- | ---------- | --------------------------------------------------------------------------------------------- |
| `event`, `v`, `correlationId`                                                                                    | ✅         | `correlationId` lấy từ request attribute của `AuthFilter` (M1) hoặc UUID mới cho job |
| `taskId`, `villaId`, `treatmentRoomId`, `reportId`, `laundryId`, `roomBookingId`                           | theo event | Chỉ**id**                                                                              |
| `priority`, `severity`, `impact`, `lock`, `from`, `to`, `lines`, `units`, `villas`, `businessDate` | theo event | Không có mô tả hỏng, ghi chú, tên mặt hàng,**không có tiền**                |

---

## 8. Interface Specification

> **Policy (EDS v2.0):** Mỗi interface khai báo `@version`. Mọi breaking change phải tạo ADR mới. Mọi method ghi DB của Service ném `BusinessException` (M1 §8.4) với mã ở §10; lỗi hạ tầng bọc thành `BusinessException("M6-015")` sau khi log.

### 8.1. Service Interface

```java
package com.grandhaven.service;

import com.grandhaven.dto.SessionUser;
import com.grandhaven.dto.request.CompleteTaskRequest;
import com.grandhaven.dto.request.DashboardFilter;
import com.grandhaven.dto.request.StartTaskRequest;
import com.grandhaven.dto.response.CompleteTaskResponse;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.dto.response.TaskCardResponse;
import com.grandhaven.dto.response.TaskDetailResponse;

/**
 * HousekeepingService — dashboard uu tien va vong doi viec don phong.
 *
 * <p>Layer:   Service (Interface)
 * <p>Module:  6 — Housekeeping & Villa Operations
 * <p>UC:      UC26, UC27
 * <p>BR:      BR-08, Data BR #11
 * @version 1.0
 */
public interface HousekeepingService {

    /** UC26 buoc 1-4, AF26-1. Chi doc. Nguoi xem: HOUSEKEEPER, RECEPTIONIST, MANAGER. */
    DashboardResponse getDashboard(SessionUser actor, DashboardFilter filter);

    /**
     * UC26 buoc 5 — nhan viec (villa hoac phong spa). Idempotent voi chinh nguoi da nhan.
     * @throws BusinessException M6-003 (role), M6-004 (nguoi khac dang don), M6-005 (dang khoa bao tri),
     *         M6-007 (cho tra phong), M6-017 (khong can don), M6-014 (phong spa khi chua co DEP-M6-2), M6-016
     */
    TaskCardResponse startTask(SessionUser actor, StartTaskRequest request);

    /** UC27 buoc 1. @throws BusinessException M6-002 (khong ton tai hoac khong phai nguoi giu viec / MANAGER) */
    TaskDetailResponse getTaskDetail(SessionUser actor, int taskId);

    /**
     * UC27 buoc 2-6, EF27-1.
     * @throws BusinessException M6-002, M6-003, M6-005 (con bao cao mo), M6-006 (checklist thieu),
     *         M6-008 (task khong con In Progress / khong phai cua ban), M6-016
     */
    CompleteTaskResponse completeTask(SessionUser actor, CompleteTaskRequest request);
}
```

```java
package com.grandhaven.service;

/**
 * MaintenanceService — bao hong, khoa villa, hang doi bao tri, xu ly xong.
 * <p>Module 6 · UC29 (+ AF29-1) · BR-09, Data BR #14
 * @version 1.0
 */
public interface MaintenanceService {

    /** UC29 buoc 1. Form co san villa; khong co du lieu khach. @throws BusinessException M6-002, M6-003 */
    MaintenanceFormResponse getReportForm(SessionUser actor, int villaId);

    /**
     * UC29 buoc 2-5. Mot transaction: khoa villa → INSERT bao cao → ap MaintenanceLockPolicy → audit.
     * @throws BusinessException M6-001 (du lieu), M6-002, M6-003, M6-016
     */
    MaintenanceTicketResponse reportIssue(SessionUser actor, MaintenanceReportRequest request);

    /** UC29 buoc 6 — Maintenance Queue. Nguoi xem: HOUSEKEEPER, RECEPTIONIST, MANAGER. */
    List<MaintenanceTicketResponse> getQueue(SessionUser actor, MaintenanceQueueFilter filter);

    /** Reported → In Progress. @throws BusinessException M6-002, M6-003, M6-011 */
    MaintenanceTicketResponse startWork(SessionUser actor, int reportId);

    /**
     * AF29-1. Resolved; neu het bao cao mo: mo khoa villa (Expected Arrival / Vacant), housekeeping → Dirty,
     * task Pending "Post-Maintenance Clean".
     * @throws BusinessException M6-001 (ghi chu > 1000), M6-002, M6-003, M6-011, M6-016
     */
    MaintenanceTicketResponse resolve(SessionUser actor, ResolveMaintenanceRequest request);
}
```

```java
package com.grandhaven.service;

/**
 * ConsumptionService — GHI NHAN so luong minibar / amenity / giat ui; TU TRA GIA resort va SINH folio_line_item (ADR-M6-001 Amended). Housekeeper khong nhap gia.
 * <p>Module 6 · UC28 (+ AF28-1), UC30 · BR-02, BR-07, BR-10 (cung Module 5)
 * @version 1.0
 */
public interface ConsumptionService {

    /** UC28 buoc 1: phong dang luu tru + danh muc mat hang (khong co gia) + submissionId moi.
     *  @throws BusinessException M6-002, M6-003, M6-011, M6-014 */
    MinibarPageResponse getMinibarPage(SessionUser actor, int villaId);

    /** UC28 buoc 2-4 (chi so luong). Lap lai cung submissionId → tra ket qua cu, khong ghi.
     *  @throws BusinessException M6-001, M6-002, M6-003, M6-010, M6-011, M6-014, M6-016 */
    MinibarRecordResponse recordMinibar(SessionUser actor, MinibarRecordRequest request);

    /** Trang xac nhan sau PRG. @throws BusinessException M6-002 */
    MinibarRecordResponse getMinibarRecord(SessionUser actor, UUID submissionId);

    /** UC30 buoc 1. @throws BusinessException M6-002, M6-003, M6-011, M6-014 */
    LaundryPageResponse getLaundryPage(SessionUser actor, int villaId);

    /** UC30 buoc 2-5 (chi so mon). @throws BusinessException M6-001, M6-002, M6-003, M6-010, M6-011, M6-014, M6-016 */
    LaundryTicketResponse recordLaundry(SessionUser actor, LaundryRecordRequest request);

    /** Danh sach phieu (mac dinh: Processing). */
    List<LaundryTicketResponse> getLaundryTickets(SessionUser actor, LaundryTicketFilter filter);

    /** UC30 buoc 6. @throws BusinessException M6-002, M6-003, M6-013 */
    LaundryTicketResponse markLaundryDelivered(SessionUser actor, int laundryId);
}
```

```java
package com.grandhaven.service.impl;

/** NightAuditJob — Data BR #12 (ADR-M6-006). Constructor nhan Clock, HousekeepingPolicy, cac DAO. */
public final class NightAuditJob implements Runnable {
    public NightAuditJob(Clock clock, HousekeepingPolicy policy, VillaDao villaDao, AuditLogDao auditLogDao,
                         AccountDao accountDao, MaintenanceLockSweeper sweeper) { /* … */ }
    @Override public void run();                              // runFor(LocalDate.now(clock)) — bat moi Exception, log SEVERE
    public NightAuditResult runFor(LocalDate businessDate);   // idempotent
}

/** MaintenanceLockSweeper — L11, ADR-M6-004. Chi LOCK_OOO / LOCK_OOS / ESCALATE_TO_OOO. */
public final class MaintenanceLockSweeper implements Runnable {
    @Override public void run();
    public int sweep();                                       // tra so villa da khoa / nang muc
}
```

**Constructor của mọi `*ServiceImpl`** nhận `Clock`, `HousekeepingPolicy`, `HousekeepingCapabilities` và các DAO qua tham số (constructor injection, giống ADR-M3-005). Servlet tạo bản mặc định qua `HousekeepingServices.defaults(servletContext)` (factory trong `controller.housekeeping`, đọc `HousekeepingCapabilities` mà `HousekeepingJobListener` đã đặt vào `ServletContext` lúc khởi động).

### 8.2. Repository (DAO) Interface

```java
package com.grandhaven.dao;

/** CleaningTaskDao — Module 6 so huu bang cleaning_task. Khong co delete(). @version 1.0 */
public interface CleaningTaskDao {
    List<VillaCleaningRow>   findDashboardVillas(LocalDate today) throws SQLException;                          // Q-DASH-VILLA
    VillaCleaningRow         findDashboardVilla(Connection conn, int villaId, LocalDate today) throws SQLException; // Q-DASH-ONE
    List<SpaRoomCleaningRow> findDashboardSpaRooms(LocalDateTime now) throws SQLException;                     // Q-DASH-SPA [MIG]
    List<CleaningTask>       findMyOpenTasks(int accountId) throws SQLException;                               // Q-MY-TASKS
    CleaningTask findOpenByVillaForUpdate(Connection conn, int villaId) throws SQLException;                   // Q-OPEN-TASK-LOCK
    CleaningTask findById(int taskId) throws SQLException;                                                     // Q-TASK-BY-ID
    CleaningTask findByIdForUpdate(Connection conn, int taskId) throws SQLException;                           // Q-TASK-BY-ID-LOCK
    int  insertInProgress(Connection conn, CleaningTask task) throws SQLException;                             // Q-TASK-INS → task_id
    int  insertInProgressForRoom(Connection conn, CleaningTask task) throws SQLException;                      // Q-TASK-INS-ROOM [MIG]
    int  claimPending(Connection conn, int taskId, int accountId, String priority, LocalDateTime at) throws SQLException; // Q-TASK-CLAIM
    int  complete(Connection conn, int taskId, int accountId, String notesJson, LocalDateTime at) throws SQLException;    // Q-TASK-COMPLETE
    /** Dung cho AF29-1 va Module 5 (DEP-M6-8). Goi SAU khoa villa. Tra 1 neu tao, 0 neu da co task mo. */
    int  insertPendingIfAbsent(Connection conn, int villaId, CleaningTaskType type, CleaningPriority priority) throws SQLException; // Q-TASK-PENDING-IF-ABSENT
}

/** MaintenanceReportDao — Module 6 so huu bang maintenance_report. @version 1.0 */
public interface MaintenanceReportDao {
    int  countOpenByVilla(int villaId) throws SQLException;                                                    // Q-OPEN-MAINT — HOP DONG cho Module 2
    int  countOpenByVilla(Connection conn, int villaId) throws SQLException;                                   // Q-OPEN-MAINT trong transaction
    ImpactLevel maxOpenImpact(Connection conn, int villaId) throws SQLException;                               // Q-MAINT-MAX, null neu khong co
    boolean hasCheckedInStay(Connection conn, int villaId) throws SQLException;                                // Q-GUEST-IN
    int  insert(Connection conn, MaintenanceReport report) throws SQLException;                                // Q-MAINT-INS → report_id
    MaintenanceReport findById(int reportId) throws SQLException;                                              // Q-MAINT-LOCK khong co WITH (...) — lay villa_id truoc khi khoa
    MaintenanceReport findByIdForUpdate(Connection conn, int reportId) throws SQLException;                    // Q-MAINT-LOCK
    List<MaintenanceQueueRow> findQueue(boolean includeRecentResolved, LocalDateTime since) throws SQLException; // Q-MAINT-QUEUE
    int  markInProgress(Connection conn, int reportId) throws SQLException;                                    // Q-MAINT-START
    int  resolve(Connection conn, int reportId, int accountId, String note, LocalDateTime at) throws SQLException; // Q-MAINT-RESOLVE
    List<Integer> findVillasNeedingLock() throws SQLException;                                                  // Q-SWEEP
}

/** MinibarConsumptionDao — Module 6. insertQuantities ghi unit_price + folio_line_item_id do Service truyen vao (ADR-M6-001). @version 1.0 */
public interface MinibarConsumptionDao {
    List<MinibarConsumption> findBySubmission(Connection conn, UUID submissionId) throws SQLException;          // Q-MB-SUB
    List<MinibarConsumption> findBySubmission(UUID submissionId) throws SQLException;                          // Q-MB-SUB (trang xac nhan)
    int[] insertQuantities(Connection conn, List<MinibarConsumption> rows) throws SQLException;                // Q-MB-INS (batch)
}

/** LaundryRequestDao — Module 6. insertQuantities ghi total_charge + folio_line_item_id do Service truyen vao (ADR-M6-001). @version 1.0 */
public interface LaundryRequestDao {
    LaundryRequest findBySubmission(Connection conn, UUID submissionId) throws SQLException;                   // Q-LR-SUB
    int  insertQuantities(Connection conn, LaundryRequest request, List<LaundryRequestItem> items) throws SQLException; // Q-LR-INS + Q-LRI-INS → laundry_id
    List<LaundryRequestItem> findItems(int laundryId) throws SQLException;                                     // Q-LRI-BY-ID
    List<LaundryTicketRow> findTickets(Integer villaId, LaundryStatus status) throws SQLException;             // Q-LR-TICKETS
    LaundryTicketRow findTicketById(int laundryId) throws SQLException;                                        // Q-LR-TICKETS + "lr.laundry_id = ?"
    int  markDelivered(Connection conn, int laundryId, int accountId, LocalDateTime at) throws SQLException;   // Q-LR-DELIVER
}

/** AncillaryItemDao — danh muc mat hang (KHONG co gia). @version 1.0 */
public interface AncillaryItemDao {
    List<AncillaryItem> findActive() throws SQLException;                                                      // Q-ITEMS
    Map<String, AncillaryItem> findByCodes(Connection conn, Set<String> itemCodes) throws SQLException;        // Q-ITEMS + "AND item_code IN (?,?,…)" (sinh dau ? theo so phan tu, toi da 30)
}

/** SchemaCapabilityDao — doc INFORMATION_SCHEMA luc khoi dong (§0.4). @version 1.0 */
public interface SchemaCapabilityDao {
    HousekeepingCapabilities probe() throws SQLException;
    // ancillaryEnabled          = ton tai ancillary_item VA minibar_consumption.billing_status VA laundry_request_item
    // spaRoomsEnabled           = ton tai cleaning_task.treatment_room_id
    // maintenanceColumnsEnabled = ton tai maintenance_report.equipment_name
}
```

```java
package com.grandhaven.dao;

/**
 * FolioLineItemDao — M5 so huu (ADR-M6-001 Amended). Module 6 chi goi 2 method nay, chi tu ConsumptionServiceImpl,
 * trong cung transaction ghi nhan UC28 / UC30.
 * @version 1.0
 */
public interface FolioLineItemDao {
    int  insert(Connection conn, FolioLineItem item) throws SQLException;                                      // Q-FLI-INS (source_module 'M6')
    void updateFolioTotals(Connection conn, int folioId, BigDecimal minibarDelta, BigDecimal laundryDelta) throws SQLException; // Q-FOLIO-TOTALS
}

/** LaundryPricingDao — Module 6. Bieu gia giat ui cua resort (ADR-M6-001). @version 1.0 */
public interface LaundryPricingDao {
    BigDecimal getUnitPrice(Connection conn, String serviceType, String turnaround) throws SQLException;       // Q-PRICE-LR
}
```

```java
// Hop dong Module 6 GOI tu module khac (khong dinh nghia lai) — DEP-M6-6, DEP-M6-7
public interface InventoryLockDao {          // Module 2
    LockedVilla lockVilla(Connection conn, int villaId) throws SQLException;                                   // Q-LOCK-VILLA
    boolean lockRoomBooking(Connection conn, int roomBookingId) throws SQLException;                           // Q-LOCK-RB
}
public interface VillaDao {                  // Module 2
    int compareAndSetFrontDesk(Connection conn, int villaId, String fromDbValue, String toDbValue) throws SQLException;   // Q-VILLA-FD-CAS
    int compareAndSetHousekeeping(Connection conn, int villaId, String fromDbValue, String toDbValue) throws SQLException; // Q-HK-CAS
    int markOccupiedDirty(Connection conn) throws SQLException;                                                // Q-NIGHT-DIRTY — DE XUAT them (DEP-M6-7)
}
public interface BookingDao {                // Module 2
    boolean hasConfirmedArrival(Connection conn, int villaId, LocalDate date) throws SQLException;             // Q-ARRIVAL-TODAY
}
public interface RoomBookingDao {            // Module 2 — hai method DE XUAT them (DEP-M6-7), SQL o §5.2.3
    VillaStay findActiveStayByVilla(int villaId) throws SQLException;                                          // Q-STAY-BY-VILLA, null neu khong co
    VillaStay findStayForUpdate(Connection conn, int roomBookingId) throws SQLException;                       // Q-STAY-RECHECK
}
public interface AccountDao {                // Module 1 — DE XUAT them (DEP-M6-6)
    Integer findIdByEmail(String email) throws SQLException;                                                   // Q-SYSTEM-ID
}
public interface AuditLogDao {               // Module 1 §8.4 — dung nguyen trang
    int insert(Connection conn, AuditLog log) throws SQLException;
    int countRecentEvents(int accountId, String entityAffected, String eventName, LocalDateTime since) throws SQLException;
}
```

### 8.3. DTO, Model và kiểu phụ trợ

**Request DTO** (`com.grandhaven.dto.request`) — **không có trường tiền** (Housekeeper không nhập giá — ADR-M6-001):

| Class                         | Trường                                                                                                                                         | Ràng buộc (kiểm ở Controller trước, Service kiểm lại)                                                                                     |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| `DashboardFilter`           | `Integer villaCategoryId`, `boolean spaWingOnly`                                                                                             | `villaCategoryId > 0` nếu có; `spaWingOnly` chỉ có nghĩa khi `spaRoomsEnabled`                                                         |
| `StartTaskRequest`          | `Integer villaId`, `Integer treatmentRoomId`                                                                                                 | Đúng một trong hai khác`null`; > 0                                                                                                          |
| `CompleteTaskRequest`       | `int taskId`, `Set<String> checkedItems`, `String note`                                                                                    | `checkedItems` ⊆ mã của `CleaningChecklist`; `note` ≤ 500 ký tự, trim                                                                 |
| `MaintenanceReportRequest`  | `int villaId`, `String equipmentName`, `String description`, `MaintenanceSeverity severity`                                              | `equipmentName` 2–150; `description` 10–2000; `severity` bắt buộc (không mặc định)                                                  |
| `ResolveMaintenanceRequest` | `int reportId`, `String resolutionNote`                                                                                                      | `resolutionNote` ≤ 1000                                                                                                                        |
| `MaintenanceQueueFilter`    | `boolean includeRecentResolved`                                                                                                                | Resolved trong 7 ngày                                                                                                                            |
| `MinibarRecordRequest`      | `UUID submissionId`, `int villaId`, `List<MinibarLineRequest> lines`                                                                       | 1…`maxMinibarLines` (30) dòng                                                                                                                 |
| `MinibarLineRequest`        | `String itemCode`, `int quantity`                                                                                                            | `itemCode` có trong `ancillary_item` `is_active = 1`; `quantity` 1…`maxQuantityPerLine` (50); dòng trùng mã được **gộp** |
| `LaundryRecordRequest`      | `UUID submissionId`, `int villaId`, `LaundryServiceType serviceType`, `LaundryTurnaround turnaround`, `List<LaundryLineRequest> lines` | ≥ 1 dòng; tổng số món 1…`maxLaundryItems` (200)                                                                                           |
| `LaundryLineRequest`        | `GarmentCategory category`, `int quantity`                                                                                                   | `quantity` 1…100; trùng loại được gộp                                                                                                    |
| `LaundryTicketFilter`       | `Integer villaId`, `LaundryStatus status`                                                                                                    | mặc định`PROCESSING`                                                                                                                         |

**Response DTO** (`com.grandhaven.dto.response`) — **không có dữ liệu cá nhân của khách** (ADR-M6-007); đơn giá / thành tiền của UC28 / UC30 chỉ để hiển thị (ADR-M6-001):

| Class                         | Trường                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `DashboardResponse`         | `List<DashboardItem> myTasks`, `List<DashboardItem> queue`, `List<DashboardItem> waitingCheckout`, `List<DashboardItem> locked`, `int hiddenHighCount`, `List<CategoryOption> villaTypes`, `boolean spaRoomsEnabled`, `boolean readOnly` (lễ tân), `LocalDateTime generatedAt`, `int refreshSeconds`                                                                                                                                                                                                                                                              |
| `DashboardItem`             | `DashboardLane lane`, `String targetKind` (`VILLA`/`SPA_ROOM`), `int targetId`, `String label` (số villa / tên phòng spa), `String typeName` (loại villa / loại phòng), `CleaningPriority priority`, `CleaningTaskType taskType`, `int estimateMinutes`, `boolean claimable`, `String blockedCode` (`M6-004`/`M6-005`/`M6-007`), `Integer taskId`, `String assigneeName` (**nhân viên**), `Integer openReportId`, `LocalDateTime nextSessionStart` (phòng spa), `boolean arrivalToday`                                           |
| `TaskCardResponse`          | `int taskId`, `String label`, `CleaningTaskType taskType`, `CleaningPriority priority`, `CleaningTaskStatus status`, `LocalDateTime assignedAt`                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `TaskDetailResponse`        | `TaskCardResponse card`, `List<ChecklistItemView> checklist` (`code`, `label`, `checked = false`), `Integer openReportId`, `boolean canComplete`, `boolean canRecordMinibar`, `boolean canRecordLaundry` (villa có phòng `Checked-In`)                                                                                                                                                                                                                                                                                                                            |
| `CompleteTaskResponse`      | `int taskId`, `String label`, `boolean readyForCheckIn`, `boolean alreadyClean`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| `MaintenanceFormResponse`   | `int villaId`, `String villaNumber`, `String categoryName`, `FrontDeskStatus frontDesk`, `int openReportCount`, `List<MaintenanceSeverity> severities`                                                                                                                                                                                                                                                                                                                                                                                                                      |
| `MaintenanceTicketResponse` | `int reportId`, `String villaNumber`, `String equipmentName`, `String description` (hiển thị bằng `<c:out>`), `MaintenanceSeverity severity`, `ImpactLevel impact`, `MaintenanceStatus status`, `LocalDateTime reportedAt`, `LocalDateTime resolvedAt`, `String reporterName`, `String resolverName` (**nhân viên**), `String lockOutcome` (`LOCKED_OOO`, `LOCKED_OOS`, `ESCALATED`, `ALREADY_LOCKED`, `DEFERRED_GUEST_IN_VILLA`, `UNLOCKED`, `DOWNGRADED`, `STILL_LOCKED`), `boolean arrivalAffected`, `boolean guestInVilla` |
| `MinibarPageResponse`       | `VillaStayView stay`, `List<AncillaryItemView> minibarItems`, `List<AncillaryItemView> amenityItems` (cả hai kèm `unitPrice` để hiển thị), `List<MinibarHistoryView> history`, `List<MinibarHistoryGroupView> groupedHistory`, `UUID submissionId`, `int maxQuantityPerLine`                                                                                                                                                                                                                                                                                      |
| `VillaStayView`             | `int roomBookingId`, `int villaId`, `String villaNumber`, `LocalDate checkInDate`, `LocalDate checkOutDate` — **không** tên khách                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| `AncillaryItemView`         | `String itemCode`, `String itemName`, `String unitLabel`, `Integer defaultParQty` — **không** giá                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| `MinibarRecordResponse`     | `UUID submissionId`, `String villaNumber`, `List<RecordedLineView> lines` (`itemName`, `category`, `quantity`, `unitPrice`, `subtotal`), `int totalUnits`, `BigDecimal totalAmount`, `String billingStatus`, `Integer folioLineItemId`, `LocalDateTime recordedAt`, `boolean replayed` (gửi lặp)                                                                                                                                                                                                                                                          |
| `LaundryPageResponse`       | `VillaStayView stay`, `List<GarmentCategory> categories`, `List<LaundryServiceType> serviceTypes`, `List<LaundryTurnaround> turnarounds`, `UUID submissionId`                                                                                                                                                                                                                                                                                                                                                                                                                 |
| `LaundryTicketResponse`     | `int laundryId`, `String ticketCode` (`LR-000123`), `String villaNumber`, `int itemCount`, `BigDecimal totalCharge`, `String billingStatus`, `Integer folioLineItemId`, `List<GarmentLine> items` (`category`, `quantity`, `unitPrice`, `subtotal`), `LaundryServiceType serviceType`, `LaundryTurnaround turnaround`, `LaundryStatus status`, `LocalDateTime requestedAt`, `LocalDateTime deliveredAt`, `String recorderName`, `String delivererName`, `boolean replayed`                                                                    |
| `NightAuditResult`          | `LocalDate businessDate`, `boolean skipped`, `int villasMarked`, `int locksApplied`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |

**Row / record nội bộ DAO → Service** (`com.grandhaven.dto.response`, không đưa ra JSP): `VillaCleaningRow`, `SpaRoomCleaningRow`, `MaintenanceQueueRow`, `LaundryTicketRow`, `VillaStay` (M2), `LockedVilla` (M2) — trường đúng bằng cột SELECT ở §5.2.3 (snake_case → camelCase).

**Enum** (`com.grandhaven.constant`) — đều có `toDbValue()` / `fromDbValue(String)` theo Coding-Convention §6.6, không dùng `valueOf()` với chuỗi DB:

| Enum                                        | Giá trị (`toDbValue()`)                                                                                                                                                                                                                       | Ghi chú                                                         |
| ------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------- |
| `CleaningTaskStatus`                      | `PENDING("Pending")`, `IN_PROGRESS("In Progress")`, `COMPLETED("Completed")`                                                                                                                                                                | `canTransitionTo(CleaningTaskStatus)` theo bảng §6.7.1       |
| `CleaningPriority`                        | `HIGH("High")`, `MEDIUM("Medium")`, `LOW("Low")`                                                                                                                                                                                            | Khớp`CK_cleaning_priority`; `rank()` 0/1/2                  |
| `CleaningTaskType`                        | `DEPARTURE_CLEAN("Departure Clean")`, `STAYOVER_SERVICE("Stayover Service")`, `POST_MAINTENANCE_CLEAN("Post-Maintenance Clean")`, `SPA_ROOM_RESET("Spa Room Reset")`                                                                      |                                                                  |
| `CleaningChecklist`                       | mỗi hằng = 1 mục:`code`, `label`, `Set<CleaningTaskType> appliesTo` — xem bảng dưới                                                                                                                                                  | `itemsFor(type)`, `missing(type, checked)`                   |
| `MaintenanceSeverity`                     | `CRITICAL("Critical")`, `MAJOR("Major")`, `MINOR("Minor")`                                                                                                                                                                                  |                                                                  |
| `ImpactLevel`                             | `OOO("OOO")`, `OOS("OOS")`, `NONE("None")`                                                                                                                                                                                                  | `rank()` 2/1/0; `fromRank(Integer)` → `null` khi `null` |
| `MaintenanceStatus`                       | `REPORTED("Reported")`, `IN_PROGRESS("In Progress")`, `RESOLVED("Resolved")`                                                                                                                                                                | `isOpen()` = `≠ RESOLVED`                                   |
| `LockAction`                              | `LOCK_OOO`, `LOCK_OOS`, `ESCALATE_TO_OOO`, `DOWNGRADE_TO_OOS`, `UNLOCK`, `DEFER_GUEST_IN_VILLA`, `NO_CHANGE`                                                                                                                        | Chỉ dùng trong Java                                            |
| `DashboardLane`                           | `MY_TASKS`, `QUEUE`, `WAITING_CHECKOUT`, `LOCKED`                                                                                                                                                                                         | Chỉ dùng trong Java                                            |
| `AncillaryCategory`                       | `MINIBAR("MINIBAR")`, `AMENITY("AMENITY")`                                                                                                                                                                                                    | Khớp CHECK M6-MIG-001                                           |
| `LaundryStatus`                           | `PROCESSING("Processing")`, `DELIVERED("Delivered")`                                                                                                                                                                                          |                                                                  |
| `LaundryServiceType`                      | `WASH_AND_FOLD("Wash & Fold")`, `DRY_CLEANING("Dry Cleaning")`, `EXPRESS_ECO_STEAM("Express Eco-Steam")`                                                                                                                                    | UC30                                                             |
| `LaundryTurnaround`                       | `STANDARD("Standard")`, `EXPRESS("Express")`                                                                                                                                                                                                  | UC30 bước 2                                                    |
| `GarmentCategory`                         | `SHIRT_TOP("Shirt / Top")`, `TROUSERS_SKIRT("Trousers / Skirt")`, `DRESS("Dress")`, `OUTERWEAR("Jacket / Outerwear")`, `SLEEPWEAR("Sleepwear")`, `SWIMWEAR("Swimwear")`, `UNDERWEAR_SOCKS("Underwear / Socks")`, `OTHER("Other")` | **GAP-M6-06** — Operations xác nhận                     |
| `BillingStatus`                           | `UNBILLED("Unbilled")`, `BILLED("Billed")`, `WAIVED("Waived")`                                                                                                                                                                              | Module 6 chỉ dùng`UNBILLED`                                  |
| `FrontDeskStatus`, `HousekeepingStatus` | của Module 2                                                                                                                                                                                                                                     | Không định nghĩa lại                                        |

**`CleaningChecklist` — mục mặc định** (L8, **GAP-M6-05**; mọi mục bắt buộc với loại việc tương ứng):

| Code                        | Nhãn hiển thị                                    | Departure Clean |   Stayover Service   | Post-Maintenance Clean |   Spa Room Reset   |
| --------------------------- | --------------------------------------------------- | :-------------: | :-------------------: | :--------------------: | :-----------------: |
| `BED_LINEN`               | Thay ga, vỏ gối, chăn                            |       ✅       | ✅*(làm giường)* |           ✅           |         —         |
| `BATHROOM_SANITIZED`      | Vệ sinh, khử khuẩn phòng tắm                   |       ✅       |          ✅          |           ✅           |         —         |
| `FLOOR_DUST`              | Hút bụi, lau sàn, lau bề mặt                   |       ✅       |          ✅          |           ✅           |         ✅         |
| `AMENITIES_RESTOCKED`     | Bổ sung đồ dùng phòng tắm, khăn              |       ✅       |          ✅          |           ✅           | ✅*(khăn, dầu)* |
| `MINIBAR_CHECKED`         | Kiểm tra minibar (ghi tiêu thụ ở UC28 nếu có) |       ✅       |          ✅          |           —           |         —         |
| `EQUIPMENT_CHECKED`       | Kiểm tra điện, nước, điều hoà               |       ✅       |          —          |           ✅           |         ✅         |
| `WASTE_REMOVED`           | Đổ rác, thay túi                                |       ✅       |          ✅          |           ✅           |         ✅         |
| `TREATMENT_BED_SANITIZED` | Khử khuẩn giường trị liệu, thay khăn trải   |       —       |          —          |           —           |         ✅         |

**Model** (`com.grandhaven.model`) — 1:1 với bảng (ADR-001 #6), chỉ field + getter/setter: `CleaningTask`, `MaintenanceReport`, `MinibarConsumption`, `LaundryRequest`, `LaundryRequestItem`, `AncillaryItem` (trường ở §5.1). `MinibarConsumption` **không** có `unitPrice`, `folioLineItemId`; `LaundryRequest` **không** có `totalCharge`, `folioLineItemId` — hai cột đó chỉ Module 5 thấy qua `HousekeepingChargeSourceDao` (và model riêng của Module 5).

**Cấu hình** `HousekeepingPolicy` (`/WEB-INF/classes/housekeeping.properties`; thiếu khoá → giá trị mặc định; sai kiểu → lỗi khi khởi động):

| Khoá                                                                                                           | Mặc định                                     | Dùng ở                           |
| --------------------------------------------------------------------------------------------------------------- | ----------------------------------------------- | ---------------------------------- |
| `housekeeping.zone`                                                                                           | `Asia/Ho_Chi_Minh`                            | `Clock`, ngày làm việc        |
| `housekeeping.dashboard.refreshSeconds`                                                                       | `60`                                          | L14                                |
| `housekeeping.lock.timeoutMs`                                                                                 | `5000`                                        | `SET LOCK_TIMEOUT` → `M6-016` |
| `housekeeping.job.enabled`                                                                                    | `true` (tự `false` nếu thiếu `SYSTEM`) | ADR-M6-006                         |
| `housekeeping.job.nightAuditTime`                                                                             | `00:00`                                       | Data BR#12                         |
| `housekeeping.job.lockSweepMinutes`                                                                           | `5`                                           | L11                                |
| `housekeeping.estimate.departureClean` / `.stayoverService` / `.postMaintenanceClean` / `.spaRoomReset` | `45` / `20` / `60` / `15`               | UC26 bước 4                      |
| `housekeeping.minibar.maxLines` / `.maxQuantityPerLine`                                                     | `30` / `50`                                 | UC28                               |
| `housekeeping.laundry.maxItems` / `.maxQuantityPerLine`                                                     | `200` / `100`                               | UC30                               |
| `housekeeping.maintenance.recentResolvedDays`                                                                 | `7`                                           | Maintenance Queue                  |

---

## 9. API Specification

> Dự án là Servlet/JSP; "API" là URL mapping của Servlet. Mỗi Servlet phục vụ **một** UC (ADR-001 #2). Mọi `POST` cần `_csrf` (M1 `CsrfFilter`) và theo PRG (redirect sau khi ghi).

### 9.1. Endpoints Table

| Method   | Path                                                 | Auth    | Roles (tầng 2)                                               | Servlet (UC)                                     | View / Kết quả                                                            | Idempotent?                      |
| -------- | ---------------------------------------------------- | ------- | ------------------------------------------------------------- | ------------------------------------------------ | --------------------------------------------------------------------------- | -------------------------------- |
| `GET`  | `/housekeeping/dashboard?type=&spa=`               | Session | `HOUSEKEEPER`, `RECEPTIONIST` *(chỉ xem)*, `MANAGER` | `HousekeepingDashboardServlet` (UC26)          | `views/housekeeping/dashboard.jsp`                                        | Yes                              |
| `POST` | `/housekeeping/tasks/start`                        | Session | `HOUSEKEEPER`, `MANAGER`                                  | `HousekeepingDashboardServlet` (UC26 bước 5) | 302`/housekeeping/tasks/detail?taskId=`                                   | **Yes** (cùng người)    |
| `GET`  | `/housekeeping/tasks/detail?taskId=`               | Session | người giữ task,`MANAGER`                                 | `CompleteCleaningTaskServlet` (UC27)           | `views/housekeeping/cleaning-task-detail.jsp`                             | Yes                              |
| `POST` | `/housekeeping/tasks/complete`                     | Session | người giữ task,`MANAGER`                                 | `CompleteCleaningTaskServlet` (UC27)           | 302`/housekeeping/dashboard?completed=`                                   | No (lần 2 →`M6-008`)         |
| `GET`  | `/housekeeping/minibar?villaId=`                   | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordMinibarServlet` (UC28)                  | `views/housekeeping/minibar-record.jsp`                                   | Yes                              |
| `POST` | `/housekeeping/minibar`                            | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordMinibarServlet` (UC28, AF28-1)          | 302`/housekeeping/minibar/confirmation?submissionId=`                     | **Yes** (`submissionId`) |
| `GET`  | `/housekeeping/minibar/confirmation?submissionId=` | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordMinibarServlet`                         | `views/housekeeping/minibar-confirmation.jsp`                             | Yes                              |
| `GET`  | `/housekeeping/maintenance?resolved=`              | Session | `HOUSEKEEPER`, `RECEPTIONIST` *(chỉ xem)*, `MANAGER` | `ReportMaintenanceServlet` (UC29 bước 6)     | `views/housekeeping/maintenance-list.jsp`                                 | Yes                              |
| `GET`  | `/housekeeping/maintenance/new?villaId=`           | Session | `HOUSEKEEPER`, `MANAGER`                                  | `ReportMaintenanceServlet` (UC29 bước 1)     | `views/housekeeping/maintenance-create.jsp`                               | Yes                              |
| `POST` | `/housekeeping/maintenance`                        | Session | `HOUSEKEEPER`, `MANAGER`                                  | `ReportMaintenanceServlet` (UC29 bước 2–5)  | 302`/housekeeping/maintenance?created=`                                   | No                               |
| `POST` | `/housekeeping/maintenance/start-work`             | Session | `HOUSEKEEPER`, `MANAGER`                                  | `ReportMaintenanceServlet`                     | 302`/housekeeping/maintenance`                                            | No (lần 2 →`M6-011`)         |
| `POST` | `/housekeeping/maintenance/resolve`                | Session | `HOUSEKEEPER`, `MANAGER`                                  | `ReportMaintenanceServlet` (AF29-1)            | 302`/housekeeping/maintenance?resolved=`                                  | No (lần 2 →`M6-011`)         |
| `GET`  | `/housekeeping/laundry?status=&villaId=`           | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordLaundryServlet` (UC30)                  | `views/housekeeping/laundry-list.jsp`                                     | Yes                              |
| `GET`  | `/housekeeping/laundry/new?villaId=`               | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordLaundryServlet` (UC30 bước 1)         | `views/housekeeping/laundry-create.jsp`                                   | Yes                              |
| `POST` | `/housekeeping/laundry`                            | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordLaundryServlet` (UC30 bước 2–5)      | 302`/housekeeping/laundry/confirmation?id=`                               | **Yes** (`submissionId`) |
| `GET`  | `/housekeeping/laundry/confirmation?id=`           | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordLaundryServlet`                         | `views/housekeeping/laundry-ticket.jsp` (mã `LR-xxxxxx` để in nhãn) | Yes                              |
| `POST` | `/housekeeping/laundry/deliver`                    | Session | `HOUSEKEEPER`, `MANAGER`                                  | `RecordLaundryServlet` (UC30 bước 6)         | 302`/housekeeping/laundry?delivered=`                                     | No (lần 2 →`M6-013`)         |

- **Tầng 1** (`AuthorizationRules`, M1 §9.1): `rule("/housekeeping/", HOUSEKEEPER, RECEPTIONIST, MANAGER)` — đã có, **không** cần sửa (L22). `RoleName.HOUSEKEEPER.dashboardPath()` = `/housekeeping/dashboard` (đã có).
- **Tầng 2** (Servlet): `StaffWriteGuard.requireWriter(user, EnumSet.of(HOUSEKEEPER, MANAGER))` ở mọi `doPost` → `M6-003`; JSP ẩn nút ghi khi `readOnly`.
- `MoneyParameterGuard.rejectIfPresent(request)` ở mọi `doPost` của `RecordMinibarServlet`, `RecordLaundryServlet`: tham số có tên (không phân biệt hoa thường, bỏ `_`, `-`) thuộc `{price, unitprice, amount, total, totalcharge, charge, fee, cost, subtotal}` → `M6-012` (400). Không có tham số nào khác bị chặn.

### 9.2. Request / Response

#### `POST /housekeeping/tasks/start` — Nhận việc (UC26 bước 5)

```
villaId=12&_csrf=…
```

| Kết quả                             | HTTP                                            | Ghi chú                                   |
| ------------------------------------- | ----------------------------------------------- | ------------------------------------------ |
| Thành công / đã là của mình    | 302 →`/housekeeping/tasks/detail?taskId=901` |                                            |
| Người khác đang dọn              | 409 +`dashboard.jsp` + `M6-004`             | Hiện tên**nhân viên** đang dọn |
| Đang khoá bảo trì                 | 409 +`M6-005`                                 | Kèm số báo cáo                         |
| Chờ trả phòng (`Departure`)      | 409 +`M6-007`                                 |                                            |
| Villa đã sạch, không có task mở | 409 +`M6-017`                                 |                                            |

#### `POST /housekeeping/tasks/complete` — Hoàn tất (UC27)

```
taskId=901&checked=BED_LINEN&checked=BATHROOM_SANITIZED&checked=FLOOR_DUST&checked=AMENITIES_RESTOCKED&checked=MINIBAR_CHECKED&checked=EQUIPMENT_CHECKED&checked=WASTE_REMOVED&note=&_csrf=…
```

| Kết quả                                        | HTTP                                                                                                            |
| ------------------------------------------------ | --------------------------------------------------------------------------------------------------------------- |
| Thành công                                     | 302 →`/housekeeping/dashboard?completed=901` ("V-112 đã sẵn sàng cho lễ tân" nếu `readyForCheckIn`) |
| Thiếu mục checklist                            | 422 +`cleaning-task-detail.jsp` + `M6-006` (liệt kê mục thiếu, giữ các ô đã tick)                  |
| Còn báo cáo mở                               | 409 +`M6-005` (link tới báo cáo)                                                                           |
| Không phải người giữ việc / task đã xong | 409 +`M6-008`                                                                                                 |

#### `POST /housekeeping/minibar` — Ghi số lượng (UC28, AF28-1)

```
submissionId=6b1f0d0e-2c3a-4a77-9a55-0c2f7e1b9d10&villaId=14
&itemCode=MB-COCONUT-WATER&quantity=2
&itemCode=MB-ARTISAN-SNACK&quantity=1
&itemCode=AM-AROMA-OIL&quantity=1
&_csrf=…
```

| Kết quả                                                             | HTTP                                                                                                                                                                                                                             |
| --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Thành công / gửi lặp cùng`submissionId`                        | 302 →`/housekeeping/minibar/confirmation?submissionId=…` — trang hiện villa, mặt hàng, số lượng, đơn giá, thành tiền, tổng tiền và câu "Phí đã được ghi vào hoá đơn villa" (đã sinh dòng folio) |
| Có tham số`price`, `amount`, `total`…                        | 400 +`M6-012` — không ghi gì                                                                                                                                                                                                |
| Mã hàng sai / số lượng ngoài khoảng                            | 400 + form +`M6-001` (`details[].field`)                                                                                                                                                                                     |
| Villa không có kỳ lưu trú đang kích hoạt                      | 404 + `M6-002`                                                                                                                                                                                                                 |
| Kỳ lưu trú không còn `Checked-In`                              | 409 + `M6-010`                                                                                                                                                                                                                 |
| Folio không ở trạng thái `Open` (đã chốt / đã thanh toán) | 409 + `M6-011`                                                                                                                                                                                                                 |
| Chưa có M6-MIG-001                                                  | 503 +`M6-014`                                                                                                                                                                                                                  |

#### `POST /housekeeping/maintenance` — Báo hỏng (UC29)

```
villaId=12&equipmentName=HVAC+unit&description=Khong+lam+lanh%2C+chay+nuoc+xuong+san&severity=CRITICAL&_csrf=…
```

| Kết quả                    | HTTP                                                                                                                                                                           |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo + khoá ngay            | 302 →`/housekeeping/maintenance?created=77` — banner "V-112 đã khoá Out of Order" (+ "có khách đến hôm nay — báo lễ tân đổi villa" nếu `arrivalAffected`) |
| Tạo, villa có khách (L11) | 302 như trên — banner "Villa đang có khách, khoá sẽ áp dụng khi khách trả phòng. Báo lễ tân nếu cần đổi villa"                                             |
| Thiếu / sai dữ liệu       | 400 + form +`M6-001`                                                                                                                                                         |

#### `POST /housekeeping/maintenance/resolve` — Xử lý xong (AF29-1)

```
reportId=77&resolutionNote=Thay+tu+dien+may+nen&_csrf=…
```

→ 302 `/housekeeping/maintenance?resolved=77` — banner "V-112 mở khoá → Expected Arrival · cần dọn (đã tạo việc Post-Maintenance Clean)" hoặc "V-112 vẫn khoá — còn 1 báo cáo mở".

#### `POST /housekeeping/laundry` — Ghi số món (UC30)

```
submissionId=…&villaId=14&serviceType=WASH_AND_FOLD&turnaround=EXPRESS
&category=SHIRT_TOP&quantity=3&category=TROUSERS_SKIRT&quantity=2&_csrf=…
```

→ 302 `/housekeeping/laundry/confirmation?id=123` — trang phiếu `LR-000123`, villa, 5 món, loại dịch vụ, tốc độ; **không** có phí. Lỗi như UC28.

#### `POST /housekeeping/laundry/deliver`

```
laundryId=123&_csrf=…
```

→ 302 `/housekeeping/laundry?delivered=123`; phiếu đã `Delivered` → 409 + `M6-013`.

---

## 10. Bảng mã lỗi

> Tiền tố `M6-`. `BusinessException(code, message[, details])` (M1 §8.4); `ErrorCatalog` tra HTTP status theo mã. Message hiển thị tiếng Việt; log chỉ ghi mã + id + `correlationId`.

| Code       | HTTP | Message (EN)                   | Message (VI) — hiển thị                                                                      | Trigger Condition                                                                                                |
| ---------- | ---- | ------------------------------ | ----------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- |
| `M6-001` | 400  | Validation failed              | Dữ liệu không hợp lệ: {field}                                                              | Thiếu / sai định dạng / vượt giới hạn (§8.3); mã hàng không tồn tại / ngừng bán; severity thiếu |
| `M6-002` | 404  | Not found                      | Không tìm thấy {villa / công việc / báo cáo / phiếu}                                    | Id không tồn tại**hoặc** người gọi không có quyền xem (không phân biệt để tránh dò id)    |
| `M6-003` | 403  | Insufficient permissions       | Bạn không có quyền thực hiện thao tác này                                               | Lễ tân`POST`; hoàn tất task của người khác (không phải `MANAGER`)                                  |
| `M6-004` | 409  | Already taken                  | Villa {n} vừa được {tên nhân viên} nhận dọn                                            | UC26 bước 5: task`In Progress` của người khác; vi phạm `UX_cleaning_open_*`                           |
| `M6-005` | 409  | Locked by maintenance          | Villa {n} đang bị khoá bởi báo cáo bảo trì #{id}                                        | Nhận / hoàn tất khi còn báo cáo mở hoặc villa`Out of Order` / `Out of Service` (EF27-1)              |
| `M6-006` | 422  | Checklist incomplete           | Còn {k} mục checklist chưa hoàn thành: {danh sách}                                        | EF27-1                                                                                                           |
| `M6-007` | 409  | Waiting for check-out          | Khách chưa trả phòng villa {n}                                                              | Nhận việc villa`Departure`                                                                                   |
| `M6-008` | 409  | Task not in progress           | Công việc không còn ở trạng thái đang dọn hoặc không phải của bạn                 | CAS Q-TASK-COMPLETE = 0; task`Completed`; người khác giữ                                                   |
| `M6-009` | 409  | (chưa dùng trong code)       | —                                                                                              | Dự phòng: code UC28 / UC30 dùng `M6-002` / `M6-010` / `M6-011` (GAP-M6-11)                              |
| `M6-010` | 409  | Folio closed                   | Hoá đơn của villa {n} đang được chốt hoặc đã thanh toán — vui lòng báo lễ tân | `folio_status ∈ {Finalized, Paid}` (đọc dưới khoá)                                                       |
| `M6-011` | 409  | Invalid maintenance transition | Báo cáo #{id} đã ở trạng thái {status}                                                   | CAS Q-MAINT-START / Q-MAINT-RESOLVE = 0                                                                          |
| `M6-012` | 400  | Pricing not allowed            | Bộ phận buồng phòng chỉ ghi số lượng, không nhập giá hay thành tiền                | Request có tham số tiền (D-HK, §9.1)                                                                         |
| `M6-013` | 409  | Laundry already delivered      | Phiếu giặt {LR-xxxxxx} đã được trả                                                      | CAS Q-LR-DELIVER = 0                                                                                             |
| `M6-014` | 503  | Feature not enabled            | Chức năng chưa được bật — cơ sở dữ liệu chưa cập nhật (M6-MIG-001)               | `HousekeepingCapabilities` thiếu cột cần cho UC28 / UC30 / phòng spa                                       |
| `M6-015` | 500  | Internal error                 | Lỗi hệ thống. Mã tra cứu: {correlationId}                                                  | `SQLException` khác 1205 / 1222 / 2601 / 2627; lỗi không lường trước                                    |
| `M6-016` | 409  | Concurrent update              | Có người đang thao tác trên villa / phòng này — vui lòng thử lại                    | `1222` lock timeout, `1205` deadlock (đã rollback)                                                         |
| `M6-017` | 409  | Nothing to clean               | Villa {n} đã sạch, không có việc cần làm                                                | Nhận việc villa`Clean` không có task mở                                                                   |

> **Đồng bộ code (07/11/2026) cho UC28 / UC30:** `ConsumptionServiceImpl` dùng `M6-002` (không có kỳ lưu trú đang kích hoạt), `M6-010` (kỳ lưu trú không còn `Checked-In`), `M6-011` (folio không `Open` — cùng mã với "báo cáo bảo trì sai trạng thái") và `M6-014` (chưa bật schema); `M6-009` chưa được dùng. Thống nhất lại mã lỗi: GAP-M6-11.

\1: `1205`, `1222` → `M6-016`; `2601`, `2627` trên `UX_cleaning_open_*` → `M6-004`, trên `UX_laundry_submission` → đọc lại bằng `submissionId` và trả kết quả cũ; `547` (CHECK / FK) → `M6-001` nếu do dữ liệu người dùng, ngược lại `M6-015`; `207` / `208` (thiếu cột / bảng — migration bị gỡ khi app đang chạy) → `M6-014`.

---

## 11. Quy trình Triển khai

### 11.1. Prerequisites

- [ ] ADR-M6-001…007 đã được Team Lead review; **ADR-M6-001 đã được Module 5 Owner xác nhận** (DEP-M6-4)
- [ ] DPO sign-off: **không bắt buộc** (Module 6 không xử lý dữ liệu cá nhân nhạy cảm — §1, ADR-M6-007)
- [ ] Hạ tầng Module 1 đã merge: `RoleName.HOUSEKEEPER`, `SessionUser`, `AuthFilter` + `CsrfFilter` với rule `/housekeeping/`, `DbContext` (đọc `GH_DB_URL`, `GH_DB_USER`, `GH_DB_PASSWORD`), `BusinessException`, `AuditLogDao`
- [ ] Hợp đồng Module 2 đã có (hoặc Module 6 viết tạm đúng câu SQL của M2 — ADR-M6-003): `InventoryLockDao`, `VillaDao` (+ `markOccupiedDirty`), `BookingDao.hasConfirmedArrival`, `RoomBookingDao.findActiveStayByVilla` / `findStayForUpdate`
- [ ] Tài khoản `SYSTEM` (M2-MIG-001, DEP-M6-6) có trên DB test
- [ ] `M6-MIG-001` đã chạy trên `TheGrandHaven_Test` (cho TC-INT-*); DB thật giữ nguyên tới khi chủ `resort.sql` duyệt
- [ ] Nhánh `feat/module6-housekeeping` tạo từ `main` mới nhất — **không** commit thẳng `main`

### 11.2. Pre-Migration Checklist *(bắt buộc tick trước khi chạy M6-MIG-001 trên DB thật)*

- [ ] Chủ `resort.sql` đã duyệt M6-MIG-001 (D7)
- [ ] Đã backup: `sqlcmd -S <server> -Q "BACKUP DATABASE TheGrandHaven TO DISK = N'D:\backup\TheGrandHaven_YYYYMMDD.bak' WITH COPY_ONLY, INIT"`
- [ ] M6-MIG-001 chạy thành công trên `TheGrandHaven_Test` và TC-INT-012 xanh
- [ ] Script rollback (§12.2) đã chạy thử trên bản sao DB test
- [ ] Module 5 đã tổng hợp hoá đơn từ `folio_line_item` (`source_module = 'M6'`) (DEP-M6-4) và bảng giá `ancillary_item.unit_price` / `laundry_pricing` đã được nhập (DEP-M6-5) — nếu chưa, **không** bật UC28 / UC30 trên môi trường thật
- [ ] `resort.sql` được cập nhật bởi **chủ sở hữu** (không phải bởi Module 6) để khớp schema sau migration

### 11.3. Implementation Steps (theo thứ tự TDD)

#### Chặng 1 — Constant + lớp thuần (không cần DB)

```text
constant/  CleaningTaskStatus, CleaningPriority, CleaningTaskType, CleaningChecklist, MaintenanceSeverity, ImpactLevel,
           MaintenanceStatus, LockAction, DashboardLane, AncillaryCategory, LaundryStatus, LaundryServiceType,
           LaundryTurnaround, GarmentCategory, BillingStatus
service/impl/  CleaningPriorityCalculator, MaintenanceImpactPolicy, MaintenanceLockPolicy, ConsumptionLineValidator
util/      HousekeepingPolicy, HousekeepingCapabilities
controller/housekeeping/  MoneyParameterGuard, StaffWriteGuard
```

Test: TC-UNIT-001…008 (GRANDHAVEN-M6-TDD-001) — viết trước, chạy đỏ, rồi implement.

#### Chặng 2 — Model + DAO

```text
model/     CleaningTask, MaintenanceReport, MinibarConsumption, LaundryRequest, LaundryRequestItem, AncillaryItem
dao/ + dao/impl/  CleaningTaskDao(Impl), MaintenanceReportDao(Impl), MinibarConsumptionDao(Impl), LaundryRequestDao(Impl),
                  AncillaryItemDao(Impl), SchemaCapabilityDao(Impl), LaundryPricingDao(Impl)
```

- Mỗi câu SQL copy **nguyên văn** từ §5.2.3; `PreparedStatement` 100%; `mapRow()` dùng tên cột snake_case.
- `CleaningTaskDaoImpl`, `MaintenanceReportDaoImpl` có hai biến thể câu (trước / sau M6-MIG-001) chọn theo `HousekeepingCapabilities`.
- Test: TC-INT-001…004, 012.

#### Chặng 3 — Service + Job

```text
service/   HousekeepingService, MaintenanceService, ConsumptionService
service/impl/  HousekeepingServiceImpl, MaintenanceServiceImpl, ConsumptionServiceImpl, HousekeepingTx,
               NightAuditJob, MaintenanceLockSweeper
```

- Khung transaction (`HousekeepingTx.inTransaction`) theo Coding-Convention §10.2: `setAutoCommit(false)` → `SET LOCK_TIMEOUT <timeoutMs>` → work → `commit()`; `catch` → `rollback()` → ánh xạ lỗi (§10); `finally` → `setAutoCommit(true)`, `close()`.
- Mỗi method Service có `// UC-xx:` và `// BR-xx:` theo Coding-Convention §7.3, ví dụ `// BR-09: khoa villa ngay khi bao cao mo (ADR-M6-004)`, `// BR-10: tu tra gia resort va sinh folio_line_item (ADR-M6-001)`.
- Test: TC-UNIT-009…020, TC-INT-005…011.

#### Chặng 4 — Controller + View

```text
controller/housekeeping/  HousekeepingDashboardServlet, CompleteCleaningTaskServlet, RecordMinibarServlet,
                          ReportMaintenanceServlet, RecordLaundryServlet, HousekeepingJobListener, HousekeepingServices
web/views/housekeeping/   dashboard.jsp, cleaning-task-detail.jsp, minibar-record.jsp, minibar-confirmation.jsp,
                          maintenance-create.jsp, maintenance-list.jsp, laundry-create.jsp, laundry-list.jsp, laundry-ticket.jsp,
                          _task-card.jsp, _priority-badge.jsp
web/assets/css/housekeeping.css · web/assets/js/housekeeping.js (chỉ thêm / bớt dòng mặt hàng, không tính gì)
```

- JSP chỉ JSTL / EL, `<c:out>` cho mọi chuỗi; checkbox checklist **không** tick sẵn; **không** có ô nhập giá (đơn giá, thành tiền, tổng tiền chỉ hiển thị, lấy từ Backend).
- Trang danh sách có `<meta http-equiv="refresh" content="${dashboard.refreshSeconds}">`; trang form **không** có.
- Test: TC-E2E-001…008.

#### Chặng 5 — Verification sau deploy

```bash
# Chua dang nhap → ve trang dang nhap nhan vien
curl -s -o /dev/null -w "%{http_code} %{redirect_url}\n" http://localhost:8080/TheGrandHaven/housekeeping/dashboard
# Expected: 302 .../auth/staff-login (hoac /auth/login theo M1)

# Gui gia vao form minibar (dang nhap Housekeeper, co cookie + csrf)
curl -s -b cookies.txt -X POST http://localhost:8080/TheGrandHaven/housekeeping/minibar \
     -d "submissionId=$(uuidgen)&villaId=14&itemCode=MB-COCONUT-WATER&quantity=2&price=1&_csrf=$CSRF" | grep -o "M6-012"
# Expected: M6-012 ; SELECT COUNT(*) FROM minibar_consumption khong doi
```

### 11.4. Deployment / Merge Checklist

- [ ] `ant test` xanh (unit + integration trên `TheGrandHaven_Test`), không `@Disabled`
- [ ] §14.1 Q-V1…Q-V7 trả 0 dòng
- [ ] `grep -rniE "price|amount" src/java/com/grandhaven/controller/housekeeping web/views/housekeeping` → chỉ còn chỗ **hiển thị** đơn giá / thành tiền do Backend trả về và `MoneyParameterGuard`; **không** có `<input>` hay `request.getParameter` nhận giá (ADR-M6-001)
- [ ] Không có `java.util.Date`, `double` cho tiền, `LocalDateTime.now()` không qua `Clock` trong `service/impl`
- [ ] Mỗi file Java có Javadoc đầu file: Layer, Module 6, UC, BR, `@author` (AGENTS.md §6)
- [ ] Commit theo Conventional Commits: `feat(housekeeping): UC26 dashboard uu tien`, `feat(housekeeping): UC28 ghi minibar, tu tinh gia va sinh folio_line_item`…
- [ ] MR gửi Module 1 sửa chú thích rule `/housekeeping/` thành "lễ tân chỉ xem" (L22); MR / issue gửi Module 2 (DEP-M6-7) và Module 5 (DEP-M6-4, DEP-M6-8)
- [ ] Tick §17.3

---

## 12. Rollback & Incident Runbook

### 12.1. Điều kiện kích hoạt Rollback

| Điều kiện                                                                        | Ngưỡng                    | Người quyết định      |
| ----------------------------------------------------------------------------------- | --------------------------- | -------------------------- |
| Villa còn báo cáo mở mà vẫn gán được cho khách (BR-09 hỏng)             | Bất kỳ case nào          | Team Lead + Module 2 Owner |
| Villa chuyển`Clean` khi còn báo cáo mở (I4)                                  | Bất kỳ case nào          | Team Lead                  |
| Bản ghi tiêu thụ có giá do Module 6 ghi, hoặc bị ghi trùng (I5, ADR-M6-005) | Bất kỳ case nào          | Team Lead + Module 5 Owner |
| Night Audit đánh bẩn villa hai lần / ngày hoặc giữa ngày                    | Bất kỳ case nào          | Team Lead                  |
| Lỗi`M6-015`                                                                      | > 5% request trong 10 phút | Người trực demo         |
| Dashboard p95                                                                       | > 2 s liên tục 10 phút   | Người trực demo         |

### 12.2. Rollback Procedure

```bash
# Buoc 1 — go module: khoi phuc WAR ban truoc tu D:\deploy\archive\ va restart Tomcat
# Buoc 2 — neu da chay M6-MIG-001 va PHAI go: chay script duoi bang sqlcmd -b tren DB da backup.
#   Script tu dung (THROW) neu da co du lieu chi ton tai sau migration (gia NULL, phong spa, laundry_request_item…) —
#   phai xu ly / xuat du lieu do truoc, khong mat du lieu am tham.
# Buoc 3 — smoke test: dang nhap Housekeeper, mo /housekeeping/dashboard (200), nhan + hoan tat 1 villa test
```

```sql
/* =====================================================================
   ROLLBACK M6-MIG-001 — chi chay khi Team Lead quyet dinh (§12.1)
   ===================================================================== */
SET XACT_ABORT ON;
SET NOCOUNT ON;
BEGIN TRANSACTION;
GO
IF EXISTS (SELECT 1 FROM dbo.minibar_consumption WHERE unit_price IS NULL)
    THROW 51611, N'Rollback M6-MIG-001: con minibar_consumption chua dinh gia (unit_price NULL) — Module 5 phai tinh / xu ly truoc', 1;
IF EXISTS (SELECT 1 FROM dbo.laundry_request WHERE total_charge IS NULL)
    THROW 51612, N'Rollback M6-MIG-001: con laundry_request chua dinh gia (total_charge NULL)', 1;
IF EXISTS (SELECT 1 FROM dbo.cleaning_task WHERE villa_id IS NULL)
    THROW 51613, N'Rollback M6-MIG-001: con cleaning_task cua phong spa (villa_id NULL)', 1;
IF EXISTS (SELECT 1 FROM dbo.laundry_request_item)
    THROW 51614, N'Rollback M6-MIG-001: laundry_request_item co du lieu — xuat ra file truoc khi go', 1;
GO

/* Phan C */
DROP INDEX IX_maintenance_villa_open ON dbo.maintenance_report;
ALTER TABLE dbo.maintenance_report DROP CONSTRAINT CK_maintenance_resolved, CK_maintenance_severity, CK_maintenance_status;
ALTER TABLE dbo.maintenance_report DROP CONSTRAINT FK_maintenance_resolver;
ALTER TABLE dbo.maintenance_report DROP COLUMN resolution_note, resolved_by_account_id, equipment_name;
GO

/* Phan B */
DROP INDEX IX_cleaning_assignee_open ON dbo.cleaning_task;
DROP INDEX UX_cleaning_open_room ON dbo.cleaning_task;
DROP INDEX UX_cleaning_open_villa ON dbo.cleaning_task;
ALTER TABLE dbo.cleaning_task DROP CONSTRAINT CK_cleaning_in_progress, CK_cleaning_completed, CK_cleaning_status, CK_cleaning_target;
ALTER TABLE dbo.cleaning_task DROP CONSTRAINT FK_cleaning_treatment_room;
ALTER TABLE dbo.cleaning_task DROP COLUMN treatment_room_id;
ALTER TABLE dbo.cleaning_task DROP CONSTRAINT FK_cleaning_villa;
ALTER TABLE dbo.cleaning_task ALTER COLUMN villa_id INT NOT NULL;
ALTER TABLE dbo.cleaning_task ADD CONSTRAINT FK_cleaning_villa FOREIGN KEY (villa_id) REFERENCES dbo.villa(villa_id);
GO

/* Phan A — laundry */
DROP TABLE dbo.laundry_request_item;
DROP INDEX IX_laundry_unbilled ON dbo.laundry_request;
DROP INDEX UX_laundry_submission ON dbo.laundry_request;
ALTER TABLE dbo.laundry_request DROP CONSTRAINT CK_laundry_billed_has_price, CK_laundry_delivered, CK_laundry_status,
      CK_laundry_billing, DF_laundry_billing, CK_laundry_turnaround, CK_laundry_service;
ALTER TABLE dbo.laundry_request DROP CONSTRAINT FK_laundry_line_item, FK_laundry_deliverer, FK_laundry_recorder;
ALTER TABLE dbo.laundry_request DROP COLUMN folio_line_item_id, billing_status, submission_id, delivered_by_account_id,
      delivered_at, recorded_by_account_id, turnaround, service_type;
ALTER TABLE dbo.laundry_request DROP CONSTRAINT CK_laundry_charge;
ALTER TABLE dbo.laundry_request ALTER COLUMN total_charge DECIMAL(18,2) NOT NULL;
ALTER TABLE dbo.laundry_request ADD CONSTRAINT CK_laundry_charge CHECK (total_charge >= 0);
GO

/* Phan A — minibar */
DROP INDEX IX_minibar_submission ON dbo.minibar_consumption;
DROP INDEX IX_minibar_unbilled ON dbo.minibar_consumption;
ALTER TABLE dbo.minibar_consumption DROP CONSTRAINT CK_minibar_billed_has_price, CK_minibar_billing, DF_minibar_billing,
      CK_minibar_category, DF_minibar_category;
ALTER TABLE dbo.minibar_consumption DROP CONSTRAINT FK_minibar_line_item, FK_minibar_recorder, FK_minibar_item;
ALTER TABLE dbo.minibar_consumption DROP COLUMN folio_line_item_id, billing_status, submission_id, recorded_by_account_id,
      item_category, item_code;
ALTER TABLE dbo.minibar_consumption DROP CONSTRAINT CK_minibar_price;
ALTER TABLE dbo.minibar_consumption ALTER COLUMN unit_price DECIMAL(18,2) NOT NULL;
ALTER TABLE dbo.minibar_consumption ADD CONSTRAINT CK_minibar_price CHECK (unit_price >= 0);
DROP TABLE dbo.ancillary_item;
GO

COMMIT TRANSACTION;
PRINT N'M6-MIG-001 rolled back.';
GO
```

> Rollback **code** không cần rollback DB: Module 6 cũ chỉ dùng cột của `resort.sql` gốc. Ngược lại, gỡ DB mà còn chạy code mới → `SchemaCapabilityProbe` tắt UC28 / UC30 / phòng spa (`M6-014`) sau khi restart, không lỗi 500.

### 12.3. Notification Protocol

| Thời điểm                                    | Người nhận                                  | Kênh                     | Template                                                           |
| ----------------------------------------------- | ---------------------------------------------- | ------------------------- | ------------------------------------------------------------------ |
| Ngay khi phát hiện                            | Nhóm G4                                       | Nhóm chat dự án        | "🚨 [M6] {mô tả} — villa {n}, mã {M6-xxx}, correlationId {id}" |
| Nếu ảnh hưởng hoá đơn (I5, ghi trùng)   | Module 5 Owner                                 | Nhóm chat + issue GitLab | Danh sách`room_booking_id` bị ảnh hưởng (Q-V3, Q-V5)        |
| Nếu villa bị gán sai khi đang khoá (BR-09) | Module 2 Owner, giảng viên (nếu đang demo) | Trực tiếp               | —                                                                 |

> Module 6 không xử lý dữ liệu cá nhân nhạy cảm → không có nghĩa vụ báo DPO / cơ quan quản lý theo NĐ 356/2025 cho sự cố của riêng Module 6.

### 12.4. Post-Incident Review

Hoàn thành trong **48 giờ** sau khi xử lý xong, theo mẫu `00-Policy/PHASE-3_TDS.md` §12.4 (Timeline, Root Cause — 5 Whys, Impact: số villa / số bản ghi tiêu thụ, Remediation, Prevention). Lưu trong MR sửa lỗi.

---

## 13. Kịch bản Kiểm thử Chi tiết

> **Policy (EDS v2.0 — Test Data):** mọi kịch bản dùng dữ liệu `SYNTHETIC` (fixture ở `GRANDHAVEN-M6-TDD-001` TDS-05). Danh sách đầy đủ, dữ liệu, mã test, Red Gate ở **`GRANDHAVEN-M6-TDD-001`**; mục này tóm tắt để tra nhanh.

### 13.1. Unit Tests (JUnit 5 + Mockito, không cần DB)

| TC               | Hàm được test                                   | Nội dung                                                                                                                                                                                               | Oracle                      |
| ---------------- | --------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------- |
| TC-UNIT-001      | `CleaningPriorityCalculator.classify()`           | Bảng §6.6.1 — 9 dòng, thứ tự ưu tiên điều kiện                                                                                                                                               | BR-08, L4, L5               |
| TC-UNIT-002      | `CleaningPriorityCalculator.ORDER`                | Sắp xếp lane → priority → claimable →`last_check_out_at` → `villa_number`                                                                                                                     | UC26 bước 3–4            |
| TC-UNIT-003      | `MaintenanceImpactPolicy.impactOf()`              | Critical/Major → OOO; Minor → OOS                                                                                                                                                                     | Data BR#14, L10             |
| TC-UNIT-004      | `MaintenanceLockPolicy.decide()` / `targetOf()` | Bảng §6.6.2 đầy đủ (6 front desk × 3 impact × 2 khách)                                                                                                                                         | BR-09, L11, ADR-M6-003      |
| TC-UNIT-005      | Enum trạng thái                                   | `CleaningTaskStatus.canTransitionTo` (bảng §6.7.1), `fromDbValue("In Progress")` không ném lỗi, giá trị lạ ném lỗi                                                                        | Coding-Convention §6.6     |
| TC-UNIT-006      | `CleaningChecklist`                               | Mục theo loại việc;`missing()`                                                                                                                                                                     | UC27 bước 2, L8           |
| TC-UNIT-007      | `ConsumptionLineValidator`                        | Gộp dòng trùng mã; biên số lượng 0/1/50/51; mã ngừng bán; sai loại; tổng giặt 200/201                                                                                                     | UC28, UC30                  |
| TC-UNIT-008      | `MoneyParameterGuard`                             | `price`, `Unit_Price`, `total-charge`, `AMOUNT` → `M6-012`; `quantity`, `itemCode` → qua                                                                                                | D-HK                        |
| TC-UNIT-009…012 | `HousekeepingServiceImpl`                         | Nhận việc (4 nhánh lỗi + idempotent + claim Pending), hoàn tất (EF27-1 cả hai nhánh, CAS 0), audit không lộ ghi chú                                                                          | UC26, UC27                  |
| TC-UNIT-013…014 | `MaintenanceServiceImpl`                          | Báo hỏng: khoá ngay / nâng mức / khoá hoãn /`arrivalAffected`; resolve: mở khoá về `Expected Arrival` vs `Vacant`, hạ mức, task `Pending`                                           | UC29, AF29-1                |
| TC-UNIT-015…016 | `ConsumptionServiceImpl`                          | Không có kỳ lưu trú → `M6-002`; kỳ lưu trú không `Checked-In` → `M6-010`; folio không `Open` → `M6-011`; gửi lặp → không ghi; **model ghi xuống DAO không có giá** | UC28, UC30, D-HK            |
| TC-UNIT-017      | Kiến trúc (reflection + quét import)             | DTO / model Module 6 không có trường tiền / dữ liệu khách; service không import DAO cấm                                                                                                       | ADR-M6-001, ADR-M6-007, L23 |
| TC-UNIT-018      | `NightAuditJob`                                   | Idempotent theo audit; thiếu`SYSTEM` → tắt; gọi sweeper                                                                                                                                           | Data BR#12                  |
| TC-UNIT-019      | `MaintenanceLockSweeper`                          | Chỉ khoá / nâng mức, không mở khoá                                                                                                                                                               | ADR-M6-004                  |
| TC-UNIT-020      | `HousekeepingTx`                                  | Ánh xạ 1205 / 1222 / 2601 / 547 / khác                                                                                                                                                               | §10                        |

### 13.2. Integration Tests (SQL Server `TheGrandHaven_Test` + `M6-MIG-001`)

| TC         | Nội dung                                                                                                                                                                                                                                                   | Oracle                 |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------- |
| TC-INT-001 | ⭐ 10 luồng cùng nhận villa V-112 → đúng 1 thành công, 9`M6-004`; Q-V1 = 0                                                                                                                                                                        | ADR-M6-002, I1         |
| TC-INT-002 | Q-DASH-VILLA trên dữ liệu thật: HIGH cho villa trả phòng sáng nay có khách đến hôm nay (G-14b);`Departure` vào hàng chờ; OOO vào `LOCKED`                                                                                               | BR-08, L4              |
| TC-INT-003 | ⭐ Báo hỏng và hoàn tất đồng thời cùng villa → không bao giờ kết thúc ở`Clean` + báo cáo mở (I4)                                                                                                                                        | BR-09, EF27-1          |
| TC-INT-004 | Q-DASH-SPA: phòng có phiên`Completed` sau lần dọn cuối xuất hiện; phòng `Maintenance` không                                                                                                                                                   | L6                     |
| TC-INT-005 | UC27 end-to-end: task`Completed`, villa `Clean`, audit 1 dòng; villa đã `Clean` sẵn (lễ tân đánh dấu) → `alreadyClean`                                                                                                                    | UC27, ADR-M6-003       |
| TC-INT-006 | ⭐ UC28 gửi trùng`submissionId` 5 lần song song → đúng 1 tập bản ghi và đúng 1 dòng `folio_line_item`; `unit_price` = giá resort, `billing_status = 'Billed'`, `folio_line_item_id` ≠ NULL                                          | ADR-M6-005, ADR-M6-001 |
| TC-INT-007 | Khoá hoãn: báo hỏng villa`Occupied` → front desk giữ nguyên; checkout (giả lập M5) → sweeper khoá `Out of Service` trong lần chạy kế tiếp                                                                                                | L11                    |
| TC-INT-008 | AF29-1: resolve báo cáo duy nhất →`Expected Arrival` (có khách đến) / `Vacant`; `Dirty`; 1 task `Pending Post-Maintenance Clean`; còn báo cáo khác → vẫn khoá, hạ `OOO → OOS`                                                    | AF29-1, L12            |
| TC-INT-009 | UC30: phiếu + dòng loại đồ;`item_count = SUM`; `total_charge IS NULL`; deliver CAS 2 luồng → 1 thành công                                                                                                                                      | UC30, L18              |
| TC-INT-010 | Folio chuyển `Finalized` giữa lúc mở form và lúc gửi → `M6-011`, không ghi                                                                                                                                                                     | L15                    |
| TC-INT-011 | `NightAuditJob` chạy 2 lần cùng đêm → lần 2 bỏ qua; chỉ villa `Occupied + Clean` đổi                                                                                                                                                         | Data BR#12             |
| TC-INT-012 | M6-MIG-001 trên bản sao DB rỗng → kiểm tra §5.2.4; rollback §12.2 đưa schema về đúng`resort.sql`; rollback khi có giá NULL → THROW 51611                                                                                                   | DEP-M6-1…3            |
| TC-INT-013 | Hợp đồng với Module 5: `FolioLineItemDao.insert` + `updateFolioTotals` cộng đúng `balance_due` / `total_minibar`; Module 5 chỉ đọc `folio_line_item`; `CK_minibar_billed_has_price` chặn `Billed` không giá / không dòng folio | ADR-M6-001, DEP-M6-4   |

### 13.3. E2E / Security Tests

| TC         | Nội dung                                                                                                                                                     | Oracle                  |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------- |
| TC-E2E-001 | Luồng Screen Flow: Staff Login → Housekeeper Dashboard → Cleaning Task → hoàn tất → villa hiện "sẵn sàng" ở trang lễ tân (M2)                    | UC26, UC27, Screen Flow |
| TC-E2E-002 | IDOR: Hoa mở / hoàn tất task của Elena →`M6-002` / `M6-003`; Manager hoàn tất được                                                              | §16                    |
| TC-E2E-003 | Phân quyền: Lễ tân xem dashboard (200, không có nút) nhưng`POST` → `M6-003`; Guest / Chef / Therapist → 403; thiếu `_csrf` → 403 `M1-019` | §16, L22               |
| TC-E2E-004 | SQLi + XSS: mô tả hỏng`<script>` hiện escape; `villaId=1 OR 1=1` → `M6-001`                                                                        | Coding-Convention §9   |
| TC-E2E-005 | Không lộ dữ liệu khách: HTML các trang Module 6 không chứa tên / email / quốc tịch / dị ứng của khách FX                                       | ADR-M6-007              |
| TC-E2E-006 | ⭐ HTML form không có `<input>` nhập giá (đơn giá / thành tiền chỉ hiển thị); POST có `price` → `M6-012`                                  | ADR-M6-001              |
| TC-E2E-007 | Báo hỏng villa có khách đến hôm nay → trang lễ tân (M2) không cho chọn villa đó khi check-in                                                    | BR-09, UC29 bước 5    |
| TC-E2E-008 | F5 / bấm lại sau khi ghi minibar → không có bản ghi mới (PRG +`submissionId`)                                                                        | ADR-M6-005              |

---

## 14. Phương pháp Xác minh

### 14.1. Database Inspection

```sql
-- Q-V1: villa co > 1 task mo (I1) — ky vong 0 dong
SELECT villa_id, COUNT(*) AS open_tasks
FROM   cleaning_task WHERE status IN (N'Pending', N'In Progress') AND villa_id IS NOT NULL
GROUP BY villa_id HAVING COUNT(*) > 1;

-- Q-V2: villa con bao cao mo nhung van ban duoc (I3) — ky vong 0 dong (chay > lockSweepMinutes sau thao tac cuoi)
SELECT v.villa_id, v.villa_number, v.front_desk_status
FROM   villa v
WHERE  v.front_desk_status IN (N'Vacant', N'Expected Arrival')
  AND  EXISTS (SELECT 1 FROM maintenance_report mr WHERE mr.villa_id = v.villa_id AND mr.status <> N'Resolved');

-- Q-V3: ghi trung submission (ADR-M6-005) — ky vong 0 dong
SELECT submission_id, item_code, COUNT(*) FROM minibar_consumption
WHERE  submission_id IS NOT NULL GROUP BY submission_id, item_code HAVING COUNT(*) > 1;

-- Q-V4: ban ghi tieu thu gan phong chua tung Checked-In (I6) — ky vong 0 dong
SELECT mc.consumption_id FROM minibar_consumption mc JOIN room_booking rb ON rb.room_booking_id = mc.room_booking_id
WHERE  rb.check_in_actual IS NULL OR mc.recorded_at < rb.check_in_actual;

-- Q-V5: ADR-M6-001 — ban ghi Billed phai co day du gia va folio_line_item_id hop le (ky vong 0 dong loi)
SELECT N'minibar' AS src, consumption_id AS id FROM minibar_consumption
WHERE  billing_status = N'Billed' AND (unit_price IS NULL OR folio_line_item_id IS NULL)
UNION ALL
SELECT N'laundry', laundry_id FROM laundry_request
WHERE  billing_status = N'Billed' AND (total_charge IS NULL OR folio_line_item_id IS NULL);

-- Q-V6: thao tac ghi cua Module 6 khong co audit — ky vong 0 dong (vi du cho cleaning_task hoan tat hom nay)
SELECT ct.task_id FROM cleaning_task ct
WHERE  ct.status = N'Completed' AND ct.completed_at >= CAST(SYSDATETIME() AS DATE)
  AND  NOT EXISTS (SELECT 1 FROM audit_log al WHERE al.entity_affected = N'cleaning_task'
                   AND al.details LIKE N'%"taskId":' + CAST(ct.task_id AS NVARCHAR(20)) + N'[,}]%');

-- Q-V7: villa Clean nhung con bao cao mo va duoc chuyen Clean SAU khi bao cao duoc tao (I4) — ky vong 0 dong
SELECT ct.task_id, ct.villa_id FROM cleaning_task ct
JOIN   maintenance_report mr ON mr.villa_id = ct.villa_id
WHERE  ct.status = N'Completed' AND ct.completed_at > mr.reported_at
  AND  (mr.resolved_at IS NULL OR ct.completed_at < mr.resolved_at);
```

### 14.2. Log Verification

```bash
# Khong co mo ta hong / ghi chu / ten khach trong log Tomcat
grep -riE "HVAC|chay nuoc|<script>|Peter Booker|peter.booker@guest.test" $CATALINA_BASE/logs/ | grep -i housekeeping
# Expected: khong co ket qua

# Khong co tien trong log Module 6
grep -riE "price|amount|total_charge|VND" $CATALINA_BASE/logs/ | grep -iE "housekeeping|M6-"
# Expected: khong co ket qua

# Moi loi M6-015 co correlationId
grep -E "M6-015" $CATALINA_BASE/logs/catalina.*.log | grep -vc "correlationId="
# Expected: 0
```

### 14.3. Red Gate — xác minh test thực sự kiểm tra

> Sau khi test xanh, **cố ý phá** từng điểm dưới đây; test tương ứng phải đỏ lại. Không đỏ → test vô dụng, viết lại (chi tiết ở `GRANDHAVEN-M6-TDD-001` §5.1).

| Phá                                                                       | Test phải đỏ         |
| -------------------------------------------------------------------------- | ----------------------- |
| Bỏ Q-LOCK-VILLA khỏi`startTask()`                                      | TC-INT-001              |
| Bỏ kiểm tra`countOpenByVilla` trong `completeTask()`                 | TC-UNIT-011, TC-INT-003 |
| `has_arrival_today` chỉ dựa `front_desk_status = 'Expected Arrival'` | TC-INT-002 (ca G-14b)   |
| Ghi `unit_price = 0.00` thay vì đơn giá resort                       | TC-INT-006, Q-V5        |
| Bỏ `folioLineItemDao.insert()` khỏi `recordMinibar()`                | TC-INT-006, Q-V5        |
| Bỏ`MoneyParameterGuard`                                                 | TC-UNIT-008, TC-E2E-006 |
| Bỏ khoá`room_booking` trước kiểm tra `submissionId`               | TC-INT-006              |
| `MaintenanceLockSweeper` gọi `UNLOCK`                                 | TC-UNIT-019             |
| Bỏ chốt audit trong`NightAuditJob`                                     | TC-INT-011              |
| Đổi front desk villa`Occupied` sang `Out of Order`                   | TC-UNIT-004, TC-INT-007 |

---

## 15. Mẫu thử thực tế

> Dữ liệu theo fixture `GRANDHAVEN-M6-TDD-001` TDS-05 (ngày giả lập 21/10/2026 10:30, giờ VN). `$H` = cookie phiên Housekeeper Elena Vo (51), `$R` = cookie lễ tân Rita (61), `$CSRF` / `$CSRF_R` = token tương ứng.

### 15.1. Dashboard sáng 21/10

```bash
curl -s -b "$H" http://localhost:8080/TheGrandHaven/housekeeping/dashboard
# Expected (200): HIGH: V-113 (tra phong 08:10, khach den hom nay — G-14b), V-112 (Vacant/Dirty, khach den hom nay)
#                 MEDIUM: V-115 (tra phong 20/10 11:00) truoc V-116 (21/10 09:30); LOW: V-114 (stayover)
#                 Cho tra phong: V-117 (Departure); Dang khoa: V-118 (#70 OOO), V-122 (#72 OOS)
```

### 15.2. Nhận và hoàn tất V-112

```bash
curl -s -b "$H" -X POST .../housekeeping/tasks/start -d "villaId=12&_csrf=$CSRF" -o /dev/null -w "%{redirect_url}\n"
# Expected: .../housekeeping/tasks/detail?taskId=<moi>
curl -s -b "$H" -X POST .../housekeeping/tasks/complete -d "taskId=<moi>&checked=BED_LINEN&...(du 7 muc)&_csrf=$CSRF" -o /dev/null -w "%{redirect_url}\n"
# Expected: .../housekeeping/dashboard?completed=<moi> ; SELECT housekeeping_status FROM villa WHERE villa_id = 12 → Clean
```

### 15.3. Ghi minibar có kèm giá (bị từ chối)

```bash
curl -s -b "$H" -X POST .../housekeeping/minibar \
     -d "submissionId=$(uuidgen)&villaId=14&itemCode=MB-COCONUT-WATER&quantity=2&unitPrice=3.50&_csrf=$CSRF"
# Expected: 400, chuoi "M6-012" "chi ghi so luong"; SELECT COUNT(*) FROM minibar_consumption khong doi
```

### 15.4. Ghi minibar hợp lệ, gửi 2 lần

```bash
SUB=$(uuidgen)
for i in 1 2; do curl -s -b "$H" -X POST .../housekeeping/minibar \
  -d "submissionId=$SUB&villaId=14&itemCode=MB-COCONUT-WATER&quantity=2&itemCode=MB-ARTISAN-SNACK&quantity=1&_csrf=$CSRF" -o /dev/null; done
# Expected: SELECT item_code, quantity, unit_price, billing_status, folio_line_item_id FROM minibar_consumption WHERE submission_id = '$SUB'
#   MB-COCONUT-WATER 2 <unit_price resort> Billed <folio_line_item_id>
#   MB-ARTISAN-SNACK 1 <unit_price resort> Billed <cung folio_line_item_id>   (dung 2 dong, khong phai 4; 1 dong folio_line_item source_module 'M6')
```

### 15.5. Báo hỏng villa có khách đến hôm nay

```bash
curl -s -b "$H" -X POST .../housekeeping/maintenance \
     -d "villaId=12&equipmentName=HVAC+unit&description=Khong+lam+lanh+chay+nuoc&severity=CRITICAL&_csrf=$CSRF" -o /dev/null -w "%{redirect_url}\n"
# Expected: .../housekeeping/maintenance?created=<id> ; villa 12 front_desk_status = 'Out of Order'
#           banner "co khach den hom nay — bao le tan doi villa"
```

### 15.6. Lễ tân thử ghi

```bash
curl -s -b "$R" -X POST .../housekeeping/tasks/start -d "villaId=14&_csrf=$CSRF_R" -w "%{http_code}\n" -o /dev/null
# Expected: 403 (M6-003) ; GET /housekeeping/dashboard voi $R → 200, khong co nut "Nhan viec"
```

---

## 16. Bảng tổng hợp phân quyền

> Nguyên tắc **Least Privilege**. Tầng 1 = `AuthorizationRules` (M1 §9.1), tầng 2 = `StaffWriteGuard` trong Servlet + điều kiện SQL (người giữ task). Role theo `RoleName` (M1 §8.4): `MANAGER` = role DB `Admin`.

| Endpoint                                                                  | `GUEST` | `RECEPTIONIST` | `THERAPIST` | `CHEF` |                   `HOUSEKEEPER`                   |             `MANAGER`             |
| ------------------------------------------------------------------------- | :-------: | :--------------: | :-----------: | :------: | :--------------------------------------------------: | :----------------------------------: |
| `GET /housekeeping/dashboard`                                           |  ❌ 403  |   ✅ chỉ xem   |    ❌ 403    |  ❌ 403  |                          ✅                          |                  ✅                  |
| `POST /housekeeping/tasks/start`                                        |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    |                          ✅                          |                  ✅                  |
| `GET/POST /housekeeping/tasks/*` (detail, complete)                     |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    |         ✅**Own** (người giữ task)         |                ✅ All                |
| `GET/POST /housekeeping/minibar*`                                       |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    |                          ✅                          |                  ✅                  |
| `GET /housekeeping/maintenance`                                         |    ❌    |   ✅ chỉ xem   |      ❌      |    ❌    |                          ✅                          |                  ✅                  |
| `GET /housekeeping/maintenance/new`, `POST /housekeeping/maintenance` |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    |                          ✅                          |                  ✅                  |
| `POST /housekeeping/maintenance/start-work`, `/resolve`               |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    | ✅*(nhân viên buồng phòng & bảo trì — L12)* |                  ✅                  |
| `GET/POST /housekeeping/laundry*`                                       |    ❌    |   ❌`M6-003`   |      ❌      |    ❌    |                          ✅                          |                  ✅                  |
| `FolioLineItemDao` / `LaundryPricingDao` (không phải URL)           |    —    |        —        |      —      |    —    |                          —                          | Chỉ `ConsumptionServiceImpl` gọi |

**Chú thích:** ✅ = được phép · ❌ = từ chối (403 ở tầng 1, hoặc `M6-003` ở tầng 2) · `Own` = chỉ task do chính mình giữ (`assigned_account_id = accountId`).

### Ma trận truy cập dữ liệu (BR-03, ADR-M6-007)

| Dữ liệu                                           |         Housekeeper         | Lễ tân (trên màn hình M6) |    Manager    |
| --------------------------------------------------- | :-------------------------: | :----------------------------: | :------------: |
| Số villa, loại villa, trạng thái 2 chiều       |             ✅             |               ✅               |       ✅       |
| Ngày nhận / trả phòng của phòng đang ở      |             ✅             |               ✅               |       ✅       |
| Tên / email / quốc tịch / giấy tờ khách       |  ❌ (không có trong DTO)  |    ❌ (dùng màn hình M2)    |       ❌       |
| Dữ liệu sức khoẻ, dị ứng                      |             ❌             |               ❌               |       ❌       |
| Giá, thành tiền minibar / giặt ủi              | ❌ (không tồn tại ở M6) |         ❌ (xem ở M5)         | ❌ (xem ở M5) |
| Tên nhân viên nhận việc / báo hỏng / xử lý |             ✅             |               ✅               |       ✅       |
| Mô tả hỏng hóc                                  |             ✅             |               ✅               |       ✅       |

---

## 17. AI Prompt Constraints

### 17.1 Constraint Summary Table

| #  | Constraint                                                                                                                                                                                                                                                                                                                      | Source (ADR/BR)                     | Last Verified |
| -- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------- | ------------- |
| C1 | PHẢI tách 4 layer:`controller.housekeeping` (Servlet) → `service` (interface) + `service.impl` → `dao` + `dao.impl` (chỉ `PreparedStatement`) → `model`. Servlet không import `java.sql.*`, DAO, Model. Mỗi Servlet một UC (§9.1)                                                                     | ADR-001#1, #2, #8                   | 2026-10-07    |
| C2 | Housekeeper **KHÔNG** nhập giá tay từ form client (tránh gian lận, M6-012); Backend tự động tra đơn giá resort (`ancillary_item` / `laundry_pricing`) và lập tức sinh dòng `folio_line_item` (`source_module = 'M6'`), gắn `billing_status = 'Billed'`. Module 5 đọc tổng hợp khi checkout | ADR-M6-001 (Amended 2026-10-25)     | 2026-10-25    |
| C3 | Mọi thay đổi trạng thái villa: khoá`InventoryLockDao.lockVilla()` trước, rồi `VillaDao.compareAndSet*()` theo bảng ADR-M6-003; không chuyển `Occupied` / `Departure`; không đổi front desk khi villa có khách                                                                                          | ADR-M6-003, ADR-M6-004, BR-09       | 2026-10-07    |
| C4 | Identity lấy từ`SessionUser.from(request)` (M1); ghi DB bằng `accountId` trong session, **không** nhận `accountId` / `assignedAccountId` / `roomBookingId` từ form (UC28/UC30 suy `room_booking_id` từ `villaId` qua Q-STAY-BY-VILLA)                                                                | M1 §8.4, §16                      | 2026-10-07    |
| C5 | Phân quyền 2 tầng: rule`/housekeeping/` (M1) + `StaffWriteGuard` cho mọi `POST` (`HOUSEKEEPER`, `MANAGER`); hoàn tất task chỉ người giữ task hoặc `MANAGER` (điều kiện SQL ở Q-TASK-COMPLETE)                                                                                                        | ADR-001#5, §16                     | 2026-10-07    |
| C6 | Dashboard tính từ Q-DASH-VILLA / Q-DASH-SPA +`CleaningPriorityCalculator` (bảng §6.6.1); task tạo khi nhận việc; tối đa 1 task mở / villa                                                                                                                                                                           | ADR-M6-002, BR-08                   | 2026-10-07    |
| C7 | Không join`guest_profile`, `health_profile`, `residence_declaration`, `consent_record`; DTO không có dữ liệu khách                                                                                                                                                                                                | ADR-M6-007, BR-03                   | 2026-10-07    |
| C8 | Thời gian chỉ qua`java.time.Clock` tiêm vào; `LocalDate` / `LocalDateTime`; job idempotent theo `audit_log` `NIGHT_AUDIT`                                                                                                                                                                                         | ADR-M6-006, Coding-Convention §5.3 | 2026-10-07    |
| C9 | Ghi tiêu thụ: khoá`room_booking` → kiểm tra lại `Checked-In` + folio `Open` → kiểm tra `submissionId` → INSERT; PRG sau POST                                                                                                                                                                                   | ADR-M6-005, L15                     | 2026-10-07    |

### 17.2 Constraint Injection Block (Copy-Paste vào AI Prompt)

```
[CONSTRAINT BLOCK — Module 6: Housekeeping & Villa Operations]
Theo TDS GRANDHAVEN-M6-IMP-001 va ADR-001, ADR-M6-001…007:

1. Tach 4 layer Controller (Servlet, package com.grandhaven.controller.housekeeping) → Service (interface + impl) → DAO
   (interface + impl, chi PreparedStatement, SQL nguyen van §5.2.3) → Model (1 bang = 1 class). Servlet khong import java.sql,
   DAO, Model. Moi Servlet chi phuc vu 1 UC theo bang §9.1.
2. HOUSEKEEPER KHONG NHAP GIA TAY (ADR-M6-001 Amended): Chan moi tham so price/amount gui tu client (M6-012).
   Backend ConsumptionServiceImpl tu dong tra gia resort (ancillary_item / laundry_pricing), tinh tong tien va sinh
   folio_line_item tuc thi (source_module = 'M6'), set billing_status = 'Billed'. Module 5 chi doc folio_line_item de tong hop checkout.
3. Doi trang thai villa: InventoryLockDao.lockVilla() truoc, roi VillaDao.compareAndSetFrontDesk/Housekeeping theo
   bang ADR-M6-003. Khong chuyen Occupied/Departure. Villa co khach → khong doi front desk (khoa hoan, sweeper ap sau).
4. Identity tu SessionUser (M1). Khong nhan accountId, roomBookingId, assignedAccountId tu form.
5. Phan quyen 2 tang: AuthorizationRules "/housekeeping/" (M1) + StaffWriteGuard (HOUSEKEEPER, MANAGER) cho moi POST;
   hoan tat task: chi nguoi giu task hoac MANAGER (dieu kien trong Q-TASK-COMPLETE).
6. Dashboard tinh dong (Q-DASH-VILLA, Q-DASH-SPA + CleaningPriorityCalculator bang §6.6.1). Task tao khi nhan viec.
7. Khong join guest_profile, health_profile, residence_declaration, consent_record. DTO khong co du lieu khach.
8. Thoi gian qua java.time.Clock tiem vao; LocalDate/LocalDateTime; khong java.util.Date.
9. Ghi tieu thu: khoa room_booking → kiem tra lai Checked-In + folio Open → kiem tra submissionId → INSERT; PRG.

[CONTEXT BLOCK]
- Bounded Context: Rooms Division — Housekeeping & Engineering
- Data Classification: Internal (khong PII khach, khong suc khoe, khong tien)
- Compliance: ND 356/2025 (toi thieu hoa), AHLA (checklist)
- Existing interfaces: §8.1 Service Interface + §8.2 DAO Interface (gom hop dong M1, M2 duoc goi)
- Error codes: §10 (M6-001…M6-017)
- Auth matrix: §16

[TASK BLOCK]
Implement {feature/method} thoa man constraints tren.
Output phai tuan thu §8 Interface Specification.
Tests phai cover §13 Test Scenarios va GRANDHAVEN-M6-TDD-001.
```

### 17.3 Constraint Quality Checklist

- [X] Mỗi constraint traceable về ADR hoặc BR cụ thể
- [X] Không có constraint generic
- [X] Mỗi constraint có `Last Verified` date ≤ 2 sprints
- [X] Constraint block có ≥ 3 constraints cụ thể (9)
- [X] Constraint block reference §8 Interface
- [X] Constraint block reference §16 Auth Matrix
- [ ] Module 5 Owner đã xác nhận C2 / DEP-M6-4 *(cần trước khi merge)*

### 17.4 Anti-Pattern Detection (cho AI-Generated Code từ Block này)

| AP-ID                  | Anti-Pattern          | Dấu hiệu                                                                                                                                                                               | Hành động                      |
| ---------------------- | --------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| AP-AI-001              | Unconstrained Gen     | Code không match C1–C9 (ví dụ Servlet có`PreparedStatement`)                                                                                                                      | Reject — inject lại constraints |
| AP-AI-003              | Implicit Decision     | Code tự tra giá / ghi `folio_line_item` ngoài `ConsumptionServiceImpl` (UC28, UC30), tự tạo task bằng job, tự mở khoá trong sweeper, tự đổi `Occupied → Out of Order` | Reject — ngược ADR-M6-001…004 |
| AP-AI-005              | Hallucinated Contract | Import `FolioLineItemDao` trong service Module 6 ngoài `ConsumptionServiceImpl`; gọi `SpaSessionService.createBooking()`; dùng `VILLA.Physical_Status`                        | Reject — chỉ dùng §8          |
| AP-AI-006*(riêng M6)* | Money Leak            | Controller / Service nhận tham số `price` / `amount` / `total` do client gửi; hoặc JSP Module 6 có `<input>` nhập giá                                                     | Reject — ADR-M6-001              |

---

## PHỤ LỤC

### A. Glossary

| Thuật ngữ                            | Định nghĩa                                                                                                                                                                                                          |
| -------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| D-HK                                   | Yêu cầu ban đầu (2026-10-07), đã chuẩn hóa bởi ADR-M6-001: Housekeeper không nhập giá tay; Backend tự tra giá và sinh folio_line_item                                                                   |
| Stayover Service                       | Dọn phòng cho villa khách đang ở (`Occupied` + `Dirty` sau Night Audit)                                                                                                                                       |
| Departure Clean                        | Dọn villa sau khi khách trả phòng (`Vacant` + `Dirty`)                                                                                                                                                         |
| Post-Maintenance Clean                 | Dọn villa sau khi kỹ thuật viên xử lý xong bảo trì (AF29-1)                                                                                                                                                    |
| OOO / OOS                              | Out of Order (rút khỏi kho bán) / Out of Service (không gán hôm nay) — Data BR#14                                                                                                                               |
| Khoá hoãn                            | Báo cáo bảo trì của villa đang có khách; khoá áp dụng khi villa về`Vacant` (L11)                                                                                                                         |
| `Unbilled` / `Billed` / `Waived` | Trạng thái tính tiền của bản ghi tiêu thụ; Module 6 ghi `Billed` ngay khi tạo bản ghi (cùng transaction với `folio_line_item`); `Unbilled` / `Waived` chỉ còn ở bản ghi cũ trước ADR-M6-001 |
| `submissionId`                       | UUID của một lần gửi form ghi tiêu thụ — chống ghi trùng (ADR-M6-005)                                                                                                                                         |
| CAS                                    | Compare-and-set:`UPDATE … WHERE <cột> = <giá trị cũ>`                                                                                                                                                           |
| Par quantity                           | Số lượng chuẩn của một mặt hàng minibar trong villa (`default_par_qty`)                                                                                                                                      |
| Night Audit                            | Job cuối ngày đánh dấu villa có khách là`Dirty` (Data BR #12)                                                                                                                                                |
| Red Gate                               | Bước xác minh test FAIL với stub trước khi implement (CASE 2.0)                                                                                                                                                  |

### B. Tài liệu tham chiếu

| Document               | Path                                                                                                                                                                 |
| ---------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Use Case Specification | `02-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md` §8, §9, §10                                                                                  |
| Đề bài              | `02-Requirement/ISP392-HOS-04.md`                                                                                                                                  |
| Business Rules         | `02-Requirement/Business_Rules.md`                                                                                                                                 |
| Screen Flow            | `03-Design/Screen Flow (1).drawio`                                                                                                                                 |
| Database               | `03-Design/Database/resort.sql`                                                                                                                                    |
| ADR-001                | `03-Design/ADR-001_MVC-Pattern.md`                                                                                                                                 |
| Coding Convention v2.1 | `03-Design/Coding-Convention.md`                                                                                                                                   |
| EDS template           | `00-Policy/PHASE-3_TDS.md`                                                                                                                                         |
| Test Spec (đi kèm)   | `04-Implement/Module 6 Specificate/GRANDHAVEN-M6-IMP-001/GRANDHAVEN-M6-TDD-001_Test-Specification.md`                                                              |
| Module 1 / 2 / 5 TDS   | `04-Implement/Module 1 Specificate/GRANDHAVEN-M1-IMP-001/…`, `Module 2 Specificate/GRANDHAVEN-M2-IMP-001/…`, `Module 5 Specificate/GRANDHAVEN-M5-IMP-001/…` |
| Bản nháp UC Module 6 | `04-Implement/Module 6 Specificate/Module 6 Specification/UC-Module6-Specification.md`                                                                             |
| ERD Specification      | `02-Requirement/Entities Relationship Diagram/ERD_Specification.md`                                                                                                |

### C. Danh sách GAP (cần BA / Operations / giảng viên trả lời)

| ID        | Câu hỏi                                                                                                                                                                                                                                         | Ảnh hưởng                  | Tạm áp dụng                                                                                                             |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| GAP-M6-01 | Có lưu giờ đến dự kiến của khách không? (UC26 "within 2 hours")                                                                                                                                                                         | Xếp HIGH theo giờ           | HIGH = khách đến trong ngày (L4)                                                                                       |
| GAP-M6-02 | Villa có thuộc khu (Beachfront, Hillside…) không? Ai quản lý cột`villa.zone`?                                                                                                                                                            | AF26-1 lọc theo khu          | Lọc theo loại villa (L20)                                                                                                |
| GAP-M6-03 | Có cần quản lý tồn kho minibar theo villa và luồng bổ sung hàng không?                                                                                                                                                                  | UC28 postcondition 3          | Ngoài phạm vi; chỉ hiện par quantity (L16)                                                                             |
| GAP-M6-04 | Kênh báo cho đội bảo trì (email / SMS / nhóm chat)? Địa chỉ nhận?                                                                                                                                                                      | UC29 bước 6                 | Maintenance Queue trong ứng dụng (L13)                                                                                   |
| GAP-M6-05 | Nội dung checklist chuẩn và thời gian dọn ước tính theo loại việc                                                                                                                                                                       | UC27 bước 2, UC26 bước 4  | Giá trị mặc định §8.3 (cấu hình được)                                                                           |
| GAP-M6-06 | Danh sách loại đồ giặt (garment categories)                                                                                                                                                                                                  | UC30 bước 2                 | Enum`GarmentCategory` §8.3                                                                                              |
| GAP-M6-07 | Ai quản trị danh mục`ancillary_item` (màn hình)? Bảng giá thuộc Module 5 dạng gì?                                                                                                                                                     | UC28, DEP-M6-5                | Seed bằng SQL; đơn giá nằm ở `ancillary_item.unit_price` / `laundry_pricing` do Operations cập nhật (DEP-M6-5) |
| GAP-M6-08 | Đồng bộ UC28 bước 3–5, UC30 bước 2–4 với BR-10 & Data BR#7 theo ADR-M6-001 Amended (Module 6 tự động sinh FolioLineItem tức thì, Module 5 tổng hợp)                                                                              | Đã chuẩn hóa kiến trúc  | ADR-M6-001 (Amended 2026-10-25) là nguồn sự thật duy nhất khớp với codebase Java                                    |
| GAP-M6-09 | Từ chối đơn giá `<= 0` / `null` khi ghi UC28 / UC30 theo ADR-M6-001: dùng mã lỗi nào? (`M6-015` đang là lỗi hệ thống 500)                                                                                                     | Doanh thu minibar / giặt ủi | Code hiện chưa từ chối: minibar gán `0.00` khi thiếu giá; cần bổ sung nhánh từ chối + test                   |
| GAP-M6-10 | Villa `Checked-In` nhưng chưa có `folio` (`folioId <= 0`): code bỏ qua dòng folio nhưng vẫn gán `Billed` với `folio_line_item_id` NULL → vi phạm `CK_minibar_billed_has_price` (INSERT lỗi, trả `M6-015`)              | UC28 / UC30                   | Nên từ chối sớm bằng lỗi nghiệp vụ trước khi INSERT; cần Module 5 xác nhận folio được tạo lúc nào       |
| GAP-M6-11 | Thống nhất mã lỗi UC28 / UC30 giữa §10 và code: code dùng `M6-002`, `M6-010` (không còn `Checked-In`), `M6-011` (folio không `Open`, trùng mã với "báo cáo bảo trì sai trạng thái"); `M6-009` chưa được dùng | Nhất quán mã lỗi          | Tài liệu ghi theo code hiện tại                                                                                        |

---

*End of GRANDHAVEN-M6-IMP-001 — Technical Specification v1.0*
