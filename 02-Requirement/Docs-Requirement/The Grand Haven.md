## THIẾT KẾ & BẢN VẼ UML ACTIVITY DIAGRAM

Dự án: The Grand Haven - Hệ Thống Quản Lý Khu Nghỉ Dưỡng & Spa Trị Liệu

Mã dự án: SWP391-HOS-03

Môn học: SWP391 (FPT University)

Giảng viên hướng dẫn: ManhNC5@fpt.edu.vn

Quy mô nhóm: 5 Sinh viên (Phân rã 5 Modules Full-stack: DB -> DAO -> Controller -> UI)

## 1. TỔNG QUAN HỆ THỐNG VÀ NGUYÊN TẮC THIẾT KẾ

## 1.1. Bối cảnh nghiệp vụ & Thách thức đặc thù

Khác với khách sạn thông thường (Property Management System - PMS truyền thống), The Grand Haven vận hành theo mô hình khu nghỉ dưỡng chăm sóc sức khỏe & trị liệu trọn gói (Wellness Retreat). Khách hàng không chỉ đặt phòng mà đặt Gói Trị Liệu (Retreat Package) bao gồm:

- 1. Lưu trú (Villa Accommodation): Quản lý gán buồng phòng vật lý, trạng thái phòng và tuân thủ Luật Cư trú 2020 (báo cáo lưu trú).

- 2. Trị liệu Spa (Spa & Therapy): Điều phối lịch điều trị phức tạp, cần giải quyết bài toán đồng thời 2 chiều: Kỹ thuật viên (Therapist) VÀ Phòng trị liệu (Treatment Room) không bị trùng lịch (2-Dimensional Double-Booking Prevention).

- 3. Ẩm thực Dinh dưỡng (Dietary F&B): Chuẩn bị suất ăn theo thực đơn ăn kiêng/chữa lành, cảnh báo dị ứng nghiêm ngặt nhưng phải đảm bảo nguyên tắc giảm thiểu dữ liệu (Data Minimization).

- 4. Bảo mật dữ liệu y tế nhạy cảm: Tuân thủ Nghị định 356/2025/NĐ-CP về bảo vệ dữ liệu cá nhân (chấp thuận tường minh Explicit Consent, mã hóa dữ liệu nhạy cảm, quyền được xóa bỏ dữ liệu Right to Deletion).

- 5. Kế toán Folio tập trung: Mọi chi phí phát sinh ngoài gói (Extra Spa, A-la-carte F&B) được đẩy về tài khoản phòng (Guest Folio) theo chuẩn AHLEI, quyết toán tập trung khi Check-out (Consolidated Billing Constraint).

## 1.2. Chuẩn ký hiệu UML Activity Diagram được sử dụng

Các biểu đồ được thiết kế theo chuẩn UML 2.5 với cấu trúc Phân làn (Swimlanes / Partitions) để phân định trách nhiệm rõ ràng giữa Người dùng (Actors), Tầng Điều khiển / Xử lý (System Controller / Engine), và Cơ sở dữ liệu / Bên thứ ba (Database / External APIs):

- Initial Node (((●))): Điểm khởi đầu luồng hành động.

- Action Node ([Action]): Tác vụ đơn lẻ thực hiện bởi Actor hoặc System.

- Decision / Merge Node ({Condition?}): Điểm rẽ nhánh điều kiện hoặc hợp nhất luồng.

- Fork / Join Bar (===): Phân nhánh song song (đồng thời) hoặc hội tụ đồng bộ.

- Activity Final Node (((⨂))): Điểm kết thúc của tiến trình.

## 2. BIỂU ĐỒ TỔNG THỂ (DIAGRAM 0): TOÀN TRÌNH KHÁCH HÀNG & VẬN HÀNH (END-TO-END RESORT JOURNEY)


Biểu đồ này phản ánh bức tranh toàn cảnh xuyên suốt từ trước khi khách đến, trong quá trình lưu trú trị liệu, cho đến khi hoàn tất thanh toán rời đi.

## 3. BIỂU ĐỒ MODULE 1 (STUDENT 1): ĐĂNG KÝ, THU THẬP HỒ SƠ SỨC KHỎE NHẠY CẢM & QUYỀN XÓA DỮ LIỆU

Mã Use Case: UC01, UC02, UC05

Căn cứ pháp lý cốt lõi: Nghị định 356/2025/NĐ-CP (Điều 4 & Điều 6)

- Tuyệt đối KHÔNG tích sẵn checkbox đồng ý (No default checked boxes).

- Dữ liệu y tế (dị ứng nghiêm trọng, đau cột sống, tiểu đường...) phải được mã hóa lưu trữ (Encrypted at rest).

- Quyền rút lại chấp thuận và xóa dữ liệu vĩnh viễn (Right to Deletion).

## 4. BIỂU ĐỒ MODULE 2 (STUDENT 2): ĐẶT GÓI RETREAT PACKAGE & CHECK-IN GÁN VILLA (LUẬT CƯ TRÚ 2020)

Mã Use Case: UC06, UC07, UC08, UC09, UC10

Ràng buộc pháp lý & nghiệp vụ:

- Phân loại gói chuẩn Global Wellness Institute (GWI): Detoxification, Mindfulness, Yoga Rejuvenation.

- Đặt cọc qua Payment Gateway Sandbox (VNPay / Stripe).

- Khi Check-in: Thu thập định danh CCCD/Hộ chiếu lưu trữ mã hóa phục vụ khai báo lưu trú theo Luật Cư trú 2020.

- Quản lý trạng thái Villa vật lý: Available -> Occupied -> Maintenance.

## 5. BIỂU ĐỒ MODULE 3 (STUDENT 3 - CORE 1): BỘ ĐIỀU PHỐI SPA & KHÓA TRÙNG LỊCH 2 CHIỀU (2-DIMENSIONAL DOUBLE-BOOKING ENGINE)

Mã Use Case: UC11, UC12, UC13, UC14, UC15

Ràng buộc cốt lõi (Business Rule 1 & 3):

- Khóa đồng thời 2 chiều: Một buổi Spa chỉ hợp lệ khi cả Kỹ thuật viên (Therapist) VÀ Phòng trị liệu (Treatment Room) đều rảnh trong khung giờ yêu cầu. Giao dịch Database phải dùng cơ chế Khóa bi quan (Pessimistic Lock / SERIALIZABLE Transaction) để tránh Race Condition.


- Giảm thiểu dữ liệu (Data Minimization): Kỹ thuật viên CHỈ được đọc ghi chú sức khỏe thể chất (chấn thương, thoái hóa cột sống, tiền sử phẫu thuật), không được xem bệnh lý nhạy cảm khác hay hóa đơn tài chính.

## 6. BIỂU ĐỒ MODULE 4 (STUDENT 4 - CORE 2): QUẢN LÝ DINH DƯỠNG F&B & BẢO VỆ DỮ LIỆU TỐI THIỂU (DATA MINIMIZATION)

Mã Use Case: UC16, UC17, UC18, UC19, UC20

Ràng buộc cốt lõi (Business Rule 3):

- Nguyên tắc Giảm thiểu Dữ liệu (Data Minimization): Đầu bếp CHỈ được xem dị ứng thực phẩm (dị ứng đậu phộng, kiêng bơ sữa, ăn chay trường) để chuẩn bị món an toàn. Đầu bếp TUYỆT ĐỐI KHÔNG được truy cập lịch sử bệnh án thể chất (chấn thương, bệnh lý riêng tư) hay số phòng/thông tin cá nhân nhạy cảm.

## 7. BIỂU ĐỒ MODULE 5 (STUDENT 5): QUYẾT TOÁN FOLIO TẬP TRUNG (CONSOLIDATED CHECKOUT) & GIẢI PHÓNG BUỒNG PHÒNG

Mã Use Case: UC21, UC22, UC23, UC24, UC25

Ràng buộc cốt lõi (Business Rule 2 & AHLEI Standards):

- Ràng buộc Quyết toán Tập trung (Consolidated Billing Constraint): Khách KHÔNG THỂ Check-out nếu vẫn còn các đơn hàng Spa hoặc F&B đang ở trạng thái chưa hoàn tất / chưa ghi nhận thanh toán dứt điểm.

- Hóa đơn hợp nhất bao gồm: Chi phí gói còn lại + Phụ thu Spa ngoài gói + Đồ uống/món ăn F&B gọi thêm.

- Sau khi thanh toán thành công: Trạng thái phòng chuyển sang Vacant / Needs Cleaning và kích hoạt điều kiện xóa dữ liệu nhạy cảm (UC05).

## 8. BẢNG MA TRẬN PHÂN QUYỀN TRUY CẬP DỮ LIỆU & RÀNG BUỘC (DATA ACCESS RBAC MATRIX)

Để bảo vệ đồ án trước hội đồng chấm thi và giảng viên Mạnh, nhóm cần chứng minh kiến trúc thỏa mãn nguyên tắc Data Minimization và Nghị định 356/2025/NĐ-CP:


| Đối tượng dữ | Khách | Kỹ thuật | Đầu bếp | Lễ tân | Quản trị | Ghi chú kỹ thuật |
| --- | --- | --- | --- | --- | --- | --- |
| liệu (Data | hàng | viên | (Chef/F&B) | (Receptionist) | viên | (Database/Backend) |
| Object) | (Guest) | (Therapist) |   |   | (Admin) |   |
| Thông tin tài | Toàn | Chỉ đọc (R) | Không | Chỉ đọc (R) | Toàn | Bảng Users |
| khoản cơ bản | quyền |   | (Hidden) |   | quyền |   |
| (Họ tên, Email, | (CRUD) |   |   |   | (CRUD) |   |
| SĐT) |   |   |   |   |   |   |
| Hồ sơ Dị ứng | Toàn | Không | Chỉ đọc (R) | Không | Không | Bảng Health_Profiles |
| thực phẩm | quyền | (Hidden) |   | (Hidden) | (Hidden) | (Mã hóa AES-256) |
| (Peanut, Vegan, | (CRUD) |   |   |   |   |   |
| Seafood...) |   |   |   |   |   |   |
| Hồ sơ Bệnh lý | Toàn |   | Chỉ đọc (R) Không | Không | Không | Bảng Health_Profiles |
| cơ học (Đau | quyền |   | (Hidden) | (Hidden) | (Hidden) | (Mã hóa AES-256) |
| lưng, thoái hóa | (CRUD) |   |   |   |   |   |
| cột sống...) |   |   |   |   |   |   |
| Định danh cá | Chỉ đọc | Không | Không | Nhập khi | Xuất BC | Bảng |
| nhân | khi đặt | (Hidden) | (Hidden) | Check-in | Công an | Residence_Declarations |
| CCCD/Passport |   |   |   |   |   | (Mã hóa) |
| Tài khoản phòng Xem hóa |   | Không | Không | Toàn quyền | Xem báo | Bảng Guest_Folios, |
| (Guest Folio & | đơn cá | (Hidden) | (Hidden) | quyết toán | cáo doanh Folio_Charges |   |
| Invoices) | nhân |   |   |   | thu |   |
| Trạng thái buồng | Không | Không | Không | Gán & Đổi | Toàn | Bảng Physical_Villas |
| phòng vật lý |   |   |   | trạng thái | quyền |   |
|   |   |   |   |   | quản lý |   |
