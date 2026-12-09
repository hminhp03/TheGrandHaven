# TEST-DRIVEN DEVELOPMENT SPECIFICATION
# Module 3 — Spa & Therapy Scheduling Engine (CORE 1)

**Document ID:** `GRANDHAVEN-M3-TDD-003`
**Version:** `3.8`
**Date:** `2026-11-16`
**Status:** `Draft`
**Standard:** ISO/IEC/IEEE 29119-3:2021 — Test Documentation
**Author:** `Võ Quang Trường — soạn thảo`
**Reviewed by:** `[ ] Pending — Team Lead G4`
**DPO Sign-off:** `[ ] Pending`
**Approved by:** `[ ] Pending`
**Classification:** `Internal — Confidential`

**References:**

- `GRANDHAVEN-M3-IMP-003_Technical-Specification.md` — đặc tả kỹ thuật v3.8 (cùng thư mục). Mọi "§" trong tài liệu này trỏ về file đó, trừ khi ghi khác.
- `02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md` §5 — UC11–UC15; §10 BR-01…BR-11
- `02-Requirement/Docs-Requirement/Business_Rules.md` — Data BR #2, #3, #4, #5, #6, #9
- `02-Requirement/Activity Diagram/AD_Module3/` (AD 3.1–3.7)
- `03-Design/Database/resort.sql` (47 bảng, kiểm tra `THROW 51001`; bản ở commit `2bd0764`; v3.2 thêm khối SYNC `[S22]` — 10 cột `outcome_*` / `cancel*` của `spa_session`; v3.8 thêm khối `[S23]` — cột `couple_group_id` và index `IX_spa_session_couple` cho Massage đôi)
- `03-Design/ADR-001_MVC-Pattern.md`, `03-Design/Coding-Convention.md`
- Code và test được đối chiếu: `05-Development/TheGrandHeaven-Merged/` — nhánh `module-1-and-2`, commit `2bd0764` (2026-11-01); v3.2 đối chiếu thêm thư mục làm việc ngày 2026-11-03 (sau gói A / B / C, chưa commit)
- Nghị định 356/2025/NĐ-CP — dữ liệu sức khoẻ

> **Quy ước TDD:** viết test (`*Test.java`) → chạy → xác nhận FAIL 🔴 → implement → PASS 🟢 → refactor 🔵. Không đánh dấu ✅ khi bộ test chưa xanh. Dữ liệu test **SYNTHETIC** hoàn toàn.
> Template `00-Policy/PHASE-4_Test-Spec.md` viết cho TypeScript / Prisma; tài liệu này theo **nội dung** của template, đổi sang Java 17 / JUnit 5 / JDBC cho đúng stack dự án.
> **Quan hệ với bản trước:** bản **hợp nhất** của `GRANDHAVEN-M3-TDD-001` và `GRANDHAVEN-M3-TDD-002`, viết lại theo bộ test **thực sự có trong code** ở commit `2bd0764`. Hai bản cũ giữ nguyên làm hồ sơ lịch sử. Nguyên tắc v3.0 giống IMP-003: **code đã chạy là nguồn sự thật**; chỗ nào test của bản 002 lệch code thì sửa tài liệu, không sửa code Module 3.

> **Cập nhật v3.8 (2026-11-16):** sửa Q14 — Massage đôi đặt theo **cặp** (xem `GRANDHAVEN-M3-IMP-003` v3.8, ADR-M3-008 sửa đổi v3.8). **TC-UNIT-028**: `SpaSlotFinderCoupleRoomTest` viết lại 3 → 5 test (chế độ cặp). **TC-UNIT-059** (mới): file `SpaCoupleBookingTest` 12 test. **TC-INT-014** viết lại, thêm **TC-INT-023** (`[S23]`) và **TC-E2E-017** (giao diện). Tổng **211 `@Test` / 32 file** (199 theo cách đếm v3.3, trừ 2 test `SpaBookedByTest` không có thật, cộng 14); trình chạy JUnit tự viết báo **211 / 211 xanh** ngày 2026-11-15. Red Gate cho test mới **chưa chạy**. Nhãn `@DisplayName` và Javadoc của `SpaCoupleBookingTest` mang mã **TC-UNIT-059** (bản đầu ghi nhầm `TC-UNIT-041` — trùng TC-UNIT-041 của gói A; đã sửa nhãn ngày 2026-11-16, không đổi logic).
> **Cập nhật v3.7 (2026-11-13):** bỏ bước chọn người đặt của Q25 (xem `GRANDHAVEN-M3-IMP-003` v3.7). **TC-UNIT-040**: `SpaBookedByPickTest.resolveBookedBy` → `defaultBooker`; `SpaBookedByTest` thay hai test cho người ở phòng / gói khác (`companionInOtherStayCanBeBooker`, `otherStayCompanionsOnlyForOwnAccount`) bằng hai test mới (`companionInOtherStayCannotBeBooker`, `memberOfOneStayCannotPickOtherStayBooker`) — tổng số `@Test` không đổi. **Chưa chạy** bộ test sau thay đổi này. Lưu ý: file `SpaBookedByTest.java` hiện có **9** `@Test`, không phải 11 như ghi ở v3.3 — hai dòng #11, #12 cũ trỏ tới method không có trong file đã được bỏ khỏi bảng.
> **Cập nhật v3.6 (2026-11-10):** Q31 thêm 10 `@Test` (file mới `SpaGuestLimitsTest`, TC-UNIT-057) và Q32 thêm 6 `@Test` (file mới `RoomPeopleTest`, TC-UNIT-058) → **199 `@Test` / 31 file** theo cách đếm của v3.3. Cả 16 test xanh ngày 2026-11-10 (trình chạy JUnit 5 tự viết, bản sao tạm của code). Ba đột biến Red Gate #22–24 đã chạy và đỏ đúng test (§5.3). Phần HTTP, hộp xác nhận và câu SQL đếm trên SQL Server thật **chưa có test tự động**: TC-INT-021, 022 và TC-E2E-016 là kịch bản tay.
> **Cập nhật v3.4 (2026-11-08):** Q30 thêm 6 `@Test` (`TherapistSessionServiceImplTest` +2, file mới `SpaDemoConfigTest` 4 test) → **183 `@Test` / 29 file** theo cách đếm của v3.3. Chi tiết ở TC-UNIT-017 và bảng §5.1.
> **Cập nhật v3.3 (2026-11-07):** `SpaBookedByTest` 7 → 11 test (TC-UNIT-040, Q25 mở rộng) → 173; `SpaCatalogServletTest` có thêm 4 test khoá danh mục chưa gắn mã TC → thực tế **177 `@Test` / 28 file**. **Hiện trạng kiểm thử (đọc trước, số liệu v3.2):** Module 3 hiện có **169 `@Test` trong 28 file** (132 ở v3.0; +9 test TC-UNIT-040 của Q25 ở v3.1 → 141; +26 test TC-UNIT-041…055 trong 3 file mới và +2 test Admin có sẵn gom thành TC-UNIT-056 ở v3.2 → 169), **tất cả là unit test** (JUnit 5.6, DAO giả `FakeSpaDb` viết tay, không dùng Mockito, không cần database). Ngày 2026-11-03 bộ 28 file này (cùng `ItineraryServiceImplTest` của Module 4, 4 test) chạy **173 / 173 xanh** bằng trình chạy JUnit 5.6.0 tự viết trên bản sao tạm của code; **chưa** chạy "Clean and Build" + "Test Project" của NetBeans trên toàn dự án. **Chưa có** test integration (`*IT.java`), test E2E qua HTTP, database `TheGrandHaven_Test` hay `m3_fixture.sql`. Các TC-INT-001…020 và TC-E2E-001…015 trong tài liệu này là **kịch bản kiểm thử tay, chưa tự động hoá** — tài liệu ghi đúng như vậy ở cột trạng thái (§5) và ở §6. Đây là khoảng trống đã biết, không bị che giấu.

---

## CHANGELOG

> **Policy 4.4 — Immutable History.**

| Ngày | Người thực hiện | Nội dung |
|------|-----------------|----------|
| 2026-10-06 | Võ Quang Trường | *(Bản 001 — `GRANDHAVEN-M3-TDD-001` v1.0, không đổi.)* |
| 2026-10-12 | Võ Quang Trường | *(Bản 002 — `GRANDHAVEN-M3-TDD-002` v2.0, không đổi.)* Tạo bản 002 theo `GRANDHAVEN-M3-IMP-002`: bỏ test thanh toán online và migration; fixture 3 ca/ngày (Q11); thêm test Q6, huỷ buổi trả phí bằng dòng phí âm, lễ tân huỷ buổi, hạn 24h kiểu "hơn 24 giờ" (Q10), đổi lịch loại trừ chính buổi đó, trang xác nhận, `healthStatus`, audit cùng connection, `countUnfinishedByRoomBooking` |
| 2026-10-14 | Võ Quang Trường | *(Bản 002 v2.1 – v2.2, không đổi.)* Sửa Q6 (phương án B); thêm Q12 (therapist nghỉ 15′), xoay vòng therapist khi hoà, Q13 (trạng thái khung giờ) |
| 2026-11-01 | Võ Quang Trường | Tạo bản **003** (v3.0) theo `GRANDHAVEN-M3-IMP-003`, hợp nhất 001 và 002, viết lại theo test thật ở commit `2bd0764`. (1) **Tiền đề đổi:** unit test dùng `FakeSpaDb` thay Mockito (bỏ `InOrder`, `verify`, `ArgumentCaptor`, `@ParameterizedTest`: thứ tự khoá kiểm bằng `FakeSpaDb.calls` / `indexOfCall`, nhiều dòng dữ liệu kiểm bằng vòng lặp). (2) **Thêm TC-UNIT-026…039** để truy vết 80 test chưa có mã TC (credit theo phạm vi dòng gói Q15, seed nhóm lựa chọn, phòng đôi Q14, đường chính và ngày check-out Q16, nhiều phòng Q17, đặt hộ Q18/Q19, khách chỉ có bản khai Q19, lễ tân chọn người ở phòng Q21, therapist xem mọi ngày và chế độ demo Q20/Q23, `SpaAccessFilter`, `SpaCrypto`, `SpaI18n`, hàm hỗ trợ của Servlet, `PersonNames`, `ActiveStay`). (3) **Sửa lệch với bản 002:** bỏ dòng "phiên không phải hôm nay → `M3-003`" của TC-UNIT-018 (Q20: therapist xem mọi ngày); TC-UNIT-002 / 004 dùng lưới mặc định của policy (08:00–22:00, 30′) chứ không dùng cấu hình thật của `web.xml` (09:00, 15′); TC-UNIT-014 / 018 / 021 / 022 ghi lại các kiểm tra thật (một số dòng của bản 002 chưa được test tự động — xem cột "Không có trong test"). (4) **Trạng thái trung thực:** unit 🟢 ở commit `2bd0764`; TC-INT và TC-E2E 🔴 chưa viết. (5) Đồng bộ Red Gate với IMP-003 §14.3 (12 đột biến có tên test đang chạy) |
| 2026-11-02 | Võ Quang Trường | **v3.1** — theo `GRANDHAVEN-M3-IMP-003` v3.1 (Q25 người đặt lịch). Thêm **TC-UNIT-040** (`SpaBookedByTest` 7 test, `SpaBookedByPickTest` 2 test): người đặt chọn trong người ở chính phòng (kể cả khách chỉ có tên), người phòng / gói khác → `M3-020` không ghi gì, lễ tân đặt → "Lễ tân <tên>", người đặt hiện ở lịch trình / therapist / lễ tân, đổi lịch giữ người đặt, nhãn VI/EN. `FakeSpaDb` đọc thêm cột `booked_by_*`. Đã thử đột biến (bỏ kiểm tra thuộc phòng; không ghi `booked_by_declaration_id`) → test đỏ đúng chỗ. Tổng 141 `@Test` / 25 file, đều xanh |
| 2026-11-03 | Võ Quang Trường | **v3.2** — theo `GRANDHAVEN-M3-IMP-003` v3.2 (gói A / B / C và Q29 của chủ Module 3, quyết định 2026-11-02 → 2026-11-03; cùng ngoại lệ có chủ đích của nguyên tắc "không sửa code" như v3.1). (1) **Thêm TC-UNIT-041…056** (28 test): đóng buổi thủ công và người đóng (041–043, **không tự đóng**), Admin hiệu chỉnh kết quả (044–046), therapist / Admin / lễ tân huỷ kèm mã lý do và hoàn đủ (047–050), đổi therapist (051), lịch trình khách hiện buổi do spa huỷ (052), lễ tân đặt buổi trong gói (053–055), quyền Admin (056, gom hai test có sẵn không mang mã TC). (2) **Thêm TC-INT-016…020** và **TC-E2E-012…015** (kiểm tay); viết lại TC-E2E-010; thêm 4 dòng ràng buộc `[S22]` vào TC-INT-012; thêm điều kiện TC-COND-027…032. (3) **Sửa chỗ lỗi thời:** TC-UNIT-035 (Admin vào theo vai trò: `/spa/therapist` → `{THERAPIST, MANAGER}`), TC-UNIT-019 #5 (`findExtraSlots` không còn ném `M3-018` từ gói C), TC-COND-026 / Q22 (nay có unit cho phần quyền Admin), TC-E2E-003 (Admin không còn bị 403 ở khu therapist), §5.1 (đếm 169 / 28), §6.4. (4) **Red Gate:** chạy 8 đột biến mới (§5.3 #13–20) trên bản sao tạm, cả 8 làm test đỏ đúng chỗ rồi khôi phục xanh; 12 đột biến cũ (#1–12) vẫn **chưa chạy**. (5) **Không thay đổi** các TC-UNIT-001…040 (test cũ không đổi, vẫn xanh); các dòng CHANGELOG trước đó giữ nguyên (Policy 4.4). |
| 2026-11-07 | Võ Quang Trường | **v3.3** — theo `GRANDHAVEN-M3-IMP-003` v3.3 (Q25 mở rộng). **TC-UNIT-040**: `SpaBookedByTest` 7 → 11 test; thêm 4 kịch bản #10–#13 (người đi cùng ở phòng / gói khác của cùng tài khoản chọn được làm người đặt, chủ tài khoản ở gói khác đứng đầu danh sách, không lặp chủ tài khoản đang ở phòng chọn, thành viên không có phòng khác thì không được mở rộng); sửa #3 và #4 cho đúng luật mới (`M3-020` chỉ còn áp cho người không thuộc phòng nào của tài khoản). Tổng 173 `@Test` theo TC; thực tế 177 vì `SpaCatalogServletTest` có thêm 4 test khoá danh mục chưa gắn mã TC. 101 test của các file `Spa*` / `Reception*` / `Therapist*` chạy xanh ngày 2026-11-07 bằng trình chạy tự viết; **chưa** chạy Red Gate đột biến cho 4 test mới |
| 2026-11-08 | Võ Quang Trường | **v3.4** — theo `GRANDHAVEN-M3-IMP-003` v3.4 (Q30: therapist chỉ ghi `Completed` khi quá 50% thời lượng, mã `M3-023`). **TC-UNIT-017**: thêm dòng #7–#11 (ranh giới 10:00 / 10:29 / đúng 10:30:00 → `M3-023`, 10:30:01 → thành công, buổi 90 phút, `No-Show` vẫn từ giờ bắt đầu, chế độ demo) — test `completeNeedsMoreThanHalf`, `demoBypassesHalfRule` và file mới `SpaDemoConfigTest` (4 test). **TC-UNIT-034**: `dailySchedule` thêm khẳng định `canComplete`. **TC-UNIT-041, 044, 045**: dời giờ therapist đóng `Completed` sang sau mốc 50% (`therapistCloseRecordsOutcome` 10:05 → 10:31; `correctPaidToCancelled` 10:10 → 10:50; `correctToCancelledNeedsOpenFolio` 13:10 → 13:25). Red Gate #21. 6 `@Test` mới → 183 / 29 file; 47 / 47 test của 5 file liên quan xanh ngày 2026-11-08, chưa chạy toàn bộ |
| 2026-11-10 | Võ Quang Trường | **v3.6** — theo `GRANDHAVEN-M3-IMP-003` v3.6 (Q31 giới hạn khách tự đặt / tự huỷ; Q32 ghép tên khai với tài khoản, mức 1). **TC-UNIT-057** (mới): file `SpaGuestLimitsTest` 10 test — tối đa 3 buổi / người / ngày (`M3-024`, buổi đã huỷ không tính, trả phí cũng tính, đếm sau khi khoá người nhận, đổi lịch sang ngày đã đủ), lễ tân không bị giới hạn, tham số `0` = tắt, hạn mức huỷ `max(2, 1 × số người)` / phòng / ngày tính theo ngày huỷ (`M3-025`), huỷ của lễ tân không tính, số lần còn lại cho hộp xác nhận, tham số mặc định. **TC-UNIT-058** (mới): file `RoomPeopleTest` 6 test — tên khai đúng một lần mới ghép với tài khoản; khai từ hai lần trở lên thì không ghép ai, tất cả hiện riêng và người đặt không được coi là đang ở; ba trường hợp hành vi cũ giữ nguyên. **TC-COND-033, 034** (mới), **TC-COND-023** thêm TC-UNIT-058. **TC-INT-021, 022** và **TC-E2E-016** (mới, tay). **Red Gate #22–24** đã chạy 2026-11-10 trên bản sao tạm. 16 `@Test` mới → **199 `@Test` / 31 file** theo cách đếm của v3.3; 16 / 16 test của hai file mới xanh ngày 2026-11-10, chưa chạy toàn bộ (bộ test đầy đủ còn 9 test lỗi có sẵn từ trước, không liên quan hai tính năng này). Còn mở: bản khai chưa có liên kết tường minh tới người đặt (Module 2) nên GAP-M3-15 chỉ giảm, chưa đóng |
| 2026-11-13 | Võ Quang Trường | **v3.7** — theo `GRANDHAVEN-M3-IMP-003` v3.7 (bỏ bước chọn người đặt của Q25; người đặt mặc định là chính khách đăng nhập; người ở phòng / gói khác — kể cả cùng tài khoản — vẫn bị `M3-020` nếu một yêu cầu tự tạo gửi lên). **TC-UNIT-040**: #8 đổi thành `defaultBooker` (`SpaBookedByPickTest`); #10 viết lại thành "người ở phòng / gói khác **không** chọn được" (`companionInOtherStayCannotBeBooker`: 1004, −601, −602 → `M3-020`, `insert` 0 lần; người đặt 1003 trong phòng 17 vẫn chọn được); #11 = `memberOfOneStayCannotPickOtherStayBooker` (cũ #13); bỏ #11, #12 cũ (method không có trong file). `SpaBookedByTest` còn 9 `@Test`, `SpaBookedByPickTest` 2. **Chưa chạy** test và **chưa chạy** Red Gate cho các thay đổi này |
| 2026-11-16 | Võ Quang Trường | **v3.8** — theo `GRANDHAVEN-M3-IMP-003` v3.8 (sửa Q14: Massage đôi đặt theo **cặp** — hai người khác nhau cùng phòng villa, hai therapist, một phòng đôi trống hẳn, trừ 2 buổi gói, giá 90 cho cả cặp chia 45 + 45, huỷ / đổi lịch một người là cả cặp; cột `couple_group_id`, SYNC `[S23]`, mã `M3-026`). **TC-UNIT-028**: `SpaSlotFinderCoupleRoomTest` viết lại 3 → 5 test (hai therapist, thiếu therapist, phòng đôi đã có buổi, người thứ hai bận, không có phòng đôi); `RoomSharingTest` giữ nguyên. **TC-UNIT-059** (mới): file `SpaCoupleBookingTest` 12 test (đặt cặp trong gói / trả phí, `M3-026`, cần 2 buổi gói, giá 45 + 45, phòng đôi trống hẳn, huỷ và đổi lịch cả cặp, lễ tân đặt / huỷ cặp, `splitPrice`); fixture **FX-011**; FX-008 cập nhật. **TC-INT-014** viết lại (hai cặp tranh một phòng đôi); thêm **TC-INT-023** (`[S23]`), **TC-E2E-017** (giao diện chọn người thứ hai); TC-INT-022 thêm #5 (đếm huỷ theo cặp). Sửa bảng L dòng Q14, TC-COND-021, ghi chú TC-UNIT-010 / 015 / 016 / 057, TC-INT-012 #8 (8 chỉ mục), §5.1–§5.3, §6.4 #15, §7. Tổng 211 `@Test` / 32 file, chạy xanh ngày 2026-11-15 bằng trình chạy JUnit tự viết; Red Gate cho test mới **chưa chạy**; nhãn `@DisplayName` của `SpaCoupleBookingTest` sửa từ `TC-UNIT-041` (ghi nhầm) thành TC-UNIT-059 |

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
| **Feature / Gap ID** | `M3-ALL` (UC11–UC15, mở rộng UC11 "Đặt buổi trả phí", lễ tân huỷ buổi, đặt hộ trong phòng, phòng đôi, credit theo phạm vi dòng gói, Admin giám sát; v3.2: đóng buổi thủ công và hiệu chỉnh kết quả, huỷ bởi nhân viên, đổi therapist, lễ tân đặt buổi trong gói, Admin vào theo vai trò) |
| **Module** | Module 3 — Spa & Therapy Scheduling Engine (Spa & Therapy Operations) |
| **Spec gốc** | `GRANDHAVEN-M3-IMP-003` |
| **Priority** | 🔴 P0 (UC11, UC12 — BR-01; UC13 — BR-03) · 🟠 P1 (UC15, buổi trả phí, huỷ / đổi lịch, đặt hộ) · 🟡 P2 (UC14, giao diện song ngữ) |
| **Data Classification** | `Sensitive-PII` |
| **Compliance Scope** | NĐ 356/2025 (đồng ý, mã hoá, tối thiểu hoá) · GDPR Art. 5.1(c), Art. 7, Art. 32 |
| **Upstream Dependencies** | Module 1 (`health_profile`, master data, `EncryptionUtil` — chỉ để đọc ghi chú cũ, `RoleName`, `audit_log`), Module 2 (`room_booking`, `room_booking_member`, `residence_declaration`), Module 5 (`folio`, `folio_line_item`). Từ v3.0 Module 3 dùng **DAO riêng** (`spa/support/dao`) cho các bảng này (ADR-M3-010), nên unit test không phụ thuộc code DAO của module khác |
| **Downstream Consumers** | Module 2 UC10 (`ItineraryServiceImpl`, trang My Itinerary), Module 5 (tính tiền, chặn check-out), Module 1 (Staff Management nhúng workspace Therapist), Module 6 |

### 1.1 AI Generation Context (CASE 2.0)

| Field | Value |
|-------|-------|
| **AI Assisted?** | `Yes` — Claude (Anthropic) hỗ trợ soạn thảo; người soạn đối chiếu từng TC với file test và code ở commit `2bd0764` |
| **Constraint Source** | `GRANDHAVEN-M3-IMP-003` §17.2, `ADR-001 §AI Prompt Constraint` |
| **Constraints Injected** | C1–C11 (§17.1 của spec) |
| **Trust Level** | `T2 → T3 (pending Red Gate)` |

---

## 2. Logic Issues Resolved

> Test encode **hành vi đã sửa**. Chi tiết đầy đủ ở §0.3 (quyết định) và §0.4 (Logic Issues) của IMP-003. Cột cuối chỉ ghi TC **có thật** (unit) hoặc **kịch bản tay** (INT / E2E).

| # | Spec gốc / bản 001 / bản 002 | Thực tế / quyết định | Test kiểm |
|---|------------------------------|----------------------|-----------|
| L1 | "therapists qualified" | Không có bảng chứng chỉ; therapist hợp lệ = `Staff` + `is_active` + role `Spa Therapist` | FX-001/FX-004 (T3 inactive, tài khoản 24 không có role, đều có ca) bị `FakeSpaDb` loại; SQL thật: TC-INT-004 phần B (tay) |
| L3 | AF11-2 "cancel old → book new" | Đổi lịch = UPDATE cùng dòng, giữ `charge_amount`, không chạm dòng phí | TC-UNIT-011; TC-INT-010 (tay) |
| L4 | "releases the room and therapist slot" | Chỉ phiên `Scheduled` chiếm chỗ; không ghi `treatment_room.status` | TC-UNIT-008 (`occupiesSlot`), TC-UNIT-003; TC-INT-004, TC-INT-011 (tay) |
| L5, L19, D3, Q15 | Credit theo khách | Credit dùng chung theo `room_booking`, tính theo phạm vi dòng gói | TC-UNIT-010, 012, 026, 031; TC-INT-003, TC-INT-015 (tay) |
| L6 | No-Show "may not be refunded" | No-Show vẫn tính là đã dùng | TC-UNIT-010 dòng 5; TC-INT-003 (tay) |
| L8, L9, Q3 | Ghi phí mọi buổi; cập nhật cột tổng `folio`; ghi `payment` | Chỉ `is_extra = 1`; chỉ INSERT `folio_line_item`; không ghi `payment` | TC-UNIT-014, TC-UNIT-029; TC-INT-005 (tay) |
| L11 | Figma có "Therapist notes", nút "Cancelled" | Chỉ Completed / No-Show | TC-UNIT-017 (`SCHEDULED` / `CANCELLED` → `M3-001`) |
| L15, Q6 | EF11-2 "contact reception" | Trả phí bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (`M3-018`) | TC-UNIT-010, 014, 019, 020, 038; TC-INT-006 (tay) |
| L16, Q5, Q18, Q19 | Người nhận = người đặt phòng | Người nhận là người đang ở phòng (tài khoản hoặc khách chỉ có tên); người thao tác tách khỏi người nhận | TC-UNIT-018, 031, 032, 033; TC-INT-008 (tay) |
| L17, L18, Q4 | Bản 001: thanh toán online, giữ chỗ, `payment` | Bỏ | TC-UNIT-008 (`Pending Payment` bị từ chối), TC-UNIT-014 (không dependency thanh toán); TC-INT-012 (tay) |
| L20, Q24 | `AuthFilter` mẫu không phủ `/spa/*` | `SpaAccessFilter` so khớp tiền tố, cụ thể trước | TC-UNIT-035; TC-E2E-004 (tay) |
| L21 | Buổi trả phí không ai huỷ được | Khách huỷ (> 24h) + lễ tân huỷ (kèm lý do), dòng phí âm | TC-UNIT-015, 016; TC-INT-007 (tay) |
| L22 | Đổi lịch bị chặn bởi quota và bởi chính buổi đang đổi | `excludeSessionId` | TC-UNIT-011, 020; TC-INT-010 (tay) |
| L23, Q11 | Không ai ghi ca làm | 3 ca/ngày; buổi nằm trọn trong một ca | TC-UNIT-002, 004; TC-INT-012 (tay) |
| L24 | `notes` seed cũ là văn bản thường; Module 1 cho `''` khi không có ghi chú | `NULL` / `''` → không gọi `decrypt` | TC-UNIT-018 (`healthStatuses`, ghi chú `NULL` không giải mã), TC-UNIT-036 |
| L25, Q16 | Bản 2.x cho đặt cả ngày check-out | `lastSpaDay = max(check_in, check_out − 1)` | TC-UNIT-007, 029, 039 |
| L26 | Bản khai và tài khoản ghi tên khác nhau | `PersonNames` chuẩn hoá tên | TC-UNIT-032, 039 |
| L28, Q17 | `findActiveStayForGuest()` chỉ trả một phòng | Tài khoản nhiều phòng phải chọn phòng (`M3-019`) | TC-UNIT-030, 038; TC-E2E-009 (tay) |
| Q10 | Bản 001 cho đổi / huỷ khi còn **đúng** 24h | Phải còn **hơn** 24h | TC-UNIT-009, 011, 015, 020, 022; TC-E2E-007 (tay) |
| Q12 | Không có | Therapist nghỉ ≥ 15′ giữa hai buổi | TC-UNIT-004, 006, 029 |
| Q13 | Không có | Trạng thái khung giờ; mức còn chỗ theo ngày | TC-UNIT-023, 024, 025 |
| Q14 | Mỗi phòng 1 chỗ | *(sửa v3.8)* Massage đôi đặt theo cặp: hai người cùng villa, hai therapist, một phòng đôi trống hẳn, trừ 2 buổi, giá cả cặp; huỷ / đổi lịch cả cặp *(v3.0–v3.7: phòng đôi ghép hai buổi cùng dịch vụ, cùng giờ, cùng villa)* | TC-UNIT-028, TC-UNIT-059; TC-INT-014, TC-INT-023, TC-E2E-017 (tay) |
| Q20 | Therapist chỉ xem buổi hôm nay | Xem mọi buổi được phân công | TC-UNIT-034 (`detailOpensBeforeTheDay`) |
| Q22, Q29 | Admin không vào khu therapist | Admin vào theo vai trò (Q29); `embed=admin` chỉ là khung nhúng; mọi hàm ghi của Admin kiểm lại quyền Admin trong SQL (`M3-004`); đọc / ghi có audit | Quyền ở Service: TC-UNIT-056, 041, 044, 049; bảng URL: TC-UNIT-035. **Đọc có audit `AdminSpaSessionAccessed` chưa có unit**; HTTP: TC-E2E-010, 012 (tay) |
| Q23 | Không có | Chế độ demo `gh.spa.demoMode` | TC-UNIT-034 (`demoEarlyOutcome`); Q30: TC-UNIT-017 (`demoBypassesHalfRule`) |
| Q30 | Therapist ghi `Completed` từ giờ bắt đầu | Therapist ghi `Completed` khi quá 50% thời lượng (`M3-023`); `No-Show` từ giờ bắt đầu; lễ tân / Admin không đổi | TC-UNIT-017 (`completeNeedsMoreThanHalf`, `demoBypassesHalfRule`), `SpaDemoConfigTest`, TC-UNIT-034 (`dailySchedule`) |
| L29, Q26 | Buổi quá giờ không ai đóng | **Không tự đóng**; lễ tân / Admin đóng từ giờ kết thúc; có danh sách nhắc; buổi chưa đóng chặn check-out | TC-UNIT-041, 042, 043; TC-E2E-013 (tay) |
| L30, Q26 | Đóng nhầm `Completed` / `No-Show` | Admin hiệu chỉnh, lý do bắt buộc, có audit; → `Cancelled` hoàn phí hoặc credit | TC-UNIT-044, 045, 046; TC-INT-017 (tay) |
| L31, Q27 | Therapist không huỷ được khi đã bắt đầu | Huỷ đến hết giờ kết thúc, mã lý do cố định, ghi chú riêng mã hoá, khách chỉ thấy nhãn trung tính | TC-UNIT-047, 048, 049, 050, 052; TC-INT-018, TC-E2E-014 (tay) |
| L32, Q27 | Không đổi được therapist | Lễ tân / Admin đổi trước giờ bắt đầu, giữ giờ + phòng | TC-UNIT-051; TC-INT-020, TC-E2E-015 (tay) |
| Q28 | Lễ tân chỉ đặt buổi trả phí | Lễ tân đặt được buổi trong gói; hết hạn mức thì lỗi, không tự tính phí | TC-UNIT-053, 054, 055 |

---

## 3. Test Design Specification

### TDS-01 — Scope

```
Module 3 — cac tang va hien trang kiem thu (commit 2bd0764, cap nhat v3.2 ngay 2026-11-03):
├── Pure logic (khong DB, khong fake)           SpaSlotFinder, CreditCalculator, PackageCredits, RoomSharing, SpaCouples,
│                                               SpaSchedulingPolicy, SpaSessionStatus, PersonNames, ActiveStay,
│                                               SlotSearchResponse, SpaCrypto, SpaI18n                    → CO (unit)
├── Service (DAO gia FakeSpaDb, Clock co dinh)  SpaSessionServiceImpl, SpaAvailabilityServiceImpl,
│                                               TherapistSessionServiceImpl, ReceptionSpaServiceImpl,
│                                               SpaBookingEngine, SpaTransaction                          → CO (unit)
├── Servlet / Filter (chi ham tinh ho tro)      SpaAccessFilter, SpaCatalogServlet, SpaStaySelectServlet,
│                                               SpaMemberSelectServlet, SpaLanguageServlet               → CO (unit, ham tinh)
├── DAO (SQL Server TheGrandHaven_Test)         SpaSessionDaoImpl, SpaResourceLockDaoImpl, TherapistScheduleDaoImpl,
│                                               HealthProfileDao (cac cau SQL Q-*)                       → CHUA (TC-INT, tay)
├── Integration (Service + DAO that + DB)       khoa dong thoi, transaction, dong phi / dong phi am, audit, resort.sql → CHUA (TC-INT, tay)
└── E2E / Security (HTTP vao Tomcat)            phan quyen, IDOR, XSS, SQLi, CSRF, gia mao gia, han 24h,
                                                Admin embed                                              → CHUA (TC-E2E, tay)
```

**Công cụ thực tế:** JUnit 5.6 (thư viện có sẵn trong NetBeans), DAO giả trong bộ nhớ `test/com/grandhaven/service/impl/FakeSpaDb.java` (cài đặt các interface DAO bằng `java.lang.reflect.Proxy`, ghi mọi lời gọi vào danh sách `calls`), `java.time.Clock.fixed()` (`FakeSpaDb.clockAt(...)`, `clockBase()`), `System.setProperty` có khôi phục trong `finally` cho cờ demo. Dự án **chưa có jar Mockito**: "mock" trong tài liệu này hiểu là `FakeSpaDb`. Thư mục test NetBeans: `05-Development/TheGrandHeaven-Merged/test/`.

**Công cụ cho phần chưa tự động hoá (dự kiến, chưa có trong repo):** `CountDownLatch` + `ExecutorService` cho kiểm thử đồng thời, JDBC tới `TheGrandHaven_Test`, `java.net.http.HttpClient` (JDK 17) cho E2E. Các câu SQL kiểm tra tay ở IMP-003 §14.1 (Q-V1…).

### TDS-02 — Test Basis

| Source | Items Derived |
|--------|---------------|
| UC11 (bước 1–8, AF11-1, AF11-2, EF11-1, EF11-2) | Trang đặt lịch, slot, khoá, credit, đổi lịch / huỷ, gợi ý ngày, trang xác nhận |
| UC11 mở rộng "Đặt buổi trả phí" + AD 3.1, 3.2 | Chặn dịch vụ còn đặt được trong gói (Q6), `ROOM` / `PAY_AT_USE`, dòng phí |
| UC12 (bước 1–7, EF12-1..3) | Lưới giờ, ca làm, chồng lấn, lý do rỗng |
| UC13 + include RBAC | Lịch trong ngày, hồ sơ thể chất, EF13-1, audit |
| UC14 + AF14-1 | Completed / No-Show, CAS |
| UC15 + AD 3.7; L21 | Tìm phòng, chọn gói lưu trú và người ở phòng, đặt trả phí, lễ tân huỷ |
| Q26–Q29 (gói A / B / C, Admin theo vai trò) + IMP-003 §6.11, §6.12 | Đóng thủ công, nhắc buổi quá giờ, hiệu chỉnh của Admin, huỷ bởi nhân viên, đổi therapist, đặt trong gói bởi lễ tân, quyền Admin |
| BR-01, BR-02, BR-03, BR-07; Data BR #2, #3, #4, #5, #6, #9 | Ràng buộc nghiệp vụ |
| D2–D4, Q1–Q29 | Quyết định giảng viên / nhóm / chủ module (§0.3) |
| ADR-M3-001…010 | Ràng buộc kiến trúc (khoá, slot, phân quyền dữ liệu, phòng, trả phí, người nhận, phòng đôi, credit, hạ tầng riêng) |
| IMP-003 §5.2.3 (SQL), §6.8 (máy trạng thái, 8 bất biến), §6.11 / §6.12, §10 (mã lỗi) | SQL, trạng thái, mã lỗi |

### TDS-03 — Test Conditions and Coverage Items

| Condition ID | Điều kiện | Coverage Item | Test Cases |
|--------------|-----------|---------------|------------|
| TC-COND-001 | Hai khoảng `[s, e)` chồng lấn đúng định nghĩa | `SpaSlotFinder.overlaps()`, Q-OVL-* | TC-UNIT-001, TC-INT-004 |
| TC-COND-002 | Slot chỉ có khi therapist **và** phòng cùng rảnh, trong giờ mở cửa, nằm trọn một ca; therapist nghỉ ≥ `breakMinutes` (Q12) | `SpaSlotFinder.find()`, Q-SHIFT-COVER | TC-UNIT-002, 003, 004, 005, 006, 029 |
| TC-COND-003 | Không bao giờ có 2 phiên chồng lấn cùng therapist / phòng dưới tải đồng thời | `SpaBookingEngine.lockAndValidate()` | TC-UNIT-021, 029; TC-INT-001, TC-INT-002 |
| TC-COND-004 | Credit phòng dùng chung, không vượt hạn mức kể cả khi đồng thời | `CreditCalculator`, `PackageCredits`, Q-LOCK-RB, Q-CREDIT | TC-UNIT-010, 012, 026, 027, 031; TC-INT-003, TC-INT-015 |
| TC-COND-005 | Buổi trả phí đặt được bất cứ lúc nào, trừ dịch vụ còn đặt được trong gói (Q6) | `CreditCalculator.paidAllowed`, kiểm tra dưới khoá | TC-UNIT-010, 014, 019, 020, 038; TC-INT-006 |
| TC-COND-006 | Gợi ý ngày khác trong kỳ lưu trú | `suggestNextDates()` | TC-UNIT-007 |
| TC-COND-007 | Chỉ chuyển trạng thái hợp lệ, CAS | `SpaSessionStatus`, Q-STATUS, Q-CANCEL | TC-UNIT-008, 017, 041, 044, 046; TC-INT-011, 016 |
| TC-COND-008 | Đổi lịch / huỷ chỉ khi còn **hơn** 24h, đúng người; đổi lịch loại trừ chính buổi đó | `canChange()`, `rescheduleSession()`, `cancelSession()`, `findSlots()` | TC-UNIT-009, 011, 015, 020; TC-INT-010, TC-E2E-007 |
| TC-COND-009 | Ghi chú sức khoẻ được mã hoá | `bookIncludedSession()`, `SpaCrypto` | TC-UNIT-013, 036 |
| TC-COND-010 | Buổi trả phí luôn có đúng 1 dòng phí trong cùng transaction; huỷ thì có dòng âm; giá từ DB; không có `payment` | `SpaBookingEngine.postCharge()`, `cancel()` | TC-UNIT-014, 015, 016; TC-INT-005, TC-INT-007, TC-E2E-006 |
| TC-COND-011 | Lễ tân huỷ buổi: lý do bắt buộc, chưa bắt đầu, không áp 24h | `ReceptionSpaServiceImpl.cancelSession()` | TC-UNIT-016; TC-INT-007 |
| TC-COND-012 | Therapist chỉ thấy `PHYSICAL_CONDITION` đã đồng ý, chưa xoá, của **người nhận**, phiên của mình (mọi ngày — Q20); audit cùng connection | Q-HEALTH, Q-HEALTH-UNCONSENTED, `getSessionDetail()` | TC-UNIT-018, 034; TC-INT-008, TC-INT-009, TC-E2E-003 |
| TC-COND-013 | Lễ tân chỉ đặt cho người đang ở phòng, không thấy dữ liệu sức khoẻ | `ReceptionSpaServiceImpl`, DTO | TC-UNIT-019, 033; TC-E2E-008 |
| TC-COND-014 | Phân quyền URL, IDOR, SQLi, XSS, CSRF | `SpaAccessFilter`, `SpaCsrf`, JSP, Servlet | TC-UNIT-035; TC-E2E-002, 003, 004, 005, 008, 012 |
| TC-COND-015 | `resort.sql` dựng lại sạch và đủ dữ liệu cho Module 3 | `resort.sql`, Q-V1…Q-V6 | TC-UNIT-027 (chỉ phần seed nhóm lựa chọn); TC-INT-012 |
| TC-COND-016 | Luồng UI hoàn chỉnh; trang xác nhận chỉ cho người trong phòng | Servlet + JSP, `getSessionForOwner()` | TC-UNIT-022; TC-E2E-001 |
| TC-COND-017 | Cấu hình đọc đúng / báo lỗi sớm | `SpaSchedulingPolicy` | TC-UNIT-009 |
| TC-COND-018 | Module 5 đếm đúng buổi chưa xong để chặn check-out | `countUnfinishedByRoomBooking()` | TC-UNIT-042, 043; TC-INT-013; TC-E2E-013 |
| TC-COND-019 | Lưới giờ hiện đúng trạng thái (Q13) | `SpaSlotFinder.find()`, `SlotSearchResponse`, `summarizeDays()` | TC-UNIT-023, 024, 025 |
| TC-COND-020 | Hạn mức tính đúng theo phạm vi dòng gói, nhóm lựa chọn, số khách bao phủ (Q15) | `PackageCredits`, seed `package_spa_inclusion` | TC-UNIT-026, 027; TC-INT-015 |
| TC-COND-021 | *(sửa v3.8)* Massage đôi chỉ đặt theo cặp hợp lệ (hai người khác nhau cùng villa, hai therapist khác nhau, phòng đôi trống hẳn, 2 buổi gói, giá cả cặp) và huỷ / đổi lịch luôn đi cả cặp (Q14). *(v3.0–v3.7: phòng đôi ghép đúng người cùng villa, dịch vụ, giờ.)* | `SpaBookingEngine.lockAndValidatePair` / `insertPair` / `reschedulePair` / `cancel`, `SpaSlotFinder` (chế độ cặp), `RoomSharing.fits` (buổi đôi cũ) | TC-UNIT-028, TC-UNIT-059; TC-INT-014, TC-INT-023, TC-E2E-017 |
| TC-COND-022 | Tài khoản nhiều phòng phải chọn phòng; không IDOR qua `stay` (Q17) | `SpaSessionServiceImpl`, `SpaStaySelectServlet` | TC-UNIT-030, 038; TC-E2E-009 |
| TC-COND-023 | Người nhận luôn thuộc phòng; người thao tác tách khỏi người nhận; khách chỉ có tên (Q18, Q19, L26, Q32) | `RoomPeople`, `RecipientKey`, `PersonNames` | TC-UNIT-031, 032, 033, 038, 039, 058 |
| TC-COND-024 | Hạ tầng riêng: phân quyền, CSRF, mã hoá `v1:`, song ngữ, chống open redirect (Q24) | `SpaAccessFilter`, `SpaCsrf`, `SpaCrypto`, `SpaI18n`, `SpaLanguageServlet` | TC-UNIT-035, 036, 037; TC-E2E-004, 008, 011 |
| TC-COND-025 | Therapist xem mọi buổi; chế độ demo mặc định tắt (Q20, Q23) | `TherapistSessionServiceImpl`, `SpaDemoConfig` | TC-UNIT-034 |
| TC-COND-026 | Admin giám sát có audit; quyền Admin kiểm lại trong SQL (Q22, Q29) | `*ForAdmin`, `SpaSessionDao.requireAdminAccess`, `SpaAccessFilter` | TC-UNIT-056, 035; TC-E2E-010. **Chưa có unit** cho đọc `getDailyScheduleForAdmin` / `getSessionDetailForAdmin` có audit `AdminSpaSessionAccessed` |
| TC-COND-027 | Đóng buổi thủ công: therapist từ giờ bắt đầu, lễ tân / Admin từ giờ kết thúc; ghi người đóng; **không tự đóng**, buổi quá giờ được nhắc và chặn check-out (Q26) | `closeSession()`, `markSessionStatusForAdmin()`, `findOverdueSessions()`, `SpaOutcome` | TC-UNIT-041, 042, 043; TC-INT-016, TC-INT-019; TC-E2E-013 |
| TC-COND-028 | Admin hiệu chỉnh kết quả đã đóng; → `Cancelled` hoàn phí / credit; lý do bắt buộc (Q26) | `correctOutcomeForAdmin()`, `canCorrectTo()`, `SpaBookingEngine.cancelClosedSession()` | TC-UNIT-044, 045, 046; TC-INT-017 |
| TC-COND-029 | Huỷ bởi nhân viên: therapist (buổi của mình) / Admin đến hết giờ kết thúc, lễ tân trước giờ bắt đầu; mã lý do; hoàn đủ; ghi chú riêng mã hoá, không vào audit; khách chỉ thấy nhãn trung tính (Q27) | `cancelByTherapist()`, `cancelForAdmin()`, `cancelSession()`, `SpaCancelInfo` | TC-UNIT-047, 048, 049, 050, 052; TC-INT-018, TC-INT-019; TC-E2E-014 |
| TC-COND-030 | Đổi therapist giữ giờ + phòng, kiểm ca / bận / khoá dưới khoá (Q27, BR-01) | `ReceptionSpaServiceImpl.reassignTherapist()`, `SpaBookingEngine.reassignTherapist()` | TC-UNIT-051, 052; TC-INT-020; TC-E2E-015 |
| TC-COND-031 | Lễ tân đặt buổi trong gói: không phí, trừ hạn mức, kiểm lại dưới khoá, không tự chuyển sang tính phí (Q28) | `bookExtraSession()` với `mode = INCLUDED` | TC-UNIT-053, 054, 055 |
| TC-COND-032 | Admin vào theo vai trò; mọi hàm ghi của Admin có `requireAdminAccess` (Q29, BR-03) | `SpaAccessFilter`, `requireAdminAccess()` | TC-UNIT-035, 041, 044, 049, 056; TC-E2E-010, 012 |
| TC-COND-033 | Khách tự đặt tối đa 3 buổi / người / ngày (`M3-024`) và tự huỷ tối đa `max(2, 1 × số người)` lần / phòng / ngày (`M3-025`); lễ tân, therapist, Admin không bị giới hạn; `0` = tắt; hộp xác nhận hiện số lần còn lại (Q31, RR-LH-1) | `SpaBookingEngine.requireGuestDailySessionLimit()` / `.requireGuestCancelQuota()`, `SpaSchedulingPolicy.guestCancelQuota()`, `SpaSessionService.guestSessionsLeftOnDate()` / `.guestCancelsLeftToday()` | TC-UNIT-057; TC-INT-021, 022; TC-E2E-016 (tay) |
| TC-COND-034 | Tên khai chỉ ghép với tài khoản khi khai đúng một lần; khai từ hai lần thì không ghép ai (Q32, GAP-M3-15) | `RoomPeople.of()`, `RoomPeople.declaredOnce()`, `PersonNames.key()` | TC-UNIT-058 |

### TDS-04 — Test Techniques

| Technique (ISO 29119-4) | Áp dụng | Lý do |
|-------------------------|---------|-------|
| Equivalence Partitioning | Chế độ đặt INCLUDED / PAID; `ROOM` / `PAY_AT_USE` (vòng lặp qua `PaymentMode.values()`); người huỷ khách / lễ tân; người nhận = chính mình / người khác trong phòng / khách chỉ có tên / người ngoài phòng | Mỗi lớp đi một nhánh ghi sổ khác |
| Boundary Value Analysis | Biên khoảng `[s, e)`; hạn 24h (24h01′, 24h00′, 23h59′); lead time 60′; cuối ca; giờ đóng cửa 22:00; `notes` 500/501 ký tự; lý do huỷ 200/201 ký tự; ngày check-out; ngưỡng 25% của mức còn chỗ theo ngày | Lỗi `<` / `<=` là lỗi phổ biến nhất của lịch |
| State Transition Testing | `SpaSessionStatus` (4 trạng thái, 16 cặp); bảng hiệu chỉnh `canCorrectTo` riêng của Admin (TC-UNIT-046) | Bảng đầy đủ hợp lệ / không hợp lệ |
| Decision Table | `CreditCalculator` (7 dòng quyết định); `PackageCredits` (phạm vi × nhóm × số khách × đêm); `RoomSharing`; `SpaCouples` (số buổi cần, chia giá cả cặp — v3.8); `data_category × consent × is_deleted × đúng therapist × đúng người nhận` cho Q-HEALTH (TC-INT-008, tay) | Chứng minh chỉ đúng tổ hợp hợp lệ mới tới therapist |
| Concurrency | 10 luồng cùng therapist; 10 luồng cùng phòng; 2 thành viên cùng credit cuối; 2 thao tác cùng phiên (TC-INT-001…003, 011, 014, 015) | BR-01, D3, CAS. **Chỉ chạy tay** — unit test dùng fake không thể chứng minh khoá SQL |
| Error Guessing | Sửa giá, gửi `stay` / `member` lạ, đoán `session_id`, thiếu `_csrf`, `<script>`, `' OR 1=1 --`, `back=//host` (open redirect) | Vector tấn công thực tế |
| Structural (reflection) | Constructor service không có dependency thanh toán; DTO không có field sức khoẻ / giá | Chặn lỗi kiến trúc và rò rỉ dữ liệu ngay lúc biên dịch / chạy unit |

### TDS-05 — Test Data Requirements (SYNTHETIC)

Mọi unit test dựng dữ liệu bằng **`FakeSpaDb.fixture()`** — mỗi test gọi lại để có bản **mới** (Props Isolation). Fixture dưới đây **nằm trong code test**; không có bản SQL tương ứng. Các TC-INT / TC-E2E (tay) dùng database tạo từ `resort.sql` cộng dữ liệu thử do người chạy dựng (IMP-003 §15.0) — **không** có `m3_fixture.sql`.

| Fixture ID | Type | Value | Mục đích |
|------------|------|-------|----------|
| `FX-001` | Tài khoản (trong `FakeSpaDb.fixture()`) | Bảng FX-001 | Khách, therapist, lễ tân |
| `FX-002` | Master data | Bảng FX-002 | Dịch vụ, phòng, gói |
| `FX-003` | Lưu trú | Bảng FX-003 | Hai villa, thành viên đã gắn, folio |
| `FX-004` | Ca làm | Bảng FX-004 | Ca theo Q11 (dạng cũ 08:00–13:00 / 12:30–17:30 / 17:00–22:00 — dùng cho kết quả tính trước) |
| `FX-005` | Hồ sơ sức khoẻ | Bảng FX-005 | BR-03 / Data BR #2, #4 |
| `FX-006` | `Clock` | `FakeSpaDb.clockBase()` = `Clock.fixed(Instant.parse("2026-10-20T01:00:00Z"), Asia/Ho_Chi_Minh)` = **20/10/2026 08:00** giờ VN. Test 24h / UC14 dùng `FakeSpaDb.clockAt("<iso>")` ghi trong TC | Thời gian cố định |
| `FX-007` | Cấu hình | `SpaSchedulingPolicy.defaults()` = open 08:00, close 22:00, step 30, lead 60, change 24h, suggest 3, lock 5000, notes 500, reason 200, nghỉ giữa hai buổi 15. **Khác** giá trị thật của `web.xml` (09:00, 15′, …) — xem ghi chú dưới bảng | Cấu hình test |
| `FX-008` | Phòng đôi (`SpaSlotFinderCoupleRoomTest` dựng thẳng `SlotFinderInput`, không qua `FakeSpaDb`; `RoomSharingTest` dựng thẳng `OccupiedInterval`) | Phòng 41 `Serenity Suite` hạng mục `Couples Therapy`, `capacity = 2`; therapist 21 (Maya Chen), 22 (Sofia Mendes) ca 08:00–22:00 ngày 21/10; người dùng liệu trình 101, **người thứ hai 102** (v3.8), villa (`room_booking`) 5, dịch vụ 7, buổi 60′, lưới 30′. *(Bản v3.0–v3.7 có sẵn buổi đầu của người 101, therapist 21, 10:00–11:00 để thử ghép người thứ hai.)* | Q14 |
| `FX-009` | Khách chỉ có bản khai (`withDeclaredGuests()` trong `SpaSessionServiceImplTest`) | Phòng 17: khai 501 "Caseoh Mr", 502 "John Cena", 503 "Mr. Nam NoProfile" (= tài khoản 1003), 504 "Peter Booker" (= người đặt 1001); phòng 18: khai 601 "Other Room Guest" | Q19, L26 |
| `FX-010` | Nhiều phòng (`twoStays()`) | Fixture chuẩn, thêm tài khoản 1002 vào danh sách thành viên của phòng 18 → 1002 thuộc cả phòng 17 (`V-102`) và phòng 18 (`V-201`) | Q17 |
| `FX-011` | Massage đôi (`couplesDb(n)` trong `SpaCoupleBookingTest`, v3.8) | Fixture chuẩn + dịch vụ 17 Couples Massage 60′, 90.00 (giá cả cặp), hạng mục `Couples Therapy`; phòng 41 `Serenity Suite` `capacity = 2`; thêm ca 08:00–13:00 ngày 21/10 cho therapist 25; gói 11 tổng 6 buổi, dòng Couples Massage hạn mức `n` (`n = 0` → dịch vụ ngoài gói, đặt trả phí); phòng 17: người đặt 1001, thành viên 1002, 1003; 1004 ở phòng 18; giờ thử 21/10 10:00 | Q14 |

> **Ghi chú FX-007 và cấu hình thật.** Hai bộ giá trị khác nhau có chủ đích: unit test dùng `defaults()` (mở 08:00, bước 30′) để kết quả tính trước ổn định, còn ứng dụng chạy với `web.xml` (`spa.openTime` 09:00, `spa.slot.stepMinutes` 15, `spa.minLeadMinutes` 60, …) và ca 09:00–13:30 / 13:00–17:30 / 17:00–22:00 do `resort.sql` sinh. Vì vậy: (1) con số "27 slot", "9 slot" ở TC-UNIT-002 là của lưới 30′ từ 08:00, không phải lưới thực tế; (2) FX-004 dùng ca dạng cũ và đủ để kiểm tra logic; (3) tham số thật được kiểm ở `SpaSchedulingPolicyTest` (đọc cấu hình) và TC-INT-012 (tay).

**FX-001 — tài khoản** (đặt trong `FakeSpaDb.fixture()`)

| account_id | guest_profile_id | Tên | Loại | Ghi chú |
|------------|------------------|-----|------|---------|
| 101 | 1001 | Peter Booker (**P**) | Guest | Người đặt phòng RB-17 |
| 102 | 1002 | Mai Member (**M**) | Guest | Thành viên RB-17 |
| 103 | 1003 | Nam NoProfile (**N**) | Guest | Thành viên RB-17, không có hồ sơ |
| 104 | 1004 | Xena Other (**X**) | Guest | Người đặt RB-18 (villa khác) |
| 105 | 1005 | Yuri NotIn (**Y**) | Guest | Có tài khoản nhưng **không** có phòng đang lưu trú (không có `stays`) |
| 21 | — | Maya Chen (**T1**) | Therapist hợp lệ | |
| 22 | — | Sofia Mendes (**T2**) | Therapist hợp lệ | |
| 25 | — | Lan Tran (**T4**) | Therapist hợp lệ | |
| 23 | — | Old Therapist (**T3**) | Không hợp lệ (inactive) | Có ca nhưng không bao giờ được chọn |
| 24 | — | Desk Clerk | Không hợp lệ (không có role Spa Therapist) | Có ca nhưng không phải therapist (L1) |

> Không có tài khoản lễ tân trong fixture: `ReceptionSpaServiceImpl` nhận `actorAccountId` do test truyền (301 trong test lễ tân). `SessionUser` và vai trò không nằm trong `FakeSpaDb` — phân quyền theo vai trò kiểm ở TC-UNIT-035.

**FX-002 — master data**

| Đối tượng | Dữ liệu |
|-----------|---------|
| Dịch vụ | 11 `Deep Rest Massage` 60′ 120.00 `Massage` · 12 `Grounding Massage` 60′ 110.00 `Massage` · 13 `Botanical Facial` 75′ 95.00 `Facial` · 14 `Hot Stone Ritual` 90′ 85.00 `Massage` · 15 `Hydro Circuit` 45′ 60.00 `Hydrotherapy` (không có phòng → `NO_ROOM`) · 16 `Retired Wrap` 60′ 50.00 `Massage` ngừng bán |
| Phòng trị liệu | 31 `Stillwater 1` `Massage` · 32 `Stillwater 2` `massage` *(chữ thường — kiểm tra so khớp không phân biệt hoa thường)* · 33 `Garden Room` `Facial` · 34 `Stillwater 3` `Massage` **Maintenance** (bị loại) |
| Gói | PK-11, tên `Wellness Retreat`, `included_spa_sessions = 3`; dòng gói: (dịch vụ 11, `quantity = 2`), (dịch vụ 13, `quantity = 1`) — phạm vi mặc định `PER_STAY` |

**FX-003 — lưu trú**

| Đối tượng | Dữ liệu |
|-----------|---------|
| RB-17 | Mã booking `GH-TEST0011`, villa `V-102`, gói PK-11, `2026-10-20 → 2026-10-24`, `Checked-In`, người đặt P (1001); thành viên M (1002), N (1003); folio 12 `Open` |
| RB-18 | `GH-TEST0012`, villa `V-201`, gói PK-11, `2026-10-19 → 2026-10-22`, người đặt X (1004), không có thành viên; folio 13 **`Finalized`** |
| RB-19 | **Không có** trong `FakeSpaDb` — `getStayPage(19)` trả `M3-002` vì không có phòng đó |

**FX-004 — ca làm** (`FakeSpaDb.fixture()`)

| therapist | Ngày | Ca | `is_available` |
|-----------|------|----|----------------|
| T1 (21) | 2026-10-21 | 08:00–13:00 | 1 |
| T2 (22) | 2026-10-21 | 12:30–17:30 | 1 |
| T4 (25) | 2026-10-21 | 17:00–22:00 | 1 |
| T3 (23, inactive) | 2026-10-21 | 08:00–13:00 | 1 |
| 24 (không role) | 2026-10-21 | 08:00–13:00 | 1 |
| T2 (22) | 2026-10-22 | 08:00–13:00 | 1 |
| T4 (25) | 2026-10-22 | 12:30–17:30 | 1 |
| T1 (21) | 2026-10-22 | 17:00–22:00 | **0** (nghỉ) |
| — | 2026-10-23 | *(không có ca)* | — |
| T1 (21) | 2026-10-24 | 08:00–13:00 | 1 |

**FX-005 — `health_profile`** (`notes_encrypted` mã hoá bằng `SpaCrypto` với khoá thử `new byte[32]`)

| guest | data_category | condition_name | severity | consent | is_deleted | Therapist của buổi M thấy? |
|-------|---------------|----------------|----------|---------|------------|----------------------------|
| M (1002) | PHYSICAL_CONDITION | Lower-back sensitivity | Moderate | 1 | 0 | ✅ **có** (ghi chú `Prefers light pressure`) |
| M (1002) | PHYSICAL_CONDITION | Knee injury | Mild | **0** | 0 | ❌ nội dung; ✅ được đếm (`NOT_CONSENTED`) |
| M (1002) | PHYSICAL_CONDITION | Old shoulder strain | Mild | 1 | **1** | ❌ (Data BR #4) |
| M (1002) | FOOD_ALLERGY | Peanut | Severe | 1 | 0 | ❌ (BR-03) |
| M (1002) | DIETARY_PREFERENCE | Vegan | — | 1 | 0 | ❌ (BR-03) |
| P (1001) | PHYSICAL_CONDITION | Neck stiffness | Mild | 1 | 0 | ❌ — hồ sơ của **người đặt phòng** (L16) |
| X (1004) | PHYSICAL_CONDITION | Ankle sprain | Mild | **0** | 0 | — (dùng cho `NOT_CONSENTED`) |
| N (1003) | — | — | — | — | — | EF13-1 (`NONE`) |

**Phiên mẫu** (helper của `FakeSpaDb`; mỗi test chỉ tạo phiên mà nó cần, nên số buổi đã dùng của RB-17 do từng test quyết định):

| Mã | Gọi | Phòng | Người nhận | Dịch vụ | Therapist | Phòng trị liệu | Thời gian | `is_extra` |
|----|-----|-------|------------|---------|-----------|----------------|-----------|-----------|
| S801 | `s801()` | RB-17 | M (1002) | 11 (60′) | T1 (21) | 31 | 21/10 10:00–11:00 | 0 |
| S802 | `s802()` | RB-17 | M (1002) | 14 (90′) | T2 (22) | 31 | 22/10 10:00–11:30 | 1, `ROOM`, 85.00 — có 1 dòng phí 85.00 trên folio 12, mô tả `Spa: Hot Stone Ritual - session #802` |
| S803 | `s803()` | RB-17 | N (1003) | 13 (75′) | T1 (21) | 33 | 21/10 11:00–12:15 | 0 |
| S804 | `s804()` | RB-18 | X (1004) | 11 (60′) | T1 (21) | 32 | 21/10 08:00–09:00 | 0 |
| S805 | `s805()` | RB-17 | M (1002) | 11 (60′) | T2 (22) | 32 | 22/10 12:00–13:00 | 0 |

`exhaustCredits(17, 1001)` thêm 3 phiên `Completed` ngày 20/10 (dịch vụ 11, 11, 13) để phòng hết buổi trong gói. Tất cả phiên mẫu ở trạng thái `Scheduled` trừ khi TC ghi khác.

**Quy ước giờ:** mọi giờ trong TC là giờ Việt Nam (`Asia/Ho_Chi_Minh`). "Còn X giờ" = `start_time − now`.

**Cách đọc bảng TC ở §4.** Mỗi TC có: file test, tên method, kỹ thuật, bảng dữ liệu hoặc kỳ vọng, và dòng **"Không có trong test"** khi bản 002 mô tả thêm một kiểm tra mà test thật **chưa** làm (để người đọc biết đâu là kỳ vọng của đặc tả, đâu là thứ test đang bảo vệ).

---
## 4. Test Case Specification

> **TC ID:** `M3-TC-<loại>-<NNN>` viết tắt `TC-UNIT-NNN`, `TC-INT-NNN`, `TC-E2E-NNN` cho khớp IMP-003 §13.
> **Status:** 🔴 chưa viết / 🟡 đã viết nhưng đang đỏ / 🟢 đang xanh. Ở commit `2bd0764`: mọi TC-UNIT 🟢, mọi TC-INT và TC-E2E 🔴 (chưa viết, kiểm tay). Từ v3.2 thêm TC-UNIT-041…056 🟢, TC-INT-016…020 và TC-E2E-012…015 🔴.
> **Quy ước mã trong `@DisplayName`:** 50 test mang mã `TC-UNIT-001…025` ngay trong tên hiển thị. 82 test còn lại chưa gắn mã (viết sau khi bản 002 đóng băng); tài liệu này gom chúng vào TC-UNIT-026…039 và ghi tên method để truy vết. **Không đổi code test** (quyết định chủ Module 3), nên việc gắn mã nằm ở tài liệu. **Từ v3.2:** 26 test của ba file mới (`SpaSessionCloseTest`, `SpaCancelReassignTest`, `SpaReceptionIncludedTest`) mang mã TC-UNIT-041…055 ngay trong `@DisplayName`; hai test Admin của `TherapistSessionServiceImplTest` vẫn chưa gắn mã, được gom vào TC-UNIT-056.
> **Cách dựng test trong code (thay cho Mockito):**
>
> ```java
> FakeSpaDb db = FakeSpaDb.fixture();                       // dữ liệu mới cho mỗi test (Props Isolation)
> db.s801();                                                // thêm phiên mẫu khi cần
> SpaSessionService g = db.services(FakeSpaDb.clockBase()).guest();
> assertEquals("M3-005", assertThrows(BusinessException.class, () -> g.bookIncludedSession(...)).getCode());
> assertTrue(db.indexOfCall("lockRoomBooking:17") < db.indexOfCall("countIncludedUsed:17"));   // thứ tự khoá
> assertEquals(0, db.countCalls("insert"));                 // "không ghi gì"
> ```
>
> `FakeSpaDb.calls` ghi mọi lời gọi DAO dưới dạng chuỗi `tên:tham số…` (vd. `updateStatusByTherapist:801:Completed:2026-10-21T11:40`, `insertCharge:12:Extra Spa Session:<mô tả>:85.00:M3`) cùng `commit`, `rollback`, `close`, `autoCommit:true`, `sql:SET LOCK_TIMEOUT <n>`. `failOn.put("<tên DAO method>", SQLException)` ép lỗi SQL. **Giới hạn đã biết:** `indexOfCall` trả −1 khi không có lời gọi, nên `indexOfCall(A) < indexOfCall(B)` chỉ phát hiện việc **đảo thứ tự**, không phát hiện việc **bỏ hẳn** một lời gọi khoá; việc bỏ khoá chỉ TC-INT tay và rà `grep` (IMP-003 §11.4) bắt được. Test **không** chạy SQL thật, nên không chứng minh được câu SQL (Q-OVL-*, Q-HEALTH, Q-CREDIT…) — việc đó thuộc TC-INT.

---

### UNIT TESTS

### TC-UNIT-001 — Biên khoảng `[s, e)`: kết thúc 11:00 không chặn bắt đầu 11:00

**Severity:** `CRITICAL` · **Feature:** `SpaSlotFinder.overlaps()` · **Condition:** TC-COND-001 · **Technique:** BVA
**Test:** `service/impl/SpaSlotFinderTest.overlapIsHalfOpen` · **Status:** 🟢
**Oracle:** Data BR #6, ADR-M3-002

| # | Khoảng A | Khoảng B | Kỳ vọng |
|---|----------|----------|---------|
| 1 | 10:00–11:00 | 11:00–12:00 | `false` (chạm biên) |
| 2 | 10:00–11:00 | 10:59–12:00 | `true` (lệch 1 phút) |
| 3 | 10:00–11:30 | 10:30–11:00 | `true` (B nằm trong A) |
| 4 | 10:30–11:00 | 10:00–11:30 | `true` (đối xứng) |
| 5 | 09:00–10:00 | 10:00–11:00 | `false` |
| 6 | 09:00–10:00 | 11:00–12:00 | `false` |

Sáu dòng chạy trong **một** method bằng vòng lặp (không dùng `@ParameterizedTest`); mỗi `assertEquals` mang nhãn dòng để biết dòng nào lỗi.
**FAIL — dấu hiệu lỗi:** dòng 1 hoặc 5 trả `true` (dùng `<=`).

---

### TC-UNIT-002 — Lưới giờ, bước 30 phút, buổi nằm trong ca

**Severity:** `HIGH` · **Feature:** `SpaSlotFinder.find()` · **Condition:** TC-COND-002 · **Technique:** BVA + EP
**Test:** `SpaSlotFinderTest.slotMustEndInsideShift`, `lastSlotEndsAtClose`, `threeShiftsGiveContinuousGrid`, `gridRespectsOpeningHours` · **Status:** 🟢
**Oracle:** UC12 bước 1–7, ADR-M3-002, Q11
**Cấu hình của test:** helper `find(...)` dựng thẳng `SlotFinderInput` với mở 08:00, đóng 22:00, bước 30′, nghỉ 0 (giờ mở / đóng và bước trùng `SpaSchedulingPolicy.defaults()`, xem FX-007; nghỉ 0 để các kết quả không bị khoảng nghỉ làm lệch).

| # | Ca đưa vào | Dịch vụ | Kỳ vọng |
|---|------------|---------|---------|
| 1 | Chỉ T1 08:00–13:00 | 60′ | Đúng **9** slot `08:00 … 12:00`; slot đầu `08:00`, slot cuối `12:00–13:00` (kết thúc đúng cuối ca) **có**; `12:30` **không**; `reason = NONE`; tên therapist `Maya Chen` |
| 2 | Chỉ T4 17:00–22:00 | 60′ | 9 slot, slot cuối `21:00`; `21:30` **không** có |
| 3 | `shiftsD21()` (3 ca gối nhau) | 60′ | **27** slot liên tục; slot `12:00` gán T1 (21), `12:30` gán T2 (22), `17:00` gán T4 (25) |
| 4 | Ca synthetic T1 07:00–12:00, `earliestStart = 06:00` | 60′ | Slot đầu tiên là `08:00` (không sinh slot trước giờ mở cửa) |
| 5 | Ca synthetic T1 18:00–23:00 | 60′ | Slot cuối cùng là `21:00` (không vượt giờ đóng cửa dù ca dài hơn) |

Phòng dùng chung: `massageRooms()` (31 `Massage`, 32 `massage`), không có phiên nào, người nhận 1002.
**Lưu ý lưới thật:** ứng dụng chạy với mở 09:00 và bước 15′ (`web.xml`), nên con số 9 / 27 chỉ đúng cho lưới thử. Cấu hình thật được kiểm ở TC-UNIT-009 và TC-INT-012.

---

### TC-UNIT-003 — Phiên đang chiếm chỗ chỉ chặn slot chồng lấn

**Severity:** `CRITICAL` · **Feature:** `SpaSlotFinder.find()` · **Condition:** TC-COND-002 · **Oracle:** BR-01
**Test:** `SpaSlotFinderTest.occupiedBlocksOnlyOverlaps` · **Status:** 🟢

| # | Dữ liệu (dịch vụ 60′) | Kỳ vọng |
|---|------------------------|---------|
| 1 | Ca T1 08:00–13:00; chỉ phòng 31; phiên của T1 ở phòng 31 lúc 10:00–11:00 | Không có slot `09:30`, `10:00`, `10:30`; **có** `09:00` và `11:00` |
| 2 | Ca T1 và T2 cùng 08:00–13:00; chỉ phòng 31; phiên của **T2** ở phòng 31 lúc 10:00–11:00 | Slot `10:00` **không** có (phòng bận dù T1 rảnh) |
| 3 | Ca T1 08:00–13:00; phòng 31, 32; phiên của T1 ở phòng 32 lúc 10:00–11:00 | Slot `10:00` **không** có (T1 bận dù phòng 31 rảnh) |

Danh sách `occupied` đưa vào đã là phiên `Scheduled` (L4); việc `Completed` / `No-Show` / `Cancelled` không chặn do câu SQL — kiểm ở TC-INT-004.

---

### TC-UNIT-004 — Buổi phải nằm trọn trong một ca; Q12 nghỉ giữa hai buổi

**Severity:** `CRITICAL` · **Feature:** `SpaSlotFinder.find()` · **Condition:** TC-COND-002 · **Oracle:** Q11, Q12, I12, ADR-M3-002
**Test:** `SpaSlotFinderTest.ninetyMinutesMustFitOneShift` (phần A, mã TC trong tên) và `therapistBreakBetweenSessions` (phần B, **không** mang mã TC trong `@DisplayName`) · **Status:** 🟢

**Phần A** — `shiftsD21()`, `massageRooms()`, không có phiên, `earliestStart = 08:00`:

| # | Dịch vụ | Slot | Kỳ vọng |
|---|---------|------|---------|
| 1 | 14 (90′) | 11:30 | **có**, T1 (11:30–13:00) |
| 2 | 14 (90′) | 12:00 | **không** — T1 hết ca 13:00, T2 bắt đầu 12:30 |
| 3 | 14 (90′) | 12:30 | **có**, T2 |
| 4 | 14 (90′) | 16:00 | **có**, T2 (16:00–17:30) |
| 5 | 14 (90′) | 16:30 | **không** — T2 hết 17:30, T4 bắt đầu 17:00 |
| 6 | 14 (90′) | 20:30 / 21:00 | 20:30 **có** (T4), 21:00 **không** |
| 7 | 11 (60′) | 12:00 | **có**, T1 |

Tổng số slot dịch vụ 90′ = **24**.
**FAIL — dấu hiệu lỗi:** dòng 2 có slot (ghép hai ca liên tiếp, hoặc chỉ kiểm tra giờ bắt đầu).

**Phần B — Q12** (chỉ T1 ca 08:00–13:00, dịch vụ 11 60′, T1 đã có phiên 10:00–11:00 ở phòng 32, lưới 15′):

| # | Nghỉ (`breakMinutes`) | Slot | Kỳ vọng |
|---|----------------------|------|---------|
| 8 | 0 | 09:00, 11:00 | **có** — nối sát buổi 10:00–11:00 |
| 9 | 15 | 08:45 | **có** — kết thúc 09:45, nghỉ đủ 15′ |
| 10 | 15 | 09:00 | **không** — kết thúc 10:00, không có giờ nghỉ |
| 11 | 15 | 11:00 / 11:15 | 11:00 **không**, 11:15 **có** |

**Dưới khoá:** xem TC-UNIT-029 (`therapistBreakUnderLock`).

---

### TC-UNIT-005 — Lý do rỗng; bỏ slot người nhận đã có phiên; bỏ slot trước lead time

**Severity:** `HIGH` · **Feature:** `SpaSlotFinder.find()` · **Condition:** TC-COND-002 · **Oracle:** UC12 EF12-1, EF12-2, EF12-3; I5; ADR-M3-002
**Test:** `SpaSlotFinderTest.emptyReasons`, `recipientAndLeadTime` · **Status:** 🟢

| # | Dữ liệu (dịch vụ 60′, trừ khi ghi) | Kỳ vọng |
|---|-------------------------------------|---------|
| 1 | `shifts = []` | `reason = NO_THERAPIST` |
| 2 | Ca T1 08:00–09:00; T1 bận 08:00–09:00 (phòng 32) | `NO_THERAPIST` |
| 3 | Ca T1 08:00–13:00; `rooms = []`; dịch vụ 45′ (hạng mục không có phòng) | `NO_ROOM` |
| 4 | Ca T1 08:00–10:00; chỉ phòng 31; T1 bận 09:00–10:00 (phòng khác); phòng 31 bận 08:00–09:00 (therapist khác) | `NO_PAIR` — T1 rảnh lúc 08:00, phòng rảnh lúc 09:00, không lúc nào cùng rảnh |
| 5 | `shiftsD21()`; người nhận 1002 có buổi 13:00–14:00 ở phòng 32 với therapist 99 (không có ca) | Với 1002: không có slot `12:30`, `13:00`, `13:30` (chồng lấn buổi của chính người nhận) |
| 6 | Như #5 nhưng người nhận 1003 | Có slot `13:00`, gán T2 (22), phòng 31 vẫn trống |
| 7 | `shiftsD21()`, `earliestStart = 10:00` (now 09:00 + lead 60′) | Slot đầu tiên là `10:00` |

**FAIL — dấu hiệu lỗi:** dòng 4 trả `NO_ROOM` hoặc `NO_THERAPIST` (kiểm tra từng chiều riêng thay vì ghép cặp).

---

### TC-UNIT-006 — Thứ tự chọn therapist; chia đều

**Severity:** `MEDIUM` · **Feature:** `SpaSlotFinder.find()` · **Oracle:** ADR-M3-002, Q12
**Test:** `SpaSlotFinderTest.therapistOrdering` (có mã TC) và `evenSpreadAcrossShift` (**không** mang mã TC) · **Status:** 🟢

**Phần A** — ca T1 (21) và T2 (22) cùng 08:00–13:00, `massageRooms()`, dịch vụ 60′, xét slot 10:00:

| # | Dữ liệu | Kỳ vọng |
|---|---------|---------|
| 1 | Cùng rảnh, `preferredTherapistId = 22` | T2 |
| 2 | Không ưu tiên; T1 có 2 phiên khác trong ngày (08:00, 12:00), T2 có 0 | T2 (ít phiên hơn) |
| 3a | Không ưu tiên; cùng số phiên (0); slot 10:00 là khung thứ 4 của lưới 30′ từ 08:00 | T1 (xoay vòng theo thứ tự khung) |
| 3b | Như 3a, xét slot 10:30 (khung thứ 5) | T2 |
| 4 | Ưu tiên T2 nhưng T2 bận 10:00–11:00 | T1 (ưu tiên chỉ là gợi ý ở bước tìm slot) |
| 5 | Lưới không ưu tiên không rỗng | `slots()` có phần tử |

**Phần B — chia đều (Q12):** 4 therapist (7, 10, 14, 16) cùng ca 09:00–13:30, lưới 15′, nghỉ 15′, chưa ai có phiên, dịch vụ 60′: `09:00 → 7`, `09:15 → 10`, `09:30 → 14`, `09:45 → 16`, `10:00 → 7`; cả 4 người đều xuất hiện; số khung của người nhiều nhất hơn người ít nhất không quá 1.

> Phòng được chọn lúc khoá, không có trong `SlotDto`; thứ tự phòng (id tăng dần) kiểm ở TC-UNIT-029 (`bookIncludedHappyPath`) và TC-INT-002 (tay).

---

### TC-UNIT-007 — Gợi ý ngày khác (AF11-1)

**Severity:** `MEDIUM` · **Feature:** `SpaAvailabilityServiceImpl.suggestNextDates()` · **Condition:** TC-COND-006 · **Oracle:** UC11 AF11-1; `spa.suggest.days`; Q16
**Test:** `service/impl/SpaAvailabilityServiceImplTest.suggestsWithinStay` · **Status:** 🟢
**Dữ liệu:** `FakeSpaDb.fixture()` (FX-004: 22/10 có ca, 23/10 không có ca, 24/10 có ca của T1); người nhận 1002; dịch vụ 11; ngày cuối được xét = 24/10 (tham số `lastAllowedDate`); `suggestDays = 3`.

| # | Ngày đang xem | Kỳ vọng |
|---|---------------|---------|
| 1 | 2026-10-21 | `[2026-10-22, 2026-10-24]` (23/10 không có ca) |
| 2 | 2026-10-23 | `[2026-10-24]` |
| 3 | 2026-10-24 | `[]` |

Kiểm tra thêm: `findAvailableShiftsByDate` gọi **tối đa 3 lần** (không quét vô hạn) và có lời gọi `findAvailableShiftsByDate:2026-10-22:Spa Therapist`.
**Lưu ý Q16:** test truyền thẳng `24/10` làm ngày cuối được xét; việc service tự tính `lastSpaDay` (= 23/10 vì check-out 24/10) kiểm ở TC-UNIT-029 (`checkOutDayIsNotBookable`, `lastDay.getSuggestedDates()` rỗng) và TC-UNIT-020 (`findSlotsReschedule`, `suggestedDates = []`).

---

### TC-UNIT-008 — Máy trạng thái `SpaSessionStatus`

**Severity:** `HIGH` · **Feature:** `SpaSessionStatus` · **Condition:** TC-COND-007 · **Technique:** State Transition
**Test:** `constant/SpaSessionStatusTest.transitionTableIsExact`, `dbValues` · **Status:** 🟢 · **Oracle:** IMP-003 §6.8

- **Chuyển tiếp hợp lệ (đúng 4 cặp):** `SCHEDULED → SCHEDULED` (đổi lịch), `SCHEDULED → COMPLETED`, `SCHEDULED → NO_SHOW`, `SCHEDULED → CANCELLED`. Không có chuyển tiếp nào ra khỏi `COMPLETED`, `NO_SHOW`, `CANCELLED`. Tổng: 4 cặp `true`, 12 cặp `false` (test đếm `trueCount == 4`).
- Enum có **đúng 4** giá trị.
- `fromDbValue("No-Show") == NO_SHOW`; `fromDbValue("Cancelled") == CANCELLED`; `fromDbValue("Pending Payment")` và `fromDbValue("bogus")` ném `IllegalArgumentException` (Q4 — trạng thái thanh toán đã bỏ).
- `occupiesSlot()` là `true` **chỉ** cho `SCHEDULED`.
- **v3.2:** bảng chuyển tiếp thường **không đổi** (vẫn đúng 4 cặp `true`). Đường hiệu chỉnh của Admin (`Completed` ↔ `No-Show`, → `Cancelled`) là bảng riêng `canCorrectTo()` — xem TC-UNIT-046; test này vẫn khẳng định `COMPLETED.canTransitionTo(NO_SHOW) == false`.

---

### TC-UNIT-009 — `SpaSchedulingPolicy`: cấu hình và hạn 24 giờ

**Severity:** `HIGH` · **Feature:** `SpaSchedulingPolicy` · **Condition:** TC-COND-008, TC-COND-017 · **Technique:** BVA
**Test:** `util/SpaSchedulingPolicyTest.defaults`, `invalidValues`, `canChangeOnlyWhenMoreThan24h` · **Status:** 🟢 · **Oracle:** IMP-003 §11.1; Q10, Q12

**Phần A — đọc cấu hình**

- Không có tham số → `08:00 / 22:00 / 30 / 60 / 24 / 3 / 5000 / 500 / 200 / 15` (FX-007; `15` = `therapistBreakMinutes`).
- `spa.slot.stepMinutes = "15"` → 15.
- `spa.slot.stepMinutes = "0"`, `"-5"`, `"abc"` → `IllegalStateException`, thông báo có tên tham số.
- `spa.openTime = "22:00"`, `spa.closeTime = "08:00"` (mở ≥ đóng) → `IllegalStateException`.

**Phần B — `canChange(start, now)`**, `start = 2026-10-22T10:00`

| # | `now` | Còn lại | Kỳ vọng |
|---|-------|---------|---------|
| 1 | 2026-10-21T09:58 | 24h02′ | `true` |
| 2 | 2026-10-21T09:59 | 24h01′ | `true` |
| 3 | 2026-10-21T10:00 | **24h00′** | `false` (đã chốt) |
| 4 | 2026-10-21T10:01 | 23h59′ | `false` |
| 5 | 2026-10-22T10:30 | đã qua giờ hẹn | `false` |

**Không có trong test:** đọc `spa.openTime` / `spa.minLeadMinutes`… từ `web.xml` thật (`fromServletContext`) — chỉ `fromParams` được kiểm.
**FAIL — dấu hiệu lỗi:** dòng 3 trả `true` (dùng `!now.isAfter(start.minusHours(24))`).

---

### TC-UNIT-010 — `CreditCalculator`: hạn mức dùng chung của phòng

**Severity:** `CRITICAL` · **Feature:** `CreditCalculator.remaining()` · **Condition:** TC-COND-004, TC-COND-005 · **Technique:** Decision Table
**Test:** `service/impl/CreditCalculatorTest.table` (7 dòng trong một method) · **Status:** 🟢 · **Oracle:** D3, L5, L6, Q6

Tham số đưa vào `remaining(included, used, quota, usedForService)`:

| # | `included` | `used` | `quota` | `usedForService` | `remainingTotal` | `remainingForService` | `includedBookable` | `paidAllowed` (= `!includedBookable`) |
|---|-----------|--------|---------|------------------|------------------|-----------------------|--------------------|---------------|
| 1 | 3 | 0 | 2 | 0 | 3 | 2 | ✅ | ❌ |
| 2 | 3 | 2 | 2 | 1 | 1 | 1 | ✅ | ❌ |
| 3 | 3 | 3 | 2 | 1 | 0 | 1 | ❌ (phòng hết) | ✅ |
| 4 | 3 | 2 | 2 | 2 | 1 | 0 | ❌ (dịch vụ hết quota) | ✅ — phòng còn buổi nhưng dịch vụ hết quota → trả phí được (Q6) |
| 5 | 3 | 2 | 1 | 0 | 1 | 1 | ✅ (`used` đã gồm 1 `No-Show` — L6) | ❌ |
| 6 | 0 | 0 | 0 | 0 | 0 | 0 | ❌ (gói không có spa) | ✅ |
| 7 | 3 | 1 | 0 | 0 | 2 | 0 | ❌ (dịch vụ không thuộc gói) | ✅ — phòng còn buổi, dịch vụ ngoài gói trả phí được (Q6) |

> "No-Show vẫn tính" và "Cancelled không tính" nằm ở **câu SQL** đếm — kiểm ở TC-INT-003 và TC-INT-007 (tay). Dòng 5 chỉ kiểm phép tính khi `used` đã cộng cả No-Show. Hạn mức theo phạm vi dòng gói: TC-UNIT-026.

**Ghi chú v3.8 (Q14):** thêm bản 5 tham số `remaining(included, used, quota, usedForService, sessionsNeeded)`: `includedBookable` cần còn ≥ `sessionsNeeded` ở cả tổng của phòng lẫn dịch vụ (Massage đôi: 2). Bảng trên là `sessionsNeeded = 1` (bản 4 tham số, không đổi). Trường hợp cần 2 buổi **chưa** có dòng trong `CreditCalculatorTest`; được kiểm qua Service ở TC-UNIT-059 #4 (`needsTwoCredits`: còn 1 buổi Massage đôi → `M3-006`).

---

### TC-UNIT-011 — Đổi lịch: biên 24 giờ, giữ giá

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl.rescheduleSession()` · **Condition:** TC-COND-008 · **Oracle:** UC11 AF11-2, Q10, L3, L22
**Test:** `SpaSessionServiceImplTest.rescheduleBoundary`, `rescheduleValidation` · **Status:** 🟢
**Dữ liệu:** `db.s802()` (M, trả phí 85.00, T2, 22/10 10:00–11:30), mọi khoá thành công.

| # | Clock | Người gọi | `newStartTime` (therapist 22) | Kỳ vọng |
|---|-------|-----------|-------------------------------|---------|
| 1 | 21/10 09:59 (còn 24h01′) | M (1002/102) | 22/10 10:30 | Thành công; giờ bắt đầu = 10:30; `chargeAmount` vẫn 85.00; `updateSchedule` gọi **1** lần; `insertCharge` **0** lần; có lời gọi `existsOverlapForTherapist:22:802` (loại chính buổi 802 — L22) |
| 2 | 21/10 10:00 (còn đúng 24h) | M | 22/10 10:30 | `M3-008`; `updateSchedule` **không** gọi |
| 3 | 21/10 10:01 | M | 22/10 10:30 | `M3-008` |
| 4 | 20/10 08:00 | M | 20/10 08:30 (trước `now` + 60′) | `M3-010` |
| 5 | 20/10 08:00 | M | 22/10 10:15 (không nằm trên lưới 30′) | `M3-010` |
| 6 | 20/10 08:00 | 1004/104 (ở phòng khác) | 22/10 10:30 | `M3-003` |
| 7 | 20/10 08:00 | M | 22/10 12:00 (12:00–13:30, vượt ca 08:00–13:00 của T2) | `M3-010` (kiểm tra ca dưới khoá) |

Sau các dòng 4–7 có lời gọi `rollback`.
**Không có trong test:** bản 002 có dòng "đổi sang giờ trong ngày, chỉ cần ≥ `now` + lead, không cần còn hơn 24h"; test thật không có dòng đó. Bản 002 cũng kiểm `excludeSessionId` ở cả ba `existsOverlap*`; test thật chỉ kiểm lời gọi của therapist.

---

### TC-UNIT-012 — Hết buổi trong gói dưới khoá → `M3-005`, không ghi

**Severity:** `CRITICAL` · **Feature:** `SpaSessionServiceImpl.bookIncludedSession()` + `SpaBookingEngine.lockAndValidate()` · **Condition:** TC-COND-004 · **Oracle:** UC11 EF11-2, D3, AD 3.1
**Test:** `SpaSessionServiceImplTest.creditExhaustedUnderLock`, `serviceQuotaExhausted` · **Status:** 🟢

**Kịch bản chính** — `db.exhaustCredits(17, 1001)` (phòng đã dùng đủ 3 buổi); M đặt dịch vụ 11, T1, 21/10 10:00:

- Ném `BusinessException("M3-005")`.
- `insert` **0** lần; có `rollback`; **không** có `commit`.
- Thứ tự: `indexOfCall("lockRoomBooking:17") < indexOfCall("countIncludedUsed:17")` (đếm **sau** khi khoá — D3).
- `getBookingPage(1002)` với cùng dữ liệu: `remainingTotal = 0`; `paidServices` có **5** dịch vụ (11…15; không có 16 vì ngừng bán); **không** dịch vụ nào `includedAvailable`.

**Biến thể — quota dịch vụ:** RB-17 có phiên 701 (P, dịch vụ 11, `Completed`, 20/10) và 702 (N, dịch vụ 11, `Scheduled`, 23/10) → phòng còn buổi nhưng dịch vụ 11 hết quota (`quantity = 2`) → `M3-006`, `insert` **0** lần.
**Không có trong test:** biến thể quota không kiểm `rollback`.

---

### TC-UNIT-013 — Ghi chú của khách được mã hoá trước khi xuống DAO

**Severity:** `CRITICAL` · **Legal:** NĐ 356/2025 · **Feature:** `SpaSessionServiceImpl.bookIncludedSession()` · **Condition:** TC-COND-009 · **Oracle:** Data BR #5, ADR-M3-005
**Test:** `SpaSessionServiceImplTest.notesEncrypted` (+ `bookIncludedHappyPath` cho ghi chú trống) · **Status:** 🟢
**Thiết lập:** `SpaCrypto.initForTest(new byte[32])` (gọi trong `FakeSpaDb.fixture()`).

| # | `notes` gửi lên | Kết quả |
|---|-----------------|---------|
| 1 | `"Prefer gentle pressure around lower back"` | `spa_session.notes` lưu xuống DAO bắt đầu bằng `"v1:"`, **khác** bản rõ; `SpaCrypto.decrypt(...)` trả lại đúng bản rõ |
| 2 | `"  "` (chỉ khoảng trắng) | `notes = NULL` (kiểm trong `bookIncludedHappyPath`) |
| 3 | 500 ký tự | Đặt thành công |
| 4 | 501 ký tự | `M3-001`; **không** cấp connection (`issuedConnections` rỗng); `lockRoomBooking` **0** lần |

Kiểm tra thêm: log của logger `com.grandhaven` (gắn `Handler` bắt log) **không** chứa chuỗi `"lower back"`.
**Không có trong test:** `notes = null` (khác `"  "`) chưa có dòng riêng; không kiểm log riêng của `SpaBookingEngine`.

---

### TC-UNIT-014 — Buổi trả phí: chặn dịch vụ còn đặt được trong gói, giá từ DB, đúng một dòng phí, không thu tiền

**Severity:** `CRITICAL` · **Feature:** `SpaSessionServiceImpl.bookPaidSession()` · **Condition:** TC-COND-005, TC-COND-010 · **Oracle:** ADR-M3-006, D4, Q3, Q4, Q6, Q8
**Test:** `SpaSessionServiceImplTest.paidSession`, `paidSessionErrors`, `noPaymentDependencies` · **Status:** 🟢

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1, 2 | Phòng hết buổi (`exhaustCredits`); M đặt dịch vụ 14, T4 (25), 22/10 13:00, lặp cho **cả** `ROOM` và `PAY_AT_USE` (vòng `PaymentMode.values()`) | Phiên `isExtra = true`, `paymentMode` đúng chế độ, `chargeAmount = 85.00` (`compareTo`); **đúng 1** `insertCharge:12:Extra Spa Session:Spa: Hot Stone Ritual - session #<id>:85.00:M3`; thứ tự `insert` → `findOpenByRoomBookingForUpdate` → `insertCharge`; `commit` **đúng 1** lần |
| 3a | Phòng còn 1 buổi (phiên dịch vụ 11 và 13 đã dùng), dịch vụ 14 (ngoài gói) | Thành công, 1 `insertCharge` (Q6) |
| 3b | Cùng dữ liệu, dịch vụ 11 (đã dùng 1/2, còn quota) | `M3-018`; `insert` **0**, `insertCharge` **0**; `lockRoomBooking:17` trước `countIncludedUsed:17` |
| 3c | Phòng còn 1 buổi nhưng dịch vụ 13 đã hết quota (1/1) | Thành công (`isExtra = true`) |
| 4 | Folio của RB-17 là `Finalized` (không còn `Open`), phòng hết buổi | `M3-011`; có `rollback`; **không** `commit` |
| 5 | Dịch vụ 16 (ngừng bán), phòng hết buổi | `M3-006` |
| 6 | Reflection trên constructor `SpaSessionServiceImpl` và `SpaBookingEngine` | Không tham số nào có tên chứa `Payment`, trừ enum `PaymentMode` |
| 7 | Reflection trên `PaidSpaBookingRequest` | Không có field tên chứa `price` hoặc `amount` |

**Không có trong test:** bản 002 kiểm thêm thứ tự `auditLogDao.insert` sau `insertCharge`, và dòng "P không đăng nhập vẫn đặt được (D4)". Test thật không có hai kiểm tra đó. Giả mạo giá qua HTTP: TC-E2E-006 (tay).

---

### TC-UNIT-015 — Khách huỷ buổi (AF11-2, L21)

**Severity:** `CRITICAL` · **Feature:** `SpaSessionServiceImpl.cancelSession()` · **Condition:** TC-COND-008, TC-COND-010 · **Oracle:** AF11-2, Q10, L21, ADR-M3-006
**Test:** `SpaSessionServiceImplTest.guestCancelIncluded`, `guestCancelPaid` · **Status:** 🟢

| # | Phiên | Người gọi | Clock | Kỳ vọng |
|---|-------|-----------|-------|---------|
| 1 | S805 (trong gói) | M | 20/10 08:00 | Phản hồi `Cancelled`, `cancellable = false`; `findOpenByRoomBookingForUpdate` **0**, `insertCharge` **0**, `lockTherapist` **0**; `lockRoomBooking:17` trước `lockSession:805`; audit cuối chứa `"cancelledBy":"GUEST"` |
| 2 | S805 | M | 21/10 11:59 (còn 24h01′) | Thành công |
| 3 | S805 | M | 21/10 12:00 (còn đúng 24h) | `M3-008`; `cancelScheduled` **0** lần |
| 4 | S802 (trả phí 85.00) | M | 20/10 08:00 | Gọi `insertCharge:12:Extra Spa Session:Huỷ spa: Hot Stone Ritual - session #802:-85.00:M3`; **tổng** `amount` của các dòng phí `session #802` = 0 (I7) |
| 5 | S802, folio là `Finalized` | M | 20/10 08:00 | `M3-011`; `rollback` |
| 6 | S805 | 1004/104 (phòng khác) | 20/10 08:00 | `M3-003` |
| 7 | S805 đã đổi sang `Completed` (không còn `Scheduled`) | M | 20/10 08:00 | `M3-009` (CAS 0 dòng) |

**Không có trong test:** chuỗi `"reversalLineItemId"` trong audit; thứ tự đầy đủ `lockSession → cancelScheduled → findOpen… → insertCharge → audit` (chỉ kiểm `lockRoomBooking` trước `lockSession`).

**Ghi chú v3.8 (Q14):** buổi thuộc cặp Massage đôi bị huỷ cùng buổi còn lại (hai dòng phí âm nếu trả phí, tính 1 lượt tự huỷ) — kiểm ở TC-UNIT-059 #7 (`cancelOneCancelsBoth`). Các dòng trên dùng buổi đơn nên không đổi.

---

### TC-UNIT-016 — Lễ tân huỷ buổi (L21)

**Severity:** `HIGH` · **Feature:** `ReceptionSpaServiceImpl.cancelSession()` · **Condition:** TC-COND-011 · **Oracle:** L21, ADR-M3-006, IMP-003 §6.8
**Test:** `service/impl/ReceptionSpaServiceImplTest.reasonValidation`, `receptionCancelTiming` · **Status:** 🟢 · **Người gọi:** lễ tân 301

| # | `reason` | Clock | Phiên | Kỳ vọng |
|---|----------|-------|-------|---------|
| 1 | `null`, `""`, `"   "`, 201 ký tự (vòng lặp) | 21/10 08:00 | S801 | `M3-001`; **không** cấp connection |
| 2 | 200 ký tự | 21/10 08:00 | S801 | Thành công, `status = Cancelled` |
| 3 | `"Therapist nghi om"` | 21/10 08:00 (còn 2 giờ) | S801 | Thành công — **không** áp hạn 24h; audit chứa `"cancelledBy":"RECEPTIONIST"` và lý do; `accountId = 301` |
| 4 | như trên | 21/10 09:59 | S801 | Thành công |
| 5 | `"Khach nho"` | 21/10 10:00 (đúng giờ bắt đầu) | S801 | `M3-009` |
| 6 | `"Khach nho tai quay"` | 20/10 08:00 | S802 (trả phí) | `insertCharge:12:Extra Spa Session:Huỷ spa: Hot Stone Ritual - session #802:-85.00:M3` |
| 7 | `"Khach nho"` | 20/10 08:00 | id 999999 | `M3-003` |

**Ghi chú v3.2 (gói B):** `ReceptionCancelRequest` có thêm `reasonCode` và `byAdmin`; hai tham số cũ vẫn dùng được (mã mặc định `OTHER`). Test cũ ở trên vẫn đúng: audit `cancelledBy` của lễ tân vẫn là `RECEPTIONIST`, còn cột `cancelled_by_role` ghi `RECEPTION` (hoặc `ADMIN`). Mã lý do, `byAdmin` và hoàn lại: TC-UNIT-050, 048.

**Không có trong test:** `correlationId` trong audit.

**Ghi chú v3.8 (Q14):** lễ tân huỷ một buổi của cặp Massage đôi → huỷ cả cặp, kiểm ở TC-UNIT-059 #8 (`receptionCancelsPair`). Các dòng trên dùng buổi đơn nên không đổi.

---

### TC-UNIT-017 — UC14: chỉ từ giờ bắt đầu (Completed: quá 50% thời lượng — Q30), chỉ Completed / No-Show, compare-and-set

**Severity:** `MEDIUM` · **Feature:** `TherapistSessionServiceImpl.markSessionStatus()` · **Condition:** TC-COND-007 · **Oracle:** UC14 điều kiện 2, AF14-1, L4, L11
**Test:** `service/impl/TherapistSessionServiceImplTest.markStatus`, `markStatusErrors`, `completeNeedsMoreThanHalf`, `demoBypassesHalfRule`; `util/SpaDemoConfigTest` (Q30) · **Status:** 🟢 · **Dữ liệu:** S801 (T1, bắt đầu 21/10 10:00)

| # | Clock | Người gọi | `newStatus` | Kỳ vọng |
|---|-------|-----------|-------------|---------|
| 1 | 21/10 09:59 | T1 (21) | COMPLETED | `M3-009`; `updateStatusByTherapist` **0** lần |
| 2 | 21/10 11:40 | T1 | COMPLETED | Gọi `updateStatusByTherapist:801:Completed:2026-10-21T11:40` (có `completedAt`) |
| 3 | 21/10 10:00 (đúng giờ bắt đầu) | T1 | NO_SHOW | Gọi `updateStatusByTherapist:801:No-Show:null` (không `completedAt`); thành công ngay từ giờ bắt đầu |
| 4 | 21/10 11:40, phiên đã `No-Show` | T1 | COMPLETED | `M3-009` (CAS cập nhật 0 dòng) |
| 5 | 21/10 11:40 | T1 | SCHEDULED hoặc CANCELLED | `M3-001` |
| 6 | 21/10 11:40 | T2 (22) | COMPLETED | `M3-003` |
| 7 | *(v3.4)* 21/10 10:00, 10:29 và đúng 10:30:00 (50% của S801 60 phút) | T1 | COMPLETED | `M3-023`; `updateStatusByTherapist` **0** lần; 09:59 vẫn `M3-009` (kiểm tra giờ bắt đầu đi trước) |
| 8 | *(v3.4)* 21/10 10:30:01 | T1 | COMPLETED | Thành công: `updateStatusByTherapist:801:Completed:2026-10-21T10:30:01`; audit `demoEarlyOutcome:false` |
| 9 | *(v3.4)* 22/10 10:45 và 10:46 (S802, 90 phút, T2) | T2 (22) | COMPLETED | 10:45 → `M3-023`; 10:46 → thành công |
| 10 | *(v3.4)* 21/10 10:00 | T1 | NO_SHOW | Thành công (`No-Show` không bị giới hạn 50%) — như dòng #3 |
| 11 | *(v3.4)* Demo mode bật, 21/10 10:10 (chưa quá 50%) | T1 | COMPLETED | Thành công; audit `demoEarlyOutcome:true`. Tắt demo (`false`) → `M3-023` (`demoBypassesHalfRule`) |

**Ghi chú v3.2 (gói A):** mỗi lần đóng còn ghi `outcome_*` (TC-UNIT-041); Admin / lễ tân đóng từ giờ kết thúc (`M3-021`, TC-UNIT-041, 042); buổi quá giờ không tự đóng (TC-UNIT-043). Sáu dòng trên **không đổi** và vẫn xanh.

**Ghi chú v3.4 (Q30):** sáu dòng đầu giữ nguyên và vẫn xanh (clock 11:40 đã quá 50%). `SpaDemoConfigTest` (4 test) kiểm ranh giới nghiêm ngặt của `isHalfElapsed` (49 phút 59 giây / đúng 30 phút / sau 30 phút 1 giây), thời lượng lẻ 45 phút (mốc 22 phút 30 giây), demo mode chỉ bỏ qua trong cùng ngày, và `canRecordOutcome` / `canStaffClose` không đổi. Giao diện: nút "Hoàn thành" ẩn tới mốc 50% (`session-detail.jsp`, chưa có test tự động — kiểm tay: mở buổi lúc 10:10 thấy dòng gợi ý "Có thể bấm Hoàn thành sau 10:30", nút "Khách không đến" vẫn bật).

**Không có trong test:** kiểm tra reflection rằng `TreatmentRoomDao` không phải dependency (L4). Chế độ demo: TC-UNIT-034.

---

### TC-UNIT-018 — UC13: chặn trước khi chạm hồ sơ; ba trạng thái hồ sơ; audit cùng connection

**Severity:** `CRITICAL` · **Legal:** GDPR Art. 5.1(c), NĐ 356/2025 · **Feature:** `TherapistSessionServiceImpl.getSessionDetail()` · **Condition:** TC-COND-012 · **Oracle:** BR-03, UC13 EF13-1, ADR-M3-003, L24
**Test:** `TherapistSessionServiceImplTest.blockedBeforeHealthAccess`, `healthStatuses`, `decryptAndFailures` · **Status:** 🟢 · **Clock:** 21/10 09:00

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | T2 (22) mở S801 (của T1) | `M3-003`; `findPhysicalForTherapist` **0** lần, `countUnconsented…` **0** lần; **0** dòng audit |
| 2 | T1 mở S803 (người nhận N, không có hồ sơ) | `healthStatus = NONE`, `physicalNotes` rỗng, `guestRequestNote = null` |
| 3 | T1 mở S804 (người nhận X, chỉ có hồ sơ chưa đồng ý) | `healthStatus = NOT_CONSENTED` |
| 4 | T1 mở S801 (người nhận M) | `healthStatus = PROVIDED`; 1 ghi chú `Lower-back sensitivity` với nội dung `Prefers light pressure` (đã giải mã); audit cuối có `action = READ`, `details` chứa `"sessionId":801` và `"records":1`, **không** chứa `Lower-back` |
| 5 | Như #4 | `Connection` truyền cho `findPhysicalForTherapist` và cho `audit:READ` là **cùng một** (so hậu tố định danh connection trong `calls`); `audit:READ` xảy ra **trước** `commit` cuối |
| 6 | S801 có `notes` mã hoá `"Please avoid peppermint oil"` | `guestRequestNote` trả đúng bản rõ |
| 7 | `notes = "v1:not-valid-ciphertext"` | `M3-017`; có `rollback` |
| 8 | `audit` ném `SQLException(547)` | `M3-017`; `rollback`; **không** `commit` |

**Thay đổi so với bản 002 (Q20):** bản 002 có dòng "phiên không phải hôm nay → `M3-003`". Từ v3.0 therapist xem mọi buổi được phân công, nên dòng đó **bỏ**; thay bằng kiểm tra ở TC-UNIT-034 (`detailOpensBeforeTheDay`). Dòng "ghi chú `NULL` / `''` không gọi `decrypt`" của bản 002 dùng `mockStatic`; test thật chỉ kiểm `guestRequestNote == null` (dòng 2).
**Không có trong test:** `"records":0` trong audit khi `NONE`.

---

### TC-UNIT-019 — UC15: người nhận thuộc phòng, chặn dịch vụ còn đặt được trong gói; DTO không có dữ liệu sức khoẻ

**Severity:** `HIGH` · **Feature:** `ReceptionSpaServiceImpl`, DTO `dto.response` / `dto.request` · **Condition:** TC-COND-005, TC-COND-013 · **Oracle:** BR-03, ADR-M3-007, Q6
**Test:** `ReceptionSpaServiceImplTest.recipientMustBeLinked`, `stayPage`, `bookExtra`, `dtoPrivacy` · **Status:** 🟢

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | `bookExtraSession` cho người nhận 1004 (không ở phòng 17), phòng hết buổi | `M3-014`; **không** cấp connection |
| 2 | `getStayPage(17)` khi phòng đã dùng dịch vụ 11 (1/2) và 13 (1/1) → còn 1 buổi | `remainingTotal = 1`; dịch vụ 11 `includedAvailable = true`; 13 và 14 `false`; `canBook = true`; **3** người trong `members`, người đầu là người đặt (`isBooker`) |
| 3 | `getStayPage(17)` khi phòng hết buổi | Không dịch vụ nào `includedAvailable`; `folioOpen = true`; **5** dịch vụ; `getStayPage(18).folioOpen = false` (folio `Finalized`); `getStayPage(19)` → `M3-002` |
| 4 | `bookExtraSession` N (1003), dịch vụ 14, `PAY_AT_USE`, phòng hết buổi | 1 `insertCharge`; `recipientGuestProfileId = 1003`; `paymentMode = PAY_AT_USE` |
| 5 | Phòng còn 1 buổi (dịch vụ 11 dùng 1/2); `bookExtraSession` **trả phí** dịch vụ 11 | `M3-018`; `insert` **0**. **Sửa ở v3.2 (gói C):** `findExtraSlots` cùng dịch vụ **không còn** ném `M3-018` — trả về khung giờ (`noSlots = false`, test `bookExtra` khẳng định); lễ tân đặt dịch vụ đó **vào gói** thì xem TC-UNIT-053 |
| 6 | Như #5 nhưng dịch vụ 14 (ngoài gói) | Thành công, 1 `insertCharge` (Q6) |
| 7 | Reflection trên `StaySearchResponse`, `ReceptionStayPageResponse`, `StayMemberDto`, `StaySessionDto`, `TherapistSessionResponse`, `SpaSessionResponse` | Không field nào có tên chứa `health`, `condition`, `allerg`, `notes`, `severity` |
| 8 | Reflection trên `ExtraSpaBookingRequest` | Không có field chứa `price`, `amount`, `notes` |

**Không có trong test:** kiểm tra riêng rằng không có DAO của `payment` được gọi ở dòng 4 (kiểm gián tiếp bằng reflection ở TC-UNIT-014). Bản 002 có dòng reflection cho `SpaBookingRequest` / `PaidSpaBookingRequest`; phần `PaidSpaBookingRequest` nằm ở TC-UNIT-014.

---

### TC-UNIT-020 — Tìm slot: kiểm tra trước khi tìm; chế độ đổi lịch

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl.findSlots()` · **Condition:** TC-COND-005, TC-COND-008 · **Oracle:** L22, Q6, Q7, Q16, `M3-002`
**Test:** `SpaSessionServiceImplTest.findSlotsChecks`, `findSlotsReschedule` · **Status:** 🟢

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Y (1005, không có phòng đang lưu trú) | `M3-002` |
| 2 | M, `date = 2026-10-25` (sau check-out 24/10) | `M3-002` |
| 3 | M, `INCLUDED`, dịch vụ 12 (không thuộc PK-11) | `M3-006` |
| 4 | M, `PAID`, dịch vụ 11 (thuộc gói, chưa dùng buổi nào) | `M3-018` |
| 5 | M, `PAID`, dịch vụ 14 (ngoài gói) | Tìm slot bình thường, không lỗi (Q6) |
| 6 | 1004 gọi với `excludeSessionId = 803` (phiên của phòng 17) | `M3-003` |
| 7 | M, `excludeSessionId = 805`, clock 21/10 12:00 (còn đúng 24h) | `M3-008` |
| 8 | M, `excludeSessionId = 805`, clock 20/10 08:00, phòng đã hết buổi (`exhaustCredits`) | **Không** `M3-005` / `M3-006` (bỏ kiểm tra quota khi đổi lịch); kết quả có slot; có lời gọi `findOccupyingByDate:2026-10-22:805` (loại chính buổi 805) |
| 9 | M, `INCLUDED`, `date = 2026-10-23` (không có ca) | `emptyReason = NO_THERAPIST`; `suggestedDates` **rỗng** (24/10 là ngày check-out nên không còn gợi ý được — Q16) |

**Thay đổi so với bản 002:** bản 002 dòng 8 kỳ vọng `suggestedDates = [2026-10-24]`; code hiện tại chặn ngày check-out (Q16) nên kỳ vọng là rỗng.

---

### TC-UNIT-021 — Khung transaction: ánh xạ lỗi SQL Server

**Severity:** `HIGH` · **Feature:** `SpaTransaction.execute()` (qua `bookIncludedSession`) · **Condition:** TC-COND-003 · **Oracle:** ADR-M3-001
**Test:** `service/impl/SpaTransactionTest.sqlErrorMapping` · **Status:** 🟢 · **Cách ép lỗi:** `db.failOn.put("lockTherapist", new SQLException("simulated", "40001", code))`

| # | `SQLException.getErrorCode()` | Kỳ vọng mã lỗi |
|---|-------------------------------|----------------|
| 1 | 1205 (deadlock victim) | `M3-007` |
| 2 | 1222 (lock timeout) | `M3-007` |
| 3 | 547 (FK) | `M3-017` |

Với **cả ba dòng**: có `rollback`; có `sql:SET LOCK_TIMEOUT -1` (khôi phục ở `finally`); có `autoCommit:true`; có `close`; `insert` **0** lần; `sql:SET LOCK_TIMEOUT 5000` xảy ra **trước** `lockRoomBooking`.
**Không có trong test:** log `SEVERE` có `correlationId=` và không chứa nội dung `notes` (kiểm tay bằng IMP-003 §14.2).

---

### TC-UNIT-022 — Trang xác nhận chỉ cho người trong phòng

**Severity:** `MEDIUM` · **Feature:** `SpaSessionServiceImpl.getSessionForOwner()` · **Condition:** TC-COND-016 · **Oracle:** UC11 bước 7, BR-03, Q18
**Test:** `SpaSessionServiceImplTest.ownerOnly` · **Status:** 🟢

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | 1004 xem S803 (người ngoài phòng 17) | `M3-003` |
| 2 | M xem S805 đã `Cancelled` | Trả về, `status = Cancelled`, `cancellable = false`, `reschedulable = false` |
| 3 | M xem S802, clock 20/10 08:00 | `extra = true`, `paymentMode = ROOM`, `cancellable = true` |
| 4 | Như #3, clock 21/10 10:00 | `cancellable = false` |

**Không có trong test:** `chargeAmount = 85.00` và `reschedulable = false` của dòng 4.

---

### TC-UNIT-023 — Trạng thái khung giờ và số chỗ (Q13)

**Severity:** `MEDIUM` · **Feature:** `SpaSlotFinder.find()` · **Condition:** TC-COND-019 · **Oracle:** Q13, ADR-M3-002, I4
**Test:** `SpaSlotFinderTest.slotStatusAndCapacity`, `slotEntriesShownOnlyInShift`, `fullDayKeepsEmptyReason` · **Status:** 🟢
**Dữ liệu:** ca T1 (21), T2 (22) cùng 08:00–13:00, `massageRooms()` (31, 32), dịch vụ 60′, lưới 30′.

| # | Dữ liệu | Kỳ vọng |
|---|---------|---------|
| 1 | Chưa ai bận | 08:00 `AVAILABLE`, `capacity = 2` |
| 2 | T1 + phòng 31 bận 10:00–11:00 | 10:00 `LAST_ONE`, `capacity = 1`, therapist = T2, 1 therapist rảnh, 1 phòng trống |
| 3 | T1 (phòng 31) và T2 (phòng 32) cùng bận 10:00–11:00 | 10:00 `FULL`, `capacity = 0`, `therapistAccountId = 0`, không có tên therapist; **không** nằm trong `slots()` |
| 4 | Chỉ phòng 31, hai therapist rảnh | Mọi slot `LAST_ONE` (phòng là nút thắt — mỗi phòng 1 chỗ); `freeTherapistCount = 2` |
| 5 | Chỉ T1 08:00–13:00; người nhận 1002 có buổi 11:00–12:00 (phòng 32, therapist 99); `earliestStart = 09:00` | 10:30, 11:30 `YOUR_BOOKING`; 11:00 không nằm trong `slots()`; 12:00 chọn được; 08:30 và 12:30 **không** có trên lưới; mục đầu là 09:00, mục cuối là 12:00; `gridIndex` liên tiếp |
| 6 | T1 bận 08:00–13:00 | `slots()` rỗng, `reason = NO_THERAPIST` (không đổi), 9 mục đều `FULL` |

**FAIL — dấu hiệu lỗi:** #4 trả `AVAILABLE` (tính số chỗ theo therapist, bỏ qua phòng); #3 có tên therapist (lộ người bận); #6 đổi lý do rỗng.

---

### TC-UNIT-024 — Mức còn chỗ theo ngày (Q13)

**Severity:** `LOW` · **Feature:** `SpaAvailabilityServiceImpl.summarizeDays()`, `DayAvailability.of()` · **Condition:** TC-COND-019 · **Technique:** BVA
**Test:** `SpaAvailabilityServiceImplTest.summarizesDays`, `dayAvailabilityThresholds` · **Status:** 🟢

| # | Dữ liệu | Kỳ vọng |
|---|---------|---------|
| 1 | Dịch vụ 11, kỳ lưu trú 20/10–24/10, FX-004; xét ngày 19, 21, 23, 25 | 19 `NONE` (trước nhận phòng), 21 `MANY`, 23 `NONE` (không có ca), 25 `NONE` (sau trả phòng); thứ tự khoá bản đồ giữ đúng thứ tự đầu vào |
| 2 | `of(0, 20)`, `of(4, 20)`, `of(5, 20)`, `of(20, 20)` | `NONE`, `FEW`, `MANY`, `MANY` (ngưỡng 25%); `FEW.getCssName() = "few"` |

---

### TC-UNIT-025 — Gộp lưới giờ thành ô hiển thị (Q13)

**Severity:** `LOW` · **Feature:** `SlotSearchResponse.getMorningItems()` / `getAfternoonItems()` / `getEveningItems()`, `SlotDto` · **Condition:** TC-COND-019
**Test:** `dto/response/SlotSearchResponseTest.groupsConsecutiveUnavailable`, `periodsFollowShifts`, `slotFactories` · **Status:** 🟢

| # | Dữ liệu (lưới 15′ từ 09:00) | Kỳ vọng |
|---|------------------------------|---------|
| 1 | Khung 0 chọn được; 1–3 `FULL`; 4 chọn được; 5 `FULL`; 7 `FULL`; 8 `YOUR_BOOKING` | 6 ô: [09:00], [09:15–09:45 · 3 khung, khoá nhãn `slots.status.FULL`], [10:00], [10:15] (khung 5 đứng riêng), [10:45] (khung 7 không liền khung 5), [11:00 trùng lịch, css `your-booking`]; `getMorningSlots()` có 2 phần tử |
| 2 | Khung 12:45, 13:00, 17:00 chọn được | Sáng / Chiều / Tối tương ứng (ranh giới 13:00 và 17:00) |
| 3 | `SlotDto.bookable(...)` với 1 chỗ; `SlotDto.unavailable(..., AVAILABLE, ...)` | `LAST_ONE`, `capacity = 1`; `IllegalArgumentException` (thông báo chứa `AVAILABLE`) |

---
> **TC-UNIT-026 … 039** truy vết **80 test chưa gắn mã** trong `@DisplayName` (bản 002 đóng băng ở TC-UNIT-025). Mỗi hàng ghi tên method để tìm trong code; điều kiện nghiệp vụ lấy từ `@DisplayName` và thân test ở commit `2bd0764`.

### TC-UNIT-026 — `PackageCredits`: hạn mức theo phạm vi dòng gói (Q15)

**Severity:** `CRITICAL` · **Feature:** `PackageCredits` · **Condition:** TC-COND-004, TC-COND-020 · **Technique:** Decision Table + BVA · **Oracle:** ADR-M3-009, Q15, D3, L5
**Test:** `service/impl/PackageCreditsTest` (13 test) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `perStayIsFixed` | `PER_STAY`: số buổi cố định cho cả phòng, không đổi theo số khách (liệu pháp đôi = 2 buổi) |
| `perGuestPerStay` | `PER_GUEST_STAY`: hạn mức nhân số khách, **không** nhân số đêm |
| `perGuestPerNightWithChoiceGroup` | `PER_GUEST_NIGHT`: 1 buổi mỗi khách mỗi đêm; hai dịch vụ thay thế nhau (cùng `choice_group`) dùng chung **một** hạn mức |
| `independentRowsAddUp` | Hai dịch vụ khác nhóm cộng dồn (vd. massage 90′ + tẩy tế bào chết cho mỗi khách) |
| `perGuestNightIsCappedByCoveredGuests` | `PER_GUEST_NIGHT` chỉ tính tối đa số khách gói bao phủ: 3 khách, 3 đêm, gói bao phủ 2 khách → **6** buổi |
| `presidentialCoversFourGuests` | Hạng Presidential bao phủ 4 khách: 4 khách, 3 đêm → **12** buổi; 6 khách vẫn **12** |
| `fewerGuestsThanCoveredUseActualGuests` | Số khách ít hơn mức bao phủ: tính theo số khách thật (1 khách, 2 đêm → **2** buổi) |
| `otherScopesIgnoreCoveredGuests` | `PER_GUEST_STAY` và `PER_STAY` **không** bị giới hạn bởi số khách bao phủ |
| `maxGuestsCapsPerGuestStay` | `max_guests`: gói hứa tối đa 4 khách, 2 buổi mỗi khách; villa 10 khách vẫn chỉ **8** buổi dùng chung cả phòng |
| `nullMaxGuestsMeansUnlimited` | `max_guests` để trống: 6 khách, 1 buổi mỗi khách → **6** buổi |
| `minimumsAreOne` | Số khách hoặc số đêm nhỏ hơn 1 được tính là 1 |
| `legacyRowDefaults` | Dòng kiểu cũ (6 tham số) mặc định `PER_STAY`, không nhóm |
| `fallbackToFixedNumber` | Gói không có dòng spa (gói quản trị tạo) dùng lại số cố định `included_spa_sessions` |

**FAIL — dấu hiệu lỗi:** bỏ `Math.min(nightlyGuests, covered_guests)` làm `perGuestNightIsCappedByCoveredGuests` đỏ (Red Gate đột biến 10).
**Không có trong test:** truy vấn SQL đếm buổi đã dùng theo từng dịch vụ trong nhóm (`Q-CREDIT`) — chỉ TC-INT-015 (tay).

---

### TC-UNIT-027 — Seed `package_spa_inclusion`: nhóm lựa chọn cùng thời lượng

**Severity:** `MEDIUM` · **Feature:** `resort.sql` (đọc file) · **Condition:** TC-COND-015, TC-COND-020 · **Oracle:** ADR-M3-009, GAP-M3-13
**Test:** `service/impl/PackageSpaSeedTest.choiceGroupsShareOneDuration` · **Status:** 🟢
**Cách kiểm:** đọc trực tiếp file `resort.sql` (không cần DB) và kiểm mọi nhóm lựa chọn trong seed chỉ gồm dịch vụ **cùng thời lượng**, vì hạn mức dùng chung một nhóm tính theo số buổi chứ không theo phút.

---

### TC-UNIT-028 — Phòng đôi: `RoomSharing`, `SpaSlotFinder` chế độ cặp (Q14, sửa v3.8)

**Severity:** `HIGH` · **Feature:** `RoomSharing.fits`, `SpaSlotFinder.find()` · **Condition:** TC-COND-021 · **Technique:** Decision Table · **Oracle:** ADR-M3-008, Q14, I4
**Test:** `util/RoomSharingTest` (7 test), `service/impl/SpaSlotFinderCoupleRoomTest` (5 test, viết lại ở v3.8) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `emptyRoomFits` | Phòng trống luôn nhận buổi |
| `singleSeatRoomIsExclusive` | Phòng 1 chỗ đã có buổi chồng lấn → không nhận thêm (I4) |
| `coupleRoomAcceptsSameVillaSameTime` | Phòng đôi nhận người thứ hai của **cùng villa (`room_booking`), cùng dịch vụ, cùng giờ** |
| `coupleRoomRejectsOtherVilla` | Không ghép khách của villa khác |
| `coupleRoomRejectsDifferentTimeOrService` | Không nhận buổi lệch giờ hoặc khác dịch vụ |
| `coupleRoomFull` | Đủ 2 buổi thì hết chỗ |
| `unknownRoomBooking` | `room_booking` không xác định (0) thì không được vào chung phòng |
| `pairGetsTwoTherapists` | *(v3.8, FX-008)* Khung 10:00 của cặp mang **hai** therapist khác nhau; một phòng đôi = một cặp → `capacity = 1`, trạng thái `LAST_ONE`; giá trị chọn `"<start>|21|22"`, nhãn therapist có " & " |
| `oneTherapistIsNotEnough` | *(v3.8)* Chỉ một therapist trong ca → không có khung nào, `NO_THERAPIST` |
| `occupiedSuiteIsFull` | *(v3.8)* Phòng đôi đã có một buổi 10:00–11:00 (dù cùng villa) → 10:00 và 10:30 không chọn được, 10:00 hiện `FULL`; 11:00 chọn được — không ghép người lẻ |
| `partnerBusy` | *(v3.8)* Người thứ hai (102) đã có buổi 10:00–11:00 → khung 10:00 hiện `YOUR_BOOKING`; 11:00 chọn được |
| `needsCoupleRoom` | *(v3.8)* Không có phòng `capacity ≥ 2` → `NO_ROOM` |

> *(v3.8)* Ba test cũ của `SpaSlotFinderCoupleRoomTest` (`secondPartnerSharesTheRoom`, `offsetSlotNotShared`, `otherVillaCannotJoin`) kiểm việc ghép người thứ hai vào phòng đôi đang có buổi — luật đó đã bỏ cho Massage đôi nên ba test được thay bằng năm test trên. `RoomSharingTest` giữ nguyên: `RoomSharing.fits` vẫn dùng cho buổi đơn và cho đổi lịch buổi đôi cũ chưa nối cặp.

**FAIL — dấu hiệu lỗi:** bỏ điều kiện "cùng `room_booking`" trong `RoomSharing.fits` → `coupleRoomRejectsOtherVilla` đỏ (Red Gate đột biến 9; `otherVillaCannotJoin` đã bỏ ở v3.8). *(v3.8)* Bỏ điều kiện "cần 2 therapist" ở chế độ cặp → `oneTherapistIsNotEnough` đỏ; coi phòng đôi đang có buổi là trống → `occupiedSuiteIsFull` đỏ — **chưa chạy** hai đột biến này (§5.3 #25, #26).
**Không có trong test:** hai cặp tranh một phòng đôi dưới tải thật (TC-INT-014, tay). Đặt / huỷ / đổi lịch theo cặp ở Service: TC-UNIT-059.

---

### TC-UNIT-029 — `bookIncludedSession()`: đường chính, ngày check-out, Q12 dưới khoá

**Severity:** `CRITICAL` · **Feature:** `SpaSessionServiceImpl.bookIncludedSession()`, `SpaBookingEngine` · **Condition:** TC-COND-002, TC-COND-003 · **Oracle:** ADR-M3-001, Q12, Q16
**Test:** `SpaSessionServiceImplTest.bookIncludedHappyPath`, `checkOutDayIsNotBookable`, `therapistBreakUnderLock` · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `bookIncludedHappyPath` | M đặt dịch vụ 11, T1, 21/10 10:00, ghi chú `"  "`: phiên `Scheduled`, phòng **`Stillwater 1`** (id nhỏ nhất), `isExtra = false`; `insertCharge` **0**; thứ tự khoá `lockRoomBooking < lockGuestProfile < lockTherapist < lockTreatmentRoom` (ADR-M3-001); có `commit` và `sql:SET LOCK_TIMEOUT 5000`; `notes = NULL`; đúng 1 dòng audit chứa `SpaSessionScheduled` |
| `checkOutDayIsNotBookable` | `findSlots` ngày 24/10 (ngày check-out) → `M3-002`; ngày 23/10 vẫn tìm được (nhưng không còn ngày để gợi ý — `suggestedDates` rỗng) |
| `therapistBreakUnderLock` | S804 giữ T1 08:00–09:00; M đặt T1 lúc 09:00 → `M3-007`, `insert` **0**; đặt lúc 09:30 (ô lưới kế tiếp với lưới 30′) → thành công |

**Không có trong test:** thứ tự khoá `room_booking → spa_session` khi đổi lịch / huỷ được kiểm ở TC-UNIT-015 (chỉ `lockRoomBooking` trước `lockSession`).

---

### TC-UNIT-030 — Nhiều phòng đang lưu trú (Q17, L28)

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl` (`getBookingPage`, `listStays`, `getStaySessions`, `rescheduleSession`, …) · **Condition:** TC-COND-022 · **Oracle:** Q17, `M3-019`, ADR-M3-007
**Test:** `SpaSessionServiceImplTest` · **Status:** 🟢 · **Dữ liệu:** FX-010 `twoStays()`

| Test | Kiểm tra |
|------|----------|
| `multiStayRequiresChoice` | 1002 (hai phòng) chưa chọn → `getBookingPage`, `findSlots`, `bookIncludedSession`, `bookPaidSession` đều `M3-019`, `insert` **0**; tài khoản 1003 (một phòng) tự lấy phòng 17 |
| `multiStayPagesAreIndependent` | Trang phòng 17 (`V-102`, `GH-TEST0011`, gói `Wellness Retreat`, `stayCount = 2`, `multiStay`) và phòng 18 (`V-201`) tách riêng; đặt một buổi cho phòng 17 → hạn mức phòng 17 giảm 1, phòng 18 **không đổi**, phòng 18 không thấy lịch phòng 17 |
| `chosenStayMustBelongToGuest` | `stay` không phải của khách (1004 chọn phòng 17; 1002 chọn phòng 999) → `M3-002` ở trang đặt lịch, đặt buổi và tìm slot; không ghi gì (chống IDOR) |
| `listStays` | Màn chọn phòng liệt kê đủ 2 phòng (17 rồi 18) kèm villa, mã booking, gói, `includedTotal = remaining + used`, danh sách dịch vụ trong gói, `stayOpen`; 1005 (không có phòng) và 0 → `M3-002` |
| `staySessionsPerBooking` | Lịch trình theo gói: chỉ buổi của phòng đó (gồm cả buổi đã xong, `cancellable = false`), không có buổi đã huỷ; người lạ / gói khác trả rỗng; thành viên khác cùng phòng (1003) cũng thấy |
| `rescheduleUsesSessionRoom` | Đổi lịch lấy phòng từ **chính buổi** (phòng 18): không cần chọn lại, buổi ở lại đúng phòng 18; tìm slot đổi lịch của buổi đó nhưng chọn **phòng 17** → `M3-003` (không lấy buổi của phòng khác) |
| `bookingPageListsOnlyChosenStaySessions` | Trang đặt lịch chỉ liệt kê buổi của phòng đang chọn (`getMySessions(1002)` vẫn trả mọi buổi của người nhận) |

---

### TC-UNIT-031 — Đặt hộ trong phòng (Q18)

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl` · **Condition:** TC-COND-023 · **Oracle:** Q18, Q19, ADR-M3-007, D3
**Test:** `SpaSessionServiceImplTest` · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `bookForOtherMember` | M (102) đặt cho N (1003): `recipientGuestProfileId = 1003`, tên người nhận `Nam NoProfile`, audit ghi người thao tác = tài khoản 102; không chọn người nhận → người nhận là chính khách; người đặt phòng P đặt cho M được |
| `recipientMustBelongToRoom` | Người nhận 1005 (không ở phòng), 1004 (thành viên phòng khác) → `M3-014` ở đặt trong gói, đặt trả phí, tìm slot, mức còn chỗ theo ngày; `insert` **0** |
| `creditIsSharedAcrossMembers` | Đặt cho ai cũng trừ vào **cùng một** quỹ: `remainingTotal` nhìn từ 1002, 1003, 1001 đều giảm như nhau |
| `overlapIsPerRecipient` | Trùng giờ tính theo **người nhận**: cùng một người không đặt hai buổi chồng giờ (`M3-007`), hai người khác nhau thì được |
| `membersManageEachOthersSessions` | Thành viên cùng phòng xem (`getSessionForOwner`), đổi lịch (giữ người nhận, loại chính buổi khi kiểm chồng lấn) và huỷ buổi của nhau; 1004 (ngoài phòng) nhận `M3-003` ở cả ba |
| `bookingPageListsWholeRoom` | Trang đặt lịch liệt kê buổi của **cả phòng** kèm tên người dùng liệu trình (`Nam NoProfile`, `Mai Member`), `memberCount = 3`, `multiMember`; phòng một người (`memberCount = 1`) không có bước chọn |
| `listMembers` | Danh sách người dùng liệu trình: mình (1002) đứng đầu, rồi người đặt (1001), rồi 1003; cờ `healthProfileMissing` chỉ đếm hồ sơ **đã chia sẻ** (1003 thiếu); `upcomingCount` đúng; 1004 → `M3-002`; nhiều phòng chưa chọn → `M3-019` |

---

### TC-UNIT-032 — Khách chỉ có bản khai lưu trú (Q19, L26)

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl`, `RoomPeople`, `RecipientKey` · **Condition:** TC-COND-023 · **Oracle:** Q19, ADR-M3-007, L26
**Test:** `SpaSessionServiceImplTest` · **Status:** 🟢 · **Dữ liệu:** FX-009 `withDeclaredGuests()`

| Test | Kiểm tra |
|------|----------|
| `listMembersIncludesDeclaredGuests` | 5 người theo thứ tự `[1002, 1001, 1003, −501, −502]`: dòng khách chỉ có tên có `isAccount = false`, không phải `self` / `booker`, luôn `healthProfileMissing`; "Mr. Nam NoProfile" trùng tài khoản 1003 nên **không lặp**; khách của phòng khác ("Other Room Guest") không có mặt; trang đặt lịch `memberCount = 5` |
| `bookForGuestWithoutAccount` | Đặt cho −501: `recipientGuestProfileId = 0`, `recipientDeclarationId = 501`, tên `Caseoh Mr`; người thao tác vẫn là tài khoản 102; hạn mức phòng giảm 1 (quỹ dùng chung); **không** gọi `lockGuestProfile` cho khoá âm / 0; chồng lấn kiểm bằng `existsOverlapForDeclaration:501:null`; lịch phòng hiện tên khách |
| `declaredGuestMustBelongToRoom` | −999 (lạ), −601 (phòng khác), −501 nhưng chọn phòng 18 → `M3-014`; `findSlots` cũng `M3-014`; không ghi gì; đặt đúng (−501, phòng 17) vẫn thành công |
| `overlapIsPerDeclaredGuest` | Trùng giờ tính riêng từng khách không tài khoản: slot 10:00 biến mất với khách đã có buổi nhưng vẫn có với người khác; đặt chồng giờ cho cùng khách → `M3-007`; khách −502 đặt cùng giờ thì được (`recipientDeclarationId = 502`) |
| `membersManageDeclaredGuestSessions` | Thành viên 1003 xem, đổi lịch (người nhận giữ nguyên 501) và huỷ được buổi của khách không tài khoản; 1004 → `M3-003` |
| `declaredGuestsMakeSoloRoomMultiMember` | Phòng 18 chỉ có người đặt (1004) nhưng đã khai thêm khách → `memberCount = 2`, `multiMember`, `listMembers` có 2 người |
| `bookerNotDeclaredIsNotAResident` | Người đặt phòng **không có tên trong bản khai** (đặt hộ, không ở) → không là người dùng liệu trình, không tự đặt cho mình |

---

### TC-UNIT-033 — Lễ tân: người nhận và tìm phòng (UC15, Q19, Q21)

**Severity:** `HIGH` · **Feature:** `ReceptionSpaServiceImpl.getStayPage()`, `bookExtraSession()`, `findExtraSlots()`, `searchStays()` · **Condition:** TC-COND-013, TC-COND-023 · **Oracle:** UC15, Q19, Q21
**Test:** `ReceptionSpaServiceImplTest.recipientsIncludeDeclaredGuests`, `search` · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `recipientsIncludeDeclaredGuests` | Phòng 17 có khách khai −501 ("Caseoh Mr"); phòng 18 có −601. Danh sách người nhận của lễ tân **có −501, không có −601** (giống phía khách); danh sách "Gói lưu trú" chỉ có phòng 17 (phòng 18 khác người đặt). Đặt trả phí cho −501 thành công (`recipientDeclarationId = 501`, 1 `insertCharge`); `findExtraSlots` và `bookExtraSession` cho −601 → `M3-014` |
| `search` | Từ khoá 101 ký tự → `M3-001`; tìm `V-102` → 1 phòng; từ khoá rỗng → 2 phòng (cả hai phòng đang `Checked-In`) |

---

### TC-UNIT-034 — Therapist: lịch ngày, xem mọi ngày, chế độ demo (Q20, Q23)

**Severity:** `HIGH` · **Feature:** `TherapistSessionServiceImpl` · **Condition:** TC-COND-012, TC-COND-025 · **Oracle:** UC13, UC14, Q20, Q23
**Test:** `TherapistSessionServiceImplTest.dailySchedule`, `detailOpensBeforeTheDay`, `demoEarlyOutcome` · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `dailySchedule` | Clock 21/10 10:30: lịch ngày của T1 có 2 buổi (S801, S803); nút đánh dấu chỉ bật cho buổi đã tới giờ (S801 `canMarkStatus = true`, S803 lúc 11:00 `false`); *(v3.4, Q30)* S801 lúc 10:30 `canComplete = false` (`completeAfterLabel` = "10:30"), lúc 10:31 `canComplete = true` |
| `detailOpensBeforeTheDay` | Clock **20/10 09:00** (trước ngày diễn ra): T1 vẫn mở được chi tiết S801, thấy ngay hồ sơ đã đồng ý (`PROVIDED`, `Lower-back sensitivity`), vẫn ghi audit `READ` (Q20) |
| `demoEarlyOutcome` | Bật `-Dgh.spa.demoMode=true` (khôi phục trong `finally`): clock 21/10 09:00, trước giờ bắt đầu 10:00: nút đánh dấu bật (và `canComplete = true`: demo bỏ qua quy tắc 50%); T2 vẫn `M3-003`; clock **ngày hôm trước** (20/10) vẫn `M3-009` (không mở phiên ngày mai); T1 đánh dấu thành công, gọi `updateStatusByTherapist:801:Completed:2026-10-21T09:00`; audit có `"demoEarlyOutcome":true`; đánh dấu rồi thì nút tắt và lần hai `M3-009`; tắt cờ (`false`) thì quay lại hành vi thường (nút tắt, `M3-009`) |

**Ghi chú v3.2:** từ gói A trang chi tiết có thêm `canStaffClose` (đã qua giờ kết thúc) và nhãn "Quá giờ, chưa đóng" — TC-UNIT-043. Chế độ demo nới điều kiện giờ cho cả phía therapist lẫn phía lễ tân / Admin (`SpaDemoConfig.canStaffClose`); chỉ phía therapist có test (`demoEarlyOutcome`).

---

### TC-UNIT-035 — `SpaAccessFilter`: phân quyền theo tiền tố (L20)

**Severity:** `CRITICAL` · **Feature:** `SpaAccessFilter.requiredRoles()`, `isPublicLanding()`, `SpaRoles` · **Condition:** TC-COND-014, TC-COND-024 · **Oracle:** L20, Q29, ADR-M3-010
**Test:** `spa/support/SpaAccessFilterTest` (3 test) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `prefixRulesMostSpecificFirst` (`@DisplayName` v3.2: "BR-03: Admin inherits therapist/reception routes; ordinary roles remain restricted") | `/spa/therapist` và `/spa/therapist/schedule` → `{THERAPIST, MANAGER}` (**sửa ở v3.2, Q29:** Admin vào theo vai trò); `/spa/reception` và `/spa/reception/book` → `{RECEPTIONIST, MANAGER}`; `/spa/schedule` → `{GUEST, MANAGER}`; `/spa/receptionist-fake` → `{GUEST, MANAGER}` (không khớp nhầm tiền tố `/spa/reception`); `/spa/therapist/session-status` không chứa `GUEST`; `/spa/therapist/session` không chứa `RECEPTIONIST` (người thường vẫn bị giới hạn) |
| `normalizeRoles` | Role session cũ (tên DB `Spa Therapist`, `Admin`) và mới (tên enum `THERAPIST`) đều chuẩn hoá đúng; `guest` → `GUEST`; `toDbValue("MANAGER") = "Admin"` |
| `onlyExactSpaPathIsPublicLanding` | Chỉ đúng `/spa` (đường dẫn con trống hoặc `null`) là công khai; `/spa/schedule`, `/spa-services` không phải trang giới thiệu |

**Không có trong test:** `doFilter` đầy đủ (302 đăng nhập, 403, `embed=admin`, `X-Frame-Options`, CSRF) — TC-E2E-004, 008, 010 (tay).

---

### TC-UNIT-036 — `SpaCrypto`

**Severity:** `CRITICAL` · **Feature:** `SpaCrypto` · **Condition:** TC-COND-009, TC-COND-024 · **Oracle:** ADR-M3-005, ADR-M3-010
**Test:** `spa/support/SpaCryptoTest` (4 test) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `v1RoundTrip` | Ghi chú của Module 3 mã hoá ra `v1:…` khác bản rõ; giải mã khứ hồi đúng |
| `decryptsModule1Format` | Hồ sơ sức khoẻ do Module 1 ghi bằng `EncryptionUtil` (không tiền tố) vẫn giải mã được |
| `invalidInputFailsClosed` | Rỗng, `null`, dữ liệu giả (kiểu seed `ENC_NOTES_…`) hoặc `v1:` hỏng → `SpaCryptoException`, **không** trả bản rõ sai |
| `encryptRejectsEmpty` | `encrypt` từ chối chuỗi rỗng |

**FAIL — dấu hiệu lỗi:** `decrypt` trả chuỗi rỗng thay vì ném lỗi → `invalidInputFailsClosed` đỏ (Red Gate đột biến 11).

---

### TC-UNIT-037 — `SpaI18n`, `SpaLanguageServlet`

**Severity:** `MEDIUM` · **Feature:** `SpaI18n`, `SpaLanguageServlet` · **Condition:** TC-COND-024 · **Oracle:** ADR-M3-010
**Test:** `util/SpaI18nTest` (4 test), `controller/spa/SpaLanguageServletTest` (2 test) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `bundlesMatch` | Hai file `spa.properties` / `spa_en.properties` có cùng bộ khoá; mọi mẫu `MessageFormat` hợp lệ |
| `switchesLanguage` | Ngoài request → tiếng Việt; đặt `en` → nhãn, ngày, thời lượng ra tiếng Anh |
| `serviceDescription` | Mô tả liệu trình theo ngôn ngữ; thiếu bản tiếng Anh → bản tiếng Việt; ảnh theo hạng mục mới |
| `normalize` | Chỉ nhận `vi` / `en` |
| `acceptsModulePaths` | `back` hợp lệ: đường dẫn Module 3 trong cùng context |
| `rejectsOthers` | `back` bị chặn: site khác, `//host`, ngoài Module 3, xuống dòng, rỗng (chống open redirect) |

---

### TC-UNIT-038 — Hàm hỗ trợ của Servlet: danh mục, chọn phòng, chọn người dùng liệu trình

**Severity:** `MEDIUM` · **Feature:** `SpaCatalogServlet`, `SpaStaySelectServlet`, `SpaMemberSelectServlet` (phương thức tĩnh) · **Condition:** TC-COND-005, TC-COND-022, TC-COND-023 · **Oracle:** Q6, Q17, Q18
**Test:** `controller/spa/SpaCatalogServletTest` (3), `SpaStaySelectServletTest` (3), `SpaMemberSelectServletTest` (3) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `marksOnlyIncludedAvailable` | Chỉ liệu trình còn đặt được bằng buổi trong gói được đánh dấu |
| `nothingWhenStayClosed` | Kỳ lưu trú đã hết ngày đặt được → không đánh dấu liệu trình nào |
| `emptyWithoutPage` | Không có trang đặt lịch (chưa check-in) → tập rỗng |
| `targetPathIsWhitelisted` | Đích sau khi chọn phòng: danh sách cố định, mã dịch vụ là số; giá trị lạ về trang đặt lịch |
| `separator` | Ký tự nối `stay`: `?` khi đường dẫn chưa có query, `&` khi đã có |
| `errorCodeKnown` (StaySelect) | `M3-019` có lời nhắn VI/EN riêng và mã HTTP 409 |
| `chosenMemberMustBeInRoom` | Người dùng liệu trình khách chọn phải nằm trong danh sách của phòng; thiếu hoặc lạ → `null` (chọn lại) |
| `defaultsToSelf` | Chưa chọn hoặc chọn người lạ → mặc định là chính khách đăng nhập; chọn hợp lệ thì giữ nguyên |
| `errorCodeKnown` (MemberSelect) | `M3-014` có lời nhắn VI/EN và mã HTTP 409 |

---

### TC-UNIT-039 — `PersonNames`, `ActiveStay`

**Severity:** `MEDIUM` · **Feature:** `PersonNames`, `ActiveStay.lastSpaDay()` · **Condition:** TC-COND-023, TC-COND-002 · **Technique:** BVA · **Oracle:** L26, Q16, L25
**Test:** `service/impl/PersonNamesTest` (2), `spa/support/dao/ActiveStayTest` (3) · **Status:** 🟢

| Test | Kiểm tra |
|------|----------|
| `normalizes` | Chuẩn hoá tên: bỏ danh xưng đầu hoặc cuối, bỏ dấu, không phân biệt hoa thường và thứ tự từ |
| `distinguishes` | Tên khác nhau → khoá khác; tên rỗng hoặc chỉ danh xưng → chuỗi rỗng |
| `lastSpaDayIsNightBeforeCheckOut` | 28/10 – 03/11 là 6 đêm; `lastSpaDay = 02/11` |
| `oneNightStay` | Lưu trú 1 đêm: ngày cuối đặt được chính là ngày check-in |
| `neverBeforeCheckIn` | Dữ liệu lỗi (check-out không sau check-in): không lùi trước ngày check-in |

---
### TC-UNIT-040 — Người đặt lịch (Q25, v3.1; sửa v3.7)

**Severity:** `HIGH` · **Condition:** Q25, M3-020 · **Test:** `service/impl/SpaBookedByTest` (9), `controller/spa/SpaBookedByPickTest` (2) · **Status:** 🟢 · **Dữ liệu:** phòng 17 có tài khoản 1001 (người đặt phòng), 1002, 1003 và khách chỉ có tên 501, 502 (bản khai); phòng 18 có khách 601; lễ tân 301 "Robert Desk"

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | 1002 đặt cho 1003, không chọn người đặt | `booked_by_guest_profile_id = 1002`, `booked_by_account_id = 102`, người dùng liệu trình vẫn là 1003; nhãn "Mai Member" | `defaultBookerIsSelf` |
| 2 | 1002 đặt cho −501, yêu cầu gửi người đặt −501 (khách chỉ có tên; từ v3.7 giao diện không còn gửi, Service vẫn nhận nếu người đó ở phòng) | `booked_by_declaration_id = 501`, tài khoản 102; nhãn "Caseoh Mr (qua tài khoản Mai Member)"; chọn 1001 làm người đặt cũng được | `declaredGuestCanBeBooker` |
| 3 | Người đặt −601, 1004, 1005 — không thuộc phòng đang chọn (phòng 18 chưa gắn với 1002); buổi trả phí với −601 | `M3-020`; `insert` 0 lần; không mở connection | `bookerFromOtherRoomRejected` |
| 4 | Người đặt phòng 1001 không có trong bản khai, đặt cho 1002 | Không chọn → không gắn người nào, `booked_by_account_id = 101`, nhãn "Peter Booker"; tự chọn 1001 → `M3-020` (1001 không ở phòng); chọn −502 → được | `nonResidentBooker` |
| 5 | Lễ tân 301 đặt buổi trả phí cho −501 | Hai cột người đặt `0`, `booked_by_account_id = 301`; trang lễ tân và chi tiết therapist hiện "Lễ tân Robert Desk" | `receptionBooking` |
| 6 | 1002 đặt cho 1003, người đặt −502; 1003 đổi lịch | Lịch trình (`getStaySessions`) và lịch ngày therapist hiện "John Cena (qua tài khoản Mai Member)"; sau đổi lịch người đặt và tài khoản không đổi | `bookerShownEverywhereAndKeptOnReschedule` |
| 7 | `SpaBookedBy` | VI: "Không rõ", "Lễ tân Robert"; EN: "Unknown", "Front desk · Robert", "Lan (via the account of Minh)" | `labels` |
| 8 | Người đặt hiển thị trên trang chọn giờ (v3.7: không còn chọn) | Chính khách đang đăng nhập nếu họ ở phòng; tài khoản không ở phòng → để trống (không tự gán người khác) | `SpaBookedByPickTest.defaultBooker` |
| 9 | `M3-020` | HTTP 409, lời nhắn VI ≠ EN, không rơi về `M3-017` | `SpaBookedByPickTest.errorCodeKnown` |
| 10 | *(v3.7)* Phòng 18 có 1002 (hai gói cùng một tài khoản); 1002 đặt buổi phòng 17 với người đặt 1004, −601 hoặc −602 (ở phòng 18) | `M3-020` cho cả ba; `insert` 0 lần. Người đặt 1003 (ở phòng 17) vẫn chọn được: buổi thuộc phòng 17, người dùng liệu trình 1003, `booked_by_guest_profile_id = 1003`, tài khoản 102 | `companionInOtherStayCannotBeBooker` |
| 11 | *(v3.7)* 1003 chỉ ở phòng 17 (không thuộc phòng 18) | Chọn 1004 hoặc −601 làm người đặt → `M3-020`; `insert` 0 lần | `memberOfOneStayCannotPickOtherStayBooker` |

**Red Gate đã chạy (v3.1):** bỏ kiểm tra "người đặt thuộc phòng" trong `SpaSessionServiceImpl.bookedByOf()` → #3, #4 đỏ; engine không ghi `booked_by_declaration_id` → #2, #4, #6 đỏ. Khôi phục → xanh. **v3.3:** #10–#13 cũ đã chạy xanh (2026-11-07). **v3.7:** các kịch bản #8, #10, #11 viết lại và **chưa chạy** (cả test lẫn Red Gate).

**Không có trong test:** câu SQL đọc người đặt (`BOOKER_JOINS` trong `SpaSessionDaoImpl`) và khối SYNC [S21] chưa chạy trên SQL Server thật — kiểm tay bằng Q-V12 (IMP-003 §14.1). Giao diện trang chọn giờ đã xem bằng harness Tomcat + `FakeSpaDb` (không phải test tự động).

---

### TC-UNIT-041 — Đóng buổi: therapist từ giờ bắt đầu, Admin từ giờ kết thúc, ghi người đóng (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-027, TC-COND-032 · **Oracle:** Q26, M3-021, IMP-003 §6.8, §6.11
**Test:** `service/impl/SpaSessionCloseTest` (2) · **Status:** 🟢 · **Dữ liệu:** S801 (21/10 10:00–11:00, trong gói, T1 = 21, phòng 17); tài khoản 99 = Admin "Admin Boss"; ngôn ngữ VI

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | T1 (21) `markSessionStatus` S801 `COMPLETED`, clock 21/10 10:05 (đang diễn ra) | `Completed`; `outcome_source = THERAPIST`, `outcome_by_account_id = 21`, `outcome_recorded_at = 10:05`; nhãn "Trị liệu viên Maya Chen" ở kết quả trả về **và** ở `getSessionDetail` (đọc lại từ DB) | `therapistCloseRecordsOutcome` |
| 2 | Admin 99 `markSessionStatusForAdmin` S801 `NO_SHOW`, clock 10:59 | `M3-021`; S801 vẫn `Scheduled`; `getSessionDetailForAdmin` lúc 10:30 có `canStaffClose = false` (không hiện nút đóng) | `adminClosesOnlyAfterEnd` |
| 3 | Như #2 nhưng clock **11:00** (đúng giờ kết thúc) | Thành công: `No-Show`, `completedAt` null, `outcome_source = ADMIN`, `outcome_by_account_id = 99`; audit cuối `accountId = 99`, `event = AdminSpaSessionNoShow` | `adminClosesOnlyAfterEnd` |
| 4 | Admin đóng lại S801 `COMPLETED`, clock 11:05 | `M3-009` (buổi đã đóng — Admin dùng hiệu chỉnh, TC-UNIT-044) | `adminClosesOnlyAfterEnd` |

**Red Gate đã chạy (v3.2):** thay `canStaffClose` ở `TherapistSessionServiceImpl.markSessionStatusForAdmin` bằng `false` → `adminClosesOnlyAfterEnd` đỏ. Khôi phục → xanh.

**Không có trong test:** ranh giới therapist (09:59 / 10:00) đã có ở TC-UNIT-017; chế độ demo nới cả hai điều kiện (`SpaDemoConfig.canStaffClose`) — kiểm ở TC-UNIT-034 cho phía therapist, chưa có test riêng cho phía Admin / lễ tân.

---

### TC-UNIT-042 — Lễ tân đóng buổi; trang lễ tân hiện buổi đã bắt đầu và danh sách quá giờ (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-027, TC-COND-018 · **Oracle:** Q26, M3-021, BR-02
**Test:** `service/impl/SpaSessionCloseTest` (2) · **Status:** 🟢 · **Dữ liệu:** S801 (10:00–11:00, phòng 17), S803 (11:00–12:15, phòng 17), S805 (22/10); lễ tân 301 "Rita Reception"

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `closeSession(301, 17, S801 COMPLETED)` lúc 10:59 | `M3-021` | `receptionClose` |
| 2 | Cùng yêu cầu, màn phòng **18**, lúc 11:10 | `M3-003` (buổi của phòng khác — chống đóng nhầm qua URL) | `receptionClose` |
| 3 | `newStatus = CANCELLED` hoặc `null`, lúc 11:10 | `M3-001`; S801 vẫn `Scheduled` | `receptionClose` |
| 4 | `COMPLETED`, phòng 17, lúc 11:10 | `Completed`, `completedAt = 11:10`, `outcome_source = RECEPTION`, `outcome_by_account_id = 301`; audit `accountId = 301`, `event = ReceptionSpaSessionCompleted` | `receptionClose` |
| 5 | Đóng lần hai lúc 11:12 | `M3-009` (đã chuyển trước) | `receptionClose` |
| 6 | `getStayPage(17)` lúc 11:10 | `startedSessions` = [S803, S801] (chỉ buổi đã bắt đầu, mới nhất trước), S805 không có; S801 `canClose = true`, `endLabel = 11:00`; S803 `canClose = false` (đang diễn ra), `endLabel = 12:15`; `unclosedCount = 1` | `receptionSeesStartedAndOverdue` |
| 7 | `findOverdueSessions()` cùng thời điểm | Đúng 1 dòng: S801, `roomBookingId = 17`, `villaNumber = V-102`, `endLabel = 11:00` | `receptionSeesStartedAndOverdue` |

**Red Gate đã chạy (v3.2):** thay `canStaffClose` ở `ReceptionSpaServiceImpl.closeSession` bằng `false` → `receptionClose` đỏ; bỏ điều kiện `row.roomBookingId() != roomBookingId` → `receptionClose` đỏ. Khôi phục → xanh.

**Không có trong test:** câu SQL `findOverdueSessions` / `closeScheduledByStaff` chạy trên SQL Server thật (TC-INT-016 tay); chỉ mục `IX_spa_session_status_end` (TC-INT-012 #8).

---

### TC-UNIT-043 — Không tự đóng; buổi quá giờ chưa đóng được nhắc (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-027, TC-COND-018 · **Oracle:** Q26, L29, BR-02, DEP-M3-15
**Test:** `service/impl/SpaSessionCloseTest` (2) · **Status:** 🟢 · **Dữ liệu:** S801 (kết thúc 11:00); clock 21/10 18:00 (7 giờ sau giờ kết thúc)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | Đọc trang lễ tân, chi tiết therapist, lịch ngày Admin ở 18:00 — không ai bấm gì | S801 vẫn `Scheduled`, `outcome_source` null; **không** có dòng audit `SpaSessionCompleted` (đọc trang không đổi trạng thái, không có tác vụ nền) | `overdueStaysOpenUntilSomeoneCloses` |
| 2 | Trang lễ tân | `canClose = true`, `outcome.known = false`; `unclosedCount = 1`; `findOverdueSessions()` = [801] | `overdueStaysOpenUntilSomeoneCloses` |
| 3 | Therapist (21) và Admin | `isScheduled && canStaffClose`; therapist vẫn `canMarkStatus = true` | `overdueStaysOpenUntilSomeoneCloses` |
| 4 | Lễ tân đóng `NO_SHOW` lúc 18:00 | `outcome_source = RECEPTION`; `unclosedCount = 0`; `findOverdueSessions()` rỗng — chỉ khi có người đóng thì hết nhắc | `overdueStaysOpenUntilSomeoneCloses` |
| 5 | Câu nhắc VI | `sd.overdueWarn` chứa "không tự đóng" và "chặn check-out"; `rec.overdueHint` chứa "không check-out được"; `rec.overdueSince(11:00)` = "Quá giờ từ 11:00"; `rec.closableFrom(12:15)` = "Đóng được từ 12:15" | `reminderTexts` |
| 6 | Câu nhắc EN | `sd.overdueWarn` chứa "never closed automatically"; `rec.blocksCheckout` = "Blocking the room's check-out"; "Overdue since 11:00" | `reminderTexts` |

**Không có trong test:** việc Module 5 thật sự chặn check-out khi còn buổi quá giờ (TC-INT-013, TC-E2E-013 — tay); không có test nào *kiểm chứng sự vắng mặt* của lớp tự đóng ngoài việc trạng thái không đổi sau khi đọc trang (4 file tự đóng bị xoá khỏi dự án, IMP-003 §11.2).

---

### TC-UNIT-044 — Admin hiệu chỉnh `Completed` ↔ `No-Show` (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-028, TC-COND-032 · **Oracle:** Q26, L30, BR-03, M3-004
**Test:** `service/impl/SpaSessionCloseTest` (2) · **Status:** 🟢 · **Dữ liệu:** S801 do lễ tân 301 đóng `COMPLETED` lúc 11:45; hiệu chỉnh lúc 15:00; tài khoản 22 = therapist (không phải Admin)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `correctOutcomeForAdmin(99, {S801, NO_SHOW, "   "})` | `M3-001` (thiếu lý do) | `adminCorrectsCompletedToNoShow` |
| 2 | Đích trùng trạng thái hiện tại (`COMPLETED`); lý do 501 ký tự | `M3-001` cả hai | `adminCorrectsCompletedToNoShow` |
| 3 | Tài khoản 22 (không phải Admin) gọi hiệu chỉnh sang `NO_SHOW` **và** sang `CANCELLED` | `M3-004` cả hai; S801 vẫn `Completed` (BR-03) | `adminCorrectsCompletedToNoShow` |
| 4 | Admin 99 sang `NO_SHOW`, lý do "Khách báo không tới, lễ tân bấm nhầm Hoàn thành" | `calls` có `requireAdminAccess:99`; `No-Show`, `completedAt` null, `outcome_source = ADMIN`, `outcome_by_account_id = 99`, `outcome_correction_reason` = lý do; `outcome.corrected = true`; `outcome.notice` = "Admin đã hiệu chỉnh kết quả. Lý do: …" | `adminCorrectsCompletedToNoShow` |
| 5 | Audit cuối | `event = AdminSpaOutcomeCorrected`, `fromStatus = Completed` | `adminCorrectsCompletedToNoShow` |
| 6 | Buổi trong gói `Completed` ↔ `No-Show` | `lineItems` rỗng — không sinh dòng phí (L6) | `adminCorrectsCompletedToNoShow` |
| 7 | S801 còn `Scheduled`, Admin hiệu chỉnh | `M3-009` | `correctionOnlyForClosed` |
| 8 | S801 đã `Cancelled` | `M3-003` (buổi huỷ không hiện trong workspace Admin) | `correctionOnlyForClosed` |
| 9 | `newStatus = null` | `M3-001` | `correctionOnlyForClosed` |

**Red Gate đã chạy (v3.2):** bỏ điều kiện `next != this` trong `SpaSessionStatus.canCorrectTo` → `adminCorrectsCompletedToNoShow` (#2) và `correctionMatrix` đỏ. Khôi phục → xanh.

**Không có trong test:** ranh giới 500 / 501 ký tự (test chỉ dùng 501); giới hạn 500 là hằng `SpaServiceFactory.CORRECTION_REASON_MAX`, không đọc từ `web.xml` (khác `spa.cancel.reasonMaxLength = 200` của lễ tân).

---

### TC-UNIT-045 — Admin hiệu chỉnh → `Cancelled`: hoàn phí hoặc hoàn credit (Q26, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-028, TC-COND-010 · **Oracle:** Q26, ADR-M3-006, M3-011
**Test:** `service/impl/SpaSessionCloseTest` (3) · **Status:** 🟢 · **Dữ liệu:** S802 (22/10 10:00–11:30, trả phí $85, folio 12 mở, T2 = 22); S801 (trong gói); S810 (phòng 18, folio `Finalized`)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | T2 đóng S802 `COMPLETED` lúc 22/10 10:10; Admin hiệu chỉnh → `CANCELLED` lúc 14:00, lý do "Spa không thực hiện được buổi" | `Cancelled`, `completedAt` null; `outcome_source` null, `outcome_by_account_id = 0`; `cancelled_by_role = ADMIN`, `cancelled_by_account_id = 99`, `cancel_reason_code = OUTCOME_CORRECTION`, `cancel_reason_text` = lý do | `correctPaidToCancelled` |
| 2 | Dòng phí cuối của S802 | `folio_line_item` folio 12, `amount = −85.00` (triệt tiêu $85); có audit `SpaChargeReversed`; audit cuối `toStatus = Cancelled` | `correctPaidToCancelled` |
| 3 | S801 (trong gói) do lễ tân đóng `COMPLETED`; `remainingTotal` của phòng 17 trước / sau khi Admin hiệu chỉnh → `CANCELLED` | Tăng đúng 1 (buổi huỷ không tính vào hạn mức); `lineItems` rỗng | `correctIncludedToCancelledReturnsCredit` |
| 4 | S810 trả phí ở phòng 18 (folio `Finalized`), T2 đóng `COMPLETED`; Admin hiệu chỉnh → `CANCELLED` | `M3-011`; S810 vẫn `Completed`, `outcome_source = THERAPIST` (rollback toàn bộ) | `correctToCancelledNeedsOpenFolio` |

**Không có trong test:** thứ tự khoá (`room_booking` → `spa_session` → folio) của `cancelClosedSession` trên `FakeSpaDb.calls`; dòng âm dưới tải đồng thời (TC-INT-017, tay); phòng đã `Checked-Out` (`M3-002`).

---

### TC-UNIT-046 — Bảng hiệu chỉnh `canCorrectTo` và nhãn "Đóng bởi" (Q26, v3.2)

**Severity:** `MEDIUM` · **Condition:** TC-COND-028, TC-COND-007 · **Oracle:** IMP-003 §6.8
**Test:** `service/impl/SpaSessionCloseTest` (2) · **Status:** 🟢

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `COMPLETED.canCorrectTo(NO_SHOW / CANCELLED)`, `NO_SHOW.canCorrectTo(COMPLETED)` | `true` | `correctionMatrix` |
| 2 | `COMPLETED → COMPLETED`, `COMPLETED → SCHEDULED`, `SCHEDULED → COMPLETED`, `CANCELLED → COMPLETED`, `COMPLETED → null` | `false` | `correctionMatrix` |
| 3 | `COMPLETED.canTransitionTo(NO_SHOW)` | `false` — bảng chuyển tiếp thường (TC-UNIT-008) **không đổi**: trạng thái kết thúc vẫn kết thúc, hiệu chỉnh là đường riêng của Admin | `correctionMatrix` |
| 4 | `SpaOutcome.of(source, name, …).getLabel()`, VI | `RECEPTION`/"Rita" → "Lễ tân Rita"; `ADMIN`/"Boss" → "Admin · Boss"; `none()` → ""; nguồn rỗng (`" "`) → `known = false`; Admin đóng thường → `notice` rỗng | `outcomeLabels` |
| 5 | Nhãn EN | "Front desk · Rita"; "Therapist Maya" | `outcomeLabels` |

**Red Gate đã chạy (v3.2):** xem TC-UNIT-044 (cùng đột biến `canCorrectTo`: `correctionMatrix` đỏ).

**Không có trong test:** nhãn của buổi `Cancelled` (`SpaCancelInfo` — TC-UNIT-052); không có nguồn đóng "hệ thống" vì không còn tự đóng.

---

### TC-UNIT-047 — Therapist huỷ buổi của mình đến hết giờ kết thúc (Q27, v3.2)

**Severity:** `CRITICAL` · **Legal:** GDPR Art. 5.1(c) (ghi chú riêng có thể là dữ liệu sức khoẻ) · **Condition:** TC-COND-029, TC-COND-012 · **Oracle:** Q27, ADR-M3-005, M3-022
**Test:** `service/impl/SpaCancelReassignTest` (2) · **Status:** 🟢 · **Dữ liệu:** S801 (10:00–11:00, T1 = 21, trong gói)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | Lúc 10:20 (đang diễn ra) `getSessionDetail` | `canCancel = true` | `therapistCancelsOwnSessionUntilEnd` |
| 2 | T1 `cancelByTherapist` {S801, `UNSAFE_TO_PERFORM`, ghi chú "  Skin rash on the back  "} | `Cancelled`; `cancelled_by_role = THERAPIST`, `cancelled_by_account_id = 21`, `cancel_reason_code = UNSAFE_TO_PERFORM`, `cancel_reason_text` **null** (therapist không có lý do công khai), `cancelled_at = 10:20`; `lineItems` rỗng (buổi trong gói) | `therapistCancelsOwnSessionUntilEnd` |
| 3 | `cancel_note` | Bắt đầu bằng `v1:`; `SpaCrypto.decrypt` = "Skin rash on the back" (đã trim) | `therapistCancelsOwnSessionUntilEnd` |
| 4 | Audit | `accountId = 21`, `event = SpaSessionCancelled`, `reasonCode = UNSAFE_TO_PERFORM`; **không** chứa "Skin rash" (chỉ cờ `hasTherapistNote`) | `therapistCancelsOwnSessionUntilEnd` |
| 5 | Clock 11:00 (chạm giờ kết thúc) | `M3-022`; `getSessionDetail.canCancel = false` | `therapistCancelGuards` |
| 6 | Clock 09:00: T2 (22) huỷ buổi của T1 | `M3-003` | `therapistCancelGuards` |
| 7 | Mã `GUEST_REQUEST` (khách yêu cầu → lễ tân huỷ), `"FOO"`, `null`; ghi chú 501 ký tự | `M3-001` cả bốn | `therapistCancelGuards` |
| 8 | Sau các lần bị từ chối | S801 vẫn `Scheduled`; **không** có audit `SpaSessionCancelled` | `therapistCancelGuards` |
| 9 | Huỷ không ghi chú | `cancel_note` = NULL | `therapistCancelGuards` |

**Red Gate đã chạy (v3.2):** thay `requireNotEnded` ở `SpaBookingEngine` bằng `if (false)` → `therapistCancelGuards` và `adminCancel` đỏ. Khôi phục → xanh.

**Không có trong test:** `cancel_note` thật sự **không** hiển thị ở màn hình nào (GAP-M3-19 — chỉ rà soát JSP, không có test); `SpaCrypto` dùng khoá thử (`initForTest`), không phải `GH_DATA_KEY` thật.

---

### TC-UNIT-048 — Huỷ luôn hoàn đủ: buổi trả phí và buổi trong gói (Q27, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-029, TC-COND-010, TC-COND-004 · **Oracle:** Q27, ADR-M3-006, L21
**Test:** `service/impl/SpaCancelReassignTest` (2) · **Status:** 🟢 · **Dữ liệu:** S802 (22/10 10:00–11:30, $85, folio 12, T2 = 22); S801 (trong gói, phòng 17)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | T2 huỷ S802 (`OPERATIONAL_ISSUE`) lúc 22/10 10:50 — buổi đã làm dở | `Cancelled`; có 2 dòng phí: dòng thứ hai folio 12, `amount = −85.00` (hoàn toàn bộ, không tính theo thời gian đã làm) | `paidSessionFullRefund` |
| 2 | `countIncludedUsed(null, 17)` trước và sau khi T1 huỷ S801 | 1 → 0 (buổi huỷ không còn tính vào hạn mức của phòng) | `includedCreditReturned` |

**Không có trong test:** hoàn dưới tải đồng thời, thứ tự khoá — TC-INT-007, TC-INT-017 (tay).

---

### TC-UNIT-049 — Admin huỷ ở workspace Therapist (Q27, Q29, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-029, TC-COND-032 · **Oracle:** Q27, Q29, BR-03, M3-004, M3-022
**Test:** `service/impl/SpaCancelReassignTest` (1) · **Status:** 🟢 · **Dữ liệu:** S801; Admin 99; clock 21/10 10:30

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `cancelForAdmin(99, {S801, GUEST_REQUEST, "   "})` | `M3-001` (thiếu lý do) | `adminCancel` |
| 2 | Mã `OUTCOME_CORRECTION` (dành cho hiệu chỉnh) | `M3-001` | `adminCancel` |
| 3 | `sessionId = 999` | `M3-003` | `adminCancel` |
| 4 | Clock 11:00 | `M3-022` | `adminCancel` |
| 5 | `getSessionDetailForAdmin` lúc 10:30 | `canCancel = true` | `adminCancel` |
| 6 | Tài khoản 22 (không phải Admin) gọi `cancelForAdmin` | `M3-004`; S801 vẫn `Scheduled`; không audit huỷ | `adminCancel` |
| 7 | Admin huỷ {S801, `GUEST_REQUEST`, "Khách gọi điện xin huỷ"} | `calls` có `requireAdminAccess:99`; `Cancelled`, `cancelled_by_role = ADMIN`, `cancelled_by_account_id = 99`, `cancel_reason_code = GUEST_REQUEST`, `cancel_reason_text` = lý do, `cancel_note` null; audit `accountId = 99` | `adminCancel` |
| 8 | Huỷ lại | `M3-003` (buổi đã huỷ không còn trong workspace Admin) | `adminCancel` |

**Red Gate đã chạy (v3.2):** xem TC-UNIT-047 (cùng đột biến `requireNotEnded`: `adminCancel` đỏ).

**Không có trong test:** ranh giới lý do 500 / 501 ký tự của Admin (chỉ có thiếu lý do).

---

### TC-UNIT-050 — Lễ tân huỷ kèm mã lý do; Admin ở màn lễ tân (Q27, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-029, TC-COND-011 · **Oracle:** Q27, L21, GAP-M3-17
**Test:** `service/impl/SpaCancelReassignTest` (1) · **Status:** 🟢 · **Dữ liệu:** S805 (22/10 12:00–13:00, T2), S806 (22/10 17:00), S807 (22/10 14:00); clock 21/10 15:00

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `ReceptionCancelRequest(805, "x", "FOO", false)`; mã `OUTCOME_CORRECTION` | `M3-001` | `receptionCancelWithCode` |
| 2 | Lễ tân 301 huỷ S805 với `THERAPIST_UNAVAILABLE` + "Trị liệu viên báo ốm" | `cancelled_by_role = RECEPTION`, `cancel_reason_code = THERAPIST_UNAVAILABLE`, `cancel_reason_text` = câu nhập | `receptionCancelWithCode` |
| 3 | Form cũ (hai tham số, không mã) huỷ S806 | `cancel_reason_code = OTHER` | `receptionCancelWithCode` |
| 4 | `byAdmin = true`, người gọi 99, S807 | `cancelled_by_role = ADMIN`, `cancelled_by_account_id = 99` | `receptionCancelWithCode` |

**Không có trong test:** `byAdmin` lấy từ `user.isManager()` ở Servlet, **không** kiểm lại bằng SQL ở Service — test này truyền `true` thẳng (GAP-M3-17). Audit `cancelledBy` của lễ tân vẫn là `RECEPTIONIST` (TC-UNIT-016 #3), còn cột `cancelled_by_role` là `RECEPTION`.

---

### TC-UNIT-051 — Lễ tân / Admin đổi therapist, giữ giờ và phòng (Q27, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-030, TC-COND-003 · **Oracle:** Q27, BR-01, Q11, Q12, M3-001/002/003/007/009/010
**Test:** `service/impl/SpaCancelReassignTest` (2) · **Status:** 🟢 · **Dữ liệu:** S805 (22/10 12:00–13:00, T2 = 22, phòng điều trị 32, phòng 17); Lan Tran = 25 (ca 22/10 11:00–16:00 khi thêm bằng `db.shift`); tài khoản 23 bị khoá; clock 21/10 15:00

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `getStayPage(17)` lúc đầu | `reassignOptions` của S805 rỗng (22/10 không ai khác trong ca phủ 12:00–13:00) | `reassignSuccessAndOptions` |
| 2 | Thêm ca 25: 11:00–16:00 | `reassignOptions` = [25] "Lan Tran" | `reassignSuccessAndOptions` |
| 3 | `reassignTherapist(301, 17, 805, 25, false)` | `therapist_account_id = 25`; `start_time`, `treatment_room_id = 32`, trạng thái `Scheduled` **không đổi**; audit `accountId = 301`, `event = SpaSessionTherapistReassigned`, `oldTherapistAccountId = 22`, `newTherapistAccountId = 25`, `by = RECEPTION` | `reassignSuccessAndOptions` |
| 4 | `findUpcomingForTherapist` | 25 có S805; 22 rỗng | `reassignSuccessAndOptions` |
| 5 | Đổi sang chính 22; sang `0` | `M3-001` | `reassignGuards` |
| 6 | Màn phòng 18 cho buổi của phòng 17 | `M3-003` | `reassignGuards` |
| 7 | Người mới không có ca phủ 12:00 (ca 12:30–17:30); ca 22/10 của 21 không sẵn sàng | `M3-010` cả hai | `reassignGuards` |
| 8 | Tài khoản 23 đã khoá | `M3-007` | `reassignGuards` |
| 9 | 25 có buổi 13:10 (trong 15′ nghỉ sau 13:00) | `M3-007`; 25 không có trong `reassignOptions` (người bận kể cả giờ nghỉ) | `reassignGuards` |
| 10 | Clock 22/10 12:00 (đã tới giờ bắt đầu) | `M3-009`; S805 vẫn của 22; `audit` rỗng | `reassignGuards` |

**Red Gate đã chạy (v3.2):** bỏ `|| !now.isBefore(session.getStartTime())` trong `SpaBookingEngine.reassignTherapist` → `reassignGuards` đỏ; vô hiệu hoá `existsOverlapForTherapist` → `reassignGuards` đỏ. Khôi phục → xanh.

**Không có trong test:** CAS theo therapist cũ dưới tải đồng thời (TC-INT-020, tay); `byAdmin = true` ghi `by = ADMIN` trong audit (không có assert).

---

### TC-UNIT-052 — Lịch trình khách hiện buổi do spa huỷ; buổi sắp tới của therapist (Q27, v3.2)

**Severity:** `HIGH` · **Legal:** GDPR Art. 5.1(c) · **Condition:** TC-COND-029, TC-COND-012 · **Oracle:** Q27, BR-03, DEP-M3-14
**Test:** `service/impl/SpaCancelReassignTest` (2) · **Status:** 🟢 · **Dữ liệu:** phòng 17; test gọi `getStaySessions(1002, 11)`; S801 (T1 huỷ `UNSAFE_TO_PERFORM`, ghi chú "Contraindication: fever"), S805 (lễ tân huỷ `THERAPIST_UNAVAILABLE`, "Maya nghỉ ốm đột xuất"), S806 (khách tự huỷ, `cancelled_by_role = GUEST`)

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `getStaySessions(1002, 11)` | Đúng [S801, S805]; S806 (khách tự huỷ) **ẩn** | `itineraryShowsSpaCancellationNeutrally` |
| 2 | Dòng S801 | `cancelledBySpa = true`, `cancellable = false`, `guestLabel` = "Spa không thể thực hiện liệu trình này cho bạn lúc này" | `itineraryShowsSpaCancellationNeutrally` |
| 3 | Dòng S805 | `guestLabel` = "Chuyên viên không thể phục vụ" | `itineraryShowsSpaCancellationNeutrally` |
| 4 | Mọi dòng phía khách | `reasonText` và `actorName` đều **null** — không lộ lý do nội bộ, tên người huỷ, ghi chú | `itineraryShowsSpaCancellationNeutrally` |
| 5 | Phía nhân viên (`cancelInfo(S805)`) | `byLabel` = "Lễ tân Rita Reception"; `staffLabel` = "Trị liệu viên không thể phục vụ (ốm, việc đột xuất) — Maya nghỉ ốm đột xuất" | `itineraryShowsSpaCancellationNeutrally` |
| 6 | `findUpcomingForTherapist(21)` lúc 21/10 11:00 với S801 (vừa kết thúc), S803, S830 (24/10, `Scheduled`) | [S803, S830] — chỉ `Scheduled`, chưa kết thúc | `upcomingForTherapist` |
| 7 | S830 đổi sang `Cancelled`; hỏi 25 | 21 → [S803]; 25 → rỗng | `upcomingForTherapist` |

**Không có trong test:** JSP My Itinerary render đúng nhãn (TC-E2E-014, tay); cảnh báo `confirmSpa=1` ở `StaffManagementServlet` của Module 1 (TC-E2E-015, tay); nhãn tiếng Anh của `SpaCancelInfo`.

---

### TC-UNIT-053 — Lễ tân đặt buổi TRONG GÓI (Q28, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-031, TC-COND-004, TC-COND-013 · **Oracle:** Q28, Q25, Q21
**Test:** `service/impl/SpaReceptionIncludedTest` (1) · **Status:** 🟢 · **Dữ liệu:** phòng 17 (gói 11, 3 buổi; dịch vụ 11 tối đa 2, dịch vụ 13 tối đa 1); clock 20/10 08:00; T = 25 (ca 22/10 12:30–17:30); lễ tân 301 "Rita Reception"

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `getStayPage(17)` ban đầu | `remainingTotal = 3`; dịch vụ 11 `includedAvailable = true` | `receptionBooksIncludedSession` |
| 2 | `findExtraSlots(17, 1003, 11, 22/10)` | `noSlots = false` (trước gói C: `M3-018`) | `receptionBooksIncludedSession` |
| 3 | `bookExtraSession(301, mode=INCLUDED, 1003, dịch vụ 11, 22/10 13:00, T 25)` | `is_extra = false`, `payment_mode` null, `charge_amount` null; **không** gọi `insertCharge`; người nhận 1003; `booked_by_account_id = 301`, `booked_by_guest_profile_id = 0`, `therapist = 25`; nhãn "Lễ tân Rita Reception" | `receptionBooksIncludedSession` |
| 4 | `getStayPage(17)` sau đặt | `remainingTotal = 2`; dịch vụ 11 còn `includedAvailable`; `upcomingSessions` = 1 | `receptionBooksIncludedSession` |
| 5 | Audit cuối | `accountId = 301`, `event = SpaSessionScheduled` | `receptionBooksIncludedSession` |

**Red Gate đã chạy (v3.2):** ép `BookingCommand.Kind` luôn là `PAID` trong `ReceptionSpaServiceImpl.bookExtraSession` → cả ba test của file `SpaReceptionIncludedTest` đỏ (`M3-018`). Khôi phục → xanh.

---

### TC-UNIT-054 — Đặt trong gói: hạn mức kiểm lại dưới khoá, không tự chuyển sang tính phí (Q28, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-031, TC-COND-004, TC-COND-005 · **Oracle:** Q28, D3, M3-005, M3-006
**Test:** `service/impl/SpaReceptionIncludedTest` (1) · **Status:** 🟢

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | Dịch vụ 13 (tối đa 1 buổi): đã có 1 buổi, đặt thêm `INCLUDED` cho 1003 | `M3-006`; `insertCharge` **0** (không lén ghi phí) | `includedLimitsAreRechecked` |
| 2 | `getStayPage(17)` sau đó | Dịch vụ 13 `includedAvailable = false` — trang chuyển sang trả phí | `includedLimitsAreRechecked` |
| 3 | Lễ tân đặt trả phí `ROOM` cùng dịch vụ 13 | Thành công, `insertCharge` = 1 | `includedLimitsAreRechecked` |
| 4 | `exhaustCredits(17, 1001)` rồi đặt `INCLUDED` dịch vụ 11 | `M3-005`; `insert` **0** | `includedLimitsAreRechecked` |
| 5 | Dịch vụ 14 (không thuộc gói) đặt `INCLUDED` | `M3-006` | `includedLimitsAreRechecked` |

**Không có trong test:** hai lễ tân đặt đồng thời buổi trong gói cuối (TC-INT-003, TC-INT-015 — tay; test này chỉ mô phỏng "đã có người đặt trước").

---

### TC-UNIT-055 — Quy tắc cũ vẫn giữ khi đặt hộ (Q6, Q28, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-031, TC-COND-005, TC-COND-013 · **Oracle:** Q6, Q28, M3-018, M3-001, M3-014
**Test:** `service/impl/SpaReceptionIncludedTest` (1) · **Status:** 🟢

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | `PAID` dịch vụ 11 (còn đặt được trong gói) | `M3-018` | `paidRulesUnchanged` |
| 2 | `PAID` dịch vụ 14, `paymentMode = null`; form cũ không gửi `mode` | `M3-001` cả hai (form cũ coi là trả phí) | `paidRulesUnchanged` |
| 3 | `INCLUDED` cho người 1005 (không ở phòng 17) | `M3-014`; `insert` **0** | `paidRulesUnchanged` |
| 4 | `INCLUDED` kèm `paymentMode = PAY_AT_USE` | Thành công; `payment_mode` null; `insertCharge` 0 (bỏ qua cách thanh toán) | `paidRulesUnchanged` |

---

### TC-UNIT-056 — Quyền Admin khi đóng buổi của therapist khác (Q29, BR-03, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-026, TC-COND-032 · **Oracle:** Q22, Q29, BR-03, M3-004
**Test:** `service/impl/TherapistSessionServiceImplTest.adminCanCompleteAnotherTherapistsSessionWithOwnAuditIdentity`, `ordinaryStaffCannotUseAdminServiceToChangeAnotherTherapistsSession` (2; hai test này **không** mang mã TC trong `@DisplayName`, gom vào đây ở v3.2) · **Status:** 🟢 · **Dữ liệu:** S801 (T1 = 21); clock 21/10 15:00

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | Admin 99 `markSessionStatusForAdmin` S801 `COMPLETED` | `calls` có `requireAdminAccess:99` và `closeScheduledByStaff:801:Completed…`; audit có `accountId = 99`, `action = UPDATE` (danh tính Admin, không phải T1) | `adminCanCompleteAnotherTherapistsSessionWithOwnAuditIdentity` |
| 2 | Tài khoản 22 (không phải Admin) gọi cùng hàm | `M3-004`; **không** có lời gọi `closeScheduledByStaff`; `audit` rỗng | `ordinaryStaffCannotUseAdminServiceToChangeAnotherTherapistsSession` |

**Không có trong test:** đọc bằng `getDailyScheduleForAdmin` / `getSessionDetailForAdmin` có ghi audit `AdminSpaSessionAccessed` (đọc không có assert audit; chỉ TC-E2E-010 / 012, tay); quyền Admin bị thu hồi **giữa** hai thao tác (kiểm lại trong SQL — TC-INT-016).

---

### TC-UNIT-057 — Giới hạn khách tự đặt / tự huỷ trong ngày (Q31, RR-LH-1, v3.6)

**Severity:** `HIGH` · **Condition:** TC-COND-033 · **Oracle:** Q31, RR-LH-1, BR-11, M3-024, M3-025
**Test:** `service/impl/SpaGuestLimitsTest` (10) · **Status:** 🟢 · **Dữ liệu:** `FakeSpaDb.fixture()`; người nhận 1002 (phòng 17, khách 102), 1003 (cùng phòng), 1004 (phòng 18); lễ tân 301; clock cơ sở 20/10

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | 1002 đã có 2 buổi 22/10 và 1 buổi đã `Cancelled`; khách đặt buổi trong gói | Thành công: 3 buổi chưa huỷ (buổi đã huỷ không tính) | `fourthSessionSameDayBlocked` |
| 2 | Cùng người, cùng ngày, đặt buổi thứ 4 (trả phí) | `M3-024`; `insert` và `insertCharge` không tăng; có `rollback`; `lockGuestProfile:1002` đứng **trước** `countRecipientSessionsOnDate:1002` | `fourthSessionSameDayBlocked` |
| 3 | Người khác trong phòng (1003) cùng ngày; cùng người (1002) nhưng ngày 21/10 | Cả hai đặt được | `fourthSessionSameDayBlocked` |
| 4 | Đã có 3 buổi 22/10; đổi giờ buổi S802 trong cùng ngày | Thành công (đếm loại chính buổi đang đổi) | `rescheduleRespectsDailyLimit` |
| 5 | 21/10 đã có 3 buổi; đổi S802 sang 21/10 | `M3-024`; `start_time` giữ nguyên; `updateSchedule` đúng 1 lần (lần đầu) | `rescheduleRespectsDailyLimit` |
| 6 | Lễ tân 301 `bookExtraSession` buổi thứ 4 trong ngày cho 1002 | Thành công (4 buổi); `countRecipientSessionsOnDate` **0** lần | `receptionNotLimitedOnBooking` |
| 7 | `spa.guest.maxSessionsPerDay = 0`, đã có 3 buổi | Đặt buổi thứ 4 được | `dailyLimitCanBeTurnedOff` |
| 8 | Phòng 17 (2 người): khách huỷ 901 (của 1002), 902 (của 1003), rồi 903 | Hai lần đầu thành công (tính chung theo phòng); lần 3 `M3-025`, 903 vẫn `Scheduled`, có `rollback` | `guestCancelQuotaPerRoom` |
| 9 | Phòng 18 huỷ 905; lễ tân huỷ 903 sau khi khách hết lượt | Phòng khác có hạn mức riêng; lễ tân vẫn huỷ được | `guestCancelQuotaPerRoom` |
| 10 | Clock 20/10 09:00 và 15:00 huỷ 901, 902; 23:59 huỷ 903; 21/10 00:00 huỷ 903 | 23:59 `M3-025`; 00:00 ngày hôm sau thành công (đếm theo ngày huỷ, không theo ngày của buổi) | `guestCancelQuotaResetsAtMidnight` |
| 11 | Lễ tân huỷ 901, 902; khách huỷ 903, 904 | Cả hai lần của khách thành công (huỷ của lễ tân không tính vào lượt của khách) | `receptionCancelsNotCounted` |
| 12 | `guestCounts[17] = 3`; khách huỷ 901, 902, 903, rồi 904 | Ba lần đầu thành công; lần 4 `M3-025` (hạn mức `1 × 3`) | `guestCancelQuotaScalesWithGuests` |
| 13 | 1002 có 2 buổi 22/10: `guestSessionsLeftOnDate` cho 1002 và 1003; gọi bằng khách phòng khác | 1 và 3; khách phòng khác `M3-002` | `remainingCountsForConfirmDialogs` |
| 14 | `guestCancelsLeftToday([17, 18, 99])`, sau đó huỷ 901 rồi 902 | `{17: 2, 18: 2}` (phòng 99 không thuộc khách nên bị bỏ); sau mỗi lần huỷ còn 1 rồi 0 | `remainingCountsForConfirmDialogs` |
| 15 | `SpaSchedulingPolicy.defaults()` và `fromParams` | Mặc định 3 / 1 / 2; `guestCancelQuota(1, 2, 3, 5)` = 2, 2, 3, 5; `maxCancelsPerPersonPerDay = 0` → không giới hạn; `maxSessionsPerDay = -1` → `IllegalStateException`; `minCancelsPerRoomPerDay = 4` → hạn mức ≥ 4 | `policyParams` |

**Không có trong test:** hai luồng cùng đặt buổi thứ 3 và 4 của một người (khoá `room_booking` / hồ sơ khách chỉ có ở SQL Server thật — TC-INT-021); câu SQL `Q-DAY-COUNT`, `Q-GUEST-CANCEL-COUNT` (ranh giới ngày, vai trò, trạng thái — TC-INT-022); hộp xác nhận và dòng cảnh báo trên JSP, thông báo sau `M3-024` / `M3-025` ở Servlet (TC-E2E-016, tay); `ItineraryServlet` (Module 2) tính số lần còn lại.

**Ghi chú v3.8 (Q14):** `Q-GUEST-CANCEL-COUNT` nay đếm theo cặp (`COUNT(DISTINCT COALESCE(couple_group_id, -session_id))`): khách tự huỷ một cặp Massage đôi tính **1** lượt — kiểm qua `FakeSpaDb` ở TC-UNIT-059 #7; câu SQL thật: TC-INT-022 #5. Giới hạn 3 buổi / người / ngày áp cho **cả hai** người của cặp — chưa có unit test riêng.

---

### TC-UNIT-058 — Ghép tên khai với tài khoản chỉ khi khai đúng một lần (Q32, GAP-M3-15, v3.6)

**Severity:** `MEDIUM` · **Feature:** `RoomPeople.of()` · **Condition:** TC-COND-034, TC-COND-023 · **Technique:** Decision table · **Oracle:** Q19, Q32, ADR-M3-007, L26, GAP-M3-15
**Test:** `service/impl/RoomPeopleTest` (6) · **Status:** 🟢 · **Dữ liệu:** `RoomBookingDao` giả bằng `Proxy` (chỉ `findMembers`, `findDeclaredGuests`); khoá âm = `-declaration_id`

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | Người đặt "Truong Vo" (1001); khai "Mr Võ Trương" (501) và "Peter Parker" (502) | `[1001, -502]`: tên người đặt khai đúng một lần → dùng tài khoản, dòng khai trùng tên không lặp | `bookerDeclaredOnceIsTheAccount` |
| 2 | Người đặt "Truong Vo"; khai "Truong Vo" (501) và "Võ Trương" (502) | `[-501, -502]`: hai dòng khai cùng khoá tên → không ghép ai; không ai là tài khoản; người đặt không được coi là đang ở | `twoDeclaredWithBookerNameAreNotMerged` |
| 3 | Người đặt "Truong Vo"; chỉ khai "Guest One" | `[-501]`: người đặt không có trong bản khai → không là người ở phòng (hành vi cũ) | `bookerNotDeclaredIsNotResident` |
| 4 | Người đặt "Peter Booker" (1001) và thành viên "An Nguyen" (1002); khai "Peter Booker", "An Nguyen", "Nguyen An" | `[1001, 1002, -502, -503]`: thành viên luôn có mặt; tên "An Nguyen" khai hai lần nên cả hai dòng khai hiện riêng | `memberWithNameDeclaredTwiceKeepsBothDeclarations` |
| 5 | Người đặt "Peter Booker"; khai "Peter Booker", "Lan Tran", "Tran Lan" | `[1001, -502, -503]`: hai khách khai trùng tên nhau nhưng không trùng tài khoản nào vẫn là hai lựa chọn riêng (hành vi cũ) | `twoDeclaredGuestsWithSameNameStaySeparate` |
| 6 | Hai tài khoản trong phòng, chưa có bản khai nào (dữ liệu cũ) | `[1001, 1002]`: dùng các tài khoản của phòng (hành vi cũ) | `noDeclarationsUsesAccounts` |

**Không có trong test:** liên kết tường minh giữa bản khai và người đặt (Module 2 — mức đầy đủ của GAP-M3-15, chưa làm); biến thể tên khác ngoài các cặp ở trên (`PersonNames` — TC-UNIT-039); `RoomPeople` với `RoomBookingDao` thật.

---

### TC-UNIT-059 — Massage đôi đặt theo cặp: đặt, giá, huỷ, đổi lịch (Q14, v3.8)

**Severity:** `HIGH` · **Feature:** `SpaSessionServiceImpl` (`findSlots`, `bookIncludedSession`, `bookPaidSession`, `rescheduleSession`, `cancelSession`), `ReceptionSpaServiceImpl` (`findExtraSlots`, `bookExtraSession`, `cancelSession`), `SpaBookingEngine.lockAndValidatePair` / `insertPair` / `reschedulePair` / `cancel`, `SpaCouples` · **Condition:** TC-COND-021 · **Technique:** Decision table + state transition · **Oracle:** Q14, ADR-M3-001, ADR-M3-008 (sửa đổi v3.8), ADR-M3-009, Q31, I15, `M3-026`
**Test:** `service/impl/SpaCoupleBookingTest` (12) · **Status:** 🟢 (chạy 2026-11-15, trình chạy tự viết) · **Dữ liệu:** FX-011

| # | Kịch bản | Kỳ vọng | Method |
|---|----------|---------|--------|
| 1 | M (1002) đặt Couples Massage trong gói 21/10 10:00 cho mình và 1003, therapist 21 và 25 | 2 dòng: người nhận 1002 / 1003, therapist 21 / 25, cùng phòng 41, `couple_group_id` = `session_id` dòng thứ nhất ở cả hai, `isExtra = false`, `insertCharge` 0; `lockRoomBooking` **1** lần, `lockGuestProfile:1002` trước `:1003`, `lockTherapist:21` trước `:25` trước `lockTreatmentRoom:41`; có `commit` | `bookIncludedPair` |
| 2 | Không có người thứ hai; người thứ hai là chính 1002; người thứ hai 1004 (phòng khác); hai therapist cùng là 21; thiếu therapist thứ hai | `M3-026`; `M3-026`; `M3-014`; `M3-007`; `M3-001`; không ghi dòng nào | `partnerIsRequired` |
| 3 | Phòng 17 chỉ còn người đặt 1001 (bỏ thành viên) | `findSlots` → `M3-026`; đặt với người thứ hai 1002 (không còn ở phòng) → `M3-026` | `singleGuestRoomCannotBook` |
| 4 | Hạn mức Massage đôi còn 1 buổi; còn 2 buổi | 1 buổi → `M3-006`, không ghi, `rollback`; 2 buổi → ghi 2 dòng trong gói | `needsTwoCredits` |
| 5 | Dịch vụ ngoài gói (hạn mức 0), đặt trả phí `ROOM` | 2 dòng `isExtra = true`, mỗi dòng `charge_amount` 45.00; đúng 2 dòng phí 45.00, tổng 90.00 | `paidPairSplitsPrice` |
| 6 | Phòng 41 đã có buổi lẻ 10:00 của phòng 18 (dữ liệu cũ, therapist 26) | `M3-007` — phòng đôi phải trống hẳn | `suiteMustBeEmpty` |
| 7 | Đặt cặp trả phí rồi M huỷ buổi của mình | Cả hai dòng `Cancelled`, `cancelled_by_role = GUEST`; 4 dòng phí, tổng 0 (I7); `countGuestCancelsBetween` = **1** | `cancelOneCancelsBoth` |
| 8 | Đặt cặp trong gói; lễ tân 301 huỷ buổi của 1003 | Cả hai dòng `Cancelled`, `cancelled_by_role = RECEPTION` | `receptionCancelsPair` |
| 9 | Đặt cặp 10:00 (21 / 25); M đổi sang 11:00, chọn 25 cho mình và 21 cho người kia; rồi đổi sang 12:00 không có therapist thứ hai | Hai dòng 11:00, phòng 41, `Scheduled`, hai therapist khác nhau (đã hoán đổi), `updateSchedule` 2 lần; lần sau `M3-001` | `reschedulePair` |
| 10 | `findSlots` Couples Massage 21/10 cho 1002 và 1003 | Có khung; mọi khung `isCouple()`, hai therapist khác nhau | `findSlotsForPair` |
| 11 | Lễ tân tìm giờ không có người thứ hai; có 1003; đặt cặp trong gói; đặt lúc 12:00 không có người thứ hai | `M3-026`; có khung; 2 dòng cùng `couple_group_id`; `M3-026` | `receptionBooksPair` |
| 12 | `SpaCouples.splitPrice` 90.00 và 90.01; `sessionsNeeded` | 45.00 + 45.00; hai phần cộng lại đúng 90.01; `Couples Therapy` → 2, `Massage Therapy` → 1 | `splitPrice` |

**Ghi chú:** `@DisplayName` và Javadoc của file mang mã **TC-UNIT-059**. Bản đầu ghi nhầm `TC-UNIT-041` (trùng TC-UNIT-041 của gói A — đóng buổi); đã sửa nhãn ngày 2026-11-16, không đổi logic test.
**FAIL — dấu hiệu lỗi:** bỏ `need` khỏi `checkCredit` → `needsTwoCredits` đỏ; bỏ bước huỷ buổi còn lại trong `cancel` → `cancelOneCancelsBoth`, `receptionCancelsPair` đỏ; đếm lượt huỷ bằng `COUNT(*)` → `cancelOneCancelsBoth` đỏ (2 thay vì 1); bỏ kiểm tra phòng trống hẳn → `suiteMustBeEmpty` đỏ. **Chưa chạy** các đột biến này (§5.3 #27, #28).
**Không có trong test:** câu SQL `Q-COUPLE-PARTNER`, `Q-ROOM-OVERLAP-IDS`, đếm `COUNT(DISTINCT ...)` và khối `[S23]` trên SQL Server thật (TC-INT-022 #5, TC-INT-023); hai cặp tranh một phòng đôi dưới tải (TC-INT-014); giao diện chọn người thứ hai (TC-E2E-017, tay); giới hạn 3 buổi / người / ngày cho cả hai người của cặp; therapist / Admin huỷ một buổi của cặp (cùng đường `cancel` với khách và lễ tân); Admin hiệu chỉnh hoặc lễ tân đổi therapist một buổi của cặp (vẫn theo từng dòng).

---

### INTEGRATION TEST CASES

> **Trạng thái: 🔴 chưa viết — kiểm tay.** Ở commit `2bd0764` **không có** file `*IT.java`, không có database `TheGrandHaven_Test`, không có `m3_fixture.sql` hay `m3_schema_checks.sql`. Các kịch bản dưới đây là **đặc tả để chạy tay** (và để tự động hoá sau này) trên database dựng từ `03-Design/Database/resort.sql`.
>
> **Cách chạy tay hiện nay:** (1) dựng database bằng `resort.sql` (script không seed booking — kiểm tra `THROW 51003`); (2) dựng lưu trú `Checked-In` theo IMP-003 §15.0 (đặt phòng qua Module 2 rồi lễ tân check-in); (3) thao tác qua giao diện hoặc `curl` mẫu ở IMP-003 §15; (4) kiểm kết quả bằng các câu SQL Q-V1…Q-V11 ở IMP-003 §14.1 (mỗi câu kỳ vọng 0 dòng); (5) với kịch bản đồng thời, mở nhiều phiên cùng lúc (nhiều `curl` song song hoặc nhiều cửa sổ trình duyệt) rồi chạy Q-V1 / Q-V2 / Q-V3.
> **Mục tiêu tự động hoá (chưa có):** `SpaBookingConcurrencyIT`, `SpaSessionDaoImplIT`, `HealthProfileDaoImplIT`… dùng `CountDownLatch` + mỗi luồng một `Connection`, dữ liệu `FX-001…FX-005` nạp bằng script test; chạy TC-INT-001…003 **5 lần liên tiếp** mới tính xanh. Đây là việc còn nợ (xem §6).
> **Fixture:** các ID trong bảng dưới (P, M, N, X, RB-17, RB-18, S801…S805, T1…T4) là **tên quy ước** của TDD này (FX-001…FX-005 ở TDS-05). Khi chạy tay, người chạy dựng dữ liệu tương đương rồi ghi lại id thật.

### TC-INT-001 — ⭐ 10 luồng cùng therapist, cùng giờ

**Severity:** `CRITICAL` · **Condition:** TC-COND-003 · **Oracle:** BR-01, ADR-M3-001 · **Status:** 🔴 (tay)
**Câu kiểm:** Q-V1 (IMP-003 §14.1)

```gherkin
Feature: BR-01 2D Double-Booking Prevention
  Background:
    Given test data classification: SYNTHETIC
    And database tao tu resort.sql, co 10 luu tru Checked-In khac nhau (moi phong goi co spa, chua dung buoi nao, folio Open)
    And clock he thong nam trong ky luu tru, co ca lam cua therapist T1 vao ngay thu

  Scenario: 10 khach cung dat T1 luc 10:00, dich vu 60 phut
    When 10 yeu cau POST /spa/schedule (kem _csrf hop le) duoc gui dong thoi, startTime giong nhau, therapistAccountId = T1
    Then dung 1 yeu cau tao spa_session (302 ve /itinerary?stay=<id>)
    And 9 yeu cau con lai nhan M3-007
    And khong yeu cau nao nhan M3-017
    And Q-V1 tra 0 dong
```

**Ghi chú:** `spa.lock.timeoutMs = 5000`. Nếu môi trường chậm làm một số luồng hết thời gian chờ thì chúng vẫn nhận `M3-007` (lỗi 1222) — điều kiện "đúng 1 thành công" không đổi.
**Phá có chủ đích:** bỏ `WITH (UPDLOCK, HOLDLOCK, ROWLOCK)` ở Q-LOCK-TH → có hơn 1 thành công (Red Gate đột biến 1).

---

### TC-INT-002 — 10 luồng khác therapist, chỉ 1 phòng phù hợp

**Severity:** `CRITICAL` · **Condition:** TC-COND-003 · **Oracle:** BR-01, ADR-M3-001 bước 5, ADR-M3-004 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V2

**Chuẩn bị:** đặt các phòng cùng hạng mục trừ một phòng sang `Maintenance` (chỉ còn một phòng 1 chỗ cho hạng mục đó); dùng 10 therapist khác nhau cùng ca; 10 lưu trú; mỗi yêu cầu đặt một therapist khác nhau, cùng giờ, cùng dịch vụ.
**Kỳ vọng:** đúng 1 yêu cầu thành công (phòng còn lại); 9 yêu cầu `M3-007`; Q-V2 trả 0 dòng.
**Kịch bản 2 — thứ tự phòng:** hai phòng cùng hạng mục, cùng `Available`; hai lần đặt **tuần tự** cùng giờ với hai therapist khác nhau → buổi đầu nhận phòng có `treatment_room_id` nhỏ nhất, buổi sau nhận phòng kế tiếp; phòng `Maintenance` không bao giờ được chọn (kiểm ở unit: `bookIncludedHappyPath` chọn `Stillwater 1`).

---

### TC-INT-003 — ⭐ Hai thành viên tranh buổi trong gói cuối cùng (D3)

**Severity:** `CRITICAL` · **Condition:** TC-COND-004 · **Oracle:** D3, L6, ADR-M3-007, ADR-M3-009 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V3

```gherkin
  Scenario: Phong con dung 1 buoi trong goi
    Given mot room_booking gói PER_STAY 3 buoi, da co 2 phien is_extra = 0: 1 'Completed' cua P va 1 'No-Show' cua N
    When P dat dich vu trong goi luc 10:00 voi T1
     And dong thoi M (cung phong) dat cung dich vu luc 13:00 voi T2
    Then dung 1 nguoi thanh cong
    And nguoi con lai nhan M3-005
    And Q-V3 tra 0 dong
    And trang dat lich cua nguoi con lai hien remainingTotal = 0 va moi dich vu includedAvailable = false
```

**Kịch bản 2 — quota dịch vụ:** phòng có 2 phiên `Scheduled` cùng dịch vụ X (`quantity = 2`), tổng còn 1 → đặt dịch vụ X nhận `M3-006`; đặt dịch vụ khác trong gói thành công.
**Kịch bản 3 — `Cancelled` không tính, `No-Show` vẫn tính:** từ dữ liệu trên, `countIncludedUsed` = 2; thêm 1 phiên `Cancelled` → vẫn 2; đổi phiên `No-Show` thành `Cancelled` bằng SQL trực tiếp → 1.
**Phá có chủ đích:** đảo `lockRoomBooking` xuống sau `countIncludedUsed` → kịch bản chính cho 2 thành công (Red Gate đột biến 2; unit test chỉ bắt được việc đảo thứ tự, TC-UNIT-012).

---

### TC-INT-004 — Câu chồng lấn và câu ca làm trên DB thật

**Severity:** `CRITICAL` · **Condition:** TC-COND-001, TC-COND-002 · **Oracle:** Data BR #6, L4, L22, I12, Q12 · **Status:** 🔴 (tay)

**Phần A** — dựng một phiên của T1 ngày D rồi chạy các câu Q-OVL-T (therapist, khoảng mới nới thêm 15′ nghỉ — Q12), Q-OVL-R (phòng) và Q-OVL-P (người nhận):

| # | Phiên có sẵn của T1 | Yêu cầu | Loại trừ | Kỳ vọng (không nghỉ) |
|---|---------------------|---------|----------|----------------------|
| 1 | 10:00–11:00 `Scheduled` | 11:00–12:00 | — | không chồng lấn |
| 2 | 10:00–11:00 `Scheduled` | 10:59–11:59 | — | chồng lấn |
| 3 | 10:00–11:00 `Scheduled` | 09:00–10:00 | — | không chồng lấn |
| 4 | 10:00–11:00 `Completed` | 10:30–11:30 | — | không chồng lấn |
| 5 | 10:00–11:00 `No-Show` | 10:30–11:30 | — | không chồng lấn |
| 6 | 10:00–11:00 `Cancelled` | 10:30–11:30 | — | không chồng lấn |
| 7 | 10:00–11:00 `Scheduled`, `session_id = X` | 10:30–11:30 | `X` (đổi lịch) | không chồng lấn |

Với Q-OVL-T còn cộng khoảng nghỉ 15′ (Q12): yêu cầu 11:00–12:00 sau phiên 10:00–11:00 → **chồng lấn** (nghỉ chưa đủ); 11:15–12:15 → không. Lặp bảng cho phòng và người nhận (cả khoá `recipient_guest_profile_id` lẫn `recipient_declaration_id`). `findOccupyingByDate(ngày, null)` chỉ trả phiên `Scheduled`.
**Phá có chủ đích:** `start_time < ?` → `start_time <= ?` làm dòng 1 / 3 đỏ (Red Gate đột biến 3b).

**Phần B** — ca làm (Q-SHIFT, Q-SHIFT-COVER) trên `therapist_schedule` do `resort.sql` sinh (3 ca / ngày, 09:00–13:30, 13:00–17:30, 17:00–22:00):

| # | Kiểm tra | Kỳ vọng |
|---|----------|---------|
| 1 | Q-SHIFT cho một ngày trong khoảng sinh ca | Chỉ therapist hợp lệ (`Staff`, `is_active = 1`, có role `Spa Therapist`); không có tài khoản inactive hay không có role (L1) |
| 2 | Q-SHIFT cho ngày ngoài khoảng sinh ca | 0 dòng |
| 3 | Q-SHIFT-COVER: buổi 12:30–13:30 vào ca 09:00–13:30 | có ca bao trọn |
| 4 | Q-SHIFT-COVER: buổi 13:00–14:00 vào ca 09:00–13:30 | không (vượt cuối ca) |
| 5 | Q-SHIFT-COVER với ca `is_available = 0` | không |

---

### TC-INT-005 — Buổi trả phí: phiên và dòng phí cùng transaction, không ghi `payment`

**Severity:** `CRITICAL` · **Condition:** TC-COND-010 · **Oracle:** BR-02, BR-07, ADR-M3-006, L8, L9, Q3, Q8 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V4
**Chuẩn bị:** ghi lại `COUNT(*) FROM payment` và các cột của hai folio trước khi thử.

| # | Kịch bản | Kỳ vọng trong DB |
|---|----------|------------------|
| 1 | Phòng có folio **không còn `Open`** (đã chốt); khách đặt buổi trả phí `ROOM` | `M3-011`; **0** dòng `spa_session` mới; **0** dòng `folio_line_item` mới |
| 2 | Phòng folio `Open`, đặt dịch vụ ngoài gói `ROOM` | 1 `spa_session` `Scheduled`, `is_extra = 1`, `payment_mode = 'ROOM'`, `charge_amount` = giá dịch vụ hiện hành; đúng 1 `folio_line_item` (`charge_type = N'Extra Spa Session'`, `source_module = N'M3'`, `amount` = `charge_amount`, mô tả `Spa: <tên> - session #<id>`) |
| 3 | Như #2 với `PAY_AT_USE` | Như #2, `payment_mode = 'PAY_AT_USE'`; vẫn đúng 1 dòng phí |
| 4 | Đặt buổi **trong gói** | **0** `folio_line_item` mới (L8) |
| 5 | Sau #1…#4 | `COUNT(*) FROM payment` **không đổi**; các cột tổng của `folio` không đổi (L9); Q-V4 trả 0 dòng |

Kiểm trên giao diện: gửi thêm `price=1&amount=1` — xem TC-E2E-006.

---

### TC-INT-006 — Q6 dưới khoá: chặn buổi trả phí của dịch vụ còn đặt được trong gói

**Severity:** `HIGH` · **Condition:** TC-COND-005 · **Oracle:** Q6, I11, ADR-M3-007 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V7 (kiểm tay theo thời gian tạo)

```gherkin
  Scenario: Chi chan dich vu con dat duoc trong goi
    Given phong co 2 phien is_extra = 0 'Scheduled' dich vu A (quantity = 2; phong con 1 buoi trong goi; dich vu B con 1 luot)
    When khach goi buoi tra phi dich vu B
    Then nhan M3-018, khong co spa_session hay folio_line_item moi
    When le tan dat buoi tra phi dich vu B
    Then nhan M3-018
    When khach dat buoi tra phi dich vu A (het quota)
    Then thanh cong
    When khach dat buoi tra phi dich vu C (khong thuoc goi)
    Then thanh cong
    When khach dat buoi trong goi cuoi cung (dich vu B) roi dat tra phi dich vu B
    Then thanh cong   # phong het buoi trong goi
    When mot buoi dich vu A trong goi bi huy (con hon 24h) va khach dat tra phi dich vu A
    Then nhan M3-018   # dich vu A lai con dat duoc trong goi
```

Phần unit tương ứng (không cần DB): TC-UNIT-010 (bảng quyết định), TC-UNIT-014 (3a–3c), TC-UNIT-019 (5–6).

---

### TC-INT-007 — Huỷ buổi: dòng phí âm cùng transaction; buổi trong gói trả lại hạn mức

**Severity:** `CRITICAL` · **Condition:** TC-COND-008, TC-COND-010, TC-COND-011 · **Oracle:** L21, ADR-M3-006, I7, Q10 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V4
**Chuẩn bị:** buổi trả phí S-P (từ TC-INT-005 #2).

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Người trong phòng huỷ S-P khi còn hơn 24h | `Cancelled`; thêm đúng 1 `folio_line_item` `amount = −charge_amount`, mô tả `Huỷ spa: <tên> - session #<id>`; `SUM(amount)` các dòng `session #<id>` = 0; Q-V4 = 0 dòng |
| 2 | Như #1 nhưng folio đã bị chốt trước khi huỷ | `M3-011`; S-P vẫn `Scheduled`; không có dòng âm (rollback toàn bộ) |
| 3 | Khách huỷ khi còn đúng 24h | `M3-008`; không đổi gì |
| 4 | Lễ tân huỷ S-P khi còn 2 giờ, kèm lý do | Thành công, có dòng âm; `audit_log.details` có `"cancelledBy":"RECEPTIONIST"` và lý do |
| 5 | Khách huỷ một buổi **trong gói** | `Cancelled`; **không** có `folio_line_item` mới; số buổi đã dùng của phòng (Q-CREDIT) giảm 1 |
| 6 | Sau #1 | 2 dòng `audit_log` mới: `UPDATE` (`SpaSessionCancelled`, `cancelledBy = GUEST`) và `CREATE` (`SpaChargeReversed`, `folio_line_item#<id>`) |

---

### TC-INT-008 — ⭐ Q-HEALTH: đúng loại, đúng người nhận, đúng therapist

**Severity:** `CRITICAL` · **Legal:** NĐ 356/2025, GDPR Art. 5.1(c) · **Condition:** TC-COND-012 · **Oracle:** BR-03, Data BR #2, #3, #4, L16, ADR-M3-003 · **Status:** 🔴 (tay)
**Chuẩn bị:** FX-005 (bảng ở TDS-05), nhập vào `health_profile` bằng tài khoản thật qua Module 1 (để `notes_encrypted` mã hoá đúng). Phiên S801 (người nhận **M**, T1), S803 (N), S804 (X) cùng ngày.

| # | Kiểm tra (Q-HEALTH, `findPhysicalForTherapist`) | Kỳ vọng |
|---|--------------------------------------------------|---------|
| 1 | S801 xem bởi T1 | **Đúng 1** dòng `Lower-back sensitivity` (`Moderate`). Không có `Knee injury` (chưa đồng ý), `Old shoulder strain` (đã xoá), `Peanut`, `Vegan` |
| 2 | S801 — kiểm người nhận | Không có `Neck stiffness` của **P** dù P là người đặt phòng |
| 3 | S801 xem bởi T2 | 0 dòng (đúng therapist) |
| 4 | S803 (N, không hồ sơ) | 0 dòng |
| 5 | S801 sau khi đổi sang `Cancelled` | 0 dòng |
| 6 | S801 sau khi đổi sang `Completed` | 1 dòng (therapist xem lại được) |
| 7 | Người nhận là khách chỉ có bản khai (`recipient_declaration_id`) | Dùng hồ sơ nhập hộ theo `declaration_id` của Module 1 (nếu có); không bao giờ lấy hồ sơ của người đặt phòng |

| # | `countUnconsentedPhysical…` (Q-HEALTH-UNCONSENTED) | Kỳ vọng |
|---|-----------------------------------------------------|---------|
| 8 | S801 | 1 (`Knee injury`) |
| 9 | S804 | 1 (`Ankle sprain` của X) |
| 10 | S803 | 0 |

**Decision table:** với M sinh đủ 3 × 2 × 2 = 12 tổ hợp `data_category × consent_given × is_deleted` → Q-HEALTH chỉ trả `(PHYSICAL_CONDITION, 1, 0)`; Q-HEALTH-UNCONSENTED chỉ đếm `(PHYSICAL_CONDITION, 0, 0)`.
**Khác bản 002 (Q20):** không còn kiểm tra theo **ngày hôm nay** — Q-HEALTH không còn điều kiện ngày; therapist xem được hồ sơ của buổi được phân công ở mọi ngày.
**Phá có chủ đích:** đổi `PHYSICAL_CONDITION` thành `IN (PHYSICAL_CONDITION, FOOD_ALLERGY)` → dòng 1 đỏ; join qua `booking.guest_profile_id` → dòng 2 đỏ; bỏ `ss.therapist_account_id = ?` → dòng 3 đỏ (Red Gate đột biến 4, 5).
**Kiểm thêm:** câu SQL của phần health không có `SELECT *` (rà `grep`, IMP-003 §11.4).

---

### TC-INT-009 — UC13: đọc hồ sơ và ghi audit cùng transaction

**Severity:** `CRITICAL` · **Condition:** TC-COND-012 · **Oracle:** BR-03, ADR-001 quy tắc 9, IMP-003 §7.1 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V8

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | T1 mở chi tiết S801 | `healthStatus = PROVIDED`; đúng 1 dòng `audit_log` mới: `action = 'READ'`, `account_id = T1`, `details` chứa `"sessionId":<id>` và **không** chứa tên bệnh |
| 2 | Ép lỗi ghi audit (ví dụ thu hẹp quyền INSERT của tài khoản ứng dụng trên `audit_log` ở DB thử) | `M3-017`; không trả dữ liệu; **0** dòng audit mới (cùng một transaction) |
| 3 | T2 mở S801 | `M3-003`; **0** dòng audit mới |
| 4 | T1 mở S804 (người nhận chỉ có hồ sơ chưa đồng ý) | `NOT_CONSENTED`; `physicalNotes` rỗng; giao diện không có `Ankle sprain` |

Phần logic tương ứng đã có unit: TC-UNIT-018.

---

### TC-INT-010 — Đổi lịch giữ nguyên dòng, bỏ qua chính nó

**Severity:** `HIGH` · **Condition:** TC-COND-008 · **Oracle:** AF11-2, L3, L22 · **Status:** 🔴 (tay)
**Chuẩn bị:** một buổi trả phí của M (có 1 `folio_line_item`), ca của therapist bao cả ngày thử.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Dời 30 phút (chồng lấn khoảng cũ của chính nó) | Thành công; `session_id` **không đổi**; giờ mới, `session_date`; số `folio_line_item` của phiên vẫn **1**, `amount` không đổi; 1 `audit_log` `UPDATE` `SpaSessionRescheduled` có giờ cũ / mới |
| 2 | Dời tới giờ kết thúc đúng cuối ca | Thành công |
| 3 | Dời tới giờ vượt cuối ca | `M3-010`; dòng không đổi |
| 4 | Therapist đã có buổi khác ở giờ mới | `M3-007` |
| 5 | Còn đúng 24h | `M3-008` |

---

### TC-INT-011 — UC14 compare-and-set dưới tải đồng thời

**Severity:** `MEDIUM` · **Condition:** TC-COND-007 · **Oracle:** UC14, IMP-003 §6.8, L4 · **Status:** 🔴 (tay)
**Bước:** hai thao tác của cùng therapist đánh dấu một phiên đã tới giờ — một `Completed`, một `No-Show` — bấm gần như đồng thời.
**Kỳ vọng:** đúng 1 thành công, 1 thông báo `M3-009`; trạng thái cuối khớp thao tác thắng; `completed_at IS NOT NULL` **chỉ khi** `Completed` (`CK_spa_session_completed` cũng bảo đảm); `treatment_room.status` **không đổi** (L4).

---

### TC-INT-012 — `resort.sql` chạy lại sạch và ràng buộc có hiệu lực

**Severity:** `HIGH` · **Condition:** TC-COND-015 · **Oracle:** Q1, Q2, Q11, Q26, Q27; IMP-003 §5.2 · **Status:** 🔴 (tay)
**Bước:** chạy `sqlcmd -S localhost -d master -b -i 03-Design/Database/resort.sql` hai lần liên tiếp (script tự `DROP` / `CREATE` database).

| # | Kiểm tra | Kỳ vọng |
|---|----------|---------|
| 1 | Hai lần chạy | Không lỗi; không có `THROW 51001` (47 bảng), `51002` (18 gói), `51003` (không seed booking), `51009`–`51012` |
| 2 | Q-V1 … Q-V6, Q-V9, Q-V10, Q-V11 | 0 dòng (trên DB còn trống, đều 0) |
| 3 | `therapist_schedule` của hôm nay | Đủ 3 ca 09:00–13:30, 13:00–17:30, 17:00–22:00 |
| 4 | `INSERT spa_session` `is_extra = 1`, `charge_amount = NULL` | Lỗi `CK_spa_session_extra_fields` |
| 5 | `INSERT spa_session` `start_time` 21/10 23:30, `end_time` 22/10 00:30 | Lỗi `CK_spa_session_same_day` |
| 6 | `INSERT spa_session` `Completed`, `completed_at = NULL` | Lỗi `CK_spa_session_completed` |
| 7 | `INSERT spa_session` có **cả hai** `recipient_guest_profile_id` và `recipient_declaration_id` | Lỗi `CK_spa_session_one_recipient` |
| 8 | `spa_session` có đủ **7** chỉ mục `IX_spa_session_*` (`reporting`, `therapist_day`, `room_day`, `recipient_day`, `room_booking`, `recipient_decl_day`, `status_end` — chỉ mục thứ 7 thêm ở v3.2, Q26) | Đủ 7; *(v3.8)* thêm `IX_spa_session_couple` (`[S23]`, lọc `couple_group_id IS NOT NULL`) → đủ **8** |
| 9 | Hai dòng `room_booking_member` cùng `(room_booking_id, guest_profile_id)` | Lỗi unique |
| 10 | Hai `booking` cùng `booking_code` khác `NULL` | Lỗi `UX_booking_code`; nhiều `booking_code = NULL` vẫn được |
| 11 | `UPDATE spa_session` ghi `outcome_source` mà `outcome_by_account_id = NULL`; hoặc ghi `outcome_*` lên buổi `Scheduled` (v3.2) | Lỗi `CK_spa_session_outcome_fields`; ba cột `NULL` cùng lúc vẫn hợp lệ |
| 12 | `outcome_source = N'SYSTEM'`; `outcome_correction_reason` khác `NULL` khi `outcome_source = N'THERAPIST'` | Lỗi `CK_spa_session_outcome_source` / `CK_spa_session_outcome_correction` (không có nguồn hệ thống vì không còn tự đóng) |
| 13 | Buổi `Cancelled` có `cancelled_at` nhưng thiếu `cancelled_by_role`; hoặc `cancelled_*` trên buổi `Scheduled` | Lỗi `CK_spa_session_cancel_fields` |
| 14 | `cancel_reason_code = N'FOO'`; `cancelled_by_role = N'SYSTEM'` | Lỗi `CK_spa_session_cancel_reason_code` / `CK_spa_session_cancelled_role` |

**Khác bản 002:** bản 002 kỳ vọng `Pending Payment` bị CHECK từ chối và hai cột `gateway_txn_ref`, `hold_expires_at` không còn. **Ở commit `2bd0764` điều đó không đúng**: `CK_spa_session_status` vẫn gồm `'Pending Payment'` và hai cột vẫn tồn tại vì Module 5 còn đọc (IMP-003 §5.2.1, ghi chú 2). Module 3 chỉ **không ghi** các giá trị đó; việc này kiểm ở unit (TC-UNIT-008) chứ không ở DDL. Insert `Pending Payment` vì thế **không** là phép thử âm.

---

### TC-INT-013 — `countUnfinishedByRoomBooking`

**Severity:** `HIGH` · **Condition:** TC-COND-018 · **Oracle:** BR-02, DEP-M3-9, ADR-M3-006 · **Status:** 🔴 (tay)
**Ghi chú:** Module 5 hiện **không** gọi hàm này (tự kiểm tra bằng `FolioDaoImpl.hasPendingSpaOrders`); hàm được giữ để tương thích (IMP-003 §7). Chạy tay bằng câu SQL tương đương.
**Ghi chú v3.2:** vì không có tự đóng (Q26), buổi `Scheduled` đã **quá giờ kết thúc** vẫn được đếm là "chưa xong" — chạy thêm kiểm tra này cho một buổi quá giờ (kỳ vọng vẫn đếm); xem TC-E2E-013.
**Chuẩn bị:** phòng A có 4 phiên (`Scheduled`, `Completed`, `No-Show`, `Cancelled`); phòng B có 1 `Scheduled`.

| # | Kiểm tra | Kỳ vọng |
|---|----------|---------|
| 1 | Đếm chưa xong của phòng A | 1 |
| 2 | Chuyển phiên `Scheduled` của A sang `Completed` | 0 |
| 3 | Đếm của phòng B | 1 (không lẫn phòng khác) |
| 4 | Phòng không có buổi nào | 0 |

---

### TC-INT-014 — Phòng đôi dưới tải đồng thời (Q14, sửa v3.8)

**Severity:** `HIGH` · **Condition:** TC-COND-021 · **Oracle:** ADR-M3-008 (sửa đổi v3.8), Q14, I15 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V2b, Q-V2c
**Bước:** phòng `Serenity Suite` (`capacity = 2`) là phòng đôi duy nhất; hai villa (mỗi villa ≥ 2 người) cùng lúc gửi yêu cầu **đặt cặp** Couples Massage cùng giờ (hai cửa sổ lễ tân, hoặc hai trình duyệt khách).
**Kỳ vọng:** đúng một cặp thành công — 2 dòng cùng `couple_group_id`, cùng phòng 11, hai therapist khác nhau; cặp kia `M3-007` và không có dòng nào của villa đó (transaction rollback cả hai dòng); Q-V2b, Q-V2c trả 0 dòng. Sau đó huỷ một người của cặp thắng → cả hai dòng `Cancelled`. Logic đã có unit: TC-UNIT-028, TC-UNIT-059. *(Bản v3.0–v3.7: 3 luồng đặt riêng từng người — hai người cùng villa thành công, người thứ ba `M3-007`.)*

---

### TC-INT-015 — Hạn mức `PER_GUEST_NIGHT` dưới khoá (Q15)

**Severity:** `HIGH` · **Condition:** TC-COND-020 · **Oracle:** ADR-M3-009, Q15 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V3
**Bước:** villa 2 khách, 2 đêm, gói có dòng `PER_GUEST_NIGHT` (hạn mức 4 buổi) và một nhóm lựa chọn; gửi 5 yêu cầu đồng thời đặt các dịch vụ cùng nhóm.
**Kỳ vọng:** đúng 4 thành công, 1 `M3-005`; Q-V3 trả 0 dòng (công thức Q-V3 khớp `PackageCredits`). Phép tính đã có unit: TC-UNIT-026.

---

### TC-INT-016 — Hai luồng cùng đóng một buổi (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-027, TC-COND-007 · **Oracle:** Q26, IMP-003 §6.8 bất biến 4, UC14 AF14-1 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V13
**Chuẩn bị:** buổi `Scheduled` đã qua giờ kết thúc (để cả therapist và lễ tân / Admin đều đóng được).

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Therapist và lễ tân cùng đóng buổi (`Completed` / `No-Show`) bằng hai connection | Đúng 1 thành công; luồng kia `M3-009` (CAS `WHERE session_status = 'Scheduled'` cập nhật 0 dòng) |
| 2 | Lễ tân và Admin cùng đóng | Như #1 |
| 3 | Sau #1–#2 | `outcome_source` / `outcome_by_account_id` / `outcome_recorded_at` đúng **người thắng**; `CK_spa_session_outcome_fields` không bị vi phạm; chỉ một dòng audit đóng buổi |
| 4 | `UPDATE` ghi `outcome_source` mà bỏ `outcome_by_account_id`; hoặc ghi `outcome_*` lên buổi còn `Scheduled` | Lỗi `CK_spa_session_outcome_fields` (xem TC-INT-012 #11). Lưu ý: buổi `Completed` mà **cả ba** cột `outcome_*` đều `NULL` vẫn hợp lệ với `CHECK` (để không phá dữ liệu cũ) — phát hiện buổi mới thiếu người đóng là việc của Q-V13, không phải của ràng buộc |
| 5 | Lễ tân đóng buổi **chưa** qua giờ kết thúc bằng gọi trực tiếp Service | `M3-021` — điều kiện giờ nằm trong Service, không chỉ ở nút giao diện |

---

### TC-INT-017 — Admin hiệu chỉnh buổi trả phí đã đóng → `Cancelled` (Q26, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-028, TC-COND-010 · **Oracle:** Q26, ADR-M3-006, I7 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V4, Q-V14
**Chuẩn bị:** buổi trả phí S-P đã `Completed` (có `outcome_*`), folio còn `Open`.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Admin hiệu chỉnh S-P → `Cancelled`, lý do bắt buộc | Thêm đúng 1 `folio_line_item` âm; `SUM(amount)` theo `session #<id>` = 0; cột `outcome_*` về `NULL`; `cancelled_by_role = 'ADMIN'`, `cancel_reason_code = 'OUTCOME_CORRECTION'`, `cancelled_at` có giá trị — thoả `CK_spa_session_cancel_fields`; audit `AdminSpaOutcomeCorrected` và `SpaChargeReversed` |
| 2 | Như #1 nhưng folio đã chốt | `M3-011`; buổi vẫn `Completed`, `outcome_*` nguyên vẹn, không có dòng âm (rollback toàn bộ) |
| 3 | Hai Admin cùng hiệu chỉnh một buổi | Đúng 1 thành công, 1 `M3-009`; tổng dòng phí vẫn = 0 (không hoàn hai lần) |
| 4 | Buổi trong gói `Completed` → `Cancelled` | Không có dòng phí; số buổi đã dùng của phòng (Q-CREDIT) giảm 1 |
| 5 | Q-V14 sau #1 | 0 dòng vi phạm |

---

### TC-INT-018 — Therapist huỷ buổi đang diễn ra; ghi chú riêng được mã hoá (Q27, v3.2)

**Severity:** `CRITICAL` · **Legal:** GDPR Art. 5.1(c) · **Condition:** TC-COND-029, TC-COND-012 · **Oracle:** Q27, ADR-M3-005, M3-022 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V14
**Chuẩn bị:** buổi `Scheduled` đang diễn ra của therapist T1; `GH_DATA_KEY` đã đặt.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | T1 huỷ với mã `UNSAFE_TO_PERFORM` và ghi chú | `Cancelled`, `cancelled_by_role = 'THERAPIST'`; `cancel_note` bắt đầu bằng `v1:` và **không** đọc được bằng `SELECT` thường |
| 2 | `SELECT details FROM audit_log` của lần huỷ | Có `hasTherapistNote = true`; **không** có nội dung ghi chú (kể cả dạng mã hoá) |
| 3 | Tìm ghi chú trong log ứng dụng (`catalina.out`) | Không có |
| 4 | T1 huỷ sau giờ kết thúc | `M3-022`; không đổi dòng nào |
| 5 | Buổi trả phí đang diễn ra bị huỷ | Dòng âm bằng đúng `charge_amount` (hoàn toàn bộ) |

---

### TC-INT-019 — Khối SYNC `[S22]` trên database có dữ liệu cũ (Q26, Q27, v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-015, TC-COND-027 · **Oracle:** DEP-M3-13, IMP-003 §5.2, §11.2 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V13, Q-V14
**Chuẩn bị:** database dựng bằng `resort.sql` **trước** gói A / B (không có 10 cột mới), có vài buổi `Completed` / `No-Show` / `Cancelled` cùng `audit_log` tương ứng.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Chạy khối `[S22]` | Không lỗi; có đủ 10 cột, 6 `CHECK`, các FK và chỉ mục `IX_spa_session_status_end` |
| 2 | Điền ngược từ `audit_log` | Buổi cũ đã đóng có `outcome_source` / `outcome_by_account_id` đúng người trong audit; buổi cũ đã huỷ có `cancelled_by_role` / `cancel_reason_code`; dòng không điền ngược được để `NULL` (các `CHECK` chỉ áp cho dòng mới, không phá dữ liệu cũ) |
| 3 | Chạy `[S22]` lần hai | Không lỗi, không đổi dòng nào |
| 4 | Tạo buổi đóng / huỷ mới bằng code v3.2 | Q-V13 và Q-V14 = 0 dòng |
| 5 | Chạy code v3.2 **trước** khi chạy `[S22]` | Lỗi cột không tồn tại ở màn lễ tân / therapist — đây là lý do bước `[S22]` nằm trong checklist deploy (IMP-003 §11.2) |

---

### TC-INT-020 — Đổi therapist dưới tải đồng thời (Q27, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-030, TC-COND-003 · **Oracle:** Q27, BR-01, ADR-M3-001 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V1
**Chuẩn bị:** hai buổi S-A và S-B ở hai phòng khác nhau, khung giờ **chồng lấn** (hoặc cách nhau dưới 15′), therapist cũ khác nhau, therapist mới T-N trong ca.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Hai luồng cùng đổi S-A và S-B sang T-N | Đúng 1 thành công, 1 `M3-007`; Q-V1 = 0 dòng |
| 2 | Đổi hai lần liên tiếp cùng nguồn (cùng therapist cũ) | Lần hai `M3-009` (CAS `WHERE therapist_account_id = <cũ>` cập nhật 0 dòng) |
| 3 | Đổi therapist trong lúc therapist cũ đóng buổi | Đúng 1 thành công; không có buổi `Completed` mang therapist mới |
| 4 | Sau đổi | `start_time`, `end_time`, `treatment_room_id` không đổi; audit `SpaSessionTherapistReassigned` có người cũ / mới / `by` |

---

### TC-INT-021 — Hai luồng cùng đặt buổi cho một người, sát hạn mức ngày (Q31, v3.6)

**Severity:** `HIGH` · **Condition:** TC-COND-033, TC-COND-003 · **Oracle:** Q31, RR-LH-1, M3-024, ADR-M3-001 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-DAY-COUNT
**Chuẩn bị:** người nhận P đã có 2 buổi chưa huỷ trong ngày D (hạn mức mặc định 3); hai buổi trống ở hai khung giờ không chồng lấn, hai therapist khác nhau, cùng trong ca.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | Hai luồng khách cùng đặt cho P hai khung giờ ngày D | Đúng 1 thành công, 1 `M3-024`; Q-DAY-COUNT cho P ngày D = 3 (không bao giờ 4) |
| 2 | Hai luồng, mỗi luồng cho một người nhận khác nhau của cùng phòng | Cả hai thành công (hạn mức tính theo người nhận, không theo phòng) |
| 3 | Khách đổi lịch buổi của P sang ngày D (đã đủ 3) trong lúc luồng khác đặt buổi mới cho P ngày D | Tổng không vượt 3; luồng thua `M3-024` |
| 4 | Lễ tân đặt buổi thứ 4 cho P ngày D | Thành công (lễ tân không bị giới hạn) |

---

### TC-INT-022 — Câu đếm của Q31 trên SQL Server thật (Q31, v3.6)

**Severity:** `MEDIUM` · **Condition:** TC-COND-033 · **Oracle:** Q31, IMP-003 §5.2.3 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-DAY-COUNT, Q-GUEST-CANCEL-COUNT
**Chuẩn bị:** một `room_booking` hai người; vài buổi với các trạng thái `Scheduled`, `Completed`, `Cancelled` trong cùng ngày; vài buổi huỷ với `cancelled_by_role` là `GUEST`, `RECEPTION`, `THERAPIST`, `ADMIN`; một lần huỷ lúc 23:59:59 và một lần lúc 00:00:00 ngày kế.

| # | Kịch bản | Kỳ vọng |
|---|----------|---------|
| 1 | `Q-DAY-COUNT` theo `guest_profile_id` (khoá dương) và theo `declaration_id` (khoá âm) | Chỉ đếm buổi `session_date` đúng ngày, trạng thái khác `Cancelled`; buổi của người khác không lẫn vào |
| 2 | `Q-DAY-COUNT` với `excludeSessionId` | Bỏ đúng buổi đang đổi lịch |
| 3 | `Q-GUEST-CANCEL-COUNT` trong `[00:00 hôm nay, 00:00 ngày mai)` | Chỉ đếm `cancelled_by_role = 'GUEST'`; lần huỷ lúc 00:00:00 ngày kế **không** tính vào hôm nay; huỷ của nhân viên không tính |
| 4 | Buổi huỷ do khách ở phòng khác | Không tính vào phòng này |
| 5 | *(v3.8)* Một cặp Massage đôi khách tự huỷ (hai dòng `Cancelled` cùng `couple_group_id`) | Tính **1** lần |

---

### TC-INT-023 — Khối SYNC `[S23]` trên database có dữ liệu cũ (Q14, v3.8)

**Severity:** `HIGH` · **Condition:** TC-COND-021 · **Oracle:** Q14, ADR-M3-008 (sửa đổi v3.8), IMP-003 §5.2.1, §11.2 · **Status:** 🔴 (tay) · **Câu kiểm:** Q-V2b, Q-V2c

| # | Bước | Kỳ vọng |
|---|------|---------|
| 1 | Chạy `[S23]` trên database chưa có cột | Không lỗi; có cột `couple_group_id INT NULL` và index lọc `IX_spa_session_couple` |
| 2 | Trước đó có sẵn 3 cặp Massage đôi (cùng `room_booking`, cùng phòng trị liệu, cùng giờ bắt đầu) và 1 buổi đôi lẻ | 3 cặp được nối: mỗi cặp hai dòng cùng `couple_group_id` = `session_id` nhỏ hơn; buổi lẻ giữ `NULL` |
| 3 | Chạy `[S23]` lần hai | Không lỗi, không đổi dòng nào |
| 4 | Thứ tự demo: `resort.sql` → `resort_demo_data_2026-11-16.sql` → `[S23]` | Các cặp demo được nối; Q-V2b, Q-V2c = 0 dòng |
| 5 | Chạy code v3.8 **trước** khi chạy `[S23]` | Lỗi cột không tồn tại khi đặt / huỷ buổi spa — vì vậy `[S23]` nằm trong checklist deploy (IMP-003 §11.2) |

---

### SECURITY / E2E TEST CASES

> **Trạng thái: 🔴 chưa viết — kiểm tay** qua trình duyệt hoặc `curl` (mẫu ở IMP-003 §15). Không có `SpaEndpointsE2E.java`. Mọi `POST` dưới `/spa/*` gửi kèm tham số **`_csrf`** lấy từ trường ẩn của form (session lưu ở thuộc tính `csrfToken`); thiếu hoặc sai → 403 trang lỗi mã `CSRF`. Dữ liệu: các tài khoản `lily@guest.com`, `jane@guest.com`, `alex@guest.com`, `robert@staff.com` (lễ tân), `sarah@staff.com` (therapist, `account_id = 2`) và một tài khoản `Admin` của `resort.sql`; lưu trú tự dựng theo IMP-003 §15.0. Mật khẩu thử ở chú thích đầu `resort.sql`, không ghi vào tài liệu này. `DevLoginServlet` (`/spa-dev/*`) chỉ bật ở máy dev (`spa.devLogin.enabled`); **phải tắt khi triển khai**.

### TC-E2E-001 — Luồng UC11 qua HTTP

**Severity:** `HIGH` · **Condition:** TC-COND-016 · **Oracle:** Screen Flow (Spa Booking → Time Slot Selection → Confirmation → My Itinerary); D2, D3 · **Status:** 🔴 (tay)

Khách đăng nhập → `GET /spa/schedule` (200, hiện số buổi còn của phòng, dịch vụ trong gói) → `GET /spa/schedule/slots?spaServiceId=<id>&date=<ngày>&mode=INCLUDED` (200, nút giờ kèm tên therapist) → `POST /spa/schedule` (302 → **`/itinerary?stay=<id>`** của Module 2, có thông báo flash) → My Itinerary hiện buổi mới. Thành viên khác của phòng mở trang đặt lịch thấy số buổi còn lại **đã giảm** (D3). Tài khoản chưa có phòng đang lưu trú → `GET /spa/schedule` hiện `M3-002` (Q7).

### TC-E2E-002 — IDOR

**Severity:** `CRITICAL` · **Condition:** TC-COND-014 · **Oracle:** BR-03, ADR-M3-007 · **Status:** 🔴 (tay)

- Gửi `POST /spa/schedule` kèm `stay=<phòng của người khác>` → `M3-002` (Service kiểm lại quyền sở hữu phòng).
- Gửi `member=<khoá người ngoài phòng>` → `M3-014`, không ghi gì.
- Mở `/spa/schedule/confirmation?id=<buổi của phòng khác>` → `M3-003`; HTML không có tên người đó.
- `POST /spa/schedule/cancel` với `sessionId` của phòng khác → `M3-003`; phiên không đổi.
- Gửi thêm các tham số lạ (`roomBookingId`, `guestProfileId`, `price`) → bị bỏ qua.

### TC-E2E-003 — Phân quyền therapist

**Severity:** `CRITICAL` · **Condition:** TC-COND-012, TC-COND-014 · **Oracle:** BR-03, IMP-003 §16 · **Status:** 🔴 (tay)

| Người gọi | Request | Kỳ vọng |
|-----------|---------|---------|
| Therapist khác | `GET /spa/therapist/session?id=<buổi của therapist A>` | 404 + `M3-003`; không có `audit_log` `READ` mới |
| Therapist A | như trên | 200; HTML có hồ sơ thể chất **đã đồng ý** của người nhận (mọi ngày — Q20); **không** có dị ứng, chế độ ăn, hồ sơ chưa đồng ý hay hồ sơ người đặt phòng |
| Lễ tân | `GET /spa/therapist/schedule` | 403 |
| Khách | `GET /spa/therapist/session?id=…` | 403 |
| Admin (không `embed=admin`) | `GET /spa/therapist/session?id=…` | 200 (v3.2, Q29: Admin vào theo vai trò) và ghi audit `AdminSpaSessionAccessed`; xem TC-E2E-010, 012 |

### TC-E2E-004 — Thứ tự rule `SpaAccessFilter`

**Severity:** `HIGH` · **Condition:** TC-COND-014 · **Oracle:** L20, ADR-M3-010 · **Status:** 🔴 (tay; logic tiền tố đã có unit — TC-UNIT-035)

| Người gọi | Request | Kỳ vọng |
|-----------|---------|---------|
| Lễ tân | `GET /spa/reception` | 200 |
| Khách | `GET /spa/reception/stay?roomBookingId=<id>` | 403 (rule `/spa/reception` khớp **trước** `/spa/`) |
| Lễ tân | `GET /spa/schedule` | 403 |
| Admin | `GET /spa/schedule` | Filter cho qua, Service trả `M3-002` (Admin không đặt spa thay khách) |
| Chưa đăng nhập | `GET /spa/schedule` | 302 → `/auth/login` |
| Chưa đăng nhập | `GET /spa`, `/spa-services`, `/spa-lang` | 200 (công khai) |
| Chưa đăng nhập | `GET /spa/payment-return` | 302 → `/auth/login` hoặc 404 (URL đã bỏ — Q4) |

### TC-E2E-005 — SQL Injection và XSS

**Severity:** `CRITICAL` · **Condition:** TC-COND-014 · **Oracle:** Coding-Convention §9.1, §9.4; IMP-003 §4.3 · **Status:** 🔴 (tay)

- Lễ tân `GET /spa/reception?keyword=' OR 1=1 --` → 200, danh sách rỗng (không trả mọi phòng), không có lỗi SQL trong HTML.
- Khách đặt buổi với `notes=<script>alert(1)</script>` → therapist mở chi tiết: HTML chứa `&lt;script&gt;`, không chứa thẻ thật.
- Lễ tân huỷ với `reason=<img src=x onerror=alert(1)>` → trang phòng hiển thị lý do đã escape.
- `spaServiceId=11;DROP TABLE spa_session` → `M3-001` hoặc không khớp dịch vụ; bảng nguyên vẹn.

### TC-E2E-006 — Giả mạo giá

**Severity:** `CRITICAL` · **Condition:** TC-COND-010 · **Oracle:** ADR-M3-006 · **Status:** 🔴 (tay; phần "request không có trường giá" đã có unit — TC-UNIT-014, 019)

Chọn một dịch vụ **ngoài gói** (Q6). Khách gửi `POST /spa/schedule/paid` với `paymentMode=ROOM&price=1&amount=1&chargeAmount=1` → `spa_session.charge_amount` và `folio_line_item.amount` đều bằng giá trong `spa_service`. Lễ tân gửi `POST /spa/reception/book` kèm `amount=1` → như trên.

### TC-E2E-007 — Hạn huỷ 24 giờ trên giao diện

**Severity:** `HIGH` · **Condition:** TC-COND-008 · **Oracle:** Q10 · **Status:** 🔴 (tay; phần logic đã có unit — TC-UNIT-009, 011, 015)

- Buổi còn **đúng 24 giờ**: trang đặt lịch **không** hiện nút Đổi lịch / Huỷ; gửi thẳng `POST /spa/schedule/cancel` → thông báo `M3-008`; phiên vẫn `Scheduled`.
- Còn 24 giờ 01 phút: nút hiện; `POST` → 302 `/itinerary?stay=<id>` kèm flash.

### TC-E2E-008 — Trang lễ tân không chứa dữ liệu sức khoẻ; CSRF

**Severity:** `HIGH` · **Condition:** TC-COND-013, TC-COND-014 · **Oracle:** BR-03 ("Receptionists see neither"), IMP-003 §4.3 · **Status:** 🔴 (tay; phần DTO đã có unit — TC-UNIT-019)

- Lễ tân mở `GET /spa/reception/stay?roomBookingId=<id>` → HTML có tên người đang ở phòng; **không** chứa tên bệnh hay dị ứng của FX-005. Sau khi đặt thành công cũng không.
- `POST /spa/reception/book` và `POST /spa/schedule` **thiếu** `_csrf` → 403 trang lỗi `CSRF`; không có dòng `spa_session` mới.

### TC-E2E-009 — Tài khoản hai phòng (Q17)

**Severity:** `HIGH` · **Condition:** TC-COND-022 · **Oracle:** Q17, `M3-019` · **Status:** 🔴 (tay; logic đã có unit — TC-UNIT-030)

Tài khoản có hai phòng `Checked-In`: `GET /spa/schedule` (không có `stay`) → 302 `/spa/stays`; chọn phòng → trang đặt lịch của đúng phòng; hạn mức hai phòng không lẫn nhau; đổi lịch một buổi của phòng B khi đang mở trang phòng A vẫn đổi đúng buổi (phòng lấy từ chính buổi).

### TC-E2E-010 — Admin giám sát: vào theo vai trò, `embed=admin` chỉ là khung nhúng (Q22, Q29)

**Severity:** `HIGH` · **Condition:** TC-COND-026, TC-COND-032 · **Oracle:** Q22, Q29, GAP-M3-16, GAP-M3-17, ADR-M3-003 · **Status:** 🔴 (tay; phần quyền ở Service đã có unit — TC-UNIT-056, 041, 044, 049; **phần đọc có audit và phần HTTP chưa có unit**)

- Admin mở `GET /spa/therapist/schedule?embed=admin` → 200; header `X-Frame-Options: SAMEORIGIN` và `Content-Security-Policy: frame-ancestors 'self'`.
- Admin mở `/spa/therapist/*` và `/spa/reception/*` **không** có `embed=admin` → vẫn 200 theo vai trò (Q29), header `X-Frame-Options: DENY` (không cho nhúng).
- Admin mở chi tiết một buổi → có dòng `audit_log` `AdminSpaSessionAccessed` (Q-V8b); Admin đóng buổi → `AdminSpaSessionCompleted` / `AdminSpaSessionNoShow` (`access = adminTherapistWorkspace`); Admin hiệu chỉnh → `AdminSpaOutcomeCorrected`.
- Nội dung chi tiết chỉ gồm hồ sơ `PHYSICAL_CONDITION` **đã chia sẻ** (cùng bộ lọc với therapist, trừ ràng buộc therapist). Đây là ngoại lệ có chủ đích của BR-03, chưa có DPO xác nhận (GAP-M3-16).
- Ở màn lễ tân, Admin huỷ buổi → `cancelled_by_role = 'ADMIN'` (cờ `byAdmin` lấy từ vai trò trong session, **không** kiểm lại bằng SQL — GAP-M3-17; kịch bản xấu: session cũ của tài khoản vừa bị hạ quyền).

### TC-E2E-011 — Đổi ngôn ngữ

**Severity:** `LOW` · **Condition:** TC-COND-024 · **Oracle:** ADR-M3-010 · **Status:** 🔴 (tay; logic đã có unit — TC-UNIT-037)

`GET /spa-lang?lang=en&back=/spa/schedule` → 302 về `/spa/schedule`, nhãn, ngày, thông báo lỗi ra tiếng Anh; `back=https://evil.example` hoặc `back=//evil.example` bị bỏ qua (về trang mặc định); mô tả liệu trình thiếu bản tiếng Anh → hiện tiếng Việt.

### TC-E2E-012 — Quyền theo vai trò sau Q29 (v3.2)

**Severity:** `CRITICAL` · **Condition:** TC-COND-014, TC-COND-032 · **Oracle:** Q29, BR-03, M3-004 · **Status:** 🔴 (tay; bảng tiền tố đã có unit — TC-UNIT-035)

| Người gọi | Yêu cầu | Kỳ vọng |
|-----------|---------|---------|
| Admin (không `embed=admin`) | `GET /spa/therapist/schedule`, `GET /spa/reception` | 200 |
| Lễ tân | `GET /spa/therapist/schedule` | 403 |
| Khách | `GET /spa/therapist/schedule`, `GET /spa/reception` | 403 |
| Therapist | `GET /spa/reception` | 403 |
| Admin vừa bị **khoá** tài khoản (session còn sống) | `POST /spa/therapist/session/correct`, `/spa/therapist/session/cancel` | `M3-004` — `requireAdminAccess` kiểm lại trong SQL |

### TC-E2E-013 — Buổi quá giờ chưa đóng và đóng thủ công (Q26, v3.2)

**Severity:** `HIGH` · **Condition:** TC-COND-027, TC-COND-018 · **Oracle:** Q26, L29, BR-02 · **Status:** 🔴 (tay; logic đã có unit — TC-UNIT-042, 043)

1. Đặt một buổi, để qua giờ kết thúc, **không** ai đóng. Chờ ≥ 1 giờ: buổi vẫn `Scheduled` (không có tự đóng).
2. Trang lễ tân hiện buổi trong danh sách "quá giờ chưa đóng" và dòng "Đang chặn check-out"; lịch therapist có huy hiệu; màn Admin có cảnh báo.
3. Lễ tân bấm đóng **trước** giờ kết thúc (gửi tay bằng `curl`) → `M3-021`; sau giờ kết thúc → thành công, dòng "Đóng bởi: Lễ tân …".
4. Khi còn buổi chưa đóng, Module 5 chặn check-out phòng đó (DEP-M3-15); sau khi đóng thì check-out được.

### TC-E2E-014 — Huỷ bởi nhân viên: khách thấy nhãn trung tính (Q27, v3.2)

**Severity:** `HIGH` · **Legal:** GDPR Art. 5.1(c) · **Condition:** TC-COND-029, TC-COND-012 · **Oracle:** Q27, BR-03 · **Status:** 🔴 (tay; logic đã có unit — TC-UNIT-047, 048, 052)

1. Therapist huỷ một buổi đang diễn ra với mã `UNSAFE_TO_PERFORM` và ghi chú.
2. Khách mở My Itinerary: thấy buổi bị huỷ với nhãn "Spa không thể thực hiện liệu trình này cho bạn lúc này"; **không** có mã lý do, tên người huỷ, ghi chú; nút huỷ / đổi lịch tắt. Buổi do khách tự huỷ thì không hiện.
3. Buổi trả phí: folio của phòng có dòng âm bằng đúng giá buổi.
4. Xem toàn bộ HTML trả về cho khách và log ứng dụng: không có ghi chú của therapist.

### TC-E2E-015 — Khoá therapist còn buổi sắp tới; đổi therapist (Q27, GAP-M3-18, v3.2)

**Severity:** `MEDIUM` · **Condition:** TC-COND-030 · **Oracle:** Q27, DEP-M3-14, GAP-M3-18 · **Status:** 🔴 (tay; phần Module 3 đã có unit — TC-UNIT-051, 052)

1. Admin vào Staff Management (Module 1) khoá một therapist còn buổi `Scheduled` sắp tới → có cảnh báo liệt kê số buổi; chỉ khoá khi xác nhận (`confirmSpa=1`); các buổi **không** bị tự huỷ hay giao lại (GAP-M3-18).
2. Lễ tân mở trang phòng của buổi đó, chọn therapist khác trong danh sách → buổi giữ nguyên giờ + phòng, chuyển sang người mới; therapist cũ không còn thấy buổi; audit `SpaSessionTherapistReassigned`.
3. Thử đổi sang therapist đang khoá hoặc ngoài ca bằng `curl` → `M3-007` / `M3-010`.

---

### TC-E2E-016 — Hộp xác nhận và giới hạn của khách (Q31, RR-LH-1, v3.6)

**Severity:** `MEDIUM` · **Condition:** TC-COND-033 · **Oracle:** Q31, RR-LH-1, M3-024, M3-025 · **Status:** 🔴 (tay; phần Service đã có unit — TC-UNIT-057)

1. Khách đã có 2 buổi trong ngày cho một người, mở trang chọn giờ và bấm xác nhận buổi thứ 3 → hộp xác nhận hiện "còn 1 lần đặt" cho người đó; chọn Huỷ thì không đặt.
2. Đặt đủ 3 buổi; vào lại trang chọn giờ cho cùng người, cùng ngày → nút xác nhận ẩn, có dòng cảnh báo đã đủ số buổi; dùng `curl` gửi `POST` đặt buổi thứ 4 (kèm `_csrf`) → trang chọn giờ hiện lại (200) kèm thông báo `M3-024`, không có buổi mới.
3. Đổi lịch một buổi sang ngày đã đủ 3 buổi → chuyển về `/itinerary` với thông báo `M3-024`; buổi giữ nguyên giờ.
4. Ở `/itinerary` bấm Huỷ một buổi → hộp xác nhận hiện "còn X lần huỷ hôm nay" và gợi ý dùng Đổi giờ; xác nhận → buổi `Cancelled`.
5. Huỷ đủ hạn mức của phòng (mặc định 2 lần với phòng 1–2 người) → các buổi còn lại **không** có nút Huỷ, thay bằng dòng giải thích và nút Đổi giờ vẫn còn; `POST` huỷ bằng `curl` → chuyển về `/itinerary` với thông báo `M3-025`, buổi vẫn `Scheduled`.
6. Đăng nhập lễ tân, đặt thêm buổi thứ 4 trong ngày và huỷ một buổi của khách ở phòng đã hết lượt → thành công cả hai (lễ tân không bị giới hạn); lần huỷ của lễ tân không làm giảm số lượt của khách.
7. Đổi `spa.guest.maxSessionsPerDay` thành `0` trong `web.xml`, khởi động lại → không còn dòng đếm lượt đặt và đặt được hơn 3 buổi / người / ngày.

---

### TC-E2E-017 — Massage đôi: chọn người thứ hai, giá cả cặp, huỷ / đổi lịch cả cặp (Q14, v3.8)

**Severity:** `HIGH` · **Condition:** TC-COND-021 · **Oracle:** Q14, ADR-M3-008 (sửa đổi v3.8), `M3-026` · **Status:** 🔴 (tay; phần Service đã có unit — TC-UNIT-059)

1. Đăng nhập khách ở phòng có ≥ 2 người; mở Couples Massage → trang chọn giờ có mục "Ai sẽ đi cùng?" liệt kê người cùng phòng (không có chính người dùng liệu trình); giá ghi "cho cả cặp".
2. Chọn người thứ hai → mỗi khung hiện hai therapist "A & B"; xác nhận → về Lịch trình, có **hai** buổi cùng giờ, cùng phòng Serenity Suite.
3. Phòng chỉ có một khách mở Couples Massage → thông báo `M3-026`, không đặt được.
4. Dùng `curl` gửi `POST /spa/schedule` với `partner` = chính `member`, hoặc người ở phòng khác → `M3-026` / `M3-014`; không có dòng mới.
5. Huỷ một trong hai buổi ở Lịch trình → cả hai `Cancelled`; số "còn X lần huỷ" chỉ giảm 1.
6. Đổi giờ một buổi → trang đổi giờ báo đổi cho cả hai người; sau khi đổi, hai buổi cùng giờ mới, cùng phòng đôi.
7. Lễ tân chọn Couples Massage → có ô người thứ hai; thiếu → `M3-026`; chọn đủ → đặt được cặp.
8. Buổi trả phí (gói hết buổi / dịch vụ ngoài gói) → folio có hai dòng 45.00 "(couple, 1/2)", tổng 90.00.

**Kỳ vọng:** như từng bước; Q-V2b, Q-V2c (IMP-003 §14.1) trả 0 dòng.

---

---

## 5. Red-Green-Refactor Tracker

> **Cách đọc:** 🔴 chưa viết / chưa chạy · 🟡 đã viết nhưng đang đỏ · 🟢 đang xanh · 🔵 đã refactor sau khi xanh. Cột "Red" ghi đã có lần chạy đỏ được lưu bằng chứng hay chưa. **Ở commit `2bd0764` chưa có ảnh chụp lần chạy đỏ nào được lưu**, nên cột Red của mọi dòng là "chưa có bằng chứng": các test được viết cùng lúc hoặc sau code, không theo thứ tự Red trước. Việc xác minh bù nằm ở §5.1 (Red Gate bằng đột biến).
> **Không đánh dấu ✅** khi bộ test chưa xanh và chưa có bằng chứng Red Gate.
> **Nguồn số liệu:** 169 `@Test` trong 28 file (v3.2; 141 / 25 ở v3.1; 132 / 23 ở v3.0) `*Test.java` dưới `05-Development/TheGrandHeaven-Merged/test/`, đếm ở commit `2bd0764` ngày 01/11/2026 (v3.0) và ở thư mục làm việc ngày 03/11/2026 (v3.2). Mọi file là unit test chạy với `FakeSpaDb`; chưa có file `*IT.java`.

### 5.1. Unit test (có trong code)

| TC | File test (số `@Test`) | Red | Green | Refactor | Ghi chú |
|----|------------------------|-----|-------|----------|---------|
| TC-UNIT-001…006, 023 | `service/impl/SpaSlotFinderTest` (15) | chưa có bằng chứng | 🟢 | — | 2 test (`therapistBreakBetweenSessions`, `evenSpreadAcrossShift`) chưa mang mã TC trong tên |
| TC-UNIT-007, 024 | `service/impl/SpaAvailabilityServiceImplTest` (3) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-008 | `constant/SpaSessionStatusTest` (2) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-009 | `util/SpaSchedulingPolicyTest` (3) | chưa có bằng chứng | 🟢 | — | dùng `SpaSchedulingPolicy.defaults()` chứ không đọc `web.xml` (FX-007) |
| TC-UNIT-010 | `service/impl/CreditCalculatorTest` (1) | chưa có bằng chứng | 🟢 | — | 7 dòng quyết định trong một method |
| TC-UNIT-011…015, 020, 022, 029…032 | `service/impl/SpaSessionServiceImplTest` (37) | chưa có bằng chứng | 🟢 | — | file lớn nhất; phần lớn TC-UNIT-030…032 chưa mang mã TC |
| TC-UNIT-016, 019, 033 | `service/impl/ReceptionSpaServiceImplTest` (8) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-017, 018, 034, 056 | `service/impl/TherapistSessionServiceImplTest` (12) | chưa có bằng chứng | 🟢 | — | v3.2: +2 test Admin (TC-UNIT-056, chưa mang mã TC trong tên); đọc `*ForAdmin` có audit vẫn **không có test** |
| TC-UNIT-017 (Q30) | `util/SpaDemoConfigTest` (4) | đã chạy đột biến #21 (v3.4) | 🟢 | — | v3.4, file mới |
| TC-UNIT-057 (Q31) | `service/impl/SpaGuestLimitsTest` (10) | đã chạy đột biến #22, #23 (v3.6) | 🟢 | — | v3.6, file mới |
| TC-UNIT-058 (Q32) | `service/impl/RoomPeopleTest` (6) | đã chạy đột biến #24 (v3.6) | 🟢 | — | v3.6, file mới |
| TC-UNIT-059 (Q14) | `service/impl/SpaCoupleBookingTest` (12) | chưa chạy đột biến (#27, #28) | 🟢 | — | v3.8, file mới |
| TC-UNIT-021 | `service/impl/SpaTransactionTest` (1) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-025 | `dto/response/SlotSearchResponseTest` (3) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-026 | `service/impl/PackageCreditsTest` (13) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-027 | `service/impl/PackageSpaSeedTest` (1) | chưa có bằng chứng | 🟢 | — | kiểm dữ liệu seed trong code, không đọc `resort.sql` thật |
| TC-UNIT-028 | `util/RoomSharingTest` (7), `service/impl/SpaSlotFinderCoupleRoomTest` (5) | chưa có bằng chứng | 🟢 | — | v3.8: `SpaSlotFinderCoupleRoomTest` viết lại 3 → 5 (chế độ cặp) |
| TC-UNIT-035 | `spa/support/SpaAccessFilterTest` (3) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-036 | `spa/support/SpaCryptoTest` (4) | chưa có bằng chứng | 🟢 | — | `SpaCrypto.initForTest(new byte[32])` |
| TC-UNIT-037 | `util/SpaI18nTest` (4), `controller/spa/SpaLanguageServletTest` (2) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-038 | `controller/spa/SpaCatalogServletTest` (3), `SpaStaySelectServletTest` (3), `SpaMemberSelectServletTest` (3) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-039 | `service/impl/PersonNamesTest` (2), `spa/support/dao/ActiveStayTest` (3) | chưa có bằng chứng | 🟢 | — | |
| TC-UNIT-040 | `service/impl/SpaBookedByTest` (11), `controller/spa/SpaBookedByPickTest` (2) | đã chạy Red Gate bằng đột biến (v3.1; 4 test mới của v3.3 chưa) | 🟢 | — | Q25, thêm ở v3.1 |
| TC-UNIT-041…046 | `service/impl/SpaSessionCloseTest` (13) | đã chạy Red Gate bằng đột biến (v3.2: 041, 042, 044, 046) | 🟢 | — | gói A (Q26) |
| TC-UNIT-047…052 | `service/impl/SpaCancelReassignTest` (10) | đã chạy Red Gate bằng đột biến (v3.2: 047, 049, 051) | 🟢 | — | gói B (Q27) |
| TC-UNIT-053…055 | `service/impl/SpaReceptionIncludedTest` (3) | đã chạy Red Gate bằng đột biến (v3.2) | 🟢 | — | gói C (Q28) |
| **Cộng** | **28 file** | | **169 test** | | Cộng theo cột: 15 + 3 + 2 + 3 + 1 + 37 + 8 + 10 (`TherapistSessionServiceImplTest`) + 1 + 3 + 13 + 1 + 10 + 3 + 4 + 6 + 9 + 5 + 9 (TC-UNIT-040) + 13 + 10 + 3 (v3.2) = 169 |

> **Lưu ý về số lượng:** 50 test mang mã `TC-UNIT-001…025` trong `@DisplayName`; 82 test còn lại gồm 2 test của `SpaSlotFinderTest` (tính vào TC-UNIT-004 / 006) và 80 test gom vào TC-UNIT-026…039 (xem §4). Tài liệu này không đổi tên test, vì quyết định của chủ Module 3 là không sửa code.

> **Cập nhật v3.8:** `SpaSlotFinderCoupleRoomTest` 3 → 5 (+2) và file mới `SpaCoupleBookingTest` (12) → 199 + 14 = 213 theo cách đếm của v3.3; trừ 2 test `SpaBookedByTest` không có thật (ghi chú v3.7) → thực tế **211 `@Test` / 32 file**, chạy 211 / 211 xanh ngày 2026-11-15 bằng trình chạy JUnit tự viết.
> **Cập nhật v3.6:** hai file mới `SpaGuestLimitsTest` (10) và `RoomPeopleTest` (6) → 183 + 16 = **199 `@Test` / 31 file** theo cách đếm của v3.3. Dòng "Cộng" bên trên giữ nguyên số của v3.2; các bản sau ghi thêm bằng các ghi chú này.
> **Cập nhật v3.3:** `SpaBookedByTest` +4 (7 → 11) → 173; `SpaCatalogServletTest` 7 test (3 ở TC-UNIT-038 + 4 test khoá danh mục chưa gắn mã TC) → 177 / 28 file.
> **Cập nhật v3.2:** 26 test mới mang mã TC-UNIT-041…055 và 2 test Admin gom vào TC-UNIT-056 → 132 + 9 + 26 + 2 = **169**. Trình chạy tự viết nạp thêm `ItineraryServiceImplTest` (4 test của Module 4) nên báo 173 / 173; không tính vào Module 3.

### 5.2. Integration test và Security / E2E

| TC | Mô tả ngắn | Red | Green | Trạng thái | Cách kiểm hiện nay |
|----|------------|-----|-------|------------|--------------------|
| TC-INT-001 | 10 luồng cùng therapist, cùng giờ (BR-01) | — | — | 🔴 chưa viết | Chạy tay hai cửa sổ / script, SQL Q-V1 (IMP-003 §14.1) |
| TC-INT-002 | 10 luồng khác therapist, một phòng | — | — | 🔴 | Tay + Q-V2 |
| TC-INT-003 | Hai thành viên tranh buổi trong gói cuối (D3) | — | — | 🔴 | Tay + Q-V3 |
| TC-INT-004 | Câu chồng lấn / ca làm trên SQL Server thật | — | — | 🔴 | Tay (kiểm biên `<` và `<=`) |
| TC-INT-005 | Buổi trả phí: một dòng phí cùng transaction | — | — | 🔴 | Tay + Q-V4 |
| TC-INT-006 | Q6 dưới khoá | — | — | 🔴 | Tay |
| TC-INT-007 | Huỷ buổi, dòng phí âm | — | — | 🔴 | Tay + Q-V4 |
| TC-INT-008 | Q-HEALTH: chỉ `PHYSICAL_CONDITION`, đúng người nhận, đã đồng ý | — | — | 🔴 | Tay (bảng quyết định) |
| TC-INT-009 | UC13: audit READ cùng connection | — | — | 🔴 | Tay + Q-V8 |
| TC-INT-010 | Đổi lịch giữ nguyên dòng, bỏ qua chính nó | — | — | 🔴 | Tay |
| TC-INT-011 | UC14 compare-and-set dưới tải | — | — | 🔴 | Tay |
| TC-INT-012 | `resort.sql` chạy lại sạch, ràng buộc có hiệu lực | — | — | 🔴 | Chạy `resort.sql` hai lần trên DB trống |
| TC-INT-013 | `countUnfinishedByRoomBooking` | — | — | 🔴 | Tay |
| TC-INT-014 | Hai cặp tranh một phòng đôi (Q14, sửa v3.8) | — | — | 🔴 | Tay + Q-V2b, Q-V2c |
| TC-INT-015 | `PER_GUEST_NIGHT` dưới khoá (Q15) | — | — | 🔴 | Tay + Q-V3 |
| TC-INT-016 | Hai luồng cùng đóng một buổi (Q26) | — | — | 🔴 | Tay + Q-V13 |
| TC-INT-017 | Admin hiệu chỉnh buổi trả phí → `Cancelled` (Q26) | — | — | 🔴 | Tay + Q-V4, Q-V14 |
| TC-INT-018 | Therapist huỷ buổi đang diễn ra; ghi chú mã hoá (Q27) | — | — | 🔴 | Tay + Q-V14 |
| TC-INT-019 | Khối SYNC `[S22]` trên database có dữ liệu cũ | — | — | 🔴 | Tay + Q-V13, Q-V14 |
| TC-INT-020 | Đổi therapist dưới tải đồng thời (Q27) | — | — | 🔴 | Tay + Q-V1 |
| TC-INT-021 | Hai luồng đặt cho một người sát hạn mức ngày (Q31) | — | — | 🔴 | Tay + Q-DAY-COUNT |
| TC-INT-022 | Câu đếm `Q-DAY-COUNT` / `Q-GUEST-CANCEL-COUNT` trên SQL Server thật (Q31) | — | — | 🔴 | Tay |
| TC-INT-023 | Khối SYNC `[S23]` trên database có dữ liệu cũ (Q14, v3.8) | — | — | 🔴 | Tay + Q-V2b, Q-V2c |
| TC-E2E-001…017 | Luồng UC11 qua HTTP, IDOR, phân quyền, SQLi / XSS, giả mạo giá, CSRF, hai phòng, Admin theo vai trò / `embed=admin`, đổi ngôn ngữ; v3.2: quyền theo vai trò (012), buổi quá giờ và đóng thủ công (013), huỷ bởi nhân viên (014), khoá therapist và đổi therapist (015); v3.6: hộp xác nhận và giới hạn đặt / huỷ của khách (016); v3.8: Massage đôi (017) | — | — | 🔴 chưa viết | Tay bằng trình duyệt / `curl` (IMP-003 §15) |

> **Hệ quả:** các bất biến phụ thuộc vào câu SQL thật và khoá thật (BR-01 không đặt trùng therapist, D3 không vượt hạn mức buổi, Q-HEALTH không rò dữ liệu) **chưa có bằng chứng tự động**. `FakeSpaDb` chỉ chứng minh thứ tự lời gọi DAO và logic Service. Trước buổi bảo vệ cần chạy tay ít nhất TC-INT-001, 003, 008 và ghi lại kết quả vào mục "Bằng chứng" của §5.3.

### 5.3. Red Gate — xác minh test thật sự kiểm tra

Đồng bộ với `IMP-003` §14.3. Làm trên **bản sao tạm** của code, không commit đột biến. Mỗi dòng: làm hỏng code theo cột "Đột biến" → chạy bộ test → các test ở cột "Test phải đỏ" phải đỏ → khôi phục → xanh lại. Ô ghi "(tay)" nghĩa là unit test dùng fake không nhìn thấy câu SQL nên chỉ TC-INT tương ứng bắt được.

> **v3.2:** các dòng #13–#20 đã chạy ngày 2026-11-03 trên bản sao tạm của code (mỗi đột biến biên dịch riêng một class, không đụng thư mục dự án), bằng trình chạy JUnit 5.6.0 tự viết; ô "Bằng chứng" ghi kết quả chạy, **chưa** có ảnh chụp màn hình. Các dòng #1–#12 vẫn chưa chạy. Chưa có đột biến cho TC-UNIT-043, 045, 048, 050, 052, 056.

| # | Đột biến | Test phải đỏ | Bằng chứng (ảnh chụp / mã lần chạy) | Kết quả |
|---|----------|--------------|--------------------------------------|---------|
| 1 | Bỏ `WITH (UPDLOCK, HOLDLOCK, ROWLOCK)` khỏi Q-LOCK-TH | TC-INT-001 (tay): nhiều hơn 1 thành công | _chưa chạy_ | 🔴 |
| 2 | Trong `lockAndValidate()` chuyển `lockRoomBooking` xuống **sau** `countIncludedUsed` (đảo thứ tự) | TC-UNIT-029, TC-UNIT-012; TC-INT-003 (tay) | _chưa chạy_ | 🔴 |
| 3a | Đổi `<` thành `<=` trong `SpaSlotFinder.overlaps()` | TC-UNIT-001 | _chưa chạy_ | 🔴 |
| 3b | Đổi `start_time < ?` thành `start_time <= ?` trong Q-OVL-T | TC-INT-004 (tay) | _chưa chạy_ | 🔴 |
| 4 | `hp.data_category = N'PHYSICAL_CONDITION'` → `IN (N'PHYSICAL_CONDITION', N'FOOD_ALLERGY')` | TC-INT-008 (tay) | _chưa chạy_ | 🔴 |
| 5 | Join Q-HEALTH qua `booking.guest_profile_id` | TC-INT-008, kịch bản người nhận (tay) | _chưa chạy_ | 🔴 |
| 6 | Ghi `folio_line_item` sau `COMMIT` (ngoài `SpaTransaction.execute`) | TC-UNIT-014 (`commit` đúng 1 lần, `insertCharge` trước đó); TC-INT-005 (tay) | _chưa chạy_ | 🔴 |
| 7 | `canChange()` dùng `!now.isAfter(start.minusHours(24))` (cho phép đúng 24 giờ) | TC-UNIT-009, TC-UNIT-011 | _chưa chạy_ | 🔴 |
| 8 | Bỏ kiểm tra "buổi nằm trọn trong ca" ở `SpaSlotFinder` | TC-UNIT-004 | _chưa chạy_ | 🔴 |
| 9 | Bỏ điều kiện "cùng `room_booking`" trong `RoomSharing.fits` | TC-UNIT-028 (`coupleRoomRejectsOtherVilla`; v3.8 bỏ `otherVillaCannotJoin`) | _chưa chạy_ | 🔴 |
| 10 | `PackageCredits` bỏ `Math.min(nightlyGuests, …)` ở `PER_GUEST_NIGHT` | TC-UNIT-026 | _chưa chạy_ | 🔴 |
| 11 | `SpaCrypto.decrypt` trả chuỗi rỗng thay vì ném `SpaCryptoException` khi dữ liệu hỏng | TC-UNIT-036 | _chưa chạy_ | 🔴 |
| 12 | Xoá rule `/spa/therapist` khỏi `SpaAccessFilter` | TC-UNIT-035 | _chưa chạy_ | 🔴 |
| 13 | `ReceptionSpaServiceImpl.closeSession`: bỏ điều kiện `canStaffClose` (lễ tân đóng trước giờ kết thúc) | TC-UNIT-042 (`receptionClose`) | Chạy 2026-11-03 trên bản sao tạm: `receptionClose` đỏ (không ném `M3-021`); khôi phục → xanh | 🟢 |
| 14 | `ReceptionSpaServiceImpl.closeSession`: bỏ điều kiện `row.roomBookingId() != roomBookingId` | TC-UNIT-042 | Chạy 2026-11-03: `receptionClose` đỏ | 🟢 |
| 15 | `TherapistSessionServiceImpl.markSessionStatusForAdmin`: bỏ điều kiện `canStaffClose` | TC-UNIT-041 (`adminClosesOnlyAfterEnd`) | Chạy 2026-11-03: đỏ | 🟢 |
| 16 | `SpaSessionStatus.canCorrectTo`: bỏ `next != this` | TC-UNIT-044, TC-UNIT-046 | Chạy 2026-11-03: `adminCorrectsCompletedToNoShow` và `correctionMatrix` đỏ | 🟢 |
| 17 | `SpaBookingEngine.requireNotEnded` luôn cho qua (huỷ sau giờ kết thúc) | TC-UNIT-047, TC-UNIT-049 | Chạy 2026-11-03: `therapistCancelGuards` và `adminCancel` đỏ | 🟢 |
| 18 | `SpaBookingEngine.reassignTherapist`: bỏ điều kiện "chỉ trước giờ bắt đầu" | TC-UNIT-051 (`reassignGuards`) | Chạy 2026-11-03: đỏ | 🟢 |
| 19 | `SpaBookingEngine.reassignTherapist`: bỏ kiểm tra chồng lấn của therapist mới | TC-UNIT-051 (`reassignGuards`) | Chạy 2026-11-03: đỏ | 🟢 |
| 20 | `ReceptionSpaServiceImpl.bookExtraSession`: luôn đặt `Kind.PAID` (bỏ nhánh `INCLUDED`) | TC-UNIT-053, 054, 055 | Chạy 2026-11-03: cả 3 test của `SpaReceptionIncludedTest` đỏ (`M3-018`) | 🟢 |
| 21 | `TherapistSessionServiceImpl.markSessionStatus`: bỏ điều kiện `SpaDemoConfig.canComplete` cho `Completed` (therapist hoàn thành ngay sau giờ bắt đầu) | TC-UNIT-017 (`completeNeedsMoreThanHalf`, `demoBypassesHalfRule`) | Chạy 2026-11-08 trên bản sao tạm: cả hai test đỏ (không ném `M3-023`); khôi phục xong 47 / 47 xanh | 🟢 |
| 22 | `SpaBookingEngine.requireGuestDailySessionLimit`: bỏ lời gọi (khách đặt / đổi lịch không bị chặn ở 3 buổi / ngày) | TC-UNIT-057 (`fourthSessionSameDayBlocked`, `rescheduleRespectsDailyLimit`) | Chạy 2026-11-10 trên bản sao tạm: cả hai test đỏ (không ném `M3-024`); khôi phục xong 16 / 16 xanh | 🟢 |
| 23 | `SpaBookingEngine.requireGuestCancelQuota`: đổi `used >= quota` thành `used > quota` (cho huỷ thêm một lần) | TC-UNIT-057 (`guestCancelQuotaPerRoom`, `guestCancelQuotaResetsAtMidnight`, `guestCancelQuotaScalesWithGuests`) | Chạy 2026-11-10: cả ba test đỏ (lần huỷ vượt hạn mức không ném `M3-025`); khôi phục xong 16 / 16 xanh | 🟢 |
| 24 | `RoomPeople.declaredOnce`: luôn trả `true` (ghép tên kể cả khi khai từ hai lần, như trước Q32) | TC-UNIT-058 (`twoDeclaredWithBookerNameAreNotMerged`, `bookerNotDeclaredIsNotResident`, `memberWithNameDeclaredTwiceKeepsBothDeclarations`) | Chạy 2026-11-10: cả ba test đỏ; khôi phục xong 16 / 16 xanh | 🟢 |
| 25 | *(v3.8)* `SpaSlotFinder`: chế độ cặp chỉ cần 1 therapist rảnh | TC-UNIT-028 (`oneTherapistIsNotEnough`) | _chưa chạy_ | 🔴 |
| 26 | *(v3.8)* `SpaSlotFinder.countFreeCoupleRooms`: coi phòng đôi đang có buổi là trống | TC-UNIT-028 (`occupiedSuiteIsFull`) | _chưa chạy_ | 🔴 |
| 27 | *(v3.8)* `SpaBookingEngine.checkCredit`: dùng `need = 1` cho Massage đôi | TC-UNIT-059 (`needsTwoCredits`) | _chưa chạy_ | 🔴 |
| 28 | *(v3.8)* `SpaBookingEngine.cancel`: bỏ bước huỷ buổi còn lại của cặp | TC-UNIT-059 (`cancelOneCancelsBoth`, `receptionCancelsPair`) | _chưa chạy_ | 🔴 |

**Quy trình:**

1. Sao `05-Development/TheGrandHeaven-Merged/` ra thư mục tạm; mọi đột biến chỉ làm ở đó.
2. Bước Red ban đầu (nếu viết test mới): tạo stub trả giá trị rỗng hoặc ném `UnsupportedOperationException` → toàn bộ TC-UNIT liên quan phải đỏ → implement → xanh.
3. Áp từng đột biến ở bảng trên, chạy bộ test của file liên quan, chụp màn hình lần đỏ (tên test + thông báo `AssertionFailedError`), khôi phục code.
4. Điền cột "Bằng chứng" và "Kết quả" (🟢 nếu test đỏ đúng như kỳ vọng, 🔴 nếu test **không** đỏ — nghĩa là test chưa đủ mạnh, phải bổ sung).
5. Đính ảnh chụp vào Merge Request.

> **Giới hạn đã biết của `FakeSpaDb`:** `indexOfCall` trả −1 khi không có lời gọi, nên việc **xoá hẳn** một lời gọi khoá (không phải đảo thứ tự) **không** làm unit test đỏ. Đột biến "xoá `lockRoomBooking`" vì vậy không nằm trong bảng; việc đó chỉ TC-INT-001 / 003 (tay) và các lệnh `grep` ở IMP-003 §11.4 bắt được.

---

## 6. Entry / Exit Criteria

### 6.1. Entry Criteria (điều kiện bắt đầu một đợt kiểm thử)

| # | Điều kiện | Trạng thái ở commit `2bd0764` |
|---|-----------|-------------------------------|
| E1 | `IMP-003` và `TDD-003` đã được review, không còn câu hỏi mở chặn việc viết test | 🟡 Đang chờ review của nhóm |
| E2 | Code Module 3 biên dịch được và bộ unit test chạy được (`JUnit 5.6`, Java 17) | 🟢 169 test Module 3 xanh trong trình chạy tự viết (xem §5.1); 🔴 chưa chạy "Test Project" của NetBeans trên toàn dự án |
| E3 | `GH_DATA_KEY` đặt trên môi trường chạy tay (hoặc test dùng `SpaCrypto.initForTest`) | 🟢 unit; 🔴 môi trường tay chưa xác nhận |
| E4 | Database kiểm thử tạo từ `resort.sql` bản mới nhất, chạy hai lần không lỗi (TC-INT-012) | 🔴 chưa kiểm |
| E5 | Có dữ liệu `room_booking` ở trạng thái `Checked-In` (resort.sql **không** seed booking; làm theo IMP-003 §15.0) | 🔴 chưa chuẩn bị |
| E6 | Dữ liệu kiểm thử là **SYNTHETIC**, không có dữ liệu khách thật | 🟢 (unit dùng `FakeSpaDb`) |
| E7 | Hai cổng thử `spa.devLogin.enabled` và `GH_SPA_DEMO_MODE` được bật **chỉ** trên máy dev khi chạy tay | 🟢 mặc định tắt |

### 6.2. Exit Criteria (điều kiện đóng đợt kiểm thử trước hội đồng)

| # | Điều kiện | Trạng thái hiện nay | Còn thiếu |
|---|-----------|---------------------|-----------|
| X1 | Mọi TC-UNIT xanh | 🟢 169 / 169 (trình chạy tự viết, 2026-11-03) | Chạy lại bằng NetBeans trước buổi bảo vệ |
| X2 | Red Gate §5.3 làm đủ 24 đột biến, có ảnh chụp | 🟡 12 / 24 đã chạy (#13–24: v3.2, v3.4, v3.6; chưa có ảnh chụp); #1–12 chưa chạy | Chạy #1–12 và lưu ảnh chụp |
| X3 | TC-INT-001, 003, 008 (mức HIGH) chạy tay và ghi kết quả; các TC-INT / TC-E2E còn lại chạy hoặc ghi rõ lý do hoãn | 🔴 | Chạy tay trước buổi bảo vệ |
| X4 | Truy vấn xác minh Q-V1…Q-V11 (IMP-003 §14.1) trả 0 dòng vi phạm | 🔴 chưa chạy trên SQL Server thật | Đặc biệt Q-V3 (hạn mức), Q-V10 (người nhận), Q-V11 (ngày ngoài kỳ lưu trú) chưa từng chạy |
| X5 | Không còn lỗi mức HIGH mở | 🟡 chưa có danh sách lỗi chính thức | Ghi vào tracker lỗi của nhóm |
| X6 | `grep` kiểm tra kiến trúc ở IMP-003 §11.4 đều đạt | 🔴 chưa chạy lại ở `2bd0764` | Chạy lại |
| X7 | Báo cáo độ phủ (JaCoCo) | 🔴 chưa có | Dự án chưa cấu hình JaCoCo; **không tuyên bố con số độ phủ** khi chưa đo |

### 6.3. Suspension Criteria (khi nào dừng kiểm thử)

| Điều kiện | Hành động |
|-----------|-----------|
| Bộ unit test không biên dịch hoặc > 10% test đỏ sau một thay đổi | Dừng mọi kiểm thử tay; sửa trước, vì kết quả tay không còn tin được |
| `resort.sql` không chạy được trên DB trống | Dừng TC-INT / TC-E2E (E4 không đạt) |
| Phát hiện hồ sơ sức khoẻ lộ ra màn không được phép (TC-INT-008 hoặc TC-E2E-008 đỏ) | Dừng, báo Team Lead + DPO theo IMP-003 §12.2 |
| Mất `GH_DATA_KEY` hoặc đổi khoá khi đã có dữ liệu `v1:` | Dừng; không thử lại bằng khoá khác (IMP-003 §12.2) |

### 6.4. Các thiếu sót đã biết (không che giấu)

1. **Chưa có integration / E2E tự động.** Toàn bộ TC-INT và TC-E2E là kịch bản kiểm tay. Không có file `*IT.java`, không có `m3_fixture.sql`, không có database `TheGrandHaven_Test`.
2. **Chưa có bằng chứng Red Gate** (§5.3) và chưa đo độ phủ.
3. **Nhánh Admin (Q22, Q29, GAP-M3-16):** quyền Admin khi **ghi** đã có unit (TC-UNIT-056, 041, 044, 049); **chưa có unit** cho việc **đọc** `getDailyScheduleForAdmin` / `getSessionDetailForAdmin` có ghi audit `AdminSpaSessionAccessed`. Đây là ngoại lệ có chủ đích của BR-03, chưa có DPO xác nhận; phần đọc chỉ có TC-E2E-010 / 012 (tay).
4. **Q-V3, Q-V10, Q-V11** (IMP-003 §14.1) chưa chạy trên SQL Server thật.
5. **Chú thích trong `resort.sql` lỗi thời:** vẫn ghi 46 bảng (thực tế 47) và "12 therapist, 4 người / ca" (thực tế seed 24 therapist, 3 ca / ngày). Không ảnh hưởng chạy, nhưng dễ gây hiểu nhầm khi đối chiếu; sửa ở lượt cập nhật `resort.sql` sau (khối `SYNC` mới, không sửa code Module 3).
6. **`DDL` còn trạng thái `Pending Payment`** trong `CK_spa_session_status` và hai cột `gateway_txn_ref`, `hold_expires_at` (Module 5 đọc); code Module 3 mới **không** tạo trạng thái này. DDL không chặn được giá trị đó, nên TC-INT-012 chỉ xác nhận rằng nó **không** bị DDL từ chối, không xác nhận nó bị cấm.
7. **`DevLoginServlet`** phải tắt khi triển khai thật (`spa.devLogin.enabled=false`).
8. Số liệu cấu hình ở unit test (`SpaSchedulingPolicy.defaults()`: 08:00–22:00, bước 30′) **khác** cấu hình chạy thật trong `web.xml` (09:00, bước 15′); logic giống nhau nhưng giá trị biên khác (FX-007).
9. **GAP-M3-17:** cờ `byAdmin` ở màn lễ tân lấy từ `user.isManager()` ở Servlet, Service **không** kiểm lại bằng SQL; TC-UNIT-050 truyền `byAdmin = true` thẳng nên không bắt được lỗ hổng này (chỉ TC-E2E-010 tay).
10. **GAP-M3-18:** khoá therapist (Module 1) chỉ **cảnh báo** buổi sắp tới (`confirmSpa=1`), không tự huỷ hay giao lại; phần Module 1 chỉ có kịch bản tay TC-E2E-015.
11. **GAP-M3-19:** `cancel_note` của therapist được mã hoá và không đưa vào audit (TC-UNIT-047 #4), nhưng không có màn hình nào đọc lại nó; không có test khẳng định việc "không màn hình nào hiển thị".
12. **Khối `[S22]` và các ràng buộc mới chưa chạy trên SQL Server thật** (TC-INT-012 #8, #11–14; TC-INT-019); Q-V13, Q-V14, Q-V15 (IMP-003 §14.1) chưa từng chạy. `FakeSpaDb` không thi hành `CHECK` nên không bắt được lỗi ràng buộc.
13. **Ranh giới độ dài:** lý do hiệu chỉnh / huỷ của Admin và ghi chú riêng của therapist giới hạn 500 ký tự bằng hằng `SpaServiceFactory.CORRECTION_REASON_MAX` (không đọc từ `web.xml`, khác `spa.cancel.reasonMaxLength = 200` của lễ tân); test chỉ dùng 501 ký tự, chưa có ca đúng 500.
14. **Bốn file tự đóng phải xoá khỏi dự án** (`SpaAutoCloseListener`, `SpaAutoCloseService`, `SpaAutoCloseServiceImpl`, `SpaAutoCloseListenerTest`) — còn sót thì test cũ sẽ vẫn chạy và mâu thuẫn với Q26; đã nêu ở IMP-003 §11.2.
15. **Massage đôi (v3.8, Q14):** `[S23]` chưa chạy trên SQL Server thật (TC-INT-023); các JSP chọn người thứ hai (`spa-time-slot.jsp`, `reception-spa.jsp`) chưa thử trên Tomcat (TC-E2E-017); buổi đôi cũ không nối được cặp vẫn huỷ / đổi lịch từng người (GAP-M3-20); chưa có unit test cho giới hạn 3 buổi / người / ngày áp lên cả hai người của cặp, cho `CreditCalculator` với `sessionsNeeded = 2`, và chưa chạy Red Gate #25–28.

---

## 7. Rollback Plan

Module 3 **không có migration riêng** (Q2, ADR-M3-001): thay đổi database nằm trong các khối `SYNC` `[S9]…[S23]` của `resort.sql`, là cấu trúc gốc của schema chung. Rollback phần kiểm thử và triển khai vì vậy chỉ là gỡ code và tạo lại database dev, không có script `DROP COLUMN`.

| Tình huống | Hành động |
|------------|-----------|
| Test mới hoặc đột biến Red Gate làm hỏng bản làm việc | Làm trên bản sao tạm (§5.3); bỏ bản sao. Không có gì để hoàn tác trong repo |
| Cần quay về bản code Module 3 trước đó trên nhánh làm việc | `git checkout <commit> -- <file M3>` cho các file của Module 3 (không đụng file Module khác), rồi chạy lại bộ test; **không** `git reset --hard` trên nhánh dùng chung |
| Cần dựng lại dữ liệu dev / test | Tạo lại database bằng `resort.sql` (chạy lại được nhiều lần); dữ liệu thử `Checked-In` làm lại theo IMP-003 §15.0 |
| Sự cố trên môi trường chạy | Làm theo IMP-003 §12.2: khôi phục WAR trước đó, **không** xoá `spa_session` / `folio_line_item` đã ghi (chứng từ); buổi cần huỷ thì dùng chức năng lễ tân huỷ, dòng âm bù trừ |
| Lộ dữ liệu sức khoẻ | Quy trình riêng ở IMP-003 §12.2 (chặn `/spa/therapist` ở `SpaAccessFilter`, truy `audit_log`, báo DPO trong 30 phút) |

> **Không** gỡ các cột `recipient_guest_profile_id`, `recipient_declaration_id`, `charge_amount`, `payment_mode` và các cột credit của `package_spa_inclusion`: chúng là cấu trúc gốc của `resort.sql`, và buổi đã đặt cho khách chỉ có tên không còn chỗ lưu người nhận nếu gỡ cột. Script `M3-MIG-001` của bản 001 đã bị bỏ từ bản 002 vì lý do này.

---

## 8. CASE 2.0 Anti-Pattern Detection

Danh sách đồng bộ với `IMP-003` §17.4 (kèm ràng buộc C1…C11 ở §17.1). Dùng khi review mã do AI sinh ra cho Module 3 và khi thêm test mới.

### 8.1. Dấu hiệu trong code và test

| AP-ID | Anti-pattern | Dấu hiệu | Phát hiện bằng | Test liên quan |
|-------|--------------|----------|----------------|----------------|
| AP-AI-001 | Unconstrained Gen | `INSERT INTO spa_session` ngoài `SpaSessionDaoImpl`; kiểm rảnh rồi ghi mà không khoá | `grep` IMP-003 §11.4; Red Gate #2 | TC-UNIT-012, 029; TC-INT-001, 003 |
| AP-AI-003 | Implicit Decision | Tự thêm retry khi deadlock; tự đổi therapist khi người khách chọn đã bận; tự tạo `folio`; tự ghi `payment` | Review; `grep` `PaymentDao` | TC-UNIT-014 (`noPaymentDependencies`), TC-UNIT-021 |
| AP-AI-005 | Hallucinated Contract | Gọi method / class không có trong §8: `BookingDao.findCurrentBooking()`, `SpaSessionService.createBooking()`, `PaymentGatewayClient`, trạng thái `Pending Payment` trong code mới, `CsrfFilter` cho `/spa/*`, `EncryptionUtil.encrypt()` | Biên dịch; review so với §8 và §5.2 | Toàn bộ TC-UNIT (không biên dịch được thì không chạy) |
| AP-M3-001 | Health leak | `SELECT *` hoặc `notes_encrypted` ngoài Q-HEALTH; join qua `booking.guest_profile_id`; đọc nội dung hồ sơ chưa đồng ý | `grep` §11.4; Red Gate #4, #5 | TC-UNIT-018, 019 (`dtoPrivacy`); TC-INT-008; TC-E2E-008 |
| AP-M3-002 | Trust client | `getParameter("price")`, `"amount"`, `"guestProfileId"`; dùng `stay` / `member` mà Service không kiểm tra lại | `grep` §11.4 | TC-UNIT-022, 030, 031; TC-E2E-002, 006 |
| AP-M3-003 | Recipient shortcut | Chỉ dùng `recipient_guest_profile_id`, bỏ `recipient_declaration_id`; truyền `declaration_id` dương như hồ sơ; khoá `guest_profile` cho khách chỉ có tên | Review | TC-UNIT-032, 033; TC-INT-012; Q-V10 |
| AP-M3-004 | Admin bypass | `if (user.isManager()) skip …` trong method của khách / therapist; Admin ghi / đọc không có `audit_log`; hàm ghi của Admin không gọi `requireAdminAccess` | Review; quyền ghi có unit (TC-UNIT-056, 044, 049); **chưa có unit cho đọc `*ForAdmin` có audit** | TC-E2E-010, 012 (tay) |
| AP-M3-005 | Unfiltered URL | Servlet mới dưới `/spa/` không có rule ở `SpaAccessFilter`; form `POST` thiếu `_csrf`; chuỗi tiếng Việt cứng trong JSP thay vì `SpaI18n` | Review; thêm rule thì thêm test | TC-UNIT-035, 037; TC-E2E-004, 008 |

### 8.2. Anti-pattern riêng của việc viết test (bài học từ TDD-002)

| AP-ID | Anti-pattern | Biểu hiện đã gặp | Cách tránh |
|-------|--------------|------------------|------------|
| AP-T-001 | Tiền đề công cụ sai | TDD-002 mô tả test bằng Mockito (`InOrder`, `verify`, `@ParameterizedTest`) nhưng code dùng `FakeSpaDb` viết tay | Mô tả test đúng công cụ thật; đối chiếu `git ls-files test/` trước khi viết TC |
| AP-T-002 | Mô tả hành vi chưa từng có | "Phiên không phải hôm nay → `M3-003`" (đã bị Q20 bỏ); `suggestedDates` có 24/10 (Q16 làm rỗng); `Pending Payment` bị DDL từ chối (DDL không từ chối) | Mỗi dòng kỳ vọng phải truy được tới một assert thật hoặc một câu DDL thật; còn lại ghi "Không có trong test" |
| AP-T-003 | Test xanh nhưng không bắt được lỗi | Xoá hẳn lời gọi khoá không làm `FakeSpaDb` đỏ | Red Gate §5.3; ghi rõ giới hạn của `indexOfCall` |
| AP-T-004 | Khẳng định độ phủ không có số liệu | Nêu "phủ > 80%" khi chưa đo | Không nêu số khi chưa có JaCoCo |
| AP-T-005 | Lẫn cấu hình test với cấu hình chạy | Lấy 30′ / 08:00 của `defaults()` làm mốc nghiệp vụ | Ghi rõ ở FX-007; kịch bản tay dùng giá trị `web.xml` |

### 8.3. Checklist review trước khi đóng TDD-003

- [ ] Mỗi TC có ít nhất một test thật (hoặc được đánh dấu 🔴 và có kịch bản tay) — **đã đối chiếu 56 TC-UNIT với 28 file ở §5.1**
- [ ] Không có dòng "Expected" nào không truy được tới assert / câu DDL / quy tắc nghiệp vụ trong IMP-003
- [ ] §5.3 có bằng chứng cho ít nhất các đột biến #1, #2, #3a, #7 trước buổi bảo vệ
- [ ] Danh sách thiếu sót §6.4 đã được nhóm biết và chấp nhận (hoặc có kế hoạch xử lý)
- [ ] Dữ liệu kiểm thử đều **SYNTHETIC**
- [ ] Không có phần nào của tài liệu yêu cầu **sửa code Module 3**; mọi lệch giữa spec và code đã được xử lý bằng cách sửa spec

---

**End of GRANDHAVEN-M3-TDD-003 — Test Specification v3.2**
