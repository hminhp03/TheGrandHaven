# Module 6 — Bộ Kiểm Thử Tự Động (Housekeeping & Maintenance)

Tài liệu kiểm thử và hướng dẫn thực thi cho **Module 6: Buồng phòng, Minibar, Giặt là & Bảo trì**.

---

## 1. Tổng quan & Ma trận truy vết (Traceability Matrix)

| Test Case ID | Tên ca kiểm thử | Use Case | Business Rule | File kiểm thử |
| :--- | :--- | :--- | :--- | :--- |
| **TC-M6-001** | Ưu tiên phòng khách đến trong ngày (Arrival Today) đạt mức HIGH, xếp vào hàng chờ QUEUE | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-002** | Phòng bẩn không có khách đến ngay xếp mức ưu tiên MEDIUM | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-003** | Phòng đang lưu trú (Occupied) tạo tác vụ STAYOVER_SERVICE, ưu tiên LOW, định mức 20 phút | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-004** | Tác vụ đang dọn (IN_PROGRESS) của tài khoản hiện tại hiển thị ở tab MY_TASKS | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-005** | Phòng có sự cố kỹ thuật mở hoặc trạng thái OOO/OOS tự động chuyển sang tab LOCKED | UC26, UC29 | BR-08, BR-09 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-006** | Phòng đang chờ khách trả (DEPARTURE) chuyển vào tab WAITING_CHECKOUT | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-007** | Dọn phòng Spa (SPA_ROOM_RESET) ưu tiên LOW, định mức 15 phút, tính hạn theo giờ trị liệu | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-008** | Thuật toán so sánh thứ tự ưu tiên (MY_TASKS < QUEUE < WAITING_CHECKOUT < LOCKED) | UC26 | BR-08 | `CleaningPriorityCalculatorTest.java` |
| **TC-M6-009** | Danh mục kiểm tra vệ sinh phòng khách trả (DEPARTURE_CLEAN) đủ 7 hạng mục bắt buộc | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-010** | Danh mục vệ sinh phòng đang ở (STAYOVER_SERVICE) gồm 6 hạng mục (bỏ kiểm tra thiết bị) | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-011** | Danh mục vệ sinh sau bảo trì (POST_MAINTENANCE_CLEAN) gồm 6 mục (bỏ kiểm kê minibar) | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-012** | Danh mục vệ sinh phòng Spa (SPA_ROOM_RESET) gồm 5 mục có khử khuẩn giường trị liệu | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-013** | Hàm `missing()` phát hiện chính xác các mục còn thiếu, ngăn hoàn thành tác vụ sớm | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-014** | Kiểm tra tính hợp lệ của mã checklist (chấp nhận mã chuẩn, từ chối token lạ) | UC27 | BR-11 | `CleaningChecklistTest.java` |
| **TC-M6-015** | Ánh xạ mức độ sự cố sang tác động phòng (CRITICAL/MAJOR -> OOO, MINOR -> OOS) | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-016** | Hoãn khóa phòng tự động khi phòng đang có khách ở (OCCUPIED / DEPARTURE) | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-017** | Khóa phòng trống hoặc sắp đến thành OUT_OF_ORDER khi gặp sự cố nghiêm trọng | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-018** | Khóa phòng trống thành OUT_OF_SERVICE khi gặp sự cố nhẹ | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-019** | Leo thang trạng thái phòng từ OOS lên OOO khi phát hiện thêm sự cố nghiêm trọng | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-020** | Hạ cấp phòng từ OOO xuống OOS khi xử lý xong sự cố nặng nhưng vẫn còn sự cố nhẹ | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-021** | Mở khóa phòng về EXPECTED_ARRIVAL (nếu có khách đến) hoặc VACANT khi hết sự cố | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-022** | Giữ nguyên trạng thái phòng khi không có sự cố nào cần xử lý | UC29 | BR-09 | `MaintenanceImpactAndLockPolicyTest.java` |
| **TC-M6-023** | Tính tiền tiêu thụ Minibar theo đơn giá resort và tự động sinh dòng Folio_Line_Item | UC28 | BR-02, BR-07, BR-10 | `ConsumptionCalculationTest.java` |
| **TC-M6-024** | Biểu giá giặt là chuẩn (Tiêu chuẩn 24h vs Hỏa tốc 4h cho 3 loại dịch vụ) | UC30 | BR-07, BR-10 | `ConsumptionCalculationTest.java` |
| **TC-M6-025** | Tính tổng phí giặt là theo số lượng đồ và xác định hạn trả đồ (+4h vs +24h) | UC30 | BR-07, BR-10 | `ConsumptionCalculationTest.java` |
| **TC-M6-026** | Kiểm tra các giới hạn an toàn nhập liệu (tối đa 30 dòng minibar, tối đa 200 món đồ) | UC28, UC30 | BR-10 | `ConsumptionCalculationTest.java` |
| **TC-M6-027** | Định mức thời gian dọn phòng (Departure 45m, Stayover 20m, Maintenance 60m, Spa 15m) | UC26 | BR-08 | `HousekeepingPolicyTest.java` |
| **TC-M6-028** | Cấu hình mặc định cho Night Audit (00:00), Múi giờ Asia/Ho_Chi_Minh, Khóa 5000ms | UC26 | Data BR #12 | `HousekeepingPolicyTest.java` |
| **TC-M6-029** | Kiểm tra tính năng ghi đè cấu hình HousekeepingPolicy từ file cấu hình | UC26 | BR-08 | `HousekeepingPolicyTest.java` |
| **TC-M6-030** | Từ chối cấu hình null hoặc giá trị số âm/không hợp lệ | UC26 | BR-08 | `HousekeepingPolicyTest.java` |
| **TC-M6-031** | Cờ bỏ qua dọn phòng (skippedCleaningToday) khi khách yêu cầu riêng tư | UC26 | BR-08 | `HousekeepingSecurityAndAccessTest.java` |
| **TC-M6-032** | Phân biệt chính xác loại phí Folio: "Minibar Consumption" vs "Laundry Service" | UC28, UC30 | BR-07 | `HousekeepingSecurityAndAccessTest.java` |
| **TC-M6-033** | Chặn các tham số tiền tệ từ client (MoneyParameterGuard) chống giả mạo đơn giá | UC28, UC30 | BR-02, BR-10 | `HousekeepingSecurityAndAccessTest.java` |
| **TC-M6-034** | Phân quyền vai trò HousekeepingActor (HOUSEKEEPER, ADMIN, MAINTENANCE) | UC26-UC30 | BR-03 | `HousekeepingSecurityAndAccessTest.java` |
| **TC-M6-035** | Xác thực định danh giao dịch UUID bảo đảm tính Idempotent chống ghi nhận trùng | UC28, UC30 | BR-10 | `HousekeepingSecurityAndAccessTest.java` |

---

## 2. Hướng dẫn chạy kiểm thử

### Cách 1: Chạy trực tiếp qua PowerShell script (Khuyên dùng)

Từ thư mục gốc của project:

```powershell
./05-Development/TheGrandHeaven-Merged/test/run-module6-tests.ps1
```

Script sẽ tự động:
1. Xác định JDK 17 và thư viện runtime.
2. Biên dịch toàn bộ mã nguồn Module 6 và bộ test.
3. Thực thi 35 bài kiểm tra hồi quy tự động.
4. Xuất kết quả chi tiết từng ca kiểm thử với trạng thái `[PASS]` / `[FAIL]`.

### Cách 2: Biên dịch qua NetBeans Ant

Từ thư mục `05-Development/TheGrandHeaven-Merged`:

```powershell
& "C:\Program Files\NetBeans-17\netbeans\extide\ant\bin\ant.bat" compile-test
```

