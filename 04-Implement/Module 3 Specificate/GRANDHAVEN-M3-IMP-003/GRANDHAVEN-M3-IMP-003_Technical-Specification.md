# ENGINEERING DOCUMENTATION STANDARD (EDS) v2.0

# Module 3: Spa & Therapy Scheduling Engine (CORE 1) — Technical Specification

| Field                                | Value                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| ------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Document ID**                | `GRANDHAVEN-M3-IMP-003`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Version**                    | `3.8`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| **Date**                       | `2026-11-16`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| **Status**                     | `Draft`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Document Owner**             | `[ ] Cần xác nhận — Module 3 Owner (Student 3)`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Author**                     | `Võ Quang Trường — soạn thảo`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Reviewed by**                | `[ ] Pending — Team Lead G4`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **DPO Sign-off**               | `[ ] Pending` *(module đọc `health_profile` loại `PHYSICAL_CONDITION` — bắt buộc)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| **Approved by**                | `[ ] Pending`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **Last Review**                | `2026-11-07`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| **Based on EDS**               | `v2.0` (`00-Policy/PHASE-3_TDS.md`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| **Tài liệu đi kèm**        | `GRANDHAVEN-M3-TDD-003_Test-Specification.md` — đặc tả kiểm thử TDD (cùng thư mục). **Không có file migration riêng**: mọi thay đổi database sửa thẳng vào `03-Design/Database/resort.sql` (quyết định nhóm Q2)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **Quan hệ với bản trước** | **Bản hợp nhất** của `GRANDHAVEN-M3-IMP-001` v1.0 và `GRANDHAVEN-M3-IMP-002` v2.2, viết lại theo code đang chạy ở nhánh `module-1-and-2`, commit `2bd0764` (2026-11-01). Hai bản cũ **giữ nguyên** làm hồ sơ lịch sử; nhóm dùng bản này. Nguyên tắc v3.0: **code đã chạy là nguồn sự thật** — chỗ nào bản cũ lệch code thì sửa tài liệu, không sửa code. §0.5 ghi khác biệt giữa các bản. **v3.1** (2026-11-02) thêm tính năng người đặt lịch (Q25) trên code sau commit `2793749` · **v3.3** (2026-11-07) cập nhật Q25 theo code: người đi cùng ở phòng / gói khác của cùng tài khoản cũng chọn được làm người đặt · **v3.6** (2026-11-10) thêm hai giới hạn cho khách tự đặt / tự huỷ buổi và hộp xác nhận trước khi đặt / huỷ (Q31, `M3-024`, `M3-025`) · **v3.7** (2026-11-13) bỏ bước chọn người đặt của Q25: người đặt mặc định là chính khách đang đăng nhập, người ở phòng / gói khác không còn chọn được |
| **Liên quan**                 | `GRANDHAVEN-M1-IMP-001` (dùng chung: `DbContext`, `model.AuditLog`, `model.HealthProfile`, `EncryptionUtil` — chỉ để đọc ghi chú cũ; hồ sơ sức khoẻ nhập hộ khách đi cùng; trang Staff Management nhúng workspace Therapist) · `GRANDHAVEN-M2-IMP-001` (`booking`, `room_booking`, `room_booking_member`, `residence_declaration`; `ItineraryServiceImpl` gọi `SpaSessionService.getStaySessions()`) · `GRANDHAVEN-M5-IMP-001` (tính tiền, thu tiền, chặn check-out bằng `FolioDaoImpl.hasPendingSpaOrders`) · Module 6 (dọn phòng trị liệu, đọc `spa_session`)                                                                                                                  |

---

## CHANGELOG

> **Policy 4.4 — Immutable History:** Không bao giờ xóa thông tin cũ. Mọi thay đổi phải ghi vào bảng này.

| Ngày      | Người thực hiện | Nội dung thay đổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| ---------- | ------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-10-06 | Võ Quang Trường  | *(Bản 001 — `GRANDHAVEN-M3-IMP-001` v1.0, chép nguyên dòng CHANGELOG của bản 001.)* Tạo tài liệu lần đầu. Nguồn: `UC-HAVEN-SPEC-2026` §5 (UC11–UC15), §9.3, §10; `BR-GH-2026` (`Business_Rules.md`); `Screen Flow (1).drawio`; Figma `guest-spa-therapy`, `therapist-dashboard`, `session-details`; AD 3.1–3.7 (3.1, 3.2, 3.7 là bản đã cập nhật 2026-10-05); `WF03`; `resort.sql` 31 bảng; ADR-001; Coding Convention v2.1. Áp dụng quyết định giảng viên ngày 2026-10-05 về đặt phòng theo nhóm: thành viên gắn tài khoản vào phòng bằng mã booking (D2), số buổi spa trong gói dùng chung cả phòng (D3), cộng phí vào phòng không cần người đặt duyệt (D4), buổi ngoài gói được cộng vào phòng **hoặc** trả ngay (D-PAY), database sửa sau (D7). Mục 5.2 dùng SQL Server DDL thay Prisma; mục 9 là URL mapping Servlet thay REST thuần                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| 2026-10-12 | Võ Quang Trường  | Tạo bản **002**. Lý do: rà soát chéo ngày 2026-10-11 phát hiện 001 lệch `resort.sql` hiện tại và lệch spec Module 1, 2, 5; nhóm chốt thêm các quyết định Q1–Q11 (§0.3). Thay đổi chính: **bỏ thanh toán online** (bỏ trạng thái `Pending Payment`, giữ chỗ, callback cổng thanh toán, `PaymentGatewayClient`); **Module 3 chỉ ghi nhận phí** (`spa_session` + `folio_line_item`), không ghi `payment` — Module 5 tính và thu tiền; chỉ **tài khoản** mới đặt được spa; buổi trả phí **chỉ khi phòng hết buổi trong gói**; ca làm therapist 3 ca/ngày 08:00–22:00; huỷ chỉ khi còn **hơn 24 giờ**; thêm lễ tân huỷ buổi, khách huỷ buổi trả phí (ghi dòng phí âm), trang xác nhận, đổi lịch loại trừ chính buổi đang đổi; sửa mã BR theo tài liệu gốc; sửa đường dẫn nguồn; bỏ M3-MIG-001 và script rollback vì `resort.sql` đã có cấu trúc mới                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| 2026-10-14 | Võ Quang Trường  | **Sửa Q6** (nhóm chốt phương án B). Bản 2.0: buổi trả phí **chỉ** đặt được khi phòng đã hết buổi trong gói. Bản 2.1: buổi trả phí đặt được bất cứ lúc nào trong kỳ lưu trú (khách và lễ tân); **chỉ chặn** khi dịch vụ đó vẫn còn đặt được trong gói (tránh khách trả tiền cho buổi được miễn phí) — `M3-018` đổi nghĩa và lời nhắn. Lý do: ràng buộc cũ buộc khách dùng hết buổi trong gói trước khi được mua dịch vụ ngoài gói, không sát thực tế vận hành. Cập nhật: §0.3 Q6, §0.4 L15, §0.5, §1.1, §2, ADR-M3-006, ADR-M3-007, §5.2.1 I11, §6.1, §6.3, §6.4, §6.5, §8.1, §8.3, §9, §10 `M3-018`, §11.3, §13.1, §13.2, §14.1, §15.3, §15.4, §17.1, §17.2, Phụ lục A. Không đổi `resort.sql`, không thêm mã lỗi mới                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| 2026-10-14 | Võ Quang Trường  | Thêm endpoint `GET /spa/schedule/start?spaServiceId=` (§9.1, §9.2): nút "Đặt lịch" ở trang chi tiết dịch vụ đi thẳng tới trang chọn giờ của dịch vụ đó, tự chọn `INCLUDED` khi dịch vụ còn đặt được trong gói, ngược lại `PAID` (Q6). Không đổi Service / DAO / database                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| 2026-10-14 | Võ Quang Trường  | Thêm **Q12** — therapist nghỉ ít nhất `spa.therapist.breakMinutes` (mặc định **15 phút**) giữa hai buổi liền nhau (nhóm chốt: khoảng cách giữa hai buổi, không phải khung nghỉ cố định trong ca). Cập nhật: §0.3 Q12, §2, ADR-M3-002 (quy tắc rảnh của therapist; nhấn mạnh chọn người ít phiên nhất để chia đều 12 therapist), §5.2.1 I13, §5.2.3 Q-OVL-T (tham số nới khoảng nghỉ), §10 `M3-007`, §11.1 tham số mới, §13.1 TC-UNIT-004, TC-UNIT-009, §17.1 C2, §17.2. Phòng và người nhận không áp khoảng nghỉ. Không đổi `resort.sql`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| 2026-10-14 | Võ Quang Trường  | Sửa thứ tự chọn therapist khi **hoà nhau** (ADR-M3-002): bỏ "`account_id` nhỏ nhất", thay bằng **xoay vòng theo thứ tự khung** trong nhóm hoà. Lý do: ngày chưa có phiên nào, mọi khung của một ca đều gợi ý cùng một người (người có id nhỏ nhất), 3 người còn lại trong ca không được gợi ý. Cập nhật bảng dữ liệu mẫu (12 therapist, ca 09:00–22:00) cho khớp `resort.sql`. Sửa: ADR-M3-002, §13.1 TC-UNIT-006. Không đổi SQL, API, DTO                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| 2026-10-14 | Võ Quang Trường  | Chốt **mỗi phòng trị liệu 1 chỗ**: một phòng chỉ nhận một buổi tại một thời điểm. `resort.sql`: Bamboo Room đổi `capacity` 2 → 1 (1 giường), thêm kiểm tra 51013 (mọi phòng `capacity = 1`). Code đã đúng sẵn (kiểm tra chồng lấn theo phòng — I4), chỉ bổ sung comment. Sửa: ADR-M3-002 (điều kiện phòng rảnh), ADR-M3-004 (seed), §5 bảng dữ liệu mẫu, I4, GAP-M3-10. Không đổi câu SQL trong code, API, DTO                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| 2026-10-14 | Võ Quang Trường  | Chia lại 6 phòng trị liệu theo nhu cầu: **Massage Therapy 3 · Body Treatment 2 · Facial Care 1** (trước: 2-2-2). Lý do: massage có trong cả hai gói và có liệu trình 30′; body treatment dài 75–90′; facial không có trong gói nào (chỉ khách trả phí). `resort.sql`: Camellia Room đổi `room_type` Facial Care → Massage Therapy. Số liệu trình giữ nguyên 2 / hạng mục. Tối đa cùng lúc: Massage 3, Body 2, Facial 1, toàn spa ≤ 4 (số therapist / ca). Sửa: ADR-M3-004 (seed), §5 bảng dữ liệu mẫu. Không đổi code                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| 2026-10-14 | Võ Quang Trường  | Thêm **Q13** — hiển thị trạng thái khung giờ (còn chỗ / còn 1 chỗ / hết chỗ / trùng lịch), số chỗ = min(therapist rảnh, phòng trống); chấm mức còn chỗ trên ô ngày; nhóm Sáng / Chiều / Tối theo ca. Thêm `SlotStatus`, `DayAvailability`, `SlotItemDto`; `SlotDto`, `SlotSearchResponse`, `SlotFinderResult` thêm trường; `SpaAvailabilityService.summarizeDays()`, `SpaSessionService.getDayAvailability()`. Chỉ để hiển thị — khoá và kiểm tra lại khi đặt giữ nguyên (ADR-M3-001). Sửa: §0.3 Q13, §2, §8.1, §8.3, §13.1 (TC-UNIT-023..025). Không đổi database, câu SQL, URL                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| 2026-11-01 | Võ Quang Trường  | Tạo bản **003** (v3.0) — hợp nhất 001 và 002, viết lại theo code ở commit `2bd0764`. Quyết định của chủ Module 3: không sửa code Module 3 nữa, lệch đâu sửa tài liệu đó; hạ tầng riêng của Module 3 (`SpaAccessFilter`, `SpaCsrf`, `SpaLocaleFilter`, `SpaI18n`, `SpaCrypto`, DAO trong `spa/support/dao`) là kiến trúc chính thức. Nội dung chính: **Q5** viết lại (một tài khoản thao tác cho cả phòng); **Q11** giờ thật 09:00–22:00, 3 ca 09:00–13:30 / 13:00–17:30 / 17:00–22:00, lưới 15 phút; thêm **Q14–Q24** (phòng đôi, credit theo phạm vi dòng gói, chặn ngày check-out, chọn phòng khi có nhiều phòng, đặt hộ trong phòng, người dùng liệu trình theo bản khai lưu trú, therapist xem đầy đủ mọi buổi được phân công, lễ tân chọn gói lưu trú, Admin giám sát workspace Therapist, chế độ demo, hạ tầng riêng); sửa L2, L5, L16, L19, L20, L23, L24, thêm L25–L28; sửa ADR-M3-001…007, thêm **ADR-M3-008** (phòng đôi), **ADR-M3-009** (credit theo phạm vi), **ADR-M3-010** (hạ tầng riêng và song ngữ); thêm mã lỗi **M3-019**; thêm URL `/spa/stays`, `/spa/members`, `/spa`, `/spa-services`, `/spa-lang`; cập nhật DDL (`recipient_declaration_id`, `spa_villa_guest_allowance`, cột credit), dữ liệu mẫu (11 phòng, 11 dịch vụ, 24 therapist, 18 gói, không seed booking), phân quyền (Admin), kiểm thử (132 unit test hiện có, TC-UNIT-026…, TC-INT chưa tự động hoá). Đóng GAP-M3-10, GAP-M3-13; thêm GAP-M3-14…16 |
| 2026-11-02 | Võ Quang Trường  | **v3.1** — thêm **Q25 người đặt lịch** (sửa code có chủ đích theo yêu cầu chủ Module 3, ngoại lệ của nguyên tắc v3.0 "không sửa code" vì đây là tính năng mới, không phải chỉnh cho khớp spec). Trang chọn giờ có mục **"Ai là người đặt?"** liệt kê đủ người đang ở CHÍNH phòng / gói đó (cùng nguồn `RoomPeople`, kể cả khách đi cùng chỉ có tên); người phòng khác bị từ chối bằng mã lỗi mới **M3-020**. Lễ tân đặt ở màn lễ tân → "Lễ tân <tên>". Dòng **"Người đặt"** thêm vào lịch trình (Module 2), trang xác nhận, lịch và chi tiết buổi của therapist, bảng buổi sắp tới của lễ tân. DDL: 3 cột `booked_by_guest_profile_id`, `booked_by_declaration_id`, `booked_by_account_id` + FK + `CK_spa_session_one_booker`, SYNC **[S21]** có điền ngược từ `audit_log`. Thêm `SpaBookedBy` (§8.3), TC-UNIT-040 (9 test), truy vấn Q-V12; tổng 141 unit test                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| 2026-11-03 | Võ Quang Trường  | **v3.2** — đồng bộ tài liệu với code sau ba gói thay đổi của chủ Module 3 (quyết định 2026-11-02 → 2026-11-03; ngoại lệ có chủ đích của nguyên tắc v3.0 "không sửa code", cùng lý do như v3.1). **Gói A**: đóng buổi `Completed` / `No-Show` **thủ công, không có tự đóng** (therapist từ giờ bắt đầu; lễ tân / Admin từ giờ kết thúc, mã lỗi mới `M3-021`), nhắc buổi quá giờ chưa đóng, ghi "Đóng bởi", Admin hiệu chỉnh kết quả đã đóng (Q26). **Gói B**: therapist / Admin huỷ buổi đến hết giờ kết thúc với mã lý do cố định (mã lỗi mới `M3-022`), lễ tân / Admin đổi therapist giữ nguyên giờ và phòng, khách thấy buổi do spa huỷ với nhãn trung tính (Q27). **Gói C**: lễ tân đặt được cả buổi **trong gói** (Q28). **Admin vào theo vai trò** thay cho cờ `embed=admin` (Q29, sửa Q22). Database: khối SYNC `[S22]` thêm 10 cột `outcome_*` / `cancelled_*` / `cancel_*`, ràng buộc và index `IX_spa_session_status_end`. Cập nhật: §0.3 (Q10, Q21–Q23, Q26–Q29), §0.4 (L29–L32), §0.5.3, DEP-M3-13…15, §1.1, §2, ADR-M3-001 / 003 / 006, §5.2, §6.5, §6.8, §6.10–§6.12, §7, §8, §9, §10, §11.2, §13 (TC-UNIT-041…056 → 169 `@Test` trong 28 file), §14.1 (Q-V13…15), §16, §17, GAP-M3-17 / 18 / 19. Đối chiếu với code ở thư mục làm việc ngày 2026-11-03 (nhánh `module-1-and-2`, sau commit `2cd0a5f`); **chưa chạy trên SQL Server thật**. Các dòng CHANGELOG cũ giữ nguyên (Policy 4.4)          |
| 2026-11-07 | Võ Quang Trường  | **v3.3** — đồng bộ **Q25 người đặt lịch** với code hiện tại (không đổi code). Bản v3.1–v3.2 ghi người ở phòng / gói khác không được chọn và bị `M3-020`; code nay cho chọn **người đi cùng ở phòng / gói khác của cùng tài khoản** và **chính chủ tài khoản khi họ ở gói khác** (`SpaSessionServiceImpl.listCompanionsInOtherStays()`, `.companionsInOtherStays()`, `.bookedByOf()`; `SpaMemberChoice.otherStayLabel`; `ScheduleSpaSessionServlet` gộp hai danh sách thành `bookers`). Buổi, hạn mức và người dùng liệu trình vẫn thuộc phòng đang chọn. Cập nhật: §0.3 Q25, §2 (dòng Q25), §8.1 (thêm `listCompanionsInOtherStays`), §8.3 (`SpaBookingRequest`, `SpaMemberChoice`), §10 `M3-020` (lời nhắn VI / EN và điều kiện), §13.1 TC-UNIT-040 (`SpaBookedByTest` 7 → 11), §13 hiện trạng kiểm thử, Phụ lục (thuật ngữ). Không đổi `resort.sql`, câu SQL, URL, mã lỗi. Các sequence diagram §6 không vẽ bước chọn người đặt nên giữ nguyên                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| 2026-11-08 | Võ Quang Trường  | **v3.4** — thêm **Q30**: therapist chỉ ghi `Completed` khi buổi đã diễn ra **quá 50% thời lượng** (`now − start_time > (end_time − start_time) / 2`); `No-Show` vẫn ghi được từ giờ bắt đầu; lễ tân / Admin vẫn từ giờ kết thúc (Q26, `M3-021`); chế độ demo (Q23) vẫn bỏ qua trong cùng ngày. Sửa code có chủ đích theo yêu cầu chủ Module 3 (ngoại lệ của nguyên tắc v3.0 "không sửa code", cùng lý do như v3.1–v3.2): `SpaDemoConfig.isHalfElapsed()` / `.canComplete()` / `.completeAfter()`, `TherapistSessionServiceImpl.markSessionStatus()`, `SpaMapper.toTherapist()`, `TherapistSessionResponse.canComplete` / `.completeAfterLabel`, `session-detail.jsp`, mã lỗi mới `M3-023` (`SpaMessages`, `spa.properties`, `spa_en.properties`). Cập nhật: §0.3 (Q23, Q26, Q30), §1.1 (phạm vi UC14), §2 (dòng Q23, Q30), §6.8 (state machine, invariant 6), §6.11 (sequence `M3_CloseAndCorrect`: thêm một bước tự gọi `canComplete`), class diagram (`SpaDemoConfig`), §7 (audit `demoEarlyOutcome`), §8 (`markSessionStatus`, `TherapistSessionResponse`, `SpaDemoConfig`), §10 (`M3-023`), §13 hiện trạng kiểm thử. Không đổi `resort.sql`, câu SQL, URL, DAO. Các sequence diagram khác (`M3_AdminOversight`, `M3_StaffCancelReassign`, ...) giữ nguyên                                                                                                                                                                                                                                             |
| 2026-11-09 | Võ Quang Trường  | **v3.5** — chỉ thêm tài liệu, **không đổi code và không đổi database**. Thêm **§4.5 Lỗ hổng đã biết và rủi ro còn lại (lạm dụng / abuse)**: cơ chế đang chặn, ba lỗ hổng đã biết (LH-1 giữ chỗ bằng đặt rồi huỷ lặp lại; LH-2 nhân viên huỷ hoặc hiệu chỉnh sau khi đã trị liệu để lấy lại credit / phí; LH-3 chưa có chỗ xem `audit_log` để phát hiện LH-2), một rủi ro còn lại (RR-1 therapist đóng sai kết quả, ảnh hưởng báo cáo UC25), các quyết định thiết kế không coi là lỗ hổng, ba câu SQL truy vết Q-A1…Q-A3 (chưa chạy trên SQL Server thật) và hướng khắc phục chưa làm. Thêm một dòng "Abuse / lạm dụng" vào bảng §4.3. |
| 2026-11-10 | Võ Quang Trường | **v3.6** — thêm **Q31**: hai giới hạn **chỉ áp cho khách tự thao tác** (lễ tân, therapist, Admin không bị giới hạn). (a) Mỗi người nhận được tự đặt tối đa `spa.guest.maxSessionsPerDay` (mặc định **3**) buổi chưa huỷ trong một ngày, tính cả buổi trong gói lẫn buổi trả phí, cả khi đổi lịch sang ngày khác (loại chính buổi đang đổi); vượt → `M3-024` (409). (b) Mỗi phòng (`room_booking`) được tự huỷ tối đa `max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay × guest_count)` lần mỗi ngày (mặc định `max(2, 1 × số người)`), đếm `cancelled_by_role = 'GUEST'` theo ngày huỷ, tính lại từ 00:00; đổi lịch và huỷ của nhân viên không tính; vượt → `M3-025` (409). Giao diện: hộp xác nhận trước khi đặt (kèm "còn X lần đặt") và trước khi huỷ (kèm "còn X lần huỷ, cần đổi giờ thì dùng Đổi giờ"); hết lượt thì trang chọn giờ ẩn nút xác nhận kèm cảnh báo, lịch trình thay nút Huỷ bằng dòng giải thích. Sửa code có chủ đích theo yêu cầu chủ Module 3 (ngoại lệ của nguyên tắc v3.0 "không sửa code", cùng lý do như v3.1–v3.4); **không đổi database**. Code: `SpaSchedulingPolicy` (3 tham số `spa.guest.*`, `guestCancelQuota()`), `SpaSessionDao.countRecipientSessionsOnDate()` / `.countGuestCancelsBetween()`, `SpaBookingEngine.requireGuestDailySessionLimit()` / `.requireGuestCancelQuota()`, `SpaSessionService.guestSessionsLeftOnDate()` / `.guestCancelsLeftToday()`, `ScheduleSpaSessionServlet`, `ItineraryServlet` (Module 2, chỉ để hiển thị số lần còn lại), `spa-time-slot.jsp`, `itinerary.jsp`, `SpaMessages`, `spa.properties` / `spa_en.properties`, `web.xml`; test mới `SpaGuestLimitsTest` (10 `@Test`, TC-UNIT-057). Cập nhật: §0.3 Q31, §0.5.4, §1.1, §2, §4.3, §4.5 (LH-1 giảm), §5.1 (class diagram), §5.2.3 (`Q-DAY-COUNT`, `Q-GUEST-CANCEL-COUNT`), §6.1, §6.4, §6.5, §6.7, §8.1, §8.2, §8.4, §9.2, §10 `M3-024` / `M3-025`, §11.1 (tham số mới), §13.1 TC-UNIT-057. |
| 2026-11-10 | Võ Quang Trường | **v3.6 (bổ sung)** — thêm **Q32**: `RoomPeople` chỉ ghép tên khai với tài khoản khi tên đó được khai **đúng một lần** (sửa lỗi gộp hai người trùng tên người đặt vào một tài khoản; giảm một phần **GAP-M3-15**). Sửa code có chủ đích theo yêu cầu chủ Module 3 (cùng ngoại lệ của nguyên tắc v3.0 "không sửa code"); **không đổi database, API, DTO**. Code: `RoomPeople.of()` (đếm số người khai mỗi tên) và `.declaredOnce()`; test mới `RoomPeopleTest` (6 `@Test`, TC-UNIT-058). Cập nhật: §0.3 Q19 (ghi chú), Q32 và dòng "Q1–Q32", §0.4 L26, §0.5.4, §2, §8.3 (`RoomPeople.Person`), §13.1 TC-UNIT-058, GAP-M3-15. |
| 2026-11-10 | Võ Quang Trường | **v3.6 (bổ sung)** — vẽ lại **11 sequence diagram** (§6.1–§6.7, §6.9–§6.12) hoàn toàn bằng **tiếng Anh** (trước đây pha tiếng Việt không dấu và tiếng Anh) và rút ngắn đường nối: nội dung chú thích dài chuyển sang `note`, thông điệp dài ngắt dòng, đặt `SQL Server` ngay cạnh các thành phần gọi nó nhiều nhất. Chỉ đổi cách trình bày: không đổi bước, tên câu SQL, mã lỗi `M3-xxx`, URL hay code. Riêng §6.9 các lệnh `INSERT spa_session` nay do `SpaBookingEngine` gửi (trước đây vẽ nhầm là do khách gửi). Ảnh PNG xuất tại `D:\isp external\sd`. Phần văn xuôi và tiêu đề tiếng Việt của §6 giữ nguyên |
| 2026-11-13 | Võ Quang Trường | **v3.7** — **bỏ bước chọn "Ai là người đặt?" của Q25** (sửa code có chủ đích theo yêu cầu chủ Module 3, ngoại lệ của nguyên tắc v3.0 "không sửa code", cùng lý do như v3.1–v3.6; **không đổi database**). Lý do: tên người đặt chỉ là lựa chọn do người bấm tự khai, không xác minh được; điều đáng tin là tài khoản đăng nhập (`booked_by_account_id`, lấy từ session) — người đặt nay luôn mặc định là chính khách đang đăng nhập (nếu họ ở phòng) hoặc không gắn người nào (người đặt phòng không ở lại; vẫn ghi tài khoản). Đồng thời bỏ phần v3.3: người đi cùng ở phòng / gói khác — kể cả cùng một tài khoản — không còn chọn được làm người đặt (`M3-020` nếu một yêu cầu tự tạo vẫn gửi). Code: `SpaSessionServiceImpl.bookedByOf()` chỉ nhận người thuộc `RoomPeople` của phòng đang chọn; xoá `.companionsInOtherStays()`, `.listCompanionsInOtherStays()`, `SpaSessionService.listCompanionsInOtherStays()`, `SpaMemberChoice.otherStayLabel`; `ScheduleSpaSessionServlet` không còn đọc tham số `bookedBy` (`resolveBookedBy()` → `defaultBooker()`); xoá `SpaServletSupport.bookedByParam()`; `spa-time-slot.jsp` bỏ mục "Ai là người đặt?" (dòng "Người đặt" ở tóm tắt vẫn hiện, chỉ để đọc); `gh-spa.js` bỏ khối chọn người đặt; `spa.properties` / `spa_en.properties` bỏ `bookedBy.pickLabel`, `.note`, `.notChosen`, `.otherStay`, `.selfOtherStay` và sửa lời nhắn `M3-020`. "Ai sẽ dùng liệu trình này?" (Q18 / Q19) **không đổi**. Cập nhật: §0.3 Q25, §2 (dòng Q25), §8.1, §8.3 (`SpaBookingRequest`, `SpaMemberChoice`), §10 `M3-020`, §13.1 TC-UNIT-040, mục rủi ro "Người cùng phòng huỷ / đổi lịch hộ nhau", Phụ lục (thuật ngữ). Không đổi `resort.sql`, câu SQL, URL. Các dòng CHANGELOG cũ giữ nguyên (Policy 4.4). **Chưa chạy bộ test sau thay đổi này** (xem TDD-003 v3.7) |
| 2026-11-16 | Võ Quang Trường | **v3.8** — **sửa Q14: Massage đôi (Couples Massage) đặt theo CẶP** (chủ Module 3 chốt 2026-11-15; sửa code có chủ đích, cùng ngoại lệ của nguyên tắc v3.0 "không sửa code" như v3.1–v3.7; **có đổi database**: SYNC `[S23]`). Lý do: liệu trình đôi dành cho hai người, nhưng bản v3.0–v3.7 cho mỗi người tự đặt một buổi rồi ghép phòng (`RoomSharing`), nên một khách vẫn đặt được Couples Massage một mình và huỷ / đổi lịch một người làm lệch cặp. Luật mới: một lần đặt chọn **hai người khác nhau đang ở cùng phòng villa** và **hai therapist khác nhau**; ghi **hai dòng** `spa_session` trong một transaction, cùng giờ, cùng một phòng trị liệu đôi (`capacity ≥ 2`) **trống hẳn**, nối bằng cột mới `couple_group_id` (= `session_id` của dòng thứ nhất); trừ **2** buổi trong gói; buổi trả phí: giá dịch vụ (90) là giá **cả cặp**, chia 45 + 45 cho hai dòng (`charge_amount` + dòng phí folio); huỷ một người là huỷ cả cặp (khách tự huỷ một cặp tính **1** lượt Q31); đổi lịch một người là đổi cả cặp. Mã lỗi mới `M3-026`. Code: `SpaCouples`, `LockedPair` (mới); `SpaBookingEngine.lockAndValidatePair()`, `.insertPair()`, `.reschedulePair()`, `cancel()` huỷ cả cặp; `CreditCalculator.remaining(..., sessionsNeeded)`; `SpaSlotFinder` chế độ cặp; `SpaSessionDao.setCoupleGroup()`, `.findCouplePartnerId()`, `.findRoomOverlapSessionIds()`; trường người thứ hai trong các DTO yêu cầu, `SlotQuery`, `SlotFinderInput`, `SlotDto`; Servlet và JSP (`spa-time-slot.jsp`, `reception-spa.jsp`, `spa-booking.jsp`, `spa-services.jsp`) có mục chọn người thứ hai và ghi giá "cho cả cặp". Test: `SpaSlotFinderCoupleRoomTest` viết lại (3 → 5), file mới `SpaCoupleBookingTest` (12, TC-UNIT-059). `resort.sql`: cột `couple_group_id`, index `IX_spa_session_couple`, khối SYNC **[S23]** (thêm cột, index, nối các cặp Massage đôi đã có); cùng đợt, 9 tài khoản mẫu đổi tên hiển thị sang tên Việt (email giữ nguyên; therapist `account_id` 2: Sarah → Sương). Cập nhật: §0.3 Q14, §0.5.5 (mới), §2 (Q14), ADR-M3-001, ADR-M3-002, ADR-M3-008 (sửa đổi v3.8), ADR-M3-009, §4.4, §5.1, §5.2 (DDL, `[S23]`, seed, I4, I7, I15 mới, Q-INSERT, Q-GUEST-CANCEL-COUNT, câu mới Q-ROOM-OVERLAP-IDS, Q-SET-COUPLE, Q-COUPLE-PARTNER), §6.1 (ghi chú), §6.7 (ghi chú), §6.9 (vẽ lại), §7.1, §8.1–§8.3, §9.1, §9.2, §10 `M3-026`, GAP-M3-10, GAP-M3-20 (mới), §11.2, §11.3, §13 (TC-UNIT-028, TC-UNIT-059, TC-INT-014, TC-INT-023, TC-E2E-017), §14.1 (Q-V2b, Q-V2c), §14.3, §15.0, §15.7, §15.10 (mới), §17 C2, Phụ lục A, B. Các dòng CHANGELOG cũ giữ nguyên (Policy 4.4). **Chưa chạy** `[S23]` trên SQL Server thật; JSP chưa thử trên Tomcat; bộ unit test Module 3 chạy xanh ngày 2026-11-15 bằng trình chạy JUnit tự viết |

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
(1) Đọc §0.3 Quyết định, §0.4 Logic Issues và §0.6 Phụ thuộc
(2) Viết test theo GRANDHAVEN-M3-TDD-003 → chạy → xác nhận FAIL (Red Gate §14.3)
(3) Implement đúng chữ ký §8 → test xanh
(4) Refactor, giữ test xanh
(5) Tick Checklist §11.4 và §17.3 rồi mới tạo Merge Request (KHÔNG push main)
```

- **Spec-Driven:** class, method, câu SQL, mã lỗi trong code phải có ở §5, §8, §10. Thứ chưa có thì sửa spec trước (ghi CHANGELOG) rồi mới code.
- **Test-Driven:** mỗi rule ở §2 có ít nhất một test ở §13 và `GRANDHAVEN-M3-TDD-003`. Test phải FAIL với stub trước khi implement.

### 0.2. Nguồn đặc tả

| Ưu tiên | Tài liệu                                                                                                                                                                                                                                    | Phần dùng                                                                                                                                                                                                                                                                                                                                                                   |
| --------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1         | `02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md` (Document ID `UC-GRANDHAVEN-SPEC-2026`)                                                                                                               | §5 UC11–UC15, §2 Actor, §9 Traceability, §10 BR-01…BR-11                                                                                                                                                                                                                                                                                                                |
| 2         | `02-Requirement/Docs-Requirement/ISP392-HOS-04.md` (đề bài)                                                                                                                                                                              | Module 3 (CORE 1), 2D Double-Booking                                                                                                                                                                                                                                                                                                                                          |
| 3         | `03-Design/Database/resort.sql` (47 bảng — script tự kiểm tra 51001)                                                                                                                                                                    | `spa_session`, `therapist_schedule`, `spa_service`, `treatment_room`, `retreat_package`, `package_spa_inclusion`, `spa_villa_guest_allowance`, `booking`, `room_booking`, `room_booking_member`, `residence_declaration`, `guest_profile`, `health_profile`, `account`, `role`, `account_role`, `folio`, `folio_line_item`, `audit_log` |
| 4         | `03-Design/ADR-001_MVC-Pattern.md`                                                                                                                                                                                                          | 4 layer, AI Prompt Constraint                                                                                                                                                                                                                                                                                                                                                 |
| 5         | `03-Design/Coding-Convention.md`                                                                                                                                                                                                            | Đặt tên, package, layer rule, kiểu dữ liệu, AuthFilter, transaction, Git                                                                                                                                                                                                                                                                                                |
| —        | `02-Requirement/Docs-Requirement/Business_Rules.md` (`BR-GH-2026`)                                                                                                                                                                        | Data BR #2, #3, #4, #5, #6, #9, #10; bảng ánh xạ mã BR (mục 3)                                                                                                                                                                                                                                                                                                           |
| —        | `02-Requirement/Docs-Requirement/[G4]Document_SRS ISP392.md`                                                                                                                                                                                | Danh sách màn hình spa (mục màn hình 27, 49–51)                                                                                                                                                                                                                                                                                                                        |
| —        | `02-Requirement/Screen Flow/Screen Flow (1).drawio`                                                                                                                                                                                         | Guest Dashboard → **Spa Booking** → **Time Slot Selection** → **Spa Booking Confirmation** → **My Itinerary**; Staff Login → **Therapist Dashboard** → **Session Details**; Staff Login → **Receptionist Dashboard**                                                                                                         |
| —        | `03-Design/figma-export/11-spa-service.html`, `12-spa-service-details.html`, `21-spa-booking.html`, `22-time-slot-selection.html`, `23-spa-booking-confirmation.html`, `35-therapist-dashboard.html`, `36-session-details.html` | Bố cục màn hình                                                                                                                                                                                                                                                                                                                                                           |
| —        | `02-Requirement/Activity Diagram/AD_Module3/` (AD 3.1–3.7)                                                                                                                                                                                 | BF-16…BF-22                                                                                                                                                                                                                                                                                                                                                                  |
| —        | `02-Requirement/Workflows/WF03_Spa_Therapy_Scheduling.puml`                                                                                                                                                                                 | Luồng nghiệp vụ UC11–UC15                                                                                                                                                                                                                                                                                                                                                 |
| —        | Quyết định giảng viên (D2–D4, D7) và quyết định nhóm Q1–Q32                                                                                                                                                                       | §0.3                                                                                                                                                                                                                                                                                                                                                                         |
| —        | Code `05-Development/TheGrandHeaven-Merged`, commit `2bd0764`                                                                                                                                                                             | Nguồn sự thật cho v3.0 khi tài liệu gốc và code khác nhau                                                                                                                                                                                                                                                                                                             |

> **Mã BR:** tài liệu dùng mã `BR-01…BR-11` **đúng theo UC Spec §10** (`BR-11` Guest Self-Service Limits do Q31 thêm ở v3.6, UC Spec 1.4 và `Business_Rules.md` 1.1). Quy tắc dữ liệu chi tiết ghi "Data BR #n" theo `Business_Rules.md` mục 1. Bảng ánh xạ ở `Business_Rules.md` mục 3 lệch UC Spec ở BR-06 và BR-07 (ánh xạ BR-06 → Data BR #5, BR-07 → Data BR #7 housekeeping); Module 3 theo định nghĩa của **UC Spec** và trích "Data BR #n" khi cần chi tiết. Việc "không đọc hồ sơ chưa đồng ý" và "bỏ bản ghi đã xoá mềm" là hệ quả của **Data BR #2** và **Data BR #4**, **không** gắn nhãn BR-04/BR-05 (BR-04 trong UC Spec là "ô đồng ý không tick sẵn", BR-05 là "quyền xoá dữ liệu").

### 0.3. Quyết định áp dụng

**Quyết định giảng viên** (giữ từ bản 001):

| Mã | Nội dung                                                                                                          |
| --- | ------------------------------------------------------------------------------------------------------------------ |
| D2  | Thành viên trong nhóm gắn tài khoản của mình vào phòng bằng mã đặt phòng (`booking.booking_code`) |
| D3  | Số buổi spa trong gói dùng chung cho cả phòng (tất cả tài khoản đã gắn phòng)                        |
| D4  | Cộng phí vào phòng không cần người đặt phòng duyệt                                                     |
| D7  | Database còn sửa — được sửa thẳng `resort.sql`                                                           |

**Quyết định nhóm ngày 2026-10-11 / 2026-10-12** (chủ Module 3 chốt):

| Mã | Nội dung                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | Ảnh hưởng tới Module 3                                                                                                                                                                                                                                                   |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Q1  | Chốt bảng liên kết thành viên: `room_booking_member`, `booking.booking_code`, `booking.guest_count` có trong `resort.sql`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | DEP-M3-4 đóng; thành viên tự đặt spa được                                                                                                                                                                                                                          |
| Q2  | `03-Design/Database/resort.sql` là schema duy nhất; gặp vấn đề sửa thẳng file này, **không** tạo file migration riêng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | Bỏ M3-MIG-001 và script rollback của 001                                                                                                                                                                                                                                  |
| Q3  | **Chỉ Module 5 tính tiền.** Module 3 chỉ **ghi nhận** phí để Module 5 tính                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         | Module 3 ghi `spa_session` + `folio_line_item`; **không** ghi `payment`, không sửa cột tổng của `folio`                                                                                                                                                  |
| Q4  | **Bỏ thanh toán online** cho spa                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | Bỏ `Pending Payment`, giữ chỗ, callback, `PaymentGatewayClient`. Buổi trả phí: `ROOM` (cộng vào phòng) hoặc `PAY_AT_USE` (trả tại quầy, Module 5 thu)                                                                                                   |
| Q5  | *(sửa ở v3.0 — bản 2.x: chỉ người có tài khoản đã gắn phòng mới đặt được; người không có tài khoản liên hệ lễ tân)* **Một tài khoản đặt và dùng dịch vụ cho cả phòng** (quyết định nhóm 2026-10-31): người đặt phòng hoặc thành viên đã gắn phòng thao tác thay cho mọi người đang ở phòng. Người **dùng liệu trình** có thể là khách chỉ có tên trong bản khai lưu trú (Q19)                                                                                                                                                                                                                                              | Người thao tác luôn là tài khoản đang đăng nhập (`actorAccountId`, ghi `audit_log`); người nhận lưu ở `recipient_guest_profile_id` hoặc `recipient_declaration_id` (L16)                                                                            |
| Q6  | *(sửa 2026-10-14 — bản 2.0: buổi trả phí **chỉ** khi phòng đã hết buổi trong gói)* Buổi trả phí đặt được **bất cứ lúc nào trong kỳ lưu trú**, trừ dịch vụ **còn đặt được trong gói** (thuộc gói, còn quota của dịch vụ và phòng còn buổi) → `M3-018`, gợi ý đặt buổi trong gói                                                                                                                                                                                                                                                                                                                                                             | Áp dụng cho cả khách tự đặt và lễ tân (UC15). Dịch vụ không thuộc gói, hoặc đã hết quota của dịch vụ, hoặc phòng đã hết buổi → đặt trả phí được ngay                                                                                     |
| Q7  | Chỉ đặt spa **sau khi đã check-in**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | `room_booking.status = 'Checked-In'`                                                                                                                                                                                                                                       |
| Q8  | `folio_line_item.charge_type` của spa = `N'Extra Spa Session'` (theo seed `resort.sql`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | Thay `EXTRA_SPA` của bản 001                                                                                                                                                                                                                                             |
| Q9  | Role quản lý trong DB là `Admin` (`RoleName.MANAGER.toDbValue() = "Admin"`); session lưu tên enum (`"THERAPIST"`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | Theo `GRANDHAVEN-M1-IMP-001` L5                                                                                                                                                                                                                                            |
| Q10 | Huỷ / đổi lịch chỉ được khi thời điểm bắt đầu còn **hơn 24 giờ**. Còn đúng 24 giờ hoặc ít hơn là đã chốt                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | `now < start_time − 24h` — **chỉ áp cho khách**. Nhân viên huỷ theo Q27 (lễ tân trước giờ bắt đầu; therapist / Admin đến hết giờ kết thúc)                                                                                                     |
| Q11 | *(sửa ở v3.0 theo quyết định nhóm 2026-10-25 — bản 2.x: mở 08:00, ca 08:00–13:00 / 12:30–17:30 / 17:00–22:00, lưới 30 phút)* Spa mở **09:00–22:00** mỗi ngày; **3 ca**: **09:00–13:30, 13:00–17:30, 17:00–22:00** (gối 30 phút); mỗi therapist 1 ca/ngày, xoay vòng; lưới giờ bước **15 phút**. Dữ liệu ca do `resort.sql` sinh sẵn, chưa có màn hình xếp ca                                                                                                                                                                                                                                                                                       | Một buổi phải **nằm trọn trong một ca** của therapist. Giá trị chạy thật đọc từ `web.xml` (`spa.openTime = 09:00`, `spa.slot.stepMinutes = 15`); thiếu tham số thì code dùng mặc định 08:00 / 22:00 / 30 (test unit dùng mặc định này) |
| Q12 | Therapist nghỉ ít nhất **15 phút** giữa hai buổi liền nhau của chính mình (tham số `spa.therapist.breakMinutes`, `0` = không nghỉ). Việc giao buổi chia đều cho các therapist đang trong ca (ít phiên nhất trong ngày được chọn trước)                                                                                                                                                                                                                                                                                                                                                                                                                                           | `SpaSlotFinder` và kiểm tra dưới khoá (Q-OVL-T) nới phiên đã có thêm khoảng nghỉ ở hai đầu; phòng và người nhận không áp                                                                                                                            |
| Q13 | Khách / lễ tân thấy **trạng thái từng khung giờ** thay vì chỉ thấy giờ trống: số chỗ = min(therapist rảnh, phòng đúng hạng mục còn trống), mỗi phòng 1 chỗ. Còn ≥ 2 chỗ → `AVAILABLE`; 1 chỗ → `LAST_ONE` (nhãn "Còn 1 chỗ"); 0 chỗ → `FULL` (mờ, không chọn được); người nhận đã có buổi chồng lấn → `YOUR_BOOKING`. Khung không có ca nào phủ trọn và khung trước giờ đặt sớm nhất không hiện. Khung không chọn được liền nhau cùng trạng thái gộp thành dải. Ô ngày có chấm mức còn chỗ: `MANY` / `FEW` (dưới 25% khung) / `NONE`. Nhóm Sáng / Chiều / Tối theo ca: < 13:00, 13:00–16:59, ≥ 17:00 | Chỉ để hiển thị — khi đặt vẫn khoá và kiểm tra lại (ADR-M3-001). Khung hết chỗ không lộ therapist nào bận. Lễ tân thấy thêm "Còn N chỗ" và số chuyên viên rảnh / phòng trống                                                                 |

**Quyết định bổ sung 2026-10-25 → 2026-11-03** (chủ Module 3 chốt, trừ khi ghi khác):

| Mã | Nội dung                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | Ảnh hưởng tới Module 3                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Q14 | *(2026-10-25; **sửa 2026-11-15, v3.8 — đặt theo cặp**)* Giữ **phòng trị liệu đôi** `Serenity Suite` (hạng mục `Couples Therapy`, `capacity = 2`) cho liệu trình Couples Massage                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | Phòng nhiều chỗ nhận thêm buổi khi các buổi chồng lấn **cùng dịch vụ, cùng giờ bắt đầu – kết thúc, cùng một `room_booking`** (`RoomSharing`, ADR-M3-008). Đóng GAP-M3-10. **Từ v3.8:** Couples Massage chỉ đặt theo **cặp** — một lần đặt gồm hai người khác nhau đang ở cùng phòng villa, hai therapist khác nhau và một phòng đôi **trống hẳn**; hai dòng `spa_session` nối bằng `couple_group_id` (SYNC `[S23]`); trừ 2 buổi trong gói; giá 90 là giá cả cặp (45 + 45); huỷ / đổi lịch một người là huỷ / đổi cả cặp; thiếu người thứ hai → `M3-026`. Luật ghép `RoomSharing` ở trên chỉ còn áp cho buổi đôi cũ chưa nối cặp (ADR-M3-008, sửa đổi v3.8)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| Q15 | *(2026-10-28)* **Credit theo phạm vi dòng gói**: mỗi dòng `package_spa_inclusion` có `quantity_scope` (`PER_STAY`, `PER_GUEST_STAY`, `PER_GUEST_NIGHT`), `choice_group` (các dòng cùng nhóm là phương án thay thế, dùng chung một hạn mức) và `max_guests`; quyền lợi theo khách theo đêm chỉ áp cho số khách được hưởng theo hạng villa (`spa_villa_guest_allowance`, mặc định 2, Presidential 4). Mỗi buổi trừ 1 credit bất kể thời lượng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | `PackageCredits` (ADR-M3-009). Credit vẫn dùng chung cả phòng (D3)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| Q16 | *(2026-10-28)* Chỉ đặt spa từ **ngày check-in đến ngày trước ngày check-out** (ngày check-out không có đêm); lưu trú 1 đêm chỉ đặt được ngày check-in                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | `ActiveStay.lastSpaDay()`; đặt vào ngày check-out → `M3-002`. Áp cho khách, lễ tân, gợi ý ngày                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| Q17 | *(2026-10-31)* Tài khoản có **từ 2 phòng Checked-In** phải **chọn phòng** trước khi đặt (`/spa/stays`); mỗi thẻ phòng hiện gói, villa, mã booking, kỳ lưu trú, số buổi còn lại của chính phòng đó                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | Tham số `stay` chỉ là **lựa chọn**: Service luôn kiểm tra lại phòng còn Checked-In và tài khoản thuộc phòng (`requireStay`), sai → `M3-002`; chưa chọn → **`M3-019`** và chuyển sang màn chọn. Không lưu lựa chọn trong session                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| Q18 | *(2026-10-31)* **Đặt hộ trong cùng phòng**: tài khoản của phòng đặt được cho bất kỳ ai đang ở phòng; mọi người trong phòng xem / đổi / huỷ được buổi của nhau (vẫn theo Q10); người nhận chưa có hồ sơ sức khoẻ thể chất đã chia sẻ thì chỉ **cảnh báo mềm**, không chặn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | Quỹ buổi trong gói vẫn chung cả phòng; chặn trùng giờ theo **người nhận**; `actorAccountId` ghi ai đặt hộ ai. Cảnh báo chỉ là cờ đếm, không lộ tên bệnh (BR-03)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| Q19 | *(2026-10-31)* **Người dùng liệu trình = người đang ở phòng** theo bản khai lưu trú (`residence_declaration`, Module 2 chặn check-in tới khi khai đủ `guest_count` người): mỗi người đã khai là một lựa chọn; tên trùng một tài khoản của phòng thì dùng tài khoản *(sửa ở v3.6, Q32: chỉ khi tên đó được khai đúng một lần)*; thành viên đã gắn phòng luôn có mặt; **người đặt phòng chỉ có mặt khi có tên trong bản khai**; phòng chưa có bản khai thì dùng các tài khoản của phòng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | `RoomPeople` (dùng chung khách và lễ tân), `PersonNames` (so khớp tên), `RecipientKey` (L16)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Q20 | *(2026-11-01)* Therapist xem **đầy đủ chi tiết của mọi buổi được phân công**, kể cả hồ sơ sức khoẻ thể chất đã chia sẻ, **không chỉ buổi hôm nay** — để chuẩn bị trước                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | Bỏ giới hạn "chỉ hôm nay" của bản 2.x (ADR-M3-003). Vẫn chỉ buổi của chính therapist, chỉ `PHYSICAL_CONDITION` đã đồng ý, có audit `READ`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| Q21 | *(2026-11-01; **sửa ở v3.2 — xem Q28**: bản v3.0 / v3.1 ghi "lễ tân chỉ đặt buổi trả phí")* Trang lễ tân có ô **"Gói lưu trú"** (các kỳ lưu trú Checked-In cùng người đặt) và bảng **"Người đang ở phòng"** (tên, loại khách: Người đặt / Khách đi cùng); lễ tân chọn người nhận trong danh sách này, kể cả khách chỉ có tên. Lễ tân đặt buổi **trả phí** (và, từ v3.2, buổi **trong gói** — Q28)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | `ReceptionSpaServiceImpl` dùng `RoomPeople`; người nhận ngoài danh sách → `M3-014`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| Q22 | *(2026-10-31, chủ Module 1 thêm; ghi nhận ở v3.0; **sửa ở v3.2 — xem Q29 và Q26**)* **Admin giám sát workspace Therapist** từ trang Staff Management (iframe, `?embed=admin`): xem lịch mọi therapist theo ngày, mở chi tiết buổi (gồm hồ sơ thể chất **đã chia sẻ** và ghi chú của khách), đánh dấu `Completed` / `No-Show`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | **Ngoại lệ của BR-03 dành cho Admin**, có audit `READ` (`AdminSpaSessionAccessed`) và `UPDATE`. Danh sách theo ngày của Admin không đọc `spa_session.notes`. *(Bản v3.0 / v3.1: không có `embed=admin` thì Admin vẫn bị `M3-004` ở `/spa/therapist/*`. Từ v3.2 Admin vào theo vai trò — Q29; Admin đóng buổi chỉ từ giờ kết thúc — Q26)*                                                                                                                                                                                                                                                                                                                                |
| Q23 | *(2026-11-01, Module 5 thêm; ghi nhận ở v3.0)* **Chế độ demo** `GH_SPA_DEMO_MODE` (hoặc `-Dgh.spa.demoMode=true`), **mặc định tắt**: khi bật, được ghi `Completed` / `No-Show` cho buổi **trong ngày hôm nay** trước giờ bắt đầu, để trình diễn. *(v3.2)* Chế độ này cũng nới điều kiện đóng buổi của **lễ tân / Admin** (từ giờ kết thúc — Q26) xuống cùng ngày, trước giờ kết thúc. *(v3.4, Q30)* Với `Completed` của therapist, chế độ này cũng bỏ qua quy tắc "quá 50% thời lượng" trong cùng ngày                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | `SpaDemoConfig.canRecordOutcome()` (therapist), `SpaDemoConfig.canStaffClose()` (lễ tân / Admin). Không bật trên môi trường thật                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| Q24 | *(2026-11-01)* Hạ tầng riêng của Module 3 là **kiến trúc chính thức**: `SpaAccessFilter` (phân quyền + CSRF cho `/spa/*`), `SpaCsrf`, `SpaLocaleFilter` / `SpaI18n` (song ngữ riêng, mặc định tiếng Việt, khoá `spaLang`), `SpaCrypto`, DAO bản riêng trong `spa/support/dao`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   | ADR-M3-010. Không gộp sang hạ tầng Module 1 trong phạm vi v3.0                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| Q25 | *(2026-11-02; sửa 2026-11-07; **bỏ bước chọn người đặt 2026-11-13, v3.7**)* **Người đặt lịch** của mỗi buổi spa vẫn được ghi lại và hiển thị để minh bạch khi đặt hộ / đặt nhầm, nhưng **khách không còn chọn người đặt**: người đặt mặc định là **chính khách đang đăng nhập nếu họ đang ở phòng / gói đó**; nếu không (người đặt phòng không ở lại) thì không gắn người nào và chỉ ghi tài khoản đã bấm đặt. Lý do: tên người đặt chỉ là lựa chọn tự khai, không xác minh được người thật đang cầm máy; thứ xác thực được là tài khoản đăng nhập. Người ở phòng / gói khác — kể cả cùng một tài khoản — không thể là người đặt (bản v3.3 từng cho chọn người đi cùng ở phòng / gói khác). *(Bản v3.1–v3.2: chọn trong người ở chính phòng; v3.3: thêm người ở phòng / gói khác.)* Việc đặt hộ vẫn đi qua "Ai sẽ dùng liệu trình này?" (Q18, Q19): người dùng liệu trình phải ở đúng phòng (`M3-014`). Lễ tân đặt ở màn lễ tân → người đặt là "Lễ tân <tên>". Mọi trang có chi tiết buổi (lịch trình, therapist, lễ tân, xác nhận) hiện dòng "Người đặt" | Giao diện không gửi `bookedBy`; Servlet truyền `null`. `SpaSessionServiceImpl.bookedByOf()`: không chọn → chính khách đang đăng nhập nếu họ ở phòng; người đặt phòng không ở lại → không gắn người nào. Nếu một yêu cầu tự tạo vẫn gửi khoá người đặt thì Service chỉ nhận người thuộc `RoomPeople` của phòng đang chọn, ngoài ra `M3-020` (kiểm tra phía server, không tin form). Luôn lưu thêm tài khoản thực sự bấm đặt (`booked_by_account_id`); người đặt khác chủ tài khoản → hiện "… (qua tài khoản …)". Đổi lịch không đổi người đặt. Chỉ tên và vai trò — không có dữ liệu sức khoẻ (BR-03) |
| Q26 | *(2026-11-02 → 2026-11-03, **gói A**)* **Đóng buổi thủ công, không có tự đóng.** Therapist đóng `Completed` / `No-Show` từ **giờ bắt đầu** *(v3.4, Q30: riêng `Completed` phải đợi **quá 50% thời lượng**)*; lễ tân và Admin đóng từ **giờ kết thúc** (đề phòng therapist vắng hoặc quên). Buổi quá giờ kết thúc mà chưa ai đóng **vẫn là `Scheduled`**, vẫn chặn check-out (BR-02) và được nhắc: danh sách "quá giờ chưa đóng" ở trang lễ tân, huy hiệu trên lịch therapist, cảnh báo ở màn Admin. Mỗi buổi đã đóng ghi **người đóng** (`THERAPIST` / `RECEPTION` / `ADMIN`) và giờ đóng, hiển thị dòng "Đóng bởi". **Admin hiệu chỉnh** buổi đã đóng: `Completed` ↔ `No-Show`, hoặc → `Cancelled` (hoàn credit / dòng phí âm); lý do bắt buộc, ≤ 500 ký tự, có audit. Tính năng **tự đóng** buổi (từng có ở nhánh làm việc) **đã bỏ ngày 2026-11-03 và không thêm lại**                                                                                                                                                                                                                                                       | `SpaDemoConfig.canRecordOutcome` (therapist) / `.canStaffClose` (lễ tân, Admin → `M3-021` khi chưa tới giờ kết thúc); `SpaSessionStatus.canCorrectTo`; `ReceptionSpaServiceImpl.closeSession`, `.findOverdueSessions`; `TherapistSessionServiceImpl.markSessionStatusForAdmin`, `.correctOutcomeForAdmin`; cột `outcome_*` (§5.2)                                                                                                                                                                                                                                                                                                                                                                 |
| Q27 | *(2026-11-02 → 2026-11-03, **gói B**)* **Huỷ buổi và đổi người thực hiện.** (a) Khách: như Q10 (> 24 giờ). (b) Lễ tân: trước giờ bắt đầu, lý do bắt buộc (L21), nay kèm **mã lý do**. (c) **Therapist** huỷ buổi **của chính mình** đến hết giờ kết thúc (kể cả khi buổi đang diễn ra, ví dụ phát hiện chống chỉ định khi gặp khách): mã lý do chọn từ danh sách cố định `THERAPIST_UNAVAILABLE` / `UNSAFE_TO_PERFORM` / `OPERATIONAL_ISSUE` / `OTHER`, ghi chú riêng tuỳ chọn (mã hoá `SpaCrypto`, chỉ therapist / Admin xem). (d) **Admin** huỷ đến hết giờ kết thúc, bắt buộc mã lý do và câu lý do tự nhập; sau giờ kết thúc phải dùng hiệu chỉnh (Q26). Huỷ luôn hoàn đủ: buổi trong gói trả lại hạn mức, buổi trả phí ghi dòng phí âm. (e) **Lễ tân / Admin đổi therapist** của buổi sắp tới, giữ nguyên giờ và phòng, không áp 24 giờ. (f) Lịch trình của khách hiện buổi **do spa huỷ** với **nhãn trung tính** (không lộ lý do, có thể liên quan sức khoẻ); buổi khách tự huỷ vẫn ẩn. (g) Staff Management cảnh báo khi khoá therapist còn buổi sắp tới; **không** tự huỷ hay giao lại                      | `SpaBookingEngine.cancel` (`requireNotEnded` → `M3-022`), `.reassignTherapist`, `.cancelClosedSession`; `TherapistSessionServiceImpl.cancelByTherapist`, `.cancelForAdmin`; `ReceptionSpaServiceImpl.cancelSession`, `.reassignTherapist`; `SpaCancelInfo`; `StaffManagementServlet` (`confirmSpa=1`); cột `cancelled_*`, `cancel_*` (§5.2)                                                                                                                                                                                                                                                                                                                                                    |
| Q28 | *(2026-11-03, **gói C**)* Lễ tân đặt được cả buổi **trong gói** (`mode=INCLUDED`) cho người đang ở phòng, ngoài buổi trả phí của Q21. Trừ hạn mức của phòng, **không** ghi dòng phí; hạn mức kiểm lại dưới khoá (hết → `M3-005` / `M3-006`, **không tự chuyển sang tính phí**); người đặt hiển thị "Lễ tân <tên>" (Q25). Buổi trả phí giữ nguyên Q6 (`M3-018`); `findExtraSlots` không còn ném `M3-018` vì khung giờ không phụ thuộc loại buổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | `ExtraSpaBookingRequest.mode` / `isIncluded()`, `ReceptionSpaServiceImpl.bookExtraSession`, `.findExtraSlots`, `ReceptionSpaServlet` (tham số `mode`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| Q29 | *(2026-11-03, chủ Module 3 chốt; **sửa Q22**)* **Admin vào theo vai trò**, không còn phụ thuộc cờ `embed=admin`: `SpaAccessFilter` cho `MANAGER` vào `/spa/therapist/*` và `/spa/reception/*`; Servlet chọn nhánh Admin bằng `user.isManager()`. `embed=admin` chỉ còn quyết định **khung nhúng** (`X-Frame-Options: SAMEORIGIN` + CSP `frame-ancestors 'self'`) và đường chuyển hướng. Các hàm `*ForAdmin`, hiệu chỉnh kết quả và huỷ của Admin gọi `SpaSessionDao.requireAdminAccess` (SQL: tài khoản đang hoạt động có role Admin) **trong cùng transaction**, sai → `M3-004`. Cờ `byAdmin` ở màn lễ tân lấy từ vai trò trong session, **chưa kiểm lại bằng SQL** (GAP-M3-17)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | `SpaAccessFilter`, `SpaServletSupport.user(req).isManager()`, `SpaSessionDao.requireAdminAccess`, `SpaAccessFilterTest`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| Q30 | *(2026-11-08, chủ Module 3 chốt; **bổ sung Q26**)* **Therapist chỉ ghi `Completed` khi buổi đã diễn ra quá 50% thời lượng**: `now − start_time > (end_time − start_time) / 2` (nghiêm ngặt — đúng 50% chưa đủ; buổi 60 phút bắt đầu 10:00 thì từ sau 10:30:00). Trước giờ bắt đầu vẫn `M3-009`; từ giờ bắt đầu tới hết mốc 50% → `M3-023` (409). **`No-Show` không bị giới hạn này** (khách vắng mặt phải ghi được từ giờ bắt đầu). Lễ tân / Admin vẫn đóng từ giờ kết thúc (Q26, `M3-021`) nên không đổi. Chế độ demo (Q23) vẫn bỏ qua quy tắc trong cùng ngày; audit `demoEarlyOutcome` của `Completed` = `true` khi chưa quá 50%. Giao diện: nút "Hoàn thành" ẩn tới mốc 50%, thay bằng dòng gợi ý "Có thể bấm Hoàn thành sau HH:mm"; nút "Khách không đến" bật từ giờ bắt đầu như cũ                                                                                                                                                                                                                                                                                                                                                                                                            | `SpaDemoConfig.isHalfElapsed()`, `.canComplete()`, `.completeAfter()`; `TherapistSessionServiceImpl.markSessionStatus`; `SpaMapper.toTherapist` → `TherapistSessionResponse.canComplete`; `session-detail.jsp`; `M3-023`; test `SpaDemoConfigTest`, `TherapistSessionServiceImplTest`                                                                                                                                                                                                                                                                                                                                                                                                                    |
| Q31 | *(2026-11-10, chủ Module 3 chốt; **bổ sung Q10**, giảm LH-1 ở §4.5)* **Giới hạn cho khách tự đặt / tự huỷ**, chỉ áp cho nhánh khách (`GUEST`); lễ tân, therapist và Admin **không** bị giới hạn. **(a) Đặt:** mỗi người nhận (tài khoản hoặc khách chỉ có tên — `RecipientKey`) được tự đặt tối đa `spa.guest.maxSessionsPerDay` (mặc định **3**; `0` = tắt) buổi có `session_status <> Cancelled` trong một `session_date`, tính cả buổi trong gói và buổi trả phí; áp cho đặt mới và đổi lịch (loại chính buổi đang đổi). Kiểm tra chạy **dưới khoá** `room_booking` → `guest_profile` (sau `lockAndValidate`), cùng transaction với `INSERT` / `UPDATE` → `M3-024` (409). **(b) Huỷ:** mỗi phòng được tự huỷ tối đa `max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay × guest_count)` lần mỗi ngày — mặc định `max(2, 1 × số người)` (`spa.guest.maxCancelsPerPersonPerDay = 0` = tắt). Đếm dòng `spa_session` có `cancelled_by_role = 'GUEST'` và `cancelled_at ∈ [00:00 hôm nay, 00:00 ngày mai)` của phòng đó (tính lại từ 00:00, theo ngày huỷ chứ không theo ngày hẹn); đổi lịch không phải huỷ nên không tính; huỷ của lễ tân / therapist / Admin không tính → `M3-025` (409). **(c) Giao diện:** hộp xác nhận trước khi đặt ("mỗi khách chỉ được tự đặt tối đa 3 buổi / 1 ngày, hiện còn X lần") và trước khi huỷ ("mỗi phòng chỉ được tự huỷ tối đa 1 × số người trong phòng, tối thiểu 2; cần đổi giờ thì dùng Đổi giờ; hiện còn X lần huỷ"), dùng `data-confirm` + `window.confirm` sẵn có. Hết lượt đặt → trang chọn giờ ẩn nút xác nhận kèm cảnh báo; hết lượt huỷ → lịch trình hiện dòng giải thích thay nút Huỷ, nút Đổi giờ giữ nguyên. Số "còn X lần" chỉ để hiển thị (đọc không khoá); quyết định thật luôn nằm ở lần kiểm tra dưới khoá. | `SpaSchedulingPolicy` (`maxSessionsPerDay()`, `maxCancelsPerPersonPerDay()`, `minCancelsPerRoomPerDay()`, `guestCancelQuota()`); `SpaBookingEngine.requireGuestDailySessionLimit()` / `.requireGuestCancelQuota()`; `SpaSessionDao.countRecipientSessionsOnDate()` / `.countGuestCancelsBetween()`; `SpaSessionService.guestSessionsLeftOnDate()` / `.guestCancelsLeftToday()`; `ScheduleSpaSessionServlet`, `ItineraryServlet`; `spa-time-slot.jsp`, `itinerary.jsp`; `M3-024`, `M3-025`; `web.xml` (`spa.guest.*`); test `SpaGuestLimitsTest` |
| Q32 | *(2026-11-10, chủ Module 3 chốt; **bổ sung Q19**, sửa lỗi gộp tên — mức 1)* **Chỉ ghép tên khai với tài khoản khi tên đó được khai đúng một lần.** Trước đây bản khai có hai người cùng tên với người đặt (hai người khác nhau, giấy tờ khác nhau) thì cả hai bị gộp vào tài khoản người đặt: hồ sơ sức khoẻ và buổi spa của hai người dồn vào một người. Nay `RoomPeople.of()` đếm số người khai mỗi tên (sau `PersonNames.key`): **đúng một** → ghép với tài khoản trùng tên như cũ; **từ hai trở lên** → không ghép ai, mọi người hiện riêng theo bản khai (`RecipientKey` âm) và **người đặt trùng tên đó không được coi là đang ở phòng** (giống người đặt không có trong bản khai, ADR-M3-007). Không đổi: người đặt khai đúng một lần dùng tài khoản; thành viên đã gắn phòng luôn có mặt (tên của họ khai hai lần thì hai dòng khai vẫn hiện riêng); phòng chưa có bản khai dùng các tài khoản của phòng. **Chưa làm (mức đầy đủ):** cột liên kết người đặt tường minh trên `residence_declaration` (thuộc Module 2) — khi đó người đặt trùng tên vẫn ở phòng được; hai khách trùng tên vẫn trông giống nhau trong danh sách chọn (chỉ khác thứ tự) | `RoomPeople.of()`, `RoomPeople.declaredOnce()`; `PersonNames.key()`; test `RoomPeopleTest` |

### 0.4. Logic Issues Resolved

> Bắt buộc đọc trước khi code. Test encode **hành vi đã sửa** ở cột cuối, không phải câu chữ gốc.

| #   | Đặc tả gốc (thiếu / mâu thuẫn)                                                                                                                                                                                    | Thực tế schema / quyết định                                                                                                             | Hành vi áp dụng trong Module 3                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| L1  | UC12 bước 2: "therapists **qualified** for the treatment type"                                                                                                                                                   | Không có bảng chứng chỉ therapist ↔ `spa_service`                                                                                    | Therapist hợp lệ = `account.account_type = 'Staff'` AND `is_active = 1` AND có role `Spa Therapist`. Mọi therapist hợp lệ làm được mọi dịch vụ. **GAP-M3-01**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| L2  | UC12 bước 4: "treatment rooms **suitable** for the treatment type"                                                                                                                                               | `treatment_room.room_type`, `spa_service.category` là văn bản tự do                                                                  | Phòng phù hợp khi `UPPER(room_type) = UPPER(category)` và `status <> 'Maintenance'` (ADR-M3-004). Seed: 4 hạng mục `Massage Therapy`, `Body Treatment`, `Facial Care`, `Couples Therapy`; mỗi hạng mục đang bán đều có phòng cùng `room_type`. *(v3.0: `resort.sql` không còn kiểm tra 51010 cho việc này — mã 51010 nay dùng cho kho villa; kiểm tra bằng §14.1 Q-V6)*                                                                                                                                                                                                                                                                                                                      |
| L3  | AF11-2 "Guest **cancels old → books new**"; AD 3.3 "Cancel Old Session and Release Resources"                                                                                                                     | `spa_session` có trạng thái `Cancelled`                                                                                               | Đổi lịch = **UPDATE** chính dòng `spa_session` (giữ `session_id`, giữ dòng phí nếu có), vì kết quả với khách giống hệt và không phải viết lại dòng phí. Huỷ hẳn = chuyển `Cancelled`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| L4  | UC14 bước 4: "System releases the treatment room and therapist slot"                                                                                                                                                   | Bận / rảnh tính theo **khung giờ**                                                                                                 | Chỉ phiên `Scheduled` mới chặn khung giờ. Chuyển sang `Completed`/`No-Show`/`Cancelled` là tự giải phóng. Module 3 **không ghi** `treatment_room.status`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| L5  | `retreat_package.included_spa_sessions` và `package_spa_inclusion.quantity` cùng mô tả số buổi                                                                                                                 | Có thể lệch nhau; số buổi của gói còn phụ thuộc số khách, số đêm, hạng villa                                                 | *(sửa ở v3.0)* Hạn mức tính từ các dòng `package_spa_inclusion` theo Q15 (`PackageCredits`, ADR-M3-009); `included_spa_sessions` chỉ dùng khi gói **không có** dòng spa nào. Buổi trong gói đặt được khi phòng còn hạn mức tổng **và** dịch vụ đó còn hạn mức riêng                                                                                                                                                                                                                                                                                                                                                                                                               |
| L6  | UC14 postcondition: No-Show "may not be refunded (per policy)"                                                                                                                                                           | Không có chính sách cụ thể                                                                                                             | Buổi `No-Show` **vẫn tính** là đã dùng (WF03 bước 29a). Buổi trả phí bị No-Show vẫn giữ dòng phí                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| L7  | WF03 bước 39: `Charge_Category = "EXTRA_SPA"`, `Is_Package_Included = false`                                                                                                                                       | Cột thật: `folio_line_item.charge_type`, `spa_session.is_extra`                                                                        | `charge_type = N'Extra Spa Session'` (Q8), `source_module = 'M3'`, `spa_session.is_extra = 1`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| L8  | Coding-Convention (code mẫu) ghi phí folio cho **mọi** buổi spa                                                                                                                                                | UC15 + BR-07: chỉ buổi **ngoài gói** mới tính phí                                                                               | Chỉ `is_extra = 1` mới sinh `folio_line_item`. Buổi trong gói không sinh dòng phí                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| L9  | Một số bản nháp cập nhật `folio.total_extra_spa`                                                                                                                                                                 | BR-07: Module 5 tổng hợp hoá đơn **động** theo `room_booking_id`; Q3                                                          | Module 3 **chỉ INSERT** `folio_line_item`, không sửa cột tổng của `folio`, không ghi `payment`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| L10 | UC11 extend "Sync Schedule to Guest Calendar", "Send Therapy Reminder 1h" (SYS-02); AD 3.6 "Notify Guest"                                                                                                                | Chưa cấu hình Google Calendar / email nhắc                                                                                               | Các nhánh này **tuỳ chọn** theo UC → **hoãn sang v1.1** (**GAP-M3-04**)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| L11 | Figma 36 Session Details có ô "Therapist notes"; SRS màn hình 51 "log completion notes"                                                                                                                              | UC13/UC14 không có bước therapist ghi chú; schema không có cột                                                                       | `spa_session.notes` = ghi chú của **khách** khi đặt (Figma 21 "Anything we should know"), **mã hoá**. Therapist chỉ có 2 nút Completed / No-Show. Ghi chú sau buổi: **GAP-M3-08**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| L12 | Screen Flow không có màn hình cho UC15 và cho lễ tân huỷ buổi                                                                                                                                                   | —                                                                                                                                           | Bổ sung `views/spa/reception-spa.jsp` từ **Receptionist Dashboard** (tìm phòng → đặt buổi trả phí / huỷ buổi). Cần cập nhật Screen Flow — **GAP-M3-05**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| L13 | ADR-001 ghi `DBContext`; repo còn `dal/DBContext.java` (`databaseName=Resort`)                                                                                                                                    | Coding-Convention dùng `com.grandhaven.util.DbContext`; DB tên `TheGrandHaven`                                                         | Module 3 gọi `com.grandhaven.util.DbContext`, không dùng `dal`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| L14 | Code mẫu AuthFilter dùng `THERAPIST`, `RECEPTIONIST`, `MANAGER`                                                                                                                                                  | Seed `role`: `Admin`, `Guest`, `Spa Therapist`, `Receptionist`, `Chef`, `Housekeeper` (+ `Staff`, `Manager` của Module 1) | Dùng `RoleName` của Module 1: `THERAPIST → "Spa Therapist"`, `RECEPTIONIST → "Receptionist"`, `MANAGER → "Admin"` (Q9). Session attribute `role` = tên enum                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| L15 | UC11 precondition "Unused spa session credits remain"; EF11-2 "Contact reception for extra bookings"                                                                                                                     | AD 3.1: hết buổi trong gói → đề xuất buổi trả phí; Q6 (sửa 2026-10-14)                                                            | Trang đặt lịch luôn có hai nhóm: "Liệu trình trong gói" (dịch vụ còn quota, miễn phí) và "Buổi trả phí" (mọi dịch vụ đang bán, kèm giá). Dịch vụ còn đặt được trong gói hiện ở nhóm trả phí kèm nhắc "còn buổi miễn phí trong gói" và không cho đặt trả phí (`M3-018`). Khi phòng hết buổi trong gói, mọi dịch vụ đặt trả phí được (đúng AD 3.1). Luồng này là **mở rộng của UC11** (vấn đề phát sinh), **không** cấp mã UC riêng; tài liệu gọi là "UC11 – mở rộng: Đặt buổi trả phí"                                                                                                                                         |
| L16 | UC11 "**their** included sessions", UC13 "health notes of **assigned guests**" — ngầm hiểu 1 tài khoản = 1 người                                                                                      | D2/D3, Q5, Q18, Q19: nhiều người cùng ở một `room_booking`, có người không có tài khoản                                       | *(sửa ở v3.0)* Người được trị liệu lưu ở **đúng một trong hai** cột: `recipient_guest_profile_id` (tài khoản) hoặc `recipient_declaration_id` (khách chỉ có tên trong `residence_declaration`) — `CK_spa_session_one_recipient` cấm cả hai cùng có giá trị, Service bảo đảm luôn có một. Trong code là **một khoá số nguyên** `RecipientKey`: dương = `guest_profile_id`, âm = `−declaration_id`; chỉ DAO tách khoá thành hai cột. Danh sách người dùng được liệu trình do `RoomPeople` dựng (Q19), dùng chung cho khách và lễ tân. Hồ sơ sức khoẻ, kiểm tra trùng lịch của khách, lịch trình đều theo **người nhận** |
| L17 | D-PAY (bản 001): buổi trả phí được **trả ngay online**                                                                                                                                                     | Q4 bỏ thanh toán online                                                                                                                    | Không có trạng thái giữ chỗ. `PAY_AT_USE` = khách trả tại quầy khi dùng dịch vụ; Module 3 vẫn ghi `folio_line_item` để Module 5 biết khoản phí, Module 5 thu tiền và ghi `payment (Point of Use)`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| L18 | Bản 001 ghi `payment` loại `Point of Use`                                                                                                                                                                          | Q3: Module 3 không ghi `payment`                                                                                                          | Bỏ hoàn toàn `PaymentDao`, `PaymentMethod` khỏi Module 3                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| L19 | D3: "số buổi trong gói dùng chung cả phòng"                                                                                                                                                                        | Một `booking` có thể có nhiều `room_booking`                                                                                        | Hạn mức tính **theo `room_booking`** (mỗi villa tính riêng theo Q15). Tài khoản có nhiều phòng chọn phòng trước khi đặt (Q17). **GAP-M3-06** nếu GV muốn dùng chung theo cả booking                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| L20 | AuthFilter mẫu có `{"/spa/", "GUEST,MANAGER"}`, chưa có rule cho lễ tân                                                                                                                                          | `AuthFilter` của Module 1 trong `web.xml` **không** phủ `/spa/*`                                                              | *(sửa ở v3.0)* `SpaAccessFilter` (`@WebFilter("/spa/*")`, ADR-M3-010) so khớp tiền tố, cụ thể trước chung sau: `/spa/therapist` → `THERAPIST` (thêm `MANAGER` khi có `embed=admin` — Q22); `/spa/reception` → `RECEPTIONIST`, `MANAGER`; còn lại → `GUEST`, `MANAGER`. Trang giới thiệu `/spa` công khai. Mọi `POST` phải có token CSRF (`SpaCsrf`)                                                                                                                                                                                                                                                                                                                                  |
| L21 | Bản 001: khách không tự huỷ được buổi trả phí, nhưng **không có** chức năng huỷ cho lễ tân → buổi kẹt ở `Scheduled`, chặn check-out (BR-02)                                              | —                                                                                                                                           | (a) Khách tự huỷ **mọi** buổi của mình khi còn hơn 24h (Q10); buổi trả phí thì ghi thêm **dòng phí âm** triệt tiêu dòng cũ. (b) Lễ tân huỷ được buổi `Scheduled` chưa bắt đầu, bắt buộc nhập lý do (khách nhờ, therapist nghỉ, phòng hỏng)                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| L22 | Bản 001: đổi lịch dùng chung `findSlots` có kiểm tra còn quota → khách đã dùng hết quota không tìm được giờ mới cho chính buổi của mình; chính buổi đang đổi chặn các giờ chồng lấn | —                                                                                                                                           | `SlotQuery.excludeSessionId`: khi đổi lịch, bỏ qua kiểm tra quota và loại chính buổi đó khỏi kiểm tra chồng lấn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| L23 | Ca làm (`therapist_schedule`) không module nào ghi                                                                                                                                                                  | Q11                                                                                                                                          | `resort.sql` sinh 3 ca/ngày (09:00–13:30, 13:00–17:30, 17:00–22:00), mỗi therapist 1 ca, xoay vòng. Module 3 chỉ đọc. Buổi phải nằm trọn trong một ca (`ca.start ≤ start_time` và `end_time ≤ ca.end`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| L24 | `spa_session.notes` của seed cũ là văn bản thường; Module 1 cho `notes_encrypted = ''` khi không có ghi chú                                                                                                | *(v3.0)* `resort.sql` **không seed** booking hay `spa_session` (kiểm tra 51003)                                                | Khi đọc: `NULL` hoặc `''` → không có ghi chú (không gọi `decrypt`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| L25 | Credit tính theo **đêm** nhưng bản 2.x cho đặt cả ngày check-out (khách đã rời villa)                                                                                                                 | Q16                                                                                                                                          | `ActiveStay.lastSpaDay()` = ngày trước ngày check-out, không sớm hơn ngày check-in; thanh chọn ngày, gợi ý ngày, ô ngày của lễ tân và kiểm tra dưới khoá đều dùng giá trị này. Dòng "Lưu trú dd/MM – dd/MM" vẫn hiện đủ                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| L26 | Bản khai lưu trú và tài khoản có thể ghi tên khác nhau (danh xưng, dấu, thứ tự họ tên)                                                                                                                   | Q19                                                                                                                                          | So khớp bằng `PersonNames` (bỏ danh xưng, bỏ dấu, không phân biệt thứ tự từ). Khớp → dùng tài khoản; không khớp → người đặt không có trong danh sách người ở phòng (lễ tân sửa tên khai cho khớp). Hai khách khác nhau trùng tên hiện thành hai lựa chọn giống nhau — **GAP-M3-15**. *(v3.6, Q32)* Từ hai người khai cùng tên trở lên thì không ghép ai với tài khoản: mỗi người hiện riêng theo bản khai, người đặt trùng tên đó không được coi là đang ở phòng                                                                                                                                                                                                                                                                                                                                                                                                 |
| L27 | Gói CR-14 ghi "mỗi người lớn đăng ký"                                                                                                                                                                            | `booking.guest_count` có thể gồm trẻ em                                                                                                | Hệ thống nhân theo `guest_count` (giới hạn bởi `max_guests` / số khách được hưởng). Chưa lọc theo tuổi — **GAP-M3-14**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| L28 | `RoomBookingDao.findActiveStayForGuest()` chỉ trả **một** phòng (`TOP 1`)                                                                                                                                  | Một tài khoản có thể có nhiều phòng Checked-In cùng lúc                                                                            | `findActiveStaysForGuest()` trả mọi phòng; khách chọn phòng theo Q17. Đổi lịch / huỷ lấy phòng **từ chính buổi** (`spa_session.room_booking_id`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| L29 | Buổi qua giờ kết thúc mà therapist quên hoặc vắng không đóng → buổi kẹt `Scheduled`, chặn check-out (BR-02)                                                                                             | Q26                                                                                                                                          | **Không tự đóng** (đã bỏ 2026-11-03). Lễ tân / Admin đóng từ giờ kết thúc; trang lễ tân có danh sách "quá giờ chưa đóng" (`findOverdueSessions`), lịch therapist có huy hiệu, Admin có cảnh báo. Buổi đã đóng ghi người đóng để biết ai chịu trách nhiệm                                                                                                                                                                                                                                                                                                                                                                                                                             |
| L30 | Đóng nhầm `Completed` / `No-Show` (ví dụ khách không đến nhưng bị ghi hoàn tất)                                                                                                                         | Q26                                                                                                                                          | Admin hiệu chỉnh buổi đã đóng, **bắt buộc lý do**, có audit `AdminSpaOutcomeCorrected`; `Completed` ↔ `No-Show` giữ nguyên phí / credit, → `Cancelled` hoàn credit hoặc ghi dòng phí âm (cần folio còn mở — `M3-011`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| L31 | Therapist phát hiện chống chỉ định hoặc không thể thực hiện **sau khi buổi đã bắt đầu** nhưng không có cách huỷ                                                                              | Q27                                                                                                                                          | Therapist huỷ buổi của mình đến hết giờ kết thúc, mã lý do cố định + ghi chú riêng mã hoá; khách chỉ thấy nhãn trung tính, không thấy lý do                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| L32 | Cần đổi therapist mà không muốn khách mất giờ / phòng đã chọn                                                                                                                                               | Q27                                                                                                                                          | Lễ tân / Admin đổi therapist trước giờ bắt đầu, giữ nguyên giờ và phòng; therapist mới phải trong ca, rảnh (kể cả khoảng nghỉ Q12), kiểm lại dưới khoá                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |

### 0.5. Khác biệt giữa các bản

#### 0.5.1. Bản 001 → bản 002

| Hạng mục                   | Bản 001                                                                      | Bản 002                                                                                                                                                                               |
| ---------------------------- | ----------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Thanh toán buổi trả phí  | Cộng vào phòng / trả ngay online (SYS-01) / thu tại quầy                | Cộng vào phòng (`ROOM`) hoặc trả tại quầy (`PAY_AT_USE`, Module 5 thu)                                                                                                      |
| Bảng Module 3 ghi           | `spa_session`, `folio_line_item`, `payment`, `audit_log`              | `spa_session`, `folio_line_item`, `audit_log`                                                                                                                                    |
| Trạng thái `spa_session` | `Scheduled`, `Pending Payment`, `Completed`, `No-Show`, `Cancelled` | `Scheduled`, `Completed`, `No-Show`, `Cancelled`                                                                                                                               |
| Điều kiện buổi trả phí | Khi tổng credit = 0 (khách); lễ tân lúc nào cũng được               | Bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói — cả khách và lễ tân (Q6, sửa 2026-10-14; bản 2.0: chỉ khi phòng hết buổi trong gói) |
| Huỷ                         | Khách chỉ huỷ buổi trong gói, khi còn ≥ 24h                            | Khách huỷ mọi buổi khi còn **> 24h**; lễ tân huỷ được, kèm lý do                                                                                                    |
| Ca làm                      | Đọc `therapist_schedule`, không ai ghi                                   | 3 ca/ngày sinh sẵn trong `resort.sql`; buổi nằm trọn trong ca                                                                                                                   |
| Database                     | Đề xuất M3-MIG-001 + rollback                                              | Đã có trong `resort.sql`; không có migration                                                                                                                                    |
| `charge_type`              | `EXTRA_SPA`                                                                 | `Extra Spa Session`                                                                                                                                                                  |
| Role quản lý               | `Manager`                                                                   | `Admin`                                                                                                                                                                              |
| Mã BR                       | BR-04/BR-05 dùng cho đọc có đồng ý / xoá mềm                         | Data BR #2 / Data BR #4                                                                                                                                                                |

#### 0.5.2. Bản 002 → bản 003 (theo code commit `2bd0764`)

| Hạng mục                  | Bản 002 (v2.2)                                                                       | Bản 003 (v3.0)                                                                                                                                      |
| --------------------------- | ------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Người nhận buổi         | Chỉ tài khoản đã gắn phòng; khách tự đặt thì người nhận = chính mình | Bất kỳ ai đang ở phòng theo bản khai lưu trú, kể cả khách chỉ có tên; đặt hộ trong cùng phòng (Q5, Q18, Q19)                      |
| Hạn mức buổi trong gói  | `included_spa_sessions` − đã dùng; `quantity` − đã dùng theo dịch vụ    | Theo `quantity_scope`, `choice_group`, `max_guests`, số khách được hưởng theo villa (Q15)                                               |
| Ngày đặt được         | `[check_in_date, check_out_date]`                                                   | `[check_in_date, ngày trước check_out_date]` (Q16)                                                                                              |
| Nhiều phòng Checked-In    | Lấy một phòng (`TOP 1`)                                                          | Chọn phòng ở `/spa/stays`, mã lỗi `M3-019` (Q17)                                                                                            |
| Giờ mở cửa / lưới / ca | 08:00, bước 30, ca 08:00–13:00 / 12:30–17:30 / 17:00–22:00                       | 09:00, bước 15, ca 09:00–13:30 / 13:00–17:30 / 17:00–22:00 (Q11)                                                                                |
| Phòng trị liệu           | 6 phòng, mọi phòng 1 chỗ; phòng đôi là GAP-M3-10                              | 11 phòng (4 hạng mục), có phòng đôi `Serenity Suite` (Q14)                                                                                  |
| Therapist xem chi tiết     | Chỉ phiên hôm nay                                                                  | Mọi buổi được phân công (Q20)                                                                                                                 |
| Admin                       | Không vào khu therapist                                                             | Giám sát workspace Therapist qua `embed=admin`, có audit (Q22)                                                                                  |
| Lễ tân                    | Chọn người nhận trong tài khoản đã gắn phòng                                | Chọn gói lưu trú + người ở phòng, kể cả khách chỉ có tên (Q21)                                                                         |
| Hạ tầng                   | Dùng `AuthFilter`, `CsrfFilter`, `EncryptionUtil`, DAO của Module 1/2/5       | `SpaAccessFilter`, `SpaCsrf`, `SpaCrypto`, `SpaLocaleFilter`, DAO riêng của Module 3 (Q24)                                                 |
| Dữ liệu mẫu              | Booking mẫu Jane/Alex, 3 buổi spa mẫu, 12 therapist                                | Không seed booking; 24 therapist, 11 dịch vụ, 18 gói                                                                                             |
| Kiểm thử                  | Kế hoạch 25 TC-UNIT + 13 TC-INT + 8 TC-E2E                                          | 141 unit test đang chạy (gồm TC-UNIT-001…025 và các test mới; 132 ở v3.0 + 9 của Q25 ở v3.1); TC-INT / TC-E2E chưa tự động hoá (§13) |

#### 0.5.3. Bản 003 v3.1 → v3.2 (gói A / B / C, Admin theo vai trò)

| Hạng mục                               | v3.1                                                                                                        | v3.2                                                                                                                                                                     |
| ---------------------------------------- | ----------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Đóng buổi `Completed` / `No-Show` | Therapist từ giờ bắt đầu; Admin trong chế độ giám sát từ giờ bắt đầu; lễ tân không đóng | Therapist từ giờ bắt đầu; **lễ tân / Admin từ giờ kết thúc** (`M3-021`); **không có tự đóng**; ghi \"Đóng bởi\" (Q26)                   |
| Buổi quá giờ chưa đóng             | Không có cơ chế nhắc                                                                                   | Danh sách nhắc ở trang lễ tân, huy hiệu ở lịch therapist, cảnh báo Admin; vẫn `Scheduled`, vẫn chặn check-out                                             |
| Sửa kết quả đã đóng               | Không có (trạng thái kết thúc)                                                                        | Admin hiệu chỉnh `Completed` ↔ `No-Show` hoặc → `Cancelled`, bắt buộc lý do, có audit (Q26)                                                               |
| Huỷ buổi                               | Khách (> 24h) và lễ tân (trước giờ bắt đầu, có lý do)                                           | Thêm **therapist** (buổi của mình) và **Admin**, đến hết giờ kết thúc (`M3-022`); mã lý do cố định; ghi người huỷ + vai trò (Q27)      |
| Đổi therapist của buổi đã đặt    | Không có (chỉ huỷ rồi đặt lại)                                                                      | Lễ tân / Admin đổi, giữ nguyên giờ + phòng (Q27)                                                                                                                 |
| Lịch trình của khách                 | Ẩn mọi buổi `Cancelled`                                                                                | Hiện buổi do spa huỷ với nhãn trung tính; ẩn buổi khách tự huỷ                                                                                                |
| Lễ tân đặt buổi                     | Chỉ buổi trả phí                                                                                        | Thêm buổi **trong gói** (`mode=INCLUDED`, Q28)                                                                                                                |
| Admin                                    | Vào `/spa/therapist/*` chỉ khi có `embed=admin`                                                      | Vào theo vai trò; `embed=admin` chỉ còn là khung nhúng; kiểm lại quyền Admin trong SQL (Q29)                                                                  |
| `spa_session`                          | Có `booked_by_*` (S21)                                                                                   | Thêm 10 cột `outcome_*` / `cancelled_*` / `cancel_*` + ràng buộc + `IX_spa_session_status_end` (SYNC `[S22]`)                                              |
| Mã lỗi                                 | `M3-001`…`M3-020`                                                                                      | Thêm `M3-021` (đóng trước giờ kết thúc), `M3-022` (huỷ sau giờ kết thúc)                                                                                 |
| Kiểm thử                               | 141 `@Test` trong 25 file                                                                                 | 169 `@Test` trong 28 file: TC-UNIT-041…055 (26 test), TC-UNIT-056 (2 test nhánh Admin đã có sẵn, nay gom mã); TC-INT / TC-E2E vẫn chưa tự động hoá (§13) |

#### 0.5.4. Bản 003 v3.5 → v3.6 (giới hạn khách tự đặt / tự huỷ; ghép tên khai)

| Hạng mục | v3.5 | v3.6 |
| -- | -- | -- |
| Số buổi khách tự đặt | Không giới hạn số buổi trong ngày (chỉ chặn bởi hạn mức gói, trùng lịch, đặt trước tối thiểu) | Mỗi người nhận tối đa `spa.guest.maxSessionsPerDay` (3) buổi chưa huỷ / ngày, cả buổi trong gói và trả phí, cả đổi lịch; `M3-024` (Q31) |
| Số lần khách tự huỷ | Chỉ luật 24 giờ (Q10); LH-1 ghi nhận là lỗ hổng chưa vá | Mỗi phòng `max(2, 1 × số người)` lần / ngày, tính lại từ 00:00; đổi lịch và huỷ của nhân viên không tính; `M3-025` (Q31) |
| Lễ tân / therapist / Admin | Không giới hạn | Không đổi — không bị hai giới hạn trên (có chủ đích, §4.5.4) |
| Giao diện khách | Đặt / huỷ có hộp xác nhận chung | Hộp xác nhận kèm "còn X lần đặt" / "còn X lần huỷ"; hết lượt thì ẩn nút xác nhận (trang chọn giờ) hoặc thay nút Huỷ bằng dòng giải thích (lịch trình, Module 2); nút Đổi giờ giữ nguyên |
| Tham số `web.xml` | `spa.openTime` … `spa.devLogin.enabled` | Thêm `spa.guest.maxSessionsPerDay` (3), `spa.guest.maxCancelsPerPersonPerDay` (1), `spa.guest.minCancelsPerRoomPerDay` (2); giá trị âm / không phải số → `IllegalStateException` khi khởi động |
| Mã lỗi | `M3-001`…`M3-023` | Thêm `M3-024` (đủ buổi đặt trong ngày), `M3-025` (hết lượt tự huỷ trong ngày) |
| Câu SQL | — | Thêm `Q-DAY-COUNT`, `Q-GUEST-CANCEL-COUNT` (§5.2.3) |
| Database | — | **Không đổi** (`spa_session.cancelled_by_role` / `cancelled_at` có sẵn từ `[S22]`) |
| Ghép tên khai với tài khoản | Tên khai trùng một tài khoản của phòng thì ghép, kể cả khi hai người khai cùng tên đó (hai người bị gộp thành một) | Chỉ ghép khi tên được khai **đúng một lần**; từ hai người trở lên không ghép ai và người đặt trùng tên không được coi là đang ở phòng (Q32) |
| Kiểm thử | 183 `@Test` / 29 file (cách đếm v3.3) | Thêm `SpaGuestLimitsTest` (10 `@Test`, TC-UNIT-057) + `RoomPeopleTest` (6 `@Test`, TC-UNIT-058) → 199 / 31; chạy 16 / 16 (10 + 6) xanh bằng trình chạy tự viết ngày 2026-11-10; **chưa** chạy toàn bộ bộ test và "Clean and Build" của NetBeans |

#### 0.5.5. Bản 003 v3.7 → v3.8 (Massage đôi đặt theo cặp — sửa Q14)

| Hạng mục | v3.7 | v3.8 |
| -- | -- | -- |
| Cách đặt Couples Massage | Mỗi người tự đặt một buổi; phòng đôi ghép buổi thứ hai cùng dịch vụ, cùng giờ, cùng villa (`RoomSharing`); một khách vẫn đặt được một mình | Một lần đặt cho **cả cặp**: chọn người thứ hai ("Ai sẽ đi cùng?") — khác người dùng liệu trình, cùng phòng villa; hai therapist khác nhau; ghi hai dòng trong một transaction (`lockAndValidatePair` → `insertPair`) |
| Phòng trị liệu đôi | Nhận tối đa 2 buổi ghép được | Chỉ nhận **một cặp**, phải trống hẳn lúc đặt / đổi lịch |
| Hạn mức gói | Mỗi buổi trừ 1 | Một lần đặt cặp trừ **2**; còn 1 buổi → `M3-005` / `M3-006` |
| Giá (buổi trả phí) | 90 cho mỗi người | 90 cho **cả cặp**, chia 45 + 45 (hai `charge_amount`, hai dòng phí `(couple, 1/2)`) |
| Huỷ / đổi lịch | Từng người | Một người = cả cặp (khách, lễ tân, therapist, Admin); khách tự huỷ một cặp tính **1** lượt (Q31); đổi lịch phải chọn lại therapist cho cả hai |
| Tìm giờ | Một therapist + phòng còn chỗ | Hai therapist rảnh + một phòng đôi trống hẳn; khung hiện "T1 & T2"; một trong hai người bận → khung trùng lịch (`YOUR_BOOKING`) |
| Lễ tân (UC15) | Đặt từng người | Có ô chọn người thứ hai; cùng luật như khách |
| Mã lỗi | `M3-001`…`M3-025` | Thêm `M3-026` (thiếu / trùng người thứ hai, phòng chỉ có một khách) |
| Database | — | Cột `spa_session.couple_group_id` + `IX_spa_session_couple`, SYNC `[S23]` (nối các cặp đã có); phải chạy trước code v3.8 |
| Câu SQL | — | Thêm `Q-ROOM-OVERLAP-IDS`, `Q-SET-COUPLE`, `Q-COUPLE-PARTNER`; `Q-INSERT` thêm cột; `Q-GUEST-CANCEL-COUNT` đếm theo cặp (§5.2.3) |
| Dữ liệu mẫu | Tên tài khoản mẫu tiếng Anh | 9 tài khoản mẫu đổi tên hiển thị sang tên Việt (vd therapist `account_id` 2: Sarah → Sương); email đăng nhập giữ nguyên |
| Buổi đôi cũ | — | Buổi đặt trước v3.8 mà `[S23]` không nối được (nhóm không đủ đúng 2 dòng) giữ `couple_group_id = NULL`, xử lý như buổi đơn (GAP-M3-20) |
| Kiểm thử | 199 `@Test` / 31 file (cách đếm v3.3) | `SpaSlotFinderCoupleRoomTest` 3 → 5, thêm `SpaCoupleBookingTest` (12, TC-UNIT-059) → +14 test, 32 file; chạy xanh ngày 2026-11-15 bằng trình chạy tự viết; **chưa** chạy `[S23]` trên SQL Server, chưa thử JSP trên Tomcat |

### 0.6. Phụ thuộc (Dependencies)

Mọi cột / bảng Module 3 cần **đã có trong `resort.sql`** (Q1, Q2). Module 3 có **DAO riêng** cho các bảng của module khác (Q24), nên không chờ code DAO của Module 1/2/5. Phụ thuộc còn lại là **dữ liệu và hành vi** của module khác:

| ID        | Phụ thuộc                                                                                                                                                                                                                                                                                                               | Dùng cho                                     | Chủ sở hữu                                                                         | Trạng thái                                                                                                                                                                                                                                                        |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------- | ------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| DEP-M3-1  | `spa_session.recipient_guest_profile_id` (NULL) + `recipient_declaration_id`, CHECK `CK_spa_session_one_recipient` (không cho cả hai cột cùng có giá trị; code luôn điền đúng một), index `IX_spa_session_recipient_decl_day`                                                                        | Người nhận buổi (L16)                     | `resort.sql` (`CREATE TABLE`, SYNC `[S19]`)                                     | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-2  | `spa_session`: `Cancelled`, `payment_mode`, `charge_amount`, ràng buộc `CK_spa_session_extra_fields`, `_same_day`, `_completed` và các index (SYNC `[S9]`)                                                                                                                                            | Buổi trả phí, huỷ buổi                   | `resort.sql`                                                                        | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-3  | *(bỏ — bản 001: `payment_type = 'Point of Use'` cho trả ngay online)*                                                                                                                                                                                                                                             | —                                            | —                                                                                    | Không còn cần                                                                                                                                                                                                                                                    |
| DEP-M3-4  | `room_booking_member`, `residence_declaration` (`declaration_id`, `guest_name`), `booking.guest_count`, `room_booking.villa_category_id`                                                                                                                                                                      | Người ở phòng (Q19), hạn mức (Q15)      | Bảng: `resort.sql`. DAO: `spa/support/dao/RoomBookingDao` của Module 3          | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-5  | Seed role `Receptionist`; role quản lý `Admin`                                                                                                                                                                                                                                                                      | UC15, lễ tân huỷ, Admin giám sát (Q22)   | Module 1                                                                              | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-6  | *(bỏ — bản 001: `PaymentGatewayClient`)*                                                                                                                                                                                                                                                                           | —                                            | —                                                                                    | Không còn cần                                                                                                                                                                                                                                                    |
| DEP-M3-7  | `health_profile` có `declaration_id` (hồ sơ nhập hộ cho khách chỉ có tên, SYNC `[S20]`); form hồ sơ của Module 1 ghi `consent_given` = "chia sẻ với spa" cho từng người trong phòng                                                                                                             | UC13 (đọc + audit cùng connection)         | Bảng + form: Module 1. DAO đọc: `spa/support/dao/HealthProfileDao` của Module 3 | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-8  | `therapist_schedule` có dữ liệu ca                                                                                                                                                                                                                                                                                   | UC12                                          | `resort.sql` mục 5b                                                                | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-9  | Module 5 đọc phí spa từ `folio_line_item` (`source_module = 'M3'`) và chặn check-out khi còn buổi spa chưa xong                                                                                                                                                                                              | BR-02, BR-07                                  | Module 5                                                                              | **Đã có** — Module 5 tự kiểm tra bằng `FolioDaoImpl.hasPendingSpaOrders` (đọc `spa_session`, xét `Scheduled` và `Pending Payment`). `SpaSessionDao.countUnfinishedByRoomBooking()` của Module 3 vẫn giữ, hiện chưa module nào gọi |
| DEP-M3-10 | Module 2 chặn check-in tới khi khai đủ `guest_count` người                                                                                                                                                                                                                                                        | Danh sách người ở phòng luôn đủ (Q19) | Module 2                                                                              | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-11 | Module 2 `ItineraryServiceImpl` gọi `SpaSessionService.getStaySessions()`; `ItineraryDaoImpl` đọc `spa_session`                                                                                                                                                                                                | UC10 lịch trình                             | Module 2                                                                              | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-12 | Trang Staff Management (Admin) nhúng `/spa/therapist/*?embed=admin` (và màn lễ tân, `embed=admin`)                                                                                                                                                                                                               | Q22                                           | Module 1                                                                              | **Đã có**                                                                                                                                                                                                                                                  |
| DEP-M3-13 | `spa_session`: cột `outcome_recorded_at`, `outcome_by_account_id`, `outcome_source`, `outcome_correction_reason`, `cancelled_at`, `cancelled_by_account_id`, `cancelled_by_role`, `cancel_reason_code`, `cancel_reason_text`, `cancel_note`; FK + 6 `CHECK`; index `IX_spa_session_status_end` | Gói A / B (Q26, Q27)                         | `resort.sql` (`CREATE TABLE`, SYNC `[S22]`)                                     | **Đã có** — PHẢI chạy `[S22]` trước khi chạy code v3.2 trên database cũ                                                                                                                                                                          |
| DEP-M3-14 | `StaffManagementServlet` (Module 1) gọi `TherapistSessionService.findUpcomingForTherapist()` và hiện cảnh báo khi khoá therapist còn buổi sắp tới (tham số `confirmSpa=1` để xác nhận); **không** tự huỷ / giao lại                                                                        | Q27(g)                                        | Module 1                                                                              | **Đã có** — cảnh báo đọc từ Module 3, lỗi đọc trả danh sách rỗng, không chặn thao tác quản trị                                                                                                                                            |
| DEP-M3-15 | Module 5 chặn check-out khi còn buổi `Scheduled` (DEP-M3-9) — nay gồm cả buổi **quá giờ chưa đóng** (vì không có tự đóng)                                                                                                                                                                       | BR-02, Q26                                    | Module 5                                                                              | **Đã có** — không đổi code Module 5; lễ tân dùng danh sách nhắc để đóng buổi trước khi check-out                                                                                                                                           |

**Integration test** (kế hoạch): chạy trên database `TheGrandHaven_Test` tạo từ `resort.sql`. Ở v3.0 chưa có test integration tự động — xem §13.2.

---

## 1. Tổng quan Module

Module 3 là **bộ điều phối lịch spa**. Nó nhận yêu cầu đặt buổi trị liệu của khách hoặc của lễ tân, tìm một cặp **(Therapist, Treatment Room)** cùng rảnh trong khung giờ, khoá cả hai trong **một** transaction để hai người đặt cùng lúc không thể chiếm cùng một tài nguyên, rồi đưa buổi đó vào lịch của therapist và lịch trình của khách.

Đây là module **CORE 1** vì mang ràng buộc đồng thời khó nhất hệ thống — **BR-01: chống trùng lịch hai chiều**. Một buổi chỉ hợp lệ khi therapist rảnh **và** phòng rảnh. Kiểm tra từng chiều riêng rẽ là chưa đủ: nếu không khoá, hai request chạy song song đều thấy "rảnh" rồi cùng ghi. Sau quyết định đặt phòng theo nhóm, có thêm tài nguyên tranh chấp thứ ba: **hạn mức buổi spa dùng chung của phòng** — hai thành viên cùng bấm đặt buổi cuối cùng thì chỉ một người được.

Module còn giữ một ràng buộc riêng tư: **BR-03 — therapist chỉ được thấy dữ liệu sức khoẻ thể chất** (đau lưng, chấn thương) **đã được chia sẻ** của **đúng người mình trị liệu**, không thấy dị ứng thực phẩm, không thấy hoá đơn. Lễ tân không thấy dữ liệu sức khoẻ nào. Ngoại lệ duy nhất: Admin xem được trong chế độ giám sát workspace Therapist, mọi lần xem đều ghi audit (Q22).

Một phòng villa có nhiều người ở, nhưng thường chỉ một tài khoản thao tác (Q5). Module 3 vì vậy tách **người thao tác** (tài khoản đăng nhập) khỏi **người dùng liệu trình** (bất kỳ ai đang ở phòng theo bản khai lưu trú — Q19).

Module 3 **không tính tiền và không thu tiền** (Q3). Với buổi ngoài gói, nó chỉ ghi lại khoản phí (giá chốt lúc đặt) vào `folio_line_item`; Module 5 tổng hợp và thu.

| Field                           | Value                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Module Name**           | Module 3 — Spa & Therapy Scheduling Engine (CORE 1)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| **Bounded Context**       | Spa & Therapy Operations                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| **Data Classification**   | `Sensitive-PII` — đọc `health_profile.data_category = 'PHYSICAL_CONDITION'`; ghi `spa_session.notes` (ghi chú sức khoẻ khách tự nhập, mã hoá)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| **Compliance Scope**      | Nghị định 356/2025/NĐ-CP (dữ liệu sức khoẻ — đồng ý rõ ràng, mã hoá) · GDPR Art. 5.1(c) Data Minimisation · GDPR Art. 7 Consent · GDPR Art. 32 Security of processing                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| **Upstream Dependencies** | Module 1 (`account`, `role`, `account_role`, `guest_profile`, `health_profile` — gồm hồ sơ nhập hộ theo `declaration_id`, master data `spa_service`, `treatment_room`, `retreat_package`, `package_spa_inclusion`; `DbContext`, `EncryptionUtil` để đọc ghi chú cũ); Module 2 (`booking`, `room_booking`, `room_booking_member`, `residence_declaration`); Module 5 (`folio` mở lúc check-in). Module 3 đọc các bảng này bằng **DAO riêng** trong `spa/support/dao` (Q24)                                                                                                                                                                      |
| **Downstream Consumers**  | Module 2 UC10 (Itinerary: `ItineraryDaoImpl` đọc `spa_session`, `ItineraryServiceImpl` gọi `SpaSessionService.getStaySessions()`); Module 5 UC21/UC22 (`folio_line_item` `source_module = 'M3'`; chặn check-out bằng `FolioDaoImpl.hasPendingSpaOrders`), UC24 (doanh thu spa, `AnalyticsDaoImpl`), UC25 (hiệu suất therapist); Module 6 UC26 (dọn phòng trị liệu, `CleaningTaskDaoImpl`); trang Staff Management của Admin (đếm buổi, nhúng workspace Therapist)                                                                                                                                                                                                           |
| **Use Cases**             | UC11 (+ AF11-1, AF11-2, mở rộng "Đặt buổi trả phí"), UC12, UC13, UC14, UC15                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Business Rules**        | BR-01 (chính), BR-02, BR-03, BR-07; Data BR #2, #3, #4, #5, #6, #9                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| **Màn hình**            | Trang giới thiệu **Spa** `/spa` (công khai) · **Spa & Trị liệu** `/spa-services` → **Chi tiết liệu trình** `/spa-services/detail` · Guest Dashboard → *(nhiều phòng: **Chọn phòng** `/spa/stays`)* → **Spa Booking** (Figma 21) → **Time Slot Selection** (22, có chọn người dùng liệu trình) → **Spa Booking Confirmation** (23) → **My Itinerary** · Staff Login → **Therapist Dashboard** (35) → **Session Details** (36) (khung staff riêng của Module 3) · Receptionist Dashboard → **Reception Spa** *(bổ sung, L12)* · Admin → Staff Management → workspace Therapist nhúng (Q22) |

### 1.1. Phạm vi v3.0

| Trong phạm vi                                                                                                                                                                                                                                                                    | Ngoài phạm vi (lý do)                                                                                                                                                                                                 |
| --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| UC11 đặt buổi trong gói cho **bất kỳ ai đang ở phòng** (chính mình hoặc đặt hộ — Q18, Q19), dùng chung hạn mức của phòng                                                                                                                               | Thanh toán online (Q4)                                                                                                                                                                                                  |
| Chọn phòng khi tài khoản có nhiều phòng Checked-In (Q17)                                                                                                                                                                                                                   | Tính tiền, thu tiền, hoàn tiền mặt (Module 5 — Q3)                                                                                                                                                                |
| AF11-1 gợi ý ngày khác; AF11-2 đổi lịch khi còn > 24h (mọi người trong phòng)                                                                                                                                                                                         | Bảng chứng chỉ therapist (L1)                                                                                                                                                                                         |
| Khách huỷ buổi của phòng khi còn > 24h (buổi trả phí: ghi dòng phí âm)                                                                                                                                                                                                | Ghi chú sau buổi của therapist (L11)                                                                                                                                                                                  |
| Therapist / Admin huỷ buổi đến hết giờ kết thúc, lễ tân / Admin đổi therapist giữ nguyên giờ + phòng (Q27)                                                                                                                                                        | Kiểm tra lại cờ Admin của màn lễ tân bằng SQL (GAP-M3-17)                                                                                                                                                        |
| "Đặt buổi trả phí" bất cứ lúc nào trong kỳ lưu trú (trừ dịch vụ còn đặt được trong gói — Q6): cộng vào phòng hoặc trả tại quầy                                                                                                                      | Đồng bộ Google Calendar, email nhắc 1h, thông báo No-Show (L10 → sau)                                                                                                                                             |
| UC12 tìm cặp therapist + phòng trong ca làm (gồm phòng đôi — Q14), khoá 2 chiều + khoá hạn mức phòng                                                                                                                                                               | Ghi `treatment_room.status` (L4); màn hình xếp ca (Q11)                                                                                                                                                             |
| UC13 lịch theo ngày + chi tiết buổi, ghi chú sức khoẻ thể chất **đã chia sẻ** của người nhận, đã lọc tại SQL, cho mọi buổi được phân công (Q20)                                                                                                  | Lọc khách theo tuổi khi tính credit (L27)                                                                                                                                                                            |
| UC14 đóng buổi `Completed` / `No-Show` **thủ công**: therapist từ giờ bắt đầu (riêng `Completed`: quá 50% thời lượng — Q30); lễ tân / Admin từ giờ kết thúc (Q26); nhắc buổi quá giờ chưa đóng; Admin hiệu chỉnh kết quả đã đóng | Nghỉ phép, đổi ca của nhân viên (quyết định nhóm: quá rộng)                                                                                                                                                 |
| UC15 lễ tân chọn gói lưu trú và người ở phòng, đặt buổi **trả phí** (trừ dịch vụ còn đặt được trong gói — Q6) hoặc buổi **trong gói** (Q28); lễ tân huỷ buổi kèm lý do; lễ tân / Admin đổi therapist (Q27)                    | Gộp hạ tầng riêng của Module 3 vào hạ tầng Module 1 (Q24)                                                                                                                                                        |
| Giới hạn khách tự đặt (3 buổi / người / ngày) và tự huỷ (`max(2, 1 × số người)` / phòng / ngày), cấu hình ở `web.xml`; hộp xác nhận kèm số lần còn lại (Q31) | Giới hạn theo kỳ lưu trú hoặc theo tuần (chỉ có theo ngày); giới hạn đổi lịch (đổi lịch không tính là huỷ — §4.5.4); trang Admin xem lại lượt huỷ (§4.5.6) |
| Trang giới thiệu, danh mục và chi tiết liệu trình (gợi ý liệu trình còn buổi trong gói); song ngữ Việt / Anh riêng của Module 3                                                                                                                                 | **Tự động đóng** buổi quá giờ (đã bỏ 2026-11-03 — Q26); tự huỷ / giao lại buổi khi therapist bị khoá hoặc ca bị sửa (GAP-M3-07, GAP-M3-18); màn hình đọc lại `cancel_note` (GAP-M3-19) |

---

## 2. Ma trận Truy vết

> **Policy:** Không viết code nếu không biết code đó phục vụ Rule nào.

| Requirement ID                | Loại                                             | Mô tả yêu cầu                                                                                                                                                                                                          | Thành phần Code                                                                                                                                                                                                                                                                                                                                                                                   | Compliance                                               | ADR                              |
| ----------------------------- | ------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------- | -------------------------------- |
| UC11                          | Use Case                                          | Khách chọn dịch vụ trong gói, chọn ngày, chọn giờ, xác nhận                                                                                                                                                     | `ScheduleSpaSessionServlet` → `SpaSessionServiceImpl.getBookingPage()`, `.findSlots()`, `.bookIncludedSession()` (kèm `SpaBookingEngine.requireGuestDailySessionLimit()`, Q31)                                                                                                                                                                                                                                                                           | —                                                       | ADR-001, ADR-M3-001              |
| UC11 / AF11-1                 | Alternative                                       | Không còn slot → gợi ý ngày kế tiếp còn slot                                                                                                                                                                      | `SpaAvailabilityServiceImpl.suggestNextDates()`                                                                                                                                                                                                                                                                                                                                                   | —                                                       | ADR-M3-002                       |
| UC11 / AF11-2                 | Alternative                                       | Đổi lịch / huỷ, chỉ khi còn **hơn** 24h trước giờ bắt đầu (Q10)                                                                                                                                         | `RescheduleSpaSessionServlet` → `SpaSessionServiceImpl.rescheduleSession()`; `CancelSpaSessionServlet` → `.cancelSession()` (nhánh khách còn qua `SpaBookingEngine.requireGuestCancelQuota()`, Q31); đổi lịch cũng qua `requireGuestDailySessionLimit()`                                                                                                                                                                                                                                                               | —                                                       | ADR-M3-001                       |
| UC11 / EF11-1                 | Exception                                         | Hai request tranh cùng slot → request sau nhận "Slot just booked"                                                                                                                                                       | `SpaBookingEngine.lockAndValidate()` + kiểm tra chồng lấn lại dưới khoá → `M3-007`                                                                                                                                                                                                                                                                                                      | —                                                       | **ADR-M3-001**             |
| UC11 / EF11-2                 | Exception                                         | Hết buổi trong gói                                                                                                                                                                                                      | `PackageCredits` (hạn mức theo Q15) → `CreditCalculator.remaining()` → `M3-005`; nhóm buổi trả phí luôn có trên trang đặt lịch (Q6)                                                                                                                                                                                                                                             | —                                                       | ADR-M3-007, ADR-M3-009           |
| UC11 – mở rộng             | Mở rộng UC11 (không mã UC)                    | Đặt buổi trả phí bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (Q6) — cộng vào phòng hoặc trả tại quầy                                                                 | `ScheduleSpaSessionServlet` → `SpaSessionServiceImpl.bookPaidSession()`                                                                                                                                                                                                                                                                                                                        | —                                                       | **ADR-M3-006**             |
| UC11 – xác nhận            | Màn hình                                        | Trang xác nhận sau khi đặt / đổi lịch (người nhận hoặc người cùng phòng xem được)                                                                                                                        | `SpaSessionServiceImpl.getSessionForOwner()`                                                                                                                                                                                                                                                                                                                                                      | —                                                       | —                               |
| UC12                          | Use Case (System)                                 | Tìm cặp (Therapist, Room) cùng rảnh, trong ca làm                                                                                                                                                                     | `SpaAvailabilityServiceImpl.findAvailableSlots()` → `SpaSlotFinder.find()`                                                                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-002, ADR-M3-004           |
| UC12 / EF12-1..3              | Exception                                         | Phân biệt: không có therapist / không có phòng / không có tổ hợp                                                                                                                                                | `SlotSearchResponse.emptyReason` = `NO_THERAPIST` / `NO_ROOM` / `NO_PAIR`                                                                                                                                                                                                                                                                                                                   | —                                                       | ADR-M3-002                       |
| UC13                          | Use Case                                          | Therapist xem lịch theo ngày                                                                                                                                                                                             | `TherapistScheduleServlet` → `TherapistSessionServiceImpl.getDailySchedule()`                                                                                                                                                                                                                                                                                                                  | —                                                       | ADR-001                          |
| UC13 (include)                | Internal UC                                       | Enforce RBAC: Physical Treatment Data Only                                                                                                                                                                                 | `SessionDetailServlet` → `TherapistSessionServiceImpl.getSessionDetail()` → `HealthProfileDao.findPhysicalForTherapist()`                                                                                                                                                                                                                                                                   | GDPR Art. 5.1(c)                                         | **ADR-M3-003**             |
| UC13 / EF13-1                 | Exception                                         | Người nhận chưa có hồ sơ sức khoẻ thể chất đã đồng ý                                                                                                                                                       | `SessionDetailResponse.healthStatus` = `NONE` / `NOT_CONSENTED`                                                                                                                                                                                                                                                                                                                               | —                                                       | —                               |
| UC14                          | Use Case                                          | Đóng buổi Completed / No-Show — therapist từ giờ bắt đầu (riêng Completed: quá 50% thời lượng — Q30), lễ tân / Admin từ giờ kết thúc (Q26)                                                            | `MarkSessionStatusServlet` → `TherapistSessionServiceImpl.markSessionStatus()` (Admin: `markSessionStatusForAdmin()`); lễ tân: `ReceptionSpaServlet` `/close` → `ReceptionSpaServiceImpl.closeSession()`                                                                                                                                                                            | —                                                       | —                               |
| UC14 – hiệu chỉnh          | Bổ sung (Q26)                                    | Admin sửa kết quả đã đóng: Completed ↔ No-Show hoặc → Cancelled, bắt buộc lý do                                                                                                                               | `CorrectSessionOutcomeServlet` → `TherapistSessionServiceImpl.correctOutcomeForAdmin()` → `SpaBookingEngine.cancelClosedSession()` (khi → Cancelled)                                                                                                                                                                                                                                       | —                                                       | ADR-M3-001                       |
| UC15                          | Use Case                                          | Lễ tân chọn gói lưu trú và người ở phòng, đặt buổi trả phí **hoặc buổi trong gói** (Q28); cộng vào phòng hoặc khách trả tại quầy                                                          | `ReceptionSpaServlet` → `ReceptionSpaServiceImpl.searchStays()`, `.getStayPage()`, `.findExtraSlots()`, `.bookExtraSession()`; người nhận theo `RoomPeople` (Q21)                                                                                                                                                                                                                   | —                                                       | ADR-M3-001, **ADR-M3-006** |
| UC15 – huỷ                  | Bổ sung (L21, Q27)                               | Lễ tân huỷ buổi `Scheduled` chưa bắt đầu, kèm mã lý do và lý do                                                                                                                                             | `ReceptionSpaServlet` → `ReceptionSpaServiceImpl.cancelSession()`                                                                                                                                                                                                                                                                                                                              | —                                                       | ADR-M3-006                       |
| UC15 – đổi therapist       | Bổ sung (Q27)                                    | Lễ tân / Admin đổi therapist của buổi chưa bắt đầu, giữ giờ + phòng                                                                                                                                           | `ReceptionSpaServlet` `/reassign` → `ReceptionSpaServiceImpl.reassignTherapist()` → `SpaBookingEngine.reassignTherapist()`                                                                                                                                                                                                                                                                | —                                                       | ADR-M3-001                       |
| UC14 – huỷ bởi nhân viên | Bổ sung (Q27)                                    | Therapist (buổi của mình) / Admin huỷ đến hết giờ kết thúc                                                                                                                                                       | `CancelSessionByStaffServlet` → `TherapistSessionServiceImpl.cancelByTherapist()`, `.cancelForAdmin()` → `SpaBookingEngine.cancel()`                                                                                                                                                                                                                                                      | GDPR Art. 5.1(c) (lý do trung tính, ghi chú mã hoá) | ADR-M3-001, ADR-M3-005           |
| **BR-01**               | Business Rule                                     | Buổi spa chỉ hợp lệ khi therapist **và** phòng cùng rảnh; transaction khoá đồng thời hai tài nguyên                                                                                                    | `SpaBookingEngine` (thứ tự khoá cố định) + `SpaResourceLockDao` (UPDLOCK) + `SpaSessionDao.existsOverlapForTherapist()`, `.existsOverlapForRoom()`                                                                                                                                                                                                                                    | —                                                       | **ADR-M3-001**             |
| **BR-02**               | Business Rule                                     | Còn dịch vụ spa chưa xong thì không check-out                                                                                                                                                                        | Buổi `is_extra = 1` luôn có `folio_line_item` trong cùng transaction; Module 5 chặn check-out bằng `FolioDaoImpl.hasPendingSpaOrders` (đọc `spa_session`). Module 3 vẫn cung cấp `SpaSessionDao.countUnfinishedByRoomBooking()`. Không có tự đóng (Q26): buổi quá giờ chưa đóng vẫn chặn check-out và được nhắc ở trang lễ tân (`findOverdueSessions()`) | —                                                       | ADR-M3-006                       |
| **BR-03**               | Business Rule                                     | Therapist chỉ thấy `PHYSICAL_CONDITION` đã chia sẻ của người mình trị liệu; lễ tân không thấy dữ liệu sức khoẻ; Admin xem qua workspace Therapist theo vai trò (Q22, Q29), mọi lần đọc có audit | `HealthProfileDao.findPhysicalForTherapist()` (WHERE loại + `therapist_account_id` + người nhận theo `recipient_guest_profile_id` **hoặc** `recipient_declaration_id`); `SpaSessionDao.findByIdAndTherapist()`; DTO lễ tân không có trường sức khoẻ; `SpaAccessFilter`                                                                                               | GDPR Art. 5.1(c)                                         | **ADR-M3-003**             |
| **BR-07**               | Business Rule                                     | Module 5 tổng hợp phí theo `room_booking_id`                                                                                                                                                                          | Module 3 ghi `folio_line_item` vào folio `Open` của `room_booking`, trong cùng transaction với `spa_session`                                                                                                                                                                                                                                                                            | —                                                       | **ADR-M3-006**             |
| Data BR #2                    | Data BR                                           | Dữ liệu nhạy cảm chỉ dùng khi đã đồng ý                                                                                                                                                                         | `AND hp.consent_given = 1`                                                                                                                                                                                                                                                                                                                                                                        | NĐ 356/2025 · GDPR Art. 7                              | ADR-M3-003                       |
| Data BR #3                    | Data BR                                           | Therapist chỉ xem tình trạng thể chất                                                                                                                                                                                 | `AND hp.data_category = N'PHYSICAL_CONDITION'`                                                                                                                                                                                                                                                                                                                                                    | GDPR Art. 5.1(c)                                         | ADR-M3-003                       |
| Data BR #4                    | Data BR                                           | Bỏ bản ghi đã xoá mềm                                                                                                                                                                                                | `AND hp.is_deleted = 0`                                                                                                                                                                                                                                                                                                                                                                           | GDPR Art. 17                                             | ADR-M3-003                       |
| Data BR #5                    | Data BR                                           | Ghi chú y tế mã hoá khi lưu                                                                                                                                                                                           | `SpaSessionServiceImpl` gọi `SpaCrypto.encrypt()` cho `spa_session.notes`; giải mã chỉ ở `TherapistSessionServiceImpl` (`SpaCrypto.decrypt()`, chuỗi không tiền tố `v1:` chuyển cho `EncryptionUtil` của Module 1)                                                                                                                                                         | NĐ 356/2025 · GDPR Art. 32                             | ADR-M3-005                       |
| Data BR #6                    | Data BR                                           | Không tạo `spa_session` nếu therapist **hoặc** phòng đã có phiên chồng lấn `[start_time, end_time)`                                                                                                   | Q-OVL-T, Q-OVL-R (§5.2.3)                                                                                                                                                                                                                                                                                                                                                                          | —                                                       | ADR-M3-001                       |
| Data BR #9                    | Data BR                                           | `audit_log` không sửa, không xoá                                                                                                                                                                                     | `AuditLogDao` chỉ có `insert()`                                                                                                                                                                                                                                                                                                                                                               | NĐ 356/2025                                             | —                               |
| D2 / Q1                       | Quyết định                                     | Thành viên gắn tài khoản vào phòng bằng mã booking                                                                                                                                                                | Module 3 chỉ **đọc** qua `RoomBookingDao` (DEP-M3-4)                                                                                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-007                       |
| D3                            | Quyết định GV                                  | Số buổi trong gói dùng chung cả phòng                                                                                                                                                                                | `PackageCredits` + `CreditCalculator` + Q-CREDIT theo `room_booking_id` + khoá dòng `room_booking`                                                                                                                                                                                                                                                                                        | —                                                       | ADR-M3-007, ADR-M3-009           |
| D4                            | Quyết định GV                                  | Cộng vào phòng không cần người đặt duyệt                                                                                                                                                                         | Không có bước duyệt trong `bookPaidSession()` / `bookExtraSession()`                                                                                                                                                                                                                                                                                                                       | —                                                       | ADR-M3-006                       |
| Q3 / Q4                       | Quyết định nhóm                               | Module 3 chỉ ghi phí; không thanh toán online                                                                                                                                                                          | `PaymentMode.ROOM` / `PaymentMode.PAY_AT_USE`; không có `PaymentDao`                                                                                                                                                                                                                                                                                                                        | —                                                       | ADR-M3-006                       |
| Q5                            | Quyết định nhóm (sửa v3.0)                   | Một tài khoản thao tác cho cả phòng; người nhận là người đang ở phòng                                                                                                                                       | `SpaSessionServiceImpl.recipientOf()` → `RoomPeople.contains()` → `M3-014`                                                                                                                                                                                                                                                                                                                  | —                                                       | ADR-M3-007                       |
| Q6                            | Quyết định nhóm (sửa 2026-10-14)             | Buổi trả phí bất cứ lúc nào, trừ dịch vụ còn đặt được trong gói                                                                                                                                           | `CreditCalculator`: `paidAllowed = !includedBookable` (theo từng dịch vụ); `includedBookable` → `M3-018`                                                                                                                                                                                                                                                                                | —                                                       | ADR-M3-006                       |
| Q7                            | Quyết định nhóm                               | Phải check-in                                                                                                                                                                                                             | Q-LOCK-RB `status = N'Checked-In'` → `M3-002`                                                                                                                                                                                                                                                                                                                                                  | —                                                       | ADR-M3-001                       |
| Q10                           | Quyết định nhóm                               | Huỷ / đổi khi còn hơn 24h                                                                                                                                                                                             | `SpaSchedulingPolicy.canChange(start, now)` = `now.isBefore(start.minusHours(24))` → `M3-008`                                                                                                                                                                                                                                                                                                | —                                                       | —                               |
| Q11                           | Quyết định nhóm (sửa v3.0)                   | Mở 09:00–22:00, lưới 15 phút, buổi nằm trọn trong một ca                                                                                                                                                          | `SpaSchedulingPolicy` (đọc `web.xml`) + `SpaSlotFinder` + Q-SHIFT, Q-SHIFT-COVER                                                                                                                                                                                                                                                                                                            | —                                                       | ADR-M3-002                       |
| Q12                           | Quyết định nhóm                               | Nghỉ ≥ 15 phút giữa hai buổi liền nhau của therapist; chia đều việc                                                                                                                                              | `SpaSlotFinder.therapistBusy()` + `SpaBookingEngine.lockAndValidate()` (Q-OVL-T với `newStart − nghỉ`, `newEnd + nghỉ`) → `M3-007`                                                                                                                                                                                                                                                   | —                                                       | ADR-M3-002                       |
| Q13                           | Quyết định nhóm                               | Trạng thái khung giờ còn chỗ / còn 1 chỗ / hết chỗ / trùng lịch; mức còn chỗ theo ngày                                                                                                                      | `SpaSlotFinder.find()` (`entries`), `SlotSearchResponse.get*Items()`, `SpaAvailabilityServiceImpl.summarizeDays()`, `SpaSessionServiceImpl.getDayAvailability()`                                                                                                                                                                                                                          | —                                                       | ADR-M3-002                       |
| Q14                           | Quyết định nhóm                               | *(v3.8)* Massage đôi đặt theo cặp: hai người cùng villa, hai therapist, một phòng đôi trống hẳn, trừ 2 buổi, giá cả cặp; huỷ / đổi lịch cả cặp *(v3.0–v3.7: phòng đôi ghép hai buổi cùng dịch vụ, cùng giờ, cùng villa)*                                                                                                                                                      | `SpaBookingEngine.lockAndValidatePair()` / `.insertPair()` / `.reschedulePair()` / `.cancel()`, `SpaSlotFinder` (chế độ cặp), `SpaCouples`; `RoomSharing.fits()` chỉ còn cho buổi đôi cũ chưa nối cặp                                                                                                                                                                                                                                                                                               | —                                                       | ADR-M3-008                       |
| Q15                           | Quyết định nhóm                               | Credit theo `quantity_scope`, `choice_group`, `max_guests`, số khách được hưởng                                                                                                                               | `PackageCredits.load()` / `.compute()`; Q-LOCK-RB đọc `guest_count`, `covered_guests`                                                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-009                       |
| Q16                           | Quyết định nhóm                               | Không đặt vào ngày check-out                                                                                                                                                                                          | `ActiveStay.lastSpaDay()`, `SpaTimeRules` → `M3-002`                                                                                                                                                                                                                                                                                                                                         | —                                                       | —                               |
| Q17                           | Quyết định nhóm                               | Chọn phòng khi có nhiều phòng Checked-In                                                                                                                                                                              | `SpaStaySelectServlet` (`/spa/stays`), `SpaSessionServiceImpl.listStays()`, `.requireStay()` → `M3-002` / `M3-019`                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-007                       |
| Q18                           | Quyết định nhóm                               | Đặt hộ trong cùng phòng; người trong phòng đổi / huỷ buổi của nhau                                                                                                                                            | `SpaSessionServiceImpl.recipientOf()`, `.findSessionForMember()`, `.listMembers()`; trang chọn giờ có hàng chọn người                                                                                                                                                                                                                                                                  | —                                                       | ADR-M3-007                       |
| Q19                           | Quyết định nhóm                               | Người dùng liệu trình theo bản khai lưu trú                                                                                                                                                                        | `RoomPeople.of()` (ghép tên chỉ khi khai đúng một lần — Q32), `PersonNames`, `RecipientKey`; `RoomBookingDao.findDeclaredGuests()`                                                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-007                       |
| Q20                           | Quyết định nhóm                               | Therapist xem chi tiết mọi buổi được phân công                                                                                                                                                                     | `TherapistSessionServiceImpl.getSessionDetail()` (không chặn ngày)                                                                                                                                                                                                                                                                                                                             | GDPR Art. 5.1(c)                                         | ADR-M3-003                       |
| Q21                           | Quyết định nhóm                               | Lễ tân chọn gói lưu trú và người ở phòng                                                                                                                                                                        | `ReceptionSpaServiceImpl.getStayPage()` (`stayChoices`, `recipients`)                                                                                                                                                                                                                                                                                                                         | —                                                       | ADR-M3-006                       |
| Q22                           | Quyết định Module 1 (ghi nhận; sửa bởi Q29) | Admin giám sát workspace Therapist, có audit                                                                                                                                                                            | `SpaAccessFilter` (vai trò `MANAGER`; `embed=admin` chỉ là khung nhúng), `TherapistSessionServiceImpl.getDailyScheduleForAdmin()`, `.getSessionDetailForAdmin()`, `.markSessionStatusForAdmin()`                                                                                                                                                                                    | GDPR Art. 5.1(c)                                         | ADR-M3-003                       |
| Q23                           | Quyết định Module 5 (ghi nhận)                | Chế độ demo ghi kết quả sớm trong ngày (therapist; lễ tân / Admin trước giờ kết thúc cùng ngày)                                                                                                            | `SpaDemoConfig.canRecordOutcome()`, `.canStaffClose()`, `.canComplete()` (Q30)                                                                                                                                                                                                                                                                                                                | —                                                       | —                               |
| Q24                           | Quyết định chủ Module 3                       | Hạ tầng riêng của Module 3 là chính thức                                                                                                                                                                            | `SpaAccessFilter`, `SpaCsrf`, `SpaLocaleFilter`, `SpaI18n`, `SpaCrypto`, `spa/support/dao/*`                                                                                                                                                                                                                                                                                            | —                                                       | ADR-M3-010                       |
| Q25                           | Quyết định chủ Module 3                       | Người đặt lịch mặc định là chính khách đang đăng nhập (v3.7: không còn bước chọn người đặt); lễ tân đặt → "Lễ tân <tên>"                                                       | `SpaSessionServiceImpl.bookedByOf()` (`M3-020`), `SpaBookingEngine.insertSession()`, `SpaSessionDaoImpl` (cột `booked_by_*`), `SpaBookedBy`, `ScheduleSpaSessionServlet.defaultBooker()`, `spa-time-slot.jsp`                                                                                                  | —                                                       | ADR-M3-007                       |
| Q26                           | Quyết định chủ Module 3 (gói A)              | Đóng buổi thủ công, không tự đóng; nhắc buổi quá giờ; Admin hiệu chỉnh                                                                                                                                      | `SpaDemoConfig.canStaffClose()`, `ReceptionSpaServiceImpl.closeSession()` / `.findOverdueSessions()`, `TherapistSessionServiceImpl.correctOutcomeForAdmin()`, `SpaSessionStatus.canCorrectTo()`, `SpaOutcome`, cột `outcome_*`                                                                                                                                                       | —                                                       | ADR-M3-001                       |
| Q27                           | Quyết định chủ Module 3 (gói B)              | Therapist / Admin huỷ đến hết giờ kết thúc; đổi therapist; nhãn trung tính cho khách                                                                                                                           | `SpaBookingEngine.cancel()` / `.reassignTherapist()`, `SpaCancelInfo`, `TherapistSessionServiceImpl.cancelByTherapist()` / `.cancelForAdmin()`, cột `cancelled_*`, `cancel_*`                                                                                                                                                                                                        | GDPR Art. 5.1(c)                                         | ADR-M3-001, ADR-M3-005           |
| Q28                           | Quyết định chủ Module 3 (gói C)              | Lễ tân đặt buổi trong gói                                                                                                                                                                                            | `ExtraSpaBookingRequest.mode`, `ReceptionSpaServiceImpl.bookExtraSession()`                                                                                                                                                                                                                                                                                                                     | —                                                       | ADR-M3-006                       |
| Q29                           | Quyết định chủ Module 3                       | Admin vào theo vai trò, kiểm lại quyền Admin trong SQL                                                                                                                                                                | `SpaAccessFilter`, `SpaSessionDao.requireAdminAccess()`                                                                                                                                                                                                                                                                                                                                         | GDPR Art. 5.1(c)                                         | ADR-M3-003                       |
| Q30                           | Quyết định chủ Module 3                       | Therapist chỉ ghi Completed khi quá 50% thời lượng; No-Show từ giờ bắt đầu; lễ tân / Admin không đổi                                                                                                        | `SpaDemoConfig.canComplete()`, `TherapistSessionServiceImpl.markSessionStatus()`, `SpaMapper.toTherapist()`                                                                                                                                                                                                                                                                                   | —                                                       | —                               |
| Q31 | Quyết định chủ Module 3 | Khách tự đặt tối đa 3 buổi / người / ngày; tự huỷ tối đa `max(2, 1 × số người)` / phòng / ngày; lễ tân / therapist / Admin không bị giới hạn; hộp xác nhận kèm số lần còn lại | `SpaSchedulingPolicy.maxSessionsPerDay()` / `.guestCancelQuota()`, `SpaBookingEngine.requireGuestDailySessionLimit()` → `M3-024`, `.requireGuestCancelQuota()` → `M3-025`, `SpaSessionDaoImpl` (`Q-DAY-COUNT`, `Q-GUEST-CANCEL-COUNT`), `SpaSessionServiceImpl.guestSessionsLeftOnDate()` / `.guestCancelsLeftToday()`, `ItineraryServlet` | BR-11 (chống lạm dụng, §4.5 LH-1) | ADR-M3-001 |
| Q32 | Quyết định chủ Module 3 | Chỉ ghép tên khai với tài khoản khi tên đó khai đúng một lần; hai người trùng tên không bị gộp | `RoomPeople.of()`, `RoomPeople.declaredOnce()` | GDPR Art. 5.1(c) (hồ sơ sức khoẻ không dồn vào người khác) | ADR-M3-007 |

---

## 3. Architecture Decision Records

> ADR-001 (MVC + Service + DAO, 4 layer) đã được chấp nhận ở cấp dự án — xem `03-Design/ADR-001_MVC-Pattern.md`. Mười ADR dưới đây là quyết định riêng của Module 3, không thay thế ADR-001. So với bản 001: ADR-M3-001, -002, -003, -005, -006, -007 được sửa theo Q3–Q11. Bản 003 sửa ADR-M3-001…007 theo code (Q11, Q14–Q24) và thêm ADR-M3-008 (phòng đôi), ADR-M3-009 (credit theo phạm vi dòng gói), ADR-M3-010 (hạ tầng riêng và song ngữ của Module 3).

### ADR-M3-001 — Khoá tài nguyên bằng UPDLOCK trên dòng cha, theo thứ tự cố định

| Field                | Value                                    |
| -------------------- | ---------------------------------------- |
| **Status**     | `Proposed` *(chờ Team Lead duyệt)* |
| **Deciders**   | Võ Quang Trường                       |
| **Date**       | 2026-10-06 (sửa 2026-10-12, 2026-11-01) |
| **Supersedes** | ADR-M3-001 của bản 001                 |

#### Bối cảnh

BR-01 yêu cầu "database transaction must lock both resources simultaneously". Trong `resort.sql`, bảng `spa_session` **không có** ràng buộc nào chống chồng lấn thời gian. Một `UNIQUE (therapist_account_id, start_time)` cũng không đủ: phiên 60 phút lúc 10:00 và phiên 90 phút lúc 10:30 chồng lấn nhau nhưng khác `start_time`.

Kịch bản lỗi cần chặn:

1. Guest A và Guest B cùng bấm "Xác nhận" cho Therapist T1 lúc 14:00. Cả hai request cùng `SELECT` thấy T1 rảnh, rồi cùng `INSERT`. T1 có hai khách cùng giờ.
2. Hai thành viên cùng phòng, phòng còn **1** buổi trong gói. Cả hai cùng đếm thấy "còn 1", rồi cùng đặt. Phòng dùng quá hạn mức (D3).

Module 3 có **tám** thao tác ghi lên lịch: đặt buổi trong gói (UC11), đặt buổi trả phí (UC11 – mở rộng), lễ tân đặt buổi — trả phí hoặc trong gói (UC15, Q28), đổi lịch (AF11-2), huỷ buổi (khách, lễ tân, therapist, Admin — Q27), đổi therapist (Q27), đóng buổi `Completed` / `No-Show` (therapist, lễ tân, Admin — Q26) và Admin hiệu chỉnh kết quả đã đóng (Q26). Các thao tác đặt, đổi lịch, huỷ, đổi therapist và hiệu chỉnh → `Cancelled` theo cùng một giao thức khoá (`room_booking → spa_session → folio (buổi trả phí) → account therapist → treatment_room`). Đóng buổi và hiệu chỉnh `Completed` ↔ `No-Show` chỉ đổi cột của **một** dòng bằng một câu `UPDATE` có CAS cùng audit trong cùng transaction, không đụng tài nguyên khác nên không cần chuỗi khoá.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                                 | Ưu điểm                                                                                                                                                                                                                                               | Nhược điểm                                                                                                                              |
| ------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| A            | Kiểm tra rảnh rồi `INSERT`, không khoá (READ COMMITTED mặc định)                                                                                                              | + Đơn giản nhất                                                                                                                                                                                                                                      | − Đúng hai kịch bản lỗi ở trên                                                                                                      |
| B            | `SERIALIZABLE` + `WITH (UPDLOCK, HOLDLOCK)` trên câu `SELECT` chồng lấn của `spa_session`                                                                                  | + Khoá dải khoá (key-range) đúng nghĩa đen của BR-01                                                                                                                                                                                             | − Hai transaction cùng giữ range-lock rồi cùng `INSERT` dễ **deadlock**                                                       |
| C            | Trong cùng transaction, `SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)` lên **dòng cha** của từng tài nguyên theo thứ tự cố định, rồi kiểm tra lại, rồi mới ghi | + Mọi request chạm cùng therapist / cùng phòng / cùng hạn mức phòng / cùng người nhận đều xếp hàng tại dòng cha → hết race+ Thứ tự cố định → không có vòng chờ giữa các request của Module 3+ Không cần đổi schema | − Mọi đường ghi lên `spa_session` **bắt buộc** đi qua `SpaBookingEngine`. Ai viết `INSERT` thẳng là phá giao thức |
| D            | Trigger `INSTEAD OF INSERT` kiểm tra chồng lấn                                                                                                                                     | + Chặn cả đường ghi ngoài ứng dụng                                                                                                                                                                                                               | − Logic nghiệp vụ nằm ngoài Service, trái ADR-001                                                                                     |

#### Quyết định

Chọn **Phương án C**. Giao thức khoá cho mọi thao tác ghi lịch, cài trong `SpaBookingEngine` (lớp package-private của `com.grandhaven.service.impl`):

```
BEGIN TRAN (READ COMMITTED); SET LOCK_TIMEOUT <spa.lock.timeoutMs = 5000>
  1. room_booking   WITH (UPDLOCK, HOLDLOCK, ROWLOCK)   -- han muc credit dung chung (D3) + pham vi folio
  2. spa_session    WITH (UPDLOCK, HOLDLOCK, ROWLOCK)   -- CHI khi doi lich / huy (dong cua chinh buoi do)
  3. guest_profile  WITH (UPDLOCK, HOLDLOCK, ROWLOCK)   -- nguoi nhan tri lieu (L16)
  4. account        WITH (UPDLOCK, HOLDLOCK, ROWLOCK)   -- therapist + xac minh role 'Spa Therapist'
  5. treatment_room WITH (UPDLOCK, HOLDLOCK, ROWLOCK)   -- thu tung phong ung vien theo treatment_room_id TANG DAN
  6. Kiem tra lai duoi khoa: credit (buoi trong goi) / het credit (buoi tra phi), ca lam, chong lan therapist, phong, nguoi nhan
  7. Ghi: spa_session → (neu is_extra = 1) folio WITH (UPDLOCK) → folio_line_item → audit_log
COMMIT;  finally: SET LOCK_TIMEOUT -1, setAutoCommit(true), seclose
```

- Huỷ buổi chỉ cần bước 1, 2 rồi ghi (không khoá therapist / phòng vì huỷ chỉ giải phóng tài nguyên).
- *(v3.0)* Người nhận là **khách chỉ có tên** (`recipient_declaration_id`, L16): bỏ qua bước 3 vì không có dòng `guest_profile` để khoá. Mọi buổi của người đó thuộc cùng `room_booking` đã khoá ở bước 1 nên các lần đặt vẫn tuần tự. Chồng lấn của người nhận kiểm tra bằng `existsOverlapForDeclaration` (Q-OVL-D) thay cho `existsOverlapForRecipient`.
- *(v3.0)* Bước 5 kiểm tra phòng bằng `SpaSessionDao.isRoomAvailable()`: đọc các buổi đang chồng lấn của phòng (Q-ROOM-OVERLAPS) rồi áp `RoomSharing.fits()` — phòng 1 chỗ giống hệt kiểm tra chồng lấn cũ; phòng nhiều chỗ theo ADR-M3-008.
- *(v3.8, Q14)* **Massage đôi** khoá bằng `SpaBookingEngine.lockAndValidatePair()` theo cùng thứ tự: `room_booking` **một lần** cho cả cặp → (đổi lịch) **hai** `spa_session` của cặp → hai `guest_profile` theo khoá tăng dần (bỏ qua khách chỉ có tên) → hai therapist theo `account_id` tăng dần → phòng đôi (`capacity ≥ 2`) theo id tăng dần, chỉ nhận phòng **trống hẳn** trong khung giờ (`Q-ROOM-OVERLAP-IDS` trả rỗng, hoặc chỉ gồm chính hai buổi cũ của cặp khi đổi lịch). Kiểm tra dưới khoá: hạn mức còn **2** buổi (đặt mới), ca làm và chồng lấn của **từng** therapist và **từng** người nhận. Huỷ: sau bước 2 tìm buổi còn lại của cặp (`Q-COUPLE-PARTNER`), khoá nó (vẫn là bước 2) rồi huỷ cả hai trong cùng transaction.
- Bước 5: Service giữ khoá trên các phòng đã thử (tăng dần) cho tới cuối transaction. Không bao giờ khoá phòng có id nhỏ hơn phòng đang giữ.
- Therapist được khách nhìn thấy tên trên màn hình chọn giờ (UC11 bước 5), nên nếu therapist đó vừa bận thì **không** tự đổi sang người khác → `M3-007`. Phòng thì được tự chọn phòng phù hợp khác.
- Lỗi SQL Server `1205` (deadlock victim) hoặc `1222` (lock timeout) → rollback, trả `M3-007` "Slot vừa được đặt, vui lòng chọn slot khác". Không tự thử lại trong v1.0 để hành vi dễ đoán.
- Bản 001 có bước dọn phiên giữ chỗ hết hạn chạy ở đầu mỗi transaction đặt lịch, trái thứ tự khoá. Bản 002 **không còn** bước này vì đã bỏ thanh toán online (Q4).

#### Hệ quả

**Tích cực:**

- BR-01 và D3 có **một** chỗ duy nhất để audit: `SpaBookingEngine.lockAndValidate()`.
- Hai request khác phòng villa, khác therapist, khác phòng trị liệu chạy song song không chờ nhau.
- TC-INT-001, TC-INT-002, TC-INT-003 kiểm chứng bằng `CountDownLatch` với N luồng.

**Tiêu cực / Trade-offs:**

- Module khác muốn tạo `spa_session` phải gọi Service của Module 3. `SpaSessionDao.insert()` có Javadoc cảnh báo "chỉ gọi từ `SpaBookingEngine`"; checklist §11.4 rà bằng `grep`.
- Module 5 khi checkout cần khoá cả `room_booking` và `folio` thì phải khoá **`room_booking` trước `folio`** (cùng thứ tự với Module 3). Nếu ngược thứ tự, deadlock vẫn được SQL Server phá (lỗi 1205) nhưng một bên bị huỷ. Cần thống nhất với chủ Module 5 (DEP-M3-9).

**Compliance Impact:** Không ảnh hưởng dữ liệu cá nhân. Bảo đảm toàn vẹn nghiệp vụ (BR-01, BR-02).

---

### ADR-M3-002 — Tính slot trong bộ nhớ bằng lớp thuần `SpaSlotFinder`

| Field              | Value                                    |
| ------------------ | ---------------------------------------- |
| **Status**   | `Proposed`                             |
| **Deciders** | Võ Quang Trường                       |
| **Date**     | 2026-10-06 (sửa 2026-10-12, 2026-11-01) |

#### Bối cảnh

UC12 cần trả về **danh sách khung giờ** trong một ngày, mỗi khung có một therapist và một phòng cùng rảnh, đồng thời phải biết **vì sao** danh sách rỗng (EF12-1, EF12-2, EF12-3). Đây là phần dễ sai nhất về biên thời gian (phiên kết thúc 11:00 có chặn phiên bắt đầu 11:00 không? buổi 90 phút bắt đầu 12:15 có nằm trong ca 09:00–13:30 không?).

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                 | Ưu điểm                                                                                           | Nhược điểm                                                                            |
| ------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| A            | Một câu SQL lớn sinh lưới giờ bằng CTE rồi `NOT EXISTS` hai chiều                                                                                            | + Ít round-trip                                                                                     | − Khó đọc, khó unit test (phải có DB), khó trả lý do rỗng                      |
| B            | Đọc dữ liệu thô của ngày (ca làm, phiên đang chiếm chỗ, phòng) bằng 3–4 câu SQL đơn giản; tính lưới giờ trong lớp Java thuần `SpaSlotFinder` | + Unit test không cần DB+ Biên thời gian kiểm soát bằng test BVA+ Trả lý do rỗng dễ dàng | − Thêm 1 lớp. Dữ liệu một ngày nhỏ (≤ 20 therapist, ≤ 10 phòng, ≤ 200 phiên) |

#### Quyết định

Chọn **Phương án B**. `SpaSlotFinder` là lớp **thuần** (không import `java.sql.*`, không gọi DAO), đặt trong `com.grandhaven.service.impl`. Quy tắc:

- Khung giờ ứng viên bắt đầu từ `spa.openTime` (09:00), bước `spa.slot.stepMinutes` (15), độ dài = `spa_service.duration_minutes`, và phải kết thúc trước hoặc đúng `spa.closeTime` (22:00). Giá trị lấy từ `web.xml`; thiếu tham số thì dùng mặc định của code 08:00 / 30 / 22:00.
- Hai khoảng `[s1, e1)` và `[s2, e2)` **chồng lấn** khi `s1 < e2 AND s2 < e1`. Phiên kết thúc 11:00 **không** chặn phiên bắt đầu 11:00.
- Therapist rảnh cho khung `[t, t+d)` khi có **một** ca `is_available = 1` thoả `ca.start_time <= t AND t+d <= ca.end_time` (buổi nằm trọn trong một ca — Q11) và không có phiên **đang chiếm chỗ** nào của therapist đó chồng lấn với `[t − nghỉ, t + d + nghỉ)`, `nghỉ = spa.therapist.breakMinutes` (15 — Q12). Nói cách khác, giữa hai buổi liền nhau của cùng therapist luôn có ít nhất 15 phút giải lao; buổi đầu ca và cuối ca không cần nghỉ thêm. Phòng và người nhận vẫn dùng chồng lấn thường (không nới). Ví dụ buổi 90 phút lúc 12:15 kết thúc 13:45, vượt ca 1 (hết 13:30), còn ca 2 (13:00–17:30) thì bắt đầu sau 12:15 → không therapist nào nhận khung 12:15; khung 12:00 (kết thúc 13:30) thì therapist ca 1 nhận được.
- "Đang chiếm chỗ" (L4) = `session_status = 'Scheduled'`. DAO lọc sẵn, `SpaSlotFinder` chỉ nhận danh sách đã lọc. Khi đổi lịch, DAO loại chính buổi đang đổi (`excludeSessionId`, L22).
- Phòng rảnh khi `room_type` khớp `category` (ADR-M3-004), `status <> 'Maintenance'` và `RoomSharing.fits(capacity, các buổi chồng lấn, roomBookingId, spaServiceId, start, end)` trả `true`: phòng 1 chỗ không nhận thêm buổi nào đang chồng lấn (I4); phòng nhiều chỗ (`capacity > 1`, hiện chỉ `Serenity Suite`) nhận thêm buổi khi còn chỗ và mọi buổi chồng lấn cùng dịch vụ, cùng giờ bắt đầu – kết thúc, cùng `room_booking` (ADR-M3-008). Số chỗ của một khung giờ trong một hạng mục = min(số therapist rảnh, số phòng đúng hạng mục còn nhận được buổi).
- *(v3.8, Q14)* **Massage đôi** (`SlotFinderInput.partnerRecipientId ≠ 0`): mỗi khung cần **hai** therapist rảnh và **một phòng đôi trống hẳn** (`countFreeCoupleRooms`, không dùng `RoomSharing`); một trong hai người đã có buổi chồng giờ → khung `YOUR_BOOKING`; khung gợi ý mang therapist của cả hai người (`SlotDto.bookablePair`, giá trị chọn `"<start>|<therapist 1>|<therapist 2>"`). Không đủ hai therapist → `NO_THERAPIST`; không có phòng `capacity ≥ 2` → `NO_ROOM`.
- Bỏ khung mà **người nhận** đã có phiên đang chiếm chỗ chồng lấn, và khung bắt đầu trước `now + spa.minLeadMinutes` (60).
- Chọn therapist theo thứ tự: người được khách chọn trước (nếu có) → ít phiên nhất trong ngày → nếu vẫn hoà nhau: **xoay vòng theo thứ tự khung** — xếp nhóm hoà theo `account_id` tăng dần, khung thứ *k* trên lưới (đếm từ `spa.openTime`, bắt đầu từ 0) lấy người thứ *k* mod (số người hoà). Nhờ vậy các khung liền nhau gợi ý những therapist khác nhau ngay cả khi chưa ai có phiên, và buổi được chia đều cho các therapist đang trong ca (24 người, khoảng 8 người / ca — `resort.sql`). Bản 2.2 trước đó lấy `account_id` nhỏ nhất khi hoà, nên ngày chưa có phiên nào mọi khung của một ca đều hiện cùng một người. Chọn phòng theo `treatment_room_id` nhỏ nhất.
- Q13: ngoài các khung chọn được, kết quả còn trả **lưới hiển thị** (`entries`) gồm mọi khung có ít nhất một ca phủ trọn, sau giờ đặt sớm nhất: còn ≥ 2 chỗ → `AVAILABLE`, 1 chỗ → `LAST_ONE`, 0 chỗ → `FULL`, người nhận bận → `YOUR_BOOKING`. Khung không chọn được không gắn therapist. Lý do rỗng bên dưới vẫn tính như cũ (chỉ dựa trên khung chọn được).
- Lý do rỗng: không therapist nào rảnh ở bất kỳ khung nào → `NO_THERAPIST`; có therapist nhưng không phòng nào rảnh ở bất kỳ khung nào → `NO_ROOM`; có ở một số khung nhưng không khung nào có đủ cả hai → `NO_PAIR`. Không có ca làm nào trong ngày cũng là `NO_THERAPIST`.

**Nguồn của các tham số:**

| Tham số                             | Giá trị                                | Nguồn                                                                                                                            |
| ------------------------------------ | ---------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| `spa.openTime` / `spa.closeTime` | 09:00 / 22:00                            | Quyết định nhóm Q11 (sửa 2026-10-25); `web.xml`. Mặc định code 08:00 / 22:00                                            |
| Ca làm                              | 09:00–13:30, 13:00–17:30, 17:00–22:00 | Quyết định nhóm Q11; dữ liệu `resort.sql` mục 5b                                                                         |
| `spa.slot.stepMinutes`             | 15                                       | Quyết định nhóm 2026-10-25 (lưới đủ mịn cho dịch vụ 30/45/60/75/90 phút trong seed); `web.xml`. Mặc định code 30 |
| `spa.minLeadMinutes`               | 60                                       | Quy ước kỹ thuật của Module 3 (để therapist và phòng kịp chuẩn bị; Figma 23 dặn khách "đến sớm 30 phút")        |
| `spa.suggest.days`                 | 3                                        | Quy ước kỹ thuật của Module 3 (AF11-1 "suggest alternative dates" không nêu số ngày)                                     |
| Hạn huỷ / đổi lịch              | còn **hơn** 24 giờ              | Quyết định nhóm Q10; AD 3.3 "More Than 24 Hours Left?"; UC Spec AF11-2                                                        |

Kết quả của `SpaSlotFinder` chỉ là **gợi ý**. Quyết định cuối cùng luôn được kiểm tra lại dưới khoá theo ADR-M3-001.

#### Hệ quả

**Tích cực:** TC-UNIT-001…009 chạy dưới 1 giây, không cần SQL Server.

**Tiêu cực / Trade-offs:** Danh sách slot có thể "cũ" vài giây khi khách bấm xác nhận → đã có EF11-1 xử lý. Chưa có thời gian dọn phòng giữa hai buổi liên tiếp (**GAP-M3-11**, cần thống nhất với Module 6).

---

### ADR-M3-003 — Lọc dữ liệu sức khoẻ cho therapist tại tầng SQL, theo loại dữ liệu, người nhận và phân công

| Field              | Value                                    |
| ------------------ | ---------------------------------------- |
| **Status**   | `Proposed`                             |
| **Deciders** | Võ Quang Trường                       |
| **Date**     | 2026-10-06 (sửa 2026-10-12, 2026-11-01) |

#### Bối cảnh

BR-03: "Therapists see only physical treatment health data". `health_profile` chứa cả `FOOD_ALLERGY`, `PHYSICAL_CONDITION`, `DIETARY_PREFERENCE` trong một bảng. Ngoài lọc theo **loại**, còn hai chiều nữa:

1. Therapist T1 không được xem hồ sơ của khách đang đặt với T2 ("health notes of **assigned** guests").
2. Người đặt phòng (`booking.guest_profile_id`) và người được trị liệu có thể **khác nhau** (L16). Join theo người đặt phòng là cho therapist xem nhầm hồ sơ của người khác.

Ngoài ra ADR-001 quy tắc 9 yêu cầu việc đọc dữ liệu sức khoẻ và dòng `audit_log` ghi nhận việc đọc phải nằm trên **cùng connection, cùng transaction**.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                                          | Ưu điểm                                                                          | Nhược điểm                                                                                             |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| A            | Đọc toàn bộ hồ sơ của khách, lọc trong JSP                                                                                                                                              | + Dễ                                                                               | − Dữ liệu cấm đã rời DB. Vi phạm BR-03                                                             |
| B            | Lọc `data_category` ở SQL, kiểm tra phân công ở Service                                                                                                                                  | + Tách bạch                                                                       | − Nếu Service quên kiểm tra, DAO vẫn trả hồ sơ của khách bất kỳ khi biết `guest_profile_id` |
| C            | Một câu SQL duy nhất nhận `(session_id, therapist_account_id, ngày của buổi)`, đi từ `spa_session` sang **người nhận**, lọc loại dữ liệu + consent + xoá mềm + ngày | + Không có cách gọi DAO nào trả hồ sơ ngoài phạm vi+ Một chỗ để audit | − Method DAO gắn chặt ngữ cảnh therapist — đây là chủ ý                                         |

#### Quyết định

Chọn **Phương án C**. Therapist đọc `health_profile` qua đúng hai method (nằm trong `spa/support/dao/HealthProfileDao` của Module 3 — DEP-M3-7, Q24), đều nhận `Connection` để Service ghi audit cùng transaction:

```sql
-- Q-HEALTH (HealthProfileDao.findPhysicalForTherapist(Connection, sessionId, therapistAccountId, sessionDate))
SELECT hp.health_profile_id, hp.condition_name, hp.severity, hp.notes_encrypted
FROM   spa_session ss
JOIN   health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id     -- L16: nguoi nhan la tai khoan
                          OR hp.declaration_id   = ss.recipient_declaration_id)      --      hoac khach chi co ten (ho so nhap ho)
WHERE  ss.session_id           = ?
  AND  ss.therapist_account_id = ?                          -- BR-03: chi nguoi minh tri lieu
  AND  ss.session_date         = ?                          -- ngay cua chinh buoi do (Service truyen row.sessionDate)
  AND  ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')
  AND  hp.data_category        = N'PHYSICAL_CONDITION'      -- BR-03 / Data BR #3: chi du lieu the chat
  AND  hp.consent_given        = 1                          -- Data BR #2: da chia se voi spa
  AND  hp.is_deleted           = 0                          -- Data BR #4
ORDER BY hp.health_profile_id;

-- Q-HEALTH-UNCONSENTED (HealthProfileDao.countUnconsentedPhysicalForTherapist) — chi tra SO LUONG, khong tra noi dung
SELECT COUNT(*)
FROM   spa_session ss
JOIN   health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id
                          OR hp.declaration_id   = ss.recipient_declaration_id)
WHERE  ss.session_id = ? AND ss.therapist_account_id = ? AND ss.session_date = ?
  AND  hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 0 AND hp.is_deleted = 0;

-- Q-HEALTH-ADMIN / Q-HEALTH-UNCONSENTED-ADMIN (findPhysicalForAdmin, countUnconsentedPhysicalForAdmin) — Q22:
--   giong hai cau tren nhung KHONG co dieu kien therapist_account_id; chi goi tu getSessionDetailForAdmin()
```

- Bản ghi chưa đồng ý **không bao giờ** rời database dưới dạng nội dung; Q-HEALTH-UNCONSENTED chỉ trả số lượng. Nhờ vậy màn hình phân biệt được "khách chưa khai báo" (`NONE`) và "khách có khai báo nhưng chưa đồng ý chia sẻ" (`NOT_CONSENTED`) — sửa lỗi hiển thị gây hiểu nhầm của bản 001.
- Cấm `SELECT *` trên `health_profile` trong Module 3. Cấm join `health_profile` qua `booking.guest_profile_id` (người đặt phòng không phải người nhận).
- *(sửa ở v3.0 — bản 2.x giới hạn `session_date = hôm nay`)* Therapist xem được chi tiết **mọi buổi được phân công** để chuẩn bị trước (Q20). Data Minimisation vẫn giữ ở ba lớp: chỉ buổi của chính therapist, chỉ `PHYSICAL_CONDITION`, chỉ bản ghi đã chia sẻ và chưa xoá. Tham số ngày là ngày của chính buổi, nên không ghép được hồ sơ với buổi khác.
- **Admin (Q22, sửa bởi Q29):** qua `getSessionDetailForAdmin()`. Admin vào theo **vai trò** (`SpaAccessFilter` cho `MANAGER`, Servlet dùng `user.isManager()`; `embed=admin` chỉ là khung nhúng) và Service kiểm lại quyền Admin trong SQL (`requireAdminAccess`, sai → `M3-004`). Cùng điều kiện loại dữ liệu, consent, xoá mềm, ngày của buổi, nhưng không lọc theo therapist. Mỗi lần xem ghi `audit_log` `READ` với `entity_affected = 'spa_session#<id>'`, `details.event = AdminSpaSessionAccessed`. Đây là ngoại lệ có chủ ý của BR-03, nằm ngoài tầm kiểm soát của therapist và lễ tân.
- *(v3.2, Q27)* Lý do huỷ của therapist là **mã cố định**; ghi chú riêng tuỳ chọn (`cancel_note`) mã hoá bằng `SpaCrypto` như `notes`, **không** đi vào `audit_log` (chỉ cờ `hasTherapistNote`) và không có truy vấn nào của khách / lễ tân đọc cột này. Khách chỉ thấy nhãn trung tính (`SpaCancelInfo.forGuest()`), không thấy mã lý do. Hiện chưa có màn hình nào đọc lại `cancel_note` cho therapist / Admin — cột được ghi sẵn để dùng sau.
- Mỗi lần đọc ghi một dòng `audit_log` (`action = 'READ'`, `entity_affected = 'health_profile'`) **trên cùng connection, trước COMMIT**; `details` chỉ có `sessionId` và số bản ghi đã hiển thị, **không** có nội dung hồ sơ. Ghi audit lỗi → rollback, không trả dữ liệu.
- `notes_encrypted` = `NULL` hoặc `''` → không có ghi chú, không gọi `decrypt` (L24).

#### Hệ quả

**Tích cực:** Therapist đoán `session_id` của người khác chỉ nhận danh sách rỗng, và `SpaSessionDao.findByIdAndTherapist()` trả `null` → `M3-003` ở tầng Service.

**Tiêu cực / Trade-offs:** Không tái dùng câu SQL với Module 4 (bếp). Chung câu SQL nghĩa là chung rủi ro.

**Compliance Impact:** Đáp ứng GDPR Art. 5.1(c) và NĐ 356/2025 (chỉ xử lý dữ liệu khi có đồng ý, chỉ đúng phạm vi cần).

---

### ADR-M3-004 — Quy ước khớp phòng với dịch vụ bằng `room_type = category`

| Field              | Value                                                                  |
| ------------------ | ---------------------------------------------------------------------- |
| **Status**   | `Proposed` *(cần chủ Module 1 — master data UC04 — đồng ý)* |
| **Deciders** | Võ Quang Trường                                                     |
| **Date**     | 2026-10-06                                                             |

**Bối cảnh:** L2 — schema không có bảng nối phòng ↔ dịch vụ. Không thể để mọi phòng nhận mọi dịch vụ (phòng facial không có giường massage).

**Quyết định:** Dùng quy ước dữ liệu, **không đổi schema**: phòng phù hợp khi `UPPER(treatment_room.room_type) = UPPER(spa_service.category)`. Bộ giá trị đang dùng trong seed: `Massage Therapy`, `Body Treatment`, `Facial Care`, `Couples Therapy`. UC04 (Module 1) nên dùng dropdown thay vì ô nhập tự do cho hai cột này.

**Hệ quả:** Nếu master data nhập lệch (vd `Massage` và `Massages`), dịch vụ đó luôn trả `NO_ROOM`. Câu Q-V6 ở §14.1 phát hiện sớm *(v3.0: `resort.sql` không còn kiểm tra 51010 cho việc này)*. Seed hiện tại: **11 phòng** — `Massage Therapy` 5 (Lotus, Orchid, Camellia, Magnolia, Lavender), `Body Treatment` 3 (Bamboo, Frangipani, Sandalwood), `Facial Care` 2 (Jasmine, Lily), `Couples Therapy` 1 (`Serenity Suite`, 2 chỗ — ADR-M3-008) — xem bảng dữ liệu mẫu §5.

---

### ADR-M3-005 — Mã hoá `spa_session.notes`; inject `Clock` và DAO qua constructor để test

| Field              | Value                                    |
| ------------------ | ---------------------------------------- |
| **Status**   | `Proposed`                             |
| **Deciders** | Võ Quang Trường                       |
| **Date**     | 2026-10-06 (sửa 2026-10-12, 2026-11-01) |

#### Bối cảnh

1. Figma 21 cho khách nhập ghi chú như "Prefer gentle pressure around lower back" — đây là **ghi chú y tế** theo Data BR #5. Cột `spa_session.notes` là `NVARCHAR(MAX)` thường.
2. Nhiều rule phụ thuộc thời gian hiện tại (hạn 24h, lead time, chưa tới giờ thì chưa được đánh dấu). Service gọi `LocalDateTime.now()` trực tiếp thì test không lặp lại được.
3. ADR-001 cho phép tạo Service/DAO bằng `new`. Unit test cần thay DAO bằng mock.

#### Quyết định

- *(sửa ở v3.0)* Service mã hoá `notes` bằng `SpaCrypto.encrypt()` (AES-256-GCM, dạng `"v1:" + Base64(iv ‖ ciphertext ‖ tag)`, khoá biến môi trường `GH_DATA_KEY`; chưa đặt thì dùng khoá dev cố định) **trước** khi truyền xuống DAO; chỉ giải mã trong `TherapistSessionServiceImpl` (`getSessionDetail()`, `getSessionDetailForAdmin()`). `SpaCrypto.decrypt()` đọc được cả chuỗi **không** tiền tố `v1:` bằng `EncryptionUtil.decrypt()` của Module 1 (khoá `AES_SECRET_KEY`) — nhờ vậy hồ sơ sức khoẻ do Module 1 ghi vẫn giải mã được. Lỗi giải mã → `SpaCryptoException` → `M3-017`. Lễ tân không nhập và không thấy cột này. Độ dài tối đa bản rõ: 500 ký tự. Chuỗi rỗng / chỉ khoảng trắng → lưu `NULL`. Khi đọc, `NULL` hoặc `''` → không có ghi chú.
- *(sửa ở v3.0)* Mỗi `*ServiceImpl` chỉ có constructor **package-private** nhận DAO + `Clock` + `SpaSchedulingPolicy`. `SpaServiceFactory.create()` lắp ráp Service với DAO JDBC thật và `Clock` hệ thống; `SpaStartupListener` gọi `SpaComponents.get(ServletContext)` khi ứng dụng khởi động (cấu hình `web.xml` sai thì báo lỗi ngay lúc khởi động); Servlet và Filter lấy Service qua `SpaComponents.get(...)`. Test lắp ráp Service với bản giả. Không dùng framework DI.

#### Hệ quả

Unit test dùng `Clock.fixed(...)` và **bản giả viết tay** (`FakeSpaDb` cài các DAO trong bộ nhớ), không dùng Mockito, không cần SQL Server. Thư viện test: JUnit 5.6 (`test/lib`).

---

### ADR-M3-006 — Buổi trả phí: Module 3 chỉ ghi nhận phí; cộng vào phòng hoặc trả tại quầy

| Field                | Value                                                                                                  |
| -------------------- | ------------------------------------------------------------------------------------------------------ |
| **Status**     | `Proposed` *(cần chủ Module 5 xác nhận cách đọc phí — DEP-M3-9)*                          |
| **Deciders**   | Giảng viên (D4); nhóm (Q3, Q4 — 2026-10-12; Q6 — 2026-10-12, sửa 2026-10-14); Võ Quang Trường |
| **Date**       | 2026-10-06 (viết lại 2026-10-12, sửa Q6 2026-10-14)                                                 |
| **Supersedes** | ADR-M3-006 của bản 001 (có thanh toán online, ghi `payment`)                                     |

#### Bối cảnh

Buổi trả phí (`is_extra = 1`) phát sinh ở hai nơi: khách tự đặt (UC11 – mở rộng, AD 3.1 + 3.2) và lễ tân đặt (UC15, AD 3.7). Cả hai đặt được bất cứ lúc nào trong kỳ lưu trú; chỉ bị chặn khi dịch vụ đó vẫn còn đặt được trong gói, để khách không trả tiền cho buổi được miễn phí (Q6, sửa 2026-10-14 — bản 2.0 chỉ cho đặt khi phòng đã hết buổi trong gói). Giảng viên cho phép **cộng vào phòng** (không cần người đặt phòng duyệt — D4) hoặc **trả lúc dùng dịch vụ**. Nhóm chốt: **bỏ thanh toán online** (Q4) và **chỉ Module 5 tính / thu tiền** (Q3). BR-02 chặn check-out khi còn dịch vụ chưa xong; BR-07 Module 5 gom phí theo `room_booking_id`.

> *(v3.2, Q28)* Phần ADR này chỉ bàn về buổi **trả phí**. Lễ tân từ v3.2 còn đặt được buổi **trong gói** (`mode=INCLUDED`): dùng chung hạn mức và chuỗi khoá với UC11, **không** có dòng `folio_line_item`, hết hạn mức thì báo `M3-005` / `M3-006` chứ không tự chuyển sang tính phí. Khi huỷ bất kỳ buổi trả phí nào (kể cả do therapist / Admin huỷ hoặc Admin hiệu chỉnh → `Cancelled`) vẫn ghi dòng phí âm cùng transaction.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                                  | Ưu điểm                                                                             | Nhược điểm                                                                                                            |
| ------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------- |
| A            | Chỉ ghi `spa_session.charge_amount`, Module 5 tự đọc `spa_session` để tính                                                                                                    | Module 3 ghi ít nhất                                                                 | Module 5 phải biết cấu trúc từng module; trái cách M4, M6 đang làm (ghi `folio_line_item`); dễ tính hai lần |
| B            | Ghi `spa_session` + **một** dòng `folio_line_item` trong cùng transaction; huỷ thì ghi dòng âm; Module 5 chỉ đọc `folio_line_item` và tự ghi `payment` khi thu | Một nguồn phí duy nhất cho mọi module; Module 3 không đụng tới tiền đã thu | Cần Module 5 đọc đúng `folio_line_item` (DEP-M3-9)                                                                 |

#### Quyết định

Chọn **B**. Giá luôn đọc từ `spa_service.price` trong DB lúc đặt và lưu vào `spa_session.charge_amount` (đóng băng giá). **Cấm** lấy giá hoặc tổng tiền từ request.

| Thao tác                                           | Ai                                                 | Các bước (một transaction)                                                                                                                                                                                                                                                                                                                                                                                                                                | Ghi chú                                                                                                                                                 |
| --------------------------------------------------- | -------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Đặt — `ROOM`** (cộng vào phòng)     | Khách hoặc lễ tân                              | Khoá theo ADR-M3-001 → kiểm tra dịch vụ **không** còn đặt được trong gói (Q6: thuộc gói, còn quota dịch vụ và phòng còn buổi → `M3-018`) → `INSERT spa_session (Scheduled, is_extra = 1, payment_mode = 'ROOM', charge_amount)` → khoá folio `Open` → `INSERT folio_line_item (charge_type = 'Extra Spa Session', amount = charge_amount, source_module = 'M3', description chứa "session #<id>")` → `audit_log` | Không có folio `Open` → rollback toàn bộ, `M3-011`                                                                                              |
| **Đặt — `PAY_AT_USE`** (trả tại quầy) | Khách hoặc lễ tân                              | Giống `ROOM`, chỉ khác `payment_mode = 'PAY_AT_USE'`                                                                                                                                                                                                                                                                                                                                                                                                   | Module 3 **không** thu tiền, **không** ghi `payment`. Khi khách đến dùng dịch vụ, Module 5 thu và ghi `payment (Point of Use)` |
| **Khách huỷ** buổi trả phí               | Người nhận hoặc tài khoản cùng phòng (Q18) | Chỉ khi còn > 24h (Q10). Khoá `room_booking` → khoá dòng `spa_session` → CAS `Scheduled → Cancelled` → khoá folio `Open` → `INSERT folio_line_item` **âm** (`amount = −charge_amount`, description `Huỷ spa: <service_name> - session #<id>`) → `audit_log`                                                                                                                                                              | Folio không còn `Open` → `M3-011`                                                                                                                 |
| **Lễ tân huỷ** buổi bất kỳ              | Lễ tân                                           | Buổi `Scheduled` chưa bắt đầu, bắt buộc nhập lý do (`spa.cancel.reasonMaxLength = 200`). Buổi trả phí → dòng âm như trên. Buổi trong gói → không có dòng phí, buổi được trả lại vào hạn mức (vì `Cancelled` không tính)                                                                                                                                                                                             | Không áp hạn 24h (dùng cho sự cố phía resort hoặc khách nhờ tại quầy)                                                                        |
| **Đổi lịch** buổi trả phí               | Khách                                             | Giữ nguyên `charge_amount` và dòng phí (L3)                                                                                                                                                                                                                                                                                                                                                                                                            | —                                                                                                                                                       |

- Dòng phí âm thay vì xoá dòng cũ: giữ lịch sử (ai đặt, ai huỷ) và Module 5 chỉ cần `SUM(amount)`.
- Nếu khách đã trả tại quầy cho buổi `PAY_AT_USE` rồi mới huỷ (hiếm, vì thường trả khi đến dùng): Module 3 vẫn ghi dòng âm; việc hoàn tiền mặt là của Module 5.

#### Hệ quả

- Không tồn tại trạng thái "đã đặt buổi trả phí nhưng chưa có dòng phí" (TC-INT-005).
- BR-02: Module 5 chặn check-out khi phòng còn buổi spa chưa xong — Module 5 tự kiểm tra bằng `FolioDaoImpl.hasPendingSpaOrders` (đọc `spa_session`, xét `Scheduled` và cả `Pending Payment` còn trong CHECK của DB). Module 3 không tạo trạng thái `Pending Payment`. `SpaSessionDao.countUnfinishedByRoomBooking()` vẫn có sẵn cho Module 5 nếu muốn dùng.
- Module 3 không cần `PaymentDao`, `PaymentGatewayClient`, `PaymentMethod`.

---

### ADR-M3-007 — Hạn mức buổi spa dùng chung theo `room_booking`; người nhận là người đang ở phòng

| Field              | Value                                                                   |
| ------------------ | ----------------------------------------------------------------------- |
| **Status**   | `Proposed`                                                            |
| **Deciders** | Giảng viên (D2, D3); nhóm (Q1, Q5, Q6, Q17–Q19); Võ Quang Trường |
| **Date**     | 2026-10-06 (sửa 2026-10-12, viết lại 2026-11-01)                     |

#### Bối cảnh

Một khách đặt phòng cho cả nhóm (ví dụ 5 người). Số buổi spa của gói **dùng chung cho cả phòng** (D3); AD 3.1 đã đổi bước kiểm tra thành "Check Remaining Room Credits (Shared by All Linked Accounts)". Thực tế vận hành (quyết định nhóm 2026-10-31): thường chỉ **một tài khoản** đặt và dùng dịch vụ cho cả phòng; các khách đi cùng chỉ có tên trong bản khai lưu trú lúc check-in. Bản 2.x chỉ cho tài khoản đã gắn phòng làm người nhận (Q5 cũ) nên khách đi cùng không có tài khoản không đặt spa được, và buổi luôn gán cho người đăng nhập — sai người khi therapist xem hồ sơ sức khoẻ, chặn trùng giờ sai người. Một tài khoản còn có thể có nhiều phòng Checked-In cùng lúc.

#### Các phương án đã xem xét

| Phương án | Mô tả                                                                                                                                                                      | Ưu điểm                                                                                      | Nhược điểm                                                                                                |
| ------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| A            | Hạn mức theo từng người                                                                                                                                                 | Công bằng giữa các khách                                                                   | Trái D3                                                                                                      |
| B            | Hạn mức theo `room_booking`; mọi người trong phòng cùng trừ vào một quỹ; khoá dòng `room_booking` khi trừ; người nhận chỉ là tài khoản (bản 2.x)   | Đúng D3; một chỗ khoá                                                                      | Khách không có tài khoản không dùng được spa; không đặt hộ được                              |
| C            | Như B, nhưng **người nhận là bất kỳ ai đang ở phòng** (theo bản khai lưu trú), lưu bằng một trong hai cột; tài khoản của phòng đặt hộ được | Đúng D3 và đúng vận hành; therapist thấy đúng hồ sơ của người được trị liệu | Thêm một cột và một khoá logic (`RecipientKey`); phụ thuộc chất lượng tên trong bản khai (L26) |

#### Quyết định

Chọn **C**.

- **Hạn mức của phòng** do `PackageCredits` tính từ gói của `room_booking` (Q15, ADR-M3-009): `includedTotal` và `quotaForService(S)`. `CreditCalculator.remaining(includedTotal, usedTotal, quotaForService, usedForService)` trả `CreditStatus(remainingTotal, remainingForService, includedBookable, paidAllowed)`, với `usedTotal = COUNT(spa_session của room_booking, is_extra = 0, session_status <> 'Cancelled')` (Q-CREDIT) và `usedForService` thêm `AND spa_service_id = ?` (Q-CREDIT-SVC). No-Show vẫn tính (L6).
- Buổi trong gói chỉ đặt được khi **cả hai** `remainingTotal > 0` và `remainingForService > 0` (L5). Dịch vụ trong gói đã hết hạn mức riêng nhưng phòng còn buổi → đặt trong gói trả `M3-006`, nhưng đặt trả phí dịch vụ đó được.
- Buổi trả phí dịch vụ S đặt được khi `includedBookable(S) = false`, với `includedBookable(S) = S thuộc gói ∧ remainingForService(S) > 0 ∧ remainingTotal > 0`; ngược lại `M3-018` (Q6).
- **Người nhận** = một người trong `RoomPeople.of(roomBookingId)` (Q19), biểu diễn bằng `RecipientKey` (dương = `guest_profile_id`, âm = `−declaration_id`). Khách tự đặt: mặc định là chính mình nếu mình đang ở phòng, chọn người khác bằng tham số `member` (Q18); lễ tân chọn trong cùng danh sách (Q21). Service **luôn** kiểm tra lại bằng `RoomPeople.contains()` → sai thì `M3-014`, không tìm slot, không ghi gì.
- **Phòng đang đặt**: tài khoản có một phòng Checked-In thì lấy phòng đó; có nhiều phòng thì khách chọn ở `/spa/stays` và gửi `stay` (Q17). `stay` chỉ là lựa chọn — `requireStay(guestProfileId, roomBookingId)` kiểm tra phòng còn Checked-In và tài khoản là người đặt hoặc thành viên (`isMemberOfStay`); sai → `M3-002`, cùng mã với "không có phòng" để không lộ phòng của người khác (chống IDOR). Có nhiều phòng mà không gửi `stay` → `M3-019`. Đổi lịch / huỷ lấy phòng **từ chính buổi**.
- **Xem / đổi / huỷ**: được khi tài khoản là người nhận hoặc là thành viên của phòng có buổi (`findSessionForMember`); người ngoài phòng nhận `M3-003` như "buổi không tồn tại". Người thao tác luôn ghi vào `audit_log` (`actorAccountId`).
- Lễ tân thấy **tên** và loại khách (Người đặt / Khách đi cùng) để chọn người nhận, **không** thấy dữ liệu sức khoẻ (BR-03). Trang đặt lịch của khách chỉ hiện cờ "chưa có hồ sơ thể chất đã chia sẻ" của người được chọn (`countSharedPhysical`), không hiện nội dung.

#### Hệ quả

- Hai người cùng phòng tranh buổi cuối cùng: chỉ một người thành công, người kia nhận `M3-005` và được đề xuất buổi trả phí (TC-INT-003).
- Hai phòng của cùng một tài khoản độc lập hoàn toàn về hạn mức, lịch và dòng phí.
- Người đặt phòng không có tên trong bản khai thì không phải người dùng liệu trình (không tự đặt cho mình được — `M3-014`), nhưng vẫn đặt hộ, xem, đổi, huỷ buổi của phòng.
- GAP-M3-06 (một booking nhiều villa dùng chung hạn mức?) vẫn chờ GV/BA; GAP-M3-15 (hai khách trùng tên).

---

### ADR-M3-008 — Phòng trị liệu nhiều chỗ: chỉ ghép buổi cùng dịch vụ, cùng giờ, cùng villa *(sửa đổi v3.8: Massage đôi đặt theo cặp)*

| Field                | Value                                               |
| -------------------- | --------------------------------------------------- |
| **Status**     | `Proposed`                                        |
| **Deciders**   | Nhóm (Q14 — 2026-10-25); Võ Quang Trường       |
| **Date**       | 2026-11-01 (ghi nhận code đã có từ 2026-10-26) |
| **Supersedes** | GAP-M3-10 của bản 002                             |
| **Amended** | 2026-11-15 (v3.8) — chủ Module 3: Massage đôi đặt theo cặp (xem "Sửa đổi v3.8" bên dưới) |

**Bối cảnh:** Figma 11 có "couples suites"; seed có liệu trình Couples Massage (giá tính mỗi người) và phòng `Serenity Suite` (`Couples Therapy`, `capacity = 2`). Bản 2.x coi mọi phòng 1 chỗ nên hai khách cùng villa không thể vào chung một phòng đôi.

**Phương án:** (A) Một buổi cho hai người — phải đổi cấu trúc `spa_session` (hai người nhận), đổi credit, đổi hồ sơ sức khoẻ; (B) **Mỗi người một buổi**, phòng nhiều chỗ cho phép các buổi chồng lấn **khi cùng dịch vụ, cùng giờ bắt đầu – kết thúc, cùng `room_booking`**, tối đa `capacity` buổi.

**Quyết định:** Chọn **B**. Luật nằm ở một hàm thuần `RoomSharing.fits(capacity, overlapping, roomBookingId, spaServiceId, start, end)`, dùng ở cả `SpaSlotFinder` (gợi ý) và `SpaSessionDao.isRoomAvailable()` (kiểm tra dưới khoá phòng — ADR-M3-001 bước 5). Phòng 1 chỗ: có buổi chồng lấn là hết chỗ (giữ nguyên I4). Couples Massage: mỗi khách một buổi, mỗi buổi trừ 1 credit, cùng giờ, cùng villa thì vào chung phòng đôi; khách khác villa không bị ghép vào.

**Hệ quả:** Không đổi schema. Therapist vẫn mỗi buổi một người (hai buổi cần hai therapist rảnh cùng lúc). Test: `RoomSharingTest`, `SpaSlotFinderCoupleRoomTest`.

**Sửa đổi v3.8 (2026-11-15 — chủ Module 3 chốt; áp cho liệu trình hạng mục `Couples Therapy`, thay phần Quyết định ở trên cho liệu trình này):**

- **Bối cảnh:** Couples Massage là liệu trình cho hai người, nhưng luật trên cho mỗi khách tự đặt một buổi rồi mới ghép phòng: một khách vẫn đặt được liệu trình đôi một mình, và huỷ / đổi lịch một người làm cặp bị lệch.
- **Phương án đã cân nhắc:** (1) giữ đặt từng người, chỉ kiểm tra "phòng có người thứ hai" — không giữ được cặp khi huỷ / đổi lịch; (2) một dòng `spa_session` cho hai người — phải đổi người nhận, hồ sơ sức khoẻ, kết quả Completed / No-Show theo từng người (như phương án A ở trên); (3) **đặt cả cặp trong một lần, mỗi người vẫn một dòng, hai dòng nối bằng `couple_group_id`**.
- **Quyết định:** chọn (3). Một lần đặt Couples Massage gồm hai người **khác nhau** đang ở **cùng** phòng villa (`RoomPeople`), cùng dịch vụ, cùng giờ, cùng loại buổi (trong gói / trả phí); **hai therapist khác nhau**; **một** phòng `Couples Therapy` có `capacity ≥ 2` **trống hẳn** trong khung giờ (không ghép người lẻ). Hai dòng ghi trong một transaction (`lockAndValidatePair` → `insertPair`); `couple_group_id` = `session_id` của dòng thứ nhất. Trong gói: trừ **2** buổi (`SpaCouples.sessionsNeeded`, `CreditCalculator.remaining(..., 2)`). Trả phí: `spa_service.price` là giá **cả cặp**, `SpaCouples.splitPrice` chia hai phần (phần lẻ xu dồn vào dòng thứ nhất; 90 → 45 + 45), mỗi dòng một `charge_amount` và một dòng phí `Spa: Couples Massage (couple, 1/2) - session #<id>`. Huỷ một người (khách, lễ tân, therapist, Admin) → huỷ cả cặp cùng lý do; buổi kia đã đóng / đã huỷ thì để nguyên. Đổi lịch một người → đổi cả cặp sang cùng giờ, cùng phòng đôi, phải chọn therapist cho cả hai (thiếu → `M3-001`); therapist mới của một người trùng therapist cũ của người kia thì hai therapist được hoán đổi. Thiếu người thứ hai, chọn trùng người, hoặc phòng chỉ có một khách → `M3-026`; người thứ hai không ở phòng → `M3-014`; hai therapist trùng nhau → `M3-007`.
- **Hệ quả:** Đổi schema: cột `spa_session.couple_group_id INT NULL` + index lọc `IX_spa_session_couple` (SYNC `[S23]`, nối luôn các cặp đã có). Hồ sơ sức khoẻ, kết quả buổi và therapist vẫn theo từng dòng; lễ tân đổi therapist (Q27) và Admin hiệu chỉnh (Q26) vẫn theo từng dòng. Khách tự huỷ một cặp tính **1** lượt Q31 (`COUNT(DISTINCT COALESCE(couple_group_id, -session_id))`). Giới hạn 3 buổi / người / ngày (Q31) kiểm cho **cả hai** người. Lối đặt một người (`lockAndValidate`) từ chối dịch vụ đôi khi đặt mới (`M3-026`); `RoomSharing` giữ lại cho buổi đơn và cho đổi lịch buổi đôi cũ **chưa nối cặp** (GAP-M3-20). Test: `SpaSlotFinderCoupleRoomTest` (5), `SpaCoupleBookingTest` (12) — TC-UNIT-028, TC-UNIT-059.

---

### ADR-M3-009 — Hạn mức của gói tính theo phạm vi từng dòng `package_spa_inclusion`

| Field              | Value                                         |
| ------------------ | --------------------------------------------- |
| **Status**   | `Proposed`                                  |
| **Deciders** | Nhóm (Q15 — 2026-10-28); Võ Quang Trường |
| **Date**     | 2026-11-01 (ghi nhận code từ 2026-10-28)    |

**Bối cảnh:** Mô tả 18 gói nghỉ dưỡng hứa spa theo nhiều kiểu: cố định cả lần đặt (CR-06: 2 buổi Couples Massage), mỗi khách một lần (CR-11), mỗi khách mỗi đêm (FS-02), "một liệu trình 60 phút bất kỳ" (nhóm lựa chọn), và chỉ cho tối đa một số khách (CR-15, CR-17, CR-18: tối đa 4 khách; gói theo đêm: 2 khách, Presidential 4). Một con số `included_spa_sessions` cố định không diễn tả được, còn nhân thẳng với mọi khách × mọi đêm thì credit tăng quá nhanh (spa là dịch vụ có lợi nhuận).

**Quyết định:**

- Mỗi dòng `package_spa_inclusion` có `quantity`, `quantity_scope`, `choice_group`, `max_guests`. Hạn mức của dòng: `PER_STAY` → `quantity`; `PER_GUEST_STAY` → `quantity × min(guest_count, max_guests)`; `PER_GUEST_NIGHT` → `quantity × min(guest_count, max_guests, covered_guests) × số đêm`. `covered_guests` lấy từ `spa_villa_guest_allowance` theo hạng villa (không có dòng → 2). Số đêm = `check_out_date − check_in_date`.
- Các dòng cùng `choice_group` là phương án thay thế của nhau: dùng chung một hạn mức và **tính một lần** vào tổng của phòng; mỗi dịch vụ trong nhóm có hạn mức riêng bằng hạn mức của nhóm. Mỗi nhóm chỉ chứa dịch vụ cùng thời lượng (`PackageSpaSeedTest` kiểm tra seed).
- Mỗi buổi trừ **1** credit bất kể thời lượng. *(v3.8, Q14)* Một lần đặt **Massage đôi** ghi hai buổi nên trừ **2**: cần còn ít nhất 2 buổi ở cả tổng của phòng lẫn hạn mức của dịch vụ (còn 1 → `M3-005` / `M3-006`); buổi trả phí của dịch vụ đôi chỉ bị chặn (`M3-018`) khi gói vẫn còn đủ 2 buổi cho dịch vụ đó. Gói không có dòng spa nào thì dùng `retreat_package.included_spa_sessions`.
- `PackageCredits` là lớp thuần (`compute(...)` không chạm DB, `load(...)` đọc qua `RetreatPackageDao`); Q-LOCK-RB đọc `guest_count` và `covered_guests` dưới khoá để kiểm tra lại khi đặt.

**Hệ quả:** Bảng mới `spa_villa_guest_allowance` (khối `[S15]`), cột mới `quantity_scope`, `choice_group` (`[S10]`), `max_guests` (`[S16]`); 40 dòng seed. Test: `PackageCreditsTest` (13). Chưa lọc trẻ em khỏi `guest_count` (L27, GAP-M3-14).

---

### ADR-M3-010 — Hạ tầng riêng của Module 3 (phân quyền, CSRF, song ngữ, mã hoá, DAO) là kiến trúc chính thức

| Field              | Value                                  |
| ------------------ | -------------------------------------- |
| **Status**   | `Proposed`                           |
| **Deciders** | Võ Quang Trường (Q24 — 2026-11-01) |
| **Date**     | 2026-11-01                             |

**Bối cảnh:** Module 3 được viết trước khi hạ tầng chung của Module 1 ổn định, nên tự có lớp phân quyền, CSRF, song ngữ, mã hoá và DAO cho các bảng của module khác. Sau khi ghép (2026-10-26), DAO thật của Module 1/2/5 **không có** các hàm Module 3 cần (`findMembers`, `findDeclaredGuests`, `findPhysicalForTherapist`, `insertCharge(conn, …)`, khoá `UPDLOCK`…), và `AuthFilter` của Module 1 không phủ `/spa/*`. Gộp lúc này buộc sửa code của nhiều module ngay trước khi bảo vệ.

**Quyết định:** Giữ và ghi chính thức:

| Thành phần                                                                                                                                     | Vai trò                                                                                                                | Quan hệ với Module 1                                                                                                                                                  |
| ------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `SpaAccessFilter` (`/spa/*`) + `SpaAuth`, `SpaCurrentUser`, `SpaRoles`                                                                 | Bắt buộc đăng nhập, phân quyền theo tiền tố (L20), `Cache-Control: no-store`, `X-Frame-Options`            | Đọc session do `LoginServlet` của Module 1 đặt (`accountId`, `role`, `guestProfileId`); `SpaRoles.normalize` nhận cả tên role trong DB lẫn tên enum |
| `SpaCsrf`                                                                                                                                      | Token CSRF cho mọi `POST` dưới `/spa/*`                                                                          | Cùng key session `csrfToken`, tham số `_csrf` như `CsrfTokens` của Module 1                                                                                   |
| `SpaLocaleFilter`, `SpaI18n`, `SpaLanguageServlet` (`/spa-lang`), `spa.properties` / `spa_en.properties`                             | Song ngữ Việt / Anh cho trang spa, mặc định tiếng Việt; lưu lựa chọn ở session và cookie `spaLang`        | **Độc lập** với `lang` / `LocaleFilter` của toàn site (đổi ngôn ngữ ở trang chủ không đổi trang spa)                                           |
| `SpaCrypto`                                                                                                                                    | Mã hoá `spa_session.notes`, giải mã hồ sơ sức khoẻ (ADR-M3-005)                                               | Chuỗi không tiền tố `v1:` chuyển cho `EncryptionUtil`                                                                                                          |
| `spa.support.BusinessException(code)`                                                                                                          | Lỗi nghiệp vụ mã `M3-xxx`                                                                                         | Khác package với `exception.BusinessException` của Module 1; Module 3 chỉ bắt bản của mình                                                                    |
| `spa/support/dao/*` (9 DAO: AuditLog, Folio, FolioLineItem, HealthProfile, RetreatPackage, RoomBooking, SpaAccount, SpaService, TreatmentRoom) | Đọc / ghi đúng các cột Module 3 cần, nhận `Connection` để chạy trong transaction của `SpaBookingEngine` | Cùng bảng với DAO của Module 1/2/5, không đổi tên bảng / cột                                                                                                  |
| `DevLoginServlet` (`/spa-dev/*`)                                                                                                             | Đăng nhập nhanh khi phát triển                                                                                     | Tắt bằng `spa.devLogin.enabled = false` (trả 404)                                                                                                                  |

**Hệ quả:** Ghép nối ở mức Java với module khác rất thấp (chỉ `DbContext`, `model.AuditLog`, `model.HealthProfile`, `EncryptionUtil`); ghép nối chủ yếu qua **bảng dùng chung**. Đổi tên bảng / cột dùng chung phải báo Module 3. Hai hệ ngôn ngữ song song là đánh đổi đã chấp nhận.

---

## 4. Non-Functional Requirements & SLA

### 4.1. Performance & Availability

| Category     | Requirement                                                          | Target SLA                                              | Measurement Method                                                                       | Compliance Basis |
| ------------ | -------------------------------------------------------------------- | ------------------------------------------------------- | ---------------------------------------------------------------------------------------- | ---------------- |
| Latency      | Tìm slot một ngày (UC12)                                          | `< 800ms` p95                                         | `System.nanoTime()` ghi log ở `SpaAvailabilityServiceImpl`, tổng hợp cuối sprint | —               |
| Latency      | Xác nhận đặt / đổi / huỷ buổi (gồm khoá + ghi)             | `< 500ms` p95                                         | Như trên                                                                               | —               |
| Latency      | Mở Session Details (UC13, gồm giải mã)                           | `< 600ms` p95                                         | Như trên                                                                               | —               |
| Concurrency  | N request cùng therapist + cùng giờ                               | **đúng 1** thành công, N−1 nhận `M3-007`  | TC-INT-001 (N = 10)                                                                      | BR-01            |
| Concurrency  | N request khác therapist nhưng cùng phòng duy nhất + cùng giờ | **đúng 1** thành công                         | TC-INT-002                                                                               | BR-01            |
| Concurrency  | 2 thành viên cùng phòng tranh buổi trong gói cuối cùng       | **đúng 1** thành công, người kia `M3-005` | TC-INT-003                                                                               | D3               |
| Availability | Giờ spa 09:00–22:00 (Q11)                                          | `99%`                                                 | Kiểm tra thủ công theo ca                                                             | —               |
| Throughput   | Khách đặt lịch đồng thời                                      | `20 req/s`                                            | Apache JMeter trên staging                                                              | —               |

> Con số đặt theo quy mô đồ án: seed hiện có 80 villa, 11 phòng trị liệu (1 phòng đôi), 24 therapist (khoảng 8 người / ca), cao điểm ước khoảng 60 buổi/ngày. Hệ thống chạy trên một Tomcat đơn.

### 4.2. Data Integrity & Retention

| Category     | Requirement                                                                                                                                                                                   | Target                       | Verification Method                                            | Compliance Basis  |
| ------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------- | -------------------------------------------------------------- | ----------------- |
| Integrity    | Không có hai phiên `Scheduled`/`Completed`/`No-Show` chồng lấn trên cùng therapist hoặc cùng phòng                                                                            | 0 cặp                       | §14.1 Q-V1, Q-V2                                              | BR-01, Data BR #6 |
| Credit       | Số buổi trong gói đã dùng của mỗi `room_booking` không vượt hạn mức tính theo Q15                                                                                             | 100%                         | TC-UNIT-012 + `PackageCreditsTest` + §14.1 Q-V3             | D3, EF11-2        |
| Atomicity    | Mọi phiên `is_extra = 1` có ít nhất 1 dòng `folio_line_item` dương; phiên `Cancelled` có thêm đúng 1 dòng âm; tổng phí của phiên còn hiệu lực = `charge_amount` | 100%                         | TC-INT-005, TC-INT-013 + §14.1 Q-V4                           | BR-02, BR-07      |
| Shift        | Mọi phiên nằm trọn trong một ca `is_available = 1` của therapist                                                                                                                      | 100%                         | TC-UNIT-004 + §14.1 Q-V5                                      | Q11               |
| Durability   | Không mất buổi đã xác nhận                                                                                                                                                             | RPO = 0                      | Transaction log SQL Server                                     | —                |
| Retention    | `audit_log` truy cập dữ liệu sức khoẻ                                                                                                                                                  | 7 năm                       | Chính sách backup DB                                         | NĐ 356/2025      |
| Immutability | `audit_log`, `folio_line_item` chỉ INSERT                                                                                                                                                | 0 UPDATE/DELETE từ Module 3 | DAO không có method `update`/`delete` cho hai bảng này | Data BR #9        |

### 4.3. Security

| Category                | Requirement                                                                                                                                                                                                                                                        | Target                                                                                                               | Verification Method                                | Compliance Basis                              |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------- | --------------------------------------------- |
| Data minimisation       | Therapist không nhận `FOOD_ALLERGY`, `DIETARY_PREFERENCE`                                                                                                                                                                                                    | 0 bản ghi lọt                                                                                                      | TC-INT-008                                         | **BR-03**, Data BR #3, GDPR Art. 5.1(c) |
| Đúng người          | Therapist chỉ thấy hồ sơ của **người nhận** buổi (tài khoản hoặc khách chỉ có tên), không phải người đặt phòng                                                                                                                        | 100%                                                                                                                 | TC-INT-008 kịch bản 2; TC-UNIT-018               | BR-03, L16                                    |
| Row-level access        | Therapist không xem được phiên / hồ sơ của therapist khác; Admin chỉ xem qua chế độ giám sát (Q22), có audit                                                                                                                                       | 0 lần lọt                                                                                                          | TC-E2E-003, TC-UNIT-018                            | BR-03                                         |
| Consent gate            | Nội dung hồ sơ có `consent_given = 0` không rời database                                                                                                                                                                                                   | 100%                                                                                                                 | TC-INT-008                                         | Data BR #2                                    |
| Audit cùng transaction | Đọc hồ sơ sức khoẻ và ghi `audit_log` trên cùng connection                                                                                                                                                                                              | 100%                                                                                                                 | TC-INT-009                                         | ADR-001 quy tắc 9                            |
| Encryption at rest      | `spa_session.notes`, `health_profile.notes_encrypted`                                                                                                                                                                                                          | `spa_session.notes` qua `SpaCrypto` (AES-256-GCM, `v1:`); `health_profile` qua `EncryptionUtil` (Module 1) | Mở cột trong SSMS: không đọc được bản rõ | Data BR #5, GDPR Art. 32                      |
| Price integrity         | Giá buổi trả phí lấy từ DB, đóng băng ở `charge_amount`                                                                                                                                                                                                | 0 tham số giá được đọc từ request                                                                            | TC-E2E-006                                         | ADR-M3-006                                    |
| IDOR                    | `guestProfileId` lấy từ session; `stay` (phòng) và `member` (người nhận) từ request **luôn** được Service kiểm tra lại (`requireStay` → `M3-002`, `RoomPeople.contains` → `M3-014`); xem buổi của phòng khác → `M3-003` | 100%                                                                                                                 | TC-E2E-002; `SpaSessionServiceImplTest`          | BR-03                                         |
| SQL Injection           | Mọi truy vấn dùng `PreparedStatement`                                                                                                                                                                                                                         | 0 nối chuỗi                                                                                                        | Rà code + TC-E2E-005                              | Coding-Convention (bảo mật)                 |
| XSS                     | JSP dùng `<c:out>`                                                                                                                                                                                                                                              | 0 scriptlet                                                                                                          | Rà code + TC-E2E-005                              | Coding-Convention (bảo mật)                 |
| CSRF                    | Mọi form POST dưới `/spa/*` có token (`SpaCsrf`, kiểm tra trong `SpaAccessFilter`)                                                                                                                                                                      | 100%                                                                                                                 | TC-E2E-008; `SpaAccessFilterTest`                | ADR-M3-010                                    |
| Logging                 | Không log tên bệnh, ghi chú, nội dung `notes`                                                                                                                                                                                                               | 0                                                                                                                    | §14.2 `grep` log Tomcat                         | Coding-Convention (logging)                   |
| Abuse / lạm dụng        | Lỗ hổng đã biết và rủi ro còn lại được ghi nhận, kèm cách truy vết | LH-1…LH-3, RR-1 (§4.5) | Q-A1…Q-A3 (§4.5.5) | BR-02, BR-07, Data BR #9 |
| Giới hạn khách tự đặt / tự huỷ | Khách không tự đặt quá `spa.guest.maxSessionsPerDay` buổi / người / ngày và không tự huỷ quá `max(2, 1 × số người)` lần / phòng / ngày; kiểm tra dưới khoá, cùng transaction | 0 lần vượt giới hạn (`M3-024`, `M3-025`) | TC-UNIT-057 (`SpaGuestLimitsTest`) | Q31, §4.5 LH-1 |

### 4.4. Scalability & Capacity Planning

Ước tính 12 tháng: 60 buổi/ngày × 365 ≈ **22.000 dòng `spa_session`/năm**; `therapist_schedule` 1 ca × 24 therapist × 365 ≈ **8.800 dòng/năm**. Không đáng kể với SQL Server.

Câu truy vấn nóng nhất là kiểm tra chồng lấn theo therapist, phòng và người nhận trong một ngày. `resort.sql` đã có `IX_spa_session_therapist_day`, `IX_spa_session_room_day`, `IX_spa_session_recipient_day`, `IX_spa_session_recipient_decl_day` (khách chỉ có tên), `IX_spa_session_room_booking`, `IX_spa_session_reporting`, `IX_therapist_schedule_day`; v3.8 thêm `IX_spa_session_couple` (lọc `couple_group_id IS NOT NULL`, tìm buổi còn lại của cặp Massage đôi).

### 4.5. Lỗ hổng đã biết và rủi ro còn lại (lạm dụng / abuse)

> **Phạm vi và cách ghi (v3.5, 2026-11-09).** Mục này ghi lại những cách khách hoặc nhân viên có thể lợi dụng chức năng **huỷ / hoàn credit / hoàn phí** của Module 3, đối chiếu với code đang chạy. Nhóm đang ở giai đoạn cuốn chiếu nên v3.5 **chỉ ghi nhận, không sửa code và không sửa database**; việc vá chỉ nêu ở §4.5.6 và nằm ngoài phạm vi v3.5. Mọi nhận định dưới đây rút ra từ việc đọc code, **chưa chạy trên SQL Server thật**. Vì Module 3 chỉ là một phần của hệ thống, những điểm thuộc Module 1 (trang Audit trail) được nêu như hiện trạng, không phải việc của Module 3.

> **Cập nhật v3.6 (2026-11-10).** Khác với v3.5, bản này **có sửa code** cho một điểm: hai giới hạn cho khách tự thao tác (Q31) giảm **LH-1** (§4.5.1, §4.5.2, §4.5.6). Các điểm còn lại (LH-2, LH-3, RR-1) giữ nguyên như v3.5. Giới hạn mới cũng chưa chạy trên SQL Server thật; logic đã được khoá bằng `SpaGuestLimitsTest` (§13.1).

#### 4.5.1. Cơ chế đang chặn lạm dụng

| Cơ chế | Chặn điều gì | Nơi thực hiện | Mã lỗi |
|--------|--------------|---------------|--------|
| Credit **không phải số dư lưu sẵn**: mỗi lần đặt, hệ thống đếm lại buổi trong gói của `room_booking` có `session_status <> 'Cancelled'` | Không có phép "cộng credit" để làm sai; huỷ chỉ làm buổi đó không còn được đếm | `SpaSessionDaoImpl` (`Q_CREDIT`, `Q_CREDIT_SVC`), `SpaBookingEngine.checkCredit` | `M3-005`, `M3-006` |
| Chuyển `Scheduled → Cancelled` bằng CAS dưới khoá `room_booking` → `spa_session` | Không huỷ hai lần (không hoàn hai lần); buổi đã `Completed` / `No-Show` không huỷ được bằng đường huỷ thường | `SpaBookingEngine.cancel` | `M3-009` |
| Khách chỉ huỷ / đổi lịch khi còn **hơn 24 giờ** (Q10) | Khách không huỷ sát giờ hoặc sau khi đã dùng dịch vụ | `SpaSchedulingPolicy.canChange` → `SpaBookingEngine.cancel` (nhánh `GUEST`), `rescheduleSession` | `M3-008` |
| Khách tự đặt tối đa `spa.guest.maxSessionsPerDay` (3) buổi chưa huỷ / người nhận / ngày (Q31), tính cả buổi trong gói và trả phí, cả khi đổi lịch sang ngày khác | Khách không chiếm hết khung giờ của therapist / phòng trong một ngày bằng cách đặt hàng loạt (LH-1) | `SpaBookingEngine.requireGuestDailySessionLimit` (dưới khoá `room_booking`, cùng transaction), gọi từ `SpaSessionServiceImpl.bookIncludedSession` / `.bookPaidSession` / `.rescheduleSession`; đếm bằng `Q-DAY-COUNT` | `M3-024` |
| Khách tự huỷ tối đa `max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay × guest_count)` lần / phòng / ngày (Q31), mặc định `max(2, 1 × số người)`, tính lại từ 00:00; huỷ của lễ tân / therapist / Admin và đổi lịch không tính | Chặn đặt rồi huỷ lặp lại để giữ chỗ (LH-1) | `SpaBookingEngine.requireGuestCancelQuota` (nhánh `GUEST` của `cancel()`, sau `canChange`), đếm bằng `Q-GUEST-CANCEL-COUNT` (`cancelled_by_role = 'GUEST'`) | `M3-025` |
| Khách chỉ huỷ buổi của người trong phòng mình; therapist chỉ huỷ buổi **của chính mình** | Không huỷ buổi của phòng khác / của therapist khác (không tiết lộ buổi đó có tồn tại) | `SpaBookingEngine.cancel` (kiểm người nhận / therapist), Service `findSessionForMember` | `M3-003` |
| Therapist và Admin huỷ được **đến hết giờ kết thúc**; lễ tân huỷ được **trước giờ bắt đầu** | Giới hạn thời điểm huỷ của từng vai trò; sau giờ kết thúc chỉ Admin hiệu chỉnh kết quả | `SpaBookingEngine.cancel` (`requireNotEnded`) | `M3-022`, `M3-009` |
| Lý do huỷ là **mã cố định** (+ lý do tự nhập 200 ký tự cho lễ tân, 500 ký tự cho Admin); ghi chú riêng của therapist **mã hoá** và không vào `audit_log` | Người huỷ phải khai lý do; không lộ dữ liệu sức khoẻ qua lý do | `StaffCancelRequest`, `SpaCrypto`, `SpaAuditJson` | `M3-001` |
| Hoàn **buổi trả phí** bằng dòng phí âm trong **cùng transaction**, chỉ khi folio còn mở | Không hoàn phí sau khi folio đã đóng; không có dòng hoàn lửng lơ | `SpaBookingEngine.reverseCharge`, `requireOpenFolio` | `M3-011` |
| Ghi `audit_log` trong cùng transaction (Data BR #9): người thực hiện, vai trò, mã lý do, số tiền hoàn | Không có thao tác huỷ / hiệu chỉnh nào không để lại dấu vết trong CSDL | `SpaBookingEngine.audit`, `TherapistSessionServiceImpl` | — |
| Đóng kết quả có điều kiện: therapist `Completed` chỉ sau khi quá 50% thời lượng (Q30); lễ tân / Admin từ giờ kết thúc (Q26); `No-Show` vẫn **tính là đã dùng credit** | Không đóng `Completed` ngay khi buổi vừa bắt đầu; không dùng `No-Show` để lấy lại credit | `SpaDemoConfig`, `TherapistSessionServiceImpl.markSessionStatus` | `M3-009`, `M3-021`, `M3-023` |
| Admin hiệu chỉnh kết quả đã đóng bắt buộc có lý do và có audit `AdminSpaOutcomeCorrected` | Việc sửa kết quả sau khi đã đóng luôn có người chịu trách nhiệm | `TherapistSessionServiceImpl.correctOutcomeForAdmin` | `M3-001`, `M3-004` |

#### 4.5.2. Lỗ hổng đã biết

Tiêu chí xếp vào đây: có cách lợi dụng thật, tồn tại trong code hiện tại và **không** có cơ chế ở §4.5.1 chặn được.

**LH-1 — Giữ chỗ bằng đặt rồi huỷ lặp lại (khách).** *Mức: thấp đến trung bình.*

- **Cách làm.** Khách đặt nhiều buổi (trong gói hoặc trả phí) rồi huỷ khi còn hơn 24 giờ, lặp lại, để chiếm giờ của therapist và phòng trị liệu.
- **Vì sao chưa bị chặn.** Luật 24 giờ (Q10, `M3-008`) chỉ cấm huỷ sát giờ chứ không giới hạn **số lần** huỷ. Buổi trong gói bị chặn bởi credit còn lại, nhưng huỷ trả credit lại nên đặt lại được. Buổi trả phí (`checkCredit` trả về ngay với loại `PAID`) **không có giới hạn số buổi**; chỉ còn các giới hạn chung là không trùng lịch của cùng một người (`recipientOverlaps`), đặt trước tối thiểu (`M3-010`) và nằm trong kỳ lưu trú (`M3-002`).
- **Hậu quả.** Khách khác thấy hết khung giờ. Không ai được dùng dịch vụ miễn phí và resort không mất doanh thu.
- **Điều kiện.** Khách phải đang trong kỳ lưu trú, tự thao tác thủ công.
- **Truy vết.** Q-A2 (§4.5.5).
- **Cập nhật v3.6 (Q31).** **Đã giảm.** Mỗi người nhận chỉ tự đặt được 3 buổi chưa huỷ / ngày và mỗi phòng chỉ tự huỷ được `max(2, 1 × số người)` lần / ngày (§4.5.1), nên một khách không còn chiếm khung giờ bằng vòng đặt – huỷ không giới hạn. *Mức còn lại: thấp.* **Phần còn lại:** (1) giới hạn tính theo ngày nên khách vẫn giữ được tối đa 3 buổi mỗi ngày trong cả kỳ lưu trú; (2) đổi lịch không giới hạn số lần (§4.5.4); (3) lễ tân, therapist, Admin không bị giới hạn (§4.5.4). Q-A2 vẫn dùng được để rà các phòng huỷ nhiều (ngưỡng 5 nay thường chỉ gặp ở lưu trú dài).

**LH-2 — Nhân viên huỷ hoặc hiệu chỉnh sau khi đã trị liệu để lấy lại credit hoặc phí.** *Mức: trung bình.*

- **Cách làm.** Therapist (buổi của mình) hoặc Admin huỷ buổi đang diễn ra **trước khi đóng**; hoặc Admin hiệu chỉnh buổi đã `Completed` / `No-Show` về `Cancelled`. Credit trong gói tự trả lại (buổi huỷ không còn được đếm); buổi trả phí được ghi dòng phí âm. Khách đã dùng dịch vụ mà không mất credit hoặc tiền.
- **Vì sao chưa bị chặn.** Q27 cho huỷ đến hết giờ kết thúc để xử lý sự cố **giữa buổi** (ví dụ therapist không an toàn để tiếp tục, mã `UNSAFE_TO_PERFORM`). Hiệu chỉnh của Admin không giới hạn thời gian. Các chặn duy nhất là: mã lý do, lý do bắt buộc (Admin), audit, và với buổi trả phí là folio còn mở (`M3-011`). Lễ tân **không** huỷ được sau giờ bắt đầu nên không thuộc lỗ hổng này.
- **Hậu quả.** Resort mất doanh thu hoặc credit.
- **Điều kiện.** Cần một người trong nội bộ (therapist hoặc Admin) phối hợp với khách. Khách không tự làm được.
- **Truy vết.** Q-A1 và Q-A3 (§4.5.5): huỷ có `cancelled_at >= start_time`, vai trò `THERAPIST` / `ADMIN`, mã `OUTCOME_CORRECTION`.

**LH-3 — Chưa có chỗ xem nhật ký để phát hiện LH-2.** *Mức: trung bình (làm LH-2 khó bị phát hiện, bản thân không phải cách gian lận).*

- **Thực trạng.** Module 3 ghi `audit_log` đầy đủ và đúng quy tắc (cùng transaction). Nhưng **không màn hình nào đọc lại bảng này**: nút "Open audit trail" trên Admin dashboard (`/admin/dashboard?view=audit`) hiện các dòng viết cứng trong `dashboard.jsp`. `AuditLogDao` của Module 1 chỉ có `insert` và `countRecentEvents` (đếm sự kiện để giới hạn số lần thử, không để hiển thị). Điều này đã được nhóm ghi nhận ở `Module1_Implementation_Audit_2026-11-03.md` (mục 2, dòng "Nhật ký Recent immutable audit events") và ở Use Case Specification §1.6 ("audit feed … hardcoded event rows … this dashboard does not read them"); chức năng xem audit giả cũng đã được bỏ khỏi sơ đồ use case (mục 6 của file audit).
- **Tính bất biến.** Business Rules, Data BR #9 viết rằng một dòng `Audit_Log` đã ghi thì không ai sửa hoặc xoá được, kể cả System Admin. Trong code, điều này được bảo đảm ở **tầng ứng dụng** (`AuditLogDao` không có `update` / `delete`, Module 3 chỉ `INSERT`). Trong `resort.sql` hiện tại **không thấy** trigger hay phân quyền cơ sở dữ liệu nào chặn `UPDATE` / `DELETE` trên `audit_log`, nên người có quyền vào SQL Server vẫn sửa được. Dòng "Immutability" ở §4.2 vì vậy chỉ đúng ở tầng ứng dụng.
- **Hậu quả.** Muốn điều tra một lần huỷ đáng ngờ phải truy vấn trực tiếp SQL Server (Q-A1…Q-A3), người dùng cuối và Admin không tự xem được.
- **Chủ sở hữu.** Trang xem audit thuộc Module 1 / Admin dashboard, ngoài phạm vi sửa của Module 3.

#### 4.5.3. Rủi ro còn lại

Tiêu chí: có thể xảy ra nhưng không đem lại lợi ích tài chính trong hệ thống, hoặc đã được giảm bằng cơ chế ở §4.5.1; nhóm chấp nhận ở thời điểm này.

**RR-1 — Therapist đóng sai kết quả (cố ý hoặc nhầm).** *Mức: thấp.*

- **Mô tả.** Therapist ghi `Completed` cho buổi khách không đến, hoặc ghi `No-Show` cho buổi khách đã đến. Hệ thống tin lời therapist vì không có xác nhận thứ hai.
- **Không có lợi tài chính.** `Completed` và `No-Show` đều được tính là đã dùng credit; buổi trả phí đã ghi phí từ lúc đặt và đóng kết quả không xoá dòng phí. Chỉ việc huỷ mới hoàn credit hoặc phí (đó là LH-2).
- **Tác động còn lại.** Báo cáo UC25 (`AnalyticsDaoImpl`, báo cáo Occupancy & Therapist Utilization) tính phút và số buổi **chỉ của các buổi `Completed`** so với giờ làm việc, nên `Completed` khống làm chỉ số của chính therapist đó cao lên, `No-Show` oan làm thấp đi. Hệ thống không có phần nào dùng chỉ số này để tính lương hay thưởng.
- **Đã giảm bằng.** Q30 (không đóng `Completed` trước khi qua 50% thời lượng), Admin hiệu chỉnh kèm lý do và audit, và cột `outcome_source` / `outcome_by_account_id` cho biết ai đã đóng.
- **Ghi chú.** Nếu nhóm coi chỉ số hiệu suất là dữ liệu quan trọng (ví dụ dùng đánh giá nhân sự) thì nên nâng thành lỗ hổng mức thấp; cách giảm vẫn là Q30 cộng với trang Admin xem lại các buổi đã đóng (§4.5.6).

#### 4.5.4. Quyết định thiết kế (không coi là lỗ hổng)

| Điểm | Vì sao giữ nguyên | Nguồn |
|------|-------------------|-------|
| Lễ tân huỷ không bị luật 24 giờ (chỉ cần trước giờ bắt đầu) | Dành cho khách nhờ tại quầy và sự cố phía resort; vẫn bị chặn sau giờ bắt đầu và có audit | L21 |
| Người cùng phòng huỷ / đổi lịch hộ nhau | Đặt hộ cho nhau là chủ đích của tính năng người nhận (Q18, Q19, Q-ROW); từ v3.7 người đặt (Q25) luôn là chính khách đang đăng nhập, không còn chọn; muốn thu hẹp việc đặt hộ phải đổi quyết định đó | Q10, Q25, §16 |
| Hoàn buổi trả phí bằng dòng phí âm trên folio (không hoàn tiền mặt / online) | Đúng cơ chế gom phí về folio (BR-07, ADR-M3-006); Module 3 không ghi `payment` (Q3) | BR-07, Q3, Q4 |
| Đổi lịch không giới hạn số lần | Đổi lịch sửa chính buổi đó nên không chiếm thêm chỗ, không đổi credit; mỗi lần vẫn bị luật 24 giờ và kiểm tra trùng lịch | AF11-2 |
| Lễ tân / therapist / Admin không bị giới hạn đặt và huỷ của khách (Q31) | Nghiệp vụ tại quầy và sự cố phía resort; có lý do + audit; lạm dụng từ nội bộ thuộc LH-2, không phải LH-1. Lượt huỷ của nhân viên cũng **không** trừ vào hạn mức tự huỷ của khách | Q31, L21, Q27 |
| Hạn mức tự huỷ tính theo **ngày huỷ** (00:00–24:00 giờ máy chủ), không theo ngày hẹn; tối thiểu 2 lần / phòng kể cả phòng 1 người | Mục tiêu là chặn hành vi lặp lại trong ngày; tối thiểu 2 để một lần bấm nhầm không khoá khách; ranh giới nửa đêm đã có test (`guestCancelQuotaResetsAtMidnight`) | Q31 |
| Cờ `spa.demoMode` và đăng nhập thử `spa.devLogin.enabled` | Việc cấu hình khi triển khai, không phải lỗ hổng trong code; phải tắt ở môi trường thật (kiểm tra bằng lệnh ở §14.2) | §11, §14.2 |

#### 4.5.5. Câu SQL truy vết

> Chưa chạy trên SQL Server thật (cùng tình trạng với Q-V13, Q-V14, Q-V15). Dùng trong SSMS với tài khoản có quyền đọc `spa_session`, `audit_log`. Các cột `cancelled_*` và `cancel_reason_*` có từ khối `[S22]`; dòng huỷ trước khi chạy `[S22]` có thể trống các cột này.

```sql
-- Q-A1 (LH-2): buổi bị huỷ SAU giờ bắt đầu, kèm ai huỷ, vai trò và lý do
SELECT s.session_id, s.room_booking_id, s.start_time, s.end_time, s.cancelled_at,
       s.cancelled_by_role, a.full_name AS cancelled_by, s.cancel_reason_code, s.cancel_reason_text,
       s.is_extra, s.charge_amount
FROM   spa_session s
LEFT   JOIN account a ON a.account_id = s.cancelled_by_account_id
WHERE  s.session_status = N'Cancelled' AND s.cancelled_at >= s.start_time
ORDER  BY s.cancelled_at DESC;

-- Q-A2 (LH-1): phòng có nhiều lần khách tự huỷ (đổi ngưỡng 5 theo nhu cầu)
SELECT room_booking_id, COUNT(*) AS guest_cancels, MIN(cancelled_at) AS first_cancel, MAX(cancelled_at) AS last_cancel
FROM   spa_session
WHERE  session_status = N'Cancelled' AND cancelled_by_role = N'GUEST'
GROUP  BY room_booking_id
HAVING COUNT(*) >= 5
ORDER  BY guest_cancels DESC;

-- Q-A3 (LH-2, LH-3): nhật ký các lần huỷ buổi và hiệu chỉnh kết quả của Admin (details là JSON; tên sự kiện nằm ở "event")
SELECT TOP (200) log_id, account_id, action, entity_affected, [timestamp], details
FROM   audit_log
WHERE  details LIKE N'%"event":"SpaSessionCancelled"%'
    OR details LIKE N'%"event":"AdminSpaOutcomeCorrected"%'
ORDER  BY [timestamp] DESC;
```

Q-A1 không phụ thuộc `audit_log` (đọc trực tiếp các cột của `spa_session`), nên vẫn dùng được khi chưa có trang xem audit.

#### 4.5.6. Hướng khắc phục (chưa làm ở v3.5; riêng LH-1 đã làm ở v3.6)

| Điểm | Hướng khắc phục | Phạm vi sửa (ước lượng) | Ghi chú |
|------|-----------------|-------------------------|---------|
| LH-1 | **Đã làm ở v3.6 (Q31: `M3-025` cho số lần huỷ; thêm `M3-024` cho số buổi / ngày).** Giới hạn số lần **khách tự huỷ** theo `room_booking`; chỉ áp cho nhánh `GUEST`, lễ tân / therapist / Admin vẫn huỷ không giới hạn; vượt giới hạn thì báo "liên hệ lễ tân". Đếm bằng `cancelled_by_role = 'GUEST'` | Chỉ file Module 3; không đổi database | Ngưỡng do chủ Module 3 chốt ngày 2026-11-10 (3 buổi / người / ngày; huỷ `max(2, 1 × số người)` / phòng / ngày; đổi ở `web.xml`). Không đặt giới hạn cho huỷ do sự cố của nhân viên, vì sự cố không đoán trước được và một giới hạn có thể buộc buổi mất an toàn vẫn phải diễn ra |
| LH-2 | Trang cho Admin xem các buổi bị nhân viên huỷ hoặc hiệu chỉnh (ai, khi nào, lý do, có sau giờ bắt đầu không) trong workspace Therapist, đọc thẳng `spa_session` | Chỉ file Module 3; không đổi database | Không thể cấm huỷ sau giờ bắt đầu mà không mâu thuẫn với Q27; chỉ có thể làm cho việc này phát hiện được |
| LH-3 | Trang Audit trail đọc `audit_log` thật (bộ lọc theo loại sự kiện, phân trang) và, tuỳ chọn, chặn `UPDATE` / `DELETE` trên `audit_log` ở cơ sở dữ liệu | Thuộc Module 1 (`AuditLogDao`, `AdminDashboardServlet`, `dashboard.jsp`) và `resort.sql` dùng chung | Cần chủ Module 1 đồng ý; nếu làm nên thêm chỉ mục theo `[timestamp]` |
| RR-1 | Trang Admin xem các buổi đã đóng kèm người đóng (`outcome_source`, `outcome_by_account_id`) | Chỉ file Module 3; không đổi database | Chỉ cần nếu nhóm nâng RR-1 thành lỗ hổng |

---

## 5. Static Modeling

### 5.1. Class Diagram (PlantUML)

```plantuml
@startuml Module3_SpaScheduling_ClassDiagram
skinparam classAttributeIconSize 0
skinparam classFontStyle bold
skinparam backgroundColor #FAFAFA
skinparam ArrowColor #555555
skinparam ClassBorderColor #2E75B6
skinparam ClassHeaderBackgroundColor #D5E8F0

package "controller.spa" {
  class SpaIntroServlet <<public /spa>>
  class SpaCatalogServlet <<public /spa-services>>
  class SpaLanguageServlet <<public /spa-lang>>
  class SpaStaySelectServlet <<UC11 chon phong>>
  class SpaMemberSelectServlet <<UC11 chon nguoi>>
  class ScheduleSpaSessionServlet <<UC11>>
  class RescheduleSpaSessionServlet <<AF11-2>>
  class CancelSpaSessionServlet <<AF11-2>>
  class TherapistScheduleServlet <<UC13>>
  class SessionDetailServlet <<UC13>>
  class MarkSessionStatusServlet <<UC14>>
  class ReceptionSpaServlet <<UC15>>
  class SpaLocaleFilter <<filter>>
  class SpaStartupListener <<listener>>
  class SpaComponents <<composition root>>
  class SpaServletSupport <<helper>>
}

package "spa.support" {
  class SpaAccessFilter <<filter /spa/*>>
  class SpaAuth
  class SpaCurrentUser
  class SpaRoles
  class SpaCsrf
  class SpaCrypto <<AES-256-GCM>>
  class RecipientKey <<pure>> {
    + {static} ofProfile(guestProfileId) : int
    + {static} ofDeclaration(declarationId) : int
    + {static} of(guestProfileId, declarationId) : int
    + {static} isDeclaration(key) : boolean
    + {static} profileId(key) : int
    + {static} declarationId(key) : int
  }
  class BusinessException
  class DevLoginServlet <<dong khi spa.devLogin.enabled=false>>
}

package "controller.booking (Module 2)" {
  class ItineraryServlet <<Module 2 /itinerary: hien con X lan huy>>
}

package "service" {
  interface SpaSessionService <<interface>> {
    + getBookingPage(guestProfileId : int, roomBookingId : Integer) : SpaBookingPageResponse
    + listStays(guestProfileId : int) : List<SpaStayChoice>
    + listMembers(guestProfileId : int, roomBookingId : Integer) : List<SpaMemberChoice>
    + findSlots(guestProfileId : int, req : GuestSlotRequest) : SlotSearchResponse
    + getDayAvailability(guestProfileId : int, req : GuestSlotRequest, dates : List<LocalDate>) : Map<LocalDate, DayAvailability>
    + bookIncludedSession(guestProfileId : int, actorAccountId : int, req : SpaBookingRequest) : SpaSessionResponse
    + bookPaidSession(guestProfileId : int, actorAccountId : int, req : PaidSpaBookingRequest) : SpaSessionResponse
    + rescheduleSession(guestProfileId : int, actorAccountId : int, req : SpaRescheduleRequest) : SpaSessionResponse
    + cancelSession(guestProfileId : int, actorAccountId : int, sessionId : int) : SpaSessionResponse
    + getMySessions(guestProfileId : int) : List<SpaSessionResponse>
    + getStaySessions(guestProfileId : int, bookingId : int) : List<SpaSessionResponse>
    + getSessionForOwner(guestProfileId : int, sessionId : int) : SpaSessionResponse
    + getCouplePartner(guestProfileId : int, sessionId : int) : SpaSessionResponse
    + guestSessionsLeftOnDate(guestProfileId : int, roomBookingId : Integer, recipientKey : int, date : LocalDate) : int
    + guestCancelsLeftToday(roomBookingIds : Collection<Integer>) : Map<Integer, Integer>
  }
  interface SpaAvailabilityService <<interface>> {
    + findAvailableSlots(query : SlotQuery) : SlotSearchResponse
    + suggestNextDates(query : SlotQuery, lastAllowedDate : LocalDate) : List<LocalDate>
    + summarizeDays(query, dates, firstAllowed, lastAllowed) : Map<LocalDate, DayAvailability>
  }
  interface TherapistSessionService <<interface>> {
    + getDailySchedule(therapistAccountId : int, date : LocalDate) : List<TherapistSessionResponse>
    + getDailyScheduleForAdmin(adminAccountId : int, date : LocalDate) : List<TherapistSessionResponse>
    + getSessionDetail(therapistAccountId : int, sessionId : int) : SessionDetailResponse
    + getSessionDetailForAdmin(adminAccountId : int, sessionId : int) : SessionDetailResponse
    + markSessionStatus(therapistAccountId : int, req : SessionStatusRequest) : TherapistSessionResponse
    + markSessionStatusForAdmin(adminAccountId : int, req : SessionStatusRequest) : TherapistSessionResponse
    + correctOutcomeForAdmin(adminAccountId : int, req : OutcomeCorrectionRequest) : TherapistSessionResponse
    + cancelByTherapist(therapistAccountId : int, req : StaffCancelRequest) : void
    + cancelForAdmin(adminAccountId : int, req : StaffCancelRequest) : void
    + findUpcomingForTherapist(therapistAccountId : int) : List<TherapistSessionResponse>
  }
  interface ReceptionSpaService <<interface>> {
    + searchStays(keyword : String) : List<StaySearchResponse>
    + getStayPage(roomBookingId : int) : ReceptionStayPageResponse
    + findExtraSlots(roomBookingId : int, recipientKey : int, spaServiceId : int, date : LocalDate) : SlotSearchResponse
    + findExtraSlots(roomBookingId, recipientKey, spaServiceId, date, partnerKey : int) : SlotSearchResponse
    + bookExtraSession(actorAccountId : int, req : ExtraSpaBookingRequest) : SpaSessionResponse
    + cancelSession(actorAccountId : int, req : ReceptionCancelRequest) : SpaSessionResponse
    + closeSession(actorAccountId : int, roomBookingId : int, req : SessionStatusRequest) : SpaSessionResponse
    + findOverdueSessions() : List<OverdueSessionDto>
    + reassignTherapist(actorAccountId : int, roomBookingId : int, sessionId : int, newTherapistAccountId : int, byAdmin : boolean) : void
  }
  interface SpaCatalogService <<interface>>
}

package "service.impl" {
  class SpaSessionServiceImpl
  class SpaAvailabilityServiceImpl
  class TherapistSessionServiceImpl
  class ReceptionSpaServiceImpl
  class SpaCatalogServiceImpl
  class SpaServiceFactory <<public wiring>>
  class SpaBookingEngine <<package-private>> {
    + lockAndValidate(conn, cmd : BookingCommand) : LockedSlot
    + lockAndValidatePair(conn, first : BookingCommand, second : BookingCommand) : LockedPair
    + insertSession(conn, slot : LockedSlot, cmd : BookingCommand) : int
    + insertPair(conn, pair : LockedPair) : int[]
    + postCharge(conn, sessionId : int, cmd : BookingCommand) : int
    + reschedule(conn, slot, cmd, before : SpaSession) : void
    + reschedulePair(conn, pair : LockedPair, beforeFirst : SpaSession, beforeSecond : SpaSession) : void
    + cancel(conn, cmd : CancelCommand) : CancelOutcome
    + requireGuestDailySessionLimit(conn, cmd : BookingCommand) : void
    - requireGuestCancelQuota(conn, stay : LockedStay, now : LocalDateTime) : void
  }
  class SpaSlotFinder <<pure>> {
    + find(input : SlotFinderInput) : SlotFinderResult
    {static} + overlaps(s1, e1, s2, e2) : boolean
  }
  class CreditCalculator <<pure>> {
    + remaining(included : int, used : int, quotaForService : int, usedForService : int) : CreditStatus
    + remaining(included, used, quotaForService, usedForService, sessionsNeeded : int) : CreditStatus
  }
  class PackageCredits <<package-private, pure>> {
    {static} + load(packageDao, packageId, guestCount, nights, coveredGuests) : PackageCredits
    {static} + compute(fixedIncluded, rows, guestCount, nights, coveredGuests) : PackageCredits
    + total() : int
    + inclusions() : List<SpaInclusion>
  }
  class RoomPeople <<package-private>> {
    {static} + of(roomBookingDao, roomBookingId) : List<Person>
    {static} + contains(people, key) : boolean
  }
  class PersonNames <<package-private, pure>>
  class SpaTimeRules <<package-private, pure>> {
    {static} + validate(policy, start, durationMinutes, checkIn, lastSpaDay, now) : void
  }
  class SpaTransaction <<package-private>>
  class SpaMapper <<package-private>>
  class LockedPair <<record>>
  class SpaAuditJson <<package-private>>
}

package "dao (Module 3 so huu)" {
  interface SpaSessionDao <<interface>> {
    + countRecipientSessionsOnDate(conn, recipientKey : int, date : LocalDate, excludeSessionId : Integer) : int
    + countGuestCancelsBetween(conn, roomBookingId : int, from : LocalDateTime, to : LocalDateTime) : int
    + setCoupleGroup(conn, sessionId : int, coupleGroupId : int) : int
    + findCouplePartnerId(conn, sessionId : int) : Integer
    + findRoomOverlapSessionIds(conn, treatmentRoomId : int, start, end) : List<Integer>
  }
  interface TherapistScheduleDao <<interface>>
  interface SpaResourceLockDao <<interface>>
}

package "spa.support.dao (DAO rieng cua Module 3 cho du lieu module khac)" {
  interface RoomBookingDao
  interface RetreatPackageDao
  interface HealthProfileDao
  interface SpaServiceDao
  interface TreatmentRoomDao
  interface FolioDao
  interface FolioLineItemDao
  interface AuditLogDao
  interface SpaAccountDao
}

package "model" {
  class SpaSession {
    - sessionId : int
    - roomBookingId : int
    - recipientGuestProfileId : int
    - recipientDeclarationId : int
    - spaServiceId : int
    - therapistAccountId : int
    - treatmentRoomId : int
    - sessionDate : LocalDate
    - startTime : LocalDateTime
    - endTime : LocalDateTime
    - sessionStatus : String
    - extra : boolean
    - paymentMode : String
    - chargeAmount : BigDecimal
    - notes : String
    - completedAt : LocalDateTime
  }
  class TherapistSchedule
  class TreatmentRoom {
    - capacity : int
  }
}

package "constant" {
  enum SpaSessionStatus {
    SCHEDULED("Scheduled")
    COMPLETED("Completed")
    NO_SHOW("No-Show")
    CANCELLED("Cancelled")
    + toDbValue() : String
    + {static} fromDbValue(v : String) : SpaSessionStatus
    + canTransitionTo(next : SpaSessionStatus) : boolean
    + occupiesSlot() : boolean
  }
  enum PaymentMode <<shared M4>> {
    ROOM
    PAY_AT_USE
  }
  enum SpaBookingMode {
    INCLUDED
    PAID
  }
  enum SlotEmptyReason {
    NONE
    NO_THERAPIST
    NO_ROOM
    NO_PAIR
  }
  enum SlotStatus {
    AVAILABLE
    LAST_ONE
    FULL
    YOUR_BOOKING
  }
  enum DayAvailability {
    MANY
    FEW
    NONE
  }
  enum HealthInfoStatus {
    PROVIDED
    NOT_CONSENTED
    NONE
  }
}

package "util" {
  class SpaSchedulingPolicy <<config>> {
    + {static} fromServletContext(ctx : ServletContext) : SpaSchedulingPolicy
    + {static} defaults() : SpaSchedulingPolicy
    + openTime() : LocalTime
    + closeTime() : LocalTime
    + slotStepMinutes() : int
    + minLeadMinutes() : int
    + changeMinHours() : int
    + canChange(start : LocalDateTime, now : LocalDateTime) : boolean
    + suggestDays() : int
    + lockTimeoutMs() : int
    + notesMaxLength() : int
    + cancelReasonMaxLength() : int
    + therapistBreakMinutes() : int
    + maxSessionsPerDay() : int
    + maxCancelsPerPersonPerDay() : int
    + minCancelsPerRoomPerDay() : int
    + guestCancelQuota(guestCount : int) : int
  }
  class RoomSharing <<pure>> {
    {static} + fits(capacity, overlapping, roomBookingId, spaServiceId, start, end) : boolean
  }
  class SpaCouples <<pure>> {
    {static} + isCouples(service : SpaService) : boolean
    {static} + sessionsNeeded(category : String) : int
    {static} + splitPrice(price : BigDecimal) : BigDecimal[]
  }
  class SpaI18n <<ThreadLocal vi/en>>
  class SpaFormat
  class SpaDemoConfig <<GH_SPA_DEMO_MODE>> {
    {static} + canRecordOutcome(now, startTime) : boolean
    {static} + isHalfElapsed(now, startTime, endTime) : boolean
    {static} + canComplete(now, startTime, endTime) : boolean
    {static} + completeAfter(startTime, endTime) : LocalDateTime
  }
}

SpaAccessFilter --> SpaAuth
SpaAccessFilter --> SpaCsrf
SpaStaySelectServlet --> SpaSessionService
SpaMemberSelectServlet --> SpaServletSupport
SpaCatalogServlet --> SpaCatalogService
SpaCatalogServlet --> SpaSessionService : getBookingPage (the credit)
ScheduleSpaSessionServlet --> SpaSessionService
RescheduleSpaSessionServlet --> SpaSessionService
CancelSpaSessionServlet --> SpaSessionService
ItineraryServlet --> SpaSessionService : guestCancelsLeftToday
TherapistScheduleServlet --> TherapistSessionService
SessionDetailServlet --> TherapistSessionService
MarkSessionStatusServlet --> TherapistSessionService
ReceptionSpaServlet --> ReceptionSpaService
SpaComponents --> SpaServiceFactory

SpaSessionServiceImpl ..|> SpaSessionService
SpaAvailabilityServiceImpl ..|> SpaAvailabilityService
TherapistSessionServiceImpl ..|> TherapistSessionService
ReceptionSpaServiceImpl ..|> ReceptionSpaService
SpaCatalogServiceImpl ..|> SpaCatalogService

SpaSessionServiceImpl --> SpaAvailabilityService : UC12 include
ReceptionSpaServiceImpl --> SpaAvailabilityService : UC12 include
SpaSessionServiceImpl --> SpaBookingEngine
ReceptionSpaServiceImpl --> SpaBookingEngine
SpaSessionServiceImpl --> CreditCalculator
ReceptionSpaServiceImpl --> CreditCalculator
SpaSessionServiceImpl --> PackageCredits
ReceptionSpaServiceImpl --> PackageCredits
SpaBookingEngine --> PackageCredits
SpaSessionServiceImpl --> RoomPeople
ReceptionSpaServiceImpl --> RoomPeople
SpaSessionServiceImpl --> SpaTimeRules
ReceptionSpaServiceImpl --> SpaTimeRules
SpaSessionServiceImpl --> RoomBookingDao
ReceptionSpaServiceImpl --> RoomBookingDao
SpaSessionServiceImpl --> HealthProfileDao : chi DEM ho so da chia se
SpaBookingEngine --> SpaResourceLockDao
SpaBookingEngine --> SpaSessionDao
SpaBookingEngine --> TherapistScheduleDao
SpaBookingEngine --> TreatmentRoomDao
SpaBookingEngine --> FolioDao
SpaBookingEngine --> FolioLineItemDao
SpaBookingEngine --> AuditLogDao
SpaBookingEngine --> RoomSharing : qua SpaSessionDao.isRoomAvailable (buoi don; buoi doi cu chua noi cap)
SpaBookingEngine --> SpaCouples : Q14 dat theo cap (v3.8)
SpaBookingEngine ..> LockedPair
SpaSessionServiceImpl --> SpaCouples
ReceptionSpaServiceImpl --> SpaCouples
SpaBookingEngine --> SpaSchedulingPolicy : han muc dat / huy cua khach (RR-LH-1)
SpaAvailabilityServiceImpl --> SpaSlotFinder
SpaAvailabilityServiceImpl --> TherapistScheduleDao
SpaAvailabilityServiceImpl --> SpaSessionDao
SpaAvailabilityServiceImpl --> TreatmentRoomDao
SpaAvailabilityServiceImpl --> SpaServiceDao
SpaSessionServiceImpl --> RetreatPackageDao
SpaSessionServiceImpl --> SpaServiceDao
ReceptionSpaServiceImpl --> RetreatPackageDao
ReceptionSpaServiceImpl --> SpaServiceDao
ReceptionSpaServiceImpl --> FolioDao : chi kiem tra folio Open
TherapistSessionServiceImpl --> SpaSessionDao
TherapistSessionServiceImpl --> HealthProfileDao
TherapistSessionServiceImpl --> AuditLogDao
TherapistSessionServiceImpl --> SpaCrypto
SpaSessionServiceImpl --> SpaCrypto
SpaSessionDao ..> SpaSession
TherapistScheduleDao ..> TherapistSchedule
TreatmentRoomDao ..> TreatmentRoom
@enduml
```

> Controller **không** phụ thuộc DAO hay Model (ADR-001 constraint 1). Service Interface chỉ dùng DTO, enum và kiểu `java.time`. `SpaBookingEngine` không phải Service công khai — chỉ hai `ServiceImpl` trong cùng package dùng, để giao thức khoá ADR-M3-001 nằm ở **một** nơi. `SpaComponents` (trong `controller.spa`) là điểm nối duy nhất tạo Service qua `SpaServiceFactory`; Servlet lấy Service từ đó, không `new` DAO.
>
> **Sơ đồ chỉ vẽ lớp có logic hoặc quan hệ đáng kể.** Các lớp còn lại của Module 3 được liệt kê ở bảng §8.3 (DTO) và ADR-M3-010 (hạ tầng: `SpaMessages`, `SpaFlash`, `SpaCurrentUser`…). So với bản 001: bỏ `BookPaidSpaSessionServlet`, `SpaPaymentReturnServlet`, `PaymentDao`, `PaymentGatewayClient`, `PaymentMethod`, `SpaSessionStatus.PENDING_PAYMENT` ở tầng Java (cột `gateway_txn_ref`, `hold_expires_at` và giá trị `'Pending Payment'` vẫn còn trong DDL — mục 5.2.1); `ExtraSpaService` đổi tên thành `ReceptionSpaService` vì có thêm chức năng huỷ. So với bản 002: thêm các lớp ở `spa.support`, `PackageCredits`, `RoomPeople`, `PersonNames`, `SpaTimeRules`, `RoomSharing`, `RecipientKey`, ba hàm `*ForAdmin`, `listStays` / `listMembers` / `getStaySessions` / `getDayAvailability`; DAO của module khác nay là **bản riêng trong `spa.support.dao`** (ADR-M3-010).
>
> **v3.8 (Q14):** thêm `SpaCouples` (luật Massage đôi: nhận diện dịch vụ đôi, số buổi cần, chia giá cả cặp), record `LockedPair`, ba method theo cặp của `SpaBookingEngine` (`lockAndValidatePair`, `insertPair`, `reschedulePair`), bản 5 tham số của `CreditCalculator.remaining`, ba hàm DAO mới và hai hàm Service (`getCouplePartner`, `findExtraSlots` 5 tham số).

### 5.2. Data Structure — SQL Server DDL

> Trích `03-Design/Database/resort.sql` (commit `2bd0764`, 47 bảng theo kiểm tra 51001) cho bảng Module 3 **sở hữu**. Bảng của module khác chỉ liệt kê cột Module 3 dùng. Theo Q2, thay đổi schema sửa thẳng vào `resort.sql`; **không có** file migration riêng — phần bổ sung cho database đã có dữ liệu nằm ở các khối **SYNC** cuối file, chạy lặp lại không lỗi (idempotent). `resort.sql` có `DROP DATABASE` đầu file nên **không** chạy cả file trên database đã có dữ liệu.

#### 5.2.1. Bảng Module 3 sở hữu

`spa_session` là bảng duy nhất có dữ liệu giao dịch của Module 3. Schema của nó nằm ở **ba nơi** trong `resort.sql`; ba nơi cộng lại cho kết quả dưới đây:

| Nơi                                                                                        | Nội dung                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| ------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `CREATE TABLE spa_session` (mục M3 của file)                                            | Cột, `CK_spa_session_time`, `CK_spa_session_status`, `CK_spa_session_payment_mode`, `CK_spa_session_one_recipient`, mọi FK, chỉ mục duy nhất `UX_spa_session_txn`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| SYNC `[S9]` (bọc `TRY/CATCH`: nếu database cũ có dòng vi phạm chỉ in cảnh báo) | `CK_spa_session_extra_fields`, `CK_spa_session_same_day`, `CK_spa_session_completed` và 4 chỉ mục `IX_spa_session_therapist_day`, `_room_day`, `_recipient_day`, `_room_booking`, `IX_therapist_schedule_day`. (`IX_spa_session_reporting` nằm ở phần tạo bảng của file, dòng 1136)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| SYNC `[S19]`                                                                              | Thêm `recipient_declaration_id` + `FK_spa_session_recipient_decl` + `CK_spa_session_one_recipient` + `IX_spa_session_recipient_decl_day` cho database tạo từ schema cũ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| SYNC `[S21]` (v3.1, Q25)                                                                  | Thêm `booked_by_guest_profile_id`, `booked_by_declaration_id`, `booked_by_account_id` + `FK_spa_session_booked_by_profile`, `_booked_by_decl`, `_booked_by_account` + `CK_spa_session_one_booker`; điền ngược `booked_by_account_id` (và `booked_by_guest_profile_id` nếu là tài khoản khách) từ dòng `audit_log` `CREATE spa_session#<id>` sớm nhất. Chạy lại được nhiều lần; PHẢI chạy trước bản code v3.1                                                                                                                                                                                                                                                                                                                                            |
| SYNC `[S22]` (v3.2, Q26–Q27)                                                             | Thêm 10 cột `outcome_recorded_at`, `outcome_by_account_id`, `outcome_source`, `outcome_correction_reason`, `cancelled_at`, `cancelled_by_account_id`, `cancelled_by_role`, `cancel_reason_code`, `cancel_reason_text`, `cancel_note` (đều `NULL`); `FK_spa_session_outcome_by`, `FK_spa_session_cancelled_by`; `CK_spa_session_outcome_source`, `_outcome_fields`, `_outcome_correction`, `_cancelled_role`, `_cancel_reason_code`, `_cancel_fields`; index `IX_spa_session_status_end`. Điền ngược từ `audit_log` (người đóng, người huỷ, lý do huỷ của lễ tân) cho dòng cũ; mỗi bước bọc `TRY/CATCH`, chạy lại được nhiều lần; dòng cũ không điền ngược được giữ `NULL`. PHẢI chạy trước bản code v3.2 |
| SYNC `[S23]` (v3.8, Q14) | Thêm `couple_group_id INT NULL` (mã cặp Massage đôi = `session_id` của dòng thứ nhất; `NULL` = buổi một người) + index lọc `IX_spa_session_couple`; nối các cặp Massage đôi đã có (cùng `room_booking`, cùng phòng trị liệu, cùng giờ bắt đầu, hạng mục `Couples Therapy`, đúng 2 dòng còn `NULL`). Chạy lại được nhiều lần. PHẢI chạy trước bản code v3.8; với dữ liệu demo, chạy lại **sau** `resort_demo_data_2026-11-16.sql` (file `resort.sql` không có buổi spa nào để nối) |

```sql
-- Nguon: 03-Design/Database/resort.sql  (CREATE TABLE + SYNC [S9], [S19], [S21], [S22], [S23])
CREATE TABLE spa_session (
    session_id INT IDENTITY(1,1) PRIMARY KEY,
    room_booking_id INT NOT NULL,                -- FK -> room_booking: luot luu tru (villa)
    recipient_guest_profile_id INT NULL,         -- nguoi duoc lam dich vu CO tai khoan (Q5, L16); NULL khi la khach chi co ten
    recipient_declaration_id INT NULL,           -- khach luu tru CHI CO TEN trong residence_declaration (Q19); khi co thi cot tren = NULL
    spa_service_id INT NOT NULL,
    therapist_account_id INT NOT NULL,           -- FK -> account (L1: vai tro kiem o tang ung dung)
    treatment_room_id INT NOT NULL,
    session_date DATE NOT NULL,
    start_time DATETIME2 NOT NULL,
    end_time DATETIME2 NOT NULL,                 -- = start_time + spa_service.duration_minutes
    session_status NVARCHAR(30) NOT NULL,
    is_extra BIT NOT NULL,                       -- 0 = trong goi (tru credit cua phong), 1 = buoi tra phi
    payment_mode NVARCHAR(20) NULL,              -- 'ROOM' | 'PAY_AT_USE' - chi khi is_extra = 1
    gateway_txn_ref NVARCHAR(100) NULL,          -- DI SAN cua ban 001 (thanh toan online da bo): M3 KHONG doc / ghi
    hold_expires_at DATETIME2 NULL,              -- DI SAN cua ban 001: M3 KHONG doc / ghi
    charge_amount DECIMAL(18,2) NULL,            -- gia dong bang luc dat (is_extra = 1)
    notes NVARCHAR(MAX) NULL,                    -- ADR-M3-005: ghi chu cua khach, DA MA HOA (SpaCrypto)
    completed_at DATETIME2 NULL,
    booked_by_guest_profile_id INT NULL,         -- Q25: NGUOI DAT LICH la nguoi o phong co tai khoan
    booked_by_declaration_id INT NULL,           -- Q25: NGUOI DAT LICH la khach di cung chi co ten (dat tu may nguoi khac)
    booked_by_account_id INT NULL,               -- Q25: tai khoan thuc su bam dat (khach hoac le tan); le tan dat -> 2 cot tren NULL
    -- v3.2 (S22) KET QUA BUOI (Completed / No-Show): ai dong, luc nao, bang cach nao. Khong co nguon 'tu dong' (Q26)
    outcome_recorded_at DATETIME2 NULL,
    outcome_by_account_id INT NULL,
    outcome_source NVARCHAR(20) NULL,            -- 'THERAPIST' | 'RECEPTION' | 'ADMIN'
    outcome_correction_reason NVARCHAR(500) NULL,-- ly do khi Admin hieu chinh ket qua da dong (chi khi outcome_source = 'ADMIN')
    -- v3.2 (S22) HUY BUOI: ai huy, vai tro, luc nao, ly do (Q27)
    cancelled_at DATETIME2 NULL,
    cancelled_by_account_id INT NULL,
    cancelled_by_role NVARCHAR(20) NULL,         -- 'GUEST' | 'RECEPTION' | 'THERAPIST' | 'ADMIN'
    cancel_reason_code NVARCHAR(30) NULL,        -- danh sach co dinh; cau chu hien thi trung tinh
    cancel_reason_text NVARCHAR(500) NULL,       -- ly do le tan / Admin tu nhap (khong ghi du lieu suc khoe)
    cancel_note NVARCHAR(MAX) NULL,              -- ghi chu rieng cua therapist khi huy, MA HOA 'v1:' (SpaCrypto); chi therapist / Admin
    -- v3.8 (S23) MASSAGE DOI dat theo CAP (Q14): hai dong cua mot lan dat cung couple_group_id = session_id cua dong thu nhat
    couple_group_id INT NULL,                    -- NULL = buoi mot nguoi (hoac buoi doi cu chua noi cap)
    CONSTRAINT CK_spa_session_time CHECK (end_time > start_time),
    CONSTRAINT CK_spa_session_status CHECK (
        session_status IN (N'Scheduled', N'Pending Payment', N'Completed', N'No-Show', N'Cancelled')),
    CONSTRAINT CK_spa_session_payment_mode CHECK (
        payment_mode IS NULL OR payment_mode IN (N'ROOM', N'PAY_AT_USE')),
    CONSTRAINT FK_spa_session_room_booking   FOREIGN KEY (room_booking_id)            REFERENCES room_booking(room_booking_id),
    CONSTRAINT FK_spa_session_recipient      FOREIGN KEY (recipient_guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_spa_session_recipient_decl FOREIGN KEY (recipient_declaration_id)   REFERENCES residence_declaration(declaration_id),
    CONSTRAINT CK_spa_session_one_recipient  CHECK (recipient_guest_profile_id IS NULL OR recipient_declaration_id IS NULL),
    CONSTRAINT FK_spa_session_booked_by_profile FOREIGN KEY (booked_by_guest_profile_id) REFERENCES guest_profile(guest_profile_id),
    CONSTRAINT FK_spa_session_booked_by_decl    FOREIGN KEY (booked_by_declaration_id)   REFERENCES residence_declaration(declaration_id),
    CONSTRAINT FK_spa_session_booked_by_account FOREIGN KEY (booked_by_account_id)       REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_one_booker     CHECK (booked_by_guest_profile_id IS NULL OR booked_by_declaration_id IS NULL),
    CONSTRAINT FK_spa_session_outcome_by     FOREIGN KEY (outcome_by_account_id)      REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_outcome_source CHECK (outcome_source IS NULL OR outcome_source IN (N'THERAPIST', N'RECEPTION', N'ADMIN')),
    CONSTRAINT CK_spa_session_outcome_fields CHECK (                -- co ca ba cot hoac khong co cot nao; chi khi da dong
        (outcome_recorded_at IS NULL AND outcome_by_account_id IS NULL AND outcome_source IS NULL)
        OR (outcome_recorded_at IS NOT NULL AND outcome_by_account_id IS NOT NULL AND outcome_source IS NOT NULL
            AND session_status IN (N'Completed', N'No-Show'))),
    CONSTRAINT CK_spa_session_outcome_correction CHECK (outcome_correction_reason IS NULL OR outcome_source = N'ADMIN'),
    CONSTRAINT FK_spa_session_cancelled_by   FOREIGN KEY (cancelled_by_account_id)    REFERENCES account(account_id),
    CONSTRAINT CK_spa_session_cancelled_role CHECK (cancelled_by_role IS NULL OR cancelled_by_role IN (N'GUEST', N'RECEPTION', N'THERAPIST', N'ADMIN')),
    CONSTRAINT CK_spa_session_cancel_reason_code CHECK (cancel_reason_code IS NULL OR cancel_reason_code IN (
        N'GUEST_REQUEST', N'THERAPIST_UNAVAILABLE', N'UNSAFE_TO_PERFORM', N'OPERATIONAL_ISSUE', N'OUTCOME_CORRECTION', N'OTHER')),
    CONSTRAINT CK_spa_session_cancel_fields CHECK (                 -- co ca bon cot nen tang hoac khong co cot nao; chi khi Cancelled
        (cancelled_at IS NULL AND cancelled_by_account_id IS NULL AND cancelled_by_role IS NULL
            AND cancel_reason_code IS NULL AND cancel_reason_text IS NULL AND cancel_note IS NULL)
        OR (cancelled_at IS NOT NULL AND cancelled_by_account_id IS NOT NULL AND cancelled_by_role IS NOT NULL
            AND cancel_reason_code IS NOT NULL AND session_status = N'Cancelled')),
    CONSTRAINT FK_spa_session_service        FOREIGN KEY (spa_service_id)             REFERENCES spa_service(spa_service_id),
    CONSTRAINT FK_spa_session_therapist      FOREIGN KEY (therapist_account_id)       REFERENCES account(account_id),
    CONSTRAINT FK_spa_session_treatment_room FOREIGN KEY (treatment_room_id)          REFERENCES treatment_room(treatment_room_id)
);
CREATE UNIQUE NONCLUSTERED INDEX UX_spa_session_txn ON spa_session (gateway_txn_ref) WHERE gateway_txn_ref IS NOT NULL;

-- [S9] (TRY/CATCH tung rang buoc)
ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_extra_fields CHECK (
    (is_extra = 0 AND payment_mode IS NULL AND charge_amount IS NULL)
    OR (is_extra = 1 AND payment_mode IS NOT NULL AND charge_amount IS NOT NULL AND charge_amount >= 0));
ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_same_day CHECK (
    CAST(start_time AS DATE) = session_date AND CAST(end_time AS DATE) = session_date);
ALTER TABLE dbo.spa_session ADD CONSTRAINT CK_spa_session_completed CHECK (
    (session_status = N'Completed' AND completed_at IS NOT NULL)
    OR (session_status <> N'Completed' AND completed_at IS NULL));

CREATE NONCLUSTERED INDEX IX_spa_session_therapist_day ON spa_session (therapist_account_id, session_date) INCLUDE (start_time, end_time, session_status);
CREATE NONCLUSTERED INDEX IX_spa_session_room_day      ON spa_session (treatment_room_id, session_date)    INCLUDE (start_time, end_time, session_status);
CREATE NONCLUSTERED INDEX IX_spa_session_recipient_day ON spa_session (recipient_guest_profile_id, session_date) INCLUDE (start_time, end_time, session_status);
CREATE NONCLUSTERED INDEX IX_spa_session_room_booking  ON spa_session (room_booking_id) INCLUDE (spa_service_id, session_status, is_extra);
-- (CREATE TABLE khu M3, ngay sau bang) IX_spa_session_reporting phuc vu bao cao / Analytics:
CREATE NONCLUSTERED INDEX IX_spa_session_reporting     ON spa_session (session_date, session_status) INCLUDE (therapist_account_id, start_time, end_time, room_booking_id);
-- [S19]
CREATE NONCLUSTERED INDEX IX_spa_session_recipient_decl_day ON spa_session (recipient_declaration_id, session_date) INCLUDE (start_time, end_time, session_status);
-- [S22] danh sach nhac cua le tan: buoi 'Scheduled' da qua gio ket thuc (chua ai dong)
CREATE NONCLUSTERED INDEX IX_spa_session_status_end ON spa_session (session_status, end_time) INCLUDE (therapist_account_id, room_booking_id);
-- [S23] tim buoi con lai cua cap Massage doi (Q14, v3.8)
CREATE NONCLUSTERED INDEX IX_spa_session_couple ON spa_session (couple_group_id) WHERE couple_group_id IS NOT NULL;

CREATE TABLE therapist_schedule (
    schedule_id INT IDENTITY(1,1) PRIMARY KEY,
    therapist_account_id INT NOT NULL,           -- FK -> account
    work_date DATE NOT NULL,
    start_time DATETIME2 NOT NULL,               -- dau ca
    end_time DATETIME2 NOT NULL,                 -- cuoi ca
    is_available BIT NOT NULL,                   -- 0 = nghi / ban viec khac
    CONSTRAINT CK_therapist_schedule_time CHECK (end_time > start_time),
    CONSTRAINT FK_therapist_schedule_account FOREIGN KEY (therapist_account_id) REFERENCES account(account_id)
);
-- [S9]
CREATE NONCLUSTERED INDEX IX_therapist_schedule_day ON therapist_schedule (work_date, therapist_account_id) INCLUDE (start_time, end_time, is_available);
```

> **Ba điểm khác bản 002 cần nhớ khi đọc DDL:**
>
> 1. `recipient_guest_profile_id` là `NULL`-able; người nhận là một trong hai cột: `CK_spa_session_one_recipient` chỉ cấm **cả hai cùng có giá trị**, còn việc luôn có đúng một do Service bảo đảm (Q-V10 bắt dòng nào cả hai cùng `NULL`). Truy vấn nào cần "người nhận" phải xét cả hai cột — Q-BLOCKING dùng `COALESCE(recipient_guest_profile_id, -recipient_declaration_id)` (khoá `RecipientKey`, ADR-M3-007).
> 2. `'Pending Payment'`, `gateway_txn_ref`, `hold_expires_at` là **di sản của thanh toán online ở bản 001**. Module 3 không ghi các giá trị này (`SpaSessionStatus` chỉ có 4 giá trị). Chúng được giữ vì Module 5 còn đọc: `FolioDaoImpl.hasPendingSpaOrders` đếm `spa_session` có `session_status IN ('Scheduled','Pending Payment')`. **Không** xoá khỏi DDL khi Module 5 chưa đổi.
> 3. Ba ràng buộc `extra_fields`, `same_day`, `completed` nằm ở SYNC `[S9]` chứ không phải `CREATE TABLE`. Database tạo mới bằng `resort.sql` luôn có đủ (script chạy tuần tự); chỉ database cũ có dữ liệu vi phạm mới thiếu — khi đó script in `WARN` và Invariant I1, I6, I7 **chỉ còn được đảm bảo ở tầng ứng dụng** cho tới khi dọn dữ liệu và chạy lại khối `[S9]`.

**Bảng M1 (master data) mà Module 3 đọc** — trích DDL rút gọn (đầy đủ ở `resort.sql`; chủ sở hữu: Module 1):

```sql
CREATE TABLE treatment_room (
    treatment_room_id INT IDENTITY(1,1) PRIMARY KEY,
    room_name NVARCHAR(100) NOT NULL,
    room_type NVARCHAR(100) NOT NULL,            -- khop spa_service.category (ADR-M3-004): 'Massage Therapy' | 'Body Treatment' | 'Facial Care' | 'Couples Therapy'
    equipment NVARCHAR(MAX) NULL,
    capacity INT NOT NULL,                       -- 1 = mot buoi mot luc; 2 = phong doi: mot cap Massage doi (ADR-M3-008, v3.8)
    status NVARCHAR(30) NOT NULL,                -- 'Available' | 'In Use' | 'Maintenance'
    CONSTRAINT CK_treatment_capacity CHECK (capacity > 0),
    CONSTRAINT CK_treatment_status CHECK (status IN (N'Available', N'In Use', N'Maintenance'))
);

CREATE TABLE spa_service (          -- + description_en [S8], + image_path (SYNC [S9] M1)
    spa_service_id INT IDENTITY(1,1) PRIMARY KEY,
    service_name NVARCHAR(150) NOT NULL, description NVARCHAR(MAX) NULL,
    duration_minutes INT NOT NULL, price DECIMAL(18,2) NOT NULL, category NVARCHAR(100) NOT NULL,
    image_path NVARCHAR(260) NULL, is_active BIT NOT NULL DEFAULT 1,
    CONSTRAINT CK_spa_duration CHECK (duration_minutes > 0), CONSTRAINT CK_spa_price CHECK (price >= 0)
);

CREATE TABLE package_spa_inclusion (
    package_spa_id INT IDENTITY(1,1) PRIMARY KEY,
    package_id INT NOT NULL, spa_service_id INT NOT NULL,
    quantity INT NOT NULL,
    -- SYNC [S10]:
    quantity_scope NVARCHAR(20) NOT NULL DEFAULT N'PER_STAY'            -- PER_STAY | PER_GUEST_STAY | PER_GUEST_NIGHT
        CONSTRAINT CK_package_spa_scope CHECK (quantity_scope IN (N'PER_STAY', N'PER_GUEST_STAY', N'PER_GUEST_NIGHT')),
    choice_group NVARCHAR(20) NULL,                                     -- cung nhom = phuong an thay the nhau, chi tinh MOT lan vao tong han muc
    -- SYNC [S16]:
    max_guests INT NULL CHECK (max_guests IS NULL OR max_guests > 0),   -- NULL = khong gioi han so khach duoc tinh credit
    CONSTRAINT CK_package_spa_quantity CHECK (quantity > 0),
    CONSTRAINT UQ_package_spa UNIQUE (package_id, spa_service_id)
);

-- SYNC [S15]  — so khach duoc huong quyen loi PER_GUEST_NIGHT theo hang villa (mac dinh 2, Presidential Royal Villa = 4)
CREATE TABLE dbo.spa_villa_guest_allowance (
    villa_category_id INT NOT NULL PRIMARY KEY,
    covered_guests INT NOT NULL CHECK (covered_guests > 0),
    FOREIGN KEY (villa_category_id) REFERENCES dbo.villa_category(villa_category_id)
);
```

**Dữ liệu mẫu liên quan trong `resort.sql`** (để test và demo; Module 3 **không** tự seed dữ liệu — mọi dòng dưới đây thuộc script chung của nhóm):

| Dữ liệu                   | Nội dung                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Therapist                   | **24** tài khoản `Spa Therapist` (`account_role` với `role_id = 3`): Sương (`account_id` 2; tên mẫu trước v3.8 là Sarah, email `sarah@staff.com` giữ nguyên), Mai (7), Linh (8), Lan (9), Hương (10), Thảo (11), Ngọc (12), Vy (13), Trang (14), Hà (15), Quân (16), Tuấn (17) và các tài khoản bổ sung                                                                                                                                                                                                                                                             |
| Ca làm (mục 5b)           | 3 ca/ngày: 09:00–13:30, 13:00–17:30, 17:00–22:00 (các ca gối nhau 30 phút; khớp `spa.openTime` / `spa.closeTime`). Mỗi therapist một ca/ngày, **xoay vòng**: ca của người thứ `idx` (xếp theo `account_id`, từ 0) vào ngày D = (`idx` + số ngày tính từ 02/10/2026) mod 3. Sinh từ 2026-10-01 tới ngày muộn hơn giữa (ngày chạy script + 60) và `check_out` lớn nhất. Với 24 người mỗi ca có 8 therapist                                                              |
| Dịch vụ (`spa_service`) | **11** dịch vụ, 4 hạng mục, mô tả vi / en: `Massage Therapy` — Aromatherapy Massage (60′, 80), Head, Neck & Shoulder Massage (30′, 45), Herbal Foot Ritual (45′, 55), Stretch & Wellness Massage (45′, 70), Balinese Massage (90′, 105); `Body Treatment` — Hot Stone Therapy (90′, 110), Coconut Body Scrub & Wrap (75′, 95), Balinese Body Scrub (60′, 75); `Facial Care` — Herbal Facial Care (45′, 65), Radiance Renewal Facial (60′, 85); `Couples Therapy` — Couples Massage (60′, 90 **cho cả cặp** — v3.8) |
| Phòng trị liệu           | **11** phòng theo hạng mục: `Massage Therapy` — Lotus (1), Orchid (4), Camellia (5), Magnolia (7), Lavender (8); `Body Treatment` — Bamboo (2), Frangipani (6), Sandalwood (9); `Facial Care` — Jasmine (3), Lily (10); `Couples Therapy` — **Serenity Suite (11), `capacity = 2`**. Mười phòng còn lại `capacity = 1`. Không còn kiểm tra 51013 (bản 002)                                                                                                                              |
| Gói & credit               | **18** gói (`retreat_package`, kiểm tra 51002). **40** dòng `package_spa_inclusion` có `quantity_scope` / `choice_group` / `max_guests` (ví dụ gói 2: Aromatherapy / Radiance / Couples / Body Scrub, mỗi dịch vụ 1 buổi `PER_GUEST_NIGHT`, nhóm `A`; gói 6: Couples Massage 2 buổi `PER_STAY`; gói 15, 17, 18 có `max_guests = 4`). `retreat_package.included_spa_sessions` chỉ còn là số cố định dự phòng cho gói **không có** dòng spa (ADR-M3-009)       |
| Hạng villa                 | `spa_villa_guest_allowance`: mọi hạng 2 khách, `Presidential Royal Villa` 4 khách                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| Lưu trú, buổi spa        | **Không có**. `resort.sql` kiểm tra 51003: không được seed `booking`, `room_booking`, `residence_declaration`, `spa_session`, folio, payment — tất cả tạo lúc chạy (đặt phòng → thanh toán → check-in → dịch vụ). Dữ liệu thử của Module 3 sinh bằng thao tác thật hoặc `FakeSpaDb` trong unit test (TDD-003 §3)                                                                                                                                                               |

**Invariant ứng dụng (DDL không kiểm được, Module 3 đảm bảo):**

| #   | Invariant                                                                                                                                                                                                                                                                                                                       | Nơi đảm bảo                                                                                                                                      |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| I1  | `session_date = CAST(start_time AS DATE)`                                                                                                                                                                                                                                                                                     | DDL `CK_spa_session_same_day` (`[S9]`) + `SpaBookingEngine.insertSession` + `SpaTimeRules`                                                   |
| I2  | `end_time = start_time + spa_service.duration_minutes` (duration đọc từ DB)                                                                                                                                                                                                                                                | `SpaBookingEngine`                                                                                                                                 |
| I3  | Không có hai phiên `Scheduled` của cùng `therapist_account_id` chồng lấn **hoặc cách nhau dưới `spa.therapist.breakMinutes`** (Q12)                                                                                                                                                                      | ADR-M3-001 (Q-OVL-T với khoảng nghỉ)                                                                                                              |
| I4  | Mỗi `treatment_room` nhận số buổi `Scheduled` chồng lấn **không quá `capacity`**. `capacity = 1`: không buổi nào chồng lấn. `capacity = 2` (Serenity Suite): *(v3.8)* chỉ nhận **một cặp Massage đôi** (hai dòng cùng `couple_group_id`) và phải trống hẳn lúc đặt / đổi lịch cặp; *(v3.0–v3.7, nay chỉ còn cho buổi đôi cũ chưa nối cặp)* thêm buổi **cùng dịch vụ, cùng giờ bắt đầu và kết thúc, cùng `room_booking`**                | ADR-M3-001, ADR-M3-008; `RoomSharing.fits` qua `SpaSessionDao.isRoomAvailable`; cặp: `SpaBookingEngine.lockAndValidatePair` (Q-ROOM-OVERLAP-IDS)                                                                   |
| I5  | Không có hai phiên `Scheduled` chồng lấn cùng người nhận (`recipient_guest_profile_id` **hoặc** `recipient_declaration_id`)                                                                                                                                                                               | ADR-M3-001 (Q-OVL-G / Q-OVL-D)                                                                                                                       |
| I6  | `completed_at IS NOT NULL` ⇔ `session_status = 'Completed'`                                                                                                                                                                                                                                                                | DDL `CK_spa_session_completed` (`[S9]`)                                                                                                          |
| I7  | `is_extra = 1` ⇔ có dòng `folio_line_item` `charge_type = 'Extra Spa Session'`, `amount = charge_amount`, mô tả `Spa: <service_name> - session #<id>` (Massage đôi, v3.8: `Spa: <service_name> (couple, 1/2) - session #<id>`, `amount` = phần giá của dòng đó, hai dòng cộng lại = giá cả cặp); nếu `Cancelled` thì có thêm đúng một dòng `amount = −charge_amount`, mô tả `Huỷ spa: <service_name> - session #<id>`                    | ADR-M3-006                                                                                                                                           |
| I8  | `therapist_account_id` thuộc tài khoản có role `Spa Therapist`, `is_active = 1`                                                                                                                                                                                                                                       | Q-LOCK-TH                                                                                                                                            |
| I9  | Người nhận là **người đang ở phòng**: người đặt, thành viên `room_booking_member`, hoặc khách chỉ có tên trong `residence_declaration` của đúng `room_booking_id` (`RoomPeople`, khoá `RecipientKey`)                                                                                   | ADR-M3-007; `SpaSessionServiceImpl.recipientOf`, `ReceptionSpaServiceImpl` (M3-014)                                                              |
| I10 | Số buổi `is_extra = 0`, trạng thái ≠ `Cancelled` của một `room_booking` ≤ hạn mức `PackageCredits.total()` (gói × số khách × số đêm; gói không có dòng spa → `included_spa_sessions`)                                                                                                          | ADR-M3-007, ADR-M3-009                                                                                                                               |
| I11 | `is_extra = 1` của dịch vụ S chỉ được tạo khi, tại thời điểm đặt (đếm dưới khoá `room_booking`), S **không** còn đặt được trong gói (`CreditStatus.paidAllowed`): S không thuộc gói, hoặc quota của S đã dùng hết, hoặc phòng đã dùng hết hạn mức (Q6)                  | ADR-M3-006, ADR-M3-007, ADR-M3-009                                                                                                                   |
| I12 | `[start_time, end_time)` nằm trọn trong **một** ca `is_available = 1` của therapist                                                                                                                                                                                                                               | `SpaSlotFinder` + kiểm tra lại dưới khoá (Q-SHIFT-COVER)                                                                                      |
| I13 | Ngày của buổi ∈ `[check_in_date, lastSpaDay]` với `lastSpaDay = max(check_in_date, check_out_date − 1)` (chặn ngày check-out, Q16). Giờ bắt đầu: ≥ `now + minLeadMinutes`, tròn phút, nằm trên lưới `slotStepMinutes` tính từ `openTime`, kết thúc không quá `closeTime` trong cùng ngày | `SpaTimeRules.validate` (ngày ngoài kỳ → `M3-002`; giờ sai → `M3-010`); `ActiveStay.lastSpaDay()`; `SpaSessionServiceImpl.findSlots` |
| I14 | Chỉ một trong `recipient_guest_profile_id`, `recipient_declaration_id` khác `NULL`                                                                                                                                                                                                                                     | DDL `CK_spa_session_one_recipient`                                                                                                                 |
| I15 | *(v3.8, Q14)* Mỗi giá trị `couple_group_id` khác `NULL` có **đúng 2** dòng: hai người nhận khác nhau, hai therapist khác nhau, cùng `room_booking_id`, `spa_service_id` (hạng mục `Couples Therapy`), `treatment_room_id`, `start_time`, `is_extra`. Dòng `Scheduled` của một cặp không bị huỷ / đổi lịch riêng. Buổi trả phí: tổng `charge_amount` hai dòng = `spa_service.price` lúc đặt | `SpaBookingEngine.lockAndValidatePair`, `.insertPair`, `.reschedulePair`, `.cancel`; Q-V2c (§14.1) |

#### 5.2.2. Cột của module khác mà Module 3 dùng

| Bảng (chủ sở hữu)                                                  | Cột đọc                                                                                                                                                                   | Cột ghi                                                                                       | Ghi chú                                                                                                                                                         |
| ---------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `spa_service` (M1)                                                   | `spa_service_id`, `service_name`, `description`, `description_en`, `duration_minutes`, `price`, `category`, `image_path`, `is_active`                      | —                                                                                             | `price DECIMAL(18,2)` → `BigDecimal`. Mô tả hiển thị theo `spaLang` (ADR-M3-010)                                                                      |
| `treatment_room` (M1)                                                | `treatment_room_id`, `room_name`, `room_type`, `status`, `capacity`                                                                                                | —                                                                                             | Khoá `UPDLOCK` (ADR-M3-001), không sửa. `capacity` quyết định luật chỗ (I4, ADR-M3-008)                                                              |
| `retreat_package` (M1)                                               | `package_id`, `package_name`, `included_spa_sessions`                                                                                                                  | —                                                                                             | `included_spa_sessions` chỉ là số cố định dự phòng (ADR-M3-009)                                                                                        |
| `package_spa_inclusion` (M1)                                         | `package_id`, `spa_service_id`, `quantity`, `quantity_scope`, `choice_group`, `max_guests`                                                                       | —                                                                                             | Đọc qua `RetreatPackageDao` (Q-INCL)                                                                                                                         |
| `spa_villa_guest_allowance` (M3 dùng, bảng do SYNC `[S15]` tạo) | `villa_category_id`, `covered_guests`                                                                                                                                    | —                                                                                             | `LEFT JOIN` ở Q-LOCK-RB và `RoomBookingDaoImpl`; hạng chưa có dòng → 2 khách                                                                         |
| `villa_category`, `villa` (M2)                                     | `villa_category_id`, `villa_number`                                                                                                                                      | —                                                                                             | Chỉ để tính `covered_guests` và hiển thị số villa                                                                                                      |
| `account` (M1)                                                       | `account_id`, `full_name`, `email`, `account_type`, `is_active`                                                                                                    | —                                                                                             | Khoá `UPDLOCK` dòng therapist; `SpaAccountDao` đọc tên và `guest_profile_id` của người đăng nhập                                               |
| `role`, `account_role` (M1)                                        | `role_name`, `account_id`, `role_id`                                                                                                                                   | —                                                                                             | Lọc therapist theo `role_name = RoleName.THERAPIST.toDbValue()` ('Spa Therapist')                                                                             |
| `guest_profile` (M1)                                                 | `guest_profile_id`, `account_id`                                                                                                                                         | —                                                                                             | Khoá `UPDLOCK` dòng người nhận có tài khoản; tên qua `account.full_name`                                                                            |
| `health_profile` (M1)                                                | `health_profile_id`, `condition_name`, `severity`, `notes_encrypted`, `data_category`, `consent_given`, `is_deleted`, `guest_profile_id`, `declaration_id` | —                                                                                             | **Chỉ** qua `HealthProfileDao` (ADR-M3-003). Hồ sơ của khách chỉ có tên gắn `declaration_id` (SYNC `[S20]`, người đặt phòng nhập hộ) |
| `booking` (M2)                                                       | `booking_id`, `guest_profile_id`, `package_id`, `check_in_date`, `check_out_date`, `booking_code`, `guest_count`                                               | —                                                                                             | Số khách và số đêm quyết định hạn mức (ADR-M3-009)                                                                                                    |
| `room_booking` (M2)                                                  | `room_booking_id`, `booking_id`, `villa_id`, `villa_category_id`, `assigned_villa_number`, `status`                                                              | —                                                                                             | Chỉ nhận `status = 'Checked-In'` (Q7); khoá `UPDLOCK`                                                                                                     |
| `room_booking_member` (M2)                                           | `room_booking_id`, `guest_profile_id`                                                                                                                                    | —                                                                                             | Qua `RoomBookingDao` của M3 (`spa/support/dao`), không truy vấn ở chỗ khác                                                                             |
| `residence_declaration` (M2)                                         | `declaration_id`, `room_booking_id`, `guest_name`                                                                                                                      | —                                                                                             | Khách chỉ có tên (Q19); hiển thị tên trong lịch therapist / lễ tân                                                                                     |
| `folio` (M2 tạo, M5 quản lý)                                      | `folio_id`, `room_booking_id`, `folio_status`                                                                                                                          | —                                                                                             | Khoá `UPDLOCK` khi ghi phí; chỉ xét `'Open'`                                                                                                             |
| `folio_line_item` (M5)                                               | —                                                                                                                                                                           | `folio_id`, `charge_type`, `description`, `amount`, `charge_date`, `source_module` | **Chỉ INSERT**, `source_module = 'M3'`, `charge_type = 'Extra Spa Session'`; dòng âm khi huỷ                                                       |
| `audit_log` (M1, dùng chung)                                        | —                                                                                                                                                                           | `account_id`, `action`, `entity_affected`, `details`                                   | **Chỉ INSERT**                                                                                                                                            |

Module 3 **không** đọc / ghi `payment` (Q3).

#### 5.2.3. Câu SQL lõi (DAO dùng nguyên văn, chỉ thay `?`)

> Các câu dưới đây khớp từng chữ với hằng số trong `SpaResourceLockDaoImpl`, `SpaSessionDaoImpl`, `TherapistScheduleDaoImpl` và các DAO ở `spa/support/dao`. Tham số `now` luôn do Service truyền vào từ `Clock` (ADR-M3-005), **không** dùng `SYSDATETIME()` trong câu để test lặp lại được. Mọi câu dùng `PreparedStatement`.

```sql
-- ===== KHOA (SpaResourceLockDao) — ADR-M3-001, dung theo DUNG thu tu =====

-- Q-LOCK-RB (lockRoomBooking): han muc credit phong (D3) + xac minh dang luu tru (Q7) + so khach (ADR-M3-009)
SELECT rb.room_booking_id, rb.booking_id, rb.status, b.package_id, b.check_in_date, b.check_out_date,
       b.guest_count, COALESCE(ga.covered_guests, 2) AS covered_guests
FROM   room_booking rb WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
JOIN   booking b ON b.booking_id = rb.booking_id
LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id
WHERE  rb.room_booking_id = ? AND rb.status = N'Checked-In';

-- Q-LOCK-SS (lockSession): chi dung khi doi lich / huy
SELECT session_id, room_booking_id, recipient_guest_profile_id, recipient_declaration_id, spa_service_id, therapist_account_id,
       treatment_room_id, session_date, start_time, end_time, session_status, is_extra, payment_mode, charge_amount
FROM   spa_session WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  session_id = ?;

-- Q-LOCK-GP (lockGuestProfile): nguoi nhan co tai khoan (KHONG goi cho khach chi co ten — khach do khong co dong de khoa)
SELECT gp.guest_profile_id, gp.account_id
FROM   guest_profile gp WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  gp.guest_profile_id = ?;

-- Q-LOCK-TH (lockTherapist): khoa therapist + xac minh vai tro (I8)
SELECT a.account_id
FROM   account a WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  a.account_id = ? AND a.account_type = N'Staff' AND a.is_active = 1
  AND  EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id
               WHERE ar.account_id = a.account_id AND r.role_name = ?);   -- SpaRoles.THERAPIST_DB = 'Spa Therapist'

-- Q-LOCK-TR (lockTreatmentRoom): khoa phong, thu theo treatment_room_id TANG DAN
SELECT tr.treatment_room_id, tr.room_type, tr.status
FROM   treatment_room tr WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  tr.treatment_room_id = ? AND tr.status <> N'Maintenance';

-- ===== CHONG LAN (SpaSessionDao) — BR-01, Data BR #6, L4 =====

-- Q-OVL-T (existsOverlapForTherapist)
-- Tham so: therapistAccountId, newEnd + nghi, newStart - nghi, excludeSessionId, excludeSessionId
--   nghi = spa.therapist.breakMinutes (Q12): SpaBookingEngine truyen san khoang da noi rong, cau SQL khong doi
SELECT CASE WHEN EXISTS (
    SELECT 1 FROM spa_session
    WHERE  therapist_account_id = ?
      AND  start_time < ?                         -- start phien cu < end phien moi
      AND  end_time   > ?                         -- end phien cu   > start phien moi
      AND  session_status = N'Scheduled'
      AND  (? IS NULL OR session_id <> ?)         -- loai chinh phien dang doi lich (L22)
) THEN 1 ELSE 0 END AS has_overlap;

-- Q-OVL-R (existsOverlapForRoom): nhu Q-OVL-T, thay "therapist_account_id = ?" bang "treatment_room_id = ?"
--   Chi dung cho phong capacity = 1 (SpaSessionDao.isRoomAvailable)
-- Q-OVL-G (existsOverlapForRecipient): nhu Q-OVL-T, thay bang "recipient_guest_profile_id = ?"   -- I5, nguoi co tai khoan
-- Q-OVL-D (existsOverlapForDeclaration): nhu Q-OVL-T, thay bang "recipient_declaration_id = ?"   -- I5, khach chi co ten

-- Q-ROOM-OVERLAPS (isRoomAvailable, phong capacity >= 2): cac buoi dang chiem phong trong khung gio moi
-- Tham so: treatmentRoomId, newEnd, newStart, excludeSessionId, excludeSessionId
SELECT session_id, COALESCE(recipient_guest_profile_id, -recipient_declaration_id) AS recipient_guest_profile_id,
       therapist_account_id, treatment_room_id, start_time, end_time, room_booking_id, spa_service_id
FROM   spa_session WHERE treatment_room_id = ?
  AND  start_time < ? AND end_time > ? AND session_status = N'Scheduled'
  AND  (? IS NULL OR session_id <> ?);
-- Ket qua dua cho RoomSharing.fits(capacity, overlapping, roomBookingId, spaServiceId, start, end)
--   v3.8: chi con dung cho buoi DON va doi lich buoi doi cu chua noi cap; dat / doi lich theo CAP dung Q-ROOM-OVERLAP-IDS

-- Q-ROOM-OVERLAP-IDS (findRoomOverlapSessionIds) — v3.8, Q14: phong doi phai TRONG HAN cho ca cap
--   (doi lich cap: Engine chap nhan khi ket qua chi gom chinh hai buoi cu cua cap)
SELECT session_id FROM spa_session WHERE treatment_room_id = ?
  AND  start_time < ? AND end_time > ? AND session_status = N'Scheduled';

-- Q-SHIFT-COVER (TherapistScheduleDao.existsShiftCovering) — I12, kiem tra lai duoi khoa
SELECT CASE WHEN EXISTS (
    SELECT 1 FROM therapist_schedule
    WHERE  therapist_account_id = ? AND work_date = ? AND is_available = 1
      AND  start_time <= ? AND end_time >= ?      -- ca.start <= newStart AND ca.end >= newEnd
) THEN 1 ELSE 0 END AS covered;

-- Q-BLOCKING (findOccupyingByDate): du lieu tho cho SpaSlotFinder
-- Tham so: sessionDate, excludeSessionId, excludeSessionId
-- Khoa nguoi nhan = COALESCE(profile, -declaration) (RecipientKey)
SELECT session_id, COALESCE(recipient_guest_profile_id, -recipient_declaration_id) AS recipient_guest_profile_id,
       therapist_account_id, treatment_room_id, start_time, end_time, room_booking_id, spa_service_id
FROM   spa_session
WHERE  session_date = ? AND session_status = N'Scheduled'
  AND  (? IS NULL OR session_id <> ?);

-- ===== CREDIT PHONG (SpaSessionDao) — D3, L5, L6 =====

-- Q-CREDIT (countIncludedUsed): No-Show van tinh; Cancelled khong tinh
SELECT COUNT(*) AS used_count
FROM   spa_session
WHERE  room_booking_id = ? AND is_extra = 0 AND session_status <> N'Cancelled';

-- Q-CREDIT-SVC (countIncludedUsedByService)
SELECT COUNT(*) AS used_count
FROM   spa_session
WHERE  room_booking_id = ? AND is_extra = 0 AND session_status <> N'Cancelled' AND spa_service_id = ?;

-- Q-DAY-COUNT (countRecipientSessionsOnDate): RR-LH-1 — so buoi chua huy cua mot nguoi nhan trong ngay (khoa > 0: guest_profile_id; < 0: -declaration_id)
SELECT COUNT(*) FROM spa_session
WHERE  recipient_guest_profile_id = ?          -- hoac recipient_declaration_id = ? khi khoa < 0
  AND  session_date = ? AND session_status <> N'Cancelled'
  AND  (? IS NULL OR session_id <> ?);          -- loai tru buoi dang doi gio

-- Q-GUEST-CANCEL-COUNT (countGuestCancelsBetween): RR-LH-1 — so lan KHACH tu huy cua mot phong trong khoang [tu, den)
--   v3.8 (Q14): mot cap Massage doi bi huy cung luc tinh 1 lan (couple_group_id chung; buoi don dung -session_id)
SELECT COUNT(DISTINCT COALESCE(couple_group_id, -session_id)) FROM spa_session
WHERE  room_booking_id = ? AND session_status = N'Cancelled' AND cancelled_by_role = N'GUEST'
  AND  cancelled_at >= ? AND cancelled_at < ?;

-- Q-INCL (RetreatPackageDao.findSpaInclusions): dich vu trong goi + pham vi (ADR-M3-009)
SELECT psi.spa_service_id, psi.quantity, psi.quantity_scope, psi.choice_group, psi.max_guests, ss.service_name,
       ss.duration_minutes, ss.price, ss.category
FROM   package_spa_inclusion psi
JOIN   spa_service ss ON ss.spa_service_id = psi.spa_service_id
WHERE  psi.package_id = ? AND ss.is_active = 1
ORDER BY ss.service_name;

-- Q-PKG (RetreatPackageDao.findIncludedSpaSessions)  — so co dinh du phong cho goi KHONG co dong spa
SELECT included_spa_sessions FROM retreat_package WHERE package_id = ?;

-- Q-PKG-NAME (RetreatPackageDao.findPackageName)
SELECT package_name FROM retreat_package WHERE package_id = ?;

-- ===== DU LIEU CHO UC12 =====

-- Q-SHIFT (TherapistScheduleDao.findAvailableShiftsByDate) — L1, Q11
SELECT ts.schedule_id, ts.therapist_account_id, a.full_name, ts.work_date, ts.start_time, ts.end_time
FROM   therapist_schedule ts
JOIN   account a ON a.account_id = ts.therapist_account_id
WHERE  ts.work_date = ? AND ts.is_available = 1
  AND  a.account_type = N'Staff' AND a.is_active = 1
  AND  EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id
               WHERE ar.account_id = a.account_id AND r.role_name = ?)
ORDER BY ts.therapist_account_id, ts.start_time;

-- Q-ROOMS (TreatmentRoomDao.findSuitableByCategory) — ADR-M3-004, ADR-M3-008
SELECT treatment_room_id, room_name, room_type, status, capacity
FROM   treatment_room
WHERE  UPPER(room_type) = UPPER(?) AND status <> N'Maintenance'
ORDER BY treatment_room_id;

-- ===== GHI (SpaSessionDao) — chi goi tu SpaBookingEngine =====

-- Q-INSERT (insert) — 17 tham so; nguoi nhan co tai khoan: recipient_declaration_id = NULL; khach chi co ten: recipient_guest_profile_id = NULL
--   v3.1: them 3 cot booked_by_* (Q25); v3.8: them couple_group_id (NULL voi buoi don va dong thu nhat cua cap — dong thu nhat
--   duoc gan bang Q-SET-COUPLE ngay sau khi co session_id; dong thu hai mang session_id cua dong thu nhat)
INSERT INTO spa_session (room_booking_id, recipient_guest_profile_id, spa_service_id, therapist_account_id,
       treatment_room_id, session_date, start_time, end_time, session_status, is_extra,
       payment_mode, charge_amount, notes, recipient_declaration_id,
       booked_by_guest_profile_id, booked_by_declaration_id, booked_by_account_id, couple_group_id)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, N'Scheduled', ?, ?, ?, ?, ?, ?, ?, ?, ?);   -- lay khoa sinh bang Statement.RETURN_GENERATED_KEYS

-- Q-RESCHEDULE (updateSchedule) — AF11-2
UPDATE spa_session
SET    therapist_account_id = ?, treatment_room_id = ?, session_date = ?, start_time = ?, end_time = ?
WHERE  session_id = ? AND session_status = N'Scheduled';

-- Q-SET-COUPLE (setCoupleGroup) — v3.8, Q14: gan ma cap cho dong thu nhat (= chinh session_id cua no)
UPDATE spa_session SET couple_group_id = ? WHERE session_id = ?;

-- Q-COUPLE-PARTNER (findCouplePartnerId) — v3.8, Q14: buoi con lai cua cap (huy / doi lich ca cap); khong co dong = buoi don
SELECT p.session_id FROM spa_session s
JOIN   spa_session p ON p.couple_group_id = s.couple_group_id AND p.session_id <> s.session_id
WHERE  s.session_id = ? AND s.couple_group_id IS NOT NULL;

-- Q-STATUS (updateStatusByTherapist) — UC14: chi tu Scheduled, chi phien cua chinh therapist
UPDATE spa_session
SET    session_status = ?, completed_at = ?
WHERE  session_id = ? AND therapist_account_id = ? AND session_status = N'Scheduled';

-- Q-STATUS-ADMIN (updateStatusByAdmin) — UC14 do Admin lam trong workspace Therapist (Q22): bo dieu kien therapist
UPDATE spa_session
SET    session_status = ?, completed_at = ?
WHERE  session_id = ? AND session_status = N'Scheduled';

-- Q-CANCEL (cancelScheduled) — khach / le tan huy
UPDATE spa_session SET session_status = N'Cancelled'
WHERE  session_id = ? AND session_status = N'Scheduled';

-- Q-SESSION (findSessionById) — doc khong khoa, de Service / Engine kiem tra truoc khi khoa
SELECT session_id, room_booking_id, recipient_guest_profile_id, recipient_declaration_id, spa_service_id, therapist_account_id,
       treatment_room_id, session_date, start_time, end_time, session_status, is_extra, payment_mode, charge_amount
FROM   spa_session WHERE session_id = ?;

-- ===== DOC CHO MAN HINH =====

-- Q-DAILY (findDailyForTherapist) — UC13 buoc 1. Cot chung THERAPIST_COLUMNS + THERAPIST_FROM:
SELECT ss.session_id, ss.session_date, ss.start_time, ss.end_time, ss.session_status, ss.is_extra,
       COALESCE(a.full_name, rd.guest_name) AS guest_name, ta.full_name AS therapist_name,
       sv.service_name, tr.room_name, rb.assigned_villa_number
FROM   spa_session ss
LEFT JOIN guest_profile gp  ON gp.guest_profile_id  = ss.recipient_guest_profile_id   -- LEFT: nguoi nhan co the la khach chi co ten
LEFT JOIN account a         ON a.account_id         = gp.account_id
JOIN   account ta           ON ta.account_id        = ss.therapist_account_id
LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id
JOIN   spa_service sv       ON sv.spa_service_id    = ss.spa_service_id
JOIN   treatment_room tr    ON tr.treatment_room_id = ss.treatment_room_id
JOIN   room_booking rb      ON rb.room_booking_id   = ss.room_booking_id
WHERE  ss.therapist_account_id = ? AND ss.session_date = ?
  AND  ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')
ORDER BY ss.start_time;

-- Q-DAILY-ADMIN (findDailyForAdmin): nhu Q-DAILY, bo "ss.therapist_account_id = ? AND", ORDER BY ss.start_time, ss.session_id
--   KHONG chon ss.notes (danh sach ngay cua Admin khong mang du lieu rieng tu)

-- Q-DETAIL (findByIdAndTherapist): nhu Q-DAILY, them ", ss.notes" vao danh sach cot,
--   WHERE ss.session_id = ? AND ss.therapist_account_id = ? AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')
--   Khong con dieu kien ngay hom nay (Q20): therapist xem moi buoi duoc phan cong

-- Q-DETAIL-ADMIN (findByIdForAdmin): nhu Q-DETAIL, bo "AND ss.therapist_account_id = ?"

-- Cot cho man khach (GUEST_COLUMNS):
--   SELECT ss.session_id, ss.room_booking_id, ss.recipient_guest_profile_id, ss.recipient_declaration_id, ss.spa_service_id,
--          ss.session_date, ss.start_time, ss.end_time, ss.session_status, ss.is_extra, ss.payment_mode, ss.charge_amount,
--          sv.service_name, tr.room_name, a.full_name AS therapist_name, ss.therapist_account_id
--   FROM spa_session ss JOIN spa_service sv ... JOIN treatment_room tr ... JOIN account a ON a.account_id = ss.therapist_account_id

-- Q-MY (findUpcomingByRecipient) — lich sap toi cua MOT nguoi nhan co tai khoan (con hieu luc)
--   GUEST_COLUMNS WHERE ss.recipient_guest_profile_id = ? AND ss.end_time > ? AND ss.session_status = N'Scheduled' ORDER BY ss.start_time
-- Q-MY-DECL (findUpcomingByDeclaration): nhu Q-MY, thay bang "ss.recipient_declaration_id = ?"
-- Q-ROOM (findByRoomBooking) — moi buoi khong bi huy cua CA PHONG (cho trang lich trinh / M2 Itinerary)
--   GUEST_COLUMNS WHERE ss.room_booking_id = ? AND ss.session_status <> N'Cancelled' ORDER BY ss.start_time, ss.session_id
-- Q-OWNER (findByIdForRecipient) — moi trang thai, chi phien cua chinh nguoi nhan
--   GUEST_COLUMNS WHERE ss.session_id = ? AND ss.recipient_guest_profile_id = ?
-- Q-ROW (findRowById) — mot buoi bat ky, de Service tu kiem tra "nguoi nhan hoac thanh vien cung phong"
--   GUEST_COLUMNS WHERE ss.session_id = ?

-- Q-STAY-SESSIONS (findUpcomingByRoomBooking) — trang le tan: cac buoi Scheduled cua phong
SELECT ss.session_id, ss.start_time, ss.end_time, ss.is_extra, ss.payment_mode, ss.charge_amount,
       sv.service_name, tr.room_name, COALESCE(ga.full_name, rd.guest_name) AS guest_name, ta.full_name AS therapist_name
FROM   spa_session ss
JOIN   spa_service sv    ON sv.spa_service_id    = ss.spa_service_id
JOIN   treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id
LEFT JOIN guest_profile gp ON gp.guest_profile_id = ss.recipient_guest_profile_id
LEFT JOIN account ga       ON ga.account_id       = gp.account_id
LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id
JOIN   account ta        ON ta.account_id        = ss.therapist_account_id
WHERE  ss.room_booking_id = ? AND ss.session_status = N'Scheduled' AND ss.start_time > ?
ORDER BY ss.start_time;

-- ===== SUC KHOE (HealthProfileDao) — BR-03, ADR-M3-003: doc theo NGUOI NHAN cua buoi, khong theo tham so id ho so =====

-- Q-HEALTH (findPhysicalForTherapist)
SELECT hp.health_profile_id, hp.condition_name, hp.severity, hp.notes_encrypted
FROM   spa_session ss
JOIN   health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id
                          OR hp.declaration_id   = ss.recipient_declaration_id)
WHERE  ss.session_id = ? AND ss.therapist_account_id = ? AND ss.session_date = ?     -- ngay cua CHINH buoi do
  AND  ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')
  AND  hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 1 AND hp.is_deleted = 0
ORDER BY hp.health_profile_id;

-- Q-HEALTH-UNCONSENTED (countUnconsentedPhysicalForTherapist): chi dem
SELECT COUNT(*) FROM spa_session ss
JOIN   health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id
                          OR hp.declaration_id   = ss.recipient_declaration_id)
WHERE  ss.session_id = ? AND ss.therapist_account_id = ? AND ss.session_date = ?
  AND  hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 0 AND hp.is_deleted = 0;

-- Q-HEALTH-ADMIN / Q-HEALTH-UNCONSENTED-ADMIN (findPhysicalForAdmin, countUnconsentedPhysicalForAdmin):
--   nhu hai cau tren, bo "AND ss.therapist_account_id = ?"  (Admin giam sat, co audit — Q22)

-- Q-SHARED-PHYSICAL (countSharedPhysical) / Q-SHARED-PHYSICAL-DECL (countSharedPhysicalByDeclaration): chi DEM ho so da chia se,
--   dung cho canh bao mem "chua co ho so" o man chon nguoi (SpaSessionService.listMembers); khong doc noi dung
SELECT COUNT(*) FROM health_profile
WHERE  guest_profile_id = ?   /* hoac declaration_id = ? */ AND data_category = N'PHYSICAL_CONDITION'
  AND  consent_given = 1 AND is_deleted = 0;

-- ===== LUU TRU (RoomBookingDao cua M3, spa/support/dao) — Q5, Q7, Q15 =====

-- STAY_BODY (dung chung): cot cua ActiveStay
--   rb.room_booking_id, rb.booking_id, b.package_id, COALESCE(rb.assigned_villa_number, v.villa_number) AS villa_number, b.booking_code,
--   b.check_in_date, b.check_out_date, b.guest_profile_id, b.guest_count, COALESCE(ga.covered_guests, 2) AS covered_guests
--   FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id JOIN villa v ON v.villa_id = rb.villa_id
--   LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id

-- Q-STAYS-FOR-GUEST (findActiveStaysForGuest) — moi phong Checked-In ma khach la nguoi dat HOAC thanh vien
--   SELECT <STAY_BODY> WHERE rb.status = N'Checked-In'
--     AND (b.guest_profile_id = ? OR EXISTS (SELECT 1 FROM room_booking_member m
--          WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = ?))
--   ORDER BY b.check_in_date, rb.room_booking_id
--   (findActiveStayForGuest: ban "TOP 1 ... ORDER BY b.check_in_date DESC, rb.room_booking_id DESC" cho khach 1 phong)
-- Q-STAY-BY-ID (findActiveStayById): SELECT TOP 1 <STAY_BODY> WHERE rb.status = N'Checked-In' AND rb.room_booking_id = ?

-- Q-MEMBERS (findMembers): nguoi dat (is_booker = 1) UNION ALL thanh vien khac nguoi dat, ORDER BY is_booker DESC, full_name
-- Q-IS-MEMBER (isMemberOfStay): EXISTS nguoi dat HOAC EXISTS room_booking_member  → 1 / 0
-- Q-DECLARED (findDeclaredGuests): SELECT declaration_id, guest_name FROM residence_declaration WHERE room_booking_id = ? ORDER BY declaration_id
-- Q-SEARCH (searchActiveStays): TOP 50, chi Checked-In; khop so villa / booking_code / ten nguoi dat / ten thanh vien (LIKE ... ESCAPE '\')

-- ===== CHO MODULE 5 (BR-02) =====

-- Q-UNFINISHED (countUnfinishedByRoomBooking) — GIU trong DAO cho tuong thich; M5 hien KHONG goi ham nay (xem §7.2, DEP-M3-9)
SELECT COUNT(*) FROM spa_session WHERE room_booking_id = ? AND session_status = N'Scheduled';

-- ===== FOLIO — ADR-M3-006 =====

-- Q-FOLIO (FolioDao.findOpenByRoomBookingForUpdate) — tra folio_id hoac NULL; co UPDLOCK
SELECT f.folio_id
FROM   folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
WHERE  f.room_booking_id = ? AND f.folio_status = N'Open';
-- Q-FOLIO-RO (FolioDao.findOpenByRoomBooking) — nhu tren nhung KHONG khoa; dung o trang le tan de hien "folioOpen"

-- Q-CHARGE (FolioLineItemDao.insertCharge) — M3 truyen:
--   chargeType = 'Extra Spa Session', sourceModule = 'M3'
--   dat:  amount = charge_amount,  description = N'Spa: <service_name> - session #<id>'
--   huy:  amount = -charge_amount, description = N'Huỷ spa: <service_name> - session #<id>'
INSERT INTO folio_line_item (folio_id, charge_type, description, amount, charge_date, source_module)
VALUES (?, ?, ?, ?, ?, ?);

-- Q-AUDIT (AuditLogDao.insert)
INSERT INTO audit_log (account_id, action, entity_affected, details) VALUES (?, ?, ?, ?);
```

> **Tham số `(? IS NULL OR session_id <> ?)`:** truyền `excludeSessionId` hai lần; khi đặt mới dùng `ps.setNull(i, Types.INTEGER)`.
>
> **Q-LOCK-RB và thứ tự khoá.** Q-LOCK-RB đứng đầu chuỗi khoá; vì nó đọc `spa_villa_guest_allowance` bằng `LEFT JOIN` (không khoá bảng đó), thêm cột hạn mức không đổi thứ tự khoá của ADR-M3-001.
>
> **Khoá người nhận khi là khách chỉ có tên.** Không có dòng `guest_profile` để khoá (Q-LOCK-GP bị bỏ qua). Hai request đồng thời cho **cùng** khách đó vẫn tuần tự vì cả hai đã khoá cùng `room_booking` ở Q-LOCK-RB (mọi buổi của người này thuộc đúng phòng đó). Không có race giữa hai phòng khác nhau vì I5 xét theo người nhận trong từng phòng.
>
> **Thống nhất với module khác:** `FolioDao.findOpenByRoomBookingForUpdate` trả `Integer` (giống code Module 4). `FolioLineItemDao.insertCharge` là method chung cho mọi module, thay cho các method riêng từng module. Hai interface này nằm ở `spa/support/dao` (bản của Module 3) — xem ADR-M3-010.

---

## 6. Dynamic Modeling

> Các sơ đồ dưới đây vẽ theo code ở commit `2bd0764`. Tên câu SQL (`Q-…`) trỏ về §5.2.3. Khoá người nhận (`RecipientKey`) là số nguyên: **dương** = `guest_profile_id`, **âm** = −`declaration_id` (khách chỉ có tên trong bản khai lưu trú).

### 6.1. Sequence — Happy Path: UC11 + UC12, thành viên cùng phòng đặt buổi trong gói

```plantuml
@startuml M3_UC11_HappyPath
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor       "Guest M\n(room member)"          as G
participant "SpaAccess\nFilter"               as F
participant "ScheduleSpa\nSessionServlet"     as C
participant "SpaSession\nServiceImpl"         as S
database    "SQL Server\nTheGrandHaven"       as DB
participant "SpaBooking\nEngine"              as E
participant "SpaAvailability\nServiceImpl"    as A
participant "SpaSlot\nFinder"                 as SF

== Steps 1-2: Open the booking page (choose a room if there are several) ==
G -> F : GET /spa/schedule
F -> F : BR-03 layer 1: GUEST | MANAGER logged in? (SpaAuth)
F -> C : chain.doFilter
C -> S : getBookingPage(guestProfileId = M (from session),\nroomBookingId = stay | null)
S -> DB : findActiveStayById(stay) + isMemberOfStay, or\nfindActiveStaysForGuest(M): 0 stays -> M3-002;\n>1 stays, none chosen -> M3-019 (redirect /spa/stays)
S -> DB : Q-INCL, Q-CREDIT, Q-CREDIT-SVC, RoomPeople\n(Q-MEMBERS + Q-DECLARED), Q-MY / Q-MY-DECL per person
S -> S : PackageCredits.load -> included = package x guests x nights;\nCreditCalculator -> remainingTotal
S --> C : SpaBookingPageResponse(includedServices, remainingTotal,\npaidServices + includedAvailable, mySessions (WHOLE ROOM),\nstayCount, memberCount, first/lastBookableDate)
C --> G : forward views/spa/spa-booking.jsp

== Steps 3-5: Choose service, recipient and date -> UC12 ==
G -> C : GET /spa/schedule/slots?spaServiceId=1&date=2026-10-21\n&mode=INCLUDED&stay=1&member=-4
C -> S : findSlots(M, GuestSlotRequest{1, date, INCLUDED, preferred = null,\nexclude = null, roomBookingId = 1, recipient = -4})
S -> S : recipientOf(): key must be in the room's RoomPeople, else M3-014;\ndate in [check_in, lastSpaDay]; checkModeAllowed -> M3-005 / 006 / 018
S -> A : findAvailableSlots(SlotQuery{recipient = -4, roomBookingId = 1, ...})
A -> DB : Q-SHIFT, Q-ROOMS, Q-BLOCKING(date, null)
A -> SF : find(SlotFinderInput)
note right of SF
  09:00-22:00, 15-min step, inside one shift,
  15-min break between sessions. Couples Massage:
  booked as a PAIR only (v3.8) - see 6.9
end note
SF --> A : SlotFinderResult(slots, entries, reason = NONE)
A --> S : SlotSearchResponse
S --> C : SlotSearchResponse
note over S, C : No slot left -> suggestedDates (AF11-1). Date range: getDayAvailability -> MANY | FEW | NONE
C -> S : guestSessionsLeftOnDate(M, stay, recipient = -4, date)
S -> DB : Q-DAY-COUNT(recipient, session_date)
note right of DB : RR-LH-1 (display only): X = spa.guest.maxSessionsPerDay (3)\n- non-cancelled sessions that day
C --> G : forward views/spa/spa-time-slot.jsp ("X sessions left today"; X = 0 -> warning, confirm hidden)

== Steps 6-7: Confirm -> lock (ADR-M3-001) ==
G -> G : confirm box: "Confirm this spa session? Max 3 per guest per day, X left"
G -> C : POST /spa/schedule (spaServiceId=1, startTime=2026-10-21T10:30,\ntherapistAccountId=7, notes, stay=1, member=-4, _csrf)
C -> S : bookIncludedSession(M, actorAccountId, SpaBookingRequest)
note right of C : validate format; stay / member are only suggestions,\nthe service always re-checks
activate S
S -> S : requireStay + recipientOf (M3-002 / M3-014); SpaTimeRules.validate:\nstart >= now + lead, 15-min step from 09:00, opening hours, inside stay
S -> S : notesEnc = SpaCrypto.encrypt(notes)  (Data BR #5, AES-256-GCM "v1:")
S -> DB : BEGIN TRAN; SET LOCK_TIMEOUT 5000
S -> E : lockAndValidate(conn, BookingCommand{INCLUDED, rb=1,\nrecipient=-4, therapist=7})
E -> DB : Q-LOCK-RB(1) -> (Q-LOCK-SS on reschedule) ->\nQ-LOCK-GP(recipient; skipped for a name-only guest)\n-> Q-LOCK-TH(7)
E -> DB : Q-CREDIT, Q-CREDIT-SVC (D3: recount UNDER lock);\nremainingTotal > 0 && remainingForService > 0
E -> DB : Q-SHIFT-COVER(7, date, 10:30, 11:30) -> 1;\nQ-OVL-T (+/- 15 min), Q-OVL-G | Q-OVL-D -> 0
E -> DB : Q-ROOMS -> each room by ascending id:\nQ-LOCK-TR(id) -> isRoomAvailable (capacity 1: Q-OVL-R;\ncapacity 2: Q-ROOM-OVERLAPS + RoomSharing, only for\nold unpaired couple sessions; pairs: see 6.9)
E --> S : LockedSlot(room)
S -> E : requireGuestDailySessionLimit(conn, cmd)  [RR-LH-1: guests only]
E -> DB : Q-DAY-COUNT(recipient, session_date) >=\nspa.guest.maxSessionsPerDay? -> ROLLBACK, M3-024
S -> E : insertSession(conn, slot, cmd)  [Q-INSERT, Scheduled, is_extra = 0]
E -> DB : INSERT spa_session -> session_id = 101;\nAuditLogDao.insert(CREATE, spa_session#101,\nSpaSessionScheduled)
S -> DB : COMMIT
S --> C : SpaSessionResponse (re-read with Q-ROW)
deactivate S
C --> G : flash "Booked ..." + redirect /itinerary?stay=1 (Module 2 Itinerary page)
@enduml
```

> **Giới hạn khách tự đặt (RR-LH-1).** Mỗi người nhận có tối đa `spa.guest.maxSessionsPerDay` (mặc định 3) buổi chưa huỷ trong một ngày, tính cả buổi trong gói lẫn buổi trả phí. Kiểm tra chạy **sau** `lockAndValidate`, trong cùng transaction (đã giữ khoá `room_booking` và `guest_profile` của người nhận) nên hai lần bấm đồng thời không vượt giới hạn. **Đổi giờ** (`rescheduleSession`) dùng cùng kiểm tra, loại trừ chính buổi đang đổi: đổi giờ trong cùng ngày luôn được, đổi sang ngày đã đủ 3 buổi bị `M3-024`. Lễ tân (§6.5) không bị giới hạn.
>
> **Sau khi đặt / đổi / huỷ**, Servlet chuyển về trang **Lịch trình (Module 2) `/itinerary?stay=<roomBookingId>`** kèm thông báo (`SpaFlash`), không còn trang `confirmation` làm đích mặc định. `GET /spa/schedule/confirmation?id=` vẫn tồn tại và hiển thị một buổi (§9.1). Trang Itinerary của Module 2 lấy buổi spa bằng `SpaSessionService.getStaySessions` và bằng SQL riêng trên `spa_session` (DEP-M3-2).

### 6.2. Sequence — Error Path: EF11-1 hai khách tranh cùng therapist

```plantuml
@startuml M3_EF11_1_RaceCondition
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Guest A" as GA
actor "Guest B" as GB
participant "SpaBookingEngine" as E
database "SQL Server" as DB

GA -> E : [A] lockAndValidate(rbA, T1, 14:00)
GB -> E : [B] lockAndValidate(rbB, T1, 14:00)
E -> DB : [A] UPDLOCK room_booking A, guest A,\naccount T1 (then the rooms)
DB --> E : [A] OK - lock held
E -> DB : [B] UPDLOCK room_booking B, guest B,\naccount T1 ...
note right of DB : [B] WAITS on the account T1 row\n(A holds the UPDLOCK)
E -> DB : [A] Q-OVL-* -> 0; INSERT spa_session;\nCOMMIT -> releases the lock
DB --> E : [B] gets the lock on T1
E -> DB : [B] Q-OVL-T(T1, 14:00-15:00 +/- 15 min)
DB --> E : [B] 1 (A's session was just committed)
E -> DB : [B] ROLLBACK
E --> GB : BusinessException M3-007\n"Slot was just taken. Please choose another slot"
E --> GA : success

== Variant: B times out on LOCK_TIMEOUT or is chosen as deadlock victim ==
DB --> E : [B] SQLException 1222 / 1205
E -> DB : [B] ROLLBACK
E --> GB : BusinessException M3-007\n(SpaTransaction.mapSql)
@enduml
```

### 6.3. Sequence — Error Path: hai thành viên tranh buổi trong gói cuối cùng (D3)

```plantuml
@startuml M3_D3_SharedCreditRace
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Booker P" as P
actor "Member M" as M
participant "SpaBookingEngine" as E
database "SQL Server" as DB

note over DB : room_booking 1: quota = 3, used 2 -> 1 left
P -> E : [P] lockAndValidate(rb 1, T1, 10:00)
M -> E : [M] lockAndValidate(rb 1, T2, 15:00)\n(different therapist, different time)
E -> DB : [P] Q-LOCK-RB(1) -> OK
E -> DB : [M] Q-LOCK-RB(1)
note right of DB : [M] WAITS on the room_booking 1 row
E -> DB : [P] Q-CREDIT -> 2 < 3 -> INSERT; COMMIT
DB --> E : [M] gets the lock on room_booking 1
E -> DB : [M] Q-CREDIT -> 3 = 3
E -> DB : [M] ROLLBACK
E --> M : BusinessException M3-005\nroom has no package sessions left ->\nsuggest a paid session (the "Paid sessions"\ngroup is always shown - Q6)
@enduml
```

### 6.4. Sequence — UC11 mở rộng: khách đặt buổi trả phí (ADR-M3-006)

```plantuml
@startuml M3_PaidSession_Guest
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Guest M" as G
participant "ScheduleSpa\nSessionServlet" as C
participant "SpaSession\nServiceImpl" as S
database "SQL Server" as DB
participant "SpaBooking\nEngine" as E

G -> C : GET /spa/schedule?stay=1
C -> S : getBookingPage(M, 1)
S -> DB : Q-CREDIT, Q-CREDIT-SVC\n(e.g. remainingTotal = 1, service 2 is not in the package)
S --> C : SpaBookingPageResponse(paidServices + price;\nincludedAvailable = true for services still\nbookable in the package)
G -> C : GET /spa/schedule/slots?...&mode=PAID&stay=1&member=...
note right of C
  UC12 as in 6.1; checkModeAllowed:
  service still bookable in the package -> M3-018
end note
G -> G : confirm box "X sessions left today" (as in 6.1)
G -> C : POST /spa/schedule/paid (spaServiceId, startTime,\ntherapistAccountId, paymentMode = ROOM | PAY_AT_USE,\nnotes, stay, member)
C -> S : bookPaidSession(M, actor, PaidSpaBookingRequest)
S -> DB : BEGIN; SET LOCK_TIMEOUT 5000
S -> E : lockAndValidate(cmd{PAID, paymentMode})
E -> DB : locks per ADR-M3-001
E -> DB : Q-CREDIT, Q-CREDIT-SVC under the lock\n(+ is the service part of the package?)
alt service still bookable in the package (CreditStatus.paidAllowed = false)
  E -> DB : ROLLBACK
  E --> G : M3-018 "This service still has package sessions -\nplease book a package (free) session"
else service no longer bookable in the package
  E -> DB : Q-SHIFT-COVER, Q-OVL-*, room -> 0
  S -> E : requireGuestDailySessionLimit(conn, cmd)
  note right of E : RR-LH-1: paid sessions count too;\n>= 3 sessions / person / day -> ROLLBACK, M3-024
  S -> DB : SpaServiceDao.findActiveById\nprice = 110.00 (NEVER taken from the request)
  S -> E : insertSession(Scheduled, is_extra = 1,\npayment_mode, charge_amount = 110.00)
  E -> DB : Q-FOLIO(rb)
  alt no Open folio
    E -> DB : ROLLBACK
    E --> G : M3-011
  else an Open folio exists
    E -> DB : Q-CHARGE ('Extra Spa Session', 110.00,\n'Spa: Hot Stone Therapy - session #102', 'M3')
    E -> DB : audit_log (SpaSessionScheduled, SpaChargePosted)
    S -> DB : COMMIT
    C --> G : flash + redirect /itinerary?stay=1
  end
end
@enduml
```

> `PAY_AT_USE` khác `ROOM` ở **một** cột (`payment_mode`). Module 3 không thu tiền ở cả hai chế độ (Q3); giao diện ghi rõ "Cộng vào phòng" hoặc "Thanh toán tại quầy khi sử dụng dịch vụ".

### 6.5. Sequence — UC15 lễ tân đặt buổi (trả phí / trong gói) và huỷ buổi (AD 3.7, L21)

```plantuml
@startuml M3_UC15_Reception
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor Receptionist as RC
participant "ReceptionSpa\nServlet" as C
participant "ReceptionSpa\nServiceImpl" as S
database "SQL Server" as DB
participant "SpaBooking\nEngine" as E

RC -> C : GET /spa/reception?keyword=V-101
C -> S : searchStays("V-101")
note right of S : villa number, booking code, booker or member name (Q-SEARCH)
S -> DB : RoomBookingDao.searchActiveStays(keyword)
S --> C : List<StaySearchResponse>(villa, booker, member count)\n- NO health data
RC -> C : GET /spa/reception/stay?roomBookingId=1
C -> S : getStayPage(1)
S -> DB : findMembers(1), RoomPeople(1) (+ name-only guests),\nQ-INCL, Q-CREDIT, Q-STAY-SESSIONS(1, now),\nSpaServiceDao.findAllActive(), Q-FOLIO-RO
S -> DB : findActiveStaysForGuest(booker) -> stayChoices\n(the "Stay package" dropdown: same-booker stays, Q21)
S --> C : ReceptionStayPageResponse(members, recipients,\nstayChoices, includedTotal, remainingTotal,\nservices + price + includedAvailable,\nupcomingSessions, folioOpen, lastBookableDate)

== Book a paid session (service with includedAvailable is blocked - Q6); mode=INCLUDED: package C, Q28 ==
RC -> C : POST /spa/reception/book (roomBookingId=1,\nrecipientGuestProfileId=-4 | 2, spaServiceId,\nstartTime, therapistAccountId, paymentMode)
C -> S : bookExtraSession(actor, ExtraSpaBookingRequest)
S -> S : RoomPeople.contains(RoomPeople.of(rb),\nrecipientKey) - otherwise M3-014
S -> S : SpaTimeRules.validate (M3-010 / M3-002)
S -> DB : BEGIN
S -> E : lockAndValidate(cmd{PAID})
note right of E : Q6 re-check under the lock: service still bookable\nin the package -> M3-018
E -> DB : INSERT spa_session (Scheduled, is_extra=1,\npaymentMode, charge_amount)
E -> DB : Q-FOLIO (none -> ROLLBACK, M3-011) -> Q-CHARGE
E -> DB : audit_log (SpaSessionScheduled, SpaChargePosted)
S -> DB : COMMIT
C --> RC : redirect /spa/reception/stay?roomBookingId=1&booked=<id>
note over S, E
  mode=INCLUDED (package C, Q28): cmd{INCLUDED}, no paymentMode,
  no Q-FOLIO / Q-CHARGE; quota re-checked under the lock
  -> M3-005 / M3-006 (NEVER switches to paid automatically)
end note

== Cancel a session (guest asks at the desk / resort-side incident) ==
RC -> C : POST /spa/reception/cancel (sessionId=105,\nreasonCode=OTHER, reason="Therapist is sick")
C -> S : cancelSession(actor, ReceptionCancelRequest)
S -> S : reason not empty, <= 200 chars (M3-001)
S -> DB : BEGIN
S -> E : cancel(conn, CancelCommand{105, RECEPTIONIST\n(ADMIN when byAdmin), reasonCode, reason})
E -> DB : Q-SESSION (reads room_booking_id) -> Q-LOCK-RB\n-> Q-LOCK-SS(105)
E -> E : status = Scheduled && now < start_time\n(no 24h rule; already started -> M3-009)
E -> DB : Q-CANCEL (0 rows -> M3-009)
alt is_extra = 1
  E -> DB : Q-FOLIO -> Q-CHARGE (amount = -charge_amount,\n"Spa cancellation: ... - session #105")
end
E -> DB : audit_log (SpaSessionCancelled, details.reason,\ndetails.reasonCode, details.cancelledBy = RECEPTIONIST)
S -> DB : COMMIT
C --> RC : redirect /spa/reception/stay?roomBookingId=1&cancelled=105
@enduml
```

> **Lễ tân không bị giới hạn khách tự đặt / tự huỷ (Q31).** `ReceptionSpaServiceImpl` gọi `engine.lockAndValidate` / `engine.cancel` nhưng **không** gọi `requireGuestDailySessionLimit` hay `requireGuestCancelQuota`; buổi lễ tân huỷ mang `cancelled_by_role = 'RECEPTION'` nên không được tính vào hạn mức tự huỷ của khách.

### 6.6. Sequence — UC13 Therapist mở Session Details (BR-03)

```plantuml
@startuml M3_UC13_SessionDetail
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Therapist T1" as T
participant "SpaAccess\nFilter" as F
participant "SessionDetail\nServlet" as C
participant "TherapistSession\nServiceImpl" as S
database "SQL Server" as DB
participant "HealthProfile\nDaoImpl\n(spa.support.dao)" as H
participant "SpaSession\nDaoImpl" as D

T -> F : GET /spa/therapist/session?id=101
F -> F : BR-03 layer 1: role = THERAPIST?\n(MANAGER enters by role, Q29 - see 6.10)
F -> C : chain.doFilter
C -> S : getSessionDetail(therapistAccountId = 2\n(from session), sessionId = 101)
S -> D : findByIdAndTherapist(101, 2)  [Q-DETAIL]
alt not T1's session (or Cancelled / does not exist)
  D --> S : null
  S --> C : BusinessException M3-003\n(404, does not reveal that the session exists)
else T1's own session, ANY day (Q20: no "today only" limit)
  S -> DB : BEGIN (same connection for read + audit - ADR-001 rule 9)
  S -> H : findPhysicalForTherapist(conn, 101, 2,\nrow.sessionDate)  [Q-HEALTH - BR-03 layer 2]
  H -> DB : PHYSICAL_CONDITION, consent=1, is_deleted=0,\nper RECIPIENT (guest_profile_id OR declaration_id)
  S -> H : countUnconsentedPhysicalForTherapist(conn,\n101, 2, row.sessionDate)  [count only]
  S -> S : SpaCrypto.decrypt(notes_encrypted) +\nSpaCrypto.decrypt(spa_session.notes)\n(NULL / '' skipped)
  S -> DB : AuditLogDao.insert(conn, READ, health_profile,\n{"sessionId":101,"records":n,"healthStatus":"PROVIDED"})
  S -> DB : COMMIT
  S --> C : SessionDetailResponse(healthStatus =\nPROVIDED | NOT_CONSENTED | NONE)  [EF13-1]
end
C --> T : views/spa/session-detail.jsp
@enduml
```

### 6.7. Sequence — Khách huỷ buổi (AF11-2, Q10, L21)

```plantuml
@startuml M3_GuestCancel
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Guest M\n(recipient or room member)" as G
participant "ItineraryServlet\n(Module 2)" as I
participant "CancelSpa\nSessionServlet" as C
participant "SpaSession\nServiceImpl" as S
database "SQL Server" as DB
participant "SpaBooking\nEngine" as E

G -> I : GET /itinerary?stay=1
I -> S : guestCancelsLeftToday({rooms of the cancellable sessions})
note right of S : RR-LH-1: display only
S -> DB : RoomBookingDao.findActiveStayById;\nQ-GUEST-CANCEL-COUNT(rb, [00:00 today, 00:00 tomorrow))
S --> I : left = max(spa.guest.minCancelsPerRoomPerDay (2),\nspa.guest.maxCancelsPerPersonPerDay (1) x guest_count)\n- already cancelled
I --> G : Cancel button + confirm box "X cancellations left today";\nX = 0 -> the Cancel button is replaced by a notice\n(the Reschedule button stays)
G -> G : confirm box (data-confirm): "Confirm cancelling ...\nTo change the time, use Reschedule"
G -> C : POST /spa/schedule/cancel (sessionId=102, stay, _csrf)
C -> S : cancelSession(M, actor, 102)
S -> DB : Q-ROW(102); M is the recipient or\nRoomBookingDao.isMemberOfStay(session's room, M)?\n(no -> M3-003)
S -> DB : BEGIN
S -> E : cancel(conn, CancelCommand{102, GUEST,\nguestProfileId = session's recipient key, actor})
E -> DB : Q-SESSION -> Q-LOCK-RB (returns guest_count)\n-> Q-LOCK-SS(102)
E -> E : session's recipient key matches CancelCommand?\n(no -> M3-003); status = Scheduled? (no -> M3-009)
E -> E : policy.canChange(start_time, now)?\n(now < start_time - 24h; no -> M3-008)
E -> E : requireGuestCancelQuota:\nquota = policy.guestCancelQuota(guest_count)
note right of E : RR-LH-1: guest self-cancellation ONLY
E -> DB : Q-GUEST-CANCEL-COUNT(rb, [00:00 today,\n00:00 tomorrow)) -> cancelled >= quota?\n-> ROLLBACK, M3-025
E -> DB : Q-CANCEL (0 rows -> M3-009)
alt is_extra = 1
  E -> DB : Q-FOLIO (none -> ROLLBACK, M3-011)
  E -> DB : Q-CHARGE (amount = -110.00,\n"Spa cancellation: Hot Stone Therapy - session #102")
end
E -> DB : audit_log (SpaSessionCancelled,\ndetails.cancelledBy = GUEST)
S -> DB : COMMIT
C --> G : flash "Cancelled" + redirect\n/itinerary?stay=<session's roomBookingId>
@enduml
```

> **Hạn mức tự huỷ của khách (RR-LH-1).** Mỗi phòng được tự huỷ `max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay × guest_count)` lần trong một ngày (mặc định `max(2, 1 × số người)`), tính theo ngày bấm huỷ (`cancelled_at`) và tính lại từ 00:00. Huỷ buổi của bất kỳ ai trong phòng đều tính chung. Chỉ đếm các buổi có `cancelled_by_role = 'GUEST'`: lễ tân, therapist, Admin huỷ (§6.5, §6.12) và đổi giờ không tính và không bị chặn. Kiểm tra chạy dưới khoá `room_booking` nên hai lần huỷ đồng thời của cùng phòng không vượt hạn mức.

> **Massage đôi (v3.8, Q14).** Nếu buổi thuộc một cặp (`couple_group_id` khác `NULL`), sau khi khoá buổi được chọn, `SpaBookingEngine.cancel` tìm buổi còn lại (`Q-COUPLE-PARTNER`), khoá nó và — khi nó còn `Scheduled` — huỷ cùng transaction, cùng người huỷ và lý do (audit của buổi kia có `cancelledWithCoupleSessionId`); buổi trả phí ghi một dòng phí âm cho **mỗi** dòng. Hạn 24 giờ và hạn mức tự huỷ chỉ xét buổi được chọn (hai buổi cùng giờ); một cặp tính **1** lượt tự huỷ (`Q-GUEST-CANCEL-COUNT` đếm theo cặp). Áp cho mọi người huỷ (khách, lễ tân, therapist, Admin). Sơ đồ trên vẽ buổi đơn nên không đổi.

### 6.8. State Machine — `spa_session.session_status`

```plantuml
@startuml M3_SpaSession_StateMachine
skinparam backgroundColor #FAFAFA
skinparam StateBackgroundColor #D5E8F0
skinparam StateBorderColor #2E75B6

state "No-Show" as NS

[*] --> Scheduled : UC11 trong goi /\nUC11 mo rong tra phi (ROOM | PAY_AT_USE) /\nUC15 le tan dat (tra phi | trong goi - goi C)

Scheduled --> Scheduled : AF11-2 doi lich\n[now < start_time - 24h, nguoi nhan hoac thanh vien cung phong]
Scheduled --> Scheduled : doi therapist (goi B)\n[le tan | Admin, now < start_time; giu gio + phong]
Scheduled --> Cancelled : khach huy\n[now < start_time - 24h, nguoi nhan hoac thanh vien cung phong]\n(tra phi: ghi dong phi am)
Scheduled --> Cancelled : le tan huy\n[now < start_time, ma ly do + ly do]\n(tra phi: ghi dong phi am)
Scheduled --> Cancelled : therapist huy buoi cua minh (goi B)\n[now < end_time, ma ly do co dinh]\n(tra phi: ghi dong phi am)
Scheduled --> Cancelled : Admin huy (goi B)\n[now < end_time, ma ly do + ly do]\n(tra phi: ghi dong phi am)
Scheduled --> Completed : UC14 therapist duoc phan cong\n[now > start_time + 50% thoi luong (Q30)]  completed_at = now
Scheduled --> Completed : UC14 le tan | Admin (goi A)\n[now >= end_time]  completed_at = now
Scheduled --> NS : UC14 AF14-1 therapist [now >= start_time] |\nle tan | Admin [now >= end_time]

Completed --> NS : Admin hieu chinh (goi A)\n[ly do; giu phi / credit]
NS --> Completed : Admin hieu chinh (goi A)\n[ly do; giu phi / credit]
Completed --> Cancelled : Admin hieu chinh (goi A)\n[ly do; hoan credit / dong phi am, can folio mo]
NS --> Cancelled : Admin hieu chinh (goi A)\n[ly do; hoan credit / dong phi am, can folio mo]
Cancelled --> [*]

note right of Scheduled
  Chiem khung gio cua therapist,
  phong (theo capacity) va nguoi nhan (L4).
  Chan check-out (BR-02), ke ca khi da qua
  gio ket thuc ma chua ai dong (KHONG tu dong).
end note
note bottom of NS
  Buoi trong goi KHONG hoan (L6) - tru khi Admin
  hieu chinh thanh Cancelled.
  Buoi tra phi giu nguyen dong phi.
end note
@enduml
```

> **⚠️ Invariant bất biến:**
>
> 1. `Cancelled` là trạng thái **kết thúc tuyệt đối**. `Completed` và `No-Show` kết thúc đối với luồng thường; chỉ **Admin hiệu chỉnh** mới đưa chúng sang trạng thái khác (invariant 7). `SpaSessionStatus.canTransitionTo()` là nguồn sự thật duy nhất của luồng thường (đúng 4 cặp: `Scheduled →` bốn trạng thái), `SpaSessionStatus.canCorrectTo()` là nguồn sự thật của hiệu chỉnh. Giá trị `'Pending Payment'` còn trong CHECK của DDL (di sản bản 001) nhưng **không** thuộc state machine của Module 3.
> 2. Không `DELETE` dòng `spa_session`.
> 3. Đóng buổi (`Completed` / `No-Show`) do **người** thực hiện: therapist **được phân công** (`WHERE therapist_account_id = ?`, Q-STATUS), lễ tân hoặc Admin (Q-CLOSE). **Không có tự đóng** (Q26) — buổi quá giờ kết thúc mà chưa ai đóng vẫn là `Scheduled`. Mỗi lần đóng ghi `outcome_source` (`THERAPIST` / `RECEPTION` / `ADMIN`), `outcome_by_account_id`, `outcome_recorded_at`.
> 4. Mọi `UPDATE session_status` dùng compare-and-set (`AND session_status = 'Scheduled'`; hiệu chỉnh: `AND session_status = <trạng thái cũ>`) để hai thao tác đồng thời không ghi đè nhau. CAS trả 0 dòng → `M3-009`.
> 5. Hạn 24h (Q10) **chỉ áp cho khách**: đổi / huỷ khi `now < start_time − 24h`; còn **đúng** 24h hoặc ít hơn → `M3-008`. Lễ tân huỷ không áp hạn này nhưng phải trước giờ bắt đầu (`M3-009` nếu đã bắt đầu), có mã lý do và lý do. Therapist (chỉ buổi của mình, khác → `M3-003`) và Admin huỷ **đến hết giờ kết thúc**; từ giờ kết thúc trở đi → `M3-022` và phải dùng hiệu chỉnh (Q27).
> 6. **Điều kiện đóng buổi.** Therapist: `SpaDemoConfig.canRecordOutcome(now, startTime)` — từ giờ bắt đầu, sai → `M3-009`; riêng `Completed` còn phải qua `SpaDemoConfig.canComplete(now, startTime, endTime)` — **quá 50% thời lượng** (`now − startTime > (endTime − startTime) / 2`, nghiêm ngặt), sai → `M3-023` (Q30; `No-Show` không bị giới hạn này). Lễ tân và Admin: `SpaDemoConfig.canStaffClose(now, startTime, endTime)` — từ **giờ kết thúc**, sai → `M3-021`. Khi bật chế độ demo (`GH_SPA_DEMO_MODE` hoặc `-Dgh.spa.demoMode=true`, Q23) cả hai được đóng **sớm hơn trong cùng ngày** để trình diễn; audit của therapist ghi `demoEarlyOutcome = true` (`Completed`: chưa quá 50% thời lượng; `No-Show`: trước giờ bắt đầu). Chế độ demo **tắt** theo mặc định và không bật trong môi trường vận hành.
> 7. **Hiệu chỉnh của Admin (Q26):** chỉ từ `Completed` / `No-Show` (`canCorrectTo`), lý do bắt buộc ≤ 500 ký tự (hằng `SpaServiceFactory.CORRECTION_REASON_MAX`, khác hạn 200 của lý do huỷ ở lễ tân) (`M3-001`), buổi chưa đóng hoặc đã huỷ → `M3-009`; trạng thái đích trùng trạng thái hiện tại → `M3-001`. `Completed` ↔ `No-Show` giữ nguyên phí / credit (L6) và ghi lại người đóng = `ADMIN` kèm `outcome_correction_reason`. → `Cancelled` xoá người đóng và `completed_at`, ghi người huỷ `ADMIN` với `cancel_reason_code = 'OUTCOME_CORRECTION'`; buổi trong gói tự trả lại hạn mức (buổi huỷ không tính), buổi trả phí ghi dòng phí âm và **cần folio còn mở** (`M3-011`, giữ nguyên trạng thái đã đóng).
> 8. Đổi therapist (Q27) không đổi `session_status`, giữ nguyên giờ và phòng; CAS theo `Scheduled` và therapist cũ; chỉ trước giờ bắt đầu.

### 6.9. Sequence — Buổi đôi trong phòng đôi (ADR-M3-008, Q14) — v3.8: đặt theo cặp

```plantuml
@startuml M3_CouplesRoom
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Guest A\n(recipient)" as A
actor "Guest C\n(other villa,\nwith guest D)" as Cc
participant "ScheduleSpa\nSessionServlet" as C
participant "SpaSession\nServiceImpl" as S
participant "SpaBooking\nEngine" as E
database "SQL Server" as DB

note over DB
  Serenity Suite (id 11), capacity = 2, Couples Therapy.
  Couples Massage (service 7, 60 min, price 90 = whole pair).
  Villa rb 1: guests A and B; package covers 2 sessions.
end note

== Find a time for the pair (UC12) ==
A -> C : GET /spa/schedule/slots?spaServiceId=7&date=...\n&mode=INCLUDED&stay=1&member=A&partner=B
C -> S : findSlots(A, GuestSlotRequest{..., partner = B})
S -> S : partnerOf(): B in RoomPeople(rb 1), B != A,\nroom has >= 2 guests (else M3-026)
S -> DB : Q-SHIFT, Q-ROOMS, Q-BLOCKING
S -> S : SpaSlotFinder, pair mode: 2 free therapists\n+ 1 EMPTY couple room; A or B busy -> YOUR_BOOKING
S --> C : slots with two therapists ("15:00  T1 & T2")
C --> A : spa-time-slot.jsp (price shown "for the pair")

== Book the pair in ONE transaction ==
A -> C : POST /spa/schedule (slot=15:00|T1|T2, member=A,\npartner=B, stay=1, _csrf)
C -> S : bookIncludedSession(A, actor, SpaBookingRequest{\npartner = B, partnerTherapist = T2})
S -> DB : BEGIN TRAN
S -> E : lockAndValidatePair(cmd A/T1, cmd B/T2)
E -> E : requirePairShape: same villa, service, start, kind;\nA != B (else M3-026); T1 != T2 (else M3-007)
E -> DB : Q-LOCK-RB(1) once -> Q-LOCK-GP(A, B ascending)\n-> Q-LOCK-TH(T1, T2 ascending)
E -> DB : Q-CREDIT, Q-CREDIT-SVC: 2 sessions needed\n(only 1 left -> M3-005 / M3-006)
E -> DB : T1 and T2: Q-SHIFT-COVER, Q-OVL-T (+/- break);\nA and B: Q-OVL-G | Q-OVL-D -> 0
E -> DB : Q-ROOMS (capacity >= 2) -> Q-LOCK-TR(11)\n-> Q-ROOM-OVERLAP-IDS(11, 15:00-16:00) -> empty
E --> S : LockedPair(room 11, A/T1, B/T2)
S -> E : requireGuestDailySessionLimit(A), (B)  [Q31]
S -> E : insertPair(pair)
E -> DB : INSERT A (room 11) -> 201;\nINSERT B (room 11, couple_group_id 201) -> 202;\nQ-SET-COUPLE(201 -> 201); audit x 2
note right of E
  Paid pair: price 90 split 45 + 45,
  two charge lines "(couple, 1/2)"
end note
S -> DB : COMMIT
C --> A : flash + redirect /itinerary?stay=1

== Another villa wants the same hour ==
Cc -> E : lockAndValidatePair(rb 9, C/T3, D/T4, 15:00)
E -> DB : Q-LOCK-TR(11) -> Q-ROOM-OVERLAP-IDS -> [201, 202]
E --> Cc : M3-007 (no empty couple room left)

== Cancel one person = cancel the pair ==
A -> S : cancelSession(A, actor, 202)
S -> E : cancel(CancelCommand{202, GUEST, ...})
E -> DB : Q-LOCK-RB -> Q-LOCK-SS(202) -> Q-COUPLE-PARTNER -> 201\n-> Q-LOCK-SS(201) -> Q-CANCEL x 2 (+ 2 negative lines if paid)
@enduml
```

> **Luật đặt theo cặp (v3.8 — ADR-M3-008, sửa đổi v3.8).** Tìm giờ: mỗi khung cần hai therapist rảnh và một phòng đôi trống hẳn; khung mang therapist của cả hai người. Đặt: một transaction ghi hai dòng cùng phòng, cùng giờ, cùng `couple_group_id`; trong gói trừ 2 buổi, trả phí chia giá cả cặp (45 + 45). Đổi lịch một người: `reschedulePair` dời cả hai sang cùng giờ, cùng phòng đôi (phòng phải trống trừ chính hai buổi cũ); thiếu therapist thứ hai → `M3-001`. Huỷ một người: huỷ cả cặp (mọi vai trò), khách tự huỷ tính 1 lượt. Lễ tân (`ReceptionSpaServlet`, tham số `partnerGuestProfileId`) đi cùng luồng `lockAndValidatePair` → `insertPair`.
>
> *Bản v3.0–v3.7 của sơ đồ này* vẽ ba khách đặt riêng từng buổi và phòng đôi ghép buổi thứ hai bằng `RoomSharing.fits(capacity, overlapping, roomBookingId, spaServiceId, start, end)` (danh sách rỗng → `true`; `capacity ≤ 1`, đủ `capacity` buổi hoặc `roomBookingId ≤ 0` → `false`; ngược lại mọi buổi chồng lấn phải cùng `room_booking`, cùng dịch vụ, cùng giờ bắt đầu và kết thúc). Luật đó nay chỉ còn dùng khi đổi lịch một buổi đôi cũ chưa nối cặp (GAP-M3-20).

### 6.10. Sequence — Admin giám sát workspace Therapist (Q22)

```plantuml
@startuml M3_AdminOversight
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor "Admin / Manager" as AD
participant "Staff Management\n(M1) iframe" as SM
participant "SpaAccess\nFilter" as F
participant "TherapistSchedule\nServlet /\nSessionDetailServlet /\nMarkSessionStatusServlet" as C
participant "TherapistSession\nServiceImpl" as S
database "SQL Server" as DB

AD -> SM : open Staff Management -> Spa tab
SM -> F : GET /spa/therapist/schedule?date=...&embed=admin
F -> F : path /spa/therapist -> allows role THERAPIST |\nMANAGER (by role, Q29)
note right of F : embed=admin only sets X-Frame-Options: SAMEORIGIN\nand CSP frame-ancestors 'self'
F -> C : chain.doFilter
C -> C : user.isManager() -> Admin branch;\notherwise Therapist branch
C -> S : getDailyScheduleForAdmin(adminAccountId, date)
note right of S : Q-DAILY-ADMIN: does not select ss.notes
S -> DB : requireAdminAccess(admin)\n(Q29: not an active Admin -> M3-004)
S --> C : every session of the day (every therapist)

AD -> C : GET /spa/therapist/session?id=101&embed=admin
C -> S : getSessionDetailForAdmin(adminAccountId, 101)
S -> DB : Q-DETAIL-ADMIN -> Q-HEALTH-ADMIN (consented\nPHYSICAL_CONDITION only) + decrypt guest notes
S -> DB : audit_log (READ, spa_session#101,\nAdminSpaSessionAccessed,\naccess = adminTherapistWorkspace)
S --> C : SessionDetailResponse

AD -> C : POST /spa/therapist/session-status\n(sessionId, newStatus, embed=admin)
C -> S : markSessionStatusForAdmin(adminAccountId,\nSessionStatusRequest)
S -> S : SpaDemoConfig.canStaffClose(now, start, end)\n(M3-021 before the end time - Q26)
S -> DB : requireAdminAccess + Q-CLOSE (CAS, outcome_source = ADMIN)\n+ audit_log (UPDATE, spa_session#101,\nAdminSpaSessionCompleted | AdminSpaSessionNoShow)
@enduml
```

> **Đây là ngoại lệ của BR-03 do Module 1 yêu cầu (Q22) và Module 3 ghi nhận như hiện trạng:** Admin xem được hồ sơ `PHYSICAL_CONDITION` **đã chia sẻ** và ghi chú của khách, nhưng chỉ qua workspace Therapist dành cho vai trò Admin (Q29; `embed=admin` chỉ là khung nhúng), mọi lần đọc có audit `AdminSpaSessionAccessed`; danh sách trong ngày **không** chứa ghi chú. Lễ tân **vẫn không** có đường nào tới dữ liệu sức khoẻ. Nếu nhóm muốn thu hẹp ngoại lệ này (ví dụ bỏ hồ sơ sức khoẻ khỏi màn Admin) thì đó là thay đổi code của Module 1 / 3 ngoài phạm vi v3.0 — xem §16.

### 6.11. Sequence — Đóng buổi thủ công, nhắc buổi quá giờ và Admin hiệu chỉnh (gói A, Q26)

```plantuml
@startuml M3_CloseAndCorrect
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor Therapist as TH
actor Receptionist as RC
actor "Admin" as AD
participant "MarkSessionStatus\nServlet" as C1
participant "ReceptionSpa\nServlet" as C2
participant "CorrectSessionOutcome\nServlet" as C3
participant "TherapistSessionServiceImpl /\nReceptionSpaServiceImpl" as S
database "SQL Server" as DB
participant "SpaBooking\nEngine" as E

== Close a session: there is NO automatic closing ==
TH -> C1 : POST /spa/therapist/session-status\n(sessionId, newStatus)
C1 -> S : markSessionStatus(therapist, req)
S -> S : SpaDemoConfig.canRecordOutcome(now, start)\n(M3-009 if now < start_time)
S -> S : newStatus = Completed? SpaDemoConfig.canComplete(\nnow, start, end) (M3-023 if less than 50% of the\nduration has passed - Q30; No-Show is not checked)
S -> DB : BEGIN -> Q-STATUS (CAS Scheduled -> Completed | No-Show;\noutcome_source = THERAPIST) -> audit SpaSessionCompleted\n| SpaSessionNoShow -> COMMIT

RC -> C2 : GET /spa/reception (list "overdue, not closed")
C2 -> S : findOverdueSessions()
note right of S : Q-OVERDUE: Scheduled AND end_time <= now, earliest end first;\nread error -> empty list
RC -> C2 : POST /spa/reception/close\n(roomBookingId, sessionId, newStatus)
C2 -> S : closeSession(actor, roomBookingId, req)
S -> S : session must belong to the stay being viewed\n(M3-003); still Scheduled (M3-009)
S -> S : SpaDemoConfig.canStaffClose(now, start, end)\n(M3-021 if now < end_time)
S -> DB : BEGIN -> Q-CLOSE (CAS; outcome_source = RECEPTION)\n-> audit ReceptionSpaSessionCompleted |\nReceptionSpaSessionNoShow -> COMMIT
note over S
  Admin closes a session: markSessionStatusForAdmin -> same Q-CLOSE with
  outcome_source = ADMIN, audit AdminSpaSessionCompleted | AdminSpaSessionNoShow,
  same canStaffClose rule (M3-021)
end note

== Admin corrects an already closed outcome ==
AD -> C3 : POST /spa/therapist/session/correct\n(sessionId, newStatus, reason, embed=admin)
C3 -> S : correctOutcomeForAdmin(admin,\nOutcomeCorrectionRequest)
S -> S : reason not empty, <= 500 chars (M3-001);\nnewStatus != current status
S -> DB : BEGIN -> requireAdminAccess (M3-004)
alt Completed <-> No-Show
  S -> DB : Q-CORRECT (CAS on the old status; outcome_source = ADMIN,\noutcome_correction_reason; fee / credit unchanged)
  S -> DB : audit_log (AdminSpaOutcomeCorrected:\nsessionId, fromStatus, toStatus, reason)
else To Cancelled
  S -> E : cancelClosedSession(conn, sessionId, admin, reason)
  E -> DB : Q-LOCK-RB -> Q-LOCK-SS (status must be\nCompleted | No-Show, otherwise M3-009)
  E -> DB : (paid session) Q-FOLIO\n(no open folio -> ROLLBACK, M3-011)
  E -> DB : Q-CORRECT-CANCEL (CAS; clears closer + completed_at;\ncancelled_by_role = ADMIN,\ncancel_reason_code = OUTCOME_CORRECTION)
  E -> DB : (paid session) Q-CHARGE amount = -charge_amount;\naudit AdminSpaOutcomeCorrected\n(reversalLineItemId, amount)
end
S -> DB : COMMIT
@enduml
```

> Buổi trong gói chuyển sang `Cancelled` không còn được đếm vào hạn mức (`countIncludedUsed` chỉ đếm `Scheduled` / `Completed` / `No-Show`), nên credit tự trả lại mà không cần câu lệnh riêng. Lý do hiệu chỉnh do Admin nhập: màn hình nhắc **không** ghi dữ liệu sức khoẻ.

### 6.12. Sequence — Therapist / Admin huỷ buổi và lễ tân / Admin đổi therapist (gói B, Q27)

```plantuml
@startuml M3_StaffCancelReassign
skinparam backgroundColor #FAFAFA
skinparam sequenceArrowThickness 1.2
skinparam roundcorner 6
skinparam defaultFontSize 11
skinparam maxMessageSize 400
skinparam ParticipantPadding 6
skinparam BoxPadding 6
skinparam NoteTextAlignment left
skinparam shadowing false
skinparam sequence {
  LifeLineBorderColor #888888
  GroupBorderColor #888888
}
hide footbox

actor Therapist as TH
actor "Admin" as AD
actor Receptionist as RC
participant "CancelSessionBy\nStaffServlet" as C1
participant "ReceptionSpa\nServlet" as C2
participant "TherapistSessionServiceImpl /\nReceptionSpaServiceImpl" as S
database "SQL Server" as DB
participant "SpaBooking\nEngine" as E

== Therapist cancels own session (until its end time) ==
TH -> C1 : POST /spa/therapist/session/cancel\n(sessionId, reasonCode, note)
C1 -> S : cancelByTherapist(therapist, StaffCancelRequest)
S -> S : reasonCode in {THERAPIST_UNAVAILABLE, UNSAFE_TO_PERFORM,\nOPERATIONAL_ISSUE, OTHER} (M3-001)
S -> S : note -> SpaCrypto.encrypt (empty -> NULL)
S -> DB : BEGIN
S -> E : cancel(conn, CancelCommand{THERAPIST,\nreasonCode, noteEncrypted})
E -> DB : Q-SESSION -> Q-LOCK-RB -> Q-LOCK-SS;\nstatus = Scheduled (M3-009)
E -> E : session.therapist = actor? (no -> M3-003);\nnow < end_time? (no -> M3-022)
E -> DB : (paid session) Q-FOLIO (M3-011) -> Q-CANCEL\n(cancelled_by_role = THERAPIST, encrypted cancel_note)\n-> negative Q-CHARGE
E -> DB : audit_log (SpaSessionCancelled: cancelledBy = THERAPIST,\nreasonCode, hasTherapistNote - NO note content)
S -> DB : COMMIT

== Admin cancels a session (Therapist workspace) ==
AD -> C1 : POST /spa/therapist/session/cancel (sessionId, reasonCode,\nnote = free-text reason, embed=admin)
C1 -> S : cancelForAdmin(admin, StaffCancelRequest)
S -> DB : BEGIN -> requireAdminAccess (M3-004)
S -> E : cancel(conn, CancelCommand{ADMIN, reasonCode, reason})\n-> locks as above; now < end_time (M3-022)

== Receptionist / Admin reassigns the therapist (keeps time + room) ==
RC -> C2 : POST /spa/reception/reassign\n(roomBookingId, sessionId, newTherapistAccountId)
C2 -> S : reassignTherapist(actor, roomBookingId, sessionId,\nnewTherapistAccountId, byAdmin = user.isManager())
S -> DB : BEGIN
S -> E : reassignTherapist(conn, ...)
E -> DB : Q-LOCK-RB -> Q-LOCK-SS (must belong to the stay,\nM3-003); Scheduled and now < start_time (M3-009)
E -> E : new therapist != old therapist (M3-001)
E -> DB : Q-LOCK-TH(new) (M3-007) -> Q-SHIFT-COVER (M3-010)\n-> Q-OVL-T with the Q12 break (M3-007)
E -> DB : Q-REASSIGN (CAS on the old therapist; 0 rows -> M3-009)
E -> DB : audit_log (SpaSessionTherapistReassigned:\noldTherapistAccountId, newTherapistAccountId,\nby = RECEPTION | ADMIN)
S -> DB : COMMIT
@enduml
```

> **Khách thấy gì sau khi spa huỷ:** lịch trình (`ItineraryServiceImpl` lấy buổi spa qua `SpaSessionService.getStaySessions()`) hiện buổi `Cancelled` do spa huỷ (vai trò `RECEPTION` / `THERAPIST` / `ADMIN`) với **nhãn trung tính** (`SpaCancelInfo.forGuest()`), không lộ mã lý do; buổi do chính khách huỷ (`GUEST`) vẫn ẩn như cũ. Trang Staff Management của Module 1 cảnh báo khi khoá therapist còn buổi `Scheduled` chưa kết thúc (`findUpcomingForTherapist`, tham số `confirmSpa=1` để xác nhận) nhưng **không** tự huỷ hay giao lại buổi (GAP-M3-18).

---

## 7. Domain Event Catalog

> Dự án không có message broker. "Event" được ghi thành **một dòng `audit_log`** trong cùng transaction với thay đổi dữ liệu (`details` là JSON do `SpaAuditJson.of()` tạo, không chứa dữ liệu sức khoẻ). Module khác đọc trạng thái trực tiếp từ bảng.

### 7.1. Events Published

| Event Name                                                       | Trigger                                                                                              | Publisher                                                                                        | Subscriber(s)                                                            | Ghi vào `audit_log` (`action`, `entity_affected`)                                                                                                                                                                                                                           | Async? |
| ---------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| `SpaSessionScheduled`                                          | UC11, UC11 mở rộng, UC15                                                                           | `SpaBookingEngine.insertSession`                                                               | Module 2 UC10 (Itinerary), lịch therapist (đọc bảng)                 | `CREATE`, `spa_session#<id>`; payload có `recipientGuestProfileId` (và `recipientDeclarationId` khi là khách chỉ có tên), `therapistAccountId`, `treatmentRoomId`, `startTime`, `isExtra`, `paymentMode`, `chargeAmount`; *(v3.8)* `coupleGroupId` ở dòng thứ hai của cặp Massage đôi                                | No     |
| `SpaChargePosted`                                              | Ghi `folio_line_item` dương                                                                      | `SpaBookingEngine.postCharge`                                                                  | Module 5 UC21                                                            | `CREATE`, `folio_line_item#<id>`; payload `sessionId`, `folioId`, `lineItemId`, `amount`                                                                                                                                                                               | No     |
| `SpaChargeReversed`                                            | Ghi `folio_line_item` âm khi huỷ buổi trả phí                                                 | `SpaBookingEngine.cancel`                                                                      | Module 5 UC21                                                            | `CREATE`, `folio_line_item#<id>`                                                                                                                                                                                                                                               | No     |
| `SpaSessionRescheduled`                                        | AF11-2 đổi lịch                                                                                   | `SpaBookingEngine.reschedule`                                                                  | Itinerary, lịch therapist                                               | `UPDATE`, `spa_session#<id>`; payload `oldStartTime`, `newStartTime`, `oldTherapistAccountId`, `newTherapistAccountId`, `treatmentRoomId`; *(v3.8)* đổi lịch cặp Massage đôi ghi hai sự kiện, mỗi dòng một                                                                                                                            | No     |
| `SpaSessionCancelled`                                          | Khách / lễ tân / therapist / Admin huỷ (Q27)                                                     | `SpaBookingEngine.cancel`                                                                      | Itinerary                                                                | `UPDATE`, `spa_session#<id>`; payload `cancelledBy` (`GUEST` / `RECEPTIONIST` / `THERAPIST` / `ADMIN`), `reasonCode`, `hasTherapistNote` (**không** có nội dung ghi chú), `reason` (chỉ lễ tân / Admin nhập), `reversalLineItemId`, `amount`; *(v3.8)* `cancelledWithCoupleSessionId` khi buổi bị huỷ kèm theo cặp Massage đôi | No     |
| `SpaSessionCompleted` / `SpaSessionNoShow`                   | UC14 do therapist (`No-Show` từ giờ bắt đầu; `Completed` khi quá 50% thời lượng — Q30) | `TherapistSessionServiceImpl.markSessionStatus`                                                | Module 5 UC25 (hiệu suất therapist); Module 6 (dọn phòng trị liệu) | `UPDATE`, `spa_session#<id>`; payload `sessionId`, `newStatus`, `demoEarlyOutcome` (Q30: `Completed` = chưa quá 50% thời lượng, `No-Show` = trước giờ bắt đầu); cột `outcome_source = 'THERAPIST'`                                                     | No     |
| `AdminSpaSessionCompleted` / `AdminSpaSessionNoShow`         | UC14 do Admin (Q22, Q26) — chỉ từ giờ kết thúc                                                 | `TherapistSessionServiceImpl.markSessionStatusForAdmin`                                        | DPO / quản lý                                                          | `UPDATE`, `spa_session#<id>`; payload thêm `access = adminTherapistWorkspace`; cột `outcome_source = 'ADMIN'`                                                                                                                                                            | No     |
| `ReceptionSpaSessionCompleted` / `ReceptionSpaSessionNoShow` | UC14 do lễ tân (Q26) — chỉ từ giờ kết thúc                                                   | `ReceptionSpaServiceImpl.closeSession`                                                         | Module 5, Module 6 (đọc bảng)                                         | `UPDATE`, `spa_session#<id>`; payload `sessionId`, `roomBookingId`, `newStatus`; cột `outcome_source = 'RECEPTION'`                                                                                                                                                   | No     |
| `AdminSpaOutcomeCorrected`                                     | Admin hiệu chỉnh kết quả đã đóng (Q26)                                                       | `TherapistSessionServiceImpl.correctOutcomeForAdmin`, `SpaBookingEngine.cancelClosedSession` | DPO / quản lý                                                          | `UPDATE`, `spa_session#<id>`; payload `sessionId`, `fromStatus`, `toStatus`, `reason`; khi → `Cancelled` thêm `roomBookingId`, `isExtra`, `reversalLineItemId`, `amount`                                                                                   | No     |
| `SpaSessionTherapistReassigned`                                | Lễ tân / Admin đổi therapist (Q27)                                                               | `SpaBookingEngine.reassignTherapist`                                                           | Lịch therapist                                                          | `UPDATE`, `spa_session#<id>`; payload `sessionId`, `roomBookingId`, `oldTherapistAccountId`, `newTherapistAccountId`, `by` (`RECEPTION` / `ADMIN`)                                                                                                               | No     |
| `TherapistHealthDataAccessed`                                  | UC13 therapist đọc hồ sơ                                                                         | `TherapistSessionServiceImpl.getSessionDetail`                                                 | DPO (truy vết)                                                          | `READ`, `health_profile`; payload `sessionId`, `records`, `healthStatus` — **không** có tên bệnh                                                                                                                                                              | No     |
| `AdminSpaSessionAccessed`                                      | Admin mở chi tiết buổi trong workspace Therapist (Q22)                                            | `TherapistSessionServiceImpl.getSessionDetailForAdmin`                                         | DPO (truy vết)                                                          | `READ`, `spa_session#<id>`; payload `sessionId`, `access = adminTherapistWorkspace`, `records`                                                                                                                                                                           | No     |

### 7.2. Events Consumed (và ai đọc dữ liệu của Module 3)

| Event / dữ liệu                                                    | Source                                                                 | Cách tiêu thụ                                                                                                                                                                                                                      | Xử lý                                                                                                                                                    |
| -------------------------------------------------------------------- | ---------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Khách check-in / tài khoản gắn vào phòng / khai báo lưu trú | Module 2                                                               | `RoomBookingDao.findActiveStaysForGuest()` và `RoomPeople` mỗi request (bản của M3 ở `spa/support/dao`)                                                                                                                    | Không có phòng `Checked-In` → `M3-002`; nhiều phòng chưa chọn → `M3-019`                                                                    |
| Hồ sơ sức khoẻ thay đổi / bị xoá                             | Module 1                                                               | Đọc trực tiếp `health_profile` mỗi lần mở Session Details                                                                                                                                                                    | Không cache hồ sơ                                                                                                                                       |
| Ca làm của therapist                                               | `resort.sql` (Q11)                                                   | Đọc `therapist_schedule` mỗi lần tìm slot và dưới khoá                                                                                                                                                                     | Phiên đã đặt **không** tự huỷ khi ca bị sửa — GAP-M3-07; lễ tân dùng chức năng huỷ để xử lý                                     |
| Chặn check-out khi còn buổi spa (BR-02)                           | Module 5                                                               | **Module 5 không gọi** `SpaSessionDao.countUnfinishedByRoomBooking()`. Module 5 tự kiểm tra bằng `FolioDaoImpl.hasPendingSpaOrders`, đọc thẳng `spa_session` (xét cả `'Scheduled'` và `'Pending Payment'`) | Còn buổi chưa xong → Module 5 chặn. `countUnfinishedByRoomBooking` giữ lại trong `SpaSessionDao` để tương thích, không ai gọi (DEP-M3-9) |
| Itinerary (UC10)                                                     | Module 2                                                               | Hai đường: SQL riêng trên `spa_session` (`ItineraryDaoImpl`) **và** `SpaSessionService.getStaySessions(guestProfileId, bookingId)`                                                                                  | Phụ thuộc cả schema `spa_session` lẫn chữ ký Service (DEP-M3-2)                                                                                    |
| Hiệu suất therapist (UC25)                                         | Module 5 (`AnalyticsDaoImpl`)                                        | Đọc `spa_session` `Completed` (tổng phút, số buổi theo `session_date`) và `therapist_schedule` (phút ca làm)                                                                                                         | Chỉ đọc                                                                                                                                                 |
| Dọn phòng trị liệu                                               | Module 6 (`CleaningTaskDaoImpl`)                                     | Đọc `spa_session`: giờ kết thúc muộn nhất của buổi `Completed` / `No-Show` và giờ bắt đầu sớm nhất của buổi `Scheduled` kế tiếp, theo `treatment_room_id`                                               | Chỉ đọc                                                                                                                                                 |
| Giám sát vận hành spa                                            | Module 1 (Admin — `StaffManagementServlet`, trang Staff Management) | Nhúng `/spa/therapist/schedule?embed=admin` và `/spa-services?embed=admin` (Q22). Admin vào theo vai trò (Q29); cảnh báo khi khoá therapist lấy từ `findUpcomingForTherapist` (DEP-M3-14)                              | Qua `SpaAccessFilter`, xem §6.10, §16                                                                                                                  |

### 7.3. Payload Schema (`audit_log.details`)

```json
{
  "event": "SpaSessionCancelled",
  "version": "2.0",
  "occurredAt": "2026-10-21T09:12:44",
  "correlationId": "4f8a6a52-0c55-4bd1-9a5e-1c2b9d3e7a10",
  "payload": { "sessionId": 105, "roomBookingId": 1, "isExtra": true, "reversalLineItemId": 312, "amount": "-110.00", "cancelledBy": "RECEPTIONIST", "reason": "Therapist nghi om" }
}
```

> `version` là hằng `"2.0"` của định dạng JSON (`SpaAuditJson`), không đổi theo số hiệu tài liệu. `correlationId` sinh trong Service (`UUID.randomUUID()`) ở đầu mỗi method ghi dữ liệu và ghi kèm vào log server. **Cấm** đưa `condition_name`, `severity`, `notes` vào `details`. Lý do huỷ của lễ tân không được chứa thông tin sức khoẻ (hướng dẫn trên màn hình). `audit_log.action` chỉ nhận `CREATE`, `READ`, `UPDATE`, `DELETE` (CHECK của `resort.sql`); tên event nằm trong `details.event`.

---

## 8. Interface Specification

> **Policy:** Mỗi interface khai báo `@version`. Breaking change phải tạo ADR mới. Service nhận `guestProfileId` / `therapistAccountId` / `actorAccountId` **đã lấy từ session ở Controller** (`SpaCurrentUser` do `SpaAccessFilter` đặt vào request), không bao giờ từ form. Các tham số `roomBookingId` (`stay`) và `recipientGuestProfileId` (`member`) **có thể** đến từ request nhưng chỉ là đề xuất — Service luôn kiểm tra lại với dữ liệu thật (ADR-M3-007). Lỗi nghiệp vụ ném `com.grandhaven.spa.support.BusinessException` (unchecked, constructor `BusinessException(String code)`, mã `M3-xxx`, ADR-M3-010).

### 8.1. Service Interface

> **v3.8 (Q14):** các hàm tìm giờ / đặt / đổi lịch nhận thêm người thứ hai và therapist thứ hai qua DTO (§8.3); dịch vụ hạng mục `Couples Therapy` thiếu / trùng người thứ hai hoặc phòng chỉ có một khách → `M3-026`; đặt, đổi lịch, huỷ một buổi của cặp luôn áp cho cả cặp (ADR-M3-008, sửa đổi v3.8).

```java
package com.grandhaven.service;

/**
 * SpaSessionService — khach tu dat spa bang tai khoan cua chinh minh, cho minh hoac nguoi o cung phong.
 *
 * <p>Layer: Service · Module: 3 · UC: UC11 (AF11-1, AF11-2, EF11-1, EF11-2, mo rong "Dat buoi tra phi")
 * <p>BR: BR-01, BR-02, BR-07 · ADR: ADR-M3-001, -002, -005, -006, -007, -009
 *
 * @version 3.0
 * @author  Vo Quang Truong
 */
public interface SpaSessionService {

    /** Ban 1 tham so = getBookingPage(guestProfileId, null) (default method). */
    default SpaBookingPageResponse getBookingPage(int guestProfileId);

    /**
     * UC11 buoc 1: dich vu trong goi + han muc con lai CUA PHONG (D3, ADR-M3-009), dich vu tra phi + gia (Q6),
     * lich sap toi cua CA PHONG (moi nguoi, kem ten nguoi nhan). roomBookingId = null → phong Checked-In duy nhat cua khach.
     * @throws BusinessException M3-002 (khong co phong Checked-In — Q7 — hoac roomBookingId khong thuoc khach),
     *                           M3-019 (khach co nhieu phong, chua chon)
     */
    SpaBookingPageResponse getBookingPage(int guestProfileId, Integer roomBookingId);

    /** Man chon phong (/spa/stays): moi phong Checked-In cua khach, moi phong tinh han muc rieng. @throws BusinessException M3-002 */
    List<SpaStayChoice> listStays(int guestProfileId);

    /** Man chon nguoi dung lieu trinh: nguoi dat, thanh vien, khach chi co ten (RoomPeople); co co "chua co ho so" (chi DEM, khong doc noi dung). */
    List<SpaMemberChoice> listMembers(int guestProfileId, Integer roomBookingId);

    /**
     * UC11 buoc 3–5 + UC12 + AF11-1. Nguoi nhan = request.recipientGuestProfileId (RecipientKey; null / 0 → chinh khach), phai thuoc RoomPeople.
     * mode = INCLUDED: dich vu thuoc goi va con quota. mode = PAID: moi dich vu dang ban, tru dich vu con dat duoc trong goi (M3-018 — Q6).
     * request.excludeSessionId != null (doi lich): buoi cua phong nay (dat ho cho nhau), con doi duoc (Q10); bo qua kiem tra han muc, loai chinh buoi do
     *   khoi kiem tra chong lan (L22); nguoi dung lieu trinh giu nguyen.
     * Rong → SlotSearchResponse.emptyReason + suggestedDates (toi da spa.suggest.days ngay, trong ky luu tru).
     * Q13: SlotSearchResponse.entries chua ca khung FULL / YOUR_BOOKING de hien thi.
     * @throws BusinessException M3-001, M3-002, M3-003, M3-005, M3-006, M3-008, M3-009, M3-014, M3-018, M3-019
     */
    SlotSearchResponse findSlots(int guestProfileId, GuestSlotRequest request);

    /** Q13: muc con cho (MANY / FEW / NONE) cua tung ngay tren dai chon ngay; ngay ngoai ky luu tru (check_in..lastSpaDay) → NONE. */
    Map<LocalDate, DayAvailability> getDayAvailability(int guestProfileId, GuestSlotRequest request,
            List<LocalDate> dates);

    /**
     * UC11 buoc 6–7: dat buoi trong goi. Khoa + kiem tra lai theo ADR-M3-001. Ma hoa notes bang SpaCrypto (Data BR #5).
     * @throws BusinessException M3-001, M3-002, M3-005 (het buoi trong goi), M3-006, M3-007 (slot vua bi dat), M3-010, M3-014, M3-019, M3-024 (khach da du so buoi tu dat trong ngay — Q31)
     */
    SpaSessionResponse bookIncludedSession(int guestProfileId, int actorAccountId, SpaBookingRequest request);

    /**
     * UC11 mo rong: dat buoi tra phi bat cu luc nao trong ky luu tru, tru dich vu con dat duoc trong goi (Q6). Gia doc tu DB, dong bang o charge_amount.
     * ROOM hoac PAY_AT_USE: Scheduled + folio_line_item trong MOT transaction. Khong can nguoi dat phong duyet (D4). Module 3 KHONG thu tien (Q3).
     * @throws BusinessException M3-001, M3-002, M3-007, M3-010, M3-011 (khong co folio Open), M3-014, M3-018, M3-019, M3-024 (Q31)
     */
    SpaSessionResponse bookPaidSession(int guestProfileId, int actorAccountId, PaidSpaBookingRequest request);

    /**
     * AF11-2 doi lich: nguoi nhan HOAC thanh vien cung phong, chi buoi Scheduled, khi now < start_time - 24h (Q10).
     * Phong lay tu chinh buoi can doi. Giu session_id, dich vu, gia va dong phi (L3). Gio moi chi can >= now + spa.minLeadMinutes.
     * @throws BusinessException M3-001, M3-003, M3-007, M3-008, M3-009, M3-010, M3-024 (ngay moi da du so buoi tu dat — Q31)
     */
    SpaSessionResponse rescheduleSession(int guestProfileId, int actorAccountId, SpaRescheduleRequest request);

    /**
     * Khach huy buoi (nguoi nhan hoac thanh vien cung phong; trong goi hoac tra phi), khi now < start_time - 24h (Q10).
     * Trong goi: buoi tra lai han muc phong. Tra phi: ghi them dong folio_line_item am (ADR-M3-006).
     * @throws BusinessException M3-003, M3-008, M3-009, M3-011, M3-025 (khach het luot tu huy trong ngay cua phong — Q31)
     */
    SpaSessionResponse cancelSession(int guestProfileId, int actorAccountId, int sessionId);

    /** Lich sap toi cua MOT tai khoan (Scheduled, end_time > now) — Q-MY. */
    List<SpaSessionResponse> getMySessions(int guestProfileId);

    /** Moi buoi khong bi huy cua cac phong Checked-In cua khach thuoc dung goi bookingId (Q-ROOM) — Module 2 Itinerary goi. */
    List<SpaSessionResponse> getStaySessions(int guestProfileId, int bookingId);

    /**
     * Q31 (chi de hien thi hop xac nhan, KHONG khoa): so buoi khach con tu dat duoc trong ngay `date` cho nguoi nhan `recipientKey` = spa.guest.maxSessionsPerDay − so buoi chua huy (Q-DAY-COUNT).
     * Tra -1 khi tat gioi han (maxSessionsPerDay = 0). Kiem tra that nam o SpaBookingEngine.requireGuestDailySessionLimit duoi khoa (M3-024).
     * @throws BusinessException M3-002, M3-019
     */
    int guestSessionsLeftOnDate(int guestProfileId, Integer roomBookingId, int recipientKey, LocalDate date);

    /**
     * Q31 (chi de hien thi, KHONG khoa; Module 2 ItineraryServlet goi): phong → so lan khach con tu huy hom nay = guestCancelQuota(guest_count) − Q-GUEST-CANCEL-COUNT.
     * Khong am; −1 khi tat gioi han (maxCancelsPerPersonPerDay = 0); phong khong con Checked-In bi bo qua. Kiem tra that o SpaBookingEngine.requireGuestCancelQuota duoi khoa (M3-025).
     */
    Map<Integer, Integer> guestCancelsLeftToday(Collection<Integer> roomBookingIds);

    /** Mot buoi bat ky trang thai, khi guestProfileId la nguoi nhan HOAC thanh vien cua phong co buoi — Q-ROW. @throws BusinessException M3-003 */
    SpaSessionResponse getSessionForOwner(int guestProfileId, int sessionId);

    /** v3.8, Q14: buoi Scheduled con lai cua cap Massage doi (trang doi gio bao "doi ca hai nguoi"); null khi buoi don hoac khong xem duoc */
    default SpaSessionResponse getCouplePartner(int guestProfileId, int sessionId);
}
```

```java
package com.grandhaven.service;

/**
 * SpaAvailabilityService — UC12 Auto-Find (internal, duoc UC11 va UC15 include).
 * Chi doc, KHONG khoa. Ket qua la goi y; quyet dinh cuoi luon kiem tra lai duoi khoa (ADR-M3-001).
 * <p>Layer: Service · Module: 3 · UC: UC12 · BR: BR-01 · ADR: ADR-M3-002, ADR-M3-004, ADR-M3-008
 * @version 3.0
 */
public interface SpaAvailabilityService {

    /** UC12 buoc 1–7. EF12-1..3 → emptyReason = NO_THERAPIST / NO_ROOM / NO_PAIR. Buoi nam tron trong mot ca (Q11); phong doi theo RoomSharing. */
    SlotSearchResponse findAvailableSlots(SlotQuery query);

    /** AF11-1: cac ngay sau query.date (toi da spa.suggest.days ngay, <= lastAllowedDate) con it nhat 1 slot. */
    List<LocalDate> suggestNextDates(SlotQuery query, LocalDate lastAllowedDate);

    /** Q13: DayAvailability.of(so khung chon duoc, so khung hien thi) cho tung ngay; ngoai [firstAllowed, lastAllowed] → NONE. */
    Map<LocalDate, DayAvailability> summarizeDays(SlotQuery query, List<LocalDate> dates, LocalDate firstAllowed,
            LocalDate lastAllowed);
}
```

```java
package com.grandhaven.service;

/**
 * TherapistSessionService — UC13, UC14 va goi A / B (Q26, Q27). Cac ham cho therapist (chi buoi cua minh) va cho Admin (Q22, Q29; ham *ForAdmin kiem lai quyen Admin trong SQL).
 * <p>Layer: Service · Module: 3 · UC: UC13, UC14 · BR: BR-03; Data BR #2, #3, #4, #5 · ADR: ADR-M3-003, ADR-M3-005
 * @version 3.0
 */
public interface TherapistSessionService {

    /** UC13 buoc 1: buoi Scheduled / Completed / No-Show cua therapist trong ngay (Q-DAILY); date = null → hom nay. */
    List<TherapistSessionResponse> getDailySchedule(int therapistAccountId, LocalDate date);

    /** Admin giam sat: moi buoi trong ngay cua moi therapist (Q-DAILY-ADMIN). Khong mang ghi chu khach / ho so suc khoe. @throws BusinessException M3-004 */
    List<TherapistSessionResponse> getDailyScheduleForAdmin(int adminAccountId, LocalDate date);

    /**
     * UC13 buoc 2–5 + include "Enforce RBAC: Physical Treatment Data Only".
     * Chi buoi cua therapist, MOI NGAY (Q20). Doc ho so + ghi audit READ tren CUNG connection (ADR-001 quy tac 9).
     * healthStatus: PROVIDED (co ban ghi da dong y) / NOT_CONSENTED (chi co ban ghi chua dong y) / NONE.
     * @throws BusinessException M3-003 khi khong phai buoi cua therapist (hoac buoi khong ton tai / da huy)
     */
    SessionDetailResponse getSessionDetail(int therapistAccountId, int sessionId);

    /** Admin giam sat (Q22): nhu getSessionDetail nhung khong rang buoc therapist; audit AdminSpaSessionAccessed. @throws BusinessException M3-003, M3-004 */
    SessionDetailResponse getSessionDetailForAdmin(int adminAccountId, int sessionId);

    /**
     * UC14 + AF14-1: Scheduled → Completed (completed_at = now) hoac → No-Show. CAS (Q-STATUS). Dieu kien "tu gio bat dau" do SpaDemoConfig.canRecordOutcome quyet dinh; rieng Completed phai qua 50% thoi luong (SpaDemoConfig.canComplete, Q30).
     * Ghi nguoi dong = THERAPIST (Q26).
     * @throws BusinessException M3-001 (status khong phai COMPLETED/NO_SHOW), M3-003, M3-009 (chua toi gio / da chuyen truoc), M3-023 (Completed khi chua qua 50% thoi luong)
     */
    TherapistSessionResponse markSessionStatus(int therapistAccountId, SessionStatusRequest request);

    /**
     * UC14 goi A (Q26): Admin dong buoi Completed / No-Show trong workspace Therapist — chi tu GIO KET THUC
     * (SpaDemoConfig.canStaffClose, de phong therapist vang). CAS Q-CLOSE, nguoi dong = ADMIN, audit AdminSpaSessionCompleted / AdminSpaSessionNoShow.
     * @throws BusinessException M3-001, M3-003, M3-004, M3-009, M3-021 (chua toi gio ket thuc)
     */
    TherapistSessionResponse markSessionStatusForAdmin(int adminAccountId, SessionStatusRequest request);

    /**
     * Goi A (Q26): Admin hieu chinh ket qua cua buoi DA DONG — Completed <-> No-Show, hoac → Cancelled (hoan credit; buoi tra phi ghi dong phi am).
     * Bat buoc ly do (≤ 500 ky tu); audit AdminSpaOutcomeCorrected.
     * @throws BusinessException M3-001 (thieu ly do / trang thai sai), M3-002, M3-003, M3-004, M3-009 (buoi chua dong / da doi truoc), M3-011 (folio da dong)
     */
    TherapistSessionResponse correctOutcomeForAdmin(int adminAccountId, OutcomeCorrectionRequest request);

    /**
     * Goi B (Q27): therapist huy buoi CUA MINH den het gio ket thuc. Ly do chon tu danh sach co dinh, ghi chu rieng tuy chon (ma hoa).
     * Hoan du: buoi trong goi tra lai han muc, buoi tra phi ghi dong phi am.
     * @throws BusinessException M3-001 (ma ly do sai), M3-003, M3-009, M3-011, M3-022 (da qua gio ket thuc)
     */
    void cancelByTherapist(int therapistAccountId, StaffCancelRequest request);

    /** Goi B (Q27): Admin huy buoi Scheduled den het gio ket thuc; ma + ly do tu nhap bat buoc. @throws BusinessException M3-001, M3-003, M3-004, M3-009, M3-011, M3-022 */
    void cancelForAdmin(int adminAccountId, StaffCancelRequest request);

    /** Goi B: buoi Scheduled chua ket thuc cua mot therapist (canh bao khi Admin khoa tai khoan). Loi doc → danh sach rong, khong chan thao tac quan tri. */
    List<TherapistSessionResponse> findUpcomingForTherapist(int therapistAccountId);
}
```

```java
package com.grandhaven.service;

/**
 * ReceptionSpaService — UC15 le tan dat buoi (tra phi hoac trong goi — goi C) cho nguoi dang o phong (ke ca khach chi co ten); le tan huy buoi (L21); goi A / B: dong buoi, nhac buoi qua gio, doi therapist.
 * <p>Layer: Service · Module: 3 · UC: UC15 · BR: BR-01, BR-02, BR-03, BR-07 · ADR: ADR-M3-001, -006, -007
 * @version 3.0
 */
public interface ReceptionSpaService {

    /** Tim theo so villa, ma dat phong (booking_code), ten nguoi dat hoac thanh vien. Chi phong Checked-In (toi da 50 dong). Khong co du lieu suc khoe. keyword > 100 ky tu → M3-001. */
    List<StaySearchResponse> searchStays(String keyword);

    /**
     * Nguoi dat + thanh vien (members), nguoi o phong gom ca khach chi co ten (recipients), cac goi cung nguoi dat (stayChoices),
     * han muc con lai, cac buoi Scheduled sap toi cua phong, cac buoi da bat dau (startedSessions — de dong buoi, goi A), dich vu dang ban kem gia, folioOpen, lastBookableDate.
     * Dich vu con dat duoc trong goi co includedAvailable = true va khong dat tra phi duoc (Q6).
     * @throws BusinessException M3-002
     */
    ReceptionStayPageResponse getStayPage(int roomBookingId);

    /** UC15 + UC12. Khung gio khong phu thuoc loai buoi (goi C, Q28). recipientGuestProfileId la RecipientKey (co the am). @throws BusinessException M3-001, M3-002, M3-006, M3-014 */
    SlotSearchResponse findExtraSlots(int roomBookingId, int recipientGuestProfileId, int spaServiceId, LocalDate date);

    /** v3.8, Q14: nhu tren, them nguoi thu hai cua cap Massage doi (RecipientKey; 0 voi dich vu khac). Dich vu doi thieu nguoi thu hai → M3-026 */
    SlotSearchResponse findExtraSlots(int roomBookingId, int recipientGuestProfileId, int spaServiceId, LocalDate date,
                                      int partnerGuestProfileId);

    /**
     * UC15: buoi TRA PHI (ROOM hoac PAY_AT_USE — khach tra tai quay, Module 5 thu) hoac buoi TRONG GOI (request.isIncluded(), goi C, Q28:
     * tru han muc phong, khong co dong phi, het han muc → M3-005 / M3-006, khong tu chuyen sang tra phi). Mot transaction.
     * @throws BusinessException M3-001, M3-002, M3-005, M3-006, M3-007, M3-010, M3-011, M3-014, M3-018
     */
    SpaSessionResponse bookExtraSession(int actorAccountId, ExtraSpaBookingRequest request);

    /**
     * Le tan huy buoi Scheduled chua bat dau (khach nho tai quay, therapist nghi, phong hong). Ma ly do (thieu → OTHER, ngoai danh sach → M3-001)
     * va ly do bat buoc (<= 200 ky tu). request.byAdmin → vai tro huy ghi ADMIN. Khong ap han 24h. Buoi tra phi: ghi dong folio_line_item am.
     * @throws BusinessException M3-001 (thieu / qua dai ly do, ma sai), M3-003, M3-009 (da bat dau / khong con Scheduled), M3-011
     */
    SpaSessionResponse cancelSession(int actorAccountId, ReceptionCancelRequest request);

    /**
     * Goi A (Q26): le tan dong buoi Completed / No-Show khi therapist chua dong — chi buoi Scheduled da qua GIO KET THUC (SpaDemoConfig.canStaffClose).
     * Buoi phai thuoc dung phong dang xem. Ghi nguoi dong RECEPTION + audit ReceptionSpaSessionCompleted / ReceptionSpaSessionNoShow.
     * @throws BusinessException M3-001, M3-003, M3-009, M3-021 (chua toi gio ket thuc)
     */
    SpaSessionResponse closeSession(int actorAccountId, int roomBookingId, SessionStatusRequest request);

    /** Goi A: moi buoi Scheduled da qua gio ket thuc ma chua ai dong (toan spa), gio ket thuc som nhat truoc (Q-OVERDUE). Loi doc → danh sach rong. */
    List<OverdueSessionDto> findOverdueSessions();

    /**
     * Goi B (Q27): doi therapist cua buoi sap toi, GIU nguyen gio va phong (le tan / Admin; khong ap 24h). Therapist moi phai trong ca va ranh
     * (ke ca khoang nghi Q12), kiem lai duoi khoa. byAdmin = true → ghi ADMIN vao audit.
     * @throws BusinessException M3-001 (trung therapist hien tai), M3-002, M3-003, M3-007, M3-009, M3-010
     */
    void reassignTherapist(int actorAccountId, int roomBookingId, int sessionId, int newTherapistAccountId, boolean byAdmin);
}
```

```java
package com.grandhaven.service;

/** SpaCatalogService — danh muc dich vu cho trang cong khai /spa-services (khong dang nhap van xem duoc). @version 3.0 */
public interface SpaCatalogService {
    List<PaidServiceDto> listServices();                 // dich vu is_active = 1 (mo ta theo spaLang)
    PaidServiceDto getService(int spaServiceId);         // @throws BusinessException M3-006 khi khong co / ngung ban
}
```

### 8.2. Repository (DAO) Interface

```java
package com.grandhaven.dao;

/**
 * SpaSessionDao — Module 3 so huu bang spa_session. KHONG co delete(): huy = chuyen Cancelled.
 * insert / updateSchedule / cancelScheduled CHI duoc goi tu SpaBookingEngine, sau khi da khoa theo ADR-M3-001.
 * Nguoi nhan la RecipientKey: > 0 → guest_profile_id, < 0 → -declaration_id (ADR-M3-007).
 * @version 3.0
 */
public interface SpaSessionDao {
    boolean existsOverlapForTherapist(Connection conn, int therapistAccountId, LocalDateTime start, LocalDateTime end,
                                      Integer excludeSessionId) throws SQLException;                            // Q-OVL-T
    boolean existsOverlapForRoom(Connection conn, int treatmentRoomId, LocalDateTime start, LocalDateTime end,
                                 Integer excludeSessionId) throws SQLException;                                 // Q-OVL-R
    /** Phong capacity = 1: !existsOverlapForRoom. Phong nhieu cho: Q-ROOM-OVERLAPS + RoomSharing.fits (ADR-M3-008). Ban default cua interface chi xet capacity 1. v3.8: KHONG dung khi dat / doi lich theo cap (Q-ROOM-OVERLAP-IDS). */
    default boolean isRoomAvailable(Connection conn, TreatmentRoom room, LocalDateTime start, LocalDateTime end,
                                    Integer excludeSessionId, int roomBookingId, int spaServiceId) throws SQLException;
    boolean existsOverlapForRecipient(Connection conn, int recipientGuestProfileId, LocalDateTime start, LocalDateTime end,
                                      Integer excludeSessionId) throws SQLException;                            // Q-OVL-G
    boolean existsOverlapForDeclaration(Connection conn, int declarationId, LocalDateTime start, LocalDateTime end,
                                        Integer excludeSessionId) throws SQLException;                          // Q-OVL-D
    List<OccupiedInterval> findOccupyingByDate(LocalDate date, Integer excludeSessionId) throws SQLException;   // Q-BLOCKING
    int  countIncludedUsed(Connection conn, int roomBookingId) throws SQLException;                             // Q-CREDIT
    int  countIncludedUsedByService(Connection conn, int roomBookingId, int spaServiceId) throws SQLException;  // Q-CREDIT-SVC
    int  countRecipientSessionsOnDate(Connection conn, int recipientKey, LocalDate date, Integer excludeSessionId) throws SQLException; // Q-DAY-COUNT (Q31): khoa > 0 = guest_profile_id, < 0 = −declaration_id; khong tinh Cancelled; excludeSessionId = buoi dang doi lich
    int  countGuestCancelsBetween(Connection conn, int roomBookingId, LocalDateTime from, LocalDateTime to) throws SQLException;       // Q-GUEST-CANCEL-COUNT (Q31): cancelled_by_role = 'GUEST', cancelled_at ∈ [from, to); v3.8: mot cap Massage doi tinh 1
    int  setCoupleGroup(Connection conn, int sessionId, int coupleGroupId) throws SQLException;                  // Q-SET-COUPLE (v3.8, Q14)
    Integer findCouplePartnerId(Connection conn, int sessionId) throws SQLException;                              // Q-COUPLE-PARTNER (v3.8): buoi con lai cua cap; null = buoi don
    List<Integer> findRoomOverlapSessionIds(Connection conn, int treatmentRoomId, LocalDateTime start,
                                            LocalDateTime end) throws SQLException;                               // Q-ROOM-OVERLAP-IDS (v3.8): phong doi phai trong han
    int  insert(Connection conn, SpaSession session) throws SQLException;                                       // Q-INSERT, tra session_id
    int  updateSchedule(Connection conn, SpaSession session) throws SQLException;                               // Q-RESCHEDULE, tra so dong
    void requireAdminAccess(Connection conn, int accountId) throws SQLException;                                // Q-ADMIN-ACCESS: tai khoan hoat dong, role Admin → neu khong M3-004 (Q29)
    int  updateStatusByTherapist(Connection conn, int sessionId, int therapistAccountId,
                                 String toDbValue, LocalDateTime completedAt, LocalDateTime recordedAt) throws SQLException; // Q-STATUS (CAS; outcome_source = THERAPIST)
    int  closeScheduledByStaff(Connection conn, int sessionId, String toDbValue, LocalDateTime completedAt,
                               LocalDateTime recordedAt, int byAccountId, String source) throws SQLException;   // Q-CLOSE (CAS; source = RECEPTION | ADMIN) — goi A
    int  correctClosedOutcome(Connection conn, int sessionId, String fromDbValue, String toDbValue,
                              LocalDateTime completedAt, LocalDateTime recordedAt, int adminAccountId,
                              String reason) throws SQLException;                                               // Q-CORRECT (Completed <-> No-Show)
    int  cancelClosedByAdmin(Connection conn, int sessionId, String fromDbValue, LocalDateTime cancelledAt,
                             int adminAccountId, String reason) throws SQLException;                            // Q-CORRECT-CANCEL (chi SpaBookingEngine)
    List<OverdueSessionRow> findOverdueScheduled(LocalDateTime endedAtOrBefore) throws SQLException;            // Q-OVERDUE: Scheduled AND end_time <= ?
    List<StaySessionRow> findStartedByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException;    // Q-STAY-STARTED (trang le tan, khong co notes)
    int  cancelScheduled(Connection conn, int sessionId, LocalDateTime cancelledAt, int byAccountId, String role,
                         String reasonCode, String reasonText, String noteEncrypted) throws SQLException;       // Q-CANCEL (chi SpaBookingEngine) — ghi nguoi huy, vai tro, ly do
    int  updateTherapist(Connection conn, int sessionId, int fromTherapistAccountId,
                         int toTherapistAccountId) throws SQLException;                                         // Q-REASSIGN (chi SpaBookingEngine) — goi B
    List<TherapistSessionRow> findUpcomingForTherapist(int therapistAccountId, LocalDateTime now) throws SQLException; // Q-THERAPIST-UPCOMING: Scheduled AND end_time > ?
    SpaSession findSessionById(Connection conn, int sessionId) throws SQLException;                             // Q-SESSION, null neu khong co
    List<TherapistSessionRow> findDailyForTherapist(int therapistAccountId, LocalDate date) throws SQLException; // Q-DAILY
    List<TherapistSessionRow> findDailyForAdmin(LocalDate date) throws SQLException;                            // Q-DAILY-ADMIN
    TherapistSessionRow findByIdAndTherapist(int sessionId, int therapistAccountId) throws SQLException;        // Q-DETAIL, null neu khong co
    TherapistSessionRow findByIdForAdmin(int sessionId) throws SQLException;                                    // Q-DETAIL-ADMIN
    List<GuestSessionRow> findUpcomingByRecipient(int recipientGuestProfileId, LocalDateTime now) throws SQLException; // Q-MY
    List<GuestSessionRow> findUpcomingByDeclaration(int declarationId, LocalDateTime now) throws SQLException;  // Q-MY-DECL
    GuestSessionRow findByIdForRecipient(int sessionId, int recipientGuestProfileId) throws SQLException;       // Q-OWNER, null neu khong co
    GuestSessionRow findRowById(int sessionId) throws SQLException;                                             // Q-ROW, null neu khong co
    List<GuestSessionRow> findByRoomBooking(int roomBookingId) throws SQLException;                             // Q-ROOM
    List<StaySessionRow> findUpcomingByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException;   // Q-STAY-SESSIONS

    /** Giu lai cho tuong thich (BR-02, DEP-M3-9). Module 5 hien KHONG goi; M5 dung FolioDaoImpl.hasPendingSpaOrders. */
    int  countUnfinishedByRoomBooking(Connection conn, int roomBookingId) throws SQLException;                  // Q-UNFINISHED
}
```

```java
package com.grandhaven.dao;

/** SpaResourceLockDao — Module 3. Moi method la MOT cau SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK). @version 3.0 */
public interface SpaResourceLockDao {
    LockedStay lockRoomBooking(Connection conn, int roomBookingId) throws SQLException;                        // Q-LOCK-RB, null neu khong Checked-In
    SpaSession lockSession(Connection conn, int sessionId) throws SQLException;                                // Q-LOCK-SS
    Integer lockGuestProfile(Connection conn, int guestProfileId) throws SQLException;                         // Q-LOCK-GP, tra account_id (khach chi co ten KHONG goi)
    boolean lockTherapist(Connection conn, int therapistAccountId, String therapistRoleDbValue) throws SQLException; // Q-LOCK-TH
    boolean lockTreatmentRoom(Connection conn, int treatmentRoomId) throws SQLException;                       // Q-LOCK-TR, false neu Maintenance
}
```

```java
package com.grandhaven.dao;

/** TherapistScheduleDao — Module 3. Chi doc (ca lam do resort.sql sinh — Q11). @version 3.0 */
public interface TherapistScheduleDao {
    List<TherapistShift> findAvailableShiftsByDate(LocalDate date, String therapistRoleDbValue) throws SQLException; // Q-SHIFT
    boolean existsShiftCovering(Connection conn, int therapistAccountId, LocalDate date,
                                LocalDateTime start, LocalDateTime end) throws SQLException;                       // Q-SHIFT-COVER
}
```

```java
package com.grandhaven.spa.support.dao;
// DAO ve du lieu cua module khac — Module 3 TU SO HUU ban cai dat de khong phu thuoc DAO cua module khac (ADR-M3-010).
// Chi doc tru FolioLineItemDao / AuditLogDao (chi INSERT).

public interface RoomBookingDao {
    ActiveStay findActiveStayForGuest(int guestProfileId) throws SQLException;          // phong Checked-In moi nhat cua nguoi dat HOAC thanh vien; null neu khong co
    default List<ActiveStay> findActiveStaysForGuest(int guestProfileId) throws SQLException;   // MOI phong Checked-In (nhieu phong → M3-019), theo check_in_date
    ActiveStay findActiveStayById(int roomBookingId) throws SQLException;               // null neu khong con Checked-In
    List<StayMember> findMembers(int roomBookingId) throws SQLException;                // nguoi dat + thanh vien da gan
    boolean isMemberOfStay(int roomBookingId, int guestProfileId) throws SQLException;  // nguoi dat HOAC room_booking_member
    default List<DeclaredGuest> findDeclaredGuests(int roomBookingId) throws SQLException;      // residence_declaration cua phong (khach chi co ten)
    default boolean isDeclaredGuest(int roomBookingId, int declarationId) throws SQLException;
    List<StaySearchRow> searchActiveStays(String keyword) throws SQLException;          // so villa / booking_code / ten, chi Checked-In
}
public interface HealthProfileDao {     // CAM SELECT * (DEP-M3-7); moi ham doc theo NGUOI NHAN cua buoi (ADR-M3-003)
    List<HealthProfile> findPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId, LocalDate today) throws SQLException;  // Q-HEALTH ("today" = ngay cua chinh buoi)
    int countUnconsentedPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId, LocalDate today) throws SQLException; // Q-HEALTH-UNCONSENTED
    List<HealthProfile> findPhysicalForAdmin(Connection conn, int sessionId, LocalDate today) throws SQLException;                         // Q-HEALTH-ADMIN
    int countUnconsentedPhysicalForAdmin(Connection conn, int sessionId, LocalDate today) throws SQLException;
    default int countSharedPhysical(Connection conn, int guestProfileId) throws SQLException;              // chi DEM, man chon nguoi
    default int countSharedPhysicalByDeclaration(Connection conn, int declarationId) throws SQLException;
}
public interface SpaServiceDao {
    SpaService findActiveById(Connection conn, int spaServiceId) throws SQLException;   // gia + duration hien tai; null neu is_active = 0
    SpaService findActiveById(int spaServiceId) throws SQLException;
    SpaService findById(Connection conn, int spaServiceId) throws SQLException;         // ke ca dich vu da ngung ban (de ghi dong huy phi)
    List<SpaService> findAllActive() throws SQLException;
}
public interface TreatmentRoomDao {
    List<TreatmentRoom> findSuitableByCategory(String category) throws SQLException;   // Q-ROOMS (co capacity)
}
public interface RetreatPackageDao {
    int findIncludedSpaSessions(int packageId) throws SQLException;                     // Q-PKG
    List<SpaInclusion> findSpaInclusions(int packageId) throws SQLException;            // Q-INCL (scope, choiceGroup, maxGuests)
    default String findPackageName(int packageId) throws SQLException;                  // Q-PKG-NAME
}
public interface FolioDao {
    Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException;  // Q-FOLIO, folio_id hoac null
    Integer findOpenByRoomBooking(int roomBookingId) throws SQLException;                            // Q-FOLIO-RO, khong khoa
}
public interface FolioLineItemDao {     // Module 3 chi INSERT
    int insertCharge(Connection conn, int folioId, String chargeType, String description,
                     BigDecimal amount, LocalDateTime chargeDate, String sourceModule) throws SQLException; // Q-CHARGE
}
public interface AuditLogDao {          // chi INSERT
    int insert(Connection conn, AuditLog log) throws SQLException;                                         // Q-AUDIT
}
public interface SpaAccountDao {        // dang nhap / hien ten; cung cap ca du lieu cho DevLoginServlet (dong khi spa.devLogin.enabled=false)
    Integer findGuestProfileId(int accountId) throws SQLException;
    String findFullName(int accountId) throws SQLException;
    List<DevAccountRow> findDevLoginAccounts() throws SQLException;
    DevAccountRow findDevLoginAccount(int accountId) throws SQLException;
}
```

### 8.3. DTO và kiểu phụ trợ

| DTO / kiểu                                                             | Gói                                       | Field                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | Ghi chú                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| ----------------------------------------------------------------------- | ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `SpaBookingRequest`                                                   | `dto.request`                            | `int spaServiceId`, `LocalDateTime startTime`, `int therapistAccountId`, `String notes`, `Integer roomBookingId`, `Integer recipientGuestProfileId`, `Integer bookedByKey` (Q25), `Integer partnerGuestProfileId`, `int partnerTherapistAccountId` (v3.8, Q14)                                                                                                                                                                                                                                                                                         | `notes` ≤ 500 ký tự. `bookedByKey` (`RecipientKey`) là khoá người đặt lịch — **từ v3.7 giao diện không còn gửi** (luôn `null` = chính khách nếu họ ở phòng); nếu một yêu cầu tự tạo vẫn gửi thì Service chỉ nhận người thuộc phòng đang chọn, ngoài ra M3-020. **Không** có giá, `guestProfileId`. `roomBookingId` (`stay`) và `recipientGuestProfileId` (`member`, `RecipientKey`) là **đề xuất của client**, Service kiểm tra lại (M3-002 / M3-014). Có constructor 4 và 5 tham số cho code cũ / test. *(v3.8)* `partnerGuestProfileId` (`partner`, `RecipientKey`) là người thứ hai của cặp Massage đôi, `partnerTherapistAccountId` lấy từ phần thứ ba của `slot`; Service kiểm lại (cùng phòng, khác người dùng liệu trình — `M3-026` / `M3-014`); dịch vụ khác bỏ qua. Thêm constructor 7 tham số cho code cũ |
| `PaidSpaBookingRequest`                                               | `dto.request`                            | như `SpaBookingRequest` + `PaymentMode paymentMode` (trước `roomBookingId`); v3.8: cùng hai trường người thứ hai ở cuối                                                                                                                                                                                                                                                                                                                                                                                                   |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `GuestSlotRequest`                                                    | `dto.request`                            | `int spaServiceId`, `LocalDate date`, `SpaBookingMode mode`, `Integer preferredTherapistId`, `Integer excludeSessionId`, `Integer roomBookingId`, `Integer recipientGuestProfileId`, `Integer partnerGuestProfileId` (v3.8)                                                                                                                                                                                                                                                                                      | `excludeSessionId` chỉ có khi đổi lịch; `partnerGuestProfileId` chỉ cho Massage đôi (Q14)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `SpaRescheduleRequest`                                                | `dto.request`                            | `int sessionId`, `LocalDateTime newStartTime`, `int therapistAccountId`, `int partnerTherapistAccountId` (v3.8)                                                                                                                                                                                                                                                                                                                                                                                                          | Không đổi dịch vụ, không đổi người dùng liệu trình; phòng lấy từ chính buổi. *(v3.8)* Buổi thuộc cặp Massage đôi: đổi cả cặp, `partnerTherapistAccountId` là therapist mới của người kia (thiếu → `M3-001`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `SessionStatusRequest`                                                | `dto.request`                            | `int sessionId`, `SpaSessionStatus newStatus`                                                                                                                                                                                                                                                                                                                                                                                                                                      | Chỉ nhận `COMPLETED` / `NO_SHOW` (dùng cho therapist, lễ tân và Admin đóng buổi)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `OutcomeCorrectionRequest`                                            | `dto.request`                            | `int sessionId`, `SpaSessionStatus newStatus`, `String reason`                                                                                                                                                                                                                                                                                                                                                                                                                   | **v3.2, Q26.** Admin hiệu chỉnh; `reason` bắt buộc, ≤ 500 ký tự                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| `StaffCancelRequest`                                                  | `dto.request`                            | `int sessionId`, `String reasonCode`, `String note`                                                                                                                                                                                                                                                                                                                                                                                                                              | **v3.2, Q27.** Mọi `note` ≤ 500 ký tự (quá dài → `M3-001`). Therapist: `reasonCode` ∈ `THERAPIST_UNAVAILABLE` / `UNSAFE_TO_PERFORM` / `OPERATIONAL_ISSUE` / `OTHER`, `note` tuỳ chọn (mã hoá). Admin: `reasonCode` ∈ danh sách nhân viên, `note` = lý do tự nhập (bắt buộc)                                                                                                                                                                                                                                                             |
| `ExtraSpaBookingRequest`                                              | `dto.request`                            | `int roomBookingId`, `int recipientGuestProfileId`, `int spaServiceId`, `LocalDateTime startTime`, `int therapistAccountId`, `PaymentMode paymentMode`, `SpaBookingMode mode`, `int partnerGuestProfileId`, `int partnerTherapistAccountId` (v3.8)                                                                                                                                                                                                                                                                                            | `recipientGuestProfileId` là `RecipientKey` (có thể âm). Lễ tân **không** nhập `notes`. `mode` mặc định `PAID`; `INCLUDED` (gói C, Q28) → `isIncluded()`, bỏ qua `paymentMode`                                                                                                                                                                                                                                                                                                                                                                     |
| `ReceptionCancelRequest`                                              | `dto.request`                            | `int sessionId`, `String reason`, `String reasonCode`, `boolean byAdmin`                                                                                                                                                                                                                                                                                                                                                                                                       | `reason` bắt buộc, ≤ 200 ký tự, không ghi thông tin sức khoẻ. `reasonCode` thiếu → `OTHER`; ngoài danh sách nhân viên (`GUEST_REQUEST` + bốn mã của therapist) → `M3-001`. `byAdmin` lấy từ vai trò (Q29, GAP-M3-17). Hàm tạo hai tham số cũ giữ lại                                                                                                                                                                                                                                                                                           |
| `SlotQuery`                                                           | `dto.request`                            | `int spaServiceId`, `LocalDate date`, `int recipientGuestProfileId`, `Integer preferredTherapistId`, `Integer excludeSessionId`, `LocalDateTime now`, `int roomBookingId`, `int partnerRecipientId`, `Integer excludePartnerSessionId` (v3.8)                                                                                                                                                                                                                                                                                                | Service tạo, không từ form. `roomBookingId` cần cho luật phòng đôi; *(v3.8)* `forCouple(partner, excludePartnerSessionId)` gắn người thứ hai (đổi lịch cặp: loại cả buổi cũ của người kia khỏi danh sách bận)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| `SpaBookingPageResponse`                                              | `dto.response`                           | `villaNumber`, `includedTotal`, `remainingTotal`, `List<SpaIncludedServiceDto> includedServices`, `List<PaidServiceDto> paidServices`, `List<SpaSessionResponse> mySessions` (cả phòng), `checkInDate`, `checkOutDate`, `firstBookableDate`, `lastBookableDate`, `roomBookingId`, `bookingCode`, `packageName`, `stayCount`, `memberCount`                                                                                                             | `paidServices` luôn có trong kỳ lưu trú (Q6). `stayCount > 1` → giao diện hiện nút "Đổi phòng"; `memberCount > 1` → hiện bộ chọn người                                                                                                                                                                                                                                                                                                                                                                                                                         |
| `SpaIncludedServiceDto`                                               | `dto.response`                           | `int spaServiceId`, `String serviceName`, `int durationMinutes`, `int quantity`, `int remainingForService`                                                                                                                                                                                                                                                                                                                                                                   |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `PaidServiceDto`                                                      | `dto.response`                           | `spaServiceId`, `serviceName`, `durationMinutes`, `BigDecimal price`, `category`, `description`, `descriptionEn`, `imagePath`, `boolean includedAvailable`                                                                                                                                                                                                                                                                                                           | `includedAvailable = true` → dịch vụ còn đặt được trong gói: JSP nhắc "còn buổi miễn phí trong gói", không hiện nút đặt trả phí (Q6). Mô tả hiển thị theo `spaLang`; đường dẫn ảnh được chuẩn hoá ngay trong `PaidServiceDto`                                                                                                                                                                                                                                                                                                               |
| `SpaStayChoice`                                                       | `dto.response`                           | `roomBookingId`, `villaNumber`, `bookingCode`, `packageName`, `checkInDate`, `checkOutDate`, `guestCount`, `nights`, `includedTotal`, `remainingTotal`, `List<SpaIncludedServiceDto> includedServices`, `upcomingSessions`, `stayOpen`                                                                                                                                                                                                                       | Một dòng của màn chọn phòng; mỗi phòng tính hạn mức riêng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `SpaMemberChoice`                                                     | `dto.response`                           | `int key` (`RecipientKey`), `fullName`, `booker`, `self`, `healthProfileMissing`, `upcomingCount`                                                                                                                                                                                                                                                             | Màn chọn người dùng liệu trình (v3.7: không còn danh sách người đặt); `healthProfileMissing` chỉ là cảnh báo mềm                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `SpaBookedBy`                                                         | `dto.response`                           | `personName`, `accountName`, `staff`, `viaOtherAccount`; `getLabel()`                                                                                                                                                                                                                                                                                                                                                                                                        | **v3.1, Q25.** Người đặt lịch, có trong `GuestSessionRow`, `TherapistSessionRow`, `StaySessionRow` và `SpaSessionResponse`, `TherapistSessionResponse`, `StaySessionDto` (`getBookedBy()`). Nhãn: tên người đặt; "<tên> (qua tài khoản <tài khoản>)" khi người đặt khác chủ tài khoản đã bấm; "Lễ tân <tên>" khi lễ tân đặt; "Không rõ" ở buổi cũ. Chỉ tên và vai trò (BR-03)                                                                                                                                         |
| `SlotSearchResponse`                                                  | `dto.response`                           | `LocalDate date`, `List<SlotDto> slots` (chọn được), `List<SlotDto> entries` (mọi khung hiển thị — Q13), `SlotEmptyReason emptyReason`, `List<LocalDate> suggestedDates`                                                                                                                                                                                                                                                                                             | `getMorningItems()` / `getAfternoonItems()` / `getEveningItems()` trả `SlotItemDto` (gộp dải khung không chọn được liền nhau)                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| `SlotItemDto`                                                         | `dto.response`                           | `SlotDto first`, `SlotDto last`, `int slotCount`                                                                                                                                                                                                                                                                                                                                                                                                                                 | Một khung chọn được hoặc một dải "10:00–11:30 · Hết chỗ" (Q13)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `SlotDto`                                                             | `dto.response`                           | `int gridIndex`, `LocalDateTime startTime`, `endTime`, `int therapistAccountId`, `String therapistName`, `SlotStatus status`, `int capacity`, `int freeTherapistCount`, `int freeRoomCount`, `int partnerTherapistAccountId`, `String partnerTherapistName` (v3.8)                                                                                                                                                                                                                                                                          | **Không** có `treatmentRoomId` — phòng chọn lúc khoá. Tạo bằng `SlotDto.bookable(...)` / `SlotDto.unavailable(...)`; *(v3.8)* `SlotDto.bookablePair(...)` cho cặp — `isCouple()`, `getTherapistLabel()` ("T1 & T2"), `getSlotValue()` = `"<start>|<therapist 1>|<therapist 2>"`; khung không chọn được không có therapist (Q13)                                                                                                                                                                                                                                                                                                                                                                                        |
| `SlotStatus`, `DayAvailability`                                     | `constant`                               | `AVAILABLE` / `LAST_ONE` / `FULL` / `YOUR_BOOKING`; `MANY` / `FEW` / `NONE`                                                                                                                                                                                                                                                                                                                                                                                              | Q13                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| `SpaSessionResponse`                                                  | `dto.response`                           | `sessionId`, `spaServiceId`, `serviceName`, `startTime`, `endTime`, `therapistName`, `roomName`, `status`, `boolean extra`, `PaymentMode paymentMode`, `BigDecimal chargeAmount`, `reschedulable`, `cancellable`, `roomBookingId`, `recipientGuestProfileId` (`RecipientKey`), `recipientName`                                                                                                                                                       | Không có `notes`. `reschedulable`/`cancellable` = `Scheduled` và `now < start − 24h`. Có nhãn ngày / giờ định dạng sẵn (`getDateLabel()`, `getRangeLabel()`)                                                                                                                                                                                                                                                                                                                                                                                                 |
| `TherapistSessionResponse`                                            | `dto.response`                           | `sessionId`, `startTime`, `endTime`, `guestName`, `therapistName`, `serviceName`, `roomName`, `villaNumber`, `status`, `boolean canMarkStatus`, `SpaBookedBy bookedBy`, `boolean canStaffClose`, `SpaOutcome outcome`, `boolean canCancel`, `boolean canComplete`                                                                                                                                                                                        | Không có dữ liệu sức khoẻ, không có giá. `guestName` lấy từ tài khoản hoặc `residence_declaration.guest_name`. `canMarkStatus` = therapist ghi "Khách không đến" được (từ giờ bắt đầu), `canComplete` = therapist bấm "Hoàn thành" được (quá 50% thời lượng, Q30; `getCompleteAfterLabel()` là mốc 50% dùng cho dòng gợi ý), `canStaffClose` = Admin đóng được (từ giờ kết thúc), `canCancel` = huỷ được (chưa tới giờ kết thúc)                                                                             |
| `SessionDetailResponse`                                               | `dto.response`                           | `TherapistSessionResponse session`, `HealthInfoStatus healthStatus`, `List<PhysicalNoteDto> physicalNotes`, `String guestRequestNote`                                                                                                                                                                                                                                                                                                                                          | `guestRequestNote` = `spa_session.notes` đã giải mã (null nếu không có)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| `PhysicalNoteDto`                                                     | `dto.response`                           | `conditionName`, `severity`, `note`                                                                                                                                                                                                                                                                                                                                                                                                                                              | Chỉ `PHYSICAL_CONDITION`, đã đồng ý                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| `StaySearchResponse`                                                  | `dto.response`                           | `roomBookingId`, `villaNumber`, `bookingCode`, `bookerName`, `memberCount`, `LocalDate checkOutDate`                                                                                                                                                                                                                                                                                                                                                                       | Không có dữ liệu sức khoẻ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `ReceptionStayPageResponse`                                           | `dto.response`                           | `roomBookingId`, `villaNumber`, `bookingCode`, `checkInDate`, `checkOutDate`, `List<StayMemberDto> members`, `includedTotal`, `remainingTotal`, `List<PaidServiceDto> services`, `List<StaySessionDto> upcomingSessions`, `boolean folioOpen`, `lastBookableDate`, `List<StayMemberDto> recipients`, `List<StayChoiceDto> stayChoices`, `List<StaySessionDto> startedSessions` (buổi đã bắt đầu, để đóng buổi — Q26), `getUnclosedCount()` | `folioOpen = false` → JSP ẩn nút đặt; dịch vụ `includedAvailable` không chọn được (Q6). `recipients` = `RoomPeople` (gồm khách chỉ có tên, khoá âm); `stayChoices` = các gói cùng người đặt (Q23)                                                                                                                                                                                                                                                                                                                                                  |
| `StayChoiceDto`                                                       | `dto.response`                           | `roomBookingId`, `packageName`, `bookingCode`, `villaNumber`                                                                                                                                                                                                                                                                                                                                                                                                                   | Ô "Gói lưu trú" ở màn lễ tân                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| `StaySessionDto`                                                      | `dto.response`                           | `sessionId`, `startTime`, `endTime`, `serviceName`, `guestName`, `therapistName`, `roomName`, `extra`, `PaymentMode paymentMode`, `BigDecimal chargeAmount`, `SpaBookedBy bookedBy`, `String status`, `SpaOutcome outcome`, `boolean canClose`, `int therapistAccountId`, `List<TherapistChoiceDto> reassignOptions`                                                                                                                                   | Không có `notes`. `canClose` (Q26) và `reassignOptions` (Q27) do Service tính                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| `StayMemberDto`                                                       | `dto.response`                           | `int guestProfileId` (khoá, có thể âm ở `recipients`), `String fullName`, `boolean booker`                                                                                                                                                                                                                                                                                                                                                                                |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `ActiveStay`                                                          | `spa.support.dao`                        | `roomBookingId`, `bookingId`, `packageId`, `villaNumber`, `bookingCode`, `checkInDate`, `checkOutDate`, `bookerGuestProfileId`, `guestCount`, `coveredGuests`                                                                                                                                                                                                                                                                                                      | `lastSpaDay()` = `max(check_in, check_out − 1)`; `nights()` = `max(1, check_out − check_in)`. Hai constructor rút gọn cho test                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `StayMember`, `DeclaredGuest`, `StaySearchRow`, `DevAccountRow` | `spa.support.dao`                        | `StayMember(guestProfileId, accountId, fullName, booker)`; `DeclaredGuest(declarationId, guestName)`; `StaySearchRow(roomBookingId, villaNumber, bookingCode, bookerName, memberCount, checkOutDate)`; `DevAccountRow(accountId, fullName, email, roleName, guestProfileId)`                                                                                                                                                                                                   | Read model của DAO                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| `OccupiedInterval`                                                    | `dto.response` (read model)              | `int sessionId`, `int recipientGuestProfileId` (khoá), `int therapistAccountId`, `int treatmentRoomId`, `start`, `end`, `int roomBookingId`, `int spaServiceId`                                                                                                                                                                                                                                                                                                       | Kết quả Q-BLOCKING / Q-ROOM-OVERLAPS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| `TherapistShift`                                                      | `dto.response` (read model)              | `therapistAccountId`, `therapistName`, `start`, `end`                                                                                                                                                                                                                                                                                                                                                                                                                          | Kết quả Q-SHIFT                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| `TherapistSessionRow`, `GuestSessionRow`, `StaySessionRow`        | `dto.response` (read model)              | cột của Q-DAILY / Q-DETAIL; Q-MY / Q-OWNER / Q-ROW; Q-STAY-SESSIONS. `GuestSessionRow` có `recipientGuestProfileId` **và** `recipientDeclarationId`, `recipientKey()` trả khoá                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `LockedStay`                                                          | `dto.response` (read model)              | `roomBookingId`, `bookingId`, `packageId`, `checkInDate`, `checkOutDate`, `guestCount`, `coveredGuests`                                                                                                                                                                                                                                                                                                                                                                  | Kết quả Q-LOCK-RB; `nights()` dùng cho hạn mức                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `SpaInclusion`                                                        | `dto.response` (read model)              | `spaServiceId`, `quantity`, `serviceName`, `durationMinutes`, `BigDecimal price`, `category`, `scope`, `choiceGroup`, `Integer maxGuests`                                                                                                                                                                                                                                                                                                                            | Kết quả Q-INCL                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| `BookingCommand`                                                      | `service.impl` (record, package-private) | `Kind kind (INCLUDED / PAID)`, `int roomBookingId`, `int recipientGuestProfileId` (khoá), `int actorAccountId`, `SpaService service`, `LocalDateTime start`, `int therapistAccountId`, `Integer excludeSessionId`, `PaymentMode paymentMode`, `String notesEncrypted`, `LocalDateTime now`, `String correlationId`                                                                                                                                            | Đầu vào của `SpaBookingEngine`; `end()` = `start + duration`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| `CancelCommand`                                                       | `service.impl` (record)                  | `int sessionId`, `Canceller by (GUEST / RECEPTIONIST / THERAPIST / ADMIN)`, `Integer guestProfileId` (khoá người nhận của buổi), `int actorAccountId`, `String reasonCode`, `String reason`, `String noteEncrypted`, `LocalDateTime now`, `String correlationId`                                                                                                                                                                                               | Đầu vào của `SpaBookingEngine.cancel()`. `Canceller.dbRole()` → `cancelled_by_role` (`RECEPTIONIST` → `RECEPTION`). Hàm tạo cũ (không mã lý do) mặc định `GUEST_REQUEST` cho khách, `OTHER` cho nhân viên                                                                                                                                                                                                                                                                                                                                              |
| `OverdueSessionDto` / `OverdueSessionRow`                           | `dto.response`                           | `sessionId`, `roomBookingId`, `villaNumber`, `startTime`, `endTime`, `guestName`, `therapistName`, `serviceName`                                                                                                                                                                                                                                                                                                                                                       | **v3.2, Q26.** Dòng của danh sách "quá giờ chưa đóng" ở trang lễ tân; không có ghi chú / dữ liệu sức khoẻ                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| `SpaOutcome`                                                          | `dto.response`                           | `source` (`THERAPIST` / `RECEPTION` / `ADMIN`), `actorName`, `recordedAt`, `correctionReason`; `SpaOutcome.none()`, `of(...)`                                                                                                                                                                                                                                                                                                                                        | **v3.2, Q26.** Dòng "Đóng bởi" (VI / EN). Không có nguồn hệ thống / tự động                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `SpaCancelInfo`                                                       | `dto.response`                           | `role` (`GUEST` / `RECEPTION` / `THERAPIST` / `ADMIN`), `reasonCode`, `reasonText`, `actorName`, `cancelledAt`; hằng `THERAPIST_CODES`, `STAFF_CODES`; `forGuest()`                                                                                                                                                                                                                                                                                           | **v3.2, Q27.** `forGuest()` trả nhãn trung tính cho khách (không lộ mã lý do). Mã `OUTCOME_CORRECTION` chỉ do hiệu chỉnh của Admin ghi                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `CancelOutcome`                                                       | `service.impl` (record)                  | `int sessionId`, `int roomBookingId`, `boolean extra`, `Integer reversalLineItemId`                                                                                                                                                                                                                                                                                                                                                                                            |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `LockedSlot`                                                          | `service.impl` (record)                  | `int treatmentRoomId`, `LocalDateTime start`, `end`                                                                                                                                                                                                                                                                                                                                                                                                                              |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `LockedPair` | `service.impl` (record, v3.8) | `LockedSlot slot`, `BookingCommand first`, `second` | Kết quả của `lockAndValidatePair`: phòng đôi + hai lệnh đã kiểm tra (đổi lịch: therapist có thể đã hoán đổi) |
| `SlotFinderInput` / `SlotFinderResult`                              | `service.impl` (record)                  | input: shifts, rooms, occupied, recipientId, durationMinutes, stepMinutes, openTime, closeTime, earliestStart, preferredTherapistId, therapistBreakMinutes, **roomBookingId, spaServiceId**, **partnerRecipientId** (v3.8); result: `List<SlotDto> slots`, `SlotEmptyReason reason`, `List<SlotDto> entries` (Q13)                                                                                                                                                                                        | `SpaSlotFinder` thuần. `roomBookingId`, `spaServiceId` dùng cho `RoomSharing`; `partnerRecipientId ≠ 0` = chế độ cặp (`isCouple()`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| `CreditStatus`                                                        | `service.impl` (record)                  | `int remainingTotal`, `int remainingForService`, `boolean includedBookable`, `boolean paidAllowed`                                                                                                                                                                                                                                                                                                                                                                             | `CreditCalculator` thuần; `paidAllowed = !includedBookable` (Q6)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `PackageCredits`                                                      | `service.impl` (package-private)         | `total()`, `inclusions()`                                                                                                                                                                                                                                                                                                                                                                                                                                                          | Tính hạn mức từ `package_spa_inclusion` × số khách × số đêm (ADR-M3-009)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `RoomPeople.Person`                                                   | `service.impl` (record)                  | `int key`, `String name`, `boolean booker`                                                                                                                                                                                                                                                                                                                                                                                                                                       | Người ở phòng: người đặt → thành viên → khách chỉ có tên (khoá âm). `PersonNames.key()` bỏ danh xưng (Mr, Ms…) để nhận ra cùng một người ở hai nguồn; từ v3.6 (Q32) tên khai chỉ ghép với tài khoản khi được khai đúng một lần                                                                                                                                                                                                                                                                                                                                                                                                   |
| `RecipientKey`                                                        | `spa.support`                            | `ofProfile`, `ofDeclaration`, `of(profile, declaration)`, `isDeclaration`, `profileId`, `declarationId`                                                                                                                                                                                                                                                                                                                                                                    | Khoá người nhận: dương = `guest_profile_id`, âm = −`declaration_id`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `BusinessException`                                                   | `spa.support`                            | `String code`                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | Của Module 3, không dùng của module khác                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |

### 8.4. Lớp hạ tầng và hỗ trợ của Module 3 (ADR-M3-010)

| Lớp                                                             | Gói                                 | Vai trò                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | Ghi chú                                                                                                    |
| ---------------------------------------------------------------- | ------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| `SpaAccessFilter`                                              | `spa.support`                      | `@WebFilter("/spa/*")`: đăng nhập, phân quyền theo tiền tố (L20; `MANAGER` vào `/spa/therapist` và `/spa/reception` theo vai trò — Q29), `Cache-Control: no-store`, `X-Content-Type-Options`, `X-Frame-Options` (`SAMEORIGIN` + CSP `frame-ancestors 'self'` khi `embed=admin`, còn lại `DENY`), CSRF cho mọi `POST`                                                                                                                         | `requiredRoles(path)` và `isPublicLanding` là hàm tĩnh để test (`SpaAccessFilterTest`)          |
| `SpaAuth`, `SpaCurrentUser`, `SpaRoles`                    | `spa.support`                      | Đọc session do `LoginServlet` của Module 1 đặt (`accountId`, `role`, `guestProfileId`); `SpaRoles.normalize` nhận cả tên role trong DB (`Spa Therapist`, `Admin`) và tên enum; `ADMIN` → `MANAGER`                                                                                                                                                                                                                                                    |                                                                                                             |
| `SpaCsrf`                                                      | `spa.support`                      | Sinh / kiểm tra token CSRF trong session                                                                                                                                                                                                                                                                                                                                                                                                                                          | Form phải gửi tham số `_csrf` (khoá session `csrfToken`)                                            |
| `SpaCrypto`                                                    | `spa.support`                      | AES-256-GCM, tiền tố `v1:`, khoá từ `GH_DATA_KEY`; `decrypt` nhận cả chuỗi không tiền tố (bản mã hoá cũ của Module 1 qua `EncryptionUtil`, khoá `AES_SECRET_KEY`)                                                                                                                                                                                                                                                                                        | Lỗi → `SpaCryptoException` (`M3-017`)                                                                 |
| `SpaLocaleFilter`, `SpaI18n`, `SpaMessages`, `SpaFormat` | `controller.spa`, `util`         | Song ngữ riêng, mặc định tiếng Việt, khoá `spaLang` (cookie / session) tách khỏi `lang` của toàn site; `spa.properties` / `spa_en.properties`                                                                                                                                                                                                                                                                                                                  | `SpaI18n` dùng `ThreadLocal`, `SpaAccessFilter` gọi `SpaLocaleFilter.begin` / `SpaI18n.clear`   |
| `SpaComponents`, `SpaServiceFactory`, `SpaStartupListener` | `controller.spa`, `service.impl` | Nối dây: đọc `ServletContext` (tham số `spa.*`), tạo DAO + Service một lần, cung cấp cho Servlet                                                                                                                                                                                                                                                                                                                                                                      | Servlet không `new` DAO                                                                                  |
| `SpaServletSupport`, `SpaFlash`                              | `controller.spa`                   | Đọc tham số (`stay`, `member`, `date`, `startTime`), dựng URL chuyển hướng, thông báo flash qua session                                                                                                                                                                                                                                                                                                                                                           | `itineraryPath(roomBookingId)` → `/itinerary?stay=`                                                    |
| `SpaTransaction`, `SpaConnectionProvider`                    | `service.impl`, `util`           | `execute` / `read`: `setAutoCommit(false)`, `SET LOCK_TIMEOUT <spa.lock.timeoutMs>`, commit / rollback, trả `LOCK_TIMEOUT -1` khi xong; `mapSql` đổi `1205`/`1222` → `M3-007`, lỗi SQL khác hoặc lỗi mã hoá → `M3-017`                                                                                                                                                                                                                              | `SpaConnectionProvider` cấp `Connection` cho DAO                                                       |
| `SpaAccountService`                                            | `service`                          | Tra `guestProfileId` và tên đầy đủ của tài khoản đăng nhập cho `SpaAuth` (qua `SpaAccountDao`)                                                                                                                                                                                                                                                                                                                                                                   |                                                                                                             |
| `SpaMapper`, `SpaAuditJson`                                  | `service.impl`                     | Đổi hàng đọc → DTO; tạo JSON audit                                                                                                                                                                                                                                                                                                                                                                                                                                          |                                                                                                             |
| `SpaDemoConfig`                                                | `util`                             | `canRecordOutcome(now, startTime)` (therapist): mặc định `now >= startTime`; `canComplete(now, startTime, endTime)` (therapist, riêng `Completed`, Q30): mặc định `now − startTime > (endTime − startTime) / 2` (`isHalfElapsed` là phần không tính demo, `completeAfter` là mốc 50%); `canStaffClose(now, startTime, endTime)` (lễ tân / Admin, Q26): mặc định `now >= endTime`; chế độ demo cho phép sớm trong cùng ngày ở cả hai | `GH_SPA_DEMO_MODE` / `-Dgh.spa.demoMode=true`, **tắt** theo mặc định                          |
| `SpaSchedulingPolicy` (phần giới hạn khách, Q31) | `util` | `maxSessionsPerDay()` (`spa.guest.maxSessionsPerDay`, mặc định 3, `0` = tắt), `maxCancelsPerPersonPerDay()` (mặc định 1, `0` = tắt), `minCancelsPerRoomPerDay()` (mặc định 2); `guestCancelQuota(guestCount)` = `max(minCancelsPerRoomPerDay, maxCancelsPerPersonPerDay × max(1, guestCount))`, `Integer.MAX_VALUE` khi `maxCancelsPerPersonPerDay = 0` | Giá trị âm hoặc không phải số → `IllegalStateException` khi khởi động; constructor 10 tham số cũ giữ nguyên và dùng mặc định |
| `DevLoginServlet`                                              | `spa.support`                      | Đăng nhập thử cho dev (`/spa-dev/login`, `/spa-dev/logout`)                                                                                                                                                                                                                                                                                                                                                                                                                | **Đóng** khi `spa.devLogin.enabled=false` (mặc định); không bật ở môi trường chạy thật |

---

## 9. API Specification

> Ứng dụng Servlet/JSP server-rendered. Endpoint là URL mapping của Servlet; phản hồi là `forward` tới JSP hoặc `redirect`. Mỗi Servlet phục vụ đúng một nhóm chức năng (ADR-001 constraint 2). Mọi `POST` dưới `/spa/*` phải có token CSRF do **`SpaCsrf`** cấp và `SpaAccessFilter` kiểm (ADR-M3-010); thiếu / sai → 403, trang lỗi mã `CSRF`.

### 9.1. Endpoints Table

**Tham số dùng chung cho URL của khách** (mọi trang trong nhóm khách): `stay` = `room_booking_id` của phòng đang chọn (Service kiểm tra lại: phải `Checked-In` và khách là người đặt hoặc thành viên, sai → `M3-002`); `member` = `RecipientKey` của người dùng liệu trình (dương = tài khoản, âm = khách chỉ có tên; vắng / 0 = chính khách; không thuộc phòng → `M3-014`).

| Method           | Path                                                                                 | Auth                                                         | Roles                                                                                                               | Servlet                                                             | View / phản hồi                                                                                                                                                                                                                                                                                                     | Idempotent?              |
| ---------------- | ------------------------------------------------------------------------------------ | ------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------ |
| `GET`          | `/spa`                                                                             | Công khai                                                   | —                                                                                                                  | `SpaIntroServlet`                                                 | Trang giới thiệu spa (`SpaAccessFilter.isPublicLanding`)                                                                                                                                                                                                                                                          | Yes                      |
| `GET`          | `/spa-services`, `/spa-services/detail?id=`                                      | Công khai (đọc người đăng nhập chỉ để hiển thị) | —                                                                                                                  | `SpaCatalogServlet`                                               | `views/spa/spa-services.jsp`, `spa-service-detail.jsp`; khách đang lưu trú thấy thẻ "Buổi trong gói của phòng" và dòng xanh dịch vụ còn buổi trong gói; nhiều phòng chưa chọn → 302 `/spa/stays?to=services` hoặc `to=detail&id=`                                                      | Yes                      |
| `GET`          | `/spa-lang?lang=&back=`                                                            | Công khai                                                   | —                                                                                                                  | `SpaLanguageServlet`                                              | Đặt `spaLang` (session + cookie `HttpOnly`, `SameSite=Lax`) rồi 302 về `back` (chỉ nhận đường dẫn nội bộ Module 3, chặn open redirect); không `lang` → đảo ngôn ngữ                                                                                                                      | Yes                      |
| `GET`          | `/spa/stays?to=&id=`                                                               | Session                                                      | `GUEST`, `MANAGER`                                                                                              | `SpaStaySelectServlet` (UC11)                                     | Một phòng → 302 thẳng tới đích kèm `stay=`; nhiều phòng → `views/spa/spa-stays.jsp`; không có phòng → 302 `/spa/schedule` + `M3-002`. `to` ∈ {`schedule` (mặc định), `services`, `detail`, `start`} — đích lấy từ danh sách cố định, **không** nhận URL tuỳ ý | Yes                      |
| `GET`          | `/spa/members?spaServiceId=&mode=&stay=&member=`                                   | Session                                                      | `GUEST`, `MANAGER`                                                                                              | `SpaMemberSelectServlet`                                          | 302 sang `/spa/schedule/slots?...&member=` (việc chọn người nay nằm ngay trên trang chọn giờ; URL giữ lại để tương thích)                                                                                                                                                                            | Yes                      |
| `GET`          | `/spa/schedule?stay=`                                                              | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet` (UC11)                                | `views/spa/spa-booking.jsp`; nhiều phòng chưa chọn (`M3-019`) hoặc `stay` sai → 302 `/spa/stays?to=schedule`                                                                                                                                                                                            | Yes                      |
| `GET`          | `/spa/schedule/start?spaServiceId=&stay=`                                          | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet` (UC11, từ trang chi tiết dịch vụ) | 302 → `/spa/schedule/slots?spaServiceId=&mode=&stay=` hoặc `/spa/schedule`                                                                                                                                                                                                                                      | Yes                      |
| `GET`          | `/spa/schedule/slots?spaServiceId=&date=&mode=&excludeSessionId=&stay=&member=&partner=`    | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet`                                       | `views/spa/spa-time-slot.jsp` (dải 7 ngày, mức còn chỗ từng ngày — Q13)                                                                                                                                                                                                                                     | Yes                      |
| `POST`         | `/spa/schedule`                                                                    | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet`                                       | Thành công: flash + 302 → **`/itinerary?stay=<id>`** (Module 2)                                                                                                                                                                                                                                            | No                       |
| `POST`         | `/spa/schedule/paid`                                                               | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet` (UC11 mở rộng)                      | Thành công: flash + 302 → `/itinerary?stay=<id>`                                                                                                                                                                                                                                                                 | No                       |
| `GET`          | `/spa/schedule/confirmation?id=`                                                   | Session                                                      | `GUEST`                                                                                                           | `ScheduleSpaSessionServlet`                                       | `views/spa/spa-booking-confirmation.jsp` (buổi của người nhận **hoặc thành viên cùng phòng**; sai → `M3-003`)                                                                                                                                                                                    | Yes                      |
| `POST`         | `/spa/schedule/reschedule`                                                         | Session                                                      | `GUEST`                                                                                                           | `RescheduleSpaSessionServlet` (AF11-2)                            | Thành công: flash + 302 → `/itinerary?stay=<id>`                                                                                                                                                                                                                                                                 | No                       |
| `POST`         | `/spa/schedule/cancel`                                                             | Session                                                      | `GUEST`                                                                                                           | `CancelSpaSessionServlet` (AF11-2)                                | Thành công: flash + 302 → `/itinerary?stay=<id>`                                                                                                                                                                                                                                                                 | No                       |
| `GET`          | `/spa/therapist/schedule?date=&embed=`                                             | Session                                                      | `THERAPIST`, `MANAGER`                                                                                          | `TherapistScheduleServlet` (UC13)                                 | `views/spa/therapist-schedule.jsp` (Admin: toàn bộ buổi trong ngày — `getDailyScheduleForAdmin`)                                                                                                                                                                                                             | Yes                      |
| `GET`          | `/spa/therapist/session?id=&embed=`                                                | Session                                                      | `THERAPIST`, `MANAGER`                                                                                          | `SessionDetailServlet` (UC13)                                     | `views/spa/session-detail.jsp`                                                                                                                                                                                                                                                                                      | Yes (có ghi audit READ) |
| `POST`         | `/spa/therapist/session-status`                                                    | Session                                                      | `THERAPIST`, `MANAGER`                                                                                          | `MarkSessionStatusServlet` (UC14)                                 | 302 → `/spa/therapist/session?id=[&embed=admin]`                                                                                                                                                                                                                                                                   | No (CAS)                 |
| `POST`         | `/spa/therapist/session/cancel`                                                    | Session                                                      | `THERAPIST`, `MANAGER`                                                                                          | `CancelSessionByStaffServlet` (Q27)                               | Thành công: flash + 302 → `/spa/therapist/schedule[?embed=admin]`; lỗi: flash + 302 → `/spa/therapist/session?id=[&embed=admin]`. Therapist → `cancelByTherapist`, Admin (`isManager()`) → `cancelForAdmin`                                                                                          | No (CAS)                 |
| `POST`         | `/spa/therapist/session/correct`                                                   | Session                                                      | `THERAPIST`, `MANAGER` (Filter cho qua; Servlet trả 403 `M3-004` nếu không phải Admin — `isManager()`) | `CorrectSessionOutcomeServlet` (Q26)                              | 302 → `/spa/therapist/session?id=[&embed=admin]` (hoặc lịch trong ngày khi buổi đã huỷ) + flash                                                                                                                                                                                                             | No (CAS)                 |
| `GET`          | `/spa/reception?keyword=`                                                          | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet` (UC15)                                      | `views/spa/reception-spa.jsp` (kèm danh sách buổi **quá giờ chưa đóng** — Q26)                                                                                                                                                                                                                       | Yes                      |
| `GET`          | `/spa/reception/stay?roomBookingId=&booked=&cancelled=`                            | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet`                                             | `views/spa/reception-spa.jsp` (ô "Gói lưu trú" đổi giữa các gói cùng người đặt — Q23)                                                                                                                                                                                                                | Yes                      |
| `GET`          | `/spa/reception/slots?roomBookingId=&recipientGuestProfileId=&spaServiceId=&date=&partnerGuestProfileId=` | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet`                                             | `views/spa/reception-spa.jsp`; `recipientGuestProfileId` là `RecipientKey` (có thể âm)                                                                                                                                                                                                                      | Yes                      |
| `POST`         | `/spa/reception/book`                                                              | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet`                                             | 302 → `/spa/reception/stay?roomBookingId=&booked=` (thêm `&inc=1` khi `mode=INCLUDED` — Q28)                                                                                                                                                                                                                 | No                       |
| `POST`         | `/spa/reception/cancel`                                                            | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet`                                             | 302 → `/spa/reception/stay?roomBookingId=&cancelled=`                                                                                                                                                                                                                                                              | No                       |
| `POST`         | `/spa/reception/close`                                                             | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet` (Q26)                                       | 302 → `/spa/reception/stay?roomBookingId=` + flash (lỗi cũng về trang này)                                                                                                                                                                                                                                     | No (CAS)                 |
| `POST`         | `/spa/reception/reassign`                                                          | Session                                                      | `RECEPTIONIST`, `MANAGER`                                                                                       | `ReceptionSpaServlet` (Q27)                                       | 302 → `/spa/reception/stay?roomBookingId=` + flash                                                                                                                                                                                                                                                                 | No                       |
| `GET`/`POST` | `/spa-dev/login`, `/spa-dev/logout`                                              | —                                                           | —                                                                                                                  | `DevLoginServlet`                                                 | **Đóng** (404) khi `spa.devLogin.enabled=false` (mặc định). Chỉ dùng ở máy dev                                                                                                                                                                                                                       | —                       |

> **Phân quyền theo URL — `SpaAccessFilter`** (`@WebFilter("/spa/*")`, L20, ADR-M3-010): so khớp theo tiền tố, **cụ thể trước chung sau**; `/spa-services`, `/spa-lang` nằm ngoài `/spa/*` nên công khai (chỉ qua `SpaLocaleFilter`).
>
> ```java
> /spa/therapist  → THERAPIST, MANAGER   (Q29: Admin theo vai trò, không cần embed=admin)
> /spa/reception  → RECEPTIONIST, MANAGER
> /spa/*          → GUEST, MANAGER       // trừ đúng "/spa" (trang giới thiệu, công khai)
> ```
>
> `MANAGER` lọt qua Filter ở nhóm khách nhưng không có `guestProfileId`, nên Service trả `M3-002` — Manager **không** đặt spa thay khách. Ở nhóm lễ tân, `MANAGER` dùng được màn lễ tân (Admin nhúng trong Staff Management với `embed=admin`; Servlet giữ `embed=admin` trong URL chuyển hướng). Ở nhóm therapist, `MANAGER` vào được theo vai trò (Q29); Servlet chọn nhánh Admin bằng `user.isManager()`, còn tham số `embed=admin` chỉ quyết định khung nhúng và đường chuyển hướng — người **không** phải Admin gửi `embed=admin` vẫn chạy nhánh therapist bình thường. Mọi hàm `*ForAdmin`, hiệu chỉnh và huỷ của Admin còn kiểm lại quyền Admin trong SQL (`requireAdminAccess`, sai → `M3-004`). Role sai → 403 `M3-004`. Chưa đăng nhập → 302 tới trang đăng nhập. Bản 001 có `"/spa/payment-return"` công khai; từ bản 002 **bỏ** (không còn thanh toán online).
>
> **Khung nhúng (`embed=admin`):** trang Staff Management của Module 1 nhúng `iframe` tới `/spa/therapist/schedule?embed=admin` và `/spa-services?embed=admin` (tab xem dịch vụ). `SpaAccessFilter` đặt `X-Frame-Options: SAMEORIGIN` và `Content-Security-Policy: frame-ancestors 'self'` khi có `embed=admin`; mọi trường hợp khác `X-Frame-Options: DENY`. Mọi trang `/spa/*` có `Cache-Control: no-store` (trang có thể chứa dữ liệu sức khoẻ).

### 9.2. Request / Response

#### `GET /spa/stays?to=&id=` — Chọn phòng (khi tài khoản có nhiều phòng `Checked-In`)

Servlet gọi `SpaSessionService.listStays(guestProfileId)`. Không ghi dữ liệu.

| Kết quả                                     | HTTP | Phản hồi                                                                                                                                           |
| --------------------------------------------- | ---- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Một phòng duy nhất                         | 302  | `Location: <đích>?stay=<id>` (đích: `/spa/schedule`, `/spa-services`, `/spa-services/detail?id=`, `/spa/schedule/start?spaServiceId=`) |
| Nhiều phòng                                 | 200  | `spa-stays.jsp`: mỗi phòng một thẻ (villa, mã đặt phòng, gói, hạn mức còn lại, số buổi sắp tới)                                   |
| Không có phòng `Checked-In` (`M3-002`) | 302  | `Location: /spa/schedule` + thông báo flash                                                                                                      |

#### `GET /spa/schedule/start?spaServiceId=&stay=` — Đặt lịch từ trang chi tiết dịch vụ

Servlet gọi `getBookingPage(guestProfileId, stay)` rồi chọn chế độ theo `PaidServiceDto.includedAvailable` của dịch vụ đó (Q6) và từ đây mọi bước chạy trên đúng phòng của trang vừa đọc. Không ghi dữ liệu.

| Kết quả                                                                   | HTTP | Phản hồi                                                                  |
| --------------------------------------------------------------------------- | ---- | --------------------------------------------------------------------------- |
| Dịch vụ còn đặt được trong gói                                     | 302  | `Location: /spa/schedule/slots?spaServiceId=<id>&mode=INCLUDED&stay=<id>` |
| Dịch vụ khác đang bán                                                  | 302  | `Location: /spa/schedule/slots?spaServiceId=<id>&mode=PAID&stay=<id>`     |
| Dịch vụ không tồn tại / ngừng bán                                    | 302  | `Location: /spa/schedule?stay=<id>` + thông báo `M3-006`              |
| Không có phòng `Checked-In` (`M3-002`) hoặc kỳ lưu trú đã hết | 302  | `Location: /spa/schedule` (trang đặt lịch hiện lý do)                |
| Nhiều phòng chưa chọn (`M3-019`)                                      | 302  | `Location: /spa/stays?to=start&id=<spaServiceId>`                         |

#### `POST /spa/schedule` — Đặt buổi trong gói

```
spaServiceId=1&startTime=2026-10-21T10:30&therapistAccountId=7&notes=Prefer+gentle+pressure+around+lower+back&stay=1&member=-4&_csrf=...
```

| Kết quả                                                                                                           | HTTP | Phản hồi                                                                                                                                   |
| ------------------------------------------------------------------------------------------------------------------- | ---- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                        | 302  | `Location: /itinerary?stay=1` + flash ("Đã đặt …", giờ hẹn, hạn đổi / huỷ = giờ hẹn − 24h)                                   |
| Thiếu / sai tham số, giờ sai lưới                                                                              | 200  | `spa-time-slot.jsp` + `M3-001` / `M3-010`                                                                                              |
| Slot vừa bị đặt                                                                                                 | 200  | `spa-time-slot.jsp` + "Slot vừa được đặt. Vui lòng chọn slot khác" (`M3-007`), danh sách slot được tải lại, giữ ghi chú |
| Người nhận đã đủ `spa.guest.maxSessionsPerDay` buổi trong ngày (Q31) | 200 | `spa-time-slot.jsp` + `M3-024`, danh sách slot tải lại; trang hiện cảnh báo "đã đặt đủ N buổi" và ẩn nút xác nhận |
| Người dùng liệu trình không ở trong phòng                                                                   | 302  | `Location: /spa/schedule/slots?...` + `M3-014` (chọn lại người ngay trên trang chọn giờ)                                          |
| Phòng hết buổi trong gói / dịch vụ còn đặt được trong gói khi đặt trả phí / phòng không hợp lệ | 302  | `Location: /spa/schedule?stay=<id>` + `M3-005` / `M3-018` / `M3-002` + nhóm "Buổi trả phí"                                       |
| Nhiều phòng chưa chọn                                                                                           | 302  | `Location: /spa/stays?to=schedule`                                                                                                         |

#### `POST /spa/schedule/paid` — Đặt buổi trả phí

```
spaServiceId=2&startTime=2026-10-22T15:00&therapistAccountId=8&paymentMode=PAY_AT_USE&notes=&stay=1&member=2&_csrf=...
```

| Kết quả                                    | HTTP | Phản hồi                                      |
| -------------------------------------------- | ---- | ----------------------------------------------- |
| Thành công (`ROOM` hoặc `PAY_AT_USE`) | 302  | `Location: /itinerary?stay=1` + flash         |
| Dịch vụ còn đặt được trong gói      | 302  | `Location: /spa/schedule?stay=1` + `M3-018` |
| Không có folio `Open`                    | 200  | `spa-time-slot.jsp` + `M3-011`              |
| Người nhận đã đủ buổi trong ngày (Q31) | 200 | `spa-time-slot.jsp` + `M3-024` (buổi trả phí cũng được tính) |

#### `POST /spa/schedule/reschedule` và `POST /spa/schedule/cancel`

```
sessionId=102&startTime=2026-10-23T09:30&therapistAccountId=8&spaServiceId=2&mode=PAID&date=2026-10-23&stay=1&_csrf=...     (đổi lịch)
sessionId=102&stay=1&_csrf=...                                                                                           (huỷ)
```

| Kết quả                                   | HTTP | Phản hồi                                                                                                |
| ------------------------------------------- | ---- | --------------------------------------------------------------------------------------------------------- |
| Thành công                                | 302  | `Location: /itinerary?stay=<roomBookingId của buổi>` + flash                                          |
| Đổi lịch: slot vừa bị đặt / giờ sai | 302  | `Location: /spa/schedule/slots?spaServiceId=&mode=&date=&excludeSessionId=…` + `M3-007` / `M3-010` |
| Còn ≤ 24 giờ                             | 302  | `Location: /itinerary?stay=<id>` + `M3-008`                                                           |
| Đổi lịch sang ngày mà người nhận đã đủ `spa.guest.maxSessionsPerDay` buổi (Q31); đổi giờ trong cùng ngày thì không bị chặn | 302 | `Location: /itinerary?stay=<id>` + `M3-024` |
| Huỷ khi phòng đã hết lượt tự huỷ trong ngày (Q31) | 302 | `Location: /itinerary?stay=<id>` + `M3-025` |
| Không phải buổi của phòng mình        | 302  | `Location: /itinerary?stay=<id>` + `M3-003`                                                           |

> **Hộp xác nhận (Q31).** Trang chọn giờ (`GET /spa/schedule/slots`) nhận thêm `dayMax` và `dayLeft` (chỉ khi không phải đổi lịch và giới hạn đang bật): `dayLeft > 0` → `form#slotForm` có `data-confirm` ("Xác nhận đặt buổi spa này? … hiện còn X lần trong ngày này"); `dayLeft = 0` → hiện cảnh báo và ẩn nút xác nhận. Trang Lịch trình `GET /itinerary` (Module 2, `ItineraryServlet`) nhận `spaCancelsLeft` (phòng → số lần huỷ còn lại), `spaCancelPerPerson`, `spaCancelMinPerRoom`: còn lượt → nút Huỷ có hộp xác nhận ("… mỗi phòng chỉ được tự huỷ tối đa … hiện còn X lần huỷ hôm nay"); hết lượt → dòng giải thích thay nút Huỷ, nút Đổi giờ giữ nguyên. Nếu `ItineraryServlet` không đọc được số lần còn lại, chỉ ghi log `WARNING` và giữ hộp xác nhận chung; kiểm tra thật vẫn nằm ở Service (`M3-025`).

#### Massage đôi — tham số người thứ hai (v3.8, Q14)

```
spaServiceId=7&slot=2026-10-21T15:00|7|8&member=1002&partner=1003&notes=&stay=1&_csrf=...                      (POST /spa/schedule — trong gói)
spaServiceId=7&slot=2026-10-21T15:00|7|8&member=1002&partner=1003&paymentMode=ROOM&stay=1&_csrf=...            (POST /spa/schedule/paid)
sessionId=201&slot=2026-10-22T10:00|8|7&spaServiceId=7&mode=INCLUDED&date=2026-10-22&stay=1&_csrf=...          (POST /spa/schedule/reschedule — đổi cả cặp)
roomBookingId=1&recipientGuestProfileId=1002&partnerGuestProfileId=1003&spaServiceId=7&slot=2026-10-21T15:00|7|8&mode=INCLUDED&_csrf=...  (POST /spa/reception/book)
```

`slot` = `"<startTime>|<therapist người dùng liệu trình>|<therapist người thứ hai>"`; vẫn nhận `startTime`, `therapistAccountId`, `partnerTherapistAccountId` riêng. Dịch vụ không phải hạng mục `Couples Therapy` bỏ qua `partner`.

| Kết quả | HTTP | Phản hồi |
| -- | -- | -- |
| Thành công | 302 | Như buổi đơn; Lịch trình có **hai** buổi cùng giờ, cùng phòng Serenity Suite |
| Thiếu / trùng người thứ hai, phòng chỉ có một khách (`M3-026`); người thứ hai không ở phòng (`M3-014`) | 302 | Khách: về `/spa/schedule/slots?...` để chọn lại người; lễ tân: về trang tìm giờ + flash |
| Hai therapist trùng nhau hoặc phòng đôi không còn trống (`M3-007`) | 200 / 302 | Như "slot vừa bị đặt" của buổi đơn |
| Còn 1 buổi trong gói cho Massage đôi | 302 | `M3-005` / `M3-006` (cần 2 buổi) |
| Huỷ một trong hai buổi | 302 | Cả hai `Cancelled`; buổi trả phí: hai dòng phí âm |


#### `POST /spa/therapist/session-status`

```
sessionId=101&newStatus=COMPLETED&_csrf=...        (Admin thêm: &embed=admin)
```

| Kết quả                                                                                                                                                                                                                 | HTTP | Phản hồi                                                                                          |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | --------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                                                                              | 302  | `Location: /spa/therapist/session?id=101[&embed=admin]` + flash "đã đánh dấu"                |
| Chưa tới giờ bắt đầu / đã chuyển trước (`M3-009`); Admin chưa tới giờ kết thúc (`M3-021`); `newStatus` ∉ {`COMPLETED`, `NO_SHOW`} (`M3-001`); không phải buổi của therapist (`M3-003`) | 302  | Cùng `Location` như trên + flash mã lỗi (Post-Redirect-Get; trang chi tiết hiển thị lỗi) |

#### `POST /spa/reception/book`

```
roomBookingId=1&recipientGuestProfileId=-4&spaServiceId=2&startTime=2026-10-22T15:00&therapistAccountId=8&paymentMode=ROOM&_csrf=...
```

| Kết quả                                                                                                                                                                       | HTTP | Phản hồi                                                                                                                    |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | ----------------------------------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                                    | 302  | `Location: /spa/reception/stay?roomBookingId=1&booked=103`                                                                  |
| Mọi lỗi nghiệp vụ (`M3-014` người nhận không ở phòng, `M3-018` dịch vụ còn đặt được trong gói, `M3-007` slot vừa bị đặt, `M3-010`, `M3-011`…) | 302  | `Location: /spa/reception/slots?roomBookingId=&recipientGuestProfileId=&spaServiceId=&date=[&embed=admin]` + flash mã lỗi |

#### `POST /spa/reception/cancel`

```
sessionId=105&reason=Therapist+nghi+om&reasonCode=THERAPIST_UNAVAILABLE&_csrf=...
```

| Kết quả                                                                                                                                                                  | HTTP | Phản hồi                                                                       |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | -------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                               | 302  | `Location: /spa/reception/stay?roomBookingId=1&cancelled=105`                  |
| Thiếu lý do / quá 200 ký tự (`M3-001`); buổi đã bắt đầu / không còn `Scheduled` (`M3-009`); sai id (`M3-003`); không có folio `Open` (`M3-011`) | 302  | `Location: /spa/reception/stay?roomBookingId=1[&embed=admin]` + flash mã lỗi |

#### `POST /spa/reception/book` với `mode=INCLUDED` — buổi trong gói (gói C, Q28)

```
roomBookingId=1&recipientGuestProfileId=-4&spaServiceId=2&startTime=2026-10-22T15:00&therapistAccountId=8&mode=INCLUDED&_csrf=...
```

| Kết quả                                                                                                                                      | HTTP | Phản hồi                                                                                                           |
| ---------------------------------------------------------------------------------------------------------------------------------------------- | ---- | -------------------------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                   | 302  | `Location: /spa/reception/stay?roomBookingId=1&booked=104&inc=1`; `is_extra = 0`, không có `folio_line_item` |
| Hết hạn mức (`M3-005` / `M3-006`), người nhận không ở phòng (`M3-014`), slot vừa bị đặt (`M3-007`), sai giờ (`M3-010`) | 302  | `Location` về trang phòng + flash; **không** tự chuyển sang buổi trả phí                             |

#### `POST /spa/reception/close` — đóng buổi quá giờ (gói A, Q26)

```
roomBookingId=1&sessionId=105&newStatus=COMPLETED&_csrf=...        (newStatus: COMPLETED | NO_SHOW)
```

| Kết quả                                                                                                                                                            | HTTP | Phản hồi                                                                                                |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | --------------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                         | 302  | `Location: /spa/reception/stay?roomBookingId=1` + flash "đã đóng"; `outcome_source = 'RECEPTION'` |
| Chưa tới giờ kết thúc (`M3-021`); đã đóng / đổi trước (`M3-009`); buổi không thuộc phòng đang xem (`M3-003`); `newStatus` sai (`M3-001`) | 302  | Cùng `Location` + flash lỗi                                                                           |

#### `POST /spa/reception/reassign` — đổi therapist (gói B, Q27)

```
roomBookingId=1&sessionId=105&therapistAccountId=9&_csrf=...
```

| Kết quả                                                                                                                                                                                                                                                  | HTTP | Phản hồi                                                                              |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | --------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                                                                                                               | 302  | `Location: /spa/reception/stay?roomBookingId=1` + flash; giờ và phòng giữ nguyên |
| Trùng therapist hiện tại / thiếu `therapistAccountId` (`M3-001`); therapist mới bận hoặc không hợp lệ (`M3-007`); ngoài ca (`M3-010`); buổi đã bắt đầu / không còn `Scheduled` (`M3-009`); sai phòng / sai id (`M3-003`) | 302  | Cùng `Location` + flash lỗi                                                         |

#### `POST /spa/therapist/session/cancel` — therapist / Admin huỷ buổi (gói B, Q27)

```
sessionId=101&reasonCode=UNSAFE_TO_PERFORM&note=...&_csrf=...        (Admin thêm: &embed=admin; note = lý do tự nhập, bắt buộc với Admin)
```

| Kết quả                                                                                                                                                                                                                                       | HTTP | Phản hồi                                                                                                                                             |
| ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Thành công                                                                                                                                                                                                                                    | 302  | `Location: /spa/therapist/schedule[?embed=admin]` + flash; `cancelled_by_role = 'THERAPIST'` hoặc `'ADMIN'`; buổi trả phí có dòng phí âm |
| Mã lý do ngoài danh sách (`M3-001`); buổi của therapist khác (`M3-003`); đã chuyển trước (`M3-009`); folio đã đóng (`M3-011`); đã qua giờ kết thúc (`M3-022`); không phải Admin gọi nhánh Admin (`M3-004`) | 302  | `Location: /spa/therapist/session?id=101[&embed=admin]` + flash lỗi                                                                                 |

#### `POST /spa/therapist/session/correct` — Admin hiệu chỉnh kết quả đã đóng (gói A, Q26)

```
sessionId=101&newStatus=NO_SHOW&reason=Khach+khong+den&_csrf=...        (newStatus: COMPLETED | NO_SHOW | CANCELLED)
```

| Kết quả                                                                                                                                                                                                                                                                                                                                    | HTTP | Phản hồi                                                                                            |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- | ----------------------------------------------------------------------------------------------------- |
| Thành công                                                                                                                                                                                                                                                                                                                                 | 302  | `Location: /spa/therapist/session?id=101[&embed=admin]` + flash; audit `AdminSpaOutcomeCorrected` |
| Thiếu lý do / > 500 ký tự (`M3-001`); `newStatus` trùng trạng thái hiện tại hoặc không hợp lệ (`M3-001`); buổi chưa đóng hoặc đã huỷ / đã đổi trước (`M3-009`); folio đã đóng khi → `Cancelled` buổi trả phí (`M3-011`); quyền Admin bị thu hồi giữa chừng (`M3-004`, kiểm trong SQL) | 302  | Cùng `Location` + flash lỗi                                                                       |
| Người gọi không phải Admin (`!isManager()`)                                                                                                                                                                                                                                                                                           | 403  | Trang lỗi `M3-004`, không gọi Service                                                            |

> Bảng trên mô tả **hành vi quan sát được** của Servlet ở commit `2bd0764` và các thay đổi v3.2 (ghi chú ở từng mục). Với lỗi cần người dùng chọn lại phòng / người, Servlet dùng redirect kèm flash thay vì render trang lỗi (để địa chỉ trên thanh trình duyệt đúng bước cần sửa).

---

## 10. Bảng mã lỗi

> Tiền tố `M3-`. Mã lỗi + câu thông báo đi ra View; `stackTrace` chỉ vào log server. **Không** in `e.getMessage()` của `SQLException` lên JSP — mã lạ luôn thành `M3-017`. Thông báo hai ngôn ngữ nằm ở `spa.properties` (vi, mặc định) / `spa_en.properties` (khoá `error.M3-xxx`, ADR-M3-010); cột Message dưới đây ghi **đúng chữ trong hai file đó**. HTTP là mã của `SpaMessages.httpStatus` khi lỗi được render thành trang; khi Servlet chuyển hướng kèm flash (§9) người dùng chỉ thấy thông báo. Mã đã bỏ ở bản 002 **không được dùng lại** cho nghĩa khác. Nhóm mã `KNOWN` của `SpaMessages` gồm: `M3-001…011`, `014`, `017`…`025` và `CSRF` (HTTP `M3-024` / `M3-025` = 409).

| Code       | HTTP | Message (EN)                                                                                                                                          | Message (VI)                                                                                                                                                                 | Trigger                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| ---------- | ---- | ----------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `M3-001` | 400  | Some details are not valid. Please check and try again.                                                                                               | Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.                                                                                                                         | Thiếu / sai định dạng tham số; `notes` > 500 ký tự; `newStatus` ∉ {COMPLETED, NO_SHOW}; lý do huỷ của lễ tân trống hoặc > 200 ký tự; `keyword` tìm phòng > 100 ký tự; mã lý do huỷ ngoài danh sách cho phép (Q27); lý do hiệu chỉnh / huỷ của Admin trống hoặc > 500 ký tự, ghi chú riêng của therapist > 500 ký tự (Q26, Q27); `newStatus` của hiệu chỉnh không hợp lệ; đổi therapist sang chính therapist hiện tại                                                                                |
| `M3-002` | 403  | You don't have an active stay. Spa sessions can only be booked after check-in and during your stay.                                                   | Bạn chưa có phòng đang lưu trú. Buổi spa chỉ đặt được sau khi đã check-in và trong thời gian lưu trú.                                                    | Tài khoản không có `room_booking` `Checked-In` (kể cả qua `room_booking_member`) — Q7; `stay` / `roomBookingId` không còn `Checked-In` hoặc không thuộc khách; ngày đặt ngoài `[check_in_date, lastSpaDay]` (kể cả **ngày check-out** — Q16); lễ tân chọn phòng không còn `Checked-In`                                                                                                                                                                                                                         |
| `M3-003` | 404  | Session not found.                                                                                                                                    | Không tìm thấy buổi trị liệu.                                                                                                                                          | Sai id, không phải buổi của phòng mình (khách) / của mình (therapist), buổi đã huỷ khi mở chi tiết therapist. Không tiết lộ buổi có tồn tại; therapist huỷ buổi của therapist khác (Q27); lễ tân đóng / đổi therapist buổi không thuộc phòng đang xem                                                                                                                                                                                                                                                                      |
| `M3-004` | 403  | You don't have permission to view this page.                                                                                                          | Bạn không có quyền truy cập trang này.                                                                                                                                 | Role sai — chặn ở `SpaAccessFilter` (bản v3.0 / v3.1: Admin mở `/spa/therapist/*` không có `embed=admin` cũng nhận mã này — **từ v3.2 Admin vào theo vai trò**, Q29); hoặc `requireAdminAccess` không thấy tài khoản Admin đang hoạt động khi gọi hàm `*ForAdmin`, hiệu chỉnh, huỷ của Admin                                                                                                                                                                                                                      |
| `M3-005` | 409  | The room has used all of its included spa sessions.                                                                                                   | Phòng đã dùng hết số buổi spa trong gói.                                                                                                                             | EF11-2 — `remainingTotal = 0` (hạn mức `PackageCredits`). UI đề xuất buổi trả phí                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| `M3-006` | 409  | This treatment is not in the package or has been used up. Please choose another treatment.                                                            | Dịch vụ không có trong gói hoặc đã dùng hết. Vui lòng chọn dịch vụ khác.                                                                                      | Dịch vụ không thuộc `package_spa_inclusion`, hoặc `remainingForService = 0` (phòng vẫn còn buổi khác — chọn dịch vụ khác), hoặc `spa_service.is_active = 0` / không tồn tại                                                                                                                                                                                                                                                                                                                                                            |
| `M3-007` | 409  | That time was just booked. Please choose another time.                                                                                                | Slot vừa được đặt. Vui lòng chọn slot khác.                                                                                                                         | EF11-1: chồng lấn phát hiện dưới khoá; therapist đã chọn không còn rảnh / chưa đủ khoảng nghỉ 15 phút sau buổi trước (Q12); người nhận đã có buổi chồng lấn; không còn phòng phù hợp (kể cả phòng đôi đã đủ chỗ / khác phòng villa); therapist không hợp lệ; SQL Server `1205` / `1222`                                                                                                                                                                                                                  |
| `M3-008` | 409  | Sessions can only be changed or cancelled while more than 24 hours remain before the appointment.                                                     | Chỉ đổi / huỷ được khi còn hơn 24 giờ trước giờ hẹn.                                                                                                           | Q10 — `now >= start_time − 24h` (khách đổi / huỷ)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| `M3-009` | 409  | This status change is not allowed.                                                                                                                    | Chuyển trạng thái không hợp lệ.                                                                                                                                        | Vi phạm §6.8; UC14 khi `now < start_time` (trừ chế độ demo); lễ tân huỷ buổi đã bắt đầu; CAS trả 0 dòng; đổi lịch / huỷ buổi không còn `Scheduled`; hiệu chỉnh buổi chưa đóng hoặc đã huỷ (Q26); đổi therapist khi buổi đã bắt đầu / không còn `Scheduled` (Q27)                                                                                                                                                                                                                                              |
| `M3-010` | 409  | The selected time can't be booked. Please choose another time.                                                                                        | Giờ đã chọn không đặt được. Vui lòng chọn giờ khác.                                                                                                            | `startTime` trước `now + spa.minLeadMinutes`; không nằm trên lưới `spa.slot.stepMinutes` tính từ `spa.openTime`; ngoài `spa.openTime`–`spa.closeTime` (mặc định 09:00–22:00) hoặc sang ngày khác; không nằm trọn trong một ca của therapist                                                                                                                                                                                                                                                                                  |
| `M3-011` | 409  | The room has no open folio. Please contact the front desk.                                                                                            | Phòng không có folio đang mở. Vui lòng liên hệ lễ tân.                                                                                                             | Đặt buổi trả phí hoặc huỷ buổi trả phí mà không có `folio` `Open`; therapist / Admin huỷ buổi trả phí, hoặc Admin hiệu chỉnh buổi trả phí → `Cancelled`, khi folio đã đóng (Q26, Q27)                                                                                                                                                                                                                                                                                                                                         |
| `M3-012` | —   | *(bỏ từ bản 002 — phiên thanh toán hết hạn)*                                                                                                | —                                                                                                                                                                           | —                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| `M3-013` | —   | *(bỏ từ bản 002 — callback thanh toán sai)*                                                                                                    | —                                                                                                                                                                           | —                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| `M3-014` | 409  | This person is not staying in the selected room.                                                                                                      | Người này không ở trong phòng đang chọn.                                                                                                                             | Khoá người nhận không thuộc `RoomPeople` của phòng (không phải người đặt, thành viên hay khách trong bản khai) — ADR-M3-007. *Bản 002 ghi "Tài khoản này chưa gắn vào phòng"*                                                                                                                                                                                                                                                                                                                                                    |
| `M3-015` | —   | *(bỏ từ bản 002 — khách nay tự huỷ được buổi trả phí khi còn hơn 24h)*                                                               | —                                                                                                                                                                           | —                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| `M3-016` | —   | *(bỏ từ bản 002 — mất slot sau khi trả tiền online)*                                                                                         | —                                                                                                                                                                           | —                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| `M3-017` | 500  | System error. Please try again later.                                                                                                                 | Lỗi hệ thống. Vui lòng thử lại sau.                                                                                                                                    | `SQLException` không lường trước (khác `1205`/`1222`); `SpaCryptoException` khi mã hoá / giải mã (thiếu `GH_DATA_KEY`, dữ liệu hỏng); mã lạ bất kỳ                                                                                                                                                                                                                                                                                                                                                                                  |
| `M3-018` | 409  | This treatment is still available in your package — please book it as an included session (free of charge).                                          | Dịch vụ này vẫn còn buổi trong gói của phòng — hãy đặt buổi trong gói (miễn phí).                                                                           | Q6 — đặt buổi trả phí (khách hoặc lễ tân) cho dịch vụ còn đặt được trong gói (`CreditStatus.paidAllowed = false`): thuộc gói, `remainingForService > 0` và `remainingTotal > 0`                                                                                                                                                                                                                                                                                                                                                     |
| `M3-019` | 409  | Your account has more than one room currently in stay. Please choose the room you want to book the spa for.                                           | Tài khoản của bạn có nhiều phòng đang lưu trú. Vui lòng chọn phòng muốn đặt spa.                                                                             | **Mới ở v3.0** (Q17). Tài khoản có hơn một phòng `Checked-In` mà request không có `stay`. Servlet không hiện lỗi mà chuyển tới `/spa/stays`                                                                                                                                                                                                                                                                                                                                                                                        |
| `M3-020` | 409  | The booker is not in the selected room / package. Only someone staying in this room / package can be chosen as the booker. Please choose the booker again from the list. | Người đặt không thuộc phòng / gói đang chọn. Chỉ người ở đúng phòng / gói này mới được chọn làm người đặt. Vui lòng chọn lại người đặt trong danh sách. | **Mới ở v3.1** (Q25); sửa ở v3.3 (cho thêm người đi cùng ở phòng / gói khác); **sửa ở v3.7**: `bookedBy` không thuộc `RoomPeople` của phòng đang đặt (người không ở đâu, người của phòng / gói khác — kể cả cùng một tài khoản —, người đặt phòng không ở lại tự chọn mình). Từ v3.7 giao diện không còn gửi `bookedBy`, nên mã này chỉ xuất hiện khi một yêu cầu tự tạo gửi khoá người đặt sai. Kiểm tra trước khi mở transaction, không ghi gì. Servlet quay về trang chọn giờ kèm thông báo |
| `M3-021` | 409  | The session has not ended yet. Reception / Admin can close a session only after its end time (before that, the therapist closes it).                  | Chưa đến giờ kết thúc buổi. Lễ tân / Admin chỉ đóng được buổi sau giờ kết thúc (trước đó do trị liệu viên đóng).                                 | **Mới ở v3.2** (Q26). Lễ tân (`closeSession`) hoặc Admin (`markSessionStatusForAdmin`) đóng buổi khi `now < end_time` và `SpaDemoConfig.canStaffClose` trả `false` (chế độ demo tắt, hoặc không cùng ngày)                                                                                                                                                                                                                                                                                                                    |
| `M3-022` | 409  | The session has already ended and can no longer be cancelled. If the outcome needs fixing, Admin uses “Correct outcome” on the session page.        | Buổi đã qua giờ kết thúc nên không huỷ được nữa. Nếu kết quả cần sửa, Admin dùng “Hiệu chỉnh kết quả” ở trang chi tiết buổi.                     | **Mới ở v3.2** (Q27). Therapist hoặc Admin huỷ buổi khi `now >= end_time` (`SpaBookingEngine.requireNotEnded`)                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| `M3-023` | 409  | You can use “Mark completed” only after more than 50% of the session has passed. If the guest did not show up, choose “Mark no-show”.             | Chỉ bấm “Hoàn thành” được sau khi buổi đã diễn ra quá 50% thời lượng. Nếu khách không đến, hãy chọn “Khách không đến”.                         | **Mới ở v3.4** (Q30). Therapist ghi `Completed` khi `now − start_time <= (end_time − start_time) / 2` và chế độ demo tắt (`SpaDemoConfig.canComplete`). `No-Show` không gặp mã này                                                                                                                                                                                                                                                                                                                                                   |
| `M3-024` | 409 | This person already has the maximum number of spa sessions guests can book themselves on the selected day. Please choose another day, or contact reception if an extra session is really needed. | Người này đã đủ số buổi spa tối đa khách được tự đặt trong ngày đã chọn. Vui lòng chọn ngày khác, hoặc liên hệ lễ tân nếu thật sự cần thêm buổi. | **Mới ở v3.6** (Q31). Khách tự đặt (`bookIncludedSession`, `bookPaidSession`) hoặc đổi lịch sang ngày khác (`rescheduleSession`) khi số buổi `session_status <> Cancelled` của người nhận trong `session_date` đã `>= spa.guest.maxSessionsPerDay` (`SpaBookingEngine.requireGuestDailySessionLimit`, dưới khoá, `Q-DAY-COUNT`; loại chính buổi đang đổi). `maxSessionsPerDay = 0` thì tắt; lễ tân không gặp mã này |
| `M3-025` | 409 | Your room has used all of today’s self-service spa cancellations. You can still reschedule this session, or contact reception for help with cancelling. The count resets at 00:00. | Phòng của bạn đã dùng hết số lần tự huỷ buổi spa trong hôm nay. Bạn vẫn có thể đổi lịch buổi này, hoặc liên hệ lễ tân để được hỗ trợ huỷ. Số lần huỷ được tính lại từ 00:00. | **Mới ở v3.6** (Q31). Khách huỷ (`cancelSession` → `SpaBookingEngine.cancel`, nhánh `GUEST`, sau kiểm tra 24 giờ) khi số dòng `cancelled_by_role = 'GUEST'` có `cancelled_at` trong ngày của phòng đã `>= policy.guestCancelQuota(guest_count)` = `max(spa.guest.minCancelsPerRoomPerDay, spa.guest.maxCancelsPerPersonPerDay × guest_count)` (`Q-GUEST-CANCEL-COUNT`). `maxCancelsPerPersonPerDay = 0` thì tắt; lễ tân / therapist / Admin không gặp mã này |
| `M3-026` | 409 | Couples Massage is for two people: please choose a second guest staying in the same room (not the same person). A room with only one guest cannot book a couples treatment. | Massage đôi dành cho hai người: hãy chọn người thứ hai đang ở cùng phòng (khác người dùng liệu trình). Phòng chỉ có một khách thì không đặt được liệu trình đôi. | **Mới ở v3.8** (Q14). Dịch vụ hạng mục `Couples Therapy`: thiếu người thứ hai, chọn trùng người dùng liệu trình, hoặc phòng chỉ có một người (`SpaSessionServiceImpl.partnerOf`, `ReceptionSpaServiceImpl.partnerOf`, `SpaBookingEngine.requirePairShape`); lối đặt một người (`lockAndValidate`) gặp dịch vụ đôi khi đặt mới. Khách được đưa về trang chọn giờ để chọn người thứ hai. Người thứ hai không ở phòng → `M3-014`; hai therapist trùng nhau → `M3-007` |
| `CSRF`   | 403  | Your session has expired or the request is not valid. Please reload the page.                                                                         | Phiên làm việc đã hết hạn hoặc yêu cầu không hợp lệ. Vui lòng tải lại trang.                                                                                 | `POST` dưới `/spa/*` thiếu / sai tham số `_csrf` — `SpaAccessFilter`. Không có số `M3-`; không dùng được cho nghĩa khác                                                                                                                                                                                                                                                                                                                                                                                                                |

## 11. Quy trình Triển khai

> Module 3 đã có code chạy được ở commit `2bd0764`. Mục này mô tả (a) điều kiện để chạy và ghép vào bản chung, (b) thứ tự dựng lại module theo TDD (dùng khi viết lại một phần, hoặc khi một thành viên khác tiếp quản), (c) danh sách kiểm tra trước khi tạo Merge Request. Quyết định của chủ Module 3: **không sửa code Module 3**; chỗ nào code và tài liệu lệch nhau thì sửa tài liệu (xem §0.2).

### 11.1. Prerequisites

- [ ] ADR-M3-001…010 được Team Lead chuyển sang `Accepted`; ADR-M3-004 có chủ Module 1 đồng ý; ADR-M3-006 có chủ Module 5 xác nhận cách đọc phí (DEP-M3-9 — Module 5 đã đọc `folio_line_item`)
- [ ] DPO sign-off (module đọc dữ liệu sức khoẻ; có ngoại lệ Admin — GAP-M3-16)
- [ ] Database tạo từ `03-Design/Database/resort.sql` bản mới nhất của nhánh làm việc: **47 bảng**, chạy xong không có `THROW` nào trong các mã kiểm tra `51001`, `51002` (18 gói), `51003` (không có booking seed), `51009`–`51012` (kho villa)
- [ ] Hạ tầng Module 1 mà Module 3 còn dùng: `DbContext.getConnection()` (qua `SpaConnectionProvider`), `EncryptionUtil` (chỉ để **đọc** `health_profile.notes_encrypted` định dạng cũ — `SpaCrypto` chuyển bản mã không có tiền tố sang đây), các model dùng chung (`AuditLog`, `HealthProfile`, `FolioLineItem`…), trang Staff Management nhúng màn hình Admin (DEP-M3-12)
- [ ] Module 2 đã có `ItineraryServiceImpl` gọi `SpaSessionService.getStaySessions()` và trang `/itinerary?stay=<id>` nhận thông báo flash (DEP-M3-11)
- [ ] Session attribute (theo Module 1): `user` (`SessionUser` hoặc `AccountResponse`), `accountId`, `role` (tên enum `RoleName` hoặc tên trong DB — `SpaRoles.normalize` chấp nhận cả hai), `guestProfileId` (thiếu thì `SpaAuth` tự tra một lần rồi cache trong session), `csrfToken`. Biểu mẫu gửi token ở tham số **`_csrf`**
- [ ] `web.xml` có các tham số dưới đây (thiếu thì `SpaSchedulingPolicy` dùng mặc định trong code; giá trị không hợp lệ → `IllegalStateException` ngay khi khởi động, do `SpaStartupListener` dựng `SpaComponents` sớm)
- [ ] Biến môi trường / thuộc tính JVM: `GH_DATA_KEY` (Base64 của 32 byte — **bắt buộc đặt ở production**; thiếu thì `SpaCrypto` dùng khoá dev cố định và ghi cảnh báo, ghi chú đã mã hoá bằng khoá dev sẽ đọc được bởi bất kỳ ai có mã nguồn), `AES_SECRET_KEY` (Module 1, đọc hồ sơ cũ), `GH_SPA_DEMO_MODE` / `-Dgh.spa.demoMode` (**để trống hoặc `false` ở production** — bật thì therapist đánh dấu `Completed` / `No-Show` được trước giờ bắt đầu trong cùng ngày)
- [ ] `test/` có JUnit 5.6 (`junit-jupiter-api`, `-engine`, `-params`, `junit-platform-*`, `opentest4j`, `apiguardian` trong `test/lib/`); **không** dùng Mockito — test dùng `FakeSpaDb` viết tay (xem §13.1). Chưa có database `TheGrandHaven_Test` tự động cho Module 3 (§13.2)

```xml
<context-param><param-name>spa.openTime</param-name><param-value>09:00</param-value></context-param>
<context-param><param-name>spa.closeTime</param-name><param-value>22:00</param-value></context-param>
<context-param><param-name>spa.slot.stepMinutes</param-name><param-value>15</param-value></context-param>
<context-param><param-name>spa.minLeadMinutes</param-name><param-value>60</param-value></context-param>
<context-param><param-name>spa.change.minHours</param-name><param-value>24</param-value></context-param>
<context-param><param-name>spa.suggest.days</param-name><param-value>3</param-value></context-param>
<context-param><param-name>spa.lock.timeoutMs</param-name><param-value>5000</param-value></context-param>
<context-param><param-name>spa.notes.maxLength</param-name><param-value>500</param-value></context-param>
<context-param><param-name>spa.cancel.reasonMaxLength</param-name><param-value>200</param-value></context-param>
<context-param><param-name>spa.therapist.breakMinutes</param-name><param-value>15</param-value></context-param>   <!-- Q12 -->
<context-param><param-name>spa.guest.maxSessionsPerDay</param-name><param-value>3</param-value></context-param> <!-- Q31: buổi khách tự đặt / người / ngày; 0 = tắt -->
<context-param><param-name>spa.guest.maxCancelsPerPersonPerDay</param-name><param-value>1</param-value></context-param> <!-- Q31: lần tự huỷ / người / ngày (hạn mức phòng = max(min, giá trị này × số người)); 0 = tắt -->
<context-param><param-name>spa.guest.minCancelsPerRoomPerDay</param-name><param-value>2</param-value></context-param> <!-- Q31: hạn mức tự huỷ tối thiểu của một phòng / ngày -->
<context-param><param-name>spa.devLogin.enabled</param-name><param-value>false</param-value></context-param>   <!-- PHẢI false khi deploy -->
```

> **Hai giá trị mặc định khác nhau.** `web.xml` ở trên (09:00–22:00, lưới 15′) là cấu hình **chạy thật**. Hằng mặc định trong code `SpaSchedulingPolicy.defaults()` (08:00–22:00, lưới 30′) chỉ là giá trị dự phòng khi `web.xml` thiếu tham số và là giá trị mà một số unit test dùng (TC-UNIT-002, TC-UNIT-004). Hai bộ số này không mâu thuẫn: test kiểm tra thuật toán với bộ số của test, không kiểm tra `web.xml`.

**Khoảng trống đã ghi nhận (GAP):**

| ID        | Nội dung                                                                                                                                                                                                                                                   | Ai quyết                       | Trạng thái                                                                                                                                                                                       |
| --------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| GAP-M3-01 | Chưa có bảng chứng chỉ therapist ↔ dịch vụ (L1)                                                                                                                                                                                                     | Chủ `resort.sql` + BA        | Mở                                                                                                                                                                                                |
| GAP-M3-02 | Trạng thái `Cancelled`                                                                                                                                                                                                                                  | —                              | **Đóng** — đã có trong `resort.sql`                                                                                                                                                  |
| GAP-M3-03 | Cách Module 5 dùng cột tổng của `folio` (L9)                                                                                                                                                                                                         | Chủ Module 5                   | Mở (Q3: M3 chỉ ghi dòng phí)                                                                                                                                                                   |
| GAP-M3-04 | SYS-02: đồng bộ lịch, email nhắc 1h, báo No-Show (L10) → v1.1                                                                                                                                                                                        | Team Lead                       | Mở                                                                                                                                                                                                |
| GAP-M3-05 | Screen Flow thiếu màn hình Reception Spa (đặt / huỷ buổi) (L12)                                                                                                                                                                                      | Người phụ trách Screen Flow | Mở                                                                                                                                                                                                |
| GAP-M3-06 | Một booking nhiều villa: hạn mức tính riêng từng villa hay chung (L19)                                                                                                                                                                               | GV / BA                         | Mở                                                                                                                                                                                                |
| GAP-M3-07 | Ca làm bị sửa sau khi đã có phiên đặt — không tự huỷ; lễ tân dùng chức năng huỷ                                                                                                                                                          | BA                              | Mở (đã có cách xử lý tạm)                                                                                                                                                                  |
| GAP-M3-08 | Ghi chú sau buổi của therapist (Figma 36, SRS màn hình 51) — cần cột mới                                                                                                                                                                           | Nhóm                           | Mở                                                                                                                                                                                                |
| GAP-M3-09 | Mã UC cho "Đặt buổi trả phí"                                                                                                                                                                                                                          | —                              | **Đóng** — chủ Module 3 chốt là mở rộng UC11, không cấp mã (2026-10-12)                                                                                                           |
| GAP-M3-10 | Buổi đôi / nhóm trong phòng nhiều chỗ                                                                                                                                                                                                                | —                              | **Đóng ở v3.0** — phòng `Couples Therapy` (Serenity Suite, `capacity = 2`) nhận hai buổi cùng dịch vụ, cùng giờ, cùng villa (ADR-M3-008, Q14). Phòng còn lại vẫn 1 chỗ. **Sửa ở v3.8:** Massage đôi đặt theo cặp; phòng đôi chỉ nhận một cặp đã nối `couple_group_id` (ADR-M3-008, sửa đổi v3.8) |
| GAP-M3-11 | Thời gian dọn phòng trị liệu giữa hai buổi liên tiếp (Module 6 dọn sau `Completed`/`No-Show`)                                                                                                                                                 | Module 3 + Module 6             | Mở                                                                                                                                                                                                |
| GAP-M3-12 | Màn hình xếp ca cho quản lý (hiện ca do `resort.sql` sinh — Q11)                                                                                                                                                                                   | Nhóm                           | Mở                                                                                                                                                                                                |
| GAP-M3-13 | Dịch vụ của gói trong seed (`package_spa_inclusion`)                                                                                                                                                                                                  | —                              | **Đóng ở v3.0** — seed có 18 gói và 40 dòng `package_spa_inclusion` (bản 002 chỉ tạm 2 Aromatherapy); `PackageSpaSeedTest` giữ seed không lệch                             |
| GAP-M3-14 | `booking.guest_count` có thể gồm trẻ em; hạn mức theo người (`PER_GUEST_*`) chưa lọc theo tuổi (L27)                                                                                                                                         | GV / BA                         | **Mới ở v3.0** — Mở                                                                                                                                                                      |
| GAP-M3-15 | Hai khách khác nhau trùng tên (so khớp `PersonNames`) hiện thành hai lựa chọn giống nhau (L26)                                                                                                                                                  | Nhóm                           | **Mới ở v3.0** — **giảm một phần ở v3.6 (Q32)**: không còn gộp hai người trùng tên vào một tài khoản (`RoomPeople`). Còn mở: hai người trùng tên vẫn hiện như hai lựa chọn giống nhau; cách đầy đủ là liên kết người đặt tường minh trên `residence_declaration` (Module 2)                                                                                                                                                                      |
| GAP-M3-16 | Ngoại lệ BR-03 cho Admin (Q22): Admin xem được hồ sơ `PHYSICAL_CONDITION` **đã chia sẻ** và ghi chú của khách qua workspace Therapist theo vai trò (Q29); mỗi lần mở đều ghi `audit_log` nhưng chưa có DPO / GV xác nhận | DPO + GV                        | **Mới ở v3.0** — Mở                                                                                                                                                                      |
| GAP-M3-17 | Cờ `byAdmin` ở màn lễ tân (huỷ, đổi therapist) lấy từ vai trò trong session, **chưa** kiểm lại bằng SQL như các hàm `*ForAdmin` (`requireAdminAccess`) — nhánh này không có kiểm tra thứ hai ở Service                | Nhóm / Module 1                | **Mới ở v3.2** — Mở                                                                                                                                                                      |
| GAP-M3-18 | Khoá tài khoản therapist (Staff Management) chỉ **cảnh báo** buổi sắp tới, không tự huỷ hay giao lại; ca bị sửa cũng không tự xử lý (GAP-M3-07). Lễ tân / Admin dùng huỷ hoặc đổi therapist (Q27)                          | Module 1 + 3                    | **Mới ở v3.2** — Mở                                                                                                                                                                      |
| GAP-M3-19 | `spa_session.cancel_note` (ghi chú riêng của therapist khi huỷ, mã hoá) được **ghi** nhưng chưa có màn hình / truy vấn nào đọc lại cho therapist hoặc Admin                                                                     | Nhóm                           | **Mới ở v3.2** — Mở                                                                                                                                                                      |
| GAP-M3-20 | Buổi Massage đôi đặt trước v3.8 mà SYNC `[S23]` không nối được thành cặp (nhóm không đủ đúng 2 dòng cùng `room_booking`, phòng trị liệu, giờ bắt đầu) giữ `couple_group_id = NULL` và vẫn huỷ / đổi lịch từng người (đổi lịch theo `RoomSharing`) | Nhóm | **Mới ở v3.8** — Mở (chấp nhận; lễ tân xử lý tay nếu gặp) |

### 11.2. Pre-Deployment Checklist

- [ ] Backup: `BACKUP DATABASE TheGrandHaven TO DISK = 'D:\backup\TheGrandHaven_YYYYMMDD.bak'`
- [ ] `resort.sql` chạy lại sạch trên một database trống (TC-INT-012, kiểm tay — §13.2)
- [ ] Q-V1…Q-V6 (§14.1) trả 0 dòng trên dữ liệu seed (Q-V4 và Q-V3 chỉ có ý nghĩa sau khi đã có buổi đặt)
- [ ] `web.xml`: `spa.devLogin.enabled = false`; xoá `DevLoginServlet` và `/spa-dev/*` khỏi bản deploy nếu Module 1 đã cung cấp trang đăng nhập thật (chú thích đầu file ghi "BẮT BUỘC xoá khi merge / deploy"); `SpaStartupListener` ghi cảnh báo mỗi lần khởi động khi cờ còn bật
- [ ] `GH_DATA_KEY` đã đặt, `GH_SPA_DEMO_MODE` không bật
- [ ] **Không** chạy `M3-MIG-001` hay script rollback của bản 001; **không** chạy `M4-MIG-001` (Module 4 đã bỏ — chạy sẽ xoá `Deposit` / `Final Settlement` khỏi CHECK của `payment`). Thay đổi database của Module 3 nằm trong các khối `SYNC` của `resort.sql` (`[S9]`, `[S10]`, `[S14]`, `[S15]`, `[S16]`, `[S19]`, `[S20]`, `[S21]`, `[S22]`, `[S23]` — §5.2.1) và chạy lại được nhiều lần
- [ ] **SYNC `[S22]` đã chạy** trên database có dữ liệu cũ **trước khi** deploy code v3.2 (code đọc / ghi 10 cột mới của `spa_session`); Q-V13 và Q-V14 (§14.1) trả 0 dòng cho buổi tạo sau đó
- [ ] **SYNC `[S23]` đã chạy** trước khi deploy code v3.8 (code ghi / đọc `spa_session.couple_group_id`). Dữ liệu demo: chạy `resort.sql` → `resort_demo_data_2026-11-16.sql` → chạy lại khối `[S23]` để nối các cặp demo; Q-V2b, Q-V2c (§14.1) trả 0 dòng
- [ ] Đã xoá khỏi nhánh làm việc 4 file tự đóng buổi (`SpaAutoCloseListener`, `SpaAutoCloseService`, `SpaAutoCloseServiceImpl`, `SpaAutoCloseListenerTest`) nếu còn — Q26: không có tự đóng; buổi quá giờ phải do người đóng

### 11.3. Implementation Steps (theo thứ tự TDD)

#### Chặng 1 — Constant + lớp thuần (không cần DB)

```
src/java/com/grandhaven/constant/      SpaSessionStatus, SpaBookingMode, SlotEmptyReason, SlotStatus, DayAvailability,
                                       HealthInfoStatus, PaymentMode (dùng chung với M4: ROOM, PAY_AT_USE)
src/java/com/grandhaven/service/impl/  SpaSlotFinder, CreditCalculator, CreditStatus, PackageCredits, PersonNames, RoomPeople,
                                       SpaTimeRules
src/java/com/grandhaven/util/          SpaSchedulingPolicy, SpaDemoConfig, RoomSharing, SpaCouples (v3.8), SpaFormat
src/java/com/grandhaven/spa/support/   RecipientKey, SpaRoles
test/com/grandhaven/...                TC-UNIT-001…010, 023…025, PackageCreditsTest, RoomSharingTest, PersonNamesTest viết TRƯỚC, chạy đỏ, rồi mới code
```

#### Chặng 2 — Model + DAO

```
src/java/com/grandhaven/model/          SpaSession, SpaService, TreatmentRoom, TherapistSchedule, PackageSpaInclusion,
                                        RoomBookingMember, ResidenceDeclaration (chỉ đọc)
src/java/com/grandhaven/dao/            SpaSessionDao, SpaResourceLockDao, TherapistScheduleDao (+ impl/)
src/java/com/grandhaven/spa/support/dao/  HealthProfileDao, RoomBookingDao, SpaServiceDao, TreatmentRoomDao, RetreatPackageDao,
                                          FolioDao, FolioLineItemDao, AuditLogDao, SpaAccountDao (+ Impl) — ADR-M3-010
```

> ⚠️ Viết và review `HealthProfileDaoImpl.findPhysicalForTherapist()` và `SpaResourceLockDaoImpl` **đầu tiên**. Hai file này sai là lộ dữ liệu y tế hoặc trùng lịch.

#### Chặng 3 — Service

`SpaBookingEngine` chứa giao thức khoá (§6, ADR-M3-001). Khung transaction bắt buộc cho mọi method ghi nằm ở **`SpaTransaction.execute(correlationId, work)`**; mọi Service gọi qua khung này, không tự mở `Connection`:

```java
// SpaTransaction.execute — rút gọn từ code đang chạy
Connection conn = null;
try {
    conn = connections.get();                         // SpaConnectionProvider → DbContext.getConnection()
    conn.setAutoCommit(false);
    try (Statement st = conn.createStatement()) {
        st.execute("SET LOCK_TIMEOUT " + policy.lockTimeoutMs());   // số nguyên từ cấu hình, KHÔNG từ request
    }
    T result = work.run(conn);                        // lockAndValidate → insertSession → postCharge → audit
    conn.commit();
    return result;
} catch (BusinessException e) {
    rollbackQuietly(conn);
    throw e;
} catch (SpaCryptoException e) {                      // thiếu GH_DATA_KEY, dữ liệu mã hoá hỏng
    rollbackQuietly(conn);
    LOGGER.log(Level.SEVERE, "M3 crypto failure, correlationId=" + correlationId, e);   // KHÔNG log notes
    throw new BusinessException("M3-017");
} catch (SQLException e) {
    rollbackQuietly(conn);
    throw mapSql(e, correlationId);                   // 1205 / 1222 → M3-007; còn lại → M3-017 (có log correlationId)
} finally {
    // SET LOCK_TIMEOUT -1; setAutoCommit(true); close() — lỗi ở đây chỉ log mức FINE, không che lỗi gốc
}
```

Method **đọc** dùng `SpaTransaction.read(...)` (connection auto-commit). Riêng `getSessionDetail()` / `getSessionDetailForAdmin()` đi bằng `execute` vì phải đọc hồ sơ **và** ghi `audit_log` rồi mới commit (ADR-M3-003).

Thứ tự viết Service: `SpaSessionServiceImpl` (khách) → `ReceptionSpaServiceImpl` (lễ tân) → `TherapistSessionServiceImpl` (therapist + Admin) → `SpaAvailabilityServiceImpl` → `SpaCatalogServiceImpl`; `SpaServiceFactory` nối các thành phần (không dùng DI framework).

#### Chặng 4 — Controller + View

```
src/java/com/grandhaven/controller/spa/   SpaIntroServlet, SpaCatalogServlet, SpaLanguageServlet, SpaStaySelectServlet,
                                          SpaMemberSelectServlet, ScheduleSpaSessionServlet, RescheduleSpaSessionServlet,
                                          CancelSpaSessionServlet, TherapistScheduleServlet, SessionDetailServlet,
                                          MarkSessionStatusServlet, ReceptionSpaServlet
                                          + SpaComponents, SpaServletSupport, SpaMessages, SpaFlash, SpaLocaleFilter, SpaStartupListener
src/java/com/grandhaven/spa/support/      SpaAccessFilter (@WebFilter "/spa/*"), SpaCsrf, SpaAuth, SpaCurrentUser, SpaCrypto,
                                          BusinessException, DevLoginServlet (chỉ dev)
web/views/spa/                            spa-services.jsp, spa-service-detail.jsp, spa-stays.jsp, spa-booking.jsp, spa-time-slot.jsp,
                                          spa-booking-confirmation.jsp, spa-members.jsp, therapist-schedule.jsp, session-detail.jsp,
                                          reception-spa.jsp, error.jsp, dev-login.jsp, includes/, errors/
```

Phân quyền theo URL **không** nằm trong `AuthFilter` của Module 1 mà do `SpaAccessFilter` của Module 3 (ADR-M3-010). JSP chỉ dùng JSTL/EL, mọi dữ liệu người dùng qua `<c:out>`; chuỗi hiển thị lấy từ `spa.properties` (vi) / `spa_en.properties` (en) qua `SpaI18n`. Ô ghi chú trên `spa-booking.jsp` (Figma 21) có chú thích *"Only your assigned therapist can view these notes prior to your session."* Nút **Reschedule** / **Cancel** chỉ hiện khi `session.reschedulable` / `session.cancellable` (còn hơn 24h). `session-detail.jsp` chỉ có hai nút Completed / No-Show (L11); khi `healthStatus = NOT_CONSENTED` hiện "Khách có khai báo nhưng chưa đồng ý chia sẻ — hỏi trực tiếp khách", khi `NONE` hiện "Khách chưa khai báo tình trạng sức khoẻ".

#### Chặng 5 — Verification sau deploy

```bash
curl -i http://localhost:8080/TheGrandHaven/spa/therapist/schedule
# Expected: 302 toi trang dang nhap (/auth/login) khi chua dang nhap
curl -i -X POST http://localhost:8080/TheGrandHaven/spa/schedule/cancel -d "sessionId=1"
# Expected: 302 toi trang dang nhap (chua dang nhap); da dang nhap nhung thieu _csrf → 403 (trang loi ma CSRF)
curl -i http://localhost:8080/TheGrandHaven/spa-dev/login
# Expected: 404 khi spa.devLogin.enabled=false
```

### 11.4. Deployment / Merge Checklist

- [ ] Tất cả test §13 đang có đều xanh (chạy `JUnit 5` từ `test/`); Red Gate §14.3 đã làm và có bằng chứng (ảnh chụp lần chạy đỏ)
- [ ] `grep -n "SELECT \*" src/java/com/grandhaven/spa/support/dao/HealthProfileDaoImpl.java` → chỉ còn dòng chú thích Javadoc "CẤM SELECT *", không có câu SQL nào
- [ ] `grep -rn "INSERT INTO spa_session" src/java` → chỉ `SpaSessionDaoImpl`; `grep -rn "spaSessionDao.insert\|spaSessionDao.cancelScheduled\|spaSessionDao.updateSchedule" src/java` → chỉ `SpaBookingEngine` (bỏ qua các dòng chú thích Javadoc ở hai Servlet đổi lịch / huỷ)
- [ ] `grep -rn "INSERT INTO payment\|PaymentDao" src/java/com/grandhaven/service/impl/Spa* src/java/com/grandhaven/service/impl/ReceptionSpa*` → không có (Q3)
- [ ] `grep -rn "guest_profile_id = b.guest_profile_id\|b.guest_profile_id = hp" src/java/com/grandhaven/spa src/java/com/grandhaven/dao/impl/SpaSessionDaoImpl.java` → không có (cấm join hồ sơ qua người đặt phòng). Phạm vi chỉ gồm file của Module 3: `VillaDaoImpl` (Module 2) có join `guest_profile` qua `booking` vì mục đích khác
- [ ] `grep -rn "getParameter(\"price\|getParameter(\"amount\|getParameter(\"roomBookingId\")" src/java/com/grandhaven/controller/spa/ScheduleSpaSessionServlet.java` → không có (khách gửi `stay`, được Service kiểm tra lại, không phải `roomBookingId`)
- [ ] `grep -rn "System.out.println" src/java/com/grandhaven/service/impl/Spa* src/java/com/grandhaven/controller/spa` → không có
- [ ] `spa.devLogin.enabled = false` trong `web.xml`; `GH_SPA_DEMO_MODE` không bật; `GH_DATA_KEY` đã đặt
- [ ] DTO lễ tân / therapist không có trường ngoài §8.3 (TC-UNIT-019)
- [ ] Thử 1 buổi trả phí `ROOM` và 1 buổi `PAY_AT_USE` → mỗi buổi có đúng 1 `folio_line_item` `Extra Spa Session`, `source_module = 'M3'`, không có `payment` mới; huỷ 1 buổi trả phí → có dòng âm
- [ ] Log không có `notes`, `condition_name`, lý do huỷ (§14.2)
- [ ] Commit theo Conventional Commits, tạo Merge Request — **không** push `main`

---

## 12. Rollback & Incident Runbook

### 12.1. Điều kiện kích hoạt Rollback

| Điều kiện                                                                                                                                  | Ngưỡng                    | Người quyết định           |
| --------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------- | ------------------------------- |
| Phát hiện hai phiên chồng lấn trên cùng therapist, hoặc cùng phòng trị liệu vượt số chỗ (Q-V1 / Q-V2 > 0)                     | Bất kỳ                    | Module 3 Owner + Team Lead      |
| Therapist thấy dữ liệu không phải `PHYSICAL_CONDITION`, hoặc hồ sơ của người không phải người nhận buổi của mình         | Bất kỳ                    | Team Lead + DPO                 |
| Phiên trả phí thiếu / thừa dòng phí (Q-V4 > 0)                                                                                         | Bất kỳ                    | Module 3 Owner + Module 5 Owner |
| Phòng dùng quá hạn mức buổi trong gói (Q-V3 > 0)                                                                                       | Bất kỳ                    | Module 3 Owner                  |
| Lỗi `M3-017`                                                                                                                               | > 5% request trong 10 phút | Module 3 Owner                  |
| `M3-007` tăng đột biến khi tải thấp (dấu hiệu khoá sai)                                                                            | > 20% request đặt lịch   | Module 3 Owner                  |
| Ghi chú `notes` không đọc được hàng loạt (`SpaCryptoException` → `M3-017`) — dấu hiệu `GH_DATA_KEY` bị đổi hoặc mất | Bất kỳ                    | Module 3 Owner + Module 1 Owner |
| `GH_SPA_DEMO_MODE` hoặc `spa.devLogin.enabled` bật trên môi trường thật                                                            | Bất kỳ                    | Team Lead                       |

### 12.2. Rollback Procedure

Module 3 **không** có migration riêng (Q2): thay đổi database nằm trong các khối `SYNC` của `resort.sql` và là cấu trúc gốc của schema chung, nên rollback chỉ là gỡ code:

```bash
# Buoc 1 — go module: khoi phuc WAR ban truoc tu D:\deploy\archive\ va restart Tomcat
# Buoc 2 — du lieu: KHONG xoa spa_session / folio_line_item da ghi (chung tu). Buoi can huy → dung chuc nang le tan huy
#          sau khi khoi phuc, hoac nho Module 5 ghi dong bu tru.
# Buoc 3 — moi truong dev / test: tao lai database bang resort.sql
# Buoc 4 — smoke test
curl -i http://localhost:8080/TheGrandHaven/spa/schedule      # 302 → trang dang nhap
curl -i http://localhost:8080/TheGrandHaven/spa-dev/login     # 404 (cong dev dong)
```

> Bản 001 có script rollback `M3-MIG-001` xoá các cột `charge_amount`, `payment_mode`, `recipient_guest_profile_id`…; từ bản 002 **bỏ** script đó vì các cột này nay là cấu trúc gốc của `resort.sql` — chạy sẽ phá schema chung. Cũng không có script gỡ `recipient_declaration_id`, `spa_villa_guest_allowance` hay các cột credit của `package_spa_inclusion`: chúng là cấu trúc gốc của `resort.sql`, và buổi đã đặt cho khách chỉ có tên (`recipient_declaration_id`) không còn chỗ lưu người nhận nếu gỡ cột. Các cột này hiện chỉ có code Module 3 đọc.

**Sự cố lộ dữ liệu sức khoẻ (BR-03):**

1. Chặn ngay đường vào: thêm rule chặn `/spa/therapist` vào `SpaAccessFilter` và redeploy (hoặc gỡ WAR). Nếu nghi ngờ ở màn Admin: gỡ iframe `embed=admin` khỏi trang Staff Management chỉ ẩn đường vào từ giao diện — từ v3.2 Admin vào theo vai trò (Q29) và gọi được URL trực tiếp, nên phải chặn bằng rule ở `SpaAccessFilter` (bỏ `MANAGER` khỏi `/spa/therapist`).
2. Truy `audit_log` có `entity_affected = 'health_profile'` (therapist) hoặc `entity_affected = 'spa_session#<id>'` với `details` chứa `AdminSpaSessionAccessed` (Admin), trong khoảng thời gian nghi vấn để biết ai đã xem gì (Q-V8, §14.1).
3. Báo DPO trong 30 phút.

**Sự cố khoá mã hoá (`GH_DATA_KEY`):** Không đổi giá trị biến này khi database đã có `spa_session.notes` hoặc hồ sơ dạng `v1:`; đổi khoá làm mọi bản mã cũ không giải mã được (khách và therapist thấy `M3-017` khi mở buổi). Nếu lỡ đổi, khôi phục khoá cũ rồi restart Tomcat; không có cách khôi phục nếu mất khoá.

### 12.3. Notification Protocol

| Thời điểm         | Người nhận                                    | Kênh           | Nội dung                                                    |
| -------------------- | ------------------------------------------------ | --------------- | ------------------------------------------------------------ |
| Ngay khi phát hiện | Nhóm G4                                         | Nhóm chat lớp | "[M3] sự cố: <mô tả>, đã/đang rollback"               |
| Trong 30 phút       | DPO (giảng viên / người được chỉ định) | Email           | Bắt buộc nếu dữ liệu sức khoẻ bị lộ — NĐ 356/2025 |
| Trong 72 giờ        | Cơ quan quản lý (giả định trong đồ án)  | Email           | Chỉ khi có vi phạm dữ liệu cá nhân thật              |

### 12.4. Post-Incident Review

Hoàn thành trong **48 giờ**: Timeline · Root Cause (5 Whys) · Impact (số phiên / số khách bị ảnh hưởng, có lộ dữ liệu sức khoẻ không) · Remediation · Prevention (thêm test nào để không tái diễn).

---

## 13. Kịch bản Kiểm thử Chi tiết

> **Test Data Classification:** `SYNTHETIC` cho mọi kịch bản. Không dùng dữ liệu khách thật. Gherkin, fixture và bước Red Gate nằm trong `GRANDHAVEN-M3-TDD-003_Test-Specification.md`. Bảng dưới là danh mục để truy vết.
>
> **Cập nhật v3.8 (2026-11-16):** Q14 sửa (Massage đôi đặt theo cặp): `SpaSlotFinderCoupleRoomTest` viết lại 3 → 5 `@Test` (bỏ `secondPartnerSharesTheRoom`, `offsetSlotNotShared`, `otherVillaCannotJoin`; thay bằng 5 test chế độ cặp — TC-UNIT-028); file mới `SpaCoupleBookingTest` (12 `@Test`, TC-UNIT-059); `FakeSpaDb` thêm `setCoupleGroup`, `findCouplePartnerId`, `findRoomOverlapSessionIds`, chép `couple_group_id` và đếm lượt tự huỷ theo cặp → **211 `@Test` / 32 file** (199 theo cách đếm v3.3, trừ 2 test `SpaBookedByTest` không có thật — TDD-003 v3.7 — cộng 14). Bộ test chạy **211 / 211 xanh** ngày 2026-11-15 bằng trình chạy JUnit tự viết (bản sao tạm của code); **chưa** chạy "Clean and Build" + "Test Project" của NetBeans, `[S23]` chưa chạy trên SQL Server thật, các JSP đã sửa chưa thử trên Tomcat. `@DisplayName` và Javadoc của `SpaCoupleBookingTest` mang mã TC-UNIT-059 (bản đầu ghi nhầm `TC-UNIT-041`, đã sửa nhãn ngày 2026-11-16, không đổi logic).
>
> **Cập nhật v3.6 (2026-11-10):** Q31 thêm file mới `SpaGuestLimitsTest` (10 `@Test`, TC-UNIT-057) và mở rộng `FakeSpaDb` (đếm buổi theo người nhận / ngày, đếm lượt huỷ của khách, số khách của phòng) → **193 `@Test` / 30 file** theo cách đếm của v3.3; thêm file `RoomPeopleTest` (6 `@Test`, TC-UNIT-058, Q32) → **199 `@Test` / 31 file**. 16 / 16 test mới (10 + 6) chạy xanh ngày 2026-11-10 bằng trình chạy tự viết; toàn bộ bộ test còn lại có 9 test lỗi sẵn có (không liên quan Q31, không do thay đổi này); **chưa** chạy "Clean and Build" + "Test Project" của NetBeans, `spa-time-slot.jsp` và `itinerary.jsp` chưa được thử trên Tomcat sau khi sửa. `GRANDHAVEN-M3-TDD-003` **chưa** được cập nhật theo Q31.
>
> **Cập nhật v3.4 (2026-11-08):** Q30 thêm 6 `@Test`: `TherapistSessionServiceImplTest` +2 (`completeNeedsMoreThanHalf`, `demoBypassesHalfRule`; `dailySchedule` thêm khẳng định `canComplete`) và file mới `SpaDemoConfigTest` (4 test) → **183 `@Test` / 29 file** theo cách đếm của v3.3. Ba test cũ của `SpaSessionCloseTest` (`therapistCloseRecordsOutcome`, `correctPaidToCancelled`, `correctToCancelledNeedsOpenFolio`) được dời giờ therapist đóng `Completed` sang sau mốc 50%. 47 / 47 test của 5 file `TherapistSessionServiceImplTest`, `SpaSessionCloseTest`, `SpaCancelReassignTest`, `ReceptionSpaServiceImplTest`, `SpaDemoConfigTest` chạy xanh ngày 2026-11-08 bằng trình chạy tự viết; **chưa** chạy toàn bộ bộ test và "Clean and Build" + "Test Project" của NetBeans, JSP `session-detail.jsp` chưa được biên dịch hay thử trên Tomcat sau khi sửa.
> **Cập nhật v3.3 (2026-11-07):** `SpaBookedByTest` 7 → 11 test (+4, TC-UNIT-040) → 173; ngoài ra `SpaCatalogServletTest` có thêm 4 test khoá danh mục theo đăng nhập / check-in (chưa gắn mã TC) → **177 `@Test` / 28 file** ở thư mục làm việc ngày 2026-11-07. **Hiện trạng ở thư mục làm việc ngày 2026-11-03 (v3.2):** có **169 `@Test` trong 28 file** của Module 3, đều là unit test. Lịch sử: v3.0 (commit `2bd0764`) 132 test / 23 file; v3.1 thêm TC-UNIT-040 (9 test, 2 file mới) → 141 / 25; v3.2 thêm TC-UNIT-041…055 (26 test trong 3 file mới `SpaSessionCloseTest`, `SpaCancelReassignTest`, `SpaReceptionIncludedTest`) và 2 test nhánh Admin được thêm vào `TherapistSessionServiceImplTest` (không gắn mã TC trong `@DisplayName`, gom thành TC-UNIT-056) → **169 / 28**. Thành phần: TC-UNIT-001…025 (50 test mang mã TC), 2 test không gắn mã của `SpaSlotFinderTest` (TC-UNIT-004, 006), 80 test của TC-UNIT-026…039, 9 của TC-UNIT-040, 26 của TC-UNIT-041…055, 2 của TC-UNIT-056 (§13.1). **Chưa có** test integration (`*IT.java`, database `TheGrandHaven_Test`, `m3_fixture.sql`) và test E2E tự động: TC-INT-001…020 và TC-E2E-001…015 là kịch bản **chưa tự động hoá**, kiểm thử tay theo TDD-003 §4 và các câu SQL ở §14.1. Các test v3.2 dùng `FakeSpaDb` (không chạm SQL Server thật), nên các câu `UPDATE` / ràng buộc `[S22]` mới chỉ được kiểm tay (TC-INT-016…019) — **chưa chạy**. Đây là khoảng trống đã biết, không phải thiếu sót ngầm.

### 13.1. Unit Tests (JUnit 5.6, hand-written fake, không cần DB, không dùng Mockito)

Test dùng lớp `FakeSpaDb` (`test/com/grandhaven/service/impl/FakeSpaDb.java`) — một cơ sở dữ liệu giả trong bộ nhớ implement các interface DAO bằng `java.lang.reflect.Proxy` và ghi mọi lời gọi vào `calls` để kiểm tra **thứ tự khoá** (ADR-M3-001) và việc **có / không gọi** một DAO. Mỗi test dựng `FakeSpaDb.fixture()` mới (Props Isolation). Lưu ý: `indexOfCall(prefix)` trả −1 khi không có lời gọi nào, nên các assert dạng `indexOfCall(A) < indexOfCall(B)` chỉ bắt được việc **đảo thứ tự** khoá, không bắt được việc **bỏ hẳn** một lời gọi khoá — việc đó phải do TC-INT (chạy tay) và rà `grep` ở §11.4 bắt. `Clock` được inject (`FakeSpaDb.clockAt(...)`, `clockBase()` = 20/10/2026 08:00 giờ VN). Fixture trong code là FX-001…FX-007 (TDD-003 §3).

| ID          | Đối tượng                                                                                                                        | Kiểm tra                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Truy vết              | Lớp test (số `@Test`)                                                                           |
| ----------- | ------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------- | --------------------------------------------------------------------------------------------------- |
| TC-UNIT-001 | `SpaSlotFinder.overlaps()`                                                                                                         | BVA biên `[s, e)`: kết thúc 11:00 không chặn bắt đầu 11:00; lệch 1 phút là chồng lấn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | BR-01, Data BR #6      | `SpaSlotFinderTest` (1)                                                                           |
| TC-UNIT-002 | `SpaSlotFinder.find()`                                                                                                             | Lưới theo chính sách của test (`SpaSchedulingPolicy.defaults()`: 08:00–22:00, bước 30′): slot kết thúc đúng 22:00 được nhận, vượt 22:00 bị loại; ba ca gối nhau cho lưới liên tục; không sinh slot ngoài giờ mở cửa dù ca dài hơn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         | UC12, Q11              | `SpaSlotFinderTest` (4)                                                                           |
| TC-UNIT-003 | `SpaSlotFinder.find()`                                                                                                             | Phiên đang chiếm chỗ của therapist / phòng chỉ chặn slot chồng lấn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | BR-01                  | `SpaSlotFinderTest` (1)                                                                           |
| TC-UNIT-004 | `SpaSlotFinder.find()`                                                                                                             | Buổi phải nằm trọn trong một ca (fixture FX-004: ca gối nhau 30′): 90′ lúc 12:00 và 16:30 bị loại. Cùng TC: Q12 — therapist nghỉ 15′ giữa hai buổi liền nhau (test `therapistBreakBetweenSessions`, không gắn mã TC trong `@DisplayName`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | Q11, I12, Q12          | `SpaSlotFinderTest` (1 + 1 test không gắn mã)                                                  |
| TC-UNIT-005 | `SpaSlotFinder.find()`                                                                                                             | `emptyReason` = `NO_THERAPIST` / `NO_ROOM` / `NO_PAIR`; bỏ slot người nhận đã có phiên; bỏ slot trước `now + lead`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | EF12-1..3, I5, M3-010  | `SpaSlotFinderTest` (2)                                                                           |
| TC-UNIT-006 | `SpaSlotFinder.find()`                                                                                                             | Thứ tự chọn therapist (ưu tiên → ít phiên → xoay vòng theo khung khi hoà). Cùng TC: 4 therapist cùng ca được gợi ý luân phiên đều nhau (test `evenSpreadAcrossShift`, không gắn mã)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | ADR-M3-002             | `SpaSlotFinderTest` (1 + 1 test không gắn mã)                                                  |
| TC-UNIT-007 | `SpaAvailabilityServiceImpl.suggestNextDates()`                                                                                    | Tối đa `suggestDays` (3), bỏ ngày không có ca, không vượt kỳ lưu trú                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | AF11-1                 | `SpaAvailabilityServiceImplTest` (1)                                                              |
| TC-UNIT-008 | `SpaSessionStatus`                                                                                                                 | Bảng chuyển tiếp: đúng 4 cặp hợp lệ trên 16: `Scheduled → Scheduled / Completed / No-Show / Cancelled`; từ `Completed`, `No-Show`, `Cancelled` không đi đâu nữa (§6.8); `fromDbValue("No-Show")`; `fromDbValue("Pending Payment")` bị từ chối (Q4); chỉ `SCHEDULED` chiếm chỗ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | §6.8                  | `SpaSessionStatusTest` (2)                                                                        |
| TC-UNIT-009 | `SpaSchedulingPolicy`                                                                                                              | Mặc định khi thiếu tham số (gồm `therapistBreakMinutes = 15`); giá trị sai → `IllegalStateException` có tên tham số; `canChange()` BVA: còn 24h01m → true, đúng 24h00m → false, 23h59m → false                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | §11.1, Q10            | `SpaSchedulingPolicyTest` (3)                                                                     |
| TC-UNIT-010 | `CreditCalculator`                                                                                                                 | Bảng quyết định `remainingTotal` / `remainingForService` / `includedBookable` / `paidAllowed = !includedBookable` (Q6): dịch vụ không thuộc gói → `paidAllowed = true`; hết quota dịch vụ nhưng phòng còn buổi → `includedBookable = false`, `paidAllowed = true`; còn quota và phòng còn buổi → `paidAllowed = false`; phòng hết buổi → `paidAllowed = true`. No-Show vẫn tính vào số đã dùng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | D3, L5, L6, Q6         | `CreditCalculatorTest` (1)                                                                        |
| TC-UNIT-011 | `SpaSessionServiceImpl.rescheduleSession()`                                                                                        | Đúng 24h → `M3-008`; 24h01m được; giữ `charge_amount`, không chạm dòng phí; lệch lưới / trước lead time → `M3-010`; người ngoài phòng → `M3-003`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | AF11-2, Q10            | `SpaSessionServiceImplTest` (2)                                                                   |
| TC-UNIT-012 | `SpaSessionServiceImpl.bookIncludedSession()`                                                                                      | Đếm lại **sau khi khoá** ra hết buổi trong gói → `M3-005`, rollback, không `insert`; biến thể: dịch vụ hết quota nhưng phòng còn buổi → `M3-006`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | EF11-2, D3             | `SpaSessionServiceImplTest` (2)                                                                   |
| TC-UNIT-013 | `SpaSessionServiceImpl.bookIncludedSession()`                                                                                      | `notes` mã hoá trước khi tới DAO; rỗng → `NULL`; 500 ký tự được, 501 → `M3-001`; log không lộ nội dung                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | Data BR #5             | `SpaSessionServiceImplTest` (1)                                                                   |
| TC-UNIT-014 | `SpaSessionServiceImpl.bookPaidSession()`                                                                                          | Giá từ DB; dịch vụ còn đặt được trong gói → `M3-018`; dịch vụ không thuộc gói / hết quota đặt được; không có folio → `M3-011` + rollback; `PAY_AT_USE` cũng ghi đúng 1 dòng phí; dịch vụ ngừng bán → `M3-006`; Service không có dependency nào về `payment`; request không có trường giá                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | ADR-M3-006, D4, Q3, Q6 | `SpaSessionServiceImplTest` (3)                                                                   |
| TC-UNIT-015 | `SpaSessionServiceImpl.cancelSession()`                                                                                            | Buổi trong gói → không gọi `FolioLineItemDao`; buổi trả phí → `insertCharge` với `amount = −charge_amount`; đúng 24h → `M3-008`; không có folio → `M3-011`; người ngoài phòng → `M3-003`; CAS 0 dòng → `M3-009`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         | AF11-2, L21, Q10       | `SpaSessionServiceImplTest` (2)                                                                   |
| TC-UNIT-016 | `ReceptionSpaServiceImpl.cancelSession()`                                                                                          | Lý do trống / 201 ký tự → `M3-001` không mở transaction; 200 ký tự được; không áp 24h: còn 2 giờ / 1 phút vẫn huỷ; đúng giờ bắt đầu → `M3-009`; buổi trả phí → dòng âm; audit có `cancelledBy = RECEPTIONIST`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | L21                    | `ReceptionSpaServiceImplTest` (2)                                                                 |
| TC-UNIT-017 | `TherapistSessionServiceImpl.markSessionStatus()`                                                                                  | Chưa tới giờ / CAS 0 dòng → `M3-009`; `COMPLETED` có `completedAt`, `NO_SHOW` không; `SCHEDULED` / `CANCELLED` → `M3-001`; phiên của người khác → `M3-003`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | UC14                   | `TherapistSessionServiceImplTest` (2)                                                             |
| TC-UNIT-018 | `TherapistSessionServiceImpl.getSessionDetail()`                                                                                   | Không phải phiên của mình → `M3-003`, `HealthProfileDao` không bị gọi, không audit; `healthStatus` = `PROVIDED` / `NOT_CONSENTED` / `NONE`; audit `READ` ghi trên cùng `Connection` với lần đọc, không chứa tên bệnh; `notes` được giải mã; lỗi giải mã hoặc lỗi ghi audit → `M3-017` + rollback                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | BR-03, EF13-1, L24     | `TherapistSessionServiceImplTest` (3)                                                             |
| TC-UNIT-019 | `ReceptionSpaServiceImpl` + DTO                                                                                                    | Người nhận không thuộc phòng → `M3-014` trước khi mở transaction; trang phòng: `includedAvailable` theo dịch vụ (Q6), folio, phòng chưa check-in → `M3-002`; đặt `PAY_AT_USE` ghi 1 dòng phí 85.00; dịch vụ còn trong gói → `M3-018`; DTO lễ tân / therapist không có trường sức khoẻ; request không có giá / notes                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | BR-03, ADR-M3-007, Q6  | `ReceptionSpaServiceImplTest` (4)                                                                 |
| TC-UNIT-020 | `SpaSessionServiceImpl.findSlots()`                                                                                                | Chưa check-in / ngoài kỳ → `M3-002`; không thuộc gói → `M3-006`; PAID cho dịch vụ còn trong gói → `M3-018`. Đổi lịch: `excludeSessionId` của phòng khác → `M3-003`; còn ≤ 24h → `M3-008`; khi hợp lệ bỏ qua kiểm tra quota và loại chính buổi đó khỏi chồng lấn                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | L22                    | `SpaSessionServiceImplTest` (2)                                                                   |
| TC-UNIT-021 | `SpaTransaction.execute()`                                                                                                         | `SQLException` 1205 / 1222 → `M3-007`; mã khác → `M3-017`; luôn rollback, trả `LOCK_TIMEOUT -1`, đóng connection                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | ADR-M3-001             | `SpaTransactionTest` (1)                                                                          |
| TC-UNIT-022 | `SpaSessionServiceImpl.getSessionForOwner()`                                                                                       | Trang xác nhận chỉ cho người trong phòng; buổi `Cancelled` vẫn xem được                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | UC11 xác nhận        | `SpaSessionServiceImplTest` (1)                                                                   |
| TC-UNIT-023 | `SpaSlotFinder.find()` (Q13)                                                                                                       | Số chỗ = min(therapist rảnh, phòng trống) → `AVAILABLE` / `LAST_ONE` / `FULL`; người nhận bận → `YOUR_BOOKING`; khung ngoài ca / trước giờ đặt sớm nhất không hiện; ngày kín lịch giữ lý do rỗng cũ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | Q13, ADR-M3-002        | `SpaSlotFinderTest` (3)                                                                           |
| TC-UNIT-024 | `SpaAvailabilityServiceImpl.summarizeDays()`, `DayAvailability.of()`                                                             | Ngoài kỳ lưu trú / không có ca → `NONE`; ngưỡng 25% giữa `FEW` và `MANY`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Q13                    | `SpaAvailabilityServiceImplTest` (2)                                                              |
| TC-UNIT-025 | `SlotSearchResponse.get*Items()`                                                                                                   | Khung không chọn được liền nhau cùng trạng thái gộp thành dải; đứt quãng hoặc khác trạng thái thì tách; nhóm Sáng / Chiều / Tối theo ca (13:00, 17:00); khung chọn được không tạo bằng `unavailable()`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | Q13                    | `SlotSearchResponseTest` (3)                                                                      |
| TC-UNIT-026 | `PackageCredits`                                                                                                                   | Hạn mức theo phạm vi dòng gói: `PER_STAY` cố định cho cả phòng; `PER_GUEST_STAY` nhân số khách, không nhân đêm; `PER_GUEST_NIGHT` nhân khách × đêm, tối đa số khách gói bao phủ (`covered_guests` mặc định 2, Presidential 4); `choice_group` — hai dịch vụ thay thế dùng chung một hạn mức, dòng khác nhóm cộng dồn; `max_guests` (để trống = không giới hạn); số khách / đêm < 1 tính là 1; gói không có dòng spa dùng lại `included_spa_sessions`; dòng kiểu cũ mặc định `PER_STAY`                                                                                                                                                                                                                                                                                                                                                                                    | ADR-M3-009, Q15, D3    | `PackageCreditsTest` (13)                                                                         |
| TC-UNIT-027 | Seed `package_spa_inclusion`                                                                                                       | Đọc `resort.sql` và kiểm tra mọi nhóm lựa chọn chỉ gồm dịch vụ cùng thời lượng (không cần DB, đọc file)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | ADR-M3-009, GAP-M3-13  | `PackageSpaSeedTest` (1)                                                                          |
| TC-UNIT-028 | `RoomSharing`, `SpaSlotFinder` (phòng đôi)                                                                                    | Phòng trống luôn nhận; phòng 1 chỗ đã có buổi chồng lấn không nhận thêm (I4); phòng đôi nhận người thứ hai của **cùng villa, cùng dịch vụ, cùng giờ**; không ghép villa khác, không nhận buổi lệch giờ / khác dịch vụ; đủ 2 buổi thì hết chỗ; không biết `room_booking` (0) thì không vào chung phòng. Slot finder *(v3.8, chế độ cặp — thay ba kịch bản ghép người thứ hai của bản cũ)*: khung của cặp mang **hai** therapist khác nhau, một phòng đôi = một cặp; chỉ một therapist → `NO_THERAPIST`; phòng đôi đã có buổi (kể cả cùng villa) → hết chỗ; người thứ hai bận → `YOUR_BOOKING`; không có phòng `capacity ≥ 2` → `NO_ROOM`                                                                                                                                                                                                                                                                                                                                                                                                                          | ADR-M3-008, Q14, I4    | `RoomSharingTest` (7), `SpaSlotFinderCoupleRoomTest` (5, viết lại ở v3.8)                                        |
| TC-UNIT-029 | `SpaSessionServiceImpl.bookIncludedSession()` — đường chính và biên                                                         | Đặt buổi trong gói thành công: khoá đúng thứ tự (ADR-M3-001), chọn phòng id nhỏ nhất, không ghi dòng phí; **ngày check-out không đặt được** (`M3-002`), ngày trước đó vẫn đặt được (Q16); Q12 dưới khoá: cùng therapist bắt đầu ngay khi buổi trước kết thúc → `M3-007`, nghỉ đủ (ô lưới kế tiếp) → được                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | ADR-M3-001, Q12, Q16   | `SpaSessionServiceImplTest` (3)                                                                   |
| TC-UNIT-030 | `SpaSessionServiceImpl` — nhiều phòng đang lưu trú                                                                           | Nhiều phòng mà chưa chọn → mọi bước ném `M3-019`, một phòng thì tự lấy; trang đặt lịch, hạn mức và lịch sắp tới tính riêng từng phòng; `stay` không phải của khách hoặc không tồn tại → `M3-002` (chống IDOR); màn chọn phòng liệt kê đủ phòng kèm gói và số buổi còn lại; lịch trình theo gói chỉ có buổi của phòng đó (kể cả đã xong, không có đã huỷ); đổi lịch lấy phòng từ chính buổi                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | Q17, M3-019            | `SpaSessionServiceImplTest` (7)                                                                   |
| TC-UNIT-031 | `SpaSessionServiceImpl` — đặt hộ trong phòng                                                                                  | Thành viên đặt cho người khác trong phòng: người nhận là người đó, người thao tác vẫn là người đặt; người nhận ngoài phòng (kể cả thành viên phòng khác) → `M3-014`, không tìm slot, không ghi; quỹ buổi dùng chung cả phòng; trùng giờ tính theo **người nhận**; thành viên cùng phòng đổi / huỷ / xem được buổi của nhau, người ngoài → `M3-003`; trang đặt lịch liệt kê lịch cả phòng kèm tên người dùng liệu trình; danh sách người dùng liệu trình: mình đứng đầu rồi tới người đặt, cờ thiếu hồ sơ chỉ đếm hồ sơ đã chia sẻ                                                                                                                                                                                                                                                                                                    | Q18, Q19, ADR-M3-007   | `SpaSessionServiceImplTest` (7)                                                                   |
| TC-UNIT-032 | `SpaSessionServiceImpl` — khách chỉ có bản khai lưu trú                                                                     | Danh sách gồm cả khách chỉ có tên (cờ không tài khoản, luôn thiếu hồ sơ sức khoẻ, trùng tên tài khoản bị bỏ); đặt cho khách không tài khoản: người nhận ghi bằng `recipient_declaration_id`, người thao tác vẫn là tài khoản, quỹ gói vẫn dùng chung; id lạ / của phòng khác → `M3-014`; trùng giờ tính riêng từng khách; thành viên đổi / huỷ được buổi của khách không tài khoản; phòng chỉ có người đặt nhưng đã khai thêm khách vẫn là phòng nhiều người; người đặt không có trong bản khai không là người dùng liệu trình                                                                                                                                                                                                                                                                                                                       | Q19, ADR-M3-007, L26   | `SpaSessionServiceImplTest` (7)                                                                   |
| TC-UNIT-033 | `ReceptionSpaServiceImpl` — người nhận và tìm phòng                                                                         | Người nhận = người đang ở phòng (kể cả khách không tài khoản, giống phía khách); đặt trả phí cho khách đó; người phòng khác → `M3-014`; từ khoá tìm phòng > 100 ký tự → `M3-001`; tìm theo số villa                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | UC15, Q19, Q21         | `ReceptionSpaServiceImplTest` (2)                                                                 |
| TC-UNIT-034 | `TherapistSessionServiceImpl` — lịch ngày, mọi ngày, chế độ demo                                                           | Lịch trong ngày: nút "Khách không đến" bật từ giờ bắt đầu, nút "Hoàn thành" (`canComplete`) chỉ bật khi quá 50% thời lượng (Q30); chi tiết buổi mở được **trước** ngày diễn ra, therapist thấy ngay hồ sơ đã đồng ý (Q20); chế độ demo (`SpaDemoConfig`): hoàn tất sớm trong cùng ngày, giữ quyền therapist, không mở phiên ngày mai                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | UC13, UC14, Q20, Q23   | `TherapistSessionServiceImplTest` (3)                                                             |
| TC-UNIT-035 | `SpaAccessFilter`                                                                                                                  | L20, Q29: `/spa/therapist` → `THERAPIST`, `MANAGER`; `/spa/reception` → `RECEPTIONIST`, `MANAGER`; còn lại `GUEST`, `MANAGER` (cụ thể trước); role thường vẫn bị hạn chế; role session cũ (tên DB) và mới (tên enum) đều nhận; chỉ đúng `/spa` công khai                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | L20, Q29, ADR-M3-010   | `SpaAccessFilterTest` (3)                                                                         |
| TC-UNIT-036 | `SpaCrypto`                                                                                                                        | `v1:` khứ hồi đúng; bản mã Module 1 (không tiền tố) vẫn giải mã được; rỗng / null / dữ liệu giả / `v1:` hỏng → `SpaCryptoException`, không trả bản rõ sai; `encrypt` từ chối chuỗi rỗng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | ADR-M3-005, ADR-M3-010 | `SpaCryptoTest` (4)                                                                               |
| TC-UNIT-037 | `SpaI18n`, `SpaLanguageServlet`                                                                                                  | Hai file `spa.properties` / `spa_en.properties` cùng bộ khoá, mọi mẫu `MessageFormat` hợp lệ; ngoài request → tiếng Việt, đặt `en` → nhãn, ngày, thời lượng ra tiếng Anh; mô tả liệu trình thiếu bản tiếng Anh → bản tiếng Việt; chỉ nhận `vi` / `en`; `back` chỉ nhận đường dẫn Module 3, chặn site khác, `//host`, xuống dòng, rỗng (open redirect)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | ADR-M3-010             | `SpaI18nTest` (4), `SpaLanguageServletTest` (2)                                                 |
| TC-UNIT-038 | `SpaCatalogServlet`, `SpaStaySelectServlet`, `SpaMemberSelectServlet` (hàm hỗ trợ)                                          | Chỉ liệu trình còn đặt được trong gói được đánh dấu; hết kỳ hoặc chưa check-in → tập rỗng; đích sau khi chọn phòng là danh sách cố định (lạ → về trang đặt lịch), ký tự nối `?` / `&`; `M3-019` và `M3-014` có lời nhắn VI/EN riêng và HTTP 409; người dùng liệu trình phải thuộc phòng, chưa chọn → mặc định chính khách                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | Q6, Q17, Q18           | `SpaCatalogServletTest` (3), `SpaStaySelectServletTest` (3), `SpaMemberSelectServletTest` (3) |
| TC-UNIT-039 | `PersonNames`, `ActiveStay`                                                                                                      | Chuẩn hoá tên: bỏ danh xưng đầu / cuối, bỏ dấu, không phân biệt hoa thường và thứ tự từ; tên khác nhau → khoá khác; tên rỗng hoặc chỉ danh xưng → chuỗi rỗng. `lastSpaDay()`: 28/10–03/11 (6 đêm) → 02/11; 1 đêm → chính ngày check-in; dữ liệu lỗi không lùi trước check-in                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | L26, Q16               | `PersonNamesTest` (2), `ActiveStayTest` (3)                                                     |
| TC-UNIT-040 | `SpaSessionServiceImpl`, `ReceptionSpaServiceImpl`, `SpaBookedBy`, `ScheduleSpaSessionServlet` — người đặt lịch (v3.1; v3.7) | Không chọn → chính khách, lưu tài khoản bấm đặt; khách chỉ có tên làm người đặt → lưu `declaration_id`, nhãn "… (qua tài khoản …)" (chỉ qua yêu cầu tự tạo — giao diện không còn gửi); người không thuộc phòng đang chọn — kể cả người ở phòng / gói khác của cùng tài khoản (v3.7) — → `M3-020`, không ghi, không mở transaction (cả buổi trả phí); người đặt phòng không ở lại → không gắn người nào, không tự chọn mình được; lễ tân đặt → "Lễ tân <tên>" trên trang lễ tân và therapist; lịch trình / lịch therapist đọc được người đặt; đổi lịch giữ người đặt; nhãn VI / EN; người đặt mặc định trên trang chọn giờ (`defaultBooker`); `M3-020` có lời nhắn VI/EN và HTTP 409 | Q25, M3-020            | `SpaBookedByTest` (9), `SpaBookedByPickTest` (2)                                               |
| TC-UNIT-041 | `TherapistSessionServiceImpl.markSessionStatus()` / `.markSessionStatusForAdmin()` — người đóng (v3.2, gói A)              | Therapist đóng: ghi `THERAPIST` + giờ đóng, dòng "Đóng bởi" hiện tên; Admin chỉ đóng từ giờ kết thúc (`M3-021` trước đó), đóng xong ghi `ADMIN`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | Q26, M3-021            | `SpaSessionCloseTest` (2)                                                                         |
| TC-UNIT-042 | `ReceptionSpaServiceImpl.closeSession()`, `.getStayPage()`                                                                       | Lễ tân đóng: chỉ từ giờ kết thúc, đúng phòng đang xem, ghi `RECEPTION` + audit; trang lễ tân có buổi đã bắt đầu (`startedSessions`) và danh sách quá giờ toàn spa                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | Q26                    | `SpaSessionCloseTest` (2)                                                                         |
| TC-UNIT-043 | Không tự đóng; nhắc buổi quá giờ                                                                                             | Buổi quá giờ vẫn `Scheduled`, không ai ghi thay; lễ tân / therapist / Admin đều thấy nhắc; câu nhắc VI / EN (buổi chưa đóng chặn check-out, hệ thống không tự đóng) và giờ kết thúc trên danh sách                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | Q26, BR-02             | `SpaSessionCloseTest` (2)                                                                         |
| TC-UNIT-044 | `TherapistSessionServiceImpl.correctOutcomeForAdmin()` — `Completed` ↔ `No-Show`                                             | Bắt buộc lý do; ghi `ADMIN` + lý do + audit `AdminSpaOutcomeCorrected`, phí giữ nguyên; không hiệu chỉnh được buổi `Scheduled` hoặc đã huỷ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | Q26                    | `SpaSessionCloseTest` (2)                                                                         |
| TC-UNIT-045 | `correctOutcomeForAdmin()` → `Cancelled`                                                                                        | Buổi trả phí: dòng phí âm, ghi người huỷ `ADMIN`, xoá người đóng; buổi trong gói: trả lại credit của phòng, không có dòng phí; folio đã đóng → `M3-011`, buổi giữ trạng thái đã đóng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | Q26, ADR-M3-006        | `SpaSessionCloseTest` (3)                                                                         |
| TC-UNIT-046 | `SpaSessionStatus.canCorrectTo()`, `SpaOutcome`                                                                                  | Bảng hiệu chỉnh: chỉ `Completed` / `No-Show` đi được sang trạng thái khác (gồm `Cancelled`); nhãn "Đóng bởi" VI / EN; chỉ ba nguồn đóng là người, không có nguồn hệ thống                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   | Q26, §6.8             | `SpaSessionCloseTest` (2)                                                                         |
| TC-UNIT-047 | `TherapistSessionServiceImpl.cancelByTherapist()`                                                                                  | Huỷ buổi của mình khi đang diễn ra: ghi `THERAPIST` + mã lý do, ghi chú mã hoá; hết giờ kết thúc → `M3-022`; buổi của người khác → `M3-003`; mã / ghi chú sai → `M3-001`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Q27, ADR-M3-005        | `SpaCancelReassignTest` (2)                                                                       |
| TC-UNIT-048 | `SpaBookingEngine.cancel()` — hoàn khi huỷ                                                                                      | Buổi trả phí bị huỷ khi làm dở: hoàn toàn bộ bằng dòng phí âm vào folio; buổi trong gói bị huỷ: không còn tính vào hạn mức của phòng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | Q27, ADR-M3-006        | `SpaCancelReassignTest` (2)                                                                       |
| TC-UNIT-049 | `TherapistSessionServiceImpl.cancelForAdmin()`                                                                                     | Lý do bắt buộc, ghi `ADMIN`; hết giờ kết thúc → `M3-022`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | Q27, Q29               | `SpaCancelReassignTest` (1)                                                                       |
| TC-UNIT-050 | `ReceptionSpaServiceImpl.cancelSession()` — mã lý do                                                                            | Thiếu mã → `OTHER`, mã sai → `M3-001`, vai trò `RECEPTION`; Admin ở màn lễ tân → `ADMIN`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   | Q27                    | `SpaCancelReassignTest` (1)                                                                       |
| TC-UNIT-051 | `ReceptionSpaServiceImpl.reassignTherapist()`                                                                                      | Giữ nguyên giờ + phòng, audit người cũ / mới, danh sách therapist đổi được; từ chối: trùng người, khác phòng, đã bắt đầu, ngoài ca, bận, không hợp lệ                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | Q27                    | `SpaCancelReassignTest` (2)                                                                       |
| TC-UNIT-052 | `SpaSessionServiceImpl.getStaySessions()` (nguồn spa của Itinerary), `TherapistSessionServiceImpl.findUpcomingForTherapist()`  | Lịch trình khách hiện buổi do spa huỷ với nhãn trung tính, buổi khách tự huỷ thì ẩn; buổi sắp tới của therapist (cho cảnh báo khi khoá tài khoản): `Scheduled`, chưa kết thúc                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | Q27, DEP-M3-14         | `SpaCancelReassignTest` (2)                                                                       |
| TC-UNIT-053 | `ReceptionSpaServiceImpl.bookExtraSession()` — `mode=INCLUDED`                                                                  | Không ghi phí, trừ hạn mức phòng, người đặt là lễ tân, có audit                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | Q28                    | `SpaReceptionIncludedTest` (1)                                                                    |
| TC-UNIT-054 | `bookExtraSession()` — hết hạn mức                                                                                             | Hạn mức vừa hết → `M3-006` / `M3-005`, không tự chuyển sang tính phí; dịch vụ ngoài gói → `M3-006`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | Q28                    | `SpaReceptionIncludedTest` (1)                                                                    |
| TC-UNIT-055 | `bookExtraSession()` — giữ quy tắc cũ                                                                                          | Trả phí cho dịch vụ còn trong gói → `M3-018`; trả phí thiếu cách thanh toán → `M3-001`; người ngoài phòng → `M3-014`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | Q6, Q28                | `SpaReceptionIncludedTest` (1)                                                                    |
| TC-UNIT-056 | `TherapistSessionServiceImpl.markSessionStatusForAdmin()` — quyền Admin (2 test không gắn mã TC trong `@DisplayName`)       | Admin đóng buổi của therapist khác: gọi `requireAdminAccess`, `closeScheduledByStaff`, audit theo tài khoản Admin; tài khoản không phải Admin → `M3-004`, không đóng, không audit                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | Q29, BR-03             | `TherapistSessionServiceImplTest` (2)                                                             |
| TC-UNIT-057 | `SpaBookingEngine.requireGuestDailySessionLimit()`, `.requireGuestCancelQuota()`, `SpaSchedulingPolicy.guestCancelQuota()`, hai hàm hiển thị của `SpaSessionServiceImpl` | Buổi thứ 4 trong ngày của một người → `M3-024` (buổi đã huỷ không tính; người khác / ngày khác vẫn đặt được); đổi lịch cùng ngày đã đủ 3 buổi được, sang ngày đã đủ → `M3-024`; lễ tân đặt buổi thứ 4 được; `maxSessionsPerDay = 0` tắt giới hạn; phòng 1–2 người tự huỷ 2 lần / ngày, lần 3 → `M3-025`; ranh giới nửa đêm (23:59 còn chặn, 00:00 hôm sau huỷ lại được); huỷ của lễ tân không tính; phòng 3 người được 3 lần, lần 4 → `M3-025`; số "còn X lần" cho hộp xác nhận khớp; tham số mặc định 3 / 1 / 2, `0` = tắt, số âm bị từ chối | Q31, §4.5 LH-1 | `SpaGuestLimitsTest` (10) |
| TC-UNIT-058 | `RoomPeople.of()` — ghép tên khai với tài khoản (Q32) | Người đặt khai đúng một lần → dùng tài khoản, dòng khai trùng tên không lặp; hai người khai trùng tên người đặt → không ghép ai (hai dòng khai riêng, người đặt không được coi là đang ở); người đặt không có trong bản khai → không là người ở phòng; thành viên đã gắn phòng luôn có mặt, tên khai hai lần vẫn hai dòng khai riêng; hai khách khai trùng tên nhau và không trùng tài khoản → hai lựa chọn riêng; phòng chưa có bản khai → dùng các tài khoản của phòng | Q19, Q32, L26, GAP-M3-15, ADR-M3-007 | `RoomPeopleTest` (6) |
| TC-UNIT-059 | `SpaSessionServiceImpl` / `ReceptionSpaServiceImpl` / `SpaBookingEngine` — Massage đôi đặt theo cặp (v3.8) | Đặt cặp trong gói: 2 dòng, 2 người, 2 therapist, chung phòng đôi, cùng `couple_group_id`, thứ tự khoá đúng ADR-M3-001; thiếu / trùng người thứ hai → `M3-026`, người ngoài phòng → `M3-014`, trùng therapist → `M3-007`, thiếu therapist thứ hai → `M3-001`; phòng một khách → `M3-026` (cả khi tìm giờ); còn 1 buổi Massage đôi trong gói → `M3-006`, không ghi gì; trả phí 90 → hai dòng phí 45 + 45; phòng đôi đang có buổi lẻ → `M3-007`; huỷ một người → cả cặp `Cancelled`, buổi trả phí hai dòng âm, tính 1 lượt tự huỷ; lễ tân huỷ người thứ hai → huỷ cả cặp; đổi lịch một người → cả cặp sang cùng giờ, cùng phòng, therapist hoán đổi, thiếu therapist thứ hai → `M3-001`; tìm giờ cho cặp mang hai therapist; lễ tân đặt cặp, thiếu người thứ hai → `M3-026`; `splitPrice` tổng hai phần luôn bằng giá | Q14, ADR-M3-008, ADR-M3-009, Q31, I15 | `SpaCoupleBookingTest` (12) |

**Tổng:** 50 test mang mã TC-UNIT-001…025 + 2 test không gắn mã của `SpaSlotFinderTest` (`therapistBreakBetweenSessions`, `evenSpreadAcrossShift`, thuộc TC-UNIT-004 và TC-UNIT-006) + 80 test của TC-UNIT-026…039 = **132 `@Test`** ở commit `2bd0764`; v3.1 thêm 9 test TC-UNIT-040 → **141**; v3.2 thêm 26 test TC-UNIT-041…055 và 2 test TC-UNIT-056 → **169 `@Test`**; v3.6 thêm 10 test TC-UNIT-057 (Q31) và 6 test TC-UNIT-058 (Q32). Cách đếm này không gồm các test Q25 / Q30 thêm sau v3.2 — số hiện hành xem khối "Cập nhật v3.8" ở đầu §13. v3.8 viết lại `SpaSlotFinderCoupleRoomTest` (3 → 5) và thêm 12 test TC-UNIT-059.

> **Nhánh Admin (cập nhật v3.2):** hai test của `TherapistSessionServiceImplTest` (TC-UNIT-056) kiểm quyền Admin khi đóng buổi; các test `SpaSessionCloseTest` / `SpaCancelReassignTest` (TC-UNIT-041, 044–046, 049) bao phủ đóng, hiệu chỉnh và huỷ của Admin. **Còn thiếu** test tự động cho `getDailyScheduleForAdmin` / `getSessionDetailForAdmin` (đọc có audit `AdminSpaSessionAccessed`) và cho cờ `byAdmin` của màn lễ tân (GAP-M3-17); chỉ kịch bản tay TC-E2E-010, TC-E2E-012 bao phủ. Đây là thiếu sót đã biết, ghi ở `GRANDHAVEN-M3-TDD-003` §6.4.

### 13.2. Integration Tests (SQL Server `TheGrandHaven_Test` tạo từ `resort.sql`) — chưa tự động hoá

| ID         | Kịch bản                                                                                                                                                                                                                                                                                                                                                               | Truy vết                      |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------ |
| TC-INT-001 | 10 luồng cùng therapist, cùng giờ → đúng 1 thành công, 9 `M3-007`                                                                                                                                                                                                                                                                                             | BR-01                          |
| TC-INT-002 | 10 luồng khác therapist, chỉ 1 phòng 1 chỗ phù hợp → đúng 1 thành công                                                                                                                                                                                                                                                                                       | BR-01                          |
| TC-INT-003 | 2 thành viên cùng phòng tranh buổi trong gói cuối → 1 thành công, 1 `M3-005`                                                                                                                                                                                                                                                                                 | D3                             |
| TC-INT-004 | Câu chồng lấn: biên kết thúc = bắt đầu; `Cancelled` / `Completed` / `No-Show` không chặn; `excludeSessionId`; nghỉ 15′ của therapist (Q-OVL-T)                                                                                                                                                                                                     | BR-01, L4, L22, Q12            |
| TC-INT-005 | Buổi trả phí: không có folio → không có dòng `spa_session`; có folio → đúng 1 `folio_line_item` `Extra Spa Session` mô tả chứa `session #<id>`; không có dòng `payment` mới                                                                                                                                                                | BR-02, BR-07, Q3               |
| TC-INT-006 | Q6 dưới khoá: phòng còn 1 buổi trong gói gồm dịch vụ X → request trả phí X → `M3-018`, không ghi gì; trả phí dịch vụ Y không thuộc gói → thành công; X hết quota → trả phí X thành công; huỷ một buổi X trong gói làm X còn lượt → request trả phí X tiếp theo bị từ chối                                               | Q6, I11                        |
| TC-INT-007 | Huỷ buổi trả phí: `Cancelled` + dòng âm trong cùng transaction; tổng `amount` theo `session #<id>` = 0; huỷ buổi trong gói → `Q-CREDIT` giảm 1                                                                                                                                                                                                      | L21, ADR-M3-006                |
| TC-INT-008 | Q-HEALTH: trả hồ sơ thể chất của **người nhận** (tài khoản hoặc bản khai `declaration_id`), không phải người đặt phòng; loại dị ứng, chế độ ăn, chưa đồng ý, đã xoá; sai therapist / sai ngày → 0; Q-HEALTH-UNCONSENTED đếm đúng                                                                                         | BR-03, Data BR #2, #3, #4, L16 |
| TC-INT-009 | `getSessionDetail()`: sau khi gọi có đúng 1 dòng `audit_log` `READ` chứa `sessionId`; ép lỗi ghi audit → không trả dữ liệu, không có dòng audit                                                                                                                                                                                                  | ADR-001 quy tắc 9             |
| TC-INT-010 | Đổi lịch: cập nhật đúng dòng, bỏ qua chính nó khi kiểm tra chồng lấn, dòng phí không đổi; dời 15 phút trong cùng ca thành công                                                                                                                                                                                                                   | AF11-2, L22                    |
| TC-INT-011 | Hai luồng cùng đánh dấu một phiên → đúng 1 cập nhật                                                                                                                                                                                                                                                                                                          | UC14, Invariant 4              |
| TC-INT-012 | `resort.sql` chạy lại sạch: không `THROW` 51001 (47 bảng), 51002 (18 gói), 51003, 51009–51012; Q-V1…Q-V6 = 0 dòng; hôm nay có đủ 3 ca; `spa_session` có đủ 7 index `IX_spa_session_*` (gồm `IX_spa_session_status_end`) (§5.2.1)                                                                                                             | Q2, Q11                        |
| TC-INT-013 | `countUnfinishedByRoomBooking`: đếm `Scheduled`, không đếm `Completed` / `No-Show` / `Cancelled` (Module 5 hiện **không** gọi; giữ để tương thích)                                                                                                                                                                                         | BR-02, DEP-M3-9                |
| TC-INT-014 | *(sửa v3.8)* Phòng đôi (Serenity Suite, `capacity = 2`): hai villa cùng gửi yêu cầu **đặt cặp** Massage đôi cùng giờ — đúng một cặp thành công (2 dòng cùng `couple_group_id`), cặp kia `M3-007`, không ghi dòng nào; huỷ một người của cặp thắng → cả hai `Cancelled`; Q-V2b, Q-V2c trả 0 dòng *(v3.0–v3.7: 3 luồng đặt riêng từng người)*                                                                                                                                                                   | ADR-M3-008, Q14                |
| TC-INT-015 | Hạn mức `PER_GUEST_NIGHT` dưới khoá: villa 2 khách, 2 đêm (4 buổi) — 5 luồng đặt dịch vụ cùng nhóm lựa chọn → đúng 4 thành công, 1 `M3-005`; Q-CREDIT khớp `PackageCredits`                                                                                                                                                               | ADR-M3-009, Q15                |
| TC-INT-016 | Hai luồng cùng đóng một buổi (therapist và lễ tân; hoặc lễ tân và Admin) → đúng 1 thành công, 1 `M3-009`; `outcome_source` / `outcome_by_account_id` đúng người thắng; `CK_spa_session_outcome_fields` không bị vi phạm                                                                                                                | Q26, Invariant 4               |
| TC-INT-017 | Admin hiệu chỉnh buổi trả phí đã đóng → `Cancelled`: dòng âm cùng transaction, tổng `amount` theo `session #<id>` = 0, cột `outcome_*` về `NULL`, `cancelled_by_role = 'ADMIN'`, `cancel_reason_code = 'OUTCOME_CORRECTION'` thoả `CK_spa_session_cancel_fields`; folio đã đóng → rollback, buổi vẫn `Completed` / `No-Show` | Q26, ADR-M3-006                |
| TC-INT-018 | Therapist huỷ buổi đang diễn ra: `cancel_note` bắt đầu bằng `v1:`, **không** có trong `audit_log.details` (chỉ `hasTherapistNote`); sau giờ kết thúc → `M3-022`, không đổi dòng nào                                                                                                                                                  | Q27, ADR-M3-005                |
| TC-INT-019 | SYNC `[S22]` chạy trên database có dữ liệu cũ: không lỗi, điền ngược người đóng / người huỷ từ `audit_log`, chạy lần hai không đổi gì; sau đó Q-V13, Q-V14 = 0 dòng cho dòng điền ngược được                                                                                                                                    | Q26, Q27, DEP-M3-13            |
| TC-INT-020 | Đổi therapist: hai luồng cùng đổi hai buổi sang một therapist ở khung chồng nhau → đúng 1 thành công, 1 `M3-007`; CAS theo therapist cũ (đổi hai lần liên tiếp cùng nguồn → lần hai `M3-009`)                                                                                                                                               | Q27, BR-01                     |
| TC-INT-023 | SYNC `[S23]` trên database có dữ liệu cũ: thêm cột + index, nối các cặp Massage đôi có sẵn (đúng 2 dòng cùng `room_booking`, phòng trị liệu, giờ bắt đầu), buổi lẻ giữ `NULL`; chạy lần hai không đổi gì; chạy code v3.8 trước `[S23]` → lỗi cột không tồn tại | Q14, §11.2 |

### 13.3. E2E / Security Tests — chưa tự động hoá

| ID         | Kịch bản                                                                                                                                                                                                                                                                                                                                     | Truy vết           |
| ---------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------- |
| TC-E2E-001 | Thành viên M (fixture FX-001 của TDD-003): đăng nhập → Spa Booking → Time Slot → đặt → **My Itinerary** (`/itinerary?stay=<id>` có thông báo flash)                                                                                                                                                                     | UC11, D2            |
| TC-E2E-002 | IDOR: `stay` của phòng khác → `M3-002`; `member` không thuộc phòng → `M3-014`; xem confirmation của người ngoài phòng → `M3-003`                                                                                                                                                                                       | BR-03               |
| TC-E2E-003 | Therapist T2 mở phiên của T1 → 404; lễ tân / khách vào `/spa/therapist/` → 403                                                                                                                                                                                                                                                      | BR-03               |
| TC-E2E-004 | Thứ tự rule `SpaAccessFilter`: `/spa/reception/` chặn khách; `/spa/therapist/` chặn lễ tân; chỉ `/spa` (giới thiệu), `/spa-services`, `/spa-lang` công khai                                                                                                                                                             | L20                 |
| TC-E2E-005 | SQL injection ở ô tìm phòng; XSS trong `notes` và lý do huỷ hiển thị đã escape                                                                                                                                                                                                                                                    | §4.3               |
| TC-E2E-006 | Sửa giá / `roomBookingId` trong request không có tác dụng                                                                                                                                                                                                                                                                              | ADR-M3-006          |
| TC-E2E-007 | Khách bấm huỷ khi còn đúng 24h → `M3-008`; nút Cancel không hiện khi `cancellable = false`                                                                                                                                                                                                                                       | Q10                 |
| TC-E2E-008 | Trang lễ tân không chứa tên bệnh / dị ứng; `POST` thiếu `_csrf` → 403 trang lỗi `CSRF`                                                                                                                                                                                                                                        | BR-03, §4.3        |
| TC-E2E-009 | Tài khoản có hai phòng `Checked-In`: vào `/spa/schedule` → 302 `/spa/stays`; chọn phòng → trang đặt lịch của đúng phòng, hạn mức hai phòng không lẫn                                                                                                                                                                | Q17, M3-019         |
| TC-E2E-010 | Admin nhúng `?embed=admin`: trang trả `X-Frame-Options: SAMEORIGIN` + `frame-ancestors 'self'`; không có `embed=admin` vẫn vào được `/spa/therapist/*` theo vai trò (Q29) nhưng `X-Frame-Options: DENY`; mở buổi / đóng buổi → có dòng `audit_log` `AdminSpaSessionAccessed` / `AdminSpaSessionCompleted` | Q22, Q29, GAP-M3-16 |
| TC-E2E-011 | Đổi ngôn ngữ `/spa-lang?lang=en&back=...`: `back` ngoài Module 3 bị bỏ qua; nhãn, ngày, thông báo lỗi ra tiếng Anh; thiếu bản dịch → tiếng Việt                                                                                                                                                                         | ADR-M3-010          |
| TC-E2E-012 | Quyền theo vai trò (Q29): Admin vào `/spa/therapist/*` và `/spa/reception/*` không cần `embed=admin`; lễ tân / khách vào `/spa/therapist/` → 403; tài khoản Admin bị khoá rồi gọi hàm ghi của Admin → `M3-004`                                                                                                   | Q29, BR-03          |
| TC-E2E-013 | Buổi quá giờ kết thúc (không ai đóng) hiện ở danh sách nhắc của trang lễ tân; lễ tân đóng trước giờ kết thúc → `M3-021`, sau giờ kết thúc đóng được; trong lúc chưa đóng Module 5 chặn check-out                                                                                                       | Q26, BR-02          |
| TC-E2E-014 | Therapist huỷ buổi đang diễn ra → My Itinerary của khách hiện buổi bị huỷ với nhãn trung tính, không có mã lý do; buổi trả phí có dòng âm ở folio                                                                                                                                                                     | Q27, BR-03          |
| TC-E2E-015 | Staff Management: khoá therapist còn buổi sắp tới → có cảnh báo, chỉ khoá khi xác nhận (`confirmSpa=1`), buổi không bị tự huỷ; lễ tân đổi therapist của buổi đó giữ nguyên giờ + phòng                                                                                                                         | Q27, GAP-M3-18      |
| TC-E2E-017 | Massage đôi: trang chọn giờ có "Ai sẽ đi cùng?", khung hiện hai therapist, giá "cho cả cặp"; đặt → Lịch trình có hai buổi cùng giờ; phòng một khách → `M3-026`; huỷ một buổi → cả hai huỷ, số lượt huỷ giảm 1; đổi giờ một buổi → cả hai đổi; lễ tân có ô người thứ hai | Q14, ADR-M3-008 |

---

## 14. Phương pháp Xác minh

### 14.1. Database Inspection

> Các câu dưới đây viết cho SQL Server và dùng để **kiểm tay** vì Module 3 chưa có test integration tự động (§13.2). Mỗi câu kỳ vọng **0 dòng** trừ khi ghi khác. Q-V3, Q-V10 và Q-V11 là câu mới ở v3.0 (hạn mức theo phạm vi dòng gói, người nhận kép, ngày check-out) và chưa được chạy thử trên máy thật — chạy lần đầu trên bản sao dữ liệu rồi mới dùng làm bằng chứng.

```sql
-- Q-V1: hai phien Scheduled/Completed/No-Show cua CUNG therapist chong lan hoac khong du khoang nghi
--       (ky vong 0 dong). 15 = spa.therapist.breakMinutes (Q12)
SELECT a.session_id, b.session_id, a.therapist_account_id
FROM   spa_session a JOIN spa_session b
       ON a.therapist_account_id = b.therapist_account_id AND a.session_id < b.session_id
      AND a.start_time < DATEADD(MINUTE, 15, b.end_time) AND b.start_time < DATEADD(MINUTE, 15, a.end_time)
WHERE  a.session_status <> N'Cancelled' AND b.session_status <> N'Cancelled';

-- Q-V2: phong tri lieu co nhieu buoi dong thoi hon so cho (capacity) — ky vong 0 dong
SELECT a.session_id, a.treatment_room_id, tr.capacity, COUNT(*) AS concurrent
FROM   spa_session a
JOIN   treatment_room tr ON tr.treatment_room_id = a.treatment_room_id
JOIN   spa_session b     ON b.treatment_room_id = a.treatment_room_id
                        AND b.session_status <> N'Cancelled'
                        AND b.start_time <= a.start_time AND b.end_time > a.start_time
WHERE  a.session_status <> N'Cancelled'
GROUP BY a.session_id, a.treatment_room_id, tr.capacity
HAVING COUNT(*) > tr.capacity;

-- Q-V2b (sua v3.8, Q14): phong doi (capacity >= 2) chi chua MOT cap Massage doi — hai buoi chong lan trong phong doi phai cung
--   couple_group_id (khac NULL) — ky vong 0 dong. Buoi doi cu chua noi cap (dat truoc v3.8, GAP-M3-20) hien ra o day neu dang
--   chung phong voi buoi khac: kiem tay, khong phai loi cua code v3.8. (Ban v3.0–v3.7 cua cau nay: cung dich vu, cung gio, cung villa.)
SELECT a.session_id, b.session_id, a.treatment_room_id, a.couple_group_id, b.couple_group_id
FROM   spa_session a
JOIN   spa_session b ON b.treatment_room_id = a.treatment_room_id AND a.session_id < b.session_id
                    AND a.start_time < b.end_time AND b.start_time < a.end_time
JOIN   treatment_room tr ON tr.treatment_room_id = a.treatment_room_id AND tr.capacity >= 2
WHERE  a.session_status <> N'Cancelled' AND b.session_status <> N'Cancelled'
  AND  (a.couple_group_id IS NULL OR b.couple_group_id IS NULL OR a.couple_group_id <> b.couple_group_id);

-- Q-V2c (v3.8, Q14, I15): moi cap Massage doi phai du 2 dong hop le — ky vong 0 dong
SELECT couple_group_id
FROM   spa_session
WHERE  couple_group_id IS NOT NULL
GROUP BY couple_group_id
HAVING COUNT(*) <> 2
    OR COUNT(DISTINCT COALESCE(recipient_guest_profile_id, -recipient_declaration_id)) <> 2
    OR COUNT(DISTINCT therapist_account_id) <> 2
    OR COUNT(DISTINCT room_booking_id) <> 1 OR COUNT(DISTINCT treatment_room_id) <> 1
    OR COUNT(DISTINCT start_time) <> 1 OR COUNT(DISTINCT spa_service_id) <> 1 OR COUNT(DISTINCT CAST(is_extra AS INT)) <> 1;

-- Q-V3: phong dung qua han muc buoi trong goi (ky vong 0 dong). Cong thuc = PackageCredits.compute (ADR-M3-009):
--   PER_STAY: quantity | PER_GUEST_STAY: quantity x MIN(guests, max_guests) |
--   PER_GUEST_NIGHT: quantity x MIN(guests, covered_guests, max_guests) x nights
--   dong cung choice_group chi tinh MAX mot lan; goi khong co dong spa dung retreat_package.included_spa_sessions
WITH stay AS (
    SELECT rb.room_booking_id, b.package_id,
           CASE WHEN b.guest_count < 1 THEN 1 ELSE b.guest_count END AS guests,
           CASE WHEN DATEDIFF(DAY, b.check_in_date, b.check_out_date) < 1 THEN 1
                ELSE DATEDIFF(DAY, b.check_in_date, b.check_out_date) END AS nights,
           COALESCE(ga.covered_guests, 2) AS covered
    FROM   room_booking rb
    JOIN   booking b ON b.booking_id = rb.booking_id
    LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id
), quota AS (
    SELECT s.room_booking_id, psi.choice_group,
           psi.quantity * CASE psi.quantity_scope
               WHEN N'PER_GUEST_NIGHT' THEN
                    (SELECT MIN(v) FROM (VALUES (s.guests), (s.covered), (COALESCE(psi.max_guests, 2147483647))) AS m(v)) * s.nights
               WHEN N'PER_GUEST_STAY' THEN
                    (SELECT MIN(v) FROM (VALUES (s.guests), (COALESCE(psi.max_guests, 2147483647))) AS m(v))
               ELSE 1 END AS quota
    FROM   stay s
    JOIN   package_spa_inclusion psi ON psi.package_id = s.package_id
), allowed AS (
    SELECT room_booking_id, SUM(g) AS total
    FROM (
        SELECT room_booking_id, SUM(quota) AS g FROM quota
        WHERE  choice_group IS NULL OR choice_group = N'' GROUP BY room_booking_id
        UNION ALL
        SELECT room_booking_id, MAX(quota) FROM quota
        WHERE  choice_group IS NOT NULL AND choice_group <> N'' GROUP BY room_booking_id, choice_group
    ) x
    GROUP BY room_booking_id
)
SELECT ss.room_booking_id, COUNT(*) AS used, COALESCE(a.total, rp.included_spa_sessions) AS allowed
FROM   spa_session ss
JOIN   stay s ON s.room_booking_id = ss.room_booking_id
JOIN   retreat_package rp ON rp.package_id = s.package_id
LEFT JOIN allowed a ON a.room_booking_id = ss.room_booking_id
WHERE  ss.is_extra = 0 AND ss.session_status <> N'Cancelled'
GROUP BY ss.room_booking_id, a.total, rp.included_spa_sessions
HAVING COUNT(*) > COALESCE(a.total, rp.included_spa_sessions);
-- Luu y: Q-INCL trong code chi lay dich vu is_active = 1; cau tren khong loc. Neu goi co dich vu ngung ban, "allowed" cua cau
-- nay co the lon hon so ma Service thay, nen 0 dong la dieu kien can chu chua phai du.

-- Q-V4: buoi tra phi co tong phi sai (ky vong 0 dong)
--   con hieu luc: tong amount cua cac dong 'session #<id>' phai = charge_amount
--   Cancelled   : tong phai = 0 (co dong duong va dong am)
SELECT ss.session_id, ss.session_status, ss.charge_amount, COALESCE(SUM(li.amount), 0) AS posted
FROM   spa_session ss
JOIN   folio f ON f.room_booking_id = ss.room_booking_id
LEFT JOIN folio_line_item li
       ON li.folio_id = f.folio_id AND li.source_module = N'M3' AND li.charge_type = N'Extra Spa Session'
      AND li.description LIKE N'%session #' + CAST(ss.session_id AS NVARCHAR(20))
WHERE  ss.is_extra = 1
GROUP BY ss.session_id, ss.session_status, ss.charge_amount
HAVING COALESCE(SUM(li.amount), 0) <> CASE WHEN ss.session_status = N'Cancelled' THEN 0 ELSE ss.charge_amount END;

-- Q-V5: phien khong nam tron trong ca lam cua therapist (ky vong 0 dong)
SELECT ss.session_id
FROM   spa_session ss
WHERE  ss.session_status <> N'Cancelled'
  AND  NOT EXISTS (SELECT 1 FROM therapist_schedule ts
                   WHERE ts.therapist_account_id = ss.therapist_account_id AND ts.work_date = ss.session_date
                     AND ts.is_available = 1 AND ts.start_time <= ss.start_time AND ts.end_time >= ss.end_time);

-- Q-V6: dich vu khong co phong phu hop (ADR-M3-004, ky vong 0 dong). resort.sql KHONG con kiem tra nay
--       (ma 51010 nay la kiem tra kho villa) nen chay tay sau khi sua master data
SELECT sv.spa_service_id, sv.category
FROM   spa_service sv
WHERE  sv.is_active = 1
  AND  NOT EXISTS (SELECT 1 FROM treatment_room tr
                   WHERE UPPER(tr.room_type) = UPPER(sv.category) AND tr.status <> N'Maintenance');

-- Q-V7: buoi tra phi cua dich vu S duoc tao khi S con dat duoc trong goi (I11, Q6) — kiem tra thu cong theo thoi gian tao (audit_log)

-- Q-V8: ai da doc du lieu suc khoe trong khoang thoi gian (truy vet su co) — therapist
SELECT log_id, account_id, [timestamp], details
FROM   audit_log
WHERE  entity_affected = N'health_profile' AND action = N'READ'
  AND  [timestamp] BETWEEN ? AND ?
ORDER BY [timestamp];

-- Q-V8b: Admin da mo / danh dau buoi trong workspace Therapist (Q22, Q26, Q29, GAP-M3-16)
SELECT log_id, account_id, [timestamp], entity_affected, details
FROM   audit_log
WHERE  entity_affected LIKE N'spa_session#%'
  AND  (details LIKE N'%AdminSpaSessionAccessed%' OR details LIKE N'%AdminSpaSessionCompleted%' OR details LIKE N'%AdminSpaSessionNoShow%' OR details LIKE N'%AdminSpaOutcomeCorrected%'
        OR details LIKE N'%ReceptionSpaSession%' OR details LIKE N'%SpaSessionTherapistReassigned%')
  AND  [timestamp] BETWEEN ? AND ?
ORDER BY [timestamp];

-- Q-V9: notes da ma hoa (ky vong: moi gia tri bat dau bang 'v1:')
SELECT session_id, LEFT(notes, 12) AS notes_prefix FROM spa_session WHERE notes IS NOT NULL AND notes NOT LIKE N'v1:%';

-- Q-V10: nguoi nhan phai la dung MOT trong hai: tai khoan hoac ban khai luu tru. DDL (CK_spa_session_one_recipient) chi cam ca hai cung co gia tri; truong hop ca hai NULL do Service bao dam — ky vong 0 dong
SELECT session_id FROM spa_session
WHERE  (recipient_guest_profile_id IS NULL AND recipient_declaration_id IS NULL)
   OR  (recipient_guest_profile_id IS NOT NULL AND recipient_declaration_id IS NOT NULL);

-- Q-V11: buoi nam ngoai ky luu tru dat duoc [check_in_date, lastSpaDay] — ngay check-out khong dat duoc (Q16) — ky vong 0 dong
SELECT ss.session_id, ss.session_date, b.check_in_date, b.check_out_date
FROM   spa_session ss
JOIN   room_booking rb ON rb.room_booking_id = ss.room_booking_id
JOIN   booking b ON b.booking_id = rb.booking_id
WHERE  ss.session_status <> N'Cancelled'
  AND  (ss.session_date < b.check_in_date
        OR ss.session_date > CASE WHEN b.check_out_date > b.check_in_date THEN DATEADD(DAY, -1, b.check_out_date) ELSE b.check_in_date END);

-- Q-V12 (v3.1, Q25): nguoi dat lich la khach chi co ten phai thuoc ban khai cua CHINH phong do — ky vong 0 dong
SELECT ss.session_id, ss.booked_by_declaration_id
FROM   spa_session ss
JOIN   residence_declaration rd ON rd.declaration_id = ss.booked_by_declaration_id
WHERE  rd.room_booking_id <> ss.room_booking_id;

-- Q-V13 (v3.2, Q26): buoi da dong (Completed / No-Show) tao SAU [S22] phai co nguoi dong — ky vong 0 dong. Dong cu khong dien nguoc duoc co the NULL
SELECT session_id, session_status, session_date
FROM   spa_session
WHERE  session_status IN (N'Completed', N'No-Show')
  AND  session_date >= ?   -- ngay chay [S22]
  AND  (outcome_recorded_at IS NULL OR outcome_by_account_id IS NULL OR outcome_source IS NULL);

-- Q-V14 (v3.2, Q27): buoi Cancelled tao SAU [S22] phai co nguoi huy, vai tro, ma ly do — ky vong 0 dong
SELECT session_id, session_date
FROM   spa_session
WHERE  session_status = N'Cancelled'
  AND  session_date >= ?   -- ngay chay [S22]
  AND  (cancelled_at IS NULL OR cancelled_by_account_id IS NULL OR cancelled_by_role IS NULL OR cancel_reason_code IS NULL);

-- Q-V15 (v3.2, Q26): buoi qua gio ket thuc ma chua ai dong (KHONG co tu dong) — danh sach nhac van hanh, khong phai loi; chan check-out (BR-02)
SELECT session_id, room_booking_id, therapist_account_id, end_time
FROM   spa_session
WHERE  session_status = N'Scheduled' AND end_time <= ?   -- tham so = thoi diem hien tai
ORDER BY end_time;
```

### 14.2. Log Verification

```bash
# Khong co du lieu suc khoe / ghi chu / ly do huy trong log Tomcat
grep -riE "lower back|back pain|injur|allerg|notes=|reason=" "$CATALINA_HOME/logs/catalina."*.log
# Expected: khong co ket qua

# Moi loi M3-017 co correlationId de truy vet
grep "M3-017\|correlationId=" "$CATALINA_HOME/logs/catalina."*.log | tail -5

# Production: khong co canh bao khoa dev / dang nhap thu
grep -E "GH_DATA_KEY chua duoc dat|spa.devLogin.enabled = true" "$CATALINA_HOME/logs/catalina."*.log
# Expected: khong co ket qua
```

### 14.3. Red Gate — xác minh test thực sự kiểm tra

Quy trình làm trên **bản sao tạm** của code (không commit đột biến). Cột "Test phải đỏ" ghi test **đang chạy**; ô ghi "(thủ công)" nghĩa là test unit dùng fake nên không nhìn thấy câu SQL, phải chạy kịch bản TC-INT tương ứng bằng tay (§13.2).

| Bước | Làm gì                                                                                                                                                                                                                                                                                                                                                                                                                                        | Test phải đỏ                                                                                                                 |
| ------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| 1      | Viết test trước, tạo stub trả giá trị rỗng / ném `UnsupportedOperationException`                                                                                                                                                                                                                                                                                                                                                     | Toàn bộ TC-UNIT liên quan **đỏ**                                                                                     |
| 2      | Implement đúng                                                                                                                                                                                                                                                                                                                                                                                                                                | Xanh                                                                                                                            |
| 3      | **Đột biến 1:** bỏ `WITH (UPDLOCK, HOLDLOCK, ROWLOCK)` khỏi Q-LOCK-TH                                                                                                                                                                                                                                                                                                                                                              | TC-INT-001 (thủ công) — nhiều hơn 1 thành công                                                                           |
| 4      | **Đột biến 2:** trong `lockAndValidate()` chuyển lời gọi `lockRoomBooking` xuống **sau** `countIncludedUsed` (đảo thứ tự, không xoá — `FakeSpaDb.indexOfCall` trả −1 khi không có lời gọi nên việc xoá hẳn không làm test đỏ)                                                                                                                                                                   | TC-UNIT-029 và TC-UNIT-012 (kiểm thứ tự `calls`: khoá trước khi đếm); TC-INT-003 (thủ công)                        |
| 5      | **Đột biến 3a:** đổi `<` thành `<=` trong `SpaSlotFinder.overlaps()`                                                                                                                                                                                                                                                                                                                                                          | TC-UNIT-001                                                                                                                     |
| 6      | **Đột biến 3b:** đổi `start_time < ?` thành `start_time <= ?` trong Q-OVL-T                                                                                                                                                                                                                                                                                                                                                     | TC-INT-004 (thủ công)                                                                                                         |
| 7      | **Đột biến 4:** đổi `hp.data_category = N'PHYSICAL_CONDITION'` thành `IN (N'PHYSICAL_CONDITION', N'FOOD_ALLERGY')`                                                                                                                                                                                                                                                                                                              | TC-INT-008 (thủ công)                                                                                                         |
| 8      | **Đột biến 5:** join Q-HEALTH qua `booking.guest_profile_id`                                                                                                                                                                                                                                                                                                                                                                         | TC-INT-008 kịch bản người nhận (thủ công)                                                                                |
| 9      | **Đột biến 6:** ghi `folio_line_item` sau `COMMIT` (ngoài `SpaTransaction.execute`)                                                                                                                                                                                                                                                                                                                                             | TC-UNIT-014 (`commit` phải đúng 1 lần, `insertCharge` trước đó); TC-INT-005 (thủ công)                            |
| 10     | **Đột biến 7:** `canChange()` dùng `!now.isAfter(start.minusHours(24))` (cho phép đúng 24h)                                                                                                                                                                                                                                                                                                                                    | TC-UNIT-009, TC-UNIT-011                                                                                                        |
| 11     | **Đột biến 8:** bỏ kiểm tra "buổi nằm trọn trong ca" ở `SpaSlotFinder`                                                                                                                                                                                                                                                                                                                                                         | TC-UNIT-004                                                                                                                     |
| 12     | **Đột biến 9:** bỏ điều kiện "cùng `room_booking`" trong `RoomSharing.fits`                                                                                                                                                                                                                                                                                                                                                   | TC-UNIT-028 (v3.8: chỉ còn `RoomSharingTest.coupleRoomRejectsOtherVilla` bắt được — `otherVillaCannotJoin` đã bỏ cùng chế độ ghép người lẻ)                                                                                                                     |
| 13     | **Đột biến 10:** `PackageCredits` bỏ `Math.min(nightlyGuests, ...)` ở `PER_GUEST_NIGHT`                                                                                                                                                                                                                                                                                                                                        | TC-UNIT-026                                                                                                                     |
| 14     | **Đột biến 11:** `SpaCrypto.decrypt` trả chuỗi rỗng thay vì ném `SpaCryptoException` khi dữ liệu hỏng                                                                                                                                                                                                                                                                                                                      | TC-UNIT-036                                                                                                                     |
| 15     | **Đột biến 12:** xoá rule `/spa/therapist` khỏi `SpaAccessFilter`                                                                                                                                                                                                                                                                                                                                                                | TC-UNIT-035                                                                                                                     |
| 16     | **Đột biến 13…20 (v3.2):** tám đột biến cho gói A / B / C (bỏ điều kiện giờ kết thúc ở lễ tân và Admin, bỏ kiểm tra phòng khi lễ tân đóng, bỏ `next != this` ở `canCorrectTo`, `requireNotEnded` luôn cho qua, bỏ điều kiện trước giờ bắt đầu và kiểm tra chồng lấn khi đổi therapist, ép đặt trong gói thành trả phí) — chi tiết ở `GRANDHAVEN-M3-TDD-003` §5.3 #13–20 | TC-UNIT-041, 042, 044, 046, 047, 049, 051, 053, 054, 055 — **đã chạy 2026-11-03: đỏ đúng chỗ, khôi phục xanh** |
| 17     | Khôi phục code, chạy lại                                                                                                                                                                                                                                                                                                                                                                                                                    | Xanh. Lưu ảnh chụp các lần đỏ vào Merge Request                                                                         |

---

## 15. Mẫu thử thực tế

> Ứng dụng dùng session cookie, không có JWT. Lấy `JSESSIONID` bằng cách đăng nhập trên trình duyệt (DevTools → Application → Cookies). Mọi `POST` dưới `/spa/*` cần thêm tham số **`_csrf`** lấy từ trường ẩn của form (View Source). Ví dụ chạy trên database dev tạo từ `resort.sql`. Test tự động **không** dùng dữ liệu này mà dùng fixture FX-001…FX-007 của TDD-003 (nằm trong `FakeSpaDb`).

### 15.0. Chuẩn bị dữ liệu thử (`resort.sql` không seed booking)

`resort.sql` chỉ có tài khoản và dữ liệu danh mục: khách `lily@guest.com`, `jane@guest.com`, `alex@guest.com`; lễ tân `robert@staff.com`; therapist `sarah@staff.com` (`account_id = 2`, tên hiển thị từ v3.8: Sương Therapist) cùng 23 therapist khác; 11 dịch vụ (id 1 Aromatherapy Massage 60′ 80.00; id 2 Hot Stone Therapy 90′ 110.00; id 3 Herbal Facial Care 45′ 65.00…), 11 phòng trị liệu (10 phòng 1 chỗ, phòng 11 Serenity Suite 2 chỗ), 18 gói. Mật khẩu thử ghi ở chú thích đầu `resort.sql`. **Không có** `room_booking` nào, nên trước khi thử Module 3 phải tạo một lưu trú đang `Checked-In`:

1. Đăng nhập khách (hoặc bật `spa.devLogin.enabled = true` ở máy dev rồi vào `/spa-dev/login`) và đặt phòng với một gói có spa qua Module 2.
2. Lễ tân check-in booking đó (Module 2) → `room_booking.status = 'Checked-In'`, `folio` ở `Open`.
3. Lấy mã phòng thử: `SELECT rb.room_booking_id, b.check_in_date, b.check_out_date, b.package_id FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id WHERE rb.status = N'Checked-In';` — giá trị này là `stay` trong các ví dụ dưới (`<stay>`).
4. Ngày thử `<ngay>` phải nằm trong `[check_in_date, check_out_date − 1]` (Q16) và cách hiện tại hơn 60 phút. Lịch ca do `resort.sql` sinh từ 01/10/2026 đến ngày chạy script + 60 ngày, nên ngày thử trong khoảng đó luôn có đủ 3 ca.

### 15.1. Tìm slot (Aromatherapy Massage, chế độ trong gói)

```bash
curl -b "JSESSIONID=<lily>" \
  "http://localhost:8080/TheGrandHaven/spa/schedule/slots?spaServiceId=1&date=<ngay>&mode=INCLUDED&stay=<stay>"
# Expected: 200, spa-time-slot.jsp co dai 7 ngay, ngay co muc con cho, cac khung 15 phut trong 09:00–21:xx
#           gom nhom Sang / Chieu / Toi, kem ten therapist dung ca
```

### 15.2. Đặt buổi trong gói (cho chính khách)

```bash
curl -i -b "JSESSIONID=<lily>" -X POST http://localhost:8080/TheGrandHaven/spa/schedule \
  --data-urlencode "spaServiceId=1" --data-urlencode "startTime=<ngay>T10:30" \
  --data-urlencode "therapistAccountId=<therapist>" --data-urlencode "notes=Prefer gentle pressure around lower back" \
  --data-urlencode "stay=<stay>" --data-urlencode "_csrf=<token>"
# Expected: 302 Location: /TheGrandHaven/itinerary?stay=<stay> (kem thong bao flash);
#           DB: spa_session moi 'Scheduled', is_extra = 0, notes bat dau bang 'v1:', khong co folio_line_item moi
```

### 15.3. Đặt trả phí dịch vụ còn đặt được trong gói (Q6)

```bash
curl -i -b "JSESSIONID=<lily>" -X POST http://localhost:8080/TheGrandHaven/spa/schedule/paid \
  -d "spaServiceId=1&startTime=<ngay>T13:00&therapistAccountId=<therapist>&paymentMode=ROOM&stay=<stay>&_csrf=<token>"
# Expected (khi phong con buoi trong goi cho dich vu 1): 302 Location: /spa/schedule?stay=<stay> + thong bao M3-018;
#           khong co dong spa_session / folio_line_item moi
```

### 15.4. Buổi trả phí — sửa giá trong request (dịch vụ không thuộc gói: Herbal Facial Care, `spaServiceId = 3`)

```bash
curl -i -b "JSESSIONID=<lily>" -X POST http://localhost:8080/TheGrandHaven/spa/schedule/paid \
  -d "spaServiceId=3&startTime=<ngay>T13:00&therapistAccountId=<therapist>&paymentMode=ROOM&price=1&amount=1&stay=<stay>&_csrf=<token>"
# Expected: 302 Location: /itinerary?stay=<stay>; DB: spa_session.charge_amount = spa_service.price (65.00),
#           folio_line_item.amount = 65.00, charge_type 'Extra Spa Session', source_module 'M3', khong co payment moi
```

(Chọn gói không có Herbal Facial Care trong `package_spa_inclusion` — kiểm bằng Q-INCL — để dịch vụ 3 không bị chặn bởi `M3-018`.)

### 15.5. Huỷ buổi trả phí khi còn hơn 24 giờ

```bash
curl -i -b "JSESSIONID=<lily>" -X POST http://localhost:8080/TheGrandHaven/spa/schedule/cancel \
  -d "sessionId=<id>&stay=<stay>&_csrf=<token>"
# Expected: 302 Location: /itinerary?stay=<stay>; spa_session.session_status = 'Cancelled';
#           them folio_line_item amount = -65.00 (am cua charge_amount)
```

### 15.6. Therapist mở buổi của người khác

```bash
curl -i -b "JSESSIONID=<therapist-khac>" "http://localhost:8080/TheGrandHaven/spa/therapist/session?id=<phien-cua-therapist-khac>"
# Expected: 404 + M3-003; khong co dong audit_log READ moi
```

### 15.7. Đặt hộ cho khách chỉ có tên trong bản khai lưu trú (Q19)

```bash
# member am = -declaration_id cua residence_declaration thuoc phong <stay>
curl -i -b "JSESSIONID=<lily>" -X POST http://localhost:8080/TheGrandHaven/spa/schedule \
  -d "spaServiceId=1&startTime=<ngay>T15:00&therapistAccountId=<therapist>&stay=<stay>&member=-<declarationId>&_csrf=<token>"
# Expected: 302 /itinerary?stay=<stay>; DB: recipient_guest_profile_id NULL, recipient_declaration_id = <declarationId>;
#           nguoi thao tac van la tai khoan Linh (lily@guest.com); quy buoi trong goi bi tru chung
```

### 15.8. Admin xem workspace Therapist (Q22, Q29)

```bash
curl -i -b "JSESSIONID=<admin>" "http://localhost:8080/TheGrandHaven/spa/therapist/schedule?embed=admin"
# Expected: 200; header X-Frame-Options: SAMEORIGIN va Content-Security-Policy: frame-ancestors 'self'
curl -i -b "JSESSIONID=<admin>" "http://localhost:8080/TheGrandHaven/spa/therapist/schedule"
# Expected (v3.2): 200 theo vai tro Admin; X-Frame-Options: DENY (khong co embed=admin). Ban v3.0 / v3.1 tra 403 + M3-004
curl -i -b "JSESSIONID=<robert>" "http://localhost:8080/TheGrandHaven/spa/therapist/schedule"
# Expected: 403 + M3-004 (le tan khong vao khu therapist)
```

### 15.9. Đóng buổi, huỷ buổi, đổi therapist (v3.2 — gói A / B / C)

```bash
# Le tan dong buoi da qua gio ket thuc (Q26)
curl -i -b "JSESSIONID=<robert>" -X POST http://localhost:8080/TheGrandHaven/spa/reception/close \
  -d "roomBookingId=<stay>&sessionId=<id>&newStatus=COMPLETED&_csrf=<token>"
# Expected: 302 /spa/reception/stay?roomBookingId=<stay>; spa_session.session_status = 'Completed', outcome_source = 'RECEPTION';
#           truoc gio ket thuc → flash M3-021, khong doi dong nao

# Therapist huy buoi cua minh khi dang dien ra (Q27)
curl -i -b "JSESSIONID=<therapist>" -X POST http://localhost:8080/TheGrandHaven/spa/therapist/session/cancel \
  -d "sessionId=<id>&reasonCode=UNSAFE_TO_PERFORM&note=...&_csrf=<token>"
# Expected: 302 /spa/therapist/schedule; session_status = 'Cancelled', cancelled_by_role = 'THERAPIST', cancel_note bat dau 'v1:';
#           buoi tra phi them folio_line_item am; sau gio ket thuc → flash M3-022

# Le tan dat buoi trong goi (goi C, Q28)
curl -i -b "JSESSIONID=<robert>" -X POST http://localhost:8080/TheGrandHaven/spa/reception/book \
  -d "roomBookingId=<stay>&recipientGuestProfileId=<key>&spaServiceId=1&startTime=<ngay>T15:00&therapistAccountId=<therapist>&mode=INCLUDED&_csrf=<token>"
# Expected: 302 .../stay?roomBookingId=<stay>&booked=<id>&inc=1; is_extra = 0, khong co folio_line_item moi; het han muc → M3-005 / M3-006
```

---

### 15.10. Massage đôi đặt theo cặp (v3.8, Q14)

```bash
# Phong <stay> co it nhat 2 nguoi (vd 1002 va nguoi di cung 1003); Couples Massage spaServiceId = 7 (kiem lai id trong DB)
# Da chay SYNC [S23]
GET  /spa/schedule/slots?spaServiceId=7&date=<ngay>&mode=INCLUDED&stay=<stay>&member=1002&partner=1003
# Expected: 200; muc "Ai se di cung?"; moi khung hien hai therapist "A & B"; gia ghi "cho ca cap"
POST /spa/schedule  spaServiceId=7&slot=<start>|<t1>|<t2>&member=1002&partner=1003&stay=<stay>&_csrf=...
# Expected: 302 /itinerary?stay=<stay>; DB: 2 dong spa_session cung treatment_room_id (Serenity Suite), cung couple_group_id
#           (= session_id dong thu nhat), hai therapist khac nhau; han muc goi giam 2
POST /spa/schedule/paid  ...&paymentMode=ROOM   (goi het buoi / dich vu khong thuoc goi)
# Expected: 2 dong folio_line_item 45.00 "Spa: Couples Massage (couple, 1/2) - session #<id>", tong 90.00
POST /spa/schedule/cancel  sessionId=<buoi cua mot nguoi>&stay=<stay>&_csrf=...
# Expected: ca hai dong 'Cancelled'; tra phi: them hai dong -45.00; lich trinh chi tru 1 luot tu huy
# Phong chi co 1 nguoi chon Couples Massage → M3-026
```


## 16. Bảng tổng hợp phân quyền

Phân quyền theo URL do **`SpaAccessFilter`** thực hiện (§9.1, ADR-M3-010); phân quyền theo dữ liệu (đúng phòng, đúng người nhận, đúng therapist) do **Service** thực hiện bằng truy vấn có điều kiện sở hữu (ADR-M3-003, ADR-M3-007). `MANAGER` là role tên `Admin` trong `resort.sql` (`RoleName.MANAGER → "Admin"`).

| Endpoint                                                                                                                  | `GUEST`                                                                       | `THERAPIST`                                                   | `RECEPTIONIST`                    | `MANAGER` (Admin)                                                                       | Không đăng nhập                                                                    |
| ------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------- | --------------------------------------------------------------- | ----------------------------------- | ----------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- |
| `GET /spa`, `/spa-services`, `/spa-services/detail`, `/spa-lang`                                                  | ✅                                                                              | ✅                                                              | ✅                                  | ✅ (`?embed=admin` cho trang dịch vụ nhúng)                                          | ✅ công khai (khách đang lưu trú thấy thêm thẻ "Buổi trong gói của phòng") |
| `GET /spa/stays`, `/spa/members`                                                                                      | ✅ phòng mình (người đặt hoặc thành viên)                              | ❌ 403 `M3-004`                                               | ❌ 403                              | ⚠️ qua Filter, Service trả `M3-002`                                                  | 302 đăng nhập                                                                       |
| `GET /spa/schedule`, `/start`, `/slots`, `/confirmation`                                                          | ✅ Own — phòng của mình, buổi của người trong phòng                    | ❌ 403                                                          | ❌ 403                              | ⚠️ qua Filter, Service trả `M3-002`                                                  | 302                                                                                    |
| `POST /spa/schedule`, `/spa/schedule/paid`                                                                            | ✅ Own — đặt cho mình **hoặc cho người trong phòng** (`member`) | ❌                                                              | ❌                                  | ⚠️ `M3-002`                                                                           | 302                                                                                    |
| `POST /spa/schedule/reschedule`, `/cancel`                                                                            | ✅ Own — buổi của bất kỳ ai trong phòng mình, còn > 24h                 | ❌                                                              | ❌                                  | ⚠️ `M3-002`                                                                           | 302                                                                                    |
| `GET /spa/therapist/schedule`, `/session`                                                                             | ❌                                                                              | ✅ Own — buổi được phân công, **mọi ngày** (Q20) | ❌                                  | ✅ theo vai trò (Q29): toàn bộ buổi, có audit; `embed=admin` chỉ là khung nhúng | 302                                                                                    |
| `POST /spa/therapist/session-status`                                                                                    | ❌                                                                              | ✅ Own — từ giờ bắt đầu                                   | ❌                                  | ✅ từ giờ kết thúc (audit `AdminSpaSession…`)                                      | 302                                                                                    |
| `POST /spa/therapist/session/cancel`                                                                                    | ❌                                                                              | ✅ Own — buổi của mình, đến hết giờ kết thúc (Q27)    | ❌                                  | ✅ đến hết giờ kết thúc, lý do bắt buộc                                          | 302                                                                                    |
| `POST /spa/therapist/session/correct`                                                                                   | ❌                                                                              | ❌ (Filter cho qua, Servlet trả 403 `M3-004`)                | ❌                                  | ✅ chỉ Admin: hiệu chỉnh kết quả đã đóng, lý do bắt buộc, có audit (Q26)     | 302                                                                                    |
| `GET/POST /spa/reception/**` (tìm phòng, đặt trả phí / trong gói, huỷ, đóng buổi quá giờ, đổi therapist) | ❌                                                                              | ❌                                                              | ✅ Mọi phòng đang `Checked-In` | ✅ (Admin dùng trong Staff Management với `embed=admin`)                              | 302                                                                                    |
| `GET/POST /spa-dev/*`                                                                                                   | Đóng (404) khi `spa.devLogin.enabled = false`; bật chỉ ở máy dev        |                                                                 |                                     |                                                                                           |                                                                                        |

**Chú thích:** ✅ được phép · ❌ bị từ chối · `Own` = chỉ dữ liệu của chính mình / của phòng mình · ⚠️ = Filter cho qua nhưng Service chặn (Manager không đặt spa thay khách). Người chưa đăng nhập được chuyển tới `/auth/login` (hoặc `/spa-dev/login` khi bật đăng nhập thử). Mọi `POST` dưới `/spa/*` còn cần `_csrf` hợp lệ, nếu không → 403 `CSRF`.

### Ma trận truy cập dữ liệu (BR-03)

| Dữ liệu                                                                  | Khách (chính chủ)                      | Thành viên khác cùng phòng                                     | Therapist được phân công                                                       | Therapist khác | Lễ tân | Admin (theo vai trò, Q29)                                                                                                | Bếp     |
| -------------------------------------------------------------------------- | ----------------------------------------- | ------------------------------------------------------------------- | ----------------------------------------------------------------------------------- | --------------- | -------- | ------------------------------------------------------------------------------------------------------------------------- | -------- |
| `health_profile` `PHYSICAL_CONDITION` (đã đồng ý)                 | Module 1 (không qua M3)                  | ❌ (chỉ thấy cờ "thiếu hồ sơ" — đếm hồ sơ đã chia sẻ) | ✅ buổi của mình, **mọi ngày** (Q20)                                     | ❌              | ❌       | ⚠️ ✅ qua workspace Therapist, mỗi lần mở ghi audit `AdminSpaSessionAccessed` (ngoại lệ BR-03 — Q22, GAP-M3-16) | ❌       |
| `health_profile` chưa đồng ý                                         | Module 1                                  | ❌                                                                  | ⚠️ chỉ biết **có tồn tại** (`NOT_CONSENTED`), không thấy nội dung | ❌              | ❌       | ⚠️ như cột Therapist                                                                                                  | ❌       |
| `health_profile` `FOOD_ALLERGY`, `DIETARY_PREFERENCE`                | Module 1                                  | ❌                                                                  | ❌                                                                                  | ❌              | ❌       | ❌                                                                                                                        | Module 4 |
| `spa_session.notes` (đã giải mã)                                     | ❌ (không hiển thị lại sau khi đặt) | ❌                                                                  | ✅                                                                                  | ❌              | ❌       | ⚠️ ✅ qua workspace Therapist (audit)                                                                                   | ❌       |
| `spa_session.cancel_note` (ghi chú riêng khi therapist huỷ, mã hoá) | ❌                                        | ❌                                                                  | ⚠️ chỉ **ghi**; chưa có màn hình đọc lại (GAP-M3-19)                | ❌              | ❌       | ⚠️ chưa có màn hình đọc lại                                                                                      | ❌       |
| Tên khách / người nhận trên lịch                                    | ✅                                        | ✅ (lịch cả phòng kèm tên người dùng liệu trình)          | ✅                                                                                  | ❌              | ✅       | ✅                                                                                                                        | ❌       |
| Giá / phí buổi spa                                                      | ✅                                        | ✅                                                                  | ❌                                                                                  | ❌              | ✅       | ✅                                                                                                                        | ❌       |

> **Admin là ngoại lệ có chủ đích của BR-03:** yêu cầu từ Module 1 (Q22), Module 3 ghi nhận như hiện trạng của code. Mọi lần Admin mở chi tiết buổi đều ghi `audit_log` (`AdminSpaSessionAccessed`, hoặc `AdminSpaSessionCompleted` / `AdminSpaSessionNoShow` khi đánh dấu), truy được bằng Q-V8b (§14.1). Chưa có DPO xác nhận — GAP-M3-16. Từ v3.2 (Q29) Admin vào theo vai trò và mọi hàm ghi của Admin kiểm lại quyền Admin trong SQL; ngoại lệ là cờ `byAdmin` ở màn lễ tân (GAP-M3-17).

---

## 17. AI Prompt Constraints

### 17.1 Constraint Summary Table

| #   | Constraint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | Source (ADR/BR)                                          | Last Verified |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------- | ------------- |
| C1  | Mọi thao tác ghi `spa_session` PHẢI đi qua `SpaBookingEngine`, chạy trong `SpaTransaction.execute`, và khoá đúng thứ tự `room_booking → spa_session (nếu đổi lịch / huỷ) → guest_profile (bỏ qua khi người nhận chỉ có bản khai) → account (therapist) → treatment_room (id tăng dần)` bằng `WITH (UPDLOCK, HOLDLOCK, ROWLOCK)`, rồi kiểm tra lại hạn mức (`PackageCredits`), ca làm và chồng lấn **dưới khoá**. `SQLException` 1205 / 1222 → `M3-007`                                                                                                                | ADR-M3-001, BR-01, D3, Q11, Q15                          | 2026-11-01    |
| C2  | Chồng lấn = `start_time < newEnd AND end_time > newStart`; phiên chiếm chỗ = `Scheduled`. Buổi nằm trọn trong một ca. Therapist: khoảng mới nới thêm `spa.therapist.breakMinutes` ở hai đầu (Q12). Phòng 1 chỗ: Q-OVL-R; phòng đôi *(v3.8)*: Massage đôi đặt theo cặp, phòng phải trống hẳn (`Q-ROOM-OVERLAP-IDS`, `lockAndValidatePair`); `Q-ROOM-OVERLAPS` + `RoomSharing.fits` chỉ còn cho buổi đôi cũ chưa nối cặp. Trùng giờ tính theo **người nhận** (`RecipientKey`). `now` lấy từ `Clock` inject, KHÔNG dùng `SYSDATETIME()` hay `LocalDateTime.now()` trực tiếp                                                                                    | ADR-M3-002, ADR-M3-005, ADR-M3-008, Data BR #6, Q12, Q14 | 2026-11-01    |
| C3  | Chỉ đọc `health_profile` qua Q-HEALTH / Q-HEALTH-UNCONSENTED (bản Admin: `-ADMIN`), nhận `Connection`: join theo `spa_session.recipient_guest_profile_id` **hoặc** `recipient_declaration_id`, có đủ `session_id = ?`, `therapist_account_id = ?` (trừ bản Admin), `session_date = ?` (ngày của chính buổi đó — Q21, therapist xem mọi ngày), `data_category = 'PHYSICAL_CONDITION'`, `is_deleted = 0`; nội dung chỉ khi `consent_given = 1`. CẤM `SELECT *`, CẤM join qua `booking.guest_profile_id`. Audit READ cùng connection                                             | ADR-M3-003, BR-03, Data BR #2, #3, #4, Q21               | 2026-11-01    |
| C4  | `accountId`, `guestProfileId`, vai trò lấy từ `SpaAuth.current()` (session), `therapistAccountId` / người thao tác từ session. `stay` (room_booking) và `member` (`RecipientKey`) là **bộ chọn** do request gửi lên và PHẢI được Service kiểm tra lại (người đặt hoặc thành viên của phòng `Checked-In` → `M3-002`; người nhận thuộc `RoomPeople` → `M3-014`). KHÔNG đọc giá, số tiền, hay id hồ sơ tuỳ ý từ request của khách                                                                                                                             | ADR-M3-007, ADR-M3-006, Q17, Q18                         | 2026-11-01    |
| C5  | Buổi `is_extra = 1` của dịch vụ S chỉ khi S không còn đặt được trong gói (Q6); giá từ `spa_service.price` lưu vào `charge_amount`; `folio_line_item` (`Extra Spa Session`, `M3`) ghi **cùng transaction**; huỷ thì ghi dòng âm. Buổi `is_extra = 0` KHÔNG sinh dòng phí. KHÔNG ghi `payment`, KHÔNG sửa cột tổng của `folio`                                                                                                                                                                                                                                                   | ADR-M3-006, BR-02, BR-07, Q3, Q6, L8, L9                 | 2026-11-01    |
| C6  | `spa_session.notes` mã hoá bằng `SpaCrypto.encrypt()` (định dạng `v1:`, khoá `GH_DATA_KEY`) ở Service trước khi xuống DAO; đọc lại bằng `SpaCrypto.decrypt()`; `SpaCryptoException` → `M3-017` + rollback. KHÔNG log `notes`, `condition_name`, `severity`, lý do huỷ; `audit_log.details` không chứa dữ liệu sức khoẻ; `cancel_note` mã hoá như `notes` và không vào audit (chỉ cờ `hasTherapistNote`)                                                                                                                                                                   | ADR-M3-005, ADR-M3-010, Data BR #5                       | 2026-11-01    |
| C7  | Mọi `UPDATE session_status` là compare-and-set; chỉ dùng chuyển tiếp trong `SpaSessionStatus.canTransitionTo()`; không `DELETE spa_session`; đổi / huỷ của khách chỉ khi `now < start_time − 24h`, lễ tân huỷ không áp 24h nhưng không huỷ buổi đã bắt đầu; therapist đóng buổi chỉ từ giờ bắt đầu, lễ tân / Admin chỉ từ giờ kết thúc (trừ khi `SpaDemoConfig` bật, cùng ngày); KHÔNG có tự đóng buổi (Q26); therapist / Admin huỷ đến hết giờ kết thúc (Q27); sửa buổi đã đóng chỉ bằng hiệu chỉnh của Admin (`canCorrectTo`, bắt buộc lý do) | §6.8, Q10, Q26, Q27, UC14                               | 2026-11-01    |
| C8  | Layer theo ADR-001: Servlet không import `java.sql.*` / Model / DAO; JSP chỉ JSTL/EL + `<c:out>`; SQL chỉ `PreparedStatement`; tên cột snake_case khớp `resort.sql`. Chuỗi hiển thị đi qua `SpaI18n` (`spa.properties` / `spa_en.properties`), mã lỗi qua `SpaMessages` (khoá `error.M3-xxx`)                                                                                                                                                                                                                                                                                                           | ADR-001, ADR-M3-010, Coding-Convention                   | 2026-11-01    |
| C9  | Quyền Admin chỉ có ở cặp method `*ForAdmin` của `TherapistSessionServiceImpl` và màn lễ tân, vào theo vai trò (`embed=admin` chỉ là khung nhúng — Q29) và gọi `requireAdminAccess` trong cùng transaction, MỌI lần đọc / ghi phải có `audit_log` (`AdminSpaSessionAccessed`, `AdminSpaSessionCompleted` / `NoShow`, `AdminSpaOutcomeCorrected`). KHÔNG thêm nhánh "nếu là Admin thì bỏ qua kiểm tra" vào method của therapist / khách. Admin không đặt spa thay khách (`M3-002`)                                                                                           | BR-03 (ngoại lệ Q22), ADR-M3-010                       | 2026-11-01    |
| C10 | Người nhận là `RecipientKey`: số dương = `guest_profile_id`, số âm = −`declaration_id`; đúng một trong hai cột người nhận của `spa_session` được điền (Service bảo đảm; `CK_spa_session_one_recipient` cấm cả hai cùng có giá trị). Không khoá `guest_profile` cho khách chỉ có bản khai. Tư cách thành viên chỉ do `RoomPeople` / `RoomBookingDao` quyết định, hạn mức dùng chung cả phòng                                                                                                                                                                         | ADR-M3-007, Q18, Q19, Q20                                | 2026-11-01    |
| C11 | Mọi URL dưới `/spa/*` đi qua `SpaAccessFilter` (rule theo tiền tố, cụ thể trước); mọi `POST` có `_csrf` hợp lệ (`SpaCsrf`), nếu không → 403 `CSRF`. Thêm URL mới ⇒ thêm rule và test `SpaAccessFilterTest`. Trang `/spa/*` có `Cache-Control: no-store`; chỉ `embed=admin` được nhúng khung cùng nguồn                                                                                                                                                                                                                                                                               | ADR-M3-010, L20                                          | 2026-11-01    |
| C12 | KHÔNG thêm tự động đóng hoặc tự huỷ buổi: buổi quá giờ kết thúc vẫn `Scheduled` cho tới khi therapist, lễ tân hoặc Admin đóng (Q26); khoá tài khoản therapist chỉ cảnh báo, không tự huỷ / giao lại buổi (Q27)                                                                                                                                                                                                                                                                                                                                                                                     | Q26, Q27, BR-02                                          | 2026-11-03    |

> ⚠️ **`Last Verified` > 2 sprints → constraint cần được re-verify trước khi inject.** Bảng này được đối chiếu với code ở commit `2bd0764` (01/11/2026); C6, C7, C9, C12 và mục 7, 9, 12 của khối chèn đối chiếu lại ngày 2026-11-03 (v3.2).

### 17.2 Constraint Injection Block

```
[CONSTRAINT BLOCK — Module 3: Spa & Therapy Scheduling Engine]
Theo TDS GRANDHAVEN-M3-IMP-003 va ADR-001, ADR-M3-001…010:

1. Moi thao tac ghi spa_session PHAI di qua SpaBookingEngine trong SpaTransaction.execute: BEGIN TRAN, SET LOCK_TIMEOUT tu cau hinh,
   khoa UPDLOCK/HOLDLOCK/ROWLOCK theo thu tu room_booking → spa_session (neu doi lich / huy) → guest_profile (bo qua neu nguoi nhan chi
   co ban khai) → account (therapist) → treatment_room (id tang dan), roi kiem tra lai han muc (PackageCredits), ca lam va chong lan
   DUOI khoa. Loi 1205/1222 → M3-007.
2. Chong lan: start_time < newEnd AND end_time > newStart. Therapist: newStart - nghi, newEnd + nghi (spa.therapist.breakMinutes,
   mac dinh 15 — Q12). Phien chiem cho: 'Scheduled'. Buoi nam tron trong mot ca (09:00–13:30, 13:00–17:30, 17:00–22:00).
   Phong 1 cho: khong chong lan. Massage doi (v3.8): dat theo CAP - 2 nguoi khac nhau cung phong villa, 2 therapist
   khac nhau, mot phong doi TRONG HAN, 2 dong spa_session cung couple_group_id, tru 2 buoi goi, gia ca cap chia doi; huy /
   doi lich mot nguoi = ca cap (SpaBookingEngine.lockAndValidatePair / insertPair / reschedulePair / cancel). Trung gio tinh theo
   nguoi nhan (RecipientKey). now tu Clock inject.
3. Chi doc health_profile qua Q-HEALTH / Q-HEALTH-UNCONSENTED (ban Admin: -ADMIN), truyen Connection, ghi audit READ cung transaction.
   Theo recipient_guest_profile_id HOAC recipient_declaration_id, therapist_account_id, session_date cua chinh buoi do (Q20),
   PHYSICAL_CONDITION, is_deleted = 0; noi dung chi khi consent_given = 1. CAM SELECT *. CAM join qua booking.guest_profile_id.
4. accountId / guestProfileId / vai tro lay tu SpaAuth.current() (session). stay va member la bo chon tu request, Service PHAI kiem tra
   lai (M3-002 / M3-014). KHONG doc gia, so tien, id ho so tu request. Gia lay tu spa_service.price, luu charge_amount.
5. is_extra = 1 cua dich vu S chi khi S KHONG con dat duoc trong goi (thuoc goi + con quota S + phong con buoi → M3-018). folio_line_item
   ('Extra Spa Session', 'M3') ghi CUNG transaction; huy → dong am. is_extra = 0: KHONG ghi phi. KHONG ghi payment. KHONG UPDATE cot tong
   cua folio.
6. notes ma hoa bang SpaCrypto.encrypt (v1:, GH_DATA_KEY) o Service. SpaCryptoException → M3-017 + rollback. KHONG log notes /
   condition_name / severity / ly do huy.
7. UPDATE session_status la compare-and-set theo SpaSessionStatus.canTransitionTo(). KHONG DELETE spa_session.
   Khach doi / huy chi khi now < start_time - 24h (M3-008). Le tan huy khong ap 24h. Therapist dong buoi tu gio bat dau (Completed: qua 50% thoi luong, M3-023), le tan / Admin tu gio ket thuc (M3-021); KHONG co tu dong dong buoi. Therapist / Admin huy den het gio ket thuc (M3-022).
8. Tuan thu ADR-001: Servlet → Service (interface) → DAO (interface) → Model. JSP chi JSTL/EL + <c:out>. SQL chi PreparedStatement,
   cot snake_case khop resort.sql. Chuoi hien thi qua SpaI18n, ma loi qua SpaMessages.
9. Quyen Admin theo vai tro (embed=admin chi la khung nhung) qua cap method *ForAdmin / hieu chinh / huy, kiem lai requireAdminAccess trong cung transaction, MOI lan co audit_log. KHONG them nhanh bo qua kiem tra cho Admin.
10. Nguoi nhan = RecipientKey (duong = guest_profile_id, am = -declaration_id); dung mot trong hai cot nguoi nhan duoc dien.
    Thanh vien phong chi do RoomPeople quyet dinh; han muc dung chung ca phong.
11. Moi URL /spa/* qua SpaAccessFilter; moi POST co _csrf hop le. Them URL → them rule va test.
12. KHONG them tu dong dong / tu huy buoi: buoi qua gio ket thuc van Scheduled cho toi khi co nguoi dong (Q26).

[CONTEXT BLOCK]
- Bounded Context: Spa & Therapy Operations
- Data Classification: Sensitive-PII (PHYSICAL_CONDITION, ghi chu suc khoe)
- Compliance: ND 356/2025, GDPR Art. 5.1(c), 7, 32
- Existing interfaces: §8.1 Service Interface + §8.2 DAO Interface + §8.3 DTO + §8.4 ha tang
- Error codes: §10 (M3-001 … M3-020, CSRF; M3-012, -013, -015, -016 da bo)
- Auth matrix: §16
- Tests phai pass: §13 + GRANDHAVEN-M3-TDD-003

[TASK BLOCK]
Implement {method / class} thoa man constraints tren.
Output phai dung chu ky §8. Khong tao class, method, cot DB, ma loi nao khong co trong TDS.
Tests phai cover cac TC lien quan o §13.
```

### 17.3 Constraint Quality Checklist

- [X] Mỗi constraint truy vết về ADR hoặc BR cụ thể (cột Source §17.1)
- [X] Không có constraint generic
- [X] `Last Verified` ≤ 2 sprints (2026-11-01)
- [X] Constraint block có ≥ 3 constraint cụ thể (11)
- [X] Constraint block tham chiếu §8 Interface
- [X] Constraint block tham chiếu §16 Auth Matrix

### 17.4 Anti-Pattern Detection

| AP-ID     | Anti-Pattern          | Dấu hiệu trong code Module 3                                                                                                                                                                                                                                                                                     | Hành động                                 |
| --------- | --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------- |
| AP-AI-001 | Unconstrained Gen     | `INSERT INTO spa_session` ngoài `SpaSessionDaoImpl`; kiểm tra rảnh rồi ghi mà không khoá                                                                                                                                                                                                                | Reject — inject lại C1                     |
| AP-AI-003 | Implicit Decision     | Tự thêm retry vòng lặp khi deadlock; tự đổi therapist khi người khách chọn đã bận; tự tạo `folio`; tự thu tiền / ghi `payment`                                                                                                                                                               | Reject — trái ADR-M3-001 / ADR-M3-006 / Q3 |
| AP-AI-005 | Hallucinated Contract | Gọi `BookingDao.findCurrentBooking()`, `SpaSessionService.createBooking()`, `PaymentGatewayClient`, trạng thái `Pending Payment` trong code mới, cột `gateway_txn_ref` / `hold_expires_at` ghi từ code mới, `CsrfFilter` cho `/spa/*`, `EncryptionUtil.encrypt()` để mã hoá `notes` | Reject — dùng đúng §8 và §5.2         |
| AP-M3-001 | Health leak           | `SELECT *` hoặc `notes_encrypted` xuất hiện trong DAO ngoài Q-HEALTH; join qua `booking.guest_profile_id`; đọc nội dung bản ghi chưa đồng ý                                                                                                                                                      | Reject — C3                                 |
| AP-M3-002 | Trust client          | `request.getParameter("price")`, `"amount"`, `"guestProfileId"`; dùng `stay` / `member` mà không để Service kiểm tra lại                                                                                                                                                                          | Reject — C4                                 |
| AP-M3-003 | Recipient shortcut    | Chỉ dùng `recipient_guest_profile_id` và bỏ `recipient_declaration_id`; truyền `declaration_id` dương như hồ sơ; khoá `guest_profile` cho khách chỉ có tên                                                                                                                                  | Reject — C10                                |
| AP-M3-004 | Admin bypass          | Thêm `if (user.isManager()) skip …` trong method của khách hoặc therapist; Admin ghi / đọc mà không có `audit_log`                                                                                                                                                                                   | Reject — C9                                 |
| AP-M3-005 | Unfiltered URL        | Servlet mới dưới `/spa/` không có rule trong `SpaAccessFilter`; form `POST` không có `_csrf`; chuỗi tiếng Việt cứng trong JSP thay vì `SpaI18n`                                                                                                                                              | Reject — C8, C11                            |

---

## PHỤ LỤC

### A. Glossary

| Thuật ngữ                                            | Định nghĩa                                                                                                                                                                                                                                                                                                                                                                                                                       |
| ------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Phiên chiếm chỗ                                     | `spa_session` đang giữ khung giờ của therapist, phòng và người nhận: trạng thái `Scheduled`                                                                                                                                                                                                                                                                                                                          |
| Người nhận (recipient) / người dùng liệu trình | Người được trị liệu trong buổi đó: tài khoản khách (`guest_profile_id`) hoặc khách chỉ có tên trong bản khai lưu trú (`declaration_id`). Có thể khác người đặt phòng và người thao tác (D2, Q18)                                                                                                                                                                                               |
| `RecipientKey`                                       | Khoá số gọn của người nhận trong code và URL (`member`, `recipientGuestProfileId`): dương = `guest_profile_id`, âm = −`declaration_id`, 0 / vắng = chính khách đang đăng nhập                                                                                                                                                                                                                            |
| Bản khai lưu trú                                    | `residence_declaration` của Module 2: danh sách người ở phòng do khách / lễ tân khai khi check-in; khách có tên mà không có tài khoản vẫn nhận được buổi spa (Q20)                                                                                                                                                                                                                                         |
| `RoomPeople`                                         | Tập người ở phòng theo thứ tự: người đặt phòng → thành viên có tài khoản → khách chỉ có tên. Nguồn duy nhất quyết định "người này có ở phòng không" (`M3-014`)                                                                                                                                                                                                                                 |
| Người đặt lịch (Q25)                              | Người đứng ra đặt một buổi spa. Từ v3.7 khách không còn chọn: mặc định là chính khách đang đăng nhập nếu họ ở phòng / gói đó, còn không thì không gắn người nào (vẫn ghi tài khoản đã bấm đặt); lễ tân đặt thì là "Lễ tân <tên>". Khác "người đặt phòng" (người đặt booking villa) và khác "người dùng liệu trình" (người được trị liệu). Lưu ở `spa_session.booked_by_*` |
| Phòng đang lưu trú (`stay`)                      | Một dòng `room_booking` ở trạng thái `Checked-In`; tham số `stay` chọn phòng khi tài khoản có nhiều phòng (Q17, `M3-019`)                                                                                                                                                                                                                                                                                      |
| Buổi trong gói / credit phòng                       | Số buổi spa gói retreat cho cả phòng, tính bởi `PackageCredits` từ `package_spa_inclusion` (phạm vi, nhóm lựa chọn, `max_guests`), số khách, số đêm và `covered_guests`; dùng chung cho mọi người trong phòng (D3, Q15)                                                                                                                                                                              |
| Phạm vi hạn mức (`quantity_scope`)                | `PER_STAY` (cố định cả lần đặt), `PER_GUEST_STAY` (nhân số khách), `PER_GUEST_NIGHT` (nhân số khách và số đêm, giới hạn bởi `covered_guests`)                                                                                                                                                                                                                                                           |
| Nhóm lựa chọn (`choice_group`)                    | Các dòng gói thay thế nhau, chỉ tính một hạn mức chung cho cả nhóm (lấy giá trị lớn nhất)                                                                                                                                                                                                                                                                                                                           |
| `covered_guests`                                     | Số khách tối đa được hưởng quyền lợi theo khách theo đêm của một hạng villa (`spa_villa_guest_allowance`, mặc định 2, Presidential 4)                                                                                                                                                                                                                                                                         |
| Buổi trả phí (buổi ngoài gói)                    | `is_extra = 1` — đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (Q6), bởi khách (UC11 mở rộng) hoặc lễ tân (UC15); luôn có dòng phí                                                                                                                                                                                                                               |
| ROOM / PAY_AT_USE                                      | Cộng vào folio của phòng, Module 5 thu khi check-out / khách trả tại quầy khi dùng dịch vụ, Module 5 thu. Module 3 chỉ ghi dòng phí ở cả hai chế độ                                                                                                                                                                                                                                                              |
| Dòng phí âm                                         | `folio_line_item` có `amount < 0` triệt tiêu dòng phí khi huỷ buổi trả phí                                                                                                                                                                                                                                                                                                                                             |
| Đóng bởi (`outcome_*`)                            | Người đã ghi `Completed` / `No-Show` cho buổi: `THERAPIST`, `RECEPTION` hoặc `ADMIN`, kèm giờ đóng; không có nguồn tự động (Q26)                                                                                                                                                                                                                                                                          |
| Buổi quá giờ chưa đóng                           | Buổi `Scheduled` có `end_time <= now`; vẫn chiếm chỗ và chặn check-out, được nhắc ở trang lễ tân, không tự đóng (Q26)                                                                                                                                                                                                                                                                                         |
| Hiệu chỉnh kết quả                                 | Admin sửa buổi đã `Completed` / `No-Show` thành trạng thái khác (gồm `Cancelled`), bắt buộc lý do, có audit `AdminSpaOutcomeCorrected` (Q26)                                                                                                                                                                                                                                                                   |
| Mã lý do huỷ (`cancel_reason_code`)               | `GUEST_REQUEST`, `THERAPIST_UNAVAILABLE`, `UNSAFE_TO_PERFORM`, `OPERATIONAL_ISSUE`, `OUTCOME_CORRECTION` (chỉ do hiệu chỉnh của Admin), `OTHER`; khách chỉ thấy nhãn trung tính (Q27)                                                                                                                                                                                                                          |
| Phòng đôi                                           | Phòng trị liệu `capacity ≥ 2` (Serenity Suite). *(v3.8)* Chỉ nhận **một cặp Massage đôi** đặt cùng lúc (ADR-M3-008, sửa đổi v3.8); bản v3.0–v3.7 ghép hai buổi cùng dịch vụ, cùng giờ, cùng `room_booking`                                                                                                                                                                                                                                                                                     |
| Cặp Massage đôi (`couple_group_id`) | Hai dòng `spa_session` của một lần đặt Couples Massage: hai người khác nhau cùng phòng villa, hai therapist, cùng phòng đôi và giờ; `couple_group_id` = `session_id` dòng thứ nhất (SYNC `[S23]`) |
| Ca làm                                                | Một dòng `therapist_schedule`; 3 ca / ngày 09:00–13:30, 13:00–17:30, 17:00–22:00 (Q11)                                                                                                                                                                                                                                                                                                                                      |
| Ngày đặt được cuối (`lastSpaDay`)             | `max(check_in_date, check_out_date − 1)`; ngày check-out không đặt được (Q16)                                                                                                                                                                                                                                                                                                                                             |
| `embed=admin`                                        | Cờ trên URL cho trang Staff Management của Admin nhúng màn hình spa dưới dạng iframe cùng nguồn: đặt `X-Frame-Options: SAMEORIGIN` + CSP `frame-ancestors 'self'` và giữ cờ trong URL chuyển hướng. Từ v3.2 **không** quyết định quyền Admin — quyền theo vai trò (Q22, Q29)                                                                                                                  |
| Flash (`SpaFlash`)                                   | Thông báo ngắn đặt trong session, hiển thị một lần sau redirect (Post-Redirect-Get)                                                                                                                                                                                                                                                                                                                                        |
| Khối `SYNC`                                         | Đoạn lệnh trong `resort.sql` đánh số `[S9]`…`[S23]` thêm / sửa cấu trúc dùng chung theo cách chạy lại được nhiều lần                                                                                                                                                                                                                                                                                      |
| UPDLOCK                                                | Khoá cập nhật của SQL Server: nhiều người đọc được, chỉ một người giữ được để ghi                                                                                                                                                                                                                                                                                                                             |
| CAS                                                    | Compare-and-set: `UPDATE ... WHERE status = <giá trị cũ>`, 0 dòng nghĩa là đã có người đổi trước                                                                                                                                                                                                                                                                                                                   |
| Red Gate                                               | Bước xác minh test thật sự kiểm tra: test phải đỏ trước khi implement và khi cố tình làm hỏng code                                                                                                                                                                                                                                                                                                                  |

### B. Tài liệu tham chiếu

| Document                                                              | Path                                                                                                                                                                                                                                          |
| --------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Use Case Specification                                                | `02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md`                                                                                                                                                         |
| Đề bài                                                             | `02-Requirement/Docs-Requirement/ISP392-HOS-04.md`                                                                                                                                                                                          |
| Business Rules                                                        | `02-Requirement/Docs-Requirement/Business_Rules.md`                                                                                                                                                                                         |
| SRS                                                                   | `02-Requirement/Docs-Requirement/[G4]Document_SRS ISP392.md`                                                                                                                                                                                |
| Activity Diagram Module 3                                             | `02-Requirement/Activity Diagram/AD_Module3/AD_Module3.1_Select_Treatment_Slot.drawio` … `AD_Module3.7_Book_Extra_Spa_Folio.drawio`                                                                                                      |
| Workflow                                                              | `02-Requirement/Workflows/WF03_Spa_Therapy_Scheduling.puml`                                                                                                                                                                                 |
| Screen Flow                                                           | `02-Requirement/Screen Flow/Screen Flow (1).drawio`                                                                                                                                                                                         |
| Figma                                                                 | `03-Design/figma-export/11-spa-service.html`, `12-spa-service-details.html`, `21-spa-booking.html`, `22-time-slot-selection.html`, `23-spa-booking-confirmation.html`, `35-therapist-dashboard.html`, `36-session-details.html` |
| Schema                                                                | `03-Design/Database/resort.sql` (các khối `SYNC` [S9], [S10], [S14], [S15], [S16], [S19], [S20], [S21], [S22], [S23] liên quan Module 3)                                                                                                      |
| ADR-001                                                               | `03-Design/ADR-001_MVC-Pattern.md`                                                                                                                                                                                                          |
| Coding Convention                                                     | `03-Design/Coding-Convention.md`                                                                                                                                                                                                            |
| EDS template                                                          | `00-Policy/PHASE-3_TDS.md`                                                                                                                                                                                                                  |
| Code Module 3 (nguồn sự thật của bản này)                       | `05-Development/TheGrandHeaven-Merged/` — `controller/spa/`, `spa/support/`, `service/impl/Spa*`, `dao/impl/Spa*`, `web/views/spa/`, `test/` (commit `2bd0764`)                                                              |
| Module 1 TDS (hạ tầng chung, `HealthProfileDao`)                  | `04-Implement/Module 1 Specificate/GRANDHAVEN-M1-IMP-001/`                                                                                                                                                                                  |
| Module 2 TDS (`room_booking_member`, `RoomBookingDao`, Itinerary) | `04-Implement/Module 2 Specificate/GRANDHAVEN-M2-IMP-001/`                                                                                                                                                                                  |
| Module 5 TDS (tính tiền, chặn check-out)                           | `04-Implement/Module 5 Specificate/GRANDHAVEN-M5-IMP-001/`                                                                                                                                                                                  |
| Bản trước (lịch sử, giữ nguyên, không dùng để code)        | `04-Implement/Module 3 Specificate/GRANDHAVEN-M3-IMP-001/`, `GRANDHAVEN-M3-IMP-002/`                                                                                                                                                      |
| Test Specification                                                    | `GRANDHAVEN-M3-TDD-003_Test-Specification.md` (cùng thư mục)                                                                                                                                                                             |

---

*EDS v2.1 — Tích hợp CASE 2.0 AI Prompt Constraints (§17).*
